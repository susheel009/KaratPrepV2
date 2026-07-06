# Mock 1 — Medium — Trade History

> **Duration:** 60 min interview + 20 min debrief
> **Difficulty:** Medium (Sunday afternoon warm-up)
> **Read `README.md` in this folder before conducting.**

---

## Setup (before starting)

Give candidate:
- Notepad or paper. NO IDE with autocomplete.
- Water on hand.
- Timer visible.

Say: *"This is a mock Karat-style Java interview. About 60 minutes across 4 phases. I'll enforce time. Talk out loud constantly. Ready?"*

Wait for a yes.

---

## PHASE 1 — INTRO (2 min)

### SHOW TO CANDIDATE (read aloud)

*"Tell me briefly about your background and comfort with Java."*

Let them speak 60-90 sec. Do not interrupt.

Then: *"Great. We'll start with rapid-fire concepts, then a debug snippet, then a longer coding problem. Ready?"*

Set your first timer for **10 minutes**.

---

## PHASE 2 — RAPID-FIRE (10 min, 6 questions)

Aim for 60-90 sec per question. If they nail it in 20 sec, move on. If they're stuck at 90 sec, say *"OK, moving on"* and note.

### Q1 — What's the difference between `==` and `.equals()` in Java?

**Expected:** `==` compares references (identity) for objects, values for primitives. `.equals()` compares content. Default `.equals()` in Object is `==`; overridden in String, Integer, etc.

**Bonus signal:** mentions Integer cache (-128..127) OR string pool.

**Grading:**
- [ ] Names identity vs equality distinction
- [ ] Notes primitive case
- [ ] Bonus: Integer cache OR String pool mentioned

---

### Q2 — What's the difference between checked and unchecked exceptions?

**Expected:** Checked = must be declared in `throws` or caught (compile-time enforced). E.g. `IOException`, `SQLException`. Unchecked = extends `RuntimeException`, no compile requirement. E.g. `NullPointerException`, `IllegalArgumentException`. Rule of thumb: checked for recoverable business errors, unchecked for programming bugs.

**Grading:**
- [ ] Compile-time enforcement difference
- [ ] Gives one example of each
- [ ] Bonus: mentions the "recoverable vs bug" heuristic

---

### Q3 — When would you use `ArrayList` vs `LinkedList`?

**Expected:** `ArrayList` = backed by array, O(1) random access, O(n) insert-in-middle. `LinkedList` = doubly-linked, O(1) insert-at-known-position, O(n) random access. In practice: use `ArrayList` almost always. `LinkedList` only if lots of head/tail insertions and no random access (better yet, use `ArrayDeque`).

**Grading:**
- [ ] Access time difference
- [ ] Backed-by-array vs linked-nodes
- [ ] Bonus: "prefer ArrayList in practice" / mentions `ArrayDeque`

---

### Q4 — Can a `HashMap` have `null` keys and values?

**Expected:** Yes. One `null` key allowed (stored at bucket 0). Multiple `null` values allowed. `Hashtable` does NOT allow nulls (legacy). `ConcurrentHashMap` also does not allow null keys or values.

**Grading:**
- [ ] Yes for HashMap
- [ ] Bonus: contrast with Hashtable OR ConcurrentHashMap

---

### Q5 — What does the `synchronized` keyword do?

**Expected:** Provides mutual exclusion — only one thread can execute the synchronized block at a time on a given monitor. Two uses: method-level (locks on `this` for instance methods, class object for static) or block-level (`synchronized(lockObject) { }`). Provides happens-before / visibility guarantees.

**Grading:**
- [ ] Mutual exclusion / one thread at a time
- [ ] Names both usages OR the concept of monitor/lock
- [ ] Bonus: mentions visibility / happens-before

---

### Q6 — Is `String` mutable or immutable in Java? Why?

