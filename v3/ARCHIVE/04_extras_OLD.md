# 04 — Extras (Insurance file: Stock Price + adjacent patterns)

> Insurance against surprise problems outside the workbook. High-frequency patterns reported in Citi Karat and general Karat Java community reports.
> **Do not over-invest here.** Read Tier 1, drill the top 2, skim the rest.

---

## Priority Table

| Rank | Pattern | Tier | Why it appears | LC # |
|:----:|---------|:----:|----------------|------|
| 1 | **Stock Price — Best Time to Buy and Sell I** (max profit, single txn) | 🔴 1 | You reported it. Classic. Citi-flavored (financial firm) | 121 |
| 2 | **Stock Price II** (unlimited transactions) | 🔴 1 | Common follow-up to #1 | 122 |
| 3 | Two Sum (hash-map pattern) | 🟡 2 | Universal warm-up | 1 |
| 4 | Sliding window max/min | 🟡 2 | Follow-up in trading scenarios | 3, 209 |
| 5 | LRU Cache (LinkedHashMap trick) | 🟡 2 | Common design question | 146 |
| 6 | Valid Parentheses (stack pattern) | 🟡 2 | Data-structure warm-up | 20 |
| 7 | Merge Two Sorted Lists / Arrays | 🟢 3 | Basic pattern | 21, 88 |
| 8 | Fibonacci / Climbing Stairs (DP intro) | 🟢 3 | DP mindset check | 70 |

**GEMINI HOOK.** If Gemini surfaces additional Citi-specific problems (order matching, P&L calc, portfolio value, currency conversion), paste into `GEMINI_RESULTS.md` — I will re-rank into Tier 1 if they show up in multiple community reports.

---

## Tier 1 — Drill these

### 1. Best Time to Buy and Sell Stock (LC 121) — single transaction

**Problem.** Given `prices[]` where `prices[i]` = price on day `i`, find max profit from one buy + one sell (buy before sell). Return 0 if no profit possible.

**Example.** `[7,1,5,3,6,4]` → 5 (buy at 1, sell at 6).

**Naïve.** O(n²) — try every pair. Don't lead with this. Mention it, then dismiss.

**Optimal — O(n) time, O(1) space, single pass:**

```java
public int maxProfit(int[] prices) {
    if (prices == null || prices.length < 2) return 0;
    int minSoFar = prices[0];
    int maxProfit = 0;
    for (int i = 1; i < prices.length; i++) {
        // What if I sold today? Profit = today - lowest-seen so far.
        int profitIfSoldToday = prices[i] - minSoFar;
        if (profitIfSoldToday > maxProfit) maxProfit = profitIfSoldToday;
        // Update minSoFar AFTER computing profit — you can't sell before you bought.
        if (prices[i] < minSoFar) minSoFar = prices[i];
    }
    return maxProfit;
}
```

**Key insight to voice.** *"For each day, if I sell today, my max profit is today minus the lowest price I've seen so far. Track both in one pass."*

**Follow-ups.**
- *"Return the buy/sell days too?"* — track indices when you update:
  ```java
  int minIdx = 0, buyIdx = 0, sellIdx = 0;
  // ... when profitIfSoldToday > maxProfit: buyIdx = minIdx; sellIdx = i;
  // ... when prices[i] < minSoFar: minSoFar = prices[i]; minIdx = i;
  ```
- *"Edge cases?"* — empty array, one element, monotonic decreasing (profit = 0, not negative).
- *"What if prices could be negative?"* — same algorithm works; nothing special about sign.

---

### 2. Best Time to Buy and Sell Stock II (LC 122) — unlimited transactions

**Problem.** Same `prices[]`. You may buy/sell as many times as you want, but only hold at most 1 share. Return max total profit.

**Example.** `[7,1,5,3,6,4]` → 7 (buy at 1, sell at 5, buy at 3, sell at 6 → 4+3=7).

**Insight.** Sum every positive delta between consecutive days. Equivalently, buy at every local min, sell at every local max — but the sum-of-positive-deltas is the same total.

