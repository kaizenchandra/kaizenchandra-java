# LeetCode 1283 — Find the Smallest Divisor Given a Threshold

## 1. Problem Statement

Choose a positive divisor d. Round each quotient nums[i]/d upward before adding the quotients. Return the least d for which that sum is at most threshold. The input stays unchanged.

### Problem Information

| Attribute | Details |
| --- | --- |
| LeetCode Number | 1283 |
| Difficulty | Medium |
| Primary Pattern | Binary Search on Answer |
| Supporting Patterns | Monotone feasibility, ceiling division |
| Data Structures | Input array and search bounds |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/find-the-smallest-divisor-given-a-threshold/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| nums = [1,2,5,9], threshold = 6 | 5 | At 4 the sum is seven, and at 5 it is five. |
| nums = [44,22,33,11,1], threshold = 5 | 44 | Each rounded quotient must be one. |

### Constraints

- 1 ≤ nums.length ≤ 50,000 and 1 ≤ nums[i] ≤ 1,000,000.
- nums.length ≤ threshold ≤ 1,000,000, so a divisor equal to the largest input is always feasible.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

Each rounded quotient stays the same or falls as the divisor increases. Therefore a feasible divisor guarantees feasibility of all larger divisors.

### 2.2 Pattern Recognition

The answer is the smallest value satisfying a monotone numerical predicate. A guaranteed feasible upper bound creates a first-true binary search.

### 2.3 Optimal Strategy

Search the closed range [1,max(nums)]. To test a divisor, accumulate 1+(value−1)/d for each positive value. Stop early if the sum exceeds threshold. Move high to a feasible midpoint or low past an infeasible midpoint.

### 2.4 Why This Approach?

Binary search eliminates half the remaining candidates each iteration. The ceiling formula uses integer arithmetic, and early exit keeps the partial sum within int bounds.

## 3. Interview Explanation

I would define a feasibility function for a proposed divisor. It adds the rounded-up quotient for every element and returns whether that total is at most the threshold. The function is monotone because increasing the divisor cannot increase any quotient. I know one is the smallest permissible divisor and the maximum input is feasible, since every rounded quotient is then one. I binary search for the first feasible value in that interval. If the midpoint works, I keep it as a possible answer and search the lower portion. If it fails, I discard it and everything smaller. I calculate ceilings with integer arithmetic and stop the test when the sum exceeds the threshold. The total time is linear per search step.

## 4. Step-by-Step Algorithm

1. Find the largest input and initialize low to one and high to that maximum.
2. While low < high, choose the midpoint using low+(high−low)/2.
3. Evaluate the rounded quotient sum, returning failure immediately on exceeding the threshold.
4. Set high to mid for success or low to mid+1 for failure.
5. Return low after the bounds meet.

## 5. Optimal Java Solution

```java
class Solution {
    public int smallestDivisor(int[] nums, int threshold) {
        int low = 1;
        int high = 1;
        for (int value : nums) {
            high = Math.max(high, value);
        }
        while (low < high) {
            int mid = low + (high - low) / 2;
            if (fits(nums, threshold, mid)) {
                high = mid;
            } else {
                low = mid + 1;
            }
        }
        return low;
    }

    private boolean fits(int[] nums, int threshold, int divisor) {
        int sum = 0;
        for (int value : nums) {
            sum += 1 + (value - 1) / divisor;
            if (sum > threshold) {
                return false;
            }
        }
        return true;
    }
}
```

### Code Explanation

The positive-value identity ceil(x/d)=1+(x−1)/d uses integer division. The sum before the last addition is at most threshold, and one addition is at most 1,000,000, so the feasibility loop cannot overflow.

## 6. Detailed Dry Run

### 6.1 Input

nums = [1,2,5,9], threshold = 6.

### 6.2 Initial State

low = 1 and high = 9.

### 6.3 Execution Trace

| Bounds | Mid | Rounded quotients | Total | Action |
| --- | --- | --- | --- | --- |
| [1,9] | 5 | 1,1,1,2 | 5 | high = 5 |
| [1,5] | 3 | 1,1,2,3 | 7 | low = 4 |
| [4,5] | 4 | 1,1,2,3 | 7 | low = 5 |

### 6.4 Final State and Output

The bounds meet at 5, the smallest feasible divisor.

## 7. Correctness Reasoning

Monotonicity follows because increasing a positive divisor cannot increase any ceiling quotient. The maximum value makes every term one, so an answer is inside the initial range. Maintain the smallest feasible divisor within [low,high]. When mid is feasible, the answer is at most mid. When mid is infeasible, every divisor at most mid also fails, so the answer is larger. Both updates keep the invariant and shrink the range. At termination its only candidate is the answer. Early termination of a failed sum is exact because its remaining terms are positive.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Minimum divisor | [1,2,3], threshold 6 | 1 | Divisor one works. |
| Strict ceiling | [1,2,5,9], threshold 6 | 5 | Ordinary truncation would choose too small a divisor. |
| Smallest threshold | [44,22,33,11,1], threshold 5 | 44 | Every term must equal one. |
| Singleton | [1000000], threshold 1 | 1000000 | Full upper bound is required. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Look for a minimum feasible number and a nonincreasing cost as that number grows.

### 9.2 Problem-Solving Mental Model

Define a monotone predicate, prove its feasible endpoint, and search the first true position.

### 9.3 Key Insight to Remember

A divisor equal to the maximum reduces every positive term to one.

### 9.4 Common Mistakes and Pitfalls

Round every quotient up, retain a feasible midpoint, and use a safe sum bound or a wider accumulator.

### 9.5 Interviewer Expectations

Explain the invariant, ceiling identity, and why an answer is guaranteed inside the chosen interval.

### 9.6 Pattern Transfer

First-true searches also apply to minimum capacities, production rates, and other monotone resource thresholds.

### 9.7 Memory Hook

Search for the first divisor whose rounded total fits.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(n log(M+1)).** Finding the maximum M takes O(n). The search then evaluates at most O(log(M+1)) divisors, each with an O(n) feasibility scan.

### 10.2 Space Complexity

**O(1) auxiliary.** Keep only search bounds, a candidate, and a running sum. **O(1) output.** Return the smallest feasible divisor.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
| --- | --- | --- |
| Time Complexity | O(n log(M+1)) | Finding the maximum M takes O(n). The search then evaluates at most O(log(M+1)) divisors, each with an O(n) feasibility scan. |
| Auxiliary Space | O(1) | Keep only search bounds, a candidate, and a running sum. |
| Output Space | O(1) | Return the smallest feasible divisor. |

## 11. Quick Revision Notes

- Pattern: binary search on a nonincreasing rounded sum.
- High starts feasible at the largest array value.
- Positive ceiling division is 1+(x−1)/d.
- O(n log(M+1)) time, O(1) auxiliary space.
- Search for the first divisor whose rounded total fits.

## 12. References

- [LeetCode 1283 — Find the Smallest Divisor Given a Threshold](https://leetcode.com/problems/find-the-smallest-divisor-given-a-threshold/description/)
