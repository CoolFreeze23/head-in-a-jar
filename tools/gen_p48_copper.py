"""Lines and data for the 0.8.4 release (The Copper Workforce): vanilla's copper golem as colleague, rival and
pensioner, and the copper chest, shelf, statue and lightning rod as office furniture. Imported by gen_data.py after
gen_p47_airship and before the handbook generator (gen_p27_clarity).

The copper golem, its statue, the copper chest, the shelf and the copper nugget exist only with the supplier: anything
they need is named by its minecraft: id, behind gen_p44_supplier's cond() or opt(), so it is simply absent without the
supplier. Friends & Foes' copper golem is a different creature and keeps its own rows.

It writes (one section each; each section's lines are (key, en, pt) and its action-bar arguments a dict):
- MAIL (4.1, 4.17, 4.18, 4.20, 4.21): the Mailroom, the Home Desk and Contract Sorting; seconded golems; the Poppy
  Commendation; the Inbox; the Uniform Allowance; Automation Is Coming;
- SCRIP (4.3): Company Scrip; Truck System, Funny Money;
- CLERK (4.2): the Records Clerk; Paper Trail;
- ARCHIVE (4.4): heads on shelves, on leave; Extended Leave;
- GENES (4.9): Filing Instinct and Patina, and Heritage Metal (their names in early());
- TIN (4.19): the Petty Cash Tin;
- UNION (4.5): the Headcount Question, the Time and Motion Study, the Scab; Efficiency Savings, Crossing the Line,
  Closed Shop;
- WELLNESS (4.8): the Wellness Programme; Act of God;
- RETIRE (4.6): Rust-Proofing, Retirement, the Pension, Recall; Benefits Package, Long Service, Emeritus;
- MASCOT (4.7): the Mascot and its weeks; Culture Fit;
- PAPER: the chapter's paperwork (Board motions, complaints, Form 52-C);
- PLACARD: the new placard notices;
- LOOKS: the golem's, the statues' and the furniture's looks (the creative pass).
Every new language line, en_us and pt_br; each action-bar line is checked under 400 px.
"""
import json
import os

HERE = os.path.dirname(os.path.abspath(__file__))
ROOT = os.path.join(HERE, '..')
RES = os.path.join(ROOT, 'src', 'main', 'resources')

R = 'refusal.headinajar.'
M = 'message.headinajar.'
S = 'staff.headinajar.'
A = 'advancements.headinajar.'
MEMO = 'memo.headinajar.'


def advancement(EN, write, name, parent, icon, hidden=False, frame='task'):
    """An advancement fired by the code (trigger headinajar:event, event = its name), with the English beside each key."""
    write(f'data/headinajar/advancement/{name}.json', {
        'parent': parent,
        'criteria': {'done': {'trigger': 'headinajar:event', 'conditions': {'event': name}}},
        'display': {'icon': {'id': icon},
                    'title': {'translate': f'{A}{name}.title', 'fallback': EN[f'{A}{name}.title']},
                    'description': {'translate': f'{A}{name}.description', 'fallback': EN[f'{A}{name}.description']},
                    'frame': frame, 'show_toast': True, 'announce_to_chat': not hidden, 'hidden': hidden}})


def supplied_advancement(EN, write, name, parent, icon, hidden=False, frame='task', needs='copper_golem'):
    """An advancement about the copper golem (or another supplied id): loaded only where the supplier registers it."""
    from gen_p44_supplier import cond

    def gated(path, data):
        data['neoforge:conditions'] = [cond(needs)]
        write(path, data)
    advancement(EN, gated, name, parent, icon, hidden, frame)


# ---------------------------------------------------------------------------------------------------------------
# MAIL (4.1, 4.17, 4.18, 4.20, 4.21). (key, en, pt).
D = 'dolores.headinajar.pairing.'
MAIL_LINES = [
    (MEMO + 'copper_hire', 'You have hired a copper golem. It sorts for a living and asks for one copper nugget a day. '
     'Please do not tell the others what it costs.',
     'Você contratou um golem de cobre. Ele vive de fazer triagem e pede uma pepita de cobre por dia. Não conte aos outros quanto ele custa.'),
    # the Home Desk (copper/Mailroom), said over the golem at hire
    (S + 'say.copper.desk', '"Tink." (HR translates: "My desk is the copper chest at %s, %s, %s.")',
     '"Tim." (O RH traduz: "Minha mesa é o baú de cobre em %s, %s, %s.")'),
    (S + 'say.copper.no_desk', '"Tink." (HR translates: "I had a desk. Somebody moved it.")',
     '"Tim." (O RH traduz: "Eu tinha uma mesa. Alguém tirou do lugar.")'),
    # the Rung by Stage: an empty hand on a staff golem, its noise by its weathering
    (S + 'say.copper.rung.0', '"Tink." (HR translates: "Where does this go?")',
     '"Tim." (O RH traduz: "Onde isto vai?")'),
    (S + 'say.copper.rung.1', '"Tonk." (HR translates: "Is this the same as that? It is not. I will keep looking.")',
     '"Tom." (O RH traduz: "Isto é igual àquilo? Não. Sigo procurando.")'),
    (S + 'say.copper.rung.2', '"Tunk." (HR translates: "I have seen this before.")',
     '"Tum." (O RH traduz: "Já vi isto antes.")'),
    (S + 'say.copper.rung.3', '"Clonk." (HR translates: "I was here before the chests.")',
     '"Clom." (O RH traduz: "Eu cheguei antes dos baús.")'),
    # Contract Sorting (staff/work/jobs/ContractSorting): its name, its line on the order screen, and the refusals
    (S + 'job.contract_sorting', 'Contract Sorting', 'Triagem Terceirizada'),
    ('gui.headinajar.clipboard.job.contract_sorting', "Copper golems sort from copper chests into a chest with the same item or an empty one. Free. Don't tell the Librarians.",
     'Golens de cobre tiram do baú de cobre e levam a outro com o mesmo item ou vazio. De graça. Não contem aos Bibliotecários.'),
    (R + 'card.contract_sorting', '%s cannot sort by looking. It needs labels.',
     '%s não sabe separar só de olhar. Precisa de etiquetas.'),
    (R + 'copper.contract.absent', 'Contract Sorting needs copper golems. This company has never met one.',
     'A Triagem Terceirizada exige golens de cobre. A empresa nunca viu um.'),
    (R + 'copper.contract.no_drop_off', 'Sneak and use a chest to mark a Contract Sorting Drop-Off.',
     'Agache e use um baú para marcar a Entrega da Triagem Terceirizada.'),
    (R + 'copper.contract.chests', 'Contract Sorting delivers to chests. The golem is very clear on this.',
     'A Triagem Terceirizada entrega em baús. O golem foi bem claro nisso.'),
    (R + 'copper.contract.copper', 'Pick-Ups must be copper chests. The golems won\'t look elsewhere.',
     'Só vale baú de cobre para Coleta. Os golens não olham em outro lugar.'),
    (R + 'copper.contract.nobody', 'Contract Sorting is for copper golems. This site has none.',
     'A Triagem Terceirizada é para golens de cobre. Este local não tem nenhum.'),
    (S + 'say.copper.nowhere', '"Tonk." (HR translates: "There is no chest for this. There should be one.")',
     '"Tom." (O RH traduz: "Não há baú para isto. Devia haver um baú para isto.")'),
    (S + 'say.copper.no_tray', 'No copper in-tray here. I will not look anywhere else.',
     'Nenhuma caixa de entrada de cobre aqui. Não olho em outro lugar.'),
    # the antenna: the Hard Hat drilled, and one thing on it at a time
    (M + 'copper.drilled', 'Policy 4.1 now covers antennae. Facilities drilled a hole.',
     'A Norma 4.1 agora cobre antenas. O setor de Instalações fez um furo.'),
    (R + 'copper.antenna_taken', 'One thing on the antenna at a time. Policy 4.1, as amended.',
     'Uma coisa por vez na antena. Norma 4.1, com emendas.'),
    # the Poppy Commendation (copper/Commendation)
    ('chat.headinajar.copper.commended', '%1$s has been commended by Security. %1$s will wear it on his antenna. '
     'Please do not shear %1$s.',
     '%1$s foi condecorado pela Segurança. %1$s vai usar na antena. Por favor, não tosquie %1$s.'),
    (S + 'say.copper.withdrawn', 'Commendation withdrawn.', 'Condecoração retirada.'),
    (R + 'copper.poppy_garden', 'Commendations come from Security, not from the garden.',
     'Condecorações vêm da Segurança, não do jardim.'),
    # the Inbox (copper/Inbox)
    (M + 'copper.inbox', 'All deliveries to the in-tray. The in-tray is copper.',
     'Toda entrega vai para a caixa de entrada. A caixa de entrada é de cobre.'),
    (M + 'copper.inbox_moved', 'The in-tray has moved. All deliveries to the new one.',
     'A caixa de entrada mudou. Toda entrega vai para a nova.'),
    (M + 'copper.inbox_closed', 'In-tray closed. Deliveries will wait at the door again.',
     'Caixa de entrada fechada. As entregas voltam a esperar na porta.'),
    (S + 'say.copper.inbox', 'Drop-off full. Left it in the in-tray.',
     'Entrega cheia. Deixei na caixa de entrada.'),
    # seconded copper golems (copper/SecondedGolems): retired in place, and DOLORES on the new pairings (each once)
    ('chat.headinajar.copper.retired_in_place', 'The body under %s has retired in place at %s, %s, %s. It is a statue '
     'now. The head is in the post.',
     'O corpo sob %s se aposentou no posto em %s, %s, %s. Agora é estátua. A cabeça vai pelo correio.'),
    (S + 'history.retired_in_place', 'Its %s body retired in place, day %s. The head did not.',
     'Seu corpo de %s se aposentou no posto, dia %s. A cabeça não.'),
    (D + 'allay_copper_golem', 'Item Recovery has been given legs. It is thrilled.',
     'A Recuperação de Itens ganhou pernas. Está radiante.'),
    (D + 'iron_golem_copper_golem', 'Security has been downsized. Literally.',
     'A Segurança passou por um enxugamento. Literalmente.'),
    (D + 'copper_golem_copper_golem', 'The mailroom has merged. Nobody was consulted.',
     'O setor de correspondência se fundiu. Ninguém foi consultado.'),
    # the Uniform Allowance (staff/work/Uniforms)
    (R + 'uniform.copper_helmet', 'Policy 4.1: hard hats, not helmets. Copper is still a helmet.',
     'Norma 4.1: capacete de obra, não elmo. Cobre ainda é elmo.'),
    (R + 'uniform.no_size', '%s does not have a uniform size. HR has looked.',
     '%s não tem tamanho de uniforme. O RH procurou.'),
    (R + 'uniform.own', '%s is wearing its own. HR does not confiscate. Yet.',
     '%s está usando o próprio. O RH não confisca. Ainda.'),
    (M + 'uniform.issued', 'Uniform issued to %s. Matching pieces, please.',
     'Uniforme entregue a %s. Peças combinando, por favor.'),
    (M + 'uniform.complete', '%s is In Uniform. Morale will be issued at dawn.',
     '%s está Uniformizado. O moral será entregue ao amanhecer.'),
    (M + 'uniform.netherite', 'A netherite uniform. Someone in Accounts is crying.',
     'Um uniforme de netherita. Alguém na Contabilidade está chorando.'),
    # Automation Is Coming
    (A + 'automation_is_coming.title', 'Automation Is Coming', 'A Automação Vem Aí'),
    (A + 'automation_is_coming.description', 'Hire a copper golem', 'Contrate um golem de cobre'),
]
# the widest names each line may carry, (en, pt)
_LONG = {'species': ('Zombified Piglin', 'Piglin Zumbificado'), 'trader': ('Wandering Trader', 'Vendedor Ambulante'),
         'wither': ('Wither Skeleton', 'Esqueleto Wither')}
