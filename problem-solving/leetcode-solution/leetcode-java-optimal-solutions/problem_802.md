# LeetCode 802 — Find Eventual Safe States

## 1. Problem Statement

Given a directed graph in outgoing adjacency-list form, return the vertex labels from which every possible path eventually terminates. A vertex with no outgoing edges is terminal and safe. Return safe labels in ascending order. The graph stays unchanged.

### Problem Information

| Attribute | Details |
| --- | --- |
| LeetCode Number | 802 |
| Difficulty | Medium |
| Primary Pattern | Topological Sorting |
| Supporting Patterns | Reverse edges, sink elimination |
| Data Structures | Reverse adjacency, degree array, FIFO queue |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/find-eventual-safe-states/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| [[1,2],[2,3],[5],[0],[5],[],[]] | [2,4,5,6] | Nodes 0,1,3 can keep traversing a cycle. |
| [[0],[]] | [1] | A self-loop prevents vertex 0 from being safe. |

### Constraints

- 1 ≤ V ≤ 10,000 and 1 ≤ E ≤ 40,000. Each outgoing list is strictly increasing, contains labels in [0,V−1], and may include its own vertex.
- The graph need not be connected.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

A node becomes proven safe after all of its outgoing neighbors are safe. Begin with sinks and propagate this certificate backward along incoming edges.

### 2.2 Pattern Recognition

The word every makes this a dependency on all outgoing choices. Reversing the edges and peeling sinks implements the universal dependency with outdegree counters.

### 2.3 Optimal Strategy

Build reverse adjacency and initialize each vertex's remaining outgoing-edge count. Enqueue terminals. When removing a safe node, decrement the count for each predecessor. If a predecessor's count becomes zero, enqueue it. Scan final counts in label order for the output.

### 2.4 Why This Approach?

Each removed edge represents one safe choice, and a node is admitted only when no unproven choices remain. A final label scan supplies sorting without a comparison sort.

## 3. Interview Explanation

I would start with the nodes that are definitely safe: those with no outgoing edges. A predecessor becomes safe only when all of its outgoing neighbors have been proved safe, so I track how many outgoing choices are still unresolved. I build the reverse adjacency lists so I can find the predecessors of every safe node. I put terminals into a queue, then remove nodes one at a time and decrement the counts of their predecessors. A count reaching zero is a new safety certificate. After the queue drains, every remaining node still has an edge to another remaining node, so following those edges must eventually repeat a vertex and can avoid termination. I scan labels in increasing order to return the safe nodes. This takes linear time in vertices and edges.

## 4. Step-by-Step Algorithm

1. Count each vertex's outgoing edges and the number of reverse edges it will receive.
2. Allocate and fill the incoming adjacency lists.
3. Enqueue every vertex with outgoing count zero.
4. Remove safe vertices, decreasing each predecessor's count and enqueuing it when the count reaches zero.
5. Collect the zero-count vertices in label order.

## 5. Optimal Java Solution

```java
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

class Solution {
    public List<Integer> eventualSafeNodes(int[][] graph) {
        int n = graph.length;
        int[] outgoing = new int[n];
        int[] incomingSize = new int[n];
        for (int from = 0; from < n; from++) {
            outgoing[from] = graph[from].length;
            for (int to : graph[from]) {
                incomingSize[to]++;
            }
        }
        int[][] incoming = new int[n][];
        int[] queue = new int[n];
        int head = 0;
        int tail = 0;
        for (int node = 0; node < n; node++) {
            incoming[node] = new int[incomingSize[node]];
            if (outgoing[node] == 0) {
                queue[tail++] = node;
            }
        }
        Arrays.fill(incomingSize, 0);
        for (int from = 0; from < n; from++) {
            for (int to : graph[from]) {
                incoming[to][incomingSize[to]++] = from;
            }
        }

        while (head < tail) {
            int safe = queue[head++];
            for (int before : incoming[safe]) {
                if (--outgoing[before] == 0) {
                    queue[tail++] = before;
                }
            }
        }
        List<Integer> result = new ArrayList<>(tail);
        for (int node = 0; node < n; node++) {
            if (outgoing[node] == 0) {
                result.add(node);
            }
        }
        return result;
    }
}
```

