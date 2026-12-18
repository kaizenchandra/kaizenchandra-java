# LeetCode 1004 — Max Consecutive Ones III

## 1. Problem Statement

Given a binary array, return the length of the longest contiguous run of ones achievable after changing at most k zeros to ones. The implementation does not alter the array.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 1004 |
| Difficulty | Medium |
| Primary Pattern | Sliding Window |
| Supporting Patterns | Two pointers; budget tracking |
| Data Structures | Binary array and scalar state |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/max-consecutive-ones-iii/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `[1,1,1,0,0,0,1,1,1,1,0], k=2` | 6 | The last six positions contain two zeros. |
| `[0,1,1,0], k=0` | 2 | Only existing ones can contribute. |

### Constraints

- `1 <= nums.length <= 100,000`; entries are 0 or 1.
- `0 <= k <= nums.length`.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

An interval requires exactly one flip for each zero it contains. Removing elements from its left can restore feasibility when the right end adds an extra zero.

### 2.2 Pattern Recognition

“Consecutive” fixes contiguity. “At most k” defines a window property that becomes harder to satisfy as the window expands.

### 2.3 Optimal Strategy

Expand right one position at a time. Count zeros and shrink left until the budget is restored, then measure the resulting window.

### 2.4 Why This Approach?

Discarded left boundaries can never become valid at a later right endpoint. Each index enters and exits the window at most once.

## 3. Interview Explanation

I’ll represent a candidate run as a window. The only thing that determines whether I can make the whole window ones is its number of zeros. I’ll add one element at a time on the right and count zeros as they enter. If the count exceeds k, I move the left boundary until enough zeros have left the window. At that point I have the longest feasible window ending at the current right index, because any earlier start was already rejected. I record the length and continue. Both pointers move forward at most the length of the array, so the nested shrinking loop still takes linear total time. Only the bounds, zero count, and answer are needed.

## 4. Step-by-Step Algorithm

1. Start with left, best, and the zero count set to zero.
2. Add each new right entry to the zero count.
3. While over budget, remove the left entry from the counter and advance left.
4. Measure the valid window and update best. Return the maximum measured length.

## 5. Optimal Java Solution

```java
class Solution {
    public int longestOnes(int[] nums, int k) {
        int left = 0;
        int zeros = 0;
        int best = 0;
        for (int right = 0; right < nums.length; right++) {
            zeros += 1 - nums[right];
            while (zeros > k) {
                zeros -= 1 - nums[left++];
            }
            best = Math.max(best, right - left + 1);
        }
        return best;
    }
}
```

### Code Explanation

For binary input, one minus the entry is exactly its cost. When k is zero, removing an isolated zero can leave an empty window with length zero.

## 6. Detailed Dry Run

### 6.1 Input

`nums=[1,0,1,0,0,1,1], k=2`.

### 6.2 Initial State

Left is 0, zeros 0, and best 0.

### 6.3 Execution Trace

| Right and value | Zeros after add | Shrink | Valid interval | Best |
| --- | --- | --- | --- | --- |
| 0,1 | 0 | — | [0,0] | 1 |
| 1,0 | 1 | — | [0,1] | 2 |
| 2,1 | 1 | — | [0,2] | 3 |
| 3,0 | 2 | — | [0,3] | 4 |
| 4,0 | 3 | Remove 0 and 1 | [2,4] | 4 |
| 5,1 | 2 | — | [2,5] | 4 |
| 6,1 | 2 | — | [2,6] | 5 |

### 6.4 Final State and Output

Return 5. The final interval contains two zeros.

## 7. Correctness Reasoning

The running count always equals the number of zeros in the represented window. Once a start produces too many zeros, extending to any later right index cannot make that same start valid. Shrinking therefore discards only starts that can never help again. When it stops, left is the earliest valid start for the current right endpoint. Taking the largest length across all endpoints covers an optimal run.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Zero budget | `[0,1,1,0],0` | 2 | Only pre-existing ones qualify. |
| All zeros | `[0,0,0],2` | 2 | The budget sets the answer. |
| All affordable | `[0,1,0],3` | 3 | Full array is retained. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

A contiguous objective is governed by a monotone count of offending values.

### 9.2 Problem-Solving Mental Model

Ask what one entry costs and which outgoing value actually restores budget.

### 9.3 Key Insight to Remember

Only an outgoing zero frees one flip.

### 9.4 Common Mistakes and Pitfalls

Recording an over-budget interval inflates the answer. One removal may not suffice unless it removes a zero.

### 9.5 Interviewer Expectations

Explain why discarded starts stay invalid and why left never needs to move backward.

### 9.6 Pattern Transfer

LeetCode 424 — Longest Repeating Character Replacement also uses a replacement budget, but the chosen target letter varies.

### 9.7 Memory Hook

Grow on the right and pay for each zero.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**Θ(n) worst case.** Both endpoints advance at most n times.

### 10.2 Space Complexity

**O(1) auxiliary.** Two endpoints, a zero counter, and the best length. **O(1) output.** Return one length.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | Θ(n) worst case | Both endpoints advance at most n times. |
| Auxiliary Space | O(1) | Two endpoints, a zero counter, and the best length. |
| Output Space | O(1) | Return one length. |

## 11. Quick Revision Notes

- Pattern and state — sliding window with a zero counter.
- Invariant — every measured window has at most k zeros.
- Boundary — the valid window can temporarily be empty.
- Pitfall — measure after shrinking.
- Time Θ(n) worst case. Auxiliary space O(1).
- Grow on the right and pay for each zero.

## 12. References

- [LeetCode 1004 — Max Consecutive Ones III](https://leetcode.com/problems/max-consecutive-ones-iii/description/)
