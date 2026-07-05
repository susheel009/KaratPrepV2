# 01 — Stock Price Ladder (VERBATIM from v3 doc) — 5 Parts

> **Source of truth:** `v3/StockPrice_Interview_Question.docx`, Section 2. Deloitte→Citi Karat prep material.
> **This is likely your actual problem.** Drill until you can write from blank editor in under 20 minutes.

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

## Part 2 — Implement `getMinPrice()`

### Required test (from v3 doc)
```java
StockPrice sp2 = new StockPrice(apple, 2000L, 200);
StockPrice sp3 = new StockPrice(apple, 3000L, 100);

StockPriceList list = new StockPriceList(sp1);
list.addPrice(sp2);
list.addPrice(sp3);

Assert.assertEquals(100, list.getMinPrice());
```

### Implementation — mirror `getMaxPrice`
```java
int getMinPrice() {
    return priceList.stream()
        .mapToInt(p -> p.price)
        .min()
        .getAsInt();
}
```

**Verbally trace it aloud:**
> *"Prices are 150, 200, 100. IntStream min → 100. assertEquals(100, 100) → passes."*

### Robustness (mention but only add if asked)
`.min()` returns `OptionalInt` — if the list is empty, `.getAsInt()` throws `NoSuchElementException`. Mirror the shape of `getMaxPrice` so behavior is consistent.

---

## Part 3 — Implement `getAveragePrice()`

### Required test
```java
StockPriceList list = new StockPriceList(sp1);  // price 150
list.addPrice(sp2);                              // price 200
list.addPrice(sp3);                              // price 100

Assert.assertEquals(150, list.getAveragePrice());
```

### Contract details
- Return type is `int` (the assertion compares to `150`).
- **Rounded DOWN** to an int, per v3 doc.

### Implementation
```java
int getAveragePrice() {
    return (int) priceList.stream()
        .mapToInt(p -> p.price)
        .average()
        .getAsDouble();
}
```

**Verbally trace:**
> *"Prices: 150, 200, 100. Sum 450. Count 3. Average 150.0. Cast to int → 150."*

### Why cast, not `Math.floor` or division?
- `(int)` cast of a double truncates toward zero — same as `Math.floor` for positive numbers.
- For negative numbers, cast and `Math.floor` differ (`(int) -1.5` = -1, `Math.floor(-1.5)` = -2). Prices are non-negative here → cast is fine.

### Robustness (if asked)
Handle empty list explicitly:
```java
int getAveragePrice() {
    OptionalDouble avg = priceList.stream()
        .mapToInt(p -> p.price)
        .average();
    return (int) avg.orElse(0);
}
```

But: v3 doc says test cases are correct. Test never calls this on empty list, so bare version passes.

---

## Part 4 — Implement `getPricesInRange(startTime, endTime)`

### Required test
```java
StockPrice sp4 = new StockPrice(apple, 4000L, 175);

StockPriceList list = new StockPriceList(sp1);   // ts 1000
list.addPrice(sp2);                               // ts 2000
list.addPrice(sp3);                               // ts 3000
list.addPrice(sp4);                               // ts 4000

List<StockPrice> range = list.getPricesInRange(1000L, 2000L);
Assert.assertEquals(2, range.size());
```

### Contract — inclusive on both ends
`ts` in `[startTime, endTime]`. So 1000 and 2000 both included → returns [sp1, sp2] → size 2.

### Implementation
```java
List<StockPrice> getPricesInRange(long startTime, long endTime) {
    return priceList.stream()
        .filter(p -> p.timestamp >= startTime && p.timestamp <= endTime)
        .collect(Collectors.toList());
    // Java 16+: .toList();  — but that's UNMODIFIABLE; use only if caller doesn't need to mutate
}
```

**Verbally trace:**
> *"sp1 ts=1000: 1000 >= 1000 && 1000 <= 2000 → keep. sp2 ts=2000: keep. sp3 ts=3000: reject. sp4 ts=4000: reject. Result [sp1, sp2]. Size 2."*

### Edge cases (mention but don't over-engineer)
- Empty list → empty result.
- `start > end` → empty result (correct behavior of filter, not an error).
- Null bounds → filter throws NPE on comparison. Could add explicit null check if defensive coding is expected.

