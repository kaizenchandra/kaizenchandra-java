# LeetCode 1254 — Number of Closed Islands

## 1. Problem Statement

Land cells in the rectangular grid are zero and water cells are one. An island is a maximal component connected by horizontal and vertical steps through land. Count islands completely surrounded by water, equivalently those that do not touch any outer border. The implementation changes visited land from zero to one.

### Problem Information

| Attribute | Details |
| --- | --- |
| LeetCode Number | 1254 |
| Difficulty | Medium |
| Primary Pattern | Breadth-First Search |
| Supporting Patterns | Connected components, border detection |
| Data Structures | Primitive queue and grid visitation marks |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/number-of-closed-islands/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| [[0,1,1,1,1],[0,1,0,0,1],[1,1,1,1,1]] | 1 | The left component touches a border, and the center component is closed. |
| [[0]] | 0 | The single land cell is on the boundary. |

### Constraints

- 1 ≤ m,n ≤ 100. Entries are 0 or 1.
- Only four directional neighbors connect land. Diagonal contact does not join islands.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

Every newly discovered zero belongs to exactly one island. Its island is closed if and only if no cell reached during the complete flood lies on the border.

### 2.2 Pattern Recognition

The problem counts connected grid components with a component-wide property. Flood-fill each component and aggregate whether any member touches an edge.

### 2.3 Optimal Strategy

Scan all grid coordinates. When a zero starts a component, mark it and BFS through all connected zeros, marking them when queued. Keep a flag that becomes false on any border cell. Count the component when the flood finishes and the flag is still true.

### 2.4 Why This Approach?

A single component flood collects both connectivity and closure evidence. In-place visitation avoids a separate visited matrix.

## 3. Interview Explanation

I would scan the grid and start a flood fill whenever I find a zero that has not been visited. That flood reaches exactly one island through its horizontal and vertical land neighbors. During the traversal I keep a flag indicating whether the island is closed so far. If any cell lies on the top, bottom, left, or right boundary, I clear the flag. I still finish that flood so none of its remaining cells can later be counted as a separate island. I mark cells as soon as I enqueue them by converting the zero to one. After completing the component I add one only if the flag is still set. This visits each cell a constant number of times in the worst case.

## 4. Step-by-Step Algorithm

1. Allocate one primitive queue large enough for all cells.
2. Scan coordinates in row-major order. Skip locations that are water or already marked.
3. For a fresh zero, seed the queue and mark it visited.
4. Process every queued coordinate, clearing the closed flag at a border and enqueuing unmarked neighboring zeros.
5. After the component is exhausted, increment the total if the flag is true.

## 5. Optimal Java Solution

```java
class Solution {
    public int closedIsland(int[][] grid) {
        int rows = grid.length;
        int columns = grid[0].length;
        int[] queue = new int[rows * columns];
        int[] direction = {1, 0, -1, 0, 1};
        int count = 0;
        for (int row = 0; row < rows; row++) {
            for (int col = 0; col < columns; col++) {
                if (grid[row][col] == 1) {
                    continue;
                }
                int head = 0;
                int tail = 0;
                queue[tail++] = row * columns + col;
                grid[row][col] = 1;
                boolean closed = true;
                while (head < tail) {
                    int cell = queue[head++];
                    int r = cell / columns;
                    int c = cell % columns;
                    if (r == 0 || c == 0 || r == rows - 1 || c == columns - 1) {
                        closed = false;
                    }
                    for (int d = 0; d < 4; d++) {
                        int nextRow = r + direction[d];
                        int nextCol = c + direction[d + 1];
                        if (nextRow >= 0 && nextRow < rows && nextCol >= 0 && nextCol < columns
                                && grid[nextRow][nextCol] == 0) {
                            grid[nextRow][nextCol] = 1;
                            queue[tail++] = nextRow * columns + nextCol;
                        }
                    }
                }
                if (closed) {
                    count++;
                }
            }
        }
        return count;
    }
}
```

### Code Explanation

Coordinates are packed as row*columns+col. The same queue is reused by resetting its head and tail for each component. Boundary testing checks all four sides.

## 6. Detailed Dry Run

### 6.1 Input

grid = [[0,1,1,1,1],[0,1,0,0,1],[1,1,1,1,1]].

### 6.2 Initial State

Count = 0, and both zero components are unmarked.

```mermaid
flowchart LR
    A["(0,0): border"] --- B["(1,0): open component"]
    C["(1,2): interior"] --- D["(1,3): closed component"]
```

### 6.3 Execution Trace

| Component seed | Cells dequeued | Border observed? | Count after flood |
| --- | --- | --- | --- |
| (0,0) | (0,0),(1,0) | Yes | 0 |
| (1,2) | (1,2),(1,3) | No | 1 |

### 6.4 Final State and Output

Return 1. Every original zero is now marked, and only the interior component qualified.

## 7. Correctness Reasoning

Every queue insertion follows a land edge from a discovered cell, so the flood stays in the starting component. Any connected cell has a path of zeros from the seed, and by induction its predecessor discovers it. Thus the flood covers the whole component. Marking at enqueue prevents duplicates and ensures no later seed reopens it. A border land cell is exposed to the outside, while an interior land component has only water at all neighboring cells outside itself. The flag is therefore true exactly for closed components, and the count increments once per such component.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Water only | [[1]] | 0 | No component. |
| Border land | [[0]] | 0 | Border rules cover one-row grids. |
| Enclosed singleton | [[1,1,1],[1,0,1],[1,1,1]] | 1 | One closed cell. |
| Open and closed | [[0,1,1,1,1],[0,1,0,0,1],[1,1,1,1,1]] | 1 | Visit both fully. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Look for separate four-directional land components and a condition depending on any border member.

### 9.2 Problem-Solving Mental Model

Flood once per component and combine a boolean property across all visited nodes.

### 9.3 Key Insight to Remember

Even an already known open island must be fully marked.

### 9.4 Common Mistakes and Pitfalls

Remember that zero is land, distinguish diagonals from edges, and never abandon a flood after finding a border.

### 9.5 Interviewer Expectations

Show component coverage, the closed-border equivalence, and input mutation.

### 9.6 Pattern Transfer

Component-level flags can detect other properties such as contact with special cells or membership within a larger region.

### 9.7 Memory Hook

Flood every island and count only those that never touch the border.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**Θ(mn).** Scan all cells and visit each land cell and its four neighbor positions at most once.

### 10.2 Space Complexity

**O(mn) auxiliary.** A primitive queue can hold one component as large as the grid. **O(1) output.** Return the number of closed components.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
| --- | --- | --- |
| Time Complexity | Θ(mn) | Scan all cells and visit each land cell and its four neighbor positions at most once. |
| Auxiliary Space | O(mn) | A primitive queue can hold one component as large as the grid. |
| Output Space | O(1) | Return the number of closed components. |

## 11. Quick Revision Notes

- Pattern: BFS component aggregation.
- Visit each zero once using in-place marks.
- Test the border flag after the complete flood.
- Θ(mn) time, O(mn) auxiliary space.
- Flood every island and count only those that never touch the border.

## 12. References

- [LeetCode 1254 — Number of Closed Islands](https://leetcode.com/problems/number-of-closed-islands/description/)
