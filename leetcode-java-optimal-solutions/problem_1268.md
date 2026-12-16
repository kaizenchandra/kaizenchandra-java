# LeetCode 1268 — Search Suggestions System

## 1. Problem Statement

After each character of searchWord is typed, return up to three products starting with the current prefix. Choose the lexicographically smallest matching products. Return a list for each prefix, including empty lists when no product matches, and leave products unchanged.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 1268 |
| Difficulty | Medium |
| Primary Pattern | Trie |
| Supporting Patterns | Lexicographic order, bounded prefix summaries |
| Data Structures | Trie with top-three references |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/search-suggestions-system/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `products=[mobile,mouse,moneypot,monitor,mousepad], searchWord="mouse"` | `[[mobile,moneypot,monitor],[mobile,moneypot,monitor],[mouse,mousepad],[mouse,mousepad],[mouse,mousepad]]` | Prefixes mo and mou have different groups. |
| `products=[bags,baggage], searchWord="z"` | `[[]]` | No matching prefix. |

### Constraints

- There are 1 through 1000 distinct products. Individual product lengths are 1 through 3000 and their total length is at most 20,000.
- Search length is 1 through 1000. All strings use lowercase English letters.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

In lexicographic order, a word at a trie node precedes every descendant, and a child's entire subtree precedes every later sibling subtree.

### 2.2 Pattern Recognition

The query visits successive prefixes of one word, so a trie lets each new character advance in constant time after preprocessing.

### 2.3 Optimal Strategy

Build the trie and remember nodes in creation order. Process them in reverse creation order to compute summaries from children. Take the terminal word first, then children's cached suggestions in alphabetic order, stopping at three.

### 2.4 Why This Approach?

Children are always created after their parent. The reverse list supplies a stack-safe postorder dependency order even with 3000-character products.

## 3. Interview Explanation

I would build a trie of the products, then cache the smallest three product names for each node. Lexicographic order gives a simple way to combine results. If a product ends at the node, it is first because it is a prefix of every descendant. Then I visit child letters from a through z, taking their cached lists until I have three names. I process the nodes in reverse creation order, so each child's summary already exists. Once the trie is prepared, each typed character moves to one child and I copy its cached suggestions into the answer. If a prefix does not match, every later prefix also fails. With a fixed alphabet and three suggestions per prefix, this takes linear time in the total input characters.

## 4. Step-by-Step Algorithm

1. Insert every product, recording newly created nodes in order and storing its reference at the terminal.
2. Scan nodes in reverse creation order. Add the terminal if present and then child summaries in alphabetic order until three products are stored.
3. Walk the search word through the trie. Append a copy of the current summary for each matching prefix or an empty list after losing the path.
4. Return the lists in typing order.

## 5. Optimal Java Solution

```java
import java.util.ArrayList;
import java.util.List;

class Solution {
    private static class Node {
        final Node[] children = new Node[26];
        final String[] suggestions = new String[3];
        String terminal;
        int size;
    }

    public List<List<String>> suggestedProducts(String[] products, String searchWord) {
        Node root = new Node();
        List<Node> created = new ArrayList<>();
        created.add(root);
        for (String product : products) {
            Node node = root;
            for (int i = 0; i < product.length(); i++) {
                int letter = product.charAt(i) - 'a';
                if (node.children[letter] == null) {
                    node.children[letter] = new Node();
                    created.add(node.children[letter]);
                }
                node = node.children[letter];
            }
            node.terminal = product;
        }

        for (int i = created.size() - 1; i >= 0; i--) {
            Node node = created.get(i);
            if (node.terminal != null) {
                node.suggestions[node.size++] = node.terminal;
            }
            for (int letter = 0; letter < 26 && node.size < 3; letter++) {
                Node child = node.children[letter];
                if (child != null) {
                    for (int j = 0; j < child.size && node.size < 3; j++) {
                        node.suggestions[node.size++] = child.suggestions[j];
                    }
                }
            }
        }

        List<List<String>> result = new ArrayList<>(searchWord.length());
        Node node = root;
        for (int i = 0; i < searchWord.length(); i++) {
            if (node != null) {
                node = node.children[searchWord.charAt(i) - 'a'];
            }
            if (node == null) {
                result.add(List.of());
            } else {
                List<String> matches = new ArrayList<>(node.size);
                for (int j = 0; j < node.size; j++) {
                    matches.add(node.suggestions[j]);
                }
                result.add(matches);
            }
        }
        return result;
    }
}
```