**Expected:** Immutable. Backed by a final `char[]` (Java 8) or `byte[]` (Java 9+). Once created, cannot change. Reasons: thread safety, hash caching, security (used for class loading, network calls), and enables the intern pool. Modifications create new `String` objects. Use `StringBuilder`/`StringBuffer` for repeated mutation.

**Grading:**
- [ ] Immutable
- [ ] Gives at least one reason
- [ ] Bonus: mentions StringBuilder for mutation, or the intern pool

---

### End of rapid-fire

**Say:** *"OK, 10 minutes for the debug snippet. Starting now."*

Reset timer to **10 minutes**.

---

## PHASE 3 — DEBUG SNIPPET (10 min)

### SHOW TO CANDIDATE

Read aloud or share on screen:

```java
public class Employee {
    private String id;
    private String name;

    public Employee(String id, String name) {
        this.id = id;
        this.name = name;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Employee that = (Employee) o;
        return id.equals(that.id);
    }
}
```

*"This class represents an Employee. I put two Employee objects with the same id into a HashSet, and calling `set.size()` returns 2 instead of 1. Find and fix the bug. Talk out loud."*

### Expected bug

**Missing `hashCode()` override.** The `equals` / `hashCode` contract requires that if two objects are `.equals()`, they must produce the same `hashCode()`. Without an override, `hashCode()` uses `Object`'s default (identity-based), so two Employee instances with the same id get different hash codes → placed in different buckets → HashSet doesn't detect the duplicate.

### Expected fix

```java
@Override
public int hashCode() {
    return Objects.hash(id);
    // OR: return id.hashCode();
    // OR: return id == null ? 0 : id.hashCode();
}
```

### Hints (only if stuck at these thresholds)

- **2 min stuck:** *"What contract does `equals` have with another method?"*
- **5 min stuck:** *"Think about what HashSet does internally to place an object."*
- **7 min stuck:** *"The problem is with `hashCode`."*

### Grading

- [ ] Named the bug in one sentence
- [ ] Wrote a correct `hashCode` fix
- [ ] Voiced the `equals/hashCode` contract
- [ ] Bonus: mentioned "Objects.hash" utility
- [ ] Bonus: mentioned HashSet's bucket mechanism

### End of debug

**Say:** *"OK, moving to the main coding problem. 35 minutes. This has 3 parts, and I'll walk you through them. Ready?"*

Reset timer to **35 minutes**.

---

## PHASE 4 — MULTI-PART LADDER (35 min)

### SHOW TO CANDIDATE

*"You're building a Trade History service for a brokerage. Here are the classes:"*

```java
class Trade {
    String symbol;   // e.g. "AAPL"
    int quantity;
    long timestamp;  // epoch millis

    Trade(String symbol, int quantity, long timestamp) {
        this.symbol = symbol;
        this.quantity = quantity;
        this.timestamp = timestamp;
    }
}

class TradeBook {
    List<Trade> trades = new ArrayList<>();

    void addTrade(Trade t) {
        trades.add(t);
    }

    // Bug is in this method
    int getTotalVolume() {
        return trades.stream()
                     .mapToInt(t -> t.quantity)
                     .max()
                     .getAsInt();
    }
}
```

---

### Part 1 (5-7 min) — Fix the bug

*"A test asserts that a TradeBook with 3 trades of quantities 10, 20, 30 has total volume 60. The test fails. Find and fix the bug."*

**Expected bug:** `.max()` should be `.sum()`. Method named `getTotalVolume` but computes maximum.

**Expected fix:**
```java
int getTotalVolume() {
    return trades.stream()
                 .mapToInt(t -> t.quantity)
                 .sum();
}
```

**Grading:**
- [ ] Named the bug within 2 min
- [ ] Correctly fixed to `.sum()`
- [ ] Bonus: mentioned that `.sum()` returns 0 for empty (no exception, unlike `.getAsInt()` on empty `OptionalInt`)

---

### Part 2 (10-12 min) — Add a method

*"Add a method `getTopKSymbolsByVolume(int k)` that returns the top-k stock symbols by TOTAL traded volume, most-traded first."*

