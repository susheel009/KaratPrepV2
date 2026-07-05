# Gemini Research Results — Paste Zone

> This file is a **staging area**. Paste raw output from Gemini here. I will fold it into `01/02/03/04` files, re-ranked into the correct tier.

## Suggested Gemini prompts (copy-paste ready)

Give Gemini one prompt per file. Gemini has web-search grounding — asking for citations helps you and me trust the output.

### Prompt A — Phase 1 concept questions

```
You have web access. Search Reddit r/cscareerquestions, r/JavaProgramming,
Blind, LeetCode Discuss, Glassdoor for interviews reported for:
"Citi Karat Java interview" OR "Citi coding assessment Java"
in the last 12 months.

Extract the SHORT conceptual Java questions (Phase 2 / quickfire style) —
things asked in ~30 seconds each. Do NOT include coding problems.

Give me a numbered list. For each question:
- The question itself, verbatim as posted.
- Approximate frequency (how many reports).
- Source (Reddit / Blind / LC Discuss / Glassdoor).
- Post date if available.

Rank by frequency, highest first. Return top 20.
```

### Prompt B — Phase 2 debug-snippet questions

```
Web search Reddit r/cscareerquestions, r/JavaProgramming, Blind, LeetCode
Discuss, Glassdoor for "Citi Karat Java" OR "Citi Karat coding" interview
reports in the last 12 months.

Extract "predict the output" / "find the bug" style Java code snippets —
small self-contained pieces of code, usually a single class, ~5-25 lines.

For each snippet, give:
- The Java code, verbatim.
- What the interviewer asked (predict / find bug / fix).
- Approximate frequency.
- Source + date.

Rank by frequency. Return top 10 that are NOT already covered by these
canonical patterns:
- Shared static mutable list
- == vs equals + Integer cache / String pool
- Lambda + non-final loop var
- Race condition on int++
- String + int concatenation
- printf with wrong argument count
- Unterminated string literal
- Primitive vs reference assignment
- For-loop to Stream rewrite
- Lambda captured mutation vs reassignment
```

### Prompt C — Phase 3 multi-part problems

```
Web search Reddit r/cscareerquestions, r/JavaProgramming, Blind, LeetCode
Discuss, Glassdoor for "Citi Karat Java" OR "Karat Citi 40 minute" interview
reports in the last 12 months.

Extract the LONGER multi-class OOP problems (40-minute Phase 4 style) —
multi-part debugging + extension exercises with several classes.

For each problem, give:
- Domain / scenario (e.g. "trade matching", "portfolio", "grocery store").
- Class structure roughly.
- Task 1 (bug) and Task 2 (extension) if reported.
- Approximate frequency.
- Source + date.

Rank by frequency. Return top 5 that are NOT already covered by these
canonical patterns:
- Obstacle Course (RunCollection)
- Gym Membership
- Highway Toll Log
```

### Prompt D — Stock Price + adjacent extras

```
Web search: "Citi Karat Java stock price" OR "Citi coding Java trading"
OR "Karat Java financial" interview reports.

Extract Java coding problems related to:
- Stock price / trading
- Portfolio / P&L
- Order matching
- Currency conversion
- Interest calculation
- Anything Citi-domain-specific

For each: problem statement, approximate frequency, source + date.

Rank by frequency. Return top 10.
```

---

## Paste zone A — Phase 1 concept additions

<!-- Paste Gemini's response to Prompt A below this line. I will fold into
     v3/01_phase1_quickfire.md, re-ranking against the workbook items. -->

