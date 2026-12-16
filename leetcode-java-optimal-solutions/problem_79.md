# LeetCode 79 — Word Search

## 1. Problem Statement

Return whether the given word can be read along a path in a rectangular character board. Consecutive letters must come from horizontally or vertically adjacent positions. No position may be reused within a path. Case matters. The solution preserves the board.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 79 |
| Difficulty | Medium |
| Primary Pattern | Backtracking |
| Supporting Patterns | Depth-First Search; bitmasking |
| Data Structures | Board, visited mask, and recursion stack |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/word-search/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `["ABCE","SFCS","ADEE"], "ABCCED"` | `true` | There is a connected six-cell path. |
| `["ABCE","SFCS","ADEE"], "ABCB"` | `false` | Matching would require a second B when only one exists. |

### Constraints

- `1 <= R,C <= 6` and `1 <= L <= 15`. Board and word contain uppercase and lowercase English letters.
- At most 36 board coordinates fit in a long visited mask.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

From a matching cell, the next letter must be one of four neighbors that has not already been used on the current path. That used set changes independently on each branch.

### 2.2 Pattern Recognition

The problem asks for existence under exact character order and no reuse, so plain graph reachability is insufficient. Backtracking explores neighboring character matches while carrying path-specific state.

### 2.3 Optimal Strategy

Reject impossible letter multiplicities and start from the rarer endpoint to reduce start branches. Explore in that word direction using DFS and a by-value bitmask of visited cells.

### 2.4 Why This Approach?

Each branch prunes immediately at a mismatch or repeated position. Frequency checks reject impossible cases cheaply and passing a mask avoids both board mutation and explicit restoration.

## 3. Interview Explanation

I'll search for a path that matches the word one position at a time. First I count the board letters and reject if any target count is unavailable. A valid path can be walked in either direction, so I can begin with whichever endpoint occurs less often. For each starting cell I run a depth-first search. A call checks bounds, whether the cell has already been used, and whether its character is the expected one. If those checks pass, I mark the cell in a bitmask and try each neighboring step. The board has at most 36 cells, so a long can carry the whole mask. Each recursive call receives its own mask value, and sibling branches can safely reuse a cell from a different path.

## 4. Step-by-Step Algorithm

1. Return false if the word is longer than the board's cell count. Count letters on the board.
2. Choose a word direction based on the two endpoint frequencies, and reject when consuming the word's counts produces a deficit.
3. Try each board cell as a DFS start. Reject a call for out-of-bounds coordinates, reused positions, or a character mismatch.
4. If the current character is the final one, return true. Otherwise set its bit and recurse to each of the four neighbors with the next word index.
5. Return true on any matching path. If all starts fail, return false.

## 5. Optimal Java Solution

```java
class Solution {
    private static final int[] OFFSETS = {-1, 0, 1, 0, -1};

    public boolean exist(char[][] board, String word) {
        if (word.length() > board.length * board[0].length) {
            return false;
        }

        int[] supply = new int[128];
        for (char[] row : board) {
            for (char c : row) {
                supply[c]++;
            }
        }
        boolean reverse = supply[word.charAt(word.length() - 1)] < supply[word.charAt(0)];
        for (int i = 0; i < word.length(); i++) {
            if (--supply[word.charAt(i)] < 0) {
                return false;
            }
        }

        for (int row = 0; row < board.length; row++) {
            for (int column = 0; column < board[0].length; column++) {
                if (search(board, word, reverse, row, column, 0, 0L)) {
                    return true;
                }
            }
        }
        return false;
    }

    private boolean search(char[][] board, String word, boolean reverse,
                           int row, int column, int depth, long visited) {
        int columns = board[0].length;
        if (row < 0 || row >= board.length || column < 0 || column >= columns) {
            return false;
        }

        long bit = 1L << (row * columns + column);
        int index = reverse ? word.length() - 1 - depth : depth;
        if ((visited & bit) != 0 || board[row][column] != word.charAt(index)) {
            return false;
        }
        if (depth + 1 == word.length()) {
            return true;
        }

        for (int direction = 0; direction < 4; direction++) {
            if (search(board, word, reverse, row + OFFSETS[direction],
                       column + OFFSETS[direction + 1], depth + 1, visited | bit)) {
                return true;
            }
        }
        return false;
    }
}
```

