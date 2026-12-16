# LeetCode 27 — Remove Element

## 1. Problem Statement

Remove all occurrences of `val` in place. Return the count k of remaining values and leave those values, with their original multiplicities, in the first k entries of `nums`. Their order may change and entries beyond k are unspecified. This implementation preserves the retained elements' relative order.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 27 |
| Difficulty | Easy |
| Primary Pattern | Two Pointers |
| Supporting Patterns | Stable compaction |
| Data Structures | Integer array |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/remove-element/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `[3,2,2,3], val=3` | `k=2; prefix [2,2]` | Both copies of 3 are discarded. |
| `[], val=0` | `k=0; empty prefix` | There is nothing to remove. |

### Constraints

- `0 <= nums.length <= 100`, `0 <= nums[i] <= 50`, and `0 <= val <= 100`.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

Compaction can write each surviving value into the next free prefix slot while leaving the yet-to-be-read suffix intact.

### 2.2 Pattern Recognition

The contract describes a filter with in-place storage and a logical length. Separate “next input” from “next output” indices.

### 2.3 Optimal Strategy

Advance the read pointer for every element. On a retained value, copy it into the write position only if different indices and then advance write.

### 2.4 Why This Approach?

There are no shifts or allocations, and the equality check avoids writing values already at their final position.

## 3. Interview Explanation

The goal is to make the first k entries hold the survivors, so I can treat the array as both a source and an output buffer. I scan with a read pointer and keep a write pointer for the next free slot. A value equal to the target is skipped. For any other value, I copy it to the write slot unless it is already there, then advance the write pointer. Since I've kept at most as many values as I've read, that write slot never comes after the read position. So the unread suffix is safe. At the end write is both the number of survivors and the boundary of the valid prefix. This is linear time and constant extra space.

## 4. Step-by-Step Algorithm

1. Initialize the next free output slot to zero.
2. Read every array position from left to right. Skip a target value.
3. If the value survives and the indices differ, copy it into the write slot. Advance the write slot for every survivor.
4. Return the final write position.

## 5. Optimal Java Solution

```java
class Solution {
    public int removeElement(int[] nums, int val) {
        int write = 0;
        for (int read = 0; read < nums.length; read++) {
            int value = nums[read];
            if (value != val) {
                if (write != read) {
                    nums[write] = value;
                }
                write++;
            }
        }
        return write;
    }
}
```

### Code Explanation

Skipping a self-copy preserves values in a correct leading prefix. The method does not need to erase the discarded suffix because the judge reads only the first returned number of cells.

## 6. Detailed Dry Run

### 6.1 Input

`nums = [0,1,2,2,3,0,4,2], val = 2`.

### 6.2 Initial State

Write index 0 and empty output prefix.

### 6.3 Execution Trace

| Read index | Value | Action | Prefix after |
| --- | --- | --- | --- |
| 0 | 0 | Keep in place | `[0]` |
| 1 | 1 | Keep in place | `[0,1]` |
| 2, 3 | 2 | Skip each | `[0,1]` |
| 4 | 3 | Copy to 2 | `[0,1,3]` |
| 5 | 0 | Copy to 3 | `[0,1,3,0]` |
| 6 | 4 | Copy to 4 | `[0,1,3,0,4]` |
| 7 | 2 | Skip | `[0,1,3,0,4]` |

### 6.4 Final State and Output

Return k=5. The prefix holds all surviving values and preserves both zeros.

## 7. Correctness Reasoning

Before each read, the output prefix contains all and only survivors from earlier positions in input order. A skipped target leaves it correct. A survivor is appended once. The write index is at most the read index since at most one value survives per input position, so the update cannot corrupt future reads. When the scan finishes, the invariant is exactly the required output contract.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| All removed | `[2,2], 2` | `0` | No copies or retained cells. |
| Nothing removed | `[0,50], 100` | `2; [0,50]` | Target can lie above the input value range. |
| Repeated survivors | `[0,1,0], 1` | `2; [0,0]` | Multiplicity is preserved. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

The first k positions matter and the removal predicate is independent for each value.

### 9.2 Problem-Solving Mental Model

Maintain the output for the consumed prefix, then prove writing into it cannot affect future inputs.

### 9.3 Key Insight to Remember

The write position counts survivors, so it never runs ahead of the read position.

### 9.4 Common Mistakes and Pitfalls

Shifting the remainder after every match adds unnecessary work. Resetting suffix values can overwrite an unread element if done while scanning.

### 9.5 Interviewer Expectations

State the valid-prefix contract and why duplicates of retained values remain.

### 9.6 Pattern Transfer

LeetCode 26 — Remove Duplicates from Sorted Array uses the same safe write pattern, with the previous retained value determining which reads survive.

### 9.7 Memory Hook

Keep the survivors in the next free prefix slot.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(n) worst case.** Visit every input element once, with at most one write per retained element.

### 10.2 Space Complexity

**O(1) auxiliary.** Only read and write positions are used. **O(1) additional output.** The existing input prefix contains the result.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(n) worst case | Visit every input element once, with at most one write per retained element. |
| Auxiliary Space | O(1) | Only read and write positions are used. |
| Output Space | O(1) additional | The existing input prefix contains the result. |

## 11. Quick Revision Notes

- Pattern and state — read index and next free output index.
- Invariant — the prefix contains exactly the processed survivors.
- Boundary — the valid prefix may be empty.
- Pitfall — move write only when a value is retained.
- Time O(n) worst case. Auxiliary space O(1).
- Keep the survivors in the next free prefix slot.

## 12. References

- [LeetCode 27 — Remove Element](https://leetcode.com/problems/remove-element/description/)
