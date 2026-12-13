[Head in a Jar](../../../README.pt-BR.md)  /  [Manual do jogador](README.md)  ·  [English](../en/life-support.md)

# Vivendo sem a cabeça

Confira o sinal, reponha o soro, recupere o corpo perdido ou recoloque a cabeça.

[Qualidade da conexão](#qualidade-da-conexão) · [Troca](#troca) · [Seu corpo, enquanto você está fora](#seu-corpo-enquanto-você-está-fora) · [Carregando a cabeça](#carregando-a-cabeça) · [Sua cabeça pousada](#sua-cabeça-pousada) · [Soro](#soro) · [Integridade do Pote](#integridade-do-pote) · [Carga](#carga) · [Os medidores do pote](#os-medidores-do-pote) · [Lendo um pote](#lendo-um-pote) · [O Menu do pote](#o-menu-do-pote) · [Andando por aí como pote](#andando-por-aí-como-pote) · [O Entregador](#o-entregador) · [Morte do corpo e cadáveres](#morte-do-corpo-e-cadáveres) · [Recolocando a cabeça](#recolocando-a-cabeça) · [Sutura de emergência](#sutura-de-emergência) · [Desistir](#desistir) · [A Impressora de Corpos](#a-impressora-de-corpos)

![Um corpo sem cabeça visto de costas, com a cabeça pousada a alguns blocos dali; no alto, a barra de conexão mostra LINK 100%, HEAD 9 m, com a caixa PLACED ao lado, e um memorando de DOLORES no chat](../../images/linked.png)

## Qualidade da conexão

A barra no alto da tela mostra SINAL (porcentagem), CABEÇA ou CORPO (até qual metade ela mede) e a distância em
metros: até a sua cabeça, como corpo conectado; até o seu corpo, como pote. Cinco níveis mostram o sinal num relance.
Ela fica visível enquanto a conexão está abaixo de 70%, enquanto você é um pote e enquanto sua cabeça está pousada em
algum lugar; fora isso, aparece por alguns segundos depois de alguma mudança e então some. Quando o seu jogo enxerga a
sua outra metade (a até uns 96 blocos), uma pequena seta à esquerda da barra aponta para ela, girada conforme a direção
em que você olha: para cima significa bem à frente. Carregando a cabeça, a barra diz "NO CINTO". Enquanto sua cabeça
está longe, uma pequena caixa "NO CHÃO" ou "NO BERÇO" à direita da barra mostra o soro e o vidro dela. Quando o Jade
mostra a caixa dele no alto, ao centro, a barra desce para baixo dela.

- **Distância**: força total até metade do alcance dos seus óculos, depois caindo por igual até zero no alcance máximo.
  Óculos Retransmissores Mk I alcançam 48 blocos (perfeito até 24), Mk II 160, Mk III 640, Óculos Quânticos a dimensão
  inteira.
- **Reforços de alcance**: módulo Antena Central x1,5 (enquanto o pote tiver carga), Antena Chicote no colar x1,25. Um
  colar torto x0,9.
- **O que está ao seu redor** multiplica o sinal: debaixo d'água x0,6 (exceto com Vedação à Prova d'Água), no fundo da
  terra, sem céu acima e a mais de 16 blocos abaixo da superfície x0,8, tempestade de raios x0,85, um Portal do Nether a
  até 8 blocos x0,7, a Escuridão do Warden x0,5, Fadiga de Mineração III ou pior x0,5.
- **Cabeça nas Nuvens**: voar pela camada de nuvens (mais ou menos entre y 192 e 196) x0,9, com voo do criativo ou da
  Hélice, élitros, um ghast feliz, um hospedeiro voador ou um mecha no ar. Ficar em pé num pico dentro das nuvens não
  muda nada. Na primeira vez: "Lembramos que o link é medido em linha reta, e para cima também conta. O céu não é o
  limite: é a distância." Conquista **Cabeça nas Nuvens**: voar vinculado pelas nuvens com a cabeça pelo menos 48
  blocos abaixo, fora das nuvens, e o link acima de 50%.
