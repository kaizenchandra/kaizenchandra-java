# LeetCode 26 — Remove Duplicates from Sorted Array

## 1. Problem Statement

Compact a sorted integer array in place so that its first k positions contain each distinct value once, in the same nondecreasing order, and return k. Cells after the valid prefix are unspecified.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 26 |
| Difficulty | Easy |
| Primary Pattern | Two Pointers |
| Supporting Patterns | In-place compaction |
| Data Structures | Integer array |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/remove-duplicates-from-sorted-array/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `[1,1,2]` | `k = 2; prefix [1,2]` | The duplicate 1 is omitted. |
| `[1,1,1]` | `k = 1; prefix [1]` | One representative remains. |

### Constraints

- `1 <= nums.length <= 30,000`.
- Values are in `[-100,100]` and are sorted in nondecreasing order.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

Duplicates form consecutive runs. The last written element is enough to tell whether the next read value starts a new run.

### 2.2 Pattern Recognition

A sorted input and an output constrained to a prefix of the same array point to a fast read pointer and a lagging write pointer.

### 2.3 Optimal Strategy

Keep the first value. For each later position, append to the output prefix only when its value differs from the last retained one.

### 2.4 Why This Approach?

The write cursor never gets ahead of the read cursor, so compaction preserves unread entries and needs no extra array.

## 3. Interview Explanation

I can use sorted order to avoid a set, because all instances of a value are next to each other. I'll keep the first element and treat the following index as the next free output slot. As I scan each remaining value, I compare it with the last value I've written. If it's equal I skip it. If it differs, it starts a new run, so I copy it into the next free slot and advance that slot. The write index can never pass the read index, which means I won't overwrite anything still needed. The output count is the final next-free index. It's one pass and uses constant extra space.

## 4. Step-by-Step Algorithm

1. Keep `nums[0]` and set the next output index `write` to 1.
2. For each index from 1 onward, compare the current value with `nums[write - 1]`.
3. On a difference, copy the value into `nums[write]` and increment `write`.
4. Return `write`.

## 5. Optimal Java Solution

```java
class Solution {
    public int removeDuplicates(int[] nums) {
        int write = 1;
        for (int read = 1; read < nums.length; read++) {
            if (nums[read] != nums[write - 1]) {
                nums[write++] = nums[read];
            }
        }
        return write;
    }
}
```

### Code Explanation

The last retained value is the current run representative. The array beyond the logical output can retain old or overwritten values.

## 6. Detailed Dry Run

### 6.1 Input

`nums = [-2,-2,0,0,1]`.

### 6.2 Initial State

Prefix `[-2]`, `write = 1`.

### 6.3 Execution Trace

| Read index | Read value | Last retained | Prefix after | Next write |
| --- | --- | --- | --- | --- |
| 1 | -2 | -2 | `[-2]` | 1 |
| 2 | 0 | -2 | `[-2,0]` | 2 |
| 3 | 0 | 0 | `[-2,0]` | 2 |
| 4 | 1 | 0 | `[-2,0,1]` | 3 |

### 6.4 Final State and Output

Return 3. The first three positions contain `[-2,0,1]`.

## 7. Correctness Reasoning

The first value is the distinct result for the first consumed element. In sorted order a duplicate of the current value can only match the last retained value. On equality the prefix already covers the input so far, and on a difference one append extends it correctly. Since the retained count never exceeds the number of values read, no append destroys any future value. At the end the prefix is the ordered set of all distinct values.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Singleton | `[5]` | `1; [5]` | No loop iteration. |
| All equal | `[0,0,0]` | `1; [0]` | Skips repeated runs. |
| All distinct | `[-100,0,100]` | `3; [-100,0,100]` | Writes may coincide with reads. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Sorted duplicates are contiguous, and the judge only observes a valid prefix length.

### 9.2 Problem-Solving Mental Model

Maintain exactly the answer for the processed prefix and ask when the next item changes it.

### 9.3 Key Insight to Remember

One retained element summarizes an entire run.

### 9.4 Common Mistakes and Pitfalls

Returning the last written index is off by one. Advancing the write cursor for duplicates leaves an invalid prefix.

### 9.5 Interviewer Expectations

Justify contiguity, the length contract, and the read/write ordering.

### 9.6 Pattern Transfer

LeetCode 27 — Remove Element also compacts in place, with a different keep predicate and freedom to reorder.

### 9.7 Memory Hook

Write only when a new run begins.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(n) worst case.** One read per element and at most one write per new distinct value.

### 10.2 Space Complexity

**O(1) auxiliary.** Two indices suffice. **O(1) additional output.** The valid result occupies the existing array prefix.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(n) worst case | One read per element and at most one write per new distinct value. |
| Auxiliary Space | O(1) | Two indices suffice. |
| Output Space | O(1) additional | The valid result occupies the existing array prefix. |

## 11. Quick Revision Notes

- Pattern and state — two-pointer run compaction.
- Invariant — the write prefix is deduplicated and sorted.
- Boundary — the guaranteed first element is always kept.
- Pitfall — return the next free index as the count.
- Time O(n) worst case. Auxiliary space O(1).
- Write only when a new run begins.

## 12. References

- [LeetCode 26 — Remove Duplicates from Sorted Array](https://leetcode.com/problems/remove-duplicates-from-sorted-array/description/)
