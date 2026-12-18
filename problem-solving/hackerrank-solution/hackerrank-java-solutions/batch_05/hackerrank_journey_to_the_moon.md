# Problem 123: Journey to the Moon

## 1. Problem overview

| Attribute | Details |
|---|---|
| Problem number | 123 |
| Platform | HackerRank |
| Problem title | Journey to the Moon |
| Difficulty | Medium |
| Category | Graphs |
| Primary pattern | DSU and cross-component pair counting |
| Secondary patterns | Online merge invariant, numerical width |
| Data structures | Parent and component-size arrays |
| Programming language | Java |
| Java compatibility | Java 17 target, tested on Java 8, 17 and 21 |
| Optimal time complexity | O(n + p·α(n)) |
| Auxiliary space complexity | O(n) |
| Problem URL | [Official challenge](https://www.hackerrank.com/challenges/journey-to-the-moon/problem) |
| Verification status | Partial |

## 2. Problem statement

Partner records identify astronauts from the same country, with same-country relationships transitive. Astronauts without connecting records count as singleton countries. Count unordered pairs with astronauts from different countries.

## 3. Constraints

There are 1–100,000 astronauts with labels 0 through n−1 and 1–10,000 same-country pairs. A valid input with n=100,000 and a single distinct pair produces 4,999,949,999. The published int return cannot hold that value.

## 4. Input and output format

### Input format

Read n and p, then p pairs of zero-based astronaut IDs.

### Output format

Print the number of valid pairs as a decimal integer. The published Java function returns int, so the full numeric range needs the driver adaptation below.

### Function signature

```java
public static int journeyToMoon(int n, List<List<Integer>> astronaut)
```

### Sample input

Official sample.

```text
5 3
0 1
2 3
0 4
```

### Sample output

```text
6
```

### Sample explanation

The relations form countries {0,1,4} and {2,3}. Choosing one astronaut from each of these gives 3×2=6 pairs.

## 5. Interview explanation

Each same-country relationship adds an undirected connection, so countries are the connected components. I start with every person in a singleton component and count all unordered pairs. Every time two different components merge, exactly the pairs with one endpoint in each of those two components become invalid. There are size one times size two such pairs, so I subtract that product before joining the roots. A repeated relationship inside one component changes nothing. I use union by size and path compression for the component state. The key numeric detail is that both the initial pair count and some component products can exceed int, so both multiplications need to happen in long. This uses linear DSU storage and almost constant amortized work per relation. Singleton astronauts are included from the initial state, even if they never occur in the input pairs.

## 6. Algorithmic intuition and pattern recognition

Instead of enumerating all pairs or even all pairs of components, maintain the number of valid cross-country pairs as connectivity collapses. Each successful merge accounts for a disjoint set of pairs that stop qualifying.

## 7. Approach 1 — Brute-force solution

### Intuition

Find connected components, then inspect all unordered pairs of astronauts and compare their component identifiers.

### Algorithm

1. Build the same-country graph.
2. Label its connected components by traversal.
3. Enumerate all i<j and count distinct labels.

### Pseudocode

```text
country = connected components of graph
count all pairs i < j with country[i] != country[j]
```

### Complexity

Time O(n² + p). Auxiliary space O(n+p).

### Limitations

At 100,000 people there are billions of candidate pairs.

## 8. Approach 2 — Improved solution

Use graph BFS to obtain country sizes, then form products against the number of people in earlier components.

Time O(n+p). Auxiliary space O(n+p). This is also efficient and has a linear bound. DSU avoids building a second edge representation and can maintain the pair count during merges.

## 9. Approach 3 — Optimal solution

### 9.1 Core insight

Merging components of sizes a and b invalidates exactly a·b pairs, and every newly invalid pair is subtracted at only one merge.

### 9.2 Algorithm

1. Initialize DSU with one singleton per astronaut and pair count n(n−1)/2 in long.
2. Find both roots for each record, skipping already equal roots.
3. Subtract their size product in long and union by size.
4. Return the remaining count using the appropriate output width.

### 9.3 Data structure selection

parent maintains the component forest, size tracks populations at roots, and a long holds the cross-component pair count.

### 9.4 Pseudocode

```text
pairs = n*(n-1)/2 using wide arithmetic
for relation (u,v):
    a,b = find(u),find(v)
    if a != b:
        pairs -= size[a] * size[b] using wide arithmetic
        union a,b by size
return pairs
```

### 9.5 Algorithm visualization

Section 12 traces the number of pairs invalidated by each successful merge.

## 10. Optimal Java code solution

Replace the supplied `Result` class with the class below. Put its imports with the starter imports and retain the supplied driver.

The exact `journeyToMoon` signature is a checked adapter for int-range outputs. For a full-range submission driver, replace `int result = Result.journeyToMoon(n, astronaut);` with `long result = Result.journeyToMoonLong(n, astronaut);`. The existing `String.valueOf(result)` then writes all digits. Both the unchanged driver and the long-output driver were tested locally.

```java
import java.util.*;

class Result {
    public static int journeyToMoon(int n, List<List<Integer>> astronaut) {
        return Math.toIntExact(journeyToMoonLong(n, astronaut));
    }

    public static long journeyToMoonLong(int n, List<List<Integer>> astronaut) {
        int[] parent = new int[n];
        int[] size = new int[n];
        for (int i = 0; i < n; i++) {
            parent[i] = i;
            size[i] = 1;
        }
        long pairs = (long) n * (n - 1) / 2;
        for (List<Integer> relation : astronaut) {
            int first = find(parent, relation.get(0));
            int second = find(parent, relation.get(1));
            if (first == second) {
                continue;
            }
            pairs -= (long) size[first] * size[second];
            if (size[first] < size[second]) {
                int temporary = first;
                first = second;
                second = temporary;
            }
            parent[second] = first;
            size[first] += size[second];
        }
        return pairs;
    }

    private static int find(int[] parent, int node) {
        while (node != parent[node]) {
            parent[node] = parent[parent[node]];
            node = parent[node];
        }
        return node;
    }
}
```

## 11. Code walkthrough

- Initialize the count before applying any relations using a cast before multiplication.
- If find gives the same root twice, the pair count already reflects that relationship.
- For a genuine merge, subtract the old size product before changing either root size.

## 12. Detailed dry run

### Input

```text
6 4
0 1
2 3
0 2
1 3
```

### Initial state

Six singleton countries give 15 possible cross-country pairs.

### Step-by-step execution

| Step | Current element/state | Operation | Updated state | Result |
|---:|---|---|---|---|
| 1 | 0–1 | Merge two singleton roots | Sizes 2,1,1,1,1 | 15−1=14 |
| 2 | 2–3 | Merge another two singletons | Sizes 2,2,1,1 | 14−1=13 |
| 3 | 0–2 | Join the two size-two components | Sizes 4,1,1 | 13−4=9 |
| 4 | 1–3 | Both already in same component | Sizes unchanged | 9 |

### Final output

```text
9
```

## 13. Proof of correctness

Initially every pair connects different DSU roots and there are n(n−1)/2 unordered pairs. If two distinct roots join, precisely the pairs joining one member of each component become same-country pairs. There are a·b and they are all distinct. No other pair's status changes. Relationships internal to one root have no effect. Induction shows the counter always equals the number of pairs across current connected components, and the final components are the countries.

## 14. Time and space complexity analysis

### Time complexity

For n people and p relations, initialization costs O(n), then DSU processing costs O(p·α(n)) amortized, where α is inverse Ackermann.

### Space complexity

Two primitive arrays store n representatives and sizes, O(n). The input list and scalar result are separate.

### Approach comparison

| Approach | Time | Auxiliary space | Trade-off |
|---|---|---|---|
| Baseline | O(n² + p) | O(n+p) | Direct reporting rule for a reference |
| BFS with component-size prefix sum | O(n+p) | O(n+p) | Simple linear graph alternative |
| Recommended | O(n + p·α(n)) | O(n) | Counts pairs during unions without adjacency lists |

## 15. Edge cases and boundary conditions

- If all astronauts are connected the answer is zero.
- Unmentioned astronauts remain singleton countries.
- A second relationship within the same component loses no additional pairs.

## 16. Test cases and expected results

The fixtures below ran locally on all three Java runtimes. Input and output cells preserve line order.

| Test case | Input | Expected output | Purpose | Verification |
|---|---|---|---|---|
| TC01 | 5 3<br>0 1<br>2 3<br>0 4 | 6 | Official sample | TESTED |
| TC02 | 4 1<br>0 2 | 5 | Official sample | TESTED |
| TC03 | 2 1<br>0 1 | 0 | Minimum nonempty connecting pair | TESTED |
| TC04 | 3 2<br>0 1<br>1 0 | 2 | Repeated relationship | TESTED |
| TC05 | 6 3<br>0 1<br>2 3<br>4 5 | 12 | Three disjoint groups of size two | TESTED |
| TC06 | 6 4<br>0 1<br>2 3<br>0 2<br>1 3 | 9 | Detailed dry run | TESTED |
| TC07 | Full-range sample over int, long driver (generated) | 4999949999 | Full-range sample over int, long driver with the long-output driver | TESTED |

## 17. Common mistakes and interview pitfalls

- Casting the product after int multiplication is too late to prevent overflow.
- Counting only directly related pairs ignores transitive same-country membership.
- Counting pairs in both directions doubles the result.

## 18. Interview follow-up questions and answers

- **Can you support count queries between merges?** Yes. The maintained long is already the current count.
- **How could you count pairs within the same country?** Subtract the cross-country total from n(n−1)/2.
- **When would graph BFS be a better choice?** If adjacency lists already exist or the component membership is needed for separate traversals.

## 19. Key takeaways and revision notes

A successful union of groups of sizes a and b removes exactly a·b cross-group pairs. Preserve numerical width before multiplying.

- Time O(n + p·α(n)).
- Auxiliary space O(n).

## 20. References and validation status

- Official specification and Java starter. [HackerRank — Journey to the Moon](https://www.hackerrank.com/challenges/journey-to-the-moon/problem)
- **PARTIAL**. The statement and Java 8, Java 15 and classic Java starters specify int, which conflicts with the verified population bound. The long driver resolves this locally; acceptance of the adaptation is unverified.
- **COMPILED**. JDK 17 compiled the code in Java 8 and Java 17 release modes.
- **TESTED**. 2 official sample fixture(s), 3 additional fixture(s), the dry run and 1 stress or numeric-width fixture(s) passed on each of Java 8, 17 and 21.
- **DIFFERENTIAL_TESTED**. 100 generated comparisons passed on each JVM with seed 1729. The reference used graph reachability from every vertex and direct counting of unordered cross-component pairs.
- HackerRank acceptance **UNVERIFIED**. No platform submission was made.
