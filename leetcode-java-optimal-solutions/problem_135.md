# LeetCode 135 — Candy

## 1. Problem Statement

Children are in a line with given ratings. Give each child at least one candy. Whenever two neighbors have different ratings, the higher-rated child must receive more candies than the lower-rated child. Return the minimum total. The ratings remain unchanged.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 135 |
| Difficulty | Hard |
| Primary Pattern | Greedy Algorithms |
| Supporting Patterns | Slope counting; peak correction |
| Data Structures | Rating array and scalar counters |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/candy/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `[1,0,2]` | 5 | Give [2,1,2] candies. |
| `[1,2,2]` | 4 | Give [1,2,1]; equal ratings impose no ordering. |

### Constraints

- `1 <= ratings.length <= 50,000` and each rating is between 0 and 50,000.
- Assigning each child its rank in a rating-sorted order, breaking equal-rating ties arbitrarily, is feasible and uses `n(n+1)/2` candies. Thus the minimum fits int at the verified size bound.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

An increasing run gives children successive lower bounds from the left. A decreasing run gives successive lower bounds from the right. At their shared peak, choose the larger requirement.

### 2.2 Pattern Recognition

Local inequalities force arithmetic ramps. The requested output is only the total, so a one-pass slope sum can avoid materializing per-child candies.

### 2.3 Optimal Strategy

On a rise, add one plus the rising length and remember the peak's rising length. On a flat, add one and reset. On the d-th fall, add d for growing the descending arm by one, plus one if the fall has grown longer than the preceding rise and forces the peak upward.

### 2.4 Why This Approach?

Each update is exactly the additional cost of making the scanned prefix minimally feasible. Tracking only slope lengths and the peak avoids a two-array allocation.

## 3. Interview Explanation

I’ll think in terms of rising and falling runs. On a rise, the new child needs one more candy than the previous child, so the cost is one plus the current rising length. At a flat edge there is no comparison constraint and a new run can start at one. On a fall, I want the last child to have one candy. Extending the descent by one child adds that new candy and increases each previous descending child by one. At descent length d this costs d. The peak also has to stay above the descent, so I add an extra candy only when the descending length exceeds the original rising length at the peak. This gives the minimum totals in one scan without storing every assignment.

## 4. Step-by-Step Algorithm

1. Start the first child at one candy with both slope lengths and peak rise zero.
2. On a rise, grow the rising length, save it as the peak rise, clear the fall, and add one plus the rising length.
3. On equality, reset all slope state and add one candy.
4. On a fall, reset the rising length, grow the falling length, and add that length plus one if it now exceeds the saved peak rise.
5. Return the accumulated count.

## 5. Optimal Java Solution

```java
class Solution {
    public int candy(int[] ratings) {
        int total = 1;
        int rising = 0;
        int falling = 0;
        int peakRise = 0;
        for (int i = 1; i < ratings.length; i++) {
            if (ratings[i] > ratings[i - 1]) {
                rising++;
                falling = 0;
                peakRise = rising;
                total += rising + 1;
            } else if (ratings[i] == ratings[i - 1]) {
                rising = 0;
                falling = 0;
                peakRise = 0;
                total++;
            } else {
                rising = 0;
                falling++;
                total += falling;
                if (falling > peakRise) {
                    total++;
                }
            }
        }
        return total;
    }
}
```

### Code Explanation

A falling step updates the total for earlier children conceptually; no individual assignments are stored. `peakRise` stays fixed throughout the descent to identify when the peak itself must grow.

## 6. Detailed Dry Run

### 6.1 Input

`ratings=[1,3,4,5,4,3,2,1,1,2]`.

### 6.2 Initial State

First child costs 1. Rising length, falling length, and peak rise are 0.

### 6.3 Execution Trace

| New rating | Transition | Rise,fall,peakRise | Added | Total |
| --- | --- | --- | --- | --- |
| 3 | rise | 1,0,1 | 2 | 3 |
| 4 | rise | 2,0,2 | 3 | 6 |
| 5 | rise | 3,0,3 | 4 | 10 |
| 4 | fall | 0,1,3 | 1 | 11 |
| 3 | fall | 0,2,3 | 2 | 13 |
| 2 | fall | 0,3,3 | 3 | 16 |
| 1 | fall | 0,4,3 | 5 | 21 |
| 1 | flat | 0,0,0 | 1 | 22 |
| 2 | rise | 1,0,1 | 2 | 24 |

### 6.4 Final State and Output

Return 24. The corresponding candies can be `[1,2,3,5,4,3,2,1,1,2]`.

## 7. Correctness Reasoning

For every child, the chain of strictly increasing comparisons from the left forces one plus its left ascent length, and the corresponding chain from the right forces one plus its right ascent length. The larger of these two bounds is feasible: on a rising edge, the right child has no right-bound contribution at its lower-rated left neighbor, and its left requirement exceeds that neighbor's; the descending case is symmetric. Thus these per-child maxima give the exact optimum. Extending a rise adds its new left requirement. Extending a descent of length d adds one for the new endpoint and d−1 increases to prior descending children, for a total of d. Its peak is `1+max(savedRise,d)`, increasing by one precisely when d exceeds savedRise. The algorithm sums exactly those changes and treats flat edges as new boundaries.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Singleton | `[7]` | 1 | One child. |
| Valley | `[1,0,2]` | 5 | Left and right runs share the minimum. |
| Plateau | `[1,2,2]` | 4 | Equal ratings reset constraints. |
| Longer descent | `[1,3,2,1,0]` | 11 | Escalate the peak beyond its rising requirement. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Neighbor inequalities form strictly increasing and strictly decreasing runs separated by flats or valleys.

### 9.2 Problem-Solving Mental Model

Find each local lower bound and account for the peak only once at its stronger bound.

### 9.3 Key Insight to Remember

A descent can push its peak higher even after the ascent has ended.

### 9.4 Common Mistakes and Pitfalls

Summing both peak heights double-counts the shared child. Failing to reset on ties imposes a nonexistent inequality.

### 9.5 Interviewer Expectations

Derive the incremental cost of extending a descent and include the peak correction and flat reset.

### 9.6 Pattern Transfer

Slope-based aggregation can replace per-position dynamic state when local monotone runs have closed-form contributions.

### 9.7 Memory Hook

Rise normally, extend each fall, and lift an undersized peak.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**Θ(n) worst case.** Each adjacent pair of n ratings is processed once.

### 10.2 Space Complexity

**O(1) auxiliary.** Track increasing and decreasing run lengths, the preceding peak, and the total. **O(1) output.** Return one candy count.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | Θ(n) worst case | Each adjacent pair of n ratings is processed once. |
| Auxiliary Space | O(1) | Track increasing and decreasing run lengths, the preceding peak, and the total. |
| Output Space | O(1) | Return one candy count. |

## 11. Quick Revision Notes

- Pattern and state — rising length, falling length, and peak's original rise.
- Invariant — total is the minimum allocation for the processed prefix.
- Boundary — equal ratings reset the local slope.
- Pitfall — add peak correction only when the descent outgrows the rise.
- Time Θ(n) worst case. Auxiliary space O(1).
- Rise normally, extend each fall, and lift an undersized peak.

## 12. References

- [LeetCode 135 — Candy](https://leetcode.com/problems/candy/description/)
