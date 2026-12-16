# LeetCode 4 — Median of Two Sorted Arrays

## 1. Problem Statement

Given two individually sorted integer arrays, return the median of their combined multiset. For odd size, use the single central value. For even size, average the middle two. Either input can be empty, but together the arrays contain at least one element. The runtime must be logarithmic in the combined size. The implementation leaves both inputs unchanged.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 4 |
| Difficulty | Hard |
| Primary Pattern | Binary Search |
| Supporting Patterns | Sorted partition |
| Data Structures | Two sorted integer arrays |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/median-of-two-sorted-arrays/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `[1,3], [2]` | `2.0` | The combined order is 1, 2, 3. |
| `[], [2,6]` | `4.0` | Both middle values come from the second array. |

### Constraints

- The length parameters satisfy `m == nums1.length` and `n == nums2.length`.
- `0 <= m,n <= 1000` and `1 <= m+n <= 2000`.
- Every value lies in `[-1,000,000, 1,000,000]`. Extreme int sentinels can stand in for absent boundaries.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

A median requires the correct number of elements to its left and correct ordering across the middle. Each sorted array contributes a prefix to the combined left half. Choosing how many elements the first contributes fixes the cut in the second.

### 2.2 Pattern Recognition

Two sorted inputs plus a logarithmic requirement suggest searching a partition. Checking only the cut boundaries can certify all values on either side because each array is internally sorted.

### 2.3 Optimal Strategy

Binary-search the number taken from the shorter array. If its left boundary exceeds the second array's right boundary, take fewer. If the other cross-comparison fails, take more. Read the middle value or values from the valid cut.

### 2.4 Why This Approach?

The algorithm locates the middle without generating the combined order. Searching the shorter input keeps the complementary cut in range for every tested candidate.

## 3. Interview Explanation

I want to split the combined multiset in half, with one extra value on the left when the total is odd. I'll choose a cut in the shorter array, which fixes the cut in the other array because I know the total number that belongs on the left. The arrays are already sorted, so I only compare each left boundary with the other array's right boundary. If the shorter array contributes a left boundary that's too large, I move its cut left. If the other left boundary is too large, I move the cut right. At a valid cut, the left maximum is the odd median. For an even total I average it with the right minimum. This takes logarithmic time in the shorter length and constant space.

## 4. Step-by-Step Algorithm

1. Swap local references if necessary so `nums1` is the shorter array.
2. Set the desired left size to `(m + n + 1) / 2` and allow cuts from zero to `m`.
3. Try the midpoint cut in `nums1` and calculate the remaining number of left values from `nums2`.
4. Read the four adjacent boundary values, using negative or positive sentinels for a missing left or right boundary.
5. Reduce the upper cut bound if the first left boundary is too large. Otherwise raise the lower cut bound if the second left boundary is too large.
6. At a valid partition return the largest left value for odd total length, or its average with the smallest right value for even total length.

## 5. Optimal Java Solution

```java
class Solution {
    public double findMedianSortedArrays(int[] nums1, int[] nums2) {
        if (nums1.length > nums2.length) {
            int[] longer = nums1;
            nums1 = nums2;
            nums2 = longer;
        }

        int m = nums1.length;
        int n = nums2.length;
        int leftSize = (m + n + 1) / 2;
        int low = 0;
        int high = m;

        while (low <= high) {
            int firstCut = low + (high - low) / 2;
            int secondCut = leftSize - firstCut;
            int firstLeft = firstCut == 0 ? Integer.MIN_VALUE : nums1[firstCut - 1];
            int firstRight = firstCut == m ? Integer.MAX_VALUE : nums1[firstCut];
            int secondLeft = secondCut == 0 ? Integer.MIN_VALUE : nums2[secondCut - 1];
            int secondRight = secondCut == n ? Integer.MAX_VALUE : nums2[secondCut];

            if (firstLeft > secondRight) {
                high = firstCut - 1;
            } else if (secondLeft > firstRight) {
                low = firstCut + 1;
            } else {
                int leftMax = Math.max(firstLeft, secondLeft);
                if ((m + n) % 2 != 0) {
                    return leftMax;
                }
                int rightMin = Math.min(firstRight, secondRight);
                return ((long) leftMax + rightMin) / 2.0;
            }
        }
        throw new IllegalArgumentException("Inputs must be sorted");
    }
}
```

