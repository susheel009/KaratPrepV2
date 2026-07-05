# 00 — Karat Interview Structure (Citi Java Screen)

> [← All topics](./00_INDEX.md) · **You are here.** · [Next: 01 Concurrency →](./01_concurrency.md)
>
> **Priority:** 🔴 Read this first · **Related:** [Phase 2 Quick-fire](./Practice/karat-phase2-quickfire.md) · [Phase 3 Canonical](./Practice/karat-phase3-canonical.md) · [Phase 4 Canonical](./Practice/karat-phase4-canonical.md)

## What this file is

The Karat screening for Citi's Java role runs about **60 minutes** and has **four phases**. Only Phases 3 and 4 are graded, but Phase 2 sets the tone. This document is the single source of truth for what to expect and how to prepare, phase by phase. Every canonical question that has been reported from the workbook is captured in the three Practice files linked above.

---

## Timing at a glance

Two timings are in circulation. The **workbook** documents a longer Phase 2; **your reported experience** compresses it. Prepare for the tighter version — if the interviewer gives you longer, treat it as a bonus.

| Phase | Round | Your timing | Workbook timing | Graded? |
|:-----:|-------|:-----------:|:---------------:|:-------:|
| 1 | Intro — role, tools, comfort chat | 5 min | short | ❌ no |
| 2 | Java concepts quick-fire | **5 min** | ~15 min | ❌ no (but sets tone) |
| 3 | Single-class snippets — predict / find / fix | **10 min** | ~10 min | ✅ **yes** |
| 4 | Multi-class multi-part problem | **40 min** | ~40 min | ✅ **yes** |

**Rule of thumb.** ~75% of your grade lives in Phase 4. Don't spend so long polishing Phase 2 answers that you're mentally tired before the multi-class problem starts.

---

## Phase 1 — Intro (5 min, not graded)

**What it is.** A brief conversation. The interviewer confirms who you are, what tools you use day-to-day, and whether the sandbox they're about to share is working for you.

**What they're looking for.** Nothing technical. Warm, clear, professional.

**What to do.**
- Confirm your name, role, and current tech stack in ~30 sec.
- Ask whether you can talk through your thought process out loud during Phases 3 and 4. (You want them to say yes — it lets you earn partial credit even when stuck.)
- Verify the sandbox: language dropdown set to Java, timer visible, "Run" button responds. If not, flag now — do not lose Phase 4 minutes to a broken editor.

**What NOT to do.**
- Do not launch into a résumé recap.
- Do not ask about the role, the team, or comp — this is a screen, not a hiring manager conversation.
- Do not burn the 5 minutes. If the interviewer wraps early, let them.

---

## Phase 2 — Java concepts quick-fire (5 min, not graded but sets tone)

**What it is.** Rapid conceptual Q&A. The interviewer names a topic, you answer in 20–30 seconds, they move on. Roughly 8–12 concepts in 5 minutes.

**What they're looking for.** Fluency. Precise vocabulary. Version-awareness. If you say *"lambdas can't reassign captured variables"*, they hear a senior engineer; if you say *"the outer variable thing"*, they hear a junior.

**The 10 canonical concepts** (all confirmed from the workbook — practice every one):

| # | Topic | 15-sec answer template |
|:-:|-------|------------------------|
| 1 | Checked vs unchecked exceptions | Checked → compile-time recoverable business errors; unchecked → programmer errors / unrecoverable. Rule: `IOException` checked, `NullPointerException` unchecked. |
| 2 | Uses of `final` | Variable (no reassignment), method (no override), class (no subclass), parameter (effectively final for lambda capture), field (assign-once). |
| 3 | Generics wildcards `<? extends T>` vs `<? super T>` | **PECS** — Producer Extends, Consumer Super. `<? extends T>` reads only; `<? super T>` writes only. |
| 4 | Are map keys mutable? | They must be *effectively immutable*. Mutating a key after `put` orphans the entry — hash bucket moves. Use `String`, `Integer`, records. |
| 5 | Does threading help pure CPU-bound code? | No — one core saturated is one core. Threads help only with I/O blocking or multi-core parallelism up to the physical core count. |
| 6 | When does multi-threading help performance? | I/O-bound work (block-and-yield) or embarrassingly parallel CPU work on many cores. |
| 7 | How to speed up CPU-bound code | Algorithmic first (better big-O), then reduce boxing/allocations, then parallel streams / `ForkJoinPool`, then scale horizontally. |
| 8 | Shallow vs deep copy | Shallow duplicates the outer object, shares inner references (`clone()`, `new ArrayList<>(other)`). Deep recursively duplicates (copy constructor, serialization). |
| 9 | Try-with-resources | Any `AutoCloseable` in the `try(...)` header is closed in reverse order — even on exception. Preferred over `try/finally`. |
| 10 | `==` vs `.equals()` (Integer cache trap) | `==` is identity for objects, value for primitives. `Integer` caches −128…127, so boxed 127 `==` 127 is true but 128 `==` 128 is false. Always `.equals()` for objects. |

