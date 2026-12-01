# Лабораторная работа 10. UML-моделирование и реинжиниринг

**Система:** «Университетская информационная система» (УИС)  
**Предметная область:** научно-педагогический состав университета  
**Стек:** Java 17+ (`javac`, `java`), PlantUML, UML 2.x  
**Автор:** [@senor-anved](https://github.com/senor-anved)

---

## 1. Что сделано

В репозитории собрана полная цепочка лабораторной работы:

1. Проведён текстовый анализ постановки задачи: существительные → классы и
   атрибуты, глагольные группы → прецеденты использования.
2. Построена **начальная диаграмма классов** (этап проектирования):
   наследование, ассоциации, агрегация, композиция, ассоциативный класс.
3. Определены методы классов и написан исполняемый Java-код с консольным
   вводом/выводом.
4. Код скомпилирован и выполнен; скриншоты сборки и запуска приложены.
5. Выполнен **обратный инжиниринг**: диаграмма классов автоматически
   восстановлена из скомпилированных классов через `java.lang.reflect`
   и сверена с начальной моделью.
6. Построены поведенческие диаграммы: прецедентов, последовательности,
   состояний и активностей.
7. Все модели согласованы: объекты диаграммы последовательности — это классы
   диаграммы классов, а сообщения — существующие методы; поведенческие
   диаграммы привязаны к прецедентам.

> **Одна система — одна модель.** Моделируется только «Университетская
> информационная система». Диаграмма прецедентов отражает цели акторов
> (реализованные функциональные требования), а не алгоритмы и не
> последовательность нажатий кнопок.

---

## 2. Быстрый старт

```bash
# 1. Сборка (javac + инструмент обратного инжиниринга)
./scripts/build.sh

# 2. Демонстрационный запуск (детерминированный сценарий)
./scripts/run-demo.sh

# 3. Обратный инжиниринг: build/classes -> models/class-diagram.puml + .png
./scripts/reverse.sh

# 4. Перерисовать все PlantUML-диаграммы
./scripts/get-plantuml.sh      # один раз, если plantuml.jar ещё нет
./scripts/render-diagrams.sh

# 5. Сверить начальную диаграмму классов с восстановленной из кода
python3 scripts/check-model-consistency.py
```

Интерактивный режим:

```bash
java -Dfile.encoding=UTF-8 -cp build/classes university.Main
```

Демонстрационный режим:

```bash
java -Dfile.encoding=UTF-8 -cp build/classes university.Main --demo
```

---

## 3. Шаг 1. Текстовый анализ

Методика взята из руководства Visual Paradigm «How to Use Textual Analysis?»
и примера OTV: в тексте постановки задачи выделяются кандидаты-существительные
(классы и атрибуты) и кандидаты-глаголы/глагольные группы (прецеденты).
Пример OTV использован как **образец техники**, а моделируется университет.

### 3.0. Разбор примера OTV (методика)

По тексту OTV (`OTV.rtf` / `OTV for UseCase.pdf`) текстовый анализ даёт:

| Кандидат | Тип | Решение в примере |
|---|---|---|
| visitor, general member, premium member, administrator | акторы | посетитель, обычный участник, премиум-участник, администратор |
| register as a general/premium member | прецедент | регистрация участника |
| watch archived/live programs | прецедент | просмотр программ |
| upgrade membership | прецедент | повышение статуса |
| remove account | прецедент | удаление учётной записи |
| post opinion | прецедент | публикация мнения |
| receive newsletter | прецедент | получение рассылки |
| update schedule/program, archive program | прецеденты | управление вещанием |
| monitor newsletter delivery | прецедент | контроль рассылки |

Для УИС применены те же шаги: сначала выделены существительные-
кандидаты (раздел 3.1), затем глагольные группы (раздел 3.2), после чего
они сведены в диаграмму прецедентов и описаны по Cockburn.

### 3.1. Существительные: кандидаты в классы и атрибуты

| Фрагмент текста | Решение | Обоснование |
|---|---|---|
| университет | класс `University` | корневая сущность системы |
| факультет | класс `Faculty` | входит в университет |
| кафедра (institute) | класс `Institute` | входит в факультет |
| декан | роль `Faculty.dean` | декан — сотрудник, руководящий факультетом |
| сотрудник | класс `Employee` | общий предок персонала |
| научный персонал (research) | класс `ResearchEmployee` | отличие от административного персонала |
| административный персонал | класс `AdministrativeEmployee` | второе подмножество сотрудников |
| преподаватель (lecturer) | класс `Lecturer` | научный сотрудник, ведущий курсы |
| проект (project) | класс `Project` | проект с датами и участниками |
| учебный курс (course) | класс `Course` | курс с уникальным номером |
| название | атрибут `name` | у университета, факультета, кафедры, проекта, курса |
| адрес | атрибут `Institute.address` | известен для каждой кафедры |
| социальный код | атрибут `Employee.socialSecurityNumber` | уникальный идентификатор |
| имя | атрибут `Employee.name` | ФИО сотрудника |
| e-mail | атрибут `Employee.email` | электронный адрес |
| число сотрудников | атрибут `University.numberOfEmployees` | общее число известно |
| область исследований | атрибут `ResearchEmployee.researchArea` | известна для научного сотрудника |
| часы | атрибут `ProjectParticipation.hours` | часы участия в проекте |
| дата начала / окончания | атрибуты `Project.startDate`, `Project.endDate` | известны заранее |
| уникальный номер курса | атрибут `Course.courseId` | ID курса |
| количество часов в неделю | атрибут `Course.weeklyDuration` | недельная длительность |

### 3.2. Глагольные группы: кандидаты в прецеденты

| Фрагмент текста / требование | Прецедент |
|---|---|
| принять сотрудника, оформить персонал | UC1 «Оформить сотрудника» |
| создать факультет | UC2 «Сформировать факультет» |
| создать/добавить кафедру | UC3 «Создать кафедру» |
| назначить декана | UC4 «Назначить декана» |
| прикрепить научного сотрудника к кафедре | UC5 «Закрепить научного сотрудника за кафедрой» |
| создать проект | UC6 «Создать проект» |
| вовлечь сотрудника в проект на часы | UC7 «Назначить научного сотрудника на проект» |
| вести проект, запустить/завершить, посмотреть отчёт | UC8 «Сопровождать проект» |
| создать учебный курс | UC9 «Создать учебный курс» |
| назначить преподавателя на курс | UC10 «Назначить преподавателя на курс» |
| узнать общее число сотрудников / отчёт | UC11 «Получить отчёт по сотрудникам» |
| отчёт по факультету | UC12 «Получить отчёт по факультету» |
| посмотреть свои данные | UC13 «Просмотреть свой профиль» |
| посмотреть нагрузку по проектам | UC14 «Просмотреть личную нагрузку» |
| посмотреть учебную нагрузку | UC15 «Просмотреть учебную нагрузку» |

Подробные сценарии (Cockburn: имя, предусловие, постусловие, ошибки,
основной и альтернативные процессы) — в
[`docs/use-cases.md`](docs/use-cases.md).

---

## 4. Шаги 2–3. Классы, атрибуты и отношения

### 4.1. Классы

| Класс | Роль в системе | Ключевые атрибуты |
|---|---|---|
| `University` | корневой агрегат | `name`, `numberOfEmployees` |
| `Faculty` | факультет | `name` |
| `Institute` | кафедра | `name`, `address` |
| `Employee` (abstract) | сотрудник | `socialSecurityNumber`, `name`, `email` |
| `ResearchEmployee` | научный сотрудник | `researchArea` |
| `Lecturer` | преподаватель | — (наследует научного сотрудника) |
| `AdministrativeEmployee` | административный персонал | — |
| `Project` | проект | `name`, `startDate`, `endDate`, `status` |
| `ProjectStatus` | перечисление состояний проекта | `PLANNED`, `ACTIVE`, `COMPLETED` |
| `ProjectParticipation` | ассоциативный класс «участие в проекте» | `hours` |
| `Course` | учебный курс | `courseId`, `name`, `weeklyDuration` |
| `UniversityConsole` | граничный класс консольного интерфейса | — |
| `Main`, `UniversityDemo` | инфраструктура запуска и демонстрации | не входят в предметную модель |

`Main` и `UniversityDemo` намеренно не показаны на диаграмме классов: это
инфраструктура запуска, а не сущности УИС. Все классы предметной области и
граничный класс `UniversityConsole` на диаграмме присутствуют.

### 4.2. Отношения

| Отношение | Тип | Кратности | Обоснование |
|---|---|---|---|
| `University` — `Faculty` | композиция | `1` — `1..*` | факультеты входят в университет и не существуют отдельно |
| `Faculty` — `Institute` | композиция | `1` — `1..*` | кафедры входят в факультет |
| `University` — `Employee` | ассоциация | `1` — `0..*` | сотрудники работают в университете |
| `Faculty` — `Employee` (`dean`) | ассоциация | `0..1` — `1` | у факультета ровно один декан; сотрудник может быть деканом не более одного факультета |
| `ResearchEmployee` — `Institute` | ассоциация | `0..*` — `1..*` | каждый научный сотрудник прикреплён хотя бы к одной кафедре |
| `ResearchEmployee` — `Project` | ассоциация с ассоциативным классом `ProjectParticipation` | `0..*` — `0..*` | участие в проекте имеет собственный атрибут `hours` |
| `Lecturer` — `Course` | ассоциация | `0..*` — `0..*` | преподаватель ведёт курсы, у курса может быть несколько преподавателей |
| `University` — `Project` | агрегация | `1` — `0..*` | проекты управляются университетом, но рассматриваются как самостоятельные сущности |
| `University` — `Course` | агрегация | `1` — `0..*` | курсы входят в учебный процесс университета |
| `Employee` ← `ResearchEmployee`, `AdministrativeEmployee` | обобщение | — | различие научного и административного персонала |
| `ResearchEmployee` ← `Lecturer` | обобщение | — | преподаватель — научный сотрудник, ведущий курсы |

Почему `ProjectParticipation` — ассоциативный класс: часы относятся не к
сотруднику и не к проекту по отдельности, а именно к **паре** «сотрудник —
проект». Это классический случай association class.

### 4.3. Начальная диаграмма классов (этап проектирования)

До написания кода по результатам шагов 1–4 построена начальная модель:
12 классов/enum и 10 отношений. Именно она является исходной для реализации
`src/main/java`, а не наоборот.

<img src="models/class-diagram-initial.png" alt="Начальная диаграмма классов" width="1000">

Файлы: [`models/class-diagram-initial.puml`](models/class-diagram-initial.puml),
[`models/class-diagram-initial.png`](models/class-diagram-initial.png).

На начальной диаграмме показаны бизнес-атрибуты и бизнес-операции. В коде
дополнительно появились конструкторы, getters/setters и внутренние методы
управления двусторонними связями (`registerResearcher`,
`unregisterResearcher`, `registerLecturer`). Это детали реализации, которые
не меняют структуру модели; они видны на диаграмме, восстановленной из кода
(раздел 7).

---

## 5. Шаг 4. Методы классов

| Класс | Ключевые методы |
|---|---|
| `University` | `createFaculty`, `createInstitute`, `appointDean`, `hireEmployee`, `assignResearchEmployeeToInstitute`, `createProject`, `assignResearchEmployeeToProject`, `startProject`, `completeProject`, `createCourse`, `assignLecturerToCourse`, `getStaffReport`, `getFacultyReport`, `getEmployeeProfile`, `getProjectReport`, `validate` |
| `Faculty` | `addInstitute`, `appointDean`, `getDean`, `getInstitutes` |
| `Institute` | `registerResearcher`, `unregisterResearcher`, `getResearchers` |
| `Employee` | `getRole` (abstract), `getSocialSecurityNumber`, `getName`, `setName`, `getEmail`, `setEmail` |
| `ResearchEmployee` | `attachToInstitute`, `detachFromInstitute`, `joinProject`, `addParticipation`, `getTotalProjectHours`, `getProjects` |
| `Lecturer` | `assignCourse`, `getWeeklyTeachingHours`, `getCourses` |
| `Project` | `start`, `complete`, `addParticipation`, `getTotalHours`, `isActive`, `getStatus` |
| `ProjectParticipation` | `getEmployee`, `getProject`, `getHours`, `setHours` |
| `Course` | `registerLecturer`, `getLecturers` |
| `UniversityConsole` | `run`, `handleAssignResearchEmployeeToProject` и пункты меню |

Внутренние методы управления двусторонними связями
(`registerResearcher`, `unregisterResearcher`, `registerLecturer`) добавлены
в реализации; на начальной диаграмме они не показаны, чтобы не загромождать
модель деталями.

Полный перечень методов с параметрами и возвращаемыми типами — на диаграмме,
восстановленной из кода (раздел 7): она генерируется из скомпилированных
классов, поэтому список точный.

---

## 6. Шаги 5–6. Код, компиляция и выполнение

Код находится в `src/main/java`:

```text
university/
  University.java, Faculty.java, Institute.java
  Employee.java, ResearchEmployee.java, Lecturer.java, AdministrativeEmployee.java
  Project.java, ProjectStatus.java, ProjectParticipation.java, Course.java
  Main.java
  demo/UniversityDemo.java
  ui/UniversityConsole.java
  uml/  — аннотации для обратного инжиниринга
```

Код реализует:

* все инварианты предметной области (декан — сотрудник; у факультета есть
  декан и хотя бы одна кафедра; научный сотрудник прикреплён хотя бы к одной
  кафедре; счётчик сотрудников согласован);
* двусторонние ассоциации (сотрудник ↔ кафедра, сотрудник ↔ проект,
  преподаватель ↔ курс);
* жизненный цикл проекта `PLANNED → ACTIVE → COMPLETED`;
* консольный ввод/вывод (меню из 15 пунктов) и детерминированный
  демонстрационный сценарий `--demo`.

### Компиляция

```text
$ ./scripts/build.sh
$ javac -encoding UTF-8 -parameters -d build/classes ...
OK: исходники скомпилированы (18 файлов)
$ javac ... tools/java/ReverseEngineering.java
OK: инструмент обратного инжиниринга скомпилирован
BUILD SUCCESSFUL
```

<img src="docs/screenshots/01-compile.png" alt="Компиляция проекта" width="860">

### Выполнение

```text
$ ./scripts/run-demo.sh
...
Модель создана и проверена: сотрудников — 7.
...
Демонстрация завершена успешно. Инварианты модели выполнены.
```

<img src="docs/screenshots/02-run.png" alt="Выполнение демонстрационного сценария" width="620">

Демонстрационный сценарий создаёт 7 сотрудников (4 научно-педагогических,
в том числе 2 преподавателя, и 3 административных), 2 кафедры, 2 проекта,
2 курса, назначения на проекты и курсы, запускает один проект и печатает
отчёты. В конце вызывается `University.validate()`.

---

## 7. Шаг 7. Обратный инжиниринг

Обратный инжиниринг автоматизирован: `tools/java/ReverseEngineering.java`
читает **скомпилированные классы** через `java.lang.reflect` и формирует
PlantUML-модель:

```bash
./scripts/build.sh
./scripts/reverse.sh
```

Что восстанавливается из кода:

* классы, abstract-классы, enum;
* атрибуты (имя, тип, видимость);
* public/protected-операции и конструкторы (имя, параметры, возвращаемый тип);
* наследование;
* ассоциации, агрегации и композиции — по аннотациям `@UmlAssociation`
  (вид связи и кратности нельзя однозначно вывести только из типов Java);
* ассоциативный класс `ProjectParticipation` — по `@UmlAssociationClass`.

Инструмент находится в `tools/java/ReverseEngineering.java`, результат —
[`models/class-diagram.puml`](models/class-diagram.puml) и
[`models/class-diagram.png`](models/class-diagram.png).

```text
$ ./scripts/reverse.sh
OK: models/class-diagram.puml восстановлена из build/classes
OK: models/class-diagram.png
```

<img src="docs/screenshots/03-reverse.png" alt="Обратный инжиниринг" width="720">


<img src="models/class-diagram.png" alt="Диаграмма классов, восстановленная из кода" width="1100">

### 7.1. Сверка начальной и восстановленной моделей

Соответствие проверяется скриптом:

```bash
python3 scripts/check-model-consistency.py
```

```text
Начальная модель:
  классов/enum: 12
  отношений:   10
Восстановленная из кода модель:
  классов/enum: 12
  отношений:   10
OK: структура начальной модели полностью подтверждена кодом.
```

<img src="docs/screenshots/04-consistency.png" alt="Сверка начальной и восстановленной моделей" width="760">

| Аспект | Начальная модель | Восстановленная из кода | Результат |
|---|---|---|---|
| Классы и enum | 12 | 12 | совпадают |
| Ассоциации/агрегации/композиции | 10 | 10 | совпадают, включая кратности |
| Атрибуты | бизнес-атрибуты | те же + без изменений | все присутствуют |
| Бизнес-методы | методы шага 4 | те же | все присутствуют |
| Конструкторы, getters/setters, внутренние методы связей | не показаны | показаны | детали реализации |

Таким образом, обратный инжиниринг подтверждает: код реализует именно
начальную модель, а не какую-то другую структуру. Скрипт проверки лежит в
[`scripts/check-model-consistency.py`](scripts/check-model-consistency.py).

Ключевые фрагменты диаграммы:

* `Employee` — abstract; от него наследуются `ResearchEmployee` и
  `AdministrativeEmployee`; `Lecturer` наследуется от `ResearchEmployee`;
* `University *-- Faculty`, `Faculty *-- Institute` — композиция;
* `Faculty "0..1" -- "1" Employee : dean` — декан;
* `ResearchEmployee "0..*" -- "1..*" Institute : institutes`;
* `ResearchEmployee "0..*" -- "0..*" Project : participates` и пунктирная
  связь с `ProjectParticipation` (association class);
* `Lecturer "0..*" -- "0..*" Course : courses`.

---

## 8. Шаг 8. Поведенческие модели

### 8.1. Диаграмма прецедентов

<img src="models/use-case-diagram.png" alt="Диаграмма прецедентов УИС" width="820">

Акторы: Кадровая служба, Учебный отдел, Администрация университета, Декан,
Сотрудник университета, Научный сотрудник, Преподаватель. 15 прецедентов
покрывают все реализованные функциональные требования. Отношения
`include`/`extend` обоснованы в [`docs/use-cases.md`](docs/use-cases.md).
Диаграмма не содержит алгоритмов и не является декомпозицией функций.

### 8.2. Диаграмма последовательности (UC7)

**Прецедент:** «Назначить научного сотрудника на проект».

<img src="models/sequence-diagram.png" alt="Диаграмма последовательности для UC7" width="1050">

Объекты диаграммы — это объекты классов диаграммы классов:
`UniversityConsole`, `University`, `ResearchEmployee`, `Project`,
`ProjectParticipation`. Все сообщения — существующие методы/конструкторы
(таблица в разделе 9).

### 8.3. Диаграмма состояний (UC8)

**Прецедент:** «Сопровождать проект». Состояния — `ProjectStatus`,
переходы — методы `Project.start()` и `Project.complete()`.

<img src="models/state-machine-diagram.png" alt="Диаграмма состояний проекта" width="720">

### 8.4. Диаграмма активностей (UC7)

Альтернативное поведенческое представление того же прецедента UC7:
проверка существования сотрудника и проекта, проверка допустимости
назначения, создание участия и регистрация с обеих сторон.

<img src="models/activity-diagram.png" alt="Диаграмма активностей для UC7" width="760">

---

## 9. Согласованность моделей

### 9.1. Объекты последовательности → классы

| Объект на диаграмме последовательности | Класс на диаграмме классов |
|---|---|
| `UniversityConsole` | `UniversityConsole` (boundary) |
| `University` | `University` |
| `ResearchEmployee` | `ResearchEmployee` |
| `Project` | `Project` |
| `ProjectParticipation` | `ProjectParticipation` |

### 9.2. Сообщения → методы кода

| Сообщение | Метод/конструктор в коде | Существует |
|---|---|---|
| `assignResearchEmployeeToProject(ssn, projectName, hours)` | `UniversityConsole.assignResearchEmployeeToProject(String, String, int)` | да |
| `findResearchEmployeeBySsn(ssn)` | `University.findResearchEmployeeBySsn(String)` | да |
| `findProjectByName(projectName)` | `University.findProjectByName(String)` | да |
| `assignResearchEmployeeToProject(employee, project, hours)` | `University.assignResearchEmployeeToProject(ResearchEmployee, Project, int)` | да |
| `getStatus()` | `Project.getStatus()` | да |
| `getParticipations()` | `ResearchEmployee.getParticipations()` | да |
| `joinProject(project, hours)` | `ResearchEmployee.joinProject(Project, int)` | да |
| `new ProjectParticipation(employee, project, hours)` | конструктор `ProjectParticipation(ResearchEmployee, Project, int)` | да |
| `addParticipation(participation)` у сотрудника | `ResearchEmployee.addParticipation(ProjectParticipation)` | да |
| `addParticipation(participation)` у проекта | `Project.addParticipation(ProjectParticipation)` | да |

### 9.3. Поведенческие диаграммы → прецеденты

| Диаграмма | Прецедент | Классы/методы |
|---|---|---|
| последовательности | UC7 «Назначить научного сотрудника на проект» | `University.assignResearchEmployeeToProject`, `ResearchEmployee.joinProject`, `ProjectParticipation` |
| состояний | UC8 «Сопровождать проект» | `Project.start`, `Project.complete`, `ProjectStatus` |
| активностей | UC7 «Назначить научного сотрудника на проект» | те же, что для последовательности |

### 9.4. Инварианты, проверяемые в коде

`University.validate()` проверяет:

* `numberOfEmployees == employees.size()`;
* у каждого факультета есть декан из числа сотрудников, и сотрудник не является
  деканом более чем одного факультета;
* у каждого факультета не менее одной кафедры;
* каждый научный сотрудник прикреплён хотя бы к одной кафедре;
* двусторонние связи «сотрудник ↔ кафедра», «сотрудник ↔ проект»,
  «преподаватель ↔ курс» не нарушены;
* все участники проектов и преподаватели курсов числятся в университете.

Демонстрационный сценарий вызывает `validate()` после загрузки данных,
что подтверждает согласованность модели и кода.

---

## 10. Visual Paradigm и форматы моделей

В среде выполнения не было установленной Visual Paradigm, поэтому
использовано разрешённое условием лабораторной **другое средство UML-
моделирования** — PlantUML. Модели представлены в открытых форматах:

* `models/*.puml` — исходные UML-модели (PlantUML, текстовый формат);
* `models/*.png` — отрисованные диаграммы.

Для Visual Paradigm:
* плагин [PlantUML-VP](https://github.com/ntua/PlantUML-VP) — импорт/экспорт
  PlantUML;
* либо ручная сборка модели по PNG-диаграммам;
* либо импорт XMI, если он будет получен экспортом из PlantUML (штатный
  XMI-экспорт PlantUML переносит классы и операции, но не ассоциации,
  поэтому в репозитории он не используется как основной формат).

Подробности — в [`models/README.md`](models/README.md).

---

## 11. Структура репозитория

```text
.
├── README.md
├── docs/
│   ├── use-cases.md                 # детальные сценарии прецедентов
│   └── screenshots/
│       ├── 01-compile.png           # компиляция
│       ├── 02-run.png               # выполнение
│       ├── 03-reverse.png           # обратный инжиниринг
│       └── 04-consistency.png       # сверка моделей
├── models/
│   ├── use-case-diagram.puml/.png
│   ├── class-diagram-initial.puml/.png  # начальная модель (до кода)
│   ├── class-diagram.puml/.png      # генерируется из кода
│   ├── sequence-diagram.puml/.png
│   ├── state-machine-diagram.puml/.png
│   └── activity-diagram.puml/.png
├── scripts/
│   ├── build.sh
│   ├── run-demo.sh
│   ├── reverse.sh
│   ├── render-diagrams.sh
│   ├── get-plantuml.sh
│   ├── check-model-consistency.py
│   └── make-screenshots.py
├── src/main/java/university/...
└── tools/java/ReverseEngineering.java
```

---

## 12. Источники

* UML@Classroom, слайды `01_UseCaseDiagram_slides_2015.pptx` (Seidl, Scholz,
  Huemer, Kappel).
* Visual Paradigm. How to Use Textual Analysis? —
  <https://www.visual-paradigm.com/tutorials/how-to-use-textual-analysis.jsp>
* Visual Paradigm. How to Write Effective Use Cases? —
  <https://www.visual-paradigm.com/tutorials/writingeffectiveusecase.jsp>
* Visual Paradigm. UML Class Diagram Tutorial —
  <https://www.visual-paradigm.com/guide/uml-unified-modeling-language/uml-class-diagram-tutorial/>
* Visual Paradigm. UML Sequence Diagram Tutorial —
  <https://www.visual-paradigm.com/guide/uml-unified-modeling-language/uml-sequence-diagram-tutorial/>
* Visual Paradigm. UML State Machine Diagram Tutorial —
  <https://www.visual-paradigm.com/guide/uml-unified-modeling-language/uml-state-machine-diagram-tutorial/>
* Постановка задачи: `lb10.pdf`, `OTV.rtf`, `OTV for UseCase.pdf`,
  `Use Case instruction.pdf` (файлы методических материалов, в репозиторий
  не включены).
* Cockburn A. Writing Effective Use Cases. Addison-Wesley, 2000.

---

## 13. Ограничения и осознанные решения

1. **Visual Paradigm недоступна в среде выполнения.** Использован PlantUML
   (условие лабораторной допускает другое средство UML-моделирования).
   Для переноса моделей в Visual Paradigm используется PlantUML-плагин (см. раздел 10).
2. **Генерация кода.** PlantUML не является генератором Java-кода, поэтому
   код реализован по модели вручную; проверка соответствия «модель ↔ код»
   выполнена автоматическим обратным инжинирингом из скомпилированных
   классов. Это и есть round-trip-проверка, требуемая в шаге 7.
3. **`Main` и `UniversityDemo` не включены в диаграмму классов** — это
   инфраструктура запуска и демонстрации, а не сущности УИС. Все классы
   предметной области и граничный `UniversityConsole` присутствуют.
   Начальная модель (`class-diagram-initial`) и восстановленная
   (`class-diagram`) содержат одинаковый набор из 12 классов/enum и 10
   отношений; различие только в служебных операциях, появившихся в коде.
4. **Инварианты кратностей.** `Faculty` создаётся сразу с деканом и первой
   кафедрой, `ResearchEmployee` — сразу с кафедрой; поэтому кратности
   `1..*` и `1` выполняются с момента создания объектов и дополнительно
   проверяются `University.validate()`.
5. **Один проект в демо-данных уже `ACTIVE`, второй — `PLANNED`.** Это
   позволяет показать оба состояния и переходы диаграммы состояний.
