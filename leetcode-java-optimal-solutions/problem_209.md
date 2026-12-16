# LeetCode 209 — Minimum Size Subarray Sum

## 1. Problem Statement

Given an array of positive integers and a positive target, return the shortest length of a contiguous subarray whose sum is at least target. Return zero if no such subarray exists. The input stays unchanged.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 209 |
| Difficulty | Medium |
| Primary Pattern | Sliding Window |
| Supporting Patterns | Two pointers; monotone sum |
| Data Structures | Integer array and scalar window state |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/minimum-size-subarray-sum/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `target=7, nums=[2,3,1,2,4,3]` | 2 | The final two values sum to 7. |
| `target=11, nums=[1,1,1,1]` | 0 | Even the full array is too small. |

### Constraints

- Target lies in [1, 10⁹]. There are 1 through 100,000 entries, each in [1, 10,000].
- The full sum is at most 10⁹ and fits a signed int.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

Appending a positive value increases the sum. Once the window reaches target, shrinking from the left finds its shortest still-feasible suffix.

### 2.2 Pattern Recognition

The combination of contiguity, a threshold, and positive addends gives monotone pointer movements. A valid start can be discarded after it has already contributed its shortest window.

### 2.3 Optimal Strategy

Grow right across the array, keeping the exact window sum. While the threshold is met, record the current length and remove one left entry.

### 2.4 Why This Approach?

Each left position is discarded only after yielding a feasible interval. The algorithm therefore avoids repeatedly summing or searching every possible range.

## 3. Interview Explanation

I’ll maintain a contiguous window and its sum. All entries are positive, so expanding on the right can only increase the sum, and moving the left boundary forward can only decrease it. For each right endpoint, I add its value. If that reaches the target, I record the window length and shrink from the left while the sum still qualifies. Every removed start has already produced a valid window at this right endpoint, so using the same start with a later endpoint could only make it longer. If no window ever reaches the target, I return zero. Each pointer advances at most the length of the array, which gives linear time and constant extra space.

## 4. Step-by-Step Algorithm

1. Start with an empty window, a zero sum, and best set to one more than the array length.
2. For each right position, add its value to the sum.
3. While the sum meets target, update best with the current length, subtract the leftmost entry, and advance left.
4. Return zero if best was never updated, otherwise return best.

## 5. Optimal Java Solution

```java
class Solution {
    public int minSubArrayLen(int target, int[] nums) {
        int left = 0;
        int sum = 0;
        int best = nums.length + 1;
        for (int right = 0; right < nums.length; right++) {
            sum += nums[right];
            while (sum >= target) {
                best = Math.min(best, right - left + 1);
                sum -= nums[left++];
            }
        }
        return best == nums.length + 1 ? 0 : best;
    }
}
```

### Code Explanation

The sum describes exactly the interval from left through right. Updating the answer before subtracting records every feasible suffix as the interval contracts.

## 6. Detailed Dry Run

### 6.1 Input

`target=7, nums=[2,3,1,2,4,3]`.

### 6.2 Initial State

Left 0, sum 0, best 7 as an unset sentinel.

### 6.3 Execution Trace

| Right and value | Sum before shrinking | Feasible lengths recorded | Left and sum after |
| --- | --- | --- | --- |
| 0,2 | 2 | none | 0,2 |
| 1,3 | 5 | none | 0,5 |
| 2,1 | 6 | none | 0,6 |
| 3,2 | 8 | 4 | 1,6 |
| 4,4 | 10 | 4,3 | 3,6 |
| 5,3 | 9 | 3,2 | 5,3 |

### 6.4 Final State and Output

Return 2. The saved interval is the final pair [4,3].

## 7. Correctness Reasoning

Adding and removing exactly the window endpoints maintains its sum. For a fixed right position, once a start produces a sum below target, every later start also produces a smaller sum. Therefore the shrinking loop measures every feasible candidate up to the first failure among still-active starts. Each earlier discarded start already gave a feasible interval at a no-later endpoint, so testing it again could not improve its recorded length. Consequently every optimal possibility is measured or dominated, and the smallest measured length is correct.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Singleton hit | `4,[4]` | 1 | Equality qualifies. |
| No solution | `5,[1,1,1]` | 0 | Sentinel survives. |
| Full array required | `6,[1,2,3]` | 3 | No feasible proper subarray. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

The objective is shortest contiguous coverage, and every value contributes positively.

### 9.2 Problem-Solving Mental Model

For each right edge, shrink until the first removal that breaks feasibility.

### 9.3 Key Insight to Remember

After a start has a feasible end, a later end cannot improve that start's length.

### 9.4 Common Mistakes and Pitfalls

Using a strict greater-than test rejects equality. Recording only after contracting loses the shortest valid candidate.

### 9.5 Interviewer Expectations

Prove why removed starts can stay removed and why the nested loop is linear overall.

### 9.6 Pattern Transfer

LeetCode 76 — Minimum Window Substring uses the same expand-and-contract structure with character coverage instead of sum.

### 9.7 Memory Hook

Expand to meet the target, then shrink while it still fits.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**Θ(n) worst case.** Each of n positions enters the window once and leaves at most once.

### 10.2 Space Complexity

**O(1) auxiliary.** Store two endpoints, the running sum, and the best length. **O(1) output.** Return one length.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | Θ(n) worst case | Each of n positions enters the window once and leaves at most once. |
| Auxiliary Space | O(1) | Store two endpoints, the running sum, and the best length. |
| Output Space | O(1) | Return one length. |

## 11. Quick Revision Notes

- Pattern — sliding window with a positive sum.
- Invariant — the running sum is the current interval's exact sum.
- Boundary — return zero when no interval is feasible.
- Pitfall — measure before the left removal.
- Time Θ(n) worst case. Auxiliary space O(1).
- Expand to meet the target, then shrink while it still fits.

## 12. References

- [LeetCode 209 — Minimum Size Subarray Sum](https://leetcode.com/problems/minimum-size-subarray-sum/description/)
