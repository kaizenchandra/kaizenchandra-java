# LeetCode 322 — Coin Change

## 1. Problem Statement

Given positive coin denominations with unlimited supply and an amount, return the smallest number of coins that sum to the amount exactly. Return −1 if exact payment is impossible. Amount zero needs no coins. The denominations are unchanged.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 322 |
| Difficulty | Medium |
| Primary Pattern | Dynamic Programming |
| Supporting Patterns | Unbounded knapsack; amount DP |
| Data Structures | Primitive amount table |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/coin-change/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `coins=[1,2,5], amount=11` | 3 | Use 5+5+1. |
| `coins=[2], amount=3` | −1 | An odd amount cannot be formed. |

### Constraints

- There are 1 through 12 denominations. Every coin value lies in `[1,2^31−1]`.
- `0 <= amount <= 10,000`.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

If an optimum ends with a coin of value c, the remaining coins must form an optimum for amount minus c. Every positive coin moves to a smaller subproblem.

### 2.2 Pattern Recognition

The task seeks a minimum additive count with unrestricted denomination reuse. The target is bounded, so bottom-up DP over every smaller amount is appropriate.

### 2.3 Optimal Strategy

Let dp[t] be the fewest coins needed for t, with zero coins for t=0 and a sentinel for unreachable amounts. For each t in increasing order, minimize over all reachable predecessors t−c.

### 2.4 Why This Approach?

The DP examines all possible final coin sizes and does not depend on special denomination structure. A sentinel of amount+1 exceeds every feasible coin count.

## 3. Interview Explanation

I’ll define a state for the minimum number of coins needed to pay each amount up to the target. The base case is zero coins for amount zero. For a larger amount, I’ll imagine which denomination I used last. If that coin fits and the leftover can be made, I can add one to the best count for the leftover. Taking the smallest of those options gives the best exact payment for this amount. Since every coin is positive, the leftover is smaller and has already been computed in an increasing scan. Any reachable amount needs no more coins than its numerical value, so amount plus one works as a safe unreachable marker. I’ll return minus one if that marker survives for the target.

## 4. Step-by-Step Algorithm

1. Create an amount+1 slot table, fill it with amount+1, and set dp[0] to zero.
2. Visit totals from 1 through amount.
3. For each denomination no larger than the current total, consider one plus the count at the remaining total.
4. Keep the smallest candidate. Return −1 if the target entry still equals the sentinel, otherwise return its value.

## 5. Optimal Java Solution

```java
import java.util.Arrays;

class Solution {
    public int coinChange(int[] coins, int amount) {
        int unreachable = amount + 1;
        int[] best = new int[amount + 1];
        Arrays.fill(best, unreachable);
        best[0] = 0;

        for (int total = 1; total <= amount; total++) {
            for (int coin : coins) {
                if (coin <= total) {
                    best[total] = Math.min(best[total], best[total - coin] + 1);
                }
            }
        }
        return best[amount] == unreachable ? -1 : best[amount];
    }
}
```

### Code Explanation

Adding one to the unreachable sentinel cannot improve any slot initialized to that sentinel. Checking the denomination against the current total first prevents invalid indexing even for very large coins.

## 6. Detailed Dry Run

### 6.1 Input

`coins=[1,3,4], amount=6`.

### 6.2 Initial State

dp is `[0,7,7,7,7,7,7]`. The sentinel is 7.

### 6.3 Execution Trace

| Amount | Feasible counts by final coin | dp |
| --- | --- | --- |
| 1 | 1→1 | 1 |
| 2 | 1→2 | 2 |
| 3 | 1→3, 3→1 | 1 |
| 4 | 1→2, 3→2, 4→1 | 1 |
| 5 | 1→2, 3→3, 4→2 | 2 |
| 6 | 1→3, 3→2, 4→3 | 2 |

### 6.4 Final State and Output

Return 2, from choosing 3 twice.

## 7. Correctness Reasoning

The zero amount has the correct empty payment. Assume all smaller totals have correct minimum counts or are unreachable. Any exact payment of the current total has a final coin, and removing it yields a smaller reachable predecessor. Conversely, adding that coin to any optimal predecessor payment gives a valid payment of the current total. Minimizing these candidate counts is therefore both attainable and optimal. With no reachable predecessor, the sentinel remains and correctly signals impossibility.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Zero amount | `[2],0` | 0 | Empty payment. |
| Impossible | `[2],3` | −1 | Unreachable sentinel. |
| Greedy trap | `[1,3,4],6` | 2 | Two 3s beat 4+1+1. |
| Huge denomination | `[2147483647,1],2` | 2 | Oversized coin is skipped safely. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Unlimited reuse and exact target imply recurrence over smaller reachable amounts.

### 9.2 Problem-Solving Mental Model

Fix the last coin instead of committing to a locally attractive largest denomination.

### 9.3 Key Insight to Remember

The final coin splits a payment into one decision and an optimal smaller payment.

### 9.4 Common Mistakes and Pitfalls

A zero default incorrectly makes every total initially reachable. Using Integer.MAX_VALUE as the sentinel and adding one can overflow.

### 9.5 Interviewer Expectations

Explain the state order, unreachable handling, and why reuse is implicit.

### 9.6 Pattern Transfer

LeetCode 139 — Word Break also marks feasible smaller prefixes before extending by a permitted unit.

### 9.7 Memory Hook

Try every final coin and retain the best leftover count.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(Ac) worst case.** A is the amount and c is the number of denominations. Evaluate at most A nonzero amount states with c candidate last coins each.

### 10.2 Space Complexity

**O(A) auxiliary.** Store one best count per amount through A. **O(1) output.** Return a minimum count or −1.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(Ac) worst case | A is the amount and c is the number of denominations. Evaluate at most A nonzero amount states with c candidate last coins each. |
| Auxiliary Space | O(A) | Store one best count per amount through A. |
| Output Space | O(1) | Return a minimum count or −1. |

## 11. Quick Revision Notes

- Pattern and state — bottom-up minimum count for each exact amount.
- Invariant — all smaller amounts are complete before the current total.
- Boundary — amount zero uses zero coins.
- Pitfall — bound the sentinel so adding one is safe.
- Time O(Ac) worst case. Auxiliary space O(A).
- Try every final coin and retain the best leftover count.

## 12. References

- [LeetCode 322 — Coin Change](https://leetcode.com/problems/coin-change/description/)
- [Oracle Java 21 Arrays documentation](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/Arrays.html)
