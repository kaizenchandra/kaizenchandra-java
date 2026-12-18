# LeetCode 1293 — Shortest Path in a Grid with Obstacles Elimination

## 1. Problem Statement

Move from the top-left cell to the bottom-right cell of a binary grid in one step per orthogonal move. A one is an obstacle, and you can eliminate at most k obstacles to enter those cells. Return the fewest steps, or −1 if the destination cannot be reached. The method leaves the grid unchanged.

### Problem Information

| Attribute | Details |
| --- | --- |
| LeetCode Number | 1293 |
| Difficulty | Hard |
| Primary Pattern | Breadth-First Search |
| Supporting Patterns | Resource-state dominance, grid traversal |
| Data Structures | Per-cell budget table and FIFO queue |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/shortest-path-in-a-grid-with-obstacles-elimination/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| grid = [[0,1,1],[0,1,0]], k = 1 | 3 | Go down and then right twice, eliminating the center obstacle. |
| grid = [[0,1,1],[1,1,1],[1,0,0]], k = 1 | −1 | Reaching the destination requires eliminating at least two obstacles. |

### Constraints

- 1 ≤ m,n ≤ 40 and 1 ≤ k ≤ m·n. Cells are zero or one, including zero at both endpoints.
- Distance counts moves, so a one-cell grid has answer zero.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

A BFS state needs a position and remaining eliminations. At equal or greater distance, returning to a known cell with no more budget cannot help: an earlier state can follow the same continuation.

### 2.2 Pattern Recognition

Uniform move costs suggest BFS. An obstacle budget changes feasibility, so position-only visited flags lose information. A resource-dominance table can compact the accepted states.

### 2.3 Optimal Strategy

If k covers all intermediate cells on a Manhattan path, return the Manhattan distance. Otherwise BFS by layers, recording the highest remaining budget seen at each cell. Advance through zero cells at no cost to budget and through obstacles at cost one. Enqueue only strict improvements with nonnegative budget.

### 2.4 Why This Approach?

Dominance preserves shorter solutions and prevents exploring states that are no better than an already admitted earlier arrival. A path of minimum length can be simple because revisiting a cell only adds moves and cannot remove a constraint on a simple suffix.

## 3. Interview Explanation

I would use BFS since moving to any neighboring cell costs one step. I cannot mark a cell as visited without recording its budget, because a later arrival with more eliminations left might be the only one that can finish. I keep the largest remaining budget discovered at each location. As layers advance, any earlier or same-layer arrival with at least that much budget can follow the same future route, so I discard dominated arrivals. Entering a one subtracts one from the remaining budget, and a negative result is illegal. The first time I dequeue the goal gives the minimum number of steps. If the starting budget already covers every intermediate position of a Manhattan path, I can immediately return that distance.

## 4. Step-by-Step Algorithm

1. Compute Manhattan distance and return it if k is at least the number of intermediate positions.
2. Initialize all best budgets to −1, mark the start with k, and enqueue the start.
3. Process each BFS layer at its step count. Return the step count upon removing the target.
4. For every in-bounds neighbor, subtract the cell's obstacle cost. Enqueue only when the result exceeds its stored best budget.
5. Update stored budget on enqueue, then proceed to the next layer. Return −1 if the queue empties.

## 5. Optimal Java Solution

```java
import java.util.ArrayDeque;
import java.util.Arrays;

class Solution {
    private record State(int row, int col, int remaining) {}

    public int shortestPath(int[][] grid, int k) {
        int rows = grid.length;
        int columns = grid[0].length;
        int direct = rows + columns - 2;
        if (k >= direct - 1) {
            return direct;
        }
        int[][] best = new int[rows][columns];
        for (int[] row : best) {
            Arrays.fill(row, -1);
        }

        ArrayDeque<State> queue = new ArrayDeque<>();
        queue.addLast(new State(0, 0, k));
        best[0][0] = k;
        int[] move = {1, 0, -1, 0, 1};
        for (int distance = 0; !queue.isEmpty(); distance++) {
            for (int left = queue.size(); left > 0; left--) {
                State current = queue.removeFirst();
                if (current.row() == rows - 1 && current.col() == columns - 1) {
                    return distance;
                }
                for (int d = 0; d < 4; d++) {
                    int row = current.row() + move[d];
                    int col = current.col() + move[d + 1];
                    if (row < 0 || row >= rows || col < 0 || col >= columns) {
                        continue;
                    }
                    int remaining = current.remaining() - grid[row][col];
                    if (remaining > best[row][col]) {
                        best[row][col] = remaining;
                        queue.addLast(new State(row, col, remaining));
                    }
                }
            }
        }
        return -1;
    }
}
```

