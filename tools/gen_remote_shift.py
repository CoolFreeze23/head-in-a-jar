"""Redstone gauges and the optional mining trip from a Life Support Cradle."""


def run(en, pt, write):
    key = "advancements.headinajar.travel_expenses"
    for name, english, portuguese in (
        (key + ".title", "Travel Expenses", "Despesas de Viagem"),
        (key + ".description",
         "Leave your head in the Cradle. Walk 32 blocks horizontally, mine ore beyond that mark and bring a drop back.",
         "Deixe a cabeça no Berço. Ande 32 blocos na horizontal, extraia minério além da marca e traga um item da extração."),
        ("tooltip.headinajar.remote.pile",
         "Comparator reads fuel. The last piece keeps it at 1.",
         "O comparador mede o combustível. A última peça mantém o sinal em 1."),
        ("tooltip.headinajar.remote.cradle",
         "Comparator · 0 free, 1 no power, 2 dry, 3–15 saline.",
         "Comparador · 0 livre, 1 sem energia, 2 seco, 3–15 soro."),
        ("tooltip.headinajar.remote.trip",
         "Dock your head. Mine ore at least %s blocks away horizontally and bring a drop back.",
         "Deixe a cabeça aqui. Extraia minério a pelo menos %s blocos na horizontal e traga o que cair."),
        ("message.headinajar.remote.return",
         "Sample collected. Bring it back to your Cradle for reimbursement.",
         "Amostra coletada. Volte com ela ao Berço para pedir reembolso."),
    ):
        en[name], pt[name] = english, portuguese
    write("data/headinajar/advancement/travel_expenses.json", {
        "parent": "headinajar:separated",
        "criteria": {"returned": {"trigger": "headinajar:event", "conditions": {"event": "travel_expenses"}}},
        "display": {
            "icon": {"id": "headinajar:life_support_cradle"},
            "title": {"translate": key + ".title"},
            "description": {"translate": key + ".description"},
            "frame": "task", "show_toast": True, "announce_to_chat": True, "hidden": False,
        },
        "rewards": {"experience": 25},
    })
