# LeetCode 746 — Min Cost Climbing Stairs

## 1. Problem Statement

Each stair i has cost[i]. After paying at a stair, you may climb one or two steps. You may start at step 0 or step 1. Return the minimum total cost to reach the top just beyond the final stair. Preserve the array.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 746 |
| Difficulty | Easy |
| Primary Pattern | Dynamic Programming |
| Supporting Patterns | Rolling path cost |
| Data Structures | Two scalar DP values |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/min-cost-climbing-stairs/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `[10,15,20]` | `15` | Start at stair 1, pay 15, and take two steps. |
| `[1,100,1,1,1,100,1,1,100,1]` | `6` | Favor inexpensive stairs with one- or two-step moves. |

### Constraints

- `2 ≤ cost.length ≤ 1000` and `0 ≤ cost[i] ≤ 999`.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

There are exactly two possible predecessor stairs for any destination after the allowed starting positions. Charge the cost of each departure.

### 2.2 Pattern Recognition

Independent one- and two-step options form overlapping prefix states, and only two prior states feed the recurrence.

### 2.3 Optimal Strategy

Let dp[i] be the minimum paid on arrival at i, before its departure cost. Set dp[0]=dp[1]=0 and compute dp[i] as the smaller of dp[i−1]+cost[i−1] and dp[i−2]+cost[i−2].

### 2.4 Why This Approach?

The top is represented by position n without an entry in cost, and rolling two states avoids storing unused prefix values.

## 3. Interview Explanation

I would define the state as the minimum cost to arrive at a position before paying to leave it. Since I can start at zero or one, both arrival costs are zero. To reach any later position, I must come from one step behind or two steps behind. Each option pays the departure cost of that predecessor on top of its best arrival cost. I take the smaller option. The top is position n, one past the last cost entry, so the same recurrence handles reaching it without charging a nonexistent final step. Only the previous two arrival costs are needed, making memory constant. I compute each state once, so the running time is linear.

## 4. Step-by-Step Algorithm

1. Initialize arrival costs at positions 0 and 1 to zero.
2. For each destination i from 2 through n, compute both predecessor departure totals.
3. Store their minimum and move the rolling state forward.
4. Return the minimum cost of arriving at position n.

## 5. Optimal Java Solution

```java
class Solution {
    public int minCostClimbingStairs(int[] cost) {
        int twoBack = 0;
        int previous = 0;
        for (int step = 2; step <= cost.length; step++) {
            int current = Math.min(previous + cost[step - 1], twoBack + cost[step - 2]);
            twoBack = previous;
            previous = current;
        }
        return previous;
    }
}
```

### Code Explanation

Loop inclusive through `cost.length` while reading only predecessor indices i−1 and i−2. The returned state is arrival at the top, not the final stair.

## 6. Detailed Dry Run

### 6.1 Input

`cost=[10,15,20]`.

### 6.2 Initial State

dp[0]=0 and dp[1]=0.

### 6.3 Execution Trace

| Destination | Via i−1 | Via i−2 | Best arrival |
| --- | --- | --- | --- |
| 2 | 0+15 | 0+10 | 10 |
| 3, top | 10+20 | 0+15 | 15 |

### 6.4 Final State and Output

Return 15.

## 7. Correctness Reasoning

The initial states are exact because either starting position is free to arrive at. Each later position has exactly two allowed predecessors, with known optimal arrival costs. Paying the chosen predecessor's departure cost gives a feasible route, and every feasible route ends with one of those choices. Taking the minimum therefore gives the optimum by induction.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Two stairs | `[10,4]` | `4` | Start directly on second stair. |
| Free route | `[0,8,0]` | `0` | Traverse stairs 0 and 2. |
| Single jump to top | `[10,15,20]` | `15` | Top is index n. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

A shortest acyclic path with fixed jump lengths supports a rolling local recurrence.

### 9.2 Problem-Solving Mental Model

Choose whether a state includes arriving at or departing from a position before deriving cost additions.

### 9.3 Key Insight to Remember

Charge each predecessor stair when leaving it, so starting states are zero.

### 9.4 Common Mistakes and Pitfalls

Process the virtual top and do not access cost[n].

### 9.5 Interviewer Expectations

Show both one- and two-step transitions and explain why no other path can reach the destination directly.

### 9.6 Pattern Transfer

Climbing Stairs (70) uses the same move dependencies but counts paths rather than minimizing cost.

### 9.7 Memory Hook

At each arrival choose the cheaper paid departure.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(n).** Compute one constant-time state per destination from step 2 through the top n.

### 10.2 Space Complexity

**O(1) auxiliary.** Only the previous two states and loop cursor. **O(1) output.** Return one cost.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(n) | Compute one constant-time state per destination from step 2 through the top n. |
| Auxiliary Space | O(1) | Only the previous two states and loop cursor. |
| Output Space | O(1) | Return one cost. |

## 11. Quick Revision Notes

- Pattern is two-state rolling DP.
- The top is a virtual zero-cost arrival at index n.
- Time O(n). Auxiliary space O(1).
- At each arrival choose the cheaper paid departure.

## 12. References

- [LeetCode 746 — Min Cost Climbing Stairs](https://leetcode.com/problems/min-cost-climbing-stairs/description/)
