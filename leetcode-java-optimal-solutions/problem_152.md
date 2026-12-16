# LeetCode 152 — Maximum Product Subarray

## 1. Problem Statement

Return the largest product of any nonempty contiguous subarray. A one-element subarray has its own value as product. The input array is unchanged.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 152 |
| Difficulty | Medium |
| Primary Pattern | Dynamic Programming |
| Supporting Patterns | Rolling extrema; sign reversal |
| Data Structures | Array and scalar state |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/maximum-product-subarray/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `[2,3,-2,4]` | 6 | The range [2,3] is best. |
| `[-2,0,-1]` | 0 | The negatives cannot be multiplied across zero to get a positive answer. |

### Constraints

- `1 <= nums.length <= 20,000`, and entries lie in `[-10,10]`.
- Every subarray product is guaranteed to fit signed int.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

A negative multiplier turns the smallest previous ending product into a candidate for the largest new product. Retain both extrema for the previous endpoint.

### 2.2 Pattern Recognition

Contiguity yields an append-or-restart recurrence, but sign changes make tracking only the best previous product insufficient.

### 2.3 Optimal Strategy

For each x, calculate the max and min among x alone, x times the previous ending maximum, and x times the previous ending minimum. Maintain the maximum of the resulting ending maxima.

### 2.4 Why This Approach?

Every subarray ends somewhere, and multiplication of an ordered set by a fixed number takes its extrema from the previous extrema, even when the order reverses.

## 3. Interview Explanation

I’ll consider the maximum product of a subarray ending at each index. For a new value I can either start a new subarray there or extend one that ended immediately before it. The important difference from maximum subarray sum is that multiplying by a negative value reverses the ordering of previous products. So I need both the greatest and smallest product ending at the previous index. I multiply both by the current value and also consider the current value by itself. The largest and smallest of those three become the new state, and I compare the largest to the global answer. This handles zeros naturally and uses a single linear scan with constant extra storage.

## 4. Step-by-Step Algorithm

1. Initialize both ending extrema and the best result from the first element.
2. For each later value, multiply it by both previous extrema before replacing either state.
3. Set the ending maximum and minimum from those two products and the singleton.
4. Update the global best from the new maximum and return it after the final index.

## 5. Optimal Java Solution

```java
class Solution {
    public int maxProduct(int[] nums) {
        int maxEnding = nums[0];
        int minEnding = nums[0];
        int best = nums[0];
        for (int i = 1; i < nums.length; i++) {
            int value = nums[i];
            int fromMax = value * maxEnding;
            int fromMin = value * minEnding;
            maxEnding = Math.max(value, Math.max(fromMax, fromMin));
            minEnding = Math.min(value, Math.min(fromMax, fromMin));
            best = Math.max(best, maxEnding);
        }
        return best;
    }
}
```

### Code Explanation

The two extended products are saved from the same prior state. Each corresponds to a legal contiguous subarray, so the verified int-product guarantee applies directly.

## 6. Detailed Dry Run

### 6.1 Input

`nums=[-2,3,-4,0,-1]`.

### 6.2 Initial State

At index 0, max ending, min ending and global best are all −2.

### 6.3 Execution Trace

| Value | Extended max/min | New max | New min | Global best |
| --- | --- | --- | --- | --- |
| 3 | −6,−6 | 3 | −6 | 3 |
| −4 | −12,24 | 24 | −12 | 24 |
| 0 | 0,0 | 0 | 0 | 24 |
| −1 | 0,0 | 0 | −1 | 24 |

### 6.4 Final State and Output

Return 24 from the contiguous prefix `[-2,3,-4]`.

## 7. Correctness Reasoning

A subarray ending at the current index is either the singleton or extends a previous ending subarray. Multiplying by x is monotone if x≥0 and order-reversing if x<0, so the smallest and largest extended products occur at the previous min or max. Including the singleton therefore gives exactly the new ending extrema by induction. Every nonempty subarray has a final index, so the largest ending maximum gives the global optimum.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Negative singleton | `[-4]` | −4 | Nonempty result required. |
| Two negatives | `[-2,3,-4]` | 24 | The prior minimum becomes maximum. |
| Zeros split | `[-2,0,-1]` | 0 | No multi-part negative product can cross zero. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Signed multiplication reverses order, while contiguity ties a recurrence to the previous endpoint.

### 9.2 Problem-Solving Mental Model

Find what both extremes of the prior candidates become after appending the next factor.

### 9.3 Key Insight to Remember

A very negative ending product can become the best at the next negative.

### 9.4 Common Mistakes and Pitfalls

Updating maximum before forming the old maximum product for minimum corrupts state. Initializing best to zero allows an invalid empty subarray to win.

### 9.5 Interviewer Expectations

Derive the three candidates and justify int arithmetic from the guarantee.

### 9.6 Pattern Transfer

LeetCode 53 — Maximum Subarray only needs the ending maximum because adding the same value never reverses order.

### 9.7 Memory Hook

A negative factor can make the smallest ending product the largest.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**Θ(n) worst case.** Compute two constant-work transitions at each of n positions.

### 10.2 Space Complexity

**O(1) auxiliary.** Retain previous minimum and maximum ending products and the global maximum. **O(1) output.** Return one product.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | Θ(n) worst case | Compute two constant-work transitions at each of n positions. |
| Auxiliary Space | O(1) | Retain previous minimum and maximum ending products and the global maximum. |
| Output Space | O(1) | Return one product. |

## 11. Quick Revision Notes

- Pattern and state — maximum and minimum products ending at the index.
- Invariant — both states describe nonempty contiguous subarrays.
- Boundary — zero resets products naturally.
- Pitfall — use both old extrema for each transition.
- Time Θ(n) worst case. Auxiliary space O(1).
- A negative factor can make the smallest ending product the largest.

## 12. References

- [LeetCode 152 — Maximum Product Subarray](https://leetcode.com/problems/maximum-product-subarray/description/)
