# Karat Java Interview Prep

A shared, practice-first study pack for the **Karat technical screen (Java)** — the ~60-minute third-party screen used by Citi and many other companies. Built around the three graded phases, with a combined question bank per phase, runnable `.java` practice files, and solutions kept separate so you can attempt cold.

## The screen, and where the points are

| Stage | Time | Graded? | Weight in practice |
|-------|:----:|:-------:|--------------------|
| Intro | 2–3 min | no | — |
| **Rapid-fire fundamentals** | ~10 min | yes | light — fluency, not depth |
| **Debugging** | ~10 min | yes | ~20% — small but a fast way to look sharp |
| **Multipart coding ladder** | ~35 min | yes | **the bulk — spend most of your prep here** |
| Your questions | ~5 min | no | — |

This pack is weighted to match: the multipart phase gets full runnable problem/solution files; rapid-fire is a fast recall drill.

## Layout

```
.
├── Phase1_Rapidfire/     ← ~10 min: concept fluency
│   ├── 00_README.md            how to drill
│   ├── 01_java_core.md … 06_system_design_lite.md   depth references
│   ├── 07_MOST_ASKED_QUESTIONS.md   ranked drill list (the main file)
│   └── 08_CHEAT_SHEET.md
│
├── Phase2_Debugging/     ← ~10 min: find/patch the trap
│   ├── 00_README.md
│   ├── 01_concepts.md          traps to recognize
│   ├── 02_question_bank.md     ← all snippets, questions only
│   ├── 03_solutions.md         ← answers (separate)
│   ├── 04_cheat_sheet.md
│   └── java/                   runnable "predict the output" drivers
│
├── Phase3_Multipart/     ← ~35 min: the main event
│   ├── 00_README.md
│   ├── 01_patterns_and_ds.md   the 4 dominant patterns + DS cheatsheet
│   ├── 02_question_bank.md     ← all problems, statements only
│   ├── 03_solutions.md         ← worked solutions (separate)
│   ├── 04_cheat_sheet.md
│   └── java/
│       ├── problems/           bug present / parts stubbed — you fix it
│       └── solutions/          reference answers (tests pass)
│
├── panic_sheets/         ← 1-page Spring & Kafka defenses (rarely needed)
└── mock_interviews/      ← 4 timed mock scripts to run with a partner
```

## How to use it

**Each phase is: read the bank → attempt in code → check the solution.**

1. **Rapid-fire** — drill `Phase1_Rapidfire/07_MOST_ASKED_QUESTIONS.md` aloud, ≤30 s per answer. Open a `01–06` depth file only when an answer feels shaky.
2. **Debugging** — for each snippet in `Phase2_Debugging/02_question_bank.md`, predict *compiles? → output/exception → mechanism*. Run the `java/` drivers to check yourself, then read `03_solutions.md`.
3. **Multipart** — pick a problem from `Phase3_Multipart/02_question_bank.md`, open its `java/problems/<Name>.java`, and solve from the failing tests **without peeking**. Compare against `java/solutions/` and `03_solutions.md`.

Every question is tagged by provenance: **🔴 Past Interview** (reported from real Karat screens) or **🟡 Sample** (community most-asked, or fresh practice) with its source.

### Running the Java files

Any JDK 17+ works (built and tested on JDK 21). Each file is self-contained with inline tests:

```bash
cd Phase3_Multipart/java/problems
javac StockPriceLadder.java && java StockPriceLadder    # fails until you fix it
```

`problems/` files fail their tests until you fix the bug and implement the stubs; `solutions/` files pass. Or just paste a file into an IntelliJ scratch and click Run.

## The golden rules (they grade behaviour, not just answers)

- **The tests are correct — fix the production code, not the tests.**
- **Talk continuously.** Silent debugging reads as guessing.
- **Name the bug in one sentence**, and name exceptions by their exact class.
- **Voice complexity** (O(n·m)) unprompted — it's a senior signal.
- **Recover out loud** when wrong: *"I was wrong — the correct thing is X."*

---

*This started as one engineer's prep for a Karat screen and was cleaned up to share. Content skews toward Citi's Java/finance flavour because that's where the real questions came from, but the patterns transfer to any Karat Java screen. Contributions welcome — add a problem to a `02_question_bank.md`, its answer to `03_solutions.md`, and (for multipart) a `java/problems` + `java/solutions` pair.*
