[Head in a Jar](../../../README.pt-BR.md)  /  [Manual do jogador](README.md)  ·  [English](../en/hosts.md)

# Aquisição Hostil: corpos de criaturas

Suba num hospedeiro, aumente a sincronia para liberar habilidades e saia antes que o corpo apodreça.

[A Serra Cirúrgica](#a-serra-cirúrgica) · [Subindo e descendo](#subindo-e-descendo) · [Encaixes de hospedeiro](#encaixes-de-hospedeiro) · [Pescoços de Vigia e Suportes de Concha](#pescoços-de-vigia-e-suportes-de-concha) · [Conduzindo](#conduzindo) · [O Aperto de Mão Neural](#o-aperto-de-mão-neural) · [Sincronia](#sincronia) · [Frescor e apodrecimento](#frescor-e-apodrecimento) · [O HUD do hospedeiro](#o-hud-do-hospedeiro) · [Habilidades](#habilidades) · [A galinha sem cabeça](#a-galinha-sem-cabeça) · [A Esteira de Bem-Estar Corporativo](#a-esteira-de-bem-estar-corporativo) · [A Mula-sem-cabeça](#a-mula-sem-cabeça)

![Três hospedeiros, cada um levando um pote no seu próprio encaixe: uma vaca com um suporte de latão preso em volta do corpo, um enderman com o pote numa bandeja escura sobre os ombros e um morcego pendurado sob a bandeja de latão do pote](../../images/hosts.png)

Uma criatura sem cabeça continua andando, desde que alguém conduza. A Noggin & Sons chama isso de **hospedeiro**.
O alguém é você.

## A Serra Cirúrgica

A **Serra Cirúrgica** tira a cabeça de uma criatura enfraquecida. Ela tem 200 usos.

- **Receita** (com forma): um Diamante no canto inferior esquerdo, um Servo no centro, um Lingote de Aço Cirúrgico à
  direita do Servo e outro no canto superior direito. Ou seja: 2 Lingotes de Aço Cirúrgico, 1 Servo, 1 Diamante.
- **Use** a serra numa criatura com **metade da vida ou menos**. Você precisa de mãos: um corpo ou um corpo conectado.
  Acima da metade: "Vivo demais. Deixe-o com metade da vida ou menos antes." Qualquer arma comum, do punho a uma espada
  ou machado de diamante, deixa uma vaca, porco, ovelha, aldeão, esqueleto ou zumbi nesse ponto por pelo menos um golpe
  antes do golpe que mata (uma espada de pedra leva uma vaca de 10 a 5 e depois à morte: serre depois do primeiro
  golpe). Só um machado de pedra, ferro ou diamante mata uma ovelha de uma vez.
- **A tabela da serra** é consultada antes de qualquer coisa girar. O que ela recusa não custa nada (nem uso, nem
  pote): a frase, o som de recusa, e a criatura balança a cabeça uma vez (um aldeão balança a dele).

| Criatura | O que a serra diz |
|---|---|
| Um filhote (tudo o que o jogo chama de filhote) | "Trabalho infantil é contra a política da empresa. Volte quando crescer." (o valor de servidor `saw.allowBabies` os permite) |
| O Dragão do Ender | "O Dragão é assunto do Conselho. Procure o Núcleo da Sala de Reuniões." |
| O Wither | "O Wither tem três cabeças e nenhum departamento de Recursos Humanos." |
| Qualquer outro chefão | "Chefões estão fora de questão. O Jurídico foi muito claro." |
| **Qualquer criatura com etiqueta** | "Este tem nome. Alguém se importa. A serra não corta criaturas com nome." (os nomes que o RH dá aos funcionários não são etiquetas e nunca impedem a serra) |
| O bicho domesticado de outra pessoa (o seu pode) | "Esse bicho é de Steve. A serra não corta bichos dos outros." |
| Já é um hospedeiro | "Já é um hospedeiro. Um corte por criatura." |
| Um Casco Utilitário ou um mecha | "Isso é equipamento da empresa, não um colega. Não há o que cortar." |
| Um suporte de armadura | "Esse já veio sem cabeça e vazio. É mobília." |
| Um jogador, ou o corpo sem cabeça de um colega | "Colegas não são espécimes. Use Serra Cirúrgica numa criatura." |
| Um golem de neve com a abóbora | Não é recusa: o primeiro corte tira a abóbora (ela cai, um uso) com "Abóbora removida. A cabeça por baixo é de neve. Serre de novo." O corte seguinte é um corte normal. |

- **Só cabeça:** um slime, cubo de magma, shulker, vex, abelha, traça, endermite ou girino não tem corpo para guardar,
  então só pode ser serrado para dentro de um pote ("Um slime é só cabeça. Traga um pote; não sobraria corpo para
  guardar.", e uma frase própria para cada um). No pote vai a criatura inteira: nada fica para trás, nada cai, e o
  slime não se divide.
- **Cabeça grande pede pote grande:** um warden, guardião ancião, hoglin, zoglin, farejador, ou um slime ou cubo de
  magma de tamanho 2, precisa de um Pote de Suporte Vital Reforçado ou maior ("Cabeça de Warden: só num Pote de Suporte
  Vital Reforçado ou maior."); um ghast, um devastador, ou um slime ou cubo de magma de tamanho 4 ou mais, de um Pote de
  Suporte Vital Executivo. Um pote maior sempre aceita uma cabeça menor. Sem pote, essas criaturas rendem um corpo como
  qualquer outra.
- Todo corte custa um uso. A criatura fica perfeitamente imóvel enquanto a serra ganha rotação, e então a cabeça sai do
  pescoço como uma rolha de champanhe ("Cabeça salta fora"), com o estalo da lâmina e uma pequena baforada sanitária no
  pescoço. A cabeça sobe, dá uma cambalhota e some numa baforada lá no alto. Um instante depois a mesa faz *plim*: a
  papelada está pronta.
- O corpo demora um pouco para perceber. Meio segundo depois, uma criatura de quatro patas (ou de qualquer formato que
  não seja de gente) dá um passo para trás e se sacode como um cachorro molhado. Uma de dois braços leva as mãos até
  onde a cabeça estava, apalpa o ar duas vezes e baixa as mãos.
- Nas suas mãos a serra é segurada com as duas mãos; ela treme enquanto ganha rotação e empurra no momento do estouro.

![Um colega serra uma vaca enfraquecida: a cabeça salta do pescoço e dá uma cambalhota enquanto sobe, some numa baforada, e a vaca sem cabeça continua de pé](../../images/cork.gif)

*Pegando um corpo, visto por um colega: **Use** a serra numa criatura com metade da vida ou menos.*

A serra faz uma de duas coisas, dependendo da sua **outra mão**:

| Outra mão | Resultado |
|---|---|
| Qualquer coisa menos um Pote de Suporte Vital | A cabeça sai e o corpo fica de pé como **hospedeiro**: "Vaca agora é um corpo hospedeiro". Se estiver com menos de um quarto da vida, sobe para um quarto. |
| Um Pote de Suporte Vital vazio (básico, Compacto, Reforçado ou Executivo, grande o bastante para a cabeça) | A cabeça não sai voando: ela faz um arco do pescoço até o pote na sua mão. Você fica com a **cabeça** no pote, e o corpo cai (com os drops normais). Uma criatura que é só cabeça entra inteira no pote e não deixa nada. A cabeça lembra em qual pote entrou. Veja [Cabeças no pote](heads.md). |

![Um slime de tamanho 4 serrado inteiro para dentro de um Pote de Suporte Vital Executivo, reduzido na admissão para 35%, e colocado no pedestal: o cubo verde enche o vidro sob uma faixa vermelha de fita de admissão, com a tigela e a colher do pedestal no canto da frente](../../images/slime_executive_intake.png)

Toda criatura que a serra corta vai para o arquivo: veja [Fichas funcionais](payroll.md).

Um pote na mão principal não conta. Se a criatura de algum jeito sobreviver ao corte (um totem, Resistência, um
terreno protegido), você fica com o pote e ouve "Vaca resistiu. Enfraqueça mais e tente de novo."

Um hospedeiro não tem vontade própria. Ele fica onde foi cortado, não briga com ninguém, nunca desaparece (nem um
monstro no Pacífico) e é desenhado sem a cabeça, inclusive com pacotes de recursos que refazem os modelos, como o
Fresh Animations. (A cabeça que sai voando é a própria cabeça do modelo da criatura; com um pacote desses, pode ser a
do vanilla.)

## Subindo e descendo

- **Subir:** como **pote**, **Use** o hospedeiro. Você sobe no encaixe dele (veja [Encaixes de
  hospedeiro](#encaixes-de-hospedeiro)) e passa a estar **hospedado**. Se estiver
  **carregando a sua cabeça** na Bolsa de Cabeça, **Usar** também funciona: seu corpo fica de pé e você sobe no pote.
- Com a cabeça no lugar, **Usar** num hospedeiro só lê os dados dele: "Hospedeiro: frescor 87%, sincronia 40%".
- Já tem alguém em cima: "Alguém já está nesse corpo".
- Ao subir, o pote trava com um giro de baioneta e uma vedação suave ("Pote se encaixa"): um colar de latão em volta
  da base do pote dá um quarto de volta até o fim, o corpo firma as pernas sob o peso e se acomoda, e um instante
  depois resmunga com a própria voz, baixo e grogue. O colar fica enquanto você estiver montado. Um encaixe que segura
  o pote sozinho (o de uma aranha, de um voador, de uma lula) não tem colar.
- **Descer:** **Agache**. Num voador a mais de três blocos de altura, agachar não derruba você: "Alto demais para sair
  de Morcego. Segure (sua tecla de **Agachar**): desce e sai." Continue segurando e o voador desce; a até três blocos
  do chão ou da água você desce sozinho. Ao descer de um voador, você vai para o chão ao lado dele (embaixo dele, se não
  houver espaço), não para cima dele para cair de lá. Se o hospedeiro morrer
  ou apodrecer, você volta a ser um pote comum na hora. Seja como for que você saia, a vedação se solta ("Pote se
  solta"), as pernas cedem um pouco e o corpo resmunga até voltar a dormir.

![Um pote sobe no pescoço de uma vaca sem cabeça: a vaca firma as pernas sob ele e um colar de latão gira até travar em volta da base do pote](../../images/seat.gif)

*Um pote se encaixando num hospedeiro: como pote, **Use** o hospedeiro.*
- Hospedado, você não tem mãos. **Usar** em qualquer outra coisa dá "Hospedeiro não tem mãos para isso. Desça
  primeiro." (em outro hospedeiro: "Um corpo por vez. Desça deste primeiro."). **Trocar** e **Rodinhas** dão "Daqui de
  cima, não. Desça primeiro."

## Encaixes de hospedeiro

<img src="../../images/horse_tq_before.gif" width="420" alt="0.8.3: um cavalo hospedeiro andando, visto de três quartos: o pote fica numa coleira chata onde era a cabeça">
<img src="../../images/horse_tq_after.gif" width="420" alt="0.8.4: a mesma caminhada: o pote vai numa canga de couro rebitado e latão subindo pelo pescoço do cavalo e balança com ele">

Um hospedeiro não usa mais o seu pote numa coleira de estoque num ponto fixo acima do pescoço. Desde a 0.8.4 cada
espécie é encaixada pelo seu próprio departamento, e o pote acompanha a parte do corpo onde foi encaixado: balança com
o pescoço do cavalo, inclina com o corpo do zumbi, mergulha com o voo do phantom e vai no manto da lula enquanto ela
nada. A cabeça no pote tem sempre o seu próprio tamanho, em qualquer corpo: o encaixe é feito para a criatura, nunca
o pote. Os animais não foram consultados.

| Departamento | Corpos | Encaixe (como o Jade o chama) |
|---|---|---|
| Estábulo & Currais | cavalo, burro, mula | **Canga do Depósito Equino**: o pescoço fica, o crânio não. O pote vai no alto do pescoço numa canga de couro rebitada |
| | lhama, camelo, camelo-múmia | **Colar da Caravana**: um pescoço tecido de reposição, com o pote em cima |
| | vaca, ovelha, porco, cabra, urso-polar | **Suporte de Laticínios e Suínos**: um suporte onde ficava a cabeça e uma cinta em volta do peito para segurá-lo ali |
| | gato, jaguatirica, raposa, lobo, galinha | **Arreio de Pequenos Animais**: o pote em tamanho real numa canga da empresa, nivelado quando o animal se senta |
| Pessoal | zumbi, zumbi-do-deserto, afogado, esqueleto, errante, ressecado, piglin, rangedor | **Gorjal de Pessoal**: uma placa nos ombros com o pote encaixado. Enferrujado para os mortos, polido para os vivos, dourado para os piglins, de madeira para o rangedor |
| | enderman | **Gorjal de Pessoal, Pescoço Longo** |
| | aldeão, bruxa | **Gorjal de Pessoal, de Túnica** |
| Manutenção | golem de ferro | **Colar de Caldeira da Manutenção**: o pote descido até um colar de caldeira rebitado nos ombros |
| | golem de cobre | **Suporte de Cobre da Manutenção**: uma plataforma com faixas de perigo sobre os ombros |
| Equipamento Pesado | devastador | **Gaiola de Equipamento Pesado**: uma gaiola no pescoço |
| | warden | **Vedação de Sculk de Equipamento Pesado**: assentada nos ombros, não mais meio bloco acima deles |
| | farejador | **Placa de Sela de Equipamento Pesado**, que desce com a frente dele quando cava |
| Casos Especiais | aranha | **Correame do Anexo Aracnídeo**: preso ao tórax, com lâmpadas debaixo do pote |
| | aranha das cavernas | **Correame do Anexo Aracnídeo, Modelo Caverna** |
| | lula, lula brilhante | **Vedação de Manto da Ala Marinha**: uma tampa de borracha vedada sobre o manto e presa com braçadeiras. Água entra, água sai |
| | golfinho | **Colar de Casco da Ala Marinha**: um nariz de aço rebitado onde ficava a cabeça, uma sela de latão e um medidor de profundidade |
| | creeper | **Colar Antiexplosão Acolchoado**: couro acolchoado em volta do pé do pote, sob uma faixa de aviso. Se ele explodir, o pote sobe, não sai voando |
| | blaze | **Anel com Escudo Térmico**: de ladrilhos, apoiado nas varas, com um dissipador pendurado na fumaça |
| | breeze | **Gaiola Amarrada**: de latão, encaixada no alto do vento, com um cabo descendo até um peso |
| | sapo | **Sela de Sapo**: uma bandeja de latão que esconde o sapo inteiro, menos as pernas |
| | tartaruga | **Sela de Tartaruga**: uma placa de latão no casco, com o pote em pé nela como a liteira nas costas de um elefante |
| | lavagante | **Junta Isolada**: uma almofada acolchoada que mantém o pote longe do calor |
| | phantom | **Arreio do Turno da Noite**: uma sela de latão entre as asas, com luzes de navegação, vermelha a bombordo e verde a boreste |
| | morcego | **Mastro do Turno da Noite**: um mastro de aço e uma bandeja de latão na cabeça, uma bandeira vermelha na carga. A Aviação do Turno da Noite lamenta a carga |
| Divisão de Levantamento Aéreo | ghast, ghast feliz | o **Pescoço de Vigia** (veja [Pescoços de Vigia e Suportes de Concha](#pescoços-de-vigia-e-suportes-de-concha)) |
| Divisão Marítima | náutilo, náutilo zumbi | o **Suporte de Concha** ou o **Suporte de Boca** (veja a mesma seção) |

O camelo-múmia, o ressecado, o rangedor, o golem de cobre, o ghast feliz e os náutilos precisam do Vanilla Backport.
Uma cabeça enxugada ganha um encaixe pequeno num corpo pequeno e uma Bucha de Redução num grande (veja [Cabeças
enxugadas em hospedeiros](downsizing.md#cabeças-enxugadas-em-hospedeiros)).

- **Onde você fica.** Só o desenho acompanha o corpo: onde você vai montado, de onde vê e onde pode ser atingido é o
  lugar do encaixe em repouso. Esses lugares mudaram com os encaixes, então a altura dos seus olhos em muitos
  hospedeiros mudou desde a 0.8.3 (em blocos acima dos pés): num cavalo, de 1,55 para 2,06; no warden, desceu até os
  ombros; nos animais pequenos, de 0,3 a 0,6 mais alto; num ghast, cerca de 2,7 mais alto, e num ghast feliz 1,9, com o
  pote à frente da testa.
- **Todo o resto.** Um hospedeiro sem encaixe próprio (um hoglin, um coelho, uma criatura de outro mod) continua usando
  o colar de latão da 0.8.3 no pescoço, e o mesmo vale para qualquer criatura sob um pacote de recursos que troque o
  modelo e renomeie as partes. Com pacotes que só mudam as poses, como o Fresh Animations, o encaixe é encontrado e
  inclina com as poses do pacote.
- **Quem desenha.** Os encaixes são desenhados pelo seu próprio jogo, a partir dos arquivos dele: nada é enviado, e um
  servidor 0.8.3 nem sabe nem se importa. Um jogo 0.8.4 num servidor 0.8.3 continua desenhando os encaixes.

<img src="../../images/chicken_tq_before.gif" width="420" alt="0.8.3: uma galinha hospedeira andando com o pote de tamanho normal numa coleira chata onde era a cabeça">
<img src="../../images/chicken_tq_after.gif" width="420" alt="0.8.4: a galinha anda sob o pote de tamanho normal, levado numa bandeja de latão apoiada em hastes nas costas dela">
<img src="../../images/pair_warden_before.gif" width="420" alt="0.8.3: um warden hospedeiro andando, o pote flutuando meio bloco acima dos ombros">
<img src="../../images/pair_warden_after.gif" width="420" alt="0.8.4: o pote assenta nos ombros do warden numa vedação escura de sculk, com garras em volta">
<img src="../../images/after_phantom_fly.gif" width="420" alt="Um phantom hospedeiro voando e inclinando, o pote preso deitado nas costas entre as asas">

## Pescoços de Vigia e Suportes de Concha

**Os ghasts.** Para a Divisão de Levantamento Aéreo, um ghast enxerga tudo, menos o próprio topo, e um pote no topo
dele não enxerga nada além de ghast. Por isso o ghast não ganha pedestal. A Divisão prende com cintas uma torre de aço
sobre a coroa e ergue dela um **Pescoço de Vigia** de latão em três segmentos, que pendura o pote à frente da testa
numa lanterna, para que a cabeça veja para onde o ghast está chorando. O pescoço balança com a flutuação, um segmento
de cada vez, fica para trás no voo e abre para fora nas curvas; a lanterna desfaz quase todo o movimento, e o pote vai
nivelado. Em primeira pessoa você olha de dentro da lanterna; a câmera em terceira pessoa fica logo atrás dela, então o
que você vê de si mesmo é quase só pescoço. Com o Vanilla Backport, o ghast feliz recebe a **versão Carona**: mais
curta, em laranja de alta visibilidade com faixas refletivas, montada à frente dos assentos, porque os passageiros
precisam ver quem está dirigindo. O arreio e os óculos dele ficam onde estavam. A cabeça continua do seu próprio
tamanho nos dois.

<img src="../../images/ghast_before.gif" width="420" alt="0.8.3: um ghast hospedeiro virando e voando, com um pote pequeno no alto da cabeça">
<img src="../../images/ghast_after.gif" width="420" alt="0.8.4: o mesmo voo: o pote pende numa lanterna na ponta de um pescoço de latão curvo e articulado que sai do alto do ghast, e balança para fora na curva">

**O náutilo** (com o Vanilla Backport) pode ser encaixado de dois jeitos, e você escolhe por espécie:

- **O Suporte de Concha**, o padrão. A Divisão Marítima tira a cabeça da concha e encaixa no lugar um **Fole a Jato**,
  que bombeia no ritmo de antes da cabeça. O pote vai no topo, num **Berço da Coroa** de latão preso com cintas ao longo
  da espiral, com uma mangueira de sifão subindo pelas costas. Um náutilo já é uma cabeça numa concha; a empresa ficou
  com a concha.
- **O Suporte de Boca.** O pote vai num trenó na abertura da concha, onde ficava a cabeça.

O náutilo zumbi é encaixado do mesmo jeito. A escolha só muda a aparência do pote, e só para você: onde você vai
montado, de onde vê e onde pode ser atingido continuam os do Suporte de Concha. Uma cabeça enxugada tem a mesma
escolha, no seu tamanho.

<img src="../../images/pair_after_swim.gif" width="480" alt="Debaixo d&#x27;água, ao lado de uma parede de vidro: um náutilo hospedeiro nada com o pote de pé num berço de latão preso ao longo da concha">

**As opções do cliente** abrem pela lista de mods: o botão **Configuração** do Head in a Jar, com cada opção nomeada e
explicada em português ou inglês. **Encaixes de hospedeiro...** abre a página do náutilo: Náutilo e Náutilo zumbi,
cada um Concha ou Boca. No arquivo do cliente elas são `hostFit.nautilus` e `hostFit.zombie_nautilus` (veja
[Configuração](configuration.md)).

## Conduzindo

![Um pote montado numa vaca sem cabeça atravessando um campo, visto de alguns blocos atrás e acima, com chão e céu no quadro](../../images/ride.gif)

*Montado num hospedeiro: ele vai para onde você olha. **Agache** para descer.*

- Ele vai para onde você olha. Para a frente é velocidade máxima, para trás um quarto, de lado metade.
- **Pular** pula, menos o Golem de Ferro, que não consegue.
- **Voadores** sobem enquanto você segura **Pular**, descem enquanto você segura **Agachar** e planam devagar até o chão
  quando você solta. Eles não sofrem dano de queda.
- **Escaladores** sobem qualquer parede em que encostam. **Os de queda lenta** descem flutuando e não sofrem dano de
  queda.
- **Atacar** faz o hospedeiro golpear com a própria força (2 de dano se não tiver nenhuma), até uns 2,5 blocos à frente
  dele. Longe demais: "Fora do alcance deste corpo. Chegue mais perto." O golpe conta como seu para PvP, terrenos
  protegidos e crédito pela morte.
- **Velocidade:** hospedeiros terrestres ficam limitados a mais ou menos o ritmo de um jogador: até 5,1 blocos por
  segundo, 5,6 com sincronia total (uma corrida). Cavalos, burros, mulas, lhamas e camelos mantêm a própria velocidade
  de montaria. Voadores, e nadadores na água, não têm limite.

![Visto de lado, um pote montado num morcego sem cabeça sobe passando por uma fileira de postes de tronco, segue voando, depois desce até a grama e fica lá sentado enquanto o morcego vai embora voando](../../images/fly.gif)

*Num voador: segure **Pular** para subir, segure **Agachar** para descer e sair.*

## O Aperto de Mão Neural

![De trás de um pote num enderman sem cabeça: um anel ciano se fecha sobre um círculo branco na parte de cima da tela, com a legenda do aperto de mão embaixo](../../images/handshake.gif)

*O Aperto de Mão Neural ao subir num hospedeiro pela primeira vez: aperte **Habilidade** quando o anel encontrar o
círculo.*

Na primeira vez que alguém sobe num hospedeiro, o pote e o corpo se apresentam.

- Um círculo branco aparece na parte de cima da tela, bem acima da sua mira, com um anel ciano se fechando sobre ele e,
  embaixo dos dois, "APERTO DE MÃO NEURAL 1/3: aperte (sua tecla de **Habilidade**) no anel". Aperte **Habilidade** uma
  vez quando o anel encontrar o círculo. A janela é curta, cerca de um terço de segundo
  em cada rodada.
- Três rodadas de 1,5 segundo cada. O círculo pisca em verde no acerto e em vermelho no erro. "As pernas esperam o
  aperto neural terminar": você não consegue se mexer até acabar.
- Cada acerto: **+3% de sincronia**. Cada erro: 2 segundos de Náusea. Um aperto perfeito dá +9%.
- Cada acerto toca a próxima nota do jingle da empresa; um erro dá um zumbido e a música recomeça. Um aperto perfeito
  termina o jingle com um pequeno brilho verde-azulado. Só você ouve: o resto do escritório é poupado.
- Acontece uma vez por corpo. Descer no meio cancela, e tudo recomeça na próxima vez.
- Dispensa o ritual? Defina `handshake = false` na configuração do cliente e receba +5% fixos no lugar.

## Sincronia

Sincronia é o quanto o pote e o corpo se entendem. Ela começa em 0 e sobe **1% a cada 12 segundos montado**: 10 minutos
de montaria até 50%, 20 até 100%. Ela não sobe enquanto ninguém monta.

| Sincronia | O que você ganha |
|---|---|
| abaixo de 25% | as pernas param de obedecer por meio segundo a cada 10 segundos |
| 25% | os traços do corpo: imunidade a fogo, respiração aquática, nada de dano de queda, imunidade a repulsão, visão noturna, Graça do Golfinho, e as criaturas da mesma espécie deixando você em paz |
| 50% | a **Habilidade** (e o corpo passa a aceitar Renda Neural) |
| 75% | a **Secundária** |
| 100% | +10% de vida, dano e velocidade; a conquista **Sincronia Total** |

Abaixo do limite: "Precisa de 50% de sincronia". Um corpo se move do seu jeito desde o primeiro segundo: quem voa voa,
a aranha escala, a galinha plana; até 25%, o painel do hospedeiro diz "Já anda como ele; traços com 25% de sinc.".
Usar uma habilidade que o corpo não tem: "Vaca não tem esse truque. Tente outro corpo." Cedo demais depois da última:
"Este corpo está recuperando o fôlego. Um instante." Subir no seu primeiro hospedeiro rende **Aquisição Hostil**.

Cada vez que a sincronia passa de um quarto (25, 50, 75, 100%), um anel verde-azulado desce pelo corpo; em 100%, um
anel largo e pálido se espalha pelo chão. Qualquer um por perto consegue ver.

## Frescor e apodrecimento

Um hospedeiro perde **2% de frescor por minuto**, montado ou não: 50 minutos de fresco até nada. Abaixo de 50%, anda
15% mais devagar, começa a se curvar para a frente e uma mosca o encontra. Abaixo de 25%, anda 30% mais devagar, se
curva mais, balança e tem duas moscas. Abaixo de 10%, tropeça de vez em quando e tem três. As moscas zumbem, baixinho e
agudo. Em 0 ele se desmancha, larga o que largaria e deixa você no chão. Um corpo embalsamado não tem nada disso.

**Fluido de Embalsamar** (sem forma: Soro Craniano, Olho de Aranha, Açúcar, Farinha de Osso; empilha até 16). **Use**
num hospedeiro: frescor de volta a 100%, e pelos próximos 20 minutos ele apodrece na **metade** do ritmo. Isso não
para o apodrecimento. O frasco volta para você. "Embalsamado: fresco de novo e dura mais". Ele entra com um chiado, um
brilho lavanda e um *plim*. Numa criatura com cabeça: "Fluido de Embalsamar é para
hospedeiros. Use uma Serra Cirúrgica nele antes." Numa máquina: "Máquina não apodrece. Fluido de Embalsamar é para
carne." Hospedeiros não comem: comida dá "Não tem boca para comer. Fluido de Embalsamar mantém fresco."

**Renda Neural** (com forma: Pepita de Ouro, Linha, Pepita de Ouro / Olho de Aranha, Chip Sináptico, Olho de Aranha /
Pepita de Ouro, Linha, Pepita de Ouro). **Use** num hospedeiro com **50% de sincronia ou mais**: frescor de volta a
100%, e o corpo **nunca mais apodrece**. "Renda Neural enxertada: este corpo nunca vai apodrecer". Abaixo de 50%: "A
renda precisa de 50% de sincronia", e você fica com a renda. Depois que um corpo tem renda, o Fluido de Embalsamar é
recusado e fica com você: "Corpo com Renda Neural não apodrece. Guarde o Fluido de Embalsamar para outro." Uma segunda
renda: "Este corpo já tem renda. Guarde a Renda Neural."

![Um Armário de Corpos deixando um corpo sem cabeça sair à frente dele](../../images/body_locker.gif)

*Um corpo retirado do Armário de Corpos: **Use** o armário.*

**Armário de Corpos** (com forma: Lingote de Aço Cirúrgico, Porta de Ferro, Lingote de Aço Cirúrgico / Lingote de Aço
Cirúrgico, Vidro, Lingote de Aço Cirúrgico / Lingote de Aço Cirúrgico, Gelo Compactado, Lingote de Aço Cirúrgico). Uma
chapelaria de teatro, com dois blocos de altura. **Use** para guardar o hospedeiro sem ninguém montado mais próximo, a
até 3 blocos, onde o tempo para para ele: "Entrada registrada: Vaca. Vai se conservar." O corpo é puxado para dentro, a persiana
desce, o tíquete tilinta, o retrato do corpo aparece no cabeçalho e a Noggin & Sons aprova. **Use** de novo e o corpo
sai na frente na hora, "Saída registrada: Vaca", enquanto a persiana destrava, a campainha toca e a persiana sobe de volta. O
corpo só é devolvido a quem
o guardou, ou a alguém em quem essa pessoa confia (`/headoffice trust`, ou o time dela). Qualquer outro: "Corpo de outra
pessoa. O dono pode confiar em você: /headoffice trust." Um corpo guardado antes da 0.4.0 não tem dono no tíquete, e
qualquer um pode retirá-lo. O armário guarda um corpo, aceita cascos e os seus próprios mechas, e não aceita o mecha de
outra pessoa, nem um bicho cujo dono não confia em você (a mesma frase). Quebre o armário e o corpo sai andando, mas um
armário com o corpo de alguém só quebra para o dono ou para alguém em quem ele confia: "Esse armário guarda Vaca de
outra pessoa. Só o dono o quebra." (dito uma vez a cada vez que você segura o botão) (Um armário vazio, ou com um corpo
guardado antes da 0.4.0, quebra para qualquer um.) Nada no alcance: "Nenhum corpo
hospedeiro num raio de 3 blocos". Um pote consegue operá-lo. Ele não precisa de energia e não puxa nenhuma dos cabos.

## O HUD do hospedeiro

Hospedado, o canto superior esquerdo da tela mostra o nome do hospedeiro, uma barra vermelha de vida, uma barra verde
de frescor ("Frescor 87%"), uma barra roxa de sincronia ("Sincronia 40%") e uma linha para cada habilidade que o corpo
de fato tem: verde, com a tecla, quando já liberada ("R: Teleporte", com a sua tecla), cinza, com a sincronia que a
libera, até lá ("Teleporte (mais longe): sinc. 75%"). Uma segunda habilidade do mesmo tipo da primeira se chama "(mais
longe)". Um corpo sem nenhuma diz "Este corpo não tem habilidades". Um Casco Utilitário não mostra frescor e diz "SEM
CARGA: recarregue numa Base de Recarga" quando o seu pote está descarregado. O painel não passa de um terço da largura
da tela; uma linha longa quebra. Com o Jade instalado, olhar para um hospedeiro mostra o frescor, a sincronia e as
habilidades dele (veja [Outros mods](integrations.md)).

## Habilidades

| Habilidade | O que faz |
|---|---|
| Teleporte | o corpo salta para o bloco para onde você olha |
| Explodir | uma explosão que não quebra blocos; o corpo se vai e o seu pote perde metade da integridade, a menos que tenha uma Tampa de Choque |
| Bola de Fogo | bolas de fogo para onde você olha (blaze: três pequenas; ghast: uma grande) |
| Saraivada de Flechas | uma rajada de flechas que não podem ser recolhidas |
| Teia | uma teia na criatura ou no bloco para onde você olha, só em espaço aberto; ela derrete depois de 10 segundos. Bloqueado: "Sem espaço para teia aí. Mire no ar livre." |
| Investida | um avanço para a frente que acerta e empurra o que estiver no caminho |
| Bote | uma investida com um pulinho |
| Arremesso | joga para o alto a criatura para onde você olha (a até 4 blocos) |
| Rugido | tudo por perto recebe Lentidão V e Fraqueza e é empurrado para trás |
| Nuvem de Tinta | Cegueira por 4 segundos em tudo a até 6 blocos |
| Estrondo Sônico | 10 de dano na criatura para onde você olha, a até 15 blocos |
| Gemido | toda criatura da espécie do hospedeiro a até 16 blocos ataca aquela para onde você olha |
| Ecolocalização | tudo a até 16 blocos brilha por 10 segundos |
| Carga de Vento | uma carga de vento para onde você olha |
| Jogar Poção | uma Poção Arremessável de Fraqueza |
| Pairar | o corpo flutua para cima e depois desce devagar |
| Disparada | Velocidade III por 5 segundos |
| Botar um Ovo | um ovo |
| Mugido | todo animal a até 16 blocos que come trigo (vacas, ovelhas, cabras...) segue você por 10 segundos, 24 no máximo. Ninguém por perto: "Ninguém aqui come trigo. O mugido foi registrado." |
| Fuçar | cenouras, batatas, beterrabas e cogumelos a até 16 blocos ficam contornados só para você, através do chão, por 10 segundos, e são contados: "12 coisas que valem a escavação. O focinho já entregou o relatório." |
| Desprender Lã | 1 a 3 lãs da cor da ovelha; o velo continua no lugar |
| Cuspe | um cuspe de lhama para onde você olha: 1 de dano e um empurrão, a até 12 blocos, o golpe conta como seu |
| Tocar o Sino | saqueadores a até 32 blocos brilham por 10 segundos; aldeões a até 32 correm para dentro de casa, como com o sino da vila |
| Escambo | uma lingote de ouro dos seus bolsos vai para a mão do piglin; 6 segundos depois cai o saque de um escambo. Sem ouro: "Nenhum ouro nos bolsos. Piglins conferem." |
| Esquentar | liga e desliga; ligado, ficar parado sobre lava cura 1 por segundo ("Esquentar: ligado" no painel do hospedeiro). Fora da lava: "Esquentar precisa de lava sob os pés. Fique parado nela." |
| Recolher | 5 segundos dentro do casco: 80% menos dano, e o corpo não sai do lugar |
| Salto em Distância | o pulo do próprio sapo, uns 6 blocos para onde você olha, na pose de salto dele |
| Bufar | creepers a até 8 blocos recuam por 5 segundos, com o pavio apagado |
| Arrancada | o pulo do camelo, uns 8 blocos para a frente |
| Empinar | o corpo empina; tudo a até 3 blocos é empurrado para trás (jogadores só onde o PvP está ativado) |
| Remendo | uma lingote de ferro dos seus bolsos, +25 de vida. Sem ferro: "Nenhum ferro nos bolsos. Golens são exigentes." |
| Uivo | os seus lobos domesticados a até 16 blocos se levantam e seguem você por um minuto, depois sentam onde estiverem |
| Cavar | o farejador cava onde o focinho está, como um farejador selvagem: uma semente de flor-tocha ou uma vagem de planta-jarro sai aos 6 segundos, e o soro do seu pote turva a cada fungada. Só solo (grama, terra, podzol, musgo, lama): "Farejador cava solo: grama, terra, musgo ou lama. Procure um pouco."; nunca duas vezes num dos últimos 20 lugares dele: "Ele se lembra de ter cavado aí. Tente terreno novo." |
| Faro | todo bloco suspeito e todo ovo de farejador a até 32 blocos ficam contornados só para você por 10 segundos, e são contados: "4 achados no raio. O focinho protocolou o relatório." |
| Faro de Tesouro | uma trilha de bolhas sai do corpo rumo ao naufrágio, ruína oceânica ou tesouro enterrado mais próximo a até 4 chunks, por 10 segundos. Nenhum: "Nenhum tesouro por perto. Tente o mar." |

Habilidades com mira sem nada à vista: "Nada para mirar aí. Olhe para um alvo." Os tempos abaixo são as recargas.

**O farejador** só cava em chão seco e fica parado enquanto cava, com o seu pote descendo junto com a frente dele. Ele
lembra onde cavou como um farejador selvagem (os últimos 20 lugares, salvos com ele), e é o único corpo com um traço do
próprio focinho: a partir de 25% de sincronia, a fumacinha do Faro Fino na areia e no cascalho suspeitos é sua. A
primeira montaria traz um memorando: "Farejador é espécie ameaçada. Este agora é veículo da empresa. Dirija com
carinho: é patrimônio tombado." Dentro de uma ruína da trilha, uma escavação em 10 também desenterra uma **Ficha
Funcional (Fragmento)** (veja [O Manual do Funcionário](book.md)).

<details><summary>Todos os hospedeiros vanilla</summary>

Qualquer criatura que a serra aceita pode ser hospedeiro. Uma que não está na lista só anda: sem traços, sem
habilidades. Todas apodrecem 2% por minuto. Traços que não sejam voo, escalada, queda lenta e andar sobre lava precisam
de 25% de sincronia.

| Criatura | Habilidade (50%) | Secundária (75%) | Traços |
|---|---|---|---|
| Morcego | Ecolocalização, 10 s | – | voo, visão noturna |
| Blaze | 3 bolas de fogo, 5 s | Pairar (4 s subindo, 7 s descendo), 8 s | imune a fogo, queda lenta |
| Breeze | Carga de Vento, 2 s | – | sem dano de queda |
| Camelo | Investida (um empurrão, sem dano), 4 s | Arrancada (o pulo do camelo, uns 8 blocos), 5 s | – |
| Gato | Bufar (creepers a até 8 recuam por 5 s), 10 s | – | sem dano de queda; phantoms ficam longe (como sempre) |
| Aranha das Cavernas | Teia (12 blocos), 3 s | – | escala, visão noturna |
| Galinha | Botar um Ovo, 60 s | – | queda lenta |
| Vaca | Mugido (quem come trigo a até 16 segue você por 10 s), 20 s | – | – |
| Creeper | Explodir | – | – |
| Golfinho | Investida (4 de dano), 3 s | Faro de Tesouro (4 chunks), 60 s | respiração aquática, Graça do Golfinho para você |
| Burro | Disparada, 10 s | Empinar (anel de repulsão, 3 blocos), 8 s | – |
| Afogado | Gemido, 10 s | – | respiração aquática; zumbis deixam você em paz |
| Enderman | Teleporte (24 blocos), 3 s | Teleporte (48 blocos), 10 s | endermen deixam você em paz |
| Raposa | Bote (3 de dano), 3 s | – | visão noturna |
| Sapo | Salto em Distância (uns 6 blocos), 4 s | – | sem dano de queda |
| Ghast | 1 bola de fogo grande, 3 s | – | voo, imune a fogo |
| Lula Brilhante | Nuvem de Tinta, 10 s | – | respiração aquática, visão noturna |
| Cabra | Investida (2 de dano, muita repulsão), 4 s | – | sem dano de queda |
| Cavalo | Disparada, 10 s | Empinar (anel de repulsão, 3 blocos), 8 s | – |
| Zumbi-do-Deserto | Gemido, 10 s | – | zumbis deixam você em paz |
| Golem de Ferro | Arremesso, 2 s | Remendo (uma lingote de ferro, +25 de vida), 10 s | imune a repulsão; não pula |
| Lhama | Cuspe (1 de dano, 12 blocos), 2 s | – | – |
| Mula | Disparada, 10 s | Empinar (anel de repulsão, 3 blocos), 8 s | – |
| Jaguatirica | Disparada, 8 s | – | sem dano de queda |
| Phantom | Bote (6 de dano), 4 s | – | voo |
| Porco | Fuçar (plantações e cogumelos a até 16 contornados por 10 s), 15 s | – | – |
| Piglin | Escambo (uma lingote de ouro; saque depois de 6 s), 6 s | – | piglins deixam você em paz |
| Urso-Polar | Rugido (4 blocos, 1,5 s), 10 s | – | – |
| Devastador | Investida (12 de dano), 5 s | Rugido (6 blocos, 2 s), 10 s | – |
| Ovelha | Desprender Lã (1 a 3 lãs), 60 s | – | metade do dano de queda |
| Esqueleto | 3 flechas, 6 s | – | 2,5 corações a menos de vida |
| Farejador | Cavar (uma semente de flor-tocha ou vagem de planta-jarro onde está o focinho), 2 min (1 com 100% de sincronia) | Faro (blocos suspeitos e ovos de farejador a até 32 contornados por 10 s), 30 s | Faro Fino: areia e cascalho suspeitos a até 12 soltam fumacinha para você |
| Aranha | Teia (16 blocos), 3 s | – | escala, visão noturna |
| Lula | Nuvem de Tinta, 10 s | – | respiração aquática |
| Errante | 3 flechas, 6 s | – | – |
| Lavagante | Esquentar (liga e desliga: parado sobre lava, cura 1 por segundo) | – | imune a fogo; anda sobre lava |
| Tartaruga | Recolher (80% menos dano, sem se mexer, 5 s), 15 s | – | respiração aquática |
| Aldeão | Tocar o Sino (32 blocos), 60 s | – | golens de ferro deixam você em paz |
| Warden | Estrondo Sônico, 10 s | – | visão noturna, imune a repulsão |
| Bruxa | Jogar Poção, 5 s | – | – |
| Lobo | Bote (4 de dano), 3 s | Uivo (seus lobos domesticados a até 16 seguem por 60 s), 30 s | – |
| Zumbi | Gemido, 10 s | – | zumbis deixam você em paz |

</details>

<details><summary>Hospedeiros de outros mods</summary>

Cada um só funciona com o seu mod instalado. O apodrecimento é de 2% por minuto, a não ser que a última coluna diga
outra coisa.

| Criatura | Habilidades | Detalhes |
| --- | --- | --- |
| Flying Cow<br>**Mod** Aether | **Habilidade (50%)** –<br>**Secundária (75%)** – | **Traços** voo<br>**Apodrecimento**  |
| Moa<br>**Mod** Aether | **Habilidade (50%)** Pairar, 6 s<br>**Secundária (75%)** Disparada, 10 s | **Traços** queda lenta, sem dano de queda<br>**Apodrecimento**  |
| Phyg<br>**Mod** Aether | **Habilidade (50%)** –<br>**Secundária (75%)** – | **Traços** voo<br>**Apodrecimento**  |
| Capelobo<br>**Mod** Brazil Legends | **Habilidade (50%)** Bote (5 de dano), 3 s<br>**Secundária (75%)** – | **Traços** visão noturna<br>**Apodrecimento**  |
| Mula-sem-cabeça<br>**Mod** Brazil Legends | **Habilidade (50%)** 1 bola de fogo, 2 s<br>**Secundária (75%)** Disparada, 10 s | **Traços** imune a fogo; dispensa a serra<br>**Apodrecimento** nunca |
| Mapinguari<br>**Mod** Brazil Legends | **Habilidade (50%)** Rugido, 10 s<br>**Secundária (75%)** Investida (8 de dano), 6 s | **Traços** imune a repulsão<br>**Apodrecimento**  |
| Saci Pererê<br>**Mod** Brazil Legends | **Habilidade (50%)** Teleporte (8 blocos), 3 s<br>**Secundária (75%)** – | **Traços** sem dano de queda<br>**Apodrecimento**  |
| Copper Golem<br>**Mod** Friends & Foes | **Habilidade (50%)** –<br>**Secundária (75%)** – | **Traços** –<br>**Apodrecimento** nunca |
| Tuff Golem<br>**Mod** Friends & Foes | **Habilidade (50%)** –<br>**Secundária (75%)** – | **Traços** imune a repulsão<br>**Apodrecimento** nunca |
| Wildfire<br>**Mod** Friends & Foes | **Habilidade (50%)** 3 bolas de fogo, 2 s<br>**Secundária (75%)** – | **Traços** imune a fogo, queda lenta; blazes deixam você em paz<br>**Apodrecimento**  |
| Foliaath<br>**Mod** Mowzie's Mobs | **Habilidade (50%)** Bote (6 de dano), 2 s<br>**Secundária (75%)** – | **Traços** imune a repulsão<br>**Apodrecimento** 1%/min |
| Grottol<br>**Mod** Mowzie's Mobs | **Habilidade (50%)** Investida (4 de dano), 4 s<br>**Secundária (75%)** – | **Traços** imune a repulsão<br>**Apodrecimento** nunca |
| Mutant Creeper<br>**Mod** Mutant Monsters | **Habilidade (50%)** Explodir (maior), 10 s<br>**Secundária (75%)** Bote (6 de dano), 3 s | **Traços** –<br>**Apodrecimento**  |
| Mutant Enderman<br>**Mod** Mutant Monsters | **Habilidade (50%)** Teleporte (32 blocos), 2 s<br>**Secundária (75%)** Arremesso, 3 s | **Traços** endermen deixam você em paz<br>**Apodrecimento**  |
| Mutant Skeleton<br>**Mod** Mutant Monsters | **Habilidade (50%)** 5 flechas, 2 s<br>**Secundária (75%)** – | **Traços** esqueletos deixam você em paz<br>**Apodrecimento**  |
| Mutant Zombie<br>**Mod** Mutant Monsters | **Habilidade (50%)** Rugido, 8 s<br>**Secundária (75%)** Arremesso, 3 s | **Traços** imune a repulsão; zumbis deixam você em paz<br>**Apodrecimento**  |
| Alligator<br>**Mod** Naturalist | **Habilidade (50%)** Bote (7 de dano), 3 s<br>**Secundária (75%)** – | **Traços** respiração aquática<br>**Apodrecimento**  |
| Bear<br>**Mod** Naturalist | **Habilidade (50%)** Rugido, 10 s<br>**Secundária (75%)** – | **Traços** –<br>**Apodrecimento**  |
| Elephant<br>**Mod** Naturalist | **Habilidade (50%)** Arremesso, 3 s<br>**Secundária (75%)** Investida (6 de dano), 5 s | **Traços** imune a repulsão<br>**Apodrecimento**  |
| Giraffe<br>**Mod** Naturalist | **Habilidade (50%)** Disparada, 10 s<br>**Secundária (75%)** – | **Traços** –<br>**Apodrecimento**  |
| Komodo Dragon<br>**Mod** Naturalist | **Habilidade (50%)** Bote (5 de dano), 3 s<br>**Secundária (75%)** – | **Traços** –<br>**Apodrecimento**  |
| Lion<br>**Mod** Naturalist | **Habilidade (50%)** Bote (6 de dano), 2 s<br>**Secundária (75%)** Rugido, 10 s | **Traços** –<br>**Apodrecimento**  |
| Rhino<br>**Mod** Naturalist | **Habilidade (50%)** Investida (8 de dano), 3 s<br>**Secundária (75%)** – | **Traços** imune a repulsão<br>**Apodrecimento**  |
| Tiger<br>**Mod** Naturalist | **Habilidade (50%)** Bote (6 de dano), 2 s<br>**Secundária (75%)** – | **Traços** visão noturna<br>**Apodrecimento**  |
| Baryonyx<br>**Mod** OreSpawn | **Habilidade (50%)** Bote (6 de dano), 3 s<br>**Secundária (75%)** – | **Traços** respiração aquática<br>**Apodrecimento**  |
| Cryolophosaurus<br>**Mod** OreSpawn | **Habilidade (50%)** Investida (6 de dano), 3 s<br>**Secundária (75%)** – | **Traços** –<br>**Apodrecimento**  |
| Emperor Scorpion<br>**Mod** OreSpawn | **Habilidade (50%)** Bote (8 de dano), 3 s<br>**Secundária (75%)** – | **Traços** imune a repulsão<br>**Apodrecimento**  |
| Mothra<br>**Mod** OreSpawn | **Habilidade (50%)** –<br>**Secundária (75%)** – | **Traços** voo, queda lenta<br>**Apodrecimento**  |
| Spider Robot<br>**Mod** OreSpawn | **Habilidade (50%)** Teia, 3 s<br>**Secundária (75%)** – | **Traços** escala, sem dano de queda<br>**Apodrecimento** nunca |
| T-Rex<br>**Mod** OreSpawn | **Habilidade (50%)** Rugido (8 blocos), 8 s<br>**Secundária (75%)** Investida (10 de dano), 5 s | **Traços** imune a repulsão<br>**Apodrecimento**  |
| Chomper<br>**Mod** Plants & Zombies | **Habilidade (50%)** Bote (8 de dano), 3 s<br>**Secundária (75%)** – | **Traços** –<br>**Apodrecimento** 1%/min |
| Gargantuar<br>**Mod** Plants & Zombies | **Habilidade (50%)** Arremesso, 3 s<br>**Secundária (75%)** Rugido, 10 s | **Traços** imune a repulsão<br>**Apodrecimento**  |
| Peashooter<br>**Mod** Plants & Zombies | **Habilidade (50%)** 1 flecha, 1 s<br>**Secundária (75%)** – | **Traços** –<br>**Apodrecimento** 1%/min |
| Sunflower<br>**Mod** Plants & Zombies | **Habilidade (50%)** –<br>**Secundária (75%)** – | **Traços** –<br>**Apodrecimento** 1%/min |
| Beehemoth<br>**Mod** Bumblezone | **Habilidade (50%)** –<br>**Secundária (75%)** – | **Traços** voo, queda lenta; abelhas deixam você em paz<br>**Apodrecimento**  |
| Boar<br>**Mod** Twilight Forest | **Habilidade (50%)** Investida (3 de dano), 3 s<br>**Secundária (75%)** – | **Traços** –<br>**Apodrecimento**  |
| Deer<br>**Mod** Twilight Forest | **Habilidade (50%)** Disparada, 10 s<br>**Secundária (75%)** – | **Traços** sem dano de queda<br>**Apodrecimento**  |
| Minotaur<br>**Mod** Twilight Forest | **Habilidade (50%)** Investida (8 de dano), 4 s<br>**Secundária (75%)** – | **Traços** minotauros deixam você em paz<br>**Apodrecimento**  |
| Skeleton Druid<br>**Mod** Twilight Forest | **Habilidade (50%)** Jogar Poção, 5 s<br>**Secundária (75%)** – | **Traços** druidas deixam você em paz<br>**Apodrecimento**  |
| Troll<br>**Mod** Twilight Forest | **Habilidade (50%)** Arremesso, 3 s<br>**Secundária (75%)** – | **Traços** imune a repulsão<br>**Apodrecimento**  |
| Yeti<br>**Mod** Twilight Forest | **Habilidade (50%)** Arremesso, 3 s<br>**Secundária (75%)** Rugido, 10 s | **Traços** –<br>**Apodrecimento**  |

</details>

## A galinha sem cabeça

![Uma galinha sem cabeça corre e bate as asas por um pequeno terreiro, passando por um laguinho e pelo feno, para para tomar fôlego e sai correndo de novo](../../images/headless_chicken.gif)

Uma galinha serrada sem pote não fica parada: ela corre em círculos fechados, batendo as asas, em volta do lugar onde
foi cortada, dando um pulinho a cada meio segundo e parando para tomar fôlego a cada seis, e nunca se afasta mais de
**12 blocos** desse lugar. Ela contorna laguinhos, lava e desníveis de mais de um bloco; se for empurrada para mais
longe, volta direto. DOLORES tem uma palavra a dizer, toda vez: "DOLORES: Vai ficar tudo bem. Provavelmente." Ela para
enquanto alguém está montado nela (e recomeça dois segundos depois), numa guia, num barco ou numa Esteira, e continua
botando ovos. Uma galinha hospedeira de antes da 0.6.3 corre em volta de onde está. O valor de servidor
`bodies.headlessChicken` desliga a correria. Ver uma correr por 10 segundos, a até 16 blocos, rende a conquista oculta
**Feito Galinha sem Cabeça**.

## A Esteira de Bem-Estar Corporativo

![A academia da empresa: uma vaca, uma galinha, um cavalo e uma aranha sem cabeça caminham sem sair do lugar em Esteiras enfileiradas junto a uma parede de tijolos, sob duas Placas de Segurança com "CORPO SAUDÁVEL, CORPO PRODUTIVO"](../../images/company_gym.gif)

**Esteira de Bem-Estar Corporativo** (com forma: três Couros / Servo, Fio de Neurocobre, Servo / três Lingotes de Aço
Cirúrgico). Tem dois blocos de comprimento e é colocada como uma cama: a ponta de perto onde você clica, a ponta do
console longe de você. Sem espaço: "A esteira precisa de dois blocos livres à sua frente." Quebrar qualquer uma das
pontas quebra as duas e solta uma Esteira.

Leve um hospedeiro montado até a esteira, pare em cima dela e desça com **Agachar**: "Ponto batido." O corpo caminha
sem sair do lugar, de frente para o console, e gera FE conforme a espécie:

| FE/t | Corpos |
|---|---|
| 2 | traça, endermite |
| 4 | esqueleto, errante, pantanoso, esqueleto wither, cavalo esqueleto, tartaruga |
| 6 | zumbi, zumbi-do-deserto, afogado, piglin zumbificado, aldeão zumbi, cavalo zumbi, gato, tatu, golem de neve |
| 8 | porco, ovelha, raposa, creeper, aranha das cavernas, sapo, coelho, jaguatirica, e qualquer corpo que não esteja nesta lista |
| 10 | vaca, coguvaca, aldeão, vendedor ambulante, cabra, lobo, bruxa, saqueador, vingador, invocador, ilusionista, piglin, piglin bárbaro |
| 12 | galinha (ela nunca para), panda |
| 14 | lhama, lhama de vendedor, aranha |
| 16 | burro, enderman |
| 18 | mula, urso-polar |
| 20 | cavalo, farejador |
| 24 | camelo |

Ela guarda 10 kFE e empurra até 1.000 FE/t pela **ponta de perto** para as máquinas encostadas nela, como faz a Pilha
Galvânica; o mostrador no console indica o ritmo. Um corpo na esteira apodrece **duas vezes mais rápido** (um
embalsamado, no ritmo de sempre); um corpo com renda fica Cansado e gera metade, para sempre; sincronia total soma 10%.
Um pote montado num corpo na esteira também gera o FE, e sincroniza como em qualquer montaria, mas para a frente não
leva a lugar nenhum: para trás, de lado ou pular sai da esteira. **Use** com a mão vazia para ler os dados ("Vaca: 10
FE/t. Frescor 92%, sincronia 40%."), ou "Esteira parada. Monte um corpo nela e desça para bater o ponto." Na primeira
vez que uma Esteira alimenta uma máquina, o dono recebe um memorando ("Seu colega está caminhando pela empresa.
Mantenha a esteira livre e o corpo fresco.") e **Bem-Estar Corporativo**; 100 FE/t de Esteiras num raio de 16 blocos
rendem **Departamento de Cardio**. Tudo o que cai de um corpo na esteira vai para a ponta de perto, então um funil
embaixo dela recolhe.

Alguns corpos se recusam: voadores ("Morcego não anda. Tente uma vaca."), nadadores ("Peixe fora d'água.
Literalmente."), o ghast ("Ghasts não fazem cardio."; um ghast feliz: "Ghast Feliz também não faz cardio. Já veio
feliz de fábrica."), o lavagante ("Só anda em cima de lava."), slimes e cubos de magma ("Slime quica. A esteira
precisa de pés."), o golem de ferro, o devastador, o warden, o hoglin e o zoglin ("Golem de Ferro precisa da Esteira
Industrial. A Matriz já encomendou."), Cascos Utilitários e mechas ("Cascos andam com carga, não com cardio."), e
qualquer criatura que ainda tenha cabeça ("Funcionários com cabeça usam a escada."). Os ritmos e as recusas ficam num
mapa de dados, `data/<namespace>/data_maps/entity_type/treadmill.json` (`{"fe": 10}` ou `{"refuse": "flier"}`), então
um modpack pode incluir as próprias criaturas; o valor de servidor `bodies.treadmillOutput` (100%) ajusta todos os
ritmos.

## A Mula-sem-cabeça

A Mula-sem-cabeça do Brazil Legends nunca teve cabeça, então dispensa a serra: como **pote**, **Use** a mula e você
está a bordo. Ela nunca apodrece, fica imune a fogo depois de sincronizada, lança bolas de fogo e dispara. Montar numa
rende **Mula-sem-cabeça**.

---

← [Encolher uma cabeça ou restaurá-la](downsizing.md) · [Manual do jogador](README.md) · [Pilotar um robô](shells.md) →
