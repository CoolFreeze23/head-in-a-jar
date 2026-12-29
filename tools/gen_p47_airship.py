"""Lines and data for the 0.8.3 release (The Company Airship): the happy ghast, the ghastling, the dried ghast and the
snow golem at work for the company. Imported by gen_data.py after gen_p46_heritage and before the handbook generator
(gen_p27_clarity).

The happy ghast, the ghastling, the dried ghast and the harness exist only with the supplier: anything they need is
named by its minecraft: id, behind gen_p44_supplier's cond() or opt(), so it is simply absent without the supplier.
These work without it: the snow golem's jobs, tears carrying their donor, Head in the Clouds for any flier, the
Tethered Post and the new placards.

It writes (one section each; each section's lines are (key, en, pt) and its action-bar arguments a dict):
- RIDE (3.1): the Rideshare, a jar flying a living happy ghast; Commuter;
- FREIGHT (3.2, 3.22): Air Freight, the snow golem's jobs, the Tethered Post; Airmail;
- CHO (3.3): the Chief Happiness Officer;
- TEARS (3.4): Grief to Joy, tears that carry their donor; Turning That Frown;
- GRAD (3.5): the Graduate Scheme, the dried ghast in the Life Support Cradle, shadowing; Graduate Scheme;
- CLOUD (3.6): Cloud Nine, the happy ghast's gene;
- TIER3 (3.17-3.21): In-Flight Delivery, Head in the Clouds, the Flight Deck, the Executive's Entourage, the Jar Barge;
- PAPER: the chapter's paperwork (Board motions, Form 7-A, Incident 0721, the Treadmill line);
- PLACARD: the new placard notices;
- LOOKS: the company ghast's looks and the jars' (the creative pass).
Every new language line, en_us and pt_br; each action-bar line is checked under 400 px.
"""
import json
import os

HERE = os.path.dirname(os.path.abspath(__file__))
ROOT = os.path.join(HERE, '..')
RES = os.path.join(ROOT, 'src', 'main', 'resources')

R = 'refusal.headinajar.'
M = 'message.headinajar.'
S = 'staff.headinajar.'
A = 'advancements.headinajar.'


def advancement(EN, write, name, parent, icon, hidden=False, frame='task'):
    """An advancement fired by the code (trigger headinajar:event, event = its name), with the English beside each key."""
    write(f'data/headinajar/advancement/{name}.json', {
        'parent': parent,
        'criteria': {'done': {'trigger': 'headinajar:event', 'conditions': {'event': name}}},
        'display': {'icon': {'id': icon},
                    'title': {'translate': f'{A}{name}.title', 'fallback': EN[f'{A}{name}.title']},
                    'description': {'translate': f'{A}{name}.description', 'fallback': EN[f'{A}{name}.description']},
                    'frame': frame, 'show_toast': True, 'announce_to_chat': not hidden, 'hidden': hidden}})


# ---------------------------------------------------------------------------------------------------------------
# RIDE (3.1): the Rideshare.
# The Java side: airship/Rideshare (the boarding and its refusals), airship/Flight (Commuter), form/FormEvents and
# client/ClientEvents (a jar's Use reaches the ghast), clarity/Memos.RIDESHARE. (key, en, pt).
RIDE_LINES = [
    (R + 'rideshare.no_harness', 'No harness, no seat. Fit one with your hands, or ask a colleague.',
     'Sem arreio, sem passeio. Coloque um com as mãos, ou peça a um colega.'),
    (R + 'rideshare.ghastling', 'That one is still learning to float. Wait until it has grown.',
     'Esse aí ainda é estagiário do ar. Espere ele crescer.'),
    (R + 'rideshare.front_taken', 'The front seat is taken. Jars ride at the front, or not at all.',
     'O banco da frente está ocupado. Pote viaja na frente, ou não viaja.'),
    (R + 'rideshare.someone_else', 'That ghast is giving someone else a lift. Ask them to trust you.',
     'Esse ghast já está dando carona. Peça ao motorista que confie em você.'),
    (R + 'rideshare.on_shift', 'That ghast is on the clock. Staff are not company cars.',
     'Esse ghast está de serviço. Funcionário não é carro da firma.'),
    ('memo.headinajar.rideshare', 'A happy ghast has agreed to carry you. It has not signed anything. Please keep it that way.',
     'Um ghast feliz aceitou carregar você. Ele não assinou nada. Que continue assim: a felicidade dele não tem contrato.'),
    (A + 'commuter.title', 'Commuter', 'Carona Corporativa'),
    (A + 'commuter.description', 'Fly 500 blocks as a jar in the front seat of a happy ghast',
     'Voe 500 blocos como pote no banco da frente de um ghast feliz'),
]
RIDE_ARGS = {}


def _supplied_advancement(EN, write, name, parent, icon, hidden=False, frame='task'):
    """An advancement about the happy ghast: loaded only where the supplier registers it (its icon may be theirs too)."""
    from gen_p44_supplier import cond

    def gated(path, data):
        data['neoforge:conditions'] = [cond('happy_ghast')]
        write(path, data)
    advancement(EN, gated, name, parent, icon, hidden, frame)


def _ride(EN, PT, write, shaped):
    from gen_p44_supplier import opt
    # what a plain jar may Use to be seated (boats and minecarts keep their own rule in FormEvents.jarCanBoard)
    write('data/headinajar/tags/entity_type/jar_boardable.json', {'values': [opt('happy_ghast')]})
    _supplied_advancement(EN, write, 'commuter', 'headinajar:separated', 'minecraft:white_harness')


