# LeetCode 127 — Word Ladder

## 1. Problem Statement

Transform `beginWord` into `endWord` by changing exactly one character per step. Every word after the start must belong to the dictionary. Return the number of words, including both endpoints, in a shortest sequence, or zero when no valid sequence exists. The supplied list stays unchanged.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 127 |
| Difficulty | Hard |
| Primary Pattern | Bidirectional Breadth-First Search |
| Supporting Patterns | Hashing; bit encoding |
| Data Structures | Hash sets of packed word codes |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/word-ladder/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `"hit", "cog", ["hot","dot","dog","lot","log","cog"]` | `5` | One shortest route is hit → hot → dot → dog → cog. |
| `"hit", "cog", ["hot","dot","dog","lot","log"]` | `0` | The final word must be a dictionary entry. |

### Constraints

- All words have the same length L, with `1 <= L <= 10`, and contain lowercase English letters.
- There are 1 through 5000 unique dictionary entries. The start and end differ. Five bits per character fit all L positions in a long.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

These are shortest paths in an undirected graph with unit-weight edges. Two simultaneous BFS waves can close the distance sooner than a full traversal from one end.

### 2.2 Pattern Recognition

“One character at a time” supplies local edges and “shortest sequence” supplies BFS. Small word length and a fixed alphabet let each possible neighbor be encoded by changing just five bits.

### 2.3 Optimal Strategy

Encode every word in a long. Maintain a frontier from each endpoint and a shared set of unassigned dictionary codes. Expand the smaller frontier one full layer at a time. A generated code in the opposite frontier joins the paths.

### 2.4 Why This Approach?

Neighbors are generated on demand, avoiding comparisons between every pair of dictionary entries. A shared unseen set prevents repeated expansions, and numeric encodings avoid allocating a string for each probe.

## 3. Interview Explanation

I'll model words as vertices with an edge when they differ at one position. Since every edge costs one step, BFS gives the shortest route. I can run it from both ends and expand whichever current frontier is smaller. For each word, I try each replacement letter at each position. The words are at most ten lowercase letters, so I can encode a word in a long with five bits per position and change one position without creating a new string. On each probe I first check whether it reaches the opposite frontier. If it doesn't, I add the word only if it's still unseen. Each expansion changes one side's distance by one, so the first connection gives the shortest length, including the endpoints.

## 4. Step-by-Step Algorithm

1. Encode all dictionary words and return zero if the encoded end is absent. Remove both endpoints from the unseen set.
2. Initialize each frontier with one endpoint and set the combined word count to 1.
3. Choose the smaller frontier, swapping the frontier references if necessary.
4. For each current word and each packed position, clear that position and generate all 25 alternative codes.
5. If a code occurs in the opposite frontier, return the combined count plus 1. Otherwise remove the code from unseen and enqueue it only when removal succeeds.
6. Replace the expanded frontier with the generated set, increment the combined count, and repeat. If a frontier empties, return zero.

## 5. Optimal Java Solution

```java
import java.util.HashSet;
import java.util.List;
import java.util.Set;

class Solution {
    public int ladderLength(String beginWord, String endWord, List<String> wordList) {
        Set<Long> unseen = new HashSet<>();
        for (String word : wordList) {
            unseen.add(encode(word));
        }

        long begin = encode(beginWord);
        long end = encode(endWord);
        if (!unseen.remove(end)) {
            return 0;
        }
        unseen.remove(begin);

        Set<Long> frontier = new HashSet<>();
        Set<Long> opposite = new HashSet<>();
        frontier.add(begin);
        opposite.add(end);
        int length = 1;
        int wordLength = beginWord.length();

        while (!frontier.isEmpty() && !opposite.isEmpty()) {
            if (frontier.size() > opposite.size()) {
                Set<Long> swap = frontier;
                frontier = opposite;
                opposite = swap;
            }
            Set<Long> next = new HashSet<>();

            for (long word : frontier) {
                for (int pos = 0; pos < wordLength; pos++) {
                    int shift = 5 * pos;
                    long original = (word >>> shift) & 31L;
                    long cleared = word & ~(31L << shift);
                    for (long letter = 0; letter < 26; letter++) {
                        if (letter == original) {
                            continue;
                        }
                        long candidate = cleared | (letter << shift);
                        if (opposite.contains(candidate)) {
                            return length + 1;
                        }
                        if (unseen.remove(candidate)) {
                            next.add(candidate);
                        }
                    }
                }
            }
            frontier = next;
            length++;
        }
        return 0;
    }

    private long encode(String word) {
        long code = 0;
        for (int i = 0; i < word.length(); i++) {
            code |= (long) (word.charAt(i) - 'a') << (5 * i);
        }
        return code;
    }
}
```

