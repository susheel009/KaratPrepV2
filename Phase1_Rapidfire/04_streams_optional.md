# 04 — Streams + `Optional` Depth

> Depth reference. Explicit prep doc topic: *"Streams: map vs flatMap, Optional usage, side effects, when not to use parallel streams."*

---

## Streams — mental model

A `Stream<T>` is a lazy pipeline of operations over a source. **Not** a data structure.

- **Source** — `list.stream()`, `Stream.of(1,2,3)`, `IntStream.range(0,10)`, `Files.lines(path)`.
- **Intermediate operations (lazy)** — `filter`, `map`, `flatMap`, `distinct`, `sorted`, `limit`, `peek`. Return a new stream.
- **Terminal operation (eager)** — triggers execution. `forEach`, `collect`, `reduce`, `count`, `findFirst`, `anyMatch`, `toList()`.

**Streams are single-use.** Terminal operation consumes the stream. Reusing → `IllegalStateException`.

---

## `map` vs `flatMap`

### `map` — 1 → 1
```java
List<Integer> lens = names.stream()
    .map(String::length)     // String → Integer
    .toList();
```

### `flatMap` — 1 → many
Each input produces a stream (0..N elements) which is then flattened.

```java
// Bookstore has List<Book>. Each Book has List<Author>. Flatten to List<Author>.
List<Author> authors = books.stream()
    .flatMap(b -> b.getAuthors().stream())
    .distinct()
    .toList();

// String → words → chars
IntStream chars = text.chars();
Stream<String> words = Stream.of(text.split("\\s+"));
```

**Rule of thumb.** If your mapper returns a `Collection<X>`, `List<X>`, or `Stream<X>`, use `flatMap`. If it returns a single `Y`, use `map`.

**Common trap.**
```java
// Wrong — creates Stream<Stream<Author>>
books.stream().map(b -> b.getAuthors().stream())

// Right — flattens to Stream<Author>
books.stream().flatMap(b -> b.getAuthors().stream())
```

---

## Collectors

Common collectors:
```java
list.stream().collect(Collectors.toList());              // pre-Java 16
list.stream().toList();                                  // Java 16+, unmodifiable

.collect(Collectors.toSet());
.collect(Collectors.toMap(User::getId, u -> u));

.collect(Collectors.groupingBy(User::getDept));
// → Map<Dept, List<User>>

.collect(Collectors.groupingBy(User::getDept, Collectors.counting()));
// → Map<Dept, Long>

.collect(Collectors.groupingBy(User::getDept, Collectors.averagingInt(User::getSalary)));
// → Map<Dept, Double>

.collect(Collectors.joining(", ", "[", "]"));
// → "[a, b, c]"

.collect(Collectors.partitioningBy(User::isActive));
// → Map<Boolean, List<User>>
```

---

## Primitive streams — `IntStream` / `LongStream` / `DoubleStream`

Avoid boxing overhead in numeric pipelines.

```java
int sum = IntStream.rangeClosed(1, 100).sum();
OptionalInt max = intStream.max();
double avg = intStream.average().orElse(0.0);

// Object → primitive
prices.stream().mapToInt(Price::getAmount).sum();

// Primitive → boxed
IntStream.range(0, 10).boxed().collect(Collectors.toList());

// Primitive → Object stream
IntStream.range(0, 10).mapToObj(i -> "row " + i).toList();
```

---

## `Optional<T>` — Java 8+

### What it's for
Return type that signals "maybe a T, maybe nothing". Alternative to returning `null`.

### Constructors
```java
Optional<User> ofNullable = Optional.ofNullable(userMaybeNull);
Optional<User> nonNull   = Optional.of(mustBeNonNull);   // NPE if null
Optional<User> empty     = Optional.empty();
```

### Access
```java
if (opt.isPresent()) { ... opt.get() ... }         // avoid — verbose
opt.ifPresent(user -> handle(user));                // preferred

String name = opt.map(User::getName).orElse("Anonymous");
User u = opt.orElseThrow(() -> new NotFoundException());

// Chaining
opt.map(User::getAddress).flatMap(Address::getCity).orElse("Unknown");
```

