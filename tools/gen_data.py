"""Writes recipes, loot tables, tags and the en_us / pt_br language files. Run: python tools/gen_data.py"""
import json
import os
import sys

RES = os.path.join(os.path.dirname(__file__), '..', 'src', 'main', 'resources')
MC = 'minecraft:'


def write(path, data):
    # Some early generators still describe their original handbooks. The bilingual
    # Patchouli assets are now source files, also used by print_handbook.py.
    if path.startswith('assets/headinajar/patchouli_books/handbook/'):
        return
    # Keep both jar conversions with the standard recipe in the vanilla book.
    if path in ("data/headinajar/recipe/life_support_jar.json",
                "data/headinajar/recipe/life_support_jar_from_compact.json",
                "data/headinajar/recipe/life_support_jar_from_reduced.json"):
        data["group"] = "headinajar:life_support_jar"
    p = os.path.join(RES, path)
    os.makedirs(os.path.dirname(p), exist_ok=True)
    with open(p, 'w', encoding='utf-8') as f:
        json.dump(data, f, indent=2, ensure_ascii=False)
        f.write('\n')


def shaped(name, pattern, key, count=1):
    write(f'data/headinajar/recipe/{name}.json', {
        'type': 'minecraft:crafting_shaped', 'category': 'equipment', 'pattern': pattern,
        'key': {k: v if isinstance(v, dict) else {'item': v if ':' in v else MC + v} for k, v in key.items()},
        'result': {'id': 'headinajar:' + name, 'count': count}})


shaped('reinforced_life_support_jar', [' N ', 'TJT', ' O '], dict(N='netherite_scrap', T='tinted_glass', J='headinajar:life_support_jar', O='obsidian'))
shaped('hop_springs', [' P ', 'ICI', ' S '], dict(P='piston', I='iron_ingot', C='copper_ingot', S='slime_ball'))
shaped('propeller', ['FIF', 'ICI', 'FRF'], dict(F='feather', I='iron_ingot', C='copper_ingot', R='redstone'))
shaped('manipulator_arm', [' II', 'RC ', ' I '], dict(I='iron_ingot', R='redstone', C='copper_ingot'))
shaped('telekinesis', ['AEA', 'ECE', 'ARA'], dict(A='amethyst_shard', E='ender_pearl', C='copper_ingot', R='redstone'))
shaped('drill_bit', [' D ', ' G ', 'ICI'], dict(D='diamond', G='gold_ingot', I='iron_ingot', C='copper_ingot'))
shaped('armor_plating', ['III', 'ICI', 'III'], dict(I='iron_ingot', C='copper_ingot'))
shaped('heat_shield', ['BMB', 'MCM', 'BMB'], dict(B='blaze_powder', M='magma_cream', C='copper_ingot'))
shaped('night_lens', [' Q ', 'GCG', ' K '], dict(Q='glass', G='gold_nugget', C='copper_ingot', K='golden_carrot'))
shaped('magnet', ['R L', 'ICI', ' I '], dict(R='redstone', L='lapis_lazuli', I='iron_ingot', C='copper_ingot'))
shaped('water_jet', [' K ', 'PCP', 'IRI'], dict(K='kelp', P='prismarine_shard', C='copper_ingot', I='iron_ingot', R='redstone'))

write('data/headinajar/loot_table/blocks/charging_dock.json', {
    'type': 'minecraft:block', 'pools': [{'rolls': 1, 'entries': [{'type': 'minecraft:item', 'name': 'headinajar:charging_dock'}],
                                         'conditions': [{'condition': 'minecraft:survives_explosion'}]}]})
write('data/minecraft/tags/block/mineable/pickaxe.json', {'values': ['headinajar:charging_dock']})
write('data/minecraft/tags/block/needs_stone_tool.json', {'values': ['headinajar:charging_dock']})

MODULES = {
    'hop_springs': (('Hop Springs', 'The jar hops along at 60% of walking speed.'),
                    ('Molas Saltadoras', 'O pote se move aos pulinhos a 60% da velocidade de caminhada.')),
    'propeller': (('Propeller', 'Lets the jar fly (double-tap jump).'),
                  ('Hélice', 'Faz o pote voar (toque duas vezes em pular).')),
    'manipulator_arm': (('Manipulator Arm', 'A little arm: mine, place, use items, fight and pick things up.'),
                        ('Braço Manipulador', 'Um bracinho: minere, coloque blocos, use itens, lute e pegue coisas.')),
    'telekinesis': (('Telekinesis Module', 'Aim at a block, creature or item. Press Ability to grab it. Press Ability again to drop it or Attack to throw it.'),
                    ('Módulo de Telecinese', 'Mire num bloco, criatura ou item. Aperte Habilidade para agarrar. Aperte Habilidade de novo para soltar ou Atacar para arremessar.')),
    'drill_bit': (('Drill Bit', 'Mine three times as fast as you would by hand. Requires a Manipulator Arm.'),
                  ('Broca', 'Minere três vezes mais rápido do que à mão. Requer um Braço Manipulador.')),
    'armor_plating': (('Armour Plating', '+6 armour, +2 toughness.'),
                      ('Blindagem', '+6 de armadura, +2 de resistência.')),
    'heat_shield': (('Heat Shield', "Fire and lava can't hurt the jar."),
                    ('Escudo Térmico', 'Fogo e lava não machucam o pote.')),
    'night_lens': (('Night Lens', 'See in the dark.'),
                   ('Lente Noturna', 'Enxergue no escuro.')),
    'magnet': (('Magnet', 'Pulls in items within 6 blocks.'),
               ('Ímã', 'Puxa itens num raio de 6 blocos.')),
    'water_jet': (('Water Jet', 'Swim fast; hop along the bottom.'),
                  ("Jato d'Água", 'Nade rápido; pule pelo fundo.')),
}

