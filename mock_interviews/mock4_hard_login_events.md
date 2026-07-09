# Mock 4 — HARD — Login Events (Sliding Window + State)

> **Duration:** 60 min interview + 30 min debrief
> **Difficulty:** Hard
> **When to run:** OPTIONAL — only if energy holds after Mocks 1 and 3. Otherwise skip.
> **Read `README.md` in this folder before conducting.**

---

## Setup

Same as previous. Say: *"This is another hard mock. Fresh problem, similar rules."*

---

## PHASE 1 — INTRO (2 min)

### SHOW TO CANDIDATE

*"You're interviewing for a security-focused Java engineer role. Tell me briefly about any experience with event streams or auth systems."*

Move on.

---

## PHASE 2 — RAPID-FIRE (10 min, 6 hard questions)

### Q1 — What are the 4 conditions required for a deadlock (Coffman)?

**Expected:**
1. **Mutual exclusion** — resources held exclusively.
2. **Hold and wait** — a thread holds one resource and waits for another.
3. **No preemption** — resources can't be forcibly taken.
4. **Circular wait** — chain of threads each waiting on the next.

Preventing any one prevents deadlock.

**Grading:**
- [ ] Names at least 3 of 4
- [ ] Bonus: names all 4 correctly

---

### Q2 — How does `ConcurrentHashMap` differ from `Collections.synchronizedMap()`?

