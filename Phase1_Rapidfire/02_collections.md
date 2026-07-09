# 02 — Collections Depth

> Depth reference. Read for follow-ups beyond the ranked list.

---

## Hierarchy — what implements what

```
Collection
├── List           ArrayList, LinkedList, Vector (legacy), Stack (legacy), CopyOnWriteArrayList
├── Set            HashSet, LinkedHashSet, TreeSet, CopyOnWriteArraySet
└── Queue          ArrayDeque, PriorityQueue, LinkedList, LinkedBlockingQueue, ArrayBlockingQueue

Map (NOT a Collection)
    HashMap, LinkedHashMap, TreeMap, Hashtable (legacy), ConcurrentHashMap
```

---

## `ArrayList` — deep

- Backed by `Object[]`.
- Default capacity 10, grows by ~1.5× on resize.
- `get(i)` — O(1).
- `add(e)` — amortized O(1). Worst O(n) on resize.
- `add(i, e)` — O(n) (shift right).
- `remove(i)` — O(n).
- `contains(e)` — O(n) linear scan.
- **Not thread-safe.** For thread-safe: `Collections.synchronizedList(new ArrayList<>())` or `CopyOnWriteArrayList` (read-heavy).

**Iteration order:** insertion order.

**Failing during iteration:** `for (T e : list) { list.remove(e); }` throws `ConcurrentModificationException`. Fix: use `Iterator.remove()` or `list.removeIf(pred)`.

---

## `LinkedList` — deep

- Doubly-linked list of `Node(prev, item, next)`.
- `get(i)` — O(n).
- `add(head/tail)` — O(1).
- `remove(head/tail)` — O(1).
- **Almost always slower than `ArrayList` in practice** due to cache misses (each node is a separate heap allocation, poor locality).
- Implements both `List` and `Deque`.
- Rarely use unless the workload is: many head/tail insertions AND iteration only (never random access).

---

## `HashMap` — deep

- Array of buckets (default 16). Each bucket = linked list (Java 8: treeified if bucket > 8 entries, back to list if < 6).
- `put(k, v)`: `int h = hash(k)`, `bucket = table[h & (n-1)]`, walk linked list / tree for match, replace or append.
- `get(k)`: same, return value or `null`.
- **Load factor 0.75.** At `size / capacity > 0.75`, resize (double capacity, rehash all entries).
- **Not thread-safe.** For thread-safe: `ConcurrentHashMap` (preferred) or `Collections.synchronizedMap`.
- **Iteration order NOT guaranteed** (was purely random before Java 8; still not insertion-preserving).
- `null` key allowed (goes in bucket 0). `null` values allowed. (Contrast with `Hashtable`/`ConcurrentHashMap`.)

**Java 8 treeification.** When a bucket has ≥ 8 entries and the map's capacity ≥ 64, that bucket becomes a red-black tree. Worst-case bucket lookup becomes O(log n) instead of O(n) — defends against hash collision attacks.

**Iterating and removing during iteration:**
```java
Iterator<Map.Entry<K,V>> it = map.entrySet().iterator();
while (it.hasNext()) {
    Map.Entry<K,V> e = it.next();
    if (predicate(e)) it.remove();   // safe
}
```

---

## `LinkedHashMap` — insertion order + LRU tricks

- `HashMap` + doubly-linked list of entries in insertion order (or access order).
- `new LinkedHashMap<>(cap, load, accessOrder=true)` orders by access.
- Override `removeEldestEntry` for a simple LRU cache (Phase 3 pattern):
```java
class LRU<K,V> extends LinkedHashMap<K,V> {
    private final int max;
    public LRU(int max) { super(max, 0.75f, true); this.max = max; }
    protected boolean removeEldestEntry(Map.Entry<K,V> eldest) { return size() > max; }
}
```

---

## `TreeMap` — deep

