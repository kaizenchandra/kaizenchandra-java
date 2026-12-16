# LeetCode 130 — Surrounded Regions

## 1. Problem Statement

Given an m × n board of `X` and `O`, connect `O` cells through shared sides. Capture every region whose cells all lie away from the border by replacing its `O` cells with `X`. Preserve each region that reaches an edge. Modify the board in place and return no value.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 130 |
| Difficulty | Medium |
| Primary Pattern | Multi-source BFS |
| Supporting Patterns | Matrix traversal, in-place marking |
| Data Structures | Board, primitive array queue |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/surrounded-regions/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `["XXXX","XOOX","XXOX","XOXX"]` | `["XXXX","XXXX","XXXX","XOXX"]` | Only the bottom-row island touches the border. |
| `["OO"]` | `["OO"]` | Every cell in the row touches an edge. |

### Constraints

- `m == board.length`, `n == board[i].length`, and `1 ≤ m,n ≤ 200`.
- Each cell is `'X'` or `'O'`. The restricted alphabet permits a temporary marker.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

An entire region survives if any cell can reach an edge through O cells. A search starting at the edges identifies survivors directly, leaving the captured cells easy to recognize in the final sweep.

### 2.2 Pattern Recognition

“Surrounded” is a component property. Test whether a region can escape instead of trying to establish a local enclosure for each cell. A rectangle supplies a natural set of simultaneous sources.

### 2.3 Optimal Strategy

Find all edge O cells, mark them E, and put their flat indices in a queue. Expand through four-connected O cells with the same marking rule. Then turn remaining O cells into X and change E back to O.

### 2.4 Why This Approach?

Every potential survivor is discovered once. Marking before enqueue prevents duplication when multiple paths enter the same cell. The primitive queue avoids allocating coordinates as Java objects.

## 3. Interview Explanation

I would look for the cells that should survive. If an O connects to a border O through up, down, left, or right moves, then its region cannot be captured. I enqueue every border O and change it to E immediately. Each time I take a cell out, I inspect its neighbors and mark and enqueue any unmarked O. Marking on discovery prevents two neighbors from adding the same cell. After the search, every E was reached by a real path from the border, and the search has followed every such path. In the last pass I restore E to O and flip the other O cells to X. On an m by n board, the passes and the search take O(mn) time. The integer queue holds at most mn positions and the board itself becomes the output.

## 4. Step-by-Step Algorithm

1. Allocate an array queue and scan the board for edge O cells. Mark and enqueue each as its row-major index.
2. While the read index is behind the write index, dequeue, recover the row and column, and check four sides.
3. For each in-bounds O neighbor, mark it E and append its index.
4. Sweep all cells to restore E to O and replace remaining O with X.

## 5. Optimal Java Solution

```java
class Solution {
    public void solve(char[][] board) {
        int rows = board.length;
        int columns = board[0].length;
        int[] queue = new int[rows * columns];
        int read = 0;
        int write = 0;
        for (int row = 0; row < rows; row++) {
            for (int column = 0; column < columns; column++) {
                if ((row == 0 || row == rows - 1 || column == 0 || column == columns - 1)
                        && board[row][column] == 'O') {
                    board[row][column] = 'E';
                    queue[write++] = row * columns + column;
                }
            }
        }

        int[] direction = {-1, 0, 1, 0, -1};
        while (read < write) {
            int cell = queue[read++];
            int row = cell / columns;
            int column = cell % columns;
            for (int step = 0; step < 4; step++) {
                int nextRow = row + direction[step];
                int nextColumn = column + direction[step + 1];
                if (nextRow >= 0 && nextRow < rows && nextColumn >= 0 && nextColumn < columns
                        && board[nextRow][nextColumn] == 'O') {
                    board[nextRow][nextColumn] = 'E';
                    queue[write++] = nextRow * columns + nextColumn;
                }
            }
        }

        for (char[] row : board) {
            for (int column = 0; column < columns; column++) {
                if (row[column] == 'E') {
                    row[column] = 'O';
                } else if (row[column] == 'O') {
                    row[column] = 'X';
                }
            }
        }
    }
}
```

