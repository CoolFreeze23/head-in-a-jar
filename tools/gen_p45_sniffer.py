"""Lines and data for the 0.8.1 release (The Sniffer Division): the sniffer at work, with or without the supplier (the
sniffer, its eggs, torchflowers and pitchers are all in 1.21.1). Imported by gen_data.py after gen_p44_supplier and
before the handbook generator (gen_p27_clarity).

Anything the supplier adds is named by its minecraft: id, behind gen_p44_supplier's cond() or opt(), so it is simply
absent without the supplier.

It writes:
- DIG: the dig both a sniffer host and a sniffer on staff share (sniffer.SnifferDig's refusals);
- HOST (2.1): the sniffer host file (Keen Nose built in, Dig, Scent), its lines and advancements;
- DESK (2.2 to 2.4, 2.6): the sniffer head at the Turret Pedestal, the Talent Scout, the Head Gardener, Seniority;
- WORK (2.2, 2.5): Security by smell, the Survey card, Truffle Season, the Ancient Stock catalysts, the pairings;
- FIXES: the 0.8.0 leftovers.
Every new language line, en_us and pt_br; each action-bar line is checked under 400 px.
"""
import os

HERE = os.path.dirname(os.path.abspath(__file__))
ROOT = os.path.join(HERE, '..')
RES = os.path.join(ROOT, 'src', 'main', 'resources')

R = 'refusal.headinajar.'
M = 'message.headinajar.'
S = 'staff.headinajar.'
A = 'advancements.headinajar.'

# ---------------------------------------------------------------------------------------------------------------
# DIG: the shared dig (sniffer.SnifferDig). (key, en, pt).
DIG_LINES = [
    (R + 'sniffer.soil', 'Sniffers dig soil: grass, dirt, moss or mud. Look at some.',
     'Farejador cava solo: grama, terra, musgo ou lama. Procure um pouco.'),
    (R + 'sniffer.sand', 'Sand is for the brush, not the nose.',
     'Areia é para o pincel, não para o focinho.'),
    (R + 'sniffer.remembers', 'It remembers digging there. Try fresh ground.',
     'Ele se lembra de ter cavado aí. Tente terreno novo.'),
    (R + 'sniffer.wet', 'Too wet to dig. Get out of the water.',
     'Molhado demais para cavar. Saia da água.'),
    (R + 'sniffer.land', 'Land first. It digs from the ground.',
     'Pouse primeiro. Ele cava com os pés no chão.'),
    (R + 'sniffer.young', 'Too young to dig. Child labour is against company policy.',
     'Novo demais para cavar. Trabalho infantil é contra a política da empresa.'),
    (R + 'sniffer.busy', 'It is already digging. One hole at a time.',
     'Já está cavando. Um buraco de cada vez.'),
]
DIG_ARGS = {}

