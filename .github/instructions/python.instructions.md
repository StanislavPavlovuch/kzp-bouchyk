---
applyTo: "python/**/*.py"
---

# Python — спільні правила КЗП

- ЛР №6–7, варіант №2: «Спортивні тренування», 3-й рівень складності.
- Python >=3.11; українські docstrings, зрозуміла термінологія.
- CSV: `date,kind,duration,distance,pulse`, кодування UTF-8, `newline=""`.
- Не змінювати Java `src/`, Maven `pom.xml` або `.github/workflows/ci.yml`.
- Жодних секретів, абсолютних шляхів, сторонніх залежностей без пояснення.
- Перед PR: pytest, ruff check, ruff format --check, wheel та CLI.
- ШІ — консультант; студент перевіряє код і достовірно описує внесок у REPORT.