# ---------------------------------------------------------------------------------------------------------------
# FREIGHT (3.2, 3.22): Air Freight, the snow golem's jobs, the Tethered Post.
D = 'desk.headinajar.'
FREIGHT_LINES = [
    # Air Freight: the living happy ghast's title (airship/AirFreight.livingTitle), its floating lines and refusals
    ('title.headinajar.staff.minecraft.happy_ghast', 'Air Freight', 'Frete Aéreo'),
    (S + 'say.stood_on', 'Please do not stand on colleagues.', 'Por favor, não pise nos colegas.'),
    (S + 'say.rain_break', 'It is standing in the rain. This is its break.', 'Está parado na chuva. É o intervalo dele.'),
    (S + 'say.no_strike', 'Happy ghasts do not strike. HR is studying this.',
     'Ghast feliz não faz greve. O RH está estudando o caso.'),
    (S + 'say.ghast_grievance', 'It is called a happy ghast. That is a job title, not a guarantee.',
     'Chama-se ghast feliz. É um cargo, não uma garantia.'),
    (R + 'lanyard.ridden', 'Someone is riding that candidate. Interviews are held on the ground.',
     'Tem alguém montado nesse candidato. Entrevista é no chão.'),
    (R + 'freight.no_steering', 'Staff may give lifts. Staff may not be steered.',
     'Funcionário pode dar carona. Funcionário não tem volante.'),
    ('memo.headinajar.air_freight', 'Your new colleague floats. Please do not tie paperwork to it.',
     'Seu novo colega flutua. Por favor, não amarre papelada nele.'),
    (A + 'airmail.title', 'Airmail', 'Correio Aéreo'),
    (A + 'airmail.description', 'Have a happy ghast make 50 trips. It did not ask where to.',
     'Faça um ghast feliz cumprir 50 viagens. Ele não perguntou para onde.'),
    # the snow golem's jobs (with or without the supplier)
    (S + 'say.golem_snowballs', '%s snowballs, filed under Payroll.', '%s bolas de neve, arquivadas na Folha de Pagamento.'),
    (D + 'snow_golem.snowball', 'One snowball, filed in the cold store.', 'Uma bola de neve, arquivada na câmara fria.'),
    (D + 'snow_golem.two', 'Two snowballs. It is cold today. It is thriving.', 'Duas bolas de neve. Hoje está frio. Ele está prosperando.'),
    (D + 'snow_golem.melting', 'It is melting. Slowly. Professionally.', 'Está derretendo. Devagar. Com profissionalismo.'),
    (D + 'status.snow_golem', 'Makes the day\'s snowball for a container it touches.',
     'Faz a bola de neve do dia para um recipiente adjacente.'),
    # the Tethered Post
    (S + 'say.tethered', 'Every member of staff has a line manager. Some have a line.',
     'Todo funcionário responde a alguém. Alguns respondem a um poste.'),
]
FREIGHT_ARGS = {}

# The happy ghast's rules on its staff row (airship/AirFreight: quirk ids read by Quirks, Strikes, Detail and Workforce)
FREIGHT_QUIRKS = ['stood_on', 'rain_break', 'never_strikes', 'slow_whistle']


def _row(path):
    import json
    full = os.path.join(RES, 'data', 'headinajar', 'headinajar', 'staff', f'{path}.json')
    with open(full, encoding='utf-8') as f:
        return json.load(f)


def _freight(EN, PT, write, shaped):
    from gen_p44_supplier import cond
    # the happy ghast's row (gen_p44_supplier wrote it): its rules, as quirks
    row = _row('happy_ghast')
    row['work']['quirks'] = list(FREIGHT_QUIRKS)
    write('data/headinajar/headinajar/staff/happy_ghast.json', row)
    # the snow golem's head works the Cold Room desk
    row = _row('snow_golem')
    row['desk'] = 'snow_golem'
    write('data/headinajar/headinajar/staff/snow_golem.json', row)
    # Airmail: loaded only where the happy ghast is
    advancement(EN, write, 'airmail', 'headinajar:non_human_resources', 'minecraft:snowball')
    import json
    path = os.path.join(RES, 'data', 'headinajar', 'advancement', 'airmail.json')
    with open(path, encoding='utf-8') as f:
        adv = json.load(f)
    adv['neoforge:conditions'] = [cond('happy_ghast')]
    write('data/headinajar/advancement/airmail.json', adv)


# ---------------------------------------------------------------------------------------------------------------
# CHO (3.3): the Chief Happiness Officer.
# Its bell lines: (en noise, en HR, pt noise, pt HR)
CHO_BELLS = [
    ('Oooh!', 'Is it Friday?', 'Ôôôh!', 'Já é sexta?'),
    ('Oooh!', 'I love it here.', 'Ôôôh!', 'Eu amo trabalhar aqui.'),
    ('Hoooo.', 'I used to be a ghast. I did the work.', 'Huuuu.', 'Eu já fui um ghast. Eu fazia o trabalho.'),
    ('Hoooo.', 'Every cloud is a meeting room.', 'Huuuu.', 'Toda nuvem é uma sala de reunião.'),
]
CHO_LINES = [
    (D + 'happy_ghast.refuses', 'It refuses to be disengaged. HR has tried.', 'Ele se recusa a desanimar. O RH já tentou.'),
    (D + 'happy_ghast.first_cheer',
     'The Chief Happiness Officer has spoken to %1$s. %1$s is fine now. Please do not ask how.',
     'O Diretor de Felicidade conversou com %1$s. %1$s está bem agora. Por favor, não pergunte como.'),
    (D + 'happy_ghast.cheer', '%s has been cheered up. HR is not asking how.', '%s foi animado. O RH prefere não saber como.'),
    (D + 'ghast.spared', 'The Grief Counsellor still cries. It cries less.', 'O Apoio ao Luto ainda chora. Chora menos.'),
    (D + 'status.happy_ghast', 'Cheers everyone within 8 blocks. Ring the bell with a snowball.',
     'Anima todos num raio de 8 blocos. Toque a campainha com uma bola de neve.'),
]
for _n, (_en, _eh, _pt, _ph) in enumerate(CHO_BELLS, 1):
    CHO_LINES.append((f'bell.headinajar.minecraft.happy_ghast.{_n}.noise', _en, _pt))
    CHO_LINES.append((f'bell.headinajar.minecraft.happy_ghast.{_n}.hr', _eh, _ph))