### Rules
- **Return type ONLY.** Don't use as field, parameter, or `Map` value.
- Don't call `.get()` without a presence check.
- Use `Optional<Integer>` / `OptionalInt` for primitives (avoids double-boxing).
- Prefer `orElse(default)` when default is cheap; `orElseGet(supplier)` when default is expensive to compute.

---

## Side effects — prep doc explicitly warns

The prep doc says: *"Streams: map vs flatMap, Optional usage, **side effects**, when not to use parallel streams."*

**Bad — side effect inside stream:**
```java
List<Integer> results = new ArrayList<>();
list.stream().filter(x -> x > 0).forEach(results::add);   // shared mutable state
```

**Bad in parallel — data race:**
```java
List<Integer> results = new ArrayList<>();
list.parallelStream().forEach(results::add);   // ArrayList not thread-safe → CME or data loss
```

**Good — collect at end:**
```java
List<Integer> results = list.stream().filter(x -> x > 0).toList();
```

**Rule.** Stream pipelines should be pure. Side effects belong in the terminal operation (via `collect`) or the caller (via `forEach` on the result).

---

## Parallel streams — when NOT to use

- **Small collections.** Fixed overhead of `ForkJoinPool.commonPool` dominates.
- **Cheap per-element operations.** Same reason.
- **I/O bound work.** `ForkJoinPool` is CPU-optimised; use virtual threads (Java 21+) or explicit executor.
- **Order-sensitive operations.** `parallel` may not preserve encounter order.
- **Shared mutable state.** Data race guaranteed.
- **Blocking operations inside the pipeline.** Starves the common pool for the entire JVM.
- **When you can't measure a benefit.** Benchmark before choosing.

**When TO use.**
- Very large collections (>10k elements).
- Purely computational per-element cost (>= 100 µs).
- Reducing to a single value (`sum`, `average`, `count`) — associativity ensures correctness.

---

## Custom reduction

`reduce` for accumulation:
```java
int sum = list.stream().mapToInt(x -> x).reduce(0, Integer::sum);
Optional<Integer> max = list.stream().reduce(Integer::max);
```

`collect` for building a container:
```java
Map<String, List<Trade>> byTicker = trades.stream()
    .collect(Collectors.groupingBy(Trade::getSymbol));
```

---

## Stream — common patterns

### Frequency count
```java
Map<String, Long> counts = words.stream()
    .collect(Collectors.groupingBy(w -> w, Collectors.counting()));
```

### Top-N by field
```java
List<Trade> top5 = trades.stream()
    .sorted(Comparator.comparingInt(Trade::getVolume).reversed())
    .limit(5)
    .toList();
```

### Group + transform
```java
Map<String, Integer> avgVolPerTicker = trades.stream()
    .collect(Collectors.groupingBy(
        Trade::getSymbol,
        Collectors.averagingInt(Trade::getVolume)   // → Double
    ));
```

### Flatten nested collections
```java
List<Order> allOrders = customers.stream()
    .flatMap(c -> c.getOrders().stream())
    .toList();
```

### First match
```java
Optional<User> alice = users.stream()
    .filter(u -> "Alice".equals(u.getName()))
    .findFirst();
```

---

## Lambda captures — cross-reference to effectively-final rule

```java
int base = 100;
List<Integer> adjusted = prices.stream()
    .map(p -> p + base)   // `base` is effectively final → OK
    .toList();

// This does NOT compile:
int factor = 1;
prices.forEach(p -> {
    factor *= 2;   // reassignment → not effectively final
});
```

---

## `peek()` — for debugging only

```java
list.stream()
    .peek(x -> System.out.println("before: " + x))
    .map(this::transform)
    .peek(x -> System.out.println("after: " + x))
    .toList();
```

Don't use `peek` for side effects in production — it's debug-only. May be skipped by the JIT for unused elements.

---

[← 03_concurrency](./03_concurrency.md) · [→ 05_jvm_gc.md](./05_jvm_gc.md)
