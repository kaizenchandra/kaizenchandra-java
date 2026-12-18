# LeetCode 81 — Search in Rotated Sorted Array II

## 1. Problem Statement

Search a nondecreasing integer array that has been rotated at an unknown pivot and may contain duplicates. Return true if target is present and false otherwise. Do not modify the input.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 81 |
| Difficulty | Medium |
| Primary Pattern | Binary Search |
| Supporting Patterns | Duplicate-aware rotated ordering |
| Data Structures | Inclusive index bounds |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/search-in-rotated-sorted-array-ii/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `nums=[2,5,6,0,0,1,2], target=0` | `true` | Either zero is a match. |
| `nums=[2,5,6,0,0,1,2], target=3` | `false` | The target does not occur. |

### Constraints

- `1 ≤ nums.length ≤ 5000`; target and entries are from −10,000 through 10,000.
- The array is a rotation of a nondecreasing sequence. The follow-up asks how duplicates affect runtime.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

One half around the midpoint is sorted unless boundary equality hides the pivot. When both ends equal the rejected midpoint, both ends can be safely discarded.

### 2.2 Pattern Recognition

Rotate-aware half selection is still possible, but repeated boundary values can erase the strict comparison that reveals which half is sorted.

### 2.3 Optimal Strategy

Test midpoint equality first. If left, mid, and right share the same rejected value, shrink both ends. Otherwise identify a sorted half and keep its range only when target fits within its value boundaries.

### 2.4 Why This Approach?

The method uses halving when exact order is distinguishable and still guarantees progress on ambiguous inputs.

## 3. Interview Explanation

I would adapt binary search to the rotated order. I first compare the midpoint directly to the target. If left, midpoint, and right all have the same value, it is possible for the pivot to be hidden on either side. Since that value did not match, I can safely discard both endpoints and continue. Otherwise I can identify a sorted half and check whether the target lies inside its inclusive outer edge and exclusive midpoint edge. If it does, I keep that half; if it does not, I keep the other half. This works until I find the target or exhaust the range. Without ambiguity it halves the search, but duplicates can force linear time in the worst case. Space is constant.

## 4. Step-by-Step Algorithm

1. Initialize an inclusive range over the full array and compare its midpoint.
2. Return true at equality, or trim both ends when all three comparison positions share the same rejected value.
3. If the left half is sorted, keep it when target is in [left value,mid value); otherwise keep the right half.
4. If the right half is sorted, keep it when target is in (mid value,right value]; otherwise keep the left half.
5. Return false when the range is empty.

## 5. Optimal Java Solution

```java
class Solution {
    public boolean search(int[] nums, int target) {
        int low = 0;
        int high = nums.length - 1;
        while (low <= high) {
            int mid = low + (high - low) / 2;
            if (nums[mid] == target) {
                return true;
            }
            if (nums[low] == nums[mid] && nums[mid] == nums[high]) {
                low++;
                high--;
            } else if (nums[low] <= nums[mid]) {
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
        return false;
    }
}
```

### Code Explanation

Checking equality before trimming makes it safe to remove repeated boundary copies. Once ambiguity is handled, testing `nums[low] <= nums[mid]` identifies a sorted left half for the range decisions.

## 6. Detailed Dry Run

### 6.1 Input

`nums=[1,1,1,3,1], target=3`.

### 6.2 Initial State

Inclusive range [0,4].

### 6.3 Execution Trace

| Low, high | Mid value | Decision | Next |
| --- | --- | --- | --- |
| 0,4 | 1 | Both ends equal midpoint, trim | [1,3] |
| 1,3 | 1 | Left sorted but 3 cannot lie in [1,1) | [3,3] |
| 3,3 | 3 | Match | Return true |

### 6.4 Final State and Output

Return true.

## 7. Correctness Reasoning

If midpoint and both endpoints have the same non-target value, trimming removes only nonmatches. Outside that case, when left value is strictly smaller than midpoint, the left half cannot contain the wrap; when it is larger, the right half is sorted. If left equals midpoint but right differs, the left half cannot wrap through a larger run and return to the same value without forcing the right endpoint to equal it as well. Thus the selected sorted half is valid for the endpoint test. The complementary half is discarded only when any matching values it might share with the selected sorted interval are already represented by that sorted side's endpoints. Each step preserves at least one match if any exists and strictly shrinks the range.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| All equal hit | `[3,3,3],3` | `true` | Midpoint checked before trimming. |
| All equal miss | `[3,3,3],2` | `false` | Worst-case ambiguity. |
| Hidden pivot | `[1,1,1,3,1],3` | `true` | Need duplicate trimming. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

A rotation may be hidden entirely inside a plateau of equal comparison values.

### 9.2 Problem-Solving Mental Model

Ask whether the ordering comparison is informative before discarding half the indices.

### 9.3 Key Insight to Remember

Trim only values already known not to match when duplicates hide the pivot.

### 9.4 Common Mistakes and Pitfalls

Check midpoint equality before shrinking and keep the exact half-open value comparisons.

### 9.5 Interviewer Expectations

Prove ambiguity handling and give an input family requiring linear work.

### 9.6 Pattern Transfer

Search in Rotated Sorted Array (33) can always choose a clear half because it has unique values.

### 9.7 Memory Hook

Find a sorted half, or safely strip duplicate boundaries.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(n) worst case.** Distinguishable halves give logarithmic shrinking, but equal boundary and midpoint values can force one-at-a-time elimination. An all-equal array can hide a single target at any position, making linear worst-case inspection necessary.

### 10.2 Space Complexity

**O(1) auxiliary.** Keep only two interval bounds and a midpoint. **O(1) output.** Return membership as boolean.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(n) worst case | Distinguishable halves give logarithmic shrinking, but equal boundary and midpoint values can force one-at-a-time elimination. An all-equal array can hide a single target at any position, making linear worst-case inspection necessary. |
| Auxiliary Space | O(1) | Keep only two interval bounds and a midpoint. |
| Output Space | O(1) | Return membership as boolean. |

## 11. Quick Revision Notes

- Pattern is duplicate-aware rotated binary search.
- The worst case is linear because repeated values can hide the pivot.
- Time O(n) worst case. Auxiliary space O(1).
- Find a sorted half, or safely strip duplicate boundaries.

## 12. References

- [LeetCode 81 — Search in Rotated Sorted Array II](https://leetcode.com/problems/search-in-rotated-sorted-array-ii/description/)