### Code Explanation

Each summary is a consecutive prefix of that node's full lexicographic list. Child lists need at most three entries because the parent cannot consume more.

## 6. Detailed Dry Run

### 6.1 Input

`products=[bags,baggage,banner,box,cloths], searchWord="bags"`.

### 6.2 Initial State

All trie nodes have cached sorted summaries.

```mermaid
flowchart TD
    A["Prefix ba"] --> B["Prefix bag: baggage, bags"]
    A --> C["Prefix ban: banner"]
    B --> D["Prefix bags: terminal bags"]
```

### 6.3 Execution Trace

| Prefix | Cached matches returned | Reason |
| --- | --- | --- |
| b | baggage,bags,banner | First three b products |
| ba | baggage,bags,banner | All three share ba |
| bag | baggage,bags | banner diverges |
| bags | bags | Terminal only |

### 6.4 Final State and Output

Return `[[baggage,bags,banner],[baggage,bags,banner],[baggage,bags],[bags]]`.

## 7. Correctness Reasoning

Every child subtree corresponds to names with one specific next letter. The full sorted list at a node is its optional terminal followed by the sorted child lists in alphabet order. Taking the first three of that concatenation requires only the first three from any individual child. Reverse creation order computes every child summary before its parent, proving cache correctness. A search prefix reaches exactly its trie subtree, and a missing edge implies no longer extension can match.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Missing first character | `[bags,baggage], "z"` | `[[]]` | Trie path absent. |
| Terminal before extension | `[app,apple], "app"` | `[[app,apple],[app,apple],[app,apple]]` | A word precedes extensions. |
| Prefix extends beyond product | `[a], "ab"` | `[[a],[]]` | Empty suffix after miss. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Repeated prefix queries benefit from trie navigation and bounded cached output.

### 9.2 Problem-Solving Mental Model

Construct each node's answer using lexicographically disjoint child groups.

### 9.3 Key Insight to Remember

Take the terminal before child branches and stop after three references.

### 9.4 Common Mistakes and Pitfalls

Iterate child letters in alphabetic order and return an entry even after a missing prefix.

### 9.5 Interviewer Expectations

Explain why only three suggestions per child suffice and why reverse creation order is valid.

### 9.6 Pattern Transfer

Implement Trie (208) provides the same prefix structure without the top-three summary.

### 9.7 Memory Hook

Cache terminal-first, alphabetic top threes bottom-up.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(S+q).** S is the total product length and q the search word length. Each trie node inspects a fixed alphabet and collects at most three references. The query follows one trie edge per character.

### 10.2 Space Complexity

**O(S) auxiliary.** The trie and reverse creation order use O(S) nodes and references for a fixed alphabet. **O(q) output.** One list of at most three string references per search prefix.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(S+q) | S is the total product length and q the search word length. Each trie node inspects a fixed alphabet and collects at most three references. The query follows one trie edge per character. |
| Auxiliary Space | O(S) | The trie and reverse creation order use O(S) nodes and references for a fixed alphabet. |
| Output Space | O(q) | One list of at most three string references per search prefix. |

## 11. Quick Revision Notes

- Pattern is trie with bounded lexicographic summaries.
- After a missing edge, all subsequent prefixes return empty lists.
- Time O(S+q). Auxiliary space O(S).
- Cache terminal-first, alphabetic top threes bottom-up.

## 12. References

- [LeetCode 1268 — Search Suggestions System](https://leetcode.com/problems/search-suggestions-system/description/)
