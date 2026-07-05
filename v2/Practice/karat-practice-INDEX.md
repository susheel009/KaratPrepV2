# Citi/Karat Java Practice — Master Index

**Start here** if you're prepping for the Citi Karat Java screen. This folder is organised in two tiers:

1. **Canonical material** — the exact questions reported from the workbook. Study these first.
2. **Supplementary drills** — 33 look-alike problems (23 debugging + 10 ladder) covering the same patterns with different content. Use as extra reps once the canonical set is solid.

**Overall interview structure** — see [`../00_INTERVIEW_STRUCTURE.md`](../00_INTERVIEW_STRUCTURE.md).

---

## Tier 1 — Canonical Karat material (start here)

| Doc | What's in it | When to use it | Link |
|-----|--------------|----------------|:----:|
| **Interview structure** | The 4 phases (Intro 5m / Quick-fire 5m / Debugging 10m / Multi-class 40m). Timing, per-phase strategy, day-before checklist. | Read first, before anything else. | [📖 Open](../00_INTERVIEW_STRUCTURE.md) |
| **Phase 2 — Quick-fire drill (10 concepts)** | The 10 conceptual Qs (checked/unchecked, `final`, PECS, map keys, threading, shallow/deep, try-with-resources, `==`/equals). 3-beat answer template. | ~1 week out and again the day before. Drill until each answer takes ≤30 sec. | [📖 Open](karat-phase2-quickfire.md) |
| **Phase 3 — Canonical 10 snippets** | The 10 exact single-class Phase 3 questions with verbatim code + output + mechanism. | Days 3–5. Predict aloud, no execution. Time yourself. | [📖 Open](karat-phase3-canonical.md) |
| **Phase 4 — Canonical 3 problems** | Obstacle Course (5 parts, Monte-Carlo), Gym Membership (3 parts), Highway Toll Log (3 parts). Verbatim starter code + full solutions. | Days 3–6. Write each from a blank editor under a 35-min timer. | [📖 Open](karat-phase4-canonical.md) |

**All canonical solutions live in [`karat-solutions.md`](karat-solutions.md)** — Phase 3 Q1–Q10 and Phase 4 P1–P3 sections. Do not peek until you've made an attempt.

---

## Tier 2 — Supplementary drills

Additional look-alike problems in the same style as the canonical set. Use as extra reps to catch pattern-recognition gaps once you've done the canonical set.

