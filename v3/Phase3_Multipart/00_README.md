# Phase 3 — Multi-part Coding Ladder (~35 min, GRADED — ~75% of your grade)

> **Format (v3 doc):** One domain scenario, multiple classes, 3-5 escalating parts. Interviewer walks you forward. Fix bug → extend → follow-up.
>
> **Golden rules (v3 doc direct quotes):**
> - *"Assume the test cases are correct unless specified otherwise. Fix the production code — not the tests."*
> - *"If the environment allows, run the code first before reading everything. The stack trace and failing assertion usually point you to the exact method/line."*

---

## Reading order — LEARN → APPLY → PRACTICE → REVIEW

```
    Learn                    Apply                     Practice              Drill              Review
      │                        │                          │                    │                  │
      ▼                        ▼                          ▼                    ▼                  ▼
  ┌────────┐            ┌────────┐              ┌────────┐          ┌────────┐          ┌────────┐
  │   01   │ ────────►  │   02   │ ─────────►   │   03   │ ───────► │   04   │ ───────► │   05   │
  │patterns│            │ STOCK  │              │workbook│          │ Gemini │          │ sample │
  │  + DS  │            │ PRICE  │              │        │          │        │          │problems│
  └────────┘            │(actual)│              └────────┘          └────────┘          └────────┘
                        └────────┘                                                             │
                                                                                               ▼
                                                                                        ┌────────┐
                                                                                        │   06   │
                                                                                        │ cheat  │
                                                                                        │ sheet  │
                                                                                        └────────┘
```

## Files in this folder

| # | File | Purpose | Priority |
|:-:|------|---------|:--------:|
| 00 | `00_README.md` | This — discipline + timing | Read first |
| 01 | **`01_patterns_and_ds.md`** | The 4 dominant Karat patterns + data-structure cheatsheet | 🔴 **Study first** |
| 02 | **`02_STOCK_PRICE_LADDER.md`** | **v3 doc VERBATIM 5-part ladder + full solutions + tests** | 🔴 **HIGHEST — this IS your problem** |
| 03 | `03_WORKBOOK_PROBLEMS.md` | v2 doc's 3: Obstacle Course, Gym Membership, Toll Log | 🔴 High |
| 04 | `04_MOST_ASKED_GEMINI.md` | Gemini top-5: Credit/Debit, Backend API, Badge Access, Subdomain, Student Enrollment | 🟡 Medium |
| 05 | `05_sample_problems.md` | 10 fresh ladder practice problems | 🟡 Sunday drill |
| 06 | `06_CHEAT_SHEET.md` | Mon-morning drill | Mon 11 AM |

**Why this order:** patterns first (`01`) so you can recognize the shape of any Karat problem in <10 sec. Then apply against your actual expected question (`02` — Stock Price ladder). Then practice on workbook (`03`) and Gemini top-5 (`04`). Drill fluency (`05`). Recall on Mon morning (`06`).

---

## The 35-minute budget

| Minutes | Activity | Talk-out-loud script |
|:-------:|----------|----------------------|
| 0-5 | Read every class aloud | *"Entity is X — fields A, B, C. Container is Y — holds a List. Aggregator is Z."* |
| 5-7 | Read failing test data | *"Test expects N, we got M. The failing input has property P — that's the hint."* |
| 7-10 | Dry-run the buggy method | *"The stream/loop doesn't handle P. Fix: add filter/guard/init."* |
| 10-13 | Apply fix + add a test | Run all tests. Confirm green. |
| 13-20 | Part 2 (extension) | Voice contract in one sentence before typing. |
| 20-35 | Part 3 or follow-up | Only if Parts 1 & 2 are green. State approach even if you don't finish coding. |

**If you find yourself at minute 30 with Part 3 blank:** say *"I have 5 minutes left. Let me describe the approach for Part 3 out loud rather than write incomplete code."* This is graded positively.

---

## Behaviors the interviewer scores

- ✅ Reading test data aloud.
- ✅ Naming the bug pattern in one sentence.
- ✅ Adding a test after the fix.
- ✅ Voicing complexity ("this is O(n·m)").
- ✅ When stuck: asking a targeted question, never sitting silent.
- ❌ Silent debugging.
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

## Study directive (updated for the new order)

**Round 1 — Learn patterns:** `01_patterns_and_ds.md`. Read once. Voice the 4 patterns aloud (hash aggregation, state machine, sliding window, matrix).

**Round 2 — Apply on the real one:** `02_STOCK_PRICE_LADDER.md`. Write from BLANK EDITOR twice. Do not copy-paste. Run tests mentally. **This is the most-important 4 hours of your prep.**

**Round 3 — Practice:** `03_WORKBOOK_PROBLEMS.md`. Write each of the 3 from blank editor, 30 min each.

**Round 4 — Skim:** `04_MOST_ASKED_GEMINI.md`. Focus on Badge Access + Subdomain. Recognize the aggregation pattern.

**Round 5 — Drill:** `05_sample_problems.md`. Pick 3, solve them.

**Round 6 — Recall:** `06_CHEAT_SHEET.md`. Mon 11 AM.

[→ 01_patterns_and_ds.md](./01_patterns_and_ds.md)