EN = {
    'itemGroup.headinajar': 'Head in a Jar',
    'itemGroup.headinajar.workshop': 'Head in a Jar · Workshop',
    'itemGroup.headinajar.jars': 'Head in a Jar · Jars & Modules',
    'itemGroup.headinajar.network': 'Head in a Jar · Relays & Optics',
    'itemGroup.headinajar.staff': 'Head in a Jar · Personnel',
    'itemGroup.headinajar.lab': 'Head in a Jar · Genetics',
    'itemGroup.headinajar.garage': 'Head in a Jar · Mecha Garage',
    'itemGroup.headinajar.equipment': 'Head in a Jar · Mecha Gear',
    'item.headinajar.life_support_jar': 'Life Support Jar',
    'item.headinajar.reinforced_life_support_jar': 'Reinforced Life Support Jar',
    'item.headinajar.life_support_jar.slots': '%s module slots',
    'item.headinajar.life_support_jar.how': 'Sneak and hold use to put your head in it',
    'block.headinajar.charging_dock': 'Charging Dock',
    'entity.headinajar.headless_body': 'Headless Body',
    'entity.headinajar.headless_body.owned': "%s's Body",
    'entity.headinajar.held_block': 'Lifted Block',
    'container.headinajar.jar': 'Life Support Jar',
    'gui.headinajar.modules': 'Modules',
    'gui.headinajar.charge': 'Charge %s%%',
    'gui.headinajar.let_go': 'Let go',
    'gui.headinajar.let_go.tooltip': 'Give up on this jar. You die and wake up with a fresh body.',
    'gui.headinajar.let_go.title': 'Let go?',
    'gui.headinajar.let_go.body': 'Your head gives up. You die, your modules drop, and you respawn with a body.',
    'message.headinajar.sneak_to_detach': 'Sneak and hold use to unscrew your head into the jar',
    'module.headinajar.powered': 'Uses charge',
    'key.categories.headinajar': 'Head in a Jar',
    'key.headinajar.jar_menu': 'Jar menu',
    'key.headinajar.ability': 'Ability (jar, host, mecha, genes)',
}
PT = {
    'itemGroup.headinajar': 'Cabeça no Pote',
    'itemGroup.headinajar.workshop': 'Cabeça no Pote · Oficina',
    'itemGroup.headinajar.jars': 'Cabeça no Pote · Potes e módulos',
    'itemGroup.headinajar.network': 'Cabeça no Pote · Sinal e visão',
    'itemGroup.headinajar.staff': 'Cabeça no Pote · Pessoal',
    'itemGroup.headinajar.lab': 'Cabeça no Pote · Genética',
    'itemGroup.headinajar.garage': 'Cabeça no Pote · Garagem mecha',
    'itemGroup.headinajar.equipment': 'Cabeça no Pote · Peças de mecha',
    'item.headinajar.life_support_jar': 'Pote de Suporte Vital',
    'item.headinajar.reinforced_life_support_jar': 'Pote de Suporte Vital Reforçado',
    'item.headinajar.life_support_jar.slots': '%s encaixes de módulo',
    'item.headinajar.life_support_jar.how': 'Agache e segure usar para colocar sua cabeça nele',
    'block.headinajar.charging_dock': 'Base de Recarga',
    'entity.headinajar.headless_body': 'Corpo sem Cabeça',
    'entity.headinajar.headless_body.owned': 'Corpo de %s',
    'entity.headinajar.held_block': 'Bloco Erguido',
    'container.headinajar.jar': 'Pote de Suporte Vital',
    'gui.headinajar.modules': 'Módulos',
    'gui.headinajar.charge': 'Carga %s%%',
    'gui.headinajar.let_go': 'Desistir',
    'gui.headinajar.let_go.tooltip': 'Desista deste pote. Você morre e acorda com um corpo novo.',
    'gui.headinajar.let_go.title': 'Desistir?',
    'gui.headinajar.let_go.body': 'Sua cabeça desiste. Você morre, seus módulos caem e você renasce com um corpo.',
    'message.headinajar.sneak_to_detach': 'Agache e segure usar para desatarraxar sua cabeça para dentro do pote',
    'module.headinajar.powered': 'Usa carga',
    'key.categories.headinajar': 'Cabeça no Pote',
    'key.headinajar.jar_menu': 'Menu do pote',
    'key.headinajar.ability': 'Habilidade (pote, hospedeiro, mecha, genes)',
}
for key, ((en_name, en_desc), (pt_name, pt_desc)) in MODULES.items():
    EN[f'item.headinajar.{key}'], EN[f'module.headinajar.{key}.desc'] = en_name, en_desc
    PT[f'item.headinajar.{key}'], PT[f'module.headinajar.{key}.desc'] = pt_name, pt_desc

