# LeetCode 73 — Set Matrix Zeroes

## 1. Problem Statement

If an original matrix entry is zero, set every entry in its row and column to zero. Apply the operation in place. Entries introduced as zeros during the operation do not create additional zero rows or columns.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 73 |
| Difficulty | Medium |
| Primary Pattern | Arrays and Strings |
| Supporting Patterns | In-place row and column marking |
| Data Structures | Matrix and two boolean flags |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/set-matrix-zeroes/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `[[1,1,1],[1,0,1],[1,1,1]]` | `[[1,0,1],[0,0,0],[1,0,1]]` | The original zero marks the middle row and column. |
| `[[0,1],[2,3]]` | `[[0,0],[0,3]]` | The upper-left position affects both boundary axes. |

### Constraints

- The matrix has m rows of n entries, with `1 <= m,n <= 200`.
- Values are signed 32-bit integers. The follow-up asks for constant auxiliary storage.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

The first column and row can each store a marker per corresponding interior row or column. Their own original zero states must be measured before reusing those cells.

### 2.2 Pattern Recognition

The final state depends on original positions of zeros, and the in-place requirement allows reusing matrix metadata cells if their original roles are accounted for.

### 2.3 Optimal Strategy

Record whether the first row and first column initially contain zeros. Mark interior source zeros on the corresponding first-column and first-row entries, then zero the interior as directed by these markers. Apply boundary flags last.

### 2.4 Why This Approach?

The algorithm avoids a separate row vector and column vector. Separating marking from zeroing prevents newly written zeros from cascading.

## 3. Interview Explanation

I need to know which rows and columns had at least one original zero. To keep it in place, I'll use each row's first entry as a row marker and each column's first entry as a column marker. Before I do that, I record whether the first row and first column themselves originally contain a zero, because they are about to double as storage. Then I visit only interior cells, marking the appropriate row and column whenever I see a zero. On the next pass I use those markers to clear the interior. Finally I clear the first row and column if their original flags were set. The work is linear in the number of cells, and I need only two extra booleans.

## 4. Step-by-Step Algorithm

1. Scan the first row and first column separately to save whether each contains an original zero.
2. For every zero at an interior coordinate, mark its row's first entry and its column's first entry with zero.
3. Scan interior coordinates again and set a cell to zero if either corresponding marker equals zero.
4. Use the saved flags to zero the first row and first column when required.

## 5. Optimal Java Solution

```java
class Solution {
    public void setZeroes(int[][] matrix) {
        int rows = matrix.length;
        int columns = matrix[0].length;
        boolean clearFirstRow = false;
        boolean clearFirstColumn = false;
        for (int column = 0; column < columns; column++) {
            clearFirstRow |= matrix[0][column] == 0;
        }
        for (int row = 0; row < rows; row++) {
            clearFirstColumn |= matrix[row][0] == 0;
        }

        for (int row = 1; row < rows; row++) {
            for (int column = 1; column < columns; column++) {
                if (matrix[row][column] == 0) {
                    matrix[row][0] = 0;
                    matrix[0][column] = 0;
                }
            }
        }
        for (int row = 1; row < rows; row++) {
            for (int column = 1; column < columns; column++) {
                if (matrix[row][0] == 0 || matrix[0][column] == 0) {
                    matrix[row][column] = 0;
                }
            }
        }

        if (clearFirstRow) {
            for (int column = 0; column < columns; column++) {
                matrix[0][column] = 0;
            }
        }
        if (clearFirstColumn) {
            for (int row = 0; row < rows; row++) {
                matrix[row][0] = 0;
            }
        }
    }
}
```

### Code Explanation

Original zeros already on either boundary naturally mark their corresponding interior columns or rows. Two separate flags distinguish the zero requirements of the boundary row and column despite their shared corner.

## 6. Detailed Dry Run

### 6.1 Input

`matrix = [[1,0,3],[4,5,6],[7,8,0]]`.

### 6.2 Initial State

First row originally contains zero; first column does not.

### 6.3 Execution Trace

| Phase | Action | Matrix state |
| --- | --- | --- |
| Mark | Interior zero at (2,2) sets markers (2,0) and (0,2). | `[[1,0,0],[4,5,6],[0,8,0]]` |
| Apply interior | Clear (1,1), (1,2), (2,1), (2,2). | `[[1,0,0],[4,0,0],[0,0,0]]` |
| Apply flags | Clear first row; leave first column's other entries as marked. | `[[0,0,0],[4,0,0],[0,0,0]]` |

### 6.4 Final State and Output

Only entry (1,0) remains nonzero. Row 0, row 2, column 1, and column 2 were marked by original zeros.

## 7. Correctness Reasoning

After the first flag scans, the boundary axes' original zero requirements are saved. During the marker pass, unseen interior cells are untouched. A row marker becomes zero exactly when an original zero appears in that row, either already in its boundary position or found in the interior. Column markers have the symmetric property. Applying those markers changes an interior cell precisely when its original row or column contains a zero. The boundary cells that act as markers already reflect their individual row or column requirements, and the saved flags handle their additional boundary-axis requirements. Thus the final matrix implements exactly the original-zero rule.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| First row only | `[[1,0],[3,4]]` | `[[0,0],[3,0]]` | The first column need not be cleared. |
| First column only | `[[1,2],[0,4]]` | `[[0,2],[0,0]]` | The first row need not be cleared. |
| One row | `[[1,0,3]]` | `[[0,0,0]]` | The flag controls all output. |
| No zeros | `[[1,2],[3,4]]` | Unchanged | Avoid spurious markers. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Original data informs both a row-level and a column-level decision, and the matrix must supply its own marker space.

### 9.2 Problem-Solving Mental Model

Reserve the first row and column but save the information that reusing them would otherwise destroy.

### 9.3 Key Insight to Remember

Flags describe the boundary axes themselves; markers describe their perpendicular axes.

### 9.4 Common Mistakes and Pitfalls

Zeroing a row immediately while still discovering source zeros causes cascading. Clearing the markers before the interior pass erases the distinctions they encode.

### 9.5 Interviewer Expectations

Trace zeros in both boundary axes and account for the shared corner.

### 9.6 Pattern Transfer

An in-place matrix transform can use reserved boundary cells as metadata when their own final values have been preserved elsewhere.

### 9.7 Memory Hook

Save the edges, mark the interior, then clear by the marks.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**Θ(mn) worst case.** Read the m by n grid to derive markers and visit each interior position to apply them, plus its boundary row and column.

### 10.2 Space Complexity

**O(1) auxiliary.** Reuse the first row and column and retain two scalar flags. **O(1) additional output.** Output replaces the entries of the original matrix.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | Θ(mn) worst case | Read the m by n grid to derive markers and visit each interior position to apply them, plus its boundary row and column. |
| Auxiliary Space | O(1) | Reuse the first row and column and retain two scalar flags. |
| Output Space | O(1) additional | Output replaces the entries of the original matrix. |

## 11. Quick Revision Notes

- Pattern and state — first row and column markers with two saved flags.
- Invariant — interior discovery reads only original entries.
- Boundary — the first row and first column each have independent requirements.
- Pitfall — apply boundary clearing after using the markers.
- Time Θ(mn) worst case. Auxiliary space O(1).
- Save the edges, mark the interior, then clear by the marks.

## 12. References

- [LeetCode 73 — Set Matrix Zeroes](https://leetcode.com/problems/set-matrix-zeroes/description/)
