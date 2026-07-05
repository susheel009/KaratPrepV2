# Phase 1 — Rapid-fire Fundamentals (~10 min, GRADED)

> **Format (v3 doc):** Interviewer names a topic. You have ~30–60 seconds per answer. Roughly 5–10 concepts in 10 minutes.
> **What they're testing:** fluency + precise vocabulary + version-awareness. NOT depth.
> **How they grade:** you sound like a senior engineer if you use terms like *hashCode contract*, *effectively final*, *intern pool*, *happens-before*. You sound junior if you say *"the map key thing"*.

---

## Files in this folder

| File | Purpose | When to read |
|------|---------|--------------|
| `00_README.md` | This file — orient | First |
| `01_MOST_ASKED_QUESTIONS.md` | **Ranked list of concepts with sources.** Priority table. | First study session |
| `02_java_core.md` | OOP, immutability, exceptions, stack vs heap | Depth reference |
| `03_collections.md` | ArrayList, LinkedList, HashMap, TreeMap, LinkedHashMap | Depth reference |
| `04_concurrency.md` | synchronized, volatile, wait/notify, ExecutorService | Depth reference |
| `05_streams_optional.md` | Streams, map vs flatMap, Optional | Depth reference |
| `06_jvm_gc.md` | Heap/stack, GC algorithms, JIT | Depth reference |
| `07_system_design_lite.md` | SQL/NoSQL, CAP, REST, GET/POST, index, load balancing | Depth reference (per Gemini, Citi asks these) |
| `08_CHEAT_SHEET.md` | 30-sec answers | Mon 11 AM–12 PM only |

Panic sheets for Spring + Kafka: `../panic_sheets/`.

---

## The 3-beat answer template (memorize this shape)

Every Phase 1 answer, no exceptions:

```
Beat 1 — CLAIM.       One sentence: what the thing IS.
Beat 2 — MECHANISM.   One sentence: HOW it works, with precise vocabulary.
Beat 3 — EXAMPLE.     One concrete Java identifier or the classic gotcha.
```

**If your answer takes >30 sec, you're losing the round.**

---

## Common failure modes

- ❌ Rambling into deep JMM theory when asked "what does `volatile` do".
- ❌ Saying "it kind of X" instead of the precise term.
- ❌ Mixing Java versions. Say "Java 21+ for virtual threads" not just "virtual threads exist".
- ❌ Confusing `final` with immutable. Practise: *"`final` locks the reference, not the referent."*
- ❌ Slipping and using `==` in your example when you meant `.equals()`.

---

## Study directive

**Study 4 (Sun 9–10 PM):** Read `01_MOST_ASKED_QUESTIONS.md`. Recite each Tier-1 answer aloud in ≤30 sec. Do not read the depth files yet.

**Study 6 (Mon 7–10 AM):** Recite Tier-1 answers aloud again. Then drill Tier-2. Then skim Tier-3.

**Study 8 (Mon 11 AM–12 PM):** `08_CHEAT_SHEET.md` only. Cover → say aloud → uncover.

If a Tier-1 answer feels shaky when you say it aloud, THEN open the matching `02–07_*.md` file for depth. Do not read the depth files start-to-finish — you don't have time.

[→ 01_MOST_ASKED_QUESTIONS.md](./01_MOST_ASKED_QUESTIONS.md)
