# LeetCode 1235 — Maximum Profit in Job Scheduling

## 1. Problem Statement

Each job has a start time, an end time, and a profit. Select a set of jobs with no overlapping execution times and return the largest total profit. One job may start when another ends. Inputs remain unchanged.

### Problem Information

| Attribute | Details |
| --- | --- |
| LeetCode Number | 1235 |
| Difficulty | Hard |
| Primary Pattern | Dynamic Programming |
| Supporting Patterns | Weighted intervals, binary search |
| Data Structures | Sorted job records and prefix DP |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/maximum-profit-in-job-scheduling/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| startTime=[1,2,3,4,6], endTime=[3,5,10,6,9], profit=[20,20,100,70,60] | 150 | Select jobs [1,3), [4,6), and [6,9). |
| startTime=[1,1,1], endTime=[2,3,4], profit=[5,6,4] | 6 | All overlap, so take the highest profit alone. |

### Constraints

- 1 ≤ n ≤ 50,000, and the three arrays have equal length.
- 1 ≤ startTime[i] < endTime[i] ≤ 1,000,000,000 and 1 ≤ profit[i] ≤ 10,000.
- The total possible profit is at most 500,000,000.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

For a job considered in end-time order, any optimum either skips it or uses it together with the best compatible earlier prefix. Sorted end times let us find where that prefix stops.

### 2.2 Pattern Recognition

Interval weights make an unweighted earliest-finish greedy rule insufficient. The overlap constraint still produces a monotone compatible prefix after sorting by end.

### 2.3 Optimal Strategy

Sort jobs by end time. For each job, find how many earlier jobs finish at or before its start with an upper-bound binary search. Update the prefix optimum by choosing between skipping the job and adding its profit to the optimum of that compatible prefix.

### 2.4 Why This Approach?

A single prefix table reuses optimal schedules for overlapping subproblems. Binary search obtains the compatibility boundary without rechecking a long prefix.

## 3. Interview Explanation

I would sort all jobs by end time and define best of i as the maximum profit from the first i jobs. When considering the next job, I have two choices. If I skip it, I keep the previous optimum. If I take it, every other chosen job must finish by its start. Since the earlier jobs are sorted by finish time, the compatible jobs form a prefix. I binary search for the first end time greater than the new start, which gives the number of compatible jobs. Then I add this job's profit to the optimum for that prefix. Taking the larger of the two choices evaluates every possible schedule. The sort and the per-job searches both take n log n time.

## 4. Step-by-Step Algorithm

1. Combine the parallel inputs into records and sort by end time.
2. Set best[0] to zero for an empty prefix.
3. For index i, search the earlier range [0,i) for the first end greater than jobs[i].start.
4. Compute the take cost from best at that compatible prefix length plus the current profit.
5. Save the maximum of taking and skipping in best[i+1], then return best[n].

## 5. Optimal Java Solution

```java
import java.util.Arrays;
import java.util.Comparator;

class Solution {
    private record Job(int start, int end, int profit) {}

    public int jobScheduling(int[] startTime, int[] endTime, int[] profit) {
        Job[] jobs = new Job[startTime.length];
        for (int i = 0; i < jobs.length; i++) {
            jobs[i] = new Job(startTime[i], endTime[i], profit[i]);
        }
        Arrays.sort(jobs, Comparator.comparingInt(Job::end));
        int[] best = new int[jobs.length + 1];
        for (int i = 0; i < jobs.length; i++) {
            Job job = jobs[i];
            int compatible = compatiblePrefix(jobs, i, job.start());
            best[i + 1] = Math.max(best[i], best[compatible] + job.profit());
        }
        return best[jobs.length];
    }

    private int compatiblePrefix(Job[] jobs, int end, int startTime) {
        int lo = 0;
        int hi = end;
        while (lo < hi) {
            int mid = lo + (hi - lo) / 2;
            if (jobs[mid].end() <= startTime) {
                lo = mid + 1;
            } else {
                hi = mid;
            }
        }
        return lo;
    }
}
```

