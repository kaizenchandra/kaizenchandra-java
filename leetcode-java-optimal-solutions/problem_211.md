# LeetCode 211 — Design Add and Search Words Data Structure

## 1. Problem Statement

Implement WordDictionary with an empty constructor, addWord(word) for storing lowercase words, and search(word) for testing a full-word pattern. A lowercase letter matches itself, while a dot matches any single lowercase letter. Return true only when a stored word matches the entire pattern.

### Problem Information

| Attribute | Details |
| --- | --- |
| LeetCode Number | 211 |
| Difficulty | Medium |
| Primary Pattern | Trie |
| Supporting Patterns | Depth-first wildcard search, data structure design |
| Data Structures | Trie nodes with child arrays |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/design-add-and-search-words-data-structure/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| addWord("bad"), addWord("dad"), search(".ad"), search("b.."), search("ba") | true, true, false for the queries | A dot matches one letter and a prefix alone does not qualify. |
| addWord("x"), search(".") | true | One wildcard matches the single-letter word. |

### Constraints

- 1 ≤ word.length ≤ 25. Additions contain lowercase English letters. Patterns contain lowercase English letters and at most two dots.
- There are at most 10,000 addWord and search calls combined.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

A trie stores all words sharing a prefix as one path. A literal follows one child and a wildcard explores possible children. A terminal marker distinguishes exact word matches from prefixes.

### 2.2 Pattern Recognition

The dictionary changes across calls and shares prefixes. Wildcards require trying several next letters while reusing the matches to the prefix already read.

### 2.3 Optimal Strategy

Build an ordinary trie on insertion. Start each search at the root; follow the indexed child for a literal and try each populated child for a dot. At the end of the pattern accept only a terminal node. Stop searching on the first successful branch.

### 2.4 Why This Approach?

Prefix pruning avoids scanning every stored string, and only the at-most-two dot positions can branch. An exact literal query costs linear time in its length.

## 3. Interview Explanation

I would use a trie so every insertion can share the path for its existing prefix. I mark the final node as a stored word. Search follows the same path for a literal character. When it sees a dot, it tries each child that exists, advancing the pattern by exactly one position. That is a small branching search because at most two dots are allowed. If a branch reaches the end of the pattern, I check the terminal flag, which ensures the pattern matches a full stored word of the same length. I return as soon as one branch succeeds. Insertion takes linear time in the word length, and worst-case search time grows with the number of wildcard branches as well as the pattern length.

## 4. Step-by-Step Algorithm

1. Create an empty root with 26 child slots.
2. Insert by finding or creating the edge for each letter, then mark the ending node as terminal.
3. When searching, accept at the end of the pattern exactly when the current node is terminal.
4. For a literal, advance only through that letter's child if present.
5. For '.', recursively test each existing child and stop when one succeeds.

## 5. Optimal Java Solution

```java
class WordDictionary {
    private static final class Node {
        private final Node[] children = new Node[26];
        private boolean terminal;
    }

    private final Node root;

    public WordDictionary() {
        root = new Node();
    }

    public void addWord(String word) {
        Node node = root;
        for (int i = 0; i < word.length(); i++) {
            int index = word.charAt(i) - 'a';
            if (node.children[index] == null) {
                node.children[index] = new Node();
            }
            node = node.children[index];
        }
        node.terminal = true;
    }

    public boolean search(String word) {
        return matches(root, word, 0);
    }

    private boolean matches(Node node, String pattern, int position) {
        if (position == pattern.length()) {
            return node.terminal;
        }

        char symbol = pattern.charAt(position);
        if (symbol != '.') {
            Node child = node.children[symbol - 'a'];
            return child != null && matches(child, pattern, position + 1);
        }
        for (Node child : node.children) {
            if (child != null && matches(child, pattern, position + 1)) {
                return true;
            }
        }
        return false;
    }
}
```

### Code Explanation

Array indices translate lowercase letters by subtracting 'a'. The recursive position always grows by one, including for dots. The small maximum length bounds recursion.

