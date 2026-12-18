# LeetCode 827 — Making A Large Island

## 1. Problem Statement

For a square binary grid, you may change at most one zero to one. Return the largest area of a four-connected land component achievable. The code overwrites land entries with component labels during analysis.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 827 |
| Difficulty | Hard |
| Primary Pattern | Depth-First Search |
| Supporting Patterns | Connected-component labels; deduplication |
| Data Structures | Grid, primitive stack and area table |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/making-a-large-island/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `[[1,0],[0,1]]` | 3 | Either zero joins both singleton islands. |
| `[[1,1],[1,1]]` | 4 | Already one island, so no flip is needed. |

### Constraints

- The grid has n rows and n columns with `1 <= n <= 500`.
- Every initial cell holds either 0 or 1. Connectivity is orthogonal.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

A flipped zero joins exactly the islands touching its four sides. Those islands can be discovered once and their sizes reused for every potential flip.

### 2.2 Pattern Recognition

The goal involves one edit to a connectivity graph. Labels turn each candidate into a constant-size calculation based on the pre-edit connected components.

### 2.3 Optimal Strategy

Label each original island with an ID at least 2 and save its area. Then consider each water cell and add 1 to the sum of its distinct neighboring components' areas.

### 2.4 Why This Approach?

Each flood fill processes an original component once. Only four IDs may contribute to a flip, so a short reused array is enough to detect duplicates.

## 3. Interview Explanation

I’ll first find and label the original islands so that I don’t need to re-run a flood fill for every possible flip. I scan for land labeled one, give that island a new ID, and use an explicit stack to flood its neighboring land. As I go, I count its cells and store the size under that ID. In the second pass, a water cell can join exactly the labeled islands next to its four sides. I add their sizes once each and include the flipped cell itself. I also keep the largest original island in case no flip is possible. Both passes are linear in the grid area, and the explicit stack avoids using the Java call stack for a large island.

## 4. Step-by-Step Algorithm

1. Scan for unlabeled land and iteratively visit its component using an integer stack of flattened cells. Mark on push with a new label.
2. Record each component's area by label and retain the best original area.
3. For each water cell, inspect the four neighbors and sum each seen land ID once, starting from one.
4. Compare every flip score with the current best and return it.

## 5. Optimal Java Solution

```java
class Solution {
    private static final int[] OFFSET = {-1, 0, 1, 0, -1};

    public int largestIsland(int[][] grid) {
        int n = grid.length;
        int[] area = new int[n * n + 2];
        int[] stack = new int[n * n];
        int label = 2;
        int best = 0;
        for (int row = 0; row < n; row++) {
            for (int col = 0; col < n; col++) {
                if (grid[row][col] == 1) {
                    area[label] = labelIsland(grid, row, col, label, stack);
                    best = Math.max(best, area[label++]);
                }
            }
        }

        int[] seen = new int[4];
        for (int row = 0; row < n; row++) {
            for (int col = 0; col < n; col++) {
                if (grid[row][col] != 0) {
                    continue;
                }
                int used = 0;
                int merged = 1;
                for (int d = 0; d < 4; d++) {
                    int r = row + OFFSET[d];
                    int c = col + OFFSET[d + 1];
                    if (!inside(r, c, n) || grid[r][c] == 0) {
                        continue;
                    }
                    int neighbor = grid[r][c];
                    int i = 0;
                    while (i < used && seen[i] != neighbor) {
                        i++;
                    }
                    if (i == used) {
                        seen[used++] = neighbor;
                        merged += area[neighbor];
                    }
                }
                best = Math.max(best, merged);
            }
        }
        return best;
    }

    private int labelIsland(int[][] grid, int row, int col, int label, int[] stack) {
        int n = grid.length;
        int count = 0;
        int size = 0;
        grid[row][col] = label;
        stack[size++] = row * n + col;
        while (size > 0) {
            int cell = stack[--size];
            count++;
            for (int d = 0; d < 4; d++) {
                int r = cell / n + OFFSET[d];
                int c = cell % n + OFFSET[d + 1];
                if (inside(r, c, n) && grid[r][c] == 1) {
                    grid[r][c] = label;
                    stack[size++] = r * n + c;
                }
            }
        }
        return count;
    }

    private boolean inside(int row, int col, int n) {
        return row >= 0 && row < n && col >= 0 && col < n;
    }
}
```

