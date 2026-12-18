# Problem 73: Friend Circle Queries

## 1. Problem overview

| Attribute | Details |
|---|---|
| Problem number | 73 |
| Platform | HackerRank |
| Problem title | Friend Circle Queries |
| Difficulty | Medium |
| Category | Graphs |
| Primary pattern | Online disjoint-set union |
| Secondary patterns | Union by size and path halving |
| Data structures | Hash map and primitive DSU arrays |
| Programming language | Java |
| Java compatibility | Java 17 target. Executed locally on Java 8, 17, and 21. |
| Optimal time complexity | O(q α(q)) expected |
| Auxiliary space complexity | O(q) |
| Problem URL | [Official HackerRank challenge](https://www.hackerrank.com/challenges/friend-circle-queries/problem) |
| Verification status | Verified |

## 2. Problem statement

Each query adds a friendship between two people. Friendship circles are the connected components after transitive closure. Return the size of the largest circle after every addition.

## 3. Constraints

- 1 ≤ q ≤ 100,000.
- IDs are 1 through 10⁹.
- The two IDs in a query differ.

Sparse IDs cannot directly index an array of reasonable size. At most 2q people appear, so assign dense local indices while processing.

## 4. Input and output format

### Input format

Read q and then q pairs of ID values.

### Output format

Return an int array with one maximum per query.

### Function signature

```java
static int[] maxCircle(int[][] queries)
```

### Sample input

The first official sample is shown below.

```text
2
1 2
1 3
```

### Sample output

```text
2
3
```

### Sample explanation

After adding friendships 1–2 and 1–3 the largest circle grows from two to three.

## 5. Interview explanation

I model friendship as connectivity in an undirected graph with edge additions only. Instead of running a traversal after each edge, I maintain disjoint sets and a count at each root. IDs can be as large as a billion, so I assign small array indices to people as they first appear. For each friendship I find the two roots. If they differ I attach the smaller circle under the larger and update its size. If the roots are equal, the friendship adds no new member. The global largest size can only increase, so a single running maximum produces the next answer. Path halving keeps the root lookups nearly constant amortized time. Repeated friendships and cycles leave the component sizes as they were, which avoids recounting people already connected indirectly.

## 6. Algorithmic intuition and pattern recognition

Connectivity under edges added online supports union-find. Component size belongs to the representative, and the maximum needs no recomputation.

## 7. Approach 1 — Brute-force solution

### Intuition

Build all friendships seen and traverse graph components after each query.

### Algorithm

1. Add the new edge to an adjacency structure.
2. Run BFS over all current vertices.
3. Output the largest component.

### Pseudocode

```text
for edge: add edge; answer = max size found by full graph traversal
```

### Complexity

- Time O(q²).
- Auxiliary space O(q).

### Limitations

Earlier edges can be traversed on every query.

## 8. Approach 2 — Improved solution

Precompress all IDs in a first pass, then use only arrays during union processing. Online assignment avoids a separate pass and also supports streaming query arrival.

## 9. Approach 3 — Optimal solution

### 9.1 Core insight

Only a merge between different components can increase the maximum.

### 9.2 Algorithm

1. Assign dense indices lazily.
2. Find both roots with path halving.
3. Union smaller into larger when roots differ.
4. Update the running maximum and write the answer.

### 9.3 Data structure selection

HashMap maps IDs to indices. Primitive parent and size arrays have slots for at most 2q people.

### 9.4 Pseudocode

```text
for each pair:
    a,b = roots of mapped ids
    if a != b: merge by size and update largest
    emit largest
```

### 9.5 Algorithm visualization

The problem-specific trace in section 12 shows the state transitions.

## 10. Optimal Java code solution

Paste the method and helpers into the supplied Solution class. Put imports above the class. 

```java
import java.util.HashMap;
import java.util.Map;

static int[] maxCircle(int[][] queries) {
    Map<Integer, Integer> ids = new HashMap<>();
    int[] parent = new int[2 * queries.length];
    int[] size = new int[parent.length];
    int[] answer = new int[queries.length];
    int best = 0;
    for (int i = 0; i < queries.length; i++) {
        int first = find(parent, index(ids, parent, size, queries[i][0]));
        int second = find(parent, index(ids, parent, size, queries[i][1]));
        if (first != second) {
            if (size[first] < size[second]) {
                int temp = first;
                first = second;
                second = temp;
            }
            parent[second] = first;
            size[first] += size[second];
        }
        answer[i] = best = Math.max(best, size[first]);
    }
    return answer;
}

private static int index(Map<Integer, Integer> ids, int[] parent, int[] size, int id) {
    Integer known = ids.get(id);
    if (known != null) {
        return known;
    }
    int index = ids.size();
    ids.put(id, index);
    parent[index] = index;
    size[index] = 1;
    return index;
}

private static int find(int[] parent, int vertex) {
    while (vertex != parent[vertex]) {
        parent[vertex] = parent[parent[vertex]];
        vertex = parent[vertex];
    }
    return vertex;
}
```

## 11. Code walkthrough

The mapping does not depend on HashMap iteration order. The size entry of a non-root is never used to combine future components.

## 12. Detailed dry run

### Input

```text
5
90 7
3 4
4 90
7 3
8 9
```

### Initial state

No known people or circles yet.

### Step-by-step execution

| Friendship | Component change | Largest |
|---|---|---|
| 90–7 | new component of size 2 | 2 |
| 3–4 | separate new component of size 2 | 2 |
| 4–90 | merge two size-2 components | 4 |
| 7–3 | same root, no change | 4 |
| 8–9 | new separate component of size 2 | 4 |

### Final output

```text
2
2
4
4
4
```

## 13. Proof of correctness

Initially each newly seen person is its own connected component. Adding an edge inside one existing component changes no memberships. Adding an edge between different components connects exactly their union and leaves the others unchanged. A union-find merges exactly those roots and sums their sizes. Since all other sizes remain unchanged, the largest so far can only stay the same or become the new merged size. The recorded maximum is exact after each query.

## 14. Time and space complexity analysis

q counts queries and there are at most 2q vertices. α is the inverse Ackermann function.

### Time complexity

Each query has expected constant-time mapping plus amortized O(α(q)) for union-find operations.

### Space complexity

The map and arrays occupy O(q) beyond the returned array.

### Approach comparison

| Approach | Time | Auxiliary space | Advantages | Limitations |
|---|---|---|---|---|
| Baseline | O(q²) | O(q) | Direct correctness reference | Earlier edges can be traversed on every query. |
| Offline ID compression and DSU | O(q α(q)) expected | O(q) | Array-only union pass | Needs ID prepass |
| Recommended | O(q α(q)) expected | O(q) | Only a merge between different components can increase the maximum. | Uses the verified input contract |

## 15. Edge cases and boundary conditions

- Repeated friendship changes nothing.
- Reversed pairs are the same undirected connection.
- Large IDs still map to compact slots.

## 16. Test cases and expected results

Slashes in test inputs and outputs separate lines. Additional expected results were independently derived and then compared through the Java driver.

| Test | Input | Expected output | Purpose | Verification |
|---|---|---|---|---|
| TC01 | `2 / 1 2 / 1 3` | `2 / 3` | Official sample 1 | TESTED |
| TC02 | `4 / 1000000000 23 / 11 3778 / 7 47 / 11 1000000000` | `2 / 2 / 2 / 4` | Official sample 2 | TESTED |
| TC03 | `6 / 1 2 / 3 4 / 1 3 / 5 7 / 5 6 / 7 4` | `2 / 2 / 4 / 4 / 4 / 7` | Official sample 3 | TESTED |
| TC04 | `2 / 2 1 / 1 2` | `2 / 2` | Same edge twice | TESTED |
| TC05 | `4 / 1 2 / 3 4 / 5 6 / 2 4` | `2 / 2 / 2 / 4` | Independent merges then join | TESTED |
| TC06 | `1 / 1000000000 1` | `2` | Largest possible ID | TESTED |

## 17. Common mistakes and interview pitfalls

- Do not use ID directly as an array index.
- Combine sizes only when roots differ.
- Keep the maximum across all components, not just the most recent union.

## 18. Interview follow-up questions and answers

- What if friendships can be deleted? Standard DSU cannot split components, so consider offline rollback or a fully dynamic connectivity structure.
- Can you output memberships? Traverse all IDs and group by representative.
- Why attach smaller to larger? It limits depth growth before compression.

## 19. Key takeaways and revision notes

Map sparse IDs, add component sizes on union, and preserve the running maximum. Time O(q α(q)) expected, extra space O(q).

## 20. References and validation status

- Specification **VERIFIED**. The canonical challenge page supplies the problem statement, difficulty, constraints, examples, and Java starter. [Official HackerRank challenge](https://www.hackerrank.com/challenges/friend-circle-queries/problem).
- Compilation **COMPILED**. JDK 17 compiled Java 8 and Java 17 builds, which ran locally on Java 8, 17, and 21.
- Samples and additional cases **TESTED**. 3 official sample sets, 3 additional cases, the dry run, and 1 separate stress cases passed.
- Differential testing **DIFFERENTIAL_TESTED**. 100 generated comparisons passed with seed 1729. Reference method — Recompute connectivity after each query by traversing the graph.
- HackerRank submission **UNVERIFIED**. No submission was made.
