# LeetCode 3371 — Identify the Largest Outlier in an Array

## 1. Problem Statement

An array contains n−2 designated special elements, one element whose value equals the sum of all specials, and an outlier element. The roles occupy distinct indices, but values can repeat. More than one assignment can be valid. Return the largest value that can serve as the outlier. The input stays unchanged.

### Problem Information

| Attribute | Details |
| --- | --- |
| LeetCode Number | 3371 |
| Difficulty | Medium |
| Primary Pattern | Frequency Counting |
| Supporting Patterns | Algebra, bounded-domain lookup |
| Data Structures | Primitive frequency array |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/identify-the-largest-outlier-in-an-array/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| [2,3,5,10] | 10 | With 2 and 3 special, 5 is their sum and 10 is the outlier. |
| [1,1,1,1,1,5,5] | 5 | One 5 is the sum of the ones and the other 5 can be the outlier. |

### Constraints

- 3 ≤ nums.length ≤ 100,000 and −1000 ≤ nums[i] ≤ 1000.
- At least one valid outlier exists. The fixed domain supports direct addressing. The total has absolute value at most 100,000,000 and fits int.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

The total T is twice the special sum S plus the outlier O. Fixing O determines S through (T−O)/2. The only remaining question is whether the array has an available index for each of those two roles.

### 2.2 Pattern Recognition

The prompt relates a sum to one of the array values and singles out exactly two indices. Express the total algebraically to avoid choosing the special subset explicitly. The small signed value range suggests an offset frequency table.

### 2.3 Optimal Strategy

Compute T and frequencies. Scan O from 1000 down to −1000, skipping absent candidates. Require T−O to be even, derive S, and verify its domain and frequency. If O and S agree, require two occurrences. Return the first feasible candidate.

### 2.4 Why This Approach?

The equation reduces a combinatorial choice to one lookup per candidate. Descending order also makes the optimality criterion immediate and avoids sorting or hashing.

## 3. Interview Explanation

I would start with the total of the array. It contains the special elements, their sum as a separate value, and the outlier. That makes the total twice the special sum plus the outlier. For any proposed outlier value, the sum value is therefore determined. I check that the difference between the total and the candidate is even, then look for half of it in a frequency array. If the two values are equal, I require two copies because the roles need distinct indices. Conversely, if both indices exist, everything left over is special and its sum is exactly the required value. I try the allowed candidates from largest to smallest and return the first feasible one. Counting and searching take linear time in the input plus the fixed value range.

## 4. Step-by-Step Algorithm

1. Allocate counts indexed by value+1000 and initialize the total.
2. Read nums to accumulate its total and populate the counts.
3. Try outlier candidates in descending order and skip any absent value.
4. Reject odd residuals. For even residuals, verify the derived sum is in range.
5. Check for one occurrence of the sum when different and two occurrences when equal. Return the first candidate that passes.

## 5. Optimal Java Solution

```java
class Solution {
    public int getLargestOutlier(int[] nums) {
        final int limit = 1000;
        int[] counts = new int[2 * limit + 1];
        int total = 0;
        for (int value : nums) {
            counts[value + limit]++;
            total += value;
        }
        for (int outlier = limit; outlier >= -limit; outlier--) {
            if (counts[outlier + limit] == 0) {
                continue;
            }
            int residual = total - outlier;
            if ((residual & 1) != 0) {
                continue;
            }
            int sum = residual / 2;
            int needed = sum == outlier ? 2 : 1;
            if (sum >= -limit && sum <= limit && counts[sum + limit] >= needed) {
                return outlier;
            }
        }
        throw new IllegalArgumentException("No outlier");
    }
}
```

### Code Explanation

The residual test precedes integer division so odd negative values are rejected correctly. Offsetting by LIMIT makes negative array values valid count indices. The fallback exception represents a violation of the guaranteed existence condition.

## 6. Detailed Dry Run

### 6.1 Input

nums = [2,3,5,10].

### 6.2 Initial State

T = 20. Values 2, 3, 5, and 10 each have count one. All other counts are zero.

### 6.3 Execution Trace

| Candidate | Candidate count | Residual | Derived sum | Decision |
| --- | --- | --- | --- | --- |
| 1000 through 11 | 0 | Skipped | Skipped | Continue |
| 10 | 1 | 10 | 5 | One distinct sum index exists, return 10 |

### 6.4 Final State and Output

The pair of indices carrying 5 and 10 can be removed. The remaining values sum to 5, so the maximum feasible outlier is 10.

## 7. Correctness Reasoning

Every legal assignment satisfies T=2S+O, so its outlier survives the parity test and has a derived sum value in the array with a distinct index. Conversely, when the check succeeds, choose the two required indices. Removing them leaves total T−S−O=S by the tested equation, so the remaining n−2 entries form a valid special set. Frequencies enforce index distinctness for equal role values. The descending scan checks every greater feasible value first, so the first success is the requested maximum.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Shared value | [1,1,1,1,1,5,5] | 5 | Sum and outlier roles use distinct copies. |
| Negative outlier | [-2,-1,-3,-1000] | −1000 | Handles negative values and the lower boundary. |
| All zero | [0,0,0] | 0 | Equal values can fill all roles. |
| Signed bound | [1000,−1000,0,1000] | 1000 | Sum zero and largest label. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Look for special roles of a sum and an outlier, a total made of those parts, and a bounded signed domain.

### 9.2 Problem-Solving Mental Model

Write one equation for the total before choosing a subset. Fix one unknown to get the other, then verify whether the two roles can be assigned to separate indices.

### 9.3 Key Insight to Remember

Subtracting a legal outlier from the total leaves twice the value that occupies the sum slot.

### 9.4 Common Mistakes and Pitfalls

Treat values and indices separately, especially when both roles have the same value. Reject out-of-domain sums before indexing and check parity before halving.

### 9.5 Interviewer Expectations

Show the condition in both directions and explain how descending enumeration establishes maximality.

### 9.6 Pattern Transfer

Total-sum reductions can replace subset enumeration in other problems that isolate a few special roles. Translate each role into a count or membership requirement.

### 9.7 Memory Hook

Total minus outlier is double the sum.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**Θ(n+U) worst case.** Count n values and try at most U=2001 distinct candidate values in descending order.

### 10.2 Space Complexity

**O(U) auxiliary.** Direct-addressed counts use one entry per permitted value. **O(1) output.** Return the largest valid outlier value.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
| --- | --- | --- |
| Time Complexity | Θ(n+U) worst case | Count n values and try at most U=2001 distinct candidate values in descending order. |
| Auxiliary Space | O(U) | Direct-addressed counts use one entry per permitted value. |
| Output Space | O(1) | Return the largest valid outlier value. |

## 11. Quick Revision Notes

- Pattern: algebra with bounded-domain frequencies.
- Check parity and distinct indices for the two remaining roles.
- Search candidate values from high to low.
- Θ(n+U) worst case time, O(U) auxiliary space.
- Total minus outlier is double the sum.

## 12. References

- [LeetCode 3371 — Identify the Largest Outlier in an Array](https://leetcode.com/problems/identify-the-largest-outlier-in-an-array/description/)
