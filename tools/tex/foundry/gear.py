"""Workshop inventory art for the frames, shells, and modular kit.

Maps marked with a leading '=' are left halves of front views. Their mirrored
half uses the same parts with the light falling away toward the right. Other
designs use full rows. Outlines live in the one-pixel margin around the inks.
"""
from PIL import Image


# Each shorthand refers to one named step in art/palette.json.
INK = {
    "-": "r0", "+": "r3",
    "0": "s0", "2": "s2", "3": "s3", "5": "s5",
    "i": "e1", "I": "e2", "E": "e3", "m": "e4",
    "B": "b2", "o": "b3", "O": "b4", "@": "b5",
    "c": "c0", "C": "c3", "h": "c5",
    "t": "t0", "T": "t1", "l": "t2", "L": "t3",
    "y": "y0", "Y": "y1", "a": "y2", "A": "y3", "*": "y4",
    "g": "j0", "G": "j1", "p": "j2", "P": "j3", "n": "j4",
    "v": "v0", "V": "v1", "w": "v2", "W": "v3", "X": "v4",
    "r": "d0", "R": "d1", "f": "d2", "F": "R2",
    "J": "G2", "k": "f4", "K": "f3",
}


MAPS = {
    # Mecha. Keep the larger silhouettes, fittings and livery of the entity
    # painters: field vehicle, heavy loader, gatehouse, suit, and lab growth.
    "hopper_frame": """=
        ...@OOo
        ...o...
        ...o...
        ...B...
        ...Booo
        .5EmEEE
        .5TItt0
        .2TiTT0
        .00i332
        .0..532
        ....20.
        ...32..
        ...20..
        ..3iB..
    """,
    "bulwark_frame": """=
        ...@...
        ...o...
        .@OOooo
        mEIlTTT
        EITtllB
        20TttTo
        @oIiiiI
        ooB2Tii
        3205T00
        000oOB.
        ...020.
        ..5IT0.
        ..Ooo2.
        ..2000.
    """,
    "colossus_frame": """=
        .@Oo...
        .lTT...
        .E0I...
        .E0I.oO
        .E0I.Bo
        lLTTTtt
        TtTIIii
        532ETTT
        3IIi200
        3Ii5320
        .oO3T0.
        .oB20..
        ..5TTB.
        .53220.
    """,
    "executive_frame": """=
        ...mEEE
        ..@OOoo
        .L.0o..
        .L.0Boo
        .33llTT
        +0+0TEo
        000+0Io
        Ii0+00B
        oo000Tt
        +0.2000
        ...+00.
        ...+00.
        ..3220.
        ..0000.
    """,
    "chimera_frame": """=
        .....Oo
        ....oOO
        ...@ooo
        ..0.0..
        .EI.0..
        .kELTTo
        .TTEIIE
        .20kkkI
        .00.TlT
        ....oB0
        ....20.
        ...32..
        ...20..
        ..332..
    """,
    "wheelhouse_frame": """=
        ....@Oo
        ....B..
        ....B..
        ....oOo
        ..mETTT
        ..EIi20
        .mEEIoB
        mEIIIIE
        IOoTIIE
        3BBTTT0
        +000200
        0o0.oB0
        0B0....
        -00....
    """,
    "skitter_frame": """=
        ....@Oo
        ....lTT
        ....50.
        ....50.
        ...o30o
        .lTEBoB
        lTIiiII
        Ti.30pG
        3..oiII
        2.IB30.
        2.2....
        0.2....
        ..0....
    """,
    "kite_frame": """=
        .....mE
        LlTTTEE
        mEIIoEI
        .EIIoII
        ...lT30
        ...0tOo
        ....0..
        ....0..
        ....oOB
        ....2..
        ...30..
        ...0...
    """,
    # Utility shells. Putty filing drawers, the mail trolley and a wind-up tin.
    "lunk_chassis": """=
        ..h....
        ..3....
        .lTT533
        .T0pIIo
        .200000
        3TIImmo
        2T0iiii
        2tIIEEo
        200iiii
        +002000
        000.32.
        ...532.
        ..5320.
        ..2000.
    """,
    "rover_chassis": """
        ..hhhhhhhhLLl.
        ..C.......3Tl.
        ..C.......3...
        ..C.......3...
        ..3....oO.3...
        ..3..5332.3...
        .lLToooooBTt..
        .TtIIOoIIITt..
        .ttiiBBiiitt..
        .53333333332..
        ..2+0...2+0...
        ..0o0...0o0...
        ...0.....0....
    """,
    "spider_walker_chassis": """=
        ....oo.
        ....o.o
        .....Bo
        ...mEEE
        ..@Oooo
        ...ImEE
        .5E0000
        E3oiJ0J
        2..LlTT
        2.Ei530
        ..3.2..
        .20.2..
        .0..0..
    """,
    "plating": """
        ....553333333.
        ...5mEElTTIi20
        ..5EIilTTIi200
        .5EiilTTIi2000
        .3IilTTIi2000.
        .32lTTIi2000..
        .3253322000...
        5i20000000....
        533322220.....
        20000000......
    """,

    # Leg modules. Green enamel gaiters and linings.
    "hydraulic_legs": """=
        ..55333
        ..32200
        ..nPPp0
        ..PppG0
        ..ppGg.
        ...50..
        ...50..
        ...30..
        ..5ooB.
        ..32B0.
        ..3300.
        .PppG0.
        .32220.
    """,
    "spring_heels": """
        .....555553...
        ....5PPppG2...
        ....2pppGG0...
        ....2000000...
        .....0BooO....
        ....@OoBB.....
        .....BBooO....
        ....OOoBB.....
        .....BBooO....
        ...5OooB00....
        ..5PPppppG20..
        .5pppGGGGG30..
        .32220000000..
    """,
    "anchor_clamps": """=
        ....555
        ....232
        .....53
        .....53
        ....Ooo
        ....330
        ..nPPpp
        .PppGGG
        5pG3200
        32..00.
        32.....
        032....
        .03....
    """,
    "aqua_fins": """=
        ...ppG.
        ..p0t0G
        ..p00tG
        ..PpGGg
        ..LllTt
        ..LTlTt
        .PllTlT
        .PlTTlT
        .PlTTlT
        PlTTllT
        PlTTlT.
        T.TTt..
        ..t....
    """,
    "sprint_servos": """
        ........555...
        ......5PpG2...
        nPPp..PpGg....
        ..pppGg5320...
        .....55Ooo3...
        .Ppp.5oGgB2...
        ..pppGgoB20...
        ......3320....
        ...Pp..5Gg....
        .....pGpGg....
        .....5pppG330.
        ....322200000.
    """,
    "stilts": """=
        .5PPpG.
        .2ppGG.
        .20000.
        ..50...
        ..53...
        ..53...
        ..53...
        ..53...
        ..53...
        ..50...
        ..oB...
        .PppG..
        532220.
        200000.
    """,
    "arachnid_legs": """=
        .Pp....
        PppG...
        pG5pG.P
        30.5pGp
        30..5PG
        30.PpO0
        2.pG20o
        2.30.02
        2.30.2.
        0.2..2.
        ..2..0.
        ..0....
    """,
    "hover_skirt": """=
        ....532
        ..53222
        .5PPppG
        5pppGGG
        3GGg222
        2000ppG
        .000gTT
        .......
        ...Llll
        .......
        .....LT
    """,
    "lava_treads": """=
        ..5PPpp
        ..2ppGG
        .532200
        320oB20
        05B20B3
        03000B2
        202BB00
        .200000
        ..hFFho
        ..F.oO.
        ....F..
    """,
    # Back mounts. Use the mounted equipment colors on the straps, plates and bins.
    "jump_jets": """=
        ..53...
        .5ii5..
        .5IIi53
        .5IIi20
        .AaaY20
        .aaYY20
        .332020
        .2oB020
        .32200.
        532220.
        000000.
        .Y*A...
        ..A*...
        ..a....
    """,
    "rocket_pack": """=
        ......m
        .....mE
        ....mEI
        ....EII
        ...aAaa
        .53aYaY
        .202IEI
        53YIEII
        32a2ii0
        20YooBB
        ....320
        ...3322
        ...00A*
        .....aA
    """,
    "glider_wings": """=
        .....@O
        ....@oo
        mEEEoot
        mEIIoBt
        EIIIoBT
        IiiioBT
        3322oBT
        .LlToBT
        .EEEoBT
        .lLToBT
        ..TToBT
        ...ToBE
        ....BBl
    """,
    "cargo_hold": """=
        .....@O
        .mEEEEo
        mEIIIII
        IIiiiii
        LloTTTT
        TtBtttt
        2000000
        3Tt22ll
        3Tt2lll
        3Tt22ll
        2tt2222
        2000000
        .BOoooB
    """,
    "passenger_pod": """=
        ....5Oo
        ...mmmE
        ..mEIII
        .mI2000
        .Ei0***
        5Ei0*AA
        3Ei0Aaa
        2Ei0aaY
        0Ii0YYY
        .iI2000
        .5IEEII
        ..3iiiO
        ...3222
        ...0000
    """,
    "radiator_fins": """=
        ...3..3
        A..A..A
        a0.a0.a
        a0.a0.a
        a0.a0.a
        a0.a0.a
        a0.a0.a
        Y0.Y0.Y
        Y0.Y0.Y
        5Oo3322
        3oB2220
        .002000
    """,
    "battery_rack": """
        ..@o..Oo..Oo..
        ..oB..oB..oB.l
        LlhhhhhhhhhhhT
        TthnphhnphhPpT
        TthpGChpGChpGt
        TthhCChhCChCCt
        TthhCChhCChCCt
        TthhCChhCChCCt
        TthhCChhCChCCt
        TtCCCCCCCCCCct
        Ttcccccccccctt
        tTTTTTTTTTTttt
    """,
    "ender_satchel": """=
        .@o....
        .oB5322
        .oB2222
        lLLLLll
        lTTTT@O
        TTTToXW
        TTTToWv
        ttttoVv
        0000oVV
        .oVvvvv
        .o0VVVV
        .o00000
        .B.....
    """,
    "smoke_mortar": """
        .....55.......
        ...55555......
        ..5555555.....
        ...55335......
        ......5.......
        ........AAaY3.
        ......AAaaYY32
        .....2aaY3332.
        ......233322..
        .......2322...
        .....53222....
        ....5BoB20....
        ...32oB000....
        ..533222200...
    """,
    "missile_pod": """
        ......m.......
        ..m..mmI..m...
        .mmI.EIi.mmI..
        .EIi.Iii.EIi..
        .Iii.322.Iii..
        .532.AaY.532..
        .AaY.AaY.AaY..
        .AaY.AaY.AaY..
        .aaY.aaY.aaY..
        .aYY.aYY.aYY..
        .32222222220..
        .20000000000..
    """,
    # Power cores. Brass poles and amber ferrules around different innards.
    "galvanic_stack": """=
        .....hh
        ....oOC
        ..@OOoo
        ..o3220
        ..ohhhh
        ..o0000
        ..o5555
        ..o2200
        ..ohhhh
        ..o0000
        ..o5555
        ..o2200
        .5OooBB
        .200000
    """,
    "combustion_kernel": """
        .......5oO....
        .......5oB....
        .....@OooB....
        ...@OooBBooB..
        ..OoB200002oB.
        ..oB000F000oB.
        ..oB00FFo00oB.
        ..oB0Fo@oF0oB.
        ..oB0Fo@oF0oB.
        ..Bo20FFh02B0.
        ...BoooBooBB..
        ....BBBBBBB...
        ....3222200...
    """,
    "bio_reactor_core": """
        .....oOoB.....
        ....@OOooB....
        ...oB2000Bo...
        ..Oo0nPppGBo..
        ..oB0nPpggBo..
        ..oB0PpgppBo..
        ..oB0PggPGBo..
        ..oB0ggppGBo..
        ..oB0gpPGGBo..
        ..oB0pPGGGBo..
        ..oB0GGGggBo..
        ...B200000B...
        ...OoooBoBB...
        ....320000....
    """,
    "capacitor_bank": """
        ..O...O...O...
        .@OO.@OO.@OO..
        .oBB.oBB.oBB..
        .mIi.mIi.mIi..
        .EIi.EIi.EIi..
        .EIi.EIi.EIi..
        .EIi.EIi.EIi..
        .EIi.EIi.EIi..
        .oBB.oBB.oBB..
        .BBB.BBB.BBB..
        5533333222220.
        3222222000000.
    """,
    "fusion_bottle": """=
        ....@OO
        ....ooB
        .....5T
        ....5lA
        ...5LAa
        ..5lAaY
        ..5AaYA
        ..5aYA*
        ..5YaaA
        ..5YYaa
        ...tYYa
        ..@OOoo
        ..oBBBB
        ...2000
    """,
    # Chest fittings. Steel collars frame the working surfaces.
    "armor_plating": """=
        ...00..
        ..LllTo
        .lTTttt
        .ToBTTT
        .tBBttt
        ..00000
        .mEIIII
        .IoBIIi
        .iBBiii
        ..00000
        .LllTTT
        .ToBTTT
        .tBBttt
        ..00000
    """,
    "thorn_plating": """=
        .5...5.
        .55..5.
        .555.53
        ..53553
        5.33332
        55i2220
        .35Iii2
        .33IIIi
        .220iII
        ..52200
        ..320Oo
        ...2220
    """,
    "reactive_armour": """=
        ..3320.
        .5mIIi.
        .5IIii.
        .5Iii3.
        .3ii330
        .322200
        .000000
        .5IIIi0
        .5Iii30
        .5ii330
        ..33320
        ...2200
    """,
    "energy_shield": """=
        ......5
        ....553
        ..55**A
        .5*AAaa
        .5AAaaY
        .5AaaYY
        .5aaYYY
        .3aYYYy
        ..3YYyY
        ..32yYa
        ...32aA
        ....320
        .....oB
        ......2
    """,
    "fire_suppression": """
        ....5ii.......
        .....3i.55553.
        ...332220.....
        ..32.5320.....
        .30.5hffR2....
        .20.hfffRR....
        .20.ffmEIR....
        .20.ffEIIR....
        .20.ffEiiR....
        .20.ffRRRR....
        .20.ffRRRR....
        .30.RRRRrr....
        .0..532220....
        .....2000.....
    """,
    "life_support_recycler": """
        ......5532....
        ....5532222...
        ..3320LlTt023.
        .32.0*LLlT0.20
        .2..0*LLlT0.20
        .2..0LlllT0.20
        .2..0llTTT0.20
        .2..0ltTTt0.20
        .30.0TTTtt0.20
        ..20532220032.
        ...25IooIi20..
        ....32oB220...
        .....22000....
    """,
    "signal_booster": """=
        .A.....
        A..A...
        A.A..A.
        A.A..a.
        .A..5oo
        ....5oo
        .....53
        ....530
        ....533
        ...5i33
        ...3i22
        ..55332
        ..20000
    """,
    "solar_skin": """
        .....LllTTo...
        .....TTtttB...
        ......0000....
        ....@OOoooB...
        ....oBBBBBB...
        ....oLllolTB..
        ....oTttotTB..
        ....o222o20B..
        ....olTTolTB..
        ....oTttottB..
        ....o222o20B..
        ....olTTolTB..
        ....oTttottB..
        ....BBBBBBBB..
    """,
    "coolant_loop": """
        .....@OOoo....
        ....OoooBoB...
        ....0000000...
        .....lTTTt....
        .....Ttttt....
        ....*LA*Aaa...
        ....*AAEEYa...
        ....aAEEEAa...
        ....aEaEaAY...
        ....YAYYayY...
        .....00000....
        .....lTTTt....
        ....3222200...
        ....0000000...
    """,
    "medical_injector": """=
        ....553
        ....322
        .....53
        ...5mEE
        ...5IEf
        ..5IEff
        ..5IIff
        ..5IIIf
        ...3IIi
        ...3220
        ....ooB
        .....30
        ......5
        ......3
    """,
    "stealth_field": """
        .....5533.....
        ....53Ww32....
        ...53WwwV32...
        ..53WwwVVV32..
        .53WwVVVvvV2..
        .53wVVv...V0..
        .53VVv....V0..
        .53Vv....v20..
        .53v....vV20..
        .32....vVV20..
        ..2...vVV20...
        ...2.vVw20....
        ....32o20.....
        .....220......
    """,
    "tesla_coil": """=
        ....555
        ..55533
        .533222
        ..22200
        .A...30
        a..hhhh
        .a..ccC
        ...hhhh
        ....ccC
        ...hhhh
        ....ccC
        ...5322
        ..55332
        ..20000
    """,
    "workbench": """
        .......OooB...
        .......lTTt...
        ...LLl.Tttt...
        ...Lll.lTT....
        .o.lTT.Ttt....
        .BoTtt0t000...
        .B532220000...
        ..lTTTTTTttt..
        ...00000000...
        ...hffffRRr...
        ...3222220r...
        ...22OB000r...
        ...rroBrrrr...
    """,
    "bio_integration_port": """=
        ....h..
        ....h..
        ....h..
        ...5iII
        ..5IIi2
        .55I2kk
        .5i2kKc
        .3i2KC-
        .3i2KC-
        .3i2hKc
        ..322hh
        ...3222
        ....000
    """,
    # Arm pieces. Oxide-red cuffs with a brass pivot.
    "drill": """
        .............5
        ...........553
        .........55532
        .......5553220
        ......5032002.
        .....55550353.
        ....f03555320.
        ...hff203202..
        ...fffR5033...
        ..53ffRR02....
        .5oBRRRr......
        .3B20rr.......
        ..200.........
        ...0..........
    """,
    "chainsaw": """
        ....5.5.5.5.5.
        .ff.5iIiIiIi55
        hffR5333333335
        ffRR3220000023
        3oBR3333333332
        3B2r.3.3.3.3..
        .20...........
        .00...........
    """,
    "hydraulic_fist": """
        ....55.5......
        .55.55.55.53..
        .5I3II3II3I3..
        .5I3II3II3I3..
        .3i3ii3ii3i3..
        .32222222220..
        .555IIiiIi20..
        .3o5iiii3320..
        ..320000000...
        ...hffRRRr....
        ...fffRRRr....
        ...5322220....
        ...2000000....
    """,
    "grapple_hook": """
        ......5IIII53.
        ..........53I3
        ............53
        ........53..53
        .....5..53..53
        .....5.53...32
        .....553...32.
        ....353...32..
        ...hff3.......
        ..hffRR.......
        ..5ffRr.......
        .5oB2r........
        .3B20.........
        ..20..........
    """,
    "tractor_beam": """=
        .....53
        ...hffR
        ...ffRR
        ...RRrr
        ..5IoB2
        .5IIiii
        5533333
        3220AAA
        ...a...
        ..A..AA
        .a.....
        A..AAAa
    """,
    "rivet_gun": """
        .....5533.....
        ...hfffRR.55..
        ..5ffRRRr.5I..
        .5oB3322255I53
        .3B23322235I32
        .20000000032..
        ...32...20....
        ..532..20.....
        ..32..........
        ..20..........
    """,
    "riot_shield": """=
        .555555
        .332222
        ..lTTTT
        ..T@000
        ..TI000
        ..TIIII
        ..TIIIl
        ..TIIlI
        ..TIlII
        ..TIIII
        ..T0o00
        ..T0000
        .553333
        .322200
    """,
    "manipulator_hand": """
        .....55.......
        ..55.53.55....
        ..53.53.53....
        ..53.32.53....
        ..32.53.32..5.
        ..53.53.53.53.
        ..55553333.53.
        ..53IIIii353..
        ..33Iii3332...
        ...3222220....
        ...hfffRRR....
        ...ffoBRRr....
        ...3222220....
    """,
    "excavator_scoop": """
        ..53..........
        .5oB53........
        .3B23I5.......
        ..2ffR35......
        ..5ffR335.....
        ..5fRR2235....
        ..5fRr2223..55
        ..5Rr200005553
        ..3r002225I53.
        ...32000II53..
        ....3325332...
        .....2220.....
    """,
    "flamethrower": """
        ............F.
        ...........Fh.
        .........FFooF
        ........3Fo@OF
        .......53FFoF.
        ......5330FF..
        .....53330....
        ....53320.....
        ...hff00......
        ..hffRR.......
        .5ofRRr.......
        5oB20r........
        3200..........
        .00...........
    """,
    "arc_cannon": """
        ..........A..*
        .........A.*A.
        ........5.a..A
        .......55.AA..
        ......5I3..A.5
        .....2I33a..55
        ....h3aaYA.55.
        ...ffR3aY.53..
        ..5ffRR3I53...
        .5oBRRr232....
        .3B20r.20.....
        ..200.........
    """,
    "hemo_syringe": """
        .............5
        ............5.
        ..........55..
        .........5I3..
        ........*E53..
        .......*ffR3..
        ....5.*ffR3...
        ....55ffR3....
        .....53R3.....
        ....hf53......
        ...5fR.53.....
        ..332.........
        .532..........
        ..20..........
    """,
    "harvester": """=
        .....53
        ....5oB
        ....320
        .hfffRR
        hffffRR
        fRRRRrr
        5325332
        .53.53.
        .53.53.
        .32.32.
        .32.32.
        ..2..2.
    """,
    "welding_torch": """
        ..........*...
        .......A..*..a
        ........A...a.
        .........**...
        .......aA*Aaa.
        ........aY....
        .......5O3.a..
        ......5oo2....
        .....5330.....
        ....53hf......
        ...5ofRR......
        ..3B2RR.......
        ..320r........
        ...00.........
    """,
    "plasma_lance": """
        .............*
        ............*A
        ...........*AY
        ..........*AY.
        .........*AY..
        ........*AY...
        .....5.*AY....
        .....55AY.....
        ......53..5...
        .....hf5553...
        ....hffR33....
        ...5ofRr......
        ..3B20r.......
        ...00.........
    """,
    # Sensors. Violet casings with contrasting lenses and scan lines.
    "night_optics": """=
        ..5553.
        .5WwwV2
        .3wwVV0
        5WWwwV3
        Wv000vV
        w0nPp0V
        w0PpG0V
        V0pGG00
        Vv000v.
        .VVVV..
    """,
    "thermal_imaging": """=
        ...5533
        .5WWwwV
        5WwwVVV
        3wVvvvV
        3wvo@oF
        3wvFFFR
        3wvFRRr
        3wvvvvV
        .3VVVV0
        ..20000
    """,
    "bio_scanner": """
        .....5553.....
        ....53wwV2....
        ...WWwwwVVV...
        ..WwvvvvvvvV..
        ..wv....J..v..
        ..wv...JJ..v..
        ..wvJJJ.J.Jv..
        ..wv....JJ.v..
        ..wv.....J.v..
        ..wvvvvvvvvV..
        ...VVVooVVV...
        ....332222....
        .....2000.....
    """,
    "ore_scanner": """
        ....55553.....
        ...5WWwwV2....
        ..5WvvvvvV2...
        ..3wv22Bvv0...
        ..3wv2@oov0...
        ..3wv2oB2v0...
        ..3wv322vv0...
        ...3VVVVV2....
        ....322wV.....
        ......3wV.....
        ......3wV.....
        ......3oB.....
        ......320.....
    """,
    "target_lock": """=
        ......W
        ....5WW
        ...5WwV
        ..5wV.w
        .5wV...
        .3V....
        WWww..F
        .3V....
        .3V....
        ..3Vv.w
        ...3wwV
        ....3VV
        ......w
    """,
}


