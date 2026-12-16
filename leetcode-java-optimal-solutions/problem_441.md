# LeetCode 441 — Arranging Coins

## 1. Problem Statement

Use n coins to build consecutive rows of sizes 1, 2, 3, and so on. The last attempted row may be incomplete. Return the number of fully completed rows.

### Problem Information

| Attribute | Details |
| --- | --- |
| LeetCode Number | 441 |
| Difficulty | Easy |
| Primary Pattern | Mathematics and Number Theory |
| Supporting Patterns | Triangular numbers, integer boundary checks |
| Data Structures | Scalar arithmetic |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/arranging-coins/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| n=5 | 2 | The first two rows use three coins and the two remaining coins cannot fill row three. |
| n=8 | 3 | Three rows use six coins and row four needs four more. |

### Constraints

- 1 ≤ n ≤ 2³¹−1.
- Compute the discriminant and triangular products in long. The discriminant is less than 2³⁴ and can be converted exactly to double.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

Completing r rows costs r(r+1)/2 coins. This strictly increasing cost has a quadratic inverse, so the answer is the integer just below or equal to the positive root.

### 2.2 Pattern Recognition

The staircase uses consecutive row sizes and asks for the maximal completed prefix. Summing the arithmetic series gives an inequality with a direct algebraic solution.

### 2.3 Optimal Strategy

Estimate the floor of (sqrt(8n+1)−1)/2. Use exact triangular arithmetic to verify whether the estimate is too high or the following row still fits, and correct by one when needed.

### 2.4 Why This Approach?

The quadratic estimate gives an answer near the true boundary in one calculation. Integer checks make the last feasibility decision exact.

## 3. Interview Explanation

I would write the number of coins needed for r complete rows as r times r plus one divided by two. The answer is the largest integer r for which that total is at most n. Solving the quadratic gives the positive boundary as the square root of eight n plus one, minus one, all divided by two. I use that to estimate the floor. Then I compare the candidate and the next row count using exact integer triangular numbers to guard the boundary. I compute the discriminant with long before converting to double and also multiply row counts in long, because the input can reach the maximum signed integer. This uses a fixed number of operations and constant space.

## 4. Step-by-Step Algorithm

1. Compute 8n+1 in long and take its square root.
2. Subtract one, divide by two, and truncate the nonnegative result to an integer estimate.
3. If that estimate requires too many coins, subtract one.
4. Otherwise, if the next complete row also fits, add one.
5. Return the resulting complete row count.

## 5. Optimal Java Solution

```java
class Solution {
    public int arrangeCoins(int n) {
        int rows = (int) ((Math.sqrt(8L * n + 1) - 1) / 2);
        if (coins(rows) > n) {
            return rows - 1;
        }
        return coins(rows + 1) <= n ? rows + 1 : rows;
    }

    private long coins(int rows) {
        return (long) rows * (rows + 1) / 2;
    }
}
```

### Code Explanation

For this input range, Math.sqrt is correctly rounded and the root is below 131072, so the floating-point approximation is less than one row away from the exact boundary. Triangular products are widened before multiplication.

## 6. Detailed Dry Run

### 6.1 Input

n=8.

### 6.2 Initial State

Compute the discriminant in long, starting from the exact input value 8.

### 6.3 Execution Trace

| Operation | Value | Interpretation |
| --- | --- | --- |
| Discriminant | 65 | 8·8+1 |
| Square root and adjustment | About 3.5311 | Real-valued upper bound on complete rows |
| Truncate | 3 | Candidate |
| Test triangular(3) | 6≤8 | Candidate fits |
| Test triangular(4) | 10>8 | Next row does not fit |

### 6.4 Final State and Output

Return 3.

## 7. Correctness Reasoning

The complete-row count r is feasible exactly when the sum 1+2+…+r=r(r+1)/2 is at most n. This inequality is equivalent for nonnegative r to r≤(sqrt(8n+1)−1)/2. The computed discriminant is a precisely representable integer under the bounds. Square root and the subsequent floating-point operations at this magnitude have error much less than one, so truncation yields an integer within one of the true floor. The exact triangular comparisons correct either possible off-by-one result. The final count satisfies triangular(r)≤n<triangular(r+1), which uniquely determines the answer.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| One coin | 1 | 1 | The first row fits exactly. |
| Partial third row | 5 | 2 | Fewer than six coins. |
| Exact triangle | 6 | 3 | Equality allows a complete row. |
| Largest int | 2147483647 | 65535 | Products require widened arithmetic. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Look for consecutive increasing costs and the greatest prefix that fits a budget.

### 9.2 Problem-Solving Mental Model

Write the total cost as a formula, invert its monotone inequality, and verify the integer cutoff.

### 9.3 Key Insight to Remember

The characterization is T(r)≤n<T(r+1), so two exact integer checks settle the boundary.

### 9.4 Common Mistakes and Pitfalls

Widen before multiplying by eight and before computing triangular products. Truncate the root expression only after subtracting one and halving it.

### 9.5 Interviewer Expectations

Derive the inverse and explain why the integer correction cannot need more than one step.

### 9.6 Pattern Transfer

Closed-form estimates with exact boundary checks work for other monotone combinatorial count formulas whose inverse can be evaluated safely.

### 9.7 Memory Hook

Invert the triangular number and verify the next row.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**Θ(1).** Evaluate one fixed-width square root and at most two triangular-number comparisons.

### 10.2 Space Complexity

**O(1) auxiliary.** Maintain only the estimate and arithmetic intermediates. **O(1) output.** Return the complete row count.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
| --- | --- | --- |
| Time Complexity | Θ(1) | Evaluate one fixed-width square root and at most two triangular-number comparisons. |
| Auxiliary Space | O(1) | Maintain only the estimate and arithmetic intermediates. |
| Output Space | O(1) | Return the complete row count. |

## 11. Quick Revision Notes

- Pattern: exact triangular inequality with a square-root estimate.
- Widen arithmetic before multiplication.
- The answer fits and its next row does not.
- Θ(1) time, O(1) auxiliary space.
- Invert the triangular number and verify the next row.

## 12. References

- [LeetCode 441 — Arranging Coins](https://leetcode.com/problems/arranging-coins/description/)
- [Java 21 Math.sqrt specification](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/lang/Math.html#sqrt(double))
