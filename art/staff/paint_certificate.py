"""The Long Service Certificate item icon: textures/item/long_service_certificate.png (16x16), from the pixel map below.

    python art/staff/paint_certificate.py

What a stranger should say: "a certificate": a landscape sheet of cream stock in a copper frame (the company's long
service is copper's), two ruled lines of blue ink and a signature line, and a red wax seal with two ribbon tails at the
bottom right, over the frame. It must not read as the Condolence Card (upright, black-edged, a lily) or vanilla paper
(a loose sheet): the copper frame, the landscape shape and the seal carry that.
Light from the top left: the frame's top and left runs are its lit steps, the bottom and right its dark ones; the
sheet's top-left corner is the lightest stock.
"""
import pix

LEGEND = {
    'O': 'copper.0', 'o': 'copper.2', 'u': 'copper.5', 'U': 'copper.7',  # the frame: dark, mid, lit, highlight
    'W': 'manila.6', 'w': 'manila.5', 'v': 'manila.4',                    # the stock: lit corner, field, shade
    'I': 'ink.1', 'i': 'ink.2',                                           # the ruled lines and the signature
    'R': 'red_ink.0', 'r': 'red_ink.1', 'S': 'red_ink.2',                 # the seal and its ribbons
}

#        0123456789abcdef
CERT = [
    '................',  # 0
    '................',  # 1
    'UUuuuuuuuuuuuuuo',  # 2
    'uWWwwwwwwwwwwwvO',  # 3
    'uWwiIIIIIIIIiwvO',  # 4
    'uwwwwwwwwwwwwwvO',  # 5
    'uwiIIIIIIIIIIivO',  # 6
    'uwwwwwwwwwwwwwvO',  # 7
    'uwwiIIIIIIiwwwvO',  # 8
    'uwwwwwwwwwwrrrvO',  # 9
    'uwwwwwwwwwrSSrrO',  # a
    'uwiiiiiwwwrSrrRO',  # b
    'uvvvvvvvvvrrrRRO',  # c
    'ooOOOOOOOOORrRO.',  # d
    '...........Rr.R.',  # e
    '................',  # f
]


def paint():
    im = pix.blank(16, 16)
    pix.stamp(im, 0, 0, CERT, LEGEND)
    return im


if __name__ == '__main__':
    print(pix.save(paint(), 'item/long_service_certificate.png'))
