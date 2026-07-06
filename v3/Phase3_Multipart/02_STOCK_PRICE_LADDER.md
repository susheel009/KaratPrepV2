# 02 — Stock Price Ladder — 5 Parts

> **Source of truth:** `v3/StockPrice_Interview_Question.docx`, Section 2. Deloitte→Citi Karat prep material.

---

## ⚠️ Reality check — read this before you drill

**What you actually saw last time:** you reached **Part 1** (couldn't get the failing unit test to pass). You never saw Parts 2-5. Those below are **reconstructed** from the v3 doc — likely accurate but not from your own memory.

**What Karat is likely to do on your retake** (verified via WebSearch, July 2026):
- Retake policy is set by the hiring company (Citi), not Karat. Karat's job pool is large.
- Common industry practice: retakes get **NEW problems** — same *patterns*, different *scenarios*.
- Meaning: you almost certainly will NOT get this exact Stock Price problem again.

**So why still study this file?** The PATTERN transfers. Every alternative Karat could throw at you uses the same building blocks:
- Nested DTOs (Entity → Container → Aggregator).
- Constructor that forgets to initialize a list (the "missing add" bug).
- Stream aggregation over a list field (min, max, average, filter, group).
- Timestamp / range filtering.
- 3-5 escalating parts, each building on the previous.

**Master the pattern. Not the answers.**

---

## 🎯 Likely alternatives Karat may ask instead

Based on WebSearch (Citi Java Karat 2026 + Karat pool patterns) — Citi leans Java + Spring Boot + microservices; problems favor OOP + data structures + threading + API-level.

| Alternative | Karat pool source | Same pattern as Stock Price? | Where to practice in this repo |
|-------------|-------------------|:---------------------------:|--------------------------------|
| **Credit / Debit Card Account** | Karat financial | ✅ nested DTO + streams + BigDecimal | `04_MOST_ASKED_GEMINI.md` — Problem 1 |
| **Student Enrollment** | Karat education | ✅ **structurally identical** — shared-list bug in constructor + nested DTO | `04_MOST_ASKED_GEMINI.md` — Problem 5 |
| **Order / Order Book** | Karat e-commerce | ✅ nested DTO + streams | `05_sample_problems.md` |
| **Portfolio / Position** | Karat finance | ✅ nested DTO + streams + timestamp | `05_sample_problems.md` |
| **Transaction History** | Karat finance | ✅ list aggregation + filter | `05_sample_problems.md` |
| **Log entry / Log parser** | Karat logs | ⚠️ pattern shift → state machine | `03_WORKBOOK_PROBLEMS.md` — Toll Log |
| **Badge Access** | Karat security | ⚠️ pattern shift → state machine + sliding window | `04_MOST_ASKED_GEMINI.md` — Problem 3 |
| **Subdomain Visit Count** | Karat web | ⚠️ pattern shift → HashMap aggregation | `04_MOST_ASKED_GEMINI.md` — Problem 4 |

**Highest-match for Citi:** Credit/Debit Card Account and Student Enrollment. Do these next after Stock Price Part 1.

---

## 🎯 Revised drill strategy (given the retake context)

1. **Voice-code Stock Price Part 1 twice** — locks in the constructor-bug muscle memory. (~15 min)
2. **Voice-code Stock Price Parts 2-5 once** — drills the stream aggregation muscle. (~30 min)
3. **Then rotate to a domain-shifted twin:** pick one and voice-code it. (~30 min)
   - **Recommended:** Credit/Debit Card Account (Citi-flavored, financial DTO, likely match).
   - **Also good:** Student Enrollment (identical bug shape).
4. Every problem you touch, say aloud after solving:
   > *"This was entity/container/aggregator. Bug was in the container's constructor missing a state init. Extensions were stream aggregations with filter/min/max/sort. Same pattern regardless of scenario."*

That verbal pattern-naming is what transfers.

---

## Setup — the interviewer pastes these 3 classes

```java
class Stock {
    String symbol;
    String name;

    Stock(String symbol, String name) {
        this.symbol = symbol;
        this.name = name;
    }
}

class StockPrice {
    Stock stock;
    long timestamp;
    int price;

    StockPrice(Stock stock, long timestamp, int price) {
        this.stock = stock;
        this.timestamp = timestamp;
        this.price = price;
    }
}

class StockPriceList {
    Stock stock;
    List<StockPrice> priceList = new ArrayList<>();

    StockPriceList(StockPrice stockPrice) {
        this.stock = stockPrice.stock;
    }

    void addPrice(StockPrice stockPrice) {
        priceList.add(stockPrice);
    }

    int getMaxPrice() {
        return priceList.stream()
            .mapToInt(p -> p.price)
            .max()
            .getAsInt();
    }
}
```

**Recognize the shape immediately:**
- **Entity:** `Stock`.
- **Data-carrier:** `StockPrice` (Stock + timestamp + price).
- **Container/Aggregator:** `StockPriceList` (Stock + List<StockPrice> + stats methods).

The bug is in the aggregator's constructor or a stat method — not in the entities.

---

## Part 1 — Make the failing test pass

### Failing test (from v3 doc)
```java
Stock apple = new Stock("AAPL", "Apple Inc.");
StockPrice sp1 = new StockPrice(apple, 1000L, 150);

StockPriceList list = new StockPriceList(sp1);
Assert.assertEquals(150, list.getMaxPrice());
```

### What happens when you run it
`getMaxPrice()` calls `.max().getAsInt()` on an empty stream → throws `java.util.NoSuchElementException: No value present`.

Why empty? Because the `StockPriceList(StockPrice)` constructor stores `this.stock = stockPrice.stock;` but **never adds `stockPrice` to `priceList`**.

### The bug — voice it aloud
> *"The constructor takes an initial StockPrice but only extracts its Stock. It never puts the initial StockPrice into the priceList. When getMaxPrice() streams the list, it's empty — .max() returns an empty OptionalInt — .getAsInt() throws NoSuchElementException."*

### The fix
```java
StockPriceList(StockPrice stockPrice) {
    this.stock = stockPrice.stock;
    this.priceList.add(stockPrice);   // <-- ADD THIS LINE
}
```

**Do not** modify the test. **Do not** change `getMaxPrice()` — it's correct given a non-empty list. (You could add a null/empty guard, but the test proves the input isn't empty once the fix is applied.)