### Code Explanation

The queue uses monotonically advancing indices. A cell can enter only while it holds O, so capacity is sufficient even though departed slots are never reused. Dividing an encoded ID by the column count retrieves the row and taking the remainder retrieves the column.

## 6. Detailed Dry Run

### 6.1 Input

`["OOXXX","XOXXX","XXOXX","XXXOX"]` with zero-based coordinates.

### 6.2 Initial State

The boundary scan marks (0,0), (0,1), and (3,3), producing queue IDs `[0,1,18]`. The head is 0.

```mermaid
flowchart TD
    A["Enqueue border cells (0,0), (0,1), (3,3)"] --> B["BFS from (0,1) reaches (1,1)"]
    B --> C["Restore the four marked cells"]
    B --> D["Capture unmarked (2,2)"]
```

### 6.3 Execution Trace

| Action | Cell | Newly marked | Queue after action |
| --- | --- | --- | --- |
| Dequeue 0 | (0,0) | None | [1,18] |
| Dequeue 1 | (0,1) | (1,1), ID 6 | [18,6] |
| Dequeue 18 | (3,3) | None | [6] |
| Dequeue 6 | (1,1) | None | [] |
| Sweep | All cells | Restore four E cells, flip (2,2) | [] |

### 6.4 Final State and Output

`["OOXXX","XOXXX","XXXXX","XXXOX"]`. The lone interior region touches surviving cells only diagonally.

## 7. Correctness Reasoning

Every E cell is safe because it is either on the border or was reached from a safe neighbor across a shared side. Conversely, take a path from any border O to an O cell. Induction along the path shows every cell on it gets marked when its predecessor is processed, unless it has already been marked. Therefore the last sweep flips exactly the captured regions.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Single row | `["OO"]` | `["OO"]` | All cells are edge cells. |
| Closed pocket | `["XXX","XOX","XXX"]` | `["XXX","XXX","XXX"]` | No BFS source exists. |
| Diagonal contact | `["OXX","XOX","XXX"]` | `["OXX","XXX","XXX"]` | Diagonal contact provides no escape. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

A border is a fixed source set and the operation depends on undirected reachability.

### 9.2 Problem-Solving Mental Model

Ask which cells you can certify immediately. Then apply the same certificate to every adjacent O reached from them.

### 9.3 Key Insight to Remember

An edge path protects an O. One flood from the border finds every protected region.

### 9.4 Common Mistakes and Pitfalls

Use four directions, mark before enqueue, and finish the search before flipping any interior O. Every cell is on a boundary when either dimension is one.

### 9.5 Interviewer Expectations

Explain why the marked set is exactly the survivor set and why the special marker cannot be mistaken for original input.

### 9.6 Pattern Transfer

For Number of Islands (200), change the source selection to start at every as-yet-unvisited land component and count those starts.

### 9.7 Memory Hook

Mark the escape routes from the border, then fill the pockets.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(mn).** Each of the m × n cells is scanned a constant number of times and queued at most once. Each removal checks four neighbors.

### 10.2 Space Complexity

**O(mn) auxiliary.** The queue has capacity for one index per cell. All other state is constant. **O(1) output.** The result is written into the supplied board.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(mn) | Each of the m × n cells is scanned a constant number of times and queued at most once. Each removal checks four neighbors. |
| Auxiliary Space | O(mn) | The queue has capacity for one index per cell. All other state is constant. |
| Output Space | O(1) | The result is written into the supplied board. |

## 11. Quick Revision Notes

- Pattern: multi-source BFS from border cells.
- State: E is certified connected to a border O.
- Watch diagonal and one-row cases.
- Bounds: O(mn) time and O(mn) queue space.
- Hook: mark escape routes before capturing pockets.
- Time O(mn). Auxiliary space O(mn).
- Mark the escape routes from the border, then fill the pockets.

## 12. References

- [LeetCode 130 — Surrounded Regions](https://leetcode.com/problems/surrounded-regions/description/)
