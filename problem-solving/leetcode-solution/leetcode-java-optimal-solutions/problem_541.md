# LeetCode 541 — Reverse String II

## 1. Problem Statement

Starting at index zero, split s into blocks of up to 2k characters. Reverse the first k characters of every full block and keep its second part unchanged. In the final partial block, reverse all remaining characters if fewer than k remain, otherwise reverse just its first k. Return the resulting string.

### Problem Information

| Attribute | Details |
| --- | --- |
| LeetCode Number | 541 |
| Difficulty | Easy |
| Primary Pattern | Two Pointers |
| Supporting Patterns | Block boundaries, in-place buffer reversal |
| Data Structures | Character array |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/reverse-string-ii/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| s = "abcdefg", k = 2 | "bacdfeg" | Reverse ab and ef; keep cd and the last g. |
| s = "abc", k = 4 | "cba" | The one partial block is shorter than k. |

### Constraints

- 1 ≤ s.length ≤ 10,000 and 1 ≤ k ≤ 10,000. Characters are lowercase English letters.
- A stride of 2k and a clipped segment end handle both full and partial blocks.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

Each reversed segment begins at a multiple of 2k. Only its right endpoint needs clipping to the actual string length.

### 2.2 Pattern Recognition

The action repeats on fixed-size blocks and mutates a prefix of each. A two-pointer reversal can swap symmetric positions only in the affected segment.

### 2.3 Optimal Strategy

Copy s into a char array. For each start stepping by 2k, reverse the half-open interval [start,min(start+k,n)) by swapping inward. Return a new string from the buffer.

### 2.4 Why This Approach?

One boundary formula covers all block sizes. The distinct reversal intervals never overlap, and no intermediate substrings are needed.

## 3. Interview Explanation

I would use a character array because the input string is immutable. The blocks start at zero, two k, four k, and so on. For each block I need to reverse only its first k characters, except that the final block might contain fewer. I set the right pointer to the smaller of start plus k and the total length, minus one, and set the left pointer to the block start. I swap the two ends and move inward until they meet. Characters outside those ranges are never touched, which preserves the second half of each block. The swaps are linear in total, and the array and final string each have the original length.

## 4. Step-by-Step Algorithm

1. Copy the string into a character array.
2. Advance block starts from zero in steps of 2k.
3. For each start, set left to start and right to min(start+k,n)−1.
4. Swap the characters while left is smaller than right, then advance both pointers inward.
5. Return the converted array as a String.

## 5. Optimal Java Solution

```java
class Solution {
    public String reverseStr(String s, int k) {
        char[] buffer = s.toCharArray();
        for (int start = 0; start < buffer.length; start += 2 * k) {
            int left = start;
            int right = Math.min(start + k, buffer.length) - 1;
            while (left < right) {
                char swap = buffer[left];
                buffer[left++] = buffer[right];
                buffer[right--] = swap;
            }
        }
        return new String(buffer);
    }
}
```

### Code Explanation

The inclusive right index is clipped before subtracting one. Since every loop start is less than the length, the clipped segment always contains at least one character.

## 6. Detailed Dry Run

### 6.1 Input

s = "abcdefg", k = 2.

### 6.2 Initial State

The buffer contains "abcdefg" and block starts are 0 and 4.

### 6.3 Execution Trace

| Start | Reversed inclusive range | Characters swapped | Buffer after |
| --- | --- | --- | --- |
| 0 | 0..1 | a,b | "bacdefg" |
| 4 | 4..5 | e,f | "bacdfeg" |

### 6.4 Final State and Output

Return "bacdfeg". Positions 2,3,6 were not part of either reversed prefix.

## 7. Correctness Reasoning

A block starting at b contains indices b through min(b+2k,n)−1. The required reversed prefix has length min(k,n−b), so its final index is min(b+k,n)−1, exactly the boundary used. Swapping symmetric pairs reverses that whole prefix and no other positions. The stride visits each block once and the intervals are disjoint, proving the output meets the rule everywhere.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Single character | "a", k=1 | "a" | Zero swaps. |
| Short final block | "abc", k=4 | "cba" | Clip at the length. |
| Full blocks | "abcdefgh", k=2 | "bacdfegh" | Preserve each second half. |
| Partial second half | "abcdefg", k=2 | "bacdfeg" | Final unused suffix remains unchanged. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Look for periodic actions, disjoint blocks, and reversal at fixed offsets.

### 9.2 Problem-Solving Mental Model

Write the start and exclusive end formulas before coding the swap loop.

### 9.3 Key Insight to Remember

A clipped exclusive end handles both incomplete final blocks and full ones.

### 9.4 Common Mistakes and Pitfalls

Step by 2k rather than k, and subtract one when converting the exclusive bound to an inclusive pointer.

### 9.5 Interviewer Expectations

Explain how the same interval handles all three length cases.

### 9.6 Pattern Transfer

The same block traversal works for other transforms that modify a fixed prefix of each periodic segment.

### 9.7 Memory Hook

Step by 2k and reverse at most k.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**Θ(n).** Copy the n input characters into a buffer, swap the selected characters, then materialize the output.

### 10.2 Space Complexity

**O(n) auxiliary.** Java strings are immutable, so the working character array contains n entries. **O(n) output.** Return the transformed string.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
| --- | --- | --- |
| Time Complexity | Θ(n) | Copy the n input characters into a buffer, swap the selected characters, then materialize the output. |
| Auxiliary Space | O(n) | Java strings are immutable, so the working character array contains n entries. |
| Output Space | O(n) | Return the transformed string. |

## 11. Quick Revision Notes

- Pattern: clipped subarray reversal with two pointers.
- End is min(start+k,n)−1.
- All second-half positions keep their original characters.
- Θ(n) time, O(n) auxiliary space.
- Step by 2k and reverse at most k.

## 12. References

- [LeetCode 541 — Reverse String II](https://leetcode.com/problems/reverse-string-ii/description/)
