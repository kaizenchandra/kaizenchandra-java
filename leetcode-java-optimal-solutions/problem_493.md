# LeetCode 493 — Reverse Pairs

## 1. Problem Statement

Count pairs of indices i < j in `nums` for which `nums[i] > 2 × nums[j]`. The strict comparison applies to mathematical integers, including negative values. The selected implementation sorts the input array as a side effect.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 493 |
| Difficulty | Hard |
| Primary Pattern | Divide and Conquer |
| Supporting Patterns | Merge sort, two pointers |
| Data Structures | Shared merge buffer, recursion stack |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/reverse-pairs/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `[1,3,2,3,1]` | `2` | At indices 1 and 3, value 3 is more than twice the last value 1. |
| `[2,4,3,5,1]` | `3` | Values 4, 3, and 5 pair with the final 1. |

### Constraints

- `1 ≤ nums.length ≤ 50,000` and values span the full signed 32-bit range.
- Double a right value in `long`. At most `50,000 × 49,999 / 2 = 1,249,975,000` pairs fit in an `int`.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

A split preserves original index order across its two halves. After recursively sorting those halves, each left value qualifies against a prefix of right values. As left values increase, the qualifying prefix can only grow.

### 2.2 Pattern Recognition

An index-order inequality suggests divide and conquer because it isolates all cross pairs with i < j. The doubled right value remains monotone after sorting even across negatives, which enables one cursor.

### 2.3 Optimal Strategy

Return both information needed by each caller: the count via the method return value and the sorted interval via mutation. Count recursively within each half, scan the sorted halves to count cross pairs, and then merge them.

### 2.4 Why This Approach?

Separate counting from the merge. The threshold uses twice the right value while the merge compares actual values, and a single increasing right cursor makes cross counting linear.

## 3. Interview Explanation

I would partition the indices into two halves. Any valid pair is entirely in one half or has its first index on the left and second on the right. I recurse to count the internal pairs, and each recursive call also sorts its interval. For cross pairs, I scan left values in sorted order. The right values that satisfy twice their value being less than the current left value form a prefix of the sorted right half. As I move to a larger left value, that prefix cannot shrink, so I advance one shared right pointer and add its distance from the right half's start. I double with long arithmetic to handle signed integer extremes. Finally I merge the halves to make the same invariant available to the caller. The solution uses O(n log n) time and O(n) auxiliary space.

## 4. Step-by-Step Algorithm

1. Allocate a scratch array. Recursively count and sort the full half-open interval.
2. For a segment of length one or less, return zero. Otherwise recurse on both halves and add their counts.
3. Scan the sorted left half. For each left value, advance the right frontier past all qualifying values and add the size of its qualifying prefix.
4. Merge both sorted halves into scratch, copy the merged interval back, and return the total for the interval.

## 5. Optimal Java Solution

```java
class Solution {
    public int reversePairs(int[] nums) {
        return countAndSort(nums, new int[nums.length], 0, nums.length);
    }

    private int countAndSort(int[] nums, int[] scratch, int start, int end) {
        if (end - start <= 1) {
            return 0;
        }
        int middle = start + (end - start) / 2;
        int count = countAndSort(nums, scratch, start, middle)
                + countAndSort(nums, scratch, middle, end);
        int frontier = middle;
        for (int left = start; left < middle; left++) {
            while (frontier < end && nums[left] > 2L * nums[frontier]) {
                frontier++;
            }
            count += frontier - middle;
        }

        int left = start;
        int right = middle;
        for (int write = start; write < end; write++) {
            if (right == end || (left < middle && nums[left] <= nums[right])) {
                scratch[write] = nums[left++];
            } else {
                scratch[write] = nums[right++];
            }
        }
        System.arraycopy(scratch, start, nums, start, end - start);
        return count;
    }
}
```

### Code Explanation

Using `2L` widens multiplication before it can overflow. `frontier` starts at `middle` just once for the whole cross scan. The merge restarts two cursors at the beginnings of their halves because it has its own comparison rule.

