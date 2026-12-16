# LeetCode 2035 — Partition Array Into Two Arrays to Minimize Sum Difference

## 1. Problem Statement

Split the 2n elements of nums into two groups of exactly n elements each, assigning each input index to exactly one group. Minimize the absolute difference between the group sums and return that value. Negative values and repeated values are allowed. The input remains unchanged.

### Problem Information

| Attribute | Details |
| --- | --- |
| LeetCode Number | 2035 |
| Difficulty | Hard |
| Primary Pattern | Meet in the Middle |
| Supporting Patterns | Sorted subset sums, two pointers |
| Data Structures | Primitive arrays grouped by cardinality |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/partition-array-into-two-arrays-to-minimize-sum-difference/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| [3,9,7,3] | 2 | Groups of sums 12 and 10 achieve the minimum. |
| [−36,36] | 72 | Each group must contain exactly one element. |

### Constraints

- 1 ≤ n ≤ 15, nums.length = 2n, and −10,000,000 ≤ nums[i] ≤ 10,000,000.
- Each half has at most 32,768 subsets. All partition differences have magnitude at most 300,000,000.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

If one group has sum S and the overall total is T, the difference is |T−2S|. Choose n elements whose sum is closest to half the total. Splitting the items into two halves keeps subset enumeration affordable, and cardinality buckets preserve the equal-size requirement.

### 2.2 Pattern Recognition

The input can have 30 signed, large-magnitude values, which makes full subset enumeration and sum-indexed DP costly. The count of selected entries is a second matching condition that can be grouped by cardinality.

### 2.3 Optimal Strategy

Construct sorted subset sums for each half. On adding a new value, each new cardinality bucket is a sorted merge of the old bucket of the same size and the previous-size bucket shifted by that value. Then match each left bucket of size k with the right bucket of size n−k and sweep their two ends for a sum closest to half the total.

### 2.4 Why This Approach?

Merging generates sorted buckets in time proportional to the number of subsets produced, without a separate comparison sort. Two-pointer matching needs linear time over complementary bucket sizes.

## 3. Interview Explanation

I would choose one group of exactly n entries and call its sum S. The other group has sum total minus S, so I want twice S as close as possible to the total. With up to thirty values I split them into halves and enumerate subset sums by how many entries were chosen. I can keep each bucket sorted as I build it. When I process another value, a bucket either excludes that value, using the old bucket, or includes it, using the smaller bucket with all sums shifted. I merge those two sorted streams. Then for each left count I pair it with the complementary right count. Starting with a small left sum and large right sum, I move the appropriate pointer based on the signed difference. The total work and storage are proportional to two to the n.

## 4. Step-by-Step Algorithm

1. Compute the total sum and split the indices into two equal halves.
2. In each half begin with bucket zero containing only sum zero.
3. For each value, construct the next layer of buckets by merging each prior same-size list with the shifted previous-size list.
4. For each count k, scan from the first sum in the left k bucket and the final sum in the right n−k bucket.
5. Evaluate the signed difference of twice the combined sum minus total. Return zero on equality, increase the left index when negative, or decrease the right index when positive.
6. Return the minimum absolute difference seen.

## 5. Optimal Java Solution

```java
class Solution {
    private static final int[] EMPTY = new int[0];

    public int minimumDifference(int[] nums) {
        int half = nums.length / 2;
        int total = 0;
        for (int value : nums) {
            total += value;
        }
        int[][] left = sortedSubsets(nums, 0, half);
        int[][] right = sortedSubsets(nums, half, nums.length);
        int best = Integer.MAX_VALUE;
        for (int count = 0; count <= half; count++) {
            int[] first = left[count];
            int[] second = right[half - count];
            int i = 0;
            int j = second.length - 1;
            while (i < first.length && j >= 0) {
                int difference = 2 * (first[i] + second[j]) - total;
                if (difference == 0) {
                    return 0;
                }
                best = Math.min(best, Math.abs(difference));
                if (difference < 0) {
                    i++;
                } else {
                    j--;
                }
            }
        }
        return best;
    }

    private int[][] sortedSubsets(int[] nums, int start, int end) {
        int[][] groups = {{0}};
        for (int index = start; index < end; index++) {
            int[][] next = new int[groups.length + 1][];
            for (int count = 0; count < next.length; count++) {
                int[] excluded = count < groups.length ? groups[count] : EMPTY;
                int[] included = count > 0 ? groups[count - 1] : EMPTY;
                next[count] = mergeShifted(excluded, included, nums[index]);
            }
            groups = next;
        }
        return groups;
    }

    private int[] mergeShifted(int[] excluded, int[] included, int value) {
        int[] merged = new int[excluded.length + included.length];
        int skip = 0;
        int take = 0;
        for (int i = 0; i < merged.length; i++) {
            if (take == included.length
                    || (skip < excluded.length && excluded[skip] <= included[take] + value)) {
                merged[i] = excluded[skip++];
            } else {
                merged[i] = included[take++] + value;
            }
        }
        return merged;
    }
}
```

