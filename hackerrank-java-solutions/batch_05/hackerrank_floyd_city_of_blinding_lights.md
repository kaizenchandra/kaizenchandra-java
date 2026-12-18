# Problem 119: Floyd : City of Blinding Lights

## 1. Problem overview

| Attribute | Details |
|---|---|
| Problem number | 119 |
| Platform | HackerRank |
| Problem title | Floyd : City of Blinding Lights |
| Difficulty | Hard |
| Category | Graphs |
| Primary pattern | Floyd–Warshall all-pairs shortest paths |
| Secondary patterns | Matrix dynamic programming |
| Data structures | Primitive distance matrix |
| Programming language | Java |
| Java compatibility | Java 17 target, tested on Java 8, 17 and 21 |
| Optimal time complexity | O(n³ + m + q) |
| Auxiliary space complexity | O(n²) |
| Problem URL | [Official challenge](https://www.hackerrank.com/challenges/floyd-city-of-blinding-lights/problem) |
| Verification status | Verified |

## 2. Problem statement

Given a directed road network with positive edge weights, answer the shortest distance for each ordered source and destination. If an edge is repeated, use its latest supplied weight. Print −1 for an unreachable destination and 0 for a vertex queried against itself.

## 3. Constraints

There are 2–400 vertices, up to n(n−1)/2 edge records, 1–100,000 queries, and weights 1–350. Vertex labels are 1–n. A shortest simple path costs at most 139,650.

## 4. Input and output format

### Input format

Read n and m, then m directed triples u v w. Read q, then q ordered query pairs.

### Output format

Print one shortest distance or −1 per query in input order.

### Function signature

```java
public static void main(String[] args) throws IOException
```

### Sample input

Official sample.

```text
4 5
1 2 5
1 4 24
2 4 6
3 4 4
3 2 7
3
1 2
3 1
1 4
```

### Sample output

```text
5
-1
11
```

### Sample explanation

The edge 1→2 costs 5. Vertex 3 cannot reach 1. The route 1→2→4 costs 11, improving on the direct edge of cost 24.

## 5. Interview explanation

The query count is large compared with the 400-vertex limit, so I would preprocess all ordered pairs. Initially only direct roads and zero-length self paths are known. If an ordered pair is repeated during input, I overwrite its weight as the statement requires. Then I run Floyd–Warshall. At each stage I allow one additional intermediate vertex and update every distance with the better of its current route and a route through that vertex. The intermediate vertex has to be the outer loop because it identifies the current DP stage. I use a finite sentinel far above the maximum legal path cost. After preprocessing, each query is just a matrix lookup. This costs cubic time in the vertex count and quadratic storage. Directed edges can leave a reverse direction unreachable even when the forward distance is finite.

## 6. Algorithmic intuition and pattern recognition

When the entire distance matrix is small and many starting points are queried, one shared all-pairs computation avoids duplicate graph searches.

## 7. Approach 1 — Brute-force solution

### Intuition

Recompute shortest distances for each query by repeatedly relaxing the directed edges.

### Algorithm

1. Collapse repeated ordered edges by their latest input weight.
2. Initialize the source distance and relax every edge up to n−1 times.
3. Read the destination result and repeat for the next query.

### Pseudocode

```text
for query (s,t):
    d = infinity; d[s] = 0
    repeat n-1 times: relax every latest edge
    output d[t]
```

### Complexity

Time O(q(nm+n)). Auxiliary space O(m+n).

### Limitations

This repeatedly solves the same source cases and can be far too slow for 100,000 queries.

## 8. Approach 2 — Improved solution

Group queries by source and run Dijkstra once per distinct source, using positive weights and adjacency lists.

Time O(m+q+s(n+m) log(m+1)). Auxiliary space O(m+n+q). For s small or a sparse graph this can beat Floyd–Warshall. The matrix provides simple predictable preprocessing without grouping or storing queries.

## 9. Approach 3 — Optimal solution

### 9.1 Core insight

A shortest route with intermediates in the current allowed set either avoids its newest vertex or can be split into two routes through it.

### 9.2 Algorithm

1. Initialize diagonal entries to zero and other distances to the infinity sentinel.
2. Read directed edges, overwriting repeated ordered pairs while keeping the zero diagonal.
3. For each intermediate vertex, relax every ordered pair via that vertex.
4. Stream query results from the completed matrix.

### 9.3 Data structure selection

A matrix holds directed distances and supports constant-time query lookup. Cached row references reduce repeated matrix indexing in the triple loop.

### 9.4 Pseudocode

```text
for k in vertices:
    for s in vertices:
        for t in vertices:
            dist[s][t] = min(dist[s][t], dist[s][k] + dist[k][t])
for (s,t) in queries: print dist[s][t] or -1 if infinite
```

### 9.5 Algorithm visualization

Section 12 traces how an overwritten edge participates in one shortest-path relaxation.

## 10. Optimal Java code solution

Use the complete program as `Solution.java`. Read from standard input and write to standard output.

```java
import java.io.*;
import java.util.*;

public class Solution {
    private static final int INF = 1_000_000_000;

    public static void main(String[] args) throws IOException {
        BufferedReader input = new BufferedReader(new InputStreamReader(System.in));
        BufferedWriter output = new BufferedWriter(new OutputStreamWriter(System.out));
        StringTokenizer header = new StringTokenizer(input.readLine());
        int vertices = Integer.parseInt(header.nextToken());
        int edges = Integer.parseInt(header.nextToken());
        int[][] distance = new int[vertices][vertices];

        for (int i = 0; i < vertices; i++) {
            Arrays.fill(distance[i], INF);
            distance[i][i] = 0;
        }
        for (int i = 0; i < edges; i++) {
            StringTokenizer edge = new StringTokenizer(input.readLine());
            int from = Integer.parseInt(edge.nextToken()) - 1;
            int to = Integer.parseInt(edge.nextToken()) - 1;
            int weight = Integer.parseInt(edge.nextToken());
            if (from != to) {
                distance[from][to] = weight;
            }
        }

        for (int through = 0; through < vertices; through++) {
            int[] onward = distance[through];
            for (int from = 0; from < vertices; from++) {
                int[] route = distance[from];
                int toMiddle = route[through];
                if (toMiddle == INF) {
                    continue;
                }
                for (int to = 0; to < vertices; to++) {
                    route[to] = Math.min(route[to], toMiddle + onward[to]);
                }
            }
        }

        int queries = Integer.parseInt(input.readLine().trim());
        for (int i = 0; i < queries; i++) {
            StringTokenizer query = new StringTokenizer(input.readLine());
            int from = Integer.parseInt(query.nextToken()) - 1;
            int to = Integer.parseInt(query.nextToken()) - 1;
            int answer = distance[from][to];
            output.write(Integer.toString(answer == INF ? -1 : answer));
            output.newLine();
        }
        output.flush();
    }
}
```

## 11. Code walkthrough

- Each input road replaces the previous entry for that ordered pair. Reverse edges retain their own values.
- The outer intermediate loop makes the in-place recurrence valid. Only finite distances to the intermediate need inspection.
- With positive weights and the chosen sentinel, adding an unreachable onward term cannot create an improvement or overflow.

## 12. Detailed dry run

### Input

```text
4 5
1 2 1
1 2 7
2 3 4
1 3 20
3 4 2
4
1 4
2 4
4 1
4 4
```

### Initial state

Direct distances include 1→2 at 7, 2→3 at 4, 1→3 at 20, and 3→4 at 2.

### Step-by-step execution

| Step | Current element/state | Operation | Updated state | Result |
|---:|---|---|---|---|
| 1 | Allow vertex 1 | No useful incoming pair | Matrix unchanged | 1→4 still ∞ |
| 2 | Allow vertex 2 | Relax 1→3 via 7+4 | 1→3=11 | 11 |
| 3 | Allow vertex 3 | Relax 1→4 and 2→4 | 1→4=13, 2→4=6 | 13 and 6 |
| 4 | Allow vertex 4 | No onward improvement | 4→1=∞, 4→4=0 | −1 and 0 |

### Final output

```text
13
6
-1
0
```

## 13. Proof of correctness

Before processing any intermediate, the matrix gives the minimum paths with no internal vertex, namely direct roads and empty self paths. Inductively suppose it is correct when intermediates are restricted to earlier vertices. A shortest route after permitting k avoids k or visits k once, since positive cycles cannot improve it. In the latter case its two parts use only previously allowed intermediates, so the relaxation tests their best sum. In-place updates preserve needed values because paths to and from k cannot improve by adding a zero-length detour via k. The last stage therefore gives all shortest distances.

## 14. Time and space complexity analysis

### Time complexity

There are n vertices, m edge records, q queries and s distinct queried sources. The matrix approach takes O(n³) preprocessing plus O(m+q) input and lookup work.

### Space complexity

The distance matrix takes O(n²) auxiliary space. The program streams edge records and queries without storing them outside the matrix.

### Approach comparison

| Approach | Time | Auxiliary space | Trade-off |
|---|---|---|---|
| Baseline | O(q(nm+n)) | O(m+n) | Independent edge-relaxation baseline |
| Dijkstra by source | O(m+q+s(n+m) log(m+1)) | O(m+n+q) | Benefits few sources and sparse edges |
| Recommended | O(n³ + m + q) | O(n²) | O(1) query time after all-pairs preprocessing |

## 15. Edge cases and boundary conditions

- For repeated ordered pairs the last edge wins even if it is more expensive.
- Unreachable reverse directions remain at infinity.
- Self-queries always yield zero, including when an input self-loop has positive weight.

## 16. Test cases and expected results

The fixtures below ran locally on all three Java runtimes. Input and output cells preserve line order.

| Test case | Input | Expected output | Purpose | Verification |
|---|---|---|---|---|
| TC01 | 4 5<br>1 2 5<br>1 4 24<br>2 4 6<br>3 4 4<br>3 2 7<br>3<br>1 2<br>3 1<br>1 4 | 5<br>-1<br>11 | Official sample | TESTED |
| TC02 | 2 1<br>1 2 350<br>3<br>1 2<br>2 1<br>2 2 | 350<br>-1<br>0 | Minimum graph and unreachable reverse | TESTED |
| TC03 | 3 2<br>2 1 2<br>1 2 7<br>3<br>2 1<br>1 2<br>1 3 | 2<br>7<br>-1 | Two directions against a third isolated vertex | TESTED |
| TC04 | 3 3<br>1 2 3<br>2 3 3<br>1 3 2<br>1<br>1 3 | 2 | Direct route remains best | TESTED |
| TC05 | 4 5<br>1 2 1<br>1 2 7<br>2 3 4<br>1 3 20<br>3 4 2<br>4<br>1 4<br>2 4<br>4 1<br>4 4 | 13<br>6<br>-1<br>0 | Detailed dry run | TESTED |
| TC06 | Maximum simple-path weight and vertex count (generated) | 139650<br>-1<br>0 | Maximum simple-path weight and vertex count | TESTED |

## 17. Common mistakes and interview pitfalls

- Choosing the minimum among parallel edge records violates the replacement rule.
- Putting the intermediate loop inside the endpoint loops breaks the stage invariant.
- Printing the sentinel rather than −1 changes the output.

## 18. Interview follow-up questions and answers

- **How can you reconstruct shortest routes?** Store a next-hop matrix and update next[s][t] to next[s][k] when a relaxation improves the distance.
- **Would Floyd–Warshall handle negative edges?** Yes, with careful infinity handling. A negative diagonal identifies a reachable cycle through that vertex.
- **When is grouped Dijkstra preferable?** When few distinct sources are queried or the graph is sufficiently sparse.

## 19. Key takeaways and revision notes

For many distance queries on a modest graph, preprocess all pairs and make the allowed intermediate vertex the outer loop.

- Time O(n³ + m + q).
- Auxiliary space O(n²).

## 20. References and validation status

- Official specification and Java starter. [HackerRank — Floyd : City of Blinding Lights](https://www.hackerrank.com/challenges/floyd-city-of-blinding-lights/problem)
- **VERIFIED**. The public statement and Java submission contract agree for the implemented behavior.
- **COMPILED**. JDK 17 compiled the code in Java 8 and Java 17 release modes.
- **TESTED**. 1 official sample fixture(s), 3 additional fixture(s), the dry run and 1 stress or numeric-width fixture(s) passed on each of Java 8, 17 and 21.
- **DIFFERENTIAL_TESTED**. 100 generated comparisons passed on each JVM with seed 1729. The reference used edge relaxation from each queried source after applying latest-edge semantics.
- HackerRank acceptance **UNVERIFIED**. No platform submission was made.
