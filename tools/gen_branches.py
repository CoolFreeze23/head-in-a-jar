"""Abandoned branches. Generate the NBT pieces separately with gen_branch_structures.py."""
from gen_branch_structures import ROOMS, office_name
NS = 'headinajar:'
BASE = 'data/headinajar/'
SITES = ('field_office', 'returns_kiosk')
BIOMES = ('plains', 'sunflower_plains', 'savanna', 'forest', 'birch_forest', 'flower_forest',
          'old_growth_birch_forest', 'taiga', 'snowy_plains', 'snowy_taiga', 'meadow')


def world(write):
    # One grid for the two sites so they don't cluster together. Stay clear of village starts.
    write(BASE + 'tags/worldgen/biome/has_structure/branches.json',
          {'replace': False, 'values': ['minecraft:' + b for b in BIOMES]})
    write(BASE + 'tags/worldgen/structure/branches.json',
          {'replace': False, 'values': [NS + site for site in SITES]})
    write(BASE + 'worldgen/structure_set/branches.json', {
        'structures': [{'structure': NS + site, 'weight': weight} for site, weight in zip(SITES, (3, 2))],
        'placement': {'type': 'minecraft:random_spread', 'salt': 47511903, 'spacing': 24, 'separation': 10,
                      'exclusion_zone': {'other_set': 'minecraft:villages', 'chunk_count': 6}}})
    write(BASE + 'worldgen/processor_list/branch_foundation.json',
          {'processors': [{'processor_type': NS + 'branch_foundation'}]})
    for site in SITES:
        pool = NS + 'branches/' + site
        # No connectors. One start piece, no paths. GroundLevelDelta=1 puts local Y=0 in the turf.
        variants = [office_name(room) for room in ROOMS] if site == 'field_office' else [site]
        write(BASE + 'worldgen/template_pool/branches/' + site + '.json', {
            'name': pool, 'fallback': 'minecraft:empty', 'elements': [{'weight': 1, 'element': {
                'element_type': 'minecraft:single_pool_element', 'location': NS + variant,
                'processors': NS + 'branch_foundation', 'projection': 'rigid'}} for variant in variants]})
        write(BASE + 'worldgen/structure/' + site + '.json', {
            'type': 'minecraft:jigsaw', 'biomes': '#headinajar:has_structure/branches',
            'step': 'surface_structures', 'terrain_adaptation': 'beard_thin', 'spawn_overrides': {},
            'start_pool': pool, 'start_height': {'absolute': 0}, 'project_start_to_heightmap': 'WORLD_SURFACE_WG',
            'size': 1, 'max_distance_from_center': 24, 'use_expansion_hack': False})


def item(name, *functions):
    return {'type': 'minecraft:item', 'name': name if ':' in name else 'minecraft:' + name,
            **({'functions': list(functions)} if functions else {})}


def pool(*items, rolls=1):
    return {'rolls': rolls, 'entries': list(items)}


def labelled(name, key, *functions, prompt=None):
    def line(suffix):
        return {'translate': 'branch.headinajar.' + key + suffix, 'italic': False}
    lore = [dict(line('.1'), color='gray'), dict(line('.2'), color='aqua')]
    if prompt:
        lore.append({'translate': 'branch.headinajar.call.' + prompt, 'italic': False, 'color': 'gold'})
    return item(name, {'function': 'minecraft:set_name', 'target': 'item_name', 'name': line('')},
                {'function': 'minecraft:set_lore', 'mode': 'append', 'lore': lore}, *functions)


def bundle(name, low, high):
    return item(name, {'function': 'minecraft:set_count', 'count': {'type': 'minecraft:uniform', 'min': low, 'max': high}})


def salvage(write):
    for site in SITES:
        # Separate rolls guarantee a few different materials without handing out finished equipment.
        office = site == 'field_office'
        supplies = [pool(labelled('paper', site, prompt='office' if office else 'kiosk')),
                    pool(item('brush', {'function': 'minecraft:set_damage', 'damage': 0.2})),
                    pool(item(NS + 'surgical_steel_blend')),
                    pool(bundle('raw_iron', 1, 2), bundle('bone_meal', 2, 4), bundle('coal', 2, 4)),
                    pool(bundle('copper_ingot', 1, 3), bundle('redstone', 2, 4))]
        if office:
            # A broken window, medical supplies and somebody's last attempt to charge the Pile.
            supplies += [pool(bundle('glass', 2, 3), bundle('glass_bottle', 1, 2), bundle('leather', 1, 2)),
                         pool(bundle('rotten_flesh', 2, 3)), pool(item('charcoal'))]
        else:
            # Packing offcuts and saline ingredients from the returns desk.
            supplies += [pool(bundle('string', 1, 2), bundle('white_wool', 1, 2), bundle('leather', 1, 2)),
                         pool(bundle('kelp', 1, 2), bundle('sugar', 1, 2))]
        # The office repaired lenses. The kiosk took jars back and stripped out their seals.
        supplies.append(pool(item('amethyst_shard' if office else 'slime_ball',
                                  {'function': 'minecraft:set_count', 'count': 4 if office else 2})))
        write(BASE + 'loot_table/chests/' + site + '.json', {'type': 'minecraft:chest', 'pools': supplies})
    # The old standard remains the sole archaeological drop here. Calls file records without creating tradable pages.
    badge = [('stripe_center', 'light_blue'), ('circle', 'yellow'), ('stripe_bottom', 'black'),
             ('stripe_top', 'orange'), ('border', 'cyan')]
    banner = labelled('cyan_banner', 'standard', {
        'function': 'minecraft:set_banner_pattern', 'append': False,
        'patterns': [{'pattern': 'minecraft:' + shape, 'color': color} for shape, color in badge]})
    write(BASE + 'loot_table/archaeology/branch_records.json',
          {'type': 'minecraft:archaeology', 'pools': [pool(banner)]})


