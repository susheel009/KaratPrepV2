# 07 — Most-Asked Phase 1 Concepts (Ranked)

> **Every entry has a source citation.** No "trust me" claims.
> Sources: `[prep doc]` = the Citi Karat prep doc (topic-area source of truth). `[workbook]` = Citi Karat workbook Q&A. `[community]` = aggregated community reports (Reddit / Blind / Glassdoor / LeetCode Discuss). `[verified]` = independently web-verified. `[general Java]` = broadly known.

---

## Priority table

| Rank | Topic | Tier | Sources | Time |
|:----:|-------|:----:|---------|:----:|
| 1 | **HashMap vs TreeMap vs ArrayList vs LinkedList** | 🔴 1 | [prep doc] + [community ~15 reports] + [verified: Karat frequency counting ~40%+] | 5 min |
| 2 | **`==` vs `.equals()` + Integer cache + String pool** | 🔴 1 | [prep doc Q2 asked verbatim] + [workbook Q4] + [community + WS: `==` classic Karat trap] | 5 min |
| 3 | **`hashCode()`/`equals()` contract** | 🔴 1 | [prep doc explicit] + [community snippet #4 direct Citi report] | 5 min |
| 4 | **Checked vs unchecked exceptions** | 🔴 1 | [workbook explicit] + [prep doc "exceptions"] + [general Java] | 4 min |
| 5 | **Immutability + `String`/`StringBuilder`** | 🔴 1 | [prep doc explicit] + [community snippet #7] | 4 min |
| 6 | **`synchronized` / `volatile` / `ExecutorService`** | 🔴 1 | [prep doc explicit] + [community ~6 reports] + [workbook Q10] | 5 min |
| 7 | **Streams: `map` vs `flatMap` + `Optional`** | 🔴 1 | [prep doc explicit] + [community ~8 reports] | 5 min |
| 8 | **Uses of `final` (var / method / class / param)** | 🟡 2 | [workbook explicit] + [general Java common quickfire] | 4 min |
| 9 | **Effectively final + lambda capture** | 🟡 2 | [workbook Q3, Q9 both asked] | 4 min |
| 10 | **Threading vs processes; concurrency vs parallelism** | 🟡 2 | [prep doc explicit] | 4 min |
| 11 | **Race conditions + deadlocks (definitions)** | 🟡 2 | [prep doc explicit] | 3 min |
| 12 | **Stack vs heap** | 🟡 2 | [prep doc explicit] | 3 min |
| 13 | **Try-with-resources vs try/finally** | 🟡 2 | [workbook explicit] + [general Java] | 3 min |
| 14 | **Generics wildcards — PECS** | 🟡 2 | [workbook explicit] | 4 min |
| 15 | **Shallow vs deep copy** | 🟡 2 | [workbook explicit] | 3 min |
| 16 | **JVM garbage collection at high level** | 🟡 2 | [community ~8 reports] + [prep doc "stack vs heap" adjacent] | 5 min |
| 17 | **SQL vs NoSQL + when to use each** | 🟢 3 | [community ~12 reports for Citi] | 3 min |
| 18 | **CAP theorem for a banking application** | 🟢 3 | [community ~10 reports specific to Citi banking] | 3 min |
| 19 | **RESTful APIs / GET vs POST** | 🟢 3 | [community ~7 reports] | 3 min |
| 20 | **Database index — purpose + trade-off** | 🟢 3 | [community ~5 reports] | 2 min |
| 21 | **Load balancing — 30-sec intuition** | 🟢 3 | [community ~4 reports] | 2 min |

**Estimated time to fluent recall on all 21:** ~75 min. Drill Tier 1 (Rank 1–7) until instant, Tier 2 until fluent, Tier 3 until you can produce a passable 20-sec answer.

---

# Tier 1 — DRILL UNTIL INSTANT

## Rank 1 — HashMap vs TreeMap vs ArrayList vs LinkedList
**Source:** [prep doc] + [community top ~15 reports] + [verified: Karat data-structure questions ~40%+ frequency]

**Claim.** Different data structures with different performance trade-offs.

**Mechanism.**
- **`ArrayList`** — resizable `Object[]`. `get(i)` O(1). `add(e)` amortized O(1), worst O(n) on resize (grows ~50%).
- **`LinkedList`** — doubly-linked list. `get(i)` O(n). `add(head/tail)` O(1). Almost always slower than `ArrayList` in practice due to cache misses. Rarely used.
- **`HashMap`** — array of buckets, each bucket is a linked list → treeified when >8 entries (Java 8+). `put`/`get` O(1) avg, O(log n) worst-case (treeified bucket). Iteration order NOT insertion order. Load factor 0.75.
- **`TreeMap`** — red-black tree. `put`/`get` O(log n). Keys iterated in sorted order. Needs `Comparable` keys or a `Comparator`.

**Example.**
- Random access + many appends → `ArrayList`.
- Sorted iteration required → `TreeMap`.
- O(1) lookup by key → `HashMap`.
- Insertion order preserved → `LinkedHashMap`.

**Follow-up.** *"Why is `HashMap` load factor 0.75?"* Trade-off between space and collision probability. Beyond 0.75 collisions rise fast; below 0.75 wastes buckets.

---

## Rank 2 — `==` vs `.equals()` + Integer cache + String pool
**Source:** [prep doc Q2 asked verbatim in a reported interview] + [workbook Q4] + [community + WS]

**Claim.** `==` compares reference identity for objects and value for primitives. `.equals()` compares content (if overridden — defaults to `==` if not).

**Mechanism.**
- String literals go into the JVM's **intern pool** at class-load time → `"hello" == "hello"` is `true`.
- `new String("hello") == "hello"` is `false` (fresh heap object outside pool).
- `Integer` autoboxing caches values `-128..127`. Two boxed `Integer(127) == Integer(127)` = `true`. `Integer(128) == Integer(128)` = `false`.

**Example / rule.** Always use `.equals()` for object content comparison. `==` on wrappers is a trap.

**Direct connection to your Q2 interview snippet:**
```java
StockAlert alert1 = new StockAlert(100);   // 100 in cache
System.out.println(alert1.isAtThreshold(100));   // true — SAME cached Integer

StockAlert alert2 = new StockAlert(150);   // 150 OUTSIDE cache (>127)
System.out.println(alert2.isAtThreshold(150));   // false — different Integer objects
```
Fix: change `return currentPrice == threshold;` to `return currentPrice.equals(threshold);` or unbox: `return currentPrice.intValue() == threshold.intValue();`.

---

## Rank 3 — `hashCode()` / `equals()` contract
**Source:** [prep doc explicit — "equals/hashCode contract"] + [community snippet #4 — direct Citi Karat report of "missing hashCode() → `map.get()` returns null"]

**Claim.** If you override `equals`, you MUST override `hashCode`. Break this and `HashMap`/`HashSet` silently fail.

**Mechanism.** The contract:
1. If `a.equals(b)` is `true`, then `a.hashCode() == b.hashCode()` MUST be `true`.
2. If `a.hashCode() == b.hashCode()`, it does NOT imply `a.equals(b)` (collisions are legal).
3. `hashCode()` must be consistent — same object, same hash (unless equals-relevant fields change).
4. `equals()` must be reflexive, symmetric, transitive, consistent, and `null → false`.

**Why it matters.** `HashMap.put(key, v)` uses `hashCode()` to pick the bucket. `get(key)` uses `hashCode()` to find the bucket, then `equals()` to find the entry. Missing `hashCode()` = new key defaults to `Object.hashCode()` (identity-based) → different bucket → `null` return even though `equals` would match.

**Example.**
```java
class AccountKey {
    int id;
    public boolean equals(Object o) {
        return o instanceof AccountKey && ((AccountKey)o).id == this.id;
    }
    // MISSING hashCode() → BUG
}
Map<AccountKey, Integer> m = new HashMap<>();
m.put(new AccountKey(1), 100);
m.get(new AccountKey(1));   // → null (different identity hashes)
```
Fix: `public int hashCode() { return Objects.hash(id); }`.

---

## Rank 4 — Checked vs unchecked exceptions
**Source:** [workbook explicit] + [prep doc "exceptions"] + [general Java]

**Claim.** Checked exceptions the compiler forces you to handle-or-declare; unchecked ones you don't have to.

**Mechanism.** Anything extending `RuntimeException` or `Error` is unchecked. Everything else extending `Exception` is checked. Compiler walks the `throws` clause of every method you call.

**Example.** `IOException` checked. `NullPointerException`, `IllegalArgumentException` unchecked. **Rule of thumb:** checked for recoverable business errors the caller must handle; unchecked for programmer bugs and unrecoverable conditions.

**Follow-up.** *"Advantages?"* Compile-time safety. *"Disadvantages?"* Signature pollution, wrap-and-rethrow noise, checked-in-lambda friction.

---

## Rank 5 — Immutability + `String` / `StringBuilder`
**Source:** [prep doc explicit — "immutability, String/StringBuilder"] + [community snippet #7 verbatim Citi report]

**Claim.** `String` is immutable — every "mutation" returns a new `String`. `StringBuilder` is a mutable buffer for building strings efficiently.

**Mechanism.** `String` fields (`value`, `hash`) are `final`. Methods like `toUpperCase()`, `replace()`, `substring()`, `trim()` return NEW `String` instances — they don't modify the receiver. `StringBuilder` uses an internal char array that grows in place; `append()` mutates.

**Example / classic trap.**
```java
String company = "citi bank";
company.toUpperCase();        // return value discarded!
company.replace("bank", "group"); // return value discarded!
System.out.println(company);  // still prints "citi bank"
```
Fix: `company = company.toUpperCase();`.

**Why it matters.**
- Enables safe sharing across threads (immutable = thread-safe by default).
- Enables use as `HashMap` keys.
- Enables the intern pool.
- `StringBuilder` for concat loops — `String s = ""; for(...) s += x;` creates N intermediate `String` objects.

---

## Rank 6 — `synchronized` / `volatile` / `ExecutorService`
**Source:** [prep doc explicit — "synchronized/locks, volatile/visibility, thread pools (ExecutorService)"] + [community ~6 reports] + [workbook Q10]

**Claim.** All three deal with concurrency but at different levels.

**Mechanism.**
- **`synchronized`** — atomicity + visibility. Locks a monitor (receiver for instance methods, `Class` object for static). Compound ops safe inside.
- **`volatile`** — visibility ONLY. Writes seen by other threads immediately. Does NOT make compound ops (`x++`) atomic. Use for single-flag reads like `boolean stopFlag`.
- **`AtomicInteger` / `AtomicReference`** — atomicity + visibility, lock-free CAS. Preferred for hot counters.
- **`ExecutorService`** — thread pool. `Executors.newFixedThreadPool(n)`, `newCachedThreadPool()`, `newSingleThreadExecutor()`. Preferred over raw `new Thread()`. Java 21+: `Executors.newVirtualThreadPerTaskExecutor()` for virtual threads.

**Example.**
- `x++` on shared state → `AtomicInteger.incrementAndGet()` or `synchronized`. **Never bare `volatile`.**
- `boolean stopFlag` → `volatile` is enough.

**Follow-up "concurrency pitfalls" (mentioned explicitly in prep doc):**
- **Race condition** — non-atomic compound ops on shared state.
- **Deadlock** — 2+ threads waiting on locks held by each other. Fix: acquire locks in the same order everywhere.
- **Starvation** — a thread never gets the lock. Fix: fair `ReentrantLock(true)`.
- **Livelock** — threads react to each other and never progress.

---

## Rank 7 — Streams: `map` vs `flatMap` + `Optional`
**Source:** [prep doc explicit — "map vs flatMap, Optional usage, side effects, when not to use parallel streams"] + [community ~8 reports]

**Claim.** Streams enable functional-style pipeline operations. `map` transforms 1→1. `flatMap` transforms 1→many and flattens. `Optional` is a maybe-null container.

**Mechanism.**
- **`map(fn)`** — apply `fn` to each element, produce a stream of same size.
- **`flatMap(fn)`** — apply `fn` (returns a stream) to each element, then flatten into one stream. Used when each input produces MULTIPLE outputs.
- **`Optional<T>`** — represents "maybe a T". Methods: `isPresent()`, `get()`, `orElse(default)`, `orElseThrow()`, `map(fn)`, `flatMap(fn)`, `ifPresent(consumer)`.
- **Side effects in streams — avoid.** Streams should be pure. `.forEach(list::add)` when building a collection → prefer `.collect(Collectors.toList())`.
- **When NOT to use `parallelStream`:** small collections (fixed overhead of `ForkJoinPool.commonPool` dominates); operations with shared mutable state; expensive per-element operations that don't parallelize well; when order matters (parallel doesn't guarantee).

**Examples.**
```java
// map — 1→1
List<Integer> squares = nums.stream().map(n -> n*n).toList();

// flatMap — 1→many
List<Integer> flat = lists.stream()
    .flatMap(List::stream)
    .toList();

// Optional
Optional<User> maybe = repo.findById(id);
String name = maybe.map(User::getName).orElse("Anonymous");
```

**Common Optional traps.**
- Don't use `Optional` as a field or a parameter — for return types only. It's not `Serializable` and adds heap allocation cost.
- `.get()` without `.isPresent()` check → `NoSuchElementException`. Use `.orElse()` or `.orElseThrow()`.

---

# Tier 2 — DRILL HARD

## Rank 8 — Uses of `final`
**Source:** [workbook explicit — asked "uses of final keyword"] + [general Java]

**Claim.** Assign-once / no-override / no-subclass depending on position.

**Four positions.**
- `final` **variable** → no reassignment.
- `final` **method** → cannot be overridden by subclass.
- `final` **class** → cannot be subclassed (e.g., `String`, wrapper types, records).
- `final` **parameter / local** → effectively final for lambda / anonymous-class capture.
- `final` **field** → assign exactly once (declaration, initializer, or constructor).

**Trap follow-up.** *"Does `final` make an object immutable?"* **No.** `final List<String> l = new ArrayList<>();` still allows `l.add(...)`. **`final` locks the reference, not the referent.**

---

## Rank 9 — Effectively final + lambda capture
**Source:** [workbook Q3 asked verbatim] + [workbook Q9 asked verbatim] — this is a workbook **canonical trap**.

**Claim.** An effectively final local is one never reassigned after initialization. Lambdas can capture effectively final locals without `final`.

**Mechanism.** Lambdas capture by value. Compiler enforces "no reassignment" so captured value is stable.

**Two traps in same category:**
1. Loop variable in a lambda: `for(int i=0;i<3;i++) list.add(() -> i);` — compile error, `i` is reassigned by `i++`. Fix: `final int captured = i;` inside loop.
2. Reassignment inside lambda: `Runnable r = () -> myList = new ArrayList<>();` — compile error. Fix: `AtomicReference<List<String>>`, then `ref.set(...)`.

**But:** MUTATING a captured object is legal: `Runnable r = () -> myList.add("x");` compiles.

---

## Rank 10 — Threads vs processes; concurrency vs parallelism
**Source:** [prep doc explicit — "threads vs processes, concurrency vs parallelism"]

**Threads vs processes.**
- **Process** — OS-level unit of isolation. Own address space, own file handles. Expensive to create. Communicate via IPC.
- **Thread** — a lightweight unit inside a process. Shares memory with sibling threads. Cheap to create. Communicate via shared memory (with synchronization).

**Concurrency vs parallelism.**
- **Concurrency** — dealing with multiple tasks at once. Interleaving. Can happen on a single core.
- **Parallelism** — doing multiple tasks at exactly the same instant. Requires multiple cores.
- *"Concurrency is about structure, parallelism is about execution."* — Rob Pike.

**Example.** A single-core CPU running 100 goroutines is concurrent, not parallel. A 4-core machine running `parallelStream` on 4 tasks is both.

---

## Rank 11 — Race conditions + deadlocks (definitions)
**Source:** [prep doc explicit — "race conditions, deadlocks"]

**Race condition.** Two or more threads access shared state concurrently, at least one is a write, and the outcome depends on the interleaving. Classic: `x++` from two threads.

**Deadlock.** Two or more threads each holding a lock the other needs. Neither progresses. Requires four conditions (Coffman): mutual exclusion, hold-and-wait, no preemption, circular wait. Break any one → no deadlock.

**Fix deadlock:** acquire locks in a consistent global order. Or use `tryLock` with timeout and back off.

---

## Rank 12 — Stack vs heap
**Source:** [prep doc explicit — "stack vs heap"]

**Stack.** Per-thread. Stores method call frames: local primitives, references to heap objects, return addresses. LIFO. Fast allocation/deallocation. Small size (default 512 KB – 1 MB per thread).

**Heap.** Shared across threads. Stores all `new`-allocated objects. GC-managed. Divided into Young (Eden + Survivor) and Old generations in most GCs.

**Rule of thumb.**
- Primitive local: on stack.
- Object reference (local): on stack; object itself on heap.
- Object field: on heap (inside its owning object).
- Method call: pushes a frame onto the calling thread's stack.

**Escape analysis (JIT):** if the JIT proves an object never escapes the method, it may allocate on the stack — but this is invisible from your code.

---

## Rank 13 — Try-with-resources vs try/finally
**Source:** [workbook explicit — asked "try-with-resources"] + [general Java]

**Claim.** Any `AutoCloseable` in the `try(...)` header is closed automatically in reverse order, even on exception.

**Mechanism.** Compiler generates the `finally { close(); }` for you. If both the try-body AND `close()` throw, the `close()` exception is added as a *suppressed* exception on the original (retrievable via `Throwable.getSuppressed()`). Manual `try/finally` typically loses the original.

**Multi-resource.** `try (X x = ...; Y y = ...) { ... }` — closed right-to-left.

---

## Rank 14 — Generics wildcards — PECS
**Source:** [workbook explicit — asked "generics wildcards"]

**Claim.** PECS: **P**roducer **E**xtends, **C**onsumer **S**uper.

**Mechanism.**
- `List<? extends T>` = "some unknown subtype of T" — safe to READ a T. Cannot ADD except `null`.
- `List<? super T>` = "T or a supertype" — safe to WRITE a T. Reads give `Object`.

**Example.** `Collections.copy(List<? super T> dest, List<? extends T> src)`. Write side: super. Read side: extends.

---

## Rank 15 — Shallow vs deep copy
**Source:** [workbook explicit — asked "shallow vs deep copy"]

**Shallow.** Duplicates the outer object, shares references to inner objects. `new ArrayList<>(other)`, `Arrays.copyOf`, `Object.clone()` default. Mutation of an inner still affects both.

**Deep.** Duplicates the entire object graph recursively. Achieved via copy constructor that clones every child, or serialization round-trip.

**Records give shallow semantics.** Components are shared. Deep copy needs explicit copying of mutable components.

---

## Rank 16 — JVM garbage collection at high level
**Source:** [community ~8 reports] + [prep doc "stack vs heap"]

**Claim.** JVM automatically reclaims memory occupied by unreachable objects. You don't `free()` in Java.

**Mechanism (high level).**
- **Generational hypothesis:** most objects die young. So JVM splits heap into **Young** (Eden + 2 Survivor) and **Old** generations.
- **Minor GC:** frequent, fast, collects Young.
- **Major/Full GC:** less frequent, slower, collects Old (and often Young too).
- Modern collectors (G1, ZGC, Shenandoah) are concurrent — mostly non-stop-the-world.

**When you're asked, name-drop:**
- `G1GC` — default since Java 9. Region-based. Low-pause.
- `ZGC` — sub-ms pauses. Larger heaps.
- `SerialGC`, `ParallelGC` — older, single/multi-threaded stop-the-world.

**Reachability.** An object is garbage-collectable when no live thread reference chain reaches it (from GC roots: thread stacks, static fields, JNI, etc.).

---

# Tier 3 — SKIM (per community, Citi asks these)

## Rank 17 — SQL vs NoSQL
**Source:** [community ~12 Citi reports]

- **SQL** — relational, structured schema, ACID transactions, JOINs. Postgres, MySQL, Oracle.
- **NoSQL** — schemaless or flexible schema, horizontal scaling, eventual consistency. MongoDB (document), Cassandra (wide-column), Redis (KV), Neo4j (graph).
- **Use SQL when:** strong consistency, complex queries, relational data (foreign keys), transactions across entities.
- **Use NoSQL when:** massive scale, flexible schema, denormalized reads, geo-distribution.
- **Banking (Citi-flavor):** default SQL for transactions/ledger. NoSQL for logs, session data, cache.

## Rank 18 — CAP theorem for a banking application
**Source:** [community ~10 reports for banking domain]

- **CAP:** Consistency, Availability, Partition tolerance. Choose 2 of 3 under partition.
- **Banking answer:** typically **CP** (consistency + partition tolerance). Loss of availability (temporary downtime) beats inconsistent balances.
- Say: *"For core banking ledger, we favor CP — a temporary read failure is safer than showing a stale balance that's since been debited."*
- For non-critical (product recommendations, activity feed): AP is acceptable.

## Rank 19 — RESTful APIs / GET vs POST
**Source:** [community ~7 reports]

- **REST** — architectural style. Resources identified by URLs. Stateless. Uses HTTP verbs. Representations (JSON usually).
- **GET** — read. Idempotent. Cacheable. Params in URL. Should NOT change server state.
- **POST** — create / non-idempotent action. Body carries payload. Not cacheable by default.
- Others: PUT (idempotent update/replace), PATCH (partial update), DELETE (remove).

## Rank 20 — Database index
**Source:** [community ~5 reports]

- **Purpose:** speed up read queries by pre-building a sorted structure (B-tree typically) over one or more columns.
- **Trade-off:** faster reads, SLOWER writes (index maintained on every insert/update/delete). Extra disk space.
- **Types:** primary (implicit unique), secondary, composite, unique, partial, covering.
- **When to add:** high-cardinality columns in WHERE clauses, JOIN keys, ORDER BY columns.
- **When NOT to add:** low-cardinality columns (bool), small tables, write-heavy tables with rare reads.

## Rank 21 — Load balancing
**Source:** [community ~4 reports]

- **Purpose:** distribute requests across multiple servers to increase throughput, tolerate failures, and enable horizontal scaling.
- **Layer 4 (transport, TCP):** distributes by IP/port. Fast, protocol-agnostic.
- **Layer 7 (application, HTTP):** can route by URL path, headers. Enables sticky sessions, canary deployments.
- **Algorithms:** round-robin, least-connections, weighted, IP hash.
- **Health checks** remove failed backends automatically.

---

## Version notes (drop these unprompted; they signal seniority)

- `List.of(...)` — Java 9+ (immutable list literals).
- Text blocks (`"""..."""`) — Java 15+.
- Records — Java 16+.
- `Stream.toList()` — Java 16+.
- Sealed classes — Java 17+.
- Pattern matching for `switch` — Java 21+.
- **Virtual threads** — Java 21+. `synchronized` carrier pinning largely fixed in Java 24+.
- Modern default GC = G1 (since Java 9).

If asked something version-specific and you're unsure: *"On the version I usually target (Java 17 / 21), X. I believe this changed in Java Y."* Never fabricate.

---

[← 06_system_design_lite](./06_system_design_lite.md) · [→ 08_CHEAT_SHEET.md](./08_CHEAT_SHEET.md)
