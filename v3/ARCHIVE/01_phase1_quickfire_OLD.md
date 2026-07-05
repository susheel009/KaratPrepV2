# 01 — Phase 1 Quick-fire (Concepts, 5 min, sets tone)

> Interviewer names a topic. You have 20–30 seconds. Deliver **claim → mechanism → example**. Move on.
> This file: 15 concepts, ranked by probability. Tier 1 = drill until automatic. Tier 3 = skim.

---

## Priority Table (read this first, every study session)

Ranked by joint probability across the Citi workbook + typical Karat-Java community reports. Numbers are relative, not calibrated.

| Rank | Concept | Tier | Time to drill | Confirmed? |
|:----:|---------|:----:|:-------------:|:----------:|
| 1 | Checked vs unchecked exceptions | 🔴 1 | 5m | Workbook + community |
| 2 | `==` vs `.equals()` + Integer cache | 🔴 1 | 5m | Workbook + community |
| 3 | Uses of `final` (variable/method/class/param) | 🔴 1 | 5m | Workbook + community |
| 4 | Effectively final + lambda capture | 🔴 1 | 5m | Workbook + community |
| 5 | Try-with-resources vs try/finally | 🔴 1 | 5m | Workbook + community |
| 6 | Generics wildcards — PECS | 🔴 1 | 5m | Workbook + community |
| 7 | Shallow vs deep copy | 🟡 2 | 4m | Workbook + community |
| 8 | Map key mutability + hashCode/equals contract | 🟡 2 | 4m | Workbook + community |
| 9 | When does multi-threading help / not help? | 🟡 2 | 5m | Workbook |
| 10 | `synchronized` vs `volatile` vs `AtomicInteger` | 🟡 2 | 5m | Community-strong |
| 11 | `String` immutability + intern pool | 🟡 2 | 4m | Community-strong |
| 12 | `ArrayList` vs `LinkedList` vs `HashMap` internals | 🟡 2 | 5m | Community-common |
| 13 | Overloading vs overriding | 🟢 3 | 3m | Community-occasional |
| 14 | `Comparable` vs `Comparator` | 🟢 3 | 3m | Community-occasional |
| 15 | Java 8 features summary (Stream/Optional/Lambda) | 🟢 3 | 3m | Community-occasional |

**How to use.** Say each Tier-1 answer aloud in ≤30 sec, cover-then-recite, until fluent. Then Tier 2. Only if time: Tier 3.

**GEMINI HOOK.** If Gemini surfaces additional Citi-Karat concepts not listed above, paste them into `GEMINI_RESULTS.md` — I will fold them into this table with correct tier assignment.

---

## The 3-beat template (memorize this shape)

```
Beat 1 — CLAIM.      One sentence: what the thing IS.
Beat 2 — MECHANISM.  One sentence: HOW it works, with precise vocabulary.
Beat 3 — EXAMPLE.    One concrete Java identifier or the classic gotcha.
```

If you cannot deliver an answer in this shape in 30 sec, you don't know the concept. Drill it.

---

## Tier 1 — Drill until automatic

### 1. Checked vs unchecked exceptions

**Claim.** Checked exceptions the compiler forces you to handle or declare; unchecked ones you don't have to.

**Mechanism.** Anything extending `RuntimeException` or `Error` is unchecked; everything else extending `Exception` is checked. The compiler walks the `throws` clause of every method you call.

**Example.** `IOException` checked, `NullPointerException` unchecked. **Rule of thumb:** checked for recoverable business errors the caller must handle; unchecked for programmer bugs and unrecoverable conditions.

**Common follow-up.** *"Advantage?"* Compile-time safety. *"Disadvantage?"* Signature pollution + wrap-and-rethrow noise.

---

### 2. `==` vs `.equals()` and Integer cache

**Claim.** `==` is reference identity for objects, value for primitives. `.equals()` is content (if overridden — defaults to `==`).

