# LeetCode 140 — Word Break II

## 1. Problem Statement

Insert spaces into s to produce every sentence whose words all belong to wordDict. Consume s exactly in its original character order. A dictionary word can be used repeatedly, and the sentences may be returned in any order. Return an empty list when no segmentation is possible.

### Problem Information

| Attribute | Details |
| --- | --- |
| LeetCode Number | 140 |
| Difficulty | Hard |
| Primary Pattern | Backtracking |
| Supporting Patterns | Trie, suffix-feasibility dynamic programming |
| Data Structures | Dictionary trie, viable end lists, sentence builder |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/word-break-ii/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| s = "catsanddog", wordDict = ["cat","cats","and","sand","dog"] | ["cat sand dog","cats and dog"] | Two valid first cuts lead to complete sentences. |
| s = "aaaa", wordDict = ["a","aa"] | ["a a a a","a a aa","a aa a","aa a a","aa aa"] | A word may be reused at multiple positions. |

### Constraints

- 1 ≤ s.length ≤ 20, 1 ≤ wordDict.size ≤ 1000, and 1 ≤ word length ≤ 10.
- The text and dictionary use lowercase English letters. Dictionary entries are unique, and the generated answer length is bounded by 100,000.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

Every dictionary match is an edge from its start to its exclusive end. A sentence is a path from index zero to n. A suffix-feasibility pass can remove edges that could never appear in an answer.

### 2.2 Pattern Recognition

Enumerating all segmentations suggests backtracking, but suffix feasibility repeats across many partial sentences. Compute that feasibility once on the index DAG.

### 2.3 Optimal Strategy

Insert words into a trie. Work backwards through starts and store ends only for terminal trie paths whose suffix is segmentable. Treat the empty suffix as feasible. Enumerate from zero using only the saved edges, append the selected word to a shared builder, recurse, and undo the append.

### 2.4 Why This Approach?

The prepass scans each suffix against the trie once. Every enumerated branch now reaches at least one completed sentence, so reconstruction is output-sensitive.

## 3. Interview Explanation

I would model the text positions as a directed acyclic graph. An edge goes from a start position to an end position when the characters in between form a dictionary word. A completed sentence is a path from zero to the end of the string. I would build a trie to find those word matches without allocating substrings. Then I process positions from right to left, keeping only edges whose destination already has a feasible segmentation. The empty suffix is the base case. Finally I backtrack through these kept edges, appending a word and any space to a shared builder, recording a sentence at the end, and restoring the old builder length. Since every explored partial sentence has a valid completion, the enumeration work is tied to the actual output size.

## 4. Step-by-Step Algorithm

1. Insert every dictionary word into the trie and mark its endpoint terminal.
2. Mark the empty suffix feasible using an empty end list at index n.
3. For each start in descending order, walk trie edges forward through s until an edge is absent.
4. Store terminal end positions whose suffix is already feasible, or leave the start unreachable when none qualifies.
5. If position zero is viable, DFS over stored ends. Append the word and any separating space, recurse, and restore the builder length after returning.

## 5. Optimal Java Solution

```java
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

class Solution {
    private static final class Node {
        private final Node[] children = new Node[26];
        private boolean terminal;
    }

    public List<String> wordBreak(String s, List<String> wordDict) {
        Node root = new Node();
        for (String word : wordDict) {
            Node node = root;
            for (int index = 0; index < word.length(); index++) {
                int letter = word.charAt(index) - 'a';
                if (node.children[letter] == null) {
                    node.children[letter] = new Node();
                }
                node = node.children[letter];
            }
            node.terminal = true;
        }

        int n = s.length();
        int[][] ends = new int[n + 1][];
        ends[n] = new int[0];
        int[] buffer = new int[n];
        for (int start = n - 1; start >= 0; start--) {
            Node node = root;
            int size = 0;
            for (int stop = start; stop < n; stop++) {
                node = node.children[s.charAt(stop) - 'a'];
                if (node == null) {
                    break;
                }
                if (node.terminal && ends[stop + 1] != null) {
                    buffer[size++] = stop + 1;
                }
            }
            if (size > 0) {
                ends[start] = Arrays.copyOf(buffer, size);
            }
        }

        List<String> result = new ArrayList<>();
        if (ends[0] != null) {
            collect(s, ends, 0, new StringBuilder(2 * n - 1), result);
        }
        return result;
    }

    private void collect(String s, int[][] ends, int start, StringBuilder sentence,
                         List<String> result) {
        if (start == s.length()) {
            result.add(sentence.toString());
            return;
        }
        int previousLength = sentence.length();
        for (int end : ends[start]) {
            if (previousLength > 0) {
                sentence.append(' ');
            }
            sentence.append(s, start, end);
            collect(s, ends, end, sentence, result);
            sentence.setLength(previousLength);
        }
    }
}
```

