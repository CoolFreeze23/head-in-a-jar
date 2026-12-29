"""Check links, anchors and reachability in the player docs and credits."""
from pathlib import Path
import re
from urllib.parse import unquote, urlsplit

ROOT = Path(__file__).resolve().parents[1]
BOOK = ROOT / 'docs/handbook'
LINK = re.compile(r'\]\(([^)]+)\)|(?:src|href)="([^"]+)"')


def anchors(text):
    found = set()
    for title in re.findall(r'^#+ (.+)', text, re.M):
        slug = re.sub(r'[^\w -]', '', title.lower()).replace(' ', '-')
        candidate = slug
        number = 0
        while candidate in found:
            number += 1
            candidate = f'{slug}-{number}'
        found.add(candidate)
    return found | set(re.findall(r'<a (?:id|name)="([^"]+)"', text))


def main():
    roots = [ROOT / name for name in ('README.md', 'README.pt-BR.md')]
    pages = [*roots, ROOT / 'CHANGELOG.md', ROOT / 'tools/voice/README.md', ROOT / 'tools/snd/README.md', *sorted(BOOK.glob('*/*.md'))]
    docs = {p: p.read_text(encoding='utf-8') for p in pages}
    files = {p.resolve().relative_to(ROOT).as_posix() for p in docs}
    files.update(p.relative_to(ROOT).as_posix() for p in (ROOT / 'docs/images').rglob('*') if p.is_file())
    credits = ROOT / 'src/main/resources/META-INF/WORKSHOP-SOUNDS.txt'
    if credits.is_file():
        files.add(credits.relative_to(ROOT).as_posix())
    targets = {p: anchors(value) for p, value in docs.items()}
    errors, images, links = [], set(), 0
    graph = {p: set() for p in docs}
    for path, text in docs.items():
        here = path.relative_to(ROOT)
        nesting = 0
        for tag in re.findall(r'</?details>', text):
            nesting += 1 if tag == '<details>' else -1
            if nesting < 0:
                break
        if nesting:
            errors.append(f'{here} has unbalanced details')
        if path.parent.parent == BOOK and not path.name.startswith('release-'):
            sibling = 'pt-BR' if path.parent.name == 'en' else 'en'
            if BOOK / sibling / path.name not in docs:
                errors.append(f'{here} missing matching translation')
        for match in LINK.finditer(text):
            href = match[1] or match[2]
            ref = urlsplit(href)
            if ref.scheme or ref.netloc:
                continue
            links += 1
            dest = (path.parent / unquote(ref.path)).resolve() if ref.path else path
            if not dest.is_relative_to(ROOT) or dest.relative_to(ROOT).as_posix() not in files:
                errors.append(f'{here} missing destination {href}')
            elif ref.fragment and unquote(ref.fragment) not in targets.get(dest, set()):
                errors.append(f'{here} missing anchor {href}')
            elif dest in docs:
                graph[path].add(dest)
            elif dest.is_relative_to(ROOT / 'docs/images'):
                images.add(dest)
    # A handbook page can have valid links and still be unreachable from either README.
    seen = set(roots)
    todo = roots.copy()
    while todo:
        for target in graph[todo.pop()] - seen:
            seen.add(target)
            todo.append(target)
    errors.extend(f'No link to {p.relative_to(ROOT)}' for p in docs if p not in seen)
    if errors:
        raise SystemExit('\n'.join(errors))
    print(f'{len(docs)} Markdown files, {links} local links, {len(images)} distinct images. All accessible.')


if __name__ == '__main__':
    main()
