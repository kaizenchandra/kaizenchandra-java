# LeetCode 1277 — Count Square Submatrices with All Ones

## 1. Problem Statement

Given a rectangular binary matrix, count the contiguous square submatrices that consist entirely of ones. Count distinct positions and side lengths separately. The implementation overwrites the matrix with dynamic programming states.

### Problem Information

| Attribute | Details |
| --- | --- |
| LeetCode Number | 1277 |
| Difficulty | Medium |
| Primary Pattern | Dynamic Programming |
| Supporting Patterns | In-place grid DP, corner recurrence |
| Data Structures | Input matrix as state table |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/count-square-submatrices-with-all-ones/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| [[1,1],[1,1]] | 5 | Four unit squares and one 2-by-2 square. |
| [[1,0,1],[1,1,0],[1,1,0]] | 7 | Six unit squares and one square of side two. |

### Constraints

- 1 ≤ m,n ≤ 300 and every matrix entry is 0 or 1.
- Even a fully filled 300-by-300 matrix has 9,045,050 squares, which fits int.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

For each bottom-right corner, if the largest all-one square ending there has side d, the smaller sides 1 through d also occur at that corner. Add d to count every square once.

### 2.2 Pattern Recognition

Square submatrices have fixed bottom-right corners and grow with contiguous neighboring squares. A three-neighbor recurrence gives the largest side for each corner, and the count is the sum of those sides.

### 2.3 Optimal Strategy

Visit cells row by row. A zero keeps state zero, and a one on the border keeps state one. For an interior one, overwrite it with one plus the minimum of states above, to the left, and diagonally above-left. Add each written state to the running total.

### 2.4 Why This Approach?

The local state simultaneously determines all valid sides at a corner. In-place updates retain predecessor states without allocating a second matrix.

## 3. Interview Explanation

I would count squares by their bottom-right cell. At each cell, I track the largest side length of an all-one square ending there. If that side is d, then every side from one through d also ends at the same cell, so the state contributes d squares. A zero gives zero. A one at the top or left edge gives one. For an interior one, I take one plus the minimum of the sides ending above, left, and diagonally above-left. Those three squares are necessary for a larger square and together cover it except for the current cell. I process cells row by row and reuse the matrix for those states. The algorithm visits every cell once with constant extra workspace.

## 4. Step-by-Step Algorithm

1. Initialize the total to zero and visit cells in row-major order.
2. Leave an original zero or border value unchanged.
3. For an interior one, store one plus the minimum of the three preceding square-size states.
4. Add the resulting state to the total for that cell.
5. Return the accumulated count.

## 5. Optimal Java Solution

```java
class Solution {
    public int countSquares(int[][] matrix) {
        int count = 0;
        for (int row = 0; row < matrix.length; row++) {
            for (int col = 0; col < matrix[row].length; col++) {
                if (matrix[row][col] == 1 && row > 0 && col > 0) {
                    matrix[row][col] += Math.min(matrix[row - 1][col - 1],
                            Math.min(matrix[row - 1][col], matrix[row][col - 1]));
                }
                count += matrix[row][col];
            }
        }
        return count;
    }
}
```

### Code Explanation

A cell is still its original bit immediately before its visit. At that time its upper, left, and diagonal neighbors already hold their finalized states.

## 6. Detailed Dry Run

### 6.1 Input

matrix = [[1,0,1],[1,1,0],[1,1,0]].

### 6.2 Initial State

The total is zero and the input cells still hold bits.

```mermaid
flowchart TD
    U["Upper corner state"] --> M["Minimum"]
    L["Left corner state"] --> M
    D["Diagonal corner state"] --> M
    M --> C["At a one cell: add one and count all certified sizes"]
```

### 6.3 Execution Trace

| Row | Original row | Final square-length states | Count added | Running total |
| --- | --- | --- | --- | --- |
| 0 | [1,0,1] | [1,0,1] | 2 | 2 |
| 1 | [1,1,0] | [1,1,0] | 2 | 4 |
| 2 | [1,1,0] | [1,2,0] | 3 | 7 |

### 6.4 Final State and Output

Return 7. The state 2 at row 2, column 1 counts one 1-by-1 and one 2-by-2 square.

## 7. Correctness Reasoning

For an interior one, a square of side d+1 requires length-d squares at the three predecessor corners. Conversely those three predecessor squares and the current one cell cover the whole (d+1)-square. This proves the recurrence, with zeros and border cells as base cases. Row-major evaluation computes each state after all dependencies. Any square is uniquely determined by bottom-right position and side length, and a state d certifies all d positive side lengths up to d, so the sum equals the desired count.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Zero grid | [[0]] | 0 | No square. |
| Single row | [[1,1,1]] | 3 | Only unit squares. |
| All ones | [[1,1],[1,1]] | 5 | Adds both possible sizes at the final cell. |
| Interrupted square | [[1,0,1],[1,1,0],[1,1,0]] | 7 | A zero restricts the three-neighbor state. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Look for counting filled squares of all sizes and an unambiguous corner assignment.

### 9.2 Problem-Solving Mental Model

Find the maximum square at each corner, then ask which smaller shapes it includes.

### 9.3 Key Insight to Remember

A state of d represents exactly d squares with that corner.

### 9.4 Common Mistakes and Pitfalls

Add the side length rather than its area, and preserve the diagonal dependency.

### 9.5 Interviewer Expectations

Show why the recurrence is necessary and sufficient and state that the chosen space optimization mutates the matrix.

### 9.6 Pattern Transfer

The same per-corner state finds a maximum square side when the objective changes from sum to maximum.

### 9.7 Memory Hook

Count every size through the largest square at each corner.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**Θ(mn).** Evaluate the square-size state once for every cell of the m-by-n matrix.

### 10.2 Space Complexity

**O(1) auxiliary.** The matrix stores previous states in place, with only counters and indices added. **O(1) output.** Return the total number of squares.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
| --- | --- | --- |
| Time Complexity | Θ(mn) | Evaluate the square-size state once for every cell of the m-by-n matrix. |
| Auxiliary Space | O(1) | The matrix stores previous states in place, with only counters and indices added. |
| Output Space | O(1) | Return the total number of squares. |

## 11. Quick Revision Notes

- Pattern: row-major in-place corner DP.
- Interior one uses min of upper, left and diagonal plus one.
- Sum states to count sizes and positions exactly once.
- Θ(mn) time, O(1) auxiliary space.
- Count every size through the largest square at each corner.

## 12. References

- [LeetCode 1277 — Count Square Submatrices with All Ones](https://leetcode.com/problems/count-square-submatrices-with-all-ones/description/)
