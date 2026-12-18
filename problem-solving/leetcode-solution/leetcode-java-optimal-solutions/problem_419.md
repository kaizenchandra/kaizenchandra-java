# LeetCode 419 — Battleships in a Board

## 1. Problem Statement

Count the battleships on a board of `X` and periods. Ships are straight contiguous horizontal or vertical segments, possibly of length one. A ship is separated from other ships by at least one horizontal or vertical gap, so distinct ships do not share a side. Return the count without mutating the board.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 419 |
| Difficulty | Medium |
| Primary Pattern | Arrays and Strings |
| Supporting Patterns | Matrix scanning, unique representative |
| Data Structures | Grid indices |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/battleships-in-a-board/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `["X..X","...X","...X"]` | `2` | A singleton and one vertical segment. |
| `["."]` | `0` | No ship cells. |

### Constraints

- `m == board.length`, `n == board[i].length`, and `1 ≤ m,n ≤ 200`. Entries contain only X or period.
- Valid boards use straight separated ships. The follow-up requests one pass, constant memory, and no mutation.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

Each ship has one first cell with neither an X above nor to its left. Every later cell in the segment has a predecessor in exactly one of those directions.

### 2.2 Pattern Recognition

Counting connected groups with constrained shape can be reduced to counting representatives. Straight ships and orthogonal separation make the head recognizable locally.

### 2.3 Optimal Strategy

Scan every cell. Count an X only if its top neighbor and left neighbor are both absent or water.

### 2.4 Why This Approach?

Two constant-time checks identify the same group count as a flood fill without visiting or modifying a ship as a separate operation.

## 3. Interview Explanation

I would count where ships begin instead of traversing their full length separately. Each ship is a straight segment. In a horizontal ship its leftmost cell has no ship cell on the left; every other cell has one. In a vertical ship the same idea applies to the topmost cell and the position above it. Since different ships cannot touch by a side, an X above or left of the current X must be part of the same ship. I therefore scan the grid and increment only for an X with no X on either of those sides, taking care of the first row and column. That counts one head per ship. I visit each cell once, with constant auxiliary space and no changes to the board.

## 4. Step-by-Step Algorithm

1. Initialize the count to zero and scan the board in row-major order.
2. For each X check above and left when those neighbors exist.
3. Increment if neither neighbor is X. Return the count after the final cell.

## 5. Optimal Java Solution

```java
class Solution {
    public int countBattleships(char[][] board) {
        int count = 0;
        for (int row = 0; row < board.length; row++) {
            for (int col = 0; col < board[row].length; col++) {
                if (board[row][col] == 'X'
                        && (row == 0 || board[row - 1][col] != 'X')
                        && (col == 0 || board[row][col - 1] != 'X')) {
                    count++;
                }
            }
        }
        return count;
    }
}
```

### Code Explanation

The two neighbor checks short-circuit at the boundaries. Diagonal adjacency does not affect ship classification.

## 6. Detailed Dry Run

### 6.1 Input

`["X..X","...X","...X"]`.

### 6.2 Initial State

Count is zero.

### 6.3 Execution Trace

| X cell | X above? | X left? | Count after |
| --- | --- | --- | --- |
| (0,0) | No | No | 1 |
| (0,3) | No | No | 2 |
| (1,3) | Yes | No | 2 |
| (2,3) | Yes | No | 2 |

### 6.4 Final State and Output

Return 2. Water cells never change the count.

## 7. Correctness Reasoning

Each valid ship is a straight segment, so exactly one cell is first along its orientation and has no predecessor above or left from the same segment. Orthogonal separation means that cell cannot have a neighboring cell from another ship on either side. Every remaining ship cell has its predecessor above or left and is not counted. Thus each ship contributes one to the total.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| All water | `["."]` | `0` | No candidates. |
| Single horizontal ship | `["XXX"]` | `1` | Count left edge only. |
| Diagonal ships | `["X.",".X"]` | `2` | Diagonal touching is permitted. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Straight connected shapes with non-touching groups give locally identifiable first cells.

### 9.2 Problem-Solving Mental Model

Pick one position per object that can be recognized without scanning the whole object.

### 9.3 Key Insight to Remember

Above and left are precisely the possible predecessor directions for a ship.

### 9.4 Common Mistakes and Pitfalls

Check both predecessor directions and only count X. Do not treat diagonal cells as neighbors.

### 9.5 Interviewer Expectations

Use the separation assumption to prove an X above or left cannot belong to another ship.

### 9.6 Pattern Transfer

Number of Islands (200) needs component traversal because islands lack the straight-segment guarantee.

### 9.7 Memory Hook

Count X cells with no X above or left.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(mn).** Scan one m × n grid and check at most two neighbors of each X. An arbitrary isolated ship could appear at an uninspected cell.

### 10.2 Space Complexity

**O(1) auxiliary.** Use two indices and a counter; the board is unchanged. **O(1) output.** Return the number of ships.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(mn) | Scan one m × n grid and check at most two neighbors of each X. An arbitrary isolated ship could appear at an uninspected cell. |
| Auxiliary Space | O(1) | Use two indices and a counter; the board is unchanged. |
| Output Space | O(1) | Return the number of ships. |

## 11. Quick Revision Notes

- Pattern: scan for unique ship starts.
- Straight ships and side separation establish one head.
- Do not mutate the board.
- Bounds: O(mn) time and O(1) space.
- Hook: no predecessor means a ship begins.
- Time O(mn). Auxiliary space O(1).
- Count X cells with no X above or left.

## 12. References

- [LeetCode 419 — Battleships in a Board](https://leetcode.com/problems/battleships-in-a-board/description/)
