# 03 — Phase 3 Multi-part (40 min, GRADED, ~75% of your grade)

> Domain scenario, 3+ classes. Interviewer walks you through parts: fix bug → extend → follow-up.
> Every problem below has been reported from Citi Karat workbook. **Type each from a blank editor**, not copy-paste.

---

## Priority Table

| Rank | Problem | Tier | Parts | Confirmed |
|:----:|---------|:----:|:-----:|-----------|
| 1 | Obstacle Course (`RunCollection`) | 🔴 1 | 5 (incl. Monte-Carlo) | Workbook (repeated) |
| 2 | Gym Membership | 🔴 1 | 3 (paid-tier bug + workout tracking) | Workbook (repeated) |
| 3 | Highway Toll Log (`countJourneys`) | 🔴 1 | 3 (state machine per plate) | Workbook |

**GEMINI HOOK.** Additional community-reported Phase 4 problems (e.g. Stock Price, Parking Lot, LRU Cache) → Tier 2 section below.

---

## The 40-minute discipline (every problem, no exceptions)

```
0–5 min    READ all classes aloud. Voice what each does. Voice conventions.
5–7 min    READ the failing test data. Voice expected vs actual. Failing data IS the hint.
7–10 min   DRY-RUN the buggy method line by line. Voice the bug in one English sentence.
10–13 min  FIX + add a test. Run all tests. Confirm green.
13–20 min  PART 2 (extension). State the contract in one sentence before writing.
20–35 min  PART 3 (follow-up). Only if Parts 1 and 2 are green.
35–40 min  Buffer + follow-up questions.
```

**Rules while working:**
- Talk out loud constantly. Silence = confusion signal to interviewer.
- Read the failing test data carefully. It points at the bug.
- Voice the fix in English before typing.
- Add a test after the fix. Karat scores this.
- Say "I have 10 min left, let me describe the approach for Part 3 rather than write incomplete code" if pressed.

---

## The pattern to recognize in <10 seconds

Every Phase 3 problem has three slots. Identify them fast:

| Slot | Cue | Bug lives here? |
|------|-----|:---------------:|
| **Entity** (value class) | fields + `equals` + `hashCode` | rarely |
| **Container** (state + flag) | holds `List<Entity>` + completion flag / status | rarely |
| **Aggregator** (stat method) | has methods like `personalBest`, `getStatistics`, `countJourneys` | **almost always** |

**Bugs are always logical (missing filter, wrong filter, wrong field, wrong aggregate) — not syntax errors.**

---

## Tier 1 — Drill until you can write from blank editor in 20 min

### Problem 1 — Obstacle Course (RunCollection)

**Setting.** Racer runs an obstacle course of N obstacles. `Run` records times per obstacle. `RunCollection` holds runs for one `Course`. Stats: `personalBest`, `bestOfBests`, `chanceOfPersonalBest` (Monte-Carlo).

**Sample data.**
```
Obstacles:  O1  O2  O3  O4
  Run 1:    3   4   5   6    (total: 18, complete)
  Run 2:    4   4   4   5    (total: 17, complete, PB)
  Run 3:    4   5   4   6    (total: 19, complete)
  Run 4:    5   5   3        (total: 13, INCOMPLETE)
  BoB:      3   4   3   5    (total: 15)
```

**Skeleton (interviewer provides this):**
```java
class Course {
    String title; int obstacleCount;
    Course(String t, int n) { title = t; obstacleCount = n; }
    // equals + hashCode on (title, obstacleCount)
}

class Run {
    Course course; boolean complete;
    List<Integer> obstacleTimes = new ArrayList<>();
    Run(Course c) { course = c; }
    void addObstacleTime(int t) {
        if (complete) throw new IllegalStateException("Run complete");
        obstacleTimes.add(t);
        if (obstacleTimes.size() == course.obstacleCount) complete = true;
    }
    int getRunTime() { return obstacleTimes.stream().mapToInt(Integer::intValue).sum(); }
}

class RunCollection {
    Course course;
    List<Run> runs = new ArrayList<>();
    void addRun(Run r) {
        if (!r.course.equals(course)) throw new IllegalArgumentException();
        runs.add(r);
    }
    int personalBest()      { /* Part 1: fix bug */ }
    int bestOfBests()       { /* Part 2 */ }
    double chanceOfPersonalBest(Run inProgress) { /* Part 3 */ }
}
```

#### Part 1 — Fix `personalBest`

**Buggy starter:**
```java
public int personalBest() {
    return runs.stream()
        .mapToInt(Run::getRunTime)
        .min()
        .orElse(Integer.MAX_VALUE);
}
```

**Failing test.** Expects 17, gets 13.

**Bug.** Doesn't filter incomplete runs. Run 4 (13s, incomplete) sneaks in.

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

#### Part 2 — Implement `bestOfBests`

**Contract.** For each obstacle index (0..N-1), min time across ALL runs (including incomplete that reached that index). Sum.

**Sample.** Column mins: `3, 4, 3, 5` → total 15.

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

#### Part 3 — Implement `chanceOfPersonalBest`

