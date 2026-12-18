# LeetCode 56 — Merge Intervals

## 1. Problem Statement

Given closed integer intervals, return pairwise disjoint closed intervals whose union is the same. Ranges meeting at a shared endpoint must merge. The output below is ordered by start, and the implementation preserves the input rows.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 56 |
| Difficulty | Medium |
| Primary Pattern | Sweep Line |
| Supporting Patterns | Direct addressing; intervals |
| Data Structures | Primitive array and result buffer |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/merge-intervals/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `[[1,3],[2,6],[8,10],[15,18]]` | `[[1,6],[8,10],[15,18]]` | The first two overlap. |
| `[[1,4],[4,5]]` | `[[1,5]]` | The endpoint 4 belongs to both intervals. |

### Constraints

- `1 <= intervals.length <= 10,000`, and every row has exactly two entries.
- `0 <= start <= end <= 10,000`. The small integer start range supports direct addressing.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

Among intervals sharing a start, the farthest-reaching one covers all the others. With starts visited in order, the active merged interval only needs its current end to decide if another start overlaps.

### 2.2 Pattern Recognition

The task asks for a union of ranges and supplies bounded integer coordinates. That combination suggests a sweep with a bucket per start so the starts can be visited in increasing order.

### 2.3 Optimal Strategy

Find the smallest and largest starts. Record the greatest end plus one per start, reserving zero to mean absent. Sweep the occupied buckets in increasing order and close a component whenever the next start is strictly beyond its end.

### 2.4 Why This Approach?

Direct addressing avoids comparison sorting and input mutation. Its predictable sweep depends on the coordinate span, which is bounded here. The table uses the observed span so a narrow input avoids scanning the full domain.

## 3. Interview Explanation

If I visit the intervals by start, I can merge them with one active range. Any next interval that starts at or before its end belongs to that range, and otherwise I can finalize the active range. There is an extra constraint here I can use. Start coordinates are integers in a small domain, so I can store the largest end for every occupied start. Shorter intervals with that same start are fully contained. Then I sweep the buckets in order and apply the merge rule. Equality matters because both ranges include the shared endpoint. This costs linear work in the number of intervals plus the start-coordinate span, and a table proportional to that span.

## 4. Step-by-Step Algorithm

1. Find the minimum and maximum start, and allocate one zero-initialized slot per possible start in that span.
2. For each interval, update its start's slot with the maximum encoded end, using `end + 1` to distinguish a real end of zero from absence.
3. Initialize the current range at the minimum start, which is present by definition.
4. Sweep the remaining buckets in increasing order and skip unoccupied starts.
5. If the next start is within the current closed range, extend the far end as needed. Otherwise append the active range and begin a new one.
6. Append the last range and materialize the result array.

## 5. Optimal Java Solution

```java
import java.util.ArrayList;
import java.util.List;

class Solution {
    public int[][] merge(int[][] intervals) {
        int minStart = intervals[0][0];
        int maxStart = minStart;
        for (int[] interval : intervals) {
            minStart = Math.min(minStart, interval[0]);
            maxStart = Math.max(maxStart, interval[0]);
        }

        int[] endByStart = new int[maxStart - minStart + 1];
        for (int[] interval : intervals) {
            int index = interval[0] - minStart;
            endByStart[index] = Math.max(endByStart[index], interval[1] + 1);
        }

        List<int[]> merged = new ArrayList<>();
        int currentStart = minStart;
        int currentEnd = endByStart[0] - 1;
        for (int i = 1; i < endByStart.length; i++) {
            if (endByStart[i] == 0) {
                continue;
            }

            int start = minStart + i;
            int end = endByStart[i] - 1;
            if (start <= currentEnd) {
                currentEnd = Math.max(currentEnd, end);
            } else {
                merged.add(new int[] {currentStart, currentEnd});
                currentStart = start;
                currentEnd = end;
            }
        }
        merged.add(new int[] {currentStart, currentEnd});
        return merged.toArray(new int[merged.size()][]);
    }
}
```

### Code Explanation

