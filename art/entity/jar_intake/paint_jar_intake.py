"""The intake band (textures/entity/jar_intake.png): the Life Support Jar's sheet with red tape round the glass's
shoulder, for a giant's head reduced on intake (0.8.4, form/BigHeads.java). No randomness anywhere.

    python art/entity/jar_intake/paint_jar_intake.py            # writes the sheet
    python art/entity/jar_intake/paint_jar_intake.py --check    # repaints in memory and compares with the file

The sheet is textures/entity/jar.png unchanged but for the glass's four sides (JarModel.jar()'s glass, texOffs 0, 24,
10 x 11 x 10: its sides are rows 34-44, x 0-39, each face 10 wide): rows 35 and 36, a pixel under the lid, are red tape
(the Reduced Jar's red, a darker lower edge), with a pale stencil tick pair at each face's middle. The jar is drawn with
this sheet's glass only (JarRenderer.closeWith); its frame and saline keep the shared sheet. Cousin to the Reduced Jar's
band: the same company, the same tape, a different procedure.
"""
import hashlib
import io
import os
import sys

from PIL import Image

HERE = os.path.dirname(os.path.abspath(__file__))
ROOT = os.path.normpath(os.path.join(HERE, '..', '..', '..'))
sys.path.insert(0, os.path.join(HERE, '..', 'ghast_looks', 'kit'))
import boxuv_paint as P  # noqa: E402

TEX = os.path.join(ROOT, 'src', 'main', 'resources', 'assets', 'headinajar', 'textures', 'entity')
OUT = os.path.join(TEX, 'jar_intake.png')
SIDES_X, ROWS, FACE = (0, 40), (35, 36), 10


def paint():
    P.use_palette(os.path.join(ROOT, 'art', 'palette.json'))
    im = Image.open(os.path.join(TEX, 'jar.png')).convert('RGBA')
    top, low, tick = P.rgba('d2'), P.rgba('d1'), P.rgba('o3')
    for x in range(*SIDES_X):
        im.putpixel((x, ROWS[0]), top)
        im.putpixel((x, ROWS[1]), low)
        if x % FACE in (4, 5):
            im.putpixel((x, ROWS[0]), tick)
    return im


def main():
    b = io.BytesIO()
    paint().save(b, format='PNG')
    data = b.getvalue()
    if '--check' in sys.argv:
        same = os.path.exists(OUT) and hashlib.sha256(open(OUT, 'rb').read()).digest() == hashlib.sha256(data).digest()
        print('jar_intake.png: matches' if same else 'jar_intake.png: DIFFERS')
        sys.exit(0 if same else 1)
    with open(OUT, 'wb') as fh:
        fh.write(data)


if __name__ == '__main__':
    main()
