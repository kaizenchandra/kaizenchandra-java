# LeetCode 689 — Maximum Sum of 3 Non-Overlapping Subarrays

## 1. Problem Statement

Choose exactly three disjoint contiguous length-k windows with maximum total sum. Return their zero-based start indices in increasing order. If several triples achieve the maximum, return the lexicographically smallest. The array stays unchanged.

### Problem Information

| Attribute | Details |
| --- | --- |
| LeetCode Number | 689 |
| Difficulty | Hard |
| Primary Pattern | Sliding Window |
| Supporting Patterns | Rolling dynamic programming, tie-breaking |
| Data Structures | Running sums and saved indices |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/maximum-sum-of-3-non-overlapping-subarrays/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| nums = [1,2,1,2,6,7,5,1], k = 2 | [0,3,5] | Its total is 3+8+12=23, tied with the later start at index 1. |
| nums = [1,1,1,1], k = 1 | [0,1,2] | Every feasible triple ties. |

### Constraints

- 1 ≤ nums.length ≤ 20,000, 1 ≤ nums[i] < 65,536, and 1 ≤ k ≤ floor(nums.length/3).
- The total across disjoint windows fits int because it never exceeds 20,000·65,535.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

Sweep three adjacent size-k windows together. At each alignment, the first window expands the allowed prefix for a single choice. Use that best single with the middle window to propose a pair. Use the best pair so far with the last window to propose a triple.

### 2.2 Pattern Recognition

Fixed widths suggest rolling sums, and disjoint groups can be ordered from left to right. A staged DP only needs the best legal preceding group when offering the next window.

### 2.3 Optimal Strategy

Keep sums for windows starting at i, i+k, and i+2k. In this order, update the best single, pair, and triple. Replace each saved state only on strict improvement. Then shift all three windows one index right.

### 2.4 Why This Approach?

The moving boundary admits exactly one new eligible start for each stage. Candidate states appear in nondecreasing lexicographic order, so strict comparisons preserve the earliest tie.

## 3. Interview Explanation

I would slide three length-k windows together, with their starts separated by k. At an alignment, the first window gives a new candidate for the maximum single sum that can precede the middle window. I combine the best such single with the middle window to propose a pair. That pair becomes eligible to precede the third window, so I use the best saved pair to propose a triple ending with the third window. Updating the stages in that order lets immediately adjacent windows compete. Ties keep the old indices. Each state's candidate indices appear in lexicographic order because later alignments never move a saved prefix choice backward. I update each moving sum by adding one entry and removing one, giving linear time and constant auxiliary space.

## 4. Step-by-Step Algorithm

1. Compute the three initial sums over windows starting at 0, k, and 2k.
2. For each alignment, update the saved first start on a strict improvement.
3. Combine the best first sum with the middle sum and record a new best pair if strictly better.
4. Combine the best pair with the third sum and record the triple if strictly better.
5. If another alignment fits, shift all three sums by subtracting their first entries and adding the new last entries.

## 5. Optimal Java Solution

```java
class Solution {
    public int[] maxSumOfThreeSubarrays(int[] nums, int k) {
        int first = 0;
        int second = 0;
        int third = 0;
        for (int i = 0; i < k; i++) {
            first += nums[i];
            second += nums[i + k];
            third += nums[i + 2 * k];
        }

        int bestFirst = 0;
        int firstStart = 0;
        int bestPair = 0;
        int pairFirst = 0;
        int pairSecond = 0;
        int bestTotal = 0;
        int[] answer = new int[3];
        int last = nums.length - 3 * k;
        for (int start = 0; start <= last; start++) {
            if (first > bestFirst) {
                bestFirst = first;
                firstStart = start;
            }
            if (bestFirst + second > bestPair) {
                bestPair = bestFirst + second;
                pairFirst = firstStart;
                pairSecond = start + k;
            }
            if (bestPair + third > bestTotal) {
                bestTotal = bestPair + third;
                answer[0] = pairFirst;
                answer[1] = pairSecond;
                answer[2] = start + 2 * k;
            }
            if (start < last) {
                first += nums[start + k] - nums[start];
                second += nums[start + 2 * k] - nums[start + k];
                third += nums[start + 3 * k] - nums[start + 2 * k];
            }
        }
        return answer;
    }
}
```

