# LeetCode 200 — Number of Islands

## 1. Problem Statement

Count islands in a rectangular grid of `'1'` land and `'0'` water. Land cells belong to the same island when there is a path of horizontal or vertical land steps. Diagonal contact does not join islands, and outside the grid is water. The solution replaces marked land with water while counting.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 200 |
| Difficulty | Medium |
| Primary Pattern | Depth-First Search |
| Supporting Patterns | Flood fill; connected components |
| Data Structures | Grid and primitive stack |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/number-of-islands/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `["110","010","001"]` | `2` | The bottom-right land connects to the upper island only diagonally. |
| `["0"]` | `0` | There is no land. |

### Constraints

- `m == grid.length` and every row has length `n`.
- `1 <= m,n <= 300`.
- All cells contain `'0'` or `'1'`. Deep connected shapes can exceed a comfortable Java call-stack depth.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

An island is a connected component. The first unvisited land cell found by the outer scan proves an additional component. Exploring and marking all land reachable from it prevents counting that island again.

### 2.2 Pattern Recognition

A count of regions under local adjacency is a graph reachability task. The grid supplies graph edges implicitly, so there is no need to allocate vertex or edge objects.

### 2.3 Optimal Strategy

Scan row-major and start a depth-first flood whenever an unmarked land cell remains. Mark nodes before adding them to a reusable explicit stack. Flatten each coordinate pair into one integer ID.

### 2.4 Why This Approach?

The iterative stack avoids recursive overflow. In-place marking needs no second visited matrix and ensures a cell reachable along several paths is pushed only once.

## 3. Interview Explanation

I can view each land cell as a vertex with edges to its four orthogonal land neighbors. Each island is then a connected component. I'll scan the matrix and start a search whenever I see land that hasn't been visited. On starting that search I increment the count, then visit all land reachable from the seed. I'm allowed to modify the matrix, so I mark land as water immediately when I push it, even before processing its neighbors. That prevents duplicate work when several neighbors reach the same cell. I use an iterative stack to avoid deep recursion. Each cell is scanned once and each land cell is expanded once, which is linear in the grid area.

## 4. Step-by-Step Algorithm

1. Read the dimensions, allocate the direction offsets and an integer stack large enough for all cells.
2. Scan cells row by row. Skip every cell whose current value is water.
3. For new land, count an island, mark the seed as water, and push its flattened ID.
4. Pop an ID, recover its row and column, and inspect the four neighbors. For each valid land neighbor, mark it before pushing.
5. When the stack empties, continue the outer scan. Return the number of searches started.

## 5. Optimal Java Solution

```java
class Solution {
    public int numIslands(char[][] grid) {
        int rows = grid.length;
        int columns = grid[0].length;
        int[] offsets = {-1, 0, 1, 0, -1};
        int[] stack = new int[rows * columns];
        int islands = 0;

        for (int row = 0; row < rows; row++) {
            for (int column = 0; column < columns; column++) {
                if (grid[row][column] != '1') {
                    continue;
                }

                islands++;
                int size = 0;
                grid[row][column] = '0';
                stack[size++] = row * columns + column;
                while (size > 0) {
                    int cell = stack[--size];
                    int currentRow = cell / columns;
                    int currentColumn = cell % columns;
                    for (int direction = 0; direction < 4; direction++) {
                        int nextRow = currentRow + offsets[direction];
                        int nextColumn = currentColumn + offsets[direction + 1];
                        if (nextRow >= 0 && nextRow < rows && nextColumn >= 0
                                && nextColumn < columns && grid[nextRow][nextColumn] == '1') {
                            grid[nextRow][nextColumn] = '0';
                            stack[size++] = nextRow * columns + nextColumn;
                        }
                    }
                }
            }
        }
        return islands;
    }
}
```

### Code Explanation

`row * columns + column` encodes a cell, and division and remainder recover its coordinates. The offset array yields up, right, down, and left in that order. The reused stack starts empty for each component.

