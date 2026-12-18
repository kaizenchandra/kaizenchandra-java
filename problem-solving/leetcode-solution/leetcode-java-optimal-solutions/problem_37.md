# LeetCode 37 — Sudoku Solver

## 1. Problem Statement

Fill the empty positions, denoted with a period, of a 9 × 9 Sudoku board. Every digit from 1 to 9 must appear exactly once in each row, column, and 3 × 3 box. Preserve the givens and write the unique solution into the supplied board.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 37 |
| Difficulty | Hard |
| Primary Pattern | Backtracking |
| Supporting Patterns | Bitmasking, constraint propagation by candidates |
| Data Structures | Row, column and box masks, blank index array, recursion |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/sudoku-solver/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `["53.678912","672195348","198342567","859761423","426853791","713924856","961537284","287419635","345286179"]` | `["534678912","672195348","198342567","859761423","426853791","713924856","961537284","287419635","345286179"]` | Row zero is missing only 4. |
| `["534678912","672195348","198342567","859761423","426853791","713924856","961537284","287419635","345286179"]` | Unchanged | There are no empty positions. |

### Constraints

- The input has exactly 9 rows of length 9. Entries are digits 1 through 9 or periods.
- There is exactly one valid completion.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

Rows, columns, and boxes rule out digits independently. Three masks give the choices for a cell, and trying the cell with the fewest legal digits exposes contradictions early.

### 2.2 Pattern Recognition

This is a constraint-satisfaction puzzle with reversible choices. A fixed domain of nine symbols makes candidate intersection a constant-time bitmask operation.

### 2.3 Optimal Strategy

Populate masks and blank positions from the board. At each search step select the remaining blank with minimum legal choices, move it to the active slot, and try its allowed bits. Restore masks, board entry, and blank ordering when the branch fails.

### 2.4 Why This Approach?

The search has exponential worst-case behavior in the number of blanks, but checking availability incrementally and branching on tight constraints prevent repeated scans of full rows and boxes per trial digit.

## 3. Interview Explanation

I would keep one nine-bit mask for each row, column, and box. Each mask records digits already used, so I can find the allowed digits for an empty cell by combining those three masks and taking the complement within nine bits. At each step I look for the remaining cell with the fewest choices. If a cell has none, this branch cannot finish. Otherwise I try each candidate, write the digit and update all three masks, then recurse. On failure I undo those writes before trying the next digit. Swapping the chosen blank into the current slot keeps the unfilled search region easy to track. Reaching the end means all entries respect the constraints, so we retain that board. The worst case is exponential in the holes, with stack depth at most that count.

## 4. Step-by-Step Algorithm

1. Scan the givens to initialize row, column and box usage and collect all blank positions.
2. At each depth find a remaining blank with the fewest candidate bits. Fail for a discovered zero-candidate position and stop the scan early on one candidate.
3. Swap that blank into the current depth slot and iterate through its candidate bits from low to high.
4. Write a candidate into the board and add it to the three masks. Recurse at the next depth.
5. If recursion fails, clear all three mask bits and restore the period. After all candidates fail, restore the blank ordering and report failure.
6. If no blanks remain, report success and retain the board.

## 5. Optimal Java Solution

```java
class Solution {
    private static final int ALL = (1 << 9) - 1;

    public void solveSudoku(char[][] board) {
        int[] rows = new int[9];
        int[] columns = new int[9];
        int[] boxes = new int[9];
        int[] blanks = new int[81];
        int size = 0;
        for (int r = 0; r < 9; r++) {
            for (int c = 0; c < 9; c++) {
                char cell = board[r][c];
                if (cell == '.') {
                    blanks[size++] = 9 * r + c;
                } else {
                    int bit = 1 << (cell - '1');
                    rows[r] |= bit;
                    columns[c] |= bit;
                    boxes[box(r,c)] |= bit;
                }
            }
        }
        fill(board, rows, columns, boxes, blanks, 0, size);
    }

    private boolean fill(char[][] board, int[] rows, int[] columns, int[] boxes,
                         int[] blanks, int depth, int size) {
        if (depth == size) {
            return true;
        }
        int chosen = depth;
        int options = 0;
        int fewest = 10;
        for (int i = depth; i < size; i++) {
            int r = blanks[i] / 9;
            int c = blanks[i] % 9;
            int available = ALL & ~(rows[r] | columns[c] | boxes[box(r,c)]);
            int count = Integer.bitCount(available);
            if (count == 0) {
                return false;
            }
            if (count < fewest) {
                fewest = count;
                chosen = i;
                options = available;
                if (count == 1) {
                    break;
                }
            }
        }

        int cell = blanks[chosen];
        blanks[chosen] = blanks[depth];
        blanks[depth] = cell;
        int r = cell / 9;
        int c = cell % 9;
        int box = box(r,c);
        while (options != 0) {
            int bit = options & -options;
            options ^= bit;
            board[r][c] = (char) ('1' + Integer.numberOfTrailingZeros(bit));
            rows[r] |= bit;
            columns[c] |= bit;
            boxes[box] |= bit;
            if (fill(board, rows, columns, boxes, blanks, depth + 1, size)) {
                return true;
            }
            rows[r] ^= bit;
            columns[c] ^= bit;
            boxes[box] ^= bit;
            board[r][c] = '.';
        }
        blanks[depth] = blanks[chosen];
        blanks[chosen] = cell;
        return false;
    }

    private int box(int row, int column) {
        return 3 * (row / 3) + column / 3;
    }
}
```

