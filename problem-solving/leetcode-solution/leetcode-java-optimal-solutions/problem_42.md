# LeetCode 42 — Trapping Rain Water

## 1. Problem Statement

Each nonnegative height describes a unit-width bar at its array index. Return the total water retained between bars after raining. Water can escape off either edge. The implementation leaves the height array unchanged.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 42 |
| Difficulty | Hard |
| Primary Pattern | Two Pointers |
| Supporting Patterns | Prefix and suffix maxima |
| Data Structures | Height array and scalar state |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/trapping-rain-water/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `[4,2,0,3,2,5]` | `9` | The enclosing height 4 yields depths 2, 4, 1, and 2. |
| `[1,2,3]` | `0` | No position is below retaining walls on both sides. |

### Constraints

- `1 <= n == height.length <= 20,000`.
- `0 <= height[i] <= 100,000`. Even `n * 100,000` is within signed int range.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

Water above a bar reaches the smaller of its maximum left and maximum right walls. If the maximum wall already seen from one side is smaller, the other side already has a wall tall enough to seal that level.

### 2.2 Pattern Recognition

Each position depends on the extrema of both surrounding directions. Comparing the known outer walls lets one end be resolved even when the exact maximum on its opposite side is still unknown.

### 2.3 Optimal Strategy

Visit positions from both ends. On each step consume a position from the side with the smaller processed maximum, update that maximum with the new bar, then compute that position's contribution.

### 2.4 Why This Approach?

Precomputing all wall heights is unnecessary. The chosen side has sufficient information at every step, making the scan linear with constant extra state.

## 3. Interview Explanation

At any index, its water depth is the smaller of the tallest wall on its left and the tallest wall on its right, minus its own height. I'll scan inward from both sides, remembering the tallest bar already processed at each end. If the left maximum is smaller, there's already a right wall at least that high, so the current left bar is safe to settle. If it exceeds the left maximum, its own depth is zero and it becomes the new maximum. The same reasoning works on the right when that side is smaller. I'll accumulate one contribution at each step and move the corresponding pointer. Every bar is settled once, so the work is linear with only two pointers and two wall heights.

## 4. Step-by-Step Algorithm

1. Initialize pointers at the first and last indices, and both processed wall maxima and the total to zero.
2. While indices remain, choose left when `leftMax <= rightMax`. Otherwise choose right.
3. On the chosen side, update its maximum with the current height and add the resulting maximum minus that height.
4. Move that pointer inward and continue until the pointers cross.
5. Return the accumulated water.

## 5. Optimal Java Solution

```java
class Solution {
    public int trap(int[] height) {
        int left = 0;
        int right = height.length - 1;
        int leftMax = 0;
        int rightMax = 0;
        int water = 0;

        while (left <= right) {
            if (leftMax <= rightMax) {
                leftMax = Math.max(leftMax, height[left]);
                water += leftMax - height[left];
                left++;
            } else {
                rightMax = Math.max(rightMax, height[right]);
                water += rightMax - height[right];
                right--;
            }
        }
        return water;
    }
}
```

### Code Explanation

The comparison uses maxima outside the unprocessed interval. If the current bar raises its side's maximum, subtraction produces zero, even when the new maximum is higher than the opposite processed wall.

## 6. Detailed Dry Run

### 6.1 Input

`height = [4,2,0,3,2,5]`.

### 6.2 Initial State

`left = 0`, `right = 5`, both maxima and total zero.

### 6.3 Execution Trace

| Pointers before | Maxima before | Chosen bar | New maxima | Added | Total |
| --- | --- | --- | --- | --- | --- |
| 0, 5 | 0, 0 | Left index 0, height 4 | 4, 0 | 0 | 0 |
| 1, 5 | 4, 0 | Right index 5, height 5 | 4, 5 | 0 | 0 |
| 1, 4 | 4, 5 | Left index 1, height 2 | 4, 5 | 2 | 2 |
| 2, 4 | 4, 5 | Left index 2, height 0 | 4, 5 | 4 | 6 |
| 3, 4 | 4, 5 | Left index 3, height 3 | 4, 5 | 1 | 7 |
| 4, 4 | 4, 5 | Left index 4, height 2 | 4, 5 | 2 | 9 |

### 6.4 Final State and Output

The pointers cross at left 5 and right 4. The total retained water is 9.

## 7. Correctness Reasoning

The processed maxima summarize the bars strictly outside the unresolved interval, and the accumulated sum contains exactly the volumes of those positions. For a left step, `leftMax <= rightMax`. If the bar is lower than `leftMax`, its true right wall is at least `rightMax` and the left wall fixes the water level. If the bar reaches or exceeds `leftMax`, no water can sit there because there is no higher bar to its left. The right step is symmetric. Consuming one index preserves the invariant and eventual pointer crossing settles every position.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Single bar | `[6]` | `0` | Water escapes both sides. |
| Wide basin | `[5,0,0,5]` | `10` | Accumulates contributions at each interior cell. |
| Unequal walls | `[5,1,2]` | `1` | The shorter right wall caps water. |
| Flat | `[2,2,2]` | `0` | Equal maxima add no volume. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

The per-position capacity is a minimum of two maxima. A known wall on the far side establishes a lower bound on its full maximum.

### 9.2 Problem-Solving Mental Model

Ask which still-unprocessed endpoint has a water depth determined by information already available.

### 9.3 Key Insight to Remember

Resolve the smaller known wall's side first. The opposite known wall already certifies the required height.

### 9.4 Common Mistakes and Pitfalls

Comparing maxima but updating the wrong one invalidates the guarantee. Adding a negative contribution can occur if a newly taller bar is subtracted before updating its maximum.

### 9.5 Interviewer Expectations

Derive the water-depth formula and prove why the unvisited middle cannot change the chosen endpoint's contribution.

### 9.6 Pattern Transfer

LeetCode 11 — Container With Most Water likewise reasons about a limiting wall, but its objective is one pair's area rather than a sum of per-bar depths.

### 9.7 Memory Hook

Settle the side with the smaller known wall.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(n) worst case.** For n bars, each iteration consumes one position, with constant work to update its wall and contribution.

### 10.2 Space Complexity

**O(1) auxiliary.** Two pointers, two maxima and the running total suffice. **O(1) output.** The volume is one integer.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(n) worst case | For n bars, each iteration consumes one position, with constant work to update its wall and contribution. |
| Auxiliary Space | O(1) | Two pointers, two maxima and the running total suffice. |
| Output Space | O(1) | The volume is one integer. |

## 11. Quick Revision Notes

- Pattern and state — two pointers and processed wall maxima.
- Invariant — the total contains exactly the settled positions.
- Boundary — a newly highest bar contributes zero.
- Pitfall — use maxima consistently with the corresponding side's pointer.
- Time O(n) worst case. Auxiliary space O(1).
- Settle the side with the smaller known wall.

## 12. References

- [LeetCode 42 — Trapping Rain Water](https://leetcode.com/problems/trapping-rain-water/description/)