**Mechanism.** `String` literals share the intern pool → `"a" == "a"` is `true`, but `new String("a") == "a"` is `false`. `Integer` autoboxing caches `-128..127` → `Integer.valueOf(127) == Integer.valueOf(127)` is `true`, `128` is `false`.

**Example.** Always use `.equals()` for object content comparison.

**Common follow-up.** *"Why the cache range?"* JLS 5.1.7 mandates -128..127 for autoboxed `Integer`. Configurable up via `-XX:AutoBoxCacheMax=N` but almost never done.

---

### 3. Uses of `final`

**Claim.** `final` means "assign once, no override, no subclass" depending on position.

**Mechanism.** Four spots: `final` **variable** → no reassignment; `final` **method** → no override; `final` **class** → no subclass; `final` **parameter** → effectively final for lambda capture. `final` **field** → assign exactly once (declaration, initializer, or constructor).

**Example.** `String` is `final class`. Records' components are effectively final.

**Trap follow-up.** *"Does `final` make an object immutable?"* **No.** `final List<String> l = new ArrayList<>();` still allows `l.add(...)`. `final` locks the *reference*, not the *referent*.

---

### 4. Effectively final + lambda capture

**Claim.** A local variable never reassigned after initialization is effectively final. Lambdas can capture effectively final locals without the `final` keyword.

**Mechanism.** Lambdas capture locals **by value**. The compiler enforces the "no reassignment" rule so the captured value is stable.

**Example.** Loop variable `i` in `for(int i=0;i<3;i++)` is NOT effectively final (`i++` reassigns). Copy to `final int captured = i;` inside the loop body to capture.

**Trap follow-up.** *"Can I mutate an object captured by lambda?"* Yes — `x.add(...)` on a captured `List` compiles. What you can't do is reassign the local: `x = new ArrayList<>()` fails.

---

### 5. Try-with-resources vs try/finally

**Claim.** Any `AutoCloseable` declared in the `try(...)` header is closed automatically in reverse order, even on exception.

**Mechanism.** Compiler generates the `finally { close(); }` for you. If both the try-body AND `close()` throw, the `close()` exception is added as a *suppressed* exception on the original (retrievable via `Throwable.getSuppressed()`).

**Example.** `try (BufferedReader br = new BufferedReader(new FileReader(p))) { return br.readLine(); }` — reader closes even if `readLine` throws.

**Follow-up.** Multiple resources? Semicolon-separated: `try (X x = ...; Y y = ...) { ... }`. Closed right-to-left.

---

### 6. Generics wildcards — PECS

**Claim.** PECS = **Producer Extends, Consumer Super.** `<? extends T>` produces `T`s (you read); `<? super T>` consumes `T`s (you write).

**Mechanism.** `List<? extends Animal>` = "some unknown subtype of Animal" — safe to read `Animal`, unsafe to `add` anything except `null`. `List<? super Animal>` = "Animal or a supertype" — safe to `add` an `Animal`, reads give `Object`.

**Example.** `Collections.copy(List<? super T> dest, List<? extends T> src)`. Writing → super; reading → extends.

**Gotcha.** `add(null)` is legal on any wildcard type — null is compatible with everything.

---

## Tier 2 — Drill hard

### 7. Shallow vs deep copy

**Claim.** Shallow duplicates the outer object, shares inner references. Deep recursively duplicates every reachable object.

**Mechanism.** Shallow: `new ArrayList<>(other)`, `Object.clone()` default, `Arrays.copyOf`. Mutating an inner still affects both. Deep: copy constructor that clones every child, or serialization round-trip.

**Example.** `List<Integer>` copy: shallow OK because `Integer` is immutable. `List<StringBuilder>` copy: shallow fails — both lists share the same builders.

**Records follow-up.** Records give shallow semantics; components are shared. Deep-copy needs explicit copying of mutable components.

---

### 8. Map key mutability + hashCode/equals contract

**Claim.** Map keys must be effectively immutable. Mutating a key after `put` orphans the entry.

