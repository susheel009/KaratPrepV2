# 03 — Most-Asked Debug Snippets per Gemini (Top 10, With Sources)

> Ranked by frequency in Gemini's aggregation of Reddit, LeetCode Discuss, Blind, Glassdoor over the last 12 months. Every entry has source + date + WebSearch note where I independently verified.

---

## #1 — `ConcurrentModificationException` while iterating

**Source:** LeetCode Discuss / Blind — March 2026 — ~14 reports.
**Verified:** [WS] classic Java trap, appears in nearly every Java interview corpus.

```java
public void removeEvens(List<Integer> numbers) {
    for (Integer num : numbers) {
        if (num % 2 == 0) {
            numbers.remove(num);
        }
    }
}
```

**Compiles?** Yes.
**Output.** Throws `java.util.ConcurrentModificationException` on the next iteration after removal (often, but not always — the check is implementation-defined and can also produce silently-wrong results).
**Mechanism.** Enhanced `for` uses an `Iterator` under the hood. The iterator has a `modCount` snapshot; every structural modification to the collection increments `list.modCount`. On `next()`, the iterator compares snapshot vs current — mismatch throws CME. This is a **fail-fast** guard — meant to catch bugs, not to prevent races.

**Fix — three options.**

**(A) Iterator.remove():**
```java
Iterator<Integer> it = numbers.iterator();
while (it.hasNext()) {
    if (it.next() % 2 == 0) it.remove();
}
```

**(B) removeIf (Java 8+, cleanest):**
```java
numbers.removeIf(n -> n % 2 == 0);
```

**(C) Collect-and-remove afterward:**
```java
List<Integer> toRemove = numbers.stream().filter(n -> n%2==0).toList();
numbers.removeAll(toRemove);
```

**Trap follow-up.** `Integer` autoboxing — `numbers.remove(num)` where `num` is `Integer` calls `remove(Object)` (removes by value). But `numbers.remove(2)` where `2` is `int` calls `remove(int index)` — removes by INDEX. Ambiguity trap.

---

## #2 — Pass-by-value object reassignment

**Source:** Reddit `r/JavaProgramming` — February 2026 — ~11 reports.

```java
class Node { String name; }

public class Main {
    public static void main(String[] args) {
        Node node = new Node();
        node.name = "Citi";
        modifyNode(node);
        System.out.println(node.name);
    }

    static void modifyNode(Node n) {
        n = new Node();
        n.name = "Karat";
    }
}
```

**Compiles?** Yes.
**Output.** `Citi`.
**Mechanism.** Java is **strictly pass-by-value.** For object types, the *value* passed is a copy of the reference. Inside `modifyNode`, `n` is a LOCAL copy of the reference. Reassigning `n = new Node()` changes ONLY the local copy — the caller's `node` still points to the original object.

**Contrast: MUTATING the object through the passed reference DOES affect the caller:**
```java
static void mutateNode(Node n) {
    n.name = "Karat";   // caller sees "Karat" — same object, just modified
}
```

**Follow-up.** *"How would you get the caller to see 'Karat' via reassignment?"* Return the new node, or use an array/AtomicReference container.

---

## #3 — Thread `run()` vs `start()`

**Source:** Glassdoor — January 2026 — ~9 reports.

```java
public class BackgroundTask implements Runnable {
    public void run() {
        System.out.println("Processing in: " + Thread.currentThread().getName());
    }

    public static void main(String[] args) {
        Thread t = new Thread(new BackgroundTask());
        t.run();   // BUG: should be t.start()
    }
}
```

**Compiles?** Yes.
**Output.** `Processing in: main`
**Mechanism.** `t.start()` creates a new OS thread and invokes `run()` on it. `t.run()` calls the method **synchronously on the calling thread** — no new thread. The candidate wanted async execution but got synchronous.

**Fix.**
```java
t.start();   // → "Processing in: Thread-0" (or similar)
```

**Follow-up.** *"What if we call `t.start()` twice?"* Throws `IllegalThreadStateException` — a `Thread` object can be started at most once.

---

## #4 — Missing `hashCode()` with overridden `equals()` in `HashMap`