### What the interviewer listens for
- You noticed the constructor doesn't add `stockPrice`.
- You named the exception class: `NoSuchElementException`.
- You did NOT modify the test.
- You did NOT rewrite the whole method.
- You added a one-liner as the fix.
- You then ran the test to confirm green (voice: *"Now the test should pass. Let me trace: constructor adds sp1 → priceList has [sp1] → stream → max = 150 → assertEquals(150, 150) → pass."*).

### Optional robustness (only if asked)
```java
int getMaxPrice() {
    return priceList.stream()
        .mapToInt(p -> p.price)
        .max()
        .orElseThrow(() -> new IllegalStateException("no prices"));
    // or .orElse(Integer.MIN_VALUE);
}
```

But **don't volunteer this** unless asked — it changes the test's contract.

---

## ⭐ Parts 2-5 — REMODELED for realistic Karat difficulty

**Why remodeled:** the v3 doc's Parts 2-5 (`getMinPrice`, `getAveragePrice`, `getPricesInRange`, then `getPriceChange`) escalate too gently — most of them are copy-paste of `getMaxPrice`. Karat interviewers, especially at Citi mid-level, push HARDER after a Part 1 fix. Below are the most probable Parts 2-5 based on: Karat pool patterns + Citi financial-domain flavor + v3-doc hints + WebSearch of 2026 Karat retake experiences.

**Verified real (Part 1 only):** what you actually saw. Parts 2-5 are best-guess likelihoods, ranked by probability.

---

## Part 2 — Implement `getPriceChange()` — the ordering trap

**Why this is likely Part 2 (not Part 5):** it's the FIRST natural extension after fixing the constructor. It has a real trap (unordered entries) so it's not trivial. Karat loves problems where the naive `list.get(0)` and `list.get(size-1)` are wrong.

