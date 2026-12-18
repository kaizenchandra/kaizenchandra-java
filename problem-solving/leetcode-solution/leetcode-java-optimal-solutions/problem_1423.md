# LeetCode 1423 — Maximum Points You Can Obtain from Cards

## 1. Problem Statement

Choose exactly k cards by repeatedly taking the current first or last card. Return the largest possible sum of selected points. Preserve the array.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 1423 |
| Difficulty | Medium |
| Primary Pattern | Sliding Window |
| Supporting Patterns | Prefix–suffix exchange |
| Data Structures | Scalar running sum |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/maximum-points-you-can-obtain-from-cards/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `cardPoints=[1,2,3,4,5,6,1], k=3` | `12` | Choose the last three cards. |
| `cardPoints=[2,2,2], k=2` | `4` | Every feasible split gives the same total. |

### Constraints

- `1 ≤ cardPoints.length ≤ 100,000`, `1 ≤ cardPoints[i] ≤ 10,000`, and `1 ≤ k ≤ cardPoints.length`.
- The sum of k cards is at most 10⁹.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

Any legal selection is a prefix and a suffix totaling k cards. Adjacent splits differ by exchanging one left pick for one right pick.

### 2.2 Pattern Recognition

Repeated removals from ends constrain the final selected set to two contiguous pieces. The number of options is a one-dimensional split count.

### 2.3 Optimal Strategy

Compute the score for k left picks. Then remove left picks from their inner end while adding right picks from the outer end, updating the maximum for every split.

### 2.4 Why This Approach?

This visits each split in constant time and reads at most k positions from each end. Interior cards outside both regions never affect an answer.

## 3. Interview Explanation

I would characterize the final selection by how many cards come from each end. If I take p from the left, those are exactly the first p cards. The other k minus p are exactly the final cards on the right. The order of operations does not change that set. I start with all k picks from the left and calculate their sum. Then I trade the last remaining left pick for the next right pick, updating the running sum and recording the best. Repeating that trade k times covers each possible split. All running values are sums of k cards and fit an int. The algorithm takes O(k) time, regardless of the array length outside the end regions, and uses constant space.

## 4. Step-by-Step Algorithm

1. Add the first k values and initialize best to that sum.
2. For each exchange, subtract the innermost current left pick and add the next unused card from the right end.
3. Update the best after every swap. Return it after testing all k+1 splits.

## 5. Optimal Java Solution

```java
class Solution {
    public int maxScore(int[] cardPoints, int k) {
        int sum = 0;
        for (int i = 0; i < k; i++) {
            sum += cardPoints[i];
        }

        int best = sum;
        for (int rightPicks = 1; rightPicks <= k; rightPicks++) {
            sum += cardPoints[cardPoints.length - rightPicks] - cardPoints[k - rightPicks];
            best = Math.max(best, sum);
        }
        return best;
    }
}
```

### Code Explanation

The outgoing index falls from k−1 to zero. The incoming index is found by moving the same number of positions down from the last index.

## 6. Detailed Dry Run

### 6.1 Input

`cardPoints=[1,2,3,4,5,6,1], k=3`.

### 6.2 Initial State

Take the first three cards, sum=6 and best=6.

### 6.3 Execution Trace

| Left picks | Right picks | Exchange | Score | Best |
| --- | --- | --- | --- | --- |
| 3 | 0 | Initial | 6 | 6 |
| 2 | 1 | Remove 3, add 1 | 4 | 6 |
| 1 | 2 | Remove 2, add 6 | 8 | 8 |
| 0 | 3 | Remove 1, add 5 | 12 | 12 |

### 6.4 Final State and Output

Return 12.

## 7. Correctness Reasoning

Every legal sequence takes a prefix and a suffix, and any such split of k total cards is reachable. The initial sum is exact for the all-left split. One exchange updates it to the next split by removing and adding exactly the differing cards. Thus testing each split yields the maximum over all legal selections.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| One pick | `[1,9,2],1` | `2` | Interior maximum cannot be taken. |
| All cards | `[7,1,2],3` | `10` | Every split selects all elements. |
| Equal points | `[2,2,2],2` | `4` | Every split ties. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Exactly k picks from either edge reduces to k+1 prefix/suffix splits.

### 9.2 Problem-Solving Mental Model

Express a choice by how many picks go to the left, then update adjacent choices by exchange.

### 9.3 Key Insight to Remember

Each trade keeps the number of cards fixed.

### 9.4 Common Mistakes and Pitfalls

Initialize with an actual split and inspect the all-right case.

### 9.5 Interviewer Expectations

Justify O(k) time rather than scanning the unused middle.

### 9.6 Pattern Transfer

Maximum Average Subarray I (643) also replaces one outgoing value with one incoming value per candidate.

### 9.7 Memory Hook

Start all left and move one pick right at a time.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(k).** Sum k left cards and trade one card k times, accessing only the two end regions.

### 10.2 Space Complexity

**O(1) auxiliary.** Running and best scores and a few scalar indices. **O(1) output.** Return one maximum score.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(k) | Sum k left cards and trade one card k times, accessing only the two end regions. |
| Auxiliary Space | O(1) | Running and best scores and a few scalar indices. |
| Output Space | O(1) | Return one maximum score. |

## 11. Quick Revision Notes

- Pattern is incremental prefix–suffix score.
- Each exchange changes one element and preserves k selected cards.
- Time O(k). Auxiliary space O(1).
- Start all left and move one pick right at a time.

## 12. References

- [LeetCode 1423 — Maximum Points You Can Obtain from Cards](https://leetcode.com/problems/maximum-points-you-can-obtain-from-cards/description/)
