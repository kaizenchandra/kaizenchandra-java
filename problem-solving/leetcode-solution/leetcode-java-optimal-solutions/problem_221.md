# LeetCode 221 — Maximal Square

## 1. Problem Statement

Given an m-by-n rectangular matrix of characters '0' and '1', find the largest contiguous, axis-aligned square whose cells all contain '1'. Return its area, or zero if no such cell exists. The implementation leaves the matrix unchanged.

### Problem Information

| Attribute | Details |
| --- | --- |
| LeetCode Number | 221 |
| Difficulty | Medium |
| Primary Pattern | Dynamic Programming |
| Supporting Patterns | Rolling array, logical transposition |
| Data Structures | Primitive integer array |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/maximal-square/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| ["101","111","111"] | 4 | The bottom two rows contain a square of side two. |
| ["00","00"] | 0 | No cell can be part of a positive-area square. |

### Constraints

- 1 ≤ m,n ≤ 300. Every entry is the character '0' or '1'.
- The grid dimensions favor one constant-work transition per cell. The area is at most 90,000 and fits int.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

A square ending at a one cell can grow only as far as its upper, left, and upper-left neighbors allow. The smallest of their largest square sides bounds the new side. Together the three smaller squares cover all positions except the new corner.

### 2.2 Pattern Recognition

A contiguous shape on a grid needs information about nearby completed shapes. Assign each square to its bottom-right corner and store its largest valid side locally, so older rows can be discarded.

### 2.3 Optimal Strategy

Use the shorter dimension as logical columns. For each cell, read the still-unmodified upper value, the already-updated left value, and the saved diagonal. Compute one plus their minimum at a one, or zero at a zero. Save the original upper value as the diagonal for the next cell, and track the largest side.

### 2.4 Why This Approach?

A shared state for neighboring squares avoids repeatedly scanning the same cells. Logical transposition keeps the rolling row short and preserves the rectangular input. In the worst case a single changed cell can affect the answer on an all-ones square matrix, giving a matching cell-inspection lower bound for square grids.

## 3. Interview Explanation

I would define the state at a cell as the side of the largest all-one square that ends there at its bottom-right corner. A zero gives state zero. For a one, I look at the square sizes above, to the left, and diagonally above-left. Any larger square needs all three smaller squares, and those three squares together cover it except for the current one cell. That makes the transition one plus their minimum. I only need the previous row and the left neighbor, so I overwrite one array and keep the old diagonal in a variable. I can treat the matrix as logically transposed to make the array as short as possible. I track the maximum side and square it at the end. Time is proportional to the number of cells.

## 4. Step-by-Step Algorithm

1. Choose the shorter matrix dimension as logical columns and allocate a zeroed array with a leading sentinel.
2. For each logical row, reset the saved diagonal to zero.
3. For each logical column, save its old state and read the corresponding matrix cell.
4. Write zero for a zero cell or one plus the minimum of upper, left, and diagonal for a one cell.
5. Update the maximum side and move the saved old upper value into the diagonal variable.
6. Return the maximum side multiplied by itself.

## 5. Optimal Java Solution

```java
class Solution {
    public int maximalSquare(char[][] matrix) {
        boolean transposed = matrix.length < matrix[0].length;
        int rows = transposed ? matrix[0].length : matrix.length;
        int columns = transposed ? matrix.length : matrix[0].length;
        int[] dp = new int[columns + 1];
        int largest = 0;

        for (int row = 0; row < rows; row++) {
            int diagonal = 0;
            for (int col = 1; col <= columns; col++) {
                int upper = dp[col];
                char cell = transposed ? matrix[col - 1][row] : matrix[row][col - 1];
                dp[col] = cell == '1' ? 1 + Math.min(diagonal, Math.min(upper, dp[col - 1])) : 0;
                largest = Math.max(largest, dp[col]);
                diagonal = upper;
            }
        }
        return largest * largest;
    }
}
```

### Code Explanation