**Expected solution:**
```java
List<String> getTopKSymbolsByVolume(int k) {
    Map<String, Integer> volumeBySymbol = trades.stream()
        .collect(Collectors.groupingBy(
            t -> t.symbol,
            Collectors.summingInt(t -> t.quantity)));

    return volumeBySymbol.entrySet().stream()
        .sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
        .limit(k)
        .map(Map.Entry::getKey)
        .collect(Collectors.toList());
}
```

**Acceptable variants:** using `PriorityQueue`, using a manual loop, etc.

**Hints:**
- **3 min stuck:** *"How would you group trades by symbol?"*
- **7 min stuck:** *"Think about `Collectors.groupingBy` with `summingInt`."*

**Grading:**
- [ ] Groups trades by symbol correctly
- [ ] Sums volume within each group (does NOT count trades)
- [ ] Sorts descending and limits to k
- [ ] Voiced Big-O: O(n + m log m) where n=trades, m=distinct symbols
- [ ] Bonus: mentions edge cases (k > distinct symbols, empty list)

---

### Part 3 (12-15 min) — Extension

*"Add a method `getVolumeInWindow(long startTs, long endTs)` that returns the total volume of trades whose timestamp is within `[startTs, endTs]` (inclusive both ends)."*

**Expected solution:**
```java
int getVolumeInWindow(long startTs, long endTs) {
    return trades.stream()
        .filter(t -> t.timestamp >= startTs && t.timestamp <= endTs)
        .mapToInt(t -> t.quantity)
        .sum();
}
```

**Follow-up if they finish early (5 min left):**
*"What if `trades` is 10 million entries and this method is called 1000 times a second? How would you optimize?"*

**Expected discussion:** Sort trades by timestamp on insert (keep sorted), then binary search for start/end indices (`Collections.binarySearch` with a Comparator, or `TreeMap<Long, List<Trade>>`), then sum. O(log n + range) per query instead of O(n).

**Grading:**
- [ ] Filter predicate correct (inclusive both ends)
- [ ] Uses `.sum()` correctly
- [ ] Voiced Big-O
- [ ] Bonus: proposes binary search / indexing for optimization

---

### End of Phase 4

**Say:** *"That's coding done. 5 minutes for questions from you."*

---

## PHASE 5 — Q&A (5 min)

Sample questions candidate may ask, and how to respond:

- *"How did I do?"* → *"We'll debrief after; overall this was a solid warm-up."*
- *"What would you improve?"* → *"Let's cover in the debrief."*
- Real questions about the "role" → improvise; not graded.

Set timer for **5 min** and let them ask.

---

## FINAL GRADING RUBRIC — fill this out

Rate on 1-5 (1 = poor, 5 = excellent).

| Signal | Rating | Notes |
|--------|:-----:|-------|
| Communication (talk out loud consistently) | | |
| Rapid-fire accuracy | | |
| Debug: named bug in one sentence | | |
| Debug: fix correctness | | |
| Ladder Part 1 (bug fix) | | |
| Ladder Part 2 (groupBy + sort) | | |
| Ladder Part 3 (filter + optional optimization) | | |
| Complexity voiced unprompted | | |
| Recovery from wrong answers | | |
| Panic control (any moment of shutdown?) | | |

**Overall verdict (circle one):** PASS · BORDERLINE · NEEDS WORK

---

## DEBRIEF PROMPTS — read after the mock

Read one at a time. Let candidate speak first before you comment.

1. *"On a 1-10, how confident do you feel about how that just went?"*
2. *"What went well?"*
3. *"What was rocky?"*
4. *"Was there a moment you felt yourself panicking or losing focus? What triggered it?"*
5. Then share your grading findings, one section at a time.
6. *"What's the ONE thing you want to review before the real interview?"*
7. *"How's your energy? Study more, another mock later, or rest?"*

---

**Total mock time:** ~60 min interview + ~20 min debrief = 80 min. Do not exceed 90 min total.
