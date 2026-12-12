[Head in a Jar](../../../README.pt-BR.md)  /  [Manual do jogador](README.md)  ·  [English](../en/shells.md)

# Cascos Utilitários

Escolha entre arremessar criaturas, correr em campo aberto e subir pelas paredes.

![De trás, um pote num Andador Aranha caminha até um muro de pedra, sobe por ele em linha reta e segue andando por cima](../../images/spider_walker_climb.gif)

*Um Andador Aranha escalando: ande contra a parede.*

Desde a 0.7.2, as pernas do Andador Aranha acham o próprio apoio: cada pé procura o bloco embaixo dele, parede acima
e escada abaixo, e cada pata pousa com uma pancada metálica.

<img src="../../images/spider_walker_legs.gif" width="420" alt="Lado a lado, o mesmo percurso de um Andador Aranha antes (à esquerda) e depois (à direita): ele anda até um muro de pedra, escala a face e passa por cima, e desce um lance de degraus de pedra até um piso de pedra; à esquerda as pernas balançam num ritmo fixo, seja o que for que haja embaixo delas; à direita cada pé procura o bloco abaixo dele, as pernas se dobram parede acima e descem a escada degrau por degrau">

Corpos robóticos para um pote, para quando uma vaca não basta. Um casco dispensa a serra e o aperto de mão, nunca
apodrece e conta como totalmente sincronizado desde o início. Ele funciona com a carga do seu pote.

| | **Brutamontes** | **Rover** | **Andador Aranha** |
|---|---|---|---|
| Receita (com forma) | Servo, Bloco de Ferro, Servo / Bloco de Ferro, Câmera de Colar, Bloco de Ferro / Bloco de Ferro, –, Bloco de Ferro | –, Câmera de Colar, – / Lingote de Aço Cirúrgico, Baú, Lingote de Aço Cirúrgico / Servo, –, Servo | Linha, Câmera de Colar, Linha / Servo, Lingote de Aço Cirúrgico, Servo / Linha, Lingote de Aço Cirúrgico, Linha |
| Item do chassi | **Chassi do Brutamontes** | **Chassi do Rover** | **Chassi do Andador Aranha** |
| Vida | 66 (33 corações) | 33 (16,5 corações) | 33 (16,5 corações) |
| Ataque | 9,9 | 2,2 | 4,4 |
| Velocidade | uns 4,4 blocos/s | uns 9 blocos/s | uns 7 blocos/s |
| Sobe degraus de | 1 bloco | 1,5 bloco | 1 bloco |
| **Habilidade** | Arremesso: ergue acima da cabeça a criatura para onde você olha (a até 4 blocos) e a joga para o alto, a cada 1,5 s | Disparada: Velocidade III por 5 s, a cada 10 s | Teia, a até 16 blocos, a cada 3 s |
| Extras | não sofre repulsão | compartimento de carga de 9 espaços | escala paredes, nunca sofre dano de queda |

Nenhum deles tem **Secundária**.

- **Montagem:** **Use** o chassi no chão. O casco fica ali, de frente para você.
- **Entrar:** como **pote** (ou **carregando a sua cabeça**), **Use** o casco. **Sair:** **Agache**. O Rover e o
  Andador Aranha deixam você atrás deles, ou à direita, à esquerda ou na frente quando atrás está bloqueado. O
  Brutamontes se vira e desce você à frente dele, ou atrás, à direita ou à esquerda.
- **O arremesso do Brutamontes:** os punhos se fecham no que você olha, erguem acima da cabeça e jogam para cima e um
  pouco para a frente. O arremesso em si não machuca; a aterrissagem é problema da criatura. Ele só pega um jogador se
  esse jogador confiar em você (colegas de time contam): "... não autorizou o manuseio. Peça que confie em você." Tudo
  o que tiver até 1,5 bloco de largura e 2 de altura é erguido antes; o que for maior é arremessado sem essa cortesia.
  Recusado, os braços sobem e caem: "Nada para mirar aí. Olhe para
  um alvo."
- **A disparada do Rover:** o motor ronca, a campainha toca e ele sai a galope. O Rover manca quando o seu pote está
  quase descarregado.
- **A teia do Andador Aranha:** mirada numa criatura, se houver uma ao alcance; senão, no bloco para onde você olha. A
  teia cai um instante depois do cuspe e derrete depois de 10 segundos. "Sem espaço para teia aí. Mire no ar livre."
- **O compartimento do Rover:** **Agache** e **Use** o Rover, em qualquer forma, para abrir os 9 espaços. Cascos não têm
  dono, então qualquer um abre o Rover de qualquer um. Os outros dois dizem "Só o Rover tem compartimento de carga".
- **Carga:** um casco puxa **3 FE por tick** do seu pote, além do consumo do próprio pote, então um pote básico dura uns
  17 minutos, um Reforçado uns 42 e um Executivo uns 83. Sem carga, o casco para: "SEM CARGA: recarregue numa Base de
  Recarga", e as habilidades dão "O pote está sem carga. Recarregue numa Base de Recarga."
- **Batidas:** dirija contra uma parede a mais de 6 blocos por segundo e o pote leva um tranco (um ponto de
  integridade, nunca o último): faíscas na frente, um estrondo metálico, e "Batida! Rover encontrou uma parede. O pote
  levou um tranco." A batida seguinte só conta depois de 2 segundos. O Rover e o Andador Aranha são rápidos o bastante
  para isso; o Brutamontes não, a menos que algo o acelere.
- **Amassados:** um casco lembra de onde vieram os últimos oito golpes e amassa no lado mais atingido, um estágio a mais
  em três quartos, metade e um quarto da vida, como um mecha; inteiro de novo, ele esquece. Um jogo 0.5.1 num servidor
  0.5.2, ou um jogo 0.5.2 num servidor 0.5.1, vê os seus cascos sem amassados.
- Cascos não se afogam, não desaparecem e ficam parados quando vazios. Guias, Fluido de Embalsamar e Renda Neural não
  funcionam neles ("Máquina não tem nervos. Renda Neural é para carne.").
- Um casco não pode ser dobrado de volta no chassi. Destruído, ele encena os seus últimos momentos e depois solta 2
  Servos, 3 Lingotes de Aço Cirúrgico e o que estiver no compartimento.

![De trás e de lado, um pote num Rover sai dirigindo por uma estrada de pedra, passando por uma fileira de postes de tronco](../../images/rover_sprint.gif)

*A disparada do Rover: **Habilidade**.*

![De trás, um pote num Brutamontes ergue um porco acima da cabeça com os punhos e o joga bem alto no ar](../../images/lunk_toss.gif)

*O arremesso do Brutamontes: olhe para uma criatura a até 4 blocos e aperte **Habilidade**.*

---

← [Pegar o corpo de uma criatura](hosts.md) · [Manual do jogador](README.md) · [Montar e pilotar um mecha](mecha.md) →
