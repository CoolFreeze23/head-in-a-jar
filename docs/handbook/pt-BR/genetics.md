[Head in a Jar](../../../README.pt-BR.md)  /  [Manual do jogador](README.md)  ·  [English](../en/genetics.md)

# Departamento de Genética

Escolha a ferramenta de coleta, sequencie o DNA e veja quais corpos aceitam cada gene.

[Colhendo amostras](#colhendo-amostras) · [Pote de Sanguessugas](#pote-de-sanguessugas) · [Centrífuga](#centrífuga) · [Sequenciador de DNA](#sequenciador-de-dna) · [Emendador de Genes](#emendador-de-genes) · [Injetando](#injetando) · [Lavagem Genética](#lavagem-genética) · [Toda criatura carrega um gene](#toda-criatura-carrega-um-gene) · [Todos os genes](#todos-os-genes)

O Departamento de Genética toma emprestado o que outras criaturas têm de melhor e põe em você, nos seus hospedeiros e
nos seus mechas. O trabalho segue cinco etapas:

1. **Colete** uma **Amostra de Sangue** com uma ferramenta de coleta.
2. **Centrifugue** a amostra na **Centrífuga** até virar uma **Fração de DNA**.
3. **Leia** a fração no **Sequenciador de DNA**, que a soma à sua biblioteca de genes.
4. **Emende** até três genes num **Cartucho de Soro Genético** no **Emendador de Genes**.
5. **Injete** o soro: no seu próprio corpo, na **Estação de Injeção**, ou à mão num hospedeiro ou num mecha com Portas
   Genéticas.

**Leia isto antes de emendar.** Todo gene tem um **peso**. O peso de um soro é a soma dos pesos dos genes, e cada alvo
tem um limite:

| Alvo | Peso máximo por soro | Soros que comporta | Pode rejeitar |
|---|---|---|---|
| Seu próprio **corpo** (Estação de Injeção) | 3 | 2 | sim |
| Um **hospedeiro** (à mão) | 6 | 1 | sim |
| As **Portas Genéticas** de um mecha (à mão) | 8 | um por porta | nunca |

Um corpo, portanto, só aceita genes de peso 1 a 3. A maioria dos vistosos (Piscar do Ender, Olho de Guardião, Sopro
Gélido e todos os lendários) pesa de 4 a 6 e só vai num hospedeiro ou num mecha. Os dois genes ativos que um corpo
pode carregar são **Corrente de Breeze** e **Redemoinho do Saci**. A tabela completa de genes está no fim desta seção.

Os genes só funcionam no seu corpo enquanto você está na forma **corpo** ou **conectado**. Eles pertencem ao corpo:
ficam com ele quando você tira a cabeça e voltam quando você a põe de novo. Sobrevivem à morte, a menos que o servidor
defina `keepGenesOnDeath` como false. Em corpos e hospedeiros, os números de um gene valem 70%; num mecha, a força é
total.

## Colhendo amostras

Toda ferramenta de coleta funciona do mesmo jeito: **Use** numa criatura viva, com o corpo no lugar. Você recebe uma
**Amostra de Sangue** com o nome da criatura ("Amostra de Sangue (Vaca)"), e a ferramenta perde um ponto de
durabilidade. Ferramenta que machuca causa 1 de dano, mas **nunca tira o último ponto de vida de uma criatura**:
nenhuma amostra custa a vida de um espécime. A coleta leva um instante na sua mão: a agulha entra, fica enquanto aspira
(um pequeno plic molhado, "Seringa aspira") e sai.

| Ferramenta | Amostra | Limites |
| --- | --- | --- |
| **Seringa**<br>**Receita (com formato)** pepita de ferro sobre vidro sobre um Lingote de Aço Cirúrgico | **Coleta de** tudo que tem sangue<br>**Qualidade** 30-60 | **Machuca** sim<br>**Atravessa couro grosso** não<br>**Durabilidade** 32 |
| **Seringa de Precisão**<br>**Receita (com formato)** uma Lente entre duas pepitas de ouro, uma Seringa sob a Lente | **Coleta de** tudo que tem sangue<br>**Qualidade** 60-90 | **Machuca** não<br>**Atravessa couro grosso** não<br>**Durabilidade** 64 |
| **Agulha Leviatã**<br>**Receita (com formato)** uma Seringa de Precisão entre dois fragmentos de netherita | **Coleta de** tudo que tem sangue<br>**Qualidade** 50-80 | **Machuca** sim<br>**Atravessa couro grosso** sim<br>**Durabilidade** 16 |
| **Broca de Medula**<br>**Receita (com formato)** Servo numa cruz de três Lingotes de Aço Cirúrgico, Fio de Neurocobre embaixo | **Coleta de** medula (esqueletos, o Wither)<br>**Qualidade** 40-80 | **Machuca** sim<br>**Atravessa couro grosso** sim<br>**Durabilidade** 64 |
| **Torneira de Óleo**<br>**Receita (com formato)** um balde entre dois Lingotes de Aço Cirúrgico na diagonal | **Coleta de** óleo (golens de ferro, carcaças, mechas)<br>**Qualidade** 40-80 | **Machuca** não<br>**Atravessa couro grosso** sim<br>**Durabilidade** 64 |
| **Armadilha de Ecto**<br>**Receita (com formato)** Lingote de Aço Cirúrgico sobre uma lanterna das almas, quatro vidros em volta | **Coleta de** ecto (obsessor, sereno, breeze, golem de neve)<br>**Qualidade** 40-80 | **Machuca** não<br>**Atravessa couro grosso** sim<br>**Durabilidade** 64 |

- A **qualidade** é sorteada dentro da faixa da ferramenta e depois cortada em até metade numa criatura ferida
  (inteira com a vida cheia, metade com um décimo), e cortada em mais 20 se ela estiver envenenada, definhando ou em
  chamas. Criaturas saudáveis e calmas dão o melhor sangue.
- **Couro grosso:** chefões, o Guardião-ancião e o Warden. "O couro é grosso demais: use uma Agulha Leviatã". As
  ferramentas para os sem sangue também atravessam, então a Broca de Medula colhe amostra do Wither.
- Criaturas **sem sangue**: "Sem sangue aqui: use uma Broca de Medula, Torneira de Óleo ou Armadilha de Ecto". Uma
  ferramenta para os sem sangue numa criatura com sangue: "Ferramenta errada para esta criatura. A descrição dela diz de
  quem ela tira." Em outro tipo sem sangue, ela diz a ferramenta que aquela criatura pede: uma Broca de Medula num golem
  de ferro diz "Ferramenta errada para esta criatura. Use a Torneira de Óleo."
- Jogadores não são espécimes: "Colegas não são amostras. Tire de uma criatura."
- O Dragão do Ender pode fornecer amostra pela Agulha Leviatã, ou pelo jeito fácil: ponha **Bafo do Dragão** na
  Centrífuga.
- Dez amostras rendem **Sede de Sangue**.
- **A Biblioteca Viva:** uma cabeça colocada, ou uma cabeça num Pedestal de Torreta, Suporte de Funcionário, Soquete
  Neural ou Matriz Cerebral, dá uma amostra por dia à ferramenta de sempre, com qualidade de 70 a 95 seja qual for a
  ferramenta (50 a 75 para um troféu ou uma cabeça com a tigela vazia), sem dano nenhum: ela faz careta. Use a
  ferramenta no pedestal ou na estação (agachado também funciona); uma Matriz Cerebral dá da primeira cabeça que ainda
  não doou hoje. De novo no mesmo dia: "Já doou sangue hoje. O RH exige um dia de descanso."; uma Matriz em que todas as
  cabeças já doaram: "O Conselho inteiro doou sangue hoje. A reunião continua." Só o empregador da cabeça e quem ele
  autoriza podem tirar sangue de uma cabeça que tem empregador. Uma cabeça de pedestal no quadro de funcionários perde
  10 de moral; cabeças de estação, não. A mesma cabeça sangrada à mão em sete dias diferentes rende **Banco de Sangue**.
  O valor de servidor `heads.livingLibrary` desliga o recurso.

A descrição de uma amostra mostra a qualidade, o tipo sanguíneo da criatura, os genes que ela carrega e quantas
leituras automáticas de amostras desse nível são necessárias para ler cada gene até um Rascunho. Uma criatura sem genes
(um cavalo-zumbi, ou uma criatura de um mod que não tem nenhum) diz "Não carrega genes legíveis".

**Tipos sanguíneos.** Sangue quente, sangue frio e icor são todos carne e se misturam. Sangue do Ender, de enxofre, de
cova e arcano só combinam consigo mesmos. Medula, óleo e ecto são sem sangue. Jogadores têm sangue quente. Um soro pode
ser rejeitado quando um gene nele vem apenas de criaturas cujo sangue não combina com o do alvo (veja Injetando).

## Pote de Sanguessugas

![Um Pote de Sanguessugas visto de frente, com uma vaca atrás piscando em vermelho enquanto uma amostra é tirada e a manivela girando](../../images/leech_jar.gif)

*O Pote de Sanguessugas tirando amostra de uma vaca ao lado, a cada 30 segundos, sozinho.*

O **Pote de Sanguessugas** (vidro em toda a volta, um Lingote de Aço Cirúrgico em cima, uma bola de slime no meio) é o
banco de sangue de uma fazenda de criaturas: uma máquina de chiclete de dois blocos de altura com uma sanguessuga no
globo. A cada 30 segundos, tira uma amostra de uma criatura em cima dele, ao lado ou logo embaixo, causando 0,5 de dano
(um quarto de coração). As amostras são pequenas: qualidade 15-35 antes da regra da vida. Nunca tira amostra de
jogadores, de couros grossos nem dos sem sangue. Comporta nove amostras e então para. **Use** para esvaziá-lo no seu
inventário ("9 amostras"), ou retire com um funil. Não precisa de energia. Um Pote de Sanguessugas encostado numa
cabeça colocada tira sangue dela uma vez por dia, na qualidade da cabeça, e passa o resto do dia na fazenda; ao lado de
uma cabeça da qual não consegue tirar (sem sangue, ou de couro grosso demais) e sem mais nada para cultivar, a lâmpada
fica âmbar, e o Jade diz por quê.

Quando uma criatura para ao lado, a sanguessuga acorda, vira para ela e se aperta contra o vidro. Cada amostra faz o
bico saltar, gira a manivela e solta um frasco na janelinha sob o globo. Ao ser esvaziado, a manivela gira duas vezes e
os frascos caem tilintando. Cheio, a sanguessuga emburra.

Como as seringas, as sanguessugas nunca tiram o último ponto de vida de uma criatura: fazenda não é matadouro.

## Centrífuga

![Uma Centrífuga girando, os quatro suportes se abrindo para fora sob a cobertura listrada](../../images/centrifuge.gif)

*A Centrífuga girando amostras: coloque Amostras de Sangue.*

**Centrífuga:** quatro Lingotes de Aço Cirúrgico, Fio de Neurocobre, dois lingotes de cobre, um Servo e redstone. Dois
blocos de altura.

Coloque uma Amostra de Sangue. Oito segundos e cerca de 3.000 FE depois, você tem uma **Fração de DNA** da mesma
criatura e qualidade, e um **Frasco de Plasma**. Bafo do Dragão vira uma Fração de DNA de Dragão do Ender de qualidade
60 e uma garrafa vazia. Um ghast seco (com o Vanilla Backport) vira uma Fração de DNA de ghast feliz de qualidade 50,
sem frasco: "Ele se reidrata um pouquinho." Comporta 20.000 FE (até 1.000 FE por tick). Saída cheia ou uma oscilação
de energia a pausam ("Pausado: saída cheia", "Pausado: sem energia"); ela continua de onde parou. Funis podem
abastecê-la e esvaziá-la.

O rotor acelera e os quatro suportes se abrem para fora conforme ganha velocidade. Carregue de uma a três amostras e
ela roda desequilibrada, bambeando, com "PLEASE BALANCE ROTOR" na lateral; com quatro, roda lisa. A gaveta desliza para
fora enquanto a tela está aberta, e uma bandeira sobe quando há algo para retirar.

**Fósseis.** Pincelar areia ou cascalho suspeitos num poço do deserto, numa pirâmide do deserto, em ruínas da trilha ou
numa ruína oceânica desenterra uma **Amostra Fossilizada** uma vez em 15, ao lado do achado ("Amostra (Desconhecida).
Idade estimada: anterior à empresa."). Um bloco posto à mão, ou cujo achado foi sorteado antes da 0.8.2, não dá
nenhuma. A Centrífuga gira uma em 12 segundos por 3.000 FE numa Fração de DNA de qualidade 30 a 50, marcada com o
lugar, e devolve a garrafa de vidro. O que era combina com onde foi achada: um cascoso, um camelo ou um coelho do
deserto; um farejador, uma tartaruga ou um golfinho de uma ruína oceânica morna; um afogado, um bacalhau ou uma lula de
uma fria; e das ruínas da trilha uma criatura de terra de que a sua equipe ainda não colheu amostra. Só fósseis do deserto e das ruínas da trilha têm uma chance em 20 de revelar uma ficha sigilosa. O deserto dá o gigante. As ruínas priorizam uma amostra que falta do ilusionista ou (num mundo sem
o conteúdo Mounts of Mayhem do Vanilla Backport) o cavalo-zumbi. A máquina gira para quem a abriu por último, ou para
quem pincelou o fóssil quando um funil a abastece; cada membro daquela equipe que estiver online ganha **Datado a
Carbono**. Fóssil é para ler: a Impressora de Corpos não imprime um, e uma seringa numa Amostra Fossilizada diz "Já doou
sangue. No Cretáceo."

## Sequenciador de DNA

![Um Sequenciador de DNA registrando bases: teclas apertadas uma a uma e a bandeira de chamada mudando de cor](../../images/dna_sequencer.gif)

*Uma leitura automática: coloque uma Fração de DNA e aperte **Auto**.*

**Sequenciador de DNA:** quatro Lingotes de Aço Cirúrgico, uma Lente, dois lingotes de cobre, um Chip Sináptico e
redstone. Uma caixa registradora de dois blocos de altura. Comporta 40.000 FE (até 2.000 FE por tick).

Cada leitura consome uma Fração de DNA. Identifique as bases manualmente para ganhar [Letras Miúdas](advancements.md#pesquisa). A leitura automática continua contribuindo para sua pesquisa.

- **Auto.** Aperte **Auto** para processar uma fração a cada 10 segundos por 4.000 FE por leitura. A precisão básica é de **60%**. Com um [Bibliotecário](board.md#suporte-de-funcionário), sobe para 75% sem salário ou 90% com o pagamento em dia. O modo automático continua enquanto chegarem frações. Aperte de novo para parar.
- **Chame as bases você mesmo.** Doze letras passam pela tela. Chame cada uma na vez com os botões **A**, **C**,
  **G** e **T** (as mesmas letras do teclado funcionam com a tela aberta). Quando entra a décima segunda, a leitura
  acontece na hora por 4.000 FE: precisão de 50%, mais 50% proporcional a quantas você acertou. "Acertou 11 de 12
  bases". Um pote equipado com um **Coprocessador Cortical** tem um erro perdoado.

Cada base lida é registrada na caixa: a tecla desce, a manivela gira, a bandeira de chamada mostra a base e o recibo
cresce. Uma leitura que você chama marca os acertos e os erros. No fim, o recibo é destacado e a gaveta do caixa
tilinta. Quem estiver olhando vê na tela as teclas que você bate.

**Como a biblioteca cresce.** Cada leitura soma, a cada gene que a criatura carrega:

> qualidade x precisão x 25% / o número de genes que a criatura carrega

Sem Bibliotecário, uma leitura **Auto** rende 15% da qualidade da amostra. Uma leitura manual perfeita rende 25%. Uma amostra de qualidade 80 com um gene soma **12 pontos percentuais** por leitura automática. Três leituras bastam para um Rascunho. Se a criatura tiver dois genes, como o morcego ou a aranha-das-cavernas, cada gene recebe **6 pontos**. A tela mostra o progresso de cada gene até 100%.

| Biblioteca | Faixa | O gene funciona a | Custo de estabilidade |
|---|---|---|---|
| abaixo de 30% | inutilizável | - | - |
| 30% ou mais | **Rascunho** | 50% | x1,5 |
| 60% ou mais | **Funcional** | 75% | x1,2 |
| 100% | **Completo** | 100% | x1 |

A biblioteca pertence à sua equipe do placar, ou só a você, se não tiver equipe. Colegas de equipe compartilham todas as
porcentagens. Uma leitura é registrada em nome de quem apertou um botão da máquina por último. No Cadastro de Pessoal,
uma leitura em que você mesmo chama as bases é cadastrada no seu nome; uma leitura automática, pela máquina. Ler
qualquer gene lendário até 100% rende **Genes Lendários**.

Recusas: "Nada para ler. Coloque uma Fração de DNA no espaço." e "Essa criatura não existe neste mundo. Tire a fração."
(uma fração de um mod que não está instalado; nada é gasto).

### O Cadastro de Pessoal

![A aba Cadastro de Pessoal do Sequenciador de DNA: "Cadastro de Pessoal, 2 de 77 cadastrados", fileiras de ovos geradores sob Pecuária, Trabalho de Campo, Logística, Segurança e Turno da Noite, com a vaca e o porco já amostrados sem esmaecer e com seus carimbos; apontar para as células em branco da Mooshroom e da Ovelha mostra onde vivem, o pote que pedem, o sangue, a ferramenta e os genes com 0% lido; mais abaixo, a célula em branco do Errante diz "Onde achar: planícies nevadas, picos de gelo e o gelo. Qualquer pote. Broca de Medula, não seringa."](../../images/staff_directory.gif)

*O Cadastro de Pessoal: aponte para uma célula em branco para saber onde achar a criatura e com o que tirar o sangue
dela.*

A tela do Sequenciador tem duas abas: **Sequenciador** e **Cadastro de Pessoal**. O Cadastro traz todas as criaturas
vanilla, 82 ao todo, em fileiras por departamento, cada uma representada pelo seu ovo gerador (uma pasta de pessoal para
as duas que não têm). Uma célula recebe carimbo quando alguém da sua equipe **tira amostra** da espécie, **põe a cabeça
dela num pote** ou a **monta** como hospedeiro. Aponte para uma célula para ver o tipo sanguíneo, a ferramenta que ela
pede, os genes e a leitura da sua equipe em cada um, o cargo dela como cabeça e o pote de que a cabeça precisa; uma
célula em branco dá uma pista de onde encontrá-la. Três criaturas aparecem como **[SIGILOSO]** até serem cadastradas: "A
Sede não tem registro desta criatura." São o gigante, o ilusionista e o cavalo-zumbi, e um fóssil da Centrífuga pode ser
qualquer um deles; cadastradas, as células do gigante e do ilusionista mostram uma pasta de pessoal, já que nenhum dos
dois tem ovo gerador ("Gigante: cadastrado por você"). Criaturas de outros mods ganham uma fileira própria por mod.
Quando um colega cadastra uma espécie enquanto você está com a aba aberta, o topo da grade avisa: "Baiacu: cadastrado
por Alex".

Dez espécies carimbadas trazem um memorando ("Seu cadastro está enchendo. O almoço é problema seu."), 25 espécies em
potes rendem **Caça-Talentos**, e todas as 77 espécies dos registros com amostra colhida rendem **Censo Completo**. O contador só inclui amostras. As três amostras sigilosas rendem um memorando à parte. O
Cadastro pertence à sua equipe do placar, ou só a você, como a biblioteca de genes. Espécies que já estavam na sua
biblioteca antes da 0.6.2 começam carimbadas como amostradas quando o gene pertence só àquela espécie. O Bioscanner de
um mecha acrescenta "Sem ficha" a uma criatura da qual sua equipe nunca tirou amostra.

## Emendador de Genes

![Um Emendador de Genes trabalhando: o volante girando e a agulha costurando](../../images/gene_splicer.gif)

*Uma emenda em andamento: escolha os genes, carregue o gel e uma garrafa, aperte **Emendar**.*

**Emendador de Genes:** duas Lentes, um Chip Sináptico, quatro Lingotes de Aço Cirúrgico, um suporte de poções e
redstone. Uma máquina de costura de dois blocos de altura. Comporta 40.000 FE (até 2.000 FE por tick).

A tela tem três fileiras de fita. **Use** as setas de cada fileira para passar por todos os genes que sua biblioteca
tem em Rascunho ou melhor; os nomes vêm coloridos pela faixa. Carregue os espaços: um **catalisador** opcional, um
**Biogel**, uma garrafa de vidro. Leia os números e aperte **Emendar**. Uma emenda leva 60 segundos e cerca de 20.000
FE, consome um catalisador, um Biogel e a garrafa, e produz um **Cartucho de Soro Genético**. A primeira rende **Emenda
Perfeita**.

Cada gene escolhido ergue o seu carretel, com a linha na cor do gene. Emendando, o volante gira, a agulha costura e os
carretéis giram; uma fita mais arriscada faz o ponto enganchar de vez em quando, e um sino toca a cada quarto. No fim,
o volante gira em falso, solta um soluço ou dois numa fita arriscada, e o cartucho salta.

- A **estabilidade** começa em 100. Cada gene custa o seu custo de estabilidade vezes o fator da sua faixa. Pares em
  conflito custam mais 15, pares em sinergia devolvem 10, o catalisador soma o seu bônus. Fica sempre entre 0 e 100.
- Chance de **mutação** na injeção: nenhuma com estabilidade 60 ou mais, depois 1,5% por ponto abaixo de 60 (60% em 20,
  90% em 0). Os dois números aparecem antes de você se comprometer.
- O **peso** aparece contra o alvo mais leve que o aceita: "Peso 3/3 (corpo)", "Peso 5/6 (hospedeiro)", "Peso 8/8
  (Quimera)". Acima de 8, não emenda.

| Conflitos (-15 cada) | Sinergias (+10 cada) |
|---|---|
| Núcleo de Blaze + Guelras | Escalada de Aranha + Bolsa de Veneno |
| Núcleo de Blaze + Regeneração de Axolote | Piscar do Ender + Ecolocalização |
| Piscar do Ender + Estrutura de Golem | Núcleo de Blaze + Solas de Lavagante |
| Glândula de Creeper + Casco de Tartaruga | Células Brilhantes + Olhos de Gato |
| Olhos de Gato + Ecolocalização | Estrutura de Golem + Presas de Hoglin |

**Catalisadores:** Estrela do Nether +40, Fragmento de Eco +20, Fragmento de Ametista +10, Sementes de Flor-Tocha +8,
Vagem de Planta-Jarro +8, Bola de Slime +5. Um Clérigo no quadro de funcionários soma mais 10. A vagem de planta-jarro é
semente crioula: as mutações raras desse soro ficam duas vezes mais prováveis ("Catalisador: semente crioula.").

**Biogel:** uma bola de slime entre dois Frascos de Plasma faz dois.

Recusas, entre outras: "Nenhum gene escolhido. Escolha pelo menos um com as setas.", "Piscar do Ender já está na fita.
Escolha outro gene.", "Sem Biogel. Coloque no segundo espaço.", "O último Cartucho de Soro Genético ainda está lá. Tire
primeiro.", "Emenda em andamento. Espere o cartucho." Tirar o gel ou a garrafa no meio do processo o pausa.

A descrição do cartucho lista cada gene e a sua força, depois a estabilidade, o peso e a chance de mutação
("Estabilidade 85, peso 4, mutação 0%").

## Injetando

![Uma Estação de Injeção estendendo o braço da seringa e recolhendo de volta](../../images/injection_rig.gif)

*O braço da estação se estendendo: aperte **Injetar** parado na estação, com o corpo no lugar.*

**Seu próprio corpo: a Estação de Injeção.** Seis Lingotes de Aço Cirúrgico em volta de uma Seringa, um Servo embaixo.
Dois blocos de altura. Comporta 20.000 FE (até 1.000 FE por tick). Coloque o cartucho, fique parado na estação com o
corpo no lugar (**corpo** ou **conectado**) e aperte **Injetar**. O braço leva a seringa até você e a picada acontece
um segundo e meio depois; se você se mover mais de um bloco nesse tempo, ela é cancelada: "Fique parado: a injeção foi
cancelada. Nada foi gasto." Cada injeção custa 5.000 FE e 1 de dano, e devolve a garrafa de vidro. Soros não podem ser
injetados à mão em você mesmo: "Nada de se injetar à mão. Use a Estação de Injeção."
Recusas: "A estação injeta corpos. Volte a cabeça ao corpo, ou conecte.", "Pesado demais para este corpo. Emende um soro
mais leve." (peso acima de 3), "Não cabe outro soro. Uma Lavagem Genética limpa o corpo." (já tem dois), "O injetor
está aplicando uma injeção. Espere." Recusada na hora da picada, a estação recolhe a agulha, a lâmpada fica vermelha e
nada é cobrado.

**Um hospedeiro.** **Use** o cartucho num hospedeiro, com o corpo no lugar. Um soro, peso até 6. Os genes passivos de
um hospedeiro funcionam nele enquanto ele vive. Os genes ativos disparam como os de um mecha: enquanto estiver
**hospedado**, segure **Agachar** com **Habilidade** ou **Secundária**, ou aperte só a tecla quando o hospedeiro não
tiver uma habilidade própria nela. As linhas de genes no canto superior esquerdo os listam nas teclas a que respondem.

**Um mecha.** **Use** o cartucho no seu próprio mecha. A **Quimera** tem três Portas Genéticas, o **Executivo** quatro,
e um módulo **Porta de Biointegração** acrescenta uma a qualquer estrutura. Peso até 8 por soro, nunca rejeitado. Sem
portas: "Este mecha não tem Porta Genética. Instale uma Porta de Biointegração no pórtico." Se não for seu: "Esse mecha
pertence a outra pessoa". Os genes ficam com a estrutura quando ela é desmontada no Pórtico de Montagem. Um mecha com
cinco genes ou mais rende **Quimera**.

Qualquer outra coisa (uma criatura comum, outro jogador, um Corpo sem Cabeça): "Soro é para hospedeiros. Use a Estação
de Injeção ou crie um: Serra Cirúrgica."

**O que pode acontecer.** Num corpo ou num hospedeiro, um soro com um gene de sangue incompatível é rejeitado em 30%
das vezes: "REJEITADO: os tipos sanguíneos brigaram", com náusea e veneno, e o soro se perde. **Sangue de Herói**, no
soro ou já no corpo, impede a rejeição por completo. Depois vem o sorteio da mutação: "Soro genético aceito... com uma
mutação". Quase sempre um incômodo; às vezes nada pega ("FALHOU: o soro talhou. Nada pegou.") e o soro é consumido; de
vez em quando, algo bom. Fora isso: "Soro genético aceito". Um soro com um par em sinergia rende **Sinergia!**; a
primeira mutação, **Mutação Garantida**.

**Acúmulo.** O mesmo gene num segundo soro soma mais metade; num terceiro, um quarto; num quarto, nada.

**Disparando genes ativos.** Seu primeiro gene ativo responde a **Habilidade**; o segundo, a **Secundária**. As teclas
aparecem no canto superior esquerdo da tela (para o seu corpo e para um mecha). Na forma **corpo** ou **conectado**,
disparam sempre. Como **piloto**, disparam se o mecha não tiver módulos utilitários; senão, segure **Agachar** com a
tecla. **Hospedado**, o mesmo vale para as habilidades do próprio hospedeiro. Uma tecla que não consegue disparar diz
por quê: "Nenhum gene ativo neste corpo. A Estação de Injeção pode dar um.", "Só um gene ativo aqui: Piscar do Ender,
em (sua tecla **Habilidade**).", "Piscar do Ender ainda está se recuperando. Um instante.", "Olho de Guardião precisa
de algo ao alcance para mirar."

### Departamentos

![A tela de um Emendador de Genes: o selo de departamento da primeira fileira apertado várias vezes, com o ponteiro parado sobre ele; a faixa do título nomeia cada departamento com o começo da sua frase ("Trabalho de Campo: Fora do escritório...", "Logística: As coisas vão aonde...", "Jurídico: Presas, contratos...", "Vendas: Hrm.", "Divisão Marítima: Nossa filial..."), as letras e a cor do selo mudam, a fileira escolhe o primeiro gene daquele departamento (Dieta de Bambu, Piscar do Ender, Estrutura de Golem, Membrana de Phantom, Escalada de Aranha, Guarda Wither, Atravessar, Sangue de Herói, Graça do Golfinho, Glândula de Creeper, Estrondo Sônico), e uma nota sob o selo diz "Aperte para o próximo departamento; o outro botão volta."](../../images/splicer_departments.gif)

*O selo de departamento de uma fileira apertado departamento a departamento: a faixa do título nomeia cada um.*

Noventa e quatro genes precisam de organização, então cada fileira do Emendador começa com um **selo de
departamento**: aperte para ir ao próximo departamento que tenha um gene utilizável (o outro botão do mouse volta),
depois **<** e **>** para os genes daquele departamento. A faixa do título nomeia o departamento enquanto você aponta
para o selo ("Jurídico: Presas, contratos, machados."). Aponte para o nome de um gene para ver a ficha dele: nome
completo, departamento, peso e estabilidade, onde cabe e, para os quarenta genes novos, o que faz e quanto custa.
Aponte para **Est** para ver os pares nomeados da fita e o que o Emendador diz de cada um. Um cartucho de soro mostra
o custo de cada gene novo em cinza ("Custo: você muge quando se machuca."). Na primeira vez que você abre um
Emendador, a DOLORES escreve: "A lista de genes agora está organizada por departamento. Quem organizou foi o RH. O RH
pede que conste em ata."

## Lavagem Genética

**Lavagem Genética:** um balde de leite sobre dois Frascos de Plasma com uma garrafa de vidro entre eles; faz duas.
Beba com o corpo no lugar e todos os soros e mutações somem: "Seus genes voltaram às configurações de fábrica". Um pote
não bebe: "Um pote não tem o que lavar. Beba com o corpo no lugar." Hospedeiros e mechas não podem ser lavados.

## Toda criatura carrega um gene

![Uma Seringa espetada numa vaca: o aviso "Progresso alcançado! Desculpas à Vaca" e o memorando da DOLORES "Após revisão, constatou-se que a vaca carrega genes, sim. O RH pede desculpas à vaca."; a amostra gira numa Centrífuga ao lado da vaca; um Sequenciador de DNA lê a fração ("Pança Ruminante 0%", "Lendo...") e a fração de vaca seguinte mostra "Pança Ruminante 8%"](../../images/cow_gene.gif)

*Uma vaca amostrada, centrifugada e lida: a DOLORES pede desculpas à vaca, e a Pança Ruminante entra na biblioteca.*

Toda criatura vanilla natural agora carrega pelo menos um gene: quarenta novos, oitenta e nove ao todo. "Após revisão,
constatou-se que a vaca carrega genes, sim. O RH pede desculpas à vaca." (a conquista oculta **Desculpas à Vaca**).
Amostras e frações antigas são sequenciadas nos genes novos: uma amostra de vaca guardada num baú desde uma versão
anterior é lida como Pança Ruminante. A amostra de um Bobo diz "Não carrega genes legíveis. O RH conferiu duas
vezes."; todos os outros aldeões continuam carregando Sangue de Herói. O cavalo-zumbi continua sem nenhum; o gigante e
o ilusionista cederam um gene cada na 0.8.2, por fóssil (abaixo), o que dá noventa e um, o Nas Nuvens do ghast feliz
(0.8.3, abaixo) dá noventa e dois, e o Arquivo Vivo e a Pátina do golem de cobre (0.8.4, abaixo), noventa e quatro.

Os genes novos seguem as regras antigas: estabilidade 5 por peso, peso de 1 a 3 cabe num corpo, peso 4 (Atravessar,
Fileira de Presas, Trator, Glândulas Chorosas, Disparo Levitante) só num hospedeiro ou numa Porta Genética, e os
números valem 70% em corpos e hospedeiros. Genes de comida, arco, troca e armadura só funcionam para jogadores. Seis são
ativos: Bote na Neve, Língua e Glândula de Cuspe cabem num corpo; Atravessar, Fileira de Presas e Disparo Levitante só
num hospedeiro ou num mecha. Um corpo que carrega um terceiro ativo não consegue dispará-lo; o HUD o lista como "Sem
tecla". Atravessar para em terrenos protegidos, na rocha-matriz e na borda do mundo ("Essa parede é protegida.
Atravesse em outro lugar."), Trator e Rastro de Neve nunca alteram terreno protegido, e a Língua nunca pega um colega
("Língua é para itens e bichos pequenos. Colega, não."). O Enxerto de Quimera de um mecha não aceita gene de peso 4 ou
mais. As suas próprias manias genéticas (o mugido, o grunhido, o coaxar, o espirro, o soluço de choro) tocam para todo
mundo; a opção de cliente `geneQuirks` silencia as dos outros. A Lã não se acumula com nada além do próprio silêncio:
com lã, seus passos, quedas e refeições não fazem vibração, então os sensores de sculk ficam apagados e um Warden à
escuta a 8 blocos não ouve você (o faro ainda acha você de perto). Pelagem Ártica e Cauda de Girino somam 30% de
velocidade de nado cada uma, e se acumulam com Graça do Golfinho.

<details><summary>Os 40 genes da 0.6.2</summary>

| Gene | O que faz | Limites |
| --- | --- | --- |
| **Pança Ruminante**<br>**Carregado por** vaca<br>**Tipo** passivo | Comida rende 25% a mais. De mão vazia, agache e use a grama para pastar. Trigo é almoço. Na grama, o hospedeiro não piora.<br>**Custo** você muge quando se machuca. | **Peso** 1<br>**Aceita** C H M |
| **Glândulas de Ensopado**<br>**Carregado por** mooshroom<br>**Tipo** passivo | Flores pequenas viram comida, com o efeito do ensopado, em geral triplicado. Agache e use uma tigela: ensopado a cada 5 min.<br>**Custo** ensopado sustenta metade, e rosa de wither faz mal. | **Peso** 2<br>**Aceita** C H M |
| **Apetite Suíno**<br>**Carregado por** porco<br>**Tipo** passivo | Carne podre, olho de aranha, frango cru, batata venenosa e baiacu nunca fazem mal. Carne podre sustenta 2 a mais.<br>**Custo** você grunhe a cada mordida. | **Peso** 1<br>**Aceita** C H M |
| **Lã**<br>**Carregado por** ovelha<br>**Tipo** passivo | Você cria lã em 5 min. Com lã, seus passos, quedas e refeições não fazem vibração, e a neve em pó não congela você.<br>**Custo** com lã, o fogo dura mais e queima 25% mais. | **Peso** 2<br>**Aceita** C H M |
| **Cascos de Montanha**<br>**Carregado por** cabra<br>**Tipo** passivo | Você sobe blocos inteiros andando (não agachado), quedas de até 7 blocos não machucam, e você anda na neve em pó.<br>**Custo** casco não calça bota. | **Peso** 2<br>**Aceita** C H M |
| **Atravessar**<br>**Carregado por** obsessor (Armadilha de Ecto)<br>**Tipo** ativo | Ativo: avance 5 blocos para onde olha, por até 2 blocos de parede, até um espaço livre. Recarga de 6 s. Respeita terrenos protegidos.<br>**Custo** travessia tira 2 de vida do hospedeiro, 3% do mecha. | **Peso** 4<br>**Aceita** H M |
| **Dieta de Bambu**<br>**Carregado por** panda<br>**Tipo** passivo | Bambu e cana-de-açúcar viram comida, comidos na hora. Fatia de bolo sustenta o dobro.<br>**Custo** você senta para comer. | **Peso** 1<br>**Aceita** C H M |
| **Bote na Neve**<br>**Carregado por** raposa<br>**Tipo** ativo | Ativo: salte até o bloco para onde olha, a até 8. Quem estiver onde você cai leva 3, é empurrado e fica lento. Recarga de 4 s.<br>**Custo** de dia a céu aberto, a recarga é de 8 s. | **Peso** 3<br>**Aceita** C H M |
| **Polinizador**<br>**Carregado por** abelha<br>**Tipo** passivo | Plantações e mudas no caminho crescem, cada uma até uma vez por minuto. Abelhas não se irritam com você. Mel sustenta 4 a mais.<br>**Custo** 20% mais lento na chuva. | **Peso** 2<br>**Aceita** C H M |
| **Pelagem Ártica**<br>**Carregado por** urso-polar<br>**Tipo** passivo | Você nunca congela. Lentidão dura metade do tempo em você. Você nada 30% mais rápido.<br>**Custo** o calor e o Nether deixam você lento e faminto. | **Peso** 2<br>**Aceita** C H M |
| **Retranca**<br>**Carregado por** tatu<br>**Tipo** passivo | Agachado e parado por um segundo, você se encolhe rente ao chão: 60% menos dano e nada de empurrão. Solta uma escama a cada 20 min.<br>**Custo** encolhido, você não anda, não bate e não usa nada. | **Peso** 3<br>**Aceita** C H M |
| **Faro Fino**<br>**Carregado por** farejador<br>**Tipo** passivo | Criatura com gene que você não terminou de ler deixa um rastro que só você vê. Areia suspeita solta pó. Agache na grama: sementes.<br>**Custo** você espirra perto de flores. | **Peso** 1<br>**Aceita** C H M |
| **Imitação**<br>**Carregado por** papagaio<br>**Tipo** passivo | A cada 8 s, você imita em voz alta um hostil a até 32 blocos que você não vê. O chiado de um creeper, atrás da parede.<br>**Custo** biscoito envenena você. | **Peso** 1<br>**Aceita** C H M |
| **Língua**<br>**Carregado por** sapo<br>**Tipo** ativo | Ativo: lamba o que olha, a até 8. Itens e bichos do tamanho de uma galinha vêm até você; slime pequeno é engolido. Recarga de 2 s.<br>**Custo** você coaxa quando pula. | **Peso** 3<br>**Aceita** C H M |
| **Cauda de Girino**<br>**Carregado por** girino<br>**Tipo** passivo | Você nada 30% mais rápido.<br>**Custo** nenhum. É um girino. | **Peso** 1<br>**Aceita** C H M |
| **Baiacu**<br>**Carregado por** baiacu<br>**Tipo** passivo | Um hostil a até 2, ou um golpe corpo a corpo, infla você por 3 s: 30% maior, e quem encosta é envenenado. Comer baiacu não faz mal.<br>**Custo** inflado, você fica 30% mais lento e não corre. | **Peso** 2<br>**Aceita** C H M |
| **Glândula de Cuspe**<br>**Carregado por** lhama, lhama de mercador<br>**Tipo** ativo | Ativo: cuspa no que olha, a até 12: 1 de dano, e a criatura perde o interesse em você por 4 s, uma vez a cada 12 s. Recarga de 2 s.<br>**Custo** quem fica 5 s na sua frente leva cuspe. | **Peso** 2<br>**Aceita** C H M |
| **Trago do Anoitecer**<br>**Carregado por** mercador ambulante<br>**Tipo** passivo | Ao anoitecer você fica invisível por 60 s. À noite, o primeiro hostil que mirar em você em 2 min faz você sumir por 8 s.<br>**Custo** ao amanhecer, bebe o leite que levar: some todo efeito. | **Peso** 2<br>**Aceita** C H M |
| **Morto-Vivo**<br>**Carregado por** zumbi<br>**Tipo** passivo | Dano Instantâneo cura e Cura Instantânea fere. Veneno e Regeneração não fazem nada. Zumbis ignoram você até você bater num.<br>**Custo** sem nada na cabeça, o sol queima. Julgamento dói. | **Peso** 3<br>**Aceita** C H M |
| **Curtido ao Sol**<br>**Carregado por** cascoso<br>**Tipo** passivo | O sol nunca queima você, com Morto-Vivo ou sem. Seus golpes corpo a corpo deixam jogadores com fome e criaturas fracas.<br>**Custo** 30 s na água deixam você lento por um minuto. | **Peso** 2<br>**Aceita** C H M |
| **Reabilitado**<br>**Carregado por** aldeão zumbi<br>**Tipo** passivo | Aldeões dão a você o desconto de zumbi curado, como se você mesmo os tivesse curado.<br>**Custo** maçã dourada enjoa. Bateu em aldeão: um dia de gancho. | **Peso** 2<br>**Aceita** C H M |
| **Podridão Dourada**<br>**Carregado por** piglin-zumbificado<br>**Tipo** passivo | Espadas e machados de ouro dão 3 a mais em mortos-vivos e não se desgastam neles. Piglin zumbificado em que você bate briga sozinho.<br>**Custo** armadura de ouro gasta duas vezes mais rápido. | **Peso** 2<br>**Aceita** C H M |
| **Fúria**<br>**Carregado por** zoglin<br>**Tipo** passivo | Cada golpe corpo a corpo até 3 s depois do anterior dá 1 a mais, até 3 a mais. Três segundos de calma encerram a sequência.<br>**Custo** na sequência você leva 15% mais dano e não agacha. | **Peso** 3<br>**Aceita** C H M |
| **Braço de Arqueiro**<br>**Carregado por** esqueleto (Broca de Medula)<br>**Tipo** passivo | O arco estica todo em 0,7 s em vez de 1, e suas flechas dão 1 a mais.<br>**Custo** lobos selvagens caçam você. | **Peso** 2<br>**Aceita** C H M |
| **Flechas de Geada**<br>**Carregado por** errante (Broca de Medula)<br>**Tipo** passivo | Suas flechas, de arco ou de besta, deixam lento o que acertam por 5 s.<br>**Custo** o fogo queima você 20% mais. | **Peso** 2<br>**Aceita** C H M |
| **Flechas de Esporos**<br>**Carregado por** pantanoso (Broca de Medula)<br>**Tipo** passivo | Suas flechas, de arco ou de besta, envenenam o que acertam por 4 s.<br>**Custo** veneno dura 50% mais em você. | **Peso** 2<br>**Aceita** C H M |
| **Passo de Ressaca**<br>**Carregado por** cavalo-esqueleto (Broca de Medula)<br>**Tipo** passivo | Você anda no fundo do mar como em terra, pula dele e não boia.<br>**Custo** você afunda, e nada para cima na metade da velocidade. | **Peso** 2<br>**Aceita** C H M |
| **Rastro de Neve**<br>**Carregado por** golem de neve (Armadilha de Ecto)<br>**Tipo** passivo | Você deixa neve por onde anda, onde um golem de neve deixaria. Suas bolas de neve dão 2 e deixam lento por 2 s.<br>**Custo** você derrete no calor, no Nether e na chuva. | **Peso** 2<br>**Aceita** C H M |
| **Padrão-Ouro**<br>**Carregado por** piglin<br>**Tipo** passivo | Piglins tratam você como se usasse ouro. Cenoura dourada e maçã dourada rendem 50% a mais.<br>**Custo** ouro à vista no chão deixa você 10% mais lento. | **Peso** 2<br>**Aceita** C H M |
| **Força Bruta**<br>**Carregado por** piglin bárbaro<br>**Tipo** passivo | Machados dão 3 a mais, e Fraqueza não faz nada com você.<br>**Custo** piglins atacam você, com ouro ou sem, e nunca negociam. | **Peso** 3<br>**Aceita** C H M |
| **Arrombamento**<br>**Carregado por** vindicador<br>**Tipo** passivo | Com machado, portas, alçapões e portões de madeira quebram num golpe e caem. Machado dá 1 a mais. Respeita terreno protegido.<br>**Custo** aldeão não negocia com você de machado na mão. | **Peso** 2<br>**Aceita** C H M |
| **Mira Firme**<br>**Carregado por** saqueador<br>**Tipo** passivo | Bestas carregam 40% mais rápido. Os virotes voam 25% mais rápido, e por isso batem cerca de um quarto mais forte.<br>**Custo** o arco estica 20% mais devagar. | **Peso** 2<br>**Aceita** C H M |
| **Fileira de Presas**<br>**Carregado por** invocador<br>**Tipo** ativo | Ativo: uma fileira de oito presas de invocador rumo à sua mira, a até 12, 6 em cada criatura pega. Olhe para baixo: um anel. Recarga de 4 s.<br>**Custo** ovelha azul vira vermelha. Mecha: 15% do limite de calor. | **Peso** 4<br>**Aceita** H M |
| **Tolerância a Poções**<br>**Carregado por** bruxa<br>**Tipo** passivo | Poções que você bebe duram 50% mais. Poções nocivas jogadas em você duram metade.<br>**Custo** leite não faz nada por você. | **Peso** 3<br>**Aceita** C H M |
| **Trator**<br>**Carregado por** devastador<br>**Tipo** passivo | Folhas, plantações, mudas, bambu, cipós, flores, cana e teias quebram quando você passa. Respeita terrenos protegidos.<br>**Custo** você pisoteia tudo, inclusive a sua horta. | **Peso** 4<br>**Aceita** H M |
| **Glândulas Chorosas**<br>**Carregado por** ghast<br>**Tipo** passivo | Uma Lágrima de Ghast a cada 20 minutos: aos pés do hospedeiro, ou no Compartimento de Carga do mecha.<br>**Custo** soluça a cada poucos minutos; embaça o vidro do mecha. | **Peso** 4<br>**Aceita** H M |
| **Digestão de Pérolas**<br>**Carregado por** endermite<br>**Tipo** passivo | A pérola do Ender que você joga voa 50% mais longe, não machuca você, e a recarga cai pela metade.<br>**Custo** endermen atacam você assim que o veem. | **Peso** 2<br>**Aceita** C H M |
| **Disparo Levitante**<br>**Carregado por** shulker<br>**Tipo** ativo | Ativo: um projétil teleguiado de shulker no que você mira, a até 24: 4 de dano e 3 s de Levitação. Recarga de 3 s.<br>**Custo** o mecha ganha 10% do limite de calor por disparo. | **Peso** 4<br>**Aceita** H M |
| **Pulmões de Pedra**<br>**Carregado por** traça<br>**Tipo** passivo | Você nunca sufoca dentro de blocos. Pedra, ardósia e pedregulho quebram 20% mais rápido.<br>**Custo** um bloco de pedra em cem solta uma traça. | **Peso** 2<br>**Aceita** C H M |
| **Leva e Traz**<br>**Carregado por** sereno (Armadilha de Ecto)<br>**Tipo** passivo | Itens no chão iguais ao da sua mão secundária vêm até você, de até 12 blocos, ou vão a um bloco musical tocado nos últimos 30 s.<br>**Custo** com jukebox tocando, você dança em vez de bater. | **Peso** 2<br>**Aceita** C H M |

C = corpo, H = hospedeiro, M = mecha.

</details>

<details><summary>Os 2 genes de fósseis (0.8.2)</summary>

Os dois só vêm de uma fração fóssil (veja [Centrífuga](#centrífuga)), pesam 4 e por isso só cabem num hospedeiro ou
numa Porta Genética.

| Gene | O que faz | Limites |
| --- | --- | --- |
| **Ossatura Larga**<br>**Carregado por** gigante<br>**Tipo** passivo | +4 de vida e 30% a mais de resistência a empurrão. É do gigante, cadastrado por fóssil.<br>**Custo** 10% mais lento. Porta é um problema: você se abaixa. | **Peso** 4<br>**Aceita** H M |
| **Imagem e Semelhança**<br>**Carregado por** ilusionista<br>**Tipo** ativo | Ativo: duas imagens suas ficam ao seu lado por 5 s, e os hostis vão nelas. Imagem tocada some. Recarga de 12 s.<br>**Custo** quando somem, você vê em dobro por um segundo. | **Peso** 4<br>**Aceita** H M |

As imagens têm o tamanho e a pose do seu corpo; os hostis a até 24 que estavam atrás de você vão nelas. Ler a fração de
um gigante traz um memorando: "Ossatura Larga. Achado num poço do deserto. O RH não sabe como coube."

</details>

<details><summary>O gene do ghast feliz (0.8.3)</summary>

Com o Vanilla Backport: colha amostra de um ghast feliz, ou gire um ghast seco na Centrífuga. Uma Seringa num ghastling
tira meia amostra: "Pequeno, e quase todo ar. Meia amostra."

| Gene | O que faz | Limites |
| --- | --- | --- |
| **Nas Nuvens**<br>**Carregado por** ghast feliz<br>**Tipo** passivo | Na chuva, na neve ou na faixa das nuvens, 1 de vida a cada 2 s num mecha, a cada 3 s num corpo ou hospedeiro. É do ghast feliz.<br>**Custo** você cantarola quando chove. É o jingle da empresa. Você não sabe a letra. Não tem letra. | **Peso** 3<br>**Aceita** C H M |

A chuva ou a neve contam onde caem em você a céu aberto; a faixa das nuvens fica mais ou menos entre y 192 e 196. Você
solta vapor enquanto cura, e a coluna de vapor de um mecha aparece de longe. O cantarolar vem a cada 20 segundos no
tempo dele, cada portador na sua própria nota ("Alguém cantarola o jingle"); a opção do cliente `geneQuirks` silencia
o dos outros.

</details>

<details><summary>Os genes do golem de cobre (0.8.4)</summary>

Com o Vanilla Backport: colha amostra de um golem de cobre com a Torneira de Óleo.

| Gene | O que faz | Limites |
| --- | --- | --- |
| **Arquivo Vivo**<br>**Carregado por** golem de cobre<br>**Tipo** passivo | O que você pega completa uma pilha que já carrega; um tipo novo vai para um bolso, não para a barra, enquanto houver um livre. Corpo ou hospedeiro; num mecha não faz nada.<br>**Custo** você faz tim quando arquiva. Todo mundo ouve. Ninguém comenta. | **Peso** 1<br>**Aceita** C H |
| **Pátina**<br>**Carregado por** golem de cobre<br>**Tipo** passivo | Cada dia sem se machucar, +1 de armadura*, até +4; qualquer dano zera. Raio cura 4 em vez de ferir ("Registrado como manutenção de rotina.").<br>**Custo** você fica verde. Um tom por dia. O RH chama de tempo de casa. | **Peso** 2<br>**Aceita** C H M |

A DOLORES no primeiro soro de Arquivo Vivo: "O Arquivo Vivo agora corre no seu sangue. Seus bolsos vão ficar em ordem.
Sua cabeça, não." O tim é um som novo ("Colega faz tim"); a opção do cliente `geneQuirks` silencia o dos outros. A
Pátina conta os dias ("Dias sem acidentes: 3. Um tom mais verde.") e perde todos de uma vez ("Acidente registrado.
Dias sem acidentes: 0.").

</details>

<details><summary>Pares nomeados</summary>

Um par na mesma fita tem nome: uma sinergia soma 10 de estabilidade, um conflito tira 15. A maioria dos pares novos só
cabe num hospedeiro ou numa Porta Genética. Três sinergias fazem algo a mais: **Prata da Casa** (Pátina e Estrutura de
Golem: um ponto a mais de armadura), **Naja Cuspideira** (Glândula de Cuspe e Bolsa de Veneno: o cuspe envenena por 3
s) e **Raizeiro** (Tolerância a Poções e Glândulas de Ensopado: ensopado suspeito conta como poção).

| Par | Genes | Tipo | O Emendador diz |
|---|---|---|---|
| **A Aranha Completa** | Escalada de Aranha + Bolsa de Veneno | +10 | Sobe pela parede, depois morde. |
| **Salto às Cegas** | Piscar do Ender + Ecolocalização | +10 | Ouve aonde vai antes de ir. |
| **Expediente na Lava** | Núcleo de Blaze + Solas de Lavagante | +10 | Vai trabalhar pela lava. |
| **Luz de Plantão** | Células Brilhantes + Olhos de Gato | +10 | Brilha e enxerga. O queridinho do Turno da Noite. |
| **Aríete** | Estrutura de Golem + Presas de Hoglin | +10 | Ferro atrás, presas na frente. |
| **Invernada** | Lã + Pelagem Ártica | +10 | Dois casacos. O RH parou de perguntar do aquecimento. |
| **Abominável** | Rastro de Neve + Pelagem Ártica | +10 | Deixa pegadas. Não sente frio. Nunca sai nas fotos. |
| **Múmia** | Morto-Vivo + Curtido ao Sol | +10 | O zumbi que não pega fogo. |
| **Caravana** | Glândula de Cuspe + Trago do Anoitecer | +10 | Cospe, some e segue viagem. |
| **Naja Cuspideira** | Glândula de Cuspe + Bolsa de Veneno | +10 | E o cuspe envenena, 3 s. |
| **Alarme Antecipado** | Imitação + Ecolocalização | +10 | Ouve chegando, e avisa. |
| **Biólogo de Campo** | Faro Fino + Ecolocalização | +10 | Acha o espécime no escuro. |
| **Floricultura** | Polinizador + Glândulas de Ensopado | +10 | Planta as flores. Come as flores. |
| **Raizeiro** | Tolerância a Poções + Glândulas de Ensopado | +10 | Ensopado suspeito conta como poção. |
| **Casca-Grossa** | Retranca + Casco de Tartaruga | +10 | Dois cascos. Nada entra. Nada sai. |
| **Dar um Gelo** | Braço de Arqueiro + Flechas de Geada | +10 | Flecha rápida, recepção fria. |
| **Javali Solto** | Fúria + Presas de Hoglin | +10 | Bate mais forte quanto mais dura. A conta também. |
| **Berço de Ouro** | Padrão-Ouro + Podridão Dourada | +10 | Ouro dos dois lados da família. |
| **Serviço Comunitário** | Reabilitado + Sangue de Herói | +10 | Pagou a dívida com a vila. A vila paga de volta. |
| **Fura-Parede** | Atravessar + Pulmões de Pedra | +10 | Atravessa paredes, e respira lá dentro. |
| **Correio Aéreo** | Disparo Levitante + Corrente de Breeze | +10 | Postado para cima. Sem remetente. |
| **Demolição** | Trator + Estrutura de Golem | +10 | As Instalações aprovam. As Instalações estão preocupadas. |
| **Chefe da Invasão** | Fileira de Presas + Arrombamento | +10 | Primeiro as portas, depois as presas. |
| **Caçador Noturno** | Bote na Neve + Olhos de Gato | +10 | Enxerga no escuro. Cai em cima. |
| **Batimetria** | Passo de Ressaca + Guelras | +10 | Anda no fundo do mar. Respira lá embaixo. |
| **Chororô** | Glândulas Chorosas + Olho de Guardião | +10 | Abre o berreiro, depois o laser. |
| **Alpino** | Cascos de Montanha + Salto de Coelho | +10 | Sobe o morro e desce aos pulos. |
| **Lavou a Alma** | Nas Nuvens + Glândulas Chorosas | +10 | Lágrima e chuva. O RH chama de encerramento de ciclo. |
| **Prata da Casa** | Pátina + Estrutura de Golem | +10 | E +1 de armadura. Metal da casa, de pai para filho. |
| **Vapor** | Núcleo de Blaze + Guelras | -15 | Fogo e água. Escolha um. |
| **Calor Seco** | Núcleo de Blaze + Regeneração de Axolote | -15 | O axolote resseca perto da fornalha. |
| **Excesso de Bagagem** | Piscar do Ender + Estrutura de Golem | -15 | Ferro não se teletransporta bem. |
| **Panela de Pressão** | Glândula de Creeper + Casco de Tartaruga | -15 | Casco é péssimo lugar para explodir. |
| **Segunda Opinião** | Olhos de Gato + Ecolocalização | -15 | O gato vê, o morcego ouve. Os dois discutem. |
| **Cadeia Alimentar** | Bote na Neve + Salto de Coelho | -15 | O gene do coelho não divide fita com o da raposa. |
| **Fobia** | Retranca + Escalada de Aranha | -15 | Tatu tem medo de aranha. |
| **Assédio Moral** | Digestão de Pérolas + Piscar do Ender | -15 | O gene do enderman implica com o gene do endermite. |
| **Briga do Ar-Condicionado** | Pelagem Ártica + Núcleo de Blaze | -15 | Um quer casaco, o outro quer fornalha. |
| **Derretimento** | Rastro de Neve + Núcleo de Blaze | -15 | Não dá para ser boneco de neve e fornalha. |
| **Histórico Médico** | Morto-Vivo + Regeneração de Axolote | -15 | Para os mortos, curar é complicado. |
| **Conflito de Interesses** | Arrombamento + Sangue de Herói | -15 | O aldeão e o vindicador não dividem a fita. |
| **Recaída** | Reabilitado + Arrombamento | -15 | Recuperação é nunca mais arrombar porta. |
| **Luta de Classes** | Força Bruta + Padrão-Ouro | -15 | O bruto despreza o puxa-saco do ouro. |
| **Norma da Aljava** | Flechas de Esporos + Flechas de Geada | -15 | Uma aljava, uma cobertura. |
| **Descrição de Cargo** | Língua + Glândula de Cuspe | -15 | Uma boca, uma função. |
| **Briga de Terra** | Trator + Polinizador | -15 | Um faz crescer, o outro passa por cima. |
| **Segurança do Trabalho** | Atravessar + Estrutura de Golem | -15 | Massa e atravessar paredes não combinam. |
| **Fogo e Chuva** | Nas Nuvens + Núcleo de Blaze | -15 | Chuva e fogo não dividem a mesma mesa. |

</details>

## Todos os genes

Os números valem para Completo, uma cópia, num mecha. Corpos e hospedeiros recebem 70% dos números marcados (*). C =
corpo, H = hospedeiro, M = mecha. "Sangue estranho" quer dizer que um corpo de jogador pode rejeitá-lo (30%), a menos
que tenha Sangue de Herói.

<details><summary>Os 38 genes de antes da 0.6.2</summary>

| Gene | O que faz | Limites |
| --- | --- | --- |
| **Escalada de Aranha**<br>**Carregado por** aranha, aranha-das-cavernas<br>**Tipo** passivo | escala paredes; sem dano de queda enquanto escala | **Peso** 2<br>**Aceita** C H M |
| **Piscar do Ender**<br>**Carregado por** enderman<br>**Tipo** ativo | teletransporta para o bloco para onde você olha, até 24 blocos; recarga de 3 s | **Peso** 4<br>**Aceita** H M |
| **Salto de Coelho**<br>**Carregado por** coelho<br>**Tipo** passivo | força do pulo +0,15* | **Peso** 1<br>**Aceita** C H M |
| **Solas de Lavagante**<br>**Carregado por** lavagante<br>**Tipo** passivo | flutua para fora da lava (sem proteção contra fogo); sangue estranho | **Peso** 3<br>**Aceita** C H M |
| **Membrana de Phantom**<br>**Carregado por** phantom, morcego<br>**Tipo** passivo | caindo rápido, segure **Agachar** para planar para a frente; sem dano de queda | **Peso** 3<br>**Aceita** C H M |
| **Graça do Golfinho**<br>**Carregado por** golfinho<br>**Tipo** passivo | velocidade de nado +100%* | **Peso** 2<br>**Aceita** C H M |
| **Passo Equino**<br>**Carregado por** cavalo, camelo, burro, mula<br>**Tipo** passivo | velocidade +15%* | **Peso** 2<br>**Aceita** C H M |
| **Corrente de Breeze**<br>**Carregado por** breeze (Armadilha de Ecto)<br>**Tipo** ativo | dispara uma carga de vento, recarga de 1,5 s; também sem dano de queda; sangue estranho | **Peso** 3<br>**Aceita** C H M |
| **Guelras**<br>**Carregado por** lula, bacalhau, salmão, afogado, peixe-tropical<br>**Tipo** passivo | o ar nunca acaba debaixo d'água | **Peso** 2<br>**Aceita** C H M |
| **Estrutura de Golem**<br>**Carregado por** golem de ferro (Torneira de Óleo)<br>**Tipo** passivo | armadura +4*, resistência a repulsão +50%*; sangue estranho | **Peso** 3<br>**Aceita** C H M |
| **Casco de Tartaruga**<br>**Carregado por** tartaruga<br>**Tipo** passivo | dano de projéteis -30% | **Peso** 2<br>**Aceita** C H M |
| **Núcleo de Blaze**<br>**Carregado por** blaze, cubo de magma<br>**Tipo** passivo | nunca pega fogo, imune a fogo; sangue estranho | **Peso** 3<br>**Aceita** C H M |
| **Corpo de Slime**<br>**Carregado por** slime<br>**Tipo** passivo | sem dano de queda; repele quem bate em você | **Peso** 2<br>**Aceita** C H M |
| **Guarda Wither**<br>**Carregado por** esqueleto wither (Broca de Medula)<br>**Tipo** passivo | imune a Wither; seus golpes aplicam Wither por 3 s; sangue estranho | **Peso** 3<br>**Aceita** C H M |
| **Olhos de Gato**<br>**Carregado por** gato, jaguatirica<br>**Tipo** passivo | visão noturna (jogadores) | **Peso** 1<br>**Aceita** C H M |
| **Células Brilhantes**<br>**Carregado por** lula-brilhante<br>**Tipo** passivo | você emite luz (nível 10) | **Peso** 1<br>**Aceita** C H M |
| **Ecolocalização**<br>**Carregado por** morcego<br>**Tipo** passivo | a cada 4 s, tudo num raio de 16 blocos brilha por 3 s | **Peso** 1<br>**Aceita** C H M |
| **Bolsa de Veneno**<br>**Carregado por** aranha-das-cavernas<br>**Tipo** passivo | seus golpes envenenam por 4 s | **Peso** 2<br>**Aceita** C H M |
| **Instinto de Matilha**<br>**Carregado por** lobo<br>**Tipo** passivo | +1 de dano por jogador ou bicho domesticado a até 8 blocos, até +3 | **Peso** 2<br>**Aceita** C H M |
| **Presas de Hoglin**<br>**Carregado por** hoglin<br>**Tipo** passivo | seus golpes jogam o alvo para cima; sangue estranho | **Peso** 2<br>**Aceita** C H M |
| **Olho de Guardião**<br>**Carregado por** guardião, guardião-ancião<br>**Tipo** ativo | laser no que você mira a até 16 blocos, 8* de dano; recarga de 3 s | **Peso** 4<br>**Aceita** H M |
| **Glândula de Creeper**<br>**Carregado por** creeper<br>**Tipo** passivo | você explode quando morre (sem dano a blocos) | **Peso** 3<br>**Aceita** C H M |
| **Regeneração de Axolote**<br>**Carregado por** axolote<br>**Tipo** passivo | na água ou na chuva, cura meio coração a cada 2 s | **Peso** 2<br>**Aceita** C H M |
| **Ossos de Pena**<br>**Carregado por** galinha<br>**Tipo** passivo | cai devagar, sem dano de queda | **Peso** 1<br>**Aceita** C H M |
| **Sangue de Herói**<br>**Carregado por** aldeão<br>**Tipo** passivo | Herói da Vila (jogadores); impede a rejeição de sangue; não custa estabilidade | **Peso** 1<br>**Aceita** C H M |
| **Asas Dracônicas**<br>**Carregado por** Dragão do Ender<br>**Tipo** passivo | um mecha que o carrega pode voar | **Peso** 6<br>**Aceita** H M |
| **Estrondo Sônico**<br>**Carregado por** warden (Agulha Leviatã)<br>**Tipo** ativo | estrondo sônico no que você mira a até 15 blocos, 10 de dano; recarga de 15 s | **Peso** 6<br>**Aceita** H M |
| **Aura da Decadência**<br>**Carregado por** wither (Broca de Medula)<br>**Tipo** ativo | dispara uma caveira de wither (recarga de 2 s); hostis a até 6 blocos definham | **Peso** 6<br>**Aceita** H M |
| **Asas de Moa**<br>**Carregado por** moa (Aether)<br>**Tipo** passivo | plana devagar para baixo, a menos que você segure **Agachar** | **Peso** 3<br>**Aceita** C H M |
| **Redemoinho do Saci**<br>**Carregado por** saci (Brazil Legends)<br>**Tipo** ativo | rodopia 8 blocos para onde você olha; recarga de 4 s | **Peso** 3<br>**Aceita** C H M |
| **Fogo da Mula**<br>**Carregado por** mula-sem-cabeça (Brazil Legends)<br>**Tipo** passivo | imune a fogo; deixa um rastro de fogo que incendeia quem segue você; sangue estranho | **Peso** 3<br>**Aceita** C H M |
| **Sopro Gélido**<br>**Carregado por** frostmaw (Mowzie's Mobs), iceologer (Friends & Foes)<br>**Tipo** ativo | cone congelante de 9 blocos: 4* de dano, lentidão; recarga de 5 s | **Peso** 4<br>**Aceita** H M |
| **Força Mutante**<br>**Carregado por** zumbi mutante, esqueleto mutante (Mutant Monsters)<br>**Tipo** passivo | dano de ataque +3*, mais repulsão; sangue estranho | **Peso** 3<br>**Aceita** C H M |
| **Couro de Paquiderme**<br>**Carregado por** elefante, rinoceronte, hipopótamo (Naturalist)<br>**Tipo** passivo | armadura +3*, resistência a repulsão +30%* | **Peso** 2<br>**Aceita** C H M |
| **Fotossíntese**<br>**Carregado por** girassol, calêndula (Plants & Zombies)<br>**Tipo** passivo | sob a luz do sol, um pouco de comida (jogadores) ou cura | **Peso** 1<br>**Aceita** C H M |
| **Regeneração da Hidra**<br>**Carregado por** hidra (Twilight Forest)<br>**Tipo** passivo | uma vez a cada 10 minutos, um golpe fatal deixa você com 30% de vida | **Peso** 5<br>**Aceita** H M |
| **Alma Flamejante**<br>**Carregado por** Ignis (Cataclysm)<br>**Tipo** passivo | ao cair de 3+ blocos: sem dano de queda, um anel de fogo em volta de você (4* de dano) | **Peso** 6<br>**Aceita** H M |
| **Sopro Atômico**<br>**Carregado por** Godzilla (OreSpawn)<br>**Tipo** ativo | raio de fogo de 24 blocos: 12* de dano, incendeia o alvo; esquenta muito um mecha; recarga de 15 s | **Peso** 6<br>**Aceita** H M |

Genes de outros mods só aparecem quando o mod está instalado.

</details>

<details><summary>Todas as 11 mutações</summary>

| Mutação | Efeito |
|---|---|
| **Soluços** | a cada 20-40 s no chão, um pulinho e um arroto |
| **Cacarejo** | você cacareja a cada 15 s |
| **Bioluminescência** | você emite luz, como Células Brilhantes |
| **Ossos Frágeis** | dano de queda x1,5 |
| **Fotofobia** | 15% mais lento sob a luz do dia a céu aberto |
| **Queixo de Vidro** | todo dano recebido +10% |
| **Gigantismo** | 10% maior |
| **Encolhimento** | 10% menor |
| **Personalidade Magnética** | lingotes e pepitas de ferro a até 4 blocos flutuam até você |
| **Vigor Híbrido** (rara) | vida máxima +10% |
| **Harmonia Quimérica** (rara) | Soma 10 de estabilidade ao calcular a chance de mutação nas próximas injeções no mesmo organismo. O soro não muda. |

Uma Lavagem Genética limpa as mutações junto com todo o resto.

</details>

---

← [Montar e pilotar um mecha](mecha.md) · [Manual do jogador](README.md) · [Coletar e expor cabeças](heads.md) →