**Mechanism.** `HashMap` computes bucket from `hashCode()` at insert time. If you mutate the key so its `hashCode` changes, the entry is stranded in the old bucket — `get()` looks in the new bucket, returns `null`. `TreeMap` uses `compareTo`, same issue.

**Contract.** Whenever you override `equals`, also override `hashCode`. Two equal objects MUST have the same hash code. Two unequal objects MAY have the same hash code (collision — legal).

**Example.** Use `String`, `Integer`, wrapper types, records (with immutable components) as keys. **Never** mutable custom classes.

---

### 9. When does multi-threading help / not help?

**Helps when:**
- **I/O-bound.** Threads block on I/O, other threads run. Web server, DB queries. Modern Java 21+: use virtual threads.
- **CPU-bound AND parallelisable AND multi-core.** Threads help up to physical core count. `parallelStream`, `ForkJoinPool`.

**Doesn't help when:**
- **CPU-bound + single-core.** One core saturated is one core. Extra threads = extra context-switch overhead.
- **Serial data dependencies.** Each step depends on the previous → no parallelism possible.

**Example.** SHA-256 of one file: no. SHA-256 of 1000 files: yes.

**Python note.** Python's GIL means threads don't help CPU-bound *even* on multi-core. Java has no GIL.

---

### 10. `synchronized` vs `volatile` vs `AtomicInteger`

**All three deal with shared mutable state.**

- **`volatile`** — visibility only. Writes to a `volatile` field are seen by other threads immediately. Does NOT make compound ops (like `x++`) atomic. Use for single-flag reads like `stopFlag`.
- **`synchronized`** — atomicity + visibility. Locks a monitor (the receiver for instance methods, the Class for static methods, or an explicit `synchronized(obj)` block). Compound ops safe inside.
- **`AtomicInteger`** — atomicity + visibility, without locking. CAS-based. Preferred for hot counters.

**Rule.** `x++` on shared state? Never use bare `volatile`. Use `AtomicInteger.incrementAndGet()` or `synchronized`.

---

### 11. `String` immutability + intern pool

**Claim.** `String` objects are immutable — every "mutation" returns a new `String`.

**Mechanism.** Fields are `final` (`value`, `hash`). Methods like `toUpperCase`, `substring`, `concat` return new instances. Enables safe sharing across threads and use as `HashMap` keys.

**Intern pool.** JVM-managed hash of `String` instances. Literals go in automatically at class-load. `s.intern()` puts a runtime string in and returns the canonical instance. `"a" + "b"` at compile time is folded and interned. `"a" + variable` is not — runs at runtime via `StringBuilder`.

**Example.** `("a"+"b") == "ab"` → `true` (constant folded). `("a"+var) == "ab"` → almost never `true`.

---

### 12. `ArrayList` vs `LinkedList` vs `HashMap` internals

**`ArrayList`.**
- Backed by a resizable `Object[]`.
- `get(i)` = O(1). `add(e)` amortized O(1), worst-case O(n) on resize (grows ~50%).
- Random access fast, insertion in middle slow.

**`LinkedList`.**
- Doubly-linked list of nodes.
- `get(i)` = O(n). `add(e)` at head/tail = O(1). Iterator traversal beats `get(i)` in a loop.
- Almost always slower than `ArrayList` in practice due to cache locality. Use rarely.

**`HashMap`.**
- Array of buckets. Each bucket = linked list (before Java 8), tree (after Java 8, once bucket exceeds 8 entries → "treeified").
- `put`/`get` = O(1) average, O(log n) worst-case (treeified bucket) after Java 8, O(n) before.
- Load factor 0.75. Rehashes at that threshold, doubling capacity.
- Iteration order NOT insertion order. `LinkedHashMap` preserves insertion order.

---

## Tier 3 — Skim if time

### 13. Overloading vs overriding

