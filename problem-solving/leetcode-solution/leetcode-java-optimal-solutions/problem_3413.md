# LeetCode 3413 — Maximum Coins From K Consecutive Bags

## 1. Problem Statement

There is a bag at each integer coordinate. Each input triple [l,r,c] assigns c coins to every bag from l through r, including both endpoints. The supplied intervals are disjoint, and bags outside them contain zero coins. Collect all coins in exactly k consecutive bags and return the largest total. The solution may reorder the interval rows.

### Problem Information

| Attribute | Details |
| --- | --- |
| LeetCode Number | 3413 |
| Difficulty | Medium |
| Primary Pattern | Two Pointers |
| Supporting Patterns | Sorting, endpoint alignment, weighted intervals |
| Data Structures | Interval array |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/maximum-coins-from-k-consecutive-bags/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| coins = [[1,2,3],[4,6,2],[8,9,4]], k = 4 | 10 | Bags 6 through 9 contain 2+0+4+4 coins. |
| coins = [[1,10,3]], k = 2 | 6 | Two bags within the interval yield three coins each. |

### Constraints

- 1 ≤ coins.length ≤ 100,000, 1 ≤ k ≤ 1,000,000,000, and every row has three entries.
- 1 ≤ l ≤ r ≤ 1,000,000,000 and 1 ≤ c ≤ 1,000. Intervals do not overlap.
- The coordinate span rules out expansion into individual bags. Window and interval totals can exceed int and use long.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

Sliding a length-k window one position adds the coins at its entering endpoint and removes those at its departing endpoint. At the first position attaining the maximum, the incremental gain drops from positive to nonpositive. This needs either the start of a departing interval or the end of an entering interval. Those are the only alignments the scan must consider.

### 2.2 Pattern Recognition

Disjoint weighted runs over a huge coordinate range suggest processing segment boundaries. Once starts are sorted, the right endpoint for a fixed-width window increases monotonically, which allows incremental weight tracking by two pointers.

### 2.3 Optimal Strategy

Sort by interval start. For every interval start, sum fully covered intervals using a forward pointer and add the covered prefix of the first remaining interval when present. Remove the departing interval's weight when it was whole. Repeat in reversed order with negated endpoints, transforming original end-aligned windows into start-aligned windows. Take the best across both sweeps.

### 2.4 Why This Approach?

Each possible alignment costs amortized constant work once sorted. Reflection reuses the same full-interval and partial-interval logic for both orientations.

## 3. Interview Explanation

I would avoid enumerating coordinates because the span can be a billion. Instead I look at the difference between neighboring windows. Moving right loses one bag and gains one. At the leftmost maximum, that difference drops from positive to nonpositive. The drop can occur when the departing bag enters a positive interval or the entering bag leaves one, so a best window aligns its left edge with an interval start or its right edge with an interval end. I sort the intervals and sweep start-aligned windows with two pointers, keeping the weight of whole intervals and adding a possible partial interval. Then I reflect the coordinates and repeat to cover the other alignment. Sorting dominates the time, and I use long for coin totals.

## 4. Step-by-Step Algorithm

1. Sort the intervals by ascending left endpoint.
2. Sweep in sorted order, interpreting each interval's start as the window start and adding k−1 for its inclusive end.
3. Advance the whole-interval pointer while the next interval's right endpoint is inside the window, adding its weight.
4. Add the overlap with the next interval if its start is inside the window, and update the maximum.
5. Remove the oldest whole interval when included. Otherwise advance the pointer past that interval because it was only partially covered.
6. Repeat the sweep with virtual coordinates [−r,−l] in reverse row order and return the larger maximum.

## 5. Optimal Java Solution

```java
import java.util.Arrays;
import java.util.Comparator;

class Solution {
    public long maximumCoins(int[][] coins, int k) {
        Arrays.sort(coins, Comparator.comparingInt(interval -> interval[0]));
        return Math.max(sweep(coins, k, false), sweep(coins, k, true));
    }

    private long sweep(int[][] coins, int k, boolean reversed) {
        int n = coins.length;
        int next = 0;
        long fullWeight = 0;
        long best = 0;
        for (int i = 0; i < n; i++) {
            int[] origin = coins[reversed ? n - 1 - i : i];
            long start = start(origin, reversed);
            long end = start + k - 1L;

            while (next < n) {
                int[] interval = coins[reversed ? n - 1 - next : next];
                if (end(interval, reversed) > end) {
                    break;
                }
                fullWeight += weight(interval);
                next++;
            }
            long candidate = fullWeight;
            if (next < n) {
                int[] interval = coins[reversed ? n - 1 - next : next];
                long overlap = end - start(interval, reversed) + 1;
                if (overlap > 0) {
                    candidate += overlap * interval[2];
                }
            }
            best = Math.max(best, candidate);

            if (next > i) {
                fullWeight -= weight(origin);
            } else {
                // The origin contributed only partially and was never added to fullWeight.
                next = i + 1;
            }
        }
        return best;
    }

    private long start(int[] interval, boolean reversed) {
        return reversed ? -(long) interval[1] : interval[0];
    }

    private long end(int[] interval, boolean reversed) {
        return reversed ? -(long) interval[0] : interval[1];
    }

    private long weight(int[] interval) {
        return (interval[1] - (long) interval[0] + 1) * interval[2];
    }
}
```

