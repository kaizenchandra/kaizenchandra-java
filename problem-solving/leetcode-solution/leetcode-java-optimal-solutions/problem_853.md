# LeetCode 853 — Car Fleet

## 1. Problem Statement

Cars start at distinct positions before target and drive toward it at given positive speeds. Cars cannot overtake, and a car that catches the fleet in front joins it. Merging exactly at target also counts. Return the number of fleets that reach target. The input arrays remain unchanged.

### Problem Information

| Attribute | Details |
| --- | --- |
| LeetCode Number | 853 |
| Difficulty | Medium |
| Primary Pattern | Greedy Algorithms |
| Supporting Patterns | Ordered scanning, rational comparisons, radix sorting |
| Data Structures | Primitive packed cars and radix buffer |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/car-fleet/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| target = 12, position = [10,8,0,5,3], speed = [2,4,1,1,3] | 3 | Cars at 10 and 8 merge, cars at 5 and 3 merge, and the car at 0 remains separate. |
| target = 10, position = [3], speed = [3] | 1 | A single car is one fleet. |

### Constraints

- 1 ≤ n = position.length = speed.length ≤ 100,000, and 1 ≤ target ≤ 1,000,000.
- Positions are unique and in [0,target−1]. Speeds lie in [1,1,000,000].

## 2. Optimal Solution Approach

### 2.1 Core Intuition

Process cars closest to target first. If a following car's free travel time is no larger than the nearest fleet's arrival time, it catches that fleet by the target. Otherwise it is a new fleet.

### 2.2 Pattern Recognition

No passing establishes one-dimensional processing order. A resulting fleet acts as a single arrival-time barrier for all cars farther behind.

### 2.3 Optimal Strategy

Pack each position and speed into a long and radix sort by position. Traverse in descending position. Compare the current distance/speed fraction with the last fleet's fraction using cross multiplication. Start a fleet only when the current time is strictly larger.

### 2.4 Why This Approach?

The sweep needs a single nearest-fleet time because all farther fleets are blocked by that one. Cross products are exact even when two arrival times are equal.

## 3. Interview Explanation

I would sort the cars by where they start, then scan from the closest car to the target backward. Each car has a time it would take if nothing blocked it. I compare that time against the arrival time of the fleet immediately ahead. If the car's time is earlier or equal, it must catch that fleet by the destination, so the fleet count stays the same. If its time is later, it cannot catch up and it becomes the new closest fleet for cars behind it. I only keep that fleet's arrival time. I compare the fractions with long cross products so equality is exact. The coordinates fit in twenty bits, which lets me order the packed cars with three stable byte passes.

## 4. Step-by-Step Algorithm

1. Pack each car's position in the upper bits and its speed in the lower bits of a long.
2. Radix sort the packed cars by their nonnegative position.
3. Start with zero fleets and a time reference of zero.
4. Scan from the largest position down, computing each car's remaining distance and speed.
5. If its arrival fraction is strictly larger than the nearest fleet time, increment the count and replace the time. Otherwise merge it conceptually.

## 5. Optimal Java Solution

```java
import java.util.Arrays;

class Solution {
    public int carFleet(int target, int[] position, int[] speed) {
        long[] cars = new long[position.length];
        for (int i = 0; i < position.length; i++) {
            cars[i] = ((long) position[i] << 32) | speed[i];
        }
        cars = sortByPosition(cars);
        int fleets = 0;
        int fleetDistance = 0;
        int fleetSpeed = 1;
        for (int i = cars.length - 1; i >= 0; i--) {
            int distance = target - (int) (cars[i] >>> 32);
            int velocity = (int) cars[i];
            if ((long) distance * fleetSpeed > (long) fleetDistance * velocity) {
                fleets++;
                fleetDistance = distance;
                fleetSpeed = velocity;
            }
        }
        return fleets;
    }

    private long[] sortByPosition(long[] source) {
        long[] buffer = new long[source.length];
        int[] offset = new int[256];
        for (int shift = 32; shift < 56; shift += 8) {
            Arrays.fill(offset, 0);
            for (long car : source) {
                offset[(int) (car >>> shift) & 255]++;
            }
            int start = 0;
            for (int value = 0; value < offset.length; value++) {
                int count = offset[value];
                offset[value] = start;
                start += count;
            }
            for (long car : source) {
                buffer[offset[(int) (car >>> shift) & 255]++] = car;
            }
            long[] swap = source;
            source = buffer;
            buffer = swap;
        }
        return source;
    }
}
```

