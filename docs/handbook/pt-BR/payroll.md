[Head in a Jar](../../../README.pt-BR.md)  /  [Manual do jogador](README.md)  ·  [English](../en/payroll.md)

# Fichas funcionais, salário e crachás

Identifique o funcionário, leia o crachá e descubra se há salários atrasados.

*"Não perdemos funcionários. Às vezes os extraviamos."*

![Virando da grama para uma cabeça de vaca colocada no pote: o Jade mostra ao empregador "Cabeça no Pote", "Cargo: Supervisora da Cantina", "Nº 0001 · Pecuária · equipe de Dev", "Mimosa (Vaca)", "Moral: Satisfeito", "Almoço: 0 mB" e "Sem almoço. Só olha para você."](../../images/jade_staff.gif)

Uma criatura ganha **matrícula** e **Ficha Funcional** no primeiro contato com a empresa. Basta colher uma amostra, inclusive com o Pote de Sanguessugas ou a Hemosseringa. Também há registro quando você usa a serra, põe uma Cabeça no Pote no chão, instala a cabeça numa estação ou coloca um Casco Utilitário no mundo. A coleta de uma amostra abre a ficha sem incluir a criatura na folha de pagamento.

- **Identificação.** O RH completa as matrículas com zeros à esquerda, de 0001 a 9999. Números maiores aparecem por inteiro. O RH também escolhe um nome de uma lista no seu idioma.
- **Departamento.** Em geral, a espécie define o departamento. As opções são Pecuária, Trabalho de Campo, Logística, Segurança, Turno da Noite, Instalações, Contabilidade, Jurídico, Vendas, Divisão Marítima, Demolições e Alta Gerência. Cabeças numa Matriz Cerebral fazem parte do Conselho. Cascos Utilitários vêm da Agência de Temporários. Criaturas sem departamento específico entram no Pessoal Geral.
- **Histórico.** A ficha traz o empregador, o dia da admissão e os últimos oito registros, como “Amostra de sangue colhida no dia 3.”, “Entrou no pote no dia 5.” e “Admissão por Steve no dia 6.”

A DOLORES anuncia o primeiro registro. Para uma vaca com a matrícula 0001, ela escreve “O funcionário Nº 0001 (Vaca) entrou no cadastro. Nós não perdemos funcionários. Às vezes os extraviamos.”

- **Quem é o empregador:** quem a serrou (cabeça ou hospedeiro), colocou a cabeça, instalou numa estação ou colocou o
  casco no chão. Uma criatura que só teve amostra colhida não trabalha para ninguém. Cabeças e hospedeiros de mundos
  anteriores à 0.6.0 entram no arquivo na primeira vez que carregam, com "Registro retroativo"; o dono de um Pedestal
  de Torreta é o empregador da cabeça dele, e a de todos os outros fica "em arquivo" até ser instalada ou paga de novo.
  Nada muda no funcionamento de Torreta, Matriz, Suporte ou Soquete.
- **O Jade** mostra a qualquer um "Nº 0012 · Pecuária · equipe de Steve" (ou "Empregador: em arquivo") numa criatura,
  numa cabeça colocada ou numa estação; o nome, "Mimosa (Vaca)", só ao empregador e aos jogadores em quem ele confia.
- **Chocado na firma:** um ovo de farejador que choca dentro de um dos locais do seu Relógio de Ponto (veja
  [A força de trabalho](workforce.md)) já choca no cadastro: o filhote ganha número e ficha na hora, "Chocou em
  pleno expediente, dia 12.", com quem pôs o ovo como empregador, e fica como **Jovem Aprendiz** ("Nº 0042 · Trabalho
  de Campo · Jovem Aprendiz" no Jade) até crescer, 40 minutos depois. O Crachá continua recusando o filhote como
  criança. Contratado em até um dia depois de crescer, ele começa como Associado: "Fim do Jovem Aprendiz, dia 15.
  Efetivado como Associado." Um ovo pincelado de uma ruína oceânica morna diz "Escavado. Procedência: do tempo em que
  nem o RH existia." O primeiro desses a chocar num local, num mundo, é o **Funcionário Nº 0000**: "Admissão: antes dos
  registros. Empregador anterior: desconhecido." O RH não emitiu o número e nunca mais o emite; quando ele morre, o
  empregador recebe "Só houve um. O número foi junto." Conquista **Antes dos Registros**.
