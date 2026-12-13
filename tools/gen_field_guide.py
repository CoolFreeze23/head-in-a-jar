"""Vanilla advancement guide. Preserve old IDs and progress, put optional careers on their own tabs."""
import json
from pathlib import Path

NS = 'headinajar:'
TREE = 'data/headinajar/advancement/'

# The first screen is a short route to the tray. Other tabs open on the tools that start a career.
PARENTS = {
    'saline': 'packing_list',
    'forwarding_address': 'prior_art',
    'jar_life': 'first_module head_carried hosted reattached',
    'first_module': 'armed',
    'armed': 'charged',
    'charged': 'shell',
    'head_carried': 'travel_expenses',
    'travel_expenses': 'periscope headless_horseman',
    'headless_horseman': 'head_in_the_clouds',
    'head_in_the_clouds': 'commuter',
    'reattached': 'link_lost',
    'hosted': 'synced',
    'synced': 'secondment nose_to_the_grindstone headless_chicken mula entirely_head relieved_of_your_post',
    'personnel': 'non_human_resources corporate_wellness',
    'in_writing': 'scouted',
    'constructive_feedback': 'restructuring',
    'laboratory': 'first_sample staff_number carbon_dated',
    'first_sample': 'gene_read out_for_blood',
    'out_for_blood': 'blood_bank apology_to_the_cow',
    'gene_read': 'spliced',
    'head_office': 'staffed socket_pulse lunch_is_served headhunter',
    'lunch_is_served': 'neighbourhood_watch',
    'neighbourhood_watch': 'paper_trail petty_cash extended_leave',
}
TABS = {
    'root': 'white_terracotta', 'jar_life': 'light_blue_terracotta',
    'gantry': 'smooth_basalt', 'personnel': 'stripped_oak_log',
    'laboratory': 'cyan_terracotta', 'head_office': 'stripped_spruce_log',
}
TITLES = {
    'packing_list': ('Carry-On Allowance', 'Bagagem de Mão'),
    'departments': ('Open Positions', 'Vagas Abertas'),
    'jar_life': ('Life in a Jar', 'Vida no Pote'),
    'personnel': ('Human Resources', 'Recursos Humanos'),
    'laboratory': ('Research Division', 'Pesquisa'),
    'head_office': ('Head Office', 'Sede da Empresa'),
    'first_sample': ('Lab Intake', 'Coleta de Amostras'),
    'gene_read': ('Fine Print', 'Letras Miúdas'),
    'gantry': ('Mecha Division', 'Divisão de Mechas'),
}
# Keep the next physical action in the hover text. Keybind components follow the player's settings.
TASKS = {
    'in_writing': ('Use a Clipboard on your clock and a chest. Sneak-use another chest. Print a Hauling card on paper. Hand it to a worker.',
                   'Use a Prancheta no relógio e num baú. Use-a agachado em outro. Imprima Transporte em papel e dê o cartão ao funcionário.'),
    'away_day': ("Use a Supervisor's Whistle to lead six workers more than 16 blocks beyond their sites.",
                  'Use o Apito do Supervisor para levar seis funcionários mais de 16 blocos além dos locais de trabalho.'),
    'mula': ('With Brazil Legends installed, board the Headless Mule as a jar.',
              'Com o Brazil Legends instalado, monte na Mula-sem-cabeça como pote.'),
    'botched': ('A cut can go wrong above 80%% wear. Use a Replacement Blade on the idle chair to prevent it.',
                 'Acima de 80%% de desgaste, o corte pode dar errado. Use uma Lâmina de Reposição na cadeira parada para evitar isso.'),
    'root': ('Mix an iron ingot, bone meal and coal. Smelt the blend. Collect your ingot to start work.',
             'Misture um lingote de ferro, farinha de osso e carvão. Funda a mistura e pegue o lingote.'),
    'steel': ('Collect Surgical Steel. At a crafting table, show all recipes and search 27-B for the chair.',
              'Pegue o Aço Cirúrgico. Na bancada, mostre todas as receitas e busque 27-B para ver a cadeira.'),
    'powered': ('Feed rotten flesh to a Galvanic Pile. Ten pieces power one operation at default settings.',
                'Dê carne podre à Pilha Galvânica. Na configuração padrão, dez unidades bastam para uma operação.'),
    'chair': ('Place the chair against the lower half of a fed Pile. Keep the front, left and top clear.',
              'Encoste a cadeira na base da Pilha abastecida. Deixe a frente, a esquerda e o alto livres.'),
    'saline': ('Mix a water bottle, sugar, kelp and redstone twice. Each batch gives two Cranial Saline.',
               'Junte um frasco de água, açúcar, alga e redstone. Faça duas vezes para obter quatro Soros Cranianos.'),
    'packing_list': ('Collect a Life Support Jar, Relay Goggles Mk I and a Collar Cam. Pack four saline bottles too.',
                     'Pegue um Pote de Suporte Vital, Óculos Retransmissores Mk I e Câmera de Colar. Leve também quatro soros.'),
    'signed': ('Sit down. Load the jar, goggles, Collar Cam and four saline bottles. Hold Sign for two seconds.',
               'Sente-se. Coloque o pote, os óculos, a câmera e quatro soros. Segure Assinar por dois segundos.'),
    'separated': ('Finish the operation. Look left for your jar or check a nearby Cradle. Open the Life in a Jar tab.',
                  'Conclua a operação. Procure o pote à esquerda ou num Berço próximo. Abra a aba Vida no Pote.'),
    'departments': ('Pick up a Staff Lanyard, Syringe or Surgical Saw, or open a Gantry. Each opens a new tab.',
                    'Pegue um Crachá de Funcionário, Seringa ou Serra Cirúrgica, ou abra um Pórtico. Cada um abre uma aba.'),
    'branch': ('Find the jar sign in grassland or woods. Check the barrel or press the front button.',
               'Procure a placa de pote nos campos e bosques. Abra o barril ou aperte o botão da frente.'),
    'forwarding_address': ('Brush the branch gravel yourself. Your odds of finding records in trail ruins double.',
                           'Escove o cascalho suspeito da filial. Sua chance de achar registros nas ruínas da trilha dobra.'),
    'prior_art': ('Press the front button twice at an office or once at a kiosk. Or brush gravel in trail ruins.',
                  'Aperte o botão da frente duas vezes no escritório ou uma no quiosque. Ou escove cascalho nas ruínas da trilha.'),
    'company_history': ('File 12 records. Read each find. After the last, sneak and use any filed page for the ending.',
                        'Arquive 12 registros. Leia cada achado. No fim, agache e use uma página arquivada para rever o desfecho.'),
    'jar_life': ('With your head set down, press %s to switch. As a jar, open your menu with %s.',
                 'Com o pote no chão, aperte %s para trocar. Como pote, abra seu menu com %s.'),
    'first_module': ('Switch to your jar with %s. Press %s and fit a module in the top row. Try a Manipulator Arm.',
                     'Use %s para ir ao pote. Aperte %s e instale um módulo na fileira de cima. Experimente o Braço Manipulador.'),
    'armed': ('Fit a Manipulator Arm to hold items, open chests and mine. It needs charge.',
              'Instale o Braço Manipulador para segurar itens, abrir baús e minerar. Ele precisa de carga.'),
    'charged': ('A new jar starts full. Spend some charge, then feed it redstone or use a powered Dock or Cradle.',
                'O pote começa carregado. Gaste energia e reponha com redstone, Base de Recarga ou Berço com energia.'),
    'head_carried': ('With a Head Satchel in your inventory, use your jar to pick it up. Sneak and use the bag to set it down.',
                     'Com a Bolsa de Cabeça no inventário, use o pote para carregá-lo. Agache e use a bolsa para soltá-lo.'),
    'reattached': ('Use a Suture Kit on your own body. If stranded, call the Courier from the Jar menu.',
                   'Use um Kit de Sutura no seu corpo. Se estiver longe, chame o Entregador pelo Menu do pote.'),
    'hosted': ('As a jar, use a headless mob to board. Sneak to get out.',
               'Como pote, use uma criatura sem cabeça para assumir o controle. Agache para sair.'),
    'shell': ('Place a Rover chassis on the ground in body mode. Switch to your jar and use the shell to board.',
              'Com seu corpo, coloque um chassi de Rover no chão. Passe para o pote e use o casco para entrar.'),
    'personnel': ('Collect a Staff Lanyard or a Time Clock. Start with an adult pig and a clear space for the clock.',
                  'Pegue um Crachá de Funcionário ou um Relógio de Ponto. Comece com um porco adulto e espaço para o relógio.'),
    'non_human_resources': ('Use a Staff Lanyard on an adult pig. Give it a Time Clock of your own within 16 blocks.',
                            'Use um Crachá de Funcionário num porco adulto. Coloque seu Relógio de Ponto a até 16 blocos.'),
    'clocking_in': ('Leave the front of your Time Clock clear. Day workers like pigs walk up and punch in.',
                    'Deixe livre a frente do seu Relógio de Ponto. No turno diurno, o porco vai até lá e bate o ponto.'),
    'laboratory': ('Collect a Syringe or Centrifuge. Use a Syringe on a cow to get a Blood Sample.',
                   'Pegue uma Seringa ou Centrífuga. Use a seringa numa vaca para obter uma Amostra de Sangue.'),
    'first_sample': ('Collect a Blood Sample. Spin it in a powered Centrifuge for a DNA Fraction and plasma.',
                     'Pegue uma Amostra de Sangue. Processe-a na Centrífuga com energia para obter uma Fração de DNA e plasma.'),
    'gene_read': ('Collect a DNA Fraction. Read fractions from the same species in a DNA Sequencer until a gene reaches 30%%.',
                  'Pegue uma Fração de DNA. Leia frações da mesma espécie no Sequenciador de DNA até um gene atingir 30%%.'),
    'spliced': ('Choose a researched gene in the Gene Splicer. Add Bio-Gel and a glass bottle to make serum.',
                'Escolha um gene pesquisado no Emendador de Genes. Adicione Biogel e um frasco de vidro para fazer soro.'),
    'gantry': ('Place or open an Assembly Gantry. Collect a frame for tools and a power core for electronics.',
               'Coloque ou abra um Pórtico de Montagem. Pegue uma estrutura para liberar ferramentas e um núcleo para eletrônica.'),
    'assembled': ('Try a Hopper Frame and Hydraulic Legs. Supply 10,000 FE to the Gantry, clear the pad and press Assemble.',
                  'Use Estrutura do Saltador e Pernas Hidráulicas. Forneça 10.000 FE ao Pórtico, libere a plataforma e monte.'),
    'head_office': ('Collect a Surgical Saw or a Jarred Head. Set a jarred head on a block to meet your new colleague.',
                    'Pegue uma Serra Cirúrgica ou uma Cabeça no Pote. Coloque a cabeça num bloco para conhecer o novo colega.'),
    'family_values': ('Place a decorated pot near a staff head. Match its pottery sherd to the species, like Howl for a wolf.',
                      'Ponha um vaso decorado perto da cabeça. Combine o fragmento com a espécie, como Uivo para um lobo.'),
}