### Code Explanation

The incoming-count array is reused as a write cursor after allocating exact-sized reverse adjacency rows. Remaining outdegree also serves as the final safety mark.

## 6. Detailed Dry Run

### 6.1 Input

graph = [[1,2],[2,3],[5],[0],[5],[],[]].

### 6.2 Initial State

Remaining outdegrees are [2,2,1,1,1,0,0]. The queue starts with [5,6].

```mermaid
flowchart LR
    A["0"] --> B["1"] --> D["3"] --> A
    A --> C["2: safe"] --> F["5: terminal"]
    B --> C
    E["4: safe"] --> F
    G["6: terminal"]
```

### 6.3 Execution Trace

| Safe vertex removed | Predecessors updated | Newly enqueued |
| --- | --- | --- |
| 5 | 2→0, 4→0 | 2,4 |
| 6 | None | None |
| 2 | 0→1, 1→1 | None |
| 4 | None | None |

### 6.4 Final State and Output

Zero-count vertices are [2,4,5,6]. Vertices 0,1,3 retain their cycle exits.

## 7. Correctness Reasoning

Terminals are safe. When a node's remaining count reaches zero, each successor has already been certified safe, so all of its paths terminate. This proves every removed node is safe. In the final unremoved set, every node has at least one outgoing edge within the set. Repeatedly taking such an edge can continue forever and must revisit a vertex because the graph is finite. Hence every unremoved node is unsafe. The final label scan returns all and only safe nodes.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Self-loop | [[0],[]] | [1] | A loop retains positive outdegree. |
| Chain | [[1],[2],[]] | [0,1,2] | Safety propagates to all predecessors. |
| Choice between sink and cycle | [[1,2],[1],[]] | [2] | One unsafe option prevents certification. |
| Cycle only | [[1],[0]] | [] | No initial terminal. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Look for directed paths that always terminate and nodes dependent on all their successors.

### 9.2 Problem-Solving Mental Model

Propagate known safety backward. Retain how many unproved successor choices remain.

### 9.3 Key Insight to Remember

A surviving vertex can stay inside the surviving graph and reach a cycle.

### 9.4 Common Mistakes and Pitfalls

Use remaining outdegree rather than indegree of the original graph, and sort the output by scanning labels.

### 9.5 Interviewer Expectations

Prove both the safety of removed vertices and the unsafety of all survivors.

### 9.6 Pattern Transfer

Reverse dependency elimination also proves completion when all outgoing prerequisites are required and cycles leave unresolved dependencies.

### 9.7 Memory Hook

Peel sinks until only cycle-reaching vertices remain.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**Θ(V+E).** Build reverse adjacency for E edges, remove each safe vertex once, update its predecessors, and scan V labels for sorted output.

### 10.2 Space Complexity

**O(V+E) auxiliary.** Reverse adjacency stores E entries, and the queue and counters each use O(V) slots. **O(V) worst case output.** Return one entry per safe node.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
| --- | --- | --- |
| Time Complexity | Θ(V+E) | Build reverse adjacency for E edges, remove each safe vertex once, update its predecessors, and scan V labels for sorted output. |
| Auxiliary Space | O(V+E) | Reverse adjacency stores E entries, and the queue and counters each use O(V) slots. |
| Output Space | O(V) worst case | Return one entry per safe node. |

## 11. Quick Revision Notes

- Pattern: reverse topological elimination.
- Remaining count is the number of unresolved outgoing choices.
- Collect zeros in label order.
- Θ(V+E) time, O(V+E) auxiliary space.
- Peel sinks until only cycle-reaching vertices remain.

## 12. References

- [LeetCode 802 — Find Eventual Safe States](https://leetcode.com/problems/find-eventual-safe-states/description/)
