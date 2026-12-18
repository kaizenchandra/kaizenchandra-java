# Problem 143: Organizing Containers of Balls

## 1. Problem overview

| Attribute | Details |
|---|---|
| Problem number | 143 |
| Platform | HackerRank |
| Problem title | Organizing Containers of Balls |
| Difficulty | Medium |
| Category | Arrays |
| Primary pattern | Invariant row and column margins |
| Secondary patterns | Multiset comparison, exchange cycles |
| Data structures | Two long arrays |
| Programming language | Java |
| Java compatibility | Java 17 target, tested on Java 8, 17 and 21 |
| Optimal time complexity | O(n²) |
| Auxiliary space complexity | O(n) |
| Problem URL | [Official challenge](https://www.hackerrank.com/challenges/organizing-containers-of-balls/problem) |
| Verification status | Verified |

## 2. Problem statement

There are n containers and n ball types. Each operation swaps one ball from each of two containers. Determine whether every container can end with balls of only its assigned type, with a distinct container assigned to every type.

## 3. Constraints

There are 1–10 cases, 1–100 containers and types, and each cell is 0–10⁹. Row and column totals may reach 10¹¹ and require long.

## 4. Input and output format

### Input format

Read q, then n followed by an n×n count matrix for each case. Rows are containers and columns are ball types.

### Output format

Return Possible or Impossible with the specified capitalization.

### Function signature

```java
public static String organizingContainers(List<List<Integer>> container)
```

### Sample input

Official sample.

```text
2
2
1 1
1 1
2
0 2
1 1
```

### Sample output

```text
Possible
Impossible
```

### Sample explanation

In the first case both container capacities and type totals are [2,2], so the balls can be exchanged into two uniform containers. In the next case the capacities [2,2] do not match the totals [1,3].

## 5. Interview explanation

A swap preserves the total balls in each container because one leaves and one arrives. It also preserves the total number of balls of each type. In a final assignment, a container’s capacity must equal the total of the type assigned to it. That makes equality of the two multisets necessary. For sufficiency I match equal capacities to type counts, then draw one directed edge from each wrong container to the container where that ball belongs. Every container needs as many balls as it sends, so the graph is balanced and the edges decompose into cycles. A cycle can be fixed with swaps by taking one ball around it. I only need the totals to decide feasibility, and I use long to accumulate them safely.

## 6. Algorithmic intuition and pattern recognition

Identity of individual balls does not matter. The row and column margins are conserved, and balanced misplacements can always be exchanged around cycles.

## 7. Approach 1 — Brute-force solution

### Intuition

Explore every reachable count matrix by legal exchanges.

### Algorithm

1. Start with the supplied container matrix.
2. Generate every state made by exchanging two different types between containers.
3. Search for a state in which each type is assigned its own container.

### Pseudocode

```text
BFS over count matrices reachable by one swap
return Possible if any matrix is type-uniform under a bijection
```

### Complexity

Time O(S·n⁶) upper bound. Auxiliary space O(S·n²).

### Limitations

S is the number of reachable count matrices and quickly becomes overwhelming.

## 8. Approach 2 — Improved solution

Count capacity occurrences in a hash map, then decrement counts for the observed type totals.

Time O(n²) expected. Auxiliary space O(n). Hashing avoids sorting two arrays, but does not improve the matrix-read bound. Sorted primitive arrays are simple and deterministic at n≤100.

## 9. Approach 3 — Optimal solution

### 9.1 Core insight

A final bijection exists exactly when the multisets of row sums and column sums are equal.

### 9.2 Algorithm

1. Compute each container capacity and each type population in long.
2. Sort both total arrays.
3. Return Possible exactly if they are equal element by element.

### 9.3 Data structure selection

One length-n array stores row capacities, and the other accumulates a sum by type across rows.

### 9.4 Pseudocode

```text
for container i and type j:
    capacity[i] += count[i][j]
    population[j] += count[i][j]
return Possible if sorted(capacity) == sorted(population)
```

### 9.5 Algorithm visualization

Section 12 traces the difference between capacity and type order in the two computed arrays.

## 10. Optimal Java code solution

Replace the supplied `Result` class with the class below. Put its imports with the starter imports and retain the supplied driver.

```java
import java.util.*;

class Result {
    public static String organizingContainers(List<List<Integer>> container) {
        int n = container.size();
        long[] capacity = new long[n];
        long[] count = new long[n];
        int row = 0;
        for (List<Integer> balls : container) {
            int type = 0;
            for (int amount : balls) {
                capacity[row] += amount;
                count[type++] += amount;
            }
            row++;
        }

        Arrays.sort(capacity);
        Arrays.sort(count);
        return Arrays.equals(capacity, count) ? "Possible" : "Impossible";
    }
}
```

## 11. Code walkthrough

- The inner scan adds the same count once to a container margin and once to a type margin.
- Sorting ignores arbitrary initial labels and retains multiplicities.
- The implementation returns a decision without simulating swaps.

## 12. Detailed dry run

### Input

```text
1
3
0 2 0
2 0 2
1 2 0
```

### Initial state

The container and type total arrays begin at [0,0,0].

### Step-by-step execution

| Step | Current element/state | Operation | Updated state | Result |
|---:|---|---|---|---|
| 1 | Row 0 | Add [0,2,0] | Capacity 2, populations [0,2,0] | — |
| 2 | Row 1 | Add [2,0,2] | Capacity 4, populations [2,2,2] | — |
| 3 | Row 2 | Add [1,2,0] | Capacity 3, populations [3,4,2] | — |
| 4 | Compare | Sort [2,4,3] and [3,4,2] | Both [2,3,4] | Possible |

### Final output

```text
Possible
```

## 13. Proof of correctness

Swaps preserve every row total and every column total. In any valid assignment each occupied type has a container of that exact capacity, and zero types correspond to zero-capacity containers, so the multisets must agree. Conversely match the totals and direct each misplaced ball to its assigned container. The outdegree of a container equals its capacity minus already correct balls; the same number is missing, so indegree equals outdegree. Every balanced directed multigraph decomposes into cycles. On a cycle, use one container as a pivot and swap its selected ball with the next container's selected ball; that next container is fixed and the pivot now holds the ball for the subsequent container. Finish the cycle and repeat. This supplies a valid exchange sequence for any matching margins.

## 14. Time and space complexity analysis

### Time complexity

Reading the n² counts costs O(n²). Sorting takes O(n log n) and comparing O(n), so O(n²) overall.

### Space complexity

Two length-n long arrays use O(n) auxiliary storage. The input matrix is unchanged.

### Approach comparison

| Approach | Time | Auxiliary space | Trade-off |
|---|---|---|---|
| Baseline | O(S·n⁶) upper bound | O(S·n²) | Exact oracle at small counts |
| Capacity-frequency map | O(n²) expected | O(n) | Expected linear comparison after summing |
| Recommended | O(n²) | O(n) | Checks conserved totals instead of simulating moves |

## 15. Edge cases and boundary conditions

- Empty containers can match types with zero balls.
- Repeated capacities are allowed and must be counted with multiplicity.
- Large counts can overflow int even when every individual cell fits.

## 16. Test cases and expected results

The fixtures below ran locally on all three Java runtimes. Input and output cells preserve line order.

| Test case | Input | Expected output | Purpose | Verification |
|---|---|---|---|---|
| TC01 | 2<br>2<br>1 1<br>1 1<br>2<br>0 2<br>1 1 | Possible<br>Impossible | Official sample | TESTED |
| TC02 | 2<br>3<br>1 3 1<br>2 1 2<br>3 3 3<br>3<br>0 2 1<br>1 1 1<br>2 0 0 | Impossible<br>Possible | Official sample | TESTED |
| TC03 | 1<br>1<br>0 | Possible | Single empty container | TESTED |
| TC04 | 1<br>2<br>1 0<br>1 0 | Impossible | Same capacity, different populations | TESTED |
| TC05 | 1<br>3<br>0 2 0<br>0 0 2<br>2 0 0 | Possible | Three types already separated but permuted | TESTED |
| TC06 | 1<br>3<br>0 2 0<br>2 0 2<br>1 2 0 | Possible | Detailed dry run | TESTED |
| TC07 | Maximum container margins require long (generated) | Possible | Maximum container margins require long | TESTED |

## 17. Common mistakes and interview pitfalls

- Comparing row i only with column i assumes the target correspondence is predetermined.
- Comparing sets rather than multisets ignores repeats.
- Using int for a row sum can make unequal wide totals look equal.

## 18. Interview follow-up questions and answers

- **How could you produce a matching?** Sort records containing totals and original IDs, and pair corresponding positions.
- **Do swaps need to be between any containers?** Yes, the cycle implementation assumes arbitrary pairs can exchange balls.
- **Is matching margins enough if moves transfer instead of swap?** The necessary invariants would change because container capacities are no longer fixed.

## 19. Key takeaways and revision notes

Use conservation laws to narrow possible outcomes, then prove the margins are sufficient through exchange cycles.

- Time O(n²).
- Auxiliary space O(n).

## 20. References and validation status

- Official specification and Java starter. [HackerRank — Organizing Containers of Balls](https://www.hackerrank.com/challenges/organizing-containers-of-balls/problem)
- **VERIFIED**. The public statement and Java submission contract agree for the implemented behavior.
- **COMPILED**. JDK 17 compiled the code in Java 8 and Java 17 release modes.
- **TESTED**. 2 official sample or worked-example fixture(s), 3 additional fixture(s), the dry run and 1 stress or numeric-width fixture(s) passed on each of Java 8, 17 and 21.
- **DIFFERENTIAL_TESTED**. 100 generated comparisons passed on each JVM with seed 1729. The reference used BFS over small count matrices connected by individual two-container ball exchanges.
- HackerRank acceptance **UNVERIFIED**. No platform submission was made.
