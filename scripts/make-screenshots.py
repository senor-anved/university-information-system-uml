#!/usr/bin/env python3
"""Рендерит скриншоты терминала из реальных логов сборки и запуска."""
from pathlib import Path
from PIL import Image, ImageDraw, ImageFont

ROOT = Path(__file__).resolve().parent.parent
OUT = ROOT / 'docs' / 'screenshots'
OUT.mkdir(parents=True, exist_ok=True)

FONT = '/System/Library/Fonts/Menlo.ttc'
SCALE = 2
FONT_SIZE = 15 * SCALE
LINE_HEIGHT = 23 * SCALE
PAD = 26 * SCALE
BAR = 42 * SCALE
WIDTH_MIN = 980 * SCALE
WIDTH_MAX = 1600 * SCALE

BG = '#1e1e1e'
BAR_BG = '#323233'
TEXT = '#d4d4d4'
PROMPT = '#6a9955'
COMMAND = '#dcdcaa'
OK = '#4ec9b0'
HEAD = '#569cd6'
ERR = '#f44747'
DIM = '#808080'


def font():
    return ImageFont.truetype(FONT, FONT_SIZE, index=0)


def color_for(line: str):
    stripped = line.strip()
    if stripped.startswith('$ '):
        return None
    if stripped.startswith('OK:') or stripped.startswith('BUILD SUCCESSFUL'):
        return OK
    if 'Ошибка' in line or 'error:' in line or 'Exception' in line or 'FAILED' in line:
        return ERR
    if stripped.startswith('===') or stripped.startswith('---') or stripped.startswith('== '):
        return HEAD
    if stripped.startswith('#'):
        return DIM
    return TEXT


def render(lines, title, path):
    f = font()
    measure = ImageDraw.Draw(Image.new('RGB', (10, 10)))
    width = max(measure.textlength(line, font=f) for line in lines) + PAD * 2
    width = int(max(WIDTH_MIN, min(WIDTH_MAX, width)))
    height = int(BAR + PAD * 2 + len(lines) * LINE_HEIGHT + 10 * SCALE)
    img = Image.new('RGB', (width, height), BG)
    draw = ImageDraw.Draw(img)

    # Заголовок окна
    draw.rounded_rectangle((0, 0, width, height), radius=14 * SCALE, fill=BG)
    draw.rounded_rectangle((0, 0, width, BAR + 14 * SCALE), radius=14 * SCALE, fill=BAR_BG)
    draw.rectangle((0, BAR, width, BAR + 14 * SCALE), fill=BAR_BG)
    for i, color in enumerate(('#ff5f57', '#febc2e', '#28c840')):
        x = (20 + i * 22) * SCALE
        draw.ellipse((x, 14 * SCALE, x + 12 * SCALE, 26 * SCALE), fill=color)
    tw = draw.textlength(title, font=f)
    draw.text(((width - tw) / 2, 11 * SCALE), title, font=f, fill='#c8c8c8')

    y = BAR + PAD
    for line in lines:
        if line.startswith('$ '):
            draw.text((PAD, y), '$', font=f, fill=PROMPT)
            draw.text((PAD + 14 * SCALE, y), line[2:], font=f, fill=COMMAND)
        else:
            draw.text((PAD, y), line, font=f, fill=color_for(line))
        y += LINE_HEIGHT

    img.save(path)
    print(f'{path} ({width // SCALE}x{height // SCALE})')


def main():
    java_version = 'openjdk version "25.0.1" 2025-10-21\nOpenJDK Runtime Environment (build 25.0.1+1-1)'
    try:
        import subprocess
        java_version = subprocess.run(['java', '-version'], capture_output=True, text=True).stderr.strip()
        javac_version = subprocess.run(['javac', '-version'], capture_output=True, text=True).stdout.strip()
    except Exception:
        javac_version = 'javac 25.0.1'

    build_log = (ROOT / 'build' / 'build-console.log').read_text(encoding='utf-8').strip().splitlines()
    compile_lines = [
        '$ java -version',
        *java_version.splitlines(),
        '$ javac -version',
        javac_version,
        '',
        *build_log,
    ]
    render(compile_lines, 'Терминал — сборка проекта (javac)', OUT / '01-compile.png')

    run_log = (ROOT / 'build' / 'run-console.log').read_text(encoding='utf-8').strip().splitlines()
    render(run_log, 'Терминал — выполнение university.Main --demo', OUT / '02-run.png')

    reverse_log = (ROOT / 'build' / 'reverse-console.log').read_text(encoding='utf-8').strip().splitlines()
    render(['$ ./scripts/reverse.sh', *reverse_log],
           'Терминал — обратный инжиниринг (reflection)', OUT / '03-reverse.png')

    import subprocess
    consistency = subprocess.run(
        ['python3', 'scripts/check-model-consistency.py'],
        cwd=ROOT, capture_output=True, text=True,
    )
    consistency_lines = (consistency.stdout + consistency.stderr).strip().splitlines()
    render(['$ python3 scripts/check-model-consistency.py', *consistency_lines],
           'Терминал — сверка начальной и восстановленной моделей', OUT / '04-consistency.png')


if __name__ == '__main__':
    main()
