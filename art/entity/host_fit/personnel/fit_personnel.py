"""Personnel & Heavy Plant: how the company fits a jar to its walking staff, its golems and its big ones. Each entry
is the species' fit (fit_kit.entry), every position in the creature's model space at rest (px, y down, the front
toward -z, x the creature's left), its fitting's model and numbers in the `*_geo.py` beside this file, the sheets from
paint_personnel.py.

- Personnel (zombie, husk, drowned, skeleton, stray, parched, piglin, villager, witch, enderman, creaking): the
  Personnel Gorget, a socket plate on the shoulders and lames down the chest and back, on the `body` part (it leans
  and turns with the body). Rusted for the dead, polished for the living, gilt for the piglin, wood for the creaking.
  The robed cut for villagers and witches, the tall cut for endermen.
- Facilities (iron golem, copper golem): the Boiler Collar, sunk on the golem's shoulders; the Copper Bracket, a deck
  and a carrier frame on which the copper golem carries its full-size jar; for a downsized head, the first cut's
  small bracket and a steel cup round the Reduced Jar's foot (`copper_golem.reduced`).
- Heavy Plant (ravager, warden, sniffer): the Cage Bracket on the ravager's neck, the Sculk Seal on the warden's
  shoulders, the Saddle Plate on the sniffer's back.

The heads go as before (each model's head part, and everything on it: hats, noses, ears, horns, tendrils, overlays).
Reduced gorgets hold the nine-pixel jar foot directly. Their seats stay at the full cut's height.
"""
import os
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, os.path.join(HERE, '..'))
import fit_kit  # noqa: E402

HUMANOID = ('fields', {'head': 'head', 'body': 'body', 'right_arm': 'rightArm'})

# the rest chains of parts the staff fit's table has not got (root first): the supplier's creatures (vanilla 26.2's
# layer definitions, which the supplier's models match) and the warden (vanilla 1.21.1)
BONES = {
    # SkeletonModel, as the skeleton's
    'parched': {'body': [[0.0, 0.0, 0.0, 0.0, 0.0, 0.0]]},
    # CreakingModel: root() is the part "root" at (0, 24, 0), upper_body at (-1, -19, 0) under it
    'creaking': {'root/upper_body': [[0.0, 24.0, 0.0, 0.0, 0.0, 0.0], [-1.0, -19.0, 0.0, 0.0, 0.0, 0.0]]},
    # CopperGolemModel: body at (0, -5, 0) under the root, the renderer moving the model down 1.5 blocks: read with the
    # feet at y 24 as vanilla's translated mesh is (the frame the neck is measured in; the body's own space is the same)
    'copper_golem': {'body': [[0.0, 19.0, 0.0, 0.0, 0.0, 0.0]]},
    # WardenModel: bone at (0, 24, 0), body at (0, -21, 0) under it
    'warden': {'bone/body': [[0.0, 24.0, 0.0, 0.0, 0.0, 0.0], [0.0, -21.0, 0.0, 0.0, 0.0, 0.0]]},
}


def _seated(geo, texture, path, at):
    """A seat at `at` on `path`, with the fitting's model drawn there (its origin is the seat). The jar is always its
    own size (the head in it 1:1); the fitting adapts to it."""
    seat = dict(path=path, at=at, rot=(0, 0, 0))
    return dict(seat=seat, pieces=[dict(geo=geo, texture=texture, path=path, at=at, rot=(0, 0, 0))])


def _gorget(species, texture, render_scale=1.0, access=None, entity=None):
    """The standard cut: the seat a pixel over the shoulders' top (y 0)."""
    return fit_kit.entry(species, entity=entity, access=access, bones=BONES, render_scale=render_scale,
                         **_seated('personnel_gorget', texture, 'body', (0, -1, 0)))