CHO_ARGS = {}


def _cho(EN, PT, write, shaped):
    # the happy ghast's head: its desk (airship/ChiefHappiness.DESK) and its bells
    row = _row('happy_ghast')
    row['bells'] = len(CHO_BELLS)
    row['desk'] = 'happy_ghast'
    write('data/headinajar/headinajar/staff/happy_ghast.json', row)


# ---------------------------------------------------------------------------------------------------------------
# TEARS (3.4): Grief to Joy. The Java side: airship/TearDonor (the headinajar:tear_donor component), airship/Tears (the
# tears, the dried ghast's donation, its mark by position, the Counsellor's joy), mixin/DriedGhastCraftMixin,
# block/DeskJobs (the Counsellor's dawn tear), genetics/GeneActives (Weeping Glands), airship/Graduates.born.
TEARS_LINES = [
    # the tear's name (vanilla's item_name, so any game shows it)
    ('item.headinajar.ghast_tear.counsellor', 'Ghast Tear (Grief Counsellor No. %s)', 'Lágrima de Ghast (Apoio ao Luto Nº %s)'),
    ('item.headinajar.ghast_tear.counsellor_unfiled', 'Ghast Tear (Grief Counsellor)', 'Lágrima de Ghast (Apoio ao Luto)'),
    ('item.headinajar.ghast_tear.glands', 'Ghast Tear (Weeping Glands, %s)', 'Lágrima de Ghast (Glândulas Chorosas, %s)'),
    # the donor, as a file and a lore line name it
    (S + 'donor.counsellor', 'Grief Counsellor No. %s', 'Apoio ao Luto Nº %s'),
    (S + 'donor.counsellor_unfiled', 'a Grief Counsellor', 'um Apoio ao Luto'),
    (S + 'donor.glands', 'Weeping Glands (%s)', 'Glândulas Chorosas (%s)'),
    (S + 'donor.named', '%s (%s)', '%s (%s)'),
    ('lore.headinajar.donation', 'From the tears of %s', 'Feito das lágrimas de %s'),
    # the ghastling's file and the Counsellor's
    (S + 'history.hydrated', 'Hydrated day %s, from the tears of %s.', 'Hidratado no dia %s com as lágrimas de %s.'),
    (S + 'history.hydrated.plain', 'Hydrated on site, day %s.', 'Hidratado no local de trabalho no dia %s.'),
    (S + 'history.gave_rise', 'Gave rise to No. %s, day %s.', 'Deu origem ao Nº %s, dia %s.'),
    # the Counsellor's first happy line, at the dawn after its ghastling grows up
    ('desk.headinajar.ghast.joy.noise', 'Ooooooh.', 'Uuuuuuh.'),
    ('desk.headinajar.ghast.joy.hr', 'Is that mine? It looks like me. It looks happy.',
     'Aquele é meu? Parece comigo. Parece feliz.'),
    ('memo.headinajar.hydrated',
     'A new colleague has been hydrated from %1$s\'s tears. We have told %1$s. %1$s cried.',
     'Um novo colega foi hidratado com as lágrimas de %1$s. Contamos para %1$s. %1$s chorou. A roda gira.'),
    ('memo.headinajar.sad_tears',
     'Your most productive member of staff is also your least happy. These facts are not connected. Please stop '
     'connecting them.',
     'Seu funcionário mais produtivo é também o mais infeliz. Uma coisa não tem nada a ver com a outra. Pare de ligar '
     'os pontos.'),
    (A + 'turning_that_frown.title', 'Turning That Frown', 'Sorria, Você Está Sendo Hidratado'),
    (A + 'turning_that_frown.description', 'Raise a ghastling to adulthood from the tears of one Grief Counsellor',
     'Crie um ghastling até a idade adulta com as lágrimas de um só funcionário do Apoio ao Luto'),
]
TEARS_ARGS = {}


def _tears(EN, PT, write, shaped):
    from gen_p44_supplier import cond
    advancement(EN, write, 'turning_that_frown', 'headinajar:staff_number', 'minecraft:ghast_tear', hidden=True)
    _gate(write, 'turning_that_frown', cond('dried_ghast', 'block'))


def _gate(write, name, condition):
    """Re-writes an advancement with a load condition: it exists only where the supplier delivers what it is about."""
    path = os.path.join(RES, 'data', 'headinajar', 'advancement', name + '.json')
    import json
    with open(path, encoding='utf-8') as f:
        data = json.load(f)
    data['neoforge:conditions'] = [condition]
    write(f'data/headinajar/advancement/{name}.json', data)


