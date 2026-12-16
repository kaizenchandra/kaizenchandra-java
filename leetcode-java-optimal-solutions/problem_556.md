# LeetCode 556 — Next Greater Element III

## 1. Problem Statement

Return the smallest integer greater than n that has the same multiset of decimal digits. If no such rearrangement exists within the signed 32-bit integer range, return −1.

### Problem Information

| Attribute | Details |
| --- | --- |
| LeetCode Number | 556 |
| Difficulty | Medium |
| Primary Pattern | Two Pointers |
| Supporting Patterns | Next lexicographic permutation, overflow checks |
| Data Structures | Character digit buffer |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/next-greater-element-iii/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| n = 12443322 | 13222344 | Raise the rightmost feasible pivot and minimize its suffix. |
| n = 21 | −1 | The digits are already in their greatest arrangement. |

### Constraints

- 1 ≤ n ≤ 2³¹−1. The representation has at most ten decimal digits.
- The next arrangement can exceed Integer.MAX_VALUE, so reconstruct using long.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

Keep the longest possible prefix unchanged. The first digit that must increase is just before the maximal nonincreasing suffix. Choose the smallest larger digit there and place the remaining suffix in ascending order.

### 2.2 Pattern Recognition

All permutations preserve digit count, and numeric order equals lexicographic digit order for equal length. This is the immediate successor of a multiset permutation.

### 2.3 Optimal Strategy

Scan right-to-left for a digit smaller than its right neighbor. If none exists return −1. Exchange it with the rightmost suffix digit larger than it, then reverse the suffix. Convert digits to a long and validate the int bound.

### 2.4 Why This Approach?

The suffix is already nonincreasing before and after the exchange, so reversing gives its smallest arrangement without sorting. A longer preserved prefix would make an increase impossible.

## 3. Interview Explanation

I would view this as finding the next lexicographic permutation of the decimal digits. I scan from the right to find the first place where a digit is smaller than the digit after it. Everything to its right is in descending or equal order, so there is no larger arrangement using only those suffix positions. I increase the pivot by swapping it with the smallest suffix digit that is larger than it. Because the suffix is descending, that digit is the rightmost one that qualifies. Then I reverse the remaining suffix to put it in its smallest order. Finally I rebuild the result using long and return minus one if it exceeds the maximum Java int. Each step is linear in the digit count.

## 4. Step-by-Step Algorithm

1. Convert n into a decimal character array.
2. Find the last position whose digit is smaller than the next one. Return −1 if missing.
3. Find the rightmost digit strictly larger than the pivot and exchange them.
4. Reverse all digits after the pivot using two pointers.
5. Accumulate the resulting integer in long and return it only when it fits int.

## 5. Optimal Java Solution

```java
class Solution {
    public int nextGreaterElement(int n) {
        char[] digits = Integer.toString(n).toCharArray();
        int pivot = digits.length - 2;
        while (pivot >= 0 && digits[pivot] >= digits[pivot + 1]) {
            pivot--;
        }
        if (pivot < 0) {
            return -1;
        }

        int greater = digits.length - 1;
        while (digits[greater] <= digits[pivot]) {
            greater--;
        }
        swap(digits, pivot, greater);
        for (int left = pivot + 1, right = digits.length - 1; left < right; left++, right--) {
            swap(digits, left, right);
        }

        long result = 0;
        for (char digit : digits) {
            result = result * 10 + digit - '0';
        }
        return result > Integer.MAX_VALUE ? -1 : (int) result;
    }

    private void swap(char[] digits, int first, int second) {
        char value = digits[first];
        digits[first] = digits[second];
        digits[second] = value;
    }
}
```

### Code Explanation

The replacement search begins at the final digit, and an eligible digit exists because the pivot was a strict ascent. The accumulator handles all ten-digit rearrangements without overflow.

## 6. Detailed Dry Run

### 6.1 Input

n = 12443322.

### 6.2 Initial State

The digit buffer is [1,2,4,4,3,3,2,2].

### 6.3 Execution Trace

| Stage | Indices | Result |
| --- | --- | --- |
| Find pivot | Index 1, digit 2 | Suffix 443322 is nonincreasing |
| Find replacement | Index 5, digit 3 | Smallest larger digit, rightmost match |
| Swap | 1 and 5 | "13443222" |
| Reverse suffix | 2 through 7 | "13222344" |
| Rebuild and check | All digits | 13222344 fits int |

### 6.4 Final State and Output

Return 13222344.

## 7. Correctness Reasoning

The nonincreasing suffix is its greatest possible rearrangement. Any larger permutation must change some position at or before the pivot, and changing an earlier position would give a lexicographically larger candidate than changing the pivot. At the pivot, the smallest strictly larger available digit minimizes the increase. Choosing its rightmost occurrence leaves the suffix nonincreasing after replacement: digits before the replacement are at least its old value, and those after it are at most the old pivot. Reversing then gives the minimum suffix. Thus the result is the smallest greater arrangement. If it is out of range, every other greater arrangement is too.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Minimum number | 1 | −1 | No pivot exists. |
| Two digits | 12 | 21 | One swap. |
| Duplicates | 12443322 | 13222344 | Choose the rightmost eligible replacement. |
| Overflow only | 1999999999 | −1 | The immediate next permutation exceeds int. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Look for the nearest greater arrangement using exactly the same digits.

### 9.2 Problem-Solving Mental Model

Preserve the longest possible prefix, make the smallest feasible increase, then minimize the rest.

### 9.3 Key Insight to Remember

A descending suffix has exhausted its own search space and determines the pivot.

### 9.4 Common Mistakes and Pitfalls

Use strict tests for pivot and replacement, reverse only after the pivot, and use long before checking the bound.

### 9.5 Interviewer Expectations

Explain lexicographic minimality and the out-of-range conclusion.

### 9.6 Pattern Transfer

Next-permutation logic applies to fixed-length ordered tokens with repeats as well as decimal digits.

### 9.7 Memory Hook

Increase the rightmost possible digit and sort its suffix by reversal.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**Θ(d).** Convert d digits, find the pivot and replacement, reverse the suffix, and rebuild the number.

### 10.2 Space Complexity

**O(d) auxiliary.** Store the decimal digits in an array. **O(1) output.** Return the next number or −1.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
| --- | --- | --- |
| Time Complexity | Θ(d) | Convert d digits, find the pivot and replacement, reverse the suffix, and rebuild the number. |
| Auxiliary Space | O(d) | Store the decimal digits in an array. |
| Output Space | O(1) | Return the next number or −1. |

## 11. Quick Revision Notes

- Pattern: next permutation.
- Use the last ascent and rightmost greater replacement.
- Validate the rebuilt number against Integer.MAX_VALUE.
- Θ(d) time, O(d) auxiliary space.
- Increase the rightmost possible digit and sort its suffix by reversal.

## 12. References

- [LeetCode 556 — Next Greater Element III](https://leetcode.com/problems/next-greater-element-iii/description/)
