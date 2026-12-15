"""Writes recipes, loot tables, tags and the en_us / pt_br language files. Run: python tools/gen_data.py"""
import json
import os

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
    'hop_springs': (('Hop Springs', 'Hops the jar along when you walk, at 60% speed.'),
                    ('Molas Saltadoras', 'O pote anda aos pulinhos quando você anda, a 60% da velocidade.')),
    'propeller': (('Propeller', 'Lets the jar fly (double-tap jump).'),
                  ('Hélice', 'Faz o pote voar (toque duas vezes em pular).')),
    'manipulator_arm': (('Manipulator Arm', 'A little arm: mine, place, use items, fight and pick things up.'),
                        ('Braço Manipulador', 'Um bracinho: minere, coloque blocos, use itens, lute e pegue coisas.')),
    'telekinesis': (('Telekinesis Module', 'The ability key grabs the block, creature or item you look at; again drops it, attack throws it.'),
                    ('Módulo de Telecinese', 'A tecla de habilidade agarra o bloco, criatura ou item que você olha; de novo solta, atacar arremessa.')),
    'drill_bit': (('Drill Bit', 'A jar mines three times as fast as a hand. Needs a Manipulator Arm.'),
                  ('Broca', 'O pote minera três vezes mais rápido que uma mão. Precisa de um Braço Manipulador.')),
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

