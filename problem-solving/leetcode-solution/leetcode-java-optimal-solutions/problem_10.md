# LeetCode 10 — Regular Expression Matching

## 1. Problem Statement

Determine whether p matches all of s. A lowercase literal matches itself, a dot matches any single character, and an asterisk repeats its immediately preceding atom zero or more times. An atom is a lowercase literal or dot. The inputs stay unchanged.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 10 |
| Difficulty | Hard |
| Primary Pattern | Dynamic Programming |
| Supporting Patterns | Prefix states; rolling array |
| Data Structures | One boolean DP row |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/regular-expression-matching/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `"aa", "a"` | false | A partial match is insufficient. |
| `"ab", ".*"` | true | Repeating the dot consumes both letters. |
| `"aab", "c*a*b"` | true | Skip c, match two copies of a, then match b. |

### Constraints

- Both strings have lengths from 1 through 20. Text is lowercase English.
- The pattern uses lowercase letters, dot, and asterisk. Every asterisk has a valid preceding atom.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

The last atom of a pattern prefix either consumes a prescribed single character or, when starred, can be skipped or consume one character and remain available.

### 2.2 Pattern Recognition

Ambiguous repeated atoms give overlapping questions about how much text and pattern has been matched. Prefix DP covers all repeat counts with local transitions.

### 2.3 Optimal Strategy

Let D(i,j) say whether the first i text characters match the first j pattern symbols. A plain atom uses D(i−1,j−1) with a character match. A star uses D(i,j−2) to skip the pair or D(i−1,j) if its atom matches the last character. Initialize D(0,0) true and allow starred pairs to propagate matches for empty text.

### 2.4 Why This Approach?

Every prefix pair is evaluated once. Compression is possible because the transitions use only earlier slots in the current row and two states from the previous row.

## 3. Interview Explanation

I’ll define my state as whether a prefix of the pattern matches a prefix of the text. A normal atom must consume the last character, leaving the earlier prefixes to match. For an atom followed by star, I can skip the pair altogether or consume the last character with that atom and keep the star available. Those two cases cover any number of repeats. The empty-text row handles chains of starred pairs before any character is consumed. I can fill each row left to right and reuse one boolean array as long as I save the old same-column and diagonal values before overwriting them. The final state matches both complete strings. That costs time proportional to the product of their lengths and space proportional to the pattern length.

## 4. Step-by-Step Algorithm

1. Initialize the empty-text row, setting its first entry true and inheriting across starred pairs.
2. For each text character, save the old first entry as the diagonal and set the current first entry false.
3. Scan pattern columns left to right. Save the old slot before applying the plain or starred recurrence, then carry that old slot as the next diagonal.
4. Return the last DP slot.

## 5. Optimal Java Solution

```java
class Solution {
    public boolean isMatch(String s, String p) {
        boolean[] dp = new boolean[p.length() + 1];
        dp[0] = true;
        for (int j = 2; j <= p.length(); j++) {
            if (p.charAt(j - 1) == '*') {
                dp[j] = dp[j - 2];
            }
        }

        for (int i = 0; i < s.length(); i++) {
            char current = s.charAt(i);
            boolean diagonal = dp[0];
            dp[0] = false;
            for (int j = 1; j <= p.length(); j++) {
                boolean old = dp[j];
                char atom = p.charAt(j - 1);
                if (atom == '*') {
                    char repeated = p.charAt(j - 2);
                    dp[j] = dp[j - 2] || (old && (repeated == '.' || repeated == current));
                } else {
                    dp[j] = diagonal && (atom == '.' || atom == current);
                }
                diagonal = old;
            }
        }
        return dp[p.length()];
    }
}
```

### Code Explanation

At a star, the value two columns back already represents the current row. The saved old value is the previous row in the same column, allowing an additional repeat. The valid-pattern guarantee makes the atom lookup safe.

## 6. Detailed Dry Run

### 6.1 Input

`s="aab", p="c*a*b"`. Columns represent empty, c, c*, c*a, c*a*, and c*a*b.

### 6.2 Initial State

Empty-text row `[T,F,T,F,T,F]`.

```mermaid
flowchart LR
    A["D(i, j-2), skip"] --> C["D(i, j), starred atom"]
    B["D(i-1, j), repeat matching atom"] --> C
```

### 6.3 Execution Trace

| Text prefix | Row after update | Last relevant decision |
| --- | --- | --- |
| a | `[F,F,F,T,T,F]` | A plain a and a* both work after skipping c*. |
| aa | `[F,F,F,F,T,F]` | a* consumes another a using its old state. |
| aab | `[F,F,F,F,F,T]` | b extends the previous matching c*a* prefix. |

### 6.4 Final State and Output

Return true. The final state covers the entire text and pattern.

## 7. Correctness Reasoning

The empty-text base is correct because only starred atoms can match zero characters. With nonempty text, a plain atom consumes exactly one matching character, leaving the diagonal problem. A starred atom consumes either no characters, leaving the shorter pattern, or at least one. In the latter case its atom must match the last character, and removing that character leaves the same pattern free to use fewer repeats. These cases are exhaustive and valid in both directions. The update order supplies each of their states, so induction on the rows and columns proves the answer.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Literal mismatch | `"aa","a"` | false | Requires a full match. |
| Zero repeats | `"b","a*b"` | true | Skip both atom and star. |
| Multiple repeats | `"aaa","a*"` | true | Consume one character at a time. |
| Dot width | `"ab","."` | false | Plain dot consumes just one. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

A repeated atom creates multiple possible boundaries within the text.

### 9.2 Problem-Solving Mental Model

Resolve the last pattern atom and ask which smaller prefix pair remains.

### 9.3 Key Insight to Remember

Skip two pattern symbols, or consume text while retaining the star.

### 9.4 Common Mistakes and Pitfalls

Treating a star as an independent wildcard loses the atom restriction. Overwriting the diagonal before saving it reads the wrong row.

### 9.5 Interviewer Expectations

Derive both star cases and show why the empty-text row may contain true states.

### 9.6 Pattern Transfer

LeetCode 72 — Edit Distance uses similar prefix states and a saved previous-row diagonal.

### 9.7 Memory Hook

Skip the starred pair or consume one and keep it.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(mn) worst case.** For text length m and pattern length n, evaluate each pair of prefix lengths once.

### 10.2 Space Complexity

**O(n) auxiliary.** Reuse one pattern-length row and save two previous-row values. **O(1) output.** The output is a boolean.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(mn) worst case | For text length m and pattern length n, evaluate each pair of prefix lengths once. |
| Auxiliary Space | O(n) | Reuse one pattern-length row and save two previous-row values. |
| Output Space | O(1) | The output is a boolean. |

## 11. Quick Revision Notes

- Pattern and state — prefix-match DP.
- Invariant — overwritten slots describe the current text prefix.
- Boundary — starred pairs can disappear.
- Pitfall — distinguish same-column old state from current-row left state.
- Time O(mn) worst case. Auxiliary space O(n).
- Skip the starred pair or consume one and keep it.

## 12. References

- [LeetCode 10 — Regular Expression Matching](https://leetcode.com/problems/regular-expression-matching/description/)
