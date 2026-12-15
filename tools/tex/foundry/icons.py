"""Hand-set Foundry inventory maps. Origin at the top left.
A dot skips a pixel. Later passes can lay an emblem over a cast mounting.
"""
from PIL import Image


_INK = {}
for letters, ramp in (
    ('012345', 's0 s1 s2 s3 s4 s5'),        # steel
    ('abcdef', 't0 t1 t1.5 t2 t3 t4'),      # enamelled teal
    ('ABCDEF', 'e0 e1 e2 e3 e4 e5'),        # ivory
    ('HIJKLM', 'b0 b1 b2 b3 b4 b5'),        # brass
    ('uvwx', 'c0 c3 c6 f4'),                # copper
    ('pqrst', 'v0 v1 v2 v3 v4'),            # violet
    ('hijkl', 'y0 y1 y2 y3 y4'),            # cyan
    ('RSTUV', 'f0 f1 f2 f3 f4'),            # red
    ('PQNOG', 'P0 P1 P2 P3 G3'),            # glass green
    ('XYZ', 'w1 w2 w3'),                    # hi-vis
    ('#-*~', 'r0 r1 e5 s2.5'),
    ('%&+=', 'm3 m5 k1 d1'),
):
    _INK.update(zip(letters, ramp.split()))


# The long front lip on the ingot and the pale flecks in the blend are
# deliberately silver-blue. They stay distinct from white iron and brass.
_MAPS = {
    'surgical_steel_ingot': (0, 2, """
        .........1111
        .......1255541
        .....1255544441
        ...1255544444551
        ..25555444455110
        .155544445513210
        .25**55551333110
        134444413331100
        1344431331100
        12333331100
        001111100
        ..00000
    """),
    'surgical_steel_blend': (0, 3, """
        .......11
        ......1541
        ....1254320
        ....14413310
        ..12432105410
        .154103543221
        .1433213241120
        143153105531120
        120243254310310
        .0011122011100
        ...00000000
    """),
    'lens': (1, 1, """
        .....qqqq
        ...qqstssrq
        ..qsttsssrrp
        .qstFFsrqqrrp
        .qtFFsrqqqqrp
        qsFFsrqqqqqrsp
        qtFsrqqqqqrssp
        qssrqqqqqrstrp
        qsrrqqqqrsssrp
        .qrqqqqrsstrp
        .prrqrsttsrqp
        ..prrsssrqqp
        ...pprrrqpp
        .....pppp
    """),
    'neuro_copper_wire': (0, 1, """
        .....uuuu
        ...uvxxxxvu
        ..uxwvuuuwxu
        .uxvuxxxwuvxu
        .vwuxvuuuvHvH
        uwuwu...auvHvH
        vxvvH...bdaHvH
        vwuvH..beeaHuH
        uvHuxuMdcaHvH
        .uuvwvLbaHuu.Hu
        ..uwvHJuHxxxuvH
        ...HuuvxwuuwwH
        .....HHuH..HH
    """),
    'servo': (0, 2, """
        .......11
        ......1440
        ...111142000
        ..14***44420
        .2DDD44dba10
        .2Daab4db10III
        01D4dd4da1ILKIH
        04*4bb4ba1IKIIH
        0142aa4aa11HHH
        .0011111100
        ..ILKH.HIKH
        ..HHH...HH
    """),
    'serum_cassette': (2, 0, """
        ..11111111
        .1444444441
        14FCCCCCCC40
        1C1000000140
        1C1ptsssrp40
        1C1pFFsrqp40
        1C1ptsrrqp40
        1C1psrrqqp40
        1C1rsrrqqp40
        111prrrrqp10
        1110pppp0110
        1CC11111ON10
        .0111111100
        ..0JIJJIJ0
        ...IIIIII
    """),
    'head_satchel': (1, 1, """
        ....IIIII
        ...IKJJIJH
        ..IKH...IJH
        ..IJH...IHH
        .IuuuuuuuuuH
        IvxwwwwwwvvuH
        IwvuuuuuuuuuH
        IvuuubbbaauuH
        IuuuHMLKJHuuH
        HuuIHJKKIHIIH
        HuIIHHHHHHIIH
        HIuuIIIIIIIIH
        HIIIIIIIIIHHH
        .HHHHHHHHHHH
    """),
    'collar_cam': (0, 1, """
        ............10
        ...........11*0
        ............40
        ............10
        .....1111...10
        ...11JLLL11110
        .11EEDDDDDDD110
        1baaa0000aaaba0
        1ddahkkjihabb10
        1bbailljihaba10
        1bbaijjihhabNNN
        0aabhiihhaaaa0
        .011a000a1110
        ...000000000
    """),
    'suture_kit': (0, 1, """
        ............12
        ...........2F10
        ..........2510
        .222222222410
        25EEEEEE51A10
        2FEEETTEEEB10
        2EEEETTEEDB10
        2EDTTTTTTCA10
        2EDTTTTTTCA10
        2EDDDTTDDCA10
        2EDDDTTDDCA10
        2DCDDDDDDCB10
        1bbbcccbbaa00
        .0000000000
    """),
    'surgical_wrench': (0, 0, """
        .........1111
        ........155541
        .........034541
        ...........03410
        .......1....1410
        .......14..14210
        .......15554310
        .......1354310
        ......ILJ1100
        .....IdLK0
        ....1edIH
        ...1dcba
        ..1dbba
        .1cbba
        .1aba
        ..00
    """),
    'surgical_saw': (0, 0, """
        .............11
        ............1541
        ...........15530
        ..........154110
        .........155300
        ........154110
        .......154310
        ......255110
        .....155300
        ....1IJ110
        ..IIuKJ00
        .IvxvIH
        IvHuuH
        IwuvH
        HuuH
        .HH
    """),
    'synapse_chip': (1, 1, """
        ...I.I..I.I
        ..0L0L00L0L0
        .0aaaaaaaaaa0
        ILbdddcNNGbaJI
        .0bdP0000Qca0
        ILbNP5DD0NbaJI
        .0bQPCCC0Qba0
        .0bQPCCC0Qba0
        ILbNP0000NbaJI
        .0bONGQQNNba0
        ILbaaaaaaaabJI
        .0aaaaaaaaaa0
        ..0K0K00K0K0
        ...I.I..I.I
    """),
    'hard_hat': (0, 2, """
        ......II
        .....IMKI
        ...IIMZYJIII
        ..IMLZYYXYYJH
        .IMZYYXXKXYXH
        .IZYYKbddIXYJH
        .KYYXIbbaIXXJH
        .KXXKKKJJJJJIH
        IMLZZYYXXKIIIH
        IKKKJJJJIIIIH
        .HHHHHHHHHHH
    """),
    'clipboard': (1, 0, """
        .....111
        ....15.41
        .III555541III
        IMK1444441KJa
        IKaaaaaaabKJa
        IKEDDDDDDDJJa
        IJF=E+++EDJIa
        IJEEEEEEEDIIa
        IJE+E+++EDILa
        IJEEEEEEEILKa
        IJ=+E++EaJIaa
        IJEEDDD1IaIa
        IJEDDD1AIIJa
        IJDDDAAADIaa
        IJIIIIIIIIaa
        .aaaaaaaaaa
    """),
    'glass_patch': (1, 2, """
        .......abbbaaa
        ....abdfffedba
        .aabefebbcdbba
        affebbbbdedaba
        aebbcccdebabba
        abcccfebbbbaaa
        abccfeebaaabb
        abceebaabbbc
        acbaabbbccc
        aaabccc
        .aaa
    """),
    'board_room_core': (1, 1, """
        ......III
        ....IILLKII
        ..IILLMKKKJII
        IILLLLKKKJJJJH
        IKKJJIKJJIIIJH
        IJIHHIJIpppIIH
        IJIHHIHpstsrpH
        IJIHHIHstFtrpH
        IJIHHIHrsstrpH
        HIIHHIHprrrqpH
        .HHIIHIHpppIH
        ...HHHIIJIIH
        .....HHHHH
    """),
    'booth_console': (0, 2, """
        ...1111111111
        ..13EEEDDDDD30
        ..1baa00000a10
        ..1aPOONNNQa10
        ..1aPNQPNPQa10
        ..1aPNNNPPPa10
        ..1aQPPPPPPa10
        ..0aaaaaaaaa10
        .13DDDCCCCTC10
        133aaaaaaCT310
        1edddcccbbaa0
        00aaaaaaaaa0
    """),
    'supervisors_whistle': (0, 4, """
        ....111..11111
        ...1555215EE430
        ..15*5403444310
        ..1444332222110
        ..1432LKJ10000
        .11321KIH0
        141121000
        10.100
        .00
    """),
    'oil_tap': (1, 1, """
        ....SSSSS
        ...STUUUTR
        ....RS0RR
        .....14H
        ....ILKJH
        .HHHJLKJHIII
        0LMLLLKKKKKJH
        0KJJJIIIIIJKJH
        0HHHHIH..HIIH
        ....HH....00
        ..........1
        .........130
        .........010
        ..........0
    """),
    'plasma_pellet': (2, 2, """
        ....pppp
        ..pprssrq
        .prsttsrrp
        .qstFtsqqp
        prtFFsrqrrp
        psttsrrqsrp
        prrrrqqqsrp
        pqrqqqqrrqp
        .pqqqrsrrp
        ..prrrrqp
        ....pppp
    """),
    'quantum_knot': (0, 1, """
        ......phq
        .....pklir
        ..hhhjliqsppp
        .hkkjlh.qstrrp
        hjlkhh...pqrtsp
        hjki.hhh..prrrp
        hki.hjjih.pprrp
        hii.iklki.pqqsp
        hii.hhijh..qssp
        hijh..pqq.qstp
        .hijjhpqrqstp
        ..hhjjhqrspp
        .....hiprp
        ......hpp
    """),
    'entangled_shard': (2, 0, """
        ..........q
        ........qqsp
        ......qqttrp
        .....qstssqp
        ....qstssrqp
        ....qttsrqp
        ...qtFsrqqp
        ...qtsrrqp
        ..qtsrrqqp
        ..qsrqqqp
        .qrrqqsrp
        .qrrqsrp
        prrrsrp
        prrrpp
        prpp
        pp
    """),
    'entangled_pair': (0, 1, """
        .............hh
        ............hlih
        ......q....hlkih
        ....qqsp..hlkjih
        ...qttrp..hljih
        ..qtssrp.hlkjih
        ..qstqp..hkkjih
        .qtsrqp.hkjihh
        .qrrqp..hjihh
        qrrqqp..hihh
        prrsp..hihh
        prpp...hh
        pp
    """),
    'neural_lace': (0, 0, """
        ............S
        ....S...I..SUH
        .I.STS.IKH.IH
        IKHUH.STTSIv..S
        .HIUvSR..UIH.STS
        STSHTVUH.SvSTSS
        .STSVVUUUIH.S
        ...TUVUUTS.KH
        .STUVVUTS.vIH
        STSSTUUSSSvSTTS
        .S.IHTSR.USIH.
        ..IH.v..STH.JH
        .IJHSTVS.H..H
        .H...SS
    """),
}