MAIL_ARGS = {
    R + 'card.contract_sorting': lambda i: [[_LONG['species'][i]]],
    R + 'uniform.no_size': lambda i: [[_LONG['trader'][i]]],
    R + 'uniform.own': lambda i: [[_LONG['wither'][i]]],
    M + 'uniform.issued': lambda i: [[_LONG['wither'][i]]],
    M + 'uniform.complete': lambda i: [[_LONG['wither'][i]]],
}

# Contract Sorting on the copper golem's row: the pace it sorts at (who may read the card is the code's: a golem's body)
CONTRACT_SORTING_PACE = 1.5
# who has a uniform size: those who wear armour as we do
UNIFORM_SIZES = ['zombie', 'husk', 'drowned', 'zombie_villager', 'zombified_piglin', 'skeleton', 'stray',
                 'wither_skeleton', 'bogged', 'piglin', 'piglin_brute', 'giant']
UNIFORM_SIZES_SUPPLIED = ['parched']


def _mail(EN, PT, write, shaped):
    from gen_p44_supplier import opt
    # the golem's row (gen_p44_supplier's), read and rewritten with Contract Sorting's pace
    path = 'data/headinajar/headinajar/staff/copper_golem.json'
    with open(os.path.join(RES, path), encoding='utf-8') as f:
        row = json.load(f)
    row['work']['jobs']['contract_sorting'] = CONTRACT_SORTING_PACE
    write(path, row)
    write('data/headinajar/tags/entity_type/uniform_sizes.json',
          {'values': ['minecraft:' + e for e in UNIFORM_SIZES] + [opt(e) for e in UNIFORM_SIZES_SUPPLIED]})
    supplied_advancement(EN, write, 'automation_is_coming', 'headinajar:non_human_resources', 'minecraft:copper_chest')


# ---------------------------------------------------------------------------------------------------------------
# SCRIP (4.3).
SCRIP_LINES = [
    (MEMO + 'scrip', 'Payroll has been settled in Scrip. Scrip is a promise. The company keeps all its promises, '
     'eventually, in Scrip.',
     'A folha foi paga em Vale. Vale é uma promessa. A empresa cumpre todas as promessas, um dia, em Vale.'),
    ('item.headinajar.scrip', 'Noggin & Sons Scrip', 'Vale Noggin & Sons'),
    ('item.headinajar.scrip.tooltip', 'Accepted at the company store. There is no company store.',
     'Aceito no armazém da empresa. Não há armazém da empresa.'),
    (S + 'say.copper.scrip', 'Paid in Scrip.', 'Pago em Vale.'),
    (S + 'say.copper.scrip_golem', 'Paid in Scrip. It is paid in copper either way. It has not noticed.',
     'Pago em Vale. É pago em cobre de qualquer jeito. Nem percebeu.'),
    (S + 'say.copper.scrip_store', 'Where is the company store?', 'Cadê o armazém da empresa?'),
    (R + 'copper.scrip_union', 'The union does not accept Scrip. The union has a long memory.',
     'O sindicato não aceita Vale. O sindicato tem memória longa.'),
    (R + 'copper.scrip_by_hand', 'Scrip goes in the drawer. Even HR will not hand it over in person.',
     'Vale vai na gaveta. Nem o RH entrega em mãos.'),
    (A + 'truck_system.title', 'Truck System', 'Barracão'),
    (A + 'truck_system.description', 'Pay eight staff in Scrip on one dawn', 'Pague oito funcionários em Vale num amanhecer'),
    (A + 'funny_money.title', 'Funny Money', 'Dinheiro de Brinquedo'),
    (A + 'funny_money.description', 'Offer Scrip to a union rep', 'Ofereça Vale a um representante sindical'),
]
SCRIP_ARGS = {}


def _scrip(EN, PT, write, shaped):
    from gen_p44_supplier import cond
    # a Paper and a Copper Nugget make 4: only where the nugget exists
    write('data/headinajar/recipe/scrip.json', {
        'type': 'minecraft:crafting_shapeless', 'category': 'misc',
        'ingredients': [{'item': 'minecraft:paper'}, {'item': 'minecraft:copper_nugget'}],
        'result': {'id': 'headinajar:scrip', 'count': 4},
        'neoforge:conditions': [cond('copper_nugget', 'item')]})
    write('assets/headinajar/models/item/scrip.json',
          {'parent': 'minecraft:item/generated', 'textures': {'layer0': 'headinajar:item/scrip'}})
    supplied_advancement(EN, write, 'truck_system', 'headinajar:pay_grade', 'headinajar:scrip', hidden=True)
    supplied_advancement(EN, write, 'funny_money', 'headinajar:industrial_action', 'headinajar:scrip', hidden=True)


