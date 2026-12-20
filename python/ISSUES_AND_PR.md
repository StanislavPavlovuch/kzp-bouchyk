# GitHub Issues і Pull Requests — Python ЛР №6 та №7

## Фактично виконано в ЛР №6

Issues [#42](https://github.com/StanislavPavlovuch/kzp-bouchyk/issues/42), [#43](https://github.com/StanislavPavlovuch/kzp-bouchyk/issues/43), [#44](https://github.com/StanislavPavlovuch/kzp-bouchyk/issues/44), [#45](https://github.com/StanislavPavlovuch/kzp-bouchyk/issues/45), [#46](https://github.com/StanislavPavlovuch/kzp-bouchyk/issues/46), [#47](https://github.com/StanislavPavlovuch/kzp-bouchyk/issues/47) — **Closed**.

- [PR #48](https://github.com/StanislavPavlovuch/kzp-bouchyk/pull/48): реалізація Python ЛР №6, Merged; історичний PR до `main` ще до розділення.
- [PR #49](https://github.com/StanislavPavlovuch/kzp-bouchyk/pull/49): фактичний REPORT, Merged; також до розділення.
- GitHub CI: pytest/Ruff/wheel на Ubuntu, macOS і Windows, успішний, 3 wheel artifacts.
- `v6.0.0` — опублікований історичний тег ЛР №6.
- Гілки організовано окремо за зауваженням викладача від 11.12.2026: `main` тільки Java; `python/main` тільки Python.

## Порядок для ЛР №7

```bash
cd ~/Documents/KZP
git fetch origin
git switch python/main
git pull --ff-only origin python/main
git switch -c python/lab07
```

Вносьте зміни **лише до Python-пакета**. Після `pytest`, Ruff і збірки wheel відкрийте PR `python/lab07` → **`python/main`**. Python CI повинен пройти на трьох ОС. Жодних PR Python-гілки в Java `main`.

## ЛР №7
Issues #51–#56 відкриті для окремої гілки python/lab07. PR спрямовується до python/main.
Детальна таблиця: REPORT.md; інструкція доказів — SCREENSHOTS_LAB07.md.
