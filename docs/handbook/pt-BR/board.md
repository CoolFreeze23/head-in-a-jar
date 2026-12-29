[Head in a Jar](../../../README.pt-BR.md)  /  [Manual do jogador](README.md)  ·  [English](../en/board.md)

# Conselho de Administração: cabeças no trabalho

Instale uma cabeça num pedestal, numa matriz, num suporte ou num soquete.

[Pedestal de Torreta](#pedestal-de-torreta) · [Matriz Cerebral](#matriz-cerebral) · [Suporte de Funcionário](#suporte-de-funcionário) · [Soquete Neural](#soquete-neural)

Uma cabeça é valiosa demais para desperdiçar. Serre uma com um pote vazio na outra mão (veja a Serra Cirúrgica) e a
**Cabeça no Pote** encontra trabalho aqui. **Use** um bloco segurando a cabeça para encaixá-la; **Use** de mão vazia
para retirá-la.

## Pedestal de Torreta

![Um Pedestal de Torreta segurando o pote de uma cabeça de blaze na sua morsa de latão gira até um zumbi a nove blocos e atira; as bolas de fogo fazem um arco, o zumbi pega fogo e cai](../../images/turret_vise.gif)

*O Pedestal de Torreta gira na direção de um zumbi. Encaixe uma Cabeça no Pote no pedestal e ligue a energia.*

O **Pedestal de Torreta** tem dois blocos de altura. Na fileira de cima, coloque um funil entre dois lingotes de ouro. No meio, ponha um ejetor entre dois Lingotes de Aço Cirúrgico. Embaixo, coloque redstone entre mais dois Lingotes de Aço Cirúrgico.

Instale uma **Cabeça no Pote** no pedestal para vigiar um raio de 16 blocos. A cabeça usa os ataques da criatura. O pedestal consome **1 FE/t** em vigília e **10 FE/t** enquanto tem um alvo. Retire a cabeça para interromper o consumo. O pedestal armazena 40.000 FE e recebe até 2.000 FE por tique.


| Cabeça | Ataque | A cada |
|---|---|---|
| Esqueleto | flecha; precisa de flechas num baú ou outro recipiente embaixo ou ao lado do pedestal. Sem elas, estala e espera | 1 s |
| Errante | flecha com lentidão (10 s) | 1 s |
| Pantanoso | flecha com veneno (5 s) | 1 s |
| Blaze | bola de fogo | 1,5 s |
| Guardião, Guardião-ancião | trava a mira por 2 s, depois um laser de 6 de dano (3 corações) | 3 s |
| Creeper | explode quando um hostil chega a 3 blocos; a cabeça se gasta | uma vez |
| Zumbi, Cascoso, Afogado | morde com 4 de dano a até 2,5 blocos | 1 s |
| Golem de Neve | bola de neve; lentidão no que acerta | 0,5 s |
| Bruxa | poção arremessável de Fraqueza | 3 s |
| Invocador | uma fileira de presas rumo ao alvo | 3 s |

Só atira em criaturas hostis que consegue ver, as mais próximas primeiro: nunca através de parede. Nunca mira no dono
(quem o colocou), em outros jogadores (a menos que o servidor ative `pvpTurrets`, e aí só em jogadores fora da equipe
do dono), em bichos domesticados, aldeões, golens de ferro ou na equipe do dono, e suas flechas, bolas de fogo, poções,
presas e rajadas passam por cima de todos eles.

O pote da cabeça fica em tamanho real na morsa do suporte, que abre para uma Campânula de Excesso, S ou M. Sem nada
para atirar, varre 60 graus para cada lado da frente; com um alvo,
gira até ele e se inclina para mirar; sem energia, murcha. Cada tiro dá um coice no cano, e cada cabeça tem o seu: o
blaze se prepara com uma chama na boca do cano, o zumbi dá uma cabeçada, o creeper chia, o invocador acena com a
cabeça. A trava de mira de um guardião aparece como um raio de guardião saindo da boca do cano até o alvo, esquentando
de um roxo frio para amarelo ao longo dos dois segundos, enquanto colchetes se fecham sobre o alvo, âmbar, depois
vermelho; um anel pisca quando o laser acerta.

**Vigias.** Qualquer outra cabeça também serve: "Cabeça de Vaca não ataca. Vai vigiar e dar o alarme." Um Vigia não
causa dano. Procura um hostil uma vez por segundo, pelas mesmas regras, e enquanto houver um à vista dá o alarme
próprio da espécie (um mugido, um cacarejo) com um duplo plim ("Vigia dá o alarme") a cada 5 segundos, faz o hostil
brilhar para todo mundo por 5 segundos, vira para ele e diz uma frase sobre o pote na primeira vez; o soro dele se
agita. 1 FE/t vigiando, 2 FE/t em alarme. O valor de servidor `heads.lookouts` desliga os Vigias (e a antiga recusa do
porco volta). Só o empregador e quem ele autoriza podem retirar uma cabeça que tem empregador.

![Dois Pedestais de Torreta com uma Pilha Galvânica entre eles, um comparador e uma lâmpada de redstone atrás do da esquerda: um zumbi chega de longe, o Vigia vaca diz "Muu! Intruso na cantina." sobre o pote, o zumbi brilha e a lâmpada acende; a cabeça de esqueleto ao lado atira até o zumbi cair, e a lâmpada apaga](../../images/lookout.gif)

*Um Vigia vaca dando o alarme enquanto a cabeça de esqueleto ao lado cuida dos tiros; o comparador dele acende a
lâmpada.*

**O focinho.** Uma cabeça de farejador é um Vigia que fareja: dá o alarme pelo mais próximo entre um hostil que ela vê
a até 16 blocos e um que ela fareja a até 12, através de paredes, até os invisíveis. Nunca fareja jogadores ("Não
fareja colegas. O RH pediu encarecidamente."). O primeiro hostil que ela acha sem ver manda um memorando e a conquista
**Faro para Encrenca**.

**O comparador.** Um comparador encostado em qualquer uma das duas células de um Pedestal de Torreta lê **15** enquanto
o Vigia está em alarme ou a cabeça tem um alvo, e por 2 segundos depois; 0 no resto do tempo.

Recusas (o suporte balança a cabeça): "Uma torreta precisa de cérebro. Encaixe uma Cabeça no Pote.", "Esta torreta já
tem cabeça (Esqueleto). Tire à mão primeiro." Encaixar uma cabeça de arqueiro sem flechas ao alcance avisa "Sem flechas
ao alcance. Ponha um Baú delas embaixo."; uma cabeça de creeper avisa "Cabeça de creeper explode uma vez e acabou.
Escolha o lugar."

## Matriz Cerebral

![Uma Matriz Cerebral de três blocos por três em três degraus, nove cabeças em potes de tamanho real (entre elas a de um aldeão, a de um creeper e a de um porco): o martelo na mesa do presidente desce, os cartões dos membros sobem verdes ou vermelhos um depois do outro e depois se recolhem](../../images/cerebral_array_jury.gif)

*Uma Reunião do Conselho numa Matriz Cerebral: o martelo desce e os membros votam.*

**Matriz Cerebral:** um Pote de Suporte Vital entre dois Lingotes de Aço Cirúrgico, Chips Sinápticos em cima e embaixo,
Fio de Neurocobre nos cantos. Uma bancada de júri três por três em três degraus, cada membro no próprio pote em tamanho
real, a mesa do presidente em cima. Precisa de três por três livres e quatro de altura: "A Diretoria precisa de três
por três livres, quatro de altura. Não é corredor."

Até nove cabeças no pote geram FE pensando muito, muito forte em caldo. **Use** para abrir o rack: nove espaços para
cabeças e um décimo para o **Núcleo da Sala de Reuniões**. Cabeças e o Núcleo só entram à mão. Cada cabeça bebe 1 mB
de **Caldo Nutritivo** por segundo; **Use** um balde de caldo na Matriz ou abasteça por cano (tanque de 8.000 mB,
mostrado na urna). Sem caldo, sem energia.

**A Galeria.** Uma cabeça numa Campânula de Excesso senta só na Galeria, o centro da última fila, uma de cada vez, e só
com as duas cadeiras ao lado vagas; enquanto ela está lá, essas cadeiras ficam retiradas, com uma placa em cada.
"Assento retirado enquanto há campânula na Galeria. Não se apoie na placa." Uma cabeça reduzida na admissão não é
campânula e senta em qualquer lugar.


| Cabeça | FE/t |
|---|---|
| Zumbi, Cascoso, Afogado | 20 |
| Aldeão, Aldeão Zumbi, Mercador Ambulante | 40 |
| Bruxa, Piglin, Piglin Bárbaro | 60 |
| Enderman | 80 |
| Esqueleto Wither | 100 |
| Invocador | 120 |
| Qualquer outra criatura no pote | 10 |
| Cabeça de Dragão (com o Núcleo da Sala de Reuniões) | 300 |

- Alimentadas, as cabeças se aprumam e balançam um pouco, e o presidente ergue o martelo a cada poucos segundos; sem
  comida, elas murcham.
- Cinco cabeças ou mais fazem uma **Reunião do Conselho**: produção +10%, e a cada cinco minutos uma votação: o martelo
  desce, as placas dos jurados viram uma a uma, e o resultado é anunciado a todos num raio de 32 blocos: "[Reunião do
  Conselho] Moção: plano odontológico. Aprovada por 4 a 1." Uma moção só é aprovada quando os votos a favor superam os
  contra (empate não basta), e a frase avisa quando ela cai: "[Reunião do Conselho] Moção: um piquenique da equipe.
  Rejeitada: 1 a favor, 4 contra." Dá para ouvir o Conselho murmurando.
- **Almoço mais longo.** Se a moção passar, esta Matriz poupa 1 mB de caldo por segundo por 60 segundos enquanto houver pelo menos cinco cabeças. O desconto vem após os do fazendeiro e da vaca e não acumula. O consumo mínimo é de 1 mB/s.
- **Outras atas.** Se o plano odontológico, os jardins ou o musgo ganharem a votação, aguarde a decisão. Só o almoço mais longo reduz a conta do caldo.
- **Antiguidade.** Uma cabeça de farejador no Conselho decide um empate: "Aprovada pelo voto de minerva do membro mais
  antigo." ou "Rejeitada. O membro mais antigo se absteve do progresso." (com dois farejadores, o menor número de
  funcionário; o Funcionário Nº 0000 é sempre o mais antigo). Enquanto ela está sentada, duas moções dela entram na
  pauta: "tombar o musgo como patrimônio histórico" e "restaurar os jardins de antigamente".
