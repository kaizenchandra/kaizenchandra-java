# LeetCode 44 — Wildcard Matching

## 1. Problem Statement

Match the entire lowercase input string s to pattern p. A lowercase pattern character matches itself, `?` consumes exactly one character, and `*` consumes any number of characters including zero. Return whether all text and pattern are consumed consistently.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 44 |
| Difficulty | Hard |
| Primary Pattern | Greedy Algorithms |
| Supporting Patterns | Two pointers, local backtracking |
| Data Structures | Text cursor, pattern cursor, most recent star checkpoint |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/wildcard-matching/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `s="adceb", p="*a*b"` | `true` | The first star consumes nothing and the second consumes dce. |
| `s="acdcb", p="a*c?b"` | `false` | No assignment makes the entire string match. |

### Constraints

- `0 ≤ s.length,p.length ≤ 2000`. Text contains lowercase English letters and pattern contains lowercase English letters plus ? and *.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

A run of literals and question marks after a star can be tried at successively later locations. If we reach another star at the earliest workable location, it can absorb any extra characters that a later match of the preceding run would leave behind.

### 2.2 Pattern Recognition

Only stars introduce variable-length choices. Fixed-width pattern blocks determine exactly which text slice a candidate aligns, and an unrestricted star supplies a retry point.

### 2.3 Optimal Strategy

Advance through equal characters or ?. Save each reached star and initially consume zero text characters for it. On a mismatch or exhausted pattern, enlarge the most recent star's text allocation by one and retry immediately after it. After text ends, accept only remaining stars.

### 2.4 Why This Approach?

One checkpoint supports the necessary retries without tracking older stars or storing a DP grid. The approach trades possible rescans for constant auxiliary memory and stays within the bounded product of lengths.

## 3. Interview Explanation

I would walk through text and pattern together. A matching literal or question mark consumes one character from each. When I meet a star, I first let it match nothing and save its position and the text endpoint. If a later character mismatches, I can extend that star by one character and try the following pattern again. I only need the latest star, because reaching it earlier is safe: it can absorb any extra text that a later alignment of the preceding part would have consumed. With no star available, a mismatch is final. After running out of text I skip any remaining stars, since only those can match an empty suffix. This uses constant auxiliary space. Repeated suffix scans give O(mn+m+n) worst-case time.

## 4. Step-by-Step Algorithm

1. Initialize both cursors at zero, and mark the star checkpoint as absent.
2. While text remains, consume both cursors when a literal or question mark matches.
3. When the pattern cursor sees a star, save its index and the current text position, then skip that star.
4. For any other mismatch, if a star is saved, increase its text endpoint by one and reset both cursors to retry after that star. If none exists, return false.
5. Skip any remaining stars and return whether the pattern is exhausted.

## 5. Optimal Java Solution

```java
class Solution {
    public boolean isMatch(String s, String p) {
        int text = 0;
        int pattern = 0;
        int star = -1;
        int starEnd = 0;
        while (text < s.length()) {
            if (pattern < p.length()
                    && (p.charAt(pattern) == '?' || p.charAt(pattern) == s.charAt(text))) {
                text++;
                pattern++;
            } else if (pattern < p.length() && p.charAt(pattern) == '*') {
                star = pattern++;
                starEnd = text;
            } else if (star >= 0) {
                text = ++starEnd;
                pattern = star + 1;
            } else {
                return false;
            }
        }
        while (pattern < p.length() && p.charAt(pattern) == '*') {
            pattern++;
        }
        return pattern == p.length();
    }
}
```

### Code Explanation

`starEnd` is the exclusive text endpoint for the most recently recorded star. On retry, `starEnd` advances before text restarts, preventing repeated examination of the same alignment.

## 6. Detailed Dry Run

### 6.1 Input

`s="adceb", p="*a*b"`.

### 6.2 Initial State

Text cursor is 0, pattern cursor is 0, no star has been recorded.

```mermaid
flowchart TD
    A["Scan matching text and pattern"] --> B{"Next pattern symbol is a star?"}
    B -->|Yes| C["Record it with empty consumption"]
    C --> A
    B -->|"Literal or question mark matches"| A
    B -->|Mismatch| D{"Saved star exists?"}
    D -->|Yes| E["Extend star and retry after it"]
    E --> A
    D -->|No| F["Return false"]
```