- **Bloqueador de Sinal**: de outra pessoa, a até 16 blocos, x0,3.
- **Mastros Retransmissores**: sua cabeça alcança um mastro dentro do alcance dos óculos, os mastros alcançam uns aos
  outros, e o último mastro alcança seu corpo dentro do raio dele (96 blocos, Mk II 192). Cada mastro na corrente custa
  3%.
- **Outras dimensões**: nenhuma conexão, a menos que seus óculos e a Câmera de Colar estejam emaranhados (80%, antes do
  resto).
- **Carregando a cabeça**: sempre 100%.

Um Berço de Suporte Vital não afeta a conexão.

**Quando está fraca**: as linhas de varredura engrossam conforme a conexão cai. Abaixo de 40%, seu corpo engasga de vez
em quando e o chuvisco vai tomando conta. Abaixo de 20%, "SINAL FRACO" pisca, o corpo engasga mais e um clique em cada
quatro se perde (a moldura da barra pisca em vermelho e "CLIQUE PERDIDO" aparece embaixo dela).
`staticIntensity` e `photosensitive` na config do cliente suavizam isso; o Filtro de Ruído corta pela metade.

**Quando cai**: com 0% por cinco segundos, ou quando seu corpo sai da dimensão sem uma conexão emaranhada, você acorda
na sua cabeça. "Conexão com o corpo perdida. Volte até ele ou chame o Entregador." Seu corpo continua de pé. Uma
conexão que volta depois de dois segundos ou mais em 0%, antes de cair, avisa em voz alta ("Conexão restabelecida").

## Troca

![Um corpo sem cabeça ao lado do seu pote: ele desliga e cruza as mãos atrás das costas quando a mente sai, depois um anel verde-azulado pisca em volta dele quando a mente volta e ele desperta com um tremor](../../images/commute_bystander.gif)

*A troca, vista por um colega: do corpo para o pote, e de volta. Aperte **Trocar**.*

- **Conectado**: **Trocar** (**Home** por padrão) leva você ao pote com qualquer sinal, mesmo enquanto carrega a cabeça. Seu corpo fica de pé, com a armadura.
- **Pote**: **Trocar** pousa sua cabeça onde ela está (num Berço, se você estiver sentado num) e passa você para o
  corpo. Exige um corpo registrado, que não seja cadáver, uma Câmera de Colar e conexão acima de 20%: "Sinal em 18%.
  Aproxime-se do corpo ou de um Mastro Retransmissor." **Usar** o seu corpo de pé faz o mesmo.
- Com a cabeça ainda no lugar: "Sua cabeça ainda está no lugar. A Cadeira de Separação resolve." Não funciona de um
  hospedeiro, de um mecha nem de um soquete.

![Pelos olhos de quem troca: a visão do corpo, olhando para o pote, se desfaz em estática enquanto uma faixa verde-azulada desce até a visão baixa do pote, rente à grama; depois, de volta, a faixa sobe e a visão do corpo olhando para o pote se assenta](../../images/commute.gif)

*O Deslocamento visto de dentro: do corpo para o pote, e de volta. Aperte **Trocar**.*

**O Deslocamento.** Indo para o corpo, a visão do pote recua e sobe pela tela, há uma única rajada de estática, uma
faixa verde-azulada clara sobe pela tela, e a visão do corpo se assenta no lugar, partindo de um pouco mais aberta e um
pouco mais alta. Voltando para o pote, a faixa desce. Leva meio segundo, e você tem o controle na hora. Quem estiver por
perto ouve o corpo desligar com três bipes descendentes do colar quando você sai ("Corpo desliga"), e ligar com três
ascendentes quando você chega ("Corpo liga"). Com `photosensitive`, a troca é uma transição simples; `screenShake`
define o quanto a visão se assenta, e em 0 ela chega parada.