### Code Explanation

The comparison against the table's −1 initial value also rejects negative remaining budget. The queue record retains the budget for that exact entry rather than reading a budget that might have been improved by a different route.

## 6. Detailed Dry Run

### 6.1 Input

grid = [[0,1,1],[0,1,0]], k = 1.

### 6.2 Initial State

Manhattan distance is 3 and the shortcut needs at least 2 eliminations. The queue starts with (0,0,1).

```mermaid
flowchart LR
    A["(0,0), budget 1"] --> B["(1,0), budget 1"]
    B --> C["(1,1), budget 0"]
    C --> D["(1,2), goal in 3 steps"]
```

### 6.3 Execution Trace

| Distance | States processed in queue order | Newly admitted states |
| --- | --- | --- |
| 0 | (0,0,1) | (1,0,1), (0,1,0) |
| 1 | (1,0,1), (0,1,0) | (1,1,0) |
| 2 | (1,1,0) | (1,2,0) |
| 3 | (1,2,0) | Return 3 |

### 6.4 Final State and Output

Return 3. The middle cell in the bottom row consumes the only elimination.

## 7. Correctness Reasoning

BFS processes states in nondecreasing distance. If a proposed arrival is pruned, an admitted state at the same cell was discovered no later and has at least as much remaining budget. Any feasible continuation from the pruned arrival can be followed from that state within no more total steps, so pruning cannot remove the shortest possible answer. The cost model is sufficient because any shortest feasible walk can have loops removed, leaving a simple path that enters each obstacle at most once. Thus the BFS finds a shortest route or exhausts all undominated possibilities. For the shortcut, a Manhattan path has exactly distance−1 intermediate cells, so covering every one guarantees a route with the global distance lower bound.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| One cell | [[0]], k = 1 | 0 | Start equals destination. |
| All needed eliminations available | [[0,1],[1,0]], k = 1 | 2 | Manhattan shortcut. |
| Insufficient budget | [[0,1,1],[1,1,1],[1,0,0]], k = 1 | −1 | No valid state reaches the goal. |
| Budget-dependent route | [[0,1,1],[0,1,0]], k = 1 | 3 | Preserving budget enables the shortest path. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Look for unit-cost shortest paths with an extra resource that changes which edges are available.

### 9.2 Problem-Solving Mental Model

Add the resource to the state, then ask when an earlier arrival can dominate a later one at the same position.

### 9.3 Key Insight to Remember

A state reached no later with at least as much budget can reproduce any continuation of the weaker state.

### 9.4 Common Mistakes and Pitfalls

Deduct the obstacle when entering, update best on enqueue, and preserve available budget per queued entry.

### 9.5 Interviewer Expectations

Explain why a single visited bit fails and why the Manhattan shortcut excludes both free endpoints.

### 9.6 Pattern Transfer

BFS dominance also applies to shortest paths with limited coupons, wall breaks, or other monotonically consumed resources.

### 9.7 Memory Hook

BFS by distance and revisit only with more budget.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(mn·K) worst case.** For an m-by-n grid and K=k+1 possible remaining budgets, a cell can be queued only when its best budget strictly increases. Each queued state inspects four directions.

### 10.2 Space Complexity

**O(mn·K) worst case auxiliary.** The dominance table uses O(mn) entries. The queue is bounded by the total accepted states. **O(1) output.** Return a distance or −1.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
| --- | --- | --- |
| Time Complexity | O(mn·K) worst case | For an m-by-n grid and K=k+1 possible remaining budgets, a cell can be queued only when its best budget strictly increases. Each queued state inspects four directions. |
| Auxiliary Space | O(mn·K) worst case | The dominance table uses O(mn) entries. The queue is bounded by the total accepted states. |
| Output Space | O(1) | Return a distance or −1. |

## 11. Quick Revision Notes

- Pattern: resource-aware BFS with per-cell dominance.
- Budget decreases by the neighbor's obstacle bit.
- The goal's first dequeued distance is optimal.
- O(mn·K) worst case time, O(mn·K) worst case auxiliary space.
- BFS by distance and revisit only with more budget.

## 12. References

- [LeetCode 1293 — Shortest Path in a Grid with Obstacles Elimination](https://leetcode.com/problems/shortest-path-in-a-grid-with-obstacles-elimination/description/)
