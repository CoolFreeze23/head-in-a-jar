[Head in a Jar](../../../README.pt-BR.md)  /  [Manual do jogador](README.md)  ·  [English](../en/sounds.md)

# Sons

Use as legendas para distinguir um aviso de sinal de uma máquina que terminou o serviço.

As legendas abaixo estão disponíveis em português do Brasil e inglês. Mesmo quando a máquina usa um som conhecido do Minecraft, a legenda descreve a ação.

**Sons da oficina · 0.8.6.** Repare na batida da lâmina contra o metal, no mergulho da cabeça no soro e nos estalos da solda no Pórtico de Montagem. A mixagem combina gravações, efeitos gerados com o OpenAI Sound e os sons sintetizados originais do mod. [Créditos de som em inglês](../../../src/main/resources/META-INF/WORKSHOP-SOUNDS.txt) · [Voz da DOLORES gerada pelo VoxCPM2 nos dois idiomas (texto em inglês)](../../../tools/voice/README.md)

- **Cadeira de Separação.** Acompanhe a operação de “Cancela desce” até “Cabeça cai no soro”. A legenda “DOLORES manda um memorando” indica que chegou uma mensagem no chat.
- **DOLORES.** Ela fala em português do Brasil ou inglês, conforme o idioma do jogo. A anestesia abafa a voz dela para o paciente. Ajuste o volume de **Voz/Fala** em **Música e Sons** ou defina `doloresVoice` como `false` na configuração do cliente para manter só o texto.
- **A vinheta da empresa** ("Vinheta da Noggin & Sons") quando uma operação termina e quando a Impressora de Corpos
  termina um corpo; uma operação malfeita ganha "Vinheta desafina"; e quando o seu pote fica sem carga, só você ouve
  "Vinheta se despede". A "Sineta de balcão toca" depois do corte da serra, de um embalsamamento e de uma sutura.
