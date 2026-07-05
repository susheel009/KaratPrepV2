# 02 — Java Core Depth (OOP, Immutability, Exceptions, Stack vs Heap)

> Depth reference. Read only if a Tier-1 answer felt shaky when you said it aloud in the drill.

---

## OOP fundamentals (30-sec answers each)

### The 4 pillars
- **Encapsulation** — bundle data + methods that operate on it; hide internals behind `private`. Access via `public`/`protected` methods.
- **Inheritance** — subclass reuses + extends parent. `class Dog extends Animal`. Single inheritance (extends one class), multiple interface implementation.
- **Polymorphism** — same operation, different behavior by type. `Animal a = new Dog(); a.speak();` dispatches to `Dog.speak()` at runtime.
- **Abstraction** — expose what the object does, hide how. Interfaces + abstract classes.

### `interface` vs `abstract class` — when to use which
- **Interface** — no state (until Java 8: also no default methods). Multiple inheritance. Use for **capability** contract (`Comparable`, `Runnable`).
- **Abstract class** — can have state + constructors + default implementations. Single inheritance. Use when subclasses share code AND state.
- Java 8+: interfaces have `default` methods (with impl) and `static` methods. Java 9+: `private` interface methods.

### Overloading vs overriding
- **Overloading** — same name, different parameters, resolved at COMPILE time. Return type differences alone don't disambiguate.
- **Overriding** — same signature, subclass replaces parent's impl. Resolved at RUNTIME (dynamic dispatch, via vtable).
- **Fields are NEVER dispatched** — they resolve by declared type (compile-time). This is the "field hiding" trap in v2 doc-adjacent questions.

### Composition vs inheritance
- Prefer composition. *"Has-a" beats "is-a"* when the relationship is behavioral, not taxonomic.
- Inheritance couples subclass to parent's internals (fragile base class problem).
- Composition = one class holds another as a field, delegates to it. Change internal implementation without breaking clients.

---

## Immutability

### Why immutability?
- Thread-safe by default (no shared mutable state).
- Safe to share across boundaries (cache, return values, `HashMap` keys).
- Easier reasoning — no "who changed this?" bugs.

### How to make a class immutable (checklist)
1. Class is `final` (or all constructors private + no subclassing possible).
2. All fields are `private final`.
3. No setters.
4. Fields initialised in constructor.
5. If a field is a mutable object (`List`, `Date`, etc.), **defensively copy** on the way in AND on the way out.

```java
public final class Point {
    private final int x, y;
    public Point(int x, int y) { this.x = x; this.y = y; }
    public int getX() { return x; }
    public int getY() { return y; }
}

public final class Trip {
    private final String name;
    private final List<Point> stops;
    public Trip(String name, List<Point> stops) {
        this.name = name;
        this.stops = List.copyOf(stops);   // defensive copy in
    }
    public List<Point> getStops() { return stops; }   // already unmodifiable
}
```

### `String` is the reference implementation
- `final class String`.
- All fields `private final`.
- Every method returns a new `String` (never modifies `this`).
- **Trap:** `s.toUpperCase()` return value must be captured; `s` doesn't change.

### Records (Java 16+) — immutability by default
```java
public record Point(int x, int y) {}
```
Generates: private final fields, canonical constructor, accessors (`x()`, `y()`), `equals`, `hashCode`, `toString`. Shallow immutability — a `record` with a `List` field shares the list.

---

## Exception handling

### Hierarchy
```
Throwable
├── Error (unchecked)        — OutOfMemoryError, StackOverflowError. Don't catch.
└── Exception
    ├── RuntimeException (unchecked)   — NPE, IAE, ISE, IOB, CCE, NFE
    └── (checked)            — IOException, SQLException, InterruptedException
```

### Rules for good exception handling
- **Fail fast.** Don't swallow. Empty `catch(Exception e){}` is a bug.
- **Catch specific.** `catch(IOException)` before `catch(Exception)`.
- **Wrap, don't lose.** Rethrow as domain-specific exception, but keep original as cause: `throw new PricingException("bad row", e);`.
- **`finally` runs.** Cleanup here. **BUT don't `return` from `finally`** — it overrides the try/catch return silently (Gemini snippet #5 trap).
- **Try-with-resources.** For anything `AutoCloseable`.

### `throws` vs `throw`
- **`throws`** — in method signature, declares checked exceptions the method may propagate.
- **`throw`** — statement that raises an exception now.

### Common runtime exceptions to name accurately
| Name | Cause |
|------|-------|
| `NullPointerException` | Dereferencing `null` |
| `ArrayIndexOutOfBoundsException` | Array index outside `[0, length)` |
| `IndexOutOfBoundsException` | Collection index outside `[0, size)` |
| `ClassCastException` | Invalid downcast |
| `NumberFormatException` | `Integer.parseInt("foo")` |
| `IllegalArgumentException` | Method argument violates contract |
| `IllegalStateException` | Object in wrong state (e.g., reusing consumed `Stream`) |
| `ConcurrentModificationException` | Iterating collection while modifying it structurally |
| `UnsupportedOperationException` | Mutating an immutable collection (`List.of(...).add()`) |
| `ArithmeticException` | Integer division by zero |
| `MissingFormatArgumentException` | `printf` fewer args than specifiers |

---

## Stack vs heap

### What lives where

| Data | Location |
|------|----------|
| Local primitive (int, boolean, ...) | Stack |
| Local reference (`String s = ...`) | Stack (the reference); heap (the referred `String`) |
| Object fields (all types) | Heap (inside the owning object) |
| Static fields | Method area / metaspace (not on any thread's stack) |
| Method invocation frame | Stack (LIFO push on call, pop on return) |
| `String` literals | String pool (part of heap, since Java 7+) |

### Threading implications
- Each thread has its OWN stack. Locals are private to the thread.
- Heap is SHARED across threads. Concurrency issues live here.

### `StackOverflowError` vs `OutOfMemoryError`
- **`StackOverflowError`** — recursion too deep or huge stack allocation. Fix: iterative alternative, or increase `-Xss`.
- **`OutOfMemoryError: Java heap space`** — heap exhausted. Fix: `-Xmx`, or plug a leak.
- **`OutOfMemoryError: Metaspace`** — too many loaded classes (class loader leak).

---

## Common Phase 1 traps in Java core

**Trap 1 — `int` vs `Integer` in a `Map` value.**
```java
Map<String, Integer> m = new HashMap<>();
int n = m.get("missing");   // → NullPointerException (unboxing null)
```
Fix: `m.getOrDefault("missing", 0)`.

**Trap 2 — auto-unboxing null.**
```java
Integer x = null;
int y = x;   // → NullPointerException
```

**Trap 3 — array vs `List`.**
- `int[]` is a primitive-typed array. `List<Integer>` is a boxed list. `Arrays.asList(1,2,3)` returns `List<Integer>`. `Arrays.asList(new int[]{1,2,3})` returns `List<int[]>` — one element.

**Trap 4 — `switch` fall-through.**
```java
switch (x) {
    case 1: System.out.println("A");   // no break!
    case 2: System.out.println("B");
    default: System.out.println("C");
}
```
`x==1` prints A, B, C — fall-through. Fix: `break;` after each case. Or use Java 14+ arrow syntax: `case 1 -> "A";` (no fall-through).

---

[← 01_MOST_ASKED_QUESTIONS](./01_MOST_ASKED_QUESTIONS.md) · [→ 03_collections.md](./03_collections.md)