# ---------------------------------------------------------------------------------------------------------------
# HOST (2.1): the sniffer host.
# The Java side: host/SnifferHost (Dig through sniffer.SnifferDig, Scent, the seat lowered while it digs),
# client/RootingOutlines.startScent, client/genes/GentleClient (the keen_nose trait's puffs), client/JarRenderer
# (the saline clouding with each sniff), Memos.SNIFFER_HOST, the two advancements in HostEvents and SnifferHost.
HOST_FILE = {
    'entity': 'minecraft:sniffer',
    # the collar sits on top of the long back, just behind the shoulders (vanilla's model: the body's top 33 px up,
    # the head's root 19.5 px forward of the middle)
    'neck': [0, 2.2188, 0.6875], 'blood': 'cold', 'decay_per_minute': 2.0, 'attributes': {},
    'flags': ['keen_nose'], 'drawbacks': [], 'neutral_to': [],
    # Dig: 2 minutes, 1 at 100% sync; Scent: every suspicious block and sniffer egg within 32, for 10 s, every 30 s
    'primary': {'type': 'dig', 'cooldown': 2400, 'params': {'cooldown_full': 1200.0}},
    'secondary': {'type': 'scent', 'cooldown': 600, 'params': {'radius': 32.0, 'duration': 200.0}},
}
HOST_ABILITIES = {'dig': ('Dig', 'Cavar'), 'scent': ('Scent', 'Faro')}
HOST_LINES = [
    (M + 'host.dig_found', 'Found something: %s. It always does.', 'Achou algo: %s. Sempre acha.'),
    (M + 'host.scent', '%s finds in range. The nose has filed its report.',
     '%s achados no raio. O focinho protocolou o relatório.'),
    (M + 'host.scent_one', '1 find in range. The nose has filed its report.',
     '1 achado no raio. O focinho protocolou o relatório.'),
    (M + 'host.scent_none', 'Nothing within %s. The nose has filed a blank report.',
     'Nada num raio de %s. O focinho entregou o relatório em branco.'),
    ('memo.headinajar.sniffer_host', 'Sniffers are an endangered species. This one is now a company vehicle. Please '
     'drive it gently.', 'Farejador é espécie ameaçada. Este agora é veículo da empresa. Dirija com carinho: é '
     'patrimônio tombado.'),
    (A + 'nose_to_the_grindstone.title', 'Nose to the Grindstone', 'Focinho na Massa'),
    (A + 'nose_to_the_grindstone.description', 'Dig up a seed on a sniffer host',
     'Desenterre uma semente montado num farejador hospedeiro'),
    (A + 'nose_job.title', 'Nose Job', 'Plástica no Nariz'),
    (A + 'nose_job.description', 'Reach 100% sync with a sniffer host',
     'Chegue a 100% de sincronia com um farejador hospedeiro'),
]
HOST_ARGS = {
    M + 'host.dig_found': lambda i: [[('Torchflower Seeds', 'Sementes de flor-tocha')[i]], [('Pitcher Pod', 'Vagem de planta-jarro')[i]]],
    M + 'host.scent': lambda i: [['256']],
    M + 'host.scent_none': lambda i: [['32']],
}


def _host(EN, PT, write):
    write('data/headinajar/headinajar/host/sniffer.json', HOST_FILE)
    import gen_p27_clarity as c
    for t, names in HOST_ABILITIES.items():
        assert t not in c.ABILITIES, t
        c.ABILITIES[t] = names

    def adv(name, parent, icon, hidden):
        write(f'data/headinajar/advancement/{name}.json', {
            'parent': parent,
            'criteria': {'done': {'trigger': 'headinajar:event', 'conditions': {'event': name}}},
            'display': {'icon': {'id': icon},
                        'title': {'translate': f'{A}{name}.title', 'fallback': EN[f'{A}{name}.title']},
                        'description': {'translate': f'{A}{name}.description', 'fallback': EN[f'{A}{name}.description']},
                        'frame': 'task', 'show_toast': True, 'announce_to_chat': not hidden, 'hidden': hidden}})
    adv('nose_to_the_grindstone', 'headinajar:hosted', 'minecraft:torchflower_seeds', False)
    adv('nose_job', 'headinajar:synced', 'minecraft:sniffer_egg', True)


# ---------------------------------------------------------------------------------------------------------------
# DESK (2.2 at the Turret Pedestal, 2.3, 2.4, 2.6): the sniffer head. The Java side: block/TurretPedestalBlockEntity
# (a nose's scan), sniffer/NoseReports, sniffer/TalentScout, sniffer/HeadGardener, block/CerebralArrayBlockEntity
# (Seniority). Every line the server sends goes through Lines.of, so an 0.8.0 game reads the English.
_DIRS = [('n', 'north', 'norte'), ('ne', 'north-east', 'nordeste'), ('e', 'east', 'leste'), ('se', 'south-east', 'sudeste'),
         ('s', 'south', 'sul'), ('sw', 'south-west', 'sudoeste'), ('w', 'west', 'oeste'), ('nw', 'north-west', 'noroeste')]
