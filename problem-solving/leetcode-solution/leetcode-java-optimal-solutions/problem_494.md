# LeetCode 494 — Target Sum

## 1. Problem Statement

Assign either a plus or minus sign to each array position and count the assignments whose signed sum equals target. Equal values at different positions represent independent choices. In particular +0 and −0 are different sign assignments. Preserve the array.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 494 |
| Difficulty | Medium |
| Primary Pattern | Dynamic Programming |
| Supporting Patterns | Subset sum, counting, algebraic transformation |
| Data Structures | Primitive count row |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/target-sum/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `nums=[1,1,1,1,1], target=3` | `5` | Choose any one occurrence to receive a minus sign. |
| `nums=[0,1], target=1` | `2` | The zero can have either sign. |

### Constraints

- There are 1 through 20 values in `[0,1000]`. Their total S is at most 1000, and target lies in `[−1000,1000]`.
- Counts fit int since at most `2²⁰` sign assignments exist.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

If selected negatives have original-value sum N, the expression equals S−2N. Counting assignments therefore becomes counting index subsets of a fixed total, using target sign symmetry to choose the smaller side.

### 2.2 Pattern Recognition

Each sign choice is independent and each value is used once. A small nonnegative total favors 0/1 subset-count DP instead of enumerating all signs.

### 2.3 Optimal Strategy

Flip all signs in thought when target is negative, then count negative subsets totaling `(S−|target|)/2`. Reject a negative or odd numerator. Initialize one way for total zero and update sums backward for each item.

### 2.4 Why This Approach?

The transformation avoids negative DP indices and counts the smaller side. Backward updates let one row preserve the previous-item counts.

## 3. Interview Explanation

I would convert the sign assignment into a subset count. If the array total is S and the positions with a minus sign sum to N, the expression is S minus twice N. Flipping all signs gives a one-to-one correspondence between answers for target and its absolute value, so I can count subsets for the smaller required sum. If the difference is negative or odd, there is no solution. Otherwise I keep a row of how many subsets achieve each sum and start with one empty subset at zero. I scan sums backward per item so every position is used at most once. A zero doubles each count, correctly representing both sign choices. The time is O(n(g+1)) and auxiliary space is O(g+1) for subset goal g.

## 4. Step-by-Step Algorithm

1. Sum the inputs and compute the difference between that sum and the absolute target.
2. Return zero if the difference is negative or odd. Divide the difference by two to obtain g.
3. Initialize `ways[0]=1` and the other counts to zero.
4. For each value, visit feasible sums from g down to that value inclusive and add the count at sum minus value.
5. Return the count in slot g.

## 5. Optimal Java Solution

```java
class Solution {
    public int findTargetSumWays(int[] nums, int target) {
        int total = 0;
        for (int value : nums) {
            total += value;
        }
        int difference = total - Math.abs(target);
        if (difference < 0 || (difference & 1) != 0) {
            return 0;
        }
        int goal = difference / 2;
        int[] ways = new int[goal + 1];
        ways[0] = 1;
        for (int value : nums) {
            for (int sum = goal; sum >= value; sum--) {
                ways[sum] += ways[sum - value];
            }
        }
        return ways[goal];
    }
}
```

### Code Explanation

Ascending input indices distinguish equal values at different positions. When value is zero, a cell adds its own old count once, doubling match choices without an extra zero case.

## 6. Detailed Dry Run

### 6.1 Input

`nums=[1,1,2,0], target=2`.

### 6.2 Initial State

S is 4, the difference is 2, and g is 1. The row is `[1,0]`.

```mermaid
flowchart TD
    A["Previous item row: ways[s]"] -->|"Choose plus, omit from negative subset"| C["Current ways[s]"]
    B["Previous item row: ways[s-value]"] -->|"Choose minus, include in negative subset"| C
```

### 6.3 Execution Trace

| Processed position | Value | Updated totals | Row after |
| --- | --- | --- | --- |
| 0 | 1 | 1 gains ways[0]=1 | [1,1] |
| 1 | 1 | 1 gains ways[0]=1 | [1,2] |
| 2 | 2 | None | [1,2] |
| 3 | 0 | 1 and 0 both double | [2,4] |

### 6.4 Final State and Output

Return 4. Either 1 can receive minus, and the zero may receive either sign.

## 7. Correctness Reasoning

For absolute target T, an assignment yields T exactly when its negative positions sum to (S−T)/2, and the subset determines every sign. For original negative target, flipping all signs preserves the number of assignments. DP subsets of each prefix either avoid the current position or include it, corresponding to old counts at total s and total s−value. Backward traversal supplies those old values, including the self-add for zero. Induction gives the exact subset count at g.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| All zeros | `[0,0], 0` | `4` | Two choices per zero. |
| Unreachable parity | `[2,4], 1` | `0` | Difference is odd. |
| Outside signed range | `[1,2], 4` | `0` | Cannot exceed total. |
| Negative target | `[1,1,2,0], -2` | `4` | Sign-flip symmetry. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Independent sign choices with bounded total can be rewritten as choosing a subset of one sign.

### 9.2 Problem-Solving Mental Model

Express positive and negative contributions in terms of the same total, then count index subsets.

### 9.3 Key Insight to Remember

The equation S−2N=T turns signed assignments into 0/1 subset counting.

### 9.4 Common Mistakes and Pitfalls

Check parity before dividing, update backward, and count zero as two sign choices.

### 9.5 Interviewer Expectations

Show the bijection, justify the state direction, and explain count bounds.

### 9.6 Pattern Transfer

Partition Equal Subset Sum (416) also transforms a partition into a subset target, with existence in place of counting.

### 9.7 Memory Hook

Solve for the minus-sign subset, then count it backward.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(n(g+1)).** For n values and feasible subset target g=(S−|target|)/2, sum the input once and update at most g+1 states per value. Impossible targets are rejected after the initial scan.

### 10.2 Space Complexity

**O(g+1) auxiliary.** One row covers totals zero through g. **O(1) output.** Return one count, bounded by 2^n.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(n(g+1)) | For n values and feasible subset target g=(S−|target|)/2, sum the input once and update at most g+1 states per value. Impossible targets are rejected after the initial scan. |
| Auxiliary Space | O(g+1) | One row covers totals zero through g. |
| Output Space | O(1) | Return one count, bounded by 2^n. |

## 11. Quick Revision Notes

- Pattern: algebra plus 0/1 counting DP.
- Goal is (S−|target|)/2 when valid.
- Initialize the empty subset and double on zeros.
- Bounds: O(n(g+1)) time and O(g+1) space.
- Hook: signs become subset membership.
- Time O(n(g+1)). Auxiliary space O(g+1).
- Solve for the minus-sign subset, then count it backward.

## 12. References

- [LeetCode 494 — Target Sum](https://leetcode.com/problems/target-sum/description/)
