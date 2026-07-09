# 01 — Concepts Prioritized for Debugging

> Depth for the traps. Read only if you fumbled a snippet.

Ranked by how often they show up in the traps we've catalogued.

---

## 1. Reference identity vs value equality (`==` vs `.equals()`)

**Core rule.** `==` on objects compares reference identity. `.equals()` compares content (if overridden).

**Traps this covers:** prep doc Q2, workbook Q4, community #8.

**The 5 sub-traps:**

### 1.1 Integer cache
Autoboxing caches Integer values `-128..127`. Same value in range = same cached instance. Outside range = fresh instance each time. Also applies to `Long`, `Short`, `Byte` (full range), `Character (0..127)`, `Boolean` (TRUE/FALSE).
```java
Integer.valueOf(127) == Integer.valueOf(127) // true (cache)
Integer.valueOf(128) == Integer.valueOf(128) // false (fresh)
```

### 1.2 String intern pool
String literals go into the intern pool at class-load time. `new String("x")` allocates outside the pool.
```java
"hello" == "hello"                    // true (same interned)
"hello" == new String("hello")        // false (heap)
"hello" == "hello".intern()           // true
new String("hello").intern() == "hello" // true
```

### 1.3 Constant folding
`"a" + "b"` at compile time is folded to `"ab"` and interned. `"a" + variable` is not folded — runtime `StringBuilder`.
```java
String s1 = "a" + "b";     // folded → "ab" in pool
String s2 = "ab";
s1 == s2                    // true
String x = "a";
String s3 = x + "b";        // runtime concat → new object
s3 == s1                    // false
```

### 1.4 Overloading vs overriding `equals`
`Object.equals(Object)` is the target. Defining `equals(MyClass)` is an overload, not an override — `contains`, `HashSet`, etc. call the `Object`-typed one → falls back to identity. Always use `@Override`.

### 1.5 Autoboxing of null
Boxed null → unboxing → `NullPointerException`.
```java
Integer x = null;
int y = x;   // NPE
```

---

## 2. `hashCode` / `equals` contract

**Core rule.** Override both together. Break the contract → `HashMap`/`HashSet` silently misbehave.

**Traps this covers:** community #4.

**Contract:**
1. If `a.equals(b)`, then `a.hashCode() == b.hashCode()`.
2. Same object → same hash (unless equals-relevant fields change).
3. `equals` reflexive, symmetric, transitive, consistent.
4. `a.equals(null)` → false.
5. Collisions (unequal objects with same hash) are legal — hurt performance, not correctness.

**Boilerplate.**
```java
@Override
public boolean equals(Object o) {
    if (this == o) return true;
    if (!(o instanceof MyClass)) return false;
    MyClass m = (MyClass) o;
    return Objects.equals(this.field, m.field);
}
@Override
public int hashCode() {
    return Objects.hash(field1, field2);
}
```

**Records give this for free** (Java 16+).

---

## 3. Effectively final + closure capture

**Core rule.** Lambdas + anonymous classes capture locals **by value**. Compiler enforces effectively-final so the value is stable.

**Traps this covers:** workbook Q3, workbook Q9.

**Two sub-traps:**

### 3.1 Loop variable
```java
for (int i = 0; i < 3; i++) {
    tasks.add(() -> i);   // COMPILE ERROR — i is reassigned by i++
}
// Fix:
for (int i = 0; i < 3; i++) {
    final int captured = i;
    tasks.add(() -> captured);
}
```

### 3.2 Reassignment vs mutation
```java
List<String> l = new ArrayList<>();
Runnable ok = () -> l.add("x");                    // OK — mutation
Runnable bad = () -> l = new ArrayList<>();         // COMPILE ERROR — reassignment
```

To reassign, wrap in `AtomicReference` or a single-element array.

---

## 4. String immutability

**Core rule.** Every "mutation" on `String` returns a NEW `String`. The original is unchanged.

**Traps this covers:** community #7.

```java
String s = "abc";
s.toUpperCase();       // RETURN VALUE DISCARDED
System.out.println(s); // still "abc"

s = s.toUpperCase();   // FIX
System.out.println(s); // "ABC"
```

Chain: `s.trim().toLowerCase().replace(" ", "-")` builds intermediate Strings — for hot loops use `StringBuilder`.

---

## 5. Pass by value + object references

**Core rule.** Java is strictly pass-by-value. For objects, the value is a copy of the reference. Mutating through the reference affects the caller. Reassigning the local doesn't.

**Traps this covers:** community #2.

```java
void mutate(Node n) { n.name = "x"; }    // caller sees change
void reassign(Node n) { n = new Node(); } // caller doesn't
```

---

## 6. Concurrent modification during iteration

**Core rule.** Structural modification of a collection during iteration by that collection's iterator → `ConcurrentModificationException`.

**Traps this covers:** community #1.

