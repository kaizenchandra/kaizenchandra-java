# LeetCode 31 — Next Permutation

## 1. Problem Statement

Replace the array with the lexicographically next rearrangement of the same values. If it is already the last permutation, replace it with the ascending permutation. Mutate the array in place using constant additional memory. Equal values are indistinguishable.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 31 |
| Difficulty | Medium |
| Primary Pattern | Two Pointers |
| Supporting Patterns | Lexicographic order; suffix reversal |
| Data Structures | Integer array |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/next-permutation/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `[1,2,3]` | `[1,3,2]` | The last two positions can be increased first. |
| `[3,2,1]` | `[1,2,3]` | The maximal ordering wraps to the minimal one. |

### Constraints

- `1 <= nums.length <= 100`, `0 <= nums[i] <= 100`.
- The in-place and constant-space requirements favor a suffix transformation.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

A nonincreasing suffix is already its greatest arrangement. The rightmost value before it that can be increased is the last possible pivot. Increase it as little as possible and then make the remainder ascending.

### 2.2 Pattern Recognition

“Next lexicographically” requires the longest unchanged prefix, followed by the smallest increase and smallest possible suffix.

### 2.3 Optimal Strategy

Find the rightmost ascent. Swap its left endpoint with the rightmost suffix value strictly greater than it. Reverse the now nonincreasing suffix. When there is no ascent, reverse the whole array.

### 2.4 Why This Approach?

The suffix is already in the order needed for a reverse scan and subsequent reversal. No sort or permutation table is required.

## 3. Interview Explanation

To find the immediate next ordering, I want to change the latest position possible. I scan backward past the nonincreasing suffix, since rearranging that suffix alone cannot make the array larger. The position just before it is my pivot. I replace the pivot with the smallest suffix value that is strictly larger. Because the suffix is nonincreasing, that eligible value is the first one I find from the right. The suffix is still nonincreasing after the swap, so reversing it gives the smallest suffix for my new prefix. If there's no pivot, the entire array is maximal and the same reversal wraps it to ascending order. The work is linear with constant extra space.

## 4. Step-by-Step Algorithm

1. Scan from the penultimate position leftward while the current value is greater than or equal to the following one.
2. If a pivot remains, scan from the final slot to the rightmost value strictly greater than the pivot and swap them.
3. Reverse all entries strictly after the pivot using inward-moving pointers. With pivot -1 that reverses the entire array.

## 5. Optimal Java Solution

```java
class Solution {
    public void nextPermutation(int[] nums) {
        int pivot = nums.length - 2;
        while (pivot >= 0 && nums[pivot] >= nums[pivot + 1]) {
            pivot--;
        }
        if (pivot >= 0) {
            int successor = nums.length - 1;
            while (nums[successor] <= nums[pivot]) {
                successor--;
            }
            swap(nums, pivot, successor);
        }

        for (int left = pivot + 1, right = nums.length - 1; left < right; left++, right--) {
            swap(nums, left, right);
        }
    }

    private void swap(int[] nums, int first, int second) {
        int value = nums[first];
        nums[first] = nums[second];
        nums[second] = value;
    }
}
```

### Code Explanation

Both strictness rules are important with repeated values. The scan accepts equality into the maximal suffix, and the successor must exceed the pivot to produce a genuinely later permutation.

## 6. Detailed Dry Run

### 6.1 Input

`nums = [1,3,5,5,4,3]`.

### 6.2 Initial State

Pivot scan begins at index 4, with no mutation yet.

### 6.3 Execution Trace

| Phase | Positions | Decision | Array after |
| --- | --- | --- | --- |
| Find pivot | 4, 3, 2, then 1 | The first ascent found from the right is 3 to 5. | `[1,3,5,5,4,3]` |
| Find and swap successor | Pivot 1, successor 4 | Skip final 3, choose 4, swap. | `[1,4,5,5,3,3]` |
| Reverse suffix | 2 with 5 | Swap. | `[1,4,3,5,3,5]` |
| Reverse suffix | 3 with 4 | Swap. | `[1,4,3,3,5,5]` |

### 6.4 Final State and Output

The next permutation is `[1,4,3,3,5,5]`.

## 7. Correctness Reasoning

A descending-order suffix is its lexicographic maximum. Therefore a larger permutation retaining the preceding prefix must first increase the pivot, if it exists. The rightmost larger suffix value is the smallest possible increase. After swapping, values to its left in the suffix are at least the replacement value, and values to its right are at most the old pivot. Thus the suffix remains nonincreasing. Reversing it produces the smallest suffix for the new prefix, so no permutation lies between the original and the result. Without a pivot, the whole input is maximal and reversal yields the required minimum.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Singleton | `[1]` | `[1]` | No pivot or swaps. |
| Ascending | `[1,2,3]` | `[1,3,2]` | Pivot is next to the last slot. |
| All equal | `[2,2,2]` | `[2,2,2]` | Wrap leaves the same values. |
| Duplicate pivot | `[1,5,1]` | `[5,1,1]` | A successor equal to the pivot would fail. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Lexicographic order gives priority to changing the rightmost feasible position first.

### 9.2 Problem-Solving Mental Model

Locate the suffix that can no longer increase. Then perform exactly the smallest change before it.

### 9.3 Key Insight to Remember

The immediate next ordering uses the rightmost possible pivot and the least larger successor.

### 9.4 Common Mistakes and Pitfalls

Swapping with the largest suffix value can skip permutations. Forgetting to reverse the suffix leaves it at the wrong extreme.

### 9.5 Interviewer Expectations

Explain why a simple reversal suffices and what happens when the pivot does not exist.

### 9.6 Pattern Transfer

Lexicographic enumeration can repeatedly apply this successor operation to generate distinct orderings even when values repeat.

### 9.7 Memory Hook

Find the ascent, bump its pivot minimally, reverse the tail.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(n) worst case.** Pivot search, successor search and reversal each visit at most n positions.

### 10.2 Space Complexity

**O(1) auxiliary.** Only indices and swap values are stored. **O(1) additional output.** Mutate the original array.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(n) worst case | Pivot search, successor search and reversal each visit at most n positions. |
| Auxiliary Space | O(1) | Only indices and swap values are stored. |
| Output Space | O(1) additional | Mutate the original array. |

## 11. Quick Revision Notes

- Pattern and state — rightmost pivot and two-pointer suffix reversal.
- Invariant — the suffix before reversal is nonincreasing.
- Boundary — no pivot means wrap to ascending order.
- Pitfall — choose a strictly larger successor.
- Time O(n) worst case. Auxiliary space O(1).
- Find the ascent, bump its pivot minimally, reverse the tail.

## 12. References

- [LeetCode 31 — Next Permutation](https://leetcode.com/problems/next-permutation/description/)
