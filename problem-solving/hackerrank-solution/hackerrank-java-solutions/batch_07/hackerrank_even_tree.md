# Problem 162: Even Tree

## 1. Problem overview

| Attribute | Details |
|---|---|
| Problem number | 162 |
| Platform | HackerRank |
| Problem title | Even Tree |
| Difficulty | Medium |
| Category | Trees |
| Primary pattern | Even-subtree edge cuts |
| Secondary patterns | Rooted traversal, parity aggregation |
| Data structures | Adjacency lists, parent order and parity array |
| Programming language | Java |
| Java compatibility | Java 17 target, tested on Java 8, 17 and 21 |
| Optimal time complexity | O(n) |
| Auxiliary space complexity | O(n) |
| Problem URL | [Official challenge](https://www.hackerrank.com/challenges/even-tree/problem) |
| Verification status | Verified |

## 2. Problem statement

Remove as many edges as possible from an even-sized tree while ensuring every resulting connected component contains an even number of vertices.

## 3. Constraints

The input is a connected tree rooted at label 1, with even n between 2 and 100 and n−1 undirected edges.

## 4. Input and output format

### Input format

Read t_nodes and t_edges, then one pair of endpoints per tree edge.

### Output format

Return the maximum feasible number of edge removals.

### Function signature

```java
static int evenForest(int t_nodes, int t_edges, List<Integer> t_from, List<Integer> t_to)
```

### Sample input

Official sample.

```text
10 9
2 1
3 1
4 3
5 2
6 1
7 2
8 6
9 8
10 8
```

### Sample output

```text
2
```

### Sample explanation

In the ten-vertex sample the subtree rooted at 3 contains 3 and 4. The subtree rooted at 6 contains 6, 8, 9 and 10. Cutting both links to 1 leaves components of sizes 2, 4 and 4.

## 5. Interview explanation

I root the tree at one. Removing an edge to a child separates that child's original subtree from the rest. In any valid solution, the child side must be a union of even components, so an odd subtree rules out its parent edge as a cut. For the other direction, I can cut every edge whose child subtree is even. The removed descendant subtrees each contain an even number of vertices, so subtracting them from an even enclosing subtree leaves an even component. This gives an upper bound and a construction that reaches it. I compute subtree parity bottom-up using a parent-before-child traversal order reversed for the DP. There’s no need for full subtree sizes or recursive traversal depth.

## 6. Algorithmic intuition and pattern recognition

Even-size detachments preserve every ancestor's subtree parity. Counting eligible edges in the original tree gives the maximum stable set of cuts.

## 7. Approach 1 — Brute-force solution

### Intuition

Enumerate edge subsets, then count connected components after each candidate removal.

### Algorithm

1. Choose an edge subset to remove.
2. Traverse all components in the resulting forest.
3. Keep the largest cut count for which every component is even.

### Pseudocode

```text
for subset of edges:
    components = traverse tree without subset
    if all sizes even: maximize |subset|
```

### Complexity

Time O(n·2ⁿ). Auxiliary space O(n).

### Limitations

Enumeration is only suitable for tiny trees.

## 8. Approach 2 — Improved solution

Use a recursive DFS that returns subtree size and counts each even nonroot subtree.

Time O(n). Auxiliary space O(n). This is equally efficient at the published size. The iterative version avoids reliance on call depth and stores only parity.

## 9. Approach 3 — Optimal solution

### 9.1 Core insight

The edge above every nonroot even subtree can be cut simultaneously. Edges above odd subtrees cannot be included in any valid solution.

### 9.2 Algorithm

1. Build undirected adjacency, record each parent and list vertices parent first.
2. Initialize the parity of each subtree to one for its own vertex.
3. Walk the order backwards; count nonroot even parities and propagate each parity to its parent.
4. Return the cut count.

### 9.3 Data structure selection

The parent array identifies each edge direction after rooting. XOR of parity bits adds their sizes modulo two.

### 9.4 Pseudocode

```text
order = parent-before-child traversal rooted at 1
parity[v] = 1 for each v
for v in reverse order except root:
    if parity[v] == 0: cuts++
    parity[parent[v]] ^= parity[v]
```

### 9.5 Algorithm visualization

Section 12 traces which edges of an eight-vertex chain separate even subtrees.

## 10. Optimal Java code solution

Paste the method into the supplied `Solution` class, retaining the input and output driver.

The method belongs inside the supplied `Solution` class. In the public Java 8 driver, fix the call arguments from `t_nodes, t_edges, t_from, t_to` to the declared locals `tNodes, tEdges, tFrom, tTo`. The method's published signature is unchanged. Local validation used this corrected driver.

```java
static int evenForest(int t_nodes, int t_edges, List<Integer> t_from, List<Integer> t_to) {
    List<List<Integer>> adjacent = new ArrayList<>();
    for (int i = 0; i <= t_nodes; i++) {
        adjacent.add(new ArrayList<>());
    }
    for (int i = 0; i < t_edges; i++) {
        int u = t_from.get(i);
        int v = t_to.get(i);
        adjacent.get(u).add(v);
        adjacent.get(v).add(u);
    }
    int[] parent = new int[t_nodes + 1];
    int[] order = new int[t_nodes];
    order[0] = 1;
    int count = 1;
    for (int i = 0; i < count; i++) {
        int node = order[i];
        for (int child : adjacent.get(node)) {
            if (child != parent[node]) {
                parent[child] = node;
                order[count++] = child;
            }
        }
    }

    int[] parity = new int[t_nodes + 1];
    Arrays.fill(parity, 1);
    int cuts = 0;
    for (int i = count - 1; i > 0; i--) {
        int node = order[i];
        if (parity[node] == 0) {
            cuts++;
        }
        parity[parent[node]] ^= parity[node];
    }
    return cuts;
}
```

## 11. Code walkthrough

- Starting from 1, the traversal skips the known parent edge, sufficient in a tree.
- Reverse order ensures every child's parity is already incorporated.
- The root has no parent edge and is never counted as a cut.

## 12. Detailed dry run

### Input

```text
8 7
1 2
2 3
3 4
4 5
5 6
6 7
7 8
```

### Initial state

Root at 1. Process nodes from 8 down to 2.

### Step-by-step execution

| Step | Current element/state | Operation | Updated state | Result |
|---:|---|---|---|---|
| 1 | 8 then 7 | Subtree sizes 1 and 2 | Eligible edge 6–7 | 1 |
| 2 | 6 then 5 | Subtree sizes 3 and 4 | Eligible edge 4–5 | 2 |
| 3 | 4 then 3 | Subtree sizes 5 and 6 | Eligible edge 2–3 | 3 |
| 4 | 2 | Subtree size 7 is odd | Keep edge 1–2 | 3 |

### Final output

```text
3
```

## 13. Proof of correctness

For any removed parent edge, all resulting components on the child side partition the original child subtree. Their sizes are even, so only even subtrees can be cut. Now cut every edge above an even child subtree. For any resulting component root, its original subtree was even, including the root of the whole tree. The component size is that original size minus the sizes of disjoint even subtrees removed underneath it. The difference is even. Thus every eligible edge can be cut simultaneously, attaining the upper bound. The reverse traversal computes the exact parity by summing children modulo two.

## 14. Time and space complexity analysis

### Time complexity

A tree has n−1 edges; building adjacency, traversal and parity aggregation each cost O(n).

### Space complexity

The adjacency, parent, traversal-order and parity storage are O(n).

### Approach comparison

| Approach | Time | Auxiliary space | Trade-off |
|---|---|---|---|
| Baseline | O(n·2ⁿ) | O(n) | Checks the exact optimization objective |
| Recursive subtree-size DFS | O(n) | O(n) | Simple postorder with a traversal stack |
| Recommended | O(n) | O(n) | Counts all and only feasible cut edges |

## 15. Edge cases and boundary conditions

- Two connected vertices allow zero cuts.
- A star with only odd leaf subtrees allows no cuts.
- Nested even subtrees can both be separated.

## 16. Test cases and expected results

The fixtures below ran locally on all three Java runtimes. Input and output cells preserve line order.

| Test case | Input | Expected output | Purpose | Verification |
|---|---|---|---|---|
| TC01 | 10 9<br>2 1<br>3 1<br>4 3<br>5 2<br>6 1<br>7 2<br>8 6<br>9 8<br>10 8 | 2 | Official sample | TESTED |
| TC02 | 2 1<br>2 1 | 0 | Minimum tree | TESTED |
| TC03 | 4 3<br>1 2<br>1 3<br>1 4 | 0 | Four-node star | TESTED |
| TC04 | 4 3<br>3 2<br>4 3<br>1 2 | 1 | One eligible disconnection | TESTED |
| TC05 | 8 7<br>1 2<br>2 3<br>3 4<br>4 5<br>5 6<br>6 7<br>7 8 | 3 | Detailed dry run | TESTED |
| TC06 | Maximum-size chain (generated) | 49 | Maximum-size chain | TESTED |

## 17. Common mistakes and interview pitfalls

- Counting the root as a cut adds a nonexistent edge.
- Computing parent parity before children misses subtree contributions.
- Orienting input edges as supplied rather than rooting the undirected tree can make the result order-dependent.

## 18. Interview follow-up questions and answers

- **Would the reasoning generalize to component sizes divisible by d?** Yes when the whole size is divisible by d; aggregate remainders modulo d.
- **Can you return the actual cut edges?** Save (parent[v],v) whenever v has even parity.
- **Which assumption fails for general connected graphs?** Removing an edge need not separate the graph, so the subtree criterion is tree-specific.

## 19. Key takeaways and revision notes

Cuts must separate even original subtrees. Removing any collection of even descendants preserves ancestor parity.

- Time O(n).
- Auxiliary space O(n).

## 20. References and validation status

- Official specification and Java starter. [HackerRank — Even Tree](https://www.hackerrank.com/challenges/even-tree/problem)
- **VERIFIED**. The public statement and Java submission contract agree for the implemented behavior.
- **COMPILED**. JDK 17 compiled the code in Java 8 and Java 17 release modes.
- **TESTED**. 1 official sample or worked-example fixture(s), 3 additional fixture(s), the dry run and 1 stress or numeric-width fixture(s) passed on each of Java 8, 17 and 21.
- **DIFFERENTIAL_TESTED**. 100 generated comparisons passed on each JVM with seed 1729. The reference used enumeration of edge cuts and component-size verification.
- HackerRank acceptance **UNVERIFIED**. No platform submission was made.