# Jar upgrades have the same machined clip as one another. The mechanism
# projects over the shoulder of the clip, with the silhouette free at the top.
_CLIP = """
    ...11......11
    ..154111111431
    ..154444444310
    .154cbbaaabb310
    .14baa00000ab10
    13ba00000000aa10
    14ba00000000ab10
    .1ca00000000ba0
    .1bcaa0000aaba0
    ..0bbccccbbb10
    ..10aIIKKIaa10
    ..00.000000.00
"""
_PART = {
    'armor_plating': (2, 0, """
        .....12
        ...115541
        .12455*5541
        155444544430
        143344544320
        135543533310
        123443533210
        .1333353210
        ..12334210
        ...011310
        .....00
    """),
    'body_recall_beacon': (2, 0, """
        ..I......I
        .IK..II..KI
        IK..IMLI..KI
        IK..ILKJ..KI
        .I..HJKI..I
        .....IKH
        ....1KKJ0
        ...1LLKKJ0
        ..1MKJJJII0
        ..100000000
    """),
    'cortex_coprocessor': (2, 1, """
        ...L.L.L.L
        ..aNbbbaaaa
        .LNQQQQQQQaK
        ..NQOGGOQQa
        .LNQGNNONQaK
        ..bQONPNNQa
        .LbQNNNNNQaK
        ..aQQQQQQQa
        .KaaaaaaaaaI
        ...J.J.J.J
    """),
    'drill_bit': (2, 0, """
        ..........11
        ........1150
        .......1KL30
        ......I54J0
        .....IK35K0
        ....I54KJ0
        ...1KL4410
        ..145KJ10
        .144200
        ..010
    """),
    'hat_mount': (2, 1, """
        ....HHHH
        ...Ivxxvu
        ...Iwwvvu
        ...Ivvuuu
        .IIKLLLKKII
        IvvvuuuuuuuH
        .HHHH44HHHH
        .....21
        ...144331
        ...000000
    """),
    'heat_shield': (3, 0, """
        ....S
        ....UT
        ...SUUS
        .T.UUSUT
        .STUYYUUS
        SURYZYXUTR
        TSUZZZXSTR
        TTYZYXXSSR
        .STYXXSSR
        ..RSSSSR
    """),
    'hop_springs': (2, 0, """
        .1222222221
        .15**444430
        ..QNNNNNNQ
        ..NOOONNNQ
        ....QQNNOQ
        ..QNOOGONQ
        ..NOONNQQ
        ..QNNNOONQ
        ..QQNNNNNQ
        .1455555440
        .0000000000
    """),
    'hub_antenna': (2, 0, """
        .S...SS...S
        SVR.SVVR.SVR
        .50..40..40
        .14..40.140
        ..14.40.40
        ..14444410
        ...110011
        ...2LKJJ0
        ...1bbba0
        ...000000
    """),
    'lacrimal_laser': (3, 0, """
        .....i
        ....iki
        ...hkljh
        ..hkllkjh
        .hklFkkjih
        .hkkkjjihh
        ..hjjjiih
        ...hhihh
        ....ij
        ....hj
        .....i
    """),
    'life_sign_monitor': (1, 2, """
        .122222222221
        15EEDDDDDDDD20
        1QPPPPPPPPPPQ0
        1QPPPOPPPPPPQ0
        1QPPNONPPNPPQ0
        1OOONPNPNONNO0
        1QPPPPNOQPPPQ0
        1QPPPPPNPPPPQ0
        10000000000000
    """),
    'magnet': (3, 1, """
        .122...21
        15E40.1540
        13430.1340
        1UTS0.1UTR
        1UTS0.1UTR
        1UTS0.1TSR
        .TUTSSUTSR
        .STUTTTSS
        ..RSSSSR
    """),
    'manipulator_arm': (1, 0, """
        .........111
        ........15*41
        ....1111540010
        ...1JLLK10.00
        ...1LKJJ30
        ...1J0.134001
        ...1J0..03330
        ...1J0...000
        ..14430
        .1EEDC30
        .0000000
    """),
    'night_lens': (3, 1, """
        ...QQQQ
        .QNOOOONQ
        .NOGGNNNN
        QOGGNNQQNQ
        QOGNNQQQNQ
        QONNQQQNNQ
        QNNQQQNNOQ
        .QNQQNNOQ
        .QQNOONQQ
        ...QQQQ
    """),
    'propeller': (1, 1, """
        ..........hh
        ..hh.....hlkh
        .hlkkh..hkjjh
        .hjjkjhhkjih
        ..hhiILLIh
        .....ILKJ
        ...hhIKKIhh
        ..hkjihhijkjh
        .hlkjh..hijjh
        .hijh.....hh
        ..hh
    """),
    'saline_recycler': (2, 0, """
        .....ba
        ....beca
        ...bfeeca
        ..bfeedcca
        .bfeeddddca
        .bedddddbba
        .bdddddbbba
        .acddbbbcca
        ..abbbcdda
        ...aaaaaa
    """),
    'shock_lid': (2, 0, """
        ......IYYI
        .....IZYI
        ....IZYI
        ...IZYI
        ..IZZYYYYI
        ..IXXXYXI
        .....IXI
        ....IYI
        ...IYI
        ...II
    """),
    'self_righting_gyro': (2, 0, """
        ....JKJ
        ...ILJKKI
        ..IKH.KHKI
        .IKH..K.HKI
        IMLLLTUTKKKH
        IKJJJTTTJJJH
        .IKH..J.HKI
        ..IKH.JHKI
        ...IJKKJI
        .....IJ
    """),
    'speaker_grille': (2, 1, """
        ..11111111
        .15EEEDDDD1
        15C000000041
        1D3555555410
        1C1000000030
        1C1444444410
        1C1000000010
        .O1444444110
        ..00000000
    """),
    'spider_legs': (0, 1, """
        ....211....112
        ...24111..11142
        .124011111110420
        1440154443211040
        1400421111234010
        10.31012210130.0
        0..10.0120.010
        ...0...00...0
    """),
    'suction_cups': (2, 0, """
        ..23....23
        .SVUS..SVUS
        SUTTURSTTTSR
        SUVUTRSTUTSR
        .RSSR..RSSR
        ..23....23
        .SVUS..SVUS
        SUTTURSTTTSR
        STUTSRSTUTSR
        .RSSR..RSSR
    """),
    'telekinesis': (2, 0, """
        .....q
        ....qsr
        .q..qtr..q
        .srqtstrrs
        .qtttFtsrq
        ..sFFFFtr
        .qttFFtssq
        .srqtstrrr
        .q..qtr..q
        ....qsr
        .....q
    """),
    'water_jet': (3, 0, """
        ..222222
        .1CCCCCC0
        .1bcccbb0
        .1bccbba0
        .13444430
        ..000000
        ...jkkj
        ..jkllkj
        .ikljjlkj
        ijl....jkj
        j........j
    """),
    'wheels': (1, 3, """
        ..000....000
        .13320..13320
        13101200210120
        121542LL215420
        121432KK214320
        01101200210110
        .00110..00110
        ..000....000
    """),
}


