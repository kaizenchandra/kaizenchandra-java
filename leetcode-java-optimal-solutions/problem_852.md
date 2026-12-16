# LeetCode 852 — Peak Index in a Mountain Array

## 1. Problem Statement

Given an array that strictly increases up to an interior peak and strictly decreases afterward, return the index of the unique peak. Use logarithmic time and preserve the input.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 852 |
| Difficulty | Medium |
| Primary Pattern | Binary Search |
| Supporting Patterns | Monotone slope predicate |
| Data Structures | Array indices |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/peak-index-in-a-mountain-array/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `[0,2,1,0]` | `1` | The maximum value 2 is at index 1. |
| `[0,10,5,2]` | `1` | The slope changes from rising to falling there. |

### Constraints

- `3 ≤ arr.length ≤ 100,000` and `0 ≤ arr[i] ≤ 1,000,000`.
- The guaranteed mountain has one peak and no equal adjacent elements.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

Adjacent slopes are rising before the peak and falling from the peak onward. The peak is the first index whose next element is smaller.

### 2.2 Pattern Recognition

“Mountain” plus logarithmic time points to binary search on its change of direction, even though the values are not globally sorted.

### 2.3 Optimal Strategy

Keep inclusive candidate bounds. When the midpoint rises to its right neighbor, keep only positions after it. Otherwise keep the midpoint and positions before it.

### 2.4 Why This Approach?

The sign of a single adjacent difference identifies which side of the peak the midpoint occupies. The comparison never requires reading beyond the range because midpoint is strictly below high while low < high.

## 3. Interview Explanation

I would binary search the slope rather than the array values. Before the peak, the next value is always higher, and starting at the peak, the next value is lower. I keep an inclusive range guaranteed to contain the peak. While there are two or more candidates, I choose the lower midpoint and compare it to the next entry. If the slope rises, the peak must be strictly to the right, so I move low to midpoint plus one. If the slope falls, the midpoint might be the peak, so I keep it and move high there. The current range shrinks at every iteration and midpoint plus one is always a valid index. The final candidate is the peak. This gives logarithmic time and constant auxiliary space.

## 4. Step-by-Step Algorithm

1. Initialize low and high to the first and last positions.
2. While low is less than high, choose the lower midpoint.
3. Compare its value with the next value. If rising, set low to mid+1; otherwise set high to mid.
4. Return low when the bounds meet.

## 5. Optimal Java Solution

```java
class Solution {
    public int peakIndexInMountainArray(int[] arr) {
        int low = 0;
        int high = arr.length - 1;
        while (low < high) {
            int mid = low + (high - low) / 2;
            if (arr[mid] < arr[mid + 1]) {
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

`low + (high-low)/2` avoids summing the endpoints. Falling slopes preserve the midpoint as a plausible peak.

## 6. Detailed Dry Run

### 6.1 Input

`arr=[0,3,7,11,8,4,2]`.

### 6.2 Initial State

The peak is in the interval `[0,6]`.

### 6.3 Execution Trace

| Low | High | Mid | Adjacent comparison | Next interval |
| --- | --- | --- | --- | --- |
| 0 | 6 | 3 | 11 > 8 | [0,3] |
| 0 | 3 | 1 | 3 < 7 | [2,3] |
| 2 | 3 | 2 | 7 < 11 | [3,3] |

### 6.4 Final State and Output

Return index 3, where mounding switches to falling.

## 7. Correctness Reasoning

The peak initially lies within the bounds. If the midpoint's slope rises, every peak position up to the midpoint is impossible in a strict mountain. If the slope falls, the peak cannot occur later. Both branches retain the true peak and shrink the bounds, so the single remaining index is the unique peak.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Minimum mountain | `[0,1,0]` | `1` | Exactly one interior index. |
| Peak near right | `[0,3,7,6]` | `2` | Exact slope change near the end. |
| Repeated height on opposite sides | `[0,3,5,3]` | `2` | Only adjacent equality is prohibited by strictness. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Strict slopes switch once. That switch is a monotone predicate by index.

### 9.2 Problem-Solving Mental Model

Compare adjacent values and ask where the peak must lie given that local sign.

### 9.3 Key Insight to Remember

The array values need not be globally sorted because the slope signs are ordered.

### 9.4 Common Mistakes and Pitfalls

Retain mid on a falling slope. Avoid looping when low equals high because mid+1 could then exceed the array.

### 9.5 Interviewer Expectations

State the monotone slope predicate and show index safety at termination.

### 9.6 Pattern Transfer

Find Peak Element (162) uses similar slope comparisons under a weaker condition and can return any peak.

### 9.7 Memory Hook

Rising means move right; falling means keep mid.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(log n).** For n entries, each slope comparison cuts the inclusive search range at least approximately in half.

### 10.2 Space Complexity

**O(1) auxiliary.** Store the two boundaries and midpoint. **O(1) output.** Return the peak index.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(log n) | For n entries, each slope comparison cuts the inclusive search range at least approximately in half. |
| Auxiliary Space | O(1) | Store the two boundaries and midpoint. |
| Output Space | O(1) | Return the peak index. |

## 11. Quick Revision Notes

- Pattern: binary search on slope.
- Peak remains within inclusive bounds.
- On descent, high becomes mid.
- Bounds: O(log n) time and O(1) space.
- Hook: search the sign change.
- Time O(log n). Auxiliary space O(1).
- Rising means move right; falling means keep mid.

## 12. References

- [LeetCode 852 — Peak Index in a Mountain Array](https://leetcode.com/problems/peak-index-in-a-mountain-array/description/)
