"""Lines and data for the 0.8.2 release (The Heritage Department): archaeology done by the company, with or without the
supplier (archaeology, sherds, decorated pots, sniffer eggs, the torchflower and the zombie horse are all in 1.21.1).
Imported by gen_data.py after gen_p45_sniffer and before the handbook generator (gen_p27_clarity).

Anything the supplier adds is named by its minecraft: id, behind gen_p44_supplier's cond() or opt(), so it is simply
absent without the supplier.

It writes:
- HERITAGE (2.7): Heritage Protection, the mecha tools that skip and refuse suspicious blocks;
- FOSSIL (2.8): the Fossilised Sample, the Centrifuge's fossil spin, Big Boned and Mirror Image, Carbon Dated;
- TENANTS (2.9): DORIS's twelve fragments, the handbook appendix, Prior Art and Company History;
- PICTO (2.10): Pictogram Filing, the sherd categories, Hieroglyphics;
- HATCH (2.11): Hatched on Site, Staff No. 0000, Before Records Began;
- DRESSING (2.12): Desk Dressing, one capped family, Family Values and Green Fingers;
- FIXES: the 0.8.1 leftovers.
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


def advancement(EN, write, name, parent, icon, hidden=False, frame='task'):
    """An advancement fired by the code (trigger headinajar:event, event = its name), with the English beside each key."""
    write(f'data/headinajar/advancement/{name}.json', {
        'parent': parent,
        'criteria': {'done': {'trigger': 'headinajar:event', 'conditions': {'event': name}}},
        'display': {'icon': {'id': icon},
                    'title': {'translate': f'{A}{name}.title', 'fallback': EN[f'{A}{name}.title']},
                    'description': {'translate': f'{A}{name}.description', 'fallback': EN[f'{A}{name}.description']},
                    'frame': frame, 'show_toast': True, 'announce_to_chat': not hidden, 'hidden': hidden}})


# ---------------------------------------------------------------------------------------------------------------
# HERITAGE (2.7): the Scoop and the Drill's 3x3 head skip suspicious blocks; the Drill aimed at one, Telekinesis, the
# Bulwark and the Tractor Beam refuse. The Java side: heritage/Heritage, mecha/MechaArms, module/Telekinesis,
# mecha/Bulwark. (key, en, pt).
HERITAGE_LINES = [
    (M + 'heritage.skipped', 'Skipped %s suspicious blocks. Those are for a brush.',
     'Pulei %s blocos suspeitos. Isso é serviço de pincel, não de pá.'),
    (M + 'heritage.skipped_one', 'Skipped 1 suspicious block. That is for a brush.',
     'Pulei 1 bloco suspeito. Isso é serviço de pincel, não de pá.'),
    (R + 'heritage.find', 'That is a find. Brush it where it lies.',
     'Isso é um achado. Aqui jaz: pincele aqui mesmo.'),
    (R + 'heritage.evidence', 'That is evidence. Brush it where it lies.',
     'Isso é prova. Aqui jaz: pincele aqui mesmo.'),
    (M + 'heritage.held_up', 'Left the ground under a find. That is for a brush.',
     'Deixei o chão debaixo de um achado. Isso é serviço de pincel, não de pá.'),
    (R + 'heritage.holding', 'That is holding up a find. Brush the find first.',
     'Isso está segurando um achado. Primeiro o pincel, depois a pá.'),
]
HERITAGE_ARGS = {M + 'heritage.skipped': lambda i: [['9']]}


def _heritage(EN, PT, write):
    pass


# ---------------------------------------------------------------------------------------------------------------
# FOSSIL (2.8): heritage/FossilRecord (the find, the species, the spin), heritage/FossilSampleItem, the Centrifuge
# (block/LabMachines.Centrifuge), the Sequencer's read (the giant's memo), PrintCatalogue ("printer.fossil"),
# genetics/MirrorImages and entity/MirrorImage, GeneEffects (Big Boned), client/genes/DoubleVision. (key, en, pt).
_SITES = [('desert_well', 'Desert Well', 'Poço do Deserto'), ('desert_pyramid', 'Desert Pyramid', 'Pirâmide do Deserto'),
          ('trail_ruins', 'Trail Ruins', 'Ruínas da Trilha'), ('ocean_warm', 'Warm Ocean Ruins', 'Ruínas de Oceano Quente'),
          ('ocean_cold', 'Cold Ocean Ruins', 'Ruínas Oceânicas Frias')]
FOSSIL_LINES = [
    ('item.headinajar.fossilised_sample', 'Fossilised Sample', 'Amostra Fossilizada'),
    ('item.headinajar.fossilised_sample.unknown', 'Sample (Unknown). Estimated age: before the company.',
     'Amostra (Desconhecida). Idade estimada: anterior à empresa.'),
    ('item.headinajar.fossilised_sample.site', 'Found at: %s', 'Achada em: %s'),
    ('item.headinajar.fossilised_sample.how', 'Spin it in a Centrifuge to see what it was.',
     'Centrifugue para ver o que era.'),
] + [('site.headinajar.' + s, en, pt) for s, en, pt in _SITES] + [
    # the giant's memo names where it was found
    ('message.headinajar.fossil.found_in.desert_well', 'in a desert well', 'num poço do deserto'),
    ('message.headinajar.fossil.found_in.desert_pyramid', 'in a desert pyramid', 'numa pirâmide do deserto'),
    ('memo.headinajar.fossil', 'A sample has arrived from before the company. Its employer has not responded to our letters.',
     'Chegou uma amostra de antes da empresa. O empregador dela não respondeu às nossas cartas, nem com aviso de '
     'recebimento.'),
    ('memo.headinajar.big_boned', 'Big Boned. Found %s. HR does not know how it fitted.',
     'Ossatura Larga. Achado %s. O RH não sabe como coube.'),
    # refusals: the Body Printer with a fossil fraction, a syringe at a Fossilised Sample
    ('refusal.headinajar.printer.fossil', 'Fossils are for reading. We do not print the extinct.',
     'Fóssil é para ler. Não imprimimos extintos.'),
    ('refusal.headinajar.fossil.syringe', 'It gave blood a very long time ago.', 'Já doou sangue. No Cretáceo.'),
    # the Mirror Image (a decoy entity) and the Directory's "filed by you"
    ('entity.headinajar.mirror_image', 'Mirror Image', 'Imagem Espelhada'),
    ('gui.headinajar.directory.you', 'you', 'você'),
    (A + 'carbon_dated.title', 'Carbon Dated', 'Datado a Carbono'),
    (A + 'carbon_dated.description', 'Spin a Fossilised Sample in a Centrifuge', 'Centrifugue uma Amostra Fossilizada'),
]
FOSSIL_ARGS = {}

# The two genes the fossils give, appended to Gene (ordinals 89 and 90): (id, en name, pt name, en desc, pt desc,
# en cost, pt cost). Load 4: a host or a mecha only. Numbers from genetics/GeneNumbers.
FOSSIL_GENES = [
    ('big_boned', 'Big Boned', 'Ossatura Larga',
     '+4 health and 30% more knockback resistance. The giant’s gene, filed from a fossil.',
     '+4 de vida e 30% a mais de resistência à repulsão. Gene de gigante, registrado a partir de um fóssil.',
     'Cost: 10% slower. Doors are a problem: you duck.',
     'Custo: 10% mais lento. Porta é um problema: você se abaixa.'),
    ('mirror_image', 'Mirror Image', 'Imagem e Semelhança',
     'Active: two decoys appear beside you for 5 s and draw hostile mobs. A touch dispels a decoy. 12 s cooldown.',
     'Ativo: duas cópias suas atraem hostis por 5 s. Cada cópia some ao primeiro toque. Recarga de 12 s.',
     'Cost: when they go, you see double for a second.',
     'Custo: quando somem, você vê em dobro por um segundo.'),
]
FOSSIL_CARRIERS = {'giant': ('Giant', 'Gigante'), 'illusioner': ('Illusioner', 'Ilusionista')}

FOSSIL_JEI = {
    'headinajar:fossilised_sample': (
        'Brushing at a desert well or pyramid, trail ruins or ocean ruins gives a 1 in 15 chance of a sample '
        'alongside the find. A Centrifuge takes 12 s and 3,000 FE to extract a DNA Fraction of quality 30 to 50 from '
        'a local species. Only desert and trail ruins samples have a 1 in 20 chance of a sealed file. The Body '
        'Printer rejects fossil DNA.',
        'Ao pincelar em poços e pirâmides do deserto, ruínas da trilha ou ruínas oceânicas, há 1 chance em 15 de '
        'obter uma amostra junto ao achado. Em 12 s, a Centrífuga gasta 3.000 FE para extrair uma Fração de DNA de '
        'qualidade 30 a 50 de uma espécie local. Só amostras do deserto e das ruínas da trilha têm 1 chance em 20 de '
        'revelar uma ficha sigilosa. A Impressora de Corpos rejeita DNA fóssil.'),
    'headinajar:personnel_record': (
        'In trail ruins, brush suspicious gravel (1 in 20) or dig as a sniffer host (1 in 10). Brush the suspicious '
        'gravel at a branch yourself to double both chances. Press the office button twice and the kiosk button once '
        'to file up to three records. Use loose pages as you find them. After all twelve, sneak and use any page to '
        'reread the closing slip.',
        'Nas ruínas da trilha, pincele cascalho suspeito (1 em 20) ou cave no controle de um farejador (1 em 10). Pincele você mesmo o cascalho suspeito da filial para dobrar as duas chances. Aperte o botão duas vezes na filial e uma no quiosque para arquivar até três fichas. Use as folhas avulsas para arquivá-las. Após as doze, agache e use qualquer folha para reler o recibo.'),
}
JEI_CENTRIFUGE_MORE = (' In 12 s, a Fossilised Sample yields a fossil fraction and returns the empty bottle.',
                       ' Em 12 s, uma Amostra Fossilizada rende uma fração fóssil e devolve o frasco.')

FOSSIL_ENTRY = {
    'cat': 'research', 'id': 'fossil_record', 'sort': 23, 'icon': 'headinajar:fossilised_sample',
    'en': 'The Fossil Record', 'pt': 'O Registro Fóssil',
    'pages': [
        ('text',
         'Brush a suspicious block from a desert well or pyramid, trail ruins or ocean ruins: one time in 15 a '
         '$(item)Fossilised Sample$() pops out beside the find. A block placed by hand, or opened before this '
         'edition, gives none.',
         'Pincele um bloco suspeito de poço ou pirâmide do deserto, de ruínas da trilha ou oceânicas: uma vez em 15 '
         'uma $(item)Amostra Fossilizada$() salta ao lado do achado. Bloco posto à mão, ou aberto antes desta '
         'edição, não dá nenhuma.'),
        ('text',
         'A $(item)Centrifuge$() spins it in 12 s for 3,000 FE: a DNA Fraction of quality 30 to 50, and the vial '
         'back. What it was fits where it was found.',
         'A $(item)Centrífuga$() a gira em 12 s por 3.000 FE: uma Fração de DNA de qualidade 30 a 50, e o frasco '
         'de volta. O que era combina com onde foi achada.'),
        ('text',
         'Deserts: a husk, a camel or a rabbit.$(br)Warm ocean ruins: a sniffer, a turtle or a dolphin.$(br)Cold '
         'ones: a drowned, a cod or a squid.$(br)Trail ruins: a land creature your team has not sampled yet.',
         'Deserto: cascoso, camelo ou coelho.$(br)Ruína oceânica morna: farejador, tartaruga ou golfinho.$(br)Fria: '
         'afogado, bacalhau ou lula.$(br)Ruínas da trilha: um bicho de terra que a equipe ainda não colheu.'),
        ('text',
         'Only desert and trail fossils have a 1 in 20 secret. Deserts give a $(l)giant$(); from trail '
         'ruins an $(l)illusioner$(), or a $(l)zombie horse$() where none walk the world. Read it, and its '
         '[REDACTED] cell is filed.',
         'Só no deserto e nas ruínas da trilha, 1 em 20. Do deserto vem o $(l)gigante$(); das ruínas da '
         'trilha um $(l)ilusionista$(), ou um $(l)cavalo-zumbi$() onde nenhum anda no mundo. Leia, e a célula '
         '[SIGILOSO] é cadastrada.'),
        ('text',
         'Fossils are for reading: the Body Printer will not print the extinct.$(br2)$(item)Big Boned$() (the '
         "giant's, load 4): +4 health and 30% more knockback resistance; 10% slower, and you duck.",
         'Fóssil é para ler: a Impressora não imprime extintos.$(br2)$(item)Ossatura Larga$() (do gigante, carga '
         '4): +4 de vida e 30% a mais de resistência a empurrão; 10% mais lento, e você se abaixa.'),
        ('text',
         "$(item)Mirror Image$() (the illusioner's, load 4, active): two images of you for 5 s, which hostiles go "
         'for; 12 s cooldown; you see double after. Load 4 fits a host or a Gene Port.',
         '$(item)Imagem e Semelhança$() (do ilusionista, carga 4, ativo): duas imagens suas por 5 s, que os hostis '
         'atacam; recarga de 12 s; depois, visão dupla. Carga 4: hospedeiro ou Porta Genética.'),
    ],
    'note': ('Its employer has not responded to our letters.', 'O empregador não respondeu às nossas cartas.'),
}


def early(EN, PT):
    """Before gen_p16 and gen_p27 list who carries which gene (read from Gene.java): the fossil genes' names, lines and
    carriers. Called by gen_data.py right after gen_p39_dna.early."""
    import gen_p16_repairs3
    from gen_p43_moments import OURS
    gen_p16_repairs3.CREATURES.update(FOSSIL_CARRIERS)
    for gene, en_name, pt_name, en_desc, pt_desc, en_cost, pt_cost in FOSSIL_GENES:
        key = f'gene.headinajar.{gene}'
        assert key not in EN, key
        EN[key], PT[key] = en_name, pt_name
        EN[key + '.desc'], PT[key + '.desc'] = en_desc, pt_desc
        EN[key + '.cost'], PT[key + '.cost'] = en_cost, pt_cost
        OURS.update([key, key + '.desc', key + '.cost'])


def _fossil(EN, PT, write, shaped):
    write('assets/headinajar/models/item/fossilised_sample.json',
          {'parent': 'minecraft:item/generated', 'textures': {'layer0': 'headinajar:item/fossilised_sample'}})
    advancement(EN, write, 'carbon_dated', 'headinajar:out_for_blood', 'headinajar:fossilised_sample')
    import gen_p27_handbook_b as hb
    hb.JEI_INFO.update(FOSSIL_JEI)
    EN['jei.headinajar.centrifuge'] += JEI_CENTRIFUGE_MORE[0]
    PT['jei.headinajar.centrifuge'] += JEI_CENTRIFUGE_MORE[1]
    have = {(e['cat'], e['id']) for e in hb.ENTRIES}
    assert ('research', 'fossil_record') not in have
    hb.ENTRIES.append(FOSSIL_ENTRY)
    # the Gene Departments page counted the genes when there were eighty-nine (the two from fossils are in their entry)
    dept = next(e for e in hb.ENTRIES if (e['cat'], e['id']) == ('research', 'departments'))
    intro = dept['pages'][0]
    old = ('forty new ones, eighty-nine in all', 'quarenta novos, oitenta e nove ao todo')
    new = ('forty new ones, ninety-one in all', 'quarenta novos, noventa e um ao todo')
    assert old[0] in intro[1] and old[1] in intro[2], intro
    dept['pages'][0] = (intro[0], intro[1].replace(old[0], new[0]), intro[2].replace(old[1], new[1]))


# ---------------------------------------------------------------------------------------------------------------
# TENANTS (2.9): heritage/PreviousTenants (the finds, reading, the per-player record), heritage/FragmentItem,
# host/SnifferHost (the dig in a trail ruin). The appendix is a category of its own; its fragment pages are locked
# behind twelve hidden advancements with no display (they never show on the advancement screen), so each reader's
# handbook grows with what they have read. The printed edition cannot grow: it has the appendix's two open pages.
TENANT_FRAGMENTS = [
    ('Welcome to Noggin & Sons. Please keep your head.',
     'Bem-vindo à Noggin & Sons. Por favor, mantenha sua cabeça.'),
    ('Head Office has opened. For now it is one head, in one office. Growth is expected.',
     'A Sede foi inaugurada. Por enquanto, é uma cabeça numa sala. Esperamos crescer.'),
    ('Staff are reminded that the jars are not for pickling.',
     'Lembramos aos funcionários que os potes não são para conserva. Nem para deixar a cabeça de molho.'),
    ('The founder has stepped back from day-to-day management. He has kept his head. It is on the third shelf, and '
     'still takes calls.',
     'O fundador se afastou da gestão do dia a dia. Manteve a cabeça. Está na terceira prateleira e ainda atende o '
     'telefone.'),
    ('The new chair has been delayed. Staff may keep their heads until further notice.',
     'A nova cadeira atrasou. Os funcionários podem manter a cabeça até segunda ordem.'),
    ('The new chair has arrived. This is further notice.',
     'A nova cadeira chegou. Esta é a segunda ordem.'),
    ('The Board has voted to dissolve the Board. Carried 5 to 4.',
     'O Conselho votou pela dissolução do Conselho. Aprovado por 5 a 4.'),
    ('Payroll has been simplified. Staff without bodies will be paid half. Staff without heads will not be told.',
     'A folha de pagamento foi simplificada. Quem não tem corpo recebe metade. Quem não tem cabeça não vai ficar '
     'sabendo.'),
    ('Before we had a staff register, DORIS gave No. 0000 to a sniffer egg. Probation starts at hatching.',
     'Antes de haver um registro de pessoal, DORIS deu o nº 0000 a um ovo de farejador. O período de experiência começa ao nascer.'),
    ('A successor system has been ordered. It is called DOLORES. DORIS has been asked to train it.',
     'Um sistema sucessor foi encomendado. Chama-se DOLORES. Pediram à DORIS que a treinasse.'),
    ('The receivers have arrived. They have asked to see the books, and the bodies. Only one of these is in order.',
     'Os liquidantes chegaram. Pediram para ver os livros e os corpos. Só um dos dois está em ordem.'),
    ('DORIS has been replaced. DORIS was not consulted.', 'DORIS foi substituída. DORIS não foi consultada.'),
]
# The liquidators speak separately from DORIS and from the optional DOLORES memos.
TENANTS_RETURN = (
    'When the branches closed, we sent Dr. Cornelius Noggin’s head from shelf three to the Returns Kiosk. '
    'He signed for himself. His body is still outstanding.',
    'Ao fechar as filiais, enviamos a cabeça do Dr. Cornelius Noggin da terceira prateleira ao Quiosque de Devoluções. '
    'Ele mesmo assinou o recibo. O corpo ainda está pendente.')
TENANTS_TRANSFER = (
    'The books balanced. The bodies did not. The new firm kept the name, the chair and DOLORES. '
    'DORIS filed the records in the trail ruins.',
    'Os livros batiam. Os corpos, não. A nova firma ficou com o nome, a cadeira e a DOLORES. '
    'DORIS arquivou as fichas nas ruínas da trilha.')
TENANTS_LINES = [
    ('item.headinajar.personnel_record', 'Personnel Record (Fragment)', 'Ficha Funcional (Fragmento)'),
    ('item.headinajar.personnel_record.numbered', 'Personnel Record (Fragment %s)', 'Ficha Funcional (Fragmento %s)'),
    ('item.headinajar.personnel_record.from', 'Noggin & Sons (Holdings) Ltd., in liquidation',
     'Noggin & Sons (Holdings) Ltda., em liquidação'),
    ('item.headinajar.personnel_record.how', 'Use to file. After all 12, sneak and use to reread the closing slip.',
     'Use para arquivar. Após os 12 fragmentos, use agachado para reler o recibo.'),
    ('item.headinajar.personnel_record.blank', 'This page is blank.', 'Esta página está em branco.'),
    ('doris.headinajar.from', '[Record] DORIS:', '[Registro] DORIS:'),
    ('doris.headinajar.fragment', 'Fragment %s: %s', 'Fragmento %s: %s'),
    ('doris.headinajar.receivers', '[Receivers’ slip]', '[Recibo dos liquidantes]'),
    ('doris.headinajar.return', *TENANTS_RETURN),
    ('doris.headinajar.transfer', *TENANTS_TRANSFER),
] + [(f'doris.headinajar.fragment.{n}', en, pt) for n, (en, pt) in enumerate(TENANT_FRAGMENTS, 1)] + [
    ('message.headinajar.fragment.filed', 'Filed: Fragment %s. %s of %s on record.', 'Arquivado: Fragmento %s. %s de %s no acervo.'),
    ('message.headinajar.fragment.duplicate', 'Fragment %s is on file. Pass it to a colleague.',
     'Fragmento %s já arquivado. Passe a um colega.'),
    ('refusal.headinajar.fragment.blank', 'This record is blank. Archives has filed it anyway.',
     'Esta ficha está em branco. O Arquivo arquivou mesmo assim.'),
    ('memo.headinajar.doris_first', 'I inherited this archive. Please file it under Not Our Problem.',
     'Herdei este arquivo. Favor arquivar em Não É Problema Nosso.'),
    ('memo.headinajar.doris_file', 'I have read DORIS\'s file. I would like it noted that I am nothing like DORIS.',
     'Li a ficha da DORIS. Gostaria que constasse em ata que não tenho nada a ver com a DORIS.'),
    (A + 'prior_art.title', 'Prior Art', 'Arte Rupestre'),
    (A + 'prior_art.description', 'Find a Personnel Record in trail ruins, read one or answer a branch call',
     'Ache uma Ficha Funcional nas ruínas da trilha, leia uma ou atenda uma ligação na filial'),
    (A + 'company_history.title', 'Company History', 'Arquivo Morto'),
    (A + 'company_history.description', 'Read all twelve fragments of DORIS\'s records',
     'Leia os doze fragmentos dos registros da DORIS'),
]
TENANTS_ARGS = {
    M + 'fragment.filed': lambda i: [['12', '12', '12']],
    M + 'fragment.duplicate': lambda i: [['12']],
}

# The category's name heads its page (about 100 px there): the appendix's full title, too wide for it, opens its text.
TENANTS_CATEGORY = ('appendix', 11, 'headinajar:personnel_record', 'Company History',
                    'Appendix: A Short History of the Company. Records from before the company, as they turn up. '
                    'Not our problem.',
                    'História da Empresa',
                    'Apêndice: Uma Breve História da Empresa. Registros de antes da empresa, conforme aparecem. '
                    'Não é problema nosso.')
TENANTS_ENTRY = {
    'cat': 'appendix', 'id': 'history', 'sort': 0, 'icon': 'headinajar:personnel_record',
    'en': 'Noggin & Sons', 'pt': 'Noggin & Sons',
    'pages': [
        ('text',
         'The records of $(l)Noggin & Sons (Holdings) Ltd., in liquidation$(), the firm here before us, kept by '
         '$(l)DORIS$(), the system before DOLORES. They are filed below as they turn up. Head Office accepts no '
         'liability for them.',
         'Os registros da $(l)Noggin & Sons (Holdings) Ltda., em liquidação$(), a firma de antes, mantidos pela '
         '$(l)DORIS$(), o sistema antes da DOLORES. Arquivados abaixo conforme aparecem. A Sede não responde por '
         'eles.'),
        ('text',
         '$(l)Trail ruins$(). Brush, 1 in 20. Sniffer host dig, 1 in 10. Brush suspicious gravel at a branch to double your odds. '
         'Use a $(item)Personnel Record$() to file it. There are '
         'twelve. A printed handbook cannot grow: keep the paper.',
         '$(l)Ruínas da trilha$(). Pincel, 1 em 20. Cavar como farejador, 1 em 10. Escove o cascalho suspeito '
         'da filial para dobrar suas chances. Use a $(item)Ficha Funcional$() para arquivar. '
         'São doze. Manual impresso não cresce: guarde o papel.'),
    ] + [('form', (f'Fragment {n}', f'Fragmento {n}'), en, pt) for n, (en, pt) in enumerate(TENANT_FRAGMENTS, 1)] + [
        ('form', ('Receivers’ slip', 'Liquidação'), *TENANTS_RETURN),
        ('form', ('Transfer', 'Transferência'), *TENANTS_TRANSFER),
    ],
    # Fragment 12 can turn up first. Only a complete file unlocks the receivers and DOLORES's response.
    'locks': {**{n + 1: f'headinajar:fragment_{n}' for n in range(1, len(TENANT_FRAGMENTS) + 1)},
              **{len(TENANT_FRAGMENTS) + n: 'headinajar:company_history' for n in (2, 3)}},
    'note': ('DOLORES: I am nothing like DORIS.', 'DOLORES: Não tenho nada a ver com a DORIS.'),
}


def _tenants(EN, PT, write, shaped):
    write('assets/headinajar/models/item/personnel_record.json',
          {'parent': 'minecraft:item/generated', 'textures': {'layer0': 'headinajar:item/personnel_record'}})
    advancement(EN, write, 'prior_art', 'headinajar:branch', 'headinajar:personnel_record')
    advancement(EN, write, 'company_history', 'headinajar:prior_art', 'headinajar:personnel_record', frame='goal')
    # one advancement per fragment, with no display: never on the advancement screen, but sent to its reader's game,
    # where the handbook reads it to unlock the fragment's page
    for n in range(1, len(TENANT_FRAGMENTS) + 1):
        write(f'data/headinajar/advancement/fragment_{n}.json',
              {'criteria': {'done': {'trigger': 'headinajar:event', 'conditions': {'event': f'fragment_{n}'}}}})
    import gen_p27_handbook_b as hb
    assert all(c[0] != TENANTS_CATEGORY[0] for c in hb.CATEGORIES)
    hb.CATEGORIES.append(TENANTS_CATEGORY)
    hb.ENTRIES.append(TENANTS_ENTRY)
    # the written edition grows by the two open pages of the appendix and the Fossil Record's four
    import gen_p39_dna as D
    D.WRITTEN_PAGES = max(D.WRITTEN_PAGES, 250)
    D._raise_written_cap()


# ---------------------------------------------------------------------------------------------------------------
# PICTO (2.10): Pictogram Filing. The Java side: heritage/Pictograms (the sherd on a Drop-Off, Sorting by category),
# heritage/PictoNet (what clients draw), client/PictogramClient. A sherd's category is the data map
# headinajar:pictogram (sherd -> category); a category's contents are the item tag headinajar:pictogram/<category>, so
# a pack extends either. Burn, Heart and Friend also take what the game itself lists (anything that burns in a
# furnace, anything edible, any staff wage); Plenty names nothing and takes everything else.

# (category, vanilla sherd, en name, pt name, en takes, pt takes). The names are the sherds' own pictures, as vanilla's
# languages call them.
PICTO_CATEGORIES = [
    ('miner', 'miner', 'Miner', 'Picareta', 'ores, raw metal, coal and stone', 'minério, metal bruto, carvão e pedra'),
    ('sheaf', 'sheaf', 'Sheaf', 'Trigo', 'crops and seeds', 'colheita e semente'),
    ('shelter', 'shelter', 'Shelter', 'Árvore', 'logs, planks and saplings', 'tronco, tábua e muda'),
    ('snort', 'snort', 'Snort', 'Farejador', 'flowers, ancient seeds and other plants', 'flores, sementes antigas e outras plantas'),
    ('skull', 'skull', 'Skull', 'Caveira', 'mob drops', 'itens deixados por criaturas'),
    ('danger', 'danger', 'Danger', 'Creeper', 'gunpowder, TNT and fire charges', 'pólvora, TNT e cargas de fogo'),
    ('archer', 'archer', 'Archer', 'Arco', 'bows, crossbows and arrows', 'arcos, bestas e flechas'),
    ('blade', 'blade', 'Blade', 'Espada', 'swords and axes', 'espadas e machados'),
    ('scrape', 'scrape', 'Scrape', 'Machado', 'pickaxes, shovels, hoes, shears and brushes', 'picaretas, pás, enxadas, tesouras e pincéis'),
    ('arms_up', 'arms_up', 'Arms Up', 'Figura', 'armour', 'armadura'),
    ('brewer', 'brewer', 'Brewer', 'Poção', 'potions and what goes in them', 'poções e o que vai nelas'),
    ('burn', 'burn', 'Burn', 'Fogo', 'anything that burns in a furnace', 'tudo que queima na fornalha'),
    ('heart', 'heart', 'Heart', 'Coração', 'food', 'comida'),
    ('heartbreak', 'heartbreak', 'Heartbreak', 'Coração Partido', 'food nobody wants', 'comida que ninguém quer'),
    ('angler', 'angler', 'Angler', 'Pesca', 'fish', 'peixe'),
    ('prize', 'prize', 'Prize', 'Joia', 'gems and gold', 'gemas e ouro'),
    ('explorer', 'explorer', 'Explorer', 'Mapa', 'maps, compasses and clocks', 'mapas, bússolas e relógios'),
    ('flow', 'flow', 'Flow', 'Fluxo', 'buckets, full or empty', 'baldes, cheios ou vazios'),
    ('guster', 'guster', 'Guster', 'Vórtice', 'wind charges and breeze rods', 'projéteis de vento e varas de vórtice'),
    ('howl', 'howl', 'Howl', 'Lobo', 'bones and meat, for the pets', 'osso e carne, para os bichos'),
    ('friend', 'friend', 'Friend', 'Amigo', 'the payroll: anything staff are paid in', 'a folha: tudo com que a equipe é paga'),
    ('mourner', 'mourner', 'Mourner', 'Lamentador', "the company's paperwork", 'a papelada da empresa'),
    ('plenty', 'plenty', 'Plenty', 'Baú', 'everything else', 'todo o resto'),
]

# what each category takes by name (an item id, or '#tag'); 'c:' tags are optional (absent in a game without them)
PICTO_TAGS = {
    'miner': ['#minecraft:coal_ores', '#minecraft:iron_ores', '#minecraft:copper_ores', '#minecraft:gold_ores',
              '#minecraft:redstone_ores', '#minecraft:lapis_ores', '#minecraft:diamond_ores', '#minecraft:emerald_ores',
              '#minecraft:stone_crafting_materials', '#minecraft:stone_tool_materials', 'minecraft:coal', 'minecraft:raw_iron',
              'minecraft:raw_copper', 'minecraft:raw_gold', 'minecraft:stone', 'minecraft:deepslate', 'minecraft:granite',
              'minecraft:diorite', 'minecraft:andesite', 'minecraft:tuff', 'minecraft:calcite', 'minecraft:nether_quartz_ore',
              'minecraft:nether_gold_ore', 'minecraft:ancient_debris', 'minecraft:flint', 'minecraft:redstone',
              '#c:ores', '#c:raw_materials'],
    'sheaf': ['minecraft:wheat', 'minecraft:wheat_seeds', 'minecraft:carrot', 'minecraft:potato', 'minecraft:beetroot',
              'minecraft:beetroot_seeds', 'minecraft:melon_slice', 'minecraft:melon_seeds', 'minecraft:pumpkin',
              'minecraft:pumpkin_seeds', 'minecraft:sugar_cane', 'minecraft:cocoa_beans', 'minecraft:bamboo', 'minecraft:hay_block',
              '#c:crops', '#c:seeds'],
    'shelter': ['#minecraft:logs', '#minecraft:planks', '#minecraft:saplings', 'minecraft:stick'],
    'snort': ['#minecraft:flowers', 'minecraft:torchflower_seeds', 'minecraft:pitcher_pod', '#minecraft:leaves', 'minecraft:short_grass',
              'minecraft:tall_grass', 'minecraft:fern', 'minecraft:large_fern', 'minecraft:vine', 'minecraft:lily_pad',
              'minecraft:moss_block', 'minecraft:moss_carpet', 'minecraft:dead_bush', 'minecraft:cactus', 'minecraft:kelp',
              'minecraft:seagrass', 'minecraft:sea_pickle', 'minecraft:glow_lichen', 'minecraft:hanging_roots', 'minecraft:big_dripleaf',
              'minecraft:small_dripleaf', 'minecraft:spore_blossom'],
    'skull': ['minecraft:bone', 'minecraft:bone_meal', 'minecraft:rotten_flesh', 'minecraft:string', 'minecraft:spider_eye',
              'minecraft:slime_ball', 'minecraft:ender_pearl', 'minecraft:blaze_rod', 'minecraft:ghast_tear', 'minecraft:phantom_membrane',
              'minecraft:leather', 'minecraft:feather', 'minecraft:ink_sac', 'minecraft:glow_ink_sac', 'minecraft:prismarine_shard',
              'minecraft:prismarine_crystals', 'minecraft:rabbit_hide', 'minecraft:rabbit_foot', 'minecraft:shulker_shell',
              'minecraft:nautilus_shell', 'minecraft:turtle_scute', 'minecraft:armadillo_scute', 'minecraft:skeleton_skull',
              'minecraft:wither_skeleton_skull', 'minecraft:zombie_head', 'minecraft:creeper_head', 'minecraft:piglin_head'],
    'danger': ['minecraft:gunpowder', 'minecraft:tnt', 'minecraft:fire_charge', 'minecraft:tnt_minecart'],
    'archer': ['minecraft:bow', 'minecraft:crossbow', '#minecraft:arrows'],
    'blade': ['#minecraft:swords', '#minecraft:axes', 'minecraft:mace', 'minecraft:trident'],
    'scrape': ['#minecraft:pickaxes', '#minecraft:shovels', '#minecraft:hoes', 'minecraft:shears', 'minecraft:brush',
               'minecraft:flint_and_steel'],
    'arms_up': ['#minecraft:head_armor', '#minecraft:chest_armor', '#minecraft:leg_armor', '#minecraft:foot_armor', 'minecraft:shield',
                'minecraft:wolf_armor', 'minecraft:leather_horse_armor', 'minecraft:iron_horse_armor', 'minecraft:golden_horse_armor',
                'minecraft:diamond_horse_armor'],
    'brewer': ['minecraft:potion', 'minecraft:splash_potion', 'minecraft:lingering_potion', 'minecraft:glass_bottle',
               'minecraft:nether_wart', 'minecraft:blaze_powder', 'minecraft:fermented_spider_eye', 'minecraft:sugar',
               'minecraft:glistering_melon_slice', 'minecraft:magma_cream', 'minecraft:glowstone_dust', 'minecraft:dragon_breath',
               'minecraft:brewing_stand'],
    'burn': ['minecraft:coal', 'minecraft:charcoal', 'minecraft:coal_block', 'minecraft:lava_bucket', 'minecraft:blaze_rod'],
    'heart': [],
    'heartbreak': ['minecraft:rotten_flesh', 'minecraft:poisonous_potato', 'minecraft:spider_eye', 'minecraft:pufferfish',
                   'minecraft:suspicious_stew', 'minecraft:chorus_fruit'],
    'angler': ['#minecraft:fishes', 'minecraft:fishing_rod'],
    'prize': ['minecraft:diamond', 'minecraft:emerald', 'minecraft:gold_ingot', 'minecraft:gold_nugget', 'minecraft:lapis_lazuli',
              'minecraft:amethyst_shard', 'minecraft:netherite_ingot', 'minecraft:netherite_scrap', 'minecraft:nether_star',
              'minecraft:heart_of_the_sea', '#c:gems'],
    'explorer': ['minecraft:map', 'minecraft:filled_map', 'minecraft:compass', 'minecraft:recovery_compass', 'minecraft:clock',
                 'minecraft:spyglass'],
    'flow': ['minecraft:bucket', 'minecraft:water_bucket', 'minecraft:lava_bucket', 'minecraft:milk_bucket', 'minecraft:powder_snow_bucket',
             'minecraft:axolotl_bucket', 'minecraft:cod_bucket', 'minecraft:salmon_bucket', 'minecraft:pufferfish_bucket',
             'minecraft:tropical_fish_bucket', 'minecraft:tadpole_bucket', '#c:buckets'],
    'guster': ['minecraft:wind_charge', 'minecraft:breeze_rod'],
    'howl': ['minecraft:bone', '#minecraft:meat', '#minecraft:wolf_food', '#minecraft:cat_food'],
    'friend': [],
    'mourner': ['headinajar:condolence_card', 'headinajar:separation_notice', 'headinajar:performance_review'],
    'plenty': [],
}

PICTO_LINES = [
    (R + 'pictogram.one', 'One pictogram a container. Take the old one off first.',
     'Um pictograma por contêiner. Arranque o velho primeiro.'),
    (R + 'pictogram.unmarked', 'Pictograms go on marked Drop-Offs. Mark it with the Clipboard first.',
     'Pictograma vai em Entrega marcada. Marque com a Prancheta antes.'),
    (R + 'pictogram.brick', 'A brick is not a pictogram. It is a brick.',
     'Tijolo não é pictograma. É só mais um tijolo no muro.'),
    (R + 'pictogram.not_yours', "That container isn't yours to label. Ask its owner.",
     'Você não pode etiquetar esse contêiner. Fale com o dono.'),
    (M + 'pictogram.on', 'Filed under %s: %s.', 'Arquivado em %s: %s.'),
    (M + 'pictogram.off', 'Pictogram taken down. The container is illiterate again.',
     'Pictograma retirado. O contêiner voltou a ser analfabeto.'),
    ('memo.headinajar.pictograms',
     'The filing system now uses pictures. Staff who cannot read are delighted. Staff who can read are not consulted.',
     'O arquivo agora é por figurinhas. Quem não sabe ler adorou. Quem sabe ler não foi consultado.'),
    (A + 'hieroglyphics.title', 'Hieroglyphics', 'Hieróglifos'),
    (A + 'hieroglyphics.description', 'Have a zombie sort an item into a pictogram Drop-Off',
     'Faça um zumbi arquivar um item numa Entrega com pictograma'),
] + [(f'pictogram.headinajar.{c}', en, pt) for c, _s, en, pt, _te, _tp in PICTO_CATEGORIES] \
  + [(f'pictogram.headinajar.{c}.takes', te, tp) for c, _s, _en, _pt, te, tp in PICTO_CATEGORIES]
PICTO_ARGS = {
    M + 'pictogram.on': lambda i: [[(en, pt)[i], (te, tp)[i]] for _c, _s, en, pt, te, tp in PICTO_CATEGORIES],
}


def _picto(EN, PT, write, shaped):
    # the data map: each sherd's category
    write('data/headinajar/data_maps/item/pictogram.json', {
        'values': {f'minecraft:{s}_pottery_sherd': {'category': c} for c, s, *_rest in PICTO_CATEGORIES}})
    # each category's contents, a tag a pack can add to
    for c, *_rest in PICTO_CATEGORIES:
        values = [{'id': v, 'required': False} if v.startswith('#c:') else v for v in PICTO_TAGS[c]]
        write(f'data/headinajar/tags/item/pictogram/{c}.json', {'values': values})
    advancement(EN, write, 'hieroglyphics', 'headinajar:in_writing', 'minecraft:skull_pottery_sherd')


# ---------------------------------------------------------------------------------------------------------------
# HATCH (2.11): heritage/Hatchery, Staff No. 0000 (staff/StaffFile.ZERO), the Body Printer's sniffer line.
HATCH_LINES = [
    ('lore.headinajar.excavated', 'Excavated. Provenance: before records began.',
     'Escavado. Procedência: do tempo em que nem o RH existia.'),
    (S + 'history.before_records', 'Joined: before records began. Previous employer: unknown.',
     'Admissão: antes dos registros. Empregador anterior: desconhecido.'),
    (S + 'history.hatched', 'Hatched on site, day %s.', 'Saiu do ovo no local de trabalho no dia %s.'),
    (S + 'history.graduated', 'Work Experience complete, day %s. Joined as an Associate.',
     'Fim do Jovem Aprendiz, dia %s. Efetivado como Associado.'),
    ('jade.headinajar.staff.work_experience', 'No. %s · %s · Work Experience', 'Nº %s · %s · Jovem Aprendiz'),
    ('screen.headinajar.file.joined_before', 'Before records began', 'Antes dos registros'),
    ('memo.headinajar.staff_zero',
     'Staff No. 0000 has been entered in the register. HR did not issue this number. HR would like to know who did.',
     'O funcionário Nº 0000 entrou no cadastro. O RH não emitiu este número e gostaria de saber quem foi o engraçadinho.'),
    (S + 'zero_gone', 'There was only ever one.', 'Só houve um. O número foi junto.'),
    (R + 'printer.antique', 'We don\'t print antiques. Hatch a sniffer egg.', 'Não imprimimos antiguidades. Choque um ovo de farejador.'),
    (A + 'before_records_began.title', 'Before Records Began', 'Antes dos Registros'),
    (A + 'before_records_began.description', 'Hatch an excavated sniffer egg on a site of yours',
     'Choque um ovo de farejador escavado num local seu'),
]
HATCH_ARGS = {}


def _hatch(EN, PT, write, shaped):
    advancement(EN, write, 'before_records_began', 'headinajar:staff_number', 'minecraft:sniffer_egg')


# ---------------------------------------------------------------------------------------------------------------
# DRESSING (2.12): Desk Dressing, one family with one cap (+5 a dawn; penalties in full). The Java side:
# staff/DeskDressing (the rule, the rows, the brush, the buttonhole, the shattered photo), joined at block/DeskJobs.dawn
# (a plinth head), staff/work/Shifts.dawn (a site's staff), block/TimeClockBlockEntity (the night's eyeblossom and
# fireflies), block/JarredHeadBlock (the brush), host/HostInteractions (the brush on bodies), staff/Promotion (the
# flower goes up with the confetti), Memos.EYEBLOSSOM, client/staff/StaffLayer (the buttonhole on the badge).
# (key, en, pt).
D = M + 'dressing.'
DRESSING_LINES = [
    # a dawn's line (one a dawn, over the head or the worker): the penalties, the cap, the bonuses with words
    (D + 'heartbreak', 'Someone keeps a picture of their ex on the desk.',
     'Alguém deixa a foto do ex em cima da mesa.'),
    (D + 'watched', 'It looked at me all night.', 'Ela me encarou a noite inteira.'),
    (D + 'dead', 'Facilities has been informed.', 'O setor de Instalações foi avisado.'),
    (D + 'smells', 'It smells of eggs.', 'Cheira a ovo.'),
    (D + 'capped', 'Decor is capped at +5. The rest is just furniture.',
     'Decoração tem teto de +5. O resto é só mobília.'),
    (D + 'home', 'It smells of home.', 'Cheira a lar, doce lar.'),
    (D + 'befitting', 'Befitting.', 'À altura do cargo.'),
    (D + 'fireflies', 'The night shift likes the fireflies. It is the only thing it likes.',
     'O turno da noite gosta dos vaga-lumes. É a única coisa de que ele gosta.'),
    (D + 'ancient', 'An ancient specimen.', 'Um espécime ancestral.'),
    # the brush
    (D + 'dusted', 'Dusted. It appreciates the attention.', 'Espanado. Ele agradece a atenção.'),
    (D + 'dusted_trophy', 'Dusted. Trophies appreciate nothing.', 'Espanado. Troféu não agradece nada.'),
    (D + 'groomed', 'Groomed. It still rots.', 'Escovado. Continua apodrecendo.'),
    (D + 'machine', 'Brushing is not repair. It does count as care.', 'Escovar não é conserto. Mas conta como carinho.'),
    (D + 'tidied', 'The deceased has been tidied.', 'O de cujus foi devidamente penteado.'),
    (R + 'dressing.dusted_today', 'Already dusted today. Any more would be polishing.',
     'Já foi espanado hoje. Mais que isso é puxa-saquismo.'),
    # the buttonhole
    (D + 'buttonhole', 'Buttonhole for %1$s: %2$s. It has been told it looks nice.',
     '%1$s está com %2$s na lapela. Disseram que ficou bonito.'),
    (R + 'dressing.flower_today', 'It has a flower today.', 'Já está de flor na lapela hoje.'),
    (R + 'dressing.not_a_lead', 'Buttonholes are for Team Leads. %s has been told to aspire.',
     'Flor na lapela é coisa de Líder de Equipe. %s que sonhe alto.'),
    # the shattered photo: over the head, and the breaker's action bar
    ('desk.headinajar.dressing.shattered', 'Someone broke %1$s\'s photo. %1$s has noticed. %1$s will remember.',
     'Alguém quebrou a foto de %1$s. %1$s viu. %1$s não esquece.'),
    (D + 'shattered', 'Someone broke %s\'s photo.', 'Alguém quebrou o porta-retratos de %s.'),
    # the eyeblossom's memo (the first time a plant watches the reader's staff through a night)
    ('memo.headinajar.eyeblossom', 'A plant is supervising your staff. They work faster and like it less. This is management.',
     'Uma planta está supervisionando sua equipe. Trabalham mais rápido e gostam menos. Isso é gestão à vista.'),
    (A + 'family_values.title', 'Family Values', 'Porta-Retrato de Família'),
    (A + 'family_values.description', 'Give a head a family photo', 'Dê a uma cabeça uma foto de família'),
    (A + 'green_fingers.title', 'Green Fingers', 'Dedo Verde'),
    (A + 'green_fingers.description', 'Cheer a head up with a potted torchflower',
     'Anime uma cabeça com uma flor-tocha num vaso'),
]
# the widest arguments: the widest given name of each language's pool (found in _dressing) and the longest small flower
_WIDEST = ['', '']
_NAME = lambda i: _WIDEST[i]
DRESSING_ARGS = {
    D + 'buttonhole': lambda i: [[_NAME(i), ('Lily of the Valley', 'Lírio-do-vale')[i]]],
    R + 'dressing.not_a_lead': lambda i: [[_NAME(i)]],
    D + 'shattered': lambda i: [[_NAME(i)]],
}
# an over-the-head line wraps at 120 px into at most 4 lines (client/HeadSpeech): kept well inside
SPEECH_PX = 400


def _dressing(EN, PT, write, shaped):
    from gen_p44_supplier import opt
    from gen_p27_clarity import width, fill
    for i, table in enumerate((EN, PT)):
        _WIDEST[i] = max((table[f'{S}name.{n}'] for n in range(16)), key=width)
    # the rows by block id: the vanilla ones always; the supplier's as optional entries, so empty without it
    write('data/headinajar/tags/block/dressing/ancient.json', {'values': ['minecraft:potted_torchflower']})
    write('data/headinajar/tags/block/dressing/dead.json', {'values': ['minecraft:potted_dead_bush']})
    write('data/headinajar/tags/block/dressing/watching.json', {'values': [opt('potted_open_eyeblossom')]})
    write('data/headinajar/tags/block/dressing/fireflies.json', {'values': [opt('firefly_bush')]})
    write('data/headinajar/tags/block/dressing/befitting.json', {'values': [opt(b) for b in (
        'polished_cinnabar', 'cinnabar_bricks', 'chiseled_cinnabar')]})
    write('data/headinajar/tags/block/dressing/smells.json', {'values': [opt('sulfur'), opt('potent_sulfur')]})
    write('data/headinajar/tags/entity_type/dressing/smells_of_home.json', {'values': [opt('sulfur_cube')]})
    advancement(EN, write, 'family_values', 'headinajar:pay_grade', 'minecraft:decorated_pot')
    advancement(EN, write, 'green_fingers', 'headinajar:pay_grade', 'minecraft:torchflower')
    # the shattered photo's line over the head, with the widest given name
    for i, table in enumerate((EN, PT)):
        line = fill(table['desk.headinajar.dressing.shattered'], [_NAME(i)])
        assert width(line) <= SPEECH_PX, ('desk.headinajar.dressing.shattered', width(line), line)


# ---------------------------------------------------------------------------------------------------------------
# FIXES: the 0.8.1 leftovers.
FIXES_LINES = []
FIXES_ARGS = {}


def _fixes(EN, PT, write):
    pass


# ---------------------------------------------------------------------------------------------------------------
def run(EN, PT, write, shaped):
    from gen_p43_moments import OURS
    lines = HERITAGE_LINES + FOSSIL_LINES + TENANTS_LINES + PICTO_LINES + HATCH_LINES + DRESSING_LINES + FIXES_LINES
    keys = [k for k, _e, _p in lines]
    assert len(keys) == len(set(keys)), sorted(k for k in keys if keys.count(k) > 1)
    taken = [key for key in keys if key in EN]
    assert not taken, f'already in the language files: {taken}'
    for key, en, pt in lines:
        EN[key], PT[key] = en, pt
    OURS.update(keys)
    _heritage(EN, PT, write)
    _fossil(EN, PT, write, shaped)
    _tenants(EN, PT, write, shaped)
    _picto(EN, PT, write, shaped)
    _hatch(EN, PT, write, shaped)
    _dressing(EN, PT, write, shaped)
    _fixes(EN, PT, write)
    import gen_p39_dna as D
    saved = D.ACTION_BAR_ARGS
    D.ACTION_BAR_ARGS = {**HERITAGE_ARGS, **FOSSIL_ARGS, **TENANTS_ARGS, **PICTO_ARGS, **HATCH_ARGS, **DRESSING_ARGS, **FIXES_ARGS}
    try:
        D._check_action_bar(EN, PT, keys)
    finally:
        D.ACTION_BAR_ARGS = saved
