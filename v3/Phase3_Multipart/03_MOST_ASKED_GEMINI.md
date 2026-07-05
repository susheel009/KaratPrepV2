# 03 — Most-Asked Ladder Problems per Gemini (Top 5, With Sources)

> Ranked by community-report frequency. Every entry has source + date + independent WebSearch verification where done.

---

## #1 — Credit / Debit Card Account Manager

**Source:** Gemini (Reddit `r/leetcode`, LeetCode Discuss — Mid-to-Late 2025) ~8 reports.

### Domain
Banking system. Abstract `Account` extended by `CreditCard` and `DebitCard`. Tracks `Transaction`s. Aggregator `AccountManager` holds a `List<Transaction>`.

### Skeleton (structural)
```java
abstract class Account {
    String accountId;
    double balance;
    abstract boolean canTransact(double amount);
    void applyTransaction(Transaction t) { ... }
}

class DebitCard extends Account {
    @Override
    boolean canTransact(double amount) {
        return balance >= amount;   // BUG candidate: floating-point comparison
    }
}

class CreditCard extends Account {
    double creditLimit;
    @Override
    boolean canTransact(double amount) {
        return (balance + creditLimit) >= amount;
    }
}

class Transaction {
    String accountId;
    double amount;
    Instant timestamp;
    String type;   // "DEBIT" | "CREDIT" | "TRANSFER"
}

class AccountManager {
    List<Transaction> transactions = new ArrayList<>();
    Map<String, Account> accounts = new HashMap<>();
    // Part 1: buggy validation on withdrawal
    // Part 2: rolling average
}
```

### Part 1 — Common bug (per Gemini reports)
A withdrawal or balance-transfer validation fails incorrectly. Usual culprits:
- **Floating-point comparison:** `balance == amount` fails when both are results of arithmetic (0.1 + 0.2 != 0.3). Fix: use `BigDecimal` for money, or `Math.abs(a - b) < EPSILON`.
- **Wrong conditional:** `>` instead of `>=` for balance check.
- **Off-by-one in the ledger:** duplicated transaction on retry.

### Part 2 — Rolling average
```java
public double rollingAverage(String accountId, int windowDays) {
    Instant now = Instant.now();
    Instant cutoff = now.minus(windowDays, ChronoUnit.DAYS);
    return transactions.stream()
        .filter(t -> t.accountId.equals(accountId))
        .filter(t -> t.timestamp.isAfter(cutoff))
        .mapToDouble(t -> t.amount)
        .average()
        .orElse(0.0);
}
```

### Follow-ups
- Concurrent transactions on same account → thread safety.
- Historical balance at a given time (event-sourcing pattern).
- FX conversion if account currencies differ.

**Precision lesson (say aloud):** Money should NEVER be `double`. Use `BigDecimal` (from String), `long` cents, or a `Money` value class.

---

## #2 — Backend API / Spring Boot Service

**Source:** Gemini (Reddit `r/interviews`, Late 2025 / Early 2026) ~6 reports.

### Domain
Mock REST API app. Controller / Service / Model.

### Common bug (per Gemini reports)
Type-conversion issue during JSON serialization / variable mapping. Most-reported:
- `float` → `String` conversion loses precision or formats incorrectly.
- `Integer` unboxed for a null value → NPE.
- `LocalDateTime` serialised without a format → ISO but expected friendly.

### Skeleton
```java
@RestController
class TradeController {
    private final TradeService service;
    TradeController(TradeService s) { this.service = s; }

    @GetMapping("/trades/{id}")
    Trade get(@PathVariable String id) { return service.getTrade(id); }

    @PostMapping("/trades")
    Trade create(@RequestBody TradeDto dto) { return service.create(dto); }
}

class TradeDto {
    String symbol;
    int quantity;
    float price;   // BUG: float in a financial DTO
}
```

### Part 2 — Extension
Add a new endpoint per business requirement. Example: `GET /trades?symbol=X&fromDate=...&toDate=...` filter.

```java
@GetMapping("/trades")
List<Trade> search(@RequestParam String symbol,
                   @RequestParam(required = false) String fromDate,
                   @RequestParam(required = false) String toDate) {
    return service.search(symbol, fromDate, toDate);
}
```

