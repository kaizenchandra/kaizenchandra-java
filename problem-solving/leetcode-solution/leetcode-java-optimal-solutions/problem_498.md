# LeetCode 498 — Diagonal Traverse

## 1. Problem Statement

Return the entries of a rectangular matrix in zigzag diagonal order. Start at the upper-left cell. Among cells with equal row+column, traverse first upward-right on even diagonals and downward-left on odd diagonals. Preserve the matrix.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 498 |
| Difficulty | Medium |
| Primary Pattern | Arrays and Strings |
| Supporting Patterns | Diagonal coordinate bounds |
| Data Structures | Output array and scalar cursors |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/diagonal-traverse/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `[[1,2,3],[4,5,6],[7,8,9]]` | `[1,2,4,7,5,3,6,8,9]` | The middle diagonal runs bottom-to-top. |
| `[[1,2],[3,4]]` | `[1,2,3,4]` | Three diagonals. |

### Constraints

- Each dimension is 1 through 10,000 and the total number of cells is at most 10,000. Rows have equal length.
- Values range from −100,000 through 100,000.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

All cells on one diagonal share the same sum of coordinates. Knowing that sum and a row index uniquely determines the column.

### 2.2 Pattern Recognition

Zigzag order changes direction within diagonals, while the diagonal number itself increases monotonically.

### 2.3 Optimal Strategy

For each diagonal d, derive the first and last legal row from the row and column bounds. Visit that range downward in row number for odd d and upward in row number for even d.

### 2.4 Why This Approach?

Coordinate arithmetic avoids a separate reverse step, temporary diagonal buffer, and corner-turn state machine.

## 3. Interview Explanation

I would group the positions by the sum of their row and column indices. That sum is constant on a diagonal and increases from zero to rows plus columns minus two. Once I choose a row for diagonal d, the column must be d minus row. I derive the smallest and largest legal row by requiring both coordinates to stay in bounds. For an even diagonal I start from the largest row and move upward, and for an odd one I start from the smallest row and move downward. I append each value directly to the result. This handles rectangular and single-row inputs without special direction cases. It takes O(mn) time and constant auxiliary state beyond the output.

## 4. Step-by-Step Algorithm

1. Allocate an output array of size rows times columns.
2. For each d from zero through rows+columns−2, compute lowRow=max(0,d−columns+1) and highRow=min(rows−1,d).
3. On even d visit rows highRow down to lowRow. On odd d visit lowRow through highRow.
4. At every row append the value from column d−row. Return the filled result.

## 5. Optimal Java Solution

```java
class Solution {
    public int[] findDiagonalOrder(int[][] mat) {
        int rows = mat.length;
        int cols = mat[0].length;
        int[] result = new int[rows * cols];
        int write = 0;
        for (int diagonal = 0; diagonal < rows + cols - 1; diagonal++) {
            int low = Math.max(0, diagonal - cols + 1);
            int high = Math.min(rows - 1, diagonal);
            if ((diagonal & 1) == 0) {
                for (int row = high; row >= low; row--) {
                    result[write++] = mat[row][diagonal - row];
                }
            } else {
                for (int row = low; row <= high; row++) {
                    result[write++] = mat[row][diagonal - row];
                }
            }
        }
        return result;
    }
}
```

### Code Explanation

The interval bounds come from combining legal rows and legal columns. The parity changes traversal within one interval but does not change which cells belong to it.

## 6. Detailed Dry Run

### 6.1 Input

`mat=[[1,2,3],[4,5,6]]`.

### 6.2 Initial State

The output index is zero. Four diagonals span d=0 through 3.

### 6.3 Execution Trace

| Diagonal | Legal rows | Visited rows | Emitted values |
| --- | --- | --- | --- |
| 0 | [0,0] | 0 | 1 |
| 1 | [0,1] | 0,1 | 2,4 |
| 2 | [0,1] | 1,0 | 5,3 |
| 3 | [1,1] | 1 | 6 |

### 6.4 Final State and Output

Return `[1,2,4,5,3,6]`.

## 7. Correctness Reasoning

For d fixed, a cell lies on the diagonal exactly when column=d−row and both coordinates are valid. Those coordinate inequalities produce exactly the row bounds used by the loops. Each diagonal is emitted once in the direction required by its parity, and every matrix position belongs to exactly one diagonal. Thus the output contains all and only the desired entries in order.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Single row | `[[1,2,3]]` | `[1,2,3]` | Every diagonal has one legal row. |
| Single column | `[[1],[2],[3]]` | `[1,2,3]` | Each diagonal has one legal column. |
| Wide rectangle | Dry-run input | `[1,2,4,5,3,6]` | Both row bounds matter. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Diagonals in this orientation are equivalence classes of row+column.

### 9.2 Problem-Solving Mental Model

Solve for the legal interval of one coordinate and derive the other.

### 9.3 Key Insight to Remember

Zigzag needs only a parity choice after diagonal bounds are known.

### 9.4 Common Mistakes and Pitfalls

Use rows for the high-row bound and columns for the low-row bound.

### 9.5 Interviewer Expectations

Derive both inequalities and handle nonsquare matrices.

### 9.6 Pattern Transfer

Diagonal Traverse II (1424) uses the same grouping idea with jagged rows and different ordering.

### 9.7 Memory Hook

Fix row+column, then alternate the row direction.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(mn).** Each m×n position is emitted exactly once. Enumerating m+n−1 diagonals adds at most mn loop starts.

### 10.2 Space Complexity

**O(1) auxiliary.** Store only indices and the output cursor apart from the result. **O(mn) output.** Return all matrix entries in one array.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(mn) | Each m×n position is emitted exactly once. Enumerating m+n−1 diagonals adds at most mn loop starts. |
| Auxiliary Space | O(1) | Store only indices and the output cursor apart from the result. |
| Output Space | O(mn) | Return all matrix entries in one array. |

## 11. Quick Revision Notes

- Pattern is diagonal arithmetic with closed row bounds.
- Each cell has exactly one diagonal index.
- Time O(mn). Auxiliary space O(1).
- Fix row+column, then alternate the row direction.

## 12. References

- [LeetCode 498 — Diagonal Traverse](https://leetcode.com/problems/diagonal-traverse/description/)
