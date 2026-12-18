# LeetCode 85 — Maximal Rectangle

## 1. Problem Statement

Return the area of the largest axis-aligned rectangle containing only 1 cells in a binary character matrix. A rectangle uses contiguous rows and columns. Return zero if no cell is 1, and preserve the matrix.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 85 |
| Difficulty | Hard |
| Primary Pattern | Monotonic Stack |
| Supporting Patterns | Histogram reduction, matrix scanning |
| Data Structures | Height array, primitive stack |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/maximal-rectangle/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `["10100","10111","11111","10010"]` | `6` | The two-row, three-column block across rows 1 and 2 gives area six. |
| `["0"]` | `0` | No all-ones rectangle exists. |

### Constraints

- The matrix has m rows and n columns, each dimension 1 through 200. Each entry is `'0'` or `'1'`.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

For a fixed bottom row, each column's count of consecutive upward ones is a histogram bar. The highest rectangle over any interval of columns depends on their minimum bar.

### 2.2 Pattern Recognition

A two-dimensional rectangle can be anchored at its bottom row. The resulting one-dimensional largest-histogram problem uses nearest height blockers.

### 2.3 Optimal Strategy

Update heights for each row, resetting at zeros. Scan each histogram with an increasing index stack. Pop on a lower or equal height and compute the area between the current right boundary and the new left boundary. Flush with height zero at the end.

### 2.4 Why This Approach?

Rolling heights avoid a separate 2D table. Linear histogram processing for every row meets the linear-in-cells bound.

## 3. Interview Explanation

I would fix the bottom row of a possible rectangle. As I sweep the rows, I track how many consecutive ones end at the current row for each column. Those counts form a histogram. A rectangle over any span of columns can extend upward only to the smallest height in that span. I use an increasing stack to find the useful maximal span for each bar. When the current height is at most the stack top's height, the popped bar has reached its right boundary; the new stack top identifies the left edge. I multiply the width by the popped height and keep the maximum over all rows. Equal heights are handled by letting the newer index carry that height forward. Every cell is read and every row index is pushed and popped once, yielding O(mn) time and O(n) auxiliary space.

## 4. Step-by-Step Algorithm

1. Create the height array and a reusable index stack. Initialize the best area to zero.
2. For each matrix row, increment heights at ones and reset heights to zero at zeros.
3. Scan real columns followed by a virtual height-zero column, starting with an empty stack.
4. While the top height is at least the current height, pop it and compute its eligible width as right minus previous-smaller index minus one. Update the best area.
5. Push only real columns. Return the best area after all rows.

## 5. Optimal Java Solution

```java
class Solution {
    public int maximalRectangle(char[][] matrix) {
        int columns = matrix[0].length;
        int[] height = new int[columns];
        int[] stack = new int[columns];
        int best = 0;
        for (char[] row : matrix) {
            for (int c = 0; c < columns; c++) {
                height[c] = row[c] == '1' ? height[c] + 1 : 0;
            }
            int size = 0;
            for (int right = 0; right <= columns; right++) {
                int current = right == columns ? 0 : height[right];
                while (size > 0 && height[stack[size - 1]] >= current) {
                    int bar = stack[--size];
                    int left = size == 0 ? -1 : stack[size - 1];
                    best = Math.max(best, height[bar] * (right - left - 1));
                }
                if (right < columns) {
                    stack[size++] = right;
                }
            }
        }
        return best;
    }
}
```

### Code Explanation

`height[column]` depends only on the preceding row's value for that column. Strictly increasing active heights follow from popping on greater-or-equal. The virtual zero flush evaluates every remaining positive height.

## 6. Detailed Dry Run

### 6.1 Input

`matrix=["101","111","110"]`.

### 6.2 Initial State

Heights are `[0,0,0]`, with best area zero.

```mermaid
flowchart LR
    A["Bottom row 0: [1,0,1]"] --> B["Bottom row 1: [2,1,2]"]
    B --> C["Bottom row 2: [3,2,0]"]
    C --> D["Height 2 across columns 0 and 1 gives area 4"]
```

### 6.3 Execution Trace

| Bottom row | Heights | Pop areas in processing order | Best |
| --- | --- | --- | --- |
| 0 | [1,0,1] | 1 at right 1; 1 and 0 at the virtual end | 1 |
| 1 | [2,1,2] | 2 at right 1; 2 and 3 at the virtual end | 3 |
| 2 | [3,2,0] | 3 at right 1; 4 at right 2; 0 at the virtual end | 4 |

### 6.4 Final State and Output

Return 4. Rows 1 and 2 across columns 0 and 1 form the best rectangle.

## 7. Correctness Reasoning

Every all-ones rectangle has one bottom row, and its height is at most the minimum rolling height over its columns at that row. The histogram algorithm records only feasible rectangles. For any column span, take the rightmost bar attaining its minimum. Its allowed left boundary lies before the span and its first smaller-or-equal right boundary lies after the span, so the algorithm considers a rectangle at least as large. Maximizing over all rows covers every rectangle.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Zero singleton | `["0"]` | `0` | No positive height. |
| One row | `["1101"]` | `2` | Consecutive ones become a width-only rectangle. |
| Full matrix | `["111","111"]` | `6` | Heights build through rows. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Axis-aligned all-ones rectangles can be represented by histogram heights at a chosen bottom row.

### 9.2 Problem-Solving Mental Model

Anchor the bottom and ask how far up every column can support the same common height.

### 9.3 Key Insight to Remember

A 2D rectangle becomes a 1D minimum-height span once its bottom row is fixed.

### 9.4 Common Mistakes and Pitfalls

Reset heights at zeros, reset the stack for each row, and compute width after removing the top bar.

### 9.5 Interviewer Expectations

Show that every possible bottom row is represented and prove the linear per-row stack bound.

### 9.6 Pattern Transfer

Largest Rectangle in Histogram (84) is the single-histogram subproblem.

### 9.7 Memory Hook

Each row is a histogram bottom; scan it with an increasing stack.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(mn).** Each of m rows updates n heights and processes each index with at most one push and one pop. A general exact algorithm must consider all entries in the worst case.

### 10.2 Space Complexity

**O(n) auxiliary.** Two n-element arrays hold histogram heights and stack indices. **O(1) output.** Return the largest area.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(mn) | Each of m rows updates n heights and processes each index with at most one push and one pop. A general exact algorithm must consider all entries in the worst case. |
| Auxiliary Space | O(n) | Two n-element arrays hold histogram heights and stack indices. |
| Output Space | O(1) | Return the largest area. |

## 11. Quick Revision Notes

- Pattern: rolling heights plus monotonic stack.
- Height counts consecutive upward ones.
- A zero resets the current column's height.
- Bounds: O(mn) time, O(n) auxiliary space.
- Hook: sweep the rectangle bottoms.
- Time O(mn). Auxiliary space O(n).
- Each row is a histogram bottom; scan it with an increasing stack.

## 12. References

- [LeetCode 85 — Maximal Rectangle](https://leetcode.com/problems/maximal-rectangle/description/)
