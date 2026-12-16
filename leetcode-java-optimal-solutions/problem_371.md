# LeetCode 371 — Sum of Two Integers

## 1. Problem Statement

Return the sum of two signed integers without using the addition or subtraction operators in the solution.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 371 |
| Difficulty | Medium |
| Primary Pattern | Bit Manipulation |
| Supporting Patterns | Carry propagation, two's complement |
| Data Structures | Two scalar int values |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/sum-of-two-integers/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `a=1,b=2` | `3` | No carries. |
| `a=-4,b=1` | `-3` | Java two's-complement bit operations represent the signed result. |

### Constraints

- `−1000 ≤ a,b ≤ 1000`. The mathematical answer fits in signed int.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

At each bit, XOR gives the result without carrying. AND identifies positions that produce a carry, which must move one bit to the left.

### 2.2 Pattern Recognition

The ban on arithmetic addition points to binary half-adder operations and repeating carry propagation.

### 2.3 Optimal Strategy

While the second operand is nonzero, compute the carried bits from the original pair, replace the first operand by the XOR, and use the shifted carries as the new second operand.

### 2.4 Why This Approach?

Both operations act on every bit in parallel. Carry bits only progress toward higher positions, so a fixed-width representation guarantees termination.

## 3. Interview Explanation

I would reproduce binary addition with bitwise operations. XOR tells me which positions have an odd number of set input bits, so it is the sum without carries. An AND finds positions where both operands contain a one. Each of those positions contributes a carry to the next higher bit, so I shift the result left by one. Then I need to combine the partial sum and that carry in exactly the same way. I repeat until there is no remaining carry. The identity holds for Java int bit patterns modulo two to the thirty-second power, which handles negative numbers as well. Under these bounds the true result fits in int. There are at most 32 rounds and constant auxiliary storage.

## 4. Step-by-Step Algorithm

1. While b is nonzero, compute the shifted carry from a AND b.
2. Update a to a XOR b, preserving the computed carry.
3. Assign the carry to b and repeat.
4. Return a when no carry remains.

## 5. Optimal Java Solution

```java
class Solution {
    public int getSum(int a, int b) {
        while (b != 0) {
            int carry = (a & b) << 1;
            a ^= b;
            b = carry;
        }
        return a;
    }
}
```

### Code Explanation

Carry must be computed from the pair before overwriting a. Java int left shifts discard high overflow bits, consistent with fixed-width two's complement.

## 6. Detailed Dry Run

### 6.1 Input

`a=7,b=5`.

### 6.2 Initial State

Show the low four bits: a=0111 and b=0101. Higher bits are zero throughout this example.

### 6.3 Execution Trace

| Operands | XOR sum | Shifted carry |
| --- | --- | --- |
| 0111 and 0101 | 0010 | 1010 |
| 0010 and 1010 | 1000 | 0100 |
| 1000 and 0100 | 1100 | 0000 |

### 6.4 Final State and Output

Return binary 1100, which is 12.

## 7. Correctness Reasoning

For each bit, a pair of input ones contributes zero to the same position and one to the next. Exactly one set input bit contributes one in place. Thus the mathematical sum modulo 2³² equals the XOR value combined with the shifted AND. Each loop rearranges the same sum. The lowest possible nonzero carry position advances at least one bit per round because new carries shift left, so b becomes zero. The final pattern equals the true signed result under the input range.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Zero operand | `7,0` | `7` | No iteration. |
| Negative cancellation | `-1,1` | `0` | Carry can ripple to word boundary. |
| Two negatives | `-1000,-1000` | `-2000` | Signed representation remains valid. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Translate digit addition into a carry-free result and a separate carry.

### 9.2 Problem-Solving Mental Model

Use a half-adder per bit, then repeatedly combine all pending carries.

### 9.3 Key Insight to Remember

XOR and shifted AND preserve the sum while moving unsettled bits left.

### 9.4 Common Mistakes and Pitfalls

Compute carries before changing a and use bitwise operators rather than logical operators.

### 9.5 Interviewer Expectations

Explain carry direction, two's complement, and the fixed 32-bit iteration bound.

### 9.6 Pattern Transfer

Add Binary (67) handles the same carry concept with explicit string digits.

### 9.7 Memory Hook

XOR for partial sum, AND-shift for carries.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(w).** At most w=32 carry propagation iterations because surviving carry bits move toward more significant positions. This is O(1) for Java int.

### 10.2 Space Complexity

**O(1) auxiliary.** A constant number of variables. **O(1) output.** Return one int.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(w) | At most w=32 carry propagation iterations because surviving carry bits move toward more significant positions. This is O(1) for Java int. |
| Auxiliary Space | O(1) | A constant number of variables. |
| Output Space | O(1) | Return one int. |

## 11. Quick Revision Notes

- Pattern is bitwise carry propagation.
- Stop when the pending carry is zero.
- Time O(w). Auxiliary space O(1).
- XOR for partial sum, AND-shift for carries.

## 12. References

- [LeetCode 371 — Sum of Two Integers](https://leetcode.com/problems/sum-of-two-integers/description/)
