"""Particles are tinted by the renderer. Shade the folded side of a sprite
without baking in a job colour or changing coverage, age, size or frame order.
"""
def paint(key, im, colors, root):
    name = key.split('/')[-1][:-4]
    out = im.copy()
    p = out.load()
    if name.startswith(('jar_lamp', 'jar_cracks', 'jar_leak')):
        return out  # exact safety colours and damage masks
    for y in range(im.height):
        for x in range(im.width):
            r, g, b, a = p[x, y]
            if not a:
                continue
            light = y <= (im.height-1)/2 and x <= im.width/2
            dry = x == 0 or not im.getpixel((x-1, y))[3]
            top = y == 0 or not im.getpixel((x, y-1))[3]
            if name == 'jar_puddle':
                # A short highlight on the upper lip. The transparent fringe
                # belongs to the HUD, so never expand that silhouette.
                code = 'l0' if a < 150 else 'l0.5'
                if y <= 5 and top and 4 <= x <= 9:
                    code = 'l2'
                elif x > 9 and y > 8:
                    code = 't0.5'
            elif name.startswith('jar_splat'):
                code = 'g3' if (r, g, b) == colors['n5'] else ('l2' if light else 'l1')
                if light and dry:
                    code = 'e5'
            elif name == 'jar_breath':
                code = 'g3' if top or dry else 'n5'
            elif name == 'custody_shell':
                code = 't4' if (r, g, b) == colors['t4'] else 'l2'
            elif name == 'beam_ribbon':
                # The beam wraps along its height. Shade across its width only.
                code = 'e5' if r >= 249 else ('e4.5' if r >= 230 else 'e2.5')
            elif name.startswith('scent'):
                code = 'v4' if r == 237 else ('v3.5' if light else 'v2.5')
            elif name.startswith(('mote', 'puff', 'static')):
                code = 'n5' if r >= 249 else ('n4.5' if r >= 230 else 'n4')
            elif name.startswith(('bubble', 'ring')):
                code = 'e5' if light and (dry or top) else ('g3' if r >= 230 else 'g2.5')
            else:
                # Paper fragments and sparks have a light-catching tip.
                code = 'e5' if light and (dry or top) else ('e4' if r >= 230 else 'e2.5')
            p[x, y] = (*colors[code], a)
    return out
