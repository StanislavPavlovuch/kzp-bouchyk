# GitHub Issues і PR для ЛР №6 (підготовлені чернетки)

Ці Issues **ще не створені**: відкрий `Issues` у наявному репозиторії
`StanislavPavlovuch/kzp-bouchyk` і створи їх *до* публікації відповідних комітів.

| Мітка | Назва Issue | Критерій готовності |
|---|---|---|
| infra | Lab06: Python package, venv і pyproject.toml | editable installation і wheel проходять |
| feature | Lab06: CSV loader і DataError | валідні/хибні дані й номер рядка перевірені |
| feature | Lab06: filter, grouping, unique kinds, metrics | усі аналітичні тести зелені |
| feature | Lab06: deterministic UTF-8 report і CLI | good/bad CLI-коди та golden-файл |
| test | Lab06: pytest та регресійні випадки | локальний pytest зелений |
| infra | Lab06: Ruff, cross-platform CI і wheel | 3 зелені job і 3 wheel artifacts |
| docs | Lab06: README, REPORT, screenshots | команди, результати, AI-внесок і PR |

PR: `Lab06: sports training CSV analytics, packaging and cross-platform CI`.
В описі мають бути посилання на справжні Issue через `Closes #N`, локальний pytest,
ruff, `--version`, успішний/помилковий CLI, посилання на три CI job та 3 wheel.

Після merge `git switch main && git pull --ff-only origin main`, а тоді
`git tag -a v6.0.0 -m "KZP Lab06 Python" && git push origin v6.0.0`.
**Тег створювати лише після фактичного успішного merge.**