# ---------------------------------------------------------------------------------------------------------------
# CLERK (4.2): the Records Clerk. The Java side: copper/RecordsClerk (filing, the count, weathering in the jar, wax and
# the axe, the Array), block/DeskJobs (one call each in the tick, the pass, the bell, the desk items; the rival pair),
# block/JarredHeadBlockEntity (the stage in the sync tag's Look; the head's turn), block/CerebralArrayBlockEntity,
# compat/JadeStaffData (its status line).
D = 'desk.headinajar.'
# Its bells by stage, two a stage (the Rung by Stage): (en noise, en HR, pt noise, pt HR); bells 1-2 unaffected, 3-4
# exposed, 5-6 weathered, 7-8 oxidized.
CLERK_BELLS = [
    ('Tink.', 'Everything is where it is.', 'Tim.', 'Tudo está onde está.'),
    ('Tink.', 'You moved something. I know.', 'Tim.', 'Você mexeu em alguma coisa. Eu sei.'),
    ('Tonk.', 'Is this the same as that? It is not. Filed separately.', 'Tom.', 'Isto é igual àquilo? Não é. Arquivado à parte.'),
    ('Tonk.', 'I have seen this before. I have filed this before.', 'Tom.', 'Já vi isso antes. Já arquivei isso antes.'),
    ('Tunk.', 'I was here before the chests.', 'Tum.', 'Eu cheguei antes dos baús.'),
    ('Tunk.', 'The old system was better. I was the old system.', 'Tum.', 'O sistema antigo era melhor. O sistema antigo era eu.'),
    ('Clonk.', 'Retired in place.', 'Clom.', 'Aposentado no posto.'),
    ('Clonk.', 'Everything is where it was. It will stay there.', 'Clom.', 'Tudo está onde estava. Vai ficar lá.'),
]
CLERK_LINES = [
    (D + 'copper_golem.logged', 'Logged: %s %s.', 'Registrado: %s %s.'),
    (D + 'copper_golem.waxed', 'Waxed. It will not age further. It has been told this is a benefit.',
     'Encerado. Não envelhece mais. Disseram que é um benefício.'),
    (D + 'copper_golem.unwaxed', 'Wax removed. It will age again. HR calls this flexibility.',
     'Cera removida. Volta a envelhecer. O RH chama isso de flexibilidade.'),
    (D + 'copper_golem.scraped', 'Scraped. One stage younger. It did not ask for this.',
     'Raspado. Um estágio mais novo. Ninguém perguntou a ele.'),
    (D + 'copper_golem.unretired', 'Scraped. It is filing again. It had plans.',
     'Raspado. Voltou a arquivar. Ele tinha planos.'),
    (D + 'copper_golem.retired', 'Retired in place. The filing stops here.', 'Aposentado no posto. O arquivo para aqui.'),
    (D + 'rivals.records', 'Item Recovery and Records do not share a kitchen.',
     'Achados e Perdidos e o Arquivo não dividem a copa.'),
    (D + 'status.copper_golem', 'Files a stack from a copper chest every 30 s. Copper stage %s of 3.',
     'Arquiva uma pilha de um baú de cobre a cada 30 s. Estágio do cobre: %s de 3.'),
    (D + 'status.copper_golem_waxed', 'Files a stack from a copper chest every 30 s. Waxed at stage %s.',
     'Arquiva uma pilha de um baú de cobre a cada 30 s. Encerado no estágio %s.'),
    (D + 'status.copper_golem_retired', 'Retired in place. Fully oxidised; an axe brings it back.',
     'Aposentado no posto. Totalmente oxidado; um machado traz de volta.'),
    (R + 'clerk.waxed_already', 'Already waxed. Twice is a coating, not a benefit.',
     'Já está encerado. Duas vezes é verniz, não benefício.'),
    (R + 'clerk.retired', 'Retired in place. Wax will not bring it back; an axe will.',
     'Aposentado no posto. Cera não traz de volta; um machado traz.'),
    (R + 'clerk.nothing_to_scrape', 'Nothing to scrape. It is as new as it is going to get.',
     'Nada para raspar. Mais novo do que isso não fica.'),
    (S + 'history.clerk_retired', 'Retired in place, day %s.', 'Aposentado no posto, dia %s.'),
    (A + 'paper_trail.title', 'Paper Trail', 'Rastro de Papel'),
    (A + 'paper_trail.description', 'Have a Records Clerk file its first stack for you',
     'Faça um Arquivista arquivar a primeira pilha para você'),
]
for _n, (_en, _eh, _pt, _ph) in enumerate(CLERK_BELLS, 1):
    CLERK_LINES.append((f'bell.headinajar.minecraft.copper_golem.{_n}.noise', _en, _pt))
    CLERK_LINES.append((f'bell.headinajar.minecraft.copper_golem.{_n}.hr', _eh, _ph))
CLERK_ARGS = {}
# desk lines said to the ringer's action bar, with their longest real arguments (checked under 400 px here: the shared
# check reads only refusal., message. and warning. keys)
CLERK_DESK_ARGS = {
    D + 'copper_golem.logged': (['2,304', 'Polished Blackstone Bricks'], ['2,304', 'Tijolos de Pedra-Negra Polida']),
    D + 'copper_golem.waxed': ([], []), D + 'copper_golem.unwaxed': ([], []), D + 'copper_golem.scraped': ([], []),
    D + 'copper_golem.unretired': ([], []),
}


def _row(path):
    full = os.path.join(RES, 'data', 'headinajar', 'headinajar', 'staff', f'{path}.json')
    with open(full, encoding='utf-8') as f:
        return json.load(f)


def _desk_widths(EN, PT, table):
    from gen_p27_clarity import width, fill
    from gen_p39_dna import ACTION_BAR_PX
    for key, (en_args, pt_args) in table.items():
        for lang, args in ((EN, en_args), (PT, pt_args)):
            line = fill(lang[key], args) if args else lang[key]
            assert width(line) < ACTION_BAR_PX, (key, width(line), line)


def _clerk(EN, PT, write, shaped):
    # the copper golem's head works the Records Clerk's desk, and answers the bell by its stage
    if os.path.exists(os.path.join(RES, 'data', 'headinajar', 'headinajar', 'staff', 'copper_golem.json')):
        row = _row('copper_golem')
        row['desk'] = 'copper_golem'
        row['bells'] = len(CLERK_BELLS)
        write('data/headinajar/headinajar/staff/copper_golem.json', row)
    supplied_advancement(EN, write, 'paper_trail', 'headinajar:lunch_is_served', 'minecraft:paper')
    _desk_widths(EN, PT, CLERK_DESK_ARGS)


# ---------------------------------------------------------------------------------------------------------------
# ARCHIVE (4.4).
ARCHIVE_LINES = [
    (MEMO + 'on_leave', '%s has been placed on leave. On leave, staff cost nothing and do nothing. '
     'It is the most efficient they will ever be.',
     '%s entrou de licença. De licença, o funcionário não custa nada e não faz nada. É o auge da eficiência.'),
]
ARCHIVE_LINES += [
    (M + 'archive.shelved', 'On leave: %s. Ring again when it is back at its desk.',
     'De licença: %s. Toque de novo quando voltar à mesa.'),
    (M + 'archive.board', '%s is on leave. The Board would like it back.',
     '%s está de licença. O Conselho pede a volta.'),
    (M + 'archive.back', '%s is back from leave. It picks up where it left off.',
     '%s voltou da licença. Continua de onde parou.'),
    (R + 'archive.no_lunch', 'Heads on leave do not take lunch. HR checked.',
     'Cabeça de licença não almoça. O RH conferiu.'),
    (S + 'history.leave', 'On leave from day %s.', 'De licença desde o dia %s.'),
    (S + 'history.back', 'Back from leave, day %s.', 'Voltou da licença no dia %s.'),
    (A + 'extended_leave.title', 'Extended Leave', 'Licença Prolongada'),
    (A + 'extended_leave.description', 'Put nine heads on leave on one chain of shelves',
     'Ponha nove cabeças de licença numa só fileira de prateleiras'),
]
_NAMES = lambda i: [['Bartholomew (Zombie Villager)'] if i == 0 else ['Bartolomeu (Aldeão Zumbi)']]
ARCHIVE_ARGS = {M + 'archive.shelved': _NAMES, M + 'archive.board': _NAMES, M + 'archive.back': _NAMES}


def _gated(EN, write, name, parent, icon, condition, hidden=False):
    """An advancement that loads only where the supplier delivers the block it is about."""
    def gated(path, data):
        data['neoforge:conditions'] = [condition]
        write(path, data)
    advancement(EN, gated, name, parent, icon, hidden)


def _archive(EN, PT, write, shaped):
    from gen_p44_supplier import cond
    _gated(EN, write, 'extended_leave', 'headinajar:lunch_is_served', 'headinajar:jarred_head', cond('oak_shelf', 'block'))


