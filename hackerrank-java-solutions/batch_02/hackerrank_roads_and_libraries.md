# Problem 35: Roads and Libraries

## 1. Problem overview

| Attribute | Details |
|---|---|
| Problem number | 35 |
| Platform | HackerRank |
| Problem title | Roads and Libraries |
| Difficulty | Medium |
| Category | Graphs |
| Primary pattern | Connected components via disjoint-set union |
| Secondary patterns | Spanning forests and cost comparison |
| Data structures | Parent and component-size arrays |
| Programming language | Java |
| Java compatibility | Java 17 target. Execution checked on Java 8, 17 and 21. |
| Optimal time complexity | O(n + m α(n)) |
| Auxiliary space complexity | O(n) |
| Problem URL | [Official HackerRank challenge](https://www.hackerrank.com/challenges/torque-and-development/problem) |
| Verification status | Verified |

## 2. Problem statement

Choose libraries and a subset of available undirected roads so every city can reach a library. Each library costs the same amount, as does each road. Minimize the total.

## 3. Constraints

- 1 ≤ q ≤ 10.
- 1 ≤ n ≤ 100,000, and 0 ≤ m ≤ min(100,000,n(n−1)/2).
- Library and road costs are 1 through 100,000.
- Each road joins two distinct one-based cities.

A total can reach 10¹⁰. When roads are at least as expensive as libraries, no road improves the all-library plan.

## 4. Input and output format

### Input format

Read q. Each case has n, m, library cost, road cost, then m candidate road pairs.

### Output format

Return minimum cost as long.

### Function signature


```java
public static long roadsAndLibraries(int n, int c_lib, int c_road, List<List<Integer>> cities)
```

The first official example is shown below.

### Sample input


```text
2
3 3 2 1
1 2
3 1
2 3
6 6 2 5
1 3
3 4
2 4
1 2
2 3
5 6
```

### Sample output


```text
4
12
```

### Sample explanation

The first map needs one library plus two roads for 4. In the second map a library in each city costs 12.

## 5. Interview explanation

I compare a road with an extra library first. If a road costs at least as much as a library, building a library in each city is optimal. Otherwise every connected component should use one library and connect its other cities using a spanning tree. I only need the number of components, not the actual paths. I use a disjoint-set structure and start with every city separate. Each successful union reduces the component count by one and represents one needed road. Cyclic edges do not help. The final cost is libraries for the remaining components and roads for successful unions. It uses O(n) storage and nearly linear time, and long is required for the total. When some cities are isolated, the component count includes them automatically. Each such city contributes a library and no road.

## 6. Algorithmic intuition and pattern recognition

Uniform road costs make connectivity the important part. A forest avoids redundant cycles, and each successful union removes the need for one library.

## 7. Approach 1 — Brute-force solution

### Intuition

Enumerate which roads to build.

### Algorithm

1. Try every subset of permitted roads.
2. Compute its connected components and add one library per component.
3. Keep the least road-plus-library cost.

### Pseudocode


```text
for each road subset:
    count components (including isolated vertices)
    total = road count * roadCost + components * libraryCost
return minimum total
```

### Complexity

- Time O(2ᵐ(n + m)).
- Auxiliary space O(n + m).

### Limitations

Exponential number of road subsets.

## 8. Approach 2 — Improved solution

When roads are cheaper, build adjacency lists and use BFS or DFS to count components, including isolated vertices. This takes deterministic O(n + m) time and O(n + m) auxiliary space.

## 9. Approach 3 — Optimal solution

### 9.1 Core insight

A successful union connects two existing groups, costing one road while eliminating the need for one library.

### 9.2 Algorithm

1. Return n times library cost if it is at most road cost.
2. Initialize each city in its own set.
3. For each road, find roots, skip equal roots, and attach the smaller set to the larger.
4. Charge one library per group and one road for each successful union.

### 9.3 Data structure selection

A parent array represents disjoint trees and sizes control merging. Path halving shortens later searches.

### 9.4 Pseudocode


```text
if library <= road: return n * library
components = n
for each edge:
    if union combines distinct roots: components--
return components * library + (n - components) * road
```

### 9.5 Algorithm visualization

The state transitions are shown in the dry-run table in section 12.

## 10. Optimal Java code solution

Replace the starter `Result` class with this class. Keep the supplied `Solution` driver. 


```java
import java.util.List;

class Result {
    public static long roadsAndLibraries(int n, int c_lib, int c_road, List<List<Integer>> cities) {
        if (c_lib <= c_road) {
            return (long) n * c_lib;
        }
        int[] parent = new int[n + 1];
        int[] size = new int[n + 1];
        for (int city = 1; city <= n; city++) {
            parent[city] = city;
            size[city] = 1;
        }
        int components = n;
        for (List<Integer> road : cities) {
            int first = find(parent, road.get(0));
            int second = find(parent, road.get(1));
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
            components--;
        }
        return (long) components * c_lib + (long) (n - components) * c_road;
    }

    private static int find(int[] parent, int city) {
        while (parent[city] != city) {
            parent[city] = parent[parent[city]];
            city = parent[city];
        }
        return city;
    }
}
```

## 11. Code walkthrough

Labels remain one-based, so the size arrays include index zero but never use it. Each accepted road reduces the component count exactly once. Widen both products before addition.

## 12. Detailed dry run

### Input


```text
1
5 4 6 2
1 2
2 3
1 3
4 5
```

### Initial state

Libraries cost 6 and roads cost 2. Start with five components.

### Step-by-step execution

| Candidate road | Decision | Components | Roads selected |
|---|---|---|---|
| 1–2 | Merge | 4 | 1 |
| 2–3 | Merge | 3 | 2 |
| 1–3 | Skip cycle | 3 | 2 |
| 4–5 | Merge | 2 | 3 |
| Final | Two libraries plus three roads | 2 | 2×6 + 3×2 = 18 |

### Final output


```text
18
```

## 13. Proof of correctness

Any redundant cycle in the built graph can be removed without losing library access. For the same reason each connected built component needs exactly one library in an optimum. If a component has k cities, its cheapest connecting forest consists of k−1 roads and one library. When a road costs at least a library, putting a library at each city cannot cost more. Otherwise joining any two components of the constructed forest by an available road strictly improves the plan by replacing a library with that cheaper road. Therefore each connected component of the available graph should become one built tree. DSU selects exactly a spanning forest of that graph, producing the minimum total.

## 14. Time and space complexity analysis

Let n be the number of cities, m the number of candidate roads and α the inverse Ackermann function.

### Time complexity

The cheap-library branch is O(1) inside the method. Otherwise initialization is O(n), and union by size with path halving uses O(m α(n)) amortized work.

### Space complexity

Parent and size take O(n) auxiliary space beyond the supplied road list.

### Approach comparison

| Approach | Time complexity | Auxiliary space | Advantages | Limitations |
|---|---|---|---|---|
| Baseline | O(2ᵐ(n + m)) | O(n + m) | Direct optimization model | Exponential number of road subsets. |
| Adjacency lists with BFS | O(n + m) | O(n + m) | Can list component members | Copies every road into adjacency storage |
| Recommended | O(n + m α(n)) | O(n) | No adjacency lists needed | Returns only the cost |

## 15. Edge cases and boundary conditions

- A city with no roads needs its own library.
- Equal costs allow an all-library optimum.
- A cycle contributes no extra accepted road.
- Large totals exceed int.

## 16. Test cases and expected results

A slash in the input or output column separates lines. Every listed case was executed locally through the official HackerRank Java 8 starter driver. Additional examples were independently derived before execution.

| Test case | Input | Expected output | Purpose | Verification |
|---|---|---|---|---|
| TC01 | `2 / 3 3 2 1 / 1 2 / 3 1 / 2 3 / 6 6 2 5 / 1 3 / 3 4 / 2 4 / 1 2 / 2 3 / 5 6` | `4 / 12` | Official sample 1 | TESTED |
| TC02 | `1 / 1 0 5 1` | `5` | Isolated singleton | TESTED |
| TC03 | `1 / 2 1 4 4 / 1 2` | `8` | Equal costs | TESTED |
| TC04 | `1 / 5 2 5 1 / 1 2 / 3 4` | `17` | Disconnected groups | TESTED |
| TC05 | `1 / 3 2 2 7 / 1 2 / 2 3` | `6` | Libraries cheaper | TESTED |

## 17. Common mistakes and interview pitfalls

- Initialize every city even if it never appears in an edge.
- Count only unions between distinct roots.
- Widen before multiplying the city count and cost.

## 18. Interview follow-up questions and answers

- How would nonuniform road prices change it? Add a virtual library vertex with an edge for each construction cost, then take a minimum spanning tree.
- Can you return a plan? Record the successful union edges and select one city per final group.
- Can traversals give a stronger time bound? Yes, BFS with adjacency lists counts components in O(n+m) at higher edge-storage cost.

## 19. Key takeaways and revision notes

Use one library per potential component only when a connecting road is cheaper than a library. Time O(n + m α(n)), auxiliary space O(n).

## 20. References and validation status

- Specification **VERIFIED**. The narrative return bullet uses int. The official Java starter returns long, consistent with the cost bounds. [HackerRank challenge](https://www.hackerrank.com/challenges/torque-and-development/problem).
- Java **COMPILED**. JDK 17 built the Java solution and its execution driver with both `--release 8` and `--release 17`. The Java 8 build ran on JDK 8. The Java 17 build ran on JDK 17 and JDK 21.
- Official samples **TESTED**. 1 official sample input/output sets passed.
- Additional cases **TESTED**. 4 table cases and the dry run passed. 1 stress cases passed.
- Differential testing **DIFFERENTIAL_TESTED**. 100 generated stdin cases matched an independent reference using seed 1729. Reference method — Enumerate road subsets and compute component counts directly.
- HackerRank submission **UNVERIFIED**. No submission was made.
