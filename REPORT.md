# Лабораторна робота № 4. Потокова обробка даних у Java-проєкті

## 1. Тема, номер, варіант

Дисципліна: **Кросплатформні засоби програмування**. ЛР № 4 «Потокова обробка даних у Java-проєкті». Варіант № 2 «Спортивні тренування». Виконання: Java 21, Maven Wrapper, VS Code/macOS; CI — Ubuntu, Windows і macOS. Репозиторій: https://github.com/StanislavPavlovuch/kzp-bouchyk. Робоча гілка: `java/lab04`. Версія: `4.0.0`.

## 2. Мета роботи

Перенести основні агрегувальні цикли до Java Stream API, реалізувати 5 предметних запитів і Optional-пошук у поліморфній колекції, зберегти попередній формат CSV, результати звіту та всі 34 тести ЛР № 1–3. Перевірити нові тести, SpotBugs, виконуваний JAR і CI на трьох ОС.

## 3. Стан до та після роботи

| Компонент | ЛР № 3 | ЛР № 4 |
|---|---|---|
| Основний звіт | Лічильники й підсумки обчислювалися в циклі | Валідація рядків лишилася в циклі для збереження помилок; підсумки обчислюються через числові потоки |
| Поліморфний аналіз | `for`, ручне додавання й максимум | `mapToDouble().summaryStatistics()`, `map().collect(joining())` |
| Аналітичні запити | Не реалізовано | Окремий `TrainingStreamQueries` (5 запитів + Optional) |
| Стан моделі | 5 CSV-полів | Додатковий необов'язковий `pulse`, без зміни старого CSV |
| Основний результат | 3; 155 хв; 32.00 км; 620 | Має залишитися таким самим; перевірити фактичним запуском |
| Тести | 34 | 34 попередні + нові `TrainingStreamQueriesTest` |

## 4. Контракт даних

Спільний тип `Training`, final-підтипи `IndoorTraining` й `OutdoorTraining`, `TrainingKind`, поліморфний `calculateLoad()`. П'ятиколонковий CSV **не змінюється**: `date;kind;minutes;distanceKm;calories`. Дата є ISO-рядком `yyyy-MM-dd` і в запитах сортування/пошуку перетворюється через `LocalDate`. Текстовий `kind` — реальний вид спорту (Біг, Велосипед тощо), а `TrainingKind` класифікує місце проведення (INDOOR/OUTDOOR/OTHER); для групування **за видом спорту** використовується `getKind()`.

Методичка ЛР № 4 (стор. 12, варіант 2) вимагає статистику **пульсу**, хоча у ЛР № 1–3 вимірювалися **калорії**. Для збереження обох вимог додано перевантажені конструктори з окремим параметром пульсу. Старі об'єкти залишають `pulse` невідомим: `getPulse() == OptionalInt.empty()`. У демонстраційних восьми записах пульс заданий **навчальними числами**, не виводиться з калорій. Некоректний пульс (0 або від'ємний) відхиляється.

## 5. П'ять незалежних запитів

1. **Відбір:** `lastingAtLeast45Minutes` — джерело `List<? extends Training>`, `filter(t -> t.getMinutes() >= 45)`, `map`, `toList`. Тип результату `List<Training>`.
2. **Перетворення:** `distances` — `map(Training::getDistanceKm)`, `toList`. Тип результату `List<Double>`; порядок і дублікати збережено.
3. **Групування:** `distanceByActivity` — `Collectors.groupingBy(Training::getKind, TreeMap::new, Collectors.summingDouble(Training::getDistanceKm))`. Тип результату `Map<String,Double>`.
4. **Статистика:** `pulseStatistics` — `filter(t -> t.getPulse().isPresent())`, `Collectors.summarizingInt(...)`, результат `IntSummaryStatistics`.
5. **Top-N:** `topByDistanceAndDate` — `Comparator.comparingDouble(...).reversed().thenComparing(t -> LocalDate.parse(t.getDate()))`, потім `sorted().limit(n).toList()`. Тип результату `List<Training>`.

Окремий допоміжний `distinctTrainings()` демонструє роботу `distinct()` із `equals/hashCode` ЛР № 3.

## 6. Групування, статистика й порожній вхід

Значення групи — сумарна дистанція. `TreeMap` забезпечує стабільний порядок ключів для виводу. Статистика пульсу обчислює кількість, суму, мінімум, максимум і середнє. На **порожньому наборі** кількість і сума дорівнюють нулю, а мінімум/максимум мають стандартні значення `IntSummaryStatistics` — для інтерпретації не слід називати їх фактичними вимірами. Невідомий пульс у legacy-об'єктах **не зараховується** до статистики. Формат дробових чисел у демонстрації — `Locale.ROOT`.

## 7. Складений компаратор і top-N

Основний критерій — дистанція **за спаданням**, `reversed()` застосовується до першого ключа. Додатковий критерій — дата `LocalDate` **за зростанням**, через `thenComparing`. Лише після повного сортування виконується `limit(n)`. Для `n < 0` — `IllegalArgumentException`, `n = 0` — порожній список, `n > size` — повний відсортований список. Порядок рівних за обома ключами елементів стабільний.

