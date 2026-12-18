# LeetCode 1011 — Capacity To Ship Packages Within D Days

## 1. Problem Statement

Ship a sequence of packages within the given number of days. Each day takes a consecutive run of packages in the original order, with combined weight at most the ship's capacity. Return the smallest integer capacity that makes shipment possible. Package order and input values are preserved.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 1011 |
| Difficulty | Medium |
| Primary Pattern | Binary Search on Answer |
| Supporting Patterns | Greedy feasibility; ordered partition |
| Data Structures | Weight array and scalar search state |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/capacity-to-ship-packages-within-d-days/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `weights=[3,2,2,4,1,4], days=3` | 6 | Loads [3,2], [2,4], [1,4] fit. |
| `weights=[1,2,3,1,1], days=4` | 3 | Capacity cannot be below the largest individual package. |

### Constraints

- `1 <= days <= weights.length <= 50,000`, and each weight lies in `[1,500]`.
- The total load fits int.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

For a fixed capacity, each day should take the longest feasible prefix of remaining packages. If a capacity works, any larger capacity also works.

### 2.2 Pattern Recognition

A minimum feasible integer with monotone behavior invites binary search on the answer. The ordered list yields a simple greedy feasibility test.

### 2.3 Optimal Strategy

Search between the largest weight and the total weight. At a candidate capacity, start a new day only when the next package cannot fit the current day.

### 2.4 Why This Approach?

Greedy packing uses the fewest days for a given capacity. Binary search then checks only logarithmically many rates without rearranging packages or building a partition table.

## 3. Interview Explanation

I’ll pick a candidate capacity and ask how many days it takes. Given that capacity, I should put as many consecutive packages as possible on the current day. If the next package would exceed the limit, that package starts a new day. Filling each day as far as possible means I’m never behind another schedule after the same number of days, so this check uses the fewest days at that capacity. The feasibility is monotone: a larger ship can follow any schedule for a smaller one. I’ll binary search from the heaviest package to the sum of all weights, keeping feasible midpoints and discarding infeasible ones. The search takes logarithmically many linear scans and constant extra memory.

## 4. Step-by-Step Algorithm

1. Compute the largest individual weight and the sum as the inclusive search interval.
2. At each midpoint, count required days by loading consecutive packages until adding one would exceed capacity.
3. If the used days exceed the limit, set low to midpoint+1. Otherwise set high to midpoint.
4. Return the common bound after convergence.

## 5. Optimal Java Solution

```java
class Solution {
    public int shipWithinDays(int[] weights, int days) {
        int low = 0;
        int high = 0;
        for (int weight : weights) {
            low = Math.max(low, weight);
            high += weight;
        }
        while (low < high) {
            int capacity = low + (high - low) / 2;
            if (shipsInTime(weights, capacity, days)) {
                high = capacity;
            } else {
                low = capacity + 1;
            }
        }
        return low;
    }

    private boolean shipsInTime(int[] weights, int capacity, int limit) {
        int days = 1;
        int load = 0;
        for (int weight : weights) {
            if (load + weight > capacity) {
                if (++days > limit) {
                    return false;
                }
                load = 0;
            }
            load += weight;
        }
        return true;
    }
}
```

### Code Explanation

The feasibility loop starts on day one. If a package does not fit, it becomes the first load of the next day. A running day count larger than the limit can reject immediately.

## 6. Detailed Dry Run

### 6.1 Input

`weights=[3,2,2,4,1,4], days=3`.

### 6.2 Initial State

Largest weight 4 and total weight 16.

### 6.3 Execution Trace

| Bounds | Capacity | Day loads | Result |
| --- | --- | --- | --- |
| [4,16] | 10 | 7,9 | Feasible, high=10. |
| [4,10] | 7 | 7,5,4 | Feasible, high=7. |
| [4,7] | 5 | 5,2,5,4 | Infeasible, low=6. |
| [6,7] | 6 | 5,6,5 | Feasible, high=6. |

### 6.4 Final State and Output

Return 6. Capacity 5 requires four days.

## 7. Correctness Reasoning

For a feasible candidate size, let greedy and any alternative schedule have processed some initial packages by each day. After day one, greedy covers at least as many because it takes the maximal feasible initial run. If greedy is no earlier than the alternative before a day, the suffix of that alternative day's load that greedy has not yet covered still fits because weights are positive. Greedy therefore remains at least as far by day's end. It follows that the greedy check minimizes days. Feasibility is monotone, and the initialized bounds contain the first feasible capacity. Each binary-search update preserves it and narrows the interval.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| One day | `[4,2,7],1` | 13 | Must carry everything together. |
| One package per day allowed | `[4,2,7],3` | 7 | Lower bound is attainable. |
| Identical weights | `[2,2,2,2,2],2` | 6 | Equality at a daily limit is legal. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Capacity is minimized under an ordered workload constraint that becomes easier at larger capacities.

### 9.2 Problem-Solving Mental Model

Derive the best deterministic schedule for a fixed candidate before searching candidate sizes.

### 9.3 Key Insight to Remember

A day should finish as late in the package sequence as capacity permits.

### 9.4 Common Mistakes and Pitfalls

Sorting weights changes the problem. Starting a new day on equality rejects valid full loads.

### 9.5 Interviewer Expectations

Prove greediness and monotonicity separately.

### 9.6 Pattern Transfer

LeetCode 875 — Koko Eating Bananas also uses binary search on answer, with a different feasibility calculation.

### 9.7 Memory Hook

Fill days greedily and search for the first capacity that works.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(n log(S−M+1) + n) worst case.** For n weights, initialize bounds M (largest weight) and S (total). Each feasibility check scans at most n weights.

### 10.2 Space Complexity

**O(1) auxiliary.** Retain only capacity bounds and counters for the current check. **O(1) output.** Return one capacity.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(n log(S−M+1) + n) worst case | For n weights, initialize bounds M (largest weight) and S (total). Each feasibility check scans at most n weights. |
| Auxiliary Space | O(1) | Retain only capacity bounds and counters for the current check. |
| Output Space | O(1) | Return one capacity. |

## 11. Quick Revision Notes

- Pattern and state — capacity search plus ordered-day simulation.
- Invariant — the minimum feasible capacity remains inside the bounds.
- Boundary — total weight always fits in one day.
- Pitfall — reset the load to the package on a new day.
- Time O(n log(S−M+1) + n) worst case. Auxiliary space O(1).
- Fill days greedily and search for the first capacity that works.

## 12. References

- [LeetCode 1011 — Capacity To Ship Packages Within D Days](https://leetcode.com/problems/capacity-to-ship-packages-within-d-days/description/)
