# Phase 3 — Multipart Question Bank

[← Phase README](./00_README.md) · [Patterns & DS](./01_patterns_and_ds.md) · [Solutions →](./03_solutions.md) · [Cheat sheet](./04_cheat_sheet.md)

> **This file is questions only.** Attempt each cold. Solutions live in **[`03_solutions.md`](./03_solutions.md)**; runnable code is in **[`java/problems/`](./java/problems)** (buggy/stubbed — you fix it) and **[`java/solutions/`](./java/solutions)** (reference).
>
> **Golden rule (from the real screen):** *the test cases are correct — fix the production code, not the tests.* If the environment lets you run the code, run it first: the stack trace points at the bug.

## Provenance legend

| Tag | Meaning |
|-----|---------|
| 🔴 **Past Interview** | Reported from real Karat screens. Sub-source: `candidate-recalled`, `Citi Karat prep doc`, or `Citi Karat workbook`. |
| 🟡 **Sample** | Practice problems. Sub-source: `community most-asked` (aggregated from Reddit / Blind / Glassdoor / LeetCode Discuss) or `fresh sample`. |

## Index

**🔴 Past Interview** (do these first — closest to what gets asked)
1. [Stock Price ladder](#1--stock-price-ladder) — `java/problems/StockPriceLadder.java`
2. [Music Library](#2--music-library) — `java/problems/MusicLibrary.java`
3. [Obstacle Course](#3--obstacle-course) — `java/problems/ObstacleCourse.java`
4. [Gym Membership](#4--gym-membership) — `java/problems/GymMembership.java`
5. [Highway Toll Log](#5--highway-toll-log) — `java/problems/TollLog.java`

**🟡 Sample — community most-asked** (community/Google aggregation, with sources)
6. [Credit / Debit Card Account](#6--credit--debit-card-account)
7. [Backend API / Spring Boot service](#7--backend-api--spring-boot-service)
8. [Corporate Badge Access](#8--corporate-badge-access)
9. [Domain / Subdomain visit counts](#9--domain--subdomain-visit-counts)
10. [Student Course Enrollment](#10--student-course-enrollment)

**🟡 Sample — fresh practice** (finance-flavoured + generic, for pattern breadth)
11. [Trade Aggregator](#11--trade-aggregator) · 12. [Portfolio P&L](#12--portfolio-pl-evaluator) · 13. [Library Book Lending](#13--library-book-lending) · 14. [Music Streaming History](#14--music-streaming-history) · 15. [Hotel Reservations](#15--hotel-reservations) · 16. [Restaurant Orders](#16--restaurant-order-history) · 17. [Fitness Tracker](#17--fitness-tracker) · 18. [Bank Account Ledger](#18--bank-account-ledger) · 19. [Order Book Matcher](#19--order-book-matcher) · 20. [Currency Conversion Graph](#20--currency-conversion-graph)

---

# 🔴 Past Interview

## 1 — Stock Price ladder
> 🔴 Past Interview · `Citi Karat prep doc` · **Runnable:** [`java/problems/StockPriceLadder.java`](./java/problems/StockPriceLadder.java)

Three classes: `Stock` (entity), `StockPrice` (Stock + timestamp + price), `StockPriceList` (a Stock + a `List<StockPrice>` + stat methods).

```java
class Stock { String symbol; String name; /* ctor */ }

class StockPrice { Stock stock; long timestamp; int price; /* ctor */ }

class StockPriceList {
    Stock stock;
    List<StockPrice> priceList = new ArrayList<>();

    StockPriceList(StockPrice stockPrice) {
        this.stock = stockPrice.stock;
    }
    void addPrice(StockPrice stockPrice) { priceList.add(stockPrice); }
    int getMaxPrice() {
        return priceList.stream().mapToInt(p -> p.price).max().getAsInt();
    }
}
```

- **Part 1 — fix the failing test.** `new StockPriceList(new StockPrice(apple, 1000L, 150))` then `getMaxPrice()` should return `150`, but the test throws. Find and fix the production bug.
- **Part 2 — `int getPriceChange()`.** Return `price at latest timestamp − price at earliest timestamp`. **Entries are NOT stored in chronological order** (they can be added in any order).
- **Part 3 — `String Portfolio.getBiggestGainer()`.** A new `Portfolio` holds `Map<String, StockPriceList>`. Return the symbol with the highest `getPriceChange()`.
- **Part 4 — `int getMaxDrawdown()`.** Biggest drop from any peak to a *strictly later* trough (e.g. prices `100,150,90,200,120,60` → `140`, the `200→60` fall).
- **Part 5 — design / threading discussion (usually no code).** How would you scale `getPriceChange()` to 10M entries at 1000 calls/sec? Make it thread-safe? (See solution for the talking points.)

---

## 2 — Music Library
> 🔴 Past Interview · `candidate-recalled` · **Runnable:** [`java/problems/MusicLibrary.java`](./java/problems/MusicLibrary.java)

Analytics back-end for a music streaming platform. `Song`, `PlayEvent`, and `MusicLibrary` (holds `Map<Integer,Song> songs` + `List<PlayEvent> playEvents`). A play is *completed* when `listenedSeconds >= song.durationSeconds`, else *skipped*.

- **Part 1 — fix the failing test.** `getListenerStats(userId)` returns `ListenerStats(totalPlays, uniqueSongs, completionRate)` where `completionRate` is the fraction of the user's plays that completed, in `[0.0, 1.0]`. For a user with 2 of 4 plays completed the test expects `0.5`, but the code produces `0.0`. Find and fix the production bug.
- **Part 2 — `List<DedupResult> findDuplicateGroups()`.** The catalog accumulated duplicates. Two songs are duplicates when **title** and **artist** match *case-insensitively* AND `durationSeconds` is equal. For each duplicate group keep the smallest `songId`; return `DedupResult(songId, mergedIds)` where `mergedIds` are the other ids ascending (excluding the kept one). Return the list sorted by kept `songId` ascending. `songId`s are unique.

---

## 3 — Obstacle Course
> 🔴 Past Interview · `Citi Karat workbook` · **Runnable:** [`java/problems/ObstacleCourse.java`](./java/problems/ObstacleCourse.java)

A racer runs a course of N obstacles. `Run` records time per obstacle (marked `complete` once all N are recorded). `RunCollection` aggregates across runs.

Sample: Run1 `[3,4,5,6]`=18 ✓, Run2 `[4,4,4,5]`=17 ✓ (fastest), Run3 `[4,5,4,6]`=19 ✓, Run4 `[5,5,3]`=13 **incomplete** (only 3 of 4).

- **Part 1 — fix `personalBest()`.** Should be `17`; the buggy version returns `13`.
- **Part 2 — `int bestOfBests()`.** For each obstacle index, the min time across all runs that reached that index; sum them. (Sample → `3+4+3+5 = 15`.)
- **Part 3 — `double chanceOfPersonalBest(Run inProgress)`.** Monte-Carlo (10 000 trials, tolerance ±0.02): probability the in-progress run finishes at or under the current personal best, sampling each remaining obstacle from observed times.

---

## 4 — Gym Membership
> 🔴 Past Interview · `Citi Karat workbook` · **Runnable:** [`java/problems/GymMembership.java`](./java/problems/GymMembership.java)

Members have status `BRONZE` (free), `SILVER` (paid), `GOLD` (paid). `Membership` holds the member base.

Sample: 1 GOLD, 2 SILVER, 2 BRONZE → expect `totalMembers=5, totalPaid=3, conversionRate=60.0`.

- **Part 1 — fix `getMembershipStatistics()`.** Buggy output is `totalPaid=1, conversionRate=20.0`. (Two defects: which statuses count as paid, and an empty-base guard.)
- **Part 2 — workout tracking.** Design a `WorkoutSession` value class; add `recordWorkout(session)` and `getMemberSessions(memberId)` (never return `null`).
- **Part 3 — `double getAverageSessionMinutes(int memberId)`** — average duration of that member's sessions, `0.0` if none.

---

## 5 — Highway Toll Log
> 🔴 Past Interview · `Citi Karat workbook` · **Runnable:** [`java/problems/TollLog.java`](./java/problems/TollLog.java)

Each log line is `timestamp plate location+direction boothType`, e.g. `90750.191 JOX304 250E ENTRY`. A complete journey per plate is `ENTRY → 0+ MAINROAD → EXIT`.

- **Part 1 — read the provided `LogEntry(String)` parser.** Explain how it splits the line; list its failure modes (which exception on too-few tokens? non-numeric fields? bad direction char?).
- **Part 2 — `int countJourneys()`.** Count valid complete journeys across all plates. Ignore orphan EXITs (EXIT with no prior ENTRY). Sample log → `3`.
- **Part 3 — follow-ups.** `Map<String,Integer> countJourneysByPlate()`, `double averageJourneyDuration()`, and a streaming `Consumer<LogEntry>` you can feed events into.

---

# 🟡 Sample — community most-asked

> Aggregated from candidate reports (Reddit / Blind / Glassdoor / LeetCode Discuss / prep guides). Skeletons are structural — the point is the **pattern**, not exact class names. Solutions in [`03_solutions.md`](./03_solutions.md).

## 6 — Credit / Debit Card Account
> 🟡 Sample · `community most-asked` (Reddit r/leetcode, LeetCode Discuss — 2025) ~8 reports

Banking. Abstract `Account` extended by `CreditCard` / `DebitCard`; `AccountManager` holds `List<Transaction>`.

- **Part 1 — bug.** A withdrawal/transfer validation fails incorrectly. Usual culprits: floating-point comparison of money, or `>` vs `>=`.
- **Part 2 — extension.** Rolling average of a given account's transactions over a window of days.
- **Follow-ups.** Concurrency on one account; historical balance at a time; FX between account currencies. *(Lesson: money is never `double`.)*

## 7 — Backend API / Spring Boot service
> 🟡 Sample · `community most-asked` (Reddit r/interviews — 2025/26) ~6 reports

Mock REST app: Controller / Service / Model(DTO).

- **Part 1 — bug.** A type-conversion issue crashes the endpoint (commonly a `float` price in a financial DTO, or an `Integer` unboxed from null during mapping).
- **Part 2 — extension.** Add a new endpoint per a business requirement, e.g. `GET /trades?symbol=X&fromDate=…&toDate=…`.

## 8 — Corporate Badge Access
> 🟡 Sample · `community most-asked` (Thita.ai guide, LeetCode Discuss — 2026) ~5 reports · LeetCode 1604 variant

Security parses badge swipes; per-employee state.

- **Part 1.** Return employees who badged in without a matching badge-out.
- **Part 2.** Return employees who badged in 3+ times within *any* rolling 60-minute window (return one such window per employee). Input like `[["James","1300"],["Martha","1315"],["James","1330"],["James","1345"]]`.

## 9 — Domain / Subdomain visit counts
> 🟡 Sample · `community most-asked` (Reddit r/cscareerquestions, Thita.ai — 2025) ~4 reports · LeetCode 811 variant

Raw logs `"count subdomain"`, e.g. `"900 discuss.leetcode.com"`.

- **Part 1.** Parse and count the exact direct domains.
- **Part 2.** A visit to `mail.yahoo.com` also counts for `yahoo.com` and `com`. Output totals for every parent domain up the hierarchy. *(Trap: `split(".")` is regex — escape it.)*

## 10 — Student Course Enrollment
> 🟡 Sample · `community most-asked` (Thita.ai guide, LeetCode Discuss — 2026) ~3 reports

University maps `studentId → List<Course>`.

- **Part 1 — bug.** `enroll()` uses `getOrDefault(id, sharedEmptyList).add(c)` — corrupts a shared default and never writes back to the map.
- **Part 2 — `getSharedCourses()`.** For every pair of students, the courses they both take.

---

# 🟡 Sample — fresh practice

> Finance-flavoured (Citi domain) plus generic scenarios, for pattern breadth. **~60% of these Part-1 bugs are a missing status filter** — if you don't see the bug in 60 s, ask: *is there a status field, and is it being filtered?* Solutions in [`03_solutions.md`](./03_solutions.md).

## 11 — Trade Aggregator
> 🟡 Sample · `fresh sample`

`Trade { String symbol; int volume; double price; String status; }` (`PENDING`/`FILLED`/`CANCELED`), `TradeBook` holds `List<Trade>`.
- Part 1 — `totalNotional()` (sum of `volume*price`) wrongly counts cancelled trades. Only `FILLED` should count.
- Part 2 — notional grouped by symbol. Part 3 — top-K symbols by volume.

## 12 — Portfolio P&L Evaluator
> 🟡 Sample · `fresh sample`

`Position { String ticker; int quantity; double avgBuyPrice; }`, `Portfolio` also holds `Map<String,Double> marketPrices`.
- Part 1 — `totalPnL()` NPEs when a position's ticker is missing from `marketPrices` (unboxing null). Decide: skip / default / throw.
- Part 2 — weighted allocation (% of portfolio value per position).

## 13 — Library Book Lending
> 🟡 Sample · `fresh sample`

`Loan { Book book; int memberId; int dayBorrowed; int dayReturned; boolean returned; }`, `LoanRegistry` holds `List<Loan>`.
- Part 1 — `activeLoansForMember(id)` counts returned loans too; should count only unreturned.
- Part 2 — most-borrowed book. Part 3 — average loan duration.

## 14 — Music Streaming History
> 🟡 Sample · `fresh sample`

`Playback { int userId; Song song; int secondsListened; }`, `StreamingHistory` holds `List<Playback>`.
- Part 1 — `completedPlaysForUser(id)` counts partial listens; "completed" = listened ≥ 90% of duration.
- Part 2 — top genre per user.

## 15 — Hotel Reservations
> 🟡 Sample · `fresh sample`

`Reservation { int roomId; int checkInDay; int checkOutDay; String status; }` (`CONFIRMED`/`CANCELED`/`PENDING`).
- Part 1 — `occupiedOn(day)` counts CANCELED reservations; only CONFIRMED should count.
- Part 2 — revenue per room (`nights × baseRate`).

## 16 — Restaurant Order History
> 🟡 Sample · `fresh sample`

`Order { int orderId; List<MenuItem> items; String status; }` (`PAID`/`PENDING`/`REFUNDED`).
- Part 1 — `totalRevenue()` counts PENDING/REFUNDED; only PAID should count.
- Part 2 — best-selling category.

## 17 — Fitness Tracker
> 🟡 Sample · `fresh sample`

`Workout { int userId; String exercise; int repetitions; int durationSeconds; }`.
- Part 1 — `totalRepsForUser(id)` sums the **wrong field** (`durationSeconds` instead of `repetitions`).
- Part 2 — average duration per exercise.

## 18 — Bank Account Ledger
> 🟡 Sample · `fresh sample`

`Transaction { int accountId; double amount; String category; String status; }` (`POSTED`/`PENDING`/`REJECTED`).
- Part 1 — `balance(accountId)` counts PENDING/REJECTED; only POSTED should count.
- Part 2 — highest spending category (negative amount = spend).

## 19 — Order Book Matcher
> 🟡 Sample · `fresh sample`

`Order { String orderId; String side; int price; int quantity; long ts; }`, `OrderBook` with a max-heap of bids and min-heap of asks.
- Part 1 — `submit()` puts BUY orders in the asks heap (and vice-versa). Fix the routing.
- Part 2 — `match()` on price/time priority.

## 20 — Currency Conversion Graph
> 🟡 Sample · `fresh sample`

`Rate { String from; String to; double rate; }`, `CurrencyConverter` holds `List<Rate>`.
- Part 1 — `convert(from,to,amount)` handles only direct rates; add the inverse case.
- Part 2 — indirect conversion via BFS over the rate graph.

---

[← Phase README](./00_README.md) · [Patterns & DS](./01_patterns_and_ds.md) · [Solutions →](./03_solutions.md) · [Cheat sheet](./04_cheat_sheet.md)
