# LeetCode 312 — Burst Balloons

## 1. Problem Statement

Burst all balloons in any order. A burst earns the current left-neighbor value times the balloon value times the current right-neighbor value. Missing neighbors at either end contribute one. Return the greatest attainable total. Balloon values stay unchanged in the caller's array.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 312 |
| Difficulty | Hard |
| Primary Pattern | Dynamic Programming |
| Supporting Patterns | Interval DP; last-event decomposition |
| Data Structures | Padded values and two-dimensional score table |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/burst-balloons/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `[3,1,5,8]` | 167 | Burst values 1,5,3,8 in that order for 15+120+24+8 coins. |
| `[1,5]` | 10 | Burst 1 first, then the remaining 5. |

### Constraints

- There are 1 through 300 balloons, with values in [0,100]. An upper bound on the score is 300 × 100³, which fits int.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

Choosing the first burst entangles later choices across its neighbors. Choosing the last balloon in an interval makes its two surviving neighbors known and splits earlier work into independent subintervals.

### 2.2 Pattern Recognition

Adjacent interactions change after deletion, and the goal optimizes removal order. Interval DP is viable when a final event fixes the boundaries of the remaining subproblems.

### 2.3 Optimal Strategy

Pad values by one at both ends. Define score[l][r] as the best result for bursting strictly between l and r while keeping those boundaries. Try each interior index k as the last burst, yielding score[l][k]+score[k][r]+value[l]×value[k]×value[r].

### 2.4 Why This Approach?

Classifying by the last event makes the decomposition exhaustive and avoids enumerating factorially many orders.

## 3. Interview Explanation

The difficult part is that neighbors change after each burst. I’ll avoid guessing the first burst and instead guess the last balloon inside an interval. At that moment both interval boundary balloons are still present, so I know exactly what that final burst earns. Before bursting it, the balloons on its left and right can be cleared independently, because the final balloon keeps those two sides separated. I’ll add the best score for those two smaller intervals and the final burst contribution, then maximize over the choice of last balloon. Adjacent boundaries enclose no balloons and contribute zero. I build the table from smaller spans to larger ones. That gives cubic time and quadratic space.

## 4. Step-by-Step Algorithm

1. Copy values into a padded array with virtual one-valued endpoints.
2. Initialize an interval table with adjacent-boundary scores zero.
3. Increase the distance between boundaries from two upward. For every boundary pair, try each interior index as the last burst.
4. Combine the two previously solved subintervals with the final burst product. Store the largest candidate.
5. Return the score between the two virtual endpoints.

## 5. Optimal Java Solution

```java
class Solution {
    public int maxCoins(int[] nums) {
        int n = nums.length;
        int[] values = new int[n + 2];
        values[0] = 1;
        values[n + 1] = 1;
        System.arraycopy(nums, 0, values, 1, n);

        int[][] score = new int[n + 2][n + 2];
        for (int width = 2; width < values.length; width++) {
            for (int left = 0; left + width < values.length; left++) {
                int right = left + width;
                int best = 0;
                for (int last = left + 1; last < right; last++) {
                    int coins = score[left][last] + score[last][right]
                            + values[left] * values[last] * values[right];
                    best = Math.max(best, coins);
                }
                score[left][right] = best;
            }
        }
        return score[0][n + 1];
    }
}
```

### Code Explanation

Both subintervals are smaller than the current span. Because scores are nonnegative, zero is an appropriate initial maximum even when all interior balloons are zero.

## 6. Detailed Dry Run

### 6.1 Input

`nums=[3,1,5,8]`.

### 6.2 Initial State

Padded values [1,3,1,5,8,1]; adjacent intervals have score zero.

```mermaid
flowchart LR
    A["Open interval (l,r)"] --> B["Solve (l,k)"]
    A --> C["Solve (k,r)"]
    B --> D["Burst k last between l and r"]
    C --> D
```

### 6.3 Execution Trace

| Span width | Best scores by left boundary | Candidate details |
| --- | --- | --- |
| 2 | [3,15,40,40] | Each interval has a single balloon. |
| 3 | [30,135,48] | Candidate totals by interval: [30,8], [64,135], [45,48]. |
| 4 | [159,159] | Candidate totals: [159,51,70] and [51,70,159]. |
| 5 | [167] | Full-interval candidates by last index: [162,52,75,167]. |

### 6.4 Final State and Output

Return 167, achieved when the value 8 at padded index 4 is last.

## 7. Correctness Reasoning

For a span with no internal nodes, no coins can be earned. Fix any possible final burst k inside a larger span. Before it bursts, it is never removed and separates the two sides. Their optimal scores are therefore independent and exactly the two smaller interval values. When k finally bursts, its adjacent surviving boundaries are exactly l and r, giving the stated product. Every order chooses one final k, and combining optimal suborders attains that candidate. Taking the maximum proves the recurrence and, by increasing width, the full score.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Singleton | `[7]` | 7 | Both neighbors are virtual ones. |
| Zero | `[0]` | 0 | Nonnegative DP initialization stays valid. |
| Two balloons | `[1,5]` | 10 | The last choice changes the score. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Earlier removals change adjacency, but the final removal between fixed boundaries has known neighbors.

### 9.2 Problem-Solving Mental Model

Ask which event can act as a separator while the remaining subproblems are solved.

### 9.3 Key Insight to Remember

The last balloon stays between the two subproblems and keeps them independent.

### 9.4 Common Mistakes and Pitfalls

Using the original neighbors for an earlier burst ignores adjacency changes. Filling large intervals first reads unknown subproblems.

### 9.5 Interviewer Expectations

Prove independence, define open intervals explicitly, and derive the cubic candidate count.

### 9.6 Pattern Transfer

Other interval optimization tasks use a final or pivot event to decompose a range into independent left and right pieces.

### 9.7 Memory Hook

Pick the last burst, solve both sides, then add its known product.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**Θ(n³) worst case.** Θ(n²) open intervals try every possible final balloon, for a total of Θ(n³) candidates.

### 10.2 Space Complexity

**O(n²) auxiliary.** Store the interval table plus n+2 padded values. **O(1) output.** Return one maximum score.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | Θ(n³) worst case | Θ(n²) open intervals try every possible final balloon, for a total of Θ(n³) candidates. |
| Auxiliary Space | O(n²) | Store the interval table plus n+2 padded values. |
| Output Space | O(1) | Return one maximum score. |

## 11. Quick Revision Notes

- Pattern — increasing-span interval DP.
- Invariant — each stored score is optimal with its boundaries intact.
- Boundary — an empty interior yields zero.
- Pitfall — guess the last balloon of the current interval.
- Time Θ(n³) worst case. Auxiliary space O(n²).
- Pick the last burst, solve both sides, then add its known product.

## 12. References

- [LeetCode 312 — Burst Balloons](https://leetcode.com/problems/burst-balloons/description/)
