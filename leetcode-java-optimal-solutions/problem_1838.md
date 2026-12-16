# LeetCode 1838 — Frequency of the Most Frequent Element

## 1. Problem Statement

One operation increments one input element by one. With at most k operations, return the largest frequency achievable for one value. Values cannot be decreased. This implementation sorts the input in place.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 1838 |
| Difficulty | Medium |
| Primary Pattern | Sliding Window |
| Supporting Patterns | Counting sort, equalization cost |
| Data Structures | Frequency array and scalar window state |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/frequency-of-the-most-frequent-element/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `[1,2,4], k=5` | `3` | Raise both smaller values to 4 at total cost 5. |
| `[1,4,8,13], k=5` | `2` | Raise 4 to 8 or 8 to 13. |

### Constraints

- `1 ≤ nums.length ≤ 100,000`; both nums[i] and k are from 1 through 100,000.
- Candidate cost can exceed int because it multiplies a value by a window length.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

An optimum can target its largest chosen original value. In sorted order, the cheapest group of a fixed size ending there is its suffix of closest lower or equal values.

### 2.2 Pattern Recognition

An increment-only budget becomes a cost constraint on sorted contiguous windows. Increasing the left bound removes a nonnegative contribution.

### 2.3 Optimal Strategy

Counting sort using the value domain. Keep a running window sum and compare `max × length − sum` with k. If too expensive, remove the leftmost value until feasible.

### 2.4 Why This Approach?

Counting sort avoids comparison sorting. Both endpoints move forward, so after sorting every group size is considered with constant amortized updates.

## 3. Interview Explanation

I would sort the values and make each right endpoint the target. In an optimal group I can choose the largest original value as the final value, because raising beyond that would spend extra operations without increasing group size. For a fixed number of elements, the cheapest ones to raise are the values closest to that target from below, which form a window ending there. I keep the window sum, so its cost is target times the window width minus that sum. When the cost exceeds k, I remove values from the left until it fits and record the largest feasible width. I use long for the arithmetic and counting sort because the original values are bounded. With that domain, the total time is linear in input plus value range.

## 4. Step-by-Step Algorithm

1. Count input values and write them back in sorted order.
2. Initialize sum, left, and best. For each right index add its value.
3. While the cost to raise the window to nums[right] exceeds k, subtract the leftmost value and advance left.
4. Update the best width and return it after scanning.

## 5. Optimal Java Solution

```java
class Solution {
    public int maxFrequency(int[] nums, int k) {
        int[] count = new int[100_001];
        for (int value : nums) {
            count[value]++;
        }
        int write = 0;
        for (int value = 1; value < count.length; value++) {
            for (int copies = count[value]; copies > 0; copies--) {
                nums[write++] = value;
            }
        }

        long sum = 0;
        int left = 0;
        int best = 0;
        for (int right = 0; right < nums.length; right++) {
            sum += nums[right];
            while ((long) nums[right] * (right - left + 1) - sum > k) {
                sum -= nums[left++];
            }
            best = Math.max(best, right - left + 1);
        }
        return best;
    }
}
```

### Code Explanation

The long cast precedes the multiplication. Sorted targets never decrease, so increasing right cannot make an earlier rejected start affordable.

## 6. Detailed Dry Run

### 6.1 Input

`nums=[1,4,8,13], k=5`.

### 6.2 Initial State

The sorted values are unchanged. Left is zero, sum zero and best zero.

### 6.3 Execution Trace

| Target | Left after shrink | Kept values | Cost | Best |
| --- | --- | --- | --- | --- |
| 1 | 0 | [1] | 0 | 1 |
| 4 | 0 | [1,4] | 3 | 2 |
| 8 | 1 | [4,8] | 4 | 2 |
| 13 | 2 | [8,13] | 5 | 2 |

### 6.4 Final State and Output

Return 2.

## 7. Correctness Reasoning

For any feasible group, lowering the target to the group's largest original value cannot raise cost. With such a target, using the closest lower values minimizes cost for any fixed cardinality, by exchanging a farther value for a nearer one. Those choices are a sorted window ending at an occurrence of the target. A start that was unaffordable remains so after the target increases and an element is appended. Shrinking therefore leaves the longest feasible window ending at each right position. The maximum over those endpoints is optimal.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| All equal | `[4,4,4],1` | `3` | No spending. |
| Exactly budget | `[1,2,4],5` | `3` | Equality accepted. |
| Cannot pair | `[1,100000],1` | `1` | Shrink to one. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Raising values only is easiest when grouping them by their largest chosen value.

### 9.2 Problem-Solving Mental Model

Express the total distance to one target with a sum times width, and maintain a valid interval.

### 9.3 Key Insight to Remember

The closest smaller values form the cheapest group of any given size.

### 9.4 Common Mistakes and Pitfalls

Use long for cost and preserve inclusive budget equality.

### 9.5 Interviewer Expectations

Prove both contiguous-optimum selection and monotone window shrinking.

### 9.6 Pattern Transfer

Minimum Operations to Reduce X to Zero (1658) also turns a global choice into a window problem.

### 9.7 Memory Hook

Sort, target the right edge, and shrink to the budget.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(n+U).** Counting sort n numbers over U=100,000 possible positive labels and scan the sorted array with monotonically advancing window endpoints.

### 10.2 Space Complexity

**O(U) auxiliary.** Use one fixed size frequency table and mutate the input order. **O(1) output.** Return the greatest frequency.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(n+U) | Counting sort n numbers over U=100,000 possible positive labels and scan the sorted array with monotonically advancing window endpoints. |
| Auxiliary Space | O(U) | Use one fixed size frequency table and mutate the input order. |
| Output Space | O(1) | Return the greatest frequency. |

## 11. Quick Revision Notes

- Pattern is bounded counting sort followed by a budget window.
- Cost equals target times width minus current sum.
- Time O(n+U). Auxiliary space O(U).
- Sort, target the right edge, and shrink to the budget.

## 12. References

- [LeetCode 1838 — Frequency of the Most Frequent Element](https://leetcode.com/problems/frequency-of-the-most-frequent-element/description/)
