# LeetCode 33 — Search in Rotated Sorted Array

## 1. Problem Statement

An ascending array of distinct integers may have been cyclically rotated before it was passed to the method. Given the rotated array and a target, return the target's index in this array or -1 if absent. The required running time is logarithmic. The implementation preserves the input.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 33 |
| Difficulty | Medium |
| Primary Pattern | Binary Search |
| Supporting Patterns | Sorted-half elimination |
| Data Structures | Rotated integer array |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/search-in-rotated-sorted-array/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `[4,5,6,7,0,1,2], target = 0` | `4` | Report the position after rotation. |
| `[4,5,6,7,0,1,2], target = 3` | `-1` | The target is missing. |

### Constraints

- `1 <= nums.length <= 5000`.
- `-10,000 <= nums[i], target <= 10,000`.
- All array values are distinct and the sequence is ascending before any optional rotation.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

The array has at most one descending break. At a midpoint, at least one half is increasing without a break. Its two endpoint values describe whether the target could lie on that half.

### 2.2 Pattern Recognition

A logarithmic search requirement and a nearly sorted sequence suggest maintaining a binary-search interval. The midpoint comparison first determines where local order is safe to use.

### 2.3 Optimal Strategy

At each midpoint, first check equality, then identify a sorted half. Keep that half only when its endpoint bounds include the target value, excluding the already-tested midpoint. Otherwise keep the other half.

### 2.4 Why This Approach?

A separate pivot search is unnecessary. Each midpoint observation provides enough information to eliminate half of the current range even when the rotation point is still unknown.

## 3. Interview Explanation

A rotation leaves at most one drop in the array. So if I split my candidate range at the midpoint, at least one side is still sorted. I first check if the midpoint is the target. Then I compare the leftmost value to the midpoint value. If the left side is sorted, its endpoints tell me whether the target could be there. If it fits, I keep that side. Otherwise I can discard it. If the left side isn't sorted, I use the right side's bounds in the same way. The midpoint has already been checked, so I exclude it every time. I keep halving the search range until I find the target or run out of indices.

## 4. Step-by-Step Algorithm

1. Initialize the inclusive search range to the full input array.
2. While the range is nonempty, compute its midpoint and return it if it equals the target.
3. If the left half is sorted, keep it when `nums[low] <= target < nums[mid]`. Otherwise keep the right half.
4. If the right half is sorted, keep it when `nums[mid] < target <= nums[high]`. Otherwise keep the left half.
5. Return -1 if the bounds cross.

## 5. Optimal Java Solution

```java
class Solution {
    public int search(int[] nums, int target) {
        int low = 0;
        int high = nums.length - 1;

        while (low <= high) {
            int mid = low + (high - low) / 2;
            if (nums[mid] == target) {
                return mid;
            }

            if (nums[low] <= nums[mid]) {
                if (nums[low] <= target && target < nums[mid]) {
                    high = mid - 1;
                } else {
                    low = mid + 1;
                }
            } else if (nums[mid] < target && target <= nums[high]) {
                low = mid + 1;
            } else {
                high = mid - 1;
            }
        }
        return -1;
    }
}
```

### Code Explanation

The midpoint calculation uses the nonnegative range width, and each update excludes the already-examined midpoint. Distinct values let `nums[low] <= nums[mid]` identify a sorted left half, including the single-element case.

## 6. Detailed Dry Run

### 6.1 Input

`nums = [4,5,6,7,0,1,2]`, `target = 0`.

### 6.2 Initial State

Search range `[0,6]`.

### 6.3 Execution Trace

| Range | Midpoint and value | Sorted half | Decision |
| --- | --- | --- | --- |
| `[0,6]` | 3, 7 | Left, values 4 to 7 | 0 is outside. Keep `[4,6]`. |
| `[4,6]` | 5, 1 | Left, values 0 to 1 | 0 fits. Keep `[4,4]`. |
| `[4,4]` | 4, 0 | — | Return 4. |

### 6.4 Final State and Output

Index 4 contains the target 0.

## 7. Correctness Reasoning

If present, the target begins inside the full search range. The rotated-order property guarantees a sorted half. Any value in that half must fit the endpoint bounds, and values belonging to the other half lie outside those sorted-half bounds for distinct rotated values. Thus the range test selects a half that still contains the target if it exists. Excluding the tested midpoint reduces the interval. Equality returns the correct original position, and an empty candidate set proves absence.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Unrotated | `[0,1,2], 2` | `2` | Standard sorted order is allowed. |
| Singleton miss | `[1], 0` | `-1` | Terminates after the only index. |
| Pivot hit | `[5,6,0,1,3], 0` | `2` | Finds the smallest value at midpoint. |
| Right half sorted | `[6,7,0,1,2,3,4], 4` | `6` | Checks right endpoint inclusion. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Distinct values and at most one rotation leave one midpoint half ordered.

### 9.2 Problem-Solving Mental Model

Before choosing a direction, identify which comparison regime still works. Preserve any valid target position in the inclusive range.

### 9.3 Key Insight to Remember

A break can disrupt only one half at a time.

### 9.4 Common Mistakes and Pitfalls

Assuming all values left of midpoint are smaller ignores the rotation. Omitting equality at the outer endpoint can discard the target.

### 9.5 Interviewer Expectations

Derive both range tests and justify the distinct-values requirement.

### 9.6 Pattern Transfer

Finding the minimum of a rotated array uses the same single-break geometry, but compares against a boundary to keep the segment containing the pivot.

### 9.7 Memory Hook

Find the sorted half, then test its bounds.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(log n) worst case.** Each unsuccessful comparison removes the midpoint and one side of the surviving range of n values.

### 10.2 Space Complexity

**O(1) auxiliary.** Only the search indices and current comparisons are stored. **O(1) output.** Return an index or -1.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(log n) worst case | Each unsuccessful comparison removes the midpoint and one side of the surviving range of n values. |
| Auxiliary Space | O(1) | Only the search indices and current comparisons are stored. |
| Output Space | O(1) | Return an index or -1. |

## 11. Quick Revision Notes

- Pattern and state — binary search with an inclusive candidate range.
- Invariant — a present target remains in the range.
- Boundary — the input may be unrotated or a singleton.
- Pitfall — exclude only the tested midpoint from the sorted-half interval.
- Time O(log n) worst case. Auxiliary space O(1).
- Find the sorted half, then test its bounds.

## 12. References

- [LeetCode 33 — Search in Rotated Sorted Array](https://leetcode.com/problems/search-in-rotated-sorted-array/description/)
