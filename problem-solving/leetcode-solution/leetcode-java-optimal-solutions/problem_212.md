# LeetCode 212 — Word Search II

## 1. Problem Statement

Return all dictionary words that can be formed by starting at a board cell and moving through side-adjacent cells in letter order. A cell can be used at most once per word path. Return each matching word once in any order. The board is restored before return.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 212 |
| Difficulty | Hard |
| Primary Pattern | Trie |
| Supporting Patterns | Backtracking, prefix and completion pruning |
| Data Structures | Trie with child arrays, recursion stack |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/word-search-ii/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `board=["ab","cd"], words=["ab","abd","ac","aba","bd"]` | `["ab","abd","ac","bd"]` | aba would require reusing the only a. |
| `board=["a"], words=["a","b"]` | `["a"]` | Only a is present. |

### Constraints

- Each board dimension is from 1 through 12. The board holds lowercase English letters.
- There are 1 through 30,000 distinct dictionary words, all lowercase, of lengths 1 through 10.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

Searching each word separately repeats the same board work for shared prefixes. A trie lets a single path attempt serve all words with that prefix.

### 2.2 Pattern Recognition

Many exact dictionary words plus local grid paths point to a trie combined with visited-state backtracking.

### 2.3 Optimal Strategy

Build a trie with word references at terminal nodes. From each cell follow trie edges while temporarily marking the path. Clear a terminal reference when emitted, and delete a trie edge when its branch contains no unfound word.

### 2.4 Why This Approach?

A missing trie child prunes all continuations of a board prefix. Clearing terminals prevents duplicate output without a hash set, and pruning exhausted branches saves work at later starting cells.

## 3. Interview Explanation

I would build a trie of the dictionary so one board walk can check every word sharing its prefix. From each starting cell I look for the matching trie edge. If it does not exist, no dictionary word can extend that board path. When I find a terminal node I record its word and clear that terminal so a second path cannot emit it again. I mark the current board cell while exploring its four neighbors and restore it when I return. I also remove trie branches whose terminal is empty and whose children have all been removed, because those branches cannot yield any new answers. The grid part is exponential in the maximum word length in the worst case, but trie pruning cuts off invalid prefixes immediately.

## 4. Step-by-Step Algorithm

1. Insert each word into a fresh trie and mark its terminal with the word reference.
2. Start a search from each board coordinate, skipping marked cells and missing trie children.
3. Emit and clear an encountered terminal. Temporarily mark the board cell and inspect the four neighbors in up, right, down, left order.
4. Restore the board cell after its descendants finish. Remove its edge from the parent trie node when the terminal and child count are empty.
5. Return the collected words.

## 5. Optimal Java Solution

```java
import java.util.ArrayList;
import java.util.List;

class Solution {
    private static class Node {
        final Node[] next = new Node[26];
        int children;
        String word;
    }

    private static final int[] DIRECTION = {-1, 0, 1, 0, -1};

    public List<String> findWords(char[][] board, String[] words) {
        Node root = new Node();
        for (String word : words) {
            Node node = root;
            for (int i = 0; i < word.length(); i++) {
                int letter = word.charAt(i) - 'a';
                if (node.next[letter] == null) {
                    node.next[letter] = new Node();
                    node.children++;
                }
                node = node.next[letter];
            }
            node.word = word;
        }

        List<String> result = new ArrayList<>();
        for (int row = 0; row < board.length; row++) {
            for (int col = 0; col < board[0].length; col++) {
                if (root.children == 0) {
                    return result;
                }
                search(board, row, col, root, result);
            }
        }
        return result;
    }

    private void search(char[][] board, int row, int col, Node parent, List<String> result) {
        char letter = board[row][col];
        if (letter == '#') {
            return;
        }
        int slot = letter - 'a';
        Node node = parent.next[slot];
        if (node == null) {
            return;
        }
        if (node.word != null) {
            result.add(node.word);
            node.word = null;
        }

        board[row][col] = '#';
        for (int d = 0; d < 4 && node.children > 0; d++) {
            int r = row + DIRECTION[d];
            int c = col + DIRECTION[d + 1];
            if (r >= 0 && r < board.length && c >= 0 && c < board[0].length) {
                search(board, r, c, node, result);
            }
        }
        board[row][col] = letter;
        if (node.children == 0 && node.word == null) {
            parent.next[slot] = null;
            parent.children--;
        }
    }
}
```