### Code Explanation

Products use long and are at most 10¹². Position's 20-bit range fits in the three radix bytes. Speed stays with its position during every stable placement.

## 6. Detailed Dry Run

### 6.1 Input

target = 12, position = [10,8,0,5,3], speed = [2,4,1,1,3].

### 6.2 Initial State

The processed order is positions 10,8,5,3,0. The fleet time starts at 0/1.

### 6.3 Execution Trace

| Position and speed | Unblocked time | Nearest fleet time before | Decision | Fleet count |
| --- | --- | --- | --- | --- |
| 10 and 2 | 2/2=1 | 0 | New fleet | 1 |
| 8 and 4 | 4/4=1 | 1 | Merge at target | 1 |
| 5 and 1 | 7/1=7 | 1 | New fleet | 2 |
| 3 and 3 | 9/3=3 | 7 | Merge | 2 |
| 0 and 1 | 12/1=12 | 7 | New fleet | 3 |

### 6.4 Final State and Output

Return 3. The nearest last fleet arrives at time 12.

## 7. Correctness Reasoning

Assume fleets for cars ahead have already been determined. A car cannot reach any farther fleet without meeting the nearest one first. If its free arrival time is at most the nearest fleet's arrival, the initially trailing car must meet the fleet no later than target, since its free trajectory is at least at target by the fleet's arrival. Upon catching up it does not delay the leading fleet, because at first contact the trailing car has arrived at that position no later than its free trajectory permits and cannot be slower than the fleet's forward motion at contact. If the car's free arrival time is greater, that fleet has already reached target before the car can and no catch occurs. This preserves the fleet invariant at each step. Equality is confirmed by exact cross multiplication and merges by contract.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Singleton | target 10, positions [3], speeds [3] | 1 | First positive time starts a fleet. |
| Catch at target | target 12, positions [10,8], speeds [2,4] | 1 | Equality merges. |
| Equal speeds | target 10, positions [0,2,4], speeds [1,1,1] | 3 | Trailing cars cannot catch up. |
| All merge | target 100, positions [0,2,4], speeds [4,2,1] | 1 | A following car may join a fleet that already merged. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Look for no overtaking, known starting order after sorting, and lexically simple arrival-time comparisons.

### 9.2 Problem-Solving Mental Model

Fix the behavior of cars ahead first and ask whether the next trailing car can reach their closest fleet by the destination.

### 9.3 Key Insight to Remember

Fleet times are strict record highs when scanning cars from front to back.

### 9.4 Common Mistakes and Pitfalls

Keep position and speed paired, merge equal arrival times, and widen before multiplying.

### 9.5 Interviewer Expectations

Explain the no-passing invariant and why a scalar nearest-fleet time replaces storing every fleet.

### 9.6 Pattern Transfer

The same approach applies to monotone grouping of ordered trajectories when the nearest group determines whether a trailing item catches up.

### 9.7 Memory Hook

Scan from the front and count strictly later times.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**Θ(n) for the fixed coordinate width.** Three stable byte passes sort n cars by position. The reverse sweep considers every car once.

### 10.2 Space Complexity

**O(n) auxiliary.** Packed car keys and one scratch array use linear space. Counting buckets have fixed size. **O(1) output.** Return the number of fleets.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
| --- | --- | --- |
| Time Complexity | Θ(n) for the fixed coordinate width | Three stable byte passes sort n cars by position. The reverse sweep considers every car once. |
| Auxiliary Space | O(n) | Packed car keys and one scratch array use linear space. Counting buckets have fixed size. |
| Output Space | O(1) | Return the number of fleets. |

## 11. Quick Revision Notes

- Pattern: ordered greedy fleet formation.
- Compare arrival fractions exactly with long cross products.
- Equal times join the same fleet at target.
- Θ(n) for the fixed coordinate width time, O(n) auxiliary space.
- Scan from the front and count strictly later times.

## 12. References

- [LeetCode 853 — Car Fleet](https://leetcode.com/problems/car-fleet/description/)