_MAPS.update({
    'collar_antenna_whip': (2, 0, """
        .........SS
        ........STUS
        .........40
        ........140
        ........40
        .......140
        .......40
        ......140
        .....IvH
        ....IvvH
        ..IILKIHI
        .ILMKKKKIH
        .14EDDDD40
        .1bbbbba10
        .000000000
    """),
    'collar_periscope_stalk': (3, 0, """
        ....IIII
        ...ILLLKJH
        ...IKJHikH
        ...IKJHijH
        ...1EDDHH
        ...1bb10
        ...15E10
        ...1D310
        ...1D310
        ...1D110
        ..ILKKJJH
        .ILKKKJIIH
        .1bbbbba10
        .000000000
    """),
    'collar_waterproof_seal': (0, 2, """
        .....111111
        ...11ddddcc11
        ..1debaaaabcd1
        .1dbah.....abd1
        .1ea.hj.....ab1
        .1dahjki....ab1
        .0chjlkjh...ab0
        .0bhjkjih..abb0
        ..0aiiihabbba0
        ...00bbbbbaa0
        .....ILKLJH
        .....HHHHHH
    """),
    'collar_thermal_overlay': (1, 1, """
        ..IIIIIIIIIII
        .IMLKKKKKKKKJH
        ILHRRSSSSSRHJI
        IKHRRUSTTTRHJI
        IJHSUYZYSTRHJI
        IJHSYZZYXSRHJI
        IJHSZYYZXSRHJI
        IJHSTYYTSRRHII
        IJHRRXYSRRRHII
        IKHRSTTTSRRHII
        IJHSSSSSSSRHIH
        HJIIIIIIIIIIH
        .HHHHHHHHHHH
    """),
    'collar_zoom_optic': (0, 2, """
        ..........II
        .........ILJH
        ......IIIILHiih
        ....IILMJKHhlkih
        ...IKKJLHKHlkjih
        .11KJIJKHIKjjihh
        153IHHIJHIHjjihh
        021IJIIJHIHiihh
        .00HHIIJHIIhh
        .....HHHHIIH
        .........HHH
    """),
    'collar_wide_lens': (0, 3, """
        ...IIIIIIIIII
        ..ILMMKLKKKKJH
        .ILHhllkkjjihIH
        .IKhl*lkkjjjihH
        .IJhlkkjjjiihhH
        .IJhkkjjjiijjhH
        .IJHhjiijjjhhIH
        ..HKKKJJIIIIHH
        ...HHHHHHHHH
    """),
    'collar_shielded_housing': (2, 1, """
        .....II
        ..IIILLKIII
        .ILMMKKKKKJH
        .ILH555544IH
        .IKH444433IH
        .IJH33JL32IH
        .IJH33KJ32IH
        .IJH322221IH
        .IJH211111IH
        ..IJHHHHHIH
        ...IIJJIIH
        .....IIH
    """),
    'collar_noise_filter': (1, 2, """
        ...IIIIIIIII
        ..ILMMKKKKKJH
        .ILKJJJJJJIIJH
        .IKH5555444HJI
        .IKH0000000HJI
        .IJH4444333HII
        .IJH0000000HII
        .IJH3333332HII
        .IJH0000000HII
        .HKKKKKJJJJIIH
        ..HHHHHHHHHHH
    """),
    'collar_night_optics': (0, 3, """
        ...IIII..IIII
        ..ILMLKIILMLJH
        .ILHOONHKHOONJH
        .IKOGNNNIOGNNNH
        .IJONNQNIONNQNH
        .IJNQQNNINQQNNH
        .HIHNNNHJHNNNHH
        ..HKKKJHHKKJJH
        ...HHHH..HHHH
    """),
    'bio_gel': (1, 3, """
        .....SSSS
        ....SUVVUTS
        ...STVVUUTS
        ..SUUVUUTTSS
        .SUUTTTTTSSSR
        .TTTTSSSSSSSR
        1SSSSSSRRRRRS1
        15SSRRRSSSTR41
        14fffffeeddd30
        .13cbbaaaab10
        ..0000000000
    """),
    'ecto_trap': (2, 0, """
        .....11
        ....15D0
        ..11141110
        .15EEDDDD30
        .1baaaaaaa0
        ..1QNNNQQ0
        ..1NOOONQ0
        ..1OGOGON0
        ..1NOOOON0
        ..1QOOONQ0
        ..1QQONQQ0
        ..1QQNQQQ0
        .1bcccccca0
        .133LKJ3310
        ..00000000
    """),
    'gene_wash': (2, 0, """
        ...aaaaaa
        ...beeddb
        ...abbbba
        ...1fecc0
        ..1febbbb0
        .1Febbbaab0
        1febbdddeeb0
        1eFFFFEEEcb0
        1FFFEEEEDdb0
        1FFEeEEEDdb0
        1EEEedDDDcb0
        1EDDDDCCCd10
        14CCCBBBBC10
        .13bbbbb210
        ..00000000
    """),
    'dna_fraction': (3, 0, """
        .aabbbbaa
        .bfeeddda
        .abbbaaaa
        .1Vbbbbi0
        .1TVbbiia
        .1bTUjiia
        .1bbijkba
        .1bikSTba
        .1ikbbVUa
        .1jbbbbb0
        .1ebbsbb0
        .1bbsssba
        .1bsssssa
        .1bbrrrb0
        ..1bbbb0
        ...0000
    """),
    'excision_head': (1, 1, """
        ...11111111
        ..15EEEDDDD0
        .1EEEDDDDDD10
        .14T33333T310
        .011111111110
        ...1qstsrp0
        ...1qssrrp0
        ..1HppppppH0
        .1KLLLLKKKJ10
        15EEEEEEDDDD30
        14433333333310
        00000000000000
    """),
    'emp_grenade': (2, 0, """
        ....11112
        ...1553450
        ...1420040
        ...120.00
        ..1bbbbba0
        .1445544320
        144330113210
        1332hkki0110
        122hhkjih110
        121hjjhh1110
        110hjhh11110
        110ih1100000
        .0000000000
        ..11111100
        ...000000
    """),
    'marrow_drill': (0, 1, """
        .11111111
        15EDDDDD310
        1EEbbbba31IIIII
        1DDbaa0T1ILMLKJH
        1DDaaaaa11IKJIH
        13333333110HH
        0001111110
        ..1ccba0
        ..1cba0
        .1cbaa0
        .1baaa0
        .011110
        ..0000
    """),
    'secondment_collar': (0, 0, """
        ...........II
        ..........IKLJ
        .........1LMLK0
        .........15KK30
        .........1fUT20
        ...IIIIII1fTS20
        ..ILLLKKKI0000
        .ILKIIIIIJKKIH
        ILJH.......IJKH
        IKH.........IJH
        15KII.....IIJK21
        03LKKIIIIIJKKJ00
        .ILMKKLbffIKJJH
        .IJJIIKabbIJIIH
        ..HIIIIHHIIIIH
        ...HHHHHHHHHH
    """),
    'replacement_blade': (0, 0, """
        ............111
        ...........15510
        ..........15440
        .........154310
        ........154310
        .......155310
        ......15*410
        .....15*410
        ....155410
        ...144310
        ..I14310
        .ILJI10
        .IKI00
        .HII
        ..H
    """),
    'leviathan_needle': (0, 0, """
        ..............q
        .............qt
        ............qtp
        ...........qtp
        ..........2tp
        .........15p
        ........150
        .......150
        ......pq0
        .....qstp
        ....qstp
        ...qrrp
        ..qsrp
        .qsrp
        .qrp
        .pp
    """),
})