**How to answer in 30 seconds.** Three beats: **claim → mechanism → concrete example**. Don't say "it depends" without giving a rule of thumb first.

📖 **Full drill sheet:** [`Practice/karat-phase2-quickfire.md`](./Practice/karat-phase2-quickfire.md) — includes gotchas, version notes, and follow-up questions.

---

## Phase 3 — Single-class snippets (10 min, GRADED)

**What it is.** The interviewer pastes a small Java class or snippet — usually 5–20 lines. Three modes:
1. **Predict output** — "what does this print?"
2. **Find the bug** — "there's something wrong, what is it?"
3. **Fix it** — "how would you rewrite this?"

Roughly 3–5 snippets in 10 minutes. Some are compile errors on purpose.

**What they're looking for.** Correctness *and* precision of language. Naming the exact `Exception` class beats saying "it throws something". Saying "the `Integer` cache spans −128 to 127" beats "boxing is weird".

**Answering discipline — 3 steps, every snippet, no exceptions:**

1. **Does it compile?** State this first. About 20% of snippets don't. If you fumble a runtime prediction on code that doesn't compile, you've lost the point.
2. **What is the output / exception?** If it throws, name the *exact* exception class (`MissingFormatArgumentException`, not "the formatting one").
3. **Why?** Name the mechanism using precise vocabulary — *intern pool*, *autoboxing*, *effectively final*, *happens-before*, *JMM*.

**The 10 canonical snippets** — all reported from the Citi workbook — are drilled in [`Practice/karat-phase3-canonical.md`](./Practice/karat-phase3-canonical.md).

| Q | Trap | Study file |
|:-:|------|------------|
| Q1 | Shared static list — every call mutates same instance | [02 Collections](./02_collections.md) |
| Q2 | `"str" + int + int` left-to-right concat | [05 Strings](./05_strings.md) |
| Q3 | Lambda capturing non-final loop variable | [06 Java 8+](./06_java8_plus.md) |
| Q4 | `==` on `String`/`Integer` — pool + cache | [05 Strings](./05_strings.md), [03 OOP](./03_oop_language.md) |
| Q5 | `printf` with too few args | [05 Strings](./05_strings.md), [04 Exceptions](./04_exceptions.md) |
| Q6 | Unterminated string literal (compile error) | [05 Strings](./05_strings.md) |
| Q7 | Primitive assignment vs reference nulling | [03 OOP](./03_oop_language.md) |
| Q8 | Rewrite for-loop as `IntStream` | [06 Java 8+](./06_java8_plus.md) |
| Q9 | Lambda captured object: mutation OK, reassignment not | [06 Java 8+](./06_java8_plus.md), [01 Concurrency](./01_concurrency.md) |
| Q10 | Race condition on `int++` — `synchronized` / `AtomicInteger` / `ReentrantLock` | [01 Concurrency](./01_concurrency.md) |

**Common failure modes.**
- Guessing an output without stating "compiles" first.
- Saying "throws an exception" without naming the class.
- Confusing *effectively final* with *`final`*.
- Not knowing the `Integer` cache boundary is exactly −128…127.
- Naming `synchronized` as the fix for `int++` but forgetting `AtomicInteger` and `ReentrantLock` as alternatives.

📖 **Full drill:** [`Practice/karat-phase3-canonical.md`](./Practice/karat-phase3-canonical.md) · Supplementary 23-snippet drill: [`karat-debugging-problems.md`](./Practice/karat-debugging-problems.md).

---

## Phase 4 — Multi-class multi-part problem (40 min, GRADED — ~75% of your grade)

**What it is.** A domain scenario with several classes — usually an *entity*, a *container*, and an *aggregator/manager* — plus a `Solution` test harness. The interviewer walks you forward:
- **Part 1:** fix a failing test (bug is always in one method).
- **Part 2:** implement a new method (small extension).
- **Part 3:** implement a follow-up feature or optimization (harder — Monte Carlo, state machine, thread safety).

**The three canonical problems from the workbook:**

| # | Problem | Bug in Part 1 | Parts | Interview trap |
|:-:|---------|---------------|:-----:|----------------|
| 1 | **Obstacle Course** (`RunCollection`) | `personalBest` doesn't filter incomplete runs | 5 | Part 3 is Monte-Carlo `chanceOfPersonalBest` — 10 000 trials, tolerance ±0.02 |
| 2 | **Gym Membership** | Paid-count includes only `GOLD`, missing `SILVER` | 3 | Divide-by-zero on empty membership |
| 3 | **Highway Toll Log** (`countJourneys`) | State machine per plate: `ENTRY → 0+ MAINROAD → EXIT` | 3 | Follow-up: per-plate counts, average journey duration |