**Source:** Blind — May 2026 — ~8 reports. **This trap directly matches Q3 in the Phase 1 ranked list.**

```java
class AccountKey {
    int id;
    AccountKey(int id) { this.id = id; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof AccountKey)) return false;
        return this.id == ((AccountKey) o).id;
    }
    // MISSING hashCode()
}

public class Test {
    public static void main(String[] args) {
        Map<AccountKey, Integer> map = new HashMap<>();
        map.put(new AccountKey(1), 100);
        System.out.println(map.get(new AccountKey(1)));
    }
}
```

**Compiles?** Yes.
**Output.** `null`.
**Mechanism.** `HashMap.put` uses `hashCode()` to pick the bucket. `HashMap.get` uses `hashCode()` to find the bucket, then `equals()` to find the entry within it. Without an override, `AccountKey` inherits `Object.hashCode()` — identity-based. Two `new AccountKey(1)` instances have DIFFERENT identity hashes → different buckets → `get` looks in the wrong bucket, returns `null`.

**Fix.**
```java
@Override
public int hashCode() {
    return Objects.hash(id);
}
```

**Follow-up.** *"Contract rules?"* Equal objects MUST have equal hash codes; unequal objects MAY have same hash code (collisions legal but hurt performance). Also: reflexive, symmetric, transitive, consistent.

---

## #5 — `finally` block overriding return value

**Source:** Reddit `r/cscareerquestions` — April 2026 — ~7 reports.

```java
public int calculateStatus() {
    try {
        return 1;
    } catch (Exception e) {
        return 2;
    } finally {
        return 3;
    }
}
```

**Compiles?** Yes (with a warning on modern compilers).
**Output (return value).** `3`.
**Mechanism.** `finally` executes AFTER the `return` expression is evaluated but BEFORE the return actually completes. A `return` in `finally` OVERRIDES any return/throw from the try or catch — silently. Any exception thrown in try is also swallowed.

**Rule.** **Never `return` from `finally`.** Use it only for cleanup. Same for `throw`.

**Follow-up trap variant.**
```java
public int fn() {
    int x = 0;
    try { x = 1; return x; }
    finally { x = 2; }   // no return — x is captured at time of return statement
}
// returns 1 (not 2). Return value is snapshotted before finally runs.
```

---

## #6 — Autoboxing NullPointerException

**Source:** LeetCode Discuss — December 2025 — ~6 reports.

```java
public class Calculator {
    private static Integer defaultMultiplier;   // null

    public static void main(String[] args) {
        int result = multiply(5);
        System.out.println(result);
    }

    public static int multiply(int value) {
        return value * defaultMultiplier;   // BUG
    }
}
```

**Compiles?** Yes.
**Output.** Throws `java.lang.NullPointerException` at `value * defaultMultiplier`.
**Mechanism.** `defaultMultiplier` is `Integer` and never initialised → null. To evaluate `value * defaultMultiplier`, Java must unbox `defaultMultiplier` via `.intValue()` → NPE on null.

**Fix — several options depending on intent:**
- Init the field: `private static Integer defaultMultiplier = 1;`
- Use primitive: `private static int defaultMultiplier = 1;`
- Guard: `return defaultMultiplier == null ? 0 : value * defaultMultiplier;`

---

## #7 — String immutability trap

**Source:** Glassdoor — February 2026 — ~5 reports.

```java
public class Main {
    public static void main(String[] args) {
        String company = "citi bank";
        company.toUpperCase();
        company.replace("bank", "group");
        System.out.println(company);
    }
}
```

**Compiles?** Yes.
**Output.** `citi bank`.
**Mechanism.** `String` is immutable. Every "mutation" method returns a NEW string. Here the return values are discarded — the original string is unchanged. Common confusion for developers coming from Python where strings are also immutable but explicit reassignment is required.

**Fix.**
```java
company = company.toUpperCase();
company = company.replace("BANK", "GROUP");   // note: chain from previous result!
System.out.println(company);   // "CITI GROUP"
```

Or chained:
```java
String result = company.toUpperCase().replace("BANK", "GROUP");
```

