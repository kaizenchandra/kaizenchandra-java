# LeetCode 279 — Perfect Squares

## 1. Problem Statement

Given a positive integer n, return the minimum number of perfect squares that add to n. Square values may be repeated.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 279 |
| Difficulty | Medium |
| Primary Pattern | Mathematics and Number Theory |
| Supporting Patterns | Lagrange and Legendre classification |
| Data Structures | Scalar arithmetic |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/perfect-squares/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `12` | `3` | 12=4+4+4 and no pair of squares sums to 12. |
| `13` | `2` | 13=4+9. |

### Constraints

- `1 ≤ n ≤ 10,000`. Every squared candidate in this solution is safe in int.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

Lagrange bounds the answer by four. Legendre's theorem identifies exactly the cases requiring four; checking one and two squares resolves the remainder.

### 2.2 Pattern Recognition

The objective has only four possible answers by a number-theoretic theorem. Detecting their conditions avoids a table of all smaller targets.

### 2.3 Optimal Strategy

Return one for an exact square. Remove factors of four from a copy of n and return four if the reduced value is seven modulo eight. Otherwise test every positive first square for a square remainder. Return three when no pair works.

### 2.4 Why This Approach?

The classification proves the result and limits the only search to √n candidates. The solution's simplicity relies on knowing the two named theorems.

## 3. Interview Explanation

I would classify the minimum into one of four cases. Lagrange's theorem guarantees every positive integer is the sum of at most four squares. A square itself needs just one. Legendre's theorem says a number cannot be represented with three squares exactly when it has the form four to a power times a number congruent to seven modulo eight. I remove factors of four to test that form. If it matches, the answer must be four. Otherwise I test whether two squares suffice by choosing the first square and checking whether the remainder is a square. If none works, the remaining answer is three. This is O(square root of n) time and constant extra space under the given integer bounds.

## 4. Step-by-Step Algorithm

1. Check whether n is a perfect square and return one if it is.
2. Divide a separate copy by four while divisible, then test whether its residue modulo eight equals seven.
3. Try each positive square no greater than n and test the remainder for a perfect square.
4. Return two on a matching pair or three when the loop finishes.

## 5. Optimal Java Solution

```java
class Solution {
    public int numSquares(int n) {
        if (isSquare(n)) {
            return 1;
        }
        int reduced = n;
        while (reduced % 4 == 0) {
            reduced /= 4;
        }
        if (reduced % 8 == 7) {
            return 4;
        }
        for (int value = 1; value * value <= n; value++) {
            if (isSquare(n - value * value)) {
                return 2;
            }
        }
        return 3;
    }

    private boolean isSquare(int n) {
        int root = (int) Math.sqrt(n);
        return root * root == n;
    }
}
```

### Code Explanation

`isSquare` tests the integer square of the floor of the square root. Math.sqrt is correctly rounded, and every candidate is a small nonnegative int.

## 6. Detailed Dry Run

### 6.1 Input

`n=12`.

### 6.2 Initial State

12 is not a square. Its reduced value after removing powers of four is 3.

### 6.3 Execution Trace

| Test | Value | Result |
| --- | --- | --- |
| One square | 12 | No |
| Three-square obstruction | 3 mod 8 | Not 7 |
| First square 1 | Remainder 11 | Not square |
| First square 4 | Remainder 8 | Not square |
| First square 9 | Remainder 3 | Not square |

### 6.4 Final State and Output

Return 3. For example, `12=4+4+4`.

## 7. Correctness Reasoning

The exact-square test establishes whether one term suffices. Legendre's three-square theorem applies to nonnegative square terms, so its obstruction also rules out one or two terms by padding them with zeros. Lagrange then gives exactly four in the obstructed case. In the other cases, Legendre guarantees at most three. Testing all positive first terms and a square remainder decides whether two suffice. The earlier check for one already excluded representations requiring a zero as the second term.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| One square | `1` | `1` | Square base case. |
| Two squares | `13` | `2` | 4+9. |
| Four squares | `28` | `4` | Removing four gives 7. |
| Upper bound | `10000` | `1` | Exact square at maximum input. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

The answer has a theorem-provided constant upper bound, so test known number-theoretic characterizations.

### 9.2 Problem-Solving Mental Model

Separate the exact one- and two-square tests from the three-square obstruction.

### 9.3 Key Insight to Remember

After removing powers of four, residue seven modulo eight is the four-square case.

### 9.4 Common Mistakes and Pitfalls

Apply the residue test to the reduced copy and perform the pair search on the original n.

### 9.5 Interviewer Expectations

State the theorem hypotheses and explain how zero-padding rules out smaller counts in the obstructed case.

### 9.6 Pattern Transfer

Sum of Square Numbers (633) isolates the two-square existence test.

### 9.7 Memory Hook

Test one, rule out three, then search two.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(√n).** Scan up to √n trial squares, each with a constant-time Java square-root check. Removing factors of four takes O(log n) and is dominated by the scan.

### 10.2 Space Complexity

**O(1) auxiliary.** Only scalar state is used. **O(1) output.** Return a count from one through four.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(√n) | Scan up to √n trial squares, each with a constant-time Java square-root check. Removing factors of four takes O(log n) and is dominated by the scan. |
| Auxiliary Space | O(1) | Only scalar state is used. |
| Output Space | O(1) | Return a count from one through four. |

## 11. Quick Revision Notes

- Pattern is square-sum classification by Legendre and Lagrange.
- A square remainder after subtracting a positive square establishes two terms.
- Time O(√n). Auxiliary space O(1).
- Test one, rule out three, then search two.

## 12. References

- [LeetCode 279 — Perfect Squares](https://leetcode.com/problems/perfect-squares/description/)
- [University of Edinburgh number theory notes on sums of squares](https://webhomes.maths.ed.ac.uk/~chris/NTh/Ch6_Sum2sq_Ch7_Fermat_descent.pdf#page=4)
