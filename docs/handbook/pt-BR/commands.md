[Head in a Jar](../../../README.pt-BR.md)  /  [Manual do jogador](README.md)  ·  [English](../en/commands.md)

# Comandos

Veja quem pode executar cada comando e o que ele altera.

Tudo fica em `/headoffice`.

## Todos os comandos

| Comando | Quem | O que faz |
|---|---|---|
| `/headoffice trust add <players>` | qualquer um | Permite que esses jogadores abram o seu cadáver, mexam na sua cabeça e no seu corpo, ergam com Telecinese você, o seu mecha e o que você estiver montando, e recarreguem o seu pote. "%s agora pode mexer na sua cabeça e no seu corpo", ou "%s já é de confiança" |
| `/headoffice trust remove <players>` | qualquer um | Desfaz isso. "%s não é mais de confiança", ou "%s não estava na sua lista de confiança" |
| `/headoffice trust list` | qualquer um | "Confiáveis: ..." |
| `/headoffice courier quote` | qualquer um | Consulte o prazo e a taxa de graça. Depois do pedido, confira o tempo restante ou o motivo da espera. |
| `/headoffice courier` | qualquer um, como pote ou num soquete | [Chame o Entregador](life-support.md#o-entregador) para buscar seu corpo ou cadáver. A taxa é de até um quinto da carga de um pote básico (20.000 FE por padrão). Funciona até com 0 FE. Repetir o comando consulta a entrega sem cobrar de novo. |
| `/headoffice status` | qualquer um | A sua forma, a força da conexão, onde estão a sua cabeça e o seu corpo (no chão, num Berço, carregada; de pé ou cadáver), com dimensão e coordenadas, e a sua carga, no seu idioma. |
| `/headoffice status <player>` | operadores | O mesmo para outro jogador. |
| `/headoffice separate <player>` | operadores | Tira a cabeça do jogador na hora, com um **Pote de Suporte Vital**, **Óculos Retransmissores Mk I** e **Câmera de Colar** novos. Sem cadeira, soro ou energia. |
| `/headoffice restore <player>` | operadores | Põe a cabeça do jogador de volta no corpo (o corpo precisa estar carregado). |
| `/headoffice downsize <player>` | operadores | Enxuga na hora a própria cabeça do jogador, onde ela estiver, como o Tanque de Enxugamento faria: os dois espaços de módulo de um Pote Reduzido, e qualquer módulo além deles devolvido. Uma cabeça já enxugada, ou num pote Reforçado ou Executivo: "Nada mudou para Steve". |
| `/headoffice rehydrate <player>` | operadores | Devolve na hora a cabeça enxugada do jogador ao tamanho original, com três espaços de módulo. Uma cabeça em tamanho original: "Nada mudou para Steve". |
| `/headoffice staff list [player]` | operadores | Uma linha por funcionário (número, nome, espécie, local, tarefa, situação), e quanto o pensamento dos funcionários custa ao servidor. |
| `/headoffice staff recall <player>` | operadores | Todo funcionário desse jogador devolve o cartão ao quadro e volta ao seu relógio (pelo transporte da empresa, se estiver longe). |
| `/headoffice staff pause` | operadores | Todo funcionário para onde está: "Todos os funcionários estão em pausa obrigatória." De novo: "De volta ao trabalho." Guardado com o mundo. |

---

← [Encontrar a próxima conquista](advancements.md) · [Manual do jogador](README.md) · [Configurar o mundo ou o cliente](configuration.md) →
