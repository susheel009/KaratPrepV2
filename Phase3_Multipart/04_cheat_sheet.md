# 06 — Phase 3 Cheat Sheet (Mon-morning drill)

> Cover the answer. Voice it aloud. Uncover.

---

## The 35-minute discipline (memorize)

```
0-5   Read all classes aloud
5-7   Read failing test data
7-10  Dry-run buggy method, voice the bug
10-13 Fix + add a test
13-20 Part 2 (extension)
20-35 Part 3 or discussion
```

**Golden rules:**
- Test cases are CORRECT. Fix the production code.
- Run first, read stack trace, focus on the pointed line.
- Talk out loud constantly.

---

## Stock Price ladder — one-line reminders

**Part 1 bug.** Constructor doesn't add initial `stockPrice` to `priceList`. Fix: `this.priceList.add(stockPrice);`. Symptom: `NoSuchElementException` from `.max().getAsInt()`.

**Part 2 `getMinPrice`.** `.mapToInt(p -> p.price).min().getAsInt()`.

**Part 3 `getAveragePrice`.** `(int) stream.average().getAsDouble()` — cast truncates for rounding down.

**Part 4 `getPricesInRange(start, end)`.** `.filter(p -> p.timestamp >= start && p.timestamp <= end).collect(Collectors.toList())`. Inclusive both ends.

**Part 5 `getPriceChange`.** Entries NOT chronologically ordered. Find min-ts entry and max-ts entry by `Comparator.comparingLong(p -> p.timestamp)`. Return `latest.price - earliest.price`.

---

## Workbook Q1 (Obstacle Course) — one-liners

**Part 1 `personalBest` bug.** Missing `.filter(r -> r.complete)`. Fix: add filter before `mapToInt`.

**Part 2 `bestOfBests`.** Per-index min across all runs (including incomplete that reached that index). Sum. Nested loop or `IntStream.range(0, obstacleCount).map(...)`.

**Part 3 `chanceOfPersonalBest`.** Monte-Carlo. Precompute `int[]` pool. 10 000 trials. `ThreadLocalRandom`. `simTime <= pb`. Tolerance ±0.02.

**Optimize.** Precompute pool ✅, primitive int[], `ThreadLocalRandom`, short-circuit, parallelStream, exact enumeration for small combinatorics.

**Live time.** Inject `java.time.Clock`. `Duration.between(startTime, clock.instant())`.

---

## Workbook Q2 (Gym Membership) — one-liners

**Part 1 bug.** Paid-count filters only GOLD, missing SILVER. Also divide-by-zero on empty. Fix: OR filter + `total == 0 ? 0.0 : ...`.

**Part 2 workout tracking.** `Map<Integer, List<WorkoutSession>>` + `computeIfAbsent(id, k -> new ArrayList<>()).add(s)`.

**Part 3 average.** `IntStream.average().orElse(0.0)`. Discuss `Optional<Double>` vs `0.0`, thread safety.

---

## Workbook Q3 (Toll Log) — one-liners

**Part 1.** Read parser. Voice: splits on space; timestamp/plate/loc+dir/booth; loc+dir="NNND".

**Part 2 `countJourneys`.** Per-plate state machine. `Map<String, String>` from plate → last-seen booth. On EXIT after ENTRY/MAINROAD: `journeys++; state.remove(plate)`.

**Part 3 follow-ups.**
- Per-plate counts: `counts.merge(plate, 1, Integer::sum)`.
- Avg duration: remember ENTRY ts per plate; on EXIT: sum `(exit.ts - entry.ts)`.
- Streaming: return `Consumer<LogEntry>` closing over state map.

---

## Community most-asked (top 5) — 1-line summaries

**Credit/Debit Card Account.** Bug: floating-point comparison for money. Fix: `BigDecimal`. Extension: rolling average.

**Backend API / Spring Boot.** Bug: type conversion (float → String). Extension: new REST endpoint.

**Badge Access.** State machine per employee. Part 2: sliding window of 3 badges within 60 min. Sort minutes then check `arr[i+2] - arr[i] <= 60`.

**Subdomain Visit Count.** Split on `"\\."` (escape!). For each domain, walk right-to-left building substrings. `map.merge(sub, count, Integer::sum)`.

