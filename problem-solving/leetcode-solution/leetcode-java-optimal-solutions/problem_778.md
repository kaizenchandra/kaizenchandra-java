# LeetCode 778 — Swim in Rising Water

## 1. Problem Statement

An n-by-n grid specifies ground elevations. At integer time t, you can swim between orthogonally adjacent cells inside the grid if both elevations are at most t. Travel through any number of available cells takes no time. Return the earliest time when the bottom-right cell is reachable from the top-left. The grid stays unchanged.

### Problem Information

| Attribute | Details |
| --- | --- |
| LeetCode Number | 778 |
| Difficulty | Hard |
| Primary Pattern | Breadth-First Search |
| Supporting Patterns | Integer priority buckets, flood fill |
| Data Structures | Primitive queue, waiting buckets, discovery flags |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/swim-in-rising-water/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| [[0,8,2],[1,7,3],[4,5,6]] | 6 | A path along the left and bottom edges reaches the target as soon as it opens. |
| [[0]] | 0 | The starting cell is already the destination. |

### Constraints

- 1 ≤ n ≤ 50, and the grid has n rows of n entries.
- Its n² elevations are distinct integers in [0,n²−1]. They form a dense range for indexing frontier buckets.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

As the water level rises, the reachable region grows. When the wave reaches the neighbor of a cell that is too high, save that cell until its own elevation becomes available. Each level has at most one such dormant cell to activate because elevations are unique.

### 2.2 Pattern Recognition

The path cost is the maximum elevation seen, so the time threshold controls reachability. A small, dense range of unique elevations allows a bucketed flood fill with constant-time operations per cell.

### 2.3 Optimal Strategy

Schedule the start in its elevation bucket. Advance time levels. For each level, move the waiting cell for that level to the queue, then fully process the cells reachable at the current level. Enqueue reachable neighbors immediately and defer higher ones in their elevation buckets. Stop when the target is removed from the queue.

### 2.4 Why This Approach?

A monotone flood reuses all reachability work across levels. Dense unique elevations remove the need for a heap inside this sweep. In the worst case, both the number of levels and the number of processed cells are quadratic in the side length.

## 3. Interview Explanation

I would view time as a threshold on cells instead of a cost for each move. At a fixed level I can flood through any reachable neighbor below or at that level. When I discover a higher neighbor, I know it can be reached as soon as the level meets its elevation, because the path to its predecessor stays available. So I save its position in a bucket indexed by elevation. The elevations are unique and cover a small dense range, so one array slot per level is enough. At each level I enqueue its waiting cell, then drain all the cells reachable now. The first time the search processes the target is the answer. Every level and every cell is processed at most once, giving quadratic time in the side length.

## 4. Step-by-Step Algorithm

1. Flatten cell coordinates to integer IDs and allocate the discovery flags, waiting buckets, and FIFO array.
2. Mark the start scheduled in its elevation bucket, using ID plus one to distinguish empty slots.
3. For each water level in increasing order, append the waiting cell at that level if one exists.
4. Pop queued cells until the queue is exhausted, returning the level if the target is reached.
5. Mark each unseen in-bounds neighbor on discovery. Enqueue it immediately if its elevation is at most the current level, or place it in its future bucket.

## 5. Optimal Java Solution

```java
class Solution {
    public int swimInWater(int[][] grid) {
        int side = grid.length;
        int cells = side * side;
        int[] waiting = new int[cells];
        int[] queue = new int[cells];
        boolean[] discovered = new boolean[cells];
        int[] step = {1, 0, -1, 0, 1};
        waiting[grid[0][0]] = 1;
        discovered[0] = true;
        int head = 0;
        int tail = 0;
        for (int level = 0; level < cells; level++) {
            if (waiting[level] != 0) {
                queue[tail++] = waiting[level] - 1;
            }
            while (head < tail) {
                int cell = queue[head++];
                if (cell == cells - 1) {
                    return level;
                }
                for (int d = 0; d < 4; d++) {
                    int row = cell / side + step[d];
                    int col = cell % side + step[d + 1];
                    if (row < 0 || row >= side || col < 0 || col >= side) {
                        continue;
                    }
                    int neighbor = row * side + col;
                    if (discovered[neighbor]) {
                        continue;
                    }
                    discovered[neighbor] = true;
                    int elevation = grid[row][col];
                    if (elevation <= level) {
                        queue[tail++] = neighbor;
                    } else {
                        waiting[elevation] = neighbor + 1;
                    }
                }
            }
        }
        throw new IllegalStateException("Destination is unreachable");
    }
}
```