DESK_LINES = [
    # 2.2, a nose at the Turret Pedestal
    ('warning.headinajar.turret.nose', '%s head: no attack. It smells trouble, walls or no walls.',
     'Cabeça de %s não ataca. Fareja encrenca pela parede e avisa.'),
    (M + 'sniffer.colleagues', 'It does not smell colleagues. HR has asked it not to.',
     'Não fareja colegas. O RH pediu encarecidamente.'),
    ('memo.headinajar.nose_for_trouble', 'Your sniffer has found an intruder behind a wall. It cannot tell you which wall. It has pointed.',
     'Seu farejador achou um intruso atrás de uma parede. Não sabe dizer qual parede. Tem faro, não tem GPS. Apontou.'),
    (A + 'nose_for_trouble.title', 'Nose for Trouble', 'Faro para Encrenca'),
    (A + 'nose_for_trouble.description', 'Have a sniffer raise the alarm on a hostile it cannot see',
     'Faça um farejador dar o alarme por um hostil que ele não vê'),
    # 2.3, the Talent Scout
    # the report: on the action bar (framed, under 400 px), and over the jar with HR's compliment
    (M + 'scout.unfiled', 'Unfiled: %s, %s blocks %s.', 'Sem ficha: %s, %s blocos a %s.'),
    ('desk.headinajar.sniffer.unfiled', 'Unfiled: %s, %s blocks %s. Excellent bone structure.',
     'Sem ficha: %s, %s blocos a %s. Ossatura de capa de revista.'),
    (M + 'scout.nobody', 'Nothing new within 16. I have smelled everyone.', 'Nada novo num raio de 16. Já cheirei todo mundo.'),
    (M + 'scout.unknown', 'Something here is not on any file.', 'Tem algo aqui que não consta em ficha nenhuma.'),
    (M + 'scout.stopped', 'I could smell potential. I have stopped.', 'Eu sentia cheiro de potencial. Parei.'),
    (M + 'scout.hired', '%s joins on the Talent Scout\'s recommendation.',
     '%s entra por QI: quem indicou foi o Caça-Talentos.'),
    ('desk.headinajar.sniffer.shortlist', 'Shortlist: %s. %s', 'Lista de candidatos: %s. %s'),
    ('desk.headinajar.sniffer.shortlist_bare', 'Shortlist: %s.', 'Lista de candidatos: %s.'),
    ('desk.headinajar.sniffer.shortlist_from', '%s, Talent Scout: %s', '%s, Caça-Talentos: %s'),
    ('memo.headinajar.talent_scout', 'The Talent Scout has found someone. It has asked for a finder\'s fee. It has been given a seed. '
                                     'Ring it to hear who.',
     'O Caça-Talentos encontrou alguém. Pediu comissão. Ganhou uma semente: a empresa investe no futuro. Toque a campainha para saber quem.'),
    (S + 'history.scouted', 'Scouted by %s (Sniffer) day %s.', 'Indicado por %s (Farejador) no dia %s.'),
    (A + 'scouted.title', 'Scouted', 'Olheiro'),
    (A + 'scouted.description', 'Hire a creature the Talent Scout pointed out', 'Contrate uma criatura que o Caça-Talentos indicou'),
] + [('desk.headinajar.sniffer.dir.' + k, en, pt) for k, en, pt in _DIRS] + [
    # 2.4, the Head Gardener
    ('desk.headinajar.sniffer.planted', 'It planted it. Facilities did not ask.', 'Plantou. A Manutenção não perguntou.'),
    ('desk.headinajar.sniffer.grandmother', 'It found a photograph of its grandmother.', 'Achou uma foto da avó.'),
    ('memo.headinajar.head_gardener', 'Your Talent Scout has started a garden. It did not apply for planning permission. It is very '
                                      'old and we are letting it go.',
     'Seu Caça-Talentos abriu uma horta. Não pediu alvará. É muito idoso, e idoso tem prioridade.'),
    ('lore.headinajar.found_by', 'Found by %s, No. %s.', 'Achado por %s, nº %s.'),
    (A + 'self_funding.title', 'Self-Funding', 'Autofinanciado'),
    (A + 'self_funding.description', 'Pay a sniffer head its wage with a seed it found', 'Pague uma cabeça de farejador com uma semente que ela mesma achou'),
    # 2.6, Seniority
    ('array.headinajar.motion.heritage', 'a heritage listing for the moss', 'tombar o musgo como patrimônio histórico'),
    ('array.headinajar.motion.gardens', 'restore the old gardens', 'restaurar os jardins de antigamente'),
    ('array.headinajar.vote_casting', '[Board Meeting] Motion: %s. Tied %s to %s. Carried on the casting vote of the oldest member.',
     '[Reunião do Conselho] Moção: %s. Empate em %s a %s. Aprovada pelo voto de minerva do membro mais antigo.'),
    ('array.headinajar.vote_casting_walkout', '[Board Meeting] Motion: %s. Tied %s to %s. Carried on the casting vote of the oldest '
                                              'member. Staff are walking out.',
     '[Reunião do Conselho] Moção: %s. Empate em %s a %s. Aprovada pelo voto de minerva do membro mais antigo. A equipe está saindo.'),
    ('array.headinajar.vote_abstained', '[Board Meeting] Motion: %s. Tied %s to %s. Not carried. The oldest member abstained from progress.',
     '[Reunião do Conselho] Moção: %s. Empate em %s a %s. Rejeitada. O membro mais antigo se absteve do progresso.'),
]
DESK_ARGS = {
    'warning.headinajar.turret.nose': lambda i: [[('Sniffer', 'Farejador')[i]]],
    M + 'scout.hired': lambda i: [['Bartholomew']],
}
# lines said in the head's voice on the action bar: the noise and HR's part, framed (speech.headinajar.frame), with the
# widest arguments they take
_NONE = lambda i: [[]]
_FRAMED = {
    M + 'sniffer.colleagues': _NONE,
    M + 'scout.unfiled': lambda i: [[('Wandering Trader', 'Vendedor Ambulante')[i], '16', ('north-west', 'noroeste')[i]]],
    M + 'scout.nobody': _NONE,
    M + 'scout.unknown': _NONE,
    M + 'scout.stopped': _NONE,
}
# the advancements: (event, parent, icon, hidden)
_DESK_ADVANCEMENTS = [
    ('nose_for_trouble', 'neighbourhood_watch', 'minecraft:sniffer_egg', False),
    ('scouted', 'non_human_resources', 'minecraft:spyglass', False),
    ('self_funding', 'pay_grade', 'minecraft:torchflower_seeds', True),
]


