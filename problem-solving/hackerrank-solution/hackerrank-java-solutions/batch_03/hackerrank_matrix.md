# Problem 66: Matrix

## 1. Problem overview

| Attribute | Details |
|---|---|
| Problem number | 66 |
| Platform | HackerRank |
| Problem title | Matrix |
| Difficulty | Hard |
| Category | Trees |
| Primary pattern | Two-state tree dynamic programming |
| Secondary patterns | Iterative postorder and weighted cuts |
| Data structures | Adjacency, traversal order, two cost arrays |
| Programming language | Java |
| Java compatibility | Java 17 target. Executed locally on Java 8, 17, and 21. |
| Optimal time complexity | O(n) |
| Auxiliary space complexity | O(n) |
| Problem URL | [Official HackerRank challenge](https://www.hackerrank.com/challenges/matrix/problem) |
| Verification status | Partial |

## 2. Problem statement

Remove edges of a weighted tree at minimum total cost so every remaining connected component contains at most one machine.

## 3. Constraints

- 2 ≤ n ≤ 100,000 and 2 ≤ k ≤ n.
- A tree has n−1 undirected roads.
- Edge costs are 1 through 1,000,000.
- City labels are 0 through n−1.

A valid answer can exceed int when every vertex has a machine. Use long internally and keep a checked adapter for the published signature.

## 4. Input and output format

### Input format

Read n and k, then n−1 triplets of endpoints and cost, then k machine labels on separate lines.

### Output format

The advertised adapter returns int. The long core is needed when the published bounds produce a wider answer.

### Function signature

```java
public static int minTime(List<List<Integer>> roads, List<Integer> machines)
```

### Sample input

The first official sample is shown below.

```text
5 3
2 1 8
1 0 5
2 4 5
1 3 4
2
4
0
```

### Sample output

```text
10
```

### Sample explanation

Keep the road of cost 8, but cut both machine-to-machine connections through the roads of cost 5. The leftover road of cost 4 can stay.

## 5. Interview explanation

I root the tree and summarize each processed subtree in two states. All components below its root are already valid, and the root’s component contains either zero or one machine. When merging a child, I can cut its edge and pay the cheaper of the child’s two states plus the edge cost. I can also keep the edge, but then the machine counts of the two open components must fit together. With only two states, each child merge is constant work. I build the traversal order iteratively and evaluate it backward for postorder. That gives linear work and avoids sorting roads. The costs use long because the input bounds allow totals above two billion. A cut contributes zero machines to the parent regardless of whether the child’s own boundary component contains a machine.

## 6. Algorithmic intuition and pattern recognition

The parent only needs to know how many machines are still connected to its boundary node. All components already cut off can be summarized by their optimal cost.

## 7. Approach 1 — Brute-force solution

### Intuition

Enumerate the set of removed roads and check every resulting component.

### Algorithm

1. Try each edge subset.
2. Traverse the retained tree.
3. Reject if a component has more than one machine.
4. Minimize total cut cost.

### Pseudocode

```text
for subset of edges:
    check components after cutting subset; minimize cost if valid
```

### Complexity

- Time O(n 2ⁿ).
- Auxiliary space O(n).

### Limitations

A tree already has exponentially many cut sets.

## 8. Approach 2 — Improved solution

Descending-cost Kruskal-style processing with a disjoint set also works. Do not merge two machine-containing components. It uses O(n log n) time and O(n) space, and is a good greedy alternative.

## 9. Approach 3 — Optimal solution

### 9.1 Core insight

Each subtree exports only whether its root still shares a component with a machine.

### 9.2 Algorithm

1. Root the tree and record a traversal order.
2. Visit vertices in reverse order and seed the state from whether the vertex has a machine.
3. Fold each child with cut or keep transitions.
4. Return the smaller root state.

### 9.3 Data structure selection

Adjacency lists represent the tree. Two long arrays store feasible state minima and a sentinel stands for impossible states.

### 9.4 Pseudocode

```text
merge child:
    childZero = min(child.zero, edgeCost + min(child.zero,child.one))
    nextOne = min(one + childZero, zero + child.one)
    nextZero = zero + childZero
```

### 9.5 Algorithm visualization

The problem-specific trace in section 12 shows the state transitions.

## 10. Optimal Java code solution

Replace the supplied Result class and keep the driver. Put any imports above the class. For the full published numeric range, change the starter assignment to `long result = Result.minTimeLong(roads, machines);`. The unchanged int adapter uses checked conversion.

```java
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

class Result {
    public static int minTime(List<List<Integer>> roads, List<Integer> machines) {
        return Math.toIntExact(minTimeLong(roads, machines));
    }

    public static long minTimeLong(List<List<Integer>> roads, List<Integer> machines) {
        int n = roads.size() + 1;
        List<List<Edge>> graph = new ArrayList<>(n);
        for (int i = 0; i < n; i++) {
            graph.add(new ArrayList<>());
        }
        for (List<Integer> road : roads) {
            int from = road.get(0);
            int to = road.get(1);
            int cost = road.get(2);
            graph.get(from).add(new Edge(to, cost));
            graph.get(to).add(new Edge(from, cost));
        }
        boolean[] machine = new boolean[n];
        for (int city : machines) {
            machine[city] = true;
        }

        int[] parent = new int[n];
        int[] order = new int[n];
        Arrays.fill(parent, -1);
        for (int i = 0, size = 1; i < n; i++) {
            int city = order[i];
            for (Edge edge : graph.get(city)) {
                if (edge.to != parent[city]) {
                    parent[edge.to] = city;
                    order[size++] = edge.to;
                }
            }
        }

        long unreachable = 1L << 50;
        long[] zero = new long[n];
        long[] one = new long[n];
        for (int i = n - 1; i >= 0; i--) {
            int city = order[i];
            long none = machine[city] ? unreachable : 0;
            long single = machine[city] ? 0 : unreachable;
            for (Edge edge : graph.get(city)) {
                int child = edge.to;
                if (parent[child] != city) {
                    continue;
                }
                long cut = edge.cost + Math.min(zero[child], one[child]);
                long fromZero = Math.min(zero[child], cut);
                single = Math.min(single + fromZero, none + one[child]);
                none += fromZero;
            }
            zero[city] = none;
            one[city] = single;
        }
        return Math.min(zero[0], one[0]);
    }

    private static final class Edge {
        final int to;
        final int cost;

        Edge(int to, int cost) {
            this.to = to;
            this.cost = cost;
        }
    }
}
```

## 11. Code walkthrough

A retained child can contribute one machine only when the parent-side state currently has zero. Each parent processes exactly its own children.

## 12. Detailed dry run

### Input

```text
3 2
0 1 9
1 2 3
0
2
```

### Initial state

Root at 0, processed order 2,1,0. Vertices 0 and 2 carry machines.

### Step-by-step execution

| Vertex | Child merge | Zero state | One state |
|---|---|---|---|
| 2 | leaf with machine | impossible | 0 |
| 1 | retain child or cut for 3 | 3 | 0 |
| 0 | keep 0–1 using child zero, or cut it for 9 | impossible | 3 |

### Final output

```text
3
```

## 13. Proof of correctness

At a leaf the state is determined by machine presence. Assume each child’s states give the least valid internal cost for its boundary requirement. Cutting its edge makes the child independent, contributes no machine and permits either child state. Retaining the edge merges the boundary components, so the count is their sum and it must be at most one. The transitions enumerate these cases and no other interaction exists between child trees. Induction over processed children and vertices establishes the optimal two states at the root. Both root states are valid complete answers.

## 14. Time and space complexity analysis

n counts cities, and a legal tree has n−1 edges.

### Time complexity

The adjacency construction, iterative rooting and postorder all scan each edge a constant number of times.

### Space complexity

Adjacency, order, parent and both DP arrays take O(n). The sentinel fits long and is greater than any feasible cut total.

### Approach comparison

| Approach | Time | Auxiliary space | Advantages | Limitations |
|---|---|---|---|---|
| Baseline | O(n 2ⁿ) | O(n) | Direct correctness reference | A tree already has exponentially many cut sets. |
| Descending-edge union-find | O(n log n) | O(n) | Greedy forest view | Sorts edges |
| Recommended | O(n) | O(n) | Each subtree exports only whether its root still shares a component with a machine. | Uses the verified input contract |

## 15. Edge cases and boundary conditions

- Two marked endpoints on one edge force its removal.
- An unmarked dangling branch never needs cutting.
- When every city has a machine all roads are cut.

## 16. Test cases and expected results

Slashes in test inputs and outputs separate lines. Additional expected results were independently derived and then compared through the Java driver.

| Test | Input | Expected output | Purpose | Verification |
|---|---|---|---|---|
| TC01 | `5 3 / 2 1 8 / 1 0 5 / 2 4 5 / 1 3 4 / 2 / 4 / 0` | `10` | Official sample 1 | TESTED |
| TC02 | `2 2 / 0 1 4 / 0 / 1` | `4` | Both cities marked | TESTED |
| TC03 | `3 2 / 0 1 9 / 1 2 3 / 0 / 2` | `3` | Keep the expensive road | TESTED |
| TC04 | `3 3 / 0 1 9 / 1 2 3 / 0 / 1 / 2` | `12` | All marked | TESTED |
| TC05 | `4 2 / 0 1 9 / 1 2 3 / 1 3 1 / 0 / 2` | `3` | Machine-free dangling branch | TESTED |

## 17. Common mistakes and interview pitfalls

- Components detached by a cut need their own optimal states.
- Use the old zero state before updating it.
- Do not truncate a wide answer to int.

## 18. Interview follow-up questions and answers

- How would you recover the selected roads? Save a winning cut/keep choice for each merge and reconstruct the states.
- Why doesn’t this DP generalize directly to graphs with cycles? A subtree then has more than one boundary and outside connections can interact.
- What changes if each component may have two machines? Keep states 0,1,2 and merge compatible counts.

## 19. Key takeaways and revision notes

Pass at most one marked terminal through each subtree’s boundary. Time O(n), extra space O(n).

## 20. References and validation status

- Specification **PARTIAL**. The verified int return cannot carry every legal result. Both the unchanged starter on representable cases and a long-output driver on a 2,148,000,000 case were exercised locally. [Official HackerRank challenge](https://www.hackerrank.com/challenges/matrix/problem).
- Compilation **COMPILED**. JDK 17 compiled Java 8 and Java 17 builds, which ran locally on Java 8, 17, and 21.
- Samples and additional cases **TESTED**. 1 official sample sets, 4 additional cases, the dry run, and 1 separate stress cases passed.
- Differential testing **DIFFERENTIAL_TESTED**. 100 generated comparisons passed with seed 1729. Reference method — Enumerate every cut subset and inspect the resulting components.
- HackerRank submission **UNVERIFIED**. No submission was made.
