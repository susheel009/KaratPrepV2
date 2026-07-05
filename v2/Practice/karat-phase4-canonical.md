# Karat Phase 4 — Multi-Class Multi-Part Problems (Canonical 3)

> [← Interview structure](../00_INTERVIEW_STRUCTURE.md) · [Practice index](./karat-practice-INDEX.md) · [← Phase 3 Canonical](./karat-phase3-canonical.md)
>
> **Priority:** 🔴 Critical — ~75% of your grade · **Backs:** [01 Concurrency](../01_concurrency.md) · [02 Collections](../02_collections.md) · [03 OOP](../03_oop_language.md) · [06 Java 8+](../06_java8_plus.md) · [16 Debugging](../16_debugging.md)
>
> **What this file is:** the 3 exact multi-class multi-part problems reported from the Citi Karat workbook. Each has verbatim code, all sub-parts, and solutions. For 10 additional look-alike drills see [`karat-ladder-problems.md`](./karat-ladder-problems.md).

## Contents

1. [The Problem](#1-the-problem) — why Phase 4 exists
2. [Walkthrough](#2-walkthrough) — 40-minute discipline
3. [First Code](#3-first-code) — canonical class layout
4. [Build Up — the 3 canonical problems](#4-build-up--the-3-canonical-problems)
   - [4.1 Obstacle Course (RunCollection) — 5 parts](#41-obstacle-course-runcollection--5-parts)
   - [4.2 Gym Membership — 3 parts](#42-gym-membership--3-parts)
   - [4.3 Highway Toll Log (countJourneys) — 3 parts](#43-highway-toll-log-countjourneys--3-parts)
5. [Going Deep — interview-level material](#5-going-deep--interview-level-material)
6. [Memory Aids](#6-memory-aids)
7. [Cheat Sheet — Rapid-Fire Q&A](#7-cheat-sheet--rapid-fire-qa)
8. [Self-Test — variants](#8-self-test--variants)
9. [Glossary](#9-glossary)

> **How to read this file.** §1–§3 install the mental model. §4 has the 3 canonical problems verbatim with all parts and solutions. §5 covers follow-ups you'll be asked.
> **15 minutes before the interview?** Skip to §7 Cheat Sheet.

---

## 1. The Problem

Picture the interview past minute 20. You've done the intro. You've survived the concept quick-fire. You've talked through 3 or 4 debugging snippets. Now the interviewer says:

> *"Great. I'm going to paste a longer problem in the editor. It has three or four classes. Read through them, and let me know when you're ready. Then there'll be a failing test — start there."*

She pastes it. You see three classes and a `Solution` harness. Maybe 80–150 lines of code. There's a `main` method with test data. When you press "Run", one `assert` fails.

You have **40 minutes**. That's not 40 minutes of coding — it's 40 minutes for the whole flow: reading, dry-running, fixing, adding a test, then implementing an *extension* method, then implementing a *follow-up* extension or optimization. The interviewer walks you forward: Part 1 (fix the bug), Part 2 (extension), Part 3 (harder extension or discussion). Getting Part 1 and Part 2 done cleanly is a *pass*. Part 3 is bonus.

The trap is the same in all three canonical problems: **the bug is a missing filter or a wrong filter in one method**. Not a typo, not a null, not concurrency — a *logical* mistake in aggregation that the failing test data will point right at if you read it carefully. Every problem is built the same way: an **entity** (`Run`, `Member`, `LogEntry`), a **container** (`RunCollection`, `Membership`, `LogFile`), and one or more **statistics methods** on the container. The statistics method has the bug.

Recognise the pattern, and you have already de-risked the round. The rest is discipline.

---

## 2. Walkthrough

Every Phase 4 problem gets the same 40-minute structure.

### 2.1 The 40-minute budget

| Minutes | What you're doing | Talk-out-loud template |
|:-------:|-------------------|------------------------|
| 0–5 | Read every class aloud | *"Entity is `X` — it holds fields A, B, C. Container is `Y` — it holds a `List<X>` and a `Course/Membership/LogFile` reference. The stats method under test is `Z`."* |
| 5–7 | Read the test data and failing assertion | *"The test asserts `Z()` returns 17, we got 13. Looking at the data, run 4 is incomplete — it must be leaking into the stat."* |
| 7–10 | Dry-run the failing method line by line | *"The stream doesn't filter `r.complete`. That's the bug. Fix: add `.filter(r -> r.complete)` before `mapToInt`."* |
| 10–13 | Apply the fix + add a test | Run all tests. Confirm green. |
| 13–20 | Part 2 (extension) | *"Contract: for each obstacle index, take the min across all runs (including incomplete). Sum the mins. Return int."* Write code. Test. |
| 20–35 | Part 3 (harder extension) | Talk through the algorithm before writing code. If time is tight, describe the approach and stub. |
| 35–40 | Follow-up questions / optimization | Discuss thread safety, testability, memory, big-O. |

### 2.2 Read-order discipline

1. Read the **problem context** paragraph twice.
2. Read the **entity** class — what does it hold?
3. Read the **container** class — what invariants does it maintain?
4. Read the **`Solution` main** — what is the sample data, and what does the *failing* assertion expect?
5. Only *then* look at the stat method with the bug.

### 2.3 Failing-test-data is the hint

Karat test data is chosen to point at the bug. If a failing assertion expects `17` and you got `13`, ask: what property does the input at 13 have that the inputs contributing to 17 don't? In Obstacle Course, the 13-second run is **incomplete**. That single word tells you the bug is a missing `complete` filter.

### 2.4 Voice the fix in English before writing code

*"The stream aggregates all runs. It should aggregate only complete runs. I'll add `.filter(r -> r.complete)` before `mapToInt`."* One sentence. If you can't produce a sentence like that, you don't understand the bug yet — keep reading.

### 2.5 When to sacrifice Part 3

If minute 30 arrives and Parts 1 & 2 are green but Part 3 hasn't started: describe the algorithm out loud, sketch a stub, then talk through complexity. Explicit trade-off ("I have 10 min left, so let me describe the approach clearly instead of writing incomplete code") signals seniority. Silently rathole and you look junior even if you type furiously.

### 2.6 Behaviour markers the interviewer scores

- Reading test data aloud.
- Naming the bug pattern ("missing filter on complete state").
- Adding a test *after* the fix — not just checking green.
- Voicing complexity ("this is O(n·m) — n runs, m obstacles").
- When stuck: asking a targeted question, never sitting silent.

Cross-references: [`16 Debugging §5.1 UMPIRE`](../16_debugging.md#51-umpire-for-debugging-interview-cadence) for the debugging cadence. [`10 Testing`](../10_testing.md) for what an added test should look like.

---

## 3. First Code

The canonical class shape you will see in Problem 1 (Obstacle Course). Recognise this triple and you have already recognised the problem class:

```java
// ENTITY — a value class with equals/hashCode
class Course {
    String title;
    int obstacleCount;
    Course(String t, int n) { title = t; obstacleCount = n; }
    @Override public boolean equals(Object o) {
        if (!(o instanceof Course c)) return false;
        return Objects.equals(title, c.title) && obstacleCount == c.obstacleCount;
    }
    @Override public int hashCode() { return Objects.hash(title, obstacleCount); }
}

// CONTAINER — holds state, tracks completion
class Run {
    Course course;
    boolean complete;
    List<Integer> obstacleTimes = new ArrayList<>();
    Run(Course c) { course = c; }
    void addObstacleTime(int t) {
        if (complete) throw new IllegalStateException("Run complete");
        obstacleTimes.add(t);
        if (obstacleTimes.size() == course.obstacleCount) complete = true;
    }
    int getRunTime() {
        return obstacleTimes.stream().mapToInt(Integer::intValue).sum();
    }
}

// AGGREGATOR — the class you'll be fixing methods on
class RunCollection {
    Course course;
    List<Run> runs = new ArrayList<>();
    RunCollection(Course c) { course = c; }
    int getNumRuns() { return runs.size(); }
    void addRun(Run r) {
        if (!r.course.equals(course))
            throw new IllegalArgumentException("run's Course != collection's");
        runs.add(r);
    }
    int personalBest()      { /* Part 1: has a bug */ }
    int bestOfBests()       { /* Part 2 */ }
    double chanceOfPersonalBest(Run inProgress) { /* Part 3 */ }
}
```

**Recognise the shape:**

| Slot | This problem | Gym Membership | Toll Log |
|------|--------------|----------------|----------|
| Entity | `Course` | `Member` | `LogEntry` |
| Container (has completion state) | `Run` | (Member has status) | (LogEntry has boothType) |
| Aggregator (has the buggy method) | `RunCollection.personalBest` | `Membership.getMembershipStatistics` | `LogFile.countJourneys` |

The bug always lives in the aggregator's stat method. That's the muscle memory you want.

---

## 4. Build Up — the 3 canonical problems

### 4.1 Obstacle Course (`RunCollection`) — 5 parts

**Overview.** A racer runs an obstacle course made of N obstacles. A `Run` records the time per obstacle. A `RunCollection` holds all `Run`s for one `Course`. We track three statistics: `personalBest`, `bestOfBests`, and Monte-Carlo `chanceOfPersonalBest` given an in-progress `Run`.

**Sample data the interviewer will paste.**

```
Obstacles:  O1  O2  O3  O4
  Run 1:    3   4   5   6    (total: 18)   ← complete
  Run 2:    4   4   4   5    (total: 17)   ← complete, PB
  Run 3:    4   5   4   6    (total: 19)   ← complete
  Run 4:    5   5   3        (total: 13)   ← INCOMPLETE (only 3 obstacles)
  BoB:      3   4   3   5    (total: 15)   ← best of bests (per-column min)
```

Full starter class outline is in §3 above. The interviewer will paste it minus the method bodies.

---

#### Part 1 — Fix the bug in `personalBest()`

**Buggy starter code.**

```java
public int personalBest() {
    return runs.stream()
        .mapToInt(Run::getRunTime)
        .min()
        .orElse(Integer.MAX_VALUE);
}
```

**Failing test.** Expected `17`, got `13`.

**Why it fails.** Run 4 has 3 obstacles totalling 13 seconds — it's *incomplete*, but it isn't excluded. So it beats the real PB of 17.

**Fix.** Filter to complete runs before aggregating:

```java
public int personalBest() {
    return runs.stream()
        .filter(r -> r.complete)
        .mapToInt(Run::getRunTime)
        .min()
        .orElse(Integer.MAX_VALUE);
}
```

**Add a test.** `assert runCollection.personalBest() == 17;` — and also an edge-case test with only incomplete runs: `assert emptyCollection.personalBest() == Integer.MAX_VALUE;`.

**What the interviewer listens for.**
- You read the sample data before touching code.
- You *name* the bug type ("missing filter on complete state").
- You voice the fix in English before typing.
- You add a test.

---

#### Part 2 — Implement `bestOfBests()`

**Contract.** For each obstacle index (0..N-1), take the minimum time observed across **all runs including incomplete** — but only if that run reached that obstacle. Sum the per-index minimums.

**Sample data.** Column mins are `3, 4, 3, 5` → total `15`.

**Implementation.**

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

**Test.** `assert runCollection.bestOfBests() == 15;`

**What the interviewer listens for.**
- You state the contract clearly ("for each obstacle index, the min *across* runs — including incomplete runs that reached that index").
- You handle the "run didn't reach obstacle i" edge case (`i < r.obstacleTimes.size()`).
- You choose the cleanest iteration; a nested for-loop here is fine, a stream is fine too.

**Stream alternative.**

```java
public int bestOfBests() {
    return IntStream.range(0, course.obstacleCount)
        .map(i -> runs.stream()
            .filter(r -> i < r.obstacleTimes.size())
            .mapToInt(r -> r.obstacleTimes.get(i))
            .min()
            .orElse(Integer.MAX_VALUE))
        .sum();
}
```

Both are acceptable. Pick whichever you can write faster.

---

#### Part 3 — Implement `chanceOfPersonalBest(Run inProgress)`

**Contract.** Given an in-progress `Run` with some obstacles already completed, simulate 10 000 trials by filling the remaining obstacles with times randomly sampled from the pool of observed times at that index (across all runs including incomplete ones). Return the fraction of trials whose total ≤ current PB.

**Expected tolerance.** Result must land within ±0.02 of the true probability. Karat's test cases target approximately 0.50, 0.833, 0.948 — a naïve Monte Carlo with 10 000 trials just barely satisfies the tolerance.

**Implementation.**

```java
public double chanceOfPersonalBest(Run inProgress) {
    final int TRIALS = 10_000;
    final int pb = personalBest();
    final int done = inProgress.obstacleTimes.size();
    final int total = course.obstacleCount;
    final int base = inProgress.getRunTime();

    // Build pool of times per obstacle index — done ONCE, outside the trial loop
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

**Key implementation points.**
- Pool is built *once* outside the trial loop. Rebuilding it 10 000 times is the #1 wrong turn.
- `int[]` instead of `List<Integer>` for the pool — avoids autoboxing per sample.
- `ThreadLocalRandom.current()` is faster and lock-free vs `new Random()`.
- Compare `simTime <= pb` — the workbook wants "chance of achieving PB or better" (≤, not <).

**What the interviewer listens for.**
- You precompute the pool.
- You handle the "already-done obstacles" correctly by starting the inner loop at `done` and using `base = inProgress.getRunTime()`.
- You name `ThreadLocalRandom` unprompted (a senior signal).
- You state the ±0.02 tolerance expectation.

---

#### Part 4 — Follow-up: how would you optimize?

Discussion, not code. Answer with a bullet list, ranked by impact:

1. **Precompute the per-obstacle pool once outside the trial loop.** (Already done above.)
2. **Use primitive `int[]` instead of `List<Integer>` for the pool** — eliminates autoboxing on every sample.
3. **Use `ThreadLocalRandom.current()` or `SplittableRandom`** — lock-free, faster than `new Random()` shared across trials.
4. **Short-circuit each trial.** If `simTime` already exceeds `pb`, break out of the inner loop and count it as a miss. Reduces average work per trial.
5. **Parallelise the 10 000 trials.** Split into `Runtime.availableProcessors()` chunks; each chunk uses its own `ThreadLocalRandom`; reduce the hit counts:
   ```java
   int hits = IntStream.range(0, TRIALS)
       .parallel()
       .filter(t -> simulateOnce(base, done, total, pool) <= pb)
       .toArray().length;
   ```
   Or with an `ExecutorService` and `CompletableFuture` for finer control.
6. **Enumerate exactly instead of sampling** — if the number of remaining obstacles and pool sizes are small, cross-product all possibilities. Deterministic answer, no variance.

**Senior-signal callouts.**
- Name `LongAdder` if the parallel version needs a shared counter under high contention.
- Note that `parallelStream` uses `ForkJoinPool.commonPool` — fixed to `parallelism - 1` threads. For controlled parallelism, use a custom `ForkJoinPool` or `ExecutorService`.

---

#### Part 5 — Follow-up: exact time for the current in-progress run before completion

Discussion + design. The workbook expects you to talk through this:

- Record `Instant startTimestamp = clock.instant();` (or `System.nanoTime()`) when the `Run` is constructed.
- Add `Duration getElapsed()` that returns `Duration.between(startTimestamp, clock.instant())` — `Run` does not need to be `complete` for this to work.
- For per-obstacle live times, store the timestamp at each `addObstacleTime()` call and compute deltas: `obstacleFinishTimes[i] - obstacleFinishTimes[i-1]`.
- For testability, **inject a `java.time.Clock`** so tests can freeze/advance time deterministically. Avoid calling `System.nanoTime()` or `Instant.now()` directly inside the domain object.

**Skeleton.**

```java
class Run {
    private final Course course;
    private final Clock clock;
    private final Instant startTime;
    private final List<Instant> obstacleFinishTimes = new ArrayList<>();
    boolean complete;
    List<Integer> obstacleTimes = new ArrayList<>();

    Run(Course c, Clock clock) {
        this.course = c;
        this.clock = clock;
        this.startTime = clock.instant();
    }

    Duration getElapsed() {
        return Duration.between(startTime, clock.instant());
    }
    // …addObstacleTime, getRunTime unchanged conceptually
}
```

**What the interviewer listens for.**
- You name `java.time.Clock` injection unprompted.
- You separate wall time (elapsed) from summed obstacle times.
- You test with a fixed / stepping `Clock` (`Clock.fixed(...)`, `Clock.offset(...)`).

**Cross-link.** [`10 Testing §clock-injection`](../10_testing.md) · [`01 Concurrency §threadlocalrandom`](../01_concurrency.md)

---

### 4.2 Gym Membership — 3 parts

**Overview.** A gym has members. Each `Member` has an `id`, a `name`, and a `MembershipStatus` (BRONZE, SILVER, GOLD). BRONZE is the free default; SILVER and GOLD are paid tiers. The `Membership` class manages members and computes stats. Multi-part extensions add workout tracking.

**Sample data from the workbook.** 5 members: John Doe (BRONZE → promoted to SILVER), Alex C (BRONZE), Marie C (GOLD), Joe D (SILVER), June R (BRONZE). Expected: `totalMembers=5`, `totalPaid=3`, `conversionRate≈60.0`.

**Skeleton the interviewer usually provides.**

```java
enum MembershipStatus { BRONZE, SILVER, GOLD }

class Member {
    int memberId;
    String name;
    MembershipStatus membershipStatus;

    public Member(int id, String name, MembershipStatus s) {
        this.memberId = id; this.name = name; this.membershipStatus = s;
    }
    @Override public boolean equals(Object o) {
        if (!(o instanceof Member m)) return false;
        return memberId == m.memberId
            && Objects.equals(name, m.name)
            && membershipStatus == m.membershipStatus;
    }
    @Override public int hashCode() { return Objects.hash(memberId, name, membershipStatus); }
}

class Membership {
    List<Member> members = new ArrayList<>();
    void addMember(Member m) { members.add(m); }
    void updateMembership(int memberId, MembershipStatus s) {
        for (Member m : members) {
            if (m.memberId == memberId) { m.membershipStatus = s; return; }
        }
    }
    Map<String, Object> getMembershipStatistics() { /* Part 1 fix */ }
    // Part 2 & 3 methods
}
```

---

#### Part 1 — Fix the paid-members bug

**Buggy starter code.**

```java
long totalPaid = members.stream()
    .filter(m -> m.membershipStatus == MembershipStatus.GOLD)
    .count();
double conversionRate = (double) totalPaid / members.size() * 100;
```

**Failing test.** Expected `conversionRate ≈ 60.0` (3 of 5 paid). Actual: `20.0` (1 of 5, only Marie counted).

**Why it fails.** Only `GOLD` is counted as paid — but `SILVER` is also a paid tier. Bonus bug: `members.size()` can be zero → divide-by-zero.

**Fix — include SILVER + guard divide-by-zero.**

```java
long totalPaid = members.stream()
    .filter(m -> m.membershipStatus == MembershipStatus.GOLD
              || m.membershipStatus == MembershipStatus.SILVER)
    .count();

int total = members.size();
double conversionRate = total == 0 ? 0.0 : (double) totalPaid / total * 100.0;
```

**What the interviewer listens for.**
- You catch **both** bugs — the missing SILVER *and* the divide-by-zero. The workbook lists both.
- You name the pattern ("wrong filter — missing a tier").
- You add a test with an empty membership.

**Alternative filter.**

```java
.filter(m -> m.membershipStatus != MembershipStatus.BRONZE)
```

Cleaner if BRONZE is the *only* free tier — but more brittle if a future tier (`FREE_TRIAL`) is added. The explicit `GOLD || SILVER` is more defensive.

---

#### Part 2 — Add workout session tracking

**Contract.** Introduce a `WorkoutSession` value class. `Membership` should let you record sessions per member and retrieve them.

**Implementation.**

```java
class WorkoutSession {
    int memberId;
    Instant startTime;
    int durationMinutes;

    public WorkoutSession(int memberId, Instant start, int minutes) {
        this.memberId = memberId;
        this.startTime = start;
        this.durationMinutes = minutes;
    }
}
```

Inside `Membership`:

```java
private final Map<Integer, List<WorkoutSession>> sessionsByMember = new HashMap<>();

public void recordWorkout(WorkoutSession s) {
    sessionsByMember.computeIfAbsent(s.memberId, k -> new ArrayList<>()).add(s);
}

public List<WorkoutSession> getMemberSessions(int memberId) {
    return sessionsByMember.getOrDefault(memberId, List.of());
}
```

**What the interviewer listens for.**
- You use `computeIfAbsent` (senior signal — replaces the classic "check if key, put empty list, then add" three-liner).
- You return an empty *immutable* list (`List.of()`) when the member has no sessions — so the caller can't accidentally mutate the map's internals.
- You *don't* validate member existence unless asked. Adds work not in the contract; discuss if the interviewer probes.

---

#### Part 3 — Average workout session time per member

**Contract.** Return the average `durationMinutes` for a given member. Return `0.0` if the member has no sessions.

**Implementation.**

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

**Alternative return type.** `Optional<Double>` — signals "no sessions" more honestly than `0.0`. Discuss with the interviewer which they prefer; both are defensible.

**What the interviewer listens for.**
- You use `IntStream.average()` (returns `OptionalDouble`).
- You handle the empty case *before* streaming to avoid awkward `.orElse` in the middle.
- **Follow-up discussion topics** — the workbook mentions:
  - Edge cases (no sessions, member not in map).
  - **Thread safety** — if two threads call `recordWorkout` concurrently, `HashMap` is not thread-safe. Solution: `ConcurrentHashMap` for the outer map, and `Collections.synchronizedList` or `CopyOnWriteArrayList` for the inner list (or synchronize the whole `recordWorkout` method).
  - Return `Optional<Double>` vs `0.0` — semantic difference.
  - Whether `recordWorkout` should validate member existence.

**Cross-link.** [`02 Collections §concurrent-hashmap`](../02_collections.md) · [`06 Java 8+ §optional`](../06_java8_plus.md)

---

### 4.3 Highway Toll Log (`countJourneys`) — 3 parts

**Overview.** The system ingests log lines from highway toll booths. Each line has a timestamp, a license plate, a location+direction token (e.g. `210E`), and a `boothType` (`ENTRY`, `MAINROAD`, `EXIT`). A **complete journey** for one plate is `ENTRY → 0+ MAINROAD → EXIT`.

**Sample log the interviewer will paste.**

```
90750.191 JOX304 250E ENTRY
91081.684 JOX304 260E MAINROAD
91082.101 THX138 110E ENTRY
91483.251 JOX304 270E MAINROAD
91873.920 THX138 120E MAINROAD
91874.493 JOX304 280E EXIT
91982.102 THX138 290E EXIT
92301.302 THX138 300E ENTRY
92371.302 THX138 310E EXIT

// Expected: 3 complete journeys total
// JOX304 → 1,  THX138 → 2
```

---

#### Part 1 — Understand the `LogEntry` parser

**Starter code (interviewer provides).**

```java
class LogEntry {
    double timestamp;
    String licensePlate;
    String boothType;   // "ENTRY" | "MAINROAD" | "EXIT"
    int location;
    String direction;   // "EAST" | "WEST"

    public LogEntry(String logLine) {
        String[] tok = logLine.split(" ");
        this.timestamp = Double.parseDouble(tok[0]);
        this.licensePlate = tok[1];
        String locTok = tok[2];
        this.location = Integer.parseInt(locTok.substring(0, locTok.length() - 1));
        char dir = locTok.charAt(locTok.length() - 1);
        if (dir == 'E')      this.direction = "EAST";
        else if (dir == 'W') this.direction = "WEST";
        else throw new IllegalArgumentException("Bad direction: " + dir);
        this.boothType = tok[3];
    }
}
```

**What the interviewer will ask you to voice.**
- What does this class do? *"Parses one log line into a value object."*
- What are the fields? *"Timestamp, plate, location, direction, boothType."*
- What's the encoding trick? *"Location+direction are packed into one token like `250E`; last char is direction, the rest is a decimal integer."*
- What are the failure modes? *"Not enough tokens → `ArrayIndexOutOfBoundsException`. Non-numeric location → `NumberFormatException`. Bad direction char → the explicit `IllegalArgumentException`."*

---

#### Part 2 — Implement `LogFile.countJourneys()`

**Contract.** Count the total number of complete journeys across all plates. A journey per plate is `ENTRY → 0+ MAINROAD → EXIT`.

**Implementation — small state machine per plate.**

```java
class LogFile {
    List<LogEntry> entries = new ArrayList<>();
    public void addEntry(LogEntry e) { entries.add(e); }

    public int countJourneys() {
        // Track last-seen booth type per plate as a small state machine.
        Map<String, String> state = new HashMap<>();
        int journeys = 0;

        for (LogEntry e : entries) {
            String prev = state.get(e.licensePlate);
            switch (e.boothType) {
                case "ENTRY":
                    state.put(e.licensePlate, "ENTRY");
                    break;
                case "MAINROAD":
                    if ("ENTRY".equals(prev) || "MAINROAD".equals(prev)) {
                        state.put(e.licensePlate, "MAINROAD");
                    }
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
}
```

**Assumption from the prompt.** *"The log contains only complete journeys, there are no missing entries."* So we do not have to guard against orphaned `MAINROAD` / `EXIT` lines. If the interviewer relaxes this later, the state machine above already handles it gracefully — orphaned entries silently do nothing.

**Test.** `assert logFile.countJourneys() == 3;`

**What the interviewer listens for.**
- You name the pattern — *"per-plate state machine"*.
- You use `.equals` for `String` comparison, not `==` (Phase 3 trap resurfacing).
- You remove the state on `EXIT` — otherwise a subsequent `ENTRY` for the same plate would find a stale state.
- **You state the transition table explicitly.** Interviewers love this:

  | prev state | event | new state | journey++? |
  |-----------|-------|----------|:----------:|
  | null | ENTRY | ENTRY | no |
  | ENTRY | MAINROAD | MAINROAD | no |
  | MAINROAD | MAINROAD | MAINROAD | no |
  | ENTRY | EXIT | null (removed) | **yes** |
  | MAINROAD | EXIT | null (removed) | **yes** |
  | null | MAINROAD or EXIT | null (orphan) | no |

---

#### Part 3 — Likely follow-ups

The workbook lists five follow-ups the interviewer commonly asks. Have a one-sentence sketch for each.

##### `Map<String, Integer> countJourneysByPlate()`

Per-plate journey count. Same state machine, but increment a per-plate counter instead of a global one:

```java
public Map<String, Integer> countJourneysByPlate() {
    Map<String, String> state = new HashMap<>();
    Map<String, Integer> counts = new HashMap<>();
    for (LogEntry e : entries) {
        String prev = state.get(e.licensePlate);
        switch (e.boothType) {
            case "ENTRY":
                state.put(e.licensePlate, "ENTRY"); break;
            case "MAINROAD":
                if ("ENTRY".equals(prev) || "MAINROAD".equals(prev))
                    state.put(e.licensePlate, "MAINROAD");
                break;
            case "EXIT":
                if ("ENTRY".equals(prev) || "MAINROAD".equals(prev)) {
                    counts.merge(e.licensePlate, 1, Integer::sum);
                    state.remove(e.licensePlate);
                }
                break;
        }
    }
    return counts;
}
```

##### `double averageJourneyDuration()`

Sum `EXIT.timestamp − matching ENTRY.timestamp` divided by the number of complete journeys. Need to remember the entry timestamp per plate — extend the state map to `Map<String, Double>` where the value is the ENTRY timestamp:

```java
public double averageJourneyDuration() {
    Map<String, Double> entryTs = new HashMap<>();
    double totalDuration = 0.0;
    int completed = 0;
    for (LogEntry e : entries) {
        switch (e.boothType) {
            case "ENTRY":
                entryTs.put(e.licensePlate, e.timestamp); break;
            case "MAINROAD":
                // no-op for duration
                break;
            case "EXIT":
                Double start = entryTs.remove(e.licensePlate);
                if (start != null) {
                    totalDuration += (e.timestamp - start);
                    completed++;
                }
                break;
        }
    }
    return completed == 0 ? 0.0 : totalDuration / completed;
}
```

##### `String longestJourneyPlate()`

Same shape as `averageJourneyDuration` — track max duration seen, remember which plate held it, return the plate.

##### `List<String> validate()`

Detect anomalies: `EXIT` with no matching `ENTRY`; `ENTRY` while a journey is already in progress; direction changes mid-journey. Return a list of human-readable warnings.

##### Streaming variant — `Consumer<LogEntry> streamingCount()`

Refactor `countJourneys` into a `Consumer<LogEntry>` that updates state as lines arrive, so the log can be processed as a stream without materialising the whole `entries` list. Useful for very large logs:

```java
public Consumer<LogEntry> streamingCount(int[] counterRef) {
    Map<String, String> state = new HashMap<>();
    return e -> {
        String prev = state.get(e.licensePlate);
        switch (e.boothType) {
            case "ENTRY": state.put(e.licensePlate, "ENTRY"); break;
            case "MAINROAD":
                if ("ENTRY".equals(prev) || "MAINROAD".equals(prev))
                    state.put(e.licensePlate, "MAINROAD"); break;
            case "EXIT":
                if ("ENTRY".equals(prev) || "MAINROAD".equals(prev)) {
                    counterRef[0]++;
                    state.remove(e.licensePlate);
                }
                break;
        }
    };
}
```

**Cross-link.** [`02 Collections §hashmap`](../02_collections.md) · [`06 Java 8+ §consumer`](../06_java8_plus.md) · [`16 Debugging §state-machines`](../16_debugging.md)

---

## 5. Going Deep — interview-level material

### 5.1 Monte-Carlo variance — why 10 000 trials

The standard error of a Monte Carlo estimate for a probability `p` from `N` trials is `sqrt(p(1-p)/N)`. Worst case at `p=0.5`: `SE = sqrt(0.25/10000) = 0.005`. Karat's ±0.02 tolerance corresponds to ~4σ — safely inside the confidence interval on almost every run. Below 10 000 trials the tolerance gets tight; above 10 000 diminishing returns. If asked why 10 000, this is the formula.

### 5.2 State-machine formalisation for the toll log

The transition table in Part 4.3 Part 2 is a **deterministic finite automaton (DFA)** with states `{start, ENTRY, MAINROAD}` and an accepting transition on `EXIT`. Formalising it makes the code easier to defend under interviewer pressure: *"This is a DFA per plate; each transition corresponds to one row of the transition table."*

### 5.3 `Clock` injection for testability

Java 8 introduced `java.time.Clock` explicitly for dependency injection into time-dependent code. Testing with:

```java
Clock fixed = Clock.fixed(Instant.parse("2025-01-01T00:00:00Z"), ZoneOffset.UTC);
Run r = new Run(course, fixed);
```

Advancing time in tests:

```java
Clock steppedClock = new Clock() {
    Instant t = Instant.parse("2025-01-01T00:00:00Z");
    public Instant instant() { return t; }
    public ZoneId getZone() { return ZoneOffset.UTC; }
    public Clock withZone(ZoneId z) { return this; }
    public void advance(Duration d) { t = t.plus(d); }
};
```

Or use Mockito/Instant utilities. Interviewers reward `Clock` injection unprompted.

### 5.4 `ThreadLocalRandom` vs `SplittableRandom` vs `Random`

- **`Random`** — the OG. Thread-safe via `AtomicLong` for its seed → contention under multi-threaded use.
- **`ThreadLocalRandom.current()`** — one `Random` per thread. Lock-free per thread. Correct for parallel Monte Carlo when `parallelStream`/`ExecutorService` threads are the workers.
- **`SplittableRandom`** — designed for `ForkJoinPool` — supports `.split()` to derive independent generators for subtasks. Good for recursive parallelism.

For a Karat 10 000-trial Monte Carlo, `ThreadLocalRandom` is the right answer.

### 5.5 Enumeration vs sampling

If the remaining obstacle count `k` is small and each pool has size `p_i`, the total combination space is `∏ p_i`. If that product is small enough (say, ≤ 100 000), enumerate exactly instead of sampling:

```java
// Pseudocode
long space = 1;
for (int i = done; i < total; i++) space *= pool.get(i).length;
if (space <= 100_000) {
    // enumerate every combination, compute exact P(complete <= pb)
}
```

Deterministic answer, no variance. Mentioning this trade-off is a senior signal.

### 5.6 Concurrent map + concurrent list — the recorder pattern

If `recordWorkout` is called from many threads (Gym P2), naïve `HashMap<Integer, List<WorkoutSession>>` fails. Two fixes at different granularities:

```java
// Coarse — single lock, easy to reason about
public synchronized void recordWorkout(WorkoutSession s) {
    sessionsByMember.computeIfAbsent(s.memberId, k -> new ArrayList<>()).add(s);
}

// Fine-grained — ConcurrentHashMap + CopyOnWriteArrayList
private final Map<Integer, List<WorkoutSession>> sessionsByMember = new ConcurrentHashMap<>();
public void recordWorkout(WorkoutSession s) {
    sessionsByMember
        .computeIfAbsent(s.memberId, k -> new CopyOnWriteArrayList<>())
        .add(s);
}
```

`ConcurrentHashMap.computeIfAbsent` is atomic per key. `CopyOnWriteArrayList` is thread-safe but expensive on write — appropriate if reads dominate.

### 5.7 Big-O of the three canonical stats

| Stat | Time | Space |
|------|:----:|:-----:|
| `personalBest()` | O(n) — one pass over runs | O(1) |
| `bestOfBests()` | O(n · m) — runs × obstacles | O(1) |
| `chanceOfPersonalBest()` | O(T · (m − done)) — trials × remaining obstacles | O(n · m) for the pool |
| `countJourneys()` | O(E) — one pass over log entries | O(P) — one entry per plate in the state map |
| `getAverageSessionMinutes()` | O(S) — one pass over that member's sessions | O(1) |

Voicing complexity unprompted is another senior signal.

---

## 6. Memory Aids

### 6.1 Recognise-in-10-seconds triple

Any Phase 4 problem you see has these three slots. Name them fast:

| Slot | Cue words | Bug lives where? |
|------|-----------|------------------|
| **Entity** (value) | has fields, `equals`, `hashCode` | rarely |
| **Container** (state) | has a `List<Entity>`, tracks a completion flag or status | rarely |
| **Aggregator** (stats) | has methods like `personalBest`, `getMembershipStatistics`, `countJourneys` | **almost always here** |

### 6.2 Three canonical bugs

| Problem | Bug in Part 1 | Missing/wrong thing |
|---------|---------------|---------------------|
| Obstacle Course | `personalBest` includes incomplete runs | missing `.filter(r -> r.complete)` |
| Gym Membership | Paid-count counts only GOLD | missing SILVER in filter + divide-by-zero |
| Toll Log | (`countJourneys` in Part 2 — not a bug fix) | need per-plate state machine |

### 6.3 Monte-Carlo template

```
1. Build a pool per obstacle index ONCE (outside trial loop).
2. Loop TRIALS times:
     simTime = base (in-progress total)
     for each remaining obstacle:
       simTime += random pick from pool[i]
     if simTime <= pb: hits++
3. Return (double) hits / TRIALS.
```

Key checklist: **pool built once**, **primitive `int[]`**, **`ThreadLocalRandom`**, **inclusive `<= pb`**.

### 6.4 State-machine template (toll log)

```
Map<Key, State> state = new HashMap<>();
for each event:
    prev = state.get(key)
    switch (event.type):
        NEW_START → state.put(key, START)
        MIDDLE    → if prev in {START, MIDDLE}: state.put(key, MIDDLE)
        FINISH    → if prev in {START, MIDDLE}:
                        counter++
                        state.remove(key)
                    else: orphan, ignore
```

### 6.5 "If they ask X, first think Y" table

| If asked… | First think… | Then say… |
|-----------|--------------|-----------|
| Fix `personalBest` | which runs should count? | *"complete only, add `.filter(r -> r.complete)`"* |
| Compute best-per-column | per-index min across runs | *"nested loop or `IntStream.range` outer + inner stream"* |
| Simulate probability | Monte Carlo | *"build pool once, `ThreadLocalRandom`, 10 000 trials, tolerance ±0.02"* |
| Live elapsed time | inject a `Clock` | *"`java.time.Clock` injection; test with `Clock.fixed`"* |
| Fix paid-conversion | which tiers are paid? | *"SILVER **and** GOLD; guard divide-by-zero"* |
| Record workouts per member | grouped state | *"`computeIfAbsent` on a `Map<Id, List<Session>>`"* |
| Average session length | one-pass over member's list | *"`IntStream.average().orElse(0.0)`; return `Optional<Double>` if you want no-session semantics"* |
| Count highway journeys | per-plate state | *"DFA per plate, states `{ENTRY, MAINROAD}`, accept on `EXIT`"* |
| Per-plate counts | same DFA, per-plate counter | *"replace global `journeys++` with `counts.merge(plate, 1, Integer::sum)`"* |
| Streaming variant | avoid materialising log | *"return a `Consumer<LogEntry>` that closes over the state map"* |
| Thread-safe recorder | which map/list? | *"`ConcurrentHashMap` + `CopyOnWriteArrayList`; `computeIfAbsent` is atomic"* |

---

## 7. Cheat Sheet — Rapid-Fire Q&A

### Q1: What's the bug in `personalBest`?
**A:** Doesn't filter incomplete runs. Fix: `.filter(r -> r.complete)`.

### Q2: What's `bestOfBests`?
**A:** For each obstacle index, min time across all runs (including incomplete that reached that index). Sum the mins.

### Q3: Monte-Carlo template for `chanceOfPersonalBest`?
**A:** Precompute per-obstacle `int[]` pool. 10 000 trials. Each trial: `simTime = inProgress.total`; for each remaining obstacle, pick random from pool[i]; count `simTime <= pb`. Return `hits / TRIALS`.

### Q4: How to optimize `chanceOfPersonalBest`?
**A:** (1) precompute pool; (2) primitive `int[]`; (3) `ThreadLocalRandom`; (4) short-circuit when `simTime > pb`; (5) `parallelStream` across trials; (6) enumerate exactly if space small.

### Q5: How to add live time to `Run`?
**A:** Inject `java.time.Clock`. `startTime = clock.instant()` in constructor; `getElapsed()` returns `Duration.between(startTime, clock.instant())`.

### Q6: What's the bug in gym paid-conversion?
**A:** Filters only `GOLD`, misses `SILVER`. Also divide-by-zero on empty membership.

### Q7: How to record workouts per member?
**A:** `Map<Integer, List<WorkoutSession>>` + `computeIfAbsent(id, k -> new ArrayList<>()).add(s)`.

### Q8: Thread-safe workout recorder?
**A:** `ConcurrentHashMap<Integer, List<WorkoutSession>>` + `CopyOnWriteArrayList` for values (read-heavy). Or synchronized coarse method.

### Q9: How does `countJourneys` work?
**A:** Per-plate state machine. `Map<String, String>` from plate → last-seen booth. On EXIT after ENTRY/MAINROAD, increment and remove state.

### Q10: How to compute `averageJourneyDuration`?
**A:** Track ENTRY timestamps in a per-plate map. On EXIT, remove and add `(exit.ts - entry.ts)` to a running sum. Divide by count.

### Q11: What's the tolerance for `chanceOfPersonalBest`?
**A:** ±0.02. Standard error at 10 000 trials is ~0.005 → 4σ safe.

### Q12: When would you enumerate instead of sample?
**A:** If `∏ pool[i].length` for remaining obstacles is small (say ≤100 000). Deterministic, no variance.

---

## 8. Self-Test — variants

The existing [10 LADDER problems](./karat-ladder-problems.md) are structural variants of the 3 canonical problems here. Use them as timed practice — 35 min each.

**Direct variants of Obstacle Course (Course/Run/RunCollection triple):**
- [LADDER-01 Library Book Lending](./karat-ladder-problems.md#ladder-01--library-book-lending) — same "missing complete/returned filter" bug.
- [LADDER-04 Flight Booking](./karat-ladder-problems.md#ladder-04--flight-booking-system) — same shape, seat-availability filter.
- [LADDER-10 Hotel Reservations Monte Carlo](./karat-ladder-problems.md#ladder-10--hotel-reservations--monte-carlo) — the Monte-Carlo extension pattern.

**Direct variants of Gym Membership (paid-vs-free filter bug):**
- [LADDER-02 Restaurant Orders](./karat-ladder-problems.md#ladder-02--restaurant-order-history) — paid-vs-all confusion.
- [LADDER-05 Quiz Grading](./karat-ladder-problems.md#ladder-05--quiz-grading-system) — same "counts one status only" bug.
- [LADDER-09 Bank Ledger](./karat-ladder-problems.md#ladder-09--bank-account-ledger) — same "missing posted-status filter" bug.

**Direct variants of Toll Log (per-key state machine):**
- [LADDER-06 Highway Journey Log](./karat-ladder-problems.md#ladder-06--highway-journey-log) — the exact same problem shape.

**Extension challenges** — try before checking solutions:
- Refactor Obstacle Course to use records for `Course`.
- Make Gym Membership thread-safe (concurrent `recordWorkout`).
- Add `Consumer<LogEntry>` streaming to Toll Log.
- Add a `Clock`-injected `Run` and write a test that advances time by 10 seconds.

---

## 9. Glossary

| Term | Plain-English meaning |
|------|----------------------|
| **Aggregator** | The class whose methods compute statistics over the container's contents. Where the bug always lives. |
| **`Clock` injection** | Passing a `java.time.Clock` into domain objects so tests can freeze/advance time. |
| **`computeIfAbsent`** | `Map` method: if key missing, apply supplier and put; return existing-or-new value. Atomic on `ConcurrentHashMap`. |
| **`ConcurrentHashMap`** | Thread-safe `Map`; per-bucket locking; atomic `computeIfAbsent`. |
| **Container** | The class holding state — `Run`, `Member`, `LogEntry`. Usually has a completion flag. |
| **`CopyOnWriteArrayList`** | Thread-safe list — every mutation copies the underlying array. Read-heavy workloads only. |
| **DFA (Deterministic Finite Automaton)** | A state machine with one transition per (state, input) pair. The toll log per-plate state is a DFA. |
| **Entity** | The value class holding data — `Course`, `Member`, `LogEntry`. Has `equals`/`hashCode`. |
| **Monte Carlo** | Approximating a probability by randomly sampling many trials and counting hits. |
| **Personal Best (PB)** | Fastest complete run time in the collection. |
| **Best of Bests (BoB)** | Sum of the per-obstacle-index minimum times across all runs — a theoretical lower bound. |
| **`ForkJoinPool`** | JDK's work-stealing thread pool. `parallelStream` uses `ForkJoinPool.commonPool` by default. |
| **`SplittableRandom`** | JDK random designed for parallel algorithms — supports `.split()` for subtask independence. |
| **State machine** | An object that transitions between named states in response to input events. |
| **`ThreadLocalRandom`** | JDK random with one instance per thread — lock-free per thread. |
| **Tolerance (±0.02)** | The workbook's accepted error range for Monte-Carlo test cases. |

---

[← Interview structure](../00_INTERVIEW_STRUCTURE.md) · [Practice index](./karat-practice-INDEX.md) · [← Phase 3 Canonical](./karat-phase3-canonical.md)

[↑ Back to top](#karat-phase-4--multi-class-multi-part-problems-canonical-3)
