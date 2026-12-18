# Problem 139: Larry's Array

## 1. Problem overview

| Attribute | Details |
|---|---|
| Problem number | 139 |
| Platform | HackerRank |
| Problem title | Larry's Array |
| Difficulty | Medium |
| Category | Mathematics |
| Primary pattern | Permutation parity via cycles |
| Secondary patterns | Three-cycle moves, constructive sufficiency |
| Data structures | Destination and visited arrays |
| Programming language | Java |
| Java compatibility | Java 17 target, tested on Java 8, 17 and 21 |
| Optimal time complexity | O(n) |
| Auxiliary space complexity | O(n) |
| Problem URL | [Official challenge](https://www.hackerrank.com/challenges/larrys-array/problem) |
| Verification status | Verified |

## 2. Problem statement

Given a permutation of 1 through n, determine whether consecutive blocks of three elements can be cyclically rotated until the array is sorted in ascending order. A move preserves the three selected elements and their cyclic order.

## 3. Constraints

There are 1–10 cases, each of length 3–1,000. The array contains each value from 1 through n exactly once.

## 4. Input and output format

### Input format

Read t, then n and the permutation on separate lines for each case.

### Output format

Return uppercase YES if sortable under the allowed operations or NO otherwise.

### Function signature

```java
public static String larrysArray(List<Integer> A)
```

### Sample input

Official sample.

```text
3
3
3 1 2
4
1 3 4 2
5
1 2 3 5 4
```

### Sample output

```text
YES
YES
NO
```

### Sample explanation

The first two cases can be sorted with triple rotations. The third is a single transposition of 4 and 5 from sorted order, so it has odd parity and cannot be sorted.

## 5. Interview explanation

Every rotation of three consecutive positions is a three-cycle, equivalent to two swaps, so it preserves permutation parity. That gives a necessary condition: I cannot sort an odd permutation. To see sufficiency, place the smallest remaining value at the first unresolved position. I can move it left by two using a suitable rotation of the triple ending at that value. If it ends up one position away, a rotation of the first unresolved triple moves it into place. Repeat until just two positions remain. The residual pair must be in order when the parity is even, because swapping those two alone is odd. I only need the parity, so I count cycles of index to destination in linear time. A fixed point counts as one cycle. Each longer cycle of length L contributes L minus one to the parity calculation.

## 6. Algorithmic intuition and pattern recognition

Triple rotations preserve a mathematical invariant. A constructive strategy sorts all but the last pair, where the invariant fully determines whether the final pair is correct.

## 7. Approach 1 — Brute-force solution

### Intuition

Breadth-first search the reachable permutations using each consecutive triple rotation as a move.

### Algorithm

1. Start BFS with the input permutation.
2. Generate neighbors by rotating each consecutive triple.
3. Check whether sorted order is ever reached.

### Pseudocode

```text
queue input
while queue not empty:
    current = dequeue
    if current is sorted: return YES
    enqueue unseen triple rotations
return NO
```

### Complexity

Time O(n²·n!). Auxiliary space O(n·n!).

### Limitations

The reachable state space grows factorially.

## 8. Approach 2 — Improved solution

Count inversions with a merge sort and check whether the count is even.

Time O(n log n). Auxiliary space O(n). Inversion parity is equivalent and the merge-sort technique works with arbitrary distinct keys. Here each destination is already encoded in the supplied values.

## 9. Approach 3 — Optimal solution

### 9.1 Core insight

The parity of a permutation is the parity of n minus its number of disjoint cycles.

### 9.2 Algorithm

1. Convert each value to its zero-based target position.
2. Follow unvisited cycle links, counting one cycle per fresh starting index.
3. Answer YES exactly when n minus cycle count is even.

### 9.3 Data structure selection

The destination array supports constant-time cycle following. A visited array ensures each position is assigned to one counted cycle.

### 9.4 Pseudocode

```text
cycleCount = 0
for each unvisited start:
    cycleCount++
    follow destination links until a visited position
return YES if (n-cycleCount) is even else NO
```

### 9.5 Algorithm visualization

Section 12 traces the disjoint cycles and each cycle’s parity contribution.

## 10. Optimal Java code solution

Replace the supplied `Result` class with the class below. Put its imports with the starter imports and retain the supplied driver.

```java
import java.util.*;

class Result {
    public static String larrysArray(List<Integer> A) {
        int[] next = new int[A.size()];
        int index = 0;
        for (int value : A) {
            next[index++] = value - 1;
        }

        boolean[] visited = new boolean[next.length];
        int cycles = 0;
        for (int start = 0; start < next.length; start++) {
            if (!visited[start]) {
                cycles++;
                for (int node = start; !visited[node]; node = next[node]) {
                    visited[node] = true;
                }
            }
        }
        return (next.length - cycles) % 2 == 0 ? "YES" : "NO";
    }
}
```

## 11. Code walkthrough

- Subtract one from each value to match zero-based positions.
- A fixed point also counts as one cycle.
- A cycle of length L contributes L−1 to n minus the number of cycles.

## 12. Detailed dry run

### Input

```text
1
6
2 3 1 5 6 4
```

### Initial state

The index-to-destination map consists of two disjoint rings.

### Step-by-step execution

| Step | Current element/state | Operation | Updated state | Result |
|---:|---|---|---|---|
| 1 | Start at index 0 | Follow 0→1→2→0 | Cycle length 3 | Contribution 2 |
| 2 | Start at index 3 | Follow 3→4→5→3 | Cycle length 3 | Contribution 2 |
| 3 | All visited | Parity of 6−2=4 is even | Sortable | YES |

### Final output

```text
YES
```

## 13. Proof of correctness

Each permitted move is even, so odd permutations cannot become the identity. For sufficiency, work left to right while at least three unresolved positions remain. Place the smallest unresolved value using rotations wholly in that suffix. A triple ending at its index can move it left two, and when one step remains a suitable rotation at the suffix start moves it left one. Both rotation directions are available through repetition. When two positions remain, their order must be correct for an even input, because every placement preserved parity and an inverted pair alone is odd. Finally each cycle of L positions is equivalent to L−1 transpositions. Thus the implemented parity test is equivalent to sortability.

## 14. Time and space complexity analysis

### Time complexity

Converting n positions costs O(n) and each position is followed once, O(n) total.

### Space complexity

The destination and visited arrays use O(n) auxiliary space.

### Approach comparison

| Approach | Time | Auxiliary space | Trade-off |
|---|---|---|---|
| Baseline | O(n²·n!) | O(n·n!) | Exact reachability oracle at tiny n |
| Inversion parity | O(n log n) | O(n) | Works without direct position labels |
| Recommended | O(n) | O(n) | Linear parity decision without enumerating moves |

## 15. Edge cases and boundary conditions

- The sorted permutation consists entirely of singleton cycles and is valid.
- A single adjacent swap yields odd parity and is impossible.
- A 3-cycle by itself remains even.

## 16. Test cases and expected results

The fixtures below ran locally on all three Java runtimes. Input and output cells preserve line order.

| Test case | Input | Expected output | Purpose | Verification |
|---|---|---|---|---|
| TC01 | 3<br>3<br>3 1 2<br>4<br>1 3 4 2<br>5<br>1 2 3 5 4 | YES<br>YES<br>NO | Official sample | TESTED |
| TC02 | 1<br>3<br>1 2 3 | YES | Already sorted | TESTED |
| TC03 | 1<br>3<br>2 1 3 | NO | One transposition | TESTED |
| TC04 | 1<br>4<br>2 1 4 3 | YES | Two transpositions | TESTED |
| TC05 | 1<br>6<br>2 3 1 5 6 4 | YES | Detailed dry run | TESTED |
| TC06 | Maximum reversed permutation, inversion parity even (generated) | YES | Maximum reversed permutation, inversion parity even | TESTED |

## 17. Common mistakes and interview pitfalls

- A triple rotation is two swaps, not one.
- Looking only at the number of misplaced elements does not identify parity.
- Forgetting fixed points makes n minus the cycle count incorrect.

## 18. Interview follow-up questions and answers

- **How could you print legal moves?** Use the constructive left-to-right suffix strategy from the proof.
- **Would arbitrary nonconsecutive 3-cycles change the answer?** They also preserve parity, and consecutive rotations already suffice for every even permutation.
- **What if only swaps were allowed?** Any permutation could be sorted, with n minus cycle count as the minimum number of arbitrary swaps.

## 19. Key takeaways and revision notes

When every move is even, prove sufficiency as well as necessity. For a labeled permutation, cycle count gives parity in linear time.

- Time O(n).
- Auxiliary space O(n).

## 20. References and validation status

- Official specification and Java starter. [HackerRank — Larry's Array](https://www.hackerrank.com/challenges/larrys-array/problem)
- **VERIFIED**. The public statement and Java submission contract agree for the implemented behavior.
- **COMPILED**. JDK 17 compiled the code in Java 8 and Java 17 release modes.
- **TESTED**. 1 official sample or worked-example fixture(s), 3 additional fixture(s), the dry run and 1 stress or numeric-width fixture(s) passed on each of Java 8, 17 and 21.
- **DIFFERENTIAL_TESTED**. 100 generated comparisons passed on each JVM with seed 1729. The reference used reachability under explicit adjacent triple rotations.
- HackerRank acceptance **UNVERIFIED**. No platform submission was made.
