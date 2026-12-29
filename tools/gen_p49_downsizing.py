"""0.8.4, Downsizing: a head wrung dry through a dry sponge to 0.6, re-jarred in a Reduced Jar, and kept small everywhere
until Rehydration Therapy at a Life Support Cradle (form/Downsizing.java).

Writes the lines in English and Brazilian Portuguese (the pun is enxugamento: corporate downsizing, and wringing dry),
the Reduced Jar's item model and its one recipe (alone, it gives a Life Support Jar back), the jarred head's item model
again with its downsized override, and the Downsizing Tank's own section (block, recipe, loot, handbook). Each section
is its own list and function, run in order; the action-bar lines are checked under the generator's width.
"""
import json
import os

HERE = os.path.dirname(os.path.abspath(__file__))
RES = os.path.join(HERE, '..', 'src', 'main', 'resources')
R = 'refusal.headinajar.'
M = 'message.headinajar.'

# --- the head, the jar and the paperwork -----------------------------------------------------------------------------
CORE_LINES = [
    ('item.headinajar.reduced_jar', 'Reduced Jar', 'Pote Reduzido'),
    ('item.headinajar.reduced_jar.desc', 'Issued by the Downsizing Tank. Two module slots. Holds 40% less saline.',
     'Emitido pelo Tanque de Enxugamento. Dois encaixes de módulo. Comporta 40% menos soro.'),
    ('item.headinajar.jarred_head.downsized', 'Downsized day %s: 60%%.', 'Enxugada no dia %s: 60%%.'),
    ('hostfit.headinajar.reducer_bushing', 'Reducer Bushing', 'Bucha de Redução'),
    ('hostfit.headinajar.full_size_yoke', 'Full-Size Yoke', 'Canga para Tamanho Real'),
    # a host's fitting as Jade names it (its first piece; a piece with no name here is the plain Company Fitting)
    ('hostfit.headinajar.fitting', 'Company Fitting', 'Encaixe da Empresa'),
    ('hostfit.headinajar.stables_yoke', 'Equine Depot Yoke', 'Canga do Depósito Equino'),
    ('hostfit.headinajar.stables_cuff', 'Caravan Cuff', 'Colar da Caravana'),
    ('hostfit.headinajar.stables_bracket', 'Dairy & Pork Bracket', 'Suporte de Laticínios e Suínos'),
    ('hostfit.headinajar.stables_harness', 'Small Animals Harness', 'Arreio de Pequenos Animais'),
    ('hostfit.headinajar.special_annexe', 'Arachnid Annexe Webbing', 'Correame do Anexo Aracnídeo'),
    ('hostfit.headinajar.special_annexe_cave', 'Arachnid Annexe Webbing, Cave Grade', 'Correame do Anexo Aracnídeo, Modelo Caverna'),
    ('hostfit.headinajar.special_mantle', 'Marine Wing Mantle Seal', 'Vedação de Manto da Ala Marinha'),
    ('hostfit.headinajar.special_hull', 'Marine Wing Hull Collar', 'Colar de Casco da Ala Marinha'),
    ('hostfit.headinajar.special_cradle', 'Night Shift Mast', 'Mastro do Turno da Noite'),
    ('hostfit.headinajar.special_harness', 'Night Shift Harness', 'Arreio do Turno da Noite'),
    ('hostfit.headinajar.personnel_gorget', 'Personnel Gorget', 'Gorjal de Pessoal'),
    ('hostfit.headinajar.personnel_gorget_tall', 'Personnel Gorget, Long Neck', 'Gorjal de Pessoal, Pescoço Longo'),
    ('hostfit.headinajar.personnel_gorget_robe', 'Personnel Gorget, Robed', 'Gorjal de Pessoal, de Túnica'),
    ('hostfit.headinajar.personnel_boiler_collar', 'Facilities Boiler Collar', 'Colar de Caldeira da Manutenção'),
    ('hostfit.headinajar.personnel_copper_bracket', 'Facilities Copper Bracket', 'Suporte de Cobre da Manutenção'),
    ('hostfit.headinajar.personnel_ravager_cage', 'Heavy Plant Cage Bracket', 'Gaiola de Equipamento Pesado'),
    ('hostfit.headinajar.personnel_sculk_collar', 'Heavy Plant Sculk Seal', 'Vedação de Sculk de Equipamento Pesado'),
    ('hostfit.headinajar.personnel_saddle_plate', 'Heavy Plant Saddle Plate', 'Placa de Sela de Equipamento Pesado'),
    ('hostfit.headinajar.special_blast_collar', 'Padded Blast Collar', 'Colar Antiexplosão Acolchoado'),
    ('hostfit.headinajar.special_heat_ring', 'Heat-Shielded Ring', 'Anel com Escudo Térmico'),
    ('hostfit.headinajar.special_cage', 'Tethered Cage', 'Gaiola Amarrada'),
    ('hostfit.headinajar.special_frog_saddle', 'Frog Saddle', 'Sela de Sapo'),
    ('hostfit.headinajar.special_turtle_saddle', 'Turtle Saddle', 'Sela de Tartaruga'),
    ('hostfit.headinajar.special_insulator', 'Insulated Gasket', 'Junta Isolada'),
    ('hostfit.headinajar.aerial_neck', 'Lookout Neck', 'Pescoço de Vigia'),
    ('hostfit.headinajar.aerial_neck_happy', 'Lookout Neck, Rideshare Issue', 'Pescoço de Vigia, Versão Carona'),
    ('hostfit.headinajar.nautilus_mount', 'Shell Mount', 'Suporte de Concha'),
    ('hostfit.headinajar.nautilus_mouth', 'Mouth Mount', 'Suporte de Boca'),
    # a downsized head's small fittings (the jar is small because the head is)
    ('hostfit.headinajar.personnel_gorget_small', 'Personnel Gorget', 'Gorjal de Pessoal'),
    ('hostfit.headinajar.personnel_gorget_robe_small', 'Personnel Gorget, Robed', 'Gorjal de Pessoal, de Túnica'),
    ('hostfit.headinajar.personnel_gorget_tall_small', 'Personnel Gorget, Long Neck', 'Gorjal de Pessoal, Pescoço Longo'),
    ('hostfit.headinajar.special_blast_collar_small', 'Padded Blast Collar', 'Colar Antiexplosão Acolchoado'),
    ('hostfit.headinajar.stables_harness_small', 'Small Animals Harness, Reduced Grade', 'Arreio de Pequenos Animais, Modelo Reduzido'),
    ('hostfit.headinajar.special_annexe_small', 'Arachnid Annexe Webbing, Reduced Grade', 'Correame do Anexo Aracnídeo, Modelo Reduzido'),
    ('hostfit.headinajar.special_frog_saddle_small', 'Frog Saddle, Reduced Grade', 'Sela de Sapo, Modelo Reduzido'),
    ('hostfit.headinajar.special_turtle_saddle_small', 'Turtle Saddle, Reduced Grade', 'Sela de Tartaruga, Modelo Reduzido'),
    ('hostfit.headinajar.personnel_copper_bracket_small', 'Facilities Copper Bracket, Reduced Grade', 'Suporte de Cobre da Manutenção, Modelo Reduzido'),
    ('hostfit.headinajar.nautilus_mount_small', 'Shell Mount, Reduced Grade', 'Suporte de Concha, Modelo Reduzido'),
    ('hostfit.headinajar.nautilus_mouth_small', 'Mouth Mount, Reduced Grade', 'Suporte de Boca, Modelo Reduzido'),
    ('hostfit.headinajar.sonar_dome', 'Sonar Dome', 'Cúpula Sonar'),
    # refusals
    (R + 'downsizing.heavy', "The %s's head is above standard. Heavy heads stay heavy.",
     'Cabeça de %s acima do padrão. Cabeça pesada fica pesada.'),
    (R + 'downsizing.management', 'Your jar is above the standard grade. Management is not downsized.',
     'Seu pote está acima do padrão. A gerência não é enxugada.'),
    (R + 'downsizing.already', 'Already downsized. There is a minimum.', 'Já foi enxugada. Existe um mínimo.'),
    (R + 'downsizing.no_sponge', 'Needs a dry sponge. The water has to go somewhere.',
     'Precisa de uma esponja seca. A água tem que ir para algum lugar.'),
    (R + 'downsizing.wet_sponge', 'That sponge is full. Dry it first.', 'Essa esponja já está cheia. Seque antes.'),
    (R + 'downsizing.seconded', 'That head is out on secondment. Downsize it when it is back.',
     'Cabeça em destacamento. Enxugue quando voltar.'),
    (R + 'downsizing.no_head', 'Only a head in a jar is downsized. Bring one.', 'Só se enxuga cabeça em pote. Traga uma.'),
    (R + 'saw.reduced_jar', 'Reduced Jars are issued, not filled. Use the Downsizing Tank.',
     'Pote Reduzido é emitido, não enchido. Use o Tanque de Enxugamento.'),
    (R + 'therapy.not_yours', 'That head is not yours to rehydrate. It must ask in person.',
     'A cabeça não é sua. Ela precisa pedir a reidratação pessoalmente.'),
    (R + 'therapy.full_size', 'That head is already its full size. Therapy is not a perk.',
     'Essa cabeça já está no tamanho original. Terapia não é benefício.'),
    # messages (action bar)
    (M + 'downsizing.admitted', 'Admitted for Downsizing. About a minute. Please remain still.',
     'Internado para Enxugamento. Cerca de um minuto. Favor não se mexer.'),
    (M + 'downsizing.done_self', 'Downsized. Your head is 60% of what it was. Your hat fits loosely.',
     'Enxugamento feito. Cabeça a 60% do tamanho original. Chapéu folgado.'),
    (M + 'downsizing.done', '%s downsized. Wages unchanged. Saline is not.', '%s enxugado. O salário é o mesmo. O soro, não.'),
    (M + 'downsizing.surplus', 'One module surplus to requirements. Returned to stores.',
     'Um módulo excedente. Devolvido ao almoxarifado.'),
    (M + 'downsizing.interrupted', 'Downsizing interrupted. The sponge keeps what it took.',
     'Enxugamento interrompido. A esponja fica com o que tirou.'),
    (M + 'therapy.head_admitted', 'Admitted for Rehydration Therapy. Four stages back to the old size. Hold still.',
     'Internado para Reidratação. Quatro etapas até o tamanho antigo. Quieto.'),
    (M + 'therapy.rehydrated', 'Rehydrated to full size. The Reduced Jar is returned to stores.',
     'Reidratado ao tamanho original. O Pote Reduzido volta ao almoxarifado.'),
    (M + 'therapy.rehydrate_hint', 'Downsized head docked. Sneak and use the Cradle for Rehydration.',
     'Cabeça enxugada no berço. Agache e use o Berço para a Reidratação.'),
    # staff, the bell, Jade, the memo
    ('staff.headinajar.history.downsized', 'Downsized day %s.', 'Enxugado no dia %s.'),
    ('staff.headinajar.history.rehydrated', 'Rehydrated day %s.', 'Reidratado no dia %s.'),
    ('staff.headinajar.complaint.downsized', 'I used to be bigger than this.', 'Eu já fui maior que isso.'),
    ('bell.headinajar.roomy_fit', 'Plenty of room. Too much room.', 'Sobra espaço. Sobra até demais.'),
    ('jade.headinajar.downsized', 'Downsized: 60%', 'Enxugada: 60%'),
    ('jade.headinajar.fitting', 'Fitting: %s', 'Encaixe: %s'),
    ('jade.headinajar.fitting.downsized', 'Fitting: %s (downsized head)', 'Encaixe: %s (cabeça enxugada)'),
    ('jade.headinajar.fitting.full_size', 'Fitting: %s (full-size head)', 'Encaixe: %s (cabeça em tamanho real)'),
    ('jade.headinajar.fitting.bushing', 'Fitting: %s, with Reducer Bushing', 'Encaixe: %s, com Bucha de Redução'),
    ('memo.headinajar.downsizing',
     'Downsizing. The head is smaller; the company is not. Saline costs are down 40%. Wages are unchanged. '
     'Morale is a separate matter.',
     'Enxugamento. A empresa enxugou o quadro. Desta vez, literalmente. O gasto com soro caiu 40%. O salário é o '
     'mesmo. O moral é outro assunto.'),
    # an operator's tools
    ('command.headinajar.downsized', '%s is downsized', '%s foi enxugado'),
    ('command.headinajar.rehydrated', '%s is rehydrated', '%s foi reidratado'),
]
CORE_ARGS = {
    R + 'downsizing.heavy': lambda i: [[('Ravager', 'Devastador')[i]]],
    M + 'downsizing.done': lambda i: [[('No. 0042 (Cat)', 'Nº 0042 (Gato)')[i]]],
}