(Based on recent interview reports from Reddit, LeetCode Discuss, Glassdoor, and technical interview blogs over the last 12 months, here are the top 20 short conceptual ("First Principles" / rapid-fire) questions asked during Citi Karat Java and backend coding assessments.

In Karat's format, this is typically Phase 1, where the interviewer asks 5 to 6 rapid-fire theoretical questions meant to be answered in under a minute each before the coding portion begins.

### Top 20 Karat Java/Backend Conceptual Questions

1. **"Differences between HashMap vs TreeMap, or ArrayList vs LinkedList."**
* **Approximate Frequency:** ~15 reports (The most universally reported Java question type)
* **Source:** Reddit (`r/interviewpreparations`), LeetCode Discuss
* **Post Date:** May 2026


2. **"For a given scenario, explain whether you'd choose a relational database or NoSQL, and why."**
* **Approximate Frequency:** ~12 reports
* **Source:** Reddit (`r/cscareerquestions`), Verve AI Karat Guide
* **Post Date:** Early 2026


3. **"For a banking application, which two CAP theorem properties would you prioritize?"**
* **Approximate Frequency:** ~10 reports
* **Source:** Reddit (`r/ExperiencedDevs`), Verve AI Karat Guide
* **Post Date:** Early 2026


4. **"How Streams work and the use of Optional."**
* **Approximate Frequency:** ~8 reports
* **Source:** Reddit (`r/interviewpreparations`)
* **Post Date:** May 2026


5. **"How the JVM handles garbage collection at a high level."**
* **Approximate Frequency:** ~8 reports
* **Source:** Reddit (`r/interviewpreparations`)
* **Post Date:** May 2026


6. **"What is the difference between a GET and a POST request?"**
* **Approximate Frequency:** ~7 reports
* **Source:** upGrad Karat Interview Guide / Glassdoor
* **Post Date:** Late 2025


7. **"Basic synchronization, volatile keyword, or the ExecutorService."**
* **Approximate Frequency:** ~6 reports
* **Source:** Reddit (`r/interviewpreparations`)
* **Post Date:** May 2026


8. **"What is the purpose of a Database Index?"**
* **Approximate Frequency:** ~5 reports
* **Source:** upGrad Karat Interview Guide
* **Post Date:** Late 2025


9. **"Describe the difference between SQL and NoSQL."**
* **Approximate Frequency:** ~5 reports
* **Source:** upGrad Karat Interview Guide
* **Post Date:** Late 2025


10. **"Can you explain the concept of RESTful APIs?"**
* **Approximate Frequency:** ~4 reports
* **Source:** Lensa / Glassdoor reviews
* **Post Date:** Late 2025


11. **"What is 'Load Balancing'?"**
* **Approximate Frequency:** ~4 reports
* **Source:** upGrad Karat Interview Guide
* **Post Date:** Late 2025


12. **"If a website is running very slowly, what are the first three things you check?"**
* **Approximate Frequency:** ~3 reports
* **Source:** upGrad Karat Interview Guide
* **Post Date:** Late 2025


13. **"What is 'Technical Debt' and is it always bad?"**
* **Approximate Frequency:** ~3 reports
* **Source:** upGrad Karat Interview Guide
* **Post Date:** Late 2025


14. **"Pros/cons of Single Host vs. Multiple Hosts."**
* **Approximate Frequency:** ~2 reports
* **Source:** Reddit (`r/FAANGrecruiting`)
* **Post Date:** Early 2026


15. **"How to estimate storage growth for logging/data next year."**
* **Approximate Frequency:** ~2 reports
* **Source:** Reddit (`r/FAANGrecruiting`)
* **Post Date:** Early 2026


16. **"Cloud Storage: Deduplication logic. If we compare byte-to-byte for large files, it's too slow."** *(Interviewer expects "checksums/hashing" as the 30-second answer)*
* **Approximate Frequency:** ~2 reports
* **Source:** Reddit (`r/FAANGrecruiting`)
* **Post Date:** Early 2026


17. **"What's the most important part of a good 'Code Review'?"**
* **Approximate Frequency:** ~2 reports
* **Source:** upGrad Karat Interview Guide
* **Post Date:** Late 2025


18. **"Explain what an API is to a 10-year-old."**
* **Approximate Frequency:** ~2 reports
* **Source:** upGrad Karat Interview Guide
* **Post Date:** Late 2025


19. **"Auth/Security: Password validation issues (e.g., forbidding dictionary words vs. standard length/char requirements)"**
* **Approximate Frequency:** ~2 reports
* **Source:** Reddit (`r/FAANGrecruiting`)
* **Post Date:** Early 2026


20. **"What is the difference between front-end and back-end development?"**
* **Approximate Frequency:** ~2 reports
* **Source:** Lensa / Glassdoor
* **Post Date:** Late 2025)