### 6.3 Execution Trace

| Before text, pattern | Pattern action | Saved star, star end | Next text, pattern |
| --- | --- | --- | --- |
| 0,0 | Save first * with empty cover | 0,0 | 0,1 |
| 0,1 | Match a | 0,0 | 1,2 |
| 1,2 | Save second * with empty cover | 2,1 | 1,3 |
| 1,3 | d differs from b; extend * | 2,2 | 2,3 |
| 2,3 | c differs from b; extend * | 2,3 | 3,3 |
| 3,3 | e differs from b; extend * | 2,4 | 4,3 |
| 4,3 | Match b | 2,4 | 5,4 |

### 6.4 Final State and Output

Both cursors reach their ends. Return true.

## 7. Correctness Reasoning

Before the first star, matching is fixed position by position. After a star, every trial chooses a possible text endpoint and a literal/? block then matches at a fixed alignment until failure or the next star. Retrying lengths in increasing order therefore misses no earlier match for this block. When another star is reached, any valid completion using a later alignment of the block also works from the earliest reached new star by making that new star absorb the intervening text. This justifies discarding older checkpoints. Without an available retry a mismatch is conclusive. Once the text is exhausted, only stars can match without text, so the final check is exact.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Both empty | `"", ""` | `true` | Complete empty match. |
| Empty with stars | `"", "**"` | `true` | All stars can consume nothing. |
| Empty with question mark | `"", "?"` | `false` | One character required. |
| Pattern finishes too early | `"ab", "a"` | `false` | Entire text must match. |
| Leading star retries | `"ab", "*b"` | `true` | Extend star to cover a. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

The only variable-width token matches any content, which permits dropping earlier checkpoints on reaching a newer one.

### 9.2 Problem-Solving Mental Model

Split the pattern mentally into fixed-width blocks separated by stars. Find each earliest usable alignment while allowing the most recent star to grow.

### 9.3 Key Insight to Remember

After reaching a newer star, its flexible length can compensate for any later position at which it could have been reached.

### 9.4 Common Mistakes and Pitfalls

A star can match zero characters. Retry even if the pattern ended while text remains, and check for trailing non-star tokens after consuming all text.

### 9.5 Interviewer Expectations

Prove the checkpoint reduction and report quadratic worst-case behavior when a fixed suffix is rescanned.

### 9.6 Pattern Transfer

Regular Expression Matching (10) uses different star semantics: its operator repeats a preceding atom, so the same unrestricted-star argument does not apply.

### 9.7 Memory Hook

Advance on exact matches; on failure grow the latest star.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(mn+m+n+1).** For text length m and pattern length n, each fallback increases the text endpoint assigned to the latest star. Between fallbacks the pattern advances at most n steps, and there are at most m endpoint increments. Some inputs require repeated scans of a long literal suffix.

### 10.2 Space Complexity

**O(1) auxiliary.** Maintain four scalar cursors, with no recursion, memo table, or pattern copy. **O(1) output.** Return a boolean.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(mn+m+n+1) | For text length m and pattern length n, each fallback increases the text endpoint assigned to the latest star. Between fallbacks the pattern advances at most n steps, and there are at most m endpoint increments. Some inputs require repeated scans of a long literal suffix. |
| Auxiliary Space | O(1) | Maintain four scalar cursors, with no recursion, memo table, or pattern copy. |
| Output Space | O(1) | Return a boolean. |

## 11. Quick Revision Notes

- Pattern: greedy alignment with one star checkpoint.
- The latest star retries increasing text endpoints.
- At the end only trailing stars may be skipped.
- Bounds: O(mn+m+n+1) time and O(1) space.
- Hook: extend the most recent star.
- Time O(mn+m+n+1). Auxiliary space O(1).
- Advance on exact matches; on failure grow the latest star.

## 12. References

- [LeetCode 44 — Wildcard Matching](https://leetcode.com/problems/wildcard-matching/description/)