**Student Enrollment.** Bug: shared empty default list. Fix: `computeIfAbsent`. Extension: shared courses across student pairs via set intersection.

---

## The 4 dominant patterns

**Hash aggregation (~40% of Karat).**
```java
Map<K, Integer> result = new HashMap<>();
for (Item i : items) result.merge(i.key, i.value, Integer::sum);
```

**State machine per key.**
```java
Map<String, State> state = new HashMap<>();
for (Event e : events) {
    State prev = state.get(e.key);
    switch (e.type) {
        case START: state.put(e.key, STARTED); break;
        case END:   if (prev == STARTED) { count++; state.remove(e.key); } break;
    }
}
```

**Sliding window.**
```java
int left = 0;
for (int right = 0; right < n; right++) {
    // extend window with arr[right]
    while (invariant_violated) { /* contract left */ left++; }
    // update best
}
```

**Matrix scan / BFS.**
```java
int[][] dirs = {{0,1},{0,-1},{1,0},{-1,0}};
boolean[][] seen = new boolean[R][C];
// standard BFS from a starting cell
```

---

## Java idioms to have on tips of your fingers

```java
// Group by
list.stream().collect(Collectors.groupingBy(fn));                            // Map<K, List<T>>
list.stream().collect(Collectors.groupingBy(fn, Collectors.counting()));     // Map<K, Long>
list.stream().collect(Collectors.groupingBy(fn, Collectors.summingInt(g)));  // Map<K, Integer>

// Merge / accumulate
map.merge(k, v, Integer::sum);
map.merge(k, v, (a, b) -> a + b);

// Init-if-absent + append
map.computeIfAbsent(k, key -> new ArrayList<>()).add(item);

// Filter + collect
list.stream().filter(pred).toList();

// Top N
list.stream().sorted(Comparator.comparingInt(T::field).reversed()).limit(N).toList();

// Min/max by field
list.stream().min(Comparator.comparingLong(T::field)).orElseThrow();
list.stream().max(Comparator.comparing(T::field)).orElseThrow();

// Partition (true/false)
Map<Boolean, List<T>> parts = list.stream()
    .collect(Collectors.partitioningBy(pred));

// Map<K, V> from list
Map<String, T> byKey = list.stream()
    .collect(Collectors.toMap(T::getId, t -> t));

// Frequency count
Map<T, Long> freq = list.stream()
    .collect(Collectors.groupingBy(x -> x, Collectors.counting()));
```

---

## What to say when stuck (verbatim scripts)

- *"Let me re-read the failing test data — that's the hint."*
- *"Let me trace one iteration by hand and print intermediate state."*
- *"Just to confirm, when you say X, does that mean Y?"*
- *"I have about 10 minutes left; let me describe the approach for Part 3 rather than write incomplete code."*
- *"I was wrong on that. The correct approach is Z."* (recovery is graded)

---

## Big-O to voice unprompted (senior signal)

| Method | Time | Space |
|--------|:----:|:-----:|
| Single filter + reduce | O(n) | O(1) |
| Sort + linear scan | O(n log n) | O(n) or in-place |
| Per-index min across runs | O(runs · obstacles) | O(1) |
| Monte-Carlo | O(trials · remaining) | O(runs · obstacles) for pool |
| BFS on graph | O(V + E) | O(V) for visited |
| State machine per key | O(events) | O(distinct keys) |

Voice the complexity as you finish each method. Don't wait to be asked.

---

## Interview-time behavior scored positively

- ✅ Read failing test data aloud.
- ✅ Name the bug pattern in one sentence.
- ✅ State fix in English before typing.
- ✅ Add a test after the fix.
- ✅ Voice complexity unprompted.
- ✅ Recover from wrong answers: *"I was wrong. The correct thing is X."*
- ✅ Ask targeted questions when stuck.

---

## Interview-time behavior scored negatively

- ❌ Silent debugging.
- ❌ Rewriting whole methods when you should patch.
- ❌ Editing the failing test.
- ❌ Chasing Part 3 while Parts 1/2 broken.
- ❌ Not naming exception classes.
- ❌ Guessing without stating.

---

[← Question bank](./02_question_bank.md) · [Phase README](./00_README.md)