# ---------------------------------------------------------------------------------------------------------------
# GRAD (3.5): the Graduate Scheme. The Java side: airship/Therapy (the dried ghast in the Life Support Cradle),
# block/LifeSupportCradleBlock(Entity) (the seat, the stage synced as GhastStage), airship/Graduates (the file at birth,
# shadowing by a proximity count, growing up, the hire, visitors at a plinth head's dawn), staff/StaffFile.Career
# (shadowed, mentor), staff/work/WorkTable.of (the learned job), compat/JadeCompat and JadeStaffData (the lines).
GRAD_LINES = [
    # the Cradle
    (R + 'cradle.ghast_busy', 'One applicant at a time. This one is still damp.', 'Um candidato por vez. Este ainda está úmido.'),
    (R + 'cradle.ghast_head', 'This Cradle is holding %s\'s head. One patient at a time.',
     'Este Berço está com a cabeça de %s. Um paciente por vez.'),
    (R + 'cradle.ghast_dry', 'The Cradle is dry. Rehydration needs saline: fill it with %2$s.',
     'O Berço está seco. Reidratação pede soro: encha com %2$s.'),
    (M + 'therapy.admitted', 'Admitted for Rehydration Therapy. Four stages, about a minute each.',
     'Internado para Reidratação. Quatro etapas, um minuto cada, mais ou menos.'),
    (M + 'therapy.stage', 'In rehydration: stage %s of %s. Please do not tap the glass.',
     'Em reidratação: etapa %s de %s. Favor não bater no vidro.'),
    (M + 'therapy.hatched', 'Your new colleague is ready. It is a little damp.', 'Seu novo colega está pronto. Está um pouco úmido.'),
    (M + 'therapy.interrupted', 'Therapy interrupted. It will have to start again.', 'Terapia interrompida. Vai ter que começar tudo de novo.'),
    (S + 'history.cradle', 'Rehydrated in a Life Support Cradle day %s, from the tears of %s.',
     'Reidratado num Berço de Suporte Vital no dia %s com as lágrimas de %s.'),
    (S + 'history.cradle.plain', 'Rehydrated in a Life Support Cradle, day %s. A little damp.',
     'Reidratado num Berço de Suporte Vital, dia %s. Um pouco úmido.'),
    ('memo.headinajar.graduate_born',
     'A ghastling has been born on company premises. It is on work experience. It is not employed. Please do not ask '
     'it to do anything.',
     'Nasceu um ghastling nas dependências da empresa. Está no Jovem Aprendiz. Não é funcionário. Favor não pedir nada '
     'a ele.'),
    # shadowing
    ('memo.headinajar.shadowing',
     'A ghastling is following your staff about. HR calls it the Graduate Scheme. The ghastling calls it nothing; it '
     'is very small.',
     'Tem um ghastling seguindo sua equipe para todo lado. O RH chama isso de Programa de Trainee. O ghastling não chama '
     'de nada: é muito pequeno.'),
    (S + 'history.shadowed', 'Shadowed %s, %s. Grown up day %s.', 'Acompanhou %s, %s. Cresceu no dia %s.'),
    (S + 'graduate.grown', 'Your graduate No. %s has grown up. It may now be hired. It has been told it is very lucky.',
     'Seu trainee Nº %s cresceu. Já pode ser contratado. Disseram a ele que é muita sorte.'),
    (M + 'graduate.hired', 'Shadowed %s, %s. Joins as an Associate.', 'Acompanhou %s, %s. Entra como Associado.'),
    ('jade.headinajar.staff.graduate', 'Graduate. Shadowing %s. Not on the payroll.', 'Trainee. Acompanhando %s. Fora da folha.'),
    ('jade.headinajar.applicant', 'Applicant. Add water.', 'Candidato. Adicione água.'),
    ('jade.headinajar.cradle.therapy', 'In rehydration: stage %s of %s', 'Em reidratação: etapa %s de %s'),
    ('jade.headinajar.cradle.dry', 'The Cradle is dry. Rehydration needs saline.', 'O Berço está seco. Reidratação pede soro.'),
    ('config.jade.plugin_headinajar.applicants', 'Dried ghasts and their therapy', 'Ghasts secos e sua terapia'),
    # visitors at a plinth head's dawn
    ('desk.headinajar.visitor', 'A visitor. How lovely.', 'Uma visita. Que amor.'),
    ('desk.headinajar.visitor.grow', 'Visitors grow. Please plan.', 'Visita cresce. Planeje-se.'),
    (A + 'graduate_scheme.title', 'Graduate Scheme', 'Programa de Trainee'),
    (A + 'graduate_scheme.description', 'Hire a grown happy ghast that shadowed one of your staff as a ghastling',
     'Contrate um ghast feliz adulto que, ainda ghastling, acompanhou alguém da sua equipe'),
]
_NAMED = (['Gerald (Ghast)', 'Farming'], ['Gerald (Ghast)', 'Lavoura'])
GRAD_ARGS = {
    R + 'cradle.ghast_head': lambda i: [['CoolFreeze23']],
    R + 'cradle.ghast_dry': lambda i: [['Galvanic Pile', 'Cranial Saline'] if i == 0 else ['Pilha Galvânica', 'Soro Craniano']],
    M + 'therapy.stage': lambda i: [['4', '4']],
    M + 'graduate.hired': lambda i: [_NAMED[i]],
}


def _grad(EN, PT, write, shaped):
    from gen_p44_supplier import cond
    advancement(EN, write, 'graduate_scheme', 'headinajar:non_human_resources', 'minecraft:dried_ghast')
    _gate(write, 'graduate_scheme', cond('happy_ghast'))


# ---------------------------------------------------------------------------------------------------------------
# CLOUD (3.6): Cloud Nine. The Java side: genetics/Gene (CLOUD_NINE appended, its pairs), airship/CloudNine (the heal,
# the steam, the hum; the dried ghast's fraction; the ghastling's sample), block/LabMachines.Centrifuge,
# item/GeneticsItems.Syringe, fx/GeneSounds.HUM. The hum is a new sound (tools/snd/recipes_airship.py).
CLOUD_GENE = ('cloud_nine', 'Cloud Nine', 'Nas Nuvens',
              'The happy ghast’s gene restores 1 health in rain, snow or the cloud layer. Every 2 s in a mecha, every 3 s in a body or host.',
              'Na chuva, na neve ou entre as nuvens, o gene do ghast feliz recupera 1 de vida a cada 2 s num mecha ou 3 s num corpo ou hospedeiro.',
              'Cost: you hum when it rains. It is the company jingle. You do not know the words. There are no words.',
              'Custo: você cantarola quando chove. É o jingle da empresa. Você não sabe a letra. Não tem letra.')
