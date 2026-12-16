# LeetCode 785 — Is Graph Bipartite?

## 1. Problem Statement

An undirected graph is supplied as adjacency lists on vertices 0 through n−1. Determine whether its vertices can be partitioned into two sets so that every edge joins vertices in different sets. Disconnected and isolated vertices are allowed. The graph stays unchanged.

### Problem Information

| Attribute | Details |
| --- | --- |
| LeetCode Number | 785 |
| Difficulty | Medium |
| Primary Pattern | Breadth-First Search |
| Supporting Patterns | Graph coloring, connected components |
| Data Structures | Primitive colors and queue |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/is-graph-bipartite/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| [[1,3],[0,2],[1,3],[0,2]] | true | The even cycle can use the sets {0,2} and {1,3}. |
| [[1,2],[0,2],[0,1],[]] | false | The triangle cannot be two-colored, regardless of the isolated vertex. |

### Constraints

- 1 ≤ n = graph.length ≤ 100 and 0 ≤ graph[u].length < n.
- Each neighbor is in [0,n−1]. Lists contain distinct neighbors, exclude self-loops, and are symmetric.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

Once some vertex has a color, each neighbor must use the opposite color. Within its connected component this constraint propagates along all paths.

### 2.2 Pattern Recognition

Partitioning by an opposite-side requirement is a two-color problem. Adjacency lists and possibly disconnected components suggest a traversal from every uncolored start.

### 2.3 Optimal Strategy

Use colors 1 and −1 and reserve zero for unvisited vertices. For each new component give its root color 1, then BFS. Assign each uncolored neighbor the opposite color before enqueuing. If a colored neighbor has the same color as its current endpoint, return false.

### 2.4 Why This Approach?

The color array records both presence and assigned side. One scan of all adjacency lists provides either a valid assignment or a concrete contradiction.

## 3. Interview Explanation

I would model the two sets as two colors. Every edge then asks for opposite colors at its endpoints. I choose a color for one vertex in a component and run breadth-first search to propagate the required opposite color to each neighbor. I assign the color when the neighbor enters the queue, so it only enters once. If a neighbor already has the current vertex's color, I have a contradiction. The choice of starting color cannot solve that conflict because flipping the entire component keeps equal colors equal. I start a new search whenever I find an uncolored vertex, which covers disconnected components and isolated nodes. If all edges pass, the resulting colors are a valid partition. Time and space are linear in the graph representation as appropriate.

## 4. Step-by-Step Algorithm

1. Allocate colors and a queue of length n.
2. For each vertex with color zero, label it 1 and reset the queue around that vertex.
3. Remove each queued vertex and inspect its neighbors.
4. Assign and enqueue each uncolored neighbor using the opposite color. Return false on a same-color edge.
5. Return true after all components have been processed.

## 5. Optimal Java Solution

```java
class Solution {
    public boolean isBipartite(int[][] graph) {
        int[] colors = new int[graph.length];
        int[] queue = new int[graph.length];
        for (int start = 0; start < graph.length; start++) {
            if (colors[start] != 0) {
                continue;
            }
            int head = 0;
            int tail = 0;
            colors[start] = 1;
            queue[tail++] = start;
            while (head < tail) {
                int vertex = queue[head++];
                for (int neighbor : graph[vertex]) {
                    if (colors[neighbor] == 0) {
                        colors[neighbor] = -colors[vertex];
                        queue[tail++] = neighbor;
                    } else if (colors[neighbor] == colors[vertex]) {
                        return false;
                    }
                }
            }
        }
        return true;
    }
}
```

### Code Explanation

The queue stores vertex IDs and the colors act as visited marks. Indices head and tail are reset per component. Negating the current color yields the only permitted neighbor color.

## 6. Detailed Dry Run

### 6.1 Input

graph = [[1,3],[0,2],[1,3],[0,2],[]].

### 6.2 Initial State

All five colors are zero. Start component BFS at vertex 0 with color 1.

```mermaid
flowchart LR
    A["0: +"] --- B["1: −"]
    B --- C["2: +"]
    C --- D["3: −"]
    D --- A
    E["4: isolated, +"]
```

### 6.3 Execution Trace

| Vertex removed | Neighbor actions in list order | Queue after | Colors |
| --- | --- | --- | --- |
| 0 | Assign 1 and 3 to −1 | [1,3] | [1,−1,0,−1,0] |
| 1 | Check 0, assign 2 to 1 | [3,2] | [1,−1,1,−1,0] |
| 3 | Check 0 and 2 | [2] | [1,−1,1,−1,0] |
| 2 | Check 1 and 3 | [] | [1,−1,1,−1,0] |
| 4 | Start new component with color 1, no neighbors | [] | [1,−1,1,−1,1] |

### 6.4 Final State and Output

Return true. The final sets may be {0,2,4} and {1,3}.

## 7. Correctness Reasoning

Along the BFS tree, colors are forced by the chosen root color. Any valid coloring of that component must match these choices after an optional global color flip. Thus a same-color edge makes all candidate valid colorings impossible. If the traversal finds no conflict, every adjacency entry is checked and each endpoint has a color. The partition by those colors then satisfies every edge. Starting from each uncolored vertex extends the proof to disconnected graphs.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Isolated vertex | [[]] | true | One empty adjacency list. |
| One edge | [[1],[0]] | true | Two different colors. |
| Odd cycle | [[1,2],[0,2],[0,1]] | false | Propagation hits a same-color edge. |
| Late conflict | [[],[2,3],[1,3],[1,2]] | false | Must scan all components. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Look for two groups with all edges crossing and an undirected adjacency list.

### 9.2 Problem-Solving Mental Model

Pick either root color in each component, then follow the constraint that all adjacent labels must alternate.

### 9.3 Key Insight to Remember

A same-color edge is a contradiction under either choice of the component's starting color.

### 9.4 Common Mistakes and Pitfalls

Start a traversal in every component and mark neighbors as soon as they enter the queue.

### 9.5 Interviewer Expectations

Explain color propagation, disconnected handling, and the source of the conflict proof.

### 9.6 Pattern Transfer

Two-color searches handle incompatibility edges and parity constraints when all relationships require opposite labels.

### 9.7 Memory Hook

Color opposite on every edge, even across fresh components.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(V+E).** Visit each of the V vertices once and scan each of the E undirected edges through its two adjacency entries.

### 10.2 Space Complexity

**O(V) auxiliary.** Colors and BFS queue each hold at most one entry per vertex. **O(1) output.** Return a boolean.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
| --- | --- | --- |
| Time Complexity | O(V+E) | Visit each of the V vertices once and scan each of the E undirected edges through its two adjacency entries. |
| Auxiliary Space | O(V) | Colors and BFS queue each hold at most one entry per vertex. |
| Output Space | O(1) | Return a boolean. |

## 11. Quick Revision Notes

- Pattern: BFS two-coloring with zero as unvisited.
- Each edge must connect colors of opposite sign.
- A new component can start with either color.
- O(V+E) time, O(V) auxiliary space.
- Color opposite on every edge, even across fresh components.

## 12. References

- [LeetCode 785 — Is Graph Bipartite?](https://leetcode.com/problems/is-graph-bipartite/description/)
