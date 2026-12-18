# Problem 172: KnightL on a Chessboard

## 1. Problem overview

| Attribute | Details |
|---|---|
| Problem number | 172 |
| Platform | HackerRank |
| Problem title | KnightL on a Chessboard |
| Difficulty | Medium |
| Category | Graphs |
| Primary pattern | BFS for each knight move pair |
| Secondary patterns | Grid shortest path, parameter symmetry |
| Data structures | Primitive BFS queue and distance array |
| Programming language | Java |
| Java compatibility | Java 17 target, tested on Java 8, 17 and 21 |
| Optimal time complexity | O(n⁴) |
| Auxiliary space complexity | O(n²) |
| Problem URL | [Official challenge](https://www.hackerrank.com/challenges/knightl-on-chessboard/problem) |
| Verification status | Verified |

## 2. Problem statement

For every pair (a,b) with 1≤a,b<n, find the minimum number of knight moves from (0,0) to (n−1,n−1). A move changes the two coordinates by magnitudes a and b in either order with independent signs. Output −1 for unreachable pairs.

## 3. Constraints

The board size n is 5–25. There are (n−1)² output entries. When a=b some generated offsets coincide, and distance marking handles that safely.

## 4. Input and output format

### Input format

Read the board size n.

### Output format

Return an (n−1)×(n−1) table. Entry in row a and column b, using one-based parameter labels, is the minimum number of moves or -1.

### Function signature

```java
public static List<List<Integer>> knightlOnAChessboard(int n)
```

### Sample input

Official sample.

```text
5
```

### Sample output

```text
4 4 2 8
4 2 4 4
2 4 -1 -1
8 4 -1 1
```

### Sample explanation

On a 5×5 board, the (1,2) knight needs four moves, the (2,2) knight can reach the destination in two diagonal steps, and the (4,4) knight can do it in one.

## 5. Interview explanation

Once I fix a and b, this is a shortest-path problem on squares. Every allowed jump has cost one, so I run BFS from the top-left corner. From any cell I try the eight possible signed permutations of the offsets, ignoring moves outside the board. Marking each visited square when I enqueue it ensures the first target arrival has minimum distance, and it avoids repeated enqueueing when the two offsets are equal. The move set is identical when a and b are swapped, so I only compute one triangular half of the parameter table and mirror each answer. There are quadratically many parameter pairs and each search visits at most a quadratic board, for a worst-case fourth-power bound.

## 6. Algorithmic intuition and pattern recognition

The expensive part is one small unweighted graph search for each move rule. Symmetry avoids recomputing equivalent rules.

## 7. Approach 1 — Brute-force solution

### Intuition

For each parameter pair, enumerate jump sequences of increasing length.

### Algorithm

1. Generate all in-bounds moves from the current sequence endpoint.
2. Look for a successful path at each depth.
3. Use the number of board states to bound the necessary search depth.

### Pseudocode

```text
for each (a,b), try all move sequences up to B-1 moves
return first length reaching destination or -1
```

### Complexity

Time O(n²·B·8ᴮ) upper bound. Auxiliary space O(B).

### Limitations

The same square can be reached by many jump sequences.

## 8. Approach 2 — Improved solution

Run BFS independently for all ordered (a,b) pairs.

Time O(n⁴). Auxiliary space O(n²). This is already feasible at n≤25. Traversing only half the pairs saves almost half the searches.

## 9. Approach 3 — Optimal solution

### 9.1 Core insight

BFS gives distance for one move set; (a,b) and (b,a) share that move set.

### 9.2 Algorithm

1. Allocate the output grid.
2. Loop over a≤b, and run BFS on the board under those offsets.
3. Write the same distance at both symmetric parameter entries.
4. Return the filled result.

### 9.3 Data structure selection

Each BFS uses n² primitive distance and queue slots. Flatten board coordinates to index row*n+column.

### 9.4 Pseudocode

```text
for 1 <= a <= b < n:
    d = BFS from (0,0) using (±a,±b),(±b,±a)
    answers[a-1][b-1] = answers[b-1][a-1] = d
```

### 9.5 Algorithm visualization

```mermaid
flowchart TD
    A[Choose one pair of move offsets] --> B[Start BFS at the origin]
    B --> C[Dequeue a square and check for target]
    C -->|Target| G[Write distance to both symmetric entries]
    C -->|Other square| D[Enqueue unseen legal destinations]
    D --> E{Queue empty?}
    E -->|No| C
    E -->|Yes| H[Mark both entries unreachable]
```

## 10. Optimal Java code solution

Replace the supplied `Result` class with the class below. Put its imports with the starter imports and retain the supplied driver.

```java
import java.util.*;

class Result {
    public static List<List<Integer>> knightlOnAChessboard(int n) {
        List<List<Integer>> results = new ArrayList<>(n - 1);
        for (int a = 1; a < n; a++) {
            results.add(new ArrayList<>(Collections.nCopies(n - 1, -1)));
        }
        for (int a = 1; a < n; a++) {
            for (int b = a; b < n; b++) {
                int moves = shortest(n, a, b);
                results.get(a - 1).set(b - 1, moves);
                results.get(b - 1).set(a - 1, moves);
            }
        }
        return results;
    }

    private static int shortest(int n, int a, int b) {
        int[] dr = {a, a, -a, -a, b, b, -b, -b};
        int[] dc = {b, -b, b, -b, a, -a, a, -a};
        int[] distance = new int[n * n];
        Arrays.fill(distance, -1);
        int[] queue = new int[n * n];
        int size = 1;
        distance[0] = 0;
        for (int head = 0; head < size; head++) {
            int cell = queue[head];
            if (cell == n * n - 1) {
                return distance[cell];
            }
            int row = cell / n;
            int column = cell % n;
            for (int i = 0; i < dr.length; i++) {
                int r = row + dr[i];
                int c = column + dc[i];
                if (r >= 0 && r < n && c >= 0 && c < n) {
                    int next = r * n + c;
                    if (distance[next] < 0) {
                        distance[next] = distance[cell] + 1;
                        queue[size++] = next;
                    }
                }
            }
        }
        return -1;
    }
}
```

## 11. Code walkthrough

- The flat destination index n*n−1 identifies the final cell.
- Bounds are checked before converting a neighbor into an index.
- An exhausted queue returns -1 for that parameter pair.

## 12. Detailed dry run

### Input

```text
5
```

### Initial state

For every parameter pair BFS begins at (0,0) with distance zero. Trace three representative searches; the complete table contains all sixteen entries.

### Step-by-step execution

| Step | Current element/state | Operation | Updated state | Result |
|---:|---|---|---|---|
| 1 | Pair (2,2), depth 0 | Apply (+2,+2) | Reach (2,2) | Distance 1 |
| 2 | Pair (2,2), depth 1 | Apply (+2,+2) again | Reach (4,4) | Distance 2 |
| 3 | Pair (3,3) | Only (3,3) is newly reachable from the origin, and only the origin can be reached back | Queue exhausted | −1 |
| 4 | Pair (4,4) | Jump directly from origin to destination | Reach (4,4) | Distance 1 |

### Final output

```text
4 4 2 8
4 2 4 4
2 4 -1 -1
8 4 -1 1
```

## 13. Proof of correctness

For fixed (a,b), every generated edge is one allowed in-bounds move and every legal move is generated. Marking at enqueue makes BFS distances the least number of such edges from the origin. Therefore the destination's first distance is optimal, and exhaustion proves it unreachable. Swapping a and b simply reorders the generated offsets and does not change the graph, so mirrored entries are exact.

## 14. Time and space complexity analysis

### Time complexity

There are O(n²) parameter pairs. Each search processes at most B=n² cells and eight offsets per cell, giving O(n⁴) worst-case time.

### Space complexity

One BFS at a time needs O(n²) auxiliary storage. The result also occupies O(n²) output storage.

### Approach comparison

| Approach | Time | Auxiliary space | Trade-off |
|---|---|---|---|
| Baseline | O(n²·B·8ᴮ) upper bound | O(B) | Direct route search |
| BFS for all parameter pairs | O(n⁴) | O(n²) | Simple but repeats symmetric searches |
| Recommended | O(n⁴) | O(n²) | Computes each distinct move set once |

## 15. Edge cases and boundary conditions

- For a=b=n−1, one move reaches the destination.
- When a=b, duplicated offsets do not affect BFS correctness.
- Some offsets make the destination unreachable even with many steps.

## 16. Test cases and expected results

The fixtures below ran locally on all three Java runtimes. Input and output cells preserve line order.

| Test case | Input | Expected output | Purpose | Verification |
|---|---|---|---|---|
| TC01 | 5 | 4 4 2 8<br>4 2 4 4<br>2 4 -1 -1<br>8 4 -1 1 | Official sample | TESTED |
| TC02 | 6 | 5 4 3 2 5<br>4 -1 2 -1 -1<br>3 2 -1 -1 -1<br>2 -1 -1 -1 -1<br>5 -1 -1 -1 1 | Even board size | TESTED |
| TC03 | 7 | 6 4 4 8 2 12<br>4 3 4 2 16 3<br>4 4 2 4 4 4<br>8 2 4 -1 -1 -1<br>2 16 4 -1 -1 -1<br>12 3 4 -1 -1 1 | Odd board size | TESTED |
| TC04 | 8 | 7 6 5 6 5 2 7<br>6 -1 6 -1 2 -1 -1<br>5 6 -1 2 -1 -1 -1<br>6 -1 2 -1 -1 -1 -1<br>5 2 -1 -1 -1 -1 -1<br>2 -1 -1 -1 -1 -1 -1<br>7 -1 -1 -1 -1 -1 1 | More parity-restricted moves | TESTED |
| TC05 | 5 | 4 4 2 8<br>4 2 4 4<br>2 4 -1 -1<br>8 4 -1 1 | Detailed dry run | TESTED |
| TC06 | Maximum board via independent reverse wavefront search (generated) | 24 16 12 12 8 8 6 16 10 … (24 lines) | Maximum board via independent reverse wavefront search | TESTED |

## 17. Common mistakes and interview pitfalls

- Treating (a,b) as only one coordinate ordering omits moves.
- Reusing visited distances between different parameter pairs corrupts results.
- Storing a,b directly as zero-based output indices shifts every result.

## 18. Interview follow-up questions and answers

- **Can divisibility rule out some pairs?** If gcd(a,b) does not divide n−1, reachable coordinates cannot include the destination. This is a safe optional early rejection.
- **Could bidirectional BFS help?** For larger boards, yes. The knight graph has reversible moves.
- **Why is the output symmetric?** Swapping the magnitudes leaves the same set of signed coordinate offsets.

## 19. Key takeaways and revision notes

Build the implicit unit-cost board graph for each move rule, then exploit that swapped parameters define the same graph.

- Time O(n⁴).
- Auxiliary space O(n²).

## 20. References and validation status

- Official specification and Java starter. [HackerRank — KnightL on a Chessboard](https://www.hackerrank.com/challenges/knightl-on-chessboard/problem)
- **VERIFIED**. The public statement and Java submission contract agree for the implemented behavior.
- **COMPILED**. JDK 17 compiled the code in Java 8 and Java 17 release modes.
- **TESTED**. 1 official sample or worked-example fixture(s), 3 additional fixture(s), the dry run and 1 stress or numeric-width fixture(s) passed on each of Java 8, 17 and 21.
- **DIFFERENTIAL_TESTED**. 100 generated comparisons passed on each JVM with seed 1729. The reference used independent layer expansion by scanning each board cell for an already-reachable predecessor.
- HackerRank acceptance **UNVERIFIED**. No platform submission was made.
