# Problem 98: The Bomberman Game

## 1. Problem overview

| Attribute | Details |
|---|---|
| Problem number | 98 |
| Platform | HackerRank |
| Problem title | The Bomberman Game |
| Difficulty | Medium |
| Category | Grids |
| Primary pattern | Period-four state reduction |
| Secondary patterns | Complement of a closed neighborhood |
| Data structures | Input snapshots and output rows |
| Programming language | Java |
| Java compatibility | Java 17 target. Executed locally on Java 8, 17, and 21. |
| Optimal time complexity | O(RC) |
| Auxiliary space complexity | O(RC) |
| Problem URL | [Official HackerRank challenge](https://www.hackerrank.com/challenges/bomber-man/problem) |
| Verification status | Verified |

## 2. Problem statement

Simulate the challenge’s grid game at time n. Initial marked cells survive through second one. Even seconds fill every cell. On odd seconds from three onward, all due markers and their orthogonal neighbors are cleared simultaneously.

## 3. Constraints

- 1 ≤ R,C ≤ 200.
- 1 ≤ n ≤ 10⁹.
- Cells are O or a period.

A second-by-second simulation is too expensive at the time bound. The odd states alternate between two transforms of the initial grid.

## 4. Input and output format

### Input format

Read R, C and n, then R lines of C characters.

### Output format

Return the final grid as a list of strings.

### Function signature

```java
public static List<String> bomberMan(int n, List<String> grid)
```

### Sample input

The first official sample is shown below.

```text
6 7 3
.......
...O...
....O..
.......
OO.....
OO.....
```

### Sample output

```text
OOO.OOO
OO...OO
OOO...O
..OO.OO
...OOOO
...OOOO
```

### Sample explanation

At time three, the initial O cells and their orthogonal neighborhoods are empty. All other cells were filled at the preceding even second.

## 5. Interview explanation

I keep the timing separate from the neighborhood rule. Time one is the input state and every even time is fully marked. For the next odd time, start from a full grid and clear the old markers and their four neighbors. That gives a transform T of the prior odd state, read from a snapshot so clearing one cell cannot affect which others are due. Applying T twice leaves a superset of the original set of marked cells, while T itself reverses containment. Those properties imply T applied three times equals T applied once. Thus for odd time after one I need only the first or second transform, selected by time modulo four. Time one remains a separate case because a later second with the same remainder can represent a transformed state.

## 6. Algorithmic intuition and pattern recognition

Large time with a repeated local transition suggests proving a cycle. Here symmetric neighborhoods make the odd-state transform an order-reversing operation with a two-state cycle after the initial state.

## 7. Approach 1 — Brute-force solution

### Intuition

Simulate each second and track marker timestamps.

### Algorithm

1. Record the expiry time of every original marker.
2. Fill empty cells on even seconds.
3. Snapshot the due cells and clear all affected positions together.
4. Stop at n.

### Pseudocode

```text
for each second: plant or clear timestamped cells simultaneously
```

### Complexity

- Time O(nRC).
- Auxiliary space O(RC).

### Limitations

Can require a billion whole-grid steps.

## 8. Approach 2 — Improved solution

Compute early snapshots once and detect a repeated time-parity state. The neighborhood argument gives the period directly, so a map of whole grid states is unnecessary.

## 9. Approach 3 — Optimal solution

### 9.1 Core insight

T(A) is the complement of the closed orthogonal neighborhood of A, and T³(A)=T(A).

### 9.2 Algorithm

1. Return the input at n=1.
2. Return a full grid for even n.
3. Form T(initial) for odd n.
4. When n mod 4 is 1 and n>1, apply T again.

### 9.3 Data structure selection

Use a snapshot of the old rows and a fresh target char grid initialized to O.

### 9.4 Pseudocode

```text
if n==1: return initial
if n even: return full
first = T(initial)
return first if n mod 4 == 3 else T(first)
```

### 9.5 Algorithm visualization

```mermaid
flowchart TD
    A["Read the requested time"] --> B{"Time equals one?"}
    B -->|Yes| C["Return the initial grid"]
    B -->|No| D{"Even time?"}
    D -->|Yes| E["Return a full grid"]
    D -->|No| F["Compute the first neighborhood complement"]
    F --> G{"Time mod four equals three?"}
    G -->|Yes| H["Return the first complement"]
    G -->|No| I["Compute and return the second complement"]
```

## 10. Optimal Java code solution

Replace the supplied Result class and keep the driver. Put any imports above the class. 

```java
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

class Result {
    public static List<String> bomberMan(int n, List<String> grid) {
        if (n == 1) {
            return new ArrayList<>(grid);
        }
        if ((n & 1) == 0) {
            return asRows(full(grid.size(), grid.get(0).length()));
        }
        List<String> first = nextOdd(grid);
        return n % 4 == 3 ? first : nextOdd(first);
    }

    private static List<String> nextOdd(List<String> prior) {
        char[][] next = full(prior.size(), prior.get(0).length());
        int row = 0;
        for (String line : prior) {
            for (int column = 0; column < line.length(); column++) {
                if (line.charAt(column) == 'O') {
                    clear(next, row, column);
                    clear(next, row - 1, column);
                    clear(next, row + 1, column);
                    clear(next, row, column - 1);
                    clear(next, row, column + 1);
                }
            }
            row++;
        }
        return asRows(next);
    }

    private static void clear(char[][] grid, int row, int column) {
        if (row >= 0 && row < grid.length && column >= 0 && column < grid[row].length) {
            grid[row][column] = '.';
        }
    }

    private static char[][] full(int rows, int columns) {
        char[][] grid = new char[rows][columns];
        for (char[] row : grid) {
            Arrays.fill(row, 'O');
        }
        return grid;
    }

    private static List<String> asRows(char[][] grid) {
        List<String> rows = new ArrayList<>(grid.length);
        for (char[] row : grid) {
            rows.add(new String(row));
        }
        return rows;
    }
}
```

## 11. Code walkthrough

The transform reads from old rows only and clears into a separate full grid. The bounds helper handles corners and edges.

## 12. Detailed dry run

### Input

```text
3 3 7
...
.O.
...
```

### Initial state

Initial marked set A consists only of the center.

### Step-by-step execution

| Time | Marked positions | Rule |
|---|---|---|
| 1 | center | initial snapshot |
| 2 | every position | even fill |
| 3 | four corners | first neighborhood complement |
| 5 | center | second neighborhood complement |
| 7 | four corners | repeats the time-3 state |

### Final output

```text
O.O
...
O.O
```

## 13. Proof of correctness

At each odd update after time one, the preceding even second made the board full and the earlier odd state identifies all markers due at this update. Clearing their closed neighborhoods yields T of that prior odd state. Neighborhoods are symmetric, so no point of A lies in the neighborhood of T(A). Thus A is contained in T²(A). The transform reverses inclusions, giving T³(A)⊆T(A). Applying the same containment to T(A) gives T(A)⊆T³(A). Equality proves the two-state odd cycle after the first transform. Even and initial cases follow directly from the timing rules.

## 14. Time and space complexity analysis

R and C are grid dimensions and n is the requested time.

### Time complexity

The algorithm builds at most two transformed grids and makes constant work per cell, for Θ(RC).

### Space complexity

Temporary grid and row snapshots take O(RC). The final returned rows require O(RC) output storage.

### Approach comparison

| Approach | Time | Auxiliary space | Advantages | Limitations |
|---|---|---|---|---|
| Baseline | O(nRC) | O(RC) | Direct correctness reference | Can require a billion whole-grid steps. |
| Cycle detection with snapshots | O(RC) for this period | O(RC) | Discovers repeated states | Retains a history of grid snapshots |
| Recommended | O(RC) | O(RC) | T(A) is the complement of the closed orthogonal neighborhood of A, and T³(A)=T(A). | Uses the verified input contract |

## 15. Edge cases and boundary conditions

- Time one preserves the input.
- Even times are always full.
- A single-cell grid follows the same phase logic.
- Clear only orthogonal neighbors, not diagonals.

## 16. Test cases and expected results

Slashes in test inputs and outputs separate lines. Additional expected results were independently derived and then compared through the Java driver.

| Test | Input | Expected output | Purpose | Verification |
|---|---|---|---|---|
| TC01 | `6 7 3 / ....... / ...O... / ....O.. / ....... / OO..... / OO.....` | `OOO.OOO / OO...OO / OOO...O / ..OO.OO / ...OOOO / ...OOOO` | Official sample 1 | TESTED |
| TC02 | `1 1 1 / .` | `.` | Initial one-cell grid | TESTED |
| TC03 | `2 3 6 / .O. / ..O` | `OOO / OOO` | Even time full | TESTED |
| TC04 | `3 3 5 / ... / .O. / ...` | `... / .O. / ...` | Second odd state | TESTED |
| TC05 | `3 3 7 / ... / .O. / ...` | `O.O / ... / O.O` | Odd cycle repeats | TESTED |
| TC06 | `1 2 999999999 / O.` | `..` | Huge time | TESTED |

## 17. Common mistakes and interview pitfalls

- Handle n=1 before the modulo-four cases.
- Use an immutable snapshot for simultaneous clearing.
- Do not propagate clearing from a marker that was only removed as a neighbor.

## 18. Interview follow-up questions and answers

- What if neighbors included diagonals? The period proof still holds if the neighborhood relation remains symmetric.
- Can memory be reduced? A representation with bitsets can compress the boolean grids.
- What if marker delays differ? The odd-state transform would no longer capture all needed timer information.

## 19. Key takeaways and revision notes

Compute at most two neighborhood complements and choose by time phase. Time O(RC), extra space O(RC).

## 20. References and validation status

- Specification **VERIFIED**. The canonical challenge page supplies the problem statement, difficulty, constraints, examples, and Java starter. [Official HackerRank challenge](https://www.hackerrank.com/challenges/bomber-man/problem).
- Compilation **COMPILED**. JDK 17 compiled Java 8 and Java 17 builds, which ran locally on Java 8, 17, and 21.
- Samples and additional cases **TESTED**. 1 official sample set, 5 additional cases, the dry run, and 1 separate stress case passed.
- Differential testing **DIFFERENTIAL_TESTED**. 100 generated comparisons passed with seed 1729. Reference method — Track marker expiry timestamps and the simultaneous removal set at each second.
- HackerRank submission **UNVERIFIED**. No submission was made.
