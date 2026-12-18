# Problem 37: BFS: Shortest Reach in a Graph

## 1. Problem overview

| Attribute | Details |
|---|---|
| Problem number | 37 |
| Platform | HackerRank |
| Problem title | BFS: Shortest Reach in a Graph |
| Difficulty | Hard |
| Category | Graphs |
| Primary pattern | Breadth-first shortest paths |
| Secondary patterns | Uniform edge cost |
| Data structures | Adjacency lists, distances and primitive FIFO |
| Programming language | Java |
| Java compatibility | Java 17 target. Execution checked on Java 8, 17 and 21. |
| Optimal time complexity | O(n + m) |
| Auxiliary space complexity | O(n + m) |
| Problem URL | [Official HackerRank challenge](https://www.hackerrank.com/challenges/ctci-bfs-shortest-reach/problem) |
| Verification status | Verified |

## 2. Problem statement

For each undirected graph, find the shortest distance from a specified start vertex to every other vertex. Every edge costs 6. Print in increasing vertex-ID order, substituting −1 for unreachable vertices.

## 3. Constraints

- 1 ≤ q ≤ 10.
- 2 ≤ n ≤ 1,000.
- 1 ≤ m ≤ n(n−1)/2.
- Vertices in stdin are numbered from 1 through n.

FIFO traversal is sufficient because all edges have equal cost. The starter converts IDs to zero-based indices for Graph methods.

## 4. Input and output format

### Input format

Read q. Each query has n and m, m pairs of endpoints, and the start vertex s.

### Output format

Graph.shortestReach returns one entry per vertex, including zero at the start. The driver omits the start when printing.

### Function signature


```java
public int[] shortestReach(int startId)
```

The first official example is shown below.

### Sample input


```text
2
4 2
1 2
1 3
1
3 1
2 3
2
```

### Sample output


```text
6 6 -1
-1 6
```

### Sample explanation

From 1, vertices 2 and 3 are one edge away and 4 is unreachable. In the second case vertex 3 is one edge away from 2 and vertex 1 is unreachable.

## 5. Interview explanation

I only need the fewest edges from one source, since each edge contributes six to the final cost. A general weighted shortest-path algorithm would maintain a priority queue, but here a FIFO queue already visits vertices in increasing distance layers. I initialize all distances to minus one and assign a distance at first discovery. That also acts as the visited test, so cycles and repeated encounters cannot enqueue a node twice. After traversal I print entries by vertex number, skipping the source. This costs O(n + m) rather than scanning all possible neighbors from an adjacency matrix. Unreachable nodes keep their original minus-one value. I keep output order independent of discovery order. That also makes disconnected nodes easy to report because their entries stay at minus one.

## 6. Algorithmic intuition and pattern recognition

When every edge carries the same weight, counting hops is enough. BFS supplies hop-optimal distances in discovery order.

## 7. Approach 1 — Brute-force solution

### Intuition

Use BFS with an adjacency matrix.

### Algorithm

1. Mark each edge in both directions in an n × n matrix.
2. For every dequeued vertex scan every column of its row.
3. Assign distance at first discovery.

### Pseudocode


```text
queue source
for each popped u:
    for v in all vertices:
        if adjacent[u][v] and unvisited[v]: enqueue and assign distance
```

### Complexity

- Time O(n² + m).
- Auxiliary space O(n²).

### Limitations

Scans absent edges on sparse graphs.

## 8. Approach 2 — Improved solution

Dijkstra with adjacency lists solves the generalized weighted problem but adds priority queue operations that are unnecessary for uniform costs.

## 9. Approach 3 — Optimal solution

### 9.1 Core insight

A FIFO queue makes the first discovery of a vertex optimal when all edges cost six.

### 9.2 Algorithm

1. Convert input IDs to zero-based indices and store every road in both directions.
2. Set all distances to −1, except the source at zero.
3. BFS and assign dist[u] + 6 to each unvisited neighbor before enqueuing it.
4. Write results by original label, skipping the source.

### 9.3 Data structure selection

Graph stores adjacency in lists. Each BFS uses one distance array and one fixed-capacity primitive queue.

### 9.4 Pseudocode


```text
distance[*] = -1; distance[start] = 0
enqueue start
while queue not empty:
    for neighbor of dequeued u:
        if distance[neighbor] == -1:
            distance[neighbor] = distance[u] + 6; enqueue neighbor
return distance
```

### 9.5 Algorithm visualization

The state transitions are shown in the dry-run table in section 12.

## 10. Optimal Java code solution

Use the complete program below as Solution.java. 


```java
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.StringTokenizer;

public class Solution {
    public static class Graph {
        private final List<List<Integer>> neighbors;

        public Graph(int size) {
            neighbors = new ArrayList<>(size);
            for (int i = 0; i < size; i++) {
                neighbors.add(new ArrayList<>());
            }
        }

        public void addEdge(int first, int second) {
            neighbors.get(first).add(second);
            neighbors.get(second).add(first);
        }

        public int[] shortestReach(int startId) {
            int[] distance = new int[neighbors.size()];
            Arrays.fill(distance, -1);
            int[] queue = new int[neighbors.size()];
            int write = 0;
            distance[startId] = 0;
            queue[write++] = startId;
            for (int read = 0; read < write; read++) {
                int node = queue[read];
                for (int neighbor : neighbors.get(node)) {
                    if (distance[neighbor] == -1) {
                        distance[neighbor] = distance[node] + 6;
                        queue[write++] = neighbor;
                    }
                }
            }
            return distance;
        }
    }

    private static final class Input {
        private final BufferedReader reader = new BufferedReader(new InputStreamReader(System.in));
        private StringTokenizer tokens = new StringTokenizer("");

        int nextInt() throws IOException {
            while (!tokens.hasMoreTokens()) {
                tokens = new StringTokenizer(reader.readLine());
            }
            return Integer.parseInt(tokens.nextToken());
        }
    }

    public static void main(String[] args) throws IOException {
        Input input = new Input();
        BufferedWriter output = new BufferedWriter(new OutputStreamWriter(System.out));
        int queries = input.nextInt();
        for (int q = 0; q < queries; q++) {
            int n = input.nextInt();
            int m = input.nextInt();
            Graph graph = new Graph(n);
            for (int edge = 0; edge < m; edge++) {
                graph.addEdge(input.nextInt() - 1, input.nextInt() - 1);
            }
            int start = input.nextInt() - 1;
            int[] distances = graph.shortestReach(start);
            boolean first = true;
            for (int node = 0; node < n; node++) {
                if (node == start) {
                    continue;
                }
                if (!first) {
                    output.write(' ');
                }
                output.write(Integer.toString(distances[node]));
                first = false;
            }
            output.newLine();
        }
        output.flush();
    }
}
```

## 11. Code walkthrough

The traversal works independently of edge insertion order. The driver converts IDs at the boundary, and a buffered writer produces one space-separated line per query.

## 12. Detailed dry run

### Input


```text
1
5 4
1 2
1 3
2 4
3 4
1
```

### Initial state

With one-based labels in the trace, the queue is [1] and distances are [0,−1,−1,−1,−1].

### Step-by-step execution

| Dequeued | New distances | Queue after expansion |
|---|---|---|
| 1 | 2→6, 3→6 | [2,3] |
| 2 | 4→12 | [3,4] |
| 3 | 4 already discovered | [4] |
| 4 | no new vertices | empty |

### Final output


```text
6 6 12 -1
```

## 13. Proof of correctness

The first queue element has the minimum possible distance zero. If a dequeued vertex is at distance 6d, each discovered neighbor is reachable by d+1 edges. A shorter path to that neighbor would have a predecessor in an earlier layer, which would already have assigned it a distance. FIFO processing and enqueue-on-discovery preserve this reasoning by induction. Every reachable vertex has some finite path and is eventually found along that path. Unreachable vertices keep −1.

## 14. Time and space complexity analysis

Let n be the number of vertices and m the number of undirected edges in one query.

### Time complexity

Graph initialization and output take O(n). Each edge is stored twice and each adjacency entry is inspected at most once in BFS.

### Space complexity

Adjacency lists take O(n + m), and the distance and queue arrays take O(n). Building the graph is part of the complete program.

### Approach comparison

| Approach | Time complexity | Auxiliary space | Advantages | Limitations |
|---|---|---|---|---|
| Baseline | O(n² + m) | O(n²) | Easy constant-time edge lookup | Scans absent edges on sparse graphs. |
| Recommended | O(n + m) | O(n + m) | Traverses only real edges | Stores both directions of each edge |

## 15. Edge cases and boundary conditions

- The source can be isolated.
- A cycle must not enqueue a vertex again.
- Parallel discoveries at the same depth do not alter the result.
- Output skips the start even when it has a middle ID.

## 16. Test cases and expected results

A slash in the input or output column separates lines. Every listed case was executed locally through the complete Java submission program. Additional examples were independently derived before execution.

| Test case | Input | Expected output | Purpose | Verification |
|---|---|---|---|---|
| TC01 | `2 / 4 2 / 1 2 / 1 3 / 1 / 3 1 / 2 3 / 2` | `6 6 -1 / -1 6` | Official sample 1 | TESTED |
| TC02 | `1 / 2 1 / 1 2 / 2` | `6` | Minimum connected graph | TESTED |
| TC03 | `1 / 4 1 / 1 2 / 3` | `-1 -1 -1` | Isolated source | TESTED |
| TC04 | `1 / 4 4 / 1 2 / 2 3 / 3 4 / 4 1 / 1` | `6 12 6` | Cycle | TESTED |
| TC05 | `1 / 5 3 / 3 2 / 2 1 / 3 5 / 3` | `12 6 -1 6` | Source in middle | TESTED |

## 17. Common mistakes and interview pitfalls

- Mark a vertex on enqueue, not on removal.
- Do not treat weight six as the number of vertices visited.
- Use ascending node IDs for output, not BFS order.

## 18. Interview follow-up questions and answers

- What if edge lengths were arbitrary nonnegative weights? Replace BFS with Dijkstra.
- Can you return one shortest path? Save the predecessor at first discovery.
- Can you handle several sources at once? Queue them all at distance zero for nearest-source distances.

## 19. Key takeaways and revision notes

Equal positive edge cost reduces shortest paths to FIFO hop counting. Time O(n + m), auxiliary space O(n + m).

## 20. References and validation status

- Specification **VERIFIED**. The classic Java starter defines Graph(int size), addEdge(int,int) and shortestReach(int). The solution provides those methods and a complete driver with the same stdin/stdout contract. [HackerRank challenge](https://www.hackerrank.com/challenges/ctci-bfs-shortest-reach/problem).
- Java **COMPILED**. JDK 17 built the Java solution and its execution driver with both `--release 8` and `--release 17`. The Java 8 build ran on JDK 8. The Java 17 build ran on JDK 17 and JDK 21.
- Official samples **TESTED**. 1 official sample input/output sets passed.
- Additional cases **TESTED**. 4 table cases and the dry run passed. 1 stress cases passed.
- Differential testing **DIFFERENTIAL_TESTED**. 100 generated stdin cases matched an independent reference using seed 1729. Reference method — Compute all-pairs distances by Floyd–Warshall.
- HackerRank submission **UNVERIFIED**. No submission was made.
