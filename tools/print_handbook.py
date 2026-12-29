"""Build the vanilla written handbook from the two curated Patchouli editions.

Run python tools/print_handbook.py --check to compare the current recipe and translations.
A printed item stores its own navigation, translated arguments and page order. Keep
written.* and written2.* intact for books that players already own.
"""
import argparse
import json
import re
from collections import Counter
from pathlib import Path

RES = Path(__file__).resolve().parents[1] / 'src/main/resources'
ASSETS = RES / 'assets/headinajar'
BOOK = ASSETS / 'patchouli_books/handbook'
RECIPE = 'data/headinajar/recipe/handbook_copy_written.json'
LANGS = ('en_us', 'pt_br')
PREFIX = 'book.headinajar.print.'
# BookViewScreen is 114 x 128 px with 9 px lines. Keep a little horizontal
# margin. Widths include the space after each glyph in the default bitmap font.
WIDTH = 110
ROWS = 14
NARROW = {ch: count for count, chars in (
    (2, "!',.:;i·|"), (3, 'lí•'), (4, ' "()I[]t{}Í'), (5, 'fk<>º'),
    (7, '@~–◀'), (8, '→½¾')
) for ch in chars}
# Vanilla item labels used by the short written ingredient lists. Use a water
# bottle for the component-filtered potion recipe, not a generic potion.
MATERIALS = {
    'cauldron': ('Cauldron', 'Caldeirão'),
    'copper_ingot': ('Copper Ingot', 'Lingote de Cobre'),
    'diamond': ('Diamond', 'Diamante'),
    'glass': ('Glass', 'Vidro'),
    'glass_pane': ('Glass Pane', 'Vidraça'),
    'iron_ingot': ('Iron Ingot', 'Lingote de Ferro'),
    'kelp': ('Kelp', 'Alga'),
    'leather': ('Leather', 'Couro'),
    'lever': ('Lever', 'Alavanca'),
    'redstone': ('Redstone Dust', 'Pó de Redstone'),
    'redstone_block': ('Block of Redstone', 'Bloco de Redstone'),
    'rotten_flesh': ('Rotten Flesh', 'Carne Podre'),
    'slime_ball': ('Slimeball', 'Bola de Slime'),
    'string': ('String', 'Linha'),
    'sugar': ('Sugar', 'Açúcar'),
    'water_bottle': ('Water Bottle', 'Frasco de Água'),
    'white_wool': ('White Wool', 'Lã Branca'),
}
TOKEN = re.compile(r'\$\(k:([a-z0-9_.]+)\)|\$\(l:headinajar:([^)]*)\)(.*?)\$\(/l\)')
LINK = {'color': 'dark_blue', 'underlined': True}


def read(path):
    return json.loads(path.read_bytes())


def width(text, bold=False):
    return sum(NARROW.get(c, 6) + int(bold) for c in text)


def rows(text, bold=False):
    total = 0
    for paragraph in text.split('\n'):
        total += 1
        used = 0
        for token in re.findall(r'\S+ *', paragraph):
            if used and used + width(token.rstrip(), bold) > WIDTH:
                total += 1
                used = 0
            for char in token:
                advance = width(char, bold)
                if char != ' ' and used + advance > WIDTH:
                    total += 1
                    used = 0
                used += advance
    return total


def tagless(text):
    text = text.replace('$(br2)', '\n\n').replace('$(br)', '\n').replace('$(li)', '\n• ')
    text = re.sub(r'\$\((?:l|o|n|item|thing|[0-9a-f]|#[0-9a-fA-F]{6})?\)', '', text)
    if '$(' in text:
        raise ValueError('Unsupported book code in ' + text)
    # Patchouli uses double percent. Vanilla translations need exactly two as well.
    return re.sub(r'(?<!%)%(?!%|\d+\$s)', '%%', text).strip()


