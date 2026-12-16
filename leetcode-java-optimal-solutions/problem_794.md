# LeetCode 794 — Valid Tic-Tac-Toe State

## 1. Problem Statement

Determine whether a 3-by-3 Tic-Tac-Toe board is reachable from the empty board under the game rules. X plays first, turns alternate, and each move occupies an empty square. Play ends at the first row, column, or diagonal of three equal marks, or when the board is full. A space denotes an unused cell.

### Problem Information

| Attribute | Details |
| --- | --- |
| LeetCode Number | 794 |
| Difficulty | Medium |
| Primary Pattern | Bit Manipulation |
| Supporting Patterns | Game-state invariants, winning masks |
| Data Structures | Two board masks and eight fixed lines |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/valid-tic-tac-toe-state/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| ["O  ","   ","   "] | false | O cannot take the first turn. |
| ["XOX","OXO","XOX"] | true | The center X can be last and complete both diagonals together. |

### Constraints

- The board has exactly three rows of length three. Cells contain X, O, or a space.
- There are eight winning line masks.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

Alternation constrains the counts of X and O. If there is a winning line, the winner must be the last player, and removing one of its marks must remove all of its winning lines. On a 3-by-3 board the count bound ensures any two lines of the winner intersect, and it cannot have three lines.

### 2.2 Pattern Recognition

The task verifies reachability of a finished or partial game state. Rather than search every game, characterize reachable states using turn balance and the structure of possible last moves.

### 2.3 Optimal Strategy

Encode X and O positions in separate masks and count their marks. Reject counts inconsistent with alternating turns. Check all win masks, reject simultaneous winners, and require the winner's count to indicate that it moved last.

### 2.4 Why This Approach?

The winning masks evaluate the fixed board directly. A last-move witness proves the simple conditions suffice even when a single move completes two lines.

## 3. Interview Explanation

I would check turn counts first. X either has the same number of marks as O or exactly one more. Then I check the eight possible winning lines for each player. Both players cannot have a line, and a single winner has to be the player who moved last, which is determined by the counts. These checks are also sufficient on a three-by-three board. If there is no win, any alternating play using those marked squares cannot have encountered a win earlier. If there is a win, the winning player's lines share a square, so I can make that mark the final move. The previous board then has no winner and the right counts. I use bit masks to evaluate the lines in constant time.

## 4. Step-by-Step Algorithm

1. Encode each player in a row-major bit mask and count its marks.
2. Reject if X has fewer marks than O or more than one extra.
3. For each player, test whether any of the eight winning masks is fully contained in its mark mask.
4. Reject simultaneous winners. Require X to have one more mark if X won, and equal counts if O won.
5. Return true when all checks pass.

## 5. Optimal Java Solution

```java
class Solution {
    private static final int[] LINES = {
        0b000000111, 0b000111000, 0b111000000,
        0b001001001, 0b010010010, 0b100100100,
        0b100010001, 0b001010100
    };

    public boolean validTicTacToe(String[] board) {
        int x = 0, o = 0;
        int xMask = 0, oMask = 0;
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 3; col++) {
                char mark = board[row].charAt(col);
                int bit = 1 << (row * 3 + col);
                if (mark == 'X') {
                    x++;
                    xMask |= bit;
                } else if (mark == 'O') {
                    o++;
                    oMask |= bit;
                }
            }
        }
        if (x < o || x > o + 1) {
            return false;
        }
        boolean xWins = wins(xMask);
        boolean oWins = wins(oMask);
        if (xWins && oWins) {
            return false;
        }
        return (!xWins || x == o + 1) && (!oWins || x == o);
    }

    private boolean wins(int marks) {
        for (int line : LINES) {
            if ((marks & line) == line) {
                return true;
            }
        }
        return false;
    }
}
```

### Code Explanation

Masks encode three rows, three columns, and two diagonals. A line is complete when (playerMask & lineMask) equals lineMask.

## 6. Detailed Dry Run

### 6.1 Input

board=["XOX","OXO","XOX"].

### 6.2 Initial State

Both player bit masks and mark counts are zero before reading the cells.

### 6.3 Execution Trace

| Check | Observed state | Result |
| --- | --- | --- |
| Counts | X occupies 0,2,4,6,8 and O occupies 1,3,5,7 | 5 vs 4 passes |
| X winning lines | 0,4,8 and 2,4,6 | X wins |
| O winning lines | None | No simultaneous winner |
| Last turn | X has one more mark | Return true |

### 6.4 Final State and Output

Return true. Placing the center X as the ninth move completes both X diagonals simultaneously.

## 7. Correctness Reasoning

Every legal game obeys the count rules and stops at its first win, so a winner must be the final player and two winners are impossible. If a board satisfying the checks has no winner, any alternating order of its marks is legal, because a completed line in a prefix would persist in the final board. If there is a winner, it has at most five marks. Two disjoint winning lines require six marks, and three different lines require at least six since any two share at most one square. Hence all winning lines share a square: either there is one line or there are exactly two intersecting lines. Remove the winner's mark from a shared square. The remaining board obeys turn counts and has no winning line, so it is reachable. Adding the removed mark last builds the original board legally.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Empty board | ["   ","   ","   "] | true | No moves yet. |
| Invalid start | ["O  ","   ","   "] | false | X must play first. |
| Both winners | ["XXX","OOO","   "] | false | Play cannot continue after the first win. |
| Final double diagonal | ["XOX","OXO","XOX"] | true | One last move completes both lines. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Look for validity of a state under alternating actions and irreversible winning conditions.

### 9.2 Problem-Solving Mental Model

Derive necessary counts, then reason backward from a possible final winning move.

### 9.3 Key Insight to Remember

On this board, one final mark can explain every winning line of the single winner.

### 9.4 Common Mistakes and Pitfalls

Check equal counts for an O win, check one extra X for an X win, and allow simultaneous lines from the same player.

### 9.5 Interviewer Expectations

Provide a sufficiency proof, not only a list of necessary rules.

### 9.6 Pattern Transfer

Reachability checks for other placement games can also work backward from the final move, but their winning-line intersection properties must be derived separately.

### 9.7 Memory Hook

Verify turns, then give the winner its legal last move.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**Θ(1).** Inspect nine cells and eight fixed winning masks for each player.

### 10.2 Space Complexity

**O(1) auxiliary.** Use two 9-bit masks and two counters. **O(1) output.** Return whether the board can occur in valid play.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
| --- | --- | --- |
| Time Complexity | Θ(1) | Inspect nine cells and eight fixed winning masks for each player. |
| Auxiliary Space | O(1) | Use two 9-bit masks and two counters. |
| Output Space | O(1) | Return whether the board can occur in valid play. |

## 11. Quick Revision Notes

- Pattern: turn-count and win-mask validation.
- One player's win must match the final turn.
- At most two winner lines coexist and they intersect.
- Θ(1) time, O(1) auxiliary space.
- Verify turns, then give the winner its legal last move.

## 12. References

- [LeetCode 794 — Valid Tic-Tac-Toe State](https://leetcode.com/problems/valid-tic-tac-toe-state/description/)
