# LeetCode 198 — House Robber

## 1. Problem Statement

Houses are arranged in a straight line and `nums[i]` is the money in house i. Choose houses to maximize the total while never selecting two adjacent houses. Return the total and leave the input unchanged.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 198 |
| Difficulty | Medium |
| Primary Pattern | Dynamic Programming |
| Supporting Patterns | Optimal substructure; rolling state |
| Data Structures | Integer array and two DP scalars |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/house-robber/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `[2,7,9,3,1]` | `12` | Select indices 0, 2, and 4. |
| `[1,2,3,1]` | `4` | Select indices 0 and 2. |

### Constraints

- `1 <= nums.length <= 100`, with each amount in `[0,400]`. Any obtainable sum fits int.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

At the final house of a prefix, an optimal selection either skips it or includes it and therefore skips its left neighbor.

### 2.2 Pattern Recognition

A line of local exclusions and an objective over all previous houses suggest prefix DP. The adjacency restriction means only the previous two optimal prefixes affect one transition.

### 2.3 Optimal Strategy

Define `best(i)` as maximum cash from the first i houses. Take the larger of `best(i−1)` and `best(i−2)+nums[i−1]`, using zero for empty prefixes. Evaluate in order, retaining only the previous two totals.

### 2.4 Why This Approach?

Each house adds one independent skip-or-take decision to the prefix state. Storing every past result gives no benefit under this recurrence.

## 3. Interview Explanation

I'll process the houses from left to right and consider the best total for the prefix seen so far. At a new house I have two choices. If I skip it, my total is the best from the previous prefix. If I take it, I can't take the house immediately before it, so the best compatible previous total comes from the prefix ending two positions back. I add the current value and compare the two. Those cases cover every legal selection, and each one uses an optimal result for a smaller prefix. I start both running totals at zero, then shift them forward after every house. That makes the time linear and the extra space constant.

## 4. Step-by-Step Algorithm

1. Initialize both rolling prefix totals to zero.
2. For each amount, compute the larger of skipping the house or adding the amount to the total from two positions back.
3. Shift the old one-back total into the two-back slot and save the new total as one-back.
4. Return the final one-back total.

## 5. Optimal Java Solution

```java
class Solution {
    public int rob(int[] nums) {
        int twoBack = 0;
        int oneBack = 0;
        for (int money : nums) {
            int current = Math.max(oneBack, twoBack + money);
            twoBack = oneBack;
            oneBack = current;
        }
        return oneBack;
    }
}
```

### Code Explanation

`current` is computed before either prior value is overwritten. The two zero initializations model the empty prefixes needed for the first couple of houses.

## 6. Detailed Dry Run

### 6.1 Input

`nums = [2,7,9,3,1]`.

### 6.2 Initial State

Two-back and one-back totals are zero.

### 6.3 Execution Trace

| House | Amount | Take | Skip | New best |
| --- | --- | --- | --- | --- |
| 0 | 2 | 2 | 0 | 2 |
| 1 | 7 | 7 | 2 | 7 |
| 2 | 9 | 11 | 7 | 11 |
| 3 | 3 | 10 | 11 | 11 |
| 4 | 1 | 12 | 11 | 12 |

### 6.4 Final State and Output

Return 12, attainable by taking indices 0, 2, and 4.

## 7. Correctness Reasoning

For an empty prefix the maximum is zero. For a nonempty prefix, any legal choice that skips the last house has total at most the earlier prefix optimum. Any choice taking it excludes its neighbor, and has total at most the two-back optimum plus the last amount. Each upper bound is achievable by the corresponding choice, so their maximum is exact. The rolling variables carry those recurrence values forward through every prefix.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Singleton | `[8]` | `8` | Uses the zero base cases. |
| Two houses | `[4,7]` | `7` | Choosing both is forbidden. |
| All zero | `[0,0,0]` | `0` | Empty selection or zero-value houses are optimal. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

The restriction is only between adjacent positions, and the goal is a global maximum.

### 9.2 Problem-Solving Mental Model

Decide whether the current endpoint is included and identify the largest compatible subproblem.

### 9.3 Key Insight to Remember

Taking one house skips exactly one immediate predecessor from the prefix state.

### 9.4 Common Mistakes and Pitfalls

Greedily taking the largest amount can block a better pair on either side. Updating the earlier state before evaluating the transition loses the two-back total.

### 9.5 Interviewer Expectations

State the recurrence, base cases, and why rolling memory is sound.

### 9.6 Pattern Transfer

A circular version requires resolving whether the first house may be adjacent to the last before applying the linear recurrence.

### 9.7 Memory Hook

Skip for one-back, take with two-back.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**Θ(n) worst case.** Evaluate one constant-time DP transition per house.

### 10.2 Space Complexity

**O(1) auxiliary.** Two previous DP states are sufficient. **O(1) output.** Return one maximum amount.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | Θ(n) worst case | Evaluate one constant-time DP transition per house. |
| Auxiliary Space | O(1) | Two previous DP states are sufficient. |
| Output Space | O(1) | Return one maximum amount. |

## 11. Quick Revision Notes

- Pattern and state — two rolling prefix optima.
- Invariant — each saved total is optimal for its own prefix.
- Boundary — a singleton may take its full amount.
- Pitfall — compute the combined result before shifting state.
- Time Θ(n) worst case. Auxiliary space O(1).
- Skip for one-back, take with two-back.

## 12. References

- [LeetCode 198 — House Robber](https://leetcode.com/problems/house-robber/description/)
