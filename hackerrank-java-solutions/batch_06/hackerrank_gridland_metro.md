# Problem 146: Gridland Metro

## 1. Problem overview

| Attribute | Details |
|---|---|
| Problem number | 146 |
| Platform | HackerRank |
| Problem title | Gridland Metro |
| Difficulty | Medium |
| Category | Sorting |
| Primary pattern | Union of inclusive row intervals |
| Secondary patterns | Interval sweep, wide arithmetic |
| Data structures | Shallow sorted track copy and row cursor |
| Programming language | Java |
| Java compatibility | Java 17 target, tested on Java 8, 17 and 21 |
| Optimal time complexity | O(k log(k+1)+1) |
| Auxiliary space complexity | O(k) |
| Problem URL | [Official challenge](https://www.hackerrank.com/challenges/gridland-metro/problem) |
| Verification status | Partial |

## 2. Problem statement

Train tracks occupy inclusive horizontal intervals in single rows of a rectangular grid. Count cells outside the union of all tracks, since only those cells can hold lampposts. Tracks can overlap or repeat.

## 3. Constraints

Both grid dimensions are 1–10⁹. There are 0–1,000 track records, all with valid one-based rows and inclusive column endpoints. The grid may contain 10¹⁸ cells, requiring long.

## 4. Input and output format

### Input format

Read n m k, then k rows of r c1 c2.

### Output format

Print the number of unoccupied cells. The public Java return uses int, so full-range output requires the documented long driver.

### Function signature

```java
public static int gridlandMetro(int n, int m, int k, List<List<Integer>> track)
```

### Sample input

Official sample.

```text
4 4 3
2 2 3
3 1 4
4 4 4
```

### Sample output

```text
9
```

### Sample explanation

The 4×4 grid has 16 cells. Its tracks occupy two cells in row 2, four in row 3 and one in row 4. The result is 9.

## 5. Interview explanation

The grid may have a billion rows and columns, but only a thousand track records, so I work on intervals. I start from the full area in long and sort tracks by row and then by their left endpoint. As I scan one row, I track the rightmost endpoint already accounted for. A new interval that ends before this point contributes nothing. Otherwise I subtract the cells starting at the larger of the interval's start and one past the current right edge. Sorting by start guarantees an interval cannot fill a gap behind that edge; any earlier interval affecting the new start overlaps the rightmost processed coverage or lies completely before the new interval. Resetting the cursor on a row change counts every occupied square once.

## 6. Algorithmic intuition and pattern recognition

Rows are independent, and sorted interval starts reduce union length to the sum of newly exposed tails. The total grid size is only a scalar.

## 7. Approach 1 — Brute-force solution

### Intuition

Mark each occupied cell and count the unmarked cells.

### Algorithm

1. Allocate a Boolean grid.
2. Mark every cell from every inclusive interval.
3. Count unmarked cells.

### Pseudocode

```text
for track (r,l,u):
    for c in l..u: occupied[r][c] = true
return n*m - count occupied
```

### Complexity

Time O(nm + km) worst case. Auxiliary space O(nm).

### Limitations

Grid dimensions make materializing or iterating cells impossible at full scale.

## 8. Approach 2 — Improved solution

Group tracks in a map keyed by row, sort each row's intervals and compute its union.

Time O(k log(k+1)+1). Auxiliary space O(k). Per-row merging can reduce total sorting work for thousands of sparse rows. Global sorting keeps the same bound and removes a map and several lists.

## 9. Approach 3 — Optimal solution

### 9.1 Core insight

Once intervals are ordered by start, an overlap can add only a right tail, while a separated interval adds all its cells.

### 9.2 Algorithm

1. Initialize free to (long)n multiplied by m.
2. Sort a copy of tracks by row and left endpoint.
3. At a new row reset the accounted right endpoint to zero.
4. When a track extends right, subtract only its uncounted inclusive tail.

### 9.3 Data structure selection

A shallow copy permits sorting without altering the input ordering. Scalar row and endpoint variables summarize the current union scan.

### 9.4 Pseudocode

```text
free = n*m in long
for (r,l,u) sorted by row,start:
    if r changes: right = 0
    if u > right:
        free -= u - max(l,right+1) + 1
        right = u
return free
```

### 9.5 Algorithm visualization

Section 12 traces the difference between a contained interval, an extending overlap and a new row.

## 10. Optimal Java code solution

Replace the supplied `Result` class with the class below. Put its imports with the starter imports and retain the supplied driver.

The exact `gridlandMetro` signature uses a checked int adapter. In the supplied driver replace `int result = Result.gridlandMetro(n, m, k, track);` with `long result = Result.gridlandMetroLong(n, m, k, track);`. The existing string conversion handles the decimal long result. Both paths were tested locally.

```java
import java.util.*;

class Result {
    public static int gridlandMetro(int n, int m, int k, List<List<Integer>> track) {
        return Math.toIntExact(gridlandMetroLong(n, m, k, track));
    }

    public static long gridlandMetroLong(int n, int m, int k, List<List<Integer>> track) {
        List<List<Integer>> ordered = new ArrayList<>(track);
        ordered.sort(Comparator.comparingInt((List<Integer> row) -> row.get(0))
                .thenComparingInt(row -> row.get(1)));

        int currentRow = 0;
        int right = 0;
        long free = (long) n * m;
        for (List<Integer> interval : ordered) {
            int row = interval.get(0);
            int start = interval.get(1);
            int end = interval.get(2);
            if (row != currentRow) {
                currentRow = row;
                right = 0;
            }
            if (end > right) {
                free -= end - Math.max(right + 1, start) + 1;
                right = end;
            }
        }
        return free;
    }
}
```

## 11. Code walkthrough

- Multiplication is promoted before evaluating the grid area.
- The endpoint is reset on every new row so overlapping columns on different rows are independent.
- The inclusive tail formula subtracts zero for any duplicate or contained interval.

## 12. Detailed dry run

### Input

```text
3 10 5
2 6 8
1 3 5
1 4 8
1 4 4
2 2 4
```

### Initial state

There are 30 cells and no occupied cells counted yet.

### Step-by-step execution

| Step | Current element/state | Operation | Updated state | Result |
|---:|---|---|---|---|
| 1 | Row 1, [3,5] | Subtract 3,4,5 | Right edge 5 | 27 |
| 2 | Row 1, [4,8] | Subtract only 6,7,8 | Right edge 8 | 24 |
| 3 | Row 1, [4,4] | Contained interval contributes zero | Right edge 8 | 24 |
| 4 | Row 2, [2,4] | Reset then subtract three cells | Right edge 4 | 21 |
| 5 | Row 2, [6,8] | Add disjoint coverage of three cells | Right edge 8 | 18 |

### Final output

```text
18
```

## 13. Proof of correctness

Within a row, after processing prior starts, let right be the maximum covered endpoint. Any new interval starting at l≤right has contiguous prior coverage from l to right: the earlier interval reaching right starts at or before l. If l>right, no cell of the new interval was counted. Thus the newly covered cells are exactly the range from max(l,right+1) through the new end when that end exceeds right; otherwise there are none. Resetting by row makes the same argument independent for each row. Starting from the full grid and subtracting each new occupied cell once yields the free count.

## 14. Time and space complexity analysis

### Time complexity

For k tracks, sorting their shallow copy costs O(k log(k+1)) and scanning costs O(k). There is no dependence on the product of grid dimensions.

### Space complexity

The shallow copy and reference sort workspace need O(k) memory. Input and the scalar answer are separate.

### Approach comparison

| Approach | Time | Auxiliary space | Trade-off |
|---|---|---|---|
| Baseline | O(nm + km) worst case | O(nm) | Independent tiny-grid reference |
| Grouped interval union | O(k log(k+1)+1) | O(k) | Naturally parallel by row |
| Recommended | O(k log(k+1)+1) | O(k) | Only touches listed tracks |

## 15. Edge cases and boundary conditions

- No tracks leaves the full grid area.
- Identical and nested tracks add no new occupied cells after the covering portion is counted.
- Tracks on different rows never overlap.

## 16. Test cases and expected results

The fixtures below ran locally on all three Java runtimes. Input and output cells preserve line order.

| Test case | Input | Expected output | Purpose | Verification |
|---|---|---|---|---|
| TC01 | 4 4 3<br>2 2 3<br>3 1 4<br>4 4 4 | 9 | Official sample | TESTED |
| TC02 | 1 1 0 | 1 | Small empty grid | TESTED |
| TC03 | 1 8 3<br>1 2 6<br>1 3 4<br>1 2 6 | 3 | Nested and duplicated tracks | TESTED |
| TC04 | 2 4 1<br>2 1 4 | 4 | Track covers the entire width | TESTED |
| TC05 | 3 10 5<br>2 6 8<br>1 3 5<br>1 4 8<br>1 4 4<br>2 2 4 | 18 | Detailed dry run | TESTED |
| TC06 | Maximum empty grid via long driver (generated) | 1000000000000000000 | Maximum empty grid via long driver with the long-output driver | TESTED |

## 17. Common mistakes and interview pitfalls

- Using int multiplication before promotion can overflow even with zero tracks.
- Subtracting every interval length double-counts overlaps.
- Treating endpoints as exclusive loses one cell from every disjoint interval.

## 18. Interview follow-up questions and answers

- **Would a line sweep by start and end events also work?** Yes, use half-open events and count positive coverage lengths on each row.
- **How could new tracks be supported online?** Maintain interval sets keyed by row and merge neighboring overlapping intervals on insertion.
- **Can adjacent disjoint tracks share one accounted span?** Yes. In integer cell counting there is no gap between an end and next start one greater.

## 19. Key takeaways and revision notes

Sort inclusive intervals within each row and subtract only coverage that extends the processed prefix of the current union.

- Time O(k log(k+1)+1).
- Auxiliary space O(k).

## 20. References and validation status

- Official specification and Java starter. [HackerRank — Gridland Metro](https://www.hackerrank.com/challenges/gridland-metro/problem)
- **PARTIAL**. The return type declared by the statement and Java starter cannot represent all counts at the verified grid dimensions. The adapted long driver covers the full range locally.
- **COMPILED**. JDK 17 compiled the code in Java 8 and Java 17 release modes.
- **TESTED**. 1 official sample or worked-example fixture(s), 3 additional fixture(s), the dry run and 1 stress or numeric-width fixture(s) passed on each of Java 8, 17 and 21.
- **DIFFERENTIAL_TESTED**. 100 generated comparisons passed on each JVM with seed 1729. The reference used enumerating occupied cells in a small set.
- HackerRank acceptance **UNVERIFIED**. No platform submission was made.