### Alternative — for-loop (also acceptable if streams feel wobbly)
```java
List<StockPrice> getPricesInRange(long startTime, long endTime) {
    List<StockPrice> result = new ArrayList<>();
    for (StockPrice p : priceList) {
        if (p.timestamp >= startTime && p.timestamp <= endTime) {
            result.add(p);
        }
    }
    return result;
}
```

Both are equally acceptable. Stream shows fluency; for-loop shows clarity. Choose whichever you can type without hesitation.

---

## Part 5 — Implement `getPriceChange()`

### Required test
```java
StockPriceList list = new StockPriceList(sp1);   // ts 1000, price 150
list.addPrice(sp2);                               // ts 2000, price 200
list.addPrice(sp3);                               // ts 3000, price 100

Assert.assertEquals(-50, list.getPriceChange());
```

### Contract — from v3 doc
> *"Returns the difference between the price at the latest timestamp and the price at the earliest timestamp. Note: entries are NOT guaranteed to be added in chronological order."*

**Key trap.** You cannot assume `priceList.get(0)` is earliest or `.get(size-1)` is latest. Must find them by timestamp.

### Implementation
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
> *"Timestamps: 1000, 2000, 3000. Min ts is 1000 (sp1, price 150). Max ts is 3000 (sp3, price 100). Change = 100 - 150 = -50. Matches assertion."*

### Why not sort?
Sorting is O(n log n); two min/max passes is O(n). Also mutating the list would be a side-effect surprise.

### Alternative — one pass tracking two variables (most efficient)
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

O(n) time, O(1) space, one pass. Voice: *"This is O(n) — one pass tracking min and max timestamps and their prices."*

### Edge cases
- One entry → earliest == latest → change = 0. Correct.
- Two entries same timestamp → whichever comes first in iteration "wins" for min/max — deterministic but arbitrary. Interviewer usually doesn't test this.
- Empty list → `.min().get()` on empty stream throws `NoSuchElementException`. Same as `getMinPrice`. Not tested per contract.

---

## FULL SOLUTION — all 5 parts in one file

```java
import java.util.*;
import java.util.stream.*;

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
        this.priceList.add(stockPrice);   // Part 1 fix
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

    // Part 2
    int getMinPrice() {
        return priceList.stream()
            .mapToInt(p -> p.price)
            .min()
            .getAsInt();
    }

    // Part 3
    int getAveragePrice() {
        return (int) priceList.stream()
            .mapToInt(p -> p.price)
            .average()
            .getAsDouble();
    }

    // Part 4
    List<StockPrice> getPricesInRange(long startTime, long endTime) {
        return priceList.stream()
            .filter(p -> p.timestamp >= startTime && p.timestamp <= endTime)
            .collect(Collectors.toList());
    }

    // Part 5
    int getPriceChange() {
        StockPrice earliest = priceList.stream()
            .min(Comparator.comparingLong(p -> p.timestamp))
            .get();
        StockPrice latest = priceList.stream()
            .max(Comparator.comparingLong(p -> p.timestamp))
            .get();
        return latest.price - earliest.price;
    }
}
```

---

## Blank-editor practice protocol

You should type this out from scratch, no reference, **twice on Sunday afternoon** (Study 2 in the strategy).

**Round 1 (~90 min):** With this file open. Type once, run each test, verify each part. Don't move to Part N+1 until Part N passes.

**Round 2 (~90 min):** File CLOSED. Type again. See what you forget. Common forgets:
- `.add(stockPrice)` in the Part 1 constructor.
- `Collectors.toList()` when using older Java (Java 16+ `.toList()` returns unmodifiable).
- Cast to `int` in Part 3.
- `Comparator.comparingLong` not `.comparing` for the `long timestamp` type.

Time yourself. Target: **20 minutes total for all 5 parts** by the end of Round 2. Interview budget is 35 min including reading + testing.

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

[← 00_README](./00_README.md) · [→ 02_WORKBOOK_PROBLEMS.md](./02_WORKBOOK_PROBLEMS.md)
