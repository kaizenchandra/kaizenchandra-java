# LeetCode 139 — Word Break

## 1. Problem Statement

Return whether the whole string s can be partitioned into consecutive nonempty words from the dictionary. A word may be used repeatedly. The input strings and dictionary remain unchanged.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 139 |
| Difficulty | Medium |
| Primary Pattern | Dynamic Programming |
| Supporting Patterns | Trie; prefix reachability |
| Data Structures | Flat primitive trie and boolean DP array |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/word-break/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `"leetcode", ["leet","code"]` | `true` | Split into leet and code. |
| `"catsandog", ["cats","dog","sand","and","cat"]` | `false` | No dictionary path reaches the end of the string. |

### Constraints

- `1 <= s.length() <= 300`, and the dictionary has 1 through 1000 unique words.
- Word lengths are between 1 and 20, and all words and s use lowercase English letters.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

Every valid segmentation has a sequence of cut positions. Once a prefix can be segmented, only dictionary words starting at that boundary matter.

### 2.2 Pattern Recognition

A dictionary and reusable, consecutive choices imply DP over prefix boundaries. A trie can find all words from one starting position without slicing a substring at each trial length.

### 2.3 Optimal Strategy

Build a trie and mark `reachable[0]`. Visit positions in increasing order. From each reachable start, follow trie edges along the source until no edge exists or the input ends. Every terminal node marks its next index reachable.

### 2.4 Why This Approach?

Each reachable boundary is expanded once, and each successful walk is bounded by the maximum dictionary word length. Trie transitions cost constant time over the fixed alphabet.

## 3. Interview Explanation

I'll think of a segmentation as a path through boundaries in the string. Boundary zero is reachable without any chosen words. If another boundary is reachable, I'll look for dictionary words beginning there and mark the boundary after each matching word. I'll build a trie for the dictionary so I can follow the source characters directly. When I hit a terminal node, I've found a valid word and can extend the current prefix. When an edge is missing, no longer dictionary word can match from that position. Since all words are nonempty, every update goes forward, so processing boundaries in increasing order works. At the end I check whether the boundary after the whole string became reachable.

## 4. Step-by-Step Algorithm

1. Count dictionary characters to size a flat 26-way table. Insert the words and mark terminal nodes.
2. Allocate the prefix feasibility array and mark position zero.
3. For each reachable start, begin from the trie root and consume successive source letters.
4. Stop when an edge is absent. For each terminal node reached, mark the exclusive end as reachable.
5. Return the final source boundary's status.

## 5. Optimal Java Solution

```java
import java.util.List;

class Solution {
    public boolean wordBreak(String s, List<String> wordDict) {
        int capacity = 1;
        for (String word : wordDict) {
            capacity += word.length();
        }
        int[] children = new int[capacity * 26];
        boolean[] terminal = new boolean[capacity];
        int nodes = 1;
        for (String word : wordDict) {
            int node = 0;
            for (int i = 0; i < word.length(); i++) {
                int slot = 26 * node + word.charAt(i) - 'a';
                if (children[slot] == 0) {
                    children[slot] = nodes++;
                }
                node = children[slot];
            }
            terminal[node] = true;
        }

        boolean[] reachable = new boolean[s.length() + 1];
        reachable[0] = true;
        for (int start = 0; start < s.length(); start++) {
            if (!reachable[start]) {
                continue;
            }
            int node = 0;
            for (int end = start; end < s.length(); end++) {
                node = children[26 * node + s.charAt(end) - 'a'];
                if (node == 0) {
                    break;
                }
                if (terminal[node]) {
                    reachable[end + 1] = true;
                }
            }
        }
        return reachable[s.length()];
    }
}
```

### Code Explanation

Node zero is the root, while transition zero means no outgoing edge. Allocated children use positive IDs. The maximum node count is one plus total dictionary characters, and each word walk automatically stops within the bound on its length.

## 6. Detailed Dry Run

### 6.1 Input

`s = "catsanddog"`, `wordDict = ["cat","cats","and","sand","dog"]`.

### 6.2 Initial State

Only position 0 is reachable. Trie terminal words are exactly the five inputs.

```mermaid
flowchart LR
    A["Boundary 0"] -->|cat| B["3"]
    A -->|cats| C["4"]
    B -->|sand| D["7"]
    C -->|and| D
    D -->|dog| E["10"]
```

### 6.3 Execution Trace

| Reachable start | Terminal matches | Marked boundaries | End of walk |
| --- | --- | --- | --- |
| 0 | cat, cats | 3, 4 | Next letter a has no edge after cats. |
| 3 | sand | 7 | No d edge after sand. |
| 4 | and | 7 | No d edge after and. |
| 7 | dog | 10 | End of source. |

### 6.4 Final State and Output

Return true because boundary 10 is reachable by at least two valid earlier segmentations.

## 7. Correctness Reasoning

Boundary zero is reachable through the empty segmentation. Any update follows a complete dictionary word from a reachable boundary, so it certifies a legal longer prefix. Conversely, in any valid segmentation, each word starts at the prior cut, and that smaller index is processed before the word's end. The trie walk will find its terminal node and mark the next cut. By induction all cuts of any valid segmentation are discovered, including the final one.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Reuse allowed | `"appleapple", ["apple"]` | `true` | The same word is visited twice. |
| Unreachable suffix | `"aaaaab", ["a","aa"]` | `false` | Reachable intermediate cuts alone are insufficient. |
| Overlapping prefixes | `"cars", ["car","ca","rs"]` | `true` | A shorter terminal can be part of a successful split. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Word boundaries are unknown, and multiple dictionary matches can leave different reachable suffixes.

### 9.2 Problem-Solving Mental Model

Define reachable for a prefix independently of which sequence produced that prefix.

### 9.3 Key Insight to Remember

A terminal trie node exposes a new reachable cut, and a missing edge rules out every longer match from that start.

### 9.4 Common Mistakes and Pitfalls

Choosing only the longest matching word can miss a segmentation. Forgetting the empty-prefix base prevents all transitions.

### 9.5 Interviewer Expectations

Prove both directions of reachability and account for dictionary preprocessing.

### 9.6 Pattern Transfer

LeetCode 14 — Longest Common Prefix reasons about shared prefixes; a trie makes those shared paths explicit across a dictionary.

### 9.7 Memory Hook

From every reachable cut, walk the trie to find the next cuts.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(W + nL) worst case.** W is the total dictionary length, n is source length, and L is the maximum dictionary word length. Trie setup is O(26W); scan at most L letters from each reachable position.

### 10.2 Space Complexity

**O(W + n) auxiliary.** The fixed-alphabet trie allocates 26 transition slots per possible node. The prefix DP has n+1 entries. **O(1) output.** Return feasibility.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(W + nL) worst case | W is the total dictionary length, n is source length, and L is the maximum dictionary word length. Trie setup is O(26W); scan at most L letters from each reachable position. |
| Auxiliary Space | O(W + n) | The fixed-alphabet trie allocates 26 transition slots per possible node. The prefix DP has n+1 entries. |
| Output Space | O(1) | Return feasibility. |

## 11. Quick Revision Notes

- Pattern and state — prefix DP over trie matches.
- Invariant — each true boundary has a valid complete segmentation before it.
- Boundary — words can be reused, and terminal nodes can have children.
- Pitfall — keep walking after a terminal to find longer options.
- Time O(W + nL) worst case. Auxiliary space O(W + n).
- From every reachable cut, walk the trie to find the next cuts.

## 12. References

- [LeetCode 139 — Word Break](https://leetcode.com/problems/word-break/description/)
