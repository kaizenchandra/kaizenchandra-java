# LeetCode 18 — 4Sum

## 1. Problem Statement

Return all distinct value quadruplets taken from four different indices of `nums` whose sum is `target`. Repeated values can participate when there are enough distinct positions. The order of quadruplets and of entries within them is unrestricted. This implementation sorts and mutates the input.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 18 |
| Difficulty | Medium |
| Primary Pattern | Two Pointers |
| Supporting Patterns | Sorting; duplicate elimination |
| Data Structures | Integer array and result lists |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/4sum/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `[1,0,-1,0,-2,2], target=0` | `[[-2,-1,1,2],[-2,0,0,2],[-1,0,0,1]]` | The zero pair can be combined with either −2 and 2 or −1 and 1. |
| `[2,2,2,2,2], target=8` | `[[2,2,2,2]]` | Different index choices yield the same values. |

### Constraints

- `1 <= nums.length <= 200`. Fewer than four positions produce no answers.
- Each value and the target lie between `-10^9` and `10^9`. A four-value total can exceed int.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

After fixing two values, the remaining pair is a sorted two-sum problem. Monotone endpoint changes let the scan discard a full group of pairs at each step.

### 2.2 Pattern Recognition

The task needs unique value combinations rather than all index combinations. Sorting enables duplicate skipping and safe directional moves for the remaining pair.

### 2.3 Optimal Strategy

Sort the array, fix two anchor indices in increasing order, and scan strictly later positions from both ends. Skip repeated anchors and skip repeated endpoint values after each hit.

### 2.4 Why This Approach?

In a dense range −M through M, choose one value from each of three disjoint negative subranges within −M/4 through −1, each of size Θ(M). The corresponding positive fourth value lies in the range and makes the sum zero. This gives Θ(n³) distinct outputs as the range grows and fits the stated value bounds. Two pointers achieve the corresponding cubic scan without constructing a quadratic index-pair table.

## 3. Interview Explanation

I'll sort the array first so equal values are adjacent and I can reason about sums using order. Then I'll fix the first two values of a quadruplet. The remaining task is to find two values from the suffix. I put a pointer at each end and compute the sum using long arithmetic. If the total is too small, the current left value couldn't work with any smaller right value, so I move left forward. If it's too large I move right backward. On a match I emit the result and skip copies of both endpoints, and I also skip duplicate anchors within their loops. The algorithm takes cubic time in the worst case plus the space for the results and the sorter.

## 4. Step-by-Step Algorithm

1. Sort the input and create an empty result.
2. Iterate the first and second anchors while leaving two positions for the tail. Skip duplicates within each anchor's allowed range.
3. For each pair of anchors, initialize left immediately after the second and right at the last index.
4. Compare the widened sum to target. Move left on a low total or right on a high total.
5. On equality, append the four values and advance past both matched endpoint values. Stop the scan when the pointers meet. Return all results.

## 5. Optimal Java Solution

```java
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

class Solution {
    public List<List<Integer>> fourSum(int[] nums, int target) {
        Arrays.sort(nums);
        List<List<Integer>> result = new ArrayList<>();
        int n = nums.length;

        for (int first = 0; first < n - 3; first++) {
            if (first > 0 && nums[first] == nums[first - 1]) {
                continue;
            }
            for (int second = first + 1; second < n - 2; second++) {
                if (second > first + 1 && nums[second] == nums[second - 1]) {
                    continue;
                }

                int left = second + 1;
                int right = n - 1;
                while (left < right) {
                    long sum = (long) nums[first] + nums[second] + nums[left] + nums[right];
                    if (sum < target) {
                        left++;
                    } else if (sum > target) {
                        right--;
                    } else {
                        int leftValue = nums[left];
                        int rightValue = nums[right];
                        result.add(List.of(nums[first], nums[second], leftValue, rightValue));
                        while (left < right && nums[left] == leftValue) {
                            left++;
                        }
                        while (left < right && nums[right] == rightValue) {
                            right--;
                        }
                    }
                }
            }
        }
        return result;
    }
}
```

### Code Explanation

Casting the first term to long widens the entire addition chain. The second anchor's duplicate check begins after the earliest allowable second index, so two equal anchors remain possible.

