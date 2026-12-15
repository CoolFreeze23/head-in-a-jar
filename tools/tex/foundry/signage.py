"""Workshop menus, file stationery and lettering substrates.

The screen textures are sprite sheets. Coordinates below include both end
pixels and match JarMenu, SeparationChairMenu and their client screens.
Do not resample the text or the independently blitted paper clip.
"""


class _Sheet:
    def __init__(self, im, colors):
        self.im = im.copy()
        self.colors = colors

    def box(self, x, y, end, foot, key):
        self.im.paste(self.colors[key] + (255,), (x, y, end + 1, foot + 1))

    def dot(self, x, y, key):
        self.im.putpixel((x, y), self.colors[key] + (255,))

    def stamp(self, x, y, rows, ink):
        for j, row in enumerate(rows):
            for i, ch in enumerate(row):
                if ch != '.':
                    self.dot(x+i, y+j, ink[ch])

    def bevel(self, x, y, end, foot, light, face, dark):
        self.box(x, y, end, foot, face)
        self.box(x, y, end-1, y, light)
        self.box(x, y+1, x, foot-1, light)
        self.box(x+1, foot, end, foot, dark)
        self.box(end, y+1, end, foot-1, dark)


def _bolt(p, x, y):
    p.stamp(x, y, (".dd.", "dHLd", "dLBd", ".dd."),
            dict(d="t0", H="b5", L="b3.5", B="b1.5"))


def _slot(p, x, y):
    # The one pixel rebate leaves a full 16-square target.
    p.bevel(x-1, y-1, x+16, y+16, "s1", "s3.5", "e5")
    p.box(x, y, x+15, y, "s3")
    p.box(x, y+1, x, y+15, "s3")
    p.dot(x, y, "s2.5")


def _board(p, height):
    # Pressed ivory case. The narrow petrol rails end at the hotbar.
    bottom = height-1
    p.box(0, 0, 175, bottom, "r0")
    p.bevel(1, 1, 174, bottom-1, "t2", "t0", "s0")
    p.bevel(2, 2, 173, bottom-2, "t1.5", "t1", "t0")
    p.bevel(4, 3, 171, bottom-4, "e5", "e2.5", "e0")
    p.box(5, 4, 170, 14, "e3.5")
    p.box(5, 15, 170, 15, "e1.5")
    p.box(5, 16, 170, 16, "e4")
    p.bevel(124, 5, 168, 12, "t0", "t1", "e5")
    _bolt(p, 126, 7)
    _bolt(p, 163, 7)
    for x in range(135, 160, 4):
        p.box(x, 7, x+1, 11, "t2")
        p.box(x, 7, x+1, 10, "s0")
        p.box(x+1, 8, x+1, 10, "t0")
    # Cast brass end caps with short specular streaks.
    for x in (1, 165):
        for y in (1, bottom-4):
            p.box(x, y, x+9, y+3, "b0")
            p.bevel(x, y, x+8, y+2, "b4", "b3", "b1.5")
            p.box(x+3, y, x+5, y, "b5")
            p.box(x+2, y+1, x+4, y+1, "b4")
            p.dot(x+7, y+1, "b1")
    # Inventory and hotbar. A dark shelf under each group, no lines over icons.
    for first, rows in ((height-82, 3), (height-24, 1)):
        p.bevel(6, first-2, 169, first+18*rows-1, "s2", "e2", "e4")
        for row in range(rows):
            for n in range(9):
                _slot(p, 8+18*n, first+18*row)
    p.box(7, bottom-26, 168, bottom-26, "e1.5")
    for x in (13, 153):
        p.box(x, bottom-27, x+9, bottom-26, "t0")
        p.box(x+1, bottom-27, x+8, bottom-27, "t1.5")


