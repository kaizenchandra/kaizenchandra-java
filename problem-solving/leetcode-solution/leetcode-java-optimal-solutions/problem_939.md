# LeetCode 939 — Minimum Area Rectangle

## 1. Problem Statement

Given distinct planar integer points, find the minimum positive area of an axis-aligned rectangle having all four corners in the input. Return zero if none exists. The implementation sorts the input rows by coordinate.

### Problem Information

| Attribute | Details |
| --- | --- |
| LeetCode Number | 939 |
| Difficulty | Medium |
| Primary Pattern | Geometry |
| Supporting Patterns | Heavy-light grouping, hashing, sorting |
| Data Structures | Column boundaries, coordinate flags, pair-to-column map |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/minimum-area-rectangle/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| [[1,1],[1,3],[3,1],[3,3],[4,1],[4,3]] | 2 | The columns at x=3 and x=4 share y=1 and y=3. |
| [[0,0],[0,1],[1,0]] | 0 | The fourth corner is absent. |

### Constraints

- 1 ≤ points.length ≤ 500, each point is a pair, and 0 ≤ x,y ≤ 40,000.
- All points are distinct. The maximum possible area is 1,600,000,000 and fits int. The y domain permits direct membership marks.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

Two x columns and two y values shared by both specify a rectangle. Small columns can enumerate their y pairs cheaply. For a large column, compare it with every other column by scanning for its marked y values, since there can only be a few large columns.

### 2.2 Pattern Recognition

Axis alignment turns geometry into repeated pairs of y coordinates. If columns are unevenly sized, pair enumeration is costly only in large columns. Splitting at about √n balances enumerating light pairs and scanning for heavy matches.

### 2.3 Optimal Strategy

Sort points by x then y and find the column ranges. For columns with at most floor(√n) points, look up each y pair's latest light column and replace it with the current x. For a heavy column, mark its y values and scan each other column's y sequence, testing only consecutive common values. Clear its marks when done.

### 2.4 Why This Approach?

For a fixed y pair the closest two light columns minimize width; for a fixed pair of columns the closest two shared y values minimize height. The threshold bounds both types of work.

## 3. Interview Explanation

I would group points by x. Then any rectangle comes from two columns that share two y coordinates. If a column has only a few points, I can enumerate its y pairs and remember the most recent column for each pair. That gives the smallest width ending at the current column. Enumerating pairs gets expensive on a tall column, so I split at the square root of the total point count. For each larger column I mark its y coordinates and scan every other column in y order. I only need adjacent matches because the width is fixed and adjacent common coordinates have the smallest possible gap. Both types of work are bounded by n times its square root, plus sorting and the coordinate flags.

## 4. Step-by-Step Algorithm

1. Sort points by x and then by y. Record the first index of each x column and the final end index.
2. For each light column, enumerate pairs of y coordinates and replace the pair's stored x with the current x. Use any previous value to update the minimum area.
3. For each heavy column, mark its y values. Scan every other column in y order, forming candidates with each consecutive pair of common y values.
4. Clear the heavy column's y marks before continuing.
5. Return the smallest area found, or zero if no pair of columns shares two values.

## 5. Optimal Java Solution

```java
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Map;

class Solution {
    public int minAreaRect(int[][] points) {
        Arrays.sort(points, Comparator.<int[]>comparingInt(p -> p[0]).thenComparingInt(p -> p[1]));
        int n = points.length;
        int[] starts = new int[n + 1];
        int columns = 1;
        for (int i = 1; i < n; i++) {
            if (points[i - 1][0] != points[i][0]) {
                starts[columns++] = i;
            }
        }
        starts[columns] = n;
        int cutoff = (int) Math.sqrt(n);
        int best = Integer.MAX_VALUE;
        Map<Long, Integer> latestX = new HashMap<>();
        for (int column = 0; column < columns; column++) {
            int from = starts[column];
            int to = starts[column + 1];
            if (to - from > cutoff) {
                continue;
            }
            int x = points[from][0];
            for (int i = from; i < to; i++) {
                int lower = points[i][1];
                for (int j = i + 1; j < to; j++) {
                    int upper = points[j][1];
                    long pair = ((long) lower << 16) | upper;
                    Integer previous = latestX.put(pair, x);
                    if (previous != null) {
                        best = Math.min(best, (x - previous) * (upper - lower));
                    }
                }
            }
        }

        boolean[] marked = new boolean[40_001];
        for (int column = 0; column < columns; column++) {
            int from = starts[column];
            int to = starts[column + 1];
            if (to - from <= cutoff) {
                continue;
            }
            for (int i = from; i < to; i++) {
                marked[points[i][1]] = true;
            }
            for (int other = 0; other < columns; other++) {
                if (other == column) {
                    continue;
                }
                int width = Math.abs(points[from][0] - points[starts[other]][0]);
                int previousY = -1;
                for (int i = starts[other]; i < starts[other + 1]; i++) {
                    int y = points[i][1];
                    if (marked[y]) {
                        if (previousY >= 0) {
                            best = Math.min(best, width * (y - previousY));
                        }
                        previousY = y;
                    }
                }
            }
            for (int i = from; i < to; i++) {
                marked[points[i][1]] = false;
            }
        }
        return best == Integer.MAX_VALUE ? 0 : best;
    }
}
```