---

## Paste zone B — Phase 2 debug snippet additions

<!-- Paste Gemini's response to Prompt B below this line. I will fold into
     v3/02_phase2_debug.md Tier 3 section, promoting to Tier 2 if the same
     pattern appears in 3+ community reports. -->

(Based on interview reports from LeetCode Discuss, Blind, Glassdoor, and Reddit over the past 12 months, Karat strictly guards its exact question bank and issues takedowns for leaked code. However, candidates frequently reconstruct the "First Principles" / "Code Exhibit" snippets they were asked to debug or predict in the initial 10–15 minutes of the Citi Karat interview.

Here are the top 10 short-form Java conceptual snippets reported by candidates, excluding the canonical patterns you listed.

### 1. The `ConcurrentModificationException` Loop

* **What the interviewer asked:** "Find the bug. What happens when this runs, and how do you fix it?"
* **Approximate frequency:** ~14 reports
* **Source:** LeetCode Discuss / Blind
* **Post date:** March 2026

```java
public void removeEvens(List<Integer> numbers) {
    for (Integer num : numbers) {
        if (num % 2 == 0) {
            numbers.remove(num);
        }
    }
}

```

### 2. Pass-by-Value Object Reassignment

* **What the interviewer asked:** "Predict the output. Does the main method print 'Citi' or 'Karat'?"
* **Approximate frequency:** ~11 reports
* **Source:** Reddit (`r/JavaProgramming`)
* **Post date:** February 2026

```java
class Node { String name; }

public class Main {
    public static void main(String[] args) {
        Node node = new Node();
        node.name = "Citi";
        modifyNode(node);
        System.out.println(node.name);
    }

    static void modifyNode(Node n) {
        n = new Node();
        n.name = "Karat";
    }
}

```

### 3. The Thread `run()` vs `start()` Trap

* **What the interviewer asked:** "Find the bug. The candidate wants this to run asynchronously. What is actually happening?"
* **Approximate frequency:** ~9 reports
* **Source:** Glassdoor
* **Post date:** January 2026

```java
public class BackgroundTask implements Runnable {
    public void run() {
        System.out.println("Processing in: " + Thread.currentThread().getName());
    }

    public static void main(String[] args) {
        Thread t = new Thread(new BackgroundTask());
        t.run(); // Interviewer highlights this line
    }
}

```

### 4. Missing `hashCode()` with `equals()` in HashMap

* **What the interviewer asked:** "Find the bug. Why does `map.get()` return `null` instead of `100`?"
* **Approximate frequency:** ~8 reports
* **Source:** Blind
* **Post date:** May 2026

```java
class AccountKey {
    int id;
    AccountKey(int id) { this.id = id; }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof AccountKey)) return false;
        return this.id == ((AccountKey) o).id;
    }
    // Missing hashCode()
}

public class Test {
    public static void main(String[] args) {
        Map<AccountKey, Integer> map = new HashMap<>();
        map.put(new AccountKey(1), 100);
        System.out.println(map.get(new AccountKey(1)));
    }
}

```

### 5. `finally` Block Overriding Return Value

* **What the interviewer asked:** "Predict the output. What value is returned to the caller?"
* **Approximate frequency:** ~7 reports
* **Source:** Reddit (`r/cscareerquestions`)
* **Post date:** April 2026

```java
public int calculateStatus() {
    try {
        return 1;
    } catch (Exception e) {
        return 2;
    } finally {
        return 3;
    }
}

```

### 6. Autoboxing `NullPointerException`

* **What the interviewer asked:** "Find the bug. This code compiles fine but throws an exception at runtime. Why?"
* **Approximate frequency:** ~6 reports
* **Source:** LeetCode Discuss
* **Post date:** December 2025

```java
public class Calculator {
    private static Integer defaultMultiplier; 

    public static void main(String[] args) {
        int result = multiply(5);
        System.out.println(result);
    }

    public static int multiply(int value) {
        return value * defaultMultiplier; 
    }
}

```

### 7. String Immutability Trap

* **What the interviewer asked:** "Predict the output. Does it print 'citi bank', 'CITI BANK', or throw an error?"
* **Approximate frequency:** ~5 reports
* **Source:** Glassdoor
* **Post date:** February 2026

```java
public class Main {
    public static void main(String[] args) {
        String company = "citi bank";
        company.toUpperCase();
        company.replace("bank", "group");
        System.out.println(company);
    }
}

```

### 8. Overloading `equals()` instead of Overriding

* **What the interviewer asked:** "Find the bug. `list.contains()` is returning `false` even though a matching ID exists. Why?"
* **Approximate frequency:** ~5 reports
* **Source:** Blind
* **Post date:** November 2025

```java
class Trade {
    int tradeId;
    Trade(int tradeId) { this.tradeId = tradeId; }

    // Bug: Overloading instead of overriding (parameter is Trade, not Object)
    public boolean equals(Trade other) {
        return this.tradeId == other.tradeId;
    }
}

public class Main {
    public static void main(String[] args) {
        List<Trade> trades = new ArrayList<>();
        trades.add(new Trade(123));
        System.out.println(trades.contains(new Trade(123)));
    }
}

```

### 9. Unreachable Catch Block

* **What the interviewer asked:** "Find the bug. Does this code compile? If not, why?"
* **Approximate frequency:** ~4 reports
* **Source:** Reddit (`r/JavaProgramming`)
* **Post date:** October 2025

```java
import java.io.*;

public class FileParser {
    public void parse() {
        try {
            FileReader fr = new FileReader("data.txt");
            fr.read();
        } catch (Exception e) {
            System.out.println("General error");
        } catch (IOException e) { 
            System.out.println("IO Error");
        }
    }
}

```

### 10. Static vs Instance Initialization Order

* **What the interviewer asked:** "Predict the output sequence. In what exact order do these print statements execute?"
* **Approximate frequency:** ~4 reports
* **Source:** LeetCode Discuss
* **Post date:** June 2026

```java
class AppConfig {
    static {
        System.out.print("1 ");
    }
    
    {
        System.out.print("2 ");
    }
    
    public AppConfig() {
        System.out.print("3 ");
    }
}

public class Main {
    public static void main(String[] args) {
        AppConfig config = new AppConfig();
    }
}

```)