# Keep recipe alternatives visible in the short grid legend as well as in vanilla's recipe book.
TAGS = {
    'minecraft:coals': ('Coal or charcoal', 'Carvão mineral ou vegetal'),
    'headinajar:jar_seals': ('Slimeball or honeycomb', 'Bola de slime ou favo de mel'),
    'headinajar:saline_plants': ('Kelp or seagrass', 'Alga ou erva marinha'),
    'headinajar:pile_cores': ('Any Pile fuel', 'Combustível da pilha'),
}


def ingredient_id(ing):
    return '#' + ing['tag'] if 'tag' in ing else ing['item']


def item_name(name, table, language):
    if name.startswith('#'):
        return TAGS[name[1:]][language]
    namespace, item = name.split(':')
    if namespace == 'minecraft':
        return MATERIALS[item][language]
    for kind in ('item', 'block'):
        key = f'{kind}.{namespace}.{item}'
        if key in table:
            return table[key]
    raise KeyError(name)


def ingredients(recipe):
    if 'pattern' in recipe:
        inputs = [recipe['key'][char] for row in recipe['pattern'] for char in row if char != ' ']
    else:
        inputs = recipe.get('ingredients', [recipe.get('ingredient')])
    result = Counter()
    for ing in inputs:
        if ing.get('components', {}).get('minecraft:potion_contents', {}).get('potion') == 'minecraft:water':
            result['minecraft:water_bottle'] += 1
        else:
            result[ingredient_id(ing)] += 1
    return result


def ingredient_list(recipe, table, language):
    """Encode the actual grid row by row, keeping empty slots and counts."""
    counts = ingredients(recipe)
    lines = []
    if 'pattern' in recipe:
        labels = {item: chr(65 + i) for i, item in enumerate(counts)}
        slots = {key: labels[ingredient_id(ing)] for key, ing in recipe['key'].items()}
        slots[' '] = '-'
        lines.append(' / '.join(''.join(slots[ch] for ch in row) for row in recipe['pattern']))
        for key, count in counts.items():
            qty = f'{count}× ' if count > 1 else ''
            lines.append(f'{labels[key]}  {qty}{item_name(key, table, language)}')
    else:
        for key, count in counts.items():
            lines.append(f'{count} × {item_name(key, table, language)}')
    return '\n'.join(lines)


def catalog():
    """Pair matching pages, omitting locked records and conditional integrations."""
    paths = [BOOK / loc for loc in LANGS]
    cats = {}
    for file in sorted((paths[0] / 'categories').glob('*.json')):
        cats[file.stem] = [read(path / 'categories' / file.name) for path in paths]
    entries = []
    for file in sorted((paths[0] / 'entries').glob('*/*.json')):
        ident = file.relative_to(paths[0] / 'entries').with_suffix('').as_posix()
        pair = [read(path / 'entries' / (ident + '.json')) for path in paths]
        left, right = pair
        for field in ('category', 'sortnum', 'flag'):
            if left.get(field) != right.get(field):
                raise ValueError(f'{ident} mismatched {field}')
        if left.get('flag'):
            continue
        if len(left['pages']) != len(right['pages']):
            raise ValueError(f'{ident} needs the same number of English and Portuguese pages')
        cat = left['category'].split(':')[1]
        entries.append((cats[cat][0]['sortnum'], left['sortnum'], ident, cat, pair))
    records = []
    for _, _, ident, cat, pair in sorted(entries):
        for index, pages in enumerate(zip(*(entry['pages'] for entry in pair)), 1):
            for field in ('type', 'item', 'recipe', 'advancement'):
                if pages[0].get(field) != pages[1].get(field):
                    raise ValueError(f'{ident} page {index} mismatched {field}')
            if pages[0].get('advancement'):
                continue
            records.append((ident, cat, index, [d['name'] for d in pair], pages))
    return cats, records


def jump(page):
    return {'action': 'change_page', 'value': str(page)}


