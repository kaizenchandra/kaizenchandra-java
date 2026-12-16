# LeetCode 9 — Palindrome Number

## 1. Problem Statement

Given a signed 32-bit integer `x`, determine if its normal decimal representation reads identically in both directions. Negative values fail because their leading sign has no matching trailing sign. The solution uses arithmetic as requested by the no-string follow-up.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 9 |
| Difficulty | Easy |
| Primary Pattern | Mathematics and Number Theory |
| Supporting Patterns | Half reversal; digit extraction |
| Data Structures | Integer scalars |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/palindrome-number/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `121` | `true` | Its first and last digits agree around the center. |
| `10` | `false` | The final zero would need a corresponding leading zero. |

### Constraints

- `-2^31 <= x <= 2^31 - 1`. Arithmetic must safely handle any signed int, including the minimum.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

Reverse the trailing digits until the remaining prefix and reversed suffix meet in magnitude. The halves of an even palindrome match directly. In an odd palindrome, drop the central digit from the reversed suffix before comparing.

### 2.2 Pattern Recognition

Digit symmetry plus the arithmetic follow-up suggests remainder and division by ten. Reversing only half sidesteps overflow from reversing an entire 32-bit input.

### 2.3 Optimal Strategy

Reject negatives and positive values ending in zero. Peel the input's last digit and append it to a reversed accumulator while the remaining prefix is larger. Check equality both with and without the middle digit.

### 2.4 Why This Approach?

Only scalar state is needed. Even on a non-palindrome, the accumulator has at most six digits for a valid signed int, safely below the limit.

## 3. Interview Explanation

I can rule out negative inputs and positive inputs ending in zero right away. For the others I'll reverse the right half numerically. Each iteration takes the last digit from the remaining number and appends it to the reversed portion. Since the original last digit is nonzero for a positive candidate, the reversed portion grows in digit count as I go. I'll stop when the remaining prefix is no larger than the reversed portion. An even-length palindrome will have matching halves. In an odd-length palindrome, one side has the central digit, so I'll divide the reversed portion by ten before comparing that case. The approach takes time proportional to the digit count and constant storage.

## 4. Step-by-Step Algorithm

1. Return false for negative numbers and for nonzero numbers divisible by 10.
2. Set `reversedSuffix` to zero.
3. While the remaining prefix is larger, append its last digit to `reversedSuffix` and remove that digit from the prefix.
4. Return true when the remaining prefix equals the reversed suffix or equals the reversed suffix divided by ten.

## 5. Optimal Java Solution

```java
class Solution {
    public boolean isPalindrome(int x) {
        if (x < 0 || (x != 0 && x % 10 == 0)) {
            return false;
        }

        int reversedSuffix = 0;
        while (x > reversedSuffix) {
            reversedSuffix = reversedSuffix * 10 + x % 10;
            x /= 10;
        }
        return x == reversedSuffix || x == reversedSuffix / 10;
    }
}
```

### Code Explanation

The early zero check ensures that a positive candidate's reversed half keeps its digit length. The OR handles even-length and odd-length comparisons and also accepts zero.

## 6. Detailed Dry Run

### 6.1 Input

`x = 12321`.

### 6.2 Initial State

Prefix 12321, reversed suffix 0.

### 6.3 Execution Trace

| Prefix before | Reversed before | Extracted | Prefix after | Reversed after |
| --- | --- | --- | --- | --- |
| 12321 | 0 | 1 | 1232 | 1 |
| 1232 | 1 | 2 | 123 | 12 |
| 123 | 12 | 3 | 12 | 123 |

### 6.4 Final State and Output

The loop stops because 12 is below 123. The odd comparison uses `123 / 10 = 12`, so it returns true.

## 7. Correctness Reasoning

After `k` steps, the retained prefix has the untouched leading digits and the accumulator is the reverse of the last `k` digits. If a positive input has a nonzero last digit, the accumulator has exactly `k` digits. The loop cannot stop while the prefix has more digits. A true even palindrome stops at equal halves, and a true odd palindrome transfers the center digit before stopping. Conversely, direct equality reconstructs matching halves of an even number. Equality after division by ten reconstructs matching halves around the dropped digit of an odd number. Zero passes the initial and final checks.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Zero | `0` | `true` | Special case of the trailing-zero rule. |
| Negative | `-121` | `false` | The sign makes it asymmetric. |
| Even | `1221` | `true` | Compares the halves directly. |
| Trailing zero | `10` | `false` | Rejects a leading-zero illusion. |
| Large int | `2147483647` | `false` | Checks overflow-safe digit handling. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Integer digits need mirrored comparison and the full reversal can overflow an int.

### 9.2 Problem-Solving Mental Model

Ask how much of the number must be reversed to compare the two ends.

### 9.3 Key Insight to Remember

An unmatched middle digit only affects one side and can be discarded arithmetically.

### 9.4 Common Mistakes and Pitfalls

Negating `Integer.MIN_VALUE` overflows. Dividing the wrong half by ten loses a digit needed for the odd comparison.

### 9.5 Interviewer Expectations

Explain the trailing-zero rejection, stopping rule, and the two parity cases.

### 9.6 Pattern Transfer

LeetCode 7 — Reverse Integer also moves digits from one integer to another. It needs a pre-multiplication overflow guard because it reverses the full input.

### 9.7 Memory Hook

Reverse the tail until the halves meet.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(d) worst case.** With d decimal digits, the loop performs constant work per extracted digit and needs only about half the digits.

### 10.2 Space Complexity

**O(1) auxiliary.** The remaining prefix and reversed suffix are integers. **O(1) output.** The result is one boolean.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(d) worst case | With d decimal digits, the loop performs constant work per extracted digit and needs only about half the digits. |
| Auxiliary Space | O(1) | The remaining prefix and reversed suffix are integers. |
| Output Space | O(1) | The result is one boolean. |

## 11. Quick Revision Notes

- Pattern and state — decimal half reversal.
- Invariant — prefix and reversed suffix account for all original digits.
- Boundary — zero is valid, and other numbers ending in zero fail.
- Pitfall — preserve the sign check and drop only the reversed half's middle digit.
- Time O(d) worst case. Auxiliary space O(1).
- Reverse the tail until the halves meet.

## 12. References

- [LeetCode 9 — Palindrome Number](https://leetcode.com/problems/palindrome-number/description/)
