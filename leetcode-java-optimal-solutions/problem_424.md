# LeetCode 424 — Longest Repeating Character Replacement

## 1. Problem Statement

Given an uppercase string s and a budget k, choose up to k positions and change each selected character to any uppercase letter. Return the maximum length of a contiguous substring that can become all one letter. The method keeps the original string unchanged.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 424 |
| Difficulty | Medium |
| Primary Pattern | Sliding Window |
| Supporting Patterns | Frequency counting; monotone length |
| Data Structures | Primitive counts and scalar bounds |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/longest-repeating-character-replacement/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `"ABAB", k=2` | `4` | Change the two B characters to A or vice versa. |
| `"AABABBA", k=1` | `4` | The prefix AABA can become AAAA. |

### Constraints

- `1 <= s.length() <= 100,000`, all letters are uppercase English, and `0 <= k <= s.length()`.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

For a fixed window the fewest replacements equal its length minus its most common letter count. For the maximum length only, it suffices to store the largest frequency ever reached during expansion.

### 2.2 Pattern Recognition

The goal asks for the longest contiguous range under a replace budget. A fixed alphabet supports incremental counts, and keeping only the best length permits a monotone historical maximum.

### 2.3 Optimal Strategy

Expand right by one and update the historical maximum count. If the window is longer than that count plus k, drop exactly one character from the left. Return the final window length.

### 2.4 Why This Approach?

A decrease in the true maximum need not be tracked because the algorithm never returns a concrete substring. Every increase in retained length is certified by a prior occurrence of enough equal characters.

## 3. Interview Explanation

A window can be made uniform by keeping all copies of its most frequent character and replacing the rest. I'll maintain the frequency table with two pointers. I also remember the highest frequency I've seen during expansions, even if some copies later leave the window. I'll allow the window length to grow only while it stays at most that high-water count plus k. If an expansion would exceed it, I drop one position from the left, so the candidate length never decreases. The important distinction is that I return a length. When the stored maximum was reached, there really was a window with that many copies, and it can witness a valid interval up to the allowed length. This gives a linear scan with constant extra space.

## 4. Step-by-Step Algorithm

1. Start with zero counts, left zero, and historical maximum zero.
2. For each right endpoint, increase its letter's count and update the historical maximum.
3. If `right-left+1 - maxFrequency > k`, decrement the outgoing left letter's count and move left once.
4. Return `s.length() - left`, the final retained length.

## 5. Optimal Java Solution

```java
class Solution {
    public int characterReplacement(String s, int k) {
        int[] frequency = new int[26];
        int left = 0;
        int maxFrequency = 0;
        for (int right = 0; right < s.length(); right++) {
            int added = s.charAt(right) - 'A';
            maxFrequency = Math.max(maxFrequency, ++frequency[added]);
            if (right - left + 1 - maxFrequency > k) {
                frequency[s.charAt(left++) - 'A']--;
            }
        }
        return s.length() - left;
    }
}
```

### Code Explanation

`maxFrequency` never decreases. A single removal after an invalid expansion restores the relaxed bound because length grew by exactly one, and the historical maximum did not decrease.

## 6. Detailed Dry Run

### 6.1 Input

`s = "AABABBA", k=1`.

### 6.2 Initial State

All counts zero, left 0, maximum zero.

### 6.3 Execution Trace

| Right, letter | Historical max | Left action | Retained length |
| --- | --- | --- | --- |
| 0, A | 1 | Keep left 0 | 1 |
| 1, A | 2 | Keep left 0 | 2 |
| 2, B | 2 | Keep left 0 | 3 |
| 3, A | 3 | Keep left 0 | 4 |
| 4, B | 3 | Drop the A at 0 | 4 |
| 5, B | 3 | Drop the A at 1 | 4 |
| 6, A | 3 | Drop the B at 2 | 4 |

### 6.4 Final State and Output

Return 4. The window AABA at right 3 is a valid witness, even though later retained windows may use a stale frequency maximum.

## 7. Correctness Reasoning

At all times the saved maximum is at least the actual maximum in the active window. Consider any feasible interval `[a,b]`. The algorithm cannot first move left past a before reaching b, because once left equals a, every prefix `[a,right]` through b is feasible and therefore passes the relaxed historical test. Thus the final nondecreasing length is at least the optimum. For the reverse bound, take a positive saved maximum M used at a retained length L. The last time M increased, the previous length satisfied its bound with at most M−1; adding one character made the window contain M equal copies while its length remained at most M+k. That actual witness length never exceeds L because retained length is nondecreasing. Extend its interval to length L inside s. It contains at least M equal copies and needs at most L−M≤k changes. Every reported length is therefore attainable.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| No changes | `"ABBBA",0` | `3` | Finds the longest existing run. |
| All characters changeable | `"ABCD",4` | `4` | Whole source qualifies. |
| One letter | `"Z",0` | `1` | Minimal bound. |
| Stale maximum | `"AABABBA",1` | `4` | A later candidate window itself need not be valid. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

The constraint is a replace budget and the output is a longest length, so a historical maximum can safely summarize progress.

### 9.2 Problem-Solving Mental Model

Separate what must be exact for current feasibility from what suffices to certify the best length.

### 9.3 Key Insight to Remember

A saved frequency can witness a length even after its original window is gone.

### 9.4 Common Mistakes and Pitfalls

Interpreting a stale-max current window as an actual output substring is incorrect. Using distinct-letter counts instead of multiplicities changes the budget.

### 9.5 Interviewer Expectations

Explain why the relaxed bound neither loses the optimum nor reports an infeasible length.

### 9.6 Pattern Transfer

LeetCode 76 — Minimum Window Substring must know current coverage exactly, because it saves a concrete range rather than only a maximum length.

### 9.7 Memory Hook

Grow only when the length has enough equal-letter support.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**Θ(n) worst case.** Both window boundaries move forward through n positions and each update is constant time.

### 10.2 Space Complexity

**O(1) auxiliary.** The frequency table has 26 entries. **O(1) output.** Return one length.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | Θ(n) worst case | Both window boundaries move forward through n positions and each update is constant time. |
| Auxiliary Space | O(1) | The frequency table has 26 entries. |
| Output Space | O(1) | Return one length. |

## 11. Quick Revision Notes

- Pattern and state — fixed alphabet counts and historical maximum frequency.
- Invariant — retained length never decreases and satisfies the relaxed bound.
- Boundary — k may be zero.
- Pitfall — the final window need not itself realize the returned length.
- Time Θ(n) worst case. Auxiliary space O(1).
- Grow only when the length has enough equal-letter support.

## 12. References

- [LeetCode 424 — Longest Repeating Character Replacement](https://leetcode.com/problems/longest-repeating-character-replacement/description/)
