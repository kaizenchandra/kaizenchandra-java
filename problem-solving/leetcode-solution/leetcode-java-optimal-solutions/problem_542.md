# LeetCode 542 — 01 Matrix

## 1. Problem Statement

For each cell in a binary matrix, compute its distance in side-adjacent steps to the nearest zero. Return a matrix of those distances. The selected implementation replaces the input entries in place. Zero cells have distance zero.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 542 |
| Difficulty | Medium |
| Primary Pattern | Dynamic Programming |
| Supporting Patterns | Manhattan distance, two directional sweeps |
| Data Structures | Input matrix as distance table |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/01-matrix/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `[[0,0,0],[0,1,0],[1,1,1]]` | `[[0,0,0],[0,1,0],[1,2,1]]` | Distances are Manhattan distances to the nearest zero. |
| `[[1,1,0]]` | `[[2,1,0]]` | A zero to the right is handled in the backward scan. |

### Constraints

- Both dimensions are 1 through 10,000 and the product is at most 10,000. All rows have equal length.
- Each entry is 0 or 1 and at least one entry is 0.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

Any two positions have a shortest Manhattan path that first moves only down or right, then only up or left. Two directed sweeps can propagate all such paths from zeros.

### 2.2 Pattern Recognition

This is an unobstructed grid, so straight Manhattan movement between any pair is feasible. Fixed scan directions suffice to capture those paths without a queue.

### 2.3 Optimal Strategy

In row-major order compute distances reachable from zeros using only up and left predecessors. Seed zeros as zero and use a sentinel for cells without such a path. Then scan backward and relax from down and right neighbors.

### 2.4 Why This Approach?

A matrix cell can store its own distance, requiring constant auxiliary state. The sweeps inspect each cell a fixed number of times.

## 3. Interview Explanation

I would use two passes of distance updates. In the first pass I scan top to bottom and left to right. Zeros keep distance zero, and each one takes the best distance from above or left plus one, starting at an upper-bound sentinel. In the second pass I go in the reverse direction and also consider down and right. This works because there are no walls. A shortest path from any zero can use all of its down and right steps before its up and left steps without increasing its length. The first sweep covers the first part and the second sweep covers the rest. I reuse the matrix for those distances. The result takes O(mn) time and constant additional space.

## 4. Step-by-Step Algorithm

1. Set the sentinel to rows plus columns, above any finite Manhattan distance.
2. Scan forward. Leave zeros and replace each one with the minimum of the sentinel and up or left distance plus one.
3. Scan in reverse. At each cell relax the stored value from any down and right neighbors.
4. Return the same matrix.

## 5. Optimal Java Solution

```java
class Solution {
    public int[][] updateMatrix(int[][] mat) {
        int rows = mat.length;
        int cols = mat[0].length;
        int unreachable = rows + cols;
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                if (mat[r][c] != 0) {
                    int best = unreachable;
                    if (r > 0) {
                        best = Math.min(best, mat[r - 1][c] + 1);
                    }
                    if (c > 0) {
                        best = Math.min(best, mat[r][c - 1] + 1);
                    }
                    mat[r][c] = best;
                }
            }
        }
        for (int r = rows - 1; r >= 0; r--) {
            for (int c = cols - 1; c >= 0; c--) {
                if (r + 1 < rows) {
                    mat[r][c] = Math.min(mat[r][c], mat[r + 1][c] + 1);
                }
                if (c + 1 < cols) {
                    mat[r][c] = Math.min(mat[r][c], mat[r][c + 1] + 1);
                }
            }
        }
        return mat;
    }
}
```

### Code Explanation

When reading the input value in the first pass, that cell has not yet been overwritten. All directional neighbors used in either pass already have the required scan state.

## 6. Detailed Dry Run

### 6.1 Input

`mat=[[1,1,1],[1,1,0],[1,1,1]]`.

### 6.2 Initial State

The sentinel is 6. The only zero is at (1,2).

```mermaid
flowchart LR
    A["Zeros start at distance 0"] --> B["Forward: use upper and left neighbors"]
    B --> C["Reverse: use lower and right neighbors"]
```

### 6.3 Execution Trace

| Phase | Row processed | Row after |
| --- | --- | --- |
| Forward | 0 | [6,6,6] |
| Forward | 1 | [6,6,0] |
| Forward | 2 | [6,6,1] |
| Backward | 2 | [3,2,1] |
| Backward | 1 | [2,1,0] |
| Backward | 0 | [3,2,1] |

### 6.4 Final State and Output

Return `[[3,2,1],[2,1,0],[3,2,1]]`.

## 7. Correctness Reasoning

In the forward sweep, top and left neighbors already hold their best forward-only distances. Thus each value is the shortest path of down/right steps from a zero, capped at the sentinel. The backward sweep adds paths made of up/left edges from any of those states by the same ordered recurrence. Any source and destination have a Manhattan-minimal path of these two stages, so the sweeps attain the optimal distance. All finite relaxations represent actual paths, so they never produce a value smaller than the optimum.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Singleton | `[[0]]` | `[[0]]` | Source only. |
| One row | `[[1,1,0]]` | `[[2,1,0]]` | Backward links. |
| One column | `[[1],[0],[1]]` | `[[1],[0],[1]]` | Propagate in both vertical directions. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Distance transforms on obstacle-free grids may admit a pair of complementary DP scans.

### 9.2 Problem-Solving Mental Model

Find how the scan order relates to allowed path directions, then prove those directions can realize a shortest path.

### 9.3 Key Insight to Remember

A Manhattan shortest path needs no direction reversals and can group its moves by sweep order.

### 9.4 Common Mistakes and Pitfalls

Use a sentinel larger than the maximum distance and preserve zeros. Do not reuse this proof in grids with walls.

### 9.5 Interviewer Expectations

Explain why two sweeps suffice for mixed horizontal and vertical offsets.

### 9.6 Pattern Transfer

Rotting Oranges (994) needs multi-source BFS because unavailable cells can obstruct straight propagation.

### 9.7 Memory Hook

Relax up and left going forward, then down and right going backward.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(mn).** Two scans process each cell with a constant number of neighbors. Returning distances for the grid already requires accounting for mn cells.

### 10.2 Space Complexity

**O(1) auxiliary.** The distance table is the input matrix itself. **O(1) additional output.** Return the modified input matrix.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(mn) | Two scans process each cell with a constant number of neighbors. Returning distances for the grid already requires accounting for mn cells. |
| Auxiliary Space | O(1) | The distance table is the input matrix itself. |
| Output Space | O(1) additional | Return the modified input matrix. |

## 11. Quick Revision Notes

- Pattern is an in-place Manhattan distance transform.
- A forward stage followed by a backward stage realizes any shortest displacement.
- Time O(mn). Auxiliary space O(1).
- Relax up and left going forward, then down and right going backward.

## 12. References

- [LeetCode 542 — 01 Matrix](https://leetcode.com/problems/01-matrix/description/)
