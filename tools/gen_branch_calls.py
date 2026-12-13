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
        'Reprints · Empty main hand, book in offhand. Press the front button.',
        '2ª via · Mão principal vazia, livro na outra. Aperte o botão da frente.'),
    'doris.headinajar.entry': ('Record %s', 'Ficha %s'),
    'doris.headinajar.copy': ('Receivers’ Copy', 'Via dos liquidantes'),
    'doris.headinajar.issued': (
        'DORIS has signed your copy. For a reprint, press a branch button with your main hand empty and a book in your offhand.',
        'DORIS assinou sua via. Para outra, aperte o botão da filial com a mão principal vazia e um livro na outra.'),
    'doris.headinajar.reprinted': (
        'DORIS · Duplicate original issued. Both are the only copy.',
        'DORIS · Segunda via emitida. Ambas são a única original.'),
}


def run(en, pt):
    for key, (english, portuguese) in TEXT.items():
        en[key], pt[key] = english, portuguese