The dp array uses column indices starting at one to avoid a branch on the left boundary. Before updating dp[col], it is the upper neighbor. The variable diagonal always holds the previous row's entry from one column earlier.

## 6. Detailed Dry Run

### 6.1 Input

The rows are ["101","111","111"].

### 6.2 Initial State

Logical dimensions are 3 by 3. The state array is [0,0,0,0], including a zero sentinel, and the maximum side is zero.

```mermaid
flowchart TD
    U["Upper side"] --> M["Minimum of three sides"]
    L["Left side"] --> M
    D["Upper-left side"] --> M
    M --> C["One cell: current side = minimum + 1"]
```

### 6.3 Execution Trace

| Logical row | Cells visited | Upper-left state before each cell | Updated states excluding sentinel | Maximum side |
| --- | --- | --- | --- | --- |
| 0 | 1,0,1 | 0,0,0 | [1,0,1] | 1 |
| 1 | 1,1,1 | 0,1,0 | [1,1,1] | 1 |
| 2 | 1,1,1 | 0,1,1 | [1,2,2] | 2 |

### 6.4 Final State and Output

The maximum side is 2, yielding area 4. The lower-right 2-by-2 block is all ones.

## 7. Correctness Reasoning

Let side(r,c) be the largest side at the current corner, with states outside the top and left boundaries defined as zero. A zero cell has state zero. If a square of side t+1 ends at a one cell, it contains squares of side t ending at each of the three predecessor cells. Conversely, if those three states are at least t, their t-sided squares plus the current cell cover a (t+1)-sided square. This proves the recurrence. Induction in row order shows each state is correct. The rolling array and saved diagonal provide precisely those predecessor states. Every possible square ends at some cell, so the maximum computed side gives the requested area.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Single zero | ["0"] | 0 | No positive-area candidate. |
| Short width | ["1","1","1"] | 1 | Largest side is bounded by width. |
| Logical transpose | ["111","111"] | 4 | More columns than rows. |
| Interrupted diagonal | ["011","111","111"] | 4 | A zero blocks side three even with one-valued lower rows. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Look for the largest contiguous all-valid square and a per-corner state with a three-neighbor recurrence.

### 9.2 Problem-Solving Mental Model

Ask which smaller squares a candidate requires, then check whether their union also guarantees the candidate. That establishes both bounds of the transition.

### 9.3 Key Insight to Remember

The upper-left neighbor is needed to guarantee the far corner of the extended square.

### 9.4 Common Mistakes and Pitfalls

Save the old upper state before overwriting it. Reset the diagonal each row, reset state on zero, and return area instead of side length.

### 9.5 Interviewer Expectations

Define the exact endpoint of the state and explain why the three squares are necessary and jointly sufficient. Account for the shorter rolling dimension.

### 9.6 Pattern Transfer

Local square-size states can also count all-one squares, because a state of size d represents one square per side length from 1 to d. Different shapes may need a different neighborhood or height representation.

### 9.7 Memory Hook

Three neighbors certify the next square.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**Θ(mn).** Examine every cell of the m-by-n matrix and calculate its state in constant time.

### 10.2 Space Complexity

**O(min(m,n)) auxiliary.** The rolling array follows the shorter dimension, with one sentinel entry. **O(1) output.** Return the maximum area as an integer.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
| --- | --- | --- |
| Time Complexity | Θ(mn) | Examine every cell of the m-by-n matrix and calculate its state in constant time. |
| Auxiliary Space | O(min(m,n)) | The rolling array follows the shorter dimension, with one sentinel entry. |
| Output Space | O(1) | Return the maximum area as an integer. |

## 11. Quick Revision Notes

- Pattern: local square DP with one rolling row.
- At a one cell, side is one plus the minimum of three neighbors.
- Save the upper state as the next diagonal before overwriting it.
- Θ(mn) time, O(min(m,n)) auxiliary space.
- Three neighbors certify the next square.

## 12. References

- [LeetCode 221 — Maximal Square](https://leetcode.com/problems/maximal-square/description/)
