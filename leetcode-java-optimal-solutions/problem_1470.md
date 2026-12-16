# LeetCode 1470 — Shuffle the Array

## 1. Problem Statement

The input holds two consecutive length-n blocks: `[x1,…,xn,y1,…,yn]`. Return a new array alternating corresponding entries: `[x1,y1,…,xn,yn]`. The order within both blocks is preserved and the input is unchanged.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 1470 |
| Difficulty | Easy |
| Primary Pattern | Arrays and Strings |
| Supporting Patterns | Interleaving, index mapping |
| Data Structures | Result array |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/shuffle-the-array/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `nums=[2,5,1,3,4,7], n=3` | `[2,3,5,4,1,7]` | Pair the blocks by offset. |
| `nums=[1,2], n=1` | `[1,2]` | One pair. |

### Constraints

- `1 ≤ n ≤ 500`, `nums.length == 2n`, and every value is from 1 through 1000.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

The ith pair is located at i and n+i in the input and at 2i and 2i+1 in the result.

### 2.2 Pattern Recognition

The arrangement specifies a fixed index mapping rather than a sorting or search problem.

### 2.3 Optimal Strategy

Allocate a result of input length. Read both corresponding block entries for each offset and write them consecutively.

### 2.4 Why This Approach?

Each source entry is read exactly once and each destination is written exactly once. The output-size lower bound is linear.

## 3. Interview Explanation

I would view the input as two sequences of the same length. To interleave them, I want the entry at offset i in the first block followed by the entry at the same offset in the second block. With zero-based indices, those input positions are i and n plus i. Their output positions are two i and two i plus one. I allocate the full result, loop over the n offsets, and perform those two writes for each one. This preserves the order within both original blocks. The bounds ensure all input and result indices are valid, including the final pair. The time is linear in n, and beyond the required output I use constant space.

## 4. Step-by-Step Algorithm

1. Allocate an output array of size 2n.
2. For i from zero to n−1, write input[i] at output[2i].
3. Write input[n+i] at output[2i+1], then continue to the next pair.
4. Return the output.

## 5. Optimal Java Solution

```java
class Solution {
    public int[] shuffle(int[] nums, int n) {
        int[] result = new int[nums.length];
        for (int i = 0; i < n; i++) {
            result[2 * i] = nums[i];
            result[2 * i + 1] = nums[n + i];
        }
        return result;
    }
}
```

### Code Explanation

The second block starts at index n. Doubling i leaves one adjacent destination for its paired second-block entry.

## 6. Detailed Dry Run

### 6.1 Input

`nums=[2,5,1,3,4,7], n=3`.

### 6.2 Initial State

Both blocks have length three and the result is all zero placeholders.

### 6.3 Execution Trace

| Pair offset | Read values | Output positions | Result prefix |
| --- | --- | --- | --- |
| 0 | 2,3 | 0,1 | [2,3] |
| 1 | 5,4 | 2,3 | [2,3,5,4] |
| 2 | 1,7 | 4,5 | [2,3,5,4,1,7] |

### 6.4 Final State and Output

Return `[2,3,5,4,1,7]`.

## 7. Correctness Reasoning

After i iterations, the result prefix contains exactly the first i entries of the two blocks in pair order. The next pair is read at its matching offset and written to the next two unused slots, preserving the invariant. After n iterations, every item appears once in the requested order.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Minimum | `[1,2], n=1` | `[1,2]` | One pair. |
| Equal entries | `[1,1,1,1], n=2` | `[1,1,1,1]` | No value-dependent decisions. |
| Different blocks | `[1,2,3,4], n=2` | `[1,3,2,4]` | Verify offset n. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

A split point and alternating output order can be expressed as direct position formulas.

### 9.2 Problem-Solving Mental Model

Name the pair offset first, then derive both sources and both destinations from it.

### 9.3 Key Insight to Remember

One offset identifies the two inputs and the adjacent output pair.

### 9.4 Common Mistakes and Pitfalls

Start the second block at n and loop over n pairs, not 2n positions.

### 9.5 Interviewer Expectations

Show the last two output indices are 2n−2 and 2n−1.

### 9.6 Pattern Transfer

Rearrange Array Elements by Sign (2149) also writes two streams to alternating slots.

### 9.7 Memory Hook

Read i and n+i, write 2i and 2i+1.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(n).** Read and write the 2n values once.

### 10.2 Space Complexity

**O(1) auxiliary.** Only the loop index is needed apart from the result. **O(n) output.** The returned array contains 2n values.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(n) | Read and write the 2n values once. |
| Auxiliary Space | O(1) | Only the loop index is needed apart from the result. |
| Output Space | O(n) | The returned array contains 2n values. |

## 11. Quick Revision Notes

- Pattern is direct array placement.
- Each iteration consumes one pair.
- Time O(n). Auxiliary space O(1).
- Read i and n+i, write 2i and 2i+1.

## 12. References

- [LeetCode 1470 — Shuffle the Array](https://leetcode.com/problems/shuffle-the-array/description/)
