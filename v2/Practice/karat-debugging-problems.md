# Karat Debugging & Dry-Run Problems (Java) — 23 Problems

Part 1 of the Karat interview is "predict the output" / "find the bug" without code execution. You read code, dry-run it in your head, predict output, and explain the mechanism using exact technical vocabulary. If an exception is thrown, name the **exact** exception class. **Some snippets do not compile** — Karat snippets often include syntax/type errors deliberately, so always start by asking *does this compile?*

**Rules:**
- No execution. Predict and explain.
- Aim for ~45 seconds per problem (these are harder than v1).
- Three-step answer: **Compiles?** → **Output / Exception** → **Mechanism (with exact terms)**.
- If it throws, name the **exact** exception class — not "the iterator one."
- Don't look at solutions until you've committed an answer.

The recurring trap is that the code *looks* clean — no obvious anti-pattern, no missing `break`, no shared `static`. The bug is in a behaviour the reader has internalised wrongly: field vs static dispatch, constant folding in the string pool, IEEE 754 corners, the difference between `final` on a reference and on the referent, `==` switching meaning when one operand becomes primitive, and so on.

## Index

| # | Title | Pattern category |
|---|---|---|
| DBG-01 | Default Field Aliases Static | Reference aliasing via default field initialiser |
| DBG-02 | Boxing, Cache, and `==` | Integer cache + reference-vs-primitive `==` |
| DBG-03 | Constant Folding in the Pool | Compile-time vs runtime string concat |
| DBG-04 | Map `compute` on Missing Key | `compute` vs `computeIfAbsent` + autobox NPE |
| DBG-05 | `char` Arithmetic in Concat | `+` precedence + char→int promotion |
| DBG-06 | Format String Argument Count | `MissingFormatArgumentException` + positional |
| DBG-07 | `removeIf` vs Map Iteration | False-confidence CME |
| DBG-08 | Two Loops, One Capture Bug | Enhanced-for vs accumulator capture |
| DBG-09 | Resource Constructor Throws | Partial-init close skipping |
| DBG-10 | `finally` Mutates Through Reference | Return value snapshot vs alias mutation |
| DBG-11 | Switch with Two Missing Breaks | Fall-through accumulation |
| DBG-12 | Overflow, Promotion, Precedence | `int+1L` vs `int+int` widening |
| DBG-13 | NaN, Infinity, BigDecimal | IEEE 754 corners + BigDecimal scale |
| DBG-14 | `List.copyOf` is Not a Deep Copy | Immutable wrapper + shared references |
| DBG-15 | `Arrays.asList(int[])` | Varargs + primitive array trap |
| DBG-16 | Field Hiding + Static Hiding | Compile-time field/static dispatch |
| DBG-17 | Split with Regex Metachars | Unescaped `.` and trailing-empty rule |
| DBG-18 | Reusing a Consumed Stream | `IllegalStateException` from second terminal op |
| DBG-19 | `final` Field Reassigned | Definite assignment of final fields |
| DBG-20 | Double-Checked Locking | Missing `volatile` on singleton |
| DBG-21 | parseInt Edge Cases | Sign, leading zero, hex, overflow |
| DBG-22 | Generic `copy(src, dst)` | Wildcard inference failure |
| DBG-23 | Record with a Mutable Component | `hashCode` mutation breaks lookup |

---

## DBG-01 — Default Field Aliases Static

```java
public class Cart {
    private static final List<String> DEFAULT_ITEMS = new ArrayList<>();
    private List<String> items = DEFAULT_ITEMS;

    public void add(String item) { items.add(item); }
    public List<String> items()  { return items; }

    public static void main(String[] args) {
        Cart a = new Cart();
        Cart b = new Cart();
        a.add("apple");
        b.add("banana");
        System.out.println(a.items());
        System.out.println(b.items());
    }
}
```

**Q:** Does it compile? If yes, what does each println print? `items` is an *instance* field — why don't `a` and `b` see independent lists?

