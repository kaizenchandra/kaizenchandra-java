# LeetCode 208 — Implement Trie (Prefix Tree)

## 1. Problem Statement

Implement Trie with an empty constructor, insert(word) to store a word, search(word) to test exact membership, and startsWith(prefix) to test whether any stored word begins with prefix. A stored word also counts as a prefix of itself. Duplicate insertion preserves the same membership.

### Problem Information

| Attribute | Details |
| --- | --- |
| LeetCode Number | 208 |
| Difficulty | Medium |
| Primary Pattern | Trie |
| Supporting Patterns | Sparse child lookup, data structure design |
| Data Structures | Prefix-tree nodes with sibling links |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/implement-trie-prefix-tree/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| insert("apple"), search("app"), startsWith("app"), insert("app"), search("app") | false, true, true for the three queries | The shorter path becomes an exact stored word only after insertion. |
| startsWith("x") on a new trie | false | There are no words to match. |

### Constraints

- 1 ≤ word.length, prefix.length ≤ 2000, and all characters are lowercase English letters.
- There are at most 30,000 calls to the three operations in total. Iterative traversal avoids depth-dependent stack usage.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

Store common prefixes once and mark exactly where a full word ends. Exact and prefix membership then read the same path but impose different endpoint conditions.

### 2.2 Pattern Recognition

Queries mix complete-word membership and arbitrary prefix membership over a fixed alphabet. A prefix tree naturally reuses the path for every stored extension of a prefix.

### 2.3 Optimal Strategy

Represent each node's outgoing edges as a sibling chain of existing children. On insert, find or add a child for each successive letter, finally setting its terminal flag. On either query, walk the path, returning failure on a missing edge. A prefix query accepts every existing endpoint and a search requires a terminal endpoint.

### 2.4 Why This Approach?

Sparse child storage avoids allocating a full child table for a node with few descendants. Searching siblings still costs a constant bound because there are at most 26 children.

## 3. Interview Explanation

I would use a trie because the problem wants both exact words and prefixes. A node represents the letters on its path from the root. Inserting a word walks that path, creates missing nodes, and marks the last node as terminal. Search and startsWith share the same lookup. If any required edge is missing, both queries fail. If the full path exists, startsWith succeeds immediately, while search also checks the terminal flag. I store only the existing children in a sibling list, so nodes with one child do not need to allocate a twenty-six-entry array. Each step examines at most twenty-six children. With the fixed alphabet, each operation is linear in its string length, and storage is proportional to distinct prefixes.

## 4. Step-by-Step Algorithm

1. Create a permanent root.
2. On insertion, look for the next letter among the current node's children and prepend a new child when missing.
3. Move to the matched child for each letter and set its terminal flag after the word is complete.
4. For a query, walk the same child links and return failure when any required child is absent.
5. Return whether the endpoint exists for startsWith, and whether it exists and is terminal for search.

## 5. Optimal Java Solution

```java
class Trie {
    private static final class Node {
        private final char letter;
        private Node child;
        private Node sibling;
        private boolean terminal;

        private Node(char letter) {
            this.letter = letter;
        }
    }

    private final Node root;

    public Trie() {
        root = new Node((char) 0);
    }

    public void insert(String word) {
        Node node = root;
        for (int i = 0; i < word.length(); i++) {
            char letter = word.charAt(i);
            Node next = child(node, letter);
            if (next == null) {
                next = new Node(letter);
                next.sibling = node.child;
                node.child = next;
            }
            node = next;
        }
        node.terminal = true;
    }

    public boolean search(String word) {
        Node node = walk(word);
        return node != null && node.terminal;
    }

    public boolean startsWith(String prefix) {
        return walk(prefix) != null;
    }

    private Node walk(String text) {
        Node node = root;
        for (int i = 0; i < text.length(); i++) {
            node = child(node, text.charAt(i));
            if (node == null) {
                return null;
            }
        }
        return node;
    }

    private Node child(Node parent, char letter) {
        Node node = parent.child;
        while (node != null && node.letter != letter) {
            node = node.sibling;
        }
        return node;
    }
}
```

