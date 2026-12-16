# LeetCode 670 — Maximum Swap

## 1. Problem Statement

Given a nonnegative integer, swap at most one pair of its decimal digits. Return the largest value achievable. Swapping is optional if the original number is already maximal.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 670 |
| Difficulty | Medium |
| Primary Pattern | Greedy Algorithms |
| Supporting Patterns | Suffix maximum; lexicographic order |
| Data Structures | Decimal digit array |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/maximum-swap/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `2736` | 7236 | Swapping the first two digits gives the largest improvement. |
| `9973` | 9973 | No later digit improves an earlier digit. |

### Constraints

- `0 <= num <= 100,000,000`. There are at most nine digits, and even the largest nine-digit decimal result fits signed int.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

The earliest digit that can be increased dominates all later positions. Select the greatest digit to its right, using the rightmost occurrence so the displaced smaller digit lands as late as possible.

### 2.2 Pattern Recognition

For equal-length decimal representations, numerical order is lexicographic. This makes a leftmost feasible improvement more valuable than any later change.

### 2.3 Optimal Strategy

Scan digits from right to left. Keep the rightmost maximum seen and record a possible swap whenever the current digit is smaller. The last recorded pair supplies the leftmost improvement.

### 2.4 Why This Approach?

A single scan finds both best positions and handles repeated suffix maxima without an auxiliary last-occurrence table.

## 3. Interview Explanation

Since we’re only swapping digits, I’ll compare results in decimal order. I want to increase the earliest position I can, because that beats any improvement starting later. Once I choose that position, I should bring in the largest possible digit from its right. If there are several copies of that digit, I choose the rightmost one. That keeps the smaller digit I’m displacing as late as possible. I can find both positions by scanning from right to left, keeping the rightmost maximum and recording an improving swap every time I find one. The final record has the earliest improving position. If none exists, I return the original number.

## 4. Step-by-Step Algorithm

1. Convert the number to a character array and set the rightmost scanned maximum to the final index.
2. Scan leftward. Update the maximum only on a strict increase. If the current digit is smaller than that maximum, record its index and the maximum index.
3. Return the original number when no improving pair was recorded.
4. Otherwise swap the recorded digits and rebuild the result from left to right.

## 5. Optimal Java Solution

```java
class Solution {
    public int maximumSwap(int num) {
        char[] digits = Integer.toString(num).toCharArray();
        int maxIndex = digits.length - 1;
        int left = -1;
        int right = -1;
        for (int i = digits.length - 2; i >= 0; i--) {
            if (digits[i] > digits[maxIndex]) {
                maxIndex = i;
            } else if (digits[i] < digits[maxIndex]) {
                left = i;
                right = maxIndex;
            }
        }

        if (left < 0) {
            return num;
        }
        char saved = digits[left];
        digits[left] = digits[right];
        digits[right] = saved;
        int result = 0;
        for (char digit : digits) {
            result = 10 * result + digit - '0';
        }
        return result;
    }
}
```

### Code Explanation

Strict comparison preserves the rightmost index on equal digits. Recording again at each improving position ensures an earlier improvement overrides any candidate found to its right.

## 6. Detailed Dry Run

### 6.1 Input

`num = 1993`.

### 6.2 Initial State

Digits `[1,9,9,3]`. The maximum starts at index 3 and the swap is unset.

### 6.3 Execution Trace

| Index and digit | Suffix maximum after | Swap record |
| --- | --- | --- |
| 2, 9 | 9 at index 2 | none |
| 1, 9 | 9 at index 2 | none |
| 0, 1 | 9 at index 2 | (0,2) |

### 6.4 Final State and Output

Return 9913. Using the earlier 9 instead would yield 9193.

## 7. Correctness Reasoning

A beneficial swap must increase its left changed position. Any result that increases an earlier position is larger than all results leaving it unchanged while improving later positions. The scan saves the earliest position with a bigger suffix digit. Choosing the largest such digit maximizes that position. For two equal suffix maxima, swapping with the later one preserves the larger digit at the earlier tied position, giving the greater result. The suffix state implements both choices exactly. When no increasing swap exists, any change can only tie or decrease the value.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Repeated maximum | `1993` | 9913 | Uses the rightmost 9. |
| Already descending | `9973` | 9973 | Optional swap. |
| Zero | `0` | 0 | No pair exists. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

A fixed-length digit swap changes two positions and the earlier one dominates value comparison.

### 9.2 Problem-Solving Mental Model

Find the earliest improvable position and determine which tied donor preserves the bigger prefix after it.

### 9.3 Key Insight to Remember

Bring the highest available digit forward and send the smaller digit as far back as possible.

### 9.4 Common Mistakes and Pitfalls

Replacing the saved suffix maximum on equality loses the rightmost donor. Swapping at the first improvement found during a right-to-left scan may optimize the wrong position.

### 9.5 Interviewer Expectations

Explain both the earliest-position proof and the rightmost tie-break.

### 9.6 Pattern Transfer

LeetCode 31 — Next Permutation likewise uses lexicographic dominance to choose which position to change.

### 9.7 Memory Hook

Improve the earliest digit with the rightmost best donor.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(d) worst case.** Extract, scan, and, if necessary, rebuild d decimal digits.

### 10.2 Space Complexity

**O(d) auxiliary.** Store the digit representation and scalar positions. **O(1) output.** Return one number.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(d) worst case | Extract, scan, and, if necessary, rebuild d decimal digits. |
| Auxiliary Space | O(d) | Store the digit representation and scalar positions. |
| Output Space | O(1) | Return one number. |

## 11. Quick Revision Notes

- Pattern and state — suffix maximum and one saved swap.
- Invariant — the suffix maximum index is its rightmost occurrence.
- Boundary — an already maximal order needs no swap.
- Pitfall — keep the rightmost index on a tie.
- Time O(d) worst case. Auxiliary space O(d).
- Improve the earliest digit with the rightmost best donor.

## 12. References

- [LeetCode 670 — Maximum Swap](https://leetcode.com/problems/maximum-swap/description/)