CLOUD_PAIRS = (
    [('cloud_nine', 'weeping_glands', 'Closure', 'Lavou a Alma',
      'Tears and rain. HR calls it closure.', 'Lágrima e chuva. O RH chama de encerramento de ciclo.')],
    [('cloud_nine', 'blaze_core', 'Fire and Rain', 'Fogo e Chuva',
      'Rain and fire do not share a desk.', 'Chuva e fogo não dividem a mesma mesa.')])
CLOUD_LINES = [
    (M + 'cloud_nine.spun', 'It rehydrates slightly.', 'Ele se reidrata um pouquinho.'),
    (M + 'cloud_nine.ghastling', 'Small, and mostly air. Half a sample.', 'Pequeno, e quase todo ar. Meia amostra.'),
]
CLOUD_ARGS = {}


def early(EN, PT):
    """The 0.8.3 gene's name, lines and carrier, and its pairs, before the lists of who carries what (as
    gen_p46_heritage.early)."""
    import gen_p16_repairs3
    import gen_p39_lines
    from gen_p43_moments import OURS
    gen_p16_repairs3.CREATURES['happy_ghast'] = ('Happy Ghast', 'Ghast Feliz')
    gene, en_name, pt_name, en_desc, pt_desc, en_cost, pt_cost = CLOUD_GENE
    key = f'gene.headinajar.{gene}'
    assert key not in EN, key
    EN[key], PT[key] = en_name, pt_name
    EN[key + '.desc'], PT[key + '.desc'] = en_desc, pt_desc
    EN[key + '.cost'], PT[key + '.cost'] = en_cost, pt_cost
    OURS.update([key, key + '.desc', key + '.cost'])
    synergies, conflicts = CLOUD_PAIRS
    gen_p39_lines.SYNERGIES.extend(synergies)
    gen_p39_lines.CONFLICTS.extend(conflicts)


def _cloud(EN, PT, write, shaped):
    import json
    # the hum: a new sound made for the mod (tools/snd/recipes_airship.py), files and subtitle from the hand-off
    with open(os.path.join(HERE, 'snd', 'events.json'), encoding='utf-8') as f:
        events = {e['id'].split(':', 1)[1]: e for e in json.load(f)['events']}
    path = os.path.join(RES, 'assets', 'headinajar', 'sounds.json')
    with open(path, encoding='utf-8') as f:
        table = json.load(f)
    e = events['gene.quirk.hum']
    for name in e['files']:
        assert os.path.exists(os.path.join(RES, 'assets', 'headinajar', 'sounds', name.split(':', 1)[1] + '.ogg')), name
    key = 'subtitles.headinajar.gene.quirk.hum'
    table['gene.quirk.hum'] = {'sounds': [{'name': n, 'attenuation_distance': e['attenuation']} for n in e['files']], 'subtitle': key}
    EN[key], PT[key] = e['subtitle']['en_us'], e['subtitle']['pt_br']
    from gen_p43_moments import OURS
    OURS.add(key)
    write('assets/headinajar/sounds.json', table)
    # the Gene Departments page counted the genes when there were ninety-one
    import gen_p27_handbook_b as hb
    dept = next(x for x in hb.ENTRIES if (x['cat'], x['id']) == ('research', 'departments'))
    intro = dept['pages'][0]
    old = ('forty new ones, ninety-one in all', 'quarenta novos, noventa e um ao todo')
    new = ('forty new ones, ninety-two in all', 'quarenta novos, noventa e dois ao todo')
    assert old[0] in intro[1] and old[1] in intro[2], intro
    dept['pages'][0] = (intro[0], intro[1].replace(old[0], new[0]), intro[2].replace(old[1], new[1]))


