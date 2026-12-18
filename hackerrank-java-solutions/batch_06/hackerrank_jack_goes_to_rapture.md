# Problem 126: Jack goes to Rapture

## 1. Problem overview

| Attribute | Details |
|---|---|
| Problem number | 126 |
| Platform | HackerRank |
| Problem title | Jack goes to Rapture |
| Difficulty | Medium |
| Category | Graphs |
| Primary pattern | Sorted connectivity sweep |
| Secondary patterns | Bottleneck paths, disjoint set union |
| Data structures | Packed edge array, parent and size arrays |
| Programming language | Java |
| Java compatibility | Java 17 target, tested on Java 8, 17 and 21 |
| Optimal time complexity | O(V + E log(E+1)) |
| Auxiliary space complexity | O(V + E) |
| Problem URL | [Official challenge](https://www.hackerrank.com/challenges/jack-goes-to-rapture/problem) |
| Verification status | Verified |

## 2. Problem statement

Travel between stations in either direction. On an edge with fare w, pay only max(0,w−paid), where paid is the total fare already paid. Find the smallest total from station 1 to station V, or report that the destination is unreachable.

## 3. Constraints

There are 1–50,000 stations, 1–500,000 edge records and fares from 1 through 10,000,000. Vertex IDs fit in 16 unsigned bits. The total fare of a route never exceeds its largest edge weight.

## 4. Input and output format

### Input format

Read V and E, followed by E lines containing the two station IDs and the fare.

### Output format

Print the minimum fare, or exactly NO PATH EXISTS. The supplied method returns void.

### Function signature

```java
public static void getCost(int gNodes, List<Integer> gFrom, List<Integer> gTo, List<Integer> gWeight)
```

### Sample input

Official sample.

```text
5 5
1 2 60
3 5 70
1 4 120
4 5 150
2 3 80
```

### Sample output

```text
80
```

### Sample explanation

The route 1→2→3→5 has fares 60, 80 and 70. The additional payments are 60, 20 and 0. The other route reaches a fare of 150, so the answer is 80.

## 5. Interview explanation

I would first simplify the payment rule. If I have paid p and cross an edge with fare w, my new total is max(p,w). So I am looking for a route whose most expensive edge is as small as possible. That means I can ask a connectivity question: could Jack reach the destination using only fares at most a threshold? I sort the edges in increasing fare and add them to a disjoint-set structure. The first time the start and end share a component, the current cost is feasible, and every smaller threshold was insufficient. There is no need to construct a whole spanning tree. Sorting dominates the running time, and the edge storage and disjoint sets are linear in the graph size.

## 6. Algorithmic intuition and pattern recognition

Whenever an objective combines edge costs by maximum, thresholding turns it into plain reachability. An increasing edge sweep reuses that reachability state instead of starting a search at each threshold.

## 7. Approach 1 — Brute-force solution

### Intuition

Check reachability independently at every distinct fare threshold.

### Algorithm

1. Sort the distinct fares.
2. For each fare rebuild or scan a usable-edge graph and run BFS.
3. Return the first successful threshold.

### Pseudocode

```text
for T in distinct fares, ascending:
    if BFS with only edges of fare <= T reaches V: return T
report unreachable
```

### Complexity

Time O(E log(E+1) + D(V+E)). Auxiliary space O(V+E).

### Limitations

A threshold sweep with independent searches repeats connectivity work up to D times.

## 8. Approach 2 — Improved solution

Binary-search the first reachable threshold, or use a priority queue with relaxation max(best[u],w).

Time O((V+E) log(W+1)) for threshold search. Auxiliary space O(V+E). Binary search works with a fixed adjacency list and fare bound W. A bottleneck Dijkstra is useful if paths from one source to every vertex are needed.

## 9. Approach 3 — Optimal solution

### 9.1 Core insight

For each threshold, unioned edges encode exactly whether the two endpoint stations can meet without paying above that threshold.

### 9.2 Algorithm

1. Handle the same start and destination with a fare of zero.
2. Encode each fare and its endpoints, then sort the edges.
3. Union endpoint components in increasing fare order.
4. Print the current weight on the first union connecting 1 to V, or the failure token.

### 9.3 Data structure selection

The primitive edge encoding puts weight above two 16-bit endpoint fields. DSU uses path halving and union by size to make connectivity checks inexpensive.

### 9.4 Pseudocode

```text
if V == 1: print 0 and stop
for (u,v,w) in edges sorted by w:
    union(u,v)
    if find(1) == find(V): print w and stop
print NO PATH EXISTS
```

### 9.5 Algorithm visualization

Section 12 traces the component joins that make the first threshold feasible.

## 10. Optimal Java code solution

Replace the supplied `Result` class with the class below. Put its imports with the starter imports and retain the supplied driver.

```java
import java.util.*;

class Result {
    public static void getCost(int gNodes, List<Integer> gFrom, List<Integer> gTo, List<Integer> gWeight) {
        if (gNodes == 1) {
            System.out.println(0);
            return;
        }
        long[] edges = new long[gWeight.size()];
        Iterator<Integer> from = gFrom.iterator();
        Iterator<Integer> to = gTo.iterator();
        int index = 0;
        for (int weight : gWeight) {
            edges[index++] = ((long) weight << 32) | ((long) from.next() << 16) | to.next();
        }
        Arrays.sort(edges);

        int[] parent = new int[gNodes + 1];
        int[] size = new int[gNodes + 1];
        for (int node = 1; node <= gNodes; node++) {
            parent[node] = node;
            size[node] = 1;
        }
        for (long edge : edges) {
            int first = root(parent, (int) (edge >>> 16) & 0xffff);
            int second = root(parent, (int) edge & 0xffff);
            if (first == second) {
                continue;
            }
            if (size[first] < size[second]) {
                int temporary = first;
                first = second;
                second = temporary;
            }
            parent[second] = first;
            size[first] += size[second];
            if (root(parent, 1) == root(parent, gNodes)) {
                System.out.println(edge >>> 32);
                return;
            }
        }
        System.out.println("NO PATH EXISTS");
    }

    private static int root(int[] parent, int node) {
        while (node != parent[node]) {
            parent[node] = parent[parent[node]];
            node = parent[node];
        }
        return node;
    }
}
```

## 11. Code walkthrough

- Each packed long remains positive, so natural order sorts fares numerically.
- The bit masks separate both endpoint IDs without interpreting them as signed shorts.
- The start and target can only become connected after a successful union.

## 12. Detailed dry run

### Input

```text
4 5
1 2 9
2 4 2
1 3 5
3 4 6
2 3 4
```

### Initial state

Each station starts in its own component. The sorted fares are 2, 4, 5, 6, 9.

### Step-by-step execution

| Step | Current element/state | Operation | Updated state | Result |
|---:|---|---|---|---|
| 1 | Fare 2, edge 2–4 | Union endpoints | {2,4}, {1}, {3} | Not connected |
| 2 | Fare 4, edge 2–3 | Union endpoints | {2,3,4}, {1} | Not connected |
| 3 | Fare 5, edge 1–3 | Union endpoints | {1,2,3,4} | 5 |

### Final output

```text
5
```

## 13. Proof of correctness

A fare w raises total paid from p to max(p,w), so induction on edges shows that total fare equals the bottleneck of the route. After processing edges below a threshold, DSU represents exactly their connected components because every union adds one graph edge. At the first connecting edge of weight w, a path exists with fare at most w. No path can use only edges lighter than w because all those edges were already processed without a connection. This proves optimality even when several edges share w. Failure after all edges means no route exists.

## 14. Time and space complexity analysis

### Time complexity

V is the station count, E the edge count, D the distinct fare count and W the largest fare. Packing is O(E), sorting is O(E log(E+1)) and DSU scanning is O(V+E·α(V)) amortized. The sort dominates.

### Space complexity

The packed array stores E edges and DSU stores O(V) integers. Input lists are caller-owned.

### Approach comparison

| Approach | Time | Auxiliary space | Trade-off |
|---|---|---|---|
| Baseline | O(E log(E+1) + D(V+E)) | O(V+E) | Direct threshold oracle |
| Binary search with BFS | O((V+E) log(W+1)) for threshold search | O(V+E) | Rebuilds traversal state at each threshold |
| Recommended | O(V + E log(E+1)) | O(V + E) | One order-preserving connectivity sweep |

## 15. Edge cases and boundary conditions

- An isolated destination forces the failure token.
- Parallel fares are considered in sorted order, so the cheaper one comes first.
- If the start is the destination, no fare is paid.

## 16. Test cases and expected results

The fixtures below ran locally on all three Java runtimes. Input and output cells preserve line order.

| Test case | Input | Expected output | Purpose | Verification |
|---|---|---|---|---|
| TC01 | 5 5<br>1 2 60<br>3 5 70<br>1 4 120<br>4 5 150<br>2 3 80 | 80 | Official sample | TESTED |
| TC02 | 5 6<br>1 2 30<br>2 3 50<br>3 4 70<br>4 5 90<br>1 3 70<br>3 5 85 | 85 | Official sample | TESTED |
| TC03 | 4 2<br>1 2 3<br>2 3 4 | NO PATH EXISTS | Disconnected terminal | TESTED |
| TC04 | 2 2<br>1 2 90<br>2 1 3 | 3 | Parallel fares | TESTED |
| TC05 | 3 2<br>2 1 7<br>2 3 7 | 7 | All fares tie | TESTED |
| TC06 | 4 5<br>1 2 9<br>2 4 2<br>1 3 5<br>3 4 6<br>2 3 4 | 5 | Detailed dry run | TESTED |
| TC07 | Maximum station count on a chain (generated) | 49999 | Maximum station count on a chain | TESTED |

## 17. Common mistakes and interview pitfalls

- Summing all edge weights solves a different objective.
- Treating the listed edges as directed can falsely reject a route.
- Using an int when shifting a fare by 32 bits loses the fare field.

## 18. Interview follow-up questions and answers

- **Could edge sorting be avoided?** Yes. Binary-search the fare and test connectivity, or run bottleneck Dijkstra.
- **Can you print a witnessing path?** Keep the successful union edges, then search the resulting forest between the endpoints.
- **What if roads were directed?** Threshold reachability remains valid, but undirected DSU would no longer represent it.

## 19. Key takeaways and revision notes

Reduce the fare to a path maximum, then find the smallest edge threshold that connects the specified pair.

- Time O(V + E log(E+1)).
- Auxiliary space O(V + E).

## 20. References and validation status

- Official specification and Java starter. [HackerRank — Jack goes to Rapture](https://www.hackerrank.com/challenges/jack-goes-to-rapture/problem)
- **VERIFIED**. The public statement and Java submission contract agree for the implemented behavior.
- **COMPILED**. JDK 17 compiled the code in Java 8 and Java 17 release modes.
- **TESTED**. 2 official sample or worked-example fixture(s), 3 additional fixture(s), the dry run and 1 stress or numeric-width fixture(s) passed on each of Java 8, 17 and 21.
- **DIFFERENTIAL_TESTED**. 100 generated comparisons passed on each JVM with seed 1729. The reference used BFS from scratch at each candidate fare.
- HackerRank acceptance **UNVERIFIED**. No platform submission was made.