def _core(EN, PT, write, shaped):
    write('assets/headinajar/models/item/reduced_jar.json',
          {'parent': 'minecraft:item/generated', 'textures': {'layer0': 'headinajar:item/reduced_jar'}})
    # a jarred head in a Reduced Jar has its own sprite (the property is the recorded jar: client/ClientSetup)
    write('assets/headinajar/models/item/jarred_head_reduced.json',
          {'parent': 'minecraft:item/generated', 'textures': {'layer0': 'headinajar:item/jarred_head_reduced'}})
    # the Jarred Head's own model also carries gen_p48_copper's shelf entries (the shelf draws the real jar and the
    # sprite steps aside); the shelved override comes last so it wins for a Reduced Jar on a shelf too
    write('assets/headinajar/models/item/jarred_head.json',
          {'parent': 'minecraft:item/generated', 'textures': {'layer0': 'headinajar:item/jarred_head'},
           'display': {'on_shelf': {'rotation': [0, 180, 0], 'translation': [0, 0, 0], 'scale': [1, 1, 1]}},
           'overrides': [{'predicate': {'headinajar:reduced': 1}, 'model': 'headinajar:item/jarred_head_reduced'},
                         {'predicate': {'headinajar:shelved': 1}, 'model': 'headinajar:item/jarred_head_shelved'}]})
    # the Reduced Jar alone gives a Life Support Jar back (as the Compact and Life Support Jars turn into each other)
    write('data/headinajar/recipe/life_support_jar_from_reduced.json', {
        'type': 'minecraft:crafting_shapeless', 'category': 'equipment',
        'ingredients': [{'item': 'headinajar:reduced_jar'}],
        'result': {'id': 'headinajar:life_support_jar', 'count': 1}})


