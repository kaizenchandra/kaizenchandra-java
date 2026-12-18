# LeetCode 126 — Word Ladder II

## 1. Problem Statement

Given beginWord, endWord, and a dictionary, return every shortest sequence from beginWord to endWord. Each step changes exactly one letter. Every word after beginWord must belong to the dictionary. Return sequences in any order, or an empty list if there is no transformation.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 126 |
| Difficulty | Hard |
| Primary Pattern | Breadth-First Search |
| Supporting Patterns | Shortest-path DAG, backtracking, base-26 keys |
| Data Structures | Word index, distances, parent lists, queue |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/word-ladder-ii/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `hit→cog, dictionary=[hot,dot,dog,lot,log,cog]` | `[[hit,hot,dot,dog,cog],[hit,hot,lot,log,cog]]` | Both shortest routes have four changes. |
| `hit→cog, dictionary=[hot,dot,dog,lot,log]` | `[]` | The destination is absent. |

### Constraints

- Words share a length from 1 through 5 and contain lowercase English letters. Begin and end differ.
- The dictionary has 1 through 500 distinct words. The official constraint bounds the total shortest transformation sequences by 100,000.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

BFS identifies the shortest distance to each word. Every shortest sequence uses only edges from distance d to d+1, creating a DAG that can be explored backward from the target.

### 2.2 Pattern Recognition

“All shortest” means one visited mark is insufficient unless alternate predecessors reaching the same shortest layer are retained. Fixed short words allow arithmetic generation of neighbors.

### 2.3 Optimal Strategy

Index words by base-26 integer keys, including the source. Run BFS and store every parent at the predecessor distance. Finish the whole layer that first reaches the destination, then reconstruct paths by backtracking its parent lists.

### 2.4 Why This Approach?

Encoding permits a constant-time integer key change for one character position without allocating candidate strings. Limiting parent edges to matching shortest levels avoids enumerating longer paths.

## 3. Interview Explanation

I would first find the shortest distances with breadth-first search, but I would store all predecessors that reach a word at the same minimum distance. When I see a new neighbor, I set its distance and enqueue it. When I see the same neighbor from another node in the same predecessor layer, I record the parent too. I finish the entire layer that first reaches the target so I do not miss a second shortest route. Then I walk backward from the target through the recorded parents, writing each route into a reusable path buffer. I encode each short word in base 26 to try one-letter changes with integer arithmetic. The BFS builds only a shortest-path DAG, and reconstruction does work proportional to the actual output.

## 4. Step-by-Step Algorithm

1. Index the dictionary by base-26 keys and return empty if endWord is absent. Add beginWord if necessary.
2. Set source distance zero and run BFS by full layers.
3. For every dequeued word, change each base-26 digit to each alternate letter. For dictionary hits set first-discovery distance and retain all edges matching the next distance.
4. Finish the first layer reaching endWord. If unreachable, return empty.
5. Backtrack parent links from the destination toward the source and copy each complete forward-order sequence.

## 5. Optimal Java Solution

```java
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

class Solution {
    public List<List<String>> findLadders(String beginWord, String endWord, List<String> wordList) {
        List<List<String>> result = new ArrayList<>();
        List<String> words = new ArrayList<>(wordList);
        Map<Integer, Integer> index = new HashMap<>();
        int[] keys = new int[words.size() + 1];
        for (int i = 0; i < words.size(); i++) {
            keys[i] = encode(words.get(i));
            index.put(keys[i], i);
        }
        Integer end = index.get(encode(endWord));
        if (end == null) {
            return result;
        }

        int beginKey = encode(beginWord);
        int begin = index.getOrDefault(beginKey, words.size());
        if (begin == words.size()) {
            words.add(beginWord);
            keys[begin] = beginKey;
            index.put(beginKey, begin);
        }

        int[] distance = new int[words.size()];
        Arrays.fill(distance, -1);
        distance[begin] = 0;
        List<List<Integer>> parents = new ArrayList<>(words.size());
        for (int i = 0; i < words.size(); i++) {
            parents.add(new ArrayList<>());
        }
        int[] queue = new int[words.size()];
        int read = 0;
        int write = 1;
        queue[0] = begin;
        while (read < write && distance[end] < 0) {
            int layerEnd = write;
            while (read < layerEnd) {
                int from = queue[read++];
                int key = keys[from];
                for (int position = 0, place = 1; position < beginWord.length(); position++, place *= 26) {
                    int oldLetter = key / place % 26;
                    int base = key - oldLetter * place;
                    for (int letter = 0; letter < 26; letter++) {
                        if (letter == oldLetter) {
                            continue;
                        }
                        Integer neighbor = index.get(base + letter * place);
                        if (neighbor == null) {
                            continue;
                        }
                        if (distance[neighbor] < 0) {
                            distance[neighbor] = distance[from] + 1;
                            queue[write++] = neighbor;
                        }
                        if (distance[neighbor] == distance[from] + 1) {
                            parents.get(neighbor).add(from);
                        }
                    }
                }
            }
        }

        if (distance[end] >= 0) {
            String[] path = new String[distance[end] + 1];
            collect(end, path.length - 1, path, words, parents, result);
        }
        return result;
    }

    private int encode(String word) {
        int key = 0;
        for (int i = 0; i < word.length(); i++) {
            key = key * 26 + word.charAt(i) - 'a';
        }
        return key;
    }

    private void collect(int node, int slot, String[] path, List<String> words,
                         List<List<Integer>> parents, List<List<String>> result) {
        path[slot] = words.get(node);
        if (slot == 0) {
            result.add(new ArrayList<>(Arrays.asList(path)));
            return;
        }
        for (int parent : parents.get(node)) {
            collect(parent, slot - 1, path, words, parents, result);
        }
    }
}
```

