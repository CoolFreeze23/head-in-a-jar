"""Build a reversible client-only preview from the same assets as the mod.

    python -I tools/tex/workshop_pack.py path/to/Workshop.zip

The original 0.8.5 UV layout and all its shaders, layers and models stay in the mod.
"""
import argparse
import hashlib
import json
from pathlib import Path
from zipfile import ZIP_DEFLATED, ZipFile, ZipInfo

ROOT = Path(__file__).resolve().parents[2]
PREFIX = "assets/headinajar/textures/"
TEXTURES = ROOT / "src/main/resources" / PREFIX
SHEETS = (
    "block/separation_chair", "block/machine/galvanic_pile", "block/machine/jarred_head",
    "entity/jar", "entity/jar_intake", "entity/jar_reduced", "entity/jar_bell_s", "entity/jar_bell_m",
    "item/life_support_jar", "item/compact_life_support_jar", "item/reinforced_life_support_jar",
    "item/executive_life_support_jar", "item/reduced_jar", "item/jarred_head",
    "item/jarred_head_reduced", "item/jarred_head_bell", "item/jarred_head_intake",
)


def pack(output):
    entries = json.loads((ROOT / "art/textures/manifest.json").read_bytes())["textures"]
    meta = {"pack": {"pack_format": 34, "description": "Noggin & Sons • Workshop enamel for Head in a Jar 0.8.5"}}
    files = {"pack.mcmeta": json.dumps(meta, ensure_ascii=False, indent=2).encode("utf-8")}
    for key in SHEETS:
        rel = key + ".png"
        pixels = (TEXTURES / rel).read_bytes()
        if hashlib.sha256(pixels).hexdigest() != entries[rel]["sha256"]:
            raise ValueError(f"Texture differs from its recorded source: {rel}")
        files[PREFIX + rel] = pixels
    files["pack.png"] = files[PREFIX + "item/life_support_jar.png"]
    with ZipFile(output, "x") as archive:
        for key, value in files.items():
            archive.writestr(ZipInfo(key), value, compress_type=ZIP_DEFLATED, compresslevel=9)
    print(f"{len(SHEETS)} textures written to {output}")


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("output", type=Path)
    pack(parser.parse_args().output)
