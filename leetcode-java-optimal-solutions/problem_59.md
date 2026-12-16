# LeetCode 59 — Spiral Matrix II

## 1. Problem Statement

Construct an n × n matrix filled with consecutive integers 1 through n² in clockwise spiral order, beginning at the upper-left corner and first moving right.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 59 |
| Difficulty | Medium |
| Primary Pattern | Arrays and Strings |
| Supporting Patterns | Spiral traversal, shrinking boundaries |
| Data Structures | Output matrix |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/spiral-matrix-ii/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `n=3` | `[[1,2,3],[8,9,4],[7,6,5]]` | Fill the outer ring, then the center. |
| `n=1` | `[[1]]` | Only one position. |

### Constraints

- `1 ≤ n ≤ 20`.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

The remaining cells after completing a ring form a smaller rectangle. Its four boundaries determine where the next directional pass stops.

### 2.2 Pattern Recognition

A spiral traverses top, right, bottom, and left edges repeatedly, so shrinking bounds can replace visited flags.

### 2.3 Optimal Strategy

Fill the top row and advance top, fill the right column and retreat right, then conditionally fill the remaining bottom row and left column. Repeat while bounds are nonempty.

### 2.4 Why This Approach?

Moving one boundary immediately after each side prevents overwriting corners and ensures each position is written exactly once.

## 3. Interview Explanation

I would keep the boundaries of the part of the matrix that is still empty. For each clockwise round I fill the top row from left to right, then move that top boundary down. I fill the right column from the new top to the bottom and move the right boundary left. If a row remains, I fill the bottom from right to left, and if a column remains, I fill the left side from bottom to top. I adjust the corresponding boundary after each side. Those checks matter at the center because there might be no separate bottom edge or left column. The running number increments on every write. This visits exactly n squared cells and uses constant extra state beyond the required matrix.

## 4. Step-by-Step Algorithm

1. Set bounds to the full matrix and the next value to one.
2. Write across the top then narrow the top; write down the right then narrow the right.
3. If a bottom row remains, write it backward then narrow the bottom.
4. If a left column remains, write upward then narrow the left.
5. Repeat until the rectangle is empty and return the matrix.

## 5. Optimal Java Solution

```java
class Solution {
    public int[][] generateMatrix(int n) {
        int[][] result = new int[n][n];
        int top = 0, bottom = n - 1;
        int left = 0, right = n - 1;
        int value = 1;
        while (top <= bottom && left <= right) {
            for (int col = left; col <= right; col++) {
                result[top][col] = value++;
            }
            top++;
            for (int row = top; row <= bottom; row++) {
                result[row][right] = value++;
            }
            right--;
            if (top <= bottom) {
                for (int col = right; col >= left; col--) {
                    result[bottom][col] = value++;
                }
                bottom--;
            }
            if (left <= right) {
                for (int row = bottom; row >= top; row--) {
                    result[row][left] = value++;
                }
                left++;
            }
        }
        return result;
    }
}
```

### Code Explanation

Each directional range uses the most recently updated perpendicular boundaries, so corners are never revisited. An empty directional range naturally executes zero writes.

## 6. Detailed Dry Run

### 6.1 Input

`n=3`.

### 6.2 Initial State

Top and left are zero, bottom and right are two. The next value is one.

### 6.3 Execution Trace

| Pass | Cells written | Values |
| --- | --- | --- |
| Top | (0,0),(0,1),(0,2) | 1,2,3 |
| Right | (1,2),(2,2) | 4,5 |
| Bottom | (2,1),(2,0) | 6,7 |
| Left | (1,0) | 8 |
| Center | (1,1) | 9 |

### 6.4 Final State and Output

Return `[[1,2,3],[8,9,4],[7,6,5]]`.

## 7. Correctness Reasoning

At each round the unfilled cells are exactly the rectangle bounded by the four cursors. The next directional pass fills the appropriate edge in clockwise order and removes it from that rectangle. Progressive shrinking preserves the invariant and prevents duplicate corner writes. The loop terminates with an empty rectangle and assigns every integer in increasing spiral order.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Singleton | `1` | `[[1]]` | No extra passes. |
| Even size | `2` | `[[1,2],[4,3]]` | No center cell. |
| Odd size | `3` | Dry-run matrix | Center assigned once. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Regular repeated directional sweeps can maintain boundaries instead of recording visited cells.

### 9.2 Problem-Solving Mental Model

Shrink the region as each edge is finished and inspect the degenerate final layer.

### 9.3 Key Insight to Remember

Changing a boundary immediately after its pass avoids corner duplication.

### 9.4 Common Mistakes and Pitfalls

Guard bottom and left after shrinking top and right. Start by moving right.

### 9.5 Interviewer Expectations

Demonstrate the center for odd n and why every write stays inside the unfilled region.

### 9.6 Pattern Transfer

Spiral Matrix (54) reads a matrix using the same boundary schedule.

### 9.7 Memory Hook

Sweep four sides and shrink after each one.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(n²).** Write all n² positions once, meeting the output writing lower bound.

### 10.2 Space Complexity

**O(1) auxiliary.** Keep four bounds and the next integer. **O(n²) output.** Return an n×n matrix.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(n²) | Write all n² positions once, meeting the output writing lower bound. |
| Auxiliary Space | O(1) | Keep four bounds and the next integer. |
| Output Space | O(n²) | Return an n×n matrix. |

## 11. Quick Revision Notes

- Pattern is clockwise boundary simulation.
- Use the newest boundaries for each directional pass.
- Time O(n²). Auxiliary space O(1).
- Sweep four sides and shrink after each one.

## 12. References

- [LeetCode 59 — Spiral Matrix II](https://leetcode.com/problems/spiral-matrix-ii/description/)
