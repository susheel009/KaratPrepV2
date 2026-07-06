# 00 — Strategy & Timeline (Karat Java Screen — Citi)

> **Interview:** Mon Jul 6, 2 PM.
> **Format (corrected per v3 doc, source of truth):**
> - Intro: 2–3 min (not graded)
> - **Rapid-fire fundamentals: ~10 min (graded)**
> - **Debugging: ~10 min (graded)**
> - **Coding ladder: ~35 min (graded, biggest chunk)**
> - Your questions for interviewer: ~5 min
> - **Total ~60 min**
>
> **v3/ is the fast path.** New directory-per-phase structure. Do not open v2/. Every hour spent re-reading is an hour not spent rehearsing aloud.

---

## The single most important rule

**Sleep is not the enemy of studying. It is studying.** Consolidation of what you learned today happens during REM sleep tonight. Sleep-deprived candidates at 24h awake perform ~25% worse on working-memory-heavy tasks — exactly what the 35-min coding ladder is.

If you finish this file believing only one thing, believe this: **the two big sleep blocks below are non-negotiable and are part of the study plan, not breaks from it.**

---

## New v3/ structure (as of this rebuild)

```
v3/
├── 00_STRATEGY.md                          (this file)
├── StockPrice_Interview_Question.docx      (source of truth — real Karat v3 doc)
├── GEMINI_RESULTS.md                       (research reference, verified via WebSearch)
│
├── Phase1_Rapidfire/         (10 min — fundamentals)
│   ├── 00_README.md
│   ├── 01_MOST_ASKED_QUESTIONS.md
│   ├── 02_java_core.md, 03_collections.md, 04_concurrency.md,
│   │   05_streams_optional.md, 06_jvm_gc.md, 07_system_design_lite.md
│   └── 08_CHEAT_SHEET.md
│
├── Phase2_Debugging/         (10 min — single-class snippets)
│   ├── 00_README.md
│   ├── 02_ACTUAL_INTERVIEW_QUESTIONS.md   ← v3 doc verbatim + your remembered stock DTO
│   ├── 03_WORKBOOK_QUESTIONS.md            ← v2 doc's 10
│   ├── 04_MOST_ASKED_GEMINI.md             ← Gemini top-10 with sources
│   ├── 01_concepts_prioritized.md
│   ├── 05_sample_problems.md               ← 23 fresh samples
│   └── 06_CHEAT_SHEET.md
│
├── Phase3_Multipart/         (35 min — multi-class ladder)
│   ├── 00_README.md
│   ├── 02_STOCK_PRICE_LADDER.md            ← v3 doc VERBATIM, all 5 parts, full solutions
│   ├── 03_WORKBOOK_PROBLEMS.md             ← v2 doc's 3
│   ├── 04_MOST_ASKED_GEMINI.md             ← Badge Access, Subdomain, Credit/Debit, Portfolio, Order Book
│   ├── 01_patterns_and_ds.md
│   ├── 05_sample_problems.md               ← 10 fresh samples
│   └── 06_CHEAT_SHEET.md
│
├── panic_sheets/
│   ├── spring_panic.md          ← 1 page. Buzzword-level defense if surprised.
│   └── kafka_panic.md           ← 1 page. Same.
│
└── ARCHIVE/                     (old flat files, kept for reference — do not open)
```

---

## Timeline (adjust to your actual current clock)

Sleep blocks are in bold — treat them as scheduled work, not breaks.

