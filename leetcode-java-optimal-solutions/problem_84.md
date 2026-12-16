# LeetCode 84 — Largest Rectangle in Histogram

## 1. Problem Statement

A histogram consists of adjacent unit-width bars with nonnegative heights. Return the greatest rectangular area that can fit entirely beneath consecutive bars. The solution leaves the height array unchanged.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 84 |
| Difficulty | Hard |
| Primary Pattern | Monotonic Stack |
| Supporting Patterns | Nearest lower boundaries |
| Data Structures | Primitive stack of indices |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/largest-rectangle-in-histogram/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `[2,1,5,6,2,3]` | `10` | The bars of heights 5 and 6 support width 2 at height 5. |
| `[2,4]` | `4` | A single height-4 bar or both bars at height 2 achieves the maximum. |

### Constraints

- `1 <= heights.length <= 100,000`, and `0 <= heights[i] <= 10,000`.
- Area is at most `10^9`, which fits int.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

For any rectangle, its limiting height is the minimum included bar height. When a lower bar arrives, a pending taller bar can finally determine the width it supports.

### 2.2 Pattern Recognition

Widths depend on nearest stopping bars. A sweep with a monotonic stack keeps heights whose right stopping position has not yet been determined.

### 2.3 Optimal Strategy

Maintain bar indices with nondecreasing heights. On an incoming lower height, pop taller bars, use the new stack top as left obstruction, and compute width. A terminal sentinel lower than zero flushes all pending bars.

### 2.4 Why This Approach?

Each bar's range is closed in constant work when popped. Equal heights may coexist; the leftmost minimum of an equal-height span will measure its full width.

## 3. Interview Explanation

I'll think of each bar as the minimum height of a candidate rectangle. I need to know how far that rectangle can stretch. While I scan, I keep a stack of bar indices with nondecreasing heights. When I see a shorter bar, it blocks every taller bar on top. I pop one of those taller bars and use the new stack top as its left boundary and the current index as its right boundary. The space between those boundaries is the width. Equal heights may stay together, and the earliest one gets the full equal-height span as it is popped. At the end I use a virtual height of minus one to flush the stack. Every real index is pushed and popped once.

## 4. Step-by-Step Algorithm

1. Allocate an index stack of length n, with zero size and best area zero.
2. Scan indices from 0 through n. Treat index n as a virtual height −1.
3. While the stack top is taller than the current height, pop its index.
4. Take the remaining stack top as the exclusive left bound, or −1 if empty. Compute width as right minus left minus one and update best.
5. Push each real current index after all required pops. Return best after the virtual step.

## 5. Optimal Java Solution

```java
class Solution {
    public int largestRectangleArea(int[] heights) {
        int[] stack = new int[heights.length];
        int size = 0;
        int best = 0;

        for (int right = 0; right <= heights.length; right++) {
            int height = right == heights.length ? -1 : heights[right];
            while (size > 0 && heights[stack[size - 1]] > height) {
                int bar = stack[--size];
                int left = size == 0 ? -1 : stack[size - 1];
                int width = right - left - 1;
                best = Math.max(best, heights[bar] * width);
            }
            if (right < heights.length) {
                stack[size++] = right;
            }
        }
        return best;
    }
}
```

### Code Explanation

The code only pushes real positions. Its strict greater-than pop condition leaves equal heights in the stack; width can exclude earlier equals for a later duplicate, and the earliest one eventually receives the full candidate span.

## 6. Detailed Dry Run

### 6.1 Input

`heights = [2,1,5,6,2,3]`.

### 6.2 Initial State

Empty stack of indices and best zero.

### 6.3 Execution Trace

| Right index, height | Popped height and width | Stack after | Best |
| --- | --- | --- | --- |
| 0,2 | None | `[0]` | 0 |
| 1,1 | 2×1 | `[1]` | 2 |
| 2,5 | None | `[1,2]` | 2 |
| 3,6 | None | `[1,2,3]` | 2 |
| 4,2 | 6×1, then 5×2 | `[1,4]` | 10 |
| 5,3 | None | `[1,4,5]` | 10 |
| 6,-1 | 3×1, 2×4, 1×6 | `[]` | 10 |

### 6.4 Final State and Output

Return 10, obtained from indices 2 and 3 at height 5.

## 7. Correctness Reasoning

The stack keeps nondecreasing surviving bar heights. A popped bar has encountered its first strictly lower right boundary. The nearest surviving predecessor after the pop has height at most that of the popped bar, and all intervening heights support the rectangle. If the predecessor has equal height, this candidate width is conservative. For any maximal span of height at least h whose minimum h occurs within it, select the leftmost occurrence of h in that span. It has no equal predecessor within the span, survives until the first lower right boundary, and its remaining predecessor at that time is strictly lower or absent. Its candidate therefore covers the entire span. Every recorded area is feasible, and this argument covers at least one candidate for every optimal rectangle.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Increasing | `[1,2,3,4]` | `6` | Sentinel calculates pending rectangles. |
| Equal heights | `[4,4,4]` | `12` | Earliest equal reaches full width. |
| Separated | `[2,0,2]` | `2` | Zero splits positive rectangles. |
| All zero | `[0]` | `0` | Height zero is permitted. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

A bar's usable width ends where height falls below its own height.

### 9.2 Problem-Solving Mental Model

Treat every pending bar as waiting for a right boundary and calculate its rectangle exactly when it expires.

### 9.3 Key Insight to Remember

A decrease resolves every taller bar waiting on the stack.

### 9.4 Common Mistakes and Pitfalls

Forgetting the final flush misses increasing suffixes. Counting either exclusive boundary in the width creates an off-by-one area.

### 9.5 Interviewer Expectations

Explain equal heights, boundary calculations, and why total popping work is linear.

### 9.6 Pattern Transfer

LeetCode 239 — Sliding Window Maximum also removes candidates from a monotone structure, but its goal is the best live element in a fixed-width window.

### 9.7 Memory Hook

When a shorter bar arrives, cash out the taller bars.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**Θ(n) worst case.** Process n bars and a terminal sentinel. Each real bar is pushed and popped exactly once.

### 10.2 Space Complexity

**O(n) auxiliary.** Strictly increasing heights can keep all n indices on the stack until the sentinel. **O(1) output.** Return one area.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | Θ(n) worst case | Process n bars and a terminal sentinel. Each real bar is pushed and popped exactly once. |
| Auxiliary Space | O(n) | Strictly increasing heights can keep all n indices on the stack until the sentinel. |
| Output Space | O(1) | Return one area. |

## 11. Quick Revision Notes

- Pattern and state — nondecreasing stack of unresolved bar indices.
- Invariant — each pending bar awaits its first strictly lower right boundary.
- Boundary — a virtual terminal bar flushes all real bars.
- Pitfall — use exclusive boundaries on both sides.
- Time Θ(n) worst case. Auxiliary space O(n).
- When a shorter bar arrives, cash out the taller bars.

## 12. References

- [LeetCode 84 — Largest Rectangle in Histogram](https://leetcode.com/problems/largest-rectangle-in-histogram/description/)
