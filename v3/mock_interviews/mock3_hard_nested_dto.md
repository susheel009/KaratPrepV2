# Mock 3 — HARD — Nested DTO (Stock Price shape)

> **⭐ THIS IS THE MOST IMPORTANT MOCK.** It mirrors the shape of the actual problem Susheel faced in his previous Karat: nested DTOs, a missing constructor line causing a failing test, then a ladder of stream-based extensions.
>
> **Duration:** 60 min interview + 30 min debrief
> **Difficulty:** Hard
> **Best time to conduct:** Sunday evening (~7-8 PM)
> **Read `README.md` in this folder before conducting.**

---

## Setup

Same as previous mocks. Emphasize: *"This one is harder. Talk out loud even more. If you get stuck, ask a clarifying question."*

---

## PHASE 1 — INTRO (2 min)

### SHOW TO CANDIDATE

*"You're interviewing for a senior Java engineer role at a corporate HR platform. Tell me briefly about your Java experience with data classes and streams."*

60-90 sec. Move on.

*"OK, 10 minutes rapid-fire."*

---

## PHASE 2 — RAPID-FIRE (10 min, 6 hard questions)

### Q1 — What's the difference between `volatile` and `synchronized`?

**Expected:** `volatile` = visibility guarantee. Reads/writes of that variable go through main memory, not thread-local cache. Does NOT provide atomicity (e.g. `count++` is still not atomic even if `count` is volatile). `synchronized` = mutual exclusion AND visibility. Only one thread in a monitor at a time; on unlock, all writes visible to next lock-holder.

**Rule:** `volatile` for single-writer / multi-reader flags (like a shutdown boolean). `synchronized` when you need atomic compound operations.

**Grading:**
- [ ] Visibility vs mutual exclusion distinction
- [ ] Correctly says `count++` is not atomic even with `volatile`
- [ ] Bonus: gives the flag / compound-op rule

---

### Q2 — What's the difference between `Runnable` and `Callable`?

**Expected:** `Runnable.run()` returns void, cannot throw checked exceptions. `Callable<V>.call()` returns a value of type V, CAN throw checked exceptions. `Callable` is used with `ExecutorService.submit()` which returns a `Future<V>` (get the result later, block until done).

**Grading:**
- [ ] Return type difference
- [ ] Checked exception difference
- [ ] Bonus: mentions `Future` / `ExecutorService`

---

### Q3 — `Comparable` vs `Comparator` — when to use which?

**Expected:** `Comparable<T>` is implemented BY the class itself. Defines "natural ordering." `compareTo(T other)`. Only one natural ordering per class. `Comparator<T>` is external — you can define many different orderings without touching the class. Used with `Collections.sort(list, comparator)` or `list.sort(comparator)`.

**Bonus:** knows `Comparator.comparing(fn)`, `.reversed()`, `.thenComparing(fn)` for chaining.

**Grading:**
- [ ] Natural ordering vs external ordering
- [ ] Where each is used
- [ ] Bonus: mentions Comparator chaining

---

### Q4 — `Optional.of()` vs `Optional.ofNullable()`?

**Expected:** `Optional.of(x)` throws NPE if x is null — use when you KNOW x is non-null and want to enforce that invariant. `Optional.ofNullable(x)` returns `Optional.empty()` if x is null — use when x might be null.

**Bonus:** knows to prefer `.orElseGet(supplier)` over `.orElse(computeExpensiveDefault())` for lazy default.

**Grading:**
- [ ] Correct NPE behavior of `.of()`
- [ ] Correct null behavior of `.ofNullable()`
- [ ] Bonus: `.orElseGet` vs `.orElse` distinction

---

### Q5 — What's the difference between `<? extends T>` and `<? super T>`?

**Expected:** PECS: Producer Extends, Consumer Super.
- `<? extends T>` = read-only. You can read T or subtypes out. Cannot put anything IN (except `null`). Use when you're a PRODUCER.
- `<? super T>` = write-only for T or subtypes. You can put T or subtypes IN. Reading gives you `Object`. Use when you're a CONSUMER.

Example: `void copy(List<? extends T> src, List<? super T> dst)` — reads from src (producer), writes to dst (consumer).

**Grading:**
- [ ] PECS mnemonic OR the read/write intuition
- [ ] One correct example
- [ ] Bonus: the read-out-Object detail for super

---

### Q6 — What's the String intern pool?

**Expected:** A pool of `String` instances managed by the JVM. String literals (`"foo"`) are automatically interned. `new String("foo")` creates a new object OUTSIDE the pool. `.intern()` returns the pool's canonical instance for that content.

Consequences:
- `"foo" == "foo"` is true (same interned reference).
- `"foo" == new String("foo")` is false.
- `"foo" == new String("foo").intern()` is true.

Storage: pre-Java 7 in PermGen; Java 7+ in main heap.

**Grading:**
- [ ] Correct pool concept
- [ ] Explains literal vs new
- [ ] Bonus: mentions `.intern()` OR PermGen→heap move

---

### End of rapid-fire

**Say:** *"OK, 10 min for the debug snippet."*

Reset timer to **10 minutes**.

---