### Code Explanation

The saved pair stores copies of both indices, so a later improvement of the single does not alter it. All totals are positive, allowing zero as the initial best state.

## 6. Detailed Dry Run

### 6.1 Input

nums = [1,2,1,2,6,7,5,1], k = 2.

### 6.2 Initial State

Window starts are 0,2,4 and their sums are 3,3,13. Saved best sums start at zero.

### 6.3 Execution Trace

| Alignment start | Three sums | Best single | Best pair | Candidate triple | Best triple |
| --- | --- | --- | --- | --- | --- |
| 0 | 3,3,13 | [0], 3 | [0,2], 6 | [0,2,4], 19 | [0,2,4], 19 |
| 1 | 3,8,12 | [0], 3 | [0,3], 11 | [0,3,5], 23 | [0,3,5], 23 |
| 2 | 3,13,6 | [0], 3 | [0,4], 16 | [0,4,6], 22 | [0,3,5], 23 |

### 6.4 Final State and Output

Return [0,3,5]. The windows are disjoint and sum to 23.

## 7. Correctness Reasoning

At alignment i, all eligible first starts for the current second window are at most i, and exactly one new start was added. The best first stage is therefore correct by induction. All eligible pairs for the third window have second start at most i+k. The new pairs with second start i+k are optimized by the current first stage, so the pair update is correct. Considering each possible third start therefore examines an optimal pair for it. First starts can only increase when replaced. Consequently new pair candidates are lexicographically nondecreasing because their first index never decreases and their second strictly increases. Saved pair indices only move forward in that order, making triple candidates lexicographically nondecreasing too. Strict improvements retain the earliest maximizing triple.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Exactly three windows | [1,2,3], k = 1 | [0,1,2] | Only one alignment. |
| Long tie | [1,1,1,1], k = 1 | [0,1,2] | Strict updates preserve the first triple. |
| Separated first window | [1,2,1,2,6,7,5,1], k = 2 | [0,3,5] | Saved stages can use earlier starts. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Look for a fixed window length, a fixed number of choices, and monotone eligibility of earlier windows.

### 9.2 Problem-Solving Mental Model

Solve one stage at a time. For the new endpoint, reuse the best valid preceding stage.

### 9.3 Key Insight to Remember

At each alignment the best preceding stage can safely use the window introduced immediately before it.

### 9.4 Common Mistakes and Pitfalls

Update single before pair and pair before triple. Do not replace any saved state on equal sums.

### 9.5 Interviewer Expectations

Derive the stage invariants and prove that ties are considered in lexicographic order.

### 9.6 Pattern Transfer

For a fixed number of equal-length windows, add another rolling stage for each choice. Revisit tie ordering when the lengths or evaluation order change.

### 9.7 Memory Hook

Slide three windows and update one, two, then three.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**Θ(n).** Initialize three windows of length k and shift them through at most n−3k+1 alignments, with constant work per shift.

### 10.2 Space Complexity

**O(1) auxiliary.** Retain three rolling sums and optimal states for one, two, and three windows. **O(1) output.** Return exactly three start indices.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
| --- | --- | --- |
| Time Complexity | Θ(n) | Initialize three windows of length k and shift them through at most n−3k+1 alignments, with constant work per shift. |
| Auxiliary Space | O(1) | Retain three rolling sums and optimal states for one, two, and three windows. |
| Output Space | O(1) | Return exactly three start indices. |

## 11. Quick Revision Notes

- Pattern: three rolling windows and staged DP.
- Save index copies for each stage and use strict improvements.
- The order of evaluation lets windows touch without overlapping.
- Θ(n) time, O(1) auxiliary space.
- Slide three windows and update one, two, then three.

## 12. References

- [LeetCode 689 — Maximum Sum of 3 Non-Overlapping Subarrays](https://leetcode.com/problems/maximum-sum-of-3-non-overlapping-subarrays/description/)
