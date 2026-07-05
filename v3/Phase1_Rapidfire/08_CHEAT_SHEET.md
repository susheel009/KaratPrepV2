# 08 — Phase 1 Cheat Sheet (Mon 11 AM–12 PM drill only)

> **Cover the answer. Say your version aloud. Uncover, compare.** 20–30 seconds each. Do NOT read the depth files during this drill.

---

## Data structures

**Q. `ArrayList` vs `LinkedList`?**
Array-backed vs doubly-linked. `ArrayList`: O(1) get, O(1) amortized add, O(n) middle-insert. `LinkedList`: O(n) get, O(1) head/tail. Prefer `ArrayList` almost always.

**Q. `HashMap` vs `TreeMap`?**
Bucket-array (O(1) avg) vs red-black tree (O(log n), sorted iteration). `HashMap` load factor 0.75, treeifies buckets over 8 entries (Java 8+).

**Q. `LinkedHashMap`?**
`HashMap` + insertion-order linked list. Access-order mode + `removeEldestEntry` → LRU cache in 5 lines.

**Q. Iteration order of `HashMap`?**
NOT guaranteed. Use `LinkedHashMap` for insertion, `TreeMap` for sorted.

**Q. Modifying a collection during iteration?**
`ConcurrentModificationException`. Fix: `Iterator.remove()` or `list.removeIf(pred)`.

---

## Equality + hashing

**Q. `==` vs `.equals()`?**
Reference identity vs content. Always `.equals()` for objects. Integer cache -128..127. String literals share intern pool.

**Q. `hashCode()`/`equals()` contract?**
If override one, override both. `a.equals(b)` ⇒ `a.hashCode() == b.hashCode()`. Missing hashCode → HashMap breaks.

**Q. Integer cache boundary?**
-128 to 127 inclusive. `Integer.valueOf(127) == Integer.valueOf(127)` → true. `128 == 128` (as `Integer`) → false.

**Q. String pool?**
JVM-managed. Literals interned automatically. `new String("x") != "x"`. `.intern()` puts runtime string in pool.

---

## `final` + immutability

**Q. Uses of `final`?**
Variable no-reassign, method no-override, class no-subclass, param effectively final for lambda capture. Field assign-once.

**Q. Does `final` make an object immutable?**
No. Locks the **reference**, not the **referent**. `final List<String> l` still allows `l.add(...)`.

**Q. Effectively final?**
Local never reassigned after init. Lambdas capture by value; require it.

**Q. How to make a class immutable?**
Final class, private final fields, no setters, constructor init, defensive copy in/out for mutable fields.

**Q. `String` immutability trap?**
`s.toUpperCase()` returns new String. Must assign: `s = s.toUpperCase();`.

---

## Exceptions

**Q. Checked vs unchecked?**
Compiler-forced vs not. `IOException` checked, `NullPointerException` unchecked. Rule: business-recoverable vs bugs.

**Q. Try-with-resources?**
Any `AutoCloseable` in `try(...)` closed reverse-order, even on exception. Original preserved; close() exceptions get `.getSuppressed()`.

**Q. Fall-through in switch?**
Missing `break` → executes next case. Use `break;` or Java 14+ arrow `case x -> y;`.

**Q. `finally` return trap?**
`return` in `finally` overrides try/catch return silently. Never `return` from `finally`.

---

## Concurrency

**Q. `synchronized` vs `volatile` vs `AtomicInteger`?**
Atomicity+visibility (lock) / visibility-only / atomicity+visibility (CAS). `x++` needs first or third, not second.

**Q. `run()` vs `start()`?**
`start()` new thread, runs `run()` on it. `run()` calls on current thread — no threading. Common bug.

**Q. Race condition?**
Multiple threads access shared state, ≥1 writes, outcome depends on interleaving. Fix: sync, atomic, or lock.

**Q. Deadlock — 4 conditions?**
Mutual exclusion, hold-and-wait, no preemption, circular wait. Break any one → no deadlock. Easiest: consistent lock order.

**Q. `wait()` vs `sleep()`?**
`wait()` releases lock, must be in `synchronized`. `sleep()` holds locks. `wait` in a `while`, not `if` (spurious wakeups).

**Q. `ExecutorService` shutdown?**
`shutdown()` — no new tasks, finish existing. `shutdownNow()` — interrupt. Always shut down.

**Q. Virtual threads?**
Java 21+. Cheap, millions per JVM. For I/O-bound. `synchronized` still pins carrier (fixed Java 24+).

---

## Streams + `Optional`

**Q. `map` vs `flatMap`?**
1→1 vs 1→many + flatten. `flatMap` when mapper returns a stream/collection.

**Q. `Optional` — when to use?**
Return type only. Not field/parameter/Map value. Use `.map/.flatMap/.orElse/.orElseThrow`.

