# Phase 3 — Multipart Solutions

[← Question bank](./02_question_bank.md) · [Patterns & DS](./01_patterns_and_ds.md) · [Cheat sheet](./04_cheat_sheet.md)

> Open this alongside the bank. For the 🔴 headline problems the **full runnable answer** is in [`java/solutions/`](./java/solutions) — this file gives the reasoning, traps, and complexity you should *voice*.

---

# 🔴 Past Interview

## Stock Price ladder
📎 [Statement](./02_question_bank.md#1--stock-price-ladder) · **Full code:** [`java/solutions/StockPriceLadder.java`](./java/solutions/StockPriceLadder.java)

**Recognize the shape:** Entity (`Stock`) → Data-carrier (`StockPrice`) → Container/Aggregator (`StockPriceList`). The bug is almost always in the aggregator's constructor or a stat method — never in the entities.

### Part 1 — the constructor bug
The constructor stores `this.stock = stockPrice.stock;` but **never adds `stockPrice` to `priceList`**. So `getMaxPrice()` streams an empty list → `.max()` is an empty `OptionalInt` → `.getAsInt()` throws `NoSuchElementException`.
```java
StockPriceList(StockPrice stockPrice) {
    this.stock = stockPrice.stock;
    this.priceList.add(stockPrice);   // ← the one-line fix
}
```
Do **not** modify the test; do **not** rewrite `getMaxPrice()`. Voice the exception class by name.

### Part 2 — `getPriceChange()` (the ordering trap)
Entries are not insertion-ordered, so `get(0)`/`get(size-1)` are wrong. Find earliest/latest **by timestamp**:
```java
int getPriceChange() {
    StockPrice earliest = priceList.stream().min(Comparator.comparingLong(p -> p.timestamp)).get();
    StockPrice latest   = priceList.stream().max(Comparator.comparingLong(p -> p.timestamp)).get();
    return latest.price - earliest.price;
}
```
Senior alternative: one pass tracking min/max timestamp → O(n) time, O(1) space. Voice the trap *before* coding.

### Part 3 — `Portfolio.getBiggestGainer()` (reuse, don't duplicate)
```java
String getBiggestGainer() {
    return holdings.entrySet().stream()
        .max(Comparator.comparingInt(e -> e.getValue().getPriceChange()))  // reuse Part 2
        .get().getKey();
}
```
The senior signal here is **reusing `getPriceChange()`** instead of re-deriving it. Complexity: O(N·m) — N stocks × cost of each `getPriceChange`.

### Part 4 — `getMaxDrawdown()` (chronological running-max)
Naive `max − min` is wrong (min may precede max). Sort by timestamp, then one pass tracking the running max:
```java
int getMaxDrawdown() {
    List<StockPrice> sorted = priceList.stream()
        .sorted(Comparator.comparingLong(p -> p.timestamp)).collect(Collectors.toList());
    int runningMax = Integer.MIN_VALUE, maxDrawdown = 0;
    for (StockPrice p : sorted) {
        runningMax = Math.max(runningMax, p.price);
        maxDrawdown = Math.max(maxDrawdown, runningMax - p.price);
    }
    return maxDrawdown;
}
```
Trace `100,150,90,200,120,60` → drawdowns `0,0,60,0,80,140` → **140**. Complexity O(n log n) (sort dominates).

### Part 5 — design / threading (talking points, usually no code)
- **Scale `getPriceChange` to 10M entries × 1000 calls/s:** cache earliest/latest on insert → query O(1); or key a `TreeMap<Long,StockPrice>` on timestamp (O(log n) `firstEntry`/`lastEntry`, and it also enables range queries via `subMap`).
- **Range queries at scale:** sorted structure + binary search → O(log n + k).
- **Thread safety:** plain `ArrayList` is not safe — concurrent `add` corrupts the array; reading while writing → `ConcurrentModificationException`. Options, ranked for a live price stream: `ConcurrentSkipListMap` (lock-free reads, fine-grained writes — preferred) > `ReentrantReadWriteLock` (read-heavy) > `synchronized` (simple, serializes) > `CopyOnWriteArrayList` (bad for frequent writes). **Give trade-offs and a ranked recommendation, not a menu.**

### Follow-ups worth a one-liner
Empty list → `.max()` empty → `NoSuchElementException` (guard with `orElse`/`orElseThrow`). Same-timestamp ties → first encountered. Make `Stock`/`StockPrice` records (Java 16+) for free `equals`/`hashCode`/immutability. Money → never `double`; `int` cents or `BigDecimal`.

---

## Music Library
📎 [Statement](./02_question_bank.md#2--music-library) · **Full code:** [`java/solutions/MusicLibrary.java`](./java/solutions/MusicLibrary.java)

### Part 1 — `getListenerStats` bug: integer division
`completionRate = completed / totalPlays` divides two `int`s → integer division truncates (2/4 = 0). Cast **before** dividing:
```java
double completionRate = totalPlays == 0 ? 0.0 : (double) completed / totalPlays;
```
`uniqueSongs` is `Set<Integer>` of song ids (includes skipped plays); `totalPlays` is the user's event count. Guard the empty user (`totalPlays == 0 → 0.0`).

### Part 2 — `findDuplicateGroups` (composite key grouping)
```java
Map<String, List<Song>> groups = new HashMap<>();
for (Song s : songs.values()) {
    String key = s.title.toLowerCase() + "|" + s.artist.toLowerCase() + "|" + s.durationSeconds;
    groups.computeIfAbsent(key, k -> new ArrayList<>()).add(s);
}
// per group with size>1: sort by songId; keep index 0; mergedIds = indices 1..n-1; then sort results by kept id
```
Key techniques: **composite lower-cased string key** for multi-field case-insensitive grouping; **sort-then-slice** gives the kept id (index 0) and an already-ascending `mergedIds` for free; start the merged loop at `i=1` (spec excludes the kept id). Complexity O(n log n).

---

## Obstacle Course
📎 [Statement](./02_question_bank.md#3--obstacle-course) · **Full code:** [`java/solutions/ObstacleCourse.java`](./java/solutions/ObstacleCourse.java)

- **Part 1 bug — missing filter.** `personalBest()` streams *all* runs, so incomplete Run4 (13) beats complete Run2 (17). Add `.filter(r -> r.complete)` before `mapToInt`.
- **Part 2 `bestOfBests`** — outer loop over obstacle indices, inner over runs; **reset `minTime = MAX_VALUE` inside the outer loop**; include a run only if it reached that index (`i < r.obstacleTimes.size()`). Sum the per-index mins. O(obstacles·runs).
- **Part 3 `chanceOfPersonalBest`** — precompute (once, outside the trial loop) an `int[]` pool of observed times per obstacle index; run 10 000 trials, each summing the elapsed base plus a random sampled time per remaining obstacle; count `simTime <= pb`. Senior signals: `ThreadLocalRandom`, primitive `int[]` (no boxing), inclusive `<=`. O(trials·remaining).

## Gym Membership
📎 [Statement](./02_question_bank.md#4--gym-membership) · **Full code:** [`java/solutions/GymMembership.java`](./java/solutions/GymMembership.java)

- **Part 1 — two bugs.** Paid count must be `GOLD || SILVER` (not GOLD only); and guard the empty base before dividing (`total == 0 ? 0.0 : …`), casting to `double` before the division. Sample → `totalPaid=3, conversionRate=60.0`.
- **Part 2** — `Map<Integer,List<WorkoutSession>>` with `computeIfAbsent(id, k -> new ArrayList<>()).add(s)`; `getMemberSessions` returns `getOrDefault(id, List.of())` — **never null**.
- **Part 3** — `mapToInt(s -> s.durationMinutes).average().orElse(0.0)`; reuse `getMemberSessions` (DRY).

## Highway Toll Log
📎 [Statement](./02_question_bank.md#5--highway-toll-log) · **Full code:** [`java/solutions/TollLog.java`](./java/solutions/TollLog.java)

- **Part 1 — the parser.** `split(" ")` → 4 tokens; `Double.parseDouble(tok[0])`, plate `tok[1]`, `tok[2]` is `NNND` (substring for location, last char for direction), `tok[3]` booth type. Failure modes: too few tokens → `ArrayIndexOutOfBoundsException`; non-numeric → `NumberFormatException`; bad direction → `IllegalArgumentException`.
- **Part 2 `countJourneys` — per-plate state machine.** `Map<String,String>` plate→last state. ENTRY sets `ENTRY`; MAINROAD advances only from ENTRY/MAINROAD; EXIT from ENTRY/MAINROAD → `journeys++` **and `state.remove(plate)`** (critical, so ENTRY-EXIT-ENTRY-EXIT for one plate counts twice). Use `"ENTRY".equals(prev)` (literal first) for null-safety. Orphan EXIT ignored. O(n) time, O(distinct plates) space.
- **Part 3** — per-plate counts (`counts.merge(plate,1,Integer::sum)`); average duration (remember ENTRY timestamp per plate, on EXIT add `exit.ts − entry.ts`); streaming `Consumer<LogEntry>` closing over the state map (use an `int[] counter` because lambdas can't reassign captured primitives).

**Cross-problem takeaways:** filter first then aggregate; reset accumulators per iteration; never return null from a getter (`List.of()` / `Optional` / throw); init map containers with `computeIfAbsent`; remove from the state map on the terminal event; voice O(n) one-pass after any two-pass solution.

---

# 🟡 Sample — community most-asked

## Credit / Debit Card Account
📎 [Statement](./02_question_bank.md#6--credit--debit-card-account)
- **Part 1 fix.** Money as `double` + `==`/`>` comparisons: use `BigDecimal` (from String) or `>=` with the right boundary. Never compare floats for equality.
- **Part 2 rolling average.**
```java
Instant cutoff = Instant.now().minus(windowDays, ChronoUnit.DAYS);
return transactions.stream()
    .filter(t -> t.accountId.equals(accountId) && t.timestamp.isAfter(cutoff))
    .mapToDouble(t -> t.amount).average().orElse(0.0);
```

## Backend API / Spring Boot service
📎 [Statement](./02_question_bank.md#7--backend-api--spring-boot-service)
- **Part 1 fix.** `float price` in a financial DTO → precision/format bug; use `BigDecimal`. Or a null `Integer` unboxed during mapping → NPE; use the primitive or null-guard.
- **Part 2.** New endpoint with `@GetMapping`, `@RequestParam` (optional params via `required=false`). Panic-sheet vocab in [`../panic_sheets/spring_panic.md`](../panic_sheets/spring_panic.md).

## Corporate Badge Access
📎 [Statement](./02_question_bank.md#8--corporate-badge-access)
- **Part 1.** Per-employee state; report those whose last state is "in" (entered without exit).
- **Part 2.** Convert `HHMM` to minutes, sort per employee, sliding window of 3: if `minutes[i+2] - minutes[i] <= 60`, that's a hit (return the first window). O(E·N log N).

## Domain / Subdomain visit counts
📎 [Statement](./02_question_bank.md#9--domain--subdomain-visit-counts)
- **Part 1.** `split(" ")`, `merge(domain, count, Integer::sum)`.
- **Part 2.** `split("\\.")` (escape!); walk segments right→left building `com`, `yahoo.com`, `mail.yahoo.com` and `merge` count into each.

## Student Course Enrollment
📎 [Statement](./02_question_bank.md#10--student-course-enrollment)
- **Part 1 fix.** Replace `getOrDefault(id, sharedEmpty).add(c)` with `computeIfAbsent(id, k -> new ArrayList<>()).add(c)` — the shared default was being mutated and nothing was written back.
- **Part 2 `getSharedCourses`.** For each student pair, intersect their course sets (`retainAll`). O(S²·C); or build a `Course → Set<studentId>` reverse index when C is small.

---

# 🟡 Sample — fresh practice

> ~60% of these are a **missing status filter**. The fixes:

**11 Trade Aggregator.** P1 add `.filter(t -> "FILLED".equals(t.status))` before summing `volume*price`. P2 `groupingBy(symbol, summingDouble(...))`. P3 sort entries by value desc, `limit(k)`.

**12 Portfolio P&L.** P1 `marketPrices.get(ticker)` NPEs on missing ticker (unboxing null) — skip / `getOrDefault` / throw a business exception. P2 filter to priced positions, divide each value by the total.

**13 Library Book Lending.** P1 add `.filter(l -> !l.returned)`. P2 `groupingBy(book, counting())` then max. P3 average `dayReturned - dayBorrowed` over returned loans.

**14 Music Streaming History.** P1 "completed" = `secondsListened >= 0.9 * song.durationSec`; add that filter. P2 nested `groupingBy(userId, groupingBy(genre, counting()))`, then max per user.

**15 Hotel Reservations.** P1 add `.filter(r -> "CONFIRMED".equals(r.status))` before the occupancy predicate. P2 revenue = `(checkOut - checkIn) * baseRate` grouped by room.

**16 Restaurant Orders.** P1 add `.filter(o -> "PAID".equals(o.status))` before `flatMap(items)`. P2 best-selling category via `groupingBy(category, counting())`.

**17 Fitness Tracker.** P1 **wrong field** — sum `repetitions`, not `durationSeconds`. P2 `averagingInt(durationSeconds)` per exercise.

**18 Bank Account Ledger.** P1 add `.filter(t -> "POSTED".equals(t.status))`. P2 spends = `amount < 0`; group by category, sum `-amount`, take max.

**19 Order Book Matcher.** P1 routing bug — BUY → bids, SELL → asks. P2 while `bids.peek().price >= asks.peek().price`, match `min(qty)` at the resting (seller's) price; poll fully-filled orders.

**20 Currency Conversion.** P1 also handle the inverse rate (`amount / r.rate`). P2 build a bidirectional graph (`to→from = 1/rate`) and BFS from source to target, multiplying along the path. O(V+E).

---

[← Question bank](./02_question_bank.md) · [Patterns & DS](./01_patterns_and_ds.md) · [Cheat sheet](./04_cheat_sheet.md)
