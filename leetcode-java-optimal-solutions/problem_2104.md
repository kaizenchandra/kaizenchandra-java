# LeetCode 2104 — Sum of Subarray Ranges

## 1. Problem Statement

For every nonempty contiguous subarray, compute its maximum minus its minimum. Return the sum of these ranges. Count each index interval separately and preserve the original array.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 2104 |
| Difficulty | Medium |
| Primary Pattern | Monotonic Stack |
| Supporting Patterns | Extrema contributions, duplicate tie-breaking |
| Data Structures | Reusable primitive index stack |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/sum-of-subarray-ranges/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `[1,2,3]` | `4` | The pair ranges are 1 and 1, and the whole range is 2. |
| `[1,3,3]` | `4` | Only subarrays containing both 1 and a 3 contribute. |

### Constraints

- `1 ≤ nums.length ≤ 1000`. Each value is between −10⁹ and 10⁹. The result and individual contributions may exceed signed int.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

Separate the sum over maxima from the sum over minima. Assign each subarray to one index for each extreme, then count the intervals containing any given owner via its nearest blockers.

### 2.2 Pattern Recognition

Aggregating extrema over all intervals suggests a contribution count with monotonic stacks. Repeated extreme values require a consistent asymmetry.

### 2.3 Optimal Strategy

Run one stack pass for maxima and one for minima. Pop on a greater-or-equal value for maxima, or smaller-or-equal for minima, assigning ties to the rightmost extreme. On pop, use the visible previous blocker and current next blocker to count start/end combinations.

### 2.4 Why This Approach?

A sentinel pass closes every unfinished interval, and each stack update identifies both boundaries without searching backward.

## 3. Interview Explanation

I would write the answer as the sum of every subarray maximum minus the sum of every subarray minimum. For either extreme I assign the subarray to its rightmost occurrence so duplicates are counted once. For an index to own a maximum, its left boundary comes after the previous strictly greater value and its right boundary comes before the next greater-or-equal value. The two endpoint choices are independent, so I multiply their counts by that index's value. A decreasing stack gives both blockers when an index is popped. I use the reversed comparisons for minima and subtract the totals, with long multiplication because there can be many subarrays. Each index enters and leaves the stack once in each pass, giving linear time and space.

## 4. Step-by-Step Algorithm

1. Allocate one n-entry stack and invoke the contribution helper for maxima and minima.
2. Scan indices plus one virtual final index. Pop while the current value is at least as extreme as the top or the final index was reached.
3. After a pop, take the new top as the strict previous blocker, or −1 when absent.
4. Add value times left span times right span using long arithmetic. Push each real current index.
5. Return the maximum contributions minus the minimum contributions.

## 5. Optimal Java Solution

```java
class Solution {
    public long subArrayRanges(int[] nums) {
        int[] stack = new int[nums.length];
        return contributions(nums, stack, true) - contributions(nums, stack, false);
    }

    private long contributions(int[] nums, int[] stack, boolean maximum) {
        long total = 0;
        int size = 0;
        for (int right = 0; right <= nums.length; right++) {
            while (size > 0 && (right == nums.length
                    || (maximum ? nums[stack[size - 1]] <= nums[right]
                                : nums[stack[size - 1]] >= nums[right]))) {
                int index = stack[--size];
                int left = size == 0 ? -1 : stack[size - 1];
                total += (long) nums[index] * (index - left) * (right - index);
            }
            if (right < nums.length) {
                stack[size++] = right;
            }
        }
        return total;
    }
}
```

### Code Explanation

The comparison allows equality so the next equal value overrides the earlier owner. The virtual final index is checked before accessing nums at that index.

## 6. Detailed Dry Run

### 6.1 Input

`nums=[1,3,3]`.

### 6.2 Initial State

Both passes begin with an empty stack and contribution sum zero.

### 6.3 Execution Trace

| Pass | Pops in order as (index,left blocker,right blocker) | Contributions | Total |
| --- | --- | --- | --- |
| Maxima | (0,−1,1), (1,−1,2), (2,−1,3) | 1,6,9 | 16 |
| Minima | (1,0,2), (2,0,3), (0,−1,3) | 3,6,3 | 12 |

### 6.4 Final State and Output

Return `16−12=4`.

## 7. Correctness Reasoning

A popped index is followed by the first equal-or-more-extreme value because every earlier candidate was less extreme. After it is popped, the remaining stack top is the closest previously surviving strictly more-extreme value. Any removed candidate was dominated by a nearer at-least-as-extreme index, so it cannot replace that blocker. The valid endpoints are exactly the indices between those blockers that enclose the owner. This selects the rightmost extreme of each interval uniquely, so both sums are exact and their difference is the requested total.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Singleton | `[-2]` | `0` | Same maximum and minimum. |
| All equal | `[2,2,2]` | `0` | Both contributions count the same intervals. |
| Numeric extremes | `[-1000000000,1000000000,-1000000000]` | `6000000000` | Exceeds int. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

For sum of extrema over subarrays, turn interval enumeration into counting each index's influence.

### 9.2 Problem-Solving Mental Model

Choose a unique owner for duplicates, write the corresponding nearest-boundary inequalities, then multiply the two endpoint counts.

### 9.3 Key Insight to Remember

One strict and one inclusive blocker resolve equal extremes exactly once.

### 9.4 Common Mistakes and Pitfalls

Cast before multiplication, flush both scans, and reverse the comparison consistently between extrema.

### 9.5 Interviewer Expectations

Derive the count product and explicitly handle ties and negative values.

### 9.6 Pattern Transfer

Sum of Subarray Minimums (907) uses the same contribution method for one extreme.

### 9.7 Memory Hook

Two extrema sums, one rightmost owner per interval.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(n).** In each of two passes, every index is pushed and popped once. A constant number of arrays and arithmetic operations are used per pop.

### 10.2 Space Complexity

**O(n) auxiliary.** The stack stores at most n indices, reused for maxima and minima. **O(1) output.** Return the summed range as a long.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(n) | In each of two passes, every index is pushed and popped once. A constant number of arrays and arithmetic operations are used per pop. |
| Auxiliary Space | O(n) | The stack stores at most n indices, reused for maxima and minima. |
| Output Space | O(1) | Return the summed range as a long. |

## 11. Quick Revision Notes

- Pattern is monotonic stack contribution counting.
-  Pop on equality, then read the strict previous blocker.
- Time O(n). Auxiliary space O(n).
- Two extrema sums, one rightmost owner per interval.

## 12. References

- [LeetCode 2104 — Sum of Subarray Ranges](https://leetcode.com/problems/sum-of-subarray-ranges/description/)
