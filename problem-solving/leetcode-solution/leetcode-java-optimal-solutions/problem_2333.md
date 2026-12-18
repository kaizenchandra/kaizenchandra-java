# LeetCode 2333 — Minimum Sum of Squared Difference

## 1. Problem Statement

You may apply up to k1 unit increments or decrements across elements of nums1 and up to k2 across nums2. Intermediate values may become negative. Minimize the sum of squared differences between corresponding positions and return it. The solution computes the minimum without modifying either input.

### Problem Information

| Attribute | Details |
| --- | --- |
| LeetCode Number | 2333 |
| Difficulty | Medium |
| Primary Pattern | Greedy Algorithms |
| Supporting Patterns | Bucket counting, marginal improvement |
| Data Structures | Primitive difference histogram |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/minimum-sum-of-squared-difference/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| nums1 = [1,4,10,12], nums2 = [5,8,6,9], k1 = 1, k2 = 1 | 43 | Reduce two distinct differences of magnitude four to three. |
| nums1 = [0], nums2 = [2], k1 = 2, k2 = 3 | 0 | Extra allowed operations can be left unused. |

### Constraints

- 1 ≤ n = nums1.length = nums2.length ≤ 100,000 and 0 ≤ nums1[i],nums2[i] ≤ 100,000.
- 0 ≤ k1,k2 ≤ 1,000,000,000. The squared result can be as large as 10¹⁵ and requires long.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

One unit edit that reduces a positive difference d to d−1 saves 2d−1. Edits on either array can close a gap, so the total budget can be spent on these reductions. The currently largest difference always gives a largest available saving.

### 2.2 Pattern Recognition

The objective is a sum of convex costs, and each edit changes one term by a unit. Compare marginal reductions to identify the greedy order, then use the bounded difference domain to process many edits in batches.

### 2.3 Optimal Strategy

Count initial absolute differences. For decreasing positive magnitudes, move as many elements in that bucket as the remaining budget permits down to the next magnitude. Accumulate the squared contribution of elements left at each level. Differences reaching zero contribute nothing.

### 2.4 Why This Approach?

A bucket can move all tied largest differences with one operation on the count array. This avoids time proportional to the potentially billion-scale edit budget.

## 3. Interview Explanation

I would convert each pair of values into its absolute difference. A unit edit in either array can reduce a positive difference, so I can reason about one combined budget and assign the reductions to the two arrays afterward. Reducing a difference from d to d minus one saves two d minus one in the squared total. The largest current difference therefore gives the biggest immediate saving. Savings for repeatedly reducing the same pair only get smaller, so choosing the largest available saving each time is optimal. I batch that process with a histogram because the differences are bounded. I scan high to low, move a batch down one level, and add the squared cost of anything left at that level. The squared total uses long.

## 4. Step-by-Step Algorithm

1. Count the initial absolute differences in buckets and record the largest magnitude.
2. Combine the budgets in long and initialize the result to zero.
3. For each positive magnitude down to one, reduce up to the remaining budget or bucket count, whichever is smaller.
4. Subtract those reductions from the current bucket, add them to the next lower bucket, and update the remaining budget.
5. Accumulate the square of the current magnitude times its residual count, then return the sum.

## 5. Optimal Java Solution

```java
class Solution {
    public long minSumSquareDiff(int[] nums1, int[] nums2, int k1, int k2) {
        int[] counts = new int[100_001];
        int largest = 0;
        for (int i = 0; i < nums1.length; i++) {
            int difference = Math.abs(nums1[i] - nums2[i]);
            counts[difference]++;
            largest = Math.max(largest, difference);
        }

        long budget = (long) k1 + k2;
        long result = 0;
        for (int difference = largest; difference > 0; difference--) {
            int reduced = (int) Math.min(budget, counts[difference]);
            counts[difference] -= reduced;
            counts[difference - 1] += reduced;
            budget -= reduced;
            result += (long) counts[difference] * difference * difference;
        }
        return result;
    }
}
```

### Code Explanation

Every bucket count fits int because it counts indices. The product casts the first factor to long before either multiplication, and the budget permits leaving surplus edits unused at zero.

## 6. Detailed Dry Run

### 6.1 Input

nums1 = [1,4,10,12], nums2 = [5,8,6,9], k1 = 1, k2 = 1.

### 6.2 Initial State

The differences are [4,4,4,3], with counts[4]=3 and counts[3]=1. Budget = 2.

### 6.3 Execution Trace

| Magnitude | Count entering level | Moved down | Residual contribution | Budget after | Sum |
| --- | --- | --- | --- | --- | --- |
| 4 | 3 | 2 | 1×16 = 16 | 0 | 16 |
| 3 | 3 | 0 | 3×9 = 27 | 0 | 43 |
| 2,1 | 0 | 0 | 0 | 0 | 43 |

### 6.4 Final State and Output

Return 43. The remaining differences are one four and three threes.

## 7. Correctness Reasoning

A reduction of any positive gap can be assigned to either array by choosing its adjustment direction, so any set of at most k1+k2 reductions is feasible under the separate budgets. Increasing a gap or continuing past zero cannot improve the objective. For a gap d the saved amounts from consecutive reductions are 2d−1, 2d−3, and so forth, a decreasing sequence. The largest remaining saving across these sequences must occur at one of their current heads, so greedy selection of the largest head yields the globally largest achievable total saving, respecting each prerequisite reduction. The bucket pass takes those heads in descending order, combining equal choices. The residual squares are therefore minimum.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| No edits | [1,2,3,4], [2,10,20,19], budgets 0,0 | 579 | Direct sum of squares. |
| Partial top level | [1,4,10,12], [5,8,6,9], budgets 1,1 | 43 | One largest gap remains. |
| Surplus edits | [0], [2], budgets 2,3 | 0 | Stop reducing at zero. |
| Wide square | [100000], [0], budgets 0,0 | 10000000000 | Long multiplication. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Look for convex costs and interchangeable edits that each reduce one magnitude.

### 9.2 Problem-Solving Mental Model

Compute the benefit of the next edit. If repeated benefits decrease, use the largest available marginal reduction.

### 9.3 Key Insight to Remember

Reducing d by one saves exactly 2d−1, and edits can be batched at equal d.

### 9.4 Common Mistakes and Pitfalls

Do not force all operations, square in long, and carry every moved count into the next bucket.

### 9.5 Interviewer Expectations

Prove budget pooling and the decreasing marginal-benefit argument before describing the buckets.

### 9.6 Pattern Transfer

The same greedy structure applies to allocating identical unit resources across independent convex penalties.

### 9.7 Memory Hook

Spend edits on the largest gaps first.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(n+U).** Build n differences, initialize the histogram and visit each possible magnitude up to U=100000 once.

### 10.2 Space Complexity

**O(U) auxiliary.** One bucket per nonnegative difference. **O(1) output.** Return the minimum squared difference sum as long.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
| --- | --- | --- |
| Time Complexity | O(n+U) | Build n differences, initialize the histogram and visit each possible magnitude up to U=100000 once. |
| Auxiliary Space | O(U) | One bucket per nonnegative difference. |
| Output Space | O(1) | Return the minimum squared difference sum as long. |

## 11. Quick Revision Notes

- Pattern: greedy marginal reductions batched by histogram.
- Budget comes from both arrays and can be left unused.
- Carry reductions down one level and sum the residual squares.
- O(n+U) time, O(U) auxiliary space.
- Spend edits on the largest gaps first.

## 12. References

- [LeetCode 2333 — Minimum Sum of Squared Difference](https://leetcode.com/problems/minimum-sum-of-squared-difference/description/)
