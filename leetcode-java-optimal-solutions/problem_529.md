# LeetCode 529 — Minesweeper

## 1. Problem Statement

Apply a click to a Minesweeper board and return the updated board. An unrevealed mine M becomes X. For an unrevealed empty cell E, if any of its eight neighbors contains a mine, reveal the number of adjacent mines. Otherwise reveal B and apply the same reveal rules to all adjacent unrevealed empty cells. Previously revealed blanks and digits remain as they are.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 529 |
| Difficulty | Medium |
| Primary Pattern | Breadth-First Search |
| Supporting Patterns | Grid traversal, flood fill |
| Data Structures | Board, primitive queue |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/minesweeper/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `["EM","EE"], click=[0,0]` | `["1M","EE"]` | An adjacent mine creates a digit and stops expansion. |
| `["M"], click=[0,0]` | `["X"]` | The game ends immediately. |

### Constraints

- The board is m × n with dimensions from 1 through 50. Input entries are M, E, B, or digits 1 through 8.
- The click has two valid coordinates and targets either M or E. Diagonal neighbors count.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

A clicked empty cell exposes its neighbors only when it has no adjacent mines. A breadth-first traversal can apply that local rule once per newly revealed cell.

### 2.2 Pattern Recognition

Grid propagation with a stopping test suggests flood fill. Counting mines and scheduling neighbors are separate because you must know whether the cell is a blank first.

### 2.3 Optimal Strategy

Handle a mine click directly. For an empty click, enqueue it and immediately change its E to B as a discovery mark. On removal, count adjacent M cells. Replace B by a digit when the count is positive and expand only if the count is zero.

### 2.4 Why This Approach?

Marking on enqueue prevents duplicate work without a separate visited grid. A provisional B cannot change another cell's mine count because only M contributes.

## 3. Interview Explanation

I first check whether the click reveals a mine. If it does, I change it to X and return. Otherwise I use a queue of empty cells that still need their reveal evaluated. When I enqueue a cell I change it to B immediately so another blank cannot enqueue it again. On removal I count all neighboring mines, including diagonals. If the count is positive, I turn the cell into the corresponding digit and do not expand from it. If there are no mines nearby, the B is final, and I enqueue its still-unrevealed empty neighbors. Changing empty markers does not affect any mine count. Each cell is scheduled at most once, which gives O(mn) worst-case time and queue storage.

## 4. Step-by-Step Algorithm

1. If the clicked cell is a mine, write X and return.
2. Otherwise mark it B and append its encoded coordinates to the queue.
3. Remove each pending cell and inspect all in-bounds neighbors for mines.
4. If its count is positive, write the digit. Otherwise mark and append each adjacent E.
5. Return the board when the queue is empty.

## 5. Optimal Java Solution

```java
class Solution {
    public char[][] updateBoard(char[][] board, int[] click) {
        int rows = board.length;
        int cols = board[0].length;
        int row = click[0];
        int col = click[1];
        if (board[row][col] == 'M') {
            board[row][col] = 'X';
            return board;
        }

        int[] queue = new int[rows * cols];
        int read = 0;
        int write = 0;
        board[row][col] = 'B';
        queue[write++] = row * cols + col;
        while (read < write) {
            int cell = queue[read++];
            row = cell / cols;
            col = cell % cols;
            int mines = 0;
            for (int r = Math.max(0, row - 1); r <= Math.min(rows - 1, row + 1); r++) {
                for (int c = Math.max(0, col - 1); c <= Math.min(cols - 1, col + 1); c++) {
                    if (board[r][c] == 'M') {
                        mines++;
                    }
                }
            }
            if (mines != 0) {
                board[row][col] = (char) ('0' + mines);
                continue;
            }
            for (int r = Math.max(0, row - 1); r <= Math.min(rows - 1, row + 1); r++) {
                for (int c = Math.max(0, col - 1); c <= Math.min(cols - 1, col + 1); c++) {
                    if (board[r][c] == 'E') {
                        board[r][c] = 'B';
                        queue[write++] = r * cols + c;
                    }
                }
            }
        }
        return board;
    }
}
```

