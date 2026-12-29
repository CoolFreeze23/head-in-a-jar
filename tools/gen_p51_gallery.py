"""0.8.4, the Board's Gallery: the Cerebral Array at true size seats a head in an Overflow Bell in one place only.

The Array is a jury box three seats by three at 1:1 (each member in its real jar). A head that comes in a bell
(form/BigHeads.oversize) sits in the back row's centre seat, the Gallery, and nowhere else; one at a time; while it sits
the two back-row seats beside it are withdrawn (its bell takes their room). A new Array needs its box clear: three by
three, four blocks high. Each refusal is one action-bar line, in English and Brazilian Portuguese (Galeria the seat,
campânula the bell, as gen_p50 has it); the widths are checked under the generator's.
"""

R = 'refusal.headinajar.'

LINES = [
    (R + 'array.gallery_only', 'Members in a bell sit in the Gallery, centre back row. It is in the bylaws.',
     'Membros em campânulas ficam na Galeria, no centro da última fila. É norma.'),
    (R + 'array.gallery_taken', 'The Gallery is occupied. The Board has no further overflow seating.',
     'Galeria ocupada. O Conselho está sem assentos extras.'),
    (R + 'array.gallery_elbows', 'The bell needs both seats beside the Gallery empty. Elbow room is policy.',
     'Libere os dois lugares ao lado da Galeria. É norma dar folga aos cotovelos.'),
    (R + 'array.seat_withdrawn', 'Seat withdrawn while a bell sits in the Gallery. Do not lean on the placard.',
     'Assento retirado enquanto há campânula na Galeria. Não se apoie na placa.'),
    (R + 'array.no_room', 'The Board needs three by three clear, four high. It does not sit in halls.',
     'O Conselho exige 3 × 3 blocos livres e 4 de altura. Corredor não serve.'),
]


def run(EN, PT, write, shaped):
    from gen_p43_moments import OURS
    keys = [k for k, _e, _p in LINES]
    assert len(keys) == len(set(keys))
    taken = [key for key in keys if key in EN]
    assert not taken, f'already in the language files: {taken}'
    for key, en, pt in LINES:
        EN[key], PT[key] = en, pt
    OURS.update(keys)
    import gen_p39_dna as D
    D._check_action_bar(EN, PT, keys)