| Block | Time | Duration | Activity | Purpose |
|:-----:|------|:--------:|----------|---------|
| S1 | Sat 11 PM – 11:45 PM | 45m | **Read this file** + skim `Phase1_Rapidfire/00_README.md`. Do not learn yet. | Orient |
| S2 | Sat 11:45 PM – 12:00 AM | 15m | Bedroom prep: dark, 18–20 °C, phone in another room | Sleep hygiene |
| **Sleep 1** | **Sun 12 AM – Sun 8 AM** | **8h** | **SLEEP** | Memory consolidation is study |
| B1 | Sun 8–9 AM | 1h | Wake, protein breakfast, 10 min walk in morning light | Cortisol reset |
| **Study 1** | Sun 9 AM – 12 PM | 3h | **Phase 2 Debugging:** read `02_ACTUAL_INTERVIEW_QUESTIONS.md` + `03_WORKBOOK_QUESTIONS.md`. Say answers aloud. No peeking. | Front-load hardest recall |
| B2 | Sun 12–1 PM | 1h | Lunch (moderate protein + veg, avoid heavy carbs), 15 min walk | Sub-conscious consolidation |
| **Study 2** | Sun 1–5 PM | 4h | **Phase 3 Multipart:** write **Stock Price ladder** (`02_STOCK_PRICE_LADDER.md`) TWICE from blank editor. Do NOT copy-paste. | Muscle memory. This is your actual problem type. |
| B3 | Sun 5–6 PM | 1h | Dinner, 20 min walk, no screens | Break the plateau |
| **Study 3** | Sun 6–9 PM | 3h | **Phase 3 Multipart:** write **Obstacle Course** + **Gym Membership** + **Toll Log** from `03_WORKBOOK_PROBLEMS.md`, blank-editor, 30 min each. | Complete the workbook set |
| **Study 4** | Sun 9–10 PM | 1h | **Phase 1 Rapidfire:** `Phase1_Rapidfire/07_MOST_ASKED_QUESTIONS.md` — recite aloud in ≤30 sec each. Loop until fluent. | Priming; tone-setter |
| **Study 5** | Sun 10–10:45 PM | 45m | **Phase 2 Debugging:** speed drill only the ones you fumbled in Study 1 + `04_MOST_ASKED_GEMINI.md` skim | Spaced retrieval |
| S3 | Sun 10:45–11 PM | 15m | Wind-down: warm shower, dim lights, no phone, lay out clothes, alarm set | Sleep hygiene |
| **Sleep 2** | **Sun 11 PM – Mon 6 AM** | **7h** | **SLEEP** | Consolidates today's learning |
| B4 | Mon 6–7 AM | 1h | Wake, cold water on face, protein breakfast, 10 min meditation, LAST coffee | Prime nervous system |
| **Study 6** | Mon 7–10 AM | 3h | **Full rehearsal.** Talk aloud, don't type. Cover: Stock Price ladder + workbook 3 (describe fixes + tests + follow-ups) + Phase 2 verbatim Qs. | Verbal rehearsal |
| **Study 7** | Mon 10–11 AM | 1h | **Phase 3 `04_MOST_ASKED_GEMINI.md`** — Badge Access, Subdomain skim. `panic_sheets/` skim. | Insurance |
| **Study 8** | Mon 11 AM – 12 PM | 1h | **All 3 `06_CHEAT_SHEET.md` files.** No new material. Cover answer → say aloud → uncover. | Prime working memory |
| B5 | Mon 12–1 PM | 1h | Light lunch (soup + protein, NO heavy carbs), drive to office | Steady blood sugar |
| B6 | Mon 1–1:30 PM | 30m | Settle, bathroom, water, laptop check, test camera + audio + IDE | Zero startup friction |
| B7 | Mon 1:30–1:50 PM | 20m | Box breathing (4-4-4-4 × 5 cycles) + `Phase3_Multipart/06_CHEAT_SHEET.md` skim | Calm + prime |
| B8 | Mon 1:50–2 PM | 10m | Bathroom, cold water on wrists, deep breaths | Physiological reset |
| **T** | **Mon 2 PM** | | **INTERVIEW** | |

**Study total:** ~16 hours across 2 days. Sleep 15h. Meals + walks + drive + buffer 6h. Interview 1h. Fits.

**If you're reading this LATER than Sat 11 PM,** compress each Sunday study block by ~10% and hold sleep blocks sacred.

---

## Sleep protocol (why this matters more than one more hour of drill)

**Non-REM sleep** (deep sleep, mostly first half of night) consolidates *declarative* memory — the facts, definitions, concept answers for Phase 1 and mechanism-naming for Phase 2. **REM sleep** (mostly second half of night) consolidates *procedural* memory — the muscle memory of writing the Stock Price ladder solution.

If Sleep 2 (Sunday night) gets cut to 4 hours, you keep first-half declarative consolidation but lose most REM. Result: you remember what `MissingFormatArgumentException` is but your fingers fumble the `getPriceChange` code. **Do not cut Sleep 2.**

**Rules to protect Sleep 2:**
- **Caffeine cutoff:** Mon 7 AM is LAST coffee. Half-life is 5–6h → still 25% active at 1 PM.
- **No screens after Sun 10:45 PM.** Blue light suppresses melatonin.
- **Cool room, ~18–20 °C.** Body drops core temp to fall asleep.
- **No alcohol.** Destroys REM even at one drink.
- **No new-material studying past Sun 10 PM.** Pattern-match against known, don't encode new.

---

## Nutrition protocol

- **Sun breakfast:** protein + fat. Eggs, avocado, Greek yogurt. Avoid cereal/pastries/OJ → sugar crash by 10 AM.
- **Sun lunch:** moderate. Big lunch = 1–2 PM post-meal dip. Grilled chicken + salad + rice.
- **Sun dinner:** normal. Complex carbs support sleep. No spicy/heavy after 8 PM.
- **Mon breakfast:** protein + fat. **Small.** Don't want full stomach at 2 PM.
- **Mon lunch:** LIGHT. Soup or salad + protein. Big lunch at noon = post-meal cognitive dip at 2 PM = interview crushed by 10% cognitive drop.
- **Hydration:** water bottle at desk. Don't chug water 30 min before interview — no bathroom emergency at minute 25.

---

## Meditation & nervous-system protocol

Adrenaline in the first minute of the interview is normal and useful. Excessive activation kills working memory. Techniques below take a 9/10 stress spike to a 5/10 in <60 sec.

**Box breathing (before the interview).** 4 in / 4 hold / 4 out / 4 hold × 5–8 cycles. Drops heart rate ~10 bpm, activates parasympathetic. Invisible.

**Physiological sigh (mid-interview panic spike).** Two quick inhales through nose (first fills to ~80%, second to 100%), one long slow exhale through mouth (~8 sec). Fastest known method to drop stress in real time. Do it while interviewer is talking.

