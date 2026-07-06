# 02 — Actual Interview Questions (VERBATIM from v3 doc)

> **Source of truth:** `v3/StockPrice_Interview_Question.docx`. These are the exact questions used in the Deloitte→Citi Karat prep material — the closest thing you have to what you'll be asked.

---

## Question 1 — Interface Instantiation

### Verbatim prompt from the doc
> *"The following code does not compile. Identify the issue and fix it."*

```java
interface PriceFormatter {
    String format(int price);
}

class StockPriceDisplay {
    PriceFormatter formatter;

    StockPriceDisplay() {
        this.formatter = new PriceFormatter();
    }

    String display(int price) {
        return formatter.format(price);
    }
}
```

### 3-step answer

**Step 1 — Compiles?** **No.** Compile error on `new PriceFormatter()`.

**Step 2 — Error message.** *"`PriceFormatter` is abstract; cannot be instantiated"* (or similar wording depending on javac version).

**Step 3 — Mechanism.** `PriceFormatter` is an **interface**. Interfaces have no constructor and no fields (other than implicit `public static final` constants) — they're a contract, not a class. You cannot `new` an interface. You must either:
1. Provide a concrete class that `implements PriceFormatter`.
2. Provide an anonymous class implementation.
3. Provide a **lambda** (Java 8+) — since `PriceFormatter` is a *functional interface* (single abstract method).

### Fix — three options, all valid

**Option A — Lambda (most idiomatic Java 8+):**
```java
StockPriceDisplay() {
    this.formatter = price -> "$" + price;   // formatter is a lambda
}
```

**Option B — Anonymous class:**
```java
StockPriceDisplay() {
    this.formatter = new PriceFormatter() {
        @Override
        public String format(int price) {
            return "$" + price;
        }
    };
}
```

**Option C — Named concrete class:**
```java
class DollarFormatter implements PriceFormatter {
    @Override public String format(int price) { return "$" + price; }
}

// then:
StockPriceDisplay() {
    this.formatter = new DollarFormatter();
}
```

**Option D — Inject via constructor (best design):**
```java
StockPriceDisplay(PriceFormatter formatter) {
    this.formatter = formatter;
}
// Caller decides the formatting strategy. This is Dependency Injection.
```

### What the interviewer listens for
- You correctly name it a **compile error**, not a runtime error.
- You use precise vocabulary: "cannot instantiate an interface", "functional interface", "lambda", "anonymous class".
- If time allows: mention Option D as the cleanest design (Strategy pattern / DI).
- You DO NOT modify the test (it's the caller's expectation).

