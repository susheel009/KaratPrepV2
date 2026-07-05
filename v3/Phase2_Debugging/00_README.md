# Phase 2 — Debugging Snippets (~10 min, GRADED)

> **Format (v3 doc):** Interviewer pastes a 15–20 line Java snippet with failing JUnit tests. You have ~2 min per snippet. Locate + patch the specific logical trap.
>
> **Golden rule (direct quote from v3 doc):** *"Assume the test cases are correct unless specified otherwise. Fix the production code — not the tests."*

---

## Files in this folder

| File | Purpose | Priority |
|------|---------|:--------:|
| `00_README.md` | This — discipline + technique | Read first |
| `01_ACTUAL_INTERVIEW_QUESTIONS.md` | The 2 Qs from your v3 doc VERBATIM + full solutions | 🔴 **Highest** |
| `02_WORKBOOK_QUESTIONS.md` | 10 Qs from v2 workbook doc + solutions | 🔴 High |
| `03_MOST_ASKED_GEMINI.md` | Gemini top-10 with sources + full solutions | 🟡 Medium |
| `04_concepts_prioritized.md` | Concept depth for the traps | Reference |
| `05_sample_problems.md` | 23 fresh practice problems for drill | 🟡 Drill on Sunday |
| `06_CHEAT_SHEET.md` | Mon-morning speed drill | Mon 11 AM |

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

## Study directive

**Study 1 (Sun 9 AM – 12 PM):**
1. `01_ACTUAL_INTERVIEW_QUESTIONS.md` — Q1, Q2. Solve aloud. **10 min each max.**
2. `02_WORKBOOK_QUESTIONS.md` — all 10. Solve aloud. Timer: 90 sec each. **~15 min total.**
3. `03_MOST_ASKED_GEMINI.md` — top 10 Gemini snippets. Skim, do the ones that surprise you.
4. `05_sample_problems.md` — pick any 5 unfamiliar patterns from the 23, work them.

**Study 5 (Sun 10–10:45 PM):** speed drill on the ones you fumbled in Study 1.

**Study 6 (Mon 7–10 AM):** verbal rehearsal — read each problem aloud, state 3-step answer. Cover solutions.

**Study 8 (Mon 11 AM – 12 PM):** `06_CHEAT_SHEET.md` only.

[→ 01_ACTUAL_INTERVIEW_QUESTIONS.md](./01_ACTUAL_INTERVIEW_QUESTIONS.md)
