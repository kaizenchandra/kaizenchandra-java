# LeetCode 88 — Merge Sorted Array

## 1. Problem Statement

The first `m` entries of `nums1` and all `n` entries of `nums2` are each sorted in nondecreasing order. Merge those values into the full `nums1` array, which has `n` spare tail positions. Its initial tail zeros are placeholders. The method returns no value and preserves `nums2`.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 88 |
| Difficulty | Easy |
| Primary Pattern | Two Pointers |
| Supporting Patterns | Backward in-place merge |
| Data Structures | Integer arrays |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/merge-sorted-array/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `[1,2,3,0,0,0], 3, [2,5,6], 3` | `nums1 = [1,2,2,3,5,6]` | Both copies of 2 survive. |
| `[0], 0, [1], 1` | `nums1 = [1]` | The destination contains only a placeholder initially. |

### Constraints

- `nums1.length == m+n`, `nums2.length == n`.
- `0 <= m,n <= 200`, `1 <= m+n <= 200`.
- Values are between `-10^9` and `10^9`. The follow-up requests `O(m+n)` time.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

The first array's reserved slots are at its back. Filling them largest-first allows writing without destroying any still-unread value.

### 2.2 Pattern Recognition

Two sorted ranges imply a merge. In-place output with slack at the right suggests walking backward and tracking the largest unplaced value from each range.

### 2.3 Optimal Strategy

Start each read cursor at its range's final real element and write from the destination's end. Continue until every second-array element has been placed. A remaining first-array prefix is already in its target slots.

### 2.4 Why This Approach?

Backward order preserves the unread prefix and avoids allocating a buffer. Each comparison resolves one output position.

## 3. Interview Explanation

I have two sorted inputs and I need the answer to end up in the first one. Its free space is at the back, so I'll fill from right to left. At each step I compare the largest remaining value in each input and write the larger one into the current output slot. Then I move the write cursor and whichever read cursor supplied the value. If the first range has run out, I copy the remaining second values. If the second range has run out, the remaining first values are already in the correct positions. This fills the result in linear worst-case time while keeping only a few indices.

## 4. Step-by-Step Algorithm

1. Set `first = m - 1`, `second = n - 1`, and `write = m + n - 1`.
2. While `second >= 0`, use the larger remaining value. Read the first array only if `first >= 0`.
3. Write the selected value at `write` and decrement that source cursor and the write cursor.
4. Stop when the second array is exhausted.

## 5. Optimal Java Solution

```java
class Solution {
    public void merge(int[] nums1, int m, int[] nums2, int n) {
        int first = m - 1;
        int second = n - 1;
        int write = m + n - 1;
        while (second >= 0) {
            if (first >= 0 && nums1[first] > nums2[second]) {
                nums1[write--] = nums1[first--];
            } else {
                nums1[write--] = nums2[second--];
            }
        }
    }
}
```

### Code Explanation

While the second cursor is valid, `write = first + second + 1` is strictly larger than `first`. A write therefore cannot overwrite an unread first-array value. Ties are resolved by pulling from the second array.

## 6. Detailed Dry Run

### 6.1 Input

`nums1 = [1,2,4,0,0,0]`, `m = 3`, `nums2 = [2,3,5]`, `n = 3`.

### 6.2 Initial State

Read cursors `(2,2)`, write cursor 5.

### 6.3 Execution Trace

| First, second | Write | Value and source | Destination after write |
| --- | --- | --- | --- |
| 2, 2 | 5 | 5 from second | `[1,2,4,0,0,5]` |
| 2, 1 | 4 | 4 from first | `[1,2,4,0,4,5]` |
| 1, 1 | 3 | 3 from second | `[1,2,4,3,4,5]` |
| 1, 0 | 2 | 2 from second on tie | `[1,2,2,3,4,5]` |

### 6.4 Final State and Output

`second = -1` and the first array is `[1,2,2,3,4,5]`.

## 7. Correctness Reasoning

The destination suffix after `write` contains the largest placed values in final order, and each input cursor points to its largest unplaced value. Initially the suffix is empty. The larger current value is the next largest globally. The cursor identity prevents overwriting unread first-array values. When second is exhausted, `write == first`, and the remaining first prefix is already sorted and in place.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| First empty | `[0], 0, [1], 1` | `[1]` | The first cursor starts at -1. |
| Second empty | `[-1], 1, [], 0` | `[-1]` | No writes are needed. |
| Valid zero | `[0,0], 1, [-1], 1` | `[-1,0]` | Real zero is distinguished by index. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

The destination aliases the first input, its unused region is the suffix, and both true ranges are sorted.

### 9.2 Problem-Solving Mental Model

Decide which write direction protects unread input. Treat the valid range lengths as the source of truth.

### 9.3 Key Insight to Remember

The safe destination slot is to the right of every unread first-array value while the second cursor is valid.

### 9.4 Common Mistakes and Pitfalls

Merging from the front can destroy input values. Filtering zeros incorrectly removes legitimate zeros in the first `m` entries.

### 9.5 Interviewer Expectations

Give the overwrite invariant and explain why the loop only checks the second cursor.

### 9.6 Pattern Transfer

LeetCode 21 — Merge Two Sorted Lists takes the smallest head each time because its output links do not require reserving unfilled array slots.

### 9.7 Memory Hook

Fill the free end with the largest remaining value.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(m + n) worst case.** Each placement consumes one element from the first m or second n values.

### 10.2 Space Complexity

**O(1) auxiliary.** Three indices are the only mutable auxiliary state. **O(1) additional output.** The caller-provided first array holds the merged output.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(m + n) worst case | Each placement consumes one element from the first m or second n values. |
| Auxiliary Space | O(1) | Three indices are the only mutable auxiliary state. |
| Output Space | O(1) additional | The caller-provided first array holds the merged output. |

## 11. Quick Revision Notes

- Pattern and state — reverse merge with two read cursors and one write cursor.
- Invariant — the destination suffix is finalized.
- Boundary — either source range may be empty.
- Pitfall — use lengths rather than zero values to detect placeholders.
- Time O(m + n) worst case. Auxiliary space O(1).
- Fill the free end with the largest remaining value.

## 12. References

- [LeetCode 88 — Merge Sorted Array](https://leetcode.com/problems/merge-sorted-array/description/)