### Code Explanation

A null array means no viable segmentation at that index, while the empty array at the end is the successful base case. A reusable buffer collects candidate ends before they are copied into their final row.

## 6. Detailed Dry Run

### 6.1 Input

s = "catsanddog", wordDict = ["cat","cats","and","sand","dog"].

### 6.2 Initial State

Trie contains the five words and only suffix 10 is marked feasible.

```mermaid
flowchart LR
    S["0"] -->|cat| A["3"]
    S -->|cats| B["4"]
    A -->|sand| C["7"]
    B -->|and| C
    C -->|dog| T["10"]
```

### 6.3 Execution Trace

| Stage | Position | Viable outgoing end or action |
| --- | --- | --- |
| Backward prepass | 7 | 10 via dog |
| Backward prepass | 4 | 7 via and |
| Backward prepass | 3 | 7 via sand |
| Backward prepass | 0 | 3 via cat, 4 via cats |
| DFS branch | 0→3→7→10 | Append "cat sand dog" |
| DFS branch | 0→4→7→10 | Append "cats and dog" |

### 6.4 Final State and Output

Return ["cat sand dog","cats and dog"]. Starts not listed in the trace have no viable edge.

## 7. Correctness Reasoning

An edge is a dictionary match precisely when its trie walk reaches a terminal. In reverse position order, every such destination is already known to be feasible or unreachable. A start is feasible exactly when it can take an edge to a feasible suffix, with n as the successful base. Hence the stored edges are exactly the dictionary choices that can reach the end. The DFS traverses each path from zero to n once because its next-end indices are unique and always increase. Each path consumes every character in order and yields a valid sentence. Any valid sentence determines one retained edge at each word boundary, so it appears in the output.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Single word | "a", ["a"] | ["a"] | No space needed. |
| No solution | "catsandog", ["cats","dog","sand","and","cat"] | [] | Viability rejects the start. |
| Reused words | "aaaa", ["a","aa"] | Five valid sentences | Reuse and overlapping prefixes. |
| Prefix conflict | "catsanddog", ["cat","cats","and","sand","dog"] | Two valid sentences | Both starting cuts must be explored. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Look for all word splits with repeating suffix subproblems and an output potentially larger than input.

### 9.2 Problem-Solving Mental Model

Separate which suffixes can finish from enumerating every valid preceding word sequence.

### 9.3 Key Insight to Remember

Retain a dictionary edge only if its destination can finish the sentence.

### 9.4 Common Mistakes and Pitfalls

Do not memoize a single sentence per suffix, omit required spaces, or leave the builder changed after backtracking.

### 9.5 Interviewer Expectations

Explain DAG reachability, pruning, and output-sensitive time rather than claiming polynomial enumeration independent of result size.

### 9.6 Pattern Transfer

A feasibility prepass can prune output enumeration in other acyclic segmentation or path problems that share suffix states.

### 9.7 Memory Hook

Prove every suffix can finish before enumerating its paths.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(T+nL+B).** Insert T dictionary characters and scan at most maxWordLength L characters from each of n starts. For nonempty output, enumeration visits only prefixes that reach a sentence, so shared builder work and copies are bounded by B total returned characters.

### 10.2 Space Complexity

**O(T+nL+n) auxiliary.** Trie has O(T) storage, the viable split edges use O(nL), and builder and recursion use O(n) workspace. **O(B) output.** The returned strings contain B total characters, including spaces.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
| --- | --- | --- |
| Time Complexity | O(T+nL+B) | Insert T dictionary characters and scan at most maxWordLength L characters from each of n starts. For nonempty output, enumeration visits only prefixes that reach a sentence, so shared builder work and copies are bounded by B total returned characters. |
| Auxiliary Space | O(T+nL+n) | Trie has O(T) storage, the viable split edges use O(nL), and builder and recursion use O(n) workspace. |
| Output Space | O(B) | The returned strings contain B total characters, including spaces. |

## 11. Quick Revision Notes

- Pattern: suffix viability plus trie-guided backtracking.
- A null edge list marks an unreachable suffix.
- Enumerate only branches that can produce complete output.
- O(T+nL+B) time, O(T+nL+n) auxiliary space.
- Prove every suffix can finish before enumerating its paths.

## 12. References

- [LeetCode 140 — Word Break II](https://leetcode.com/problems/word-break-ii/description/)