### Code Explanation

A pair of y coordinates is packed into one long using sixteen bits per coordinate. The map holds only light columns. With a heavy column fixed, previousY is reset per other column and records the most recent shared value.

## 6. Detailed Dry Run

### 6.1 Input

points = [[1,1],[1,3],[3,1],[3,3],[3,4],[3,5],[4,1],[4,3]].

### 6.2 Initial State

Columns are x=1 with [1,3], x=3 with [1,3,4,5], and x=4 with [1,3]. The light cutoff is floor(√8)=2 and the pair map is empty.

### 6.3 Execution Trace

| Phase | Column or pair | Observed match | Area | Best |
| --- | --- | --- | --- | --- |
| Light | x=1, pair (1,3) | None yet | — | Unset |
| Light | x=3 | Heavy, deferred | — | Unset |
| Light | x=4, pair (1,3) | Previous x=1 | 3×2 = 6 | 6 |
| Heavy | x=3 against x=1 | Common y values 1,3 | 2×2 = 4 | 4 |
| Heavy | x=3 against x=4 | Common y values 1,3 | 1×2 = 2 | 2 |

### 6.4 Final State and Output

Return 2 from corners (3,1), (3,3), (4,1), and (4,3).

## 7. Correctness Reasoning

Every rectangle corresponds to two distinct columns and a common pair of y values. If both columns are light, let the leftmost one under consideration be any occurrence of that y pair. When a later light column is processed, the most recent prior occurrence gives the minimum width for that fixed right column and pair. Thus a minimum light-light rectangle is found. If either column is heavy, that column is compared with the other and all common y values are enumerated in order. A minimum vertical gap between two common values is attained by adjacent common values, which the scan tests. Both branches only form valid corners and together include a minimum rectangle.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Single point | [[0,0]] | 0 | No y pair. |
| Missing corner | [[0,0],[0,1],[1,0]] | 0 | No pair shared twice. |
| Only light rectangle | [[0,0],[0,1],[1,0],[1,1]] | 1 | Pair map finds the closest prior column. |
| Max area | [[0,0],[0,40000],[40000,0],[40000,40000]] | 1600000000 | Fits int. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Look for corners sharing x and y coordinates and a cost that decomposes into two independent coordinate gaps.

### 9.2 Problem-Solving Mental Model

First fix a pair of y values and minimize width. If one column has too many pairs, fix the two columns instead and minimize the gap between shared y coordinates.

### 9.3 Key Insight to Remember

With one dimension fixed, only adjacent matching coordinates are needed in the other dimension.

### 9.4 Common Mistakes and Pitfalls

Record the latest x for light pairs, reset the shared-y cursor each time, and clear the marks after each heavy column.

### 9.5 Interviewer Expectations

Explain how the square-root split bounds both branches and why every rectangle falls into one of them.

### 9.6 Pattern Transfer

This heavy-light split applies to finding repeated pairs among groups with skewed sizes, when membership checks allow large groups to share one scan.

### 9.7 Memory Hook

Small columns share pairs, large columns scan common rows.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(n log n+n√n+U) expected.** Sort n points and initialize U=40001 row flags. Light columns enumerate O(n√n) pairs, with expected amortized map updates. There are O(√n) heavy columns, each scanning at most n points.

### 10.2 Space Complexity

**O(n√n+U) auxiliary.** There can be O(n√n) recorded pairs. Flags, column boundaries and Java's comparator sort buffer take O(U+n) more space. **O(1) output.** Return the smallest area or zero.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
| --- | --- | --- |
| Time Complexity | O(n log n+n√n+U) expected | Sort n points and initialize U=40001 row flags. Light columns enumerate O(n√n) pairs, with expected amortized map updates. There are O(√n) heavy columns, each scanning at most n points. |
| Auxiliary Space | O(n√n+U) | There can be O(n√n) recorded pairs. Flags, column boundaries and Java's comparator sort buffer take O(U+n) more space. |
| Output Space | O(1) | Return the smallest area or zero. |

## 11. Quick Revision Notes

- Pattern: group by x, then split by column size.
- A light pair remembers its latest x. A heavy match uses adjacent common y values.
- All corners come from the input, and zero means no rectangle.
- O(n log n+n√n+U) expected time, O(n√n+U) auxiliary space.
- Small columns share pairs, large columns scan common rows.

## 12. References

- [LeetCode 939 — Minimum Area Rectangle](https://leetcode.com/problems/minimum-area-rectangle/description/)
