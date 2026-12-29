"""Generate the Ponder schematics, chapter map and localized text. Called by gen_data.py."""
import gzip
import json
from pathlib import Path

from gen_branch_structures import VERSION, nbt

HERE = Path(__file__).resolve().parent
TALL = set("""galvanic_pile saline_mixer centrifuge life_support_cradle body_printer gene_splicer
cerebral_array dna_sequencer injection_rig tesla_node charging_dock relay_mast relay_mast_mk2
turret_pedestal body_locker leyden_jar leech_jar downsizing_tank""".split())
CUES = set('show use sneak feed take equip move warn power success'.split())
# Each department gets a distinct inlay and index entry. Keep each tray small enough to browse.
TRAYS = {
    'workshop': ('surgical_steel_ingot', 'The first workstation', 'A primeira bancada',
                 'From steel and glass to a powered chair.', 'Do aço e do vidro à cadeira com energia.', 'waxed_cut_copper'),
    'clinic': ('life_support_jar', 'Life support', 'Suporte vital',
               'Move a head, keep it alive and get it home.', 'Transporte uma cabeça, mantenha-a viva e volte para casa.', 'prismarine_bricks'),
    'network': ('relay_goggles', 'Relay and vision', 'Sinal e visão',
                'Fit the camera and keep the link.', 'Ajuste a câmera e mantenha a conexão.', 'polished_diorite'),
    'staff': ('staff_lanyard', 'Personnel', 'Recursos humanos',
              'Hire staff, assign work and pay on time.', 'Contrate, distribua tarefas e pague em dia.', 'stripped_oak_wood'),
    'lab': ('centrifuge', 'Genetics', 'Genética',
            'Follow a sample from donor to serum.', 'Siga uma amostra do doador ao soro.', 'purpur_block'),
    'jars': ('wheels', 'Jar fittings', 'Módulos de pote',
             'Give a jar movement, tools and protection.', 'Equipe um pote para andar, trabalhar e se proteger.', 'waxed_weathered_cut_copper'),
    'garage': ('assembly_gantry', 'Gantry and frames', 'Pórtico e estruturas',
               'Choose a frame and bring it to life.', 'Escolha uma estrutura e dê vida a ela.', 'polished_blackstone_bricks'),
    'drive': ('mecha_hydraulic_legs', 'Motion and power', 'Movimento e energia',
              'Fit legs, a back module and a core.', 'Instale pernas, um módulo dorsal e um núcleo.', 'waxed_exposed_cut_copper'),
    'equipment': ('mecha_drill', 'Mecha equipment', 'Equipamentos de mecha',
                  'Fit the torso, arms and sensors.', 'Equipe o torso, os braços e os sensores.', 'deepslate_tiles'),
}


def floor(x, z, trim):
    if x in (0, 6) and z in (0, 6):
        return 'waxed_oxidized_cut_copper'
    if x in (0, 6) or z in (0, 6):
        return 'waxed_exposed_cut_copper' if x == 3 or z == 3 else 'polished_deepslate'
    if trim and x in (1, 5) and z in (1, 5):
        return trim
    return 'polished_andesite' if x in (1, 5) or z in (1, 5) else 'smooth_stone'


def schematic(blocks, trim=None):
    cells = {}

    def place(x, y, z, name, properties):
        assert 0 <= x < 7 and 0 <= y < 5 and 0 <= z < 7 and (x, y, z) not in cells, (x, y, z, name)
        state = {'Name': name if ':' in name else 'headinajar:' + name}
        if properties:
            state['Properties'] = properties
        cells[x, y, z] = state

    for z in range(7):
        for x in range(7):
            place(x, 0, z, 'minecraft:' + floor(x, z, trim), {})
    for x, y, z, name, props in blocks:
        if name == 'safety_placard':
            place(x, y, z + 1, 'minecraft:polished_andesite', {})
        place(x, y, z, name, props)
        if name in TALL:
            kind = 'none' if name == 'downsizing_tank' else name
            place(x, y + 1, z, 'machine_top', {'machine': kind, 'facing': props.get('facing', 'north')})
        if name == 'treadmill':
            place(x, y, z - 1, name, {'part': 'head', 'facing': 'north'})
    place(6, 4, 6, 'minecraft:air', {})
    palette, entries = [], []
    for pos, state in cells.items():
        if state not in palette:
            palette.append(state)
        entries.append({'pos': list(pos), 'state': palette.index(state)})
    _, payload = nbt({'DataVersion': VERSION, 'size': [7, 5, 7], 'entities': [], 'palette': palette, 'blocks': entries})
    encoded = bytearray(gzip.compress(b'\x0a\0\0' + payload, mtime=0, compresslevel=9))
    encoded[9] = 255
    return bytes(encoded)


