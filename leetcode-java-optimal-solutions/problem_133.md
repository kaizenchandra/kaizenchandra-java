# LeetCode 133 — Clone Graph

## 1. Problem Statement

Given a reference to a node of a connected undirected graph, return its deep copy through the corresponding cloned node. Each clone must preserve the value and all neighbors of the original, with edges referencing new nodes only. An empty input returns null. The solution preserves the original graph and neighbor order.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 133 |
| Difficulty | Medium |
| Primary Pattern | Breadth-First Search |
| Supporting Patterns | Graph copying; direct addressing |
| Data Structures | Node array and BFS queue |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/clone-graph/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `[[2,4],[1,3],[2,4],[1,3]]` | The same adjacency lists on new nodes | The four nodes form a cycle. |
| `[[]]` | A new node with value 1 and no neighbors | A single node still requires a copy. |

### Constraints

- There are 0 through 100 nodes. Each unique value lies in `[1,100]`.
- The graph is connected with no self-loops or repeated edges.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

Cycles are safe once the clone for each discovered original is recorded before any of its neighbor edges are explored.

### 2.2 Pattern Recognition

The operation must preserve graph topology and object identity across repeated visits. Unique bounded labels give a direct mapping from original label to clone reference.

### 2.3 Optimal Strategy

Start BFS with a clone of the given node. For every neighbor encountered, create and queue its clone only on first discovery, then add that clone to the current cloned adjacency list.

### 2.4 Why This Approach?

Each original node enters the queue once, while every edge occurrence is added regardless of discovery status. The small unique label range removes the need for hashing.

## 3. Interview Explanation

I’ll traverse the graph breadth first and keep a mapping from each original node to its clone. Here values are unique and between one and a hundred, so I can put the clone directly in an array indexed by that value. I’ll create the starting clone before I enqueue the original node. When I process an original’s neighbors, I create a clone for a neighbor only if it hasn’t been discovered, and enqueue it at that point. Regardless of whether it is new, I add the neighbor’s clone to the current copy’s neighbor list. That preserves back edges and cycles without using any references to original nodes in the output. Each vertex and adjacency entry receives constant work.

## 4. Step-by-Step Algorithm

1. Return null for an empty input, otherwise create the start clone, index it and enqueue the original.
2. Dequeue each original and inspect its neighbors in order.
3. For each unseen label, create and index its clone, then enqueue that original neighbor.
4. Append the indexed neighbor clone to the current clone's neighbor list regardless of whether it is new.
5. Return the clone of the given start node.

## 5. Optimal Java Solution

```java
import java.util.ArrayDeque;
import java.util.Deque;

class Solution {
    public Node cloneGraph(Node node) {
        if (node == null) {
            return null;
        }
        Node[] cloned = new Node[101];
        Deque<Node> queue = new ArrayDeque<>();
        cloned[node.val] = new Node(node.val);
        queue.addLast(node);

        while (!queue.isEmpty()) {
            Node original = queue.removeFirst();
            Node copy = cloned[original.val];
            for (Node neighbor : original.neighbors) {
                if (cloned[neighbor.val] == null) {
                    cloned[neighbor.val] = new Node(neighbor.val);
                    queue.addLast(neighbor);
                }
                copy.neighbors.add(cloned[neighbor.val]);
            }
        }
        return cloned[node.val];
    }
}
```

### Code Explanation

The mapping entry doubles as the visited mark. The queue stores original nodes only so the traversal always reads from the original topology.

## 6. Detailed Dry Run

### 6.1 Input

Square adjacency list `[[2,4],[1,3],[2,4],[1,3]]`, starting at node 1.

### 6.2 Initial State

Clone 1 exists and the queue holds original node 1.

```mermaid
flowchart LR
    A["1 original"] --- B["2 original"] --- C["3 original"]
    D["1 clone"] --- E["2 clone"] --- F["3 clone"]
    A -. mapping .-> D
    B -. mapping .-> E
    C -. mapping .-> F
```

### 6.3 Execution Trace

| Original visited | New clones | Cloned adjacency added | Queue after |
| --- | --- | --- | --- |
| 1 | 2,4 | 1′→2′,4′ | [2,4] |
| 2 | 3 | 2′→1′,3′ | [4,3] |
| 4 | None | 4′→1′,3′ | [3] |
| 3 | None | 3′→2′,4′ | [] |

### 6.4 Final State and Output

Return clone 1′, whose reachable graph contains four new nodes and the original cycle.

## 7. Correctness Reasoning

Each first discovery assigns one new node at its unique original label before any later lookup. Consequently every reachable original is enqueued once. When an original is expanded, each of its adjacency entries appends exactly the mapped clone of that neighbor. The graph is connected, so BFS processes every original. The mapping preserves values and all adjacency relationships, and every output edge references a created node.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Empty | `[]` | null | No cloning. |
| Singleton | `[[]]` | One new isolated node | Clone differs by reference. |
| Cycle | `[[2,3],[1,3],[1,2]]` | Same triangle on new nodes | Existing clones must be reused. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Multiple paths can reach the same node, and the copy must preserve sharing.

### 9.2 Problem-Solving Mental Model

Create the identity mapping before exploring outgoing edges and separate node discovery from edge copying.

### 9.3 Key Insight to Remember

A neighbor can be already known and still needs to be appended.

### 9.4 Common Mistakes and Pitfalls

Appending only newly discovered neighbors loses cycles and back edges. Using value indexing would be invalid without the uniqueness and domain guarantees.

### 9.5 Interviewer Expectations

Explain cycle handling, exact edge transfer, and auxiliary versus returned graph memory.

### 9.6 Pattern Transfer

LeetCode 138 — Copy List with Random Pointer also builds an identity correspondence before translating references.

### 9.7 Memory Hook

Create a clone before queueing, then wire every edge.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**Θ(V+E+B) worst case.** With V vertices, E undirected edges, and label-table size B=101, create each clone once and copy each adjacency entry once.

### 10.2 Space Complexity

**O(V+B) auxiliary.** The traversal queue and direct-addressing clone table are auxiliary. **Θ(V+E) output.** The new graph contains one node per original and corresponding neighbor lists.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | Θ(V+E+B) worst case | With V vertices, E undirected edges, and label-table size B=101, create each clone once and copy each adjacency entry once. |
| Auxiliary Space | O(V+B) | The traversal queue and direct-addressing clone table are auxiliary. |
| Output Space | Θ(V+E) | The new graph contains one node per original and corresponding neighbor lists. |

## 11. Quick Revision Notes

- Pattern and state — BFS with a direct-addressed clone map.
- Invariant — discovered labels always have exactly one clone.
- Boundary — null input returns null.
- Pitfall — copy edges to existing clones too.
- Time Θ(V+E+B) worst case. Auxiliary space O(V+B).
- Create a clone before queueing, then wire every edge.

## 12. References

- [LeetCode 133 — Clone Graph](https://leetcode.com/problems/clone-graph/description/)
