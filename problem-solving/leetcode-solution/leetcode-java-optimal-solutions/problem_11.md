# LeetCode 11 — Container With Most Water

## 1. Problem Statement

The value at each array index is the height of a vertical line erected at that position. Choose two different lines as the sides of an upright container, with the horizontal axis as its base. Return the largest area the container can hold. The solution keeps the input order and values.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 11 |
| Difficulty | Medium |
| Primary Pattern | Two Pointers |
| Supporting Patterns | Greedy elimination |
| Data Structures | Integer array and scalar state |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/container-with-most-water/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `[1,8,6,2,5,4,8,3,7]` | `49` | Positions 1 and 8 have width 7 and limiting height 7. |
| `[0,1]` | `0` | The single available container has a zero-height wall. |

### Constraints

- `2 <= n == height.length <= 100,000`.
- `0 <= height[i] <= 10,000`. The product of height and width is at most 999,990,000.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

A pair can hold area equal to width times the shorter wall. Moving either endpoint inward loses width. Keeping the shorter endpoint also caps height at its current value, so every remaining pair using that wall can be eliminated.

### 2.2 Pattern Recognition

An objective defined by two indices has a width that shrinks with pointer movement, and the minimum endpoint height gives an upper bound on every option using the shorter wall.

### 2.3 Optimal Strategy

Start with the widest pair. Evaluate its area, then move the shorter endpoint inward. On ties move the left endpoint. Keep the largest area seen until fewer than two positions remain.

### 2.4 Why This Approach?

Each iteration proves a whole set of pairs unnecessary rather than testing them all. The method preserves positional distances and needs no rearrangement.

## 3. Interview Explanation

For any pair, the water height is the shorter line and the width is the distance between them. I start with the two farthest positions. After computing that area, suppose the left line is shorter. Any pair that keeps this left line and moves the right line inward would be narrower, and its height could never exceed that same left line. So that left position can't give a better answer and I move past it. If the right line is shorter, I do the symmetric move. Either side is safe on a tie. I keep the best area on every step and stop when the pointers meet. This evaluates a linear number of candidates using constant extra space.

## 4. Step-by-Step Algorithm

1. Set pointers to the first and last heights and best area to zero.
2. While left is below right, calculate width times the smaller height and update the maximum.
3. Advance left if its height is less than or equal to the right height. Otherwise decrement right.
4. Return the best area when there is no remaining pair.

## 5. Optimal Java Solution

```java
class Solution {
    public int maxArea(int[] height) {
        int left = 0;
        int right = height.length - 1;
        int best = 0;

        while (left < right) {
            int leftHeight = height[left];
            int rightHeight = height[right];
            int area = (right - left) * Math.min(leftHeight, rightHeight);
            best = Math.max(best, area);

            if (leftHeight <= rightHeight) {
                left++;
            } else {
                right--;
            }
        }
        return best;
    }
}
```

### Code Explanation

The arithmetic fits `int` under the verified limits. The pointer choice uses the same limiting endpoint that was used to compute the area, including ties.

## 6. Detailed Dry Run

### 6.1 Input

`height = [1,8,6,2,5,4,8,3,7]`.

### 6.2 Initial State

Left 0, right 8, best 0.

### 6.3 Execution Trace

| Left, right | Height pair | Width | Area | Best | Move |
| --- | --- | --- | --- | --- | --- |
| 0, 8 | 1, 7 | 8 | 8 | 8 | Left |
| 1, 8 | 8, 7 | 7 | 49 | 49 | Right |
| 1, 7 | 8, 3 | 6 | 18 | 49 | Right |
| 1, 6 | 8, 8 | 5 | 40 | 49 | Left on tie |
| 2, 6 | 6, 8 | 4 | 24 | 49 | Left |
| 3, 6 | 2, 8 | 3 | 6 | 49 | Left |
| 4, 6 | 5, 8 | 2 | 10 | 49 | Left |
| 5, 6 | 4, 8 | 1 | 4 | 49 | Left |

### 6.4 Final State and Output

The pointers meet at 6. Best area 49 comes from indices 1 and 8.

## 7. Correctness Reasoning

Initially all pairs lie inside the pointer boundaries. Consider a step with left height at most right height. Any other pair inside the interval that uses left has width at most the current width and limiting height at most the left height. Such a pair cannot exceed the evaluated area. When the right wall is shorter the same argument applies on the right. Every discarded pair is therefore dominated by an evaluated candidate. When the pointers meet, no remaining pair can beat the recorded maximum.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Minimum size | `[1,1]` | `1` | There is exactly one pair. |
| Zero walls | `[0,0]` | `0` | Best can remain zero. |
| Interior pair | `[1,3,3,1]` | `3` | An interior pair can beat the widest pair. |
| Maximum width product | 100,000 heights of 10,000 | `999990000` | Tests the arithmetic boundary. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

The objective uses endpoint distance and is capped by the smaller endpoint.

### 9.2 Problem-Solving Mental Model

For a pointer movement, list all the pairs it discards and compare their upper bound with the pair you just evaluated.

### 9.3 Key Insight to Remember

A fixed shorter wall cannot benefit from bringing the opposite wall closer.

### 9.4 Common Mistakes and Pitfalls

Moving the taller endpoint can discard the optimal pair. Sorting destroys widths because positions are part of the objective.

### 9.5 Interviewer Expectations

Give the elimination inequality and explain why equal heights allow either move.

### 9.6 Pattern Transfer

LeetCode 42 — Trapping Rain Water uses opposing walls for each position's depth. Both problems use a bottleneck wall, but width is central only when selecting the single best pair.

### 9.7 Memory Hook

Measure the pair, then retire the shorter wall.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(n) worst case.** Exactly n - 1 iterations reduce the distance between pointers by one.

### 10.2 Space Complexity

**O(1) auxiliary.** The pointers, heights, and best area are scalars. **O(1) output.** The output is one area.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(n) worst case | Exactly n - 1 iterations reduce the distance between pointers by one. |
| Auxiliary Space | O(1) | The pointers, heights, and best area are scalars. |
| Output Space | O(1) | The output is one area. |

## 11. Quick Revision Notes

- Pattern and state — inward two pointers and best area.
- Invariant — every discarded pair is dominated by an evaluated pair.
- Boundary — the minimum height can be zero.
- Pitfall — evaluate the pair before discarding one side.
- Time O(n) worst case. Auxiliary space O(1).
- Measure the pair, then retire the shorter wall.

## 12. References

- [LeetCode 11 — Container With Most Water](https://leetcode.com/problems/container-with-most-water/description/)
