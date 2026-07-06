# 05 — Fresh Sample Ladder Problems (10)

> Practice under time pressure. **35-min timer per problem.** Talk out loud. Blank editor.
> Solutions inline. Cover them until you commit an answer.

Financial domain (Citi-flavor) mixed with generic domains for pattern breadth.

---

## Sample 1 — Trade Aggregator

### Setup
```java
class Trade {
    String symbol; int volume; double price; String status;   // "PENDING" | "FILLED" | "CANCELED"
    // constructor
}

class TradeBook {
    List<Trade> trades = new ArrayList<>();
    void addTrade(Trade t) { trades.add(t); }
    // Part 1: buggy total notional
    // Part 2: group by symbol
    // Part 3: top-K by volume
}
```

### Part 1 — Total notional value

**Buggy:**
```java
double totalNotional() {
    return trades.stream()
        .mapToDouble(t -> t.volume * t.price)
        .sum();
}
```

**Failing test.** Cancelled trades should NOT count. But they do.

**Fix.**
```java
double totalNotional() {
    return trades.stream()
        .filter(t -> "FILLED".equals(t.status))
        .mapToDouble(t -> t.volume * t.price)
        .sum();
}
```

### Part 2 — Group notional by symbol
```java
Map<String, Double> notionalBySymbol() {
    return trades.stream()
        .filter(t -> "FILLED".equals(t.status))
        .collect(Collectors.groupingBy(
            t -> t.symbol,
            Collectors.summingDouble(t -> t.volume * t.price)));
}
```

### Part 3 — Top-K symbols by volume
```java
List<String> topKByVolume(int k) {
    Map<String, Integer> volBySymbol = trades.stream()
        .filter(t -> "FILLED".equals(t.status))
        .collect(Collectors.groupingBy(
            t -> t.symbol, Collectors.summingInt(t -> t.volume)));
    return volBySymbol.entrySet().stream()
        .sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
        .limit(k)
        .map(Map.Entry::getKey)
        .toList();
}
```

---

## Sample 2 — Portfolio P&L Evaluator

### Setup
```java
class Position { String ticker; int quantity; double avgBuyPrice; }
class Portfolio {
    List<Position> positions = new ArrayList<>();
    Map<String, Double> marketPrices;   // ticker → current market price
    // Part 1: buggy P&L
    // Part 2: weighted allocation
}
```

### Part 1 — Total unrealized P&L

**Buggy:**
```java
double totalPnL() {
    double sum = 0;
    for (Position p : positions) {
        double current = marketPrices.get(p.ticker);   // BUG: no null check
        sum += (current - p.avgBuyPrice) * p.quantity;
    }
    return sum;
}
```

**Failing test.** Position for a ticker not in `marketPrices` → `NullPointerException` on unboxing.

**Fix — three options:**
1. Skip missing: `Double current = marketPrices.get(p.ticker); if (current == null) continue;`
2. Default to buy price (no unrealized): `marketPrices.getOrDefault(p.ticker, p.avgBuyPrice)`.
3. Throw a specific business exception: `throw new PricingException("No market price for " + p.ticker)`.

### Part 2 — Weighted allocation

**Contract.** Percentage of portfolio value in each asset class (position).
```java
Map<String, Double> allocation() {
    double totalValue = positions.stream()
        .filter(p -> marketPrices.containsKey(p.ticker))
        .mapToDouble(p -> p.quantity * marketPrices.get(p.ticker))
        .sum();
    if (totalValue == 0) return Map.of();
    return positions.stream()
        .filter(p -> marketPrices.containsKey(p.ticker))
        .collect(Collectors.toMap(
            p -> p.ticker,
            p -> (p.quantity * marketPrices.get(p.ticker)) / totalValue * 100.0));
}
```

---

## Sample 3 — Library Book Lending

### Setup
```java
class Book { String isbn; String title; }
class Loan { Book book; int memberId; int dayBorrowed; int dayReturned; boolean returned; }
class LoanRegistry {
    List<Loan> loans = new ArrayList<>();
    // Part 1: buggy count of active loans
    // Part 2: most-borrowed book
    // Part 3: average loan duration
}
```

### Part 1 — Count active loans

**Buggy:**
```java
long activeLoansForMember(int memberId) {
    return loans.stream()
        .filter(l -> l.memberId == memberId)
        .count();
}
```

