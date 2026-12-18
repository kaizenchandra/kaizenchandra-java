# LeetCode 169 — Majority Element

## 1. Problem Statement

Return the value that occurs strictly more than half the time in the nonempty integer array. The input guarantees such a value exists. The array is preserved.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 169 |
| Difficulty | Easy |
| Primary Pattern | Greedy Algorithms |
| Supporting Patterns | Boyer–Moore majority vote; pair cancellation |
| Data Structures | Integer array and scalar state |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/majority-element/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `[3,2,3]` | `3` | It occupies two of three positions. |
| `[2,2,1,1,1,2,2]` | `2` | It occupies four of seven positions. |

### Constraints

- `1 <= n == nums.length <= 50,000`.
- `-10^9 <= nums[i] <= 10^9`, and a strict majority is guaranteed.
- The follow-up requests linear time and constant extra space.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

Removing two different values cannot destroy a strict majority. Repeatedly cancel such pairs while representing all currently uncanceled elements by one value and its count.

### 2.2 Pattern Recognition

The strict greater-than-half condition implies resilience to pairwise cancellation. The guaranteed existence eliminates the need for a validation pass.

### 2.3 Optimal Strategy

Start with zero balance. A zero balance lets the current element become candidate. Match increases the balance and mismatch consumes one vote.

### 2.4 Why This Approach?

The candidate and balance summarize all uncanceled observations using two scalars. Frequency maps and sorting are unnecessary under the stated guarantee.

## 3. Interview Explanation

I can use the fact that the majority occurs more often than all other values combined. If I remove a pair of different values, I remove at most one occurrence of the majority, so its lead over the rest stays positive. I'll simulate those pair removals in one scan. I keep a candidate and a balance for unmatched copies of it. If the new value matches, I add a vote. Otherwise I pair it with one outstanding candidate vote and cancel both. When the balance is zero, the next value starts a new candidate. A real majority must still have a surplus after all cancellations, so the final candidate is the answer. That takes one pass and constant space.

## 4. Step-by-Step Algorithm

1. Initialize balance to zero and a candidate variable.
2. For every value, assign it as candidate if the balance is zero.
3. Increase the balance if the value equals the candidate, or decrease it otherwise.
4. Return the final candidate, using the guarantee of a strict majority.

## 5. Optimal Java Solution

```java
class Solution {
    public int majorityElement(int[] nums) {
        int candidate = 0;
        int balance = 0;
        for (int value : nums) {
            if (balance == 0) {
                candidate = value;
            }
            balance += value == candidate ? 1 : -1;
        }
        return candidate;
    }
}
```

### Code Explanation

The candidate's initial value is irrelevant because the first element replaces it. Balance is an uncanceled count rather than the count of all appearances seen.

## 6. Detailed Dry Run

### 6.1 Input

`nums = [2,2,1,1,1,2,2]`.

### 6.2 Initial State

Candidate 0, balance 0.

### 6.3 Execution Trace

| Value | Candidate after | Balance after | Action |
| --- | --- | --- | --- |
| 2 | 2 | 1 | Start a candidate. |
| 2 | 2 | 2 | Keep vote. |
| 1 | 2 | 1 | Cancel. |
| 1 | 2 | 0 | Cancel. |
| 1 | 1 | 1 | Start a candidate. |
| 2 | 1 | 0 | Cancel. |
| 2 | 2 | 1 | Start a candidate. |

### 6.4 Final State and Output

Return 2. The trace leaves an unmatched copy of the guaranteed majority.

## 7. Correctness Reasoning

After each step, the processed prefix can be partitioned into pairs of unequal values and balance copies of the candidate. A match adds a copy and a mismatch forms one unequal pair, preserving the partition. Every pair contains at most one copy of the true majority, so canceling pairs cannot leave zero copies of that value. The remaining copies all agree with the candidate, hence it equals the majority.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Single negative | `[-5]` | `-5` | Candidate initialization handles any valid value. |
| Interleaving | `[1,2,1,2,1]` | `1` | Several balance resets. |
| All identical | `[0,0,0]` | `0` | No cancellations. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

A guaranteed strict majority is stronger than simply requesting the most frequent value.

### 9.2 Problem-Solving Mental Model

Look for a reduction that preserves the desired value while discarding information about competitors.

### 9.3 Key Insight to Remember

One majority vote can be canceled by only one nonmajority vote, leaving a positive surplus.

### 9.4 Common Mistakes and Pitfalls

An unconditional reset on every mismatch loses uncanceled votes. Without the existence guarantee, the candidate would require verification.

### 9.5 Interviewer Expectations

Use cancellation in the proof and distinguish balance from a raw frequency count.

### 9.6 Pattern Transfer

Voting schemes for lower frequency thresholds need several candidate balances, because more than one value can qualify.

### 9.7 Memory Hook

Cancel unlike pairs and keep the survivor.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**Θ(n) worst case.** Process each of n elements with constant work.

### 10.2 Space Complexity

**O(1) auxiliary.** Store a current candidate and one balance. **O(1) output.** Return one value.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | Θ(n) worst case | Process each of n elements with constant work. |
| Auxiliary Space | O(1) | Store a current candidate and one balance. |
| Output Space | O(1) | Return one value. |

## 11. Quick Revision Notes

- Pattern and state — Boyer–Moore candidate and balance.
- Invariant — unmatched votes all belong to the candidate.
- Boundary — a strict majority always exists here.
- Pitfall — take a new candidate only at balance zero.
- Time Θ(n) worst case. Auxiliary space O(1).
- Cancel unlike pairs and keep the survivor.

## 12. References

- [LeetCode 169 — Majority Element](https://leetcode.com/problems/majority-element/description/)
- [Boyer–Moore majority vote algorithm](https://www.cs.utexas.edu/~moore/best-ideas/mjrty/)
