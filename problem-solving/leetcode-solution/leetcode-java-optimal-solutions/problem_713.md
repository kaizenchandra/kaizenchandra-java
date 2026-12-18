# LeetCode 713 — Subarray Product Less Than K

## 1. Problem Statement

Return how many nonempty contiguous subarrays have product strictly less than k. Count ranges by their positions, including equal-valued ranges separately. The input remains unchanged.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 713 |
| Difficulty | Medium |
| Primary Pattern | Sliding Window |
| Supporting Patterns | Positive products; suffix counting |
| Data Structures | Integer array, rolling product and two pointers |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/subarray-product-less-than-k/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `[10,5,2,6], k=100` | 8 | Four singletons, three pairs, and the suffix triple qualify. |
| `[1,2,3], k=0` | 0 | No positive product is less than zero. |

### Constraints

- `1 <= nums.length <= 30,000`, `1 <= nums[i] <= 1000`, and `0 <= k <= 10^6`.
- The maximum answer is `30,000*30,001/2`, which fits int.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

With positive integer factors, removing a prefix from a valid window cannot increase its product. Every suffix ending at the same right position then qualifies too.

### 2.2 Pattern Recognition

Contiguity and a threshold over strictly positive factors make the left boundary monotone. This enables counting multiple subarrays from a single valid window.

### 2.3 Optimal Strategy

Immediately return zero if k is at most one. Otherwise extend the product and divide away left factors until the product is strictly below k. Add the number of suffixes of the remaining window.

### 2.4 Why This Approach?

Multiplication and exact division maintain a single product, and counting all valid suffixes together avoids enumerating potentially quadratic output occurrences.

## 3. Interview Explanation

I’ll count subarrays by their ending position. Because every factor is at least one, extending a window can only keep or increase its product, and removing something from the left can only keep or decrease it. I’ll expand right and, whenever the product reaches the threshold, divide factors out from the left until it is strictly smaller. That window is the longest valid one ending at right. Every suffix of it is valid too, so I can add its length as the number of qualifying starts. If k is at most one, no positive product qualifies at all. Both pointers move forward, so this counts all subarrays in linear time with constant space.

## 4. Step-by-Step Algorithm

1. Return zero when k is at most one. Otherwise initialize product one, left zero, and total zero.
2. For each right index multiply in its factor.
3. While product is at least k, divide by the leftmost factor and advance left.
4. Add right minus left plus one, the number of successful suffixes. Return the total.

## 5. Optimal Java Solution

```java
class Solution {
    public int numSubarrayProductLessThanK(int[] nums, int k) {
        if (k <= 1) {
            return 0;
        }

        long product = 1;
        int count = 0;
        int left = 0;
        for (int right = 0; right < nums.length; right++) {
            product *= nums[right];
            while (product >= k) {
                product /= nums[left++];
            }
            count += right - left + 1;
        }
        return count;
    }
}
```

### Code Explanation

The product stays exact because every divisor is an included factor. With the verified bounds, a single expansion before shrinking is below one billion; a long explicitly keeps product arithmetic safe.

## 6. Detailed Dry Run

### 6.1 Input

`nums=[10,5,2,6], k=100`.

### 6.2 Initial State

Left 0, product 1, count 0.

### 6.3 Execution Trace

| Right | Product before shrinking | Left factors removed | Valid product | New count |
| --- | --- | --- | --- | --- |
| 0 | 10 | none | 10 | 1 |
| 1 | 50 | none | 50 | 3 |
| 2 | 100 | 10 | 10 | 5 |
| 3 | 60 | none | 60 | 8 |

### 6.4 Final State and Output

Return 8. The last valid window [5,2,6] contributes three suffixes ending at index 3.

## 7. Correctness Reasoning

The running product is exactly the product of the current range. When a start is discarded at an ending position, extending past that position with factors at least one cannot make the range valid again. Thus after shrinking, left is the earliest valid start, or one beyond right if no suffix qualifies. Starting any later only removes factors at least one, which preserves validity. The suffix count is therefore exact for each ending index, and summing it counts each eligible position pair once.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Threshold one | `[1,1],1` | 0 | Strict inequality. |
| All ones | `[1,1,1],2` | 6 | Every subarray qualifies. |
| Oversized singleton | `[1000],10` | 0 | Shrink to the empty range. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

All factors are at least one, and product validity changes monotonically as either endpoint advances.

### 9.2 Problem-Solving Mental Model

Fix the final index and characterize every valid start with one earliest boundary.

### 9.3 Key Insight to Remember

The window length equals the number of its nonempty suffixes.

### 9.4 Common Mistakes and Pitfalls

Using a greater-than shrink condition incorrectly accepts equality. Omitting the k≤1 guard can shrink an empty window.

### 9.5 Interviewer Expectations

Prove the suffix count and bound products and the accumulated result.

### 9.6 Pattern Transfer

Sliding windows over positive sums have the same monotonicity and suffix-counting property.

### 9.7 Memory Hook

Shrink to a valid product, then count all its suffixes.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**Θ(n) worst case.** Each endpoint advances across the n entries at most once.

### 10.2 Space Complexity

**O(1) auxiliary.** Store two positions, a product, and a count. **O(1) output.** Return one integer.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | Θ(n) worst case | Each endpoint advances across the n entries at most once. |
| Auxiliary Space | O(1) | Store two positions, a product, and a count. |
| Output Space | O(1) | Return one integer. |

## 11. Quick Revision Notes

- Pattern and state — exact product window with two endpoints.
- Invariant — measured windows have product strictly below k.
- Boundary — k≤1 has no valid range.
- Pitfall — equality must trigger shrinking.
- Time Θ(n) worst case. Auxiliary space O(1).
- Shrink to a valid product, then count all its suffixes.

## 12. References

- [LeetCode 713 — Subarray Product Less Than K](https://leetcode.com/problems/subarray-product-less-than-k/description/)
