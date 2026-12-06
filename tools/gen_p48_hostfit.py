"""0.8.4, the host fittings: a jar fitted to its host's body (art/entity/host_fit/).

Writes, from art/entity/host_fit/fit_table.py, each species' fit (`assets/headinajar/host_fit/<species>.json`, read by
client/hostfit/HostFit), and every fitting's GeckoLib geometry from its .bbmodel (each built by its *_geo.py; the
sheets are painted by paint_host_fit.py, never written here). The host files' necks that the fits sit on are written
with the rest of each species' host file (gen_p44_supplier for the nautiluses); fit_table checks they agree.
"""
import importlib.util
import json
import os

ROOT = os.path.normpath(os.path.join(os.path.dirname(os.path.abspath(__file__)), '..'))
ART = os.path.join(ROOT, 'art', 'entity', 'host_fit')
# the fittings' models (each art/entity/host_fit/<name>.bbmodel)
FITTINGS = ('nautilus_mount', 'nautilus_mouth', 'reducer_bushing', 'nautilus_mount_small', 'nautilus_mouth_small')


def _fit_table():
    spec = importlib.util.spec_from_file_location('host_fit_table', os.path.join(ART, 'fit_table.py'))
    mod = importlib.util.module_from_spec(spec)
    spec.loader.exec_module(mod)
    return mod


# the client options' screen (from the mods list: only the client's own file): (key, label, tooltip) in EN and pt-BR;
# the tooltips say what each option's comment in the file says
CONFIG_LINES = (
    ('title', 'Head in a Jar: Client Options', None, 'Head in a Jar: Opções do Cliente', None),
    ('photosensitive', 'Photosensitive mode',
     'No flashing, tearing or static bursts in the link HUD. Signal effects are shown as text instead.',
     'Modo fotossensível',
     'Sem piscadas, rasgos ou rajadas de estática no HUD do elo. Os efeitos de sinal aparecem como texto.'),
    ('staticIntensity', 'Static intensity',
     "How strong the link's static and scanlines are, in percent.",
     'Intensidade da estática',
     'O quão forte são a estática e as linhas de varredura do elo, em porcentagem.'),
    ('handshake', 'Neural Handshake',
     'Play the Neural Handshake timing game when first mounting a host (off: a flat +5% sync).',
     'Aperto de Mão Neural',
     'Jogar o minigame de tempo do Aperto de Mão Neural ao montar um hospedeiro pela primeira vez (desligado: +5% de sincronia fixos).'),
    ('doloresVoice', "DOLORES's voice",
     'DOLORES, the Separation Chair, speaks her lines aloud (off: her lines are shown as text only).',
     'Voz da DOLORES',
     'DOLORES, a Cadeira de Separação, fala suas falas em voz alta (desligado: só como texto).'),
    ('screenShake', 'Screen shake',
     "How much the mod's effects may move the camera (shake, kicks, field-of-view pulls), in percent. The photosensitive option turns them all off.",
     'Tremor de tela',
     'O quanto os efeitos do mod podem mexer a câmera (tremores, trancos, puxões de campo de visão), em porcentagem. O modo fotossensível desliga todos.'),
    ('memos', "DOLORES's memos",
     "DOLORES's memos: a line in chat, with a beep, the first time something new happens (off: none are shown).",
     'Memorandos da DOLORES',
     'Os memorandos da DOLORES: uma linha no chat, com um bipe, na primeira vez que algo novo acontece (desligado: nenhum aparece).'),
    ('hudNumbers', 'Numbers on the HUD',
     "Show the numbers beside the jar's bars all the time (off: only while low, or for a few seconds after they change).",
     'Números no HUD',
     'Mostrar os números ao lado das barras do pote o tempo todo (desligado: só quando estão baixos, ou por alguns segundos após mudarem).'),
    ('lanyards', 'Staff badges',
     'Show the staff badge on heads and stations that work for someone (off: no badges are drawn for you).',
     'Crachás da equipe',
     'Mostrar o crachá em cabeças e estações que trabalham para alguém (desligado: nenhum crachá é desenhado para você).'),
    ('geneQuirks', 'Gene quirks',
     "Hear other players' and hosts' gene quirks: the moos, oinks, croaks, sneezes and sobs (off: only your own).",
     'Manias genéticas',
     'Ouvir as manias genéticas de outros jogadores e hospedeiros: os mugidos, roncos, coaxos, espirros e soluços (desligado: só as suas).'),
    ('staffChalk', 'Clipboard chalk',
     "Show the Clipboard's chalk outlines round marked stops and areas while you hold one.",
     'Giz da Prancheta',
     'Mostrar os contornos de giz da Prancheta em paradas e áreas marcadas enquanto você segura uma.'),
    ('staffNameplates', 'Staff nameplates',
     "Show a worker's given name over it when you look at it from close by (off: no names; their stop lines still show).",
     'Plaquinhas de nome',
     'Mostrar o nome de um funcionário acima dele quando você olha de perto (desligado: sem nomes; as falas de parada ainda aparecem).'),
    ('hostFit', 'Host fittings',
     "How the company fits your jar on the hosts that have more than one fitting. Only how it looks, and only for you: "
     "where you ride, see from and are hit stays the same.",
     'Encaixes de hospedeiro',
     'Como a empresa encaixa seu pote nos hospedeiros que têm mais de um encaixe. Só a aparência, e só para você: '
     'onde você vai montado, de onde vê e onde é atingido continuam iguais.'),
    ('hostFit.button', 'Host fittings...', None, 'Encaixes de hospedeiro...', None),
    ('nautilus', 'Nautilus',
     "Shell: the Crown Cradle on top of the shell. Mouth: carried in the shell's opening, behind it.",
     'Náutilo',
     'Concha: o Berço da Coroa em cima da concha. Boca: levado na abertura da concha, atrás dela.'),
    ('zombie_nautilus', 'Zombie nautilus',
     "Shell: the Crown Cradle on top of the shell. Mouth: carried in the shell's opening, behind it.",
     'Náutilo zumbi',
     'Concha: o Berço da Coroa em cima da concha. Boca: levado na abertura da concha, atrás dela.'),
    ('fitting.shell', 'Shell', None, 'Concha', None),
    ('fitting.mouth', 'Mouth', None, 'Boca', None),
)


