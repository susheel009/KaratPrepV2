# Phase 2 — Debugging Question Bank

[← Phase README](./00_README.md) · [Concepts](./01_concepts.md) · [Solutions →](./03_solutions.md) · [Cheat sheet](./04_cheat_sheet.md)

> **Questions only.** For every snippet, answer in three beats: **Compiles?** → **Output / Exception (exact class)** → **Mechanism.** Then check [`03_solutions.md`](./03_solutions.md).
>
> **Golden rule:** the test cases are correct — fix the *production* code, not the tests.

## Provenance legend

| Tag | Meaning |
|-----|---------|
| 🔴 **Past Interview** | Reported from real Karat screens. Sub-source: `Citi Karat prep doc` or `Citi Karat workbook`. |
| 🟡 **Sample** | Practice. Sub-source: `community most-asked` (Reddit / Blind / Glassdoor / LeetCode Discuss) or `fresh sample`. |

---

## Part A — Runnable "predict the output" drills

These snippets **compile and run**. Open the driver file, predict each printed line, then run it to check (`javac X.java && java X`). Full explanations in [`03_solutions.md`](./03_solutions.md).

### A1 · Equality & boxing → [`java/EqualityAndBoxing.java`](./java/EqualityAndBoxing.java)
| # | Predict | Provenance |
|:-:|---------|------------|
| 1 | `Integer 127==127` vs `128==128` | 🔴 Citi Karat prep doc |
| 2 | `Long 127==127` vs `128==128` | 🟡 fresh sample |
| 3 | `"hello"=="hello"`, `=="new String"`, `.equals`, `.intern()` | 🔴 Citi Karat workbook |
| 4 | `"a"+"b" == "ab"` vs `x+"b" == "ab"` (constant folding) | 🔴 Citi Karat workbook |
| 5 | `map.get(new AccountKey(1))` with **no `hashCode()`** | 🟡 community most-asked |
| 6 | `list.contains(new Trade(123))` with **overloaded** `equals(Trade)` | 🟡 community most-asked |

### A2 · Collections & iteration → [`java/CollectionsAndIteration.java`](./java/CollectionsAndIteration.java)
| # | Predict | Provenance |
|:-:|---------|------------|
| 7 | mutating a shared `static` list across calls | 🔴 Citi Karat workbook |
| 8 | `list.remove(n)` inside an enhanced `for` | 🟡 community most-asked |
| 9 | `List.of(1,2,3).add(4)` | 🟡 fresh sample |
| 10 | `HashMap` with a `null` key (size + get) | 🟡 fresh sample |
| 11 | `Arrays.asList(int[])` — `.size()`? | 🟡 fresh sample |
| 12 | `Iterator.remove()` before `next()` | 🟡 fresh sample |
| 13 | second terminal op on a consumed `Stream` | 🟡 fresh sample |
| 14 | `"a.b.c".split(".")` vs `split("\\.")` | 🟡 fresh sample |
| 15 | `TreeMap` key mutated after `put` | 🟡 fresh sample |
| 16 | `TreeSet` with a comparator inconsistent with `equals` | 🟡 fresh sample |

### A3 · Exceptions & control flow → [`java/ExceptionsAndControlFlow.java`](./java/ExceptionsAndControlFlow.java)
| # | Predict | Provenance |
|:-:|---------|------------|
| 17 | `return` inside `finally` | 🟡 community most-asked |
| 18 | `finally` mutates the local after a `return` (snapshot) | 🟡 fresh sample |
| 19 | `int r = 5 * defaultMultiplier` where `Integer` is null | 🟡 community most-asked |
| 20 | `String.format("%s%s", "hi")` (too few args) | 🔴 Citi Karat workbook |
| 21 | `String.format("Price: %d", "42")` (type mismatch) | 🟡 fresh sample |
| 22 | static vs instance initializer + ctor order | 🟡 community most-asked |
| 23 | try-with-resources whose **constructor** throws — does `close()` run? | 🟡 fresh sample |
| 24 | `long x = 1000*60*60*24*30` (int overflow before widening) | 🟡 fresh sample |
| 25 | `Integer.parseInt("  42  ")` | 🟡 fresh sample |
| 26 | `new BigDecimal(0.1)` vs `new BigDecimal("0.1")` | 🟡 fresh sample |