# ---------------------------------------------------------------------------------------------------------------
# GENES (4.9). The genes' names go in early(), before the lists of who carries what. The Java side: genetics/Gene
# (FILING_INSTINCT and PATINA appended, Heritage Metal appended to SYNERGIES), genetics/CopperGenes (the filing, the
# patina's days, armour and lightning, the arrival line), genetics/GeneSet (the optional "patina" key),
# client/genes/PatinaLayer and client/HopperRenderer.Patina (the green), fx/GeneSounds.TINK (a vanilla bell, borrowed).
# Each gene: (id, en name, pt name, en description, pt description, en cost, pt cost).
COPPER_GENES = [
    ('filing_instinct', 'Filing Instinct', 'Arquivo Vivo',
     "A pickup tops up a stack you carry; a new kind goes in a pocket, not the hotbar, while one is free. Body or host. The copper golem's.",
     'O que você pega completa uma pilha que já carrega; item novo vai para o bolso, não para a barra, se houver vaga. Corpo ou hospedeiro. É do golem de cobre.',
     'Cost: you tink when you file. Everyone hears it. Nobody says anything.',
     'Custo: você faz tim quando arquiva. Todo mundo ouve. Ninguém comenta.'),
    ('patina', 'Patina', 'Pátina',
     "Each day unhurt, +1 armour, up to +4 (70% in a body or host). Any damage resets it. Lightning heals you 4. The copper golem's.",
     'Cada dia sem se machucar, +1 de armadura, até +4 (70% num corpo ou hospedeiro). Qualquer dano zera. Raio cura 4. É do golem de cobre.',
     'Cost: you turn green. A shade a day. HR calls it seniority.',
     'Custo: você fica verde. Um tom por dia. O RH chama de tempo de casa.'),
]
COPPER_PAIRS = (
    [('patina', 'golem_frame', 'Heritage Metal', 'Prata da Casa',
      'And +1 armour. Two generations of company metal.', 'E +1 de armadura. Metal da casa, de pai para filho.')],
    [])
GENE = 'gene.headinajar.'
GENES_LINES = [
    (GENE + 'filing_instinct.no_mecha', 'In a mecha it does nothing: a mecha does not pick things up.',
     'Num mecha não faz nada: mecha não pega nada do chão.'),
    ('dolores.headinajar.filing_instinct',
     'DOLORES: Filing Instinct is now in your blood. Your pockets will be tidier. Your mind will not.',
     'DOLORES: O Arquivo Vivo agora corre no seu sangue. Seus bolsos vão ficar em ordem. Sua cabeça, não.'),
    (M + 'filing_instinct.filed', 'Filed.', 'Arquivado.'),
    (M + 'filing_instinct.mecha', 'Filing Instinct, filed under: not applicable. A mecha does not pick things up.',
     'Arquivo Vivo, arquivado em: não se aplica. Mecha não pega nada do chão.'),
    # %s the days without an accident (1-4)
    (M + 'patina.greener', 'Days without an accident: %s. A shade greener.', 'Dias sem acidentes: %s. Um tom mais verde.'),
    (M + 'patina.lost', 'Accident logged. Days without an accident: 0.', 'Acidente registrado. Dias sem acidentes: 0.'),
    (M + 'patina.struck', 'Struck by lightning. Logged as routine maintenance.',
     'Atingido por um raio. Registrado como manutenção de rotina.'),
]
GENES_ARGS = {M + 'patina.greener': lambda i: [['4']]}
# Filing Instinct's cost: a vanilla sound under an event of the mod's own (so it is subtitled as a colleague, and the
# client's geneQuirks option mutes other people's); the pitch is varied in the code, a little high
TINK = ('gene.quirk.tink', 'minecraft:block.note_block.bell', 0.6, 'Colleague tinks', 'Colega faz tim')


def early(EN, PT):
    """The 0.8.4 genes' names, lines and carriers, and their pairs (as gen_p47_airship.early)."""
    import gen_p16_repairs3
    import gen_p39_lines
    from gen_p43_moments import OURS
    gen_p16_repairs3.CREATURES['copper_golem'] = ('Copper Golem', 'Golem de cobre')
    for gene, en_name, pt_name, en_desc, pt_desc, en_cost, pt_cost in COPPER_GENES:
        key = GENE + gene
        assert key not in EN, key
        EN[key], PT[key] = en_name, pt_name
        EN[key + '.desc'], PT[key + '.desc'] = en_desc, pt_desc
        EN[key + '.cost'], PT[key + '.cost'] = en_cost, pt_cost
        OURS.update([key, key + '.desc', key + '.cost'])
    synergies, conflicts = COPPER_PAIRS
    gen_p39_lines.SYNERGIES.extend(synergies)
    gen_p39_lines.CONFLICTS.extend(conflicts)


def _genes(EN, PT, write, shaped):
    from gen_p43_moments import OURS
    # the tink, borrowed from vanilla's bell
    name, of, volume, en, pt = TINK
    path = os.path.join(RES, 'assets', 'headinajar', 'sounds.json')
    with open(path, encoding='utf-8') as f:
        table = json.load(f)
    key = f'subtitles.headinajar.{name}'
    table[name] = {'sounds': [{'name': of, 'type': 'event', 'volume': volume}], 'subtitle': key}
    EN[key], PT[key] = en, pt
    OURS.add(key)
    write('assets/headinajar/sounds.json', table)
    # the Gene Departments page counted the genes when there were ninety-two (0.8.3's _cloud)
    import gen_p27_handbook_b as hb
    dept = next(x for x in hb.ENTRIES if (x['cat'], x['id']) == ('research', 'departments'))
    intro = dept['pages'][0]
    old = ('forty new ones, ninety-two in all', 'quarenta novos, noventa e dois ao todo')
    new = ('forty new ones, ninety-four in all', 'quarenta novos, noventa e quatro ao todo')
    assert old[0] in intro[1] and old[1] in intro[2], intro
    dept['pages'][0] = (intro[0], intro[1].replace(old[0], new[0]), intro[2].replace(old[1], new[1]))


# ---------------------------------------------------------------------------------------------------------------
# TIN (4.19): the Petty Cash Tin. The Java side: copper/PettyCash (the guard, the log, the ring), block/DeskJobs (one
# call in the bell).
TIN_LINES = [
    (D + 'piglin.tin', 'Accounts has two eyes and no body. Both eyes are on you.',
     'A Contabilidade tem dois olhos e nenhum corpo. Os dois estão em você.'),
    (D + 'piglin.tin_log', 'Logged: %s opened the tin at %s.', 'Registrado: %s abriu o cofrinho às %s.'),
    (A + 'petty_cash.title', 'Petty Cash', 'Caixinha'),
    (A + 'petty_cash.description', 'Be logged by a piglin head for opening someone else\'s copper chest',
     'Seja registrado por uma cabeça de piglin ao abrir o baú de cobre de outra pessoa'),
]
TIN_ARGS = {}
TIN_DESK_ARGS = {
    D + 'piglin.tin': ([], []),
    D + 'piglin.tin_log': (['CoolFreeze23', '14:02'], ['CoolFreeze23', '14:02']),
}


def _tin(EN, PT, write, shaped):
    from gen_p44_supplier import cond
    _gated(EN, write, 'petty_cash', 'headinajar:lunch_is_served', 'minecraft:gold_nugget', cond('copper_chest', 'block'), hidden=True)
    _desk_widths(EN, PT, TIN_DESK_ARGS)


