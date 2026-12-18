# LeetCode 50 — Pow(x, n)

## 1. Problem Statement

Compute x raised to the signed integer power n. Return a double. Negative exponents use a reciprocal, and the valid zero-base cases have a positive exponent.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 50 |
| Difficulty | Medium |
| Primary Pattern | Mathematics and Number Theory |
| Supporting Patterns | Binary exponentiation |
| Data Structures | Double and long scalars |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/powx-n/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `x=2.0, n=10` | `1024.0` | The result is 2 raised to the tenth power. |
| `x=2.0, n=-2` | `0.25` | The negative exponent yields the reciprocal of 4. |

### Constraints

- `-100.0 < x < 100.0`, and n is an integer in `[-2^31,2^31-1]`.
- Either x is nonzero or n is positive. The mathematical result is in `[-10^4,10^4]`.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

Squaring the base represents doubling the power. The binary digits of the exponent tell which squared powers to multiply into the result.

### 2.2 Pattern Recognition

The exponent can be billions, making repeated multiplication too slow. Its parity gives a simple decomposition into half the original exponent and an optional base factor.

### 2.3 Optimal Strategy

Widen the exponent before taking its magnitude. Invert the base for a negative exponent, then walk exponent bits from low to high, multiplying the result on set bits.

### 2.4 Why This Approach?

Squaring and shifting consume one bit per iteration. Inverting early avoids computing an enormous positive power just to take its reciprocal.

## 3. Interview Explanation

I can write a positive exponent as a sum of powers of two. If I keep a base that starts at x and square it at every step, that base represents x to the power of the bit I'm processing. Whenever the low exponent bit is set, I multiply the current base into my result. I shift the exponent right and square the base for the next bit. For negative powers I invert x first, and I widen n to a long before negating so the minimum int is safe. The initial result is one, which also handles exponent zero. Each bit needs constant work and I don't use recursion, so time is logarithmic in the exponent magnitude and space is constant.

## 4. Step-by-Step Algorithm

1. Copy n to a long. For a negative exponent, invert x and negate the widened exponent.
2. Set the product to 1. While exponent is nonzero, multiply the product by x if its low bit is set.
3. Shift the exponent right by one; square x if another iteration is needed.
4. Return the accumulated product.

## 5. Optimal Java Solution

```java
class Solution {
    public double myPow(double x, int n) {
        long exponent = n;
        if (exponent < 0) {
            x = 1.0 / x;
            exponent = -exponent;
        }

        double product = 1.0;
        while (exponent != 0) {
            if ((exponent & 1) != 0) {
                product *= x;
            }
            exponent >>= 1;
            if (exponent != 0) {
                x *= x;
            }
        }
        return product;
    }
}
```

### Code Explanation

The squared base keeps the sign of x only at bit zero. Testing the low bit handles the sign of an odd power naturally and avoiding a final square removes unused work.

## 6. Detailed Dry Run

### 6.1 Input

`x=2.0, n=-13`.

### 6.2 Initial State

After conversion the base is 0.5, exponent 13 and product 1.

### 6.3 Execution Trace

| Exponent | Base | Bit | Product after | Next base |
| --- | --- | --- | --- | --- |
| 13 | 0.5 | 1 | 0.5 | 0.25 |
| 6 | 0.25 | 0 | 0.5 | 0.0625 |
| 3 | 0.0625 | 1 | 0.03125 | 0.00390625 |
| 1 | 0.00390625 | 1 | 0.0001220703125 | No further square |

### 6.4 Final State and Output

The exponent reaches zero, and the result equals `1 / 8192 = 0.0001220703125`.

## 7. Correctness Reasoning

After normalizing the sign, the desired value equals the current product times the current base to the remaining exponent in exact arithmetic. If the exponent is even, halving it and squaring the base preserves the expression. If it is odd, pulling out one base factor into the product gives the same identity. Shifting eventually leaves exponent zero, so the product is the desired answer, subject to ordinary double rounding.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Exponent zero | `x=-2, n=0` | `1.0` | Empty product. |
| Negative odd power | `x=-2, n=-3` | `-0.125` | Reciprocal and negative result. |
| Minimum exponent | `x=-1, n=-2147483648` | `1.0` | Widen before negation. |
| Zero base | `x=0, n=5` | `0.0` | Allowed positive exponent. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Repeated squaring applies when the exponent is integral and each halving can preserve the target through a squared base.

### 9.2 Problem-Solving Mental Model

Write the quantity represented by the product and remaining exponent at the start of each iteration.

### 9.3 Key Insight to Remember

Each set bit contributes exactly its corresponding squared power.

### 9.4 Common Mistakes and Pitfalls

Negating the int before widening overflows at the signed minimum. Squaring without shifting the exponent never finishes.

### 9.5 Interviewer Expectations

State the invariant, exponent sign handling, and double precision assumptions.

### 9.6 Pattern Transfer

Modular exponentiation uses the same bit decomposition, reducing each multiplication modulo the requested modulus.

### 9.7 Memory Hook

Use the bit, shift the exponent, square the base.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(log(m + 1)) for m > 0, O(1) for zero.** Each loop removes one binary bit from m = abs(n).

### 10.2 Space Complexity

**O(1) auxiliary.** The loop uses a base, exponent and result. **O(1) output.** One double is returned.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(log(m + 1)) for m > 0, O(1) for zero | Each loop removes one binary bit from m = abs(n). |
| Auxiliary Space | O(1) | The loop uses a base, exponent and result. |
| Output Space | O(1) | One double is returned. |

## 11. Quick Revision Notes

- Pattern and state — iterative binary exponentiation.
- Invariant — accumulated product times current base to the remaining exponent equals the target in exact arithmetic.
- Boundary — widen the minimum int before negation.
- Pitfall — invert the base for negative powers.
- Time O(log(m + 1)) for m > 0, O(1) for zero. Auxiliary space O(1).
- Use the bit, shift the exponent, square the base.

## 12. References

- [LeetCode 50 — Pow(x, n)](https://leetcode.com/problems/powx-n/description/)