### Code Explanation

Each component uses its own ID greater than one, so the traversal never confuses processed land with new land. For each zero, only the used prefix of the four-ID scratch array represents previously counted neighbors.

## 6. Detailed Dry Run

### 6.1 Input

`grid=[[1,1,0],[1,0,1],[0,1,1]]`.

### 6.2 Initial State

Flood fill labels the upper-left area with 2 and the lower-right area with 3. Both have area 3.

```mermaid
flowchart LR
    A["Island 2, area 3"] --- B["Water at (1,1)"]
    B --- C["Island 3, area 3"]
    B --> D["Flip area 7"]
```

### 6.3 Execution Trace

| Water coordinate | Adjacent IDs | Distinct IDs | Area after flip |
| --- | --- | --- | --- |
| (0,2) | 3,2 | 2,3 | 7 |
| (1,1) | 2,3,3,2 | 2,3 | 7 |
| (2,0) | 2,3 | 2,3 | 7 |

### 6.4 Final State and Output

Return 7. The center flip counts each of its two neighboring islands only once.

## 7. Correctness Reasoning

Every flood starts on an unvisited land cell, marks it and visits precisely the connected land reachable from it. Marking before push ensures no duplicates, so the saved area is exact. After a flip, the only new edges are between the flipped cell and adjacent land. The resulting component is exactly that cell plus the union of the distinct adjacent original components. The algorithm scores each possible flip by that formula and also includes the best original component, so it returns the maximum feasible area.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| All water | `[[0,0],[0,0]]` | 1 | One new land cell. |
| All land | `[[1,1],[1,1]]` | 4 | Best existing area. |
| Same island on two sides | `[[1,1],[1,0]]` | 4 | Deduplicate the neighbor label. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

One new cell can connect multiple pre-existing components and has at most four incident edges.

### 9.2 Problem-Solving Mental Model

Cache connected components once, then score local edits by the union of neighboring labels.

### 9.3 Key Insight to Remember

An original island contributes its area once, regardless of how many sides touch the flip.

### 9.4 Common Mistakes and Pitfalls

Summing adjacent sizes without checking IDs double-counts. Labeling on pop can unnecessarily enqueue the same cell several times.

### 9.5 Interviewer Expectations

Define original connectivity, explain mutation, and handle both all-water and all-land grids.

### 9.6 Pattern Transfer

LeetCode 200 — Number of Islands uses the same initial connected-component traversal.

### 9.7 Memory Hook

Label once, then score each water cell by its unique neighbors.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**Θ(n²) worst case.** Scan the grid twice and inspect four neighbors per explored or scored cell.

### 10.2 Space Complexity

**O(n²) auxiliary.** Allocate an iterative stack and a lookup for component areas. The input itself holds the labels. **O(1) output.** Return one area.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | Θ(n²) worst case | Scan the grid twice and inspect four neighbors per explored or scored cell. |
| Auxiliary Space | O(n²) | Allocate an iterative stack and a lookup for component areas. The input itself holds the labels. |
| Output Space | O(1) | Return one area. |

## 11. Quick Revision Notes

- Pattern and state — component labeling and local merge scoring.
- Invariant — every original island has exactly one area and ID.
- Boundary — flipping is optional.
- Pitfall — sum distinct labels only.
- Time Θ(n²) worst case. Auxiliary space O(n²).
- Label once, then score each water cell by its unique neighbors.

## 12. References

- [LeetCode 827 — Making A Large Island](https://leetcode.com/problems/making-a-large-island/description/)
