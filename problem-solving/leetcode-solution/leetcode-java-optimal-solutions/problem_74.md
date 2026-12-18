# LeetCode 74 — Search a 2D Matrix

## 1. Problem Statement

Search for a target in an m by n integer matrix. Rows are in nondecreasing order, and each row after the first begins with a value strictly larger than the last value of the preceding row. Return whether the target occurs. The required time is logarithmic in the total number of cells, and the matrix is unchanged.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 74 |
| Difficulty | Medium |
| Primary Pattern | Binary Search |
| Supporting Patterns | Virtual flattened indexing |
| Data Structures | Rectangular integer matrix |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/search-a-2d-matrix/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `[[1,3,5],[7,9,11]], target=9` | true | The value is in the second row. |
| `[[1,3,5],[7,9,11]], target=6` | false | It falls between two row ranges. |

### Constraints

- `1 <= m,n <= 100`. Every row has n entries.
- Matrix values and target lie in `[-10^4,10^4]`.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

Row-major order is one globally sorted array by the row boundary guarantee. An explicit flattening is unnecessary because division and remainder recover the coordinates.

### 2.2 Pattern Recognition

The two sorting statements jointly give global monotonicity. A virtual index enables ordinary binary search across rows.

### 2.3 Optimal Strategy

Search virtual positions 0 through m·n−1. Translate index i into row i/n and column i%n before comparing its value.

### 2.4 Why This Approach?

This does a single search without copying any cells. The mapping remains valid across row transitions, and the problem bounds ensure the index product fits int.

## 3. Interview Explanation

Although the input is a matrix, its row-major sequence is sorted. Each row is sorted, and the first value in each next row is bigger than the previous row’s last value. I’ll binary search that virtual one-dimensional sequence without building it. To inspect a virtual midpoint, I divide by the number of columns to get the row and take the remainder to get the column. Then I compare the cell to the target and discard the impossible half. If I see equality I return true, and if the search interval becomes empty I return false. That gives logarithmic time in the total cells and constant extra space.

## 4. Step-by-Step Algorithm

1. Store the column count and initialize inclusive low and high bounds over all virtual positions.
2. While low is at most high, compute the midpoint and read the translated matrix cell.
3. Return true on equality. When the value is too small, advance low past midpoint; otherwise reduce high below it.
4. Return false when the candidate range is empty.

## 5. Optimal Java Solution

```java
class Solution {
    public boolean searchMatrix(int[][] matrix, int target) {
        int columns = matrix[0].length;
        int low = 0;
        int high = matrix.length * columns - 1;
        while (low <= high) {
            int mid = low + (high - low) / 2;
            int value = matrix[mid / columns][mid % columns];
            if (value == target) {
                return true;
            }
            if (value < target) {
                low = mid + 1;
            } else {
                high = mid - 1;
            }
        }
        return false;
    }
}
```

### Code Explanation

The flattened index uses the column count for both division and remainder. Endpoint updates exclude an already disproven midpoint.

## 6. Detailed Dry Run

### 6.1 Input

`matrix=[[1,3,5],[7,9,11]], target=9`.

### 6.2 Initial State

Columns=3 and virtual range [0,5].

### 6.3 Execution Trace

| Range | Midpoint | Coordinate and value | Decision |
| --- | --- | --- | --- |
| [0,5] | 2 | (0,2), 5 | Set low to 3. |
| [3,5] | 4 | (1,1), 9 | Return true. |

### 6.4 Final State and Output

The target is present at row 1 and column 1.

## 7. Correctness Reasoning

The virtual sequence is sorted because each row is sorted and its successor starts above its last element. Every virtual index maps bijectively to its row-major cell. Initially the candidate range covers the whole sequence. Comparing a midpoint safely excludes all positions on the inappropriate side, preserving any target occurrence. Each update shrinks the range, so equality returns a true occurrence and exhaustion proves absence.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Single cell hit | `[[4]],4` | true | Minimal range. |
| Between rows | `[[1,3,5],[7,9,11]],6` | false | No candidate at the gap. |
| One column | `[[2],[4],[8]],8` | true | Remainder is always zero. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

The rows do not merely sort individually; their value ranges are ordered without interleaving.

### 9.2 Problem-Solving Mental Model

Ask whether an index mapping can provide the sorted sequence without physically allocating it.

### 9.3 Key Insight to Remember

The number of columns is the stride between row-major indices.

### 9.4 Common Mistakes and Pitfalls

Dividing by the row count breaks rectangular matrices. Assuming only row sortedness gives a false binary-search premise.

### 9.5 Interviewer Expectations

Show the cross-row order property and derive the coordinate calculation.

### 9.6 Pattern Transfer

LeetCode 35 — Search Insert Position is ordinary one-dimensional binary search on the same kind of monotone ordering.

### 9.7 Memory Hook

Binary search the flattened view without flattening.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(log(mn+1)) worst case.** Halve the search range over m·n virtual positions on each unsuccessful comparison.

### 10.2 Space Complexity

**O(1) auxiliary.** Store dimensions and scalar bounds. **O(1) output.** Return a boolean.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(log(mn+1)) worst case | Halve the search range over m·n virtual positions on each unsuccessful comparison. |
| Auxiliary Space | O(1) | Store dimensions and scalar bounds. |
| Output Space | O(1) | Return a boolean. |

## 11. Quick Revision Notes

- Pattern and state — virtual row-major binary search.
- Invariant — a present target remains in the inclusive range.
- Boundary — a one-column matrix is supported.
- Pitfall — use columns to compute both coordinates.
- Time O(log(mn+1)) worst case. Auxiliary space O(1).
- Binary search the flattened view without flattening.

## 12. References

- [LeetCode 74 — Search a 2D Matrix](https://leetcode.com/problems/search-a-2d-matrix/description/)