- **Com o Vanilla Backport**, mais duas moções entram na pauta, "um dirigível da empresa" e "um lugar na janelinha
  para cada pote", e um Diretor de Felicidade no Conselho faz 40 FE/t em vez de 20 enquanto chove ou neva na Matriz.
- **Com golens de cobre** (Vanilla Backport), mais três: "automatizar o refeitório", "antiferrugem para todos" e "uma
  estátua do presidente". Quando a moção do presidente é aprovada, a estátua de golem de cobre mais próxima a até 32
  blocos do Conselho se vira de frente para ele numa nuvenzinha: "[Reunião do Conselho] Uma estátua foi encontrada e
  virada de frente para o Conselho." (ou "Já estava de frente para o Conselho. Sempre esteve.", ou "Nenhuma estátua
  foi encontrada. O presidente foi informado por escrito.").
- A **Cabeça de Dragão** é a vanilla. Não gera nada sem um Núcleo da Sala de Reuniões, e só uma se senta à cabeceira da
  mesa: uma segunda não gera nada.
- A Matriz comporta 500.000 FE e empurra energia para todas as máquinas encostadas na metade de baixo. A tela mostra o
  caldo, os FE/t e as cabeças.
- Conquistas: **Reunião do Conselho** (cinco cabeças trabalhando) e **Cérebros da Empresa** (500 FE/t).

