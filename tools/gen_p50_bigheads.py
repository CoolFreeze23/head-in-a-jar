"""0.8.4, big heads at their true size: a head is always 1:1, in its jar too (form/BigHeads.java).

The standard jar holds most heads at their true size. A head too big for its jar's glass is kept in an Overflow Bell on
the jar's base (the client measures it; nothing is stored), and the giants, too big for the biggest bell, are reduced on
intake at the saw, which goes on their record. The bells are the S and the M (one block, one and a half). Writes the two tags and the lines in English and Brazilian Portuguese (invólucro is the house word
for enclosure, campânula a glass bell jar, almoxarifado stores); the action-bar lines are checked under the generator's
width.

The oversize list is the measurement's (the client's true box of every head against the Life Support Jar's glass, 12.4
px across held close and 11.2 tall, the Vanilla Backport's creatures included), so the saw's line and the Tank's
refusal agree with what is drawn. A slime or magma cube is oversize by its size (2 and 3), a giant at 4 and up, in the code.
"""
from gen_p44_supplier import opt

R = 'refusal.headinajar.'
M = 'message.headinajar.'

# the giants, reduced on intake: the six too big for any bell, and the strider and the camel, too big for the biggest
# (the M: a two-block Bell L read on film as glass a player walks through, so it was not issued). The happy ghast and the
# camel husk are the Vanilla Backport's on 1.21.1. A slime or magma cube of size 4 and up is one too, in the code.
INTAKE = ['minecraft:ghast', opt('happy_ghast'), 'minecraft:elder_guardian', 'minecraft:giant', 'minecraft:guardian',
          'minecraft:warden', 'minecraft:strider', 'minecraft:camel', opt('camel_husk')]
# too big for a standard jar's glass, kept in an Overflow Bell (the Vanilla Backport's are optional)
OVERSIZE = ['ravager', 'shulker', 'llama', 'trader_llama', 'witch', 'sniffer',
            'hoglin', 'zoglin', 'salmon', 'glow_squid', 'squid', opt('creaking'), 'bee', 'goat', opt('copper_golem'),
            'silverfish', 'panda', 'pufferfish', 'vex', 'bogged', 'illusioner', 'piglin', 'piglin_brute',
            'zombie_villager', opt('nautilus'), opt('zombie_nautilus'), 'cod', 'zombified_piglin', 'axolotl', 'horse']

LINES = [
    (M + 'saw.bell', 'Exceeds standard enclosure. Overflow Bell fitted, at no cost to the company.',
     'Excede o invólucro padrão. Campânula de Excesso, sem custo para a empresa.'),
    ('item.headinajar.jarred_head.bell', 'Exceeds standard enclosure. Overflow Bell fitted.',
     'Excede o invólucro padrão. Campânula de Excesso instalada.'),
    ('jade.headinajar.bell', 'Overflow Bell: exceeds standard enclosure', 'Campânula de Excesso: excede o invólucro padrão'),
    (M + 'saw.intake', 'Head exceeds every enclosure in stores. Reduced on intake to %s%%.',
     'Excede todo invólucro do almoxarifado. Reduzida na admissão para %s%%.'),
    ('item.headinajar.jarred_head.intake', 'Reduced on intake to %s%%. No jar in stores holds it whole.',
     'Reduzida na admissão para %s%%. Nenhum pote do almoxarifado a comporta inteira.'),
    ('item.headinajar.jarred_head.intake_old', 'Reduced on intake (before records began): %s%%.',
     'Reduzida na admissão (antes dos registros): %s%%.'),
    ('jade.headinajar.intake', 'Reduced on intake: %s%%', 'Reduzida na admissão: %s%%'),
    ('staff.headinajar.history.intake', 'Reduced on intake day %s: %s%%.', 'Reduzida na admissão no dia %s: %s%%.'),
    (R + 'therapy.intake', 'Rehydration declined. Reduction on intake is final. Stores has nothing bigger.',
     'Reidratação negada. A redução na admissão é definitiva. Não há pote maior.'),
    (R + 'downsizing.oversize', 'The %s exceeds standard enclosure. Not downsized further.',
     '%s excede o invólucro padrão. Sem nova redução.'),
    ('staff.headinajar.complaint.intake', 'I came in bigger than this.', 'Eu entrei maior que isso.'),
]
ARGS = {
    M + 'saw.intake': lambda i: [['15']],
    R + 'downsizing.oversize': lambda i: [[('Ravager', 'Devastador')[i]], [('Zombified Piglin', 'Piglin Zumbificado')[i]]],
}


def _tag(e):
    return e if isinstance(e, dict) else (e if ':' in e else 'minecraft:' + e)


def run(EN, PT, write, shaped):
    from gen_p43_moments import OURS
    keys = [k for k, _e, _p in LINES]
    assert len(keys) == len(set(keys))
    taken = [key for key in keys if key in EN]
    assert not taken, f'already in the language files: {taken}'
    for key, en, pt in LINES:
        EN[key], PT[key] = en, pt
    OURS.update(keys)
    giants = {e['id'] if isinstance(e, dict) else e for e in INTAKE}
    over = [_tag(e) for e in OVERSIZE]
    assert not giants & {e['id'] if isinstance(e, dict) else e for e in over}
    write('data/headinajar/tags/entity_type/saw/intake_reduction.json', {'values': INTAKE})
    write('data/headinajar/tags/entity_type/saw/oversize_head.json', {'values': over})
    # the jarred head's sprite: in its bell (bigness 1), reduced on intake (bigness 2); the property is the client's
    # (client/jars/JarsClient). gen_p49 wrote the model; its downsized and shelved overrides stay last, so they win.
    for name in ('bell', 'intake'):
        write(f'assets/headinajar/models/item/jarred_head_{name}.json',
              {'parent': 'minecraft:item/generated', 'textures': {'layer0': f'headinajar:item/jarred_head_{name}'}})
    import json
    import os
    path = 'assets/headinajar/models/item/jarred_head.json'
    model = json.load(open(os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', 'src', 'main', 'resources', path), encoding='utf-8'))
    model['overrides'] = [{'predicate': {'headinajar:bigness': 1}, 'model': 'headinajar:item/jarred_head_bell'},
                          {'predicate': {'headinajar:bigness': 2}, 'model': 'headinajar:item/jarred_head_intake'}] +         [o for o in model['overrides'] if 'headinajar:bigness' not in o['predicate']]
    write(path, model)
    import gen_p39_dna as D
    saved = D.ACTION_BAR_ARGS
    D.ACTION_BAR_ARGS = ARGS
    try:
        D._check_action_bar(EN, PT, keys)
    finally:
        D.ACTION_BAR_ARGS = saved
