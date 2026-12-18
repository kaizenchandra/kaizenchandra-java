# LeetCode 35 — Search Insert Position

## 1. Problem Statement

Given an ascending array of distinct integers and a target, return its existing index or the index where inserting it would preserve ascending order. An insertion after every current element has index `nums.length`. Do not modify the input. The time requirement is logarithmic.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 35 |
| Difficulty | Easy |
| Primary Pattern | Binary Search |
| Supporting Patterns | Lower Bound |
| Data Structures | Sorted integer array |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/search-insert-position/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `[1,3,5,6], target=5` | `2` | The target is present. |
| `[1,3,5,6], target=2` | `1` | It belongs between 1 and 3. |

### Constraints

- `1 <= nums.length <= 10,000`. Array values and target lie in `[-10,000,10,000]`.
- Array values are distinct and sorted in ascending order.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

Both requested results are the first position whose value is at least the target, using the array length if there is no such position.

### 2.2 Pattern Recognition

A sorted array and an insertion boundary point to a lower-bound search, where equality and larger values are both on the same side of the predicate.

### 2.3 Optimal Strategy

Keep half-open bounds, discarding a midpoint and all earlier positions when it is too small. Otherwise retain it as a possible answer by setting high to mid.

### 2.4 Why This Approach?

One search computes the answer for both present and absent targets, including a virtual insertion point after the last entry.

## 3. Interview Explanation

I can express the two cases with one boundary. I want the first index whose value is greater than or equal to the target. If the value is equal, that is the target's existing position. If it's larger, insertion belongs right before it. I'll binary search a half-open interval from zero to the array length. At a midpoint below the target, everything at or before it is too small, so I advance low past it. Otherwise the midpoint could be the answer, so I move high to it. When the indices meet, they identify the insertion boundary. The array length is a valid outcome when all values are smaller. The work is logarithmic and the storage is constant.

## 4. Step-by-Step Algorithm

1. Initialize low to zero and high to the array length.
2. While low is less than high, compute the midpoint.
3. If the midpoint value is less than target, set low to mid+1. Otherwise set high to mid.
4. Return low at convergence.

## 5. Optimal Java Solution

```java
class Solution {
    public int searchInsert(int[] nums, int target) {
        int low = 0;
        int high = nums.length;
        while (low < high) {
            int mid = low + (high - low) / 2;
            if (nums[mid] < target) {
                low = mid + 1;
            } else {
                high = mid;
            }
        }
        return low;
    }
}
```

### Code Explanation

High can initially be n, but the midpoint is strictly smaller than high whenever the loop reads the array. All positions before low are known too small.

## 6. Detailed Dry Run

### 6.1 Input

`nums = [1,3,5,6], target = 2`.

### 6.2 Initial State

Bounds `[0,4)`.

### 6.3 Execution Trace

| Bounds | Midpoint value | Comparison | Update |
| --- | --- | --- | --- |
| `[0,4)` | Index 2, value 5 | 5 ≥ 2 | High = 2. |
| `[0,2)` | Index 1, value 3 | 3 ≥ 2 | High = 1. |
| `[0,1)` | Index 0, value 1 | 1 < 2 | Low = 1. |

### 6.4 Final State and Output

Return 1, where 2 belongs before 3.

## 7. Correctness Reasoning

All indices strictly below low contain values smaller than target, and all real indices at or above high contain values at least target. Initially both claims are vacuous. Sorted order makes each midpoint update preserve the relevant claim and shrink the interval. When low equals high, the boundary separates all smaller values from all remaining ones, yielding the first suitable index or n.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Insert before first | `[1], 0` | `0` | No smaller position. |
| Insert after last | `[1,3,5,6], 7` | `4` | Returned index may be n. |
| Exact first | `[1,3], 1` | `0` | Equality remains in the candidate side. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

The request combines exact search with an insertion rank and supplies sorted order.

### 9.2 Problem-Solving Mental Model

Define a single monotone predicate that describes both existing values and insertion points.

### 9.3 Key Insight to Remember

The search returns where smaller values end.

### 9.4 Common Mistakes and Pitfalls

Using a strict greater-than predicate inserts after an existing match. Starting high at the final index in a half-open search can lose an after-end answer.

### 9.5 Interviewer Expectations

Use a consistent half-open interval and show both boundary insertions.

### 9.6 Pattern Transfer

LeetCode 34 — Find First and Last Position of Element in Sorted Array uses lower and upper bounds to locate an entire block.

### 9.7 Memory Hook

Find the first value at least the target.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(log n) worst case.** The active interval of n entries is reduced by roughly half at each comparison.

### 10.2 Space Complexity

**O(1) auxiliary.** Maintain only search bounds and a midpoint. **O(1) output.** Return an index.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(log n) worst case | The active interval of n entries is reduced by roughly half at each comparison. |
| Auxiliary Space | O(1) | Maintain only search bounds and a midpoint. |
| Output Space | O(1) | Return an index. |

## 11. Quick Revision Notes

- Pattern and state — half-open binary search for a lower bound.
- Invariant — smaller values lie before low and passing values from high onward.
- Boundary — return n after the final element when appropriate.
- Pitfall — equality keeps the midpoint as a candidate.
- Time O(log n) worst case. Auxiliary space O(1).
- Find the first value at least the target.

## 12. References

- [LeetCode 35 — Search Insert Position](https://leetcode.com/problems/search-insert-position/description/)