def _chair(p):
    _board(p, 180)
    # The four part slots are outlined dynamically. Leave space outside
    # their borders for a teal socket plate and its copper bus.
    p.box(7, 19, 68, 76, "e1")
    p.bevel(6, 18, 68, 75, "s0", "t0", "e4")
    p.bevel(7, 19, 67, 74, "t2", "t1", "s0")
    p.box(8, 20, 66, 21, "t1.5")
    p.box(8, 22, 20, 73, "t0.5")
    p.bevel(10, 24, 18, 64, "t0", "s0", "t1.5")
    p.box(12, 25, 16, 62, "c0")
    p.box(12, 25, 14, 62, "c5")
    p.box(13, 25, 13, 62, "f4")
    for y in (25, 42, 59):
        p.bevel(11, y, 17, y+4, "b4", "b3", "b1")
        p.box(12, y+1, 13, y+2, "b4")
        p.dot(13, y, "b5")
    for x in (26, 48):
        for y in (26, 48):
            p.bevel(x-2, y-2, x+17, y+17, "t0", "s0", "t2")
            _slot(p, x, y)
    p.stamp(11, 65, ("...####", "..####.", ".####..", "######.",
                     "..###..", ".###...", ".##....", "#......"),
            {"#": "b4.5"})
    p.bevel(24, 68, 69, 76, "s0", "s1", "e4")
    p.box(25, 69, 68, 75, "r0")
    # Form 27-B, heading at y16, instructions at y26 and risk at y61.
    # The Sign button drawn by the game occupies x74..167, y70..85.
    p.box(71, 14, 170, 87, "e1")
    p.bevel(71, 14, 169, 86, "m2", "m4", "m1")
    p.bevel(72, 15, 168, 69, "e5", "e4", "m3")
    p.box(73, 25, 167, 25, "k3")
    p.box(73, 60, 167, 60, "m4.5")
    p.box(73, 61, 167, 68, "m5.5")
    p.box(74, 70, 167, 85, "m5")
    p.box(73, 90, 169, 90, "e1.5")
    p.box(73, 91, 169, 91, "e4")


def _jar(p):
    _board(p, 166)
    # Seven live module sockets. JarScreen redraws the open slots in
    # vanilla grey and takes a separate 18x18 sprite for each shut one.
    p.bevel(6, 25, 169, 46, "s1", "t0", "e5")
    p.bevel(7, 26, 168, 45, "t2", "t1", "s0")
    p.box(24, 26, 151, 45, "s0")
    for n in range(7):
        x = 25+18*n
        p.bevel(x, 27, x+17, 44, "u1", "u3", "u5")
    for x in (10, 156):
        _bolt(p, x+3, 28)
        _bolt(p, x+3, 39)
        for y in (33, 36):
            p.box(x, y, x+9, y+1, "t1.5")
            p.box(x, y, x+9, y, "t0")
    # Feed socket with a copper contact leading to the charge bar.
    p.bevel(147, 51, 170, 76, "t0", "t1", "e5")
    p.bevel(148, 52, 169, 75, "t2", "t1", "s0")
    p.box(141, 60, 150, 65, "s0")
    p.box(141, 61, 150, 63, "c3")
    p.box(141, 61, 150, 61, "c7")
    p.bevel(143, 59, 147, 65, "b4", "b3", "b1")
    _slot(p, 152, 56)
    # Redstone dust, drawn around the five original semi-transparent
    # pixels, which are retained verbatim. A bolt points at the contact.
    p.stamp(154, 59, ("...........+", ".....++#....", "..+.++###...",
                      "....###+#++.", ".#.#+##+###.", "..+######...",
                      "..#####...+.", "##...+.#....", "....#......."),
            {"#": "d1", "+": "d2"})
    p.stamp(141, 48, ("....###", "...###.", "..###..", ".###...", "######.",
                      "..###..", "..##...", ".##....", ".#.....", "#......"),
            {"#": "b1.5"})
    p.box(7, 59, 140, 65, "s1")
    # Covered socket and keyed padlock. The muted steel contrasts with
    # bright items, a solid shackle distinguishes it from a free socket.
    p.box(176, 0, 193, 17, "r0")
    p.bevel(177, 1, 192, 16, "s3", "s1", "s0")
    p.stamp(180, 3, ("...LLLL...", "..LL..LL..", "..L....L..", "..L....L..",
                     ".########.", "#HTTTTTTB#", "#TGG##GGB#", "#TG####GB#",
                     "#TGG##GGB#", "#TGG##GGB#", "#BBBBBBBB#", ".########."),
            {"#": "r0", "L": "s4", "H": "b5", "T": "b4", "G": "b3", "B": "b1"})

