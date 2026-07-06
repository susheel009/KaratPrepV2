# Phase 2 — Debugging Snippets (~10 min, GRADED)

> **Format (v3 doc):** Interviewer pastes a 15-20 line Java snippet with failing JUnit tests. You have ~2 min per snippet. Locate + patch the specific logical trap.
>
> **Golden rule (direct quote from v3 doc):** *"Assume the test cases are correct unless specified otherwise. Fix the production code — not the tests."*

---

## Reading order — LEARN → APPLY → DRILL → REVIEW

```
    Learn                    Apply                     Drill                  Review
      │                        │                          │                     │
      ▼                        ▼                          ▼                     ▼
  ┌────────┐             ┌────────┐              ┌────────┐            ┌────────┐
  │   01   │ ─────────►  │   02   │ ────────►    │   03   │ ────────►  │   04   │
  │concept │             │ actual │              │workbook│            │ Gemini │
  │  s     │             │        │              │        │            │        │
  └────────┘             └────────┘              └────────┘            └────────┘
                                                     │
                                                     ▼
                                              ┌────────┐            ┌────────┐
                                              │   05   │ ────────►  │   06   │
                                              │ sample │            │ cheat  │
                                              │problems│            │ sheet  │
                                              └────────┘            └────────┘
```

## Files in this folder

| # | File | Purpose | Priority |
|:-:|------|---------|:--------:|
| 00 | `00_README.md` | This — discipline + technique | Read first |
| 01 | **`01_concepts_prioritized.md`** | The traps you need to recognize (Integer cache, effectively final, race, etc.) | 🔴 **Study first** |
| 02 | `02_ACTUAL_INTERVIEW_QUESTIONS.md` | The 2 Qs from your v3 doc VERBATIM + full solutions | 🔴 **Highest** |
| 03 | `03_WORKBOOK_QUESTIONS.md` | 10 Qs from v2 workbook doc + solutions | 🔴 High |
| 04 | `04_MOST_ASKED_GEMINI.md` | Gemini top-10 with sources + full solutions | 🟡 Medium |
| 05 | `05_sample_problems.md` | 23 fresh practice problems for drill | 🟡 Sunday drill |
| 06 | `06_CHEAT_SHEET.md` | Mon-morning speed drill | Mon 11 AM |

**Why this order:** you can't recognize a bug you haven't named. Concepts first (`01`) gives you the vocabulary. Then you apply that vocabulary against real questions (`02` — your actual doc questions, `03` — workbook, `04` — Gemini top-10). Only then does drilling (`05`) build fluency. Cheat sheet (`06`) is Mon-morning recall.

---

## The 3-step answering discipline (every snippet, no exceptions)

```
Step 1 — COMPILES?     Yes / No. Say this FIRST. About 20% of Karat snippets don't compile.
Step 2 — OUTPUT/EXCEPTION.  Exact string OR exact exception class name.
Step 3 — MECHANISM.    Precise vocabulary: intern pool, Integer cache, effectively final,
                        JMM, autoboxing, left-to-right associativity, etc.
```

Bonus (only if asked): **FIX** — one-liner. Never lecture.

---

## v3-doc time-saver tip (direct quote)

> *"If the environment allows, run the code first before reading everything. The stack trace and failing assertion usually point you to the exact method/line so you can focus on the bug immediately."*

**Translation:** press "Run" first. Read the stack trace. It tells you which line + which exception. Then examine only the code path.

---

## Common failure modes

- ❌ Predicting output for code that doesn't compile.
- ❌ Saying "throws an exception" without naming the class.
- ❌ Saying "the map key thing" instead of "hashCode/equals contract violation".
- ❌ Fixing the test instead of the code.
- ❌ Rewriting the whole method instead of patching the specific bug.
- ❌ Not thinking about the JMM when threads are involved.

---

## Study directive (updated for the new order)

**Round 1 — Learn:** `01_concepts_prioritized.md`. Read once. Voice the trap names aloud (Integer cache, effectively final, race condition, etc.).

**Round 2 — Apply:** `02_ACTUAL_INTERVIEW_QUESTIONS.md`. Solve Q1 and Q2 aloud, timer 10 min each.

**Round 3 — Practice:** `03_WORKBOOK_QUESTIONS.md`. All 10, timer 90 sec each.

**Round 4 — Explore:** `04_MOST_ASKED_GEMINI.md`. Skim; solve any that surprise you.

**Round 5 — Drill:** `05_sample_problems.md`. Pick 5 unfamiliar patterns; work them.

**Round 6 — Recall:** `06_CHEAT_SHEET.md`. Mon 11 AM. Cover → say aloud → uncover.

[→ 01_concepts_prioritized.md](./01_concepts_prioritized.md)