## 6. Detailed Dry Run

### 6.1 Input

`grid = ["110","010","001"]`.

### 6.2 Initial State

Dimensions 3 by 3. Stack empty and island count zero. IDs 0, 1, 4, and 8 are land.

```mermaid
flowchart LR
    A["ID 0 at (0,0)"] --> B["ID 1 at (0,1)"]
    B --> C["ID 4 at (1,1)"]
    D["ID 8 at (2,2), separate seed"]
```

### 6.3 Execution Trace

| Phase | Cell | Discovered land neighbors | Stack after | Islands |
| --- | --- | --- | --- | --- |
| Scan | ID 0 at (0,0) | Mark seed 0 | `[0]` | 1 |
| DFS pop | ID 0 | Mark ID 1 | `[1]` | 1 |
| DFS pop | ID 1 | Mark ID 4 | `[4]` | 1 |
| DFS pop | ID 4 | None | `[]` | 1 |
| Scan | IDs 1 to 7 | All are water after the first search | `[]` | 1 |
| Scan | ID 8 at (2,2) | Mark seed 8 | `[8]` | 2 |
| DFS pop | ID 8 | None | `[]` | 2 |

### 6.4 Final State and Output

All original land has been marked and the count is 2.

## 7. Correctness Reasoning

A search begins at original land and discovers only orthogonally adjacent land, so it stays in the seed's component. If a reachable land cell remained after the search, the first unmarked cell along a land path from the seed would have been discovered while its predecessor was popped. Each cell is marked on push and never pushed again. The outer scan therefore counts every connected component once, at its first remaining land cell.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| One water cell | `["0"]` | `0` | No searches. |
| One land cell | `["1"]` | `1` | All neighbors are out of bounds. |
| Diagonal land | `["10","01"]` | `2` | Correct adjacency. |
| Cycle | `["11","11"]` | `1` | Multiple paths may reach one vertex. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Islands are maximal sets of mutually reachable land cells under a fixed movement rule.

### 9.2 Problem-Solving Mental Model

Decide what starts a component and how to mark every vertex it can reach before looking for the next start.

### 9.3 Key Insight to Remember

The outer scan counts seeds. The flood removes their entire components from later consideration.

### 9.4 Common Mistakes and Pitfalls

Marking on pop can push the same cell multiple times. Adding diagonals would combine separate islands. Document the grid mutation.

### 9.5 Interviewer Expectations

Define adjacency exactly and explain both the traversal boundary checks and the visited-state timing.

### 9.6 Pattern Transfer

A flood fill can count component sizes in addition to discovering them. For boundary-connected regions, use the same exploration from boundary seeds before scanning the remaining cells.

### 9.7 Memory Hook

Count the seed, then flood its whole island.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(mn) worst case.** Visit every cell in the outer scan. Each land cell can enter the stack once and inspect four neighbors.

### 10.2 Space Complexity

**O(mn) auxiliary.** The primitive stack is allocated for at most m times n cell IDs. The grid stores visited marks. **O(1) output.** Return a scalar island count.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(mn) worst case | Visit every cell in the outer scan. Each land cell can enter the stack once and inspect four neighbors. |
| Auxiliary Space | O(mn) | The primitive stack is allocated for at most m times n cell IDs. The grid stores visited marks. |
| Output Space | O(1) | Return a scalar island count. |

## 11. Quick Revision Notes

- Pattern and state — iterative DFS with an encoded cell stack.
- Invariant — marked land belongs to an already counted component.
- Boundary — only horizontal and vertical neighbors are adjacent.
- Pitfall — mark when pushing, before another neighbor can discover the cell.
- Time O(mn) worst case. Auxiliary space O(mn).
- Count the seed, then flood its whole island.

## 12. References

- [LeetCode 200 — Number of Islands](https://leetcode.com/problems/number-of-islands/description/)