### Code Explanation

The root's placeholder letter is never compared. Sibling lists contain one node per present outgoing letter. The walk helper returns the ending node or null, separating traversal from the endpoint check.

## 6. Detailed Dry Run

### 6.1 Input

insert("apple"), search("app"), startsWith("app"), insert("app"), search("app").

### 6.2 Initial State

The root has no children and is not terminal.

```mermaid
flowchart LR
    R((root)) --> A["a"]
    A --> P["ap"]
    P --> Q["app: terminal after insert"]
    Q --> L["appl"]
    L --> E["apple: terminal"]
```

### 6.3 Execution Trace

| Call | Path action | Endpoint status | Return |
| --- | --- | --- | --- |
| insert("apple") | Create a,p,p,l,e | apple is terminal | void |
| search("app") | Follow a,p,p | app exists without terminal mark | false |
| startsWith("app") | Follow a,p,p | The path exists | true |
| insert("app") | Reuse a,p,p | Mark app terminal | void |
| search("app") | Follow a,p,p | app is terminal | true |

### 6.4 Final State and Output

The query outputs are false, true, and true. Both apple and app are now stored.

## 7. Correctness Reasoning

Maintain that a path exists exactly for each prefix of an inserted word, and its ending node is terminal exactly when the prefix itself was inserted. The empty constructor establishes the invariant for nonempty strings. Insertion creates only the traversed prefixes and marks exactly its full ending node. Walking a query finds exactly the node representing its complete string if present. Therefore endpoint existence decides startsWith and endpoint terminal status decides search.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Empty structure | search("a"), startsWith("a") | false, false | No path. |
| Present prefix only | insert("apple"), search("app") | false | Prefix existence differs from membership. |
| Same first letter | insert("ab"), insert("ac"), search("ac") | true | Sibling lookup selects the correct letter. |
| Duplicate insertion | insert("x") twice, search("x") | true | Terminal remains set. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Look for exact and prefix search over a collection of inserted strings.

### 9.2 Problem-Solving Mental Model

Decide which state represents a shared prefix and what additional state distinguishes a complete word.

### 9.3 Key Insight to Remember

Reaching a node certifies a prefix. Its terminal flag certifies an exact word.

### 9.4 Common Mistakes and Pitfalls

Never infer exact membership solely from path existence, and reuse existing children when inserting.

### 9.5 Interviewer Expectations

Describe the invariant, the alphabet factor in lookup, and what new storage one insertion can allocate.

### 9.6 Pattern Transfer

The prefix structure can support autocomplete by enumerating terminal descendants, or wildcard lookup by exploring matching children.

### 9.7 Memory Hook

The path is the prefix and the mark is the word.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(1) construction, O(L) per operation.** An operation reads at most L letters, inspecting at most 26 sibling nodes per letter on the fixed alphabet.

### 10.2 Space Complexity

**O(P) retained, O(1) workspace per operation auxiliary.** P is the number of distinct inserted nonempty prefixes, with a single root in addition. Insert creates one node per previously missing prefix. **O(1) per operation output.** Search and startsWith return booleans and insert returns void.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
| --- | --- | --- |
| Time Complexity | O(1) construction, O(L) per operation | An operation reads at most L letters, inspecting at most 26 sibling nodes per letter on the fixed alphabet. |
| Auxiliary Space | O(P) retained, O(1) workspace per operation | P is the number of distinct inserted nonempty prefixes, with a single root in addition. Insert creates one node per previously missing prefix. |
| Output Space | O(1) per operation | Search and startsWith return booleans and insert returns void. |

## 11. Quick Revision Notes

- Pattern: trie with sparse children.
- The two queries differ only in the final terminal check.
- Insertion reuses shared prefix nodes.
- O(1) construction, O(L) per operation time, O(P) retained, O(1) workspace per operation auxiliary space.
- The path is the prefix and the mark is the word.

## 12. References

- [LeetCode 208 — Implement Trie (Prefix Tree)](https://leetcode.com/problems/implement-trie-prefix-tree/description/)