## PHASE 3 — DEBUG SNIPPET (10 min)

### SHOW TO CANDIDATE

```java
public class Counter {
    private int count = 0;

    public void increment() {
        count++;
    }

    public int getCount() {
        return count;
    }
}

// Elsewhere:
Counter c = new Counter();
ExecutorService exec = Executors.newFixedThreadPool(10);
for (int i = 0; i < 10000; i++) {
    exec.submit(c::increment);
}
exec.shutdown();
exec.awaitTermination(1, TimeUnit.MINUTES);
System.out.println(c.getCount());
```

*"This should print 10000 but prints a smaller number, say 8734. Find the bug. Then propose THREE different fixes and explain the trade-offs."*

### Expected bug

**Race condition on `count++`.** `count++` is not atomic — it's read-modify-write (3 bytecodes: getfield, iadd, putfield). Two threads can read the same value, both increment, both write back — one increment lost.

### Expected fixes (all three should be discussed)

**Fix 1: `synchronized`**
```java
public synchronized void increment() { count++; }
public synchronized int getCount() { return count; }
```
Trade-off: simple, correct. Slower due to lock contention. Blocks other threads.

**Fix 2: `AtomicInteger`**
```java
private final AtomicInteger count = new AtomicInteger(0);
public void increment() { count.incrementAndGet(); }
public int getCount() { return count.get(); }
```
Trade-off: uses CAS (compare-and-swap) under the hood. Much faster under contention than `synchronized`. Preferred for simple counter.

**Fix 3: `ReentrantLock`**
```java
private final ReentrantLock lock = new ReentrantLock();
public void increment() {
    lock.lock();
    try { count++; } finally { lock.unlock(); }
}
```
Trade-off: more flexible than `synchronized` (can `tryLock`, timeout, be fair). Verbose. Overkill for a simple counter.

**BONUS:** volatile is NOT a fix. It gives visibility but not atomicity of `count++`.

### Hints

- **2 min stuck:** *"Is the increment operation atomic?"*
- **5 min stuck:** *"How many bytecodes does `count++` compile into?"*

### Grading

- [ ] Named race condition + non-atomic within 3 min
- [ ] Proposed all 3 fixes (synchronized, AtomicInteger, ReentrantLock)
- [ ] Correctly ranked `AtomicInteger` as fastest under contention
- [ ] Correctly RULED OUT `volatile` when asked
- [ ] Voiced happens-before / JMM at all

### End of debug

**Say:** *"OK, this is the big one. 35 minutes. 5 parts. Ready?"*

Reset timer to **35 minutes**.

---

## PHASE 4 — MULTI-PART LADDER (35 min) — **THE MAIN EVENT**

### SHOW TO CANDIDATE

*"You're building a corporate HR system. Here are three nested DTO classes:"*

```java
class Employee {
    String id;
    String name;
    int salary;

    Employee(String id, String name, int salary) {
        this.id = id;
        this.name = name;
        this.salary = salary;
    }
}

class Department {
    String name;
    Employee head;
    List<Employee> members;

    Department(String name, Employee head) {
        this.name = name;
        this.head = head;
        this.members = new ArrayList<>();
        // NOTE: does NOT add head to members
    }

    void addMember(Employee e) {
        members.add(e);
    }

    // Bug is here
    int getHighestSalary() {
        return members.stream()
                      .mapToInt(e -> e.salary)
                      .max()
                      .getAsInt();
    }
}

class Company {
    String name;
    List<Department> departments = new ArrayList<>();

    Company(String name) {
        this.name = name;
    }

    void addDepartment(Department d) {
        departments.add(d);
    }
}
```

*"A test does this and fails:"*

```java
@Test
void testHighestSalary_singleHead() {
    Employee alice = new Employee("E1", "Alice", 100000);
    Department eng = new Department("Engineering", alice);
    // Test expects getHighestSalary() to return 100000
    // Instead it throws NoSuchElementException
    assertEquals(100000, eng.getHighestSalary());
}
```

*"Find and fix the bug. The test cannot be modified."*

---

### Part 1 (5-7 min) — Fix the failing test

**Expected bug:** The `Department` constructor initializes `members` but does NOT add `head` to it. So a Department with only a head (no `addMember` calls) has an empty members list → `.max()` on empty IntStream throws `NoSuchElementException`.

**Expected fix:**
```java
Department(String name, Employee head) {
    this.name = name;
    this.head = head;
    this.members = new ArrayList<>();
    this.members.add(head);   // <-- ADD THIS LINE
}
```