- **Overloading** — same method name, different parameters, same class (or subclass). Resolved at **compile time**. Return type / access can differ but that's not what disambiguates.
- **Overriding** — same signature, subclass replaces parent's implementation. Resolved at **runtime** (dynamic dispatch, via vtable).
- **Field access is NOT dispatch.** Access is by declared type (compile-time). This is the "field hiding" trap.

### 14. `Comparable` vs `Comparator`

- **`Comparable`** — interface implemented by the class itself. `compareTo(other)`. Defines the "natural ordering" (`String`, `Integer`, etc.).
- **`Comparator`** — external comparator. `compare(a, b)`. Lets you sort by multiple criteria or by fields you don't own.
- Java 8+: `Comparator.comparing(Person::getName).thenComparing(Person::getAge)`.

### 15. Java 8 features summary

- **Lambdas** — `(x, y) -> x + y`. Functional-interface instances.
- **Streams** — `list.stream().filter(...).map(...).collect(...)`. Lazy, single-use.
- **`Optional<T>`** — container for maybe-null. `map`, `flatMap`, `orElse`, `orElseThrow`. Don't use as field or parameter — for return types only.
- **Method references** — `Person::getName` (unbound), `person::getName` (bound), `Person::new` (constructor).
- **Default methods on interfaces** — allowed since Java 8. Enables API evolution.
- **`java.time`** — `Instant`, `LocalDate`, `Duration`, `Clock` (inject for testability).

---

## §Cheat Sheet — Rapid-Fire (30 sec each, aloud)

Cover the answer. Say your version aloud. Uncover.

1. **Checked vs unchecked?** Compiler-forces / not. `IOException` / `NullPointerException`. Rule: business-recoverable vs bugs.
2. **`==` vs `.equals()`?** Identity vs content. Integer cache -128..127. Always `.equals()` for objects.
3. **Uses of `final`?** Var no reassign, method no override, class no subclass, param effectively final. Field assign-once. Locks reference not referent.
4. **Effectively final?** Never-reassigned local. Lambdas capture by value; require it.
5. **Try-with-resources?** Any `AutoCloseable` in `try(...)`, closed reverse order, exceptions suppressed on the original.
6. **PECS?** Producer Extends (read), Consumer Super (write). `add(null)` always OK.
7. **Shallow vs deep?** Outer duplicated vs whole graph duplicated. `new ArrayList<>(other)` shallow.
8. **Map key mutability?** Effectively immutable. Mutation orphans the entry (bucket moves, entry doesn't).
9. **Threading help?** I/O-bound yes. CPU-bound only if parallelisable + multi-core. Single core saturated = no help.
10. **`synchronized` / `volatile` / `AtomicInteger`?** Atomicity+visibility / visibility-only / atomicity+visibility (lock-free CAS). `x++` needs first or third, not second.
11. **String immutability?** Fields final; every "mutation" returns new. Intern pool for literals + `intern()`. Enables safe sharing.
12. **`ArrayList` vs `LinkedList` vs `HashMap`?** Array-backed / doubly-linked / bucketed. O(1) get / O(n) get / O(1) avg get. Prefer `ArrayList` almost always.
13. **Overload vs override?** Compile-time (params) vs runtime (dispatch). Fields never dispatch — by declared type.
14. **`Comparable` vs `Comparator`?** Natural ordering (self) vs external. Chain with `thenComparing`.
15. **Java 8 headline features?** Lambdas, streams, `Optional`, method references, default methods, `java.time`.

---

## Common mistakes to avoid

- ❌ Rambling. If your answer takes 60+ seconds, you're losing the round.
- ❌ Saying "it kind of X" or "sort of Y". Say the precise term or say "I'd want to verify".
- ❌ Mixing Java versions. If asked about virtual threads without qualification, say "Java 21+".
- ❌ Confusing `final` with immutable. Practise the phrase "reference, not referent".
- ❌ Using `==` in your example when you meant `.equals()`. Slip = signal you don't actually know.

---

[← 00 Strategy](./00_STRATEGY.md) · [→ 02 Phase 2 Debug](./02_phase2_debug.md)