import sys
sys.path.insert(0, os.path.dirname(__file__))
import gen_p1
gen_p1.add(EN, PT, write, shaped)
import gen_p2
p2_blocks = gen_p2.run(EN, PT, write, shaped)
import gen_p3
gen_p3.run(EN, PT, write, shaped)
import gen_p4
gen_p4.run(EN, PT, write, shaped)
import gen_p5
gen_p5.run(EN, PT, write, shaped)
import gen_p6
gen_p6.run(EN, PT, write, shaped)
import gen_p7
gen_p7.run(EN, PT, write, shaped)
import gen_p8
gen_p8.run(EN, PT, write, shaped)
import gen_p9
gen_p9.run(EN, PT, write, shaped)
import gen_p10_forms
gen_p10_forms.run(EN, PT, write, shaped)
import gen_p11_mecha; gen_p11_mecha.run(EN, PT, write, shaped)
import gen_p12_machines; gen_p12_machines.run(EN, PT, write, shaped)  # machines, genetics, heads at work
import gen_p13_followups; gen_p13_followups.run(EN, PT, write, shaped)  # follow-ups seen in the game
import gen_p15_repairs2; gen_p15_repairs2.run(EN, PT, write, shaped)  # what a new player's playthrough found
import gen_p16_decisions; gen_p16_decisions.run(EN, PT, write, shaped)  # what a bare jar may work, the handbook, power lines
import gen_p39_dna; gen_p39_dna.early(EN, PT)  # the 0.6.2 genes' names and carriers, before the lists of who carries what
import gen_p46_heritage; gen_p46_heritage.early(EN, PT)  # the 0.8.2 fossil genes' names and carriers, likewise
import gen_p47_airship; gen_p47_airship.early(EN, PT)  # the 0.8.3 gene's name and carrier, likewise
import gen_p48_copper; gen_p48_copper.early(EN, PT)  # the 0.8.4 genes' names and carriers, likewise
import gen_p16_repairs3; gen_p16_repairs3.run(EN, PT, write, shaped)  # warnings before a costly knock, deaths, lab and chair repairs
import gen_p13_chair
gen_p13_chair.run(EN, PT, write, shaped)
import gen_p14_effects; gen_p14_effects.run(EN, PT, write, shaped)  # the effect kit, Telekinesis, swap, laser, arcs
import gen_p17_release3; gen_p17_release3.run(EN, PT, write, shaped)  # the 0.3.0 release's own fixes
import gen_p18_machines; gen_p18_machines.run(EN, PT, write, shaped)  # the machine line on the kit
import gen_p25_machines5; gen_p25_machines5.run(EN, PT, write, shaped)  # the machine line, fifth batch
import gen_p17_mecha; gen_p17_mecha.run(EN, PT, write, shaped)  # the Hopper on GeckoLib
import gen_p17_bulwark; gen_p17_bulwark.run(EN, PT, write, shaped)  # the Bulwark on GeckoLib, Heavy Lifting
import gen_p21_modules; gen_p21_modules.run(EN, PT, write, shaped)  # every module drawn from its own model
import gen_p19_heavy; gen_p19_heavy.run(EN, PT, write, shaped)  # the Colossus and the Executive on GeckoLib, Siege
import gen_p20_wheeled; gen_p20_wheeled.run(EN, PT, write, shaped)  # the Wheelhouse and the Rover on wheels
import gen_p22_multileg; gen_p22_multileg.run(EN, PT, write, shaped)  # the Skitter and the Spider Walker on legs
import gen_p24_chimera; gen_p24_chimera.run(EN, PT, write, shaped)  # the Chimera (the Graft) and the Lunk on GeckoLib
import gen_p23_winged; gen_p23_winged.run(EN, PT, write, shaped)  # the Kite on GeckoLib, the Talon Lift, the Golden Parachute
import gen_p30_mecha_merge; gen_p30_mecha_merge.run(EN, PT, write, shaped)  # the whole mecha line together
import gen_p34_arms; gen_p34_arms.run(EN, PT, write, shaped)  # the arm tools at work, heat and wear
import gen_p33_gantry; gen_p33_gantry.run(EN, PT, write, shaped)  # the Assembly Gantry on the kit, building every frame
import gen_p29_repair4; gen_p29_repair4.run(EN, PT, write, shaped)  # no input that does nothing, no rule that contradicts itself
import gen_p31_release4; gen_p31_release4.run(EN, PT, write, shaped)  # the 0.4.0 release's own fixes
import gen_p26_body; gen_p26_body.run(EN, PT, write, shaped)  # the head and the body: hosts, the body left behind, tools, the jar's glass
import gen_p32_release5; gen_p32_release5.run(EN, PT, write, shaped)  # the 0.5.0 release's own fixes (before the handbook's text check)
import gen_p35_sound; gen_p35_sound.run(EN, PT, write, shaped)  # the sound families: house sounds, getting about, the link, the switchboard, a subtitle on every event
import gen_p36_release54; gen_p36_release54.run(EN, PT, write, shaped)  # the 0.5.4 release's own fixes
import gen_p37_foundations; gen_p37_foundations.run(EN, PT, write, shaped)  # the 0.6.0 release: the saw's table, staff files, pay
import gen_p38_heads; gen_p38_heads.run(EN, PT, write, shaped)  # the 0.6.1 release: titles, the bell, lunch, desk jobs, Lookouts, the Living Library
import gen_p39_dna; gen_p39_dna.run(EN, PT, write, shaped)  # the 0.6.2 release: a gene for every creature, the Staff Directory, Print-to-Order
import gen_p40_bodies; gen_p40_bodies.run(EN, PT, write, shaped)  # the 0.6.3 release: every body's trick, the headless chicken, the Treadmill
import gen_p41_workforce; gen_p41_workforce.run(EN, PT, write, shaped)  # the 0.7.0 release: the Staff Lanyard, the Time Clock, jobs, the Whistle
import gen_p42_secondment; gen_p42_secondment.run(EN, PT, write, shaped)  # the 0.7.1 release: the Secondment Collar, team sync, the Redundancy Package
import gen_p43_moments; gen_p43_moments.run(EN, PT, write, shaped)  # the 0.7.2 release: grades, the Review, the Promotion, grievances, strikes
import gen_p44_supplier; gen_p44_supplier.run(EN, PT, write, shaped)  # the 0.8.0 release: the supplier contract, the new arrivals' rows, the plumbing
import gen_p45_sniffer; gen_p45_sniffer.run(EN, PT, write, shaped)  # the 0.8.1 release: the sniffer host, sniffer staff, the sniffer head's new jobs
import gen_p46_heritage; gen_p46_heritage.run(EN, PT, write, shaped)  # the 0.8.2 release: archaeology done by the company
import gen_p47_airship; gen_p47_airship.run(EN, PT, write, shaped)  # the 0.8.3 release: the company airship, the happy ghast at work
import gen_p48_copper; gen_p48_copper.run(EN, PT, write, shaped)  # the 0.8.4 release: the copper workforce, the golem at work and in retirement
import gen_p48_hostfit; gen_p48_hostfit.run(EN, PT, write, shaped)  # 0.8.4: jars fitted to their hosts' bodies
import gen_p49_downsizing; gen_p49_downsizing.run(EN, PT, write, shaped)  # 0.8.4: Downsizing, the Reduced Jar, Rehydration
import gen_p50_bigheads; gen_p50_bigheads.run(EN, PT, write, shaped)  # 0.8.4: big heads at their true size: the Overflow Bell, Intake Reduction
import gen_p51_gallery; gen_p51_gallery.run(EN, PT, write, shaped)  # 0.8.4: the Board's Gallery (the Cerebral Array at true size)
import gen_p27_clarity; gen_p27_clarity.run(EN, PT, write, shaped)  # HUD, tooltips, memos, career advancements, the handbook
import gen_branches; gen_branches.run(EN, PT, write)  # field offices and returns kiosks
import gen_career_paths; gen_career_paths.run(EN, PT, write)  # post-operation choices and lunch
import gen_remote_shift; gen_remote_shift.run(EN, PT, write)
import gen_branch_calls; gen_branch_calls.run(EN, PT)
import gen_courier_recovery; gen_courier_recovery.run(EN, PT, write)
import gen_workshops; gen_workshops.run(write)  # item discoveries in the vanilla book
import gen_field_guide; gen_field_guide.run(EN, PT, write, RES)  # one vanilla advancement tab
import gen_training; gen_training.run(EN, PT, write, RES)
import gen_chair_help; gen_chair_help.run(EN, PT)
import gen_tooltip_help; gen_tooltip_help.run(EN, PT)
import gen_machine_help; gen_machine_help.run(EN, PT)
import gen_discovery; gen_discovery.run(EN, PT)
import gen_ponder; gen_ponder.run(EN, PT, RES)
assert set(EN) == set(PT), set(EN) ^ set(PT)
write('assets/headinajar/lang/en_us.json', EN)
write('assets/headinajar/lang/pt_br.json', PT)
print(len(EN), 'language keys')
