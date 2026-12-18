# LeetCode 1091 — Shortest Path in Binary Matrix

## 1. Problem Statement

In a square binary grid, find the minimum number of zero cells on a path from the upper-left to the lower-right, counting both endpoints. A step may go to any of eight adjacent cells sharing an edge or corner. Return −1 when no path exists. The selected implementation marks discovered cells in the input.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 1091 |
| Difficulty | Medium |
| Primary Pattern | Breadth-First Search |
| Supporting Patterns | Unweighted shortest path, matrix traversal |
| Data Structures | Grid and primitive queue |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/shortest-path-in-binary-matrix/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `[[0,1],[1,0]]` | `2` | A diagonal step reaches the destination. |
| `[[1,0],[0,0]]` | `-1` | The starting cell must be open. |

### Constraints

- The grid is n × n, `1 ≤ n ≤ 100`, and each cell holds zero or one.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

All steps cost one, so BFS first reaches a cell along a shortest path. Begin at distance one because the starting cell counts.

### 2.2 Pattern Recognition

An unweighted shortest route with local moves calls for layered BFS on an implicit graph. Binary grid values let a discovered zero be marked as one.

### 2.3 Optimal Strategy

Reject blocked endpoints. Enqueue and mark the start, expand full BFS layers through unseen zeros in eight directions, and return the current length when the destination is popped.

### 2.4 Why This Approach?

Layered search guarantees the first destination length is minimal. A primitive queue and in-place visited state avoid a separate distance grid.

## 3. Interview Explanation

I would model each zero cell as a vertex and allow a move across any of its eight neighbors. Because every move has the same cost, breadth-first search explores paths in increasing length. I first check that both endpoints are open. Then I start the queue at the origin with a path length of one, since the problem counts cells. I snapshot the queue length before each layer and only process those cells at that distance. For every open neighbor I mark it immediately and enqueue it, so it never enters twice. When I remove the bottom-right cell, the current layer gives the shortest length. If the queue empties, there is no path. Each cell has only eight directions, giving O(n²) time and queue space in the worst case.

## 4. Step-by-Step Algorithm

1. Return −1 if either endpoint is blocked. Allocate a queue, mark and append the start, and initialize the length to one.
2. For each layer, save the current write position as its exclusive end.
3. Dequeue exactly that layer. Return its length if the destination is reached.
4. Append all in-bounds unvisited zero neighbors after marking them. After the layer, increment length.
5. Return −1 if the queue empties.

## 5. Optimal Java Solution

```java
class Solution {
    public int shortestPathBinaryMatrix(int[][] grid) {
        int n = grid.length;
        if (grid[0][0] != 0 || grid[n - 1][n - 1] != 0) {
            return -1;
        }
        int[] queue = new int[n * n];
        int read = 0;
        int write = 0;
        queue[write++] = 0;
        grid[0][0] = 1;
        int length = 1;
        while (read < write) {
            int layerEnd = write;
            while (read < layerEnd) {
                int cell = queue[read++];
                if (cell == n * n - 1) {
                    return length;
                }
                int row = cell / n;
                int column = cell % n;
                for (int dr = -1; dr <= 1; dr++) {
                    for (int dc = -1; dc <= 1; dc++) {
                        int r = row + dr;
                        int c = column + dc;
                        // The current cell is already marked, so (0,0) is skipped.
                        if (r >= 0 && r < n && c >= 0 && c < n && grid[r][c] == 0) {
                            grid[r][c] = 1;
                            queue[write++] = r * n + c;
                        }
                    }
                }
            }
            length++;
        }
        return -1;
    }
}
```

### Code Explanation

Cell IDs encode row and column. `layerEnd` freezes this layer while `write` grows as neighbors enter the next one.

## 6. Detailed Dry Run

### 6.1 Input

`[[0,0,1],[1,0,0],[1,1,0]]`.

### 6.2 Initial State

The queue contains (0,0), marked as one. The current path length is one.

```mermaid
flowchart LR
    A["Layer 1: (0,0)"] --> B["Layer 2: (0,1), (1,1)"]
    B --> C["Layer 3: (1,2), (2,2)"]
```

### 6.3 Execution Trace

| Length | Cell removed | New cells in enqueue order | Pending cells |
| --- | --- | --- | --- |
| 1 | (0,0) | (0,1), (1,1) | [(0,1),(1,1)] |
| 2 | (0,1) | (1,2) | [(1,1),(1,2)] |
| 2 | (1,1) | (2,2) | [(1,2),(2,2)] |
| 3 | (1,2) | None | [(2,2)] |
| 3 | (2,2) | Destination found | [] |

### 6.4 Final State and Output

Return 3. One shortest path is (0,0), (1,1), (2,2).

## 7. Correctness Reasoning

Each queued cell is a reachable open cell and the attached layer gives a path of that length. By induction all cells with shortest length d are discovered by expanding length d−1 cells, and no longer candidate is expanded first. Marking at discovery preserves the first, shortest route. Thus a reached destination yields the exact minimum and an exhausted queue excludes every possible path.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Open singleton | `[[0]]` | `1` | Count the source cell. |
| Blocked destination | `[[0,0],[0,1]]` | `-1` | Fail before search. |
| Diagonal only | `[[0,1],[1,0]]` | `2` | Corner moves are legal. |
| Disconnected | `[[0,1,1],[1,1,1],[1,1,0]]` | `-1` | Both endpoints open but disconnected. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Look for “shortest”, uniform step costs, and explicit adjacency rules.

### 9.2 Problem-Solving Mental Model

Separate path length accounting from queue discovery. The queue layer contains nodes at one shortest distance.

### 9.3 Key Insight to Remember

The first BFS arrival has the fewest steps, and the requested answer is one more than the number of steps.

### 9.4 Common Mistakes and Pitfalls

Allow diagonal movement, reject blocked endpoints, and mark before enqueue. Starting the count at zero gives edge count instead of cell count.

### 9.5 Interviewer Expectations

Explain layering and acknowledge the intentional mutation.

### 9.6 Pattern Transfer

Rotting Oranges (994) uses the same layer principle with several sources.

### 9.7 Memory Hook

Start at length one, expand layers in eight directions.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(n²).** A square grid of side n has n² cells and at most eight moves per cell. Every reachable open cell is queued once.

### 10.2 Space Complexity

**O(n²) auxiliary.** The queue reserves one slot per cell and the input stores discovery marks. **O(1) output.** The answer is a path length or −1.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(n²) | A square grid of side n has n² cells and at most eight moves per cell. Every reachable open cell is queued once. |
| Auxiliary Space | O(n²) | The queue reserves one slot per cell and the input stores discovery marks. |
| Output Space | O(1) | The answer is a path length or −1. |

## 11. Quick Revision Notes

- Pattern: unweighted grid BFS.
- Layer end is frozen before adding neighbors.
- Blocked endpoints fail and diagonals are valid.
- Bounds: O(n²) time and queue space.
- Hook: count the start as one.
- Time O(n²). Auxiliary space O(n²).
- Start at length one, expand layers in eight directions.

## 12. References

- [LeetCode 1091 — Shortest Path in Binary Matrix](https://leetcode.com/problems/shortest-path-in-binary-matrix/description/)