### Code Explanation

All codes have the same logical length, so an a stored as zero creates no ambiguity. `length` equals 1 plus the depths of the two current frontiers. When an edge joins them, one additional word is needed.

## 6. Detailed Dry Run

### 6.1 Input

`beginWord = "hit", endWord = "cog", wordList = ["hot","dot","dog","lot","log","cog"]`.

### 6.2 Initial State

Frontiers `{hit}` and `{cog}`, unseen `{hot,dot,dog,lot,log}`, length 1. Codes are displayed as words.

```mermaid
flowchart LR
    A["hit"] --- B["hot"]
    B --- C["dot"]
    B --- D["lot"]
    C --- E["dog"]
    D --- F["log"]
    E --- G["cog"]
    F --- G
```

### 6.3 Execution Trace

| Length before | Current frontier | Opposite frontier | New frontier or join |
| --- | --- | --- | --- |
| 1 | `{hit}` | `{cog}` | `{hot}` |
| 2 | `{hot}` | `{cog}` | `{dot,lot}` |
| 3 | `{cog}` after swap | `{dot,lot}` | `{dog,log}` |
| 4 | `{dog,log}` | `{dot,lot}` | Join dog to dot, or log to lot. |

### 6.4 Final State and Output

Return 5. The two BFS arms join with one transformation, and the sequence includes both starting endpoints.

## 7. Correctness Reasoning

Each side expands a complete BFS layer, and all earlier layers of that side have already probed their neighbors. Before a join, the discovered regions are disjoint. An edge from a frontier to the other side's already expanded interior could not newly appear: the interior vertex would previously have checked that edge, either discovering the then-unseen endpoint or joining the opposite frontier while it was active. Thus a first joining edge can be detected by checking the opposite frontier before deleting from unseen. With current depths d₁ and d₂, the first joining edge gives d₁+d₂+1 edges. Any shorter path would already cross the discovered regions, because every path of at most d₁+d₂ edges has a vertex within the two explored radii. Swapping expansion sides changes their depths while preserving this argument. If expansion runs out, the start and end lie in disconnected regions.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| One transformation | `"a","c",["a","b","c"]` | `2` | Direct edge and the start included in the list. |
| End missing | `"a","c",["b"]` | `0` | Immediate rejection. |
| Disconnected | `"aa","bb",["bb","cc"]` | `0` | Both endpoints exist as vertices but no path connects them. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

The graph is implicit, edges have unit weight, and both endpoints are known.

### 9.2 Problem-Solving Mental Model

Count complete layers from either side and ask how to generate a neighbor without materializing the graph.

### 9.3 Key Insight to Remember

An edge between the two current layers closes a shortest path.

### 9.4 Common Mistakes and Pitfalls

Checking only unseen before the opposite frontier misses joins because frontier words were removed from unseen. Returning the edge count undercounts the requested words.

### 9.5 Interviewer Expectations

Justify whole-layer expansion, the word count convention, and the cost of neighbor generation.

### 9.6 Pattern Transfer

Bidirectional BFS applies to other reversible one-step transformations, such as changing one symbol in a constrained genetic sequence.

### 9.7 Memory Hook

Grow the smaller wave until a one-letter edge joins them.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**Expected O(N L A).** N is the dictionary size plus the start, L is the common length, and A = 26. Encoding costs O(NL). At most N vertices generate (A−1)L neighbors each. Packed-code updates use constant work and hash lookups assume good dispersion and amortized resizing.

### 10.2 Space Complexity

**O(N) auxiliary.** The unseen set and two frontier sets hold O(N) packed keys and references. Word codes fit one long at the verified length. **O(1) output.** The answer is a sequence length.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | Expected O(N L A) | N is the dictionary size plus the start, L is the common length, and A = 26. Encoding costs O(NL). At most N vertices generate (A−1)L neighbors each. Packed-code updates use constant work and hash lookups assume good dispersion and amortized resizing. |
| Auxiliary Space | O(N) | The unseen set and two frontier sets hold O(N) packed keys and references. Word codes fit one long at the verified length. |
| Output Space | O(1) | The answer is a sequence length. |

## 11. Quick Revision Notes

- Pattern and state — two BFS frontiers and shared unseen codes.
- Invariant — each frontier has one known distance from its own endpoint.
- Boundary — the final word must be in the dictionary.
- Pitfall — test the opposite wave before removing unseen words.
- Time Expected O(N L A). Auxiliary space O(N).
- Grow the smaller wave until a one-letter edge joins them.

## 12. References

- [LeetCode 127 — Word Ladder](https://leetcode.com/problems/word-ladder/description/)