# ---------------------------------------------------------------------------------------------------------------
# UNION (4.5).
TC = 'gui.headinajar.time_clock.'
UNION_LINES = [
    (MEMO + 'automation', 'A copper golem has been observed doing a job for nothing. Staff have noticed. '
     'Staff always notice.',
     'Um golem de cobre foi visto fazendo um trabalho de graça. A equipe percebeu. A equipe sempre percebe.'),
    # the Roster, under the staff
    (TC + 'automation', 'Automation: %s copper golems (unpaid, not on file)',
     'Automação: %s golens de cobre (sem salário, sem ficha)'),
    (TC + 'automation_one', 'Automation: one copper golem (unpaid, not on file)',
     'Automação: um golem de cobre (sem salário, sem ficha)'),
    # DOLORES's Time and Motion Study, every seven dawns, from the real counts: the golems ahead, then the staff ahead
    ('chat.headinajar.time_and_motion', '[Time and Motion Study] Site at %s, %s, %s: copper golems moved %s items. '
     'Staff moved %s and asked for cake. No action is planned. Yet.',
     '[Estudo de Tempos e Movimentos] Posto em %s, %s, %s: golens de cobre moveram %s itens. '
     'A equipe moveu %s e pediu bolo. Nenhuma providência está prevista. Ainda.'),
    ('chat.headinajar.time_and_motion_staff', '[Time and Motion Study] Site at %1$s, %2$s, %3$s: staff moved %5$s items. '
     'Copper golems moved %4$s and asked for nothing. This has been noted.',
     '[Estudo de Tempos e Movimentos] Posto em %1$s, %2$s, %3$s: a equipe moveu %5$s itens. '
     'Golens de cobre moveram %4$s e não pediram nada. Isso foi anotado.'),
    # Let Go, when a golem has been working the worker's Drop-Off
    (S + 'reason.automated', 'position automated', 'cargo automatizado'),
    # the Scab
    ('chat.headinajar.scab_noticed', 'DOLORES: The union has noticed the golem. The golem has not noticed the union. '
     'HR expects this to be resolved in the union\'s favour, as usual.',
     'DOLORES: O sindicato notou o golem. O golem não notou o sindicato. '
     'O RH espera que isso se resolva a favor do sindicato, como sempre.'),
    (S + 'say.scab', '%1$s %1$s (HR translates: "Scab! Scab!")', '%1$s %1$s (o RH traduz: "Fura-greve! Fura-greve!")'),
    (S + 'say.chant.5', 'Tink! Tink! (HR translates: "Wax! Wax!")', 'Tim! Tim! (o RH traduz: "Cera! Cera!")'),
    (S + 'say.scab_demand', 'And the golem joins the union or the golem goes.',
     'E o golem se sindicaliza, ou o golem vai embora.'),
    (TC + 'scab', '%s (not on file): joins the union or goes', '%s (sem ficha): se sindicaliza ou vai embora'),
    (R + 'strike.golem_working', 'Terms not agreed. The golem is still working.',
     'Termos recusados. O golem continua trabalhando.'),
    ('chat.headinajar.closed_shop', 'DOLORES: The golem is now a union member. Its first demand is wax.',
     'DOLORES: O golem agora é sindicalizado. Sua primeira reivindicação é cera.'),
    (M + 'scab.wax', 'Rust-proofing is a benefit, not a settlement.',
     'Antiferrugem é benefício, não acordo.'),
    # the advancements
    (A + 'efficiency_savings.title', 'Efficiency Savings', 'Ganhos de Eficiência'),
    (A + 'efficiency_savings.description', 'Have copper golems move more items than staff in a Time and Motion Study',
     'Faça os golens de cobre moverem mais itens que a equipe no Estudo de Tempos e Movimentos'),
    (A + 'crossing_the_line.title', 'Crossing the Line', 'Furando o Piquete'),
    (A + 'crossing_the_line.description', 'Have strikers name a copper golem that kept working during the strike',
     'Faça os grevistas apontarem um golem de cobre que continuou trabalhando durante a greve'),
    (A + 'closed_shop.title', 'Closed Shop', 'Todo Mundo Sindicalizado'),
    (A + 'closed_shop.description', 'Settle a strike after hiring the copper golem it named',
     'Encerre uma greve depois de contratar o golem de cobre que ela apontou'),
]
UNION_ARGS = {
    R + 'strike.golem_working': lambda i: [[]],
    M + 'scab.wax': lambda i: [[]],
}


def _union(EN, PT, write, shaped):
    """Efficiency Savings (hidden), Crossing the Line (hidden, after Industrial Action), Closed Shop (after Collective
    Bargaining): about the copper golem, so loaded only where the supplier registers it."""
    supplied_advancement(EN, write, 'efficiency_savings', 'headinajar:clocking_in', 'minecraft:clock', hidden=True)
    supplied_advancement(EN, write, 'crossing_the_line', 'headinajar:industrial_action', 'minecraft:oak_sign', hidden=True)
    supplied_advancement(EN, write, 'closed_shop', 'headinajar:collective_bargaining', 'minecraft:honeycomb', frame='goal')


# ---------------------------------------------------------------------------------------------------------------
# WELLNESS (4.8).
WELLNESS_LINES = [
    (MEMO + 'wellness', 'The company\'s wellness programme is weather-dependent. Please stand by the rod. '
     'Please do not stand too close to the rod. Please stand by the rod.',
     'O programa de bem-estar da empresa depende do tempo. Fique perto do para-raios. '
     'Não fique perto demais do para-raios. Fique perto do para-raios.'),
    # the Clipboard on a lightning rod
    (R + 'wellness.off_site', 'That rod is off site. Not our problem.',
     'Esse para-raios está fora do posto. Não é problema nosso.'),
    (R + 'wellness.full', '%s Wellness Points a site. Wellness has a budget.',
     '%s Pontos de Bem-Estar por posto. O bem-estar tem orçamento.'),
    (M + 'wellness.marked', 'Wellness Point. In a storm, copper staff will stand by it.',
     'Ponto de Bem-Estar. Na tempestade, a equipe de cobre fica perto dele.'),
    (M + 'wellness.closed', 'Wellness Point closed. Staff will be told it was voluntary.',
     'Ponto de Bem-Estar fechado. A equipe vai ouvir que era voluntário.'),
    # in the storm
    (S + 'say.wellness.grievance', 'I am not standing in the rain for this company.',
     'Não vou ficar na chuva por esta empresa.'),
    (S + 'say.wellness.unwell', 'Not well enough for wellness.', 'Sem saúde para o bem-estar.'),
    (S + 'status.wellness', 'Wellness: standing by the rod', 'Bem-estar: perto do para-raios'),
    (S + 'status.wellness_walk', 'Wellness: on its way to the rod', 'Bem-estar: indo para o para-raios'),
    # the paperwork
    (M + 'wellness.younger', 'Wellness session complete: %s is one stage younger.',
     'Bem-estar concluído: %s está um estágio mais jovem.'),
    (M + 'wellness.someone_elses', 'Your staff were near someone else\'s wellness programme.',
     'Sua equipe estava perto do programa de bem-estar de outra pessoa.'),
    (S + 'history.wellness', 'Wellness session, day %s: one stage younger.',
     'Sessão de bem-estar, dia %s: um estágio mais jovem.'),
    (S + 'reason.wellness', 'Incident 0031: wellness', 'Incidente 0031: bem-estar'),
    (A + 'act_of_god.title', 'Act of God', 'Força Maior'),
    (A + 'act_of_god.description', 'Have a staff copper golem made younger by lightning at a Wellness Point',
     'Deixe um golem de cobre da equipe mais jovem com um raio num Ponto de Bem-Estar'),
]
WELLNESS_ARGS = {
    R + 'wellness.full': lambda i: [['4']],
    M + 'wellness.younger': lambda i: [['Bartholomew Grimsby']],
}


def _wellness(EN, PT, write, shaped):
    """Act of God, about the copper golem (loaded only where the supplier registers it). Its book parent is Benefits
    Package (4.6); until that is in the tree it follows Clocking In."""
    supplied_advancement(EN, write, 'act_of_god', 'headinajar:benefits_package', 'minecraft:lightning_rod', hidden=False)


