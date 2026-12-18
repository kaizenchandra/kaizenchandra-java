# Problem 95: Forming a Magic Square

## 1. Problem overview

| Attribute | Details |
|---|---|
| Problem number | 95 |
| Platform | HackerRank |
| Problem title | Forming a Magic Square |
| Difficulty | Medium |
| Category | Mathematics |
| Primary pattern | Symmetry enumeration |
| Secondary patterns | L1 conversion cost |
| Data structures | One seed and eight orientations |
| Programming language | Java |
| Java compatibility | Java 17 target. Executed locally on Java 8, 17, and 21. |
| Optimal time complexity | O(1) |
| Auxiliary space complexity | O(1) |
| Problem URL | [Official HackerRank challenge](https://www.hackerrank.com/challenges/magic-square-forming/problem) |
| Verification status | Verified |

## 2. Problem statement

Change a 3×3 input grid into a normal 3×3 magic square using the numbers 1 through 9 exactly once. A cell change costs the absolute difference. Return the least total cost.

## 3. Constraints

- The grid is exactly 3×3.
- Each input entry is 1 through 9.
- The target uses each value once and all lines have the same sum.

There are eight distinct normal 3×3 magic squares. They are rotations and reflections of one seed.

## 4. Input and output format

### Input format

Read three lines with three integers each.

### Output format

Return the minimum conversion cost as int.

### Function signature

```java
public static int formingMagicSquare(List<List<Integer>> s)
```

### Sample input

The first official sample is shown below.

```text
4 9 2
3 5 7
8 1 5
```

### Sample output

```text
1
```

### Sample explanation

Only the bottom-right 5 needs to become 6 in the first sample, costing 1.

## 5. Interview explanation

I separate the search over target grids from the cost calculation. The normal three-by-three magic squares all belong to the same symmetry family. Every line must add to fifteen, the middle is five, and opposite cells sum to ten. The corner parity constraints force the four even values into the corners. Once a symmetry puts eight in the upper left and six in the upper right, the remaining values are forced. I generate the four rotations of that seed and of its reflection. For each target I add the absolute differences of the nine cells and return the smallest sum. Eight candidates are a complete constant-size search. The input can repeat values because distinctness applies to the selected target grid.

## 6. Algorithmic intuition and pattern recognition

The input size is fixed, so search the small legal target family instead of exploring arbitrary edit sequences. Symmetry removes redundant case derivation.

## 7. Approach 1 — Brute-force solution

### Intuition

Enumerate permutations of values 1 through 9.

### Algorithm

1. Place every permutation in a 3×3 grid.
2. Test all eight row, column, and diagonal sums.
3. Minimize cost among magic candidates.

### Pseudocode

```text
for permutation in 1..9: if all line sums are equal, compare absolute edit cost
```

### Complexity

- Time O(9!·9).
- Auxiliary space O(9).

### Limitations

Tests hundreds of thousands of nonmagic permutations.

## 8. Approach 2 — Improved solution

Use the line-sum and center constraints to prune a backtracking permutation search. Enumerating the symmetry family is shorter once its completeness is established.

## 9. Approach 3 — Optimal solution

### 9.1 Core insight

The target set is the eight spatial orientations of one proven seed.

### 9.2 Algorithm

1. Store the seed and its reflection orientation.
2. Check all four rotations of each.
3. Sum absolute differences across nine cells.
4. Return the least cost.

### 9.3 Data structure selection

Read the supplied grid directly and use one static 3×3 seed. Coordinates represent each orientation without copying candidates.

### 9.4 Pseudocode

```text
for reflected in false,true:
    for quarter-turn in 0..3:
        evaluate nine coordinate-mapped costs and update best
```

### 9.5 Algorithm visualization

The problem-specific trace in section 12 shows the state transitions.

## 10. Optimal Java code solution

Replace the supplied Result class and keep the driver. Put any imports above the class. 

```java
import java.util.List;

class Result {
    private static final int[][] SEED = {
        {8, 1, 6}, {3, 5, 7}, {4, 9, 2}
    };

    public static int formingMagicSquare(List<List<Integer>> s) {
        int best = Integer.MAX_VALUE;
        for (int reflection = 0; reflection < 2; reflection++) {
            for (int turns = 0; turns < 4; turns++) {
                int cost = 0;
                for (int row = 0; row < 3; row++) {
                    for (int column = 0; column < 3; column++) {
                        int target = orientedValue(row, column, turns, reflection == 1);
                        cost += Math.abs(s.get(row).get(column) - target);
                    }
                }
                best = Math.min(best, cost);
            }
        }
        return best;
    }

    private static int orientedValue(int row, int column, int turns, boolean reflect) {
        for (int i = 0; i < turns; i++) {
            int newRow = column;
            column = 2 - row;
            row = newRow;
        }
        return SEED[row][reflect ? 2 - column : column];
    }
}
```

## 11. Code walkthrough

The coordinate helper rotates the sampled location by quarter turns and optionally reflects its column. Inverse and forward rotations cover the same four targets.

## 12. Detailed dry run

### Input

```text
8 1 6
3 5 7
4 9 1
```

### Initial state

The nine input cells equal the seed except for the bottom-right point.

### Step-by-step execution

| Orientation | Change evidence | Running best |
|---|---|---|
| No reflection, zero turns | bottom-right 1→2 costs 1 | 1 |
| Other rotations | none equals input because it repeats 1 | 1 |
| Reflections | also cannot equal input | 1 |

### Final output

```text
1
```

## 13. Proof of correctness

The three row sums partition 1..9, so each magic sum is 45/3=15. The four lines through the center count each outer entry once and the center four times, so 45+3×center=60 forces 5. Each opposite pair sums to 10 and hence has equal parity. If all corners were odd, each edge midpoint would also be odd by the adjacent-corner equation, which is impossible. If adjacent corners had mixed parity, all four edge midpoints would be even and two corners would also be even, requiring six even numbers. Thus all four corners are even. Rotate to place 8 upper left. Its opposite is 2, and reflection about that diagonal can place 6 upper right and 4 lower left. Each edge midpoint is then forced by its row or column, giving the seed. The seed satisfies the full definition, and its rotations and reflections preserve it. Finally, each candidate’s exact edit cost is the sum of independent absolute cell differences, so taking the least gives the optimum.

## 14. Time and space complexity analysis

The size is fixed at 3×3 and the number of orientations is eight.

### Time complexity

At most 8×9 cell costs are evaluated, with at most three coordinate updates per cell, so the time is constant.

### Space complexity

The fixed seed and temporary scalar costs occupy constant space. No candidate grid is materialized.

### Approach comparison

| Approach | Time | Auxiliary space | Advantages | Limitations |
|---|---|---|---|---|
| Baseline | O(9!·9) | O(9) | Direct correctness reference | Tests hundreds of thousands of nonmagic permutations. |
| Line-pruned permutation search | O(1) for 3×3 | O(1) for 3×3 | Derives targets by search | Explores more branches |
| Recommended | O(1) | O(1) | The target set is the eight spatial orientations of one proven seed. | Uses the verified input contract |

## 15. Edge cases and boundary conditions

- An existing valid magic square costs zero.
- Repeated input values are allowed.
- Multiple target grids can have the same optimum.

## 16. Test cases and expected results

Slashes in test inputs and outputs separate lines. Additional expected results were independently derived and then compared through the Java driver.

| Test | Input | Expected output | Purpose | Verification |
|---|---|---|---|---|
| TC01 | `4 9 2 / 3 5 7 / 8 1 5` | `1` | Official sample 1 | TESTED |
| TC02 | `4 8 2 / 4 5 7 / 6 1 6` | `4` | Official sample 2 | TESTED |
| TC03 | `8 1 6 / 3 5 7 / 4 9 2` | `0` | Seed already magic | TESTED |
| TC04 | `6 1 8 / 7 5 3 / 2 9 4` | `0` | Reflection already magic | TESTED |
| TC05 | `5 5 5 / 5 5 5 / 5 5 5` | `20` | Each entry identical | TESTED |
| TC06 | `8 1 6 / 3 5 7 / 4 9 1` | `1` | One changed cell | TESTED |

## 17. Common mistakes and interview pitfalls

- Check all eight orientations, including reflections.
- Conversion costs are absolute differences, not the number of changed cells.
- Do not assume the original entries are distinct.

## 18. Interview follow-up questions and answers

- What if the dimension can vary? The eight-target characterization only applies to the normal 3×3 case.
- Can you return the target grid? Save the winning orientation.
- Why is the center fixed? Summing the four lines through it counts the center three extra times.

## 19. Key takeaways and revision notes

Generate the complete eight-square family and minimize cellwise absolute cost. Time O(1), extra space O(1).

## 20. References and validation status

- Specification **VERIFIED**. The canonical challenge page supplies the problem statement, difficulty, constraints, examples, and Java starter. [Official HackerRank challenge](https://www.hackerrank.com/challenges/magic-square-forming/problem).
- Compilation **COMPILED**. JDK 17 compiled Java 8 and Java 17 builds, which ran locally on Java 8, 17, and 21.
- Samples and additional cases **TESTED**. 2 official sample sets, 4 additional cases, the dry run, and 0 separate stress cases passed.
- Differential testing **DIFFERENTIAL_TESTED**. 100 generated comparisons passed with seed 1729. Reference method — Exhaustively enumerate all 9! permutations to build legal targets.
- HackerRank submission **UNVERIFIED**. No submission was made.
