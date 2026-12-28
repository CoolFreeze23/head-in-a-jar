// Bilingual handbook and gameplay archive. Media keys match the files under m/.
const catalog = {
  "departments": [
    {
      "name": {
        "en": "Life in a jar",
        "pt": "A vida num pote"
      },
      "ids": [
        "separation-chair",
        "living-headless",
        "jars-and-gear",
        "jar-modules",
        "downsizing"
      ]
    },
    {
      "name": {
        "en": "Hosts & mecha",
        "pt": "Hospedeiros e mechas"
      },
      "ids": [
        "hostile-takeover",
        "host-fittings",
        "utility-shells",
        "mecha-division",
        "mecha-frames"
      ]
    },
    {
      "name": {
        "en": "The workforce",
        "pt": "A equipe"
      },
      "ids": [
        "workforce",
        "personnel",
        "promotions",
        "secondment",
        "workplace-policy"
      ]
    },
    {
      "name": {
        "en": "Genetics & discovery",
        "pt": "Genética e descobertas"
      },
      "ids": [
        "closed-branches",
        "genetics",
        "sniffers",
        "heritage",
        "supplier"
      ]
    },
    {
      "name": {
        "en": "Machines & automation",
        "pt": "Máquinas e automação"
      },
      "ids": [
        "facilities",
        "board-of-directors",
        "copper-workforce",
        "union-and-retirement"
      ]
    },
    {
      "name": {
        "en": "Airship division",
        "pt": "Divisão de dirigíveis"
      },
      "ids": [
        "company-airship",
        "air-freight",
        "graduate-scheme",
        "happiness"
      ]
    }
  ],
  "topics": [
    {
      "id": "closed-branches",
      "version": "0.8.5",
      "title": {
        "en": "Closed branches",
        "pt": "Filiais fechadas"
      },
      "lede": {
        "en": "Look for an amber jar above the counter. The Field Office and Returns Kiosk still have supplies. DORIS is still answering calls.",
        "pt": "Procure o pote âmbar acima do balcão. A Filial e o Quiosque de Devoluções ainda têm suprimentos. A DORIS ainda atende às chamadas."
      },
      "facts": [
        {
          "en": "Explore fields and woods in new Overworld terrain with structures enabled. A master cartographer can sell you a map for eight emeralds and a compass.",
          "pt": "Explore campos e matas em áreas novas da Superfície com estruturas ativadas. Um cartógrafo mestre pode vender um mapa por oito esmeraldas e uma bússola."
        },
        {
          "en": "Check the barrel for four amethyst shards at a Field Office or two slimeballs at a Returns Kiosk. You can build the chair without visiting either.",
          "pt": "Abra o barril para encontrar quatro fragmentos de ametista na Filial ou duas bolas de slime no Quiosque de Devoluções. Você pode montar a cadeira sem visitar nenhum deles."
        },
        {
          "en": "Press the stone button for a Personnel Record. At the office, press again for a second call. Brush the gravel for an Old Branch Standard to help you track down the other files.",
          "pt": "Aperte o botão de pedra para ouvir uma Ficha Funcional. Na Filial, aperte de novo para a segunda ligação. Escove o cascalho para achar o estandarte antigo e facilitar a busca pelas outras fichas."
        }
      ],
      "memo": {
        "en": "The branch closed on Friday. Your request will be processed the following Monday. No year was specified.",
        "pt": "A filial fechou na sexta. Seu pedido será processado na segunda seguinte. O ano não foi especificado."
      },
      "media": [
        "field_office",
        "returns_kiosk"
      ],
      "optional": false
    },
    {
      "id": "separation-chair",
      "title": {
        "en": "The Separation Chair",
        "pt": "A Cadeira de Separação"
      },
      "lede": {
        "en": "Sit down, sign Form 27-B and hold still for twelve seconds. DOLORES staffs the chair, and she is very professional about it.",
        "pt": "Sente, assine o Formulário 27-B e fique parado por doze segundos. Quem opera a cadeira é a DOLORES, e ela leva o trabalho muito a sério."
      },
      "memo": {
        "key": "dolores.headinajar.jar",
        "speaker": {
          "en": "DOLORES",
          "pt": "DOLORES"
        },
        "en": "Your head is now in a jar. Congratulations on your promotion.",
        "pt": "Sua cabeça agora está num pote. Parabéns pela promoção."
      },
      "media": [
        "chair",
        "operation",
        "botch",
        "memo",
        "handbook"
      ],
      "facts": [
        {
          "en": "Collect Surgical Steel to unlock the chair. At a crafting table, show all recipes and search 27-B. Clear the search before looking up the Excision Head or Booth Console.",
          "pt": "Pegue o Aço Cirúrgico para liberar a cadeira. Na bancada, mostre todas as receitas e busque 27-B. Limpe a busca antes de procurar o Cabeçote de Excisão ou o Console da Cabine."
        },
        {
          "en": "Bring one jar, a pair of Relay Goggles, a Collar Cam, four bottles of Cranial Saline and 40,000 FE.",
          "pt": "Traga um pote, um par de Óculos Retransmissores, uma Câmera de Colar, quatro frascos de Soro Craniano e 40.000 FE."
        },
        {
          "en": "Everyone nearby gets to watch: barrier, pleasant gas, scan, blade, claw, jar.",
          "pt": "Quem estiver por perto assiste a tudo: barreira, gás agradável, escaneamento, lâmina, garra, pote."
        },
        {
          "en": "Changed your mind? Sneak in the first five seconds. After that, the restraints hold.",
          "pt": "Mudou de ideia? Agache nos primeiros cinco segundos. Depois disso, as amarras não soltam mais."
        },
        {
          "en": "A worn blade can botch the cut, which leaves you upside down for 30 seconds and your Collar Cam crooked. Fit a Replacement Blade.",
          "pt": "Uma lâmina gasta pode errar o corte: você fica de cabeça para baixo por 30 segundos e com a Câmera de Colar torta. Instale uma Lâmina de Reposição."
        },
        {
          "en": "DOLORES speaks her lines aloud, in English or Brazilian Portuguese, and sends you a memo the first time anything new happens.",
          "pt": "A DOLORES diz as falas em voz alta, em inglês ou português do Brasil, e manda um memorando na primeira vez que acontece algo novo."
        },
        {
          "en": "Every new hire is handed the Employee Handbook: ten chapters, the company's forms, and a Patchouli edition if you have it.",
          "pt": "Todo novo contratado ganha o Manual do Funcionário: dez capítulos, os formulários da empresa e uma edição Patchouli, se você tiver o mod."
        },
        {
          "en": "A Suture Kit is optional. If your body dies, the kit saves the jar when you reattach.",
          "pt": "O Kit de Sutura é opcional. Se o corpo morrer, o kit salva o pote ao recolocar a cabeça."
        }
      ]
    },
    {
      "id": "living-headless",
      "title": {
        "en": "Living with your head off",
        "pt": "Vivendo sem a cabeça"
      },
      "lede": {
        "en": "Your headless body walks about on a wireless neuro-link, and you see through the Collar Cam on its neck. Your head waits in its jar drinking saline, unless you take it with you.",
        "pt": "Seu corpo sem cabeça anda por aí numa neuroconexão sem fio, e você enxerga pela Câmera de Colar no pescoço dele. A cabeça fica no pote bebendo soro, a não ser que você a leve junto."
      },
      "memo": {
        "key": "message.headinajar.body.hr_card",
        "speaker": {
          "en": "Head Office",
          "pt": "Sede"
        },
        "en": "Your body has died. HR has sent a card.",
        "pt": "Seu corpo faleceu. O RH mandou um cartão."
      },
      "media": [
        "carry_hug",
        "commute_bystander",
        "body_waiting",
        "corpse",
        "body_printer"
      ],
      "facts": [
        {
          "en": "The link weakens with distance. Relay Goggles Mk I reach 48 blocks, Quantum Goggles the whole dimension, and Relay Masts carry it further.",
          "pt": "A conexão enfraquece com a distância. Os Óculos Retransmissores Mk I alcançam 48 blocos, os Óculos Quânticos a dimensão inteira, e Mastros Retransmissores levam mais longe."
        },
        {
          "en": "Swap between body and head whenever you like. A body left alone stands to attention for a while, fidgets, then sits down cross-legged.",
          "pt": "Troque entre corpo e cabeça quando quiser. Deixado sozinho, o corpo fica em posição de sentido, se mexe um pouco e depois senta de pernas cruzadas."
        },
        {
          "en": "Carry your head in a Head Satchel, hugged in front or slung on your back. The link is perfect and it drinks no saline.",
          "pt": "Carregue a cabeça numa Bolsa de Cabeça, abraçada na frente ou nas costas. A conexão fica perfeita e ela não gasta soro."
        },
        {
          "en": "Saline, glass and charge each run out in their own way. A Life Support Cradle keeps a docked head topped up.",
          "pt": "Soro, vidro e carga acabam cada um do seu jeito. Um Berço de Suporte Vital mantém abastecida uma cabeça acoplada."
        },
        {
          "en": "If your linked body dies, it stays where it fell with your things on it, and you wake up in your jar. Book the Courier and the body is back in 30 seconds, from anywhere.",
          "pt": "Se o corpo conectado morrer, ele fica onde caiu, com as suas coisas, e você acorda no pote. Chame o Entregador e o corpo volta em 30 segundos, de onde estiver."
        },
        {
          "en": "A Suture Kit puts your head back on. Lost the body for good? The Body Printer prints a new one, a little damp.",
          "pt": "Um Kit de Sutura põe a cabeça de volta. Perdeu o corpo de vez? A Impressora de Corpos imprime outro, ainda meio úmido."
        },
        {
          "en": "Select the Head Satchel and sneak-use it to set your jar down. Switching while carrying it looks for an open space beside your body.",
          "pt": "Selecione a Bolsa de Cabeça e use-a agachado para pôr o pote no chão. Ao trocar de controle com o pote na bolsa, o jogo procura um espaço livre ao lado do corpo."
        }
      ]
    },
    {
      "id": "jars-and-gear",
      "title": {
        "en": "Jars and telepresence gear",
        "pt": "Potes e equipamento de telepresença"
      },
      "lede": {
        "en": "Choose from four standard jars. The Downsizing Tank issues a fifth if you’re short on headroom. Your goggles and Collar Cam decide how far apart you can work.",
        "pt": "Escolha entre quatro potes de catálogo. O Tanque de Redução fornece um quinto se faltar espaço. Os óculos e a câmera de colar determinam a distância entre você e seu corpo."
      },
      "memo": {
        "key": "dolores.headinajar.refuse.collar",
        "speaker": {
          "en": "DOLORES",
          "pt": "DOLORES"
        },
        "en": "Collar Cam required. Your neck needs a hat.",
        "pt": "Câmera de Colarinho necessária. Seu pescoço precisa de um chapéu."
      },
      "media": [
        "jars",
        "jar_levels",
        "hud"
      ],
      "facts": [
        {
          "en": "Life Support and Compact Jars: 3 module slots, 100 kFE, 1,000 mB of saline, 10 points of glass.",
          "pt": "Pote de Suporte Vital e Pote Compacto: 3 encaixes de módulo, 100 kFE, 1.000 mB de soro, 10 pontos de vidro."
        },
        {
          "en": "The Reduced Jar has two slots, 100 kFE, 600 mB of saline and six points of glass.",
          "pt": "O Pote Reduzido tem dois encaixes, 100 kFE, 600 mB de soro e seis pontos de vidro."
        },
        {
          "en": "The Reinforced Jar has 5 slots, 250 kFE, 1,500 mB and 20 glass. The Executive has 7 slots, 500 kFE, 2,000 mB and 30 glass. Both are fire-proof.",
          "pt": "O Pote Reforçado tem 5 encaixes, 250 kFE, 1.500 mB e 20 de vidro. O Executivo tem 7 encaixes, 500 kFE, 2.000 mB e 30 de vidro. Os dois são à prova de fogo."
        },
        {
          "en": "Relay Goggles Mk I, II and III reach 48, 160 and 640 blocks. Quantum Goggles reach the whole dimension.",
          "pt": "Os Óculos Retransmissores Mk I, II e III alcançam 48, 160 e 640 blocos. Os Óculos Quânticos, a dimensão inteira."
        },
        {
          "en": "A Collar Cam takes four of its nine upgrades at once, anything from a Periscope Stalk to a Zoom Optic.",
          "pt": "Uma Câmera de Colar aceita quatro das nove melhorias ao mesmo tempo, da Haste de Periscópio à Óptica de Zoom."
        },
        {
          "en": "An Entangled Pair carries the link into other dimensions, and a headless body through portals.",
          "pt": "Um Par Emaranhado leva a conexão para outras dimensões, e um corpo sem cabeça através de portais."
        },
        {
          "en": "The EMP Grenade drops linked bodies back into their heads and halves every jar's charge nearby.",
          "pt": "A Granada de PEM devolve corpos conectados às suas cabeças e corta pela metade a carga dos potes por perto."
        }
      ]
    },
    {
      "id": "facilities",
      "title": {
        "en": "Power and life-support blocks",
        "pt": "Blocos de energia e de suporte vital"
      },
      "lede": {
        "en": "The company runs on FE, and its favourite fuel is meat. Every machine moves while it works and has a lamp, so you can tell how it's getting on from across the yard.",
        "pt": "A empresa funciona com FE, e o combustível preferido dela é carne. Toda máquina se mexe enquanto trabalha e tem uma lâmpada, para você ver de longe como ela está indo."
      },
      "memo": {
        "key": "placard.headinajar.0",
        "speaker": {
          "en": "Safety Placard",
          "pt": "Placa de Segurança"
        },
        "en": "HEADS MUST BE SECURED AT ALL TIMES",
        "pt": "CABEÇAS DEVEM FICAR PRESAS SEMPRE"
      },
      "media": [
        "safety_placard",
        "galvanic_pile",
        "charging_dock",
        "tesla_node",
        "life_support_cradle"
      ],
      "facts": [
        {
          "en": "The Galvanic Pile eats rotten flesh, 4,000 FE a piece, and powers whatever machine is touching it.",
          "pt": "A Pilha Galvânica come carne podre, 4.000 FE por pedaço, e alimenta a máquina que estiver encostada nela."
        },
        {
          "en": "The Leyden Jar stores 250,000 FE. Two linked Tesla Nodes throw power 16 blocks along a crackling arc.",
          "pt": "A Garrafa de Leyden guarda 250.000 FE. Dois Nós de Tesla ligados jogam energia a 16 blocos num arco crepitante."
        },
        {
          "en": "The Charging Dock and the Life Support Cradle keep jars and heads charged, topped up and mended.",
          "pt": "A Base de Recarga e o Berço de Suporte Vital mantêm potes e cabeças carregados, abastecidos e consertados."
        },
        {
          "en": "Relay Masts carry your link 96 blocks (Mk II 192). A Signal Jammer cuts other people's to 30%.",
          "pt": "Mastros Retransmissores levam sua conexão a 96 blocos (Mk II, 192). Um Bloqueador de Sinal corta a dos outros para 30%."
        },
        {
          "en": "The Saline Mixer is a soda fountain for Cranial Saline, by the bottle or the bucket.",
          "pt": "O Misturador de Soro é a chopeira do Soro Craniano: sai em frasco ou em balde."
        },
        {
          "en": "Pick one of 27 Safety Placard notices in your game’s language, or 30 with Vanilla Backport.",
          "pt": "Escolha entre 27 avisos na Placa de Segurança no idioma do jogo, ou 30 com o Vanilla Backport."
        }
      ]
    },
    {
      "id": "jar-modules",
      "title": {
        "en": "Jar modules",
        "pt": "Módulos de pote"
      },
      "lede": {
        "en": "A head in a jar is a head. Modules are how Noggin & Sons makes it an employee again: up to seven per jar, one of each kind, fitted from the Jar menu.",
        "pt": "Uma cabeça num pote é só uma cabeça. Os módulos são como a Noggin & Sons faz dela um colaborador de novo: até sete por pote, um de cada tipo, instalados pelo Menu do pote."
      },
      "memo": {
        "key": "refusal.headinajar.jar.no_arm.attack",
        "speaker": {
          "en": "A jar, with a tap on the glass",
          "pt": "Um pote, com um toque no vidro"
        },
        "placeholders_filled": true,
        "en": "Glaring is not an attack. Fit a Manipulator Arm.",
        "pt": "Encarar não é atacar. Instale um Braço Manipulador."
      },
      "media": [
        "wheels",
        "telekinesis",
        "laser",
        "roll"
      ],
      "facts": [
        {
          "en": "The Telekinesis Module grabs creatures, items and plain blocks from 16 blocks off. Swing them about, then throw them.",
          "pt": "O Módulo de Telecinese agarra criaturas, itens e blocos simples a até 16 blocos. Dá para balançar e depois arremessar."
        },
        {
          "en": "The Lacrimal Laser fires twin beams of tears, 2 hearts a shot, at the first creature within 8 blocks.",
          "pt": "O Laser Lacrimal dispara dois feixes de lágrimas, 2 corações por tiro, na primeira criatura a até 8 blocos."
        },
        {
          "en": "Wheels drive you at half walking speed. Without them, the same key tips the jar on its side to roll.",
          "pt": "As Rodinhas levam você à metade da velocidade de caminhada. Sem elas, a mesma tecla tomba o pote de lado para ele rolar."
        },
        {
          "en": "A Propeller to fly, Hop Springs to bounce, and Spider Legs or Suction Cups for walls.",
          "pt": "Hélice para voar, Molas Saltadoras para pular, e Pernas de Aranha ou Ventosas para subir paredes."
        },
        {
          "en": "A Manipulator Arm gives you a hand. The rest include a Magnet, a Speaker Grille, a Shock Lid and a Body Recall Beacon: 23 in all.",
          "pt": "Um Braço Manipulador te dá uma mão. Entre os outros estão Ímã, Grade de Alto-falante, Tampa de Choque e Farol de Chamado do Corpo: 23 ao todo."
        }
      ]
    },
    {
      "id": "hostile-takeover",
      "title": {
        "en": "Hostile Takeover",
        "pt": "Aquisição Hostil"
      },
      "lede": {
        "en": "A creature with its head taken off keeps walking, provided someone steers. Noggin & Sons calls this a host. You are the someone.",
        "pt": "Uma criatura sem cabeça continua andando, desde que alguém conduza. A Noggin & Sons chama isso de hospedeiro. E esse alguém é você."
      },
      "memo": {
        "key": "refusal.headinajar.saw.wither",
        "speaker": {
          "en": "The Surgical Saw",
          "pt": "A Serra Cirúrgica"
        },
        "en": "The Wither has three heads and no Human Resources department.",
        "pt": "O Wither tem três cabeças e nenhum departamento de Recursos Humanos."
      },
      "media": [
        "cork",
        "hosts",
        "seat",
        "company_gym",
        "fly"
      ],
      "facts": [
        {
          "en": "The Surgical Saw takes the head off a creature at half its health or less. It pops out like a champagne cork.",
          "pt": "A Serra Cirúrgica tira a cabeça de uma criatura com metade da vida ou menos. A cabeça sai feito rolha de champanhe."
        },
        {
          "en": "As a jar, climb onto its neck, pass the Neural Handshake and steer. It goes where you look; fliers fly and spiders climb.",
          "pt": "Como pote, suba no pescoço dela, passe no Aperto de Mão Neural e conduza. Ela vai para onde você olha: se voa, você voa; se é aranha, você sobe parede."
        },
        {
          "en": "Sync grows as you ride. At 25% you get the body's traits, at 50% its Ability, at 75% its Secondary. An enderman teleports; a warden has a Sonic Boom.",
          "pt": "A sincronia cresce enquanto você monta. A 25% vêm as características do corpo, a 50% a Habilidade, a 75% a Secundária. Um enderman se teleporta; um warden tem um Estrondo Sônico."
        },
        {
          "en": "Hosts rot 2% a minute. Embalming Fluid slows it, Neural Lace stops it for good, and the Body Locker stops time for one.",
          "pt": "Hospedeiros apodrecem 2% por minuto. O Fluido de Embalsamar desacelera, a Renda Neural impede de vez, e o Armário de Corpos congela o tempo de um deles."
        },
        {
          "en": "Park a host on the Corporate Wellness Treadmill and it walks for the company's power. A headless chicken just runs.",
          "pt": "Ponha um hospedeiro na Esteira de Bem-Estar Corporativo e ele caminha para gerar energia para a empresa. Galinha sem cabeça só sabe correr."
        },
        {
          "en": "Brazil Legends' Headless Mule never had a head: no saw needed, and it never rots.",
          "pt": "A Mula-sem-cabeça do Brazil Legends nunca teve cabeça: dispensa a serra e nunca apodrece."
        }
      ]
    },
    {
      "id": "utility-shells",
      "title": {
        "en": "Utility Shells",
        "pt": "Cascos Utilitários"
      },
      "lede": {
        "en": "Robot bodies for a jar, for days when a cow won't do. A shell never rots, needs no saw and no handshake, and is fully synced the moment you climb in.",
        "pt": "Corpos robóticos para um pote, para os dias em que uma vaca não serve. Um casco nunca apodrece, dispensa serra e aperto de mão, e já vem sincronizado quando você entra."
      },
      "memo": {
        "key": "refusal.headinajar.treadmill.shell",
        "speaker": {
          "en": "Corporate Wellness Treadmill",
          "pt": "Esteira de Bem-Estar Corporativo"
        },
        "en": "Shells run on charge, not cardio.",
        "pt": "Cascos andam com carga, não com cardio."
      },
      "media": [
        "spider_walker_climb",
        "rover_sprint",
        "lunk_toss"
      ],
      "facts": [
        {
          "en": "The Lunk has 33 hearts and can't be knocked back. It lifts creatures overhead and throws them.",
          "pt": "O Brutamontes tem 33 corações e não sofre repulsão. Ergue criaturas acima da cabeça e as arremessa."
        },
        {
          "en": "The Rover does about 9 blocks a second, has a 9-slot cargo hold, and sprints with a bell.",
          "pt": "O Rover faz cerca de 9 blocos por segundo, tem um compartimento de carga de 9 espaços e dispara tocando campainha."
        },
        {
          "en": "The Spider Walker climbs walls, never takes fall damage and shoots webs.",
          "pt": "O Andador Aranha escala paredes, nunca leva dano de queda e atira teias."
        },
        {
          "en": "They run on your jar's charge: 3 FE a tick on top of the jar's own upkeep.",
          "pt": "Eles funcionam com a carga do seu pote: 3 FE por tick além do consumo do próprio pote."
        },
        {
          "en": "Shells dent on the side they are hit, and a crash into a wall at speed costs the jar a knock.",
          "pt": "Cascos amassam do lado em que apanham, e bater numa parede em alta velocidade custa um tranco ao pote."
        }
      ]
    },
    {
      "id": "personnel",
      "title": {
        "en": "Jarred heads and staff files",
        "pt": "Cabeças no pote e fichas funcionais"
      },
      "lede": {
        "en": "Saw a creature with an empty jar in your off hand and you keep its head, with everything it was. HR gives it a number, a name, a department and a job title.",
        "pt": "Serre uma criatura com um pote vazio na outra mão e a cabeça fica com você, com tudo o que ela era. O RH dá a ela uma matrícula, um nome, um departamento e um cargo."
      },
      "memo": {
        "key": "memo.headinajar.staff_number",
        "speaker": {
          "en": "Memo from DOLORES",
          "pt": "Memorando da DOLORES"
        },
        "placeholders_filled": true,
        "en": "Staff No. 0001 (Cow) has been entered in the register. We do not lose staff. We occasionally misplace them.",
        "pt": "O funcionário Nº 0001 (Vaca) entrou no cadastro. Nós não perdemos funcionários. Às vezes os extraviamos."
      },
      "media": [
        "heads_rung",
        "jarred_head",
        "ghast_tear",
        "slime_executive"
      ],
      "facts": [
        {
          "en": "A placed head turns to watch you. A jarred villager still trades, restocks, and nods at each deal.",
          "pt": "Uma cabeça pousada acompanha você com os olhos. Um aldeão no pote continua negociando, repõe o estoque e acena a cada troca."
        },
        {
          "en": "Ring its bell and it says something in its own noise. HR adds a translation; the cow wants to know if there is a canteen.",
          "pt": "Toque a campainha e ela fala alguma coisa na própria língua. O RH traduz; a vaca quer saber se tem cantina."
        },
        {
          "en": "Every creature the company touches gets a staff number and a Personnel File, and Jade shows them.",
          "pt": "Toda criatura em que a empresa encosta ganha uma matrícula e uma Ficha Funcional, e o Jade mostra as duas."
        },
        {
          "en": "Pay a head its wage by hand once and from then on it takes the next one from a chest beside it every dawn. Morale goes up when it's paid and down when it isn't.",
          "pt": "Pague o salário de uma cabeça à mão uma vez e, a partir daí, ela mesma tira o próximo de um baú ao lado a cada amanhecer. A moral sobe quando ela recebe e cai quando não recebe."
        },
        {
          "en": "Feed a head Nutrient Broth and it does a desk job. The cat keeps creepers away. The warden logs every noise. The ghast weeps the odd Ghast Tear, nothing personal.",
          "pt": "Dê Caldo Nutritivo a uma cabeça e ela faz um trabalho de escritório. O gato espanta creepers. O warden anota cada barulho. O ghast chora uma Lágrima de Ghast de vez em quando, nada pessoal."
        },
        {
          "en": "When a host or a worker dies, its employer gets an Exit Interview and a Condolence Card.",
          "pt": "Quando um hospedeiro ou um funcionário morre, o empregador recebe uma Entrevista de Desligamento e um Cartão de Condolências."
        }
      ]
    },
    {
      "id": "board-of-directors",
      "title": {
        "en": "Heads at work",
        "pt": "Cabeças no trabalho"
      },
      "lede": {
        "en": "A head is too valuable to waste. Fit a jarred head to the right company block and it finds work there.",
        "pt": "Uma cabeça é valiosa demais para ser desperdiçada. Encaixe uma cabeça no pote no bloco certo da empresa e ela arruma trabalho ali."
      },
      "memo": {
        "key": "array.headinajar.vote",
        "speaker": {
          "en": "The Board",
          "pt": "O Conselho"
        },
        "placeholders_filled": true,
        "en": "[Board Meeting] Motion: dental cover. Carried 4 to 1.",
        "pt": "[Reunião do Conselho] Moção: plano odontológico. Aprovada por 4 a 1."
      },
      "media": [
        "turret_pedestal",
        "lookout",
        "cerebral_array",
        "employee_mount",
        "neural_socket",
        "shelf_leave",
        "tin"
      ],
      "facts": [
        {
          "en": "On a Turret Pedestal, a head guards 16 blocks the way its mob used to fight: a skeleton shoots arrows, a blaze throws fireballs.",
          "pt": "Num Pedestal de Torreta, a cabeça guarda 16 blocos do jeito que a criatura lutava: o esqueleto atira flechas, o blaze joga bolas de fogo."
        },
        {
          "en": "Any other head makes a Lookout. It raises its species' alarm and lights a comparator.",
          "pt": "Qualquer outra cabeça vira Vigia. Dá o alarme da própria espécie e acende um comparador."
        },
        {
          "en": "Cerebral Array: up to nine heads make FE by thinking very hard about broth. Five or more hold a Board Meeting, and vote.",
          "pt": "Matriz Cerebral: até nove cabeças geram FE de tanto pensar em caldo. Com cinco ou mais, há Reunião do Conselho, com votação."
        },
        {
          "en": "Hang a jarred villager on a machine with an Employee Mount, pay it an emerald a day, and the machine works better.",
          "pt": "Pendure um aldeão no pote numa máquina com um Suporte de Funcionário, pague uma esmeralda por dia, e a máquina trabalha melhor."
        },
        {
          "en": "Neural Socket: plug in as a jar and drive six redstone channels, or let a zombie head tick as a clock.",
          "pt": "Soquete Neural: conecte-se como pote e comande seis canais de redstone, ou deixe uma cabeça de zumbi fazer tique-taque como relógio."
        }
      ]
    },
    {
      "id": "mecha-division",
      "title": {
        "en": "Mecha Division",
        "pt": "Divisão de Mechas"
      },
      "lede": {
        "en": "A jar on its own is a modest career. A jar in a mecha is senior management.",
        "pt": "Um pote sozinho é uma carreira modesta. Um pote num mecha é alta diretoria."
      },
      "memo": {
        "key": "refusal.headinajar.mecha.siege.fluid",
        "speaker": {
          "en": "Colossus, kneeling for Siege",
          "pt": "Colosso, ajoelhando para o Cerco"
        },
        "en": "Planning refuses a site under water. Find dry ground.",
        "pt": "O Planejamento recusa obra na água. Ache chão seco."
      },
      "media": [
        "gantry_build",
        "golden_parachute",
        "plasma_lance",
        "limp",
        "mecha_row"
      ],
      "facts": [
        {
          "en": "Put a frame and its modules in the Assembly Gantry and press Assemble. The mecha builds itself on the pad while the arm welds each part home.",
          "pt": "Ponha uma estrutura e os módulos no Pórtico de Montagem e aperte Montar. O mecha se monta sozinho na plataforma enquanto o braço solda cada peça no lugar."
        },
        {
          "en": "Eight frames, from the pogoing Hopper to the Executive. Each does something of its own when you press Drive.",
          "pt": "Oito estruturas, do Saltador pula-pula ao Executivo. Cada uma faz algo próprio quando você aperta a tecla Rodinhas."
        },
        {
          "en": "58 modules in six kinds: legs, jets, cores, armour, arms from a drill to a Plasma Lance, and sensors.",
          "pt": "58 módulos em seis tipos: pernas, jatos, núcleos, blindagem, braços de uma broca a uma Lança de Plasma, e sensores."
        },
        {
          "en": "Mind the battery, heat and mass. Run it hot and it vents steam; overload it and the servos lock.",
          "pt": "Cuide da bateria, do calor e da massa. Esquentou demais, ele solta vapor; sobrecarregou, os servos travam."
        },
        {
          "en": "A Cargo Hold, passenger seats and Gene Ports. Dents show where it was hit, and Mecha Plating patches it.",
          "pt": "Compartimento de Carga, assentos de passageiro e Portas Genéticas. Os amassados mostram onde apanhou, e a Placa de Mecha remenda."
        },
        {
          "en": "Under 10% health the Golden Parachute fires your jar clear, and a letter follows.",
          "pt": "Abaixo de 10% da vida, o Paraquedas Dourado dispara o seu pote para longe, e uma carta vem em seguida."
        }
      ]
    },
    {
      "id": "genetics",
      "title": {
        "en": "Genetics Department",
        "pt": "Departamento de Genética"
      },
      "lede": {
        "en": "Genetics borrows what other creatures are good at and puts it into you, your hosts and your mecha. It takes a syringe, four machines and a cooperative cow.",
        "pt": "A Genética pega emprestado o que outras criaturas fazem bem e põe em você, nos seus hospedeiros e nos seus mechas. Basta uma seringa, quatro máquinas e uma vaca colaborativa."
      },
      "memo": {
        "key": "memo.headinajar.cow_apology",
        "speaker": {
          "en": "Memo from DOLORES",
          "pt": "Memorando da DOLORES"
        },
        "en": "Following a review, the cow has been found to carry genes after all. HR apologises to the cow.",
        "pt": "Após revisão, constatou-se que a vaca carrega genes, sim. O RH pede desculpas à vaca."
      },
      "media": [
        "cow_gene",
        "leech_jar",
        "centrifuge",
        "gene_splicer",
        "staff_directory"
      ],
      "facts": [
        {
          "en": "Draw a Blood Sample with a syringe, or let a Leech Jar farm them. No sample costs a specimen its life.",
          "pt": "Tire uma Amostra de Sangue com uma seringa, ou deixe um Pote de Sanguessugas fazer a coleta. Nenhuma amostra custa a vida do espécime."
        },
        {
          "en": "The Centrifuge spins it into a DNA Fraction. The DNA Sequencer reads it into your gene library, better if you call the bases yourself.",
          "pt": "A Centrífuga transforma a amostra numa Fração de DNA. O Sequenciador de DNA a lê para a sua biblioteca de genes, e lê melhor se você mesmo ditar as bases."
        },
        {
          "en": "The Gene Splicer stitches up to three genes into a serum. Watch the stability and the load, because mutations happen.",
          "pt": "O Emendador de Genes costura até três genes num soro. Fique de olho na estabilidade e na carga, porque mutações acontecem."
        },
        {
          "en": "Inject your own body at the Injection Rig, or a host or a mecha by hand.",
          "pt": "Injete no seu próprio corpo na Estação de Injeção, ou num hospedeiro ou num mecha à mão."
        },
        {
          "en": "Splice from a library of 94 genes. Ruminant Gut fills you up. You also moo when hurt.",
          "pt": "Combine 94 genes da biblioteca. O Estômago de Ruminante mata a fome. Você também muge quando se machuca."
        },
        {
          "en": "The Staff Directory stamps every species your team samples, jars or rides.",
          "pt": "O Cadastro de Pessoal carimba cada espécie que sua equipe amostra, põe no pote ou monta."
        }
      ]
    },
    {
      "id": "workforce",
      "title": {
        "en": "The workforce",
        "pt": "A força de trabalho"
      },
      "lede": {
        "en": "Not every hire needs the chair. Living creatures, heads still on, can be hired with a lanyard and put to work at a Time Clock. HR switches their own minds off for the duration.",
        "pt": "Nem toda contratação passa pela cadeira. Criaturas vivas, com a cabeça no lugar, podem ser contratadas com um crachá e postas para trabalhar num Relógio de Ponto. O RH desliga a mente delas durante o expediente."
      },
      "memo": {
        "key": "refusal.headinajar.lanyard.village_golem",
        "speaker": {
          "en": "Staff Lanyard",
          "pt": "Crachá de Funcionário"
        },
        "en": "Already employed by the village. We do not poach from the public sector.",
        "pt": "Já trabalha para a vila. Não roubamos gente do setor público."
      },
      "media": [
        "detail_of_six",
        "lanyard_hire",
        "dusk_queue"
      ],
      "facts": [
        {
          "en": "Hire a creature with a Staff Lanyard. Hostile candidates need wearing down to half their health first.",
          "pt": "Contrate uma criatura com o Crachá de Funcionário. Candidatos hostis precisam apanhar até a metade da vida antes."
        },
        {
          "en": "A Time Clock is a site of its own, with a roster, a job rack, a pay drawer and shifts. Staff queue up to punch in.",
          "pt": "Um Relógio de Ponto é um local de trabalho completo, com quadro de pessoal, quadro de tarefas, gaveta de pagamento e turnos. Os funcionários fazem fila para bater o ponto."
        },
        {
          "en": "Use a Clipboard and Job Cards for Hauling, Sorting, Farming, Security or Survey. Vanilla Backport adds Contract Sorting.",
          "pt": "Use a Prancheta e os Cartões de Trabalho para Transporte, Triagem, Agricultura, Segurança ou Garimpo. Vanilla Backport inclui Triagem Terceirizada."
        },
        {
          "en": "Undead staff in a Hard Hat can work the Day shift without catching fire.",
          "pt": "Funcionários mortos-vivos de Capacete de Obra trabalham no turno do Dia sem pegar fogo."
        },
        {
          "en": "Blow the Supervisor's Whistle and a detail of up to six follows you and goes for whatever you point at.",
          "pt": "Sopre o Apito do Supervisor e uma equipe de até seis segue você e parte para cima do que você apontar."
        },
        {
          "en": "Quirks come with the species. An enderman stops when stared at, a piglin pockets the odd item, and an unpaid llama spits.",
          "pt": "As manias vêm com a espécie. O enderman trava quando encarado, o piglin embolsa um item ou outro, e a lhama sem salário cospe."
        }
      ]
    },
    {
      "id": "secondment",
      "title": {
        "en": "Secondment",
        "pt": "Destacamento"
      },
      "lede": {
        "en": "Staff with excellent minds and no body may be seconded to a body with no mind. A Secondment Collar seats a jarred mob head on a host, and the pair works for you.",
        "pt": "Funcionários de mente excelente e sem corpo podem ser destacados para um corpo sem mente. Uma Coleira de Destacamento encaixa uma cabeça de criatura no pote num hospedeiro, e a dupla trabalha para você."
      },
      "memo": {
        "key": "refusal.headinajar.secondment.second_head",
        "speaker": {
          "en": "Secondment Collar",
          "pt": "Coleira de Destacamento"
        },
        "en": "One head per body. HR is very clear.",
        "pt": "Uma cabeça por corpo. O RH foi bem claro."
      },
      "media": [
        "secondment_climb",
        "redundancy_package"
      ],
      "facts": [
        {
          "en": "Collar a host, then seat a jarred head on it. The head brings the skills and the body brings the legs.",
          "pt": "Ponha a coleira num hospedeiro e encaixe nele uma cabeça no pote. A cabeça traz o talento e o corpo traz as pernas."
        },
        {
          "en": "A skeleton head on a spider body climbs the wall and shoots from the top.",
          "pt": "Uma cabeça de esqueleto num corpo de aranha sobe o muro e atira lá de cima."
        },
        {
          "en": "Team sync grows with the work. The body's traits come at 25%, its Ability at 50%, and Team Spirit at 100%.",
          "pt": "A sincronia de equipe cresce com o trabalho. As características do corpo chegam a 25%, a Habilidade a 50% e o Espírito de Equipe a 100%."
        },
        {
          "en": "The collar's canister drinks Nutrient Broth, topped up from the Time Clock at each punch-in.",
          "pt": "O cilindro da coleira bebe Caldo Nutritivo, reabastecido pelo Relógio de Ponto a cada batida de ponto."
        },
        {
          "en": "When the body dies, the Redundancy Package floats the head down under a tiny gold canopy. Its file and grade are kept.",
          "pt": "Quando o corpo morre, o Pacote de Demissão desce com a cabeça sob um velame dourado minúsculo. A ficha e o nível ficam preservados."
        },
        {
          "en": "DOLORES comments on 23 notable pairings. She has agreed to do this only once per pairing.",
          "pt": "DOLORES comenta 23 duplas famosas. Ela concordou em fazer isso só uma vez por dupla."
        }
      ]
    },
    {
      "id": "copper-workforce",
      "version": "0.8.4",
      "title": {
        "en": "The Copper Workforce",
        "pt": "A Força de Trabalho de Cobre"
      },
      "lede": {
        "en": "Hire a copper golem for one copper nugget a day. The chest it came with is now its desk.",
        "pt": "Contrate um golem de cobre por uma pepita de cobre ao dia. O baú que veio com ele virou a mesa dele."
      },
      "facts": [
        {
          "en": "Issue a Staff Lanyard and the Contract Sorting card. Your golem looks for a chest with matching items, then tries an empty one.",
          "pt": "Entregue o Crachá de Funcionário e o cartão de Triagem Terceirizada. O golem procura um baú com itens iguais e, se não achar, tenta um vazio."
        },
        {
          "en": "Mark a copper Drop-Off with the Clipboard while sneaking. Haulers use this Inbox when the usual chest fills up.",
          "pt": "Agache e use a Prancheta num baú de cobre marcado como Entrega. Quando o baú de destino lota, a carga vai para essa Caixa de Entrada."
        },
        {
          "en": "A fed golem head files up to 16 items every 30 seconds. Ring it with an item in hand for a stock count.",
          "pt": "A cabeça de golem de cobre bem alimentada arquiva até 16 itens a cada 30 segundos. Toque a campainha com um item na mão para conferir o estoque."
        },
        {
          "en": "Put a jar on a wooden shelf to grant leave. A fed piglin head on a plinth logs unauthorized visits to nearby copper chests.",
          "pt": "Ponha o pote numa prateleira de madeira para conceder licença. Uma cabeça de piglin alimentada no pedestal registra quem abriu os baús de cobre por perto sem autorização."
        },
        {
          "en": "Two new genes bring the total to 94. Filing Instinct sorts new pickups into pockets. Patina adds armour for each injury-free day, up to four points.",
          "pt": "Dois novos genes elevam o total a 94. Arquivo Vivo guarda itens novos nos bolsos. Pátina dá um ponto de armadura por dia sem acidentes, até quatro."
        }
      ],
      "memo": {
        "en": "Facilities has drilled a hole in the hard hat. The antenna may now attend work.",
        "pt": "A Manutenção furou o capacete. A antena já pode bater ponto."
      },
      "media": [
        "hero",
        "copper-contract-sorting",
        "copper-shrug",
        "clerk_files",
        "patina",
        "golem_hard_hat",
        "golem_blinks",
        "golem_row_day_night"
      ],
      "optional": true
    },
    {
      "id": "union-and-retirement",
      "version": "0.8.4",
      "title": {
        "en": "Pensions & picket lines",
        "pt": "Pensões e piquetes"
      },
      "lede": {
        "en": "Unpaid automation shows up on the roster. It also shows up at the picket line.",
        "pt": "A automação sem salário aparece na lista de funcionários. Também aparece no piquete."
      },
      "facts": [
        {
          "en": "Wild golems working for free lower nearby morale. During a strike, move the offender off site or hire it into the union.",
          "pt": "Golens sem salário derrubam a moral de quem trabalha por perto. Na greve, retire o fura-greve do local ou contrate-o para o sindicato."
        },
        {
          "en": "Company Scrip covers a missing wage at a morale cost. Honeycomb buys a copper golem rust protection and 10 morale.",
          "pt": "O Vale da Empresa cobre um salário em falta, mas custa moral. Um favo de mel protege o golem de cobre da ferrugem e rende 10 de moral."
        },
        {
          "en": "Mark a lightning rod for wellness sessions. A bolt can reverse one stage of oxidation. Attendance carries some risk.",
          "pt": "Marque um para-raios para as sessões de bem-estar. Um raio pode reverter um estágio de oxidação. A atividade envolve algum risco."
        },
        {
          "en": "A fully green, unwaxed employee retires as a statue and draws one nugget each dawn on site. Scrape it back to copper and use the axe once more to recall it.",
          "pt": "Sem cera, o funcionário todo verde vira estátua e recebe uma pepita por amanhecer no local. Raspe até o cobre puro e use o machado mais uma vez para recontratá-lo."
        },
        {
          "en": "Stand a statue near the Time Clock. Its pose decides whether the site works faster, takes it easy or throws a party.",
          "pt": "Ponha uma estátua perto do Relógio de Ponto. A pose decide se a equipe acelera, pega leve ou dá uma festa."
        }
      ],
      "memo": {
        "en": "Your pension application is pending. Please remain where you are.",
        "pt": "O pedido de pensão está em análise. Permaneça onde está."
      },
      "media": [
        "fair_wax",
        "wellness_bolt",
        "copper-retirement",
        "copper-recall",
        "copper_week_dressing",
        "copper-pension"
      ],
      "optional": true
    },
    {
      "id": "downsizing",
      "version": "0.8.4",
      "title": {
        "en": "Downsizing",
        "pt": "Enxugamento"
      },
      "lede": {
        "en": "The Downsizing Tank shrinks a jarred head to 60% of its original size. You can volunteer your own.",
        "pt": "O Tanque de Enxugamento deixa a cabeça no pote com 60% do tamanho original. A sua também serve."
      },
      "facts": [
        {
          "en": "Supply a dry sponge, one Cranial Saline and 20 FE/t for about a minute. Use the tank as a jar to step inside.",
          "pt": "Forneça uma esponja seca, um Soro Craniano e 20 FE/t por cerca de um minuto. Na forma de pote, use o tanque para entrar."
        },
        {
          "en": "A Reduced Jar holds less saline and has one fewer module slot. The head stays small even back on its own body.",
          "pt": "O Pote Reduzido comporta menos soro e perde uma vaga de módulo. A cabeça continua pequena mesmo de volta ao corpo."
        },
        {
          "en": "For a reversal, supply power and saline to a Life Support Cradle. Rehydration takes four stages.",
          "pt": "Para desfazer o enxugamento, abasteça o Berço de Suporte Vital com energia e soro. A reidratação leva quatro etapas."
        },
        {
          "en": "Heads now appear at true size. Large ones get an Overflow Bell. Red tape marks the few reduced permanently at intake.",
          "pt": "As cabeças agora aparecem em tamanho real. As grandes ganham uma Campânula de Excesso. A fita vermelha identifica as que sofreram redução permanente na admissão."
        },
        {
          "en": "The Board sits in three tiers, the Employee Mount gets a cubicle and the turret vise opens wide enough for a bell.",
          "pt": "O Conselho se reúne em três níveis, o funcionário ganhou uma baia e a morsa da torreta abre espaço para a campânula."
        }
      ],
      "memo": {
        "en": "Downsized employees keep their salary. Payroll checked twice.",
        "pt": "Quem passa pelo enxugamento mantém o salário. O Financeiro conferiu duas vezes."
      },
      "media": [
        "tank_self",
        "rehydration_head",
        "overflow_bell",
        "cerebral_array_jury",
        "employee_mount_cubicle",
        "heads_1to1",
        "reduced_jar"
      ],
      "optional": false
    },
    {
      "id": "host-fittings",
      "version": "0.8.4",
      "title": {
        "en": "Host fittings",
        "pt": "Encaixes de hospedeiro"
      },
      "lede": {
        "en": "Ride in a fitting built for the body you borrowed. There are 42 fitted host types, or 49 with Vanilla Backport.",
        "pt": "Viaje num encaixe feito para o corpo que pegou emprestado. São 42 tipos de hospedeiro com encaixe próprio, ou 49 com o Vanilla Backport."
      },
      "facts": [
        {
          "en": "A horse’s leather yoke nods with its neck. A phantom carries the jar between its wings as it banks.",
          "pt": "A canga de couro acompanha o pescoço do cavalo. O phantom leva o pote entre as asas nas curvas."
        },
        {
          "en": "A creeper gets a padded collar. A warden carries you in a sculk seal on its shoulders.",
          "pt": "O creeper usa uma gola acolchoada. O defensor leva você nos ombros, num encaixe de sculk."
        },
        {
          "en": "A Reduced Jar sits low on a cat’s back. On a bat, the Sonar Dome comes with two brass ears.",
          "pt": "O Pote Reduzido fica rente às costas do gato. No morcego, a Cúpula Sonar vem com duas orelhas de latão."
        },
        {
          "en": "Big hosts keep their full-size fittings. A brass ring takes up the slack around a smaller jar.",
          "pt": "Hospedeiros grandes mantêm o encaixe original. Um anel de latão compensa a folga do pote menor."
        }
      ],
      "memo": {
        "en": "The bat came with ears. The replacement head did not. We have raised a purchase order.",
        "pt": "O morcego veio com orelhas. A cabeça nova veio sem. Já abrimos o pedido de compra."
      },
      "media": [
        "bat_after_turn",
        "horse_tq_after",
        "before_after_cat",
        "after_phantom_fly"
      ],
      "optional": false
    },
    {
      "id": "company-airship",
      "version": "0.8.3",
      "title": {
        "en": "The Company Airship",
        "pt": "O Dirigível da Empresa"
      },
      "lede": {
        "en": "Buckle your jar onto a happy ghast. The front seat is yours. Your body can take the next one.",
        "pt": "Prenda o cinto do pote num ghast feliz. O banco da frente é seu. Seu corpo pode ir atrás."
      },
      "facts": [
        {
          "en": "Harness an adult and use it as a jar. Look to steer, jump to climb and sneak to step onto the roof.",
          "pt": "Ponha um arreio num adulto e, na forma de pote, use o ghast. Olhe para guiar, pule para subir e agache para sair no teto."
        },
        {
          "en": "Call the Courier in flight to deliver your body to a spare seat. If the flight is full, delivery waits until landing.",
          "pt": "Chame o Entregador em pleno voo para receber seu corpo num assento livre. Se o voo lotar, a entrega espera o pouso."
        },
        {
          "en": "Hire a happy ghast for one snowball a day. A Hauling card sends it over walls with a swinging cargo net.",
          "pt": "Contrate um ghast feliz por uma bola de neve ao dia. Com o cartão de Transporte, ele passa por cima dos muros com a rede de carga balançando."
        },
        {
          "en": "Land a Kite on a hovering ghast or tow a boat with a jar in it. The Executive can lead a formation of four ghasts.",
          "pt": "Pouse uma Pipa num ghast parado no ar ou reboque um barco com um pote dentro. O Executivo pode comandar uma comitiva de quatro ghasts."
        },
        {
          "en": "Reflective stripes identify staff at night. A Team Lead gets a tie. A grievance leaves tear tracks across the smile.",
          "pt": "As faixas refletivas identificam a equipe à noite. O líder ganha gravata. Uma queixa deixa um rastro de lágrimas sobre o sorriso."
        }
      ],
      "memo": {
        "en": "Please keep the roof clear. You are standing on the pilot.",
        "pt": "Mantenha o teto livre. Você está em cima do piloto."
      },
      "media": [
        "haul_over_wall",
        "rideshare_booster",
        "courier_seat",
        "kite_deck",
        "payday_catch",
        "barge_lift"
      ],
      "optional": true
    },
    {
      "id": "graduate-scheme",
      "version": "0.8.3",
      "title": {
        "en": "The Graduate Scheme",
        "pt": "Programa de Trainee"
      },
      "lede": {
        "en": "Grow a colleague from a dried ghast. Training begins as soon as it floats out of the blanket.",
        "pt": "Crie um colega a partir de um ghast seco. O treinamento começa assim que ele sai flutuando debaixo do cobertor."
      },
      "facts": [
        {
          "en": "Craft a dried ghast from a Grief Counsellor’s tears. It remembers the donor, who gets the news when the youngster grows up.",
          "pt": "Faça um ghast seco com as lágrimas do Apoio ao Luto. Ele se lembra de quem chorou, e o doador recebe a notícia quando o filhote cresce."
        },
        {
          "en": "Power a Life Support Cradle and add saline. Four stages of rehydration produce a ghastling in about four minutes.",
          "pt": "Abasteça o Berço de Suporte Vital com energia e soro. Após quatro etapas de reidratação, em cerca de quatro minutos, nasce um ghastling."
        },
        {
          "en": "Out of sight of players, it can shadow a worker and learn their job. Hire it within a day of adulthood to keep the job and start as an Associate.",
          "pt": "Sem jogadores à vista, ele pode acompanhar um funcionário e aprender a tarefa. Contrate-o até um dia depois de adulto para que entre como Associado e mantenha a função."
        },
        {
          "en": "Jarred heads gain morale when they see a ghastling at dawn. A Chief Happiness Officer treats a gloomy head with a well-aimed snowball.",
          "pt": "Cabeças no pote ganham moral ao ver um ghastling ao amanhecer. O Diretor de Felicidade trata o desânimo com uma bola de neve bem miradinha."
        },
        {
          "en": "The Cloud Nine gene heals you in rain, snow or clouds. Rain also makes you hum the company jingle.",
          "pt": "O gene Nas Nuvens recupera sua vida na chuva, na neve ou nas nuvens. Na chuva, você também cantarola o jingle da empresa."
        }
      ],
      "memo": {
        "en": "Prior experience is required. Four minutes under a blanket counts.",
        "pt": "Exigimos experiência prévia. Quatro minutos debaixo do cobertor contam."
      },
      "media": [
        "cradle_stages",
        "graduate_follow",
        "visitor_hours"
      ],
      "optional": true
    },
    {
      "id": "workplace-policy",
      "version": "0.8.4",
      "title": {
        "en": "Shop floor updates",
        "pt": "Novidades no chão de fábrica"
      },
      "lede": {
        "en": "New in 0.8.3 and 0.8.4, even without Vanilla Backport. Uniforms, snowball payroll and a fence post in management.",
        "pt": "Novidades da 0.8.3 e da 0.8.4, mesmo sem o Vanilla Backport. Uniformes, salário em bolas de neve e um mourão na gerência."
      },
      "facts": [
        {
          "en": "Give a hired zombie, skeleton or piglin matching chest armour, leggings and boots for 2 extra morale each dawn.",
          "pt": "Dê a um zumbi, esqueleto ou piglin contratado um peitoral, calças e botas do mesmo material para ganhar 2 de moral a cada amanhecer."
        },
        {
          "en": "A snow golem with a Farming card deposits eight snowballs at dawn. Its head runs a Cold Room whose output depends on the weather.",
          "pt": "Um golem de neve com cartão de Lavoura deposita oito bolas de neve ao amanhecer. A cabeça dele toca a Sala Gelada, cuja produção depende do clima."
        },
        {
          "en": "Tie a worker to a fence post on site to keep the job within five blocks. A distant stop will be refused.",
          "pt": "Prenda o funcionário a um mourão no local de trabalho. Ele só aceita paradas a até cinco blocos dali."
        },
        {
          "en": "A linked body loses 10% signal while flying through clouds. Standing on a mountaintop costs nothing.",
          "pt": "O corpo vinculado perde 10% do sinal ao voar entre as nuvens. Ficar de pé no alto de uma montanha não custa nada."
        },
        {
          "en": "Ghast tears remember their donor. Six extra Safety Placard notices cover everything from tentacles to pensions.",
          "pt": "Lágrimas de ghast guardam o nome do doador. Seis novos avisos na Placa de Segurança cobrem de tentáculos a pensões."
        }
      ],
      "memo": {
        "en": "Management has promoted the fence post. It was already here every morning.",
        "pt": "A diretoria promoveu o mourão. Ele já chegava antes de todo mundo."
      },
      "media": [
        "uniform-allowance",
        "golem_payroll",
        "tethered_post",
        "head_in_the_clouds",
        "placard_copper_notices"
      ],
      "optional": false
    },
    {
      "id": "heritage",
      "version": "0.8.2",
      "title": {
        "en": "The Heritage Department",
        "pt": "Patrimônio Histórico"
      },
      "lede": {
        "en": "Brush a trail ruin and you might find DNA, a personnel file or evidence that this company has already gone bankrupt once.",
        "pt": "Passe o pincel nas ruínas da trilha e talvez encontre DNA, uma ficha de funcionário ou provas de que a firma já faliu uma vez."
      },
      "facts": [
        {
          "en": "Brush suspicious sand or gravel at a dig site for a chance at a fossil. Spin it in the Centrifuge to recover DNA. Your mecha leaves the evidence in place.",
          "pt": "Pincele areia ou cascalho suspeitos em sítios arqueológicos para achar fósseis. A Centrífuga extrai o DNA. Seu mecha preserva as pistas."
        },
        {
          "en": "Rare finds unlock Big Boned and Mirror Image for hosts and mecha. One makes you tougher, the other gives enemies two decoys to chase.",
          "pt": "Achados raros liberam Ossatura Larga e Imagem e Semelhança para hospedeiros e mechas. Um dá resistência. O outro cria duas cópias para distrair inimigos."
        },
        {
          "en": "Find twelve Personnel Records in closed branches, trail ruins or sniffer digs. DORIS remembers the company's old offices. File the whole set for a signed Receivers’ Copy.",
          "pt": "Encontre doze Fichas Funcionais nas filiais fechadas, nas ruínas de trilhas ou com farejadores. A DORIS se lembra das antigas filiais. Arquive as doze para receber uma cópia assinada."
        },
        {
          "en": "Mark a Drop-Off with a pottery sherd. Even zombies can sort by picture. A matching pot by a jar counts as a family photo and lifts morale.",
          "pt": "Marque uma Entrega com um fragmento de cerâmica. Até zumbis fazem triagem por figura. Um vaso com a figura certa ao lado do pote vale como foto de família e melhora a moral."
        },
        {
          "en": "Hatch an excavated sniffer egg at a Time Clock site. The first one in the world gets Staff No. 0000 and seniority on the Board.",
          "pt": "Choque um ovo de farejador escavado na área de um Relógio de Ponto. O primeiro do mundo ganha a ficha nº 0000 e a maior antiguidade no Conselho."
        }
      ],
      "memo": {
        "en": "Previous employer contacted. The ruins have yet to reply.",
        "pt": "Entramos em contato com o empregador anterior. As ruínas ainda não responderam."
      },
      "media": [
        "fossil_brush",
        "mirror_image",
        "zombie_sort",
        "staff_zero",
        "family_photo"
      ],
      "optional": false
    },
    {
      "id": "sniffers",
      "version": "0.8.1",
      "title": {
        "en": "The Sniffer Division",
        "pt": "A Divisão de Farejadores"
      },
      "lede": {
        "en": "Ride a sniffer to find buried treasure, or hire one and let it bring the seeds back to you.",
        "pt": "Monte num farejador para descobrir tesouros enterrados ou contrate um para trazer as sementes até você."
      },
      "facts": [
        {
          "en": "At 25% sync, suspicious blocks puff. At 50%, dig for ancient seeds. At 75%, see suspicious blocks and sniffer eggs within 32 blocks.",
          "pt": "Com 25% de sincronia, blocos suspeitos soltam fumacinha. Com 50%, cave em busca de sementes antigas. Com 75%, veja blocos suspeitos e ovos de farejador a até 32 blocos."
        },
        {
          "en": "Mark a Survey plot up to 16 by 16 blocks. A sniffer digs every eight minutes. A sniffer head on a pig finds twice as often from 50% team sync.",
          "pt": "Marque até 16 por 16 blocos para Garimpo. O farejador cava a cada oito minutos. Num porco, a cabeça de farejador acha o dobro a partir de 50% de sincronia da dupla."
        },
        {
          "en": "A sniffer head on a turret spots invisible enemies through walls. On the Board it breaks ties.",
          "pt": "Na torreta, a cabeça de farejador detecta inimigos invisíveis até atrás da parede. No Conselho, desempata votações."
        },
        {
          "en": "Feed a head to scout species missing from your Directory. At dawn it stores its find in a chest or plants it nearby.",
          "pt": "Alimente a cabeça para localizar espécies que faltam no Cadastro de Pessoal. Ao amanhecer, ela guarda o achado num baú ou o planta por perto."
        },
        {
          "en": "Try a pitcher pod in the Gene Splicer. It doubles the odds of a rare mutation.",
          "pt": "Use uma vagem de planta-jarro no Emendador de Genes. A chance de mutação rara dobra."
        }
      ],
      "memo": {
        "en": "The candidate has a nose for talent. We have dispensed with the rest of the candidate.",
        "pt": "O candidato tem faro para talentos. Dispensamos o resto do candidato."
      },
      "media": [
        "scent",
        "sniffer_turret",
        "truffle_root"
      ],
      "optional": false
    },
    {
      "id": "supplier",
      "version": "0.8.0",
      "title": {
        "en": "The Supplier Contract",
        "pt": "O Contrato com o Fornecedor"
      },
      "lede": {
        "en": "Vanilla Backport brings eight more creatures to Minecraft 1.21.1. HR has already opened a file on each.",
        "pt": "O Vanilla Backport traz mais oito criaturas ao Minecraft 1.21.1. O RH já abriu uma ficha para cada uma."
      },
      "facts": [
        {
          "en": "Install Vanilla Backport 1.2.2 and its Platform library on both client and server to meet the new arrivals.",
          "pt": "Instale o Vanilla Backport 1.2.2 e a biblioteca Platform no cliente e no servidor para conhecer a turma nova."
        },
        {
          "en": "Hire the happy ghast, copper golem, nautilus, zombie nautilus, camel husk or parched. The creaking already answers to its heart.",
          "pt": "Contrate o ghast feliz, o golem de cobre, o náutilo, o náutilo zumbi, o camelo-múmia ou o ressecado. O rangedor já responde ao próprio coração."
        },
        {
          "en": "Seven can carry a jar. The sulfur cube fits inside a Reinforced Jar. There’s no body left to ride.",
          "pt": "Sete podem levar um pote. O cubo de enxofre cabe inteiro no Pote Reforçado. Não sobra corpo para montar."
        },
        {
          "en": "Sample all eight to fill a new Directory row. Your original 77-species census stays complete.",
          "pt": "Colha amostras dos oito para preencher uma nova linha do cadastro. O censo original de 77 espécies continua completo."
        },
        {
          "en": "Mark copper chests and shelves as stops for staff. A charging spear can knock a jar off its host.",
          "pt": "Marque baús de cobre e estantes como paradas para a equipe. Uma investida de lança pode derrubar o pote do hospedeiro."
        },
        {
          "en": "Remove the supplier and its jarred heads go on file as discontinued. Restore it to use them again.",
          "pt": "Sem o fornecedor, as cabeças no pote dessas espécies ficam registradas como fora de linha. Reinstale o mod para voltar a usá-las."
        }
      ],
      "memo": {
        "en": "All eight completed the medical. Seven located their necks.",
        "pt": "Os oito fizeram o exame admissional. Sete localizaram o próprio pescoço."
      },
      "media": [
        "new_arrivals_jars",
        "new_arrivals_hosts",
        "copper_hauler",
        "unseating"
      ],
      "optional": true
    },
    {
      "id": "promotions",
      "version": "0.7.2",
      "title": {
        "en": "Careers & strikes",
        "pt": "Carreiras e greves"
      },
      "lede": {
        "en": "A thousand tasks can earn a cow a tie. A seat on the Board takes another eight seconds and an empty jar.",
        "pt": "Mil tarefas podem render uma gravata à vaca. Para ganhar um lugar no Conselho, bastam mais oito segundos e um pote vazio."
      },
      "facts": [
        {
          "en": "Review staff at the Time Clock with one sheet of paper. At 50, 300 and 1,000 tasks they qualify for Associate, Senior Associate and Team Lead.",
          "pt": "Use uma folha de papel para avaliar a equipe no Relógio de Ponto. Com 50, 300 e 1.000 tarefas, o funcionário pode virar Associado, Associado Sênior e Líder de Equipe."
        },
        {
          "en": "Team Leads speed up nearby staff by 10%. Promote one with a Surgical Saw and an empty jar. You keep the head and a host already at 50% sync.",
          "pt": "Líderes aceleram a equipe por perto em 10%. Promova um com a Serra Cirúrgica e um pote vazio. Você fica com a cabeça e um hospedeiro com 50% de sincronia."
        },
        {
          "en": "Promoted heads generate 50% more power in the Cerebral Array. It seats up to three of them.",
          "pt": "Cabeças promovidas geram 50% mais energia na Matriz Cerebral. Há lugar para até três delas."
        },
        {
          "en": "Two dawns below 15 morale trigger a grievance. Work resumes at 40. Cake helps.",
          "pt": "Dois amanheceres com moral abaixo de 15 rendem uma queixa. O trabalho recomeça aos 40. Bolo ajuda."
        },
        {
          "en": "A neglected team can walk out. Pay the arrears into the Pay Drawer, then offer a cake to the Union Rep.",
          "pt": "Uma equipe abandonada pode cruzar os braços. Acerte os atrasados na Gaveta de Pagamento e ofereça um bolo ao representante sindical."
        },
        {
          "en": "The Spider Walker now plants each foot separately on walls and stairs.",
          "pt": "O Andador Aranha agora apoia cada pé separadamente nas paredes e nos degraus."
        }
      ],
      "memo": {
        "en": "Cake received before back pay will be eaten while negotiations continue.",
        "pt": "O bolo entregue antes dos salários atrasados será consumido durante as negociações."
      },
      "media": [
        "promotion",
        "strike",
        "spider_walker_legs"
      ],
      "optional": false
    },
    {
      "id": "air-freight",
      "version": "0.8.3",
      "optional": true,
      "title": {
        "en": "Air freight",
        "pt": "Frete aéreo"
      },
      "lede": {
        "en": "Two chests and a wall between them? The Logistics Department has promoted a cloud.",
        "pt": "Dois baús com um muro no meio? A Logística acaba de promover uma nuvem."
      },
      "facts": [
        {
          "en": "Hire a happy ghast with a Staff Lanyard and issue a Hauling card. Set the chests as pickup and drop-off points.",
          "pt": "Contrate um ghast feliz com o crachá e entregue o cartão de Transporte. Marque os baús de coleta e entrega."
        },
        {
          "en": "The cargo net displays up to four stacks in transit. Standing on the carrier stops the delivery.",
          "pt": "A rede mostra até quatro pilhas em trânsito. Subir no entregador interrompe a entrega."
        },
        {
          "en": "Pay one snowball a day. A snow golem on the same site can throw it over at dawn. Rain entitles the employee to a one-minute break.",
          "pt": "Pague uma bola de neve por dia. Um golem de neve do local pode arremessá-la ao amanhecer. Chuva dá direito a um minuto de intervalo."
        },
        {
          "en": "Tie up to four happy ghasts to an Executive. Its jingle cues the entire entourage to put on sunglasses.",
          "pt": "Prenda até quatro ghasts felizes a um Executivo. Ao som do jingle, todos põem óculos escuros."
        }
      ],
      "memo": {
        "en": "Please do not stand on colleagues.",
        "pt": "Por favor, não pise nos colegas."
      },
      "media": [
        "net_below",
        "team_lead_tie",
        "night_band",
        "entourage_shades"
      ]
    },
    {
      "id": "happiness",
      "version": "0.8.3",
      "optional": true,
      "title": {
        "en": "Chief Happiness Officer",
        "pt": "Diretoria de Felicidade"
      },
      "lede": {
        "en": "A happy ghast head in an Executive Jar can run your entire wellness programme from a plinth.",
        "pt": "A cabeça de um ghast feliz num Pote Executivo gerencia o bem-estar de toda a equipe de cima de um pedestal."
      },
      "facts": [
        {
          "en": "Keep the plinth fed. Colleagues within eight blocks gain two morale points at dawn.",
          "pt": "Abasteça o pedestal. Colegas num raio de oito blocos ganham dois pontos de moral ao amanhecer."
        },
        {
          "en": "Use a snowball on the officer near a gloomy head. One well-aimed splat can settle a grievance.",
          "pt": "Use uma bola de neve no diretor perto de uma cabeça triste. Uma bolada certeira pode encerrar uma queixa."
        },
        {
          "en": "A tear on a working ghast’s face means it has filed a grievance. Resolve it and the tear fades over a minute.",
          "pt": "Uma lágrima no rosto de um ghast de serviço indica uma queixa. Resolva o problema e a lágrima some em um minuto."
        }
      ],
      "memo": {
        "en": "Job satisfaction is now a projectile.",
        "pt": "A satisfação profissional agora é um projétil."
      },
      "media": [
        "cho_cure",
        "tear_tracks",
        "counsellor_joy"
      ]
    },
    {
      "id": "mecha-frames",
      "title": {
        "en": "All eight mecha frames",
        "pt": "As oito estruturas de mecha"
      },
      "lede": {
        "en": "Eight frames. Press Drive in any of them and it does its own thing. The Executive's thing is a jingle.",
        "pt": "Oito estruturas. Aperte a tecla Rodinhas em qualquer uma e ela faz a sua especialidade. A do Executivo é um jingle."
      },
      "facts": [
        {
          "en": "Hopper Pogo Protocol The first mecha. Hold Drive to crouch, let go to leap 3 to 9 blocks.",
          "pt": "Saltador Protocolo Pogo O primeiro mecha. Segure a tecla Rodinhas para agachar e solte para saltar de 3 a 9 blocos."
        },
        {
          "en": "Bulwark Heavy Lifting Lifts anything up to horse size overhead, walks off with it, and throws it.",
          "pt": "Baluarte Trabalho Pesado Ergue acima da cabeça qualquer coisa até o tamanho de um cavalo, sai andando com ela e a arremessa."
        },
        {
          "en": "Colossus Siege Kneels and digs its knee spades in: shoulder weapons fire twice as fast. Too big for a nether portal.",
          "pt": "Colosso Cerco Ajoelha e crava as pás dos joelhos: as armas dos ombros disparam duas vezes mais rápido. Grande demais para um portal do Nether."
        },
        {
          "en": "Executive Premium jingle The Colossus, only more so, with four Gene Ports. It does not lift; it delegates.",
          "pt": "Executivo Jingle premium O Colosso, só que mais, com quatro Portas Genéticas. Ele não levanta nada; ele delega."
        },
        {
          "en": "Wheelhouse Rush Hour Drives without legs, seats two passengers, and on a road it has the right of way.",
          "pt": "Casa sobre Rodas Hora do Rush Anda sem pernas, leva dois passageiros e, na estrada, a preferência é dela."
        },
        {
          "en": "Skitter Dragline Walks up walls, clings to them, and swings from a hi-vis safety line.",
          "pt": "Rastejador Linha de Içar Sobe paredes, se agarra nelas e balança numa linha de segurança refletiva."
        },
        {
          "en": "Kite Talon Lift Flies, and carries anything up to sheep size in its talons.",
          "pt": "Pipa Içamento por Garras Voa, e leva nas garras qualquer coisa até o tamanho de uma ovelha."
        },
        {
          "en": "Chimera Graft Hits a creature, sniffs, gulps, and has its gene for 60 seconds. Three Gene Ports.",
          "pt": "Quimera Enxerto Acerta uma criatura, fareja, engole e fica com o gene dela por 60 segundos. Três Portas Genéticas."
        }
      ],
      "media": [
        "hopper_pogo",
        "bulwark_lift",
        "colossus_siege",
        "executive_jingle",
        "wheelhouse_rush_hour",
        "skitter_dragline",
        "kite_talon_lift",
        "chimera_graft"
      ],
      "memo": {
        "en": "Your choice of company vehicle will be discussed at your next review.",
        "pt": "A escolha do veículo da empresa entrará em sua próxima avaliação."
      }
    }
  ],
  "media": {
    "operation": {
      "caption": {
        "en": "The operation in real time, with sound. Sit down with Use and hold Sign on the chair's screen.",
        "pt": "A operação em tempo real, com som. Sente com Usar e segure Assinar na tela da cadeira."
      },
      "group": 0,
      "alt": {
        "en": "A patient in the Separation Chair in a tiled clinic: the barrier drops, the hood scans, the blade cuts and the claw carries the head into the jar on the tray",
        "pt": "Um paciente na Cadeira de Separação numa clínica azulejada: a barreira desce, o capuz escaneia, a lâmina corta e a garra leva a cabeça até o pote na bandeja"
      },
      "sound": true,
      "voiced": true,
      "title": {
        "en": "The operation",
        "pt": "A operação"
      },
      "duration": 15
    },
    "chair": {
      "caption": {
        "en": "The Separation Chair after an operation: the barrier up, the seat empty, and the patient's head in its jar on the tray to the left as the patient sits, its lid lamp green",
        "pt": "A Cadeira de Separação depois de uma operação: a barreira erguida, o assento vazio e a cabeça do paciente no pote, na bandeja à esquerda de quem senta, com a lâmpada da tampa acesa em verde"
      },
      "group": 0,
      "alt": {
        "en": "The Separation Chair after an operation: the barrier up, the seat empty, and the patient's head in its jar on the tray to the left as the patient sits, its lid lamp green",
        "pt": "A Cadeira de Separação depois de uma operação: a barreira erguida, o assento vazio e a cabeça do paciente no pote, na bandeja à esquerda de quem senta, com a lâmpada da tampa acesa em verde"
      },
      "still": true,
      "title": {
        "en": "The Separation Chair",
        "pt": "A Cadeira de Separação"
      }
    },
    "botch": {
      "caption": {
        "en": "A worn blade can botch it. DOLORES has a word for that.",
        "pt": "Uma lâmina gasta pode errar o corte. A DOLORES tem uma palavra para isso."
      },
      "group": 0,
      "alt": {
        "en": "The Separation Chair with a worn blade fumbles the cut, and the head ends up upside down in its jar",
        "pt": "A Cadeira de Separação com a lâmina gasta erra o corte, e a cabeça acaba de cabeça para baixo no pote"
      },
      "sound": true,
      "voiced": true,
      "title": {
        "en": "When surgery goes wrong",
        "pt": "Quando a cirurgia dá errado"
      },
      "duration": 16
    },
    "memo": {
      "caption": {
        "en": "DOLORES writes the first time anything happens to you. This one is about hands.",
        "pt": "A DOLORES escreve na primeira vez que algo acontece com você. Este é sobre mãos."
      },
      "group": 0,
      "alt": {
        "en": "Close in front of a jar, its headless body standing behind it with its arms over the lid; a memo from DOLORES in chat saying jars have no hands and where a Manipulator Arm comes from, its lines sitting above the jar's glass, saline and charge bars",
        "pt": "De perto, na frente de um pote, com o corpo sem cabeça dele em pé atrás, os braços sobre a tampa; um memorando da DOLORES no chat dizendo que potes não têm mãos e de onde vem um Braço Manipulador, com as linhas acima das barras de vidro, soro e carga do pote"
      },
      "still": true,
      "title": {
        "en": "A memo from DOLORES",
        "pt": "Um memorando da DOLORES"
      }
    },
    "handbook": {
      "caption": {
        "en": "The Employee Handbook, second edition.",
        "pt": "O Manual do Funcionário, segunda edição."
      },
      "group": 0,
      "alt": {
        "en": "The Employee Handbook, second edition, open in Patchouli on its landing page: the welcome text and the chapter icons",
        "pt": "O Manual do Funcionário, segunda edição, aberto no Patchouli na página inicial: o texto de boas-vindas e os ícones dos capítulos"
      },
      "still": true,
      "title": {
        "en": "The Employee Handbook",
        "pt": "O Manual do Funcionário"
      }
    },
    "carry_hug": {
      "caption": {
        "en": "Hugging your own head. Use it with an empty hand while you have a Head Satchel.",
        "pt": "Abraçando a própria cabeça. Use nela com a mão vazia, com uma Bolsa de Cabeça no inventário."
      },
      "group": 0,
      "alt": {
        "en": "A headless player walks towards the camera hugging a jar with a head in it, a hand on each side",
        "pt": "Um jogador sem cabeça anda em direção à câmera abraçando um pote com uma cabeça dentro, uma mão de cada lado"
      },
      "title": {
        "en": "Hug your own head",
        "pt": "Abrace a própria cabeça"
      },
      "duration": 4,
      "loop": true,
      "sound": true
    },
    "commute_bystander": {
      "caption": {
        "en": "Swap, from the outside. The body stands easy when you leave and shakes itself awake when you come back.",
        "pt": "A troca, vista de fora. O corpo fica em descanso quando você sai e acorda com um tremor quando você volta."
      },
      "group": 0,
      "alt": {
        "en": "A headless body beside its jar: it powers down and clasps its hands behind its back as the mind leaves, then a teal ring flashes round it as the mind comes back and it shakes awake",
        "pt": "Um corpo sem cabeça ao lado do seu pote: ele desliga e cruza as mãos atrás das costas quando a mente sai, depois um anel verde-azulado pisca em volta dele quando a mente volta e ele desperta com um tremor"
      },
      "title": {
        "en": "Body swap from the outside",
        "pt": "A troca vista de fora"
      },
      "duration": 5,
      "loop": true,
      "sound": true
    },
    "body_waiting": {
      "caption": {
        "en": "A body left standing: at attention, a fidget, sitting down after three minutes, and a wave when its jar comes to look (time sped up between clips).",
        "pt": "Um corpo deixado de pé: em posição de sentido, uma mexida, senta depois de três minutos e acena quando o pote vem olhar (tempo acelerado entre os trechos)."
      },
      "group": 0,
      "alt": {
        "en": "A headless body waiting at attention with its hands behind its back, patting its pockets, sitting down cross-legged, and waving at its jar",
        "pt": "Um corpo sem cabeça esperando em posição de sentido com as mãos atrás das costas, apalpando os bolsos, sentando de pernas cruzadas e acenando para o seu pote"
      },
      "title": {
        "en": "While your body waits",
        "pt": "Enquanto seu corpo espera"
      },
      "duration": 15,
      "loop": true,
      "sound": true
    },
    "corpse": {
      "caption": {
        "en": "A linked body dying where it stood.",
        "pt": "Um corpo conectado morrendo onde estava."
      },
      "group": 0,
      "alt": {
        "en": "Seen from the side, a headless body flinches, sits down hard as its knees go and tips onto its back",
        "pt": "Visto de lado, um corpo sem cabeça estremece, senta com força quando os joelhos cedem e tomba de costas"
      },
      "title": {
        "en": "When a linked body dies",
        "pt": "Quando o corpo conectado morre"
      },
      "duration": 3,
      "loop": true,
      "sound": true
    },
    "body_printer": {
      "caption": {
        "en": "A fresh body from the Body Printer. Press Print as a jar once it's loaded.",
        "pt": "Um corpo novo saindo da Impressora de Corpos. Aperte Imprimir como pote, com a máquina carregada."
      },
      "group": 0,
      "alt": {
        "en": "The Body Printer finishing a print: the booth door opens and a new body steps out",
        "pt": "A Impressora de Corpos terminando uma impressão: a porta da cabine abre e um corpo novo sai"
      },
      "sound": true,
      "title": {
        "en": "Print a spare body",
        "pt": "Imprima um corpo reserva"
      },
      "duration": 19
    },
    "jars": {
      "caption": {
        "en": "A Life Support Jar on a cow and a Compact Jar on a husk.",
        "pt": "Um Pote de Suporte Vital numa vaca e um Pote Compacto num zumbi-múmia."
      },
      "group": 0,
      "alt": {
        "en": "Left, a Life Support Jar riding a headless cow, its saline full and its brass collar round the base; right, a Compact Jar, head-sized, riding a headless husk",
        "pt": "À esquerda, um Pote de Suporte Vital montado numa vaca sem cabeça, com o soro cheio e o colar de latão em volta da base; à direita, um Pote Compacto, do tamanho de uma cabeça, montado num zumbi-múmia sem cabeça"
      },
      "still": true,
      "title": {
        "en": "Two jar sizes on hosts",
        "pt": "Dois tamanhos de pote"
      }
    },
    "jar_levels": {
      "caption": {
        "en": "You can read a jar from across the room. Saline shows through the glass, and the lid lamp pulses amber when charge runs low.",
        "pt": "Dá para ler um pote do outro lado da sala. O soro aparece pelo vidro, e a lâmpada da tampa pisca em âmbar quando a carga está baixa."
      },
      "group": 0,
      "alt": {
        "en": "Three heads set down side by side on the grass: a nearly dry jar whose lid lamp pulses amber, a half-full one and a full one, both with green lamps",
        "pt": "Três cabeças pousadas lado a lado na grama: um pote quase seco cuja lâmpada na tampa pulsa em âmbar, um meio cheio e um cheio, ambos com lâmpadas verdes"
      },
      "title": {
        "en": "Saline and low battery",
        "pt": "Soro e bateria fraca"
      },
      "duration": 3,
      "loop": true,
      "sound": true
    },
    "hud": {
      "caption": {
        "en": "The HUD while riding an enderman: the host panel at the top left, the jar's glass, saline and charge by the hotbar.",
        "pt": "O HUD montado num enderman: o painel do hospedeiro no alto à esquerda, e o vidro, o soro e a carga do pote junto à barra de atalhos."
      },
      "group": 0,
      "alt": {
        "en": "The HUD at GUI scale 3 while riding an enderman: the host panel at the top left; by the hotbar the enderman's two rows of hearts and under them the jar's three marked bars with their numbers, glass 10/10, charge 17%; no hearts or armour row of the jar's own",
        "pt": "O HUD na escala de interface 3, montado num enderman: o painel do hospedeiro no alto à esquerda; junto à barra de atalhos, as duas fileiras de corações do enderman e, abaixo delas, as três barras marcadas do pote com seus números, vidro 10/10, carga 17%; nenhuma fileira de corações ou de armadura do próprio pote"
      },
      "still": true,
      "title": {
        "en": "The enderman cockpit",
        "pt": "No comando de um enderman"
      }
    },
    "safety_placard": {
      "caption": {
        "en": "Use a Safety Placard to change the notice.",
        "pt": "Use a Placa de Segurança para trocar o aviso."
      },
      "group": 4,
      "alt": {
        "en": "A Safety Placard on a stone-brick wall used fourteen times, a notice a second: from \"HEADS MUST BE SECURED AT ALL TIMES\" through \"DOLORES IS LISTENING\" to the two new ones, \"QUIET FLOOR: THE WARDEN IS WORKING\" and \"PLEASE DO NOT TAP THE GLASS\"",
        "pt": "Uma Placa de Segurança numa parede de tijolos de pedra usada catorze vezes, um aviso por segundo: de \"CABEÇAS DEVEM FICAR PRESAS SEMPRE\" passando por \"DOLORES ESTÁ OUVINDO\" até os dois novos, \"SILÊNCIO: WARDEN TRABALHANDO\" e \"FAVOR NÃO BATER NO VIDRO\""
      },
      "title": {
        "en": "Change the safety notice",
        "pt": "Troque o aviso de segurança"
      },
      "duration": 14,
      "loop": true,
      "sound": true
    },
    "galvanic_pile": {
      "caption": {
        "en": "A Galvanic Pile digesting. Feed it rotten flesh.",
        "pt": "Uma Pilha Galvânica fazendo a digestão. Dê carne podre a ela."
      },
      "group": 4,
      "alt": {
        "en": "A Galvanic Pile at work: the press screw turning a quarter at a time, sparks at the terminals, the lamp pulsing amber",
        "pt": "Uma Pilha Galvânica trabalhando: o parafuso da prensa girando um quarto de volta por vez, faíscas nos terminais, a lâmpada pulsando em âmbar"
      },
      "title": {
        "en": "Power from rotten flesh",
        "pt": "Energia da carne podre"
      },
      "duration": 4,
      "loop": true,
      "sound": true
    },
    "charging_dock": {
      "caption": {
        "en": "Set your jar on a Charging Dock and watch the needle climb.",
        "pt": "Ponha o pote numa Base de Recarga e veja o ponteiro subir."
      },
      "group": 4,
      "alt": {
        "en": "A head in its jar on a Charging Dock: the knife switch closes and the dial needle climbs",
        "pt": "Uma cabeça no pote sobre uma Base de Recarga: a chave-faca fecha e o ponteiro do mostrador sobe"
      },
      "title": {
        "en": "Recharge your jar",
        "pt": "Recarregue o pote"
      },
      "duration": 5,
      "loop": true,
      "sound": true
    },
    "tesla_node": {
      "caption": {
        "en": "Two Tesla Nodes passing power. Link them with the Surgical Wrench, sender first.",
        "pt": "Dois Nós de Tesla passando energia. Ligue com a Chave Cirúrgica, primeiro o que envia."
      },
      "group": 4,
      "alt": {
        "en": "Two linked Tesla Nodes facing each other, a crackling arc running between their balls",
        "pt": "Dois Nós de Tesla ligados, um de frente para o outro, um arco crepitante correndo entre as esferas"
      },
      "title": {
        "en": "Link two Tesla Nodes",
        "pt": "Conecte dois Nós de Tesla"
      },
      "duration": 4,
      "loop": true,
      "sound": true
    },
    "life_support_cradle": {
      "caption": {
        "en": "Tucked in. Carrying your head, Use an empty Cradle.",
        "pt": "Bem acomodada. Carregando a cabeça, use um Berço vazio."
      },
      "group": 4,
      "alt": {
        "en": "A head docked in a Life Support Cradle: the blanket laid over it and the bellows on the back rising",
        "pt": "Uma cabeça acomodada num Berço de Suporte Vital: o cobertor estendido sobre ela e o fole nas costas subindo"
      },
      "title": {
        "en": "Tuck your head in",
        "pt": "Ponha a cabeça no Berço"
      },
      "duration": 6,
      "loop": true,
      "sound": true
    },
    "wheels": {
      "caption": {
        "en": "Half walking speed, and proud of it. Fit Wheels and press Drive.",
        "pt": "Metade da velocidade de caminhada, com orgulho. Instale as Rodinhas e aperte a tecla Rodinhas."
      },
      "group": 0,
      "alt": {
        "en": "A jar on four little wheels drives towards the camera across a stone yard",
        "pt": "Um pote sobre quatro rodinhas vem em direção à câmera por um pátio de pedra"
      },
      "sound": true,
      "title": {
        "en": "A jar on wheels",
        "pt": "Um pote sobre rodinhas"
      },
      "duration": 11
    },
    "telekinesis": {
      "caption": {
        "en": "Telekinesis. Ability grabs, looking moves it, Attack throws.",
        "pt": "Telecinese. Habilidade agarra, o olhar move, Atacar arremessa."
      },
      "group": 0,
      "alt": {
        "en": "A jar lifts a cow on a glowing line, swings it round and throws it out of shot",
        "pt": "Um pote ergue uma vaca numa linha brilhante, gira com ela e a arremessa para fora do quadro"
      },
      "sound": true,
      "title": {
        "en": "Throw with telekinesis",
        "pt": "Arremesse com telecinese"
      },
      "duration": 12
    },
    "laser": {
      "caption": {
        "en": "Crying at a pig, professionally. Press Secondary as a jar.",
        "pt": "Chorando num porco, com profissionalismo. Aperte Secundária como pote."
      },
      "group": 0,
      "alt": {
        "en": "A jar weeps a beam at a pig, which flashes red at each hit",
        "pt": "Um pote chora um feixe num porco, que pisca em vermelho a cada acerto"
      },
      "sound": true,
      "title": {
        "en": "The Lacrimal Laser",
        "pt": "O Laser Lacrimal"
      },
      "duration": 12
    },
    "roll": {
      "caption": {
        "en": "No wheels? Press Drive anyway. The jar tips over and rolls, very slowly.",
        "pt": "Sem rodinhas? Aperte a tecla Rodinhas mesmo assim. O pote tomba e rola, bem devagar."
      },
      "group": 0,
      "alt": {
        "en": "A jar lying on its side rolls slowly across the grass",
        "pt": "Um pote deitado de lado rola devagar pela grama"
      },
      "title": {
        "en": "Rolling without wheels",
        "pt": "Rolando sem rodinhas"
      },
      "duration": 6,
      "loop": true,
      "sound": true
    },
    "cork": {
      "caption": {
        "en": "Pop. Use the Surgical Saw on a creature at half its health or less.",
        "pt": "Pop. Use a Serra Cirúrgica numa criatura com metade da vida ou menos."
      },
      "group": 1,
      "alt": {
        "en": "Close on a weakened cow as the Surgical Saw takes its head off: the head pops up out of the neck and turns over",
        "pt": "De perto, uma vaca enfraquecida perde a cabeça para a Serra Cirúrgica: a cabeça salta do pescoço e dá uma cambalhota"
      },
      "sound": true,
      "title": {
        "en": "The Surgical Saw",
        "pt": "A Serra Cirúrgica"
      },
      "duration": 12
    },
    "hosts": {
      "caption": {
        "en": "A cow, an enderman and a creeper, each under new management.",
        "pt": "Uma vaca, um enderman e um creeper, todos sob nova direção."
      },
      "group": 1,
      "alt": {
        "en": "A cow, an enderman and a creeper with differently fitted jar supports.",
        "pt": "Uma vaca, um enderman e um creeper com suportes diferentes para os potes."
      },
      "still": true,
      "title": {
        "en": "Under new management",
        "pt": "Sob nova direção"
      }
    },
    "seat": {
      "caption": {
        "en": "Boarding. The collar locks round the jar.",
        "pt": "Embarque. O colar trava em volta do pote."
      },
      "group": 1,
      "alt": {
        "en": "A jar climbs onto a headless cow's neck: the cow braces under it and a brass collar twists home round the jar's base",
        "pt": "Um pote sobe no pescoço de uma vaca sem cabeça: a vaca firma as pernas sob ele e um colar de latão gira até travar em volta da base do pote"
      },
      "title": {
        "en": "Boarding a cow",
        "pt": "Embarcando numa vaca"
      },
      "duration": 2,
      "loop": true,
      "sound": true
    },
    "company_gym": {
      "caption": {
        "en": "The company gym. Hosts on Treadmills make the power; the placards provide the motivation.",
        "pt": "A academia da empresa. Os hospedeiros nas Esteiras geram a energia; as placas cuidam da motivação."
      },
      "group": 1,
      "alt": {
        "en": "The company gym: a headless cow, chicken, horse and spider walk in place on Treadmills in a row against a brick wall, under two Safety Placards showing \"A HEALTHY BODY IS A PRODUCTIVE BODY\"",
        "pt": "A academia da empresa: uma vaca, uma galinha, um cavalo e uma aranha sem cabeça caminham sem sair do lugar em Esteiras enfileiradas junto a uma parede de tijolos, sob duas Placas de Segurança com \"CORPO SAUDÁVEL, CORPO PRODUTIVO\""
      },
      "title": {
        "en": "The company gym",
        "pt": "A academia da empresa"
      },
      "duration": 5,
      "loop": true,
      "sound": true
    },
    "fly": {
      "caption": {
        "en": "On a flier, hold Jump to climb and Sneak to come down and get off.",
        "pt": "Num voador, segure Pular para subir e Agachar para descer e sair."
      },
      "group": 1,
      "alt": {
        "en": "Seen from the side, a jar riding a headless bat climbs past a row of log posts, flies on, then sinks to the grass and sits there as the bat flies off",
        "pt": "Visto de lado, um pote montado num morcego sem cabeça sobe passando por uma fileira de postes de tronco, segue voando, depois desce até a grama e fica lá sentado enquanto o morcego vai embora voando"
      },
      "title": {
        "en": "Flying your host",
        "pt": "Em voo com o hospedeiro"
      },
      "duration": 8,
      "loop": true,
      "sound": true
    },
    "spider_walker_climb": {
      "caption": {
        "en": "Walk a Spider Walker into a wall and it keeps going.",
        "pt": "Ande com um Andador Aranha contra a parede e ele segue em frente."
      },
      "group": 1,
      "alt": {
        "en": "A jar in a Spider Walker walks up to a stone-brick wall and climbs straight up it",
        "pt": "Um pote num Andador Aranha caminha até um muro de tijolos de pedra e sobe direto por ele"
      },
      "sound": true,
      "title": {
        "en": "Spider Walker wall climb",
        "pt": "O Andador Aranha escala o muro"
      },
      "duration": 10
    },
    "rover_sprint": {
      "caption": {
        "en": "The Rover's sprint. Press Ability.",
        "pt": "A disparada do Rover. Aperte Habilidade."
      },
      "group": 1,
      "alt": {
        "en": "From behind and to one side, a jar on a Rover drives off down a stone road past a row of log posts",
        "pt": "De trás e de lado, um pote num Rover sai dirigindo por uma estrada de pedra, passando por uma fileira de postes de tronco"
      },
      "title": {
        "en": "The Rover sprints",
        "pt": "A disparada do Rover"
      },
      "duration": 5,
      "loop": true,
      "sound": true
    },
    "lunk_toss": {
      "caption": {
        "en": "The Lunk's toss. Look at a creature within 4 blocks and press Ability.",
        "pt": "O arremesso do Brutamontes. Olhe para uma criatura a até 4 blocos e aperte Habilidade."
      },
      "group": 1,
      "alt": {
        "en": "From behind, a jar in a Lunk lifts a pig overhead in its fists and throws it high into the air",
        "pt": "De trás, um pote num Brutamontes ergue um porco acima da cabeça com os punhos e o joga bem alto no ar"
      },
      "title": {
        "en": "The Lunk toss",
        "pt": "O arremesso do Brutamontes"
      },
      "duration": 3,
      "loop": true,
      "sound": true
    },
    "heads_rung": {
      "caption": {
        "en": "Ringing down the row: chicken, cow, creeper, blaze, ghast. HR translates.",
        "pt": "Tocando a fileira inteira: galinha, vaca, creeper, blaze, ghast. O RH traduz."
      },
      "group": 2,
      "alt": {
        "en": "Walking along a row of jarred mob heads and ringing each one; their lines and HR's translations appear on screen",
        "pt": "Passando por uma fileira de cabeças no pote e tocando cada uma; as falas e as traduções do RH aparecem na tela"
      },
      "sound": true,
      "title": {
        "en": "HR translates five heads",
        "pt": "O RH traduz cinco cabeças"
      },
      "duration": 16
    },
    "jarred_head": {
      "caption": {
        "en": "A jarred villager keeping an eye on you.",
        "pt": "Um aldeão no pote de olho em você."
      },
      "group": 2,
      "alt": {
        "en": "A placed jarred villager head in its jar turning to follow a player who walks past behind it, comes round beside it and rings it; it answers over the jar: \"Hrm. Is that a jar?\"",
        "pt": "Uma cabeça de aldeão colocada, no seu pote, girando para acompanhar um jogador que passa atrás dela, dá a volta até ficar ao lado e toca a campainha; ela responde sobre o pote: \"Hrm. Isso é um pote?\""
      },
      "title": {
        "en": "A villager is watching",
        "pt": "Um aldeão de olho em você"
      },
      "duration": 12,
      "loop": true,
      "sound": true
    },
    "ghast_tear": {
      "caption": {
        "en": "The Grief Counsellor's first tear, at dawn.",
        "pt": "A primeira lágrima do Apoio ao Luto, ao amanhecer."
      },
      "group": 2,
      "alt": {
        "en": "A fed ghast head in its jar at dawn: \"The Grief Counsellor has produced a tear. Nothing personal.\" appears over the jar, a Ghast Tear drops down the front of the plinth to its foot by the bowl, green sparkles of the dawn's pay rise, and the subtitles read \"Ghast head weeps\" and \"Pay clinks into tray\"",
        "pt": "Uma cabeça de ghast alimentada no pote, ao amanhecer: \"O Apoio ao Luto produziu uma lágrima. Não é pessoal.\" aparece sobre o pote, uma Lágrima de Ghast desce pela frente do pedestal até o pé dele, junto à tigela, sobem os brilhos verdes do pagamento do amanhecer, e as legendas dizem \"Cabeça de ghast chora\" e \"Pagamento tilinta na bandeja\""
      },
      "title": {
        "en": "A ghast’s first tear",
        "pt": "A primeira lágrima do ghast"
      },
      "duration": 7,
      "loop": true,
      "sound": true
    },
    "slime_executive": {
      "caption": {
        "en": "A whole slime, sawn into an Executive jar.",
        "pt": "Um slime inteiro, serrado para dentro de um pote Executivo."
      },
      "group": 2,
      "alt": {
        "en": "A size-4 slime sawn whole into an Executive Life Support Jar and set down on its plinth: the green cube floats in the middle of the saline, its face to you, the plinth's empty bowl and spoon at its front corner",
        "pt": "Um slime de tamanho 4 serrado inteiro para dentro de um Pote de Suporte Vital Executivo e colocado no pedestal: o cubo verde flutua no meio do soro, de frente para você, com a tigela vazia e a colher do pedestal no canto da frente"
      },
      "still": true,
      "title": {
        "en": "A slime in an Executive Jar",
        "pt": "Um slime no Pote Executivo"
      }
    },
    "turret_pedestal": {
      "caption": {
        "en": "A blaze head on guard duty. A Turret Pedestal needs a jarred mob head and power.",
        "pt": "Uma cabeça de blaze de plantão. O Pedestal de Torreta precisa de uma cabeça de criatura no pote e de energia."
      },
      "group": 4,
      "alt": {
        "en": "A Turret Pedestal with a blaze head in its jar swings round and fires at a zombie",
        "pt": "Um Pedestal de Torreta com uma cabeça de blaze no pote gira e atira num zumbi"
      },
      "sound": true,
      "title": {
        "en": "A blaze on guard duty",
        "pt": "Um blaze de plantão"
      },
      "duration": 13
    },
    "lookout": {
      "caption": {
        "en": "The cow raises the alarm and the skeleton head next door does the shooting.",
        "pt": "A vaca dá o alarme e a cabeça de esqueleto ao lado cuida dos tiros."
      },
      "group": 4,
      "alt": {
        "en": "Two Turret Pedestals with a Galvanic Pile between them, a comparator and a redstone lamp behind the left one: a zombie walks in from far off, the cow Lookout says \"Moo! Intruder at the canteen.\" over its jar, the zombie glows and the lamp lights; the skeleton head beside it shoots until the zombie falls, and the lamp goes out",
        "pt": "Dois Pedestais de Torreta com uma Pilha Galvânica entre eles, um comparador e uma lâmpada de redstone atrás do da esquerda: um zumbi chega de longe, o Vigia vaca diz \"Muu! Intruso na cantina.\" sobre o pote, o zumbi brilha e a lâmpada acende; a cabeça de esqueleto ao lado atira até o zumbi cair, e a lâmpada apaga"
      },
      "title": {
        "en": "A cow sounds the alarm",
        "pt": "Uma vaca dá o alarme"
      },
      "duration": 11,
      "loop": true,
      "sound": true
    },
    "cerebral_array": {
      "caption": {
        "en": "A fed Cerebral Array at work, the chairman's gavel lifting.",
        "pt": "Uma Matriz Cerebral alimentada trabalhando, o martelo do presidente subindo."
      },
      "group": 4,
      "alt": {
        "en": "A Cerebral Array with its rack of nine heads (a pig's and a creeper's among them) in their small jars, the gavel on top lifting and dropping",
        "pt": "Uma Matriz Cerebral com seu rack de nove cabeças (entre elas a de um porco e a de um creeper) em potinhos, o martelo no topo subindo e descendo"
      },
      "title": {
        "en": "The Cerebral Array",
        "pt": "A Matriz Cerebral"
      },
      "duration": 6,
      "loop": true,
      "sound": true
    },
    "employee_mount": {
      "caption": {
        "en": "Payday. One emerald, from the chest next door.",
        "pt": "Dia de pagamento. Uma esmeralda, do baú ao lado."
      },
      "group": 4,
      "alt": {
        "en": "An Employee Mount seen from its own side: payday, an emerald on the tray with green sparkles",
        "pt": "Um Suporte de Funcionário visto de lado: dia de pagamento, uma esmeralda na bandeja com brilhos verdes"
      },
      "title": {
        "en": "One emerald on payday",
        "pt": "Uma esmeralda de salário"
      },
      "duration": 4,
      "loop": true,
      "sound": true
    },
    "neural_socket": {
      "caption": {
        "en": "Plugged in. As a jar, Use the Neural Socket.",
        "pt": "Conectado. Como pote, use o Soquete Neural."
      },
      "group": 4,
      "alt": {
        "en": "A jar plugged into a Neural Socket: the channel bars on its sides and bands light and change as its outputs are set",
        "pt": "Um pote conectado a um Soquete Neural: as barras de canal nas laterais e as faixas acendem e mudam conforme as saídas são ajustadas"
      },
      "title": {
        "en": "Plug into the Neural Socket",
        "pt": "Conecte o pote ao Soquete Neural"
      },
      "duration": 4,
      "loop": true,
      "sound": true
    },
    "shelf_leave": {
      "caption": {
        "en": "A day of shelf leave.",
        "pt": "Um dia de folga na prateleira."
      },
      "group": 4,
      "title": {
        "en": "A day of shelf leave",
        "pt": "Folga na prateleira"
      },
      "duration": 8,
      "loop": true,
      "sound": true
    },
    "tin": {
      "caption": {
        "en": "The donation tin.",
        "pt": "A lata de doações."
      },
      "group": 4,
      "title": {
        "en": "The donation tin",
        "pt": "A lata de doações"
      },
      "duration": 6,
      "loop": true,
      "sound": true
    },
    "gantry_build": {
      "caption": {
        "en": "A Bulwark assembling itself. The arm does the welding.",
        "pt": "Um Baluarte se montando sozinho. O braço cuida da solda."
      },
      "group": 1,
      "alt": {
        "en": "A Bulwark assembling itself on the Assembly Gantry while the arm welds",
        "pt": "Um Baluarte se montando no Pórtico de Montagem enquanto o braço solda"
      },
      "sound": true,
      "title": {
        "en": "Assembling a Bulwark",
        "pt": "Montagem do Baluarte"
      },
      "duration": 15
    },
    "golden_parachute": {
      "caption": {
        "en": "The Golden Parachute fires by itself when a hit leaves a piloted mecha under 10% health.",
        "pt": "O Paraquedas Dourado dispara sozinho quando um golpe deixa um mecha pilotado com menos de 10% da vida."
      },
      "group": 1,
      "alt": {
        "en": "From the side, a Hopper takes a last hit and flashes red; the jar is fired up out of its hoop, a gold canopy opens over it, and it drifts down to land beside the empty machine",
        "pt": "De lado, um Saltador leva um último golpe e pisca em vermelho; o pote é disparado para cima para fora do aro, um dossel dourado se abre sobre ele, e ele desce flutuando até pousar ao lado da máquina vazia"
      },
      "title": {
        "en": "The Golden Parachute",
        "pt": "O Paraquedas Dourado"
      },
      "duration": 4,
      "loop": true,
      "sound": true
    },
    "plasma_lance": {
      "caption": {
        "en": "A Plasma Lance. Hold the arm's button and the beam follows your aim.",
        "pt": "Uma Lança de Plasma. Segure o botão do braço e o feixe segue a sua mira."
      },
      "group": 1,
      "alt": {
        "en": "From behind and to one side, a Hopper raises its arm and a thin copper beam runs from the lance's tip to a cow, which catches fire; the beam cuts out and the cow burns on",
        "pt": "Por trás e de lado, um Saltador ergue o braço e um feixe fino de cobre vai da ponta da lança até uma vaca, que pega fogo; o feixe se apaga e a vaca continua queimando"
      },
      "title": {
        "en": "Firing the Plasma Lance",
        "pt": "Disparo da Lança de Plasma"
      },
      "duration": 4,
      "loop": true,
      "sound": true
    },
    "limp": {
      "caption": {
        "en": "Dents show where a mecha was hit. This one was hit on the left.",
        "pt": "Os amassados mostram onde o mecha apanhou. Este apanhou do lado esquerdo."
      },
      "group": 1,
      "alt": {
        "en": "From the front, a Bulwark dented along its left flank limps towards you, its left boot dragging and its left arm hanging",
        "pt": "Pela frente, um Baluarte amassado ao longo do flanco esquerdo vem mancando na sua direção, arrastando a bota esquerda e com o braço esquerdo caído"
      },
      "title": {
        "en": "A mecha with a limp",
        "pt": "Um mecha mancando"
      },
      "duration": 4,
      "loop": true,
      "sound": true
    },
    "mecha_row": {
      "caption": {
        "en": "Eight frames and three shells, posed for the annual report.",
        "pt": "Oito estruturas e três cascos, posando para o relatório anual."
      },
      "group": 1,
      "alt": {
        "en": "All eleven standing on the grass in three ranks, fronts to the camera: at the back the Executive, Colossus and Wheelhouse; in the middle the Kite, Skitter, Chimera and Bulwark; in front the Spider Walker, Rover, Lunk and Hopper",
        "pt": "Os onze de pé na grama em três fileiras, de frente para a câmera: atrás o Executivo, o Colosso e a Casa sobre Rodas; no meio a Pipa, o Rastejador, a Quimera e o Baluarte; na frente o Andador Aranha, o Rover, o Brutamontes e o Saltador"
      },
      "still": true,
      "title": {
        "en": "The annual mecha photo",
        "pt": "A foto anual dos mechas"
      }
    },
    "cow_gene": {
      "caption": {
        "en": "One cow, sampled, spun and read. Ruminant Gut is now on file.",
        "pt": "Uma vaca amostrada, centrifugada e lida. A Pança Ruminante já está no cadastro."
      },
      "group": 3,
      "alt": {
        "en": "A syringe jabbed into a cow beside the genetics machines: an advancement toast and a memo from DOLORES appear",
        "pt": "Uma seringa espetada numa vaca ao lado das máquinas de genética: aparecem um aviso de conquista e um memorando da DOLORES"
      },
      "sound": true,
      "title": {
        "en": "Decoding a cow",
        "pt": "Decifrando uma vaca"
      },
      "duration": 13
    },
    "leech_jar": {
      "caption": {
        "en": "A Leech Jar takes a sample from the cow beside it every 30 seconds, unsupervised.",
        "pt": "O Pote de Sanguessugas tira uma amostra da vaca ao lado a cada 30 segundos, sem supervisão."
      },
      "group": 3,
      "alt": {
        "en": "A Leech Jar seen from the front, a cow behind it flashing red as a sample is drawn, the crank turning",
        "pt": "Um Pote de Sanguessugas visto de frente, com uma vaca atrás piscando em vermelho enquanto uma amostra é tirada e a manivela girando"
      },
      "title": {
        "en": "The Leech Jar",
        "pt": "O Pote de Sanguessugas"
      },
      "duration": 6,
      "loop": true,
      "sound": true
    },
    "centrifuge": {
      "caption": {
        "en": "Blood Samples in, DNA Fractions out.",
        "pt": "Entram Amostras de Sangue, saem Frações de DNA."
      },
      "group": 3,
      "alt": {
        "en": "The Centrifuge spins four samples up; with two taken out it starts to wobble",
        "pt": "A Centrífuga gira quatro amostras; quando duas são retiradas, ela começa a balançar"
      },
      "sound": true,
      "title": {
        "en": "From blood to DNA",
        "pt": "Do sangue ao DNA"
      },
      "duration": 16
    },
    "gene_splicer": {
      "caption": {
        "en": "Pick the genes, load gel and a bottle, press Splice.",
        "pt": "Escolha os genes, ponha o gel e uma garrafa, aperte Emendar."
      },
      "group": 3,
      "alt": {
        "en": "Close on the Gene Splicer in the clinic as a splice runs from the start",
        "pt": "De perto, o Emendador de Genes na clínica fazendo uma emenda do começo ao fim"
      },
      "sound": true,
      "title": {
        "en": "Splicing genes",
        "pt": "Emendando genes"
      },
      "duration": 15
    },
    "staff_directory": {
      "caption": {
        "en": "The Staff Directory. Point at a blank cell to see where the creature lives and what to draw its blood with.",
        "pt": "O Cadastro de Pessoal. Aponte para uma célula em branco para ver onde a criatura vive e com o que tirar o sangue dela."
      },
      "group": 3,
      "alt": {
        "en": "The DNA Sequencer's Directory tab: \"Staff Directory, 2 of 77 on file\", rows of spawn eggs under Livestock, Field Office, Logistics, Security and Night Shift, the sampled cow and pig undimmed with their stamps; pointing at the blank Mooshroom and Sheep cells shows where they live, the jar they want, their blood, the tool and their genes at 0% read; scrolled down, the blank Stray cell says \"Found near: snowy plains, ice spikes and frozen places. Any jar. Marrow Drill, not a syringe.\"",
        "pt": "A aba Cadastro de Pessoal do Sequenciador de DNA: \"Cadastro de Pessoal, 2 de 77 cadastrados\", fileiras de ovos geradores sob Pecuária, Trabalho de Campo, Logística, Segurança e Turno da Noite, com a vaca e o porco já amostrados sem esmaecer e com seus carimbos; apontar para as células em branco da Mooshroom e da Ovelha mostra onde vivem, o pote que pedem, o sangue, a ferramenta e os genes com 0% lido; mais abaixo, a célula em branco do Errante diz \"Onde achar: planícies nevadas, picos de gelo e o gelo. Qualquer pote. Broca de Medula, não seringa.\""
      },
      "title": {
        "en": "The Staff Directory",
        "pt": "O Cadastro de Pessoal"
      },
      "duration": 8,
      "loop": true,
      "sound": true
    },
    "detail_of_six": {
      "caption": {
        "en": "A detail of six on the way home, Ernest in the hard hat.",
        "pt": "Uma equipe de seis voltando para casa, com o Ernest de capacete."
      },
      "group": 2,
      "alt": {
        "en": "At sunset a player walks backwards across a field while a detail of six keeps close in front of them, each wearing a teal staff badge: a zombie in a yellow Hard Hat named Ernest, two spiders, a skeleton, a wolf and a cat",
        "pt": "Ao pôr do sol, um jogador anda de costas por um campo enquanto uma equipe de seis o acompanha de perto, à frente dele, cada um com um crachá de funcionário azul-petróleo: um zumbi de Capacete de Obra amarelo chamado Ernest, duas aranhas, um esqueleto, um lobo e um gato"
      },
      "title": {
        "en": "Six employees head home",
        "pt": "Seis funcionários voltam para casa"
      },
      "duration": 7,
      "loop": true,
      "sound": true
    },
    "lanyard_hire": {
      "caption": {
        "en": "Hiring the short way. Wear the candidate down, then use the Staff Lanyard.",
        "pt": "Contratação do jeito rápido. Canse o candidato e depois use o Crachá de Funcionário."
      },
      "group": 2,
      "alt": {
        "en": "At dusk, a zombie is struck twice, given a Staff Lanyard, and walks to the Time Clock",
        "pt": "Ao entardecer, um zumbi leva dois golpes, recebe um Crachá de Funcionário e caminha até o Relógio de Ponto"
      },
      "sound": true,
      "title": {
        "en": "Hiring with a lanyard",
        "pt": "Contratação com crachá"
      },
      "duration": 19
    },
    "dusk_queue": {
      "caption": {
        "en": "Dusk, and the night shift queues to punch in.",
        "pt": "Fim de tarde, e o turno da noite faz fila para bater o ponto."
      },
      "group": 2,
      "alt": {
        "en": "At dusk, lanyarded zombies queue at the Time Clock and punch in one by one",
        "pt": "Ao entardecer, zumbis de crachá fazem fila no Relógio de Ponto e batem o ponto um a um"
      },
      "sound": true,
      "title": {
        "en": "The night shift clocks in",
        "pt": "O turno da noite bate ponto"
      },
      "duration": 18
    },
    "secondment_climb": {
      "caption": {
        "en": "A skeleton head seconded to a spider, working from the top of the wall.",
        "pt": "Uma cabeça de esqueleto destacada para uma aranha, trabalhando do alto do muro."
      },
      "group": 2,
      "alt": {
        "en": "A headless spider with a skeleton head in a jar on its collar climbs a stone-brick wall",
        "pt": "Uma aranha sem cabeça com uma cabeça de esqueleto no pote na coleira escala um muro de tijolos de pedra"
      },
      "sound": true,
      "title": {
        "en": "A skeleton on spider legs",
        "pt": "Um esqueleto com pernas de aranha"
      },
      "duration": 13
    },
    "redundancy_package": {
      "caption": {
        "en": "Let go by a ravager, with a gold canopy and its file intact.",
        "pt": "Dispensada de um devastador, com velame dourado e a ficha intacta."
      },
      "group": 2,
      "alt": {
        "en": "A seconded host falls from a ledge; the jar floats down under a small gold canopy and lands as a placed jarred head",
        "pt": "Um hospedeiro destacado cai de uma beirada; o pote desce sob um pequeno dossel dourado e pousa como uma cabeça no pote"
      },
      "sound": true,
      "title": {
        "en": "A soft landing after dismissal",
        "pt": "Demitido de paraquedas"
      },
      "duration": 10
    },
    "hero": {
      "caption": {
        "en": "The Mailroom at sunset. One employee has already become a statue.",
        "pt": "Fim de tarde na Sala de Correspondência. Um funcionário já virou estátua."
      },
      "group": 4,
      "title": {
        "en": "Sunset in the Mailroom",
        "pt": "A Sala de Correspondência à tarde"
      },
      "duration": 13,
      "loop": true,
      "sound": true
    },
    "copper-contract-sorting": {
      "caption": {
        "en": "A copper golem sorts a delivery by hand. Both hands, in fact.",
        "pt": "Um golem de cobre separa a entrega à mão. Com as duas, na verdade."
      },
      "group": 4,
      "title": {
        "en": "A copper golem sorts mail",
        "pt": "Um golem separa encomendas"
      },
      "duration": 10,
      "loop": true,
      "sound": true
    },
    "copper-shrug": {
      "caption": {
        "en": "Every chest is full. The gold goes back to the sender.",
        "pt": "Não há baú para o ouro. A remessa volta ao remetente."
      },
      "group": 4,
      "title": {
        "en": "Return to sender",
        "pt": "De volta ao remetente"
      },
      "duration": 7,
      "loop": true,
      "sound": true
    },
    "clerk_files": {
      "caption": {
        "en": "The Records Clerk files a block without leaving the jar.",
        "pt": "O Arquivista arquiva um bloco sem sair do pote."
      },
      "group": 4,
      "title": {
        "en": "Filing blocks from a jar",
        "pt": "O Arquivista em seu pote"
      },
      "duration": 3,
      "loop": true,
      "sound": true
    },
    "patina": {
      "caption": {
        "en": "Four days without an injury. Four shades greener.",
        "pt": "Quatro dias sem acidentes. Quatro tons a mais de verde."
      },
      "group": 4,
      "title": {
        "en": "Four shades of copper",
        "pt": "Quatro tons de cobre"
      },
      "duration": 5,
      "loop": true,
      "sound": true
    },
    "golem_hard_hat": {
      "caption": {
        "en": "An antenna needs a hole in the Hard Hat.",
        "pt": "A antena exige um furo no capacete."
      },
      "group": 4,
      "title": {
        "en": "A hard hat for an antenna",
        "pt": "Um capacete com furo para a antena"
      },
      "duration": 12,
      "loop": true,
      "sound": true
    },
    "golem_blinks": {
      "caption": {
        "en": "A moment of reflection.",
        "pt": "Um momento de reflexão."
      },
      "group": 4,
      "title": {
        "en": "A copper golem blinks",
        "pt": "Um golem de cobre pisca"
      },
      "duration": 3,
      "loop": true,
      "sound": true
    },
    "golem_row_day_night": {
      "caption": {
        "en": "The night shift.",
        "pt": "O turno da noite."
      },
      "group": 4,
      "still": true,
      "title": {
        "en": "Golems on the night shift",
        "pt": "Golems no turno da noite"
      }
    },
    "fair_wax": {
      "caption": {
        "en": "A new union member presents its first demand. Wax.",
        "pt": "Um novo sindicalizado apresenta sua primeira reivindicação. Cera."
      },
      "group": 4,
      "title": {
        "en": "The union demands wax",
        "pt": "O sindicato exige cera"
      },
      "duration": 8,
      "loop": true,
      "sound": true
    },
    "wellness_bolt": {
      "caption": {
        "en": "A lightning strike takes a little green off the team.",
        "pt": "Um raio tira um pouco do verde da equipe."
      },
      "group": 4,
      "title": {
        "en": "Lightning removes the patina",
        "pt": "Um raio remove a pátina"
      },
      "duration": 8,
      "loop": true,
      "sound": true
    },
    "copper-retirement": {
      "caption": {
        "en": "A copper golem retires on the spot.",
        "pt": "Um golem de cobre se aposenta ali mesmo."
      },
      "group": 4,
      "title": {
        "en": "A golem retires on the spot",
        "pt": "Aposentadoria instantânea"
      },
      "duration": 8,
      "loop": true,
      "sound": true
    },
    "copper-recall": {
      "caption": {
        "en": "An axe brings the retiree back with its old grade intact.",
        "pt": "O aposentado volta ao cargo de antes com uma ajudinha do machado."
      },
      "group": 4,
      "title": {
        "en": "Back to work by axe",
        "pt": "De volta à ativa com um machado"
      },
      "duration": 7,
      "loop": true,
      "sound": true
    },
    "copper_week_dressing": {
      "caption": {
        "en": "The mascot declares a celebration. Bunting follows.",
        "pt": "O mascote decreta uma festa. Surgem as bandeirinhas."
      },
      "group": 4,
      "title": {
        "en": "Copper Week decorations",
        "pt": "Bandeirinhas da Semana do Cobre"
      },
      "duration": 5,
      "loop": true,
      "sound": true
    },
    "copper-pension": {
      "caption": {
        "en": "A retired copper golem would like a word about its missing pension.",
        "pt": "Um golem de cobre aposentado quer saber por que a aposentadoria não caiu na conta."
      },
      "group": 4,
      "title": {
        "en": "The pension question",
        "pt": "A questão da aposentadoria"
      },
      "duration": 6,
      "loop": true,
      "sound": true
    },
    "tank_self": {
      "caption": {
        "en": "A volunteer leaves the Downsizing Tank considerably smaller.",
        "pt": "Um voluntário sai bem menor do Tanque de Enxugamento."
      },
      "group": 0,
      "title": {
        "en": "Volunteer for downsizing",
        "pt": "Seja voluntário no Enxugamento"
      },
      "duration": 16,
      "loop": true,
      "sound": true
    },
    "rehydration_head": {
      "caption": {
        "en": "Four stages in the Cradle restore the missing 40%.",
        "pt": "Quatro etapas no Berço devolvem os 40% que faltavam."
      },
      "group": 0,
      "title": {
        "en": "Getting your head back to size",
        "pt": "A cabeça volta ao tamanho normal"
      },
      "duration": 20,
      "loop": true,
      "sound": true
    },
    "overflow_bell": {
      "caption": {
        "en": "The ravager gets the largest bell. The chicken gets a jar.",
        "pt": "O devastador ganha a maior campânula. A galinha ganha um pote."
      },
      "group": 0,
      "title": {
        "en": "A bell for a ravager",
        "pt": "Uma campânula para o devastador"
      },
      "duration": 2,
      "loop": true,
      "sound": true
    },
    "cerebral_array_jury": {
      "caption": {
        "en": "A full Board votes from nine full-size jars.",
        "pt": "O Conselho em peso vota em nove potes de tamanho real."
      },
      "group": 0,
      "title": {
        "en": "Nine jars vote",
        "pt": "Nove potes votam"
      },
      "duration": 4,
      "loop": true,
      "sound": true
    },
    "employee_mount_cubicle": {
      "caption": {
        "en": "A villager files a complaint by telephone.",
        "pt": "Um aldeão registra uma queixa por telefone."
      },
      "group": 0,
      "title": {
        "en": "A villager calls to complain",
        "pt": "Um aldeão liga para reclamar"
      },
      "duration": 4,
      "loop": true,
      "sound": true
    },
    "heads_1to1": {
      "caption": {
        "en": "Heads displayed at their true size.",
        "pt": "Cabeças em tamanho natural."
      },
      "group": 0,
      "still": true,
      "title": {
        "en": "Life-size heads",
        "pt": "Cabeças em tamanho natural"
      }
    },
    "reduced_jar": {
      "caption": {
        "en": "The Reduced Jar in service.",
        "pt": "O Pote Reduzido em serviço."
      },
      "group": 0,
      "still": true,
      "title": {
        "en": "The Reduced Jar",
        "pt": "O Pote Reduzido"
      }
    },
    "bat_after_turn": {
      "caption": {
        "en": "The Sonar Dome keeps the jar level through a turn.",
        "pt": "A Cúpula Sonar mantém o pote nivelado na curva."
      },
      "group": 1,
      "title": {
        "en": "A bat takes a turn",
        "pt": "Um morcego faz a curva"
      },
      "duration": 4,
      "loop": true,
      "sound": true
    },
    "horse_tq_after": {
      "caption": {
        "en": "A horse takes the new leather yoke for a walk.",
        "pt": "Um cavalo sai para passear com a canga nova de couro."
      },
      "group": 1,
      "title": {
        "en": "The horse’s leather yoke",
        "pt": "A canga de couro do cavalo"
      },
      "duration": 1,
      "loop": true,
      "sound": true
    },
    "before_after_cat": {
      "caption": {
        "en": "A cat trades the full-size yoke for a low tray.",
        "pt": "O gato troca a canga grande por uma bandeja baixa."
      },
      "group": 1,
      "title": {
        "en": "A better fit for cats",
        "pt": "Uma bandeja sob medida para gatos"
      },
      "duration": 4,
      "loop": true,
      "sound": true
    },
    "after_phantom_fly": {
      "caption": {
        "en": "A phantom banks with the jar between its wings.",
        "pt": "Um phantom faz a curva com o pote entre as asas."
      },
      "group": 1,
      "title": {
        "en": "Between a phantom’s wings",
        "pt": "Entre as asas de um phantom"
      },
      "duration": 3,
      "loop": true,
      "sound": true
    },
    "haul_over_wall": {
      "caption": {
        "en": "Air Freight takes the short route between two chests.",
        "pt": "O Frete Aéreo pega o atalho entre dois baús."
      },
      "group": 5,
      "title": {
        "en": "Air freight over the wall",
        "pt": "Frete aéreo por cima do muro"
      },
      "duration": 9,
      "loop": true,
      "sound": true
    },
    "rideshare_booster": {
      "caption": {
        "en": "A booster seat buckles a jar into the front row.",
        "pt": "A cadeirinha prende o pote no banco da frente."
      },
      "group": 5,
      "title": {
        "en": "A booster seat for jars",
        "pt": "Uma cadeirinha para potes"
      },
      "duration": 2,
      "loop": true,
      "sound": true
    },
    "courier_seat": {
      "caption": {
        "en": "The Courier delivers a body above the clouds.",
        "pt": "O Entregador traz um corpo acima das nuvens."
      },
      "group": 5,
      "title": {
        "en": "Body delivery above the clouds",
        "pt": "Entrega de corpo acima das nuvens"
      },
      "duration": 5,
      "loop": true,
      "sound": true
    },
    "kite_deck": {
      "caption": {
        "en": "A Kite touches down on the flight deck.",
        "pt": "Uma Pipa pousa no convés de voo."
      },
      "group": 5,
      "title": {
        "en": "The Kite lands on deck",
        "pt": "A Pipa pousa no convés"
      },
      "duration": 8,
      "loop": true,
      "sound": true
    },
    "payday_catch": {
      "caption": {
        "en": "A snow golem delivers the daily wage by air.",
        "pt": "Um golem de neve paga o salário por via aérea."
      },
      "group": 5,
      "title": {
        "en": "Payday by air",
        "pt": "Salário por via aérea"
      },
      "duration": 2,
      "loop": true,
      "sound": true
    },
    "barge_lift": {
      "caption": {
        "en": "A boat gets a lift.",
        "pt": "Um barco pega carona."
      },
      "group": 5,
      "title": {
        "en": "A boat takes flight",
        "pt": "Um barco pega carona"
      },
      "duration": 6,
      "loop": true,
      "sound": true
    },
    "cradle_stages": {
      "caption": {
        "en": "A ghastling emerges after four stages of rehydration.",
        "pt": "Um ghastling sai do Berço após quatro etapas de reidratação."
      },
      "group": 5,
      "title": {
        "en": "A ghastling is born",
        "pt": "Nasce um ghastling"
      },
      "duration": 9,
      "loop": true,
      "sound": true
    },
    "graduate_follow": {
      "caption": {
        "en": "A trainee shadows a farmer on the job.",
        "pt": "Um aprendiz acompanha um agricultor no trabalho."
      },
      "group": 5,
      "title": {
        "en": "A trainee shadows a farmer",
        "pt": "Um aprendiz segue o agricultor"
      },
      "duration": 8,
      "loop": true,
      "sound": true
    },
    "visitor_hours": {
      "caption": {
        "en": "The entire row of jars turns to watch a visitor.",
        "pt": "A fileira inteira de potes se vira para acompanhar a visita."
      },
      "group": 5,
      "title": {
        "en": "Visiting hours",
        "pt": "Horário de visitas"
      },
      "duration": 11,
      "loop": true,
      "sound": true
    },
    "uniform-allowance": {
      "caption": {
        "en": "A zombie receives a full iron uniform in three instalments.",
        "pt": "Um zumbi recebe o uniforme completo de ferro em três parcelas."
      },
      "group": 2,
      "title": {
        "en": "Iron armor in three payments",
        "pt": "Armadura de ferro em três parcelas"
      },
      "duration": 3,
      "loop": true,
      "sound": true
    },
    "golem_payroll": {
      "caption": {
        "en": "A snow golem clocks in with eight snowballs for Payroll.",
        "pt": "Um golem de neve bate ponto com oito bolas de neve para o Financeiro."
      },
      "group": 2,
      "title": {
        "en": "Eight snowballs for Payroll",
        "pt": "Oito bolas de neve no Financeiro"
      },
      "duration": 4,
      "loop": true,
      "sound": true
    },
    "tethered_post": {
      "caption": {
        "en": "A cow reports to its new manager.",
        "pt": "Uma vaca se apresenta ao novo gerente."
      },
      "group": 2,
      "title": {
        "en": "A cow meets the manager",
        "pt": "Uma vaca conhece o gerente"
      },
      "duration": 13,
      "loop": true,
      "sound": true
    },
    "head_in_the_clouds": {
      "caption": {
        "en": "The signal dips while the linked body flies through a cloud.",
        "pt": "O sinal cai enquanto o corpo vinculado atravessa uma nuvem."
      },
      "group": 2,
      "title": {
        "en": "Losing signal in the clouds",
        "pt": "Sinal fraco nas nuvens"
      },
      "duration": 10,
      "loop": true,
      "sound": true
    },
    "placard_copper_notices": {
      "caption": {
        "en": "The latest safety notices cover wax and pensions.",
        "pt": "As novas normas de segurança tratam de cera e pensões."
      },
      "group": 2,
      "title": {
        "en": "Wax and pension notices",
        "pt": "Avisos sobre cera e aposentadoria"
      },
      "duration": 8,
      "loop": true,
      "sound": true
    },
    "fossil_brush": {
      "caption": {
        "en": "A brush turns up a fossil alongside the usual find.",
        "pt": "O pincel revela um fóssil junto com o achado de sempre."
      },
      "group": 3,
      "title": {
        "en": "Brushing for fossils",
        "pt": "À procura de fósseis com o pincel"
      },
      "duration": 11,
      "loop": true,
      "sound": true
    },
    "mirror_image": {
      "caption": {
        "en": "Two copies of a Chimera draw the zombies away.",
        "pt": "Duas cópias de uma Quimera distraem os zumbis."
      },
      "group": 3,
      "title": {
        "en": "Chimera decoys",
        "pt": "As cópias da Quimera"
      },
      "duration": 8,
      "loop": true,
      "sound": true
    },
    "zombie_sort": {
      "caption": {
        "en": "A zombie files coal and logs by picture.",
        "pt": "Um zumbi separa carvão e troncos pelas figuras."
      },
      "group": 3,
      "title": {
        "en": "A zombie sorts by picture",
        "pt": "Um zumbi separa itens por figura"
      },
      "duration": 12,
      "loop": true,
      "sound": true
    },
    "staff_zero": {
      "caption": {
        "en": "Staff No. 0000 starts work experience.",
        "pt": "O funcionário nº 0000 começa como Jovem Aprendiz."
      },
      "group": 3,
      "title": {
        "en": "Employee number 0000",
        "pt": "Funcionário número 0000"
      },
      "duration": 8,
      "loop": true,
      "sound": true
    },
    "family_photo": {
      "caption": {
        "en": "A cow checks the family photo on the desk.",
        "pt": "Uma vaca confere a foto de família na mesa."
      },
      "group": 3,
      "title": {
        "en": "A cow checks the family photo",
        "pt": "Uma vaca confere a foto de família"
      },
      "duration": 9,
      "loop": true,
      "sound": true
    },
    "scent": {
      "caption": {
        "en": "Scent outlines buried finds for the rider.",
        "pt": "O Faro destaca achados enterrados para quem está montado."
      },
      "group": 3,
      "title": {
        "en": "Sniffing out buried treasure",
        "pt": "Farejando tesouros enterrados"
      },
      "duration": 12,
      "loop": true,
      "sound": true
    },
    "sniffer_turret": {
      "caption": {
        "en": "An invisible zombie lights up behind a wall.",
        "pt": "Um zumbi invisível brilha atrás da parede."
      },
      "group": 3,
      "title": {
        "en": "Spotting an invisible zombie",
        "pt": "Um zumbi invisível à vista"
      },
      "duration": 8,
      "loop": true,
      "sound": true
    },
    "truffle_root": {
      "caption": {
        "en": "A pig and a sniffer share one Survey card.",
        "pt": "Um porco e um farejador dividem um cartão de Garimpo."
      },
      "group": 3,
      "title": {
        "en": "A pig and a sniffer dig together",
        "pt": "Porco e farejador no garimpo"
      },
      "duration": 5,
      "loop": true,
      "sound": true
    },
    "new_arrivals_jars": {
      "caption": {
        "en": "All eight new arrivals sit for their staff photos.",
        "pt": "Os oito recém-chegados posam para a foto do crachá."
      },
      "group": 3,
      "still": true,
      "title": {
        "en": "Eight new staff photos",
        "pt": "Oito novas fotos de crachá"
      }
    },
    "new_arrivals_hosts": {
      "caption": {
        "en": "Five new hosts model the same zombie head.",
        "pt": "Cinco hospedeiros novos desfilam com a mesma cabeça de zumbi."
      },
      "group": 3,
      "still": true,
      "title": {
        "en": "Five hosts share a zombie head",
        "pt": "Cinco corpos e uma cabeça de zumbi"
      }
    },
    "copper_hauler": {
      "caption": {
        "en": "Trevor moves stock from a copper chest to a shelf.",
        "pt": "Trevor leva mercadorias do baú de cobre para a estante."
      },
      "group": 3,
      "title": {
        "en": "Trevor stocks the shelf",
        "pt": "Trevor abastece a estante"
      },
      "duration": 7,
      "loop": true,
      "sound": true
    },
    "unseating": {
      "caption": {
        "en": "A rider and a cow part company mid-gallop.",
        "pt": "O passageiro se despede da vaca em pleno galope."
      },
      "group": 3,
      "title": {
        "en": "Dismounting at full gallop",
        "pt": "Desembarque a galope"
      },
      "duration": 7,
      "loop": true,
      "sound": true
    },
    "promotion": {
      "caption": {
        "en": "A cow accepts a Board position in front of the team.",
        "pt": "Uma vaca aceita uma vaga no Conselho diante da equipe."
      },
      "group": 2,
      "title": {
        "en": "A cow joins the Board",
        "pt": "Uma vaca entra para o Conselho"
      },
      "duration": 8,
      "loop": true,
      "sound": true
    },
    "strike": {
      "caption": {
        "en": "The Union Rep asks for warmer broth.",
        "pt": "O representante sindical pede caldo mais quente."
      },
      "group": 2,
      "title": {
        "en": "On strike for warmer broth",
        "pt": "Em greve por caldo mais quente"
      },
      "duration": 5,
      "loop": true,
      "sound": true
    },
    "spider_walker_legs": {
      "caption": {
        "en": "The Spider Walker tries the same wall before and after its upgrade.",
        "pt": "O Andador Aranha testa a mesma parede antes e depois da melhoria."
      },
      "group": 2,
      "title": {
        "en": "The Spider Walker upgrade",
        "pt": "A melhoria do Andador Aranha"
      },
      "duration": 6,
      "loop": true,
      "sound": true
    },
    "net_below": {
      "caption": {
        "en": "A view from below the cargo net.",
        "pt": "A rede de carga vista de baixo."
      },
      "group": 5,
      "title": {
        "en": "Under the cargo net",
        "pt": "Debaixo da rede de carga"
      },
      "duration": 4,
      "loop": true,
      "sound": true
    },
    "team_lead_tie": {
      "caption": {
        "en": "The Team Lead’s tie is cleared for takeoff.",
        "pt": "A gravata do líder tem autorização para decolar."
      },
      "group": 5,
      "title": {
        "en": "A tie cleared for takeoff",
        "pt": "Gravata liberada para decolagem"
      },
      "duration": 3,
      "loop": true,
      "sound": true
    },
    "night_band": {
      "caption": {
        "en": "Reflective bands identify employees at night.",
        "pt": "Faixas refletivas identificam os funcionários à noite."
      },
      "group": 5,
      "title": {
        "en": "Reflective bands at night",
        "pt": "Faixas refletivas à noite"
      },
      "duration": 7,
      "loop": true,
      "sound": true
    },
    "entourage_shades": {
      "caption": {
        "en": "The Executive and its entourage.",
        "pt": "O Executivo e sua comitiva."
      },
      "group": 5,
      "title": {
        "en": "The Executive’s entourage",
        "pt": "A comitiva do Executivo"
      },
      "duration": 4,
      "loop": true,
      "sound": true
    },
    "cho_cure": {
      "caption": {
        "en": "The Chief Happiness Officer resolves a grievance with a snowball.",
        "pt": "O Diretor de Felicidade resolve uma queixa com uma bola de neve."
      },
      "group": 5,
      "title": {
        "en": "Solving grievances with snowballs",
        "pt": "Bolas de neve resolvem queixas"
      },
      "duration": 5,
      "loop": true,
      "sound": true
    },
    "tear_tracks": {
      "caption": {
        "en": "A grievance on file.",
        "pt": "Uma queixa registrada."
      },
      "group": 5,
      "title": {
        "en": "A grievance on file",
        "pt": "Uma queixa registrada"
      },
      "duration": 4,
      "loop": true,
      "sound": true
    },
    "counsellor_joy": {
      "caption": {
        "en": "The Grief Counsellor meets a graduate.",
        "pt": "O conselheiro de luto conhece um formando."
      },
      "group": 5,
      "title": {
        "en": "The counsellor meets a graduate",
        "pt": "O conselheiro conhece um formando"
      },
      "duration": 5,
      "loop": true,
      "sound": true
    },
    "hopper_pogo": {
      "caption": {
        "en": "Hopper: hold Drive to crouch, let go to leap.",
        "pt": "Saltador: segure Rodinhas para agachar, solte para saltar."
      },
      "group": 1,
      "alt": {
        "en": "A Hopper crouches on its springs and leaps high into the air",
        "pt": "Um Saltador se agacha nas molas e salta alto no ar"
      },
      "sound": true,
      "title": {
        "en": "The Hopper leaps",
        "pt": "O salto do Saltador"
      },
      "duration": 13
    },
    "bulwark_lift": {
      "caption": {
        "en": "Bulwark: Drive lifts what stands in front of it; Drive again throws it.",
        "pt": "Baluarte: Rodinhas ergue o que está à frente; Rodinhas de novo arremessa."
      },
      "group": 1,
      "alt": {
        "en": "From behind, a Bulwark lifts a cow overhead between its fists, walks on with it and throws it",
        "pt": "Por trás, um Baluarte ergue uma vaca acima da cabeça entre os punhos, segue andando com ela e a arremessa"
      },
      "title": {
        "en": "The Bulwark lifts and throws",
        "pt": "O Baluarte ergue e arremessa"
      },
      "duration": 8,
      "loop": true,
      "sound": true
    },
    "colossus_siege": {
      "caption": {
        "en": "Colossus: Drive from a standstill kneels into Siege; Drive again stands it up.",
        "pt": "Colosso: Rodinhas parado ajoelha em Cerco; Rodinhas de novo o levanta."
      },
      "group": 1,
      "alt": {
        "en": "A Colossus kneels into Siege and stands up again",
        "pt": "Um Colosso se ajoelha em Cerco e se levanta de novo"
      },
      "sound": true,
      "title": {
        "en": "The Colossus enters Siege",
        "pt": "O Colosso entra em modo Cerco"
      },
      "duration": 14
    },
    "executive_jingle": {
      "caption": {
        "en": "Executive: Drive plays the premium jingle.",
        "pt": "Executivo: Rodinhas toca o jingle premium."
      },
      "group": 1,
      "alt": {
        "en": "From behind, an Executive plays its premium jingle, tugging at its lapels, the Gene Port vials beside its cockpit",
        "pt": "Por trás, um Executivo toca o jingle premium ajeitando a lapela, com os frascos da Porta Genética ao lado da cabine"
      },
      "title": {
        "en": "The Executive’s premium jingle",
        "pt": "O jingle premium do Executivo"
      },
      "duration": 2,
      "loop": true,
      "sound": true
    },
    "wheelhouse_rush_hour": {
      "caption": {
        "en": "Wheelhouse: Drive on a road for Rush Hour.",
        "pt": "Casa sobre Rodas: Rodinhas numa estrada para a Hora do Rush."
      },
      "group": 1,
      "alt": {
        "en": "From behind, a Wheelhouse drives down a stone road with backfires popping, knocks a cow aside off its buffer beam and runs on",
        "pt": "Por trás, uma Casa sobre Rodas desce uma estrada de pedra com o escapamento estourando, tira uma vaca do caminho com o para-choque e segue em frente"
      },
      "title": {
        "en": "Wheelhouse at rush hour",
        "pt": "Casa sobre Rodas na hora do rush"
      },
      "duration": 6,
      "loop": true,
      "sound": true
    },
    "skitter_dragline": {
      "caption": {
        "en": "Skitter: Drive at a block within 24 fires the line; hold it to reel in.",
        "pt": "Rastejador: Rodinhas num bloco a até 24 dispara a linha; segure para recolher."
      },
      "group": 1,
      "alt": {
        "en": "From behind, a Skitter fires its striped safety line at a stone beam overhead, reels itself up and hangs under it",
        "pt": "Por trás, um Rastejador dispara a linha de segurança listrada numa viga de pedra acima, se recolhe até ela e fica pendurado embaixo"
      },
      "title": {
        "en": "The Skitter’s dragline",
        "pt": "A Linha de Içar do Rastejador"
      },
      "duration": 8,
      "loop": true,
      "sound": true
    },
    "kite_talon_lift": {
      "caption": {
        "en": "Kite: in flight, low over a creature, Drive picks it up; Drive again drops it.",
        "pt": "Pipa: em voo, baixo sobre uma criatura, Rodinhas a apanha; Rodinhas de novo a solta."
      },
      "group": 1,
      "alt": {
        "en": "From the side, a Kite beats its wings and lifts off beside a sheep, takes it up under its hips in its talons, and sets it down again a little further on",
        "pt": "De lado, uma Pipa bate as asas e decola ao lado de uma ovelha, a leva sob o quadril nas garras e a deixa no chão de novo um pouco mais adiante"
      },
      "title": {
        "en": "The Kite’s talon lift",
        "pt": "A Pipa agarra em pleno voo"
      },
      "duration": 6,
      "loop": true,
      "sound": true
    },
    "chimera_graft": {
      "caption": {
        "en": "Chimera: hit a creature with an arm, then Drive within 5 seconds.",
        "pt": "Quimera: acerte uma criatura com um braço e depois Rodinhas em até 5 segundos."
      },
      "group": 1,
      "alt": {
        "en": "From the side, a Chimera punches a chicken, which flashes red, then raises its arm to its face and gulps",
        "pt": "De lado, uma Quimera soca uma galinha, que pisca em vermelho, depois leva o braço ao rosto e engole"
      },
      "title": {
        "en": "The Chimera’s graft",
        "pt": "O enxerto da Quimera"
      },
      "duration": 5,
      "loop": true,
      "sound": true
    },
    "commute": {
      "caption": {
        "en": "Swap from the inside: body to jar and back.",
        "pt": "A troca vista de dentro: do corpo para o pote e de volta."
      },
      "group": 1,
      "alt": {
        "en": "From the doer's eyes: the body's view of its jar breaks into static as a teal band sweeps down into the jar's low view of the grass; then back, the band sweeping up and the body's view of the jar settling in",
        "pt": "Pelos olhos de quem troca: a visão do corpo, olhando para o pote, se desfaz em estática enquanto uma faixa verde-azulada desce até a visão baixa do pote, rente à grama; depois, de volta, a faixa sobe e a visão do corpo olhando para o pote se assenta"
      },
      "title": {
        "en": "From body to jar and back",
        "pt": "Do corpo ao pote e de volta"
      },
      "duration": 3,
      "loop": true,
      "sound": true
    },
    "linked": {
      "caption": {
        "en": "A headless body seen from behind, its head set down a few blocks off; at the top the link bar reads LINK 100%, HEAD 9 m, with the PLACED box beside it, and a memo from DOLORES in chat",
        "pt": "Um corpo sem cabeça visto de costas, com a cabeça pousada a alguns blocos dali; no alto, a barra de conexão mostra LINK 100%, HEAD 9 m, com a caixa PLACED ao lado, e um memorando de DOLORES no chat"
      },
      "group": 1,
      "alt": {
        "en": "A headless body seen from behind, its head set down a few blocks off; at the top the link bar reads LINK 100%, HEAD 9 m, with the PLACED box beside it, and a memo from DOLORES in chat",
        "pt": "Um corpo sem cabeça visto de costas, com a cabeça pousada a alguns blocos dali; no alto, a barra de conexão mostra LINK 100%, HEAD 9 m, com a caixa PLACED ao lado, e um memorando de DOLORES no chat"
      },
      "still": true,
      "title": {
        "en": "The headless body link",
        "pt": "A conexão com o corpo sem cabeça"
      }
    },
    "print_to_order": {
      "caption": {
        "en": "A cow printed from a DNA Fraction: the host steps out of the door and shakes itself dry.",
        "pt": "Uma vaca impressa a partir de uma Fração de DNA: a hospedeira sai pela porta e se sacode para secar."
      },
      "group": 3,
      "alt": {
        "en": "The Body Printer at the end of a cow print: the cow's shape stands in the booth behind the glass door, the door swings open, the headless cow host walks out onto the doorstep, shakes itself in a spray of white droplets and stands; the lamp on top turns from amber to green",
        "pt": "A Impressora de Corpos no fim da impressão de uma vaca: a forma da vaca está na cabine, atrás da porta de vidro; a porta se abre, a vaca hospedeira sem cabeça sai para a soleira, se sacode num borrifo de gotas brancas e fica parada; a lâmpada no topo passa de âmbar para verde"
      },
      "title": {
        "en": "Print a cow from DNA",
        "pt": "Imprima uma vaca a partir do DNA"
      },
      "duration": 8,
      "loop": true,
      "sound": true
    },
    "machine_row": {
      "caption": {
        "en": "The company's machines, lined up.",
        "pt": "As máquinas da empresa, enfileiradas."
      },
      "group": 4,
      "alt": {
        "en": "The company machines standing in a row by day, the Separation Chair nearest, the rest running away into the distance",
        "pt": "As máquinas da empresa enfileiradas de dia, a Cadeira de Separação mais perto, as outras sumindo ao longe"
      },
      "still": true,
      "title": {
        "en": "The machine lineup",
        "pt": "As máquinas da empresa"
      }
    },
    "saline_mixer": {
      "caption": {
        "en": "The Saline Mixer starts by itself once water and ingredients are in.",
        "pt": "O Misturador de Soro começa sozinho quando a água e os ingredientes estão dentro."
      },
      "group": 4,
      "alt": {
        "en": "A Saline Mixer at work, the canister caps lifting and saline bubbling in the tank",
        "pt": "Um Misturador de Soro trabalhando, as tampas das latas subindo e o soro borbulhando no tanque"
      },
      "title": {
        "en": "Mixing saline",
        "pt": "Misturando soro"
      },
      "duration": 5,
      "loop": true,
      "sound": true
    },
    "relay_mast": {
      "caption": {
        "en": "A Relay Mast turning its dish along the link it carries.",
        "pt": "Um Mastro Retransmissor girando a antena na direção da conexão que transmite."
      },
      "group": 4,
      "alt": {
        "en": "A Relay Mast turning its dish round",
        "pt": "Um Mastro Retransmissor girando a antena"
      },
      "title": {
        "en": "The Relay Mast tracks a link",
        "pt": "O Mastro Retransmissor gira"
      },
      "duration": 5,
      "loop": true,
      "sound": true
    },
    "tipped_jar": {
      "caption": {
        "en": "A bare jar on its side. The same key sits it up again.",
        "pt": "Um pote sem módulos, tombado. A mesma tecla o endireita."
      },
      "group": 0,
      "alt": {
        "en": "A jar lying on its side on the grass, seen from two blocks off and a little above, its lid towards you; on screen the line \"You tip the jar over. Roll, very slowly. Press V again to sit up.\" above the jar's bars",
        "pt": "Um pote deitado de lado na grama, visto a dois blocos de distância e um pouco de cima, com a tampa virada para você; na tela, a frase \"Você tomba o pote. Role, bem devagar. Aperte V de novo para se endireitar.\" acima das barras do pote"
      },
      "still": true,
      "title": {
        "en": "A jar on its side",
        "pt": "Um pote tombado"
      }
    },
    "ride": {
      "caption": {
        "en": "Riding a host. It goes where you look, and Sneak gets you off.",
        "pt": "Montado num hospedeiro. Ele vai para onde você olha, e Agachar desce."
      },
      "group": 1,
      "alt": {
        "en": "Riding a headless cow through the stone yard, walking and turning",
        "pt": "Montado numa vaca sem cabeça pelo pátio de pedra, andando e virando"
      },
      "sound": true,
      "title": {
        "en": "Steering a host",
        "pt": "Guiando um hospedeiro"
      },
      "duration": 11
    },
    "handshake": {
      "caption": {
        "en": "The Neural Handshake when you first board a host: press Ability as the ring meets the circle.",
        "pt": "O Aperto de Mão Neural ao subir num hospedeiro pela primeira vez: aperte Habilidade quando o anel encontrar o círculo."
      },
      "group": 1,
      "alt": {
        "en": "From behind, a jar climbs onto a headless enderman and passes the three rings of the Neural Handshake",
        "pt": "Por trás, um pote sobe num enderman sem cabeça e passa pelos três anéis do Aperto de Mão Neural"
      },
      "sound": true,
      "title": {
        "en": "The Neural Handshake",
        "pt": "O Aperto de Mão Neural"
      },
      "duration": 13
    },
    "headless_chicken": {
      "caption": {
        "en": "A headless chicken, doing what it does.",
        "pt": "Uma galinha sem cabeça, fazendo o que sabe fazer."
      },
      "group": 1,
      "alt": {
        "en": "Following a headless chicken at chicken height as it runs and flaps through a farmyard",
        "pt": "Seguindo uma galinha sem cabeça na altura dela enquanto ela corre e se debate pelo terreiro"
      },
      "sound": true,
      "title": {
        "en": "A headless chicken",
        "pt": "Uma galinha sem cabeça"
      },
      "duration": 17
    },
    "jade_staff": {
      "caption": {
        "en": "Jade shows a head's file to its employer.",
        "pt": "O Jade mostra a ficha de uma cabeça para o empregador."
      },
      "group": 2,
      "alt": {
        "en": "Turning from the grass onto a placed cow head in its jar: Jade shows \"Jarred Head\", \"Title: Canteen Supervisor\", \"No. 0001 · Livestock · Dev's staff\", \"Bessie (Cow)\", \"Morale: Content\", \"Lunch: 0 mB\" and \"Not on lunch. It looks at you.\" to its employer",
        "pt": "Virando da grama para uma cabeça de vaca colocada no pote: o Jade mostra ao empregador \"Cabeça no Pote\", \"Cargo: Supervisora da Cantina\", \"Nº 0001 · Pecuária · equipe de Dev\", \"Mimosa (Vaca)\", \"Moral: Satisfeito\", \"Almoço: 0 mB\" e \"Sem almoço. Só olha para você.\""
      },
      "title": {
        "en": "Staff files in Jade",
        "pt": "Fichas de pessoal no Jade"
      },
      "duration": 3,
      "loop": true,
      "sound": true
    },
    "badges_teams": {
      "caption": {
        "en": "Two players' staff, in blue and red badges.",
        "pt": "Os funcionários de dois jogadores, com crachás azuis e vermelhos."
      },
      "group": 2,
      "alt": {
        "en": "From 10 blocks, two players' staff side by side: on the left a Turret Pedestal and two paid plinth heads (bowls at their front corners) wearing blue badges, on the right two more and a Turret wearing red ones",
        "pt": "A 10 blocos, os funcionários de dois jogadores lado a lado: à esquerda um Pedestal de Torreta e duas cabeças pagas em pedestais (com as tigelas nos cantos da frente) usando crachás azuis, à direita mais duas e uma Torreta usando crachás vermelhos"
      },
      "title": {
        "en": "Red and blue staff badges",
        "pt": "Crachás vermelhos e azuis"
      },
      "duration": 4,
      "loop": true,
      "sound": true
    },
    "gantry_colossus": {
      "caption": {
        "en": "For a Colossus or an Executive, the arm telescopes up to their shoulders.",
        "pt": "Num Colosso ou num Executivo, o braço se estica até os ombros."
      },
      "group": 1,
      "alt": {
        "en": "From the front-right, a Colossus builds itself on the Assembly Gantry; the arm's upper arm and forearm slide out on steel as thick as the arm until its head stands at the Colossus's chest and shoulders, welding each part home as it lands; then the turntable turns the frame round for its last shoulder module and the arm folds back",
        "pt": "Pela frente e à direita, um Colosso se monta sozinho no Pórtico de Montagem; o braço e o antebraço do braço do Pórtico deslizam para fora sobre aço tão grosso quanto o braço até a cabeça chegar ao peito e aos ombros do Colosso, soldando cada peça no lugar à medida que ela chega; depois o prato giratório vira a estrutura para o último módulo de ombro e o braço se dobra de volta"
      },
      "title": {
        "en": "Assembling a Colossus",
        "pt": "Montagem do Colosso"
      },
      "duration": 15,
      "loop": true,
      "sound": true
    },
    "gantry": {
      "caption": {
        "en": "The Assembly Gantry screen.",
        "pt": "A tela do Pórtico de Montagem."
      },
      "group": 1,
      "alt": {
        "en": "The Assembly Gantry screen: a Bulwark frame, its modules in the slots, the Assemble, Take apart and Repair buttons, 775/800 kg and the Stride slider",
        "pt": "A tela do Pórtico de Montagem: uma estrutura de Baluarte, seus módulos nos espaços, os botões Montar, Desmontar e Reparar, 775/800 kg e o controle de Passada"
      },
      "still": true,
      "title": {
        "en": "The Assembly Gantry controls",
        "pt": "Controles do Pórtico de Montagem"
      }
    },
    "full_loadout": {
      "caption": {
        "en": "A Bulwark with every slot filled.",
        "pt": "Um Baluarte com todos os espaços ocupados."
      },
      "group": 1,
      "alt": {
        "en": "From behind and to one side, a Bulwark with every slot filled walks off and swings an arm up",
        "pt": "Por trás e de lado, um Baluarte com todos os espaços ocupados sai andando e ergue um braço"
      },
      "title": {
        "en": "A fully equipped Bulwark",
        "pt": "Um Baluarte totalmente equipado"
      },
      "duration": 5,
      "loop": true,
      "sound": true
    },
    "dna_sequencer": {
      "caption": {
        "en": "An auto-read: put a DNA Fraction in and press Auto.",
        "pt": "Uma leitura automática: coloque uma Fração de DNA e aperte Auto."
      },
      "group": 3,
      "alt": {
        "en": "A DNA Sequencer ringing up bases: keys pressed one by one and the call flag changing colour",
        "pt": "Um Sequenciador de DNA registrando bases: teclas apertadas uma a uma e a bandeira de chamada mudando de cor"
      },
      "title": {
        "en": "Automatic DNA sequencing",
        "pt": "Leitura automática de DNA"
      },
      "duration": 5,
      "loop": true,
      "sound": true
    },
    "injection_rig": {
      "caption": {
        "en": "The rig's arm swinging out: press Inject standing at the rig with your body on.",
        "pt": "O braço da estação se estendendo: aperte Injetar parado na estação, com o corpo no lugar."
      },
      "group": 3,
      "alt": {
        "en": "An Injection Rig swinging its syringe arm out and back",
        "pt": "Uma Estação de Injeção estendendo o braço da seringa e recolhendo de volta"
      },
      "title": {
        "en": "The Injection Rig",
        "pt": "A Estação de Injeção"
      },
      "duration": 4,
      "loop": true,
      "sound": true
    },
    "splicer_departments": {
      "caption": {
        "en": "Each gene belongs to a department. The chip on a row flips through them.",
        "pt": "Cada gene pertence a um departamento. O selo da fileira passa por eles."
      },
      "group": 3,
      "alt": {
        "en": "A Gene Splicer's screen: the first row's department chip pressed again and again, the pointer resting on it; the title strip names each department with the start of its line (\"Field Office: Out of the office...\", \"Logistics: Things go where...\", \"Legal: Fangs, contracts...\", \"Sales: Hrm.\", \"Marine Division: Our offshore...\"), the chip's letters and colour change, the row picks that department's first gene (Bamboo Diet, Ender Blink, Golem Frame, Phantom Membrane, Spider Climb, Wither Ward, Phase, Hero's Blood, Dolphin Grace, Creeper Gland, Sonic Boom), and a note under the chip says \"Press for the next department; the other button goes back.\"",
        "pt": "A tela de um Emendador de Genes: o selo de departamento da primeira fileira apertado várias vezes, com o ponteiro parado sobre ele; a faixa do título nomeia cada departamento com o começo da sua frase (\"Trabalho de Campo: Fora do escritório...\", \"Logística: As coisas vão aonde...\", \"Jurídico: Presas, contratos...\", \"Vendas: Hrm.\", \"Divisão Marítima: Nossa filial...\"), as letras e a cor do selo mudam, a fileira escolhe o primeiro gene daquele departamento (Dieta de Bambu, Piscar do Ender, Estrutura de Golem, Membrana de Phantom, Escalada de Aranha, Guarda Wither, Atravessar, Sangue de Herói, Graça do Golfinho, Glândula de Creeper, Estrondo Sônico), e uma nota sob o selo diz \"Aperte para o próximo departamento; o outro botão volta.\""
      },
      "title": {
        "en": "Genes by department",
        "pt": "Genes por departamento"
      },
      "duration": 12,
      "loop": true,
      "sound": true
    },
    "body_locker": {
      "caption": {
        "en": "A body checked out of the Body Locker: Use the locker.",
        "pt": "Um corpo retirado do Armário de Corpos: Use o armário."
      },
      "group": 4,
      "alt": {
        "en": "A Body Locker letting a headless body step out in front of it",
        "pt": "Um Armário de Corpos deixando um corpo sem cabeça sair à frente dele"
      },
      "title": {
        "en": "Check out a body",
        "pt": "Retire um corpo do armário"
      },
      "duration": 5,
      "loop": true,
      "sound": true
    },
    "carry_back": {
      "caption": {
        "en": "Hold anything and the jar goes on your back.",
        "pt": "Segure qualquer coisa e o pote vai para as costas."
      },
      "group": 1,
      "alt": {
        "en": "Seen from the front, a headless player holding a stick walks along with the jar on their back, its glass showing past the shoulders",
        "pt": "Visto de frente, um jogador sem cabeça segurando um graveto anda com o pote nas costas, o vidro aparecendo por cima dos ombros"
      },
      "title": {
        "en": "A jar on your back",
        "pt": "Um pote nas costas"
      },
      "duration": 3,
      "loop": true,
      "sound": true
    },
    "carry_first_person": {
      "caption": {
        "en": "First person while carrying with an empty hand: an arm on each side of the jar, your own head inside it, low in front of the camera above the hotbar",
        "pt": "Primeira pessoa, carregando com a mão vazia: um braço de cada lado do pote, sua própria cabeça dentro, baixo, na frente da câmera, acima da barra de atalhos"
      },
      "group": 1,
      "alt": {
        "en": "First person while carrying with an empty hand: an arm on each side of the jar, your own head inside it, low in front of the camera above the hotbar",
        "pt": "Primeira pessoa, carregando com a mão vazia: um braço de cada lado do pote, sua própria cabeça dentro, baixo, na frente da câmera, acima da barra de atalhos"
      },
      "still": true,
      "title": {
        "en": "Carrying your head in first person",
        "pt": "Com a cabeça nas mãos"
      }
    },
    "jade": {
      "caption": {
        "en": "Two views with Jade: a headless enderman host with its freshness, sync and abilities; and your own set-down head with its saline and glass, the link bar under the box",
        "pt": "Duas vistas com o Jade: um enderman hospedeiro sem cabeça com frescor, sincronia e habilidades; e a sua própria cabeça pousada com o soro e o vidro, e a barra de conexão abaixo da caixa"
      },
      "group": 1,
      "alt": {
        "en": "Two views with Jade: a headless enderman host with its freshness, sync and abilities; and your own set-down head with its saline and glass, the link bar under the box",
        "pt": "Duas vistas com o Jade: um enderman hospedeiro sem cabeça com frescor, sincronia e habilidades; e a sua própria cabeça pousada com o soro e o vidro, e a barra de conexão abaixo da caixa"
      },
      "still": true,
      "title": {
        "en": "Host and jar stats in Jade",
        "pt": "Hospedeiro e pote no Jade"
      }
    },
    "leyden_jar": {
      "caption": {
        "en": "A Leyden Jar filling from the pile behind it: its cells light up as the charge rises.",
        "pt": "Uma Garrafa de Leyden enchendo a partir da pilha atrás dela: as células acendem conforme a carga sobe."
      },
      "group": 4,
      "alt": {
        "en": "A Leyden Jar beside a Galvanic Pile, the charge cells in its windows lighting as it fills",
        "pt": "Uma Garrafa de Leyden ao lado de uma Pilha Galvânica, as células de carga nas janelas acendendo conforme ela enche"
      },
      "title": {
        "en": "Charging a Leyden Jar",
        "pt": "Carregando a Garrafa de Leyden"
      },
      "duration": 4,
      "loop": true,
      "sound": true
    },
    "relay_mast_mk2": {
      "caption": {
        "en": "A Relay Mast Mk II turning its dish to a new hop.",
        "pt": "Um Mastro Retransmissor Mk II virando a antena para um novo salto."
      },
      "group": 4,
      "alt": {
        "en": "A Relay Mast Mk II turning its dish round on its tripod",
        "pt": "Um Mastro Retransmissor Mk II girando a antena sobre o tripé"
      },
      "title": {
        "en": "The Relay Mast Mk II",
        "pt": "O Mastro Retransmissor Mk II"
      },
      "duration": 5,
      "loop": true,
      "sound": true
    },
    "signal_jammer": {
      "caption": {
        "en": "A powered Signal Jammer, its turbine turning.",
        "pt": "Um Bloqueador de Sinal com energia, a turbina girando."
      },
      "group": 4,
      "alt": {
        "en": "A powered Signal Jammer, its turbine spinning on top",
        "pt": "Um Bloqueador de Sinal com energia, a turbina girando em cima"
      },
      "title": {
        "en": "The Signal Jammer",
        "pt": "O Bloqueador de Sinal"
      },
      "duration": 5,
      "loop": true,
      "sound": true
    },
    "field_office": {
      "caption": {
        "en": "A Field Office with an amber jar sign above the door and a bell on the counter.",
        "pt": "Uma Filial com o pote âmbar sobre a porta e um sino no balcão."
      },
      "alt": {
        "en": "A Field Office with an amber jar sign above the door and a bell on the counter.",
        "pt": "Uma Filial com o pote âmbar sobre a porta e um sino no balcão."
      },
      "group": 3,
      "still": true,
      "title": {
        "en": "The Field Office",
        "pt": "A Filial"
      }
    },
    "returns_kiosk": {
      "caption": {
        "en": "A Returns Kiosk in a field. The button on the front still works.",
        "pt": "Um Quiosque de Devoluções no campo. O botão da frente ainda funciona."
      },
      "alt": {
        "en": "A Returns Kiosk in a field. The button on the front still works.",
        "pt": "Um Quiosque de Devoluções no campo. O botão da frente ainda funciona."
      },
      "group": 3,
      "still": true,
      "title": {
        "en": "The Returns Kiosk",
        "pt": "O Quiosque de Devoluções"
      }
    }
  },
  "frames": [
    {
      "id": "hopper",
      "name": {
        "en": "Hopper",
        "pt": "Saltador"
      },
      "move": {
        "en": "Pogo Protocol",
        "pt": "Protocolo Pogo"
      },
      "line": {
        "en": "The first mecha. Hold Drive to crouch, let go to leap 3 to 9 blocks.",
        "pt": "O primeiro mecha. Segure a tecla Rodinhas para agachar e solte para saltar de 3 a 9 blocos."
      },
      "media": "hopper_pogo"
    },
    {
      "id": "bulwark",
      "name": {
        "en": "Bulwark",
        "pt": "Baluarte"
      },
      "move": {
        "en": "Heavy Lifting",
        "pt": "Trabalho Pesado"
      },
      "line": {
        "en": "Lifts anything up to horse size overhead, walks off with it, and throws it.",
        "pt": "Ergue acima da cabeça qualquer coisa até o tamanho de um cavalo, sai andando com ela e a arremessa."
      },
      "media": "bulwark_lift"
    },
    {
      "id": "colossus",
      "name": {
        "en": "Colossus",
        "pt": "Colosso"
      },
      "move": {
        "en": "Siege",
        "pt": "Cerco"
      },
      "line": {
        "en": "Kneels and digs its knee spades in: shoulder weapons fire twice as fast. Too big for a nether portal.",
        "pt": "Ajoelha e crava as pás dos joelhos: as armas dos ombros disparam duas vezes mais rápido. Grande demais para um portal do Nether."
      },
      "media": "colossus_siege"
    },
    {
      "id": "executive",
      "name": {
        "en": "Executive",
        "pt": "Executivo"
      },
      "move": {
        "en": "Premium jingle",
        "pt": "Jingle premium"
      },
      "line": {
        "en": "The Colossus, only more so, with four Gene Ports. It does not lift; it delegates.",
        "pt": "O Colosso, só que mais, com quatro Portas Genéticas. Ele não levanta nada; ele delega."
      },
      "media": "executive_jingle"
    },
    {
      "id": "wheelhouse",
      "name": {
        "en": "Wheelhouse",
        "pt": "Casa sobre Rodas"
      },
      "move": {
        "en": "Rush Hour",
        "pt": "Hora do Rush"
      },
      "line": {
        "en": "Drives without legs, seats two passengers, and on a road it has the right of way.",
        "pt": "Anda sem pernas, leva dois passageiros e, na estrada, a preferência é dela."
      },
      "media": "wheelhouse_rush_hour"
    },
    {
      "id": "skitter",
      "name": {
        "en": "Skitter",
        "pt": "Rastejador"
      },
      "move": {
        "en": "Dragline",
        "pt": "Linha de Içar"
      },
      "line": {
        "en": "Walks up walls, clings to them, and swings from a hi-vis safety line.",
        "pt": "Sobe paredes, se agarra nelas e balança numa linha de segurança refletiva."
      },
      "media": "skitter_dragline"
    },
    {
      "id": "kite",
      "name": {
        "en": "Kite",
        "pt": "Pipa"
      },
      "move": {
        "en": "Talon Lift",
        "pt": "Içamento por Garras"
      },
      "line": {
        "en": "Flies, and carries anything up to sheep size in its talons.",
        "pt": "Voa, e leva nas garras qualquer coisa até o tamanho de uma ovelha."
      },
      "media": "kite_talon_lift"
    },
    {
      "id": "chimera",
      "name": {
        "en": "Chimera",
        "pt": "Quimera"
      },
      "move": {
        "en": "Graft",
        "pt": "Enxerto"
      },
      "line": {
        "en": "Hits a creature, sniffs, gulps, and has its gene for 60 seconds. Three Gene Ports.",
        "pt": "Acerta uma criatura, fareja, engole e fica com o gene dela por 60 segundos. Três Portas Genéticas."
      },
      "media": "chimera_graft"
    }
  ],
  "days": [
    {
      "day": 1,
      "title": {
        "en": "Surgical Steel and parts",
        "pt": "Aço Cirúrgico e peças"
      },
      "text": {
        "en": "Mix one iron ingot, bone meal and coal or charcoal. Smelt the blend and take the steel. At a crafting table, show all recipes and search 27-B.",
        "pt": "Junte um lingote de ferro, farinha de osso e carvão mineral ou vegetal. Funda a mistura e pegue o aço. Na bancada, mostre todas as receitas e busque 27-B."
      }
    },
    {
      "day": 2,
      "title": {
        "en": "Power and saline",
        "pt": "Energia e soro"
      },
      "text": {
        "en": "Split off ten rotten flesh before feeding the Galvanic Pile. It takes as much as fits. Mix four bottles of Cranial Saline using water bottles.",
        "pt": "Separe dez carnes podres antes de abastecer a Pilha Galvânica. Ela aceita tudo que couber. Prepare quatro frascos de Soro Craniano com frascos de água."
      }
    },
    {
      "day": 3,
      "title": {
        "en": "The kit",
        "pt": "O kit"
      },
      "text": {
        "en": "Make a Life Support Jar, Relay Goggles and a Collar Cam. A Head Satchel lets you carry the jar. A Suture Kit is optional insurance.",
        "pt": "Faça um Pote de Suporte Vital, Óculos Retransmissores e uma Câmera de Colar. A Bolsa de Cabeça permite carregar o pote. O Kit de Sutura é um seguro opcional."
      }
    },
    {
      "day": 4,
      "title": {
        "en": "The operation",
        "pt": "A operação"
      },
      "text": {
        "en": "Place the chair in front of the Pile and check for 40,000 FE. Sit, load the gear and saline, then hold Sign for two seconds. DOLORES handles the rest.",
        "pt": "Coloque a cadeira na frente da Pilha e confira os 40.000 FE. Sente, coloque o equipamento e o soro e segure Assinar por dois segundos. A DOLORES cuida do resto."
      }
    },
    {
      "day": 5,
      "title": {
        "en": "Living with it",
        "pt": "Convivendo com isso"
      },
      "text": {
        "en": "Carry your head, dock it in a Cradle, and Swap between body and head whenever you like.",
        "pt": "Carregue sua cabeça, acople-a num Berço e troque entre corpo e cabeça quando quiser."
      }
    },
    {
      "day": 6,
      "title": {
        "en": "When it goes wrong",
        "pt": "Quando dá errado"
      },
      "text": {
        "en": "Walked too far? Roll home in your jar, book the Courier, or sew your head back on.",
        "pt": "Andou longe demais? Volte rolando no pote, chame o Entregador ou costure a cabeça de volta."
      }
    },
    {
      "day": 7,
      "title": {
        "en": "What's next",
        "pt": "E depois"
      },
      "text": {
        "en": "Borrow a mob's body, build a mecha, start the lab, or put other heads to work.",
        "pt": "Pegue emprestado o corpo de uma criatura, construa um mecha, monte o laboratório ou ponha outras cabeças para trabalhar."
      }
    }
  ],
  "memos": [
    {
      "key": "dolores.headinajar.scan",
      "speaker": {
        "en": "DOLORES",
        "pt": "DOLORES"
      },
      "en": "Scanning. Please hold still. You have a lovely neck.",
      "pt": "Escaneando. Fique parado. Você tem um pescoço lindo."
    },
    {
      "key": "dolores.headinajar.cut",
      "speaker": {
        "en": "DOLORES",
        "pt": "DOLORES"
      },
      "en": "Commencing separation. This will not hurt for very long.",
      "pt": "Iniciando a separação. Isto não vai doer por muito tempo."
    },
    {
      "key": "refusal.headinajar.saw.baby",
      "speaker": {
        "en": "The Surgical Saw",
        "pt": "A Serra Cirúrgica"
      },
      "en": "Child labour is against company policy. Come back when it's grown.",
      "pt": "Trabalho infantil é contra a política da empresa. Volte quando crescer."
    },
    {
      "key": "refusal.headinajar.treadmill.living",
      "speaker": {
        "en": "Corporate Wellness Treadmill",
        "pt": "Esteira de Bem-Estar Corporativo"
      },
      "en": "Staff with heads use the stairs.",
      "pt": "Funcionários com cabeça usam a escada."
    },
    {
      "key": "staff.headinajar.say.secondment.no_explode",
      "speaker": {
        "en": "A seconded creeper body",
        "pt": "Um corpo de creeper destacado"
      },
      "en": "Staff do not explode. Policy 9.2.",
      "pt": "Funcionários não explodem. Norma 9.2."
    },
    {
      "key": "dolores.headinajar.gas",
      "speaker": {
        "en": "DOLORES",
        "pt": "DOLORES"
      },
      "en": "Administering a pleasant gas. Breathe normally. Or don't.",
      "pt": "Administrando um gás agradável. Respire normalmente. Ou não."
    },
    {
      "key": "dolores.headinajar.pairing.enderman_pig",
      "speaker": {
        "en": "DOLORES",
        "pt": "DOLORES"
      },
      "en": "Please do not make eye contact with the pig.",
      "pt": "Por favor, não encare o porco."
    },
    {
      "key": "item.headinajar.condolence_card.sorry",
      "speaker": {
        "en": "Condolence Card",
        "pt": "Cartão de Condolências"
      },
      "placeholders_filled": true,
      "en": "HR is sorry for your loss of Bessie. The desk will be cleared by Tuesday.",
      "pt": "O RH lamenta a perda de Mimosa. A mesa será esvaziada até terça."
    },
    {
      "key": "refusal.headinajar.whistle.jar",
      "speaker": {
        "en": "Supervisor's Whistle",
        "pt": "Apito do Supervisor"
      },
      "en": "A jar can't whistle. It has tried.",
      "pt": "Pote não sabe assobiar. Já tentou."
    },
    {
      "key": "book.headinajar.written2.staffing.pay.9",
      "speaker": {
        "en": "Employee Handbook",
        "pt": "Manual do Funcionário"
      },
      "en": "A pizza party is not a pay rise.",
      "pt": "Festa da pizza não é aumento."
    }
  ],
  "mods": [
    {
      "name": "Vanilla Backport",
      "text": {
        "en": "Version 1.2.2 and its Platform library add eight creatures, copper golem jobs and the Company Airship. Install both on client and server.",
        "pt": "A versão 1.2.2 com a biblioteca Platform traz oito criaturas, empregos para golens de cobre e o Dirigível da Empresa. Instale os dois no cliente e no servidor."
      }
    },
    {
      "name": "JEI",
      "text": {
        "en": "An information page for every machine and most of the company's items.",
        "pt": "Uma página de informações para cada máquina e para a maioria dos itens da empresa."
      }
    },
    {
      "name": "Jade",
      "text": {
        "en": "A mecha's battery and heat, a host's freshness and sync, your set-down head's saline and glass, genes, and staff files.",
        "pt": "Bateria e calor de um mecha, frescor e sincronia de um hospedeiro, soro e vidro da sua cabeça pousada, genes e fichas funcionais."
      }
    },
    {
      "name": "Curios",
      "text": {
        "en": "Wear the Head Satchel in the belt slot.",
        "pt": "Use a Bolsa de Cabeça no espaço do cinto."
      }
    },
    {
      "name": "Patchouli",
      "text": {
        "en": "The Employee Handbook as a Patchouli book with recipe pages, and DOLORES's memos link to it.",
        "pt": "O Manual do Funcionário como livro do Patchouli, com páginas de receita, e os memorandos da DOLORES levam até ele."
      }
    },
    {
      "name": "Entity Model Features",
      "text": {
        "en": "With packs such as Fresh Animations, you keep animating while you carry your head.",
        "pt": "Com pacotes como o Fresh Animations, seu personagem continua animado enquanto carrega a cabeça."
      }
    },
    {
      "name": {
        "en": "Mobs from other mods",
        "pt": "Criaturas de outros mods"
      },
      "text": {
        "en": "Creatures from Aether, Brazil Legends, Friends & Foes, Mowzie's Mobs, Mutant Monsters, Naturalist, OreSpawn, Plants & Zombies, The Bumblezone and Twilight Forest become hosts, and some carry genes of their own.",
        "pt": "Criaturas do Aether, Brazil Legends, Friends & Foes, Mowzie's Mobs, Mutant Monsters, Naturalist, OreSpawn, Plants & Zombies, The Bumblezone e Twilight Forest viram hospedeiros, e algumas carregam genes próprios."
      }
    }
  ]
};
