# LeetCode 1552 — Magnetic Force Between Two Balls

## 1. Problem Statement

Place m balls in distinct baskets at the provided positions, at most one ball per basket. The force between a pair is the absolute difference of their positions. Return the largest achievable minimum force among all pairs of placed balls. The solution reorders position.

### Problem Information

| Attribute | Details |
| --- | --- |
| LeetCode Number | 1552 |
| Difficulty | Medium |
| Primary Pattern | Binary Search on Answer |
| Supporting Patterns | Greedy placement, integer radix sorting |
| Data Structures | Primitive position and radix buffers |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/magnetic-force-between-two-balls/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| position = [1,2,3,4,7], m = 3 | 3 | Positions 1,4,7 have nearest gaps three. |
| position = [5,4,3,2,1,1000000000], m = 2 | 999999999 | Place the balls at the two extreme positions. |

### Constraints

- 2 ≤ position.length ≤ 100,000 and all positions are distinct integers in [1,1,000,000,000].
- 2 ≤ m ≤ position.length. Differences of two positions fit int.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

The minimum pair distance after sorting is the minimum gap between adjacent placed balls. For a candidate gap, placing each ball in the earliest legal basket leaves as much space as possible for the rest.

### 2.2 Pattern Recognition

A maximum of a minimum suggests testing a lower bound on every gap. Feasibility is monotone in that minimum, enabling binary search.

### 2.3 Optimal Strategy

Sort positions by four fixed-width radix passes. Search gaps from one through floor(span/(m−1)), using an upper midpoint. Check a gap greedily by taking the first position and repeatedly accepting the earliest position far enough from the previous one.

### 2.4 Why This Approach?

Greedy placements dominate later choices for the same target gap and make testing linear. The search discards half the integer candidates each step.

## 3. Interview Explanation

I would sort the basket positions because the smallest pair distance in an ordered placement is one of its adjacent gaps. Then I ask whether I can fit all m balls with each gap at least a candidate distance. I put the first ball in the earliest basket and every later ball in the first basket far enough from the last placement. Choosing earlier cannot make future placements harder, so this greedily maximizes how many balls fit. A feasible distance means every smaller one works, so I binary search for the largest feasible value. The total span divided by m minus one is an upper bound. I use an upper midpoint so the search progresses when two candidates remain. The feasibility check is linear per step.

## 4. Step-by-Step Algorithm

1. Sort the nonnegative basket coordinates using stable least-significant-byte passes.
2. Initialize low to one and high to the sorted span divided by m−1.
3. Choose the upper midpoint and try placing balls in the earliest positions separated by at least that gap.
4. Set low to the tested gap if feasible, or high to one less than the tested gap otherwise.
5. Return the converged gap.

## 5. Optimal Java Solution

```java
import java.util.Arrays;

class Solution {
    public int maxDistance(int[] position, int m) {
        sort(position);
        int low = 1;
        int high = (position[position.length - 1] - position[0]) / (m - 1);
        while (low < high) {
            int gap = low + (high - low + 1) / 2;
            if (canPlace(position, m, gap)) {
                low = gap;
            } else {
                high = gap - 1;
            }
        }
        return low;
    }

    private boolean canPlace(int[] position, int count, int gap) {
        int last = position[0];
        int placed = 1;
        for (int i = 1; i < position.length; i++) {
            if (position[i] - last >= gap) {
                if (++placed == count) {
                    return true;
                }
                last = position[i];
            }
        }
        return false;
    }

    private void sort(int[] positions) {
        int[] source = positions;
        int[] buffer = new int[source.length];
        int[] offset = new int[256];
        for (int shift = 0; shift < 32; shift += 8) {
            Arrays.fill(offset, 0);
            for (int value : source) {
                offset[(value >>> shift) & 255]++;
            }
            int sum = 0;
            for (int d = 0; d < offset.length; d++) {
                int count = offset[d];
                offset[d] = sum;
                sum += count;
            }
            for (int value : source) {
                buffer[offset[(value >>> shift) & 255]++] = value;
            }
            int[] swap = source;
            source = buffer;
            buffer = swap;
        }
    }
}
```

