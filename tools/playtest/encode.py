"""Encode a silent, variable-frame-rate playtest with its original capture times.

    python tools/playtest/encode.py SESSION OUTPUT.mp4 [--jobs 2] [--until 742]

SESSION contains recording/<date>_<name>/{frames.csv,<name>_00000.png,...}
and chapters.json, a list of {"t": seconds, "title": "..."} starting at zero.
Requires ffmpeg (libx264) and ffprobe on PATH, or FFMPEG and FFPROBE paths.
"""

import argparse
import csv
import json
import math
import os
from bisect import bisect_left, bisect_right
from concurrent.futures import ThreadPoolExecutor
from pathlib import Path
import shutil
import subprocess
import tempfile


def require(condition, message):
    if not condition:
        raise ValueError(message)


def capture_times(session, output):
    tables = list((session / "recording").glob("*/frames.csv"))
    if len(tables) > 1:
        tables = [p for p in tables if p.parent.name.lower().endswith("_" + output.stem.lower())]
    require(len(tables) == 1, "Expected one recording, or one whose suffix matches the output name")
    table = tables[0]
    first = list(table.parent.glob("*_00000.png"))
    require(len(first) == 1, f"Expected one starting frame in {table.parent}")
    prefix = first[0].stem.rsplit("_", 1)[0]
    images, times = [], []
    previous, nudged = 0, 0
    with table.open(encoding="utf-8-sig", newline="") as file:
        for i, row in enumerate(csv.DictReader(file)):
            raw = float(row["ms"])
            require(int(row["frame"]) == i and math.isfinite(raw) and raw >= previous,
                    f"Out-of-order capture at {table} line {i + 2}")
            previous = raw
            image = table.parent / f"{prefix}_{i:05}.png"
            require(image.stat().st_size, f"Empty capture {image}")
            images.append(image)
            # Keep every capture when multiple samples round to the same millisecond.
            stamp = max(round(raw), times[-1] + 1) if times else round(raw)
            nudged += stamp != round(raw)
            times.append(stamp)
    require(times and times[0] == 0, "frames.csv must begin at zero milliseconds")
    require(sum(1 for _ in table.parent.glob(prefix + "_*.png")) == len(images),
            f"PNG count differs from {table}")
    if nudged:
        print(f"Advanced {nudged} colliding timestamps to the next free millisecond.")
    return images, times


def chapter_marks(session, end):
    entries = json.loads((session / "chapters.json").read_text(encoding="utf-8-sig"))
    require(isinstance(entries, list), "Expected an array in chapters.json")
    marks = []
    previous = -1
    for entry in entries:
        start = round(float(entry["t"]) * 1000)
        title = entry["title"]
        require(isinstance(title, str) and title.strip() and len(title.splitlines()) == 1,
                "Chapter titles must be non-empty single lines")
        require(start > previous, "Chapter timestamps must increase at millisecond precision")
        previous = start
        if start < end:
            marks.append((start, title.strip()))
    require(marks and marks[0][0] == 0, "The first chapter must start at zero")
    return [(t, marks[i + 1][0] if i + 1 < len(marks) else end, title)
            for i, (t, title) in enumerate(marks)]


def metadata(path, chapters):
    with path.open("w", encoding="utf-8", newline="\n") as file:
        file.write(";FFMETADATA1\nartist=Noggin & Sons\n")
        for start, end, title in chapters:
            escaped = "".join("\\" + c if c in "\\=;#" else c for c in title)
            file.write(f"[CHAPTER]\nTIMEBASE=1/1000\nSTART={start}\nEND={end}\ntitle={escaped}\n")


def manifest(path, items, images=False):
    with path.open("w", encoding="utf-8", newline="\n") as file:
        file.write("ffconcat version 1.0\n")
        for source, duration in items:
            # The concat demuxer uses its own quoting, independent of the shell.
            name = source.as_posix().replace("'", "'\\''")
            file.write(f"file '{name}'\n")
            if images:
                file.write("option framerate 1000\n")
            file.write(f"duration {duration / 1000:.3f}\n")


