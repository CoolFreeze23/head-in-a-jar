[Head in a Jar](../../../README.pt-BR.md)  /  [Manual do jogador](README.md)  ·  [English](../en/mecha.md)

# Divisão de Mechas

Monte uma estrutura no Pórtico de Montagem. Confira os limites de carga e calor antes de instalar mais módulos.

[O Pórtico de Montagem](#o-pórtico-de-montagem) · [Seu primeiro mecha](#seu-primeiro-mecha) · [Entrando e saindo](#entrando-e-saindo) · [Pilotagem](#pilotagem) · [O movimento de cada estrutura](#o-movimento-de-cada-estrutura) · [Braços em ação](#braços-em-ação) · [Energia, calor e massa](#energia-calor-e-massa) · [Dano e reparo](#dano-e-reparo) · [O Paraquedas Dourado](#o-paraquedas-dourado) · [Passageiros e o Compartimento de Carga](#passageiros-e-o-compartimento-de-carga) · [Confiança](#confiança) · [Portas Genéticas](#portas-genéticas) · [Estruturas](#estruturas) · [Módulos](#módulos)

Um pote sozinho é uma carreira modesta. Um pote num mecha é alta gerência. Você monta um mecha a partir de uma
**estrutura** e de **módulos** no **Pórtico de Montagem**, entra na cabine como pote, e o mecha cuida da caminhada, do
levantamento e, quando necessário, da reestruturação. Toda estrutura tem um movimento próprio em **Rodinhas**.

![Os onze de pé na grama em três fileiras, de frente para a câmera: atrás o Executivo, o Colosso e a Casa sobre Rodas; no meio a Pipa, o Rastejador, a Quimera e o Baluarte; na frente o Andador Aranha, o Rover, o Brutamontes e o Saltador](../../images/mecha_row.png)

*As oito estruturas e os três cascos.*

## O Pórtico de Montagem

O **Pórtico de Montagem** monta, desmonta, repara e carrega mechas. O mecha fica **em cima do bloco**: o Pórtico é a
plataforma.

- **Receita** (bancada de trabalho, com formato): 2 Fio de Neurocobre, 1 Chip Sináptico, 2 Lingote de Aço Cirúrgico,
  1 Bigorna e 3 **Placa de Mecha** (linha de cima fio, chip, fio; linha do meio aço, bigorna, aço; linha de baixo três
  placas).
- **Energia:** armazena 100.000 FE e recebe até 5.000 FE por tick de qualquer lado. Não fornece nada.
- **Automação:** um funil ou cano pode manter abastecido o espaço de Placa de Mecha por cima ou pelos lados. Os espaços
  de estrutura e de módulos são só seus.

O Pórtico é um pedestal creme com um prato giratório listrado em cima e um braço de solda articulado, de luminária de
mesa, dobrado atrás dele, com a cabeça de latão apoiada num encaixe. A lâmpada segue o padrão de toda máquina da empresa:
verde quando ele tem 10.000 FE ou mais, âmbar enquanto há uma estrutura estacionada na plataforma, âmbar pulsante
enquanto monta, repara, desmonta ou carrega, fraca e pulsante quando falta energia, apagada quando vazio, e vermelha
quando recusa. Abra a tela e a cabeça se ergue e olha para você.

**Placa de Mecha** sai de 2 em 2 a partir de 8 Lingote de Aço Cirúrgico em volta de 1 Bloco de Ferro. Vai no Pórtico,
na maioria das estruturas e em muitos módulos, e é com ela que se remenda um mecha (veja *Dano e reparo*).

**Use** o Pórtico para abrir a tela. Na prévia, o Pórtico indica uma etapa por vez. Se pedir pernas, passe o cursor sobre a instrução para ver quais módulos permitem andar. Um contorno vermelho indica um módulo no lugar errado.

- A estrutura vai no espaço de cima à esquerda, a Placa de Mecha logo abaixo. Depois vêm até 16 espaços de módulo, em
  fileiras de seis. Só ficam abertos tantos espaços quantos a estrutura tiver; o resto fica cinza. Cada espaço aberto
  tem a cor do seu tipo (Pernas verde, Costas azul, Núcleo amarelo, Torso cinza, Braço vermelho, Sensor roxo) e aceita
  um módulo desse tipo. Coloque a estrutura primeiro.
- A tela soma a massa contra a capacidade de carga da estrutura (em vermelho quando passa) e o consumo fixo de energia
  em FE por tick. Acima de 125% da capacidade, ela mostra, por exemplo, "807/350 kg: travado", e a dica explica: "Acima
  de 125% da carga os servos travam: fica de pé, mas não anda. Tire um módulo."
- **<** e **>** escolhem um espaço de módulo (contornado em amarelo). **-** e **+** movem o controle deslizante desse
  módulo em 10%, de 0 a 100% (módulos novos começam em 50%). A regulagem fica guardada no próprio módulo. Um módulo sem
  controle: "... não tem ajuste. Escolha outro módulo."
- **Montar** gasta 10.000 FE: uma sirene, o braço recua e se afasta, e meio segundo depois o mecha **se monta sozinho
  em cima do Pórtico** enquanto o braço avança e solda cada módulo no lugar, numa chuva de faíscas, à medida que ele
  chega (num Colosso ou num Executivo o braço é telescópico: o braço e o antebraço deslizam para fora sobre aço tão
  grosso quanto o próprio braço para alcançar os ombros, com um curso hidráulico na ida e na volta; um Colosso recebe
  por último o ponto de fixação do ombro esquerdo, depois que o prato giratório vira esse ombro para o braço). O prato
  giratório gira a estrutura para alcançar o lado de lá e depois a vira de frente para quem apertou Montar: dez
  segundos para a maioria das estruturas, onze para uma Quimera, doze para um Executivo e dezesseis para um Colosso,
  cada módulo instalado encaixando na sua vez ("Módulo encaixa"). O dono é você. A bateria começa com o que sobrar no
  Pórtico depois dos 10.000 FE, até o tamanho da bateria, então um mecha novo tem no máximo 90.000 FE. Uma estrutura que
  guardou soros de um mecha anterior (uma Quimera, um Executivo ou qualquer estrutura que tinha uma Porta de
  Biointegração) os devolve ao lugar. Montado acima da trava, você é avisado: "807/350 kg: pesado demais para andar.
  Tire um módulo." Entrar antes de a montagem terminar pula o resto dela.
- **Desmontar** (três segundos de braço trabalhando com uma chave inglesa, terminando em "Mecha desmontado") devolve o
  mecha da plataforma aos espaços: estrutura, módulos com suas regulagens e eventuais soros (guardados na estrutura, cuja
  dica diz "Guarda N soros"). A carga da bateria volta para o Pórtico, o quanto couber nos seus 100.000 FE; o resto se
  perde. **O conteúdo do Compartimento de Carga cai em cima do Pórtico**. Os espaços de estrutura e de módulos precisam
  estar vazios antes (a Placa de Mecha pode ficar). Um mecha remontado assim volta com a vida cheia.
- **Reparar** gasta Placa de Mecha do seu espaço, 20 de vida por placa, até o mecha da plataforma ficar inteiro. Um
  armeiro, ferreiro de armas ou ferramenteiro pago num Suporte de Funcionário virado para o Pórtico faz cada placa render
  um terço a mais (sem pagamento: um sétimo). O reparo também enche a bateria na hora, com o estoque do próprio Pórtico;
  depois o prato giratório apresenta a estrutura e o braço passa uma solda ao longo dela enquanto um cabo de carga sai do
  carretel, e o medidor da tela vai baixando.
- **Carregando na plataforma:** qualquer mecha em cima do Pórtico, pilotado ou estacionado, recebe dele até 5.000 FE
  por tick, então um Executivo vazio enche em uns 20 segundos enquanto o Pórtico for alimentado nesse ritmo.

O que o Pórtico diz quando não quer:

| Quando | Ele diz |
|---|---|
| sem estrutura | "Nenhuma estrutura para montar. Ponha uma no espaço da estrutura." |
| um aperto enquanto ainda trabalha | "O pórtico está trabalhando. Espere o braço se afastar." |
| blocos no espaço sobre a plataforma | "Algo ocupa o espaço sobre a plataforma. Libere para a estrutura." |
| blocos ao lado da plataforma onde ficaria a cabeça da estrutura (uma estrutura pode se projetar sobre qualquer coisa mais baixa) | "A cabeça da estrutura ficaria nos blocos ao lado da plataforma. Libere-os." |
| já há um mecha na plataforma | "Tem algo em cima do pórtico. Libere o topo primeiro." |
| uma estrutura que precisa de pernas não tem nenhuma que ande | "Esta estrutura não anda. Instale pernas que andem, como Pernas Hidráulicas." (Pernas Aracnídeas, Pernas de Pau, Saia Flutuante e Esteiras de Lava também andam) |
| menos de 10.000 FE | "A montagem precisa de 10 kFE. Alimente o pórtico." |
| a estrutura não consegue ficar de pé | "A estrutura não ficou de pé. Tente de novo." |
| nada na plataforma (Desmontar, Reparar) | "Nenhum mecha no pórtico. Estacione um em cima dele." |
| alguém está a bordo | "Tem alguém a bordo do mecha. Precisa sair antes." |
| o mecha é de outra pessoa | "Esse mecha não é seu. O dono pode confiar em você." |
| Desmontar com os espaços ocupados | "Os espaços estão cheios. Esvazie o pórtico primeiro." |
| Reparar sem Placa de Mecha no espaço | "Nada para consertar. Ponha Placa de Mecha no espaço de placas." (a bateria é completada mesmo assim) |
| Reparar um mecha inteiro sem nada para completar | "Saltador está em perfeita ordem. Nada a consertar." |
| botões de regulagem num espaço vazio | "Nada nesse espaço para ajustar. Escolha um módulo instalado." |

Estruturas e módulos usados no ar avisam que vão no Pórtico.

![A tela do Pórtico de Montagem: uma estrutura de Baluarte, seus módulos nos espaços, os botões Montar, Desmontar e Reparar, 775/800 kg e o controle de Passada](../../images/gantry.png)

![Pela frente e à direita, um Baluarte se desdobra sozinho no prato giratório do Pórtico de Montagem enquanto o braço do Pórtico avança para soldar cada peça no lugar; o prato o gira e ele fica de pé, pronto, com o braço afastado ao lado](../../images/gantry_build.gif)

*Montar: a estrutura se monta sozinha na plataforma enquanto o braço solda cada módulo no lugar.*

![Pela frente e à direita, um Colosso se monta sozinho no Pórtico de Montagem; o braço e o antebraço do braço do Pórtico deslizam para fora sobre aço tão grosso quanto o braço até a cabeça chegar ao peito e aos ombros do Colosso, soldando cada peça no lugar à medida que ela chega; depois o prato giratório vira a estrutura para o último módulo de ombro e o braço se dobra de volta](../../images/gantry_colossus.gif)

*Num Colosso ou num Executivo o braço se estende para alcançar os ombros.*

## Seu primeiro mecha

O mecha mais barato que anda:

1. Um **Pórtico de Montagem**, com energia, com pelo menos 10.000 FE (mais, se você quiser que a bateria comece com
   alguma coisa). O Chip Sináptico dele leva quartzo do Nether, então primeiro vem uma viagem ao Nether.
2. Uma **Estrutura do Saltador**: 1 Câmera de Colar, 2 Placa de Mecha, 3 Servo (Câmera de Colar no meio da linha de
   cima; placa, servo, placa na linha do meio; servos nos cantos de baixo).
3. **Pernas Hidráulicas**: 2 Servo, 4 Placa de Mecha. Uma estrutura montada sobre pernas precisa de pernas que andem, ou
   o Pórtico recusa.
4. Opcional, mas recomendável: uma **Pilha Galvânica Compacta** (energia, sempre) e um **Braço Broca** (algo para fazer
   com as mãos, que você não tem mais).

Estrutura no lugar, módulos no lugar, **Montar**. O Saltador se monta sozinho em cima do Pórtico e continua carregando
enquanto estiver sobre ele. Entre e ele inicializa: um autoteste, o jingle da empresa e "AUTOTESTE ... OK. N módulos
responderam."

## Entrando e saindo

- **Entrar:** como **pote**, **Use** o mecha. **Carregando sua cabeça**, **Use** o mecha: seu corpo fica de pé ali e o
  pote entra. Agora você é **piloto**. A tela diz "Segure **Agachar** e **Menu do pote** para sair".
- Só o dono, um jogador de confiança do dono ou um colega de equipe do dono (enquanto o dono estiver online) pode entrar:
  "Esse mecha é de outra pessoa. Peça para confiarem em você." Um mecha que já tem alguém dentro: "Alguém já está nesse
  corpo".
- **Sair:** segure **Agachar** e **Menu do pote** juntos por cerca de um segundo (a linha de status conta "Ejetando...
  N%", a não ser que já esteja mostrando um aviso). **Agachar** sozinho não tira você. **Menu do pote** sozinho abre o
  menu do pote, como sempre. A estrutura deixa você sair e você é posto atrás dela (ou ao lado, ou na frente, quando
  atrás está bloqueado) como um simples **pote**.
- Qualquer outra pessoa que **Usar** um mecha vê "Mecha: N kFE, H / M de vida", ou ocupa um assento de passageiro, se
  ele tiver um e estiver sendo pilotado.

## Pilotagem

| Ação | Na cabine |
|---|---|
| **Atacar** | o braço esquerdo. No Colosso ou no Executivo, também o ponto de fixação do ombro esquerdo. |
| **Usar** | o braço direito. No Colosso ou no Executivo, também o ponto de fixação do ombro direito. |
| **Rodinhas** | o movimento próprio da estrutura: veja *O movimento de cada estrutura*. |
| **Pular** | pula (não na Casa sobre Rodas, nem acima de 100% de carga); no ar, os Jatos de Salto; segurado, a Mochila Foguete, as asas da Pipa ou as Asas de Planador. Pendurado na linha de um Rastejador, segurado, solta mais linha. |
| **Agachar** | passa **Habilidade** e **Secundária** para os genes; num Rastejador agarrado a uma parede, solta |
| **Habilidade** | aciona o módulo utilitário selecionado (Bolsa do Ender, Morteiro de Fumaça, Lança-Mísseis, Bancada, Scanner de Minério) |
| **Secundária** | escolhe o próximo módulo utilitário |
| **Agachar** + **Habilidade** / **Agachar** + **Secundária** | acionam o primeiro / segundo gene ativo do mecha. Sem utilitário instalado, **Habilidade** e **Secundária** sozinhas os acionam. |
| **Trocar** | abre o Compartimento de Carga |

Seus cliques vão para os braços, nunca para o mundo. Cada braço age ao apertar, enquanto segurado ou ao soltar,
conforme o módulo. Um botão de braço sem nada instalado: "Nada instalado nesse braço. Instale um no Pórtico de
Montagem." Expelindo calor, os braços dizem "Expelindo calor. Os braços voltam quando esfriar."; com a bateria
descarregada, "Bateria descarregada. Estacione no Pórtico de Montagem para carregar." Sem nada em **Habilidade** nem em
**Secundária**: "Nenhum módulo utilitário instalado. Instale um no Pórtico de Montagem." O dano dos braços conta como
seu: regras de PvP, proteções de terreno e crédito por abates valem, e a escavação passa pelas mesmas verificações de
proteção que a sua.

O painel do piloto, na coluna do canto superior esquerdo, mostra o nome do mecha, o utilitário selecionado
("[**Habilidade**] Lança-Mísseis [**Secundária**] próximo"), a tecla do Compartimento de Carga se houver um, a vida,
"Bateria N kFE", "Calor N%", "Massa N / M kg" contra a capacidade de carga, cada braço na sua linha ao lado do controle
que o aciona ("Botão Esquerdo: Braço Broca", "Botão Direito: -", conforme você configurou **Atacar** e **Usar**), e
uma linha de status: "LIBERANDO VAPOR: espere esfriar", "SEM ENERGIA: estacione no Pórtico", "SOBRECARGA: servos
travados. Alivie no Pórtico de Montagem", "SEM PERNAS: instale pernas no Pórtico de Montagem", ou a contagem de ejeção.
Abaixo dela, um lembrete do que **Rodinhas** faz nesta estrutura ("**Rodinhas** ajoelha para o Cerco"). Um Colosso ou
Executivo acrescenta os ombros: "Ombros, com o braço de baixo  E: ...  D: ...". Com um **Bioscanner**, a criatura sob a
sua mira é lida em voz alta: "Vaca: 8 / 10 de vida, Sangue quente". Os genes ativos do mecha, se houver, aparecem
listados abaixo.

A câmera em terceira pessoa fica mais afastada nas estruturas maiores e gira em torno do topo da máquina, para que a mira
passe por cima do pote e não através do casco (o Saltador mantém o seu próprio olho como eixo). Primeira pessoa: pelos
olhos do próprio pote num Colosso, Executivo ou Quimera; na sua altura de olhos de sempre num Saltador, Baluarte, Casa
sobre Rodas ou Rastejador; de dentro do corpo da Pipa, com as peças que atrapalham sem ser desenhadas. Pousos, o aríete
da Casa sobre Rodas e os passos e as pás de Cerco do Colosso sacodem a câmera, a não ser que a opção de
fotossensibilidade esteja ligada.


## O movimento de cada estrutura

**Rodinhas** na cabine é o movimento característico da estrutura. Todo aperto recebe uma resposta: o movimento, ou a
recusa da estrutura (um dar de ombros, uma campainha, uma tossida do lançador de linha) e uma linha explicando o motivo.

| Estrutura | **Rodinhas** | Custo |
|---|---|---|
| **Saltador** | O **Protocolo Pogo**: segure para agachar ("PROTOCOLO POGO N%"), solte para saltar de 3 a 9 blocos conforme o tempo que segurou; olhe para cima para ganhar altura. Pousa com um baque e um anel de repulsão que não machuca nada. | 250 a 1.000 FE e 5 a 15 de calor, conforme a carga |
| **Baluarte** | **Trabalho Pesado**: ergue acima da cabeça o que estiver bem à sua frente (uma criatura até o tamanho de um cavalo, ou um bloco solto) e anda com ele. Aperte de novo para arremessá-lo para onde você olha ou, olhando para baixo, para baixá-lo à frente. | 500 FE por levantamento, 5 FE por tick segurando, 750 FE e 12 de calor por arremesso |
| **Colosso** | **Cerco**: parado, em chão firme e aberto, ele se ajoelha e crava as pás dos joelhos. Ancorado: sem repulsão, as armas dos ombros recarregam duas vezes mais rápido, ele perde calor com metade a mais de velocidade, e golpes pela frente caem 30%. Os braços ficam firmados e ele não pode andar nem virar. Aperte de novo para levantá-lo. | 10.000 FE para ajoelhar, 8 FE por tick mantido |
| **Executivo** | O **jingle premium**: ele ajeita a lapela, acena com a cabeça, e o jingle toca para todos ouvirem. Ele não levanta nada; ele delega. Seus quatro frascos de Porta Genética mostram os soros. | 20.000 FE (toca com o que sobrar) |
| **Casa sobre Rodas** | **Hora do Rush**, numa estrada: a bandeira de PREFERÊNCIA sobe num estalo e ela corre a 1,6 vez a velocidade por 4 segundos, com o para-choque tirando do caminho o que estiver à frente. Depois esfria por 10 segundos. | 3.000 FE e 8 de calor, depois 3 FE por tick |
| **Rastejador** | A **Linha de Içar**: dispara uma linha de segurança refletiva no bloco para onde você olha, a até 24 blocos. Segure para recolher, segure **Pular** pendurado para soltar mais linha, solte para balançar, toque **Rodinhas** para cortar. | 2.000 FE e 3 de calor por linha, 3 FE por tick recolhendo |
| **Pipa** | O **Içamento por Garras**, em voo: apanha a criatura logo abaixo (até o tamanho de uma ovelha) e a leva sob o quadril. Aperte de novo para soltá-la. | 625 FE por captura, 2 FE por tick carregando |
| **Quimera** | O **Enxerto**: até 5 segundos depois de um braço acertar uma criatura, o braço sobe até o rosto, ela fareja e engole, e fica com o gene daquela criatura por 60 segundos, com força total e sem ocupar Porta Genética. Enquanto isso, as veias correm na cor do sangue da criatura. | 2.000 FE, 1 Biogel (Compartimento de Carga ou seus bolsos), depois 3 FE por tick |

Os detalhes, e o que cada estrutura diz quando não quer:

- **Saltador:** precisa de pernas que andem, chão sólido e dois blocos livres acima. "Carga insuficiente para saltar.
  Recarregue no Pórtico de Montagem.", "Já está no ar. Pouse antes de saltar.", "Sem espaço para saltar. Procure céu
  aberto.", "Expelindo calor. As molas esperam esfriar." O pouso só empurra outros jogadores se eles confiarem em você
  (colegas de equipe contam), e o Saltador não sofre dano de queda do próprio salto.
- **Baluarte:** a pegada procura onde você olha, e o corpo se vira para lá enquanto os punhos avançam. Enquanto os punhos
  estão cheios, os braços esperam: "Mãos ocupadas. Arremesse ou baixe a carga antes." Ele recusa com "Nada ao alcance
  para erguer. Chegue bem perto.", "... passa do limite de carga. Tente algo do tamanho de uma vaca.", "... não é carga.
  Procure outra carga." (chefões), "... não autorizou o manuseio. Peça que confie em você." (um jogador que não confia
  em você e não é da sua equipe), "Sem espaço acima para carregar Vaca. Procure céu aberto." Ele solta sozinho com
  "Carga solta: o teto é baixo demais para carregá-la.", "Carga solta: sem energia para segurar." ou "Carga solta: os
  punhos expelem calor com o resto." Blocos seguem as regras da Telecinese, e um bloco arremessado pode ferir o que
  atingir. Areia e cascalho suspeitos ficam onde estão: "Isso é prova. Aqui jaz: pincele aqui mesmo."
- **Colosso:** "O Cerco começa parado. Pare primeiro.", "Sem apoio para o Cerco. Pouse primeiro.", "O Planejamento
  recusa obra na água. Ache chão seco.", "O chão não segura as pás. Ache chão firme.", "Sem espaço atrás para os apoios.
  Procure terreno aberto atrás." (ele precisa de 2,4 blocos livres de cada lado e 3,5 atrás), "Carga insuficiente para o
  Cerco. Recarregue no Pórtico de Montagem." Em Cerco, **Atacar** e **Usar** acionam só os ombros ("Os braços estão
  firmados no Cerco. Levante-o para usá-los."). Se a bateria acabar, ele se levanta: "Cerco desfeito: sem carga para
  mantê-lo." Saia dele no meio do Cerco, ou perca-o lá, e ele se levanta sozinho.
- **Executivo:** "O jingle ainda está tocando. Deixe terminar." Cada frasco se enche conforme a carga do seu soro, ganha
  a cor do tipo de gene que forma a maior parte dele e escurece enquanto esse gene descansa.
- **Casa sobre Rodas:** terra e grama, areia, neve, cascalho, folhas e lama são fora de estrada: "FORA DE ESTRADA: sem
  preferência na terra. Ache uma estrada." Fora isso: "ESFRIANDO: preferência de novo em N s.", "SEM ENERGIA para a
  Hora do Rush. Recarregue no Pórtico de Montagem.", "EXPELINDO CALOR: preferência suspensa. Espere esfriar." O aríete
  fere cada criatura uma vez por corrida (4 a 8, mais quanto mais rápido você estiver) e só empurra um jogador se ele
  confiar em você (colegas de equipe contam); máquinas e qualquer coisa sendo montada ficam em paz.
- **Rastejador:** "Nada onde prender a linha a 24 blocos. Mire numa parede.", "Carga insuficiente para a Linha de Içar.
  Recarregue no Pórtico de Montagem." A linha vai a 32 blocos no máximo: "Linha rompida: longe demais da ancoragem." ou
  "Linha perdida: a ancoragem cedeu." O Rastejador também sobe paredes e se segura nelas onde parar; **Agachar** solta.
  Numa parede, com a bateria descarregada ou expelindo calor, ele não consegue se segurar: "Sem energia para se segurar
  na parede. Recarregue no Pórtico de Montagem." ou "Expelindo calor: as pernas soltam a parede."
- **Pipa:** "As garras trabalham no ar. Decole antes.", "Nada embaixo para apanhar. Voe baixo sobre ele.", "... passa do
  limite aéreo. Tente algo do porte de uma ovelha.", "... não é correio aéreo. Procure outra encomenda.", "... não
  autorizou o manuseio. Peça que confie em você." (um jogador que não confia em você e não é da sua equipe). Uma
  encomenda que toca o chão é deixada ali; uma que engancha num bloco é solta ("Encomenda solta: ela enganchou em
  algo.").
- **Quimera:** "Nada provado ultimamente. Acerte algo e enxerte.", "... não tem gosto de nada útil. Tente outra
  criatura.", "... está acima do nosso salário. Enxerte algo comum." (genes Lendários), "Sem Biogel a bordo. Leve no
  compartimento ou com você.", "Um enxerto ainda está pegando (N s). Espere passar." O HUD mostra "Enxertado: ... (N s)"
  enquanto dura.

![Por trás e de lado, um Saltador se agacha nas molas, salta alto no ar e pousa mais adiante numa nuvem de poeira](../../images/hopper_pogo.gif)

*Saltador: segure **Rodinhas** para agachar, solte para saltar.*

![Por trás, um Baluarte ergue uma vaca acima da cabeça entre os punhos, segue andando com ela e a arremessa](../../images/bulwark_lift.gif)

*Baluarte: **Rodinhas** ergue o que está à frente; **Rodinhas** de novo arremessa.*

![Por trás, um Colosso se ajoelha em Cerco, com as pás dos joelhos mordendo a grama numa chuva de terra, e depois se levanta de novo](../../images/colossus_siege.gif)

*Colosso: **Rodinhas** parado ajoelha em Cerco; **Rodinhas** de novo o levanta.*

![Por trás, um Executivo toca o jingle premium ajeitando a lapela, com os frascos da Porta Genética ao lado da cabine](../../images/executive_jingle.gif)

*Executivo: **Rodinhas** toca o jingle premium.*

![Por trás, uma Casa sobre Rodas desce uma estrada de pedra com o escapamento estourando, tira uma vaca do caminho com o para-choque e segue em frente](../../images/wheelhouse_rush_hour.gif)

*Casa sobre Rodas: **Rodinhas** numa estrada para a Hora do Rush.*

![Por trás, um Rastejador dispara a linha de segurança listrada numa viga de pedra acima, se recolhe até ela e fica pendurado embaixo](../../images/skitter_dragline.gif)

*Rastejador: **Rodinhas** num bloco a até 24 dispara a linha; segure para recolher.*

![De lado, uma Pipa bate as asas e decola ao lado de uma ovelha, a leva sob o quadril nas garras e a deixa no chão de novo um pouco mais adiante](../../images/kite_talon_lift.gif)

*Pipa: em voo, baixo sobre uma criatura, **Rodinhas** a apanha; **Rodinhas** de novo a solta.*

![De lado, uma Quimera soca uma galinha, que pisca em vermelho, depois leva o braço ao rosto e engole](../../images/chimera_graft.gif)

*Quimera: acerte uma criatura com um braço e depois **Rodinhas** em até 5 segundos.*

## Braços em ação

![Por trás e de lado, um Saltador ergue o braço e um feixe fino de cobre vai da ponta da lança até uma vaca, que pega fogo; o feixe se apaga e a vaca continua queimando](../../images/plasma_lance.gif)

*Uma Lança de Plasma: segure o botão do braço e o feixe vai para onde você mira.*

Todo feixe e todo jato sai do bocal da própria ferramenta no braço e chega onde você mira: o feixe de cobre da Lança de
Plasma (enquanto a sua lança queima, as bordas da sua visão escurecem como a máscara de um soldador), o raio branco do
Canhão de Arco, saltando para até três hostis com um instante de intervalo (um erro cai onde você mira), as três fitas
azul-petróleo retorcidas do Raio Trator em volta do que ele segura, o jato do Lança-Chamas curvando para cima na ponta, o
arco curto branco-azulado do Maçarico, os rebites da Rebitadeira saindo do lado da própria arma. Cada ferramenta se mexe
conforme o seu tipo: a Broca, a Motosserra e a Colheitadeira giram; a Rebitadeira e o Canhão de Arco dão coice; o
Lança-Chamas, o Raio Trator, o Maçarico e a Lança de Plasma se firmam e seguram; o Punho Hidráulico, o Gancho, a Pá
Escavadeira e a Hemosseringa golpeiam; o Escudo de Choque e a Mão Manipuladora se defendem, e um golpe numa guarda
erguida joga o braço para trás. O golpe do punho e a picada da seringa acertam quando o braço chega lá, um instante
depois do aperto, e o Canhão de Arco dispara no recuo; o custo é pago no aperto. A Mão Manipuladora segura o item
selecionado na garra.

**Proteção ao Patrimônio.** Nenhuma ferramenta de mecha destrói um achado. A Pá Escavadeira e a cabeça 3x3 do Braço
Broca contornam areia e cascalho suspeitos e avisam uma vez por apertada: "Pulei 2 blocos suspeitos. Isso é serviço de
pincel, não de pá." O Braço Broca mirado direto num deles não começa ("Isso é um achado. Aqui jaz: pincele aqui
mesmo."), e o Raio Trator e o Baluarte não erguem nenhum ("Isso é prova. Aqui jaz: pincele aqui mesmo."). O chão em que
um achado se apoia também fica de pé, então cavar por baixo nunca o derruba ("Isso está segurando um achado. Primeiro o
pincel, depois a pá."). O caminho é o pincel; o Braço Manipulador de um pote pode usar um à mão.

## Energia, calor e massa

**Bateria.** Todo mecha tem a própria bateria; a carga do pote não é tocada. Enquanto pilotado, ele paga o consumo
ocioso da estrutura, o consumo fixo de cada módulo, 4 FE por tick em movimento e o que custarem os braços, os
utilitários e o seu movimento próprio. Em sobrecarga, o consumo ocioso, fixo e de movimento é 1,5 vez maior.
**Estacionado, um mecha consome só 1 FE por tick** (mais 20 por tick para Esteiras de Lava sobre lava, e 5.000 para
cada carga de Blindagem Reativa que ele recompõe), e uma Pilha Galvânica Compacta ou Pele Solar continua carregando;
o mesmo vale para um Núcleo de Combustão, um Núcleo Biorreator ou uma Garrafa de Fusão com combustível no Compartimento
de Carga. Carregue no Pórtico, ou instale um núcleo.

**Modo manco.** Com 0 FE o mecha anda a 30% da velocidade, não pode voar nem escalar, e todo braço, utilitário e módulo
com energia para: "Bateria descarregada. Estacione no Pórtico de Montagem para carregar." Pular normalmente e as Asas de
Planador ainda funcionam.

**Calor.** O calor é contado em pontos até o limite de calor da estrutura (veja *Estruturas*); o HUD o mostra como
porcentagem do limite. Módulos e ações geram calor; a estrutura perde uma quantidade fixa por tick (mais 4 com Aletas de
Radiador, 6 com um Circuito de Refrigeração). A perda é três vezes mais rápida embaixo d'água, metade mais rápida na
chuva e na metade da velocidade no Nether. Lava soma 10 de calor por tick, queimar soma 3 (não com Supressão de
Incêndio). A partir de 60% a barra de calor fica amarela, as Aletas de Radiador se abrem, as saídas de ar brilham num
âmbar escuro e o metal quente estala; a partir de 85% o brilho é âmbar, e vermelho ao expelir calor. A partir de 85% a
maioria dos braços trabalha a 70%. Em 100% ele **expele calor**: 5 segundos de desligamento numa nuvem de vapor que cega
e escalda qualquer um a até 3 blocos (2 de dano por segundo, 10 numa expulsão completa: mantenha distância de máquina
quente); o calor cai pela metade na hora e continua caindo durante a expulsão. O vapor também escalda a cabine uma vez,
com 2 de dano (que o mecha recebe, como qualquer golpe no piloto), a não ser que o pote tenha um Escudo Térmico. Enquanto
expele calor, ele não pode andar, pular, disparar nem usar nada, embora um que já esteja no ar continue voando e
manobrando, e uma Mochila Foguete ainda erga: "Expelindo calor. Tudo volta quando esfriar."
**Um mecha estacionado não gera calor próprio e nunca expele calor sozinho**: chegue perto de um com Garrafa de Fusão e
ele fica quieto. Uma **Granada de PEM** corta a bateria pela metade e força uma expulsão de calor, estacionado ou não.

**Massa.** Estrutura mais módulos, mais 1 kg para cada espaço ocupado do Compartimento de Carga. Contra a capacidade de
carga da estrutura:

| Carga | Velocidade | Pulo |
|---|---|---|
| até 60% | total | total |
| 60 a 100% | cai até 60% | cai até a metade |
| 100 a 125% (sobrecarga) | 30%, consumo 1,5 vez | nenhum, e a Pipa não voa |
| acima de 125% | nenhuma: "SOBRECARGA: servos travados. Alivie no Pórtico de Montagem" | nenhum |

## Dano e reparo

- **Amassados.** Toda máquina anota onde caíram os seus últimos oito golpes. A três quartos, metade e um quarto da vida,
  os painéis do lado que mais apanhou amassam mais um estágio; um lado que levou, além disso, dois desses golpes fica um
  estágio atrás. Uma máquina que não foi atingida desde a última vez que esteve inteira não mostra nenhum, seja qual for
  a vida (uma estacionada antes de esta política entrar em vigor começa com a ficha limpa). **Reparar** no Pórtico
  desamassa à medida que as placas são colocadas, e a ficha é encerrada quando a máquina fica inteira. Danos estéticos
  não são cobertos pela garantia.
- O dano também aparece de outras formas: abaixo da metade da vida, faíscas saltam das juntas; abaixo de um quarto, o
  casco solta fumaça, todo golpe estala, e uma estrutura que anda manca na velocidade de sempre: a perna do lado que mais
  apanhou arrasta a ponta, pisa chapada e atrasada, o quadril pende para ela e o braço desse lado fica caído. Bateria
  descarregada também faz mancar, devagar. O Rastejador mantém o trote (os pés acham o chão sozinhos) e a Casa sobre
  Rodas não tem pernas para poupar.

![Pela frente, um Baluarte amassado ao longo do flanco esquerdo vem mancando na sua direção, arrastando a bota esquerda e com o braço esquerdo caído](../../images/limp.gif)
- Um golpe mirado no piloto cai no mecha. O piloto não consegue ferir o próprio mecha. Quedas de até 6 blocos não fazem
  nada.
- **Destruído** (0 de vida de uma vez): o Paraquedas Dourado é acionado (veja abaixo) e o vidro leva uma pancada (nunca a
  última): "Saltador destruído; ejetado. Vidro N/M." (o seu vidro, atual e máximo). A máquina desaba de cara no chão, e
  depois vem uma pequena explosão que não quebra blocos e poupa quem estava a bordo. Cada módulo tem chance igual de cair;
  senão, cai como uma Placa de Mecha. O Compartimento de Carga derruba tudo. A estrutura se perde.
- **Reparo:** **Reparar** no Pórtico (20 de vida por placa), Placa de Mecha **Usada** no seu próprio mecha (20 de vida;
  "Nada para remendar. A placa pode esperar." quando inteiro; piloto não tem mãos para isso), o **Maçarico**, a
  **Hemosseringa**, ou um **Injetor Médico** numa Quimera.

## O Paraquedas Dourado

Quando um golpe deixa um mecha pilotado abaixo de 10% da vida, ou o destrói, o pacote de desligamento da empresa entra em
ação. Toca a sirene de ejeção, a contenção da estrutura é aberta à força (o aro do Saltador, as presilhas do pote do
Baluarte, o anel da Casa sobre Rodas, o piso da lanterna da Pipa) e o pote é disparado para cima e para trás, longe da
máquina (para longe da parede, se ela estava escalando uma; uma Pipa em voo, em vez disso, o derruba da lanterna). Um
dossel dourado se abre num estalo e o pote desce flutuando sob ele, sustentado até pousar: "PARAQUEDAS DOURADO
ACIONADO". Com menos de três blocos de ar acima, o dossel se embola ("Paraquedas Dourado embolado: sem espaço acima para
abrir. Prepare-se para o pouso."), e numa queda curta demais não dá tempo de abrir ("Paraquedas Dourado embolado: pouco
ar para abrir. Prepare-se para o pouso."). Todo paraquedas vem com uma carta, mesmo quando a máquina sobrevive: "A
Noggin & Sons lamenta a perda do seu Saltador em x, y, z. Seu Termo de Desligamento segue pelo correio." (para as outras
estruturas, "do seu mecha (Estrutura do Baluarte)" e assim por diante). O mecha fica para trás, vazio.

![De lado, um Saltador leva um último golpe e pisca em vermelho; o pote é disparado para cima para fora do aro, um dossel dourado se abre sobre ele, e ele desce flutuando até pousar ao lado da máquina vazia](../../images/golden_parachute.gif)

*O Paraquedas Dourado é acionado sozinho quando um golpe deixa um mecha pilotado abaixo de 10% da vida.*

## Passageiros e o Compartimento de Carga

- **Assentos:** a Casa sobre Rodas tem 2, uma **Cápsula de Passageiro** acrescenta 1. Um jogador na forma **corpo** ou
  **conectado** **Usa** um mecha pilotado para ocupar um assento ("Nenhum assento livre. Espere vagar um." quando cheio)
  e sai com **Agachar**. Um pote não pode ocupar assento de passageiro. Passageiros que saem do jogo são deixados no chão.
- **Compartimento de Carga:** 27 espaços. Abra com **Trocar** de dentro da cabine, ou com **Agachar** e **Usar** num
  mecha estacionado, por fora (dono ou de confiança). Brocas, serras, pás, a Colheitadeira e a Hemosseringa guardam a
  coleta nele; os núcleos, a Rebitadeira, o Injetor Médico, o Maçarico e o Enxerto da Quimera tiram os suprimentos dele.
  Pastilhas de Plasma e Biogel **Usados** num mecha são recusados: "Combustível vai no Compartimento de Carga. Agache e
  use o mecha para abrir." Sem um instalado: "Nenhum Compartimento de Carga instalado. Instale um no Pórtico de
  Montagem."

## Confiança

Um mecha pertence a quem o montou. O dono, os jogadores em quem ele confia com `/headoffice trust add <player>` e os
colegas de equipe do dono (enquanto o dono estiver online) podem pilotá-lo, abrir o compartimento, remendá-lo com placas,
injetar nele, renomeá-lo com uma Etiqueta, e desmontá-lo ou repará-lo num Pórtico. O Raio Trator de mais ninguém pode
pegá-lo. Laço não vai em máquina. Os levantamentos, pousos e aríetes de um mecha, o seu Raio Trator e o seu Gancho só
movem outro jogador se esse jogador confiar no piloto (`/headoffice trust add`) ou for da equipe do piloto.

## Portas Genéticas

**Na prévia**, depois de ler o DNA manualmente e de montar um mecha ou entrar em um, passe o cursor sobre um espaço vazio de **Torso** no Pórtico. Se ainda não tiver uma **Porta de Biointegração** instalada, a dica explica a troca. Você ganha espaço para mais um soro e perde 20% da capacidade da bateria.

**Antes de remontar**, conte os soros salvos na estrutura. Cada um precisa de uma Porta Genética. Se você tirou a Porta de Biointegração, reinstale-a. Os soros continuam na estrutura ao melhorar o Baluarte para Colosso ou o Colosso para Executivo.

A Quimera tem 3 Portas Genéticas, o Executivo 4, e uma **Porta de Biointegração** acrescenta 1 a qualquer estrutura. Um
jogador com mãos (**corpo** ou **conectado**, ou um pote com Braço Manipulador) **Usa** um Soro no mecha por fora. Cada
porta aceita um soro de carga até 8; o tipo sanguíneo nunca importa, embora um soro ainda possa sofrer mutação ou
talhar. O frasco volta. "Este mecha não tem Porta Genética. Instale uma Porta de Biointegração no pórtico."; "Não cabe
outro soro"; "Pesado demais para este corpo: hospedeiro aguenta 6, Porta Genética 8." Genes funcionam com força total
num mecha, e as Asas Dracônicas deixam qualquer mecha voar (um hospedeiro as aceita mas não voa; um corpo não aguenta,
carga 6). Acione os ativos com **Agachar** + **Habilidade** e **Agachar** + **Secundária** (ou só as teclas, quando não
houver utilitário instalado). Desmontar o mecha mantém os soros na estrutura. O Enxerto da Quimera acrescenta um gene por
um minuto sem usar porta.

## Estruturas

A velocidade é comparada à de um jogador andando (1,0 = passo de caminhada). Os espaços são Pernas / Costas / Núcleo /
Torso / Braço / Sensor.

| Estrutura | Atributos | Limites |
| --- | --- | --- |
| **Saltador**<br>**Rodinhas** Protocolo Pogo<br>**Também** o primeiro mecha | **Vida** 60<br>**Armadura** 6<br>**Bateria** 100 kFE<br>**Velocidade** 1,3 | **Carga / massa vazia** 350 / 150 kg<br>**Limite de calor / resfriamento por tick** 400 / 3<br>**Espaços** 1/1/1/2/2/1 |
| **Baluarte**<br>**Rodinhas** Trabalho Pesado<br>**Também**  | **Vida** 140<br>**Armadura** 12<br>**Bateria** 300 kFE<br>**Velocidade** 1,1 | **Carga / massa vazia** 800 / 320 kg<br>**Limite de calor / resfriamento por tick** 800 / 5<br>**Espaços** 1/2/1/3/2/2 |
| **Quimera**<br>**Rodinhas** Enxerto<br>**Também** 3 Portas Genéticas; o Injetor Médico a repara | **Vida** 120<br>**Armadura** 8<br>**Bateria** 200 kFE<br>**Velocidade** 1,2 | **Carga / massa vazia** 700 / 220 kg<br>**Limite de calor / resfriamento por tick** 700 / 6<br>**Espaços** 1/1/1/3/2/1 |
| **Casa sobre Rodas**<br>**Rodinhas** Hora do Rush<br>**Também** anda sem pernas; 2 assentos de passageiro; não pula, então nada de Mochila Foguete nem Asas de Planador, e os Jatos de Salto só disparam quando ela já está no ar (saindo de uma beirada) | **Vida** 90<br>**Armadura** 10<br>**Bateria** 300 kFE<br>**Velocidade** 2,4 em chão construído, 0,8 fora de estrada | **Carga / massa vazia** 1000 / 300 kg<br>**Limite de calor / resfriamento por tick** 600 / 4<br>**Espaços** 0/2/1/2/1/1 |
| **Rastejador**<br>**Rodinhas** Linha de Içar<br>**Também** anda sem pernas, sobe paredes e se agarra a elas; um braço só | **Vida** 100<br>**Armadura** 10<br>**Bateria** 200 kFE<br>**Velocidade** 1,2 | **Carga / massa vazia** 600 / 260 kg<br>**Limite de calor / resfriamento por tick** 600 / 4<br>**Espaços** 0/1/1/2/1/2 |
| **Pipa**<br>**Rodinhas** Içamento por Garras<br>**Também** voa segurando **Pular** (40 FE e 2 de calor por tick no ar), sem dano de queda; anda sem pernas, então o espaço de Pernas aceita qualquer módulo de Pernas; não voa em sobrecarga; sem espaço de Costas | **Vida** 70<br>**Armadura** 6<br>**Bateria** 250 kFE<br>**Velocidade** 1,2, bem mais rápida voando | **Carga / massa vazia** 280 / 120 kg<br>**Limite de calor / resfriamento por tick** 500 / 6<br>**Espaços** 1/0/1/1/2/1 |
| **Colosso**<br>**Rodinhas** Cerco<br>**Também** 2 braços e 2 pontos de fixação nos ombros; grande demais para um portal do Nether | **Vida** 300<br>**Armadura** 18<br>**Bateria** 1.000 kFE<br>**Velocidade** 0,9 | **Carga / massa vazia** 1800 / 700 kg<br>**Limite de calor / resfriamento por tick** 1600 / 8<br>**Espaços** 1/2/2/5/4/2 |
| **Executivo**<br>**Rodinhas** jingle premium<br>**Também** o Colosso, só que mais; 4 Portas Genéticas; grande demais para um portal do Nether | **Vida** 360<br>**Armadura** 20<br>**Bateria** 2.000 kFE<br>**Velocidade** 1,0 | **Carga / massa vazia** 2000 / 750 kg<br>**Limite de calor / resfriamento por tick** 2000 / 10<br>**Espaços** 1/2/2/5/4/2 |

Consumo ocioso: 2 FE por tick (Saltador, Pipa), 3 (Quimera, Casa sobre Rodas, Rastejador), 5 (Baluarte), 8 (Colosso),
10 (Executivo). Toda estrutura sobe um bloco de degrau, nunca se afoga e ignora a maior parte da repulsão. As dicas das
estruturas listam vida, armadura, carga, bateria, espaços e Portas Genéticas.

| Item de estrutura | Receita (bancada de trabalho, com formato) |
|---|---|
| **Estrutura do Saltador** | 1 Câmera de Colar, 2 Placa de Mecha, 3 Servo |
| **Estrutura do Baluarte** | 4 Placa de Mecha, 1 Câmera de Colar, 1 Fragmento de Netherita, 2 Servo |
| **Estrutura da Quimera** | 2 Biogel, 1 Câmera de Colar, 2 Placa de Mecha, 1 Bloco de Fungo do Nether, 2 Servo |
| **Estrutura da Casa sobre Rodas** | 4 Placa de Mecha, 1 Câmera de Colar, 1 Carrinho, 2 Servo |
| **Estrutura do Rastejador** | 4 Servo, 1 Câmera de Colar, 2 Placa de Mecha, 1 Olho de Aranha Fermentado |
| **Estrutura da Pipa** | 2 Membrana de Phantom, 1 Câmera de Colar, 2 Placa de Mecha, 2 Servo |
| **Estrutura do Colosso** | 4 Placa de Mecha, 1 Câmera de Colar, 2 Lingote de Netherita, 1 Estrutura do Baluarte, 1 Servo |
| **Estrutura do Executivo** | 4 Bloco de Ouro, 2 Chip Sináptico, 2 Estrela do Nether, 1 Estrutura do Colosso |

As oito estruturas são animadas: cada uma se monta sozinha na plataforma, inicializa quando você entra, anda, vira, manca
quando ferida, mexe os braços, expele calor, deixa você sair e desaba quando destruída, com o pote de verdade no assento e
cada módulo no seu encaixe. Cada uma tem os próprios sons, do "Mecha estala o pescoço" do Baluarte ao "Sapato bate,
impaciente" do Executivo, todos com legenda. Um mecha estacionado (parado, sem ninguém a bordo) é desenhado a partir de
uma cópia guardada da sua aparência, então um pátio cheio de máquinas estacionadas custa cerca de um décimo do tempo de
desenho de antes. Com o Iris 1.8.12 e o pacote de shaders BSL Classic v10.0 ou Complementary Reimagined r5.5.1, a cópia é
desenhada pelos próprios programas do pacote, sombra incluída, e uma máquina estacionada custa um quinto ou menos do que
custava; com qualquer outro pacote ou versão do Iris, as máquinas estacionadas são desenhadas como antes.

## Módulos

58 módulos em seis tipos. Todo módulo empilha até 1 e é feito numa bancada de trabalho. A dica diz o que ele faz, o seu
espaço e a sua massa, e a regulagem, se tiver uma. Os custos em FE são por uso, a não ser quando marcados "por tick"; os
custos "fixos" são pagos a cada tick enquanto pilotado. Todo módulo aparece na máquina, onde estiver instalado.

![Por trás e de lado, um Baluarte com todos os espaços ocupados sai andando e ergue um braço](../../images/full_loadout.gif)

*Um Baluarte com todos os espaços ocupados.*

<details>
<summary>Todos os 58 módulos de mecha</summary>

**Pernas.** Uma estrutura montada sobre pernas (Saltador, Baluarte, Quimera, Colosso, Executivo) tem um espaço de Pernas,
e ele precisa ter um módulo que ande. A Pipa anda sozinha, então os módulos daqui que não andam só servem numa Pipa.

| Módulo | O que faz | Receita |
| --- | --- | --- |
| **Pernas Hidráulicas**<br>**Massa** 60 kg<br>**Tecla** – | Anda.<br>**Regulagem** Passada: 60% a 140% da velocidade | 2 Servo, 4 Placa de Mecha |
| **Calcanhares de Mola**<br>**Massa** 20 kg<br>**Tecla** **Pular** | Pula mais alto. Só na Pipa, e uma Pipa com carga decola em vez de pular, então só funcionam com a bateria descarregada.<br>**Regulagem** Tensão: altura | 2 Pistão, 2 Bloco de Slime |
| **Grampos de Ancoragem**<br>**Massa** 30 kg<br>**Tecla** – | Agarram o chão: sem repulsão enquanto parado; sem dano de queda. Só na Pipa.<br>**Regulagem** nenhuma | 2 Bigorna, 2 Placa de Mecha |
| **Barbatanas Aquáticas**<br>**Massa** 15 kg<br>**Tecla** – | Duas vezes mais rápido na água; sai pela margem. Só na Pipa.<br>**Regulagem** nenhuma | 2 Fragmento de Prismarinho, 2 Placa de Mecha |
| **Servos de Corrida**<br>**Massa** 25 kg<br>**Tecla** – | Até 80% mais rápido enquanto houver energia; 15 FE por tick em movimento. Só na Pipa.<br>**Regulagem** Impulso: quanto mais rápido | 2 Pó de Redstone, 1 Servo |
| **Pernas de Pau**<br>**Massa** 35 kg<br>**Tecla** – | Anda; sobe degraus de dois blocos.<br>**Regulagem** nenhuma | 2 Placa de Mecha, 4 Barras de Ferro |
| **Pernas Aracnídeas**<br>**Massa** 90 kg<br>**Tecla** – | Anda; sobe paredes com energia (12 FE por tick numa parede). Sem dano de queda enquanto escala.<br>**Regulagem** nenhuma | 4 Linha, 2 Servo, 1 Placa de Mecha |
| **Saia Flutuante**<br>**Massa** 50 kg<br>**Tecla** – | Anda; flutua sobre chão, água e lava. Sem dano de queda. Fixo de 30 FE e 2 de calor por tick.<br>**Regulagem** Altitude: 0,5 a 2 blocos | 3 Placa de Mecha, 2 Membrana de Phantom |
| **Esteiras de Lava**<br>**Massa** 40 kg<br>**Tecla** – | Anda; sobe para fora da lava e apaga o próprio fogo (20 FE e 3 de calor por tick na lava, além do calor da própria lava).<br>**Regulagem** nenhuma | 2 Bloco de Magma, 1 Placa de Mecha |

**Costas**

| Módulo | O que faz | Receita |
| --- | --- | --- |
| **Jatos de Salto**<br>**Massa** 45 kg<br>**Tecla** **Pular** no ar | Um impulso para cima. Três por pouso, 600 FE e 15 de calor cada. "Jatos esgotados. Recarregam quando você pousar."<br>**Regulagem** Empuxo: altura de cada impulso | 2 Bola de Fogo, 2 Alto-forno, 1 Chip Sináptico |
| **Mochila Foguete**<br>**Massa** 110 kg<br>**Tecla** segure **Pular** | Voo enquanto o empuxo vencer a massa do mecha: sobe, ou desce devagar ao cair. 120 a 300 FE e 6 de calor por tick subindo.<br>**Regulagem** Empuxo: 200 a 800 kg | 2 Vara de Blaze, 1 Chip Sináptico, 2 Bola de Fogo |
| **Asas de Planador**<br>**Massa** 40 kg<br>**Tecla** segure **Pular** | Plana para onde você olha ao cair. Sem dano de queda enquanto plana. Funciona com a bateria descarregada.<br>**Regulagem** nenhuma | 2 Membrana de Phantom, 1 Placa de Mecha |
| **Compartimento de Carga**<br>**Massa** 80 kg<br>**Tecla** **Trocar** | 27 espaços; veja *Passageiros e o Compartimento de Carga*.<br>**Regulagem** nenhuma | 5 Placa de Mecha, 1 Baú |
| **Cápsula de Passageiro**<br>**Massa** 120 kg<br>**Tecla** – | Um assento de passageiro para um jogador na forma **corpo** ou **conectado**.<br>**Regulagem** nenhuma | 3 Vidro, 2 Placa de Mecha, 1 Lã Branca |
| **Aletas de Radiador**<br>**Massa** 30 kg<br>**Tecla** – | Perde 4 de calor a mais por tick; as aletas se abrem quando esquenta.<br>**Regulagem** nenhuma | 3 Barras de Ferro, 3 Placa de Mecha |
| **Rack de Baterias**<br>**Massa** 70 kg<br>**Tecla** – | +125 kFE de bateria.<br>**Regulagem** nenhuma | 3 Garrafa de Leyden, 3 Placa de Mecha |
| **Bolsa do Ender**<br>**Massa** 15 kg<br>**Tecla** **Habilidade** | Utilitário: abre o seu baú do Ender. 2.000 FE.<br>**Regulagem** nenhuma | 2 Placa de Mecha, 1 Baú do Ender |
| **Morteiro de Fumaça**<br>**Massa** 35 kg<br>**Tecla** **Habilidade** | Utilitário: uma nuvem de fumaça de 8 blocos de diâmetro onde você mira (até 24 blocos), por 10 segundos. Cega quem está dentro; criaturas nela perdem o alvo. 2.000 FE, 10 de calor.<br>**Regulagem** nenhuma | 1 Fogueira, 2 Placa de Mecha, 1 Ejetor |
| **Lança-Mísseis**<br>**Massa** 90 kg<br>**Tecla** **Habilidade** | Utilitário: quatro **Micromísseis** teleguiados (menos, se a carga acabar), repartidos em turnos entre o que você mira (até 48 blocos) e os hostis mais próximos a até 32; sem alvo, voam em linha reta. 4 a 12 de dano por acerto e uma pequena explosão que não quebra blocos. 4.000 FE cada.<br>**Regulagem** Ogiva: dano, e 10 a 30 de calor por míssil | 3 Fogo de Artifício, 2 Placa de Mecha, 1 Chip Sináptico |

**Núcleo**

| Módulo | O que faz | Receita |
| --- | --- | --- |
| **Pilha Galvânica Compacta**<br>**Massa** 25 kg<br>**Tecla** – | 10 FE por tick, sempre, inclusive estacionado.<br>**Regulagem** nenhuma | 1 Pilha Galvânica, 1 Placa de Mecha |
| **Núcleo de Combustão**<br>**Massa** 60 kg<br>**Tecla** – | Queima combustível de fornalha do Compartimento de Carga: até 80 FE (e 0,2 de calor) por tick (um carvão dá 16.000 FE). Continua queimando estacionado, cheio ou não.<br>**Regulagem** nenhuma | 4 Placa de Mecha, 1 Alto-forno, 1 Fio de Neurocobre |
| **Núcleo Biorreator**<br>**Massa** 50 kg<br>**Tecla** – | Come do Compartimento de Carga: Biogel 20.000 FE, um Frasco de Plasma 10.000, comida 2.000 por ponto de fome. Até 60 FE e 2 de calor por tick.<br>**Regulagem** nenhuma | 4 Placa de Mecha, 1 Biogel, 1 Defumador |
| **Banco de Capacitores**<br>**Massa** 50 kg<br>**Tecla** – | +500 kFE de bateria.<br>**Regulagem** nenhuma | 3 Garrafa de Leyden, 2 Placa de Mecha, 1 Chip Sináptico |
| **Garrafa de Fusão**<br>**Massa** 140 kg<br>**Tecla** – | Queima Pastilhas de Plasma do Compartimento de Carga ou do seu inventário, 1.000.000 FE cada. Muito quente.<br>**Regulagem** Saída: 150 a 600 FE e 3,75 a 15 de calor por tick | 2 Vidro Fumê, 1 Estrela do Nether, 2 Placa de Mecha, 1 Sinalizador |

**Torso**

| Módulo | O que faz | Receita |
| --- | --- | --- |
| **Blindagem de Mecha**<br>**Massa** 60 kg<br>**Tecla** – | Tira de 10 a 30% de todo golpe.<br>**Regulagem** Espessura: quanto | 5 Placa de Mecha, 1 Bloco de Ferro |
| **Blindagem de Espinhos**<br>**Massa** 50 kg<br>**Tecla** – | Quem ataca corpo a corpo recebe de volta 30% do golpe.<br>**Regulagem** nenhuma | 2 Cacto, 1 Placa de Mecha |
| **Supressão de Incêndio**<br>**Massa** 25 kg<br>**Tecla** – | O mecha não pega fogo; mecha e piloto são apagados.<br>**Regulagem** nenhuma | 2 Balde de Água, 1 Placa de Mecha |
| **Reciclador de Suporte Vital**<br>**Massa** 20 kg<br>**Tecla** – | Com energia, mantém cheios o soro e a carga do piloto e conserta o vidro do pote em um ponto a cada 30 segundos. Fixo de 10 FE por tick.<br>**Regulagem** nenhuma | 2 Reciclador de Soro, 1 Placa de Mecha |
| **Amplificador de Sinal**<br>**Massa** 15 kg<br>**Tecla** – | Um Mastro Retransmissor que anda: com carga, a sua cabeça alcança o mecha dentro do alcance dos seus óculos e o mecha alcança o seu corpo a até 96 blocos, para você e para quem tem a sua confiança. Fixo de 20 FE por tick.<br>**Regulagem** nenhuma | 1 Mastro Retransmissor, 2 Placa de Mecha, 1 Chip Sináptico |
| **Pele Solar**<br>**Massa** 20 kg<br>**Tecla** – | 15 FE por tick de dia, a céu aberto.<br>**Regulagem** nenhuma | 3 Sensor de Luz Solar, 3 Placa de Mecha |
| **Circuito de Refrigeração**<br>**Massa** 45 kg<br>**Tecla** – | Perde 6 de calor a mais por tick.<br>**Regulagem** nenhuma | 2 Gelo Compactado, 1 Placa de Mecha |
| **Blindagem Reativa**<br>**Massa** 70 kg<br>**Tecla** – | Tira 40% de explosões e projéteis, 6 cargas; uma volta a cada 30 segundos por 5.000 FE.<br>**Regulagem** nenhuma | 2 Dinamite, 1 Placa de Mecha |
| **Escudo de Energia**<br>**Massa** 40 kg<br>**Tecla** – | Desvia parte de cada golpe para a bateria, 1.000 FE (e 1 de calor) por ponto de dano, enquanto a bateria durar. Fixo de 40 FE e 4 de calor por tick.<br>**Regulagem** Força: 25 a 100% do golpe | 2 Fragmento de Ametista, 3 Placa de Mecha, 1 Chip Sináptico |
| **Injetor Médico**<br>**Massa** 30 kg<br>**Tecla** – | Uma vez por segundo, cada jogador a bordo abaixo do limiar recebe 4 de vida por 1 Biogel (Compartimento de Carga ou seu inventário). Uma Quimera ferida recupera 1 de vida por segundo, 20 de vida por Biogel.<br>**Regulagem** Limiar: 0 a 100% da vida | 2 Biogel, 1 Seringa, 3 Placa de Mecha |
| **Campo Furtivo**<br>**Massa** 30 kg<br>**Tecla** – | Criaturas a mais de 4 blocos perdem você de vista. Qualquer braço o desliga por 3 segundos. Fixo de 200 FE e 8 de calor por tick.<br>**Regulagem** nenhuma | 2 Olho do Ender, 3 Placa de Mecha, 1 Chip Sináptico |
| **Bobina de Tesla**<br>**Massa** 60 kg<br>**Tecla** – | Uma vez por segundo, arcos atingem até 3 hostis próximos (10 de calor quando isso acontece). 100 a 400 FE por tick enquanto pilotado.<br>**Regulagem** Voltagem: alcance de 3 a 6 blocos, 2 a 6 de dano | 1 Nó de Tesla, 1 Placa de Mecha |
| **Bancada**<br>**Massa** 10 kg<br>**Tecla** **Habilidade** | Utilitário: uma grade de fabricação. Grátis.<br>**Regulagem** nenhuma | 1 Bancada de Trabalho, 1 Placa de Mecha |
| **Porta de Biointegração**<br>**Massa** 40 kg<br>**Tecla** – | Uma Porta Genética em qualquer estrutura; a bateria guarda 20% a menos.<br>**Regulagem** nenhuma | 2 Biogel, 1 Estação de Injeção, 2 Placa de Mecha, 1 Chip Sináptico |

**Braços.** Instalados num espaço de braço ou, num Colosso ou Executivo, num ponto de fixação do ombro, que dispara junto
com o braço de baixo (o Escudo de Choque só funciona num braço). **Atacar** opera o esquerdo, **Usar** o direito. "Nada
ao alcance. Mire em algo." e "Esse braço ainda está recarregando. Um instante." valem para todos.

| Módulo | O que faz | Receita |
| --- | --- | --- |
| **Braço Broca**<br>**Massa** 70 kg<br>**Tecla** segurar | Minera o bloco a até 6 como uma picareta de ferro, 50 FE e 1 de calor por bloco, para o Compartimento de Carga se houver. "Este terreno é protegido. Cave em outro lugar." Nunca um bloco suspeito: "Isso é um achado. Aqui jaz: pincele aqui mesmo."<br>**Regulagem** Torque: velocidade; a partir de 50%, uma cabeça 3x3 na metade da velocidade | 3 Diamante, 1 Bloco de Ferro, 1 Servo |
| **Braço Motosserra**<br>**Massa** 60 kg<br>**Tecla** apertar, segurar | Numa criatura a até 4: 8 de dano, 40 FE. Segurado num tronco por menos de um segundo: derruba a árvore inteira (até 128 troncos), 40 FE e 0,5 de calor por tronco. "A motosserra quer uma criatura ou um tronco. Mire num."<br>**Regulagem** nenhuma | 3 Lingote de Ferro, 2 Tesoura, 1 Servo |
| **Punho Hidráulico**<br>**Massa** 90 kg<br>**Tecla** apertar | Numa criatura a até 4,5: 10 a 22 de dano e repulsão. 300 a 1.500 FE, até 4 de calor. Uma vez a cada 0,6 segundo.<br>**Regulagem** Força: dano, repulsão e custo | 5 Pistão, 1 Servo |
| **Gancho**<br>**Massa** 30 kg<br>**Tecla** apertar | Uma criatura a até 32 é puxada até você; senão, você é puxado até o bloco para onde mira. 800 FE por lançamento, acertando ou não, uma vez por segundo. Um jogador só é puxado se confiar em você (colegas de equipe contam); senão, o gancho fica parado e não custa nada: "... não autorizou o manuseio. Peça que confie em você."<br>**Regulagem** nenhuma | 2 Gancho de Armadilha, 1 Servo |
| **Raio Trator**<br>**Massa** 50 kg<br>**Tecla** apertar, segurar | Agarre uma criatura ou um bloco solto a até 24, segure para carregar, solte para largar. 80 FE por tick. "O feixe não pega isso. Não é seu para mover." Um bloco suspeito: "Isso é prova. Aqui jaz: pincele aqui mesmo." Um jogador só é pego se confiar em você (colegas de equipe contam): "... não autorizou o manuseio. Peça que confie em você."<br>**Regulagem** nenhuma | 1 Módulo de Telecinese, 1 Servo |
| **Rebitadeira**<br>**Massa** 45 kg<br>**Tecla** segurar | Cinco rebites por segundo, uma Pepita de Ferro (Compartimento de Carga ou inventário), 30 FE e 0,5 de calor cada. "Sem rebites. Leve pepitas de ferro."<br>**Regulagem** nenhuma | 2 Lingote de Ferro, 1 Besta, 1 Servo |
| **Escudo de Choque**<br>**Massa** 80 kg<br>**Tecla** segurar | Golpes pela frente causam um quinto do dano.<br>**Regulagem** nenhuma | 5 Placa de Mecha, 1 Escudo |
| **Mão Manipuladora**<br>**Massa** 30 kg<br>**Tecla** apertar | Usa o item selecionado na sua barra de atalhos como uma mão, num bloco a até 6 ou no ar; uma criatura a até 6 é atingida com ele. 50 FE.<br>**Regulagem** nenhuma | 3 Lingote de Ferro, 1 Servo |
| **Pá Escavadeira**<br>**Massa** 80 kg<br>**Tecla** segurar | Cava 3x3 de terra, areia e cascalho de uma vez, 20 FE por bloco, para o Compartimento de Carga se houver. Areia e cascalho suspeitos ficam de pé: "Pulei 2 blocos suspeitos. Isso é serviço de pincel, não de pá."<br>**Regulagem** nenhuma | 4 Pá de Ferro, 1 Servo |
| **Lança-Chamas**<br>**Massa** 50 kg<br>**Tecla** segurar | Um cone de fogo de 7 blocos. Incendeia criaturas por 4 segundos, 1 de dano de fogo por acerto. 60 FE e 8 de calor por tick.<br>**Regulagem** Abertura: cone estreito a largo | 2 Pó de Blaze, 1 Bola de Fogo, 1 Servo |
| **Canhão de Arco**<br>**Massa** 85 kg<br>**Tecla** apertar | Um raio na primeira criatura a até 16 que salta para até três hostis próximos. 6.000 FE, 25 de calor. "Esse braço precisa de 6 kFE. Recarregue no Pórtico de Montagem."<br>**Regulagem** Carga: 8 a 16 de dano, 0,5 a 2 segundos entre disparos | 2 Para-raios, 1 Nó de Tesla, 1 Servo |
| **Hemosseringa**<br>**Massa** 25 kg<br>**Tecla** apertar | Numa criatura a até 4: 4 de dano, a estrutura recupera um décimo disso, e uma Amostra de Sangue (qualidade até 80, menos de uma criatura ferida, envenenada ou em chamas) vai para o Compartimento de Carga ou o seu inventário. 20 FE. "Jogador não doa sangue aqui. Mire numa criatura." Como as seringas de mão, ela não atravessa o couro grosso de um chefão, do Guardião-ancião ou do Warden: "O couro é grosso demais: use uma Agulha Leviatã". Uma criatura sem sangue também não é picada; a linha cita a ferramenta certa, "Ferramenta errada para esta criatura. Use a Torneira de Óleo." para um golem de ferro.<br>**Regulagem** nenhuma | 1 Seringa de Precisão, 1 Servo |
| **Colheitadeira**<br>**Massa** 10 kg<br>**Tecla** apertar | Colhe e replanta toda plantação madura num 5x5 em volta de onde você mira, 10 FE por planta. "Nada maduro aí. Volte na colheita."<br>**Regulagem** nenhuma | 3 Enxada de Ferro, 1 Servo |
| **Maçarico**<br>**Massa** 30 kg<br>**Tecla** segurar | Conserta o mecha para onde você mira a até 5, ou o seu, 2 de vida por segundo; uma Placa de Mecha do Compartimento de Carga a cada 20 de vida. 80 FE e 6 de calor por tick.<br>**Regulagem** nenhuma | 1 Vara de Blaze, 1 Isqueiro, 1 Servo |
| **Lança de Plasma**<br>**Massa** 120 kg<br>**Tecla** segurar | Um feixe de 32 blocos. 1 de dano por acerto e incendeia o alvo por 3 segundos. 600 FE e 15 de calor por tick.<br>**Regulagem** nenhuma | 2 Vara do End, 1 Pastilha de Plasma, 1 Servo |

**Sensores**

| Módulo | O que faz | Receita |
| --- | --- | --- |
| **Óptica Noturna**<br>**Massa** 5 kg<br>**Tecla** – | Visão noturna para o piloto enquanto houver energia. 2 FE por tick.<br>**Regulagem** nenhuma | 1 Lente, 1 Cenoura Dourada, 1 Servo |
| **Bioscanner**<br>**Massa** 5 kg<br>**Tecla** – | Mostra no HUD a criatura sob a sua mira: "Vaca: 8 / 10 de vida, Sangue quente". 1 FE por tick.<br>**Regulagem** nenhuma | 1 Lente, 1 Chip Sináptico |
| **Imagem Térmica**<br>**Massa** 8 kg<br>**Tecla** – | Seres vivos a até 32 blocos brilham, para todos que puderem vê-los. 10 FE e 1 de calor por tick.<br>**Regulagem** nenhuma | 1 Lente, 1 Bolsa de Tinta Brilhante, 1 Servo |
| **Scanner de Minério**<br>**Massa** 12 kg<br>**Tecla** **Habilidade** | Utilitário: marca os minérios ao seu redor por 5 segundos, só para os seus olhos. 4.000 FE a cada 8 blocos de raio, 6 de calor.<br>**Regulagem** Raio: 8 a 24 blocos | 1 Lente, 1 Bússola, 1 Bloco de Redstone |
| **Trava de Mira**<br>**Massa** 5 kg<br>**Tecla** – | Com energia, a sua mira desliza para um hostil a até 24 blocos perto da mira. 2 FE por tick.<br>**Regulagem** nenhuma | 1 Lente, 1 Chip Sináptico, 1 Pó de Redstone |

</details>

Um utilitário que não consegue pagar: "Lança-Mísseis precisa de 4 kFE. Carregue no Pórtico de Montagem."

**Prévia.** Coloque ou abra um Pórtico de Montagem para liberar as receitas. Monte um mecha ou entre em um para ganhar [Divisão de Mechas](advancements.md#divisão-de-mechas).

Outras conquistas incluem **Subindo na Carreira** (monte um
mecha), **Sala da Diretoria** (entre na cabine), **Presidente do Conselho** (construa um Executivo), **Pesada É a
Cabeça** (pilote um Colosso ou um Executivo), **Paraquedas Dourado** (seja ejetado por ele), **Milhas Acumuladas** (30
segundos no ar numa Pipa, somando todos os voos dela), **Quimera** (dê cinco ou mais genes a um mecha). O Jade, se
instalado, mostra a carga, o calor e a massa de um mecha, e os genes que ele carrega.

---

← [Pilotar um robô](shells.md) · [Manual do jogador](README.md) · [Encontrar e combinar genes](genetics.md) →
