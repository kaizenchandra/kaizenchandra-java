# LeetCode 309 — Best Time to Buy and Sell Stock with Cooldown

## 1. Problem Statement

Given a daily share price, maximize profit over any number of nonoverlapping single-share trades. You can hold at most one share and must wait one full day after selling before buying again. Return the greatest realized profit, allowing no trades. The price list stays unchanged.

### Problem Information

| Attribute | Details |
| --- | --- |
| LeetCode Number | 309 |
| Difficulty | Medium |
| Primary Pattern | Dynamic Programming |
| Supporting Patterns | State machine, rolling variables |
| Data Structures | Three profit states |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/best-time-to-buy-and-sell-stock-with-cooldown/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| [1,2,3,0,2] | 3 | Buy at 1, sell at 2, rest on the next day, then buy at 0 and sell at 2. |
| [1] | 0 | A single day cannot produce a positive completed trade. |

### Constraints

- 1 ≤ prices.length ≤ 5000 and 0 ≤ prices[i] ≤ 1000.
- All possible realized profits and held cash balances fit int.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

Cash balance alone is insufficient because a just-completed sale temporarily prevents buying. Track separate states for holding, selling today, and not holding without a sale today.

### 2.2 Pattern Recognition

The cooldown is a finite action constraint based on yesterday's terminal action. A small state machine retains all relevant history.

### 2.3 Optimal Strategy

At each day compute nextHold=max(hold,rest−price), nextSold=hold+price, nextRest=max(rest,sold) using old states. Initialize from day zero and return the larger of the final nonholding states.

### 2.4 Why This Approach?

The states encode every permitted action and the old-state transitions prevent buying on the day immediately after selling. Previous days need no storage.

## 3. Interview Explanation

I would use three states for the best cash balance at the end of a day. Hold means I own a share. Sold means I sold today, so I cannot buy tomorrow. Rest means I end the day without a share and did not sell today. Tomorrow's holding state can come from keeping today's share or buying from today's rest state. Tomorrow's sale can only come from holding today. Tomorrow's rest state can come from staying idle or waiting through the cooldown after a sale. I compute all three from the previous day before replacing any values. The answer cannot rely on an unsold share, so I take the better final sold or rest state. The scan is linear with constant extra space.

## 4. Step-by-Step Algorithm

1. For day zero, set hold to minus the first price, rest to zero, and sold to an unreachable sentinel.
2. For each remaining day, compute the three new states using the previous values.
3. Update hold by keeping the share or buying from rest. Update sold by selling from hold. Update rest by waiting from rest or sold.
4. Return the maximum of sold and rest at the end.

## 5. Optimal Java Solution

```java
class Solution {
    public int maxProfit(int[] prices) {
        int hold = -prices[0];
        int sold = Integer.MIN_VALUE;
        int rest = 0;
        for (int day = 1; day < prices.length; day++) {
            int price = prices[day];
            int nextHold = Math.max(hold, rest - price);
            int nextSold = hold + price;
            int nextRest = Math.max(rest, sold);
            hold = nextHold;
            sold = nextSold;
            rest = nextRest;
        }
        return Math.max(sold, rest);
    }
}
```

### Code Explanation

The sold sentinel is only read in a maximum and never added to a price. Temporary values ensure each transition uses the previous day's state.

## 6. Detailed Dry Run

### 6.1 Input

prices = [1,2,3,0,2].

### 6.2 Initial State

After day zero, hold=−1, sold is unreachable, and rest=0.

```mermaid
flowchart LR
    R["Rest yesterday"] -->|buy| H["Hold today"]
    H0["Hold yesterday"] -->|keep| H
    H0 -->|sell| S["Sold today"]
    R -->|idle| R1["Rest today"]
    S0["Sold yesterday"] -->|cooldown| R1
```

### 6.3 Execution Trace

| Day and price | hold after | sold after | rest after |
| --- | --- | --- | --- |
| 1 and 2 | −1 | 1 | 0 |
| 2 and 3 | −1 | 2 | 1 |
| 3 and 0 | 1 | −1 | 2 |
| 4 and 2 | 1 | 3 | 2 |

### 6.4 Final State and Output

Return max(3,2)=3. The profitable second buy derives from the rest state after the earlier sale.

## 7. Correctness Reasoning

Day-zero states correctly represent buying once, doing nothing, or the impossible sale. In any legal sequence, the final action today is to hold, sell, or rest. Holding may only continue from holding or follow a buy when yesterday had no sale and no share. Selling requires holding yesterday. Resting carries a prior no-share state and consumes the cooldown if yesterday was a sale. The transitions enumerate exactly these legal predecessors and maximize over them, so induction proves the optimal cash balance for each state. Only sold and rest represent completed, nonholding outcomes.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| One day | [1] | 0 | The sold state is unreachable. |
| No profitable rise | [5,4,3] | 0 | Rest throughout. |
| Cooldown tradeoff | [1,2,3,0,2] | 3 | Selling early can enable a later trade. |
| Zero then rise | [0,2] | 2 | Buying at zero is valid. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Look for repeated trades with a constraint on actions following a sale.

### 9.2 Problem-Solving Mental Model

Define states by what was owned and what the last action permits tomorrow.

### 9.3 Key Insight to Remember

A sale becomes eligible buying cash only after a full rest day.

### 9.4 Common Mistakes and Pitfalls

Do not buy from yesterday's sold state, do not update in place before using the old values, and do not return hold.

### 9.5 Interviewer Expectations

Derive each predecessor relation and explain the one-day cooldown from the transitions.

### 9.6 Pattern Transfer

Finite-state price DPs can incorporate fees or longer cooldowns by changing the state transitions and retained waiting states.

### 9.7 Memory Hook

Hold, sell, or rest, and buy only from rest.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**Θ(n).** Process each day's price once with a fixed number of transitions.

### 10.2 Space Complexity

**O(1) auxiliary.** Keep only the previous holding, selling, and resting values. **O(1) output.** Return the maximum realized profit.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
| --- | --- | --- |
| Time Complexity | Θ(n) | Process each day's price once with a fixed number of transitions. |
| Auxiliary Space | O(1) | Keep only the previous holding, selling, and resting values. |
| Output Space | O(1) | Return the maximum realized profit. |

## 11. Quick Revision Notes

- Pattern: three-state rolling DP.
- A sold state transitions through rest before funding a buy.
- Return the best completed no-share state.
- Θ(n) time, O(1) auxiliary space.
- Hold, sell, or rest, and buy only from rest.

## 12. References

- [LeetCode 309 — Best Time to Buy and Sell Stock with Cooldown](https://leetcode.com/problems/best-time-to-buy-and-sell-stock-with-cooldown/description/)
