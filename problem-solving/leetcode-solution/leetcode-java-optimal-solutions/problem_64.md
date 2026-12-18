# LeetCode 64 — Minimum Path Sum

## 1. Problem Statement

Find the minimum sum along a path from the upper-left to the lower-right of a nonnegative grid. Include both endpoints and permit only moves down or right. This implementation overwrites each cell with its minimum prefix path sum.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 64 |
| Difficulty | Medium |
| Primary Pattern | Dynamic Programming |
| Supporting Patterns | Grid paths, in-place accumulation |
| Data Structures | Input matrix |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/minimum-path-sum/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `[[1,3,1],[1,5,1],[4,2,1]]` | `7` | Follow weights 1,3,1,1,1. |
| `[[1,2,3],[4,5,6]]` | `12` | Follow the top row then descend. |

### Constraints

- The grid has m rows of length n, with both dimensions from 1 through 200.
- Each value lies from 0 through 200. A path visits m+n−1 cells and its sum fits int.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

A path into any non-source cell must come from above or left. The smaller optimal predecessor sum gives the best path to that cell.

### 2.2 Pattern Recognition

Moves always increase row or column, forming a DAG whose dependencies naturally follow row-major order.

### 2.3 Optimal Strategy

Retain the start value. Build top-row and left-column cumulative sums, then add the smaller of the two processed predecessor totals to each interior cell.

### 2.4 Why This Approach?

Row-major evaluation needs no separate state because both predecessors have already been overwritten with their final optimal totals.

## 3. Interview Explanation

I would define the state at each cell as the minimum sum of a valid path ending there. The start contributes its own weight. The first row and column each have only one way to reach a cell, so their states are cumulative sums. For an interior cell, any path comes from above or from the left. I choose the smaller of those optimal totals and add the current weight. A row-major scan computes both predecessor states before the current one. I can store the results directly in the grid because its original value is only needed the moment that cell is processed. The bottom-right state is the answer. The time is O(mn) and the extra space is constant.

## 4. Step-by-Step Algorithm

1. Add adjacent cumulative values across the first row.
2. For each later row, first accumulate its first column from the row above.
3. For every interior cell add the smaller of the upper and left processed cells.
4. Return the lower-right cell value.

## 5. Optimal Java Solution

```java
class Solution {
    public int minPathSum(int[][] grid) {
        int rows = grid.length;
        int cols = grid[0].length;
        for (int col = 1; col < cols; col++) {
            grid[0][col] += grid[0][col - 1];
        }
        for (int row = 1; row < rows; row++) {
            grid[row][0] += grid[row - 1][0];
            for (int col = 1; col < cols; col++) {
                grid[row][col] += Math.min(grid[row - 1][col], grid[row][col - 1]);
            }
        }
        return grid[rows - 1][cols - 1];
    }
}
```

### Code Explanation

The first row and column have only one predecessor. Their separate handling avoids sentinels and handles single-row or single-column inputs directly.

## 6. Detailed Dry Run

### 6.1 Input

`grid=[[1,3,1],[1,5,1],[4,2,1]]`.

### 6.2 Initial State

The top-left sum is already 1.

```mermaid
flowchart TD
    A["Best cost above"] --> C["Current weight + minimum predecessor"]
    B["Best cost left"] --> C
```

### 6.3 Execution Trace

| Row | Minimum path totals after processing | Key calculation |
| --- | --- | --- |
| 0 | [1,4,5] | First row accumulates from left |
| 1 | [2,7,6] | Cell (1,2) uses 5 from above |
| 2 | [6,8,7] | Target adds 1 to 6 from above |

### 6.4 Final State and Output

Return 7.

## 7. Correctness Reasoning

The base cell represents the one path consisting of itself. In the first row and column the only predecessor gives the exact continuation cost. For an interior cell, the path's final move partitions all possibilities into those arriving from above and left. Using the best previously computed cost from each direction and choosing the smaller yields the optimum. The scan respects these dependencies, proving every stored value.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Single zero | `[[0]]` | `0` | Both endpoints coincide. |
| One column | `[[1],[2],[3]]` | `6` | Only down moves. |
| All zeros | `[[0,0],[0,0]]` | `0` | Multiple equal optima. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Monotone grid moves and an additive path objective suggest DP in dependency order.

### 9.2 Problem-Solving Mental Model

Ask what the last move could have been and whether a cell's weight is needed after its state is computed.

### 9.3 Key Insight to Remember

An optimal prefix path can be extended independently of how it reached its predecessor.

### 9.4 Common Mistakes and Pitfalls

Include both endpoints, handle outer rows and columns, and disclose input mutation.

### 9.5 Interviewer Expectations

Derive the two-predecessor recurrence and justify in-place writes.

### 9.6 Pattern Transfer

Unique Paths II (63) uses the same grid dependencies to add counts rather than minimize cost.

### 9.7 Memory Hook

Each cell adds its weight to the cheaper predecessor.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(mn).** Process every cell in an m×n grid once. Any cell can affect the minimum in the worst case.

### 10.2 Space Complexity

**O(1) auxiliary.** Reuse the original matrix for the path sums. **O(1) output.** Return the minimum path sum.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(mn) | Process every cell in an m×n grid once. Any cell can affect the minimum in the worst case. |
| Auxiliary Space | O(1) | Reuse the original matrix for the path sums. |
| Output Space | O(1) | Return the minimum path sum. |

## 11. Quick Revision Notes

- Pattern is in-place grid DP.
- Outer edges have one predecessor, interior cells have two.
- Time O(mn). Auxiliary space O(1).
- Each cell adds its weight to the cheaper predecessor.

## 12. References

- [LeetCode 64 — Minimum Path Sum](https://leetcode.com/problems/minimum-path-sum/description/)