**Contract.** 10 000 Monte-Carlo trials. Fill remaining obstacles with random times sampled from observed per-index pool. Return fraction with `simTime ≤ pb`. Tolerance ±0.02.

```java
public double chanceOfPersonalBest(Run inProgress) {
    final int TRIALS = 10_000;
    final int pb = personalBest();
    final int done = inProgress.obstacleTimes.size();
    final int total = course.obstacleCount;
    final int base = inProgress.getRunTime();

    // Precompute per-obstacle pool ONCE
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

**Interviewer expectation.** Karat's tests target ~0.50, 0.833, 0.948 across three cases. Must land within ±0.02.

**Key implementation checklist:**
- ✅ Pool built once outside trial loop
- ✅ Primitive `int[]` for pool (no boxing per sample)
- ✅ `ThreadLocalRandom.current()` (lock-free)
- ✅ Inclusive `<= pb`
- ✅ Start inner loop at `done`, base = `inProgress.getRunTime()`

#### Part 4 — Optimization discussion

Rank optimizations by impact:
1. Precompute pool outside trial loop ✅
2. Primitive `int[]` ✅
3. `ThreadLocalRandom` ✅
4. Short-circuit inner loop if `simTime > pb`
5. Parallelise trials via `IntStream.range(0, TRIALS).parallel()...` or `ExecutorService`
6. Exact enumeration if remaining-combination count is small (deterministic)

Name `LongAdder` if the parallel version needs a shared counter under contention.

#### Part 5 — Live time / Clock injection

Discussion + skeleton:
```java
class Run {
    private final Clock clock;
    private final Instant startTime;
    Run(Course c, Clock clock) {
        this.course = c; this.clock = clock;
        this.startTime = clock.instant();
    }
    Duration getElapsed() { return Duration.between(startTime, clock.instant()); }
}
```

Test with `Clock.fixed(...)` for determinism.

---

### Problem 2 — Gym Membership

**Setting.** Members have `id`, `name`, `MembershipStatus` (BRONZE / SILVER / GOLD). BRONZE = free; SILVER + GOLD = paid.

**Sample.** 5 members: John (BRONZE→SILVER promoted), Alex (BRONZE), Marie (GOLD), Joe (SILVER), June (BRONZE).
**Expected.** `totalMembers=5, totalPaid=3, conversionRate=60.0`.

**Skeleton:**
```java
enum MembershipStatus { BRONZE, SILVER, GOLD }
class Member { int memberId; String name; MembershipStatus membershipStatus; /* equals/hashCode */ }
class Membership {
    List<Member> members = new ArrayList<>();
    void addMember(Member m) { members.add(m); }
    void updateMembership(int id, MembershipStatus s) { /* find, mutate */ }
    Map<String, Object> getMembershipStatistics() { /* Part 1: fix bug */ }
}
```

#### Part 1 — Fix paid-count bug

**Buggy:**
```java
long totalPaid = members.stream()
    .filter(m -> m.membershipStatus == MembershipStatus.GOLD)
    .count();
double conversionRate = (double) totalPaid / members.size() * 100;
```

**Two bugs.**
1. Missing SILVER (SILVER is paid too).
2. Divide-by-zero if empty.

**Fix.**
```java
long totalPaid = members.stream()
    .filter(m -> m.membershipStatus == MembershipStatus.GOLD
              || m.membershipStatus == MembershipStatus.SILVER)
    .count();

