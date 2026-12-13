"""Turn exported test sessions and optional historical clips into a local HTML player."""
import argparse
import base64
from bisect import bisect_left
import csv
import json
import os
from pathlib import Path
import re
import subprocess

HERE = Path(__file__).resolve().parent


def media(path):
    info = json.loads(subprocess.check_output([
        os.getenv("FFPROBE", "ffprobe"), "-loglevel", "error", "-show_entries",
        "format=duration:chapter=start_time:chapter_tags=title", "-of", "json", str(path)
    ], encoding="utf8"))
    return float(info["format"]["duration"]), [
        dict(t=float(ch["start_time"]), title=ch["tags"]["title"]) for ch in info["chapters"]
    ]


def actions(session, duration):
    """The client logs screen clicks in GUI pixels. Align those ticks to real frame times."""
    tables = list((session / "recording").glob("*/frames.csv"))
    if len(tables) != 1:
        raise ValueError(f"Expected one recording in {session}")
    ticks = {}
    with tables[0].open(encoding="utf8") as file:
        for row in csv.DictReader(file):
            ticks.setdefault(int(row["tick"]), float(row["ms"]) / 1000)
    seq = sorted(ticks)
    clicks = []
    report = (session / "report.txt").read_text(encoding="utf8")
    cursor = None
    for desc, tick, end in re.findall(r"INPUT \d+ \[([^\]]+)\] t=(\d+)\.\.(\d+)", report):
        pointer = re.match(r"(at|mouse) (\d+) (\d+)", desc)
        if pointer:
            cursor = (round(int(pointer[2]) / 4.8, 2), round(int(pointer[3]) / 2.7, 2))
        elif desc.startswith(("press ", "turn ", "look ", "hotbar ")):
            cursor = None
        if cursor and desc.startswith(("at ", "click ")):
            for t in range(int(tick), max(int(tick) + 1, int(end)), 5):
                i = bisect_left(seq, t)
                if i < len(seq) and ticks[seq[i]] < duration:
                    clicks.append([ticks[seq[i]], *cursor])
    # Prefer the same monotonic clock as the recording. Older sessions only have wall-clock tags.
    batches = re.findall(r"^Batch input\d+ ms=(\d+)", report, re.MULTILINE)
    if batches:
        return [max(0, int(ms) / 1000 - 0.15) for ms in batches if int(ms) / 1000 < duration], clicks
    start = (session / "screenshots/start.png").stat().st_mtime
    if not (session / "actions.txt").is_file():
        return [], clicks
    commands = (session / "actions.txt").read_text(encoding="utf8")
    events = [max(0, round(int(s) / 1e9 - start - 0.24, 3))
              for s in re.findall(r"^input(\d+)", commands, re.MULTILINE)]
    return [t for t in events if t < duration], clicks


def build(spec, dest):
    data = json.loads(spec.read_text(encoding="utf8"))
    sessions = {}
    for config in data["sessions"]:
        row = config.copy()
        key = row.pop("id")
        if not re.fullmatch(r"[a-z][a-z0-9_-]*", key) or key in sessions:
            raise ValueError(f"Invalid session identifier {key}")
        file = row["file"]
        if not re.fullmatch(r"[\w -]+\.mp4", file):
            raise ValueError(f"Place {file} beside Watch.html")
        duration, chapters = media(dest / file)
        if not chapters or chapters[0]["t"] != 0:
            raise ValueError(f"No opening chapter for {key}")
        d = (spec.parent / row.pop("source")).resolve()
        poster = (d / "screenshots/start.png").read_bytes()
        events, clicks = actions(d, duration) if row.pop("recording", True) else ([], [])
        for field in ("aha", "snag"):
            if field in row and not 0 <= row[field][0] < duration:
                raise ValueError(f"Invalid {field} jump for {key}")
            row.setdefault(field, [-1, ""])
        row.setdefault("method", "Yellow rings mark menu clicks. Next input skips to the next group of actions.")
        row.setdefault("format", "Continuous recording · Silent")
        sessions[key] = dict(**row, duration=duration, chapters=chapters, events=events, clicks=clicks,
                             poster="data:image/png;base64," + base64.b64encode(poster).decode())
        print(key, f"{duration:.2f}s", len(chapters), "chapters", len(events), "batches", len(clicks), "clicks")
    if not sessions or all(s.get("archive") for s in sessions.values()):
        raise ValueError("Include at least one primary film")
    pairs = data.get("comparisons", [])
    for pair in pairs:
        for side in ("before", "after"):
            key, second = pair[side]
            if not 0 <= second < sessions[key]["duration"]:
                raise ValueError(f"Invalid jump to {key} at {second}")
    page = (HERE / "viewer.html").read_text(encoding="utf8")
    for token, payload in (("RUNS", sessions), ("COMPARISONS", pairs)):
        value = json.dumps(payload, ensure_ascii=False, separators=(",", ":"), allow_nan=False)
        page = page.replace("/*" + token + "*/", value.replace("<", "\\u003c"))
    (dest / "Watch.html").write_text(page, encoding="utf8")


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("index", type=Path, help="Session notes with input directories relative to this JSON file")
    parser.add_argument("output", type=Path, help="Folder already containing the encoded MP4 files")
    args = parser.parse_args()
    build(args.index, args.output)
