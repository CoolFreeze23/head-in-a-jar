"""Stables & Pens: the company's fittings for the farm, the stable and the small animals (fit_kit.py has the format;
each model's script has its numbers and read).

- Equine Depot (horse, donkey, mule): the neck kept, the skull taken; the jar on a brass socket on a leather cap over
  the neck's cut top (stables_yoke). The seat rides the neck, kept 70% upright as it nods.
- Caravan Department (llama, camel, camel husk): neck and skull are one part on these, so the company takes both and
  issues a neck: a tall woven cuff in the neck's shape, the jar on its brass collar (stables_cuff). The cuff and the
  seat ride the head part, so they turn, nod and bob as the neck did.
- Dairy & Pork Division (goat, cow, sheep, pig, polar bear): a brass shelf and bib bolted where the head was, a girth
  band behind the front legs (stables_bracket). The seat rides the body.
- Small Animals Unit (cat, ocelot, fox, wolf, chicken): the full-size jar on a carrying yoke strapped to the back,
  a socket on a post over a cross-arm with supports under each side of the jar, on a trestle over a leather pad, girth
  and breast straps (stables_harness). The seat rides the body (a wolf's shoulders), the jar kept level in the
  socket as the animal sits.
- A downsized head on the same five (`<species>.reduced`): the first cut's harness brought back round the Reduced
  Jar (stables_harness_small): a pad, a brass crossbar, girth and breast straps on the body, and a brass cup round the
  jar's 9 x 9 foot drawn in the seat's own frame. The jar is small because the head is; no seat scale.
"""
import os
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, os.path.join(HERE, '..'))
import fit_kit  # noqa: E402

FITTINGS = ('stables_yoke', 'stables_cuff', 'stables_bracket', 'stables_harness', 'stables_harness_small')


def at(species, path, local, bones=None):
    """A point given in a part's own space at rest, in model space (px)."""
    m = fit_kit.bone_matrix(species, path, bones)
    x, y, z = local
    return [round(m[i][0] * x + m[i][1] * y + m[i][2] * z + m[i][3], 4) for i in range(3)]


# --- Equine Depot -----------------------------------------------------------------------------------------------------
# the horse's neck (`head_parts`, turned 30 degrees forward): the skull, muzzle, mane and bridle go, the neck stays
EQUINE_HIDE = tuple('head_parts/' + p for p in ('head', 'mane', 'upper_mouth', 'left_saddle_mouth', 'right_saddle_mouth',
                                                'left_saddle_line', 'right_saddle_line', 'head_saddle', 'mouth_saddle_wrap'))
NECK_TOP = (0, -6, 1.5)     # the neck box's top centre in head_parts
SEAT_Y = -6                 # model y of the jar's base: the socket plate's top, clear of the cap's raised back edge


def _equine(species, scale, upright, texture='stables_yoke'):
    top = at(species, 'head_parts', NECK_TOP)
    crown = at(species, 'head_parts', (NECK_TOP[0], NECK_TOP[1] - 1, NECK_TOP[2]))
    seat = [0, SEAT_Y, crown[2]]
    return fit_kit.entry(
        species, head=False, hide=EQUINE_HIDE, render_scale=scale,
        seat=dict(path='head_parts', at=seat, upright=upright),
        pieces=[dict(geo='stables_yoke', texture=texture, bones=['yoke'], path='head_parts', at=[0, top[1], top[2]],
                     rot=(30, 0, 0)),
                dict(geo='stables_yoke', texture=texture, bones=['socket'], path='head_parts', at=seat),
                dict(geo='stables_yoke', texture=texture, bones=['crown'], seat=True)])


# --- Caravan Department ----------------------------------------------------------------------------------------------
# the jar's base on the cuff's collar, in the head part's own space (stables_cuff_geo.py)
LLAMA_SEAT = (0, -14, -3)
CAMEL_SEAT = (0, -19.5, -11.5)
CAMEL_BONES = {'camel_husk': fit_kit.BONES['camel']}


def _llama():
    seat = at('llama', 'head', LLAMA_SEAT)
    return fit_kit.entry('llama', seat=dict(path='head', at=seat, upright=0.7),
                         pieces=[dict(geo='stables_cuff', bones=['llama'], path='head', at=seat),
                                 dict(geo='stables_cuff', bones=['llama_cap'], seat=True)])


