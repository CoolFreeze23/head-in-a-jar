"""Run a new, isolated smoke-client session. The game and its controls are dev-only."""
from pathlib import Path
import argparse
import hashlib
import json
import os
import shutil
import subprocess

HERE = Path(__file__).resolve().parent
REPO = HERE.parents[1]
OPTIONS = """onboardAccessibility:false
soundCategory_master:0.0
pauseOnLostFocus:false
narrator:0
tutorialStep:none
skipMultiplayerWarning:true
joinedFirstServer:true
renderDistance:6
simulationDistance:6
maxFps:60
guiScale:2
particles:2
"""


def check_discovery(folder, scenario, report, *, ui=False):
    required = ["guiscale 2 -> 640x360", "screen open AdvancementsScreen"]
    if ui:
        required.extend(("guiscale 3 -> 427x240", "screen open CraftingScreen",
                         "inspect block 0 -60 -11 -> Block{headinajar:separation_chair}", "Correction reached end"))
    else:
        required.extend(("screen open SeparationChairScreen", "screen open CreativeModeInventoryScreen",
                         "0=SimpleContainer(galvanic_pile x1)", "Walkthrough reached end"))
    missing = [text for text in required if text not in report]
    if not ui and report.count("sound minecraft:entity.experience_orb.pickup") < 5:
        missing.append("five accepted training supplies")
    for line in scenario.splitlines():
        if line.startswith("shot "):
            path = folder / "screenshots" / (line.split()[1] + ".png")
            if not path.is_file() or path.stat().st_size == 0:
                missing.append(path.name)
    marked = any(p.read_text(encoding="utf8").strip() == "headinajar:steel"
                 for p in (folder / "game/headinajar/bookmarks").glob("*.txt"))
    if ui and marked:
        missing.append("bookmark cleared on the smaller GUI")
    if not ui and not marked:
        missing.append("Steel Yourself bookmark")
    if missing:
        raise SystemExit("Incomplete discovery walkthrough. Missing " + ", ".join(missing))
    print("Captured the walkthrough. Inspect the screenshots as described in tools/playtest/README.md.")


def check_ponder(folder, scenario, report):
    import csv
    import re

    assets = REPO / "src/main/resources/assets/headinajar"
    guide = json.loads((assets / "ponder/guide.json").read_text(encoding="utf8"))
    lang = json.loads((assets / "lang/en_us.json").read_text(encoding="utf8"))
    expected = re.findall(r"^report Lesson (.+)$", scenario, re.M)
    runs = report.split("\nLesson ")[1:]
    if ([run.splitlines()[0] for run in runs] != expected or "End of Ponder navigation" not in report
            or "guiscale 2 -> 640x360" not in report or "flat, survival, peaceful" not in report):
        raise SystemExit("Incomplete Ponder run or unexpected world and GUI settings.")

    for run in runs:
        item, slot = run.splitlines()[0].split()
        if (f"={slot}({item} x1)" not in run or "widgets in no screen: 0" not in run
                or not re.search(r"\[press w down\].*screen InventoryScreen -> PonderUI.*key\.ponder\.ponder", run)):
            raise SystemExit(f"Check the supplied slot, held W and Escape for {item}.")

        # Native page changes keep the same screen class. Read the visible Related buttons after each input.
        pages = [item]
        if item == "separation_chair":
            pages += ["excision_head", item, "site", "separation"]
            if "[at 544 40 left]" not in run or run.count("[at 348 319 left]") != 2:
                raise SystemExit("Missing chair shortcut or Next input.")
        if item == "wheelhouse_frame":
            pages.append(item)
            if "screen PonderUI -> PonderTagScreen" not in run or "screen PonderTagScreen -> PonderUI" not in run:
                raise SystemExit("Missing trip to the frame tag and back.")
        menus = run.split("widgets in PonderUI:")[1:]
        if len(menus) != len(pages):
            raise SystemExit(f"Expected {len(pages)} Ponder screens for {item}, found {len(menus)}.")
        for page, menu in zip(pages, menus):
            if page in guide["tourLinks"]:
                links = [key for key in guide["tourLinks"][page] if key != item]
            else:
                links = guide["items"][page]["links"]
            labels = [lang.get(f"item.headinajar.{key}") or lang[f"block.headinajar.{key}"] for key in links]
            shown = re.findall(r'^ +#\d+ "(.*?)" Shortcut at \d+,30 20x20$', menu, re.M)
            if shown != labels:
                raise SystemExit(f"Unexpected Related buttons for {item}/{page}. Expected {labels}, found {shown}.")

    shots = re.findall(r"^shot (.+)_t(\d+)$", scenario, re.M)
    ticks = {name: int(tick) for name, tick in shots}
    for name, tick in shots:
        shot = folder / "screenshots" / f"{name}_t{tick}.png"
        if not shot.is_file() or not shot.stat().st_size:
            raise SystemExit(f"Missing scene evidence in {shot}")
    for name, duration in re.findall(r"^frames (\S+) (\d+)$", scenario, re.M):
        ledgers = list((folder / "recording").glob(f"*_{name}/frames.csv"))
        if len(ledgers) != 1:
            raise SystemExit(f"Expected one timing ledger for {name}.")
        with ledgers[0].open(encoding="utf8", newline="") as stream:
            rows = list(csv.DictReader(stream))
        # The frames command precedes the shot by three client ticks. Its millisecond clock is local to the strip.
        start = ticks[name] - 3
        if not rows or any(int(row["frame"]) != i or not start <= int(row["tick"]) < start + int(duration)
                           or (i and float(row["ms"]) < float(rows[i - 1]["ms"])) for i, row in enumerate(rows)):
            raise SystemExit(f"Missing or mistimed frames in {ledgers[0]}")
    print(f"Verified {len(runs)} Ponder entries and navigation. Review the captions and motion in {len(shots)} shots.")