sys.path.insert(0, os.path.dirname(__file__))

import gen_p1
import gen_p2
import gen_p3
import gen_p4
import gen_p5
import gen_p6
import gen_p7
import gen_p8
import gen_p9
import gen_p10_forms
import gen_p11_mecha
import gen_p12_machines
import gen_p13_followups
import gen_p15_repairs2
import gen_p16_decisions
import gen_p39_dna
import gen_p46_heritage
import gen_p47_airship
import gen_p48_copper
import gen_p16_repairs3
import gen_p13_chair
import gen_p14_effects
import gen_p17_release3
import gen_p18_machines
import gen_p25_machines5
import gen_p17_mecha
import gen_p17_bulwark
import gen_p21_modules
import gen_p19_heavy
import gen_p20_wheeled
import gen_p22_multileg
import gen_p24_chimera
import gen_p23_winged
import gen_p30_mecha_merge
import gen_p34_arms
import gen_p33_gantry
import gen_p29_repair4
import gen_p31_release4
import gen_p26_body
import gen_p32_release5
import gen_p35_sound
import gen_p36_release54
import gen_p37_foundations
import gen_p38_heads
import gen_p40_bodies
import gen_p41_workforce
import gen_p42_secondment
import gen_p43_moments
import gen_p44_supplier
import gen_p45_sniffer
import gen_p48_hostfit
import gen_p49_downsizing
import gen_p50_bigheads
import gen_p51_gallery
import gen_p27_clarity
import gen_branches
import gen_career_paths
import gen_remote_shift
import gen_branch_calls
import gen_courier_recovery
import gen_workshops
import gen_field_guide
import gen_training
import gen_chair_help
import gen_tooltip_help
import gen_machine_help
import gen_discovery
import gen_ponder


def generate(*stages):
    """Run in dependency order. Later stages extend the earlier recipes and language tables."""
    for stage in stages:
        stage.run(EN, PT, write, shaped)


gen_p1.add(EN, PT, write, shaped)
generate(
    gen_p2, gen_p3, gen_p4, gen_p5, gen_p6, gen_p7, gen_p8, gen_p9, gen_p10_forms, gen_p11_mecha,
    gen_p12_machines, gen_p13_followups, gen_p15_repairs2, gen_p16_decisions,
)

# Register carriers before generating the gene lists that refer to them.
for source in (gen_p39_dna, gen_p46_heritage, gen_p47_airship, gen_p48_copper):
    source.early(EN, PT)

# Build all frames before merging the mecha catalog and its arm and gantry recipes.
generate(
    gen_p16_repairs3, gen_p13_chair, gen_p14_effects, gen_p17_release3, gen_p18_machines,
    gen_p25_machines5, gen_p17_mecha, gen_p17_bulwark, gen_p21_modules, gen_p19_heavy,
    gen_p20_wheeled, gen_p22_multileg, gen_p24_chimera, gen_p23_winged,
)
generate(
    gen_p30_mecha_merge, gen_p34_arms, gen_p33_gantry, gen_p29_repair4, gen_p31_release4,
    gen_p26_body, gen_p32_release5, gen_p35_sound, gen_p36_release54,
)

# The handbook and advancement links depend on the complete staff and machine catalogs.
generate(
    gen_p37_foundations, gen_p38_heads, gen_p39_dna, gen_p40_bodies, gen_p41_workforce,
    gen_p42_secondment, gen_p43_moments, gen_p44_supplier, gen_p45_sniffer, gen_p46_heritage,
    gen_p47_airship, gen_p48_copper, gen_p48_hostfit, gen_p49_downsizing, gen_p50_bigheads,
    gen_p51_gallery,
)
gen_p27_clarity.run(EN, PT, write, shaped)

gen_branches.run(EN, PT, write)
gen_career_paths.run(EN, PT, write)
gen_remote_shift.run(EN, PT, write)
gen_branch_calls.run(EN, PT)
gen_courier_recovery.run(EN, PT, write)
gen_workshops.run(write)
gen_field_guide.run(EN, PT, write, RES)
gen_training.run(EN, PT, write, RES)
gen_chair_help.run(EN, PT)
gen_tooltip_help.run(EN, PT)
gen_machine_help.run(EN, PT)
gen_discovery.run(EN, PT)
gen_ponder.run(EN, PT, RES)
gen_p35_sound.apply_workshop(write)
assert set(EN) == set(PT), set(EN) ^ set(PT)
write('assets/headinajar/lang/en_us.json', EN)
write('assets/headinajar/lang/pt_br.json', PT)
print(len(EN), 'language keys')