def _camel(species, texture):
    bones = CAMEL_BONES if species != 'camel' else None
    seat = at(species, 'body/head', CAMEL_SEAT, bones)
    return fit_kit.entry(species, access='root', bones=bones, seat=dict(path='body/head', at=seat, upright=0.7),
                         pieces=[dict(geo='stables_cuff', texture=texture, bones=['camel'], path='body/head', at=seat),
                                 dict(geo='stables_cuff', texture=texture, bones=['camel_cap'], seat=True)])


# --- Dairy & Pork Division --------------------------------------------------------------------------------------------
# the jar's base on the shelf: 1 px over the body's top, over the chest's front edge (model px; stables_bracket_geo.py)
BRACKET = {
    'cow': ('cow', (0, 1, -8), 1.0),
    'sheep': ('sheep', (0, 5, -8), 1.0),
    'pig': ('pig', (0, 9, -8), 1.0),
    'goat': ('goat', (0.5, 5, -8), 1.0),
    'polar_bear': ('bear', (0, 5, -13), 1.2),
}


def _bracket(species):
    bone, seat, scale = BRACKET[species]
    return fit_kit.entry(species, render_scale=scale, seat=dict(path='body', at=list(seat), upright=0 if bone == 'bear' else 0.8),
                         pieces=[dict(geo='stables_bracket', bones=[bone], path='body', at=list(seat))])


# --- Small Animals Unit -----------------------------------------------------------------------------------------------
# the full-size jar's base in the yoke's socket, 8 px over the back (model px; stables_harness_geo.py)
HARNESS = {
    # species: (bone in the model, part, seat in model px, render scale)
    'cat': ('cat', 'body', (0, 6, -2), 0.8),
    'ocelot': ('cat', 'body', (0, 6, -2), 1.0),
    'fox': ('fox', 'body', (0, 5.5, 1), 1.0),
    'wolf': ('wolf', 'upper_body', (0, 2, -3), 1.0),
    'chicken': ('chicken', 'body', (0, 5, 0), 1.0),
}
# the chicken's beak and wattle are parts of their own, not of its head
CHICKEN = dict(access=('fields', {'head': 'head', 'body': 'body', 'beak': 'beak', 'red_thing': 'redThing'}),
               hide=('beak', 'red_thing'))


def _harness(species):
    bone, path, seat, scale = HARNESS[species]
    kw = CHICKEN if species == 'chicken' else {}
    bearing = 'button' if species == 'chicken' else 'turntable'
    # a full-size jar, kept level in the yoke's socket (upright 1) as the back tips: walking, crouching, sitting
    return fit_kit.entry(species, render_scale=scale, seat=dict(path=path, at=list(seat), upright=1),
                         pieces=[dict(geo='stables_harness', bones=[bone], path=path, at=list(seat)),
                                 dict(geo='stables_harness', bones=[bearing], seat=True)], **kw)


# a downsized head: the Reduced Jar in its cup, 3 px (model) over the back (the first cut's seats, 1 px higher for the
# cup's floor), kept about as upright as the first cut kept it (stables_harness_small_geo.py)
HARNESS_SMALL = {
    # species: (bone in the model, part, seat in model px, render scale, upright)
    'cat': ('cat', 'body', (0, 11, -3), 0.8, 0.85),
    'ocelot': ('cat', 'body', (0, 11, -3), 1.0, 0.85),
    'fox': ('fox', 'body', (0, 10.5, 1.5), 1.0, 0.75),
    'wolf': ('wolf', 'upper_body', (0, 7, -3), 1.0, 0.85),
    'chicken': ('chicken', 'body', (0, 10, -0.5), 1.0, 0),
}


def _harness_small(species):
    bone, path, seat, scale, upright = HARNESS_SMALL[species]
    kw = CHICKEN if species == 'chicken' else {}
    name, (entity, make) = fit_kit.entry(
        species, render_scale=scale, size='reduced', collar='none', seat=dict(path=path, at=list(seat), upright=upright),
        pieces=[dict(geo='stables_harness_small', bones=[bone], path=path, at=list(seat)),
                dict(geo='stables_harness_small', bones=['socket'], seat=True)], **kw)
    return name + '.reduced', (entity, make)


FITS = dict([
    _equine('horse', 1.1, 0.7),
    # the pack animals' yoke in hemp webbing and steel
    _equine('donkey', 0.87, 0.7, 'stables_yoke_pack'),
    _equine('mule', 0.92, 0.7, 'stables_yoke_pack'),
    _llama(),
    _camel('camel', 'stables_cuff'),
    _camel('camel_husk', 'stables_cuff_husk'),
] + [_bracket(s) for s in BRACKET] + [_harness(s) for s in HARNESS] + [_harness_small(s) for s in HARNESS_SMALL])
