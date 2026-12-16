# LeetCode 32 — Longest Valid Parentheses

## 1. Problem Statement

Return the length of the longest contiguous substring of s that is a well-formed parentheses string. Return zero when none exists. The string is unchanged.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 32 |
| Difficulty | Hard |
| Primary Pattern | Two Pointers |
| Supporting Patterns | Bidirectional balance scans |
| Data Structures | Scalar counters |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/longest-valid-parentheses/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `"(()"` | 2 | The final two characters form a valid pair. |
| `")()())"` | 4 | The substring ()() is valid. |

### Constraints

- `0 <= s.length() <= 30,000`, and every character is an open or close parenthesis.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

A prefix with too many closes prevents a valid substring from crossing that boundary. Scanning backward gives the symmetric reset for an opener that cannot find a close to its right.

### 2.2 Pattern Recognition

Only a length is needed, and unmatched delimiters divide the string into independent regions. Two directional counters can find the largest balanced region without storing indices.

### 2.3 Optimal Strategy

Scan left to right, counting opens and closes and resetting when closes exceeds opens. Update the result on equality. Repeat right to left, resetting instead when opens exceeds closes.

### 2.4 Why This Approach?

The reverse pass handles a valid suffix hidden behind surplus openings in the forward pass. Fixed counters replace an index stack.

## 3. Interview Explanation

I’ll scan the string twice. From left to right, I count opens and closes since the last reset. If closes ever outnumber opens, the newest close cannot be matched from this region and I reset both counts. When they are equal, the region since the reset is a valid candidate. That scan can miss a valid substring after an unmatched opener, as in an opening followed by a balanced pair. So I also scan right to left and use the symmetric reset when opens outnumber closes. Equal counts then identify valid candidates from that direction. Between the two scans I cover the balanced regions separated by unmatched delimiters, using linear time and constant extra space.

## 4. Step-by-Step Algorithm

1. Initialize both counts and the result to zero.
2. Scan forward. Increment the selected count, measure equal counts, and reset when closes exceed opens.
3. Reset the counts before scanning backward. Again measure equal counts, this time resetting when opens exceed closes.
4. Return the largest length measured across both scans.

## 5. Optimal Java Solution

```java
class Solution {
    public int longestValidParentheses(String s) {
        int best = 0;
        int open = 0;
        int close = 0;
        for (int i = 0; i < s.length(); i++) {
            if (s.charAt(i) == '(') {
                open++;
            } else {
                close++;
            }
            if (open == close) {
                best = Math.max(best, 2 * open);
            } else if (close > open) {
                open = 0;
                close = 0;
            }
        }

        open = 0;
        close = 0;
        for (int i = s.length() - 1; i >= 0; i--) {
            if (s.charAt(i) == '(') {
                open++;
            } else {
                close++;
            }
            if (open == close) {
                best = Math.max(best, 2 * open);
            } else if (open > close) {
                open = 0;
                close = 0;
            }
        }
        return best;
    }
}
```

### Code Explanation

In the forward scan, equality after no overflow of closes guarantees balanced prefixes. In the backward scan equality plus suffix safety yields the symmetric condition.

## 6. Detailed Dry Run

### 6.1 Input

`s="(()"`.

### 6.2 Initial State

Open count 0, close count 0, best length 0.

### 6.3 Execution Trace

| Direction and index | Character | Counts (open,close) | Result |
| --- | --- | --- | --- |
| Forward 0 | ( | 1,0 | 0 |
| Forward 1 | ( | 2,0 | 0 |
| Forward 2 | ) | 2,1 | 0 |
| Backward 2 | ) | 0,1 | 0 |
| Backward 1 | ( | 1,1 | 2 |
| Backward 0 | ( | 2,1 | Reset, preserve 2. |

### 6.4 Final State and Output

Return 2, corresponding to the final two characters.

## 7. Correctness Reasoning

Under standard greedy pairing, unmatched closes precede all unmatched opens. No valid substring can include an unmatched delimiter: every pair inside a balanced substring can be canceled locally, leaving each globally unmatched delimiter outside it. The gaps between consecutive unmatched positions are therefore the maximal balanced regions. The forward scan resets at exactly the unmatched closes, and measures every complete balanced gap up to and including the gap before the first unmatched open. The reverse scan resets at the unmatched opens, measuring the other gaps, including the suffix after the last one. Every measured equality is a valid substring because its scan has had no imbalance of the invalid kind since the reset. Hence the largest measurement is exact.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Empty | `""` | 0 | No candidates. |
| Only openings | `"((("` | 0 | Backward resets. |
| Unmatched closes | `")()())"` | 4 | Forward resets bracket a valid region. |
| Nested pair | `"(())"` | 4 | Entire string is balanced. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

The objective is longest contiguous balanced text, and excess delimiters on either side can mask an answer.

### 9.2 Problem-Solving Mental Model

Identify when the examined range can never belong to a valid prefix or suffix.

### 9.3 Key Insight to Remember

Forward clears excess closes, while backward clears excess opens.

### 9.4 Common Mistakes and Pitfalls

Using one pass alone misses one imbalance direction. Equal totals alone do not guarantee validity unless the prefix or suffix condition has been maintained.

### 9.5 Interviewer Expectations

Explain why two passes are needed and how the reset rule excludes bad delimiters.

### 9.6 Pattern Transfer

LeetCode 921 — Minimum Add to Make Parentheses Valid also recognizes forced prefix deficits, but its objective is repair count.

### 9.7 Memory Hook

Count forward through closes and backward through opens.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**Θ(n) worst case.** Read all n positions in each of two directions.

### 10.2 Space Complexity

**O(1) auxiliary.** Maintain only open and close counts and the longest length. **O(1) output.** Return one length.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | Θ(n) worst case | Read all n positions in each of two directions. |
| Auxiliary Space | O(1) | Maintain only open and close counts and the longest length. |
| Output Space | O(1) | Return one length. |

## 11. Quick Revision Notes

- Pattern and state — opposite-direction balance scans.
- Invariant — each equality candidate has no violating prefix or suffix in its scan.
- Boundary — empty returns zero.
- Pitfall — swap the inequality when reversing direction.
- Time Θ(n) worst case. Auxiliary space O(1).
- Count forward through closes and backward through opens.

## 12. References

- [LeetCode 32 — Longest Valid Parentheses](https://leetcode.com/problems/longest-valid-parentheses/description/)