**Quick navigation:** [Debugging Problems](#debugging-problems-reference) | [Ladder Problems](#ladder-problems-reference) | [Solutions](#solutions-reference)

| Document | What's in it | When to use it | Quick Link |
|---|---|---|---|
| **Debugging Problems** | 23 predict-the-output / find-the-bug snippets covering the same trap categories as the canonical 10 | After Phase 3 canonical is solid. 25 seconds per problem, no code execution. | [📖 Open](karat-debugging-problems.md) |
| **Ladder Problems** | 10 OOP debug-and-extend exercises (Course/Run/RunCollection style) — direct structural variants of the 3 canonical problems | After Phase 4 canonical is solid. 35-min timer per problem; talk out loud; run the tests. | [📖 Open](karat-ladder-problems.md) |
| **Solutions** | Full answers to all supplementary drills (also the canonical set) | Only after attempting. | [📖 Open](karat-solutions.md) |

## Rules of Engagement

1. **No Copilot. No IntelliJ autocomplete. No ChatGPT.** Use a plain text editor or the Karat "Carrot Studio" playground if they sent a link.
2. **Talk out loud the entire time.** Even alone. Especially alone.
3. **For debugging problems**: predict output before running. State the mechanism with exact terminology. Name the exact exception class.
4. **For ladder / multi-class problems**: read the entire codebase before touching anything. Read the failing test data — it's a hint. Dry-run line by line.
5. **Time discipline**: 25–30 seconds per debugging problem in your head; 35 minutes per ladder problem with the test suite.

## Mapping Back to the Karat Question Bank

Patterns confirmed from real Citi/Karat candidate reports (see `Karat Java Study Guide - Phase 3 and 4.docx`):

| Pattern from question bank | Canonical (Tier 1) | Supplementary (Tier 2) |
|---|---|---|
| Mutable default argument (Java: shared static list) | [Phase 3 Q1](karat-phase3-canonical.md#41-q1--shared-mutable-state-static-list) | DBG-01 |
| String + int concatenation | [Phase 3 Q2](karat-phase3-canonical.md#42-q2--string-concatenation-with-numbers) | DBG-05 |
| Lambda closure / effectively final | [Phase 3 Q3](karat-phase3-canonical.md#43-q3--lambda-capturing-a-loop-variable) | DBG-08 |
| `==` vs `.equals` / Integer cache | [Phase 3 Q4](karat-phase3-canonical.md#44-q4---vs-equals--string-pool-and-integer-cache) | DBG-02, DBG-03 |
| `printf` missing args | [Phase 3 Q5](karat-phase3-canonical.md#45-q5--printf-with-wrong-number-of-format-specifiers) | DBG-06 |
| Unterminated string | [Phase 3 Q6](karat-phase3-canonical.md#46-q6--unterminated-string-literal) | — |
| Primitive vs reference assignment | [Phase 3 Q7](karat-phase3-canonical.md#47-q7--primitive-vs-reference-assignment) | — |
| For-loop → Stream / list comprehension | [Phase 3 Q8](karat-phase3-canonical.md#48-q8--convert-a-for-loop-into-a-stream) | DBG-18 |
| Captured mutation vs reassignment | [Phase 3 Q9](karat-phase3-canonical.md#49-q9--lambda-captured-collections) | DBG-08 |
| Threading race on `int++` | [Phase 3 Q10](karat-phase3-canonical.md#410-q10--threading-race-condition) | DBG-20, LADDER-09 |
| `final` keyword usage | [Phase 2 §4.2](karat-phase2-quickfire.md#42-uses-of-final) | DBG-19 |
| Generics wildcards (PECS) | [Phase 2 §4.3](karat-phase2-quickfire.md#43-generics-wildcards---extends-t-vs--super-t-pecs) | DBG-22 |
| Map keys mutability | [Phase 2 §4.4](karat-phase2-quickfire.md#44-map-key-mutability) | DBG-23 |
| Shallow vs deep copy | [Phase 2 §4.8](karat-phase2-quickfire.md#48-shallow-vs-deep-copy) | DBG-14 |
| Try-with-resources | [Phase 2 §4.9](karat-phase2-quickfire.md#49-try-with-resources) | DBG-09 |
| Obstacle course multi-part | [Phase 4 §4.1](karat-phase4-canonical.md#41-obstacle-course-runcollection--5-parts) | LADDER-01, LADDER-04, LADDER-10 |
| Gym membership multi-part | [Phase 4 §4.2](karat-phase4-canonical.md#42-gym-membership--3-parts) | LADDER-02, LADDER-05, LADDER-09 |
| Highway toll log | [Phase 4 §4.3](karat-phase4-canonical.md#43-highway-toll-log-countjourneys--3-parts) | LADDER-06 |

---

## Debugging Problems Reference (supplementary)

**23 predict-the-output & find-the-bug problems** — all in [`karat-debugging-problems.md`](karat-debugging-problems.md). Some snippets do not compile; always answer **Compiles? → Output / Exception → Mechanism**.

| # | Problem | Pattern | Link |
|:---:|---|---|:---:|
| 1 | Default Field Aliases Static | Reference aliasing via default field initialiser | [→ DBG-01](karat-debugging-problems.md#dbg-01--default-field-aliases-static) |
| 2 | Boxing, Cache, and `==` | Integer cache + reference-vs-primitive `==` | [→ DBG-02](karat-debugging-problems.md#dbg-02--boxing-cache-and-) |
| 3 | Constant Folding in the Pool | Compile-time vs runtime string concat | [→ DBG-03](karat-debugging-problems.md#dbg-03--constant-folding-in-the-pool) |
| 4 | Map `compute` on Missing Key | `compute` vs `computeIfAbsent` + autobox NPE | [→ DBG-04](karat-debugging-problems.md#dbg-04--map-compute-on-missing-key) |
| 5 | `char` Arithmetic in Concat | `+` precedence + char→int promotion | [→ DBG-05](karat-debugging-problems.md#dbg-05--char-arithmetic-in-concat) |
| 6 | Format String Argument Count | `MissingFormatArgumentException` + positional | [→ DBG-06](karat-debugging-problems.md#dbg-06--format-string-argument-count) |
| 7 | `removeIf` vs Map Iteration | False-confidence CME | [→ DBG-07](karat-debugging-problems.md#dbg-07--removeif-vs-map-iteration) |
| 8 | Two Loops, One Capture Bug | Enhanced-for vs accumulator capture (compile error) | [→ DBG-08](karat-debugging-problems.md#dbg-08--two-loops-one-capture-bug) |
| 9 | Resource Constructor Throws | Partial-init close skipping | [→ DBG-09](karat-debugging-problems.md#dbg-09--resource-constructor-throws) |
| 10 | `finally` Mutates Through Reference | Return value snapshot vs alias mutation | [→ DBG-10](karat-debugging-problems.md#dbg-10--finally-mutates-through-reference) |
| 11 | Switch with Two Missing Breaks | Fall-through accumulation | [→ DBG-11](karat-debugging-problems.md#dbg-11--switch-with-two-missing-breaks) |
| 12 | Overflow, Promotion, Precedence | `int+1L` vs `int+int` widening | [→ DBG-12](karat-debugging-problems.md#dbg-12--overflow-promotion-precedence) |
| 13 | NaN, Infinity, BigDecimal | IEEE 754 corners + BigDecimal scale | [→ DBG-13](karat-debugging-problems.md#dbg-13--nan-infinity-bigdecimal) |
| 14 | `List.copyOf` is Not a Deep Copy | Immutable wrapper + shared references | [→ DBG-14](karat-debugging-problems.md#dbg-14--listcopyof-is-not-a-deep-copy) |
| 15 | `Arrays.asList(int[])` | Varargs + primitive array trap | [→ DBG-15](karat-debugging-problems.md#dbg-15--arraysaslistint) |
| 16 | Field Hiding + Static Hiding | Compile-time field/static dispatch | [→ DBG-16](karat-debugging-problems.md#dbg-16--field-hiding--static-hiding) |
| 17 | Split with Regex Metachars | Unescaped `.` and trailing-empty rule | [→ DBG-17](karat-debugging-problems.md#dbg-17--split-with-regex-metachars) |
| 18 | Reusing a Consumed Stream | `IllegalStateException` from second terminal op | [→ DBG-18](karat-debugging-problems.md#dbg-18--reusing-a-consumed-stream) |
| 19 | `final` Field Reassigned | Definite assignment of final fields (compile error) | [→ DBG-19](karat-debugging-problems.md#dbg-19--final-field-reassigned) |
| 20 | Double-Checked Locking | Missing `volatile` on singleton | [→ DBG-20](karat-debugging-problems.md#dbg-20--double-checked-locking) |
| 21 | parseInt Edge Cases | Sign, leading zero, hex, overflow | [→ DBG-21](karat-debugging-problems.md#dbg-21--parseint-edge-cases) |
| 22 | Generic `copy(src, dst)` | Wildcard inference failure (compile error) | [→ DBG-22](karat-debugging-problems.md#dbg-22--generic-copysrc-dst) |
| 23 | Record with a Mutable Component | `hashCode` mutation breaks lookup | [→ DBG-23](karat-debugging-problems.md#dbg-23--record-with-a-mutable-component) |

**~4 problems are compile errors** (DBG-08, DBG-19, DBG-22, plus DBG-04 throws at runtime). Always start with *does it compile?*

---

## Ladder Problems Reference (supplementary)

**10 OOP debug-and-extend exercises** — all in [`karat-ladder-problems.md`](karat-ladder-problems.md). Every problem is a structural variant of one of the 3 canonical Phase 4 problems.

| # | Problem | Canonical variant of | Bug Pattern | Extension | Link |
|:---:|---|---|---|---|:---:|
| 1 | Library Book Lending | Obstacle Course | Missing "returned" filter | Most-borrowed book | [→ LADDER-01](karat-ladder-problems.md#ladder-01--library-book-lending) |
| 2 | Restaurant Order History | Gym Membership | Wrong status filter (paid vs all) | Best-selling combo (parallel min/max) | [→ LADDER-02](karat-ladder-problems.md#ladder-02--restaurant-order-history) |
| 3 | Fitness Tracker | Obstacle Course | Wrong field aggregated | Average duration per exercise | [→ LADDER-03](karat-ladder-problems.md#ladder-03--fitness-tracker) |
| 4 | Flight Booking System | Obstacle Course | Missing seat-availability filter | Revenue by route | [→ LADDER-04](karat-ladder-problems.md#ladder-04--flight-booking-system) |
| 5 | Quiz Grading System | Gym Membership | Counts only one status (gym-membership-style) | Hardest question across attempts | [→ LADDER-05](karat-ladder-problems.md#ladder-05--quiz-grading-system) |
| 6 | Highway Journey Log | Toll Log | Includes incomplete journeys | Total distance per driver | [→ LADDER-06](karat-ladder-problems.md#ladder-06--highway-journey-log) |
| 7 | E-commerce Shopping Cart | Obstacle Course | Discount applied to wrong subset | Best price across carts | [→ LADDER-07](karat-ladder-problems.md#ladder-07--e-commerce-shopping-cart) |
| 8 | Music Streaming History | Obstacle Course | Missing finished-track filter | Top genre per user | [→ LADDER-08](karat-ladder-problems.md#ladder-08--music-streaming-history) |
| 9 | Bank Account Ledger | Gym Membership | Missing posted-status filter | Highest spending category | [→ LADDER-09](karat-ladder-problems.md#ladder-09--bank-account-ledger) |
| 10 | Hotel Reservations | Obstacle Course | Missing confirmed filter | Probability simulation (`chanceOfPersonalBest` analog) | [→ LADDER-10](karat-ladder-problems.md#ladder-10--hotel-reservations--monte-carlo) |

---

## Solutions Reference

**Full worked solutions** — all in [`karat-solutions.md`](karat-solutions.md).

- **[Phase 3 canonical solutions (Q1–Q10)](karat-solutions.md#phase-3-canonical-solutions-q1q10)** — the workbook's own answers.
- **[Phase 4 canonical solutions (P1–P3)](karat-solutions.md#phase-4-canonical-solutions-p1p3)** — the workbook's own multi-part answers.
- **[Debugging Solutions (DBG-01…DBG-23)](karat-solutions.md#debugging-solutions)** — output + mechanism + exception class + fix for each supplementary DBG.
- **[Ladder Solutions (LADDER-01…LADDER-10)](karat-solutions.md#ladder-solutions)** — bug location, root cause, Task 1 fix, Task 2 + Task 3 implementations for each supplementary LADDER.

---

## Recommended Practice Schedule — phased by interview round

Compressed from ~7 days out. Adjust to your calendar.

**T-7 to T-4 (foundation).** Read study files [`01`](../01_concurrency.md), [`02`](../02_collections.md), [`03`](../03_oop_language.md), [`04`](../04_exceptions.md), [`05`](../05_strings.md), [`06`](../06_java8_plus.md). These back all Phase 2/3 material.

**T-3 (Phase 2 drill).** Work through [`karat-phase2-quickfire.md`](karat-phase2-quickfire.md). Say every answer aloud in 30 sec. Do it twice.

**T-3 to T-2 (Phase 3 drill).** Work through [`karat-phase3-canonical.md`](karat-phase3-canonical.md). Predict / mechanism / fix for all 10 Qs. Then rip through 8–10 supplementary DBG problems from [`karat-debugging-problems.md`](karat-debugging-problems.md) — 25 sec per problem in your head.

**T-2 to T-1 (Phase 4 drill).** Work through all three canonical problems in [`karat-phase4-canonical.md`](karat-phase4-canonical.md) from a blank editor. 35-min timer per problem. Do at least one ladder variant from [`karat-ladder-problems.md`](karat-ladder-problems.md) that matches the canonical you felt weakest on.

**T-1 (day before).** Cheat-sheet reps only. Do not learn new material.
- [Phase 2 §7 Cheat Sheet](karat-phase2-quickfire.md#7-cheat-sheet--rapid-fire-qa)
- [Phase 3 §7 Cheat Sheet](karat-phase3-canonical.md#7-cheat-sheet--rapid-fire-qa)
- [Phase 4 §7 Cheat Sheet](karat-phase4-canonical.md#7-cheat-sheet--rapid-fire-qa)
- Skim [`../00_INTERVIEW_STRUCTURE.md`](../00_INTERVIEW_STRUCTURE.md).

**T-0 (interview day, 15 min before).** Only the Phase 2/3 concept tables in [`../00_INTERVIEW_STRUCTURE.md`](../00_INTERVIEW_STRUCTURE.md). Close the laptop for 5 min. Breathe.

## What Each Problem Tests

Every canonical Phase 3 snippet tags the **pattern category** so you know which Java mechanism is being probed. Recognise the category in 5 seconds; that's worth more than getting the exact output.

Every Phase 4 problem follows the same structure:
- Context paragraph (read it twice — wording is sometimes tricky).
- Three classes (entity + container + aggregator) plus a `Solution` test harness.
- **Part 1**: Fix the failing test (the bug is always one method that's logically wrong, not a syntax error).
- **Part 2**: Implement an extension method.
- **Part 3** (optional, time-permitting): Either a harder extension or a Monte-Carlo simulation.

Solving Part 1 + Part 2 reliably is enough to pass. Don't burn yourself out chasing Part 3.

Go.