def layout(item, focuses):
    # A foreground demonstration, with supporting stations off either shoulder.
    wide = '@mech' in focuses or 'cerebral_array' in focuses
    slots = {1: [(3, 3)], 2: [(1, 3), (5, 3)] if wide else [(2, 3), (4, 3)],
             3: [(1, 4), (3, 2), (5, 4)]}[len(focuses)]
    plan = dict(zip(focuses, slots))
    contacts = {
        'charging_dock': [(3, 4), (3, 3), (2, 3)],
        'leyden_jar': [(3, 4), (3, 3), (4, 3)],
        'tesla_node': [(1, 3), (4, 3), (5, 3)],
        'life_support_cradle': [(3, 3), (3, 4)],
        'turret_pedestal': [(3, 3), (3, 4)],
        'assembly_gantry': [(2, 3), (2, 4), (5, 3)],
    }
    if item in contacts:
        plan = dict(zip(focuses, contacts[item], strict=True))
    # Give moving actors a clear approach lane and enough space to stop before the target.
    lanes = {
        'surgical_wrench': {'tesla_node#2': (5, 2)},
        'collar_antenna_whip': {'@jar': (5, 1)},
        'relay_goggles': {'@jar': (5, 1)},
        'collar_thermal_overlay': {'@sheep': (5, 1)},
        'collar_wide_lens': {'@cow': (5, 1)},
        'mecha_thermal_imaging': {'@sheep': (5, 1)},
        'relay_mast': {'@player': (5, 1)},
        'time_clock': {'time_clock': (2, 4), '@worker': (2, 1)},
        'separation_notice': {'@worker': (4, 3), '@player': (5, 4)},
        'performance_review': {'@worker': (5, 2), 'time_clock': (1, 2), '@player': (3, 4)},
        'job_card': {'time_clock': (1, 4), '@worker': (5, 4), '@player': (4, 5)},
        'supervisors_whistle': {'@worker': (2, 2), '@jar': (5, 4)},
        'body_locker': {'body_locker': (2, 4), '@host': (2, 1)},
        'neural_lace': {'@host': (5, 3), 'minecraft:crafting_table': (1, 4)},
        'body_recall_beacon': {'@body': (5, 2), '@jar': (1, 2)},
        'hub_antenna': {'@jar': (1, 3), '@body': (3, 3)},
        'rover_chassis': {'@shell': (4, 3), 'charging_dock': (5, 5)},
        'spider_walker_chassis': {'@shell': (4, 3), 'minecraft:stone_bricks': (2, 3)},
        'shock_lid': {'@zombie': (4, 2), '@jar': (3, 2)},
        'mecha_stealth_field': {'@mech': (2, 2), '@zombie': (4, 3)},
        'treadmill': {'@host': (3, 5)},
        'propeller': {'@jar': (4, 2)},
        'hop_springs': {'@jar': (5, 3), 'minecraft:crafting_table': (1, 4)},
        'colossus_frame': {'@mech': (3, 3)},
        'executive_frame': {'@mech': (3, 3)},
    }
    plan.update({k: v for k, v in lanes.get(item, {}).items() if k in plan})
    if item == 'wheels':
        plan.update({'minecraft:crafting_table': (1, 4), '@jar': (5, 3)})
    if item == 'suction_cups':
        plan.update({'minecraft:stone_bricks': (3, 3)})
    if item == 'spider_legs':
        plan.update({'minecraft:stone': (2, 2)})
    if item == 'water_jet':
        plan.update({'minecraft:crafting_table': (1, 5), '@jar': (3, 3)})
    if 'leech_jar' in plan and '@cow' in plan:
        plan.update({'leech_jar': (4, 3), '@cow': (1, 3)})
    if 'employee_mount' in plan and 'saline_mixer' in plan:
        plan = {k: {'employee_mount': (3, 3), 'saline_mixer': (3, 4)}.get(k, (2, 3)) for k in plan}
    if 'treadmill' in plan:
        plan.update({'treadmill': (3, 4)})
    if 'galvanic_pile' in plan and 'separation_chair' in plan:
        plan = {k: {'galvanic_pile': (3, 4), 'separation_chair': (3, 3)}.get(k, (5, 3)) for k in plan}
    return plan