---

## #8 — Overloading `equals()` instead of overriding

**Source:** Blind — November 2025 — ~5 reports.

```java
class Trade {
    int tradeId;
    Trade(int tradeId) { this.tradeId = tradeId; }

    // BUG: This OVERLOADS. Parameter is Trade, not Object → not an @Override
    public boolean equals(Trade other) {
        return this.tradeId == other.tradeId;
    }
}

public class Main {
    public static void main(String[] args) {
        List<Trade> trades = new ArrayList<>();
        trades.add(new Trade(123));
        System.out.println(trades.contains(new Trade(123)));
    }
}
```

**Compiles?** Yes.
**Output.** `false`.
**Mechanism.** `List.contains(Object)` calls `equals(Object)` on each element. The class defines `equals(Trade)` — an OVERLOAD, not an OVERRIDE. `Object`'s `equals(Object)` (identity) is used instead → two `new Trade(123)` are different objects → false.

**Fix.**
```java
@Override
public boolean equals(Object o) {
    if (this == o) return true;
    if (!(o instanceof Trade)) return false;
    return this.tradeId == ((Trade) o).tradeId;
}
@Override
public int hashCode() { return Objects.hash(tradeId); }
```

**Lesson.** Always use `@Override`. The compiler catches this mistake:
```java
@Override
public boolean equals(Trade other) { ... }   // COMPILE ERROR: no override
```

---

## #9 — Unreachable catch block

**Source:** Reddit `r/JavaProgramming` — October 2025 — ~4 reports.

```java
import java.io.*;

public class FileParser {
    public void parse() {
        try {
            FileReader fr = new FileReader("data.txt");
            fr.read();
        } catch (Exception e) {
            System.out.println("General error");
        } catch (IOException e) {   // BUG
            System.out.println("IO Error");
        }
    }
}
```

**Compiles?** **No.** *"Unreachable catch block for IOException. It is already handled by the catch block for Exception."*
**Mechanism.** Catch blocks are tested in order. `Exception` is a supertype of `IOException`, so the first `catch` already handles all IOExceptions. The second is dead code — compiler rejects it.

**Fix.** Order specific-to-general:
```java
try {
    ...
} catch (IOException e) { ... }
  catch (Exception e) { ... }
```

Or use multi-catch (Java 7+):
```java
} catch (IOException | RuntimeException e) { ... }
```

---

## #10 — Static vs instance initialization order

**Source:** LeetCode Discuss — June 2026 — ~4 reports.

```java
class AppConfig {
    static { System.out.print("1 "); }   // static initializer

    { System.out.print("2 "); }           // instance initializer

    public AppConfig() { System.out.print("3 "); }
}

public class Main {
    public static void main(String[] args) {
        AppConfig config = new AppConfig();
    }
}
```

**Compiles?** Yes.
**Output.** `1 2 3 ` (with trailing space each).
**Mechanism.**
1. Class is loaded → static initializer runs ONCE. Prints `1 `.
2. `new AppConfig()` triggers instance initialization:
   - Instance initializer runs BEFORE constructor body. Prints `2 `.
   - Constructor body runs. Prints `3 `.

**Variant.** Second call: `new AppConfig();` prints `2 3` only (static already ran).

**With inheritance:** parent static → child static → parent instance init → parent constructor → child instance init → child constructor.

---

## Bonus verified pattern from WebSearch — Karat "40%+ HashMap/frequency counting"

WebSearch confirmed that hash-map + frequency-counting problems are ~40%+ of Karat coding phase. This isn't a debug snippet but signals what to drill.

For debug snippets specifically, WebSearch confirmed:
- `==` vs `.equals()` is universally-reported Karat trap.
- `hashCode`/`equals` contract is universally-reported Karat trap.
- ConcurrentModificationException is universally-reported.
- The `run()` vs `start()` trap is documented in multiple Karat guides.

---

[← 02_WORKBOOK_QUESTIONS](./02_WORKBOOK_QUESTIONS.md) · [→ 04_concepts_prioritized.md](./04_concepts_prioritized.md)
