# CLAUDE.md — project rules for Karat Java Interview Prep

> **For Claude:** this file is your source of truth for how to work in this repo. It overrides conflicting instructions in memory or training. Re-read it when asked to "follow CLAUDE.md".

---

## 1. What this repo is

A **shared, practice-first study pack** for the Karat technical screen (Java) — a ~60-minute third-party screen used by Citi and others. It is meant to be handed to colleagues to prepare, so **nothing personal ships here** (no names, schedules, sleep/nutrition/feelings, dashboards, or trackers).

It is organized by the three graded phases, weighted the way the real screen is:

- `Phase1_Rapidfire/` — ~10 min, concept fluency (kept as a fast recall drill).
- `Phase2_Debugging/` — ~10 min, find/patch the trap (~20% of the screen).
- `Phase3_Multipart/` — ~35 min, the multi-class coding ladder. **This is the bulk of the score and the bulk of the material.**
- `panic_sheets/` — 1-page Spring & Kafka fallbacks. `mock_interviews/` — timed partner mocks.

## 2. Content conventions (HARD RULES)

1. **Questions and solutions are separate files.** Each phase has `02_question_bank.md` (statements/snippets only, no answers) and `03_solutions.md` (answers). Never put solutions in the bank.
2. **Every question is tagged by provenance**, so readers know how real it is:
   - **🔴 Past Interview** — reported from real Karat screens. Sub-source: `candidate-recalled`, `Citi Karat prep doc`, or `Citi Karat workbook`.
   - **🟡 Sample** — practice. Sub-source: `community most-asked` (Reddit / Blind / Glassdoor / LeetCode Discuss) or `fresh sample`.
   Do **not** reintroduce version labels like "v2 doc" / "v3 doc" — that branding was removed.
3. **Practice code lives in `.java` files, referenced from the markdown.**
   - Multipart: `java/problems/<Name>.java` (bug present, later parts stubbed, tests **fail**) paired with `java/solutions/<Name>.java` (fixed, tests **pass**).
   - Debugging: a few themed runnable drivers under `java/` that print actual output so a reader can "predict, then run". Snippets that intentionally don't compile stay inline in the bank.
   - Every `.java` file is self-contained, its `public class` matches the filename, has inline tests via a `check`/`expect` helper (no `-ea` needed), and runs on **JDK 17+** (`javac X.java && java X`).
4. **Keep Phase 1 rapid-fire as-is in structure** — it's a drill, not a rewrite target. Only fix links or de-personalize.

## 3. Accuracy bar (HARD RULE)

- Be maximally accurate. **If uncertain about anything, say so and verify with WebSearch before answering. Never guess.**
- For Java behaviour, **clarify version applicability** when it differs across Java 8 / 11 / 17 / 21 (e.g. virtual threads 21+, `synchronized` carrier pinning, records 16+, sealed classes 17+, text blocks 15+).
- Prefer precision over brevity; include the caveat when one is needed. Note where textbook theory diverges from real JVM/JIT behaviour (e.g. `volatile` reordering, `Thread.State` has no `RUNNING`, double-checked locking + JMM).

## 4. Writing / extending content

- When adding a **new problem**: statement → the right `02_question_bank.md` (with a 🔴/🟡 tag + source); answer → `03_solutions.md`; for multipart, a `java/problems` + `java/solutions` pair. Verify the pair compiles and that the problem's tests fail while the solution's pass.
- When explaining a **concept**, lead with the idea in plain language and a concrete example before the code — ground jargon (monitor, happens-before, memory barrier) before using it. Match the tone and depth gradient of the existing phase files.

## 5. Git conventions

- Default working branch: `develop`. `main` is published — don't push to it without explicit instruction.
- Never `--force`-push, never skip hooks (`--no-verify`), never push if a pre-commit hook fails.
- **Never `git add -A` or `git add .`** — always stage by path. `.claude/` is gitignored (local-only); never stage it.
- Commit messages: imperative, area-prefixed — e.g. `docs(phase3): add order-book sample`, `chore(java): fix TollLog parser`.

## 6. Tone

- Concise. The reader is comfortable with markdown; don't pad with summaries that restate the diff.
- For exploratory questions, give a 2–3 sentence recommendation with the trade-off before diving in. For task-style requests, say what you'll do in one line, do it, report back.

## 7. Repo layout snapshot

```
.
├── CLAUDE.md · README.md
├── Phase1_Rapidfire/   00_README, 01–06 depth, 07_MOST_ASKED_QUESTIONS, 08_CHEAT_SHEET
├── Phase2_Debugging/   00_README, 01_concepts, 02_question_bank, 03_solutions, 04_cheat_sheet, java/
├── Phase3_Multipart/   00_README, 01_patterns_and_ds, 02_question_bank, 03_solutions, 04_cheat_sheet,
│                        java/problems/, java/solutions/
├── panic_sheets/       spring_panic.md, kafka_panic.md
└── mock_interviews/    README + mock1–4
```
