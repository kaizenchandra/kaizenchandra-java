# LeetCode 724 — Find Pivot Index

## 1. Problem Statement

Find the leftmost index whose strictly preceding values sum to the same value as its strictly following values. Neither side includes the pivot itself. The sum of an empty side is zero. Return −1 if no pivot exists and preserve the input.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 724 |
| Difficulty | Easy |
| Primary Pattern | Prefix Sum |
| Supporting Patterns | Left/right balance |
| Data Structures | Running and total sums |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/find-pivot-index/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `[1,7,3,6,5,6]` | `3` | Both sides of index 3 sum to 11. |
| `[2,1,-1]` | `0` | The right side sums to zero like the empty left side. |

### Constraints

- `1 ≤ nums.length ≤ 10,000`; values lie from −1000 through 1000.
- All prefix and suffix sums fit int.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

With the total and the sum strictly before index i, the strictly following sum is total minus left minus the pivot value.

### 2.2 Pattern Recognition

An equality between two adjacent interval sums around a moving pivot can be tested with a running prefix sum.

### 2.3 Optimal Strategy

Compute total once. Scan from left to right, checking left against total−left−current before adding current to left.

### 2.4 Why This Approach?

Both balances are computed in constant work per index, and returning at the first equality enforces the leftmost rule.

## 3. Interview Explanation

I would compute the total sum of the array first. Then I scan candidate pivots from left to right while maintaining the sum strictly before the current index. The right side is whatever remains after subtracting that left sum and the pivot value from the total. If the two sides match, I can return the current index immediately, because the scan order guarantees it is the leftmost match. If they do not match, I add the current value to the running left sum before moving to the next index. Starting the left sum at zero handles a pivot at index zero, and negative values are fine because I only compare exact sums. The method takes two linear passes and constant space.

## 4. Step-by-Step Algorithm

1. Add all elements to obtain total.
2. Initialize left to zero.
3. For each index compute right=total−left−nums[i] and return i if left equals right.
4. Add nums[i] to left and continue, or return −1 after all indices.

## 5. Optimal Java Solution

```java
class Solution {
    public int pivotIndex(int[] nums) {
        int total = 0;
        for (int value : nums) {
            total += value;
        }

        int left = 0;
        for (int i = 0; i < nums.length; i++) {
            int right = total - left - nums[i];
            if (left == right) {
                return i;
            }
            left += nums[i];
        }
        return -1;
    }
}
```

### Code Explanation

Updating left after the comparison excludes the pivot from both sides. The sum bound is at most ten million by magnitude, so int suffices.

## 6. Detailed Dry Run

### 6.1 Input

`nums=[1,7,3,6,5,6]`.

### 6.2 Initial State

Total is 28 and left is zero.

### 6.3 Execution Trace

| Index | Pivot value | Left | Right | Match? |
| --- | --- | --- | --- | --- |
| 0 | 1 | 0 | 27 | No |
| 1 | 7 | 1 | 20 | No |
| 2 | 3 | 8 | 17 | No |
| 3 | 6 | 11 | 11 | Yes |

### 6.4 Final State and Output

Return index 3.

## 7. Correctness Reasoning

Before testing index i, left is the sum of exactly the earlier positions by initialization and the previous update. Subtracting left and the current value from the total leaves exactly the later positions, so equality is necessary and sufficient for a pivot. The first equality is the smallest index. Exhaustion proves no index qualifies.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Singleton | `[9]` | `0` | Both sides are empty. |
| Several pivots | `[0,0,0]` | `0` | Return leftmost. |
| No pivot | `[1,2,3]` | `-1` | All comparisons fail. |
| Last position | `[-1,1,4]` | `2` | Empty right side equals left zero. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

A left/right partition of a known array total needs only one running side sum.

### 9.2 Problem-Solving Mental Model

Compute the complement of the prefix and explicitly exclude the pivot.

### 9.3 Key Insight to Remember

One total and one running sum are enough to recover both sides.

### 9.4 Common Mistakes and Pitfalls

Remove the pivot from the right formula and update left only after checking.

### 9.5 Interviewer Expectations

Show boundary cases and explain why negative numbers need no special treatment.

### 9.6 Pattern Transfer

Range Sum Query - Immutable (303) uses the same prefix difference identity.

### 9.7 Memory Hook

Right is total minus left minus the pivot.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(n).** Sum n numbers once, then inspect each possible pivot at most once.

### 10.2 Space Complexity

**O(1) auxiliary.** Keep only the total and current left sum. **O(1) output.** Return an index or −1.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(n) | Sum n numbers once, then inspect each possible pivot at most once. |
| Auxiliary Space | O(1) | Keep only the total and current left sum. |
| Output Space | O(1) | Return an index or −1. |

## 11. Quick Revision Notes

- Pattern is a two-pass running balance.
- Scan left to right to enforce the earliest valid index.
- Time O(n). Auxiliary space O(1).
- Right is total minus left minus the pivot.

## 12. References

- [LeetCode 724 — Find Pivot Index](https://leetcode.com/problems/find-pivot-index/description/)
