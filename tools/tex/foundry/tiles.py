"""Standalone 16 px Foundry tiles, including compatibility faces and small UV sheets.

Coordinates follow the painted face. Dots leave the layer underneath in place.
The storage block is rolled metal, without a machine rim. Most lab instruments
share two pressed enamel rails set on dark petrol feet. Their top views instead
show a continuous lip around the working part. Small sheets keep the original
cutouts, vertex tint masks, liquid levels and indicator positions.
"""

# One character per texel. The steel and petrol ramps include half steps.
_KEY = {}
for _chars, _ramp in (
    ("0123456789h", "s0 s0.5 s1 s1.5 s2 s2.5 s3 s3.5 s4 s4.5 s5"),
    ("abcdef", "e0 e1 e2 e3 e4 e5"),
    ("ABCDEF", "b0 b1 b2 b3 b4 b5"),
    ("TUVWXYZ", "t0 t0.5 t1 t1.5 t2 t3 t4"),
    ("ijklmnop", "c0 c1 c2 c3 c4 c5 c6 c7"),
    ("qrst", "r0 r1 r2 r3"),
    ("uvw", "w1 w2 w3"),
    ("KLMNO", "y0 y1 y2 y3 y4"),
    ("GHIJ", "G0 G1 G2 G3"),
    ("RSPQ", "R0 R1 R2 R3"),
    ("!@#$%", "v0 v1 v2 v3 v4"),
    ("()-=+", "f0 f1 f2 f3 f4"),
    ("<>{}", "j0 j1 j2 j3"),
    ("^~", "l2 l3"),
):
    _KEY.update(zip(_chars, _ramp.split()))