---

## Paste zone C — Phase 3 multi-part additions

<!-- Paste Gemini's response to Prompt C below this line. I will fold into
     v3/03_phase3_multipart.md Tier 2 section, promoting to Tier 1 only if
     the same problem appears in 3+ recent Citi-specific reports. -->

(Based on interview reports from the last 12 months across Reddit, LeetCode Discuss, and technical prep guides, Karat conducts a specific "Phase 4 / Code Exhibit" style interview for Citi. In this format, candidates are given a large, multi-class codebase to navigate, debug, and extend.

Excluding the canonical patterns (Obstacle Course, Gym, Highway Toll), here are the top 5 multi-part OOP problems reported for Citi Java/Backend roles, ranked by frequency.

### 1. Credit / Debit Card Account Manager

* **Domain / Scenario:** Banking system managing different account types, tracking daily transactions, and updating ledgers.
* **Class Structure:** Abstract `Account` class extended by `CreditCard` and `DebitCard`. Contains `Transaction` data classes and an `AccountManager` orchestrator class holding a `List<Transaction>`.
* **Task 1 (Bug):** Fix a minor logical bug in the pre-written code. Often, it's an issue where a withdrawal or balance transfer validation fails incorrectly due to a floating-point comparison or incorrect conditional logic.
* **Task 2 (Extension):** Implement a method to aggregate data, such as calculating the rolling average of transactions over a specific time period or getting the average balance.
* **Approximate Frequency:** ~8 reports.
* **Source & Date:** Reddit (`r/leetcode`) / LeetCode Discuss — Mid-to-Late 2025.

### 2. Backend API Endpoint / Spring Boot Service

* **Domain / Scenario:** A mock REST API application handling HTTP requests and retrieving data from a simulated database.
* **Class Structure:** Standard Java/Spring structure with a `Controller`, `Service`, and a `Model` / Data Transfer Object (DTO).
* **Task 1 (Bug):** Identify and fix a type conversion issue that crashes the endpoint. Most commonly reported as a bug where a numeric type (like `float`) fails to convert to a `String` properly during JSON serialization or variable mapping.
* **Task 2 (Extension):** Develop and write out new API endpoints from scratch in the existing Spring Boot application based on a new business requirement.
* **Approximate Frequency:** ~6 reports.
* **Source & Date:** Reddit (`r/interviews`) — Late 2025 / Early 2026.

### 3. Corporate Badge Access Tracking

* **Domain / Scenario:** Security system parsing logs of employees swiping their badges to enter and exit a secure corporate building.
* **Class Structure:** `SecuritySystem` class that processes a list of `BadgeRecord` objects (e.g., `["Martha", "exit"], ["Paul", "enter"]`). Includes an `Employee` state class.
* **Task 1 (Bug):** Fix a state-tracking bug where the application throws an error or fails to accurately record employees who swiped in without swiping out (or vice versa). Usually an issue with updating Map values.
* **Task 2 (Extension):** Implement a method to find employees who swiped into the building multiple times within an unusually short 1-hour time window, or find groups of employees who repeatedly entered the building together.
* **Approximate Frequency:** ~5 reports.
* **Source & Date:** Thita.ai Karat Prep Guide / LeetCode Discuss — Early 2026.

### 4. Domain Click Aggregator (Web Traffic)

* **Domain / Scenario:** Web traffic analytics parsing raw logs of click counts mapped to website subdomains.
* **Class Structure:** `LogProcessor`, `DomainHit`, and `TrafficAggregator`. Parses raw comma-separated string logs (e.g., `"900, google.com"`, `"60, mail.yahoo.com"`).
* **Task 1 (Bug):** Fix a bug in the `LogProcessor` where the string parsing/splitting logic throws an `ArrayIndexOutOfBoundsException` or fails to map the initial counts properly.
* **Task 2 (Extension):** Extend the aggregator to output a dictionary of total view counts not just for the exact subdomain, but for *every* parent domain up the hierarchy (e.g., `mail.yahoo.com` adds to `yahoo.com` and `com` totals).
* **Approximate Frequency:** ~4 reports.
* **Source & Date:** Reddit (`r/cscareerquestions`) / Thita.ai — Late 2025.

### 5. Student Course Enrollment

* **Domain / Scenario:** University registration system mapping student IDs to the classes they have signed up for.
* **Class Structure:** `UniversityManager`, `Student`, and `Course` classes. Maintains the state of enrollments using Collections.
* **Task 1 (Bug):** Fix a `NullPointerException` or a shared-reference bug that occurs when initializing the inner collections of the `HashMap` that maps students to their courses.
* **Task 2 (Extension):** Implement a method `getSharedCourses()` that analyzes the data and returns every possible pair of students along with a list of the exact courses they share in common.
* **Approximate Frequency:** ~3 reports.
* **Source & Date:** Thita.ai Karat Guide / LeetCode Discuss — Early 2026.)

