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


def start():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("scenario", choices=["survival", "workshop", "controls", "survey", "patchouli", "review", "signing", "stop"])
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
    print("Saved", folder)
    return 0


if __name__ == "__main__":
    raise SystemExit(start())
