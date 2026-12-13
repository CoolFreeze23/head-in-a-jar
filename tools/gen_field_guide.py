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
    'stockroom': ('Office Supplies', 'Material de Escritório'),
    'contingency': ('Return Policy', 'Política de Devolução'),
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
    'stockroom': ('Collect amethyst and a seal. Make 4 lenses, each a shard between 2 glass blocks. Slime or honeycomb seals the jar.',
                  'Pegue ametista e uma vedação. Faça 4 lentes, cada uma com 1 fragmento entre 2 vidros. Vede o pote com slime ou favo.'),
    'contingency': ('Pack a Suture Kit before signing. Mix spare saline, string, an iron nugget and a slimeball or honeycomb.',
                    'Leve um Kit de Sutura antes de assinar. Junte soro extra, linha, pepita de ferro e bola de slime ou favo.'),
    'in_writing': ('Use a Clipboard on your clock and a chest. Sneak-use another chest. Print a Hauling card on paper. Hand it to a worker.',
                   'Use a Prancheta no relógio e num baú. Use-a agachado em outro. Imprima Transporte em papel e dê o cartão ao funcionário.'),
    'away_day': ("Use a Supervisor's Whistle to lead six workers more than 16 blocks beyond their sites.",
                  'Use o Apito do Supervisor para levar seis funcionários mais de 16 blocos além dos locais de trabalho.'),
    'mula': ('With Brazil Legends installed, board the Headless Mule as a jar.',
              'Com o Brazil Legends instalado, monte na Mula-sem-cabeça como pote.'),
    'botched': ('A cut can go wrong above 80%% wear. Use a Replacement Blade on the idle chair to prevent it.',
                 'Acima de 80%% de desgaste, o corte pode dar errado. Use uma Lâmina de Reposição na cadeira parada para evitar isso.'),
    'root': ('Mix 1 iron ingot, bone meal and coal or charcoal. Smelt and take the steel. New handbook? Book + unsmelted blend.',
             '1 lingote de ferro + farinha de osso + carvão mineral ou vegetal. Funda e pegue o aço. Manual? Livro + mistura crua.'),
    'steel': ('Collect steel to unlock the chair. At a crafting table, show all recipes. Search 27-B, Excision Head and Booth Console.',
              'Pegue o aço para liberar a cadeira. Na bancada, mostre todas as receitas. Busque 27-B, Cabeçote de Excisão e Console da Cabine.'),
    'powered': ('Save 1 extra fuel item to craft a Galvanic Pile. Feed it 10 rotten flesh (40,000 FE) or 14 raw fish (42,000 FE) by hand.',
                'Reserve 1 combustível para fazer a Pilha Galvânica. Use nela 10 carnes podres (40.000 FE) ou 14 peixes crus (42.000 FE).'),
    'chair': ('Search Servo, Lens and Neuro-Copper Wire. Face the Pile. Place the chair on the ground right in front of its base.',
              'Busque Servo, Lente e Fio de Neurocobre. De frente para a Pilha, ponha a cadeira no chão, bem em frente à base.'),
    'saline': ('Mix a water bottle, sugar, redstone and kelp or seagrass twice. Each batch makes two bottles.',
               'Misture frasco de água, açúcar, redstone e alga ou erva marinha duas vezes. Cada mistura rende dois frascos.'),
    'packing_list': ('Collect a Life Support Jar, Relay Goggles Mk I and a Collar Cam. Pack four saline bottles too.',
                     'Pegue um Pote de Suporte Vital, Óculos Retransmissores Mk I e Câmera de Colar. Leve também quatro soros.'),
    'signed': ('Clear the patient’s left. Sit. Load jar, goggles, Collar Cam and 4 saline. At 40,000 FE on the chair, hold Sign for 2 s.',
               'Libere sua esquerda ao sentar. Ponha pote, óculos, câmera e 4 soros. Com 40.000 FE na cadeira, segure Assinar por 2 s.'),
    'separated': ('Finish the operation. Look left for your jar or check a nearby Cradle. Open the Life in a Jar tab.',
                  'Conclua a operação. Procure o pote à esquerda ou num Berço próximo. Abra a aba Vida no Pote.'),
    'departments': ('Pick up a Staff Lanyard, Syringe or Surgical Saw, or open a Gantry. Each opens a new tab.',
                    'Pegue um Crachá de Funcionário, Seringa ou Serra Cirúrgica, ou abra um Pórtico. Cada um abre uma aba.'),
    'branch': ('Optional. Find an amber jar in fields or woods. Open the barrel. Offices have 4 amethyst shards, kiosks 2 slimeballs.',
               'Opcional. Pote âmbar na mata? Abra o barril. Filial com 4 fragmentos de ametista, quiosque com 2 bolas de slime.'),
    'forwarding_address': ('Brush the branch gravel yourself. Your odds of finding records in trail ruins double.',
                           'Escove o cascalho suspeito da filial. Sua chance de achar registros nas ruínas da trilha dobra.'),
    'prior_art': ('Press the office or kiosk button. One new call from DORIS counts. Press again at the office for another record.',
                  'Aperte o botão na Filial ou no quiosque. Basta uma ligação inédita da DORIS. Na Filial, repita para outra ficha.'),
    'company_history': ('File 12 records. To reprint, press a branch button with your main hand empty and a plain book in your off hand.',
                        'Arquive 12 fichas. Para repor a via, aperte o botão com a mão principal vazia e um livro comum na mão secundária.'),
    'jar_life': ('Press %s to enter your jar, even while carrying it. Open its menu with %s. Return to your body with over 20%% signal.',
                 'Aperte %s para ir ao pote, mesmo carregando a cabeça. Abra o menu com %s. Para voltar ao corpo, sinal acima de 20%%.'),
    'first_module': ('Switch to your jar with %s. Press %s and fit a module in the top row. Try a Manipulator Arm.',
                     'Use %s para ir ao pote. Aperte %s e instale um módulo na fileira de cima. Experimente o Braço Manipulador.'),
    'armed': ('Fit a Manipulator Arm to hold items, open chests and mine. It needs charge.',
              'Instale o Braço Manipulador para segurar itens, abrir baús e minerar. Ele precisa de carga.'),
    'charged': ('A new jar starts full. Spend some charge, then feed it redstone or use a powered Dock or Cradle.',
                'O pote começa carregado. Gaste energia e reponha com redstone, Base de Recarga ou Berço com energia.'),
    'head_carried': ('With a Head Satchel in your inventory, use your jar to carry it. Select the satchel and sneak-use it to set it down.',
                     'Com a Bolsa de Cabeça no inventário, use o pote para pegá-lo. Selecione a bolsa e use-a agachado para pôr no chão.'),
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
    'spliced': ('Select a gene in your Gene Splicer. Add Bio-Gel and a glass bottle. Stay within 16 blocks until it finishes.',
                'Escolha um gene no Emendador de Genes. Use Biogel e um frasco de vidro. Fique a até 16 blocos até terminar.'),
    'gantry': ('Place or open an Assembly Gantry. Collect a frame for tools and a power core for electronics.',
               'Coloque ou abra um Pórtico de Montagem. Pegue uma estrutura para liberar ferramentas e um núcleo para eletrônica.'),
    'assembled': ('Try a Hopper Frame and Hydraulic Legs. Supply 10,000 FE to the Gantry, clear the pad and press Assemble.',
                  'Use Estrutura do Saltador e Pernas Hidráulicas. Forneça 10.000 FE ao Pórtico, libere a plataforma e monte.'),
    'head_office': ('Collect a Surgical Saw or a Jarred Head. Set a jarred head on a block to meet your new colleague.',
                    'Pegue uma Serra Cirúrgica ou uma Cabeça no Pote. Coloque a cabeça num bloco para conhecer o novo colega.'),
    'family_values': ('Place a decorated pot near a staff head. Match its pottery sherd to the species, like Howl for a wolf.',
                      'Ponha um vaso decorado perto da cabeça. Combine o fragmento com a espécie, como Uivo para um lobo.'),
    # Body, hosts and secondments
    'periscope': ('Hold a Collar Cam in your off hand and use a Periscope Stalk to fit it. Your neck gets the promotion.',
                  'Segure a Câmera de Colar na mão secundária e use a Haste de Periscópio. O pescoço ganha a promoção.'),
    'link_lost': ('Five seconds at zero signal breaks the link. Your jar wakes up. The Courier can bring your body back.',
                  'Cinco segundos sem sinal cortam a conexão. Você acorda no pote. O Entregador pode trazer seu corpo.'),
    'headless_horseman': ('Leave your head in its jar. With your linked body, mount a horse, donkey or mule.',
                          'Deixe o pote no chão. Com o corpo conectado, monte num cavalo, burro ou mula.'),
    'head_in_the_clouds': ('Fly through clouds with your link above 50%%. Leave your head below the clouds, at least 48 blocks down.',
                           'Voe nas nuvens com mais de 50%% de sinal. Deixe a cabeça fora das nuvens, pelo menos 48 blocos abaixo de você.'),
    'commuter': ('As a jar, take the front seat of a harnessed happy ghast off staff. Fly 500 blocks.',
                 'Como pote, sente na frente de um ghast feliz com arreio e fora da equipe. Voe 500 blocos.'),
    'synced': ('Stay aboard the same host until 100%% sync. Each 12 seconds adds 1%% at the normal rate.',
               'Continue no mesmo hospedeiro até 100%% de sincronia. No ritmo normal, são 12 segundos para cada 1%%.'),
    'nose_to_the_grindstone': ('Ride a sniffer to 50%% sync. On dry ground, aim at fresh soil and use Dig for a seed.',
                               'Monte num farejador até 50%% de sincronia. Em terra firme, mire num solo novo e use Cavar para achar uma semente.'),
    'secondment': ('As a body, fit a Secondment Collar on a headless mob. Use a Jarred Head on it to seat your employee.',
                   'Com o corpo, ponha uma Coleira de Destacamento numa criatura sem cabeça. Use nela uma Cabeça no Pote.'),
    'team_spirit': ('Give your secondee a Job Card. Keep broth in the Time Clock and work full shifts to reach 100%% team sync.',
                    'Dê um Cartão de Tarefa ao destacado. Mantenha caldo no Relógio de Ponto e deixe-o trabalhar até 100%% de sincronia.'),
    'truffle_season': ('Seat a sniffer head on a pig. Give it a Survey card over fresh soil and wait for its first find.',
                       'Ponha uma cabeça de farejador num porco. Dê um cartão de Garimpo em solo novo e aguarde o primeiro achado.'),
    'redundancy': ('When a seconded body dies, its collar launches the head. Leave the canopy room to land on solid ground.',
                   'Se o corpo destacado morrer, a coleira ejeta a cabeça. Deixe espaço para o paraquedas pousar em terra firme.'),
    # Research Division
    'staff_number': ('Draw a sample from an unregistered animal. It gets a staff number. Employment remains optional.',
                     'Colha uma amostra de um animal sem registro. Ele ganha matrícula. O emprego continua opcional.'),
    'out_for_blood': ('Draw 10 samples yourself. Try several cows or return to the same head on different days.',
                      'Colha 10 amostras pessoalmente. Procure várias vacas ou volte à mesma cabeça em dias diferentes.'),
    'blood_bank': ('Use a Syringe on the same jarred head on its plinth on seven different days. One sample per day.',
                   'Use uma Seringa na mesma cabeça sobre o pedestal em sete dias diferentes. Uma amostra por dia.'),
    'complete_census': ('Check the Staff Directory for missing samples. Collect all 77 listed species. New Arrivals count separately.',
                        'Veja no Cadastro de Pessoal quais amostras faltam. Colha as 77 espécies da lista. Os Recém-Chegados contam à parte.'),
    'carbon_dated': ('Brush suspicious gravel in trail ruins for a chance at a Fossilised Sample. Spin it in a Centrifuge.',
                     'Escove cascalho suspeito nas ruínas da trilha. Se achar uma Amostra Fossilizada, use a Centrífuga.'),
    'before_records_began': ('Brush a sniffer egg from a warm ocean ruin. Hatch it inside your Time Clock site.',
                             'Escove a areia de uma ruína de oceano quente. Choque o ovo de farejador escavado na área do seu Relógio de Ponto.'),
    'legendary': ('Spin dragon’s breath in a Centrifuge. Sequence the dragon fractions until Draconic Wings reaches 100%%.',
                  'Centrifugue bafo de dragão. Leia as frações de dragão no Sequenciador até chegar a 100%% em Asas Dracônicas.'),
    'made_to_order': ('Put a fresh cow DNA Fraction of quality 40 or better in the Body Printer’s Template slot. Print the host.',
                      'Na Impressora de Corpos, use uma Fração de DNA de vaca com qualidade 40 ou mais como Molde. Imprima.'),
    'synergy': ('Splice Spider Climb and Venom Sac into one serum. Inject it to activate the pair.',
                'Combine Escalada de Aranha e Bolsa de Veneno no mesmo soro. Injete o soro para ativar o par.'),
    'mutated': ('Check the serum before injecting. Below 60 stability, a mutation can occur. HR calls this variety.',
                'Confira o soro antes de injetar. Abaixo de 60 de estabilidade, há risco de mutação. O RH chama isso de variedade.'),
    'chimera': ('Use a Chimera’s three Gene Ports. Inject serums with different genes until the mecha carries five.',
                'Use as três Portas Genéticas da Quimera. Injete soros com genes diferentes até o mecha ter cinco.'),
    # Mecha Division
    'boarded': ('As a jar, use your mecha to enter the cockpit. Hold Sneak and Jar menu together to climb out.',
                'Como pote, use seu mecha para entrar no cockpit. Segure Agachar e Menu do pote juntos para sair.'),
    'heavy_head': ('As a jar, board a Colossus or Executive. Even senior management needs a pilot.',
                   'Como pote, entre num Colosso ou Executivo. Até a diretoria precisa de piloto.'),
    'chairman': ('Upgrade a Colossus Frame to an Executive Frame, then assemble the Executive at the Gantry.',
                 'Melhore a Estrutura do Colosso para a do Executivo. Monte o Executivo no Pórtico.'),
    'frequent_flyer': ('Hold Jump in a charged Kite to fly. Log 30 seconds in the air in that Kite. Landings are allowed.',
                       'Segure Pular numa Pipa carregada. Acumule 30 segundos no ar com a mesma Pipa. Pousos são permitidos.'),
    'flight_deck': ('Land a Kite on top of a hovering happy ghast. Hold Jump to take off from its back.',
                    'Pouse uma Pipa sobre um ghast feliz pairando no ar. Segure Pular para decolar das costas dele.'),
    'parachute': ('A hit that wrecks your piloted mecha or leaves it below 10%% health ejects you. Leave room overhead.',
                  'Um golpe que destrua o mecha ou reduza sua vida a menos de 10%% ejeta o piloto. Deixe espaço acima.'),
    # Human Resources
    'constructive_feedback': ('Bring paper. Open the Time Clock’s Roster and press Review on a worker’s row to print a report.',
                              'Leve papel. No Quadro de Pessoal do Relógio de Ponto, aperte Avaliar na linha do funcionário para imprimir.'),
    'middle_management': ('Review an employee after 1,000 tasks at the Time Clock. Bring paper. Their new title is Team Lead.',
                          'Depois de 1.000 tarefas, avalie o funcionário no Relógio de Ponto. Leve papel. O novo cargo é Líder de Equipe.'),
    'promoted': ('Use a Surgical Saw on your Team Lead with an empty jar in your off hand. Also earn Board Meeting in either order.',
                 'Use a Serra no Líder de Equipe com um pote vazio na outra mão. Ganhe também Reunião do Conselho. A ordem é livre.'),
    'restructuring': ('Sneak and use a Clipboard on your worker twice within three seconds to let them go.',
                      'Agache e use a Prancheta no funcionário duas vezes em três segundos para dispensá-lo.'),
    'field_work': ('Give a staff sniffer a Survey card with fresh soil and a Drop-Off chest. Wait for the first delivery.',
                   'Dê ao farejador da equipe um cartão de Garimpo com solo novo e um baú de Entrega. Aguarde a primeira entrega.'),
    'hieroglyphics': ('Mark a Drop-Off with a pictogram. Give a zombie a Sorting card and a matching item to file.',
                      'Marque a Entrega com um pictograma. Dê um cartão de Triagem ao zumbi e deixe um item correspondente na Coleta.'),
    'scouted': ('Feed a sniffer head. Use your Staff Lanyard to hire a creature it points out within five minutes.',
                'Alimente a cabeça de um farejador. Em até cinco minutos, use o Crachá para contratar a criatura que ela indicar.'),
    'industrial_action': ('After week one, two eligible workers unpaid for two dawns can strike. Interns sit this one out.',
                          'Após a primeira semana, dois funcionários sem paga por dois amanheceres podem fazer greve. Estagiários não aderem.'),
    'collective_bargaining': ('Ask the Union Rep with an empty hand. Put back pay in the Pay Drawer, then give the Rep cake.',
                              'Use a mão vazia no Representante Sindical. Ponha os atrasados na Gaveta de Pagamento. Dê um bolo ao representante.'),
    'corporate_wellness': ('Ride a host onto a Treadmill and sneak to get off. Power a machine touching the end near you.',
                           'Monte num hospedeiro, suba na Esteira e agache para sair. Ligue uma máquina na ponta mais perto de você.'),
    'cardio_department': ('Group five Treadmills close together, each with a horse host. Stay within 16 blocks as they make 100 FE/t.',
                          'Junte cinco Esteiras, cada uma com um cavalo hospedeiro. Fique a até 16 blocos enquanto elas geram 100 FE/t.'),
    'automation_is_coming': ('Use a Staff Lanyard on a copper golem. Put copper nuggets in the Pay Drawer for its wages.',
                             'Use um Crachá de Funcionário num golem de cobre. Ponha pepitas de cobre na Gaveta de Pagamento para o salário.'),
    'benefits_package': ('Use honeycomb on a hired copper golem to prevent rust. Benefits now include wax.',
                         'Use favo de mel num golem de cobre contratado para evitar ferrugem. Os benefícios agora incluem cera.'),
    'act_of_god': ('Mark a lightning rod on site with a Clipboard. A storm can rejuvenate a weathered copper golem on staff.',
                   'Marque um para-raios no local com a Prancheta. Um raio pode rejuvenescer um golem oxidado da equipe.'),
    'culture_fit': ('Place a sitting copper golem statue within four blocks of the Time Clock. Wait until dawn.',
                    'Ponha a estátua de um golem de cobre sentado a até quatro blocos do Relógio de Ponto. Espere amanhecer.'),
    'long_service': ('Let an unwaxed staff copper golem turn fully green and retire. Its pension starts at dawn.',
                     'Deixe um golem de cobre da equipe sem cera até ficar todo verde e se aposentar. A pensão começa ao amanhecer.'),
    'closed_shop': ('Hire the working copper golem named by the strikers. Settle back pay and take a cake to the Union Rep.',
                    'Contrate o golem de cobre apontado pelos grevistas. Acerte os atrasados e leve um bolo ao Representante Sindical.'),
    'graduate_scheme': ('Let a company ghastling shadow a worker with a Job Card. Hire it within a day of growing up.',
                        'Deixe um ghastling da empresa acompanhar um funcionário com cartão. Contrate-o até um dia depois de virar adulto.'),
    'airmail': ('Give a hired happy ghast a Hauling card. Have that ghast finish 50 trips. Keep its route clear.',
                'Dê um cartão de Transporte a um ghast feliz contratado. Libere o caminho para ele completar 50 viagens.'),
    # Head Office
    'staffed': ('Place an Employee Mount on a machine. Use a jarred villager on the mount to fill the vacancy.',
                'Coloque um Suporte de Funcionário numa máquina. Use um aldeão no pote no suporte para preencher a vaga.'),
    'headhunter': ('Keep an empty jar in your off hand when using the Surgical Saw. Collect heads from 25 different species.',
                   'Ao usar a Serra Cirúrgica, leve um pote vazio na outra mão. Colete cabeças de 25 espécies diferentes.'),
    'pay_grade': ('Pay a placed cow head with wheat or a pig head with a carrot. Villagers prefer to trade.',
                  'Pague uma cabeça de vaca no pedestal com trigo ou uma de porco com cenoura. Aldeões preferem negociar.'),
    'green_fingers': ('Plant a torchflower in a flower pot within four blocks of a staff head. Check morale at dawn.',
                      'Plante uma flor-tocha num vaso a até quatro blocos de uma cabeça da equipe. Confira o moral ao amanhecer.'),
    'let_them_eat_cake': ('Give cake to an employee with an active Grievance to raise morale and settle it. Keep the receipt.',
                          'Dê um bolo ao funcionário com uma Queixa Formal em aberto para melhorar o moral e encerrar o caso. Guarde a nota.'),
    'board_meeting': ('Seat five jarred heads in a Cerebral Array. Add Nutrient Broth and stay within 16 blocks.',
                      'Instale cinco cabeças no pote na Matriz Cerebral. Abasteça com Caldo Nutritivo e fique a até 16 blocos.'),
    'brain_trust': ('Reach 500 FE/t in a fed Array. Try five Wither Skeleton heads. Stay within 16 blocks.',
                    'Gere 500 FE/t na Matriz com caldo. Tente cinco cabeças de esqueleto wither. Fique a até 16 blocos.'),
    'lunch_is_served': ('Set a Jarred Head on a block. Use a Nutrient Broth Bucket on its plinth to fill the bowl.',
                        'Coloque uma Cabeça no Pote num bloco. Use um Balde de Caldo Nutritivo no pedestal para encher a tigela.'),
    'neighbourhood_watch': ('Fit a cow head to a powered Turret Pedestal. Let it spot a hostile mob and sound the alarm.',
                            'Instale uma cabeça de vaca num Pedestal de Torreta com energia. Aguarde o alarme ao avistar uma criatura hostil.'),
    'nose_for_trouble': ('Fit a sniffer head to a powered Turret Pedestal. Let it detect a hostile mob behind a wall within 12 blocks.',
                         'Ponha a cabeça de farejador no Pedestal de Torreta com energia. Ela detecta hostis atrás de paredes a até 12 blocos.'),
    'socket_pulse': ('As a jar, enter a Neural Socket. Scroll to select a face, then press Ability to send a redstone pulse.',
                     'Como pote, entre no Soquete Neural. Use a rolagem para escolher uma face e aperte Habilidade para emitir um pulso.'),
    'paper_trail': ('Feed your copper golem head. Place a stocked copper chest and an empty regular chest against its plinth.',
                    'Alimente a cabeça do seu golem de cobre. Encoste no pedestal um baú de cobre com itens e outro comum vazio.'),
    'extended_leave': ('Place three shelves side by side. Fill all nine slots with jarred heads. Leave requests approved.',
                       'Coloque três prateleiras lado a lado. Preencha os nove espaços com cabeças no pote. Licenças aprovadas.'),
}