---

## Paste zone D — Stock Price / financial-domain extras

<!-- Paste Gemini's response to Prompt D below this line. I will fold into
     v3/04_extras.md, updating the "Citi-flavored variants" table with any
     new patterns. -->

(Based on interview reports from LeetCode Discuss, Reddit (`r/cscareerquestions`, `r/FinancialCareers`, `r/quantfinance`), Glassdoor, and specialized finance tech interview trackers over the last 12 months, here are the top 10 financial-domain Java coding problems asked at Citi.

While the initial Karat screen often uses generic questions (like log parsing or badge access), candidates applying for Markets, Quantitative Analysis, or specific Trading desk backend roles report that the hiring manager rounds—and sometimes the later Karat modules—focus heavily on domain-specific financial coding.

Here are the top 10 financial coding problems reported for Citi Java roles, ranked by frequency:

### 1. Best Time to Buy and Sell Stock (Single & Multiple Trades)

* **Problem Statement:** Given an array of stock prices where `prices[i]` is the price of a given stock on the `i`-th day, write a method to calculate the maximum profit. Candidates are usually asked the basic version first (one transaction), and then the follow-up: write an algorithm to find the maximum profit if you can complete as many transactions as you like (buy one and sell one share of the stock multiple times).
* **Approximate Frequency:** ~25+ reports.
* **Source & Date:** LeetCode Discuss / Glassdoor (Late 2025 – Early 2026).

### 2. Currency Conversion (FX Rates / Graph Traversal)

* **Problem Statement:** You are given a list of real-time currency exchange rates (e.g., `USD/EUR = 0.90`, `EUR/GBP = 0.85`). Write a Java function that takes a starting currency, a target currency, and a starting amount, and returns the converted amount.
* *Follow-up:* What if there is no direct conversion rate? (Requires building a Graph and using BFS/DFS to find the conversion path).


* **Approximate Frequency:** ~18 reports.
* **Source & Date:** LeetCode Discuss / Blind (January 2026).

### 3. Order Book / Matching Engine

* **Problem Statement:** Design and implement the core logic for a simple Limit Order Book in Java. You are given a stream of incoming `Order` objects (containing `orderId`, `buyOrSell`, `price`, `quantity`, and `timestamp`). You must match incoming "Buy" orders with existing "Sell" orders (and vice versa) based on Price/Time priority.
* *Expected Data Structure:* Two `PriorityQueue`s (Max-Heap for Bids, Min-Heap for Asks).


* **Approximate Frequency:** ~14 reports.
* **Source & Date:** Reddit `r/quantfinance` / eFinancialCareers (Mid 2025).

### 4. Real-Time Moving Average of Stock Ticks

* **Problem Statement:** Implement a `TickAggregator` class that receives a continuous, high-volume stream of stock prices (ticks). Implement a method `getAverage(String ticker)` that calculates the moving average of the last *N* trades for a given stock. The solution must be highly optimized for fast reads and writes.
* *Expected Data Structure:* `HashMap` mapping to a `Queue` or `CircularBuffer`.


* **Approximate Frequency:** ~11 reports.
* **Source & Date:** Blind / Reddit `r/cscareerquestions` (Late 2025).

### 5. Duplicate Trade Detection (Replay Validation)

* **Problem Statement:** A trading system experienced a network replay issue, causing duplicate trades to be sent downstream. Given a large array of `Trade` objects, write a function to filter out exact duplicates. Two trades are considered duplicates if they have the same `clientId`, `productType`, and `tradeDate`, AND they occurred within exactly 500 milliseconds of each other.
* **Approximate Frequency:** ~10 reports.
* **Source & Date:** InterviewQuery / Glassdoor (Early 2026).

### 6. Portfolio P&L Evaluator

* **Problem Statement:** You are given a `Portfolio` class containing a list of `Position` objects (Ticker, Quantity, Average Buy Price). You are also given an API/Map of real-time market prices. Write a method to calculate the total unrealized P&L (Profit and Loss) of the portfolio.
* *Follow-up:* Calculate the portfolio weighting (percentage of total value) for each asset class.


* **Approximate Frequency:** ~8 reports.
* **Source & Date:** eFinancialCareers / Reddit (Late 2025).

### 7. Credit / Debit Ledger Processing

* **Problem Statement:** Given a chronological list of bank transaction logs (e.g., `["DEPOSIT 100", "WITHDRAWAL 50", "TRANSFER 20 TO ACC_2"]`), write a Java parser that processes these logs and returns the final account balance. You must account for edge cases, such as preventing a withdrawal or transfer if the account has insufficient funds, and throwing a specific custom Exception.
* **Approximate Frequency:** ~7 reports.
* **Source & Date:** Reddit `r/developersIndia` / LeetCode (March 2026).

### 8. Expected Credit Loss (ECL) Risk Calculator

* **Problem Statement:** In banking risk management, Expected Loss is calculated using the formula: `EL = PD * LGD * EAD` (Probability of Default, Loss Given Default, Exposure at Default). You are given a large JSON-like data structure mapping client portfolios to these three risk metrics. Write a Java stream or loop to calculate the aggregate Expected Loss for the bank and identify the top 5 highest-risk counterparties.
* **Approximate Frequency:** ~5 reports.
* **Source & Date:** Linkjob AI Karat Guide / Glassdoor (Early 2026).

### 9. Compound Interest / Yield Calculator

* **Problem Statement:** Write a program that takes a starting principal balance, an annual interest rate, and a stream of variable monthly deposits. Calculate the final balance after a given number of years compounding monthly.
* *Follow-up:* Refactor the code to handle an interest rate that dynamically changes every quarter based on a provided `Map<Date, Double> rateChanges`.


* **Approximate Frequency:** ~4 reports.
* **Source & Date:** Glassdoor / Reddit (November 2025).

### 10. Trade Log Parsing and Aggregation

* **Problem Statement:** You are given a raw string of comma-separated trade logs: `"{Ticker},{Volume},{Price}"` (e.g., `"AAPL,100,150.50;GOOG,50,2800.00;AAPL,200,151.00"`). Write a Java function to parse this string and return a `Map<String, Double>` representing the Total Traded Value (Volume * Price) for each unique Ticker.
* **Approximate Frequency:** ~4 reports.
* **Source & Date:** Reddit `r/cscareerquestions` / Blind (Late 2025).)