Offset indexing keeps the bucket table compact. The current start is fixed for the duration of its component, while the current end never decreases during merging.

## 6. Detailed Dry Run

### 6.1 Input

`intervals = [[5,7],[1,3],[3,5],[1,2],[9,9]]`.

### 6.2 Initial State

Start span `1..9`, occupied encoded buckets `{1:4, 3:6, 5:8, 9:10}`. Active range `[1,3]`, result empty.

### 6.3 Execution Trace

| Start or skipped starts | Decoded end | Active before | Decision and active after |
| --- | --- | --- | --- |
| 2 | absent | `[1,3]` | Skip. |
| 3 | 5 | `[1,3]` | Extend to `[1,5]`. |
| 4 | absent | `[1,5]` | Skip. |
| 5 | 7 | `[1,5]` | Extend to `[1,7]`. |
| 6, 7, 8 | absent | `[1,7]` | Skip each bucket. |
| 9 | 9 | `[1,7]` | Emit `[1,7]`, start `[9,9]`. |

### 6.4 Final State and Output

The final append gives `[[1,7],[9,9]]`. These are the two closed components of the input union.

## 7. Correctness Reasoning

Replacing all ranges at a start by their longest preserves their union. During the sweep, the emitted components and active range cover precisely the processed buckets. When the next start is at or before the active end, the two intervals unite into one interval ending at the larger end. A strictly greater start leaves a gap that no remaining start can fill, so the active range can be finalized. The last append exhausts all components.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Zero endpoint | `[[0,0]]` | `[[0,0]]` | Encoded zero must remain present. |
| Touching | `[[1,4],[4,5]]` | `[[1,5]]` | Closed endpoint equality merges. |
| Same start | `[[2,3],[2,8]]` | `[[2,8]]` | Only the larger end matters. |
| Distinct points | `[[10000,10000],[0,0]]` | `[[0,0],[10000,10000]]` | Covers the full start domain and a gap. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Closed ranges, small integer coordinates, and union rather than overlap counts permit one maximum end per start.

### 9.2 Problem-Solving Mental Model

Ask whether later ranges can ever reach backward to affect an already closed component. Once starts are ordered, a genuine gap is permanent.

### 9.3 Key Insight to Remember

Same start means containment, and a start strictly beyond the active end means separation.

### 9.4 Common Mistakes and Pitfalls

Using end zero as the empty-bucket marker loses `[0,0]`. Closing on endpoint equality incorrectly separates intervals that touch.

### 9.5 Interviewer Expectations

State the coordinate-span trade-off and justify why only one active range is needed.

### 9.6 Pattern Transfer

Use ordered endpoints to process reservations, coverage, and intersection queries. Coverage counting would require retaining event counts instead of only the largest end for a start.

### 9.7 Memory Hook

Sweep starts, extending until there is a gap.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(n + U) worst case.** Read n intervals twice, then sweep U = maxStart - minStart + 1 start buckets. Under the official coordinate bound, U is at most 10,001.

### 10.2 Space Complexity

**O(U) auxiliary.** One primitive endpoint table holds the maximum end for each start. The temporary result list also holds up to U row references. **O(k) output.** There are k merged intervals. The final array holds k references to its interval rows.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(n + U) worst case | Read n intervals twice, then sweep U = maxStart - minStart + 1 start buckets. Under the official coordinate bound, U is at most 10,001. |
| Auxiliary Space | O(U) | One primitive endpoint table holds the maximum end for each start. The temporary result list also holds up to U row references. |
| Output Space | O(k) | There are k merged intervals. The final array holds k references to its interval rows. |

## 11. Quick Revision Notes

- Pattern and state — sweep with maximum-end buckets and one active interval.
- Invariant — finalized intervals cannot overlap any remaining input.
- Boundary — touching closed ranges merge.
- Pitfall — use a sentinel distinct from the encoding of end zero.
- Time O(n + U) worst case. Auxiliary space O(U).
- Sweep starts, extending until there is a gap.

## 12. References

- [LeetCode 56 — Merge Intervals](https://leetcode.com/problems/merge-intervals/description/)