### Required test
```java
StockPrice sp1 = new StockPrice(apple, 1000L, 150);
StockPrice sp2 = new StockPrice(apple, 2000L, 200);
StockPrice sp3 = new StockPrice(apple, 3000L, 100);

StockPriceList list = new StockPriceList(sp1);
list.addPrice(sp3);   // NOTE: sp3 added BEFORE sp2 — out of chronological order
list.addPrice(sp2);

Assert.assertEquals(-50, list.getPriceChange());
```

### Contract
> *"Returns the difference: `price at latest timestamp` minus `price at earliest timestamp`. Entries are NOT chronologically ordered in the internal list."*

### The trap — voice this aloud BEFORE coding
> *"I cannot use `priceList.get(0)` for earliest or `.get(size-1)` for latest because entries can be added in any order. I need to find them BY TIMESTAMP using a Comparator."*

### Implementation — clean stream version
```java
int getPriceChange() {
    StockPrice earliest = priceList.stream()
        .min(Comparator.comparingLong(p -> p.timestamp))
        .get();
    StockPrice latest = priceList.stream()
        .max(Comparator.comparingLong(p -> p.timestamp))
        .get();
    return latest.price - earliest.price;
}
```

**Verbally trace:**
> *"Timestamps in list: 1000, 3000, 2000 (added out of order). Min ts is 1000 → sp1, price 150. Max ts is 3000 → sp3, price 100. Change = 100 - 150 = -50. ✓"*

### Alternative — one-pass O(n), O(1) space (senior signal)
```java
int getPriceChange() {
    long minTs = Long.MAX_VALUE, maxTs = Long.MIN_VALUE;
    int earliestPrice = 0, latestPrice = 0;
    for (StockPrice p : priceList) {
        if (p.timestamp < minTs) { minTs = p.timestamp; earliestPrice = p.price; }
        if (p.timestamp > maxTs) { maxTs = p.timestamp; latestPrice = p.price; }
    }
    return latestPrice - earliestPrice;
}
```

Voice: *"One pass. O(n) time, O(1) space. Cleaner than two stream traversals."*

### What the interviewer listens for
- You NAMED the "not in order" trap before writing code.
- You used `Comparator.comparingLong` (correct — timestamp is `long`, not `Object`).
- You said "min/max by timestamp" not "by index."
- Bonus: you mentioned the one-pass O(n)/O(1) variant.

### Follow-up they may ask
**Q: "What if two entries have the same timestamp?"**
A: `.min()` returns the first-encountered by iteration order (deterministic given a fixed list). If ties matter, break with a secondary comparator like price.

---

## Part 3 — Cross-class `Portfolio` — introduce a new container

**Why this is likely Part 3:** Karat consistently escalates from single-class to multi-class problems. The interviewer will introduce a NEW class that HOLDS multiple `StockPriceList`s.

### New class dropped in
```java
class Portfolio {
    Map<String, StockPriceList> holdings = new HashMap<>();

    void add(StockPriceList spl) {
        holdings.put(spl.stock.symbol, spl);
    }

    // Implement this method:
    String getBiggestGainer();
}
```

### Required test
```java
Stock apple = new Stock("AAPL", "Apple Inc.");
Stock google = new Stock("GOOG", "Alphabet");

StockPriceList apl = new StockPriceList(new StockPrice(apple, 1000L, 150));
apl.addPrice(new StockPrice(apple, 2000L, 180));
// AAPL change: 180 - 150 = +30

StockPriceList gpl = new StockPriceList(new StockPrice(google, 1000L, 100));
gpl.addPrice(new StockPrice(google, 2000L, 110));
// GOOG change: 110 - 100 = +10

Portfolio p = new Portfolio();
p.add(apl);
p.add(gpl);

Assert.assertEquals("AAPL", p.getBiggestGainer());
```

### Contract
> *"Returns the stock symbol with the highest `getPriceChange()` across the portfolio."*

