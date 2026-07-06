# 05 — Fresh Sample Debug Problems (23 problems)

> Practice under time pressure. **60 seconds per problem** — predict, then check.
> Cover the answer with your hand or a piece of paper. Read the code, apply 3-step discipline aloud, then reveal.
> Solutions are inline for speed. Skip to Solution only after committing to an answer.

Categories in mixed order to force pattern recognition (as in the real interview).

---

## Problem 1 — TreeMap with mutable key

```java
class Key {
    int id;
    Key(int id) { this.id = id; }
}
Map<Key, String> m = new TreeMap<>((a,b) -> a.id - b.id);
Key k = new Key(1);
m.put(k, "one");
k.id = 999;
System.out.println(m.get(new Key(1)));
System.out.println(m.get(new Key(999)));
```

**Predict.** ___ / ___

**Solution.** `null` / `null`.
**Mechanism.** `TreeMap` located the entry at insertion time based on `comparator(a,b)`. Mutating `k` after insertion strands the entry at its original position in the tree — `get(new Key(1))` searches for id=1 comparator match with the mutated node (now id=999) — depending on tree walk may or may not find. In practice both return `null`. Rule: **map keys must be effectively immutable.**
**Fix.** Use immutable keys or never mutate after `put`.

---

## Problem 2 — `Arrays.asList(int[])` primitive trap

```java
int[] arr = {1, 2, 3};
List<Integer> list = Arrays.asList(arr);
System.out.println(list.size());
```

**Predict.** ___

**Solution.** Prints `1` — and the compiler shows a raw-types warning.
**Mechanism.** `Arrays.asList` is generic: `<T> List<T> asList(T...)`. Primitives can't be `T`. So `int[]` is treated as a single `T` = `int[]`. The list has ONE element (the entire array).
**Fix.** Box explicitly:
```java
Integer[] boxed = {1, 2, 3};
List<Integer> list = Arrays.asList(boxed);
// or Java 8+:
List<Integer> list = IntStream.of(arr).boxed().toList();
```

---

## Problem 3 — Reusing a consumed Stream

```java
Stream<Integer> s = Stream.of(1, 2, 3);
s.forEach(System.out::println);
long count = s.count();
System.out.println(count);
```

**Predict.** ___

**Solution.** Prints 1, 2, 3, then throws `java.lang.IllegalStateException: stream has already been operated upon or closed`.
**Mechanism.** A stream is single-use. First terminal op consumes it. Second terminal op throws ISE.
**Fix.** Create a new stream each time, or collect once:
```java
List<Integer> l = Stream.of(1,2,3).toList();
l.forEach(System.out::println);
System.out.println(l.size());
```

---

## Problem 4 — Autoboxing Long cache

```java
Long a = 127L;
Long b = 127L;
Long c = 128L;
Long d = 128L;
System.out.println(a == b);
System.out.println(c == d);
```

**Predict.** ___ / ___

**Solution.** `true` / `false`.
**Mechanism.** Same as `Integer` — `Long` autoboxing caches `-128..127` per JLS. Same trap category, less commonly known.

---

## Problem 5 — Double-checked locking without volatile

```java
class Singleton {
    private static Singleton instance;
    private Singleton() {}
    public static Singleton get() {
        if (instance == null) {
            synchronized (Singleton.class) {
                if (instance == null) {
                    instance = new Singleton();
                }
            }
        }
        return instance;
    }
}
```

**Predict — is there a bug?**

**Solution.** Yes. Race: without `volatile`, a thread may observe `instance != null` before the constructor's writes are visible → return a partially-constructed object.
**Fix.**
```java
private static volatile Singleton instance;
```
Or use enum-based singleton (best):
```java
public enum Singleton { INSTANCE; }
```

---

## Problem 6 — `List.of(...)` mutation

```java
List<Integer> l = List.of(1, 2, 3);
l.add(4);
System.out.println(l);
```

**Predict.** ___

**Solution.** Throws `java.lang.UnsupportedOperationException`.
**Mechanism.** `List.of()` (Java 9+) returns an IMMUTABLE list. All mutation methods throw. This is different from `Arrays.asList(...)` which returns a fixed-size list that supports `set` but not `add`/`remove`.

---

## Problem 7 — `HashMap` null key

```java
Map<String, Integer> m = new HashMap<>();
m.put(null, 1);
m.put(null, 2);
System.out.println(m.size());
System.out.println(m.get(null));
```

**Predict.** ___ / ___

**Solution.** `1` / `2`.
**Mechanism.** `HashMap` allows ONE null key (stored in bucket 0). Second `put(null, ...)` replaces the first.
Contrast: `Hashtable` and `ConcurrentHashMap` throw NPE on null key.
Also: `HashMap` allows null VALUES; `ConcurrentHashMap` does not.

