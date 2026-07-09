# Phase 3 — Multipart Coding Ladder (~35 min, the biggest graded block)

[← All phases](../README.md) · [Phase 1](../Phase1_Rapidfire/00_README.md) · [Phase 2](../Phase2_Debugging/00_README.md)

> **Format:** one domain scenario, several classes, 3–5 escalating parts. The interviewer walks you forward: fix a bug → extend → follow-up. This is the largest slice of the score — spend your prep here.
>
> **Golden rules:** *the test cases are correct — fix the production code, not the tests.* If you can run the code, run it first: the stack trace points at the bug.

## Files in this folder

| File | What it is |
|------|-----------|
| `00_README.md` | This — discipline + timing |
| [`01_patterns_and_ds.md`](./01_patterns_and_ds.md) | The 4 dominant patterns (hash aggregation, state machine, sliding window, matrix) + data-structure cheatsheet. **Read first.** |
| [`02_question_bank.md`](./02_question_bank.md) | All problems, **statements only**, tagged 🔴 Past Interview / 🟡 Sample |
| [`03_solutions.md`](./03_solutions.md) | Worked solutions, kept separate from the questions |
| [`04_cheat_sheet.md`](./04_cheat_sheet.md) | Rapid pre-interview recall |
| [`java/problems/`](./java/problems) | Runnable, **bug present / parts stubbed** — practice in your IDE |
| [`java/solutions/`](./java/solutions) | Runnable reference answers (tests pass) |

## How to practise

1. Read [`01_patterns_and_ds.md`](./01_patterns_and_ds.md) once — you should recognize any Karat problem's shape in <10 s.
2. Pick a 🔴 problem from [`02_question_bank.md`](./02_question_bank.md). Open its `java/problems/<Name>.java` in an IDE (or `javac <Name>.java && java <Name>`). Tests fail.
3. **Blank-editor rule:** read the statement, then solve from the failing tests — don't peek at `java/solutions/` or `03_solutions.md` until you commit an answer.
4. Fix Part 1, run (green), then implement each extension in turn.
5. Compare with the solution; voice the pattern name and complexity aloud.

The five 🔴 problems have full runnable files. The 🟡 samples are md statements + solutions — read them for pattern breadth.

## The 35-minute budget

| Minutes | Activity |
|:-------:|----------|
| 0–5 | Read every class aloud (entity / container / aggregator) |
| 5–7 | Read the failing test data — it's the hint |
| 7–10 | Dry-run the buggy method; state the bug in one sentence |
| 10–13 | Fix + add a test; run to green |
| 13–20 | Part 2 (extension) — voice the contract before typing |
| 20–35 | Part 3 / follow-up — only once Parts 1 & 2 are green |

If Part 3 is still blank at minute 30: *"I have 5 minutes — let me describe the approach rather than write incomplete code."* That is graded positively.

## Common pattern shape — recognize this triple in <10 s

| Slot | Cue | Bug lives here? |
|------|-----|:---------------:|
| **Entity** (value class) | fields, equals/hashCode | rarely |
| **Container** (state + flag) | holds `List<Entity>`, tracks status | rarely |
| **Aggregator** (stat method) | `getMaxPrice`, `personalBest`, `countJourneys` | **almost always** |

The bug is almost always a *missing filter, wrong filter, missing init, or wrong field* — not syntax.

## Behaviours the interviewer scores

✅ Reading test data aloud · naming the bug in one sentence · adding a test after the fix · voicing complexity ("O(n·m)") · asking a targeted question when stuck.
❌ Silent debugging · rewriting whole methods instead of patching · editing the test · chasing Part 3 while Parts 1 & 2 are broken.

[→ Start with 01_patterns_and_ds.md](./01_patterns_and_ds.md)