def print_handbook(EN, PT, write):
    """Update both translation tables and emit the written edition's recipe."""
    tables = (EN, PT)
    for table, landing in zip(tables, (
        'Start with Orientation. Already in a jar? See Getting Home. Your head is still on the payroll.',
        'Comece pela Integração. Já está num pote? Consulte De Volta para Casa. A cabeça continua na folha de pagamento.'
    )):
        table['book.headinajar.handbook.landing'] = landing
        for key in list(table):
            if key.startswith(PREFIX):
                del table[key]

    def translated(key, pair, **style):
        key = PREFIX + key
        for table, value in zip(tables, pair):
            if key in table and table[key] != value:
                raise ValueError(f'Conflicting wording for {key}')
            table[key] = value
        return dict(translate=key, **style)

    def body(pair, path):
        """Keep live key labels and map Patchouli links to book page clicks."""
        args = []
        # Reserve an argument per occurrence. Two links may lead to the same
        # entry but use different labels, and translations can change their order.
        def english(match):
            key, link, label = match.groups()
            if key:
                args.append({'keybind': key})
            else:
                args.append({'link': link, 'labels': [tagless(label)]})
            return f'%{len(args)}$s'

        en, pt = pair
        first = tagless(TOKEN.sub(english, en))
        remaining = dict(enumerate(args, start=1))

        def portuguese(match):
            key, link, label = match.groups()
            kind, target = ('keybind', key) if key else ('link', link)
            index = next((i for i, arg in remaining.items() if arg.get(kind) == target), None)
            if index is None:
                raise ValueError(f'{path} unmatched argument {target}')
            arg = remaining.pop(index)
            if link:
                arg['labels'].append(tagless(label))
            return f'%{index}$s'

        second = tagless(TOKEN.sub(portuguese, pt))
        if remaining:
            raise ValueError(f'{path} missing key or link')
        result = translated(path, (first, second))
        if args:
            result['with'] = []
            for j, arg in enumerate(args, 1):
                if 'link' in arg:
                    arg = translated(f'{path}.link{j}', arg['labels'], clickEvent=jump(arg['link']), **LINK)
                result['with'].append(arg)
        return result

    def rendered(comp, i):
        if isinstance(comp, str):
            return comp
        if 'keybind' in comp:
            # Allow a long assignment for mod keys. For common controls use
            # 1.21.1's default English and Brazilian Portuguese bindings.
            return {
                'key.attack': ('Left Button', 'Botão esq.'),
                'key.use': ('Right Button', 'Botão direito'),
                'key.jump': ('Space', 'Espaço'),
                'key.sneak': ('Left Shift', 'Shift esq.'),
            }.get(comp['keybind'], ('Keypad Enter', 'Numérico Enter'))[i]
        raw = tables[i][comp['translate']]
        for j, arg in enumerate(comp.get('with', ()), 1):
            raw = raw.replace(f'%{j}$s', rendered(arg, i))
        return raw.replace('%%', '%')

    def heights(parts):
        return [rows(''.join(rendered(c, i) for c in parts)) for i in (0, 1)]

    cats, records = catalog()
    # One top-level translatable component on page 1. The chapter index must
    # remain page 2 so returning there never depends on article count.
    cover = translated('title', (
        'Employee Handbook\nNoggin & Sons\n\nFirst day? Start with Orientation.\n\nClick a chapter on page 2. Click a heading to return.\n\nCrafting grids\n/ starts a new row\n- leaves a slot free',
        'Manual do Funcionário\nNoggin & Sons\n\nComece pela Integração.\n\nClique num capítulo na pág. 2. Clique num título para voltar.\n\nNa bancada\n/ muda de linha\n- deixa um espaço'
    ))
    index = [translated('contents', ('Contents', 'Índice'), bold=True), '\n\n']
    pages = [[cover], index]
    starts, chapters = {}, {}
    for ident, cat, num, names, pair in records:
        starts.setdefault(ident, len(pages) + 1)
        chapters.setdefault(cat, len(pages) + 1)
        path = ident.replace('/', '.') + '.' + str(num)
        recipe = None
        item = pair[0].get('item')
        if 'recipe' in pair[0]:
            rid = pair[0]['recipe'].split(':')[1]
            recipe = read(RES / 'data/headinajar/recipe' / (rid + '.json'))
            item = recipe['result']['id']
        titles = list(names)
        for i, page in enumerate(pair):
            if page.get('title'):
                titles[i] = page['title']
            elif item and (num > 1 or recipe):
                titles[i] = item_name(item, tables[i], i)
        heading_key = ident.replace('/', '.') + '.title' if titles == names else path + '.title'
        heading = translated(heading_key, titles, color='dark_blue', clickEvent=jump(2))
        if all(width(s, True) <= WIDTH for s in titles):
            heading['bold'] = True
        header = [heading, '\n']
        components = []
        if recipe:
            words = [ingredient_list(recipe, table, i) for i, table in enumerate(tables)]
            components = [translated(path + '.recipe', words, color='dark_green'), '\n\n']
        main = body([page['text'] for page in pair], path)
        page = header + components + [main]
        if max(heights(page)) > ROWS and components:
            components[-1] = '\n'
            page = header + components + [main]
        if max(heights(page)) > ROWS and components:
            pages.append(header + components[:1])
            page = header + [main]
        if max(heights(page)) > ROWS and not any('title' in p for p in pair) and num > 1 and not item:
            page = [main]
        if max(heights(page)) > ROWS:
            raise ValueError(f'Page overflow {path} {heights(page)}')
        pages.append(page)

    if chapters.keys() != cats.keys():
        raise ValueError(f'Missing written chapters {cats.keys() - chapters.keys()}')
    for cat, number in chapters.items():
        names = [d['name'] for d in cats[cat]]
        index.extend([translated('category.' + cat, names, clickEvent=jump(number), **LINK), '\n'])
    index.pop()

    def resolve(c):
        if not isinstance(c, dict):
            return
        if 'clickEvent' in c:
            value = c['clickEvent']['value']
            if not value.isdecimal():
                c['clickEvent'] = jump(starts[value])
        for arg in c.get('with', []):
            resolve(arg)

    strings = []
    for number, page in enumerate(pages, 1):
        for c in page:
            resolve(c)
        if max(heights(page)) > ROWS:
            raise ValueError(f'Page {number} exceeds the written page height')
        page_json = json.dumps(page[0] if len(page) == 1 else [''] + page, ensure_ascii=False)
        if len(page_json) > 32767:
            raise ValueError(f'Page {number} exceeds the written component size')
        strings.append(page_json)

    if not 80 <= len(strings) <= 250 or len(chapters) < 9:
        raise ValueError(f'Handbook size outside game-test bounds, {len(strings)} pages, {len(chapters)} chapters')
    book = {'id': 'minecraft:written_book', 'count': 1, 'components': {
        'minecraft:written_book_content': {'title': 'Employee Handbook', 'author': 'Noggin & Sons', 'generation': 0,
                                           'pages': strings, 'resolved': True},
        'minecraft:custom_name': json.dumps({'translate': 'book.headinajar.handbook', 'italic': False})}}
    patchouli = {'type': 'neoforge:mod_loaded', 'modid': 'patchouli'}
    write(RECIPE, {
        'neoforge:conditions': [{'type': 'neoforge:not', 'value': patchouli}],
        'type': 'minecraft:crafting_shapeless', 'category': 'misc',
        'ingredients': [{'item': 'minecraft:book'}, {'item': 'headinajar:surgical_steel_blend'}], 'result': book})
    return len(pages)


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--check', action='store_true', help='Compare against the files in resources without writing')
    args = parser.parse_args()
    files = [ASSETS / 'lang' / (loc + '.json') for loc in LANGS]
    tables = [read(f) for f in files]

    def emit(path, data):
        if args.check:
            if read(path) != data:
                raise SystemExit(f'Outdated handbook data in {path}')
        else:
            with path.open('w', encoding='utf-8') as f:
                json.dump(data, f, ensure_ascii=False, indent=2)
                f.write('\n')

    count = print_handbook(*tables, lambda name, data: emit(RES / name, data))
    for path, data in zip(files, tables):
        emit(path, data)
    print(f'Written handbook, {count} pages in both languages')


if __name__ == '__main__':
    main()