### Code Explanation

Word length is fixed, so base-26 encoding stays injective even for keys beginning with a zero digit. Distances drop by one on every backtracking step, so parent links cannot form cycles.

## 6. Detailed Dry Run

### 6.1 Input

`beginWord="hit", endWord="cog", wordList=[hot,dot,dog,lot,log,cog]`.

### 6.2 Initial State

hit has distance zero and an empty parent list.

```mermaid
flowchart LR
    A["hit"] --> B["hot"]
    B --> C["dot"] --> D["dog"] --> G["cog"]
    B --> E["lot"] --> F["log"] --> G
```

### 6.3 Execution Trace

| Processed distance | Frontier | New shortest parent links |
| --- | --- | --- |
| 0 | hit | hot←hit |
| 1 | hot | dot←hot and lot←hot |
| 2 | dot,lot | dog←dot and log←lot |
| 3 | dog,log | cog←dog and cog←log at distance 4 |

### 6.4 Final State and Output

Backtracking produces `[[hit,hot,dot,dog,cog],[hit,hot,lot,log,cog]]`.

## 7. Correctness Reasoning

BFS discovers nodes in nondecreasing distance. An unseen neighbor first reached from distance d therefore has distance d+1. Retaining edges only between those exact consecutive layers captures all and only legal shortest predecessor links. Processing the whole target-predecessor layer ensures completeness for the target. Following parent links strictly decreases distance to the source, so every generated path is shortest and every shortest forward path has one corresponding backward sequence.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Destination absent | `hit→cog, [hot,dot,dog]` | `[]` | Early return. |
| One change | `a→c, [b,c]` | `[[a,c]]` | Ignore longer path through b. |
| Two parents | Dry-run input | Two sequences | Complete final predecessor layer. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Shortest paths plus many possible ties call for BFS distances and all shortest-parent edges.

### 9.2 Problem-Solving Mental Model

First find the shortest-path subgraph, then enumerate paths only within it.

### 9.3 Key Insight to Remember

Mark distances on discovery but keep equal-distance parent edges.

### 9.4 Common Mistakes and Pitfalls

Do not stop inside the first target-reaching layer or retain parents from longer routes.

### 9.5 Interviewer Expectations

Explain output-sensitive cost, equal-depth predecessor handling, and fixed-length key uniqueness.

### 9.6 Pattern Transfer

Word Ladder (127) uses the same unweighted word graph but returns only the shortest length.

### 9.7 Memory Hook

BFS for distances, then backtrack every descending parent edge.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(NL+RLA+P) expected.** With N dictionary words of length L, R reached words, A=26 letters and P emitted word occurrences across all answers, encoding costs O(NL), BFS checks O(RLA) integer candidates, and reconstruction costs O(P). Hash lookup bounds assume expected constant-time operations.

### 10.2 Space Complexity

**O(N+E+D) auxiliary.** Store word references, lookup and distance arrays, E recorded shortest-parent links, and an enumeration stack of depth D. Word strings are reused. **O(P) output.** Return one list per shortest sequence with existing word references.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(NL+RLA+P) expected | With N dictionary words of length L, R reached words, A=26 letters and P emitted word occurrences across all answers, encoding costs O(NL), BFS checks O(RLA) integer candidates, and reconstruction costs O(P). Hash lookup bounds assume expected constant-time operations. |
| Auxiliary Space | O(N+E+D) | Store word references, lookup and distance arrays, E recorded shortest-parent links, and an enumeration stack of depth D. Word strings are reused. |
| Output Space | O(P) | Return one list per shortest sequence with existing word references. |

## 11. Quick Revision Notes

- Pattern is BFS plus shortest-path DAG enumeration.
- Finish the layer that discovers the target.
- Time O(NL+RLA+P) expected. Auxiliary space O(N+E+D).
- BFS for distances, then backtrack every descending parent edge.

## 12. References

- [LeetCode 126 — Word Ladder II](https://leetcode.com/problems/word-ladder-ii/description/)
