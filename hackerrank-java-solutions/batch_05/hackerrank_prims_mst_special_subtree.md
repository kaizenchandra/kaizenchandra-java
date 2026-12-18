# Problem 117: Prim's (MST) : Special Subtree

## 1. Problem overview

| Attribute | Details |
|---|---|
| Problem number | 117 |
| Platform | HackerRank |
| Problem title | Prim's (MST) : Special Subtree |
| Difficulty | Medium |
| Category | Graphs |
| Primary pattern | Prim's minimum spanning tree |
| Secondary patterns | Cut property, dense graph scan |
| Data structures | Primitive weight matrix, cheapest edge array |
| Programming language | Java |
| Java compatibility | Java 17 target, tested on Java 8, 17 and 21 |
| Optimal time complexity | O(n² + m) |
| Auxiliary space complexity | O(n²) |
| Problem URL | [Official challenge](https://www.hackerrank.com/challenges/primsmstsub/problem) |
| Verification status | Verified |

## 2. Problem statement

Given a weighted undirected graph and a starting vertex, grow a minimum spanning tree using Prim’s rule and return its total weight. A spanning tree covers every vertex and has one simple path between any pair.

## 3. Constraints

There are 2–3,000 vertices, 1 through n(n−1)/2 edges, and weights 0–100,000. Labels run from 1 to n. Parallel edges are permitted. A spanning tree requires connectivity, and the statement gives no disconnected-result convention. The maximum tree cost is 299,900,000.

## 4. Input and output format

### Input format

Read n and m, then m endpoint-and-weight triples and a final starting vertex.

### Output format

Return the minimum spanning-tree weight as int.

### Function signature

```java
public static int prims(int n, List<List<Integer>> edges, int start)
```

### Sample input

Official sample.

```text
5 6
1 2 3
1 3 4
4 2 6
5 2 2
2 3 5
3 5 7
1
```

### Sample output

```text
15
```

### Sample explanation

Starting at 1, add edges of weights 3, 2, 4 and 6 to reach vertices 2, 5, 3 and 4. The sum is 15.

## 5. Interview explanation

I grow one connected tree from the given start. For every outside vertex I keep the cheapest known edge from inside the tree. The next choice is the smallest entry across all outside vertices. That edge crosses the current cut, which makes it safe: an optimal tree extending my choices can exchange its cut-crossing edge for this one without getting heavier. Adding the vertex lets me update each remaining best connection. Because the graph can be dense and has at most 3,000 vertices, a primitive weight matrix and vertex scan give a predictable quadratic bound without per-edge heap objects. I retain the cheapest parallel edge because a more expensive one between the same endpoints cannot help. The key scans cost quadratic time in the vertex count. I use an infinity sentinel separate from zero, because the challenge allows zero-weight edges.

## 6. Algorithmic intuition and pattern recognition

Connecting a vertex requires only its cheapest boundary edge. Updating those best edges whenever the tree grows captures all crossing edges without revisiting every edge on every iteration.

## 7. Approach 1 — Brute-force solution

### Intuition

At every step rescan the entire edge list for the cheapest edge crossing the tree boundary.

### Algorithm

1. Initialize the tree to the specified start.
2. Scan all edges and find the cheapest with exactly one endpoint included.
3. Add its other endpoint and repeat until all vertices are included.

### Pseudocode

```text
tree = {start}
repeat n-1 times:
    choose cheapest edge from tree to outside by scanning edges
    add outside endpoint and cost
```

### Complexity

Time O(nm). Auxiliary space O(n).

### Limitations

Repeated scans keep revisiting internal edges and edges whose relevant endpoint has already been added.

## 8. Approach 2 — Improved solution

Use an adjacency list and a priority queue of candidate edges, discarding edges whose destination is already included.

Time O((n+m) log(m+1)). Auxiliary space O(n+m). Heap Prim is often preferable for sparse graphs. At the published dense bound, the matrix uses predictable primitive storage and avoids heap growth over crossing edges.

## 9. Approach 3 — Optimal solution

### 9.1 Core insight

The current cheapest crossing edge can safely join the tree, and a newly added vertex is the only source of new crossing candidates.

### 9.2 Algorithm

1. Initialize undirected matrix entries to infinity and retain the smallest parallel edge weight.
2. Give the start cost zero and all other candidates infinity.
3. Repeatedly pick the unused vertex with least cheapest connection and add its weight.
4. Use its matrix row to relax connections of outside vertices.

### 9.3 Data structure selection

The matrix supports constant-time lookups for the chosen vertex's row. A Boolean array tracks inclusion and an int array holds crossing costs.

### 9.4 Pseudocode

```text
key[start] = 0
repeat n times:
    u = unused vertex with minimum key
    add key[u] to sum; mark u used
    for unused v: key[v] = min(key[v], weight[u][v])
return sum
```

### 9.5 Algorithm visualization

Section 12 traces the candidate cut weights after each vertex is selected.

## 10. Optimal Java code solution

Replace the supplied `Result` class with the class below. Put its imports with the starter imports and retain the supplied driver.

```java
import java.util.*;

class Result {
    public static int prims(int n, List<List<Integer>> edges, int start) {
        int[][] weight = new int[n][n];
        for (int[] row : weight) {
            Arrays.fill(row, Integer.MAX_VALUE);
        }
        for (List<Integer> edge : edges) {
            int from = edge.get(0) - 1;
            int to = edge.get(1) - 1;
            int cost = Math.min(weight[from][to], edge.get(2));
            weight[from][to] = cost;
            weight[to][from] = cost;
        }

        boolean[] inTree = new boolean[n];
        int[] cheapest = new int[n];
        Arrays.fill(cheapest, Integer.MAX_VALUE);
        cheapest[start - 1] = 0;
        int total = 0;

        for (int selected = 0; selected < n; selected++) {
            int next = -1;
            for (int node = 0; node < n; node++) {
                if (!inTree[node] && (next == -1 || cheapest[node] < cheapest[next])) {
                    next = node;
                }
            }
            if (cheapest[next] == Integer.MAX_VALUE) {
                throw new IllegalArgumentException("Graph does not contain a spanning tree");
            }
            inTree[next] = true;
            total += cheapest[next];
            for (int node = 0; node < n; node++) {
                if (!inTree[node]) {
                    cheapest[node] = Math.min(cheapest[node], weight[next][node]);
                }
            }
        }
        return total;
    }
}
```

## 11. Code walkthrough

- The matrix stores both directions and uses a sentinel distinct from zero-weight edges.
- The first selected key is a seed of zero rather than an actual edge.
- An infinite minimum reports that no spanning tree exists for a disconnected input.

## 12. Detailed dry run

### Input

```text
4 5
1 2 5
1 2 1
2 3 2
1 3 6
3 4 0
1
```

### Initial state

The matrix keeps edge 1–2 at weight 1. Candidate keys for vertices 1–4 start as [0,∞,∞,∞].

### Step-by-step execution

| Step | Current element/state | Operation | Updated state | Result |
|---:|---|---|---|---|
| 1 | Select 1 | Relax neighbors | Outside keys 2:1, 3:6, 4:∞ | Total 0 |
| 2 | Select 2 | Relax 3 through edge weight 2 | Outside keys 3:2, 4:∞ | Total 1 |
| 3 | Select 3 | Relax 4 through zero-weight edge | Outside key 4:0 | Total 3 |
| 4 | Select 4 | Complete the tree | All vertices selected | Total 3 |

### Final output

```text
3
```

## 13. Proof of correctness

After adding a vertex, each outside key is the minimum of its previous key and the edge from the new vertex. Thus keys exactly represent least crossing costs. The smallest finite key is the lightest edge across the cut. If a minimum spanning tree containing the already-selected edges lacks this edge, adding it creates a cycle with another cut-crossing edge. That second edge has cost at least as large and cannot be among previously selected edges, which lie completely inside the cut. Exchanging the two preserves a minimum spanning tree. Induction gives a minimum tree once all vertices have joined.

## 14. Time and space complexity analysis

### Time complexity

n counts vertices and m counts edge records. Allocate and initialize O(n²), read and collapse parallel edges in O(m), and make n rounds of O(n) scans. Total O(n²+m).

### Space complexity

The matrix needs O(n²) primitive ints and the bookkeeping arrays O(n). The caller's boxed edge list is input storage, separate from the O(n²) auxiliary bound.

### Approach comparison

| Approach | Time | Auxiliary space | Trade-off |
|---|---|---|---|
| Baseline | O(nm) | O(n) | Direct implementation of the cut rule |
| Heap Prim | O((n+m) log(m+1)) | O(n+m) | Sparse graph trade-off |
| Recommended | O(n² + m) | O(n²) | Predictable dense-graph cost |

## 15. Edge cases and boundary conditions

- A valid graph on two vertices uses its minimum connecting edge.
- Zero-weight edges are valid and can be selected.
- Parallel edges with unequal weights reduce to their cheapest representative.

## 16. Test cases and expected results

The fixtures below ran locally on all three Java runtimes. Input and output cells preserve line order.

| Test case | Input | Expected output | Purpose | Verification |
|---|---|---|---|---|
| TC01 | 5 6<br>1 2 3<br>1 3 4<br>4 2 6<br>5 2 2<br>2 3 5<br>3 5 7<br>1 | 15 | Official sample | TESTED |
| TC02 | 2 1<br>1 2 0<br>2 | 0 | Minimum size with zero edge | TESTED |
| TC03 | 3 3<br>1 2 4<br>2 3 4<br>1 3 4<br>3 | 8 | All edges tie | TESTED |
| TC04 | 3 3<br>1 2 1<br>2 3 2<br>1 3 7<br>1 | 3 | Triangle with costly direct edge | TESTED |
| TC05 | 4 5<br>1 2 5<br>1 2 1<br>2 3 2<br>1 3 6<br>3 4 0<br>1 | 3 | Detailed dry run | TESTED |
| TC06 | Maximum vertices and weight (generated) | 299900000 | Maximum vertices and weight | TESTED |

## 17. Common mistakes and interview pitfalls

- Using the latest parallel edge is wrong here. Use the minimum.
- Adding shortest-path distances from the root is a different objective from adding crossing-edge weights.
- Starting from a vertex other than the specified one can change the chosen tree even when the total remains minimal.

## 18. Interview follow-up questions and answers

- **Can the starting vertex change the minimum total?** No. It can change which optimum is chosen under ties.
- **When would you use Kruskal?** With an edge list and a convenient sort, DSU gives a direct sparse-graph method independent of start.
- **How can you return the tree as well?** Keep the endpoint that provided each key and record that edge on selection.

## 19. Key takeaways and revision notes

Prim tracks each outside vertex’s cheapest connection to the growing tree. The cut property justifies taking the smallest one.

- Time O(n² + m).
- Auxiliary space O(n²).

## 20. References and validation status

- Official specification and Java starter. [HackerRank — Prim's (MST) : Special Subtree](https://www.hackerrank.com/challenges/primsmstsub/problem)
- **VERIFIED**. The public statement and Java submission contract agree for the implemented behavior.
- **COMPILED**. JDK 17 compiled the code in Java 8 and Java 17 release modes.
- **TESTED**. 1 official sample fixture(s), 3 additional fixture(s), the dry run and 1 stress or numeric-width fixture(s) passed on each of Java 8, 17 and 21.
- **DIFFERENTIAL_TESTED**. 100 generated comparisons passed on each JVM with seed 1729. The reference used Kruskal's algorithm with independent component labels.
- HackerRank acceptance **UNVERIFIED**. No platform submission was made.
