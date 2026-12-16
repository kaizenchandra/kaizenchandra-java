# LeetCode 7 — Reverse Integer

## 1. Problem Statement

Reverse the decimal digits of a signed 32-bit integer while keeping its sign. Leading zeros in the reversed value disappear. Return zero if the reversed value lies outside the signed 32-bit range. The solution must use only 32-bit integer arithmetic for the reversal.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 7 |
| Difficulty | Medium |
| Primary Pattern | Mathematics and Number Theory |
| Supporting Patterns | Decimal digits; overflow guards |
| Data Structures | Integer scalars |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/reverse-integer/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `-123` | `-321` | Reverse the digits with the original negative sign. |
| `120` | `21` | The trailing zero becomes an insignificant leading zero. |
| `1534236469` | `0` | Its reverse would exceed the positive int limit. |

### Constraints

- `-2^31 <= x <= 2^31 - 1`. The problem disallows signed and unsigned 64-bit integer storage.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

Take the next signed digit with remainder, then append it to a partial answer. To make the append safe, compare the partial answer against each integer limit divided by ten before doing the multiplication.

### 2.2 Pattern Recognition

The task asks for an exact decimal transformation with a fixed-width restriction. Detecting overflow must come before performing the potentially overflowing operation.

### 2.3 Optimal Strategy

Peel signed digits using division and remainder. Check the prefix of each int limit and, on equality, its last digit. Append only after the check succeeds.

### 2.4 Why This Approach?

Working with signed remainders avoids negating `Integer.MIN_VALUE`. Checks use only 32-bit quantities and prove the full multiply-add safe.

## 3. Interview Explanation

I'll take digits off the end with remainder by ten and remove them with division. Java keeps the remainder's sign, so I can build negative results directly and avoid taking the absolute value of the minimum integer. Before appending, I need to check whether multiplying the current reverse by ten and adding the next digit would fit. I compare the partial reverse to the integer limits divided by ten. If it equals a boundary prefix, the last digit decides whether I can proceed. If either check fails I return zero. Otherwise I append and continue until the input is exhausted. This uses constant space and does one operation sequence per digit.

## 4. Step-by-Step Algorithm

1. Start the reversed value at zero.
2. While `x` is nonzero, extract `x % 10` and remove that digit with `x /= 10`.
3. Reject a reversed prefix above the maximum or below the minimum quotient of ten. At either exact quotient, reject a digit beyond that limit's signed last digit.
4. Append the safe digit with `reversed * 10 + digit`.
5. Return the accumulated value when all digits are consumed.

## 5. Optimal Java Solution

```java
class Solution {
    public int reverse(int x) {
        int reversed = 0;
        while (x != 0) {
            int digit = x % 10;
            x /= 10;

            if (reversed > Integer.MAX_VALUE / 10
                    || (reversed == Integer.MAX_VALUE / 10 && digit > Integer.MAX_VALUE % 10)
                    || reversed < Integer.MIN_VALUE / 10
                    || (reversed == Integer.MIN_VALUE / 10 && digit < Integer.MIN_VALUE % 10)) {
                return 0;
            }
            reversed = reversed * 10 + digit;
        }
        return reversed;
    }
}
```

### Code Explanation

For positive inputs every appended digit is nonnegative, and for negative inputs every digit is nonpositive. The boundary quotients end in 364 and the last permitted digits are 7 and -8. Deriving them from `Integer` constants keeps the comparisons explicit and avoids an unsigned conversion.

## 6. Detailed Dry Run

### 6.1 Input

`x = -12034`.

### 6.2 Initial State

Remaining input -12034 and reversed value 0.

### 6.3 Execution Trace

| Remaining input | Digit | New remaining input | Reversed before | Reversed after |
| --- | --- | --- | --- | --- |
| -12034 | -4 | -1203 | 0 | -4 |
| -1203 | -3 | -120 | -4 | -43 |
| -120 | 0 | -12 | -43 | -430 |
| -12 | -2 | -1 | -430 | -4302 |
| -1 | -1 | 0 | -4302 | -43021 |

### 6.4 Final State and Output

The input is exhausted and all guards passed. The output is -43021.

## 7. Correctness Reasoning

After each safe append, the accumulator encodes precisely the consumed digits in reverse order. Java division truncates toward zero and the signed remainder recovers the removed digit. For a fixed sign, the test of the partial answer against the boundary quotient decides whether the product has room for the next digit. If the quotient matches exactly, comparison with the boundary remainder determines whether the append fits. A prefix that already exceeds the range cannot become representable after more same-sign digits. On successful exhaustion the accumulator therefore equals the required in-range value.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Zero | `0` | `0` | Skips the loop. |
| Trailing zero | `120` | `21` | A zero appended first has no numerical effect. |
| Positive overflow | `1534236469` | `0` | Trips the upper check. |
| Minimum int | `-2147483648` | `0` | Triggers the lower check without taking absolute value. |
| Near positive limit | `1463847412` | `2147483641` | Accepts a large representable reversal. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

A required digit reversal and a narrow fixed-width type call for guarded multiplication.

### 9.2 Problem-Solving Mental Model

Write the risky update and solve its bounds before computing it. Preserve the sign through extraction.

### 9.3 Key Insight to Remember

Compare against the limit's quotient and last digit before appending.

### 9.4 Common Mistakes and Pitfalls

Checking the range after multiplication is too late. `Math.abs(Integer.MIN_VALUE)` cannot produce a positive int.

### 9.5 Interviewer Expectations

Handle both signed bounds, discuss Java's negative remainder, and explain why invalid prefixes cannot recover.

### 9.6 Pattern Transfer

LeetCode 9 — Palindrome Number can avoid full reversal by comparing halves. When parsing decimal text into an int, the same pre-append bound check applies.

### 9.7 Memory Hook

Check the boundary before you times-ten and append.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(d) worst case.** For d decimal digits, pull one digit per iteration until the input is exhausted or overflow is detected.

### 10.2 Space Complexity

**O(1) auxiliary.** Only the input residue, the partial reverse and the next digit are needed. **O(1) output.** The result is a single int.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(d) worst case | For d decimal digits, pull one digit per iteration until the input is exhausted or overflow is detected. |
| Auxiliary Space | O(1) | Only the input residue, the partial reverse and the next digit are needed. |
| Output Space | O(1) | The result is a single int. |

## 11. Quick Revision Notes

- Pattern and state — signed digit extraction and guarded accumulation.
- Invariant — every saved prefix is the exact reversal of consumed digits.
- Boundary — the negative bound permits a last digit of -8 at its quotient.
- Pitfall — use a pre-check and stay in int arithmetic.
- Time O(d) worst case. Auxiliary space O(1).
- Check the boundary before you times-ten and append.

## 12. References

- [LeetCode 7 — Reverse Integer](https://leetcode.com/problems/reverse-integer/description/)
