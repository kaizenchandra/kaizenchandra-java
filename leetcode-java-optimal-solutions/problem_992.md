# LeetCode 992 — Subarrays with K Different Integers

## 1. Problem Statement

Count contiguous nonempty subarrays containing exactly k distinct integer values. Occurrences of the same value increase frequency but not the distinct count. Keep the input unchanged.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 992 |
| Difficulty | Hard |
| Primary Pattern | Sliding Window |
| Supporting Patterns | Frequency counting, at-most difference |
| Data Structures | Two direct-address arrays |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/subarrays-with-k-different-integers/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `nums=[1,2,1,2,3], k=2` | `7` | Six qualifying subarrays end before the 3 and one ends at 3. |
| `nums=[1,2,1,3,4], k=3` | `3` | The three qualifying intervals are [1,2,1,3], [2,1,3], and [1,3,4]. |

### Constraints

- `1 ≤ nums.length ≤ 20,000`, and each value and k lie from 1 through nums.length.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

Exactly k equals at most k minus at most k−1. For a fixed right endpoint, each at-most constraint makes a consecutive suffix of valid start indices.

### 2.2 Pattern Recognition

The distinct-count predicate “at most” is monotone under shrinking. An exact count can therefore be recovered from two valid boundaries.

### 2.3 Optimal Strategy

Maintain simultaneous windows ending at each right index, with limits k and k−1. Each window keeps frequencies and shrinks to its earliest valid start. Their left boundary difference is exactly the number of new exact-k subarrays.

### 2.4 Why This Approach?

No starts need to be enumerated. Two frequency tables exploit the small value domain and both left boundaries only move forward.

## 3. Interview Explanation

I would avoid trying to keep exactly k distinct elements in one window, because there can be several valid starts for the same right endpoint. Instead I keep two windows: one allows at most k distinct values, and the other allows at most k minus one. After adding the current element to both, I shrink each until its constraint is met. The earliest valid start for the larger budget cannot be to the right of the smaller budget's start. All the starts between those two boundaries satisfy at most k but fail at most k minus one. They therefore contribute exactly k distinct values. Frequencies tell me when a value enters or leaves the distinct set. Both left pointers advance monotonically, yielding O(n) time and O(n) space.

## 4. Step-by-Step Algorithm

1. Allocate two frequency arrays, with left boundaries and distinct counts initialized to zero.
2. For each right position add its value to both arrays and update both distinct counts.
3. Shrink the first window while its count exceeds k, and the second while its count is at least k, updating counts when a frequency reaches zero.
4. Add the second left boundary minus the first left boundary to the answer.
5. Return the answer after the scan.

## 5. Optimal Java Solution

```java
class Solution {
    public int subarraysWithKDistinct(int[] nums, int k) {
        int[] frequencyK = new int[nums.length + 1];
        int[] frequencyKMinusOne = new int[nums.length + 1];
        int leftK = 0;
        int leftKMinusOne = 0;
        int distinctK = 0;
        int distinctKMinusOne = 0;
        int answer = 0;
        for (int value : nums) {
            if (frequencyK[value]++ == 0) {
                distinctK++;
            }
            if (frequencyKMinusOne[value]++ == 0) {
                distinctKMinusOne++;
            }
            while (distinctK > k) {
                if (--frequencyK[nums[leftK++]] == 0) {
                    distinctK--;
                }
            }
            while (distinctKMinusOne >= k) {
                if (--frequencyKMinusOne[nums[leftKMinusOne++]] == 0) {
                    distinctKMinusOne--;
                }
            }
            answer += leftKMinusOne - leftK;
        }
        return answer;
    }
}
```

### Code Explanation

`leftKMinusOne` can advance to right+1 when k is one, representing an empty window with zero distinct values. That makes the boundary difference work without an extra special case.

## 6. Detailed Dry Run

### 6.1 Input

`nums=[1,2,1,2,3], k=2`.

### 6.2 Initial State

Both windows are empty and both left boundaries are zero.

```mermaid
flowchart LR
    A["Before leftK: more than k distinct"] --> B["leftK through leftKMinusOne−1: exactly k"]
    B --> C["From leftKMinusOne through right: fewer than k"]
```

### 6.3 Execution Trace

| Right | Value | Left for at most 2 | Left for at most 1 | Added | Total |
| --- | --- | --- | --- | --- | --- |
| 0 | 1 | 0 | 0 | 0 | 0 |
| 1 | 2 | 0 | 1 | 1 | 1 |
| 2 | 1 | 0 | 2 | 2 | 3 |
| 3 | 2 | 0 | 3 | 3 | 6 |
| 4 | 3 | 3 | 4 | 1 | 7 |

### 6.4 Final State and Output

Return 7.

## 7. Correctness Reasoning

Adding a next value cannot make a previously invalid start become valid; advancing the left boundary until the limit holds therefore gives the earliest valid start. Later starts are also valid by monotonicity under removal. The two start ranges are nested, so subtracting their sizes counts exactly those that satisfy the larger distinct limit and fail the smaller one. Each subarray belongs to one right endpoint, making the sum exact.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| All equal, k=1 | `[1,1,1], 1` | `6` | Every nonempty interval qualifies. |
| Too few distinct | `[1,1], 2` | `0` | Boundaries coincide. |
| Exactly all values | `[1,2,3], 3` | `1` | Only the full array. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Exactly k plus a monotone at-most condition suggests subtracting two nested counts.

### 9.2 Problem-Solving Mental Model

At a fixed right boundary, identify how many valid starts occur between the two earliest feasible starts.

### 9.3 Key Insight to Remember

Counting exact-k windows is subtraction of two boundary-defined sets.

### 9.4 Common Mistakes and Pitfalls

Drop distinct count only when frequency becomes zero. For k=1, allow an empty at-most-zero window.

### 9.5 Interviewer Expectations

Prove window minimality, the nested set difference, and amortized linear pointer work.

### 9.6 Pattern Transfer

Longest Substring with At Most Two Distinct Characters (159) uses one of the same at-most windows with a length objective.

### 9.7 Memory Hook

Count starts between the two at-most window boundaries.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(n).** Each right index enters both windows once and each left boundary advances over at most n positions. Array initialization is linear.

### 10.2 Space Complexity

**O(n) auxiliary.** Two arrays indexed by values in [1,n]. **O(1) output.** Return one count. With n≤20,000, there are at most 200,010,000 subarrays.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(n) | Each right index enters both windows once and each left boundary advances over at most n positions. Array initialization is linear. |
| Auxiliary Space | O(n) | Two arrays indexed by values in [1,n]. |
| Output Space | O(1) | Return one count. With n≤20,000, there are at most 200,010,000 subarrays. |

## 11. Quick Revision Notes

- Pattern: two at-most windows.
- At most k minus at most k−1 gives exactly k.
- Both left boundaries are monotone.
- Bounds: O(n) time and O(n) space.
- Hook: subtract the starting positions.
- Time O(n). Auxiliary space O(n).
- Count starts between the two at-most window boundaries.

## 12. References

- [LeetCode 992 — Subarrays with K Different Integers](https://leetcode.com/problems/subarrays-with-k-different-integers/description/)
