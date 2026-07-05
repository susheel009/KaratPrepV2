# 02 — Workbook Questions (10 from v2 doc)

> **Source:** the earlier Citi Karat workbook doc (`v2/Karat Java Study Guide - Phase 3 and 4.docx`). Ten canonical Phase 3 snippets. Second-priority after the v3 doc's 2 questions, but still directly reported from Citi Karat.

Each question uses the 3-step template: **Compiles? → Output/Exception → Mechanism → Fix**.

---

## Q1 — Shared static list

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
**Mechanism.** `LL` is a static field — one instance shared across all calls. Every `getValue` mutates and returns the same `ArrayList`. `final` locks the reference, not the referent. Python-mutable-default-arg analog.
**Fix.** Fresh list per call (`return new ArrayList<>(List.of(a));`) or make it a per-instance field.

---

## Q2 — String + int left-to-right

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
**Mechanism.** `+` is left-associative. Once left operand is `String`, right operand converted via `String.valueOf` and concatenated. `"Age: " + 1` → `"Age: 1"`, then `+ 2` → `"Age: 12"`. Parens force arithmetic first.

---

## Q3 — Lambda captures non-final loop variable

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

## Q4 — `==` vs `.equals()` + Integer cache + String pool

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
- String literals share intern pool → `a==b` true.
- `new String("hello")` outside pool → `a==c` false.
- `.equals` = content.
- `Integer` cache -128..127 → 127 shared, 128 fresh.

**Rule.** Always `.equals()` for object content comparison.

---

## Q5 — `printf` too few args

```java
System.out.printf("%s%s abc", "hi");
```

**Compiles?** Yes (varargs, compiler can't count specifiers).
**Output.** Throws `java.util.MissingFormatArgumentException` at runtime.
**Mechanism.** One arg per specifier required. Two `%s`, one arg → missing at runtime.
**Fix.** `printf("%s%s abc", "hi", "there");` → `hithere abc`.

---

## Q6 — Unterminated string literal

```java
System.out.println("the cat + "wearing the hat");
```

**Compiles?** **No.**
**Mechanism.** Lexer consumes `"the cat + "` as a complete literal. Then sees `wearing` — an identifier, not valid syntax there.
**Fix (three options).**
- Escape: `"\"the cat\" + \"wearing the hat\""`.
- Concatenate: `"the cat " + "wearing the hat"`.
- Text block (Java 15+): `"""the cat + wearing the hat"""`.

---

## Q7 — Primitive assignment vs reference nulling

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
- Reference assignment copies the reference. Nulling `a2` clears only that one reference; `b2` still holds a live reference → object still reachable, not GC'd.

---

## Q8 — For-loop → Stream rewrite

```java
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
    .toList();   // Java 16+; else Collectors.toList()
```

**Notes.** `IntStream` avoids boxing in filter. `mapToObj` boxes only for the final collection. `.toList()` returns an unmodifiable list.

---

## Q9 — Captured mutation OK, reassignment not

```java
List<String> cookies = new ArrayList<>();

// (a) mutating the captured object
Consumer<List<String>> addCookie = x -> x.add("cookie");
addCookie.accept(cookies);
System.out.println(cookies);

// (b) reassigning the captured local
Runnable r = () -> cookies = new ArrayList<>();
```

**Compiles?**
- (a) Yes. Output: `[cookie]`.
- (b) **No.** Effectively-final violation.
**Mechanism.** Effectively-final constrains the variable, not the object. Mutation via method call is fine; reassignment is not.
**Fix (if reassignment needed).** `AtomicReference<List<String>>`; `ref.set(...)` inside lambda.

---

## Q10 — Race condition on `int++`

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
**Mechanism.** `value++` = getfield / iadd / putfield — three bytecodes. Threads can interleave → increments lost. JMM does not guarantee atomicity for compound ops.
**Fixes (three).**
1. `synchronized void inc() { value++; }` — monitor lock.
2. `AtomicInteger value; void inc() { value.incrementAndGet(); }` — lock-free CAS.
3. `Lock l = new ReentrantLock(); void inc() { l.lock(); try { value++; } finally { l.unlock(); } }`.

**Follow-up:** *"Does `volatile` fix it?"* No. `volatile` gives visibility, not atomicity.

---

[← 01_ACTUAL_INTERVIEW_QUESTIONS](./01_ACTUAL_INTERVIEW_QUESTIONS.md) · [→ 03_MOST_ASKED_GEMINI.md](./03_MOST_ASKED_GEMINI.md)
