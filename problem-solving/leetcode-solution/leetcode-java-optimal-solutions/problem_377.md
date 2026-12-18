# LeetCode 377 — Combination Sum IV

## 1. Problem Statement

Count ordered sequences of values from nums that sum to target. Each available positive value can be reused any number of times, and different orders count separately. Return the number of sequences. The input stays unchanged.

### Problem Information

| Attribute | Details |
| --- | --- |
| LeetCode Number | 377 |
| Difficulty | Medium |
| Primary Pattern | Dynamic Programming |
| Supporting Patterns | Ordered sequences, saturation arithmetic |
| Data Structures | Primitive count table |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/combination-sum-iv/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| nums = [1,2,3], target = 4 | 7 | For instance, [1,3] and [3,1] are counted individually. |
| nums = [9], target = 3 | 0 | No value can participate. |

### Constraints

- 1 ≤ nums.length ≤ 200, with distinct values in [1,1000], and 1 ≤ target ≤ 1000.
- The final count fits a signed 32-bit integer. Intermediate counts at unrelated sums need not fit.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

Any nonempty sequence has a unique last value. Removing it gives an ordered sequence for a smaller sum. Positivity makes those smaller states available before the current one.

### 2.2 Pattern Recognition

The same target remainder recurs across many ordered choices. Counting by last element and processing totals in increasing order captures order naturally.

### 2.3 Optimal Strategy

Initialize the empty-sequence count for sum zero to one. For each next sum, add the counts for every admissible last value. Saturate counts at Integer.MAX_VALUE+1, which protects irrelevant large states without losing any possible legal final answer.

### 2.4 Why This Approach?

The DP avoids generating sequences explicitly. Saturation works because counts are nonnegative additions and the requested output is guaranteed below the cap.

## 3. Interview Explanation

I would define ways of a sum as the number of ordered sequences that make it. The empty sequence gives one way to make zero. For a positive sum I choose the last value, and the prefix can be any sequence that makes the remaining sum. Those cases are disjoint by their final value. I iterate sums from smallest to largest so every remaining sum is already computed, and iterate the candidate values inside that loop to count different orders. Even though the target fits in an int, an unrelated smaller sum might have a huge count, so I cap all state additions at one above the maximum int. Counts never decrease under addition, which makes this safe for any final count in range.

## 4. Step-by-Step Algorithm

1. Allocate ways[0..target] and seed ways[0] with one.
2. For each sum from one to target, add ways[sum−value] for every value at most the sum.
3. When the tally reaches the cap, keep it there and stop adding to that state.
4. Return the target entry as int.

## 5. Optimal Java Solution

```java
class Solution {
    public int combinationSum4(int[] nums, int target) {
        final long cap = (long) Integer.MAX_VALUE + 1;
        long[] ways = new long[target + 1];
        ways[0] = 1;
        for (int sum = 1; sum <= target; sum++) {
            long count = 0;
            for (int value : nums) {
                if (value <= sum) {
                    count += ways[sum - value];
                    if (count >= cap) {
                        count = cap;
                        break;
                    }
                }
            }
            ways[sum] = count;
        }
        return (int) ways[target];
    }
}
```

### Code Explanation

The long cap is one more than Integer.MAX_VALUE, so two capped operands can be added safely before another cap check. The guaranteed final result never equals the cap.

## 6. Detailed Dry Run

### 6.1 Input

nums = [1,2,3], target = 4.

### 6.2 Initial State

ways = [1,0,0,0,0].

### 6.3 Execution Trace

| Sum | Contributions by final value 1,2,3 | ways[sum] |
| --- | --- | --- |
| 1 | 1, —, — | 1 |
| 2 | 1,1, — | 2 |
| 3 | 2,1,1 | 4 |
| 4 | 4,2,1 | 7 |

### 6.4 Final State and Output

Return 7.

## 7. Correctness Reasoning

For a sum s>0, partition valid sequences by their final value v. Removing v bijects that class with sequences of sum s−v. Since v is positive, all required states have already been computed. This proves the uncapped recurrence and base case. For nonnegative addends, capping an intermediate at a fixed limit gives the same capped total as capping only after the whole sum, so the algorithm maintains exactly min(trueCount, cap) at every state. At the target the promised true count lies below the cap, making the result exact.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Unreachable | [9], target 3 | 0 | No transition is legal. |
| Multiple orders | [1,2,3], target 4 | 7 | Counts all ordered sequences. |
| Repeated value | [2], target 6 | 1 | Reuse a number three times. |
| Unrelated huge count | [2,4,6], target 999 | 0 | Even-sum states can saturate safely. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Look for reusable positive values, ordered counts, and a bounded target.

### 9.2 Problem-Solving Mental Model

Partition sequences by their final choice and use the total as a topological order.

### 9.3 Key Insight to Remember

An outer loop over sums counts order, since each transition chooses a final element.

### 9.4 Common Mistakes and Pitfalls

Seed sum zero, avoid assuming all intermediate counts fit int, and keep the candidate loop inside the sum loop.

### 9.5 Interviewer Expectations

Derive the unique-last-choice recurrence. For the negative-number follow-up, explain that mixed signs can create zero-sum cycles, so a length or usage bound is needed for a generally finite count.

### 9.6 Pattern Transfer

The same ordered DP counts words or paths whose transitions have positive lengths and a required total.

### 9.7 Memory Hook

Count prefixes by choosing each possible last number.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(nT) worst case.** For n candidate values and target T, compute T states and scan up to n values for each.

### 10.2 Space Complexity

**O(T) auxiliary.** Store one capped count per sum from zero through T. **O(1) output.** Return the promised int-range target count.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
| --- | --- | --- |
| Time Complexity | O(nT) worst case | For n candidate values and target T, compute T states and scan up to n values for each. |
| Auxiliary Space | O(T) | Store one capped count per sum from zero through T. |
| Output Space | O(1) | Return the promised int-range target count. |

## 11. Quick Revision Notes

- Pattern: count ordered sequences with sum DP.
- Define ways[0]=1 for the empty prefix.
- Use positive lengths and saturate irrelevant oversized states.
- O(nT) worst case time, O(T) auxiliary space.
- Count prefixes by choosing each possible last number.

## 12. References

- [LeetCode 377 — Combination Sum IV](https://leetcode.com/problems/combination-sum-iv/description/)
