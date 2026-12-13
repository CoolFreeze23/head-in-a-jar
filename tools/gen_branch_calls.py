# Service recordings and short prompts after closing a branch barrel.
TEXT = {
    'branch.headinajar.call.office': (
        'Two calls waiting. Press the button by the bell.',
        'Duas ligações. Aperte o botão junto ao sino.'),
    'branch.headinajar.call.kiosk': (
        'One call waiting. Press the button on the front.',
        'Uma ligação. Aperte o botão da frente.'),
    'branch.headinajar.call.again': (
        'One call left. Press again when the button pops back out.',
        'Falta uma ligação. Quando o botão voltar, aperte de novo.'),
    'branch.headinajar.call.complete': (
        'All 12 records filed. You may stop ringing.',
        'As 12 fichas já foram arquivadas. Pode parar de tocar.'),
}


def run(en, pt):
    for key, (english, portuguese) in TEXT.items():
        en[key], pt[key] = english, portuguese