**Cold water reset (right before call).** Splash face, or hold cold bottle to wrists/neck 30 sec. Dive reflex → parasympathetic surge → calm alertness.

**5-4-3-2-1 grounding (if dissociating mid-question).** 5 things you see, 4 you feel, 3 hear, 2 smell, 1 taste. Silent. 30 sec to re-anchor.

---

## Active-recall protocol (how to actually use the study files)

**Do this** (3× more effective per hour than passive re-reading):
1. Cover the answer.
2. Say your answer aloud in full sentences.
3. Uncover, compare.
4. If wrong, say the correct answer aloud twice.
5. Move on.

**Do NOT do this** (feels productive, isn't):
- Re-read files.
- Highlight passages.
- Take notes without recall.
- Read solutions before attempting.

**Blank editor rehearsal for Phase 3.** Don't read the solution then type it. Read the problem, close the file, open a blank editor, write the solution. Compare afterward. This trains the exact muscle Karat scores.

**Interleaving.** Don't spend 6 hours only on Phase 2. Rotate: 90 min Phase 2 → 90 min Phase 3 → back. Feels harder in the moment. Retains better.

---

## Caffeine schedule (specific)

| Time | Cup | Why |
|------|:---:|-----|
| Sun 8 AM | 1 | Wake, morning study |
| Sun 12 PM | 1 | Post-lunch focus |
| Sun 3 PM | ≤½ or green tea | LAST caffeine Sunday. Later wrecks Sleep 2. |
| Sun 3:01 PM+ | 0 | Cutoff |
| Mon 7 AM | 1 | Morning wake |
| Mon 12 PM | ≤½ or none | Do NOT be jittery at 2 PM. Water. |

Beyond ~200 mg you get anxiety + tremor. Both hurt.

---

## Interview-time behaviour cheat sheet

**Phase 1 Intro (2–3 min):**
- Confirm sandbox. Ask permission to talk through thought process aloud.
- Do NOT resume-recap.

**Phase 2 Rapid-fire fundamentals (10 min):**
- 3-beat answer template: **claim → mechanism → example**.
- Vocab that scores: `hashCode()`, `equals()`, `effectively final`, `intern pool`, `Integer cache`, `happens-before`, `volatile`, `AutoCloseable`.
- If you don't know: *"I'd want to verify the exact spec, but my working understanding is X."* Never bluff.

**Phase 3 Debugging (10 min):**
- **Compiles? → Output/Exception → Mechanism.** Every snippet. Every time.
- Name the exact exception class.
- If you predict wrong: *"Let me re-examine — I think I was wrong because Y."* Recovery is graded.
- **Assume tests are correct. Fix the production code, not the tests.** (Direct quote from v3 doc.)

**Phase 4 Ladder (35 min):**
- Read every class aloud before touching anything.
- Read failing test data. It's the hint.
- State fix in English before typing.
- Add a test after the fix.
- Talk aloud constantly.
- **Time-saver tip from v3 doc:** *"If the environment allows, run the code first before reading everything."* The stack trace points at the bug.

---

## Contingency (what to do if…)

**...you can't sleep Saturday night.** Do NOT resort to sleeping pills unless you've used them before. Get up, do 30 min of light drill (`Phase1_Rapidfire/08_CHEAT_SHEET.md`), then try again. Melatonin 0.3 mg (not 5 mg — smaller is more effective) 30 min before bed if familiar.

**...Sun 3 PM you feel overwhelmed.** Physiological sigh × 3. Walk outside 20 min. Come back and do easiest possible drill — Phase 1 cheat sheet reading. Rebuild wins before hard material.

**...Mon 1 PM you feel like you've forgotten everything.** Normal (retrieval-induced forgetting). Do NOT re-learn. Read Phase 3 §Cheat Sheet only, say each answer aloud. Brain re-indexes.

**...interviewer pastes a problem you've never seen.** Read aloud twice. Restate in your own words. Ask a clarifying question. Buys 90 sec while subconscious pattern-matches.

**...you spot the bug in Phase 3 debug but don't know the exact `Exception` class name.** Say what you know: *"This will throw at runtime because X — I believe the specific exception is `Y`, though I'd verify the exact class name if I had docs."* Naming what you don't remember explicitly is better than fabricating.

---

## What NOT to do

- ❌ Re-read v2/ files. Reference only.
- ❌ Watch YouTube "Java interview questions" videos.
- ❌ Cram Spring/Kafka except the 1-page panic sheets.
- ❌ "Just one more chapter" past 10:30 PM Sunday.
- ❌ Compare yourself to Blind posts.
- ❌ Skip walks. They ARE part of the protocol.
- ❌ Study while eating. Eating is a rest signal.

---

## One-line reminders (tape to your monitor)

- **Sleep is study.**
- **Say it aloud.**
- **Compiles? Output? Mechanism.**
- **Read the failing test.**
- **Fix production, not the test.**
- **Talk while you think.**
- **Physiological sigh if panicked.**

Now go: `Phase1_Rapidfire/00_README.md` for orientation, then sleep.