- Red-black tree (balanced BST).
- `put`/`get` — O(log n).
- Iteration in sorted key order.
- Requires natural ordering (`Comparable` keys) or a `Comparator` passed to constructor.
- Useful methods: `firstKey`, `lastKey`, `headMap(k)`, `tailMap(k)`, `subMap(from, to)`, `floorKey`, `ceilingKey`.

---

## `HashSet` / `TreeSet` / `LinkedHashSet`

- All backed by their Map counterpart. `HashSet` = `HashMap` with dummy values.
- `HashSet` — O(1) add/remove/contains. Unordered.
- `LinkedHashSet` — O(1). Insertion order.
- `TreeSet` — O(log n). Sorted.

---

## `ArrayDeque` — the modern stack/queue

- Backed by resizable circular array.
- Faster than `Stack` (which is synchronized) and `LinkedList` for stack/queue use.
- Use as stack: `push`, `pop`, `peek`. Use as queue: `offer`, `poll`, `peek`.
- **Prefer `ArrayDeque` to `Stack` and `LinkedList`.**

---

## `PriorityQueue`

- Binary min-heap (by default). Peek O(1), offer/poll O(log n).
- Max-heap: `new PriorityQueue<>(Comparator.reverseOrder())`.
- Custom order: `new PriorityQueue<>(Comparator.comparing(Trade::getPrice))`.
- Iteration order NOT sorted (only heap invariant).

**When you're asked about order-matching engine (community financial #3):**
```java
PriorityQueue<Order> bids = new PriorityQueue<>(Comparator.comparingInt(Order::price).reversed());  // max-heap
PriorityQueue<Order> asks = new PriorityQueue<>(Comparator.comparingInt(Order::price));             // min-heap
```

---

## Concurrent collections (name-drop unprompted for a senior signal)

- **`ConcurrentHashMap`** — thread-safe `Map`. Per-bucket locking (segment locks in older Java). Atomic operations: `putIfAbsent`, `computeIfAbsent`, `compute`, `merge`.
- **`CopyOnWriteArrayList`** — thread-safe `List`. Every write copies the underlying array. Read-heavy workloads only.
- **`BlockingQueue`** — `ArrayBlockingQueue`, `LinkedBlockingQueue`, `SynchronousQueue`. Producer-consumer.
- **`ConcurrentSkipListMap`** — thread-safe `NavigableMap`. Sorted, concurrent.

---

## `equals` / `hashCode` — full contract

Rules (repeated because critical):
1. `equals` reflexive: `a.equals(a)` = `true`.
2. `equals` symmetric: `a.equals(b) ⇔ b.equals(a)`.
3. `equals` transitive: `a.equals(b) && b.equals(c) → a.equals(c)`.
4. `equals` consistent: repeated calls yield same result unless state changes.
5. `a.equals(null)` = `false`.
6. **If `a.equals(b)`, then `a.hashCode() == b.hashCode()`.** Break this → `HashMap` breaks.
7. Unequal objects MAY have same hash (collisions are legal).

**Boilerplate (Java 7+):**
```java
@Override public boolean equals(Object o) {
    if (this == o) return true;
    if (!(o instanceof Trade)) return false;
    Trade t = (Trade) o;
    return this.id == t.id && Objects.equals(this.sym, t.sym);
}
@Override public int hashCode() { return Objects.hash(id, sym); }
```

**Java 16+ with `instanceof` pattern:**
```java
if (!(o instanceof Trade t)) return false;
return this.id == t.id && Objects.equals(this.sym, t.sym);
```

---

## `Comparable` vs `Comparator`

- **`Comparable`** — implemented by the class itself. `int compareTo(T other)`. Defines "natural ordering".
- **`Comparator`** — external. `int compare(T a, T b)`. Multiple sort orders, sort by fields you don't own.
- Chain: `Comparator.comparing(Trade::price).thenComparing(Trade::timestamp)`.
- Reverse: `.reversed()`.
- Null-safe: `Comparator.nullsFirst(natural)`, `nullsLast(...)`.

---

[← 01_java_core](./01_java_core.md) · [→ 03_concurrency.md](./03_concurrency.md)
