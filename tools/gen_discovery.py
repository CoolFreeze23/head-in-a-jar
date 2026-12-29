"""Handbook-independent discovery. Run after tooltips and advancement generation."""


COPY = {
    'memo.headinajar.next_jobs': (
        'Your shift is over. Overtime is regrettably available. %s',
        'Seu turno acabou. Infelizmente, há horas extras. %s'),
    'memo.headinajar.openings': (
        '[Open Positions · %s then hover]',
        '[Vagas Abertas · %s e passe o cursor]'),
    'memo.headinajar.job.hire': (
        'Want a delivery pig? Start with a %s and an adult pig.',
        'Quer um porco entregador? Comece com um %s e um porco adulto.'),
    'memo.headinajar.job.sample': (
        'Want to graze for lunch? Sample a cow with a %s. Spin the sample in a %s.',
        'Quer pastar no almoço? Colha uma amostra de vaca com uma %s. Processe na %s.'),
    'memo.headinajar.job.gantry': (
        'Want to leap a ravine in a Hopper? Open an %s for frame recipes.',
        'Quer saltar uma ravina num Saltador? Abra um %s para ver as receitas de estruturas.'),
    'memo.headinajar.pile_base': (
        'Thank you. Place the chair against the base of the Pile. Extension cords are out of stock.',
        'Muito obrigada. Encoste a cadeira na base da Pilha. Acabaram as extensões.'),
    'gui.headinajar.machine.gantry.crossover': (
        '%s adds a slot for one serum. Battery capacity drops by 20%%.',
        '%s dá espaço para mais um soro. A capacidade da bateria cai 20%%.'),
    'advancements.headinajar.personnel.description': (
        'Want a delivery pig? Hire an adult pig with a Staff Lanyard. References optional.',
        'Quer um porco entregador? Contrate um porco adulto com um Crachá. Referências opcionais.'),
    'advancements.headinajar.laboratory.description': (
        'Want to graze for lunch? Take a cow sample with a Syringe, or read a DNA Fraction by hand.',
        'Quer pastar no almoço? Colha uma amostra de vaca com uma Seringa ou leia uma Fração de DNA à mão.'),
    'advancements.headinajar.gantry.description': (
        'Want to leap a ravine in a Hopper? Open a Gantry for frame recipes. Assemble or board a mecha.',
        'Quer saltar uma ravina num Saltador? Veja as receitas de estruturas no Pórtico. Monte um mecha ou entre em um.'),
    'advancements.headinajar.chair.description': (
        'Face the Pile and place the chair against its base. Keep the tray side and the space overhead clear.',
        'De frente para a Pilha, encoste a cadeira na base. Deixe livres o lado da bandeja e o espaço acima.'),
    'advancements.headinajar.departments.description': (
        'Try a Staff Lanyard on a pig or a Syringe on a cow. Your first job reveals that department.',
        'Use um Crachá de Funcionário num porco ou uma Seringa numa vaca. O primeiro serviço revela a divisão.'),
    'memo.headinajar.first_steel': (
        'At a crafting table, show all recipes. Search 27-B for the Separation Chair and its parts. One form covers the lot.',
        'Na bancada, mostre todas as receitas. Busque 27-B para achar a Cadeira de Separação e suas peças. Um só formulário resolve tudo.'),
    'advancements.headinajar.steel.description': (
        'Collect Surgical Steel. At a crafting table, show all recipes and search 27-B for the chair and its parts.',
        'Pegue o Aço Cirúrgico. Na bancada, mostre todas as receitas e busque 27-B para achar a cadeira e suas peças.'),
    'tooltip.headinajar.assembly.excision_head': (
        '27-B · Fits between two blocks of white wool.',
        '27-B · Vai entre dois blocos de lã branca.'),
    'tooltip.headinajar.assembly.booth_console': (
        '27-B · Bottom row, next to the Servo.',
        '27-B · Na fileira de baixo, ao lado do Servo.'),
    'tooltip.headinajar.assembly.servo': (
        '27-B · 2 for the chair, including 1 in the Excision Head.',
        '27-B · 2 para a cadeira, já contando 1 no Cabeçote de Excisão.'),
    'tooltip.headinajar.assembly.extra_servo': (
        'Make a third for the Collar Cam.',
        'Faça um terceiro para a Câmera de Colar.'),
    'tooltip.headinajar.assembly.surgical_steel_block': (
        '27-B · 9 ingots for the top of the Excision Head.',
        '27-B · 9 lingotes para o topo do Cabeçote de Excisão.'),
    'tooltip.headinajar.assembly.neuro_copper_wire': (
        '27-B · 3 for the Booth Console, 1 per Servo.',
        '27-B · 3 para o Console da Cabine, 1 por Servo.'),
    'tooltip.headinajar.assembly.lens': (
        '27-B · 1 for the Excision Head, 4 in all.',
        '27-B · 1 para o Cabeçote de Excisão, 4 no total.'),
    'tooltip.headinajar.clarity.optics': (
        'Find an amethyst shard in a geode or Field Office.',
        'Procure um fragmento de ametista num geodo ou na filial.'),
    'tooltip.headinajar.clarity.fitting': (
        'Free fitting · %s + %s at a clear crafting table to preview your head in the jar.',
        'Prova grátis · %s + %s numa bancada livre para ver sua cabeça no pote.'),
    'gui.headinajar.bookmark': (
        'Shift-click to bookmark',
        'Shift + clique para marcar'),
    'gui.headinajar.unbookmark': (
        'Shift-click to clear',
        'Shift + clique para tirar'),
}


def run(en, pt):
    for key, (english, portuguese) in COPY.items():
        en[key], pt[key] = english, portuguese
