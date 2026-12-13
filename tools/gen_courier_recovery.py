"""Courier estimates, delivery updates and existing copies of the written handbook."""


def run(EN, PT, write):
    for key, en, pt in (
        ('gui.headinajar.courier.tooltip',
         'Bring your body here, even at 0 FE. Powered Relay Masts can save 15 s.',
         'Traga seu corpo até aqui, mesmo com 0 FE. Mastros Retransmissores com energia podem poupar 15 s.'),
        ('gui.headinajar.courier.waiting', 'Waiting', 'Aguardando'),
        ('courier.headinajar.pending', 'Checking the route…', 'Consultando a rota…'),
        ('courier.headinajar.quote',
         'Courier estimate of %2$s s for %1$s FE.',
         'O Entregador leva cerca de %2$s s por %1$s FE.'),
        ('courier.headinajar.booked', 'Courier booked.', 'Entregador chamado.'),
        ('courier.headinajar.booked_fee',
         'Courier due in %2$s s. Paid %1$s FE.',
         'O Entregador chega em %2$s s. Taxa paga de %1$s FE.'),
        ('courier.headinajar.freight', 'Corpse handling +%s s.', 'Transporte de cadáver +%s s.'),
        ('courier.headinajar.crossing', 'Dimension crossing +%s s.', 'Outra dimensão +%s s.'),
        ('courier.headinajar.shortfall', 'Low charge +%s s.', 'Pouca carga +%s s.'),
        ('courier.headinajar.relay', 'Relay route −%s s.', 'Rota por mastros −%s s.'),
        ('courier.headinajar.revised', 'Pickup changed. %s', 'A retirada mudou. %s'),
        ('courier.headinajar.replaced',
         'A different body is on file. Fee refunded. Book again if needed.',
         'Há outro corpo na ficha. Taxa devolvida. Se precisar, chame o Entregador de novo.'),
        ('courier.headinajar.loading',
         'Courier waiting for the pickup area to load.',
         'O Entregador aguarda o carregamento da área de retirada.'),
        ('courier.headinajar.blocked',
         'Delivery on hold. Make room beside you on solid ground. The Courier will retry.',
         'Entrega em espera. Abra espaço ao seu lado em chão firme. O Entregador vai tentar de novo.'),
        ('courier.headinajar.failed',
         'Delivery failed. Fee refunded. Clear space on solid ground and book again.',
         'Entrega sem sucesso. Taxa devolvida. Abra espaço em chão firme e chame o Entregador de novo.'),
    ):
        EN[key], PT[key] = en, pt

    # Both earlier editions take the same single keybind as the current printed page.
    for lang in (EN, PT):
        page = lang['book.headinajar.print.getting_home.courier.1']
        lang['book.headinajar.written2.getting_home.courier.1'] = page
        lang['book.headinajar.written.12'] = page.replace('%1$s', '%s')
