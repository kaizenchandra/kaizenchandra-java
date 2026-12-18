# LeetCode 2812 — Find the Safest Path in a Grid

## 1. Problem Statement

A square grid contains thieves at entries of one. Move orthogonally inside the grid from its top-left to its bottom-right, including through thief cells when necessary. A path's safeness is the smallest Manhattan distance between any of its cells and the nearest thief. Return the maximum safeness achievable. The input list stays unchanged.

### Problem Information

| Attribute | Details |
| --- | --- |
| LeetCode Number | 2812 |
| Difficulty | Medium |
| Primary Pattern | Multi-source BFS |
| Supporting Patterns | Bottleneck reachability, integer buckets |
| Data Structures | Primitive distance table, queue, latent frontier buckets |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/find-the-safest-path-in-a-grid/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| [[0,0,1],[0,0,0],[0,0,0]] | 2 | A path along the left and bottom stays distance at least two. |
| [[0,0,0],[0,1,0],[0,0,0]] | 1 | At threshold two, the corners are isolated. |

### Constraints

- 1 ≤ n ≤ 400, all n rows have length n, entries are binary, and at least one thief exists.
- Nearest-thief distances are integers from zero through 2(n−1).

## 2. Optimal Solution Approach

### 2.1 Core Intuition

First label each cell by its distance to the nearest thief. Then a path with safeness at least d exists exactly when the target lies in the start's component among cells labeled at least d. Lowering d only expands that component.

### 2.2 Pattern Recognition

Nearest-source Manhattan distance is a multi-source grid BFS problem. The remaining problem is a maximum bottleneck path over a small integer range, so incremental connectivity can reuse each newly reachable frontier.

### 2.3 Optimal Strategy

Compute distance with all thieves initially queued. Begin the second pass at the start's label and lower the threshold one level at a time. Flood through newly reachable cells at or above the threshold. If an exposed neighbor has a lower label, hold it in a bucket for that label until it activates.

### 2.4 Why This Approach?

The second flood never processes a cell twice. An exposed neighbor can enter the reachable component immediately when its own label becomes eligible. Buckets replace a priority queue.

## 3. Interview Explanation

I would separate determining safety from choosing the path. First I run breadth-first search from all thieves together, so each cell gets its distance to the nearest thief. A path with safety at least d then exists if the start can reach the target through cells whose labels are at least d. I lower that threshold from the start's label and grow the start's reachable component. Whenever the flood sees a lower-labeled neighbor, I save it in the bucket for its label. At that threshold the neighbor can join because its predecessor remains reachable. I process each bucket and drain the newly reachable cells before going lower. The first level reaching the target is the best achievable safety. Both passes take time linear in the number of cells.

## 4. Step-by-Step Algorithm

1. Flatten cell coordinates and queue every thief with distance zero.
2. Run multi-source BFS to assign each unvisited cell one more than the distance of its discovering neighbor.
3. Reset the queue and put the start in the bucket for its own label.
4. Visit thresholds in descending order, activating the waiting chain at that level and then processing all newly reachable cells.
5. Mark each neighbor exposed at its first encounter. Enqueue it immediately when its label is high enough, or insert it in the bucket for its exact label.
6. Return the first level at which the destination is dequeued.

## 5. Optimal Java Solution

```java
import java.util.Arrays;
import java.util.List;

class Solution {
    private static final int[] STEP = {1, 0, -1, 0, 1};

    public int maximumSafenessFactor(List<List<Integer>> grid) {
        int n = grid.size();
        int cells = n * n;
        int[] distance = new int[cells];
        Arrays.fill(distance, -1);
        int[] queue = new int[cells];
        int head = 0;
        int tail = 0;
        int id = 0;
        for (List<Integer> row : grid) {
            for (int thief : row) {
                if (thief == 1) {
                    distance[id] = 0;
                    queue[tail++] = id;
                }
                id++;
            }
        }
        while (head < tail) {
            int cell = queue[head++];
            for (int d = 0; d < 4; d++) {
                int next = neighbor(cell, n, d);
                if (next >= 0 && distance[next] == -1) {
                    distance[next] = distance[cell] + 1;
                    queue[tail++] = next;
                }
            }
        }

        int[] waiting = new int[distance[0] + 1];
        int[] nextWaiting = new int[cells];
        boolean[] exposed = new boolean[cells];
        exposed[0] = true;
        waiting[distance[0]] = 1;
        head = tail = 0;
        for (int level = distance[0]; level >= 0; level--) {
            for (int entry = waiting[level]; entry != 0; entry = nextWaiting[entry - 1]) {
                queue[tail++] = entry - 1;
            }
            while (head < tail) {
                int cell = queue[head++];
                if (cell == cells - 1) {
                    return level;
                }
                for (int d = 0; d < 4; d++) {
                    int next = neighbor(cell, n, d);
                    if (next < 0 || exposed[next]) {
                        continue;
                    }
                    exposed[next] = true;
                    int label = distance[next];
                    if (label >= level) {
                        queue[tail++] = next;
                    } else {
                        nextWaiting[next] = waiting[label];
                        waiting[label] = next + 1;
                    }
                }
            }
        }
        return 0;
    }

    private int neighbor(int cell, int n, int direction) {
        int row = cell / n + STEP[direction];
        int col = cell % n + STEP[direction + 1];
        return row >= 0 && row < n && col >= 0 && col < n ? row * n + col : -1;
    }
}
```