def start():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("scenario", choices=["survival", "workshop", "controls", "survey", "patchouli", "review", "signing", "onboarding", "materials", "discovery", "discovery_ui", "ponder", "stop"])
    parser.add_argument("session", type=Path, help="New folder, outside the checkout")
    parser.add_argument("--seed", type=int, help="Override the normal survival seed in both matched sessions")
    properties = (REPO / "gradle.properties").read_text(encoding="utf8")
    version = next(line.partition("=")[2].strip() for line in properties.splitlines() if line.startswith("mod_version="))
    parser.add_argument("--version", default=version)
    parser.add_argument("--offline", action="store_true", help="Use only cached dependencies")
    args = parser.parse_args()
    folder = args.session.resolve()
    if args.scenario == "stop":
        if not (folder / "screenshots/start.png").exists() or not (folder / "play.py").is_file():
            parser.error("Expected a running playtest session")
        if (folder / "action").exists():
            parser.error("Wait for the pending action")
        pending = folder / "pending"
        with pending.open("x", encoding="utf8") as file:
            file.write("stop\n")
        pending.rename(folder / "action")
        return 0

    if folder.exists() or folder.is_relative_to(REPO):
        parser.error("Choose an unused session path outside the checkout")
    scenario = (HERE / (args.scenario + ".txt")).read_text(encoding="utf8")
    if args.seed is not None:
        if args.scenario != "survival" or not -(2**63) <= args.seed < 2**63:
            parser.error("Use a signed 64-bit seed for survival only")
        scenario = "\n".join(f"@seed {args.seed}" if line.startswith("@seed ") else line
                             for line in scenario.splitlines()) + "\n"
    if args.scenario == "patchouli" and not list((REPO / "libs").glob("Patchouli*.jar")):
        parser.error("Missing optional test dependency in libs/")
    game = folder / "game"
    folder.mkdir(parents=True)
    (game / "config").mkdir(parents=True)
    (game / "config/fml.toml").write_text("earlyWindowControl = false\nversionCheck = false\n", encoding="utf8")
    (game / "options.txt").write_text(OPTIONS, encoding="utf8")
    script = folder / "scenario.txt"
    script.write_text(scenario, encoding="utf8")
    if "gamepad " in scenario:
        shutil.copyfile(HERE / "play.py", folder / "play.py")
    opts = "noemf,novb" if args.scenario == "patchouli" else "noemf,novb,nopatchouli"
    env = dict(os.environ, FIT_CAPTURE=str(folder), FIT_FILE=str(script), SMOKE_GAME_DIR=str(game),
               SMOKE_FRAMES_DIR=str(folder / "recording"), SMOKE_WIDTH="960", SMOKE_HEIGHT="540",
               SMOKE_TIMEOUT_MIN="50", SMOKE_MODS=opts)
    if args.scenario in ("discovery", "discovery_ui", "ponder"):
        # Recipe-book and advancement clicks are in the 640 x 360 GUI at scale two.
        env.update(SMOKE_WIDTH="1280", SMOKE_HEIGHT="720")
    env.pop("SMOKE_PACK_MODS", None)
    fingerprint = hashlib.sha256()
    for f in sorted((REPO / "src/main").rglob("*")):
        if f.is_file():
            fingerprint.update(f.relative_to(REPO).as_posix().encode())
            fingerprint.update(hashlib.sha256(f.read_bytes()).digest())
    manifest = dict(version=args.version, scenario=args.scenario, main_sha256=fingerprint.hexdigest(),
                    optional_libs=sorted(f.name for f in (REPO / "libs").glob("*.jar")))
    (folder / "manifest.json").write_text(json.dumps(manifest, indent=2) + "\n", encoding="utf8")
    command = [str(REPO / ("gradlew.bat" if os.name == "nt" else "gradlew")), "--no-daemon", "--max-workers=3"]
    if args.offline:
        command.append("--offline")
    command += ["-I", str(HERE / "playtest.gradle"), "-Pmod_version=" + args.version, "runSmokeClient"]
    print("Game log", folder / "client.log", flush=True)
    with (folder / "client.log").open("wb") as log:
        subprocess.run(command, cwd=REPO, env=env, stdout=log, stderr=subprocess.STDOUT, check=True)
    report = (folder / "report.txt").read_text(encoding="utf8")
    if "EXCEPTION" in report or ("gamepad " in scenario and "commands=false" not in report):
        raise SystemExit("Unexpected session state. Review report.txt.")
    if "frames " in scenario and not list((folder / "recording").glob("*/frames.csv")):
        raise SystemExit("The client exited without a complete capture log.")
    if args.scenario in ("discovery", "discovery_ui"):
        check_discovery(folder, scenario, report, ui=args.scenario == "discovery_ui")
    if args.scenario == "ponder":
        check_ponder(folder, scenario, report)
    print("Saved", folder)
    return 0


if __name__ == "__main__":
    raise SystemExit(start())
