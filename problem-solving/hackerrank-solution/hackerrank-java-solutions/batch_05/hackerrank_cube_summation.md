# Problem 125: Cube Summation

## 1. Problem overview

| Attribute | Details |
|---|---|
| Problem number | 125 |
| Platform | HackerRank |
| Problem title | Cube Summation |
| Difficulty | Hard |
| Category | Range queries |
| Primary pattern | Three-dimensional Fenwick tree |
| Secondary patterns | Point assignment, inclusion–exclusion |
| Data structures | Flattened long Fenwick table, previous-value array |
| Programming language | Java |
| Java compatibility | Java 17 target, tested on Java 8, 17 and 21 |
| Optimal time complexity | O(n³ + m·(1+log n)³) |
| Auxiliary space complexity | O(n³) |
| Problem URL | [Official challenge](https://www.hackerrank.com/challenges/cube-summation/problem) |
| Verification status | Partial |

## 2. Problem statement

Start with an n by n by n cube of zero values. An UPDATE sets a point to a new value. A QUERY asks for the inclusive sum over the box between its two corners.

## 3. Constraints

There are 1–50 test cases, n is 1–100, and there are 1–1,000 operations per case. Coordinates are one-based and each lower query coordinate is at most its upper coordinate. Assignments lie between −10⁹ and 10⁹. A valid sum can approach 10¹² and must be held in long.

## 4. Input and output format

### Input format

Read T, then n and m for each case, followed by m lines. An update is UPDATE x y z W. A query is QUERY x1 y1 z1 x2 y2 z2.

### Output format

Return one sum for each QUERY in order. The published Java starter returns List<Integer>. The full numeric range requires a long-output driver.

### Function signature

```java
public static List<Integer> cubeSum(int n, List<String> operations)
```

### Sample input

Official sample.

```text
2
4 5
UPDATE 2 2 2 4
QUERY 1 1 1 3 3 3
UPDATE 1 1 1 23
QUERY 2 2 2 4 4 4
QUERY 1 1 1 3 3 3
2 4
UPDATE 2 2 2 1
QUERY 1 1 1 1 1 1
QUERY 1 1 1 2 2 2
QUERY 2 2 2 2 2 2
```

### Sample output

```text
4
4
27
0
1
1
```

### Sample explanation

In case one the first assignment produces 4, and the corner at (1,1,1) lies outside the second query's box. Both assigned points belong to the third query, giving 27. The second case prints 0, 1 and 1.

## 5. Interview explanation

This is an online point-update and box-sum problem, so I use a three-dimensional Fenwick tree. The tree stores partial sums over power-of-two blocks independently on each axis. The update operation in the statement assigns a value, so I save the old value and send only the difference into the tree. A query is the intersection of three coordinate ranges. I get its sum by taking the prefix at the upper corner and using inclusion–exclusion to remove the regions before each lower bound. That makes at most eight prefix calls. The tree uses long because multiple legal values can overflow int, and both update and query work are logarithmic per axis. The tree and value table occupy cubic storage. At the problem’s maximum side length, flat primitive arrays keep that storage predictable.

## 6. Algorithmic intuition and pattern recognition

Fenwick tables combine online updates with fast prefix sums. Taking the Cartesian product of three one-dimensional block decompositions gives 3D prefixes, and inclusion–exclusion turns those prefixes into boxes.

## 7. Approach 1 — Brute-force solution

### Intuition

Store the assigned cube directly and scan every cell of the requested box.

### Algorithm

1. Store each UPDATE value at the exact coordinates.
2. For QUERY iterate x, y and z in all three inclusive ranges.
3. Sum the encountered values in long.

### Pseudocode

```text
UPDATE point: cube[point] = newValue
QUERY box: sum cube[x][y][z] over all coordinates inside
```

### Complexity

Time O(n³ + mn³) worst case. Auxiliary space O(n³).

### Limitations

A full-cube query scans up to one million cells and work repeats across queries.

## 8. Approach 2 — Improved solution

Store only assigned points in a map and scan the current entries on each query.

Time O(m²) expected worst-case total. Auxiliary space O(m). This can be attractive for very sparse workloads under the operation cap. Per-query work grows with the number of live points; Fenwick has a fixed polylogarithmic operation bound after array setup.

## 9. Approach 3 — Optimal solution

### 9.1 Core insight

Treat assignments as deltas. Any requested box is a signed combination of at most eight origin-anchored 3D prefixes.

### 9.2 Algorithm

1. Allocate a Fenwick cube and current-value array.
2. For UPDATE, subtract the old cell value in long and apply that delta to every containing Fenwick block.
3. For QUERY use inclusion–exclusion over the upper coordinates and one less than each lower coordinate.
4. Return query results in original order.

### 9.3 Data structure selection

Flattened numeric arrays avoid per-row object overhead and use the same coordinate indexing. The int assignment array stores original values, and the long tree stores aggregate region sums.

### 9.4 Pseudocode

```text
update(x,y,z,w):
    delta = w - assigned[x,y,z] in long
    for all containing Fenwick blocks: add delta
    assigned[x,y,z] = w
query(low,high):
    use high[i] or low[i]-1 for each axis in a prefix
    add prefixes with an even number of low sides, subtract the rest
```

### 9.5 Algorithm visualization

Section 12 traces point replacement as a delta and its effect on two different query boxes.

## 10. Optimal Java code solution

Replace the supplied `Result` class with the class below. Put its imports with the starter imports and retain the supplied driver.

The exact `cubeSum` signature narrows every answer with `Math.toIntExact`. For full-range output, replace `List<Integer> res = Result.cubeSum(matSize, ops);` in the starter driver with `List<Long> res = Result.cubeSumLong(matSize, ops);`. The existing string mapping writes the decimal values. For exact line counts when a case has no queries, wrap the existing result-writing block in `if (!res.isEmpty())`.

```java
import java.util.*;

class Result {
    public static List<Integer> cubeSum(int n, List<String> operations) {
        List<Integer> answer = new ArrayList<>();
        for (long sum : cubeSumLong(n, operations)) {
            answer.add(Math.toIntExact(sum));
        }
        return answer;
    }

    public static List<Long> cubeSumLong(int n, List<String> operations) {
        FenwickCube cube = new FenwickCube(n);
        int side = n + 1;
        int[] assigned = new int[side * side * side];
        List<Long> answer = new ArrayList<>();

        for (String operation : operations) {
            StringTokenizer tokens = new StringTokenizer(operation);
            boolean update = tokens.nextToken().equals("UPDATE");
            int x = nextInt(tokens);
            int y = nextInt(tokens);
            int z = nextInt(tokens);
            if (update) {
                int value = nextInt(tokens);
                int cell = cube.index(x, y, z);
                cube.add(x, y, z, (long) value - assigned[cell]);
                assigned[cell] = value;
            } else {
                int x2 = nextInt(tokens);
                int y2 = nextInt(tokens);
                int z2 = nextInt(tokens);
                answer.add(cube.sum(x, y, z, x2, y2, z2));
            }
        }
        return answer;
    }

    private static int nextInt(StringTokenizer tokens) {
        return Integer.parseInt(tokens.nextToken());
    }

    private static class FenwickCube {
        private final int n;
        private final int side;
        private final long[] tree;

        FenwickCube(int n) {
            this.n = n;
            side = n + 1;
            tree = new long[side * side * side];
        }

        int index(int x, int y, int z) {
            return (x * side + y) * side + z;
        }

        void add(int x, int y, int z, long delta) {
            for (int i = x; i <= n; i += i & -i) {
                for (int j = y; j <= n; j += j & -j) {
                    for (int k = z; k <= n; k += k & -k) {
                        tree[index(i, j, k)] += delta;
                    }
                }
            }
        }

        long prefix(int x, int y, int z) {
            long sum = 0;
            for (int i = x; i > 0; i -= i & -i) {
                for (int j = y; j > 0; j -= j & -j) {
                    for (int k = z; k > 0; k -= k & -k) {
                        sum += tree[index(i, j, k)];
                    }
                }
            }
            return sum;
        }

        long sum(int x, int y, int z, int x2, int y2, int z2) {
            int a = x - 1;
            int b = y - 1;
            int c = z - 1;
            return prefix(x2, y2, z2)
                    - prefix(a, y2, z2) - prefix(x2, b, z2) - prefix(x2, y2, c)
                    + prefix(a, b, z2) + prefix(a, y2, c) + prefix(x2, b, c)
                    - prefix(a, b, c);
        }
    }
}
```

## 11. Code walkthrough

- The tree index flattens one-based triples into a primitive array with stride n+1.
- Updating climbs by the lowest set bit on each coordinate. Prefix sum walks downward by the same bit.
- The eight terms subtract single-axis slices, add their pairwise overlaps, and subtract the triple overlap.

## 12. Detailed dry run

### Input

```text
1
3 6
UPDATE 2 2 2 7
UPDATE 1 2 2 -3
QUERY 1 1 1 3 3 3
UPDATE 2 2 2 1
QUERY 2 1 1 3 3 3
QUERY 1 1 1 3 3 3
```

### Initial state

All cells and Fenwick blocks are zero.

### Step-by-step execution

| Step | Current element/state | Operation | Updated state | Result |
|---:|---|---|---|---|
| 1 | Set (2,2,2) to 7 | Add delta +7 | Only this cell is 7 | — |
| 2 | Set (1,2,2) to −3 | Add delta −3 | Two cells assigned | — |
| 3 | Query whole cube | Use full prefix, lower terms zero | 7−3 | 4 |
| 4 | Set (2,2,2) to 1 | Add delta −6 | Assigned values 1 and −3 | — |
| 5 | Query x=2..3 | Subtract x=1 prefix from whole cube | −2−(−3) | 1 |
| 6 | Query whole cube | Use full prefix again | 1−3 | −2 |

### Final output

```text
4
1
-2
```

## 13. Proof of correctness

A Fenwick entry represents the Cartesian product of the three standard low-bit intervals ending at its coordinates. Each upward low-bit walk enumerates precisely intervals containing the updated point on that axis, so adding the assignment delta preserves the block sums. Each downward prefix walk partitions its axis interval [1,k] into disjoint low-bit blocks, so the product of those axis decompositions covers the 3D prefix exactly once. Finally inclusion–exclusion keeps exactly the cells above all three lower bounds and no cell outside the requested upper bound. Thus each returned aggregate is correct after any sequence of point assignments.

## 14. Time and space complexity analysis

### Time complexity

For side n and m operations, array initialization costs O(n³). A low-bit walk visits O(1+log n) entries per axis, so each update and at most eight query prefixes cost O((1+log n)³) time.

### Space complexity

The Fenwick and assignment arrays cost O(n³), and the returned values take O(number of queries) separately. The narrow adapter temporarily holds the long output list while constructing int answers.

### Approach comparison

| Approach | Time | Auxiliary space | Trade-off |
|---|---|---|---|
| Baseline | O(n³ + mn³) worst case | O(n³) | Simple cell-level semantics |
| Sparse point map | O(m²) expected worst-case total | O(m) | Lower memory for sparse workloads |
| Recommended | O(n³ + m·(1+log n)³) | O(n³) | Fast range sums after zero-filled setup |

## 15. Edge cases and boundary conditions

- Before any assignment a box sum is zero.
- Writing the same cell twice replaces its contribution.
- A negative assignment can make a sum negative, and large multi-cell sums need long.

## 16. Test cases and expected results

The fixtures below ran locally on all three Java runtimes. Input and output cells preserve line order.

| Test case | Input | Expected output | Purpose | Verification |
|---|---|---|---|---|
| TC01 | 2<br>4 5<br>UPDATE 2 2 2 4<br>QUERY 1 1 1 3 3 3<br>UPDATE 1 1 1 23<br>QUERY 2 2 2 4 4 4<br>QUERY 1 1 1 3 3 3<br>2 4<br>UPDATE 2 2 2 1<br>QUERY 1 1 1 1 1 1<br>QUERY 1 1 1 2 2 2<br>QUERY 2 2 2 2 2 2 | 4<br>4<br>27<br>0<br>1<br>1 | Official sample | TESTED |
| TC02 | 1<br>1 1<br>QUERY 1 1 1 1 1 1 | 0 | Minimum cube, nothing assigned | TESTED |
| TC03 | 1<br>1 3<br>UPDATE 1 1 1 -1000000000<br>UPDATE 1 1 1 0<br>QUERY 1 1 1 1 1 1 | 0 | Assignment overwritten with zero | TESTED |
| TC04 | 1<br>2 4<br>UPDATE 1 1 1 1000000000<br>UPDATE 1 1 2 1000000000<br>UPDATE 2 2 2 1000000000<br>QUERY 1 1 1 2 2 2 | 3000000000 | Three maximum cells exceed int with the long-output driver | TESTED |
| TC05 | 3<br>1 1<br>QUERY 1 1 1 1 1 1<br>1 1<br>UPDATE 1 1 1 1<br>1 2<br>UPDATE 1 1 1 2<br>QUERY 1 1 1 1 1 1 | 0<br>2 | No-query middle case, long-output driver | TESTED |
| TC06 | 1<br>3 6<br>UPDATE 2 2 2 7<br>UPDATE 1 2 2 -3<br>QUERY 1 1 1 3 3 3<br>UPDATE 2 2 2 1<br>QUERY 2 1 1 3 3 3<br>QUERY 1 1 1 3 3 3 | 4<br>1<br>-2 | Detailed dry run | TESTED |
| TC07 | Maximum cube and operation count, long driver (generated) | 999000000000 | Maximum cube and operation count, long driver with the long-output driver | TESTED |

## 17. Common mistakes and interview pitfalls

- Adding the new assignment value instead of its delta double-counts old writes.
- Using the lower corner directly in inclusion–exclusion removes valid boundary cells.
- Starting a Fenwick update at coordinate zero makes the low-bit increment zero.

## 18. Interview follow-up questions and answers

- **Can the old values be held in a sparse map?** Yes. This saves the dense assignment array when few cells are written.
- **What changes if there are no updates?** A 3D prefix-sum table supports constant-time box queries after preprocessing.
- **What if updates affect rectangular regions?** A single point-update Fenwick table cannot apply them directly. Multidimensional difference techniques with additional trees can support range operations.

## 19. Key takeaways and revision notes

A Fenwick update consumes a delta, while a box query combines eight prefixes. Use long for everything that aggregates cell values.

- Time O(n³ + m·(1+log n)³).
- Auxiliary space O(n³).

## 20. References and validation status

- Official specification and Java starter. [HackerRank — Cube Summation](https://www.hackerrank.com/challenges/cube-summation/problem)
- **PARTIAL**. Classic Java, Java 8 and Java 15 all publish an int-element return type. Valid cube sums can exceed it. The supplied driver also adds a blank line for a case with no query results. The checked adapter and corrected full-range output were exercised locally.
- **COMPILED**. JDK 17 compiled the code in Java 8 and Java 17 release modes.
- **TESTED**. 1 official sample fixture(s), 4 additional fixture(s), the dry run and 1 stress or numeric-width fixture(s) passed on each of Java 8, 17 and 21.
- **DIFFERENTIAL_TESTED**. 100 generated comparisons passed on each JVM with seed 1729. The reference used a direct sparse dictionary of latest cell assignments, scanning each point for box membership.
- HackerRank acceptance **UNVERIFIED**. No platform submission was made.
