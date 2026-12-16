# Problem 46: Crossword Puzzle

## 1. Problem overview

| Attribute | Details |
|---|---|
| Problem number | 46 |
| Platform | HackerRank |
| Problem title | Crossword Puzzle |
| Difficulty | Medium |
| Category | Backtracking |
| Primary pattern | Slot constraint search |
| Secondary patterns | Minimum remaining values and rollback |
| Data structures | Mutable grid, slots and word/slot flags |
| Programming language | Java |
| Java compatibility | Java 17 target. Execution checked on Java 8, 17 and 21. |
| Optimal time complexity | O(RC + w! · w²L) upper bound |
| Auxiliary space complexity | O(RC + wL + w) |
| Problem URL | [Official HackerRank challenge](https://www.hackerrank.com/challenges/crossword-puzzle/problem) |
| Verification status | Verified |

## 2. Problem statement

Fill a 10×10 grid with every word from a semicolon-separated list. Open cells are hyphens, blocked cells are plus signs. Each word fills an entire horizontal or vertical slot and intersecting letters must agree.

## 3. Constraints

- Grid size is 10×10 and input cells are + or −.
- The word list contains 1 through 10 words, made from uppercase ASCII letters.
- A word that fits a straight slot has length at most 10.

Search is small but choices can interact across crossings. Discover maximal slots first and use exact lengths to constrain which words can go where.

## 4. Input and output format

### Input format

Read ten grid rows, then the semicolon-delimited word list.

### Output format

Return the ten filled rows. The public task specifies a filled grid and supplies no unsatisfiable-output format.

### Function signature


```java
public static List<String> crosswordPuzzle(List<String> crossword, String words)
```

The first official example is shown below.

### Sample input


```text
+-++++++++
+-++++++++
+-++++++++
+-----++++
+-+++-++++
+-+++-++++
+++++-++++
++------++
+++++-++++
+++++-++++
LONDON;DELHI;ICELAND;ANKARA
```

### Sample output


```text
+L++++++++
+O++++++++
+N++++++++
+DELHI++++
+O+++C++++
+N+++E++++
+++++L++++
++ANKARA++
+++++N++++
+++++D++++
```

### Sample explanation

DELHI fills the five-cell row slot. Its crossings force LONDON and ICELAND, leaving ANKARA for the final six-cell row slot.

## 5. Interview explanation

I represent a crossword as maximal horizontal and vertical slots with intersections. Trying all permutations works but can waste time completing assignments that violate an early crossing. I select an unfilled slot with the fewest compatible unused words. A word is compatible only if its length fits and every already-written character agrees. I place it, record which cells I changed, and recurse. If the branch fails I undo only those changes, leaving letters written by earlier perpendicular slots. A zero-candidate slot cuts off the branch immediately. Word indices distinguish duplicate occurrences. The search is still exponential in the worst case, but selecting the most constrained slot exposes contradictions early. I stop only when every slot is assigned, so one plausible row cannot stand in for a complete solution.

## 6. Algorithmic intuition and pattern recognition

Crossword fitting is a constraint satisfaction problem. Commit the most constrained slot, then propagate its letters implicitly through compatibility checks.

## 7. Approach 1 — Brute-force solution

### Intuition

Enumerate every assignment of the given words to the slots.

### Algorithm

1. Find all slots.
2. Try every permutation of the words across these slots.
3. After each complete assignment check lengths and crossings.

### Pseudocode


```text
for each permutation of words:
    if all assigned words fit their slots and crossings: return grid
```

### Complexity

- Time O(RC + w! · wL).
- Auxiliary space O(RC + wL).

### Limitations

Waits until a full permutation to prune conflicts.

## 8. Approach 2 — Improved solution

Reject incompatible placements immediately and undo them when a later choice fails. This often checks far fewer permutations. Choosing a dynamically constrained slot can expose a dead end earlier than a predetermined order.

## 9. Approach 3 — Optimal solution

### 9.1 Core insight

Exact slot lengths and crossing letters give small candidate sets. A slot with zero candidates invalidates the current branch.

### 9.2 Algorithm

1. Parse maximal horizontal and vertical open runs, with isolated open cells represented as single-cell slots.
2. Choose the unassigned slot with the fewest fitting unused words.
3. Place a candidate while logging newly written cells. Recurse and undo on failure.
4. Return the filled rows after all slots are assigned.

### 9.3 Data structure selection

The copied char grid stores current crossing constraints. Boolean arrays track assigned slots and used word indices. Each recursion level owns a change mask for the current placement.

### 9.4 Pseudocode


```text
search(unfilled):
    if zero: return true
    choose slot with fewest compatible unused words
    for each fitting unused word:
        write into blank cells, remembering them
        recurse; if solved return true
        restore only newly written cells
    return false
```

### 9.5 Algorithm visualization


```mermaid
flowchart TD
    A["Choose an unfilled slot with the fewest candidates"] --> B{"Any candidate fits?"}
    B -->|No| C["Report failure to the parent state"]
    B -->|Yes| D["Place an unused word and record new letters"]
    D --> E{"Remaining slots can be filled?"}
    E -->|Yes| F["Keep the completed grid"]
    E -->|No| G["Undo only new letters and try the next word"]
    G --> B
```


## 10. Optimal Java code solution

Replace the starter `Result` class with this class. Keep the supplied `Solution` driver. 


```java
import java.util.ArrayList;
import java.util.List;

class Result {
    public static List<String> crosswordPuzzle(List<String> crossword, String words) {
        char[][] grid = new char[crossword.size()][];
        int row = 0;
        for (String line : crossword) {
            grid[row++] = line.toCharArray();
        }
        List<Slot> slots = collectSlots(grid);
        String[] wordList = words.split(";");
        if (slots.size() != wordList.length
                || !fill(grid, slots, wordList, new boolean[slots.size()],
                         new boolean[wordList.length], slots.size())) {
            throw new IllegalArgumentException("Crossword has no matching fill");
        }

        List<String> result = new ArrayList<>(grid.length);
        for (char[] line : grid) {
            result.add(new String(line));
        }
        return result;
    }

    private static List<Slot> collectSlots(char[][] grid) {
        List<Slot> slots = new ArrayList<>();
        for (int row = 0; row < grid.length; row++) {
            for (int column = 0; column < grid[row].length; column++) {
                if (!open(grid, row, column)) {
                    continue;
                }
                boolean left = open(grid, row, column - 1);
                boolean right = open(grid, row, column + 1);
                boolean above = open(grid, row - 1, column);
                boolean below = open(grid, row + 1, column);
                if (!left && right) {
                    slots.add(slotAt(grid, row, column, 0, 1));
                }
                if (!above && below) {
                    slots.add(slotAt(grid, row, column, 1, 0));
                }
                if (!left && !right && !above && !below) {
                    slots.add(new Slot(row, column, 0, 1, 1));
                }
            }
        }
        return slots;
    }

    private static Slot slotAt(char[][] grid, int row, int column, int dr, int dc) {
        int length = 0;
        while (open(grid, row + length * dr, column + length * dc)) {
            length++;
        }
        return new Slot(row, column, dr, dc, length);
    }

    private static boolean open(char[][] grid, int row, int column) {
        return row >= 0 && row < grid.length && column >= 0
                && column < grid[row].length && grid[row][column] == '-';
    }

    private static boolean fill(char[][] grid, List<Slot> slots, String[] words,
                                boolean[] filled, boolean[] used, int remaining) {
        if (remaining == 0) {
            return true;
        }

        int nextSlot = -1;
        int fewest = words.length + 1;
        for (int slot = 0; slot < slots.size(); slot++) {
            if (filled[slot]) {
                continue;
            }
            int candidates = 0;
            for (int word = 0; word < words.length; word++) {
                if (!used[word] && slots.get(slot).fits(grid, words[word])) {
                    candidates++;
                }
            }
            if (candidates == 0) {
                return false;
            }
            if (candidates < fewest) {
                fewest = candidates;
                nextSlot = slot;
            }
        }

        Slot slot = slots.get(nextSlot);
        filled[nextSlot] = true;
        for (int i = 0; i < words.length; i++) {
            if (used[i] || !slot.fits(grid, words[i])) {
                continue;
            }
            used[i] = true;
            int changed = slot.place(grid, words[i]);
            if (fill(grid, slots, words, filled, used, remaining - 1)) {
                return true;
            }
            slot.undo(grid, changed);
            used[i] = false;
        }
        filled[nextSlot] = false;
        return false;
    }

    private static final class Slot {
        private final int row;
        private final int column;
        private final int dr;
        private final int dc;
        private final int length;

        Slot(int row, int column, int dr, int dc, int length) {
            this.row = row;
            this.column = column;
            this.dr = dr;
            this.dc = dc;
            this.length = length;
        }

        boolean fits(char[][] grid, String word) {
            if (word.length() != length) {
                return false;
            }
            for (int i = 0; i < length; i++) {
                char cell = grid[row + i * dr][column + i * dc];
                if (cell != '-' && cell != word.charAt(i)) {
                    return false;
                }
            }
            return true;
        }

        int place(char[][] grid, String word) {
            int changed = 0;
            for (int i = 0; i < length; i++) {
                int r = row + i * dr;
                int c = column + i * dc;
                if (grid[r][c] == '-') {
                    grid[r][c] = word.charAt(i);
                    changed |= 1 << i;
                }
            }
            return changed;
        }

        void undo(char[][] grid, int changed) {
            for (int i = 0; i < length; i++) {
                if ((changed & (1 << i)) != 0) {
                    grid[row + i * dr][column + i * dc] = '-';
                }
            }
        }
    }
}
```

## 11. Code walkthrough

Slot discovery tracks forward directions only and requires a boundary at the starting cell. Runs of length one are ignored unless the cell has no horizontal or vertical neighbor. The rollback bit mask has enough bits for the ten cells of a valid slot.

## 12. Detailed dry run

### Input


```text
+-++++++++
+-++++++++
+-++++++++
+-----++++
+-+++-++++
+-+++-++++
+++++-++++
++------++
+++++-++++
+++++-++++
LONDON;DELHI;ICELAND;ANKARA
```

### Initial state

The discovered slots are vertical (0,1), horizontal (3,1), vertical (3,5), and horizontal (7,2). Their lengths are 6,5,7,6.

### Step-by-step execution

| Step | Selected slot | Word | Consequence |
|---|---|---|---|
| 1 | Horizontal (3,1) | DELHI | fixes D at (3,1) and I at (3,5) |
| 2 | Vertical (0,1) | LONDON | fits D at its fourth position |
| 3 | Vertical (3,5) | ICELAND | fits I and writes A at (7,5) |
| 4 | Horizontal (7,2) | ANKARA | agrees at the A crossing |

### Final output


```text
+L++++++++
+O++++++++
+N++++++++
+DELHI++++
+O+++C++++
+N+++E++++
+++++L++++
++ANKARA++
+++++N++++
+++++D++++
```

## 13. Proof of correctness

A valid completion fills each discovered maximal slot with a word of matching length. The search branches over every compatible unused word for its chosen slot, so any valid completion extending the current state belongs to a branch that is tried unless another valid solution has already been found. Placement preserves every previously committed crossing, and undo restores exactly the cells changed by that branch. A state with no candidates cannot extend to a solution. When no slots remain, every word occurrence was used once and every crossing agrees, so the produced grid satisfies the puzzle.

## 14. Time and space complexity analysis

Let R and C denote board dimensions, w the number of slots and L the maximum word length.

### Time complexity

Slot collection is O(RC) because each open cell appears in at most one horizontal and one vertical run. There are O(w!) recursive states in a coarse worst-case bound; choosing a slot tests up to w² word-slot pairs at O(L) each.

### Space complexity

The board copy uses O(RC), words use O(wL), and slots, flags and recursion use O(w). The returned rows use O(RC) output space.

### Approach comparison

| Approach | Time complexity | Auxiliary space | Advantages | Limitations |
|---|---|---|---|---|
| Baseline | O(RC + w! · wL) | O(RC + wL) | Direct completeness argument | Waits until a full permutation to prune conflicts. |
| Fixed-order backtracking | O(RC + w! · wL) upper bound | O(RC + wL) | Prunes during assignment | A poor slot order may delay contradictions |
| Recommended | O(RC + w! · w²L) upper bound | O(RC + wL + w) | Prunes incompatible crossings before filling the whole board | Worst-case factorial search |

## 15. Edge cases and boundary conditions

- Only full open runs may be filled.
- A word crossing an existing letter must match exactly.
- Repeated word occurrences need separate usage flags.
- A failing branch must restore only cells it changed.

## 16. Test cases and expected results

A slash in the input or output column separates lines. Every listed case was executed locally through the official HackerRank Java 8 starter driver. Additional examples were independently derived before execution.

| Test case | Input | Expected output | Purpose | Verification |
|---|---|---|---|---|
| TC01 | `+-++++++++ / +-++++++++ / +-++++++++ / +-----++++ / +-+++-++++ / +-+++-++++ / +++++-++++ / ++------++ / +++++-++++ / +++++-++++ / LONDON;DELHI;ICELAND;ANKARA` | `+L++++++++ / +O++++++++ / +N++++++++ / +DELHI++++ / +O+++C++++ / +N+++E++++ / +++++L++++ / ++ANKARA++ / +++++N++++ / +++++D++++` | Official sample 1 | TESTED |
| TC02 | `+-++++++++ / +-++++++++ / +-------++ / +-++++++++ / +-++++++++ / +------+++ / +-+++-++++ / +++++-++++ / +++++-++++ / ++++++++++ / AGRA;NORWAY;ENGLAND;GWALIOR` | `+E++++++++ / +N++++++++ / +GWALIOR++ / +L++++++++ / +A++++++++ / +NORWAY+++ / +D+++G++++ / +++++R++++ / +++++A++++ / ++++++++++` | Official sample 2 | TESTED |
| TC03 | `++++++-+++ / ++------++ / ++++++-+++ / ++++++-+++ / +++------+ / ++++++-+-+ / ++++++-+-+ / ++++++++-+ / ++++++++-+ / ++++++++-+ / ICELAND;MEXICO;PANAMA;ALMATY` | `++++++I+++ / ++MEXICO++ / ++++++E+++ / ++++++L+++ / +++PANAMA+ / ++++++N+L+ / ++++++D+M+ / ++++++++A+ / ++++++++T+ / ++++++++Y+` | Official sample 3 | TESTED |
| TC04 | `++++++++++ / ---------- / ++++++++++ / ++++++++++ / ++++++++++ / ++++++++++ / ++++++++++ / ++++++++++ / ++++++++++ / ++++++++++ / ABCDEFGHIJ` | `++++++++++ / ABCDEFGHIJ / ++++++++++ / ++++++++++ / ++++++++++ / ++++++++++ / ++++++++++ / ++++++++++ / ++++++++++ / ++++++++++` | One full-width horizontal slot | TESTED |
| TC05 | `+-++++++++ / +-++++++++ / +-++++++++ / +-++++++++ / ++++++++++ / ++++++++++ / ++++++++++ / ++++++++++ / ++++++++++ / ++++++++++ / JAVA` | `+J++++++++ / +A++++++++ / +V++++++++ / +A++++++++ / ++++++++++ / ++++++++++ / ++++++++++ / ++++++++++ / ++++++++++ / ++++++++++` | One vertical slot | TESTED |
| TC06 | `++++++++++ / +-++++++++ / +---++++++ / +-++++++++ / ++++++++++ / ++++++++++ / ++++++++++ / ++++++++++ / ++++++++++ / ++++++++++ / ATE;CAT` | `++++++++++ / +C++++++++ / +ATE++++++ / +T++++++++ / ++++++++++ / ++++++++++ / ++++++++++ / ++++++++++ / ++++++++++ / ++++++++++` | Crossing forces rollback | TESTED |

## 17. Common mistakes and interview pitfalls

- Do not match a word inside part of a longer slot.
- Do not clear all letters during rollback or earlier intersections will be lost.
- A single-use flag should be attached to a word occurrence.

## 18. Interview follow-up questions and answers

- How would you improve very hard grids? Maintain candidate sets incrementally and propagate newly forced placements.
- Can multiple fillings be returned? Continue searching after a solution and snapshot every grid.
- How would you test rollback specifically? Use a grid with intersecting equal-length candidates whose first legal placement blocks a later slot.

## 19. Key takeaways and revision notes

Model slots and crossings explicitly, choose the fewest candidates, and undo only newly written cells. Time O(RC + w! · w²L) upper bound, auxiliary space O(RC + wL + w).

## 20. References and validation status

- Specification **VERIFIED**. The canonical challenge page supplies the statement, constraints, samples, and Java 8 starter. [HackerRank challenge](https://www.hackerrank.com/challenges/crossword-puzzle/problem).
- Java **COMPILED**. JDK 17 built the Java solution and its execution driver with both `--release 8` and `--release 17`. The Java 8 build ran on JDK 8. The Java 17 build ran on JDK 17 and JDK 21.
- Official samples **TESTED**. 3 official sample input/output sets passed.
- Additional cases **TESTED**. 3 table cases and the dry run passed.
- Differential testing **DIFFERENTIAL_TESTED**. 100 generated stdin cases matched an independent reference using seed 1729. Reference method — Enumerate assignments of words to two intersecting slots and verify crossings.
- HackerRank submission **UNVERIFIED**. No submission was made.
