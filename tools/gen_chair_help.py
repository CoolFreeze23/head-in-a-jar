"""Separation Chair prompts. The console has room for four short wrapped lines."""
_STRINGS = {
    "next": ("Next step", "Próximo passo"),
    "need": ("Need %s", "Faltam %s"),
    "power": ("Fuel a Galvanic Pile against the chair’s back.",
              "Abasteça a Pilha Galvânica encostada atrás da cadeira."),
    "charging": ("Charging. Wait for %s.", "Carregando. Aguarde até %s."),
    "part": ("Add %1$s × %2$s", "Insira %1$s × %2$s"),
    "transfer": ("Shift-click the part in your inventory to load it.",
                 "Use Shift + clique na peça do inventário para inserir."),
    "clear": ("Clear %s.", "Libere %s."),
    "sit": ("Close this. Use the empty chair without sneaking.",
            "Feche o painel. Use a cadeira vazia sem se agachar."),
    "already": ("Head on file", "Já separado"),
    "reattach": ("Use a Suture Kit to reattach your head first.",
                 "Use um Kit de Sutura para recolocar a cabeça."),
    "locked": ("Form pending", "Pendente"),
    "ready": ("Ready to sign", "Pode assinar"),
    "commit": ("Head removal. After %s s you cannot cancel.",
               "A cabeça sai. Após %s s não dá para cancelar."),
    "payment": ("At the cut the chair spends the parts and %s. Your head goes into the jar.",
                "No corte a cadeira gasta as peças e %s. Sua cabeça vai para o pote."),
    "risk": ("Botch risk %s%%", "Risco de erro %s%%"),
    "blade": ("Worn blade. %s%% chance of an upside-down head. Use a Replacement Blade before signing.",
              "Lâmina gasta. %s%% de chance de ficar de cabeça para baixo. Use uma Lâmina de Reposição antes de assinar."),
    "fresh": ("The blade is new. Purchasing declines a second one.",
              "A lâmina é nova. O setor de compras recusou a segunda."),
    "retry": ("Supplies changed. No charge. Check the chair and sign again.",
              "Os insumos mudaram. Sem cobrança. Confira a cadeira e assine de novo."),
    "obstructed": ("Stopped. Parts and power kept. Clear %s and sign again.",
                   "Operação suspensa. Peças e energia preservadas. Libere %s e assine de novo."),
}


_CLEARANCE = {
    "front_head": ("headroom in front", "o espaço à frente na altura da cabeça"),
    "left_head": ("headroom on the left", "o espaço à esquerda na altura da cabeça"),
    "front_left_head": ("headroom at front left", "a frente esquerda na altura da cabeça"),
    "front_ceiling": ("the ceiling in front", "o teto à frente"),
    "front_left_ceiling": ("the ceiling at front left", "o teto à frente e à esquerda"),
}


def run(en, pt):
    for name, (english, portuguese) in _CLEARANCE.items():
        key = "gui.headinajar.chair.space." + name
        en[key], pt[key] = english, portuguese
    for name, (english, portuguese) in _STRINGS.items():
        key = "gui.headinajar.chair.help." + name
        en[key], pt[key] = english, portuguese
