# LeetCode 378 — Kth Smallest Element in a Sorted Matrix

## 1. Problem Statement

Return the kth value of the sorted multiset of an n × n matrix whose rows and columns are each nondecreasing. Count duplicate occurrences independently and keep the input unchanged. Use strictly subquadratic auxiliary memory.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 378 |
| Difficulty | Medium |
| Primary Pattern | Binary Search on Answer |
| Supporting Patterns | Staircase counting |
| Data Structures | Scalar bounds and row/column pointers |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/kth-smallest-element-in-a-sorted-matrix/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `matrix=[[1,5,9],[10,11,13],[12,13,15]], k=8` | `13` | Both 13 occurrences count toward the rank. |
| `matrix=[[-5]], k=1` | `-5` | The only entry is the answer. |

### Constraints

- `1 ≤ n ≤ 300`; each matrix value lies in `[−10⁹,10⁹]`; `1 ≤ k ≤ n²`.
- Rows and columns are nondecreasing. LeetCode lists a theoretical O(n)-time follow-up; the bounded-domain staircase search is the interview-focused choice used here.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

The kth value is the first threshold that admits at least k entries. Sorted columns let a staircase count many entries at once.

### 2.2 Pattern Recognition

Kth selection over bounded integers gives a monotone count predicate. Both sorted dimensions let each count advance a persistent boundary instead of binary searching every row independently.

### 2.3 Optimal Strategy

Search between the top-left and bottom-right values. To count entries at most a threshold, start in the bottom-left corner. If the current value fits, count the entire column segment above it and move right. If it is too large, move upward.

### 2.4 Why This Approach?

Each boundary move discards one row position or completes one column, for linear count time in matrix side length. No extra array or heap is needed.

## 3. Interview Explanation

I would search for the smallest value with at least k matrix entries at or below it. The count is monotone in that value, and the smallest and largest matrix corners bound the answer. For a trial threshold I start at the bottom-left cell. If it is at most the threshold, all entries above it in the same column also qualify. I add that many, then move right. If the current cell is too large, I move up because the rest of that row to the right is also too large. There are at most n upward and n rightward moves. Binary search narrows the threshold until it reaches the kth value, counting duplicates naturally. This uses constant extra space and at most 31 linear staircase passes under the stated numeric bounds.

## 4. Step-by-Step Algorithm

1. Set the search bounds to the matrix's top-left and bottom-right values.
2. At each midpoint start the count at the bottom-left corner.
3. Move right and add row+1 if the current entry is at most midpoint; otherwise move up. Stop when the traversal exits the matrix.
4. Keep the midpoint as the upper bound if the count is at least k. Otherwise set the lower bound to one above it.
5. Return the remaining value when both bounds coincide.

## 5. Optimal Java Solution

```java
class Solution {
    public int kthSmallest(int[][] matrix, int k) {
        int n = matrix.length;
        int low = matrix[0][0];
        int high = matrix[n - 1][n - 1];
        while (low < high) {
            int middle = low + (high - low) / 2;
            if (countAtMost(matrix, middle) >= k) {
                high = middle;
            } else {
                low = middle + 1;
            }
        }
        return low;
    }

    private int countAtMost(int[][] matrix, int threshold) {
        int row = matrix.length - 1;
        int column = 0;
        int count = 0;
        while (row >= 0 && column < matrix.length) {
            if (matrix[row][column] <= threshold) {
                count += row + 1;
                column++;
            } else {
                row--;
            }
        }
        return count;
    }
}
```

### Code Explanation

The column count includes row zero, so its size is `row + 1`. A row removed by an upward move cannot contain a qualifying entry to its right. The maximum bound difference is two billion, so the chosen midpoint expression fits int.

## 6. Detailed Dry Run

### 6.1 Input

`matrix=[[1,5,9],[10,11,13],[12,13,15]], k=8`.

### 6.2 Initial State

The range is `[1,15]`. Every count begins at row 2, column 0.

### 6.3 Execution Trace

| Bounds | Threshold | Staircase moves (U up, R right with contribution) | Count | New bounds |
| --- | --- | --- | --- | --- |
| [1,15] | 8 | U, U, R+1, R+1, U | 2 | [9,15] |
| [9,15] | 12 | R+3, U, R+2, U, R+1 | 6 | [13,15] |
| [13,15] | 14 | R+3, R+3, U, R+2 | 8 | [13,14] |
| [13,14] | 13 | R+3, R+3, U, R+2 | 8 | [13,13] |

### 6.4 Final State and Output

Return 13. This is the lowest integer threshold whose count is at least eight.

## 7. Correctness Reasoning

For a qualifying cell, all higher cells in its column qualify and every lower cell in that column has previously been excluded by sorted rows or the preceding upward moves. A nonqualifying cell excludes all cells to its right in its row. Thus the staircase counts each qualifying occurrence exactly once. As counts are nondecreasing in the threshold, keeping the first feasible threshold in the interval yields the kth sorted value when the interval closes.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Singleton negative | `[[-5]], 1` | `-5` | Equal initial bounds. |
| All equal | `[[3,3],[3,3]], 3` | `3` | Rank counts occurrences. |
| Full value span | `[[-1000000000,0],[1,1000000000]], 4` | `1000000000` | Safe midpoint near extremes. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Rows and columns are sorted, and a rank can be represented by a monotone count over values.

### 9.2 Problem-Solving Mental Model

Ask what can be excluded when one matrix entry exceeds the threshold. Pick the corner where right and up have opposite effects.

### 9.3 Key Insight to Remember

Count with a staircase and binary search the first threshold whose count reaches k.

### 9.4 Common Mistakes and Pitfalls

Use a non-strict threshold test and preserve duplicates. Update high to midpoint when the predicate passes.

### 9.5 Interviewer Expectations

Prove both the traversal count and the lower-bound binary search invariant. Explain the distinction between the chosen bounded value search and the theoretical follow-up.

### 9.6 Pattern Transfer

K Closest Points to Origin (973) searches a numeric cutoff using a count over points instead of a sorted-matrix staircase.

### 9.7 Memory Hook

Count with a staircase, then tighten the value cutoff.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(n log(W + 1)).** For side length n and value range W=max−min+1, each threshold count moves O(n) steps and the search makes O(log(W+1)) passes. The stated domain permits at most 31 counts.

### 10.2 Space Complexity

**O(1) auxiliary.** Only threshold bounds, row and column coordinates, and a count are stored. **O(1) output.** Return one matrix value.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(n log(W + 1)) | For side length n and value range W=max−min+1, each threshold count moves O(n) steps and the search makes O(log(W+1)) passes. The stated domain permits at most 31 counts. |
| Auxiliary Space | O(1) | Only threshold bounds, row and column coordinates, and a count are stored. |
| Output Space | O(1) | Return one matrix value. |

## 11. Quick Revision Notes

- Pattern: first feasible value by binary search.
- Count at most threshold from bottom-left.
- Duplicates contribute individually.
- Bounds: O(n log(W+1)) time and O(1) space.
- Hook: staircase counts drive the cutoff.
- Time O(n log(W + 1)). Auxiliary space O(1).
- Count with a staircase, then tighten the value cutoff.

## 12. References

- [LeetCode 378 — Kth Smallest Element in a Sorted Matrix](https://leetcode.com/problems/kth-smallest-element-in-a-sorted-matrix/description/)