FITS = dict([
    # the dead: rusted. The husk is drawn 1.0625 times.
    _gorget('zombie', 'personnel_gorget_rusted'),
    _gorget('husk', 'personnel_gorget_rusted', render_scale=1.0625),
    _gorget('drowned', 'personnel_gorget_rusted'),
    _gorget('skeleton', 'personnel_gorget_rusted'),
    _gorget('stray', 'personnel_gorget_rusted'),
    _gorget('parched', 'personnel_gorget_rusted', access=HUMANOID),
    # the living: the piglin's in gilt
    _gorget('piglin', 'personnel_gorget_gilt'),
    # the robed cut: over the jacket's top (half a pixel over the body's), the renderers' 0.9375
    fit_kit.entry('villager', bones=BONES, render_scale=0.9375,
                  **_seated('personnel_gorget_robe', 'personnel_gorget_polished', 'body', (0, -1.5, 0))),
    fit_kit.entry('witch', bones=BONES, render_scale=0.9375,
                  **_seated('personnel_gorget_robe', 'personnel_gorget_polished', 'body', (0, -1.5, 0))),
    # the tall cut: the shoulders at y -14, the seat 5 px over them on the neck
    fit_kit.entry('enderman', bones=BONES, collar='none',
                  **_seated('personnel_gorget_tall', 'personnel_gorget_tall', 'body', (0, -19, 0))),
    # the creaking: the standard cut in wood on its upper body, over its head's old block (x -7..-1, top y -6) and
    # clear of its left shoulder's spike (x 5..8, up to y -9) beside the ring
    fit_kit.entry('creaking', access='root_child', bones=BONES,
                  **_seated('personnel_gorget', 'personnel_gorget_wood', 'root/upper_body', (-3, -7, 0.5))),
    # the golems: on the body, a pixel over the shoulders (the iron golem's floor plate); the copper golem's full-size
    # jar on its carrier deck, 4 px over the shoulders (a pixel clear of a level-swung arm)
    fit_kit.entry('iron_golem', bones=BONES,
                  **_seated('personnel_boiler_collar', 'personnel_boiler_collar', 'body', (0, -10, -1))),
    fit_kit.entry('copper_golem', access='root', bones=BONES,
                  **_seated('personnel_copper_bracket', 'personnel_copper_bracket', 'body', (0, 9, 0))),
    # Heavy Plant: the ravager's in front of its neck's stub, on the neck; the warden's on its shoulders; the sniffer's
    # on its back. Each jar is held by its fitting, so it leans as the body leans (no upright: it would turn in it)
    fit_kit.entry('ravager', bones=BONES,
                  **_seated('personnel_ravager_cage', 'personnel_ravager_cage', 'neck', (0, 2, -21.5))),
    fit_kit.entry('warden', access='root', bones=BONES,
                  **_seated('personnel_sculk_collar', 'personnel_sculk_collar', 'bone/body', (0, -11, 1))),
    fit_kit.entry('sniffer', bones=BONES,
                  **_seated('personnel_saddle_plate', 'personnel_saddle_plate', 'root/bone/body', (0, -11.5, -11))),
])

def _reduced_gorget(make):
    """Inherit the full cut's body chain, seat and neck. The whole gorget sits in the jar's rigid frame
    so husks and robed staff have the same clearance around the foot as the standard body.
    """
    def reduced():
        fit = make()
        piece, = fit['pieces']
        cup = dict(geo=piece['geo'] + '_small', texture=piece['texture'] + '_small', seat=True)
        return dict(fit, size='reduced', collar='none', pieces=[cup])

    return reduced


for _species in ('zombie', 'husk', 'drowned', 'skeleton', 'stray', 'parched', 'piglin', 'creaking', 'villager', 'witch'):
    _entity, _make = FITS[_species]
    FITS[_species + '.reduced'] = (_entity, _reduced_gorget(_make))

# a downsized head on the copper golem: the first cut's bracket brought back round the Reduced Jar, its plate where the
# first cut's was and the jar a pixel over it in a steel cup (drawn in the seat's own frame); no seat scale
_name, _made = fit_kit.entry('copper_golem', access='root', bones=BONES, size='reduced', collar='none',
                             seat=dict(path='body', at=(0, 9, 0), rot=(0, 0, 0)),
                             pieces=[dict(geo='personnel_copper_bracket_small', bones=['bracket'], path='body', at=(0, 9, 0)),
                                     dict(geo='personnel_copper_bracket_small', bones=['socket'], seat=True)])
FITS[_name + '.reduced'] = _made

# The narrow shoes ride at the same height as the wide ones.
_name, _made = fit_kit.entry('enderman', bones=BONES, size='reduced', collar='none',
                             seat=dict(path='body', at=(0, -19, 0)),
                             pieces=[dict(geo='personnel_gorget_tall_small', seat=True)])
FITS[_name + '.reduced'] = _made

FITTINGS = ('personnel_gorget', 'personnel_gorget_robe', 'personnel_gorget_tall', 'personnel_boiler_collar',
            'personnel_copper_bracket', 'personnel_ravager_cage', 'personnel_sculk_collar', 'personnel_saddle_plate',
            'personnel_copper_bracket_small', 'personnel_gorget_tall_small',
            'personnel_gorget_small', 'personnel_gorget_robe_small')
