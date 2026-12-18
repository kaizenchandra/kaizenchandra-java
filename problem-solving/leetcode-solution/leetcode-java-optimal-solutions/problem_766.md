# LeetCode 766 — Toeplitz Matrix

## 1. Problem Statement

Return true if each diagonal of a rectangular integer matrix running from upper left to lower right is constant. The diagonals can have different values from one another. The check reads the input without modifying it.

### Problem Information

| Attribute | Details |
| --- | --- |
| LeetCode Number | 766 |
| Difficulty | Easy |
| Primary Pattern | Arrays and Strings |
| Supporting Patterns | Matrix traversal, adjacency invariant |
| Data Structures | Input matrix |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/toeplitz-matrix/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| [[1,2,3],[4,1,2],[5,4,1]] | true | The main diagonal is all ones, and adjacent diagonals are also constant. |
| [[1,2],[2,2]] | false | The main diagonal contains both 1 and 2. |

### Constraints

- 1 ≤ m,n ≤ 20 and 0 ≤ matrix[i][j] ≤ 99.
- A row or column of length one creates only singleton diagonals on that axis. The official follow-ups also ask about disk storage and reading partial rows.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

Elements along a diagonal form a chain. If every cell with a predecessor agrees with that predecessor, equality propagates throughout the chain.

### 2.2 Pattern Recognition

A global constancy condition is specified along a fixed direction. The coordinates change together, so verify the condition at neighboring positions instead of assigning explicit diagonal IDs.

### 2.3 Optimal Strategy

Traverse all cells with positive row and column indices. Compare each value with the cell one row above and one column left. Return false at the first mismatch and true after the loop completes.

### 2.4 Why This Approach?

The one comparison per eligible cell requires constant workspace. It is also a direct test of the necessary and sufficient local property.

## 3. Interview Explanation

I would translate the diagonal property into an equality between adjacent cells. Every entry that is below the first row and to the right of the first column has one predecessor on the same diagonal, at row minus one and column minus one. A mismatch there immediately proves the matrix fails. If every such pair agrees, I can follow each diagonal back to its first cell and every entry has the same value as that first cell. So I only need two loops starting at one and can return early on the first mismatch. A single row or column has no pair to compare, which makes the result true. In the worst case I visit a number of cells proportional to the matrix size and use constant extra space.

## 4. Step-by-Step Algorithm

1. Visit rows from 1 through m−1.
2. For each row, visit columns from 1 through n−1.
3. Compare the current value with the upper-left value. Return false if they differ.
4. Return true after all eligible pairs agree.

## 5. Optimal Java Solution

```java
class Solution {
    public boolean isToeplitzMatrix(int[][] matrix) {
        for (int row = 1; row < matrix.length; row++) {
            for (int col = 1; col < matrix[row].length; col++) {
                if (matrix[row][col] != matrix[row - 1][col - 1]) {
                    return false;
                }
            }
        }
        return true;
    }
}
```

### Code Explanation

Starting both indices at one makes the predecessor indices valid. The first row and first column are the starting points of diagonal chains, so no predecessor test is needed for those cells.

## 6. Detailed Dry Run

### 6.1 Input

matrix = [[1,2,3],[4,1,2],[5,4,1]].

### 6.2 Initial State

The first comparison is at row 1, column 1, using zero-based coordinates.

### 6.3 Execution Trace

| Cell | Current value | Predecessor | Predecessor value | Decision |
| --- | --- | --- | --- | --- |
| (1,1) | 1 | (0,0) | 1 | Continue |
| (1,2) | 2 | (0,1) | 2 | Continue |
| (2,1) | 4 | (1,0) | 4 | Continue |
| (2,2) | 1 | (1,1) | 1 | Continue |

### 6.4 Final State and Output

All four neighbor checks pass and the procedure returns true.

## 7. Correctness Reasoning

If any two adjacent diagonal cells differ, their diagonal is not constant, so returning false is correct. If all comparisons pass, consider an arbitrary diagonal. Its first cell is on the top or left border, and every later cell agrees with the previous cell. Induction shows that the entire diagonal shares its first value. This holds for every diagonal, including singletons, so returning true is correct.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| One cell | [[0]] | true | No comparison. |
| One column | [[1],[2],[3]] | true | All diagonal chains are singletons. |
| Final mismatch | [[1,2,3],[4,1,2],[5,4,9]] | false | A mismatch can occur at the last comparison. |
| Rectangle | [[1,2,3],[4,1,2]] | true | Handles unequal dimensions. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Look for a per-diagonal property and a consistent coordinate shift of one row and one column.

### 9.2 Problem-Solving Mental Model

Ask whether checking a local relation on consecutive members of a chain establishes the global condition. Equality is transitive, so adjacent comparisons are enough.

### 9.3 Key Insight to Remember

Each non-border cell has exactly one predecessor on its down-right diagonal.

### 9.4 Common Mistakes and Pitfalls

Compare with the upper-left cell. Starting at zero would make the predecessor invalid, and requiring a square matrix would incorrectly reject valid rectangles.

### 9.5 Interviewer Expectations

Use a transitivity argument and handle one-row and one-column grids. For a disk-backed grid, compare sequentially with a previous row buffer. If only a chunk fits, load corresponding slices of neighboring rows with their one-column offset.

### 9.6 Pattern Transfer

The same local-chain approach validates constancy or monotonicity along another fixed matrix direction with the appropriate offset.

### 9.7 Memory Hook

Each cell matches the one up and left.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(mn) worst case.** Compare each non-border cell with its upper-left neighbor, stopping on a mismatch.

### 10.2 Space Complexity

**O(1) auxiliary.** Keep row and column indices without allocating diagonal storage. **O(1) output.** Return a boolean.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
| --- | --- | --- |
| Time Complexity | O(mn) worst case | Compare each non-border cell with its upper-left neighbor, stopping on a mismatch. |
| Auxiliary Space | O(1) | Keep row and column indices without allocating diagonal storage. |
| Output Space | O(1) | Return a boolean. |

## 11. Quick Revision Notes

- Pattern: direct diagonal-adjacency check.
- The top and left borders start the diagonal chains.
- Singleton diagonals require no comparisons.
- O(mn) worst case time, O(1) auxiliary space.
- Each cell matches the one up and left.

## 12. References

- [LeetCode 766 — Toeplitz Matrix](https://leetcode.com/problems/toeplitz-matrix/description/)
