# 06 — Phase 2 Cheat Sheet (Mon-morning drill)

> **Cover answer. Say aloud. Uncover. Move on.** 20 sec each.

---

## The 3-step template — memorized shape

```
Compiles? → Output/Exception → Mechanism
```

Fix only if asked. Never fix the test.

---

## From v3 doc (actual interview)

**Q1: Interface constructor `new PriceFormatter()`?** Compile error — cannot instantiate interface. Fix with lambda, anon class, or concrete impl.

**Q2: `Integer == Integer` for 100 vs 150?** true / false. Integer cache is -128..127. Fix with `.equals()` or unbox.

---

## Workbook Q1–Q10 one-liners

**Q1 Shared static list?** `[10]` / `[10,11]` / `[10,11,12]`. Static field mutated per call.
**Q2 `"Age: " + 1 + 2`?** `Age: 12`. Left-to-right; parens force arithmetic.
**Q3 Lambda + loop var `i`?** Compile error — effectively final. Copy to fresh final local.
**Q4 `"hello" == new String("hello")`?** false. `new` outside pool.
**Q5 `printf("%s%s abc","hi")`?** `MissingFormatArgumentException` at runtime.
**Q6 Nested `"` in println?** Compile error — lexer terminates at inner `"`.
**Q7 Prim assign vs ref null?** primitive copies value; nulling ref clears one, others still hold.
**Q8 For-loop → Stream?** `IntStream.range(0,10).filter(...).mapToObj(...).toList()`.
**Q9 Lambda mutate vs reassign?** Mutation OK; reassignment → compile error.
**Q10 `int++` two threads?** Non-deterministic <200k. Fix: synchronized / AtomicInteger.

---

## Gemini top-10 (community-verified)

**#1 ConcurrentModificationException on remove-during-iteration?** Fix: `Iterator.remove()` or `removeIf(pred)`.
**#2 `n = new Node()` inside method?** Caller unchanged. Java is pass-by-value; reference copy.
**#3 `t.run()` vs `t.start()`?** `run()` = synchronous same-thread. `start()` = new thread.
**#4 Missing hashCode with equals?** `map.get(new Key(1))` → null. Different identity hash → wrong bucket.
**#5 `return` in `finally`?** Overrides silently. Never do this.
**#6 `Integer defaultMul` null unboxed?** NPE at `value * defaultMul`.
**#7 `s.toUpperCase()` discarded?** String immutable. Return value must be captured.
**#8 `equals(Trade)` (overload not override)?** `list.contains` falls back to Object identity → false.
**#9 `catch(Exception) before catch(IOException)`?** Compile error — unreachable catch.
**#10 Static + instance init order?** static ONCE at class load → instance init before ctor → ctor body.

---

## Traps by exception class (memorize these classes!)

| Trap | Exception |
|------|-----------|
| printf too few args | `MissingFormatArgumentException` |
| printf type mismatch | `IllegalFormatConversionException` |
| Stream terminal op twice | `IllegalStateException` |
| List modified during iteration | `ConcurrentModificationException` |
| Unbox null | `NullPointerException` |
| Mutate `List.of(...)` | `UnsupportedOperationException` |
| `Integer.parseInt("42a")` | `NumberFormatException` |
| int / 0 | `ArithmeticException` |
| Array OOB | `ArrayIndexOutOfBoundsException` |
| List/String OOB | `IndexOutOfBoundsException`/`StringIndexOutOfBoundsException` |
| Invalid cast | `ClassCastException` |
| Optional `.get()` empty | `NoSuchElementException` |
| `Iterator.remove` w/o `next` | `IllegalStateException` |
| Start thread twice | `IllegalThreadStateException` |

---

## Vocabulary that scores

Use these phrases verbatim:
- "reference identity" not "same object"
- "Integer cache -128 to 127"
- "String intern pool"
- "effectively final"
- "atomicity versus visibility"
- "structural modification"
- "compound operation"
- "fail-fast iterator"
- "the JMM does not guarantee ..."
- "constant folding at compile time"

Avoid:
- "the map key thing"
- "the loop variable thing"
- "some sort of"
- "kind of"

---

## Mental checklist for a fresh snippet

```
1. Does it compile? (20% don't)
2. Look for these red flags:
   [ ] == between wrappers or Strings → identity trap
   [ ] Loop variable in lambda → effectively final
   [ ] equals without hashCode → HashMap bug
   [ ] Modification during iteration → CME
   [ ] volatile without atomicity → race
   [ ] catch order specific-to-general
   [ ] String discarded return value
   [ ] Iterator/Stream reuse
   [ ] Static field vs instance field
   [ ] Integer / Long autoboxing → NPE or cache
3. Predict output (transcribe exact including newlines)
4. Name the mechanism with precise vocab
5. State fix in one line
```

---

## If the trap doesn't jump out

Ask yourself in this order:
1. Any autoboxing? → Integer/Long trap or NPE
2. Any `==`? → identity vs equality
3. Any lambda? → effectively final
4. Any collection + modification? → CME
5. Any threading? → race / visibility / JMM
6. Any String? → immutability / pool
7. Any generic? → wildcard / erasure
8. Any exception handling? → catch order / suppressed / finally

If none → the snippet may actually be correct (rare, but possible in Karat). Say so and move on.

---

## Final reminder

- **Test cases are correct. Fix production code.** (v3 doc direct quote)
- **Say "compiles" or "does not compile" FIRST.**
- **Name the exception class.**
- **Use precise vocabulary.**
- **60 sec per snippet.**

---

[← 05_sample_problems](./05_sample_problems.md) · [Phase 3 →](../Phase3_Multipart/00_README.md)
