# Problem 120: No Prefix Set

## 1. Problem overview

| Attribute | Details |
|---|---|
| Problem number | 120 |
| Platform | HackerRank |
| Problem title | No Prefix Set |
| Difficulty | Hard |
| Category | Tries |
| Primary pattern | Online bidirectional prefix detection |
| Secondary patterns | String indexing, sparse child storage |
| Data structures | Array-backed trie with terminal flags |
| Programming language | Java |
| Java compatibility | Java 17 target, tested on Java 8, 17 and 21 |
| Optimal time complexity | O(L) |
| Auxiliary space complexity | O(L) |
| Problem URL | [Official challenge](https://www.hackerrank.com/challenges/no-prefix-set/problem) |
| Verification status | Verified |

## 2. Problem statement

Read words in order. A set is bad if an earlier word is a prefix of the current word or the current word is a prefix of an earlier word. Equal words are a conflict. Report the first word that makes the set bad, or confirm the set is good.

## 3. Constraints

There are 1–100,000 nonempty words of length at most 60, containing only a through j. The total number L of characters can be several million, so the trie stores only existing edges.

## 4. Input and output format

### Input format

Read n and then n words, one per line.

### Output format

Print GOOD SET alone, or BAD SET followed by the first conflicting word on the next line. The method returns void.

### Function signature

```java
public static void noPrefix(List<String> words)
```

### Sample input

Official sample.

```text
7
aab
defgab
abcde
aabcde
cedaaa
bbbbbbbbbb
jabjjjad
```

### Sample output

```text
BAD SET
aabcde
```

### Sample explanation

The first three words have no conflict. The next word aabcde extends the earlier aab, so report aabcde immediately.

## 5. Interview explanation

A trie gives me the first offending word while preserving input order. As I walk a new word, reaching a terminal before I finish means an earlier word is a prefix of this one. When I finish, if the node is already terminal I found a duplicate. If it has children, this new word is a prefix of an earlier longer word. Only if all those checks pass do I mark the node terminal. I store the existing children as sibling chains in arrays. There can be at most ten outgoing letters, so a lookup is bounded while memory remains proportional to existing trie nodes. Because I stop at the first conflict, the trie before each insertion contains only accepted words. That invariant explains why children at the endpoint imply a prior longer word.

## 6. Algorithmic intuition and pattern recognition

Prefixes of a word are exactly the ancestors on its trie path. A terminal ancestor signals one direction of conflict, and descendants under the endpoint signal the other.

## 7. Approach 1 — Brute-force solution

### Intuition

For each word compare it with all earlier words in both directions.

### Algorithm

1. Visit words in arrival order.
2. For each pair involving the current word, check both prefix orientations.
3. Stop at the first offending current word.

### Pseudocode

```text
for i in input order:
    for each j < i:
        if prefix(words[i], words[j]) or prefix(words[j], words[i]): report words[i]
print GOOD SET
```

### Complexity

Time O(n²W). Auxiliary space O(1).

### Limitations

Long shared prefixes make each pair comparison expensive, and the number of pairs grows quadratically.

## 8. Approach 2 — Improved solution

Maintain a TreeSet of prior words. Check the lexicographic floor and ceiling around each new word for prefix conflicts.

Time O(nW log(n+1)). Auxiliary space O(n). On a prefix-free set, any shorter prior prefix is the closest predecessor, and a longer extension is at the first equal-or-greater position. The trie avoids repeated prefix comparisons and documents both cases directly.

## 9. Approach 3 — Optimal solution

### 9.1 Core insight

Before inserting any terminal, identify earlier terminals along the path, equality at the endpoint, and existing suffix branches from the endpoint.

### 9.2 Algorithm

1. Start with an empty trie root.
2. For each word traverse matching edges, checking the current node before following each letter.
3. At the endpoint reject a terminal or any child.
4. Mark an accepted endpoint terminal, or print the first failure and exit.

### 9.3 Data structure selection

Parallel arrays store each node's outgoing-list head, next sibling, edge label, and terminal state. Zero is the missing link and one is the root.

### 9.4 Pseudocode

```text
for word in input order:
    node = root
    for c in word:
        if node.terminal: report bad word and stop
        node = child(node,c), creating if absent
    if node.terminal or node.hasChildren: report bad word and stop
    node.terminal = true
print GOOD SET
```

### 9.5 Algorithm visualization

```mermaid
flowchart TD
    A[Read next word] --> B[Traverse its trie path]
    B --> C{Earlier terminal before word ends?}
    C -->|Yes| F[Report BAD SET and current word]
    C -->|No| D{Endpoint terminal or has children?}
    D -->|Yes| F
    D -->|No| E[Mark endpoint terminal]
    E --> G{More words?}
    G -->|Yes| A
    G -->|No| H[Print GOOD SET]
```

## 10. Optimal Java code solution

Replace the supplied `Result` class with the class below. Put its imports with the starter imports and retain the supplied driver.

```java
import java.util.*;

class Result {
    public static void noPrefix(List<String> words) {
        Trie trie = new Trie();
        for (String word : words) {
            if (!trie.insert(word)) {
                System.out.println("BAD SET");
                System.out.println(word);
                return;
            }
        }
        System.out.println("GOOD SET");
    }

    private static class Trie {
        private int[] firstChild = new int[16];
        private int[] nextSibling = new int[16];
        private byte[] label = new byte[16];
        private boolean[] terminal = new boolean[16];
        private int nodes = 1;

        boolean insert(String word) {
            int node = 1;
            for (int i = 0; i < word.length(); i++) {
                if (terminal[node]) {
                    return false;
                }
                byte letter = (byte) word.charAt(i);
                int child = firstChild[node];
                while (child != 0 && label[child] != letter) {
                    child = nextSibling[child];
                }
                if (child == 0) {
                    child = ++nodes;
                    if (child == label.length) {
                        int capacity = label.length * 2;
                        firstChild = Arrays.copyOf(firstChild, capacity);
                        nextSibling = Arrays.copyOf(nextSibling, capacity);
                        label = Arrays.copyOf(label, capacity);
                        terminal = Arrays.copyOf(terminal, capacity);
                    }
                    label[child] = letter;
                    nextSibling[child] = firstChild[node];
                    firstChild[node] = child;
                }
                node = child;
            }
            if (terminal[node] || firstChild[node] != 0) {
                return false;
            }
            terminal[node] = true;
            return true;
        }
    }
}
```

## 11. Code walkthrough

- The root uses index one so zero can represent a missing link everywhere.
- Searching a node's children checks at most ten sibling labels.
- The array resize grows all four structures together, preserving node indices.

## 12. Detailed dry run

### Input

```text
4
abcd
bca
ab
bcb
```

### Initial state

Only the trie root exists and no word is terminal.

### Step-by-step execution

| Step | Current element/state | Operation | Updated state | Result |
|---:|---|---|---|---|
| 1 | abcd | Create path and mark endpoint | Terminal abcd | Accepted |
| 2 | bca | Create a separate branch | Terminals abcd, bca | Accepted |
| 3 | ab | Traverse existing a→b path | Endpoint has a child c | BAD SET ab |
| 4 | bcb | Stop at first failure | Never inserted | Unchanged |

### Final output

```text
BAD SET
ab
```

## 13. Proof of correctness

Before examining a word, the trie contains precisely the paths ending in previously accepted words. Encountering a terminal before the endpoint means a proper earlier prefix. A terminal endpoint means equality. A child of the endpoint lies on some previously inserted path to a terminal, so the new word is a proper prefix of an earlier one. If none occurs, no earlier word is comparable by prefix and marking the word preserves a good set. Processing in original order reports the first failure.

## 14. Time and space complexity analysis

### Time complexity

n counts words, W is maximum word length, and L is total characters. Each inspected trie edge search has at most ten comparisons, and geometric resizing costs O(L) amortized in total. Thus time is O(L), with possible early exit.

### Space complexity

The trie allocates O(L) node slots in the worst case, using a constant number of arrays. Caller-owned input and the written output are separate.

### Approach comparison

| Approach | Time | Auxiliary space | Trade-off |
|---|---|---|---|
| Baseline | O(n²W) | O(1) | Checks both prefix directions explicitly |
| Lexicographic neighbors | O(nW log(n+1)) | O(n) | Compact alternative with ordered comparisons |
| Recommended | O(L) | O(L) | Finds the earliest conflict without sorting input |

## 15. Edge cases and boundary conditions

- A single input word is always a good set.
- Duplicates cause an endpoint-terminal conflict.
- A later shorter word can fail even though no ancestor terminal was found during traversal.

## 16. Test cases and expected results

The fixtures below ran locally on all three Java runtimes. Input and output cells preserve line order.

| Test case | Input | Expected output | Purpose | Verification |
|---|---|---|---|---|
| TC01 | 7<br>aab<br>defgab<br>abcde<br>aabcde<br>cedaaa<br>bbbbbbbbbb<br>jabjjjad | BAD SET<br>aabcde | Official sample | TESTED |
| TC02 | 4<br>aab<br>aac<br>aacghgh<br>aabghgh | BAD SET<br>aacghgh | Official sample | TESTED |
| TC03 | 1<br>a | GOOD SET | Single word | TESTED |
| TC04 | 3<br>abc<br>abj<br>abc | BAD SET<br>abc | Duplicate word | TESTED |
| TC05 | 3<br>aab<br>aac<br>aad | GOOD SET | Shared prefix with no nesting | TESTED |
| TC06 | 4<br>abcd<br>bca<br>ab<br>bcb | BAD SET<br>ab | Detailed dry run | TESTED |
| TC07 | Maximum words, all same length (generated) | GOOD SET | Maximum words, all same length | TESTED |

## 17. Common mistakes and interview pitfalls

- Checking only for an earlier shorter word misses a new shorter prefix.
- Sorting first can identify that a conflict exists but loses the earliest offending input position.
- Returning GOOD SET after the first successful insertion ignores later words.

## 18. Interview follow-up questions and answers

- **Could you support deletions?** Track how many active terminals lie beneath nodes, clear deleted terminals and prune dead paths.
- **Why does endpoint child presence suffice?** All children before any failing insertion are on paths of accepted words, so some longer word ends below.
- **What changes with a large alphabet?** Replace sibling scans with hash maps or ordered edge lookups when branching is large.

## 19. Key takeaways and revision notes

For online prefix validation, check terminal ancestors and terminal or branching endpoints.

- Time O(L).
- Auxiliary space O(L).

## 20. References and validation status

- Official specification and Java starter. [HackerRank — No Prefix Set](https://www.hackerrank.com/challenges/no-prefix-set/problem)
- **VERIFIED**. The public statement and Java submission contract agree for the implemented behavior.
- **COMPILED**. JDK 17 compiled the code in Java 8 and Java 17 release modes.
- **TESTED**. 2 official sample fixture(s), 3 additional fixture(s), the dry run and 1 stress or numeric-width fixture(s) passed on each of Java 8, 17 and 21.
- **DIFFERENTIAL_TESTED**. 100 generated comparisons passed on each JVM with seed 1729. The reference used pairwise comparison of every new word against all earlier words.
- HackerRank acceptance **UNVERIFIED**. No platform submission was made.
