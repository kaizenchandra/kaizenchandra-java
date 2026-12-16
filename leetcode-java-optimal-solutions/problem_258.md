# LeetCode 258 — Add Digits

## 1. Problem Statement

Starting with a nonnegative integer, repeatedly replace it by the sum of its decimal digits until one digit remains. Return that final digit.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 258 |
| Difficulty | Easy |
| Primary Pattern | Mathematics and Number Theory |
| Supporting Patterns | Modular arithmetic, digital root |
| Data Structures | Scalar integer |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/add-digits/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `38` | `2` | 3+8 gives 11, then 1+1 gives 2. |
| `0` | `0` | Already one digit. |

### Constraints

- `0 ≤ num ≤ 2³¹−1`. The follow-up requests a constant-time solution without recursion or loops.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

Decimal digit summation preserves the number's remainder modulo nine, because each power of ten has remainder one.

### 2.2 Pattern Recognition

Repeated digit sums shrink the number while preserving a residue. The final positive digit lies in 1 through 9 and is uniquely determined by the residue.

### 2.3 Optimal Strategy

Return zero for zero input. Otherwise shift the positive digit range to zero through eight with `num−1`, take remainder modulo nine, and shift back.

### 2.4 Why This Approach?

The formula computes the invariant's unique terminal representative instead of performing the iterations.

## 3. Interview Explanation

I would look for what stays the same after a digit sum. In base ten, each digit is multiplied by a power of ten, and ten is congruent to one modulo nine. So the original number and the sum of its digits have the same remainder modulo nine, and that remains true through every step. A positive input always has a positive digit sum, so its final digit is in one through nine. Every remainder has exactly one representative in that range, including nine for remainder zero. I use one plus the remainder of num minus one to map directly into that range. Zero is a separate case. The calculation uses constant time and no extra state.

## 4. Step-by-Step Algorithm

1. Check whether num is zero and return zero in that case.
2. Compute the remainder of num minus one divided by nine.
3. Add one and return the resulting digit.

## 5. Optimal Java Solution

```java
class Solution {
    public int addDigits(int num) {
        return num == 0 ? 0 : 1 + (num - 1) % 9;
    }
}
```

### Code Explanation

For positive num, `num - 1` is nonnegative and cannot overflow. Shifting by one makes the positive-single-digit representative of residue zero equal nine.

## 6. Detailed Dry Run

### 6.1 Input

`num=38`.

### 6.2 Initial State

The zero check fails and the positive case is selected.

### 6.3 Execution Trace

| Operation | Value | Interpretation |
| --- | --- | --- |
| Subtract one | 37 | Shift to zero-based representative |
| Remainder modulo nine | 1 | 37 = 4×9 + 1 |
| Add one | 2 | Positive terminal digit |

### 6.4 Final State and Output

Return 2, which equals the iterative result 38→11→2.

## 7. Correctness Reasoning

Since 10≡1 modulo nine, the decimal expansion and its digit sum share a residue. For two-or-more-digit positive values, the digit sum is smaller and remains positive, so repeated reduction reaches one positive digit. Exactly one digit in 1 through 9 has the invariant residue, and the formula returns it. Zero remains zero directly.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Zero | `0` | `0` | Special case. |
| Positive multiple of nine | `81` | `9` | Residue zero maps to nine. |
| Already one digit | `7` | `7` | Formula preserves the digit. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Repeated decimal digit sums suggest the congruence 10≡1 modulo nine.

### 9.2 Problem-Solving Mental Model

Find an invariant and select its unique valid terminal representative.

### 9.3 Key Insight to Remember

Positive remainder zero lands on nine because digit sums of positive numbers stay positive.

### 9.4 Common Mistakes and Pitfalls

Do not use `num % 9` alone and handle zero before applying the positive formula.

### 9.5 Interviewer Expectations

Derive residue preservation from the decimal expansion.

### 9.6 Pattern Transfer

Happy Number (202) also iterates on digits, but squaring digits does not preserve this same residue invariant.

### 9.7 Memory Hook

Keep the modulo-nine residue and choose its positive digit.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(1).** One zero check and a constant number of fixed-width integer operations.

### 10.2 Space Complexity

**O(1) auxiliary.** No growing state. **O(1) output.** Return one digit.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(1) | One zero check and a constant number of fixed-width integer operations. |
| Auxiliary Space | O(1) | No growing state. |
| Output Space | O(1) | Return one digit. |

## 11. Quick Revision Notes

- Pattern is digital root via modular arithmetic.
- Zero stays zero, and positive multiples of nine map to nine.
- Time O(1). Auxiliary space O(1).
- Keep the modulo-nine residue and choose its positive digit.

## 12. References

- [LeetCode 258 — Add Digits](https://leetcode.com/problems/add-digits/description/)