def _file(p):
    # Manila jacket, pale ruled insert, fabric spine with brass eyelets.
    p.box(10, 2, 157, 11, "m5")
    p.box(10, 1, 157, 1, "m6")
    p.box(2, 12, 205, 177, "m3")
    p.box(2, 12, 205, 14, "m4")
    p.box(8, 12, 158, 12, "m5")
    p.box(2, 15, 6, 176, "t0")
    p.box(2, 15, 5, 176, "t1")
    p.box(2, 15, 2, 176, "t2")
    for y in (31, 90, 149):
        p.stamp(2, y, (".HH.", "HBBG", "GBBG", ".DD."),
                dict(H="b4.5", B="s0", G="b3", D="b1"))
    # Preserve the original rules, double rubber stamp and photograph
    # outlines. Lift the stock so the generated sepia captions read.
    p.box(8, 15, 204, 176, "m2")
    p.box(7, 14, 203, 175, "m5")
    p.box(7, 14, 202, 14, "m6")
    p.box(7, 15, 7, 175, "m6")
    p.box(8, 15, 202, 66, "m5.5")
    p.box(8, 102, 202, 174, "m5.5")
    for y in (29, 38, 47, 56, 65, 74, 83, 92, 101, 110, 119, 128, 137, 146, 155, 164, 173):
        p.box(60 if y <= 65 else 10, y, 173 if y <= 38 else 199, y,
              "d2" if y in (29, 101) else "k3")
    # The indexing band and two narrow painted dividers peek above the file.
    p.box(161, 11, 184, 13, "t1")
    p.box(161, 11, 184, 11, "t2")
    p.box(186, 11, 201, 13, "d1")
    p.box(186, 11, 201, 11, "d2")
    for y in range(10):
        p.box(198, 170+y, 207-y, 170+y, "m1")
        if y < 9:
            p.box(198, 170+y, 206-y, 170+y, "m4")
            p.dot(198, 170+y, "m6")
    p.box(198, 170, 206, 170, "m6")


def _photo(p, im):
    # Re-ink the existing clip in brass in BOTH the file and overdraw sprite.
    p.im.paste(im.crop((10, 20, 55, 65)), (10, 20))
    p.im.paste(im.crop((45, 14, 53, 20)), (45, 14))
    p.bevel(12, 22, 51, 61, "t0", "t3", "t2")
    p.box(13, 23, 50, 24, "t2.5")
    p.box(13, 25, 14, 57, "t2.5")
    p.box(13, 57, 50, 60, "t2")
    p.box(13, 57, 50, 57, "t2.5")
    for y in (28, 34, 40, 46, 52):
        p.box(14, y, 18 if y in (28, 40, 52) else 16, y, "t1.5")
    for y in range(20):
        for x in range(7):
            if im.getpixel((216+x, y))[3]:
                metal = "b3" if x in (2, 4) else "b4"
                if x == 6 or y == 19:
                    metal = "b1.5"
                elif y < 2 or y in (6, 7):
                    metal = "b5"
                p.dot(45+x+1, 14+y+1, "t1" if y >= 7 else "m2")
                p.dot(216+x, y, metal)
    sprite = p.im.crop((216, 0, 223, 20))
    p.im.paste(sprite, (45, 14), sprite)
    # Keep the jar seal intact, including thin areas where the ink broke.
    for y in range(15, 38):
        for x in range(176, 199):
            ink = im.getpixel((x, y))
            if ink[:3] in (p.colors["d1"], p.colors["d2"]):
                p.im.putpixel((x, y), ink)


def _directory(p):
    # These tabs butt against the code-drawn grey Sequencer panel.
    # Rows 22..24 of the selected tabs must retain the exact join.
    for x in (0, 26, 52):
        y = 1 if x == 0 else 0
        p.box(x+4, y+1, x+21, y+3, "s0" if x == 0 else "t0")
        p.box(x+5, y+1, x+20, y+2, "s2" if x == 0 else "t1")
        p.box(x+6, y+1, x+18, y+1, "s4" if x == 0 else "t2")
        if x:
            p.box(x+10, y+1, x+15, y+3, "b2")
            p.box(x+10, y+1, x+14, y+2, "b4")
            p.box(x+11, y+1, x+12, y+1, "b5")
    p.bevel(32, 32, 37, 46, "t3", "t1", "t0")
    p.bevel(38, 32, 43, 46, "s4", "s3", "s1")
    for x in (32, 38):
        for y in (37, 39, 41):
            p.box(x+1, y, x+4, y, "b4" if x == 32 else "s2")
    p.box(1, 71, 14, 71, "m6")
    p.box(10, 72, 13, 77, "t0")
    p.box(10, 72, 12, 76, "t1")
    p.box(10, 72, 12, 72, "t2")
    p.box(11, 74, 11, 75, "b4")
    # Redaction stays solid, and the four 6-square status marks never
    # leave their assigned corners.
    p.box(4, 50, 8, 50, "s0")
    p.dot(1, 109, "R2")
    p.dot(27, 107, "s5")
    p.dot(27, 108, "t4")
    p.dot(30, 110, "t1")
    p.dot(44, 98, "b2.5")
    p.dot(45, 98, "b2")
    p.dot(50, 99, "t2")
    p.dot(51, 99, "t3")