TEXT = {
    'branch.headinajar.field_office': ('Noggin & Sons · Missed call #62', 'Noggin & Sons · Ligação perdida nº 62'),
    'branch.headinajar.field_office.1': ('Store spares in the barrel. The third shelf is taken.', 'Guarde peças no barril. A terceira prateleira está ocupada.'),
    'branch.headinajar.field_office.2': ('Fuel the stove with charcoal. Brush the gravel by the counter.', 'Use carvão vegetal no forno. Pincele o cascalho junto ao balcão.'),
    'branch.headinajar.returns_kiosk': ('Noggin & Sons · Return receipt #62', 'Noggin & Sons · Devolução nº 62'),
    'branch.headinajar.returns_kiosk.1': ('One head returned. Owner still outstanding.', 'Uma cabeça devolvida. Titular ainda em falta.'),
    'branch.headinajar.returns_kiosk.2': ('Brush the suspicious gravel in the kiosk.', 'Pincele o cascalho suspeito no quiosque.'),
    'branch.headinajar.standard': ('Old Branch Standard', 'Estandarte da antiga filial'),
    'branch.headinajar.standard.1': ('DORIS moved the files to the trail ruins.', 'DORIS levou os arquivos para as ruínas da trilha.'),
    'branch.headinajar.standard.2': ('Brush suspicious gravel there for Personnel Records.', 'Pincele o cascalho suspeito de lá para achar Fichas Funcionais.'),
    'branch.headinajar.filed': ('[Recorded by DORIS] Office closed. Try the trail ruins. Your odds of finding Personnel Records there have doubled.',
                                '[Gravação da DORIS] Filial fechada. Procure nas ruínas da trilha. Sua chance de achar Fichas Funcionais lá dobrou.'),
    'advancements.headinajar.branch.title': ('Closed for Business', 'Encerramos as atividades'),
    'advancements.headinajar.branch.description': ('Look for a jar sign in open country or woodland. Open the barrel or press the front button at either branch.',
                                                   'Procure a placa em forma de pote em campos ou florestas. Abra o barril ou aperte o botão da frente em qualquer filial.'),
    'advancements.headinajar.forwarding_address.title': ('Change of Address', 'Mudança de endereço'),
    'advancements.headinajar.forwarding_address.description': ('Brush the suspicious gravel at either branch to double your chances of finding Personnel Records in trail ruins.',
                                                               'Pincele o cascalho suspeito de uma das filiais para dobrar a chance de achar Fichas Funcionais nas ruínas da trilha.'),
}


def ladder(write):
    def award(name, parent, icon, criteria):
        key = 'advancements.headinajar.' + name
        write(BASE + 'advancement/' + name + '.json', {
            'parent': NS + parent, 'criteria': criteria, 'requirements': [list(criteria)],
            'display': {'icon': {'id': 'minecraft:' + icon}, 'frame': 'task', 'show_toast': True,
                        'hidden': False, 'announce_to_chat': False,
                        'title': {'translate': key + '.title'}, 'description': {'translate': key + '.description'}}})
    # The gravel can be found first and a barrel can be empty when another player arrives.
    excavated = {'trigger': NS + 'event', 'conditions': {'event': 'branch_brushed'}}
    opens = {site: {'trigger': 'minecraft:player_generates_container_loot',
                    'conditions': {'loot_table': NS + 'chests/' + site}} for site in SITES}
    call = {'trigger': NS + 'event', 'conditions': {'event': 'branch_call'}}
    award('branch', 'root', 'barrel', {**opens, 'gravel': excavated, 'call': call})
    award('forwarding_address', 'branch', 'brush', {'gravel': excavated})


def run(en, pt, write):
    world(write)
    salvage(write)
    ladder(write)
    for key, (a, b) in TEXT.items():
        en[key], pt[key] = a, b
