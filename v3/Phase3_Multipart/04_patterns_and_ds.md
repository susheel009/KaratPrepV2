# 04 — Patterns and Data Structures for Phase 3

> Reference file. The 4 dominant Karat multi-part patterns + the data structures they use. Gemini + WebSearch confirm HashMap/frequency counting is ~40%+ of Karat coding phase.

---

## Pattern 1 — String parsing + HashMap aggregation (MOST FREQUENT)

**Signature.** Input is a list of strings. Output is a `Map` of counts or sums.

**Examples in this repo:**
- Domain Click Aggregator (Gemini #4).
- Subdomain Visit Count (LC 811, Karat-tagged).
- Trade Log Parsing (Gemini financial #10).

### Standard shape
```java
public Map<String, Integer> aggregate(List<String> lines) {
    Map<String, Integer> result = new HashMap<>();
    for (String line : lines) {
        String[] parts = line.split(SEPARATOR);
        String key = parts[keyIndex];
        int value = Integer.parseInt(parts[valueIndex]);
        result.merge(key, value, Integer::sum);
    }
    return result;
}
```

### Key methods to memorize
- `map.merge(key, value, BiFunction)` — insert or apply function.
- `map.compute(key, BiFunction)` — apply function to existing (or null).
- `map.computeIfAbsent(key, keyFn)` — insert if missing, return computed.
- `map.getOrDefault(key, default)` — read with default (does NOT insert).

### Trap
`.split(".")` is regex — `.` matches any char. Escape: `.split("\\.")`.

Also: `.split(",")` drops trailing empty strings by default. Use `.split(",", -1)` to keep them.

---

## Pattern 2 — Per-key state machine

**Signature.** Stream of events, each keyed by an entity. Transition state per entity. Count / detect on accepting transition.

**Examples:**
- Highway Toll Log (workbook Q3).
- Badge Access Tracking (Gemini #3).

### Standard shape
```java
public int count(List<Event> events) {
    Map<String, State> state = new HashMap<>();
    int accepts = 0;
    for (Event e : events) {
        State prev = state.get(e.key);
        switch (e.type) {
            case START:
                state.put(e.key, State.STARTED);
                break;
            case MIDDLE:
                if (prev == State.STARTED || prev == State.MIDDLE)
                    state.put(e.key, State.MIDDLE);
                break;
            case END:
                if (prev == State.STARTED || prev == State.MIDDLE) {
                    accepts++;
                    state.remove(e.key);
                }
                break;
        }
    }
    return accepts;
}
```

### Voice the DFA transition table aloud
Always draw / voice this table before writing code:
| prev | event | new state | count? |
|------|-------|-----------|:------:|
| null | START | STARTED | no |
| STARTED | MIDDLE | MIDDLE | no |
| MIDDLE | MIDDLE | MIDDLE | no |
| STARTED / MIDDLE | END | null (removed) | **yes** |
| null | MIDDLE / END | null | no (orphan) |

Removing state on `END` is critical — otherwise subsequent `START` for the same key can misbehave.

---

## Pattern 3 — Sliding window

**Signature.** Given a stream/array, find something about contiguous subarrays / subranges. Fixed or variable window.

**Examples:**
- Max subarray sum of size k.
- Longest substring without repeating chars.
- Badge Access "3 badge-ins within 60 min" (Gemini #3 Part 2).
- Real-time moving average (Gemini financial #4).

### Fixed window (size k)
```java
public int maxSumWindow(int[] arr, int k) {
    int sum = 0;
    for (int i = 0; i < k; i++) sum += arr[i];
    int best = sum;
    for (int i = k; i < arr.length; i++) {
        sum += arr[i] - arr[i - k];   // slide by one
        best = Math.max(best, sum);
    }
    return best;
}
```

### Variable window (constraint-driven)
```java
public int longestUnique(String s) {
    Set<Character> window = new HashSet<>();
    int left = 0, best = 0;
    for (int right = 0; right < s.length(); right++) {
        char c = s.charAt(right);
        while (window.contains(c)) {
            window.remove(s.charAt(left));
            left++;
        }
        window.add(c);
        best = Math.max(best, right - left + 1);
    }
    return best;
}
```

### Voice the invariant
Before writing code: *"The window `[left, right]` maintains invariant X. Right expands. Left contracts when invariant is violated."*

---

## Pattern 4 — 2D matrix / grid traversal

**Signature.** Input is `int[][]` or `char[][]`. Search / count / mark connected regions.

**Examples per Gemini top-5 discussion:**
- Bounding box of 0-regions.
- Sudoku verify.
- Number of islands (LC 200).
- Flood fill.

### Row/column scan
```java
for (int r = 0; r < grid.length; r++)
    for (int c = 0; c < grid[0].length; c++)
        // process grid[r][c]
```

### BFS from cell (for connected components)
```java
int[][] dirs = {{0,1},{0,-1},{1,0},{-1,0}};
boolean[][] seen = new boolean[R][C];

Queue<int[]> q = new ArrayDeque<>();
q.offer(new int[]{r0, c0});
seen[r0][c0] = true;
while (!q.isEmpty()) {
    int[] cell = q.poll();
    for (int[] d : dirs) {
        int nr = cell[0] + d[0], nc = cell[1] + d[1];
        if (nr>=0 && nr<R && nc>=0 && nc<C && !seen[nr][nc] && grid[nr][nc] == TARGET) {
            seen[nr][nc] = true;
            q.offer(new int[]{nr, nc});
        }
    }
}
```

### Block-coordinate math (Sudoku)
```java
int block = (row / 3) * 3 + (col / 3);
// or:
int blockRow = row / 3;
int blockCol = col / 3;
```

---

## Data structures cheat sheet (by use case)

| Need | Structure | Why |
|------|-----------|-----|
| O(1) get/put | `HashMap` | Bucket-array + hash |
| Sorted iteration | `TreeMap` | Red-black tree |
| Insertion-order | `LinkedHashMap` | HashMap + linked list |
| LRU cache | `LinkedHashMap(cap, 0.75, true)` + override `removeEldestEntry` | Access-order + eviction |
| Unique values | `HashSet` | HashMap w/ dummy |
| Sorted unique | `TreeSet` | TreeMap w/ dummy |
| Queue | `ArrayDeque` (single-thread) or `LinkedBlockingQueue` (multi) | Doubly-linked or ring buffer |
| Stack | `ArrayDeque` (`push/pop`) | Fast, not synced (unlike legacy `Stack`) |
| Priority queue (min) | `PriorityQueue<>()` | Binary heap |
| Priority queue (max) | `new PriorityQueue<>(Comparator.reverseOrder())` | Same, flipped |
| K-largest | `PriorityQueue` of size k | Min-heap, evict on overflow |
| Concurrent map | `ConcurrentHashMap` | Segment locks |
| Concurrent list (read-heavy) | `CopyOnWriteArrayList` | Copy-on-write |
| Two-pointer / window | `int left, int right` + a `Set`/`Map` | Sliding window |
| State machine | `Map<Key, State>` | Per-entity state |
| Grouping | `Collectors.groupingBy(fn)` | Returns `Map<K, List<T>>` |
| Frequency count | `Collectors.groupingBy(fn, Collectors.counting())` | Returns `Map<K, Long>` |

---

## Common one-line idioms

```java
// Frequency count
Map<T, Long> freq = list.stream().collect(Collectors.groupingBy(x -> x, Collectors.counting()));

// Group by field
Map<String, List<Trade>> byTicker = trades.stream()
    .collect(Collectors.groupingBy(Trade::getSymbol));

// Sum per group
Map<String, Integer> totals = trades.stream()
    .collect(Collectors.groupingBy(Trade::getSymbol, Collectors.summingInt(Trade::getVolume)));

// Top N by field
List<Trade> topN = trades.stream()
    .sorted(Comparator.comparingInt(Trade::getVolume).reversed())
    .limit(N)
    .toList();

// Merge / accumulate into map
map.merge(key, 1, Integer::sum);
map.merge(key, value, (a, b) -> a + b);

// Grouped list with computeIfAbsent
map.computeIfAbsent(key, k -> new ArrayList<>()).add(item);

// Filter then collect
List<T> keep = list.stream().filter(pred).toList();

// Extract distinct
List<T> distinct = list.stream().distinct().toList();

// First match
Optional<T> first = list.stream().filter(pred).findFirst();

// Any / all match
boolean any = list.stream().anyMatch(pred);
boolean all = list.stream().allMatch(pred);

// Reduce to single value
int sum = list.stream().mapToInt(x -> x).sum();
int max = list.stream().mapToInt(x -> x).max().orElse(Integer.MIN_VALUE);

// Convert
Set<T> set = new HashSet<>(list);
int[] arr = list.stream().mapToInt(Integer::intValue).toArray();
```

---

## Debug patterns while writing a ladder problem

When your code compiles but the test fails:

1. **Add a print at the start of the buggy method.** *"I'm entering personalBest with N=... runs"*.
2. **Print the intermediate state.** *"After filter, N=... runs remaining"*.
3. **Print the failing test's expected + actual.**
4. **Trace ONE iteration by hand.** Voice it aloud.
5. **Ask a clarifying question** if the contract is ambiguous. Never sit silent.

---

## Complexity — voice these unprompted (senior signal)

When you finish a method, say the big-O aloud:

- *"This is O(n) — one pass over the list."*
- *"This is O(n log n) — dominated by the sort."*
- *"This is O(n · m) — n runs times m obstacles."*
- *"This is O(T · k) — T trials times k remaining obstacles for the Monte-Carlo."*
- *"Space is O(1) additional, since we mutate in place."*

---

## When you don't know how to start

Fallback sequence:

1. **Read the test data twice.** It tells you the contract.
2. **Draw the input on paper (mentally).** What does "correct" look like for the first few elements?
3. **Solve for size 1, then size 2, then size N.** Generalize the pattern.
4. **Ask about constraints.** "Is n up to 10^3 or 10^6?" → hints at target complexity.
5. **State the naïve O(n²) solution first.** Get it working. Then optimize.

Never stall silently — talk through even a wrong guess. That's graded.

---

[← 03_MOST_ASKED_GEMINI](./03_MOST_ASKED_GEMINI.md) · [→ 05_sample_problems.md](./05_sample_problems.md)
