# LeetCode 1438 — Longest Continuous Subarray With Absolute Diff Less Than or Equal to Limit

## 1. Problem Statement

Find the length of the longest nonempty contiguous subarray whose absolute difference is at most limit for every pair of values in that subarray. A singleton qualifies. The input array stays unchanged.

### Problem Information

| Attribute | Details |
| --- | --- |
| LeetCode Number | 1438 |
| Difficulty | Medium |
| Primary Pattern | Sliding Window |
| Supporting Patterns | Monotonic Queues, Two Pointers |
| Data Structures | Two primitive index deques |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/longest-continuous-subarray-with-absolute-diff-less-than-or-equal-to-limit/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| nums = [10,1,2,4,7,2], limit = 5 | 4 | The window [2,4,7,2] has extreme values differing by five. |
| nums = [4,2,2,2,4,4,2,2], limit = 0 | 3 | Only equal-value runs qualify. |

### Constraints

- 1 ≤ nums.length ≤ 100,000, 1 ≤ nums[i] ≤ 1,000,000,000, and 0 ≤ limit ≤ 1,000,000,000.
- The difference of extremes fits int. The input length favors amortized constant-time window updates.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

The largest pairwise difference in a window is its maximum minus its minimum. Both extremes can be maintained by deques that discard a candidate when a newer value is at least as strong.

### 2.2 Pattern Recognition

A condition on contiguous windows that can only get harder as the window grows suggests two pointers. The dynamic minimum and maximum are the two quantities needed to evaluate this condition.

### 2.3 Optimal Strategy

Extend the right boundary and add it to a decreasing maximum deque and an increasing minimum deque, dropping dominated suffix entries. Whenever the front values differ by too much, move the left boundary and evict an expired front. Record the longest valid window after each extension.

### 2.4 Why This Approach?

A newer value survives at least as long as an older value. If it is at least as good for the deque's extreme, the older index cannot become necessary again.

## 3. Interview Explanation

I would replace the all-pairs condition with a test of the maximum minus the minimum. That lets me use a sliding window. I keep two deques of indices, one ordered by decreasing value for the maximum and one by increasing value for the minimum. When I add a new value, I remove weaker entries from the back because the newer value is at least as good and expires later. If the difference between the front values exceeds the limit, I move the left boundary and remove an index from a deque front when it leaves the window. Once valid, the current window is the longest valid one ending at that right boundary. Each index enters and leaves each deque at most once, so the total time is linear.

## 4. Step-by-Step Algorithm

1. Initialize left and best to zero, with empty max and min deques.
2. For each right index, discard trailing max candidates at most its value and trailing min candidates at least its value.
3. Append the right index to both deques.
4. While the front difference exceeds limit, remove each deque front equal to left, then increment left.
5. Use the new valid length to update best and return it.

## 5. Optimal Java Solution

```java
class Solution {
    public int longestSubarray(int[] nums, int limit) {
        int[] maximum = new int[nums.length];
        int[] minimum = new int[nums.length];
        int maxHead = 0;
        int maxTail = 0;
        int minHead = 0;
        int minTail = 0;
        int left = 0;
        int best = 0;
        for (int right = 0; right < nums.length; right++) {
            while (maxTail > maxHead && nums[maximum[maxTail - 1]] <= nums[right]) {
                maxTail--;
            }
            maximum[maxTail++] = right;
            while (minTail > minHead && nums[minimum[minTail - 1]] >= nums[right]) {
                minTail--;
            }
            minimum[minTail++] = right;

            while (nums[maximum[maxHead]] - nums[minimum[minHead]] > limit) {
                if (maximum[maxHead] == left) {
                    maxHead++;
                }
                if (minimum[minHead] == left) {
                    minHead++;
                }
                left++;
            }
            best = Math.max(best, right - left + 1);
        }
        return best;
    }
}
```

### Code Explanation

Deque entries are indices so duplicate values expire correctly. The arrays have exclusive tails and advancing heads. Back removals never cross the head. A singleton is always valid, so contraction never empties either deque before evaluating the difference.