def _chips(p, im):
    # Both language rows. Original face colours and all text, including
    # the long shadows on the dark department tags, are preserved.
    for y in (0, 16):
        for x in range(0, 240, 16):
            p.box(x+1, y, x+6, y, "s1")
            p.box(x+7, y, x+10, y, "s0")
            p.dot(x+2, y+1, "e5")
            p.dot(x+3, y+1, "e4")
            p.im.putpixel((x+10, y+1), im.getpixel((x+10, y+2)))
            p.im.putpixel((x+1, y+10), im.getpixel((x+1, y+9)))
            p.box(x+8, y+10, x+10, y+10, "s1")
            p.box(x+9, y+10, x+10, y+10, "s0")


def _ghost(p):
    # Printer's empty-slot DNA silhouette, shallow incised lip and rungs.
    p.box(4, 0, 11, 0, "t0")
    p.box(6, 14, 9, 14, "s1")
    for y in (4, 8, 12):
        p.box(6, y, 9, y, "s1")
    for x, y in ((9, 5), (8, 6), (7, 7), (6, 9), (7, 10), (8, 11)):
        p.dot(x, y, "t0")


def _notice(p, number, baseline):
    # Porcelain face. The rule and the original ink/pictograms are
    # laid back over the surface after the screw heads have been seated.
    p.box(0, 8, 47, 47, "e4")
    p.box(0, 8, 47, 8, "e2")
    p.box(0, 9, 0, 46, "t1.5")
    p.box(1, 9, 1, 46, "e5")
    p.box(46, 9, 46, 46, "e3")
    p.box(47, 8, 47, 47, "t0")
    # On full-height captions the enamel runs to the cut edge. Smaller
    # bottom screws leave a clear column beside the wide Portuguese lines.
    if baseline < 46:
        p.box(0, 47, 46, 47, "t1")
    else:
        p.dot(0, 47, "t1.5")
    # Enamelled warning strip with two inset, inward-facing chevrons.
    p.box(0, 0, 47, 6, "w2")
    p.box(0, 0, 47, 0, "w3")
    p.box(0, 6, 47, 6, "w1.5")
    for y in range(7):
        run = 3-abs(y-3)
        for x in (0, 4):
            p.box(x+run, y, x+run+1, y, "s0")
            p.box(46-x-run, y, 47-x-run, y, "s0")
    for x in (1, 44):
        for y in (9, 44):
            if y == 44 and baseline >= 43:
                p.stamp(1 if x == 1 else 45, 45, ("HL", "BS"),
                        dict(H="b5", L="b3.5", B="b2", S="s0"))
            else:
                p.stamp(x, y, ("HLB", "LDB", "BDS"),
                        dict(H="b5", L="b3.5", B="b2", D="b1", S="s0"))

    # Hand-set spot colours inside the existing line art. Both languages
    # share the same coordinates in safety_placard/placard_text.py.
    if number == 21:  # suspicious sand
        p.box(5, 20, 17, 27, "m5")
        p.box(5, 20, 17, 20, "m6")
        p.box(5, 27, 17, 27, "m4")
        p.box(14, 22, 16, 22, "m4.5")
        p.box(7, 24, 10, 24, "m4.5")
    elif number in (22, 23):  # smiling ghast in both instructions
        x, right = (8, 23) if number == 22 else (6, 16)
        p.box(x, 10, right, 16, "a6")
        p.box(x, 16, right, 16, "a3")
        p.box(right, 11, right, 16, "a2")
        if number == 23:  # glass and saline
            p.box(30, 11, 40, 21, "t4")
            p.box(30, 19, 40, 21, "t3")
            p.box(31, 11, 31, 14, "e5")
            p.box(32, 12, 38, 18, "m5")
    elif number == 27:
        p.box(34, 10, 36, 10, "b4")  # coin
    elif number == 29:
        p.box(27, 10, 33, 12, "e5")  # letter
        p.box(24, 20, 37, 20, "b4")  # lip of the in-tray


