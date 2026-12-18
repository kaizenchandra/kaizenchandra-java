# LeetCode 435 — Non-overlapping Intervals

## 1. Problem Statement

Given intervals `[start,end]`, return the fewest to remove so every pair of retained intervals is non-overlapping. Intervals that meet at a shared endpoint are compatible. The implementation leaves the input unchanged.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 435 |
| Difficulty | Medium |
| Primary Pattern | Greedy Algorithms |
| Supporting Patterns | Interval scheduling, bounded endpoint sorting |
| Data Structures | Array of largest starts |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/non-overlapping-intervals/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `[[1,2],[2,3],[3,4],[1,3]]` | `1` | Remove [1,3]. |
| `[[1,2],[1,2],[1,2]]` | `2` | At most one copy can remain. |

### Constraints

- There are 1 through 100,000 intervals. Each has two endpoints with `−50,000 ≤ start < end ≤ 50,000`.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

Maximizing the number kept minimizes removals. An earliest-finishing compatible interval leaves at least as much space for future intervals as any alternative.

### 2.2 Pattern Recognition

Unweighted interval selection with touching boundaries allowed gives earliest-finish scheduling. The small integer endpoint range supports direct buckets.

### 2.3 Optimal Strategy

For each end store only the largest start among intervals ending there. Scan ends in ascending order. Whenever the bucket's start is at least the previous kept end, keep one interval and advance the boundary.

### 2.4 Why This Approach?

All intervals with one end overlap each other, and the largest start is the easiest to fit after an earlier interval. Buckets avoid comparison sorting under the verified endpoint bounds.

## 3. Interview Explanation

I would maximize the number of intervals I can keep. The greedy choice is the compatible interval that finishes first, because replacing a later-finishing first choice with it cannot interfere with the remaining schedule. The endpoints are bounded integers, so I can process finish times directly. For each end time I remember the greatest start of any interval ending there. At most one interval with that end can be kept, and if any fits after the last selection, the greatest start fits too. I scan the bucket table in order, keep a compatible interval each time, and return the original count minus the number kept. This is O(n+U) time and O(U) storage, with U fixed by the endpoint bound.

## 4. Step-by-Step Algorithm

1. Fill endpoint buckets with an unused sentinel.
2. For each interval, update its end bucket to the greater of its current value and the interval start.
3. Scan end buckets in order. If the stored start is at least the last selected end, increase kept and update the last end.
4. Return the input length minus kept.

## 5. Optimal Java Solution

```java
import java.util.Arrays;

class Solution {
    public int eraseOverlapIntervals(int[][] intervals) {
        int offset = 50_000;
        int[] latestStart = new int[2 * offset + 1];
        Arrays.fill(latestStart, Integer.MIN_VALUE);
        for (int[] interval : intervals) {
            int bucket = interval[1] + offset;
            latestStart[bucket] = Math.max(latestStart[bucket], interval[0]);
        }

        int previousEnd = -offset;
        int kept = 0;
        for (int bucket = 0; bucket < latestStart.length; bucket++) {
            if (latestStart[bucket] >= previousEnd) {
                previousEnd = bucket - offset;
                kept++;
            }
        }
        return intervals.length - kept;
    }
}
```

### Code Explanation

An offset maps negatives into array indices. Empty buckets use a sentinel below all valid coordinates and below the initial previous-end boundary.

## 6. Detailed Dry Run

### 6.1 Input

`[[1,3],[2,3],[1,2],[3,4],[0,2]]`.

### 6.2 Initial State

End buckets 2,3,4 store largest starts 1,2,3 respectively. The running boundary is −50,000.

### 6.3 Execution Trace

| End | Largest start | Compatible? | Kept and boundary |
| --- | --- | --- | --- |
| 2 | 1 | Yes | 1, end 2 |
| 3 | 2 | Yes | 2, end 3 |
| 4 | 3 | Yes | 3, end 4 |

### 6.4 Final State and Output

Return `5−3=2`. The retained schedule can be [1,2], [2,3], [3,4].

## 7. Correctness Reasoning

Among compatible intervals, substituting one with the earliest end for the first interval of an optimal remaining schedule preserves every later compatibility and the schedule size. Applying this exchange after each selection proves maximality. For one end, a bucket is feasible exactly when its largest start meets the previous end, so the bucket scan performs the same greedy choices. Subtracting the maximal kept count minimizes removals.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Identical intervals | `[[1,2],[1,2],[1,2]]` | `2` | One interval per end at most. |
| Touching | `[[-2,0],[0,2]]` | `0` | Equality allowed. |
| Endpoint extremes | `[[-50000,0],[0,50000]]` | `0` | Offset maps both endpoints. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Maximize cardinality under overlap constraints, with no interval weights.

### 9.2 Problem-Solving Mental Model

Compare choices by when they free the schedule. Use the endpoint domain to get that order cheaply.

### 9.3 Key Insight to Remember

Earliest end matters for later feasibility, and within a fixed end only the latest start matters for current feasibility.

### 9.4 Common Mistakes and Pitfalls

Use inclusive compatibility at touching endpoints and choose a sentinel strictly below all valid starts.

### 9.5 Interviewer Expectations

Explain both the greedy exchange and why collapsing one end bucket loses no feasible selection.

### 9.6 Pattern Transfer

Minimum Number of Arrows to Burst Balloons (452) likewise relies on earliest finishing endpoints, with a different overlap rule.

### 9.7 Memory Hook

Keep the first compatible finish.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(n+U).** Insert n intervals and scan U=100,001 permissible endpoint positions. This is linear in n for the fixed coordinate domain.

### 10.2 Space Complexity

**O(U) auxiliary.** Store one greatest start per allowed end coordinate. **O(1) output.** Return the minimum number of removals.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(n+U) | Insert n intervals and scan U=100,001 permissible endpoint positions. This is linear in n for the fixed coordinate domain. |
| Auxiliary Space | O(U) | Store one greatest start per allowed end coordinate. |
| Output Space | O(1) | Return the minimum number of removals. |

## 11. Quick Revision Notes

- Pattern is earliest-finish interval scheduling.
- Store the latest start for each end under the bounded domain.
- Time O(n+U). Auxiliary space O(U).
- Keep the first compatible finish.

## 12. References

- [LeetCode 435 — Non-overlapping Intervals](https://leetcode.com/problems/non-overlapping-intervals/description/)