def _desk(EN, PT, write):
    import json
    from gen_p27_clarity import width, fill
    # the action-bar lines in the head's voice, framed as the game frames them, under 400 px
    over = []
    for key, sets in _FRAMED.items():
        for i, table in enumerate((EN, PT)):
            noise = table['staff.headinajar.noise.sniffer']
            for args in sets(i):
                hr = fill(table[key], args) if args else table[key]
                line = fill(table['speech.headinajar.frame'], [noise, hr])
                if width(line) >= 400:
                    over.append((key, ('en', 'pt')[i], width(line), line))
    assert not over, f'framed sniffer lines over 400 px: {over}'

    # the sniffer head at a Turret Pedestal is a nose: a Lookout that also smells through walls (the row's turret)
    path = 'data/headinajar/headinajar/staff/sniffer.json'
    with open(os.path.join(RES, path), encoding='utf-8') as f:
        row = json.load(f)
    row['turret'] = 'nose'
    write(path, row)

    # the advancements, their text with its English fallback (an 0.8.0 game has no key for it)
    for event, parent, icon, hidden in _DESK_ADVANCEMENTS:
        title, desc = A + event + '.title', A + event + '.description'
        write(f'data/headinajar/advancement/{event}.json', {
            'parent': 'headinajar:' + parent,
            'criteria': {'done': {'trigger': 'headinajar:event', 'conditions': {'event': event}}},
            'display': {'icon': {'id': icon}, 'title': {'translate': title, 'fallback': EN[title]},
                        'description': {'translate': desc, 'fallback': EN[desc]}, 'frame': 'task',
                        'show_toast': True, 'announce_to_chat': not hidden, 'hidden': hidden}})