### Code Explanation

Cut indices count elements placed on the left. The right boundary therefore lives at the cut index and the left boundary just before it. Widening to `long` before addition makes the final average safe even for values beyond this problem's range.

## 6. Detailed Dry Run

### 6.1 Input

`nums1 = [1,2,4]`, `nums2 = [6,7,8,10,12]`.

### 6.2 Initial State

`m = 3`, `n = 5`, desired left size 4, cut range `[0,3]`.

### 6.3 Execution Trace

| Cut range | Cuts in arrays | First left and right | Second left and right | Decision |
| --- | --- | --- | --- | --- |
| `[0,3]` | 1, 3 | 1, 2 | 8, 10 | 8 exceeds 2, set low to 2. |
| `[2,3]` | 2, 2 | 2, 4 | 7, 8 | 7 exceeds 4, set low to 3. |
| `[3,3]` | 3, 1 | 4, +∞ | 6, 7 | Valid, median is (6 + 7) / 2. |

### 6.4 Final State and Output

The left maximum is 6, the right minimum is 7, and the median is `6.5`.

## 7. Correctness Reasoning

A valid partition exists by taking the first required number of elements from a sorted merge. The cut count ensures both halves have the desired sizes. If the first left boundary exceeds the second right boundary, increasing the first cut cannot repair the inequality, because it increases the first boundary and decreases the second. Symmetrically, decreasing the first cut cannot repair a second left boundary that is too large. The search therefore keeps a valid cut. At termination with both inequalities satisfied, within-array order and cross-array order put every left value at or below every right value, so the selected middle values are the median.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| One total value | `[1], []` | `1.0` | Input swap and empty boundaries. |
| All equal | `[2,2], [2,2]` | `2.0` | Equality must make a partition valid. |
| Even with negative values | `[-3], [-2]` | `-2.5` | Preserves the fractional result. |
| Boundary cut | `[1,2,4], [6,7,8,10,12]` | `6.5` | A valid cut can exhaust the shorter array. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

The output is an order statistic of sorted inputs, and generating or merging every item would violate the runtime requirement.

### 9.2 Problem-Solving Mental Model

Ask how many values need to land on each side, then ask which comparisons certify a proposed split.

### 9.3 Key Insight to Remember

The two cut sizes sum to the prescribed size of the combined left half.

### 9.4 Common Mistakes and Pitfalls

Searching the longer input can generate out-of-range complementary cuts. Strict cross inequalities reject valid boundaries when values repeat.

### 9.5 Interviewer Expectations

Derive both search directions, justify empty boundaries, and handle even and odd combined lengths explicitly.

### 9.6 Pattern Transfer

LeetCode 33 — Search in Rotated Sorted Array also uses sorted structure to decide which candidates can be discarded using boundary comparisons.

### 9.7 Memory Hook

Balance the counts, then order the boundaries.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(log(min(m, n) + 2)) worst case.** Search the min(m, n) + 1 possible cuts. Each test compares four boundary values. The +2 covers a length of zero.

### 10.2 Space Complexity

**O(1) auxiliary.** Only array references, cut indices and boundary values are stored. **O(1) output.** The returned median is one double.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(log(min(m, n) + 2)) worst case | Search the min(m, n) + 1 possible cuts. Each test compares four boundary values. The +2 covers a length of zero. |
| Auxiliary Space | O(1) | Only array references, cut indices and boundary values are stored. |
| Output Space | O(1) | The returned median is one double. |

## 11. Quick Revision Notes

- Pattern and state — binary search over cuts in the shorter array.
- Invariant — a valid partition is still in the inclusive cut range.
- Boundary — either array can contribute zero values to one side.
- Pitfall — allow equality at both cross comparisons.
- Time O(log(min(m, n) + 2)) worst case. Auxiliary space O(1).
- Balance the counts, then order the boundaries.

## 12. References

- [LeetCode 4 — Median of Two Sorted Arrays](https://leetcode.com/problems/median-of-two-sorted-arrays/description/)
