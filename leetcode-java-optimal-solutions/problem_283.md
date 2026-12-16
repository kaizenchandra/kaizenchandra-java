# LeetCode 283 — Move Zeroes

## 1. Problem Statement

Move every zero to the end of `nums` while preserving the relative order of all nonzero elements. Modify the original array, keep its length, and return no value. The follow-up asks about minimizing array operations.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 283 |
| Difficulty | Easy |
| Primary Pattern | Two Pointers |
| Supporting Patterns | Stable in-place compaction |
| Data Structures | Integer array |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/move-zeroes/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `[0,1,0,3,12]` | `[1,3,12,0,0]` | Nonzero elements retain their input order. |
| `[0]` | `[0]` | A correctly positioned zero stays. |

### Constraints

- `1 <= nums.length <= 10,000`. Every value is a signed 32-bit integer.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

The final array consists of the stable sequence of nonzeros followed by zeros. A write index tracks the next destination in the first sequence.

### 2.2 Pattern Recognition

In-place mutation plus preserved relative order implies a stable filter. The write pointer cannot get ahead of the read pointer because zero entries are skipped.

### 2.3 Optimal Strategy

Read left to right and place each nonzero at its next final index. Then fill the remaining suffix with zeros. Before either assignment, check whether the destination already equals the required value.

### 2.4 Why This Approach?

The method writes each destination only when its value differs from the required final value. No swaps with a moving zero are necessary.

## 3. Interview Explanation

I'll treat the final array as two parts: the nonzero elements in their original order, followed by zeros. I scan the array with a read index and keep a write index for the next nonzero destination. When I see a nonzero, I put it in that destination and advance the write index. The write index never passes the read index, so this can't damage anything I still need to read. Once I know how many nonzeros there were, I fill the rest with zeros. I can also check a destination before assigning to avoid an unnecessary write. That does linear work in total and uses constant additional space.

## 4. Step-by-Step Algorithm

1. Set write to zero and scan every original position from left to right.
2. For a nonzero value, compare it to the value at write. Assign only if it differs, then advance write.
3. After the scan, inspect each slot from write to the end. Set it to zero only if it currently holds a nonzero.

## 5. Optimal Java Solution

```java
class Solution {
    public void moveZeroes(int[] nums) {
        int write = 0;
        for (int read = 0; read < nums.length; read++) {
            int value = nums[read];
            if (value != 0) {
                if (nums[write] != value) {
                    nums[write] = value;
                }
                write++;
            }
        }

        for (int i = write; i < nums.length; i++) {
            if (nums[i] != 0) {
                nums[i] = 0;
            }
        }
    }
}
```

### Code Explanation

Each nonzero creates exactly one destination obligation. The current value is saved before writing, and every earlier write affected a strictly earlier destination. This makes the equality check safe even when read and write coincide.

## 6. Detailed Dry Run

### 6.1 Input

`nums = [0,2,2,0,3,0]`.

### 6.2 Initial State

Write 0, array unchanged.

### 6.3 Execution Trace

| Read or fill position | Value | Decision | Array after |
| --- | --- | --- | --- |
| Read 0 | 0 | Skip. | `[0,2,2,0,3,0]` |
| Read 1 | 2 | Write index 0. | `[2,2,2,0,3,0]` |
| Read 2 | 2 | Index 1 already equals 2. | `[2,2,2,0,3,0]` |
| Read 3 | 0 | Skip. | `[2,2,2,0,3,0]` |
| Read 4 | 3 | Write index 2. | `[2,2,3,0,3,0]` |
| Read 5 | 0 | Skip. | `[2,2,3,0,3,0]` |
| Fill 3,4,5 | 0,3,0 | Clear only index 4. | `[2,2,3,0,0,0]` |

### 6.4 Final State and Output

The array becomes `[2,2,3,0,0,0]`. It took three assignments, one for each position that changed.

## 7. Correctness Reasoning

Before a read the completed prefix contains exactly the earlier nonzeros in their original order. On a nonzero, adding it at write preserves that property; a skipped zero changes nothing. The write index is no larger than the read index, so future values remain intact. After the scan the unfinished suffix must consist of zeros because all nonzeros have already been assigned. Each index is handled once as a destination and is unchanged until then, so skipping equal values achieves the minimum possible number of cell assignments.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| All zero | `[0,0]` | `[0,0]` | No writes. |
| No zero | `[-1,2]` | `[-1,2]` | No writes. |
| Duplicate values | `[0,2,2,0]` | `[2,2,0,0]` | An earlier zero can be moved without rewriting an already-equal destination. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

The output must keep occurrence order among a selected subsequence.

### 9.2 Problem-Solving Mental Model

Write each survivor into its final position, then determine what every unfilled position must contain.

### 9.3 Key Insight to Remember

The read cursor collects original nonzeros while the write cursor commits their final prefix.

### 9.4 Common Mistakes and Pitfalls

Swapping zeros with the array's tail can reorder nonzeros. Leaving the suffix unchanged can leave duplicated nonzero values.

### 9.5 Interviewer Expectations

Prove the overwrite boundary and explain both linear time and the per-cell assignment count.

### 9.6 Pattern Transfer

LeetCode 27 — Remove Element also compacts with a write cursor. This task additionally requires specifying the entire suffix.

### 9.7 Memory Hook

Compact the nonzeros, then zero the unfinished suffix.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**Θ(n) worst case.** Scan n elements, then inspect only the trailing region that must contain zeros.

### 10.2 Space Complexity

**O(1) auxiliary.** The read and write cursors and current value are scalars. **O(1) additional output.** The same input array holds the output.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | Θ(n) worst case | Scan n elements, then inspect only the trailing region that must contain zeros. |
| Auxiliary Space | O(1) | The read and write cursors and current value are scalars. |
| Output Space | O(1) additional | The same input array holds the output. |

## 11. Quick Revision Notes

- Pattern and state — stable two-pointer compaction.
- Invariant — the output prefix is exactly the nonzero subsequence of the consumed input.
- Boundary — all-zero and zero-free arrays already satisfy the request.
- Pitfall — clear the trailing region.
- Time Θ(n) worst case. Auxiliary space O(1).
- Compact the nonzeros, then zero the unfinished suffix.

## 12. References

- [LeetCode 283 — Move Zeroes](https://leetcode.com/problems/move-zeroes/description/)
