"""Use the machines' own cubes and UVs for five salvageable tabletop demonstrations."""
import json
from pathlib import Path
from gen_branch_structures import ROOMS

ART = 'assets/headinajar/'
# Back to front along local Z. Leave a small clearance between the Pile and the chair.
MODELS = {
    'clinic': [('galvanic_pile_whole', .40, 11.75), ('separation_chair', .385, 4.8)],
    'canteen': [('time_clock', .70, 8)],
    'research': [('centrifuge_whole', .40, 8)],
    'garage': [('gantry_whole', .68, 7)],
    'containment': [('cradle_whole', .40, 8)],
}
# Short sign lines stay within vanilla's 90 pixel limit. The model answers on Use.
LESSONS = {
    'clinic': (
        ('CLINIC 27-B', 'Patient gone.', 'Seat vacant.', 'Try the model.'),
        ('CLÍNICA 27-B', 'Sem paciente.', 'Vaga aberta.', 'Use a maquete.'),
        ('A Pile behind the chair. What kind of fuel used to walk?', 'Pilha atrás da cadeira. Que combustível já andou?'),
        ('Show this to a real Pile. Charge the chair before sitting.', 'Alimente a Pilha de verdade. Carregue a cadeira antes de sentar.')),
    'canteen': (
        ('BREAK ROOM', 'Staff only.', 'Pigs welcome.', 'Try the model.'),
        ('REFEITÓRIO', 'Só funcionários.', 'Porcos também.', 'Use a maquete.'),
        ('The Time Clock needs staff. Show your Staff Lanyard.', 'O Relógio de Ponto pede pessoal. Mostre o Crachá.'),
        ('Use it on an adult pig. Put one carrot per dawn in the Pay Drawer.', 'Use o crachá num porco adulto. Deixe uma cenoura por amanhecer na Gaveta de Pagamento.')),
    'research': (
        ('RESEARCH', 'One cow.', 'Zero milk.', 'Try the model.'),
        ('PESQUISA', 'Uma vaca.', 'Zero leite.', 'Use a maquete.'),
        ('A Centrifuge. Which tool takes a sample from a cow?', 'Uma Centrífuga. Que ferramenta coleta sangue da vaca?'),
        ('Take a sample from a cow. Spin it in a powered Centrifuge.', 'Colha sangue de uma vaca. Use a Centrífuga com energia.')),
    'garage': (
        ('GARAGE', 'Legs sold', 'separately.', 'Try the model.'),
        ('GARAGEM', 'Pernas à', 'parte.', 'Use a maquete.'),
        ('An Assembly Gantry. Try a frame or a Servo.', 'Pórtico de Montagem. Tente uma estrutura ou Servo.'),
        ('Fit a frame and legs. Keep the assembly pad clear.', 'Instale estrutura e pernas. Deixe a plataforma livre.')),
    'containment': (
        ('CONTAINMENT', 'Body missing.', 'Case closed.', 'Try the model.'),
        ('CONTENÇÃO', 'Falta o corpo.', 'Caso fechado.', 'Use a maquete.'),
        ('The Cradle is empty. Show a Life Support Jar.', 'O Berço está vazio. Mostre um Pote de Suporte Vital.'),
        ('Leave the Cradle as a jar. Use a headless mob to take control.', 'Saia do Berço no pote. Use uma criatura sem cabeça para assumir o controle.')),
}


def cutaway(root, room):
    textures = {'particle': 'minecraft:block/stripped_spruce_log', 'base': 'minecraft:block/stripped_spruce_log'}
    elements = [{'from': [1, 0, 0], 'to': [15, 1, 16],
                 'faces': {f: {'texture': '#base'} for f in ('up', 'down', 'north', 'south', 'east', 'west')}}]
    for i, (machine, scale, centre) in enumerate(MODELS[room]):
        source = Path(root) / ART / 'models/block' / (machine + '.json')
        model = json.loads(source.read_text(encoding='utf8'))
        for cube in model['elements']:
            assert 'rotation' not in cube
            for side in ('from', 'to'):
                x, y, z = cube[side]
                cube[side] = [round(8 + scale * (x-8), 4), round(1 + scale*y, 4), round(centre + scale*(z-8), 4)]
                assert all(0 <= value <= 16 for value in cube[side]), (machine, cube)
            # The underside is inside the plinth. Keep the original texture rectangles on every other face.
            if cube['from'][1] == 1:
                cube['faces'].pop('down', None)
            for face in cube['faces'].values():
                key = face['texture'][1:]
                name = f'm{i}_{key}'
                textures[name] = model['textures'][key]
                face['texture'] = '#' + name
                face.pop('cullface', None)
            elements.append(cube)
    return {'parent': 'minecraft:block/block', 'render_type': 'minecraft:cutout',
            'textures': textures, 'elements': elements}


def run(en, pt, write, root):
    en['block.headinajar.training_model'] = 'Training Model'
    pt['block.headinajar.training_model'] = 'Maquete de Treinamento'
    variants = {}
    for room in ROOMS:
        name = 'training_' + room
        write(ART + 'models/block/' + name + '.json', cutaway(root, room))
        for rotation, direction in enumerate(('north', 'east', 'south', 'west')):
            variants[f'facing={direction},room={room}'] = {'model': 'headinajar:block/' + name, 'y': rotation * 90}
        sign_en, sign_pt, hint, result = LESSONS[room]
        for i, (a, b) in enumerate(zip(sign_en, sign_pt, strict=True)):
            key = f'branch.headinajar.sign.{room}.{i}'
            en[key], pt[key] = a, b
        for suffix, lines in (('', hint), ('.match', result)):
            key = f'branch.headinajar.model.{room}{suffix}'
            en[key], pt[key] = lines
    write(ART + 'blockstates/training_model.json', {'variants': variants})
    write('data/headinajar/loot_table/blocks/training_model.json', {
        'type': 'minecraft:block', 'pools': [{'rolls': 1, 'conditions': [{'condition': 'minecraft:survives_explosion'}],
            'entries': [{'type': 'minecraft:item', 'name': 'headinajar:neuro_copper_wire'}]}]})
