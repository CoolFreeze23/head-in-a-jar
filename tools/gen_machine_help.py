"""One-line machine actions and empty-slot labels. Keep the action strip within 160 px."""
_STRINGS = {
    "water": ("Fill mixer with a water bucket", "Use um balde de água"),
    "sugar": ("Add sugar at top left", "Açúcar no alto à esquerda"),
    "kelp": ("Add kelp at middle left", "Alga no meio à esquerda"),
    "redstone": ("Add redstone at bottom left", "Redstone embaixo à esquerda"),
    "bottle": ("Glass bottle at top right", "Frasco no alto à direita"),
    "collect": ("Collect the output on the right", "Retire o produto à direita"),
    "power": ("Fuel an adjacent Galvanic Pile", "Use a Pilha Galvânica ao lado"),
    "clear": ("Clear the slots on the right", "Esvazie os espaços à direita"),
    "replace": ("Try another blood sample", "Troque a amostra de sangue"),
    "sequence": ("Take DNA to the Sequencer", "Leve o DNA ao Sequenciador"),
    "sample": ("Insert a blood sample", "Insira uma amostra de sangue"),
    "head": ("Jarred Head at top left", "Cabeça no Pote no alto"),
    "smaller": ("Try a normal, full-size jar", "Use um pote sem redução"),
    "sponge": ("Add a dry sponge", "Insira uma esponja seca"),
    "dry": ("Dry the sponge in a furnace", "Seque a esponja na fornalha"),
    "saline": ("Add bottled Cranial Saline", "Insira o Soro Craniano"),
    "serum": ("Insert a Serum Cassette", "Insira um cartucho de soro"),
    "charge": ("Charge the rig to 5,000 FE", "Carregue até 5.000 FE"),
    "seat": ("Insert a Jarred Head", "Insira uma Cabeça no Pote"),
    "broth": ("Use a Nutrient Broth Bucket", "Use um balde de Caldo Nutritivo"),
    "frame": ("Insert a frame at top left", "Estrutura no alto à esquerda"),
    "gantry.wait": ("Wait for the arm to stop", "Aguarde o braço parar"),
    "gantry.pad": ("Clear the pad to assemble", "Libere o topo para montar"),
    "gantry.move": ("Move module %s outlined in red", "Mova o módulo %s em vermelho"),
    "gantry.legs": ("Try %s to walk", "Tente usar %s"),
    "gantry.options": ("Walking modules", "Módulos de locomoção"),
    "gantry.charge": ("Add power (%1$s/%2$s FE)", "Carregue (%1$s/%2$s FE)"),
    "gantry.port": ("Fit a %s", "Instale %s"),
    "gantry.load": ("Remove weight to walk", "Reduza o peso para andar"),
    "gantry.assemble": ("Clear the top, then Assemble", "Topo livre? Aperte Montar"),
    "kelp_types": ("Kelp or Dried Kelp", "Alga ou alga seca"),
    "output": ("Output only", "Somente saída"),
    "repair": ("Mecha Plating for repairs", "Placa de Mecha para reparos"),
    "unused": ("This frame has no socket here", "Esta estrutura não usa este espaço"),
    "module": ("Module slot (%s)", "Espaço para módulo (%s)"),
    "samples": ("Try a Blood Sample or Fossilised Sample", "Use uma Amostra de Sangue ou Amostra Fossilizada"),
    "catalyst": ("Optional catalyst, e.g. a Slimeball", "Catalisador opcional, como uma bola de slime"),
    "gallery": ("Jarred Head or Overflow Bell. A bell needs both adjacent seats empty.",
                "Cabeça no Pote ou Campânula de Excesso. Para a campânula, deixe os dois lados livres."),
}


def run(en, pt):
    for name, (english, portuguese) in _STRINGS.items():
        key = "gui.headinajar.machine." + name
        en[key] = english
        pt[key] = portuguese