### Code Explanation

The sort alternates input and scratch arrays over four passes, leaving the result in the input. The feasibility method counts the first placement immediately and can return on placing the last ball.

## 6. Detailed Dry Run

### 6.1 Input

position = [1,2,3,4,7], m = 3.

### 6.2 Initial State

Positions are sorted. low = 1 and high = (7−1)/2 = 3.

### 6.3 Execution Trace

| Bounds | Candidate gap | Greedy placements | Feasible? | Next bounds |
| --- | --- | --- | --- | --- |
| [1,3] | 2 | 1,3,7 | Yes | [2,3] |
| [2,3] | 3 | 1,4,7 | Yes | [3,3] |

### 6.4 Final State and Output

Return 3. The span bound prevents a larger gap for three placed balls.

## 7. Correctness Reasoning

For a given gap, the first greedy placement is no later than the first of any feasible placement. If the kth greedy placement is no later than another kth placement, the other placement's next basket is far enough from the greedy kth one. The earliest legal greedy choice is therefore no later than that next basket. Induction shows the test succeeds whenever any feasible placement exists. Feasibility is preserved by reducing the required gap. The sorted span bounds the sum of m−1 gaps, so the initial interval contains the optimum. Each midpoint update preserves it and the upper midpoint ensures convergence to the largest feasible gap.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Two balls | [1000000000,1], m = 2 | 999999999 | The span itself is optimal. |
| All baskets used | [1,3,4], m = 3 | 1 | The closest pair is forced. |
| Feasibility fails at midpoint | [1,2,3,10], m = 3 | 2 | A large span alone is insufficient. |
| Uniform gaps | [1,4,7], m = 3 | 3 | The span bound is tight. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Look for maximizing a minimum separation together with a greedy feasibility check on sorted positions.

### 9.2 Problem-Solving Mental Model

Turn the optimization into a yes-or-no packing test and prove why earliest placement dominates.

### 9.3 Key Insight to Remember

An earliest legal placement gives the weakest constraint on every future ball.

### 9.4 Common Mistakes and Pitfalls

Search for the greatest feasible gap, use the upper midpoint, and count distinct baskets only.

### 9.5 Interviewer Expectations

Prove greedy feasibility separately from binary search and state how sorting changes the input.

### 9.6 Pattern Transfer

The same earliest-placement decision applies to maximin spacing of routers, sensors, or other items on a line.

### 9.7 Memory Hook

Place greedily early and search the largest gap that fits.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(n log(D+1)).** Sort n fixed-width positions with a fixed number of counting passes. Binary search a gap bounded by D=floor(span/(m−1)), with O(n) per feasibility check.

### 10.2 Space Complexity

**O(n) auxiliary.** One radix buffer and a constant 256-entry counting array. The implementation sorts the input array in place using that buffer. **O(1) output.** Return the greatest feasible minimum force.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
| --- | --- | --- |
| Time Complexity | O(n log(D+1)) | Sort n fixed-width positions with a fixed number of counting passes. Binary search a gap bounded by D=floor(span/(m−1)), with O(n) per feasibility check. |
| Auxiliary Space | O(n) | One radix buffer and a constant 256-entry counting array. The implementation sorts the input array in place using that buffer. |
| Output Space | O(1) | Return the greatest feasible minimum force. |

## 11. Quick Revision Notes

- Pattern: monotone spacing feasibility.
- Sorted adjacent placed gaps determine the minimum.
- Upper midpoint targets the final feasible value.
- O(n log(D+1)) time, O(n) auxiliary space.
- Place greedily early and search the largest gap that fits.

## 12. References

- [LeetCode 1552 — Magnetic Force Between Two Balls](https://leetcode.com/problems/magnetic-force-between-two-balls/description/)