## 6. Detailed Dry Run

### 6.1 Input

`nums = [-2,-1,0,0,1,2]`, `target = 0`.

### 6.2 Initial State

The input is already sorted. The output list is empty.

### 6.3 Execution Trace

| Anchors | Tail probes in order | Decision sequence |
| --- | --- | --- |
| -2,-1 | (0,2)→-1; (0,2)→-1; (1,2)→0 | Advance left twice, then emit `[-2,-1,1,2]`. |
| -2,0 | (0,2)→0 | Emit `[-2,0,0,2]`, then end. |
| -2,0 at next index | — | Skip repeated second anchor. |
| -1,0 | (0,2)→1; (0,1)→0 | Decrement right, then emit `[-1,0,0,1]`. |
| -1,0 at next index | — | Skip repeated second anchor. |
| 0,0 | (1,2)→3 | Decrement right and end. |

### 6.4 Final State and Output

Return the three emitted quadruplets, each with different index positions and zero total.

## 7. Correctness Reasoning

For fixed anchors, a low sum with the largest remaining right value rules out all pairs using that left position. A high sum with the smallest remaining left value likewise rules out the current right position. After a match, any other copies of either endpoint can only recreate the same value pair for that anchor, so skipping them preserves distinct answers. Choosing the earliest index for each value in each anchor loop leaves at least as many suffix occurrences as any later duplicate. Thus every valid sorted value tuple remains available, and no tuple can be emitted twice.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Small input | `[1,2,3],6` | `[]` | Four positions are required. |
| All equal | `[2,2,2,2,2],8` | `[[2,2,2,2]]` | Keep necessary repeated values without duplicate results. |
| Overflow trap | `[1000000000,1000000000,1000000000,1000000000],-294967296` | `[]` | The wrong signed int sum could equal target. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Fixed-size value tuples, an exact target, distinct positions, and uniqueness call for sorted anchors with a two-pointer finish.

### 9.2 Problem-Solving Mental Model

After fixing two positions, ask which whole batch of candidate pairs is dominated by a failed endpoint probe.

### 9.3 Key Insight to Remember

The same two-sum elimination works once the anchors are fixed.

### 9.4 Common Mistakes and Pitfalls

Casting an already-added int sum to long comes too late. Deduplicating the source array loses valid tuples such as four equal values.

### 9.5 Interviewer Expectations

Explain duplicate handling at all three levels and justify using long for intermediate totals.

### 9.6 Pattern Transfer

LeetCode 15 — 3Sum uses one anchor with the same sorted two-pointer suffix scan.

### 9.7 Memory Hook

Fix two anchors and squeeze the remaining pair.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(n³) worst case.** Sort n values, then consider O(n²) pairs of anchors and scan the remaining suffix in O(n) per pair. Emitting each of q quadruplets uses constant work.

### 10.2 Space Complexity

**O(n) worst case auxiliary.** The scan uses constant state. The OpenJDK 21 primitive sorter can allocate a temporary run-merge buffer. **O(q) output.** Each of q quadruplets contains four values.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(n³) worst case | Sort n values, then consider O(n²) pairs of anchors and scan the remaining suffix in O(n) per pair. Emitting each of q quadruplets uses constant work. |
| Auxiliary Space | O(n) worst case | The scan uses constant state. The OpenJDK 21 primitive sorter can allocate a temporary run-merge buffer. |
| Output Space | O(q) | Each of q quadruplets contains four values. |

## 11. Quick Revision Notes

- Pattern and state — sorted anchor pairs and inward pointers.
- Invariant — each removed endpoint is impossible or would repeat an emitted tuple.
- Boundary — four indices are needed even for an all-equal tuple.
- Pitfall — widen before the first addition.
- Time O(n³) worst case. Auxiliary space O(n) worst case.
- Fix two anchors and squeeze the remaining pair.

## 12. References

- [LeetCode 18 — 4Sum](https://leetcode.com/problems/4sum/description/)
- [Oracle Java 21 Arrays documentation](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/Arrays.html)
- [OpenJDK 21 primitive array sorting implementation](https://github.com/openjdk/jdk21u/blob/master/src/java.base/share/classes/java/util/DualPivotQuicksort.java)