---

## Problem 8 — Overriding `equals` but not `hashCode` in a HashSet

```java
class Point {
    int x, y;
    Point(int x, int y) { this.x = x; this.y = y; }
    public boolean equals(Object o) {
        return o instanceof Point && ((Point)o).x == x && ((Point)o).y == y;
    }
    // hashCode NOT overridden
}
Set<Point> s = new HashSet<>();
s.add(new Point(1,2));
System.out.println(s.contains(new Point(1,2)));
```

**Predict.** ___

**Solution.** `false`.
**Mechanism.** `HashSet` uses `hashCode` to pick the bucket. Without override, two `new Point(1,2)` have different identity hashes → different buckets → `contains` looks in wrong bucket → false.
**Fix.**
```java
public int hashCode() { return Objects.hash(x, y); }
```

---

## Problem 9 — `int` overflow with `long` intent

```java
long millis = 1000 * 60 * 60 * 24 * 30;   // 30 days in ms?
System.out.println(millis);
```

**Predict.** ___

**Solution.** Overflows — negative or wrong value. `1000 * 60 * 60 * 24 * 30 = 2,592,000,000` which exceeds `Integer.MAX_VALUE` (2,147,483,647). Silent overflow.
**Mechanism.** All operands are `int`; arithmetic done in `int`; overflow silently wraps. Assignment to `long` happens AFTER arithmetic.
**Fix.** Force long: `long millis = 1000L * 60 * 60 * 24 * 30;` (any one operand as `L`).
**Or:** `Math.multiplyExact(...)` to throw on overflow.

---

## Problem 10 — Iterator on synchronized collection

```java
List<Integer> l = Collections.synchronizedList(new ArrayList<>(List.of(1,2,3)));
for (int x : l) {
    System.out.println(x);
}
```

**Predict — is this thread-safe?**

**Solution.** Individual `list.get`/`add`/`remove` calls are thread-safe. **Iteration is NOT.** From Javadoc: user must manually synchronize during iteration:
```java
synchronized (l) {
    for (int x : l) System.out.println(x);
}
```
Otherwise concurrent modification by another thread → `ConcurrentModificationException` or corruption.

---

## Problem 11 — Exception in constructor of try-with-resources

```java
try (Reader r = new FailingReader()) {
    r.read();
}

class FailingReader extends Reader {
    FailingReader() { throw new RuntimeException("boom"); }
    public int read(char[] b, int off, int len) { return -1; }
    public void close() { System.out.println("closed"); }
}
```

**Predict.** Does `close()` run?

**Solution.** **No.** Constructor throws before `try` block is entered → resource never assigned → `close()` never called.
**Fix.** Chain resources with fallback initialization, or catch in constructor.
**Trap in multi-resource:** `try (X x = ...; Y y = ...)` — if `y`'s constructor throws, `x.close()` is called but `y.close()` is not (y not assigned).

---

## Problem 12 — Generic method type inference failure

```java
static <T> List<T> mix(List<T> a, List<T> b) {
    List<T> r = new ArrayList<>();
    r.addAll(a); r.addAll(b);
    return r;
}

List<Number> ns = List.of(1, 2);
List<Integer> is = List.of(3, 4);
List<Number> mixed = mix(ns, is);
```

**Predict — does this compile?**

**Solution.** Depends on Java version and inference.
- On Java 8+ with target-type inference, `T` is inferred as `Number` (common supertype) → compiles.
- On old Java (7-), no target-type inference → error.
**Fix if needed.** Explicit type arg: `List<Number> mixed = Main.<Number>mix(ns, is);` or use PECS: `<T> List<T> mix(List<? extends T> a, List<? extends T> b)`.

---

## Problem 13 — Boxing NPE in stream

```java
List<Integer> l = new ArrayList<>();
l.add(1);
l.add(null);
l.add(3);
int sum = l.stream().mapToInt(Integer::intValue).sum();
```

**Predict.** ___

**Solution.** `NullPointerException` when calling `.intValue()` on the null.
**Fix.** Filter nulls first, or use `Objects::nonNull`:
```java
int sum = l.stream().filter(Objects::nonNull).mapToInt(Integer::intValue).sum();
```

---

## Problem 14 — Wrong catch order compile error

```java
try {
    new FileReader("x").read();
} catch (Exception e) {
} catch (IOException e) {
}
```

**Predict.** ___

**Solution.** Compile error: *"unreachable catch block"*.
**Fix.** Reorder specific → general, or use multi-catch: `catch (IOException | RuntimeException e)`.

---

## Problem 15 — Stream side effect with parallel

```java
List<Integer> result = new ArrayList<>();
IntStream.range(0, 1000).parallel().forEach(result::add);
System.out.println(result.size());
```

**Predict.** ___