# ---------------------------------------------------------------------------------------------------------------
# TIER3 (3.17-3.21): In-Flight Delivery, Head in the Clouds, the Flight Deck, the Executive's Entourage, the Jar Barge.
# The Java side: form/Courier (In-Flight Delivery), form/NeuroLink.CLOUD_COVER and airship/Flight (Head in the Clouds,
# the Flight Deck, the Jar Barge), airship/Entourage and mecha/Executive (the Entourage). (key, en, pt).
TIER3_LINES = [
    # 3.17 In-Flight Delivery (chat lines, as the Courier's are)
    ('courier.headinajar.seated', 'Delivered to seat %s, a little damp. Please keep your arms inside the ghast.',
     'Entregue no assento %s, meio úmido. Mantenha os braços dentro do ghast; os seus acabaram de chegar.'),
    ('courier.headinajar.seated_corpse', 'Delivered to seat %s: one body, deceased, a little damp. Use a %s on it to get back in.',
     'Entregue no assento %s: um corpo, falecido, meio úmido. Use um %s nele para voltar.'),
    ('courier.headinajar.no_seat', 'No free seat aboard. The Courier will deliver once you land.',
     'Lotação esgotada a bordo. O Entregador entrega quando você pousar; ele não faz baldeação.'),
    # 3.18 Head in the Clouds
    ('memo.headinajar.cloud_cover', 'Staff are reminded that the link is measured in a straight line, and up is a direction.',
     'Lembramos que a distância da conexão é medida em linha reta, e para cima também conta. O céu não é o limite. É a distância.'),
    (A + 'head_in_the_clouds.title', 'Head in the Clouds', 'Cabeça nas Nuvens'),
    (A + 'head_in_the_clouds.description', 'Fly linked through the clouds with your head far below, the link above 50%%',
     'Voe vinculado pelas nuvens com a cabeça lá embaixo, o link acima de 50%%'),
    (A + 'headless_aviator.title', 'Headless Aviator', 'Aviador Sem Cabeça'),
    (A + 'headless_aviator.description', 'Ride a happy ghast into the clouds while linked',
     'Com o corpo conectado, suba às nuvens num ghast feliz'),
    # 3.19 the Flight Deck
    (M + 'flight_deck.landed', 'Kites are reminded to land on the ghast, not in it.',
     'Lembramos às Pipas que se pousa no ghast, e não dentro dele.'),
    (A + 'flight_deck.title', 'Flight Deck', 'Porta-Ghasts'),
    (A + 'flight_deck.description', 'Land a Kite on a happy ghast and take off from it again',
     'Pouse uma Pipa num ghast feliz e decole dele de novo'),
    # 3.20 the Executive's Entourage
    (M + 'entourage.tied', 'The Executive does not carry things. It has things carried. (%s of %s)',
     'O Executivo não carrega nada. Ele manda carregar. (%s de %s)'),
    (M + 'entourage.lost', 'Your entourage has lost you. It will float about where it is.',
     'Sua comitiva perdeu você de vista. Vai ficar boiando por aí.'),
    (R + 'entourage.only_executive', 'Only the Executive keeps an entourage. Everyone else has colleagues.',
     'Só o Executivo tem comitiva. Os outros têm colegas.'),
    (R + 'entourage.full', 'Four is an entourage. Five is a parade.',
     'Quatro é comitiva. Cinco já é desfile.'),
    (A + 'entourage.title', 'Entourage', 'Comitiva'),
    (A + 'entourage.description', "Play the Executive's premium jingle with four happy ghasts on its leads",
     'Toque o jingle premium do Executivo com quatro ghasts felizes nas guias dele'),
    # 3.21 the Jar Barge
    (M + 'barge.lifted', 'Air freight for heads. Please keep your lid inside the boat.',
     'Frete aéreo para cabeças. Mantenha a tampa dentro do barco.'),
    (A + 'cargo_class.title', 'Cargo Class', 'Classe Carga'),
    (A + 'cargo_class.description', "Fly 100 blocks as a jar in a boat on a happy ghast's lead",
     'Voe 100 blocos como pote num barco preso à guia de um ghast feliz'),
]
TIER3_ARGS = {M + 'entourage.tied': lambda i: [['4', '4']]}


def _tier3(EN, PT, write, shaped):
    # works for any flier, with or without the supplier
    advancement(EN, write, 'head_in_the_clouds', 'headinajar:separated', 'headinajar:relay_goggles')
    _supplied_advancement(EN, write, 'headless_aviator', 'headinajar:headless_horseman', 'minecraft:white_harness', hidden=True)
    _supplied_advancement(EN, write, 'flight_deck', 'headinajar:frequent_flyer', 'headinajar:kite_frame')
    _supplied_advancement(EN, write, 'entourage', 'headinajar:boarded', 'headinajar:executive_frame', hidden=True)
    _supplied_advancement(EN, write, 'cargo_class', 'headinajar:commuter', 'minecraft:oak_boat', hidden=True)


# ---------------------------------------------------------------------------------------------------------------
# PAPER: the chapter's paperwork (Idea Book 3, the end of Chapter 3; skies 40). None of it shows without the supplier:
# the Board tables the two motions only while the happy ghast exists (CerebralArrayBlockEntity.ghastsOnFile), the
# Treadmill's line answers only a happy ghast, and the handbook's pages carry Patchouli's flag for the supplier's mod.
PAPER_LINES = [
    ('array.headinajar.motion.airship', 'a company airship', 'um dirigível da empresa'),
    ('array.headinajar.motion.window_seat', 'a window seat for every jar', 'um lugar na janelinha para cada pote'),
    (R + 'treadmill.happy_ghast', 'Happy ghasts do not do cardio either. They are already happy.',
     'Ghast Feliz também não faz cardio. Já veio feliz de fábrica.'),
]
PAPER_ARGS = {R + 'treadmill.happy_ghast': lambda i: [[('Happy Ghast', 'Ghast Feliz')[i]]]}
# The supplier's mod, as Patchouli names it in a flag: the pages exist only where it is loaded.
SUPPLIER_FLAG = 'mod:vanillabackport'
INCIDENT_0721 = ('incident', ('Incident 0721: Jar left on a ghast', 'Incidente 0721: Pote no ghast'),
                 'A jar was left on the roof of a ghast overnight. The ghast did not move. Neither did the jar. Both '
                 'report this as a good night. No action required.',
                 'Um pote foi esquecido no teto de um ghast durante a noite. O ghast não se mexeu. Nem o pote. Os dois '
                 'relatam uma ótima noite. Nenhuma providência.')