## Seu corpo, enquanto você está fora

![Um corpo sem cabeça esperando em posição de sentido com as mãos atrás das costas, apalpando os bolsos, sentando de pernas cruzadas e acenando para o seu pote](../../images/body_waiting.gif)

*Um corpo deixado de pé: em posição de sentido, uma inquietação, sentando depois de três minutos, e um aceno quando o
pote dele chega perto e olha para ele (tempo acelerado entre os trechos).*

Seu corpo espera em posição de sentido, mãos cruzadas atrás das costas, respirando, trocando o peso de perna a cada
poucos segundos. Depois de meio minuto, começa a se inquietar, mais ou menos a cada doze segundos: apalpa os bolsos,
ergue a mão para endireitar a Câmera de Colar (ou dá tapinhas no toco), confere um relógio que não tem ou bate o pé.
Depois de três minutos, senta de pernas cruzadas e espera com as mãos no colo. Quando você volta como pote a até 16
blocos, ele se vira para você; a até 8, se você olhar para ele, ele acena; a até 3, estende os braços para você.
Lembramos aos colaboradores que o corpo não é cabideiro. O relógio é o do seu próprio jogo: começa quando o seu jogo vê
o corpo pela primeira vez.

## Carregando a cabeça

![Um jogador sem cabeça anda em direção à câmera abraçando um pote com uma cabeça dentro, uma mão de cada lado](../../images/carry_hug.gif)

*Carregando a cabeça com a mão vazia: **Use** sua cabeça pousada com uma Bolsa de Cabeça consigo.*

![Visto de frente, um jogador sem cabeça segurando um graveto anda com o pote nas costas, o vidro aparecendo por cima dos ombros](../../images/carry_back.gif)

*Segure qualquer coisa e o pote vai para as costas.*

![Primeira pessoa, carregando com a mão vazia: um braço de cada lado do pote, sua própria cabeça dentro, baixo, na frente da câmera, acima da barra de atalhos](../../images/carry_first_person.png)

Com uma **Bolsa de Cabeça** no inventário (ou num cinto do Curios; uma renomeada também vale), **Use** sua cabeça
pousada; para tirá-la de um Berço, **Use** o Berço. Sem bolsa: "Você precisa de uma Bolsa de Cabeça para carregar sua
cabeça".

Com a mão vazia, você abraça o pote à sua frente, uma mão de cada lado, com sua cabeça virada lá dentro olhando para
você. Segure qualquer coisa e ele vai para as suas costas, olhando para trás. Carregada, a conexão é perfeita, a cabeça
não bebe soro e os portais deixam você passar. Os golpes acertam o corpo, não o pote. Se o seu corpo morrer, você vira o
pote ali mesmo.

**Para pousar**: segure a bolsa na mão (enquanto isso, o pote vai para as costas), então **Agache** e **Use** a bolsa:
a cabeça desce à sua frente (aos seus pés, se você estiver junto a uma parede), ou sobre uma Base de Recarga para a qual
você estiver olhando. **Use** um Berço vazio para acomodá-la nele, ou uma Base de Recarga para pô-la de pé sobre a
placa.

## Sua cabeça pousada

Nenhum jogador consegue feri-la, nem você: "Essa é a sua própria cabeça. Carregue-a na sua Bolsa de Cabeça." Criaturas,
explosões, fogo e lava conseguem. O calor racha um ponto de vidro por segundo; qualquer outra coisa, um ponto por ponto
de dano. Cada pancada é comunicada a você, com o que resta. Enquanto você está offline, ela fica segura. Um amigo de
confiança pode reabastecê-la.

## Soro

| Pote | Soro |
|---|---|
| Pote de Suporte Vital, Pote Compacto | 1.000 mB |
| Reforçado | 1.500 mB |
| Executivo | 2.000 mB |
| Pote Reduzido | 600 mB |

