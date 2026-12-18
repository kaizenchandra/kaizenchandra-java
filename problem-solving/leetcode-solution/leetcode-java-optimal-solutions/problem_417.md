# LeetCode 417 — Pacific Atlantic Water Flow

## 1. Problem Statement

Water can move side-to-side between adjacent grid cells only when the destination height is no greater than the starting height. The top and left borders touch the Pacific, and the bottom and right borders touch the Atlantic. Return all coordinates from which water can reach both oceans, using potentially different paths and any output order. Preserve the heights.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 417 |
| Difficulty | Medium |
| Primary Pattern | Multi-source BFS |
| Supporting Patterns | Reverse reachability, matrix traversal |
| Data Structures | Byte flag grid, reusable primitive queue |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/pacific-atlantic-water-flow/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `heights=[[1,2],[4,3]]` | `[[0,1],[1,0],[1,1]]` | Each listed cell reaches both border sets. |
| `heights=[[5]]` | `[[0,0]]` | The only cell touches both oceans. |

### Constraints

- `1 ≤ m,n ≤ 200`, `m == heights.length`, `n == heights[r].length`, and `0 ≤ heights[r][c] ≤ 100,000`.
- The flow includes equal heights and only the four side directions.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

Instead of starting a separate downhill search at each cell, reverse flow edges. Starting from each ocean finds every cell capable of reaching it.

### 2.2 Pattern Recognition

This is a reachability intersection from two boundary source sets in a directed graph. Reversing edges turns many destination queries into two traversals.

### 2.3 Optimal Strategy

For each ocean seed all adjacent boundary cells. BFS inward through neighbors of equal or greater height and store the ocean's flag bit per reached cell. Emit coordinates whose flag has both bits.

### 2.4 Why This Approach?

Only two linear traversals are needed. A primitive queue can be reused because its active prefix is rebuilt for each ocean.

## 3. Interview Explanation

I would reverse the direction of the flow search. Water goes downhill or stays level, so a reverse search can move uphill or stay level. I start a multi-source BFS from the top and left edges for the Pacific, then another from bottom and right for the Atlantic. Each search marks the set of cells from which a real downhill path reaches that ocean, because reversing a path preserves its endpoints and reverses every allowed step. I use two bits per cell, marking at enqueue so each search adds a cell at most once. When both passes finish I collect cells whose two bits are set. Each traversal checks four neighbors per visited cell, and the intersection also takes one scan, giving O(mn) time and auxiliary space.

## 4. Step-by-Step Algorithm

1. Allocate flag storage and a reusable queue.
2. For the chosen ocean, mark and enqueue the touching row and column, excluding their duplicated corner.
3. Expand side neighbors that are in bounds, unmarked for this ocean, and at least as high as the current cell.
4. Run this procedure for both oceans with different flag bits.
5. Scan the grid in row-major order and return positions whose marker is 3.

## 5. Optimal Java Solution

```java
import java.util.ArrayList;
import java.util.List;

class Solution {
    public List<List<Integer>> pacificAtlantic(int[][] heights) {
        int rows = heights.length;
        int columns = heights[0].length;
        byte[][] reached = new byte[rows][columns];
        int[] queue = new int[rows * columns];
        reach(heights, reached, queue, 0, 0, 1);
        reach(heights, reached, queue, rows - 1, columns - 1, 2);

        List<List<Integer>> result = new ArrayList<>();
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < columns; c++) {
                if (reached[r][c] == 3) {
                    result.add(List.of(r,c));
                }
            }
        }
        return result;
    }

    private void reach(int[][] height, byte[][] reached, int[] queue, int edgeRow, int edgeColumn, int bit) {
        int rows = height.length;
        int columns = height[0].length;
        int read = 0;
        int write = 0;
        for (int c = 0; c < columns; c++) {
            reached[edgeRow][c] |= bit;
            queue[write++] = edgeRow * columns + c;
        }
        for (int r = 0; r < rows; r++) {
            if (r != edgeRow) {
                reached[r][edgeColumn] |= bit;
                queue[write++] = r * columns + edgeColumn;
            }
        }
        int[] direction = {-1,0,1,0,-1};
        while (read < write) {
            int cell = queue[read++];
            int row = cell / columns;
            int col = cell % columns;
            for (int d = 0; d < 4; d++) {
                int r = row + direction[d];
                int c = col + direction[d+1];
                if (r >= 0 && r < rows && c >= 0 && c < columns
                        && (reached[r][c] & bit) == 0 && height[r][c] >= height[row][col]) {
                    reached[r][c] |= bit;
                    queue[write++] = r * columns + c;
                }
            }
        }
    }
}
```