FLIGHT_PLAN = {
    'cat': 'staffing', 'id': 'flight_plan', 'sort': 3, 'icon': 'minecraft:map', 'flag': SUPPLIER_FLAG,
    'en': 'Form 7-A: The Flight Plan', 'pt': 'Formulário 7-A: Plano de Voo',
    'pages': [
        ('form', ('Form 7-A: The Flight Plan', 'Formulário 7-A: Plano de Voo'),
         '$(l)Fittings:$() one harness, any colour. No harness, no seat.$(br)'
         '$(l)Seats:$() four. The first steers. A jar may take it; a jar has no hands to wave a licence about, so none '
         'is asked for.$(br)'
         '$(l)Emergency Descent Policy:$() there is none. To go down, look down. To get off, $(k:key.sneak); you are '
         'set down on the roof.',
         '$(l)Acessórios:$() um arreio, de qualquer cor. Sem arreio, sem assento.$(br)'
         '$(l)Assentos:$() quatro. Quem senta na frente pilota. Um pote pode; pote não tem mãos para mostrar carteira, '
         'então ninguém pede.$(br)'
         '$(l)Política de Descida de Emergência:$() não há. Para descer, olhe para baixo. Para sair, $(k:key.sneak); '
         'você é deixado no teto.'),
        ('form', ('Form 7-A (2)', 'Formulário 7-A (2)'),
         '$(l)Altitude:$() the clouds (192 up) are a meeting room. A happy ghast heals faster there, and in rain or '
         'snow.$(br)'
         '$(l)Snowballs:$() a pilot holding one is followed by every happy ghast within 16 blocks. Please do not wave it '
         'about in the car park.',
         '$(l)Altitude:$() as nuvens (a 192) são uma sala de reunião. Um ghast feliz se cura mais rápido lá, e na chuva '
         'ou na neve.$(br)'
         '$(l)Bolas de neve:$() um piloto segurando uma é seguido por todo ghast feliz num raio de 16 blocos. Favor não '
         'abanar no estacionamento.'),
        INCIDENT_0721,
    ],
    'note': ('Happiness is a job title.', 'Felicidade é um cargo.')}


def _paper(EN, PT, write, shaped):
    import gen_p27_handbook_b as hb
    # the Treadmill: a happy ghast gets its own line (it was the ghast's; vanilla's ghast keeps "Ghasts do not do cardio.")
    tread = 'data/headinajar/data_maps/entity_type/treadmill.json'
    table = json.load(open(os.path.join(RES, tread), encoding='utf-8'))
    row = table['values'].get('minecraft:happy_ghast')
    assert row is not None and row.get('refuse') in ('ghast', 'happy_ghast'), row
    row['refuse'] = 'happy_ghast'
    write(tread, table)
    # the handbook: Form 7-A after Riding a Host, with its own incident report (0721), behind the supplier's flag (HR's
    # Incident Reports entry stays as it is, so a game without the supplier reads exactly what it read before)
    if not any((e['cat'], e['id']) == ('staffing', 'flight_plan') for e in hb.ENTRIES):
        hb.ENTRIES.append(FLIGHT_PLAN)


# ---------------------------------------------------------------------------------------------------------------
# PLACARD: the new placard notices. The placard's own notice property (0..20) is full, and widening it moves every block
# state id after it, so a newer game would draw the wrong blocks on an older server. From here the notices are a second
# block, headinajar:safety_placard_addendum (SafetyPlacardAddendumBlock), whose property is the notice's own number,
# 21..52; the placard's blockstate and models are left exactly as gen_p39 writes them.
PLACARD_LINES = [
    # 21-23 in the cycle always (they need no supplier); each has a picture (art/machines/safety_placard/placard_text.py)
    ('placard.headinajar.21', 'BRUSH, DO NOT BREAK', 'PINCELE, NÃO QUEBRE'),
    ('placard.headinajar.22', 'MIND THE TENTACLES', 'CUIDADO: TENTÁCULOS'),
    ('placard.headinajar.23', 'THE GHAST IS HAPPY. BE LIKE THE GHAST', 'SEJA FELIZ COMO O GHAST FELIZ'),
    # 24-26 the induction placard (1.2, S96), three boards (one would not hold it), in the cycle only while a new arrival
    # is registered (SafetyPlacardBlock.INDUCTION)
    ('placard.headinajar.24', 'NEW STARTERS: DO NOT STARE AT THE NIGHT AUDITOR', 'NOVATOS: NÃO ENCAREM O AUDITOR NOTURNO'),
    ('placard.headinajar.25', 'NEW STARTERS: DO NOT FEED THE DEMOLITION CUBE', 'NOVATOS: NÃO ALIMENTEM O CUBO DE DEMOLIÇÃO'),
    ('placard.headinajar.26', 'DO NOT STAND ON THE CHIEF HAPPINESS OFFICER', 'NÃO PISE NO DIRETOR DE FELICIDADE'),
]
PLACARD_ARGS = {}
# The addendum's notices (its property's range) and the ones shipped so far.
ADDENDUM = range(21, 53)
ADDENDUM_SHIPPED = [21, 22, 23, 24, 25, 26]


def _merge_values(write, tag, values):
    path = os.path.join(RES, tag)
    have = json.load(open(path, encoding='utf-8'))['values']
    write(tag, {'values': have + [v for v in values if v not in have]})