### Code Explanation

The queue only grows because a cell is discovered once. The head index advances across all levels. A discovery flag can be set even on a deferred cell because the adjacent reachable predecessor guarantees entry at that cell's elevation.

## 6. Detailed Dry Run

### 6.1 Input

grid = [[0,8,2],[1,7,3],[4,5,6]].

### 6.2 Initial State

Only (0,0) is discovered, waiting at level zero. The queue is empty. Neighbors are considered down, right, up, and left.

```mermaid
flowchart LR
    A["(0,0), level 0"] --> B["(1,0), level 1"]
    A --> H["(0,1), waiting at 8"]
    B --> C["(2,0), level 4"]
    C --> D["(2,1), level 5"]
    D --> T["(2,2), reached at 6"]
```

### 6.3 Execution Trace

| Level | Queue work | Newly scheduled cells | Result |
| --- | --- | --- | --- |
| 0 | Process (0,0) | (1,0) at 1, (0,1) at 8 | Continue |
| 1 | Process (1,0) | (2,0) at 4, (1,1) at 7 | Continue |
| 2, 3 | No waiting entry | None | Continue |
| 4 | Process (2,0) | (2,1) at 5 | Continue |
| 5 | Process (2,1) | (2,2) at 6 | Continue |
| 6 | Process (2,2) | None | Return 6 |

### 6.4 Final State and Output

The route via the left column and the bottom row has maximum elevation six. The target itself has elevation six.

## 7. Correctness Reasoning

Every queue insertion is sound. A deferred node is adjacent to a node reached at a lower level, so a valid route exists when its bucket activates. An immediate insertion extends a valid route at the current level. For completeness, after fully processing level t, any safe route from the start has all its vertices processed. If the route had a first unprocessed cell, its predecessor would have exposed it on or before t, and it would be queued or activated by t because its own elevation is at most t. This contradicts the drained queue. The first processed target therefore gives the minimum feasible level.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Singleton | [[0]] | 0 | Start equals target. |
| High start | [[3,0],[1,2]] | 3 | Flood cannot begin before start is safe. |
| Low target behind a barrier | [[0,3],[2,1]] | 2 | Target elevation alone is insufficient. |
| Mixed frontier | [[0,8,2],[1,7,3],[4,5,6]] | 6 | Some queued future cells remain unused. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Look for bottleneck path cost, instantaneous movement under a threshold, and a dense range of activation times.

### 9.2 Problem-Solving Mental Model

Ask how to reuse a previous threshold's reachable component. Store exposed cells that need future activation instead of repeating a reachability check.

### 9.3 Key Insight to Remember

Every exposed higher cell opens at exactly its own elevation because its predecessor already has a safe path.

### 9.4 Common Mistakes and Pitfalls

Schedule the start at its actual elevation, use only four directions, and mark cells when scheduled to avoid duplicate work.

### 9.5 Interviewer Expectations

Explain why first exposure is enough and why an empty bucket does not end the search.

### 9.6 Pattern Transfer

Bucketed activation can handle other flood-fill problems where reachability only grows and each item has a bounded integer opening time.

### 9.7 Memory Hook

Flood now and schedule higher neighbors for later.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**Θ(n²) worst case.** There are n² elevation values and cells. Check each level at most once, and process each cell and its four neighbors at most once.

### 10.2 Space Complexity

**O(n²) auxiliary.** Queue, waiting buckets, and discovery flags hold one entry per grid cell or elevation. **O(1) output.** Return the first reachable water level.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
| --- | --- | --- |
| Time Complexity | Θ(n²) worst case | There are n² elevation values and cells. Check each level at most once, and process each cell and its four neighbors at most once. |
| Auxiliary Space | O(n²) | Queue, waiting buckets, and discovery flags hold one entry per grid cell or elevation. |
| Output Space | O(1) | Return the first reachable water level. |

## 11. Quick Revision Notes

- Pattern: BFS with deferred elevation buckets.
- One reachable neighbor establishes the cell's activation time.
- Stop at the first processed target.
- Θ(n²) worst case time, O(n²) auxiliary space.
- Flood now and schedule higher neighbors for later.

## 12. References

- [LeetCode 778 — Swim in Rising Water](https://leetcode.com/problems/swim-in-rising-water/description/)