int total = members.size();
double conversionRate = total == 0 ? 0.0 : (double) totalPaid / total * 100.0;
```

#### Part 2 — Workout session tracking

```java
class WorkoutSession {
    int memberId; Instant startTime; int durationMinutes;
    public WorkoutSession(int id, Instant start, int mins) {
        this.memberId = id; this.startTime = start; this.durationMinutes = mins;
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

**Senior signal:** use `computeIfAbsent`, return `List.of()` on missing.

#### Part 3 — Average session minutes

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

**Discussion points if asked.**
- Empty case: `0.0` or `Optional<Double>` — both defensible.
- Thread safety: `ConcurrentHashMap` + `CopyOnWriteArrayList` if concurrent.
- Whether `recordWorkout` should validate member existence (not required by contract).

---

### Problem 3 — Highway Toll Log

**Setting.** Log lines: `timestamp plate location+direction boothType` (booth ∈ {ENTRY, MAINROAD, EXIT}).
**Complete journey per plate:** ENTRY → 0+ MAINROAD → EXIT.

**Sample.**
```
90750.191 JOX304 250E ENTRY
91081.684 JOX304 260E MAINROAD
91082.101 THX138 110E ENTRY
91483.251 JOX304 270E MAINROAD
91873.920 THX138 120E MAINROAD
91874.493 JOX304 280E EXIT       ← JOX journey 1 complete
91982.102 THX138 290E EXIT       ← THX journey 1 complete
92301.302 THX138 300E ENTRY
92371.302 THX138 310E EXIT       ← THX journey 2 complete
```
**Expected.** Total 3 complete journeys. JOX304→1, THX138→2.

#### Part 1 — LogEntry parser (read + explain)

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
        if (dir == 'E') this.direction = "EAST";
        else if (dir == 'W') this.direction = "WEST";
        else throw new IllegalArgumentException("Bad direction: " + dir);
        this.boothType = tok[3];
    }
}
```

**Explain aloud.** Splits on space. Timestamp/plate/loc+dir/booth. Loc+dir packed as `NNND` — last char is direction, rest is decimal. Failure modes: `ArrayIndexOutOfBoundsException` (too few tokens), `NumberFormatException` (bad location), `IllegalArgumentException` (bad direction).

#### Part 2 — Implement `countJourneys`

**Approach.** Per-plate state machine.

```java
class LogFile {
    List<LogEntry> entries = new ArrayList<>();
    public void addEntry(LogEntry e) { entries.add(e); }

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
}
```

**Explain the DFA:**
| prev | event | new | count? |
|:-:|:-:|:-:|:-:|
| null | ENTRY | ENTRY | no |
| ENTRY | MAINROAD | MAINROAD | no |
| MAINROAD | MAINROAD | MAINROAD | no |
| ENTRY | EXIT | null | **yes** |
| MAINROAD | EXIT | null | **yes** |
| null | MAINROAD/EXIT | null | no |

**Test.** `assert logFile.countJourneys() == 3;`

#### Part 3 — Likely follow-ups (have sketches ready)

**`Map<String, Integer> countJourneysByPlate()`** — same state machine, per-plate counter via `counts.merge(plate, 1, Integer::sum)`.

**`double averageJourneyDuration()`** — remember ENTRY timestamp per plate; on EXIT, sum `(exit.ts - entry.ts)`, divide by count.

**`String longestJourneyPlate()`** — track max + plate as you go.

**`List<String> validate()`** — detect orphan EXIT, back-to-back ENTRY, direction changes mid-journey.

**`Consumer<LogEntry> streamingCount(int[] counterRef)`** — return a `Consumer` that closes over state, updates a shared counter. Enables lazy processing without materializing the log.

---

## Tier 2 — Community-reported (paste Gemini output here)

<!-- GEMINI_MERGE_MARKER: paste additional Phase 4 multi-part problems here. Common ones I expect:
- Stock trading system (Buy/Sell/HoldingPeriod)
- Parking lot design
- LRU cache
- Order matching engine (Citi-flavored)
- Rate limiter
- Banking transaction ledger

Each entry:
### Problem N — Title
Setting / Skeleton / Part 1 bug + fix / Part 2 extension / Part 3 follow-ups.

I will re-rank into Tier 1 if any prove high-frequency at Citi. -->

---

## §Cheat Sheet — Rapid-fire (memorize these one-liners)

**Obstacle Course:**
- `personalBest` bug: missing `.filter(r -> r.complete)`.
- `bestOfBests`: nested loop, per-index min across runs, sum.
- `chanceOfPersonalBest`: precompute `int[]` pool, `ThreadLocalRandom`, 10 000 trials, `simTime <= pb`, ±0.02 tolerance.
- Optimize: precompute pool, primitive arrays, `ThreadLocalRandom`, short-circuit, parallelise, exact enumeration when combinatorics small.
- Live time: inject `Clock`, `Duration.between(startTime, clock.instant())`.

**Gym Membership:**
- Paid-count bug: missing SILVER + divide-by-zero on empty membership.
- Workout tracking: `Map<Integer, List<WorkoutSession>>` + `computeIfAbsent`.
- Average: `IntStream.average().orElse(0.0)`.
- Thread-safe: `ConcurrentHashMap` + `CopyOnWriteArrayList`.

**Toll Log:**
- `countJourneys`: per-plate state machine. States `{ENTRY, MAINROAD}`. Accept on `EXIT`. Remove state after count.
- Per-plate counts: `counts.merge(plate, 1, Integer::sum)`.
- Avg duration: remember ENTRY timestamp per plate; delta on EXIT.
- Streaming variant: `Consumer<LogEntry>` closing over state.

---

## Big-O to voice unprompted (senior signal)

| Stat | Time | Space |
|------|:----:|:-----:|
| `personalBest` | O(n) runs | O(1) |
| `bestOfBests` | O(n·m) runs × obstacles | O(1) |
| `chanceOfPersonalBest` | O(T·(m-done)) trials × remaining | O(n·m) pool |
| `countJourneys` | O(E) entries | O(P) plates |
| `getAverageSessionMinutes` | O(S) sessions | O(1) |

---

## What to say when stuck (verbatim, save these)

- *"Let me re-read the failing test data — that's usually the hint."*
- *"Let me trace through one iteration and print intermediate state."*
- *"Just to confirm, when you say X, does that mean Y?"* (buys 90 sec while subconscious pattern-matches)
- *"I have about 10 minutes left, so let me describe the approach for Part 3 rather than write incomplete code."*
- *"I was wrong on that — the correct thing is Z. Let me re-verify."* (recovery is graded)

---

[← 02 Phase 2 Debug](./02_phase2_debug.md) · [→ 04 Extras (Stock Price + adjacent)](./04_extras.md)
