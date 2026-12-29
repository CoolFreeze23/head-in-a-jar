[Head in a Jar](../../../README.pt-BR.md)  /  [Manual do jogador](README.md)  ·  [English](../en/commands.md)

# Comandos

Veja quem pode executar cada comando e o que ele altera.

A maioria dos comandos começa com `/headoffice`. Use `/headoffice status` para localizar a cabeça e o corpo. Os comandos marcados como **operadores** exigem nível de permissão 2 ou superior.

## Todos os comandos

| Comando | Quem | O que faz |
|---|---|---|
| `/headoffice trust add <players>` | qualquer um | Permite que esses jogadores abram o seu cadáver, mexam na sua cabeça e no seu corpo, ergam com Telecinese você, o seu mecha e o que você estiver montando, e recarreguem o seu pote. "%s agora pode mexer na sua cabeça e no seu corpo", ou "%s já é de confiança" |
| `/headoffice trust remove <players>` | qualquer um | Desfaz isso. "%s não é mais de confiança", ou "%s não estava na sua lista de confiança" |
| `/headoffice trust list` | qualquer um | "Confiáveis: ..." |
| `/headoffice courier quote` | qualquer um | Consulte o prazo e a taxa de graça. Depois do pedido, confira o tempo restante ou o motivo da espera. |
| `/headoffice courier` | qualquer um, como pote ou num soquete | [Chame o Entregador](life-support.md#o-entregador) para buscar seu corpo ou cadáver. A taxa é de até um quinto da carga de um pote básico (20.000 FE por padrão). Funciona até com 0 FE. Repetir o comando consulta a entrega sem cobrar de novo. |
| `/headoffice status` | qualquer um | Mostra sua forma, o sinal, a carga e a dimensão e as coordenadas de cada metade. Confira se a cabeça está no chão, no Berço ou com você e se o corpo ainda está de pé. |
| `/headoffice status <player>` | operadores | O mesmo para outro jogador. |
| `/headoffice separate <player>` | operadores | Tira a cabeça do jogador na hora, com um **Pote de Suporte Vital**, **Óculos Retransmissores Mk I** e **Câmera de Colar** novos. Sem cadeira, soro ou energia. |
| `/headoffice restore <player>` | operadores | Põe a cabeça do jogador de volta no corpo (o corpo precisa estar carregado). |
| `/headoffice downsize <player>` | operadores | Enxuga na hora a própria cabeça do jogador, onde ela estiver, como o Tanque de Enxugamento faria: os dois espaços de módulo de um Pote Reduzido, e qualquer módulo além deles devolvido. Uma cabeça já enxugada, ou num pote Reforçado ou Executivo: "Nada mudou para Steve". |
| `/headoffice rehydrate <player>` | operadores | Devolve na hora a cabeça enxugada do jogador ao tamanho original, com três espaços de módulo. Uma cabeça em tamanho original: "Nada mudou para Steve". |
| `/headoffice staff list [player]` | operadores | Lista a matrícula, o nome, a espécie, o local, a tarefa e a situação de cada funcionário. Depois mostra quanto tempo de processamento a equipe consome no servidor. |
| `/headoffice staff recall <player>` | operadores | Chama de volta aos Relógios de Ponto os funcionários do jogador que estão em áreas carregadas. Eles devolvem os Cartões de Tarefa pessoais se o quadro os aceitar e usam o transporte da empresa em viagens longas. Quem está de aviso prévio, em trânsito ou sem relógio fica de fora. |
| `/headoffice staff pause` | operadores | Para todos os funcionários onde estiverem. Repita o comando para retomar o trabalho. O mundo salva o estado da pausa. |
| `/headoffice restoregravity <target>` | operadores | Restaura a gravidade de uma entidade que ficou flutuando após o uso de Telecinese. Confira o alvo antes. O comando restaura a gravidade independentemente do que a desativou. |
| `/headinajar_handbook <entry>` | qualquer jogador com Patchouli | Abre uma [página do manual](book.md#qual-edição-eu-tenho) no seu jogo, assim como o link nos memorandos da DOLORES. |

---

← [Ver o próximo progresso](advancements.md) · [Manual do jogador](README.md) · [Configurar o mundo ou o cliente](configuration.md) →
