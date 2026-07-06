# Phase 1 — Rapid-fire Fundamentals (~10 min, GRADED)

> **Format (v3 doc):** Interviewer names a topic. You have ~30-60 seconds per answer. Roughly 5-10 concepts in 10 minutes.
> **What they're testing:** fluency + precise vocabulary + version-awareness. NOT depth.
> **How they grade:** you sound like a senior engineer if you use terms like *hashCode contract*, *effectively final*, *intern pool*, *happens-before*. You sound junior if you say *"the map key thing"*.

---

## Reading order — LEARN → DRILL → REVIEW

```
    Learn concepts (in depth as needed)                  Drill              Review
                    │                                       │                  │
                    ▼                                       ▼                  ▼
  ┌────────┐  ┌────────┐  ┌────────┐               ┌────────┐          ┌────────┐
  │   01   │  │   02   │  │   03   │       ...  ►  │   07   │  ─────►  │   08   │
  │  java  │  │coll'n's│  │concur- │               │  most  │          │ cheat  │
  │  core  │  │        │  │ rency  │               │ asked  │          │ sheet  │
  └────────┘  └────────┘  └────────┘               └────────┘          └────────┘
     ▲             ▲            ▲
     │             │            │
     └─── open only if the drill in 07 exposes a shaky area ───
```

## Files in this folder

| # | File | Purpose | When to read |
|:-:|------|---------|--------------|
| 00 | `00_README.md` | This — orient | First |
| 01 | `01_java_core.md` | OOP, immutability, exceptions, stack vs heap | Concepts |
| 02 | `02_collections.md` | ArrayList, LinkedList, HashMap, TreeMap, LinkedHashMap | Concepts |
| 03 | `03_concurrency.md` | synchronized, volatile, wait/notify, ExecutorService | Concepts |
| 04 | `04_streams_optional.md` | Streams, map vs flatMap, Optional | Concepts |
| 05 | `05_jvm_gc.md` | Heap/stack, GC algorithms, JIT | Concepts |
| 06 | `06_system_design_lite.md` | SQL/NoSQL, CAP, REST, GET/POST, index, load balancing | Concepts (Citi asks these) |
| 07 | **`07_MOST_ASKED_QUESTIONS.md`** | **Ranked list of concepts with sources — the drill** | 🔴 **Main drill file** |
| 08 | `08_CHEAT_SHEET.md` | 30-sec answers | Mon 11 AM-12 PM only |

Panic sheets for Spring + Kafka: `../panic_sheets/`.

**Realistic study path (limited time):**
- **Under time pressure:** Go directly to `07_MOST_ASKED_QUESTIONS.md`. Recite answers aloud. Only open a concept file (01-06) if a specific answer feels shaky.
- **With time to burn:** Read 01-06 first, then drill 07.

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

**Round 1 — Drill:** `07_MOST_ASKED_QUESTIONS.md`. Recite each Tier-1 answer aloud in ≤30 sec.

**Round 2 — Depth as needed:** If Tier-1 answer feels shaky, open the matching `01`-`06` file. Do NOT read the depth files start-to-finish.

**Round 3 — Recall (Mon 11 AM):** `08_CHEAT_SHEET.md`. Cover → say aloud → uncover.

[→ 07_MOST_ASKED_QUESTIONS.md](./07_MOST_ASKED_QUESTIONS.md)