Uma cabeça solta no mundo bebe 1 mB a cada 12 segundos (metade disso com um Reciclador de Soro): um pote básico cheio
dura cerca de 3 horas e 20 minutos, um Pote Reduzido cheio 2 horas. Uma cabeça acomodada num Berço ou carregada não bebe nada. Um **Frasco de Soro**
acrescenta 250 mB; a dica dele diz quanto tempo o soro do seu pote dura solto no mundo com as configurações deste
servidor.

Acabou o soro: "Sem soro: o vidro racha a cada 30 s, depois você morre. Arrume soro." A partir daí, a cada 30 segundos
o pote perde um ponto de vidro; quando o vidro acaba, um pote perde meio coração a cada 30 segundos, e **uma cabeça
pousada morre de verdade**. Uma cabeça básica deixada sem soro morre cinco minutos depois de secar.

## Integridade do Pote

O vidro absorve o dano antes de você. Potes de Suporte Vital e Compactos têm 10 pontos, o Reforçado 20, o Executivo 30,
e o Pote Reduzido 6.
Qualquer golpe num pote custa pelo menos um ponto. O pote avisa: "Vidro: restam 7/10. Um Remendo de Vidro conserta."
Com 3 ou menos: "Vidro 3/10: mortal. Fuja e use um Remendo de Vidro." Com 0: "Sem vidro: cada golpe é de verdade.
Fuja; descanse num Berço de Suporte Vital."

Um **Remendo de Vidro** conserta 5 pontos. Um Berço conserta um ponto a cada 10 segundos, para uma cabeça acomodada
nele ou um pote sentado na almofada dele.

## Carga

| Pote | Carga |
|---|---|
| Pote de Suporte Vital, Pote Compacto, Pote Reduzido | 100.000 FE |
| Reforçado | 250.000 FE |
| Executivo | 500.000 FE |

Um pote gasta 2 FE por tick só por estar vivo (um pote básico cheio: cerca de 42 minutos), mais o que os módulos
usarem. Um jogador conectado não gasta nada. Carregue com redstone no espaço de recarga (5.000 FE por pó, 45.000 por
bloco), numa **Base de Recarga** (500 FE por tick) ou acomodado num Berço (até 10.000 FE por segundo). Sem carga, os
módulos alimentados param: "O pote está sem carga. Recarregue numa Base de Recarga."

## Os medidores do pote

![O HUD na escala de interface 3, montado num enderman: o painel do hospedeiro no alto à esquerda; junto à barra de atalhos, as duas fileiras de corações do enderman e, abaixo delas, as três barras marcadas do pote com seus números, vidro 10/10, carga 17%; nenhuma fileira de corações ou de armadura do próprio pote](../../images/hud.png)

*O HUD na escala de interface 3, um pote montado num enderman com pouca carga: a coluna lateral no alto à esquerda, os
corações do enderman e as barras do pote junto à barra de atalhos. O vidro está inteiro, então os corações e a armadura
do próprio pote ficam ocultos.*

Como pote (montado, pilotando ou conectado a um soquete, inclusive), três barras ficam onde estaria a sua barra de fome:
a carga embaixo, marcada com um raio; o soro acima dela, com uma gota; a Integridade do Pote no topo, com uma vidraça.
Uma barra abaixo de 15% fica vermelha e hachurada, para que o nível baixo se leia sem depender da cor. Os números (carga
em porcentagem, soro em mB, vidro em pontos restantes) aparecem logo à direita das barras por três segundos depois que
qualquer uma delas muda, enquanto alguma estiver abaixo de um quarto e enquanto você segura **Agachar**;
`hudNumbers = true` na config do cliente os mantém sempre visíveis. O vidro leva cada golpe antes da sua cabeça, então
seus corações e sua fileira de armadura ficam ocultos enquanto ele se mantém acima de 3 pontos e sua cabeça está ilesa;
eles voltam quando o vidro chega a 3 ou menos, ou assim que a própria cabeça se fere.

