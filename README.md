# КЗП — Java (ЛР №1–5)

Лабораторні роботи з дисципліни «Кросплатформні засоби програмування», варіант 2 «Спортивні тренування».

**Важливо:** ця основна гілка `main` містить **тільки Java-проєкт** (Java 21, Maven, JUnit, SpotBugs). Python ЛР №6–7 винесено в **[окрему мовну гілку `python/main`](https://github.com/StanislavPavlovuch/kzp-bouchyk/tree/python/main)** зі своїми файлами, тестами й Python CI. Це незалежні навчальні проєкти; їхній вихідний код не слід зливати в одну гілку. Історія виконання Java ЛР №1–5, коміти, PR, Issues і теги збережені.

[![Java CI](https://github.com/StanislavPavlovuch/kzp-bouchyk/actions/workflows/ci.yml/badge.svg)](https://github.com/StanislavPavlovuch/kzp-bouchyk/actions/workflows/ci.yml)

## Організація репозиторію

Основна стабільна гілка **Java**:

```text
main
```

Для лабораторних робіт використовуються окремі робочі гілки:

```text
java/lab01
java/lab02
java/lab03
java/lab04
java/lab05
```

Зміни Java додаються до `main` через Pull Request. Зміни Python виконуються у гілках від `python/main` та надходять до **`python/main`**, а не до `main`.

## Java

У проєкті використовуються:

- Java 21;
- Maven;
- Maven Wrapper;
- JUnit 5;
- Maven Surefire Plugin;
- SpotBugs;
- Maven Shade Plugin;
- GitHub Actions.

Версія продукту зберігається лише у `pom.xml`. Під час Maven-збірки вона записується у manifest виконуваного JAR і зчитується програмою автоматично.

Поточна версія:

```text
5.0.0
```

## Збірка і перевірка

Компіляція:

```bash
./mvnw clean compile
```

Тести:

```bash
./mvnw clean test
```

Повна перевірка з SpotBugs:

```bash
./mvnw clean verify
```

Пакування:

```bash
./mvnw clean package
```

Після збірки створюється:

```text
target/maven-actions-hello-5.0.0-all.jar
```

## Запуск

```bash
java -jar target/maven-actions-hello-5.0.0-all.jar
```

Перевірка версії:

```bash
java -jar target/maven-actions-hello-5.0.0-all.jar --version
```

Результат:

```text
maven-actions-hello 5.0.0
```

## Аргументи командного рядка

```text
--help
```

Показати довідку.

```text
--version
```

Показати версію програми.

```text
--input <файл>
```

Вказати інший вхідний CSV-файл.

```text
--output <файл>
```

Вказати інший файл для збереження звіту.

---

# Лабораторна робота №1

У лабораторній роботі №1 створено консольну програму для обробки даних про спортивні тренування.

Формат вхідного рядка:

```text
date;kind;minutes;distanceKm;calories
```

За замовчуванням програма читає:

```text
data/input.csv
```

Для коректних записів обчислюються:

- кількість тренувань;
- сумарний час;
- сумарна дистанція;
- максимальна витрата калорій.

Некоректний рядок не завершує роботу всієї програми: виводиться його номер і причина помилки.

Контрольний результат:

```text
Звіт про спортивні тренування
Коректних записів: 3
Сумарний час: 155 хв
Сумарна дистанція: 32.00 км
Максимальна витрата калорій: 620
```

---

# Лабораторна робота №2

## Мета

У лабораторній роботі №2 предметну частину програми перебудовано з використанням власного класу-сутності та `record`.

Зовнішня поведінка програми збережена: вона читає ті самі CSV-дані, відкидає ті самі некоректні записи та формує ті самі підсумкові показники.

## Структура

Основні класи:

```text
src/main/java/ua/lpnu/kzp/setup/
├── HelloApplication.java
├── ArgumentParser.java
├── ProgramArguments.java
├── TrainingController.java
├── Training.java
└── DurationDistance.java
```

### HelloApplication

Точка входу. Метод `main` запускає основні процеси, але предметна обробка винесена в окремі класи.

### ArgumentParser

Розбирає аргументи командного рядка.

### ProgramArguments

Зберігає результат розбору параметрів.

### TrainingController

Керує читанням файла, обробкою даних, формуванням звіту та його записом у файл.

### Training

Клас-сутність одного спортивного тренування.

Поля:

```text
date
kind
minutes
distanceKm
calories
```

Основні правила:

- дата не може бути порожньою;
- вид тренування не може бути порожнім;
- хвилини не можуть бути від'ємними;
- дистанція не може бути від'ємною;
- калорії не можуть бути від'ємними.

Для створення об'єкта з CSV використовується:

```java
Training.fromCsv(...)
```

### DurationDistance

Допоміжне незмінне значення реалізовано через `record`:

```java
DurationDistance
```

Він зберігає:

```text
minutes
distanceKm
```

та використовується для накопичення сумарного часу й дистанції.

## Обробка даних

Схема:

```text
CSV-рядок
    ↓
Training.fromCsv()
    ↓
Training
    ↓
перевірка стану
    ↓
DurationDistance
    ↓
підсумковий звіт
```

Помилка одного запису перехоплюється окремо і не перериває обробку наступних рядків.

## Тестування

У Лабі №1 було 7 тестів.

Для Лаби №2 додано тести:

```text
TrainingTest
DurationDistanceTest
```

Фінальний результат:

```text
Tests run: 21
Failures: 0
Errors: 0
Skipped: 0
```

Перевіряються позитивні, граничні та негативні випадки, конструктор, `fromCsv()`, інваріанти та поведінка `record`.

## SpotBugs

Команда:

```bash
./mvnw clean verify
```

Результат:

```text
BugInstance size is 0
Error size is 0
No errors/warnings found
BUILD SUCCESS
```

## Сумісність із Лабою №1

Після рефакторингу контрольний результат залишився:

```text
Коректних записів: 3
Сумарний час: 155 хв
Сумарна дистанція: 32.00 км
Максимальна витрата калорій: 620
```

Тобто внутрішня модель програми змінилася, але зовнішня поведінка залишилась сумісною.

## GitHub Actions

Workflow:

```text
.github/workflows/ci.yml
```

CI перевіряє проєкт на:

- Ubuntu;
- Windows;
- macOS.

Під час перевірки запускаються тести, Maven `verify`, SpotBugs і створення виконуваного JAR.

GitHub Actions:

https://github.com/StanislavPavlovuch/kzp-bouchyk/actions
---
# Лабораторна робота №3 — спадкування, інтерфейси й поліморфізм

**Варіант 2:** спортивні тренування. **Версія:** `3.0.0`.

Ієрархія:

```text
LoadCalculable (interface: calculateLoad())
        ↑ implements
Training (спільні private final поля, валідація, fromCsv, equals/hashCode)
    ├── IndoorTraining  (навантаження: minutes × 1.2 + calories × 0.1)
    └── OutdoorTraining (навантаження: minutes + distanceKm × 10 + calories × 0.1)

TrainingKind (enum: INDOOR / OUTDOOR / OTHER)
TrainingLoadAnalyzer (поліморфний обхід List<Training>)
TrainingLoadDemo (окрема точка входу для демонстрації)
```

Інтерфейс обрано замість перетворення `Training` на абстрактний клас, оскільки 21 тест із ЛР №1–2 використовує старий публічний конструктор `new Training(...)`. Конкретний базовий клас зберігає зворотну сумісність; `IndoorTraining` та `OutdoorTraining` перевизначають `calculateLoad()` за контрактом інтерфейсу. Вибір підтипу виконується лише у фабриці `Training.fromCsv()`; обробка списку не містить `instanceof` або `switch` за підтипом.

`TrainingKind.fromActivity()` класифікує назви зі старого CSV. Для контрольного набору `Біг`/`Велосипед` — OUTDOOR, `Плавання` — INDOOR (басейн у приміщенні). Невідомі назви залишаються допустимими та створюють звичайний `Training` з категорією OTHER. Формули навантаження — **навчальні умовні коефіцієнти**, а не фізіологічні нормативи.

## Команди macOS

```bash
./mvnw clean test
./mvnw clean verify
./mvnw clean package
java -jar target/maven-actions-hello-3.0.0-all.jar
java -jar target/maven-actions-hello-3.0.0-all.jar --version
java -cp target/maven-actions-hello-3.0.0-all.jar ua.lpnu.kzp.setup.TrainingLoadDemo
```

Звичайна команда `java -jar` і її файл `data/report.txt` зберігають формат попередніх лабораторних. Окрема команда з `TrainingLoadDemo` виводить новий показник навантаження; це **не** змінює старий звіт. Додано 13 JUnit-тестів; попередні 21 збережено.

Очікуваний старий звіт: 3 коректні записи, 155 хв, 32.00 км, 620 калорій. Очікуваний поліморфний підсумок на `data/input.csv`: 3 коректні записи, 623.00 у.о. сумарного й 328.00 у.о. максимального навантаження.

**Версіонування:** джерело версії лише `pom.xml`, значення зчитується з manifest виконуваного JAR. `main` не містить константи версії.

**Процес GitHub:** окрема гілка `java/lab03`, Issue(s), Pull Request із `Closes #N`, GitHub Actions на Windows/macOS/Ubuntu, JAR-артефакти, тег `v3.0.0` після merge.


## Перевірка ЛР №3 на GitHub

- [Pull Request #24](https://github.com/StanislavPavlovuch/kzp-bouchyk/pull/24), Issues #20–#23.
- [Java CI run #40](https://github.com/StanislavPavlovuch/kzp-bouchyk/actions/runs/45199288159): Ubuntu, Windows і macOS — успішно.
- JAR-артефакти: `jar-ubuntu-latest-40`, `jar-windows-latest-40`, `jar-macos-latest-40` (розділ Artifacts у run #40).
- Фактичний результат: 34 JUnit-тести; SpotBugs — 0 помилок; Maven — BUILD SUCCESS.
- Git-тег після merge: `v3.0.0`.
## Лабораторна робота № 4 — Stream API (варіант 2)

**Версія:** `4.0.0`; **Java:** 21; **предметна область:** спортивні тренування. Нові запити розміщено в `TrainingStreamQueries`, а приклад роботи — в `TrainingStreamDemo`.

### Незмінність даних попередніх лабораторних

Попередній формат `date;kind;minutes;distanceKm;calories` та `data/input.csv` не змінюються. Після звичайного `java -jar` зовнішній звіт залишається тим самим: 3 коректні записи, 155 хв, 32.00 км, 620 калорій. Попередній поліморфний розрахунок із ЛР № 3 також залишається 623.00 у.о. (максимум 328.00).

**Відмінність методички:** варіант 2 ЛР № 4 вимагає статистику *пульсу*, хоча в ЛР № 1–3 зберігалося поле `calories`. Тому для нових об'єктів додано **необов'язковий вимір пульсу** через перевантажені конструктори (6-й аргумент). П'ятиаргументні конструктори, CSV та `toString()` збережені без змін. `Training.getPulse()` повертає `OptionalInt`; старі CSV-об'єкти мають `OptionalInt.empty()`. Пульс для восьми демонстраційних записів є **навчальним набором**, не обчислюється з калорій і не претендує на фактичні фізіологічні вимірювання.

### Перевірка й запуск

```bash
./mvnw clean test
./mvnw clean verify
./mvnw clean package
java -jar target/maven-actions-hello-4.0.0-all.jar
java -jar target/maven-actions-hello-4.0.0-all.jar --version
java -cp target/maven-actions-hello-4.0.0-all.jar ua.lpnu.kzp.setup.TrainingLoadDemo
java -cp target/maven-actions-hello-4.0.0-all.jar ua.lpnu.kzp.setup.TrainingStreamDemo
```

### П'ять Stream-запитів і Optional

| Метод | Конвеєр | Результат |
|---|---|---|
| `lastingAtLeast45Minutes` | `filter` → `map` → `toList` | `List<Training>`, тривалість ≥ 45 хв |
| `distances` | `map` → `toList` | `List<Double>`, дистанції |
| `distanceByActivity` | `groupingBy` + `summingDouble` | `Map<String,Double>`, сума дистанцій за текстовим видом спорту |
| `pulseStatistics` | `filter` + `summarizingInt` | `IntSummaryStatistics`, тільки задані виміри пульсу |
| `topByDistanceAndDate` | `sorted(reversed().thenComparing())` → `limit` → `toList` | top-N: км ↓, дата ↑ |
| `findFirstByDate` | `filter` → `findFirst` | `Optional<Training>`, перший запис за датою |

Окремо перевірено `distinct` на рівних об'єктах. Методи не змінюють вхідну колекцію. Для `N<0` породжується `IllegalArgumentException`, `N=0` дає порожній список, `N>size` повертає всі записи.

### Репозиторій і підтвердження

- [Код проєкту](https://github.com/StanislavPavlovuch/kzp-bouchyk)
- Issues ЛР № 4: [#25](https://github.com/StanislavPavlovuch/kzp-bouchyk/issues/25) – [#32](https://github.com/StanislavPavlovuch/kzp-bouchyk/issues/32)
- [PR #33](https://github.com/StanislavPavlovuch/kzp-bouchyk/pull/33), [CI #47](https://github.com/StanislavPavlovuch/kzp-bouchyk/actions/runs/46663635492) — success на Ubuntu, Windows, macOS, 3 JAR-артефакти. Git-тег `v4.0.0` — після merge.
- Детальна таблиця «цикл → Stream API» і контрольні питання — в `REPORT.md`.

---

## Лабораторна робота № 5 — Repository<T>, винятки та CSV (варіант 2)

**Версія продукту:** `5.0.0` (одне джерело істини — `pom.xml`). **Java:** 21. **Предметна область:** спортивні тренування, варіант №2. **Рівень:** 3 без завдань із зірочкою.

### Нові класи

| Клас | Відповідальність |
|---|---|
| `Repository<T>` | типобезпечне додавання, незмінний знімок `all()`, `find(Predicate<? super T>)` |
| `DataStorageException` | checked exception із повідомленням та першопричиною |
| `@CsvColumn` | runtime-анотація поля, назва CSV-заголовка |
| `CsvExporter` | універсальний рефлексивний експорт довільного класу з анотованими полями |
| `CsvParser` | документний parser: CSV із комою, лапками, multiline, CRLF/LF/CR |
| `TrainingRecord` | окрема модель ЛР5 із `date`, `kind`, `durationMinutes`, `distanceKm`, `pulse` |
| `TrainingCsvStorage` | предметний імпорт із перевіркою заголовка та ланцюга причин |
| `TrainingArchiveDemo` | 9 прикладів; `Repository` → CSV → об'єкти → `equals` |

Важливо: попередній `Training` і `data/input.csv` **не змінюються**. Старий CSV `date;kind;minutes;distanceKm;calories` зберігається для ЛР1–4. У новому `TrainingRecord` пульс — **окреме виміряне/навчальне значення**, а не калорії.

### Формат нового CSV

Фізичний порядок CSV визначає **сортування Java-імен полів**, а не порядок їх оголошення:

```text
дата,дистанція,тривалість,вид,пульс
2026-09-10,8.5,45,Біг,152
```

Останній навчальний запис містить кому, подвійні лапки й перенесення рядка всередині поля `вид`. Цей запис залишається **одним логічним CSV-записом** після round-trip. Текстове кодування — UTF-8, роздільники записів — канонічні `CRLF` на всіх трьох ОС; парсер також читає `LF` і `CR`. Приклад повного файла: `data/lab05_training_records.csv`. Python-набір даних розміщений виключно на окремій гілці `python/main`; це не частина Java-проєкту.

### Встановлення та перевірки macOS/Linux

**Рекомендований один запуск:** у чистій теці `KZP` (VS Code Terminal) після розпакування архіву у Downloads виконайте:

```bash
bash ~/Downloads/KZP_Lab05_ready/run_lab05.sh
```

Скрипт сам оновлює `main`, переходить у вже створену на GitHub гілку `java/lab05`, встановлює файли, запускає Maven verify і демонстрацію round-trip. Він **не робить коміт та push** без перевірки результату.

**Окремі команди для повторних перевірок:**

```bash
./mvnw clean test
./mvnw clean verify
./mvnw clean package
java -jar target/maven-actions-hello-5.0.0-all.jar --version
java -cp target/maven-actions-hello-5.0.0-all.jar ua.lpnu.kzp.setup.TrainingArchiveDemo
cat target/data/training-records.csv
```

Старі режими:

```bash
java -jar target/maven-actions-hello-5.0.0-all.jar
java -cp target/maven-actions-hello-5.0.0-all.jar ua.lpnu.kzp.setup.TrainingLoadDemo
java -cp target/maven-actions-hello-5.0.0-all.jar ua.lpnu.kzp.setup.TrainingStreamDemo
```

**Фактично підтверджено на macOS:** **57 попередніх + 52 нові = 109 JUnit-тестів**, `BUILD SUCCESS`, SpotBugs без дефектів. Демонстраційні результати: `9` експортованих і `9` відновлених записів; `Round-trip equals: true`; старий звіт: `3`, `155`, `32.00`, `620`; навантаження: `623.00`.

### GitHub

- Репозиторій: https://github.com/StanislavPavlovuch/kzp-bouchyk
- Гілка: `java/lab05`
- [Issues #34–#40](https://github.com/StanislavPavlovuch/kzp-bouchyk/issues?q=is%3Aissue+Lab05)
- [Pull Request #41](https://github.com/StanislavPavlovuch/kzp-bouchyk/pull/41) з `Closes #34`–`Closes #40`.
- [CI #55](https://github.com/StanislavPavlovuch/kzp-bouchyk/actions/runs/47188243285) — success на Ubuntu, Windows і macOS; артефакти `jar-ubuntu-latest-55`, `jar-windows-latest-55`, `jar-macos-latest-55`.
- Після merge — анотований тег `v5.0.0`.

**Незалежний Python-проєкт:** ЛР №6 уже виконано, а ЛР №7 продовжується на гілці [`python/main`](https://github.com/StanislavPavlovuch/kzp-bouchyk/tree/python/main). Там є окремі `python/data/training.csv`, `pyproject.toml`, pytest/Ruff, wheel і Python CI. Java-звіт і формати ЛР №1–5 не змінені.
