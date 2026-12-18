# LeetCode 452 — Minimum Number of Arrows to Burst Balloons

## 1. Problem Statement

Each balloon occupies a closed horizontal interval [start,end]. An arrow fired vertically at coordinate x bursts every balloon whose interval contains x, including at its endpoints. Return the fewest arrows needed to burst every balloon. The implementation preserves the input row order.

### Problem Information

| Attribute | Details |
| --- | --- |
| LeetCode Number | 452 |
| Difficulty | Medium |
| Primary Pattern | Greedy Algorithms |
| Supporting Patterns | Interval stabbing, signed radix sort |
| Data Structures | Array of interval references, radix buffer |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/minimum-number-of-arrows-to-burst-balloons/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| [[10,16],[2,8],[1,6],[7,12]] | 2 | Arrows at 6 and 12 cover all four. |
| [[1,2],[2,3],[3,4],[4,5]] | 2 | Arrows at 2 and 4 use shared endpoints. |

### Constraints

- 1 ≤ points.length ≤ 100,000, each row has two entries, and −2³¹ ≤ start < end ≤ 2³¹−1.
- The coordinates are signed fixed-width integers. Radix ordering can sort endpoints without comparator arithmetic or a comparison-sort bound.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

The uncovered balloon ending earliest must receive an arrow no farther right than its end. Moving that arrow to the end preserves its ability to cover other uncovered balloons because none ends earlier.

### 2.2 Pattern Recognition

A minimum number of points to hit closed intervals suggests a greedy first-ending interval choice. Signed 32-bit coordinates also support a constant number of stable digit passes.

### 2.3 Optimal Strategy

Stably radix sort the interval references by right endpoint, flipping each sign bit for an unsigned key. Place the first arrow at the smallest end. For each later balloon, add an arrow at its end only if its start is greater than the last arrow.

### 2.4 Why This Approach?

The earliest finishing interval forces a choice, and moving a feasible arrow to that endpoint covers at least the same remaining intervals. Radix sorting implements the ordered scan in linear time for the given word size.

## 3. Interview Explanation

I would sort balloons by their right endpoint. The first uncovered balloon forces me to use an arrow somewhere inside it. I can put that arrow at its right endpoint, because every other uncovered balloon ends at that coordinate or later. Any of those balloons already hit by an earlier point inside the first balloon still starts before the right endpoint, so moving the arrow there preserves its coverage. Then I scan the later balloons and only shoot again when a start is strictly greater than the last arrow. Equality already counts as coverage. To use the fixed signed integer bounds, I sort a copy of the references with four stable byte passes and flip the sign bit in the sort key. The scan and sort then take linear time.

## 4. Step-by-Step Algorithm

1. Clone the interval reference array and stably radix sort ascending by the signed right endpoint.
2. Shoot an arrow at the smallest right endpoint and initialize the count to one.
3. For every subsequent interval, compare its start with the last arrow coordinate.
4. If its start is greater, shoot another arrow at that interval's end and increment the count.
5. Return the count after all balloons have been processed.

## 5. Optimal Java Solution

```java
import java.util.Arrays;

class Solution {
    public int findMinArrowShots(int[][] points) {
        int[][] sorted = sortByEnd(points);
        int coordinate = sorted[0][1];
        int arrows = 1;
        for (int i = 1; i < sorted.length; i++) {
            if (sorted[i][0] > coordinate) {
                coordinate = sorted[i][1];
                arrows++;
            }
        }
        return arrows;
    }

    private int[][] sortByEnd(int[][] points) {
        int[][] source = points.clone();
        int[][] buffer = new int[points.length][];
        int[] offset = new int[256];
        for (int shift = 0; shift < Integer.SIZE; shift += 8) {
            Arrays.fill(offset, 0);
            for (int[] interval : source) {
                offset[digit(interval[1], shift)]++;
            }
            int start = 0;
            for (int i = 0; i < offset.length; i++) {
                int count = offset[i];
                offset[i] = start;
                start += count;
            }
            for (int[] interval : source) {
                buffer[offset[digit(interval[1], shift)]++] = interval;
            }
            int[][] swap = source;
            source = buffer;
            buffer = swap;
        }
        return source;
    }

    private int digit(int end, int shift) {
        return ((end ^ Integer.MIN_VALUE) >>> shift) & 0xFF;
    }
}
```

