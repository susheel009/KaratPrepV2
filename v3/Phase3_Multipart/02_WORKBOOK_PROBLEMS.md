# 02 — Workbook Problems (3 from v2 doc)

> Three Phase 4-style multi-part problems from the v2 Citi Karat workbook. Structurally similar to your Stock Price ladder — practice these to build fluency across the pattern.

---

## Problem 1 — Obstacle Course (RunCollection)

### Setup
Racer runs an obstacle course of N obstacles. `Run` records time per obstacle. `RunCollection` aggregates.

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
    int getRunTime() {
        return obstacleTimes.stream().mapToInt(Integer::intValue).sum();
    }
}

class RunCollection {
    Course course;
    List<Run> runs = new ArrayList<>();
    RunCollection(Course c) { course = c; }
    int getNumRuns() { return runs.size(); }
    void addRun(Run r) {
        if (!r.course.equals(course))
            throw new IllegalArgumentException();
        runs.add(r);
    }
    int personalBest()      { /* Part 1: buggy */ }
    int bestOfBests()       { /* Part 2 */ }
    double chanceOfPersonalBest(Run inProgress) { /* Part 3 */ }
}
```

### Sample data
```
Run 1: [3,4,5,6]  → 18, complete
Run 2: [4,4,4,5]  → 17, complete (PB)
Run 3: [4,5,4,6]  → 19, complete
Run 4: [5,5,3]    → 13, INCOMPLETE
```

### Part 1 — Fix `personalBest`

**Buggy starter:**
```java
public int personalBest() {
    return runs.stream()
        .mapToInt(Run::getRunTime)
        .min()
        .orElse(Integer.MAX_VALUE);
}
```

**Failing test.** Expected 17; got 13. Incomplete Run 4 (13s) leaks in.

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

### Part 2 — `bestOfBests`

**Contract.** For each obstacle index, min time across ALL runs (including incomplete that reached that index). Sum.

**Sample.** Per-index min: 3, 4, 3, 5 → 15.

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

### Part 3 — `chanceOfPersonalBest` (Monte-Carlo)

**Contract.** 10 000 trials. Precompute per-obstacle pool of observed times. Return fraction with `simTime ≤ pb`. Tolerance ±0.02.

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

**Key checklist:** pool built ONCE, `int[]` not `List<Integer>`, `ThreadLocalRandom`, inclusive `<= pb`, start inner at `done`.

### Follow-up — optimization
1. Precompute pool ✅
2. Primitive `int[]` ✅
3. `ThreadLocalRandom` ✅
4. Short-circuit inner loop if `simTime > pb`.
5. `parallelStream` across trials.
6. Exact enumeration if remaining combination space small.

### Follow-up — live time via `Clock` injection
```java
class Run {
    private final Clock clock;
    private final Instant startTime;
    Run(Course c, Clock clock) { ... this.startTime = clock.instant(); }
    Duration getElapsed() { return Duration.between(startTime, clock.instant()); }
}
```

Test with `Clock.fixed(...)` for determinism.

---

## Problem 2 — Gym Membership

### Setup
Members have id, name, MembershipStatus (BRONZE / SILVER / GOLD). BRONZE = free; SILVER + GOLD = paid.

**Sample.** 5 members. 1 GOLD, 2 SILVER, 2 BRONZE. Expected: `totalMembers=5, totalPaid=3, conversionRate=60.0`.

```java
enum MembershipStatus { BRONZE, SILVER, GOLD }
class Member {
    int memberId;
    String name;
    MembershipStatus membershipStatus;
    // equals + hashCode on (memberId, name, status)
}
class Membership {
    List<Member> members = new ArrayList<>();
    void addMember(Member m) { members.add(m); }
    void updateMembership(int id, MembershipStatus s) { /* find and mutate */ }
    Map<String, Object> getMembershipStatistics() { /* Part 1: buggy */ }
}
```

### Part 1 — Fix paid-count

**Buggy:**
```java
long totalPaid = members.stream()
    .filter(m -> m.membershipStatus == MembershipStatus.GOLD)
    .count();
double conversionRate = (double) totalPaid / members.size() * 100;
```

**Two bugs.** (1) Missing SILVER. (2) Divide by zero if empty.

**Fix.**
```java
long totalPaid = members.stream()
    .filter(m -> m.membershipStatus == MembershipStatus.GOLD
              || m.membershipStatus == MembershipStatus.SILVER)
    .count();
int total = members.size();
double conversionRate = total == 0 ? 0.0 : (double) totalPaid / total * 100.0;
```

### Part 2 — Workout tracking

```java
class WorkoutSession {
    int memberId; Instant startTime; int durationMinutes;
    // constructor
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

Senior signal: `computeIfAbsent`, return `List.of()` on missing.

### Part 3 — Average session minutes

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

Discussion points: empty case, thread safety (`ConcurrentHashMap` + `CopyOnWriteArrayList`), `Optional<Double>` vs 0.0.

---

## Problem 3 — Highway Toll Log

### Setup
Log lines: `timestamp plate location+direction boothType`. Booth is ENTRY / MAINROAD / EXIT. A complete journey per plate = ENTRY → 0+ MAINROAD → EXIT.

**Sample log:**
```
90750.191 JOX304 250E ENTRY
91081.684 JOX304 260E MAINROAD
91082.101 THX138 110E ENTRY
91483.251 JOX304 270E MAINROAD
91873.920 THX138 120E MAINROAD
91874.493 JOX304 280E EXIT       ← JOX complete
91982.102 THX138 290E EXIT       ← THX complete
92301.302 THX138 300E ENTRY
92371.302 THX138 310E EXIT       ← THX complete #2
// Expected total = 3
```

### Part 1 — Understand LogEntry parser

```java
class LogEntry {
    double timestamp;
    String licensePlate;
    String boothType;
    int location;
    String direction;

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

**Voice aloud:** splits on space; timestamp/plate/loc+dir/booth; loc+dir = "NNND" with last char direction. Failure modes: `ArrayIndexOutOfBoundsException`, `NumberFormatException`, `IllegalArgumentException`.

### Part 2 — Implement `countJourneys` (state machine per plate)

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

**Voice the DFA transition table:**
| prev | event | new | count? |
|:-:|:-:|:-:|:-:|
| null | ENTRY | ENTRY | no |
| ENTRY / MAINROAD | MAINROAD | MAINROAD | no |
| ENTRY / MAINROAD | EXIT | null | **yes** |
| null | MAINROAD / EXIT | null (orphan) | no |

### Part 3 — Likely follow-ups

**`Map<String, Integer> countJourneysByPlate()`** — per-plate counter with `counts.merge(plate, 1, Integer::sum)`.

**`double averageJourneyDuration()`** — remember ENTRY ts per plate; on EXIT, sum `(exit.ts - entry.ts)` / count.

**`String longestJourneyPlate()`** — track max duration + plate.

**`List<String> validate()`** — detect orphan EXIT, ENTRY-during-ENTRY, direction change mid-journey.

**`Consumer<LogEntry> streamingCount(int[] counterRef)`** — return a `Consumer` closing over the state map, updates a counter reference. Enables lazy stream processing.

---

[← 01_STOCK_PRICE_LADDER](./01_STOCK_PRICE_LADDER.md) · [→ 03_MOST_ASKED_GEMINI.md](./03_MOST_ASKED_GEMINI.md)
