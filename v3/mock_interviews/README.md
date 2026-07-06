# Mock Interviews — Friend Brief

> **YOU (Susheel): DO NOT open the individual mock files (`mock1_*.md` through `mock4_*.md`). Send the link to your friend. Read this README only.**
>
> **FRIEND: read this whole README, then the mock file for the one you're conducting. Everything the candidate needs to see is marked "SHOW TO CANDIDATE". Everything else is for you.**

---

## What Karat is

Karat is a 60-minute technical screen used by Citi (and many others). It has 5 stages:

| Stage | Time | What happens |
|-------|:----:|--------------|
| Intro | 2-3 min | Chat about role, background |
| Rapid-fire | 10 min | 5-8 conceptual Java questions, 60-90 sec each |
| Debug | 10 min | 1 buggy Java snippet — candidate finds and fixes |
| Multi-part coding | 35 min | 1 problem in 3-5 parts, building up |
| Q&A | 5 min | Candidate asks questions |

Only stages 3 and 4 are graded heavily. Stages 1, 2, and 5 set tone but rarely fail candidates alone.

---

## Your job as interviewer

You do NOT need to know Java to conduct these. Each mock file has:

1. **The exact script to read aloud** to the candidate (marked "**SHOW TO CANDIDATE**")
2. **The expected answer / bug / fix** for each part
3. **Hints to give if the candidate is stuck** (with time thresholds)
4. **A grading checklist** at the end — you tick boxes as you observe

Your two hardest jobs:
- **Enforce the timer strictly.** Karat interviewers cut candidates off. So do you.
- **Do NOT teach mid-interview.** If they're wrong, note it silently. Only give hints from the file when the time-threshold hits.

---

## Format for each mock

Every mock file is structured identically:

```
Section 1: Your brief (this file's format)
Section 2: Intro script (SHOW TO CANDIDATE parts marked)
Section 3: Rapid-fire questions + expected answers + grading
Section 4: Debug snippet + expected bug + hints + grading
Section 5: Multi-part ladder (3-5 parts) + expected solutions + hints + grading
Section 6: Q&A prompts to react to
Section 7: Final grading rubric — fill this out at the end
Section 8: Debrief prompts — read after the interview ends
```

---

## Rules of engagement (share with candidate before starting)

1. **Talk out loud constantly.** If the candidate goes silent for >30 sec, prompt: *"What are you thinking?"*
2. **Test cases are correct.** If candidate says "the test is wrong," gently redirect: *"assume the test is right — the code has the bug."*
3. **They can ask you clarifying questions** — you have expected answers below.
4. **No looking things up.** No Google, no IDE autocomplete, no ChatGPT. Notepad or paper only.
5. **If they say "I don't know" — that's fine.** Note it. Move on. Do NOT teach.

---

## Timer discipline (critical)

Set a timer at the START of each stage. Announce transitions:

- *"OK, 10 minutes for rapid-fire — starting now."*
- *"5 minutes remaining."*
- *"Last minute."*
- *"Time. Moving to debugging."*

If they're mid-thought at a stage boundary → cut them off gently: *"We're going to move on — hold that thought for the debrief."*

---

## Grading during the mock

Each section has a checklist. Tick boxes as you observe. Examples:

- [ ] Named the bug in one sentence?
- [ ] Voiced complexity unprompted?
- [ ] Recovered gracefully when wrong?
- [ ] Silent for >30 sec at any point?

You are NOT the ultimate judge — the candidate reviews these afterward. You're a signal-gatherer.

---

## Which mock to run

| Mock | Difficulty | Domain | When to run |
|:----:|:----------:|--------|-------------|
| **1** | Medium | Trade History | Sunday afternoon (warm-up) |
| **2** | Medium | E-commerce Orders | Backup / Monday morning warm-up |
| **3** | **Hard** | Nested DTO (Stock Price shape) | **Sunday evening — MOST IMPORTANT** |
| 4 | Hard | Login events (sliding window) | Only if energy holds; else skip |

**Susheel's priority: Mock 1 → Mock 3.** Mocks 2 and 4 are optional.

---

## After the mock — debrief protocol (10-20 min)

Read these prompts one by one after the interview ends. Give candidate time to reflect. Do not rush.

1. *"On a 1-10, how confident do you feel about how that just went?"*
2. *"What went well?"* (let them speak first)
3. *"What was rocky?"*
4. *"Was there a moment you felt yourself panicking?"* — if yes: *"What triggered it? What helped?"*
5. Read the grading checklist findings.
6. *"Which one thing do you want to review before the real interview?"*
7. *"How's your energy? Do you want to do another mock or study or rest?"*

DO NOT push them to do more if they're depleted. Rest is prep too.

---

## Final note to the friend

You're doing something genuinely helpful. The candidate has taken this interview before and is retaking under real pressure. The most useful thing you can do is:

- Hold the frame (act like a real interviewer, not a friend)
- Stay quiet during their thinking
- Give the debrief honestly

Thank you for helping.

---

**Files in this folder:**
- `mock1_medium_tradehistory.md`
- `mock2_medium_ecommerce.md`
- `mock3_hard_nested_dto.md` — **do this one if you can only do one**
- `mock4_hard_login_events.md`