# ---------------------------------------------------------------------------------------------------------------
# WORK (2.2 on staff, 2.5): living and seconded sniffers. Security by smell (staff.work.jobs.Noses), the Survey card
# (staff.work.jobs.Survey), Truffle Season, the Removals Van, Ancient Stock (genetics.Genetics) and the pairings
# (staff.second.Secondment.PAIRS).
D = 'dolores.headinajar.pairing.'
WORK_LINES = [
    # the Survey card: its name, its line on the order screen, the Clipboard's and the worker's refusals
    (S + 'job.survey', 'Survey', 'Garimpo'),
    ('gui.headinajar.clipboard.job.survey', 'A nose digs an area for seeds. Finds go to a Drop-Off.',
     'Um focinho cava a área por sementes. Achados vão à Entrega.'),
    (R + 'survey.nobody', 'Nobody here can read a Survey card. It takes a nose.',
     'Ninguém aqui lê um cartão de Garimpo. Precisa de focinho.'),
    (R + 'survey.nose', 'Only a nose can read a Survey card.',
     'Só um focinho lê um cartão de Garimpo.'),
    (R + 'survey.no_soil', 'Nothing here to survey. Mark grass, dirt, moss or mud.',
     'Nada aqui para garimpar. Marque grama, terra, musgo ou lama.'),
    (R + 'survey.drop_off', 'A survey needs a Drop-Off for the finds.',
     'Um garimpo precisa de uma Entrega para os achados.'),
    (R + 'survey.body', 'The nose is willing. Only a pig body roots for it.',
     'O focinho topa. Só corpo de porco fuça por ele.'),
    (S + 'say.survey_done', 'Nothing fresh to dig. Every spot here is on file.',
     'Nada novo para cavar. Cada canto aqui já está no arquivo.'),
    ('memo.headinajar.surveying', 'Your sniffer is surveying. Everything it finds is company property. Everything it finds is a seed.',
     'Seu farejador está garimpando. Achado não é roubado: é patrimônio da empresa. E é sempre semente.'),
    # the Review's pair for a sniffer
    (S + 'strength.sniffer', 'thorough, very old', 'minucioso, muito antigo'),
    (S + 'growth.sniffer', 'speed', 'velocidade'),
    # Ancient Stock: the cassette's line for a serum spliced over a pitcher pod
    ('item.headinajar.serum.heirloom', 'Catalyst: heirloom stock.', 'Catalisador: semente crioula.'),
    # DOLORES on the new pairings (each once), and Truffle Season's second line
    (D + 'sniffer_wolf', 'It is finally a sniffer dog.', 'Enfim, um cão farejador.'),
    (D + 'sniffer_camel', 'Field Office, desert branch.', 'Escritório de Campo, filial deserto.'),
    (D + 'sniffer_chicken', 'Head Office regrets the chicken.', 'A Matriz lamenta a galinha.'),
    (D + 'zombie_sniffer', 'Logistics has bought a very old van.', 'A Logística comprou uma van muito velha.'),
    (D + 'villager_sniffer', 'Sales has a new car.', 'Vendas ganhou carro novo. Seminovo, muito semi.'),
    (D + 'skeleton_sniffer', 'Security has been issued a tank. A slow one.', 'A Segurança ganhou um tanque. Dos lentos.'),
    (D + 'warden_sniffer', 'Senior Management is touring the grounds.', 'A Alta Gerência está visitando o terreno.'),
    (D + 'sniffer_pig_truffle', "The pig has found its calling. The calling is the sniffer's.",
     'O porco encontrou sua vocação. O faro é do farejador.'),
    # advancements
    (A + 'field_work.title', 'Field Work', 'Trabalho de Campo'),
    (A + 'field_work.description', 'Have a sniffer on staff deliver a find to a Drop-Off',
     'Faça um farejador da equipe levar um achado a uma Entrega'),
    (A + 'truffle_season.title', 'Truffle Season', 'Temporada de Trufas'),
    (A + 'truffle_season.description', 'Have a sniffer head seconded onto a pig find something',
     'Faça uma cabeça de farejador destacada num porco achar alguma coisa'),
]
WORK_ARGS = {}