**Bug.** Counts ALL loans, including returned. Should count only unreturned.

**Fix.**
```java
long activeLoansForMember(int memberId) {
    return loans.stream()
        .filter(l -> l.memberId == memberId)
        .filter(l -> !l.returned)
        .count();
}
```

### Part 2 — Most-borrowed book
```java
Book mostBorrowedBook() {
    return loans.stream()
        .collect(Collectors.groupingBy(l -> l.book, Collectors.counting()))
        .entrySet().stream()
        .max(Map.Entry.comparingByValue())
        .map(Map.Entry::getKey)
        .orElse(null);
}
```

### Part 3 — Average loan duration
```java
double averageLoanDuration() {
    return loans.stream()
        .filter(l -> l.returned)
        .mapToInt(l -> l.dayReturned - l.dayBorrowed)
        .average()
        .orElse(0.0);
}
```

---

## Sample 4 — Music Streaming History

### Setup
```java
class Song { String id; String title; String genre; int durationSec; }
class Playback { int userId; Song song; int secondsListened; }
class StreamingHistory {
    List<Playback> plays = new ArrayList<>();
    // Part 1: buggy total plays per user
    // Part 2: top genre per user
}
```

### Part 1 — Count of completed plays

**Buggy:**
```java
long completedPlaysForUser(int userId) {
    return plays.stream()
        .filter(p -> p.userId == userId)
        .count();
}
```

**Bug.** Counts partial listens. "Completed" = listened at least 90% of duration.

**Fix.**
```java
long completedPlaysForUser(int userId) {
    return plays.stream()
        .filter(p -> p.userId == userId)
        .filter(p -> p.secondsListened >= 0.9 * p.song.durationSec)
        .count();
}
```

### Part 2 — Top genre per user
```java
Map<Integer, String> topGenrePerUser() {
    Map<Integer, Map<String, Long>> counts = plays.stream()
        .filter(p -> p.secondsListened >= 0.9 * p.song.durationSec)
        .collect(Collectors.groupingBy(
            p -> p.userId,
            Collectors.groupingBy(p -> p.song.genre, Collectors.counting())));

    Map<Integer, String> result = new HashMap<>();
    for (var e : counts.entrySet()) {
        e.getValue().entrySet().stream()
            .max(Map.Entry.comparingByValue())
            .ifPresent(top -> result.put(e.getKey(), top.getKey()));
    }
    return result;
}
```

---

## Sample 5 — Hotel Reservations

### Setup
```java
class Room { int roomId; String type; double baseRate; }
class Reservation { int roomId; int checkInDay; int checkOutDay; String status; }  // "CONFIRMED" | "CANCELED" | "PENDING"
class HotelSystem {
    List<Reservation> reservations = new ArrayList<>();
    List<Room> rooms;
    // Part 1: buggy occupancy count
    // Part 2: revenue by room
}
```

### Part 1 — Occupied rooms on a given day

**Buggy:**
```java
int occupiedOn(int day) {
    return (int) reservations.stream()
        .filter(r -> r.checkInDay <= day && r.checkOutDay > day)
        .count();
}
```

**Bug.** Counts CANCELED reservations too.

**Fix.**
```java
int occupiedOn(int day) {
    return (int) reservations.stream()
        .filter(r -> "CONFIRMED".equals(r.status))
        .filter(r -> r.checkInDay <= day && r.checkOutDay > day)
        .count();
}
```

### Part 2 — Revenue per room
```java
Map<Integer, Double> revenueByRoom() {
    Map<Integer, Room> roomById = rooms.stream()
        .collect(Collectors.toMap(r -> r.roomId, r -> r));
    return reservations.stream()
        .filter(r -> "CONFIRMED".equals(r.status))
        .collect(Collectors.groupingBy(
            r -> r.roomId,
            Collectors.summingDouble(r -> {
                int nights = r.checkOutDay - r.checkInDay;
                double rate = roomById.get(r.roomId).baseRate;
                return nights * rate;
            })));
}
```

---

## Sample 6 — Restaurant Order History

### Setup
```java
class MenuItem { String id; String name; double price; String category; }
class Order { int orderId; List<MenuItem> items; String status; }  // "PAID" | "PENDING" | "REFUNDED"
class RestaurantLedger {
    List<Order> orders;
    // Part 1: buggy revenue calc
    // Part 2: best-selling category
}
```