### Implementation — reuses Part 2 (senior signal — composition)
```java
String getBiggestGainer() {
    return holdings.entrySet().stream()
        .max(Comparator.comparingInt(e -> e.getValue().getPriceChange()))
        .get()
        .getKey();
}
```

**Verbally trace:**
> *"For each entry — symbol → StockPriceList — compute the list's getPriceChange (reusing Part 2). Take the entry with the max change. Return its key (symbol). AAPL = +30, GOOG = +10 → max is AAPL. ✓"*

### Alternative — for-loop version
```java
String getBiggestGainer() {
    String bestSymbol = null;
    int bestChange = Integer.MIN_VALUE;
    for (Map.Entry<String, StockPriceList> e : holdings.entrySet()) {
        int change = e.getValue().getPriceChange();
        if (change > bestChange) {
            bestChange = change;
            bestSymbol = e.getKey();
        }
    }
    return bestSymbol;
}
```

### What the interviewer listens for
- **You REUSED `getPriceChange()`** rather than duplicating logic. This is the senior signal for Part 3.
- You said "iterate Map.Entry" or "map's entrySet."
- You said "O(N) — N stocks × the cost of getPriceChange, which is O(m) per stock. So O(N·m) total."
- You didn't over-engineer with sorting (max is one pass).

### Follow-up they may ask
**Q: "What if two stocks have the same gain?"**
A: `.max()` returns the first-encountered — deterministic given iteration order. Break ties with a secondary Comparator like alphabetical symbol.

**Q: "What if the portfolio is empty?"**
A: `.max()` returns empty Optional; `.get()` throws. Guard with `.orElse(null)` or `orElseThrow`.

---

## Part 4 — Implement `getMaxDrawdown()` — the finance classic

**Why this is likely Part 4:** Karat pulls domain-flavored algorithmic questions. For Citi (banking), the classic is **max drawdown** — biggest peak-to-following-trough drop in the price history. This tests understanding of "chronological scan with a running max."

### Required test
```java
// Prices over time (in chronological order): 100, 150, 90, 200, 120, 60
StockPrice sp1 = new StockPrice(apple, 1000L, 100);
StockPrice sp2 = new StockPrice(apple, 2000L, 150);
StockPrice sp3 = new StockPrice(apple, 3000L,  90);
StockPrice sp4 = new StockPrice(apple, 4000L, 200);
StockPrice sp5 = new StockPrice(apple, 5000L, 120);
StockPrice sp6 = new StockPrice(apple, 6000L,  60);

StockPriceList list = new StockPriceList(sp1);
list.addPrice(sp2); list.addPrice(sp3); list.addPrice(sp4); list.addPrice(sp5); list.addPrice(sp6);

Assert.assertEquals(140, list.getMaxDrawdown());   // 200 → 60 = 140
```

### Contract
> *"Returns the biggest drop from any peak to any strictly-later trough. Order matters: the trough must come AFTER the peak in chronological time."*

**Voice the trap aloud:** *"Simply subtracting min from max is WRONG — the min might occur BEFORE the max. I need to walk the prices in chronological order, tracking the max SEEN SO FAR, and at each step compute (max_seen_so_far - current_price)."*

### Algorithm
1. Sort by timestamp (or ensure chronological iteration).
2. Track `runningMax` as you scan.
3. At each price, compute `runningMax - price`. Take the biggest.

### Implementation
```java
int getMaxDrawdown() {
    // Step 1: sort chronologically — entries may not be added in order (Part 2 trap)
    List<StockPrice> sorted = priceList.stream()
        .sorted(Comparator.comparingLong(p -> p.timestamp))
        .collect(Collectors.toList());

    // Step 2: single chronological pass, track running max + max drawdown
    int runningMax = Integer.MIN_VALUE;
    int maxDrawdown = 0;
    for (StockPrice p : sorted) {
        runningMax = Math.max(runningMax, p.price);
        maxDrawdown = Math.max(maxDrawdown, runningMax - p.price);
    }
    return maxDrawdown;
}
```