### Code Explanation

A flat cell index encodes row and column using the row width. Provisional B is both a queue membership mark and the final zero-mine symbol.

## 6. Detailed Dry Run

### 6.1 Input

`board=["EEM","EEE"], click=[1,0]`.

### 6.2 Initial State

Mark (1,0) B and enqueue it. The underlying mine is at (0,2).

```mermaid
flowchart LR
    A["Click (1,0): blank"] --> B["Reveal (0,0) as blank"]
    A --> C["Reveal (0,1) as 1"]
    A --> D["Reveal (1,1) as 1"]
    C --> E["Digit stops expansion"]
    D --> E
```

### 6.3 Execution Trace

| Dequeued | Adjacent mines | Action | Pending queue |
| --- | --- | --- | --- |
| (1,0) | 0 | Keep B, enqueue (0,0),(0,1),(1,1) | [(0,0),(0,1),(1,1)] |
| (0,0) | 0 | Keep B, no new E neighbors | [(0,1),(1,1)] |
| (0,1) | 1 | Write 1 and stop this branch | [(1,1)] |
| (1,1) | 1 | Write 1 and stop this branch | [] |

### 6.4 Final State and Output

Return `["B1M","B1E"]`. Cell (1,2) was beyond the revealed digits and stays hidden.

## 7. Correctness Reasoning

The queue starts with the clicked empty cell, then receives only neighbors of cells proven to have no adjacent mines. This exactly matches allowed propagation. Every reachable E is discovered by following its reveal path, unless it was already marked. Every processed digit uses the preserved M positions and forbids further expansion from that cell, so both revealed values and stopping points are correct.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Mine | `["M"], [0,0]` | `["X"]` | Immediate stop. |
| Diagonal mine | `["EE","EM"], [0,0]` | `["1E","EM"]` | Diagonal counts. |
| Empty row | `["EEE"], [0,1]` | `["BBB"]` | Fill the full component. |
| Previously revealed digit | `["EEE","E1M"], [0,0]` | `["B1E","B1M"]` | Preserve prior revealed cells. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Read the adjacency definition carefully and distinguish revealed digits from flood-fill sources.

### 9.2 Problem-Solving Mental Model

Ask which state enables further expansion and when a discovered cell can safely be marked.

### 9.3 Key Insight to Remember

An empty neighbor can be scheduled once before you know whether its final value is blank or a digit.

### 9.4 Common Mistakes and Pitfalls

Count all eight neighbors, never expand through a digit, and mark at discovery instead of dequeue.

### 9.5 Interviewer Expectations

Explain why provisional B leaves mine counts unchanged and how the queue avoids duplicate positions.

### 9.6 Pattern Transfer

Flood Fill (733) also marks on discovery, with a different expansion predicate.

### 9.7 Memory Hook

Count mines first, then let only zeros spread.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(mn) worst case.** At most mn cells are enqueued, each inspecting at most eight neighbors. Allocating the primitive queue also takes O(mn). A mine click returns in O(1).

### 10.2 Space Complexity

**O(mn) auxiliary.** The queue has one slot per cell and the board stores visiting marks. **O(1) output.** The returned board is the updated input.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(mn) worst case | At most mn cells are enqueued, each inspecting at most eight neighbors. Allocating the primitive queue also takes O(mn). A mine click returns in O(1). |
| Auxiliary Space | O(mn) | The queue has one slot per cell and the board stores visiting marks. |
| Output Space | O(1) | The returned board is the updated input. |

## 11. Quick Revision Notes

- Pattern is BFS with eight-neighbor inspection.
- Mark scheduled E cells as B and overwrite with digits only if required.
- Mine clicks return immediately.
- Time O(mn) worst case. Auxiliary space O(mn).
- Count mines first, then let only zeros spread.

## 12. References

- [LeetCode 529 — Minesweeper](https://leetcode.com/problems/minesweeper/description/)