Todo o resto que o mod informa fica numa coluna no alto à esquerda, nunca mais larga que um terço da tela: o painel do
hospedeiro enquanto você monta, o painel do mecha numa cabine e seus genes ativos com suas teclas. Uma linha longa
quebra.

## Lendo um pote

![Três cabeças pousadas lado a lado na grama: um pote quase seco cuja lâmpada na tampa pulsa em âmbar, um meio cheio e um cheio, ambos com lâmpadas verdes](../../images/jar_levels.gif)

*Um pote quase seco e com pouca carga, um meio cheio e um cheio: o nível de soro no vidro, a lâmpada na tampa.*

Todo pote mostra como vai o seu ocupante, para quem olhar: o seu, como pote, num hospedeiro ou num mecha, nos seus
braços, e a sua cabeça pousada.

- **Soro** fica no seu nível dentro do vidro. Um pote seco é vidro vazio.
- **Carga**: uma pequena lâmpada na tampa. Verde fixa; um pulso lento em âmbar abaixo de um quarto; apagada quando
  zerada.
- **Vidro**: quando a integridade cai abaixo da metade, você o ouve rachar ("Vidro do pote racha"), e abaixo de um
  quarto, trincar ("Vidro do pote trinca").

Uma cabeça acomodada num Berço sempre parece cheia e abastecida. Cabeças de criaturas em potes, torretas e montarias não
mostram nada disso.

## O Menu do pote

**Menu do pote**, em qualquer forma de pote. Sete espaços de módulo, cada um com moldura; os que passam do nível do seu
pote ficam fechados e dizem qual pote os abre. Um de cada módulo. Aponte para um espaço vazio e ele diz o que vai ali.
Um **espaço de recarga** para redstone, blocos de redstone, Frascos de Soro e Remendos de Vidro (o que sobrar volta
quando você fecha o menu); aponte para ele vazio para ver quanto vale cada um. A barra de carga, que mostra o valor
exato ("11.416 / 100.000 FE") quando você aponta para ela. Dois botões: **Entregador** e **Desistir**. Como corpo
conectado: "O menu do pote está com sua cabeça. Troque para ela primeiro."

## Andando por aí como pote

