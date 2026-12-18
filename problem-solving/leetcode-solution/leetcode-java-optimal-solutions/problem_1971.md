# LeetCode 1971 — Find if Path Exists in Graph

## 1. Problem Statement

An undirected graph has vertices labeled from zero to n−1 and the supplied edge pairs. Determine whether source and destination lie in the same connected component. A vertex can reach itself without using an edge. Leave the inputs unchanged.

### Problem Information

| Attribute | Details |
| --- | --- |
| LeetCode Number | 1971 |
| Difficulty | Easy |
| Primary Pattern | Breadth-First Search |
| Supporting Patterns | Undirected reachability, compact adjacency |
| Data Structures | Primitive forward adjacency and queue |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/find-if-path-exists-in-graph/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| n=3, edges=[[0,1],[1,2],[2,0]], source=0, destination=2 | true | The graph includes a direct edge. |
| n=6, edges=[[0,1],[0,2],[3,5],[5,4],[4,3]], source=0, destination=5 | false | The endpoints are in separate components. |

### Constraints

- 1 ≤ n ≤ 200,000 and 0 ≤ edges.length ≤ 200,000. Each edge contains two distinct labels in [0,n−1].
- There are no self-edges or duplicates. The graph may contain cycles or disconnected components.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

Only the component containing source matters. Follow both directions of each edge while marking every discovered vertex to avoid revisiting cycles.

### 2.2 Pattern Recognition

The query asks for reachability, rather than path reconstruction or weighted distance. An unweighted graph traversal from the start decides it in linear time.

### 2.3 Optimal Strategy

Represent adjacency using one head per vertex and flat arrays for neighbor and next-edge index. For each input edge add two directed entries. Then BFS from source, stopping upon reaching destination.

### 2.4 Why This Approach?

The flat arrays avoid a boxed adjacency node per edge. BFS skips components that cannot contain any reachable destination.

## 3. Interview Explanation

I would search from the source and return whether I see the destination. The edges are undirected, so I store each input pair in both adjacency lists. With the large limits, I can use primitive arrays: one head entry per vertex and a neighbor and next pointer per directed edge entry. Then I run breadth-first search with a visited flag and a queue. I mark neighbors when I enqueue them so cycles cannot cause repeated work. If the destination is found, the discovery path proves reachability. If the queue drains, every vertex in the source component has been considered and the destination is outside it. The graph build and traversal take linear time in the number of vertices and edges.

## 4. Step-by-Step Algorithm

1. Return true immediately when source equals destination.
2. Initialize all adjacency heads to −1 and add both directions of every edge into flat linked lists.
3. Mark source and enqueue it.
4. Process each queued vertex. Return true if it is destination, otherwise mark and enqueue unvisited neighbors.
5. Return false if the queue becomes empty.

## 5. Optimal Java Solution

```java
import java.util.Arrays;

class Solution {
    public boolean validPath(int n, int[][] edges, int source, int destination) {
        if (source == destination) {
            return true;
        }
        int[] first = new int[n];
        Arrays.fill(first, -1);
        int[] to = new int[2 * edges.length];
        int[] next = new int[to.length];
        int link = 0;
        for (int[] edge : edges) {
            int a = edge[0];
            int b = edge[1];
            to[link] = b;
            next[link] = first[a];
            first[a] = link++;
            to[link] = a;
            next[link] = first[b];
            first[b] = link++;
        }

        boolean[] seen = new boolean[n];
        int[] queue = new int[n];
        int head = 0;
        int tail = 0;
        seen[source] = true;
        queue[tail++] = source;
        while (head < tail) {
            int vertex = queue[head++];
            if (vertex == destination) {
                return true;
            }
            for (int edge = first[vertex]; edge != -1; edge = next[edge]) {
                int neighbor = to[edge];
                if (!seen[neighbor]) {
                    seen[neighbor] = true;
                    queue[tail++] = neighbor;
                }
            }
        }
        return false;
    }
}
```

### Code Explanation

Every adjacency entry stores its target and the previous head of its source list. That prepends entries, so neighbor visitation within a vertex is the reverse of its input edge insertion order.

## 6. Detailed Dry Run

### 6.1 Input

n=5, edges=[[0,1],[0,2],[1,3],[2,4]], source=0, destination=3.

### 6.2 Initial State

The queue contains only 0. Vertex 0's neighbors are stored as 2 then 1.

```mermaid
flowchart LR
    A["0: source"] --- B["1"]
    A --- C["2"]
    B --- D["3: destination"]
    C --- E["4"]
```

### 6.3 Execution Trace

| Vertex popped | New vertices enqueued | Queue after |
| --- | --- | --- |
| 0 | 2,1 | [2,1] |
| 2 | 4 | [1,4] |
| 1 | 3 | [4,3] |
| 4 | None | [3] |
| 3 | Destination found | — |

### 6.4 Final State and Output

Return true. The discovered path is 0→1→3.

## 7. Correctness Reasoning

Every discovered vertex is reachable because it is the source or was reached by an edge from a prior discovered vertex. That establishes correctness of a successful lookup. For completeness, any reachable vertex has a path from source. Repeatedly applying the neighbor-discovery step along that path shows that all vertices on it are discovered unless the destination already caused an earlier success. Marking does not omit edges because a discovered vertex still gets processed. Thus exhausting the queue means destination is not reachable.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Same endpoint | n=1, edges=[], source=0, destination=0 | true | Empty path. |
| Distinct isolated | n=2, edges=[], source=0, destination=1 | false | No move is possible. |
| Reverse edge | n=2, edges=[[0,1]], source=1, destination=0 | true | Add each direction. |
| Disconnected cycle | n=6, edges=[[0,1],[0,2],[3,5],[5,4],[4,3]], source=0, destination=5 | false | Ignore an unreachable component. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Look for a path existence question over an unweighted undirected graph.

### 9.2 Problem-Solving Mental Model

Build an adjacency representation and search only from the required endpoint.

### 9.3 Key Insight to Remember

A path exists precisely when the destination belongs to the source's reachable component.

### 9.4 Common Mistakes and Pitfalls

Store both directions, mark sources before enqueuing, and handle equal endpoints.

### 9.5 Interviewer Expectations

Explain traversal completeness and include the cost of building adjacency.

### 9.6 Pattern Transfer

The same search computes connected components when repeated from each unvisited vertex, or filters which vertices a fixed source can reach.

### 9.7 Memory Hook

Search the source component and stop at the destination.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(n+e) worst case.** Build both directions of e edges and scan up to all vertices and edges during traversal. Identical endpoints return immediately.

### 10.2 Space Complexity

**O(n+e) auxiliary.** Store 2e neighbor and link slots plus per-vertex entry, queue, and visit arrays. **O(1) output.** Return whether a path exists.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
| --- | --- | --- |
| Time Complexity | O(n+e) worst case | Build both directions of e edges and scan up to all vertices and edges during traversal. Identical endpoints return immediately. |
| Auxiliary Space | O(n+e) | Store 2e neighbor and link slots plus per-vertex entry, queue, and visit arrays. |
| Output Space | O(1) | Return whether a path exists. |

## 11. Quick Revision Notes

- Pattern: undirected BFS reachability.
- Use primitive head, neighbor and link arrays.
- Each vertex enters the queue once.
- O(n+e) worst case time, O(n+e) auxiliary space.
- Search the source component and stop at the destination.

## 12. References

- [LeetCode 1971 — Find if Path Exists in Graph](https://leetcode.com/problems/find-if-path-exists-in-graph/description/)