### Code Explanation

The original row at logical index i is selected by the direction flag. The shared fullWeight sum tracks the contiguous block of complete intervals from i to next−1. The partial interval is charged only for the candidate calculation. Long arithmetic starts before multiplying counts by weights.

## 6. Detailed Dry Run

### 6.1 Input

coins = [[1,2,3],[4,6,2],[8,9,4]], k = 4.

### 6.2 Initial State

The input is already sorted. Each sweep begins with next = 0, fullWeight = 0, and best = 0. The reflected intervals are [−9,−8,4], [−6,−4,2], and [−2,−1,3].

### 6.3 Execution Trace

| Sweep | Candidate window | Whole contributions | Partial contribution | Candidate total | Whole weight after removal |
| --- | --- | --- | --- | --- | --- |
| Forward | [1,4] | [1,2] gives 6 | Bag 4 gives 2 | 8 | 0 |
| Forward | [4,7] | [4,6] gives 6 | 0 | 6 | 0 |
| Forward | [8,11] | [8,9] gives 8 | 0 | 8 | 0 |
| Reflected | [−9,−6] | [−9,−8] gives 8 | Bag −6 gives 2 | 10 | 0 |
| Reflected | [−6,−3] | [−6,−4] gives 6 | 0 | 6 | 0 |
| Reflected | [−2,1] | [−2,−1] gives 6 | 0 | 6 | 0 |

### 6.4 Final State and Output

The reflected best is 10 and the forward best is 8. Reflecting [−9,−6] back gives [6,9], so return 10.

## 7. Correctness Reasoning

Let w(x) be the weight at coordinate x and W(s) the sum starting at s. Then W(s+1)−W(s)=w(s+k)−w(s). The maximum is positive and attained in a finite range. At its leftmost starting point s, the increment strictly falls from W(s)−W(s−1)>0 to W(s+1)−W(s)≤0. Thus w(s)>w(s−1), w(s+k)<w(s+k−1), or both. The first implies s starts a positive interval and the second implies s+k−1 ends one. Reflection covers this latter case. In either sweep, disjointness and sorted starts imply sorted ends. The pointer adds exactly the complete intervals in each candidate window, and at most one more interval can cross its right boundary. Advancing i removes exactly its outgoing whole weight when present. Hence every evaluated sum is exact and a maximizing alignment is included.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Single partial interval | [[1,10,3]], k = 2 | 6 | The whole pointer can equal the origin. |
| Separated intervals | [[1,1,5],[10,10,8]], k = 2 | 8 | Empty positions add zero. |
| End alignment | [[1,2,3],[4,6,2],[8,9,4]], k = 4 | 10 | Best window comes from reflected sweep. |
| Maximum weight | [[1,1000000000,1000]], k = 1000000000 | 1000000000000 | Requires long. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Look for compressed runs, exactly k cells, and a sliding sum whose increments change only at boundaries.

### 9.2 Problem-Solving Mental Model

Write the difference of two neighboring window values first. Ask which boundary events can stop a positive gain. Then exploit monotone candidate endpoints to update whole-run contributions.

### 9.3 Key Insight to Remember

A leftmost maximum starts at an interval start or ends at an interval end.

### 9.4 Common Mistakes and Pitfalls

Include both endpoints in lengths. When the origin interval is partial, advance the pointer without subtracting weight. Keep multiplication in long.

### 9.5 Interviewer Expectations

Justify candidate completeness and explain the one-partial-interval invariant before coding the sweep.

### 9.6 Pattern Transfer

The same compressed sweep works for fixed-width coverage over weighted disjoint integer runs, once the alignment proof accounts for how weights change at boundaries.

### 9.7 Memory Hook

Sweep both borders and carry the whole intervals.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(n log(n+1)).** Sort n intervals, then perform two linear sweeps. Each sweep adds and removes a whole interval at most once.

### 10.2 Space Complexity

**O(n) auxiliary.** Java's comparator sort on the interval references can use a linear temporary buffer. Each sweep keeps constant additional state. **O(1) output.** Return the maximum weight as a long.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
| --- | --- | --- |
| Time Complexity | O(n log(n+1)) | Sort n intervals, then perform two linear sweeps. Each sweep adds and removes a whole interval at most once. |
| Auxiliary Space | O(n) | Java's comparator sort on the interval references can use a linear temporary buffer. Each sweep keeps constant additional state. |
| Output Space | O(1) | Return the maximum weight as a long. |

## 11. Quick Revision Notes

- Pattern: sort disjoint intervals and use two monotone sweeps.
- At most one partial interval follows the full interval range.
- Reflection handles right-end alignment and long handles weighted sums.
- O(n log(n+1)) time, O(n) auxiliary space.
- Sweep both borders and carry the whole intervals.

## 12. References

- [LeetCode 3413 — Maximum Coins From K Consecutive Bags](https://leetcode.com/problems/maximum-coins-from-k-consecutive-bags/description/)
