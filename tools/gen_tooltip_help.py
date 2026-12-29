"""Short inventory instructions, shared by hovered items and recipe viewers."""


def run(en, pt):
    lines = {
        'clarity.iron': (
            'Craft with bone meal and coal or charcoal for Surgical Steel Blend.',
            'Junte farinha de osso e carvão mineral ou vegetal para fazer Mistura de Aço Cirúrgico.'),
        'help.details': (
            'Hold Shift for details',
            'Segure Shift para ver detalhes'),
        'help.pile.start': (
            'Place behind the chair. Feed it %s %s per operation.',
            'Ponha atrás da cadeira. Use %s × %s por operação.'),
        'help.chair.load': (
            'Load a jar, goggles, Collar Cam and %s saline bottles.',
            'Ponha pote, óculos, Câmera de Colar e %s frascos de soro.'),
        'help.saline.chair': (
            'Load %s bottles into the chair or refill your jar.',
            'Ponha %s frascos na cadeira ou reabasteça seu pote.'),
        'help.mixer': (
            'Add water, sugar, kelp or dried kelp, and redstone. Insert glass bottles.',
            'Use água, açúcar, alga ou alga seca e redstone. Insira frascos de vidro.'),
        'help.mixer.batch': (
            'One bucket of water fills 4 bottles. Base cost %s FE.',
            'Um balde de água rende 4 frascos. Custo base de %s FE.'),
        'help.goggles': (
            'The Separation Chair fits these to your head.',
            'A Cadeira de Separação coloca os óculos na sua cabeça.'),
        'help.goggles.swap': (
            'Use a new pair on your jar on the ground or in a Life Support Cradle.',
            'Use o par novo no seu pote, no chão ou no Berço de Suporte Vital.'),
        'help.collar': (
            'Load into the Separation Chair so your body can see.',
            'Ponha na Cadeira de Separação para seu corpo enxergar.'),
        'help.satchel.pickup': (
            'Press %s on your jar to pick it up.',
            'Aperte %s no seu pote para pegá-lo.'),
        'help.satchel.place': (
            'Hold the satchel and press %s + %s to set the jar down.',
            'Com a bolsa na mão, aperte %s + %s para pôr o pote no chão.'),
        'help.suture.carry': (
            'Carrying your jar? Hold %s for %s s to reattach your head.',
            'Carregando o pote? Segure %s por %s s para recolocar a cabeça.'),
        'help.suture.jar': (
            'In your jar? Aim at your body and press %s with the kit in hand.',
            'No pote? Mire no corpo e aperte %s com o kit na mão.'),
        'help.frame': (
            'Fit this frame in the Assembly Gantry.',
            'Instale esta estrutura no Pórtico de Montagem.'),
        'help.frame.module': (
            'Assembly Gantry · %s slot · %s kg',
            'Pórtico de Montagem · Encaixe de %s · %s kg'),
    }
    for suffix, (english, portuguese) in lines.items():
        key = 'tooltip.headinajar.' + suffix
        en[key] = english
        pt[key] = portuguese
