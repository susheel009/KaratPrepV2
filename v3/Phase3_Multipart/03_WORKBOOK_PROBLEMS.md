# 03 — Workbook Problems — STATEMENTS

> Read this file. Try each problem mentally. When you get stuck, jump to the matching solution in **[`03_WORKBOOK_SOLUTIONS.md`](./03_WORKBOOK_SOLUTIONS.md)** (open on your second screen for side-by-side).
>
> **For actual IDE practice:** the same problems are in runnable Java files under **[`./java/`](./java/)** — `ObstacleCourse.java`, `GymMembership.java`, `TollLog.java`. Copy into IntelliJ Scratch or a new project and run.

---

## Problem 1 — Obstacle Course

**Domain.** A racer runs an obstacle course of N obstacles. `Run` records time per obstacle. `RunCollection` aggregates statistics across runs.

### Classes

```java
class Course {
    String title;
    int obstacleCount;
    Course(String t, int n) { title = t; obstacleCount = n; }
    // equals + hashCode on (title, obstacleCount)
}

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

    // Part 1 has a bug — needs fixing
    int personalBest() {
        return runs.stream()
            .mapToInt(Run::getRunTime)
            .min()
            .orElse(Integer.MAX_VALUE);
    }

    // Part 2: implement
    int bestOfBests() { /* implement me */ return 0; }

    // Part 3: implement
    double chanceOfPersonalBest(Run inProgress) { /* implement me */ return 0.0; }
}
```

### Sample data

```
Run 1: [3,4,5,6]  → total 18, complete
Run 2: [4,4,4,5]  → total 17, complete  ← personal best (fastest complete run)
Run 3: [4,5,4,6]  → total 19, complete
Run 4: [5,5,3]    → total 13, INCOMPLETE (only 3 obstacles done, course has 4)
```

### Failing test (Part 1)
```java
// After adding Runs 1-4 to RunCollection
assertEquals(17, coll.personalBest());   // FAILS — gets 13
```

### Part 2 contract
`bestOfBests()`: for **each obstacle index**, find the min time across ALL runs (including incomplete ones that reached that index). Sum those per-index mins.

**Expected on sample:** per-index min = 3, 4, 3, 5 → sum = **15**.

### Part 3 contract
`chanceOfPersonalBest(Run inProgress)`: given a run in progress, return the probability (via **Monte Carlo, 10 000 trials**) that the run will finish under the current personal best. Tolerance ±0.02.

📎 **Jump to solution:** [Problem 1 solution](./03_WORKBOOK_SOLUTIONS.md#solution-1--obstacle-course)

---

## Problem 2 — Gym Membership

**Domain.** Members belong to a Membership. Each has a status: BRONZE (free), SILVER (paid), or GOLD (paid). Statistics are computed on the membership base.

### Classes

```java
enum MembershipStatus { BRONZE, SILVER, GOLD }

class Member {
    int memberId;
    String name;
    MembershipStatus membershipStatus;
    // equals + hashCode on (memberId, name, membershipStatus)
}

class Membership {
    List<Member> members = new ArrayList<>();

    void addMember(Member m) { members.add(m); }

    void updateMembership(int id, MembershipStatus s) {
        // find member by id, mutate its status
    }

    // Part 1 has a bug — needs fixing
    Map<String, Object> getMembershipStatistics() {
        Map<String, Object> stats = new HashMap<>();
        long totalPaid = members.stream()
            .filter(m -> m.membershipStatus == MembershipStatus.GOLD)
            .count();
        double conversionRate = (double) totalPaid / members.size() * 100;
        stats.put("totalMembers", members.size());
        stats.put("totalPaid", totalPaid);
        stats.put("conversionRate", conversionRate);
        return stats;
    }
}
```

### Sample data & failing test (Part 1)

```
Members: 1 GOLD, 2 SILVER, 2 BRONZE  (5 total)
Expected: totalMembers=5, totalPaid=3, conversionRate=60.0
Actual (buggy): totalMembers=5, totalPaid=1, conversionRate=20.0
```

### Part 2 contract
Add workout-session tracking. Design a `WorkoutSession` value class and add methods on `Membership` to `recordWorkout(session)` and `getMemberSessions(memberId)`.

### Part 3 contract
Add `double getAverageSessionMinutes(int memberId)` returning the average duration of that member's sessions, or 0.0 if none.

📎 **Jump to solution:** [Problem 2 solution](./03_WORKBOOK_SOLUTIONS.md#solution-2--gym-membership)

---

## Problem 3 — Highway Toll Log

**Domain.** Vehicles cross toll booths on a highway. Each log line records a booth crossing. A "complete journey" per license plate is: ENTRY → 0+ MAINROAD crossings → EXIT.

### Log format

```
timestamp  plate  location+direction  boothType
```

- `timestamp`: double (epoch-seconds with fractional).
- `plate`: string (e.g. `JOX304`).
- `location+direction`: number followed by direction char (e.g. `250E` = location 250, direction EAST). Char can be `E` or `W`.
- `boothType`: `ENTRY` | `MAINROAD` | `EXIT`.

### Sample log

```
90750.191 JOX304 250E ENTRY
91081.684 JOX304 260E MAINROAD
91082.101 THX138 110E ENTRY
91483.251 JOX304 270E MAINROAD
91873.920 THX138 120E MAINROAD
91874.493 JOX304 280E EXIT       ← JOX304 completes journey #1
91982.102 THX138 290E EXIT       ← THX138 completes journey #2
92301.302 THX138 300E ENTRY
92371.302 THX138 310E EXIT       ← THX138 completes journey #3
```

**Expected `countJourneys()` on this log: `3`.**

### Skeleton

```java
class LogEntry {
    double timestamp;
    String licensePlate;
    String boothType;
    int location;
    String direction;

    // Part 1: understand this constructor (parses a log line)
    public LogEntry(String logLine) { /* provided — see solution */ }
}

class LogFile {
    List<LogEntry> entries = new ArrayList<>();
    public void addEntry(LogEntry e) { entries.add(e); }

    // Part 2: implement
    public int countJourneys() { /* implement me */ return 0; }
}
```

### Part 1 contract
Read the provided `LogEntry(String)` constructor. Explain aloud how it parses. List possible failure modes.

### Part 2 contract
Implement `countJourneys()` — count valid complete journeys across ALL plates. Ignore orphan EXITs (EXIT with no prior ENTRY).

### Part 3 contract (likely follow-ups)
Add:
- `Map<String, Integer> countJourneysByPlate()`
- `double averageJourneyDuration()`
- `String longestJourneyPlate()`
- Streaming version: return a `Consumer<LogEntry>` you can feed events into.

📎 **Jump to solution:** [Problem 3 solution](./03_WORKBOOK_SOLUTIONS.md#solution-3--highway-toll-log)

---

## 🛑 Before scrolling to solutions — try to voice each aloud

- Problem 1: *"personalBest bug is __. bestOfBests is a nested loop where outer is __ and inner is __. Monte Carlo pool contains __ per __."*
- Problem 2: *"Paid-count bug is missing __. Session tracking uses `Map<__, List<__>>` initialized via `computeIfAbsent`."*
- Problem 3: *"Plate goes through states __. On EXIT with valid prev, count and CRITICALLY `state.__(plate)` to reset."*

If you can voice all confidently → you're ready to skip solutions and move to mocks. If not → open the solutions file on your second monitor.

---

[← 02_STOCK_PRICE_LADDER](./02_STOCK_PRICE_LADDER.md) · [→ 03_WORKBOOK_SOLUTIONS.md](./03_WORKBOOK_SOLUTIONS.md) · [Java files ↗](./java/)