## 8. Optional-пошук

`findFirstByDate(List<? extends Training>, LocalDate)` повертає `Optional<Training>` із **першим** тренуванням за датою; дубльована дата обробляється у вихідному порядку. За відсутності повертається `Optional.empty()`, не `null`. У тестах є знайдена дата, відсутня дата та порожній список.

## 9. Еквівалентність: цикл → Stream API → результат

| Попередній цикл | Stream API ЛР № 4 | Контрольний результат |
|---|---|---|
| `validCount++` при успішному CSV | `validTrainings.size()` після валідації | 3 записи |
| `totals.add(training)` для хвилин | `mapToInt(Training::getMinutes).sum()` | 155 хв |
| `totals.add(training)` для кілометрів | `mapToDouble(Training::getDistanceKm).sum()` | 32.00 км |
| `if (calories > max)` | `mapToInt(Training::getCalories).max().orElse(0)` | 620 калорій |
| Ручне накопичення навантаження | `mapToDouble(Training::calculateLoad).summaryStatistics()` | 623.00 у.о. сумарно, 328.00 максимум |
| Цикл `StringBuilder.append(...)` | `map(format...).collect(joining())` | Незмінний детальний текст навантаження |

Обробка помилкових CSV-рядків зберігає цикл, щоб вихідні повідомлення, номери рядків та порядок залишилися без змін. Нові аналітичні запити не змінюють зовнішній звіт попередніх ЛР.

## 10. Тестування

Перші 34 тести належать ЛР № 1–3. У `TrainingStreamQueriesTest` додано 23 JUnit-тести для відбору (44/45 хв), відображення дистанцій, групування, пульсу (включно з невідомим), top-5, другого ключа компаратора, `N=0`, `N<0`, `N>size`, знайденого/відсутнього/повторного ключа Optional, порожнього набору, `distinct`, рівності, відсутності мутацій і регресійної сумісності. **Фактично перевірено 01.12.2026:** `./mvnw clean verify` — 57 JUnit-тестів, 0 failures, 0 errors, 0 skipped. `BUILD SUCCESS`, SpotBugs — 0 дефектів. Скриншот результату збережено.

Контрольний демонстраційний набір із **8 тренувань** має дубльовану дату `2026-09-10`, дві дистанції `8.5 км`, один запис 30 хв, два по 45 хв і навчальні значення пульсу. Очікувано: фільтр повертає 7, статистика пульсу `count=8; sum=1068; min=92; max=165; avg=133.50`, top-5 у правильному порядку. Ці результати підтверджено локальним запуском виконуваного JAR та `TrainingStreamDemo` 01.12.2026.

## 11. Інфраструктура Maven / JAR / CI

Версія `4.0.0` задана **лише в `pom.xml`**. `--version` читає її з `Implementation-Version` маніфесту JAR. Збережено JUnit Jupiter 5, Maven Wrapper, SpotBugs 4.10.5.0, Maven Shade Plugin, `.github/workflows/ci.yml` з матрицею Ubuntu, Windows, macOS і публікацією виконуваного JAR.

```bash
./mvnw clean test
./mvnw clean verify
./mvnw clean package
java -jar target/maven-actions-hello-4.0.0-all.jar
java -jar target/maven-actions-hello-4.0.0-all.jar --version
java -cp target/maven-actions-hello-4.0.0-all.jar ua.lpnu.kzp.setup.TrainingLoadDemo
java -cp target/maven-actions-hello-4.0.0-all.jar ua.lpnu.kzp.setup.TrainingStreamDemo
```

