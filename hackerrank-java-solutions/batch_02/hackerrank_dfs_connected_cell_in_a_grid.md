# Problem 38: DFS: Connected Cell in a Grid

## 1. Problem overview

| Attribute | Details |
|---|---|
| Problem number | 38 |
| Platform | HackerRank |
| Problem title | DFS: Connected Cell in a Grid |
| Difficulty | Hard |
| Category | Graphs |
| Primary pattern | Iterative flood fill |
| Secondary patterns | Eight-neighbor connected components |
| Data structures | Boolean grid copy and primitive stack |
| Programming language | Java |
| Java compatibility | Java 17 target. Execution checked on Java 8, 17 and 21. |
| Optimal time complexity | O(nm) |
| Auxiliary space complexity | O(nm) |
| Problem URL | [Official HackerRank challenge](https://www.hackerrank.com/challenges/ctci-connected-cell-in-a-grid/problem) |
| Verification status | Verified |

## 2. Problem statement

Land cells are 1 and water cells are 0. Cells belong to the same region if connected through horizontal, vertical, or diagonal steps across land. Return the size of the largest region.

## 3. Constraints

- Grid dimensions n and m are integers strictly between 0 and 10.
- Every cell is 0 or 1.

Each of the eight adjacent offsets has constant cost. A separate grid copy allows visits to be marked without changing the supplied lists.

## 4. Input and output format

### Input format

Read n and m on separate lines, then n rows of m space-separated cell values.

### Output format

Return the largest region size as int; return zero when all cells are water.

### Function signature


```java
public static int maxRegion(List<List<Integer>> grid)
```

The first official example is shown below.

### Sample input


```text
4
4
1 1 0 0
0 1 1 0
0 0 1 0
1 0 0 0
```

### Sample output


```text
5
```

### Sample explanation

The upper cluster contains five cells, while the bottom-left land cell is isolated.

## 5. Interview explanation

I treat each 1 as a vertex with up to eight land neighbors. I scan the board and, whenever I encounter unvisited land, traverse its entire component and count how many cells enter the traversal. The first start in a component reaches every other member, so subsequent starts skip cells already marked. I use a stack for iterative DFS and mark neighbors when pushing them so two parents cannot add the same cell. The outer scan lets me find disconnected components as well. Each cell and neighbor offset is checked a bounded number of times, so the method costs O(nm) time and O(nm) extra memory with no input mutation. Using eight offsets matters even when two land cells only touch at a corner. A four-direction traversal would split that component incorrectly.

## 6. Algorithmic intuition and pattern recognition

A grid with local connectivity is an implicit graph. Enumerate components by starting a flood fill at each newly seen land cell.

## 7. Approach 1 — Brute-force solution

### Intuition

Flood fill independently from each land cell.

### Algorithm

1. For each 1, clear visited state and count its full reachable region.
2. Take the largest repeated count.

### Pseudocode


```text
for each land cell:
    clear visited
    largest = max(largest, traverse from this cell)
```

### Complexity

- Time O((nm)²).
- Auxiliary space O(nm).

### Limitations

Large components are traversed repeatedly.

## 8. Approach 2 — Improved solution

Recursive DFS with shared visitation achieves linear cell work. The stated grid is small, but iterative DFS also works when the grid is much larger or a component is long and narrow.

## 9. Approach 3 — Optimal solution

### 9.1 Core insight

An unseen land cell starts exactly one new connected component.

### 9.2 Algorithm

1. Copy land status into a boolean matrix.
2. For each remaining land cell, mark it seen and seed the stack.
3. Pop cells, count them, and push all unseen land neighbors among eight offsets after marking them.
4. Update the best component size after each traversal.

### 9.3 Data structure selection

The copy doubles as remaining-land state. The stack stores IDs flattened as row × m + column.

### 9.4 Pseudocode


```text
for each cell:
    if land is unseen:
        push and mark it
        while stack nonempty:
            pop and add one to size
            push and mark each unseen land neighbor
        maximize largest
```

### 9.5 Algorithm visualization

The state transitions are shown in the dry-run table in section 12.

## 10. Optimal Java code solution

Replace the starter `Result` class with this class. Keep the supplied `Solution` driver. 


```java
import java.util.List;

class Result {
    public static int maxRegion(List<List<Integer>> grid) {
        int rows = grid.size();
        int columns = grid.get(0).size();
        boolean[][] remaining = new boolean[rows][columns];
        int row = 0;
        for (List<Integer> inputRow : grid) {
            int column = 0;
            for (int cell : inputRow) {
                remaining[row][column++] = cell == 1;
            }
            row++;
        }

        int[] stack = new int[rows * columns];
        int best = 0;
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < columns; c++) {
                if (!remaining[r][c]) {
                    continue;
                }
                remaining[r][c] = false;
                stack[0] = r * columns + c;
                int top = 1;
                int count = 0;
                while (top > 0) {
                    int cell = stack[--top];
                    count++;
                    int currentRow = cell / columns;
                    int currentColumn = cell % columns;
                    for (int dr = -1; dr <= 1; dr++) {
                        for (int dc = -1; dc <= 1; dc++) {
                            if (dr == 0 && dc == 0) {
                                continue;
                            }
                            int nr = currentRow + dr;
                            int nc = currentColumn + dc;
                            if (nr >= 0 && nr < rows && nc >= 0 && nc < columns
                                    && remaining[nr][nc]) {
                                remaining[nr][nc] = false;
                                stack[top++] = nr * columns + nc;
                            }
                        }
                    }
                }
                best = Math.max(best, count);
            }
        }
        return best;
    }
}
```

## 11. Code walkthrough

The row and column loops retain dimensions separately. Boundary checks precede every neighbor lookup. Clearing a boolean on push eliminates duplicate stack entries.

## 12. Detailed dry run

### Input


```text
3
3
1 0 1
0 1 0
1 0 1
```

### Initial state

All five diagonal-pattern land cells are initially present. Stack top appears on the right.

### Step-by-step execution

| Popped | Newly pushed | Stack | Count |
|---|---|---|---|
| (0,0) | (1,1) | [(1,1)] | 1 |
| (1,1) | (0,2),(2,0),(2,2) | [(0,2),(2,0),(2,2)] | 2 |
| (2,2) | none | [(0,2),(2,0)] | 3 |
| (2,0) | none | [(0,2)] | 4 |
| (0,2) | none | empty | 5 |

### Final output


```text
5
```

## 13. Proof of correctness

The traversal only pushes a land neighbor of an already reachable cell, so nothing outside the starting component is counted. Every cell inside the component has a land path from the start. Following that path inductively shows each member is pushed when an earlier member is processed, unless it was already pushed. Marking at push gives one count per cell. The outer scan starts each nonempty component once, and taking the largest count gives the answer.

## 14. Time and space complexity analysis

Let n be the number of rows and m the number of columns.

### Time complexity

The input copy and full board scan cost Θ(nm). Each reached land cell checks eight offsets, adding O(nm) work.

### Space complexity

The copy and reusable stack each have capacity O(nm), apart from the supplied grid.

### Approach comparison

| Approach | Time complexity | Auxiliary space | Advantages | Limitations |
|---|---|---|---|---|
| Baseline | O((nm)²) | O(nm) | Direct component-size model | Large components are traversed repeatedly. |
| Recommended | O(nm) | O(nm) | Each region traversed once | Keeps a separate visited representation |

## 15. Edge cases and boundary conditions

- One water cell gives zero and one land cell gives one.
- A diagonal connection counts.
- Separate islands each receive their own traversal.
- Rectangular grids can have different row and column limits.

## 16. Test cases and expected results

A slash in the input or output column separates lines. Every listed case was executed locally through the official HackerRank Java 8 starter driver. Additional examples were independently derived before execution.

| Test case | Input | Expected output | Purpose | Verification |
|---|---|---|---|---|
| TC01 | `4 / 4 / 1 1 0 0 / 0 1 1 0 / 0 0 1 0 / 1 0 0 0` | `5` | Official sample 1 | TESTED |
| TC02 | `1 / 1 / 0` | `0` | Single water cell | TESTED |
| TC03 | `1 / 1 / 1` | `1` | Single land cell | TESTED |
| TC04 | `2 / 4 / 1 0 0 1 / 0 1 0 1` | `2` | Rectangular with a separating column | TESTED |
| TC05 | `3 / 3 / 1 0 0 / 0 1 0 / 0 0 1` | `3` | Diagonal chain | TESTED |

## 17. Common mistakes and interview pitfalls

- Consider all eight offsets rather than four.
- Do not push an already-marked cell.
- Reset the region count for every new seed.

## 18. Interview follow-up questions and answers

- What if only horizontal and vertical moves count? Use four offsets.
- Can you reduce temporary memory when mutation is allowed? Clear land in the original matrix as it is discovered.
- How could updates be handled online? Land additions can be merged into adjacent components with DSU.

## 19. Key takeaways and revision notes

One unseen land cell per component triggers one flood fill. Time O(nm), auxiliary space O(nm).

## 20. References and validation status

- Specification **VERIFIED**. The canonical challenge page supplies the statement, constraints, samples, and Java 8 starter. [HackerRank challenge](https://www.hackerrank.com/challenges/ctci-connected-cell-in-a-grid/problem).
- Java **COMPILED**. JDK 17 built the Java solution and its execution driver with both `--release 8` and `--release 17`. The Java 8 build ran on JDK 8. The Java 17 build ran on JDK 17 and JDK 21.
- Official samples **TESTED**. 1 official sample input/output sets passed.
- Additional cases **TESTED**. 4 table cases and the dry run passed. 1 stress cases passed.
- Differential testing **DIFFERENTIAL_TESTED**. 100 generated stdin cases matched an independent reference using seed 1729. Reference method — Build explicit diagonal and orthogonal land edges and merge components.
- HackerRank submission **UNVERIFIED**. No submission was made.
