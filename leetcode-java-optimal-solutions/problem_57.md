# LeetCode 57 — Insert Interval

## 1. Problem Statement

Insert a closed interval into a list of nonoverlapping closed intervals sorted by start. Return the sorted nonoverlapping union, merging every existing interval that overlaps the new one. This implementation does not edit original coordinates. Unchanged result rows may reference original rows.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 57 |
| Difficulty | Medium |
| Primary Pattern | Intervals |
| Supporting Patterns | Sorted scan and boundary merging |
| Data Structures | Result array of interval rows |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/insert-interval/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `intervals=[[1,3],[6,9]], newInterval=[2,5]` | `[[1,5],[6,9]]` | Merge the first interval only. |
| `intervals=[], newInterval=[2,2]` | `[[2,2]]` | Insert one point interval. |

### Constraints

- `0 ≤ intervals.length ≤ 10,000`. Every row and newInterval have two endpoints between 0 and 100,000 with start ≤ end.
- Existing intervals are sorted by start and pairwise nonoverlapping.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

Sorted input splits into intervals entirely before the addition, a contiguous overlapping block, and intervals entirely after it.

### 2.2 Pattern Recognition

Existing order supplies all the information needed to find the affected segment with monotone scans. Closed intervals overlap when they touch at an endpoint.

### 2.3 Optimal Strategy

Find the first interval whose end is at least the inserted start. Then scan conflicts while their start is no greater than the current end. Expand the merged interval and allocate the exact number of output rows.

### 2.4 Why This Approach?

All unaffected rows can be copied without sorting or modifying them. The overlap test stops as soon as every later interval begins to the right of the current union.

## 3. Interview Explanation

I would split the existing sorted intervals into three regions. First I skip those whose ends are strictly before the new start. They cannot need merging. Starting at the first remaining interval, I merge as long as its start is at most the current merged end. I expand the start and end to cover both intervals. Since these intervals are closed, equality means they overlap. Once I encounter an interval starting after the merged end, all subsequent starts are also too large to overlap. I know the exact number of rows remaining, so I allocate the result, copy the unaffected prefix and suffix, and place the merged interval between them. The time is linear and the working state beyond the result is constant.

## 4. Step-by-Step Algorithm

1. Read the inserted start and end into local variables.
2. Advance the prefix boundary while existing ends are strictly less than start.
3. Advance a second cursor while the existing start is at most the current merged end, expanding the boundaries.
4. Allocate the exact output length, copy the prefix, write the merged pair, and copy the suffix.

## 5. Optimal Java Solution

```java
class Solution {
    public int[][] insert(int[][] intervals, int[] newInterval) {
        int start = newInterval[0];
        int end = newInterval[1];
        int first = 0;
        while (first < intervals.length && intervals[first][1] < start) {
            first++;
        }

        int after = first;
        while (after < intervals.length && intervals[after][0] <= end) {
            start = Math.min(start, intervals[after][0]);
            end = Math.max(end, intervals[after][1]);
            after++;
        }

        int[][] result = new int[intervals.length - (after - first) + 1][];
        System.arraycopy(intervals, 0, result, 0, first);
        result[first] = new int[]{start, end};
        System.arraycopy(intervals, after, result, first + 1, intervals.length - after);
        return result;
    }
}
```

### Code Explanation

`first` is the first potentially overlapping index and `after` is the first unmerged index following it. The result length is original length minus the number consumed plus one.

## 6. Detailed Dry Run

### 6.1 Input

`intervals=[[1,2],[3,5],[6,7],[8,10],[12,16]], newInterval=[4,8]`.

### 6.2 Initial State

Merged bounds start at [4,8]. The unmerged prefix includes [1,2].

### 6.3 Execution Trace

| Interval | Relationship | Current merged bounds |
| --- | --- | --- |
| [1,2] | Entirely before | [4,8] |
| [3,5] | Overlap | [3,8] |
| [6,7] | Contained | [3,8] |
| [8,10] | Touches endpoint | [3,10] |
| [12,16] | Strictly after, stop | [3,10] |

### 6.4 Final State and Output

Return `[[1,2],[3,10],[12,16]]`.

## 7. Correctness Reasoning

Prefix intervals end before the inserted start. If merging decreases the start, it becomes the start of the first overlapping interval, still strictly after every prefix end by original disjointness. Every consumed interval intersects the current union, so expanding the boundaries preserves its exact continuous union. The suffix begins strictly after the resulting end, and ordering rules out any later overlap. Concatenating the three parts yields the required sorted union.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Empty | `[], [2,2]` | `[[2,2]]` | Exact one-row output. |
| Insert in a gap | `[[1,2],[5,6]], [3,4]` | `[[1,2],[3,4],[5,6]]` | No existing row consumed. |
| Touch both | `[[1,2],[4,5]], [2,4]` | `[[1,5]]` | Merge endpoint contacts. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

An already sorted disjoint interval array makes conflicts contiguous.

### 9.2 Problem-Solving Mental Model

Inspect endpoints to find strict separation before handling any merge.

### 9.3 Key Insight to Remember

A suffix start strictly beyond the merged end guarantees no further intersections.

### 9.4 Common Mistakes and Pitfalls

Use strict less-than for the prefix, inclusive overlap for closed intervals, and avoid mutating shared input rows.

### 9.5 Interviewer Expectations

Explain why output order is preserved and the three regions exhaust the input.

### 9.6 Pattern Transfer

Merge Intervals (56) derives compatible order by sorting when input is not already sorted.

### 9.7 Memory Hook

Copy before, merge overlap, copy after.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(n).** Locate the affected block in one forward scan and copy at most n unaffected references. Returning n intervals in the worst case requires linear output work.

### 10.2 Space Complexity

**O(1) auxiliary.** Only boundary scalars are used beyond the result. **O(n) output.** The answer has at most n+1 interval rows, sharing unaffected input rows.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(n) | Locate the affected block in one forward scan and copy at most n unaffected references. Returning n intervals in the worst case requires linear output work. |
| Auxiliary Space | O(1) | Only boundary scalars are used beyond the result. |
| Output Space | O(n) | The answer has at most n+1 interval rows, sharing unaffected input rows. |

## 11. Quick Revision Notes

- Pattern is a three-part sorted interval scan.
- Touching endpoints overlap under the closed-interval contract.
- Time O(n). Auxiliary space O(1).
- Copy before, merge overlap, copy after.

## 12. References

- [LeetCode 57 — Insert Interval](https://leetcode.com/problems/insert-interval/description/)