# Liquids use the same container in their respective families.
# Upper-case W and lower-case m, n, o denote the meniscus, liquid and shade.
_FLUID = {
    'plasma_vial': 'b5 b4 b3 b2',
    'blood_sample': 'f3 d2 d1 f0',
    'fossilised_sample': 'o3 m4 m2 m0',
    'cranial_saline_bucket': 'l3 l2 l1 l0',
    'nutrient_broth_bucket': 'm5 b3 b2 b1',
    'saline_bottle': 'l3 l2 l1 l0',
    'embalming_fluid': 'j4 z3 z2 z1',
}
_VIAL = """
    .12222221
    15EDDDDD30
    13bbbaaa10
    .1fbbaac0
    .1Feebbc0
    .1Feeebc0
    .1feebb10
    .1WWmmWn0
    .1Wmmnnn0
    .1mmmnno0
    .1mmmnno0
    .1mmnnoo0
    .1mnnoon0
    ..1oomn0
    ...1oo0
    ....00
"""
_BUCKET = """
    ..222222222222
    .25555555555441
    15WWWWmmmmmmnn40
    13mmmmmnnnnnnn10
    014nnoooo0000310
    .15555555444420
    .14333222222110
    .14554333332110
    .14F54333332110
    .14F54444433210
    .13444443332210
    ..133333322210
    ..132211112210
    ...0111111110
    ....00000000
"""
_BOTTLE = """
    ......IIII
    ......LKKI
    .....1zzzz0
    .....1baba0
    .....1feeb0
    ....1feebbb0
    ...1feeddbbb0
    ..1Feeebbbbb10
    ..1FemWWWWmn10
    ..1emmmmmnnn10
    ..1mmmmnnnno10
    ..1mmnnnnnno10
    ..1mnnnnoonm10
    ..1noooonmmm10
    ...13dddddb10
    ....00000000
"""

