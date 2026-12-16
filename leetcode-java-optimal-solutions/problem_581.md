# LeetCode 581 — Shortest Unsorted Continuous Subarray

## 1. Problem Statement

Return the length of the shortest contiguous segment of nums that could be sorted to make the entire array nondecreasing. Return zero when nums is already nondecreasing. The method finds the segment without modifying the input.

### Problem Information

| Attribute | Details |
| --- | --- |
| LeetCode Number | 581 |
| Difficulty | Medium |
| Primary Pattern | Arrays and Strings |
| Supporting Patterns | Prefix maxima, suffix minima |
| Data Structures | Scalar boundaries and extremes |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/shortest-unsorted-continuous-subarray/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| [2,6,4,8,10,9,15] | 5 | Sorting indices 1 through 5 fixes every inversion. |
| [1,2,3,4] | 0 | The array already meets the ordering requirement. |

### Constraints

- 1 ≤ nums.length ≤ 10,000 and −100,000 ≤ nums[i] ≤ 100,000.
- Duplicates are allowed. The official follow-up asks for a linear-time algorithm.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

Any inversion consists of an earlier larger value and a later smaller value. The final left boundary is the earliest inversion's left participant, and the right boundary is the latest inversion's right participant.

### 2.2 Pattern Recognition

The prompt seeks the minimal interval enclosing ordering violations rather than sorting the array itself. Prefix maxima and suffix minima expose both kinds of inversion participant.

### 2.3 Optimal Strategy

Scan left to right and mark the latest index whose value is below a previous maximum. If none exists, return zero. Scan right to left and mark the earliest index whose value is above a later minimum. Return their inclusive distance.

### 2.4 Why This Approach?

Neither scan needs to store all extrema. The latest right violation and earliest left violation enclose both ends of every inversion.

## 3. Interview Explanation

I would identify the shortest interval that contains both endpoints of every inversion. On a left-to-right pass, I track the largest value seen. Whenever the current value is smaller, it is a right endpoint of some inversion, so I record that position. The last such position is the required right boundary. I make a reverse pass with a running minimum to find the earliest left endpoint that is too large for something after it. Any segment that fixes the array must include both endpoints of every inversion because an outside endpoint cannot cross a sorted segment boundary. Sorting the interval between the two extremes is also sufficient, since there are no inverted pairs crossing either boundary. Both scans take linear time and constant extra space.

## 4. Step-by-Step Algorithm

1. Set a running maximum from the first value and right to −1.
2. Scan forward, updating right on values below the maximum and expanding the maximum on other values.
3. Return zero if right was never updated.
4. Set a running minimum from the last value and scan backward, updating left whenever a value is larger than that minimum.
5. Return right−left+1.

## 5. Optimal Java Solution

```java
class Solution {
    public int findUnsortedSubarray(int[] nums) {
        int max = nums[0];
        int right = -1;
        for (int i = 1; i < nums.length; i++) {
            if (nums[i] < max) {
                right = i;
            } else {
                max = nums[i];
            }
        }
        if (right == -1) {
            return 0;
        }
        int min = nums[nums.length - 1];
        int left = 0;
        for (int i = nums.length - 2; i >= 0; i--) {
            if (nums[i] > min) {
                left = i;
            } else {
                min = nums[i];
            }
        }
        return right - left + 1;
    }
}
```

### Code Explanation

The running extrema describe already scanned positions only. Strict comparisons treat adjacent equal values as sorted. The already-sorted guard also handles a singleton.

## 6. Detailed Dry Run

### 6.1 Input

nums = [2,6,4,8,10,9,15].

### 6.2 Initial State

The maximum begins at 2, the minimum for the reverse pass begins at 15, and no right boundary has been found.

### 6.3 Execution Trace

| Pass | Violating indices in scan order | Extreme witnesses | Selected boundary |
| --- | --- | --- | --- |
| Forward | 2,5 | 6>4 and 10>9 | right = 5 |
| Backward | 4,1 | 10>9 and 6>4 | left = 1 |

### 6.4 Final State and Output

Return 5, the length of the inclusive interval [1,5].

## 7. Correctness Reasoning

A forward violation marks exactly a right endpoint of an inversion, and a reverse violation marks exactly a left endpoint. If an inversion crosses the boundary of a proposed sorted segment, its outside value remains fixed and its opposite value remains on the same side of the outside index, so the global ordering cannot become correct. If both endpoints are outside, they remain unchanged. Therefore all inversion endpoints must be included. Conversely, between the extreme endpoints all inversions are internal. Every prefix value outside is at most every segment value, and every suffix value outside is at least every segment value. Sorting the segment fixes the internal inversions without creating a crossing one. This establishes sufficiency and minimality.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Singleton | [1] | 0 | No inversions. |
| Equal values | [2,2,2] | 0 | Equality remains sorted. |
| Extension by duplicate | [1,3,2,2,2] | 4 | Inversions reach all trailing twos. |
| Entire array | [3,2,1] | 3 | Both extreme indices participate. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Look for the minimal repair segment of a nondecreasing array rather than a permutation of all entries.

### 9.2 Problem-Solving Mental Model

Identify which outside entries would prevent any proposed segment sort from fixing global order.

### 9.3 Key Insight to Remember

A prefix maximum finds inversion right endpoints and a suffix minimum finds inversion left endpoints.

### 9.4 Common Mistakes and Pitfalls

Do not use only adjacent inversions, and keep equal values out of the strict-violation checks.

### 9.5 Interviewer Expectations

Prove both why every inversion endpoint must be included and why the chosen segment is enough.

### 9.6 Pattern Transfer

The same extreme-witness reasoning identifies which positions must be inside other order-repair regions.

### 9.7 Memory Hook

Enclose the earliest left and latest right inversion endpoints.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**Θ(n).** Scan the n entries in each of two directions.

### 10.2 Space Complexity

**O(1) auxiliary.** Keep extrema and interval boundaries only. **O(1) output.** Return the length of the interval.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
| --- | --- | --- |
| Time Complexity | Θ(n) | Scan the n entries in each of two directions. |
| Auxiliary Space | O(1) | Keep extrema and interval boundaries only. |
| Output Space | O(1) | Return the length of the interval. |

## 11. Quick Revision Notes

- Pattern: two directional extrema scans.
- Expand boundaries on strict violations.
- Return zero if the forward scan sees none.
- Θ(n) time, O(1) auxiliary space.
- Enclose the earliest left and latest right inversion endpoints.

## 12. References

- [LeetCode 581 — Shortest Unsorted Continuous Subarray](https://leetcode.com/problems/shortest-unsorted-continuous-subarray/description/)
