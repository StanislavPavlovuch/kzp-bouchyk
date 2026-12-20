# КЗП — Python (ЛР №6–7, варіант 2)

Незалежний Python-проєкт у гілці `python/main`. Java ЛР №1–5 залишаються
в [окремій гілці main](https://github.com/StanislavPavlovuch/kzp-bouchyk/tree/main).
ЛР №7 розробляється у `python/lab07` з PR до `python/main`.

- [Python-пакет та запуск](python/README.md)
- [REPORT ЛР №7](python/REPORT.md)
- [Архівний REPORT ЛР №6](python/REPORT_LAB06.md)
- [Скриншоти ЛР №7](python/SCREENSHOTS_LAB07.md)

## macOS / VS Code

У наявній папці KZP, якщо `git status` чистий:

```bash
cd ~/Documents/KZP
git fetch origin
git switch python/lab07
git pull --ff-only origin python/lab07
bash setup_python.sh
bash run_lab07.sh
```

Після прийняття PR основна Python-гілка — `python/main`. Не зливати її до Java main.
