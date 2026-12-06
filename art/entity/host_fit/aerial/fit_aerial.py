"""The Aerial Survey Division: how the company fits a jar to a ghast or a happy ghast (fit_table.py picks this up).

A ghast is a head with tentacles; nothing is cut off it, and the head in its jar is never sized up to the ghast. So the
Division gives the jar the ghast's reach: the Lookout Neck (aerial_neck_geo.py has its numbers and the read), a
three-length brass neck on a turret on the crown, holding the jar out past the brow in a level cradle. The happy ghast
wears the Rideshare issue, shorter and in hi-vis, in front of its passenger seats.

The neck is built at our own 16 px to a block and drawn at 1/4.5 of the ghast's model scale (1/4 on the happy ghast),
so it is the jar's own pixel size. It moves in code (HostFitMotion): the float nods up the neck, the neck trails as the
ghast flies and swings out as it turns, the cradle keeps the jar level. The seat rides the cradle's `seat` bone as
drawn; its `at` is the same point at rest (the host file's neck, and where the jar goes if the neck is not loaded).

Model space: px of the ghast's own model (texels), y down, front -z. The ghast's body box is 16 texels about its pivot
(0, 17.6, 0) (vanilla 1.21.1 GhastModel), its crown at y 9.6; the happy ghast's about (0, 16, 0) (vanilla 26.2,
which the supplier copies), its crown at y 8.
"""
import os
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, os.path.normpath(os.path.join(HERE, '..')))
sys.path.insert(0, HERE)
import fit_kit  # noqa: E402
import aerial_neck_geo as N  # noqa: E402

FITTINGS = ('aerial_neck', 'aerial_neck_happy')

# the neck's motion (HostFitMotion): per joint [share of the spring's pitch, of its roll, of the float, ticks behind
# the float]. The float nods 2.5 degrees a joint on a 90-tick swell and rolls 1.5 on a 140-tick one, each joint 10 ticks
# behind the one under it, so the nod runs up the neck; the cradle takes back most of what the lengths add, so the jar
# rides level with a little of the swing left in it.
MOTION = {
    'aerial_neck': dict(lean=40, turn=1.2, spring=[0.025, 0.125], max=14, bob=[2.5, 90], sway=[1.5, 140],
                        joints={'neck_a': [0.3, 0.3, 1, 0], 'neck_b': [0.35, 0.35, 1, 10], 'neck_c': [0.35, 0.35, 1, 20],
                                'cradle': [-0.85, -0.85, -2.6, 20]}),
    'aerial_neck_happy': dict(lean=30, turn=1.0, spring=[0.03, 0.14], max=12, bob=[2, 80], sway=[1.2, 120],
                              joints={'neck_a': [0.3, 0.3, 1, 0], 'neck_b': [0.35, 0.35, 1, 8], 'neck_c': [0.35, 0.35, 1, 16],
                                      'cradle': [-0.85, -0.85, -2.6, 16]}),
}


def _neck(species, geo, crown_y, render_scale):
    k = 1.0 / render_scale
    x, y, z = N.rest(geo)
    # the neck's frame (y up, front -Z, our px) in the model's (y down, mirrored, ghast texels): x and y flip
    seat_at = (round(-x * k, 4), round(crown_y - y * k, 4), round(z * k, 4))
    name, (ent, make) = fit_kit.entry(species, None, seat=dict(path='body', at=seat_at), collar='none',
                                      pieces=[dict(geo=geo, path='body', at=(0, crown_y, 0))], render_scale=render_scale)

    def full():
        f = make()
        f['pieces'][0]['scale'] = round(k, 6)
        f['pieces'][0]['motion'] = MOTION[geo]
        f['seat']['piece'] = 0
        f['seat']['geo_bone'] = 'seat'
        return f
    return name, (ent, full)


FITS = dict([_neck('ghast', 'aerial_neck', 9.6, 4.5), _neck('happy_ghast', 'aerial_neck_happy', 8, 4.0)])
