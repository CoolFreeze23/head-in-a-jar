"""Noggin & Sons Scrip: textures/item/scrip.png (16x16), from the pixel map below.

    python art/item/scrip/paint_scrip.py            # writes the PNG
    python art/item/scrip/paint_scrip.py --check    # no writes: fails if the PNG differs from what this draws

What a stranger should say: "a paper banknote with a copper coin printed on it". A cream slip, wider than tall (a
note, not vanilla's square paper), with a copper seal on its left, three ruled lines of small print on the right in
grey-green office ink (the company store's colour, the colour of the Scrip payday sparkle), and the last line short.
Light from the top left; outlines selective (T11): the slip's darkest step on the bottom and right, two steps lighter
along the lit top and left. The seal is lit on its upper left, dark on its lower right, with no outline of its own.
"""
import argparse
import io
import os
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, os.path.join(HERE, '..', '..', 'staff'))
import pix  # noqa: E402  (art/staff/pix.py: palette keys onto an image, saving into the assets)

KEYS = {
    'o': 'enamel.2', 'O': 'enamel.0',                           # outline: lit top and left, dark bottom and right
    'C': 'enamel.5', 'c': 'enamel.4', 'p': 'enamel.3',          # the slip: lit corner, field, shade on the foot and right
    'l': 'teal_glass.1',                                        # the small print
    'K': 'copper.6', 'k': 'copper.3', 'q': 'copper.0',          # the seal: lit, mid, dark
}

#        0123456789abcdef
SCRIP = [
    '................',  # 0
    '................',  # 1
    '................',  # 2
    '.ooooooooooooooO',  # 3
    '.oCCcccccccccppO',  # 4
    '.occKKcclllllcpO',  # 5  the seal's lit top, the first line
    '.ocKkkqcccccccpO',  # 6
    '.ockkkqclllllcpO',  # 7
    '.occqqccccccccpO',  # 8  the seal's dark foot
    '.occccccllllccpO',  # 9  the last line, short
    '.opppppppppppppO',  # a
    '.OOOOOOOOOOOOOOO',  # b
    '................',  # c
    '................',  # d
    '................',  # e
    '................',  # f
]


def paint():
    im = pix.blank(16, 16)
    pix.stamp(im, 0, 0, SCRIP, KEYS)
    return im


def outputs():
    yield 'item/scrip.png', paint()


def _bytes(im):
    buf = io.BytesIO()
    im.save(buf, 'PNG', optimize=False)
    return buf.getvalue()


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument('--check', action='store_true')
    a = ap.parse_args()
    bad = []
    for rel, im in outputs():
        path = os.path.join(pix.TEX, rel)
        if a.check:
            if not os.path.exists(path) or open(path, 'rb').read() != _bytes(im):
                bad.append(rel)
        else:
            print(pix.save(im, rel))
    if bad:
        print('differs: %r' % bad)
    return 1 if bad else 0


if __name__ == '__main__':
    sys.exit(main())
