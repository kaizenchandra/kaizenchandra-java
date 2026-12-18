# Problem 27: Castle on the Grid

## 1. Problem overview

| Attribute | Details |
|---|---|
| Problem number | 27 |
| Platform | HackerRank |
| Problem title | Castle on the Grid |
| Difficulty | Medium |
| Category | Graphs |
| Primary pattern | BFS with one scan per segment |
| Secondary patterns | Implicit rook-move graph |
| Data structures | Grid, segment anchors, distance array and FIFO |
| Programming language | Java |
| Java compatibility | Java 17 target. Execution checked on Java 8, 17 and 21. |
| Optimal time complexity | O(n²) |
| Auxiliary space complexity | O(n²) |
| Problem URL | [Official HackerRank challenge](https://www.hackerrank.com/challenges/castle-on-the-grid/problem) |
| Verification status | Verified |

## 2. Problem statement

A move travels any positive distance in one straight horizontal or vertical direction until an obstacle or the board edge. Find the minimum moves from the supplied start cell to the goal.

## 3. Constraints

- 1 ≤ n ≤ 100 for the n × n board.
- All four coordinates are zero-based and below n.
- Open cells are periods and blocked cells are uppercase X.

Materializing all legal moves can connect each cell to O(n) others. Use wall-delimited segments to represent groups of cells that can reach each other in a single move.

## 4. Input and output format

### Input format

Read n grid rows followed by startX startY goalX goalY. The four coordinates are row and column indices in this order.

### Output format

Return the move count as int. A start equal to the goal has distance zero.

### Function signature


```java
public static int minimumMoves(List<String> grid, int startX, int startY, int goalX, int goalY)
```

The first official example is shown below.

### Sample input


```text
3
.X.
.X.
...
0 0 0 2
```

### Sample output


```text
3
```

### Sample explanation

Move down the first column to the bottom row, across to the last column, and up to the goal.

## 5. Interview explanation

This is shortest path on cells, but an edge is a whole straight move, not a step to a neighboring square. A normal BFS that scans in all four directions is correct, although many visited cells can scan the same hallway. I precompute the start of each open horizontal and vertical segment. The first BFS expansion of a cell in a segment has the smallest possible distance among its cells. It gives all segment members a candidate distance of one more, so later visits cannot improve that segment. I activate each segment only once and enqueue each cell only on first discovery. This keeps both time and space quadratic in the side length. Every open cell belongs to one row segment and one column segment, which bounds the total scanning work even on an empty board.

## 6. Algorithmic intuition and pattern recognition

Every open segment behaves like a clique of one-move connections. Expand a clique once at its best BFS layer rather than storing all individual edges.

## 7. Approach 1 — Brute-force solution

### Intuition

Run BFS while ray-scanning from each dequeued cell.

### Algorithm

1. Visit the start with distance zero.
2. Walk each of four directions until the board boundary or a wall, enqueuing unseen cells.
3. Continue until the goal is first discovered.

### Pseudocode


```text
queue start
while queue nonempty:
    for each straight ray from pop():
        until blocked: enqueue unvisited cells with distance + 1
```

### Complexity

- Time O(n³).
- Auxiliary space O(n²).

### Limitations

A long row or column can be rescanned for every member.

## 8. Approach 2 — Improved solution

A row set and a column set of still-unvisited cells can skip visited cells within precomputed wall boundaries. That yields O(n² log n) time and O(n²) space. A segment scan is simpler and linear in board cells once segment boundaries are indexed.

## 9. Approach 3 — Optimal solution

### 9.1 Core insight

When a segment is first activated by a BFS dequeue, later expansions from that segment have equal or greater depth.

### 9.2 Algorithm

1. Copy rows and precompute the first open column and row of each cell’s horizontal and vertical segments.
2. BFS from the start in increasing move count.
3. On dequeue, activate each of the two segments if it has not been scanned, visiting all open cells in that segment.
4. Return the goal’s distance when dequeued.

### 9.3 Data structure selection

Each anchor identifies one segment. Two boolean grids track activation by anchor, and the primitive queue holds flattened row × n + column IDs.

### 9.4 Pseudocode


```text
compute horizontal and vertical segment starts
queue start at distance 0
for each dequeued cell:
    if goal: return distance
    for each of its two segments, if fresh:
        mark segment used
        enqueue unseen members at distance + 1
return -1
```

### 9.5 Algorithm visualization


```mermaid
flowchart TD
    A["Dequeue cell at distance d"] --> B["Read row and column segment anchors"]
    B --> C{"Segment already scanned?"}
    C -->|Yes| D["Skip this segment"]
    C -->|No| E["Mark segment and scan all its open cells"]
    E --> F["Enqueue newly reached cells at d + 1"]
    F --> G["Repeat for the other segment"]
    D --> G
```


## 10. Optimal Java code solution

Replace the starter `Result` class with this class. Keep the supplied `Solution` driver. 


```java
import java.util.Arrays;
import java.util.List;

class Result {
    public static int minimumMoves(List<String> grid, int startX, int startY, int goalX, int goalY) {
        int n = grid.size();
        char[][] board = new char[n][];
        int rowIndex = 0;
        for (String row : grid) {
            board[rowIndex++] = row.toCharArray();
        }
        int[][] left = new int[n][n];
        int[][] top = new int[n][n];
        int[][] distance = new int[n][n];
        for (int row = 0; row < n; row++) {
            Arrays.fill(distance[row], -1);
            for (int column = 0; column < n; column++) {
                if (board[row][column] == '.') {
                    left[row][column] = column == 0 || board[row][column - 1] == 'X'
                            ? column : left[row][column - 1];
                    top[row][column] = row == 0 || board[row - 1][column] == 'X'
                            ? row : top[row - 1][column];
                }
            }
        }

        boolean[][] rowUsed = new boolean[n][n];
        boolean[][] columnUsed = new boolean[n][n];
        int[] queue = new int[n * n];
        int read = 0;
        int write = 0;
        queue[write++] = startX * n + startY;
        distance[startX][startY] = 0;
        while (read < write) {
            int cell = queue[read++];
            int row = cell / n;
            int column = cell % n;
            if (row == goalX && column == goalY) {
                return distance[row][column];
            }
            int nextDistance = distance[row][column] + 1;
            int firstColumn = left[row][column];
            if (!rowUsed[row][firstColumn]) {
                rowUsed[row][firstColumn] = true;
                for (int c = firstColumn; c < n && board[row][c] == '.'; c++) {
                    if (distance[row][c] == -1) {
                        distance[row][c] = nextDistance;
                        queue[write++] = row * n + c;
                    }
                }
            }
            int firstRow = top[row][column];
            if (!columnUsed[firstRow][column]) {
                columnUsed[firstRow][column] = true;
                for (int r = firstRow; r < n && board[r][column] == '.'; r++) {
                    if (distance[r][column] == -1) {
                        distance[r][column] = nextDistance;
                        queue[write++] = r * n + column;
                    }
                }
            }
        }
        return -1;
    }
}
```

## 11. Code walkthrough

The first pass starts a new segment after each wall. During BFS visited cells remain traversable, so scanning a segment never stops at a visited square. Each successful discovery writes the distance before enqueuing.

## 12. Detailed dry run

### Input


```text
3
.X.
.X.
...
0 0 0 2
```

### Initial state

Queue starts with (0,0) at distance zero.

### Step-by-step execution

| Dequeued | New segment reach | Queue after expansion |
|---|---|---|
| (0,0) | First column adds (1,0),(2,0) at 1 | [(1,0),(2,0)] |
| (1,0) | No fresh neighbor | [(2,0)] |
| (2,0) | Bottom row adds (2,1),(2,2) at 2 | [(2,1),(2,2)] |
| (2,1) | No fresh neighbor | [(2,2)] |
| (2,2) | Last column adds (0,2),(1,2) at 3 | [(0,2),(1,2)] |
| (0,2) | Goal dequeued | answer 3 |

### Final output


```text
3
```

## 13. Proof of correctness

In the legal move graph each cell is adjacent to all other cells in its two wall-delimited segments. The first time BFS dequeues a member of a segment, all earlier layers have been expanded. Giving all unseen members distance current + 1 therefore performs the same relaxations as standard BFS. Later dequeues from that segment have distances at least as large and cannot improve any member’s distance. Omitting those scans preserves every shortest distance. The FIFO queue consequently dequeues the goal with the minimum move count.

## 14. Time and space complexity analysis

Let n be the board side length.

### Time complexity

Preprocessing visits every cell. Every open cell occurs in at most one scanned horizontal segment and one scanned vertical segment. Every open cell is enqueued at most once.

### Space complexity

The grids and queue occupy O(n²) storage. The copied board is separate from the supplied immutable row strings.

### Approach comparison

| Approach | Time complexity | Auxiliary space | Advantages | Limitations |
|---|---|---|---|---|
| Baseline | O(n³) | O(n²) | Simple implicit BFS | A long row or column can be rescanned for every member. |
| Recommended | O(n²) | O(n²) | Avoids rescanning open corridors | Precomputes both segment anchors |

## 15. Edge cases and boundary conditions

- A one-cell board gives zero when start equals goal.
- An open row or column can be crossed in one move.
- A wall separates segments even when cells align.
- The fallback returns −1 if no route exists.

## 16. Test cases and expected results

A slash in the input or output column separates lines. Every listed case was executed locally through the official HackerRank Java 8 starter driver. Additional examples were independently derived before execution.

| Test case | Input | Expected output | Purpose | Verification |
|---|---|---|---|---|
| TC01 | `3 / .X. / .X. / ... / 0 0 0 2` | `3` | Official sample 1 | TESTED |
| TC02 | `1 / . / 0 0 0 0` | `0` | Singleton | TESTED |
| TC03 | `3 / ... / ... / ... / 1 0 1 2` | `1` | One straight move | TESTED |
| TC04 | `2 / .. / .. / 0 0 1 1` | `2` | Open diagonal | TESTED |
| TC05 | `3 / ... / .X. / ... / 1 0 1 2` | `3` | Same row separated by wall | TESTED |

## 17. Common mistakes and interview pitfalls

- Charging one per cell instead of per move yields the wrong graph.
- Mark visited on enqueue to avoid duplicate queue entries.
- Visited squares must not act as walls.

## 18. Interview follow-up questions and answers

- Can you return a route? Record the dequeue cell as parent on each discovery.
- What about rectangular boards? Maintain separate row and column dimensions and use the column count for flattening.
- How does the simple ray BFS compare? It uses less metadata, with O(n³) worst-case scanning.

## 19. Key takeaways and revision notes

A straight-line corridor is a clique of unit-cost moves. Activate it only once. Time O(n²), auxiliary space O(n²).

## 20. References and validation status

- Specification **VERIFIED**. The official statement defines the minimum-move result for a reachable goal and gives no separate unreachable-output convention. The method returns −1 if its BFS exhausts the reachable cells. [HackerRank challenge](https://www.hackerrank.com/challenges/castle-on-the-grid/problem).
- Java **COMPILED**. JDK 17 built the Java solution and its execution driver with both `--release 8` and `--release 17`. The Java 8 build ran on JDK 8. The Java 17 build ran on JDK 17 and JDK 21.
- Official samples **TESTED**. 1 official sample input/output sets passed.
- Additional cases **TESTED**. 4 table cases and the dry run passed. 1 stress cases passed.
- Differential testing **DIFFERENTIAL_TESTED**. 100 generated stdin cases matched an independent reference using seed 1729. Reference method — Ordinary BFS over all four rays without segment caching.
- HackerRank submission **UNVERIFIED**. No submission was made.
