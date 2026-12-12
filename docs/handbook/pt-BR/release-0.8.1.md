[Head in a Jar](../../../README.pt-BR.md)  /  [Manual do jogador](README.md)  /  [Notas de versão](releases.md)  ·  [English](../en/release-0.8.1.md)

# Novidades da 0.8.1 · A Divisão de Farejadores

[Novidades](#novidades) · [Corrigido](#corrigido) · [Atualizando](#atualizando)

O farejador vai trabalhar. Monte num como hospedeiro, contrate um para cavar sementes, ponha a cabeça dele numa
torreta ou no Conselho. Nada disso precisa de outro mod: o farejador, os ovos dele, a flor-tocha e a planta-jarro já
estão no Minecraft 1.21.1.

## Novidades

- **O farejador hospedeiro.** Serre um farejador com metade da vida e monte nele como pote. Com 25% de sincronia o Faro
  Fino dele é seu: areia e cascalho suspeitos soltam fumacinha para você. Com 50%, **Cavar**: ele abaixa a frente e
  cava onde o focinho está, como um farejador selvagem, e sai uma semente de flor-tocha ou uma vagem de planta-jarro,
  enquanto o soro do seu pote turva a cada fungada. Ele lembra onde cavou. Com 75%, **Faro**: todo bloco suspeito e
  todo ovo de farejador num raio de 32 blocos fica contornado só para você.

  <img src="../../images/scent.gif" width="480" alt="Ao pôr do sol numa floresta de pinheiros, por trás de um pote montado num farejador hospedeiro: ele anda uns passos e para, e contornos amarelo-claros de blocos suspeitos enterrados aparecem no chão à esquerda dele, vistos através da terra; a vista passa para dentro do pote, e os contornos aparecem além das costas verdes do farejador.">

- **Enfim, um cão farejador.** Uma cabeça de farejador num Pedestal de Torreta fareja hostis num raio de 12 blocos
  através de paredes, até os invisíveis, e faz todos brilharem para todo mundo. Nunca fareja jogadores: "Não fareja
  colegas. O RH pediu encarecidamente." Um farejador contratado num cartão de Segurança, ou no seu destacamento do
  Apito, faz o mesmo a cada 10 segundos e aponta o focinho; nunca briga, e os seus seguranças vão primeiro no que ele
  apontou.

  <img src="../../images/sniffer_turret.gif" width="480" alt="Ao anoitecer, chegando perto de uma cabeça de farejador num pote sobre um Pedestal de Torreta diante de uma parede de pedra: um zumbi invisível atrás da parede aparece pela pedra como um contorno branco brilhante, e quando quem anda invisível se aproxima, uma fala sobre o pote diz Hfff. Não fareja colegas. O RH pediu encarecidamente.">

- **O Caça-Talentos.** Uma cabeça de farejador alimentada se vira para a criatura mais próxima, num raio de 16 blocos,
  que o seu Cadastro de Pessoal ainda não carimbou. Toque a campainha: "Sem ficha: Raposa, 10 blocos a norte." Ao
  amanhecer ele entrega uma lista de candidatos. Contrate quem ele apontou em até 5 minutos e o contratado começa com
  60 de moral em vez de 50.
- **O Jardineiro-Chefe.** O achado do amanhecer da cabeça de farejador vai para um baú encostado no pedestal, ou ela
  planta o achado em terra arada vazia ali perto. Sete amanheceres felizes seguidos: "Achou uma foto da avó."
- **Garimpo.** Um Cartão de Tarefa novo para o único funcionário com focinho. Marque até 16 por 16 de grama, terra,
  musgo ou lama e uma Entrega: um farejador contratado cava ali como um selvagem, uma vez a cada 8 minutos, nunca duas
  vezes no mesmo lugar, e leva cada achado até a Entrega.
- **Temporada de Trufas.** Uma cabeça de farejador destacada num porco também lê o cartão de Garimpo e fuça por
  ele; a partir de 50% de sincronia de equipe acha duas vezes mais.
- **Antiguidade.** Uma cabeça de farejador no Conselho desempata votações: "Aprovada pelo voto de minerva do membro
  mais antigo." Ela propõe duas moções suas, e um empate em "sindicalizar" que ela aprova põe mesmo um canteiro em
  greve.
- **Semente Crioula.** Sementes de flor-tocha e vagens de planta-jarro vão no espaço de catalisador do Emendador de
  Genes; a vagem é semente crioula e deixa as mutações raras duas vezes mais prováveis. Os fazendeiros agora plantam
  vagens de planta-jarro além de flor-tocha.
- Sete comentários novos da DOLORES para cabeças e corpos de farejador, e um corpo de farejador destacado carrega três
  pilhas.

## Corrigido

- O Cadastro em português voltou a mostrar o título ao lado da contagem.
- A dica de uma cabeça fora de linha não a arquiva mais em Pessoal Geral: diz "Fora de linha".
- Um pote em cima de itens no chão diz "Sem mãos para pegar isso." uma vez por item, e não sem parar.
- Funcionários mais largos que um bloco não param mais antes de um ponto ao lado de um baú para desistir: "Não
  consigo chegar lá. Seguindo em frente."
- Os contornos do Fuçar do porco hospedeiro continuam na tela com o HUD escondido (F1), como os do Faro.

## Atualizando

- Mundos da 0.8.0 abrem sem nada mudado. Um jogo 0.8.1 e um servidor 0.8.0 se conectam nos dois sentidos, desde que
  os dois tenham o Vanilla Backport ou nenhum tenha. Num par misturado, o Cavar e o Faro do farejador hospedeiro e o
  trabalho de Garimpo só funcionam quando os dois estão na 0.8.1; atualize os dois.

<details><summary>Todos os detalhes</summary>

**O farejador hospedeiro**

| Sincronia | O que você ganha |
|---|---|
| 25% | Faro Fino: areia e cascalho suspeitos num raio de 12 blocos soltam fumacinha para você a cada 2 segundos |
| 50% | Cavar, 2 minutos (1 com 100% de sincronia): o bloco debaixo do focinho, 2,25 blocos à frente, se for grama, terra, podzol, musgo, lama ou (com o Vanilla Backport) musgo-pálido. O achado sai aos 6 segundos, a escavação termina aos 8 e ele levanta em 2; enquanto isso ele fica parado e o seu pote desce junto com a frente dele |
| 75% | Faro, 30 segundos: blocos suspeitos e ovos de farejador num raio de 32 contornados por 10 segundos e contados |

- Cavar usa a própria escavação do farejador do jogo e a própria memória dele: um farejador lembra os últimos 20
  lugares em que cavou e o mais novo, seja hospedeiro ou selvagem, e a memória é salva com ele. Recusas: "Farejador
  cava solo: grama, terra, musgo ou lama. Procure um pouco." / "Areia é para o pincel, não para o focinho." / "Ele se
  lembra de ter cavado aí. Tente terreno novo." / "Molhado demais para cavar. Saia da água." / "Pouse primeiro. Ele
  cava com os pés no chão."
- A primeira montaria traz um memorando ("Farejador é espécie ameaçada. Este agora é veículo da empresa. Dirija com
  carinho: é patrimônio tombado."). Conquistas: Focinho na Massa (desenterrar uma semente) e uma oculta com 100% de
  sincronia. Sangue frio, apodrece 2% por minuto, 20 FE/t na Esteira como antes.

**Farejadores de vigia**

- No Pedestal de Torreta a cabeça dá o alarme pelo mais próximo entre o que ela vê num raio de 16 e o que fareja num
  raio de 12; o comparador marca 15 enquanto ela está em alarme. O primeiro hostil que ela acha sem ver manda um
  memorando ("Seu farejador achou um intruso atrás de uma parede. Não sabe dizer qual parede. Tem faro, não tem GPS.
  Apontou.") e a conquista Faro para Encrenca.
- Na Segurança ou num destacamento do Apito, o farejador fareja a cada 10 segundos num raio de 12 blocos; o hostil mais
  próximo brilha por 5 segundos e fica marcado, e o farejador ergue o focinho para ele. Uma cabeça de farejador
  destacada mantém o mesmo posto em qualquer corpo.

**O Caça-Talentos e o Jardineiro-Chefe**

- O Caça-Talentos fareja a cada 30 segundos (24 quando Engajado, um minuto quando Desengajado: "Eu sentia cheiro de
  potencial. Parei."). Nada novo: "Nada novo num raio de 16. Já cheirei todo mundo." Uma criatura sem ficha nenhuma:
  "Tem algo aqui que não consta em ficha nenhuma." A lista do amanhecer nomeia uma espécie que falta no Cadastro, com a
  dica de onde ela aparece. Um contratado indicado ganha "Indicado por Bessie (Farejador)" na ficha e a conquista
  Olheiro.
- O Jardineiro planta em terra arada vazia até 4 blocos de lado, de 2 abaixo a 1 acima do pedestal; na primeira vez:
  "Plantou. A Manutenção não perguntou." e um memorando. Tudo o que ele acha leva "Achado por Bessie, nº 0042." Sete
  amanheceres seguidos Engajado dão um fragmento de cerâmica com o farejador, e a conta recomeça. Conquista oculta
  Autofinanciado: pague uma cabeça de farejador com uma semente que ela mesma achou.

**Garimpo e Temporada de Trufas**

- A Prancheta só imprime um cartão de Garimpo para uma área de solo com uma Entrega, num canteiro com um focinho na
  equipe: "Ninguém aqui lê um cartão de Garimpo. Precisa de focinho." / "Nada aqui para garimpar. Marque grama,
  terra, musgo ou lama." / "Um garimpo precisa de uma Entrega para os achados." Entregue na mão a outro qualquer:
  "Só um focinho lê um cartão de Garimpo."; uma cabeça de farejador num corpo que não é de porco: "O focinho topa.
  Só corpo de porco fuça por ele."
- Cada achado entregue é uma tarefa, e cada 10 minutos no cartão também. A Avaliação dele: pontos fortes minucioso,
  muito antigo; a melhorar velocidade. Memorando, uma vez: "Seu farejador está garimpando. Achado não é roubado: é
  patrimônio da empresa. E é sempre semente." Conquista Trabalho de Campo.
- Um porco trufeiro fuça a cada 8 minutos, a cada 4 com 50% de sincronia de equipe, e tem a própria memória de 20
  lugares. DOLORES: "O porco encontrou sua vocação. O faro é do farejador." Conquista Temporada de Trufas.
- Combinações, uma vez cada: uma cabeça de farejador num lobo ("Enfim, um cão farejador."), num camelo, numa galinha;
  uma cabeça de zumbi ("A Logística comprou uma van muito velha."), aldeão, esqueleto ou warden num corpo de farejador.

**O Conselho**

- Com uma cabeça de farejador sentada, um empate é decidido pelo voto de minerva dela (o menor número de funcionário, se
  houver duas): "Rejeitada. O membro mais antigo se absteve do progresso." quando vai contra. As moções dela: "tombar o
  musgo como patrimônio histórico" e "restaurar os jardins de antigamente", que ela sempre apoia.

**Semente Crioula**

- Semente de flor-tocha +8 de estabilidade, vagem de planta-jarro +8 e semente crioula: as mutações raras na injeção
  passam de 8% para 16%. A fita diz "Catalisador: semente crioula."

</details>

---

[Manual do jogador](README.md) · [Notas de versão](releases.md) · [English](../en/release-0.8.1.md)
