# LeetCode 329 — Longest Increasing Path in a Matrix

## 1. Problem Statement

Return the maximum length of a path of strictly increasing values in a rectangular matrix. The path may start anywhere and move one side-adjacent cell at a time. Diagonals and wraparound are excluded. Measure length in cells and leave the matrix unchanged.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 329 |
| Difficulty | Hard |
| Primary Pattern | Topological Sorting |
| Supporting Patterns | Implicit DAG, layered BFS |
| Data Structures | Byte outdegree table, primitive queue |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/longest-increasing-path-in-a-matrix/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `[[9,9,4],[6,6,8],[2,1,1]]` | `4` | Values 1→2→6→9 form a path. |
| `[[1]]` | `1` | A singleton is a valid path. |

### Constraints

- `1 ≤ m,n ≤ 200`, with m rows and exactly n columns per row. Values lie from 0 through `2³¹−1`.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

Direct an edge from every cell to each larger neighbor. Strict increase prevents cycles. A local maximum has path length one; peel such sinks in layers to find longer paths.

### 2.2 Pattern Recognition

The ordering is enforced by values rather than coordinates. A directed graph with strict increase is acyclic, and longest DAG paths can be processed in topological order.

### 2.3 Optimal Strategy

Compute outgoing counts to larger neighbors, enqueue sinks, then remove one layer at a time. A removed cell reduces the remaining outgoing degree of its smaller neighbors. Their degree reaches zero only when all longer-valued choices have finished.

### 2.4 Why This Approach?

The implicit graph has bounded degree, giving linear time. Iterative layering avoids stack overflow for a path approaching the entire grid.

## 3. Interview Explanation

I would model each cell as a vertex with edges to strictly larger adjacent cells. Since an edge always increases the value, the graph is a DAG. I use reverse topological processing: first count the larger neighbors of each cell and enqueue those with none. These sinks are the cells whose longest increasing path has length one. Whenever I remove a cell, I decrement the remaining outgoing count of each smaller neighbor. A smaller cell becomes ready only after all of its possible successors have been processed, so its layer is one beyond the largest successor layer. I process the queue in fixed-size layers and return the number of layers. Each cell has only four neighbors, so both time and auxiliary storage are linear in the matrix size.

## 4. Step-by-Step Algorithm

1. Count larger side neighbors for each cell and enqueue cells with count zero.
2. While the queue is nonempty, save the current write index to delimit the layer, then increment the layer count.
3. Remove every cell in this layer. For each smaller side neighbor, decrement its outdegree and enqueue it upon reaching zero.
4. Return the number of layers.

## 5. Optimal Java Solution

```java
class Solution {
    public int longestIncreasingPath(int[][] matrix) {
        int rows = matrix.length;
        int columns = matrix[0].length;
        int[] direction = {-1,0,1,0,-1};
        byte[][] outgoing = new byte[rows][columns];
        int[] queue = new int[rows * columns];
        int read = 0;
        int write = 0;
        for (int row = 0; row < rows; row++) {
            for (int col = 0; col < columns; col++) {
                for (int d = 0; d < 4; d++) {
                    int r = row + direction[d];
                    int c = col + direction[d+1];
                    if (r >= 0 && r < rows && c >= 0 && c < columns
                            && matrix[r][c] > matrix[row][col]) {
                        outgoing[row][col]++;
                    }
                }
                if (outgoing[row][col] == 0) {
                    queue[write++] = row * columns + col;
                }
            }
        }
        int length = 0;
        while (read < write) {
            int layerEnd = write;
            length++;
            while (read < layerEnd) {
                int cell = queue[read++];
                int row = cell / columns;
                int col = cell % columns;
                for (int d = 0; d < 4; d++) {
                    int r = row + direction[d];
                    int c = col + direction[d+1];
                    if (r >= 0 && r < rows && c >= 0 && c < columns
                            && matrix[r][c] < matrix[row][col] && --outgoing[r][c] == 0) {
                        queue[write++] = r * columns + c;
                    }
                }
            }
        }
        return length;
    }
}
```

### Code Explanation

Bytes hold degrees from zero through four. Comparison uses actual values rather than subtracting them. The layer-end index excludes newly ready predecessors from the current layer.

## 6. Detailed Dry Run

### 6.1 Input

`[[9,9,4],[6,6,8],[2,1,1]]`.

### 6.2 Initial State

Initial sinks in row-major order are (0,0), (0,1), and (1,2).

```mermaid
flowchart BT
    A["Layer 4: 1 at (2,1)"] --> B["Layer 3: 2 at (2,0)"]
    B --> C["Layer 2: 6 at (1,0)"]
    C --> D["Layer 1: 9 at (0,0)"]
```

### 6.3 Execution Trace

| Layer | Cells processed in order | Newly ready cells |
| --- | --- | --- |
| 1 | (0,0),(0,1),(1,2) | (1,0),(0,2),(2,2),(1,1) |
| 2 | (1,0),(0,2),(2,2),(1,1) | (2,0) |
| 3 | (2,0) | (2,1) |
| 4 | (2,1) | None |

### 6.4 Final State and Output

Return 4. The cell at (2,1) can follow values 1,2,6,9.

## 7. Correctness Reasoning

Sinks have no larger neighbors and longest path length one. For a nonsink u, its longest path length is one plus the maximum longest path length among its successors. The degree reaches zero when the last successor is removed, which occurs in the largest of those successor layers. Enqueueing u for the following layer produces its recurrence value. Acyclicity ensures all cells are eventually processed, so the final layer equals the largest path length.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Singleton | `[[1]]` | `1` | One sink. |
| Equal grid | `[[2,2],[2,2]]` | `1` | Equal heights do not create edges. |
| One rising row | `[[0,1,2,3]]` | `4` | Entire row is one path. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Strictly increasing moves imply a DAG even when geometric movement has no fixed direction.

### 9.2 Problem-Solving Mental Model

Derive a path-length recurrence and process cells after all valid next cells.

### 9.3 Key Insight to Remember

Removing local maxima in waves gives each predecessor's maximum possible remaining path length.

### 9.4 Common Mistakes and Pitfalls

Use strict comparisons and freeze the queue boundary for each layer. Do not accidentally count an outgoing edge to an equal neighbor.

### 9.5 Interviewer Expectations

Connect layer count to longest-path DP rather than ordinary BFS shortest distance.

### 9.6 Pattern Transfer

Course Schedule II (210) uses explicit graph topological processing instead of an implicit grid DAG.

### 9.7 Memory Hook

Peel the largest neighbors first, one longest-path layer at a time.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(mn).** Each of mn cells checks four neighbors for its degree and again when dequeued. An input scan is necessary for the worst case.

### 10.2 Space Complexity

**O(mn) auxiliary.** The degree table and integer queue are proportional to the grid size. **O(1) output.** Return the longest path length in cells.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(mn) | Each of mn cells checks four neighbors for its degree and again when dequeued. An input scan is necessary for the worst case. |
| Auxiliary Space | O(mn) | The degree table and integer queue are proportional to the grid size. |
| Output Space | O(1) | Return the longest path length in cells. |

## 11. Quick Revision Notes

- Pattern: reverse topological BFS.
- Degree counts larger neighbors.
- A vertex joins one layer after its last successor.
- Bounds: O(mn) time and space.
- Hook: number of sink peels is the longest path.
- Time O(mn). Auxiliary space O(mn).
- Peel the largest neighbors first, one longest-path layer at a time.

## 12. References

- [LeetCode 329 — Longest Increasing Path in a Matrix](https://leetcode.com/problems/longest-increasing-path-in-a-matrix/description/)