### A4 · References & dispatch → [`java/ReferencesAndDispatch.java`](./java/ReferencesAndDispatch.java)
| # | Predict | Provenance |
|:-:|---------|------------|
| 27 | reassigning vs mutating an object parameter | 🟡 community most-asked |
| 28 | `b.tag` / `b.getTag()` on `Base b = new Sub()` (static hiding) | 🟡 fresh sample |
| 29 | `s.toUpperCase(); s.replace(...)` with return values discarded | 🟡 community most-asked |
| 30 | `t.run()` vs `t.start()` — which thread name prints? | 🟡 community most-asked |

---

## Part B — "Does it compile?" (read-only — no driver)

About 1 in 5 Karat snippets does **not** compile. For each: does it compile? If not, why, and how do you fix it?

### B1 — Interface instantiation
> 🔴 Past Interview · `Citi Karat prep doc` — *"The following code does not compile. Identify the issue and fix it."*
```java
interface PriceFormatter { String format(int price); }

class StockPriceDisplay {
    PriceFormatter formatter;
    StockPriceDisplay() {
        this.formatter = new PriceFormatter();   // ?
    }
    String display(int price) { return formatter.format(price); }
}
```

### B2 — Lambda captures a non-final loop variable
> 🔴 Past Interview · `Citi Karat workbook`
```java
List<Supplier<Integer>> functions = new ArrayList<>();
for (int i = 0; i < 3; i++) {
    functions.add(() -> i);   // ?
}
```

### B3 — Unterminated string literal
> 🔴 Past Interview · `Citi Karat workbook`
```java
System.out.println("the cat + "wearing the hat");   // ?
```

### B4 — Catch order (general before specific)
> 🟡 Sample · `community most-asked`
```java
try {
    new FileReader("data.txt").read();
} catch (Exception e) {          // ?
} catch (IOException e) {
}
```

### B5 — Lambda: mutate vs reassign a captured local
> 🔴 Past Interview · `Citi Karat workbook`
```java
List<String> cookies = new ArrayList<>();
Consumer<List<String>> add = x -> x.add("cookie");   // (a) ?
Runnable r = () -> cookies = new ArrayList<>();       // (b) ?
```

---

## Part C — Concept / concurrency (read + reason)

### C1 — For-loop → Stream rewrite
> 🔴 Past Interview · `Citi Karat workbook`
```java
List<Integer> squares = new ArrayList<>();
for (int i = 0; i < 10; i++) if (i % 2 == 0) squares.add(i * i);
// Rewrite as a Java 8+ stream.
```

### C2 — Race condition on `int++`
> 🔴 Past Interview · `Citi Karat workbook`
```java
class Counter { int value = 0; void inc() { value++; } }
// Two threads each call inc() 100_000 times. Final value?  Fixes?
```

### C3 — Double-checked locking without `volatile`
> 🟡 Sample · `fresh sample`
```java
class Singleton {
    private static Singleton instance;      // bug?
    static Singleton get() {
        if (instance == null) synchronized (Singleton.class) {
            if (instance == null) instance = new Singleton();
        }
        return instance;
    }
}
```

### C4 — Iterating a `synchronizedList`
> 🟡 Sample · `fresh sample`
```java
List<Integer> l = Collections.synchronizedList(new ArrayList<>(List.of(1,2,3)));
for (int x : l) System.out.println(x);   // thread-safe?
```

### C5 — Side effect in a parallel stream
> 🟡 Sample · `fresh sample`
```java
List<Integer> result = new ArrayList<>();
IntStream.range(0, 1000).parallel().forEach(result::add);
System.out.println(result.size());   // ?
```

### C6 — Generic method type inference
> 🟡 Sample · `fresh sample`
```java
static <T> List<T> mix(List<T> a, List<T> b) { /* addAll both */ }
List<Number> ns = List.of(1, 2);
List<Integer> is = List.of(3, 4);
List<Number> mixed = mix(ns, is);   // compiles?
```

---

[← Phase README](./00_README.md) · [Concepts](./01_concepts.md) · [Solutions →](./03_solutions.md) · [Cheat sheet](./04_cheat_sheet.md)
