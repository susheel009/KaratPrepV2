# 01 — Patterns and Data Structures for Phase 3

> Reference file. The 4 dominant Karat multi-part patterns + the data structures they use.
> **How to read this:** read once end-to-end, then treat it as a lookup. Every pattern has an intuition, a worked example, the code, and traps to watch for.

---

## 🔧 HashMap methods you MUST know before Pattern 1

**Why this section exists:** Pattern 1 (the most common Karat pattern) leans on `merge`, `computeIfAbsent`, `compute`, and `getOrDefault`. If those don't feel natural, everything downstream is harder. Read this first.

### The problem all these methods solve

You have a `Map<K, V>` and you want to do one of:
- **Add to an existing entry, or create it with a starting value** (running total).
- **Group items into a list keyed by some field** (Map<String, List<X>>).
- **Read with a default if missing** (without inserting).
- **Insert only if missing** (skip if already present).

Doing this with plain `get` + `put` requires two lookups and null checks:

```java
// The old, verbose way — DO NOT do this in Karat
Integer current = counts.get(key);
if (current == null) {
    counts.put(key, 1);
} else {
    counts.put(key, current + 1);
}
```

The methods below let you do the same thing in ONE line, with ONE lookup, no null check.

---

### 1️⃣ `merge(key, value, remappingFunction)` — the workhorse for counting/summing

**Signature:**
```java
V merge(K key, V value, BiFunction<V, V, V> remappingFunction)
```

**Plain English:**
- "If the key doesn't exist yet, put `value` there and stop."
- "If the key already exists, apply `remappingFunction(oldValue, value)` and put the result."

**Mini worked example — counting word frequencies:**
```java
Map<String, Integer> counts = new HashMap<>();
List<String> words = List.of("apple", "banana", "apple", "cherry", "banana", "apple");

for (String w : words) {
    counts.merge(w, 1, Integer::sum);
    // First time  ("apple", 1): map has no "apple" → puts ("apple", 1)
    // Second time ("apple", 1): map has ("apple", 1) → Integer.sum(1, 1) = 2 → puts ("apple", 2)
    // Third time  ("apple", 1): map has ("apple", 2) → Integer.sum(2, 1) = 3 → puts ("apple", 3)
}
// Result: {apple=3, banana=2, cherry=1}
```

**When to use `merge`:** counting occurrences, summing values, min/max per key.
```java
map.merge(key, 1, Integer::sum);              // count
map.merge(key, price, Integer::sum);          // sum
map.merge(key, price, Integer::max);          // max seen per key
map.merge(key, price, Integer::min);          // min seen per key
```

**Karat cue:** *"Return a Map from key to total volume."* → `merge`.

---

### 2️⃣ `computeIfAbsent(key, mappingFunction)` — the workhorse for grouping into lists

**Signature:**
```java
V computeIfAbsent(K key, Function<K, V> mappingFunction)
```

**Plain English:**
- "If the key doesn't exist, run `mappingFunction(key)` to produce a value, put it, and return it."
- "If the key already exists, just return the existing value. Don't touch it."

**Mini worked example — grouping trades by symbol:**
```java
Map<String, List<Trade>> byTicker = new HashMap<>();

for (Trade t : trades) {
    byTicker.computeIfAbsent(t.symbol, k -> new ArrayList<>()).add(t);
    // First AAPL trade:
    //   computeIfAbsent sees no key "AAPL", runs (k -> new ArrayList<>()) → makes new list
    //   puts ("AAPL", []), returns []
    //   Then .add(t) appends to that list
    // Second AAPL trade:
    //   computeIfAbsent sees key "AAPL" already exists, returns the existing list
    //   .add(t) appends to it
}
```

