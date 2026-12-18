# LeetCode 2357 — Make Array Zero by Subtracting Equal Amounts

## 1. Problem Statement

Given a nonnegative integer array, repeatedly choose a positive integer no greater than the smallest positive current value and subtract it from every positive entry. Zeros remain zero. Return the minimum number of operations required to make all entries zero. The implementation leaves the input unchanged.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 2357 |
| Difficulty | Easy |
| Primary Pattern | Frequency Counting |
| Supporting Patterns | Mathematical invariant, greedy bound |
| Data Structures | Boolean presence table |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/make-array-zero-by-subtracting-equal-amounts/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `[1,5,0,3,5]` | `3` | Subtract 1, then 2, then 2. |
| `[0]` | `0` | The goal already holds. |

### Constraints

- `1 ≤ nums.length ≤ 100`, with `0 ≤ nums[i] ≤ 100`.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

Positive levels remain distinct under a common subtraction unless the smallest level reaches zero. Thus one operation can eliminate at most one distinct positive level.

### 2.2 Pattern Recognition

All still-positive elements move together, preserving their differences. Grouping equal values avoids simulating each operation.

### 2.3 Optimal Strategy

Count the distinct values greater than zero in a boolean table. Choosing the current smallest positive level at every operation attains exactly that count.

### 2.4 Why This Approach?

The greedy argument proves a tight lower and upper bound. The code needs only to count initial levels.

## 3. Interview Explanation

I would track distinct positive values instead of individual array positions. When the operation subtracts the same amount from all positive entries, unequal positive levels stay unequal and equal values stay together. Because the subtraction cannot exceed the smallest positive value, at most one distinct level can disappear in an operation. That gives a lower bound equal to the number of distinct positive values we start with. I can also achieve it by choosing the smallest positive value each time, which eliminates exactly that level. So I do not need to simulate the operations. I scan the array, ignore zeros, and count each positive value once using a small presence table. Time is linear and the table size is fixed.

## 4. Step-by-Step Algorithm

1. Allocate flags for values 0 through 100.
2. For each positive value whose flag is unset, set its flag and increment the count.
3. Return the count without modifying the array.

## 5. Optimal Java Solution

```java
class Solution {
    public int minimumOperations(int[] nums) {
        boolean[] seen = new boolean[101];
        int count = 0;
        for (int value : nums) {
            if (value > 0 && !seen[value]) {
                seen[value] = true;
                count++;
            }
        }
        return count;
    }
}
```

### Code Explanation

The flag indicates whether a positive level already contributed to the answer. Zeros are filtered before testing its flag.

## 6. Detailed Dry Run

### 6.1 Input

`nums=[1,5,0,3,5]`.

### 6.2 Initial State

Every flag is false and the count is zero.

### 6.3 Execution Trace

| Value | Flag before | Action | Count |
| --- | --- | --- | --- |
| 1 | False | Mark 1 | 1 |
| 5 | False | Mark 5 | 2 |
| 0 | Ignored | None | 2 |
| 3 | False | Mark 3 | 3 |
| 5 | True | None | 3 |

### 6.4 Final State and Output

Return 3. The three positive levels vanish in ascending order under minimum-level subtraction.

## 7. Correctness Reasoning

Any two unequal positive values differ by the same amount after a legal operation as long as both remain positive. Only the minimum positive level can reach zero, so the distinct positive count falls by at most one. Choosing that minimum makes it fall by exactly one. The number of initial distinct positive levels is therefore the minimum number of operations.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| All zero | `[0,0]` | `0` | No positive levels. |
| Equal positives | `[8,8,0]` | `1` | One shared level. |
| Maximum key | `[0,1,100]` | `2` | Both bitmap endpoints covered. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

A uniform update preserves gaps between positive values.

### 9.2 Problem-Solving Mental Model

Find how many distinct groups a single operation can remove and exhibit a choice that removes that many.

### 9.3 Key Insight to Remember

One minimum-level subtraction eliminates one positive value class.

### 9.4 Common Mistakes and Pitfalls

Ignore zero and keep repeated positive values in the same class.

### 9.5 Interviewer Expectations

Prove the lower bound as well as the feasible greedy strategy.

### 9.6 Pattern Transfer

Reduce Array Size to The Half (1338) also operates on whole value classes, but there the class sizes affect the objective.

### 9.7 Memory Hook

Count positive levels, not individual elements.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(n+U).** Inspect n entries and allocate U+1 flags, where the maximum permitted value U is 100. This is O(n) for the fixed domain.

### 10.2 Space Complexity

**O(U) auxiliary.** The fixed-domain presence table uses 101 entries. **O(1) output.** Return one operation count.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(n+U) | Inspect n entries and allocate U+1 flags, where the maximum permitted value U is 100. This is O(n) for the fixed domain. |
| Auxiliary Space | O(U) | The fixed-domain presence table uses 101 entries. |
| Output Space | O(1) | Return one operation count. |

## 11. Quick Revision Notes

- Pattern is counting distinct values from a greedy invariant.
- Subtracting uniformly preserves the gaps of remaining levels.
- Time O(n+U). Auxiliary space O(U).
- Count positive levels, not individual elements.

## 12. References

- [LeetCode 2357 — Make Array Zero by Subtracting Equal Amounts](https://leetcode.com/problems/make-array-zero-by-subtracting-equal-amounts/description/)
