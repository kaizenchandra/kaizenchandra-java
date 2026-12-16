# LeetCode 15 — 3Sum

## 1. Problem Statement

Return every distinct value triplet formed from three different indices of `nums` whose sum is zero. A repeated value can be used when it appears at enough positions. The order of the triplets and the order of values within a triplet are unrestricted. The implementation sorts the input array in place.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 15 |
| Difficulty | Medium |
| Primary Pattern | Two Pointers |
| Supporting Patterns | Sorting; duplicate elimination |
| Data Structures | Integer array and result lists |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/3sum/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `[-1,0,1,2,-1,-4]` | `[[-1,-1,2],[-1,0,1]]` | Different positions can create the same values, which appear only once. |
| `[0,1,1]` | `[]` | The only triplet sums to 2. |

### Constraints

- `3 <= nums.length <= 3000`.
- `-100,000 <= nums[i] <= 100,000`. A three-term sum fits in `int`.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

After sorting and fixing the first value, the two remaining values have a monotone sum. Increasing the left value raises the sum, while decreasing the right value lowers it.

### 2.2 Pattern Recognition

The task asks for distinct value combinations, so ordering simplifies both duplicate handling and pair search. A cubic scan is expensive at 3000 values. A fixed first value reduces the problem to a sorted pair with an exact target.

### 2.3 Optimal Strategy

Sort, anchor each distinct nonpositive first value, and scan the suffix inward from both ends. Shrink away endpoints proven too small or too large. On a match, record once and skip the matched values.

### 2.4 Why This Approach?

Two pointers replace the search over all suffix pairs with one pass per anchor. The worst-case output can itself be quadratic, for example with a dense range of negative and positive integers containing Θ(n²) distinct zero-sum triples.

## 3. Interview Explanation

I'll sort the array and fix the smallest value of the triplet. Then I need two values from the remaining suffix that sum to its negation. I start at both ends of that suffix. If their total with the anchor is too low, the left value is too small even with the largest available partner, so I can advance it. If the sum is too high, the right value is too large even with the smallest partner, so I move it down. When I find a match, I record the three values and skip repeats of the endpoints. I also skip repeated anchors so each value triplet is returned once. There are at most n scans, each linear, and the output alone can be quadratic.

## 4. Step-by-Step Algorithm

1. Sort `nums` in ascending order and create the result list.
2. Iterate over anchors with at least two later indices. Stop at a positive anchor and skip repeated anchor values.
3. Set `left = anchor + 1` and `right = n - 1`.
4. While `left < right`, advance left when the total is negative and decrement right when the total is positive.
5. On zero total, emit the triplet, save both endpoint values and move inward past their duplicates.
6. Return all emitted triplets after the anchor loop.

## 5. Optimal Java Solution

```java
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

class Solution {
    public List<List<Integer>> threeSum(int[] nums) {
        Arrays.sort(nums);
        List<List<Integer>> triplets = new ArrayList<>();

        for (int anchor = 0; anchor < nums.length - 2; anchor++) {
            if (nums[anchor] > 0) {
                break;
            }
            if (anchor > 0 && nums[anchor] == nums[anchor - 1]) {
                continue;
            }

            int left = anchor + 1;
            int right = nums.length - 1;
            while (left < right) {
                int sum = nums[anchor] + nums[left] + nums[right];
                if (sum < 0) {
                    left++;
                } else if (sum > 0) {
                    right--;
                } else {
                    int leftValue = nums[left];
                    int rightValue = nums[right];
                    triplets.add(List.of(nums[anchor], leftValue, rightValue));
                    while (left < right && nums[left] == leftValue) {
                        left++;
                    }
                    while (left < right && nums[right] == rightValue) {
                        right--;
                    }
                }
            }
        }
        return triplets;
    }
}
```

### Code Explanation

Using strictly increasing indices guarantees three distinct positions. On a hit the endpoint values determine each other's required value for this anchor, so their remaining equal copies can be skipped on both sides.

## 6. Detailed Dry Run

### 6.1 Input

`nums = [-1,0,1,2,-1,-4]`.

### 6.2 Initial State

Sorted array `[-4,-1,-1,0,1,2]`, empty result list.

### 6.3 Execution Trace

