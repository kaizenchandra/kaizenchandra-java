# LeetCode 63 — Unique Paths II

## 1. Problem Statement

Count paths from the upper-left to the lower-right corner of a grid, moving only down or right. Cells marked 1 are blocked and cells marked 0 are free. A blocked endpoint prevents any path. Preserve the grid.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 63 |
| Difficulty | Medium |
| Primary Pattern | Dynamic Programming |
| Supporting Patterns | Grid path counting, rolling row |
| Data Structures | Long array |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/unique-paths-ii/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `[[0,0,0],[0,1,0],[0,0,0]]` | `2` | Go around the middle obstacle along either side. |
| `[[1]]` | `0` | The start is blocked. |

### Constraints

- Dimensions m,n are from 1 through 100, rows have equal length, and values are 0 or 1.
- The final answer is at most `2 × 10⁹`. An intermediate cell can have more paths than the destination.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

All paths arriving at a free cell last moved from above or left. A blocked cell contributes zero to future paths.

### 2.2 Pattern Recognition

Down/right movement gives a DAG and a local recurrence with only two neighbors. One rolling row retains the required preceding states.

### 2.3 Optimal Strategy

Use the shorter dimension as logical columns, transposing access when needed. Seed a virtual predecessor of the source with one way. Process in row-major order, clearing blocked locations and adding up and left counts at free ones. Cap at 2,000,000,001 to prevent irrelevant intermediate overflow.

### 2.4 Why This Approach?

Rolling storage avoids a full matrix. Capping is exact at the destination because all transitions add nonnegative counts and the guaranteed result is below the cap.

## 3. Interview Explanation

Each valid path into a cell arrived from above or from the left. I process the grid in that dependency order and use one array, where the current slot still holds the count from above and the previous slot already holds the count from this row. When I see an obstacle I overwrite its slot with zero, so no path passes through it. I seed the start with one incoming path, and that seed is cleared if the start is blocked. For memory I use the shorter dimension as columns, which can be done by swapping the grid coordinates. I cap intermediate counts above the promised final bound since some large counts may never reach the destination. The algorithm takes O(mn) time and O(min(m,n)) extra space.

## 4. Step-by-Step Algorithm

1. Select the smaller dimension for the rolling array and logically transpose indexing when necessary.
2. Set the first count to one before processing the source.
3. Visit every logical position. Reset blocked positions to zero, otherwise add the current row's left count to the old up count when left exists.
4. Cap each sum and return the final slot as int.

## 5. Optimal Java Solution

```java
class Solution {
    public int uniquePathsWithObstacles(int[][] obstacleGrid) {
        int rows = obstacleGrid.length;
        int cols = obstacleGrid[0].length;
        boolean transpose = cols > rows;
        int width = Math.min(rows, cols);
        int height = Math.max(rows, cols);
        long[] ways = new long[width];
        long cap = 2_000_000_001L;
        ways[0] = 1;
        for (int r = 0; r < height; r++) {
            for (int c = 0; c < width; c++) {
                int cell = transpose ? obstacleGrid[c][r] : obstacleGrid[r][c];
                if (cell == 1) {
                    ways[c] = 0;
                } else if (c > 0) {
                    ways[c] = Math.min(cap, ways[c] + ways[c - 1]);
                }
            }
        }
        return (int) ways[width - 1];
    }
}
```

### Code Explanation

The cap fits long and the sum of two capped values also fits long. Processing a transposed grid simply exchanges the names down and right and preserves the path count.

## 6. Detailed Dry Run

### 6.1 Input

`grid=[[0,0,0],[0,1,0],[0,0,0]]`.

### 6.2 Initial State

The logical grid orientation is unchanged and the rolling array is [1,0,0].

```mermaid
flowchart TD
    A["Old ways[c]: above"] --> C["New ways[c]"]
    B["New ways[c-1]: left"] --> C
    D["Obstacle overrides with zero"] --> C
```

### 6.3 Execution Trace

| Row | Cell-by-cell writes | Array afterward |
| --- | --- | --- |
| 0 | 1,1,1 | [1,1,1] |
| 1 | 1,0,1 | [1,0,1] |
| 2 | 1,1,2 | [1,1,2] |

### 6.4 Final State and Output

Return 2.

## 7. Correctness Reasoning

At each cell the rolling slot contains the path count from above and the prior slot contains the count from the left, when those positions exist. Every path has exactly one of these predecessors. A blocked cell has no paths, and the virtual seed establishes the single empty path only at the unblocked source. Capping two nonnegative addends before summing and capping again gives the same capped exact value. The capped recurrence therefore produces the true destination count under its guarantee.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Blocked origin | `[[1]]` | `0` | Seed cleared. |
| Blocked end | `[[0,0],[0,1]]` | `0` | Final slot reset. |
| Single wide row | `[[0,0,0]]` | `1` | Transposed index access. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Monotone movement and local forbidden states form a row-wise DP.

### 9.2 Problem-Solving Mental Model

Draw last-step predecessors and retain only the neighboring counts that can feed the next state.

### 9.3 Key Insight to Remember

A rolling slot is above before the write and current afterward.

### 9.4 Common Mistakes and Pitfalls

Clear obstacle slots, initialize the source correctly, and allow for intermediate overflow.

### 9.5 Interviewer Expectations

Derive the state transition and justify space optimization and capping.

### 9.6 Pattern Transfer

Unique Paths (62) uses the same predecessor structure without obstacles.

### 9.7 Memory Hook

Add up and left, but overwrite obstacles with zero.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(mn).** Process each grid cell once with constant work.

### 10.2 Space Complexity

**O(min(m,n)) auxiliary.** One rolling row uses the shorter logical dimension. **O(1) output.** Return one path count.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(mn) | Process each grid cell once with constant work. |
| Auxiliary Space | O(min(m,n)) | One rolling row uses the shorter logical dimension. |
| Output Space | O(1) | Return one path count. |

## 11. Quick Revision Notes

- Pattern is rolled grid DP.
- Obstacle reset takes precedence over the source seed.
- Time O(mn). Auxiliary space O(min(m,n)).
- Add up and left, but overwrite obstacles with zero.

## 12. References

- [LeetCode 63 — Unique Paths II](https://leetcode.com/problems/unique-paths-ii/description/)
