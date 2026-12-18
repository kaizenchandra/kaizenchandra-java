# LeetCode 300 — Longest Increasing Subsequence

## 1. Problem Statement

Return the maximum length of a strictly increasing subsequence of the input. A subsequence keeps original index order but can omit any entries. The solution returns only the length and does not modify the input.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 300 |
| Difficulty | Medium |
| Primary Pattern | Binary Search |
| Supporting Patterns | Dynamic Programming; minimum tails |
| Data Structures | Primitive tail-values array |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/longest-increasing-subsequence/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `[10,9,2,5,3,7,101,18]` | `4` | One valid answer is the length of `[2,3,7,18]`. |
| `[7,7,7]` | `1` | Equal values cannot extend a strictly increasing sequence. |

### Constraints

- `1 <= nums.length <= 2500`, and values lie in `[-10^4,10^4]`.
- The follow-up requests `O(n log n)` time.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

For any subsequence length, a smaller final value is at least as useful as a larger one for future extensions. Keep only that smallest tail for each length.

### 2.2 Pattern Recognition

The answer is an extremal subsequence length, and tail domination lets a sorted summary replace an exhaustive search over start and end positions.

### 2.3 Optimal Strategy

Maintain `tails[i]` as the least attainable last value of a length-i+1 increasing subsequence. Replace the first tail at least the incoming value, or append when all tails are smaller.

### 2.4 Why This Approach?

The tail states are strictly increasing, enabling a binary search at each update. The array is a summary of multiple candidate subsequences; it needs no predecessor array when returning only length.

## 3. Interview Explanation

I'll remember the smallest last value I can achieve for each subsequence length. A smaller tail is better because it can be extended by at least the same future values as a larger one. When I read a new value, I look for the first tail that's at least that value. If I find one, I replace it and improve the chance of future extension for that length. Everything before the replacement is strictly smaller, so the new value can extend a subsequence one shorter. If the value is larger than all known tails, I can add a new longer length. The tails stay sorted, so I can find the replacement position by binary search. That gives logarithmic work per element and linear space.

## 4. Step-by-Step Algorithm

1. Allocate the tail array and set the number of active entries to zero.
2. For each value, binary search the active prefix for the first entry at least that value.
3. Write the value at the located slot. If the slot equals the active length, increment that length.
4. Return the active length after all values.

## 5. Optimal Java Solution

```java
class Solution {
    public int lengthOfLIS(int[] nums) {
        int[] tails = new int[nums.length];
        int length = 0;
        for (int value : nums) {
            int low = 0;
            int high = length;
            while (low < high) {
                int mid = low + (high - low) / 2;
                if (tails[mid] < value) {
                    low = mid + 1;
                } else {
                    high = mid;
                }
            }

            tails[low] = value;
            if (low == length) {
                length++;
            }
        }
        return length;
    }
}
```

### Code Explanation

The lower-bound comparison is strict when discarding too-small tails. Equal values replace at the same length instead of extending. Only the filled prefix is searched.

## 6. Detailed Dry Run

### 6.1 Input

`nums = [10,9,2,5,3,7,101,18]`.

### 6.2 Initial State

Active length 0 and no valid tails.

### 6.3 Execution Trace

| Value | Lower-bound slot | Active tails after |
| --- | --- | --- |
| 10 | 0 | `[10]` |
| 9 | 0 | `[9]` |
| 2 | 0 | `[2]` |
| 5 | 1 | `[2,5]` |
| 3 | 1 | `[2,3]` |
| 7 | 2 | `[2,3,7]` |
| 101 | 3 | `[2,3,7,101]` |
| 18 | 3 | `[2,3,7,18]` |

### 6.4 Final State and Output

Return 4. Each active index represents an attained length, and no longer state has been created.

## 7. Correctness Reasoning

After a prefix of the input, each active tail is the exact minimum for its length. These minima increase strictly, as removing the last item of a longer witness gives a shorter witness with a smaller tail. For the new value x, let p be the first tail at least x. The length-p minimum tail, when p>0, is smaller than x, giving a witness of length p+1 ending at x. For shorter lengths, existing tails are already below x. For longer lengths, no predecessor of the necessary length ends below x, so x cannot improve those states. The replacement or append therefore preserves the minimum-tail invariant and the known maximal length.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| All equal | `[7,7,7]` | `1` | Equality cannot extend. |
| Decreasing | `[4,3,2,1]` | `1` | Repeated replacement of slot zero. |
| Increasing | `[-3,-2,0,1]` | `4` | Every value extends. |
| Alternating | `[0,1,0,3,2,3]` | `4` | Later smaller tails enable extension. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

A smaller tail dominates larger tails of the same subsequence length.

### 9.2 Problem-Solving Mental Model

Summarize the best possible predecessor for each length and find which length a new value can create.

### 9.3 Key Insight to Remember

Tail values are optimal endpoints represent independently attained lengths.

### 9.4 Common Mistakes and Pitfalls

Using the first strictly greater tail makes equal values extend the sequence. Treating the final tails as the actual chosen subsequence can violate input index order.

### 9.5 Interviewer Expectations

Derive the state transition, explain tail ordering, and account for strict inequality.

### 9.6 Pattern Transfer

Lower-bound search from LeetCode 35 — Search Insert Position locates the replacement boundary in the sorted tails.

### 9.7 Memory Hook

Keep the smallest ending value for every length.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(n log(n + 1)) worst case.** Each of n input values binary-searches a maintained tail prefix of at most n entries.

### 10.2 Space Complexity

**O(n) auxiliary.** One candidate tail slot per possible subsequence length. **O(1) output.** Return the maximum length.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(n log(n + 1)) worst case | Each of n input values binary-searches a maintained tail prefix of at most n entries. |
| Auxiliary Space | O(n) | One candidate tail slot per possible subsequence length. |
| Output Space | O(1) | Return the maximum length. |

## 11. Quick Revision Notes

- Pattern and state — lower bound over minimum tails.
- Invariant — each live slot stores the minimum feasible tail for its length.
- Boundary — equality replaces rather than appends.
- Pitfall — a tail summary is insufficient to reconstruct a specific subsequence.
- Time O(n log(n + 1)) worst case. Auxiliary space O(n).
- Keep the smallest ending value for every length.

## 12. References

- [LeetCode 300 — Longest Increasing Subsequence](https://leetcode.com/problems/longest-increasing-subsequence/description/)
