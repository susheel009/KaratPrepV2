# 03 — Concurrency Depth

> Depth reference. `synchronized`, `volatile`, thread pools, pitfalls. All explicitly on prep doc's Phase 1 topic list.

---

## Thread basics

### Creating a thread — two shapes
```java
// (a) implement Runnable, pass to Thread
Thread t = new Thread(() -> System.out.println("hi"));
t.start();

// (b) implement Callable<T>, submit to an ExecutorService for a Future
ExecutorService pool = Executors.newFixedThreadPool(4);
Future<Integer> f = pool.submit(() -> 42);
Integer result = f.get();
pool.shutdown();
```

### `run()` vs `start()` — critical trap
- `t.start()` → new thread, runs `run()` on it.
- `t.run()` → **runs synchronously on the calling thread**. No new thread. Common bug (community snippet #3, ~9 reports).

### Thread lifecycle
```
NEW → RUNNABLE → RUNNING → (BLOCKED / WAITING / TIMED_WAITING) → TERMINATED
```
- `Thread.State` enum has no `RUNNING` — that's abstracted into `RUNNABLE`.
- **`BLOCKED`** = waiting for a monitor lock.
- **`WAITING`** = `wait()`, `join()`, `LockSupport.park()`.
- **`TIMED_WAITING`** = `sleep(ms)`, `wait(ms)`, `join(ms)`.

### `Thread.sleep()` vs `Object.wait()`
- **`sleep(ms)`** — thread pauses. Holds all locks. Static method on `Thread`.
- **`wait(ms)`** — thread pauses AND releases the monitor lock. Must be called inside `synchronized`. Instance method on `Object`.

---

## `synchronized` — deep

### Two shapes
```java
// (1) synchronized instance method — locks THIS
public synchronized void inc() { count++; }

// (2) synchronized block — locks any object
private final Object lock = new Object();
public void inc() { synchronized(lock) { count++; } }

// (3) synchronized static method — locks the Class object
public static synchronized void staticInc() { staticCount++; }
```

### What `synchronized` guarantees
- **Mutual exclusion** — only one thread at a time in the critical section for that lock.
- **Visibility (happens-before)** — writes inside the block are visible to the next thread that acquires the same lock.
- **Reentrant** — same thread can re-enter (nested `synchronized` on same monitor won't deadlock itself).

### `synchronized` pitfalls
- Don't `synchronized` on `String` or boxed primitives — they can be shared unexpectedly via interning/caching.
- Don't lock `this` in library code — clients can lock on your instance and deadlock you.
- Prefer a **private final `Object lock`** field for scoped locking.

---

## `volatile` — deep

### What it does
- **Visibility.** Writes to a `volatile` variable are visible to all threads.
- **No reordering across the read/write.** Establishes a happens-before edge.

### What it does NOT do
- **NOT atomicity** for compound ops. `volatile int x; x++;` is still a race (read/increment/write is 3 ops).

### When to use `volatile`
- **`stopFlag`** — one thread sets, others read. Perfect fit.
- **Double-checked locking** — the `instance` field needs `volatile` (else partial-init race).
- **Sequenced state transitions** (rare, sophisticated).

### When NOT to use `volatile`
- Any counter or accumulator → use `AtomicInteger`/`LongAdder`.
- Any object with fields updated together → use `synchronized` or `AtomicReference`.

---

## `Atomic*` classes — CAS

- `AtomicInteger`, `AtomicLong`, `AtomicReference`, `AtomicBoolean`.
- Built on `Compare-And-Swap` (CAS): CPU instruction. Retry loop on contention.
- Lock-free. Fast under low-to-moderate contention. Under high contention, use `LongAdder` (striped counter).
- Key methods: `get`, `set`, `incrementAndGet`, `compareAndSet(expected, new)`, `updateAndGet(fn)`.

```java
AtomicInteger counter = new AtomicInteger();
counter.incrementAndGet();

AtomicReference<Config> configRef = new AtomicReference<>(initial);
configRef.updateAndGet(current -> current.withNewValue(x));
```

---

## `wait()` / `notify()` / `notifyAll()`

**Pattern (must be inside `synchronized`):**
```java
synchronized (lock) {
    while (!condition) {
        lock.wait();   // releases lock, waits for notify
    }
    // do the work
}

// producer thread:
synchronized (lock) {
    condition = true;
    lock.notifyAll();   // wakes all waiters
}
```

**Rules:**
- Always call `wait` inside a `while` loop, not `if` (spurious wakeups).
- Always call inside `synchronized` on the same monitor.
- `notify` wakes ONE; `notifyAll` wakes all. Prefer `notifyAll` unless certain.

**Modern replacement:** `java.util.concurrent.locks.Condition` on `ReentrantLock`, or `BlockingQueue` for producer-consumer.

---

## `ExecutorService` — thread pools

### The 4 factory methods
```java
Executors.newFixedThreadPool(n);         // fixed size, unbounded queue
Executors.newCachedThreadPool();          // grow/shrink as needed, SynchronousQueue
Executors.newSingleThreadExecutor();      // one thread, unbounded queue
Executors.newScheduledThreadPool(n);      // scheduled tasks
// Java 21+:
Executors.newVirtualThreadPerTaskExecutor();  // virtual threads
```

### Submit vs execute
- `execute(Runnable)` — fire and forget. Exceptions go to thread's UncaughtExceptionHandler.
- `submit(Runnable)` → `Future<?>` — cancellable, join-able. **Exceptions are swallowed until `.get()` is called** (common bug).
- `submit(Callable<T>)` → `Future<T>` — same, with return value.

### Shutdown
- `shutdown()` — don't accept new tasks, finish existing.
- `shutdownNow()` — interrupt existing tasks.
- `awaitTermination(timeout)` — wait for pool to terminate.
- **Always shut down** in `finally` or use try-with-resources (Java 19+: `ExecutorService` is `AutoCloseable`).

### `CompletableFuture` — async composition
```java
CompletableFuture.supplyAsync(this::fetch)
    .thenApply(this::parse)
    .thenCompose(this::enrich)
    .exceptionally(ex -> defaultValue)
    .thenAccept(System.out::println);
```

---

## Virtual threads (Java 21+)

- Cheap threads managed by the JVM (not the OS).
- Millions of virtual threads on a single JVM.
- Ideal for I/O-bound workloads (each blocked virtual thread parks off the carrier).
- Replace `newFixedThreadPool` for I/O-heavy servers.
- **Watch out:** `synchronized` blocks pin the virtual thread to its carrier thread. Fixed in Java 24+.
- **Do not use for CPU-bound work** — no benefit; use platform threads pool sized to cores.

---

## Race conditions + deadlock (prep doc explicit)

### Race condition example
```java
class Counter { int n; void inc() { n++; } }   // NOT atomic!
```
Two threads each call `inc()` 100k times → final count often < 200k.

**Fixes:**
- `synchronized void inc() { n++; }`
- `AtomicInteger n; n.incrementAndGet();`
- `ReentrantLock`.

### Deadlock example
```java
Thread 1: synchronized(A) { synchronized(B) { ... } }
Thread 2: synchronized(B) { synchronized(A) { ... } }
```
If T1 gets A and T2 gets B, both wait forever. Fix: acquire A then B everywhere (consistent global order).

### Coffman conditions (name-drop)
1. Mutual exclusion.
2. Hold and wait.
3. No preemption.
4. Circular wait.
Break any one → no deadlock. #4 is usually easiest (lock ordering).

### `tryLock` with timeout (avoid deadlock)
```java
if (lockA.tryLock(1, TimeUnit.SECONDS)) {
    try {
        if (lockB.tryLock(1, TimeUnit.SECONDS)) {
            try { ... } finally { lockB.unlock(); }
        }
    } finally { lockA.unlock(); }
}
```

---

## Producer-consumer pattern

Prefer `BlockingQueue` over hand-rolled `wait`/`notify`:
```java
BlockingQueue<Task> q = new LinkedBlockingQueue<>(1000);
// producer:
q.put(task);   // blocks if full
// consumer:
Task t = q.take();   // blocks if empty
```

---

## `ThreadLocal`

- Per-thread storage. Each thread has its own value.
- Use: per-request user context, per-thread `SimpleDateFormat` (which isn't thread-safe).
- **Leak trap:** in a thread pool, threads live long. `ThreadLocal` values persist across tasks. Always `remove()` in a `finally`.

```java
static final ThreadLocal<User> currentUser = new ThreadLocal<>();
try {
    currentUser.set(u);
    doWork();
} finally {
    currentUser.remove();
}
```

---

## Java Memory Model — quick reference

- **Happens-before relations:**
  - Program order within a single thread.
  - `synchronized` unlock happens-before subsequent `synchronized` lock on same monitor.
  - `volatile` write happens-before subsequent read of the same volatile.
  - `Thread.start()` happens-before the started thread's actions.
  - Thread's actions happen-before `Thread.join()` returns.
- **`final` field publication** — after constructor completes, `final` fields are safely visible to other threads.

---

## Quick reference — which tool for which problem

| Problem | Tool |
|---------|------|
| Counter | `AtomicInteger.incrementAndGet()` |
| Guard a compound region | `synchronized` block or `ReentrantLock` |
| Cross-thread flag | `volatile boolean` |
| Cache/dedupe under contention | `ConcurrentHashMap.computeIfAbsent` |
| Bounded queue / producer-consumer | `BlockingQueue` |
| Delayed / scheduled work | `ScheduledExecutorService` |
| Async pipeline | `CompletableFuture` |
| Massive parallel I/O | Virtual threads (Java 21+) |
| Parallel CPU work over collection | `parallelStream` / `ForkJoinPool` |

---

[← 02_collections](./02_collections.md) · [→ 04_streams_optional.md](./04_streams_optional.md)
