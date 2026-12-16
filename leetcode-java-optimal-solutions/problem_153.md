# LeetCode 153 — Find Minimum in Rotated Sorted Array

## 1. Problem Statement

Find the minimum value in an array obtained by rotating an ascending array of distinct integers. Rotation by the entire length produces an ascending input. The algorithm must run in logarithmic time and preserve the array.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 153 |
| Difficulty | Medium |
| Primary Pattern | Binary Search |
| Supporting Patterns | Rotation pivot search |
| Data Structures | Scalar index bounds |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/find-minimum-in-rotated-sorted-array/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `[3,4,5,1,2]` | `1` | The minimum occurs at the rotation break. |
| `[11,13,15,17]` | `11` | A full rotation keeps the minimum first. |

### Constraints

- `1 ≤ nums.length ≤ 5000`; all values are unique and lie in `[−5000,5000]`. The original array is rotated between one and n times.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

An interval retaining the minimum can wrap around one break. Compare the midpoint with its right endpoint to detect whether the break must lie after mid.

### 2.2 Pattern Recognition

Rotated sorted order gives two internally sorted runs, and logarithmic time requires eliminating one portion after a single comparison.

### 2.3 Optimal Strategy

Maintain inclusive bounds containing the minimum. If midpoint is greater than the current rightmost value, move low past mid. Otherwise keep mid and move high there.

### 2.4 Why This Approach?

Distinct values make both branches decisive when mid is strictly below high. The same predicate works when the active range is already sorted.

## 3. Interview Explanation

I would binary search the index of the minimum. I keep an inclusive interval containing that index and compare its midpoint with the value at the right boundary. If the midpoint value is larger than the right boundary value, the order must wrap somewhere after the midpoint, so the minimum lies strictly to the right. Otherwise the midpoint and right boundary are in a sorted portion. In that case no later value in the active portion can be less than the midpoint, so I keep the midpoint and search left. The unique-value guarantee prevents an ambiguous equality while the midpoint differs from the right boundary. This reduces the interval every time. When only one position remains, its value is the minimum. Time is logarithmic with constant extra space.

## 4. Step-by-Step Algorithm

1. Set low to zero and high to the last index.
2. While low is below high, compare the midpoint value to nums[high].
3. Move low to mid+1 when it is larger. Otherwise set high to mid.
4. Return nums[low].

## 5. Optimal Java Solution

```java
class Solution {
    public int findMin(int[] nums) {
        int low = 0;
        int high = nums.length - 1;
        while (low < high) {
            int mid = low + (high - low) / 2;
            if (nums[mid] > nums[high]) {
                low = mid + 1;
            } else {
                high = mid;
            }
        }
        return nums[low];
    }
}
```

### Code Explanation

Midpoint is kept in the second branch because it might be the minimum. No comparison is needed when the range has one candidate.

## 6. Detailed Dry Run

### 6.1 Input

`nums=[5,6,7,0,1,2,4]`.

### 6.2 Initial State

Candidate indices are `[0,6]`.

### 6.3 Execution Trace

| Low | High | Mid | Compared values | New range |
| --- | --- | --- | --- | --- |
| 0 | 6 | 3 | 0 < 4 | [0,3] |
| 0 | 3 | 1 | 6 > 0 | [2,3] |
| 2 | 3 | 2 | 7 > 0 | [3,3] |

### 6.4 Final State and Output

Return `nums[3] = 0`.

## 7. Correctness Reasoning

For mid < high, a descent between their values is possible exactly when the rotation break lies in (mid,high]. Then the global minimum in the current range lies there. Otherwise the segment from mid to high is increasing, so no later position can improve on mid. Both branches keep the minimum and shrink the range, so the singleton locates it.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Singleton | `[9]` | `9` | Loop skipped. |
| Unrotated order | `[1,2,3]` | `1` | High moves left. |
| Two reversed | `[2,1]` | `1` | Low moves right. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Distinct keys, one rotation break, and a logarithmic search contract.

### 9.2 Problem-Solving Mental Model

Use the right boundary as a reference for whether the active suffix wraps.

### 9.3 Key Insight to Remember

Mid greater than high implies the pivot is strictly right of mid.

### 9.4 Common Mistakes and Pitfalls

Compare to the current high and retain mid in the otherwise branch. This comparison assumes distinct values.

### 9.5 Interviewer Expectations

Prove both candidate eliminations including an already sorted range.

### 9.6 Pattern Transfer

Search in Rotated Sorted Array (33) uses related ordering properties to locate an arbitrary target.

### 9.7 Memory Hook

Compare to right; a larger midpoint is before the pivot.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(log(n+1)).** Each comparison reduces the n-element candidate interval by approximately half. The single-element case takes constant time.

### 10.2 Space Complexity

**O(1) auxiliary.** Store two boundaries and a midpoint. **O(1) output.** Return the minimum value.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(log(n+1)) | Each comparison reduces the n-element candidate interval by approximately half. The single-element case takes constant time. |
| Auxiliary Space | O(1) | Store two boundaries and a midpoint. |
| Output Space | O(1) | Return the minimum value. |

## 11. Quick Revision Notes

- Pattern: rotated lower-bound binary search.
- Candidate range always contains the minimum.
- Unique values disambiguate direction.
- Bounds: O(log(n+1)) time and O(1) space.
- Hook: mid greater than right means go right.
- Time O(log(n+1)). Auxiliary space O(1).
- Compare to right; a larger midpoint is before the pivot.

## 12. References

- [LeetCode 153 — Find Minimum in Rotated Sorted Array](https://leetcode.com/problems/find-minimum-in-rotated-sorted-array/description/)