# Right-facing facets have shorter highlights and deeper midtones. Keep
# the optical signal pixels lit, even on the far side.
_SHADE = str.maketrans("53mEI@OoLlPpXWw*", "32EIiOoBlTpGWwVA")


_RIM = {
    "c": "b0", "d": "f0", "R": "f0",
    "t": "t0", "j": "j0", "v": "v0", "y": "y0",
}


def paint(key, im, colors, root):
    """Return the 16 px inventory sprite with a material-colored keyline."""
    if im.size != (16, 16):
        raise ValueError(f"Unexpected inventory dimensions for {key}: {im.size}")
    name = key.removeprefix("item/").removeprefix("mecha_").removesuffix(".png")
    pattern = MAPS[name].strip()
    mirror = pattern.startswith("=")
    rows = pattern.lstrip("=").split()
    if len(rows) > 14 or any(len(row) != (7 if mirror else 14) for row in rows):
        raise ValueError(f"Bad pixel map size for {key}")
    pixels = {}
    for y, row in enumerate(rows, (16 - len(rows)) // 2):
        if mirror:
            row += row[::-1].translate(_SHADE)
        for x, ch in enumerate(row, (16 - len(row)) // 2):
            if ch != ".":
                pixels[x, y] = INK[ch]
    out = Image.new("RGBA", im.size)
    for (x, y), ink in pixels.items():
        rim = _RIM.get(ink[0], "s0")
        for pt in ((x - 1, y), (x, y - 1), (x + 1, y), (x, y + 1)):
            if pt not in pixels:
                out.putpixel(pt, colors[rim])
        out.putpixel((x, y), colors[ink])
    return out
