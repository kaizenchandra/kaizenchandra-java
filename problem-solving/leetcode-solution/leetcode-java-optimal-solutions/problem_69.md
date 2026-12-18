# LeetCode 69 — Sqrt(x)

## 1. Problem Statement

For a nonnegative integer x, return its square root rounded down to an integer. Do not use built-in exponentiation or a floating-point square-root routine.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 69 |
| Difficulty | Easy |
| Primary Pattern | Binary Search on Answer |
| Supporting Patterns | Monotone integer square predicate |
| Data Structures | Integer and long scalars |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/sqrtx/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `x=4` | `2` | It is a perfect square. |
| `x=8` | `2` | Two squared fits, and three squared exceeds eight. |

### Constraints

- `0 <= x <= 2^31-1`. Candidate squares may require long for safe comparison.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

The answer is the greatest integer r with `r*r <= x`. Squares of nonnegative candidates increase with the candidate, so the feasible values form a prefix.

### 2.2 Pattern Recognition

An integer floor is an exact boundary question. A monotone predicate and a large input range support a binary search for the last true value.

### 2.3 Optimal Strategy

Return x for 0 or 1. Search between 1 and `x/2+1`. Compare the upper midpoint's widened square to x and keep the half that can contain the largest feasible value.

### 2.4 Why This Approach?

Using an upper midpoint allows the valid midpoint to remain the lower bound without stalling. Widening before multiplication makes every comparison exact.

## 3. Interview Explanation

I can rewrite the result as the greatest integer whose square is at most x. Over nonnegative integers that test is monotone, so I'll binary search. I handle zero and one directly. For the others I keep an inclusive interval containing the answer and choose the upper midpoint. If its square fits, it's a possible answer and I move the lower bound up to it. If the square is too large, I discard it and all larger candidates. I'll cast before multiplying so a large midpoint can't overflow the comparison. When I have one candidate left, it is the floor of the square root. The number of checks is logarithmic, and only a few scalars are needed.

## 4. Step-by-Step Algorithm

1. Return x if it is less than 2.
2. Set low to 1 and high to x divided by 2 plus 1.
3. Choose the upper midpoint while the bounds differ. Widen to long and square it.
4. Set low to the feasible midpoint, or high to one below the infeasible midpoint.
5. Return low after convergence.

## 5. Optimal Java Solution

```java
class Solution {
    public int mySqrt(int x) {
        if (x < 2) {
            return x;
        }

        int low = 1;
        int high = x / 2 + 1;
        while (low < high) {
            int mid = low + (high - low + 1) / 2;
            if ((long) mid * mid <= x) {
                low = mid;
            } else {
                high = mid - 1;
            }
        }
        return low;
    }
}
```

### Code Explanation

The upper bound covers 1 and every feasible r≥2, since `r*r >= 2*r` implies `r <= x/2` whenever its square fits. The upper midpoint is always strictly above low in a nonempty iteration.

## 6. Detailed Dry Run

### 6.1 Input

`x = 27`.

### 6.2 Initial State

Low 1 and high 14.

### 6.3 Execution Trace

| Bounds | Upper midpoint | Square | Update |
| --- | --- | --- | --- |
| `[1,14]` | 8 | 64 | High becomes 7. |
| `[1,7]` | 4 | 16 | Low becomes 4. |
| `[4,7]` | 6 | 36 | High becomes 5. |
| `[4,5]` | 5 | 25 | Low becomes 5. |

### 6.4 Final State and Output

Return 5, since `25 <= 27 < 36`.

## 7. Correctness Reasoning

Zero and one are handled directly. For x≥2, any integer root r≥2 satisfies `r*r >= 2*r`, so a feasible r≤x/2, while r=1 is already covered. The answer starts inside the bounds. A feasible midpoint can replace the lower bound without excluding any better feasible candidate. An infeasible midpoint and all larger values are too big. The upper midpoint guarantees progress even for two adjacent bounds. At convergence the preserved greatest feasible value is the answer.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Zero | `0` | `0` | Direct base case. |
| Non-square | `8` | `2` | Floors rather than rounding. |
| Maximum int | `2147483647` | `46340` | Safe widened square. |
| Largest in-range square | `2147395600` | `46340` | Boundary equality is feasible. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

The output is the largest integer meeting a numerical upper bound.

### 9.2 Problem-Solving Mental Model

Express the floor as a feasibility predicate and identify which midpoint you need for progress.

### 9.3 Key Insight to Remember

Accepting equality keeps perfect squares.

### 9.4 Common Mistakes and Pitfalls

Casting after int multiplication cannot repair overflow. A lower midpoint can stall when updating low to mid with adjacent bounds.

### 9.5 Interviewer Expectations

Keep the exact numerical predicate, bound the interval, and demonstrate termination.

### 9.6 Pattern Transfer

LeetCode 875 — Koko Eating Bananas finds a first feasible value; the same boundary method finds a last feasible value here.

### 9.7 Memory Hook

Find the last integer whose square fits.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(log(x + 1)) worst case.** Search at most x/2+1 candidates and halve the interval on each step. Values below 2 return immediately.

### 10.2 Space Complexity

**O(1) auxiliary.** Store search indices and a widened product. **O(1) output.** Return one integer.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(log(x + 1)) worst case | Search at most x/2+1 candidates and halve the interval on each step. Values below 2 return immediately. |
| Auxiliary Space | O(1) | Store search indices and a widened product. |
| Output Space | O(1) | Return one integer. |

## 11. Quick Revision Notes

- Pattern and state — last-true binary search with an upper midpoint.
- Invariant — the floor root stays inside the inclusive interval.
- Boundary — zero and one return directly.
- Pitfall — widen before squaring.
- Time O(log(x + 1)) worst case. Auxiliary space O(1).
- Find the last integer whose square fits.

## 12. References

- [LeetCode 69 — Sqrt(x)](https://leetcode.com/problems/sqrtx/description/)