### Code Explanation

mergeShifted reads both sorted input arrays in increasing order. Adding a constant preserves the order of the inclusion branch even if the constant is negative. The second phase keeps the signed difference until after choosing the pointer movement.

## 6. Detailed Dry Run

### 6.1 Input

nums = [3,9,7,3].

### 6.2 Initial State

n = 2 and total = 22. From [3,9], the sorted buckets are [0], [3,9], [12]. From [7,3], they are [0], [3,7], [10].

### 6.3 Execution Trace

| Left and right counts | Selected sums | 2·sum−22 | Best width in sums | Pointer movement |
| --- | --- | --- | --- | --- |
| 0 and 2 | 0,10 | −2 | 2 | Advance left, exhausted |
| 1 and 1 | 3,7 | −2 | 2 | Advance left |
| 1 and 1 | 9,7 | 10 | 2 | Decrease right |
| 1 and 1 | 9,3 | 2 | 2 | Decrease right, exhausted |
| 2 and 0 | 12,0 | 2 | 2 | Decrease right, exhausted |

### 6.4 Final State and Output

Return 2. Selecting left sum 12 uses exactly two entries, leaving the other group with sum 10.

## 7. Correctness Reasoning

The base bucket represents the empty subset. Every subset at a later step either excludes the new value or includes it, yielding exactly the two lists merged into its size bucket. This proves all half-subsets are represented. A valid group of size n splits uniquely by index into complementary counts, so every possible group sum appears among some bucket pair. During a two-pointer scan, a negative difference means the current largest remaining right sum is already too small with the current left sum. Pairing that left entry with any smaller right sum cannot improve the absolute difference, so discarding the left entry is safe. With a positive difference the symmetric argument allows discarding the current right entry. A zero is globally optimal. Thus the minimum seen across all bucket pairs is correct.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| One element per group | [−36,36] | 72 | Must choose exactly one. |
| Equal sums | [2,−1,0,4,−2,−9] | 0 | Negative and positive values can balance. |
| Duplicates | [3,9,7,3] | 2 | Equal values are distinct indices. |
| Extreme separation | [−10000000,10000000] | 20000000 | Signed arithmetic within int bounds. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Look for a small total element count, large signed values, and an exact group size.

### 9.2 Problem-Solving Mental Model

Turn the two-group objective into choosing one sum near half the total. Group partial states by the additional count condition before combining.

### 9.3 Key Insight to Remember

Only complementary cardinality buckets can form a legal group, and sorted stage merges avoid a separate sorting cost.

### 9.4 Common Mistakes and Pitfalls

Combine with n−k rather than k. Use the signed doubled difference to avoid rounding half of an odd total.

### 9.5 Interviewer Expectations

Explain why each pointer discard is safe and why the geometric stage sizes give the stated time bound.

### 9.6 Pattern Transfer

Meet in the middle handles closest subset-sum problems with an exact count or another small matching key by grouping compatible partial states.

### 9.7 Memory Hook

Merge sorted subset sums by count and match complementary buckets.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**Θ(2^n).** Build the sorted subset sums for each half through linear merges. Stage i costs O(2^i), so all stages cost O(2^n). The complementary two-pointer scans examine O(2^n) total entries.

### 10.2 Space Complexity

**O(2^n) auxiliary.** Cardinality buckets hold all subset sums of each half and at most adjacent construction stages remain live. **O(1) output.** Return the smallest difference.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
| --- | --- | --- |
| Time Complexity | Θ(2^n) | Build the sorted subset sums for each half through linear merges. Stage i costs O(2^i), so all stages cost O(2^n). The complementary two-pointer scans examine O(2^n) total entries. |
| Auxiliary Space | O(2^n) | Cardinality buckets hold all subset sums of each half and at most adjacent construction stages remain live. |
| Output Space | O(1) | Return the smallest difference. |

## 11. Quick Revision Notes

- Pattern: meet in the middle with ordered cardinality buckets.
- Compare 2S against total with two pointers.
- The final group uses n positions and its complement supplies the rest.
- Θ(2^n) time, O(2^n) auxiliary space.
- Merge sorted subset sums by count and match complementary buckets.

## 12. References

- [LeetCode 2035 — Partition Array Into Two Arrays to Minimize Sum Difference](https://leetcode.com/problems/partition-array-into-two-arrays-to-minimize-sum-difference/description/)
