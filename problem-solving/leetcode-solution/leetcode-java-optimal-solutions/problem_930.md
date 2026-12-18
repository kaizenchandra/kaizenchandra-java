# LeetCode 930 — Binary Subarrays With Sum

## 1. Problem Statement

Count the nonempty contiguous subarrays of a binary array whose sum equals goal. Return the count and leave the input unchanged.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 930 |
| Difficulty | Medium |
| Primary Pattern | Sliding Window |
| Supporting Patterns | At-most subtraction, nonnegative sums |
| Data Structures | Two moving window states |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/binary-subarrays-with-sum/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `[1,0,1,0,1], goal=2` | `4` | Four intervals contain exactly two ones. |
| `[0,0,0], goal=0` | `6` | Every nonempty interval qualifies. |

### Constraints

- `1 ≤ nums.length ≤ 30,000`; every value is zero or one, and `0 ≤ goal ≤ nums.length`.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

Exactly goal equals the set difference between windows with sum at most goal and sum below goal. Nonnegative values make each set a contiguous range of possible starts.

### 2.2 Pattern Recognition

For a fixed right endpoint, deleting from the left cannot increase the sum. That monotonicity permits two sliding boundaries.

### 2.3 Optimal Strategy

Track the earliest left start for each of the conditions sum≤goal and sum<goal. Add the difference of their left positions for every right endpoint.

### 2.4 Why This Approach?

This counts many starts at once without a prefix-frequency table. A below-goal window is allowed to become empty when goal is zero.

## 3. Interview Explanation

I would count exactly goal by comparing two sliding windows ending at the same right index. One allows sums up to goal and the other allows sums strictly below goal. Since all values are nonnegative, moving the left boundary right only lowers or preserves the sum. I can shrink each window until it reaches the earliest feasible start, and every later start also satisfies the same bound. The starts from the first boundary up to the second boundary therefore contribute exactly goal. When goal is zero, no nonempty window can be below it, so that boundary can move one position past the right edge. I add the difference for each right index. Both left boundaries move only forward, making the time linear and the working space constant.

## 4. Step-by-Step Algorithm

1. Initialize both left positions and sums to zero.
2. For each right index, add its value to both running sums.
3. Shrink the first while it exceeds goal. Shrink the second while it is nonempty and its sum is at least goal.
4. Add leftBelow minus leftAtMost to the total.
5. Return the accumulated count.

## 5. Optimal Java Solution

```java
class Solution {
    public int numSubarraysWithSum(int[] nums, int goal) {
        int leftAtMost = 0;
        int leftBelow = 0;
        int atMost = 0;
        int below = 0;
        int total = 0;
        for (int right = 0; right < nums.length; right++) {
            atMost += nums[right];
            below += nums[right];
            while (atMost > goal) {
                atMost -= nums[leftAtMost++];
            }
            while (leftBelow <= right && below >= goal) {
                below -= nums[leftBelow++];
            }
            total += leftBelow - leftAtMost;
        }
        return total;
    }
}
```

### Code Explanation

The lower-budget loop has a nonempty guard, allowing goal zero without indexing into an empty window. When no nonempty start qualifies its left position is right+1.

## 6. Detailed Dry Run

### 6.1 Input

`nums=[1,0,1,0,1], goal=2`.

### 6.2 Initial State

Both left boundaries are zero and total zero.

### 6.3 Execution Trace

| Right | Incoming | Left for at most 2 | Left for below 2 | Added |
| --- | --- | --- | --- | --- |
| 0 | 1 | 0 | 0 | 0 |
| 1 | 0 | 0 | 0 | 0 |
| 2 | 1 | 0 | 1 | 1 |
| 3 | 0 | 0 | 1 | 1 |
| 4 | 1 | 1 | 3 | 2 |

### 6.4 Final State and Output

Return 4.

## 7. Correctness Reasoning

A previously invalid start cannot become valid after appending a nonnegative value. Shrinking therefore finds the earliest feasible start in each budget, and all later nonempty starts qualify by monotonicity. The feasible starts for sum below goal form a suffix of those for sum at most goal. Their difference is exactly the set of starts for sum equal to goal. Summing over right endpoints counts each interval once.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| All zero | `[0,0,0],0` | `6` | Below-goal range empty. |
| Unreachable | `[0,0],1` | `0` | Boundaries coincide. |
| Full span | `[1,0,1],2` | `1` | Unique qualifying interval. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Exact additive target and nonnegative entries allow subtraction of monotone at-most windows.

### 9.2 Problem-Solving Mental Model

At each right endpoint determine two earliest starts and count the interval between them.

### 9.3 Key Insight to Remember

Left-boundary difference counts every qualifying start in constant time.

### 9.4 Common Mistakes and Pitfalls

Distinguish strict below from at most and prevent reading beyond right when the below window empties.

### 9.5 Interviewer Expectations

Prove monotonicity and explicitly cover a zero target.

### 9.6 Pattern Transfer

Subarrays with K Different Integers (992) similarly subtracts two monotone windows.

### 9.7 Memory Hook

Subtract the starts for below goal from the starts for at most goal.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(n).** Each of n values enters both windows and each left boundary advances at most n times.

### 10.2 Space Complexity

**O(1) auxiliary.** Two indices and sums plus scalar result state. **O(1) output.** Return one count, bounded by n(n+1)/2.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(n) | Each of n values enters both windows and each left boundary advances at most n times. |
| Auxiliary Space | O(1) | Two indices and sums plus scalar result state. |
| Output Space | O(1) | Return one count, bounded by n(n+1)/2. |

## 11. Quick Revision Notes

- Pattern is simultaneous at-most windows.
- With goal zero, the below-goal window has no nonempty interval.
- Time O(n). Auxiliary space O(1).
- Subtract the starts for below goal from the starts for at most goal.

## 12. References

- [LeetCode 930 — Binary Subarrays With Sum](https://leetcode.com/problems/binary-subarrays-with-sum/description/)