**What they're looking for.**
- You read the entire codebase *before* touching anything.
- You read the failing test data — it's a hint at what the correct answer looks like.
- You dry-run the buggy method line by line, out loud.
- You state the fix in English before writing code.
- You add a test after the fix.
- You don't rathole on Part 3 if Parts 1 and 2 aren't done.

**Answering discipline — the 40-minute budget:**

| Minutes | Task | Talk-out-loud line |
|:-------:|------|--------------------|
| 0–5 | Read all classes aloud | "Course is a value class, Run tracks obstacle times and completion, RunCollection aggregates. Test data is 4 runs, one incomplete." |
| 5–7 | Read failing test data | "Expected PB is 17s, we got 13s — so we're picking up the incomplete run." |
| 7–10 | Dry-run the bug, state fix | "The stream doesn't filter `r.complete`. Adding `.filter(r -> r.complete)` will exclude Run 4." |
| 10–13 | Fix + add test | Run the tests. Confirm green. |
| 13–20 | Part 2 (extension) | State the contract, implement in ≤10 min. |
| 20–35 | Part 3 (follow-up) | Only if Parts 1 and 2 are green. State the approach even if you don't finish. |
| 35–40 | Buffer / follow-up questions | Discuss optimizations, thread safety, testability. |

**Getting stuck? Do this, in order.**
1. Restate the failing test in English.
2. Print the intermediate state — trace one iteration.
3. Ask the interviewer a targeted question ("is this assumption correct?"). Never sit in silence.

📖 **Full walk-through:** [`Practice/karat-phase4-canonical.md`](./Practice/karat-phase4-canonical.md) — reproduces the 3 workbook problems verbatim with full solutions.  Supplementary 10-ladder drill: [`karat-ladder-problems.md`](./Practice/karat-ladder-problems.md).

---

## Prep plan by day

**T-7 to T-3 (foundation).** Read `01`, `02`, `03`, `04`, `05`, `06`. These back all Phase 2/3 material.

**T-3 to T-1 (canonical drill).** Work through the three Practice canonical files in order:
- [Phase 2 Quick-fire](./Practice/karat-phase2-quickfire.md) — say each answer aloud in 30 sec.
- [Phase 3 Canonical](./Practice/karat-phase3-canonical.md) — apply the 3-step discipline to all 10 Qs.
- [Phase 4 Canonical](./Practice/karat-phase4-canonical.md) — write all three problems out from a blank editor, no autocomplete, 35-min timer each.

**T-1 (day before).** Cheat-sheet reps only. Do not learn anything new.
- [Phase 2 §7 Cheat Sheet](./Practice/karat-phase2-quickfire.md#7-cheat-sheet--rapid-fire-qa)
- [Phase 3 §7 Cheat Sheet](./Practice/karat-phase3-canonical.md#7-cheat-sheet--rapid-fire-qa)
- [Phase 4 §7 Cheat Sheet](./Practice/karat-phase4-canonical.md#7-cheat-sheet--rapid-fire-qa)
- Skim [`16 Debugging`](./16_debugging.md) UMPIRE method — internalise the dry-run cadence.

**T-0 (interview day, 15 min before).** Read only:
- The timing table above.
- The Phase 2 10-concept table above.
- The Phase 3 10-snippet table above.
- Your favourite mnemonic for `synchronized` vs `volatile` (visibility vs mutual exclusion).

Then close the laptop for 5 minutes. Breathe.

---

## Session behaviours the interviewer scores you on

1. **Talk out loud.** Silent means "I don't know how to start". Even "let me read this again" counts.
2. **Restate the problem in your own words.** Signals comprehension before code.
3. **Predict before running.** Don't press "Run" as a debugger — that's what the interviewer sees.
4. **Name the mechanism using precise vocabulary.** `MissingFormatArgumentException`, not "the formatting error". `happens-before`, not "somehow the thread sees it".
5. **Version-aware.** If asked about virtual threads, say "Java 21+". If asked about records, say "Java 16+". If asked about `synchronized` and virtual threads, mention carrier pinning was fixed in Java 24+.
6. **Write a test after every fix.** Don't just say the fix — encode it.
7. **When wrong, say "I was wrong, the correct thing is X".** Karat rewards recovery.

---

## Cross-references

- 📚 **Study material back-links** — every concept above is deep-dived in one of the 17 `v2/NN_*.md` files. See [`00_INDEX.md`](./00_INDEX.md).
- 🎯 **Bug taxonomy** — [`16_debugging.md`](./16_debugging.md) — 11 named bug types; useful vocabulary for Phase 3 and 4.
- 🧪 **UMPIRE** discipline — [`16_debugging.md §5.1`](./16_debugging.md#51-umpire-for-debugging-interview-cadence) — the exact talk-out-loud cadence for Phase 3 and 4.

---

[← All topics](./00_INDEX.md) · **You are here.** · [Next: 01 Concurrency →](./01_concurrency.md)

[↑ Back to top](#00--karat-interview-structure-citi-java-screen)