# A different brow and antenna for each generation.
_BROW = {
    'relay_goggles': ('u v w x a b d e', '............S/...........SUS/............40/............30/............30'),
    'relay_goggles_mk2': ('I J K M I J L M', '...........IKH/...........KLH/...........IJH/............JH/............IH'),
    'relay_goggles_mk3': ('a b d f p r s t', '............q/...........qsq/............p/...........be0/...........1c0'),
    'quantum_goggles': ('p q s t h j k l', '....p......h/...qtq....hlh/....p......h/...1q......i0/...1q......i0'),
}
_GOGGLES = """
    ...0ZWw0..0ZWw0
    ..0Wwwwz00Wwwwz0
    .0WmFonwzzmFonw0
    01WFonnwKZFonnw0
    01Zonnuz11onnuZ0
    .0wnnuzz00nnuzz0
    ..0wzz0...0wzz0
    ...000.....000
"""
_SYRINGE = """
    ...............3
    ..............40
    .............10
    ...........1z0
    .......1..1Zz0
    ......1Z11FZ0
    .......15mn0
    ......15mn0
    .....15mn01
    ....15mn01Z0
    ...15mn0..0
    ....1n0
    ...11
    ..10
    .zZ0
    .0zz0
"""


# Office illustrations are identifiers. Keep the original marks, punched
# corner, stamps and writing, fitting new stationery under and around them.
_TRIMS = {
    'long_service_certificate': (
        (0, 2, "ILLKKJIIIIJKLKIH IEF..........DIH IE............IH"),
        (0, 11, "I..............H IEDDDDDDD......H HIIJKKKJJ......H"),
    ),
    'performance_review': (
        (2, 1, "111111111 1........44 1dbbbba..C41 1aaaaaa..BA0"),
        (2, 12, "1DEEEEE...E0 1DCCCCCCCCB0 011111111110"),
    ),
    'personnel_record': (
        (1, 1, "IIIIIJIJJJJI IKEEEEEEDDD%H I..........%H"),
        (1, 10, "I.......... IH......... IH......... IKD...... IKDJ.... .HHH"),
    ),
    'job_card': (
        (3, 1, "IIIIIII I......I I.......I I.......I IE......%I"),
        (3, 11, "IE......%I Ibbbb..D%I IE.....D%I Ibbbb..D%I HIIIIIIIIH"),
    ),
    'scrip': (
        (1, 3, "abbcddddcccbbaa af...........ba ad...........ba"),
        (1, 9, "ac...........ba adDDC......CCba aabbbbbbbbbbaaa"),
        (4, 5, "LM JKJ KJJ JI"),
    ),
    'separation_notice': (
        (4, 0, "STTUUTTTTS ST......UR S......TUR"),
        (1, 3, "11111111111 1FE.......0 1.........0"),
        (1, 13, "1........D0 1DDC....CD0 01111111110"),
    ),
    'condolence_card': (
        (2, 1, "-bcbccccba -F.......a"),
        (2, 12, "-........a -DDD.DDDCa -aaaaaaaaa"),
        (12, 1, ".d- .d- .d- .c-"),
    ),
    'staff_lanyard': (
        (4, 1, "aaaaaaaa dedccbbb"),
        (3, 10, "aaaa..aaaa abbbbbbbaa a........a a........a aDDDCCCDDa aaaaaaaaaa"),
    ),
}


