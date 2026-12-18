# LeetCode 2965 — Find Missing and Repeated Values

## 1. Problem Statement

An n × n grid is supposed to contain each integer from 1 through n² once. Exactly one value is repeated twice and exactly one is missing. Return `[repeated, missing]` while preserving the grid.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 2965 |
| Difficulty | Easy |
| Primary Pattern | Mathematics and Number Theory |
| Supporting Patterns | Sum and squared-sum differences |
| Data Structures | Long accumulators |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/find-missing-and-repeated-values/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `[[1,3],[2,2]]` | `[2,4]` | The second 2 replaces 4. |
| `[[9,1,7],[8,9,2],[3,4,6]]` | `[9,5]` | There are two 9s and no 5. |

### Constraints

- `2 ≤ n ≤ 50`. Values lie from 1 through n². All other values occur exactly once.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

The difference between actual and expected sums is repeated minus missing. The difference of squared sums then reveals repeated plus missing.

### 2.2 Pattern Recognition

When exactly two unknowns cause deviations from a known complete range, two independent aggregate equations can recover them.

### 2.3 Optimal Strategy

Use range formulas for sum and squared sum, subtract them from the measured totals, and solve the resulting two equations. Use long arithmetic for intermediate totals.

### 2.4 Why This Approach?

The equations uniquely determine both values with one grid scan and no storage depending on grid size.

## 3. Interview Explanation

I would compare the grid against the expected range from one to n squared. The ordinary sum has one extra repeated value and lacks the missing one, so actual minus expected equals repeated minus missing. I do the same with squared values. The squared difference factors into repeated minus missing times repeated plus missing. Dividing by the first difference is safe because the two labels differ, and it gives their sum. Combining the sum and difference yields the repeated label, then I subtract the difference to recover the missing one. I compute the expected totals using their closed-form formulas and use long arithmetic for the squared totals. This reads each cell once and uses constant auxiliary state.

## 4. Step-by-Step Algorithm

1. Let N be n². Initialize accumulators with the negative of the expected sum and squared sum for 1 through N.
2. Add each grid value and its square to the respective accumulators.
3. Divide the squared difference by the ordinary difference to obtain the sum of the exceptional labels.
4. Recover the repeated value as half of sum plus difference, and the missing value from repeated minus difference.

## 5. Optimal Java Solution

```java
class Solution {
    public int[] findMissingAndRepeatedValues(int[][] grid) {
        long size = (long) grid.length * grid.length;
        long difference = -size * (size + 1) / 2;
        long squareDifference = -size * (size + 1) * (2 * size + 1) / 6;
        for (int[] row : grid) {
            for (int value : row) {
                difference += value;
                squareDifference += (long) value * value;
            }
        }

        long sum = squareDifference / difference;
        int repeated = (int) ((sum + difference) / 2);
        int missing = (int) (repeated - difference);
        return new int[]{repeated, missing};
    }
}
```

### Code Explanation

The variable `size` is long so products in the expected squared-sum formula are long from the first multiplication. The final pair fits the much smaller label range.

## 6. Detailed Dry Run

### 6.1 Input

`grid=[[1,3],[2,2]]` and N=4.

### 6.2 Initial State

Expected sum is 10 and expected squared sum is 30.

### 6.3 Execution Trace

| Quantity | Actual | Expected | Difference |
| --- | --- | --- | --- |
| Sum | 8 | 10 | −2 |
| Squares | 18 | 30 | −12 |
| Exceptional sum | −12 / −2 | — | 6 |
| Repeated, missing | (6−2)/2 and 2−(−2) | — | 2,4 |

### 6.4 Final State and Output

Return `[2,4]`.

## 7. Correctness Reasoning

All ordinary values occur once and cancel in each difference. The two residual equations are d=a−b and q=a²−b²=d(a+b). Since a and b differ, d is nonzero and q/d exactly recovers their sum. Solving for a and b yields the result in the required order.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Repeated smaller | `[[1,3],[2,2]]` | `[2,4]` | Ordinary difference negative. |
| Repeated larger | `[[4,4],[2,3]]` | `[4,1]` | Ordinary difference positive. |
| Same row duplicate | `[[1,1],[3,4]]` | `[1,2]` | Position ordering irrelevant. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Known expected multiset with one added and one missing value yields algebraic residuals.

### 9.2 Problem-Solving Mental Model

Find sums that cancel common labels and leave independent information about the two exceptions.

### 9.3 Key Insight to Remember

Difference of squares factors into the known difference times the unknown sum.

### 9.4 Common Mistakes and Pitfalls

Widen before multiplying and return repeated first.

### 9.5 Interviewer Expectations

Explain exact signed division even when the repeated value is smaller than the missing one.

### 9.6 Pattern Transfer

Set Mismatch (645) solves the same multiset discrepancy in an array.

### 9.7 Memory Hook

Subtract expected sums, factor the squares, solve the pair.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(n²).** Inspect each cell in the n×n grid once and evaluate constant-time formulas.

### 10.2 Space Complexity

**O(1) auxiliary.** No separate presence array or input changes. **O(1) output.** Return a pair of integers.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(n²) | Inspect each cell in the n×n grid once and evaluate constant-time formulas. |
| Auxiliary Space | O(1) | No separate presence array or input changes. |
| Output Space | O(1) | Return a pair of integers. |

## 11. Quick Revision Notes

- Pattern is two aggregate equations.
- Long arithmetic protects the squared-range formula.
- Time O(n²). Auxiliary space O(1).
- Subtract expected sums, factor the squares, solve the pair.

## 12. References

- [LeetCode 2965 — Find Missing and Repeated Values](https://leetcode.com/problems/find-missing-and-repeated-values/description/)