## 6. Detailed Dry Run

### 6.1 Input

addWord("bad"), addWord("dad"), then search(".ad") and search("ba").

### 6.2 Initial State

The trie has terminal paths root→b→a→d and root→d→a→d. Each query starts at the root.

```mermaid
flowchart LR
    R((root)) -->|dot can try b| B["b"]
    R -->|dot can try d| D["d"]
    B --> BA["ba"] --> BAD["bad: terminal"]
    D --> DA["da"] --> DAD["dad: terminal"]
```

### 6.3 Execution Trace

| Pattern | Position and character | Action | Result |
| --- | --- | --- | --- |
| .ad | 0, dot | Try child b, the first populated slot | Continue |
| .ad | 1, a | Follow a | Continue |
| .ad | 2, d | Follow d | Terminal, true |
| ba | 0 and 1, b and a | Follow b then a | Nonterminal, false |

### 6.4 Final State and Output

The wildcard query succeeds on bad. The shorter literal query fails because ba was never inserted.

## 7. Correctness Reasoning

Insertion creates exactly the prefixes of added words and sets precisely their full endpoints terminal. Induct on the remaining pattern length. With none left, success is equivalent to being at an inserted word. For a literal, the only possible continuation uses that edge. For a dot, every possible one-letter continuation is represented by an existing child, and a recursive success on any of them exactly supplies a matching suffix. The search checks all and only these continuations, so its boolean result is correct.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| No words | search(".") | false | No child edges. |
| Terminal versus prefix | addWord("bad"), search("ba") | false | Full match required. |
| Two dots | addWord("bad"), search("b..") | true | Each dot consumes one letter. |
| Duplicate addition | addWord("a") twice, search("a") | true | Marking the endpoint is idempotent. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Look for a dynamic dictionary, shared prefixes, and a wildcard that matches precisely one character.

### 9.2 Problem-Solving Mental Model

Represent all candidates of a partial match as trie branches. Decide which branches each next pattern symbol permits.

### 9.3 Key Insight to Remember

Dots branch across existing children but still consume exactly one level.

### 9.4 Common Mistakes and Pitfalls

Check the terminal flag at pattern end and handle a missing literal child safely.

### 9.5 Interviewer Expectations

Discuss operation-level costs including the maximum number of dots and the query recursion depth.

### 9.6 Pattern Transfer

Trie wildcard search can handle other fixed-length pattern operators if each operator defines an allowed set of child edges.

### 9.7 Memory Hook

A literal follows one edge and a dot tests the existing edges.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(L) addWord, O(L·26^w) worst-case search.** L is the word or pattern length and w≤2 is the number of dots. Literal positions follow one edge; a dot can branch to up to 26 children.

### 10.2 Space Complexity

**O(P) retained and O(L) query stack auxiliary.** P is the number of stored distinct prefixes, with 26 child slots per node on the fixed alphabet. Each search follows at most L levels. **O(1) per operation output.** Search returns a boolean and insertion returns void.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
| --- | --- | --- |
| Time Complexity | O(L) addWord, O(L·26^w) worst-case search | L is the word or pattern length and w≤2 is the number of dots. Literal positions follow one edge; a dot can branch to up to 26 children. |
| Auxiliary Space | O(P) retained and O(L) query stack | P is the number of stored distinct prefixes, with 26 child slots per node on the fixed alphabet. Each search follows at most L levels. |
| Output Space | O(1) per operation | Search returns a boolean and insertion returns void. |

## 11. Quick Revision Notes

- Pattern: trie insert and wildcard DFS.
- Each step advances exactly one pattern position.
- A match requires a terminal node.
- O(L) addWord, O(L·26^w) worst-case search time, O(P) retained and O(L) query stack auxiliary space.
- A literal follows one edge and a dot tests the existing edges.

## 12. References

- [LeetCode 211 — Design Add and Search Words Data Structure](https://leetcode.com/problems/design-add-and-search-words-data-structure/description/)
