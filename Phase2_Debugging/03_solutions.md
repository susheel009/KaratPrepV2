# Phase 2 — Debugging Solutions

[← Question bank](./02_question_bank.md) · [Concepts](./01_concepts.md) · [Cheat sheet](./04_cheat_sheet.md)

> Each answer follows **Compiles? → Output/Exception → Mechanism (→ Fix)**. Numbers match [`02_question_bank.md`](./02_question_bank.md).

---

## Part A — runnable drills

### A1 · Equality & boxing
1. **Integer 127/128** — `true` / `false`. `Integer` autoboxing caches `-128..127`; in-range values share one instance (`==` true), out-of-range allocate fresh (`==` false). Fix: `.equals()` or unbox to `int`.
2. **Long 127/128** — `true` / `false`. Same cache as `Integer` (also `Short`, `Byte`, `Character` 0–127, `Boolean`). `Double`/`Float` are **not** cached.
3. **String pool** — `true` / `false` / `true` / `true`. Literals are interned (share identity); `new String(...)` is a distinct heap object; `.equals` compares content; `.intern()` returns the pooled instance.
4. **Constant folding** — `true` / `false`. `"a"+"b"` is folded to `"ab"` at compile time and interned. `x+"b"` is a runtime `StringBuilder` concat → new object.
5. **Missing `hashCode()`** — `null`. `put` and `get` pick the bucket via `hashCode()`; without an override each `new AccountKey(1)` has a different identity hash → different bucket → miss. Fix: override `hashCode()` consistently with `equals()`.
6. **Overloaded `equals(Trade)`** — `false`. `List.contains(Object)` calls `equals(Object)`; defining `equals(Trade)` is an *overload*, so `Object.equals` (identity) is used. Fix: `@Override public boolean equals(Object o)` — the annotation would have caught the mistake.

