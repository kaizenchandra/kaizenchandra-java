# LeetCode 54 — Spiral Matrix

## 1. Problem Statement

Return every element of a rectangular matrix once in clockwise spiral order. Start at the upper-left cell, moving right first, then down, left, and up as appropriate. Repeat the process on the interior. The matrix is not changed.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 54 |
| Difficulty | Medium |
| Primary Pattern | Arrays and Strings |
| Supporting Patterns | Matrix traversal; boundary shrinking |
| Data Structures | Matrix, four boundary indices, and output list |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/spiral-matrix/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `[[1,2,3],[4,5,6],[7,8,9]]` | `[1,2,3,6,9,8,7,4,5]` | Traverse the perimeter before the center. |
| `[[1],[2],[3]]` | `[1,2,3]` | A single column is read top down. |

### Constraints

- The matrix has m rows of n columns, with `1 <= m,n <= 10`.
- Entries are integers between −100 and 100. The algorithm treats each position as distinct even if values repeat.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

After removing the outer row or column in the current direction, all remaining cells still form a rectangle. Moving that side inward prevents re-reading corners.

### 2.2 Pattern Recognition

Clockwise spiral means repeatedly consuming perimeter segments. Boundaries summarize visited state because the untouched region stays rectangular.

### 2.3 Optimal Strategy

Traverse and shrink the top and right sides, then safely traverse and shrink the bottom and left if their dimension still has unvisited cells.

### 2.4 Why This Approach?

Boundaries replace an extra visited matrix. Preallocating the result at m times n avoids growth while retaining a single append per cell.

## 3. Interview Explanation

I'll maintain the top, bottom, left, and right sides of the unvisited rectangle. I visit its top edge left to right and move the top boundary down. Then I take the right edge top to bottom and move the right boundary left. Before taking the bottom or left edge, I check that the corresponding bounds haven't crossed. Those checks matter when the remaining rectangle is just a row or a column. I continue around the layers until the rectangle is empty. The boundaries always describe cells I haven't output yet, so every cell is appended once. That gives time proportional to the matrix area and constant scratch space aside from the result.

## 4. Step-by-Step Algorithm

1. Set the boundaries to the outermost indices and allocate the result list for all entries.
2. While both dimensions are nonempty, append the top edge from left to right and increment top.
3. Append the right edge from the new top to bottom and decrement right.
4. If a row remains, append the bottom edge from right to left and decrement bottom.
5. If a column remains, append the left edge from bottom to top and increment left. Continue from the remaining rectangle.

## 5. Optimal Java Solution

```java
import java.util.ArrayList;
import java.util.List;

class Solution {
    public List<Integer> spiralOrder(int[][] matrix) {
        int top = 0;
        int bottom = matrix.length - 1;
        int left = 0;
        int right = matrix[0].length - 1;
        List<Integer> result = new ArrayList<>(matrix.length * matrix[0].length);

        while (top <= bottom && left <= right) {
            for (int column = left; column <= right; column++) {
                result.add(matrix[top][column]);
            }
            top++;
            for (int row = top; row <= bottom; row++) {
                result.add(matrix[row][right]);
            }
            right--;

            if (top <= bottom) {
                for (int column = right; column >= left; column--) {
                    result.add(matrix[bottom][column]);
                }
                bottom--;
            }
            if (left <= right) {
                for (int row = bottom; row >= top; row--) {
                    result.add(matrix[row][left]);
                }
                left++;
            }
        }
        return result;
    }
}
```

### Code Explanation

Each side shifts immediately after its traversal, so the next side starts beyond shared corners. When one bound pair is empty, a guarded traversal or its loop condition adds nothing.

## 6. Detailed Dry Run

### 6.1 Input

`matrix = [[1,2,3,4],[5,6,7,8],[9,10,11,12]]`.

### 6.2 Initial State

Top 0, bottom 2, left 0, right 3.

### 6.3 Execution Trace

| Side | Appended values | Bounds after (top,bottom,left,right) |
| --- | --- | --- |
| Top | 1,2,3,4 | 1,2,0,3 |
| Right | 8,12 | 1,2,0,2 |
| Bottom | 11,10,9 | 1,1,0,2 |
| Left | 5 | 1,1,1,2 |
| Top | 6,7 | 2,1,1,2 |
| Right, bottom and left attempts | None | The row range is empty and the outer loop ends. |

### 6.4 Final State and Output

Return `[1,2,3,4,8,12,11,10,9,5,6,7]` in clockwise order.

## 7. Correctness Reasoning

At the start of a layer, unvisited cells are exactly the rectangle bounded by the four indices. Each directional loop consumes its designated side in clockwise order and moves the corresponding boundary immediately, preserving that description. Crossed bounds indicate no positions remain in the affected dimension. The guarded and bounded loops then avoid duplicate reads. Every nonempty iteration consumes at least its top edge, so termination occurs after visiting each position once.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Single cell | `[[0]]` | `[0]` | All later edges are empty. |
| One row | `[[1,2,3]]` | `[1,2,3]` | Avoid replaying the top as bottom. |
| One column | `[[1],[2],[3]]` | `[1,2,3]` | Avoid replaying the right as left. |
| Rectangle | `[[1,2,3],[4,5,6]]` | `[1,2,3,6,5,4]` | No inner layer. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Perimeter traversal with a shrinking unvisited rectangle calls for four moving bounds.

### 9.2 Problem-Solving Mental Model

After each side, explicitly remove it from the active rectangle before traversing another.

### 9.3 Key Insight to Remember

The remaining cells always form a rectangle, even after removing only one side.

### 9.4 Common Mistakes and Pitfalls

Missing bottom and left guards can revisit cells in one-dimensional layers. Updating bounds after all four sides double-counts shared corners.

### 9.5 Interviewer Expectations

Trace thin matrices and explain where each guard prevents duplication.

### 9.6 Pattern Transfer

LeetCode 48 — Rotate Image also divides a square into perimeter layers, although each layer uses cycles rather than directional collection.

### 9.7 Memory Hook

Read a side, shrink it, and turn clockwise.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**Θ(mn) worst case.** Each of the m times n entries is appended once.

### 10.2 Space Complexity

**O(1) auxiliary.** Four remaining boundaries and loop variables suffice beyond output. **Θ(mn) output.** One result list entry per grid cell.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | Θ(mn) worst case | Each of the m times n entries is appended once. |
| Auxiliary Space | O(1) | Four remaining boundaries and loop variables suffice beyond output. |
| Output Space | Θ(mn) | One result list entry per grid cell. |

## 11. Quick Revision Notes

- Pattern and state — four inclusive unvisited bounds.
- Invariant — only the current rectangle remains unvisited.
- Boundary — an inner layer can degenerate to one row or column.
- Pitfall — consume shared corners only once.
- Time Θ(mn) worst case. Auxiliary space O(1).
- Read a side, shrink it, and turn clockwise.

## 12. References

- [LeetCode 54 — Spiral Matrix](https://leetcode.com/problems/spiral-matrix/description/)