### Code Explanation

The queue stores flattened coordinates. Its read and write pointers reset for each search, while existing flags remain. The second BFS tests only its own bit when deciding what to queue.

## 6. Detailed Dry Run

### 6.1 Input

`heights=[[1,2],[4,3]]`.

### 6.2 Initial State

All flags are zero. Pacific seeds in queue order are (0,0), (0,1), (1,0).

```mermaid
flowchart LR
    A["Pacific edges (0,0), (0,1), (1,0)"] --> B["Reverse expansion adds (1,1)"]
    C["Atlantic edges (1,0), (1,1), (0,1)"] --> D["No further reverse move"]
    B --> E["Intersection: (0,1), (1,0), (1,1)"]
    D --> E
```

### 6.3 Execution Trace

| Ocean | Cell removed | Newly discovered | Pending queue after |
| --- | --- | --- | --- |
| Pacific | (0,0) | None | [(0,1),(1,0)] |
| Pacific | (0,1) | (1,1) | [(1,0),(1,1)] |
| Pacific | (1,0), then (1,1) | None | [] |
| Atlantic | Seed row 1 then column 1 | (1,0), (1,1), (0,1) | [(1,0),(1,1),(0,1)] |
| Atlantic | All three in queue order | None | [] |

### 6.4 Final State and Output

Return `[[0,1],[1,0],[1,1]]`. Cell (0,0) can only reach the Pacific.

## 7. Correctness Reasoning

For two adjacent cells p and q, forward flow p→q is permitted precisely when q's height is at most p's. Thus any reverse BFS path from an ocean cell corresponds to a forward water path to that ocean, and each forward path can be reversed to a search path. BFS visits exactly the cells reachable along the permitted reverse edges. A cell qualifies for output exactly when it appears in both reached sets.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| One cell | `[[5]]` | `[[0,0]]` | Both oceans touch it. |
| Flat square | `[[1,1],[1,1]]` | All four pairs | Equal heights are allowed. |
| Increasing single row | `[[1,2,3]]` | All three pairs | Both oceans touch the same row. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Repeated downhill reachability to fixed boundaries suggests reverse traversal from those boundaries.

### 9.2 Problem-Solving Mental Model

Reverse the edge predicate and then intersect two reachable sets.

### 9.3 Key Insight to Remember

A cell can flow downhill to an ocean exactly when the ocean can reach it via reversed, nondecreasing moves.

### 9.4 Common Mistakes and Pitfalls

Reverse the height inequality correctly, include equality, and keep discovery state distinct for each ocean.

### 9.5 Interviewer Expectations

Show the forward/reverse correspondence, handle repeated corner seeds, and account for queue space.

### 9.6 Pattern Transfer

Surrounded Regions (130) also turns a border-related property into a boundary-seeded search.

### 9.7 Memory Hook

Flow uphill from both oceans and keep the overlap.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(mn).** Each cell in the m × n grid enters each ocean traversal at most once and checks four neighbors. The final intersection scans the grid once.

### 10.2 Space Complexity

**O(mn) auxiliary.** The flag grid and reusable queue are proportional to the number of cells. **O(r) output.** Return r coordinate pairs, each of constant size.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(mn) | Each cell in the m × n grid enters each ocean traversal at most once and checks four neighbors. The final intersection scans the grid once. |
| Auxiliary Space | O(mn) | The flag grid and reusable queue are proportional to the number of cells. |
| Output Space | O(r) | Return r coordinate pairs, each of constant size. |

## 11. Quick Revision Notes

- Pattern: two reverse multi-source BFS passes.
- Reverse edges allow equal or greater height.
- A flag of 3 means both oceans reachable.
- Bounds: O(mn) time and O(mn) auxiliary space.
- Hook: reverse the flow, intersect the reach.
- Time O(mn). Auxiliary space O(mn).
- Flow uphill from both oceans and keep the overlap.

## 12. References

- [LeetCode 417 — Pacific Atlantic Water Flow](https://leetcode.com/problems/pacific-atlantic-water-flow/description/)