```java
public int maxProfitII(int[] prices) {
    if (prices == null || prices.length < 2) return 0;
    int total = 0;
    for (int i = 1; i < prices.length; i++) {
        int delta = prices[i] - prices[i - 1];
        if (delta > 0) total += delta;
    }
    return total;
}
```

**Voice the intuition.** *"On any day where tomorrow is higher, buying today and selling tomorrow captures that delta. Any longer up-trend equals the sum of its 1-day deltas, so summing all positive 1-day deltas gives the answer."*

**Watch for variants.** LC 123 (at most 2 transactions), LC 188 (at most k), LC 309 (with cooldown), LC 714 (with fee). If interviewer keeps going, they're heading toward DP. Say: *"For bounded k transactions, this becomes a 2D DP over (day, transactions-used, holding?)."*

---

## Tier 2 — Know the pattern, drill lightly

### 3. Two Sum (LC 1)

**Problem.** Given `nums[]` and target, return indices of two numbers that sum to target.

**Optimal — O(n) hash map:**
```java
public int[] twoSum(int[] nums, int target) {
    Map<Integer, Integer> seen = new HashMap<>();
    for (int i = 0; i < nums.length; i++) {
        int complement = target - nums[i];
        if (seen.containsKey(complement))
            return new int[]{seen.get(complement), i};
        seen.put(nums[i], i);
    }
    return new int[]{-1, -1};
}
```

**Voice.** *"Instead of nested loop, remember every number we've seen and its index. For each new number, ask: have I seen its complement?"*

---

### 4. Sliding Window — Longest Substring Without Repeating Characters (LC 3)

**Problem.** Given a string, return the length of the longest substring with no repeated characters.

**Optimal — O(n) sliding window with hash set:**
```java
public int lengthOfLongestSubstring(String s) {
    Set<Character> window = new HashSet<>();
    int left = 0, best = 0;
    for (int right = 0; right < s.length(); right++) {
        char c = s.charAt(right);
        while (window.contains(c)) {
            window.remove(s.charAt(left));
            left++;
        }
        window.add(c);
        best = Math.max(best, right - left + 1);
    }
    return best;
}
```

**Voice.** *"Two-pointer window. Expand right until a duplicate; then contract left until the duplicate is gone. Track the max window size."*

---

### 5. LRU Cache (LC 146) — LinkedHashMap trick

**Problem.** Design a fixed-capacity cache with O(1) `get` and `put`, evicting the least-recently-used entry when full.

**Java shortcut.** Override `LinkedHashMap`'s `removeEldestEntry`.

```java
class LRUCache extends LinkedHashMap<Integer, Integer> {
    private final int capacity;
    public LRUCache(int capacity) {
        // accessOrder = true → order by access, not insertion
        super(capacity, 0.75f, true);
        this.capacity = capacity;
    }
    public int get(int key) {
        Integer v = super.get(key);
        return v == null ? -1 : v;
    }
    public void put(int key, int value) { super.put(key, value); }
    @Override
    protected boolean removeEldestEntry(Map.Entry<Integer, Integer> eldest) {
        return size() > capacity;
    }
}
```

**Karat may reject the shortcut.** They may want you to implement it yourself with a `HashMap` + doubly-linked list. Have the pattern ready:
- `Map<Key, Node>` for O(1) key lookup.
- Doubly-linked list of `Node(key, value, prev, next)` for O(1) reordering.
- Sentinels head + tail. `get(k)` → look up node, splice to head. `put(k, v)` → new node at head, evict tail if over capacity.

---

### 6. Valid Parentheses (LC 20) — stack pattern

**Problem.** Given a string of `()[]{}` etc., return true iff every open bracket is matched.

```java
public boolean isValid(String s) {
    Deque<Character> stack = new ArrayDeque<>();
    for (char c : s.toCharArray()) {
        switch (c) {
            case '(': stack.push(')'); break;
            case '[': stack.push(']'); break;
            case '{': stack.push('}'); break;
            default:
                if (stack.isEmpty() || stack.pop() != c) return false;
        }
    }
    return stack.isEmpty();
}
```

