# LeetCode 34 — Find First and Last Position of Element in Sorted Array

## 1. Problem Statement

For a nondecreasing integer array and a target, return the first and last zero-based positions containing it. If it is absent, return `[-1,-1]`. The required runtime is logarithmic and the original array is unchanged.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 34 |
| Difficulty | Medium |
| Primary Pattern | Binary Search |
| Supporting Patterns | Lower and upper bounds |
| Data Structures | Integer array |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/find-first-and-last-position-of-element-in-sorted-array/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `[5,7,7,8,8,10], target=8` | `[3,4]` | The matching block spans those two indices. |
| `[], target=0` | `[-1,-1]` | An empty array contains no target. |

### Constraints

- `0 <= nums.length <= 100,000`.
- Values and target are in `[-10^9,10^9]`; duplicate values may occur in the sorted array.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

All equal values form a consecutive block. Its left boundary is the first value at least the target and the position after its right boundary is the first value strictly greater.

### 2.2 Pattern Recognition

Sorted input, duplicates, and a logarithmic limit indicate two monotone predicate boundaries instead of a search for an arbitrary match.

### 2.3 Optimal Strategy

Search half-open intervals for the first value at least target. If it exists and matches, search for the first strictly greater value and subtract one.

### 2.4 Why This Approach?

Each search discards half the remaining candidates. An entire array of equal target values still takes logarithmic work.

## 3. Interview Explanation

The positions of the target must form one block because the array is sorted. I'll find where that block starts by searching for the first value greater than or equal to the target. If that lands off the array or on a different value, the target is absent. Otherwise I'll find the first value strictly greater than the target, which is the end of the block as an exclusive index. Subtracting one gives the inclusive last position. I can share one binary-search routine for both comparisons. At each step, I discard the midpoint and the lower half when the predicate fails, or keep the midpoint as a possible boundary when it succeeds. Both searches take logarithmic time with constant extra space.

## 4. Step-by-Step Algorithm

1. Run the helper with a non-strict comparison to find the lower boundary.
2. When the boundary equals the length or its value differs from target, return `[-1,-1]`.
3. Run the helper with a strict comparison and subtract one for the high endpoint.
4. In each helper call, start with `[0,n)`. At each midpoint move low to mid+1 if its value is below the desired boundary predicate. Otherwise move high to mid. Return the converged index.

## 5. Optimal Java Solution

```java
class Solution {
    public int[] searchRange(int[] nums, int target) {
        int first = boundary(nums, target, false);
        if (first == nums.length || nums[first] != target) {
            return new int[] {-1, -1};
        }
        return new int[] {first, boundary(nums, target, true) - 1};
    }

    private int boundary(int[] nums, int target, boolean strict) {
        int low = 0;
        int high = nums.length;
        while (low < high) {
            int mid = low + (high - low) / 2;
            if (nums[mid] < target || (strict && nums[mid] == target)) {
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

`strict` decides whether equality belongs to the false half. Keeping high as an exclusive scanning bound allows the helper to return n as the insertion point after the last element.

## 6. Detailed Dry Run

### 6.1 Input

`nums = [5,7,7,8,8,10], target = 8`.

### 6.2 Initial State

Both helper calls start at low 0 and high 6.

### 6.3 Execution Trace

| Search | Bounds before | Mid and value | Bounds after |
| --- | --- | --- | --- |
| Lower | `[0,6)` | 3, 8 | `[0,3)` |
| Lower | `[0,3)` | 1, 7 | `[2,3)` |
| Lower | `[2,3)` | 2, 7 | Converge at 3. |
| Upper | `[0,6)` | 3, 8 | `[4,6)` |
| Upper | `[4,6)` | 5, 10 | `[4,5)` |
| Upper | `[4,5)` | 4, 8 | Converge at 5. |

### 6.4 Final State and Output

Return `[3,5-1] = [3,4]`.

## 7. Correctness Reasoning

For either monotone predicate, all indices below low fail and all indices at or above high within the array pass. The initialized bounds make both claims vacuous. A failing midpoint implies every earlier index also fails, while a passing midpoint certifies that point and every later index. Each update preserves those facts and closes the interval. At convergence the index is the first passing index or n. With both predicate variants, their index difference describes exactly the block of equal values.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Empty input | `[],0` | `[-1,-1]` | Avoid array access. |
| All equal | `[2,2,2],2` | `[0,2]` | Upper bound is n. |
| Absent interior | `[1,3],2` | `[-1,-1]` | Lower bound can exist without matching. |
| One occurrence | `[1],1` | `[0,0]` | Both endpoints coincide. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Both ends of a sorted duplicate block correspond to transitions in simple comparisons.

### 9.2 Problem-Solving Mental Model

Specify each predicate before choosing how equality affects the search update.

### 9.3 Key Insight to Remember

Search for `>= target` and `> target`.

### 9.4 Common Mistakes and Pitfalls

Stopping on midpoint equality can return an interior match. Forgetting to check the lower-bound value can report a nonexistent block.

### 9.5 Interviewer Expectations

Use a clear boundary invariant and describe insertion positions at either end.

### 9.6 Pattern Transfer

Range counting in sorted arrays often uses the difference of two insertion boundaries. LeetCode 33 searches a rotated range by identifying where sorted order applies.

### 9.7 Memory Hook

Find the start and the first position after the block.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(log(n + 2)) worst case.** Each of at most two searches halves an interval of n positions, plus constant work for validation.

### 10.2 Space Complexity

**O(1) auxiliary.** Search bounds and return indices use constant space. **O(1) output.** The result always contains two integers.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(log(n + 2)) worst case | Each of at most two searches halves an interval of n positions, plus constant work for validation. |
| Auxiliary Space | O(1) | Search bounds and return indices use constant space. |
| Output Space | O(1) | The result always contains two integers. |

## 11. Quick Revision Notes

- Pattern and state — two first-true boundary searches.
- Invariant — indices before low fail and indices from high onward pass.
- Boundary — an insertion point can equal the array length.
- Pitfall — the upper-bound equality case must move right.
- Time O(log(n + 2)) worst case. Auxiliary space O(1).
- Find the start and the first position after the block.

## 12. References

- [LeetCode 34 — Find First and Last Position of Element in Sorted Array](https://leetcode.com/problems/find-first-and-last-position-of-element-in-sorted-array/description/)
