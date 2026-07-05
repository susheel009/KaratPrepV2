# Karat Phase 2 — Java Quick-fire Drill (Canonical)

> [← Interview structure](../00_INTERVIEW_STRUCTURE.md) · [Practice index](./karat-practice-INDEX.md) · [→ Phase 3 Canonical](./karat-phase3-canonical.md)
>
> **Priority:** 🔴 Critical warm-up · **Backs:** [01 Concurrency](../01_concurrency.md) · [02 Collections](../02_collections.md) · [03 OOP](../03_oop_language.md) · [04 Exceptions](../04_exceptions.md) · [05 Strings](../05_strings.md) · [06 Java 8+](../06_java8_plus.md)
>
> **What this file is:** the 10 quick-fire concepts you *will* be asked in the 5-minute Phase 2 round, drilled with 30-second answers.

## Contents

1. [The Problem](#1-the-problem) — why the quick-fire round exists
2. [Walkthrough](#2-walkthrough) — the 3-beat answer template
3. [First Code](#3-first-code) — one worked example (checked vs unchecked)
4. [Build Up — the 10 canonical concepts](#4-build-up--the-10-canonical-concepts)
   - 4.1 Checked vs unchecked exceptions
   - 4.2 Uses of `final`
   - 4.3 Generics wildcards (PECS)
   - 4.4 Map key mutability
   - 4.5 Does threading help pure CPU-bound code?
   - 4.6 When does multi-threading help performance?
   - 4.7 How to speed up CPU-bound code
   - 4.8 Shallow vs deep copy
   - 4.9 Try-with-resources
   - 4.10 `==` vs `.equals()` (Integer cache trap)
5. [Going Deep — follow-up traps](#5-going-deep--follow-up-traps)
6. [Memory Aids](#6-memory-aids)
7. [Cheat Sheet — Rapid-Fire Q&A](#7-cheat-sheet--rapid-fire-qa)
8. [Self-Test](#8-self-test)
9. [Glossary](#9-glossary)

> **How to read this file.** §1–§3 set up the answering discipline. §4 has the 10 canonical concepts one at a time. §5 is what the interviewer might follow up with. §6–§9 are drill.
> **5 minutes before the interview?** Skip to §7 Cheat Sheet.

---

## 1. The Problem

Picture a job interview where the recruiter has 60 minutes with you but her boss has told her: *"before you spend 40 minutes on the big coding question, spend 5 minutes just seeing if this person can talk Java under time pressure."*

She reads you a topic — one word or a phrase. You have twenty seconds to tell her what it is, why it exists, and where the trap is. She's not writing down whether you're right on every detail. She's writing down whether you sound like someone who has used Java in production and can hold a technical conversation.

That's Phase 2. It's not graded on a rubric, but it decides whether the interviewer walks into Phase 3 leaning in ("this person is real") or leaning out ("let's see if the code round rescues them"). The tone you set here follows you into the graded rounds.

The trap is length. Every concept has a two-page answer if you want to give one. **You don't.** The recruiter wants a rehearsed 20-second thumbnail, not a lecture. If you launch into JMM ordering rules when the question was "what is `volatile`?", you have failed the round even if every word was true.

---

## 2. Walkthrough

Every Phase 2 answer has the same shape. Three beats. You practise the shape once; it works for all 10 canonical concepts and any surprise concept they throw at you.

**Beat 1 — The claim.** One sentence that says what the thing *is*. No hedging, no "well, it depends". If it depends, pick one case and lead with it.

**Beat 2 — The mechanism.** One sentence saying *how* it works, using precise vocabulary. "Producer Extends, Consumer Super" is a mechanism. "It kind of controls what you can read" is not.

**Beat 3 — The concrete example, or the trap.** One sentence with a real Java identifier, or the classic gotcha. "`IOException` is checked, `NullPointerException` is unchecked" is a beat-3. "`Integer.valueOf(127) == Integer.valueOf(127)` is `true`, but `Integer.valueOf(128) == Integer.valueOf(128)` is `false`" is a beat-3.

**If the interviewer wants more, they ask.** Do not pre-emptively give three examples "just in case".

**What to do when you don't know.** Say "I'd want to check the spec on that, but my working memory is X". Do not bluff. The interviewer has heard bluffing before.

---

## 3. First Code

Here is the 3-beat template applied to **checked vs unchecked exceptions** — the concept most likely to open the round.

```
Interviewer: "What's the difference between checked and unchecked exceptions?"

You (Beat 1 — claim):
  "Checked exceptions the compiler forces you to handle or declare;
   unchecked ones you don't have to."

You (Beat 2 — mechanism):
  "Anything that extends RuntimeException or Error is unchecked;
   everything else that extends Exception is checked. The compiler
   walks the throws clause of every method you call."

You (Beat 3 — example / rule):
  "IOException is checked, NullPointerException is unchecked.
   Rule of thumb: checked for recoverable business errors the caller
   must handle, unchecked for programmer bugs."

Elapsed: about 20 seconds. Interviewer nods, moves on.
```

Notice what the answer does *not* contain: the history of checked exceptions in Java, opinions about whether they were a mistake, Kotlin's approach, `RuntimeException` vs `Error` semantics, or a code snippet. **All of those are follow-up material** — cover them only if asked.

---

## 4. Build Up — the 10 canonical concepts

Each subsection: the interviewer's question in one line, then the 3-beat answer, then the one gotcha the follow-up is most likely to hit.

### 4.1 Checked vs unchecked exceptions

**Q:** *"Advantages and disadvantages of checked vs unchecked exceptions?"*

**Beat 1 — claim.** Checked = compiler-enforced handling; unchecked = programmer's responsibility.

**Beat 2 — mechanism.** Anything extending `RuntimeException` or `Error` is unchecked; everything else extending `Exception` is checked. The compiler walks the `throws` clause of every method you call.

**Beat 3 — example.** `IOException` checked; `NullPointerException`, `IllegalArgumentException` unchecked. **Rule:** checked for recoverable business errors the caller must handle; unchecked for programmer errors and unrecoverable conditions.

**Gotcha follow-up.** "Advantages?" — checked forces the caller to think about error paths (compile-time safety). "Disadvantages?" — they pollute signatures and leak implementation details; developers wrap-and-rethrow just to satisfy the compiler.

**Study file:** [`04 Exceptions`](../04_exceptions.md).

---

### 4.2 Uses of `final`

**Q:** *"What are the uses of the `final` keyword?"*

**Beat 1 — claim.** `final` means "assign once, no override, no subclass" depending on where you put it.

**Beat 2 — mechanism.** Four positions: `final` **variable** → no reassignment; `final` **method** → no override; `final` **class** → no subclass; `final` **parameter / local** → effectively final for lambda / anonymous-class capture.

**Beat 3 — example / rule.** `final` **field** must be assigned exactly once — in a constructor, initializer, or declaration. This is what enables safe publication of immutable objects in concurrent code (`String`, `Integer`, records).

**Gotcha follow-up.** "Does `final` make an object immutable?" — **No.** `final List<String> l = new ArrayList<>();` means you can't reassign `l`, but you can still `l.add(...)`. `final` locks the reference, not the referent. **This is the #1 trap.**

**Study file:** [`03 OOP`](../03_oop_language.md).

---

### 4.3 Generics wildcards — `<? extends T>` vs `<? super T>` (PECS)

**Q:** *"Explain `<? extends T>` versus `<? super T>`. When would you use each?"*

**Beat 1 — claim.** **PECS — Producer Extends, Consumer Super.** `<? extends T>` produces `T`s (you read); `<? super T>` consumes `T`s (you write).

**Beat 2 — mechanism.** `List<? extends Animal>` = "some unknown subtype of Animal" — safe to *read* an `Animal`, unsafe to *add* anything except `null` (compiler doesn't know if the list is `List<Dog>` or `List<Cat>`). `List<? super Animal>` = "Animal or a supertype" — safe to *add* an `Animal`, but reading gives you `Object`.

**Beat 3 — example.** `Collections.copy(dest, src)` — `dest` is `List<? super T>` (writing), `src` is `List<? extends T>` (reading).

**Gotcha follow-up.** "Can I add `null` to `List<? extends T>`?" — **Yes**, `null` is compatible with every type. That's the only exception.

**Study file:** [`03 OOP §generics`](../03_oop_language.md).

---

### 4.4 Map key mutability

**Q:** *"Are map keys mutable?"*

**Beat 1 — claim.** They must be **effectively immutable**. Mutating a key after `put` breaks the map.

**Beat 2 — mechanism.** `HashMap` computes the bucket from `hashCode()` at insert time and caches it. If you mutate the key so its `hashCode` changes, the entry is stranded in the old bucket — `get()` and `containsKey()` look in the new bucket and return `null`. `TreeMap` uses `compareTo` — same problem if the sort key changes.

**Beat 3 — example / rule.** Use `String`, `Integer`, wrapper types, `record` types with immutable components. **Never** a mutable `List` or a mutable custom class as a key.

**Gotcha follow-up.** "What if I only mutate a field that doesn't affect `hashCode`?" — technically safe but fragile; someone will add that field to `hashCode` later and the map will break silently. Just use immutable keys.

**Study file:** [`02 Collections §hashcode-equals-contract`](../02_collections.md).

---

### 4.5 Does threading help pure CPU-bound code?

**Q:** *"If you have CPU-bound code, does threading make it faster?"*

**Beat 1 — claim.** No, unless you have multiple cores and the work is parallelisable.

**Beat 2 — mechanism.** One thread already saturates one core. Adding threads on the same core just adds context-switch overhead. On multi-core, threads help *only* up to the physical core count and *only* if the work has no data dependencies.

**Beat 3 — example.** Computing SHA-256 of one file is CPU-bound and serial — threads don't help. Computing SHA-256 of 1000 files in parallel is embarrassingly parallel — threads help up to `Runtime.getRuntime().availableProcessors()`.

**Gotcha follow-up.** "What about Python?" — Python has a GIL, so threads don't help CPU-bound code even on multi-core. Java has no GIL, so it does.

**Study file:** [`01 Concurrency §when-to-use-threads`](../01_concurrency.md).

---

### 4.6 When does multi-threading help performance?

**Q:** *"When does multi-threading actually help?"*

**Beat 1 — claim.** When threads spend time **blocked** (I/O, DB, network) — other threads can run.

**Beat 2 — mechanism.** A blocked thread parks the OS thread; the scheduler wakes another. If your workload is 90% I/O wait, going from 1 thread to 10 threads gets you ~10× throughput at almost no CPU cost.

**Beat 3 — example.** A web server handling 1000 concurrent requests where each waits ~50 ms on the database — perfect fit for a thread pool or, in Java 21+, virtual threads.

**Gotcha follow-up.** "What if my CPU-bound work is parallelisable?" — yes, use `parallelStream` or `ForkJoinPool`, bounded to the physical core count.

**Study file:** [`01 Concurrency §executor-service`](../01_concurrency.md).

---

### 4.7 How to speed up CPU-bound code

**Q:** *"CPU-bound code is slow. What do you do?"*

**Beat 1 — claim.** Algorithmic improvement first. Then micro-optimize. Threads last.

**Beat 2 — mechanism.** Priority order: (1) better big-O; (2) reduce boxing / allocations, use primitive arrays; (3) JIT-friendly code (no megamorphic call sites, no unnecessary reflection); (4) `parallelStream` for parallelisable CPU work; (5) horizontal scaling across processes / machines.

**Beat 3 — example / rule.** `O(n²)` → `O(n log n)` beats any thread trick. `int[]` beats `List<Integer>` because of autoboxing.

**Gotcha follow-up.** "Would you always parallelize?" — No; if the workload is small, `parallelStream` has fixed overhead (`ForkJoinPool.commonPool`) that dominates. Rule of thumb: parallelize only above ~10 000 elements or ~10 ms of serial work.

**Study file:** [`07 JVM §jit`](../07_jvm.md).

---

### 4.8 Shallow vs deep copy

**Q:** *"Difference between a shallow copy and a deep copy?"*

**Beat 1 — claim.** Shallow duplicates the outer object; deep recursively duplicates every reachable object.

**Beat 2 — mechanism.** Shallow copy shares references to inner objects — mutating them changes the "copy" too. Deep copy walks the object graph.

**Beat 3 — example.** Shallow: `new ArrayList<>(other)`, `Object.clone()` (default), `Arrays.copyOf`. Deep: copy constructor that clones every child; serialization round-trip; a `deepCopy()` you write yourself.

**Gotcha follow-up.** "What about records?" — records give you shallow copy semantics; the components are shared. If a component is a `List`, deep copying requires you to copy it explicitly.

**Study file:** [`02 Collections §copying`](../02_collections.md), [`03 OOP`](../03_oop_language.md).

---

### 4.9 Try-with-resources

**Q:** *"What is try-with-resources? Why is it better than try/finally?"*

**Beat 1 — claim.** Any `AutoCloseable` declared in the `try(...)` header is closed automatically in reverse order — even on exception.

**Beat 2 — mechanism.** Compiler generates the `finally { close(); }` for you. If both the try-block and `close()` throw, the `close()` exception is added as a *suppressed* exception on the original — retrievable via `Throwable.getSuppressed()`. This is why manual `try/finally` is worse: it either loses the original exception or is verbose to write right.

**Beat 3 — example.** `try (BufferedReader br = new BufferedReader(new FileReader(path))) { return br.readLine(); }` — reader is closed even if `readLine` throws.

**Gotcha follow-up.** "Can I have multiple resources?" — Yes, semicolon-separated: `try (X x = ...; Y y = ...) { ... }`. Closed right-to-left.

**Study file:** [`04 Exceptions §try-with-resources`](../04_exceptions.md).

---

### 4.10 `==` vs `.equals()` and the `Integer` cache

**Q:** *"Difference between `==` and `.equals()`? Any traps?"*

**Beat 1 — claim.** `==` compares reference identity for objects and value for primitives. `.equals()` compares content (if overridden — defaults to `==` if not).

**Beat 2 — mechanism.** For `String`, literals go into the intern pool so `"hi" == "hi"` is often `true`, but `new String("hi") == "hi"` is `false`. For `Integer`, autoboxing caches values `-128..127`; boxed 127 references are shared, boxed 128 are new objects each time.

**Beat 3 — example / rule.** `Integer.valueOf(127) == Integer.valueOf(127)` → `true`. `Integer.valueOf(128) == Integer.valueOf(128)` → `false`. Always use `.equals()` for object content comparison.

**Gotcha follow-up.** "What if I don't override `equals`?" — you inherit `Object.equals` which is identity, same as `==`. **Whenever you override `equals`, also override `hashCode`** — otherwise hash-based collections break.

**Study file:** [`05 Strings §pool`](../05_strings.md), [`03 OOP §equals-hashcode`](../03_oop_language.md).

---

## 5. Going Deep — follow-up traps

The interviewer will only follow up on a subset of the 10 — usually where you either sounded shakiest or where they want to see a senior signal. These are the follow-ups the workbook explicitly documents.

### 5.1 `final` on a reference vs on the referent

`final Object o = new Object();` — you cannot reassign `o`, but you can call any method on the object it points to. `final int[] a = {1, 2, 3};` — you cannot reassign `a`, but `a[0] = 999` is legal. The `final` keyword freezes the *binding*, not the *object*.

If an interviewer asks "how do I make a truly immutable list?" the answer is not `final List<...>`; it is `List.copyOf(list)` (returns an unmodifiable view) or `Collections.unmodifiableList(...)`.

### 5.2 Wildcard capture and lambda inference

`List<? extends Number>` — you can pass this to a helper that captures the wildcard as a specific type: `static <T extends Number> void print(List<T> l)`. Java 8's inference handles this — you don't need explicit type args.

The gotcha is `add`: given `List<? extends Number>`, you cannot `add(1)` even though `1` is a `Number`. The compiler doesn't know if the list is `List<Integer>` or `List<Double>`. Only `null` is safe.

### 5.3 `Integer` cache boundary

Exactly `-128` to `127` inclusive by default. Can be tuned via `-XX:AutoBoxCacheMax=NNN` — very few teams do this. The `Long` and `Short` caches also exist (same range); `Byte` cache covers the full byte range so `Byte == Byte` is always safe for equal values; `Boolean` caches `TRUE` and `FALSE`.

### 5.4 Happens-before via `synchronized` and `volatile`

If you're asked what makes threading correct (not just fast), name the **Java Memory Model** and **happens-before**. Writes before a `synchronized` release are visible to reads after the paired `synchronized` acquire; a write to a `volatile` field happens-before every subsequent read of the same field. This is why `int++` under `synchronized` is correct and why "just add `volatile`" is not enough for compound operations like increment.

### 5.5 `AutoCloseable` vs `Closeable`

`Closeable extends AutoCloseable` and narrows the throws clause to `IOException`. Prefer `AutoCloseable` for non-I/O resources (locks, transactions). `AutoCloseable.close()` should be idempotent — the doc says try to make it so — because try-with-resources will not double-call, but reusable resources might be closed manually first.

### 5.6 `String.intern()`

The intern pool is a JVM-managed hash of `String` instances. String literals are interned automatically at class-load time. `s.intern()` explicitly puts a runtime-constructed `String` in the pool and returns the canonical instance. Almost never useful in application code; occasionally used in memory-constrained environments to dedupe millions of copies of the same short string. Do not mention `intern()` unless the interviewer brings it up first.

---

## 6. Memory Aids

**Master mnemonic — 3 beats.** *Claim → Mechanism → Example.* Repeat this to yourself before the interview until it feels automatic.

| Concept | Mnemonic |
|---------|----------|
| PECS | **P**roducer **E**xtends, **C**onsumer **S**uper |
| Checked vs unchecked | **C**hecked = **C**ompiler-**c**hecked; **U**nchecked = **U**h-oh-a-bug |
| `final` positions | **V**ar / **M**ethod / **C**lass / **P**arameter — "VMCP" |
| Map key rule | **I**mmutable **k**eys — "IK" |
| Threading & CPU | **B**locking → threads help; **B**usy → threads don't |
| Shallow vs deep | **Sh**allow = **sh**ares insides; **D**eep = **d**uplicates every ring |
| Try-with-resources | Anything `AutoCloseable`, closed **r**everse of **d**eclared — "RD" |
| `==` vs `.equals()` | `==` **I**dentity, `.equals()` **C**ontent — "IC" |
| Integer cache | **12**8 negative to **12**7 positive — remember "**12**7 out, **12**8 fails" |

**If they ask X, first think Y:**

| If asked… | First think… | Then say… |
|-----------|--------------|-----------|
| `final` | reference vs referent | "the binding, not the object" |
| PECS | which side you read/write | "Producer Extends, Consumer Super" |
| Threading speed | is the work blocked or busy? | "threads help I/O-bound, not CPU-bound on one core" |
| `==` on `Integer` | is the value in [-128, 127]? | "boxed cache — 127 same reference, 128 new" |
| Shallow copy | did we duplicate the graph? | "outer duplicated, inners shared" |
| Try-with-resources | who calls `close()`? | "compiler-generated finally, reverse order" |
| Map key mutation | did the `hashCode` change? | "entry stranded — `get` returns null" |
| Checked exceptions | force the caller? | "compiler enforces handle-or-declare" |

---

## 7. Cheat Sheet — Rapid-Fire Q&A

### Q1: Checked vs unchecked?
**A:** Checked → compiler forces handle-or-declare (recoverable business errors, `IOException`). Unchecked → `RuntimeException` / `Error`, no compile requirement (programmer errors, `NullPointerException`).

### Q2: What does `final` do on a variable / method / class / parameter?
**A:** Variable — no reassignment. Method — no override. Class — no subclass. Parameter — effectively final for lambda / anonymous class capture. Field — assign exactly once.

### Q3: `<? extends T>` vs `<? super T>`?
**A:** PECS. Extends = producer (read `T`, cannot add anything but `null`). Super = consumer (write `T`, reads give `Object`).

### Q4: Can map keys be mutable?
**A:** They should be effectively immutable. Mutating a key after `put` strands the entry — `hashCode` moved but the bucket didn't. Use `String`, `Integer`, records.

### Q5: Does threading speed up CPU-bound code?
**A:** Only if parallelisable and machine has multiple cores. One core saturated is one core — extra threads just add context switches.

### Q6: When does multi-threading help performance?
**A:** I/O-bound work (blocking threads yield the core to others) or embarrassingly parallel CPU work across many cores.

### Q7: How to speed up CPU-bound code?
**A:** Algorithmic first. Then reduce boxing/allocations, use primitive arrays, JIT-friendly patterns, `parallelStream` for parallel work, horizontal scaling.

### Q8: Shallow vs deep copy?
**A:** Shallow duplicates the outer, shares inner references (`new ArrayList<>(other)`, `Object.clone()`). Deep duplicates recursively (copy constructor with recursion, serialization).

### Q9: What is try-with-resources? Why prefer it?
**A:** Any `AutoCloseable` declared in `try(...)` is closed in reverse order — even on exception. Original exception preserved; `close()` exceptions become suppressed.

### Q10: `==` vs `.equals()` on `Integer`?
**A:** `==` is reference identity for objects; boxed `Integer` values `-128..127` are cached so `==` accidentally works, above that it doesn't. Always `.equals()`.

### Q11 (bonus): What is effectively final?
**A:** A local variable that is never reassigned after its initialization. Lambdas and anonymous inner classes can capture effectively final variables without the `final` keyword.

### Q12 (bonus): When do you override `hashCode` and `equals`?
**A:** Always together. If you override one, override the other, or hash-based collections (`HashMap`, `HashSet`) break silently.

---

## 8. Self-Test

**Easy** (state answer aloud in 20 sec):
- [ ] Give 3 examples each of checked and unchecked exceptions.
- [ ] What are the 4 (or 5) positions where `final` can go?
- [ ] What does PECS stand for and why?
- [ ] Is `Integer.valueOf(127) == Integer.valueOf(127)` true or false?

**Medium** (state answer aloud in 30 sec):
- [ ] Explain why mutating a `HashMap` key after `put` orphans the entry.
- [ ] When would you use `parallelStream` and when would you not?
- [ ] Give a code example where try-with-resources hides the original exception you should have seen.
- [ ] Draw the difference between shallow and deep copy for `class Person { String name; Address addr; }`.

**Hard** (state answer aloud in 45 sec):
- [ ] What is the JMM guarantee that makes `synchronized` work for `int++`?
- [ ] Why does `final Object o` not make `o.field` immutable? How would you fix it?
- [ ] Why is `List<? extends Number>` unable to `add(1)`? What happens if you try?
- [ ] The `Integer` cache boundary is `[-128, 127]`. Why that range? (Hint: JLS 5.1.7)
- [ ] Given an `AutoCloseable` whose `close()` throws — what does the caller see?

---

## 9. Glossary

| Term | Plain-English meaning |
|------|----------------------|
| **Autoboxing** | The JVM automatically converting a primitive (`int`) to its wrapper (`Integer`) and back. |
| **Beat** (as used here) | One of the three sentences in the answer template — claim, mechanism, example. |
| **Checked exception** | Any `Throwable` extending `Exception` but not `RuntimeException` — compiler forces handle-or-declare. |
| **Effectively final** | A local variable never reassigned after initialization — can be captured by lambdas even without `final`. |
| **Happens-before** | JMM ordering relation: if A happens-before B, everything A wrote is visible to B. Established by `synchronized`, `volatile`, `Thread.start/join`, etc. |
| **Integer cache** | JVM-cached `Integer` instances for values `-128..127` shared across all boxed references. |
| **Intern pool** | JVM-managed hash of `String` instances. Literals are auto-interned; `s.intern()` puts a runtime string in. |
| **JMM (Java Memory Model)** | Specification of what values a thread is guaranteed to see for reads of shared variables. |
| **PECS** | Producer Extends, Consumer Super — mnemonic for choosing generic wildcards. |
| **Producer (in PECS)** | A collection you *read* from — use `<? extends T>`. |
| **Consumer (in PECS)** | A collection you *write* to — use `<? super T>`. |
| **Suppressed exception** | An exception attached to a primary exception via `Throwable.addSuppressed()`. Used by try-with-resources when `close()` throws. |
| **Unchecked exception** | `RuntimeException`, `Error`, or their subclasses — no compile requirement to handle. |
| **Wildcard capture** | Compiler assigning a fresh type variable to `?` so a helper method can operate on the specific (unknown) type. |

---

[← Interview structure](../00_INTERVIEW_STRUCTURE.md) · [Practice index](./karat-practice-INDEX.md) · [→ Phase 3 Canonical](./karat-phase3-canonical.md)

[↑ Back to top](#karat-phase-2--java-quick-fire-drill-canonical)