### Code Explanation

A cell index is row×9+column and a box index is `3*(row/3)+column/3`. The least-significant set bit selects one candidate. The masks are local to a public call, and XOR is valid for removing a bit set by this frame.

## 6. Detailed Dry Run

### 6.1 Input

`[".3.678912","672195348","198342567","859761423",".268.3791","713924856","961537284","287419635","34528617."]`.

### 6.2 Initial State

Remaining positions in row-major order are (0,0), (0,2), (4,0), (4,4), (8,8). Given digits populate all masks.

```mermaid
flowchart TD
    A["(0,0) allows 4 or 5"] --> B["Choose (0,2) with only 4"]
    B --> C["(0,0) now allows only 5"]
    C --> D["Place 4, 5, 9 in the final three blanks"]
    D --> E["Board complete"]
```

### 6.3 Execution Trace

| Depth | First position inspected | Selected position | Allowed digits | Placement |
| --- | --- | --- | --- | --- |
| 0 | (0,0) has {4,5} | (0,2) | {4} | 4 |
| 1 | (0,0) now has {5} | (0,0) | {5} | 5 |
| 2 | (4,0) | (4,0) | {4} | 4 |
| 3 | (4,4) | (4,4) | {5} | 5 |
| 4 | (8,8) | (8,8) | {9} | 9 |
| 5 | None | None | All blanks filled | Success |

### 6.4 Final State and Output

The board becomes `["534678912","672195348","198342567","859761423","426853791","713924856","961537284","287419635","345286179"]`.

## 7. Correctness Reasoning

Masks describe exactly the assigned digits at entry. Every tried bit is absent from all three applicable masks and therefore maintains Sudoku uniqueness conditions. On failure the modifications are reversed, so the next candidate inherits the original partial state. A completion must choose one of the allowed digits for the selected blank, so trying each proves completeness; a zero-candidate blank rules out the branch. Filling all cells with no repeated row, column, or box digit yields a full solution.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Completed puzzle | Second example input | Unchanged | No choices required. |
| Single hole | First example input | Digit 4 in (0,2) | Local constraints force one assignment. |
| Multiple holes | Dry run input | Dry run completed board | Tightest-cell selection can reorder work. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Fixed symbol set, overlapping row/column/box constraints, and reversible candidate assignments.

### 9.2 Problem-Solving Mental Model

Maintain used digits by constraint. Branch where the current partial solution gives the fewest options.

### 9.3 Key Insight to Remember

The complement of three masks yields all valid local choices for one blank.

### 9.4 Common Mistakes and Pitfalls

Restore masks and board state together. Clip complemented bits to nine positions. Keep original givens out of the blank list.

### 9.5 Interviewer Expectations

Explain legality tests, search completeness, restoration, and why the heuristic gives no polynomial guarantee.

### 9.6 Pattern Transfer

N-Queens (51) similarly encodes occupied constraints and rolls them back during placement search.

### 9.7 Memory Hook

Try the tightest blank and undo every failed placement.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(81 + e·9^e).** With e initial holes, each level tries at most 9 digits, and a call scans at most e remaining positions to choose the next hole. This is a conservative worst case; mask filtering and choice order reduce explored states.

### 10.2 Space Complexity

**O(e+1) auxiliary.** O(e) frames and fixed-size masks and cell positions for the 9 × 9 board. **O(1) output.** The supplied board is filled in place.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(81 + e·9^e) | With e initial holes, each level tries at most 9 digits, and a call scans at most e remaining positions to choose the next hole. This is a conservative worst case; mask filtering and choice order reduce explored states. |
| Auxiliary Space | O(e+1) | O(e) frames and fixed-size masks and cell positions for the 9 × 9 board. |
| Output Space | O(1) | The supplied board is filled in place. |

## 11. Quick Revision Notes

- Pattern: MRV backtracking with nine-bit masks.
- State: digits used by row, column, and box.
- Restore board, masks, and position order on failure.
- Worst-case exponential in blanks; O(e+1) extra space.
- Hook: choose the smallest candidate set.
- Time O(81 + e·9^e). Auxiliary space O(e+1).
- Try the tightest blank and undo every failed placement.

## 12. References

- [LeetCode 37 — Sudoku Solver](https://leetcode.com/problems/sudoku-solver/description/)