**Why the lambda `k -> new ArrayList<>()`?** The function receives the *key* as input (that's what the `k ->` is), so you *could* use it to construct the value based on the key. Usually you ignore it and just make a new empty container.

**When to use `computeIfAbsent`:** grouping into lists, sets, other maps. Any time your value type is a container you want to append to.
```java
map.computeIfAbsent(key, k -> new ArrayList<>()).add(item);
map.computeIfAbsent(key, k -> new HashSet<>()).add(item);
map.computeIfAbsent(key, k -> new HashMap<>()).put(subKey, subValue);
```

**Karat cue:** *"Group X by Y."* → `computeIfAbsent`.

**Common trap:** trying to use `computeIfAbsent` for counting. Don't — use `merge` instead. `computeIfAbsent` is for containers, `merge` is for numbers.

---

### 3️⃣ `compute(key, remappingFunction)` — the flexible one you'll rarely need

**Signature:**
```java
V compute(K key, BiFunction<K, V, V> remappingFunction)
```

**Plain English:**
- "Run `remappingFunction(key, currentValue)` — currentValue is null if missing — and put the result."
- "If the result is null, REMOVE the key entirely."

**Mini worked example — "cap the count at 10":**
```java
Map<String, Integer> counts = new HashMap<>();
counts.put("apple", 8);

counts.compute("apple", (k, v) -> {
    if (v == null) return 1;
    return Math.min(v + 1, 10);
});
// Result: {apple=9}

// If we do this 3 more times: apple=10, apple=10, apple=10
```

**When to use `compute`:** when the update depends on BOTH the key and current value in a way `merge` can't express. Rare in Karat.

**Difference vs `merge`:**
- `merge` takes an EXPLICIT value plus a combine function. Cleaner when you have a fresh value.
- `compute` gives you full control including the key. More flexible, more verbose.

---

### 4️⃣ `getOrDefault(key, defaultValue)` — read with fallback, no insert

**Signature:**
```java
V getOrDefault(K key, V defaultValue)
```

**Plain English:**
- "Return the value for `key` if present, else return `defaultValue`."
- **Does NOT insert.** Map is unchanged.

**Mini worked example — reading counts safely:**
```java
Map<String, Integer> counts = Map.of("apple", 3);
int applesSeen = counts.getOrDefault("apple", 0);   // 3
int mangoesSeen = counts.getOrDefault("mango", 0);  // 0 — map unchanged, "mango" not inserted
```

**When to use:** pure reads. Especially when you want to avoid inserting a key just to read it.

**Karat cue:** *"Return the count for X, or 0 if X hasn't been seen."* → `getOrDefault`.

---

### 5️⃣ `putIfAbsent(key, value)` — insert only if missing

**Signature:**
```java
V putIfAbsent(K key, V value)
```

**Plain English:**
- "If the key isn't in the map, put it with `value`. Otherwise leave it alone."

**Mini worked example:**
```java
Map<String, String> defaults = new HashMap<>();
defaults.put("region", "US");

defaults.putIfAbsent("region", "EU");   // no change — "region" already there
defaults.putIfAbsent("locale", "en");   // inserts ("locale", "en")
```

**Difference vs `computeIfAbsent`:** `putIfAbsent` takes a pre-computed value; `computeIfAbsent` takes a function that COMPUTES the value only if needed. For expensive values (like `new ArrayList<>()`), use `computeIfAbsent` — you don't want to allocate a list you'll throw away.

---

### 🧠 One-glance table

| Method | Use for | Example |
|--------|---------|---------|
| `merge` | Sum, count, min, max per key | `map.merge(k, 1, Integer::sum)` |
| `computeIfAbsent` | Init container, group into list | `map.computeIfAbsent(k, x -> new ArrayList<>()).add(v)` |
| `compute` | Complex updates using key + old value | `map.compute(k, (kk, v) -> v == null ? 1 : v * 2)` |
| `getOrDefault` | Read with fallback, no insert | `map.getOrDefault(k, 0)` |
| `putIfAbsent` | Init default if not set | `map.putIfAbsent(k, "default")` |

**If you remember only two: `merge` (for numbers) and `computeIfAbsent` (for lists).** Those two cover ~90% of Karat problems.

---

## Pattern 1 — String parsing + HashMap aggregation (MOST FREQUENT)

**Verified via WebSearch:** HashMap / frequency-counting shows up in ~40%+ of Karat coding problems.

### Intuition (30-sec explanation)

You're given a list of strings — log lines, event records, etc. Each string encodes a "row" of structured data separated by some delimiter (space, comma, dot). Your job: extract a KEY (e.g. user ID) and a VALUE (e.g. bytes, dollars, count of 1), and roll up into a `Map<Key, Total>`.

Every problem in this pattern reduces to:
```
1. Iterate each line.
2. Split the line by the delimiter.
3. Extract key + value from specific positions.
4. Merge into the map with a sum/count/max operation.
```

### Worked example — click aggregator

**Input:** `["user1 10", "user2 5", "user1 3", "user2 20", "user1 7"]`
**Expected output:** `{user1=20, user2=25}`

**Trace:**
| Line | key | value | after `map.merge(key, value, Integer::sum)` |
|------|-----|-------|---------------------------------------------|
| `"user1 10"` | user1 | 10 | `{user1=10}` |
| `"user2 5"`  | user2 | 5  | `{user1=10, user2=5}` |
| `"user1 3"`  | user1 | 3  | `{user1=13, user2=5}` |
| `"user2 20"` | user2 | 20 | `{user1=13, user2=25}` |
| `"user1 7"`  | user1 | 7  | `{user1=20, user2=25}` |

### Standard code shape
```java
public Map<String, Integer> aggregate(List<String> lines) {
    Map<String, Integer> result = new HashMap<>();
    for (String line : lines) {
        String[] parts = line.split(" ");           // 1. split
        String key = parts[0];                       // 2. extract key
        int value = Integer.parseInt(parts[1]);      // 3. extract value
        result.merge(key, value, Integer::sum);      // 4. aggregate
    }
    return result;
}
```

### Variations you'll see

**Sum → count:** value is always 1.
```java
result.merge(key, 1, Integer::sum);
```

**Sum → max:**
```java
result.merge(key, value, Integer::max);
```

**Multi-level grouping** (group by symbol, then sum volume per symbol):
```java
Map<String, Integer> byTicker = trades.stream()
    .collect(Collectors.groupingBy(
        t -> t.symbol,
        Collectors.summingInt(t -> t.quantity)));
```

### Traps

**Trap 1: `.split(".")` is regex** — `.` matches any character. To split on a literal dot:
```java
"a.b.c".split(".");     // [] (empty — dot matches everything)
"a.b.c".split("\\.");   // ["a", "b", "c"]
```

**Trap 2: `.split(",")` drops trailing empty strings by default.**
```java
"a,b,,,".split(",");     // ["a", "b"] — trailing empties dropped
"a,b,,,".split(",", -1); // ["a", "b", "", "", ""] — kept
```

**Trap 3: `Integer.parseInt` throws `NumberFormatException` on bad input.** Wrap in try/catch only if the problem says input may be malformed.

---

## Pattern 2 — Per-key state machine

### Intuition (30-sec explanation)

You have a stream of events, each tagged with a key (user, plate, employee). Each key follows a "life cycle": START → some middle states → END. You must count how many keys complete the full cycle.

Mental model: imagine each key is a person who might be at various points in the cycle. You maintain a whiteboard mapping "who is where." When someone reaches the finish line, you increment your counter and erase them from the whiteboard.

### Worked example — toll road journeys

**Input events:**
```
"12:00 CAR1 ENTRY"
"12:05 CAR2 ENTRY"
"12:10 CAR1 MAINROAD"
"12:15 CAR1 EXIT"
"12:20 CAR2 EXIT"
"12:25 CAR3 EXIT"      // orphan — never entered
```

**Expected output:** `2` (CAR1 and CAR2 completed a journey; CAR3 is invalid)

**Trace:**
| Event | prev state | action | new state map | journeys |
|-------|------------|--------|---------------|:--------:|
| CAR1 ENTRY | null | put | `{CAR1: STARTED}` | 0 |
| CAR2 ENTRY | null | put | `{CAR1: STARTED, CAR2: STARTED}` | 0 |
| CAR1 MAINROAD | STARTED | put MIDDLE | `{CAR1: MIDDLE, CAR2: STARTED}` | 0 |
| CAR1 EXIT | MIDDLE | count++, remove | `{CAR2: STARTED}` | 1 |
| CAR2 EXIT | STARTED | count++, remove | `{}` | 2 |
| CAR3 EXIT | null | ignore (orphan) | `{}` | 2 |

### Standard code shape
```java
enum State { STARTED, MIDDLE }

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
                if (prev == State.STARTED || prev == State.MIDDLE) {
                    state.put(e.key, State.MIDDLE);
                }
                break;
            case END:
                if (prev == State.STARTED || prev == State.MIDDLE) {
                    accepts++;
                    state.remove(e.key);   // ← CRITICAL: erase from whiteboard
                }
                break;
        }
    }
    return accepts;
}
```

### The DFA transition table (VOICE THIS ALOUD before writing code)

| prev state | event | new state | count? |
|------------|-------|-----------|:------:|
| null | START | STARTED | no |
| STARTED | MIDDLE | MIDDLE | no |
| MIDDLE | MIDDLE | MIDDLE (idempotent) | no |
| STARTED / MIDDLE | END | *removed from map* | **YES** |
| null | MIDDLE | ignored (orphan) | no |
| null | END | ignored (orphan) | no |

### Traps

**Trap 1: forgetting to `state.remove(key)` on END.** If you don't remove, a subsequent START for the same key can misbehave.

**Trap 2: treating orphan events as errors.** In Karat, orphans usually get ignored. Do NOT throw. Read the spec.

**Trap 3: state defined too loosely.** Karat often adds a middle event ("MAINROAD"). If your state machine only knows START/END, you'll drop the middle events silently. Add a `MIDDLE` state.

---

## Pattern 3 — Sliding window

### Intuition (30-sec explanation)

Given an array or stream, look at a *contiguous* range at a time and compute something (max sum, unique count, etc.). Instead of re-computing from scratch every position (O(n²)), you *slide* the window one step at a time and incrementally update.

Two flavors:
- **Fixed window** (size k): window is always exactly k elements. Simple.
- **Variable window**: window grows/shrinks to satisfy an invariant. More common.

### 3a. Fixed window (size k) — worked example

**Problem:** Max sum of any 3 consecutive elements in `[2, 1, 5, 1, 3, 2]`.

**Naïve O(n·k):** for every start position i, sum arr[i..i+k-1]. Redundant.

**Sliding O(n):**
1. Compute initial sum of first k elements: 2+1+5 = 8.
2. Slide by 1: subtract the element leaving (arr[0]=2), add the element entering (arr[3]=1). New sum = 8-2+1 = 7.
3. Repeat until end of array.

**Trace:**
| Window position | Window contents | Sum | Best so far |
|-----------------|-----------------|-----|-------------|
| [0..2] | [2, 1, 5] | 8 | 8 |
| [1..3] | [1, 5, 1] | 7 | 8 |
| [2..4] | [5, 1, 3] | 9 | 9 |
| [3..5] | [1, 3, 2] | 6 | 9 |

**Answer:** 9.

### Fixed window code
```java
public int maxSumWindow(int[] arr, int k) {
    int sum = 0;
    for (int i = 0; i < k; i++) sum += arr[i];    // seed initial window
    int best = sum;

    for (int i = k; i < arr.length; i++) {
        sum += arr[i] - arr[i - k];               // slide by one: enter arr[i], leave arr[i-k]
        best = Math.max(best, sum);
    }
    return best;
}
```

### 3b. Variable window — worked example (LONGEST SUBSTRING WITHOUT REPEATING CHARS)

**Problem:** Given `"abcabcbb"`, find the longest substring with all unique characters.

**Sliding window O(n):**
- Maintain a "seen" set of characters currently in the window.
- Right pointer moves forward each iteration (expand).
- If the incoming char is already in the set, shrink from the left until it's out.
- Track the max window size seen.

**Trace on `"abcabcbb"`:**
| step | right | char | before check | action | window `[left..right]` | best |
|------|:----:|:-----:|--------------|--------|------------------------|:----:|
| 1 | 0 | a | {} | add a | `[0..0]` "a" | 1 |
| 2 | 1 | b | {a} | add b | `[0..1]` "ab" | 2 |
| 3 | 2 | c | {a,b} | add c | `[0..2]` "abc" | 3 |
| 4 | 3 | a | {a,b,c} | dup! remove arr[left=0]=a, left=1, add a | `[1..3]` "bca" | 3 |
| 5 | 4 | b | {a,b,c} | dup! remove arr[1]=b, left=2, add b | `[2..4]` "cab" | 3 |
| 6 | 5 | c | {a,b,c} | dup! remove arr[2]=c, left=3, add c | `[3..5]` "abc" | 3 |
| 7 | 6 | b | {a,b,c} | dup! remove arr[3]=a, left=4; remove arr[4]=b, left=5; add b | `[5..6]` "cb" | 3 |
| 8 | 7 | b | {b,c} | dup! remove arr[5]=c, left=6; remove arr[6]=b, left=7; add b | `[7..7]` "b" | 3 |

**Answer:** 3.

### Variable window code
```java
public int longestUnique(String s) {
    Set<Character> window = new HashSet<>();
    int left = 0, best = 0;
    for (int right = 0; right < s.length(); right++) {
        char c = s.charAt(right);
        while (window.contains(c)) {          // shrink until invariant restored
            window.remove(s.charAt(left));
            left++;
        }
        window.add(c);
        best = Math.max(best, right - left + 1);
    }
    return best;
}
```

### Voice the invariant BEFORE coding
Before writing sliding-window code, say aloud:
> *"The window `[left, right]` maintains the invariant that all characters are unique. Right expands unconditionally. Left contracts whenever the invariant is violated."*

Karat interviewers love hearing you name the invariant.

### Traps

**Trap 1: forgetting to shrink.** You add to the window but never remove — window grows unboundedly, wrong answer + O(n²).

**Trap 2: off-by-one in window size.** Window size = `right - left + 1`. Not `right - left`.

**Trap 3: shrinking when you should extend, or vice versa.** Direction of the invariant matters. "Longest unique" → invariant is "no dup"; shrink on dup, expand always.

---

## Pattern 4 — 2D matrix / grid traversal

### Intuition (30-sec explanation)

Input is a 2D array (`int[][]` or `char[][]`) representing a grid. You need to:
- Scan every cell (statistics).
- Find connected regions of matching cells (islands, flood fill).
- Verify constraints (sudoku).
- Traverse in an order (spiral, diagonal).

The two workhorses: **row/column scan** for statistics, **BFS/DFS** for connected components.

### 4a. Row/column scan — worked example

**Problem:** Count all `1`s in a binary grid.
```java
public int countOnes(int[][] grid) {
    int count = 0;
    for (int r = 0; r < grid.length; r++) {
        for (int c = 0; c < grid[0].length; c++) {
            if (grid[r][c] == 1) count++;
        }
    }
    return count;
}
```

Rows outer, cols inner. Always.

### 4b. BFS from a cell (connected components) — worked example

**Problem:** Given a grid, find the size of the connected region of `1`s containing `(r0, c0)`.

**Grid:**
```
1 1 0 0
1 0 0 1
0 0 1 1
0 1 1 0
```

Starting at `(0,0)`. Expected result: 3 (the top-left region: (0,0), (0,1), (1,0)).

**How BFS works:**
1. Start from `(0,0)`. Push to queue. Mark seen.
2. Pop `(0,0)`. Neighbors: (0,1), (1,0), (0,-1 invalid), (-1,0 invalid). Push (0,1) and (1,0). Mark both seen.
3. Pop `(0,1)`. Neighbors: (0,0) seen, (0,2) is 0, (1,1) is 0. Nothing new.
4. Pop `(1,0)`. Similar. Nothing new.
5. Queue empty. Count of visited: 3.

### BFS code
```java
static final int[][] DIRS = {{0,1},{0,-1},{1,0},{-1,0}};

public int regionSize(int[][] grid, int r0, int c0) {
    int R = grid.length, C = grid[0].length;
    boolean[][] seen = new boolean[R][C];

    Queue<int[]> q = new ArrayDeque<>();
    q.offer(new int[]{r0, c0});
    seen[r0][c0] = true;
    int size = 0;

    while (!q.isEmpty()) {
        int[] cell = q.poll();
        size++;
        for (int[] d : DIRS) {
            int nr = cell[0] + d[0], nc = cell[1] + d[1];
            if (nr >= 0 && nr < R && nc >= 0 && nc < C
                    && !seen[nr][nc]
                    && grid[nr][nc] == 1) {
                seen[nr][nc] = true;
                q.offer(new int[]{nr, nc});
            }
        }
    }
    return size;
}
```

**Voice this checklist aloud when writing BFS:**
- ✅ Bounds check (nr, nc in range).
- ✅ Seen check (mark BEFORE pushing to avoid duplicates in the queue).
- ✅ Predicate check (matches target value).

### 4c. Block-coordinate math (Sudoku, chess)

For 3×3 blocks in a 9×9 grid:
```java
int blockIndex = (row / 3) * 3 + (col / 3);  // 0..8
int blockRow = row / 3;                       // 0..2
int blockCol = col / 3;                       // 0..2
```

### Traps

**Trap 1: `int[][] grid` with `grid[r][c]` — the FIRST index is the ROW.** Not the column.

**Trap 2: forgetting `grid[0].length` for the column count** — `grid.length` is the row count.

**Trap 3: not marking `seen` BEFORE queuing.** If you mark after pop, you can queue the same cell many times → exponential blow-up.

---

## Data structures cheat sheet (by use case, with WHY)

| Need | Structure | Why |
|------|-----------|-----|
| O(1) get/put by key | `HashMap` | Hash → bucket array |
| Sorted iteration by key | `TreeMap` | Red-black tree; O(log n) ops but ordered traversal |
| Insertion-order iteration | `LinkedHashMap` | HashMap + doubly-linked list threading through entries |
| LRU cache | `LinkedHashMap(cap, 0.75f, true)` + override `removeEldestEntry` | Access-order linkage + auto-eviction |
| Unique values | `HashSet` | HashMap internally with a dummy value |
| Sorted unique | `TreeSet` | TreeMap internally |
| FIFO queue | `ArrayDeque` (single-thread) | Ring buffer; faster than LinkedList |
| LIFO stack | `ArrayDeque` (`push`, `pop`) | Same buffer, opposite end. Do NOT use legacy `Stack` (synchronized) |
| Min-priority queue | `new PriorityQueue<>()` | Binary heap; O(log n) offer/poll |
| Max-priority queue | `new PriorityQueue<>(Comparator.reverseOrder())` | Same heap, reversed comparator |
| Top-K largest | `PriorityQueue` (min-heap, size k) | Push, if size > k, poll |
| Concurrent map | `ConcurrentHashMap` | Fine-grained locking; safe iteration |
| Read-heavy concurrent list | `CopyOnWriteArrayList` | Writes copy the whole array; reads are lock-free |
| Sliding window state | `int left, int right` + a `Set`/`Map` | Two pointers + membership |
| Per-entity state | `Map<Key, State>` | Whiteboard of "who is where" |
| Grouped list | `Collectors.groupingBy(fn)` | Returns `Map<K, List<T>>` |
| Frequency count | `Collectors.groupingBy(fn, Collectors.counting())` | Returns `Map<K, Long>` |

---

## Common one-line stream idioms

Memorize these. Each is a Karat one-liner.

```java
// Frequency count
Map<T, Long> freq = list.stream()
    .collect(Collectors.groupingBy(x -> x, Collectors.counting()));

// Group items by a field (e.g. trades by symbol)
Map<String, List<Trade>> byTicker = trades.stream()
    .collect(Collectors.groupingBy(Trade::getSymbol));

// Sum per group (e.g. total volume per symbol)
Map<String, Integer> totals = trades.stream()
    .collect(Collectors.groupingBy(Trade::getSymbol,
                                    Collectors.summingInt(Trade::getVolume)));

// Top N by field
List<Trade> topN = trades.stream()
    .sorted(Comparator.comparingInt(Trade::getVolume).reversed())
    .limit(N)
    .toList();

// Merge / accumulate into map
map.merge(key, 1, Integer::sum);
map.merge(key, value, (a, b) -> a + b);

// Init container + append (Pattern 1 workhorse)
map.computeIfAbsent(key, k -> new ArrayList<>()).add(item);

// Filter + collect
List<T> keep = list.stream().filter(pred).toList();

// Distinct
List<T> distinct = list.stream().distinct().toList();

// First matching
Optional<T> first = list.stream().filter(pred).findFirst();

// Any / all
boolean any = list.stream().anyMatch(pred);
boolean all = list.stream().allMatch(pred);

// Sum via IntStream
int sum = list.stream().mapToInt(x -> x).sum();
int max = list.stream().mapToInt(x -> x).max().orElse(Integer.MIN_VALUE);

// Convert to Set / int[]
Set<T> set = new HashSet<>(list);
int[] arr = list.stream().mapToInt(Integer::intValue).toArray();

// Two-map merge (add all counts from map b into map a)
b.forEach((k, v) -> a.merge(k, v, Integer::sum));
```

---

## Debug patterns while writing a ladder problem

When your code compiles but the test fails:

1. **Print at entry.** *"Entering personalBest with N runs."*
2. **Print intermediate state.** *"After filter, N runs remaining."*
3. **Print expected vs actual.**
4. **Trace ONE iteration by hand.** Voice it aloud.
5. **Ask a clarifying question** if the contract is ambiguous.

Never sit silent.

---

## Complexity — voice these unprompted (senior signal)

- *"This is O(n) — one pass over the list."*
- *"This is O(n log n) — dominated by the sort."*
- *"This is O(n · m) — n runs times m obstacles per run."*
- *"This is O(T · k) — T trials times k remaining obstacles per trial."*
- *"Space is O(1) additional, since we mutate in place."*
- *"Space is O(n) for the auxiliary map."*

---

## When you don't know how to start (fallback sequence)

1. **Read the failing test twice.** It tells you the contract.
2. **Draw the input on paper mentally.** What does "correct" look like for the first 2-3 elements?
3. **Solve for size 1, then size 2, then generalize.**
4. **Ask about constraints.** "Is n up to 10^3 or 10^6?" hints at target complexity.
5. **State the naïve O(n²) solution first.** Get it working. Then optimize.

Never stall silently — talk through even a wrong guess. That's graded.

---

[← 00_README](./00_README.md) · [→ 02_STOCK_PRICE_LADDER.md](./02_STOCK_PRICE_LADDER.md)