def itinerary(dept, item, links):
    # Arrows follow a task. Related items branch into other tasks. In particular, don't
    # send every specialist to the very same beginner demonstration on the second page.
    first_shift = {
        'surgical_steel_blend': ['surgical_steel_ingot', 'separation_chair', 'site', 'separation', 'recovery'],
        'surgical_steel_ingot': ['separation_chair', 'site', 'separation', 'recovery'],
        'surgical_steel_block': ['excision_head', 'separation_chair', 'site'],
        'separation_chair': ['site', 'separation', 'recovery', 'modules', 'suture_kit'],
        'head_satchel': ['recovery', 'suture_kit'],
        'life_support_cradle': ['recovery', 'modules', 'suture_kit'],
        'charging_dock': ['galvanic_pile', 'modules', 'recovery'],
        'saline_mixer': ['saline_bottle', 'separation', 'recovery'],
        'safety_placard': ['surgical_steel_blend', 'separation_chair', 'site'],
        'personnel_record': links,
        'neural_socket': ['jarred_head', 'surgical_saw', 'nutrient_broth_bucket'],
        'surgical_saw': ['embalming_fluid', 'body_locker', 'neural_lace'],
        'body_printer': ['head_satchel', 'suture_kit', 'recovery'],
        'entangled_pair': ['entangled_shard', 'separation', 'recovery'],
        'entangled_shard': ['collar_cam', 'relay_goggles', 'separation'],
        'quantum_knot': ['entangled_pair', 'entangled_shard', 'separation'],
        'staff_lanyard': ['time_clock', 'clipboard', 'job_card', 'dispatch', 'assignments'],
        'time_clock': ['dispatch', 'clipboard', 'job_card', 'assignments', 'performance_review'],
        'clipboard': ['job_card', 'dispatch', 'assignments', 'performance_review'],
        'job_card': ['dispatch', 'assignments', 'performance_review', 'separation_notice'],
        'syringe': ['research', 'centrifuge', 'dna_sequencer', 'gene_splicer', 'injection_rig'],
        'centrifuge': ['dna_sequencer', 'gene_splicer', 'injection_rig', 'research'],
        'dna_sequencer': ['gene_splicer', 'injection_rig', 'research'],
        'gene_splicer': ['serum_cassette', 'injection_rig', 'research'],
        'serum_cassette': ['injection_rig', 'gene_wash', 'research'],
        'injection_rig': ['gene_wash', 'research'],
        'assembly_gantry': ['garage', 'hopper_frame', 'mecha_plating'],
        'hopper_frame': ['garage', 'mecha_hydraulic_legs', 'mecha_galvanic_stack'],
        'mecha_hydraulic_legs': ['garage', 'hopper_frame'],
        'wheels': ['modules', 'charging_dock'],
        'manipulator_arm': ['modules', 'wheels'],
    }
    if item in first_shift:
        return first_shift[item]
    if dept in ('drive', 'equipment', 'garage'):
        return [links[0], 'garage']
    if dept == 'lab' or item == 'oil_tap':
        return [links[0], 'research']
    if dept == 'jars':
        return [links[0], 'modules']
    if dept == 'staff':
        if item in {'cerebral_array', 'board_room_core', 'turret_pedestal', 'employee_mount', 'secondment_collar'}:
            return links
        return [links[0], 'dispatch']
    if item in {'galvanic_pile', 'booth_console', 'excision_head', 'servo',
                'replacement_blade', 'relay_goggles', 'collar_cam', 'saline_bottle'}:
        return ['site', 'separation', 'recovery']
    if item in {'life_support_jar', 'compact_life_support_jar', 'reinforced_life_support_jar',
                'executive_life_support_jar'}:
        return ['separation', 'recovery', 'modules']
    if item in {'suture_kit', 'cranial_saline_bucket', 'glass_patch'}:
        return ['recovery', *links[:1]]
    if item in {'neuro_copper_wire', 'lens'}:
        return [*links[:1], 'site', 'separation']
    return links


