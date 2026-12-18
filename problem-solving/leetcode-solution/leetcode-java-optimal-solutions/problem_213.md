# LeetCode 213 — House Robber II

## 1. Problem Statement

House values are arranged in a circle, so the first and last houses are neighbors. Choose houses for maximum total without taking two adjacent houses. Return the greatest total and preserve the array.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 213 |
| Difficulty | Medium |
| Primary Pattern | Dynamic Programming |
| Supporting Patterns | Cycle split, rolling path DP |
| Data Structures | Scalar range state |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/house-robber-ii/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `[2,3,2]` | `3` | The two endpoint 2s cannot both be chosen. |
| `[1,2,3,1]` | `4` | Choose the first and third houses. |

### Constraints

- `1 ≤ nums.length ≤ 100`. Each value is from 0 through 1000.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

At least one of the first and last cyclic neighbors must be excluded. Excluding either one leaves a path with the usual take-or-skip recurrence.

### 2.2 Pattern Recognition

Circular adjacency creates exactly one additional edge beyond a line. Two linear subproblems cover the feasible cases.

### 2.3 Optimal Strategy

Handle a single house directly. For longer inputs, solve inclusive ranges [0,n−2] and [1,n−1] using two rolling prefix optima. Return the larger result.

### 2.4 Why This Approach?

Considering both exclusions handles cases where an optimum uses either endpoint or neither. Each path needs only its two most recent prefix values.

## 3. Interview Explanation

For a line of houses, I can keep the best profit up to the previous house and up to the one before that. At the current house I either skip it, keeping the previous best, or take it, adding its value to the two-back best. The only extra complication here is that the first and last houses are neighbors. A valid plan must leave out at least one of them, so I solve the line twice: once excluding the last house and once excluding the first. The maximum of those two covers every valid circular choice. I handle a single house separately. Both passes are linear and each keeps only two state values.

## 4. Step-by-Step Algorithm

1. Return the only value when length is one.
2. Compute the path maximum on indices zero through n−2.
3. Compute the path maximum on indices one through n−1.
4. In each pass, update the rolling pair with max(previous,twoBack+currentValue).
5. Return the greater path maximum.

## 5. Optimal Java Solution

```java
class Solution {
    public int rob(int[] nums) {
        if (nums.length == 1) {
            return nums[0];
        }
        return Math.max(bestPath(nums, 0, nums.length - 2),
                        bestPath(nums, 1, nums.length - 1));
    }

    private int bestPath(int[] nums, int first, int last) {
        int twoBack = 0;
        int previous = 0;
        for (int i = first; i <= last; i++) {
            int best = Math.max(previous, twoBack + nums[i]);
            twoBack = previous;
            previous = best;
        }
        return previous;
    }
}
```

### Code Explanation

Both helper boundaries are inclusive. Initial zero states represent empty prefixes before the range, so the first house is handled by the same recurrence.

## 6. Detailed Dry Run

### 6.1 Input

`nums=[1,2,3,1]`.

### 6.2 Initial State

Each linear pass starts with twoBack=0 and previous=0.

```mermaid
flowchart TD
    A["First and last are adjacent"] --> B["Exclude last: solve range 0 through n-2"]
    A --> C["Exclude first: solve range 1 through n-1"]
    B --> D["Choose larger path optimum"]
    C --> D
```

### 6.3 Execution Trace

| Range | Input values | Prefix best values | Range result |
| --- | --- | --- | --- |
| [0,2] | [1,2,3] | [1,2,4] | 4 |
| [1,3] | [2,3,1] | [2,3,3] | 3 |

### 6.4 Final State and Output

Return 4, realized by indices 0 and 2.

## 7. Correctness Reasoning

On a path, any optimum either skips the final house or takes it and must skip its immediate predecessor. Those cases give the rolling recurrence and are exhaustive. On the cycle every valid choice omits first or last, so it appears in at least one solved path. Every path choice is also valid on the circle because its excluded endpoint prevents the wraparound conflict. Taking the greater path result is therefore exact.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Single house | `[7]` | `7` | Handle empty-range issue directly. |
| Two houses | `[3,8]` | `8` | Only one allowed. |
| All zero | `[0,0,0]` | `0` | Empty choice is feasible. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

A path DP can handle a cycle by explicitly resolving the only wraparound conflict.

### 9.2 Problem-Solving Mental Model

Cover all feasible solutions by cases on which endpoint is omitted.

### 9.3 Key Insight to Remember

The two path problems are a complete cover, even if an optimum omits both endpoints.

### 9.4 Common Mistakes and Pitfalls

Exclude precisely one endpoint in each pass and return max, not sum.

### 9.5 Interviewer Expectations

Prove the cycle decomposition and the take/skip recurrence independently.

### 9.6 Pattern Transfer

House Robber (198) is the one-path version; House Robber III (337) extends the exclusion to tree edges.

### 9.7 Memory Hook

Break the cycle twice, once at each endpoint.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(n).** Solve two length-(n−1) path ranges. Each expression uses constant work per house.

### 10.2 Space Complexity

**O(1) auxiliary.** Keep two DP values and the range boundaries. **O(1) output.** Return one maximum sum.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(n) | Solve two length-(n−1) path ranges. Each expression uses constant work per house. |
| Auxiliary Space | O(1) | Keep two DP values and the range boundaries. |
| Output Space | O(1) | Return one maximum sum. |

## 11. Quick Revision Notes

- Pattern is two rolling path DPs.
- First and last cannot both appear in any feasible choice.
- Time O(n). Auxiliary space O(1).
- Break the cycle twice, once at each endpoint.

## 12. References

- [LeetCode 213 — House Robber II](https://leetcode.com/problems/house-robber-ii/description/)