### A2 · Collections & iteration
7. **Shared static list** — `[10]`, `[10, 11]`, `[10, 11, 12]`. One `static` list is mutated and returned every call; `final` locks the reference, not the contents.
8. **Remove in enhanced-for** — throws `ConcurrentModificationException`. The iterator's `modCount` snapshot no longer matches after `remove`. Fix: `Iterator.remove()`, `removeIf(pred)`, or collect-then-`removeAll`.
9. **`List.of(...).add`** — throws `UnsupportedOperationException`. `List.of` (Java 9+) is immutable. (`Arrays.asList` is fixed-size: `set` works, `add`/`remove` don't.)
10. **`HashMap` null key** — size `1`, get `2`. `HashMap` allows one null key (bucket 0); the second `put(null,…)` replaces the first. `Hashtable`/`ConcurrentHashMap` throw on null keys.
11. **`Arrays.asList(int[])`** — `1`. `asList(T...)` can't take a primitive `T`, so the whole `int[]` is a single element. Box first (`Integer[]`, or `IntStream.of(arr).boxed().toList()`).
12. **`Iterator.remove()` before `next()`** — throws `IllegalStateException`. `remove` deletes the last element returned by `next()`; none returned yet.
13. **Reuse consumed stream** — throws `IllegalStateException: stream has already been operated upon or closed`. A stream is single-use; collect once, or build a new stream.
14. **`split(".")`** — `0` vs `3`. `.` is a regex metacharacter matching any char; trailing empties are dropped → length 0. Escape as `split("\\.")` (or `Pattern.quote(".")`).
15. **`TreeMap` mutated key** — `null`. The entry was positioned by the comparator at insert time; mutating the key strands it. Map keys must be effectively immutable.
16. **`TreeSet` comparator vs equals** — `false`. `TreeSet` uses the comparator (age), not `equals`; Alice(30) ≠ Alice(40) by age. A comparator inconsistent with `equals` is a subtle correctness bug.

### A3 · Exceptions & control flow
17. **`return` in `finally`** — returns `3`. `finally` runs after the `try`/`catch` return is evaluated and **overrides** it (also swallows exceptions). Never `return`/`throw` from `finally`.
18. **`finally` snapshot** — returns `1`. The return value is captured before `finally` runs; mutating the local in `finally` doesn't change it.
19. **Autoboxing NPE** — throws `NullPointerException`. `5 * defaultMultiplier` must unbox the null `Integer` via `.intValue()`. Fix: initialise it, use a primitive, or null-guard.
20. **`format("%s%s","hi")`** — throws `MissingFormatArgumentException`. One argument per specifier is required; varargs means the compiler can't catch it.
21. **`format("%d", "42")`** — throws `IllegalFormatConversionException`. `%d` needs an integral type; `%s` would have accepted the String.
22. **Init order** — prints `1 2 3`. Static initializer runs once at class load, then per construction the instance initializer runs before the constructor body. (Second `new` prints `2 3`.)
23. **try-with-resources ctor throws** — `close()` does **not** run. The resource was never assigned because construction threw before entering the block.
24. **Int overflow** — `-1702967296` vs `2592000000`. All operands are `int`, so the product overflows before the widening assignment to `long`. Force `long` with one `L` operand (or `Math.multiplyExact`).
25. **`parseInt("  42  ")`** — throws `NumberFormatException`. `parseInt` does not trim. Fix: `.trim()`/`.strip()` first.
26. **`BigDecimal(double)`** — `0.1000000000000000055…` vs `0.1`, `.equals` → `false`. `BigDecimal(double)` captures the IEEE-754 approximation exactly. Always use `BigDecimal(String)` for money.

### A4 · References & dispatch
27. **Reassign vs mutate** — `Citi` then `Karat`. Java is pass-by-value: the parameter is a *copy of the reference*. Reassigning it doesn't affect the caller; mutating the pointed-to object does.
28. **Static hiding** — `base` / `base`. Static fields **and** static methods are resolved by the *declared* type (`Base`), not the runtime type. Only overridden instance methods dispatch dynamically.
29. **String immutability** — `citi bank` (unchanged). Every `String` "mutator" returns a new string; discarding the return value leaves the original untouched. Capture it: `s = s.toUpperCase();`.
30. **`run()` vs `start()`** — `main` then `Thread-N`. `t.run()` is an ordinary synchronous call on the current thread; `t.start()` spawns a new thread. (`start()` twice → `IllegalThreadStateException`.)

---

## Part B — does it compile?

- **B1 Interface instantiation** — **No.** `PriceFormatter` is an interface: no constructor, can't be `new`-ed. Provide an implementation — lambda (`price -> "$" + price`, since it's a functional interface), anonymous class, a concrete `implements` class, or inject it via the constructor (DI).
- **B2 Lambda + loop var** — **No.** *"local variables referenced from a lambda must be final or effectively final"*: `i++` reassigns `i`. Copy to a fresh `final int captured = i;`.
- **B3 Unterminated string** — **No.** The lexer reads `"the cat + "` as a complete literal, then hits the identifier `wearing`. Escape the inner quotes, concatenate properly, or use a text block.
- **B4 Catch order** — **No.** *"unreachable catch block"*: `Exception` already covers `IOException`. Order specific → general, or multi-catch.
- **B5 Mutate vs reassign** — **(a) compiles** (mutating the captured object is fine → `[cookie]`); **(b) does not compile** (reassigning the captured local violates effectively-final). To reassign, wrap in `AtomicReference` or a 1-element array.

---

## Part C — concept / concurrency

- **C1 Stream rewrite.**
  ```java
  List<Integer> squares = IntStream.range(0, 10)
      .filter(i -> i % 2 == 0).mapToObj(i -> i * i).toList();
  ```
- **C2 Race on `int++`** — final value is non-deterministic and almost always **< 200 000**. `value++` is read-modify-write (three bytecodes); interleaving loses updates. Fixes: `synchronized`, `AtomicInteger.incrementAndGet()`, or a `ReentrantLock`. `volatile` alone does **not** fix it (visibility, not atomicity).
- **C3 DCL without `volatile`** — buggy: another thread can see a non-null but partially-constructed instance (reordered writes). Fix: `private static volatile Singleton instance;` — or use an enum singleton.
- **C4 `synchronizedList` iteration** — individual calls are synchronized, but **iteration is not**; you must `synchronized (l) { for (...) }` yourself, else `ConcurrentModificationException`/corruption under concurrent writes.
- **C5 Parallel `forEach(result::add)`** — non-deterministic (`ArrayList` isn't thread-safe): may print < 1000, throw, or corrupt. Collect instead: `...parallel().boxed().toList()`.
- **C6 Generic inference** — **compiles on Java 8+**: target-type inference makes `T = Number` (the common supertype). Pre-8 needed an explicit witness (`Main.<Number>mix(...)`) or PECS bounds.

---

[← Question bank](./02_question_bank.md) · [Concepts](./01_concepts.md) · [Cheat sheet](./04_cheat_sheet.md)
