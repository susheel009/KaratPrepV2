# 02 — Phase 2 Debug Snippets (10 min, graded)

> Interviewer pastes a class. You have ~2 min per snippet. Answer: **Compiles? → Output/Exception → Mechanism.**
> Every snippet in Tier 1 has been reported from the actual Citi Karat workbook. Do these until instant. Then Tier 2.

---

## Priority Table

| Rank | Trap | Tier | Confirmed source |
|:----:|------|:----:|-----------------|
| 1 | Shared static list (mutable default arg analog) | 🔴 1 | Workbook |
| 2 | `==` vs `.equals()` + Integer cache + String pool | 🔴 1 | Workbook + community-heavy |
| 3 | Lambda captures non-final loop var | 🔴 1 | Workbook + community-heavy |
| 4 | Race condition on `int++` | 🔴 1 | Workbook + community-heavy |
| 5 | String `+` left-to-right with numbers | 🔴 1 | Workbook |
| 6 | `printf` too few args → runtime exception | 🔴 1 | Workbook |
| 7 | Unterminated string literal → compile error | 🟡 2 | Workbook |
| 8 | Primitive assignment vs reference nulling | 🟡 2 | Workbook |
| 9 | For-loop → Stream rewrite | 🟡 2 | Workbook |
| 10 | Lambda captured mutation OK, reassignment not | 🟡 2 | Workbook |

**GEMINI HOOK.** Additional community-reported snippets go in a "Tier 3 — Community-reported" section below when you paste Gemini results into `GEMINI_RESULTS.md`.

---

## The 3-step answer template (every snippet, no exceptions)

```
Step 1 — COMPILES?     Yes / No. Say this FIRST. About 20% don't compile.
Step 2 — OUTPUT.       Exact string with newlines, OR exact exception class name.
Step 3 — MECHANISM.    Precise vocabulary: intern pool, Integer cache, effectively final,
                       JMM, autoboxing, left-to-right associativity, etc.
Bonus  — FIX.          One-liner if asked.
```

**Do NOT** guess output for code that doesn't compile.
**Do NOT** say "it throws an exception" — name the class.
**Do NOT** say "the loop variable thing" — say "effectively final rule".

---

## Tier 1 — Drill to instant

### Q1. Shared static list

```java
class Store {
  private static final List<Integer> LL = new ArrayList<>();
  public static List<Integer> getValue(int a) {
    LL.add(a);
    return LL;
  }
  public static void main(String[] args) {
    System.out.println(getValue(10));
    System.out.println(getValue(11));
    System.out.println(getValue(12));
  }
}
```

**Compiles?** Yes.
**Output.**
```
[10]
[10, 11]
[10, 11, 12]
```
**Mechanism.** `LL` is a shared static field. Every call mutates and returns the same `ArrayList`. `final` locks the reference, not the referent. Python analog: mutable default argument.
**Fix.** Fresh list each call: `return new ArrayList<>(List.of(a));`. Or drop `static`.

---

### Q2. `==` vs `.equals()` + Integer cache + String pool

```java
String a = "hello"; String b = "hello";
String c = new String("hello");
System.out.println(a == b);      // ?
System.out.println(a == c);      // ?
System.out.println(a.equals(c)); // ?

Integer x=127, y=127, z=128, w=128;
System.out.println(x == y);      // ?
System.out.println(z == w);      // ?
System.out.println(z.equals(w)); // ?
```

**Compiles?** Yes.
**Output.** `true / false / true / true / false / true`.
**Mechanism.**
- String literals share the intern pool → `a` and `b` same reference.
- `new String("hello")` allocates outside the pool → different reference.
- `.equals` = content.
- `Integer` autoboxing caches -128..127 → 127 shared, 128 fresh.
**Fix.** Always `.equals()` for object content.

---

### Q3. Lambda captures non-final loop variable

```java
List<Supplier<Integer>> functions = new ArrayList<>();
for (int i = 0; i < 3; i++) {
    functions.add(() -> i);
}
```