### Part 1 — Total revenue

**Buggy:**
```java
double totalRevenue() {
    return orders.stream()
        .flatMap(o -> o.items.stream())
        .mapToDouble(i -> i.price)
        .sum();
}
```

**Bug.** Counts PENDING and REFUNDED orders. Only PAID should count.

**Fix.**
```java
double totalRevenue() {
    return orders.stream()
        .filter(o -> "PAID".equals(o.status))
        .flatMap(o -> o.items.stream())
        .mapToDouble(i -> i.price)
        .sum();
}
```

### Part 2 — Best-selling category
```java
String bestSellingCategory() {
    return orders.stream()
        .filter(o -> "PAID".equals(o.status))
        .flatMap(o -> o.items.stream())
        .collect(Collectors.groupingBy(i -> i.category, Collectors.counting()))
        .entrySet().stream()
        .max(Map.Entry.comparingByValue())
        .map(Map.Entry::getKey)
        .orElse(null);
}
```

---

## Sample 7 — Fitness Tracker

### Setup
```java
class Workout { int userId; String exercise; int repetitions; int durationSeconds; }
class FitnessLedger {
    List<Workout> workouts;
    // Part 1: buggy volume calc
}
```

### Part 1 — Total repetitions per user

**Buggy:**
```java
int totalRepsForUser(int userId) {
    return workouts.stream()
        .filter(w -> w.userId == userId)
        .mapToInt(w -> w.durationSeconds)   // BUG: sums duration, not reps
        .sum();
}
```

**Bug.** Wrong field — sums duration instead of repetitions.

**Fix.** `.mapToInt(w -> w.repetitions)`.

### Part 2 — Average duration per exercise
```java
Map<String, Double> averageDurationPerExercise() {
    return workouts.stream()
        .collect(Collectors.groupingBy(
            w -> w.exercise,
            Collectors.averagingInt(w -> w.durationSeconds)));
}
```

---

## Sample 8 — Bank Account Ledger

### Setup
```java
class Transaction { int accountId; double amount; String category; String status; }  // "POSTED" | "PENDING" | "REJECTED"
class BankLedger {
    List<Transaction> transactions;
    // Part 1: buggy balance
    // Part 2: highest spending category
}
```

### Part 1 — Balance

**Buggy:**
```java
double balance(int accountId) {
    return transactions.stream()
        .filter(t -> t.accountId == accountId)
        .mapToDouble(t -> t.amount)
        .sum();
}
```

**Bug.** Counts PENDING and REJECTED. Only POSTED should count.

**Fix.**
```java
double balance(int accountId) {
    return transactions.stream()
        .filter(t -> t.accountId == accountId)
        .filter(t -> "POSTED".equals(t.status))
        .mapToDouble(t -> t.amount)
        .sum();
}
```

### Part 2 — Highest spending category (negative amount = spend)
```java
String highestSpendingCategory(int accountId) {
    return transactions.stream()
        .filter(t -> t.accountId == accountId)
        .filter(t -> "POSTED".equals(t.status))
        .filter(t -> t.amount < 0)   // spends only
        .collect(Collectors.groupingBy(
            t -> t.category,
            Collectors.summingDouble(t -> -t.amount)))   // flip sign
        .entrySet().stream()
        .max(Map.Entry.comparingByValue())
        .map(Map.Entry::getKey)
        .orElse(null);
}
```

---

## Sample 9 — Order Book Matcher

### Setup
```java
class Order { String orderId; String side; int price; int quantity; long ts; }  // side "BUY" | "SELL"
class OrderBook {
    PriorityQueue<Order> bids = new PriorityQueue<>(
        Comparator.<Order>comparingInt(o -> -o.price).thenComparingLong(o -> o.ts));  // max-heap by price, then oldest first
    PriorityQueue<Order> asks = new PriorityQueue<>(
        Comparator.<Order>comparingInt(o -> o.price).thenComparingLong(o -> o.ts));   // min-heap
    // Part 1: buggy submission
    // Part 2: match logic
}
```

### Part 1 — Buggy `submit`

```java
void submit(Order o) {
    if ("BUY".equals(o.side)) asks.offer(o);   // BUG: put buy in asks!
    else bids.offer(o);
}
```

