# LeetCode 994 — Rotting Oranges

## 1. Problem Statement

Grid cells hold 0 for empty, 1 for fresh, or 2 for rotten. Each minute, every fresh orange adjacent horizontally or vertically to an already rotten one becomes rotten. Return the minimum minutes until no fresh oranges remain, or −1 if some never rot. The solution records newly rotten oranges directly in the grid.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 994 |
| Difficulty | Medium |
| Primary Pattern | Multi-source BFS |
| Supporting Patterns | Graph traversal; level processing |
| Data Structures | Grid, primitive queue, and four-direction offsets |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/rotting-oranges/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `[[2,1,1],[1,1,0],[0,1,1]]` | `4` | The last orange rots at the far end of a four-edge path. |
| `[[2,0,1]]` | `-1` | The empty gap blocks propagation. |

### Constraints

- The grid has m rows of n columns with `1 <= m,n <= 10`.
- Each cell contains 0, 1, or 2. Diagonal neighbors do not touch.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

Rot spreads across one edge per minute from all sources together. An orange's rotting time is its shortest path length from the nearest rotten source through orange cells.

### 2.2 Pattern Recognition

Simultaneous spread from multiple sources and a unit-time step are exactly multi-source BFS layers.

### 2.3 Optimal Strategy

Queue all initially rotten cells and count fresh cells. Process one snapshot of current queue entries per minute, enqueueing fresh neighbors and marking them immediately. Stop when fresh reaches zero or the queue is exhausted.

### 2.4 Why This Approach?

Each orange is discovered at its earliest rotting minute and cannot be queued twice. A queue-end snapshot prevents same-minute chain reactions.

## 3. Interview Explanation

I'll treat each orange as a grid vertex and start a BFS with every initially rotten orange in the queue. At minute zero, those are the sources. I'll process one queue layer at a time. When a rotten orange touches a fresh neighbor, I'll mark that neighbor rotten immediately and enqueue it for the next layer. Taking a snapshot of the queue end before processing a layer prevents a newly rotten orange from causing another infection in the same minute. I also keep a fresh count, so I can stop as soon as it hits zero. If the queue empties while fresh oranges remain, those cells are unreachable. The algorithm visits each grid cell a bounded number of times.

## 4. Step-by-Step Algorithm

1. Scan the grid, enqueue each initial rotten cell's encoded position, and count fresh oranges.
2. While fresh oranges and queued cells remain, save the queue end for this layer.
3. Pop every cell up to the saved end. For each in-bounds fresh orthogonal neighbor, set it to 2, decrement fresh, and enqueue it.
4. After each layer increment minutes. Return minutes if fresh is zero or −1 otherwise.

## 5. Optimal Java Solution

```java
class Solution {
    public int orangesRotting(int[][] grid) {
        int rows = grid.length;
        int columns = grid[0].length;
        int[] queue = new int[rows * columns];
        int read = 0;
        int write = 0;
        int fresh = 0;
        for (int row = 0; row < rows; row++) {
            for (int column = 0; column < columns; column++) {
                if (grid[row][column] == 2) {
                    queue[write++] = row * columns + column;
                } else if (grid[row][column] == 1) {
                    fresh++;
                }
            }
        }

        int[] offsets = {-1, 0, 1, 0, -1};
        int minutes = 0;
        while (fresh > 0 && read < write) {
            int layerEnd = write;
            while (read < layerEnd) {
                int cell = queue[read++];
                int row = cell / columns;
                int column = cell % columns;
                for (int direction = 0; direction < 4; direction++) {
                    int nr = row + offsets[direction];
                    int nc = column + offsets[direction + 1];
                    if (nr >= 0 && nr < rows && nc >= 0 && nc < columns && grid[nr][nc] == 1) {
                        grid[nr][nc] = 2;
                        fresh--;
                        queue[write++] = nr * columns + nc;
                    }
                }
            }
            minutes++;
        }
        return fresh == 0 ? minutes : -1;
    }
}
```