**INCORRECT fixes to watch for and reject:**
- Changing `.getAsInt()` to `.orElse(0)` — this masks the bug (Alice's salary is not surfaced).
- Modifying the test — test is source of truth.
- Adding `.filter(e -> e != null)` — doesn't help; list is empty, not null-containing.

**Hints:**
- **2 min stuck:** *"What does members contain right after construction?"*
- **4 min stuck:** *"Is head in members?"*
- **6 min stuck:** *"The bug is in the constructor."*

**Grading:**
- [ ] Named the missing constructor line in <3 min
- [ ] Correct fix: `this.members.add(head)`
- [ ] Explained WHY: max on empty throws
- [ ] Did NOT try to modify the test
- [ ] Voiced the fix aloud before coding

---

### Part 2 (5-7 min) — Add `getAverageSalary()`

*"Add a method `int getAverageSalary()` on `Department` that returns the average salary of members (integer, rounded down)."*

**Expected solution:**
```java
int getAverageSalary() {
    return (int) members.stream()
                        .mapToInt(e -> e.salary)
                        .average()
                        .getAsDouble();
}
```

**Follow-up question (if fast):** *"What if members is empty?"*
Expected: `.getAsDouble()` would throw. Guard with `.orElse(0)` or check `isEmpty()` first.

**Grading:**
- [ ] Uses `IntStream.average()`
- [ ] Correctly casts to `int`
- [ ] Discusses empty-list edge case
- [ ] Voiced O(n)

---

### Part 3 (7-10 min) — `getEmployeesAboveSalary(int threshold)`

*"Add a method on Company: `List<Employee> getEmployeesAboveSalary(int threshold)` that returns all employees across ALL departments whose salary is greater than the threshold."*

**Expected solution:**
```java
List<Employee> getEmployeesAboveSalary(int threshold) {
    return departments.stream()
        .flatMap(d -> d.members.stream())
        .filter(e -> e.salary > threshold)
        .collect(Collectors.toList());
}
```

**Watch for:** using `.map()` where `.flatMap()` is needed (rejected — returns `Stream<Stream<Employee>>`).

**Follow-up if fast:** *"An employee could be head of one department and member of another. How would you deduplicate?"*
Expected: `.distinct()` (but requires equals/hashCode on Employee) or collect to `LinkedHashSet` then convert to List.

**Grading:**
- [ ] Uses `flatMap` correctly (not `map`)
- [ ] Correct filter
- [ ] Voiced O(D*E)
- [ ] Bonus: raises the dedup / equals+hashCode concern

---

### Part 4 (5-7 min) — `getDepartmentByEmployee(String employeeId)`

*"Add a method on Company: `Optional<Department> getDepartmentByEmployee(String employeeId)` that returns the first department containing an employee with that id, or empty if none."*

**Expected solution:**
```java
Optional<Department> getDepartmentByEmployee(String employeeId) {
    return departments.stream()
        .filter(d -> d.members.stream()
                              .anyMatch(e -> e.id.equals(employeeId)))
        .findFirst();
}
```

**Watch for:** returning `null` instead of `Optional.empty()`.

**Grading:**
- [ ] Returns `Optional`, not null
- [ ] Uses `.anyMatch` inside filter (or nested loop equivalent)
- [ ] Uses `.equals()` for String comparison, NOT `==`
- [ ] Voiced O(D*E)

---

### Part 5 (5-7 min) — Time-check + extension

*Only reach if there's time left.*

*"An extension is requested: the members list is populated in arbitrary insertion order, but you now need `List<Employee> getMembersOrderedBySalary()` on Department, sorted descending by salary. Ties broken by name ascending."*

**Expected solution:**
```java
List<Employee> getMembersOrderedBySalary() {
    return members.stream()
        .sorted(Comparator.comparingInt((Employee e) -> e.salary).reversed()
                          .thenComparing(e -> e.name))
        .collect(Collectors.toList());
}
```

**Grading:**
- [ ] Uses Comparator chain correctly
- [ ] `.reversed()` before `.thenComparing()`
- [ ] Voiced O(n log n)
- [ ] Bonus: notes that `.reversed()` needs the type witness `(Employee e)` sometimes

---

### End of Phase 4

**Say:** *"OK, 5 min for questions."*

---

## PHASE 5 — Q&A (5 min)

Standard.

---

## FINAL GRADING RUBRIC

| Signal | 1-5 | Notes |
|--------|:---:|-------|
| Communication (talk out loud) | | |
| Rapid-fire accuracy (6 Qs) | | |
| Debug: race + 3 fixes | | |
| Debug: correctly ruled out volatile | | |
| **Ladder Part 1 (constructor bug) — CRITICAL** | | |
| Ladder Part 2 (average) | | |
| Ladder Part 3 (flatMap) | | |
| Ladder Part 4 (Optional) | | |
| Ladder Part 5 (Comparator chain) | | |
| Complexity voiced unprompted | | |
| Recovery from wrong answers | | |
| Panic control | | |

**Verdict:** PASS · BORDERLINE · NEEDS WORK

**Special note:** If the candidate stumbled on Part 1 (missing constructor line), review that with them slowly during debrief. This is the exact shape of their real interview problem.

---

## DEBRIEF PROMPTS — 30 min

Extra depth for the hard mock:

1. Confidence 1-10?
2. Which part was hardest? Why?
3. Part 1 debrief: *"Walk me through what your brain did when the test failed. Did you consider modifying the test at any point?"*
4. Any panic moments?
5. Share findings.
6. If Part 1 was rocky: **redo Part 1 verbally without looking.** Explain the fix out loud.
7. ONE thing to review before real interview?
8. Energy check — enough for another mock, or rest?

---

**Total:** ~90 min. Don't exceed 110 min.
