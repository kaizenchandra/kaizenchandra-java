# LeetCode 120 — Triangle

## 1. Problem Statement

Start at the top of a number triangle and choose a path down to its last row. From column j in any row, the next step can use column j or j+1 of the next row. Return the minimum sum of all entries on a valid path, including both ends. The implementation leaves the triangle unchanged.

### Problem Information

| Attribute | Details |
| --- | --- |
| LeetCode Number | 120 |
| Difficulty | Medium |
| Primary Pattern | Dynamic Programming |
| Supporting Patterns | Bottom-up evaluation, rolling array |
| Data Structures | Primitive cost array and list iterators |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/triangle/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| [[2],[3,4],[6,5,7],[4,1,8,3]] | 11 | Choose 2,3,5,1. |
| [[-10]] | −10 | The only path is the top entry itself. |

### Constraints

- 1 ≤ triangle.length ≤ 200. The first row has length one and each next row is exactly one entry longer.
- Each value is between −10,000 and 10,000. Any path sum has magnitude at most 2,000,000.
- The official follow-up asks for extra space linear in the row count.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

The best continuation from a cell depends only on the best continuations from its two children. Starting at the bottom makes both costs known when needed.

### 2.2 Pattern Recognition

The path moves only down, branches to adjacent children, and shares subpaths. This gives a layered acyclic DP with a two-entry dependency.

### 2.3 Optimal Strategy

Start with a zero row beneath the triangle. Traverse physical rows from bottom to top. Within a row, move left to right and replace best[j] by the value at column j plus the smaller of best[j] and best[j+1]. Return best[0] after the top row.

### 2.4 Why This Approach?

The single array avoids copying the triangle. Left-to-right overwrite preserves both lower states until each transition reads them.

## 3. Interview Explanation

I would define a state as the cheapest path from a given cell down to any cell in the last row. The final row has no further steps, so those states start as the values themselves. For any cell above that, I add its value to the smaller of the two reachable child costs. This works even when values are negative because every path has a fixed sequence of downward choices and never revisits a row. I process rows bottom-up and keep one array. Within each row I write it left to right, so the two child entries are still from the row below when I read them. The answer is the state for the top cell. The algorithm visits each entry once and needs only one row of extra space.

## 4. Step-by-Step Algorithm

1. Create a zeroed cost array one longer than the triangle's number of rows.
2. Obtain an outer list iterator at the end and visit rows in reverse.
3. For each row, enumerate columns from the left and compute the current value plus the minimum of the two child costs.
4. Replace each current slot with its newly calculated cost.
5. Return the first array entry after processing the top row.

## 5. Optimal Java Solution

```java
import java.util.List;
import java.util.ListIterator;

class Solution {
    public int minimumTotal(List<List<Integer>> triangle) {
        int[] best = new int[triangle.size() + 1];
        ListIterator<List<Integer>> rows = triangle.listIterator(triangle.size());
        while (rows.hasPrevious()) {
            int column = 0;
            for (int value : rows.previous()) {
                best[column] = value + Math.min(best[column], best[column + 1]);
                column++;
            }
        }
        return best[0];
    }
}
```

### Code Explanation

A zero sentinel row makes the bottom transitions identical to all other rows. List iterators and enhanced iteration avoid repeated index access on potentially sequential lists.

## 6. Detailed Dry Run

### 6.1 Input

triangle = [[2],[3,4],[6,5,7],[4,1,8,3]].

### 6.2 Initial State

best = [0,0,0,0,0]. Process the bottom row first.

```mermaid
flowchart TD
    A["Cell (row, col)"] --> B["(row + 1, col)"]
    A --> C["(row + 1, col + 1)"]
```

### 6.3 Execution Trace

| Row | Child states used from previous row | Newly written prefix |
| --- | --- | --- |
| [4,1,8,3] | [0,0,0,0,0] | [4,1,8,3] |
| [6,5,7] | [4,1,8,3] | [7,6,10] |
| [3,4] | [7,6,10] | [9,10] |
| [2] | [9,10] | [11] |

### 6.4 Final State and Output

Return 11. The path 2→3→5→1 realizes the cost at the top.

## 7. Correctness Reasoning

The bottom-row cost is the cell's own value. Assume the array represents correct costs in the lower row. Every path from a current cell must choose one of its two children and then a path from that child. The optimal cost is therefore its value plus the smaller child cost. During the left-to-right calculation both child indices are still unmodified, preserving the recurrence. Induction proves all rows, including the top cost returned.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Negative singleton | [[−10]] | −10 | Handles a one-cell path. |
| Opposite branches | [[1],[2,−3],[9,6,−2]] | −4 | Smallest cost goes right twice. |
| Negative continuation | [[0],[1,2],[0,0,−10]] | −8 | Best path does not choose the smaller immediate child. |
| Uniform rows | [[1],[1,1],[1,1,1]] | 3 | Any path ties. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Look for a layered grid and two fixed next positions for each cell.

### 9.2 Problem-Solving Mental Model

Define the state from a cell to the bottom, where the base case is simpler than handling both top row edges separately.

### 9.3 Key Insight to Remember

The current row can overwrite the child row from left to right.

### 9.4 Common Mistakes and Pitfalls

Use child columns j and j+1. Reversing the inner direction overwrites a child cost before it is read.

### 9.5 Interviewer Expectations

Define states, base case and final answer, and explain the safe in-place update order.

### 9.6 Pattern Transfer

Layered path problems can use rolling storage when each transition reads only the next row.

### 9.7 Memory Hook

The best child gives the cheapest continuation.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**Θ(r²).** Visit all r(r+1)/2 cells across r rows and use constant work per transition.

### 10.2 Space Complexity

**O(r) auxiliary.** Reuse one array of length r+1 for the row beneath the current row. **O(1) output.** Return the minimum sum.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
| --- | --- | --- |
| Time Complexity | Θ(r²) | Visit all r(r+1)/2 cells across r rows and use constant work per transition. |
| Auxiliary Space | O(r) | Reuse one array of length r+1 for the row beneath the current row. |
| Output Space | O(1) | Return the minimum sum. |

## 11. Quick Revision Notes

- Pattern: bottom-up path DP.
- Transition is value plus the smaller of the two child costs.
- Scan rows in reverse and columns forward.
- Θ(r²) time, O(r) auxiliary space.
- The best child gives the cheapest continuation.

## 12. References

- [LeetCode 120 — Triangle](https://leetcode.com/problems/triangle/description/)