def render(ffmpeg, work, images, times, chapters, jobs):
    # Each chapter must seek to the image already on screen at its timestamp.
    keys = [bisect_right(times, t) - 1 for t, _, _ in chapters]
    step = (len(images) + jobs - 1) // jobs
    common = [ffmpeg, "-nostdin", "-v", "error", "-filter_threads", "1", "-threads", "1",
              "-f", "concat", "-safe", "0", "-i"]

    def segment(first):
        last = min(first + step, len(images))
        video = work / f"part{first}.mp4"
        listing = video.with_suffix(".ffconcat")
        manifest(listing, ((images[i], times[i + 1] - times[i]) for i in range(first, last)), images=True)
        args = common + [str(listing), "-map", "0:v:0", "-fps_mode", "vfr", "-enc_time_base", "1:1000",
                         "-c:v", "libx264", "-pix_fmt", "yuv420p", "-preset", "veryfast", "-threads", "2",
                         "-crf", "15", "-g", "40", "-bf", "0", "-x264-params", "level=4.1:ref=2:lookahead-threads=1",
                         "-video_track_timescale", "1000"]
        local = sorted({times[i] - times[first] for i in keys if first < i < last})
        if local:
            args.extend(["-force_key_frames", ",".join(f"{t / 1000:.3f}" for t in local)])
        subprocess.run(args + [str(video)], check=True)
        return video, times[last] - times[first]

    listing, tags, movie = work / "parts.ffconcat", work / "tags.txt", work / "session.mp4"
    with ThreadPoolExecutor(max_workers=jobs) as pool:
        manifest(listing, pool.map(segment, range(0, len(images), step)))
    metadata(tags, chapters)
    # MP4 infers each duration from the following PTS. The last packet has no
    # successor, so explicitly set its hold, including for a one-image session.
    hold = times[-1] - times[-2]
    duration = f"setts=duration='if(eq(N,{len(images) - 1}),{hold},DURATION)'"
    subprocess.run(common + [str(listing), "-f", "ffmetadata", "-i", str(tags), "-map", "0:v:0",
                             "-map_metadata", "1", "-map_chapters", "1", "-c:v", "copy", "-bsf:v", duration,
                             "-video_track_timescale", "1000", "-movflags", "+faststart", str(movie)], check=True)
    return movie


def verify(ffprobe, movie, times, chapters):
    fields = ("stream=codec_name,pix_fmt,time_base,duration_ts:packet=pts,flags:"
              "chapter=start_time,end_time:chapter_tags=title")
    data = json.loads(subprocess.check_output(
        [ffprobe, "-v", "error", "-select_streams", "v:0", "-show_entries", fields, "-of", "json", str(movie)]))
    stream, = data["streams"]
    require(stream["codec_name"] == "h264" and stream["pix_fmt"] == "yuv420p" and stream["time_base"] == "1/1000",
            f"Unexpected video stream format {stream}")
    packets = data["packets"]
    require(len(packets) == len(times) - 1, f"Expected {len(times) - 1} frames, found {len(packets)}")
    for i, packet in enumerate(packets):
        require(packet["pts"] == times[i], f"Frame {i} starts at {packet['pts']} ms, expected {times[i]}")
    require(stream["duration_ts"] == times[-1], f"Wrong video duration {stream['duration_ts']} ms")
    actual = [(round(float(c["start_time"]) * 1000), round(float(c["end_time"]) * 1000), c["tags"]["title"])
              for c in data["chapters"]]
    require(actual == chapters, f"Encoded chapters differ from the supplied chapters: {actual}")
    for start, _, title in chapters:
        require("K" in packets[bisect_right(times, start) - 1]["flags"], f"No seek point for {title}")


def main():
    parser = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    parser.add_argument("session", type=Path)
    parser.add_argument("output", type=Path)
    parser.add_argument("--jobs", type=int, choices=range(1, 5), default=1, help="Parallel segments (default 1)")
    parser.add_argument("--until", type=float, metavar="SECONDS",
                        help="Stop at this elapsed time to omit a paused tail (default keeps all frames)")
    args = parser.parse_args()
    session, output = args.session.resolve(), args.output.resolve()
    require(output.suffix.lower() == ".mp4", "Choose an .mp4 output file")
    ffmpeg = shutil.which(os.getenv("FFMPEG", "ffmpeg"))
    ffprobe = shutil.which(os.getenv("FFPROBE", "ffprobe"))
    require(ffmpeg and ffprobe, "Install ffmpeg and ffprobe or set FFMPEG and FFPROBE")
    images, times = capture_times(session, output)
    end = times[-1] + 50  # one final capture interval at 20 ticks per second
    if args.until is not None:
        require(math.isfinite(args.until) and args.until >= 0.001, "--until must be at least 1 ms")
        end = min(end, round(args.until * 1000))
        count = bisect_left(times, end)
        images, times = images[:count], times[:count]
    times.append(end)
    chapters = chapter_marks(session, end)
    print(f"Encoding {len(images)} captures over {end / 1000:.3f}s with {len(chapters)} chapters", flush=True)
    output.parent.mkdir(parents=True, exist_ok=True)
    with tempfile.TemporaryDirectory(prefix=".encode-", dir=output.parent) as work:
        movie = render(ffmpeg, Path(work), images, times, chapters, args.jobs)
        verify(ffprobe, movie, times, chapters)
        movie.replace(output)
    print(f"Verified every frame and chapter in {output}")


if __name__ == "__main__":
    try:
        main()
    except (ValueError, KeyError, TypeError, OverflowError, OSError, subprocess.CalledProcessError) as exc:
        raise SystemExit(f"Encoding failed: {exc}") from exc
