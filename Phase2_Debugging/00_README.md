# Phase 2 — Debugging Snippets (~10 min, graded — ~20% of the screen)

[← All phases](../README.md) · [Phase 1](../Phase1_Rapidfire/00_README.md) · [Phase 3](../Phase3_Multipart/00_README.md)

> **Format:** the interviewer pastes a 15–20 line Java snippet (sometimes with a failing test). ~2 minutes each: locate and patch the specific logical trap. Small slice of the score, but a fast way to look sharp.
>
> **Golden rule:** the test cases are correct — fix the production code, not the tests.

## The 3-beat answering discipline (every snippet)

```
1. COMPILES?         Yes / No — say this FIRST. ~1 in 5 Karat snippets does not compile.
2. OUTPUT / EXCEPTION Exact string, or the exact exception class name.
3. MECHANISM          Precise vocabulary: intern pool, Integer cache, effectively final,
                      autoboxing, fail-fast iterator, left-to-right associativity, JMM…
```
Give the **fix** only if asked — one line, never a lecture.

## Files in this folder

| File | What it is |
|------|-----------|
| `00_README.md` | This — discipline + technique |
| [`01_concepts.md`](./01_concepts.md) | The traps to recognize (Integer cache, effectively final, hashCode/equals, CME…). Read if a snippet stumps you. |
| [`02_question_bank.md`](./02_question_bank.md) | All snippets, **questions only**, tagged 🔴 Past Interview / 🟡 Sample |
| [`03_solutions.md`](./03_solutions.md) | Compiles?/Output/Mechanism/Fix for every item |
| [`04_cheat_sheet.md`](./04_cheat_sheet.md) | Rapid pre-interview recall |
| [`java/`](./java) | Runnable "predict the output" drivers — predict, then run to check |

## How to practise

1. Skim [`01_concepts.md`](./01_concepts.md) once so you can *name* the traps.
2. Work [`02_question_bank.md`](./02_question_bank.md) Part A by running each `java/*.java` driver: predict every printed line, then run (`javac X.java && java X`).
3. Do Part B ("does it compile?") and Part C (concept) on paper.
4. Check yourself against [`03_solutions.md`](./03_solutions.md); drill anything you missed.

## Common failure modes

❌ Predicting output for code that doesn't compile · saying "throws an exception" without the class name · "the map key thing" instead of "hashCode/equals contract" · fixing the test · rewriting the whole method instead of patching the one line.

[→ Start with 01_concepts.md](./01_concepts.md)