Por padrão, aperte **V** para tombar o pote e rolar a um oitavo da velocidade de caminhada. O mundo fica de lado. Aperte de novo para se endireitar. Com o [módulo opcional Rodinhas](modules.md#rodinhas-e-tombar-o-pote) e carga, a mesma tecla baixa ou recolhe as rodas. Um pote também pode andar de barco ou de carrinho de mina.

**A Carona** (com o Vanilla Backport). Aperte **Usar** num ghast feliz adulto com arreio sendo um pote sozinho e você
fica no banco da frente: uma cadeirinha prende você com o cinto, os óculos dele descem, e ele voa para onde você olha,
exatamente como faria com um jogador na frente (**Pular** sobe). **Agachar** deixa você no teto dele, onde ele fica
parado e firme embaixo de você. "Um ghast feliz aceitou carregar você. Ele não assinou nada. Que continue assim: a
felicidade dele não tem contrato." Ele recusa sem arreio ("Sem arreio, sem passeio. Coloque um com as mãos, ou peça a
um colega."), sendo ghastling ("Esse aí ainda é estagiário do ar. Espere ele crescer."), no quadro de funcionários
("Esse ghast está batendo ponto. Funcionário não é carro da firma.") ou com alguém na frente: um estranho ("Esse ghast
já está dando carona. Peça ao motorista que confie em você.") ou um amigo ("O banco da frente está ocupado. Pote viaja
na frente, ou não viaja."). Embarcar encerra o voo da Hélice, e um pote sentado não se machuca nas paredes em que o
ghast bate. A metade de você que fica a bordo depois de uma **Troca** mantém o assento. 500 blocos voados rendem
**Carona Corporativa**.

Um pote num barco amarrado à guia de um ghast feliz vira carga: não consegue remar, e a guia ergue o barco, pote e
tudo. "Frete aéreo para cabeças. Mantenha a tampa dentro do barco." 100 blocos voados assim rendem a conquista oculta
**Classe Carga**.

## O Entregador

Como pote ou num soquete, veja a taxa e o prazo no **Menu do pote** ou use `/headoffice courier quote`.
Aperte **Entregador** ou use `/headoffice courier` para buscar seu corpo ou cadáver. A menos de 8 blocos, vá até ele.

**Tem resgate até com 0 FE.** A Noggin & Sons cobra um quinto da capacidade de um pote básico (20.000 FE por padrão)
ou o saldo que restar, o que for menor. O prazo só corre enquanto você está online. Repita o comando para acompanhar
a entrega sem pagar de novo.

| Retirada | Prazo |
| --- | --- |
| Corpo vivo na mesma dimensão | 30 s |
| Cadáver com tudo o que estiver nele | Some 30 s |
| Cadáver sem carga suficiente no pote para pagar a taxa inteira | Some até 15 s, na proporção da carga que faltar |
| Travessia entre dimensões | Some 30 s |
| Mesma dimensão com rota por Mastros Retransmissores ligados na hora do pedido | Desconte 15 s |

A rota pelos mastros exige qualidade de sinal de pelo menos 20 antes dos efeitos do clima e do terreno.
A conexão direta sozinha não dá desconto. Se o corpo morrer ou a entrega passar a cruzar dimensões, o Entregador
atualiza o prazo uma vez por mudança. A travessia também cancela o desconto dos mastros. A taxa continua a mesma.

Deixe espaço ao seu lado em chão firme. O Entregador evita fogo, lava, blocos de magma e fogueiras acesas. Num ghast feliz, o corpo ocupa um assento livre ou aguarda o pouso. Se a entrega falhar, o corpo for substituído ou você deixar de ser pote, a taxa volta para você.

Com um bom sinal, aperte **Trocar** para voltar a um corpo vivo. Se for um cadáver, desmonte e [recoloque a cabeça](#recolocando-a-cabeça). O frete não inclui montagem.

## Morte do corpo e cadáveres

Um corpo ocioso tem 10 corações e veste sua armadura de peito, pernas e pés. Morto, ele se deita como cadáver.

![Visto de lado, um corpo sem cabeça estremece, senta com força quando os joelhos cedem e tomba de costas](../../images/corpse.gif)

*Um corpo morrendo onde estava, visto de lado.*

Um corpo que morre senta com força quando os joelhos cedem, depois tomba de costas com um baque e três últimos bipes do
colar. Se estava esperando ocioso, o dono é avisado no chat: "Seu corpo faleceu. O RH mandou um cartão." O cartão fica
sobre o peito, sob as mãos cruzadas; enquanto alguém está com os pertences abertos, as mãos se afastam. O seu próprio
cadáver solta um pequeno sinalizador laranja a cada dois segundos, que só você vê, e, como pote, a seta da barra de
conexão aponta para ele.

Se o corpo **conectado** morrer, você acorda no pote com a vida cheia. Por padrão, o inventário e a armadura ficam no cadáver. A opção `linkLossInventory` do servidor permite manter os itens do inventário com você ou derrubá-los. Se o corpo cair no vazio, procure o cadáver onde ele pisou pela última vez.

O cadáver não sofre dano. Quando estiver num corpo, aperte **Usar** para ver os pertences. Sua equipe e as pessoas [de confiança](commands.md) também podem abri-los. Só você pode recolocar a própria cabeça.

## Recolocando a cabeça

**O Kit de Sutura preserva o pote.** Junte uma linha, uma pepita de ferro, um frasco de Soro Craniano e uma bola de slime ou favo de mel na grade do inventário. Leve um kit antes de assinar o Formulário 27-B. Ele funciona mesmo que acabe no cadáver.

| Sua situação | O que fazer |
| --- | --- |
| Carregando a própria cabeça | Segure **Usar** com o kit por três segundos. Aguarde o toque da campainha. |
| No pote, junto ao corpo vivo | Use o kit no corpo para recolocar a cabeça. Só apertar **Trocar** mantém a conexão. |
| No pote, junto ao próprio cadáver | Desmonte primeiro. Aperte **Usar** no cadáver sem agachar. Um kit no seu inventário ou nos pertences do cadáver é usado automaticamente, mesmo sem Braço Manipulador. |

Você volta ao corpo com os módulos e um pote vazio do mesmo tipo. Os óculos e a Câmera de Colar voltam um pouco gastos, com as melhorias e o emaranhamento intactos. O enjoo dura 30 segundos. Se usar um cadáver, você recupera os pertences e volta com **três corações**. Procure no chão o que não coube no inventário.

### Sutura de emergência

**Você perde o pote, mesmo que seja de um modelo avançado.** Os módulos ficam com você, e a recuperação do corpo e dos pertences é a mesma descrita acima. Para conservar o pote, retire os materiais e faça um kit.

1. Como pote, desmonte e fique junto ao **próprio cadáver**. Aperte **Usar** sem agachar. Se não houver kit em nenhum dos dois inventários, os pertences se abrem e começa o prazo de 15 segundos.
2. Feche o inventário e esvazie **as duas mãos**. Segure **Agachar** e aperte **Usar** no mesmo cadáver em até 15 segundos após a abertura.
3. Se o prazo acabar, aperte **Usar** sem agachar para recomeçar. Se houver um kit ao confirmar, ele terá prioridade e seu pote será preservado.

## Desistir

O botão **Desistir** do **Menu do pote**, após uma confirmação: "Sua cabeça desiste. Você morre, seus módulos caem e
você renasce com um corpo." O pote não é devolvido.

## A Impressora de Corpos

![A Impressora de Corpos terminando uma impressão: a porta da cabine se abre e um corpo novo sai](../../images/body_printer.gif)

*O fim de uma impressão: aperte **Imprimir** como pote, com tudo carregado.*

Perdeu seu corpo de vez? A **Impressora de Corpos** imprime um novo, com Câmera de Colar instalada. Receita: lingote,
vidro, lingote; servo, pistão, servo; lingote, bloco de redstone, lingote. É uma cabine de fotos de dois blocos de
altura.

Coloque 16 carnes podres, 8 blocos de osso, 4 blocos de redstone, 8 bolas de slime e 2.000 mB de soro (frascos, baldes
ou canos; o tanque comporta 4.000), armazene 200.000 FE (ela comporta 250.000 e recebe até 5.000 FE por tick) e então
aperte **Imprimir** como pote. Nada é consumido até que a energia da impressão inteira esteja armazenada. Um minuto
depois, o corpo está de pé na frente da impressora: "Seu corpo novo está pronto. Está um pouco úmido." O corpo novo
substitui o antigo; um corpo antigo que esteja de pé cai. Se você estiver num corpo quando ela terminar, o novo espera
no tanque até você ser um pote.

Durante a impressão, a barra de impressão desce pela cabine e o corpo toma forma embaixo dela, depois ganha cor de cima
para baixo; no fim, a porta se abre e o corpo sai. Com os quatro materiais carregados, o cabeçote de impressão espera no
meio. Se faltar energia no meio da impressão, a barra cede e a lâmpada enfraquece.

Recusas: "Corpos são para cabeças em potes. Volte decapitado.", "Faltam 4 de Bola de Slime. Coloque e aperte Imprimir
de novo.", "Pede 200 kFE; tem 100. Alimente a Pilha Galvânica.", "Já está imprimindo, faltam 40 s.
Espere o corpo."

### Impressão sob Encomenda

![A Impressora de Corpos no fim da impressão de uma vaca: a forma da vaca está na cabine, atrás da porta de vidro; a porta se abre, a vaca hospedeira sem cabeça sai para a soleira, se sacode num borrifo de gotas brancas e fica parada; a lâmpada no topo passa de âmbar para verde](../../images/print_to_order.gif)

*Uma vaca impressa a partir de uma Fração de DNA: a hospedeira sai pela porta e se sacode para secar.*

A impressora tem um quinto espaço, o **Molde**. Ponha nele uma **Fração de DNA** de qualidade 40 ou mais e a
impressora imprime um **hospedeiro sem cabeça** dessa espécie em vez do seu próprio corpo. A tela mostra o nome da
espécie e o tamanho dela, e os materiais necessários. Qualquer um, em qualquer forma, pode apertar **Imprimir** para uma
espécie; quem apertou é o empregador do hospedeiro. Um minuto depois, o hospedeiro sai pela porta, se sacode como um
cachorro molhado e fica de pé: "Seu pedido (Vaca) está pronto. Está um pouco úmido." O frescor dele é a qualidade da
fração, a sincronia é 0, e a fração é consumida. Um aldeão impresso não tem profissão ("Aldeão impresso vem sem
experiência."). Hospedeiros impressos não deixam itens ao morrer; o Jade diz "Sob encomenda. Não deixa nada ao morrer."

A porta tem um bloco de largura e dois de altura, e os materiais acompanham o tamanho:

| Tamanho | Materiais | Detalhes |
| --- | --- | --- |
| Miúdo (um quarto)<br>**Por exemplo** galinha, coelho, morcego, sapo, papagaio, bacalhau, salmão, peixe tropical, baiacu, axolote | 4 carnes podres, 2 blocos de osso, 1 bloco de redstone, 2 bolas de slime | **Soro** 500 mB<br>**Energia** 50 kFE |
| Pequeno (metade)<br>**Por exemplo** porco, ovelha, lobo, raposa, gato, jaguatirica, tatu, aranha das cavernas | 8, 4, 2, 4 | **Soro** 1.000 mB<br>**Energia** 100 kFE |
| Médio (uma impressão inteira)<br>**Por exemplo** vaca, aldeão, bruxa, zumbi, esqueleto, creeper, blaze, piglin, lula, guardião, lavagante, lhama | 16, 8, 4, 8 | **Soro** 2.000 mB<br>**Energia** 200 kFE |

Modelos marinhos (lulas, peixes, golfinhos, guardiões, axolotes) são entregues na água: "Modelos marinhos são entregues
molhados. Alague a soleira antes." Um modelo morto-vivo impresso a céu aberto durante o dia vem com um aviso: "Ele
queima no sol. Retire depois que escurecer, ou debaixo de um teto." Quebrar a impressora no meio da impressão devolve os
materiais que ela consumiu e o molde. Com o espaço vazio, a impressora imprime o seu próprio corpo exatamente como
antes.

Recusas: "Molde é Fração de DNA. Centrifugue uma Amostra de Sangue antes.", "Fração fraca demais para imprimir
(qualidade 32). Mínimo: 40.", "Esse modelo não passa pela porta." (aranha, panda, tartaruga), "Não imprimimos
antiguidades. Choque um." (um farejador), "Fóssil é para ler. Não imprimimos extintos." (uma fração fóssil), "Esse
modelo é alto demais para a cabine.", "Chefões não são impressos. O Jurídico foi muito claro.", "Nossa licença não cobre
esse modelo." (warden, guardião ancião), "Imprimimos carne. Golens e espíritos são assunto das Instalações.", "Slime é
só cabeça. Não há corpo para imprimir.", "Esse modelo não consta da nossa lista de homologados." (criaturas de outros
mods) e, com `genetics.specimenPrinting` desligado, "A impressão de espécimes não tem licença neste servidor."

---

← [Repor o manual dentro do jogo](book.md) · [Manual do jogador](README.md) · [Escolher o pote e a câmera](gear.md) →