**Expected:** `synchronizedMap` wraps a regular HashMap with a single lock around every method — serializes all access. `ConcurrentHashMap` uses fine-grained locking (segment locks pre-Java 8; CAS + synchronized on individual bins Java 8+). Much higher concurrency. Iterators are weakly consistent (won't throw CME, may reflect concurrent modifications).

**Grading:**
- [ ] Single lock vs fine-grained
- [ ] Concurrency implication
- [ ] Bonus: weakly-consistent iterator OR Java 8 CAS change

---

### Q3 — Streams: `map` vs `flatMap`?

**Expected:** `map(fn)` transforms each element into one output element. `Stream<T>` → `Stream<R>`. `flatMap(fn)` transforms each element into a `Stream<R>` and concatenates them into a single flat stream. Used to un-nest collections. Example: `List<List<Integer>>` → `List<Integer>` via `.stream().flatMap(List::stream).toList()`.

**Grading:**
- [ ] 1-to-1 vs 1-to-many
- [ ] Correct example
- [ ] Bonus: mentions `Optional.flatMap` too

---

### Q4 — What are the 4 kinds of method references?

**Expected:**
1. **Static method** — `Integer::parseInt`
2. **Instance method of a particular object** — `myList::add`
3. **Instance method of an arbitrary object of a particular type** — `String::toUpperCase`
4. **Constructor reference** — `ArrayList::new`

**Grading:**
- [ ] Names at least 3 of 4
- [ ] Bonus: gives correct example for each

---

### Q5 — `Executor` vs `Thread` — when to use which?

**Expected:** `Thread` = low-level. You manage lifecycle. Expensive to create. `Executor` / `ExecutorService` = higher-level abstraction. Thread pools reuse threads. Better for many tasks. Types: `newFixedThreadPool`, `newCachedThreadPool`, `newSingleThreadExecutor`, `newScheduledThreadPool`, `ForkJoinPool.commonPool()`.

**Rule:** Almost always use `ExecutorService`. Directly creating `Thread` is a code smell in modern Java (except for very long-lived daemons).

**Grading:**
- [ ] Lifecycle management difference
- [ ] Names ExecutorService methods
- [ ] Bonus: mentions virtual threads (Java 21+)

---

### Q6 — What does it take to make a class immutable?

**Expected:** 5 rules.
1. Class `final` (or all constructors private).
2. All fields `private final`.
3. No setters.
4. Constructor makes defensive copies of mutable inputs.
5. Getters return defensive copies of mutable fields (or unmodifiable views).

Example: `String` is immutable. `LocalDate` too. Java 16+ `record` is immutable by default (but shallow — if a field is a mutable collection, you still need defensive copy).

**Grading:**
- [ ] Names at least 3 of 5 rules
- [ ] Mentions defensive copy
- [ ] Bonus: mentions records / shallow-vs-deep immutability

---

### End of rapid-fire

**Say:** *"OK, 10 min debug."*

---

## PHASE 3 — DEBUG SNIPPET (10 min)

### SHOW TO CANDIDATE

```java
public List<Runnable> makeTasks() {
    List<Runnable> tasks = new ArrayList<>();
    for (int i = 0; i < 5; i++) {
        tasks.add(() -> System.out.println("Task " + i));
    }
    return tasks;
}
```

*"This should not compile. Why? Give a fix."*

### Expected bug

**`i` is not effectively final** — it's reassigned each loop iteration by `i++`. Lambda cannot capture non-final / non-effectively-final variables. Compile error: *"local variables referenced from a lambda expression must be final or effectively final."*

### Expected fixes

**Fix 1: copy to a local final variable inside loop**
```java
for (int i = 0; i < 5; i++) {
    final int captured = i;
    tasks.add(() -> System.out.println("Task " + captured));
}
```

**Fix 2: use IntStream**
```java
return IntStream.range(0, 5)
    .mapToObj(i -> (Runnable) () -> System.out.println("Task " + i))
    .collect(Collectors.toList());
}
```

**Fix 3: enhanced for-loop over array** — `for (int i : new int[]{0,1,2,3,4})` — because the loop variable is a fresh binding per iteration.

### Follow-up question

*"Now suppose the loop was `for (int i = 0; i < 5; i++) { new Thread(() -> print(i)).start(); }` and it DID compile. What would print?"*

Expected: it wouldn't compile for the same reason — but IF `i` was replaced with a copy, all 5 threads would see values 0-4. Contrast with an OLD non-lambda anonymous class where the variable had to be `final` explicitly.

### Hints

- **2 min stuck:** *"What rule does the lambda have about captured variables?"*
- **5 min stuck:** *"The word is 'effectively final'."*

### Grading

- [ ] Named the effectively-final rule in <3 min
- [ ] Gave at least one working fix
- [ ] Voiced why lambda has this rule (JVM captures by value)
- [ ] Bonus: gave 2+ different fixes

### End of debug

**Say:** *"OK, 35 min main problem. 3 parts."*

---

## PHASE 4 — MULTI-PART LADDER (35 min)

### SHOW TO CANDIDATE

*"You're building a security monitor for login events. Class:"*

```java
class LoginEvent {
    String userId;
    long timestampMs;
    boolean success;

    LoginEvent(String userId, long timestampMs, boolean success) {
        this.userId = userId;
        this.timestampMs = timestampMs;
        this.success = success;
    }
}
```

---

### Part 1 (5-7 min) — Count successful logins per user (with bug)

*"Fix the following buggy method that should return the number of SUCCESSFUL logins per userId:"*

```java
Map<String, Integer> successfulLoginsPerUser(List<LoginEvent> events) {
    Map<String, Integer> counts = new HashMap<>();
    for (LoginEvent e : events) {
        if (e.success = true) {                      // BUG
            counts.put(e.userId, counts.get(e.userId) + 1);   // BUG
        }
    }
    return counts;
}
```

**Two bugs:**
1. `e.success = true` is an ASSIGNMENT, not comparison. Should be `e.success` or `e.success == true`.
2. `counts.get(e.userId)` returns `null` for first-seen user → NPE on `+ 1` (unboxing).

**Expected fix:**
```java
Map<String, Integer> successfulLoginsPerUser(List<LoginEvent> events) {
    Map<String, Integer> counts = new HashMap<>();
    for (LoginEvent e : events) {
        if (e.success) {
            counts.merge(e.userId, 1, Integer::sum);
            // OR: counts.put(e.userId, counts.getOrDefault(e.userId, 0) + 1);
        }
    }
    return counts;
}
```

**Grading:**
- [ ] Found the `=` vs `==` bug
- [ ] Found the null-return / NPE bug
- [ ] Used `merge` or `getOrDefault` cleanly
- [ ] Voiced O(n)

---

### Part 2 (12-15 min) — Detect suspicious activity (sliding window)

*"A user is flagged as 'suspicious' if they have **3 or more failed logins within any 60-second window**. Add a method `Set<String> suspiciousUsers(List<LoginEvent> events)` that returns the set of user IDs meeting this rule."*

**Assume:** events are NOT sorted. Multiple users interleaved.

**Expected approach:**
1. Group failed events by userId.
2. For each user, sort their events by timestamp.
3. Sliding window: for each i, check if `events[i+2].ts - events[i].ts <= 60000`.

**Expected solution:**
```java
Set<String> suspiciousUsers(List<LoginEvent> events) {
    Map<String, List<Long>> failedByUser = new HashMap<>();
    for (LoginEvent e : events) {
        if (!e.success) {
            failedByUser.computeIfAbsent(e.userId, k -> new ArrayList<>())
                        .add(e.timestampMs);
        }
    }

    Set<String> suspicious = new HashSet<>();
    for (Map.Entry<String, List<Long>> entry : failedByUser.entrySet()) {
        List<Long> ts = entry.getValue();
        Collections.sort(ts);
        for (int i = 0; i + 2 < ts.size(); i++) {
            if (ts.get(i + 2) - ts.get(i) <= 60_000L) {
                suspicious.add(entry.getKey());
                break;
            }
        }
    }
    return suspicious;
}
```

**Alternative approach (streams-heavy):** same shape, more `Collectors.groupingBy`.

**Hints:**
- **3 min stuck:** *"How would you check 'any 60-second window'? Think about sorting."*
- **7 min stuck:** *"After sorting a user's failed timestamps, what's the trick with `arr[i+2] - arr[i]`?"*
- **12 min stuck:** *"Sliding window: check consecutive triples."*

**Grading:**
- [ ] Groups by user first
- [ ] Sorts per-user timestamps
- [ ] Uses the `arr[i+2] - arr[i] <= 60s` sliding-window pattern (or equivalent)
- [ ] Voiced O(n log n) — sort dominates
- [ ] Bonus: early break inside inner loop

---

### Part 3 (10-13 min) — Streaming version (design discussion)

*"Now imagine events arrive in real time — one at a time — and you need to flag suspicious users as they cross the threshold. Design a class that ingests events one at a time and provides `boolean isSuspicious(String userId)`."*

**Expected design:**
```java
class RealtimeMonitor {
    private static final long WINDOW_MS = 60_000L;
    private static final int THRESHOLD = 3;

    // Per-user recent failed timestamps (as a deque for O(1) trim from head)
    private final Map<String, Deque<Long>> failed = new ConcurrentHashMap<>();
    private final Set<String> suspicious = ConcurrentHashMap.newKeySet();

    void ingest(LoginEvent e) {
        if (e.success) return;

        Deque<Long> window = failed.computeIfAbsent(
            e.userId, k -> new ArrayDeque<>());
        synchronized (window) {
            window.offerLast(e.timestampMs);
            long cutoff = e.timestampMs - WINDOW_MS;
            while (!window.isEmpty() && window.peekFirst() < cutoff) {
                window.pollFirst();
            }
            if (window.size() >= THRESHOLD) {
                suspicious.add(e.userId);
            }
        }
    }

    boolean isSuspicious(String userId) {
        return suspicious.contains(userId);
    }
}
```

**Discussion points:**
- Thread safety: `ConcurrentHashMap` + per-user monitor.
- Memory bounded by number of active users × WINDOW size.
- Time to ingest: O(1) amortized (trim is amortized).
- What if events arrive out of order? (Would need a small buffer.)

**Grading:**
- [ ] Uses a per-user data structure keyed on userId
- [ ] Uses a deque or similar to expire old entries
- [ ] Discusses thread safety
- [ ] Voiced O(1) amortized ingest
- [ ] Bonus: raises out-of-order arrival concern

---

### End of Phase 4

**Say:** *"5 min for your questions."*

---

## PHASE 5 — Q&A (5 min)

Standard.

---

## FINAL GRADING RUBRIC

| Signal | 1-5 | Notes |
|--------|:---:|-------|
| Communication | | |
| Rapid-fire accuracy | | |
| Debug: effectively-final rule fast | | |
| Debug: gave 2+ fixes | | |
| Ladder Part 1 (2 bugs) | | |
| Ladder Part 2 (sliding window) | | |
| Ladder Part 3 (streaming design) | | |
| Complexity voiced | | |
| Recovery | | |
| Panic control | | |

**Verdict:** PASS · BORDERLINE · NEEDS WORK

---

## DEBRIEF PROMPTS — 30 min

1. Confidence?
2. Was sliding window intuitive or improvised?
3. Was thread safety in Part 3 something you could talk about, or did it feel hand-wavy?
4. Any panic?
5. Share findings.
6. Compare this mock to the previous: harder / easier / same?

---

**Total:** ~90 min. Don't exceed 110.
