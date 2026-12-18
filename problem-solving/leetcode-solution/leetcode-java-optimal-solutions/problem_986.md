# LeetCode 986 — Interval List Intersections

## 1. Problem Statement

Return the intersections of two lists of closed intervals in ascending order. Each input list is sorted, and its intervals are pairwise disjoint. A shared endpoint from different lists is a valid one-point intersection. Both inputs stay unchanged.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 986 |
| Difficulty | Medium |
| Primary Pattern | Two Pointers |
| Supporting Patterns | Closed intervals; merge scan |
| Data Structures | Interval arrays and result list |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/interval-list-intersections/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `[[0,2],[5,10]], [[1,5],[8,12]]` | `[[1,2],[5,5],[8,10]]` | The two lists share the point 5. |
| `[], [[1,2]]` | `[]` | An empty side has nothing to intersect. |

### Constraints

- Each list has 0 through 1000 intervals, with at least one interval overall.
- Each input interval has `0 <= start < end <= 10^9`. Consecutive intervals in one list satisfy previous end < next start.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

A shared coordinate must be at least both starts and at most both ends. The interval whose end is earlier cannot reach the other list's next interval.

### 2.2 Pattern Recognition

Two sorted, internally disjoint interval streams suggest comparing current intervals and discarding whichever cannot contribute again.

### 2.3 Optimal Strategy

Take the later start and earlier end. Emit them if ordered, then advance every cursor whose current end equals the earlier end.

### 2.4 Why This Approach?

Each comparison permanently eliminates one or two intervals from further consideration and produces results in their natural order.

## 3. Interview Explanation

I’ll put a cursor on each list. The overlap of the current pair begins at the larger start and ends at the smaller end. If the start is no later than the end, I’ll append that range. Equality matters because the intervals are closed. Then I’ll advance the list whose current interval ends first. Any later interval in the other list begins after its current end, so the earlier-ending interval cannot overlap it. On an equal end I can advance both. This works even for pairs that do not overlap, and once either list is exhausted there is no pair left to check. At least one cursor advances per comparison, so the scan is linear.

## 4. Step-by-Step Algorithm

1. Initialize two cursors and an empty result list.
2. While both current intervals exist, compute their later start and earlier end.
3. Emit the range when start is at most end.
4. Compare the original pair's endpoints and advance the earlier-ending cursor, or both on a tie.
5. Return the result rows in an array.

## 5. Optimal Java Solution

```java
import java.util.ArrayList;
import java.util.List;

class Solution {
    public int[][] intervalIntersection(int[][] firstList, int[][] secondList) {
        List<int[]> output = new ArrayList<>();
        int i = 0;
        int j = 0;
        while (i < firstList.length && j < secondList.length) {
            int[] first = firstList[i];
            int[] second = secondList[j];
            int start = Math.max(first[0], second[0]);
            int end = Math.min(first[1], second[1]);
            if (start <= end) {
                output.add(new int[] {start, end});
            }
            if (first[1] <= second[1]) {
                i++;
            }
            if (second[1] <= first[1]) {
                j++;
            }
        }
        return output.toArray(new int[output.size()][]);
    }
}
```

### Code Explanation

Local variables retain the compared intervals even after one cursor moves. This ensures the two advance conditions refer to the same pair.

## 6. Detailed Dry Run

### 6.1 Input

`first=[[0,2],[5,10]], second=[[1,5],[8,12]]`.

### 6.2 Initial State

Both cursors are 0, with no emitted ranges.

### 6.3 Execution Trace

| First | Second | Overlap | Cursor advanced |
| --- | --- | --- | --- |
| [0,2] | [1,5] | [1,2] | First |
| [5,10] | [1,5] | [5,5] | Second |
| [5,10] | [8,12] | [8,10] | First |

### 6.4 Final State and Output

Return `[[1,2],[5,5],[8,10]]`. The first list is exhausted.

## 7. Correctness Reasoning

The formula gives exactly the coordinates allowed by both current intervals. If one interval ends at or before the other's end, all later intervals of the other list begin after that end and hence cannot intersect the earlier-ending interval. Discarding it is safe. Both arguments apply on a tie. As each step emits the current overlap and discards only future-impossible pairs, all intersections are returned.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Empty side | `[],[[1,2]]` | `[]` | No processing. |
| Point contact | `[[0,2]],[[2,4]]` | `[[2,2]]` | Equality yields an overlap. |
| Equal ends | `[[0,3]],[[1,3]]` | `[[1,3]]` | Both cursors safely advance. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Closed ranges and sorted disjoint inputs enable permanent cursor movement.

### 9.2 Problem-Solving Mental Model

After comparing bounds, ask whether either interval can intersect a later interval from the opposite list.

### 9.3 Key Insight to Remember

The earlier end determines which interval has finished contributing.

### 9.4 Common Mistakes and Pitfalls

Using strict inequality drops point intersections. Advancing the later ending interval loses potential overlaps.

### 9.5 Interviewer Expectations

Justify inclusive bounds and elimination when there is no overlap at all.

### 9.6 Pattern Transfer

LeetCode 88 — Merge Sorted Array uses the same principle of consuming one of two ordered heads.

### 9.7 Memory Hook

Intersect later-start to earlier-end, then discard the earlier end.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(m+n) worst case.** Every comparison advances at least one pointer in lists of lengths m and n.

### 10.2 Space Complexity

**O(q) temporary references auxiliary.** The q emitted rows are referenced by the list and then the final array. Cursor state is constant. **O(q) output.** Return q intersection intervals.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(m+n) worst case | Every comparison advances at least one pointer in lists of lengths m and n. |
| Auxiliary Space | O(q) temporary references | The q emitted rows are referenced by the list and then the final array. Cursor state is constant. |
| Output Space | O(q) | Return q intersection intervals. |

## 11. Quick Revision Notes

- Pattern and state — simultaneous interval cursors.
- Invariant — no discarded interval can intersect an unseen opposite interval.
- Boundary — a single shared point is valid.
- Pitfall — compare both ends before advancing away from the pair.
- Time O(m+n) worst case. Auxiliary space O(q) temporary references.
- Intersect later-start to earlier-end, then discard the earlier end.

## 12. References

- [LeetCode 986 — Interval List Intersections](https://leetcode.com/problems/interval-list-intersections/description/)