- **A cabeça e o corpo:** uma cabeça saltando fora ("Cabeça salta fora"), a Serra Cirúrgica ("Serra cirúrgica corta",
  "Serra corta rente"), um pote se encaixando num hospedeiro e se soltando ("Pote se encaixa", "Pote se solta"), a
  vinheta do aperto de mão e o zumbido dele (só você ouve), um corpo desligando, ligando e desabando ("Corpo desaba"), as
  moscas em volta de um hospedeiro passado ("Moscas zumbem"), a picada de uma seringa, um soro pegando ou sendo rejeitado
  ("Soro pega", "Corpo rejeita o soro") e o vidro do pote ("Vidro do pote leva pancada", "Vidro do pote remendado", "Pote
  se estilhaça"; um pote muito rachado "Pote pinga").
- **Um pote se deslocando:** as Rodinhas descendo e recolhendo ("Rodas do pote descem", "Rodas do pote recolhem") e
  zumbindo mais rápido conforme ele anda ("Rodas do pote zumbem"), um pote tombando, rolando e se endireitando ("Pote
  tomba", "Pote rola", "Pote se endireita"), a Hélice ("Hélice gira"), as Molas Saltadoras ("Molas de salto disparam",
  "Pote aterrissa") e a Tampa de Choque ("Tampa de choque dá choque").
- **A conexão, ouvida na sua cabeça:** uma conexão fraca é uma estática que acompanha a força dela: "Conexão chia" abaixo
  de 70%, "Conexão estala" abaixo de 40%, "Conexão falha" abaixo de 20%, crescendo bem nos momentos em que um clique se
  perde; depois "Conexão perdida" e "Conexão restabelecida". `staticIntensity` na configuração do cliente e o Filtro de
  Ruído a abaixam junto com a estática da imagem. A troca, a Telecinese agarrando, zumbindo, arremessando e soltando, o
  Laser Lacrimal e os Nós de Tesla faiscando também têm sons próprios.
- **O Soquete Neural é uma mesa telefônica:** "Mesa telefônica conecta" quando um pote se conecta e "Mesa telefônica
  desconecta" quando sai, um clique para cada canal ligado ou desligado ("Canal do soquete liga", "Canal do soquete
  desliga"), cada face no seu próprio tom. Uma cabeça de zumbi nele faz tique uma vez por segundo ("Relógio do soquete
  bate") e geme de vez em quando ("Zumbi no soquete geme").
- **Toda máquina da empresa trabalhando**, da prensa da Pilha Galvânica à campainha da chapelaria, e o chacoalhar de
  recusa delas; uma torreta travando a mira ("Torreta trava a mira"). Uma sala cheia de máquinas continua audível:
  máquinas idênticas próximas soam como uma só, no máximo seis sons de máquina tocam ao mesmo tempo, os mais próximos e
  mais altos primeiro, e os sons ociosos (o relógio de um soquete, o suspiro de um funcionário sem pagamento) são
  racionados a poucos por segundo. Os grandes momentos da empresa (as vinhetas, um mecha ligando, o corte da cadeira)
  abaixam por um instante as máquinas próximas.
- **Toda estrutura de mecha e todo casco trabalhando**, cada um com os seus: passos, servos, a mola de pogo do Saltador,
  a agarrada e o arremesso do Baluarte ("Mecha estala o pescoço"), as pás dos joelhos do Colosso ("Pás dos joelhos
  cravam"), a vinheta premium do Executivo e "Sapato bate, impaciente", o motor e a buzina da Casa sobre Rodas ("Buzina:
  bi-bi"), o lançador de cabo e o carretel do Rastejador, o bater de asas e as garras da Pipa, o farejar e o engolir da
  Quimera ("O enxerto desce bem"), as gavetas de arquivo do Brutamontes ("Arquivo voa para todo lado"); "Mecha liga"
  terminando na vinheta da empresa, "Respiros soltam vapor", "Jatos de salto disparam", "Mísseis disparam", o Canhão de
  Arco ("Canhão de Arco carrega", "Canhão de Arco dispara", "Arco salta"; sem trovão), a Lança de Plasma ("Lança de
  Plasma queima") e a Bobina de Tesla ("Bobina de Tesla dá choque"), "Metal quente estala" numa máquina quente, "Mecha
  solta faíscas" numa danificada, a "Blindagem remendada" do Pórtico e os telescópios do braço dele ("Braço do pórtico se
  estende", "Braço do pórtico se recolhe"), a buzina de ejeção e o velame do Paraquedas Dourado; genes se emendando, algo
  sofrendo mutação, o Conselho murmurando, funcionários reclamando.
- **Respostas:** "Noggin & Sons lamenta" quando algo é recusado, "Noggin & Sons aprova" quando uma máquina do laboratório
  termina ou o Armário de Corpos recebe um corpo, uma batidinha no vidro quando um pote sem braço tenta pegar algo, um
  borbulhar no pote quando uma tecla não tem módulo por trás e, ouvidos só por você, "A gerência pigarreia" para um aviso
  e "Alarme dispara" quando a próxima pancada pode ser a última.
- **A Coleira de Destacamento** se fecha com "Coleira colocada"; um pote destacado se encaixa com o mesmo giro e vedação
  do pote, e o Pacote de Demissão abre e se dobra com os sons do Paraquedas Dourado, mais agudos. Ninguém ouviu o fecho no
  jogo ainda.
- **Carreiras (0.7.2):** a multidão de uma greve ("Equipe entoa palavras de ordem") sob a própria voz de cada
  grevista, a pequena comemoração do Representante Sindical ("Representante aceita o acordo"), um carimbo de
  borracha e um suspiro para uma queixa ("Funcionário registra queixa"), e as duas falas da DOLORES na cerimônia, em
  voz alta, em inglês e em português. As patas do Andador Aranha pousam com uma pancada metálica. Ninguém ouviu as
  palavras de ordem, a comemoração nem o carimbo no jogo ainda.
- **O ghast da firma (0.8.3):** quem carrega o Nas Nuvens cantarola o jingle da empresa na chuva ("Alguém cantarola o
  jingle"), um som novo. O resto é do próprio jogo: o arrulho do ghast feliz quando pega o salário, o lamento do ghast
  quando escorre uma lágrima, o arremesso da bola de neve, a batidinha do pote quando a cadeirinha trava o cinto.
- **A força de trabalho de cobre (0.8.4):** quem carrega o Arquivo Vivo faz tim quando arquiva ("Colega faz tim"), um
  som novo. O resto é do próprio jogo: o giro do golem de cobre quando é tocado, um tom mais grave a cada estágio, as
  tampas dos baús que ele abre, o disparo de um ejetor quando um Arquivista arquiva, a cera e o machado.

---

← [Escolher mods opcionais](integrations.md) · [Manual do jogador](README.md) · [Notas de versão](releases.md)
