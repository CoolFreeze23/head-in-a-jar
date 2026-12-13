"""Send one local batch of key and mouse actions, then print the path to its in-game screenshot."""
from pathlib import Path
import re
import sys
import time


ACTION = re.compile(
    r"(?:press [a-zA-Z0-9_.]+|click (?:left|right|middle)|sneak|jump|sprint)"
    r"(?: (?:tap|down|up|hold \d{1,3}))?|hotbar [1-9]|wait \d{1,3}|scroll -?\d{1,2}|"
    r"(?:look|turn) -?\d+(?:\.\d+)? -?\d+(?:\.\d+)?|mouse \d+ \d+|"
    r"at \d+ \d+(?: (?:left|right|shift))?|type [A-Za-z0-9 ._-]+"
)


def controls(actions):
    result = []
    for action in actions:
        if not ACTION.fullmatch(action):
            raise ValueError(f"Bad action {action!r}")
        if action.startswith(("at ", "mouse ")):
            parts = action.split()
            x, y = map(int, parts[1:3])
            if x >= 960 or y >= 540:
                raise ValueError("Pointer outside the 960 by 540 window")
            parts[1:3] = [str(min(round(n / 2), limit)) for n, limit in ((x, 479), (y, 269))]
            action = " ".join(parts)
        result.append(action)
    return result


def main():
    root = Path(__file__).resolve().parent
    tag = "input" + str(time.time_ns())
    shot = root / "screenshots" / (tag + ".png")
    if not (shot.parent / "start.png").exists():
        raise SystemExit("Waiting for the opening frame.")
    actions = [a.strip() for a in " ".join(sys.argv[1:]).split(";") if a.strip()]
    batch = controls(actions) + ["wait 4", "shot " + tag]
    # The operator launches one controller per world. Never overwrite a pending input.
    pending = root / "pending"
    if (root / "action").exists():
        raise SystemExit("An action is still pending.")
    with pending.open("x", encoding="utf8") as output:
        output.write("\n".join(batch) + "\n")
    pending.rename(root / "action")
    with (root / "actions.txt").open("a", encoding="utf8") as output:
        print(tag, "; ".join(actions), file=output)
    for _ in range(1300):
        if shot.exists() and shot.stat().st_size > 500:
            with shot.open("rb") as image:
                image.seek(-8, 2)
                if image.read() == b"IEND\xaeB\x60\x82":
                    print(shot.as_posix())
                    return
        # A checkpoint warning can also start with "frames". Only the final CSV
        # marks a completed session. Avoid racing the client's report writer.
        if any((root / "recording").glob("*/frames.csv")):
            raise SystemExit("Session ended.")
        time.sleep(0.05)
    raise SystemExit("No completed screenshot within 65 seconds.")


if __name__ == "__main__":
    main()
