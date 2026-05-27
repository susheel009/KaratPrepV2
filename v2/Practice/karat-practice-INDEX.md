# Citi/Karat Java Practice Set — Master Index

Three companion documents, designed for active practice under interview-like conditions.

**Quick navigation:** [Debugging Problems](#debugging-problems-reference) | [Ladder Problems](#ladder-problems-reference) | [Solutions](#solutions-reference)

## The Three Documents

| Document | What's in it | When to use it | Quick Link |
|---|---|---|---|
| **Debugging Problems** | 20 predict-the-output / find-the-bug snippets | Day 1–2: drill these aloud, no code execution | [📖 Open](karat-debugging-problems.md) |
| **Ladder Problems** | 10 OOP debug-and-extend exercises (Course/Run/RunCollection style) | Day 2–3: 35-min timer per problem, talk out loud, run the tests | [📖 Open](karat-ladder-problems.md) |
| **Solutions** | Full answers, mechanism explanations, exact exception names, extension implementations | Only after attempting — don't peek | [📖 Open](karat-solutions.md) |

## Rules of Engagement

1. **No Copilot. No IntelliJ autocomplete. No ChatGPT.** Use a plain text editor or the Carrot Studio playground if they sent a link.
2. **Talk out loud the entire time.** Even alone. Especially alone.
3. **For debugging problems**: predict output before running. State the mechanism with exact terminology. Name the exact exception class.
4. **For ladder problems**: read the entire codebase before touching anything. Read the failing test data — it's a hint. Dry-run line by line.
5. **Time discipline**: 25–30 seconds per debugging problem in your head; 35 minutes per ladder problem with the test suite.

## Mapping Back to the Karat Question Bank

Patterns confirmed from real Citi/Karat candidate reports (see `Karat_Question_Bank.xlsx`):

| Pattern from question bank | Covered in |
|---|---|
| Mutable default argument | DBG-01 (Java equivalent: shared mutable state) |
| String + int concatenation | DBG-05 |
| Lambda closure / late binding | DBG-08 |
| `is` vs `==` | DBG-03 (Java equivalent: `==` vs `.equals`) |
| Shallow vs deep copy | DBG-14 |
| Context manager (`with`) | DBG-09 (Java equivalent: try-with-resources) |
| List comprehension | DBG-18 (Java equivalent: streams) |
| Threading and CPU-bound | DBG-20 + LADDER-09 |
| `final` keyword usage | DBG-19 |
| Generics wildcards | DBG-22 |
| Map keys mutability | DBG-23 |
| Obstacle course bug fix | LADDER-01, LADDER-04, LADDER-07 (similar pattern of "missing filter on complete state") |
| `bestOfBests` aggregation | LADDER-02, LADDER-08 (similar "min/max per index across collection") |
| `chanceOfPersonalBest` simulation | LADDER-10 (Monte Carlo extension) |
| Gym membership "wrong filter" bug | LADDER-03, LADDER-05 |
| Highway journey log calculation | LADDER-06 (route/journey aggregation) |

---

## Debugging Problems Reference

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

## Ladder Problems Reference

**10 OOP debug-and-extend exercises** — all in [`karat-ladder-problems.md`](karat-ladder-problems.md).

| # | Problem | Bug Pattern | Extension | Link |
|:---:|---|---|---|:---:|
| 1 | Library Book Lending | Missing "returned" filter | Most-borrowed book | [→ LADDER-01](karat-ladder-problems.md#ladder-01--library-book-lending) |
| 2 | Restaurant Order History | Wrong status filter (paid vs all) | Best-selling combo (parallel min/max) | [→ LADDER-02](karat-ladder-problems.md#ladder-02--restaurant-order-history) |
| 3 | Fitness Tracker | Wrong field aggregated | Average duration per exercise | [→ LADDER-03](karat-ladder-problems.md#ladder-03--fitness-tracker) |
| 4 | Flight Booking System | Missing seat-availability filter | Revenue by route | [→ LADDER-04](karat-ladder-problems.md#ladder-04--flight-booking-system) |
| 5 | Quiz Grading System | Counts only one status (gym-membership-style) | Hardest question across attempts | [→ LADDER-05](karat-ladder-problems.md#ladder-05--quiz-grading-system) |
| 6 | Highway Journey Log | Includes incomplete journeys | Total distance per driver | [→ LADDER-06](karat-ladder-problems.md#ladder-06--highway-journey-log) |
| 7 | E-commerce Shopping Cart | Discount applied to wrong subset | Best price across carts | [→ LADDER-07](karat-ladder-problems.md#ladder-07--e-commerce-shopping-cart) |
| 8 | Music Streaming History | Missing finished-track filter | Top genre per user | [→ LADDER-08](karat-ladder-problems.md#ladder-08--music-streaming-history) |
| 9 | Bank Account Ledger | Missing posted-status filter | Highest spending category | [→ LADDER-09](karat-ladder-problems.md#ladder-09--bank-account-ledger) |
| 10 | Hotel Reservations | Missing confirmed filter | Probability simulation (chanceOfPersonalBest analog) | [→ LADDER-10](karat-ladder-problems.md#ladder-10--hotel-reservations--monte-carlo) |

---

## Solutions Reference

**Full worked solutions** — all in [`karat-solutions.md`](karat-solutions.md).

- **[Debugging Solutions](karat-solutions.md#debugging-solutions)** — output + mechanism + exception class + fix for each DBG
- **[Ladder Solutions](karat-solutions.md#ladder-solutions)** — bug location, root cause, Task 1 fix, Task 2 + Task 3 implementations for each LADDER

**Index by problem:**
- [DBG-01 through DBG-23 solutions](karat-solutions.md#debugging-solutions)
- [LADDER-01 through LADDER-10 solutions](karat-solutions.md#ladder-solutions)

---

## Recommended Practice Schedule (4 days)

- **Day 1**: [Debugging problems DBG-01 through DBG-12](karat-debugging-problems.md#index). Aim for 25 minutes total. Predict aloud, check [solutions](karat-solutions.md#debugging-solutions), write a one-liner per pattern.
- **Day 2**: [Debugging problems DBG-13 through DBG-23](karat-debugging-problems.md#index). Then start [LADDER-01](karat-ladder-problems.md#ladder-01--library-book-lending) (the canonical "missing filter" bug pattern — most likely Q1 in the real interview).
- **Day 3**: [LADDER-02 through LADDER-06](karat-ladder-problems.md#ladder-02--restaurant-order-history). Run them under timer. Record at least one full session and listen back.
- **Day 4**: [LADDER-07 through LADDER-10](karat-ladder-problems.md#ladder-07--e-commerce-shopping-cart). Light review of debugging patterns you fumbled. Stop early.

## What Each Problem Tests

The first column in the debugging document tags the **pattern category** so you know which Java mechanism is being probed. Recognize the category in 5 seconds; that's worth more than getting the exact output.

For ladder problems, every problem follows the same structure:
- Context paragraph (read it twice — wording is sometimes tricky)
- Three classes plus a `Solution` test harness
- **Task 1**: Fix the failing test (the bug is always one method that's logically wrong, not a syntax error)
- **Task 2**: Implement an extension method
- **Task 3** (optional, time-permitting): Either a harder extension or a Monte Carlo simulation

Solving Task 1 + Task 2 reliably is enough to pass. Don't burn yourself out chasing Task 3.

Go.