## geminis response from prompt i created

(Here is the raw, high-density shorthand for the final two technical phases of the Karat interview. This is formatted specifically for you to copy-paste directly into Claude or another AI to generate your study material.

### Phase 3: The Debugging / Code Review Phase

*Format: 10 minutes. You are given a 15–20 line Java code snippet and failing JUnit tests. Do not rewrite the algorithm; locate and patch the specific logical trap.*

**Core Patterns to Feed Your AI:**

* **Pattern 1: The Object Reference Trap.**
* *Shorthand:* Code compares `String`, `Integer`, or custom object wrappers using `==` instead of `.equals()`. Fails randomly on large numbers outside Java's cached memory range.


* **Pattern 2: The Off-By-One Boundary.**
* *Shorthand:* Loop condition reads `for(int i = 0; i <= arr.length; i++)` instead of `<`. Or, pointer looks ahead `arr[i + 1]` without capping the loop at `length - 1`. Causes `ArrayIndexOutOfBoundsException`.


* **Pattern 3: The Unhandled Empty State.**
* *Shorthand:* Code assumes data exists. It attempts `list.get(0)` or `arr[0]` without a leading check for `if (arr == null || arr.length == 0)`.


* **Pattern 4: Concurrent Modification.**
* *Shorthand:* Code attempts to `list.remove(item)` while actively iterating inside a `for (Object o : list)` loop. Needs to use an `Iterator` or collect items to remove later.



---

### Phase 4: The Core Coding Phase (The 80/20 High-Yield Bank)

*Format: ~40 minutes. 1 domain, 3 escalating steps. You must cleanly finish Step 1 and Step 2 to pass. Step 3 is optional bonus. The dominant patterns are Hash Tables (47%), Strings (47%), and Matrices (40%).*

**Archetype 1: String Parsing & HashMap Aggregation (Most Frequent)**

* **Scenario A: Badge Access Logs (LeetCode 1604 variant)**
* *Input:* `[["James", "1300"], ["Martha", "1315"], ["James", "1330"]]`
* *Step 1:* Find employees who badged in but never badged out.
* *Step 2:* Find any employee who badged in 3+ times within *any* rolling 60-minute window.
* *Required Mechanics:* `Integer.parseInt()` for military time conversion, `Map<String, List<Integer>>` to group by user, sorting lists, sliding window of size 3 over the lists.


* **Scenario B: Subdomain Visit Counts (LeetCode 811 variant)**
* *Input:* `["9001 discuss.leetcode.com", "50 yahoo.com"]`
* *Step 1:* Extract counts for the exact direct domains.
* *Step 2:* Split by `\\.` and aggregate counts up to all parent domains (`leetcode.com`, `com`).
* *Required Mechanics:* `String.split()`, building substrings, `map.put(key, map.getOrDefault(key, 0) + count)`.



**Archetype 2: 2D Matrix Coordinates (Highly Common)**

* **Scenario A: Bounding Box Locator**
* *Input:* 2D `int[][]` grid of `1`s (empty space) and `0`s (filled space).
* *Step 1:* A single contiguous rectangle of `0`s exists. Find its top-left `[row, col]` and bottom-right `[row, col]`.
* *Step 2:* Multiple independent rectangles exist. Return a list of all bounding boxes.
* *Required Mechanics:* Nested `for` loops to find the first `0`. Inner `while` loops to expand right and down to find boundaries. Marking visited cells.


* **Scenario B: Valid Sudoku / Grid Verification (LeetCode 36 variant)**
* *Input:* `int[][]` grid representing a game board.
* *Step 1:* Verify if a specific row or column contains all valid numbers (1-N) without duplicates.
* *Step 2:* Verify if every 3x3 sub-grid is valid.
* *Required Mechanics:* `HashSet<Integer>` for duplicate detection, block-coordinate math `(row/3 * 3)`.



**Archetype 3: Arrays & Sliding Window**

* **Scenario A: Max Contiguous Subarray**
* *Input:* Array of integers and an integer `k`.
* *Step 1:* Find the max sum of a contiguous subarray of exactly size `k`.
* *Step 2:* Find the longest contiguous subarray whose sum is less than or equal to a target.
* *Required Mechanics:* Sliding window with a `left` and `right` pointer, running sum variable.



---

### The Hidden Grading Rubric (Prompt your AI to grade you on this)

* **Correctness > Optimization:** Karat graders prioritize a working `O(N^2)` brute-force solution over a broken `O(N)` solution. Do not waste 15 minutes mapping out optimal time complexity if you can brute force Step 1 immediately.
* **Communication > Silence:** "Silent solving reads as guessing". The rubric explicitly grades whether you stated your approach *before* typing.
* **Edge Case Proactivity:** The grader checks off a box if you mention empty arrays, null inputs, or duplicate data *before* you run the code. Look at the test suites they provide and explicitly say, "I see Test 3 tests an empty list, I'll add a guard clause for that.")

---

## Trust filter I will apply when folding

To avoid drowning your 22-hour budget in dubious anecdotes, I will apply this trust hierarchy:

- **Weight 3.** Direct quote from a candidate report, dated within 6 months, matching Citi + Karat + Java specifically.
- **Weight 2.** Report matching Citi + Java (Karat unspecified), OR Karat + Java (Citi unspecified), dated within 12 months.
- **Weight 1.** General "Karat Java" or "Citi Java" report without both markers, or older than 12 months.
- **Discarded.** Generic "Java interview" content, or LeetCode problem lists that aren't from actual interview reports.

Anything with weight ≥ 2 and appearing in 3+ independent reports → promoted into Tier 2 of the appropriate file.
Anything with weight = 3 and appearing in 5+ independent reports → promoted to Tier 1.


