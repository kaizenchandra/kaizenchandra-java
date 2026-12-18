# LeetCode 80 — Remove Duplicates from Sorted Array II

## 1. Problem Statement

Given a nondecreasing array, remove extra duplicates in place so each value appears at most twice. Keep retained values in their original order. Return the length k of the valid prefix, and write those k values into the first k positions. Remaining positions are irrelevant.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 80 |
| Difficulty | Medium |
| Primary Pattern | Two Pointers |
| Supporting Patterns | Stable in-place compaction |
| Data Structures | Scalar read and write positions |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/remove-duplicates-from-sorted-array-ii/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `[1,1,1,2,2,3]` | k=5, prefix `[1,1,2,2,3]` | Remove the third 1. |
| `[0,0,1,1,1,1,2,3,3]` | k=7, prefix `[0,0,1,1,2,3,3]` | Keep two of the four 1s. |

### Constraints

- `1 ≤ nums.length ≤ 30,000`; values lie from −10,000 through 10,000.
- The input is sorted in nondecreasing order. Use constant extra space.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

In a sorted retained prefix, if the next value matches the element two retained positions back, then two copies are already present at the end.

### 2.2 Pattern Recognition

Equal values form runs in sorted input. Stable in-place filtering needs a read scan and a write position into the processed prefix.

### 2.3 Optimal Strategy

Keep a write cursor. Accept the first two values unconditionally. Later, accept a value only when it differs from the retained item at write−2.

### 2.4 Why This Approach?

Looking back two retained positions detects the limit without tracking a separate run count. Writes never move past unread input.

## 3. Interview Explanation

I would use a write pointer for the length of the valid prefix. I scan each original value from left to right. If I have written fewer than two elements, I keep it. Otherwise I compare it with the value two positions before the write pointer. Because the array is sorted, if they are equal then the last two retained values are both that same value, so keeping another would make three copies. If they differ, there are at most one retained copy at the end, so the current occurrence is safe to keep. I write it at the next position and advance only on a keep. The write pointer cannot pass the read position, and I return it as the valid length. This takes linear time and constant extra space.

## 4. Step-by-Step Algorithm

1. Begin with write equal to zero.
2. For each original value, keep it if write is below two or the value differs from nums[write−2].
3. When keeping, write into nums[write] and advance write.
4. Return write.

## 5. Optimal Java Solution

```java
class Solution {
    public int removeDuplicates(int[] nums) {
        int write = 0;
        for (int value : nums) {
            if (write < 2 || value != nums[write - 2]) {
                nums[write++] = value;
            }
        }
        return write;
    }
}
```

### Code Explanation

The enhanced for-loop reads each array element before a possible write at that position or earlier. `write-2` refers to retained data, not the original scan offset.

## 6. Detailed Dry Run

### 6.1 Input

`nums=[1,1,1,2,2,3]`.

### 6.2 Initial State

The valid prefix has length zero.

### 6.3 Execution Trace

| Read value | Compare with write−2 | Decision | Valid prefix |
| --- | --- | --- | --- |
| 1 | Not needed | Keep | [1] |
| 1 | Not needed | Keep | [1,1] |
| 1 | 1 | Skip | [1,1] |
| 2 | 1 | Keep | [1,1,2] |
| 2 | 1 | Keep | [1,1,2,2] |
| 3 | 2 | Keep | [1,1,2,2,3] |

### 6.4 Final State and Output

Return 5 with prefix `[1,1,2,2,3]`.

## 7. Correctness Reasoning

The retained prefix stays sorted and contains the first at most two copies of each value from the processed input. If the current value equals the item two back in that prefix, sortedness forces both trailing positions to equal it. Otherwise fewer than two trailing copies exist, so accepting it is valid. This preserves the invariant and keeps exactly the required number at termination.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Singleton | `[4]` | k=1, prefix `[4]` | No comparison before two items. |
| All equal | `[2,2,2,2]` | k=2, prefix `[2,2]` | Cap the run. |
| Distinct | `[-1,0,2]` | k=3, prefix `[-1,0,2]` | Keep every item. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

A sorted array plus a fixed duplicate quota permits a comparison against the compacted prefix.

### 9.2 Problem-Solving Mental Model

Use how many values have been kept, not how many have been read, to detect a full trailing run.

### 9.3 Key Insight to Remember

Looking two retained positions back is equivalent to counting two existing copies of the current label.

### 9.4 Common Mistakes and Pitfalls

Compare with write−2 rather than read−2 and leave suffix handling to the judge.

### 9.5 Interviewer Expectations

Explain why writing in-place cannot overwrite unread elements.

### 9.6 Pattern Transfer

Remove Duplicates from Sorted Array (26) uses the same compaction with a quota of one.

### 9.7 Memory Hook

Keep the next value unless it matches two retained positions back.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(n).** Each of n original values is visited once and written at most once.

### 10.2 Space Complexity

**O(1) auxiliary.** Use the input array as the result and maintain a write cursor. **O(1) additional output.** Return the valid prefix length, with the prefix stored in the input.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(n) | Each of n original values is visited once and written at most once. |
| Auxiliary Space | O(1) | Use the input array as the result and maintain a write cursor. |
| Output Space | O(1) additional | Return the valid prefix length, with the prefix stored in the input. |

## 11. Quick Revision Notes

- Pattern is stable write-pointer compaction.
- Return the prefix length, not the number removed.
- Time O(n). Auxiliary space O(1).
- Keep the next value unless it matches two retained positions back.

## 12. References

- [LeetCode 80 — Remove Duplicates from Sorted Array II](https://leetcode.com/problems/remove-duplicates-from-sorted-array-ii/description/)