# ---------------------------------------------------------------------------------------------------------------
# RETIRE (4.6).
RETIRE_LINES = [
    (MEMO + 'rust_proofing', 'Rust-proofing is now part of the benefits package. It is the whole of the benefits package. '
     'Honeycomb enrols a copper golem (+10 morale, once); an axe withdraws it (-10). Unwaxed, it retires.',
     'A proteção contra ferrugem agora faz parte do pacote de benefícios. Ela é o pacote de benefícios inteiro. '
     'Favo de mel inscreve um golem de cobre (+10 de moral, uma vez); um machado o retira (-10). Sem cera, ele se aposenta.'),
    (MEMO + 'retired', '%1$s has retired after %2$s days. Retirement at Noggin & Sons is not optional, but it is usually '
     'brief: the statue takes a copper nugget pension from the Pay Drawer each dawn, and an axe brings it back.',
     '%1$s se aposentou depois de %2$s dias. A aposentadoria na Noggin & Sons não é opcional, mas costuma ser breve: '
     'a estátua tira uma pepita de cobre de pensão da Gaveta de Pagamento a cada amanhecer, e um machado a traz de volta.'),
    # Rust-Proofing
    (R + 'rust_proofing.already', '%s is already rust-proofed. Benefits do not stack.',
     '%s já tem antiferrugem. Benefícios não se acumulam.'),
    (R + 'rust_proofing.nothing_to_scrape', '%s is as fresh as copper gets. Nothing to scrape but morale.',
     '%s está novinho em folha. Só daria para raspar o moral.'),
    (M + 'rust_proofing.enrolled', '%s is enrolled in Rust-Proofing. +10 morale. It will never retire.',
     '%s entrou no Antiferrugem. +10 de moral. Nunca vai se aposentar.'),
    (M + 'rust_proofing.withdrawn', "%s's rust-proofing is withdrawn. -10 morale. Retirement is back on.",
     'Proteção de %s retirada. -10 de moral. Aposentadoria à vista.'),
    (M + 'rust_proofing.exfoliated', '%s has been exfoliated. -5 morale. Nobody asked for the spa day.',
     '%s foi esfoliado. -5 de moral. Ninguém pediu o dia de spa.'),
    (S + 'history.rust_proofed', 'Enrolled in Rust-Proofing, day %s.', 'Entrou no plano Antiferrugem no dia %s.'),
    (S + 'history.rust_proofing_withdrawn', 'Rust-Proofing withdrawn, day %s.', 'Saiu do plano Antiferrugem no dia %s.'),
    ('jade.headinajar.rust_proofed', 'Benefits: rust-proofing', 'Benefícios: proteção contra ferrugem'),
    # Retirement
    (S + 'history.retired', 'Retired, day %s. Became a statue of itself.', 'Aposentou-se no dia %s. Virou uma estátua de si mesmo.'),
    (S + 'history.recalled', 'Recalled from retirement, day %s.', 'Chamado de volta da aposentadoria no dia %s.'),
    (S + 'retirement', "[Long Service] %s (%s), %s, %s days: '%s' Retired where it stood. The statue keeps its file.",
     "[Tempo de Casa] %s (%s), %s, %s dias: '%s' Aposentou-se onde estava. A estátua guarda a ficha."),
    (S + 'rehire', '[Rehire] %s (%s) is back from retirement on 30 morale. The pension stops.',
     '[Recontratação] %s (%s) voltou da aposentadoria com 30 de moral. A pensão acaba.'),
    ('item.headinajar.long_service_certificate', 'Long Service Certificate', 'Certificado de Tempo de Casa'),
    ('item.headinajar.long_service_certificate.presented', 'Presented to %s for %s tasks over %s days. The company thanks you for your rust.',
     'Concedido a %s por %s tarefas em %s dias. A empresa agradece a sua ferrugem.'),
    ('item.headinajar.long_service_certificate.record', 'No. %s · %s · %s · day %s', 'Nº %s · %s · %s · dia %s'),
    (R + 'lanyard.retired', '%s is retired. An axe will bring it back; HR will not.',
     '%s está aposentado. Um machado o traz de volta; o RH, não.'),
    (R + 'retired.let_go', '%s retired. Repeat within 10 s to erase file and end pension.',
     '%s se aposentou. Repita em até 10 s para excluir ficha e pensão.'),
    (M + 'retirement.recalled', '%s is back from retirement. 30 morale. Its file was kept warm.',
     '%s voltou da aposentadoria. 30 de moral. A ficha ficou guardada.'),
    (M + 'retirement.forgotten', '%s is forgotten. The pension stops; the badge goes back to HR.',
     '%s foi esquecido. A pensão acaba; o crachá volta ao RH.'),
    ('jade.headinajar.retired', 'Retired day %s. Pension: paid', 'Aposentado no dia %s. Pensão: paga'),
    ('jade.headinajar.retired.owed', 'Retired day %s. Pension: owed', 'Aposentado no dia %s. Pensão: atrasada'),
    ('item.headinajar.statue.retiree', 'Retired: No. %s, %s', 'Aposentado: Nº %s, %s'),
    ('item.headinajar.statue.owed', 'Pension owed', 'Pensão atrasada'),
    ('gui.headinajar.time_clock.retired', 'RETIRED (%s)', 'APOSENTADOS (%s)'),
    ('gui.headinajar.time_clock.retiree', 'A retiree', 'Um aposentado'),
    ('gui.headinajar.time_clock.retired_row', '%s, %s · pension paid', '%s, %s · pensão paga'),
    ('gui.headinajar.time_clock.retired_owed', '%s, %s · pension OWED', '%s, %s · pensão ATRASADA'),
    # a retiree's line too long for the Roster: the name and grade, then the pension on the row under it
    ('gui.headinajar.time_clock.retired_name', '%s, %s', '%s, %s'),
    ('gui.headinajar.time_clock.retired_row_tail', '   · pension paid', '   · pensão paga'),
    ('gui.headinajar.time_clock.retired_owed_tail', '   · pension OWED', '   · pensão ATRASADA'),
    ('gui.headinajar.time_clock.nobody_retired', 'Nobody on the roster but the retired.', 'Ninguém na lista além dos aposentados.'),
    ('config.jade.plugin_headinajar.statue', 'Copper golem statues: retirees and the Mascot',
     'Estátuas de golem de cobre: aposentados e o Mascote'),
    # the Pension
    (S + 'pension.unpaid', 'What about my pension?', 'E a minha pensão?'),
    (S + 'pension.unpaid_aside', '(a copper nugget, in the Pay Drawer)', '(uma pepita de cobre, na Gaveta de Pagamento)'),
    # Benefits Package, Long Service, Emeritus
    (A + 'benefits_package.title', 'Benefits Package', 'Pacote de Benefícios'),
    (A + 'benefits_package.description', 'Rust-proof a copper golem on staff. That is the whole package.',
     'Proteja contra ferrugem um golem de cobre da equipe. O pacote é só isso.'),
    (A + 'long_service.title', 'Long Service', 'Tempo de Casa'),
    (A + 'long_service.description', 'See a copper golem on staff retire. It cannot come to its own leaving do.',
     'Veja um golem de cobre da equipe se aposentar. Ele não pode ir à própria despedida.'),
    (A + 'emeritus.title', 'Emeritus', 'Emérito'),
    (A + 'emeritus.description', 'Bring a Team Lead back from retirement. They kept the tie.',
     'Traga um Líder de Equipe de volta da aposentadoria. A gravata ficou com ele.'),
]
_NAMES = (['Maximiliano', 'Bartholomew'], ['Maximiliano', 'Claudionor'])
RETIRE_ARGS = {
    R + 'rust_proofing.already': lambda i: [[n] for n in _NAMES[i]],
    R + 'rust_proofing.nothing_to_scrape': lambda i: [[n] for n in _NAMES[i]],
    M + 'rust_proofing.enrolled': lambda i: [[n] for n in _NAMES[i]],
    M + 'rust_proofing.withdrawn': lambda i: [[n] for n in _NAMES[i]],
    M + 'rust_proofing.exfoliated': lambda i: [[n] for n in _NAMES[i]],
    R + 'lanyard.retired': lambda i: [[n] for n in _NAMES[i]],
    R + 'retired.let_go': lambda i: [[n] for n in _NAMES[i]],
    M + 'retirement.recalled': lambda i: [[n] for n in _NAMES[i]],
    M + 'retirement.forgotten': lambda i: [[n] for n in _NAMES[i]],
}


def _retire(EN, PT, write, shaped):
    # the certificate HR leaves instead of a Condolence Card (the item is always registered; the golem needs the supplier)
    write('assets/headinajar/models/item/long_service_certificate.json',
          {'parent': 'minecraft:item/generated', 'textures': {'layer0': 'headinajar:item/long_service_certificate'}})
    # a statue's files ride its item when it is mined (the statue's own loot copies its name only)
    write('data/headinajar/loot_modifiers/statue_files.json', {'type': 'headinajar:statue_files', 'conditions': []})
    write('data/neoforge/loot_modifiers/global_loot_modifiers.json', {'replace': False, 'entries': ['headinajar:statue_files']})
    supplied_advancement(EN, write, 'benefits_package', 'headinajar:clocking_in', 'minecraft:honeycomb')
    supplied_advancement(EN, write, 'long_service', 'headinajar:clocking_in', 'minecraft:copper_golem_statue')
    supplied_advancement(EN, write, 'emeritus', 'headinajar:long_service', 'minecraft:iron_axe', hidden=True)