### Code Explanation

Each trie node tracks how many child entries are still present. The board marker is outside its lowercase input alphabet. A terminal is cleared independently of children, so an emitted word may still be extended to another match.

## 6. Detailed Dry Run

### 6.1 Input

`board=["ab","cd"], words=["ab","abd","ac","aba","bd"]`.

### 6.2 Initial State

The trie contains roots a and b. No board cells are marked.

```mermaid
flowchart TD
    A["First cell a"] --> B["ab: emit ab"]
    B --> C["abd: emit abd and prune"]
    B -.-> D["aba: would reuse a"]
    A --> E["ac: emit ac"]
    F["Start at b"] --> G["bd: emit bd"]
```

### 6.3 Execution Trace

| Start | Path or prefix | Action |
| --- | --- | --- |
| (0,0) | a→b | Emit ab; ab still has children a and d |
| (0,0) | a→b→d | Emit abd; remove exhausted abd edge after return |
| (0,0) | a→b→a | Reject reuse of (0,0) |
| (0,0) | a→c | Emit ac; remove exhausted ac edge |
| (0,1) | b→d | Emit bd; remove exhausted bd branch |
| (1,0) and (1,1) | c or d | No root child |

### 6.4 Final State and Output

Return `["ab","abd","ac","bd"]`. All board characters are restored.

## 7. Correctness Reasoning

During a call, the marked cells form an unrepeated path spelling its trie prefix, so every emitted terminal is a valid board word. Matching words have a path all of whose trie prefixes exist unless they were exhausted by earlier outputs. Clearing a terminal removes only that word, and deleting a node with no terminal or children cannot remove any other unfound word. For an unfound matching word, DFS therefore explores its valid path and emits it. Clearing the terminal ensures uniqueness.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| One cell | `["a"], ["a","b"]` | `["a"]` | Smallest board. |
| Multiple occurrences | `["aa"], ["a","aa"]` | `["a","aa"]` | Words emitted once. |
| Reuse invalid | `["ab"], ["aba"]` | `[]` | Cannot return to a marked cell. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

A large shared-prefix dictionary benefits from simultaneous grid path matching.

### 9.2 Problem-Solving Mental Model

Carry the current trie state along the board path and prune at the first impossible edge.

### 9.3 Key Insight to Remember

A cleared terminal can still have useful descendants.

### 9.4 Common Mistakes and Pitfalls

Restore the board, avoid diagonals, and prune a branch only after every descendant word is found.

### 9.5 Interviewer Expectations

Explain duplicate suppression, safe pruning, and the true worst-case path search bound.

### 9.6 Pattern Transfer

Word Search (79) is the single-target version. Implement Trie (208) provides the shared-prefix representation.

### 9.7 Memory Hook

Walk board and trie together, restoring cells on return.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(S+mn·3^(L−1)) worst case.** S is total dictionary length and L is the smaller of max word length and mn for an m×n board. A start has at most four first moves and at most three thereafter since it cannot return immediately. Prefix and completion pruning reduce actual work.

### 10.2 Space Complexity

**O(S+L) auxiliary.** The trie has at most S+1 nodes with fixed-alphabet child arrays. The search can use at most L stack frames. **O(r) output.** The answer stores references to r existing dictionary strings.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(S+mn·3^(L−1)) worst case | S is total dictionary length and L is the smaller of max word length and mn for an m×n board. A start has at most four first moves and at most three thereafter since it cannot return immediately. Prefix and completion pruning reduce actual work. |
| Auxiliary Space | O(S+L) | The trie has at most S+1 nodes with fixed-alphabet child arrays. The search can use at most L stack frames. |
| Output Space | O(r) | The answer stores references to r existing dictionary strings. |

## 11. Quick Revision Notes

- Pattern is trie-guided DFS.
- Mark a cell only for the current path and emit a word reference once.
- Time O(S+mn·3^(L−1)) worst case. Auxiliary space O(S+L).
- Walk board and trie together, restoring cells on return.

## 12. References

- [LeetCode 212 — Word Search II](https://leetcode.com/problems/word-search-ii/description/)
