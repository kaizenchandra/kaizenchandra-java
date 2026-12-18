# LeetCode 334 — Increasing Triplet Subsequence

## 1. Problem Statement

Determine whether the array has indices i<j<k with `nums[i] < nums[j] < nums[k]`. Elements need not be adjacent. Preserve the array.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 334 |
| Difficulty | Medium |
| Primary Pattern | Greedy Algorithms |
| Supporting Patterns | Minimum subsequence tails |
| Data Structures | Two scalar tail values |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/increasing-triplet-subsequence/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `[2,1,5,0,4,6]` | `true` | Indices for 0,4,6 are increasing. |
| `[5,4,3,2,1]` | `false` | No increasing pair exists. |

### Constraints

- `1 ≤ nums.length ≤ 500,000`; values span the signed 32-bit integer range.
- The follow-up asks for linear time and constant auxiliary space.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

For each of lengths one and two, a smaller feasible ending value can only make a future extension easier.

### 2.2 Pattern Recognition

This is an existence query for a fixed, very short strictly increasing subsequence. Track extremal tails rather than all candidate pairs.

### 2.3 Optimal Strategy

Keep the smallest observed value and the smallest second value of any increasing pair. Replace the first tail on a smaller or equal number, otherwise replace the second on a smaller or equal number. If neither is possible, the number extends an existing pair.

### 2.4 Why This Approach?

Each tail summarizes every feasible prefix subsequence of that length for purposes of future extension, so no richer history is required.

## 3. Interview Explanation

I would keep two values while scanning from left to right. The first is the smallest value seen so far. The second is the smallest ending value of an increasing pair seen so far. A number at or below the first value can improve that first tail. Otherwise it is larger than some earlier value, so it can create an increasing pair. If it is at or below the second tail, I keep it as the new smallest pair ending. If it is greater than the second tail, I already have a valid earlier pair and this number completes a triplet. The pair still has a valid witness even if the stored smallest value changes later. Using less-than-or-equal for updates preserves strict increases. Time is linear and space is constant.

## 4. Step-by-Step Algorithm

1. Initialize both tails to the largest int.
2. For each value, update the length-one tail when value is at most it.
3. Otherwise update the length-two tail when value is at most it.
4. If the value is greater than both, return true. Return false if the scan completes.

## 5. Optimal Java Solution

```java
class Solution {
    public boolean increasingTriplet(int[] nums) {
        int first = Integer.MAX_VALUE;
        int second = Integer.MAX_VALUE;
        for (int value : nums) {
            if (value <= first) {
                first = value;
            } else if (value <= second) {
                second = value;
            } else {
                return true;
            }
        }
        return false;
    }
}
```

### Code Explanation

The maximum int sentinel also acts as a legitimate value. A maximum-int second value cannot be extended by any valid int, so sharing its representation with an unset pair is harmless.

## 6. Detailed Dry Run

### 6.1 Input

`[2,1,5,0,4,6]`.

### 6.2 Initial State

Both tails are Integer.MAX_VALUE.

### 6.3 Execution Trace

| Value | Action | One tail | Two tail |
| --- | --- | --- | --- |
| 2 | New minimum | 2 | ∞ |
| 1 | New minimum | 1 | ∞ |
| 5 | Pair 1,5 | 1 | 5 |
| 0 | New minimum | 0 | 5 |
| 4 | Pair 0,4 improves second tail | 0 | 4 |
| 6 | Extends a pair ending 4 | 0 | 4 |

### 6.4 Final State and Output

Return true, witnessed by [0,4,6].

## 7. Correctness Reasoning

The first state is the smallest seen value. A new value above it can form a pair by using a previously seen smaller value, so taking the minimum into the second state is valid. A new value no larger than the first cannot create any strict pair, so the second state stays exact. If a value exceeds the second state then an earlier valid pair can be extended. Conversely any triplet's final value is greater than the available pair tail by the time it is scanned, so a triplet cannot be missed.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Too short | `[1,2]` | `false` | No third position. |
| All equal | `[3,3,3]` | `false` | Strict comparisons required. |
| Updated minimum after pair | `[2,4,1,5]` | `true` | Existing pair [2,4] remains valid. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Existence of a fixed-length increasing subsequence allows finite tail state.

### 9.2 Problem-Solving Mental Model

Ask what ending value would make each type of partial solution easiest to extend.

### 9.3 Key Insight to Remember

The second tail has its own earlier witness and need not be paired with the current first tail.

### 9.4 Common Mistakes and Pitfalls

Do not use strict less-than when updating the tails or require adjacency.

### 9.5 Interviewer Expectations

Explain why the two tail values need not themselves form the same pair at all times.

### 9.6 Pattern Transfer

Longest Increasing Subsequence (300) generalizes the tail idea to arbitrary lengths.

### 9.7 Memory Hook

Maintain the smallest one- and two-value endings.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(n).** Test every value at most once and return early if it extends a length-two subsequence.

### 10.2 Space Complexity

**O(1) auxiliary.** Store two tail values. **O(1) output.** Return a boolean.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(n) | Test every value at most once and return early if it extends a length-two subsequence. |
| Auxiliary Space | O(1) | Store two tail values. |
| Output Space | O(1) | Return a boolean. |

## 11. Quick Revision Notes

- Pattern is greedy subsequence tails.
- Equality replaces a tail and never extends length.
- Time O(n). Auxiliary space O(1).
- Maintain the smallest one- and two-value endings.

## 12. References

- [LeetCode 334 — Increasing Triplet Subsequence](https://leetcode.com/problems/increasing-triplet-subsequence/description/)
