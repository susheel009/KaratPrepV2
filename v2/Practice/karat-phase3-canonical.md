# Karat Phase 3 — Single-Class Snippets (Canonical 10)

> [← Interview structure](../00_INTERVIEW_STRUCTURE.md) · [Practice index](./karat-practice-INDEX.md) · [← Phase 2 Quick-fire](./karat-phase2-quickfire.md) · [→ Phase 4 Canonical](./karat-phase4-canonical.md)
>
> **Priority:** 🔴 Critical — ~15% of your grade · **Backs:** [01 Concurrency](../01_concurrency.md) · [02 Collections](../02_collections.md) · [03 OOP](../03_oop_language.md) · [04 Exceptions](../04_exceptions.md) · [05 Strings](../05_strings.md) · [06 Java 8+](../06_java8_plus.md)
>
> **What this file is:** the 10 exact single-class snippets reported from the Citi Karat workbook. Each has verbatim code, expected output, and mechanism. For 30+ additional look-alike drills see [`karat-debugging-problems.md`](./karat-debugging-problems.md).

## Contents

1. [The Problem](#1-the-problem) — why Phase 3 exists
2. [Walkthrough](#2-walkthrough) — 3-step answering discipline
3. [First Code](#3-first-code) — walked-through Q1
4. [Build Up — the 10 canonical snippets](#4-build-up--the-10-canonical-snippets)
   - 4.1 [Q1 — Shared static list](#41-q1--shared-mutable-state-static-list)
   - 4.2 [Q2 — String + int left-to-right](#42-q2--string-concatenation-with-numbers)
   - 4.3 [Q3 — Lambda capturing loop variable](#43-q3--lambda-capturing-a-loop-variable)
   - 4.4 [Q4 — `==` vs `.equals()`](#44-q4---vs-equals--string-pool-and-integer-cache)
   - 4.5 [Q5 — `printf` too few args](#45-q5--printf-with-wrong-number-of-format-specifiers)
   - 4.6 [Q6 — Unterminated string literal](#46-q6--unterminated-string-literal)
   - 4.7 [Q7 — Primitive vs reference assignment](#47-q7--primitive-vs-reference-assignment)
   - 4.8 [Q8 — For-loop → Stream](#48-q8--convert-a-for-loop-into-a-stream)
   - 4.9 [Q9 — Captured mutation vs reassignment](#49-q9--lambda-captured-collections)
   - 4.10 [Q10 — Race counter](#410-q10--threading-race-condition)
5. [Going Deep — cross-question insights](#5-going-deep--cross-question-insights)
6. [Memory Aids](#6-memory-aids)
7. [Cheat Sheet — Rapid-Fire Q&A](#7-cheat-sheet--rapid-fire-qa)
8. [Self-Test — variants](#8-self-test--variants)
9. [Glossary](#9-glossary)

> **How to read this file.** §1–§3 install the answering discipline. §4 is the 10 canonical snippets in order. §5 is depth for follow-ups.
> **15 minutes before the interview?** Skip to §7 Cheat Sheet.

---

## 1. The Problem

Imagine a code review where the reviewer is timing you. She pastes a 10-line Java class into the shared editor and says one of three things:

- *"What does this print?"*
- *"There's a bug — what is it?"*
- *"Fix it."*

You have about two minutes per snippet. You cannot run the code. If you fumble the answer, she moves to the next snippet without helping you. Roughly 3–5 snippets will be pasted in this round.

The trap in every snippet is the same in structure: **the code looks clean**. There is no missing semicolon, no obvious null, no `TODO`. The trap sits in a Java behaviour the reader has internalised *wrongly* — that `int++` is atomic; that `==` on `Integer` compares values; that a `final` local means the object is immutable; that a lambda captures a mutable loop variable.

Phase 3 is not testing whether you remember syntax. It is testing whether you know *what Java actually does* when you read a snippet — the intern pool, the `Integer` cache, effectively-final capture, the JMM. And it is testing whether you know the *vocabulary* to say what happened: not "it throws an error" but `MissingFormatArgumentException`; not "the loop variable is weird" but "the lambda requires effectively final locals".

The 10 questions in §4 are the ones actually reported from the Citi/Karat workbook. Master them and their variants and you will recognise about 80% of what appears in this round.

---

## 2. Walkthrough

Every snippet, no exceptions, gets the same 3-step answer:

**Step 1 — Does it compile?** Answer this first, out loud, before you predict any output. About 20% of Karat snippets are compile errors on purpose (Q3 and Q6 in our canonical set; Q9(b) is a partial compile error). If you predict output for code that doesn't compile, you have already lost the point even if your predicted output would have been correct.

**Step 2 — What is the output / exception?** If it prints, transcribe the exact output including whitespace and newlines. If it throws, name the *exact* exception class — `MissingFormatArgumentException`, `NullPointerException`, `IllegalStateException`, `ArrayIndexOutOfBoundsException`, `ConcurrentModificationException`. "It throws an exception" is worth zero points.

**Step 3 — Why?** Name the mechanism using precise vocabulary: **intern pool**, **Integer cache**, **effectively final**, **JMM / happens-before**, **autoboxing**, **left-to-right associativity**, **left operand determines operator**, **AutoCloseable**, **ConcurrentModificationException on structural modification**. If the interviewer wants more detail, they will ask. Don't lecture.

**Bonus step (only if asked)** — how would you fix it? Have a one-liner ready per snippet: "wrap the captured variable in a final local", "use `AtomicInteger.incrementAndGet()`", "add missing arg to `printf`".

**Common failure modes.**
- Skipping Step 1. You *must* say "this compiles" or "this does not compile" first.
- Predicting `123` when the correct output is `1 2 3` (with newlines).
- Guessing "it throws a NullPointerException" when the correct answer is `MissingFormatArgumentException`.
- Saying "the loop variable thing" instead of "effectively final".
- Not being able to name the fix.

See [`16 Debugging §5.1`](../16_debugging.md#51-umpire-for-debugging-interview-cadence) for the UMPIRE cadence that generalises this to any debugging problem.

---

## 3. First Code

Here is the 3-step discipline applied to **Q1 — the shared static list**. Every canonical snippet in §4 gets the same treatment.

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

**Step 1 — Compiles?** *Yes.* Static final field is initialised at class-load time; all types resolve. Nothing suspicious to the compiler.

**Step 2 — Output?**
```
[10]
[10, 11]
[10, 11, 12]
```

**Step 3 — Why?** `LL` is a **shared static field**, so every call to `getValue` mutates and returns the *same* `ArrayList` instance. `final` on a reference locks the binding, not the referent — it does not prevent `add`. This is the Java equivalent of Python's "mutable default argument" trap (`def f(x, ll=[])`).

**Fix.** Return a defensive copy or make it a per-instance field:

```java
return new ArrayList<>(List.of(a));   // fresh list every call
// OR
private final List<Integer> ll = new ArrayList<>();  // per-instance
```

Now on to the other nine, each in the same shape.

---

## 4. Build Up — the 10 canonical snippets

Each subsection reproduces the workbook prompt verbatim, gives the 3-step answer, and links out to the study file where the underlying concept is deep-dived.

---

### 4.1 Q1 — Shared mutable state (static list)

**Prompt.** What does this print, and why? Predict all three lines of output.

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

**1. Compiles?** Yes.

**2. Output.**
```
[10]
[10, 11]
[10, 11, 12]
```

**3. Why.** `LL` is a static field — one instance shared across all calls. Every `getValue` mutates and returns the same `ArrayList`. `final` locks the reference, not the contents. Python equivalent: `def f(a, ll=[])` — the default `ll` is evaluated once at `def` time.

**Fix (per intent).**
- Fresh list each call: `return new ArrayList<>(List.of(a));`
- Per-instance field: drop `static`.

**Cross-link.** [`02 Collections §mutability`](../02_collections.md) · [`03 OOP §static-fields`](../03_oop_language.md)

---

### 4.2 Q2 — String concatenation with numbers

**Prompt.** Given `int age = 30; String name = "Alice";`, what does each of these print?

```java
System.out.println("User: " + name + ", Age: " + age);
System.out.println("Age: " + 1 + 2);
System.out.println("Age: " + (1 + 2));
```

**1. Compiles?** Yes.

**2. Output.**
```
User: Alice, Age: 30
Age: 12
Age: 3
```

**3. Why.** Java `+` is left-associative. Once the left operand of `+` is a `String`, the right operand is converted to `String` via `String.valueOf` and concatenated. So `"Age: " + 1` becomes `"Age: 1"`, then `+ 2` becomes `"Age: 12"`. Parentheses force integer addition before concatenation. Python raises `TypeError` in this situation — Java implicitly converts.

**Fix (if intent was arithmetic).** Parenthesise the numeric part.

**Cross-link.** [`05 Strings §concatenation`](../05_strings.md)

---

### 4.3 Q3 — Lambda capturing a loop variable

**Prompt.** Does this compile? If yes, what does it print? If no, why, and how do you fix it?

```java
List<Supplier<Integer>> functions = new ArrayList<>();
for (int i = 0; i < 3; i++) {
    functions.add(() -> i);
}
System.out.println(functions.get(0).get());
System.out.println(functions.get(1).get());
System.out.println(functions.get(2).get());
```

**1. Compiles?** **No.** Compile error: *"local variables referenced from a lambda expression must be final or effectively final"*.

**2. Output.** N/A — does not compile.

**3. Why.** Lambdas capture local variables by value and require them to be **effectively final**. The loop variable `i` is reassigned each iteration (the `i++` step), so it is neither `final` nor effectively final.

**Fix.** Copy `i` into a fresh local inside the loop body:

```java
for (int i = 0; i < 3; i++) {
    final int captured = i;
    functions.add(() -> captured);
}
// prints 0, 1, 2
```

Each iteration creates a *new* `captured` variable, and each `captured` is used exactly once, so it is effectively final.

**Cross-link.** [`06 Java 8+ §lambdas`](../06_java8_plus.md) · [`03 OOP §effectively-final`](../03_oop_language.md)

---

### 4.4 Q4 — `==` vs `.equals()`, String pool and Integer cache

**Prompt.** Predict the boolean output of each line.

```java
String a = "hello";
String b = "hello";
String c = new String("hello");
System.out.println(a == b);        // (1)
System.out.println(a == c);        // (2)
System.out.println(a.equals(c));   // (3)

Integer x = 127, y = 127;
Integer z = 128, w = 128;
System.out.println(x == y);        // (4)
System.out.println(z == w);        // (5)
System.out.println(z.equals(w));   // (6)
```

**1. Compiles?** Yes.

**2. Output.**
```
(1) true
(2) false
(3) true
(4) true
(5) false
(6) true
```

**3. Why.**
- (1) String literals go into the **intern pool**; `a` and `b` reference the same interned instance.
- (2) `new String("hello")` allocates a fresh object outside the pool; `==` sees different references.
- (3) `.equals` compares content — both strings are `"hello"`.
- (4) `Integer` autoboxing caches values `-128..127`; both `x` and `y` reference the shared cached instance.
- (5) 128 is above the cache; each boxing creates a fresh `Integer`.
- (6) `.equals` compares content — both are 128.

**Fix / rule.** For object content comparison, **always use `.equals()`**. `==` on wrappers is a trap.

**Cross-link.** [`05 Strings §intern-pool`](../05_strings.md) · [`03 OOP §equals-hashcode`](../03_oop_language.md)

---

### 4.5 Q5 — `printf` with wrong number of format specifiers

**Prompt.** What happens when this runs?

```java
System.out.printf("%s%s abc", "hi");
```

**1. Compiles?** Yes — `printf` is varargs; the compiler cannot count specifiers vs args.

**2. Output.** Throws `java.util.MissingFormatArgumentException` at runtime, with message `Format specifier '%s'`.

**3. Why.** `printf` requires one argument per specifier. Two `%s`, one argument → missing arg at runtime. Compiler cannot enforce this because the format string is a plain runtime `String`. (Python analog: `"%s%s abc" % "hi"` raises `TypeError: not enough arguments for format string`.)

**Fix.** Supply the missing arg:
```java
System.out.printf("%s%s abc", "hi", "there");   // "hithere abc"
```

**Cross-link.** [`05 Strings §formatting`](../05_strings.md) · [`04 Exceptions §runtime-exceptions`](../04_exceptions.md)

---

### 4.6 Q6 — Unterminated string literal

**Prompt.** Will this compile? If not, why?

```java
System.out.println("the cat + "wearing the hat");
```

**1. Compiles?** **No.** Compile error.

**2. Output.** N/A.

**3. Why.** The lexer reads the first `"` and consumes `the cat + ` as a string literal (terminated at the second `"`). Then it sees `wearing` — an identifier without any operator — which is not valid syntax. Cascading errors follow.

**Fix — three options.**
- Escape the inner quotes:
  ```java
  System.out.println("\"the cat\" + \"wearing the hat\"");
  ```
- Use string concatenation:
  ```java
  System.out.println("the cat " + "wearing the hat");
  ```
- Use a text block (Java 15+):
  ```java
  System.out.println("""
      the cat + wearing the hat""");
  ```

**Cross-link.** [`05 Strings §literals-and-text-blocks`](../05_strings.md)

---

### 4.7 Q7 — Primitive assignment vs reference assignment

**Prompt.** What does this print? Then contrast with the reference case.

```java
int a = 5;
int b = a;
a = a + 10;
System.out.println(a);   // ?
System.out.println(b);   // ?

List<Integer> a2 = new ArrayList<>(List.of(1, 2, 3));
List<Integer> b2 = a2;
a2 = null;               // Java has no `del` — just null the reference
System.out.println(b2);  // ?
```

**1. Compiles?** Yes.

**2. Output.**
```
15
5
[1, 2, 3]
```

**3. Why.**
- Primitives are **copied by value**; `int b = a` copies the value `5` into `b`. Changing `a` later does not touch `b`.
- Objects are reached through references. `List<Integer> b2 = a2` copies the *reference*; both point to the same `ArrayList`. Assigning `a2 = null` only clears the one reference — `b2` still holds a reference, so the `ArrayList` is still reachable and not garbage-collected. Printing `b2` prints the list.
- Python's `del a2` removes the binding from the current scope, similar effect for a single reference. Java has no equivalent statement.

**Cross-link.** [`03 OOP §primitives-vs-references`](../03_oop_language.md) · [`07 JVM §gc-reachability`](../07_jvm.md)

---

### 4.8 Q8 — Convert a for-loop into a Stream (Java "list comprehension")

**Prompt.** Rewrite this loop as a stream-based expression.

```java
// Before
List<Integer> squares = new ArrayList<>();
for (int i = 0; i < 10; i++) {
    if (i % 2 == 0) squares.add(i * i);
}
```

**Idiomatic Java 8+ rewrite.**

```java
List<Integer> squares = IntStream.range(0, 10)
    .filter(i -> i % 2 == 0)
    .mapToObj(i -> i * i)
    .toList();
```

**Why.** Streams are the closest Java equivalent to Python list comprehensions. `IntStream` avoids boxing overhead in the range/filter stages; `mapToObj` boxes only when producing the final collection. Prefer `.toList()` (Java 16+) over `Collectors.toList()` — shorter, and the returned list is unmodifiable.

**Interviewer follow-ups likely.**
- "What if I need a mutable list?" → `.collect(Collectors.toCollection(ArrayList::new))`.
- "What about parallel?" → `.parallel()` after `range` — worth it only for large streams / expensive per-element work.
- "Any performance difference?" → Streams can be slightly slower for tiny loops due to overhead; JIT optimises most cases; measure before assuming.

**Cross-link.** [`06 Java 8+ §streams`](../06_java8_plus.md) · [`02 Collections §immutable-lists`](../02_collections.md)

---

### 4.9 Q9 — Lambda captured collections: mutation OK, reassignment not

**Prompt.** Which of these compile? Explain.

```java
List<String> cookies = new ArrayList<>();

// (a) mutating the captured object
Consumer<List<String>> addCookie = x -> x.add("cookie");
addCookie.accept(cookies);
System.out.println(cookies);

// (b) reassigning the captured local
Runnable r = () -> cookies = new ArrayList<>();
```

**1. Compiles?**
- (a) — Yes.
- (b) — **No.** Compile error: *"local variables referenced from a lambda expression must be final or effectively final"*.

**2. Output.** (a) prints `[cookie]`. (b) N/A.

**3. Why.** The **effectively final** rule constrains the *variable*, not the *object it references*. Mutating the object via a method call (`x.add(...)`) does not reassign `cookies` — it changes state reachable through it. Assigning a new `ArrayList` to `cookies` inside the lambda *would* be a reassignment; the compiler rejects that.

**Fix — if you truly need reassignment.** Wrap the reference in an `AtomicReference` or a single-element array:

```java
AtomicReference<List<String>> ref = new AtomicReference<>(new ArrayList<>());
Runnable r = () -> ref.set(new ArrayList<>());   // legal — reassigning ref.get, not `ref`
```

**Cross-link.** [`06 Java 8+ §lambdas`](../06_java8_plus.md) · [`01 Concurrency §atomic-classes`](../01_concurrency.md)

---

### 4.10 Q10 — Threading and shared state (race condition)

**Prompt.** Two threads each increment a shared int 100 000 times. What is the final value, and how do you make it correct?

```java
class Counter {
  int value = 0;
  void inc() { value++; }        // NOT atomic: read, add, write
}

Counter c = new Counter();
Runnable job = () -> { for (int i = 0; i < 100_000; i++) c.inc(); };
Thread t1 = new Thread(job);
Thread t2 = new Thread(job);
t1.start(); t2.start();
t1.join();  t2.join();
System.out.println(c.value);
```

**1. Compiles?** Yes.

**2. Output.** Some value that is *almost always less than* `200 000` and non-deterministic across runs. Classic **lost-update race condition**.

**3. Why.** `value++` compiles to three separate operations at bytecode level: `getfield` → `iadd` → `putfield`. Without synchronization, thread A can `getfield` and see `v`, thread B can also `getfield` and see `v`, both compute `v+1`, both `putfield` `v+1` — one increment is lost. There is no JMM guarantee of atomicity for compound operations.

**Fixes — three options.**

```java
// Fix 1 — synchronized method (locks the receiver monitor)
synchronized void inc() { value++; }

// Fix 2 — atomic (lock-free CAS under the hood)
AtomicInteger value = new AtomicInteger();
void inc() { value.incrementAndGet(); }

// Fix 3 — explicit lock (more flexible than synchronized)
private final Lock lock = new ReentrantLock();
void inc() {
    lock.lock();
    try { value++; } finally { lock.unlock(); }
}
```

**Interviewer follow-ups likely.**
- "What if I use `volatile`?" — Not enough. `volatile` gives visibility but not atomicity for compound operations like `x++`.
- "Which fix is fastest?" — For a hot counter, `AtomicInteger` (or `LongAdder` for very high contention). For guarded regions with multiple ops, `synchronized` or `ReentrantLock`.
- "Ties back to Phase 2?" — Yes: threads don't magically speed up CPU-bound work; done wrong they slow it down.

**Cross-link.** [`01 Concurrency §race-conditions`](../01_concurrency.md) · [`01 Concurrency §atomic-classes`](../01_concurrency.md) · [`07 JVM §jmm`](../07_jvm.md)

---

## 5. Going Deep — cross-question insights

### 5.1 JMM guarantees behind Q10

The Java Memory Model (JMM) is what makes multithreaded programs *correct*, not just *fast*. Two guarantees matter here:

- **Atomicity.** Only a subset of operations are atomic without help: read/write of `int` and reference types (except `long`/`double` on 32-bit JVMs), and every operation on `Atomic*` classes. `x++` is *not* atomic.
- **Visibility.** A write in one thread is not guaranteed to be visible to a read in another thread without a synchronisation action (`synchronized`, `volatile`, `Thread.start/join`, `Atomic*` operations, `Lock`). Without one, the reader may see a stale cached value forever.

`synchronized void inc()` and `AtomicInteger.incrementAndGet()` both give atomicity *and* visibility. `volatile` gives visibility only.

### 5.2 Effectively-final and closure-by-value (Q3 / Q9)

Java lambdas (and anonymous inner classes) capture locals **by value**. The compiler enforces effectively-final so the value is stable at capture time — if the value could change, "by value" would be surprising. The rule generalises: any local reachable from the lambda must be effectively final. This is what forces the fresh-local-in-the-loop pattern (Q3) and permits mutation-through-method-call while forbidding reassignment (Q9).

### 5.3 Intern pool vs `Integer` cache (Q4)

Two different mechanisms with similar-looking effects:

- **String intern pool.** JVM-managed hash of `String`. Populated automatically for string *literals* at class-load time. `s.intern()` puts a runtime string in. Not garbage-collected the way the heap is (interned strings live in a permanent structure).
- **`Integer` cache.** JVM caches `Integer` instances for values `-128..127`. Populated at `Integer` class init. `Integer.valueOf(int)` returns cached instances in range; `new Integer(int)` (deprecated) never does. Applies to `Long` and `Short` in the same range; `Byte` covers the full byte range; `Boolean.TRUE` / `Boolean.FALSE` are cached; `Character` cache covers `0..127` (the ASCII range).

### 5.4 `+` operator and left-to-right associativity (Q2)

Java resolves `+` left-to-right. The *left operand* determines the *operator* — once either operand is `String`, the operator is string concatenation. `"a" + 1 + 2` becomes `("a" + 1) + 2` = `"a1" + 2` = `"a12"`. Parenthesise the numeric parts if you want arithmetic first.

### 5.5 Constant folding vs runtime concat

A subtlety not in the canonical 10 but likely in follow-ups: `String s = "a" + "b";` is folded to `"ab"` at *compile time* and interned. `String s = "a" + someVariable;` is not — the compiler emits `StringBuilder` bytecode and the result is a new object. This is why `("a" + "b") == "ab"` can be `true` but `("a" + var) == "ab"` almost never is.

### 5.6 Version notes

- `List.of(...)` — Java 9+ (immutable list literal).
- Text blocks (`"""..."""`) — Java 15+.
- `records` — Java 16+.
- `Stream.toList()` — Java 16+.
- Sealed classes — Java 17+.
- Virtual threads — Java 21+ (mostly-fixes `synchronized` carrier pinning in Java 24+).

If asked to compare Java versions and you are unsure, say "on the version I use, X; I believe this changed in Java Y" — never fabricate.

---

## 6. Memory Aids

**Pattern-category tags** — recognise in 5 seconds:

| Q | Category | Trigger word in the snippet |
|:-:|----------|------------------------------|
| Q1 | Shared mutable state | `static final <Collection>` |
| Q2 | String + operator precedence | `"…" + int + int` |
| Q3 | Effectively-final capture | Lambda inside for-loop referencing `i` |
| Q4 | Identity vs equality | `==` between `String` / `Integer` |
| Q5 | Format string mismatch | `printf` / `format` with unequal specifiers-vs-args |
| Q6 | Lexing / string escape | Unescaped `"` inside a literal |
| Q7 | Copy semantics | Primitive vs reference assignment |
| Q8 | Idiom migration | For-loop with filter/map — think stream |
| Q9 | Effectively-final capture, part 2 | Lambda reassigning captured local |
| Q10 | Race condition on compound op | `++` / `+=` on shared state |

**Decision tree — "seeing `==`, what next?"**

```
Is either operand a primitive?
├─ Yes → value comparison, always.
└─ No (object == object) → reference identity.
   Is it a String?
   ├─ Literal + literal → intern pool, likely true. Verify.
   ├─ Literal + `new String("…")` → false.
   └─ Two `new String(...)` → false.
   Is it an Integer?
   ├─ Both in [-128, 127] → cache hit, true.
   └─ Either outside range → new object, false.
```

**Decision tree — "seeing a lambda, what to check?"**

```
Does the lambda reference a local from the enclosing scope?
├─ No → fine, no capture issue.
└─ Yes → is that local effectively final?
   ├─ Yes → compiles.
   └─ No → COMPILE ERROR. Suggest: copy to a fresh local, or wrap in Atomic/array.
```

**"If they ask X, first think Y" table:**

| If asked… | First think… | Then say… |
|-----------|--------------|-----------|
| Static list returning growing list | Q1 pattern | "shared static field, `final` locks the reference not the contents" |
| `"a" + 1 + 2` | Q2 pattern | "left-to-right, once left is String, right becomes String too" |
| Lambda with `i` from a loop | Q3 pattern | "effectively final rule; copy to fresh local" |
| `== "hello"` | Q4 pattern | "intern pool for literals, `new String` allocates fresh" |
| `==` on `Integer` | Q4 pattern | "cache is [-128, 127]" |
| `printf(...)` with fewer args | Q5 pattern | "`MissingFormatArgumentException` at runtime" |
| Nested `"` without escape | Q6 pattern | "compile error, lexer terminates at first inner `\"`" |
| `int b = a; a = a + 10;` | Q7 pattern | "primitives are copied by value" |
| For-loop building a filtered list | Q8 pattern | "IntStream.range + filter + mapToObj + toList()" |
| Lambda mutating vs reassigning captured var | Q9 pattern | "mutation of the object is fine; reassignment of the local is not" |
| `int++` from two threads | Q10 pattern | "lost update; `AtomicInteger.incrementAndGet` or `synchronized`" |

---

## 7. Cheat Sheet — Rapid-Fire Q&A

### Q1: Static list returning growing list — output?
**A:** `[10]` / `[10, 11]` / `[10, 11, 12]`. Shared static field mutated every call.

### Q2: `"Age: " + 1 + 2` vs `"Age: " + (1 + 2)`?
**A:** `Age: 12` and `Age: 3`. Left-to-right; parentheses force arithmetic first.

### Q3: Lambda references loop variable `i` — compiles?
**A:** No. *"Local variables referenced from a lambda expression must be final or effectively final"*. Fix: copy `i` to a fresh final local inside the loop.

### Q4: `"hello" == new String("hello")`?
**A:** `false`. `new String` allocates outside the pool. Use `.equals()`.

### Q5: `Integer.valueOf(127) == Integer.valueOf(127)` vs `Integer.valueOf(128) == Integer.valueOf(128)`?
**A:** `true` and `false`. Cache spans `-128..127`.

### Q6: `System.out.printf("%s%s abc", "hi")` — outcome?
**A:** Throws `java.util.MissingFormatArgumentException` at runtime.

### Q7: `System.out.println("the cat + "wearing the hat");` — compiles?
**A:** No — compile error. Lexer closes the string at the inner `"`. Fix with escaping, concatenation, or text block.

### Q8: `int b = a; a += 10;` vs `List b2 = a2; a2 = null;`?
**A:** `b` stays at the original value (primitive copy). `b2` still prints the list (reference nulling only clears one reference).

### Q9: Rewrite `for (i in 0..10) if (i%2==0) add(i*i)` as a stream?
**A:** `IntStream.range(0,10).filter(i -> i%2==0).mapToObj(i -> i*i).toList();`

### Q10: Lambda mutates the captured list vs reassigns it — legal?
**A:** Mutating (`x.add(...)`) is legal — you're calling a method. Reassigning (`cookies = new ArrayList<>()`) is a compile error — captured locals must be effectively final.

### Q11: Two threads each do `value++` 100 000 times, final value?
**A:** Non-deterministic, almost always less than 200 000. Lost-update race. Fix: `synchronized`, `AtomicInteger.incrementAndGet()`, or `ReentrantLock`.

### Q12: `volatile` fixes `value++`?
**A:** No. `volatile` gives visibility, not atomicity. Compound ops still race.

---

## 8. Self-Test — variants

Each variant is a small mutation of one canonical snippet — the interviewer may reuse the same trap with a twist.

**Easy — predict output aloud in 30 sec.**
- [ ] Variant of Q1: what if `LL` is `static` but not `final`?
- [ ] Variant of Q2: `"Age: " + 1 + 2 + "."` — what prints?
- [ ] Variant of Q4: `String a = "abc" + "def"; String b = "abcdef"; a == b?`
- [ ] Variant of Q4: `Integer x = 200; int y = 200; x == y?` (autobox trap).
- [ ] Variant of Q7: `List<Integer> a = new ArrayList<>(); List<Integer> b = a; a.add(99); b?`

**Medium — predict + name the mechanism in 45 sec.**
- [ ] Variant of Q3: `IntStream.range(0,3).forEach(i -> functions.add(() -> i));` — does this compile? Why?
- [ ] Variant of Q5: `String.format("%d + %d = %d", 1, 2, 3, 4)` — throws? Prints?
- [ ] Variant of Q9: `int[] wrapper = {0}; Runnable r = () -> wrapper[0]++;` — legal?
- [ ] Variant of Q10: `AtomicInteger v = new AtomicInteger(); v.set(v.get() + 1);` — race-free?
- [ ] Variant of Q4: `Integer a = 128, b = 128; a.equals(b)?`

**Hard — predict + mechanism + fix + version note in 60 sec.**
- [ ] Variant of Q3 + Q9: given a lambda that both reads and mutates state — how do you refactor to be JMM-safe under concurrency?
- [ ] Variant of Q10: implement `inc()` using `LongAdder` and explain when it beats `AtomicLong`.
- [ ] Variant of Q6: text block `"""\"the cat\""""` — does it compile? What are the escape rules inside a text block?
- [ ] Variant of Q8: parallelise Q8's stream — when does parallelism help and when does it lose?
- [ ] Variant of Q1: replace `ArrayList` with `CopyOnWriteArrayList` and describe how the trap changes under concurrent reads.

---

## 9. Glossary

| Term | Plain-English meaning |
|------|----------------------|
| **`AtomicInteger`** | Wrapper offering atomic operations on an `int` via lock-free CAS. `incrementAndGet()` is `x++` done right. |
| **Autoboxing** | Compiler-inserted conversion between primitives (`int`) and wrappers (`Integer`). |
| **`ConcurrentModificationException`** | Thrown when a collection is structurally modified during iteration by an iterator that wasn't aware of the change. |
| **Effectively final** | A local variable never reassigned after its initialization. Can be captured by lambdas without `final`. |
| **Happens-before** | JMM relation: everything one thread wrote is visible to a thread that observes the paired synchronisation action. |
| **`IllegalStateException`** | Thrown when an object's state doesn't permit the requested operation (e.g., reusing a consumed `Stream`). |
| **Integer cache** | JVM-cached wrapper instances for `-128..127`, shared across all boxed references in that range. |
| **Intern pool** | JVM-managed hash of `String` instances. Literals are auto-interned. |
| **JMM (Java Memory Model)** | Rules governing when writes by one thread must be visible to reads by another. |
| **`LongAdder`** | Higher-throughput alternative to `AtomicLong` under heavy contention — striped counter. |
| **`MissingFormatArgumentException`** | Runtime exception thrown by `printf` / `String.format` when a format specifier has no corresponding argument. |
| **`ReentrantLock`** | Explicit `Lock` implementation; more flexible than `synchronized` (tryLock, timed lock, fairness, interruptible). |
| **`Supplier<T>`** | Functional interface `T get()`. Used in Q3 to store computations for later. |
| **Text block** | Multi-line string literal in `"""..."""` (Java 15+). |
| **`toList()` (Stream)** | Terminal operation returning an unmodifiable list (Java 16+). Prefer over `Collectors.toList()`. |
| **`volatile`** | Field modifier providing *visibility* (writes seen by other threads) but not *atomicity* for compound ops. |

---

[← Interview structure](../00_INTERVIEW_STRUCTURE.md) · [Practice index](./karat-practice-INDEX.md) · [← Phase 2 Quick-fire](./karat-phase2-quickfire.md) · [→ Phase 4 Canonical](./karat-phase4-canonical.md)

[↑ Back to top](#karat-phase-3--single-class-snippets-canonical-10)
