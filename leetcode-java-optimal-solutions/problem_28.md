# LeetCode 28 — Find the Index of the First Occurrence in a String

## 1. Problem Statement

Return the zero-based start index of the first contiguous occurrence of `needle` in `haystack`. Return −1 when no occurrence exists. Neither string is modified.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 28 |
| Difficulty | Easy |
| Primary Pattern | KMP Algorithm |
| Supporting Patterns | Prefix function; String Matching |
| Data Structures | Pattern prefix-length array |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/find-the-index-of-the-first-occurrence-in-a-string/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `haystack = "sadbutsad", needle = "sad"` | `0` | The first match starts before the later occurrence. |
| `haystack = "leetcode", needle = "leeto"` | `-1` | The characters do not form the requested contiguous pattern. |

### Constraints

- Both strings contain 1 through 10,000 lowercase English characters. The pattern can be longer than the text.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

A near-match may end in a shorter prefix of the pattern. On failure, that overlapping prefix stays matched and the current text character can be tried against it without moving the text cursor backward.

### 2.2 Pattern Recognition

Repeated prefixes can make restarting a substring search expensive. Exact matching with a deterministic linear bound suggests a table of proper prefixes that also occur as suffixes.

### 2.3 Optimal Strategy

Precompute the longest proper border of every pattern prefix. During the scan carry the length of the matched pattern prefix and follow shorter borders on mismatches until the current character fits or no candidate remains.

### 2.4 Why This Approach?

The border table replaces repeated comparisons against already-consumed text and handles overlaps. The approach uses linear pattern storage to keep the state transition easy to derive and audit.

## 3. Interview Explanation

I want to avoid rechecking characters when a match fails near the end of a pattern. I'll preprocess the pattern to learn the longest proper prefix that is also a suffix of each prefix. During the search I track how many pattern characters match the suffix of the text I've read. On a mismatch, I'll use that table to shorten the matched piece to a border and retry the same text character. I can do that because the suffix corresponding to the border is still equal to the pattern's prefix. When the matched length reaches the full pattern length, I return its start. I'm scanning endpoints in order, so that's the first occurrence. Preprocessing and search are linear overall, with space proportional to the pattern length.

## 4. Step-by-Step Algorithm

1. Return −1 immediately if the pattern is longer than the text.
2. For each pattern index after zero, start with the previous matched border length. Follow smaller borders on a mismatch, extend on a match, and store the resulting border length.
3. For every text character, use the same fallback rule against the pattern. Extend the matched length on equality.
4. Return `i - needle.length() + 1` at the first complete match. Return −1 if the scan ends before that.

## 5. Optimal Java Solution

```java
class Solution {
    public int strStr(String haystack, String needle) {
        if (needle.length() > haystack.length()) {
            return -1;
        }

        int[] border = new int[needle.length()];
        int matched = 0;
        for (int i = 1; i < needle.length(); i++) {
            char current = needle.charAt(i);
            while (matched > 0 && needle.charAt(matched) != current) {
                matched = border[matched - 1];
            }
            if (needle.charAt(matched) == current) {
                matched++;
            }
            border[i] = matched;
        }

        matched = 0;
        for (int i = 0; i < haystack.length(); i++) {
            char current = haystack.charAt(i);
            while (matched > 0 && needle.charAt(matched) != current) {
                matched = border[matched - 1];
            }
            if (needle.charAt(matched) == current) {
                matched++;
                if (matched == needle.length()) {
                    return i - matched + 1;
                }
            }
        }
        return -1;
    }
}
```

### Code Explanation

`border[i]` describes `needle[0..i]`. If a prefix of length matched fails, the next candidate is `border[matched - 1]`. The search returns immediately on completing the pattern, so the next comparison never indexes beyond its end.

## 6. Detailed Dry Run

### 6.1 Input

`haystack = "abababac"`, `needle = "ababac"`.

### 6.2 Initial State

The pattern's border table is `[0,0,1,2,3,0]`. At its last c, construction followed border lengths 3 → 1 → 0 before storing 0. The text scan starts with matched length 0.

### 6.3 Execution Trace

| Text index | Character | Matched before | Fall back or extend | Matched after |
| --- | --- | --- | --- | --- |
| 0 | a | 0 | Extend | 1 |
| 1 | b | 1 | Extend | 2 |
| 2 | a | 2 | Extend | 3 |
| 3 | b | 3 | Extend | 4 |
| 4 | a | 4 | Extend | 5 |
| 5 | b | 5 | Fall back to 3, then extend | 4 |
| 6 | a | 4 | Extend | 5 |
| 7 | c | 5 | Extend and return | 6 |

### 6.4 Final State and Output

Return `7 - 6 + 1 = 2`. The overlapping candidate that starts at index 2 survives the mismatch at index 5.

## 7. Correctness Reasoning

Before consuming a character, matched is the longest pattern prefix that is a suffix of the scanned text. When its extension fails, all possible shorter matching suffixes are borders of that matched prefix. Following longest-proper-border links visits them from longest to shortest. Extending the first feasible one therefore reestablishes the invariant. The same border reasoning builds the table on the pattern itself, starting from its previous longest proper border. A complete match at the earliest ending position has the earliest start because all occurrences have the same length.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Pattern longer | `"ab","abc"` | `-1` | No window fits. |
| Repeated prefix | `"aaaaab","aaab"` | `2` | Fallback retains overlap. |
| Exact match | `"a","a"` | `0` | Pattern length one. |
| Absent | `"abab","baa"` | `-1` | End with only a partial match. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

The input asks for exact substring matching and patterns can contain repeating borders.

### 9.2 Problem-Solving Mental Model

At a failed comparison, identify what is still known about a suffix of the already-matched text.

### 9.3 Key Insight to Remember

The fallback length is a border of the matched pattern prefix.

### 9.4 Common Mistakes and Pitfalls

Resetting to zero after every mismatch loses overlaps. Advancing the text index inside the fallback loop skips a possible match.

### 9.5 Interviewer Expectations

Define the border table precisely and give a linear-time argument despite the nested fallback loop.

### 9.6 Pattern Transfer

Prefix-function tables can detect repeated string structure and preserve matcher state when text arrives in chunks.

### 9.7 Memory Hook

Shorten the match without rereading the text.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(m + n) worst case.** Build n border entries and scan m text characters. A fallback strictly decreases the active matched length, which rises at most once per consumed character.

### 10.2 Space Complexity

**O(n) auxiliary.** Store one prefix-function entry per pattern character. **O(1) output.** Return one index.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(m + n) worst case | Build n border entries and scan m text characters. A fallback strictly decreases the active matched length, which rises at most once per consumed character. |
| Auxiliary Space | O(n) | Store one prefix-function entry per pattern character. |
| Output Space | O(1) | Return one index. |

## 11. Quick Revision Notes

- Pattern and state — KMP border links and matched prefix length.
- Invariant — matched is the longest compatible suffix.
- Boundary — stop immediately at the earliest complete match.
- Pitfall — fall back through matched−1 to the proper border.
- Time O(m + n) worst case. Auxiliary space O(n).
- Shorten the match without rereading the text.

## 12. References

- [LeetCode 28 — Find the Index of the First Occurrence in a String](https://leetcode.com/problems/find-the-index-of-the-first-occurrence-in-a-string/description/)
- [Prefix function and Knuth–Morris–Pratt](https://cp-algorithms.com/string/prefix-function.html)
