"""The Caravan Department cuff: the company's fitting for a llama, camel or camel husk host. Geometry, UV layout,
placeholder sheet.

    python art/entity/host_fit/stables/stables_cuff_geo.py     # writes stables_cuff.bbmodel, its placeholder and UV map

A llama's and a camel's neck and skull are one model part (vanilla builds the neck, the muzzle and the ears as boxes of
the same `head` part), so the saw cannot take the skull and leave the neck. The company takes the whole part and
issues a neck: a tall woven cuff of the neck's own shape, a little shorter than the neck was (the skull's share is
gone), bound with woven bands and topped with a brass collar the jar stands on. The cuff is drawn in the head part's
own frame, so it turns and nods as the neck did, with every walk, look and graze.

Numbers (vanilla 1.21.1):
- LlamaModel: `head` at (0, 7, -6); its neck box x -4..4, y -16..2, z -6..0 (the muzzle y -14..-10 in front, the ears
  on top, y -19..-16). The cuff: 9 x 14 x 7 (x -4.5..4.5, y -12..2, z -6.5..0.5), its top 4 px below the old crown;
  a woven band 10 x 2 x 8 half way up; the brass collar 10 x 2 x 8 on top (y -14..-12). The jar's base on the collar,
  at (0, -14, -3) in the head's space.
- CamelModel: `body/head` at (0, -3, -19.5) under the body at (0, 4, 9.5); the neck runs forward out of the chest
  (x -3.5..3.5, y -7..1, z -15..4) and up (y -21..-7, z -15..-8), the muzzle at the top front. The cuff: the low run
  8 x 9 x 18, the column 8 x 10 x 8 cut at y -17.5 (3.5 px under the old crown), a woven band round the column and
  another round the low run where it leaves the chest, the brass collar 10 x 2 x 10 on top. The jar's base at
  (0, -19.5, -11.5) in the head's space.
Bones (each a piece in the game, in its creature's head part): `llama`, `camel`. Origin: the jar's base centre.

The read, close up and from 10 blocks: "the neck in a striped sleeve with a jar on top": the long-neck silhouette
kept, the jar where the head was.
"""
import os
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, os.path.join(HERE, '..', '..', 'ghast_looks', 'kit'))
import bbkit  # noqa: E402

MATS = {'woven': ('b59a5a', 255), 'band': ('96362f', 255), 'brass': ('d99a35', 255),
        'stand': ('eba688', 255), 'standi': ('a44d4b', 255), 'glass_s': ('8bc987', 120)}


def build():
    m = bbkit.Model('stables_cuff', MATS, budget=4, tex_w=128, glass=('glass_s',))
    m.separate_roots = True
    # the llama: origin at the jar's base, (0, -14, -3) in the head's space; y up
    m.bone('llama', [0, 0, 0])
    m.box('llama_cuff', [-4.5, -16, -3.5], [4.5, -2, 3.5], 'woven', 'llama', part='llama_cuff')
    m.box('llama_band', [-5, -9, -4], [5, -7, 4], 'band', 'llama')
    # Each cap stays against the jar as the neck pitches. A recessed pin bridges the seam.
    m.bone('llama_cap', [0, 0, 0])
    m.box('llama_collar', [-5, -2, -4], [5, 0, 4], 'brass', 'llama_cap')
    m.box('llama_pin', [-2, -4, -2], [2, -2, 2], 'brass', 'llama_cap')
    # the camel: origin at the jar's base, (0, -19.5, -11.5) in the head's space
    m.bone('camel', [0, 0, 0])
    m.box('camel_low', [-4, -21, -4], [4, -12, 14], 'woven', 'camel', part='camel_cuff')
    m.box('camel_column', [-4, -12, -4], [4, -2, 4], 'woven', 'camel', part='camel_cuff')
    m.box('camel_band', [-5, -8, -5], [5, -6, 5], 'band', 'camel')
    m.box('camel_band_low', [-5, -22, 5], [5, -11, 7], 'band', 'camel')
    m.bone('camel_cap', [0, 0, 0])
    m.box('camel_collar', [-5, -2, -5], [5, 0, 5], 'brass', 'camel_cap')
    m.box('camel_pin', [-2, -4, -2], [2, -2, 2], 'brass', 'camel_cap')
    # stand-in: the wide jar on the collar
    m.group('standin_jar', None)
    m.box('sj_base', [-7, 0, -7], [7, 1, 7], 'stand', 'standin_jar')
    m.box('sj_glass', [-6, 1, -6], [6, 13, 6], 'glass_s', 'standin_jar')
    m.box('sj_lid', [-7, 13, -7], [7, 14, 7], 'stand', 'standin_jar')
    return m


if __name__ == '__main__':
    build().write(os.path.join(HERE, 'stables_cuff.bbmodel'))
