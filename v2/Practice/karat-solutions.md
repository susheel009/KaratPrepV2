# Karat Java Practice — Solutions

Solutions in two tiers:

- **Tier 1 (canonical)** — [Phase 3 Q1–Q10](#phase-3-canonical-solutions-q1q10) and [Phase 4 P1–P3](#phase-4-canonical-solutions-p1p3), reproduced verbatim from the workbook.
- **Tier 2 (supplementary)** — 23 debugging problems (DBG-01…DBG-23) and 10 ladder problems (LADDER-01…LADDER-10).

**Don't read this until you've attempted the problem.**

For debugging problems, each solution gives:
- **Output** (what the code prints, or what exception is thrown)
- **Mechanism** (the precise terminology to use in the interview)
- **Exact exception class** where applicable
- **Fix pattern**

For ladder / multi-class problems, each solution gives:
- **Bug location** (which line/method)
- **Root cause** (what was logically wrong)
- **Fix** (the corrected method)
- **Task 2 implementation** (the requested extension)
- **Task 3 implementation** (where applicable)

## Index

### Phase 3 Canonical Solutions (Q1–Q10)
| # | Title | Quick answer |
|---|---|---|
| [Q1](#q1-solution) | Shared static list | `[10]` / `[10, 11]` / `[10, 11, 12]` — static field mutated per call |
| [Q2](#q2-solution) | String + int left-to-right | `User: Alice, Age: 30` / `Age: 12` / `Age: 3` |
| [Q3](#q3-solution) | Lambda + non-final loop var | **Compile error** — effectively-final violation |
| [Q4](#q4-solution) | `==` vs `.equals()` + pool + cache | `true / false / true / true / false / true` |
| [Q5](#q5-solution) | `printf` too few args | `MissingFormatArgumentException` at runtime |
| [Q6](#q6-solution) | Unterminated string literal | **Compile error** — lexer terminates at inner `"` |
| [Q7](#q7-solution) | Primitive vs reference assignment | `15` / `5` / `[1, 2, 3]` |
| [Q8](#q8-solution) | For-loop → `IntStream` | `IntStream.range(0,10).filter(...).mapToObj(...).toList()` |
| [Q9](#q9-solution) | Captured mutation vs reassignment | (a) legal; (b) **compile error** |
| [Q10](#q10-solution) | `int++` race condition | Non-deterministic <200 000; fix: `synchronized` / `AtomicInteger` / `ReentrantLock` |

### Phase 4 Canonical Solutions (P1–P3)
| # | Title | Bug (Part 1) | Extension (Part 2) | Follow-up (Part 3+) |
|---|---|---|---|---|
| [P1](#p1-solution--obstacle-course) | Obstacle Course | `personalBest` doesn't filter `.complete` | `bestOfBests` — per-index min across runs | Monte-Carlo `chanceOfPersonalBest` (10 000 trials, ±0.02); optimise; `Clock` injection |
| [P2](#p2-solution--gym-membership) | Gym Membership | Paid-count filters only GOLD, missing SILVER; divide-by-zero | `WorkoutSession` recorder via `computeIfAbsent` | Average session minutes via `IntStream.average()` |
| [P3](#p3-solution--highway-toll-log) | Highway Toll Log | (Part 1 = read `LogEntry` parser) | `countJourneys` — per-plate state machine | Per-plate counts; avg duration; longest journey; validate; streaming |

### Debugging Solutions (supplementary)
| # | Title | Quick answer |
|---|---|---|
| [DBG-01](#dbg-01-solution) | Default Field Aliases Static | Both carts share `DEFAULT_ITEMS` — same list reference |
| [DBG-02](#dbg-02-solution) | Boxing, Cache, and `==` | false / true / true / true |
| [DBG-03](#dbg-03-solution) | Constant Folding in the Pool | true / false / true / true |
| [DBG-04](#dbg-04-solution) | Map `compute` on Missing Key | 1, then NullPointerException |
| [DBG-05](#dbg-05-solution) | `char` Arithmetic in Concat | "35534" |
| [DBG-06](#dbg-06-solution) | Format String Argument Count | grouped int, swap, IllegalFormatConversionException, MissingFormatArgumentException |
| [DBG-07](#dbg-07-solution) | `removeIf` vs Map Iteration | `[1, 3, 5]` then ConcurrentModificationException |
| [DBG-08](#dbg-08-solution) | Two Loops, One Capture Bug | Compile error on `total` — `sum` not effectively final |
| [DBG-09](#dbg-09-solution) | Resource Constructor Throws | A & bomb open, only A closes, C never created |
| [DBG-10](#dbg-10-solution) | `finally` Mutates Through Reference | 0 / 99 |
| [DBG-11](#dbg-11-solution) | Switch with Two Missing Breaks | A / BC / C / F |
| [DBG-12](#dbg-12-solution) | Overflow, Promotion, Precedence | MIN_VALUE / 2147483648 / MIN_VALUE / 0.5 / 1.0 |
| [DBG-13](#dbg-13-solution) | NaN, Infinity, BigDecimal | false / true / true / false |
| [DBG-14](#dbg-14-solution) | `List.copyOf` is Not a Deep Copy | 99, 2, UnsupportedOperationException |
| [DBG-15](#dbg-15-solution) | `Arrays.asList(int[])` | 1 / 3 / 99 |
| [DBG-16](#dbg-16-solution) | Field Hiding + Static Hiding | "animal" / "generic" / "animal says generic" |
| [DBG-17](#dbg-17-solution) | Split with Regex Metachars | `[]` / `[a, b, c]` / `[, a, , b]` / `[, a, , b, ]` |
| [DBG-18](#dbg-18-solution) | Reusing a Consumed Stream | Prints 3, then IllegalStateException |
| [DBG-19](#dbg-19-solution) | `final` Field Reassigned | Compile error on `x = 2;` |
| [DBG-20](#dbg-20-solution) | Double-Checked Locking | Prints 42 but broken without `volatile` on `instance` |
| [DBG-21](#dbg-21-solution) | parseInt Edge Cases | 42 / 42 / NFE / 255 / NFE |
| [DBG-22](#dbg-22-solution) | Generic `copy(src, dst)` | Second call fails to type-check — no T satisfies both bounds |
| [DBG-23](#dbg-23-solution) | Record with a Mutable Component | 1 / null / null / true |

### Ladder Solutions
| # | Bug | Extension |
|---|---|---|
| [LADDER-01](#ladder-01-solution) | Missing `!l.returned` filter | Frequency map for mostBorrowedBook |
| [LADDER-02](#ladder-02-solution) | Filtered PENDING instead of PAID | groupingBy category + min comparator |
| [LADDER-03](#ladder-03-solution) | Summed durationSeconds instead of repetitions | groupingBy + averagingInt |
| [LADDER-04](#ladder-04-solution) | Counted ALL reservations as occupying seats | groupingBy route + sum pricePaid |
| [LADDER-05](#ladder-05-solution) | Counted only CORRECT (gym-membership pattern) | per-question incorrect rate |
| [LADDER-06](#ladder-06-solution) | Didn't filter to complete journeys | groupingBy driver + summingInt |
| [LADDER-07](#ladder-07-solution) | Used basePrice instead of effectiveUnitPrice | nested loop with min per product |
| [LADDER-08](#ladder-08-solution) | Returned events.size() unconditionally | filter completed + groupingBy genre |
| [LADDER-09](#ladder-09-solution) | Didn't filter for POSTED status | filter POSTED + DEBIT, groupingBy category |
| [LADDER-10](#ladder-10-solution) | Didn't filter cancelled bookings | groupingBy room + Monte Carlo simulation |

---

# Phase 3 Canonical Solutions (Q1–Q10)

These are the workbook's own answers for the 10 exact snippets in [`karat-phase3-canonical.md`](karat-phase3-canonical.md).

## Q1 Solution

**Compiles?** Yes. **Output:**
```
[10]
[10, 11]
[10, 11, 12]
```
**Mechanism.** `LL` is a static field — one instance shared across every call to `getValue`. Each call mutates and returns the same `ArrayList`. `final` locks the *reference*, not the *referent* — it does not prevent `add`.

**Fix (per intent).** Either return a defensive copy each call (`return new ArrayList<>(List.of(a));`) or make it a per-instance field (drop `static`).

**Cross-link.** [`02_collections.md`](../02_collections.md), [`03_oop_language.md`](../03_oop_language.md).

---

## Q2 Solution

**Compiles?** Yes. **Output:**
```
User: Alice, Age: 30
Age: 12
Age: 3
```
**Mechanism.** `+` is left-associative. Once the left operand is a `String`, the right operand is converted via `String.valueOf` and concatenated. `"Age: " + 1` → `"Age: 1"`, then `+ 2` → `"Age: 12"`. Parentheses force integer addition first.

**Fix (if arithmetic intended).** Parenthesise the numeric part: `"Age: " + (1 + 2)`.

**Cross-link.** [`05_strings.md`](../05_strings.md).

---

## Q3 Solution

**Compiles?** **No.** Compile error: *"local variables referenced from a lambda expression must be final or effectively final"*.

**Mechanism.** Lambdas capture locals by value and require the local to be *effectively final*. `i` is reassigned each iteration by `i++`.

**Fix.** Copy `i` into a fresh local inside the loop:

```java
for (int i = 0; i < 3; i++) {
    final int captured = i;
    functions.add(() -> captured);
}
// prints 0, 1, 2
```

Each iteration creates a new `captured` local, used only once → effectively final.

**Cross-link.** [`06_java8_plus.md`](../06_java8_plus.md), [`03_oop_language.md`](../03_oop_language.md).

---

## Q4 Solution

**Compiles?** Yes. **Output:**
```
(1) true
(2) false
(3) true
(4) true
(5) false
(6) true
```
**Mechanism.**
- (1) String literals share the intern pool → same reference.
- (2) `new String("hello")` allocates fresh → different reference.
- (3) `.equals` compares content.
- (4) `Integer` autoboxing caches −128…127 → same reference for 127.
- (5) 128 is above the cache → fresh objects → different references.
- (6) `.equals` compares content → equal.

**Fix / rule.** Always use `.equals()` for object content comparison.

**Cross-link.** [`05_strings.md`](../05_strings.md), [`03_oop_language.md`](../03_oop_language.md).

---

## Q5 Solution

**Compiles?** Yes (`printf` is varargs — compiler cannot count specifiers vs args). **Output:** Throws `java.util.MissingFormatArgumentException` at runtime, message `Format specifier '%s'`.

**Mechanism.** `printf` requires one arg per specifier. Two `%s`, one arg → missing at runtime.

**Fix.** Supply the missing arg: `System.out.printf("%s%s abc", "hi", "there");` → `hithere abc`.

**Cross-link.** [`05_strings.md`](../05_strings.md), [`04_exceptions.md`](../04_exceptions.md).

---

## Q6 Solution

**Compiles?** **No.** Compile error.

**Mechanism.** The lexer consumes `"the cat + "` as a complete string literal (terminated at the second `"`). Then it sees `wearing` — an identifier without any operator context → invalid syntax.

**Fix — three options.**
- Escape inner quotes: `"\"the cat\" + \"wearing the hat\""`.
- Concatenate: `"the cat " + "wearing the hat"`.
- Text block (Java 15+): `"""the cat + wearing the hat"""`.

**Cross-link.** [`05_strings.md`](../05_strings.md).

---

## Q7 Solution

**Compiles?** Yes. **Output:**
```
15
5
[1, 2, 3]
```
**Mechanism.**
- Primitives are copied by value. `int b = a` copies `5` into `b`; changing `a` later does not touch `b`.
- Objects are reached through references. `List b2 = a2` copies the reference. `a2 = null` clears only one reference; `b2` still references the `ArrayList`, so it is reachable and not GC'd.

**Cross-link.** [`03_oop_language.md`](../03_oop_language.md), [`07_jvm.md`](../07_jvm.md).

---

## Q8 Solution

**Compiles?** Yes. **Idiomatic Java 8+ rewrite:**

```java
List<Integer> squares = IntStream.range(0, 10)
    .filter(i -> i % 2 == 0)
    .mapToObj(i -> i * i)
    .toList();
```

**Mechanism.** `IntStream` avoids boxing on the range/filter stages; `mapToObj` boxes only for the final list. `.toList()` (Java 16+) is shorter than `Collectors.toList()` and returns an unmodifiable list.

**Cross-link.** [`06_java8_plus.md`](../06_java8_plus.md), [`02_collections.md`](../02_collections.md).

---

## Q9 Solution

**Compiles?**
- (a) Yes — `[cookie]`.
- (b) **No.** Compile error: *"local variables referenced from a lambda expression must be final or effectively final"*.

**Mechanism.** Effectively-final constrains the *variable*, not the *object it references*. Mutation via method call (`x.add(...)`) is not reassignment. Assigning a new `ArrayList` to `cookies` inside the lambda *is* reassignment.

**Fix — if reassignment needed.**
```java
AtomicReference<List<String>> ref = new AtomicReference<>(new ArrayList<>());
Runnable r = () -> ref.set(new ArrayList<>());
```

**Cross-link.** [`06_java8_plus.md`](../06_java8_plus.md), [`01_concurrency.md`](../01_concurrency.md).

---

## Q10 Solution

**Compiles?** Yes. **Output:** Some non-deterministic value almost always less than `200 000`. Classic **lost-update race**.

**Mechanism.** `value++` compiles to `getfield` → `iadd` → `putfield` — three separate bytecodes. Threads can interleave reads/writes; increments are lost. JMM does not guarantee atomicity of compound operations.

**Fixes — three options.**

```java
// (1) synchronized method — locks the receiver monitor
synchronized void inc() { value++; }

// (2) atomic — lock-free CAS under the hood
AtomicInteger value = new AtomicInteger();
void inc() { value.incrementAndGet(); }

// (3) explicit lock
private final Lock lock = new ReentrantLock();
void inc() {
    lock.lock();
    try { value++; } finally { lock.unlock(); }
}
```

**Follow-up:** `volatile` alone is NOT enough — visibility yes, atomicity no.

**Cross-link.** [`01_concurrency.md`](../01_concurrency.md), [`07_jvm.md`](../07_jvm.md).

---

# Phase 4 Canonical Solutions (P1–P3)

These are the workbook's own answers for the 3 exact multi-class problems in [`karat-phase4-canonical.md`](karat-phase4-canonical.md).

## P1 Solution — Obstacle Course

### Part 1 — fix `personalBest()`

**Bug.** Missing `.filter(r -> r.complete)` — incomplete Run 4 (13s) beats real PB (17s).

**Fix.**
```java
public int personalBest() {
    return runs.stream()
        .filter(r -> r.complete)
        .mapToInt(Run::getRunTime)
        .min()
        .orElse(Integer.MAX_VALUE);
}
```

**Test.** `assert runCollection.personalBest() == 17;`

### Part 2 — implement `bestOfBests()`

**Contract.** Per-obstacle-index min across all runs (including incomplete that reached that index). Sum.

```java
public int bestOfBests() {
    int total = 0;
    for (int i = 0; i < course.obstacleCount; i++) {
        int minTime = Integer.MAX_VALUE;
        for (Run r : runs) {
            if (i < r.obstacleTimes.size()
                && r.obstacleTimes.get(i) < minTime) {
                minTime = r.obstacleTimes.get(i);
            }
        }
        total += minTime;
    }
    return total;
}
```

**Test.** With workbook sample data: `assert runCollection.bestOfBests() == 15;` (mins per column: 3, 4, 3, 5).

### Part 3 — implement `chanceOfPersonalBest(Run inProgress)`

**Contract.** 10 000 Monte-Carlo trials. Precomputed per-obstacle pool of observed times. Return fraction with `simTime ≤ pb`. Tolerance ±0.02.

```java
public double chanceOfPersonalBest(Run inProgress) {
    final int TRIALS = 10_000;
    final int pb = personalBest();
    final int done = inProgress.obstacleTimes.size();
    final int total = course.obstacleCount;
    final int base = inProgress.getRunTime();

    List<int[]> pool = new ArrayList<>();
    for (int i = 0; i < total; i++) {
        List<Integer> pi = new ArrayList<>();
        for (Run r : runs) {
            if (i < r.obstacleTimes.size()) pi.add(r.obstacleTimes.get(i));
        }
        int[] arr = new int[pi.size()];
        for (int k = 0; k < arr.length; k++) arr[k] = pi.get(k);
        pool.add(arr);
    }

    Random rand = ThreadLocalRandom.current();
    int hits = 0;
    for (int t = 0; t < TRIALS; t++) {
        int simTime = base;
        for (int i = done; i < total; i++) {
            int[] arr = pool.get(i);
            simTime += arr[rand.nextInt(arr.length)];
        }
        if (simTime <= pb) hits++;
    }
    return (double) hits / TRIALS;
}
```

**Karat targets.** Approx. 0.50, 0.833, 0.948 across three test cases. All must land within ±0.02.

### Part 4 — optimization follow-up (discussion)

1. Precompute per-obstacle pool once (above).
2. Primitive `int[]` for pool — no autoboxing per sample.
3. `ThreadLocalRandom.current()` or `SplittableRandom` — lock-free per thread.
4. Short-circuit inner loop when `simTime > pb`.
5. Parallelise 10 000 trials across `Runtime.availableProcessors()` (`parallelStream` or explicit `ExecutorService`).
6. Enumerate exactly if remaining-combination count is small (deterministic; no variance).

### Part 5 — live time follow-up (discussion + skeleton)

Inject a `java.time.Clock`. Record `startTime = clock.instant()` in `Run` constructor. `getElapsed()` returns `Duration.between(startTime, clock.instant())`. For per-obstacle live times, store timestamps at each `addObstacleTime()`. Test with `Clock.fixed(...)` for determinism.

```java
class Run {
    private final Clock clock;
    private final Instant startTime;
    Run(Course c, Clock clock) { this.course = c; this.clock = clock; this.startTime = clock.instant(); }
    Duration getElapsed() { return Duration.between(startTime, clock.instant()); }
}
```

**Cross-link.** [`karat-phase4-canonical.md §4.1`](karat-phase4-canonical.md#41-obstacle-course-runcollection--5-parts), [`10_testing.md`](../10_testing.md).

---

## P2 Solution — Gym Membership

### Part 1 — fix paid-members bug

**Bugs (two).** (1) Filter only counts `GOLD`, missing `SILVER`. (2) Divide-by-zero if `members` is empty.

**Fix.**
```java
long totalPaid = members.stream()
    .filter(m -> m.membershipStatus == MembershipStatus.GOLD
              || m.membershipStatus == MembershipStatus.SILVER)
    .count();

int total = members.size();
double conversionRate = total == 0 ? 0.0 : (double) totalPaid / total * 100.0;
```

**Test.** Workbook sample: `totalMembers=5`, `totalPaid=3` (Marie GOLD, Joe SILVER, John promoted SILVER), `conversionRate ≈ 60.0`.

### Part 2 — workout session tracking

```java
class WorkoutSession {
    int memberId;
    Instant startTime;
    int durationMinutes;
    public WorkoutSession(int memberId, Instant start, int minutes) {
        this.memberId = memberId; this.startTime = start; this.durationMinutes = minutes;
    }
}

// inside Membership:
private final Map<Integer, List<WorkoutSession>> sessionsByMember = new HashMap<>();

public void recordWorkout(WorkoutSession s) {
    sessionsByMember.computeIfAbsent(s.memberId, k -> new ArrayList<>()).add(s);
}

public List<WorkoutSession> getMemberSessions(int memberId) {
    return sessionsByMember.getOrDefault(memberId, List.of());
}
```

### Part 3 — average session minutes

```java
public double getAverageSessionMinutes(int memberId) {
    List<WorkoutSession> list = getMemberSessions(memberId);
    if (list.isEmpty()) return 0.0;
    return list.stream()
        .mapToInt(s -> s.durationMinutes)
        .average()
        .orElse(0.0);
}
```

**Discussion talking points.**
- Empty case → `0.0` (or `Optional<Double>` if you want "absent" semantics).
- Thread safety → `ConcurrentHashMap` + `CopyOnWriteArrayList` for concurrent `recordWorkout`.
- Whether `recordWorkout` should validate member existence.

**Cross-link.** [`karat-phase4-canonical.md §4.2`](karat-phase4-canonical.md#42-gym-membership--3-parts), [`02_collections.md`](../02_collections.md), [`06_java8_plus.md`](../06_java8_plus.md).

---

## P3 Solution — Highway Toll Log

### Part 1 — `LogEntry` parser (read-and-explain)

The interviewer wants you to voice what the parser does. Key points: splits on space; parses `timestamp` as `double`, `plate` as `String`, location+direction combined into token `NNND` where the last char is direction (`E` or `W`), the rest is decimal. Failure modes: bad direction char → explicit `IllegalArgumentException`; too few tokens → `ArrayIndexOutOfBoundsException`; non-numeric location → `NumberFormatException`.

### Part 2 — `countJourneys()`

**Contract.** Complete journey per plate = `ENTRY → 0+ MAINROAD → EXIT`. Return total across all plates.

```java
public int countJourneys() {
    Map<String, String> state = new HashMap<>();
    int journeys = 0;
    for (LogEntry e : entries) {
        String prev = state.get(e.licensePlate);
        switch (e.boothType) {
            case "ENTRY":
                state.put(e.licensePlate, "ENTRY");
                break;
            case "MAINROAD":
                if ("ENTRY".equals(prev) || "MAINROAD".equals(prev))
                    state.put(e.licensePlate, "MAINROAD");
                break;
            case "EXIT":
                if ("ENTRY".equals(prev) || "MAINROAD".equals(prev)) {
                    journeys++;
                    state.remove(e.licensePlate);
                }
                break;
        }
    }
    return journeys;
}
```

**Sample.** JOX304 → 1, THX138 → 2, total 3. `assert logFile.countJourneys() == 3;`

**Assumption from prompt.** *"Log contains only complete journeys, no missing entries."* The state machine above handles orphan `MAINROAD`/`EXIT` gracefully anyway.

### Part 3 — likely follow-ups

- `Map<String, Integer> countJourneysByPlate()` — per-plate counter via `counts.merge(plate, 1, Integer::sum)`.
- `double averageJourneyDuration()` — remember ENTRY timestamp per plate; on EXIT, sum `(exit.ts - entry.ts)`; divide by count.
- `String longestJourneyPlate()` — same shape as average; track max + plate.
- `List<String> validate()` — detect orphaned EXIT, ENTRY-during-ENTRY, direction changes mid-journey.
- `Consumer<LogEntry> streamingCount()` — refactor into a `Consumer<LogEntry>` that closes over the state map, so a very large log can be processed lazily.

**Cross-link.** [`karat-phase4-canonical.md §4.3`](karat-phase4-canonical.md#43-highway-toll-log-countjourneys--3-parts), [`02_collections.md`](../02_collections.md), [`16_debugging.md`](../16_debugging.md).

---

# Debugging Solutions

## DBG-01 Solution

**Compiles?** Yes. **Output:**
```
[apple, banana]
[apple, banana]
```

**Mechanism**: `items` is an instance field, but its default initialiser `= DEFAULT_ITEMS` doesn't create a fresh list — it **aliases** every new `Cart`'s `items` to the single static list. Each constructor copies the same reference into `this.items`. `a.add` and `b.add` both mutate that one underlying list.

The distractor: instance fields *look* per-instance, but a default initialiser runs the right-hand side once per object — and if the RHS is a shared reference, every instance shares it. Same pitfall as a `Set<>` default in a Python class.

**Fix**: initialise to a fresh list per instance.
```java
private List<String> items = new ArrayList<>();
```
Or, if `DEFAULT_ITEMS` is meant as a *template*, copy it:
```java
private List<String> items = new ArrayList<>(DEFAULT_ITEMS);
```

---

## DBG-02 Solution

**Compiles?** Yes. **Output:**
```
false
true
true
true
```

**Mechanism**:
- `a == b` (1000): outside the `Integer` cache (`-128..127`), each autobox is a fresh `Integer` — different references → `false`.
- `c == d` (100): inside the cache — both refer to the same pooled `Integer` → `true`.
- `c == e`: `Integer.valueOf(100)` uses the same cache → same reference as `c` → `true`.
- `a == x + 900`: this is the trap. `x + 900` is a **primitive** `int`. When `==` has one primitive operand, the other side is **unboxed**. So `a.intValue() == 1000` → `true`.

**Rule**: `==` on `Integer`-`Integer` is reference comparison (governed by the cache). `==` on `Integer`-`int` unboxes — it becomes value comparison. Always `.equals()` for boxed types if you mean values; let unboxing speak for itself when one side is primitive.

---

## DBG-03 Solution

**Compiles?** Yes. **Output:**
```
true
false
true
true
```

**Mechanism**:
- `a == b`: `"hel" + "lo"` is a **compile-time constant expression**. The compiler folds it to `"hello"` and the result is interned into the string pool — same reference as `a` → `true`.
- `a == d`: `c + "lo"` is a **runtime** concatenation (because `c` is a non-final local variable). It compiles to `new StringBuilder().append(c).append("lo").toString()`, which returns a fresh, un-interned `String` → `false`.
- `a == f`: `e` is declared `final` and initialised with a literal, so it's a **compile-time constant**. The compiler folds `e + "lo"` to `"hello"` and interns it → same reference → `true`.
- `a == d.intern()`: `intern()` returns the canonical pooled reference for that value → `true`.

**Rule**: constant folding (JLS §15.28) only happens for compile-time constant expressions. `final` on a local variable initialised with a literal qualifies; a plain local does not. This is the answer to "why does `final` sometimes change behaviour" beyond the obvious immutability story.

---

## DBG-04 Solution

**Compiles?** Yes. **Output:**
```
1
```
then throws `java.lang.NullPointerException` on `(k, v) -> v + 1`.

**Mechanism**:
- `computeIfAbsent("apple", k -> 1)`: key missing → stores 1.
- `computeIfAbsent("apple", k -> 5)`: key **already present** → mapping function is **not called**, value stays 1. (`computeIfAbsent` only fires when the key is absent.)
- `compute("banana", (k, v) -> v + 1)`: key missing → `v` is `null`. The expression `v + 1` auto-unboxes `null` to call `null.intValue()` → `NullPointerException`.

**Fixes**:
- To always write: `put` or `merge(key, 1, Integer::sum)`.
- To safely increment-or-init: `counts.merge("banana", 1, Integer::sum)` — handles the null case for you.

**Mental model**: `computeIfAbsent` = "fill the hole if empty", never overwrite. `compute` = "rewrite from current value", and current value can be `null` if missing.

---

## DBG-05 Solution

**Compiles?** Yes. **Output:** `35534`

**Walkthrough** (each `+=` evaluated left-to-right):
1. `s = ""`.
2. `s += 1 + 2`: RHS is `int + int = 3`, then `s = "" + 3 = "3"`.
3. `s += '3' + 4`: **no `String` operand**, so `'3'` is promoted to `int 51`, then `51 + 4 = 55`, then `s = "3" + 55 = "355"`.
4. `s += "" + '3' + 4`: left-to-right with a `String` seed — `"" + '3'` is `String + char` → `"3"` (the char prints as `'3'`, not its code), then `"3" + 4` → `"34"`. So `s = "355" + "34" = "35534"`.

**Rule**: in a chain of `+`, the moment any operand is a `String`, subsequent `+`s become concatenation. Before that point, `char` participates in **integer arithmetic**, not string composition. Parenthesise if you ever feel uncertain.

---

## DBG-06 Solution

**Compiles?** Yes. **Output:**
```
1,000,000
hello world
```
then throws `java.util.IllegalFormatConversionException: f != java.lang.Integer`
(the last line never runs, but if it did it would throw `java.util.MissingFormatArgumentException`).

**Mechanism**:
- `%,d` — `,` is the grouping flag for decimals; with US locale prints `1,000,000`.
- `%2$s %1$s` — `n$` is the **positional** argument index (1-based), so the second arg goes first.
- `%.3f` requires `float`/`double`/`BigDecimal`; passing `int 1` throws `IllegalFormatConversionException`.
- `%d %s` with one argument — printf throws `MissingFormatArgumentException` when it runs out of args.

**Rule for the interviewer**: name the *exact* class. The format-mismatch family includes `IllegalFormatConversionException` (wrong type), `MissingFormatArgumentException` (too few args), and `UnknownFormatConversionException` (e.g. `%q`). They're distinct.

---

## DBG-07 Solution

**Compiles?** Yes. **Output:**
```
[1, 3, 5]
```
then throws `java.util.ConcurrentModificationException`.

**Mechanism**:
- `removeIf` on `ArrayList` is implemented to update `modCount` and the cursor *together*, so it's safe — that's the false-confidence trap. Output `[1, 3, 5]` looks reassuring.
- The second block iterates `m.keySet()` (a *view* over the map). Calling `m.remove(k)` modifies the map's `modCount` while the keyset iterator is active. The iterator's next `hasNext()` / `next()` detects the modCount mismatch and throws **`java.util.ConcurrentModificationException`** — the same class for both `ArrayList` and `HashMap`, both packaged as `java.util.ConcurrentModificationException`.

**Fix for the map block** (any of):
- `m.values().removeIf(v -> v % 2 == 0)` — values view *does* support concurrent-safe removeIf.
- `m.entrySet().removeIf(e -> e.getValue() % 2 == 0)`.
- Iterate `new ArrayList<>(m.keySet())` so the iterator is over a copy.

---

## DBG-08 Solution

**Compiles?** **No.** The line `Runnable total = () -> System.out.println(sum);` fails to compile with *"local variables referenced from a lambda expression must be final or effectively final"*.

**Mechanism**:
- The **first** loop captures `n`, the enhanced-for variable. In an enhanced-for loop, the loop variable is **re-declared on each iteration** — each iteration gets a fresh, effectively final `n`. So each lambda captures its own value. (If you ran the first loop in isolation it would print `1 2 3 `.)
- The **second** loop uses `sum` as an accumulator: `sum += n` reassigns it, so `sum` is not effectively final. The lambda capturing `sum` fails to compile.

**Rule**: enhanced-for variables ARE effectively final per iteration; `i` in a classical `for (int i = 0; …; i++)` is NOT (it's reassigned). And any local you write to after declaring it is not effectively final, regardless of loop. Use a `final int[] holder = {0};` or `AtomicInteger` if you really must close over a running total.

---

## DBG-09 Solution

**Compiles?** Yes. **Output:**
```
open A
open bomb
close A
caught: ctor
```

**Mechanism**:
- `R("A")` constructs successfully, prints `open A`. `a` is now assigned.
- `Bomb()` prints `open bomb`, then **throws in its constructor**. Because the constructor did not complete, `b` was **never assigned** — try-with-resources only closes resources whose declaration completed normally.
- `R("C")` is never reached.
- The runtime then closes already-assigned resources in reverse order: only `a` qualifies → `close A`.
- The exception propagates to `catch`, which prints `caught: ctor`.

**Rule (interview phrasing)**: try-with-resources closes resources in **reverse declaration order**, but only those that were **successfully constructed and assigned**. A resource whose constructor throws is not closed — there's no live reference for the runtime to call `close` on. The original exception propagates; if any of the `close()` calls *also* throw, those become **suppressed exceptions** on the original (`Throwable.getSuppressed()`).

---

## DBG-10 Solution

**Compiles?** Yes. **Output:**
```
0
99
```

**Mechanism**:
- In `a()`, `return x` evaluates `x` to the value **0** and stores it in the return slot. The `finally` block runs `x = 99`, but that mutates the local variable, not the already-snapshotted return value. Result: 0.
- In `b()`, `return arr` evaluates to the **reference** to the array and stores that reference in the return slot. The `finally` block writes `arr[0] = 99` through the same reference. The caller, holding the same reference, sees `arr[0] == 99`.

**Rule**: `return expr` evaluates `expr` to a value *before* `finally` runs. For primitives that means the value is frozen; for references the reference is frozen, but **whatever the reference points to can still be mutated by `finally`**. Defensive-copy at return time if you need true isolation.

---

## DBG-11 Solution

**Compiles?** Yes. **Output:**
```
A
BC
C
F
```

**Mechanism**: classic switch fall-through, but the trap is that **stacked labels are not the bug**.
- `grade(95)`: `score/10 == 9` → labels `case 10:` and `case 9:` both target the same body. Append `"A"`, then `break` → `"A"`.
- `grade(85)`: lands in `case 8:`, appends `"B"`, **no break** → falls through to `case 7:`, appends `"C"`, then `break` → `"BC"`. This is the bug.
- `grade(75)`: lands in `case 7:`, appends `"C"`, breaks → `"C"`.
- `grade(55)`: no case matches → `default` → `"F"`.

**Rule**: stacked labels (`case 10: case 9:`) deliberately share a body and are idiomatic. Fall-through to a *different* labelled body (case 8 → case 7) is almost always a bug. Java 14+'s arrow `case x ->` syntax forbids implicit fall-through entirely; older `case x:` syntax does not. Karat-style tip: if you ever need real fall-through with arrow form, list multiple labels comma-separated: `case 8, 7 -> { … }`.

---

## DBG-12 Solution

**Compiles?** Yes. **Output:**
```
-2147483648
2147483648
-2147483648
0.5
1.0
```

**Mechanism**:
- `a`: `Integer.MAX_VALUE + 1` is `int + int` → silently **overflows** to `Integer.MIN_VALUE` (`-2147483648`).
- `b`: `Integer.MAX_VALUE + 1L` is `int + long` → operand widening before addition. Computed as `long`, no overflow → `2147483648`.
- `c`: looks identical to `b` because the result type is `long`, but the RHS `Integer.MAX_VALUE + 1` is `int + int` — it overflows to `int MIN_VALUE` first, and *then* gets widened to `long`. Widening preserves the negative value: still `-2147483648`. The destination type doesn't influence the arithmetic type.
- `d`: `1 / 2` is **integer division** → `0`, then `0 + 0.5 = 0.5`.
- `e`: `1 / 2.0` is `int / double` → `0.5`, then `+ 0.5 = 1.0`.

**Rule**: arithmetic happens in the type of the operands, **not** the destination. Either promote an operand (`1L`, `2.0`) before the operation, or use `Math.addExact` to catch overflow.

---

## DBG-13 Solution

**Compiles?** Yes. **Output:**
```
false
true
true
false
```

**Mechanism**:
- `0.0 / 0.0` is `NaN`. **NaN compares unequal to everything, including itself.** So `a == a` is `false` and `a != a` is `true` (this is the canonical way to test for NaN pre-`Double.isNaN`).
- `1.0 / 0.0` is `Double.POSITIVE_INFINITY`. Infinity is greater than any finite double, including `MAX_VALUE` → `true`.
- `new BigDecimal(0.1)` constructs from the *imprecise binary representation* of 0.1, giving `0.1000000000000000055511151231257827021181583404541015625` with scale 55. `new BigDecimal("0.1")` constructs exactly 0.1 with scale 1. `BigDecimal.equals` checks both **value and scale** — these differ on both counts → `false`.

**Rules**:
- For NaN, use `Double.isNaN(x)`. Never `x == Double.NaN`.
- For BigDecimal value-only equality (ignoring scale), use `a.compareTo(b) == 0`. Use `new BigDecimal(String)`, never `new BigDecimal(double)`, for money.

---

## DBG-14 Solution

**Compiles?** Yes. **Output:**
```
99
2
```
then throws `java.lang.UnsupportedOperationException` on `copy.add(new int[]{5, 6});`.

**Mechanism**:
- `List.copyOf(original)` (Java 10+) returns an **unmodifiable** `List` containing the *same element references* as `original`. The outer list is independent and immutable; the inner arrays are shared.
- `copy.get(0)[0] = 99` mutates the underlying `int[]` — both `original.get(0)` and `copy.get(0)` see 99, because they're the same array.
- `copy.size()` is `2` — the unmodifiable copy reflects the snapshot taken at copy time.
- `copy.add(...)` throws `UnsupportedOperationException` because `List.copyOf` returns an unmodifiable list. So `"unreachable"` is never printed.

**Rule**: `List.copyOf`, `Collectors.toUnmodifiableList`, `List.of` all return *shallow* unmodifiable lists — the structure is frozen, the contents are not. For deep immutability you must also use immutable element types (or copy each element manually).

---

## DBG-15 Solution

**Compiles?** Yes. **Output:**
```
1
3
99
```

**Mechanism**:
- `Arrays.asList(int[] arr)`: `asList` takes `T... a`. `int[]` is a single object (primitive arrays aren't `Object[]`), so varargs treats the entire array as **one element**. The result is `List<int[]>` of size **1** containing the `arr` reference. `a.get(0).length` is the underlying array's length, `3`.
- `Arrays.asList(Integer[] boxed)`: `Integer[]` *is* an `Object[]`, so varargs expands it — you get a `List<Integer>` of size 3 **backed by the same array**. Mutating `boxed[0] = 99` updates the backing storage, so `b.get(0)` returns 99.

**Rules**:
- Never call `Arrays.asList` on a primitive array if you wanted the elements as a list. Use `IntStream.of(arr).boxed().toList()` or `Arrays.stream(arr).boxed().toList()` (Java 16+).
- `Arrays.asList(Integer[])` is a **live view** over the array. Mutate either side, the other sees it. Wrap in `new ArrayList<>(...)` for a detached copy.

---

## DBG-16 Solution

**Compiles?** Yes. **Output:**
```
animal
generic
animal says generic
```

**Mechanism**: two distinct hiding rules collide.
- `a.kind` — **field access is resolved at compile time** by the *declared* type of the reference. `a` is declared `Animal`, so this reads `Animal.kind` ("animal"), not the `Dog.kind` that hides it on the runtime object. Fields are not polymorphic.
- `a.sound()` — **static methods are resolved at compile time** by the declared type. `Animal.sound()` returns "generic". The fact that calling `a.sound()` *looks* like a virtual call is the whole problem: never call statics through a reference.
- `a.describe()` — `describe()` is a real instance method, dispatched to `Animal.describe()` (Dog didn't override it). Inside that method, the `kind` and `sound()` references are resolved against the **declaring class (`Animal`)** at compile time — so they bind to `Animal.kind` and `Animal.sound()`, not the Dog versions, even though `this` is a `Dog`. Result: "animal says generic".

**Rule**: **field hiding** and **static method hiding** are not overriding. Both are resolved against the static (compile-time) type. Only **instance method invocation** uses runtime dispatch. Calling a static through an instance reference is a code-smell that the IDE will warn about.

---

## DBG-17 Solution

**Compiles?** Yes. **Output:**
```
[]
[a, b, c]
[, a, , b]
[, a, , b, ]
```

**Mechanism**:
- `"a.b.c".split(".")`: the regex `.` matches **any single character**, so every character is a delimiter. Between every pair of delimiters is the empty string, giving `["", "", "", "", "", ""]`. With the default limit `0`, **all trailing empty strings are removed**, collapsing to `[]`. Most-surprising result in the file.
- `"a.b.c".split("\\.")`: escape the regex metacharacter, splitting on literal dots → `[a, b, c]`.
- `",a,,b,".split(",")`: produces `["", "a", "", "b", ""]`, then default-limit trims trailing empties → `[, a, , b]`. **Leading empties are preserved**, only trailing ones are trimmed.
- `",a,,b,".split(",", -1)`: negative limit → no trimming → `[, a, , b, ]`.

**Rules**:
- `split` takes a **regex**, not a literal. Escape `.`, `|`, `(`, `)`, `+`, `*`, `?`, `^`, `$`, `[`, `]`, `{`, `}`, `\`.
- Default limit `0` trims trailing empties only. Use limit `-1` for fidelity (e.g. when round-tripping through join).
- For literal delimiters, `Pattern.quote(",")` or use `Splitter` from Guava if available.

---

## DBG-18 Solution

**Compiles?** Yes. **Output:**
```
3
```
then throws `java.lang.IllegalStateException: stream has already been operated upon or closed`.

**Mechanism**: a `Stream` is a **single-use** pipeline. Calling any terminal operation (`count()`, `sum()`, `forEach`, `collect`, …) marks the stream as consumed. The second terminal call on the same stream throws `IllegalStateException` — note: not a checked exception, not `NoSuchElementException`, the exact class is `java.lang.IllegalStateException`.

**Fixes**:
- If you might consume the data twice, materialise it first: `List<Integer> nums = …; nums.stream()….count(); nums.stream()….sum();`.
- Or use a `Supplier<Stream<T>>` that returns a fresh stream each call.

**Rule**: streams are not collections. A stream is closer to an iterator — you traverse once, that's it. Don't store streams in fields, don't return streams from public APIs unless the caller expects single-use semantics.

---

## DBG-19 Solution

**Compiles?** **No.** Compile error on `x = 2;` — *"variable x might already have been assigned"*.

**Mechanism**: `final` fields must be **definitely assigned exactly once** by the time the constructor finishes (JLS §16). After `x = 1;`, the compiler knows `x` is definitely assigned, so `x = 2;` is a re-assignment attempt — forbidden.

If you removed the offending line:
- `arr = new int[]{1, 2, 3}` is fine — that's the one assignment to `arr`.
- `h.arr[0] = 99` is fine — `final` on a reference field forbids **reassigning the reference**, not **mutating the referent**. The array's contents are not protected by `final`.
- Output would be `99`.

**Rules**:
- `final` on a primitive or wrapper field = the value can never change.
- `final` on a reference field = the reference can never change, but the object it points to can.
- For real immutability of contents, use unmodifiable wrappers (`List.copyOf`, `Collections.unmodifiableList`) or genuinely immutable types (`String`, `record` of immutable components).

---

## DBG-20 Solution

**Compiles?** Yes. **Output (single-threaded):** `42`.

**The bug**: this is the **broken double-checked locking** pattern. The field `instance` is **not `volatile`**. Under concurrent access, the Java Memory Model permits the publishing thread's writes to `instance = new Config()` to be reordered or partially visible: a second thread can observe `instance != null` before observing the writes that initialised `instance.value`. That second thread would read `instance.value == 0` (the default), even though `value` is initialised to 42 in the field declaration.

The single-threaded run masks the bug entirely. This is the classic Karat-style trap: the code *looks* correct (double-check, synchronized block, lazy init), and only fails on a multicore JVM under contention — rarely, intermittently, hard to reproduce.

**Fix**:
```java
private static volatile Config instance;
```
The `volatile` qualifier establishes a happens-before edge: the constructor's writes are guaranteed visible to any thread that subsequently reads a non-null `instance`.

**Alternatives that don't need DCL at all** (often preferred):
- **Initialisation-on-demand holder idiom**: lazy and thread-safe via the JVM's class-init guarantees.
  ```java
  private static class Holder { static final Config INSTANCE = new Config(); }
  public static Config getInstance() { return Holder.INSTANCE; }
  ```
- **Eager static field**: `private static final Config INSTANCE = new Config();` if cheap to construct.

**Interviewer vocabulary**: "happens-before", "publication safety", "partially-constructed object", "JMM reordering."

---

## DBG-21 Solution

**Compiles?** Yes. **Output:**
```
42
42
```
then throws `java.lang.NumberFormatException` on `Integer.parseInt("0x10")`. Execution stops; the remaining lines never run, but if reached:
- `Integer.parseInt("ff", 16)` would return `255`.
- `Integer.parseInt("9999999999")` would throw `NumberFormatException` (value exceeds `Integer.MAX_VALUE`).

**Mechanism**:
- `"+42"`: `parseInt` explicitly accepts a leading `+` or `-` sign (since Java 7).
- `"042"`: `parseInt` does **not** treat leading zero as octal — always decimal in radix-10 mode. Returns 42, not 34.
- `"0x10"`: no hex prefix support. Use `Integer.decode("0x10")` if you want prefix-driven radix detection.
- `"ff"` with radix 16: explicit radix → 255.
- `"9999999999"`: numerically valid digits but overflows `int` → `NumberFormatException` (not `ArithmeticException` — parsing diagnoses the overflow).

**Rules**:
- `Integer.parseInt` is strict on syntax (no whitespace, no underscores, no suffix, no prefix) but accepts a sign.
- For prefix-driven parsing (`0x`, `0`, `#`), use `Integer.decode`.
- Always trim untrusted input before parsing, and prefer `Integer.parseInt(s.trim(), 10)` for explicitness.

---

## DBG-22 Solution

**Compiles?** **No.** The first `copy(ints, nums)` call compiles fine; the second call `copy(objs, dest)` fails to type-check.

**Mechanism**:
- For `copy(ints, nums)`: `src = List<Integer>` constrains `? extends T` to mean `T :> Integer`; `dst = List<Number>` constrains `? super T` to mean `T <: Number`. The compiler infers `T = Integer` (or `Number`), satisfying both bounds. ✅
- For `copy(objs, dest)`: `src = List<Object>` requires `T :> Object`, so `T = Object`. `dst = List<Number>` requires `T <: Number`, so `T <: Number`. No type satisfies both `Object <: T` *and* `T <: Number` (other than vacuously). Inference fails → compile error: *"no instance(s) of type variable(s) T exist so that …"*.

**PECS phrasing**: `List<? extends T>` is a **Producer** (you read `T` out). `List<? super T>` is a **Consumer** (you write `T` in). The signature `copy(? extends T src, ? super T dst)` is the canonical PECS pattern. It works when `dst`'s element type is a supertype of `src`'s element type — copying `Integer`s into a `Number` list. It fails when you try to push `Object`s into a `Number` list, because `Object` isn't a `Number`.

**If you wanted the second call to compile**, you'd need `List<? extends Number>` as `src` — but `List<Object>` is not a `List<? extends Number>`, so the API is correctly rejecting an unsafe copy.

---

## DBG-23 Solution

**Compiles?** Yes. **Output:**
```
1
null
null
true
```

**Mechanism**: `record Tag(List<String> labels) {}` auto-generates `hashCode` and `equals` from its components — for the `labels` field that means delegating to `List.hashCode` and `List.equals`, both of which depend on **the current contents** of the list.

- `map.put(t, 1)`: `t.hashCode()` is computed from `["a", "b"]`, placing the entry in bucket A.
- `map.get(t)`: same hashCode, finds it → returns `1`.
- `labels.add("c")`: same `Tag` instance, but its components now hash differently (`["a", "b", "c"]`). The entry in the map is still in **bucket A**, but `map.get(t)` now hashes to **bucket B** → looks in the wrong bucket → returns `null`.
- `map.get(t2)`: `t2` has components `["a", "b", "c"]`, hashes to bucket B — also empty → `null`. (The orphaned entry in bucket A is unreachable by any lookup.)
- `t.equals(t2)`: both have current components `["a", "b", "c"]` → `true`. (And `t.hashCode() == t2.hashCode()` is also true — so the *invariant* between `equals` and `hashCode` is satisfied *now*, but the **map's invariant** that an entry stays in its bucket is permanently broken.)

**Rule**: a `record` is no protection if its components are mutable. The "keys must be effectively immutable" rule applies to records, sealed classes, custom classes, everything. To make `Tag` safe: take a defensive copy in the canonical constructor.
```java
record Tag(List<String> labels) {
    public Tag {
        labels = List.copyOf(labels);
    }
}
```
This freezes the list at construction time. Now mutation of the caller's `labels` doesn't affect the `Tag`.

---

# Ladder Solutions

## LADDER-01 Solution

### Bug

`totalActiveLoans()` counts all loans, ignoring the `returned` flag.

```java
public int totalActiveLoans() {
    return (int) loans.stream().count();  // BUG: counts everything
}
```

### Fix

```java
public int totalActiveLoans() {
    return (int) loans.stream().filter(l -> !l.returned).count();
}
```

The signal in the test data: 5 loans total, 3 are active (l2, l4, l5 — the ones without `markReturned()`). The buggy version returns 5, the test expects 3.

### Task 2: `mostBorrowedBook()`

```java
public Book mostBorrowedBook() {
    if (loans.isEmpty()) return null;
    Map<Book, Long> counts = loans.stream()
        .collect(Collectors.groupingBy(l -> l.book, Collectors.counting()));
    return counts.entrySet().stream()
        .max(Map.Entry.comparingByValue())
        .map(Map.Entry::getKey)
        .orElse(null);
}
```

Test:
```java
assert reg.mostBorrowedBook().equals(b1) :
    "mostBorrowedBook should be b1, was " + reg.mostBorrowedBook().title;
```

In the test data, b1 appears in 3 loans (l1, l3, l5), b2 once, b3 once. So b1 wins.

### Task 3: `averageLoanDuration()`

```java
public double averageLoanDuration() {
    return loans.stream()
        .filter(l -> l.returned)
        .mapToInt(Loan::getDuration)
        .average()
        .orElse(0.0);
}
```

---

## LADDER-02 Solution

### Bug

`totalRevenue()` filters `PENDING` instead of `PAID`.

```java
.filter(o -> o.status == OrderStatus.PENDING)  // BUG: wrong status
```

### Fix

```java
.filter(o -> o.status == OrderStatus.PAID)
```

In the test, paid orders are o1 (12.0) and o3 (15.0), totaling 27.0.

### Task 2: `cheapestItemPerCategory()`

```java
public Map<String, MenuItem> cheapestItemPerCategory() {
    return orders.stream()
        .filter(o -> o.status == OrderStatus.PAID)
        .flatMap(o -> o.items.stream())
        .collect(Collectors.toMap(
            item -> item.category,
            item -> item,
            (a, b) -> a.price <= b.price ? a : b
        ));
}
```

The merge function `(a, b) -> a.price <= b.price ? a : b` keeps the cheaper item when two items share a category.

### Task 3: `bestRevenueDay()`

```java
public int bestRevenueDay() {
    Map<Integer, Double> revByDay = orders.stream()
        .filter(o -> o.status == OrderStatus.PAID)
        .collect(Collectors.groupingBy(
            o -> o.dayPlaced,
            Collectors.summingDouble(Order::total)
        ));
    return revByDay.entrySet().stream()
        .max(Map.Entry.comparingByValue())
        .map(Map.Entry::getKey)
        .orElse(-1);
}
```

---

## LADDER-03 Solution

### Bug

`totalRepetitionsAllExercises()` sums `e.durationSeconds` instead of `e.repetitions`.

```java
total += e.durationSeconds;  // BUG: wrong field
```

### Fix

```java
total += e.repetitions;
```

Test expects: completed workouts are w1 (10+1=11) and w3 (20+15=35). Total = 46.

### Task 2: `averageDurationByExercise()`

```java
public Map<String, Double> averageDurationByExercise() {
    return workouts.stream()
        .filter(w -> w.completed)
        .flatMap(w -> w.exercises.stream())
        .collect(Collectors.groupingBy(
            e -> e.name,
            Collectors.averagingInt(e -> e.durationSeconds)
        ));
}
```

For the test data, "squat" completed appearances: 60s in w1, 65s in w3 → avg 62.5. "plank": 90 → avg 90. "pushup": 45 → avg 45.

### Task 3: `longestStreakDays()`

```java
public int longestStreakDays() {
    List<Integer> days = workouts.stream()
        .filter(w -> w.completed)
        .map(w -> w.day)
        .distinct()
        .sorted()
        .collect(Collectors.toList());
    if (days.isEmpty()) return 0;
    int longest = 1, current = 1;
    for (int i = 1; i < days.size(); i++) {
        if (days.get(i) == days.get(i - 1) + 1) current++;
        else current = 1;
        longest = Math.max(longest, current);
    }
    return longest;
}
```

---

## LADDER-04 Solution

### Bug

`availableSeats()` subtracts ALL reservations from totalSeats — including waitlisted and cancelled ones, which don't occupy seats.

```java
return totalSeats - reservations.size();  // BUG
```

### Fix

```java
public int availableSeats() {
    long confirmed = reservations.stream()
        .filter(r -> r.status == ReservationStatus.CONFIRMED)
        .count();
    return totalSeats - (int) confirmed;
}
```

Signal in test data: 4 reservations but only 2 are confirmed (r1, r2). Buggy version returns 10-4=6; test expects 10-2=8.

### Task 2: `revenueByRoute()`

```java
public Map<String, Double> revenueByRoute() {
    return flights.stream()
        .flatMap(f -> f.reservations.stream()
            .filter(r -> r.status == ReservationStatus.CONFIRMED)
            .map(r -> Map.entry(f.getRoute(), r.pricePaid)))
        .collect(Collectors.groupingBy(
            Map.Entry::getKey,
            Collectors.summingDouble(Map.Entry::getValue)
        ));
}
```

### Task 3: `bestSellingClass()`

```java
public TravelClass bestSellingClass() {
    Map<TravelClass, Long> counts = flights.stream()
        .flatMap(f -> f.reservations.stream())
        .filter(r -> r.status == ReservationStatus.CONFIRMED)
        .collect(Collectors.groupingBy(r -> r.travelClass, Collectors.counting()));
    return counts.entrySet().stream()
        .max(Map.Entry.comparingByValue())
        .map(Map.Entry::getKey)
        .orElse(null);
}
```

---

## LADDER-05 Solution

This is the **closest direct analog** to the Karat gym membership question — counting only one valid status when two should count.

### Bug

```java
if (s == AnswerStatus.CORRECT) {
    attempted++;
}
```

Only counts CORRECT. INCORRECT also means "attempted." Identical structure to the gym bug that counted only GOLD as paid (forgetting SILVER).

### Fix

```java
if (s == AnswerStatus.CORRECT || s == AnswerStatus.INCORRECT) {
    attempted++;
}
```

In the test: 6 total answers. CORRECT + INCORRECT = 4 (a1.q1, a2.q1, a2.q2, a3.q1). 4/6 = 0.6667.

### Task 2: `hardestQuestion()`

```java
public Question hardestQuestion() {
    Map<Question, int[]> counts = new HashMap<>();  // [correct, incorrect]
    for (Attempt a : attempts) {
        for (Map.Entry<Question, AnswerStatus> e : a.answers.entrySet()) {
            counts.computeIfAbsent(e.getKey(), k -> new int[2]);
            if (e.getValue() == AnswerStatus.CORRECT) counts.get(e.getKey())[0]++;
            else if (e.getValue() == AnswerStatus.INCORRECT) counts.get(e.getKey())[1]++;
        }
    }
    Question hardest = null;
    double worstRate = -1;
    for (Map.Entry<Question, int[]> e : counts.entrySet()) {
        int correct = e.getValue()[0], incorrect = e.getValue()[1];
        if (correct + incorrect == 0) continue;
        double rate = (double) incorrect / (correct + incorrect);
        if (rate > worstRate) {
            worstRate = rate;
            hardest = e.getKey();
        }
    }
    return hardest;
}
```

### Task 3: `mostImprovedStudent()`

```java
public int mostImprovedStudent() {
    Map<Integer, List<Attempt>> byStudent = attempts.stream()
        .collect(Collectors.groupingBy(a -> a.studentId));
    
    int bestStudent = -1;
    double bestImprovement = Double.NEGATIVE_INFINITY;
    for (Map.Entry<Integer, List<Attempt>> e : byStudent.entrySet()) {
        List<Attempt> sorted = e.getValue().stream()
            .sorted(Comparator.comparingInt(a -> a.dayTaken))
            .collect(Collectors.toList());
        if (sorted.size() < 2) continue;
        Attempt first = sorted.get(0);
        Attempt last = sorted.get(sorted.size() - 1);
        double accuracyDelta = accuracy(last) - accuracy(first);
        if (accuracyDelta > bestImprovement) {
            bestImprovement = accuracyDelta;
            bestStudent = e.getKey();
        }
    }
    return bestStudent;
}

private double accuracy(Attempt a) {
    long c = a.answers.values().stream().filter(s -> s == AnswerStatus.CORRECT).count();
    long i = a.answers.values().stream().filter(s -> s == AnswerStatus.INCORRECT).count();
    return c + i == 0 ? 0.0 : (double) c / (c + i);
}
```

---

## LADDER-06 Solution

### Bug

`totalDistanceLogged()` doesn't filter to completed journeys.

```java
return journeys.stream()
    .mapToInt(Journey::totalDistance)
    .sum();   // BUG: no .filter(j -> j.complete)
```

### Fix

```java
public int totalDistanceLogged() {
    return journeys.stream()
        .filter(j -> j.complete)
        .mapToInt(Journey::totalDistance)
        .sum();
}
```

This is structurally identical to the Karat obstacle course `personalBest()` bug — same "missing complete filter" pattern. Test: j1 (250) + j3 (250) = 500; j2 is incomplete and excluded.

### Task 2: `totalDistancePerDriver()`

```java
public Map<String, Integer> totalDistancePerDriver() {
    return journeys.stream()
        .filter(j -> j.complete)
        .collect(Collectors.groupingBy(
            j -> j.driver,
            Collectors.summingInt(Journey::totalDistance)
        ));
}
```

### Task 3: `averageSpeedPerDriver()`

```java
public Map<String, Double> averageSpeedPerDriver() {
    return journeys.stream()
        .filter(j -> j.complete && j.totalTime() > 0)
        .collect(Collectors.groupingBy(
            j -> j.driver,
            Collectors.averagingDouble(j -> (double) j.totalDistance() / j.totalTime())
        ));
}
```

---

## LADDER-07 Solution

### Bug

`subtotal()` uses `basePrice` instead of `effectiveUnitPrice()` (which applies discounts).

```java
sum += line.product.basePrice * line.quantity;  // BUG: ignores discount
```

### Fix

```java
public double subtotal() {
    return lines.stream().mapToDouble(CartLine::lineTotal).sum();
}
```

Test: 2 books at 50% off = 2 × 10 = 20; 5 pens at 0% off = 10. Total 30.

### Task 2: `bestPricePerProduct()` (the bestOfBests analog)

```java
public Map<String, Double> bestPricePerProduct() {
    Map<String, Double> best = new HashMap<>();
    for (Cart cart : carts) {
        if (cart.status != CartStatus.CHECKED_OUT) continue;
        for (CartLine line : cart.lines) {
            String name = line.product.name;
            double price = line.effectiveUnitPrice();
            best.merge(name, price, Math::min);
        }
    }
    return best;
}
```

The `merge` call with `Math::min` is the elegant Java-8 way to maintain a running minimum per key — analogous to the per-obstacle minimum in `bestOfBests`.

### Task 3: `mostPopularBundle()` (pair analysis)

```java
public List<String> mostPopularBundle() {
    Map<Set<String>, Integer> pairCount = new HashMap<>();
    for (Cart cart : carts) {
        if (cart.status != CartStatus.CHECKED_OUT) continue;
        List<String> names = cart.lines.stream()
            .map(l -> l.product.name)
            .distinct()
            .collect(Collectors.toList());
        for (int i = 0; i < names.size(); i++) {
            for (int j = i + 1; j < names.size(); j++) {
                Set<String> pair = new HashSet<>(Arrays.asList(names.get(i), names.get(j)));
                pairCount.merge(pair, 1, Integer::sum);
            }
        }
    }
    return pairCount.entrySet().stream()
        .max(Map.Entry.comparingByValue())
        .map(e -> new ArrayList<>(e.getKey()))
        .orElse(Collections.emptyList());
}
```

---

## LADDER-08 Solution

### Bug

`totalCompletedPlays()` returns total events without checking `isCompleted()`.

```java
return events.size();  // BUG
```

### Fix

```java
public int totalCompletedPlays() {
    return (int) events.stream().filter(PlayEvent::isCompleted).count();
}
```

Test: 5 events, 3 completed (s1@230, s2@360, s3@195).

### Task 2: `topGenreByCompletedPlays()`

```java
public String topGenreByCompletedPlays() {
    if (events.isEmpty()) return null;
    Map<String, Long> counts = events.stream()
        .filter(PlayEvent::isCompleted)
        .collect(Collectors.groupingBy(e -> e.song.genre, Collectors.counting()));
    return counts.entrySet().stream()
        .max(Map.Entry.comparingByValue())
        .map(Map.Entry::getKey)
        .orElse(null);
}
```

### Task 3: `mostSkippedSong()`

```java
public Song mostSkippedSong() {
    Map<Song, long[]> counts = new HashMap<>();  // [completed, total]
    for (PlayEvent e : events) {
        counts.computeIfAbsent(e.song, k -> new long[2]);
        counts.get(e.song)[1]++;
        if (e.isCompleted()) counts.get(e.song)[0]++;
    }
    Song result = null;
    double worstRate = -1;
    for (Map.Entry<Song, long[]> e : counts.entrySet()) {
        long completed = e.getValue()[0], total = e.getValue()[1];
        if (total < 3) continue;
        double skipRate = (double) (total - completed) / total;
        if (skipRate > worstRate) {
            worstRate = skipRate;
            result = e.getKey();
        }
    }
    return result;
}
```

---

## LADDER-09 Solution

### Bug

`balance()` doesn't filter for `POSTED` status — it sums all transactions including PENDING and REVERSED.

```java
for (Transaction t : transactions) {
    // BUG: no status check
    if (t.type == TransactionType.CREDIT) bal += t.amount;
    else bal -= t.amount;
}
```

### Fix

```java
public double balance() {
    double bal = 0;
    for (Transaction t : transactions) {
        if (t.status != TransactionStatus.POSTED) continue;
        if (t.type == TransactionType.CREDIT) bal += t.amount;
        else bal -= t.amount;
    }
    return bal;
}
```

Test data: t1 (+1000 posted), t2 (−200 posted), t3 (−50 pending — skip), t4 (−100 reversed — skip). Balance = 1000−200 = 800.

### Task 2: `highestSpendingCategory()`

```java
public String highestSpendingCategory() {
    Map<String, Double> totals = accounts.stream()
        .flatMap(a -> a.transactions.stream())
        .filter(t -> t.status == TransactionStatus.POSTED)
        .filter(t -> t.type == TransactionType.DEBIT)
        .collect(Collectors.groupingBy(
            t -> t.category,
            Collectors.summingDouble(t -> t.amount)
        ));
    return totals.entrySet().stream()
        .max(Map.Entry.comparingByValue())
        .map(Map.Entry::getKey)
        .orElse(null);
}
```

### Task 3: `monthOverMonthChange()`

```java
public Map<String, Double> monthOverMonthChange() {
    List<Integer> months = accounts.stream()
        .flatMap(a -> a.transactions.stream())
        .filter(t -> t.status == TransactionStatus.POSTED)
        .map(t -> t.month)
        .distinct()
        .sorted()
        .collect(Collectors.toList());
    if (months.size() < 2) return Collections.emptyMap();
    int recent = months.get(months.size() - 1);
    int prior  = months.get(months.size() - 2);
    
    Map<String, Double> recentTotals = sumByCategory(recent);
    Map<String, Double> priorTotals = sumByCategory(prior);
    
    Set<String> categories = new HashSet<>();
    categories.addAll(recentTotals.keySet());
    categories.addAll(priorTotals.keySet());
    
    Map<String, Double> result = new HashMap<>();
    for (String cat : categories) {
        result.put(cat, recentTotals.getOrDefault(cat, 0.0)
                       - priorTotals.getOrDefault(cat, 0.0));
    }
    return result;
}

private Map<String, Double> sumByCategory(int month) {
    return accounts.stream()
        .flatMap(a -> a.transactions.stream())
        .filter(t -> t.status == TransactionStatus.POSTED && t.type == TransactionType.DEBIT && t.month == month)
        .collect(Collectors.groupingBy(t -> t.category, Collectors.summingDouble(t -> t.amount)));
}
```

---

## LADDER-10 Solution

### Bug

`confirmedRoomNights()` doesn't filter for confirmed status.

```java
return bookings.stream()
    .mapToInt(Booking::nights)
    .sum();  // BUG: includes cancelled
```

### Fix

```java
public int confirmedRoomNights() {
    return bookings.stream()
        .filter(b -> b.status == BookingStatus.CONFIRMED)
        .mapToInt(Booking::nights)
        .sum();
}
```

Test: b1 (3) + b3 (4) + b4 (2) = 9. b2 is cancelled.

### Task 2: `mostBookedRoom()`

```java
public Room mostBookedRoom() {
    if (bookings.isEmpty()) return null;
    Map<Room, Long> counts = bookings.stream()
        .filter(b -> b.status == BookingStatus.CONFIRMED)
        .collect(Collectors.groupingBy(b -> b.room, Collectors.counting()));
    return counts.entrySet().stream()
        .max(Map.Entry.comparingByValue())
        .map(Map.Entry::getKey)
        .orElse(null);
}
```

### Task 3: `chanceOfFullOccupancyOnDay(int day, int trials)` — Monte Carlo

This is the analog of `chanceOfPersonalBest`. The articulation matters here — even if you don't finish the code, talking through the simulation pattern out loud scores points.

```java
public double chanceOfFullOccupancyOnDay(int day, int trials) {
    // For each room, build the pool of historical occupancy durations
    // (only from confirmed bookings of that room).
    Map<Room, List<Integer>> nightsPool = new HashMap<>();
    for (Room r : rooms) {
        List<Integer> pool = bookings.stream()
            .filter(b -> b.status == BookingStatus.CONFIRMED && b.room.equals(r))
            .map(Booking::nights)
            .collect(Collectors.toList());
        nightsPool.put(r, pool);
    }
    
    // For each room, build the pool of historical check-in days.
    Map<Room, List<Integer>> startPool = new HashMap<>();
    for (Room r : rooms) {
        List<Integer> pool = bookings.stream()
            .filter(b -> b.status == BookingStatus.CONFIRMED && b.room.equals(r))
            .map(b -> b.checkInDay)
            .collect(Collectors.toList());
        startPool.put(r, pool);
    }
    
    Random rng = new Random();
    int successes = 0;
    
    trial: for (int t = 0; t < trials; t++) {
        for (Room r : rooms) {
            List<Integer> nights = nightsPool.get(r);
            List<Integer> starts = startPool.get(r);
            if (nights.isEmpty() || starts.isEmpty()) continue trial;
            
            int simStart = starts.get(rng.nextInt(starts.size()));
            int simNights = nights.get(rng.nextInt(nights.size()));
            int simEnd = simStart + simNights;
            
            // If this room is NOT occupied on `day`, this trial fails.
            if (!(day >= simStart && day < simEnd)) continue trial;
        }
        successes++;
    }
    
    return (double) successes / trials;
}
```

**The talking-out-loud articulation** (this matters more than the code):

> "I want to estimate the probability that all rooms are occupied on the target day. I'll simulate by, for each room, randomly drawing a start day from past confirmed start days for that room and a duration from past confirmed durations. Each trial: draw simulated check-in/check-out for every room; check if every room covers the target day. Run 10,000 trials; the success fraction is the answer.
>
> Edge case: if a room has zero historical confirmed bookings, that room can't be occupied on any day, so the trial fails — using `continue trial` to skip ahead.
>
> The two pools — durations and start days — are pre-computed once outside the trial loop for efficiency."

---

# Final Notes

For each problem, after reviewing the solution:

1. **Re-attempt within 24 hours.** Solutions you peeked at don't stick unless you re-solve from scratch.
2. **Note the technical term**, especially for debugging problems. "Method hiding," "string pool," "happens-before," "PECS" — those are the words the interviewer is grading.
3. **For ladder problems, identify the bug pattern**: missing filter, wrong filter, wrong field. The same patterns repeat. Recognizing the pattern in the first read of the failing test is half the speed gain.

---

**← [Back to Master Index](karat-practice-INDEX.md)** | **[Debugging Problems](karat-debugging-problems.md)** | **[Ladder Problems](karat-ladder-problems.md)**