# ---------------------------------------------------------------------------------------------------------------
# MASCOT (4.7).
MASCOT_LINES = [
    (MEMO + 'mascot', 'The statue sets morale. Please do not move the statue. At dawn the nearest statue within 4 blocks of a Time '
     'Clock sets the week. Standing means business as usual, running means Crunch Week, sitting means Wellness Week '
     'and a star means Celebration. Sneak and use the Clipboard on it to name an Employee of the Month.',
     'A estátua define o moral. Por favor, não mexa na estátua. Ao amanhecer, a estátua mais próxima do Relógio de '
     'Ponto, num raio de 4 blocos, define a semana. Em pé, expediente normal. Correndo, Semana da Correria. Sentada, '
     'Semana do Bem-Estar. Em estrela, Celebração. Para nomear um Funcionário do Mês, agache e use a Prancheta na '
     'estátua.'),
    (R + 'mascot.not_mascot', "Only the statue nearest the clock is this site's Mascot.",
     'Só a estátua mais perto do relógio é o Mascote do local.'),
    (R + 'mascot.nobody', 'Nobody on the roster to honour. The Mascot waits.',
     'Ninguém na lista para homenagear. O Mascote espera.'),
    (R + 'mascot.striker', 'Everyone is on strike, %s included. Strikers are not eligible.',
     'Estão todos em greve, %s incluído. Grevistas não concorrem.'),
    (M + 'mascot.employee', 'Employee of the Month: %s (%s). Others informed.',
     'Funcionário do Mês: %s (%s). Os outros sabem.'),
    (M + 'mascot.vacant', 'Employee of the Month: vacant. Morale breathes out.',
     'Funcionário do Mês: vago. O moral respira aliviado.'),
    (S + 'mascot.week.standing', 'The Mascot by the clock at %s %s %s stands. Business as usual.',
     'O Mascote do relógio em %s %s %s está em pé. Expediente normal.'),
    (S + 'mascot.week.sitting', 'The Mascot by the clock at %s %s %s sits. Wellness Week: +2 morale each dawn, a tenth slower.',
     'O Mascote do relógio em %s %s %s se sentou. Semana do Bem-Estar: +2 de moral ao amanhecer, um décimo mais devagar.'),
    (S + 'mascot.week.running', 'The Mascot by the clock at %s %s %s runs. Crunch Week: a tenth faster, -2 morale each dawn.',
     'O Mascote do relógio em %s %s %s corre. Semana da Correria: um décimo mais depressa, -2 de moral ao amanhecer.'),
    (S + 'mascot.week.star', 'The Mascot by the clock at %s %s %s is a star. Celebration: no new strikes. The raffle costs one extra item per wage.',
     'O Mascote do relógio em %s %s %s é uma estrela. Celebração: sem novas greves. A rifa custa um item a mais por salário.'),
    (S + 'say.employee_again', '%s again.', '%s de novo.'),
    ('jade.headinajar.mascot', 'Mascot: %s', 'Mascote: %s'),
    ('jade.headinajar.mascot.week.standing', 'business as usual', 'expediente normal'),
    ('jade.headinajar.mascot.week.sitting', 'Wellness Week', 'Semana do Bem-Estar'),
    ('jade.headinajar.mascot.week.running', 'Crunch Week', 'Semana da Correria'),
    ('jade.headinajar.mascot.week.star', 'Celebration', 'Celebração'),
    ('jade.headinajar.mascot.employee', 'Employee of the Month: %s', 'Funcionário do Mês: %s'),
    ('item.headinajar.statue.employee', 'An Employee of the Month on file', 'Um Funcionário do Mês na ficha'),
    (A + 'culture_fit.title', 'Culture Fit', 'Fit Cultural'),
    (A + 'culture_fit.description', 'Have a Time Clock read a week off its Mascot. Posture is policy.',
     'Faça um Relógio de Ponto ler a semana no seu Mascote. Postura é política.'),
]
_SPECIES = (['Copper Golem'], ['Golem de Cobre'])
MASCOT_ARGS = {
    R + 'mascot.striker': lambda i: [[n] for n in _NAMES[i]],
    M + 'mascot.employee': lambda i: [[n, _SPECIES[i][0]] for n in _NAMES[i]],
}


def _mascot(EN, PT, write, shaped):
    supplied_advancement(EN, write, 'culture_fit', 'headinajar:clocking_in', 'minecraft:copper_golem_statue')


# ---------------------------------------------------------------------------------------------------------------
# PAPER: the chapter's paperwork (Idea Book 3, the end of Chapter 4; copper 25). Nothing that names the golem shows
# without the supplier: the Board tables the three motions only while the copper golem exists
# (CerebralArrayBlockEntity.copperOnFile); the golem's own complaints come from its head's staff file, which exists only
# with the golem; staff complain about automation only with a copper golem in sight (HeadSpeak.automation); Form 52-C
# carries Patchouli's flag for the supplier's mod.
PAPER_LINES = [
    ('array.headinajar.motion.canteen', 'automate the canteen', 'automatizar o refeitório'),
    ('array.headinajar.motion.rust_proofing', 'rust-proofing for all', 'antiferrugem para todos'),
    ('array.headinajar.motion.chairman', 'a statue of the chairman', 'uma estátua do presidente'),
    # "a statue of the chairman", carried: the nearest copper golem statue within 32 of the Board turns to face it
    ('array.headinajar.chairman.turned', '[Board Meeting] A statue has been found and turned round.',
     '[Reunião do Conselho] Uma estátua foi encontrada e virada de frente para o Conselho.'),
    ('array.headinajar.chairman.facing', '[Board Meeting] A statue has been found. It was already facing the Board. It '
     'always was.',
     '[Reunião do Conselho] Uma estátua foi encontrada. Já estava de frente para o Conselho. Sempre esteve.'),
    ('array.headinajar.chairman.none', '[Board Meeting] No statue could be found. The chairman has been informed in '
     'writing.',
     '[Reunião do Conselho] Nenhuma estátua foi encontrada. O presidente foi informado por escrito.'),
    # staff who can see a copper golem at work, now and then (the zombie in its own words; its noise is "Braaains.")
    (S + 'complaint.automation', 'They said the robots would not take the sorting jobs.',
     'Disseram que robô não roubava emprego de triagem.'),
    ('complaint.headinajar.minecraft.zombie.automation', 'It has no brain and it has my job.',
     'Ele não tem cérebro e tem o meu emprego.'),
    # the copper golem's head, in its own words
    ('complaint.headinajar.minecraft.copper_golem.chair', 'I do not even get a chest. I get a copper chest.',
     'Eu nem ganho um baú. Ganho um baú de cobre.'),
    ('complaint.headinajar.minecraft.copper_golem.union', 'I am talking to the union. It is mostly cows.',
     'Vou falar com o sindicato. É basicamente um curral.'),
]
PAPER_ARGS = {}
# The complaints in a species' own words, listed in its staff file (StaffTable.lines), so HeadSpeak picks them.
OWN_COMPLAINTS = {'zombie': ['automation'], 'copper_golem': ['chair', 'union']}
FORM_52C = {
    'cat': 'hr', 'id': 'copper_addendum', 'sort': 3, 'icon': 'minecraft:copper_ingot', 'flag': 'mod:vanillabackport',
    'en': 'Copper Addendum', 'pt': 'Aditivo de Cobre',  # an entry's name fits one line of the page (100 px)
    'pages': [
        ('form', ('Form 52-C: Copper Staff', 'Formulário 52-C: Pessoal de Cobre'),
         '$(l)Hiring:$() a Staff Lanyard on a copper golem you built. Its copper chest is its Home Desk.$(br)'
         '$(l)Wages:$() one copper nugget a day. Please do not tell the others what it costs.$(br)'
         '$(l)Duties:$() Contract Sorting, sorting and hauling. Not farming; it has no thumbs for a hoe. Not Security; '
         'it runs away.',
         '$(l)Contratação:$() um Crachá de Funcionário num golem de cobre que você construiu. O baú de cobre dele é a '
         'Mesa de Origem.$(br)'
         '$(l)Salário:$() uma pepita de cobre por dia. Favor não contar aos outros quanto ele custa.$(br)'
         '$(l)Funções:$() Triagem Terceirizada, triagem e transporte. Lavoura não: não tem polegar para a enxada. '
         'Segurança não: ele foge.'),
        ('form', ('Form 52-C (2)', 'Formulário 52-C (2)'),
         '$(l)Wax:$() honeycomb rust-proofs a golem. It is the whole benefits package. An axe takes the wax off, or a '
         'stage of green.$(br)'
         '$(l)Retirement:$() an unwaxed golem that goes fully green becomes a statue where it stands. It is paid a '
         'pension, one copper nugget a dawn from the Pay Drawer. Unpaid pensioners can bring the site out.',
         '$(l)Cera:$() favo de mel protege o golem da ferrugem. É o pacote de benefícios inteiro. Um machado tira a '
         'cera, ou um estágio de verde.$(br)'
         '$(l)Aposentadoria:$() um golem sem cera que fica todo verde vira estátua onde estiver. Recebe pensão, '
         'uma pepita de cobre por alvorada da Gaveta de Pagamento. Aposentado sem pagamento pode parar a obra.'),
        ('form', ('Form 52-C (3)', 'Formulário 52-C (3)'),
         '$(l)Recall:$() scrape a retired statue back to bare copper with an axe, then once more to wake it.$(br)'
         '$(l)Wellness:$() mark a lightning rod with the Clipboard. In a storm, golems that are going green stand by '
         'it. A bolt takes a stage off. Please stand by the rod. Please do not stand too close to the rod.',
         '$(l)Recontratação:$() raspe uma estátua aposentada com o machado até o cobre limpo, e mais uma vez para '
         'acordá-la.$(br)'
         '$(l)Bem-estar:$() marque um para-raios com a Prancheta. Na tempestade, os golens que estão ficando verdes '
         'ficam perto dele. Um raio tira um estágio. Fique perto do para-raios. Não fique perto demais.'),
    ],
    'note': ('Automation does not need dental.', 'A automação não precisa de dentista.')}


def _staff_row(path):
    full = os.path.join(RES, 'data', 'headinajar', 'headinajar', 'staff', f'{path}.json')
    with open(full, encoding='utf-8') as f:
        return json.load(f)


