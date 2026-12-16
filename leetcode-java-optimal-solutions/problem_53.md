# LeetCode 53 — Maximum Subarray

## 1. Problem Statement

Return the maximum possible sum of a nonempty contiguous subarray of `nums`. Any endpoints may be chosen and only the sum is returned. The solution leaves the array unchanged.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 53 |
| Difficulty | Medium |
| Primary Pattern | Dynamic Programming |
| Supporting Patterns | Kadane's algorithm |
| Data Structures | Integer array and scalar state |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/maximum-subarray/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `[-2,1,-3,4,-1,2,1,-5,4]` | `6` | The interval `[4,-1,2,1]` achieves it. |
| `[-4,-2,-5]` | `-2` | The answer still requires a nonempty subarray. |

### Constraints

- `1 <= nums.length <= 100,000`.
- `-10,000 <= nums[i] <= 10,000`. A sum of any valid subarray fits a signed int.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

A nonempty subarray ending at index `i` is either the one-element subarray there, or an extension of a subarray ending at `i-1`. For the extension, only the best previous ending sum matters.

### 2.2 Pattern Recognition

The objective is an extremum over contiguous intervals. Fixing the last index divides all candidates into adjacent states, and the extension depends only on the immediately previous state.

### 2.3 Optimal Strategy

Define `end(i)` as the best nonempty sum ending at index `i`. Set `end(0) = nums[0]` and use `end(i) = max(nums[i], end(i-1) + nums[i])` from left to right. The maximum of these states is the answer.

### 2.4 Why This Approach?

Each state summarizes all possible starts for a given end. Keeping only its predecessor avoids a full DP table, and any input element can determine the result on a suitable array.

## 3. Interview Explanation

I'll consider the best subarray that ends exactly at each index. There are two possibilities. It starts at the current value, or it extends a subarray from the previous index. In the second case I only need the previous best ending sum, because every candidate would add the same current value. That gives a recurrence I can compute left to right using one variable. I also keep the best across all endpoints, since the best overall subarray could finish anywhere. I initialize both values from the first item so an all-negative array still yields a real nonempty interval. The scan is linear and uses constant auxiliary space.

## 4. Step-by-Step Algorithm

1. Initialize `bestEndingHere` and `bestOverall` with `nums[0]`.
2. For each later element, choose the better of starting with that value and extending the previous ending sum.
3. Update the overall best with the new ending state.
4. Return the overall value after processing every endpoint.

## 5. Optimal Java Solution

```java
class Solution {
    public int maxSubArray(int[] nums) {
        int bestEndingHere = nums[0];
        int bestOverall = nums[0];
        for (int i = 1; i < nums.length; i++) {
            bestEndingHere = Math.max(nums[i], bestEndingHere + nums[i]);
            bestOverall = Math.max(bestOverall, bestEndingHere);
        }
        return bestOverall;
    }
}
```

### Code Explanation

`bestEndingHere` can shrink if a negative value must be included, even while `bestOverall` stays unchanged. Restarting at the current value discards a previous ending sum when extension would be worse.

## 6. Detailed Dry Run

### 6.1 Input

`nums = [-2,1,-3,4,-1,2,1,-5,4]`.

### 6.2 Initial State

At index 0, ending sum and global best both equal -2.

```mermaid
flowchart LR
    A["Start at i with nums[i]"] --> C["Maximum becomes best ending at i"]
    B["Extend best ending at i-1 by nums[i]"] --> C
    C --> D["Update overall best"]
```

### 6.3 Execution Trace

| Index | Value | Extend | Restart | Ending sum | Global best |
| --- | --- | --- | --- | --- | --- |
| 1 | 1 | -1 | 1 | 1 | 1 |
| 2 | -3 | -2 | -3 | -2 | 1 |
| 3 | 4 | 2 | 4 | 4 | 4 |
| 4 | -1 | 3 | -1 | 3 | 4 |
| 5 | 2 | 5 | 2 | 5 | 5 |
| 6 | 1 | 6 | 1 | 6 | 6 |
| 7 | -5 | 1 | -5 | 1 | 6 |
| 8 | 4 | 5 | 4 | 5 | 6 |

### 6.4 Final State and Output

The final overall best is 6, reached at index 6 by the segment starting at index 3.

## 7. Correctness Reasoning

At index 0 the only nonempty ending subarray is its element. By induction, the best extension at a later index uses the previous ending optimum, as all extensions add the same value. The one-element choice covers every candidate that does not extend. The maximum of the two is the exact ending optimum. Taking the maximum over all endpoints therefore covers every nonempty subarray.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Single negative | `[-4]` | `-4` | The empty subarray is invalid. |
| All negatives | `[-4,-2,-5]` | `-2` | The maximum can be negative. |
| Useful negative | `[4,-1,4]` | `7` | Keep the negative bridge. |
| Zeros | `[0,0]` | `0` | A real nonempty interval can yield zero. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Signed values, contiguous candidates, and a maximum sum favor tracking the optimal suffix.

### 9.2 Problem-Solving Mental Model

Fix the endpoint, then enumerate how a winning candidate could have arrived there.

### 9.3 Key Insight to Remember

An extension adds the same value to every predecessor, so retaining only the best predecessor is sufficient.

### 9.4 Common Mistakes and Pitfalls

Initializing the global best at zero accepts an empty subarray. Returning only the final ending state can miss a better earlier interval.

### 9.5 Interviewer Expectations

Define the two tracked quantities clearly and show why the recurrence covers all possible starts.

### 9.6 Pattern Transfer

LeetCode 121 — Best Time to Buy and Sell Stock also evaluates candidates ending at the current position, with a prefix minimum serving as the sufficient predecessor statistic.

### 9.7 Memory Hook

Restart or extend, then remember the best endpoint.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(n) worst case.** There is one constant-time state transition per index of the array.

### 10.2 Space Complexity

**O(1) auxiliary.** Only the current DP value and global maximum are retained. **O(1) output.** The result is a sum.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(n) worst case | There is one constant-time state transition per index of the array. |
| Auxiliary Space | O(1) | Only the current DP value and global maximum are retained. |
| Output Space | O(1) | The result is a sum. |

## 11. Quick Revision Notes

- Pattern and state — Kadane's ending-sum recurrence.
- Invariant — the current state represents a nonempty subarray ending exactly here.
- Boundary — if all values are negative, choose the largest element.
- Pitfall — never initialize the objective with an invalid empty candidate.
- Time O(n) worst case. Auxiliary space O(1).
- Restart or extend, then remember the best endpoint.

## 12. References

- [LeetCode 53 — Maximum Subarray](https://leetcode.com/problems/maximum-subarray/description/)