### Code Explanation

The search boundary is a count, so its returned index directly addresses the one-based prefix DP. End equality is compatible because an end at the current start does not overlap.

## 6. Detailed Dry Run

### 6.1 Input

startTime=[1,2,3,4,6], endTime=[3,5,10,6,9], profit=[20,20,100,70,60].

### 6.2 Initial State

Sorted jobs are (1,3,20), (2,5,20), (4,6,70), (6,9,60), (3,10,100). best[0]=0.

```mermaid
flowchart LR
    A["Prefix optimum"] --> B["Skip current job"]
    C["Compatible prefix optimum"] --> D["Add current profit"]
    B --> E["Keep the greater result"]
    D --> E
```

### 6.3 Execution Trace

| Sorted job | Compatible prefix length | Take | Skip | New best |
| --- | --- | --- | --- | --- |
| (1,3,20) | 0 | 20 | 0 | 20 |
| (2,5,20) | 0 | 20 | 20 | 20 |
| (4,6,70) | 1 | 90 | 20 | 90 |
| (6,9,60) | 3 | 150 | 90 | 150 |
| (3,10,100) | 1 | 120 | 150 | 150 |

### 6.4 Final State and Output

Return 150.

## 7. Correctness Reasoning

For a prefix ending at job i, an optimal schedule that excludes it is covered by best[i]. In a schedule that includes it, all other jobs have end times at most the current start. An earlier sorted job cannot instead fit after the current job because its end is no later than the current end and its start is strictly less than its own end. Thus the eligible jobs are exactly the binary-searched prefix. Its optimum plus the current profit is attainable and bounds any schedule using the current job. The larger choice is therefore exact, proving correctness by induction on prefix size.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| One job | [1], [2], [5] | 5 | Compatible prefix is empty. |
| Exact handoff | [1,2], [2,3], [5,6] | 11 | End equals next start. |
| All overlap | [1,1,1], [2,3,4], [5,6,4] | 6 | Skip and take compete. |
| More jobs beat one lucrative job | [1,2,3,4,6], [3,5,10,6,9], [20,20,100,70,60] | 150 | Optimal compatible prefix matters. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Look for selecting nonoverlapping intervals with different rewards.

### 9.2 Problem-Solving Mental Model

Sort by finish, decide whether to use the newest job, and locate its full compatible prefix.

### 9.3 Key Insight to Remember

For taking a job, its compatible earlier candidates form one prefix by end time.

### 9.4 Common Mistakes and Pitfalls

Include end times equal to a job's start, and use the prefix optimum rather than the last compatible job's profit alone.

### 9.5 Interviewer Expectations

Define the take-or-skip recurrence and prove the search boundary matches compatibility.

### 9.6 Pattern Transfer

Weighted interval selection with compatible handoffs uses the same DP when each job has an independent reward.

### 9.7 Memory Hook

Take the job plus the last compatible prefix, or skip it.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(n log(n+1)).** Sort n jobs by end time and binary search compatible predecessors for each job.

### 10.2 Space Complexity

**O(n) auxiliary.** Store sorted jobs, a prefix optimum array, and up to a linear sorting buffer. **O(1) output.** Return the largest profit.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
| --- | --- | --- |
| Time Complexity | O(n log(n+1)) | Sort n jobs by end time and binary search compatible predecessors for each job. |
| Auxiliary Space | O(n) | Store sorted jobs, a prefix optimum array, and up to a linear sorting buffer. |
| Output Space | O(1) | Return the largest profit. |

## 11. Quick Revision Notes

- Pattern: weighted interval scheduling.
- Sort by end and binary search end≤start.
- Prefix optimum accounts for all earlier schedules.
- O(n log(n+1)) time, O(n) auxiliary space.
- Take the job plus the last compatible prefix, or skip it.

## 12. References

- [LeetCode 1235 — Maximum Profit in Job Scheduling](https://leetcode.com/problems/maximum-profit-in-job-scheduling/description/)
