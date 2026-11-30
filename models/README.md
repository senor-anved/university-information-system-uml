# UML-модели

| Файл | Назначение |
|---|---|
| `use-case-diagram.puml` / `.png` | Диаграмма прецедентов: акторы, 15 прецедентов, `include`/`extend` |
| `class-diagram.puml` / `.png` | Диаграмма классов, **автоматически восстановленная** из скомпилированных Java-классов |
| `sequence-diagram.puml` / `.png` | Диаграмма последовательности для прецедента «Назначить научного сотрудника на проект» |
| `state-machine-diagram.puml` / `.png` | Диаграмма состояний проекта (`PLANNED → ACTIVE → COMPLETED`) |
| `activity-diagram.puml` / `.png` | Диаграмма активностей для того же прецедента (альтернатива диаграмме состояний) |

## Как получена диаграмма классов

`models/class-diagram.puml` не редактируется вручную. Она генерируется командой

```bash
./scripts/reverse.sh
```

из скомпилированных классов `build/classes` через `java.lang.reflect`
(`tools/java/ReverseEngineering.java`). Поэтому имена классов, атрибутов и
public/protected-операций на диаграмме соответствуют коду.

## Visual Paradigm

Исходники моделей — PlantUML (`.puml`). Для переноса в Visual Paradigm есть
плагин [PlantUML-VP](https://github.com/ntua/PlantUML-VP), поддерживающий
импорт/экспорт PlantUML. Альтернативно можно открыть `.puml` в PlantUML и
использовать PNG как референс при ручной сборке модели в Visual Paradigm.

## Перерисовка

```bash
./scripts/get-plantuml.sh      # один раз: скачать plantuml.jar
./scripts/render-diagrams.sh   # перерисовать все *.puml в PNG
```