**Fixes:**
- `Iterator.remove()`.
- `Collection.removeIf(pred)` (Java 8+).
- `CopyOnWriteArrayList` (reads and writes are safe concurrently — writes are expensive).
- `ConcurrentHashMap` (thread-safe iteration).

---

## 7. `run()` vs `start()` on `Thread`

**Core rule.** `start()` creates a new thread and invokes `run()` on it. `run()` invokes synchronously on caller thread — no threading.

**Traps this covers:** community #3.

Never call `t.run()` unless you specifically want synchronous execution.

---

## 8. `finally` + return + exception behavior

**Core rules:**
- `finally` runs after try/catch even if try returns or throws.
- `finally` runs after `System.exit(0)` is NOT called (rare exception).
- `return` in `finally` overrides try/catch return SILENTLY — never do this.
- Exception thrown in `finally` REPLACES exception from try — use try-with-resources instead.
- Return values are snapshotted BEFORE `finally` runs (so `finally` mutating a local doesn't change the returned value).

**Traps this covers:** community #5.

---

## 9. Autoboxing / unboxing pitfalls

**Rules:**
- `int x = Integer.getMaybeNull();` → NPE on null.
- `Integer.valueOf(1) == Integer.valueOf(1)` → true (cache).
- `Integer.valueOf(200) == Integer.valueOf(200)` → false.
- Compound ops on Integer are TWO boxings: read + write.
- Primitive stream + boxing overhead — use `IntStream` where possible.

**Traps this covers:** community #6.

---

## 10. Exception hierarchy + catch ordering

**Rules:**
- Catch specific before general. Reverse → unreachable catch block, compile error.
- `Throwable → Error / Exception → RuntimeException`.
- `throws` clause propagates.
- `finally` always runs (except `System.exit`).
- Multi-catch: `catch (IOException | ParseException e)`.

**Traps this covers:** community #9.

---

## 11. Class initialization order

**Rules:**
1. Static initializers, in declaration order, ONCE per class load.
2. Instance initializers + field initializers, in declaration order, EVERY constructor call, BEFORE constructor body.
3. Constructor body.

**With inheritance:**
- Parent static → child static → parent instance init → parent constructor → child instance init → child constructor.

**Traps this covers:** community #10.

---

## 12. Field hiding + static hiding (bonus trap)

**Rule.** Fields and static methods are dispatched by DECLARED type, NOT runtime type. Only instance methods use dynamic dispatch.

```java
class Animal { String name = "animal"; }
class Dog extends Animal { String name = "dog"; }

Animal a = new Dog();
System.out.println(a.name);   // "animal" (field by declared type)

class A { static void f() { System.out.println("A"); } }
class B extends A { static void f() { System.out.println("B"); } }
A x = new B();
x.f();   // "A" (static by declared type)
```

Only OVERRIDDEN instance methods dispatch. Fields hide, statics hide.

---

## 13. `switch` fall-through

**Rule.** Missing `break` executes subsequent cases. Use `break;` or Java 14+ arrow syntax.

```java
switch (x) {
    case 1 -> "A";   // arrow — no fall-through
    case 2 -> "B";
    default -> "C";
}
```

---

## 14. Integer overflow

**Rules:**
- `int` overflows silently. `Integer.MAX_VALUE + 1 == Integer.MIN_VALUE`.
- `int + long` promotes int → long BEFORE arithmetic. But `int + int` stays int.
- `int * 1000 * 1000 * 1000 * 1000` overflows silently.
- Force long: append `L` to at least one operand: `1000L * ...`.
- Detect overflow: `Math.addExact(a, b)`, `Math.multiplyExact(a, b)` throw `ArithmeticException`.

---

## 15. `printf` / `String.format` mismatch

**Rules:**
- Fewer args than specifiers → `MissingFormatArgumentException`.
- Wrong type → `IllegalFormatConversionException` (e.g., `%d` with a `String`).
- Extra args are silently ignored.
- `%s` accepts anything (calls `.toString()`).
- `%n` is platform-specific newline.

---

## 16. Text blocks (Java 15+)

**Rules:**
- `"""..."""`.
- First line after `"""` MUST be a newline; closing `"""` position sets left-margin indent (trimmed from every line).
- `\"` still escapes if needed; single `"` is fine mid-block.
- Interpolation not supported; use `.formatted(...)` (Java 15+):
```java
String s = """
    Hello, %s
    """.formatted(name);
```

---

## Common vocabulary that scores

| If you say... | Interviewer thinks |
|---------------|--------------------|
| "reference identity" | Senior |
| "value equality" | Senior |
| "intern pool" / "constant pool" | Senior |
| "Integer cache" | Senior |
| "effectively final" | Senior |
| "happens-before" | Senior |
| "atomicity vs visibility" | Senior |
| "structural modification" | Senior |
| "compound operation" | Senior |
| "the map key thing" | Junior |
| "the loop variable thing" | Junior |
| "it kind of..." | Junior |

---

[← 00_README](./00_README.md) · [→ Question bank](./02_question_bank.md) · [Solutions](./03_solutions.md)
