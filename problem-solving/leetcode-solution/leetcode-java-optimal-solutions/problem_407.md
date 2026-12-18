# LeetCode 407 — Trapping Rain Water II

## 1. Problem Statement

Given a rectangular terrain height map, return the total rainwater trapped over its cells. Water can escape through side-adjacent paths to the border. Each cell contributes the positive difference between its final water surface and its terrain height. The input remains unchanged.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 407 |
| Difficulty | Hard |
| Primary Pattern | Heap and Priority Queue |
| Supporting Patterns | Boundary flood, bounded integer buckets |
| Data Structures | Primitive priority buckets and visited flags |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/trapping-rain-water-ii/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `[[3,3,3],[3,1,3],[3,3,3]]` | `2` | The center's lowest spill rim is 3. |
| `[[3,1,3],[3,1,3],[3,3,3]]` | `0` | The top opening drains the interior. |

### Constraints

- The matrix has m rows of length n, with `1 ≤ m,n ≤ 200`. Heights lie from zero through 20,000.
- Total trapped volume is bounded by mn times 20,000 and fits int.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

A cell's spill level is the smallest possible maximum terrain height on a path to the boundary. Expand from the boundary in ascending effective height to discover that bottleneck.

### 2.2 Pattern Recognition

A two-dimensional pit can leak through any connected channel. A best-first boundary flood captures the minimum outlet level rather than using independent row or column walls.

### 2.3 Optimal Strategy

Seed all border cells in buckets keyed by elevation. Process increasing buckets, and for each unvisited neighbor charge the positive difference to the current level. Queue it at max(current level, neighbor height).

### 2.4 Why This Approach?

Effective heights never decrease along a flood edge. Their bounded integer range allows a monotone priority queue with O(1) insertion and no comparison heap.

## 3. Interview Explanation

I would allow water to escape from the outside and work inward through the lowest current boundary. Each queued cell has an effective level, which is the height of the lowest bottleneck path we have found from the board edge. I seed every border cell with its own height. When I take the smallest effective level and reach an unseen neighbor, that neighbor has to meet both the current boundary level and its own terrain height. If the terrain is lower, the difference is trapped water. I enqueue it at the larger height. Because effective heights never go down and the terrain heights are bounded integers, I use one bucket per level and scan upward. Each cell enters once, giving linear work in cells plus the height range.

## 4. Step-by-Step Algorithm

1. Return zero if there cannot be any interior cell. Otherwise initialize buckets and mark every border cell before inserting it.
2. Scan levels in ascending order, draining each bucket including newly added cells at that same level.
3. For each removed cell, inspect its valid four neighbors. For an unseen one, mark it, add trapped water, and insert it at its effective level.
4. Return the accumulated water.

## 5. Optimal Java Solution

```java
import java.util.Arrays;

class Solution {
    private static final int[] DIRECTION = {-1, 0, 1, 0, -1};

    public int trapRainWater(int[][] heightMap) {
        int rows = heightMap.length;
        int cols = heightMap[0].length;
        if (rows < 3 || cols < 3) {
            return 0;
        }
        int[] head = new int[20_001];
        Arrays.fill(head, -1);
        int[] next = new int[rows * cols];
        boolean[] seen = new boolean[next.length];
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                if (r == 0 || r == rows - 1 || c == 0 || c == cols - 1) {
                    int cell = r * cols + c;
                    seen[cell] = true;
                    insert(cell, heightMap[r][c], head, next);
                }
            }
        }

        int water = 0;
        for (int level = 0; level < head.length; level++) {
            while (head[level] != -1) {
                int cell = head[level];
                head[level] = next[cell];
                int row = cell / cols;
                int col = cell % cols;
                for (int d = 0; d < 4; d++) {
                    int r = row + DIRECTION[d];
                    int c = col + DIRECTION[d + 1];
                    if (r >= 0 && r < rows && c >= 0 && c < cols && !seen[r * cols + c]) {
                        int neighbor = r * cols + c;
                        seen[neighbor] = true;
                        int terrain = heightMap[r][c];
                        int effective = Math.max(level, terrain);
                        water += effective - terrain;
                        insert(neighbor, effective, head, next);
                    }
                }
            }
        }
        return water;
    }

    private void insert(int cell, int level, int[] head, int[] next) {
        next[cell] = head[level];
        head[level] = cell;
    }
}
```

