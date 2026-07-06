# Mock 2 — Medium — E-commerce Orders

> **Duration:** 60 min interview + 20 min debrief
> **Difficulty:** Medium (backup — Monday morning warm-up or Sunday backup)
> **Read `README.md` in this folder before conducting.**

---

## Setup

Same as Mock 1. Notepad only, timer visible, water on hand.

Say: *"Mock Karat-style. 60 min in 4 phases. Talk out loud constantly. Ready?"*

---

## PHASE 1 — INTRO (2 min)

### SHOW TO CANDIDATE

*"You're interviewing for a backend engineer role on an e-commerce platform. Tell me briefly about your recent Java work."*

60-90 sec. Move on.

*"OK, 10 minutes rapid-fire. Starting now."*

---

## PHASE 2 — RAPID-FIRE (10 min, 6 questions)

### Q1 — What are the different uses of the `final` keyword?

**Expected:** 4 uses.
- `final` variable — cannot be reassigned (must be initialized once).
- `final` method — cannot be overridden by subclass.
- `final` class — cannot be extended (e.g. `String`, `Integer`).
- `final` parameter — cannot be reassigned inside the method.

**Bonus:** knows "effectively final" (Java 8+, needed for lambda / anonymous class capture).

**Grading:**
- [ ] Names at least 3 uses
- [ ] Bonus: mentions effectively final

---

### Q2 — What does the `static` keyword do?