def unique(entries):
    data = dict(entries)
    assert len(entries) == len(data), 'Duplicate Ponder key'
    return data


def run(en, pt, res):
    target = Path(res) / 'assets/headinajar/ponder'
    target.mkdir(exist_ok=True, parents=True)
    tours = json.loads((HERE / 'ponder.json').read_text(encoding='utf-8'), object_pairs_hook=unique)
    chapters, groups = {}, {}
    prefix = 'headinajar.ponder.'

    def translate(key, english, portuguese):
        assert english.strip() and portuguese.strip(), key
        en[prefix + key] = english.replace('%', '%%')
        pt[prefix + key] = portuguese.replace('%', '%%')

    def write(name, blocks, text, trim=None):
        assert name not in chapters
        (target / (name + '.nbt')).write_bytes(schematic(blocks, trim))
        for i, pair in enumerate(text):
            translate(name + '.' + ('header' if i == 0 else f'text_{i}'), *pair)

    translate('related', 'Related', 'Ver também')
    translate('recipe', 'Recipe', 'Receita')
    en[prefix + 'recipe_for'] = 'Recipe for %s'
    pt[prefix + 'recipe_for'] = 'Receita de %s'
    translate('parts', 'Click a highlighted part to see its lesson.', 'Clique numa peça destacada para ver a lição.')
    translate('ingredients', 'Point at an ingredient to see its name.', 'Passe o cursor sobre um ingrediente para ver o nome.')
    # Unlike scene text these two labels take real Component arguments.
    en[prefix + 'chapter'] = 'Chapter %s of %s'
    pt[prefix + 'chapter'] = 'Capítulo %s de %s'
    en[prefix + 'browse'] = '%s / %s to change chapters'
    pt[prefix + 'browse'] = '%s / %s para mudar de capítulo'
    for name, lesson in tours.items():
        write(name, lesson['blocks'], lesson['text'])

    for dept, (icon, title, titulo, detail, desc, trim) in TRAYS.items():
        data = json.loads((HERE / 'ponder_items' / (dept + '.json')).read_text(encoding='utf-8'),
                          object_pairs_hook=unique)
        assert icon in data, dept
        groups[dept] = dict(icon=icon, title=title, description=detail)
        translate('tag.' + dept, title, titulo)
        translate('tag.' + dept + '.description', detail, desc)
        for item, entry in data.items():
            assert item not in chapters and item not in tours, item
            steps, links = entry['steps'], entry['links']
            assert 3 <= len(steps) <= 5 and item in {row[1] for row in steps}, item
            assert 2 <= len(links) <= 4 and len(set(links)) == len(links) and item not in links, item
            focuses = list(dict.fromkeys(row[0] for row in steps))
            assert len(focuses) <= 3, item
            positions = layout(item, focuses)
            blocks, actions = [], []
            for focus, (x, z) in positions.items():
                if not focus.startswith('@'):
                    name = focus.partition('#')[0]
                    props = {'facing': 'north'} if name in ('treadmill', 'safety_placard') else {}
                    if name == 'minecraft:water_cauldron':
                        props['level'] = '3'
                    blocks.append([x, 1, z, name, props])
            supply = {'tesla_node': 'tesla_node', 'surgical_wrench': 'tesla_node',
                      'saline_mixer': 'saline_mixer', 'relay_mast': 'relay_mast',
                      'downsizing_tank': 'downsizing_tank', 'centrifuge': 'centrifuge'}
            if item in supply:
                x, z = positions[supply[item]]
                blocks.append([x, 1, z + 1, 'galvanic_pile', {'facing': 'north', 'lamp': 'work'}])
            if item == 'spider_walker_chassis':
                blocks.extend([[2, y, z, 'minecraft:stone_bricks', {}] for y in (1, 2)
                               for z in (2, 3, 4) if (y, z) != (1, 3)])
            if item == 'suction_cups':
                blocks.extend([[3, y, 3, 'minecraft:stone_bricks', {}] for y in (2, 3)])
            if item == 'water_jet':
                for x in range(1, 6):
                    for z in range(2, 5):
                        rim = x in (1, 5) or z in (2, 4)
                        blocks.append([x, 1, z, 'minecraft:prismarine_bricks' if rim else 'minecraft:water', {}])
            for focus, stack, cue, english, portuguese in steps:
                assert cue in CUES and stack and english and portuguese, (item, cue)
                x, z = positions[focus]
                actions.append(dict(focus=focus, x=x, z=z, icon=stack, cue=cue, text=english,
                                    readingLength=max(len(english), len(portuguese))))
            write('item_' + item, blocks, [entry['title']] + [s[3:] for s in steps], trim)
            pages = itinerary(dept, item, links)
            assert len(set([item, *pages])) == len(pages) + 1, item
            chapters[item] = dict(group=dept, title=entry['title'][0], links=links, pages=pages, steps=actions)

    for item, chapter in chapters.items():
        assert set(chapter['links']) <= chapters.keys(), (item, set(chapter['links']) - chapters.keys())
        assert set(chapter['pages']) <= chapters.keys() | tours.keys(), item
        for step in chapter['steps']:
            assert step['icon'] in chapters or step['icon'].startswith('minecraft:'), (item, step['icon'])
    # Check the shortcuts in both directions from the first recipe. A lesson with no incoming
    # shortcut or a disconnected cycle is easy to miss even when every link target exists.
    for reverse in (False, True):
        edges = {k: [] for k in chapters}
        for item, chapter in chapters.items():
            for dest in chapter['links']:
                src, dst = (dest, item) if reverse else (item, dest)
                edges[src].append(dst)
        pending, visited = ['surgical_steel_blend'], set()
        while pending:
            item = pending.pop()
            if item not in visited:
                visited.add(item)
                pending.extend(edges[item])
        assert visited == chapters.keys(), ('Ponder item disconnected', reverse, sorted(chapters.keys() - visited))
    tour_links = {
        'site': ['galvanic_pile', 'separation_chair', 'replacement_blade'],
        'separation': ['life_support_jar', 'relay_goggles', 'collar_cam', 'saline_bottle'],
        'recovery': ['head_satchel', 'life_support_cradle', 'suture_kit'],
        'modules': ['manipulator_arm', 'wheels', 'charging_dock', 'suture_kit'],
        'dispatch': ['staff_lanyard', 'time_clock', 'clipboard', 'job_card'],
        'assignments': ['clipboard', 'job_card', 'time_clock', 'scrip'],
        'research': ['syringe', 'centrifuge', 'gene_splicer', 'injection_rig'],
        'garage': ['assembly_gantry', 'hopper_frame', 'mecha_hydraulic_legs', 'mecha_galvanic_stack'],
    }
    assert set(tour_links) == set(tours) and all(set(ids) <= chapters.keys() for ids in tour_links.values())
    manifest = dict(groups=groups, tourLinks=tour_links, tours={k: len(v['text']) - 1 for k, v in tours.items()}, items=chapters)
    (target / 'guide.json').write_text(json.dumps(manifest, ensure_ascii=False, indent=2) + '\n', encoding='utf-8')