def _lay(canvas, colors, x, y, art, custom=None, keep=False):
    ink = _INK if not custom else {**_INK, **custom}
    for j, line in enumerate(art.split(), y):
        for i, glyph in enumerate(line, x):
            if glyph == '.':
                continue
            alpha = canvas.getpixel((i, j))[3] if keep else 255
            if alpha:
                canvas.putpixel((i, j), (*colors[ink[glyph]], alpha))


def paint(key, im, colors, root):
    name = key.removeprefix("item/").removesuffix(".png")
    if name.startswith("job_card"):
        name = "job_card"
    if name in _TRIMS:
        out = im.copy()
        for stamp in _TRIMS[name]:
            _lay(out, colors, *stamp, keep=True)
        return out
    if name == "hard_hat_golem":
        out = im.copy()
        for stamp in [
            (6, 0, 'ZMMZZY Z....Y Y....X Y....X Y....X YYYXXX'),
            (0, 6, 'YZYYXXXZYYYXXXYZZYYYXXXX'),
            (10, 8, 'ZZZZYYYYXX ZMMZZYYYXX ZMZZYYYXXX ZZZYYYYXXX'),
            (0, 18, 'XXYYXYYYXXYZYYZZYYXXYYYYXXXXYYYYYYYXXXXX'),
            (35, 1, 'ILedLIX'),
        ]:
            _lay(out, colors, *stamp, keep=True)
        return out
    out = Image.new("RGBA", im.size)
    if name in _MAPS:
        _lay(out, colors, *_MAPS[name])
    elif name in _PART:
        _lay(out, colors, 0, 4, _CLIP)
        x, y, mechanism = _PART[name]
        _lay(out, colors, x, y + 2, mechanism)
    elif name in _FLUID:
        ink = dict(zip('Wmno', _FLUID[name].split()))
        if name.endswith('_bucket'):
            _lay(out, colors, 0, 1, _BUCKET, ink)
        elif name in ('embalming_fluid', 'saline_bottle'):
            ink['z'] = 'b1' if name == 'embalming_fluid' else 's4'
            _lay(out, colors, 0, 0, _BOTTLE, ink)
        else:
            _lay(out, colors, 3, 0, _VIAL, ink)
    elif name in _BROW:
        ramp, aerial = _BROW[name]
        ink = dict(zip('zwZWunom', (_INK[char] for char in ramp.split())))
        _lay(out, colors, 0, 1, aerial.replace('/', ' '))
        _lay(out, colors, 0, 6, _GOGGLES, ink)
    elif name in ('precision_syringe', 'syringe'):
        metals = 'b1 b4' if name.startswith('precision') else 's2 s5'
        ink = dict(zip('zZmn', (metals+' f2 f1').split()))
        _lay(out, colors, 0, 0, _SYRINGE, ink)
    else:
        raise KeyError(key)
    return out
