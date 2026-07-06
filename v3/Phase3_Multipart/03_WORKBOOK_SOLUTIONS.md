# 03 — Workbook Problems — SOLUTIONS (line-by-line + summary)

> Open this on your SECOND MONITOR alongside **[`03_WORKBOOK_PROBLEMS.md`](./03_WORKBOOK_PROBLEMS.md)** on your primary monitor.
>
> Runnable Java for the same 3 problems: **[`./java/`](./java/)** — copy into IntelliJ Scratch and run.

---

## Solution 1 — Obstacle Course

📎 [Back to Problem 1 statement](./03_WORKBOOK_PROBLEMS.md#problem-1--obstacle-course)

### Part 1 — Fix `personalBest`

**Bug:** The stream includes incomplete runs. Run 4 has time 13 (only 3 obstacles done), which is less than any complete run's total (17), so `.min()` returns 13 wrongly.

```java
public int personalBest() {
    return runs.stream()
        .filter(r -> r.complete)                     // (a) exclude incomplete runs
        .mapToInt(Run::getRunTime)                   // (b) each Run → its int total time
        .min()                                       // (c) find minimum (fastest)
        .orElse(Integer.MAX_VALUE);                  // (d) if no complete runs, return MAX
}
```

**Line-by-line:**
- `(a)` `.filter(r -> r.complete)` — keeps only Runs where `complete` is true. Voice: *"Only complete runs count as a personal best."*
- `(b)` `.mapToInt(Run::getRunTime)` — converts each Run into a primitive int. `mapToInt` → `IntStream` (specialized, no boxing).
- `(c)` `.min()` — returns `OptionalInt`. In `IntStream`, `min` uses natural int order (no Comparator needed).
- `(d)` `.orElse(Integer.MAX_VALUE)` — unwraps. If no runs complete, returns MAX as a sentinel.

**Trace on sample:**
```
Runs: [complete: 18], [complete: 17], [complete: 19], [incomplete: 13]
After filter: [18, 17, 19]
min → 17 ✓
```

---

### Part 2 — `bestOfBests`

**Contract.** For each obstacle index i (0..obstacleCount-1), find the min time at that index across ALL runs (complete or not). Sum.

```java
public int bestOfBests() {
    int total = 0;                                          // (a) accumulator
    for (int i = 0; i < course.obstacleCount; i++) {        // (b) outer: each obstacle index
        int minTime = Integer.MAX_VALUE;                    // (c) reset per-index min
        for (Run r : runs) {                                // (d) inner: each run
            if (i < r.obstacleTimes.size()                  // (e) run reached this obstacle?
                && r.obstacleTimes.get(i) < minTime) {      // (f) new min?
                minTime = r.obstacleTimes.get(i);           // (g) update
            }
        }
        total += minTime;                                   // (h) accumulate
    }
    return total;
}
```

**Line-by-line:**
- `(a)` `total = 0` — will hold sum of per-index mins.
- `(b)` Outer loop: one iteration per obstacle position.
- `(c)` **CRITICAL:** reset `minTime` inside the outer loop, not outside. Bug if placed above.
- `(d)` Inner loop: scan every Run.
- `(e)` Was the run long enough to reach obstacle `i`? Incomplete runs still count IF they got that far.
- `(f)` Standard "track min" pattern.
- `(g)` Update.
- `(h)` After inner loop, add the per-index min to running total.

**Trace on sample (obstacleCount = 4):**
```
i=0: Run1[0]=3, Run2[0]=4, Run3[0]=4, Run4[0]=5. min=3.
i=1: Run1[1]=4, Run2[1]=4, Run3[1]=5, Run4[1]=5. min=4.
i=2: Run1[2]=5, Run2[2]=4, Run3[2]=4, Run4[2]=3. min=3.
i=3: Run1[3]=6, Run2[3]=5, Run3[3]=6, Run4[3]=??(skip). min=5.
Total = 3+4+3+5 = 15 ✓
```

**Complexity.** *"O(obstacleCount × runs). Space O(1) beyond output."*

---

### Part 3 — `chanceOfPersonalBest` (Monte Carlo)

**Intuition.** Simulate what MIGHT happen for the remaining obstacles by drawing a random time from the observed distribution at each remaining obstacle. Repeat 10 000 times, count fraction that beat the PB.

```java
public double chanceOfPersonalBest(Run inProgress) {
    final int TRIALS = 10_000;
    final int pb = personalBest();
    final int done = inProgress.obstacleTimes.size();       // (a) how many obstacles done
    final int total = course.obstacleCount;
    final int base = inProgress.getRunTime();               // (b) time already spent

    // (c) Build pool ONCE — for each obstacle index, an int[] of observed times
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

    // (d) Simulate TRIALS times
    Random rand = ThreadLocalRandom.current();              // (e) faster than new Random()
    int hits = 0;
    for (int t = 0; t < TRIALS; t++) {
        int simTime = base;                                 // (f) start with time spent
        for (int i = done; i < total; i++) {                // (g) remaining obstacles only
            int[] arr = pool.get(i);
            simTime += arr[rand.nextInt(arr.length)];       // (h) draw random time
        }
        if (simTime <= pb) hits++;                          // (i) inclusive
    }
    return (double) hits / TRIALS;                          // (j) fraction
}
```

**Line-by-line:**
- `(a)` `done` = obstacles the current run finished.
- `(b)` `base` = time accumulated so far.
- `(c)` Pool built ONCE (outside trials). For each obstacle `i`, an `int[]` of every observed time at that index.
- `(d)` Trials loop begins.
- `(e)` `ThreadLocalRandom.current()` — much faster than `new Random()` (no sync). Senior signal.
- `(f)` Start each simulated total with actual elapsed.
- `(g)` For each remaining obstacle, sample.
- `(h)` `rand.nextInt(arr.length)` = uniform index. `arr[...]` = sampled time.
- `(i)` `<= pb` (inclusive) so ties count.
- `(j)` `(double)` cast critical — integer division would give 0.

**Key checklist:** pool built ONCE outside trials, primitive `int[]` (no boxing), `ThreadLocalRandom`, inclusive `<=`, inner loop starts at `done`.

**Complexity.** *"O(TRIALS × remaining). Pool build O(runs × obstacleCount)."*

---

### Follow-up ideas (voice if asked)

**Optimization.** Pool precomputed ✅, primitive `int[]` ✅, `ThreadLocalRandom` ✅, short-circuit if `simTime > pb`, `parallelStream` across trials, exact enumeration for small combos.

**Live time via `Clock` injection:**
```java
class Run {
    private final Clock clock;
    private final Instant startTime;
    Run(Course c, Clock clock) { ...; this.startTime = clock.instant(); }
    Duration getElapsed() { return Duration.between(startTime, clock.instant()); }
}
// In test: Clock.fixed(...) for determinism.
```

---

### 📌 Summary of Problem 1 — Obstacle Course

- **Pattern:** Entity/Container/Aggregator + Monte Carlo simulation.
- **Bug shape (Part 1):** Missing filter — incomplete runs leak into stats.
- **Part 2 pattern:** Nested loop — outer over indices, inner over runs. Per-index reset of `minTime`.
- **Part 3 pattern:** Simulation loop with precomputed sampling pool.
- **Senior signals:** `ThreadLocalRandom` (not `new Random`), primitive arrays, inclusive `<=`, injectable `Clock` for tests.
- **Big-O voiced:** O(n), O(obstacles × runs), O(TRIALS × remaining).
- **Karat cue:** *"For each index i, find X across all runs — sum."* → nested loop with per-i reset.

---

## Solution 2 — Gym Membership

📎 [Back to Problem 2 statement](./03_WORKBOOK_PROBLEMS.md#problem-2--gym-membership)

### Part 1 — Fix `getMembershipStatistics`

**Bugs (two):**
1. Only counts GOLD as paid — misses SILVER.
2. Divides by `members.size()` without empty guard → `ArithmeticException` or NaN.

```java
Map<String, Object> getMembershipStatistics() {
    Map<String, Object> stats = new HashMap<>();

    long totalPaid = members.stream()
        .filter(m -> m.membershipStatus == MembershipStatus.GOLD
                  || m.membershipStatus == MembershipStatus.SILVER)   // (a) OR — SILVER counts
        .count();                                                      // (b)

    int total = members.size();
    double conversionRate = total == 0                                 // (c) guard
        ? 0.0
        : (double) totalPaid / total * 100.0;                          // (d) cast BEFORE division

    stats.put("totalMembers", total);
    stats.put("totalPaid", totalPaid);
    stats.put("conversionRate", conversionRate);
    return stats;
}
```

**Line-by-line:**
- `(a)` `||` in the filter — GOLD OR SILVER. **Primary bug fix.**
- `(b)` `.count()` returns `long`.
- `(c)` Ternary guards against divide-by-zero.
- `(d)` `(double)` cast BEFORE division — otherwise `long / int` = integer division, fractional dropped.

**Trace on sample (1 GOLD, 2 SILVER, 2 BRONZE):**
```
totalPaid: 1 + 2 = 3
total = 5
conversionRate = 3.0 / 5 * 100 = 60.0 ✓
```

---

### Part 2 — Workout tracking

**Design:** `WorkoutSession` value class. `Membership` gains a `Map<Integer, List<WorkoutSession>>`.

```java
class WorkoutSession {
    int memberId;
    Instant startTime;
    int durationMinutes;

    WorkoutSession(int memberId, Instant startTime, int durationMinutes) {
        this.memberId = memberId;
        this.startTime = startTime;
        this.durationMinutes = durationMinutes;
    }
}

// Inside Membership:
private final Map<Integer, List<WorkoutSession>> sessionsByMember = new HashMap<>();

public void recordWorkout(WorkoutSession s) {
    sessionsByMember
        .computeIfAbsent(s.memberId, k -> new ArrayList<>())      // (a)
        .add(s);                                                   // (b)
}

public List<WorkoutSession> getMemberSessions(int memberId) {
    return sessionsByMember.getOrDefault(memberId, List.of());     // (c)
}
```

**Line-by-line:**
- `(a)` `computeIfAbsent(memberId, k -> new ArrayList<>())` — if no list for this memberId, create + put. Returns the list. Pattern 1 workhorse.
- `(b)` `.add(s)` — appends the session.
- `(c)` `getOrDefault(memberId, List.of())` — returns member's list or EMPTY immutable list. Never `null`.

**Why `computeIfAbsent` not `put`?** You want to APPEND. `computeIfAbsent` initializes only if needed and returns the list in one call.

---

### Part 3 — `getAverageSessionMinutes`

```java
public double getAverageSessionMinutes(int memberId) {
    List<WorkoutSession> list = getMemberSessions(memberId);      // (a) reuse Part 2
    if (list.isEmpty()) return 0.0;                                // (b) guard
    return list.stream()
        .mapToInt(s -> s.durationMinutes)                          // (c) primitive int
        .average()                                                  // (d) OptionalDouble
        .orElse(0.0);                                               // (e) safe unwrap
}
```

**Line-by-line:**
- `(a)` **Reuse `getMemberSessions`** — DRY. Senior signal.
- `(b)` Empty guard — defensive/clarity.
- `(c)` `mapToInt` = IntStream, no boxing.
- `(d)` `.average()` on empty stream = `OptionalDouble.empty()`.
- `(e)` `.orElse(0.0)` — safe default.

**Discussion (senior):**
- Empty handling: 0.0 vs `Optional<Double>` — chose 0.0 because contract asks for `double`.
- Thread safety: `HashMap` + `ArrayList` NOT safe. Options: `ConcurrentHashMap` + `CopyOnWriteArrayList`, `synchronized`, or `ReentrantReadWriteLock`.

---

### 📌 Summary of Problem 2 — Gym Membership

- **Pattern:** HashMap-per-key list (`computeIfAbsent` + `add`).
- **Bug shape (Part 1):** Under-filter (missing SILVER) + divide-by-empty.
- **Part 2 pattern:** `Map<K, List<V>>` via `computeIfAbsent(k, x -> new ArrayList<>()).add(v)`. Never return `null` — return `List.of()`.
- **Part 3 pattern:** `mapToInt` → `average` → `OptionalDouble.orElse(0.0)`.
- **Senior signals:** `computeIfAbsent`, `getOrDefault`, `List.of()`, thread-safety discussion.
- **Big-O voiced:** O(n) for all three.
- **Karat cue:** *"Group X by Y and query."* → `Map<Key, List<X>>` + `computeIfAbsent`.

---

## Solution 3 — Highway Toll Log

📎 [Back to Problem 3 statement](./03_WORKBOOK_PROBLEMS.md#problem-3--highway-toll-log)

### Part 1 — Understanding the `LogEntry` parser

```java
public LogEntry(String logLine) {
    String[] tok = logLine.split(" ");                                  // (a)
    this.timestamp = Double.parseDouble(tok[0]);                        // (b)
    this.licensePlate = tok[1];                                         // (c)
    String locTok = tok[2];                                             // (d)
    this.location = Integer.parseInt(locTok.substring(0, locTok.length() - 1));  // (e)
    char dir = locTok.charAt(locTok.length() - 1);                      // (f)
    if (dir == 'E')      this.direction = "EAST";                       // (g)
    else if (dir == 'W') this.direction = "WEST";
    else throw new IllegalArgumentException("Bad direction: " + dir);   // (h)
    this.boothType = tok[3];                                            // (i)
}
```

**Line-by-line:**
- `(a)` Split on single space → 4 tokens.
- `(b)` Token 0 = timestamp → `double`. Fails: `NumberFormatException`.
- `(c)` Token 1 = plate → raw String.
- `(d)` Token 2 = location+direction (e.g. `250E`).
- `(e)` Substring (all but last char) → `int`. Fails: `NumberFormatException`.
- `(f)` Last char = direction (`E` or `W`).
- `(g)` Map `E`→`EAST`, `W`→`WEST`.
- `(h)` Anything else → `IllegalArgumentException`.
- `(i)` Token 3 = booth type → raw String (`ENTRY` / `MAINROAD` / `EXIT`).

**Failure modes to name:**
- Too few tokens → `ArrayIndexOutOfBoundsException`.
- Non-numeric timestamp/location → `NumberFormatException`.
- Non-E/W direction → `IllegalArgumentException`.

---

### Part 2 — `countJourneys` (state machine per plate)

```java
public int countJourneys() {
    Map<String, String> state = new HashMap<>();                        // (a) whiteboard
    int journeys = 0;                                                    // (b)
    for (LogEntry e : entries) {                                         // (c)
        String prev = state.get(e.licensePlate);                         // (d)
        switch (e.boothType) {                                           // (e)
            case "ENTRY":
                state.put(e.licensePlate, "ENTRY");                      // (f)
                break;
            case "MAINROAD":
                if ("ENTRY".equals(prev) || "MAINROAD".equals(prev))     // (g) null-safe
                    state.put(e.licensePlate, "MAINROAD");
                break;
            case "EXIT":
                if ("ENTRY".equals(prev) || "MAINROAD".equals(prev)) {   // (h)
                    journeys++;                                          // (i)
                    state.remove(e.licensePlate);                        // (j) CRITICAL
                }
                break;
        }
    }
    return journeys;
}
```

**Line-by-line:**
- `(a)` Whiteboard: plate → current state. Missing plate = `null`.
- `(b)` Counter.
- `(c)` Iterate events in order.
- `(d)` Read state for this plate (may be null).
- `(e)` Switch on booth type.
- `(f)` ENTRY — always set state. Overwrites (handles ENTRY-without-EXIT edge).
- `(g)` MAINROAD — only if prev was ENTRY or MAINROAD. `"ENTRY".equals(prev)` (literal first!) handles null safely.
- `(h)` EXIT — only counts if valid prior state. Orphan EXIT (no prior ENTRY) is ignored.
- `(i)` Increment.
- `(j)` **CRITICAL:** `state.remove(plate)` — resets the whiteboard so next ENTRY for this plate starts fresh.

**Trace on sample:**
```
Event               prev   action                        state           journeys
JOX304 ENTRY        null   put ENTRY                     {JOX:ENTRY}     0
JOX304 MAINROAD     ENTRY  put MAINROAD                  {JOX:MAINROAD}  0
THX138 ENTRY        null   put ENTRY                     {JOX,THX:E}     0
JOX304 MAINROAD     MAINR  put MAINROAD (no change)      same            0
THX138 MAINROAD     ENTRY  put MAINROAD                  {JOX,THX:M}     0
JOX304 EXIT         MAINR  count++, remove               {THX:M}         1
THX138 EXIT         MAINR  count++, remove               {}              2
THX138 ENTRY        null   put ENTRY                     {THX:E}         2
THX138 EXIT         ENTRY  count++, remove               {}              3 ✓
```

**DFA transition table:**

| prev state | event | new state | count? |
|:-:|:-:|:-:|:-:|
| null | ENTRY | ENTRY | no |
| ENTRY / MAINROAD | MAINROAD | MAINROAD | no |
| ENTRY / MAINROAD | EXIT | *removed* | **YES** |
| null | MAINROAD | (ignored — orphan) | no |
| null | EXIT | (ignored — orphan) | no |

**Complexity:** *"O(n) — one pass. Space O(distinct plates)."*

---

### Part 3 — Likely follow-ups

**`Map<String, Integer> countJourneysByPlate()`** — same state machine, but on EXIT:
```java
counts.merge(e.licensePlate, 1, Integer::sum);
state.remove(e.licensePlate);
```

**`double averageJourneyDuration()`** — track ENTRY timestamp per plate:
```java
Map<String, Double> entryTs = new HashMap<>();
// on ENTRY: entryTs.put(plate, e.timestamp);
// on EXIT with valid prev:
//   sumDurations += e.timestamp - entryTs.get(plate);
//   completed++;
//   entryTs.remove(plate);
return completed == 0 ? 0.0 : sumDurations / completed;
```

**Streaming — `Consumer<LogEntry>`:**
```java
public Consumer<LogEntry> streamingCounter(int[] counterRef) {
    Map<String, String> state = new HashMap<>();
    return e -> {
        // same switch as Part 2, but counterRef[0]++ instead of journeys++
    };
}
```
`int[] counterRef` = "return by reference" trick (lambdas can't reassign captured primitives).

---

### 📌 Summary of Problem 3 — Highway Toll Log

- **Pattern:** Per-key state machine (Pattern 2 in `01_patterns_and_ds.md`).
- **Part 1:** Parse delimited log line. Know failure modes and exception classes.
- **Part 2 pattern:** `Map<Key, State>` whiteboard. On terminal event: increment counter AND `state.remove(key)`.
- **CRITICAL bug to avoid:** always `state.remove(key)` on EXIT — else ENTRY-EXIT-ENTRY-EXIT for same plate misbehaves.
- **Null-safety idiom:** `"ENTRY".equals(prev)` (literal first) — never NPEs on null prev.
- **Senior signals:** DFA transition table, orphan handling, streaming Consumer via lambda + `int[]` counter reference trick.
- **Big-O voiced:** O(n) time, O(distinct keys) space.
- **Karat cue:** *"Each entity goes through START → ... → END. Count completions."* → `Map<Key, State>`.

---

## Cross-problem takeaways

- **"Filter first, aggregate second"** — Obstacle Course Part 1 and Gym Part 1 both fail because aggregation happens before correct filter.
- **"Reset per iteration"** — Obstacle Course Part 2 needs `minTime = MAX_VALUE` INSIDE the outer loop.
- **"Never return null from a getter"** — return `List.of()`, `Optional.empty()`, or throw.
- **"Init containers with `computeIfAbsent`"** — Gym Part 2, Toll follow-ups.
- **"Remove from the state map on terminal event"** — Toll Part 2 core mechanic.
- **"O(n) with one pass tracking N vars"** — always mention after showing a two-pass solution.

---

[← 03_WORKBOOK_PROBLEMS](./03_WORKBOOK_PROBLEMS.md) · [→ 04_MOST_ASKED_GEMINI.md](./04_MOST_ASKED_GEMINI.md) · [Java files ↗](./java/)