# --- the Downsizing Tank ---------------------------------------------------------------------------------------------
TANK_LINES = [
    ('block.headinajar.downsizing_tank', 'Downsizing Tank', 'Tanque de Enxugamento'),
    ('block.headinajar.downsizing_tank.desc',
     'A dry sponge shrinks the head to 60% of its original size until rehydration.',
     'A esponja seca reduz a cabeça a 60% do tamanho original até a reidratação.'),
    ('block.headinajar.downsizing_tank.desc2',
     'Takes a head in a Life Support or Compact Jar. Undone only by Rehydration at a Life Support Cradle.',
     'Aceita cabeça em Pote de Suporte Vital ou Compacto. Só se desfaz com Reidratação no Berço de Suporte Vital.'),
    ('jade.headinajar.downsizing.progress', 'Downsizing: %s%%', 'Enxugando: %s%%'),
    # refusals (the Tank's own; the head's are above)
    (R + 'downsizing.no_saline', 'Needs Cranial Saline. The brine does not top itself up.',
     'Precisa de Soro Craniano. A salmoura não se repõe sozinha.'),
    (R + 'downsizing.occupied', 'The Tank is occupied. One head at a time.', 'O Tanque está ocupado. Uma cabeça por vez.'),
    (R + 'downsizing.trays_full', 'The trays are full. Empty them first; this is not storage.',
     'As bandejas estão cheias. Esvazie antes; aqui não é depósito.'),
    (R + 'downsizing.no_power', 'No power. A %s beside it, please.', 'Sem energia. Uma %s ao lado, por favor.'),
    (R + 'downsizing.no_room', 'No room in the vat. Clear it before you are admitted.',
     'Não há espaço no tanque. Libere antes da internação.'),
]
TANK_ARGS = {
    R + 'downsizing.no_power': lambda i: [[('Galvanic Pile', 'Pilha Galvânica')[i]]],
}

