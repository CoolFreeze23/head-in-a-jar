[Head in a Jar](../../../README.pt-BR.md)  /  [Manual do jogador](README.md)  ·  [English](../en/power.md)

# Blocos de energia e de suporte vital

Comece pela Pilha Galvânica. Prepare a recarga, a produção de soro e um Berço para poder deixar a cabeça em casa.

[Dois blocos de altura](#dois-blocos-de-altura) · [Pilha Galvânica](#pilha-galvânica) · [Garrafa de Leyden](#garrafa-de-leyden) · [Nó de Tesla](#nó-de-tesla) · [Base de Recarga](#base-de-recarga) · [Mastro Retransmissor](#mastro-retransmissor) · [Mastro Retransmissor Mk II](#mastro-retransmissor-mk-ii) · [Bloqueador de Sinal](#bloqueador-de-sinal) · [Misturador de Soro](#misturador-de-soro) · [Berço de Suporte Vital](#berço-de-suporte-vital) · [Placa de Segurança](#placa-de-segurança) · [Materiais](#materiais)

![As máquinas da empresa enfileiradas de dia, a Cadeira de Separação mais perto, as outras sumindo ao longe](../../images/machine_row.png)

Confira a **lâmpada** na frente da máquina da Noggin & Sons para saber o que ela está fazendo. Observe as peças em movimento ou ative as legendas para identificar cada máquina pelo som.

| Lâmpada | Significa |
|---|---|
| Apagada | Desligada: sem energia, ou sem nada a fazer (**Usar** com a mão vazia mostra qual dos dois) |
| Verde | Pronta |
| Âmbar | Esperando algo que você pode resolver: uma saída cheia, uma entrada faltando, um pote cheio |
| Âmbar, pulsando | Trabalhando |
| Âmbar fraco, pulsando | Trabalhando com energia insuficiente |
| Vermelha, por dois segundos | Acabou de recusar você |

Uma recusa também diz o motivo em uma linha, toca "Noggin & Sons lamenta" e chacoalha a peça em questão.

**Alimentando as coisas.** Toda máquina recebe FE (Forge Energy) por qualquer lado, inclusive pela metade de cima: de
uma Pilha Galvânica, uma Garrafa de Leyden ou um Nó de Tesla não ligado encostados nela, de um Nó de Tesla ligado ou
dos cabos de outro mod. Esses três só mandam energia pela metade de baixo; um cabo pode puxar de qualquer metade. 1 kFE
é 1.000 FE; mB é um milésimo de balde. **Usar** um bloco de energia com a mão vazia mostra a carga dele.

## Dois blocos de altura

A maioria das máquinas tem dois blocos de altura. Das vinte e duas máquinas reconstruídas, só o Bloqueador de Sinal, o
Suporte de Funcionário, o Soquete Neural, a Placa de Segurança e uma Cabeça no Pote colocada cabem em um. Uma máquina
alta precisa do bloco de cima livre na hora de colocar: "Sem espaço acima. Precisa de dois blocos de altura." A metade
de cima (um bloco próprio, **Máquina (metade de cima)**) faz parte da máquina: clicar nela clica na máquina, quebrá-la
quebra a máquina (que cai como sempre), e funis, canos e cabos se conectam a qualquer uma das metades.

**Máquinas de um mundo mais antigo.** Uma máquina colocada antes da 0.4.0 ocupa o bloco de cima no primeiro tick, se
ele estiver vazio (ar, grama, uma camada de neve). Se houver qualquer outra coisa ali, nada é substituído: a máquina
continua com um bloco de altura e funciona como antes, mas só a metade de baixo é desenhada. No Berço de Suporte Vital,
na Base de Recarga, na Impressora de Corpos, na Matriz Cerebral, na Garrafa de Leyden e no Mastro Retransmissor a
lâmpada fica na metade de cima e também não é desenhada. Quebre o bloco de cima e a máquina ocupa a metade de cima em
até dois segundos. As máquinas que antes não tinham direção (a Pilha Galvânica, o Berço de Suporte Vital, a Base de
Recarga, o Nó de Tesla, os dois Mastros Retransmissores, o Bloqueador de Sinal e a Garrafa de Leyden) agora ficam
viradas para o norte. Tudo o que elas guardavam é mantido.

## Pilha Galvânica

![Uma Pilha Galvânica trabalhando: o parafuso da prensa girando um quarto de volta por vez, faíscas nos terminais, a lâmpada pulsando em âmbar](../../images/galvanic_pile.gif)

*A Pilha Galvânica trabalhando depois que a carne entra: **Usar** carne podre nela.*

**Monte a Pilha.** Preencha as duas colunas laterais da bancada com seis lingotes de cobre. No centro, ponha um dos combustíveis da tabela, com um Fio de Neurocobre acima e outro abaixo. A receita consome essa unidade.

**Alimente a cadeira.** No corpo, separe a quantidade de combustível desejada e use-a na Pilha. Ela recebe da sua mão tudo que couber no espaço de combustível, que aceita um tipo de item por vez. Também dá para abastecer com funil. As quantidades abaixo consideram uma operação de 40.000 FE na configuração padrão, sem outras máquinas puxando energia.

| Combustível | FE por unidade | Unidades para queimar | Total de FE |
| --- | ---: | ---: | ---: |
| Carne podre | 4.000 | 10 | 40.000 |
| Olho de aranha | 6.000 | 7 | 42.000 |
| Carne crua ou peixe cru | 3.000 | 14 | 42.000 |

De frente para a Pilha, coloque a [cadeira](chair.md#do-que-ela-precisa) no chão, bem em frente à base da Pilha. Deixe espaço à esquerda de quem se senta para a bandeja. Acompanhe a barra de energia da cadeira. A Pilha pode marcar zero enquanto transfere energia.

Mire no chão com a cadeira na mão. Uma marca ao lado do raio confirma o contato com a Pilha. Um X vermelho indica um bloco que precisa ser removido.

- Ela queima 20 FE por tick para o próprio estoque de 50.000 FE e divide a energia igualmente, até 1.000 FE por tick
  para cada uma, entre as máquinas encostadas na sua metade de baixo. **Usar** com a mão vazia mostra a carga e o
  combustível.
- Trabalhando, a manivela gira o parafuso da prensa um quarto de volta por vez, uma faísca salta entre os terminais, a
  carne solta um pouco de fumaça e de vez em quando se contrai. A prensa desce conforme cada pedaço queima. Um pedaço
  novo faz a manivela voltar; o último deixa a prensa com um suspiro.
- Se a Pilha recusar combustível, veja se o espaço está cheio ou se já tem outro item. Comida cozida não queima. A empresa tem critérios.

### Confira o combustível com um comparador

Encoste a parte de trás do comparador em qualquer uma das metades da Pilha. Ele mede a pilha de combustível na fila. Meia pilha dá sinal **8** e uma pilha cheia dá **15**. A última unidade mantém o sinal em **1** enquanto queima. No **0**, é hora de repor o combustível, mesmo que ainda haja energia armazenada.

Para acender uma luz quando o combustível acabar, aponte o comparador para um bloco sólido com uma tocha de redstone na lateral. A tocha acende quando a última unidade termina de queimar.

## Garrafa de Leyden

![Uma Garrafa de Leyden ao lado de uma Pilha Galvânica, as células de carga nas janelas acendendo conforme ela enche](../../images/leyden_jar.gif)

*Uma Garrafa de Leyden enchendo a partir da pilha atrás dela: as células acendem conforme a carga sobe.*

**Garrafa de Leyden**: fio em cima; vidro, bloco de cobre, vidro; vidro, lingote, vidro. Uma bateria de vidro numa
gaiola de transporte.

- Guarda 250.000 FE. Recebe até 2.000 FE por tick e dá até 2.000 FE por tick para cada máquina encostada na sua metade
  de baixo. Ela nunca alimenta outra Garrafa de Leyden, nem ao lado, nem empilhada acima ou abaixo.
- Nada nela se mexe. A carga aparece como células acesas em três janelas, em quatro etapas; a lâmpada pulsa enquanto
  ela enche, e uma faísca estala no botão quando ela está cheia.

## Nó de Tesla

![Dois Nós de Tesla ligados, um de frente para o outro, um arco crepitante correndo entre as esferas](../../images/tesla_node.gif)

*Dois Nós de Tesla ligados passando energia: ligue-os com a Chave Cirúrgica, primeiro o que envia.*

**Nó de Tesla**: para-raios; fio, bloco de cobre, fio; três lingotes. Uma pequena bobina de Tesla com uma esfera
montada no anel.

- Guarda 10.000 FE e recebe até 2.000 FE por tick. Ligado, envia até 2.000 FE por tick para o nó ao qual está ligado,
  a até 16 blocos, perdendo 5%. Não ligado, alimenta as máquinas encostadas na sua metade de baixo (mas não outros
  nós); o nó receptor de um par ligado faz o mesmo.
- **Chave Cirúrgica** (com formato: um lingote em cima no meio; um fio no centro com um lingote à direita; um lingote
  embaixo à esquerda): **Usar** no nó que envia ("Nó de envio escolhido: agora use o nó receptor"; o nó olha em volta
  procurando o parceiro), depois no que recebe ("Nós de Tesla ligados"). **Agachar** e **Usar** num nó o desliga.
  Qualquer uma das metades do nó serve. Cada clique que dá certo gira a chave um quarto de volta, em três estalos de
  catraca.
- A esfera de cada nó se vira para o parceiro. Enquanto a energia flui, o anel do nó que envia gira, um arco
  crepitante une as duas esferas com uma conta correndo em direção ao receptor, e uma vez por segundo o anel dá um
  tranco e a esfera se acende. A opção `photosensitive` da configuração do cliente desliga o tranco e a luz.
- Recusas: "Longe demais: os nós alcançam 16 blocos. Ponha um mais perto.", "Um nó não envia para si mesmo. Use um
  segundo nó.", "Este nó não envia para lugar nenhum. Desligue no nó que envia." A chave em qualquer outro bloco da
  empresa: "A chave só liga cada Nó de Tesla. Nada a ajustar aqui."

## Base de Recarga

![Uma cabeça no pote sobre uma Base de Recarga: a chave-faca fecha e o ponteiro do mostrador sobe](../../images/charging_dock.gif)

*Uma cabeça pousada numa Base de Recarga: carregando sua cabeça, **Usar** na base.*

**Base de Recarga**: lingote de cobre, fio, lingote de cobre; lingote, bloco de redstone, lingote. Uma placa de recarga
com chave-faca e mostrador.

- Guarda 20.000 FE e recebe até 2.000 FE por tick. Carrega a 500 FE por tick um pote parado sobre a placa, ou a sua
  própria cabeça pousada nela enquanto você está fora no corpo: carregando sua cabeça, **Usar** na base coloca a cabeça
  na placa. "Base de Recarga: carregando, 40%." e, quando termina, "Base de Recarga: seu pote está com carga completa."
- Uma cabeça pousada na placa fica de lado em relação à coluna da base, e trocar para ela faz você acordar virado para
  esse lado, para que sua visão, sua mira e a câmera em terceira pessoa fiquem livres da base.
- Quando há um pote ou uma cabeça na placa, a chave fecha e o ponteiro acompanha a carga de E até F; saem faíscas
  enquanto carrega e um sino toca quando está cheio. Sem mais nada para dar, a chave cai aberta e o ponteiro afunda
  abaixo do E.
- **Usar** com a mão vazia mostra a carga. Sem carga nenhuma, ela recusa: "A Base de Recarga está vazia. Alimente com
  uma Pilha Galvânica ou um cabo."

## Mastro Retransmissor

![Um Mastro Retransmissor girando a antena](../../images/relay_mast.gif)

*Um Mastro Retransmissor girando a antena na direção da conexão que transmite.*

**Mastro Retransmissor**: lente; fio, lingote, fio; lingote. Um poste com uma antena parabólica.

- Retransmite sua conexão por 96 blocos (veja [Qualidade da conexão](life-support.md#qualidade-da-conexão)). Guarda 100.000 FE, recebe até
  2.000 FE por tick e gasta 1 FE por tick (cerca de 83 minutos com a carga cheia), mesmo com o chunk descarregado. Um
  Cartógrafo no quadro de funcionários soma mais metade ao alcance.
- Enquanto transmite uma conexão, a antena se vira para o próximo mastro da cadeia (o último, para o seu corpo) e a
  lâmpada pulsa. A luz de sinalização aérea fica acesa enquanto ele tem energia. Sem energia, a antena murcha. Ele
  estremece com um raio a até 32 blocos quando chove.

## Mastro Retransmissor Mk II

![Um Mastro Retransmissor Mk II girando a antena sobre o tripé](../../images/relay_mast_mk2.gif)

*Um Mastro Retransmissor Mk II virando a antena para um novo salto.*

**Mastro Retransmissor Mk II**: Chip Sináptico; fio, Mastro Retransmissor, fio; bloco de ouro. Como o Mastro, com 192
blocos. A plataforma da lâmpada sobe acima da antena enquanto ele transmite uma conexão, e o farol brilha enquanto ele
tem energia.

## Bloqueador de Sinal

![Um Bloqueador de Sinal com energia, a turbina girando em cima](../../images/signal_jammer.gif)

*Um Bloqueador de Sinal com energia, a turbina girando.*

**Bloqueador de Sinal**: fio, Chip Sináptico, fio; ametista, lingote, ametista; fio, bloco de redstone, fio. Um bloco
de altura, com uma turbina em cima.

- Corta a conexão dos outros para 30% num raio de 16 blocos. Quem o colocou, as pessoas em quem essa pessoa confia e o
  time dela são poupados. Um bloqueador colocado por comando não tem dono e não poupa ninguém. Guarda 100.000 FE e
  gasta 4 FE por tick.
- Com energia, a turbina gira devagar. Quando ele corta a conexão de alguém, a turbina acelera com força, ele crepita
  e a grade se enche de estática.

## Misturador de Soro

![Um Misturador de Soro trabalhando, as tampas das latas subindo e o soro borbulhando no tanque](../../images/saline_mixer.gif)

*O Misturador de Soro preparando um lote: começa sozinho quando a água e os ingredientes estão dentro.*

**Misturador de Soro**: lingote, balde, lingote; fio, caldeirão, fio; lingote, redstone, lingote. Uma máquina de
refrigerante de lanchonete.

- 1.000 mB de água + açúcar + alga (ou alga seca) + redstone + 2.000 FE em 10 segundos = 1.000 mB de soro. Começa
  sozinho quando tudo está dentro; um lote que fica sem algo espera onde parou. Um Pescador no quadro de funcionários
  mistura 25% mais rápido.
- Guarda 4.000 mB de água, 4.000 mB de soro e 20.000 FE (até 1.000 FE por tick). **Usar** abre a tela dele. **Usar**
  um balde de água nele despeja a água; um balde vazio tira 1.000 mB de soro. Frascos de vidro no espaço de frascos
  enchem com 250 mB cada. Canos colocam água e tiram soro.
- Passe o cursor sobre um medidor para conferir a quantidade e a capacidade. Quando o painel indicar **Frasco no alto à direita**, coloque os frascos vazios ali. Retire os cheios à direita.
- Misturando, as tampas das latas de açúcar, alga e redstone sobem uma de cada vez e soltam uma dose, a pá gira e o
  soro borbulha. Engarrafando, a torneira é puxada e o soro escorre para o frasco. Uma bandeira sobe quando há frascos
  prontos. O tanque e o visor de água mostram o quanto estão cheios.
- Recusas: "Falta Soro Craniano no Misturador para encher um Balde." e, para o líquido errado, "Misturador de Soro não
  aceita Lava. Veja do que precisa."

**Na grade de criação**, junte um frasco de água, açúcar, redstone e alga ou erva marinha. A receita rende dois frascos de Soro Craniano. O Misturador aceita alga ou alga seca no espaço de plantas. Reserve a erva marinha para a grade.

Use um balde vazio no Misturador para obter um **Balde de Soro Craniano**. Um frasco contém 250 mB e um balde contém 1.000 mB. Use frascos para completar o pote. Os dois recipientes abastecem o Berço e a Impressora de Corpos. Se despejar o soro, dá para nadar no líquido verde-azulado.

## Berço de Suporte Vital

![Uma cabeça acomodada num Berço de Suporte Vital: o cobertor estendido sobre ela e o fole nas costas subindo](../../images/life_support_cradle.gif)

*Uma cabeça acomodada no Berço: carregando sua cabeça, **Usar** no Berço vazio.*

**Berço de Suporte Vital**: vidro, vazio, vidro; fio, vazio, fio; três lingotes. Uma poltrona de orelhas que mantém uma
cabeça viva.

- Guarda uma cabeça acomodada, a salvo de qualquer dano. A cada segundo repõe o soro da cabeça a partir do tanque de
  4.000 mB, dá até 10.000 FE de carga e gasta 100 FE; a cada 10 segundos conserta um ponto de vidro. O soro e o vidro
  funcionam sem energia; a carga precisa dela. Uma cabeça acomodada não bebe soro. Ele guarda 50.000 FE (até 2.000 FE
  por tick). Quebrado, ele pousa a cabeça. Não muda a conexão.
- **Acomodar uma cabeça**: carregando sua cabeça, **Usar** no Berço vazio. Como pote, **Usar** nele para subir na
  almofada ("Você se acomoda no Berço. Troque agora e sua cabeça fica nele."). Sentado ali, você é mantido abastecido
  como uma cabeça acomodada, pelo mesmo tanque e reserva; use **Trocar** e sua cabeça fica acomodada. Ou tenha um a até
  3 blocos da Cadeira de Separação quando for operado. Para tirar a cabeça, **Usar** no Berço com uma Bolsa de Cabeça
  com você.
- Ao acomodar, a mangueira se encaixa na válvula do pote e um cobertor é estendido sobre o colo. Com energia, o fole
  nas costas respira devagar enquanto a cabeça estiver ali. Ao retirar, a mangueira e o cobertor voltam ao lugar. A
  bolsa de soro mostra o nível.
- Qualquer outra pessoa que o use fica sabendo de quem é a cabeça e, se faltar energia ou soro, o que trazer: "Este
  Berço está sem energia. Coloque uma Pilha Galvânica ao lado.", "Este Berço não tem soro para dar. Encha com Soro
  Craniano." ou "Sem energia nem soro: Pilha Galvânica ao lado e Soro Craniano dentro." Outras recusas: "O Berço está
  vazio. Traga sua cabeça numa Bolsa de Cabeça e use-o.", "Sua cabeça está aqui. Traga uma Bolsa de Cabeça para
  tirá-la.", "O tanque do Berço está cheio. Guarde o frasco.", "O Berço só aceita Soro Craniano.", "Sem espaço para
  entrar. Libere o espaço acima do Berço."
- **Terapia de Reidratação**, para um ghast seco (com o Vanilla Backport) ou, desde a 0.8.4, uma cabeça enxugada (veja
  [Terapia de Reidratação](downsizing.md#terapia-de-reidratação)). Aperte **Usar** com um ghast seco num Berço sem cabeça, com
  energia e pelo menos 100 mB de soro. Ele fica na poltrona debaixo do cobertor por quatro etapas de mais ou menos um
  minuto (100 mB de soro por etapa, 100 FE por segundo), passando de cinza e carrancudo a branco e sorridente e
  flutuando um pouco mais alto a cada etapa, enquanto o fole acelera e o prontuário no braço ganha um tique vermelho.
  Aí o cobertor é jogado no braço e um ghastling sai flutuando, no Jovem Aprendiz: "Seu novo colega está pronto. Está
  um pouco úmido." Seco ou sem energia, ele espera; quebrado, o ghast seco volta ("Terapia interrompida. Vai ter que
  começar tudo de novo."). De mão vazia: "Em reidratação: etapa 2 de 4. Favor não bater no vidro." Nenhuma cabeça se
  acomoda enquanto alguém está em terapia. O prontuário fica pendurado em todo Berço, em branco quando não há
  ninguém.

### Monitore o Berço

Encoste a parte de trás do comparador em qualquer metade do Berço. Uma cabeça acomodada ou um paciente em tratamento ocupa a vaga. Um pote sentado na almofada ainda não deu entrada.

| Sinal | O que significa |
| --- | --- |
| **0** | Vaga livre, independentemente das reservas. |
| **1** | Vaga ocupada e sem energia. Confira primeiro a alimentação elétrica. |
| **2** | Vaga ocupada e com energia, mas o tanque de soro está vazio. |
| **3–15** | Vaga ocupada e com energia. O sinal aumenta com o nível de soro. Meio tanque dá **9** e o tanque cheio dá **15**. |

### Despesas de Viagem

1. Deixe a cabeça no Berço e saia para minerar com o corpo conectado na mesma dimensão.
2. Escolha um ponto onde **você e o minério estejam a pelo menos 32 blocos do Berço na horizontal**. Mantenha o sinal. Em terreno plano, de 32 a 36 blocos ainda é perto o bastante para os Óculos Retransmissores Mk I, que têm alcance de 48 blocos.
3. Extraia o minério e pegue um dos itens que caíram. Ao receber o aviso da amostra, volte com um item desse tipo até **três blocos** do mesmo Berço. Deixe a cabeça no lugar até ganhar a conquista.

O Financeiro reembolsa **25 pontos de experiência** uma única vez. Você fica com a amostra. Se a perder, minere outra. Se voltou a controlar a cabeça, acomode-a de novo e faça outra viagem.

## Placa de Segurança

![Uma Placa de Segurança numa parede de tijolos de pedra usada catorze vezes, um aviso por segundo: de "CABEÇAS DEVEM FICAR PRESAS SEMPRE" passando por "DOLORES ESTÁ OUVINDO" até os dois novos, "SILÊNCIO: WARDEN TRABALHANDO" e "FAVOR NÃO BATER NO VIDRO"](../../images/safety_placard.gif)

*Uma Placa de Segurança trocando de aviso: **Usar** nela.*

**Placa de Segurança**: corante amarelo, corante preto, corante amarelo; corante amarelo, lingote, corante amarelo
(rende 4). Fica pendurada na parede. **Usar** nela mostra o próximo de vinte e sete avisos da empresa, de "CABEÇAS
DEVEM FICAR PRESAS SEMPRE" a "A CAIXA DE ENTRADA É DE COBRE", entre eles "CORPO SAUDÁVEL, CORPO PRODUTIVO"; com o
Vanilla Backport, mais três para os novatos. Seis têm desenho: um pincel e uma picareta riscada em "PINCELE, NÃO
QUEBRE", um tentáculo dando tapinhas numa cabeça em "CUIDADO: TENTÁCULOS", uma cabeça num pote empurrada num sorriso
em "SEJA FELIZ COMO O GHAST FELIZ" e, em cobre, um golem aposentado ao lado de um porquinho-cofre em "O COBRE NÃO
COBRE A PENSÃO", um favo de mel e o golem num círculo vermelho em "COLEGA NÃO SE ENCERA", e uma carta entrando num baú
de cobre aberto em "A CAIXA DE ENTRADA É DE COBRE". O aviso é pintado na placa no idioma do seu jogo e lido acima da
sua barra de itens.

## Materiais

| Material | Receita |
|---|---|
| **Mistura de Aço Cirúrgico** | Lingote de ferro, farinha de osso e carvão mineral ou vegetal, em qualquer ordem |
| **Lingote de Aço Cirúrgico** | funda a mistura na fornalha (10 s) ou no alto-forno (5 s); nove a partir de um bloco |
| **Bloco de Aço Cirúrgico** | nove lingotes |
| **Fio de Neurocobre** | lingote de cobre, redstone, lingote de cobre em linha (rende 4) |
| **Lente** | vidro, fragmento de ametista, vidro em linha |
| **Servo** | pistão em cima; lingote, fio, lingote embaixo |
| **Chip Sináptico** | quartzo, fio, quartzo; lingote de ouro, lápis-lazúli, lingote de ouro embaixo |
| **Cabeçote de Excisão** | Bloco de Aço Cirúrgico em cima; servo, lente, tesoura; bloco de redstone embaixo |
| **Console da Cabine** | fio, painel de vidro, fio; lingote, repetidor, lingote; fio embaixo |
| **Lâmina de Reposição** | dois lingotes e um diamante, sem formato |

---

← [Escolher o pote e a câmera](gear.md) · [Manual do jogador](README.md) · [Melhorar o pote](modules.md) →
