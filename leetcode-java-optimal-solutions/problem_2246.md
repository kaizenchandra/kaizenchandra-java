# LeetCode 2246 — Longest Path With Different Adjacent Characters

## 1. Problem Statement

A valid rooted tree is given by parent, and s[i] labels node i. Find the maximum number of nodes on a simple path whose consecutive nodes always have different labels. Nonconsecutive nodes may share a label and the path may start and end anywhere. Inputs stay unchanged.

### Problem Information

| Attribute | Details |
| --- | --- |
| LeetCode Number | 2246 |
| Difficulty | Hard |
| Primary Pattern | Tree Dynamic Programming |
| Supporting Patterns | Iterative postorder, longest path |
| Data Structures | Child counters, chain lengths, primitive queue |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/longest-path-with-different-adjacent-characters/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| parent = [-1,0,0,0], s = "aabc" | 3 | The path 2→0→3 has labels b,a,c. |
| parent = [-1,0,0,1,1,2], s = "abacbe" | 3 | The path 3→1→0 is valid. |

### Constraints

- 1 ≤ n = parent.length = s.length ≤ 100,000.
- parent[0] = −1, other parent entries are in [0,n−1], and parent describes a valid tree. Labels are lowercase English letters.
- A chain may have 100,000 nodes, so the implementation uses iterative postorder.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

The highest node of any path has at most two downward arms. Each arm only needs its longest compatible child chain, so retaining the top two child-chain lengths is enough.

### 2.2 Pattern Recognition

A longest undirected path in a tree suggests a diameter-style DP. Matching labels simply disallow using a particular parent-child edge, while still permitting paths below it.

### 2.3 Optimal Strategy

Count unprocessed children. Start a queue with leaves. A completed node contributes 1 plus its top two compatible child-chain lengths as a candidate path. Send its longest downward chain plus itself to the parent if the labels differ. Reduce the parent's unresolved-child count regardless of compatibility and enqueue it when the count reaches zero.

### 2.4 Why This Approach?

The parent array already represents each upward edge and child counts supply a postorder without constructing adjacency lists or relying on the Java call stack.

## 3. Interview Explanation

I would treat this like a tree diameter with a restriction on which edges can join a path. At each node I need the longest downward chain I can extend through an edge whose labels differ. For a path that turns at that node, I can use its two best chains from different children, plus one for the node itself. I compute those states from leaves toward the root. The parent array lets me count how many children each node has left to process, so I can use a queue instead of deep recursion. When a child finishes, I offer its best chain to the parent only if the labels differ. I still mark that child complete either way. Taking the largest candidate over all nodes gives the answer in linear time.

## 4. Step-by-Step Algorithm

1. Count each node's children using the parent array and enqueue all leaves.
2. Pop a completed node and compute a path using itself plus its two retained child chains.
3. If the node has a parent and the labels differ, offer its longest downward chain including itself to the parent's top two.
4. Decrement its parent's remaining child count and enqueue the parent when the count reaches zero.
5. Continue until all vertices have finished and return the maximum path length.

## 5. Optimal Java Solution

```java
class Solution {
    public int longestPath(int[] parent, String s) {
        int n = parent.length;
        int[] remaining = new int[n];
        int[] longest = new int[n];
        int[] second = new int[n];
        for (int node = 1; node < n; node++) {
            remaining[parent[node]]++;
        }
        int[] queue = new int[n];
        int head = 0;
        int tail = 0;
        for (int node = 0; node < n; node++) {
            if (remaining[node] == 0) {
                queue[tail++] = node;
            }
        }
        int best = 1;
        while (head < tail) {
            int node = queue[head++];
            best = Math.max(best, 1 + longest[node] + second[node]);
            int p = parent[node];
            if (p == -1) {
                continue;
            }
            if (s.charAt(p) != s.charAt(node)) {
                int chain = longest[node] + 1;
                if (chain > longest[p]) {
                    second[p] = longest[p];
                    longest[p] = chain;
                } else if (chain > second[p]) {
                    second[p] = chain;
                }
            }
            if (--remaining[p] == 0) {
                queue[tail++] = p;
            }
        }
        return best;
    }
}
```