**[Solution →](karat-solutions.md#dbg-01-solution)**

---

## DBG-02 — Boxing, Cache, and `==`

```java
public class Boxing {
    public static void main(String[] args) {
        Integer a = 1000, b = 1000;
        Integer c = 100,  d = 100;
        Integer e = Integer.valueOf(100);
        int     x = 100;

        System.out.println(a == b);
        System.out.println(c == d);
        System.out.println(c == e);
        System.out.println(a == x + 900);
    }
}
```

**Q:** Predict each line. The fourth is the trap — when does `==` stop being reference comparison?

**[Solution →](karat-solutions.md#dbg-02-solution)**

---

## DBG-03 — Constant Folding in the Pool

```java
public class Strings {
    public static void main(String[] args) {
        String a = "hello";
        String b = "hel" + "lo";
        String c = "hel";
        String d = c + "lo";
        final String e = "hel";
        String f = e + "lo";

        System.out.println(a == b);
        System.out.println(a == d);
        System.out.println(a == f);
        System.out.println(a == d.intern());
    }
}
```

**Q:** Predict each `==`. Why does `f` behave differently from `d` even though both look like runtime concatenation?

**[Solution →](karat-solutions.md#dbg-03-solution)**

---

## DBG-04 — Map `compute` on Missing Key

```java
public class MapCompute {
    public static void main(String[] args) {
        Map<String, Integer> counts = new HashMap<>();
        counts.computeIfAbsent("apple", k -> 1);
        counts.computeIfAbsent("apple", k -> 5);

        System.out.println(counts.get("apple"));

        counts.compute("banana", (k, v) -> v + 1);
        System.out.println(counts.get("banana"));
    }
}
```

**Q:** What prints first? Why doesn't the second `computeIfAbsent` overwrite to 5? What happens on the `compute("banana", …)` line — and name the exact exception class if any.

**[Solution →](karat-solutions.md#dbg-04-solution)**

---

## DBG-05 — `char` Arithmetic in Concat

```java
public class Concat {
    public static void main(String[] args) {
        String s = "";
        s += 1 + 2;
        s += '3' + 4;
        s += "" + '3' + 4;
        System.out.println(s);
    }
}
```

**Q:** What exactly is printed? Each `+=` is a different trap — walk through the type of every intermediate expression.

**[Solution →](karat-solutions.md#dbg-05-solution)**

---

## DBG-06 — Format String Argument Count

```java
public class Printf {
    public static void main(String[] args) {
        System.out.printf("%,d%n", 1_000_000);
        System.out.printf("%2$s %1$s%n", "world", "hello");
        System.out.printf("%.3f%n", 1);
        System.out.printf("%d %s%n", 42);
    }
}
```

**Q:** Which lines succeed? For each one that throws, name the exact exception class. What does `%2$s %1$s` do?

**[Solution →](karat-solutions.md#dbg-06-solution)**

---

## DBG-07 — `removeIf` vs Map Iteration

```java
public class Removing {
    public static void main(String[] args) {
        List<Integer> nums = new ArrayList<>(List.of(1, 2, 3, 4, 5));
        nums.removeIf(n -> n % 2 == 0);
        System.out.println(nums);

        Map<String, Integer> m = new HashMap<>(Map.of("a", 1, "b", 2, "c", 3));
        for (String k : m.keySet()) {
            if (m.get(k) % 2 == 0) m.remove(k);
        }
        System.out.println(m);
    }
}
```

**Q:** The first block runs cleanly — what does it print? The second block looks structurally similar. What actually happens, and what's the exact exception class?

**[Solution →](karat-solutions.md#dbg-07-solution)**

---

## DBG-08 — Two Loops, One Capture Bug

```java
public class Capture {
    public static void main(String[] args) {
        List<Runnable> tasks = new ArrayList<>();

        int[] arr = {1, 2, 3};
        for (int n : arr) {
            tasks.add(() -> System.out.print(n + " "));
        }

        int sum = 0;
        for (int n : arr) sum += n;
        Runnable total = () -> System.out.println(sum);

        tasks.forEach(Runnable::run);
        total.run();
    }
}
```

**Q:** Does it compile? If yes, what does it print? If not, which line and what's the rule? The first loop captures a loop variable — why doesn't *that* fail?

**[Solution →](karat-solutions.md#dbg-08-solution)**

---

## DBG-09 — Resource Constructor Throws

```java
public class Resources {
    static class R implements AutoCloseable {
        final String name;
        R(String n) { this.name = n; System.out.println("open " + n); }
        public void close() { System.out.println("close " + name); }
    }
    static class Bomb implements AutoCloseable {
        Bomb() { System.out.println("open bomb"); throw new RuntimeException("ctor"); }
        public void close() { System.out.println("close bomb"); }
    }

    public static void main(String[] args) {
        try (R a = new R("A");
             Bomb b = new Bomb();
             R c = new R("C")) {
            System.out.println("body");
        } catch (Exception e) {
            System.out.println("caught: " + e.getMessage());
        }
    }
}
```

**Q:** What is the full output, in order? Which resources have `close` called, which don't, and why?

**[Solution →](karat-solutions.md#dbg-09-solution)**

---

## DBG-10 — `finally` Mutates Through Reference

```java
public class FinallyMutate {
    public static int a() {
        int x = 0;
        try { return x; }
        finally { x = 99; }
    }

    public static int[] b() {
        int[] arr = {0};
        try { return arr; }
        finally { arr[0] = 99; }
    }

    public static void main(String[] args) {
        System.out.println(a());
        System.out.println(b()[0]);
    }
}
```

**Q:** Predict both. They look symmetric — why does one of them ignore the `finally` mutation and the other honour it?

**[Solution →](karat-solutions.md#dbg-10-solution)**

---

## DBG-11 — Switch with Two Missing Breaks

```java
public class Grade {
    public static String grade(int score) {
        String result = "";
        switch (score / 10) {
            case 10:
            case 9:
                result += "A"; break;
            case 8:
                result += "B";
            case 7:
                result += "C"; break;
            case 6:
                result += "D"; break;
            default:
                result += "F";
        }
        return result;
    }

    public static void main(String[] args) {
        System.out.println(grade(95));
        System.out.println(grade(85));
        System.out.println(grade(75));
        System.out.println(grade(55));
    }
}
```

**Q:** Predict each line. One of them is the bug; explain why stacked labels (`case 10: case 9:`) are *not* a fall-through bug but the missing break after `case 8:` is.

**[Solution →](karat-solutions.md#dbg-11-solution)**

---

## DBG-12 — Overflow, Promotion, Precedence

```java
public class Arithmetic {
    public static void main(String[] args) {
        int  a = Integer.MAX_VALUE + 1;
        long b = Integer.MAX_VALUE + 1L;
        long c = Integer.MAX_VALUE + 1;
        double d = 1 / 2 + 0.5;
        double e = 1 / 2.0 + 0.5;

        System.out.println(a);
        System.out.println(b);
        System.out.println(c);
        System.out.println(d);
        System.out.println(e);
    }
}
```

**Q:** Predict each line. `b` and `c` look identical — why do they differ? Why does `d` differ from `e`?

**[Solution →](karat-solutions.md#dbg-12-solution)**

---

## DBG-13 — NaN, Infinity, BigDecimal

```java
public class Floats {
    public static void main(String[] args) {
        double a = 0.0 / 0.0;
        double b = 1.0 / 0.0;

        System.out.println(a == a);
        System.out.println(a != a);
        System.out.println(b > Double.MAX_VALUE);
        System.out.println(new BigDecimal(0.1).equals(new BigDecimal("0.1")));
    }
}
```

**Q:** Predict each line. The first two are the trap — what's special about NaN? Why does the BigDecimal line return what it does?

**[Solution →](karat-solutions.md#dbg-13-solution)**

---

## DBG-14 — `List.copyOf` is Not a Deep Copy

```java
public class Copies {
    public static void main(String[] args) {
        List<int[]> original = new ArrayList<>();
        original.add(new int[]{1, 2});
        original.add(new int[]{3, 4});

        List<int[]> copy = List.copyOf(original);
        copy.get(0)[0] = 99;
        System.out.println(original.get(0)[0]);
        System.out.println(copy.size());

        copy.add(new int[]{5, 6});
        System.out.println("unreachable");
    }
}
```

**Q:** What's the full output (or partial, if it throws)? Name the exact exception class. What does `List.copyOf` actually copy?

**[Solution →](karat-solutions.md#dbg-14-solution)**

---

## DBG-15 — `Arrays.asList(int[])`

```java
public class AsList {
    public static void main(String[] args) {
        int[] arr = {1, 2, 3};
        List<int[]> a = Arrays.asList(arr);
        System.out.println(a.size());
        System.out.println(a.get(0).length);

        Integer[] boxed = {1, 2, 3};
        List<Integer> b = Arrays.asList(boxed);
        boxed[0] = 99;
        System.out.println(b.get(0));
    }
}
```

**Q:** Predict each line. Why is `a.size()` not 3? Why does mutating `boxed[0]` change what `b.get(0)` returns?

**[Solution →](karat-solutions.md#dbg-15-solution)**

---

## DBG-16 — Field Hiding + Static Hiding

```java
public class Hiding {
    static class Animal {
        String kind = "animal";
        static String sound() { return "generic"; }
        String describe() { return kind + " says " + sound(); }
    }
    static class Dog extends Animal {
        String kind = "dog";
        static String sound() { return "bark"; }
    }

    public static void main(String[] args) {
        Animal a = new Dog();
        System.out.println(a.kind);
        System.out.println(a.sound());
        System.out.println(a.describe());
    }
}
```

**Q:** Predict each line. Two different forms of hiding interact here — name them, and explain why `describe()` doesn't see the `Dog` `kind` or `sound` even though `this` is a `Dog`.

**[Solution →](karat-solutions.md#dbg-16-solution)**

---

## DBG-17 — Split with Regex Metachars

```java
public class Splits {
    public static void main(String[] args) {
        System.out.println(Arrays.toString("a.b.c".split(".")));
        System.out.println(Arrays.toString("a.b.c".split("\\.")));
        System.out.println(Arrays.toString(",a,,b,".split(",")));
        System.out.println(Arrays.toString(",a,,b,".split(",", -1)));
    }
}
```

**Q:** Predict each line. Why does line 1 produce what it does? Why do lines 3 and 4 differ?

**[Solution →](karat-solutions.md#dbg-17-solution)**

---

## DBG-18 — Reusing a Consumed Stream

```java
public class StreamReuse {
    public static void main(String[] args) {
        Stream<Integer> s = Stream.of(1, 2, 3, 4);
        long count = s.filter(n -> n > 1).count();
        System.out.println(count);
        int sum = s.mapToInt(Integer::intValue).sum();
        System.out.println(sum);
    }
}
```

**Q:** Does this print two values, one, or zero? Name the exact exception class if any. What's the rule about streams being reused?

**[Solution →](karat-solutions.md#dbg-18-solution)**

---

## DBG-19 — `final` Field Reassigned

```java
public class Finality {
    static class Holder {
        final int x;
        final int[] arr;
        Holder() {
            x = 1;
            x = 2;
            arr = new int[]{1, 2, 3};
        }
    }

    public static void main(String[] args) {
        Holder h = new Holder();
        h.arr[0] = 99;
        System.out.println(h.arr[0]);
    }
}
```

**Q:** Does this compile? If yes, what does it print? If no, which line(s) and what's the rule? Why does `h.arr[0] = 99` not violate `final`?

**[Solution →](karat-solutions.md#dbg-19-solution)**

---

## DBG-20 — Double-Checked Locking

```java
public class Singleton {
    private static Config instance;

    static class Config {
        int value = 42;
    }

    public static Config getInstance() {
        if (instance == null) {
            synchronized (Singleton.class) {
                if (instance == null) {
                    instance = new Config();
                }
            }
        }
        return instance;
    }

    public static void main(String[] args) {
        System.out.println(getInstance().value);
    }
}
```

**Q:** Run single-threaded, what prints? But the snippet has a real concurrency bug — what is it, when does it manifest, and what's the minimal fix? (Hint: the keyword on the field.)

**[Solution →](karat-solutions.md#dbg-20-solution)**

---

## DBG-21 — parseInt Edge Cases

```java
public class Parsing {
    public static void main(String[] args) {
        System.out.println(Integer.parseInt("+42"));
        System.out.println(Integer.parseInt("042"));
        System.out.println(Integer.parseInt("0x10"));
        System.out.println(Integer.parseInt("ff", 16));
        System.out.println(Integer.parseInt("9999999999"));
    }
}
```

**Q:** Which lines succeed and which throw? Name the exact exception class. For the surprises — why does `"+42"` work? Why does `"0x10"` fail but `"ff"` with radix 16 succeed?

**[Solution →](karat-solutions.md#dbg-21-solution)**

---

## DBG-22 — Generic `copy(src, dst)`

```java
public class Generics {
    static <T> void copy(List<? extends T> src, List<? super T> dst) {
        for (T t : src) dst.add(t);
    }

    public static void main(String[] args) {
        List<Integer> ints = new ArrayList<>(List.of(1, 2, 3));
        List<Number>  nums = new ArrayList<>();
        copy(ints, nums);
        System.out.println(nums);

        List<Object> objs = new ArrayList<>(List.of("a", 1));
        List<Number> dest = new ArrayList<>();
        copy(objs, dest);
    }
}
```

**Q:** Does this compile? If not, which `copy(...)` call fails and why? State the rule using "PECS" terminology.

**[Solution →](karat-solutions.md#dbg-22-solution)**

---

## DBG-23 — Record with a Mutable Component

```java
public class RecordKey {
    record Tag(List<String> labels) {}

    public static void main(String[] args) {
        List<String> labels = new ArrayList<>(List.of("a", "b"));
        Tag t = new Tag(labels);
        Map<Tag, Integer> map = new HashMap<>();
        map.put(t, 1);
        System.out.println(map.get(t));

        labels.add("c");
        System.out.println(map.get(t));

        Tag t2 = new Tag(new ArrayList<>(List.of("a", "b", "c")));
        System.out.println(map.get(t2));
        System.out.println(t.equals(t2));
    }
}
```

**Q:** Predict each line. Records auto-generate `equals`/`hashCode` from components — so why does the second `map.get(t)` fail to find an entry that's still in the map?

**[Solution →](karat-solutions.md#dbg-23-solution)**

---

## How to Use This Document

For each problem, force yourself through three steps in this order:

1. **Compiles?** If something doesn't type-check, stop and identify the line.
2. **Output / Exception.** State exactly what gets printed. If a throw, the *exact* class — `java.util.ConcurrentModificationException`, not "the modification one."
3. **Mechanism in one sentence.** Use the vocabulary in the index header — "constant folding", "method hiding", "definite assignment", "happens-before", "PECS." The interviewer is grading the vocabulary, not the answer.

If any step takes more than 45 seconds, you don't have it solid. Re-cover, re-try after solutions review.

Solutions are in [`karat-solutions.md`](karat-solutions.md). Don't peek.

---

**← [Back to Master Index](karat-practice-INDEX.md)** | **Next: [Ladder Problems →](karat-ladder-problems.md)** | **[Solutions](karat-solutions.md)**
