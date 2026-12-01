#!/usr/bin/env python3
"""Сверяет начальную диаграмму классов с диаграммой, восстановленной из кода.

Проверяет:
  * совпадение множества классов/enum;
  * совпадение ассоциаций, агрегаций, композиций и кратностей;
  * наличие всех атрибутов и бизнес-методов начальной модели в восстановленной.

Конструкторы и getters/setters, добавленные в реализации, считаются
допустимым расширением: они не меняют структуру модели.
"""
from __future__ import annotations

import re
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
INITIAL = ROOT / 'models' / 'class-diagram-initial.puml'
REVERSE = ROOT / 'models' / 'class-diagram.puml'

CLASS_RE = re.compile(r'^(?:abstract\s+)?class\s+(\w+)', re.MULTILINE)
ENUM_RE = re.compile(r'^enum\s+(\w+)', re.MULTILINE)
REL_RE = re.compile(
    r'^(\w+)\s+"([^"]*)"\s+(\*--|o--|--)\s+"([^"]*)"\s+(\w+)\s*:\s*(.+)$',
    re.MULTILINE,
)
MEMBER_RE = re.compile(r'^\s*([-+#~])\s+(.+)$', re.MULTILINE)


def classes(text: str) -> set[str]:
    return set(CLASS_RE.findall(text)) | set(ENUM_RE.findall(text))


def relations(text: str) -> set[tuple[str, str, str, str, str, str]]:
    result = set()
    for left, lm, symbol, rm, right, role in REL_RE.findall(text):
        result.add((left, lm, symbol, rm, right, role.strip()))
    return result


def members_by_class(text: str) -> dict[str, set[str]]:
    """Возвращает имена атрибутов и операций по классам."""
    result: dict[str, set[str]] = {}
    current = None
    for line in text.splitlines():
        m = re.match(r'^(?:abstract\s+)?class\s+(\w+)', line) or re.match(r'^enum\s+(\w+)', line)
        if m:
            current = m.group(1)
            result.setdefault(current, set())
            continue
        if line.strip() == '}':
            current = None
            continue
        if current is None:
            continue
        member = MEMBER_RE.match(line)
        if not member:
            continue
        body = member.group(2).strip()
        if body == '--' or body.startswith('--'):
            continue
        # Форматы: "name : Type" (начальная модель), "Type name"
        # (восстановленная модель), "name(...) : Type" (операции).
        if '(' in body:
            name = body.split('(', 1)[0].strip()
        elif ':' in body:
            name = body.split(':', 1)[0].strip()
        else:
            name = body.split()[-1].strip()
        if name and name != '--':
            result[current].add(name)
    return result


def main() -> int:
    initial_text = INITIAL.read_text(encoding='utf-8')
    reverse_text = REVERSE.read_text(encoding='utf-8')

    initial_classes = classes(initial_text)
    reverse_classes = classes(reverse_text)
    initial_relations = relations(initial_text)
    reverse_relations = relations(reverse_text)
    initial_members = members_by_class(initial_text)
    reverse_members = members_by_class(reverse_text)

    problems: list[str] = []

    missing_classes = initial_classes - reverse_classes
    extra_classes = reverse_classes - initial_classes
    if missing_classes:
        problems.append(f'В восстановленной модели нет классов: {sorted(missing_classes)}')
    if extra_classes:
        problems.append(f'В восстановленной модели лишние классы: {sorted(extra_classes)}')

    missing_relations = initial_relations - reverse_relations
    extra_relations = reverse_relations - initial_relations
    if missing_relations:
        problems.append('Не совпали отношения (нет в восстановленной): ' + repr(sorted(missing_relations)))
    if extra_relations:
        problems.append('Не совпали отношения (лишние в восстановленной): ' + repr(sorted(extra_relations)))

    missing_members: dict[str, list[str]] = {}
    for class_name, members in initial_members.items():
        absent = sorted(members - reverse_members.get(class_name, set()))
        if absent:
            missing_members[class_name] = absent
    if missing_members:
        problems.append('В восстановленной модели нет членов: ' + repr(missing_members))

    print('Начальная модель:')
    print(f'  классов/enum: {len(initial_classes)}')
    print(f'  отношений:   {len(initial_relations)}')
    print(f'  классов с атрибутами/методами: {len(initial_members)}')
    print('Восстановленная из кода модель:')
    print(f'  классов/enum: {len(reverse_classes)}')
    print(f'  отношений:   {len(reverse_relations)}')
    print(f'  классов с атрибутами/методами: {len(reverse_members)}')

    if problems:
        print('\nРАСХОЖДЕНИЯ:')
        for problem in problems:
            print(' -', problem)
        return 1

    print('\nOK: структура начальной модели полностью подтверждена кодом.')
    print('    Конструкторы, getters/setters и внутренние методы связей')
    print('    в восстановленной модели — детали реализации.')
    return 0


if __name__ == '__main__':
    sys.exit(main())
