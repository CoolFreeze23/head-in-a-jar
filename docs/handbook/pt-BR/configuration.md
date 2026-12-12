[Head in a Jar](../../../README.pt-BR.md)  /  [Manual do jogador](README.md)  ·  [English](../en/configuration.md)

# Configuração

Consulte os arquivos, os valores padrão e os limites de cada opção.

[Valores do servidor](#valores-do-servidor) · [Valores do cliente](#valores-do-cliente)

Os valores do servidor são por mundo, em `serverconfig/headinajar-server.toml` dentro da pasta do mundo. Os valores do
cliente ficam em `config/headinajar-client.toml` e, desde a 0.8.4, também numa tela própria: o botão **Configuração** do
Head in a Jar na lista de mods, com cada opção nomeada e explicada em português ou inglês. Os valores do servidor não
estão nela.

## Valores do servidor

| Chave | Padrão | Faixa | O que muda |
|---|---|---|---|
| `jar.maxCharge` | 100000 | 1.000 a 10.000.000 | FE que um pote básico ou Compacto guarda. Um pote Reforçado guarda 2,5 vezes isso, um pote Executivo 5 vezes. A taxa do Entregador é um quinto disso. |
| `jar.idleDrain` | 2 | 0 a 10.000 | FE por tick que um pote gasta para manter a cabeça viva enquanto você é o pote. 0 desliga. |
| `jar.telekinesisRange` | 16 | 4 a 64 | O alcance da Telecinese, em blocos. O que está seguro se solta 8 blocos além disso. |
| `jar.telekinesisMaxHardness` | 50.0 | 0 a 1.000 | O bloco mais duro que a Telecinese consegue erguer (obsidiana é 50). |
| `booth.energyPerOp` | 40000 | 0 a 1.000.000 | FE que uma separação custa. A cadeira não começa até o buffer dela ter tudo isso. |
| `booth.botchEnabled` | true | true / false | Uma lâmina gasta pode estragar o corte e deixar a sua visão de cabeça para baixo por 30 segundos. |
| `link.goggleRanges` | 48, 160, 640 | números inteiros acima de 0 | Alcance da conexão em blocos dos Óculos Retransmissores Mk I, II e III. |
| `link.portalRule` | block | block / break | Um corpo conectado sem a cabeça num portal: `block` o impede ("Seu corpo não pode deixar a cabeça para trás. Leve-a numa Bolsa de Cabeça."), `break` deixa passar e a conexão cai. Carregando a sua cabeça, ou com um Par Emaranhado, você passa de qualquer jeito. |
| `link.allowManualUnlink` | true | true / false | Se **Trocar** pode tirar você do corpo com qualquer sinal. Desligado: "Este servidor não deixa trocar. Volte a pé até sua cabeça." |
| `life.linkLossInventory` | corpse | corpse / keep / vanilla | Quando um corpo conectado morre: `corpse` deixa as suas coisas no cadáver, `keep` as deixa com você, `vanilla` as derruba. |
| `life.salineDrainSeconds` | 12 | 1 a 3.600 | Segundos por mB de Soro Craniano que uma cabeça gasta solta no mundo. Cabeças no Berço e carregadas não gastam nada. Um Reciclador de Soro dobra isso. |
| `life.protectOfflineBodies` | true | true / false | Corpos parados, cadáveres e cabeças colocadas de jogadores offline não podem ser feridos. |
| `genetics.pvpTurrets` | false | true / false | Pedestais de Torreta podem atirar em jogadores que não são do time do dono. Desligado, os tiros e explosões passam por cima dos jogadores. |
| `genetics.keepGenesOnDeath` | true | true / false | Genes emendados ficam no seu corpo quando você morre e renasce. |
| `genetics.phaseThroughWalls` | true | true / false | O gene Atravessar pode avançar através de paredes. Desligado: "Este servidor faz questão das paredes." |
| `genetics.bulldozeBreaksBlocks` | true | true / false | O gene Trator quebra as folhas, plantações, flores e teias em que esbarra. Desligado: só empurra. |
| `genetics.specimenPrinting` | true | true / false | O espaço de Molde da Impressora de Corpos imprime hospedeiros a partir de Frações de DNA. Desligado, o espaço fica bloqueado: "A impressão de espécimes não tem licença neste servidor." |
| `saw.allowBabies` | false | true / false | Filhotes podem ser serrados (como antes da 0.6.0). Desligado: "Trabalho infantil é contra a política da empresa. Volte quando crescer." |
| `staff.morale` | true | true / false | A moral varia com o pagamento. Desligado: nunca varia e toda cabeça aparece como Satisfeito; os salários continuam sendo cobrados. |
| `staff.complaints` | true | true / false | Cabeças Desmotivadas nos pedestais reclamam acima dos potes a cada dois minutos. Desligado: emburram em silêncio. |
| `heads.deskJobs` | true | true / false | Cabeças alimentadas nos pedestais fazem o seu trabalho de escritório. Desligado: cargos, sinetas e almoço continuam, o trabalho de escritório para. |
| `heads.lookouts` | true | true / false | Uma cabeça sem ataque vai num Pedestal de Torreta como Vigia. Desligado: "Essa cabeça (Porco) não tem com que atirar." |
| `heads.wardenDarkness` | true | true / false | Uma cabeça de Warden em Queixa Formal dá Escuridão a todo jogador a até 16 blocos quando grita. |
| `heads.livingLibrary` | true | true / false | Cabeças colocadas e de estação dão uma amostra por dia a uma ferramenta ou a um Pote de Sanguessugas. Desligado: ferramentas não fazem nada nas cabeças. |
| `bodies.treadmillOutput` | 100 | 0 a 1.000 | O que uma Esteira de Bem-Estar Corporativo produz, em porcentagem do ritmo do corpo dela. |
| `staff.enabled` | true | true / false | Funcionários vivos podem ser contratados. Desligado: o Crachá recusa ("Contratações não são permitidas neste servidor."), os Relógios de Ponto só marcam a hora, e todo cérebro de funcionário fica desligado. |
| `staff.hireHostiles` | true | true / false | Criaturas hostis podem ser contratadas com metade da vida. Desligado: "A Matriz não contrata hostis neste servidor." |
| `staff.maxPerPlayer` | 24 | 0 a 1.000 | Máximo de funcionários vivos que um jogador pode empregar. |
| `staff.maxPerClock` | 8 | 1 a 64 | Máximo de funcionários no Quadro de Pessoal de um Relógio de Ponto. |
| `staff.thinkTicks` | 10 | 5 a 40 | Ticks entre um pensamento e outro de um funcionário. Mais alto é mais barato e mais lento. |
| `staff.clockSpacing` | 8 | 1 a 64 | Blocos exigidos entre dois Relógios de Ponto, na horizontal. |
| `staff.siteRadius` | 16 | 8 a 16 | Até onde um local se estende a partir do relógio, na horizontal (8 para cima e 8 para baixo). |
| `staff.detailSize` | 6 | 0 a 16 | Máximo de funcionários na equipe de um jogador. |
| `staff.detailShuttle` | true | true / false | Uma equipe deixada longe de casa pega o transporte da empresa de volta ao relógio. Desligado: fica onde foi deixada, em Parar. |
| `staff.secondment` | true | true / false | Uma Coleira de Destacamento pode ser colocada e uma cabeça no pote encaixada nela. Desligado: a coleira recusa, e as cabeças já encaixadas ficam aguardando onde estão. |
| `staff.promotion` | true | true / false | Um Líder de Equipe seu pode ser promovido ao Conselho. Desligado: "Promoções estão congeladas neste servidor."; avaliações e cargos continuam. |
| `staff.promotedArrayCap` | 3 | 0 a 9 | Cabeças promovidas por Matriz Cerebral que rendem a taxa de promovida; as demais rendem a taxa normal da espécie. |
| `staff.promotedArrayBonus` | 150 | 100 a 300 | Quanto uma cabeça promovida rende numa Matriz Cerebral, em porcentagem da taxa da espécie. |
| `staff.strikes` | true | true / false | Locais negligenciados entram em greve ao amanhecer (nunca na primeira semana do mundo). Desligado: sem greves. |
| `staff.boardUnionises` | true | true / false | Uma moção "formar um sindicato" aprovada de verdade faz cruzar os braços um local perto da Matriz que já cumpre o critério de greve. Desligado: a moção é só palavras. |
| `staff.automationMorale` | true | true / false | Com o Vanilla Backport: funcionários e cabeças a até 8 blocos de um golem de cobre selvagem que moveu coisas perdem 2 de moral ao amanhecer, 4 no máximo. Desligado: ninguém perde moral; a linha do Quadro de Pessoal e o Estudo de Tempos e Movimentos continuam. |
| `combat.lanceUnseatsHosts` | true | true / false | Um golpe de lança que desmonta (uma lança em carga, ou qualquer arma em `#minecraft:spears` que derruba quem está montado) tira um pote do corpo hospedeiro, do Rover ou do Andador Aranha. Desligado: hospedeiros seguram, como mechas, Soquetes Neurais e a Cápsula de Passageiro. |
| `bodies.headlessChicken` | true | true / false | Uma galinha hospedeira que ninguém monta corre em círculos em volta de onde foi cortada. Desligado: fica parada como qualquer hospedeiro. |



## Valores do cliente

| Chave | Padrão | Faixa | O que muda |
|---|---|---|---|
| `photosensitive` | false | true / false | Sem flashes, rasgos ou rajadas de estática no HUD da conexão; os efeitos de sinal aparecem como texto. A troca é um esmaecimento simples. Também desliga todo movimento de câmera causado pelos efeitos do mod e mantém pequeno o resto do movimento do mod. |
| `staticIntensity` | 100 | 0 a 100 | A intensidade da estática e das linhas de varredura da conexão, em porcentagem. |
| `handshake` | true | true / false | Toca o Aperto de Mão Neural ao subir num hospedeiro pela primeira vez. Desligado: 5% de sincronia fixos. |
| `doloresVoice` | true | true / false | A DOLORES fala as falas dela em voz alta. Desligado: as falas aparecem só como texto. |
| `screenShake` | 100 | 0 a 100 | Quanto os efeitos do mod podem mexer a câmera (tremor, trancos, puxões no campo de visão), em porcentagem. Também reduz, até não menos que cerca de um terço, o quanto se mexem os corpos, os potes e as ferramentas na mão. |
| `memos` | true | true / false | Os memorandos da DOLORES: uma linha no chat com um bipe, na primeira vez que algo novo acontece. Desligado: nenhum aparece, e os perdidos não são enviados de novo. |
| `hudNumbers` | false | true / false | Mantém os números ao lado das barras do pote sempre à vista. Desligado: aparecem enquanto uma barra está abaixo de um quarto, enquanto você segura **Agachar** e por três segundos após uma mudança. |
| `lanyards` | true | true / false | O crachá de funcionário nas cabeças e estações que trabalham para alguém. Desligado: nenhum crachá é desenhado para você. |
| `staffChalk` | true | true / false | As linhas de giz da Prancheta em volta das paradas e áreas marcadas enquanto você segura uma. |
| `staffNameplates` | true | true / false | O nome dado a um funcionário acima dele quando você olha para ele de perto. Desligado: sem nomes (as linhas de parada continuam aparecendo). |
| `geneQuirks` | true | true / false | Ouvir as manias de gene de outros jogadores e hospedeiros (os mugidos, grunhidos, coaxos, espirros e soluços). Desligado: só as suas. |
| `hostFit.nautilus` | SHELL | SHELL / MOUTH | Como o seu pote é encaixado num náutilo hospedeiro: o Suporte de Concha no topo ou o Suporte de Boca na abertura da concha (veja [Pescoços de Vigia e Suportes de Concha](hosts.md#pescoços-de-vigia-e-suportes-de-concha)). Só a aparência, e só para você. |
| `hostFit.zombie_nautilus` | SHELL | SHELL / MOUTH | O mesmo, para o náutilo zumbi. |

---

← [Consultar um comando](commands.md) · [Manual do jogador](README.md) · [Escolher mods opcionais](integrations.md) →
