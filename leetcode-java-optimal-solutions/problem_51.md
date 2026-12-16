# LeetCode 51 — N-Queens

## 1. Problem Statement

Return every distinct arrangement of n queens on an n by n board in which no two queens share a row, column, or diagonal. Each board is represented as n strings of length n, using `Q` for a queen and `.` for empty space. The board list can be returned in any order.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 51 |
| Difficulty | Hard |
| Primary Pattern | Backtracking |
| Supporting Patterns | Bitmasking; constraint propagation |
| Data Structures | Column placement array, masks, and result boards |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/n-queens/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `n = 4` | Queen columns `[1,3,0,2]` and `[2,0,3,1]` rendered as two boards | They are the two legal four-queen placements. |
| `n = 1` | `[["Q"]]` | One queen fits without conflicts. |

### Constraints

- `1 <= n <= 9`. State and board mask fit in a Java int.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

Place one queen per row. Earlier queens forbid occupied columns and diagonals, which can be projected onto the next row with shifts.

### 2.2 Pattern Recognition

“All arrangements” implies enumeration, while the one-queen-per-row constraint fixes traversal depth. Because n is small, bitmasks represent the available columns compactly.

### 2.3 Optimal Strategy

At a row, compute available positions from the union of column and diagonal block masks. Select the lowest available bit repeatedly and recurse. Record chosen columns along the path and materialize strings only when all rows are complete.

### 2.4 Why This Approach?

The search visits only conflict-free partial placements and iterates their legal choices directly. Passing masks by value provides implicit backtracking, and board strings are built only for valid results.

## 3. Interview Explanation

I'll place one queen per row. At each row, the information I need from earlier rows is which columns they occupy and which diagonal attacks reach this row. I represent those sets with three bitmasks. Taking their union tells me which columns are blocked. I then iterate the available bits, record one selected column, and recurse to the next row. Column attacks stay in the same slots, and the two diagonal directions shift one slot in opposite directions. Because the masks are arguments, another branch naturally starts with the old state. When I've placed a queen in every row, I turn the recorded columns into the required strings. The number of partial placements bounds the search, and producing boards adds the unavoidable output cost.

## 4. Step-by-Step Algorithm

1. Set the n low bits as the legal board range. Allocate one position slot per row and start recursion with no blocks.
2. At row n, materialize and append one board.
3. Otherwise form the mask of columns outside all three attack masks within the board.
4. While choices remain, extract and remove the lowest set bit, then save its column in the current row's position slot.
5. Recurse with the chosen bit added to the column mask and both diagonal masks shifted in their respective directions.

## 5. Optimal Java Solution

```java
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

class Solution {
    public List<List<String>> solveNQueens(int n) {
        List<List<String>> boards = new ArrayList<>();
        place(0, (1 << n) - 1, 0, 0, 0, new int[n], boards);
        return boards;
    }

    private void place(int row, int boardMask, int columns, int higher, int lower,
                       int[] chosen, List<List<String>> boards) {
        if (row == chosen.length) {
            List<String> board = new ArrayList<>(chosen.length);
            char[] line = new char[chosen.length];
            Arrays.fill(line, '.');
            for (int column : chosen) {
                line[column] = 'Q';
                board.add(new String(line));
                line[column] = '.';
            }
            boards.add(board);
            return;
        }

        int available = boardMask & ~(columns | higher | lower);
        while (available != 0) {
            int bit = available & -available;
            available ^= bit;
            chosen[row] = Integer.numberOfTrailingZeros(bit);
            place(row + 1, boardMask, columns | bit, (higher | bit) << 1,
                  (lower | bit) >>> 1, chosen, boards);
        }
    }
}
```

### Code Explanation

`available & -available` isolates the lowest choice, and the trailing-zero count gives its column. Shifting diagonals with the selected bit included accounts for attacks from both earlier queens and this one. The board mask discards outside bits.

## 6. Detailed Dry Run

### 6.1 Input

`n = 4`.

### 6.2 Initial State

