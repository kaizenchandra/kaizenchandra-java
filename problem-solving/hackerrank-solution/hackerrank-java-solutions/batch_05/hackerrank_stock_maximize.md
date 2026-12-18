# Problem 102: Stock Maximize

## 1. Problem overview

| Attribute | Details |
|---|---|
| Problem number | 102 |
| Platform | HackerRank |
| Problem title | Stock Maximize |
| Difficulty | Medium |
| Category | Greedy |
| Primary pattern | Suffix maximum |
| Secondary patterns | Independent transaction contributions |
| Data structures | Reverse ListIterator, long accumulator |
| Programming language | Java |
| Java compatibility | Java 17 target, tested on Java 8, 17 and 21 |
| Optimal time complexity | O(n) |
| Auxiliary space complexity | O(1) |
| Problem URL | [Official challenge](https://www.hackerrank.com/challenges/stockmax/problem) |
| Verification status | Verified |

## 2. Problem statement

Given closing prices, every day you may buy one share, sell any number already held, or do nothing. Cash is unconstrained. Return the maximum profit achievable by the end.

## 3. Constraints

There are 1–10 cases, 1–50,000 days per case and prices of 1–100,000. Repeated gains can exceed the signed int range, so the total uses long.

## 4. Input and output format

### Input format

Read t, then a line with n and a line of n prices for each case.

### Output format

Return the maximum profit as long. The driver writes one profit per case.

### Function signature

```java
public static long stockmax(List<Integer> prices)
```

### Sample input

Official sample.

```text
3
3
5 3 2
3
1 2 100
4
1 3 1 2
```

### Sample output

```text
0
197
3
```

### Sample explanation

A declining market yields 0. Buying at 1 and 2 and selling at 100 yields 197. Buying at the two days priced 1 and selling at 3 and 2 respectively yields 3.

## 5. Interview explanation

I treat each possible buy day as a separate decision. The best price that day’s share could sell for is the highest price to its right. If the spread is positive, I take it. There is no limit on how many shares I can sell at once, so these choices don’t compete for a future sale. Scanning backward gives me the best future sale price without searching the rest of the list again. I include the current price in the running maximum, which naturally contributes zero at a peak. A positive-profit buy cannot occur on a day chosen as a later sale, since a chosen sale already has no higher price after it. I accumulate the result in a long. For example, a late dip after the day’s highest price may still be worth buying if a smaller peak follows it.

## 6. Algorithmic intuition and pattern recognition

Unlimited sales and one opportunity to buy per day let each opportunity contribute independently. Future best prices form a suffix maximum, so the required summary has one integer of state.

## 7. Approach 1 — Brute-force solution

### Intuition

For each day, search its suffix for the best possible sale.

### Algorithm

1. Visit each day as a potential buy.
2. Scan every later price and retain the maximum.
3. Add only positive gains.

### Pseudocode

```text
for i in days:
    best = prices[i]
    for j after i: best = max(best, prices[j])
    profit += best - prices[i]
```

### Complexity

Time O(n²). Auxiliary space O(1).

### Limitations

The same high late prices are rediscovered repeatedly.

## 8. Approach 2 — Improved solution

Precompute an array of suffix maxima, then walk prices forward to add the daily spreads.

Time O(n). Auxiliary space O(n). This allows random queries for persisted suffix maxima but the forward profit pass is unnecessary.

## 9. Approach 3 — Optimal solution

### 9.1 Core insight

A suffix maximum can be updated and consumed in the same right-to-left pass.

### 9.2 Algorithm

1. Initialize futureMaximum and profit to zero.
2. For each day in reverse, incorporate today’s price in futureMaximum.
3. Add futureMaximum minus the current price to profit.
4. Return profit.

### 9.3 Data structure selection

A reverse iterator gives a linear pass even for a linked List. The long accumulator holds many int-sized daily gains.

### 9.4 Pseudocode

```text
peak = 0
profit = 0
for price in reverse prices:
    peak = max(peak, price)
    profit += peak - price
return profit
```

### 9.5 Algorithm visualization

Section 12 traces the updated best selling price and spread at each day.

## 10. Optimal Java code solution

Replace the supplied `Result` class with the class below. Put its imports with the starter imports and retain the supplied driver.

```java
import java.util.*;

class Result {
    public static long stockmax(List<Integer> prices) {
        long profit = 0;
        int futureMaximum = 0;
        ListIterator<Integer> days = prices.listIterator(prices.size());
        while (days.hasPrevious()) {
            int price = days.previous();
            futureMaximum = Math.max(futureMaximum, price);
            profit += futureMaximum - price;
        }
        return profit;
    }
}
```

## 11. Code walkthrough

- prices.listIterator at size starts after the last element.
- The current price can set a new peak, so its contribution is zero.
- The subtraction fits int at the published prices, and the running addition uses long.

## 12. Detailed dry run

### Input

```text
1
6
2 5 1 3 4 2
```

### Initial state

The reverse cursor starts after day 6, with peak 0 and total 0.

### Step-by-step execution

| Step | Current element/state | Operation | Updated state | Result |
|---:|---|---|---|---|
| 1 | Day 6, 2 | Raise peak | Peak 2, gain 0 | 0 |
| 2 | Day 5, 4 | Raise peak | Peak 4, gain 0 | 0 |
| 3 | Day 4, 3 | Add spread | Peak 4, gain 1 | 1 |
| 4 | Day 3, 1 | Add spread | Peak 4, gain 3 | 4 |
| 5 | Day 2, 5 | Raise peak | Peak 5, gain 0 | 4 |
| 6 | Day 1, 2 | Add spread | Peak 5, gain 3 | 7 |

### Final output

```text
7
```

## 13. Proof of correctness

After each backward iteration the maintained peak is the maximum of the processed suffix. A purchase at that day can never earn more than its nonnegative spread to that peak. A day with a strictly positive spread has a later maximizing sale day. Such sale days have zero own spread, so they need only sell. All chosen sales can be completed jointly because each can sell any number of shares and all purchases precede their sales. Thus the sum attains the day-wise upper bound.

## 14. Time and space complexity analysis

### Time complexity

For n prices, the reverse scan reads each once and performs constant work, so time is O(n).

### Space complexity

The iterator and accumulators take O(1) auxiliary space. Input storage and the scalar output are separate.

### Approach comparison

| Approach | Time | Auxiliary space | Trade-off |
|---|---|---|---|
| Baseline | O(n²) | O(1) | Easy decomposition by purchase day |
| Suffix array | O(n) | O(n) | Keeps every future maximum |
| Recommended | O(n) | O(1) | Reads every day once |

## 15. Edge cases and boundary conditions

- One day or flat prices produce zero.
- Several rises separated by drops need different selling peaks.
- Using int for the total would overflow a long ascending opportunity.

## 16. Test cases and expected results

The fixtures below ran locally on all three Java runtimes. Input and output cells preserve line order.

| Test case | Input | Expected output | Purpose | Verification |
|---|---|---|---|---|
| TC01 | 3<br>3<br>5 3 2<br>3<br>1 2 100<br>4<br>1 3 1 2 | 0<br>197<br>3 | Official sample | TESTED |
| TC02 | 1<br>1<br>7 | 0 | One day | TESTED |
| TC03 | 1<br>4<br>2 5 5 5 | 3 | Tied plateau | TESTED |
| TC04 | 1<br>5<br>3 8 1 4 1 | 8 | Separate peaks | TESTED |
| TC05 | 1<br>3<br>7 7 7 | 0 | Flat market | TESTED |
| TC06 | 1<br>6<br>2 5 1 3 4 2 | 7 | Detailed dry run | TESTED |
| TC07 | Maximum days and profit above int (generated) | 4999850001 | Maximum days and profit above int | TESTED |

## 17. Common mistakes and interview pitfalls

- Adding only differences between consecutive days models a different trading constraint.
- Selling at the global peak can fail for buys occurring after it. Use the maximum of each buy day’s future.
- Always storing the final answer in int loses valid profits.

## 18. Interview follow-up questions and answers

- **Could you output a valid schedule?** Track each maximizing day and record every profitable buy against that sale index.
- **What changes with a fixed sale fee per share?** Subtract the fee from each spread and buy only when it remains positive.
- **What if you can hold only one share?** Purchase choices compete across days. Use held and unheld DP states.

## 19. Key takeaways and revision notes

Unlimited same-day sales make daily opportunities independent. Read backward whenever each decision needs a future maximum.

- Time O(n).
- Auxiliary space O(1).

## 20. References and validation status

- Official specification and Java starter. [HackerRank — Stock Maximize](https://www.hackerrank.com/challenges/stockmax/problem)
- **VERIFIED**. The public statement and Java submission contract agree for the implemented behavior.
- **COMPILED**. JDK 17 compiled the code in Java 8 and Java 17 release modes.
- **TESTED**. 1 official sample fixture(s), 4 additional fixture(s), the dry run and 1 stress or numeric-width fixture(s) passed on each of Java 8, 17 and 21.
- **DIFFERENTIAL_TESTED**. 100 generated comparisons passed on each JVM with seed 1729. The reference used exhaustive buy, sell and hold recursion over day and inventory.
- HackerRank acceptance **UNVERIFIED**. No platform submission was made.
