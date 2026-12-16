# LeetCode 123 — Best Time to Buy and Sell Stock III

## 1. Problem Statement

Given a daily price series, find the maximum profit from at most two buy-then-sell transactions. At most one share can be held at a time and a first purchase must be sold before another purchase. Return zero if doing nothing is best. Preserve the prices.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 123 |
| Difficulty | Hard |
| Primary Pattern | Dynamic Programming |
| Supporting Patterns | Stock state machine, rolling state |
| Data Structures | Four scalar states |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/best-time-to-buy-and-sell-stock-iii/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `[3,3,5,0,0,3,1,4]` | `6` | Buy at zero and sell at three, then buy at one and sell at four. |
| `[7,6,4,3,1]` | `0` | Prices only fall. |

### Constraints

- `1 ≤ prices.length ≤ 100,000` and `0 ≤ prices[i] ≤ 100,000`.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

The useful history is the best profit with or without a share under one- and two-transaction budgets. Today's action extends one of these states or leaves it unchanged.

### 2.2 Pattern Recognition

An “at most two” sequential action limit is small enough for fixed dynamic-programming states, avoiding all split-day comparisons.

### 2.3 Optimal Strategy

Maintain hold1, cash1, hold2, cash2. A hold state allows at most one fewer completed sale than its budget, while cash allows up to that budget. Update from cash2 back to hold1 so every action reads only yesterday's state.

### 2.4 Why This Approach?

The fixed four-state update considers every feasible transaction sequence in a single pass and avoids storing all days.

## 3. Interview Explanation

I would keep four best-profit states. The first pair is holding or not holding with at most one transaction available, and the second pair gives the same choices with a budget of two. On each day I can keep a state unchanged or make one action. Selling adds today's price to the previous holding state. Buying for the second budget subtracts today's price from the earlier one-transaction cash state. The first buy just subtracts the price from zero. I update the four values in reverse dependency order, so a transition cannot consume another state that was created on the same day. At the end I want cash under the two-transaction budget. The scan takes O(n) time and O(1) extra space.

## 4. Step-by-Step Algorithm

1. After day zero initialize both holding states to negative first price and both cash states to zero.
2. For each later price, update cash2 from its old value or yesterday's hold2 plus price.
3. Update hold2 from its old value or yesterday's cash1 minus price.
4. Update cash1 from its old value or yesterday's hold1 plus price, then update hold1.
5. Return cash2.

## 5. Optimal Java Solution

```java
class Solution {
    public int maxProfit(int[] prices) {
        int hold1 = -prices[0];
        int hold2 = -prices[0];
        int cash1 = 0;
        int cash2 = 0;
        for (int i = 1; i < prices.length; i++) {
            int price = prices[i];
            cash2 = Math.max(cash2, hold2 + price);
            hold2 = Math.max(hold2, cash1 - price);
            cash1 = Math.max(cash1, hold1 + price);
            hold1 = Math.max(hold1, -price);
        }
        return cash2;
    }
}
```

### Code Explanation

Holding with the second budget includes the state of holding a first purchase, since up to one earlier sale is allowed. This makes both initial holds valid. Profits are bounded by twice the maximum price.

## 6. Detailed Dry Run

### 6.1 Input

`prices=[3,3,5,0,0,3,1,4]`.

### 6.2 Initial State

After day 0 at price 3, the state `(hold1,cash1,hold2,cash2)` is `(-3,0,-3,0)`.

```mermaid
flowchart LR
    Z["No share, no sale"] -->|"Buy"| H1["Hold with one-sale budget"]
    H1 -->|"Sell"| C1["Cash with one-sale budget"]
    C1 -->|"Buy"| H2["Hold with two-sale budget"]
    H2 -->|"Sell"| C2["Cash with two-sale budget"]
```

### 6.3 Execution Trace

| Day | Price | hold1 | cash1 | hold2 | cash2 |
| --- | --- | --- | --- | --- | --- |
| 1 | 3 | −3 | 0 | −3 | 0 |
| 2 | 5 | −3 | 2 | −3 | 2 |
| 3 | 0 | 0 | 2 | 2 | 2 |
| 4 | 0 | 0 | 2 | 2 | 2 |
| 5 | 3 | 0 | 3 | 2 | 5 |
| 6 | 1 | 0 | 3 | 2 | 5 |
| 7 | 4 | 0 | 4 | 2 | 6 |

### 6.4 Final State and Output

Return 6. The schedule buy at 0, sell at 3, buy at 1, sell at 4 attains it.

## 7. Correctness Reasoning

For each budget, a cash state either keeps its previous no-share plan or sells the share held under that budget yesterday. A hold state either keeps its share or buys it after a plan with one fewer allowed completed sale. These cover all legal final-day actions. The first-day initialization accounts for buying and doing nothing, and reverse updates preserve previous-day inputs. Induction makes cash2 the best final no-share profit with at most two sales.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| One price | `[5]` | `0` | Cannot complete a sale. |
| Decreasing | `[7,6,4,3,1]` | `0` | No transaction. |
| Increasing | `[0,1,2,3]` | `3` | Use at most, not exactly, two. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

A small sell limit and a one-share condition define a compact sequence DP.

### 9.2 Problem-Solving Mental Model

Make each state answer whether a share is held and how many sales its budget allows.

### 9.3 Key Insight to Remember

The second buy depends on first-budget cash, not first-budget holding profit.

### 9.4 Common Mistakes and Pitfalls

Keep previous-day inputs intact. Return cash rather than an unfinished holding position.

### 9.5 Interviewer Expectations

Derive the four transitions and establish why one transaction or no transaction remains feasible.

### 9.6 Pattern Transfer

Best Time to Buy and Sell Stock IV (188) generalizes the transaction budget.

### 9.7 Memory Hook

Track hold and cash for each sell budget.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(n).** Scan n prices and update four states each day.

### 10.2 Space Complexity

**O(1) auxiliary.** Only four DP values and loop state are kept. **O(1) output.** Return one maximum profit.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(n) | Scan n prices and update four states each day. |
| Auxiliary Space | O(1) | Only four DP values and loop state are kept. |
| Output Space | O(1) | Return one maximum profit. |

## 11. Quick Revision Notes

- Pattern is four rolling stock states.
- Update cash2, hold2, cash1, hold1 in that order.
- Time O(n). Auxiliary space O(1).
- Track hold and cash for each sell budget.

## 12. References

- [LeetCode 123 — Best Time to Buy and Sell Stock III](https://leetcode.com/problems/best-time-to-buy-and-sell-stock-iii/description/)
