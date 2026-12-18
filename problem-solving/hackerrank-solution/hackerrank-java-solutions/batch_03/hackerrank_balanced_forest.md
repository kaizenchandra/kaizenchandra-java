# Problem 68: Balanced Forest

## 1. Problem overview

| Attribute | Details |
|---|---|
| Problem number | 68 |
| Platform | HackerRank |
| Problem title | Balanced Forest |
| Difficulty | Hard |
| Category | Trees |
| Primary pattern | Subtree sums with disjoint and ancestor lookups |
| Secondary patterns | Iterative DFS and algebraic cases |
| Data structures | DFS arrays and two sum maps |
| Programming language | Java |
| Java compatibility | Java 17 target. Executed locally on Java 8, 17, and 21. |
| Optimal time complexity | O(n) expected |
| Auxiliary space complexity | O(n) |
| Problem URL | [Official HackerRank challenge](https://www.hackerrank.com/challenges/balanced-forest/problem) |
| Verification status | Partial |

## 2. Problem statement

Add one node, then cut two edges so the three resulting components have equal sum. Find the least positive addition or return −1 when no positive addition works. The statement’s nonzero wording and the intended sign are addressed below.

## 3. Constraints

- 1 ≤ q ≤ 5.
- 1 ≤ n ≤ 50,000.
- 1 ≤ c[i] ≤ 10⁹.
- Input edges form a valid undirected tree.

A quadratic pair-of-cuts scan is too slow. Subtree sums and feasible additions can exceed int, so the core uses long.

## 4. Input and output format

### Input format

Read q. Each case has n, a line of n node values, then n−1 one-based endpoint pairs.

### Output format

The provided adapter returns int. The long method returns the full-range answer, including −1 for no feasible positive addition.

### Function signature

```java
public static int balancedForest(List<Integer> c, List<List<Integer>> edges)
```

### Sample input

The first official sample is shown below.

```text
2
5
1 2 2 1 1
1 2
1 3
3 5
1 4
3
1 3 5
1 3
1 2
```

### Sample output

```text
2
-1
```

### Sample explanation

In the first case two components can have sum 3 while the third has sum 1. Add 2 to it. The second sample has no valid positive addition.

## 5. Interview explanation

I root the tree so every original cut corresponds to removing a non-root subtree from its parent. Two original cuts are either in disjoint subtrees or in an ancestor and descendant. In each setup, the new node can change only one component, so the other two must already have equal sums. Taking each possible equality gives a small number of candidate subtree sums to look up. I scan nodes in DFS preorder and maintain two maps: completed subtrees are disjoint from the current one, and unfinished ancestors contain it. I also check whether one original cut splits the tree in half, which would allow cutting off the new node itself. This reduces pair enumeration to expected linear work. The equal-component equations also give the precise deficit to add, so I update the minimum only after verifying that the deficit is positive.

## 6. Algorithmic intuition and pattern recognition

Cut equations depend on how the cut subtrees are related. DFS interval containment distinguishes nested from disjoint cuts without comparing each pair.

## 7. Approach 1 — Brute-force solution

### Intuition

Enumerate one and two original cut edges.

### Algorithm

1. Try two old cuts, compute the three component sums, and raise the smallest when the other two are equal.
2. Try one old cut plus the new edge if the two old components are equal.

### Pseudocode

```text
for each pair of cut edges:
    compute three component sums
    if two match and third is lower: consider the deficit
```

### Complexity

- Time O(n³) with traversals.
- Auxiliary space O(n).

### Limitations

Repeated tree traversals and a quadratic number of pairs.

## 8. Approach 2 — Improved solution

Precompute subtree sums and entry/exit intervals, then enumerate cut pairs and compute their component sums algebraically in O(1). This reduces time to O(n²).

## 9. Approach 3 — Optimal solution

### 9.1 Core insight

For each current subtree sum a, every feasible partner falls into one of six equations, three for disjoint and three for nested cuts.

### 9.2 Algorithm

1. Root the tree, build DFS order and calculate each subtree’s sum and interval end.
2. Walk preorder, moving finished intervals from active ancestors into the disjoint set.
3. Check each algebraic sum lookup and the half-total cut.
4. Retain the smallest positive deficit.

### 9.3 Data structure selection

A counted ancestor map handles sums by active DFS path, and a set records completed subtree sums. The root is excluded as a cut.

### 9.4 Pseudocode

```text
disjoint candidates b: a, S−2a, (S−a)/2
nested outer b: 2a, S−a, (S+a)/2
for first two candidates of either type: target = a
for third candidate: require S−a even and target = (S−a)/2
consider positive addition 3*target − S
```

### 9.5 Algorithm visualization

```mermaid
flowchart TD
    A["Enter subtree with sum a"] --> B["Expire completed intervals"]
    B --> C["Check disjoint sums in the finished set"]
    B --> D["Check containing sums in the ancestor map"]
    B --> E["Check whether one cut divides the original sum in half"]
    C --> F["Keep the least feasible positive addition"]
    D --> F
    E --> F
```

## 10. Optimal Java code solution

Replace the supplied Result class and keep the driver. Put any imports above the class. For full-width output, change the starter assignment to `long result = Result.balancedForestLong(c, edges);`. The checked int adapter is reserved for representable outputs.

```java
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

class Result {
    public static int balancedForest(List<Integer> c, List<List<Integer>> edges) {
        return Math.toIntExact(balancedForestLong(c, edges));
    }

    public static long balancedForestLong(List<Integer> c, List<List<Integer>> edges) {
        int n = c.size();
        List<List<Integer>> graph = new ArrayList<>(n);
        long[] sum = new long[n];
        int nodeCount = 0;
        for (int value : c) {
            sum[nodeCount++] = value;
            graph.add(new ArrayList<>());
        }
        for (List<Integer> edge : edges) {
            int u = edge.get(0) - 1;
            int v = edge.get(1) - 1;
            graph.get(u).add(v);
            graph.get(v).add(u);
        }

        int[] parent = new int[n];
        int[] size = new int[n];
        int[] order = new int[n];
        int[] stack = new int[n];
        parent[0] = -1;
        int top = 1;
        int next = 0;
        while (top > 0) {
            int u = stack[--top];
            order[next++] = u;
            size[u] = 1;
            for (int v : graph.get(u)) {
                if (v != parent[u]) {
                    parent[v] = u;
                    stack[top++] = v;
                }
            }
        }
        for (int i = n - 1; i > 0; i--) {
            int u = order[i];
            sum[parent[u]] += sum[u];
            size[parent[u]] += size[u];
        }

        long total = sum[0];
        long best = Long.MAX_VALUE;
        Map<Long, Integer> active = new HashMap<>();
        Set<Long> finished = new HashSet<>();
        int[] end = new int[n];
        for (int position = 1; position < n; position++) {
            while (top > 0 && end[stack[top - 1]] <= position) {
                long expired = sum[stack[--top]];
                int copies = active.get(expired);
                if (copies == 1) {
                    active.remove(expired);
                } else {
                    active.put(expired, copies - 1);
                }
                finished.add(expired);
            }

            int u = order[position];
            long a = sum[u];
            if (2 * a == total) {
                best = Math.min(best, a);
            }
            long addition = 3 * a - total;
            if (addition > 0 && (finished.contains(a) || finished.contains(total - 2 * a)
                    || active.containsKey(2 * a) || active.containsKey(total - a))) {
                best = Math.min(best, addition);
            }
            if ((total - a) % 2 == 0) {
                long target = (total - a) / 2;
                addition = 3 * target - total;
                if (addition > 0 && (finished.contains(target) || active.containsKey(a + target))) {
                    best = Math.min(best, addition);
                }
            }

            end[u] = position + size[u];
            stack[top++] = u;
            active.merge(a, 1, Integer::sum);
        }
        return best == Long.MAX_VALUE ? -1 : best;
    }
}
```

## 11. Code walkthrough

The DFS order makes each subtree contiguous. End indices tell the scan which ancestors to expire before checking the current node. At a cut where 2a = S, an isolated new node of value a suffices.

## 12. Detailed dry run

### Input

```text
1
5
1 2 2 1 1
1 2
1 3
3 5
1 4
```

### Initial state

S=7. Non-root subtree sums are node 2→2, 3→3, 4→1, and 5→1. Children are explored in reverse edge insertion order.

### Step-by-step execution

| Visited | Pertinent map state before check | Decision |
|---|---|---|
| 4 (sum 1) | empty | no partner |
| 3 (sum 3) | finished contains 1 | disjoint other sum S−2a=1 gives addition 2 |
| 5 (sum 1) | active contains ancestor sum 3 | no equal-sum partner here |
| 2 (sum 2) | finished contains 1 and 3 | no improvement |

### Final output

```text
2
```

## 13. Proof of correctness

For disjoint cuts, the component sums are a,b,S−a−b. For nested cuts with current inner sum a and outer sum b, they are a,b−a,S−b. A positive addition can balance the forest exactly when the two untouched components have a common target T and the remaining one is smaller. Solving each of the three pairwise equalities in each case gives exactly the six map checks, with parity enforced for half-sums and deficit 3T−S. In preorder, the earlier cut is either an ancestor or an already-finished disjoint subtree, so each pair is considered in its proper category once. If the new edge is cut, one original cut must divide the old weight into equal halves, and the isolated added node has that common half-sum. Thus every supported positive solution is considered and every returned candidate has a valid cut configuration.

## 14. Time and space complexity analysis

Let n be the node count of one case.

### Time complexity

Adjacency construction, DFS and reverse sum accumulation are linear. Each node enters and leaves the active collection at most once and makes a constant number of expected O(1) hash lookups.

### Space complexity

Adjacency, preorder arrays and hash collections need O(n) extra space. Long accommodates the maximum total 5×10¹³ and the candidate expressions.

### Approach comparison

| Approach | Time | Auxiliary space | Advantages | Limitations |
|---|---|---|---|---|
| Baseline | O(n³) with traversals | O(n) | Direct correctness reference | Repeated tree traversals and a quadratic number of pairs. |
| Pair enumeration over DFS intervals | O(n²) | O(n) | Straightforward cut equations | Too many pairs |
| Recommended | O(n) expected | O(n) | For each current subtree sum a, every feasible partner falls into one of six equations, three for disjoint and three for nested cuts. | Uses the verified input contract |

## 15. Edge cases and boundary conditions

- With one original node, two edges cannot be cut.
- Equal halves can use the new edge as one cut.
- A perfectly balanced pair of old cuts gives a zero deficit, excluded by the nonzero requirement.
- Subtree sums can be larger than int.

## 16. Test cases and expected results

Slashes in test inputs and outputs separate lines. Additional expected results were independently derived and then compared through the Java driver.

| Test | Input | Expected output | Purpose | Verification |
|---|---|---|---|---|
| TC01 | `2 / 5 / 1 2 2 1 1 / 1 2 / 1 3 / 3 5 / 1 4 / 3 / 1 3 5 / 1 3 / 1 2` | `2 / -1` | Official sample 1 | TESTED |
| TC02 | `1 / 1 / 5` | `-1` | Single original node | TESTED |
| TC03 | `1 / 2 / 4 4 / 1 2` | `4` | New node is an isolated half | TESTED |
| TC04 | `1 / 3 / 1 3 3 / 1 2 / 1 3` | `2` | Positive disjoint deficit | TESTED |
| TC05 | `1 / 3 / 1 2 4 / 1 2 / 2 3` | `-1` | No feasible positive cut arrangement | TESTED |

## 17. Common mistakes and interview pitfalls

- Do not count the root as a cut.
- Keep ancestor and disjoint sums separate.
- Require a positive deficit under this interpretation.
- Check parity before dividing.

## 18. Interview follow-up questions and answers

- What if zero is permitted? Accept a zero deficit in the pair checks.
- What if signed additions are permitted? Consider unequal sums on either side of the target and keep the least nonzero deficit, with a distinct internal impossible sentinel.
- Is a deterministic alternative possible? Replace hash collections with ordered maps and accept O(n log n).

## 19. Key takeaways and revision notes

Classify two cuts by DFS interval relation, then test equal-component equations. Time O(n) expected, extra space O(n).

## 20. References and validation status

- Specification **PARTIAL**. The statement says nonzero without spelling out the sign of the inserted value. This guide uses positive additions, consistent with raising the smaller component in the examples, and excludes zero. The starter returns int although a valid positive answer can exceed it. The long driver passed a 3,000,000,000 test. [Official HackerRank challenge](https://www.hackerrank.com/challenges/balanced-forest/problem).
- Compilation **COMPILED**. JDK 17 compiled Java 8 and Java 17 builds, which ran locally on Java 8, 17, and 21.
- Samples and additional cases **TESTED**. 1 official sample sets, 4 additional cases, the dry run, and 1 separate stress cases passed.
- Differential testing **DIFFERENTIAL_TESTED**. 100 generated comparisons passed with seed 1729. Reference method — Enumerate one- and two-edge cuts and independently sum all components.
- HackerRank submission **UNVERIFIED**. No submission was made.
