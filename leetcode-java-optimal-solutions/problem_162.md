# LeetCode 162 — Find Peak Element

## 1. Problem Statement

Find an index whose value is strictly greater than the values directly adjacent to it. The imaginary neighbors outside the input are negative infinity. Any qualifying index may be returned. The required runtime is logarithmic, and the array is unchanged.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 162 |
| Difficulty | Medium |
| Primary Pattern | Binary Search |
| Supporting Patterns | Slope-based elimination |
| Data Structures | Integer array |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/find-peak-element/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `[1,2,3,1]` | `2` | The value 3 exceeds its two neighbors. |
| `[4,2]` | `0` | The first value exceeds its one real neighbor and the outside boundary. |

### Constraints

- `1 <= nums.length <= 1000`.
- Each element fits a signed 32-bit integer, and adjacent values always differ.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

An uphill step guarantees a peak somewhere to its right before the array or current interval falls at its outer boundary. A downhill step gives the symmetric guarantee on the left.

### 2.2 Pattern Recognition

The array is not globally sorted, but the logarithmic requirement and freedom to return any local maximum permit eliminating a half using a midpoint slope.

### 2.3 Optimal Strategy

Maintain an inclusive interval whose left and right boundary values exceed their immediate outside neighbors. Compare mid with mid+1 and keep the side toward the larger of those two.

### 2.4 Why This Approach?

The boundary property guarantees a peak survives even if the excluded half also contains peaks. Midpoint neighborhoods suffice for the decision.

## 3. Interview Explanation

I don't need the global maximum, only a local peak. I'll keep an interval whose endpoints each sit above their immediate neighbors outside the interval. At the beginning the outside values are imaginary negative infinity, so the property holds. If the midpoint is below its right neighbor, I can keep the right half. Its new left endpoint is higher than the value I just excluded. If the step is downhill, I keep the left half by the same reasoning at its new right endpoint. This ensures that a peak remains even if there were other peaks in the discarded half. When one index remains, it is above both outside neighbors, so I return it. Each step roughly halves the interval.

## 4. Step-by-Step Algorithm

1. Initialize low to zero and high to the last index.
2. While low is below high, compute the lower midpoint and compare its value with `nums[mid+1]`.
3. On an uphill step set low to mid+1. On a downhill step set high to mid.
4. Return the single remaining index.

## 5. Optimal Java Solution

```java
class Solution {
    public int findPeakElement(int[] nums) {
        int low = 0;
        int high = nums.length - 1;
        while (low < high) {
            int mid = low + (high - low) / 2;
            if (nums[mid] < nums[mid + 1]) {
                low = mid + 1;
            } else {
                high = mid;
            }
        }
        return low;
    }
}
```

### Code Explanation

A lower midpoint ensures `mid+1 <= high` while the loop runs. The algorithm compares values directly instead of subtracting them, which avoids overflow at extreme signed values.

## 6. Detailed Dry Run

### 6.1 Input

`nums = [1,2,1,3,5,6,4]`.

### 6.2 Initial State

Search range `[0,6]`. Both virtual outside neighbors are below the respective endpoints.

### 6.3 Execution Trace

| Bounds | Mid | Slope | Next range |
| --- | --- | --- | --- |
| `[0,6]` | 3 | 3 < 5 | `[4,6]` |
| `[4,6]` | 5 | 6 > 4 | `[4,5]` |
| `[4,5]` | 4 | 5 < 6 | `[5,5]` |

### 6.4 Final State and Output

Return 5, where 6 is strictly greater than 5 and 4.

## 7. Correctness Reasoning

Initially both ends exceed their virtual outside neighbors. Keeping the right half after an uphill step gives a new left endpoint above mid, and the right endpoint is unchanged. Keeping the left half after a downhill step sets its new right endpoint above mid+1, and the left endpoint is unchanged. The interval shrinks on every step. When only one index remains, the invariant says it exceeds both neighbors, establishing a peak.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Singleton | `[-2147483648]` | `0` | Real minimum still exceeds virtual negative infinity. |
| Ascending | `[-1,0,1]` | `2` | Peak can be last. |
| Descending | `[3,2,1]` | `0` | Peak can be first. |
| Several peaks | `[2,1,4,3]` | 0 or 2 | Any peak is acceptable. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

The result can be any local peak and adjacent positions never tie.

### 9.2 Problem-Solving Mental Model

Ask what the midpoint slope guarantees about the far end of a newly cut interval.

### 9.3 Key Insight to Remember

Move toward the higher neighbor and preserve downhill outside boundaries.

### 9.4 Common Mistakes and Pitfalls

Using a numeric int value for literal negative infinity mishandles the smallest real int. Reading mid+1 on a converged interval is out of bounds.

### 9.5 Interviewer Expectations

Show that elimination preserves at least one peak without assuming global monotonicity.

### 9.6 Pattern Transfer

Directional binary searches can use an existence guarantee on the retained interval even when the entire input is unsorted.

### 9.7 Memory Hook

Follow the rise until one peak remains.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(log n) worst case.** Each iteration removes roughly half of the n candidate positions.

### 10.2 Space Complexity

**O(1) auxiliary.** The algorithm carries three index variables. **O(1) output.** One index is returned.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(log n) worst case | Each iteration removes roughly half of the n candidate positions. |
| Auxiliary Space | O(1) | The algorithm carries three index variables. |
| Output Space | O(1) | One index is returned. |

## 11. Quick Revision Notes

- Pattern and state — binary search on the local slope.
- Invariant — both outside neighbors are strictly lower than the respective interval endpoints.
- Boundary — an endpoint may be the answer.
- Pitfall — keep mid on a downhill step.
- Time O(log n) worst case. Auxiliary space O(1).
- Follow the rise until one peak remains.

## 12. References

- [LeetCode 162 — Find Peak Element](https://leetcode.com/problems/find-peak-element/description/)
