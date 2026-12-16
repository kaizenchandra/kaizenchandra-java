# LeetCode 1929 — Concatenation of Array

## 1. Problem Statement

Return a new array consisting of nums followed immediately by a second copy of nums. Both copies preserve the original order. Leave the input unchanged.

### Problem Information

| Attribute | Details |
| --- | --- |
| LeetCode Number | 1929 |
| Difficulty | Easy |
| Primary Pattern | Arrays and Strings |
| Supporting Patterns | Direct index mapping, copying |
| Data Structures | Output integer array |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/concatenation-of-array/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| [1,2,1] | [1,2,1,1,2,1] | The repeated value remains in both copies. |
| [7] | [7,7] | Each output half has one element. |

### Constraints

- 1 ≤ nums.length ≤ 1000 and 1 ≤ nums[i] ≤ 1000.
- The doubled length is at most 2000 and fits int.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

Each input index has two known destinations: the same index in the first half and that index plus the input length in the second half.

### 2.2 Pattern Recognition

The output is an explicit duplication with fixed offsets. Direct indexing constructs it without transformations or searches.

### 2.3 Optimal Strategy

Allocate the complete array with length 2n. Scan the input and write the current value at positions i and i+n.

### 2.4 Why This Approach?

Both destination ranges are disjoint and cover the whole result. The implementation performs output-size work with no intermediate storage.

## 3. Interview Explanation

I would allocate the result at its required size of twice the input length. Then I scan the input once. Each index in the original has two destinations in the result. The first is the same index, and the second is that index plus the input length. Writing those two positions preserves order in both halves because the index increases by one on each iteration. The two ranges never overlap, and together they cover every position in the result. I do not need to change the input or allocate any intermediate arrays. The time is linear because I write two entries for each input value. The result uses linear space, with constant workspace beyond it.

## 4. Step-by-Step Algorithm

1. Read n from nums.length and allocate an array of length 2n.
2. For every index i from zero through n−1, read nums[i].
3. Write the value at both i and i+n.
4. Return the populated result.

## 5. Optimal Java Solution

```java
class Solution {
    public int[] getConcatenation(int[] nums) {
        int n = nums.length;
        int[] result = new int[2 * n];
        for (int i = 0; i < n; i++) {
            int value = nums[i];
            result[i] = value;
            result[i + n] = value;
        }
        return result;
    }
}
```

### Code Explanation

The loop reads each source value once and writes it to its two fixed destination indices. The greatest destination is 2n−1.

## 6. Detailed Dry Run

### 6.1 Input

nums=[1,3,2,1].

### 6.2 Initial State

n=4 and the new eight-element array is zeroed.

### 6.3 Execution Trace

| Input index | Input value | Destination indices | Array after writes |
| --- | --- | --- | --- |
| 0 | 1 | 0 and 4 | [1,0,0,0,1,0,0,0] |
| 1 | 3 | 1 and 5 | [1,3,0,0,1,3,0,0] |
| 2 | 2 | 2 and 6 | [1,3,2,0,1,3,2,0] |
| 3 | 1 | 3 and 7 | [1,3,2,1,1,3,2,1] |

### 6.4 Final State and Output

Return [1,3,2,1,1,3,2,1].

## 7. Correctness Reasoning

After iteration i, exactly the prefix of length i+1 has been reproduced at the start of both halves. This is true after the first pair of writes and preserved because the next two indices are the first unwritten positions in those halves. After n iterations all required positions are populated and no input location was changed.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Minimum | [7] | [7,7] | Both destinations are adjacent. |
| Repeated values | [1,2,1] | [1,2,1,1,2,1] | Preserve multiplicity and order. |
| Input boundary | 1000 copies of 1000 | 2000 copies of 1000 | Required allocation size. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Look for a fixed output multiplicity and target offset.

### 9.2 Problem-Solving Mental Model

Map each original index to all destination positions and show that the ranges cover the output.

### 9.3 Key Insight to Remember

The second copy starts exactly at offset n.

### 9.4 Common Mistakes and Pitfalls

Allocate 2n positions and do not reuse a fixed-size input array for the longer result.

### 9.5 Interviewer Expectations

State the index invariant and the output-size lower bound.

### 9.6 Pattern Transfer

The same mapping builds repeated blocks or fixed-offset concatenations in one allocation.

### 9.7 Memory Hook

Write each value at i and i+n.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**Θ(n).** Write 2n result entries, one pair for every input entry.

### 10.2 Space Complexity

**O(1) auxiliary.** Outside the result, store only the length and current index. **Θ(n) output.** The returned array has exactly 2n entries.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
| --- | --- | --- |
| Time Complexity | Θ(n) | Write 2n result entries, one pair for every input entry. |
| Auxiliary Space | O(1) | Outside the result, store only the length and current index. |
| Output Space | Θ(n) | The returned array has exactly 2n entries. |

## 11. Quick Revision Notes

- Pattern: direct output construction.
- Both halves preserve original order.
- Only the result grows with input length.
- Θ(n) time, O(1) auxiliary space.
- Write each value at i and i+n.

## 12. References

- [LeetCode 1929 — Concatenation of Array](https://leetcode.com/problems/concatenation-of-array/description/)
