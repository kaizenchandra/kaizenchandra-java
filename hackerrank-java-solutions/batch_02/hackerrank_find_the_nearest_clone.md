# Problem 36: Find the nearest clone

## 1. Problem overview

| Attribute | Details |
|---|---|
| Problem number | 36 |
| Platform | HackerRank |
| Problem title | Find the nearest clone |
| Difficulty | Medium |
| Category | Graphs |
| Primary pattern | Multi-source BFS with owner labels |
| Secondary patterns | Wavefront collision |
| Data structures | Primitive adjacency, FIFO, owner and distance arrays |
| Programming language | Java |
| Java compatibility | Java 17 target. Execution checked on Java 8, 17 and 21. |
| Optimal time complexity | O(n + m) |
| Auxiliary space complexity | O(n + m) |
| Problem URL | [Official HackerRank challenge](https://www.hackerrank.com/challenges/find-the-nearest-clone/problem) |
| Verification status | Verified |

## 2. Problem statement

An undirected unit-edge graph assigns each vertex a color. Find the least edge count on a path between two different vertices of the requested color. Output −1 when no pair can be connected.

## 3. Constraints

- 1 ≤ n,m ≤ 1,000,000.
- Node labels in edges are one-based. Color IDs are from 1 through 100,000,000.
- The statement describes a connected graph.

A BFS per matching vertex repeats work. Primitive adjacency and queue arrays are practical at the stated scale and avoid boxing every endpoint.

## 4. Input and output format

### Input format

Read n and m, then m edges, the n colors in vertex order, and the target color.

### Output format

Return the minimum distance as int, or −1.

### Function signature


```java
static int findShortest(int graphNodes, int[] graphFrom, int[] graphTo, long[] ids, int val)
```

The first official example is shown below.

### Sample input


```text
4 3
1 2
1 3
4 2
1 2 1 1
1
```

### Sample output


```text
1
```

### Sample explanation

Nodes 1 and 3 both have color 1 and share an edge, giving the minimum positive distance.

## 5. Interview explanation

A BFS from every matching color vertex could traverse the entire graph repeatedly. I instead put all vertices of that color in a single queue at distance zero. I record which source first reached each vertex, together with its distance. An edge whose endpoints have different owners connects two BFS paths from distinct sources, so I can turn it into a valid candidate. On a globally shortest path between sources, the endpoints belong to different owners, so some edge along it crosses an ownership boundary. The distances at that boundary cannot sum to more than the original path length. Taking the minimum over such edges yields the answer in O(n + m) time. I take the smallest collision cost after scanning the frontiers because the first edge encountered within a layer need not give the smallest candidate.

## 6. Algorithmic intuition and pattern recognition

For shortest separation among several sources, propagate distances simultaneously and detect the boundary where different source regions meet.

## 7. Approach 1 — Brute-force solution

### Intuition

Run an independent BFS from every matching vertex.

### Algorithm

1. Collect all requested-color vertices.
2. Use BFS from each and stop when another matching vertex is reached.
3. Return the smallest distance found.

### Pseudocode


```text
for each target-color source:
    BFS until reaching another target-color vertex
    minimize shortest distance
```

### Complexity

- Time O(s(n + m)).
- Auxiliary space O(n + m).

### Limitations

Repeated traversals when many vertices match.

## 8. Approach 2 — Improved solution

Bidirectional BFS can help for a known pair. Selecting among many pairs adds repeated searches, which a single multi-source wave avoids.

## 9. Approach 3 — Optimal solution

### 9.1 Core insight

On the globally shortest source-to-source path, at least one edge crosses between different source owners.

### 9.2 Algorithm

1. Seed every matching vertex in the FIFO with its own nonzero owner ID.
2. Build two directed adjacency entries for each undirected edge.
3. In BFS, claim each unowned neighbor at the next distance. For an owned neighbor from a different source, compare the connecting distance.

### 9.3 Data structure selection

A forward-star adjacency representation stores a head index per vertex and two arrays of size 2m. A primitive FIFO grows only to n because each vertex is claimed once. The highlighted trace edge crosses two source regions.

### 9.4 Pseudocode


```text
queue all sources with distance 0 and distinct owners
while queue not empty:
    remove u
    for each neighbor v:
        if unowned: copy owner[u], set dist[v] = dist[u]+1 and enqueue
        else if different owner: best = min(best, dist[u]+1+dist[v])
return best or -1
```

### 9.5 Algorithm visualization


```mermaid
graph LR
    A["Source 2, distance 0"] --- B["Node 1, owned by 2, distance 1"]
    B --- C["Node 3, owned by 5, distance 1"]
    C --- D["Source 5, distance 0"]
    A --- E["Node 4, owned by 2, distance 1"]
    linkStyle 1 stroke:#b04040,stroke-width:3px
```


## 10. Optimal Java code solution

`findShortest` and its helpers belong inside the supplied `Solution` class. Put any imports above the class. In the starter driver, change both references to undeclared `graph_nodes` to `graphNodes`. Keep the verified method name and parameters. 


```java
import java.util.Arrays;

static int findShortest(int graphNodes, int[] graphFrom, int[] graphTo, long[] ids, int val) {
    int[] owner = new int[graphNodes + 1];
    int[] queue = new int[graphNodes];
    int write = 0;
    for (int node = 1; node <= graphNodes; node++) {
        if (ids[node - 1] == val) {
            owner[node] = node;
            queue[write++] = node;
        }
    }
    if (write < 2) {
        return -1;
    }

    int[] head = new int[graphNodes + 1];
    Arrays.fill(head, -1);
    int[] to = new int[2 * graphFrom.length];
    int[] next = new int[to.length];
    for (int i = 0; i < graphFrom.length; i++) {
        int u = graphFrom[i];
        int v = graphTo[i];
        int forward = 2 * i;
        int backward = forward + 1;
        to[forward] = v;
        next[forward] = head[u];
        head[u] = forward;
        to[backward] = u;
        next[backward] = head[v];
        head[v] = backward;
    }

    int[] distance = new int[graphNodes + 1];
    int best = Integer.MAX_VALUE;
    for (int read = 0; read < write; read++) {
        int u = queue[read];
        for (int edge = head[u]; edge != -1; edge = next[edge]) {
            int v = to[edge];
            if (owner[v] == 0) {
                owner[v] = owner[u];
                distance[v] = distance[u] + 1;
                queue[write++] = v;
            } else if (owner[u] != owner[v]) {
                best = Math.min(best, distance[u] + 1 + distance[v]);
            }
        }
    }
    return best == Integer.MAX_VALUE ? -1 : best;
}
```

## 11. Code walkthrough

Owner zero marks unclaimed vertices. The two edge insertions preserve the undirected graph. The method inspects every cross-owner edge because a later edge can provide a smaller total.

## 12. Detailed dry run

### Input


```text
5 4
1 2
1 3
2 4
3 5
1 2 3 3 2
2
```

### Initial state

Owners 2 and 5 start in the queue at distance zero. Other vertices are unclaimed.

### Step-by-step execution

| Dequeue | New ownership and distance | Collision | Queue after step |
|---|---|---|---|
| 2 | 4→(2,1), 1→(2,1) | none | [5,4,1] |
| 5 | 3→(5,1) | none | [4,1,3] |
| 4 | unchanged | none | [1,3] |
| 1 | unchanged | 1–3 yields 1+1+1=3 | [3] |
| 3 | unchanged | 3–1 repeats cost 3 | empty |

### Final output


```text
3
```

## 13. Proof of correctness

Multi-source BFS assigns each vertex a shortest distance to any source and a valid owner at that distance. Each cross-owner edge gives a walk between distinct sources of length dist[u] + 1 + dist[v], so no candidate is below the optimum. On a shortest path from source a to source b, the owner changes at some consecutive vertices u and v. The BFS distance of u is no greater than the path prefix from a, and that of v no greater than the path suffix to b. The cross-edge candidate is therefore at most the optimum. These inequalities establish equality. Without a cross-owner edge, no connection between sources is possible.

## 14. Time and space complexity analysis

Let n be vertex count, m be undirected edge count and s be the number of matching vertices.

### Time complexity

Seeding takes O(n). Building and scanning adjacency touches O(n + m) entries; no vertex enters the queue twice.

### Space complexity

Adjacency uses n + 1 heads and two arrays of length 2m. Owners, distances and queue use O(n).

### Approach comparison

| Approach | Time complexity | Auxiliary space | Advantages | Limitations |
|---|---|---|---|---|
| Baseline | O(s(n + m)) | O(n + m) | Simple independent oracle | Repeated traversals when many vertices match. |
| Recommended | O(n + m) | O(n + m) | One traversal for all sources | Retains the adjacency representation |

## 15. Edge cases and boundary conditions

- Zero or one matching vertex yields −1.
- Neighboring matches give distance one.
- An alternate route can shorten the first path found by following only one source.
- A disconnected fallback returns −1 if no component has two matches.

## 16. Test cases and expected results

A slash in the input or output column separates lines. Every listed case was executed locally through the official Java 8 driver with the documented local-variable spelling fixed. Additional examples were independently derived before execution.

| Test case | Input | Expected output | Purpose | Verification |
|---|---|---|---|---|
| TC01 | `4 3 / 1 2 / 1 3 / 4 2 / 1 2 1 1 / 1` | `1` | Official sample 1 | TESTED |
| TC02 | `4 3 / 1 2 / 1 3 / 4 2 / 1 2 3 4 / 2` | `-1` | Official sample 2 | TESTED |
| TC03 | `5 4 / 1 2 / 1 3 / 2 4 / 3 5 / 1 2 3 3 2 / 2` | `3` | Official sample 3 | TESTED |
| TC04 | `2 1 / 1 2 / 1 2 / 3` | `-1` | Target color missing | TESTED |
| TC05 | `4 3 / 1 2 / 2 3 / 3 4 / 4 2 2 4 / 4` | `3` | End-to-end path | TESTED |
| TC06 | `2 1 / 1 2 / 3 3 / 3` | `1` | All vertices match | TESTED |

## 17. Common mistakes and interview pitfalls

- Keep owner separate from visited and distance.
- Compare only different owners.
- The first collision can be longer than a later collision in the same layer.

## 18. Interview follow-up questions and answers

- What if roads have positive weights? Use multi-source Dijkstra and measure cross-owner edge weights plus endpoint distances.
- Can you retrieve the endpoints? Save the owner IDs for the winning cross-edge.
- Can you print the path? Preserve BFS parents and join their paths at the best boundary edge.

## 19. Key takeaways and revision notes

Many matching sources call for one BFS and a scan of region boundaries. Time O(n + m), auxiliary space O(n + m).

## 20. References and validation status

- Specification **VERIFIED**. The official Java 8 method declares graphNodes. The starter main has two references to undeclared graph_nodes. Both references were corrected to graphNodes in the driver for compilation and testing. [HackerRank challenge](https://www.hackerrank.com/challenges/find-the-nearest-clone/problem).
- Java **COMPILED**. JDK 17 built the Java solution and its execution driver with both `--release 8` and `--release 17`. The Java 8 build ran on JDK 8. The Java 17 build ran on JDK 17 and JDK 21.
- Official samples **TESTED**. 3 official sample input/output sets passed.
- Additional cases **TESTED**. 3 table cases and the dry run passed. 1 stress cases passed.
- Differential testing **DIFFERENTIAL_TESTED**. 100 generated stdin cases matched an independent reference using seed 1729. Reference method — Run independent single-source BFS for every target-colored source.
- HackerRank submission **UNVERIFIED**. No submission was made.