def _paper(EN, PT, write, shaped):
    import gen_p27_handbook_b as hb
    # each species' own complaints, listed in its staff file (the golem's file exists only with the golem)
    for path, ids in OWN_COMPLAINTS.items():
        row = _staff_row(path)
        lines = row.setdefault('lines', {})
        for cid in ids:
            assert f'complaint.headinajar.minecraft.{path}.{cid}' in EN, (path, cid)
            lines[f'complaint.{cid}'] = 1
        write(f'data/headinajar/headinajar/staff/{path}.json', row)
    # Form 52-C under Human Resources, after the Incident Reports, behind the supplier's flag
    if not any((e['cat'], e['id']) == ('hr', 'copper_addendum') for e in hb.ENTRIES):
        hb.ENTRIES.append(FORM_52C)


# ---------------------------------------------------------------------------------------------------------------
# PLACARD: the new placard notices, 27-29 on the addendum block (gen_p47_airship's PLACARD; no new block states). They
# need no supplier, so they are in the cycle in every game (SafetyPlacardBlock.COPPER), after the induction notices.
# Each has a picture (art/machines/safety_placard/placard_text.py).
PLACARD_LINES = [
    ('placard.headinajar.27', 'COPPER IS NOT A PENSION PLAN', 'O COBRE NÃO COBRE A PENSÃO'),
    ('placard.headinajar.28', 'DO NOT WAX YOUR COLLEAGUES', 'COLEGA NÃO SE ENCERA'),
    ('placard.headinajar.29', 'THE IN-TRAY IS COPPER', 'A CAIXA DE ENTRADA É DE COBRE'),
]
PLACARD_ARGS = {}
PLACARD_NOTICES = [27, 28, 29]


def _placard(EN, PT, write, shaped):
    import gen_p47_airship as air
    import gen_p27_handbook_b as hb
    # the addendum's models, blockstate and notices again, with these shipped too (gen_p47 wrote them before these
    # lines were in the language tables)
    for n in PLACARD_NOTICES:
        if n not in air.ADDENDUM_SHIPPED:
            air.ADDENDUM_SHIPPED.append(n)
    air._placard(EN, PT, write, shaped)
    hb.JEI_INFO['headinajar:safety_placard'] = (
        'Hangs on a wall. Use it to change the notice: there are twenty-seven, and three more for new starters while '
        'the company has new arrivals on file.',
        'Fica pendurada na parede. Use para trocar o aviso: são vinte e sete, e mais três para os novatos enquanto a '
        'empresa tiver recém-chegados no cadastro.')


# ---------------------------------------------------------------------------------------------------------------
# LOOKS: the golem's looks (GOLEM_LOOKS) and the statues' and furniture's (STATUE_LOOKS), the creative pass.
LOOKS_LINES = []
LOOKS_ARGS = {}


def _looks(EN, PT, write, shaped):
    """The golem's Hard Hat, Antenna Edition: its baked model (art/entity/copper_looks/golem_hat_geo.py, from the .bbmodel's
    cubes and islands), drawn by StaffLayer at the golem fit's hat frame. Its sheet is painted by paint_golem_looks.py."""
    import importlib
    import sys
    folder = os.path.join(ROOT, 'art', 'entity', 'copper_looks')
    sys.path.insert(0, folder)
    try:
        for path, model in importlib.import_module('golem_hat_geo').java_models().items():
            write(path, model)
    finally:
        sys.path.remove(folder)


# The statues' and the furniture's looks (art/entity/copper_looks/, each model from its *_geo.py, every sheet from
# paint_copper_looks.py), drawn by client/copper/CopperLooks over the supplier's blocks: the retiree's lanyard, card,
# ribbon and tie (17 The Badge Stays On), the Mascot's week and the Time Clock's week card (19 Week Dressing), and the
# On Leave tag under a shelved head (22). Nothing on them is a clip: the bunting's sway is code. Their sheets are
# painted, never written here.
STATUE_LOOKS_LINES = [
    # the On Leave tag's words, drawn on the tag in the game's font within a few blocks (a 3 px card: short)
    ('look.headinajar.on_leave_tag', 'ON LEAVE', 'DE LICENÇA'),
]
STATUE_LOOKS_ARGS = {}
COPPER_LOOKS = ('retiree', 'mascot', 'on_leave_tag')


def _open_faces(model, g):
    """A loop worn round a part (the retiree's cord, the sweatband, the towel) has no top or bottom: in the model those
    faces carry no texture, and their place on the sheet is given to other parts. The box exporter writes box UV, which
    draws all six faces, so such a cube is written with its four side faces' own UV instead (GeckoLib draws only the
    faces named)."""
    elements = [e for e in model['elements'] if e.get('type', 'cube') == 'cube']
    by_box = {}
    for e in elements:
        by_box.setdefault((tuple(e['from']), tuple(e['to'])), []).append(e)
    for bone in g['minecraft:geometry'][0]['bones']:
        for c in bone.get('cubes', []):
            x0 = -(c['origin'][0] + c['size'][0])
            key = ((x0, c['origin'][1], c['origin'][2]), (x0 + c['size'][0], c['origin'][1] + c['size'][1], c['origin'][2] + c['size'][2]))
            found = [e for (a, b), es in by_box.items() for e in es
                     if all(abs(a[i] - key[0][i]) < 1e-6 and abs(b[i] - key[1][i]) < 1e-6 for i in range(3))]
            if len(found) != 1:
                continue
            faces = found[0]['faces']
            if all(f.get('texture') is not None for f in faces.values()):
                continue
            c['uv'] = {side: {'uv': f['uv'][:2], 'uv_size': [f['uv'][2] - f['uv'][0], f['uv'][3] - f['uv'][1]]}
                       for side, f in faces.items() if f.get('texture') is not None}


def _statue_looks(EN, PT, write, shaped):
    import gen_p17_mecha as mecha
    for name in COPPER_LOOKS:
        with open(os.path.join(ROOT, 'art', 'entity', 'copper_looks', name + '.bbmodel'), encoding='utf-8') as f:
            model = json.load(f)
        g = mecha.geo(model, name)
        _open_faces(model, g)
        desc = g['minecraft:geometry'][0]['description']
        desc['visible_bounds_width'], desc['visible_bounds_height'], desc['visible_bounds_offset'] = 3, 3, [0, 1, 0]
        write(f'assets/headinajar/geo/entity/copper_looks/{name}.geo.json', g)
    # The Jarred Head on a shelf: the shelf draws its items flat (the FIXED context), so a jar there would be a 4 px
    # sprite. Instead the client draws the real jar on the ledge and the sprite steps aside: the item property
    # `headinajar:shelved` (client/copper/CopperLooks) is 1 for the very stack a shelf holds, and its override draws
    # nothing. Everywhere else (hand, frame, inventory) it is the sprite as before. The on_shelf entry is the newer
    # game's shelf context (the sprite upright on the ledge); this game does not read it. The Jarred Head's model itself
    # is written by gen_p49_downsizing (with the Reduced Jar's override beside these).
    write('assets/headinajar/models/item/jarred_head_shelved.json', {
        'textures': {'particle': 'headinajar:item/jarred_head'}, 'elements': []})


# ---------------------------------------------------------------------------------------------------------------
# FIX: the fix round folded into 0.8.4 (lines only; the host fittings are gen_p48_hostfit's).
FIX_LINES = [
    # a creaking is held still by being watched, not worn down (staff/SawTable.watched)
    (R + 'saw.creaking_unwatched', 'It only holds still while someone is watching it. Watch it properly.',
     'Ele só fica parado enquanto alguém olha. Olhe direito para ele.'),
]
FIX_ARGS = {}


def _fix(EN, PT, write, shaped):
    pass


SECTIONS = [
    (FIX_LINES, FIX_ARGS, _fix),
    (MAIL_LINES, MAIL_ARGS, _mail),
    (SCRIP_LINES, SCRIP_ARGS, _scrip),
    (CLERK_LINES, CLERK_ARGS, _clerk),
    (ARCHIVE_LINES, ARCHIVE_ARGS, _archive),
    (GENES_LINES, GENES_ARGS, _genes),
    (TIN_LINES, TIN_ARGS, _tin),
    (UNION_LINES, UNION_ARGS, _union),
    (WELLNESS_LINES, WELLNESS_ARGS, _wellness),
    (RETIRE_LINES, RETIRE_ARGS, _retire),
    (MASCOT_LINES, MASCOT_ARGS, _mascot),
    (PAPER_LINES, PAPER_ARGS, _paper),
    (PLACARD_LINES, PLACARD_ARGS, _placard),
    (LOOKS_LINES, LOOKS_ARGS, _looks),
    (STATUE_LOOKS_LINES, STATUE_LOOKS_ARGS, _statue_looks),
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
