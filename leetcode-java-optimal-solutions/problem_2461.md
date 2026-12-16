# LeetCode 2461 — Maximum Sum of Distinct Subarrays With Length K

## 1. Problem Statement

Among contiguous subarrays of length exactly k whose values are all distinct, return the maximum sum. Return zero if no such window exists. Preserve the input.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 2461 |
| Difficulty | Medium |
| Primary Pattern | Sliding Window |
| Supporting Patterns | Direct-address frequency counting, rolling sum |
| Data Structures | Frequency table and scalar counters |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/maximum-sum-of-distinct-subarrays-with-length-k/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `nums=[1,5,4,2,9,9,9], k=3` | `15` | [4,2,9] is the maximum valid window. |
| `nums=[4,4,4], k=3` | `0` | No distinct length-three window. |

### Constraints

- `1 ≤ k ≤ nums.length ≤ 100,000`; values are from 1 through 100,000.
- A sum may be much larger than 2³¹−1.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

Adjacent length-k windows differ by just one outgoing and one incoming element. Maintain their sum and the number of distinct values incrementally.

### 2.2 Pattern Recognition

“Subarray of length k” defines a fixed sliding window. A window is all distinct precisely when its distinct count equals k.

### 2.3 Optimal Strategy

Use a bounded primitive frequency array. Evict the element k positions back before adding each new element, updating distinct count on frequency transitions between zero and one. Use long for sums.

### 2.4 Why This Approach?

Every update takes constant time, and no window contents need to be scanned again or sorted.

## 3. Interview Explanation

I would use a fixed sliding window because every candidate has length k. As I move the right edge, I subtract the element that leaves and add the new one, keeping the current sum in a long. I also track how many values have positive frequency. When a value's count goes from zero to one, I increase distinct. When an outgoing value's count reaches zero, I decrease it. The value range is bounded, so these counts can be stored in a primitive array. Once the window has k distinct values, it necessarily has length k and every occurrence is unique. I then compare its sum against the best. Each value enters and leaves at most once, giving linear time plus the fixed table allocation.

## 4. Step-by-Step Algorithm

1. Allocate the frequency table and initialize the current sum, distinct count, and best to zero.
2. For each right index, evict the value k positions behind if it exists, updating sum and count.
3. Add the current value, increasing distinct only if its count was zero.
4. Update the maximum only when distinct equals k.
5. Return the maximum.

## 5. Optimal Java Solution

```java
class Solution {
    public long maximumSubarraySum(int[] nums, int k) {
        int[] frequency = new int[100_001];
        int distinct = 0;
        long sum = 0;
        long best = 0;
        for (int right = 0; right < nums.length; right++) {
            if (right >= k) {
                int outgoing = nums[right - k];
                sum -= outgoing;
                if (--frequency[outgoing] == 0) {
                    distinct--;
                }
            }

            int incoming = nums[right];
            sum += incoming;
            if (frequency[incoming]++ == 0) {
                distinct++;
            }
            if (distinct == k) {
                best = Math.max(best, sum);
            }
        }
        return best;
    }
}
```

### Code Explanation

Eviction before insertion keeps the size at most k at the check. Therefore distinct==k also guarantees the window is full.

## 6. Detailed Dry Run

### 6.1 Input

`nums=[1,5,4,2,9,9,9], k=3`.

### 6.2 Initial State

Frequency table empty, sum zero, distinct zero, best zero.

### 6.3 Execution Trace

| Right index | Outgoing | Incoming | Sum | Distinct | Best |
| --- | --- | --- | --- | --- | --- |
| 0 | None | 1 | 1 | 1 | 0 |
| 1 | None | 5 | 6 | 2 | 0 |
| 2 | None | 4 | 10 | 3 | 10 |
| 3 | 1 | 2 | 11 | 3 | 11 |
| 4 | 5 | 9 | 15 | 3 | 15 |
| 5 | 4 | 9 | 20 | 2 | 15 |
| 6 | 2 | 9 | 27 | 1 | 15 |

### 6.4 Final State and Output

Return 15 for the window [4,2,9].

## 7. Correctness Reasoning

Updating on entry and exit preserves exact frequencies and sum for the last at most k elements. Only zero-to-one and one-to-zero changes affect the number of distinct labels. Thus at each full window the equality distinct=k is equivalent to the required pairwise distinctness. Every full window is visited once, so the maximum over valid windows is exact. With no valid window the initialized zero is returned.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| No distinct window | `[4,4,4],3` | `0` | Never update best. |
| Single-element windows | `[2,2,7],1` | `7` | Every full window qualifies. |
| Duplicates leave | `[1,1,2,3],3` | `6` | Last window becomes valid. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Fixed-width windows with both scoring and frequency constraints need two incremental states.

### 9.2 Problem-Solving Mental Model

Maintain a condition that can be checked from a scalar distinct count rather than iterating the window.

### 9.3 Key Insight to Remember

At size k, distinct count k is equivalent to having no duplicate.

### 9.4 Common Mistakes and Pitfalls

Use long for the sum and alter distinct only when a frequency crosses zero.

### 9.5 Interviewer Expectations

Describe window boundaries, zero transition rules, and why partial windows cannot be accepted.

### 9.6 Pattern Transfer

Sliding Window Maximum (239) also reuses work across fixed-width windows, maintaining an extremum instead of a sum.

### 9.7 Memory Hook

Slide the sum, update frequencies, accept only k distinct.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(n+U).** Process each of n values on entry and at most once on exit. Allocate the U+1 slot table, where U=100,000 is fixed by the domain.

### 10.2 Space Complexity

**O(U) auxiliary.** One primitive count per possible value and constant working state. **O(1) output.** Return the largest qualifying sum as a long.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(n+U) | Process each of n values on entry and at most once on exit. Allocate the U+1 slot table, where U=100,000 is fixed by the domain. |
| Auxiliary Space | O(U) | One primitive count per possible value and constant working state. |
| Output Space | O(1) | Return the largest qualifying sum as a long. |

## 11. Quick Revision Notes

- Pattern is a fixed window with a direct-address count table.
- Maintain sums in long and return zero when no window qualifies.
- Time O(n+U). Auxiliary space O(U).
- Slide the sum, update frequencies, accept only k distinct.

## 12. References

- [LeetCode 2461 — Maximum Sum of Distinct Subarrays With Length K](https://leetcode.com/problems/maximum-sum-of-distinct-subarrays-with-length-k/description/)