def have(*items):
    return {'trigger': 'minecraft:inventory_changed',
            'conditions': {'items': [{'items': [NS + name for name in items]}]}}


def event(name):
    return {'trigger': NS + 'event', 'conditions': {'event': name}}


def run(en, pt, write, root):
    folder = Path(root) / TREE
    changes = {}

    def existing(key):
        if key not in changes:
            changes[key] = json.loads((folder / (key + '.json')).read_text(encoding='utf-8'))
        return changes[key]

    def new(key, icon, criteria, parent=None, any_of=False):
        tag = 'advancements.headinajar.' + key
        adv = {'criteria': criteria, 'display': {
            'icon': {'id': icon if ':' in icon else NS + icon},
            'title': {'translate': tag + '.title'},
            'description': {'translate': tag + '.description'},
            'frame': 'task', 'show_toast': key != 'jar_life', 'announce_to_chat': False, 'hidden': False}}
        if parent:
            adv['parent'] = NS + parent
        if any_of:
            adv['requirements'] = [list(criteria)]
        changes[key] = adv

    new('packing_list', 'collar_cam', {item: have(item) for item in
        ('life_support_jar', 'relay_goggles', 'collar_cam')}, 'steel')
    new('departments', 'minecraft:compass', {
        'tool': have('staff_lanyard', 'syringe', 'surgical_saw'),
        'opened': event('gantry_access'), 'placed': existing('gantry')['criteria']['placed']}, 'steel', True)
    # The tool toast (or Head Start) already tells the player something changed. Never toast twice.
    changes['departments']['display']['show_toast'] = False
    new('jar_life', 'life_support_jar', {'done': event('separated')})
    new('personnel', 'staff_lanyard', {'tool': have('staff_lanyard', 'time_clock'),
                                     'hired': event('non_human_resources')}, any_of=True)
    new('laboratory', 'syringe', {'tool': have('syringe', 'centrifuge', 'blood_sample', 'dna_fraction')})
    new('head_office', 'surgical_saw', {'tool': have('surgical_saw', 'jarred_head')})
    new('first_sample', 'blood_sample', {'sample': have('blood_sample')}, 'laboratory')
    new('gene_read', 'dna_fraction', {'sample': have('dna_fraction')}, 'first_sample')

    existing('gantry')['criteria']['opened'] = event('gantry_access')
    existing('gantry')['requirements'] = [['placed', 'opened']]
    for key, texture in TABS.items():
        row = existing(key)
        row.pop('parent', None)
        row['display']['background'] = 'minecraft:textures/block/' + texture + '.png'
    for parent, children in PARENTS.items():
        for key in children.split():
            existing(key)['parent'] = NS + parent
    existing('root')['display']['icon'] = {'id': NS + 'surgical_steel_blend'}
    existing('signed')['display']['icon'] = {'id': 'minecraft:writable_book'}
    for key in ('first_module', 'jar_life'):
        existing(key)['display']['description']['with'] = [
            {'keybind': 'key.headinajar.swap'}, {'keybind': 'key.headinajar.jar_menu'}]
    for key, row in changes.items():
        write(TREE + key + '.json', row)

    for entries, suffix in ((TITLES, '.title'), (TASKS, '.description')):
        for key, (english, portuguese) in entries.items():
            term = 'advancements.headinajar.' + key + suffix
            en[term], pt[term] = english, portuguese
    en['memo.headinajar.welcome'] = ('Welcome to Noggin & Sons. Mix an iron ingot, bone meal and coal. '
                                     'Smelt the blend. Press %s for Orientation Day in Advancements. Keep your head for now.')
    pt['memo.headinajar.welcome'] = ('Boas-vindas à Noggin & Sons. Misture um lingote de ferro, farinha de osso e carvão. '
                                    'Funda a mistura. Aperte %s e procure Dia de Integração nos Progressos. Por ora, fique com a cabeça.')