TANK = 'downsizing_tank'
# The Tank's page in the handbook (Life Support, after the Body Printer) and its JEI information
TANK_ENTRY = {
    'cat': 'life_support', 'id': TANK, 'sort': 4, 'icon': 'headinajar:' + TANK,
    'en': 'The Downsizing Tank', 'pt': 'O Tanque de Enxugamento',
    'pages': [
        ('crafting', 'headinajar:' + TANK,
         'A jarred head, a dry Sponge and Cranial Saline; about a minute at 20 FE/t. Out come the head in a Reduced '
         'Jar and a Wet Sponge.',
         'Uma cabeça no pote, uma Esponja seca e Soro Craniano; cerca de um minuto a 20 FE/t. Saem a cabeça num Pote '
         'Reduzido e uma Esponja Molhada.'),
        ('text',
         'Your own head: as the jar, use the Tank (sneak to open its screen). Load the sponge and saline first. '
         'Please remain still: leave the vat and the run stops, and the sponge keeps what it took.$(br2)A reduced '
         'head has two module slots (the third is returned to stores), holds 600 mB of saline and has thin glass. '
         'Management is not downsized. Rehydration at a Life Support Cradle undoes it.',
         'Sua própria cabeça: sendo o pote, use o Tanque (agachado, abre a tela). Ponha antes a esponja e o soro. '
         'Favor não se mexer: saiu do tanque, parou, e a esponja fica com o que tirou.$(br2)Cabeça enxugada tem '
         'dois encaixes de módulo (o terceiro volta ao almoxarifado), 600 mB de soro e vidro fino. A gerência não '
         'é enxugada. A Reidratação no Berço de Suporte Vital desfaz.'),
    ]}
