# Problem 161: Dijkstra: Shortest Reach 2

## 1. Problem overview

| Attribute | Details |
|---|---|
| Problem number | 161 |
| Platform | HackerRank |
| Problem title | Dijkstra: Shortest Reach 2 |
| Difficulty | Hard |
| Category | Graphs |
| Primary pattern | Dense Dijkstra |
| Secondary patterns | Nonnegative shortest paths, minimum parallel edges |
| Data structures | Primitive adjacency matrix and distance arrays |
| Programming language | Java |
| Java compatibility | Java 17 target, tested on Java 8, 17 and 21 |
| Optimal time complexity | O(V²+E) |
| Auxiliary space complexity | O(V²) |
| Problem URL | [Official challenge](https://www.hackerrank.com/challenges/dijkstrashortreach/problem) |
| Verification status | Verified |

## 2. Problem statement

For an undirected positively weighted graph, return shortest distances from s to every other vertex in increasing label order. Output −1 for unreachable vertices. Repeated edges are valid choices.

## 3. Constraints

There are 1–10 cases with 2–3,000 vertices, up to V(V−1)/2 edge records and weights 1–100,000. A shortest simple path weighs at most 299,900,000. Retaining the lightest repeated edge does not change shortest distances.

## 4. Input and output format

### Input format

Read t, then V E, E lines u v weight and the source label for each case.

### Output format

Return V−1 distances in label order, excluding the source.

### Function signature

```java
public static List<Integer> shortestReach(int n, List<List<Integer>> edges, int s)
```

### Sample input

Official sample.

```text
1
4 4
1 2 24
1 4 20
3 1 3
4 3 12
1
```

### Sample output

```text
24 3 15
```

### Sample explanation

From vertex 1, vertex 2 costs 24 and vertex 3 costs 3. Vertex 4 is reached via vertex 3 with cost 15, improving on the direct cost of 20.

## 5. Interview explanation

I use Dijkstra because edge weights are positive. I keep one tentative distance per vertex. Each round settles the unused vertex with the smallest known distance, then uses its incident edges to improve the remaining candidates. That settlement is final because any alternative path to that vertex must cross from a settled vertex into an unsettled one, and it cannot achieve a lower distance without contradicting the minimum tentative label. At three thousand vertices and with dense inputs allowed, an integer adjacency matrix and linear selection scans are a predictable choice. If a repeated edge is heavier, it cannot improve any path, so I preserve the minimum weight for that ordered pair and its reverse. The final result skips the source and maps infinity to minus one.

## 6. Algorithmic intuition and pattern recognition

Positive edges enable permanent settlement in increasing distance order. The graph can be dense enough that a V² implementation is competitive and avoids heap-entry churn.

## 7. Approach 1 — Brute-force solution

### Intuition

Run repeated relaxation passes over all undirected edge records.

### Algorithm

1. Initialize the source distance to zero and all others to infinity.
2. Relax both directions of every edge for V−1 rounds.
3. Return the resulting distances.

### Pseudocode

```text
repeat V-1 times:
    for (u,v,w):
        relax d[v] with d[u]+w
        relax d[u] with d[v]+w
```

### Complexity

Time O(VE). Auxiliary space O(V).

### Limitations

Each pass can revisit every edge and the largest dense graph makes this costly.

## 8. Approach 2 — Improved solution

Use adjacency lists and a priority queue, discarding stale distance entries.

Time O((V+E) log(V+E)). Auxiliary space O(V+E). Heap Dijkstra is usually faster on sparse graphs. At the dense bound, the matrix avoids storing an extra object or queued candidate per edge.

## 9. Approach 3 — Optimal solution

### 9.1 Core insight

Settle the smallest finite tentative label, then relax edges from it. A weight-zero matrix entry can safely mean no edge under this contract.

### 9.2 Algorithm

1. Build a symmetric weight matrix keeping the minimum parallel weight.
2. Set d[s]=0 and all other entries to infinity.
3. Repeatedly settle the unused vertex with smallest finite distance and relax its row.
4. Emit the distances in label order excluding s.

### 9.3 Data structure selection

A primitive matrix compresses parallel records. Distance and settled arrays hold tentative costs and finalization flags.

### 9.4 Pseudocode

```text
repeat up to V times:
    u = unsettled vertex with minimum distance
    if distance[u] infinite: stop
    settle u
    for neighbor v not settled:
        distance[v] = min(distance[v],distance[u]+weight[u][v])
```

### 9.5 Algorithm visualization

Section 12 traces the changes to finite labels and the unreachable vertex after settlement.

## 10. Optimal Java code solution

Replace the supplied `Result` class with the class below. Put its imports with the starter imports and retain the supplied driver.

```java
import java.util.*;

class Result {
    private static final int UNREACHED = Integer.MAX_VALUE;

    public static List<Integer> shortestReach(int n, List<List<Integer>> edges, int s) {
        int[][] weight = new int[n][n];
        for (List<Integer> edge : edges) {
            int u = edge.get(0) - 1;
            int v = edge.get(1) - 1;
            int length = edge.get(2);
            if (weight[u][v] == 0 || length < weight[u][v]) {
                weight[u][v] = length;
                weight[v][u] = length;
            }
        }

        int[] distance = new int[n];
        Arrays.fill(distance, UNREACHED);
        distance[s - 1] = 0;
        boolean[] settled = new boolean[n];
        for (int iteration = 0; iteration < n; iteration++) {
            int best = -1;
            for (int v = 0; v < n; v++) {
                if (!settled[v] && (best < 0 || distance[v] < distance[best])) {
                    best = v;
                }
            }
            if (best < 0 || distance[best] == UNREACHED) {
                break;
            }
            settled[best] = true;
            for (int v = 0; v < n; v++) {
                if (!settled[v] && weight[best][v] != 0) {
                    distance[v] = Math.min(distance[v], distance[best] + weight[best][v]);
                }
            }
        }

        List<Integer> result = new ArrayList<>(n - 1);
        for (int v = 0; v < n; v++) {
            if (v != s - 1) {
                result.add(distance[v] == UNREACHED ? -1 : distance[v]);
            }
        }
        return result;
    }
}
```

## 11. Code walkthrough

- The graph uses zero-based matrix positions while the input labels are one-based.
- Only real positive edges are relaxed, and unreachable sources terminate the scan.
- Paths through a settled vertex never need to update already finalized distances.

## 12. Detailed dry run

### Input

```text
1
5 5
1 2 8
1 2 3
1 3 10
2 3 2
3 4 1
1
```

### Initial state

Distances for vertices 1–5 are [0,∞,∞,∞,∞]. The parallel edge 1–2 has minimum weight 3.

### Step-by-step execution

| Step | Current element/state | Operation | Updated state | Result |
|---:|---|---|---|---|
| 1 | Settle 1 | Relax its neighbors | [0,3,10,∞,∞] | — |
| 2 | Settle 2 | Improve vertex 3 via weight 2 | [0,3,5,∞,∞] | — |
| 3 | Settle 3 | Discover vertex 4 | [0,3,5,6,∞] | — |
| 4 | Settle 4 | No further edges to unvisited vertices | Fifth vertex still ∞ | 3 5 6 -1 |

### Final output

```text
3 5 6 -1
```

## 13. Proof of correctness

Every finite tentative label is the length of an actual route. If a newly selected vertex had a shorter route, take the first unsettled vertex x on that route. Its predecessor was settled, so relaxation gave x a tentative distance no greater than the length along the route to x. Since remaining edges are nonnegative, x's tentative distance would be strictly smaller than the selected vertex's label, a contradiction. This proves settlement correctness inductively. An infinite best label means no outgoing discovered edge reaches any remaining vertex. Replacing parallel links by their minimum preserves route costs at optimum because a heavier copy of the same link can always be replaced.

## 14. Time and space complexity analysis

### Time complexity

Read E edges and initialize a V×V matrix. Up to V rounds each scan V labels and V possible edges. Total O(V²+E).

### Space complexity

The matrix and distance arrays occupy O(V²) auxiliary memory. The boxed input and O(V) output are separate.

### Approach comparison

| Approach | Time | Auxiliary space | Trade-off |
|---|---|---|---|
| Baseline | O(VE) | O(V) | Independent small-instance distance oracle |
| Heap Dijkstra | O((V+E) log(V+E)) | O(V+E) | Better scaling on sparse graphs |
| Recommended | O(V²+E) | O(V²) | Predictable dense-graph preprocessing and search |

## 15. Edge cases and boundary conditions

- An isolated source yields only −1 results.
- A later duplicate edge must not replace a cheaper earlier edge.
- If the source is not 1 it must still be skipped in numeric order.

## 16. Test cases and expected results

The fixtures below ran locally on all three Java runtimes. Input and output cells preserve line order.

| Test case | Input | Expected output | Purpose | Verification |
|---|---|---|---|---|
| TC01 | 1<br>4 4<br>1 2 24<br>1 4 20<br>3 1 3<br>4 3 12<br>1 | 24 3 15 | Official sample | TESTED |
| TC02 | 1<br>3 1<br>1 2 4<br>1 | 4 -1 | Unreachable vertex | TESTED |
| TC03 | 1<br>3 2<br>1 2 5<br>2 3 2<br>2 | 5 2 | Source in the middle of label order | TESTED |
| TC04 | 1<br>3 2<br>2 1 1<br>1 2 10<br>1 | 1 -1 | Cheapest edge arrives first | TESTED |
| TC05 | 1<br>5 5<br>1 2 8<br>1 2 3<br>1 3 10<br>2 3 2<br>3 4 1<br>1 | 3 5 6 -1 | Detailed dry run | TESTED |
| TC06 | Maximum simple-chain distance (generated) | 100000 200000 300000 400… (28882 characters) | Maximum simple-chain distance | TESTED |

## 17. Common mistakes and interview pitfalls

- Treating graph input as directed loses reverse routes.
- Relaxing from the infinity sentinel can overflow.
- Using the last parallel weight rather than the minimum can change the shortest path.

## 18. Interview follow-up questions and answers

- **When would you use heap Dijkstra?** On sparse graphs where looking only at real edges saves more than the heap costs.
- **Can you return shortest paths?** Store the predecessor of each successful relaxation and walk backward from a settled target.
- **What if edges could be negative?** Dijkstra's settlement invariant fails; use a method suited to negative weights.

## 19. Key takeaways and revision notes

Select the smallest unsettled label and finalize it only under the nonnegative-edge assumption.

- Time O(V²+E).
- Auxiliary space O(V²).

## 20. References and validation status

- Official specification and Java starter. [HackerRank — Dijkstra: Shortest Reach 2](https://www.hackerrank.com/challenges/dijkstrashortreach/problem)
- **VERIFIED**. The public statement and Java submission contract agree for the implemented behavior.
- **COMPILED**. JDK 17 compiled the code in Java 8 and Java 17 release modes.
- **TESTED**. 1 official sample or worked-example fixture(s), 3 additional fixture(s), the dry run and 1 stress or numeric-width fixture(s) passed on each of Java 8, 17 and 21.
- **DIFFERENTIAL_TESTED**. 100 generated comparisons passed on each JVM with seed 1729. The reference used bidirectional Bellman–Ford edge relaxation.
- HackerRank acceptance **UNVERIFIED**. No platform submission was made.