### Code Explanation

`row * columns + column` gives a distinct bit for each position. The expected character index is derived from depth and the chosen direction, so no reversed string is allocated.

## 6. Detailed Dry Run

### 6.1 Input

`board = ["ABCE","SFCS","ADEE"], word = "ABCCED"`.

### 6.2 Initial State

A occurs twice and D once. Search in reverse from D, with no visited bits initially.

```mermaid
flowchart LR
    D["D (2,1)"] --> E["E (2,2)"] --> C["C (1,2)"] --> CC["C (0,2)"] --> B["B (0,1)"] --> A["A (0,0)"]
```

### 6.3 Execution Trace

| Depth | Chosen cell | Letter | Visited positions on successful branch |
| --- | --- | --- | --- |
| 0 | (2,1) | D | `{(2,1)}` |
| 1 | (2,2) | E | `{(2,1),(2,2)}` |
| 2 | (1,2) | C | Add (1,2). |
| 3 | (0,2) | C | Add (0,2). |
| 4 | (0,1) | B | Add (0,1). |
| 5 | (0,0) | A | Final character matches. |

### 6.4 Final State and Output

Return true. Reversing the found path reads ABCCED in the required order. Other probed calls are rejected by the bounds, character, or visited checks.

## 7. Correctness Reasoning

Each live DFS call corresponds to a prefix of the chosen word direction ending at the current matching cell, with no reused coordinates. The guards ensure adding a neighbor preserves that invariant. A full-depth match therefore provides a valid path. Conversely, a valid path uses only available letter multiplicities and has an allowed starting cell; each next cell is among the explored neighbors and passes the path-specific checks. Reversal preserves all adjacencies, so choosing either endpoint cannot lose a solution.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Singleton | `["a"],"a"` | `true` | Immediate full match. |
| Case mismatch | `["a"],"A"` | `false` | Count table respects case. |
| Reuse forbidden despite enough letters | `["ABAX","XXXB"],"BABA"` | `false` | Global counts suffice, but a connected path would have to reuse a cell. |
| Disjoint matches | `["AX","XB"],"AB"` | `false` | Diagonal movement is not allowed. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

The search state includes both a target index and the specific path's visited cells.

### 9.2 Problem-Solving Mental Model

Choose one matching cell, mark only for that branch, and ask what legal extensions can match the next symbol.

### 9.3 Key Insight to Remember

Visited must be path-local because a cell rejected in one branch can be needed in another.

### 9.4 Common Mistakes and Pitfalls

Using one global visited mask would prune valid paths after backtracking. Failing to distinguish case creates invalid matches.

### 9.5 Interviewer Expectations

Explain sound pruning, path-local state, and why worst-case growth remains exponential in the word length.

### 9.6 Pattern Transfer

Multi-word grid search can share prefix work by replacing the word index with a trie position.

### 9.7 Memory Hook

Match one cell, mark its bit, then try the next letter.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(RC · 3ᴸ + L) worst case.** With R rows, C columns, and word length L, try at most RC starts. First expansions have at most four neighbors, and subsequent levels have at most three because the predecessor is already visited. Prechecks cost O(RC + L).

### 10.2 Space Complexity

**O(L) auxiliary.** The call stack follows the selected path. A long stores all visited cells and the fixed alphabet table is constant size. **O(1) output.** Return feasibility.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(RC · 3ᴸ + L) worst case | With R rows, C columns, and word length L, try at most RC starts. First expansions have at most four neighbors, and subsequent levels have at most three because the predecessor is already visited. Prechecks cost O(RC + L). |
| Auxiliary Space | O(L) | The call stack follows the selected path. A long stores all visited cells and the fixed alphabet table is constant size. |
| Output Space | O(1) | Return feasibility. |

## 11. Quick Revision Notes

- Pattern and state — character-guided DFS with a path mask.
- Invariant — the branch uses distinct cells and matches its prefix.
- Boundary — only four-neighbor movement is allowed.
- Pitfall — frequency supply is necessary but does not prove adjacency.
- Time O(RC · 3ᴸ + L) worst case. Auxiliary space O(L).
- Match one cell, mark its bit, then try the next letter.

## 12. References

- [LeetCode 79 — Word Search](https://leetcode.com/problems/word-search/description/)
