# LeetCode 962 — Maximum Width Ramp

## 1. Problem Statement

A ramp is an index pair i<j with nums[i]≤nums[j]. Return the largest value of j−i among ramps, or zero if no ramp exists. Preserve the input.

### Problem Information

| Attribute | Details |
| --- | --- |
| LeetCode Number | 962 |
| Difficulty | Medium |
| Primary Pattern | Monotonic Stack |
| Supporting Patterns | Dominance pruning, reverse traversal |
| Data Structures | Primitive index stack |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/maximum-width-ramp/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| [6,0,8,2,1,5] | 4 | Indices 1 and 5 give 0≤5. |
| [5,4,3] | 0 | Every later value is smaller than its earlier choices. |

### Constraints

- 2 ≤ nums.length ≤ 50,000 and 0 ≤ nums[i] ≤ 50,000. Duplicate values are allowed.
- A quadratic search over pairs is unnecessary because later dominated starts can be discarded.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

If an earlier index has a value no larger than a later index, it is always at least as good as a left endpoint. Only strict prefix minima matter. Searching right endpoints from right to left finds the farthest match for each such start first.

### 2.2 Pattern Recognition

The objective combines index distance with a value inequality. A dominance rule reduces the starts and reverse traversal maximizes their possible widths.

### 2.3 Optimal Strategy

Push each index that sets a strict new minimum. Sweep right endpoints backward. While the top start is eligible by value, calculate its width, update the maximum, and discard that start. Stop if the stack empties.

### 2.4 Why This Approach?

Because stack values increase from top to bottom, a failed top means no candidate deeper in the stack can match that right endpoint. A matched candidate never needs another right endpoint.

## 3. Interview Explanation

I would first identify which indices can be useful on the left. If an earlier index has the same or a smaller value, then whenever the later index can form a ramp, the earlier index can form a wider one. So I keep only the strict prefix minima in a stack. Then I visit the right endpoints from the end of the array. At each endpoint I pop any candidates at the top whose value is at most the current value. The first match for each candidate gives its farthest possible right endpoint, so I can update the best width and discard it. If the top cannot match, the values below it are larger and cannot match either. The result is linear because every index is pushed and popped at most once.

## 4. Step-by-Step Algorithm

1. Scan left to right and push an index when its value is strictly smaller than the current top value or the stack is empty.
2. Set the best width to zero.
3. Sweep right to left while candidates remain.
4. While the stack top value is at most the right value, pop its index and use right minus that index to update the best.
5. Return best.

## 5. Optimal Java Solution

```java
class Solution {
    public int maxWidthRamp(int[] nums) {
        int[] starts = new int[nums.length];
        int size = 0;
        for (int i = 0; i < nums.length; i++) {
            if (size == 0 || nums[i] < nums[starts[size - 1]]) {
                starts[size++] = i;
            }
        }
        int best = 0;
        for (int right = nums.length - 1; right >= 0 && size > 0; right--) {
            while (size > 0 && nums[starts[size - 1]] <= nums[right]) {
                int left = starts[--size];
                best = Math.max(best, right - left);
            }
        }
        return best;
    }
}
```

### Code Explanation

The forward loop skips equal-valued later starts because the earlier equal start gives at least as much width. The backward loop accepts equality. The first match is at or to the right of the start itself, so a self-match can only leave zero unchanged.

## 6. Detailed Dry Run

### 6.1 Input

nums = [6,0,8,2,1,5].

### 6.2 Initial State

The prefix-minimum stack from bottom to top is [0:6,1:0]. best = 0.

### 6.3 Execution Trace

| Right index and value | Popped candidates | Candidate width | Stack left | Best |
| --- | --- | --- | --- | --- |
| 5 and 5 | Index 1 | 5−1 = 4 | [0:6] | 4 |
| 4 and 1 | None | — | [0:6] | 4 |
| 3 and 2 | None | — | [0:6] | 4 |
| 2 and 8 | Index 0 | 2−0 = 2 | Empty | 4 |

### 6.4 Final State and Output

Return 4 from the ramp (1,5). No start remains to test.

## 7. Correctness Reasoning

Every non-record start is dominated by some earlier start with no larger value, so a maximal width exists among record starts when any ramp exists. For a given right endpoint, eligible candidates form a suffix of the stack because its values decrease towards the top. The backward loop pops all of them. A candidate first popped at j cannot have a larger matching right endpoint because it would have been popped at that earlier scan step. Thus the algorithm records the largest possible width for every useful start. A candidate can always match itself, producing zero when there is no proper ramp for that start. The maximum over all recorded widths is the answer.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Small increasing | [0,1] | 1 | Full-width ramp. |
| Equal values | [2,2,2] | 2 | Earlier equal start is preferred. |
| Strictly decreasing | [5,4,3] | 0 | No proper ramp. |
| Internal left endpoint | [6,0,8,2,1,5] | 4 | Prefix minimum at index one wins. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Look for a maximum index gap constrained by the relative order of endpoint values.

### 9.2 Problem-Solving Mental Model

Ask when one endpoint dominates another for every future choice, then traverse the other endpoints in best-first order.

### 9.3 Key Insight to Remember

An earlier start with no larger value always beats a later start.

### 9.4 Common Mistakes and Pitfalls

Use strict decreases for pushing and allow equality for popping. The stack stores indices because width depends on positions.

### 9.5 Interviewer Expectations

Explain dominance, reverse scan order, and the reason one failed top rules out the deeper starts at the current right endpoint.

### 9.6 Pattern Transfer

Prefix record candidates help optimize other endpoint-pair objectives where being earlier and smaller simultaneously improves feasibility and score.

### 9.7 Memory Hook

Keep record-low starts and match the farthest ends first.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**Θ(n).** Build prefix record minima once and visit at most n right endpoints. Each candidate index is popped at most once.

### 10.2 Space Complexity

**O(n) auxiliary.** A decreasing array may place all n indices on the stack. **O(1) output.** Return one maximum width.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
| --- | --- | --- |
| Time Complexity | Θ(n) | Build prefix record minima once and visit at most n right endpoints. Each candidate index is popped at most once. |
| Auxiliary Space | O(n) | A decreasing array may place all n indices on the stack. |
| Output Space | O(1) | Return one maximum width. |

## 11. Quick Revision Notes

- Pattern: decreasing candidate stack and reverse sweep.
- Only strict prefix minima can improve width.
- A start is finalized at its first match from the right.
- Θ(n) time, O(n) auxiliary space.
- Keep record-low starts and match the farthest ends first.

## 12. References

- [LeetCode 962 — Maximum Width Ramp](https://leetcode.com/problems/maximum-width-ramp/description/)