def _picket(p, number, lang, baseline):
    # Corrugated card under packing tape. Marks stay at the cut ends,
    # keeping even the accented last lines clear of the folds.
    p.bevel(0, 0, 47, 31, "m3", "m5.5", "m2")
    p.box(1, 1, 46, 1, "m6")
    p.box(1, 2, 1, 30, "m6")
    p.box(46, 2, 46, 30, "m4.5")
    p.box(2, 30, 45, 30, "m4.5")
    for x, y, n in ((1, 10, 2), (43, 13, 3), (41, 14, 4), (2, 26, 4),
                    (5, 2, 8), (31, 29, 6), (19, 30, 4), (7, 29, 3)):
        p.box(x, y, x+n-1, y, "m5")
    # Copper workforce uses copper tape, the others oxide red and buff.
    tape = ("c7", "c4", "c1") if number >= 6 else ("f3", "d2", "d1")
    for y in range(10):
        for x in range(10):
            d = x+y
            if 3 <= d <= 8:
                p.dot(x, y, (*tape, tape[1], tape[2], "m3.5")[d-3])
            if 3 <= d <= 7:
                p.dot(47-x, y, ("m4", "m3", "m3", "m2", "m4")[d-3])
    # Two uneven marker strokes on the short slogans. Skip this accent
    # whenever the last line or a cedilla needs the room.
    strokes = {("en_us", 0): (10, 35, 27), ("en_us", 1): (6, 42, 27),
               ("en_us", 4): (10, 37, 26), ("en_us", 5): (11, 36, 24),
               ("en_us", 8): (12, 36, 29), ("pt_br", 1): (11, 37, 24),
               ("pt_br", 5): (11, 36, 24)}
    if (lang, number) in strokes:
        start, stop, y = strokes[lang, number]
        p.box(start, y, stop-3, y, "d2")
        p.box((start+stop)//2, y-1, stop, y-1, "d2")
    # The cedilla in ALMOÇO reaches y30. Leave fresh card below the
    # bottom line and put the small corner fold aside on tight layouts.
    if baseline >= 28:
        p.box(1, 29, 46, baseline+1, "m5.5")
    else:
        p.stamp(42, 26, (".....L", "....LD", "...LMD", "..LMMD", ".LMMDD", "LDDDDD"),
                dict(L="m6", M="m4", D="m2"))


def paint(key, im, colors, root):
    p = _Sheet(im, colors)
    if key.startswith(("picket/", "placard/")):
        number = int(key.rsplit("_", 1)[1][:-4])
        baseline = max(y for y in range(im.height) for x in range(im.width)
                       if im.getpixel((x, y))[:3] == colors["r1"])
        if key.startswith("placard/"):
            _notice(p, number, baseline)
            stock = ("w2", "e3", "s1", "s3", "s5")
        else:
            _picket(p, number, key.split("/")[1], baseline)
            stock = ("m1", "m2", "m3", "m5", "m6")
        substrate = {colors[k] for k in stock}
        for y in range(im.height):
            for x in range(im.width):
                ink = im.getpixel((x, y))
                if ink[:3] not in substrate:
                    p.im.putpixel((x, y), ink)
    elif key == "gui/separation_chair.png":
        _chair(p)
    elif key == "gui/jar.png":
        _jar(p)
    elif key == "gui/personnel_file.png":
        _file(p)
        _photo(p, im)
    elif key == "gui/directory.png":
        _directory(p)
    elif key == "gui/lab_chips.png":
        _chips(p, im)
    elif key == "gui/template_ghost.png":
        _ghost(p)
    else:
        # HUD scanlines and static encode their patterns in both RGB and alpha.
        return im.copy()

    alpha = im.getchannel("A")
    p.im.paste(im, mask=alpha.point([255]*255 + [0]))
    return p.im
