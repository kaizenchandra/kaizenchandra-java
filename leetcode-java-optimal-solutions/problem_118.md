# LeetCode 118 — Pascal's Triangle

## 1. Problem Statement

Given `numRows`, return that many rows of Pascal's triangle, starting with `[1]`. Each row begins and ends with 1. Each interior entry is the sum of the two entries immediately above it. Preserve both row order and the left-to-right order within rows.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 118 |
| Difficulty | Easy |
| Primary Pattern | Dynamic Programming |
| Supporting Patterns | Row-by-row construction |
| Data Structures | Nested result lists |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/pascals-triangle/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `numRows=3` | `[[1],[1,1],[1,2,1]]` | The interior 2 is 1+1 from the previous row. |
| `numRows=1` | `[[1]]` | Only the apex. |

### Constraints

- `1 <= numRows <= 30`. The largest returned entry is the central binomial coefficient of row index 29, which fits int.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

Each row is determined by its predecessor. The output already stores that predecessor, so it can double as the DP state.

### 2.2 Pattern Recognition

The recurrence is directly stated as a relationship between adjacent rows and the goal asks to produce every entry.

### 2.3 Optimal Strategy

Build rows in order. For row index r, fill columns 0 through r. Assign 1 at both edges and add `triangle[r−1][c−1]` and `triangle[r−1][c]` in the interior.

### 2.4 Why This Approach?

Each required cell is generated exactly once. Storing the finished rows provides all necessary predecessor values without an extra DP table.

## 3. Interview Explanation

I'll build the triangle row by row. The first row has one element, and each later row has one more element than the previous one. The two edges of a row are always one. For any interior column, I can read the two contributing values directly from the previous row that's already in my result. Then I add them and append the new value. So there is no separate table to maintain. After finishing a row I append it and use it for the next one. The running time and output space are quadratic in the row count, because the problem asks me to produce every entry. Beyond the returned rows, I only retain indexes and references.

## 4. Step-by-Step Algorithm

1. Allocate the outer list for the requested number of rows.
2. For each zero-based row index r, create an output row of capacity r+1.
3. For every column from zero through r, append 1 at either end, or the sum of columns c−1 and c in the previous row.
4. Append the finished row to the result and return all rows.

## 5. Optimal Java Solution

```java
import java.util.ArrayList;
import java.util.List;

class Solution {
    public List<List<Integer>> generate(int numRows) {
        List<List<Integer>> triangle = new ArrayList<>(numRows);
        for (int row = 0; row < numRows; row++) {
            List<Integer> values = new ArrayList<>(row + 1);
            for (int column = 0; column <= row; column++) {
                if (column == 0 || column == row) {
                    values.add(1);
                } else {
                    List<Integer> previous = triangle.get(row - 1);
                    values.add(previous.get(column - 1) + previous.get(column));
                }
            }
            triangle.add(values);
        }
        return triangle;
    }
}
```

### Code Explanation

There is no previous-row access at row zero because its only column is an edge. Exact row capacities avoid resizing during construction.

## 6. Detailed Dry Run

### 6.1 Input

`numRows = 5`.

### 6.2 Initial State

The result has no rows.

### 6.3 Execution Trace

| Row index | Edge entries | Interior additions | Row emitted |
| --- | --- | --- | --- |
| 0 | 1 | None | `[1]` |
| 1 | 1,1 | None | `[1,1]` |
| 2 | 1,1 | 1+1 | `[1,2,1]` |
| 3 | 1,1 | 1+2, 2+1 | `[1,3,3,1]` |
| 4 | 1,1 | 1+3, 3+3, 3+1 | `[1,4,6,4,1]` |

### 6.4 Final State and Output

The five displayed rows form the requested prefix of the triangle.

## 7. Correctness Reasoning

The first generated row contains the required apex. Assume rows up to r−1 are correct. Row r has exactly r+1 entries, the required 1 at each edge, and every interior entry is computed from the exact two neighbors above it. So row r is correct by the recurrence. Induction gives all returned rows in order.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| One row | `1` | `[[1]]` | Both edges coincide. |
| Two rows | `2` | `[[1],[1,1]]` | No interior calculation. |
| Maximum rows | `30` | 30 rows ending with 30 entries | Largest central values fit int. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

The values depend on the immediately preceding row, and every value is required in output.

### 9.2 Problem-Solving Mental Model

Derive the two previous-row indices for column c and avoid reading a previous row at the edges.

### 9.3 Key Insight to Remember

The returned triangle is already the dynamic programming table.

### 9.4 Common Mistakes and Pitfalls

Confusing the current column with its left parent produces incorrect values. Generating r instead of r+1 entries omits the right edge.

### 9.5 Interviewer Expectations

State the indexing convention and explain the output-size lower bound.

### 9.6 Pattern Transfer

Grid path counting also adds contributions from two predecessors, but may need only the final count rather than the full table.

### 9.7 Memory Hook

Set the edges to one and add the two numbers above.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**Θ(r²) worst case.** Generate 1+2+…+r entries for r requested rows, with constant work per entry.

### 10.2 Space Complexity

**O(1) auxiliary.** Hold row and prior-row references and scalar indices beyond the lists that are returned. **Θ(r²) output.** The returned rows contain r(r+1)/2 entries.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | Θ(r²) worst case | Generate 1+2+…+r entries for r requested rows, with constant work per entry. |
| Auxiliary Space | O(1) | Hold row and prior-row references and scalar indices beyond the lists that are returned. |
| Output Space | Θ(r²) | The returned rows contain r(r+1)/2 entries. |

## 11. Quick Revision Notes

- Pattern and state — bottom-up row recurrence.
- Invariant — the stored previous row is complete and correct.
- Boundary — the apex is a single edge cell.
- Pitfall — interior parents use indices c−1 and c.
- Time Θ(r²) worst case. Auxiliary space O(1).
- Set the edges to one and add the two numbers above.

## 12. References

- [LeetCode 118 — Pascal's Triangle](https://leetcode.com/problems/pascals-triangle/description/)