HINTS = {
    'filled_map.headinajar.branch': ('Closed Branch Map', 'Mapa da Filial Fechada'),
    'memo.headinajar.lost_handbook': (
        'Lost your handbook? Craft a book with an unsmelted Surgical Steel Blend. Press %s for Orientation Day.',
        'Perdeu o manual? Junte um livro e uma Mistura de Aço Cirúrgico antes de fundi-la. Aperte %s para ver Dia de Integração.'),
    'tooltip.headinajar.pile.queue': (
        'Takes as much of your held stack as fits. Split it to feed less.',
        'Aceita o que couber da pilha na mão. Divida-a para usar menos.'),
    'message.headinajar.satchel_pickup': (
        'Hold %1$s. %2$s + %3$s to set down.',
        'Solte com a %1$s (%2$s + %3$s).'),
    'item.headinajar.head_satchel.how': (
        'Use your jar to carry it. Select this satchel and sneak-use it to set the jar down.',
        'Use o pote para carregá-lo. Selecione a bolsa e use-a agachado para pôr o pote no chão.'),
    'tooltip.headinajar.clarity.blend': (
        'Smelt and take the steel to unlock the chair. Add a book for a handbook.',
        'Funda e pegue o aço para liberar a cadeira. Com um livro, vira manual.'),
    'tooltip.headinajar.clarity.optics': (
        'Four lenses for the operation. Look for shards in a geode or Field Office.',
        'A operação pede quatro lentes. Procure ametista num geodo ou na filial.'),
    'tooltip.headinajar.clarity.seals': (
        'Seal with slime or honeycomb. Save another for your Suture Kit.',
        'Vede com slime ou favo de mel. Guarde outro para o Kit de Sutura.'),
    'gui.headinajar.chair.form.insurance': (
        'Optional · Pack a Suture Kit to save your jar if your body dies.',
        'Opcional · Leve um Kit de Sutura para salvar o pote se o corpo morrer.'),
    'gui.headinajar.chair.form.insured': (
        'Suture Kit packed. Returns accepted.',
        'Kit de Sutura na bagagem. Aceitamos devoluções.'),
    'refusal.headinajar.suture.no_kit': (
        'No %s. Check your belongings or sacrifice the jar.',
        'Sem %s. Confira seus pertences ou sacrifique o pote.'),
    'message.headinajar.suture.emergency': (
        'To reattach without a kit, close the inventory, empty both hands and sneak-use your corpse within 15 seconds. This destroys your jar. You keep its modules.',
        'Para se religar sem kit, feche o inventário, esvazie as duas mãos e use seu cadáver agachado em até 15 segundos. Isso destrói o pote. Os módulos ficam com você.'),
}


