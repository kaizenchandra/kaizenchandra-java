# LeetCode 231 — Power of Two

## 1. Problem Statement

Return whether the given signed integer n equals `2^x` for some integer x. For integer n, the possible positive powers start with 1.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 231 |
| Difficulty | Easy |
| Primary Pattern | Bit Manipulation |
| Supporting Patterns | Binary representation |
| Data Structures | Scalar integer |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/power-of-two/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `1` | `true` | It equals 2⁰. |
| `3` | `false` | Its binary representation has two set bits. |

### Constraints

- `−2³¹ ≤ n ≤ 2³¹−1`. The follow-up asks to avoid loops and recursion.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

A positive power of two has one set bit. For positive n, `n & (n−1)` removes the lowest set bit.

### 2.2 Pattern Recognition

A question about a power of two maps directly to bit positions because each binary bit represents a power of two.

### 2.3 Optimal Strategy

Reject n at most zero. Clear its lowest set bit with the bitwise expression and check for a zero result.

### 2.4 Why This Approach?

A single fixed-width operation checks the property exactly, without floating-point arithmetic or repeated division.

## 3. Interview Explanation

I would use the binary representation. A positive power of two has one set bit and every other bit is zero. If I subtract one from a positive integer, the lowest set bit becomes zero and all trailing zeros become ones, while higher bits are unchanged. Taking the bitwise AND of the original number and one less therefore keeps just the higher set bits. If the result is zero, the original had exactly one set bit. I also check that n is strictly positive because zero has no set bits and negative int values are not powers of two. In Java the condition short-circuits, so the subtraction doesn't run on Integer.MIN_VALUE. The implementation uses constant time and space.

## 4. Step-by-Step Algorithm

1. Check whether n is positive.
2. If it is, compute `n & (n-1)`.
3. Return true exactly when the computation yields zero.

## 5. Optimal Java Solution

```java
class Solution {
    public boolean isPowerOfTwo(int n) {
        return n > 0 && (n & (n - 1)) == 0;
    }
}
```

### Code Explanation

Java evaluates the positive comparison before the right operand of `&&`, so decrementing the minimum signed int is avoided.

## 6. Detailed Dry Run

### 6.1 Input

`n=16`.

### 6.2 Initial State

The positivity check succeeds. The binary value is `10000`.

### 6.3 Execution Trace

| Operation | Value | Explanation |
| --- | --- | --- |
| n−1 | 01111 | Borrow clears the original set bit. |
| Bitwise AND | 00000 | No higher bits survive. |
| Compare to zero | true | Exactly one bit was set. |

### 6.4 Final State and Output

Return true.

## 7. Correctness Reasoning

For n>0 let its least significant set bit be at j. Subtracting one clears bit j, turns lower zeros to ones, and leaves bits above j unchanged. AND keeps only the higher set bits. Its result is zero exactly when bit j was the only set bit, which is equivalent to n equaling 2^j.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Zero | `0` | `false` | Not positive. |
| Identity | `1` | `true` | Power with exponent zero. |
| Signed minimum | `-2147483648` | `false` | Sign guard excludes it. |
| Largest power in int | `1073741824` | `true` | Bit 30. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Powers of two correspond to single-bit patterns in positive binary integers.

### 9.2 Problem-Solving Mental Model

Find an exact operation that isolates the number of set-bit positions without scanning them.

### 9.3 Key Insight to Remember

Clearing the lowest set bit leaves zero only when there was one bit.

### 9.4 Common Mistakes and Pitfalls

Guard against zero and negatives, and parenthesize the bitwise expression.

### 9.5 Interviewer Expectations

Explain the borrow and sign behavior, including the minimum signed integer.

### 9.6 Pattern Transfer

Number of 1 Bits (191) uses the same clear-lowest-bit operation to consume bits one at a time.

### 9.7 Memory Hook

Positive and one cleared bit leaves zero.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(1).** One sign check and a constant number of Java int operations.

### 10.2 Space Complexity

**O(1) auxiliary.** No additional data structures. **O(1) output.** Return a boolean.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(1) | One sign check and a constant number of Java int operations. |
| Auxiliary Space | O(1) | No additional data structures. |
| Output Space | O(1) | Return a boolean. |

## 11. Quick Revision Notes

- Pattern: clear the lowest set bit.
- Require n>0 first.
- Largest valid power is 2³⁰.
- Bounds: O(1) time and space.
- Hook: one bit disappears completely.
- Time O(1). Auxiliary space O(1).
- Positive and one cleared bit leaves zero.

## 12. References

- [LeetCode 231 — Power of Two](https://leetcode.com/problems/power-of-two/description/)
