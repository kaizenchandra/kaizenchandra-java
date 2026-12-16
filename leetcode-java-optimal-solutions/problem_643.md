# LeetCode 643 — Maximum Average Subarray I

## 1. Problem Statement

Given integer array `nums` and window size k, find the greatest arithmetic mean of a contiguous subarray of exactly k elements. Return the mean as a floating-point number. Results within `10⁻⁵` of the exact value are accepted. Keep the array unchanged.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 643 |
| Difficulty | Easy |
| Primary Pattern | Sliding Window |
| Supporting Patterns | Fixed-length rolling sum |
| Data Structures | Scalar window sum and best sum |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/maximum-average-subarray-i/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `nums=[1,12,-5,-6,50,3], k=4` | `12.75` | The window [12,−5,−6,50] sums to 51. |
| `nums=[5], k=1` | `5.0` | Only one window exists. |

### Constraints

- `n == nums.length`, `1 ≤ k ≤ n ≤ 100,000`, and `−10,000 ≤ nums[i] ≤ 10,000`.
- All means have the same positive divisor k.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

The windows share k−1 values and have the same divisor. Track sums, updating by adding the incoming value and subtracting the outgoing value.

### 2.2 Pattern Recognition

An exact length over contiguous values usually implies a fixed sliding window. Allowing negative values does not affect the update because window size never changes.

### 2.3 Optimal Strategy

Sum the first k values and initialize the best to that sum. Slide one position at a time, preserving the current sum and the maximum. Divide once at the end.

### 2.4 Why This Approach?

The rolling sum avoids repeatedly reading the window interior. Comparing integer sums also avoids rounding in candidate comparisons.

## 3. Interview Explanation

I would compare window sums because every candidate has the same positive length k. I first compute the sum of the initial k elements and use it as the current and best sums. I do not initialize the best to zero because all input values may be negative. Then I slide right one position at a time by adding the new right value and subtracting the value k positions behind it. After each shift the running sum is exactly the sum of the current length-k window, so I update the best. I only divide once, using floating-point division on the best sum at the end. Every element enters the calculation a constant number of times. The runtime is O(n) and there are only a few scalar variables.

## 4. Step-by-Step Algorithm

1. Sum the values at indices zero through k−1 and set the best sum to that value.
2. For each new right index i from k, add `nums[i]` and remove `nums[i-k]`.
3. Update the best after every shift.
4. Return the best sum divided by k as a double.

## 5. Optimal Java Solution

```java
class Solution {
    public double findMaxAverage(int[] nums, int k) {
        long sum = 0;
        for (int i = 0; i < k; i++) {
            sum += nums[i];
        }
        long best = sum;
        for (int i = k; i < nums.length; i++) {
            sum += (long) nums[i] - nums[i - k];
            best = Math.max(best, sum);
        }
        return (double) best / k;
    }
}
```

### Code Explanation

The loop starts after the initial full window. A long rolling sum keeps the arithmetic robust and casting before addition or division ensures the intended numeric types.

## 6. Detailed Dry Run

### 6.1 Input

`nums=[1,12,-5,-6,50,3], k=4`.

### 6.2 Initial State

The first window `[1,12,-5,-6]` has sum 2, so best is 2.

### 6.3 Execution Trace

| Window indices | Entering | Leaving | Sum | Best |
| --- | --- | --- | --- | --- |
| 0–3 | Initial four | None | 2 | 2 |
| 1–4 | 50 | 1 | 51 | 51 |
| 2–5 | 3 | 12 | 42 | 51 |

### 6.4 Final State and Output

The highest mean is `51/4.0 = 12.75`.

## 7. Correctness Reasoning

Initialization computes the first needed sum exactly. Adjacent length-k windows differ by one incoming and one outgoing item, so the update preserves the current-sum invariant. Every possible window is encountered once and best is their maximum. Dividing by the common positive k preserves the maximizing window.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| All negative | `[-5,-2,-3], 2` | `-2.5` | Best must start from a real sum. |
| Whole array | `[1,2,4], 3` | `7/3` | No shifts, use floating-point division. |
| Single element | `[5], 1` | `5.0` | One window. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

A fixed subarray length and additive objective imply adjacent windows differ only at the boundaries.

### 9.2 Problem-Solving Mental Model

Remove constant parts of the objective first. Track the sum rather than recomputing averages.

### 9.3 Key Insight to Remember

With a common divisor, the largest sum gives the largest average.

### 9.4 Common Mistakes and Pitfalls

Start best at the first sum, subtract the value k positions back, and divide in floating point.

### 9.5 Interviewer Expectations

Show initialization, exact window length, and the behavior with all-negative inputs.

### 9.6 Pattern Transfer

Sliding Window Maximum (239) shares the fixed window boundary updates but maintains an extremum instead of a sum.

### 9.7 Memory Hook

Slide the sum and divide only once.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(n).** Sum the first k values, then perform two arithmetic operations and a maximum per one-position move over n−k additional windows.

### 10.2 Space Complexity

**O(1) auxiliary.** Keep current and best sums plus indices. **O(1) output.** Return a double.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(n) | Sum the first k values, then perform two arithmetic operations and a maximum per one-position move over n−k additional windows. |
| Auxiliary Space | O(1) | Keep current and best sums plus indices. |
| Output Space | O(1) | Return a double. |

## 11. Quick Revision Notes

- Pattern: fixed-size sliding window.
- Update by incoming minus outgoing.
- Best starts from the first full window.
- Bounds: O(n) time and O(1) space.
- Hook: maximize sums before dividing.
- Time O(n). Auxiliary space O(1).
- Slide the sum and divide only once.

## 12. References

- [LeetCode 643 — Maximum Average Subarray I](https://leetcode.com/problems/maximum-average-subarray-i/description/)