def have(*items):
    return {'trigger': 'minecraft:inventory_changed',
            'conditions': {'items': [{'items': [name if ':' in name else NS + name for name in items]}]}}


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

    # Two pickups, in either order. Keep the first one credited when it goes into a recipe.
    new('stockroom', 'minecraft:amethyst_shard', {
        'optics': have('minecraft:amethyst_shard', 'lens'),
        'seal': have('minecraft:slime_ball', 'minecraft:honeycomb', 'life_support_jar', 'suture_kit')}, 'root')
    new('contingency', 'suture_kit', {'kit': have('suture_kit')}, 'packing_list')
    # The mule's host is provided by Brazil Legends. Don't leave an impossible challenge on the base tab.
    existing('mula')['neoforge:conditions'] = [
        {'type': NS + 'registered', 'registry': 'entity_type', 'id': 'brazil_legends:headless_mule'}]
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

    for key, (english, portuguese) in HINTS.items():
        en[key], pt[key] = english, portuguese
    for entries, suffix in ((TITLES, '.title'), (TASKS, '.description')):
        for key, (english, portuguese) in entries.items():
            term = 'advancements.headinajar.' + key + suffix
            en[term], pt[term] = english, portuguese
    en['memo.headinajar.welcome'] = ('Welcome to Noggin & Sons. Mix 1 iron ingot, bone meal and coal or charcoal. '
                                     'Smelt the blend and take the steel. Press %s for Orientation Day in Advancements. Your head gets a jar. Your body keeps its job.')
    pt['memo.headinajar.welcome'] = ('Boas-vindas à Noggin & Sons. Junte 1 lingote de ferro, farinha de osso e carvão mineral ou vegetal. '
                                    'Funda a mistura e pegue o aço. Aperte %s e veja Dia de Integração nos Progressos. Sua cabeça ganha um pote. Seu corpo mantém o emprego.')