### Code Explanation

Waiting-chain entries use cell ID plus one, leaving zero as the empty sentinel. The same FIFO array serves both passes. Exposed flags include both queued and deferred cells.

## 6. Detailed Dry Run

### 6.1 Input

grid = [[0,0,0],[0,1,0],[0,0,0]].

### 6.2 Initial State

Distances after the first pass are [[2,1,2],[1,0,1],[2,1,2]]. In the second pass only the start is scheduled, at level 2.

```mermaid
flowchart LR
    A["Start (0,0), label 2"] --> B["Level 1 exposes edge cells"]
    B --> C["Flood around center thief"]
    C --> D["Goal reachable at level 1"]
```

### 6.3 Execution Trace

| Level | Popped cells before deciding | Deferred cells added | Result |
| --- | --- | --- | --- |
| 2 | (0,0) | (1,0),(0,1) at level 1 | Destination not reachable |
| 1 | (0,1),(1,0),(0,2),(2,0),(1,2),(2,1),(2,2) | (1,1) at level 0 | Return 1 |

### 6.4 Final State and Output

Return 1. A path around the center thief reaches the target at threshold one, while level two cannot leave the start.

## 7. Correctness Reasoning

In the first BFS, distance from a nearest thief is the first arrival depth because all sources start at zero and all grid moves have unit cost. For the threshold sweep, a cell queued immediately extends a path whose labels all meet the threshold. A deferred cell is adjacent to an already reached predecessor whose path stays valid at every lower threshold, so activation at its own label is sound. For completeness, when a level has drained, a path through eligible cells cannot have a first unreached cell: its reached predecessor would expose it, and it would either be enqueued immediately or activate by the current level. Thus the first level reaching the goal is feasible and every earlier level is infeasible. Labels above the start's cannot be feasible.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| One thief cell | [[1]] | 0 | Start and goal are the thief. |
| Thief at endpoint | [[1,0],[0,0]] | 0 | The bottleneck includes endpoints. |
| Threshold must fall | [[0,0,0],[0,1,0],[0,0,0]] | 1 | The start alone is reachable at its own label. |
| Best path avoids thief | [[0,0,1],[0,0,0],[0,0,0]] | 2 | High-safety detour preserves the endpoint bound. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Look for nearest-source distances as cell labels, followed by maximizing the weakest label along a path.

### 9.2 Problem-Solving Mental Model

Compute local safety once, then sweep thresholds without recomputing the reachable component.

### 9.3 Key Insight to Remember

An exposed lower-safety cell joins as soon as the threshold falls to its own label.

### 9.4 Common Mistakes and Pitfalls

Start with all thieves, include both endpoints in the path minimum, and allow multiple waiting cells in one bucket.

### 9.5 Interviewer Expectations

Prove the distance transform and the monotone threshold flood independently.

### 9.6 Pattern Transfer

Bucketed bottleneck search transfers to other bounded-integer activation and water-level path tasks.

### 9.7 Memory Hook

Measure safety first and flood from high thresholds down.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**Θ(n²).** Multi-source BFS processes n² cells. The threshold sweep processes each cell and each of O(n) possible distance levels at most once.

### 10.2 Space Complexity

**O(n²) auxiliary.** Distances, queue, frontier links and exposure flags use one entry per cell. Threshold heads use O(n) entries. **O(1) output.** Return the largest minimum distance along a path.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
| --- | --- | --- |
| Time Complexity | Θ(n²) | Multi-source BFS processes n² cells. The threshold sweep processes each cell and each of O(n) possible distance levels at most once. |
| Auxiliary Space | O(n²) | Distances, queue, frontier links and exposure flags use one entry per cell. Threshold heads use O(n) entries. |
| Output Space | O(1) | Return the largest minimum distance along a path. |

## 11. Quick Revision Notes

- Multi-source BFS finds exact nearest-thief labels.
- A second flood only expands as labels become eligible.
- First reachable destination yields the maximum bottleneck.
- Θ(n²) time, O(n²) auxiliary space.
- Measure safety first and flood from high thresholds down.

## 12. References

- [LeetCode 2812 — Find the Safest Path in a Grid](https://leetcode.com/problems/find-the-safest-path-in-a-grid/description/)
