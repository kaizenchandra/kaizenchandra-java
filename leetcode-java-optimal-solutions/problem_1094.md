# LeetCode 1094 — Car Pooling

## 1. Problem Statement

A car with a fixed passenger capacity moves only toward increasing stop coordinates. Each trip supplies a group size, pickup stop, and later drop-off stop. Return whether all groups can be carried without exceeding capacity. A group that leaves at a stop frees its seats before that stop's pickups. Preserve the input.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 1094 |
| Difficulty | Medium |
| Primary Pattern | Difference Array |
| Supporting Patterns | Sweep Line, prefix sums |
| Data Structures | Integer array |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/car-pooling/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `trips=[[2,1,5],[3,3,7]], capacity=4` | `false` | Five passengers share the car from stop 3. |
| `trips=[[2,1,5],[3,5,7]], capacity=3` | `true` | The first group leaves before the second boards. |

### Constraints

- There are 1 through 1000 trips, each a triple. A group's size is 1 through 100.
- `0 ≤ from < to ≤ 1000` and `1 ≤ capacity ≤ 100,000`.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

A trip adds its group to every segment in the half-open range from pickup to drop-off. Record only the changes at its two endpoints.

### 2.2 Pattern Recognition

Overlapping interval loads and a small integer coordinate range favor a difference array over sorting individual events.

### 2.3 Optimal Strategy

Add group size at pickup and subtract it at drop-off. Read the change array in stop order, tracking the resulting occupancy and testing capacity.

### 2.4 Why This Approach?

Effects at the same stop combine into one net change. Every trip contributes two updates rather than one update per traveled segment.

## 3. Interview Explanation

I would model each trip as a half-open interval, because the group is present after its pickup and gone at its drop-off. I can write the load changes at those endpoints instead of marking every stop in the interval. I add the group size to the pickup slot and subtract it from the drop-off slot. Then I scan the stops in order and accumulate the changes. After processing a stop, the running count is the number of passengers on the next segment. Subtracting drop-offs and adding pickups together gives the correct count when both happen at the same stopping point. I return false on the first count above capacity. We only need a table up to stop 1000, so the cost is linear in the trips plus that fixed range.

## 4. Step-by-Step Algorithm

1. Allocate a change slot for every allowed stop.
2. For each trip add its passenger count at pickup and subtract it at drop-off.
3. Sweep all stops, adding the current change to the running occupancy.
4. Return false if occupancy exceeds capacity. Return true after the sweep otherwise.

## 5. Optimal Java Solution

```java
class Solution {
    public boolean carPooling(int[][] trips, int capacity) {
        int[] change = new int[1001];
        for (int[] trip : trips) {
            change[trip[1]] += trip[0];
            change[trip[2]] -= trip[0];
        }
        int passengers = 0;
        for (int delta : change) {
            passengers += delta;
            if (passengers > capacity) {
                return false;
            }
        }
        return true;
    }
}
```

### Code Explanation

The array includes index 1000 because a trip can leave there. The running occupancy is checked with a strict greater-than comparison so exactly full is allowed.

## 6. Detailed Dry Run

### 6.1 Input

`trips=[[2,1,5],[3,3,7],[2,5,8]], capacity=5`.

### 6.2 Initial State

Net changes at stops 1,3,5,7,8 are +2,+3,0,−3,−2. The car starts empty.

### 6.3 Execution Trace

| Stop | Net change | Occupancy afterward |
| --- | --- | --- |
| 1 | +2 | 2 |
| 3 | +3 | 5 |
| 5 | 0 | 5 |
| 7 | −3 | 2 |
| 8 | −2 | 0 |

### 6.4 Final State and Output

Return true. Load never exceeds five.

## 7. Correctness Reasoning

A trip's updates contribute zero before pickup, its group size from pickup through the segment before drop-off, and zero afterward. The prefix sum of the combined changes is therefore the exact load on each segment. The capacity test checks every segment, establishing both directions.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Overlapping overload | `[[2,1,5],[3,3,7]],4` | false | Reject a temporary overload. |
| Transfer stop | `[[2,1,5],[3,5,7]],3` | true | Net change models seats freed first. |
| Full endpoint range | `[[1,0,1000]],1` | true | Include both table endpoints. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

A fixed load affects each point of a range and stops affecting it at the end.

### 9.2 Problem-Solving Mental Model

Convert all interval additions into changes at their endpoints, then reconstruct the loads once.

### 9.3 Key Insight to Remember

Pickup and drop-off are two updates to a half-open load interval.

### 9.4 Common Mistakes and Pitfalls

Subtract at the actual drop-off, combine simultaneous changes, and allow load equal to capacity.

### 9.5 Interviewer Expectations

Explain the prefix invariant and why the coordinate range makes a bounded array practical.

### 9.6 Pattern Transfer

Corporate Flight Bookings (1109) uses a difference array for inclusive range additions.

### 9.7 Memory Hook

Add at pickup, subtract at drop-off, sweep the load.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(t+U).** Record t trips and sweep through U+1 possible stops, with U=1000 fixed by the constraints.

### 10.2 Space Complexity

**O(U) auxiliary.** One net change per stop. **O(1) output.** Return a boolean.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(t+U) | Record t trips and sweep through U+1 possible stops, with U=1000 fixed by the constraints. |
| Auxiliary Space | O(U) | One net change per stop. |
| Output Space | O(1) | Return a boolean. |

## 11. Quick Revision Notes

- Pattern is a bounded difference-array sweep. A group is absent at its drop-off coordinate.
- Time O(t+U). Auxiliary space O(U).
- Add at pickup, subtract at drop-off, sweep the load.

## 12. References

- [LeetCode 1094 — Car Pooling](https://leetcode.com/problems/car-pooling/description/)
