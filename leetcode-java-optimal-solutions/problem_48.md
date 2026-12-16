# LeetCode 48 — Rotate Image

## 1. Problem Statement

Rotate an n by n matrix 90 degrees clockwise. Modify the provided matrix in place. An original value at row r and column c must finish at row c and column n−1−r. No second matrix may be allocated.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 48 |
| Difficulty | Medium |
| Primary Pattern | Arrays and Strings |
| Supporting Patterns | Matrix coordinate mapping; cycle decomposition |
| Data Structures | Square matrix |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/rotate-image/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `[[1,2],[3,4]]` | `[[3,1],[4,2]]` | The upper-left entry moves to the upper right. |
| `[[9]]` | `[[9]]` | The single center stays fixed. |

### Constraints

- The matrix has n rows of length n, where `1 <= n <= 20`.
- `-1000 <= matrix[r][c] <= 1000`.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

Applying the coordinate mapping four times returns to the original cell. Every stationary center aside, a rotation is a collection of disjoint four-cell swaps.

### 2.2 Pattern Recognition

The in-place requirement suggests following the permutation cycles induced by rotating each concentric layer.

### 2.3 Optimal Strategy

For each layer, use each top edge slot before the top-right corner as one representative. Save its original value, then rotate its left, bottom, right, and top values into their new locations.

### 2.4 Why This Approach?

The four-way transfer writes each moved cell once and holds only one displaced value in a scalar.

## 3. Interview Explanation

A clockwise rotation sends row r and column c to row c and column n minus one minus r. If I apply that four times, I get a cycle of four cells on the same layer. I can use each position on the top edge as one cycle start, stopping before the top-right corner to avoid revisiting the corner cycle. For a cycle I'll save the top value, then pull left into top, bottom into left, and right into bottom. The saved top goes into right. I repeat that for every concentric layer, leaving an odd-sized center in place. This changes the original matrix in quadratic time with constant extra space.

## 4. Step-by-Step Algorithm

1. Iterate layers from 0 through `n/2 - 1`, and set the last index to `n - 1 - layer`.
2. For each top-column index from layer up to but excluding last, compute its offset from the layer.
3. Save the top value. Write left into top, bottom into left, and right into bottom.
4. Write the saved value to the right cell to finish that cycle.

## 5. Optimal Java Solution

```java
class Solution {
    public void rotate(int[][] matrix) {
        int n = matrix.length;
        for (int layer = 0; layer < n / 2; layer++) {
            int last = n - 1 - layer;
            for (int column = layer; column < last; column++) {
                int offset = column - layer;
                int top = matrix[layer][column];
                matrix[layer][column] = matrix[last - offset][layer];
                matrix[last - offset][layer] = matrix[last][last - offset];
                matrix[last][last - offset] = matrix[column][last];
                matrix[column][last] = top;
            }
        }
    }
}
```

### Code Explanation

The four coordinates are top `(layer,col)`, right `(col,last)`, bottom `(last,last-offset)`, and left `(last-offset,layer)`. The assignments walk the cycle backward so each source is still available when read.

## 6. Detailed Dry Run

### 6.1 Input

`matrix = [[1,2,3],[4,5,6],[7,8,9]]`.

### 6.2 Initial State

Layer 0 has first index 0 and last index 2. Center 5 is fixed.

```mermaid
flowchart LR
    A["Top 1 at (0,0)"] --> B["Right 3 at (0,2)"]
    B --> C["Bottom 9 at (2,2)"]
    C --> D["Left 7 at (2,0)"]
    D --> A
```

### 6.3 Execution Trace

| Top column | Top, right, bottom, left before | Assignment values | Matrix after |
| --- | --- | --- | --- |
| 0 | 1, 3, 9, 7 | Top←7, left←9, bottom←3, right←1 | `[[7,2,1],[4,5,6],[9,8,3]]` |
| 1 | 2, 6, 8, 4 | Top←4, left←8, bottom←6, right←2 | `[[7,4,1],[8,5,2],[9,6,3]]` |

### 6.4 Final State and Output

The matrix is `[[7,4,1],[8,5,2],[9,6,3]]`, with every original row now in its corresponding clockwise column.

## 7. Correctness Reasoning

The rotation maps each of the four coordinates to the next. All positions in a layer belong to exactly one cycle represented by a top-edge slot excluding the final corner. The four updates carry original values to their required successors and do not affect other cycles. The center of an odd square maps to itself. After all layers, every coordinate has the required value.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| One cell | `[[9]]` | `[[9]]` | No layers run. |
| Even size | `[[1,2],[3,4]]` | `[[3,1],[4,2]]` | One corner cycle. |
| Odd size | `[[1,2,3],[4,5,6],[7,8,9]]` | `[[7,4,1],[8,5,2],[9,6,3]]` | Fixed center. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

The matrix is square, the transform is a permutation, and updates must reuse the matrix.

### 9.2 Problem-Solving Mental Model

Derive one coordinate's destination, then follow that map until it returns.

### 9.3 Key Insight to Remember

One saved value is enough because the positions form a cycle.

### 9.4 Common Mistakes and Pitfalls

Including the upper-right start repeats the corner cycle. Writing forward without saving a displaced source destroys data.

### 9.5 Interviewer Expectations

Derive the index mapping and prove that cycles are disjoint and cover all movable cells.

### 9.6 Pattern Transfer

In-place permutation tasks can likewise move one cycle at a time whenever a representative for each cycle is easy to identify.

### 9.7 Memory Hook

Save the top, pull around the ring, refill the right.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(n²) worst case.** Every cell except a possible center belongs to exactly one four-cell cycle and is assigned once.

### 10.2 Space Complexity

**O(1) auxiliary.** The algorithm stores layer bounds, indices and a saved top value. **O(1) additional output.** The caller's matrix contains the result.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(n²) worst case | Every cell except a possible center belongs to exactly one four-cell cycle and is assigned once. |
| Auxiliary Space | O(1) | The algorithm stores layer bounds, indices and a saved top value. |
| Output Space | O(1) additional | The caller's matrix contains the result. |

## 11. Quick Revision Notes

- Pattern and state — four-cell cycles in concentric layers.
- Invariant — earlier cycles are fully rotated and disjoint from the current one.
- Boundary — the odd center remains fixed.
- Pitfall — exclude the final top-edge corner.
- Time O(n²) worst case. Auxiliary space O(1).
- Save the top, pull around the ring, refill the right.

## 12. References

- [LeetCode 48 — Rotate Image](https://leetcode.com/problems/rotate-image/description/)
