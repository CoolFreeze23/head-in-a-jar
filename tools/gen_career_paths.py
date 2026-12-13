"""Optional projects after the first operation and the Board's longer lunch."""


def run(EN, PT, write):
    for key, en, pt in (
        ('refusal.headinajar.jar.arm_empty',
         'Arm out of charge. Open the jar menu (%s) and feed it redstone.',
         'Braço sem carga. Abra o menu do pote (%s) e coloque redstone.'),
        ('memo.headinajar.next_jobs', 'Optional overtime. %s', 'Hora extra facultativa. %s'),
        ('memo.headinajar.job.hire',
         'Hire an adult pig with a %s.',
         'Contrate um porco adulto com um %s.'),
        ('memo.headinajar.job.sample',
         'Use a %s on a cow, then spin the sample in a %s.',
         'Use uma %s numa vaca e leve a amostra à %s.'),
        ('memo.headinajar.job.gantry',
         'Open or place an %s to unlock frames.',
         'Abra ou coloque um %s para liberar as estruturas de mecha.'),
        ('memo.headinajar.sealed_files',
         'Three samples match the sealed files. The giant, the illusioner and the zombie horse were here. HR has sealed the files again.',
         'Três amostras conferem com as fichas sigilosas. O gigante, o ilusionista e o cavalo-zumbi estiveram aqui. O RH lacrou as fichas de novo.'),
        ('array.headinajar.minutes.dental',
         'First claim approved. Please bring your own teeth.',
         'Primeiro pedido aprovado. Traga os próprios dentes.'),
        ('array.headinajar.minutes.gardens',
         'The garden is dedicated to No. 0000. Digging is permitted.',
         'O jardim é dedicado ao Nº 0000. Pode cavar.'),
        ('array.headinajar.minutes.heritage',
         'The moss is now older than the company, effective immediately.',
         'A partir de agora, o musgo é mais antigo que a empresa.'),
        ('array.headinajar.lunch',
         'With %s or more heads, this Board saves 1 mB of broth per second for %s seconds. Please chew slowly.',
         'Com pelo menos %s cabeças, este Conselho economiza 1 mB de caldo por segundo durante %s segundos. Mastiguem devagar.'),
    ):
        EN[key], PT[key] = en, pt
