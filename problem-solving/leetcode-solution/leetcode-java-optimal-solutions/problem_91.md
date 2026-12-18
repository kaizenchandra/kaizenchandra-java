# LeetCode 91 — Decode Ways

## 1. Problem Statement

Digits 1 through 26 encode letters A through Z. Count the possible ways to partition the entire digit string into valid codes. A token beginning with zero is invalid. Return zero if no complete partition exists.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 91 |
| Difficulty | Medium |
| Primary Pattern | Dynamic Programming |
| Supporting Patterns | Prefix segmentation, rolling state |
| Data Structures | Two previous counts |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/decode-ways/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `"226"` | `3` | Use 2/2/6, 22/6, or 2/26. |
| `"06"` | `0` | 06 is not the code for 6. |

### Constraints

- `1 ≤ s.length ≤ 100`. Only digits occur, and leading zeros are permitted in the input. The answer fits signed 32-bit int.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

A decoding ends in either a one-digit code or a two-digit code. Removing that code leaves a shorter prefix with independent decodings.

### 2.2 Pattern Recognition

The token vocabulary has at most two digits, which gives a prefix recurrence with only two predecessors.

### 2.3 Optimal Strategy

Let D(i) count decodings of the first i digits. Initialize D(0)=1 and D(1) by checking the first digit. Add D(i−1) when the last digit is not zero, and D(i−2) when the final pair is between 10 and 26. Cap counts at one more than the int maximum.

### 2.4 Why This Approach?

The two-state recurrence avoids recursion and keeps constant storage. Saturation preserves the guaranteed final count even if an earlier prefix has many ways.

## 3. Interview Explanation

I would count decodings of every prefix based on its final code. The last digit can stand alone unless it is zero, in which case it contributes no one-digit branch. The last two digits can be a code if their number lies from ten through twenty-six. Each branch contributes the count for the remaining prefix, and the branches are disjoint because their last codes have different lengths. I keep only two earlier counts and use one decoding for the empty prefix. A prefix can have lots of decodings even when a following zero makes the complete string invalid, so I cap counts above the largest signed integer. All updates add nonnegative values and the final answer is guaranteed below the cap. This is a linear scan with constant auxiliary space.

## 4. Step-by-Step Algorithm

1. Initialize the empty-prefix count to one and the first-character count to zero or one.
2. For each later digit, start the next count with the previous count if the digit is nonzero.
3. If the last pair represents 10 through 26, add the two-back count.
4. Cap the new count, advance both stored states, and return the final count.

## 5. Optimal Java Solution

```java
class Solution {
    public int numDecodings(String s) {
        long twoBack = 1;
        long previous = s.charAt(0) == '0' ? 0 : 1;
        long cap = (long) Integer.MAX_VALUE + 1;
        for (int i = 1; i < s.length(); i++) {
            int digit = s.charAt(i) - '0';
            int pair = 10 * (s.charAt(i - 1) - '0') + digit;
            long current = digit == 0 ? 0 : previous;
            if (pair >= 10 && pair <= 26) {
                current += twoBack;
            }
            twoBack = previous;
            previous = Math.min(current, cap);
        }
        return (int) previous;
    }
}
```

### Code Explanation

The pair is parsed directly from two characters. The cap is a long value and any sum before capping is at most twice the cap.

## 6. Detailed Dry Run

### 6.1 Input

`s="11106"`.

### 6.2 Initial State

D(0)=1 and D(1)=1.

```mermaid
flowchart TD
    A["D(i-1)"] -->|"Last digit is nonzero"| C["D(i)"]
    B["D(i-2)"] -->|"Last pair is 10 to 26"| C
```

### 6.3 Execution Trace

| Prefix | Last digit | Pair | New count |
| --- | --- | --- | --- |
| 11 | 1 gives D(1)=1 | 11 adds D(0)=1 | 2 |
| 111 | 1 gives D(2)=2 | 11 adds D(1)=1 | 3 |
| 1110 | 0 invalid | 10 adds D(2)=2 | 2 |
| 11106 | 6 gives D(4)=2 | 06 invalid | 2 |

### 6.4 Final State and Output

Return 2, for groupings 1/1/10/6 and 11/10/6.

## 7. Correctness Reasoning

Every complete decoding of a prefix uses a final valid token of length one or two. Its removal leaves a valid shorter prefix, and every decoding of that smaller prefix may append this token. Thus the counts add exactly. Capping nonnegative counts before summing and capping again equals capping the exact sum, so capped states preserve the final result below the cap.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Start with zero | `"06"` | `0` | Invalid first token. |
| Zero pairs | `"2101"` | `1` | Only 2/10/1 works. |
| Lone zero | `"0"` | `0` | First-prefix count zero. |
| Upper code | `"27"` | `1` | 27 cannot be one token. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

A segmentation count with valid token lengths one and two.

### 9.2 Problem-Solving Mental Model

Partition by the last valid token and count the prefix remaining after removal.

### 9.3 Key Insight to Remember

A zero contributes only as part of 10 or 20.

### 9.4 Common Mistakes and Pitfalls

Do not accept 06. Keep the empty prefix count at one and handle prefix counts exceeding int.

### 9.5 Interviewer Expectations

Explain both branches, zero handling, and space compression.

### 9.6 Pattern Transfer

Climbing Stairs (70) also counts one- and two-step prefix paths, without digit-dependent validity.

### 9.7 Memory Hook

Count the valid last digit and the valid last pair.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(n).** A scan of n digits uses constant work per prefix.

### 10.2 Space Complexity

**O(1) auxiliary.** Keep two previous prefix counts and one new count. **O(1) output.** Return the number of decodings.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(n) | A scan of n digits uses constant work per prefix. |
| Auxiliary Space | O(1) | Keep two previous prefix counts and one new count. |
| Output Space | O(1) | Return the number of decodings. |

## 11. Quick Revision Notes

- Pattern: rolling prefix-count DP.
- Base D(0)=1; a lone zero is invalid.
- Check two-digit values 10 through 26.
- Bounds: O(n) time and O(1) space.
- Hook: remove the last code, then count the prefix.
- Time O(n). Auxiliary space O(1).
- Count the valid last digit and the valid last pair.

## 12. References

- [LeetCode 91 — Decode Ways](https://leetcode.com/problems/decode-ways/description/)