### Code Explanation

Flipping Integer.MIN_VALUE maps signed integer order to unsigned key order. Each 8-bit counting pass uses an exclusive prefix of counts as destination offsets. A stable pass preserves prior lower-byte ordering.

## 6. Detailed Dry Run

### 6.1 Input

points = [[10,16],[2,8],[1,6],[7,12]].

### 6.2 Initial State

The sorted intervals are [[1,6],[2,8],[7,12],[10,16]]. The initial arrow is at 6 and the count is one.

### 6.3 Execution Trace

| Interval | Start versus last arrow | Action | Arrow coordinate | Count |
| --- | --- | --- | --- | --- |
| [1,6] | Initialization | Shoot | 6 | 1 |
| [2,8] | 2≤6 | Covered | 6 | 1 |
| [7,12] | 7>6 | Shoot | 12 | 2 |
| [10,16] | 10≤12 | Covered | 12 | 2 |

### 6.4 Final State and Output

Return 2. The chosen coordinates 6 and 12 hit every interval.

## 7. Correctness Reasoning

For the earliest-ending uncovered interval [l,r], some arrow in an optimal solution lies at x within it. Any remaining interval hit by x has start at most x≤r and end at least r, so moving that arrow to r preserves coverage of all those intervals. This commits a greedy choice without increasing the optimum. In sorted order, later ends are at least the latest arrow, so a later interval is covered by that arrow exactly when its start is at most the arrow. If its start exceeds the latest arrow, all earlier arrows also miss it. Induction gives the minimum total number. Stable byte passes sort by the complete sign-flipped key, matching ascending signed endpoint order.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| One balloon | [[-1,1]] | 1 | At least one shot. |
| Touching | [[1,2],[2,3]] | 1 | Closed endpoints share the arrow. |
| Disjoint extremes | [[−2147483648,−2147483647],[2147483646,2147483647]] | 2 | Full signed coordinate ordering. |
| All overlap | [[1,6],[2,5],[3,4]] | 1 | Earliest end hits all. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Look for closed intervals and the fewest coordinates that hit each interval.

### 9.2 Problem-Solving Mental Model

Commit the arrow forced by the earliest-ending uncovered interval and exchange its position to the farthest useful coordinate.

### 9.3 Key Insight to Remember

An arrow at the earliest end preserves any remaining intervals hit by a point to its left within the same balloon.

### 9.4 Common Mistakes and Pitfalls

Treat endpoint equality as covered and account for signed integer sort order.

### 9.5 Interviewer Expectations

State the exchange argument and explain why later covered intervals need no additional arrow.

### 9.6 Pattern Transfer

The same earliest-end greedy rule solves stabbing closed intervals with the minimum number of points.

### 9.7 Memory Hook

Shoot at the first uncovered balloon's right edge.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**Θ(n) for fixed 32-bit coordinates.** Four radix passes each process n rows and 256 buckets. The greedy scan processes n rows once.

### 10.2 Space Complexity

**O(n) auxiliary.** One copied interval-reference array and one radix buffer preserve the caller's ordering. Counting buckets have constant size. **O(1) output.** Return the minimum number of arrows.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
| --- | --- | --- |
| Time Complexity | Θ(n) for fixed 32-bit coordinates | Four radix passes each process n rows and 256 buckets. The greedy scan processes n rows once. |
| Auxiliary Space | O(n) | One copied interval-reference array and one radix buffer preserve the caller's ordering. Counting buckets have constant size. |
| Output Space | O(1) | Return the minimum number of arrows. |

## 11. Quick Revision Notes

- Pattern: earliest-end interval stabbing.
- Closed intervals let adjacent balloons share an endpoint shot.
- Four stable signed-byte passes order the endpoints.
- Θ(n) for fixed 32-bit coordinates time, O(n) auxiliary space.
- Shoot at the first uncovered balloon's right edge.

## 12. References

- [LeetCode 452 — Minimum Number of Arrows to Burst Balloons](https://leetcode.com/problems/minimum-number-of-arrows-to-burst-balloons/description/)
