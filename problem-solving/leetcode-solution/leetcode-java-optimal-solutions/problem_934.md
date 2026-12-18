# LeetCode 934 — Shortest Bridge

## 1. Problem Statement

A square binary grid contains exactly two islands of side-connected land cells. Return the minimum number of water cells that must become land to connect them. Diagonal contact does not connect islands. This implementation uses temporary mark values in the grid and leaves those marks in place.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 934 |
| Difficulty | Medium |
| Primary Pattern | Multi-source BFS |
| Supporting Patterns | Island labeling, grid traversal |
| Data Structures | Primitive queue and input marks |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/shortest-bridge/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `[[0,1],[1,0]]` | `1` | One corner water cell joins the islands. |
| `[[0,1,0],[0,0,0],[0,0,1]]` | `2` | The closest land cells need two intervening water cells. |

### Constraints

- `2 ≤ n ≤ 100`. The grid is n by n, its values are 0 or 1, and it has exactly two islands.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

After identifying one island, treat all of its cells as starting positions at distance zero. Entering each new water cell adds one flip.

### 2.2 Pattern Recognition

The closest point on the other component under unit moves is a multi-source shortest-path problem.

### 2.3 Optimal Strategy

Flood the first island, marking its land and storing its cells in a queue. Reset the read cursor and reuse that queue as the starting layer of BFS through water. Stop when a layer touches unmarked land.

### 2.4 Why This Approach?

One queue handles both operations. Marking cells when discovered prevents repeated visits and separate searches from each land cell.

## 3. Interview Explanation

I would first identify one entire island, because the shortest bridge can start at any of its cells. I find the first land cell and flood only through connected land, marking each of those cells and storing them in a queue. I then reset the queue's read index so the entire island becomes the zero-flip layer. For every layer I look at its neighbors. Unseen water goes into the next layer, while unmarked land belongs to the other island and lets me return the current number of flips. I mark water when enqueuing it, so converging paths do not create repeated work. Every move into water costs one, so the first second-island contact is optimal. Both the time and queue capacity are O(n²).

## 4. Step-by-Step Algorithm

1. Find the first land position and append it to a primitive queue with mark 2.
2. Read the queue to flood connected original land, marking and appending any newly discovered land.
3. Starting again at read index zero, process the queue by fixed layers, beginning at zero flips.
4. Return the current flip count on contact with unmarked land. Mark and enqueue each adjacent water cell for a later layer.

## 5. Optimal Java Solution

```java
class Solution {
    private static final int[] D = {-1, 0, 1, 0, -1};

    public int shortestBridge(int[][] grid) {
        int n = grid.length;
        int seed = 0;
        while (grid[seed / n][seed % n] == 0) {
            seed++;
        }
        int[] queue = new int[n * n];
        int tail = 1;
        queue[0] = seed;
        grid[seed / n][seed % n] = 2;
        for (int head = 0; head < tail; head++) {
            int row = queue[head] / n;
            int col = queue[head] % n;
            for (int d = 0; d < 4; d++) {
                int r = row + D[d];
                int c = col + D[d + 1];
                if (r >= 0 && r < n && c >= 0 && c < n && grid[r][c] == 1) {
                    grid[r][c] = 2;
                    queue[tail++] = r * n + c;
                }
            }
        }

        int head = 0;
        for (int flips = 0; head < tail; flips++) {
            int end = tail;
            while (head < end) {
                int cell = queue[head++];
                int row = cell / n;
                int col = cell % n;
                for (int d = 0; d < 4; d++) {
                    int r = row + D[d];
                    int c = col + D[d + 1];
                    if (r >= 0 && r < n && c >= 0 && c < n && grid[r][c] != 2) {
                        if (grid[r][c] == 1) {
                            return flips;
                        }
                        grid[r][c] = 2;
                        queue[tail++] = r * n + c;
                    }
                }
            }
        }
        throw new IllegalStateException("Two islands must be present");
    }
}
```

### Code Explanation

Cell ID `r*n+c` packs coordinates. A mark of 2 means the cell is already claimed. The queue covers at most all grid cells because the initial sources are not enqueued again.

## 6. Detailed Dry Run

### 6.1 Input

`grid=[[0,1,0],[0,0,0],[0,0,1]]`.

### 6.2 Initial State

The first island is [(0,1)] and BFS begins with flip count zero.

```mermaid
flowchart LR
    A["Island (0,1), 0 flips"] --> B["Water (0,2), 1 flip"]
    B --> C["Water (1,2), 2 flips"]
    C --> D["Second island (2,2) at the same count"]
```

### 6.3 Execution Trace

| Flips | Layer in queue order | Effect |
| --- | --- | --- |
| 0 | (0,1) | Mark water (0,2),(1,1),(0,0) |
| 1 | (0,2),(1,1),(0,0) | Mark (1,2),(2,1),(1,0) |
| 2 | Begins with (1,2) | Touch land at (2,2) |

### 6.4 Final State and Output

Return 2. One bridge uses (0,2) and (1,2).

## 7. Correctness Reasoning

The first traversal tags exactly the component reachable through original land. Thus every remaining 1 belongs to the second island. The second traversal starts all first-island cells with zero cost and visits water in increasing minimum flip count, since each transition into water costs one. First contact with the other island supplies a connecting path at that count, and every cheaper bridge would have been detected in an earlier layer.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Diagonal islands | `[[0,1],[1,0]]` | 1 | Require side adjacency. |
| Two flips | Dry-run grid | 2 | Check layer count. |
| One island inside a ring | `[[1,1,1,1,1],[1,0,0,0,1],[1,0,1,0,1],[1,0,0,0,1],[1,1,1,1,1]]` | 1 | An interior water cell suffices. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Shortest distance between two components starts from an entire component at once.

### 9.2 Problem-Solving Mental Model

Separate labeling the source set from finding its minimum distance to the destination set.

### 9.3 Key Insight to Remember

All cells of the first island have distance zero regardless of the initial flood seed.

### 9.4 Common Mistakes and Pitfalls

Count water cells, not the final move into land. Freeze the queue end at each layer.

### 9.5 Interviewer Expectations

Show why unmarked land is necessarily the other component and why the first contact is shortest.

### 9.6 Pattern Transfer

01 Matrix (542) also computes minimum distance to a set of starting cells.

### 9.7 Memory Hook

Mark one island, then grow all its shores together.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(n²).** Find the first island and inspect a constant number of neighbors per grid position in each of at most two traversals.

### 10.2 Space Complexity

**O(n²) auxiliary.** The shared queue has one slot per grid position. **O(1) output.** Return the minimum number of flipped water cells.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(n²) | Find the first island and inspect a constant number of neighbors per grid position in each of at most two traversals. |
| Auxiliary Space | O(n²) | The shared queue has one slot per grid position. |
| Output Space | O(1) | Return the minimum number of flipped water cells. |

## 11. Quick Revision Notes

- Pattern is component flood followed by multi-source BFS. The layer number counts flips already taken.
- Time O(n²). Auxiliary space O(n²).
- Mark one island, then grow all its shores together.

## 12. References

- [LeetCode 934 — Shortest Bridge](https://leetcode.com/problems/shortest-bridge/description/)