**Expected:** Marks a member as belonging to the class rather than an instance. Static fields shared across all instances. Static methods can be called without an instance (but can't access instance fields / `this`). Also: static blocks (initializer), static nested class, `import static`.

**Grading:**
- [ ] Class vs instance distinction
- [ ] Static fields shared
- [ ] Bonus: static methods can't use `this`

---

### Q3 — Interface vs abstract class — when to use which?

**Expected:** Interface = contract, no implementation (before Java 8; default methods allowed 8+). Multiple interfaces can be implemented. Abstract class = partial implementation, can have state (fields), constructor, only single inheritance. Rule: prefer interface for capability, abstract class when you want to share code and state across a family.

**Bonus:** mentions Java 8+ default methods and static methods on interfaces.

**Grading:**
- [ ] Multiple inheritance of interface vs single of class
- [ ] State / constructor in abstract class
- [ ] Bonus: Java 8+ default methods

---

### Q4 — What's `try-with-resources`? Why use it?

**Expected:** Java 7+ feature. Syntax: `try (Resource r = ...) { }`. Ensures `close()` is called automatically on the resource (must implement `AutoCloseable`). Prevents resource leaks (files, sockets, DB connections). Cleaner than try/finally with manual `close()`. Suppressed exceptions from `close()` accessible via `Throwable.getSuppressed()`.

**Grading:**
- [ ] Names AutoCloseable
- [ ] Purpose: prevent resource leak / automatic close
- [ ] Bonus: mentions Java 7+ or suppressed exceptions

---

### Q5 — What's the Integer cache? Give an example.

**Expected:** Java caches boxed `Integer` values from `-128` to `127`. So `Integer.valueOf(100) == Integer.valueOf(100)` is `true` (same cached reference), but `Integer.valueOf(200) == Integer.valueOf(200)` is `false` (two different boxed objects). Autoboxing (`Integer i = 100;`) uses the cache. This is why you should use `.equals()` for boxed values, not `==`.

**Grading:**
- [ ] Names the range
- [ ] Explains why == can misbehave
- [ ] Bonus: mentions autoboxing NPE case

---

### Q6 — Give an example of an autoboxing bug.

**Expected:** Common cases:
- `Integer i = null; int j = i;` → `NullPointerException` on unbox.
- Ternary: `Integer x = flag ? 1 : null;` → NPE on unbox in some contexts.
- Comparing two boxed Integers with `==` at values > 127.
- Using boxed types as `Map<Integer, ...>` keys and mixing with int primitives → hashCode issues (rare).

**Grading:**
- [ ] Correct explanation of one case
- [ ] Bonus: names the exception class

---

### End of rapid-fire

**Say:** *"OK, 10 min for the debug snippet. Starting now."*

Reset timer to **10 minutes**.

---

## PHASE 3 — DEBUG SNIPPET (10 min)

### SHOW TO CANDIDATE

```java
public class OrderProcessor {
    public static String getShippingLabel(Integer orderPriority) {
        String label;
        switch (orderPriority) {
            case 1:
                label = "STANDARD";
            case 2:
                label = "PRIORITY";
                break;
            case 3:
                label = "OVERNIGHT";
                break;
            default:
                label = "UNKNOWN";
        }
        return label;
    }
}
```

*"A test asserts that `getShippingLabel(1)` returns `\"STANDARD\"`. The test fails and instead returns `\"PRIORITY\"`. Find the bug and fix it. What other bug lurks in this method that isn't caught by that test?"*

### Expected bug #1 (found by the test)

**Missing `break` in `case 1`.** Falls through to `case 2`, overwrites `label = "PRIORITY"`.

**Fix:**
```java
case 1:
    label = "STANDARD";
    break;   // <-- ADD THIS
```

### Expected bug #2 (bonus)

**`getShippingLabel(null)`** → NPE on `switch(orderPriority)` because switch unboxes the `Integer`. Not caught by the given test.

**Fix options:**
- Null check at start.
- Use primitive `int` if nulls not expected.
- Handle in default branch (can't — the NPE happens before switch).

### Hints

- **2 min stuck on bug #1:** *"Look at what happens when you enter `case 1`."*
- **5 min stuck:** *"What does execution fall through to if there's no break?"*

### Grading

- [ ] Found the fall-through bug in <3 min
- [ ] Named "switch fall-through" or "missing break" explicitly
- [ ] Found the null-unboxing bug (BONUS, harder to see)
- [ ] Voiced why unboxing crashes

### End of debug

**Say:** *"OK, 35 minutes for the main problem. 3 parts. Ready?"*

Reset timer to **35 minutes**.

---

## PHASE 4 — MULTI-PART LADDER (35 min)

### SHOW TO CANDIDATE

*"You're building an order aggregation service for an e-commerce site. Classes:"*

```java
class Order {
    String orderId;
    String customerId;
    double totalAmount;
    String status;   // "PAID" or "PENDING" or "REFUNDED"

    Order(String orderId, String customerId, double totalAmount, String status) {
        this.orderId = orderId;
        this.customerId = customerId;
        this.totalAmount = totalAmount;
        this.status = status;
    }
}

class OrderAggregator {
    List<Order> orders = new ArrayList<>();

    void add(Order o) {
        orders.add(o);
    }

    // Bug is in here
    double totalPaidRevenue() {
        return orders.stream()
                     .filter(o -> o.status == "PAID")
                     .mapToDouble(o -> o.totalAmount)
                     .sum();
    }
}
```

---

### Part 1 (5-7 min) — Fix the bug

*"A test asserts that a list with two PAID orders of \$100 and \$50 returns 150.0. Instead it returns 0.0. Find and fix."*

**Expected bug:** `o.status == "PAID"` uses `==` on Strings — reference comparison. If the "PAID" string in the Order wasn't a literal (e.g. read from JSON, DB, or `new String("PAID")`), the reference won't match the literal "PAID" in this code.

**Expected fix:**
```java
.filter(o -> "PAID".equals(o.status))
```

Note the `"PAID".equals(...)` pattern (avoids NPE if status is null).

**Grading:**
- [ ] Names `==` vs `.equals()` for Strings
- [ ] Uses `"PAID".equals(o.status)` (null-safe form) — BONUS
- [ ] Explains WHY (String pool, non-literal sources)

---

### Part 2 (10-12 min) — Add a method

*"Add `Map<String, Double> revenuePerCustomer()` that returns the total PAID revenue per customer."*

**Expected solution:**
```java
Map<String, Double> revenuePerCustomer() {
    return orders.stream()
        .filter(o -> "PAID".equals(o.status))
        .collect(Collectors.groupingBy(
            o -> o.customerId,
            Collectors.summingDouble(o -> o.totalAmount)));
}
```

**Hints:**
- **3 min stuck:** *"How do you group by a field in Streams?"*
- **6 min stuck:** *"`Collectors.groupingBy` takes a downstream collector."*

**Grading:**
- [ ] Filters to PAID first (or discusses whether to)
- [ ] Uses `groupingBy` with `summingDouble`
- [ ] Handles the mapping correctly
- [ ] Voiced O(n) complexity

---

### Part 3 (12-15 min) — Extension

*"Add `List<String> topSpendersAboveThreshold(double threshold)` that returns customer IDs whose total PAID revenue exceeds `threshold`, sorted by revenue descending."*

**Expected solution:**
```java
List<String> topSpendersAboveThreshold(double threshold) {
    Map<String, Double> revenues = revenuePerCustomer();  // reuse Part 2

    return revenues.entrySet().stream()
        .filter(e -> e.getValue() > threshold)
        .sorted(Map.Entry.<String, Double>comparingByValue().reversed())
        .map(Map.Entry::getKey)
        .collect(Collectors.toList());
}
```

**Follow-up if they finish early:**
*"Any concerns with using `double` for money?"*

**Expected:** Yes — floating-point rounding errors. `0.1 + 0.2 != 0.3`. Use `BigDecimal` for financial calculations. Reveal how comparisons like `>` and `==` are unreliable.

**Grading:**
- [ ] Reuses Part 2 method (senior signal — DRY)
- [ ] Correct filter + sort + map
- [ ] Voiced Big-O
- [ ] Bonus: raises the `double`-for-money concern

---

### End of Phase 4

**Say:** *"5 min for your questions."*

---

## PHASE 5 — Q&A (5 min)

Standard. Improvise.

---

## FINAL GRADING RUBRIC

| Signal | 1-5 | Notes |
|--------|:---:|-------|
| Communication (talk out loud) | | |
| Rapid-fire accuracy (6 Qs) | | |
| Debug: found fall-through fast | | |
| Debug: found null-unbox bonus | | |
| Ladder Part 1 (==vs.equals for Strings) | | |
| Ladder Part 2 (groupingBy + summingDouble) | | |
| Ladder Part 3 (chain + BigDecimal awareness) | | |
| Complexity voiced unprompted | | |
| Recovery from wrong answers | | |
| Panic control | | |

**Verdict:** PASS · BORDERLINE · NEEDS WORK

---

## DEBRIEF — same 7 prompts as Mock 1

1. Confidence 1-10?
2. What went well?
3. What was rocky?
4. Any panic moment?
5. Share findings.
6. ONE thing to review?
7. Energy check?

---

**Total:** ~80 min. Do not exceed 90 min.
