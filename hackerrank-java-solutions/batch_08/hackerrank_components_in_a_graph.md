# Problem 189: Components in a graph

## 1. Problem overview

| Attribute | Details |
|---|---|
| Problem number | 189 |
| Platform | HackerRank |
| Problem title | Components in a graph |
| Difficulty | Medium |
| Category | Graphs |
| Primary pattern | Disjoint set union with component sizes |
| Secondary patterns | Online connectivity, ignore singletons |
| Data structures | Parent and size arrays |
| Programming language | Java |
| Java compatibility | Java 17 target, tested on Java 8, 17 and 21 |
| Optimal time complexity | O(V+E·α(V)) |
| Auxiliary space complexity | O(V) |
| Problem URL | [Official challenge](https://www.hackerrank.com/challenges/components-in-graph/problem) |
| Verification status | Verified |

## 2. Problem statement

An undirected bipartite graph has positive numbered vertices. Find the smallest and largest sizes among connected components containing at least two vertices. Ignore isolated singletons.

## 3. Constraints

The statement gives 1≤N≤15,000 and labels in 1–2N, with the two endpoints of an edge in opposite label ranges. At least one edge is supplied. Only vertices incident to edges can matter.

## 4. Input and output format

### Input format

Read the number of edge records and then one endpoint pair per line.

### Output format

Return [smallest, largest] for non-singleton connected components.

### Function signature

```java
public static List<Integer> componentsInGraph(List<List<Integer>> gb)
```

### Sample input

Official sample.

```text
5
1 6
2 7
3 8
4 9
2 6
```

### Sample output

```text
2 4
```

### Sample explanation

Edges involving 1, 2, 6 and 7 join those vertices into a size-four component. Other reported components have size two, so return 2 4.

## 5. Interview explanation

The requirement is connected components, and I only need their sizes. I use union-find to merge the endpoints of each edge. Every root starts with size one. I attach a smaller component under a larger one and add their sizes, with path halving during finds. A duplicate or cyclic edge already has matching roots and must not add anything. Once all edges are processed, I scan roots with size at least two and update both extrema. The input gives edge count and labels, so I can allocate through the greatest observed label without needing the original partition size. Missing labels are isolated anyway. This avoids building a second adjacency representation and works even when many vertices connect to one hub. I scan for extrema afterward because an initially small component may merge into a larger one later.

## 6. Algorithmic intuition and pattern recognition

Only final representative sizes matter. Any unobserved or unattached label stays a singleton and is filtered out.

## 7. Approach 1 — Brute-force solution

### Intuition

For each vertex, rescan edge records to find its neighbors and traverse the graph.

### Algorithm

1. Choose each unvisited endpoint as a component root.
2. Find neighbors by searching the entire edge list for each visited vertex.
3. Keep component sizes of at least two.

### Pseudocode

```text
for each unvisited endpoint:
    BFS using a full edge scan to find every next neighbor
    update size extrema if size >= 2
```

### Complexity

Time O(VE). Auxiliary space O(V).

### Limitations

Rescanning edges for every vertex repeats the adjacency search many times.

## 8. Approach 2 — Improved solution

Build adjacency lists and run one BFS or DFS per unvisited vertex.

Time O(V+E). Auxiliary space O(V+E). Traversal is a good linear alternative and can also emit component members. DSU avoids storing both directions of every edge and incrementally combines sizes.

## 9. Approach 3 — Optimal solution

### 9.1 Core insight

Every successful union combines sizes once; after all edges, only non-singleton roots contribute to the answer.

### 9.2 Algorithm

1. Allocate parent and size arrays through the highest endpoint label.
2. For each edge, find its endpoint roots and merge distinct roots by size.
3. Scan final roots of size greater than one.
4. Return their minimum and maximum sizes.

### 9.3 Data structure selection

Current root sizes represent component cardinalities, and nonroot size slots are ignored.

### 9.4 Pseudocode

```text
for edge (u,v):
    a=find(u); b=find(v)
    if a != b: merge smaller into larger and add sizes
for root with size>1: update min,max
```

### 9.5 Algorithm visualization

Section 12 traces a transitive merge and a redundant edge.

## 10. Optimal Java code solution

Replace the supplied `Result` class with the class below. Put its imports with the starter imports and retain the supplied driver.

```java
import java.util.*;

class Result {
    public static List<Integer> componentsInGraph(List<List<Integer>> gb) {
        int highest = 0;
        for (List<Integer> edge : gb) {
            highest = Math.max(highest, Math.max(edge.get(0), edge.get(1)));
        }
        int[] parent = new int[highest + 1];
        int[] size = new int[highest + 1];
        for (int label = 1; label <= highest; label++) {
            parent[label] = label;
            size[label] = 1;
        }

        for (List<Integer> edge : gb) {
            int u = root(parent, edge.get(0));
            int v = root(parent, edge.get(1));
            if (u == v) {
                continue;
            }
            if (size[u] < size[v]) {
                int temp = u;
                u = v;
                v = temp;
            }
            parent[v] = u;
            size[u] += size[v];
        }

        int smallest = Integer.MAX_VALUE;
        int largest = 0;
        for (int label = 1; label <= highest; label++) {
            if (parent[label] == label && size[label] > 1) {
                smallest = Math.min(smallest, size[label]);
                largest = Math.max(largest, size[label]);
            }
        }
        return Arrays.asList(smallest, largest);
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

- Undirected connectivity is handled directly by unioning endpoint roots.
- Repeated edges produce equal roots and skip the size update.
- Label zero is unused and singleton roots are filtered explicitly.

## 12. Detailed dry run

### Input

```text
6
1 7
2 8
2 7
3 12
4 9
4 9
```

### Initial state

All labels through 12 start as singleton components.

### Step-by-step execution

| Step | Current element/state | Operation | Updated state | Result |
|---:|---|---|---|---|
| 1 | Edges 1–7 and 2–8 | Create two pairs | Component sizes 2 and 2 | — |
| 2 | Edge 2–7 | Merge the two existing roots | {1,2,7,8}, size 4 | — |
| 3 | Edges 3–12 and 4–9 | Create two more pairs | Sizes 4,2,2 | — |
| 4 | Repeat 4–9 then scan | No additional merge | Ignore singletons | 2 4 |

### Final output

```text
2 4
```

## 13. Proof of correctness

Before processing edges, the singleton partition matches connectivity of the empty graph. Adding an edge merges exactly the connected components containing its endpoints, if distinct. DSU performs the same merge and adds the sizes of disjoint sets. Path halving preserves representatives, so by induction final roots are precisely the components and their stored sizes are correct. Filtering roots below size two leaves exactly the requested population.

## 14. Time and space complexity analysis

### Time complexity

V denotes the maximum observed label, E the edge count and α the inverse Ackermann function. Initialization and scanning are O(V), and union/find processing is O(E·α(V)) amortized.

### Space complexity

Two arrays of size V+1 need O(V) auxiliary space. The edge list is provided by the caller.

### Approach comparison

| Approach | Time | Auxiliary space | Trade-off |
|---|---|---|---|
| Baseline | O(VE) | O(V) | Direct connectivity traversal |
| Adjacency-based traversal | O(V+E) | O(V+E) | Returns members if needed |
| Recommended | O(V+E·α(V)) | O(V) | Accumulates sizes without constructing adjacency lists |

## 15. Edge cases and boundary conditions

- One edge gives both answers equal to two.
- Disjoint edges all produce size-two components.
- A repeated edge changes no size.

## 16. Test cases and expected results

The fixtures below ran locally on all three Java runtimes. Input and output cells preserve line order.

| Test case | Input | Expected output | Purpose | Verification |
|---|---|---|---|---|
| TC01 | 5<br>1 6<br>2 7<br>3 8<br>4 9<br>2 6 | 2 4 | Official sample | TESTED |
| TC02 | 1<br>1 2 | 2 2 | One edge | TESTED |
| TC03 | 2<br>1 3<br>2 4 | 2 2 | Two disjoint pairs | TESTED |
| TC04 | 3<br>1 4<br>2 6<br>1 6 | 4 4 | Bridge transitively connects all four | TESTED |
| TC05 | 6<br>1 7<br>2 8<br>2 7<br>3 12<br>4 9<br>4 9 | 2 4 | Detailed dry run | TESTED |
| TC06 | Maximum label and one large nontrivial component (generated) | 15001 15001 | Maximum label and one large nontrivial component | TESTED |

## 17. Common mistakes and interview pitfalls

- Counting all roots includes isolated vertices and wrongly returns one.
- Adding sizes for an edge inside a component counts vertices twice.
- Using the edge count as the highest label can reject valid endpoints.

## 18. Interview follow-up questions and answers

- **How would you report all component sizes?** Collect size[root] instead of maintaining just two extrema.
- **When would a hash-backed DSU be preferable?** When labels are large and sparse relative to the array bound.
- **What if edge deletions were allowed?** Ordinary union-find cannot split components and needs a different dynamic or offline approach.

## 19. Key takeaways and revision notes

Merge components by representative and read sizes only at final roots with at least two members.

- Time O(V+E·α(V)).
- Auxiliary space O(V).

## 20. References and validation status

- Official specification and Java starter. [HackerRank — Components in a graph](https://www.hackerrank.com/challenges/components-in-graph/problem)
- **VERIFIED**. The public statement and Java submission contract agree for the implemented behavior.
- **COMPILED**. JDK 17 compiled the code in Java 8 and Java 17 release modes.
- **TESTED**. 1 official sample or worked-example fixture(s), 3 additional fixture(s), the dry run and 1 stress or numeric-width fixture(s) passed on each of Java 8, 17 and 21.
- **DIFFERENTIAL_TESTED**. 100 generated comparisons passed on each JVM with seed 1729. The reference used independent component exploration by edge scanning over observed labels.
- HackerRank acceptance **UNVERIFIED**. No platform submission was made.
