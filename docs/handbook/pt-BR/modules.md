[Head in a Jar](../../../README.pt-BR.md)  /  [Manual do jogador](README.md)  ·  [English](../en/modules.md)

# Módulos de pote

Confira o espaço, a energia e o controle de cada melhoria antes da instalação.

[Instalando um módulo](#instalando-um-módulo) · [Quanto custa manter um pote](#quanto-custa-manter-um-pote) · [Telecinese](#telecinese) · [Laser Lacrimal](#laser-lacrimal) · [Rodinhas, e tombar o pote](#rodinhas-e-tombar-o-pote) · [Hélice](#hélice) · [Todos os módulos de pote](#todos-os-módulos-de-pote)

Uma cabeça num pote é só uma cabeça. Os módulos são como a Noggin & Sons faz dela um colaborador de novo.

## Instalando um módulo

- Os módulos vão no pote, não no item do pote. Você os instala **depois** da operação, como **pote**: aperte **Menu do
  pote** e arraste um módulo para um espaço livre (ou clique nele no inventário com **Agachar**). Para tirar, do mesmo
  jeito. Fabrique os módulos antes da operação ou como corpo conectado, e guarde-os no inventário: sua cabeça fica com
  o inventário, mas um pote não usa bancada de trabalho.
- Um de cada tipo por pote. Um segundo **Módulo de Telecinese** simplesmente não entra.
- Espaços: **Pote de Suporte Vital** 3, **Pote Compacto** 3, **Pote de Suporte Vital Reforçado** 5, **Pote de Suporte
  Vital Executivo** 7. Os espaços que seu pote não tem aparecem fechados; aponte para um e ele diz qual pote o tem.
- A dica de cada módulo diz para instalá-lo pelo **Menu do pote**; o Módulo de Telecinese, o Laser Lacrimal e as
  Rodinhas também dizem a tecla que os aciona, do jeito que você a configurou.
- O **Menu do pote** abre como **pote**, **hospedado**, **piloto** ou num **soquete**. Como corpo **conectado** ele diz
  "O menu do pote está com sua cabeça. Troque para ela primeiro." Com a cabeça ainda no lugar: "Sua cabeça ainda está
  no lugar. O menu do pote é para uma cabeça no pote."
- O menu também mostra sua carga, um espaço de recarga (redstone: 5.000 FE por pó, 45.000 FE por bloco; frascos de
  soro e Remendos de Vidro também entram), **Desistir** e **Entregador**.
- Quando você recoloca a cabeça, todos os módulos voltam para você junto com um pote vazio do mesmo tipo. Se o pote
  quebrar de verdade, os módulos caem onde ele quebrou.

## Quanto custa manter um pote

- **Carga:** um Pote de Suporte Vital ou um Pote Compacto guarda 100.000 FE, um Pote de Suporte Vital Reforçado
  250.000 FE, um Pote de Suporte Vital Executivo 500.000 FE.
- **Manter a cabeça viva:** 2 FE por tick (40 FE por segundo) enquanto você é o pote, faça o que fizer. Um pote básico
  cheio dura uns 42 minutos só com isso (config `idleDrain`, `maxCharge`).
- **Com um Braço Manipulador**, como **pote**: cada ataque, cada bloco quebrado e cada bloco colocado custa 200 FE.
- Os módulos cuja dica diz "Usa carga" gastam carga e param de funcionar em 0 FE. Os que dizem "Precisa de alguma
  carga" não gastam nada por conta própria, mas também param em 0 FE; a tabela diz qual é qual.
- Uma tecla apertada sem módulo por trás faz o pote gorgolejar e diz "Nenhum Módulo de Telecinese instalado. Instale
  pelo menu do pote" (com a tecla). Um módulo instalado num pote sem carga diz "O pote está sem carga. Recarregue numa
  Base de Recarga."

## Telecinese

![Visto de trás e de lado, um pote ergue uma vaca numa linha luminosa, gira-a na sua frente e a arremessa](../../images/telekinesis.gif)

*Telecinese: **Habilidade** para agarrar, olhe para mover, **Atacar** para arremessar.*

O **Módulo de Telecinese** deixa a cabeça mover coisas para as quais não tem mãos. Fabrique com 4 Fragmentos de
Ametista (cantos), 3 Pérolas do Ender, 1 Lingote de Cobre (centro) e 1 Redstone (embaixo no meio).

Só funciona como **pote** sozinho (o Pote Compacto também, e num barco ou carrinho de mina). **Hospedado**, **piloto**
ou num **soquete**, a **Habilidade** é do hospedeiro, do mecha ou do soquete, e o que você segurava é solto.

- **Agarrar:** olhe para o alvo e aperte **Habilidade**. Alcança 16 blocos (config `telekinesisRange`). Enquanto nada
  está seguro, cantoneiras mostram o que você pegaria, até onde o servidor deixa você alcançar: verde-azuladas se dá
  para erguer, cinza se não. (As coisas de outra pessoa aparecem verde-azuladas mesmo sem a confiança dela; ao agarrar,
  o pote avisa.) 500 FE.
- **Segurar:** fica suspenso na frente do pote (um bloco seguro vira um **Bloco Erguido** até você soltar), longe o
  bastante para você ver tudo. Olhe para cima para subir, para baixo para descer. Coisas pesadas se atrasam e balançam
  atrás. Uma linha luminosa sai dos óculos; uma criatura segura brilha em verde-azulado e para de andar. 50 FE por tick
  (1.000 FE por segundo): um pote básico cheio segura por cerca de um minuto e meio.
- **Pousar:** aperte **Habilidade** de novo. Cai onde estiver.
- **Arremessar:** **Atacar** enquanto segura. Voa na direção em que você olha. Um bloco arremessado cai como bloco em
  queda e fere o que atingir, mais quanto maior a queda. 2.000 FE.
- **Também solta** quando você usa **Trocar** para ir ao corpo, quando a carga acaba (a linha enfraquece duas vezes e
  afrouxa), quando a coisa segura fica a mais de 24 blocos (a linha arrebenta), quando você tira o módulo, ou quando
  sobe num hospedeiro ou entra num mecha.

O que dá para erguer: qualquer criatura, um item no chão, um pote de cabeça pousado e qualquer bloco simples avulso até
a dureza da obsidiana (config `telekinesisMaxHardness`). O que não dá, e o que o pote diz:

| Tentou erguer | O pote diz |
|---|---|
| nada, ar ou um líquido | "Nada ao alcance para erguer. Olhe direto para o alvo." |
| um baú, uma fornalha, qualquer máquina | "Máquinas e baús não saem do lugar. Erga um bloco simples." |
| areia ou cascalho suspeito | "Isso é prova. Aqui jaz: pincele aqui mesmo." |
| rocha-matriz, qualquer coisa mais dura que obsidiana | "Duro demais para mexer. Escolha algo mais macio." |
| uma porta, uma flor alta, uma cama | "Desajeitado demais para erguer inteiro. Tente um bloco só." |
| um bloco que você não pode quebrar ali | "Você não pode mover isso aqui. Não é seu." |
| o Dragão do Ender, o Wither | "Importante demais para erguer. Procure algo menor." |
| um jogador no modo criativo ou espectador | "Esse aí não pode ser erguido. Tente uma criatura ou um bloco." |
| outro jogador, a cabeça pousada ou o corpo dele, o mecha dele, ou qualquer coisa que outro jogador esteja montando | "(nome) não confia em você. Peça: /headoffice trust add." |

Outro jogador, a cabeça, o corpo e o mecha dele (estacionado ou não) só podem ser erguidos depois que ele confiar em
você com `/headoffice trust add`, ou enquanto você estiver no time dele e ele estiver online. Qualquer coisa que outro
jogador esteja montando, um hospedeiro, um casco ou um cavalo, conta como dele enquanto ele estiver montado.
Um agarrão que falha lança a linha e a enrola de volta, com um chiado.

## Laser Lacrimal

![De lado, de perto: um pote chora um feixe verde e fino num porco a quatro blocos, que pisca em vermelho; duas vezes](../../images/laser.gif)

*O Laser Lacrimal, visto de lado. Aperte **Secundária** como pote.*

O **Laser Lacrimal** faz a cabeça chorar sob pressão. Fabrique com 1 Lente em cima de 2 Lágrimas de Ghast com um
Lingote de Cobre entre elas.

Como **pote**, aperte **Secundária**: dois feixes finos de lágrimas saem dos óculos e se encontram na primeira criatura
à sua frente a até 8 blocos, causando 4 de dano (2 corações), ignorando a armadura. O feixe para no primeiro bloco no
caminho: nada atrás de uma parede é ferido. Não incendeia nada. Cada disparo custa 1.500 FE, acertando ou não, e o
laser precisa de 1 segundo entre disparos.

- Abaixo de 1.500 FE: "Carga insuficiente para o laser. Recarregue numa Base de Recarga."
- Cedo demais: "O laser ainda está esfriando. Espere um segundo."
- **Hospedado**, **piloto** ou num **soquete**, a **Secundária** é do hospedeiro, do mecha ou do soquete.

## Rodinhas, e tombar o pote

![Um pote sobre quatro rodinhas vem em direção à câmera](../../images/wheels.gif)

*Rodinhas abaixadas: aperte **Rodinhas** com o módulo Rodinhas instalado e ande.*

![Um pote deitado de lado rola devagar pela grama](../../images/roll.gif)

*Sem rodinhas: **Rodinhas** tomba o pote e ele rola, bem devagar.*

![Um pote deitado de lado na grama, visto a dois blocos de distância e um pouco de cima, com a tampa virada para você; na tela, a frase "Você tomba o pote. Role, bem devagar. Aperte V de novo para se endireitar." acima das barras do pote](../../images/tipped_jar.png)

*Um pote sozinho tombado: **Rodinhas** tomba o pote e o endireita de novo.*

O módulo **Rodinhas** é o vale-transporte do pote. Fabrique com 2 Pepitas de Ferro sobre 2 Corantes Pretos com um
Lingote de Cobre entre eles.

- Como **pote**, aperte **Rodinhas**: "Rodinhas abaixadas". Quatro rodinhas descem sob o pote e você anda à metade da
  velocidade de caminhada, 10 FE por tick em movimento. Nada de pular sobre rodinhas. **Rodinhas** de novo: "Rodinhas
  recolhidas".
- Se a carga acabar com as rodinhas abaixadas, elas se recolhem e o pote avisa: "Rodinhas recolhidas. Carregue numa
  Base de Recarga; (sua tecla **Rodinhas**) rola."
- **Sem Rodinhas** (ou sem carga)? **Rodinhas** tomba o pote sozinho de lado: "Você tomba o pote. Role, bem devagar.
  Aperte (sua tecla **Rodinhas**) de novo para se endireitar." Você rola a cerca de um oitavo da velocidade de
  caminhada e vê o mundo de lado. Não custa nada. **Rodinhas** de novo: "De pé de novo".
- As rodinhas se recolhem e o pote se endireita quando você deixa a forma de **pote**. Com a cabeça no lugar,
  **Rodinhas** diz "Nada para dirigir a pé. Isso é para potes e mechas."; **conectado**, "Seu corpo tem pernas. Ande.";
  **hospedado** ou **piloto**: "Daqui de cima, não. Desça primeiro."; num soquete, "Conectado ao soquete. Agache com a
  tecla do menu do pote para sair."

## Hélice

A **Hélice** faz o pote voar. Fabrique com 4 Penas nos cantos, 2 Lingotes de Ferro, uma Lingote de Cobre no meio e um
Redstone embaixo.

Um pote sozinho não anda, mas com uma Hélice ele pode **Pular**. Aperte **Pular** duas vezes rápido para decolar e voe
como no criativo: **Pular** para subir, **Agachar** para descer. 25 FE por tick voando. No chão ele continua só dando
pulinhos.

## Todos os módulos de pote

<details><summary>Todos os 23 módulos de pote: receita, o que faz, custo</summary>

Todas as receitas são com formato, na bancada de trabalho. "Precisa de alguma carga" quer dizer que o módulo para em
0 FE, mas não gasta nada por conta própria.

| Módulo | O que faz | Receita |
| --- | --- | --- |
| **Molas Saltadoras**<br>**Tecla** andar | o pote vai pulando sempre que você anda, a 60% da velocidade<br>**Custo** 100 FE por pulo | Pistão em cima, Lingote de Ferro, Lingote de Cobre, Lingote de Ferro no meio, Bola de Slime embaixo |
| **Hélice**<br>**Tecla** **Pular** | voo (**Pular** duas vezes)<br>**Custo** 25 FE por tick voando | 4 Penas, 2 Lingotes de Ferro, Lingote de Cobre, Redstone |
| **Rodinhas**<br>**Tecla** **Rodinhas** | anda à metade da velocidade de caminhada<br>**Custo** 10 FE por tick em movimento | 2 Pepitas de Ferro, 2 Corantes Pretos, Lingote de Cobre |
| **Pernas de Aranha**<br>**Tecla** andar | anda a 80% da velocidade e sobe blocos inteiros<br>**Custo** precisa de alguma carga | 4 Linhas, 2 Lingotes de Aço Cirúrgico, Servo |
| **Ventosas**<br>**Tecla** andar, **Agachar** | ande contra uma parede para escalá-la; **Agachar** para ficar grudado; sem dano de queda enquanto estiver nela. Precisa de pernas, molas ou rodinhas para chegar à parede<br>**Custo** precisa de alguma carga | 2 Bolas de Slime, Lingote de Cobre, Lingote de Aço Cirúrgico |
| **Jato d'Água**<br>**Tecla** andar | nada 2,5 vezes mais rápido; vai pulando pelo fundo<br>**Custo** 50 FE por tick em movimento na água | Alga, 2 Fragmentos de Prismarinho, Lingote de Cobre, 2 Lingotes de Ferro, Redstone |
| **Braço Manipulador**<br>**Tecla** **Usar**, **Atacar** | como **pote**: minera (à metade da velocidade), coloca, usa itens e blocos, abre baús, negocia, luta (metade do dano), pega coisas<br>**Custo** 200 FE por ataque, bloco quebrado ou colocado | 3 Lingotes de Ferro, Redstone, Lingote de Cobre |
| **Módulo de Telecinese**<br>**Tecla** **Habilidade**, **Atacar** | agarra, segura, pousa e arremessa blocos, criaturas e itens<br>**Custo** 500 ao agarrar, 50 por tick segurando, 2.000 ao arremessar | 4 Fragmentos de Ametista, 3 Pérolas do Ender, Lingote de Cobre, Redstone |
| **Broca**<br>**Tecla** **Atacar** | minera seis vezes mais rápido do que um pote cavaria sem ela (o triplo do normal). Só funciona como **pote** com um **Braço Manipulador**<br>**Custo** nenhum | Diamante, Lingote de Ouro, 2 Lingotes de Ferro, Lingote de Cobre |
| **Blindagem**<br>**Tecla** - | +6 de armadura, +2 de resistência da armadura<br>**Custo** nenhum | 8 Lingotes de Ferro em volta de uma Lingote de Cobre |
| **Escudo Térmico**<br>**Tecla** - | fogo, lava e magma não ferem o pote, e ele para de queimar; mantém sua cabeça pousada fresca enquanto você está fora no corpo<br>**Custo** 100 FE por tick queimando ou na lava | 4 Pós de Blaze, 4 Cremes de Magma, Lingote de Cobre |
| **Lente Noturna**<br>**Tecla** - | Visão Noturna<br>**Custo** nenhum | Vidro, 2 Pepitas de Ouro, Lingote de Cobre, Cenoura Dourada |
| **Ímã**<br>**Tecla** - | puxa para o pote itens no chão a até 6 blocos; deixa um pote sem braço pegá-los<br>**Custo** nenhum | Redstone, Lápis-Lazúli, 3 Lingotes de Ferro, Lingote de Cobre |
| **Grade de Alto-falante**<br>**Tecla** chat | o que você diz no chat flutua sobre o seu pote por 5 segundos (até 60 letras), toda linha, inclusive as mesmas palavras duas vezes<br>**Custo** nenhum | 3 Barras de Ferro, 2 Fios de Neurocobre, Bloco Musical |
| **Reciclador de Soro**<br>**Tecla** - | a cabeça gasta metade do soro (1 mB a cada 24 segundos), seja você o pote, seja ela pousada enquanto você anda com o corpo<br>**Custo** precisa de alguma carga | 2 Vidros, Funil, 2 Fios de Neurocobre, Servo |
| **Tampa de Choque**<br>**Tecla** - | quem bater no pote corpo a corpo leva 3 de dano (1,5 coração) e é empurrado, com vidro ou sem vidro<br>**Custo** 500 FE por choque | 3 Para-raios, 2 Fios de Neurocobre, Bloco de Redstone |
| **Giroscópio Autonivelante**<br>**Tecla** - | sem repulsão; sem visão de cabeça para baixo depois de um corte malfeito<br>**Custo** nenhum | 4 Lingotes de Ouro em volta de uma Bússola |
| **Antena Central**<br>**Tecla** - | +50% de alcance da conexão neural, enquanto o pote tiver carga<br>**Custo** precisa de alguma carga | Para-raios, Fio de Neurocobre, 2 Lingotes de Aço Cirúrgico, Chip Sináptico |
| **Monitor de Sinais Vitais**<br>**Tecla** - | a vida do seu corpo no HUD ("CORPO 20/20") enquanto você é o pote<br>**Custo** nenhum | 2 Fios de Neurocobre, Fatia de Melancia Reluzente, 2 Lingotes de Aço Cirúrgico, Redstone |
| **Suporte de Chapéu**<br>**Tecla** - | o capacete no seu espaço de capacete fica em cima da tampa<br>**Custo** nenhum | Capacete de Couro entre 2 Lingotes de Aço Cirúrgico |
| **Coprocessador Cortical**<br>**Tecla** - | perdoa uma base lida errado por leitura no Sequenciador de DNA; como **piloto**, puxa sua mira para um hostil a até 24 blocos<br>**Custo** precisa de alguma carga | 2 Pepitas de Ouro, Chip Sináptico, 2 Redstones, Lente |
| **Laser Lacrimal**<br>**Tecla** **Secundária** | feixes gêmeos de lágrimas: 4 de dano (2 corações) na primeira criatura a até 8 blocos; para no primeiro bloco<br>**Custo** 1.500 FE por disparo, com 1 s de intervalo | Lente, 2 Lágrimas de Ghast, Lingote de Cobre |
| **Farol de Chamado do Corpo**<br>**Tecla** - | enquanto você é o pote, seu corpo parado anda até você (3 blocos por segundo) se estiver no mesmo mundo e com o chunk carregado; para diante de quedas de mais de 3 blocos, lava e fogo<br>**Custo** 10 FE por tick enquanto anda | Sino, 2 Lingotes de Cobre, Fio de Neurocobre |

</details>

---

← [Ligar as máquinas da base](power.md) · [Manual do jogador](README.md) · [Encolher uma cabeça ou restaurá-la](downsizing.md) →
