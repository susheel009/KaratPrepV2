# 05 — JVM + Garbage Collection Depth

> Depth reference. community reports "JVM garbage collection at high level" ~8 times for Citi Karat.

---

## JVM memory areas

```
JVM Memory
├── Heap
│   ├── Young generation
│   │   ├── Eden          (new allocations go here)
│   │   ├── Survivor 0
│   │   └── Survivor 1    (Eden → S0 → S1 → Old, promoted after N minor GCs)
│   └── Old generation    (long-lived objects)
├── Metaspace (Java 8+, off-heap) — class metadata, method bytecode
├── Stack (per thread)     — call frames, local primitives, references
├── PC register (per thread) — current instruction pointer
├── Native method stack (per thread)
└── Code cache             — JIT-compiled native code
```

Note: **PermGen was removed in Java 8**, replaced by Metaspace (which uses native memory, grows automatically).

---

## Object lifecycle

1. `new Foo()` allocated in Eden.
2. Eden fills → **Minor GC** — live objects moved to Survivor 0.
3. After N minor GCs (tenuring threshold, default ~15), object promoted to Old.
4. Old fills → **Major/Full GC** — collects Old (and often Young too). Longer pause.
5. Object with no reachable references → collected.

---

## GC algorithms — name-drop with 1-line summary

| GC | Since | Style | When to use |
|----|:-----:|-------|-------------|
| Serial | Old | Single-threaded stop-the-world | Small heaps, single-core |
| Parallel (Throughput) | Old | Multi-threaded STW | Batch jobs, maximum throughput |
| CMS | Java 5 (removed Java 14) | Mostly concurrent | (Legacy — replaced by G1) |
| **G1** | Java 7 (default Java 9+) | Region-based, concurrent, incremental | Default — good balance |
| **ZGC** | Java 11 (production Java 15) | Concurrent, sub-ms pauses | Very large heaps, latency-critical |
| Shenandoah | Java 12 | Concurrent, sub-ms pauses | Alternative to ZGC |
| Epsilon | Java 11 | No-op (for benchmarks) | Testing / short-lived batch jobs |

**Interview-ready answer:** *"Modern default is G1, region-based and concurrent. For large heaps and low latency I'd choose ZGC with sub-millisecond pause targets."*

---

## Reachability + GC roots

An object is garbage-collectable when no chain of references from any **GC root** reaches it.

**GC roots (memorize these):**
- Local variables in currently-executing methods (thread stacks).
- Static fields of loaded classes.
- Active JNI (native) references.
- Currently-running threads themselves.
- Monitor objects held by threads.

---

## Reference types

| Type | Behavior |
|------|----------|
| **Strong** | Default. `Foo f = new Foo()`. Prevents GC. |
| **`SoftReference<T>`** | GC only if memory low. Good for caches. |
| **`WeakReference<T>`** | GC eagerly at next cycle. Used by `WeakHashMap`. |
| **`PhantomReference<T>`** | Never returned by `.get()`. Enqueued after GC. Advanced cleanup hook. |

---

## `finalize()` — dead

- **Deprecated** since Java 9. Removed target: Java 18+.
- Never rely on it.
- Use `AutoCloseable` + try-with-resources for cleanup.
- Or `Cleaner` API (Java 9+) for post-GC hooks.

---

## Class loading

Three phases: **Load → Link → Initialize.**

- **Load** — read bytecode into memory.
- **Link** — verify bytecode, prepare (allocate static field storage), resolve symbolic references.
- **Initialize** — run `static` initializers, `<clinit>`.

**Class loader hierarchy:**
- **Bootstrap** — loads `java.base` classes (`String`, `Integer`, `Object`).
- **Platform** (Java 9+) — loads platform modules.
- **Application (System)** — loads your app's classes.
- **Custom** — you can write your own for hot-swap, plugins, etc.

**Java 9+ module system** — classes are inside modules. Access rules enforced at runtime.