| Anchor index and value | Left, right | Sum | Decision |
| --- | --- | --- | --- |
| 0, -4 | 1, 5 | -3 | Move left to 2. |
| 0, -4 | 2, 5 | -3 | Move left to 3. |
| 0, -4 | 3, 5 | -2 | Move left to 4. |
| 0, -4 | 4, 5 | -1 | Move left to 5, end this scan. |
| 1, -1 | 2, 5 | 0 | Emit `[-1,-1,2]`, move to 3 and 4. |
| 1, -1 | 3, 4 | 0 | Emit `[-1,0,1]`, meet at 4. |
| 2, -1 | — | — | Skip duplicate anchor. |
| 3, 0 | 4, 5 | 3 | Move right to 4, end this scan. |

### 6.4 Final State and Output

The result is `[[-1,-1,2],[-1,0,1]]`. Each entry sums to zero and the two value triplets are distinct.

## 7. Correctness Reasoning

Fix a sorted anchor. The active interval contains all suffix pairs not yet emitted or eliminated. With a negative total, every partner at or before the right endpoint also fails for the left value. With a positive total, every partner at or after left also fails for the right value. On equality, each endpoint value can participate only with the other matching value, so advancing over the equal copies removes only duplicate answers. The interval shrinks on every iteration until no pair remains. For each distinct smallest value, processing its first occurrence includes every later occurrence needed for valid triplets. Positive anchors cannot begin a zero-sum triplet.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Triple duplicate | `[0,0,0,0]` | `[[0,0,0]]` | Emits one value triplet from many index triplets. |
| Positive only | `[1,2,3]` | `[]` | Stops at the first anchor. |
| Repeated extremes | `[-100000,-100000,0,100000,100000]` | `[[-100000,0,100000]]` | Tests both duplicate directions and value bounds. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Three positions, an exact sum, and a deduplicated answer point toward sorting and fixing one value.

### 9.2 Problem-Solving Mental Model

Once the anchor is fixed, ask which entire set of pairs the current sum rules out. Use sorting to make that elimination safe.

### 9.3 Key Insight to Remember

If the largest partner is too small, retire the left value. If the smallest partner is too large, retire the right value.

### 9.4 Common Mistakes and Pitfalls

Skipping every repeated element globally loses triples requiring equal values. Skip repeated anchors or matched endpoint values only at their respective stages.

### 9.5 Interviewer Expectations

Justify each pointer movement and explain separately why every valid value triple is emitted exactly once.

### 9.6 Pattern Transfer

LeetCode 1 — Two Sum uses complement lookup when original indices matter. For higher-order value tuples, fix another anchor and keep the same sorted two-pointer finish.

### 9.7 Memory Hook

Fix one number and squeeze the other two.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(n²) worst case.** Sort n values and make at most n linear two-pointer passes. Emitting each of the t triplets takes constant work.

### 10.2 Space Complexity

**O(n) worst case auxiliary.** The scan uses constant state. OpenJDK 21's primitive sorter can use a temporary buffer when merging sorted runs. **O(t) output.** Each of the t distinct triplets consumes three integer references plus fixed list overhead.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(n²) worst case | Sort n values and make at most n linear two-pointer passes. Emitting each of the t triplets takes constant work. |
| Auxiliary Space | O(n) worst case | The scan uses constant state. OpenJDK 21's primitive sorter can use a temporary buffer when merging sorted runs. |
| Output Space | O(t) | Each of the t distinct triplets consumes three integer references plus fixed list overhead. |

## 11. Quick Revision Notes

- Pattern and state — sorted anchors with inward-moving pair pointers.
- Invariant — no unreported pair can use an eliminated endpoint for this anchor.
- Boundary — `[0,0,0]` is a valid triplet.
- Pitfall — deduplicate choices without removing necessary repeated positions.
- Time O(n²) worst case. Auxiliary space O(n) worst case.
- Fix one number and squeeze the other two.

## 12. References

- [LeetCode 15 — 3Sum](https://leetcode.com/problems/3sum/description/)
- [Oracle Java 21 Arrays documentation](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/Arrays.html)
- [OpenJDK 21 primitive array sorting implementation](https://github.com/openjdk/jdk21u/blob/master/src/java.base/share/classes/java/util/DualPivotQuicksort.java)
