# LeetCode 36 — Valid Sudoku

## 1. Problem Statement

Determine whether the filled cells of a 9 by 9 Sudoku board respect the uniqueness rules. Each row, column, and aligned 3 by 3 box may contain each digit 1 through 9 at most once. Dots designate empty cells. The method checks only existing entries and leaves the board unchanged.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 36 |
| Difficulty | Medium |
| Primary Pattern | Bit Manipulation |
| Supporting Patterns | Frequency tracking; matrix traversal |
| Data Structures | Primitive row, column and box masks |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/valid-sudoku/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| A board with a single 5 at (0,0) and dots elsewhere | `true` | No row, column or box has a duplicate. |
| 5 at (0,0) and (1,1), dots elsewhere | `false` | The box repeats 5 even though both rows and columns are distinct. |

### Constraints

- `board.length == 9` and every row contains exactly 9 cells.
- Each cell is `'.'` or a digit character from `'1'` through `'9'`.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

One filled cell simultaneously contributes to three independent sets. Represent each set as nine bits to test whether its digit has already occurred.

### 2.2 Pattern Recognition

The input asks for duplicate detection across repeated small domains. Digits fit in a bitmask and division by three identifies a box coordinate.

### 2.3 Optimal Strategy

Visit every nonempty cell. Compute its digit bit and box ID, combine the three seen masks for membership testing, and insert the bit only if new in all three.

### 2.4 Why This Approach?

A single visit suffices for all three constraints. Masks avoid collections and expose the digit-domain bound directly.

## 3. Interview Explanation

A filled cell can violate a row, its column, or its box. I need to remember which digits I've already seen in each of those units. Since there are only nine digits, I'll store each unit's seen set as an integer bitmask. For a filled cell I form the bit for its digit and compute its box index from the row and column divided by three. If the bit is set in any of the three masks, I know the board is invalid. Otherwise I set it in all three and continue. I ignore dots throughout. This takes one pass over the 81 cells and uses three small fixed-size arrays. I never need to fill an empty cell.

## 4. Step-by-Step Algorithm

1. Create nine zero masks for each of rows, columns, and boxes.
2. Scan in row-major order and skip dots.
3. For each filled cell, calculate its digit bit and box index.
4. Return false if the bit is present in any corresponding mask. Otherwise set it in all three.
5. Return true if the scan completes.

## 5. Optimal Java Solution

```java
class Solution {
    public boolean isValidSudoku(char[][] board) {
        int[] rows = new int[9];
        int[] columns = new int[9];
        int[] boxes = new int[9];
        for (int row = 0; row < 9; row++) {
            for (int column = 0; column < 9; column++) {
                char digit = board[row][column];
                if (digit == '.') {
                    continue;
                }
                int bit = 1 << (digit - '1');
                int box = (row / 3) * 3 + column / 3;
                if (((rows[row] | columns[column] | boxes[box]) & bit) != 0) {
                    return false;
                }
                rows[row] |= bit;
                columns[column] |= bit;
                boxes[box] |= bit;
            }
        }
        return true;
    }
}
```

### Code Explanation

`(row / 3) * 3 + column / 3` flattens box coordinates. OR-ing the three masks before AND-ing with the bit is equivalent to testing all three independently.

## 6. Detailed Dry Run

### 6.1 Input

All cells are dots except (0,0) = 3, (0,4) = 5, (1,1) = 4, (2,2) = 3.

### 6.2 Initial State

All row, column, and box masks are zero.

### 6.3 Execution Trace

| Filled cell | Bit | Box | Relevant result |
| --- | --- | --- | --- |
| (0,0) = 3 | 4 | 0 | Set row 0, column 0, box 0 to 4. |
| (0,4) = 5 | 16 | 1 | Row 0 becomes 20; column 4 and box 1 become 16. |
| (1,1) = 4 | 8 | 0 | Row 1 and column 1 become 8; box 0 becomes 12. |
| (2,2) = 3 | 4 | 0 | Box mask 12 already contains bit 4. |

### 6.4 Final State and Output

Return false on the last listed cell because the top-left box already contains 3.

## 7. Correctness Reasoning

Before every cell, each unit mask contains exactly the digits of earlier filled cells belonging to that unit. Empty masks establish this at the start. A set bit for the next digit establishes a real duplicate; otherwise setting all three bits extends the invariant. Any violation would be detected when the later of a duplicate pair is examined. With no rejection, all existing entries satisfy all three rules.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Empty board | All 81 cells are dots | `true` | Empty entries do not affect masks. |
| Row only | Same digit at (0,0) and (0,4) | `false` | Independent boxes do not bypass the row rule. |
| Column only | Same digit at (0,0) and (4,0) | `false` | Different rows and boxes still conflict. |
| Diagonal within box | Same digit at (0,0) and (1,1) | `false` | Tests box indexing. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Duplicate checks concern three overlapping units and a digit universe of nine values.

### 9.2 Problem-Solving Mental Model

For each cell, identify which unit summaries must be checked and updated.

### 9.3 Key Insight to Remember

One digit bit represents membership in three independently tracked sets.

### 9.4 Common Mistakes and Pitfalls

Forgetting to flatten both box coordinates conflates boxes. Treating a dot as a digit creates false repeats.

### 9.5 Interviewer Expectations

Explain the mask test, derive the box coordinate, and distinguish validation from solving.

### 9.6 Pattern Transfer

Small fixed alphabets also support bitmask membership checks in word puzzles and grid backtracking.

### 9.7 Memory Hook

Check three masks before setting one bit in each.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(N²), O(1) for the fixed board.** Inspect each of the N by N cells at most once, with N fixed at 9 and mask operations constant.

### 10.2 Space Complexity

**O(N), O(1) for the fixed board auxiliary.** Three arrays hold N masks each for a 9 by 9 grid. **O(1) output.** Return a boolean.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(N²), O(1) for the fixed board | Inspect each of the N by N cells at most once, with N fixed at 9 and mask operations constant. |
| Auxiliary Space | O(N), O(1) for the fixed board | Three arrays hold N masks each for a 9 by 9 grid. |
| Output Space | O(1) | Return a boolean. |

## 11. Quick Revision Notes

- Pattern and state — per-unit bitmasks.
- Invariant — masks summarize earlier filled cells.
- Boundary — dots skip all checks.
- Pitfall — use both row and column box coordinates.
- Time O(N²), O(1) for the fixed board. Auxiliary space O(N), O(1) for the fixed board.
- Check three masks before setting one bit in each.

## 12. References

- [LeetCode 36 — Valid Sudoku](https://leetcode.com/problems/valid-sudoku/description/)