### Cross-links
- [Interface vs abstract class](../Phase1_Rapidfire/02_java_core.md#interface-vs-abstract-class--when-to-use-which)
- [Functional interfaces + lambdas](../Phase1_Rapidfire/05_streams_optional.md)

---

## Question 2 — Integer Comparison / Autoboxing Cache

### Verbatim prompt from the doc
> *"The following code compiles and runs. The first test case prints true, but the second prints false. Identify and fix the bug."*

```java
class StockAlert {
    Integer threshold;

    StockAlert(Integer threshold) {
        this.threshold = threshold;
    }

    boolean isAtThreshold(Integer currentPrice) {
        return currentPrice == threshold;
    }
}

// Test 1 — prints true
StockAlert alert1 = new StockAlert(100);
System.out.println(alert1.isAtThreshold(100));

// Test 2 — prints false
StockAlert alert2 = new StockAlert(150);
System.out.println(alert2.isAtThreshold(150));
```

### 3-step answer

**Step 1 — Compiles?** Yes.

**Step 2 — Output.**
- Test 1: `true`
- Test 2: `false`
- Bug: `false` should be `true` — both should print `true` (a threshold of 150 IS at 150).

**Step 3 — Mechanism.**
- Both `threshold` and `currentPrice` are `Integer` (boxed).
- `==` on objects compares **reference identity**, not value.
- Java autoboxing caches `Integer` instances for values `-128..127` (JLS 5.1.7). When you write `Integer x = 100;`, the JVM returns the shared cached `Integer` instance for 100.
- **Test 1: 100 is inside the cache.** Both `threshold` (100) and `currentPrice` (100) refer to the SAME cached `Integer` object. `==` → true. Accidentally works.
- **Test 2: 150 is outside the cache.** Autoboxing allocates two DIFFERENT `Integer` objects. `==` → false.

### Fix — three options

**Option A — Use `.equals()` (idiomatic, correct):**
```java
boolean isAtThreshold(Integer currentPrice) {
    return currentPrice.equals(threshold);
    // or Objects.equals(currentPrice, threshold) for null safety
}
```

**Option B — Unbox to primitives (also correct, faster for hot code):**
```java
boolean isAtThreshold(Integer currentPrice) {
    return currentPrice.intValue() == threshold.intValue();
    // OR (auto-unbox):
    // return (int) currentPrice == (int) threshold;
}
```

**Option C — Change field/param type to `int` (defensible if null makes no sense):**
```java
class StockAlert {
    int threshold;   // primitive
    StockAlert(int threshold) { this.threshold = threshold; }
    boolean isAtThreshold(int currentPrice) {
        return currentPrice == threshold;   // primitive comparison — correct
    }
}
```

### What the interviewer listens for
- **Exact term:** *"Integer cache"* or *"autoboxing cache"*.
- **Exact range:** `-128 to 127` inclusive.
- **Vocabulary:** *"reference identity"* vs *"value equality"*.
- You DON'T just say "use equals" — you EXPLAIN why `==` accidentally worked for 100 and failed for 150.
- Bonus: mention `Objects.equals(a, b)` if null-safety is a concern.

### Follow-up questions likely
- *"Why -128 to 127?"* → JLS 5.1.7 default. Configurable via `-XX:AutoBoxCacheMax=N`. Almost never done.
- *"What if the input is null?"* → `.equals()` on null throws NPE. Use `Objects.equals(a, b)` for null-safety.
- *"Would this trap show up with Long? Double?"* → `Long` has the same cache. `Double` and `Float` do NOT cache (no default cache). `Boolean.TRUE`/`FALSE` are shared. `Byte` covers the full byte range. `Character` cache covers `0..127` (the ASCII range).

### Cross-links
- [Rank 2 in Phase 1](../Phase1_Rapidfire/01_MOST_ASKED_QUESTIONS.md#rank-2----vs-equals--integer-cache--string-pool)
- [`==` vs `equals` depth](../Phase1_Rapidfire/03_collections.md#equals--hashcode--full-contract)

---

## Your remembered "3 nested DTOs" ladder bug

You told me: *"3 nested DTO objects, one error — the list in the last DTO (which utilizes the previous one AND has nested 1st DTO in it) is NOT added in constructor, unit test is failing, need to make the failing unit test pass first."*

**This description exactly matches Part 1 of the v3 doc's Section 2 stock ladder:**

```java
class StockPriceList {
    Stock stock;
    List<StockPrice> priceList = new ArrayList<>();

    StockPriceList(StockPrice stockPrice) {
        this.stock = stockPrice.stock;
        // BUG: priceList.add(stockPrice) is MISSING here
    }
    // ...
}
```

The full 5-part solution is in **[Phase 3 Multipart / 01_STOCK_PRICE_LADDER.md](../Phase3_Multipart/02_STOCK_PRICE_LADDER.md)** — this is the *big* problem (35-min Phase 3 ladder), not a Phase 2 snippet. But mentally file it under Phase 2 as well because Part 1 alone is a "find and fix the failing test" bug of the same shape as Question 1 and Question 2.

**Key takeaway on this bug:** the constructor stores `this.stock = stockPrice.stock;` but forgets to add `stockPrice` itself to `priceList`. Then `getMaxPrice()` calls `.max().getAsInt()` on an empty stream → `NoSuchElementException`. Fix:

```java
StockPriceList(StockPrice stockPrice) {
    this.stock = stockPrice.stock;
    this.priceList.add(stockPrice);   // <-- add this line
}
```

Go to [`Phase3_Multipart/02_STOCK_PRICE_LADDER.md`](../Phase3_Multipart/02_STOCK_PRICE_LADDER.md) for the full 5-part ladder.

---

[← 01_concepts_prioritized](./01_concepts_prioritized.md) · [→ 03_WORKBOOK_QUESTIONS.md](./03_WORKBOOK_QUESTIONS.md)