## 6. Detailed Dry Run

### 6.1 Input

`[2,4,3,5,1]`, with intervals shown half-open.

### 6.2 Initial State

The root splits `[0,5)` at 2. Singleton intervals contribute zero and are already sorted.

```mermaid
flowchart TD
    A["[0,5): [2,4,3,5,1]"] --> B["[0,2) returns 0 and [2,4]"]
    A --> C["[2,5) returns 2 and [1,3,5]"]
    B --> D["Root counts one cross pair and returns 3"]
    C --> D
```

### 6.3 Execution Trace

| Interval | Sorted halves | Added by each left value | New cross count | Merged values |
| --- | --- | --- | --- | --- |
| [0,2) | [2], [4] | 2 adds 0 | 0 | [2,4] |
| [3,5) | [5], [1] | 5 adds 1 | 1 | [1,5] |
| [2,5) | [3], [1,5] | 3 adds 1 | 1 | [1,3,5] |
| [0,5) | [2,4], [1,3,5] | 2 adds 0; 4 adds 1 | 1 | [1,2,3,4,5] |

### 6.4 Final State and Output

Return 3. The equality `2 == 2 × 1` is excluded, while the original values 4, 3, and 5 pair with 1.

## 7. Correctness Reasoning

The subcalls count pairs within their original index ranges by induction and only permute values inside those ranges. Every cross-half comparison still represents a left original index preceding a right one. Sorted right values make each valid prefix complete, and sorted left values ensure the pointer never skips values that should become invalid. Internal and cross pairs are disjoint and cover all cases. The merge restores the sorted-interval guarantee.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Singleton | `[7]` | `0` | No distinct index pair. |
| Strict equality | `[2,1]` | `0` | Equality does not qualify. |
| Repeated negatives | `[-1,-1]` | `1` | Equal values can still qualify. |
| Integer boundaries | `[2147483647,-2147483648]` | `1` | Doubling requires long. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

The pair depends on original index order, but sorting inside separate halves preserves that order across the split.

### 9.2 Problem-Solving Mental Model

Ask how cross pairs can be counted faster if both halves are sorted. Look for a frontier monotone in the left value.

### 9.3 Key Insight to Remember

Recursive halves preserve original index order across the boundary while exposing sorted values within each side.

### 9.4 Common Mistakes and Pitfalls

Keep the inequality strict, multiply as long, and compare actual values in the merge. Reset the frontier only when handling a different interval.

### 9.5 Interviewer Expectations

Explain why sorting preserves the index condition across halves and why the threshold scan remains monotone for negative numbers.

### 9.6 Pattern Transfer

Count of Smaller Numbers After Self (315) also counts relationships between original positions through a merge, with results attributed to individual elements.

### 9.7 Memory Hook

Split by index, count by sorted value, then merge.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(n log n).** For n elements, each level scans and merges disjoint intervals totaling O(n), with O(log n) levels.

### 10.2 Space Complexity

**O(n) auxiliary.** One n-element merge buffer plus O(log n) recursion frames. **O(1) output.** Return a count; the working input is sorted in place.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(n log n) | For n elements, each level scans and merges disjoint intervals totaling O(n), with O(log n) levels. |
| Auxiliary Space | O(n) | One n-element merge buffer plus O(log n) recursion frames. |
| Output Space | O(1) | Return a count; the working input is sorted in place. |

## 11. Quick Revision Notes

- Pattern: merge-sort counting.
- Invariant: each completed segment is sorted and its count is exact.
- Use 2L and keep the test strict.
- Bounds: O(n log n) time and O(n) space.
- Hook: split by index, count by value.
- Time O(n log n). Auxiliary space O(n).
- Split by index, count by sorted value, then merge.

## 12. References

- [LeetCode 493 — Reverse Pairs](https://leetcode.com/problems/reverse-pairs/description/)