### Code Explanation

A bucket holds a linked list of encoded cell positions using a shared next array. Marking at insertion is safe because any later boundary expansion has level at least the present one.

## 6. Detailed Dry Run

### 6.1 Input

`[[3,3,3,3],[3,1,5,3],[3,2,1,3],[3,3,3,3]]`.

### 6.2 Initial State

The border populates level 3. All four interior cells are unseen and water total is zero.

```mermaid
flowchart LR
    A["Border 3"] --> B["Cell (2,2): terrain 1, level 3"]
    B --> C["Cell (2,1): terrain 2, level 3"]
    B --> D["Cell (1,2): terrain 5, level 5"]
    C --> E["Cell (1,1): terrain 1, level 3"]
```

### 6.3 Execution Trace

| Popped boundary cell | New interior cell | Effective level | Water added |
| --- | --- | --- | --- |
| (3,2) | (2,2) height 1 | 3 | 2 |
| (2,2) | (1,2) height 5 | 5 | 0 |
| (2,2) | (2,1) height 2 | 3 | 1 |
| (2,1) | (1,1) height 1 | 3 | 2 |

### 6.4 Final State and Output

Return 5. Remaining pops discover no new interior cells.

## 7. Correctness Reasoning

For an unseen neighbor reached from the smallest popped level h, the candidate escape bottleneck is max(h, its terrain). Any alternative lower bottleneck would have to reach the unseen component through an earlier expanded boundary path. That would have discovered the neighbor at an effective level no greater than that alternative before the current pop, or would contradict its terrain as a lower bound. Therefore the first assigned level is minimal. A volume equal to level minus terrain is supported by the surrounding terrain and would drain above that level via its minimizing path. Summing these positive differences over all cells gives the volume.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| No interior | `[[9,1,9]]` | `0` | Every cell is on a boundary. |
| One bowl | `[[3,3,3],[3,1,3],[3,3,3]]` | `2` | One enclosed pit. |
| Open channel | Second example | `0` | Low boundary reaches the center. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

A cell's water level depends on the lowest escape bottleneck, not the nearest wall in one dimension.

### 9.2 Problem-Solving Mental Model

Think of all borders as simultaneous starting outlets and finalize cells by effective spill level.

### 9.3 Key Insight to Remember

A low cell can store water but must still propagate the enclosing level.

### 9.4 Common Mistakes and Pitfalls

Queue the raised effective level, mark each border once, and process all new entries at the current bucket before moving on.

### 9.5 Interviewer Expectations

Justify marking on insertion and distinguish terrain height from the spill-level priority.

### 9.6 Pattern Transfer

Swim in Rising Water (778) uses a related minimax path cost between fixed endpoints.

### 9.7 Memory Hook

Flood inward from the lowest escape level and raise each newly enclosed cell.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(mn+H).** Each cell enters and leaves a level bucket once. Scan H+1 allowed heights for maximum input height bound H=20,000. The bound is linear in the grid size for the fixed height domain.

### 10.2 Space Complexity

**O(mn+H) auxiliary.** Store a link and visited flag per cell and one head per height bucket. **O(1) output.** Return the trapped water volume.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(mn+H) | Each cell enters and leaves a level bucket once. Scan H+1 allowed heights for maximum input height bound H=20,000. The bound is linear in the grid size for the fixed height domain. |
| Auxiliary Space | O(mn+H) | Store a link and visited flag per cell and one head per height bucket. |
| Output Space | O(1) | Return the trapped water volume. |

## 11. Quick Revision Notes

- Pattern is a boundary priority flood.
- Use monotone integer buckets because all levels fit the bounded height domain.
- Time O(mn+H). Auxiliary space O(mn+H).
- Flood inward from the lowest escape level and raise each newly enclosed cell.

## 12. References

- [LeetCode 407 — Trapping Rain Water II](https://leetcode.com/problems/trapping-rain-water-ii/description/)
