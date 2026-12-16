# LeetCode 410 — Split Array Largest Sum

## 1. Problem Statement

Split the nonnegative input into exactly k nonempty contiguous subarrays. Minimize the largest subarray sum among those groups and return that value. Preserve the array order and values.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 410 |
| Difficulty | Hard |
| Primary Pattern | Binary Search on Answer |
| Supporting Patterns | Greedy feasibility; contiguous partition |
| Data Structures | Array and scalar state |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/split-array-largest-sum/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `nums=[7,2,5,10,8], k=2` | 18 | Split as [7,2,5] and [10,8]. |
| `nums=[1,2,3,4,5], k=2` | 9 | The groups can be [1,2,3] and [4,5]. |

### Constraints

- `1 <= nums.length <= 1000`, values are in `[0,10^6]`, and `1 <= k <= min(50,nums.length)`.
- The total fits signed int.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

At a proposed maximum group sum, packing each group as far right as possible minimizes the number needed. If at most k groups suffice, splitting them further cannot increase any sum.

### 2.2 Pattern Recognition

A minimax partition objective over nonnegative values gives monotone feasibility as the maximum allowed sum rises.

### 2.3 Optimal Strategy

Binary search between the maximum element and total sum. For a midpoint, greedily start a new group only when appending the next element would exceed it. Accept when the number of groups is at most k.

### 2.4 Why This Approach?

Greedy checks only one traversal per candidate. Nonnegative entries and k at most n justify replacing the exact group constraint with an at-most test.

## 3. Interview Explanation

I’ll search for the smallest allowed group sum that is feasible. I can’t go below the largest element, and the total sum is always an upper bound. To test a limit, I scan the array and keep adding to the current group until the next value would push it over the limit. Then I open a new group. Because values are nonnegative, making each group as long as possible leaves the fewest groups overall. If that count is at most k, I can split a group further until I have exactly k nonempty groups, and splitting never increases a sum. This gives a monotone predicate for binary search. Each feasibility check scans the array and needs only a few variables.

## 4. Step-by-Step Algorithm

1. Compute the largest value and total sum as search bounds.
2. While the bounds differ, test their midpoint by greedily accumulating each group.
3. Start a new group if the next entry would exceed the limit. Reject as soon as the count exceeds k.
4. On failure move the lower bound past the midpoint. On success retain the midpoint as the upper bound. Return the converged limit.

## 5. Optimal Java Solution

```java
class Solution {
    public int splitArray(int[] nums, int k) {
        int low = 0;
        int high = 0;
        for (int value : nums) {
            low = Math.max(low, value);
            high += value;
        }
        while (low < high) {
            int limit = low + (high - low) / 2;
            if (fits(nums, k, limit)) {
                high = limit;
            } else {
                low = limit + 1;
            }
        }
        return low;
    }

    private boolean fits(int[] nums, int maxGroups, int limit) {
        int groups = 1;
        int sum = 0;
        for (int value : nums) {
            if (sum + value > limit) {
                if (++groups > maxGroups) {
                    return false;
                }
                sum = 0;
            }
            sum += value;
        }
        return true;
    }
}
```

### Code Explanation

There is at least one group even if all values are zero. After opening a group, add the current entry to its new running sum rather than skipping it.

## 6. Detailed Dry Run

### 6.1 Input

`nums=[7,2,5,10,8], k=2`.

### 6.2 Initial State

M=10, S=32, and search interval [10,32].

### 6.3 Execution Trace

| Bounds | Limit | Greedy sums | Update |
| --- | --- | --- | --- |
| [10,32] | 21 | 14,18 | high=21 |
| [10,21] | 15 | 14,10,8 | low=16 |
| [16,21] | 18 | 14,18 | high=18 |
| [16,18] | 17 | 14,10,8 | low=18 |

### 6.4 Final State and Output

Return 18, with the shown two-group partition.

## 7. Correctness Reasoning

For a fixed limit, the greedy first group ends no earlier than the first group of any valid alternative. Inductively, if greedy is at least as far after j groups, the unconsumed suffix of the alternative's next group still fits under the limit, since its values are nonnegative. Greedy therefore cannot lag after j+1 groups. It uses the minimum number of groups. An at-most-k feasible packing can be refined to exactly k nonempty groups because k≤n and nonnegative subgroups never increase the largest sum. The binary search retains the first feasible limit through every narrowing step.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| One group | `[4,0,8],1` | 12 | Must use the total. |
| Every position separate | `[4,0,8],3` | 8 | Largest element bound. |
| All zeros | `[0,0,0],2` | 0 | Additional nonempty groups cost nothing. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Capacity-like limits only become easier as they rise, and partition order cannot change.

### 9.2 Problem-Solving Mental Model

Prove the best feasibility test at a fixed threshold before searching across thresholds.

### 9.3 Key Insight to Remember

At most k groups can be split into exactly k without raising the maximum.

### 9.4 Common Mistakes and Pitfalls

Counting empty groups violates the partition. Requiring the greedy count to be exactly k rejects limits where fewer groups can be validly subdivided.

### 9.5 Interviewer Expectations

Explain the exact-group equivalence and why nonnegativity matters to greedy feasibility.

### 9.6 Pattern Transfer

LeetCode 1011 — Capacity To Ship Packages Within D Days uses the same ordered-capacity check but asks to finish within the day limit directly.

### 9.7 Memory Hook

Pack greedily at a fixed limit, then find the first limit that fits.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(n log(S−M+1)+n) worst case.** With n values, largest value M and sum S, initialize bounds in O(n) and check each midpoint in at most O(n).

### 10.2 Space Complexity

**O(1) auxiliary.** Track candidate limits, accumulated group sum, and group count. **O(1) output.** Return the optimum maximum sum.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(n log(S−M+1)+n) worst case | With n values, largest value M and sum S, initialize bounds in O(n) and check each midpoint in at most O(n). |
| Auxiliary Space | O(1) | Track candidate limits, accumulated group sum, and group count. |
| Output Space | O(1) | Return the optimum maximum sum. |

## 11. Quick Revision Notes

- Pattern and state — binary search over a monotone group capacity.
- Invariant — the smallest feasible bound remains in the interval.
- Boundary — all-zero arrays can have optimum zero.
- Pitfall — accept a greedy count smaller than k.
- Time O(n log(S−M+1)+n) worst case. Auxiliary space O(1).
- Pack greedily at a fixed limit, then find the first limit that fits.

## 12. References

- [LeetCode 410 — Split Array Largest Sum](https://leetcode.com/problems/split-array-largest-sum/description/)
