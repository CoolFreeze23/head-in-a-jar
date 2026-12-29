"""One vanilla advancement tab. Keep earned IDs and criteria across upgrades."""
import json
from pathlib import Path

NS = 'headinajar:'
TREE = 'data/headinajar/advancement/'

# Parents control visibility, never prerequisites. Start with the furnace and show optional
# careers only when the player actually tries them, even if they skip the chair entirely.
CAREERS = ('gantry', 'personnel', 'laboratory', 'head_office')
PARENTS = {
    'root': 'steel',
    'steel': 'powered stockroom saline departments',
    'stockroom': 'branch',
    'separated': 'jar_life botched',
    'departments': 'staff_number ' + ' '.join(CAREERS),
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
    'laboratory': 'first_sample carbon_dated',
    'first_sample': 'gene_read out_for_blood',
    'out_for_blood': 'blood_bank apology_to_the_cow',
    'gene_read': 'spliced',
    'head_office': 'staffed socket_pulse lunch_is_served headhunter',
    'lunch_is_served': 'neighbourhood_watch',
    'neighbourhood_watch': 'paper_trail petty_cash extended_leave',
}
TITLES = {
    'paid_training': ('Paid Training', 'Treinamento Remunerado'),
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
    'paid_training': ('Show the right supply to an office model. Payroll has approved one imaginary raise.',
                      'Mostre o material certo a uma maquete da filial. O financeiro aprovou um aumento imaginário.'),
    'stockroom': ('Make a Lens with an amethyst shard between 2 glass blocks. Seal with a slimeball or honeycomb. You need 4 lenses.',
                  'Faça uma Lente com um fragmento de ametista entre 2 blocos de vidro. Vede com bola de slime ou favo. São 4 lentes.'),
    'contingency': ('Pack a Suture Kit before signing. Mix spare saline, string, an iron nugget and a slimeball or honeycomb.',
                    'Leve um Kit de Sutura antes de assinar. Junte soro extra, linha, pepita de ferro e uma bola de slime ou um favo de mel.'),
    'in_writing': ('Use a Clipboard on your clock and a chest. Sneak-use another chest. Print a Hauling card on paper. Hand it to a worker.',
                   'Use a Prancheta no relógio e num baú. Agache e use-a em outro. Imprima Transporte em papel e dê o cartão ao funcionário.'),
    'away_day': ("Use a Supervisor's Whistle to lead six workers more than 16 blocks beyond their sites.",
                  'Use o Apito do Supervisor para levar seis funcionários mais de 16 blocos além dos locais de trabalho.'),
    'mula': ('With Brazil Legends installed, board the Headless Mule as a jar.',
              'Com o Brazil Legends instalado, monte na Mula-sem-cabeça no controle do pote.'),
    'botched': ('A cut can go wrong above 80%% wear. Use a Replacement Blade on the idle chair to prevent it.',
                 'Acima de 80%% de desgaste, o corte pode dar errado. Use uma Lâmina de Reposição na cadeira parada para evitar isso.'),
    'root': ('Mix 1 iron ingot, bone meal and coal or charcoal. Smelt and take the steel. New handbook? Book + unsmelted blend.',
             '1 lingote de ferro + farinha de osso + carvão mineral ou vegetal. Funda e pegue o aço. Manual? Livro + mistura crua.'),
    'steel': ('Collect steel to unlock the chair. At a crafting table, show all recipes. Search 27-B, Excision Head and Booth Console.',
              'Pegue o aço para liberar a cadeira. Na bancada, mostre todas as receitas. Busque 27-B, Cabeçote de Excisão e Console da Cabine.'),
    'powered': ('Save 1 extra fuel item to craft a Galvanic Pile. Feed it 10 rotten flesh (40,000 FE) or 14 raw fish (42,000 FE) by hand.',
                'Reserve 1 combustível para fazer a Pilha. Abasteça à mão com 10 carnes podres (40.000 FE) ou 14 peixes crus (42.000 FE).'),
    'chair': ('Search Servo, Lens and Neuro-Copper Wire. Face the Pile. Place the chair on the ground right in front of its base.',
              'Busque Servo, Lente e Fio de Neurocobre. De frente para a Pilha, ponha a cadeira no chão, bem em frente à base.'),
    'saline': ('Mix a water bottle, sugar, redstone and kelp or seagrass twice. Each batch makes two bottles.',
               'Combine um frasco de água, açúcar, redstone e alga ou erva-marinha. Repita a receita. Cada mistura rende dois frascos.'),
    'packing_list': ('Collect a Life Support Jar, Relay Goggles Mk I and a Collar Cam. Pack four saline bottles too.',
                     'Pegue um Pote de Suporte Vital, Óculos Retransmissores Mk I e uma Câmera de Colar. Leve quatro frascos de soro.'),
    'signed': ('Clear the patient’s left. Sit. Load jar, goggles, Collar Cam and 4 saline. At 40,000 FE on the chair, hold Sign for 2 s.',
               'Libere a esquerda do paciente. Sente-se. Ponha pote, óculos, câmera e 4 soros. Com 40.000 FE, segure Assinar por 2 s.'),
    'separated': ('Finish the operation. Look left for your jar or check a nearby Cradle. Follow Life in a Jar for the controls.',
                  'Conclua a operação. Procure o pote à esquerda ou num Berço próximo. Siga Vida no Pote para ver os controles.'),
    'departments': ('Try a lanyard on a pig, a syringe on a cow, a head at a desk or a mecha. Drag up for new positions. No résumé needed.',
                    'Teste crachá no porco, seringa na vaca, cabeça na mesa ou um mecha. Arraste para cima para ver novas vagas. Sem currículo.'),
    'branch': ('Look for an amber jar in fields or woods. Open the barrel. A master cartographer may sell a Closed Branch Map.',
               'Procure o pote âmbar no campo ou na mata. Abra o barril. Um cartógrafo mestre pode vender o Mapa da Filial Fechada.'),
    'forwarding_address': ('Brush the branch’s suspicious gravel yourself. Your odds of finding records in trail ruins double.',
                           'Pincele você mesmo o cascalho suspeito da filial. Sua chance de achar fichas nas ruínas da trilha dobra.'),
    'prior_art': ('Press the office or kiosk button. One new call from DORIS counts. Press again at the office for another record.',
                  'Aperte o botão na Filial ou no quiosque. Basta uma ligação inédita da DORIS. Na Filial, repita para outra ficha.'),
    'company_history': ('File 12 records. To reprint, press a branch button with your main hand empty and a plain book in your off hand.',
                        'Arquive 12 fichas. Para reimprimir, aperte o botão da filial com a mão principal vazia e um livro comum na outra.'),
    'jar_life': ('Press %s to enter your jar, even while carrying it. Open its menu with %s. Return to your body with over 20%% signal.',
                 'Aperte %s para ir ao pote, mesmo carregando a cabeça. Abra o menu com %s. Para voltar ao corpo, sinal acima de 20%%.'),
    'first_module': ('Press %s to switch to your jar. Open %s and fit a module in the top row. Hands sold separately.',
                     'Aperte %s para ir ao pote e %s para abrir o menu. Instale um módulo na fileira de cima. Mãos vendidas à parte.'),
    'armed': ('Fit a Manipulator Arm. With a little charge, you can open chests and mine. Welcome back to manual labour.',
              'Instale o Braço Manipulador. Com carga, dá para abrir baús e minerar. Boas-vindas de volta ao trabalho manual.'),
    'charged': ('A new jar starts full. Spend some charge, then feed it redstone or use a powered Dock or Cradle.',
                'O pote começa carregado. Gaste energia e reponha com redstone, Base de Recarga ou Berço com energia.'),
    'head_carried': ('Keep a Head Satchel in your pack. Use your jar empty-handed to pick it up. Sneak-use the satchel to set it down.',
                     'Com a Bolsa de Cabeça no inventário, use a mão vazia no pote para pegá-lo. Agache e use a bolsa para pô-lo no chão.'),
    'reattached': ('Use a Suture Kit on your own body. If stranded, call the Courier from the Jar menu.',
                   'Use um Kit de Sutura no seu corpo. Se estiver longe, chame o Entregador pelo Menu do pote.'),
    'hosted': ('As a jar, use a headless mob to take the controls. Sneak to dismount. Mileage varies by species.',
               'No controle do pote, use uma criatura sem cabeça para montar. Agache para descer. O desempenho varia por espécie.'),
    'shell': ('Place a Rover chassis on the ground in body mode. Switch to your jar and use the shell to board.',
              'Com seu corpo, coloque um chassi de Rover no chão. Passe para o pote e use o casco para entrar.'),
    'personnel': ('Hire a worker with a Staff Lanyard. An adult pig is a good candidate. References optional.',
                  'Contrate com um Crachá de Funcionário. Um porco adulto é um bom candidato. Referências opcionais.'),
    'non_human_resources': ('Give a willing mob a Staff Lanyard. Put your Time Clock within 16 blocks. Pigs work days.',
                            'Dê um Crachá a uma criatura disposta. Ponha o Relógio de Ponto num raio de 16 blocos. Porcos trabalham de dia.'),
    'clocking_in': ('Leave the front of your Time Clock clear. Day workers like pigs walk up and punch in.',
                    'Deixe livre a frente do seu Relógio de Ponto. No turno diurno, o porco vai até lá e bate o ponto.'),
    'laboratory': ('Draw a sample or read a DNA Fraction by hand. The lab accepts walk-ins. So do most pastures.',
                   'Colha uma amostra ou leia uma Fração de DNA à mão. O laboratório atende sem hora marcada. O pasto também.'),
    'first_sample': ('Take a sample yourself. A Syringe works on most farm animals. Spin the sample in a powered Centrifuge.',
                     'Colha você mesmo uma amostra. A Seringa serve para a maioria dos animais da fazenda. Use uma Centrífuga com energia.'),
    'gene_read': ('Call the bases of a DNA Fraction in the Sequencer yourself. Keep reading the same species to reach 30%%.',
                  'Identifique as bases de uma Fração de DNA no Sequenciador manualmente. Leia mais da mesma espécie até atingir 30%%.'),
    'spliced': ('Select a gene in your Gene Splicer. Add Bio-Gel and a glass bottle. Stay within 16 blocks until it finishes.',
                'Escolha um gene no Emendador de Genes. Adicione Biogel e um frasco de vidro. Fique num raio de 16 blocos até o fim.'),
    'gantry': ('Assemble a mecha or board one. Open a Gantry for frame recipes. Supervising from the menu doesn’t count.',
               'Monte um mecha ou entre em um. Abra o Pórtico para obter receitas de estruturas. Só supervisionar pelo menu não conta.'),
    'assembled': ('Try a Hopper Frame and Hydraulic Legs. Supply 10,000 FE to the Gantry, clear the pad and press Assemble.',
                  'Use Estrutura do Saltador e Pernas Hidráulicas. Dê 10.000 FE ao Pórtico, libere a plataforma e aperte Montar.'),
    'head_office': ('Place a Jarred Head on a block or fit it into a station. We call this a desk job.',
                    'Ponha uma Cabeça no Pote sobre um bloco ou instale-a numa estação. É o que chamamos de trabalho de escritório.'),
    'family_values': ('Place a decorated pot near a staff head. Match its pottery sherd to the species, like Howl for a wolf.',
                      'Ponha um vaso decorado perto de uma cabeça da equipe. Combine o óstraco com a espécie. Para lobos, Óstraco de Lobo.'),
    # Body, hosts and secondments
    'periscope': ('Hold a Collar Cam in your off hand and use a Periscope Stalk to fit it. Your neck gets the promotion.',
                  'Segure a Câmera de Colar na mão secundária e use a Haste de Periscópio para instalá-la. Seu pescoço ganha a promoção.'),
    'link_lost': ('Five seconds at zero signal breaks the link. Your jar wakes up. The Courier can bring your body back.',
                  'Cinco segundos sem sinal cortam a conexão. Você acorda no pote. O Entregador pode trazer seu corpo.'),
    'headless_horseman': ('Leave your head in its jar. With your linked body, mount a horse, donkey or mule.',
                          'Deixe a cabeça no pote. Com o corpo conectado, monte num cavalo, burro ou mula.'),
    'head_in_the_clouds': ('Fly through clouds with your link above 50%%. Leave your head below the clouds, at least 48 blocks down.',
                           'Voe entre as nuvens com mais de 50%% de sinal. Deixe a cabeça abaixo das nuvens, pelo menos 48 blocos abaixo de você.'),
    'commuter': ('In your jar, take the front seat of a harnessed happy ghast outside your workforce. Fly 500 blocks.',
                 'No controle do pote, sente-se na frente de um ghast feliz com arreio que não esteja na equipe. Voe 500 blocos.'),
    'synced': ('Stay aboard the same host until 100%% sync. At the normal rate, you gain 1%% every 12 seconds.',
               'Continue no mesmo hospedeiro até 100%% de sincronia. No ritmo normal, são 12 segundos para cada 1%%.'),
    'nose_to_the_grindstone': ('Ride a sniffer to 50%% sync. On dry ground, aim at fresh soil and use Dig for a seed.',
                               'Monte num farejador até 50%% de sincronia. Em terra firme, mire num solo novo e use Cavar para achar uma semente.'),
    'secondment': ('As a body, fit a Secondment Collar on a headless mob. Use a Jarred Head on it to seat your employee.',
                   'Com o corpo, ponha uma Coleira de Destacamento numa criatura sem cabeça. Use nela uma Cabeça no Pote.'),
    'team_spirit': ('Give your secondee a Job Card. Keep broth in the Time Clock and let them work full shifts to reach 100%% team sync.',
                    'Dê o cartão ao destacado. Mantenha caldo no Relógio de Ponto. Turnos completos levam a 100%% de sincronia de equipe.'),
    'truffle_season': ('Seat a sniffer head on a pig. Give it a Survey card over fresh soil and wait for its first find.',
                       'Ponha uma cabeça de farejador num porco. Dê um cartão de Garimpo em solo novo e aguarde o primeiro achado.'),
    'redundancy': ('When a seconded body dies, its collar launches the head. Leave the canopy room to land on solid ground.',
                   'Se o corpo destacado morrer, a coleira ejeta a cabeça. Deixe espaço para o paraquedas pousar em terra firme.'),
    # Research Division
    'staff_number': ('Get a creature on file by sampling or hiring it. A staff number is free. Wages are a separate matter.',
                     'Cadastre uma criatura ao colher uma amostra ou contratá-la. A matrícula é gratuita. O salário é outra questão.'),
    'out_for_blood': ('Draw 10 samples yourself. Try several cows or return to the same head on different days.',
                      'Colha 10 amostras pessoalmente. Procure várias vacas ou volte à mesma cabeça em dias diferentes.'),
    'blood_bank': ('Use a Syringe on the same jarred head on seven different days. Leave it on its plinth. One sample per day.',
                   'Use a Seringa no mesmo pote com cabeça em sete dias diferentes. Deixe-o no pedestal. Uma amostra por dia.'),
    'complete_census': ('Check the Staff Directory for missing samples. Sample all 77 listed species. New Arrivals count separately.',
                        'Consulte o Cadastro de Pessoal. Colha amostras das 77 espécies da lista. Recém-chegados contam à parte.'),
    'carbon_dated': ('Brush suspicious gravel in trail ruins for a chance at a Fossilised Sample. Spin it in a Centrifuge.',
                     'Escove cascalho suspeito nas ruínas da trilha. Se achar uma Amostra Fossilizada, use a Centrífuga.'),
    'before_records_began': ('Brush suspicious sand in a warm ocean ruin for a sniffer egg. Hatch it inside your Time Clock site.',
                             'Pincele areia suspeita nas ruínas de oceano quente. Choque o ovo de farejador na área do Relógio de Ponto.'),
    'legendary': ('Spin dragon’s breath in a Centrifuge. Sequence the dragon fractions until Draconic Wings reaches 100%%.',
                  'Centrifugue bafo de dragão. Leia as frações de dragão no Sequenciador até chegar a 100%% em Asas Dracônicas.'),
    'made_to_order': ('Put a fresh cow DNA Fraction of quality 40 or better in the Body Printer’s Template slot. Print the host.',
                      'Use uma Fração de DNA fresca de vaca com qualidade 40 ou mais como Molde na Impressora de Corpos. Imprima o hospedeiro.'),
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
                       'Segure Pular numa Pipa carregada para voar. Acumule 30 segundos no ar com a mesma Pipa. Pousos são permitidos.'),
    'flight_deck': ('Land a Kite on top of a hovering happy ghast. Hold Jump to take off from its back.',
                    'Pouse uma Pipa sobre um ghast feliz pairando no ar. Segure Pular para decolar das costas dele.'),
    'parachute': ('A hit that wrecks your piloted mecha or leaves it below 10%% health ejects you. Leave room overhead.',
                  'Um golpe que destrua o mecha ou reduza sua vida a menos de 10%% ejeta o piloto. Deixe espaço acima.'),
    # Human Resources
    'constructive_feedback': ('Bring paper. Open the Time Clock’s Roster and press Review on a worker’s row to print a report.',
                              'Leve papel. No Quadro de Pessoal do Relógio de Ponto, aperte Avaliar na linha do funcionário para imprimir.'),
    'middle_management': ('Once an employee completes 1,000 tasks, review them at the Time Clock. Bring paper. Their new title is Team Lead.',
                          'Depois de 1.000 tarefas, avalie o funcionário no Relógio de Ponto. Leve papel. O novo cargo é Líder de Equipe.'),
    'promoted': ('Use a Surgical Saw on your Team Lead with an empty jar in your off hand. Also earn Board Meeting in either order.',
                 'Use a Serra no Líder de Equipe com um pote vazio na outra mão. Ganhe também Reunião do Conselho. A ordem é livre.'),
    'restructuring': ('Sneak and use a Clipboard on your worker twice within three seconds to let them go.',
                      'Agache e use a Prancheta no funcionário duas vezes em três segundos para dispensá-lo.'),
    'field_work': ('Give a staff sniffer a Survey card with fresh soil and a Drop-Off chest. Wait for the first delivery.',
                   'Dê ao farejador da equipe um cartão de Garimpo com solo novo e um baú de Entrega. Aguarde a primeira entrega.'),
    'hieroglyphics': ('Mark a Drop-Off with a pictogram. Give a zombie a Sorting card. Put a matching item at Pick-Up.',
                      'Marque a Entrega com um pictograma. Dê um cartão de Triagem ao zumbi e deixe um item correspondente na Coleta.'),
    'scouted': ('Feed a sniffer head. Use your Staff Lanyard to hire a creature it points out within five minutes.',
                'Alimente a cabeça de um farejador. Em até cinco minutos, use o Crachá para contratar a criatura que ela indicar.'),
    'industrial_action': ('After week one, two eligible workers unpaid for two dawns can strike. Interns sit this one out.',
                          'Após a primeira semana, dois funcionários sem paga por dois amanheceres podem fazer greve. Estagiários não aderem.'),
    'collective_bargaining': ('Ask the Union Rep with an empty hand. Put back pay in the Pay Drawer, then give the Rep cake.',
                              'Use a mão vazia no Representante Sindical. Ponha os atrasados na Gaveta de Pagamento. Dê um bolo ao representante.'),
    'corporate_wellness': ('Ride a host onto a Treadmill and sneak to get off. Power a machine touching the end near you.',
                           'Monte num hospedeiro, suba na Esteira e agache para descer. Alimente uma máquina encostada na ponta mais próxima.'),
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
                'Coloque um Suporte de Funcionário numa máquina. Para preencher a vaga, use nele o pote com a cabeça de um aldeão.'),
    'headhunter': ('Keep an empty jar in your off hand when using the Surgical Saw. Collect heads from 25 different species.',
                   'Ao usar a Serra Cirúrgica, leve um pote vazio na outra mão. Colete cabeças de 25 espécies diferentes.'),
    'pay_grade': ('Pay a placed cow head with wheat or a pig head with a carrot. Villagers prefer to trade.',
                  'Pague uma cabeça de vaca no pedestal com trigo ou uma de porco com cenoura. Aldeões preferem negociar.'),
    'green_fingers': ('Plant a torchflower in a flower pot within four blocks of a staff head. Check morale at dawn.',
                      'Plante uma plantocha num vaso a até quatro blocos de uma cabeça da equipe. Confira o moral ao amanhecer.'),
    'let_them_eat_cake': ('Give cake to an employee with an active Grievance to raise morale and settle it. Keep the receipt.',
                          'Dê um bolo ao funcionário com uma Queixa Formal em aberto para melhorar o moral e encerrar o caso. Guarde a nota.'),
    'board_meeting': ('Seat five jarred heads in a Cerebral Array. Add Nutrient Broth and stay within 16 blocks.',
                      'Coloque cinco potes com cabeças na Matriz Cerebral. Abasteça com Caldo Nutritivo e fique num raio de 16 blocos.'),
    'brain_trust': ('Reach 500 FE/t in a fed Array. Try five Wither Skeleton heads. Stay within 16 blocks.',
                    'Gere 500 FE/t na Matriz com caldo. Tente cinco cabeças de esqueleto-wither. Fique num raio de 16 blocos.'),
    'lunch_is_served': ('Set a Jarred Head on a block. Use a Nutrient Broth Bucket on its plinth to fill the bowl.',
                        'Coloque uma Cabeça no Pote num bloco. Use um Balde de Caldo Nutritivo no pedestal para encher a tigela.'),
    'neighbourhood_watch': ('Fit a cow head to a powered Turret Pedestal. Let it spot a hostile mob and sound the alarm.',
                            'Instale uma cabeça de vaca num Pedestal de Torreta com energia. Aguarde o alarme ao avistar uma criatura hostil.'),
    'nose_for_trouble': ('Fit a sniffer head to a powered Turret Pedestal. Let it detect a hostile mob behind a wall within 12 blocks.',
                         'Ponha a cabeça de farejador no Pedestal de Torreta com energia. Ela detecta hostis atrás de paredes a até 12 blocos.'),
    'socket_pulse': ('As a jar, enter a Neural Socket. Scroll to select a face, then press Ability to send a redstone pulse.',
                     'No pote, entre no Soquete Neural. Role para escolher a face e aperte Habilidade para emitir um pulso de redstone.'),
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
    'tooltip.headinajar.pile.details': (
        'Hold Shift for fuel values and redstone.',
        'Segure Shift para ver valores de combustível e redstone.'),
    'tooltip.headinajar.pile.queue': (
        'Takes as much of your held stack as fits. Split it to feed less.',
        'Aceita o que couber da pilha na mão. Divida-a para usar menos.'),
    'message.headinajar.satchel_pickup': (
        'Hold %1$s. %2$s + %3$s to set down.',
        'Segure a %1$s. %2$s + %3$s para soltar.'),
    'item.headinajar.head_satchel.how': (
        'With the satchel in your inventory, press Use on your jar to pick it up. To set it down, select the satchel and use it while sneaking.',
        'Com a bolsa no inventário, aperte Usar no pote para pegá-lo. Para pôr o pote no chão, selecione a bolsa e use-a agachado.'),
    'tooltip.headinajar.clarity.start': (
        'Mix 1 iron ingot, bone meal and coal or charcoal. Smelt the blend.',
        'Junte 1 lingote de ferro, farinha de osso e carvão mineral ou vegetal. Funda a mistura.'),
    'tooltip.headinajar.clarity.blend': (
        'Smelt and collect the steel. Press %s for Orientation Day.',
        'Funda e pegue o aço. Aperte %s para ver Dia de Integração.'),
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
        'Sem kit, feche o inventário e esvazie as mãos. Em até 15 segundos, agache e use o cadáver para recolocar a cabeça. Você perde o pote e mantém os módulos.'),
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
    new('stockroom', 'lens', {
        'optics': have('lens'),
        'seal': have('minecraft:slime_ball', 'minecraft:honeycomb', 'life_support_jar', 'suture_kit')}, 'root')
    new('paid_training', 'minecraft:tripwire_hook', {'done': event('paid_training')}, 'branch')
    changes['paid_training']['display']['hidden'] = True
    new('contingency', 'suture_kit', {'kit': have('suture_kit')}, 'packing_list')
    # The mule's host is provided by Brazil Legends. Don't leave an impossible challenge on the base tab.
    existing('mula')['neoforge:conditions'] = [
        {'type': NS + 'registered', 'registry': 'entity_type', 'id': 'brazil_legends:headless_mule'}]
    new('packing_list', 'collar_cam', {item: have(item) for item in
        ('life_support_jar', 'relay_goggles', 'collar_cam')}, 'steel')
    # Recipe access and earned milestones are separate. Keep this marker display-free, including
    # for visitors using a shared Gantry. Reuse the same access conditions as its equipment recipes.
    access = json.loads((folder / 'workshop/outfitting.json').read_text(encoding='utf-8'))['criteria']
    changes['workshop/gantry'] = {'criteria': {key: access[key] for key in ('placed', 'opened')},
                                  'requirements': [['placed', 'opened']]}

    # Keep the previous criterion names as alternatives so existing credits survive a reload.
    new('departments', 'minecraft:compass', {
        'tool': event('first_sample'), 'opened': event('boarded'), 'placed': event('head_stationed'),
        'hired': event('non_human_resources'), 'read': event('gene_read'), 'built': event('assembled')
    }, 'steel', True)
    new('jar_life', 'life_support_jar', {'done': event('separated')})
    new('personnel', 'staff_lanyard', {'tool': {'trigger': 'minecraft:impossible'},
                                     'hired': event('non_human_resources')}, any_of=True)
    new('laboratory', 'syringe', {'tool': event('first_sample'), 'read': event('gene_read')}, any_of=True)
    new('head_office', 'surgical_saw', {'tool': event('head_stationed')})
    new('first_sample', 'blood_sample', {'sample': event('first_sample')}, 'laboratory')
    new('gene_read', 'dna_fraction', {'sample': event('gene_read')}, 'first_sample')
    new('gantry', 'assembly_gantry', {'placed': event('assembled'), 'opened': event('boarded')}, any_of=True)

    # A sample, a hire and placing a head all create personnel files. Filing alone opens no other career.
    for key in (*CAREERS, 'staff_number'):
        display = existing(key)['display']
        display.pop('background', None)
        display['hidden'] = True
    # The actual experiment (or the employee number memo) already tells the player what happened.
    for key in ('departments', 'laboratory', 'personnel', 'gantry', 'staff_number'):
        existing(key)['display'].update(show_toast=False, announce_to_chat=False)
    # A normal crafting table, the starter book and vanilla loot never put anyone on the payroll.
    # Keep 'arrived' so old worlds retain their credit. Don't toast twice on a direct steel pickup.
    orientation = existing('root')
    orientation.pop('parent', None)
    orientation['criteria'] = {'arrived': have('surgical_steel_blend', 'surgical_steel_ingot', 'lens',
        'life_support_jar', 'galvanic_pile', 'separation_chair', 'saline_bottle', 'collar_cam', 'relay_goggles')}
    orientation['display']['background'] = 'minecraft:textures/block/white_terracotta.png'
    orientation['display']['show_toast'] = False
    for key in ('steel', 'saline'):
        existing(key)['display']['announce_to_chat'] = False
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
