# LeetCode 121 — Best Time to Buy and Sell Stock

## 1. Problem Statement

An integer array gives the price of one share on each day. Choose at most one trade, buying on one day and selling on a later day. Return the maximum achievable profit, with zero for choosing to stay out of the market. The solution leaves the prices unchanged.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 121 |
| Difficulty | Easy |
| Primary Pattern | Greedy Algorithms |
| Supporting Patterns | Prefix minimum |
| Data Structures | Integer array and scalar state |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/best-time-to-buy-and-sell-stock/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `[7,1,5,3,6,4]` | `5` | Buy at 1 and sell at 6. |
| `[7,6,4,3,1]` | `0` | Every later selling price is lower than the buy price. |

### Constraints

- `1 <= prices.length <= 100,000`, so a day-pair scan is too costly.
- `0 <= prices[i] <= 10,000`, so all differences fit in `int`.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

For a fixed selling day, every legal buy day is earlier. Subtracting the cheapest earlier price gives the highest profit for that sell, so the other earlier prices need no separate consideration.

### 2.2 Pattern Recognition

The words “buy before you sell” impose an index order, and “one transaction” gives one running statistic for the buy. Recognize a prefix minimum when a current score subtracts a single earlier value.

### 2.3 Optimal Strategy

Start the minimum with day zero. Treat each subsequent day as a candidate sale, update the best profit using the earlier minimum, then let today's price compete to become the minimum for future sales.

### 2.4 Why This Approach?

Each earlier day is represented by one scalar that is sufficient for every future sale. Any unread price could change the maximum on an appropriate input, providing a linear worst-case inspection lower bound.

## 3. Interview Explanation

I'll think of each day after the first as a potential day to sell. The best purchase for that sale is the cheapest price seen strictly before it. I can maintain that as I scan, so I never need to look back through all the days. On each day I compute its candidate profit and compare it with the best I've seen. Then I update the cheapest price, since today can be a buy day for future candidates. If prices only fall, the initial zero stays the best and represents no trade. Since every legal sell day gets evaluated with its best purchase, the largest candidate is the answer. I process the price array once and store two numbers, for linear time and constant auxiliary space.

## 4. Step-by-Step Algorithm

1. Set `lowestPrice` to the first price and `bestProfit` to zero.
2. From index 1 onward, compare today's price minus `lowestPrice` with `bestProfit` and keep the larger result.
3. Compare today's price with `lowestPrice` and keep the smaller price for future days.
4. Return `bestProfit` after the last day.

## 5. Optimal Java Solution

```java
class Solution {
    public int maxProfit(int[] prices) {
        int lowestPrice = prices[0];
        int bestProfit = 0;

        for (int day = 1; day < prices.length; day++) {
            bestProfit = Math.max(bestProfit, prices[day] - lowestPrice);
            lowestPrice = Math.min(lowestPrice, prices[day]);
        }
        return bestProfit;
    }
}
```

### Code Explanation

The difference uses the old `lowestPrice`, preserving strict buy-before-sell order. Starting `bestProfit` at zero absorbs non-profitable trades and handles a one-day input when the loop never runs.

## 6. Detailed Dry Run

### 6.1 Input

`prices = [7,1,5,3,6,4]`.

### 6.2 Initial State

`lowestPrice = 7`, `bestProfit = 0`.

### 6.3 Execution Trace

| Day index | Price | Earlier minimum | Candidate | New minimum | Best |
| --- | --- | --- | --- | --- | --- |
| 1 | 1 | 7 | -6 | 1 | 0 |
| 2 | 5 | 1 | 4 | 1 | 4 |
| 3 | 3 | 1 | 2 | 1 | 4 |
| 4 | 6 | 1 | 5 | 1 | 5 |
| 5 | 4 | 1 | 3 | 1 | 5 |

### 6.4 Final State and Output

The best profit is 5 from buying at index 1 and selling at index 4.

## 7. Correctness Reasoning

Before day `i`, the minimum is taken over days `0..i-1` and the best includes zero and all trades ending before `i`. Day 0 initializes both statements. The candidate on day `i` is optimal among trades ending that day by the minimum property. The two updates extend both statements through day `i`. After the scan every possible selling day has been covered.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Single day | `[4]` | `0` | No legal sale day. |
| Descending | `[9,6,1]` | `0` | The global minimum arrives last. |
| Price bounds | `[0,10000]` | `10000` | Checks the largest possible profit. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

An ordered sequence and a one-shot profit objective usually mean the best earlier purchase can be summarized.

### 9.2 Problem-Solving Mental Model

Fix the right endpoint first. Derive which single statistic of the earlier prefix makes the objective largest.

### 9.3 Key Insight to Remember

Every sell price needs only the cheapest price strictly to its left.

### 9.4 Common Mistakes and Pitfalls

Subtracting the global minimum from the global maximum can buy after selling. Returning a negative trade ignores the zero-profit option.

### 9.5 Interviewer Expectations

Explain why throwing away all but the prefix minimum preserves the optimal decision for each sale.

### 9.6 Pattern Transfer

LeetCode 53 — Maximum Subarray also optimizes over right endpoints using a sufficient running state. There the state summarizes the best contiguous sum ending at the current index.

### 9.7 Memory Hook

Sell against the cheapest day so far.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(n) worst case.** The algorithm reads each of the n daily prices once.

### 10.2 Space Complexity

**O(1) auxiliary.** The prefix minimum, best profit and loop variables occupy constant storage. **O(1) output.** The profit is one integer.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(n) worst case | The algorithm reads each of the n daily prices once. |
| Auxiliary Space | O(1) | The prefix minimum, best profit and loop variables occupy constant storage. |
| Output Space | O(1) | The profit is one integer. |

## 11. Quick Revision Notes

- Pattern and state — prefix minimum plus best completed profit.
- Invariant — the buy price predates the candidate sale.
- Boundary — one day or falling prices return zero.
- Pitfall — independent global extrema can occur in the wrong order.
- Time O(n) worst case. Auxiliary space O(1).
- Sell against the cheapest day so far.

## 12. References

- [LeetCode 121 — Best Time to Buy and Sell Stock](https://leetcode.com/problems/best-time-to-buy-and-sell-stock/description/)