### Static initialization order (community snippet #10, ~4 reports)
```java
class AppConfig {
    static { System.out.print("1 "); }      // class init — once, at class load
    { System.out.print("2 "); }              // instance init — every constructor call
    public AppConfig() { System.out.print("3 "); }
}
new AppConfig();   // prints "1 2 3 "
new AppConfig();   // prints "2 3 " (static ran once already)
```

Order:
1. **Static** initializers, in declaration order — ONCE per class load.
2. **Instance** initializers, in declaration order — EVERY constructor call, BEFORE constructor body.
3. **Constructor** body.

---

## JIT (Just-In-Time compilation)

- Bytecode is interpreted at first.
- Hot code (methods called many times) is compiled to native machine code by the JIT.
- **C1 (client)** — fast compile, less-optimised. Used for warmup.
- **C2 (server)** — slower compile, deeply-optimised. Used for hot methods.
- **Tiered compilation** (default) — code moves C1 → C2 as it heats up.
- **JIT optimisations:** inlining, escape analysis (stack-allocate provably-local objects), lock elision, dead code elimination, loop unrolling.
- **`-XX:+PrintCompilation`** to see JIT decisions (or `jitwatch`).

---

## Common JVM tuning flags

| Flag | Purpose |
|------|---------|
| `-Xms` | Initial heap size |
| `-Xmx` | Max heap size |
| `-Xss` | Stack size per thread |
| `-XX:+UseG1GC` | Use G1 (default in modern Java) |
| `-XX:+UseZGC` | Use ZGC |
| `-XX:MaxGCPauseMillis=200` | Target max GC pause |
| `-XX:+HeapDumpOnOutOfMemoryError` | Dump heap on OOM |
| `-XX:HeapDumpPath=/tmp/dump.hprof` | Where to dump |
| `-verbose:gc` / `-Xlog:gc*` | GC logging |

---

## Common memory issues

### `OutOfMemoryError: Java heap space`
- Heap exhausted.
- Fix: `-Xmx` bump, OR find/plug the leak.
- Diagnose: heap dump + Eclipse MAT / JProfiler / VisualVM.

### `OutOfMemoryError: Metaspace`
- Too many loaded classes (class loader leak).
- Common in servlet containers with hot redeploy.
- Fix: `-XX:MaxMetaspaceSize` bump; fix the leaky loader.

### `OutOfMemoryError: GC overhead limit exceeded`
- JVM spending >98% time in GC, reclaiming <2% memory.
- Usually a leak.

### `StackOverflowError`
- Recursion too deep, or huge frames.
- Fix: iterative alternative, or `-Xss` bump.

---

## Common memory leaks in Java

1. **`static` collections that grow.** `static List<...>` never freed.
2. **`ThreadLocal` in thread pools.** Thread reused across tasks; value persists. Always `remove()` in `finally`.
3. **Listeners not deregistered.**
4. **`ClassLoader` leaks in servlet containers.**
5. **Inner class holding outer reference.** Non-static inner class implicitly holds outer `this`.

---

## Escape analysis (senior-signal term)

JIT analyzes whether an object can "escape" a method. If not, it can:
- Allocate on the stack (no heap pressure, no GC).
- Eliminate lock (no monitor if only one thread ever accesses).
- Scalar-replace (break object into local primitives).

This is invisible from your code. But you may be asked "why is my microbenchmark so fast?" — answer: escape analysis.

---

## Startup: `main`, class initialization, and JIT warmup

1. JVM loads `Main` class.
2. Runs its static initializer (`<clinit>`).
3. Calls `Main.main(args)`.
4. Interpreter runs bytecode.
5. Hot methods get JITted (~10 000 invocations by default).
6. Steady-state performance kicks in.

**Cold start problem.** First requests are slow due to interpretation + JIT compile time. Modern fixes: **AOT compilation** (`jaotc`, GraalVM native-image), **CRaC** (Coordinated Restore at Checkpoint), Java 21+ **Project Leyden** (upcoming).

---

[← 04_streams_optional](./04_streams_optional.md) · [→ 06_system_design_lite.md](./06_system_design_lite.md)
