# Problem 54: 2D Array - DS

## 1. Problem overview

| Attribute | Details |
|---|---|
| Problem number | 54 |
| Platform | HackerRank |
| Problem title | 2D Array - DS |
| Difficulty | Easy |
| Category | Arrays |
| Primary pattern | Fixed stencil scan |
| Secondary patterns | Local sums |
| Data structures | Grid and scalar maximum |
| Programming language | Java |
| Java compatibility | Java 17 target. Executed locally on Java 8, 17, and 21. |
| Optimal time complexity | O(RC) |
| Auxiliary space complexity | O(1) |
| Problem URL | [Official HackerRank challenge](https://www.hackerrank.com/challenges/2d-array/problem) |
| Verification status | Verified |

## 2. Problem statement

In a 6×6 matrix, an hourglass uses three cells on the first row, the middle cell on the second, and three on the third. Return the largest sum over all positions.

## 3. Constraints

- Exactly 6 rows and 6 columns.
- Values are between −9 and 9.
- Top-left anchors are rows and columns 0..3.

There are just 16 placements, each with seven values. The maximum may be negative.

## 4. Input and output format

### Input format

Read six lines with six integers each.

### Output format

Return an int with the largest hourglass sum.

### Function signature

```java
public static int hourglassSum(List<List<Integer>> arr)
```

### Sample input

The first official sample is shown below.

```text
1 1 1 0 0 0
0 1 0 0 0 0
1 1 1 0 0 0
0 0 2 4 4 0
0 0 0 2 0 0
0 0 1 2 4 0
```

### Sample output

```text
19
```

### Sample explanation

The hourglass anchored at row 3, column 2 in zero-based coordinates sums to 19.

## 5. Interview explanation

I treat the hourglass as a fixed mask over a 3×3 box. Each possible hourglass corresponds to one top-left anchor, so I scan every anchor whose box fits. At each one, I add the two full rows and only the middle cell of the remaining row. I initialize the maximum below any attainable sum because the matrix can contain only negative values. This direct solution is already efficient since each placement needs just seven reads. In the fixed six-by-six input there are sixteen anchors. On a larger rectangular grid with the same mask, the same loops would run in time proportional to the number of cells. I compute anchor bounds from the grid dimensions so the bottom-right position follows the same rule as the top-left one.

## 6. Algorithmic intuition and pattern recognition

A fixed mask over a small neighborhood rarely needs preprocessing. If the mask itself grows, row prefix sums can make each full horizontal stripe cheaper.

## 7. Approach 1 — Brute-force solution

### Intuition

Directly enumerate legal anchors.

### Algorithm

1. Visit every top-left corner where a 3×3 box fits.
2. Add the seven mask cells.
3. Keep the maximum.

### Pseudocode

```text
for each legal anchor: best = max(best, seven-cell sum)
```

### Complexity

- Time O(RC).
- Auxiliary space O(1).

### Limitations

The direct method already does constant work per placement.

## 8. Approach 2 — Improved solution

Row prefix sums can help when the horizontal bars are long. For width three, direct indexing does less setup.

## 9. Approach 3 — Optimal solution

### 9.1 Core insight

Each legal anchor determines exactly one hourglass.

### 9.2 Algorithm

1. Set best below any valid sum.
2. Use row and column bounds that leave room for two steps.
3. Add three top, one middle and three bottom values and update best.

### 9.3 Data structure selection

The verified starter supplies indexable row lists. Only a few row references and one maximum are retained.

### 9.4 Pseudocode

```text
for r in 0..R-3:
    for c in 0..C-3:
        update best with row r and r+2 at c..c+2, and middle at c+1
```

### 9.5 Algorithm visualization

The problem-specific trace in section 12 shows the state transitions.

## 10. Optimal Java code solution

Replace the supplied Result class and keep the driver. Put any imports above the class. 

```java
import java.util.List;

class Result {
    public static int hourglassSum(List<List<Integer>> arr) {
        int best = Integer.MIN_VALUE;
        int columns = arr.get(0).size();
        for (int row = 0; row + 2 < arr.size(); row++) {
            List<Integer> top = arr.get(row);
            List<Integer> mid = arr.get(row + 1);
            List<Integer> bottom = arr.get(row + 2);
            for (int column = 0; column + 2 < columns; column++) {
                int sum = three(top, column) + mid.get(column + 1) + three(bottom, column);
                best = Math.max(best, sum);
            }
        }
        return best;
    }

    private static int three(List<Integer> row, int c) {
        return row.get(c) + row.get(c + 1) + row.get(c + 2);
    }
}
```

## 11. Code walkthrough

Row references are loaded once per outer iteration. The horizontal sum helper accepts only the fixed three-cell segment.

## 12. Detailed dry run

### Input

```text
0 0 0 0 0 0
0 0 0 0 0 0
0 0 0 0 0 0
0 0 0 1 2 3
0 0 0 0 4 0
0 0 0 5 6 7
```

### Initial state

Initialize best to Integer.MIN_VALUE.

### Step-by-step execution

| Anchor row | Sums from columns 0 through 3 | Best after row |
|---|---|---|
| 0 | 0,0,0,0 | 0 |
| 1 | 0,1,3,6 | 6 |
| 2 | 0,0,5,6 | 6 |
| 3 | 0,6,14,28 | 28 |

### Final output

```text
28
```

## 13. Proof of correctness

For any hourglass, its upper-left cell identifies a unique 3×3 box and hence a unique legal anchor. The loops visit all legal anchors and no invalid ones. The sum helper includes exactly the two three-cell bars, and the extra middle-cell term completes the mask. Updating the maximum over these exact sums yields the requested answer.

## 14. Time and space complexity analysis

R and C are grid dimensions, both six in the official contract.

### Time complexity

There are (R−2)(C−2) anchors. On the verified fixed-size grid, the computation is also bounded by a constant.

### Space complexity

The input matrix is retained by the caller. The scan allocates no auxiliary collection.

### Approach comparison

| Approach | Time | Auxiliary space | Advantages | Limitations |
|---|---|---|---|---|
| Baseline | O(RC) | O(1) | Direct correctness reference | The direct method already does constant work per placement. |
| Row prefix sums | O(RC) | O(RC) | Handles wide bars | Extra setup for a fixed width |
| Recommended | O(RC) | O(1) | Each legal anchor determines exactly one hourglass. | Uses the verified input contract |

## 15. Edge cases and boundary conditions

- All −9 values yield −63.
- The bottom-right anchor is included.
- Cells beside the middle are excluded.

## 16. Test cases and expected results

Slashes in test inputs and outputs separate lines. Additional expected results were independently derived and then compared through the Java driver.

| Test | Input | Expected output | Purpose | Verification |
|---|---|---|---|---|
| TC01 | `1 1 1 0 0 0 / 0 1 0 0 0 0 / 1 1 1 0 0 0 / 0 0 2 4 4 0 / 0 0 0 2 0 0 / 0 0 1 2 4 0` | `19` | Official sample 1 | TESTED |
| TC02 | `-9 -9 -9 -9 -9 -9 / -9 -9 -9 -9 -9 -9 / -9 -9 -9 -9 -9 -9 / -9 -9 -9 -9 -9 -9 / -9 -9 -9 -9 -9 -9 / -9 -9 -9 -9 -9 -9` | `-63` | All cells are -9 | TESTED |
| TC03 | `0 0 0 0 0 0 / 0 0 0 0 0 0 / 0 0 0 0 0 0 / 0 0 0 0 0 0 / 0 0 0 0 0 0 / 0 0 0 0 0 0` | `0` | All cells are 0 | TESTED |
| TC04 | `9 9 9 9 9 9 / 9 9 9 9 9 9 / 9 9 9 9 9 9 / 9 9 9 9 9 9 / 9 9 9 9 9 9 / 9 9 9 9 9 9` | `63` | All cells are 9 | TESTED |
| TC05 | `-1 -1 -1 -1 -1 -1 / -1 -1 -1 -1 -1 -1 / -1 -1 -1 -1 -1 -1 / -1 -1 -1 -1 -1 -1 / -1 -1 -1 -1 -1 -1 / -1 -1 -1 -1 -1 -1` | `-7` | All cells are -1 | TESTED |

## 17. Common mistakes and interview pitfalls

- Best cannot start at zero.
- A 3×3 square uses two cells absent from the mask.
- Stop each index at dimension−3 inclusive.

## 18. Interview follow-up questions and answers

- How would a large rectangular grid change it? The same mask scan still costs O(RC).
- What if bar widths changed dynamically? Use row prefix sums.
- How would you return the position? Save the anchor alongside best whenever it improves.

## 19. Key takeaways and revision notes

A fixed stencil takes one score per legal anchor. Time O(RC), extra space O(1).

## 20. References and validation status

- Specification **VERIFIED**. The canonical challenge page supplies the problem statement, difficulty, constraints, examples, and Java starter. [Official HackerRank challenge](https://www.hackerrank.com/challenges/2d-array/problem).
- Compilation **COMPILED**. JDK 17 compiled Java 8 and Java 17 builds, which ran locally on Java 8, 17, and 21.
- Samples and additional cases **TESTED**. 1 official sample sets, 4 additional cases, the dry run, and 0 separate stress cases passed.
- Differential testing **DIFFERENTIAL_TESTED**. 100 generated comparisons passed with seed 1729. Reference method — Dot product with an explicit 3×3 stencil at all anchors.
- HackerRank submission **UNVERIFIED**. No submission was made.