### Panic-sheet Spring vocabulary
- `@RestController` — controller returning JSON.
- `@RequestMapping`, `@GetMapping`, `@PostMapping`, `@PutMapping`, `@DeleteMapping`.
- `@PathVariable`, `@RequestParam`, `@RequestBody`.
- `@Service`, `@Repository`, `@Component` — beans.
- `@Autowired` — DI (prefer constructor injection).
- `@ExceptionHandler`, `@ControllerAdvice` — error handling.
- `@Valid` + `@NotNull` / `@NotEmpty` for input validation.

**Full Spring panic sheet:** [`../panic_sheets/spring_panic.md`](../panic_sheets/spring_panic.md).

---

## #3 — Corporate Badge Access Tracking (LeetCode 1604 variant)

**Source:** Gemini (Thita.ai Karat Prep Guide / LeetCode Discuss, Early 2026) ~5 reports.
**Verified [WS]:** Confirmed Karat pattern — appears in multiple candidate reports for security systems.

### Domain
Security parses log of badge swipes (enter/exit). Employee state class.

### Sample input
```
[["Martha", "exit"], ["Paul", "enter"], ["Paul", "exit"], ["Martha", "enter"], ...]
```
Or with times:
```
[["James", "1300"], ["Martha", "1315"], ["James", "1330"], ["James", "1345"]]
```

### Part 1 — Missing badge-out detection

**Contract.** Return employees who badged into a secured area without a corresponding exit within the day.

```java
class SecuritySystem {
    Map<String, Deque<String>> state = new HashMap<>();  // employee → stack of "enter"/"exit" events

    public void processEvent(String employee, String eventType) {
        state.computeIfAbsent(employee, k -> new ArrayDeque<>()).push(eventType);
    }

    public List<String> findMissingExit() {
        List<String> result = new ArrayList<>();
        for (Map.Entry<String, Deque<String>> e : state.entrySet()) {
            Deque<String> events = e.getValue();
            if (!events.isEmpty() && events.peek().equals("enter")) {
                result.add(e.getKey());
            }
        }
        return result;
    }
}
```

### Part 2 — Find frequent badge-ins in 1-hour window

**Contract.** Return employees who badged in 3+ times within ANY rolling 60-minute window. Return one such window per employee.

```java
public Map<String, List<String>> findFrequentAccess(Map<String, List<String>> log) {
    // log: employee → list of "HHMM" times (24-hr)
    Map<String, List<String>> result = new HashMap<>();
    for (Map.Entry<String, List<String>> e : log.entrySet()) {
        List<Integer> minutes = e.getValue().stream()
            .map(this::toMinutes)
            .sorted()
            .toList();
        for (int i = 0; i + 2 < minutes.size(); i++) {
            if (minutes.get(i + 2) - minutes.get(i) <= 60) {
                result.put(e.getKey(), List.of(
                    fromMinutes(minutes.get(i)),
                    fromMinutes(minutes.get(i + 1)),
                    fromMinutes(minutes.get(i + 2))
                ));
                break;   // first window only per contract
            }
        }
    }
    return result;
}

private int toMinutes(String hhmm) {
    int t = Integer.parseInt(hhmm);
    return (t / 100) * 60 + (t % 100);
}
private String fromMinutes(int m) {
    return String.format("%d", (m / 60) * 100 + (m % 60));
}
```

**Voice the algorithm:** *"Sort each employee's times to minutes. Sliding window of size 3 — if the third element within 60 minutes of the first, we've found the window. Return the first such."*

### Complexity
O(N log N) per employee for sort + O(N) sweep. Overall O(E · N log N) for E employees.

---

## #4 — Domain Click Aggregator (LeetCode 811 variant)

**Source:** Gemini (Reddit `r/cscareerquestions`, Thita.ai, Late 2025) ~4 reports.
**Verified [WS]:** LeetCode 811 is officially tagged as a Karat interview question, frequency 1.07.

### Domain
Web traffic. Raw logs `"count, subdomain"`.

Input: `["900 discuss.leetcode.com", "50 mail.yahoo.com", "1 leetcode.com"]`
Output aggregated: `{"discuss.leetcode.com": 900, "leetcode.com": 901, "com": 950, "yahoo.com": 50, "mail.yahoo.com": 50}`

### Part 1 — Parse + count direct domains
```java
public Map<String, Integer> parseDirect(List<String> lines) {
    Map<String, Integer> result = new HashMap<>();
    for (String line : lines) {
        String[] parts = line.split(" ");
        int count = Integer.parseInt(parts[0]);
        String domain = parts[1];
        result.merge(domain, count, Integer::sum);
    }
    return result;
}
```

