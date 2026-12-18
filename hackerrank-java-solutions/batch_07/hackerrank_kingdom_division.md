# Problem 171: Kingdom Division

## 1. Problem overview

| Attribute | Details |
|---|---|
| Problem number | 171 |
| Platform | HackerRank |
| Problem title | Kingdom Division |
| Difficulty | Medium |
| Category | Trees |
| Primary pattern | Two-state tree coloring DP |
| Secondary patterns | Parent support, iterative postorder |
| Data structures | Adjacency lists and two modular arrays |
| Programming language | Java |
| Java compatibility | Java 17 target, tested on Java 8, 17 and 21 |
| Optimal time complexity | O(n) |
| Auxiliary space complexity | O(n) |
| Problem URL | [Official challenge](https://www.hackerrank.com/challenges/kingdom-division/problem) |
| Verification status | Verified |

## 2. Problem statement

Assign each city of a tree to either sibling. The assignment is safe if every city has at least one neighboring city assigned to the same sibling. Count safe assignments modulo 1,000,000,007.

## 3. Constraints

There are 2–100,000 cities, labeled 1 through n, and the roads form a connected tree. Deep trees can make recursive Java traversal unsafe.

## 4. Input and output format

### Input format

Read n and then n−1 pairs of connected city labels.

### Output format

Return the number of valid assignments modulo 1,000,000,007.

### Function signature

```java
public static int kingdomDivision(int n, List<List<Integer>> roads)
```

### Sample input

Official sample.

```text
5
1 2
1 3
3 4
3 5
```

### Sample output

```text
4
```

### Sample explanation

For the five-city sample, there are four valid assignments: two choices for the whole tree having one owner and two choices of owners for the distinct subtrees joined at 1–3.

## 5. Interview explanation

I root the tree and count assignments with a node's own color fixed. I need two states. If the parent has the same color, the node is already supported; if the parent differs, at least one child must match it. Each child can either share its parent's color and use the supported state, or take the other color and need support within its own subtree. Multiplying the sum of those choices over children counts every combination. For the unsupported-parent state I subtract combinations in which every child differs. A leaf therefore has one way when its parent matches and zero otherwise. The root has no parent, so it uses the requiring-a-child state, and symmetry doubles the count for its two possible colors.

## 6. Algorithmic intuition and pattern recognition

Subtrees are independent once the current color is fixed. The only dependency across the parent edge is whether it already makes the current city safe.

## 7. Approach 1 — Brute-force solution

### Intuition

Enumerate all two-color assignments and check every city's neighbors.

### Algorithm

1. Choose one of the two owners for each city.
2. Check for at least one same-owner neighbor per city.
3. Count valid assignments.

### Pseudocode

```text
for each bit mask of n city colors:
    if every city has a same-color neighbor: count++
```

### Complexity

Time O(n·2ⁿ). Auxiliary space O(n).

### Limitations

The assignment count grows exponentially.

## 8. Approach 2 — Improved solution

Run recursive DP with explicit states for the node's color and whether the parent matches.

Time O(n). Auxiliary space O(n). Color symmetry lets us omit the color dimension. Iterative evaluation also supports paths with 100,000 cities without JVM recursion.

## 9. Approach 3 — Optimal solution

### 9.1 Core insight

Count all child choices and subtract the all-opposite-child combinations when a matching parent is unavailable.

### 9.2 Algorithm

1. Root at city 1 and record a parent-first traversal order.
2. In reverse order compute all child combinations and combinations with no matching child.
3. Save the two states for the fixed color.
4. Return twice the root's no-parent-support state modulo M.

### 9.3 Data structure selection

withParent[v] fixes v's color and assumes a matching parent. withoutParent[v] requires support from at least one child. Both are computed from already-processed descendants.

### 9.4 Pseudocode

```text
for node in reverse rooted order:
    all = product(withParent[child] + withoutParent[child])
    none = product(withoutParent[child])
    withParent[node] = all mod M
    withoutParent[node] = (all-none) mod M
return 2*withoutParent[root] mod M
```

### 9.5 Algorithm visualization

```mermaid
flowchart TD
    A[Fix the current city color] --> B[Multiply same or opposite child choices]
    B --> C[State with matching parent: keep all combinations]
    B --> D[State without matching parent: remove all-opposite child choices]
    D --> E[At the root double for the two owner labels]
```

## 10. Optimal Java code solution

Replace the supplied `Result` class with the class below. Put its imports with the starter imports and retain the supplied driver.

```java
import java.util.*;

class Result {
    private static final long MOD = 1_000_000_007L;

    public static int kingdomDivision(int n, List<List<Integer>> roads) {
        List<List<Integer>> graph = new ArrayList<>();
        for (int city = 0; city <= n; city++) {
            graph.add(new ArrayList<>());
        }
        for (List<Integer> road : roads) {
            int u = road.get(0);
            int v = road.get(1);
            graph.get(u).add(v);
            graph.get(v).add(u);
        }

        int[] parent = new int[n + 1];
        int[] order = new int[n];
        order[0] = 1;
        int size = 1;
        for (int i = 0; i < size; i++) {
            int city = order[i];
            for (int child : graph.get(city)) {
                if (child != parent[city]) {
                    parent[child] = city;
                    order[size++] = child;
                }
            }
        }
        long[] withParent = new long[n + 1];
        long[] withoutParent = new long[n + 1];
        for (int i = n - 1; i >= 0; i--) {
            int city = order[i];
            long all = 1;
            long noneSame = 1;
            for (int child : graph.get(city)) {
                if (child != parent[city]) {
                    all = all * (withParent[child] + withoutParent[child]) % MOD;
                    noneSame = noneSame * withoutParent[child] % MOD;
                }
            }
            withParent[city] = all;
            withoutParent[city] = (all - noneSame + MOD) % MOD;
        }
        return (int) (2 * withoutParent[1] % MOD);
    }
}
```

## 11. Code walkthrough

- A child's withParent state corresponds to choosing that child's color equal to its parent's.
- A child of opposite color must use its withoutParent state.
- The two products start at one, contributing states one and zero for a leaf.

## 12. Detailed dry run

### Input

```text
6
1 2
2 3
1 4
4 5
1 6
```

### Initial state

Root 1 has children 2, 4 and 6. Nodes 2 and 4 each have one leaf child.

### Step-by-step execution

| Step | Current element/state | Operation | Updated state | Result |
|---:|---|---|---|---|
| 1 | Leaves 3,5,6 | Empty child products both 1 | withParent=1, withoutParent=0 | — |
| 2 | Cities 2 and 4 | Their only leaf must match | withParent=1, withoutParent=1 | — |
| 3 | Root 1 | all=2×2×1, none=1×1×0 | withoutParent=4 | 4 for one color |
| 4 | Choose root color | Multiply by 2 | Both colorings symmetric | 8 |

### Final output

```text
8
```

## 13. Proof of correctness

Fix the current node's color. For any child, assigning the same color gives exactly its withParent possibilities; assigning the opposite color gives exactly its withoutParent possibilities. Children occupy disjoint subtrees, so independent choices multiply. If the current node shares its parent's color, all combinations qualify. Otherwise it needs a same-color child, so exclude exactly the all-opposite case, counted by the product of withoutParent child states. Leaves and interior nodes therefore satisfy the recurrences by induction from the bottom. The root has no parent and may choose either labeled color, giving twice its withoutParent value.

## 14. Time and space complexity analysis

### Time complexity

Building the tree, rooting it and combining child states each visit O(n) edges or vertices. Modular products have fixed-size operands, so time is O(n).

### Space complexity

Adjacency and the parent, order and DP arrays all occupy O(n). No recursion stack is needed.

### Approach comparison

| Approach | Time | Auxiliary space | Trade-off |
|---|---|---|---|
| Baseline | O(n·2ⁿ) | O(n) | Direct validity oracle |
| Recursive tree DP | O(n) | O(n) | Natural recursion, depth-sensitive |
| Recommended | O(n) | O(n) | Handles the maximum tree depth iteratively |

## 15. Edge cases and boundary conditions

- Two connected cities must share a color, giving two assignments.
- A leaf cannot choose a different color from its parent.
- Giving every city to one owner is allowed and yields two assignments.

## 16. Test cases and expected results

The fixtures below ran locally on all three Java runtimes. Input and output cells preserve line order.

| Test case | Input | Expected output | Purpose | Verification |
|---|---|---|---|---|
| TC01 | 5<br>1 2<br>1 3<br>3 4<br>3 5 | 4 | Official sample | TESTED |
| TC02 | 2<br>1 2 | 2 | Two connected cities | TESTED |
| TC03 | 4<br>1 2<br>1 3<br>1 4 | 2 | Star forces all vertices to match | TESTED |
| TC04 | 4<br>1 2<br>2 3<br>3 4 | 4 | Four-city path can split in the middle | TESTED |
| TC05 | 6<br>1 2<br>2 3<br>1 4<br>4 5<br>1 6 | 8 | Detailed dry run | TESTED |
| TC06 | Maximum-depth chain (generated) | 112365460 | Maximum-depth chain | TESTED |

## 17. Common mistakes and interview pitfalls

- Requiring each child to match would rule out valid independently supported subtrees.
- Using the supported-parent state for the root adds invalid colorings.
- Subtracting modulo without normalizing can produce a negative result.

## 18. Interview follow-up questions and answers

- **Could you reconstruct one valid coloring?** All cities with the same owner already give a valid one; additional constraints would need recorded DP choices.
- **What if there were k owner colors?** For each fixed node color, multiply opposite-color child choices by k−1 and multiply the root result by k.
- **How would you count configurations with a fixed color on some vertices?** Keep a separate state for each permitted color rather than using color symmetry.

## 19. Key takeaways and revision notes

Track only whether the parent satisfies the local color condition, then enforce a matching child when needed.

- Time O(n).
- Auxiliary space O(n).

## 20. References and validation status

- Official specification and Java starter. [HackerRank — Kingdom Division](https://www.hackerrank.com/challenges/kingdom-division/problem)
- **VERIFIED**. The public statement and Java submission contract agree for the implemented behavior.
- **COMPILED**. JDK 17 compiled the code in Java 8 and Java 17 release modes.
- **TESTED**. 1 official sample or worked-example fixture(s), 3 additional fixture(s), the dry run and 1 stress or numeric-width fixture(s) passed on each of Java 8, 17 and 21.
- **DIFFERENTIAL_TESTED**. 100 generated comparisons passed on each JVM with seed 1729. The reference used enumeration of binary city colorings and verification at every vertex.
- HackerRank acceptance **UNVERIFIED**. No platform submission was made.
