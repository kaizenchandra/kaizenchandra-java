# LeetCode 122 — Best Time to Buy and Sell Stock II

## 1. Problem Statement

Given one stock price per day, return the maximum total profit from as many transactions as needed. At any time hold at most one share. You may sell and buy again on the same day, and you may stay out of the market entirely. The input is preserved.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 122 |
| Difficulty | Medium |
| Primary Pattern | Greedy Algorithms |
| Supporting Patterns | Telescoping profit; adjacent differences |
| Data Structures | Price array and scalar profit |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/best-time-to-buy-and-sell-stock-ii/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `[7,1,5,3,6,4]` | `7` | Gain 4 from 1 to 5 and 3 from 3 to 6. |
| `[7,6,4,3,1]` | `0` | Every potential holding interval loses money. |

### Constraints

- `1 <= prices.length <= 30,000`, and `0 <= prices[i] <= 10,000`.
- The sum of positive daily changes fits int even under the loose bound `(n−1) * 10,000`.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

The profit between any buy day and sell day telescopes into adjacent price changes. With no cooldown or fees and unlimited trades, every positive daily change can be captured and every negative one avoided.

### 2.2 Pattern Recognition

Unlimited transactions with only a one-share constraint permit independent participation in each daily price movement.

### 2.3 Optimal Strategy

Sum all positive differences between adjacent days. Holding across an upward run realizes exactly that run's sum, while skipping downward movements incurs no loss.

### 2.4 Why This Approach?

One pass builds a tight upper bound by choosing only gains. Consecutive gains are compatible as a single holding interval.

## 3. Interview Explanation

I'll look at the gain from holding the stock between two consecutive days. Any trade across several days is exactly the sum of the daily changes inside that holding interval. Since I can't own two shares at the same time, I can count each daily change at most once. That means the sum of all positive changes is an upper bound on total profit. I can also reach that bound by buying before each increasing run and selling at its end, then staying out through decreases. Consecutive gains don't require simultaneous holdings; they can be one trade. The algorithm just sums the positive adjacent differences, so it takes linear time and constant space.

## 4. Step-by-Step Algorithm

1. Initialize profit to zero.
2. For each day after the first, compute its price minus the previous day's price.
3. Add the change only if it is positive.
4. Return the accumulated profit across the full array.

## 5. Optimal Java Solution

```java
class Solution {
    public int maxProfit(int[] prices) {
        int profit = 0;
        for (int day = 1; day < prices.length; day++) {
            profit += Math.max(0, prices[day] - prices[day - 1]);
        }
        return profit;
    }
}
```

### Code Explanation

Taking `max(change,0)` includes an interval exactly when it contributes positively. The first day is only used as the preceding price for the first comparison.

## 6. Detailed Dry Run

### 6.1 Input

`prices = [7,1,5,3,6,4]`.

### 6.2 Initial State

Profit zero before day 1.

### 6.3 Execution Trace

| Day pair | Change | Contribution | Total |
| --- | --- | --- | --- |
| 0 to 1 | -6 | 0 | 0 |
| 1 to 2 | 4 | 4 | 4 |
| 2 to 3 | -2 | 0 | 4 |
| 3 to 4 | 3 | 3 | 7 |
| 4 to 5 | -2 | 0 | 7 |

### 6.4 Final State and Output

Return 7, realized by buying at 1 and selling at 5, then buying at 3 and selling at 6.

## 7. Correctness Reasoning

For any legal trading strategy, its profit is the sum of the daily changes during its holdings. Each day-to-day interval is held at most once, and including a nonpositive change cannot improve this sum. Therefore no strategy beats the sum of all positive changes. Every maximal consecutive sequence of positive changes can be realized by one trade from its left endpoint to its right endpoint. These intervals can be realized independently, so the upper bound is attained.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Single day | `[9]` | `0` | No price movement. |
| Ascending | `[1,2,3,4]` | `3` | One continuous hold captures all increments. |
| Plateau | `[2,2,4,4,1]` | `2` | Flats add zero. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

There is no fee, cooldown, or transaction cap, so each positive day-to-day price change can be taken.

### 9.2 Problem-Solving Mental Model

Decompose total profit into daily contributions and prove the independent upper bound is attainable.

### 9.3 Key Insight to Remember

One uninterrupted rising trade is equivalent in profit to summing its adjacent increases.

### 9.4 Common Mistakes and Pitfalls

Counting every positive difference from one global minimum double-counts a holding interval. Reusing this rule for a capped or fee-based variant ignores interactions between trades.

### 9.5 Interviewer Expectations

Provide an upper bound for any strategy and a legal strategy that reaches it.

### 9.6 Pattern Transfer

LeetCode 121 — Best Time to Buy and Sell Stock has only one trade, which prevents independently taking all rising intervals.

### 9.7 Memory Hook

Capture every upward daily change.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**Θ(n) worst case.** Each adjacent pair of n days is examined once.

### 10.2 Space Complexity

**O(1) auxiliary.** Only an accumulated profit and loop state are needed. **O(1) output.** Return a profit.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | Θ(n) worst case | Each adjacent pair of n days is examined once. |
| Auxiliary Space | O(1) | Only an accumulated profit and loop state are needed. |
| Output Space | O(1) | Return a profit. |

## 11. Quick Revision Notes

- Pattern and state — positive adjacent differences.
- Invariant — profit equals the best obtainable sum over processed daily intervals.
- Boundary — flat and declining prices contribute zero.
- Pitfall — this argument depends on unlimited trades without fees.
- Time Θ(n) worst case. Auxiliary space O(1).
- Capture every upward daily change.

## 12. References

- [LeetCode 122 — Best Time to Buy and Sell Stock II](https://leetcode.com/problems/best-time-to-buy-and-sell-stock-ii/description/)