**Trick.** Push the *expected closer* when you see an opener. Then just compare next non-opener to top of stack.

---

## Tier 3 — Skim only

### 7. Merge Two Sorted Lists (LC 21) / Merge Sorted Array (LC 88)

Two-pointer merge. `while (i < a.length && j < b.length)` compare, append smaller, advance. Then append remainder. If merging in-place (LC 88), fill from the back to avoid overwriting.

### 8. Climbing Stairs (LC 70)

`f(n) = f(n-1) + f(n-2)`. Fibonacci. Iterative O(n) time, O(1) space:
```java
public int climbStairs(int n) {
    if (n <= 2) return n;
    int a = 1, b = 2;
    for (int i = 3; i <= n; i++) { int c = a + b; a = b; b = c; }
    return b;
}
```

---

## Citi-flavored variants worth being ready for

Financial services companies often twist standard problems with domain context. Recognise the pattern under the domain paint:

| Domain framing | Underlying pattern |
|---------------|--------------------|
| "Max daily P&L from a series of trades" | Kadane's algorithm (max subarray sum) |
| "Find the moving average of trade volumes over window k" | Sliding window sum |
| "Find the largest drawdown in a stock price series" | Max diff `prices[i] - prices[j]` where `i > j`. Track running max, drawdown = running_max - current_price. |
| "Given trade timestamps, count concurrent trades at any time" | Sweep-line / event counter (Meeting Rooms II pattern) |
| "Order book — match a market order against limit orders" | Priority queue (max-heap for bids, min-heap for asks) |
| "Return the top-k trades by volume" | Min-heap of size k |

**Kadane's algorithm** (max subarray sum, since I mentioned it):
```java
public int maxSubArray(int[] nums) {
    int best = nums[0], current = nums[0];
    for (int i = 1; i < nums.length; i++) {
        current = Math.max(nums[i], current + nums[i]);
        best = Math.max(best, current);
    }
    return best;
}
```

**Voice.** *"For each element, decide: extend the previous subarray, or start fresh here."*

---

## §Cheat Sheet — Rapid-fire

1. **Best Time Buy-Sell (I)?** O(n) single pass. Track `minSoFar`. Profit if sold today = today - minSoFar. Track max.
2. **Best Time Buy-Sell (II)?** Sum every positive `prices[i] - prices[i-1]`.
3. **Two Sum?** Hash map of `value → index`. For each num, ask: have I seen `target - num`?
4. **Longest substring no repeat?** Sliding window with set. Expand right, shrink left until unique.
5. **LRU cache?** `LinkedHashMap` with `accessOrder=true` + override `removeEldestEntry`. Or `HashMap` + doubly-linked list.
6. **Valid parens?** Stack. Push expected closer on open. Pop and compare on close.
7. **Merge sorted?** Two pointers, append smaller. In-place: fill from the back.
8. **Kadane / max subarray?** `current = max(num, current+num); best = max(best, current)`.
9. **Max drawdown?** Track running max as you go; drawdown = running_max - current_price. Track max drawdown.

---

## What to do if you're TRULY stumped

If the interviewer poses something outside these patterns:

1. **Restate the problem in your own words.** Buys thinking time. Confirms understanding.
2. **State the naïve solution first.** O(n²) or brute force. Almost every optimization builds off knowing what "obvious" looks like.
3. **Ask about constraints.** "Is n up to 10^3 or 10^7?" — hints at target complexity.
4. **Draw the input.** Small example on paper (mentally). Trace what "correct" looks like.
5. **Pattern-match aloud.** *"This feels like sliding window because we're asked about contiguous subsequences."* Even if wrong, thinking out loud is graded.

Never sit silent. Even *"let me think about the invariant here"* buys 20 seconds.

---

[← 03 Phase 3 Multi-part](./03_phase3_multipart.md) · [Start over: 00 Strategy](./00_STRATEGY.md)
