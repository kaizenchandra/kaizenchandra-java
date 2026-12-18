# LeetCode 354 — Russian Doll Envelopes

## 1. Problem Statement

Each envelope is given by width and height. One envelope can fit inside another only when both its width and height are strictly smaller. Rotation is forbidden. Return the largest number of envelopes that can be nested. This implementation reorders the input rows.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 354 |
| Difficulty | Hard |
| Primary Pattern | Binary Search |
| Supporting Patterns | Sorting, longest increasing subsequence |
| Data Structures | Sorted interval rows and primitive tails |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/russian-doll-envelopes/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `[[5,4],[6,4],[6,7],[2,3]]` | `3` | [2,3] fits inside [5,4], which fits inside [6,7]. |
| `[[1,1],[1,1],[1,1]]` | `1` | Equal dimensions cannot nest. |

### Constraints

- `1 ≤ envelopes.length ≤ 100,000`; every row has two integers from 1 through 100,000.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

Sorting widths leaves heights as the remaining condition, provided an increasing height sequence cannot take two equal-width envelopes. Descending height within equal widths enforces that condition.

### 2.2 Pattern Recognition

A strict two-dimensional chain suggests eliminating one coordinate by sorting. Quadratic subsequence search is too large for 100,000 envelopes, so maintain minimum possible tails.

### 2.3 Optimal Strategy

Sort by increasing width and decreasing height on equal widths. Find the length of a strictly increasing height subsequence with lower bounds on a tails array.

### 2.4 Why This Approach?

The tie order preserves the strict width condition without extra states. Minimal tails retain all extension possibilities while supporting logarithmic updates.

## 3. Interview Explanation

I would sort the envelopes by increasing width, but when widths tie I order their heights decreasingly. This matters because a strictly increasing height sequence must never take two envelopes of the same width. Once the ties are in that order, every increasing subsequence of heights also has strictly increasing widths. I compute its longest possible length with a tails array. Each slot stores the smallest ending height for an increasing subsequence of that length. For each new height I find the first tail at least as large and replace it. If all tails are smaller, I extend the sequence by one. Replacing a tail keeps that length feasible and makes later extensions easier. Both sorting and binary searches take O(n log n) time.

## 4. Step-by-Step Algorithm

1. Sort envelope rows by width ascending and height descending on width ties.
2. Maintain an array of smallest known ending heights for each achievable chain length.
3. For each height, binary search the first active tail at least as large.
4. Write the height there and expand the active length if the position was just past the current tails.
5. Return the active length.

## 5. Optimal Java Solution

```java
import java.util.Arrays;

class Solution {
    public int maxEnvelopes(int[][] envelopes) {
        Arrays.sort(envelopes, (a, b) -> {
            int byWidth = Integer.compare(a[0], b[0]);
            return byWidth != 0 ? byWidth : Integer.compare(b[1], a[1]);
        });

        int[] tails = new int[envelopes.length];
        int length = 0;
        for (int[] envelope : envelopes) {
            int height = envelope[1];
            int low = 0;
            int high = length;
            while (low < high) {
                int mid = low + (high - low) / 2;
                if (tails[mid] < height) {
                    low = mid + 1;
                } else {
                    high = mid;
                }
            }
            tails[low] = height;
            if (low == length) {
                length++;
            }
        }
        return length;
    }
}
```

### Code Explanation

The comparator uses Integer.compare for clarity and overflow safety. The lower-bound test uses strict less-than before advancing, so equal heights replace a tail instead of lengthening the chain.

## 6. Detailed Dry Run

### 6.1 Input

`[[5,4],[6,4],[6,7],[2,3]]`.

### 6.2 Initial State

Sorted rows are `[[2,3],[5,4],[6,7],[6,4]]`. The tail list is empty.

### 6.3 Execution Trace

| Envelope | Height | Tail index written | Active tails |
| --- | --- | --- | --- |
| [2,3] | 3 | 0 | [3] |
| [5,4] | 4 | 1 | [3,4] |
| [6,7] | 7 | 2 | [3,4,7] |
| [6,4] | 4 | 1 | [3,4,7] |

### 6.4 Final State and Output

Return 3.

## 7. Correctness Reasoning

Every legal envelope chain appears in sorted row order and has increasing heights. Conversely, an increasing-height subsequence cannot use two rows of one width because heights within that width are nonincreasing. Thus it represents a valid chain. For the height array, a lower-bound replacement extends the best tail of the previous length to a feasible tail at its own length and minimizes that tail. Larger lengths cannot be created by this height because their required predecessor tail is at least this height. Induction establishes that the active tails count is the length of a longest feasible subsequence.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Equal width | `[[2,2],[2,3],[2,4]]` | `1` | Descending height tie rule. |
| Equal height | `[[1,3],[2,3],[3,3]]` | `1` | Strict lower-bound extension. |
| Full chain | `[[1,1],[2,2],[3,3]]` | `3` | Always append. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Two strictly increasing coordinates can reduce to one after a carefully ordered sort.

### 9.2 Problem-Solving Mental Model

Make same-width candidates impossible to use together before applying LIS.

### 9.3 Key Insight to Remember

Reverse the second coordinate on primary ties to preserve strictness.

### 9.4 Common Mistakes and Pitfalls

Height-ascending ties create false chains. Using upper bound on heights permits duplicates.

### 9.5 Interviewer Expectations

Prove the reduction both directions and explain why tails need not store an actual chain.

### 9.6 Pattern Transfer

Longest Increasing Subsequence (300) is the one-coordinate tail algorithm used here.

### 9.7 Memory Hook

Width up, equal-width height down, then LIS.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(n log n).** Sort n envelopes by two keys, then perform a lower-bound search for each height over at most n tail entries.

### 10.2 Space Complexity

**O(n) auxiliary.** The tails array and reference-array sort may each use linear auxiliary storage. **O(1) output.** Return the longest chain length.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(n log n) | Sort n envelopes by two keys, then perform a lower-bound search for each height over at most n tail entries. |
| Auxiliary Space | O(n) | The tails array and reference-array sort may each use linear auxiliary storage. |
| Output Space | O(1) | Return the longest chain length. |

## 11. Quick Revision Notes

- Pattern is sort and strictly increasing LIS.
- Lower bound replaces equal heights without growing the chain.
- Time O(n log n). Auxiliary space O(n).
- Width up, equal-width height down, then LIS.

## 12. References

- [LeetCode 354 — Russian Doll Envelopes](https://leetcode.com/problems/russian-doll-envelopes/description/)
