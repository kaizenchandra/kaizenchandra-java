# LeetCode 684 — Redundant Connection

## 1. Problem Statement

The input describes an undirected tree on labels 1 through n with one additional, distinct edge. Return an edge whose removal restores a tree. If several edges qualify, return the one that appears latest in the input. The method does not modify the edge list.

### Problem Information

| Attribute | Details |
| --- | --- |
| LeetCode Number | 684 |
| Difficulty | Medium |
| Primary Pattern | Union-Find / Disjoint Set Union |
| Supporting Patterns | Incremental cycle detection, graph connectivity |
| Data Structures | Parent and size arrays |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/redundant-connection/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| [[1,2],[1,3],[2,3]] | [2,3] | This is the last edge of the only cycle. |
| [[1,2],[2,3],[3,4],[1,4],[1,5]] | [1,4] | The edge to vertex 5 is later but is not on the cycle. |

### Constraints

- 3 ≤ n = edges.length ≤ 1000. Each row is a pair [a,b] with 1 ≤ a < b ≤ n.
- The graph is connected, with no loops or repeated edges. The tree-plus-one-edge structure gives exactly one cycle.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

An edge closes a cycle if its endpoints are already connected by previously seen edges. Scanning in input order, the last edge on the unique cycle is the first such closure.

### 2.2 Pattern Recognition

The edges arrive in a prescribed order and each one asks whether two vertices have already become connected. Union-find exposes that same-component query and merges components efficiently.

### 2.3 Optimal Strategy

Initialize one component per vertex. Process edges in order, locating each endpoint's representative. Return the edge if both representatives agree. Otherwise link the smaller component under the larger and update its size. Compress parent paths during each find.

### 2.4 Why This Approach?

The set partition retains exactly the connectivity needed for cycle detection, allowing the input order to directly implement the tie rule.

## 3. Interview Explanation

I would use union-find to represent the connected components formed by edges seen so far. Initially each vertex is in its own component. For each edge I find the two representatives. If they differ, the edge joins previously disconnected parts and I merge the smaller component into the larger. If they agree, there is already a path between the endpoints and this edge closes a cycle. The graph started as a tree with one extra edge, so there is exactly one cycle, and any edge that can be removed must belong to it. Scanning in input order means the edge that closes that cycle is exactly its latest input edge. I use path compression and union by size for nearly linear total time.

## 4. Step-by-Step Algorithm

1. Initialize every label as its own parent with size one.
2. For each edge, find both representatives using path halving.
3. Return the edge when the representatives are equal.
4. Otherwise choose the larger component as the new parent and add the smaller component's size.
5. Continue until the guaranteed redundant edge is found.

## 5. Optimal Java Solution

```java
class Solution {
    public int[] findRedundantConnection(int[][] edges) {
        int[] parent = new int[edges.length + 1];
        int[] size = new int[parent.length];
        for (int vertex = 1; vertex < parent.length; vertex++) {
            parent[vertex] = vertex;
            size[vertex] = 1;
        }
        for (int[] edge : edges) {
            int first = find(parent, edge[0]);
            int second = find(parent, edge[1]);
            if (first == second) {
                return edge;
            }
            if (size[first] < size[second]) {
                int swap = first;
                first = second;
                second = swap;
            }
            parent[second] = first;
            size[first] += size[second];
        }
        throw new IllegalArgumentException("No redundant edge");
    }

    private int find(int[] parent, int vertex) {
        while (parent[vertex] != vertex) {
            parent[vertex] = parent[parent[vertex]];
            vertex = parent[vertex];
        }
        return vertex;
    }
}
```

### Code Explanation

Only representative nodes have meaningful component sizes. find shortens each traversed path by making a node point to its grandparent. Returning the original edge preserves its endpoint order.

## 6. Detailed Dry Run

### 6.1 Input

edges = [[1,2],[2,3],[3,4],[1,4],[1,5]].

### 6.2 Initial State

Every label from 1 through 5 is its own representative with size one.

```mermaid
flowchart LR
    A["1: representative"] --- B["2"]
    B --- C["3"]
    C --- D["4"]
    D -. "edge [1,4] closes the cycle" .- A
    A -. "later bridge" .- E["5"]
```

### 6.3 Execution Trace

| Edge | Representatives | Action | Components or output |
| --- | --- | --- | --- |
| [1,2] | 1,2 | Link 2 under 1 | {1,2}, {3}, {4}, {5} |
| [2,3] | 1,3 | Link 3 under 1 | {1,2,3}, {4}, {5} |
| [3,4] | 1,4 | Link 4 under 1 | {1,2,3,4}, {5} |
| [1,4] | 1,1 | Same component, return | [1,4] |

### 6.4 Final State and Output

Return [1,4]. The later edge [1,5] attaches a leaf and cannot be removed without disconnecting it.

## 7. Correctness Reasoning

Union-find starts with the correct prefix connectivity for an empty edge list. Each edge between two different representatives connects exactly those two components, and union updates the partition accordingly. An equal-representative edge closes a cycle using a path of earlier edges. The given graph has one cycle because adding one edge to a tree creates a cycle along the unique existing path between its endpoints. All cycle edges are removable, while any edge outside the cycle is a bridge. Before the last cycle edge, no earlier prefix closes any cycle. Its endpoints already share the path through the other cycle edges when it arrives, so it is the first rejected edge and the latest admissible removal.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Minimum triangle | [[1,2],[1,3],[2,3]] | [2,3] | Last input edge is removable. |
| Later bridge | [[1,2],[2,3],[3,4],[1,4],[1,5]] | [1,4] | Global last edge need not be on the cycle. |
| Different edge order | [[2,3],[1,3],[1,2]] | [1,2] | The output depends on input order, not endpoint labels. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Look for incremental connectivity and detection of an edge that connects a component to itself.

### 9.2 Problem-Solving Mental Model

Think of processing edges without cycles. Ask which input edge completes the sole cycle and how to know when its endpoints already share a path.

### 9.3 Key Insight to Remember

The last edge of the sole cycle is the first edge that fails to join distinct components.

### 9.4 Common Mistakes and Pitfalls

Process the given order, find representatives before comparing them, and use current representative sizes when linking.

### 9.5 Interviewer Expectations

Prove why the immediately rejected edge implements the latest-input tie rule.

### 9.6 Pattern Transfer

Union-find also detects cycles during a spanning forest construction and supports component-merging problems driven by ordered edges.

### 9.7 Memory Hook

The first union that cannot merge is the answer.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(n·α(n)) amortized.** There are n vertices and n edges. Path compression by halving and union by size give amortized inverse Ackermann find/union operations.

### 10.2 Space Complexity

**O(n) auxiliary.** Parent and size arrays store one entry per label plus index zero. **O(1) output.** Return a two-entry input edge reference.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
| --- | --- | --- |
| Time Complexity | O(n·α(n)) amortized | There are n vertices and n edges. Path compression by halving and union by size give amortized inverse Ackermann find/union operations. |
| Auxiliary Space | O(n) | Parent and size arrays store one entry per label plus index zero. |
| Output Space | O(1) | Return a two-entry input edge reference. |

## 11. Quick Revision Notes

- Pattern: incremental DSU connectivity.
- Union by size and compress paths.
- A failed union occurs at the final edge of the single cycle.
- O(n·α(n)) amortized time, O(n) auxiliary space.
- The first union that cannot merge is the answer.

## 12. References

- [LeetCode 684 — Redundant Connection](https://leetcode.com/problems/redundant-connection/description/)
