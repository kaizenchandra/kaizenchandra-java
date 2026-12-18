# LeetCode 240 — Search a 2D Matrix II

## 1. Problem Statement

Search for target in an m × n matrix whose rows are sorted ascending left to right and columns ascending top to bottom. Return whether the value exists. Do not alter the matrix.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 240 |
| Difficulty | Medium |
| Primary Pattern | Two Pointers |
| Supporting Patterns | Staircase search, matrix ordering |
| Data Structures | Row and column indices |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/search-a-2d-matrix-ii/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `matrix=[[1,4,7],[2,5,9],[3,6,12]], target=6` | `true` | The target is at (2,1). |
| `matrix=[[1,4],[2,5]], target=3` | `false` | No cell equals three. |

### Constraints

- `m == matrix.length`, `n == matrix[i].length`, and `1 ≤ m,n ≤ 300`.
- Values and target lie in `[−10⁹,10⁹]`. Rows and columns are sorted ascending.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

At the top right of the live rectangle, items to the left are no larger and items below are no smaller. This makes either direction a safe elimination.

### 2.2 Pattern Recognition

Independent row and column order do not imply global row-major order. Find a corner where the two relevant directions increase and decrease.

### 2.3 Optimal Strategy

Start in the upper-right corner. Move left when the current value exceeds target and down when it is smaller. Return true at equality and false when all rows or columns have been eliminated.

### 2.4 Why This Approach?

Every step eliminates a whole active row or column and requires one comparison. No auxiliary storage is needed.

## 3. Interview Explanation

I would start at the top-right corner. That position has a helpful combination of orders: the values to its left are smaller or equal, and the values below are greater or equal. If I see a number larger than target, every remaining entry below it in that column is also too large, so I move left. If the number is smaller, every remaining entry to its left in that row is too small, so I move down. Equality stops the search. I can describe the invariant as a live rectangle that still contains any possible occurrence, with the current cell at its top right. I remove one row or column at a time, so the runtime is O(m+n), with only two indices for auxiliary storage.

## 4. Step-by-Step Algorithm

1. Set row to zero and column to the last column.
2. While row and column are in bounds, read the cell and return true if it matches.
3. If the cell exceeds target, decrement column; otherwise increment row.
4. Return false upon leaving the matrix.

## 5. Optimal Java Solution

```java
class Solution {
    public boolean searchMatrix(int[][] matrix, int target) {
        int row = 0;
        int column = matrix[0].length - 1;
        while (row < matrix.length && column >= 0) {
            int current = matrix[row][column];
            if (current == target) {
                return true;
            }
            if (current > target) {
                column--;
            } else {
                row++;
            }
        }
        return false;
    }
}
```

### Code Explanation

The live region has rows from the current row onward and columns from zero through the current column. Comparing directly avoids subtraction and supports negative values.

## 6. Detailed Dry Run

### 6.1 Input

`matrix=[[1,4,7],[2,5,9],[3,6,12]], target=6`.

### 6.2 Initial State

The active corner is (0,2) and the active rectangle is the full matrix.

### 6.3 Execution Trace

| Position | Value | Comparison | Next action |
| --- | --- | --- | --- |
| (0,2) | 7 | Greater | Discard column 2 |
| (0,1) | 4 | Smaller | Discard row 0 |
| (1,1) | 5 | Smaller | Discard row 1 |
| (2,1) | 6 | Equal | Return true |

### 6.4 Final State and Output

Return true because (2,1) equals the target.

## 7. Correctness Reasoning

Initially all cells are eligible. If the active corner is too large, its column below it is no smaller, so that active column has no target. If it is too small, the active row to its left is no larger and cannot include target. This preserves the invariant that no possible occurrence has been eliminated. A found equality is exact, and emptying the rectangle proves absence.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Singleton target | `[[-5]], -5` | `true` | Equality at initial corner. |
| Missing between values | `[[1,4],[2,5]], 3` | `false` | Both directions can be needed. |
| Single row | `[[1,2,4]], 1` | `true` | Left moves alone work. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Rows and columns are independently monotonic. An appropriate corner supports opposite directions.

### 9.2 Problem-Solving Mental Model

Identify exactly which active row or column is ruled out by each comparison.

### 9.3 Key Insight to Remember

A top-right pivot can exclude one active line while retaining a smaller sorted rectangle.

### 9.4 Common Mistakes and Pitfalls

Do not treat rows as nonoverlapping numeric ranges. Start in a corner that has one increasing and one decreasing direction.

### 9.5 Interviewer Expectations

Prove the elimination invariant and avoid multiplying row and column lengths in the time bound.

### 9.6 Pattern Transfer

Kth Smallest Element in a Sorted Matrix (378) uses a staircase to count values relative to a threshold.

### 9.7 Memory Hook

Too large goes left, too small goes down.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(m+n).** In an m × n matrix, each comparison eliminates a row or column and moves one address. Highly rectangular cases admit different tradeoffs; this bound uses one uniform staircase.

### 10.2 Space Complexity

**O(1) auxiliary.** Maintain two grid coordinates. **O(1) output.** Return a boolean.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(m+n) | In an m × n matrix, each comparison eliminates a row or column and moves one address. Highly rectangular cases admit different tradeoffs; this bound uses one uniform staircase. |
| Auxiliary Space | O(1) | Maintain two grid coordinates. |
| Output Space | O(1) | Return a boolean. |

## 11. Quick Revision Notes

- Pattern: staircase search.
- Live region starts at the current row and ends at the current column.
- One comparison drops a complete active line.
- Bounds: O(m+n) time, O(1) space.
- Hook: left for large and down for small.
- Time O(m+n). Auxiliary space O(1).
- Too large goes left, too small goes down.

## 12. References

- [LeetCode 240 — Search a 2D Matrix II](https://leetcode.com/problems/search-a-2d-matrix-ii/description/)