**Núcleo da Sala de Reuniões:** quatro blocos de ouro, quatro Chips Sinápticos e uma Estrela do Nether. Faz uma coisa
só: deixa a Cabeça de Dragão assumir a presidência.

**Balde de Caldo Nutritivo:** um balde de água, sopa de beterraba, ensopado de cogumelos e açúcar, sem formato.

## Suporte de Funcionário

![Um Suporte de Funcionário, uma baia de dois blocos com a cabeça de um aldeão num pote de tamanho real sobre a mesa: o fone sai da divisória, fica junto do pote enquanto ele reclama e é desligado de novo](../../images/employee_mount_cubicle.gif)

*Um aldeão no seu Suporte de Funcionário pega o telefone para reclamar.*

**Suporte de Funcionário:** quatro Lingotes de Aço Cirúrgico e dois lingotes de ferro: um lingote de aço em cada canto
de cima, um lingote de ferro entre dois de aço na fileira do meio, um lingote de ferro embaixo, no centro. Uma baia
de dois blocos de altura: mesa, divisória, telefone, carimbo e luminária, o aldeão no pote de verdade. Precisa do
bloco de cima livre: "Sem espaço acima. Precisa de dois blocos de altura."

Pendure numa máquina: segure **Agachar** enquanto **Usa** na máquina (sem Agachar, uma máquina com tela abre em vez
disso, como um baú quando você coloca um bloco encostado nele). Depois **Use** o suporte com um aldeão no pote. O
aldeão trabalha para aquela máquina por uma esmeralda por dia, tirada de qualquer baú ou recipiente encostado no
suporte (não na máquina). **Use** o suporte para ver como ele está ("Bibliotecário: trabalhando, salário em dia");
**Agachar** e **Usar** de mão vazia o retira. Só aldeões se candidatam: "Vagas de funcionário só para Aldeão no pote."
A primeira contratação rende **Funcionário do Mês**.