- **Hidratado em pleno expediente** (com o Vanilla Backport): um ghastling de um ghast seco feito das lágrimas de um
  funcionário, ou saído de um Berço de Suporte Vital, já é fichado na hora, no Jovem Aprendiz ("Hidratado no dia 14,
  das lágrimas de Gerald (Ghast)."), com quem o pôs como empregador; um ghast seco sem doador, só no local de quem o
  pôs, como um ovo. Sem jogador à vista, ele acompanha a criatura adulta mais próxima que consegue ver; se for um
  funcionário seu com Cartão de Tarefa, depois de metade da infância ele aprendeu o serviço ("Acompanhou Bessie
  (Vaca), Lavoura. Cresceu no dia 9."), e contratado em até um dia depois de crescer entra como Associado e fica com
  ele (**Programa de Trainee**). Jade: "Trainee. Acompanhando Bessie (Vaca). Fora da folha." Zumbis e golens nunca são
  acompanhados.
- **A ficha:** **Agache** e **Use** uma cabeça colocada com a mão principal vazia (seja lá o que estiver na outra mão):
  número, nome, espécie, departamento, empregador, dia de entrada, moral, salário, pote, genes e histórico. O
  empregador, ou alguém em quem ele confia, pode renomeá-la ali (16 caracteres; o nome fica na ficha e nunca é uma
  etiqueta, então nunca impede a serra). Qualquer outro: "Mimosa responde a Steve. Peça que confie em você."

![A 10 blocos, os funcionários de dois jogadores lado a lado: à esquerda um Pedestal de Torreta e duas cabeças pagas em pedestais (com as tigelas nos cantos da frente) usando crachás azuis, à direita mais duas e uma Torreta usando crachás vermelhos](../../images/badges_teams.gif)

- **Salário:** uma cabeça colocada é um **troféu** até alguém pagá-la à mão. **Use** o salário dela nela (trigo para
  uma vaca, uma cenoura para um porco, carne podre para um zumbi; a ficha diz qual) e ela entra na folha: "Mimosa está
  na folha. Salário ao amanhecer, de um baú ao lado." Quem paga é o empregador. Dali em diante, a cada amanhecer ela
  tira um salário de um baú, barril ou qualquer coisa que guarde itens encostada no pedestal: paga, um tilintar e um
  brilho verde; sem pagamento, um suspiro e uma baforada cinza e, na primeiríssima vez, DOLORES: "A folha veio curta
  esta manhã. Mimosa percebeu. Mimosa não vai esquecer." Uma cabeça que passou dias fora (descarregada) tira um
  salário quando volta, nunca mais que isso. Pagar duas vezes no mesmo dia: "Já recebeu hoje." O salário errado:
  "Mimosa recebe em Trigo. O RH tem a papelada." Criaturas que não querem nada (um slime, um ghast) contam como pagas e
  não podem ser contratadas à mão: "Slime não tem salário. O RH arquiva como troféu." Um troféu nunca tira nada de um
  baú ao lado.
- **Vale** (com o Vanilla Backport): o Vale Noggin & Sons, quatro a partir de Papel e uma pepita de cobre, é um
  salário que não é salário ("Aceito no armazém da empresa. Não há armazém da empresa."). Uma cabeça cujo salário
  falta no baú ao lado, ou um funcionário cujo salário falta na Gaveta de Pagamento, pega um Vale ao amanhecer no
  lugar: conta como pago, mas custa 3 de moral onde um salário dá 10. No terceiro amanhecer seguido ela pergunta, com
  a própria voz, "Cadê o armazém da empresa?" Um golem de cobre pago em Vale ganha os 10 mesmo assim: "É pago em cobre
  de qualquer jeito. Nem percebeu." Vale à mão é recusado ("Vale vai na gaveta. Nem o RH entrega em mãos."), e Vale
  para o sindicato também (veja [Greves](careers.md#greves)). Oito funcionários pagos em Vale num amanhecer: **Barracão**.
<img src="../../images/copper-scrip.gif" width="480" alt="Amanhecer junto ao Relógio de Ponto: uma vaca e golens de cobre do quadro, sem salário na Gaveta de Pagamento; flutuam, em inglês, &quot;Paid in Scrip.&quot; sobre a vaca e &quot;Paid in Scrip. It is paid in copper either way. It has not noticed.&quot; sobre um golem de cobre, as falas empilhadas sem se cobrir">
- **Cabeças de aldeão** nunca são pagas à mão: uma esmeralda na mão continua servindo para negociar. Uma cabeça de
  aldeão, ou de uma criatura que não quer salário, é contratada pelo almoço (veja
  [Cabeças no trabalho](desk-jobs.md)).
- **Moral**, para cabeças na folha: começa em 50, sobe 10 a cada amanhecer pago (até 100) e cai 15 a cada amanhecer sem
  pagamento. 75 ou mais é **Engajado** (a cabeça se inclina um pouco para cima e balança mais), de 40 a 74
  **Satisfeito**, abaixo de 40 **Desmotivado** (ela murcha e se vira um pouco para longe de você); abaixo de 15 em dois
  amanheceres seguidos, ela abre uma **Queixa Formal** (veja [Queixas](careers.md#queixas)). A moral muda o jeito como uma
  cabeça alimentada trabalha (veja [Cabeças no trabalho](desk-jobs.md)).
  O aldeão de um Suporte de Funcionário mostra uma faixa lida do
  histórico de pagamento dele (pago hoje e ontem, Engajado; pago hoje, Satisfeito; sem pagamento há um ou dois dias,
  Desmotivado; três ou mais, Queixa Formal); nada muda no Suporte. O valor de servidor `staff.morale` desliga a moral.
- **A força de trabalho de cobre** também mexe na moral (com o Vanilla Backport), de funcionários vivos e de cabeças:
  pago em Vale -3 ao amanhecer em vez de +10; protegido da ferrugem com favo de mel +10, uma vez (um machado tira a
  cera, -10, ou raspa um estágio, -5); a Condecoração da Papoula na antena de um golem de cobre +5 por amanhecer; cada
  golem de cobre selvagem que moveu coisas a até 8 blocos desde ontem -2 ao amanhecer, 4 no máximo (valor de servidor
  `staff.automationMorale`); e o Mascote do local: Semana da Correria -2 por amanhecer, Semana do Bem-Estar +2, o
  Funcionário do Mês +5 e todos os outros -1 (veja [O Mascote](careers.md#o-mascote)). Uniformizado dá +2 por amanhecer, sem
  precisar de outro mod (veja [O Capacete de Obra](workforce.md#o-capacete-de-obra)).
- **Crachás:** uma cabeça na folha, e todo Pedestal de Torreta, Suporte de Funcionário, Soquete Neural e Matriz Cerebral
  com uma cabeça, usa um pequeno crachá na cor do time do placar do empregador, ou no verde-azulado da empresa. O valor
  de cliente `lanyards` os esconde.
- **Saída:** quando morre um hospedeiro ou Casco Utilitário com empregador, o empregador (só ele) recebe uma linha no
  chat, ou no próximo login: "[Entrevista de Desligamento] Mimosa (Vaca), Pecuária, 12 dias: 'Muu.' Motivo da saída:
  caiu de um lugar alto." Os motivos: uma queda, lava (ou fogo), afogamento, uma explosão, "a gerência" (morta pelo
  próprio empregador), o nome do que a matou, "desgaste natural" (um hospedeiro que apodreceu) ou "um acidente de
  trabalho". Um **Cartão de Condolências** cai onde aconteceu: "O RH lamenta a perda de Mimosa. A mesa será esvaziada
  até terça." Na lava ou no vazio, ele se perde junto com todo o resto. Uma fazenda de hospedeiros manda uma linha
  para cada hospedeiro que apodrece. Um golem de cobre do quadro que vira estátua não morreu: se aposentou (veja
  [Aposentadoria e a pensão](careers.md#aposentadoria-e-a-pensão)).

---

← [Coletar e expor cabeças](heads.md) · [Manual do jogador](README.md) · [Dar um serviço de mesa](desk-jobs.md) →