def _placard(EN, PT, write, shaped):
    import gen_p25_machines5 as M
    import gen_p27_handbook_b as hb
    K = M.K
    model = K._load('safety_placard')
    sheet = K._sheet_uv(model)
    els = []
    for e in K._cubes(model, K._find(model, 'static')):
        def uv(face, data, e=e):
            if e['name'] == 'board' and face == 'north':
                return '#notice', [0, 0, 16, 16]
            return sheet(face, data)
        els.append(K._element(model, e, uv))
    variants = {}
    for n in ADDENDUM:
        shown = n if n in ADDENDUM_SHIPPED else 0       # an unshipped notice (only by command) shows notice 0
        if n in ADDENDUM_SHIPPED:
            write(f'assets/headinajar/models/block/safety_placard_{n}.json',
                  K._model('safety_placard', els, dict(K._sheet('safety_placard'), notice=f'headinajar:block/placard/notice_{n}')))
        for d, y in M.PLACARD_TURN.items():
            variants[f'facing={d},notice={n}'] = dict({'model': f'headinajar:block/safety_placard_{shown}'}, **({'y': y} if y else {}))
    write('assets/headinajar/blockstates/safety_placard_addendum.json', {'variants': variants})
    # it drops the Safety Placard, is mined and pressed as one
    write('data/headinajar/loot_table/blocks/safety_placard_addendum.json', {
        'type': 'minecraft:block', 'pools': [{'rolls': 1, 'entries': [{'type': 'minecraft:item', 'name': 'headinajar:safety_placard'}],
                                             'conditions': [{'condition': 'minecraft:survives_explosion'}]}]})
    _merge_values(write, 'data/minecraft/tags/block/mineable/pickaxe.json', ['headinajar:safety_placard_addendum'])
    _merge_values(write, 'data/headinajar/tags/block/head_operable.json', ['headinajar:safety_placard_addendum'])
    # every notice drawn again from the language lines (the earlier ones come out the same)
    M.notices(EN, PT, write)
    hb.JEI_INFO['headinajar:safety_placard'] = (
        'Hangs on a wall. Use it to change the notice: there are twenty-four, and three more for new starters while the '
        'company has new arrivals on file.',
        'Fica pendurada na parede. Use para trocar o aviso: são vinte e quatro, e mais três para os novatos enquanto a '
        'empresa tiver recém-chegados no cadastro.')


# ---------------------------------------------------------------------------------------------------------------
# LOOKS: the company ghast's looks and the jars' (the creative pass).
LOOKS_LINES = []
LOOKS_ARGS = {}
# The company ghast's looks (art/entity/ghast_looks/, each model from its *_geo.py, every sheet from
# paint_ghast_looks.py): their GeckoLib geometry, drawn by GhastLooks on the happy ghast's renderer. Code moves them
# (the shades' drop, the tie's and the net's swing, the strap's click), so they have no clips. Their sheets are painted, never
# written here.
GHAST_LOOKS = ('hivis_band', 'ghast_shades', 'ghast_tie', 'cargo_net', 'jar_booster')


def _looks(EN, PT, write, shaped):
    import json as _json
    import gen_p17_mecha as mecha
    for name in GHAST_LOOKS:
        with open(os.path.join(ROOT, 'art', 'entity', 'ghast_looks', name + '.bbmodel'), encoding='utf-8') as f:
            g = mecha.geo(_json.load(f), name)
        desc = g['minecraft:geometry'][0]['description']
        desc['visible_bounds_width'], desc['visible_bounds_height'], desc['visible_bounds_offset'] = 5, 6, [0, 1, 0]
        write(f'assets/headinajar/geo/entity/ghast/{name}.geo.json', g)


# JARS (jc, inside LOOKS): the jars and the Cradle. Stage by Stage, the Cure, the Warm Glass and Visitor Hours are drawn
# by the client from synced state and memos, with no lines of their own; Labelled Tears is an item model override.
JARS_LINES = []
JARS_ARGS = {}


def _jars(EN, PT, write, shaped):
    # Labelled Tears (works without the supplier): a Ghast Tear carrying its donor (the tears' `headinajar:tear_donor`
    # component) wears a paper tag on a string. The item property `headinajar:donor` (client/jars/JarsClient) is 1
    # then; the tear stays vanilla's own sprite (layer0 by name, so a resource pack's tear shows through), the tag and
    # its string a second layer (art/textures/item/ghast_tear_tag.txt).
    write('assets/minecraft/models/item/ghast_tear.json', {
        'parent': 'minecraft:item/generated',
        'textures': {'layer0': 'minecraft:item/ghast_tear'},
        'overrides': [{'predicate': {'headinajar:donor': 1}, 'model': 'headinajar:item/ghast_tear_labelled'}]})
    write('assets/headinajar/models/item/ghast_tear_labelled.json', {
        'parent': 'minecraft:item/generated',
        'textures': {'layer0': 'minecraft:item/ghast_tear', 'layer1': 'headinajar:item/ghast_tear_tag'}})


LOOKS_LINES += JARS_LINES


# ---------------------------------------------------------------------------------------------------------------
SECTIONS = [
    (RIDE_LINES, RIDE_ARGS, _ride),
    (FREIGHT_LINES, FREIGHT_ARGS, _freight),
    (CHO_LINES, CHO_ARGS, _cho),
    (TEARS_LINES, TEARS_ARGS, _tears),
    (GRAD_LINES, GRAD_ARGS, _grad),
    (CLOUD_LINES, CLOUD_ARGS, _cloud),
    (TIER3_LINES, TIER3_ARGS, _tier3),
    (PAPER_LINES, PAPER_ARGS, _paper),
    (PLACARD_LINES, PLACARD_ARGS, _placard),
    (LOOKS_LINES, LOOKS_ARGS, _looks),
    ([], JARS_ARGS, _jars),
]


def run(EN, PT, write, shaped):
    from gen_p43_moments import OURS
    lines = [line for section, _args, _fn in SECTIONS for line in section]
    keys = [k for k, _e, _p in lines]
    assert len(keys) == len(set(keys)), sorted(k for k in keys if keys.count(k) > 1)
    taken = [key for key in keys if key in EN]
    assert not taken, f'already in the language files: {taken}'
    for key, en, pt in lines:
        EN[key], PT[key] = en, pt
    OURS.update(keys)
    for _section, _args, fn in SECTIONS:
        fn(EN, PT, write, shaped)
    import gen_p39_dna as D
    saved = D.ACTION_BAR_ARGS
    args = {}
    for _section, a, _fn in SECTIONS:
        args.update(a)
    D.ACTION_BAR_ARGS = args
    try:
        D._check_action_bar(EN, PT, keys)
    finally:
        D.ACTION_BAR_ARGS = saved