Funcionários pagos carimbam formulários na mesa, dão uma olhada em volta de vez em quando e deixam a esmeralda do dia na
bandeja; o pagamento chega com um tilintar. Funcionários sem salário dão metade do bônus, baixam a cabeça e, a cada dois
minutos, pegam o telefone para reclamar ("Me prometeram plano odontológico."). Três dias sem salário e eles viram para a
parede. Bobos não fazem nada, nunca recebem e reclamam mesmo assim.


| Profissão | Trabalha em | Pago | Sem salário |
|---|---|---|---|
| Bibliotecário | Sequenciador de DNA (Auto) | precisão de 90% | 75% |
| Clérigo | Emendador de Genes | estabilidade +10 | +5 |
| Açougueiro | Pote de Sanguessugas | amostras com qualidade x1,5 | x1,25 |
| Agricultor | Matriz Cerebral | metade do caldo | três quartos |
| Flecheiro | Pedestal de Torreta | atira 25% mais rápido | 12,5% |
| Pedreiro | Cadeira de Separação | desgaste da lâmina de 3 por operação em vez de 5 | 4 |
| Armoreiro, Armeiro, Ferramenteiro | reparo no Pórtico de Montagem | cada placa rende um terço a mais | cerca de um sétimo |
| Pescador | Misturador de Soro | 25% mais rápido | 12,5% |
| Cartógrafo | Mastro Retransmissor | alcance +50% | +25% |

Pastores e coureiros não têm vaga na empresa. Uma máquina aceita um suporte em cada lado. Numa máquina de dois blocos,
um suporte conta encostado em qualquer uma das metades, virado para ela, ou em cima da máquina; a Cadeira de Separação e
o Pórtico de Montagem também aceitam um em cima.

## Soquete Neural

![Um pote conectado a um Soquete Neural: as barras de canal nas laterais e as faixas acendem e mudam conforme as saídas são ajustadas](../../images/neural_socket.gif)

*Um pote se conectando a um Soquete Neural: como pote, **Use** o soquete.*

**Soquete Neural:** redstone nos cantos, Chips Sinápticos em cima e embaixo, Fio de Neurocobre dos dois lados de um
Lingote de Aço Cirúrgico. Um bloco de altura. Não precisa de energia.

Seus seis canais de redstone aparecem como barras acesas, um por face: nos quatro lados, uma faixa sob a tampa (cima) e
no pé (baixo). Quando um pote se conecta, ou uma cabeça é encaixada, as garras sobem em volta do pote, o plugue entra
nele por baixo e as barras acendem uma vez, em sequência.

**Conecte-se você mesmo.** Na forma **pote**, **Use** o soquete vazio. Você se senta em cima na forma **soquete** e
controla seis canais de redstone, um por face:

- **rolar** escolhe uma face; **Secundária** passa para a próxima;
- as teclas da barra de atalhos definem o nível daquela face, 1 o mais baixo (nível 1) e 9 o máximo (15); 0 desliga. A
  barra de atalhos fica onde estava;
- **Habilidade** envia um pulso de força total nela (o primeiro rende **Pode Perguntar**);
- **Agachar** com **Menu do pote** desconecta: "Desconectado. De volta a um pote comum."

O HUD mostra a saída de cada face e o sinal que ela recebe, quantos itens há nos inventários encostados e quão cheios
estão os tanques encostados. Você não pode se mover nem usar coisas enquanto está conectado: "Conectado ao soquete.
Agache com a tecla do menu do pote para sair." Se o soquete for quebrado ou você for afastado: "O soquete soltou. De
volta a um pote comum."

**Ou deixe uma cabeça de criatura comandar.** Uma cabeça no pote roda um programa fixo nas seis faces:


| Cabeça | Programa |
|---|---|
| Zumbi, Cascoso, Afogado | um relógio de 1 Hz: ligado meio segundo, desligado meio segundo |
| Aldeão | uma escada, de 1 a 15 em oito degraus, um degrau a cada meio segundo |
| Enderman | sinal máximo enquanto qualquer jogador a até 16 blocos olhar diretamente para ela |

Outras cabeças não têm programa: "Cabeça (Porco) sem programa. Tente zumbi, aldeão ou enderman." Um soquete com
alguém conectado: "Steve está conectado. Espere desconectar." Na recusa, as garras abertas dão um pulinho, ou as
fechadas batem os dentes.

---

← [Dar um serviço de mesa](desk-jobs.md) · [Manual do jogador](README.md) · [Contratar e definir rotas](workforce.md) →
