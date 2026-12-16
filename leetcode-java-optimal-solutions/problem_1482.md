# LeetCode 1482 — Minimum Number of Days to Make m Bouquets

## 1. Problem Statement

Each flower becomes available on its bloom day and remains available thereafter. A bouquet requires k adjacent available flowers in the original order, and a flower can be used once. Return the earliest day m bouquets can be made, or −1 if there are too few flowers.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 1482 |
| Difficulty | Medium |
| Primary Pattern | Binary Search on Answer |
| Supporting Patterns | Monotone feasibility, consecutive groups |
| Data Structures | Scalar day bounds and run counters |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/minimum-number-of-days-to-make-m-bouquets/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `bloomDay=[1,10,3,10,2], m=3, k=1` | `3` | Three distinct flowers by day three. |
| `bloomDay=[1,10,3,10,2], m=3, k=2` | `-1` | Need six flowers but have five. |

### Constraints

- There are 1 through 100,000 flowers, each bloom day from 1 through 10⁹.
- `1 ≤ m ≤ 10⁶` and `1 ≤ k ≤ bloomDay.length`. The total demanded flowers can exceed int.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

Feasibility is monotone in the day. At a fixed day, each maximal run of bloomed flowers of length r yields floor(r/k) disjoint bouquets.

### 2.2 Pattern Recognition

The earliest feasible date is a first-true search on an integer range. Contiguous segment packing is a greedy linear feasibility test.

### 2.3 Optimal Strategy

Reject insufficient length using long multiplication. Binary search between the minimum and maximum bloom day. Scan for available runs, taking a bouquet whenever the consecutive count reaches k and restarting that count.

### 2.4 Why This Approach?

Taking a bouquet at the earliest k flowers of a run leaves the maximum possible number for remaining groups. Search never needs to model flower availability day by day.

## 3. Interview Explanation

I would binary search the day because if m bouquets can be made today, they can also be made on any later day. To test a day I scan the garden and count contiguous available flowers. An unavailable flower breaks the run. Whenever I accumulate k consecutive available flowers, I use those for a bouquet and reset the run so they cannot be reused. That greedily packs floor of the run length divided by k bouquets, which is optimal for that run. I first check whether m times k exceeds the number of flowers, using long arithmetic. Otherwise the last bloom day is feasible, so a lower-bound search finds the first feasible one. Each check is linear, with logarithmically many candidate days and constant space.

## 4. Step-by-Step Algorithm

1. Return −1 when long m×k exceeds the garden length.
2. Find the smallest and largest bloom dates, then binary search for the earliest feasible day.
3. For a candidate day, count consecutive available flowers and reset on any unavailable one.
4. Whenever the count reaches k, count a bouquet and reset the run. Succeed early after m bouquets.
5. Keep a feasible midpoint as high, or skip it when infeasible. Return the converged day.

## 5. Optimal Java Solution

```java
class Solution {
    public int minDays(int[] bloomDay, int m, int k) {
        if ((long) m * k > bloomDay.length) {
            return -1;
        }
        int low = bloomDay[0];
        int high = bloomDay[0];
        for (int day : bloomDay) {
            low = Math.min(low, day);
            high = Math.max(high, day);
        }
        while (low < high) {
            int mid = low + (high - low) / 2;
            if (canMake(bloomDay, m, k, mid)) {
                high = mid;
            } else {
                low = mid + 1;
            }
        }
        return low;
    }

    private boolean canMake(int[] bloomDay, int bouquets, int size, int day) {
        int run = 0;
        for (int bloom : bloomDay) {
            if (bloom > day) {
                run = 0;
            } else if (++run == size) {
                if (--bouquets == 0) {
                    return true;
                }
                run = 0;
            }
        }
        return false;
    }
}
```

### Code Explanation

Resetting the run after using k flowers prevents overlap. On the maximum day all flowers form one contiguous run, so feasibility is guaranteed after the length check.

## 6. Detailed Dry Run

### 6.1 Input

`bloomDay=[7,7,7,7,12,7,7], m=2, k=3`.

### 6.2 Initial State

The required six flowers fit in seven positions. Search bounds [7,12].

### 6.3 Execution Trace

| Bounds | Mid | Available runs | Bouquets | Next bounds |
| --- | --- | --- | --- | --- |
| [7,12] | 9 | Lengths 4 and 2 | 1 | [10,12] |
| [10,12] | 11 | Lengths 4 and 2 | 1 | [12,12] |
| Final | 12 | Length 7 | 2 | Return 12 |

### 6.4 Final State and Output

Return 12, when the central flower connects both shorter runs.

## 7. Correctness Reasoning

For one day, disjoint runs are independent and at most floor(r/k) bouquets fit in a run of r flowers. Consuming every available group of k achieves that bound, so the predicate is exact. Increasing the day can only add usable flowers, so feasibility is monotone. The initial upper bound is feasible and the binary search preserves the first feasible day until only it remains.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Insufficient flowers | `[1,10,3,10,2],3,2` | `-1` | Reject before searching. |
| One bloom day | `[7,7,7],1,3` | `7` | Search interval singleton. |
| Separated runs | Dry-run input | `12` | Availability count alone is insufficient. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Earliest day with an availability predicate that only improves over time.

### 9.2 Problem-Solving Mental Model

Reduce a candidate day to disjoint contiguous runs and count how many groups each permits.

### 9.3 Key Insight to Remember

The linear test counts complete groups in each run rather than total bloomed flowers.

### 9.4 Common Mistakes and Pitfalls

Use long for m×k and reset after an unavailable flower or a completed bouquet.

### 9.5 Interviewer Expectations

Prove the run-packing check and the first-true binary search invariant.

### 9.6 Pattern Transfer

Capacity To Ship Packages Within D Days (1011) also uses a greedy feasibility check inside first-true search.

### 9.7 Memory Hook

Binary search time and pack each available run.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(n log(D+2)).** For n flowers and range D=max day minus min day, scan at most n flowers per binary-search predicate, plus one setup scan.

### 10.2 Space Complexity

**O(1) auxiliary.** No flower-state arrays needed. **O(1) output.** Return a day or −1.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(n log(D+2)) | For n flowers and range D=max day minus min day, scan at most n flowers per binary-search predicate, plus one setup scan. |
| Auxiliary Space | O(1) | No flower-state arrays needed. |
| Output Space | O(1) | Return a day or −1. |

## 11. Quick Revision Notes

- Pattern is monotone day search with disjoint run counting.
- At the maximum bloom day the length check makes the upper bound feasible.
- Time O(n log(D+2)). Auxiliary space O(1).
- Binary search time and pack each available run.

## 12. References

- [LeetCode 1482 — Minimum Number of Days to Make m Bouquets](https://leetcode.com/problems/minimum-number-of-days-to-make-m-bouquets/description/)
