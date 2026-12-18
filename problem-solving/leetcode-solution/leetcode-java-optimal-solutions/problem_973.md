# LeetCode 973 — K Closest Points to Origin

## 1. Problem Statement

Given points `[x,y]` and k, return the k points closest to the origin by Euclidean distance. Return them in any order. The result's point selection is guaranteed unique up to order. This implementation leaves input ordering and coordinates unchanged.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 973 |
| Difficulty | Medium |
| Primary Pattern | Binary Search on Answer |
| Supporting Patterns | Order statistics, geometry |
| Data Structures | Integer distance threshold |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/k-closest-points-to-origin/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `points=[[1,3],[-2,2]], k=1` | `[[-2,2]]` | Squared distances are 10 and 8. |
| `points=[[3,3],[5,-1],[-2,4]], k=2` | `[[3,3],[-2,4]]` | Their squared distances are 18 and 20, below 26. |

### Constraints

- `1 ≤ k ≤ points.length ≤ 10,000` and `−10,000 ≤ x,y ≤ 10,000`.
- Squared distance lies in `[0,200,000,000]` and fits int.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

Squaring preserves order for nonnegative distances. The kth smallest squared distance is the first integer threshold that includes at least k points.

### 2.2 Pattern Recognition

A kth selection in a known, small integer range gives a monotone decision predicate. Since output order is free, there is no need to sort each point.

### 2.3 Optimal Strategy

Find the maximum squared distance and binary search the least threshold passing the count test. Collect points strictly below it, then fill remaining slots from those exactly on it.

### 2.4 Why This Approach?

The bound gives at most 28 deterministic threshold scans regardless of point ordering. For the fixed coordinate domain, that is linear worst-case time in n, with constant auxiliary storage.

## 3. Interview Explanation

I would compare squared distances. They have the same ordering as actual distances, and the coordinate bounds make the squared values safe as integers. To find the kth smallest one, I ask whether at least k points have squared distance at most a trial threshold. If a threshold succeeds, any larger one also succeeds, so I can binary search for the smallest successful value. I start from zero and the maximum observed distance. After finding the cutoff, I collect everything strictly below it and then take enough equal-distance points to reach k. This avoids changing the input and uses no heap or sorting buffer. The distance range gives at most 28 passes of the count loop. It is O(n log(D+2)) for a parameterized maximum distance D and constant auxiliary space.

## 4. Step-by-Step Algorithm

1. Scan all points to find the largest squared distance.
2. While the threshold interval contains multiple integers, count points at or below its midpoint.
3. If at least k points qualify, include the midpoint as the new upper bound. Otherwise exclude it and all smaller values.
4. Collect all strictly smaller distances and append equal distances until k rows have been collected.
5. Return the array of point references.

## 5. Optimal Java Solution

```java
class Solution {
    public int[][] kClosest(int[][] points, int k) {
        int low = 0;
        int high = 0;
        for (int[] point : points) {
            high = Math.max(high, distanceSquared(point));
        }
        while (low < high) {
            int middle = low + (high - low) / 2;
            int count = 0;
            for (int[] point : points) {
                if (distanceSquared(point) <= middle) {
                    count++;
                }
            }
            if (count >= k) {
                high = middle;
            } else {
                low = middle + 1;
            }
        }

        int[][] result = new int[k][];
        int size = 0;
        for (int[] point : points) {
            if (distanceSquared(point) < low) {
                result[size++] = point;
            }
        }
        for (int[] point : points) {
            if (size == k) {
                break;
            }
            if (distanceSquared(point) == low) {
                result[size++] = point;
            }
        }
        return result;
    }

    private int distanceSquared(int[] point) {
        return point[0] * point[0] + point[1] * point[1];
    }
}
```

### Code Explanation

`low` and `high` enclose the first feasible threshold. A scalar distance helper performs two bounded multiplications and one addition. The second collection pass handles cutoff ties without risking displacement of a strictly nearer point.

## 6. Detailed Dry Run

### 6.1 Input

`points=[[1,1],[2,0],[0,3],[0,0]], k=2`. Squared distances are 2,4,9,0.

### 6.2 Initial State

The search interval is `[0,9]`.

### 6.3 Execution Trace

| Low | High | Mid | Count at most mid | Next interval |
| --- | --- | --- | --- | --- |
| 0 | 9 | 4 | 3 | [0,4] |
| 0 | 4 | 2 | 2 | [0,2] |
| 0 | 2 | 1 | 1 | [2,2] |

### 6.4 Final State and Output

The cutoff is 2. The algorithm first takes `[0,0]` and then `[1,1]`.

## 7. Correctness Reasoning

The number of qualifying points is nondecreasing in the threshold. Binary search preserves the first threshold that includes k or more, and a single remaining threshold is therefore the kth distance. Fewer than k points are strictly below it and at least k are at or below it. The two collection passes select exactly k and include every strictly closer point before any tied distance.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Origin included | `[[0,0],[1,1]], 1` | `[[0,0]]` | Cutoff may be zero. |
| All selected with ties | `[[1,0],[0,-1]], 2` | `[[1,0],[0,-1]]` | Equal distances remain grouped by rank eligibility. |
| Maximum coordinates | `[[10000,10000],[9999,10000]], 1` | `[[9999,10000]]` | Squared arithmetic fits int. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Find a rank by counting against an integer threshold for which feasibility is monotone.

### 9.2 Problem-Solving Mental Model

Ask whether you need ordered output or just the cutoff. Use squared distances to stay in an exact integer domain.

### 9.3 Key Insight to Remember

The kth squared distance is the first threshold admitting at least k points.

### 9.4 Common Mistakes and Pitfalls

Use inclusive comparisons in the predicate and strictly below first when collecting. Avoid unnecessary square roots.

### 9.5 Interviewer Expectations

Explain the monotonicity, bounded arithmetic, and time-space tradeoff of repeated scans.

### 9.6 Pattern Transfer

Kth Smallest Element in a Sorted Matrix (378) uses the same cutoff predicate with a faster matrix counting sweep.

### 9.7 Memory Hook

Binary search the cutoff, then take the closest groups.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(n log(D + 2) + k).** For n points and maximum squared distance D, each threshold counts n points and cuts the remaining integer range in half. D ≤ 200,000,000, so at most 28 count passes follow the initial maximum scan.

### 10.2 Space Complexity

**O(1) auxiliary.** Counting thresholds needs only scalar state; point coordinates are unchanged. **O(k) output.** The result array holds k coordinate row references.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(n log(D + 2) + k) | For n points and maximum squared distance D, each threshold counts n points and cuts the remaining integer range in half. D ≤ 200,000,000, so at most 28 count passes follow the initial maximum scan. |
| Auxiliary Space | O(1) | Counting thresholds needs only scalar state; point coordinates are unchanged. |
| Output Space | O(k) | The result array holds k coordinate row references. |

## 11. Quick Revision Notes

- Pattern: binary search on a distance threshold.
- Predicate: at least k points are within the threshold.
- Collect strictly closer points before cutoff ties.
- Bounds: O(n log(D+2)+k) time and O(1) auxiliary space.
- Hook: search the kth squared distance.
- Time O(n log(D + 2) + k). Auxiliary space O(1).
- Binary search the cutoff, then take the closest groups.

## 12. References

- [LeetCode 973 — K Closest Points to Origin](https://leetcode.com/problems/k-closest-points-to-origin/description/)
