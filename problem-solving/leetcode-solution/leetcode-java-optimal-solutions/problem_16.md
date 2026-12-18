# LeetCode 16 — 3Sum Closest

## 1. Problem Statement

Choose three different array indices and return the sum of their entries that is closest to target by absolute difference. The input guarantees a unique closest result. This implementation sorts the input array.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 16 |
| Difficulty | Medium |
| Primary Pattern | Two Pointers |
| Supporting Patterns | Sorting; closest-sum elimination |
| Data Structures | Integer array and scalar state |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/3sum-closest/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `[-1,2,1,-4], target=1` | 2 | The triple [−1,1,2] has sum 2. |
| `[0,0,0], target=1` | 0 | There is only one triple. |

### Constraints

- `3 <= nums.length <= 500`, each value is in `[-1000,1000]), and target is in `[-10^4,10^4]).
- Possible sums and absolute differences fit int.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

For each first position, an endpoint below the target cannot improve by keeping the same left value and moving the right value down. The symmetric argument applies to sums above the target.

### 2.2 Pattern Recognition

Three positions and an approximate target become a sorted two-pointer problem after anchoring one value.

### 2.3 Optimal Strategy

Sort the array, hold one anchor at a time, and scan the remaining endpoints inward. Update the closest sum before deciding which pointer to move. Return immediately for an exact sum.

### 2.4 Why This Approach?

Each local comparison discards a family of pairs that cannot improve the just-tested sum. The work is quadratic instead of checking every triple.

## 3. Interview Explanation

I’ll sort the input and fix the first index of a candidate triple. For that anchor, I’ll start the other two pointers at the ends of its suffix. I compute the sum and compare its distance from the target to the best distance so far. If the sum is below the target, every pairing with the same left position and a smaller right value is even farther below, so I can retire the left position. If the sum is above target, the same reasoning retires the right position. An exact hit is optimal, so I return immediately. At most a linear number of pairs are examined for each anchor, giving quadratic total time.

## 4. Step-by-Step Algorithm

1. Sort the array and initialize best from a valid triple.
2. For each possible first index, place two pointers at the edges of its remaining suffix.
3. Compare the resulting sum's absolute gap with the saved gap and update best when smaller.
4. If the sum is exact return it. Otherwise move left on a deficit or right on an excess.
5. Return best after all anchor scans finish.

## 5. Optimal Java Solution

```java
import java.util.Arrays;

class Solution {
    public int threeSumClosest(int[] nums, int target) {
        Arrays.sort(nums);
        int best = nums[0] + nums[1] + nums[2];
        for (int first = 0; first < nums.length - 2; first++) {
            int left = first + 1;
            int right = nums.length - 1;
            while (left < right) {
                int sum = nums[first] + nums[left] + nums[right];
                if (Math.abs(sum - target) < Math.abs(best - target)) {
                    best = sum;
                }
                if (sum < target) {
                    left++;
                } else if (sum > target) {
                    right--;
                } else {
                    return sum;
                }
            }
        }
        return best;
    }
}
```

### Code Explanation

Every candidate uses three increasing indices, and the saved best is a real candidate from the start. The bounds make subtraction and absolute value safe.

## 6. Detailed Dry Run

### 6.1 Input

`nums=[-1,2,1,-4], target=1`.

### 6.2 Initial State

Sorted list `[-4,-1,1,2]`, initial best −4.

### 6.3 Execution Trace

| Anchor | Pair values | Sum | Best after and move |
| --- | --- | --- | --- |
| −4 | −1,2 | −3 | Best −3, move left. |
| −4 | 1,2 | −1 | Best −1, move left and finish. |
| −1 | 1,2 | 2 | Best 2, move right and finish. |

### 6.4 Final State and Output

Return 2, which is one away from the target.

## 7. Correctness Reasoning

With an anchor fixed, a current sum below target is at least as close as any remaining pair with the same left and smaller right. Thus discarding that left after evaluating the sum loses no better candidate. If the sum is above target, pairs using the same right and any larger left cannot improve it. The pointer moves eliminate only already-dominated candidates and continue until all pairs have been considered or ruled out. Testing every anchor and retaining the smallest observed gap gives the globally closest sum.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Single triple | `[0,0,0],1` | 0 | Only one sum is possible. |
| Exact | `[-2,0,2,7],0` | 0 | Stop immediately when found. |
| Target beyond all sums | `[1,2,3,4],100` | 9 | Greatest attainable sum is closest. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

The fixed-size combination and sorted suffix allow monotone comparison to the target.

### 9.2 Problem-Solving Mental Model

After measuring a sum, bound how close all other pairs using one of its endpoints could be.

### 9.3 Key Insight to Remember

A too-low sum only gets worse if the same left endpoint uses a smaller right value.

### 9.4 Common Mistakes and Pitfalls

Discarding before measuring the current gap misses a possible optimum. Returning the distance instead of the sum changes the output.

### 9.5 Interviewer Expectations

Explain directional dominance and the effect of sorting on the distinct-index condition.

### 9.6 Pattern Transfer

LeetCode 15 — 3Sum also scans sorted suffixes, but emits exact distinct tuples rather than tracking an absolute gap.

### 9.7 Memory Hook

Record the gap, then move toward the target.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(n²) worst case.** Sort n values, then run a linear inward scan for each first position.

### 10.2 Space Complexity

**O(n) worst case auxiliary.** The cursor search uses constant state. OpenJDK primitive sorting can allocate a temporary run-merge buffer. **O(1) output.** Return the closest sum itself.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(n²) worst case | Sort n values, then run a linear inward scan for each first position. |
| Auxiliary Space | O(n) worst case | The cursor search uses constant state. OpenJDK primitive sorting can allocate a temporary run-merge buffer. |
| Output Space | O(1) | Return the closest sum itself. |

## 11. Quick Revision Notes

- Pattern and state — anchor plus two suffix pointers.
- Invariant — eliminated endpoint choices cannot improve the measured best.
- Boundary — an exact match is immediately optimal.
- Pitfall — remember the sum, not its gap.
- Time O(n²) worst case. Auxiliary space O(n) worst case.
- Record the gap, then move toward the target.

## 12. References

- [LeetCode 16 — 3Sum Closest](https://leetcode.com/problems/3sum-closest/description/)
- [Oracle Java 21 Arrays documentation](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/Arrays.html)
- [OpenJDK 21 primitive array sorting implementation](https://github.com/openjdk/jdk21u/blob/master/src/java.base/share/classes/java/util/DualPivotQuicksort.java)