## 6. Detailed Dry Run

### 6.1 Input

nums = [10,1,2,4,7,2], limit = 5.

### 6.2 Initial State

Both deques are empty. left = 0 and best = 0. Deque entries are shown as index:value after contraction.

### 6.3 Execution Trace

| Right | Value | Left movement | Max deque | Min deque | Length and best |
| --- | --- | --- | --- | --- | --- |
| 0 | 10 | None | [0:10] | [0:10] | 1, 1 |
| 1 | 1 | 0→1 | [1:1] | [1:1] | 1, 1 |
| 2 | 2 | None | [2:2] | [1:1,2:2] | 2, 2 |
| 3 | 4 | None | [3:4] | [1:1,2:2,3:4] | 3, 3 |
| 4 | 7 | 1→2 | [4:7] | [2:2,3:4,4:7] | 3, 3 |
| 5 | 2 | None | [4:7,5:2] | [5:2] | 4, 4 |

### 6.4 Final State and Output

The length-four window at indices 2 through 5 has min 2 and max 7. Return 4.

## 7. Correctness Reasoning

Each deque holds active candidates for one extreme. Any removed back candidate is dominated by a newer index that will remain at least as long, and expired fronts cannot affect the current window. These rules ensure the two fronts supply the correct extreme values. As right advances, any start discarded earlier stays invalid because extending a window cannot reduce its range. During contraction the algorithm discards exactly the starts that currently fail; the first remaining start therefore gives the longest valid window ending at right. Taking the best over all right endpoints covers every feasible subarray length.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Singleton | [9], limit 0 | 1 | Contraction is unnecessary. |
| Duplicates | [4,2,2,2,4,4,2,2], limit 0 | 3 | Equal values and expiration. |
| Large values | [1,1000000000], limit 999999999 | 2 | Equality satisfies the bound. |
| Several left moves | [1,2,3,20], limit 2 | 3 | Adding the final number repeatedly shrinks the window. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Look for a longest contiguous window with a bounded range or difference across arbitrary pairs.

### 9.2 Problem-Solving Mental Model

Reduce the all-pairs predicate to extremes, then keep potential extrema by asking which older values a new index makes obsolete.

### 9.3 Key Insight to Remember

The chosen window is valid precisely when max−min ≤ limit.

### 9.4 Common Mistakes and Pitfalls

Expire by index, shrink until valid, and keep the best across all right indices.

### 9.5 Interviewer Expectations

Justify the deque dominance rule and the minimal valid left boundary for the current right endpoint.

### 9.6 Pattern Transfer

Similar deque dominance can maintain extrema in fixed-width windows or variable windows constrained by one or both extremes.

### 9.7 Memory Hook

Track both ends of the value range while moving the index window.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**Θ(n).** Each of n indices enters each deque once and leaves it at most once. The left pointer advances at most n times.

### 10.2 Space Complexity

**O(n) auxiliary.** The deques use two index arrays, and their active state can be linear in the window length. **O(1) output.** Return the maximum valid length.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
| --- | --- | --- |
| Time Complexity | Θ(n) | Each of n indices enters each deque once and leaves it at most once. The left pointer advances at most n times. |
| Auxiliary Space | O(n) | The deques use two index arrays, and their active state can be linear in the window length. |
| Output Space | O(1) | Return the maximum valid length. |

## 11. Quick Revision Notes

- Pattern: variable sliding window with two monotone index deques.
- Back eviction removes dominated candidates, and front eviction removes expired indices.
- The best length is recorded after the range becomes valid.
- Θ(n) time, O(n) auxiliary space.
- Track both ends of the value range while moving the index window.

## 12. References

- [LeetCode 1438 — Longest Continuous Subarray With Absolute Diff Less Than or Equal to Limit](https://leetcode.com/problems/longest-continuous-subarray-with-absolute-diff-less-than-or-equal-to-limit/description/)