def run(EN, PT, write, shaped):
    import gen_p17_mecha as mecha
    table = _fit_table()
    for key, en, en_tip, pt, pt_tip in CONFIG_LINES:
        EN['headinajar.configuration.' + key], PT['headinajar.configuration.' + key] = en, pt
        if en_tip:
            EN['headinajar.configuration.%s.tooltip' % key], PT['headinajar.configuration.%s.tooltip' % key] = en_tip, pt_tip
    for path, data in sorted(table.files().items()):
        write(path, data)
    # the necks here; the downsized heads' neck_reduced is written and checked by gen_p49_downsizing
    bad = table.check_necks(reduced=False)
    assert not bad, bad
    models = [(name, os.path.join(ART, name + '.bbmodel')) for name in FITTINGS]
    # each family's own (art/entity/host_fit/<family>/<name>.bbmodel)
    for family, mod in table.families().items():
        models += [(name, os.path.join(ART, family, name + '.bbmodel')) for name in mod.FITTINGS]
    assert len({name for name, _ in models}) == len(models), 'two fittings share a name'
    for name, path in models:
        with open(path, encoding='utf-8') as f:
            g = mecha.geo(json.load(f), name)
        desc = g['minecraft:geometry'][0]['description']
        desc['visible_bounds_width'], desc['visible_bounds_height'], desc['visible_bounds_offset'] = 2, 3, [0, 0.5, 0]
        write(f'assets/headinajar/geo/entity/host_fit/{name}.geo.json', g)