### Part 2 — Aggregate to all parent domains

**Contract.** `mail.yahoo.com` visits also count for `yahoo.com` and `com`.

```java
public Map<String, Integer> aggregate(List<String> lines) {
    Map<String, Integer> result = new HashMap<>();
    for (String line : lines) {
        String[] parts = line.split(" ");
        int count = Integer.parseInt(parts[0]);
        String domain = parts[1];
        String[] segments = domain.split("\\.");
        StringBuilder sb = new StringBuilder();
        // build subdomains from right to left
        for (int i = segments.length - 1; i >= 0; i--) {
            if (sb.length() > 0) sb.insert(0, ".");
            sb.insert(0, segments[i]);
            result.merge(sb.toString(), count, Integer::sum);
        }
    }
    return result;
}
```

**Voice the algorithm:** *"Split on dot. For each domain, walk right-to-left, building substrings 'com', 'yahoo.com', 'mail.yahoo.com'. Add count to each in the map."*

### Trap
`.split(".")` is regex — `.` matches any character. Must escape: `.split("\\.")`.

---

## #5 — Student Course Enrollment

**Source:** Gemini (Thita.ai Karat Guide / LeetCode Discuss, Early 2026) ~3 reports.

### Domain
University. `Student` → `List<Course>`. `UniversityManager` orchestrates.

### Part 1 — NullPointerException / shared-reference bug

**Classic bug pattern:**
```java
Map<Integer, List<Course>> enrollments = new HashMap<>();
List<Course> empty = new ArrayList<>();

public void enroll(int studentId, Course c) {
    enrollments.getOrDefault(studentId, empty).add(c);   // BUG
}
```

Problems:
1. `getOrDefault` returns `empty` when key is missing — but adds to the SHARED `empty` list, corrupting the default.
2. Adding to the returned list doesn't put anything in the map.

**Fix — use `computeIfAbsent`:**
```java
public void enroll(int studentId, Course c) {
    enrollments.computeIfAbsent(studentId, k -> new ArrayList<>()).add(c);
}
```

### Part 2 — `getSharedCourses` (pairs of students, their shared courses)

**Contract.** For every pair of students, return the list of courses they both take.

```java
public Map<Set<Integer>, List<Course>> getSharedCourses() {
    Map<Set<Integer>, List<Course>> result = new HashMap<>();
    List<Integer> studentIds = new ArrayList<>(enrollments.keySet());
    for (int i = 0; i < studentIds.size(); i++) {
        for (int j = i + 1; j < studentIds.size(); j++) {
            Set<Course> a = new HashSet<>(enrollments.get(studentIds.get(i)));
            Set<Course> b = new HashSet<>(enrollments.get(studentIds.get(j)));
            a.retainAll(b);   // intersection
            if (!a.isEmpty()) {
                result.put(Set.of(studentIds.get(i), studentIds.get(j)), new ArrayList<>(a));
            }
        }
    }
    return result;
}
```

**Complexity.** O(S² · C) where S = students, C = avg courses per student.

**Alternative — build reverse index (better if C is small):**
```java
// Course → set of students taking it
Map<Course, Set<Integer>> reverseIdx = new HashMap<>();
for (var e : enrollments.entrySet()) {
    for (Course c : e.getValue()) {
        reverseIdx.computeIfAbsent(c, k -> new HashSet<>()).add(e.getKey());
    }
}
// For each course, generate pairs of students taking it, accumulate.
```

---

## The recurring bug family — memorize these 4 shapes

Every Gemini top-5 problem's Part 1 bug is one of:

1. **Missing filter** — code aggregates over ALL items when it should filter (Stock Price Part 1 — missing add; Obstacle Course — missing complete filter; Gym — missing SILVER).
2. **Wrong field / wrong aggregation** — sums the wrong column (workbook Fitness Tracker variant).
3. **Shared / uninitialised mutable state** — sharing an `empty` default list or forgetting to init in constructor.
4. **Float / double / decimal comparison** — money as `double`, `==` on floats.

If you see the Part 1 setup and think about which of these 4 the bug is, you'll usually find it in <2 minutes.

---

[← 02_WORKBOOK_PROBLEMS](./02_WORKBOOK_PROBLEMS.md) · [→ 04_patterns_and_ds.md](./04_patterns_and_ds.md)
