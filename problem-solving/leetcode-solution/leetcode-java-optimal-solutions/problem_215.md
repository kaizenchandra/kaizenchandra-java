# LeetCode 215 — Kth Largest Element in an Array

## 1. Problem Statement

Return the value that would appear at position k if the input were ordered from largest to smallest, counting duplicate occurrences separately. The follow-up asks for a solution without sorting. The implementation leaves the array unchanged.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 215 |
| Difficulty | Medium |
| Primary Pattern | Frequency Counting |
| Supporting Patterns | Order statistic |
| Data Structures | Primitive frequency array |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/kth-largest-element-in-an-array/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `[3,2,1,5,6,4], k = 2` | `5` | Only 6 appears earlier in descending order. |
| `[4,4,2], k = 2` | `4` | Both copies of 4 occupy separate ranks. |

### Constraints

- `1 <= k <= nums.length <= 100,000`.
- Values are integers in `[-10,000,10,000]`, so the full counting domain is small.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

All equal values occupy consecutive rank positions. Skip their entire frequency as one block until the remaining rank belongs to the next block.

### 2.2 Pattern Recognition

The result is a rank, not a sorted sequence, and values come from a tightly bounded integer range. Counts retain everything needed to locate the rank.

### 2.3 Optimal Strategy

Count occurrences in a primitive array indexed relative to the minimum observed value. Scan buckets from the maximum down, decrementing the remaining rank by each skipped count.

### 2.4 Why This Approach?

This avoids sorting or rearranging elements. Its worst-case bound depends on the small value span and is independent of input order.

## 3. Interview Explanation

I only need the value at one descending rank. Because the values come from a small integer range, I can count them in an array. I'll first find the observed minimum and maximum, then allocate a bucket array just for that span. Every occurrence increases its bucket by one. Starting at the highest bucket, I check whether it contains enough entries to cover my remaining rank. If it does, that bucket's value is the answer. If it doesn't, I subtract its whole frequency and continue downward. This handles duplicates as separate positions. The work is linear in the number of inputs plus the value span, and the table uses space proportional to that span.

## 4. Step-by-Step Algorithm

1. Find the minimum and maximum in the nonempty source.
2. Allocate a count array for their inclusive span, then count each value at offset `value - min`.
3. Visit indices in descending order. Return `min + i` when the bucket count is at least k.
4. Subtract each skipped bucket count from k. The valid rank guarantees a return.

## 5. Optimal Java Solution

```java
class Solution {
    public int findKthLargest(int[] nums, int k) {
        int min = nums[0];
        int max = nums[0];
        for (int value : nums) {
            min = Math.min(min, value);
            max = Math.max(max, value);
        }

        int[] counts = new int[max - min + 1];
        for (int value : nums) {
            counts[value - min]++;
        }

        for (int i = counts.length - 1; i >= 0; i--) {
            if (counts[i] >= k) {
                return min + i;
            }
            k -= counts[i];
        }
        throw new IllegalArgumentException("Rank exceeds input length");
    }
}
```

### Code Explanation

The offset handles negative values without indexing the array negatively. Empty buckets have count zero and cannot contain the positive remaining rank.

## 6. Detailed Dry Run

### 6.1 Input

`nums = [2,-1,4,4,3]`, `k = 4`.

### 6.2 Initial State

Minimum -1, maximum 4, counts `{-1:1,0:0,1:0,2:1,3:1,4:2}`.

### 6.3 Execution Trace

| Value | Count | Rank entering | Decision |
| --- | --- | --- | --- |
| 4 | 2 | 4 | Rank becomes 2. |
| 3 | 1 | 2 | Rank becomes 1. |
| 2 | 1 | 1 | Return 2. |

### 6.4 Final State and Output

Descending order begins `[4,4,3,2]`, so the fourth value is 2.

## 7. Correctness Reasoning

The count table stores each occurrence at its value's index. Before a bucket is processed, k is the original rank minus the number of occurrences at strictly higher values. If the bucket covers that remaining rank, the answer is its value. Otherwise removing all its occurrences preserves the invariant for the next bucket. A valid rank cannot outlast all buckets.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Single value | `[-10000], 1` | `-10000` | Unit span and negative boundary. |
| Duplicate maximum | `[4,4,2], 2` | `4` | Rank counts occurrences. |
| Full span | `[-10000,10000], 2` | `-10000` | Correctly crosses empty buckets. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Rank queries by repeated value over a dense, bounded integer universe allow direct addressing.

### 9.2 Problem-Solving Mental Model

Think in terms of positions occupied by the current bucket instead of individual elements.

### 9.3 Key Insight to Remember

A frequency gives the exact number of descending ranks occupied by one value.

### 9.4 Common Mistakes and Pitfalls

Subtracting one per bucket computes distinct rank. Comparing the remaining rank with a strict inequality skips the final occurrence in a bucket.

### 9.5 Interviewer Expectations

Explain duplicates, domain offsets, and the time-space trade-off in terms of the value span.

### 9.6 Pattern Transfer

LeetCode 347 — Top K Frequent Elements ranks values by frequency. Both tasks can sweep an integer bucket dimension in descending order.

### 9.7 Memory Hook

Skip count blocks until one contains the rank.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(n + U) worst case.** Read n elements for extremes and counts, then sweep at most U occupied or empty value positions, where U is max minus min plus one and is bounded by 20,001.

### 10.2 Space Complexity

**O(U) auxiliary.** One count per possible value in the observed span. **O(1) output.** One integer is returned.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(n + U) worst case | Read n elements for extremes and counts, then sweep at most U occupied or empty value positions, where U is max minus min plus one and is bounded by 20,001. |
| Auxiliary Space | O(U) | One count per possible value in the observed span. |
| Output Space | O(1) | One integer is returned. |

## 11. Quick Revision Notes

- Pattern and state — direct frequency counting and a remaining rank.
- Invariant — all skipped occurrences precede the candidate rank.
- Boundary — the minimum and maximum values can differ by 20,000.
- Pitfall — count every occurrence.
- Time O(n + U) worst case. Auxiliary space O(U).
- Skip count blocks until one contains the rank.

## 12. References

- [LeetCode 215 — Kth Largest Element in an Array](https://leetcode.com/problems/kth-largest-element-in-an-array/description/)