**Verbally trace on [100, 150, 90, 200, 120, 60]:**
| step | price | runningMax after | drawdown (runningMax-price) | maxDrawdown after |
|:----:|:-----:|:----------------:|:---------------------------:|:-----------------:|
| 1 | 100 | 100 | 0 | 0 |
| 2 | 150 | 150 | 0 | 0 |
| 3 | 90 | 150 | 60 | 60 |
| 4 | 200 | 200 | 0 | 60 |
| 5 | 120 | 200 | 80 | 80 |
| 6 | 60 | 200 | 140 | **140** ✓ |

### Complexity
> *"O(n log n) — dominated by the sort. Space O(n) for the sorted copy. If we could assume input is already sorted, this would be O(n) / O(1)."*

### What the interviewer listens for
- You explicitly named the "min might be before max" trap.
- You sorted by timestamp FIRST — didn't assume input is chronological.
- You used a `runningMax` variable, not two nested loops.
- You voiced the "at each step: max_seen_before minus current" pattern.
- You said O(n log n) for the sort.

### Follow-up they may ask
**Q: "Can you do it without sorting?"**
A: Yes — if data structure guarantees chronological order (e.g. always insert in timestamp order). But given the Part 2 caveat that entries are NOT ordered, sorting is required.

**Q: "What if we wanted the timestamps of the peak and trough too?"**
A: Track them alongside runningMax and maxDrawdown — return a tuple or a small record.

**Q: "What about the biggest RUN-UP (opposite)?"**
A: Symmetric — track `runningMin`, compute `price - runningMin` at each step.

---

## Part 5 — DESIGN + THREADING discussion (usually no code)

**Why this is likely Part 5:** Karat consistently ends with a design/scalability discussion. Especially for Citi (senior-adjacent role) they'll push you on real-world scaling and thread safety. Often this part has little or no code — you're graded on conversation, not implementation.

### Scenario 1 — Scaling `getPriceChange()`

**Interviewer:** *"Suppose `priceList` grows to 10 million entries and `getPriceChange()` is called 1000 times per second. Your current implementation is O(n) per call — that's 10 billion ops/sec. Not going to work. How would you redesign?"*

**Voice the answer in this shape:**

> *"Right now every call scans all entries to find min/max timestamp. That's O(n) per call. To bring it down I'd cache the earliest and latest as they're inserted."*

**Option A — cache min/max on insert:**
```java
class StockPriceList {
    Stock stock;
    List<StockPrice> priceList = new ArrayList<>();
    private StockPrice earliest = null;
    private StockPrice latest = null;

    void addPrice(StockPrice sp) {
        priceList.add(sp);
        if (earliest == null || sp.timestamp < earliest.timestamp) earliest = sp;
        if (latest == null   || sp.timestamp > latest.timestamp)   latest = sp;
    }

    int getPriceChange() {
        return latest.price - earliest.price;   // O(1)
    }
}
```

Voice: *"Insert is still O(1) amortized. Query drops from O(n) to O(1). Extra state: two references — O(1) space."*

**Option B — TreeMap keyed on timestamp:**
```java
NavigableMap<Long, StockPrice> pricesByTime = new TreeMap<>();
// insert: O(log n). firstEntry() and lastEntry(): O(log n).
```

Use if you also need range queries (see Scenario 2 below).

**Trade-off:** Option A is O(1) query but ONLY supports min/max. Option B is O(log n) query but supports arbitrary range queries too.

### Scenario 2 — Range queries at scale

**Interviewer:** *"Now what if you also need `getPricesInRange(start, end)` at scale?"*

**Voice:**
> *"Filtering a 10M list is O(n). If entries are sorted by timestamp — either via a TreeMap or a sorted List — I can binary-search the boundaries and slice the result in O(log n + k) where k is the size of the range."*

```java
// with TreeMap<Long, StockPrice>
NavigableMap<Long, StockPrice> pricesByTime;

List<StockPrice> getPricesInRange(long start, long end) {
    return new ArrayList<>(
        pricesByTime.subMap(start, true, end, true).values());
}
// O(log n) to find endpoints + O(k) to collect.
```

### Scenario 3 — Thread safety