### Code Explanation

Positions encode as `row * columns + column`. Marking fresh cells before enqueueing protects the counter and prevents duplicates when several sources reach the same cell.

## 6. Detailed Dry Run

### 6.1 Input

`grid = [[2,1,1],[1,1,0],[0,1,1]]`.

### 6.2 Initial State

Queue begins with (0,0), fresh count 6, minutes 0. Coordinates are zero-based.

```mermaid
flowchart LR
    A["Minute 0: (0,0)"] --> B["Minute 1: (0,1), (1,0)"]
    B --> C["Minute 2: (0,2), (1,1)"]
    C --> D["Minute 3: (2,1)"]
    D --> E["Minute 4: (2,2)"]
```

### 6.3 Execution Trace

| Minute completed | Newly rotten cells in enqueue order | Fresh left |
| --- | --- | --- |
| 1 | (0,1), (1,0) | 4 |
| 2 | (0,2), (1,1) | 2 |
| 3 | (2,1) | 1 |
| 4 | (2,2) | 0 |

### 6.4 Final State and Output

Return 4. No fresh cell remains when the fourth layer finishes.

## 7. Correctness Reasoning

Initially every source has distance zero. A BFS layer contains exactly the cells newly rotten at that layer's time that still need expanding. Every newly discovered fresh neighbor is adjacent to the current layer and becomes rotten one minute later. If there had been a shorter route, an earlier layer would already have marked it. Marking at discovery also ensures uniqueness. When fresh reaches zero, the minute count is the latest shortest distance; if the queue empties first, remaining fresh cells have no path from a source.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| No fresh | `[[0,2]]` | `0` | No minutes elapse. |
| Fresh without source | `[[1]]` | `-1` | Queue begins empty. |
| Several sources | `[[2,1,1,1,2]]` | `2` | Fronts meet in the center. |
| Diagonal only | `[[2,0],[0,1]]` | `-1` | Diagonal spread is impossible. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Propagation is simultaneous, local and unit-time, with several initial sources.

### 9.2 Problem-Solving Mental Model

Translate time into distance from the nearest source and keep each distance layer separate.

### 9.3 Key Insight to Remember

Queueing all sources at time zero automatically picks the earliest possible infection time.

### 9.4 Common Mistakes and Pitfalls

Reading newly queued cells in the current layer speeds the simulation incorrectly. Decrementing the fresh count before a visited check can count an orange twice.

### 9.5 Interviewer Expectations

Explain the minute counter, source initialization, and unreachable-cell criterion.

### 9.6 Pattern Transfer

LeetCode 200 — Number of Islands also explores four-way grid adjacency, but tracks components rather than synchronized shortest arrival times.

### 9.7 Memory Hook

All rotten sources start together; one BFS layer is one minute.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**Θ(mn) worst case.** Scan the m by n grid once, then queue each original or newly rotten orange at most once, checking four neighbors.

### 10.2 Space Complexity

**O(mn) auxiliary.** The primitive queue stores at most one entry per grid cell. **O(1) output.** Return elapsed minutes or −1.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | Θ(mn) worst case | Scan the m by n grid once, then queue each original or newly rotten orange at most once, checking four neighbors. |
| Auxiliary Space | O(mn) | The primitive queue stores at most one entry per grid cell. |
| Output Space | O(1) | Return elapsed minutes or −1. |

## 11. Quick Revision Notes

- Pattern and state — multi-source queue and fresh counter.
- Invariant — newly discovered cells are marked and scheduled for the next layer.
- Boundary — no fresh oranges means zero minutes.
- Pitfall — freeze the queue end before processing each minute.
- Time Θ(mn) worst case. Auxiliary space O(mn).
- All rotten sources start together; one BFS layer is one minute.

## 12. References

- [LeetCode 994 — Rotting Oranges](https://leetcode.com/problems/rotting-oranges/description/)
