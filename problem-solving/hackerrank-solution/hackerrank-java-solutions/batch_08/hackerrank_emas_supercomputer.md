# Problem 186: Ema's Supercomputer

## 1. Problem overview

| Attribute | Details |
|---|---|
| Problem number | 186 |
| Platform | HackerRank |
| Problem title | Ema's Supercomputer |
| Difficulty | Medium |
| Category | Grids |
| Primary pattern | Enumerate plus shapes and test disjoint masks |
| Secondary patterns | Bitsets, descending product pruning |
| Data structures | Candidate areas and BitSet footprints |
| Programming language | Java |
| Java compatibility | Java 17 target, tested on Java 8, 17 and 21 |
| Optimal time complexity | O(RC + PW + P log(P+1) + P²W) |
| Auxiliary space complexity | O(RC + PW) |
| Problem URL | [Official challenge](https://www.hackerrank.com/challenges/two-pluses/problem) |
| Verification status | Verified |

## 2. Problem statement

Place two nonoverlapping plus shapes on good cells. A plus has one center and four equal-length arms, and zero-length arms make a single-cell plus. Maximize the product of the areas of the two shapes.

## 3. Constraints

Both grid dimensions are 2–15 and cells are either good G or bad B. A footprint spans at most 225 cells. The prompt gives no sentinel for fewer than two good cells; the implementation returns zero when it finds no pair.

## 4. Input and output format

### Input format

Read R C followed by R rows of G and B characters.

### Output format

Return the greatest feasible area product as int.

### Function signature

```java
public static int twoPluses(List<String> grid)
```

### Sample input

Official sample.

```text
5 6
GGGGGG
GBBBGB
GGGGGG
GGBBGB
GGGGGG
```

### Sample output

```text
5
```

### Sample explanation

The first sample allows a plus of area five and a disjoint one-cell plus for product five. The second permits two disjoint area-five shapes, yielding 25.

## 5. Interview explanation

I enumerate every valid plus, including each smaller radius at a center. That matters because a large plus can overlap the best partner while a smaller version fits. I start with one good center, then grow one radius at a time as long as all four new arm cells are good and in bounds. I store the occupied cells as a bit set and save a snapshot for every valid radius. A pair is legal exactly when their masks have no common set bit. I sort the candidates by decreasing area, which lets me stop testing a first shape once its remaining products cannot improve the answer. The board has at most 225 cells, so exact enumeration is practical. I clone each growing mask before saving it so later growth cannot overwrite an earlier, smaller candidate.

## 6. Algorithmic intuition and pattern recognition

The geometry reduces to discrete occupied cells. Enumerating radii preserves smaller alternatives that can be critical to avoiding overlap.

## 7. Approach 1 — Brute-force solution

### Intuition

Enumerate plus candidate centers and radii, then compare both explicit cell sets for every valid pair.

### Algorithm

1. Generate cells for each shape and check that each is good.
2. Test all pairs by explicit cell intersection.
3. Keep the greatest product among disjoint pairs.

### Pseudocode

```text
for each valid plus p:
    for each later valid plus q:
        if no cell appears in both: maximize area(p)*area(q)
```

### Complexity

Time O(RC·D² + P²D²) with naive cell comparisons. Auxiliary space O(RC+PD).

### Limitations

Overlap checks can repeatedly compare all arm cells.

## 8. Approach 2 — Improved solution

Compress every valid plus footprint into a bitset and compare all pairs with bitwise intersection.

Time O(RC+PW+P²W). Auxiliary space O(RC+PW). This is exact and improves overlap checks. Descending sorting can prune pairs whose product is already too small.

## 9. Approach 3 — Optimal solution

### 9.1 Core insight

Grow each plus incrementally and keep a distinct bitset snapshot at every valid radius. BitSet.intersects detects overlap exactly.

### 9.2 Algorithm

1. For every good center, add its zero-radius candidate.
2. Extend in all four directions while the next four cells are valid.
3. Save the area and a mask copy for each successful radius.
4. Sort candidates by area and test disjoint pairs until further products cannot improve the best.

### 9.3 Data structure selection

A bit per cell encodes a footprint. Candidates store their area and their independent bitset snapshot.

### 9.4 Pseudocode

```text
for good center:
    add radius-zero mask
    for each feasible growth:
        set the four new bits; save a copy
sort by area descending
for each first shape:
    test later shapes until product <= best or a disjoint partner is found
```

### 9.5 Algorithm visualization

Section 12 traces why a smaller footprint permits a better compatible pair.

## 10. Optimal Java code solution

Replace the supplied `Result` class with the class below. Put its imports with the starter imports and retain the supplied driver.

```java
import java.util.*;

class Result {
    public static int twoPluses(List<String> grid) {
        int rows = grid.size();
        int columns = grid.get(0).length();
        char[][] cells = new char[rows][];
        int index = 0;
        for (String row : grid) {
            cells[index++] = row.toCharArray();
        }
        List<Plus> candidates = new ArrayList<>();
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < columns; c++) {
                if (cells[r][c] != 'G') {
                    continue;
                }
                BitSet occupied = new BitSet(rows * columns);
                occupied.set(r * columns + c);
                candidates.add(new Plus(1, (BitSet) occupied.clone()));
                for (int d = 1; r - d >= 0 && r + d < rows && c - d >= 0 && c + d < columns; d++) {
                    if (cells[r - d][c] != 'G' || cells[r + d][c] != 'G'
                            || cells[r][c - d] != 'G' || cells[r][c + d] != 'G') {
                        break;
                    }
                    occupied.set((r - d) * columns + c);
                    occupied.set((r + d) * columns + c);
                    occupied.set(r * columns + c - d);
                    occupied.set(r * columns + c + d);
                    candidates.add(new Plus(1 + 4 * d, (BitSet) occupied.clone()));
                }
            }
        }

        candidates.sort(Comparator.comparingInt((Plus plus) -> plus.area).reversed());
        int best = 0;
        for (int i = 0; i + 1 < candidates.size(); i++) {
            Plus first = candidates.get(i);
            for (int j = i + 1; j < candidates.size(); j++) {
                Plus second = candidates.get(j);
                int product = first.area * second.area;
                if (product <= best) {
                    break;
                }
                if (!first.cells.intersects(second.cells)) {
                    best = product;
                    break;
                }
            }
        }
        return best;
    }

    private static class Plus {
        final int area;
        final BitSet cells;

        Plus(int area, BitSet cells) {
            this.area = area;
            this.cells = cells;
        }
    }
}
```

## 11. Code walkthrough

- Each growth step visits exactly the four newly included axis cells.
- Cloning avoids changing the saved masks when the local shape is expanded.
- For each fixed first candidate, later areas are nonincreasing, so its first compatible partner is its strongest remaining one.

## 12. Detailed dry run

### Input

```text
3 4
GGGG
GGGG
GGGG
```

### Initial state

The only radius-one centers are (1,1) and (1,2); all good cells also form radius-zero candidates.

### Step-by-step execution

| Step | Current element/state | Operation | Updated state | Result |
|---:|---|---|---|---|
| 1 | Take both radius-one candidates | Areas 5 and 5 | Masks overlap on row 1 | Product 25 rejected |
| 2 | Take first radius-one candidate and a free corner | Areas 5 and 1 | Masks disjoint | Best 5 |
| 3 | Consider weaker later products | A different area-five plus can only tie with a singleton | No improvement | 5 |

### Final output

```text
5
```

## 13. Proof of correctness

A radius is valid exactly when all four arms remain on good cells. Starting at a good center and checking the four cells added per growth therefore enumerates every valid shape once. Any pair shares a cell exactly when its footprints have a common bit. Sorting changes no candidate shapes. For a fixed first candidate, later products can only fall, so stopping after a disjoint partner or when the product cannot beat the current maximum loses no improvement. All potentially better feasible pairs are considered.

## 14. Time and space complexity analysis

### Time complexity

Let D=min(R,C), P be the number of valid pluses, and W=ceil(RC/64). Growth and snapshotting cost O(RC+PW), sorting O(P log(P+1)) and worst-case pair comparisons O(P²W). P is at most O(RCD).

### Space complexity

The grid and P snapshots cost O(RC+PW) auxiliary space, with at most W words per mask.

### Approach comparison

| Approach | Time | Auxiliary space | Trade-off |
|---|---|---|---|
| Baseline | O(RC·D² + P²D²) with naive cell comparisons | O(RC+PD) | Direct geometric oracle |
| Unordered bitset comparisons | O(RC+PW+P²W) | O(RC+PW) | No area-based early stop |
| Recommended | O(RC + PW + P log(P+1) + P²W) | O(RC + PW) | Exact geometric pairing with word-sized overlap checks |

## 15. Edge cases and boundary conditions

- A single good cell is a valid radius-zero shape, but pairing still needs another good cell.
- Two large shapes may overlap even when their centers differ.
- A blocked cell stops all further growth along that center.

## 16. Test cases and expected results

The fixtures below ran locally on all three Java runtimes. Input and output cells preserve line order.

| Test case | Input | Expected output | Purpose | Verification |
|---|---|---|---|---|
| TC01 | 5 6<br>GGGGGG<br>GBBBGB<br>GGGGGG<br>GGBBGB<br>GGGGGG | 5 | Official sample | TESTED |
| TC02 | 6 6<br>BGBBGB<br>GGGGGG<br>BGBBGB<br>GGGGGG<br>BGBBGB<br>BGBBGB | 25 | Official sample | TESTED |
| TC03 | 2 2<br>GG<br>GG | 1 | Smallest all-good board | TESTED |
| TC04 | 3 3<br>BGB<br>GGG<br>BGB | 1 | One possible radius-one plus with no spare cell | TESTED |
| TC05 | 3 7<br>GGGGGGG<br>GGGGGGG<br>GGGGGGG | 25 | Two disjoint area-five pluses | TESTED |
| TC06 | 3 4<br>GGGG<br>GGGG<br>GGGG | 5 | Detailed dry run | TESTED |
| TC07 | Maximum all-good board (generated) | 377 | Maximum all-good board | TESTED |

## 17. Common mistakes and interview pitfalls

- Saving only each center's maximum radius discards useful smaller candidates.
- Comparing only center coordinates misses intersecting arms.
- Reusing the same BitSet object in all candidates makes earlier shapes grow incorrectly.

## 18. Interview follow-up questions and answers

- **Can there be a valid larger radius after a failed smaller one?** No, every larger plus contains every cell of the smaller footprint.
- **Why not greedily choose the largest plus?** It can occupy cells needed by the best pair of somewhat smaller shapes.
- **How would you return the actual plus locations?** Retain each center and radius along with its footprint and save the best pair.

## 19. Key takeaways and revision notes

Enumerate all valid radii, encode entire footprints, then maximize only over pairs with no shared bits.

- Time O(RC + PW + P log(P+1) + P²W).
- Auxiliary space O(RC + PW).

## 20. References and validation status

- Official specification and Java starter. [HackerRank — Ema's Supercomputer](https://www.hackerrank.com/challenges/two-pluses/problem)
- **VERIFIED**. The public statement and Java submission contract agree for the implemented behavior.
- **COMPILED**. JDK 17 compiled the code in Java 8 and Java 17 release modes.
- **TESTED**. 2 official sample or worked-example fixture(s), 3 additional fixture(s), the dry run and 1 stress or numeric-width fixture(s) passed on each of Java 8, 17 and 21.
- **DIFFERENTIAL_TESTED**. 100 generated comparisons passed on each JVM with seed 1729. The reference used explicit coordinate-set intersection over every valid shape pair.
- HackerRank acceptance **UNVERIFIED**. No platform submission was made.