**Interviewer:** *"Multiple threads may call `addPrice` and `getPriceChange` simultaneously. Is your code safe?"*

**Voice:**
> *"No — plain `ArrayList` is not thread-safe. Two threads calling `.add` concurrently can corrupt the internal array, or a reader iterating while a writer adds can throw `ConcurrentModificationException`. To fix, three options ranked by preference:"*

**Option 1 — `ConcurrentSkipListMap`** (if you switched to Option B / TreeMap above):
> *"Concurrent version of NavigableMap. Lock-free reads, fine-grained writes. My preferred choice for concurrent range queries."*

**Option 2 — `synchronized` methods:**
> *"Simple. Serializes all operations on the list. Fine for low contention; slow for high contention because reads block reads."*

**Option 3 — `ReentrantReadWriteLock`:**
> *"Multiple readers can hold the read lock simultaneously; writers hold exclusive write lock. Better than synchronized for read-heavy workloads."*

**Option 4 — `CopyOnWriteArrayList`:**
> *"Every write copies the whole underlying array. Reads are lock-free. Good for read-heavy + rare writes. BAD for high-frequency updates like a price stream."*

**Voice the recommendation:**
> *"For a live price stream — many concurrent writes and many concurrent reads — I'd use `ConcurrentSkipListMap` keyed on timestamp. That gives me O(log n) lock-free reads, O(log n) writes, safe under concurrency, and it enables the range-query optimization we just discussed."*

### What the interviewer listens for on Part 5
- You proposed **cached state** (running earliest/latest) before diving into fancy data structures.
- You knew `TreeMap` / `NavigableMap` and mentioned `subMap` / `firstEntry` / `lastEntry`.
- You correctly said `ArrayList` is not thread-safe and named `CopyOnWriteArrayList`, `synchronizedList`, or `ReentrantReadWriteLock`.
- You gave TRADE-OFFS, not just a menu of options.
- You RANKED your recommendation for the given scenario (streaming prices).

---

## FULL SOLUTION — all 4 code parts assembled

```java
import java.util.*;
import java.util.stream.*;

class Stock {
    String symbol;
    String name;
    Stock(String symbol, String name) { this.symbol = symbol; this.name = name; }
}

class StockPrice {
    Stock stock;
    long timestamp;
    int price;
    StockPrice(Stock stock, long timestamp, int price) {
        this.stock = stock; this.timestamp = timestamp; this.price = price;
    }
}

class StockPriceList {
    Stock stock;
    List<StockPrice> priceList = new ArrayList<>();

    StockPriceList(StockPrice stockPrice) {
        this.stock = stockPrice.stock;
        this.priceList.add(stockPrice);   // ← Part 1 fix
    }

    void addPrice(StockPrice stockPrice) { priceList.add(stockPrice); }

    int getMaxPrice() {
        return priceList.stream().mapToInt(p -> p.price).max().getAsInt();
    }

    // Part 2 — earliest / latest by timestamp (entries NOT ordered)
    int getPriceChange() {
        StockPrice earliest = priceList.stream()
            .min(Comparator.comparingLong(p -> p.timestamp)).get();
        StockPrice latest = priceList.stream()
            .max(Comparator.comparingLong(p -> p.timestamp)).get();
        return latest.price - earliest.price;
    }

    // Part 4 — max drawdown (chronological scan with running max)
    int getMaxDrawdown() {
        List<StockPrice> sorted = priceList.stream()
            .sorted(Comparator.comparingLong(p -> p.timestamp))
            .collect(Collectors.toList());
        int runningMax = Integer.MIN_VALUE, maxDrawdown = 0;
        for (StockPrice p : sorted) {
            runningMax = Math.max(runningMax, p.price);
            maxDrawdown = Math.max(maxDrawdown, runningMax - p.price);
        }
        return maxDrawdown;
    }
}

// Part 3 — cross-class container
class Portfolio {
    Map<String, StockPriceList> holdings = new HashMap<>();

    void add(StockPriceList spl) { holdings.put(spl.stock.symbol, spl); }

    String getBiggestGainer() {
        return holdings.entrySet().stream()
            .max(Comparator.comparingInt(e -> e.getValue().getPriceChange()))
            .get()
            .getKey();
    }
}
```

