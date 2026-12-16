# LeetCode 695 — Max Area of Island

## 1. Problem Statement

An island consists of land cells of value 1 connected horizontally or vertically in a binary grid. Return the maximum island area measured in cells, or zero if there is no land. This traversal changes discovered land to zero in place.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 695 |
| Difficulty | Medium |
| Primary Pattern | Depth-First Search |
| Supporting Patterns | Component counting, in-place marking |
| Data Structures | Primitive stack, input grid |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/max-area-of-island/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `[[1,1,0],[0,1,0],[1,0,1]]` | `3` | The three-cell island exceeds the two singleton islands. |
| `[[0,0]]` | `0` | No land. |

### Constraints

- The grid is rectangular, dimensions are 1 through 50, and each cell is 0 or 1.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

A flood traversal from unseen land counts exactly one connected component. Clearing land when it is pushed ensures every cell contributes once.

### 2.2 Pattern Recognition

The task asks for the size of a four-connected component. Grid edges are implicit, so no adjacency lists are needed.

### 2.3 Optimal Strategy

Scan the grid. On each 1 start a DFS, mark its cells by changing them to zero, count every pop, and update the maximum when the stack empties.

### 2.4 Why This Approach?

A reusable primitive stack avoids repeated component allocations. In-place marking reuses the grid as the visited representation.

## 3. Interview Explanation

I would treat each land cell as a vertex with edges to its side neighbors. I scan the whole grid, and every time I see an unvisited land cell I start a depth-first flood. I mark it by changing it to zero as soon as it is pushed, then do the same for every unvisited land neighbor I discover. Marking on discovery prevents multiple neighbors from pushing the same cell. Each pop adds one to this island's area. When the stack is empty I have seen the entire component and can compare its area with the largest so far. The scan will skip cleared cells, so no island is counted twice. This uses O(mn) time and O(mn) stack capacity in the worst case.

## 4. Step-by-Step Algorithm

1. Allocate the stack and initialize the maximum area to zero.
2. For each remaining land cell set it to zero and push it to start a component.
3. Pop cells, increment area, and mark and push all in-bounds side neighbors still equal to one.
4. Update the maximum when the current component ends. Return it after scanning.

## 5. Optimal Java Solution

```java
class Solution {
    public int maxAreaOfIsland(int[][] grid) {
        int rows = grid.length;
        int columns = grid[0].length;
        int[] stack = new int[rows * columns];
        int[] direction = {-1,0,1,0,-1};
        int best = 0;
        for (int row = 0; row < rows; row++) {
            for (int col = 0; col < columns; col++) {
                if (grid[row][col] == 0) {
                    continue;
                }
                int size = 0;
                int area = 0;
                grid[row][col] = 0;
                stack[size++] = row * columns + col;
                while (size > 0) {
                    int cell = stack[--size];
                    int currentRow = cell / columns;
                    int currentCol = cell % columns;
                    area++;
                    for (int d = 0; d < 4; d++) {
                        int r = currentRow + direction[d];
                        int c = currentCol + direction[d+1];
                        if (r >= 0 && r < rows && c >= 0 && c < columns && grid[r][c] == 1) {
                            grid[r][c] = 0;
                            stack[size++] = r * columns + c;
                        }
                    }
                }
                best = Math.max(best, area);
            }
        }
        return best;
    }
}
```

### Code Explanation

The stack stores row-major indices. The stack size resets per island, while cleared cells persist and can no longer be pushed.

## 6. Detailed Dry Run

### 6.1 Input

`[[1,1,0],[0,1,0],[1,0,1]]`.

### 6.2 Initial State

Best is zero. The scan starts at (0,0).

```mermaid
flowchart LR
    A["Seed (0,0)"] --> B["Discover (0,1)"]
    B --> C["Discover (1,1)"]
    C --> D["Area 3, compare against singleton islands"]
```

### 6.3 Execution Trace

| Component seed | Popped sequence | Newly pushed from each pop | Final area | Best |
| --- | --- | --- | --- | --- |
| (0,0) | (0,0),(0,1),(1,1) | (0,1); (1,1); none | 3 | 3 |
| (2,0) | (2,0) | None | 1 | 3 |
| (2,2) | (2,2) | None | 1 | 3 |

### 6.4 Final State and Output

Return 3.

## 7. Correctness Reasoning

A discovered cell is initially the seed or a land neighbor of a connected discovered cell, so it belongs to the current component. For every originally connected cell, every edge along a path from the seed is considered, so the traversal reaches it unless it was already discovered. Each mark prevents duplicate counting. The outer scan seeds every component once and the maximum therefore covers all islands.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| All water | `[[0]]` | `0` | No component. |
| Diagonal land | `[[1,0],[0,1]]` | `1` | Diagonal contact does not connect. |
| All land | `[[1,1],[1,1]]` | `4` | Entire grid is one component. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Largest connected component on an undirected side-adjacent grid.

### 9.2 Problem-Solving Mental Model

Choose a cell marking rule and count how many cells one traversal reaches.

### 9.3 Key Insight to Remember

One component contributes its size, and discovery marking guarantees unique counting.

### 9.4 Common Mistakes and Pitfalls

Reset area between components. Mark before pushing and use only four directions.

### 9.5 Interviewer Expectations

Explain the mutation, traversal depth bounds, and why each component is seeded once.

### 9.6 Pattern Transfer

Number of Islands (200) counts components using the same flood traversal.

### 9.7 Memory Hook

Clear the component as you count its cells.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(mn).** Scan all cells in an m × n grid. Each land cell is pushed once and checks four neighbors.

### 10.2 Space Complexity

**O(mn) auxiliary.** A reused integer stack has capacity for all cells. **O(1) output.** Return the largest component size.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(mn) | Scan all cells in an m × n grid. Each land cell is pushed once and checks four neighbors. |
| Auxiliary Space | O(mn) | A reused integer stack has capacity for all cells. |
| Output Space | O(1) | Return the largest component size. |

## 11. Quick Revision Notes

- Pattern: iterative DFS flood.
- Mark on discovery; count on pop.
- Track maximum across components.
- Bounds: O(mn) time and O(mn) stack space.
- Hook: flood, count, compare.
- Time O(mn). Auxiliary space O(mn).
- Clear the component as you count its cells.

## 12. References

- [LeetCode 695 — Max Area of Island](https://leetcode.com/problems/max-area-of-island/description/)
