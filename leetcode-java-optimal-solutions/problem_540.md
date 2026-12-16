# LeetCode 540 — Single Element in a Sorted Array

## 1. Problem Statement

A sorted array contains one value exactly once and every other value exactly twice. Return the single value in logarithmic time with constant additional space. The input is preserved.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 540 |
| Difficulty | Medium |
| Primary Pattern | Binary Search |
| Supporting Patterns | Paired index alignment |
| Data Structures | Integer array |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/single-element-in-a-sorted-array/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `[1,1,2,3,3,4,4,8,8]` | `2` | All runs except 2 have length two. |
| `[3,3,7,7,10,11,11]` | `10` | Pairs shift parity after the singleton. |

### Constraints

- `1 <= nums.length <= 100,000` and `0 <= nums[i] <= 100,000`.
- The frequency condition guarantees an odd array length and exactly one singleton.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

Pairs before the singleton start at even indices, because all previous runs have length two. After the singleton the pair starts are odd. Testing an even midpoint against its next cell identifies which side contains the singleton.

### 2.2 Pattern Recognition

Sorted duplicates are adjacent, and a single missing partner shifts alignment by one. The logarithmic requirement suggests finding that change point by binary search.

### 2.3 Optimal Strategy

Maintain inclusive even bounds on the singleton index. Align each midpoint downward to even, compare it with the following element, and keep the half where the pairing rule breaks.

### 2.4 Why This Approach?

The test uses one neighboring comparison to discard half the candidate pairs. No scan or XOR pass is needed.

## 3. Interview Explanation

Before the unique value, every pair begins at an even index. At the unique value the left-to-right pairing gets shifted, so even indices at or beyond that value fail to match their next neighbor. I'll binary search a range of candidate singleton positions, forcing the midpoint down to an even index. If the midpoint equals the next value, this is a correctly aligned pair before the singleton, so I discard both positions and everything earlier. If the values differ, the singleton is at the midpoint or to its left, so I keep the midpoint as the new upper bound. When the bounds meet, I return the value there. That takes logarithmic time with constant extra storage.

## 4. Step-by-Step Algorithm

1. Set low to 0 and high to the final index, both even.
2. While low is less than high, compute a midpoint and round it down to even.
3. If the midpoint and its next neighbor agree, set low to midpoint plus 2. Otherwise set high to midpoint.
4. Return the value at the converged index.

## 5. Optimal Java Solution

```java
class Solution {
    public int singleNonDuplicate(int[] nums) {
        int low = 0;
        int high = nums.length - 1;
        while (low < high) {
            int mid = low + (high - low) / 2;
            mid -= mid % 2;
            if (nums[mid] == nums[mid + 1]) {
                low = mid + 2;
            } else {
                high = mid;
            }
        }
        return nums[low];
    }
}
```

### Code Explanation

The index of the singleton is even. The loop's midpoint is strictly below high, and even alignment guarantees that accessing `mid+1` stays inside the array.

## 6. Detailed Dry Run

### 6.1 Input

`nums = [1,1,2,3,3,4,4,8,8]`.

### 6.2 Initial State

Bounds `[0,8]`.

### 6.3 Execution Trace

| Bounds | Even midpoint | Values at mid and mid+1 | Update |
| --- | --- | --- | --- |
| `[0,8]` | 4 | 3 and 4 | High becomes 4. |
| `[0,4]` | 2 | 2 and 3 | High becomes 2. |
| `[0,2]` | 0 | 1 and 1 | Low becomes 2. |

### 6.4 Final State and Output

Bounds meet at index 2. Return the single value 2.

## 7. Correctness Reasoning

The unique occurrence lies at even index s because all earlier positions are paired. For any even midpoint below s the next value is its partner. At s the next value differs, and beyond s an even position is a pair's second element with a different successor. Thus a match certifies s≥mid+2, while a mismatch certifies s≤mid. Both updates preserve the invariant and shrink the interval until s is isolated.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Only item | `[0]` | `0` | No neighbor read. |
| First unique | `[1,2,2]` | `1` | Mismatch keeps the first slot. |
| Last unique | `[1,1,9]` | `9` | Matching pair is discarded. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Exactly two occurrences of every other value imply a parity change around the unique value.

### 9.2 Problem-Solving Mental Model

Compare pair alignment before and after the singleton and turn the change into a monotone test.

### 9.3 Key Insight to Remember

The first broken even-start pairing identifies the unique position.

### 9.4 Common Mistakes and Pitfalls

Testing an odd midpoint without aligning it reverses the meaning of equality. Moving high below a mismatch may discard the singleton.

### 9.5 Interviewer Expectations

Prove the parity rule and account for checking the next element safely.

### 9.6 Pattern Transfer

LeetCode 34 — Find First and Last Position of Element in Sorted Array likewise finds a transition by keeping the first candidate that can satisfy a boundary predicate.

### 9.7 Memory Hook

Test an even-start pair and keep the broken side.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(log n) worst case.** Each comparison eliminates roughly half the n candidate positions.

### 10.2 Space Complexity

**O(1) auxiliary.** Keep inclusive bounds and a midpoint. **O(1) output.** Return one integer value.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(log n) worst case | Each comparison eliminates roughly half the n candidate positions. |
| Auxiliary Space | O(1) | Keep inclusive bounds and a midpoint. |
| Output Space | O(1) | Return one integer value. |

## 11. Quick Revision Notes

- Pattern and state — binary search over pair starts.
- Invariant — even bounds contain the only single index.
- Boundary — the last index is even and may be the answer.
- Pitfall — include a mismatched midpoint in the left search range.
- Time O(log n) worst case. Auxiliary space O(1).
- Test an even-start pair and keep the broken side.

## 12. References

- [LeetCode 540 — Single Element in a Sorted Array](https://leetcode.com/problems/single-element-in-a-sorted-array/description/)