TANK_JEI = ('With a dry sponge, Cranial Saline and power, the tank shrinks a head in a Life Support Jar or Compact '
            'Jar to 60% of its original size. In your jar, use the tank to downsize yourself.',
            'Com esponja seca, Soro Craniano e energia, o tanque reduz a cabeça num Pote de Suporte Vital ou Compacto '
            'a 60% do tamanho original. No controle do pote, use o tanque para encolher a própria cabeça.')


def _merge_values(write, tag, values):
    path = os.path.join(RES, tag)
    with open(path, encoding='utf-8') as f:
        have = json.load(f)['values']
    write(tag, {'values': have + [v for v in values if v not in have]})


def _tank(EN, PT, write, shaped):
    """The Tank on the machine kit (art/machines/downsizing_tank): the split body, the lamp,
    the item, the GeckoLib bones (needle, sponge, bubbles) and their clips."""
    import gen_p18_machines as K
    import gen_p27_handbook_a as ha
    # NONE is the tank's existing top state. No new enum or world migration.
    # Baking each half in its own cell keeps smooth lighting from extrapolating
    # the dial and brass above the block. The inventory model remains whole.
    K.BLOCK[TANK] = 'none'
    model = K._load(TANK)
    whole = K.body(model, TANK)
    lower, upper = K.split(whole['elements'], TANK)
    write(f'assets/headinajar/models/block/{TANK}.json', dict(whole, elements=lower))
    write(f'assets/headinajar/models/block/{TANK}_top.json', dict(whole, elements=upper))
    K.TOP_PARTS.append(({'machine': K.BLOCK[TANK]}, f'headinajar:block/{TANK}_top'))
    lens = K._cubes(model, K._find(model, 'state_lamp'))[0]
    textures = dict(whole['textures'], lens=K.TEX + 'kit/lamp_ready')
    write(f'assets/headinajar/models/block/{TANK}_whole.json',
          dict(whole, elements=whole['elements'] + [K._element(model, lens, K._own_uv(lens, '#lens'))], textures=textures))
    parts = K.state_models(model, TANK, write)
    write("assets/headinajar/blockstates/machine_top.json", K.top_blockstate())
    write(f'assets/headinajar/blockstates/{TANK}.json', K.blockstate(TANK, parts))
    write(f'assets/headinajar/models/item/{TANK}.json', K.item_model(TANK))
    write(f'assets/headinajar/geo/block/{TANK}.geo.json', K.geo(model, TANK))
    write(f'assets/headinajar/animations/block/{TANK}.animation.json',
          K.animations(TANK, os.path.join(RES, 'assets', 'headinajar', 'geo', 'block', f'{TANK}.geo.json')))
    # the vat on a cauldron, the Saline Recycler on top, copper for the pipework
    shaped(TANK, ['GRG', 'G G', 'ICI'], dict(G='glass', R='headinajar:saline_recycler', I='copper_ingot', C='cauldron'))
    write(f'data/headinajar/loot_table/blocks/{TANK}.json', {
        'type': 'minecraft:block', 'pools': [{'rolls': 1, 'entries': [{'type': 'minecraft:item', 'name': 'headinajar:' + TANK}],
                                             'conditions': [{'condition': 'minecraft:survives_explosion'}]}]})
    _merge_values(write, 'data/minecraft/tags/block/mineable/pickaxe.json', ['headinajar:' + TANK])
    _merge_values(write, 'data/headinajar/tags/block/head_operable.json', ['headinajar:' + TANK])
    _merge_values(write, 'data/c/tags/block/relocation_not_supported.json', ['headinajar:' + TANK])
    if not any((e['cat'], e['id']) == ('life_support', TANK) for e in ha.ENTRIES):
        ha.ENTRIES.append(TANK_ENTRY)
    ha.JEI_INFO['headinajar:' + TANK] = TANK_JEI