**Compiles?** **No.** *"local variables referenced from a lambda expression must be final or effectively final"*.
**Mechanism.** Lambdas capture by value; require effectively final. `i++` reassigns each iteration → not effectively final.
**Fix.**
```java
for (int i = 0; i < 3; i++) {
    final int captured = i;
    functions.add(() -> captured);
}
// prints 0, 1, 2
```

---

### Q4. Race condition on `int++`

```java
class Counter {
  int value = 0;
  void inc() { value++; }
}
// Two threads each call c.inc() 100_000 times.
System.out.println(c.value);
```

**Compiles?** Yes.
**Output.** Non-deterministic, almost always **less than 200 000**. Lost-update race.
**Mechanism.** `value++` = getfield / iadd / putfield — three bytecodes. Threads can interleave → one increment lost. JMM does not guarantee atomicity for compound ops.
**Fixes (three).**
1. `synchronized void inc() { value++; }` — monitor lock.
2. `AtomicInteger value; void inc() { value.incrementAndGet(); }` — lock-free CAS.
3. `Lock l = new ReentrantLock(); void inc() { l.lock(); try { value++; } finally { l.unlock(); } }`.

**Follow-up.** *"Does `volatile` fix it?"* No. `volatile` gives visibility, not atomicity for compound ops.

---

### Q5. String `+` left-to-right with numbers

```java
int age = 30; String name = "Alice";
System.out.println("User: " + name + ", Age: " + age);
System.out.println("Age: " + 1 + 2);
System.out.println("Age: " + (1 + 2));
```

**Compiles?** Yes.
**Output.**
```
User: Alice, Age: 30
Age: 12
Age: 3
```
**Mechanism.** `+` is left-associative. Once the left operand is `String`, the right operand is converted via `String.valueOf` and concatenated. Parentheses force integer addition first.

---

### Q6. `printf` too few args

```java
System.out.printf("%s%s abc", "hi");
```

**Compiles?** Yes (`printf` is varargs — compiler cannot count specifiers).
**Output.** Throws `java.util.MissingFormatArgumentException` at runtime.
**Mechanism.** One arg per specifier required. Two `%s`, one arg → missing arg at runtime.
**Fix.** `printf("%s%s abc", "hi", "there");` → `hithere abc`.

---

## Tier 2 — Drill hard

### Q7. Unterminated string literal

```java
System.out.println("the cat + "wearing the hat");
```

**Compiles?** **No.**
**Mechanism.** Lexer consumes `"the cat + "` as a complete literal. Then sees `wearing` — an identifier — invalid syntax.
**Fix — three options.**
- Escape: `"\"the cat\" + \"wearing the hat\""`.
- Concatenate: `"the cat " + "wearing the hat"`.
- Text block (Java 15+): `"""the cat + wearing the hat"""`.

---

### Q8. Primitive assignment vs reference nulling

```java
int a = 5;
int b = a;
a = a + 10;
System.out.println(a);  // ?
System.out.println(b);  // ?

List<Integer> a2 = new ArrayList<>(List.of(1,2,3));
List<Integer> b2 = a2;
a2 = null;
System.out.println(b2); // ?
```

**Compiles?** Yes.
**Output.**
```
15
5
[1, 2, 3]
```
**Mechanism.**
- Primitives copy by value.
- Reference assignment copies the reference. Nulling `a2` clears only that one reference; `b2` still holds a live reference → the `ArrayList` remains reachable and not GC'd.

---

### Q9. For-loop → Stream rewrite

```java
// Before
List<Integer> squares = new ArrayList<>();
for (int i = 0; i < 10; i++) {
    if (i % 2 == 0) squares.add(i * i);
}
```

**Rewrite (Java 8+):**
```java
List<Integer> squares = IntStream.range(0, 10)
    .filter(i -> i % 2 == 0)
    .mapToObj(i -> i * i)
    .toList();
```

