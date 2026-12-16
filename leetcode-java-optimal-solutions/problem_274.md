# LeetCode 274 — H-Index

## 1. Problem Statement

Given one citation count per paper, find the largest h such that at least h papers each have at least h citations. Return zero if no positive h qualifies. Preserve the citation array.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 274 |
| Difficulty | Medium |
| Primary Pattern | Frequency Counting |
| Supporting Patterns | Bucket accumulation, threshold |
| Data Structures | Clamped frequency array |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/h-index/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `[3,0,6,1,5]` | `3` | Three papers have at least three citations. |
| `[1,3,1]` | `1` | Only one paper has at least two citations. |

### Constraints

- `1 ≤ citations.length ≤ 5000`; each count is from zero through 1000.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

A threshold cannot be greater than the number of papers or the maximum allowed citation count. All values larger than the threshold search range can be clamped into its top bucket.

### 2.2 Pattern Recognition

The task asks for the highest qualifying count threshold and has a modest bounded domain. Bucket totals can compute how many papers meet each threshold without sorting.

### 2.3 Optimal Strategy

Count clamped citations, then scan buckets from the largest h downward while accumulating the number of papers with at least h citations. Return the first h where the count reaches it.

### 2.4 Why This Approach?

Clamping preserves all threshold comparisons under consideration. One scan of frequencies is linear and preserves input order.

## 3. Interview Explanation

I would check possible h values from highest to lowest. The answer cannot exceed the number of papers or the highest allowed citation count. I create one bucket per possible threshold and put any larger citation count into the top bucket, because it qualifies for all thresholds we will ask about. As I walk downward, I accumulate how many papers have citations at least the current h. The first h whose accumulated count is at least h is the largest feasible answer. If no positive threshold works, zero always does. This uses one pass to count and one pass over at most the number of papers in buckets, so time is linear and the bucket space is bounded.

## 4. Step-by-Step Algorithm

1. Set the maximum candidate h to min(number of papers,1000).
2. Count each paper in the bucket for its citation count clamped to that bound.
3. Scan thresholds downward, adding the current bucket to the running count.
4. Return the first h for which running count is at least h.

## 5. Optimal Java Solution

```java
class Solution {
    public int hIndex(int[] citations) {
        int upper = Math.min(citations.length, 1000);
        int[] frequency = new int[upper + 1];
        for (int citationsForPaper : citations) {
            frequency[Math.min(citationsForPaper, upper)]++;
        }
        int qualifying = 0;
        for (int h = upper; h > 0; h--) {
            qualifying += frequency[h];
            if (qualifying >= h) {
                return h;
            }
        }
        return 0;
    }
}
```

### Code Explanation

All high values can share the final bucket because no query distinguishes them. The fallback zero handles inputs without any cited paper.

## 6. Detailed Dry Run

### 6.1 Input

`citations=[3,0,6,1,5]`.

### 6.2 Initial State

Upper threshold 5. Buckets 0 through 5 hold [1,1,0,1,0,2].

### 6.3 Execution Trace

| Candidate h | New bucket count | Papers with at least h | Decision |
| --- | --- | --- | --- |
| 5 | 2 | 2 | Too few |
| 4 | 0 | 2 | Too few |
| 3 | 1 | 3 | Return |

### 6.4 Final State and Output

Return 3.

## 7. Correctness Reasoning

For every threshold in range, clamping leaves unchanged whether a paper meets it. In the descending scan, the running count after adding bucket h is exactly the number of papers with at least h citations. Thus the first feasible threshold is maximal, and zero is feasible when all earlier candidates fail.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| All zero | `[0,0]` | `0` | No positive threshold. |
| High counts exceed n | `[1000,1000]` | `2` | Clamp to n. |
| Mixed | `[1,3,1]` | `1` | One paper above 1 is insufficient for h=2. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

The candidate answer itself gives a small bound for a frequency sweep.

### 9.2 Problem-Solving Mental Model

Count the number above each threshold, rather than sorting each paper for a separate test.

### 9.3 Key Insight to Remember

Values beyond the maximum h can be merged into one top bucket.

### 9.4 Common Mistakes and Pitfalls

Use at least h papers, not exactly h, and accumulate from highest to lowest.

### 9.5 Interviewer Expectations

Show why clamping preserves feasibility and prove why the first accepted threshold is maximal.

### 9.6 Pattern Transfer

H-Index II (275) exploits already sorted citations with binary search.

### 9.7 Memory Hook

Accumulate from high citations down to the first feasible h.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(n).** Aggregate n citation counts and scan at most n possible H-index thresholds.

### 10.2 Space Complexity

**O(min(n,U)) auxiliary.** A nonempty input uses min(n,U)+1 buckets where U=1000 is the maximum citation count. **O(1) output.** Return an index value.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(n) | Aggregate n citation counts and scan at most n possible H-index thresholds. |
| Auxiliary Space | O(min(n,U)) | A nonempty input uses min(n,U)+1 buckets where U=1000 is the maximum citation count. |
| Output Space | O(1) | Return an index value. |

## 11. Quick Revision Notes

- Pattern is a descending frequency threshold.
- Clamp counts above the answer domain.
- Time O(n). Auxiliary space O(min(n,U)).
- Accumulate from high citations down to the first feasible h.

## 12. References

- [LeetCode 274 — H-Index](https://leetcode.com/problems/h-index/description/)