---

## Blank-editor practice protocol

**Round 1 (~60 min):** With this file open. Voice-code each part. Verify each test passes before moving on.

**Round 2 (~60 min):** File CLOSED. Type from scratch. Watch for:
- Part 1: missing `.add(stockPrice)` in constructor.
- Part 2: using `.get(0)` / `.get(size-1)` instead of Comparator by timestamp.
- Part 3: forgetting to REUSE `getPriceChange()` in `getBiggestGainer`.
- Part 4: not sorting first, or using naive `max - min` instead of chronological running-max scan.
- Part 5: know the vocabulary — `ConcurrentSkipListMap`, `subMap`, `runningMax`.

Target: **20 minutes for Parts 1-4 code** by end of Round 2. Part 5 is a 5-min conversation, no code.

---

## What "most likely" vs "guaranteed" means here

| Part | Confidence this exact question is asked | Confidence this pattern is asked |
|:----:|:---------------------------------------:|:--------------------------------:|
| 1 (constructor bug) | ⭐⭐⭐⭐ HIGH — you saw it | ⭐⭐⭐⭐⭐ VERY HIGH — Karat's signature |
| 2 (getPriceChange unordered) | ⭐⭐⭐ MEDIUM — v3-doc lists it | ⭐⭐⭐⭐ HIGH — Karat loves "unordered" traps |
| 3 (cross-class Portfolio) | ⭐⭐ LOW — pattern-based guess | ⭐⭐⭐⭐ HIGH — multi-class escalation is standard |
| 4 (max drawdown) | ⭐⭐ LOW — Citi-flavored guess | ⭐⭐⭐ MEDIUM — finance-domain algorithmic |
| 5 (design + threading discussion) | ⭐⭐⭐ MEDIUM — every Karat has a "how would you scale?" tail | ⭐⭐⭐⭐⭐ VERY HIGH — universal ending |

**What to internalize:** every possible replacement problem uses **at least 3 of these 5 skills**. Master them and any scenario Karat throws is composable from what you know.

---

## Follow-up questions the interviewer may ask

Have 1-sentence answers ready:

**Q: What if priceList is empty?**
A: `.max()`/`.min()` return `OptionalInt.empty()`; `.getAsInt()` throws `NoSuchElementException`. Robustness would use `.orElse(default)` or `.orElseThrow(...)`. Test cases don't hit this per contract.

**Q: What if multiple prices at same timestamp?**
A: `getPriceChange()` picks the first-encountered as min or max (deterministic based on iteration order). Could break ties by price, but no test requires this.

**Q: Performance?**
A: `getMaxPrice/getMinPrice/getAveragePrice`: O(n). `getPricesInRange`: O(n). `getPriceChange`: O(n) with 2 stream passes; O(n) with 1 pass if you inline. Space O(1) except `getPricesInRange` which is O(k) for the result.

**Q: Thread safety?**
A: Not thread-safe. `ArrayList` isn't, and mutating `priceList` while iterating in another thread → CME. If needed, `CopyOnWriteArrayList` for read-heavy, or `Collections.synchronizedList` + external sync during iteration.

**Q: What if the caller mutates the returned list from getPricesInRange?**
A: With `Collectors.toList()` (mutable), they can. With Java 16+ `.toList()` (unmodifiable), UnsupportedOperationException. Depends on desired contract.

**Q: How would you make Stock/StockPrice safer as data classes?**
A: Records (Java 16+). Immutable, equals+hashCode+toString auto-generated:
```java
record Stock(String symbol, String name) {}
record StockPrice(Stock stock, long timestamp, int price) {}
```

**Q: Currency / decimal precision for real money?**
A: `int` price is fine for whole cents. For fractional cents, `BigDecimal`. Never `double` for money.

---

[← 01_patterns_and_ds](./01_patterns_and_ds.md) · [→ 03_WORKBOOK_PROBLEMS.md](./03_WORKBOOK_PROBLEMS.md)