class _Tile:
    def __init__(self, im, colors):
        self.out = im.copy()
        self.pix = self.out.load()
        self.inks = {glyph: colors[key] for glyph, key in _KEY.items()}

    def stamp(self, x, y, *rows):
        for v, row in enumerate(rows, y):
            for u, ch in enumerate(row, x):
                if ch != ".":
                    a = self.pix[u, v][3]
                    if a:
                        self.pix[u, v] = (*self.inks[ch], a)

    def fill(self, x, y, w, h, ch):
        self.stamp(x, y, *([ch * w] * h))

    def screw(self, x, y):
        self.stamp(x, y, "74", "41")

    def warning(self, y, height):
        for i in range(height):
            pair = "ws" if i == 0 else "uq" if i == height - 1 else "vr"
            self.stamp(0, y + i, "".join(pair[((x + i) // 2) % 2] for x in range(16)))

    def case(self, top=False):
        s = self.stamp
        self.fill(0, 0, 16, 16, "c")
        s(0, 0, "aeeeeeddddddddba", "dffeeddddddddecb", "debbbbbbbbbbbbcb")
        self.fill(0, 2, 1, 12, "d")
        self.fill(1, 3, 1, 11, "e")
        self.fill(2, 3, 1, 11, "b")
        self.fill(14, 3, 1, 11, "d")
        self.fill(15, 2, 1, 12, "a")
        s(0, 4, "ef", "ef", "ed")
        if top:
            s(0, 13, "debcdddddddddcca", "cddccccccccddcba", "abaaaaaaaaaaaaaa")
        else:
            s(0, 13, "baccccccccccacba", "VXXWWWWVVVVVVVVU", "TUUUVUUUTTTTTTTT")

    def deck(self):
        s = self.stamp
        self.fill(0, 0, 16, 16, "U")
        s(0, 0, "UWWWWVVVWWVVVVUT", "VYYXXWWWXWWWWVUT", "VWTTTTTTTTTTTTUT")
        self.fill(0, 2, 1, 12, "V")
        self.fill(1, 3, 1, 11, "W")
        self.fill(2, 3, 1, 11, "T")
        self.fill(15, 1, 1, 15, "T")
        s(0, 13, "VWWVVVVVWWVVVVUT", "UVVUUUUUVVUUUUUT", "TTTTTTTTTTTTTTTT")

    def hub(self):
        self.stamp(5, 5, ".1111.", "1TqqT1", "1q..q1", "1q..q1", "1TqqT1", ".3333.")
        self.stamp(7, 7, "ON", "NM")


def _rolled_steel(t):
    # A broad, broken reflection travels up to the right through horizontal
    # patches of brushed metal. Low-contrast ends meet the next block.
    t.stamp(0, 0,
            "8hh9998888889887",
            "8887777777899886",
            "8777777788877776",
            "7777777887777776",
            "7666677777777766",
            "7777888777777666",
            "7778887776666666",
            "7788777777777776",
            "7777777666666776",
            "7777777666677776",
            "7777777777777766",
            "7777777777766666",
            "6677666666777776",
            "7777777777666666",
            "7777666666667776",
            "5555555555555554")


def _badge(t):
    # Keep the tintable 3x2 card and two-column cord byte-identical.
    for grade, (x, y) in enumerate(((0, 0), (0, 10), (5, 10), (7, 5))):
        t.stamp(x, y, ".8h4.", "ts6sr", "s...r", "s...r", "rrrqr")
        if grade:
            t.stamp(x, y + 4, "DECCB")
        if grade >= 2:
            t.stamp(x, y + 1, "FE.DB")
        if grade == 3:
            t.stamp(x, y + 2, "D...B", "C...B")
    t.stamp(9, 0, "PPS", "QES", "PSR", "S.R", "R.R")


def _bowl(t):
    # Five 3x3 islands. The broth covers 0, 1, 3, 6 and 9 texels.
    for i in range(5):
        t.stamp(i*3, 0, "dde", "cbd", "eef")
    t.stamp(4, 1, ")")
    t.stamp(6, 1, "))-")
    t.stamp(9, 1, ")--", "-==")
    t.stamp(12, 0, ")--", "--=", "-=+")
    t.stamp(0, 3, "edcddc...ccbecc")
    t.stamp(12, 3, ")")
    t.stamp(0, 4, "DVT...WVVU", "......VUUT")
    t.stamp(0, 6, "XWVTUT-", "VUVTTT9", "VTVTTTh", "VVUTTT")
    t.stamp(8, 6, "-58)8", ")43")


def _platform(t, name):
    s = t.stamp
    t.deck()
    if name == "gantry_side":
        # The side sees v=10..15, the underside sees the entire tile.
        t.fill(2, 2, 12, 7, "2")
        s(3, 3, "7544444443", "5344444442", "5333333332", "5333333332", "5433333332")
        s(0, 9, "1111111111111111")
        t.warning(10, 3)
        s(0, 13, "8766555566665554", "3333222222222232", "1000000000000001")
    elif name == "gantry_top":
        t.warning(0, 2)
        t.warning(14, 2)
        t.fill(2, 2, 12, 12, "0")
        t.fill(3, 3, 10, 10, "3")
        s(3, 3, "8754225476", "7534..4353", "534....432")
        s(3, 10, "234....432", "5434..4342", "4434224332")
        t.hub()
    elif name == "cradle_side":
        # The indicator bank must fit entirely in the visible last five rows.
        t.fill(2, 2, 12, 8, "3")
        t.fill(3, 3, 10, 6, "4")
        t.fill(7, 3, 2, 8, "n")
        t.fill(8, 3, 1, 8, "k")
        s(0, 11, "ed1111dc1111111b", "dd0JI0ccXY00WX0a",
          "cc3223cc2200223a", "WXXWWVVVVVVWWVVU", "TTTTTTTTTTTTTTTT")
    elif name == "cradle_top":
        s(2, 2, "UT00000000TU", "T0TUUUUUUT0T", "0TVWYYXWWVT0",
          "0UYZWWVVVWU0", "0UXXVVVVWXU0", "0UWVVUUVVXU0",
          "0UWVUUVVVWU0", "0UVVVVVWXWU0", "0UVWWWXXWVU0",
          "0UVVWWWWVVU0", "T0UUUUUUUU0T", "UT33333333TU")
        s(0, 6, "120", "npm", "ljj", "0TU")
        s(13, 6, "021", "mno", "jik", "UT0")
    elif name == "charging_dock_bottom":
        t.fill(0, 0, 16, 16, "2")
        t.fill(1, 1, 14, 14, "3")
        for x in (1, 12):
            for y in (1, 12):
                s(x, y, "ssr", "srr", "rrq")
        for y in (5, 7, 9):
            s(4, y, "10000001", "45555554")
    elif name == "charging_dock_side":
        t.fill(2, 3, 12, 9, "2")
        for y in (4, 7):
            s(3, y, "1111111111", "5444444443")
        s(0, 11, "1000000000000001", "9988888777788885",
          "UT0NM00NM00NM0TU", "TT0LK00LK00LK0TT", "1000000000000001")
    elif name == "charging_dock_top":
        s(3, 3, "0000000000", "0KLKLLKLK0", "0KMKLLKMK0", "0KLLMMLLK0",
          "0KLMONMLK0", "0KLMNMMLK0", "0KLLMMLLK0", "0KMKLLKMK0",
          "0KLKLLKLK0", "0444444440")
        for x in (1, 13):
            s(x, 6, "0A", "ED", "DC", "BA")


def _instruments(t, name):
    s = t.stamp
    if name in ("machine_side", "chair_steel"):
        t.deck()
    elif name != "chair_cushion":
        t.case(name.endswith("_top"))
    if name == "lab_side":
        # Three down-facing, folded enamel louvres and a latch.
        t.fill(3, 3, 10, 10, "b")
        for y in (4, 7, 10):
            s(4, y, "eedddddd", "cbbbbbba", "a111111a")
        t.screw(2, 2)
        t.screw(12, 2)
    elif name == "machine_side":
        s(3, 3, "bbbbbbbbba", "bddddddddc", "bdeedddddc", "bddddddddc",
          "bdddddddcc", "bddddddccc", "bddddccccc", "bccccccccc", "baaaaaaaba", "TTTTTTTTTT")
        s(6, 9, "aBAa", "BEDB", "BCCB", "T00T")
    elif name == "body_locker_front":
        s(2, 1, "100000000001", "0UWWVVVVVVU0", "0WfYXXWWXfV0",
          "0YXW8775VWU0", "0XWV6TT4UVU0", "0VVU6453UVU0",
          "0VV655554UQP", "0VU4TXXT3UPS", "0VU4TTTT3UT0",
          "0UU463352UT0", "0VU45TT52TU0", "0Vf44UU42fV0",
          "0UVWWVVWWVU0", "133333333331")
    elif name == "body_printer_front":
        s(3, 2, "1000000001", "0VVUUUUVV0", "0YZUV+=UX0",
          "0XVVV=-VU0", "0XUV++==U0", "0VUV===-U0",
          "0VVU===-U0", "0VVU=---U0", "0UUU=-=-U0",
          "0VVU=-=-U0", "0XWU-)-)V0", "1444444441")
    elif name == "body_printer_top":
        s(2, 2, "100000000001", "0T)------)T0", "0)-=++====)0",
          "0-=++=====-0", "0-=+==----=0", "0-===-))--=0",
          "0-==--))--=0", "0-=------=-0", "0-==----==-0",
          "0)--=====--0", "0T)------)T0", "144444444441")
    elif name == "centrifuge_front":
        # Speedometer with a red needle tip, brass legend and green run lamp.
        s(3, 2, "TTTTTTTTTT", "UFEDDDUJI0", "UDCCBCUIH0", "TTTTTTTTTT")
        s(3, 6, "..764443..", ".74eeed42.", "16efedSdb0", "14eeercdc0",
          "04ddrddcb0", ".1ccccc10.", "..100001..")
    elif name == "centrifuge_top":
        s(2, 2, "...a0000a...", "..16888751..", ".1841111340.", "063144443230",
          "084466664420", "07246ED64410", "05346CB64310", "044466664320",
          "024344443230", ".0231111230.", "..02444320..", "...a0000a...")
        for x, y in ((4, 4), (10, 4), (4, 10), (10, 10)):
            s(x, y, "VT", "TU")
    elif name == "dna_sequencer_front":
        # Retain the base readout, including column order and relative peaks.
        t.fill(2, 2, 12, 8, "0")
        t.fill(3, 3, 10, 6, "T")
        for i, height in enumerate((3, 5, 7, 4, 6, 3, 5, 7, 4, 6)):
            bar, tip = ("HI", "MN", "DE", "SP")[i % 4]
            t.fill(3+i, 9-height, 1, height, bar)
            s(3+i, 9-height, tip)
        for x in (3, 9):
            s(x, 10, "a000", "8875", "5332", "baaa")
    elif name == "dna_sequencer_top":
        t.fill(3, 3, 10, 10, "U")
        s(3, 3, "1111111111", "1888888861", "0666666650", "0UXWWWXVU0",
          "0VMNNNMKV0", "0ULMMLLLU0", "0UWWXXWVU0", "0888777750", "0533333320", "0000000000")
    elif name == "gene_splicer_front":
        s(3, 2, "1000000001", "0!%@@@@I!0", "0!!$!!I!!0", "0!!!#I!!!0",
          "0!!!I#!!!0", "0!!I!!$!!0", "0!I@@@@%!0", "1000000001")
        s(4, 10, "a000000a", "1PSSSSS0", "0SRRRRR0", "baaaaaab")
    elif name == "gene_splicer_top":
        t.fill(2, 4, 12, 8, "2")
        for x, tube in zip((2, 6, 10), ("$#", "IH", "NM")):
            s(x, 3, "a870", "0980", "0fY0", "0ZW0",
              "0"+tube+"0", "0"+tube+"0", "0"+tube+"0",
              "0"+tube+"0", "0430", "0770", "b22a")
    elif name == "injection_rig_front":
        s(4, 2, "16666661", "0UWWVVU0", "0YWWVVV0", "0Y%$$#V0", "0W$$##U0",
          "0V###@U0", "0EDDDCC0", "TT1661TT", "TTTh6TTT", "TTTh6TTT", "TTT66TTT")
        s(3, 13, "0PSSSSSSR0", "TRRRRRRRRT")
    elif name == "injection_rig_top":
        t.fill(5, 2, 6, 12, "U")
        s(5, 2, "100001", "067542", "059842", "054332", "038720",
          "039720", "039720", "039720", "039720", "154332",
          "0EDCC0", "0BAAA0", "..h5..")
    elif name == "saline_mixer_front":
        s(3, 3, "1000000001", "0^~~^^^~^0", "0X~XXWWWX0", "0XXXW^WWV0", "0VVWWVVVU0",
          "1333333331")
        s(3, 10, "0000000000", "0JIIHGGGG0", "0TTTTTTTT0")
    elif name == "saline_mixer_top":
        s(3, 3, "1000000001", "0VXXXXWWV0", "0X~~^^XXX0", "0X~XXWWXX0", "0X^WUUW^X0",
          "0X^WUVW^X0", "0XXWWWX^V0", "0WXXXX^WV0", "0VWWWWWVV0", "1444444441")
    elif name == "excision_head":
        s(3, 3, ".10000001.", "10!!!!!!00", "0!@####@!0", "0!#%%$$#!0", "0!#%$$$#!0",
          "0!#$$$##!0", "0!##$$##!0", "0!@####@!0", "01!!!!!!00", ".13333331.")
        for y in (1, 13):
            s(6, y, "FEDC", "CBBA")
    elif name == "chair_steel":
        t.fill(0, 2, 16, 3, "5")
        s(0, 2, "8877777666677775")
        t.fill(0, 5, 16, 1, "0")
        t.warning(6, 4)
        t.fill(0, 10, 16, 3, "4")
        s(0, 10, "8888777777788876")
        for y in (3, 11):
            t.screw(2, y)
            t.screw(12, y)
    elif name == "chair_cushion":
        t.fill(0, 0, 16, 16, "T")
        for x in (1, 6, 11):
            s(x, 1, "WYXW", "XWWV", "WWVV", "WVVV", "WVVV", "VWUU", "VUTU",
              "VVWU", "WVVV", "WVVV", "VVVV", "VVVU", "VVUU", "UUUU")
    else:
        raise ValueError(f"Unknown tile {name}")


def _metal(t, name):
    s = t.stamp
    if name in ("mast_pole", "mast_pole_gold"):
        # One continuous shaft under rolled couplers. Matching steel/brass tiers.
        bars = ("5679987776554433", "777hh98887776654", "4567866555444333", "2344443333222221")
        table = str.maketrans("123456789h", "ABBBCCDDEF") if name.endswith("gold") else {}
        for y in (0, 8):
            s(0, y, bars[1].translate(table), bars[3].translate(table))
            for j in range(2, 8):
                s(0, y+j, bars[2 if j in (2, 7) else 0].translate(table))
    elif name == "mast_dish":
        t.case(True)
        s(2, 2, "...a8888a...", "..78877776..", ".7899999876.", "689888888754",
          "699875548854", "69975QP47854", "68874PS47854", "688744447864",
          "578877778865", ".5788888875.", "..56888865..", "...455554...")
    elif name == "tesla_ball":
        # Reflected window in the silver upper face and a dark horizon below.
        s(0, 0, "6667788887777665", "6677899999887765", "67789hhhhh988765", "6789hheeehh88765",
          "6789hefee9998775", "6789hefeh8887765", "678999h987776665", "6677888877665554",
          "5566666655544433", "3344433322222222", "2233333322222222", "3344444443333332",
          "3445555554444433", "4555666666555544", "5557777776666554", "5667777777766655")
    elif name == "tesla_coil":
        # Small pitch change where the winding crosses from one face to the next.
        for y in (0, 4, 8, 12):
            s(0, y, "lmnooppokjjjjiii", "jklmnnmnonmllkkk", "lmnooppomllkkjii", "iijklllllkjjiiii")
    elif name == "galvanic_pile_side":
        for y in (0, 4, 8, 12):
            s(0, y, "lnnopponnmmlkkkj", "ikkmnnmlllkjjjji",
              "4557887766665543", "2334444433332221")
        for x, y in ((4, 6), (11, 10), (7, 14)):
            s(x, y, "I", "G")
    elif name in ("galvanic_pile_top", "leyden_cap"):
        s(0, 0, "knnooooppoonnmlj", "monnnnnoonnmmmli", "nonnnnoonnmmlkli",
          "nnnnooonnmmlkkli", "mnnoponnnmlkklli", "mnoponnnmmlkllli",
          "mnoponmmmlllllli", "moonnmmllllllmli", "nonnmmlllllllmli",
          "mnnmmlllllmmlmli", "mnnmlllllmmlmmki", "mnmmlllmnnlllmki",
          "lmmlllmnnnlllmki", "kmlllmnnmmmmmlki", "kllllllllllllkji", "ijjjjjjjjjjjjjii")
        if name == "galvanic_pile_top":
            s(3, 3, "...FEED...", "..ECBBBC..", ".EBiiiiiC.", "ECiklllkiB", "ECikFEjkiB",
              "DBijDCjkiB", "DBijkkjjiB", ".CBiiiiiB.", "..CBBBBB..", "...BBBA...")
        else:
            s(5, 5, ".ABBB.", "AEEDCB", "BD433B", "BC532A", "ABBBAA", ".AAAA.")
            for x in (2, 12):
                s(x, 2, "ED", "CB")
                s(x, 12, "ED", "CB")
    elif name in ("turret_base", "mount_plate"):
        s(0, 0, "DEEEFFEEEEEDDDDC", "CDDDDEEDDDDDDCCB", "CDDDDEDDDDCCCCCB",
          "DDDDEDDDCCCCCDCB", "DDDEDDDCCCCCDDCB", "DDEDDDCCCCCDDDCB", "CDDDDCCCCCDDDCCB",
          "CDDDCCCCCDDDCCCB", "CDDCCCCCDDDCCCCB", "CCCCCCCDDDCCCCCB", "CCCCCCDDDCCCCCCB",
          "CCCCCDDDCCCCCCCB", "CCCCDDDCCCCCCCCB", "CCCDDDCCCCCCCCCB", "CCCDDCCCCCCCCCCB",
          "BBBBBBBBBBBBBBBA")
        if name == "mount_plate":
            # Five light studs preserved on the small nameplate.
            s(2, 2, "BAAAAAAAAAAB", "AqrrrrrrrrrA", "AqFrErErErEA",
              "AqrrrrrrrrrA", "ABBBBBBBBBBA", "CDDDDDDDDDDC")
            s(5, 10, "BAAAAB", "Daaaac", "cfeedb", "CBBBBC")
        else:
            s(0, 10, "BAAAAAAAAAAAAAAB", "VWWXXWWVVVWWVVVU", "UVVVVVVUUUVVVUUT",
              "TTTTTTTTTTTTTTTT", "CCCDDCCCCCCCCCCB")
            for x in (2, 12):
                t.screw(x, 3)
    elif name == "turret_ring":
        s(0, 0, "7789999988888776", "5667777776666655", "4455555555555544",
          "3344444444443333", "2233333333332222", "1111111111111111",
          "6666666666666666", "0550550550550550", "0330330330330330",
          "1111111111111111", "7778888877777666", "6666777776666555",
          "5555555555555555", "4444444444444444", "3333333333333333", "2222222222222222")


def _glass(t, name):
    s = t.stamp
    if name == "leyden_jar":
        t.fill(0, 0, 16, 16, "V")
        t.fill(0, 0, 1, 16, "Y")
        t.fill(15, 0, 1, 16, "U")
        t.fill(7, 0, 1, 8, "o")
        t.fill(8, 0, 1, 8, "k")
        s(1, 1, "...ZY", "..ZY", ".YY", ".Y")
        s(1, 8, "noppnonnnoonml", "lmnoonnmllkkkj", "lmnoonmllkkkjj",
          "lmnonnmmlkkjjj", "lmnnnmmllkkjjj", "klnnnmmlkkjjji", "klmmmllkkkjjji", "ijjjjjjjjjjiii")
    elif name == "leech_jar":
        t.fill(0, 0, 16, 9, "Z")
        t.fill(0, 0, 16, 1, "Y")
        t.fill(0, 0, 1, 9, "Y")
        t.fill(15, 0, 1, 9, "X")
        s(1, 1, "...fe", "..fe", ".ee", ".e")
        s(0, 9, "}{{}}}{{{}}}{{{{", "{}}{>>>>>>>>>>{{", ">{{>>>>>>>>>>>>{",
          ">{{>>><<>>>>>><<", ">>>>>><<<<<<<<<<", ">><<<<<<<<<<>>>>", "<<<<<<<<<<<<<<<<")
        for x, y in ((3, 11), (8, 12), (11, 10), (5, 13), (12, 13)):
            s(x, y-1, "...(", "qrq")
    elif name == "leech_jar_lid":
        t.deck()
        s(3, 3, "7555555554", "5988777763", "5877766663", "5766667763",
          "5766677763", "5666776663", "5667766663", "5677666663", "5666666663", "4444444443")
        for x in (5, 9):
            for y in (5, 9):
                s(x, y, "00", "38")
        for x in (1, 13):
            s(x, 6, "ED", "DC", "CB", "BA")


def _electrical(t, name):
    s = t.stamp
    t.deck()
    if name in ("array_front", "array_top"):
        # The nine cells line up through the two faces.
        for y in (2, 6, 10):
            for x in (2, 6, 10):
                if name == "array_top":
                    s(x, y, "0))0", ")-=)", ")-)0", "3552")
                else:
                    s(x, y, "0TT0", "TNMT", "TLKT", "1552")
    elif name == "socket_top":
        s(2, 2, ".1000000001.", "10nppoonnm00", "0noollllmmk0", "0po000000lk0",
          "0ol0....0lj0", "0nl0....0lj0", "0nl0....0lj0", "0ml0....0lj0",
          "0ml000000lj0", "0mllkkkkkkj0", "10jjjjjjji00", ".1000000001.")
        t.hub()
    elif name == "socket_side":
        t.fill(1, 1, 14, 13, "2")
        for x in (1, 10):
            for y in (1, 10):
                s(x, y, "1001", "0QP0", "0PS0", "1441")
        s(0, 6, "000000QP00000000", "nooppnPSnommlllk", "mllmmkijlllkjjji", "1000000000000001")
    elif name == "jammer":
        s(2, 2, "000000000000", "0qqqqqqqqqq0", "0qPqPqPqPqq0",
          "0qqSqSqSqSq0", "0qqqqqqqqqq0", "155555555551")
        for x in (3, 6, 9, 12):
            s(x, 9, "70", "60", "60", "50", "30")


def _placard(t, n):
    # Two caution rails leave a quiet ivory field for the 12 original notices.
    s = t.stamp
    t.fill(0, 0, 16, 16, "e")
    t.fill(0, 0, 1, 16, "3")
    t.fill(15, 0, 1, 16, "1")
    t.warning(0, 2)
    t.warning(14, 2)
    s(0, 2, "3cddddddddddddc1")
    s(0, 13, "3cddddddddddddc1")

    def head(x, y):
        s(x, y, "ABBB", "+rr=", "++==", "===-")

    if n == 0:  # Secure all heads
        head(4, 5)
        s(8, 5, "..00", ".0..0", ".0..0", "4EDDC", "4DrDC", "4CCCB")
    elif n in (1, 7):  # Shaking / clean jars
        s(5, 3, "0WXXV0", "VYZZXV", "XZZZZV", "X....V", "X....V", "X....V",
          "V....V", "UWWWWU", "0EDCC0", "0TTTT0")
        head(6, 6)
        if n == 1:
            s(2, 5, ".0", "0.", "0.", ".0", "0.", "0.", ".0")
            s(12, 5, "0.", ".0", ".0", "0.", ".0", ".0", "0.")
        else:
            s(2, 3, ".D.", "DFD", ".D.")
            s(11, 6, ".D.", "DED", ".D.")
    elif n == 2:  # Zero incident-free days
        s(5, 4, ".0000.", "00..00", "00..00", "00..00", "00..00", "00..00", "00..00", ".0000.")
    elif n == 3:
        head(3, 7)
        s(8, 4, ".000.", "00.00", "...00", "..00.", ".00..", ".....", ".00..")
    elif n == 4:  # Blade
        for i in range(7):
            s(3+i, 10-i, "4871")
        s(2, 10, "BB1", "BD7", "BC")
        s(9, 3, "..21")
    elif n == 5:
        s(5, 4, "4hhhh4", "4XXXX4", "4X^^X4", "4VXXV4", "4VXXV4", "4VXXV4", "4VVVV4", "144441")
        for i in range(8):
            s(3+i, 4+i, "PP")
            s(11-i, 4+i, "PP")
    elif n == 6:  # Headless employee
        s(4, 4, ".VV..VV.", "VVVDDVVV", "UTVVVVTU", "UTVVVVTU", "UTUUUUTU",
          "..3333..", "..3..3..", "..0..0..", ".00..00.")
    elif n == 8:  # Telekinesis
        s(2, 4, ".P....DEDC.", "P.....CBBCP", "......CBBC.", "...#..BAAA.", "+==...#....",
          "++==.#.....", "+--........", ".........P.")
    elif n == 9:  # Company property
        s(3, 4, ".UUV..VUU.", "VVVVDVVVVV", "VTVVUVVUTV", "UTVVVVVUTU", "..000000..",
          "..0DEDC0..", "..0CCCB0..", "..000000..")
    elif n == 10:  # Fire
        s(2, 4, "...P..", "..PP..", ".PPS.P", ".PDPPS", "SPEDPS", "PDEDPS", "PWEEDR", ".PPSR.")
        head(9, 7)
    elif n == 11:  # Dolores
        s(2, 5, "...000000...", ".00hhMMhh00.", "0hhhNqrMhhh0", "0hhhMqLMhhh0",
          ".00hhMMhh00.", "...000000...")


def paint(key, im, colors, root):
    """Paint one standalone texture. Preserve source alpha and hidden RGB."""
    name = key.rsplit("/", 1)[-1].removesuffix(".png")
    t = _Tile(im, colors)
    if name == "surgical_steel_block":
        _rolled_steel(t)
    elif name == "staff_badge":
        _badge(t)
    elif name == "plinth_bowl":
        _bowl(t)
    elif name.startswith("placard_"):
        _placard(t, int(name.split("_")[1]))
    elif name.startswith(("gantry_", "charging_dock_", "cradle_")):
        _platform(t, name)
    elif name.startswith(("mast_", "tesla_", "turret_", "galvanic_")) or name in ("leyden_cap", "mount_plate"):
        _metal(t, name)
    elif name in ("leech_jar", "leech_jar_lid", "leyden_jar"):
        _glass(t, name)
    elif name.startswith(("array_", "socket_")) or name == "jammer":
        _electrical(t, name)
    else:
        _instruments(t, name)
    return t.out
