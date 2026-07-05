# Phase 3 — Multi-part Coding Ladder (~35 min, GRADED — ~75% of your grade)

> **Format (v3 doc):** One domain scenario, multiple classes, 3–5 escalating parts. Interviewer walks you forward. Fix bug → extend → follow-up.
>
> **Golden rules (v3 doc direct quotes):**
> - *"Assume the test cases are correct unless specified otherwise. Fix the production code — not the tests."*
> - *"If the environment allows, run the code first before reading everything. The stack trace and failing assertion usually point you to the exact method/line."*

---

## Files in this folder

| File | Purpose | Priority |
|------|---------|:--------:|
| `00_README.md` | This — discipline + technique | Read first |
| `01_STOCK_PRICE_LADDER.md` | **v3 doc VERBATIM 5-part stock ladder + full solutions + tests** | 🔴 **HIGHEST — this IS your problem** |
| `02_WORKBOOK_PROBLEMS.md` | v2 doc's 3: Obstacle Course, Gym Membership, Toll Log | 🔴 High — practice these ladder shapes |
| `03_MOST_ASKED_GEMINI.md` | Gemini top-5: Credit/Debit, Backend API, Badge Access, Subdomain, Student Enrollment | 🟡 Medium |
| `04_patterns_and_ds.md` | The 4 dominant Karat patterns (Hash aggregation / sliding window / state machine / matrix) | Reference |
| `05_sample_problems.md` | 10 fresh ladder practice problems | 🟡 Sunday drill |
| `06_CHEAT_SHEET.md` | Mon-morning drill | Mon 11 AM |

---

## The 35-minute budget

| Minutes | Activity | Talk-out-loud script |
|:-------:|----------|----------------------|
| 0–5 | Read every class aloud | *"Entity is X — fields A, B, C. Container is Y — holds a List. Aggregator is Z."* |
| 5–7 | Read failing test data | *"Test expects N, we got M. The failing input has property P — that's the hint."* |
| 7–10 | Dry-run the buggy method | *"The stream/loop doesn't handle P. Fix: add filter/guard/init."* |
| 10–13 | Apply fix + add a test | Run all tests. Confirm green. |
| 13–20 | Part 2 (extension) | Voice contract in one sentence before typing. |
| 20–35 | Part 3 or follow-up | Only if Parts 1 & 2 are green. State approach even if you don't finish coding. |

**If you find yourself at minute 30 with Part 3 blank:** say *"I have 5 minutes left. Let me describe the approach for Part 3 out loud rather than write incomplete code."* This is graded positively.

---

## Behaviors the interviewer scores

- ✅ Reading test data aloud.
- ✅ Naming the bug pattern in one sentence.
- ✅ Adding a test after the fix.
- ✅ Voicing complexity ("this is O(n·m)").
- ✅ When stuck: asking a targeted question, never sitting silent.
- ❌ Silent debugging (interviewer can't score what you don't say).
- ❌ Rewriting whole methods when you should patch.
- ❌ Editing the test.
- ❌ Chasing Part 3 while Parts 1 & 2 are broken.

---

## Common pattern shape — recognize this triple in <10 seconds

Every Karat multi-part problem has three slots:

| Slot | Cue words | Bug lives here? |
|------|-----------|:---------------:|
| **Entity** (value class) | fields, equals, hashCode | rarely |
| **Container** (state + flag) | holds List<Entity>, tracks status | rarely |
| **Aggregator** (stat method) | methods like `getMaxPrice`, `personalBest`, `countJourneys` | **almost always** |

Bug is almost always: *missing filter, wrong filter, missing init, wrong field*, NOT syntax.

**Your Stock Price ladder Part 1 bug:** `StockPriceList` constructor doesn't add the initial `StockPrice` to `priceList`. That's the "missing init in constructor" pattern.

---

## The 4 dominant Karat patterns (per Gemini + WebSearch)

Verified via WebSearch: HashMap/frequency counting = ~40%+ of Karat problems. Also common: sliding window, state machine, matrix.

1. **String parsing + HashMap aggregation** (Badge Access, Subdomain Visit Count).
2. **State machine per key** (Toll Log — v2 doc).
3. **Sliding window** (max/min over range, first N events).
4. **2D matrix coordinates** (bounding box, sudoku verify).

**Details in [`04_patterns_and_ds.md`](./04_patterns_and_ds.md).**

---

## Study directive

**Study 2 (Sun 1–5 PM):** `01_STOCK_PRICE_LADDER.md` — write from BLANK EDITOR twice. Do not copy-paste. Run tests mentally. **This is the most-important 4 hours of your prep.**

**Study 3 (Sun 6–9 PM):** `02_WORKBOOK_PROBLEMS.md` — write each of the 3 workbook problems from blank editor, 30 min each.

**Study 7 (Mon 10–11 AM):** skim `03_MOST_ASKED_GEMINI.md` — Badge Access + Subdomain. Recognise the aggregation pattern.

**Study 8 (Mon 11 AM – 12 PM):** `06_CHEAT_SHEET.md` only.

[→ 01_STOCK_PRICE_LADDER.md](./01_STOCK_PRICE_LADDER.md)
