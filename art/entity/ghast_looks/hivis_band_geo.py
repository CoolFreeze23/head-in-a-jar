"""The Hi-Vis Band: a safety-orange girth strapped round a company happy ghast, with two reflective stripes that shine
at night. Geometry, UV layout, placeholder sheet.

    python art/entity/ghast_looks/hivis_band_geo.py         # writes hivis_band.bbmodel, its placeholder and UV map

The frame is ghast_frame's (our px, origin at the cube's bottom centre, y up, face toward -Z). The read: "that white
cube is strapped up like a parcel". One big shape (an orange band a block wide, one texel proud of the skin, over the
saddle and down both flanks to a tab under each bottom edge), one light mass (the stripes), one dark (the brass cam
buckle on each flank, set proud, its lever proud again).

Why a girth and not a belt round the middle: a belt on rows 10-12 crosses the smile (rows 11.5-13.5) and blacks out
the face; under the belly it would meet the tentacles (they stream back 0.2-0.6 rad from row 15). A girth over the top
and down the flanks misses both: the face stays clear, the lanyard's cord passes under it on the flanks, and the tabs
under the edges stop outside the outer tentacles (x 21..29). The band is 1 texel proud, so the harness (one texel
round the squeezed body) stays under it.
"""
import os
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, os.path.join(HERE, 'kit'))
sys.path.insert(0, HERE)
import bbkit  # noqa: E402
import ghast_frame as G  # noqa: E402

MATS = {'hivis': ('dd5a1a', 255), 'tape': ('dfe3e3', 255), 'brass': ('d99a35', 255), 'dbrass': ('774824', 255)}
MATS.update(G.STANDIN_MATS)

W = 8            # the band's half width along z (4 texels: a block)
OUT = 36         # one texel proud of the skin (32)


def build():
    m = bbkit.Model('hivis_band', MATS, budget=1, tex_w=256)
    m.bone('band', [0, 0, 0])
    m.box('band_top', [-OUT, G.TOP, -W], [OUT, G.TOP + 4, W], 'hivis', 'band', part='band')
    for side, s in (('w', -1), ('e', 1)):
        x0, x1 = sorted((s * G.HALF, s * OUT))
        m.box('band_flank_%s' % side, [x0, 0, -W], [x1, G.TOP, W], 'hivis', 'band', part='band')
        # the tab under the bottom edge, stopping outside the outer tentacles (x 21..29)
        t0, t1 = sorted((s * 30, s * OUT))
        m.box('band_tab_%s' % side, [t0, -4, -W], [t1, 0, W], 'hivis', 'band', part='band')
        # the cam buckle low on the flank: a brass plate set proud of the band, its lever proud again
        p0, p1 = sorted((s * OUT, s * (OUT + 2)))
        m.box('buckle_%s' % side, [p0, 14, -W - 2], [p1, 26, W + 2], 'brass', 'band')
        l0, l1 = sorted((s * (OUT + 2), s * (OUT + 4)))
        m.box('lever_%s' % side, [l0, 18, -4], [l1, 24, 4], 'dbrass', 'band')
    G.ghast_standin(m)
    return m


if __name__ == '__main__':
    build().write(os.path.join(HERE, 'hivis_band.bbmodel'))
