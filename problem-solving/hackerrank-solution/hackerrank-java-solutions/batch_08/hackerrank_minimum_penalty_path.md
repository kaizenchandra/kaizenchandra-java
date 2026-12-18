# Problem 200: Minimum Penalty Path

## 1. Problem overview

| Attribute | Details |
|---|---|
| Problem number | 200 |
| Platform | HackerRank |
| Problem title | Minimum Penalty Path |
| Difficulty | Medium |
| Category | Graphs |
| Primary pattern | Greedy bit elimination using filtered reachability |
| Secondary patterns | Bitwise OR, monotone mask feasibility |
| Data structures | Adjacency lists and bounded BFS arrays |
| Programming language | Java |
| Java compatibility | Java 17 target, tested on Java 8, 17 and 21 |
| Optimal time complexity | O(B(V+E)) |
| Auxiliary space complexity | O(V+E) |
| Problem URL | [Official challenge](https://www.hackerrank.com/challenges/beautiful-path/problem) |
| Verification status | Verified |

## 2. Problem statement

Find a route in an undirected graph whose penalty, the bitwise OR of its edge costs, is minimum. Return −1 when the two requested vertices are disconnected.

## 3. Constraints

There are 1–1,000 vertices and 1–10,000 edges, with distinct endpoints A and B for the query. Edge costs satisfy 1≤cost<1024, so at most ten bits matter. The graph can contain loops and parallel edges.

## 4. Input and output format

### Input format

Read N M, then M lines u v cost and a final pair A B.

### Output format

Return the smallest possible path penalty or −1 if no path exists.

### Function signature

```java
public static int beautifulPath(List<List<Integer>> edges, int A, int B)
```

### Sample input

Official sample.

```text
3 4
1 2 1
1 2 1000
2 3 3
1 3 100
1 3
```

### Sample output

```text
3
```

### Sample explanation

Going 1→2→3 using costs 1 and 3 gives 1 OR 3=3. The direct route and the other parallel edge cannot beat it.

## 5. Interview explanation

I would avoid keeping just one numeric cost per vertex, because a smaller prefix OR can lead to a worse result after another edge. Instead I ask whether a route exists using only edges whose cost bits all fit inside a candidate mask. That is an ordinary reachability check in a filtered graph. I start with all bits that appear in the input. If the destination is unreachable even then, there is no route. Otherwise I try clearing bits from the most significant down. If I can still connect, I leave that bit clear, since lowering it is worth more than any combination of lower bits. If clearing fails while all remaining low bits are available, there is no completion with that higher prefix and a zero at this position.

## 6. Algorithmic intuition and pattern recognition

OR-penalty feasibility depends on bit inclusion, not on a numeric distance ordering. Reachability under an allowed-bit mask supports greedy numeric minimization.

## 7. Approach 1 — Brute-force solution

### Intuition

Enumerate simple routes and compute the OR for each.

### Algorithm

1. Start from A and recursively explore paths without repeating vertices.
2. Accumulate edge bits along the current path.
3. Minimize the OR upon reaching B.

### Pseudocode

```text
DFS(node,visited,penalty):
    if node==B: improve answer
    otherwise try every edge to an unvisited neighbor with penalty OR edgeCost
```

### Complexity

Time Exponential path enumeration. Auxiliary space O(V+E).

### Limitations

Positive OR bits never disappear, but many distinct routes can still reach the same state.

## 8. Approach 2 — Improved solution

Perform reachability over states (vertex, exact OR mask) and take the smallest reached mask at the target.

Time O(2ᴮ(V+E)). Auxiliary space O(2ᴮV+E). State expansion handles the OR order correctly. Greedy mask elimination replaces the exponential mask table with B filtered searches.

## 9. Approach 3 — Optimal solution

### 9.1 Core insight

For a mask M, a route has OR contained in M exactly when every used edge's bit mask is contained in M.

### 9.2 Algorithm

1. Build the graph and OR all input costs into an initial allowed mask.
2. Check connectivity with all bits allowed.
3. Try clearing each currently allowed bit from highest to lowest.
4. Keep a bit cleared whenever filtered reachability still succeeds.

### 9.3 Data structure selection

Adjacency lists retain every edge cost because different parallel masks can help different completions. Each search uses a visited array and a primitive queue.

### 9.4 Pseudocode

```text
allowed = OR of all edge costs
if target unreachable with allowed: return -1
for bits high to low:
    candidate = allowed with bit cleared
    if target reachable using edges with (cost AND NOT candidate)==0:
        allowed = candidate
return allowed
```

### 9.5 Algorithm visualization

```mermaid
flowchart TD
    A[Allow every bit found in the graph] --> B{Is the target reachable?}
    B -->|No| C[Return minus one]
    B -->|Yes| D[Try clearing the next highest bit]
    D --> E{Reachable using only allowed bits?}
    E -->|Yes| F[Keep the bit clear]
    E -->|No| G[Restore the bit]
    F --> H{More bits?}
    G --> H
    H -->|Yes| D
    H -->|No| I[Return the remaining mask]
```

## 10. Optimal Java code solution

Replace the supplied `Result` class with the class below. Put its imports with the starter imports and retain the supplied driver.

```java
import java.util.*;

class Result {
    public static int beautifulPath(List<List<Integer>> edges, int A, int B) {
        int highest = Math.max(A, B);
        int allowed = 0;
        for (List<Integer> edge : edges) {
            highest = Math.max(highest, Math.max(edge.get(0), edge.get(1)));
            allowed |= edge.get(2);
        }
        List<List<int[]>> graph = new ArrayList<>();
        for (int node = 0; node <= highest; node++) {
            graph.add(new ArrayList<>());
        }
        for (List<Integer> edge : edges) {
            int u = edge.get(0);
            int v = edge.get(1);
            int cost = edge.get(2);
            graph.get(u).add(new int[] {v, cost});
            graph.get(v).add(new int[] {u, cost});
        }
        if (!reachable(graph, A, B, allowed)) {
            return -1;
        }
        for (int bit = Integer.highestOneBit(allowed); bit > 0; bit >>>= 1) {
            if ((allowed & bit) != 0 && reachable(graph, A, B, allowed ^ bit)) {
                allowed ^= bit;
            }
        }
        return allowed;
    }

    private static boolean reachable(List<List<int[]>> graph, int source, int target, int allowed) {
        boolean[] seen = new boolean[graph.size()];
        int[] queue = new int[graph.size()];
        queue[0] = source;
        int size = 1;
        seen[source] = true;
        for (int head = 0; head < size; head++) {
            int node = queue[head];
            if (node == target) {
                return true;
            }
            for (int[] edge : graph.get(node)) {
                int next = edge[0];
                if (!seen[next] && (edge[1] & ~allowed) == 0) {
                    seen[next] = true;
                    queue[size++] = next;
                }
            }
        }
        return false;
    }
}
```

## 11. Code walkthrough

- The mask check accepts a subset of allowed bits; it is not a numeric less-than comparison.
- Both directions of an undirected edge are represented.
- The graph size is inferred from the largest observed label or query endpoint, since skipped labels are isolated.

## 12. Detailed dry run

### Input

```text
3 4
1 2 1
1 2 2
2 3 2
1 3 4
1 3
```

### Initial state

All edge bits OR to 111 binary, and the unfiltered graph connects 1 to 3.

### Step-by-step execution

| Step | Current element/state | Operation | Updated state | Result |
|---:|---|---|---|---|
| 1 | Try clear bit 2 | Mask 011 removes direct edge cost 4 | Via vertex 2 still connects | Keep 011 |
| 2 | Try clear bit 1 | Mask 001 removes the edge from vertex 2 to 3 | No route | Restore 011 |
| 3 | Try clear bit 0 | Mask 010 allows both cost-two edges | Route 1→2→3 works | Keep 010 |
| 4 | Finish | Allowed mask 010 is feasible | All higher choices fixed | 2 |

### Final output

```text
2
```

## 13. Proof of correctness

If every route edge has only allowed bits, their OR also fits the mask. The converse follows because any disallowed bit on an edge would appear in the route OR. Thus filtered BFS exactly decides mask feasibility. At a bit decision, all lower bits that can appear in any input remain allowed. If clearing the current bit makes the target unreachable, no choice of lower bits with that higher prefix can restore feasibility, because removing allowed bits cannot add edges. If clearing succeeds, every outcome with a one there is numerically larger than some feasible zero choice. Induction over descending bits fixes the minimal feasible mask. An attained path must have that exact OR or would contradict minimality.

## 14. Time and space complexity analysis

### Time complexity

For V observed vertices, E edge records and B available bit positions, each BFS costs O(V+E) and at most B+1 checks are used. B is at most 10.

### Space complexity

The undirected adjacency lists and per-search arrays total O(V+E) auxiliary space.

### Approach comparison

| Approach | Time | Auxiliary space | Trade-off |
|---|---|---|---|
| Baseline | Exponential path enumeration | O(V+E) | Exact direct search for small graphs |
| Exact-OR state search | O(2ᴮ(V+E)) | O(2ᴮV+E) | Useful for independent differential verification |
| Recommended | O(B(V+E)) | O(V+E) | Uses at most ten greedy decisions over filtered reachability |

## 15. Edge cases and boundary conditions

- Disconnected endpoints return −1 before bit elimination.
- Parallel edge costs cannot be collapsed by numeric minimum.
- Self-loops cannot create a shorter OR route and do not disrupt visited marking.

## 16. Test cases and expected results

The fixtures below ran locally on all three Java runtimes. Input and output cells preserve line order.

| Test case | Input | Expected output | Purpose | Verification |
|---|---|---|---|---|
| TC01 | 3 4<br>1 2 1<br>1 2 1000<br>2 3 3<br>1 3 100<br>1 3 | 3 | Official sample | TESTED |
| TC02 | 3 1<br>1 2 3<br>1 3 | -1 | Unreachable target | TESTED |
| TC03 | 2 1<br>1 2 1023<br>1 2 | 1023 | Single maximum-weight edge | TESTED |
| TC04 | 3 3<br>1 1 1<br>1 2 8<br>2 3 8<br>1 3 | 8 | A self-loop is irrelevant | TESTED |
| TC05 | 3 4<br>1 2 1<br>1 2 2<br>2 3 2<br>1 3 4<br>1 3 | 2 | Detailed dry run | TESTED |
| TC06 | Maximum edges and vertices, irrelevant loops (generated) | 512 | Maximum edges and vertices, irrelevant loops | TESTED |

## 17. Common mistakes and interview pitfalls

- Ordinary single-label Dijkstra can discard a needed prefix. For instance 1<2 but 1 OR 2=3 exceeds 2 OR 2=2.
- Testing edge cost <= allowed permits edges carrying a forbidden lower bit.
- Clearing low bits first can retain a costly high bit unnecessarily.

## 18. Interview follow-up questions and answers

- **How would you print a witness route?** Run one final BFS with the optimal mask and store parents to reconstruct its path.
- **What changes for directed edges?** Use only listed directions in the reachability graph; the bit argument is unchanged.
- **Would this method minimize the maximum edge instead?** That objective uses a numeric threshold rather than a bit set; threshold search can use a different filtration.

## 19. Key takeaways and revision notes

Use set inclusion for edge feasibility and descending bit priority for numeric optimality.

- Time O(B(V+E)).
- Auxiliary space O(V+E).

## 20. References and validation status

- Official specification and Java starter. [HackerRank — Minimum Penalty Path](https://www.hackerrank.com/challenges/beautiful-path/problem)
- **VERIFIED**. The public statement and Java submission contract agree for the implemented behavior.
- **COMPILED**. JDK 17 compiled the code in Java 8 and Java 17 release modes.
- **TESTED**. 1 official sample or worked-example fixture(s), 3 additional fixture(s), the dry run and 1 stress or numeric-width fixture(s) passed on each of Java 8, 17 and 21.
- **DIFFERENTIAL_TESTED**. 100 generated comparisons passed on each JVM with seed 1729. The reference used reachability over exact accumulated OR masks and a minimum over destination states.
- HackerRank acceptance **UNVERIFIED**. No platform submission was made.