**Q. When NOT to use `parallelStream`?**
Small collections, cheap ops, I/O-bound, order-sensitive, shared mutable state. Fixed `ForkJoinPool.commonPool` overhead dominates below ~10k elements.

**Q. Side effects in streams?**
Avoid. Pipelines should be pure. Collect at end via `.toList()` / `.collect(...)`.

**Q. Reusing a stream?**
`IllegalStateException`. Terminal op consumes.

---

## JVM + GC

**Q. Heap generations?**
Young (Eden + 2 Survivor) → Old (Tenured). Minor GC = Young. Major/Full = Old + Young.

**Q. Modern default GC?**
G1 (since Java 9). Region-based, concurrent, low-pause.

**Q. ZGC vs G1?**
ZGC targets sub-ms pauses, larger heaps. G1 default general-purpose.

**Q. GC roots?**
Thread stack locals, static fields, JNI, active threads, monitor locks.

**Q. What's on stack vs heap?**
Primitives + refs → stack. Objects → heap. Method frames → stack. Static fields → metaspace.

**Q. StackOverflow vs OutOfMemory?**
Recursion too deep vs heap exhausted (or metaspace exhausted).

**Q. `finalize()`?**
Deprecated. Use `AutoCloseable` or `Cleaner`.

---

## System design lite (Citi-flavored, Gemini reports)

**Q. SQL vs NoSQL for banking?**
Default SQL (ACID for ledger). NoSQL for logs, cache, activity, market data.

**Q. CAP theorem for banking application?**
CP. Stale balance is worse than brief unavailability. Sync replication for RPO/RTO.

**Q. GET vs POST?**
Read (idempotent, cacheable, URL params) vs create/mutation (body, non-idempotent, non-cacheable by default).

**Q. Database index — trade-off?**
Faster reads (O(log n) B-tree) vs slower writes + disk + memory. Add on high-cardinality WHERE/JOIN/ORDER-BY columns.

**Q. Load balancing — L4 vs L7?**
L4 by IP/port, fast, protocol-agnostic. L7 by URL/header, enables path routing / sticky sessions / TLS termination.

**Q. Website slow — first 3 checks?**
(1) DB slow query / N+1 / missing index. (2) Server CPU/memory/APM. (3) Client-side page weight / blocking JS.

**Q. Deduplication of large files?**
Hash (SHA-256), compare hashes. Fall back to byte-by-byte only on hash match (collision defence).

---

## OOP quickies

**Q. Overloading vs overriding?**
Compile-time by param types vs runtime by receiver type. Fields NEVER dispatch — by declared type.

**Q. Composition vs inheritance?**
Prefer composition. Inheritance couples to base internals (fragile base class). Has-a > is-a.

**Q. Interface vs abstract class?**
Interface: no state, multiple inheritance, contract. Abstract: state + code, single inheritance.

**Q. `Comparable` vs `Comparator`?**
Natural ordering (self) vs external. Chain with `.thenComparing`. Reverse with `.reversed()`.

---

## Generics

**Q. PECS?**
Producer Extends (`<? extends T>` — read), Consumer Super (`<? super T>` — write). `Collections.copy(dest super, src extends)`.

**Q. Type erasure?**
Generic type info removed at runtime. `List<String>` and `List<Integer>` are same `Class` object at runtime. Can't `new T()`. Can't `instanceof List<String>`.

---

## Exception classes to name

| Trap | Exception |
|------|-----------|
| `printf` too few args | `MissingFormatArgumentException` |
| `Stream` used twice | `IllegalStateException` |
| Structural mod in iteration | `ConcurrentModificationException` |
| Null autoboxing | `NullPointerException` |
| Mutating `List.of(...)` | `UnsupportedOperationException` |
| `Integer.parseInt("foo")` | `NumberFormatException` |
| `int / 0` | `ArithmeticException` |
| `arr[-1]` / `arr[len]` | `ArrayIndexOutOfBoundsException` |
| Invalid cast | `ClassCastException` |
| Optional `.get()` on empty | `NoSuchElementException` |
| `Thread.sleep(-1)` | `IllegalArgumentException` |

---

## Version tags (drop unprompted)

- `List.of(...)`, private interface methods → Java 9
- Text blocks → Java 15
- Records, `Stream.toList()`, `Pattern matching for instanceof` → Java 16
- Sealed classes → Java 17
- Pattern matching for `switch`, virtual threads → Java 21
- `synchronized` carrier pinning fixed → Java 24+

---

## The 3-beat template (memorize the shape)

```
Claim → Mechanism → Example
```

Every answer. Every time. If you can't say it in 3 sentences totaling 20-30 sec, you don't know it — flag as weak and drill it.

---

[← Back to 00_README](./00_README.md) · [Phase 2 →](../Phase2_Debugging/00_README.md)