# the sniffer's staff row gains the nose's two jobs (Hauling as before)
WORK_JOBS = {'hauling': 1.0, 'security': 1.0, 'survey': 1.0}


def _work(EN, PT, write):
    import json
    # the sniffer's row, read and rewritten (its station fields are gen_p44_supplier's, its turret the desk section's)
    path = 'data/headinajar/headinajar/staff/sniffer.json'
    with open(os.path.join(RES, path), encoding='utf-8') as f:
        row = json.load(f)
    row['work']['jobs'] = dict(WORK_JOBS)
    write(path, row)

    # Field Work and Truffle Season (the English beside each key, for a game that has not heard of them)
    def adv(name, parent, icon):
        write(f'data/headinajar/advancement/{name}.json', {
            'parent': parent,
            'criteria': {'done': {'trigger': 'headinajar:event', 'conditions': {'event': name}}},
            'display': {'icon': {'id': icon},
                        'title': {'translate': f'{A}{name}.title', 'fallback': EN[f'{A}{name}.title']},
                        'description': {'translate': f'{A}{name}.description', 'fallback': EN[f'{A}{name}.description']},
                        'frame': 'task', 'show_toast': True, 'announce_to_chat': True, 'hidden': False}})
    adv('field_work', 'headinajar:in_writing', 'minecraft:torchflower_seeds')
    adv('truffle_season', 'headinajar:secondment', 'minecraft:pitcher_pod')


# ---------------------------------------------------------------------------------------------------------------
# FIXES: the 0.8.0 leftovers.
FIXES_LINES = [
    # a discontinued head's tooltip names no department (its row went with its creature)
    ('item.headinajar.jarred_head.discontinued_department', 'Discontinued line', 'Fora de linha'),
]
FIXES_ARGS = {}
# The Directory's header (client/DirectoryView): its title on the left and the count on the right, in 162 px less a
# 4 px gap. The Portuguese count was too long to share the row (and the English at 77 of 77), so the title was left out.
DIRECTORY_HEADER_PX = 162 - 4


def _fixes(EN, PT, write):
    from gen_p27_clarity import width, fill
    PT['gui.headinajar.directory.count'] = '%1$s de %2$s'
    for i, table in enumerate((EN, PT)):
        line = width(table['gui.headinajar.sequencer.tab.directory']) + width(fill(table['gui.headinajar.directory.count'], ['77', '77']))
        assert line <= DIRECTORY_HEADER_PX, f"the Directory's header is {line} px in {('en', 'pt')[i]}: the title would be left out"


# ---------------------------------------------------------------------------------------------------------------
def run(EN, PT, write, shaped):
    from gen_p43_moments import OURS
    lines = DIG_LINES + HOST_LINES + DESK_LINES + WORK_LINES + FIXES_LINES
    keys = [k for k, _e, _p in lines]
    assert len(keys) == len(set(keys)), sorted(k for k in keys if keys.count(k) > 1)
    taken = [key for key in keys if key in EN]
    assert not taken, f'already in the language files: {taken}'
    for key, en, pt in lines:
        EN[key], PT[key] = en, pt
    OURS.update(keys)
    _host(EN, PT, write)
    _desk(EN, PT, write)
    _work(EN, PT, write)
    _fixes(EN, PT, write)
    import gen_p39_dna as D
    saved = D.ACTION_BAR_ARGS
    D.ACTION_BAR_ARGS = {**DIG_ARGS, **HOST_ARGS, **DESK_ARGS, **WORK_ARGS, **FIXES_ARGS}
    try:
        D._check_action_bar(EN, PT, keys)
    finally:
        D.ACTION_BAR_ARGS = saved