**Notes.**
- `IntStream` avoids boxing in range/filter.
- `mapToObj` boxes only for the final collection.
- `.toList()` (Java 16+) is shorter and unmodifiable.
- For mutable: `.collect(Collectors.toCollection(ArrayList::new))`.

---

### Q10. Captured mutation OK, reassignment not

```java
List<String> cookies = new ArrayList<>();

// (a)
Consumer<List<String>> addCookie = x -> x.add("cookie");
addCookie.accept(cookies);
System.out.println(cookies);

// (b)
Runnable r = () -> cookies = new ArrayList<>();
```

**Compiles?**
- (a) Yes. Output: `[cookie]`.
- (b) **No.** Same effectively-final error as Q3.
**Mechanism.** Effectively-final constrains the *variable*, not the *object*. Mutation via method call is fine; reassignment is not.
**Fix (if reassignment needed).** Wrap in `AtomicReference<List<String>>`; set via `ref.set(...)`.

---

## Tier 3 — Community-reported (paste Gemini output here)

<!-- GEMINI_MERGE_MARKER: paste Gemini's Phase-3-style snippets here. Format each entry as:

### QN. Title
[Java code]
Compiles? / Output / Mechanism / Fix

I will re-rank into Tier 1/2 if any prove high-frequency. -->

---

## §Cheat Sheet — Rapid-Fire (aloud, 20 sec each)

Cover the answer. Say your version.

1. **Static list returning growing list?** `[10]` / `[10,11]` / `[10,11,12]`. Shared static field.
2. **`"hello" == new String("hello")`?** `false`. `new` allocates outside intern pool.
3. **`Integer 127 == 127` vs `128 == 128`?** `true` / `false`. Cache -128..127.
4. **Lambda references loop var `i`?** Compile error. Effectively final rule. Copy to fresh final local.
5. **`int++` from two threads, final value?** Non-deterministic, `< 200_000`. Race. Fix: `AtomicInteger.incrementAndGet()`.
6. **Does `volatile` fix `x++`?** No. Visibility not atomicity.
7. **`"Age: " + 1 + 2`?** `Age: 12`. Left-to-right; parentheses force arithmetic first.
8. **`printf("%s%s abc", "hi")`?** `MissingFormatArgumentException` at runtime.
9. **`println("the cat + "wearing")` — compiles?** No — lexer terminates at inner `"`.
10. **`int b = a; a += 10;` — is `b` changed?** No. Primitive copy.
11. **`b2 = a2; a2 = null;` — can we still access via `b2`?** Yes. Nulling one reference doesn't affect the other.
12. **Rewrite `for (i=0;i<10;i++) if (i%2==0) add(i*i)` as stream?** `IntStream.range(0,10).filter(i->i%2==0).mapToObj(i->i*i).toList()`.
13. **Lambda mutates list vs reassigns?** Mutation OK, reassignment compile error.
14. **What's the mechanism vocabulary?** intern pool / Integer cache / effectively final / JMM / autoboxing / left-to-right / left operand determines operator / AutoCloseable.

---

## Exact exception classes to have on the tip of your tongue

| Trap | Exception |
|------|-----------|
| `printf` short an arg | `java.util.MissingFormatArgumentException` |
| `printf` type mismatch | `java.util.IllegalFormatConversionException` |
| Stream terminal op used twice | `java.lang.IllegalStateException` |
| Structural mod during iteration | `java.util.ConcurrentModificationException` |
| Null autoboxing | `java.lang.NullPointerException` |
| `List.of(...)` mutation | `java.lang.UnsupportedOperationException` |
| `Integer.parseInt("foo")` | `java.lang.NumberFormatException` |
| Divide `int` by 0 | `java.lang.ArithmeticException` (`int` only — `double / 0.0` gives `Infinity`/`NaN`, no exception) |
| Array OOB | `java.lang.ArrayIndexOutOfBoundsException` |
| Cast fails | `java.lang.ClassCastException` |

---

[← 01 Phase 1 Quick-fire](./01_phase1_quickfire.md) · [→ 03 Phase 3 Multi-part](./03_phase3_multipart.md)