### Code Explanation

The two chain arrays exclude the parent node itself. Each popped child sends at most one candidate, so the best two entries always come from different child subtrees. The queue order depends only on readiness.

## 6. Detailed Dry Run

### 6.1 Input

parent = [-1,0,0,0], s = "aabc".

### 6.2 Initial State

Remaining child counts are [3,0,0,0]. The initial queue is [1,2,3] and all chain lengths are zero.

```mermaid
flowchart TD
    R["0: a, combines two arms"]
    R --> A["1: a, incompatible"]
    R --> B["2: b, arm 1"]
    R --> C["3: c, arm 1"]
```

### 6.3 Execution Trace

| Node finished | Local candidate | Parent action | Parent top two | Parent unresolved count |
| --- | --- | --- | --- | --- |
| 1 with a | 1 | Same label as 0, skip arm | 0,0 | 2 |
| 2 with b | 1 | Send chain of length 1 | 1,0 | 1 |
| 3 with c | 1 | Send chain of length 1 and enqueue 0 | 1,1 | 0 |
| 0 with a | 3 | No parent | — | — |

### 6.4 Final State and Output

Return 3 for the path 2→0→3.

## 7. Correctness Reasoning

Leaves have downward chain length one and local best path one. Once all children of a node have been processed, any valid downward chain through a child must use a differently labeled edge and may use the child's longest valid downward chain. Thus the best compatible child contribution plus one gives the new chain. A valid simple path whose highest node is this node can take at most two compatible child chains, and choosing the top two is attainable because their subtrees are disjoint. Every path has a highest node, so taking the maximum over all local candidates finds the optimum. The child-count queue guarantees the recurrence is evaluated only after all children report.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Singleton | [-1], "a" | 1 | A path can contain one node. |
| Same-label chain | [-1,0,1], "aaa" | 1 | No edge can be used. |
| Alternating chain | [-1,0,1,2], "abab" | 4 | Every edge can be used. |
| Root blocked | [-1,0,1,1], "aabc" | 3 | An optimal path may lie below the root. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Look for a path that may turn at a node and a condition that can be checked independently on each edge.

### 9.2 Problem-Solving Mental Model

Find the best single arm a node offers its parent and the best two-arm path the node can host.

### 9.3 Key Insight to Remember

A node needs only its two longest compatible child arms, and sends only the longest upward.

### 9.4 Common Mistakes and Pitfalls

Count paths in nodes, handle paths below blocked edges, and decrement readiness for every child.

### 9.5 Interviewer Expectations

Explain the highest-node decomposition and why iterative postorder protects against a deep chain.

### 9.6 Pattern Transfer

This two-arm tree DP transfers to path problems where valid edges or weighted chain scores can be combined at a highest node.

### 9.7 Memory Hook

Send one arm upward and combine two arms locally.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**Θ(n).** Count children for n nodes and process each node and parent edge once.

### 10.2 Space Complexity

**O(n) auxiliary.** Store remaining child counts, two best chains per node, and the ready queue. **O(1) output.** Return the maximum path length in nodes.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
| --- | --- | --- |
| Time Complexity | Θ(n) | Count children for n nodes and process each node and parent edge once. |
| Auxiliary Space | O(n) | Store remaining child counts, two best chains per node, and the ready queue. |
| Output Space | O(1) | Return the maximum path length in nodes. |

## 11. Quick Revision Notes

- Pattern: iterative tree diameter DP with label checks.
- Leaf readiness is tracked by remaining-child counts.
- Check every node as a possible highest point.
- Θ(n) time, O(n) auxiliary space.
- Send one arm upward and combine two arms locally.

## 12. References

- [LeetCode 2246 — Longest Path With Different Adjacent Characters](https://leetcode.com/problems/longest-path-with-different-adjacent-characters/description/)
