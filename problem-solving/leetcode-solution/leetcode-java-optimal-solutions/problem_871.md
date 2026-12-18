# LeetCode 871 — Minimum Number of Refueling Stops

## 1. Problem Statement

Drive from position zero to target with an initial amount of fuel. One unit of distance consumes one unit of fuel. Each listed station is at a position before target and can transfer all of its available fuel to an unbounded tank. Reaching a station or target with zero remaining fuel is allowed. Return the minimum number of stops needed, or −1 when the target cannot be reached.

### Problem Information

| Attribute | Details |
| --- | --- |
| LeetCode Number | 871 |
| Difficulty | Hard |
| Primary Pattern | Greedy Algorithms |
| Supporting Patterns | Max heap, deferred choices |
| Data Structures | PriorityQueue of reachable fuel amounts |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/minimum-number-of-refueling-stops/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| target=100, startFuel=10, stations=[[10,60],[20,30],[30,30],[60,40]] | 2 | Stop at 10 and 60, reaching beyond target. |
| target=100, startFuel=1, stations=[[10,100]] | −1 | The first station is out of reach. |

### Constraints

- 1 ≤ target,startFuel ≤ 1,000,000,000. There are at most 500 stations, possibly none.
- Station positions are positive and strictly increasing below target, with positive fuel below 1,000,000,000.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

With an unlimited tank, selecting a station can be deferred until more distance is needed. Among all stations already within reach, the one offering the most fuel extends reach the farthest for one stop.

### 2.2 Pattern Recognition

This is minimum count with cumulative resource gains and delayed choice. A max heap efficiently selects the strongest opportunity when stuck.

### 2.3 Optimal Strategy

Maintain the furthest reachable coordinate given the selected stops. Admit all stations at or before it into a max heap. If the target remains beyond reach, consume the largest fuel offer and repeat. Return −1 when no available stop can extend the reach.

### 2.4 Why This Approach?

The station pointer advances monotonically and each greedy stop buys the greatest available extension. A long reach safely accumulates large fuel amounts.

## 3. Interview Explanation

I would keep the farthest coordinate I can reach using the stops chosen so far. Any station at or before that point is a candidate, but I do not need to commit to stopping there immediately. I add its fuel amount to a max-heap. If the target is past my reach, I must choose another stop, and taking the largest available fuel moves the reachable point the farthest for one stop. This is safe because any reachable station can be inserted into the physical route in its proper position, and extra fuel never removes an option. I then admit the stations that newly become reachable. If the heap is empty while I still fall short, the trip is impossible. The algorithm uses a logarithmic heap operation per station.

## 4. Step-by-Step Algorithm

1. Initialize reach to startFuel and the next station index and stop count to zero.
2. While target exceeds reach, insert all not-yet-admitted stations with position≤reach into a max heap.
3. Return −1 if the heap is empty.
4. Otherwise pop its largest fuel amount, increase reach, and increment the stop count.
5. Return the count once target lies within reach.

## 5. Optimal Java Solution

```java
import java.util.Comparator;
import java.util.PriorityQueue;

class Solution {
    public int minRefuelStops(int target, int startFuel, int[][] stations) {
        PriorityQueue<Integer> available = new PriorityQueue<>(Comparator.reverseOrder());
        long reach = startFuel;
        int next = 0;
        int stops = 0;
        while (reach < target) {
            while (next < stations.length && stations[next][0] <= reach) {
                available.add(stations[next++][1]);
            }
            if (available.isEmpty()) {
                return -1;
            }
            reach += available.remove();
            stops++;
        }
        return stops;
    }
}
```

### Code Explanation

The array order makes station admission one-way. The Long-sized reach models total distance available from coordinate zero, rather than explicitly subtracting each segment's consumption.

## 6. Detailed Dry Run

### 6.1 Input

target=100, startFuel=10, stations=[[10,60],[20,30],[30,30],[60,40]].

### 6.2 Initial State

Reach is 10, the heap is empty, and there are no chosen stops.

### 6.3 Execution Trace

| Reach before | Newly admitted fuels | Largest fuel chosen | Reach after | Stops |
| --- | --- | --- | --- | --- |
| 10 | 60 | 60 | 70 | 1 |
| 70 | 30,30,40 | 40 | 110 | 2 |

### 6.4 Final State and Output

Return 2. The selected stations can be visited in increasing physical order.

## 7. Correctness Reasoning

A station within the current reach can be inserted into the current physical route in sorted position order, because the route without that stop can already reach its position. Picking it only increases later fuel. If the target is not reachable yet, any feasible completion must first extend the set with some unselected station within current reach. Let g be the available station with greatest fuel. If an optimal continuation already uses g, it can select it first by the insertion argument, and then every earlier contemplated choice remains reachable. Otherwise replacing its first selected station by g costs one stop and reaches at least as far for all subsequent choices. Thus one optimal completion starts with the greedy choice. Repeating proves the minimum count, and the empty heap case makes any continuation impossible.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Already reaches target | target 10, startFuel 10, no stations | 0 | No stop needed. |
| Station at exact reach | target 10, startFuel 5, [[5,5]] | 1 | Zero fuel on arrival is allowed. |
| Unreachable first station | target 100, startFuel 1, [[10,100]] | −1 | Heap remains empty. |
| Defer low-value stops | target 100, startFuel 10, [[10,60],[20,30],[30,30],[60,40]] | 2 | Large reachable offer wins. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Look for using fewest refueling actions when earlier opportunities may be selected only as needed.

### 9.2 Problem-Solving Mental Model

Measure cumulative reach instead of current position and postpone purchases while the target is within reach.

### 9.3 Key Insight to Remember

Maximum fuel among already reachable stations is the strongest one-stop extension.

### 9.4 Common Mistakes and Pitfalls

Include stations at equal reach, allow reaching target with zero fuel, and use a max heap.

### 9.5 Interviewer Expectations

Explain the deferred choice and show how it can be realized as a valid physical route.

### 9.6 Pattern Transfer

A max heap works for other minimum-action journeys where previously available resources can be collected retroactively in a feasible ordering.

### 9.7 Memory Hook

When reach falls short, take the biggest reachable refill.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(s log(s+1)).** Each of s stations is admitted at most once and polled at most once from the heap.

### 10.2 Space Complexity

**O(s) auxiliary.** Store the fuel values of all reached but unselected stations. **O(1) output.** Return the minimum stops or −1.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
| --- | --- | --- |
| Time Complexity | O(s log(s+1)) | Each of s stations is admitted at most once and polled at most once from the heap. |
| Auxiliary Space | O(s) | Store the fuel values of all reached but unselected stations. |
| Output Space | O(1) | Return the minimum stops or −1. |

## 11. Quick Revision Notes

- Pattern: deferred greedy refueling.
- Admit stations at or before reachable distance.
- Stop when target is reachable or there is no eligible fuel.
- O(s log(s+1)) time, O(s) auxiliary space.
- When reach falls short, take the biggest reachable refill.

## 12. References

- [LeetCode 871 — Minimum Number of Refueling Stops](https://leetcode.com/problems/minimum-number-of-refueling-stops/description/)