**Фактичні результати 01.12.2026:** `./mvnw clean verify` — 57 тестів без помилок; SpotBugs — 0 дефектів; `BUILD SUCCESS`; запуск JAR версії `4.0.0`, `TrainingLoadDemo` та `TrainingStreamDemo` успішний. [GitHub Actions #47](https://github.com/StanislavPavlovuch/kzp-bouchyk/actions/runs/46663635492) — `success`, виконано матрицю Ubuntu, Windows, macOS. Опубліковано три JAR-артефакти: `jar-ubuntu-latest-47`, `jar-windows-latest-47`, `jar-macos-latest-47`.

## 12. Issues і Pull Request

Початково створено 8 Issues: [#25](https://github.com/StanislavPavlovuch/kzp-bouchyk/issues/25), [#26](https://github.com/StanislavPavlovuch/kzp-bouchyk/issues/26), [#27](https://github.com/StanislavPavlovuch/kzp-bouchyk/issues/27), [#28](https://github.com/StanislavPavlovuch/kzp-bouchyk/issues/28), [#29](https://github.com/StanislavPavlovuch/kzp-bouchyk/issues/29), [#30](https://github.com/StanislavPavlovuch/kzp-bouchyk/issues/30), [#31](https://github.com/StanislavPavlovuch/kzp-bouchyk/issues/31), [#32](https://github.com/StanislavPavlovuch/kzp-bouchyk/issues/32).

| Issue | Зміна | Перевірка |
|---|---|---|
| #25 | filter >= 45 хв | межа, порожній список |
| #26 | map дистанцій | порядок, дублікати |
| #27 | groupingBy, сума за видом | суми, групи |
| #28 | статистика пульсу | реальні в моделі значення, відсутні значення |
| #29 | top-5 | компаратор, межі N |
| #30 | Optional-пошук | наявний, відсутній, перший дубль |
| #31 | тести та регресійний рефакторинг | попередні 34 + нові |
| #32 | документація, CI, JAR, тег | зелений PR/CI |

Pull Request: [#33 — Lab04: Stream API queries, Optional, regression tests and CI](https://github.com/StanislavPavlovuch/kzp-bouchyk/pull/33). Опис містить `Closes #25`–`Closes #32`; задачі будуть закриті після merge. Перевірено [зелений CI #47](https://github.com/StanislavPavlovuch/kzp-bouchyk/actions/runs/46663635492) й три артефакти. Анотований тег `v4.0.0` публікується тільки після успішного злиття.

## 13. Порівняння реалізацій за читабельністю

Stream API краще відокремлює джерело, відбір, перетворення, сортування та агрегування. Окремі названі методи дозволяють тестувати кожний запит незалежно. Потоки не обов'язково коротші й швидші за цикли; для збереження конкретних повідомлень про хибні CSV-рядки цикл в `HelloApplication.buildReport` свідомо залишений. `parallelStream` і дворівневе групування — необов'язкові завдання із зірочкою, їх не включено.

## 14. Академічна доброчесність і використання ШІ

Під час роботи використано ChatGPT для аналізу методички, плану реалізації, підготовки варіантів коду й тестів, допомоги з помилками, документацією та GitHub. Роботу з локальним проєктом, інтеграцію, запуск і перевірку результатів виконано у VS Code; готові пропозиції ШІ перевіряються тестами та власним аналізом. Функціональні ролі: Manager (Issues), Developer (варіанти конвеєрів), Validator (крайові тести), DevOps (Maven/CI), Reviewer (сумісність/відсутність мутацій), Documenter (README/REPORT). Прийняті пропозиції: окремий клас запитів, потокові агрегатори, необов'язковий пульс без зміни CSV і `Optional`. Не застосовано завдання із зірочкою (`parallelStream`, дворівневе групування), оскільки вони не потрібні для рівня 3. Підтверджено 57 тестів і зелений CI.

## 15. Відповіді на контрольні питання

1. Колекція зберігає елементи, потік описує обчислення над джерелом.
2. Конвеєр: джерело, проміжні операції, кінцева операція.
3. Проміжні операції ліниві — до термінальної обчислення не починаються.
4. `filter` залишає елементи за `Predicate<T>`, який повертає boolean.
5. `map` повертає об'єктний потік, `mapToDouble` — числовий DoubleStream.
6. `distinct` залишає унікальні елементи згідно з `equals/hashCode`.
7. `sorted().limit(N)` вибирає перші N у загальному порядку; `limit(N).sorted()` упорядковує лише початкові N.
8. Кінцева операція запускає конвеєр і повертає значення або побічний результат.
9. `Collectors.joining` збирає рядки з роздільником/префіксом/суфіксом.
10. `groupingBy` формує карту за ключем-класифікатором.
11. Downstream `Collectors.summingDouble` накопичує суму всередині кожної групи.
12. `DoubleSummaryStatistics` містить count, sum, min, max, average.
13. Для порожнього DoubleSummaryStatistics count=0, sum=0, min=+Infinity, max=-Infinity; їх слід трактувати окремо.
14. Компаратор складається з `comparingDouble`, `reversed`, `thenComparing`.
15. `reversed` слід застосувати до головного критерію до `thenComparing`, інакше розвернуться обидва.
16. `Optional` явно показує, що пошук може не знайти результат, замість повернення null.
17. `orElse` дає запасне значення, `orElseThrow` кидає виняток, `ifPresent` виконує дію лише за наявності.
18. Зовнішній змінний список у `forEach` створює побічний ефект та ускладнює тестування/паралельність.
19. Потрібно перевірити результат і порядок, суми, порожній вхід, дублікати, межі, Optional та відсутність мутації.
20. Паралельний потік виправданий на великих незалежних задачах після вимірювання; на малих даних може бути повільнішим.

## 16. Висновки

На основі поліморфної моделі ЛР №3 підготовлено декларативні методи Stream API: відбір, перетворення, групування, статистику та top-N, а також Optional-пошук. Вхідний формат і базові результати збережено. Локальні 57 JUnit-тестів, SpotBugs та CI на трьох ОС завершилися успішно, JAR-артефакти опубліковані. Для фінального Word/PDF-звіту використовується академічне оформлення ЛР №2–3 (Times New Roman 14, титулка, скриншоти й активні посилання).