**Solution.** Non-deterministic. May throw CME, may print less than 1000, may print 1000 with duplicates or gaps. `ArrayList` is not thread-safe.
**Fix.** Collect properly:
```java
List<Integer> result = IntStream.range(0, 1000).parallel().boxed().toList();
```

---

## Problem 16 — `finally` without `return` — value snapshot

```java
static int fn() {
    int x = 0;
    try {
        x = 1;
        return x;
    } finally {
        x = 2;
    }
}
```

**Predict — returns ___?**

**Solution.** `1`. Return value is snapshotted BEFORE `finally` runs. `finally` mutates the local but the return value is already captured.
**Contrast:** if `finally` had `return x;`, would return 2 (overrides).

---

## Problem 17 — Iterator remove without hasNext

```java
List<Integer> l = new ArrayList<>(List.of(1,2,3));
Iterator<Integer> it = l.iterator();
it.remove();
```

**Predict.** ___

**Solution.** Throws `IllegalStateException`. `remove` requires that `next()` has been called first — you can only remove the LAST returned element.

---

## Problem 18 — `String.format` type mismatch

```java
String s = String.format("Price: %d", "42");
```

**Predict.** ___

**Solution.** Throws `IllegalFormatConversionException`. `%d` requires an integer type; got `String`. Similar for `%s` with an int works (calls `.toString()`), but `%d` is strict.

---

## Problem 19 — Static field vs instance field ambiguity

```java
class Base {
    static String tag = "base";
    static String getTag() { return tag; }
}
class Sub extends Base {
    static String tag = "sub";
    static String getTag() { return tag; }
}

Base b = new Sub();
System.out.println(b.tag);
System.out.println(b.getTag());
```

**Predict.** ___ / ___

**Solution.** `base` / `base`. Static fields AND static methods are dispatched by declared type (`Base`), not runtime type. Instance methods DO dispatch dynamically.

---

## Problem 20 — Splitting on regex metacharacter

```java
String[] parts = "a.b.c".split(".");
System.out.println(parts.length);
```

**Predict.** ___

**Solution.** `0`. `.` in regex matches ANY character. Everything matches → all splits collapse to empty. Trailing empty strings are removed by default → length 0.
**Fix.** Escape: `.split("\\.")`. Or use `Pattern.quote(".")` for literal.

---

## Problem 21 — Comparator inconsistent with equals

```java
class Person {
    String name; int age;
    // equals + hashCode by name only
}
TreeSet<Person> ts = new TreeSet<>(Comparator.comparingInt(p -> p.age));
ts.add(new Person("Alice", 30));
System.out.println(ts.contains(new Person("Alice", 40)));
```

**Predict.** ___

**Solution.** `true` — but for the WRONG reason. `TreeSet` uses the comparator, not `equals`. Since Alice(30) and Alice(40) have same age? No — different ages, so `contains` returns false actually.

Wait — let me be careful:
- Comparator says: same age → same. Alice 30 vs Alice 40 → different age → different keys → not contained.
- If both had age 30, `contains` returns `true` even though `equals` would say `true` (same name). The comparator ONLY looks at age.

**Answer:** `false` in the given code. **Lesson:** `TreeSet` uses the comparator/Comparable for equality, not `equals()`. Comparator inconsistent with `equals` = subtle bug.

---

## Problem 22 — `NumberFormatException` on trim edge

```java
int n = Integer.parseInt("  42  ");
```

**Predict.** ___

**Solution.** `NumberFormatException`. `parseInt` does NOT trim whitespace.
**Fix.** `Integer.parseInt("  42  ".trim())` → 42.

---

## Problem 23 — BigDecimal from double

```java
BigDecimal a = new BigDecimal(0.1);
BigDecimal b = new BigDecimal("0.1");
System.out.println(a);
System.out.println(b);
System.out.println(a.equals(b));
```

**Predict.**

**Solution.**
```
0.1000000000000000055511151231257827021181583404541015625
0.1
false
```
**Mechanism.** `BigDecimal(double)` captures the IEEE-754 approximation of 0.1 exactly. `BigDecimal(String)` gets exact decimal value.
**Rule.** Always use `BigDecimal(String)` for money. Never `BigDecimal(double)`.

---

## Scoring rubric — how many you should get

Under real interview time pressure:
- **20+/23** — excellent. You've internalised the patterns.
- **15–19/23** — solid. Drill the ones you missed.
- **10–14/23** — vulnerable. Prioritise revisiting `01_concepts_prioritized.md`.
- **<10/23** — you need to slow down and drill fewer patterns until they're automatic. Focus on the top 5 categories.

---

[← 01_concepts_prioritized](./01_concepts_prioritized.md) · [→ 06_CHEAT_SHEET.md](./06_CHEAT_SHEET.md)
