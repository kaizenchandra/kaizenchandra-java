# LeetCode 1424 — Diagonal Traverse II

## 1. Problem Statement

Given nonempty rows of possibly different lengths, output every value in increasing order of row+column. Within one diagonal, visit larger row indices first, meaning bottom to top. Leave the input lists unchanged.

### Problem Information

| Attribute | Details |
| --- | --- |
| LeetCode Number | 1424 |
| Difficulty | Medium |
| Primary Pattern | Counting Sort |
| Supporting Patterns | Diagonal indexing, ragged traversal |
| Data Structures | Primitive diagonal endpoints and output array |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/diagonal-traverse-ii/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| [[1,2,3],[4,5,6],[7,8,9]] | [1,4,2,7,5,3,8,6,9] | Diagonal 2 contributes 7, 5, 3. |
| [[1,2,3],[4],[5,6]] | [1,4,2,5,3,6] | Missing cells are skipped. |

### Constraints

- 1 ≤ row count ≤ 100,000, every row is nonempty, and total value count is at most 100,000.
- Each value is in [1,100,000]. No rectangular layout is assumed.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

The diagonal key r+c is a small nonnegative number. Reserve one consecutive output interval for each key, then fill each interval backward while reading the input from top to bottom.

### 2.2 Pattern Recognition

The requested traversal is a stable ordering by one bounded key plus a reverse-row tie break. Counting positions by key avoids comparison sorting or ragged padding.

### 2.3 Optimal Strategy

Find the output length and number of diagonal slots from row lengths. Count cells per diagonal and prefix-sum those counts to produce exclusive output ends. Visit rows forward and write each value immediately before its current diagonal end, decrementing that end.

### 2.4 Why This Approach?

Each diagonal gains an exact output segment. Filling it backward produces the required bottom-to-top order even when rows have holes outside their lengths.

## 3. Interview Explanation

I would use row plus column as the diagonal key. The result visits those keys in increasing order, and within a key it visits the largest row first. I count how many values belong to every diagonal, then prefix-sum those counts to give each diagonal a contiguous output interval. I can then read rows in their normal top-to-bottom order. For every value, I decrement the exclusive end of its diagonal interval and place the value there. Later rows are therefore written earlier within that same interval. This works for ragged rows because I only visit existing cells. Since every row is nonempty, the largest possible diagonal index is less than the total number of values. The full algorithm takes linear time.

## 4. Step-by-Step Algorithm

1. Walk row lengths to compute total values and the largest exclusive diagonal count.
2. Count occurrences of r+c for all existing coordinates.
3. Convert those counts into cumulative exclusive endpoints.
4. Walk existing entries in row-major order and store each value at the decremented endpoint for its diagonal.
5. Return the filled output.

## 5. Optimal Java Solution

```java
import java.util.List;

class Solution {
    public int[] findDiagonalOrder(List<List<Integer>> nums) {
        int total = 0;
        int diagonals = 0;
        int row = 0;
        for (List<Integer> values : nums) {
            total += values.size();
            diagonals = Math.max(diagonals, row++ + values.size());
        }
        int[] end = new int[diagonals];
        row = 0;
        for (List<Integer> values : nums) {
            for (int col = 0; col < values.size(); col++) {
                end[row + col]++;
            }
            row++;
        }
        for (int diagonal = 1; diagonal < diagonals; diagonal++) {
            end[diagonal] += end[diagonal - 1];
        }

        int[] result = new int[total];
        row = 0;
        for (List<Integer> values : nums) {
            int col = 0;
            for (int value : values) {
                result[--end[row + col++]] = value;
            }
            row++;
        }
        return result;
    }
}
```

### Code Explanation

The first pass uses row sizes only. The final pass uses enhanced iteration over the lists, so it does not require constant-time indexing into a linked list.

## 6. Detailed Dry Run

### 6.1 Input

nums=[[1,2,3],[4],[5,6]].

### 6.2 Initial State

Diagonal counts are [1,2,2,1], giving exclusive ends [1,3,5,6].

### 6.3 Execution Trace

| Value at (row,col) | Diagonal | Output index written |
| --- | --- | --- |
| 1 at (0,0) | 0 | 0 |
| 2 at (0,1) | 1 | 2 |
| 3 at (0,2) | 2 | 4 |
| 4 at (1,0) | 1 | 1 |
| 5 at (2,0) | 2 | 3 |
| 6 at (2,1) | 3 | 5 |

### 6.4 Final State and Output

Return [1,4,2,5,3,6].

## 7. Correctness Reasoning

Prefix sums allocate disjoint adjacent intervals in ascending diagonal order, with exactly one output slot per cell of each diagonal. When rows are read in increasing order, the cells with a fixed key appear in increasing row order because each row has at most one cell of that key. Writing those values from the interval's end to its beginning reverses their row order. Hence the final array meets both order requirements and includes every value exactly once. For any cell (r,c), the r previous nonempty rows and its first c+1 row entries give at least r+c+1 total entries, bounding the key range by N.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| One cell | [[1]] | [1] | One diagonal. |
| One long row | [[1,2,3]] | [1,2,3] | One element per diagonal. |
| One short column | [[1],[2],[3]] | [1,2,3] | Same across rows. |
| Ragged overlap | [[1,2,3],[4],[5,6]] | [1,4,2,5,3,6] | Reverse row order inside shared diagonal keys. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Look for row+column grouping and explicit tie order within a ragged grid.

### 9.2 Problem-Solving Mental Model

Separate ordering by diagonal key from ordering within each diagonal and encode the latter through write direction.

### 9.3 Key Insight to Remember

Top-to-bottom input scanning plus backward writes gives bottom-to-top diagonal output.

### 9.4 Common Mistakes and Pitfalls

Compute diagonal limits from each real row length, avoid rectangular padding, and do not fill group intervals in forward order.

### 9.5 Interviewer Expectations

Justify the key bound and show why every diagonal is internally reversed.

### 9.6 Pattern Transfer

Bounded-key grouping with contiguous output slots can also organize traversal by row-column, level, or other small integer coordinates.

### 9.7 Memory Hook

Count diagonal slots, then fill each group backward.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**Θ(N).** Visit all N values a constant number of times. The number D of possible diagonal keys is at most N because rows are nonempty.

### 10.2 Space Complexity

**O(D) auxiliary.** One array holds cumulative end positions per diagonal. **Θ(N) output.** Return exactly the N input values in the requested order.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
| --- | --- | --- |
| Time Complexity | Θ(N) | Visit all N values a constant number of times. The number D of possible diagonal keys is at most N because rows are nonempty. |
| Auxiliary Space | O(D) | One array holds cumulative end positions per diagonal. |
| Output Space | Θ(N) | Return exactly the N input values in the requested order. |

## 11. Quick Revision Notes

- Pattern: count diagonal keys r+c.
- Prefix sums give each group's exclusive end.
- Decrement on write to reverse row ties.
- Θ(N) time, O(D) auxiliary space.
- Count diagonal slots, then fill each group backward.

## 12. References

- [LeetCode 1424 — Diagonal Traverse II](https://leetcode.com/problems/diagonal-traverse-ii/description/)