**Fix.**
```java
void submit(Order o) {
    if ("BUY".equals(o.side)) bids.offer(o);
    else asks.offer(o);
}
```

### Part 2 — Match (price/time priority)
```java
List<Match> match() {
    List<Match> matches = new ArrayList<>();
    while (!bids.isEmpty() && !asks.isEmpty()
            && bids.peek().price >= asks.peek().price) {
        Order buy = bids.peek();
        Order sell = asks.peek();
        int qty = Math.min(buy.quantity, sell.quantity);
        int matchPrice = sell.price;   // seller's price (first in book)

        matches.add(new Match(buy.orderId, sell.orderId, matchPrice, qty));

        buy.quantity -= qty;
        sell.quantity -= qty;
        if (buy.quantity == 0) bids.poll();
        if (sell.quantity == 0) asks.poll();
    }
    return matches;
}
```

---

## Sample 10 — Currency Conversion Graph

### Setup
```java
class Rate { String from; String to; double rate; }
class CurrencyConverter {
    List<Rate> rates;
    // Part 1: direct conversion
    // Part 2: indirect via BFS
}
```

### Part 1 — Direct conversion

**Buggy (naive):**
```java
double convert(String from, String to, double amount) {
    for (Rate r : rates) {
        if (r.from.equals(from) && r.to.equals(to)) return amount * r.rate;
    }
    return -1;   // BUG: doesn't handle inverse rates (EUR/USD if only USD/EUR given)
}
```

**Fix.** Also check inverse:
```java
double convert(String from, String to, double amount) {
    for (Rate r : rates) {
        if (r.from.equals(from) && r.to.equals(to)) return amount * r.rate;
        if (r.from.equals(to) && r.to.equals(from)) return amount / r.rate;
    }
    return -1;
}
```

### Part 2 — Indirect via BFS (graph traversal)
```java
double convertPath(String from, String to, double amount) {
    // Build adjacency: from → (to, rate)
    Map<String, Map<String, Double>> graph = new HashMap<>();
    for (Rate r : rates) {
        graph.computeIfAbsent(r.from, k -> new HashMap<>()).put(r.to, r.rate);
        graph.computeIfAbsent(r.to, k -> new HashMap<>()).put(r.from, 1.0 / r.rate);
    }
    // BFS
    Queue<String[]> q = new ArrayDeque<>();   // [currency, currentAmount as String]
    Map<String, Double> visited = new HashMap<>();
    q.offer(new String[]{from, String.valueOf(amount)});
    visited.put(from, amount);
    while (!q.isEmpty()) {
        String[] cur = q.poll();
        String currency = cur[0];
        double curAmount = Double.parseDouble(cur[1]);
        if (currency.equals(to)) return curAmount;
        Map<String, Double> neighbors = graph.getOrDefault(currency, Map.of());
        for (var e : neighbors.entrySet()) {
            if (!visited.containsKey(e.getKey())) {
                double newAmount = curAmount * e.getValue();
                visited.put(e.getKey(), newAmount);
                q.offer(new String[]{e.getKey(), String.valueOf(newAmount)});
            }
        }
    }
    return -1;   // not reachable
}
```

**Complexity.** O(V + E) where V is currencies, E is direct rate pairs.

---

## The recurring bug shapes across all 10 samples

Tally what you saw:

| Bug shape | Sample # |
|-----------|:--------:|
| Missing status filter | 1, 3, 4, 5, 6, 8 |
| Missing null check | 2 |
| Wrong field | 7 |
| Wrong queue assignment / logic | 9 |
| Missing inverse case | 10 |

**Takeaway.** ~60% of Karat Part-1 bugs are "missing status filter". If you don't see the bug in 60 seconds, ask: **is there a status field, and is it being filtered?**

---

## Practice protocol

**Sunday afternoon (Study 3):** work Samples 1, 3, 8, 9 — cover the finance domain.
**Sunday evening:** if time allows, work 2 more.
**Monday morning drill:** skim solutions of samples you didn't attempt; make sure you can voice the pattern.

Time yourself. Target: **20–25 min per problem** by the end of Sunday.

---

[← 01_patterns_and_ds](./01_patterns_and_ds.md) · [→ 06_CHEAT_SHEET.md](./06_CHEAT_SHEET.md)
