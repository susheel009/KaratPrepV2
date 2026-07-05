# Concurrency Doubts — Study Session

## Q1: What is a race condition? (Kitchen analogy)
**Asked:** What does it mean for threads to share variables? Is it like chefs sharing utensils?
**Answer:** One JVM process is the kitchen (shared memory). Each thread is a chef. Shared variables are the utensils. Whoever grabs the knife first uses it — if two grab it simultaneously, that's a race condition. Locks ensure only one thread holds it at a time.

## Q2: Does a thread have to terminate? What is the lifecycle?
**Answer:** No. Lifecycle: New → Runnable → Running → Blocked/Waiting → Terminated. A thread can cycle between Runnable/Running/Blocked forever (e.g. web server thread).

## Q3: How do you create and start a thread?
**Answer:** Two ways — extend `Thread` or implement `Runnable` (preferred). Always call `.start()` not `.run()`. `.run()` executes in the current thread. `.start()` creates a new thread.

## Q4: How do you create multiple threads?
**Answer:** 5 threads × 100 prints = 500 total, but interleaved randomly. End threads gracefully with a `volatile boolean` flag. Use `.join()` to wait for threads to finish.

## Q5: Is synchronized a modifier like static?
**Answer:** Yes, but for thread safety not memory. Like a bathroom door lock — one thread in at a time. Two forms: `synchronized` method (locks whole method) or `synchronized(this)` block (preferred — locks only critical section).

## Q6: What does join() do?
**Answer:** Makes the calling thread pause until the target thread finishes. Without it, main thread keeps running while children are still working.

## Q7: What is the main thread?
**Answer:** It IS your `main()` method. JVM creates it automatically. Child threads branch off from it. Threads share memory (unlike OS processes which have separate memory). JVM exits when main() returns unless daemon threads exist.

## Q8: What does reentrant mean?
**Answer:** A thread can re-acquire a lock it already owns. Prevents a thread from deadlocking itself when calling nested synchronized methods. Java tracks a lock count — increments on entry, decrements on exit, releases at 0.

## Q9: Does synchronized lock the method or the object?
**Answer:** The OBJECT (`this`), not the method. Every object has ONE built-in lock. All synchronized methods on the same object share it. Different object instances = different locks. Static synchronized locks the Class object.

## Q10: Explain volatile
**Answer:** Fixes CPU cache visibility problem. Forces reads/writes directly to RAM so all threads see latest value. Guarantees visibility + no reordering, but NOT atomicity. `count++` is still unsafe with volatile. Use for simple flags only. Use AtomicInteger or synchronized for counters.