# --- the small fittings' necks ---------------------------------------------------------------------------------------
FIT_LINES = []
FIT_ARGS = {}
# where a downsized head's jar sits on each small body (blocks over the feet, the host's frame: x right, y up,
# z forward): the rest seat of its small fitting (art/entity/host_fit/, `<species>.reduced`), as `neck` is the default
# fit's. The server seats a downsized rider here, so its eye, its hitbox and the cut's effects follow the drawing.
NECK_REDUCED = {
    # These narrower collars keep the standard seat, just like the copper golem.
    'zombie': [0, 1.5625, 0],
    'husk': [0, 1.6602, 0],
    'drowned': [0, 1.5625, 0],
    'skeleton': [0, 1.5625, 0],
    'stray': [0, 1.5625, 0],
    'piglin': [0, 1.5625, 0],
    'villager': [0, 1.4941, 0],
    'witch': [0, 1.4941, 0],
    'enderman': [0, 2.6875, 0],
    'creeper': [0, 1.1875, 0],
    'parched': [0, 1.5625, 0],
    'creaking': [-0.1875, 1.9375, -0.0312],

    'cat': [0.0, 0.65, 0.15],
    'ocelot': [0.0, 0.8125, 0.1875],
    'fox': [0.0, 0.8438, -0.0938],
    'wolf': [0.0, 1.0625, 0.1875],
    'chicken': [0.0, 0.875, 0.0312],
    'cave_spider': [0.0, 0.6562, 0.1312],
    'bat': [0.0, 0.6875, 0.375],
    'frog': [0.0, 0.375, -0.0312],
    'turtle': [0.0, 0.6875, -0.1875],
    # the supplier's (their host files load only where the creature is registered)
    'copper_golem': [0.0, 0.9375, 0.0],
    'nautilus': [0, 1.25, 0],
    'zombie_nautilus': [0, 1.25, 0],
}


def _fits(EN, PT, write, shaped):
    """Each small body's host file again, as its generator wrote it, with `neck_reduced` beside its `neck`."""
    import importlib.util
    for species, neck in NECK_REDUCED.items():
        path = f'data/headinajar/headinajar/host/{species}.json'
        with open(os.path.join(RES, path), encoding='utf-8') as f:
            have = json.load(f)
        out = {}
        for k, v in have.items():
            if k != 'neck_reduced':
                out[k] = v
            if k == 'neck':
                out['neck_reduced'] = neck
        write(path, out)
    # the fits' seats and the host files agree (fit_table.py --check says the same)
    spec = importlib.util.spec_from_file_location('host_fit_table', os.path.join(HERE, '..', 'art', 'entity', 'host_fit', 'fit_table.py'))
    table = importlib.util.module_from_spec(spec)
    spec.loader.exec_module(table)
    assert table.reduced_necks() == NECK_REDUCED, (table.reduced_necks(), NECK_REDUCED)
    bad = table.check_necks()
    assert not bad, bad


SECTIONS = [
    (CORE_LINES, CORE_ARGS, _core),
    (TANK_LINES, TANK_ARGS, _tank),
    (FIT_LINES, FIT_ARGS, _fits),
]


def run(EN, PT, write, shaped):
    from gen_p43_moments import OURS
    lines = [line for section, _args, _fn in SECTIONS for line in section]
    keys = [k for k, _e, _p in lines]
    assert len(keys) == len(set(keys)), sorted(k for k in keys if keys.count(k) > 1)
    taken = [key for key in keys if key in EN]
    assert not taken, f'already in the language files: {taken}'
    for key, en, pt in lines:
        EN[key], PT[key] = en, pt
    OURS.update(keys)
    for _section, _args, fn in SECTIONS:
        fn(EN, PT, write, shaped)
    import gen_p39_dna as D
    saved = D.ACTION_BAR_ARGS
    args = {}
    for _section, a, _fn in SECTIONS:
        args.update(a)
    D.ACTION_BAR_ARGS = args
    try:
        D._check_action_bar(EN, PT, keys)
    finally:
        D.ACTION_BAR_ARGS = saved