Board mask `1111`, all attack masks zero, current row 0. The first row has choices 0, 1, 2, and 3.

```mermaid
flowchart TD
    R["Empty board"] --> A["Column 0, no solutions"]
    R --> B["Column 1"]
    R --> C["Column 2"]
    R --> D["Column 3, no solutions"]
    B --> E["1, 3, 0, 2"]
    C --> F["2, 0, 3, 1"]
```

### 6.3 Execution Trace

| First-row column | Valid prefixes visited in order under that choice | Outcome |
| --- | --- | --- |
| 0 | `[0] → [0,2]`, backtrack, `[0,3] → [0,3,1]` | Both paths run out of legal next positions. |
| 1 | `[1] → [1,3] → [1,3,0] → [1,3,0,2]` | Emit first board. |
| 2 | `[2] → [2,0] → [2,0,3] → [2,0,3,1]` | Emit second board. |
| 3 | `[3] → [3,0] → [3,0,2]`, backtrack, `[3,1]` | Both paths run out of legal next positions. |

### 6.4 Final State and Output

The boards are `[".Q..","...Q","Q...","..Q."]` and `["..Q.","Q...","...Q",".Q.."]`.

## 7. Correctness Reasoning

At each call the three masks represent exactly the occupied columns and the diagonal attacks on the current row. The empty masks are correct for row zero. Testing the available mask permits exactly the safe choices, and adding the chosen position with the diagonal shifts projects all attacks correctly onto the next row. Thus every emitted placement is conflict-free. Every valid board has one choice per row permitted by the masks, so its unique path is enumerated exactly once.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Single queen | `1` | `[["Q"]]` | Smallest board. |
| No placement | `2` or `3` | `[]` | Search exhausts all legal prefixes. |
| Two placements | `4` | Two distinct boards | Checks both diagonal directions. |
| Maximum n | `9` | 352 distinct boards | Validates complete enumeration. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Each row must receive exactly one queen, and earlier rows contribute local forbidden columns.

### 9.2 Problem-Solving Mental Model

Ask which attacks reach the next row. Carry those projections instead of rescanning earlier placements.

### 9.3 Key Insight to Remember

A diagonal attack shifts one column each time the row increases.

### 9.4 Common Mistakes and Pitfalls

Forgetting to mask off bits outside the board invents illegal columns. Materializing a board before the base case captures a partial placement.

### 9.5 Interviewer Expectations

Explain the diagonal shift directions, why conflicts are pruned safely, and separate search cost from output costs.

### 9.6 Pattern Transfer

LeetCode 36 — Valid Sudoku also encodes small uniqueness sets using masks, but its board constraints use rows, columns, and boxes.

### 9.7 Memory Hook

Choose a free bit, shift the attacks, descend a row.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(n! + S · n²) upper bound.** At depth r, no column repeats, so at most n!/(n−r)! partial placements occur before diagonal pruning. Each visited branch has constant mask work; S complete boards each write n² characters.

### 10.2 Space Complexity

**O(n) auxiliary.** Recursion depth n, column selections, and a reusable row buffer during materialization are linear. **Θ(S · n²) output.** Each of S solutions is stored as n strings of n characters.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(n! + S · n²) upper bound | At depth r, no column repeats, so at most n!/(n−r)! partial placements occur before diagonal pruning. Each visited branch has constant mask work; S complete boards each write n² characters. |
| Auxiliary Space | O(n) | Recursion depth n, column selections, and a reusable row buffer during materialization are linear. |
| Output Space | Θ(S · n²) | Each of S solutions is stored as n strings of n characters. |

## 11. Quick Revision Notes

- Pattern and state — bitmask backtracking by row.
- Invariant — every recorded prefix is conflict-free and its masks predict the next row.
- Boundary — zero available bits means backtrack.
- Pitfall — build output boards only at depth n.
- Time O(n! + S · n²) upper bound. Auxiliary space O(n).
- Choose a free bit, shift the attacks, descend a row.

## 12. References

- [LeetCode 51 — N-Queens](https://leetcode.com/problems/n-queens/description/)
