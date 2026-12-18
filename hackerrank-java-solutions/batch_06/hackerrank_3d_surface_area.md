# Problem 142: 3D Surface Area

## 1. Problem overview

| Attribute | Details |
|---|---|
| Problem number | 142 |
| Platform | HackerRank |
| Problem title | 3D Surface Area |
| Difficulty | Medium |
| Category | Grids |
| Primary pattern | Surface contribution by height differences |
| Secondary patterns | Boundary padding, rolling row |
| Data structures | Previous-height array and left neighbor |
| Programming language | Java |
| Java compatibility | Java 17 target, tested on Java 8, 17 and 21 |
| Optimal time complexity | O(HW) |
| Auxiliary space complexity | O(W) |
| Problem URL | [Official challenge](https://www.hackerrank.com/challenges/3d-surface-area/problem) |
| Verification status | Verified |

## 2. Problem statement

Every grid cell holds a vertical stack of unit cubes. Return the total exposed surface area of the combined solid, including the bottom faces. Faces shared by two cubes are internal.

## 3. Constraints

The grid dimensions are 1–100 and each cell height is 1–100. A loose upper bound of six faces per cube still fits int.

## 4. Input and output format

### Input format

Read H W and then H rows of W positive heights.

### Output format

Return the total number of exposed unit faces as int.

### Function signature

```java
public static int surfaceArea(List<List<Integer>> A)
```

### Sample input

Official sample.

```text
1 1
1
```

### Sample output

```text
6
```

### Sample explanation

A 1×1 grid of height one is a single cube with six exposed faces.

## 5. Interview explanation

I count exposure by columns instead of creating individual cubes. Every stack is positive, so each contributes one top and one bottom face. Along a shared side between heights a and b, faces overlap up to the smaller height, leaving exactly the absolute height difference exposed. At the boundary I treat the neighbor outside the grid as height zero. In a row-major scan I compare each column with its left and upper neighbors and add the right boundary for each row and the bottom boundary at the end. That visits each interface once. A previous-row array plus the height to the left is enough, giving time proportional to the number of grid cells and storage proportional to the width. The upper and left interfaces are never counted again from the other side, which is what keeps the total exact.

## 6. Algorithmic intuition and pattern recognition

Surface area comes from visible differences in elevation. Adjacent positive stacks hide their common side area, leaving the unmatched strip.

## 7. Approach 1 — Brute-force solution

### Intuition

Build the solid's voxel coordinates and count missing neighbors of each cube.

### Algorithm

1. Store every occupied cube in a coordinate set.
2. For each cube check its six neighbors.
3. Count every absent neighbor.

### Pseudocode

```text
for occupied voxel:
    for each axis neighbor:
        if neighbor absent: area++
```

### Complexity

Time O(S) expected. Auxiliary space O(S).

### Limitations

S is the total number of cubes, which may be much larger than the number of height entries.

## 8. Approach 2 — Improved solution

From each cell count max(0,height−neighborHeight) in all four side directions.

Time O(HW). Auxiliary space O(1) with random-access input. This is equally efficient and easy on a primitive matrix. The rolling row implementation supports sequential list access and visits interior interfaces once.

## 9. Approach 3 — Optimal solution

### 9.1 Core insight

Each shared interface contributes the absolute height difference, and each outer side contributes the full boundary height.

### 9.2 Algorithm

1. Prepare a width-sized row of zero heights.
2. Traverse cells, adding two horizontal faces and differences to left and above.
3. After each row add its final height as the right wall.
4. After all rows add the last row heights as the bottom edge's vertical wall.

### 9.3 Data structure selection

Previous heights are stored by column and overwritten only after use. The left height resets to zero at each new row.

### 9.4 Pseudocode

```text
for row:
    left = 0
    for column height:
        area += 2 + abs(height-left) + abs(height-previous[column])
        update left and previous[column]
    area += left
area += sum(previous)
```

### 9.5 Algorithm visualization

Section 12 traces the top, bottom, internal and boundary contributions to a small solid.

## 10. Optimal Java code solution

Replace the supplied `Result` class with the class below. Put its imports with the starter imports and retain the supplied driver.

```java
import java.util.*;

class Result {
    public static int surfaceArea(List<List<Integer>> A) {
        int width = A.get(0).size();
        int[] previous = new int[width];
        int area = 0;
        for (List<Integer> row : A) {
            int left = 0;
            int column = 0;
            for (int height : row) {
                area += 2 + Math.abs(height - left) + Math.abs(height - previous[column]);
                left = height;
                previous[column++] = height;
            }
            area += left;
        }
        for (int height : previous) {
            area += height;
        }
        return area;
    }
}
```

## 11. Code walkthrough

- The arrays' initial zeros represent off-board neighbors above the first row.
- Updating previous[column] after computing its difference retains exactly the prior row.
- The final previous array holds the heights along the last row.

## 12. Detailed dry run

### Input

```text
2 2
1 2
3 1
```

### Initial state

Previous row [0,0], left=0 and total=0.

### Step-by-step execution

| Step | Current element/state | Operation | Updated state | Result |
|---:|---|---|---|---|
| 1 | First row, height 1 | Add 2+1+1 | Previous [1,0] | 4 |
| 2 | First row, height 2 | Add 2+1+2 and right wall 2 | Previous [1,2] | 11 |
| 3 | Second row, height 3 | Add 2+3+2 | Previous [3,2] | 18 |
| 4 | Second row, height 1 | Add 2+2+1 and right wall 1 | Previous [3,1] | 24 |
| 5 | Bottom-side wall | Add 3+1 | All interfaces counted | 28 |

### Final output

```text
28
```

## 13. Proof of correctness

Every exposed face is horizontal or along a vertical interface. The positive cell height guarantees one top and one bottom face per stack. At a vertical interface, the overlapping lower portion is internal and the remaining number of exposed faces equals the absolute height difference. Outside the grid height zero gives exactly the exposed outer side. The left-and-above traversal plus right and bottom boundary steps visits every vertical interface once, and no horizontal face is counted there. The resulting sum is exact.

## 14. Time and space complexity analysis

### Time complexity

H and W are grid dimensions. The algorithm visits HW heights once and O(H+W) boundary entries, totaling O(HW).

### Space complexity

One previous-row array requires O(W) auxiliary storage. The input grid is not copied.

### Approach comparison

| Approach | Time | Auxiliary space | Trade-off |
|---|---|---|---|
| Baseline | O(S) expected | O(S) | Direct unit-face enumeration |
| Four directional contributions | O(HW) | O(1) with random-access input | Works directly with a random-access matrix |
| Recommended | O(HW) | O(W) | Avoids expanding stacks into cubes |

## 15. Edge cases and boundary conditions

- A single column of height h contributes 2+4h.
- Equal neighboring heights contribute zero on their shared side.
- Single-row and single-column grids still include both opposite outside boundaries.

## 16. Test cases and expected results

The fixtures below ran locally on all three Java runtimes. Input and output cells preserve line order.

| Test case | Input | Expected output | Purpose | Verification |
|---|---|---|---|---|
| TC01 | 1 1<br>1 | 6 | Official sample | TESTED |
| TC02 | 3 3<br>1 3 4<br>2 2 3<br>1 2 4 | 60 | Official sample | TESTED |
| TC03 | 1 1<br>5 | 22 | Tall single stack | TESTED |
| TC04 | 2 2<br>2 2<br>2 2 | 24 | Equal block | TESTED |
| TC05 | 1 3<br>2 3 2 | 26 | One uneven row | TESTED |
| TC06 | 2 2<br>1 2<br>3 1 | 28 | Detailed dry run | TESTED |
| TC07 | Maximum positive uniform grid (generated) | 60000 | Maximum positive uniform grid | TESTED |

## 17. Common mistakes and interview pitfalls

- Omitting bottom faces changes the requested exposed area.
- Adding both absolute differences at a shared edge doubles its exposed strip.
- If zero heights were allowed, adding two horizontal faces unconditionally would be wrong.

## 18. Interview follow-up questions and answers

- **How would you handle zero heights?** Add two horizontal faces only at positive cells; keep the height-difference logic.
- **What changes for arbitrary holes inside a stack?** Heights no longer describe occupancy; use per-layer or voxel data.
- **Can a stream of rows be processed?** Yes, retain only the previous row and the current previous column.

## 19. Key takeaways and revision notes

Count top and bottom per positive stack, then use absolute height differences once per interface.

- Time O(HW).
- Auxiliary space O(W).

## 20. References and validation status

- Official specification and Java starter. [HackerRank — 3D Surface Area](https://www.hackerrank.com/challenges/3d-surface-area/problem)
- **VERIFIED**. The public statement and Java submission contract agree for the implemented behavior.
- **COMPILED**. JDK 17 compiled the code in Java 8 and Java 17 release modes.
- **TESTED**. 2 official sample or worked-example fixture(s), 3 additional fixture(s), the dry run and 1 stress or numeric-width fixture(s) passed on each of Java 8, 17 and 21.
- **DIFFERENTIAL_TESTED**. 100 generated comparisons passed on each JVM with seed 1729. The reference used voxel expansion and checking all six faces of every cube.
- HackerRank acceptance **UNVERIFIED**. No platform submission was made.
