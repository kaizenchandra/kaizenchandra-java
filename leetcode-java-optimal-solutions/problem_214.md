# LeetCode 214 — Shortest Palindrome

## 1. Problem Statement

Return a shortest palindrome that can be obtained by adding characters before the given lowercase string s. Keep the entire original string as the unchanged suffix. An empty string is already a palindrome.

### Problem Information

| Attribute | Details |
| --- | --- |
| LeetCode Number | 214 |
| Difficulty | Hard |
| Primary Pattern | KMP Algorithm |
| Supporting Patterns | Prefix function, string reversal |
| Data Structures | Primitive prefix table and output builder |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/shortest-palindrome/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| "aacecaaa" | "aaacecaaa" | The initial seven characters are palindromic, so the last a needs one matching a in front. |
| "abcd" | "dcbabcd" | The longest palindromic prefix is a, and the rest needs mirroring. |

### Constraints

- 0 ≤ s.length ≤ 50,000 and s consists only of lowercase English letters.
- A linear-time exact match avoids checking all potential prefixes independently.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

Any added prefix must mirror a suffix of s, leaving the unaffected original prefix itself palindromic. Maximizing that prefix minimizes the number of added characters. A palindromic prefix equals the suffix of the reverse string with the same length.

### 2.2 Pattern Recognition

Only prepending is permitted, so the palindrome must hinge on an original prefix. This turns the search into finding the longest prefix of s that is a suffix of reversed s, a KMP state after scanning the reverse.

### 2.3 Optimal Strategy

Build the KMP prefix table for s. Scan characters of s from right to left as the text and update the length matched from the start of s. After the scan this length is the longest palindromic prefix. Append the remaining original suffix in reverse order followed by the whole original string.

### 2.4 Why This Approach?

The prefix table supplies mismatch fallbacks without rescanning characters or using probabilistic hashing. Reading reversed positions avoids building a separate reverse input or separator string.

## 3. Interview Explanation

I would first identify which portion of the input can stay unmatched by any added characters. Since additions go only at the front, the characters we add must mirror the original suffix. The remaining original prefix has to be a palindrome, so I want the longest such prefix. A prefix is palindromic exactly when it matches the equally long suffix of the reversed string. I would build the KMP prefix function for the original and then scan its characters backward as the search text. The match length at the end is the longest prefix that is a suffix of what I scanned. I prepend the reverse of the unmatched suffix and then append the original. The prefix construction, scan, and output are all linear in the input length.

## 4. Step-by-Step Algorithm

1. Return the input immediately for length zero or one.
2. Build the longest proper prefix/suffix lengths for the input by extending or falling back from the prior match.
3. Read the input from its last character to its first, keeping the longest prefix match at the end of the reversed text processed so far.
4. Return s directly if that match spans the whole string.
5. Append characters from the last original index down to the matched boundary, then append s.

## 5. Optimal Java Solution

```java
class Solution {
    public String shortestPalindrome(String s) {
        int length = s.length();
        if (length < 2) {
            return s;
        }
        int[] prefix = new int[length];
        for (int i = 1; i < length; i++) {
            prefix[i] = extend(s, prefix, prefix[i - 1], s.charAt(i));
        }

        int matched = 0;
        for (int i = length - 1; i >= 0; i--) {
            matched = extend(s, prefix, matched, s.charAt(i));
        }
        if (matched == length) {
            return s;
        }
        StringBuilder result = new StringBuilder(2 * length - matched);
        for (int i = length - 1; i >= matched; i--) {
            result.append(s.charAt(i));
        }
        return result.append(s).toString();
    }

    private int extend(String pattern, int[] prefix, int matched, char next) {
        while (matched > 0 && pattern.charAt(matched) != next) {
            matched = prefix[matched - 1];
        }
        return pattern.charAt(matched) == next ? matched + 1 : matched;
    }
}
```

### Code Explanation

The prefix array links each matched prefix to its longest proper border. In the reverse scan a full-length match is only possible after the last character, because the scan itself has n characters. Thus s.charAt(matched) is always valid while any input remains.

## 6. Detailed Dry Run

### 6.1 Input

s = "aacecaaa".

### 6.2 Initial State

The prefix table is [0,1,0,0,0,1,2,2] and the reverse scan starts with matched = 0.

### 6.3 Execution Trace

| Original index | Character | Fallback when needed | Match length afterwards |
| --- | --- | --- | --- |
| 7 | a | None | 1 |
| 6 | a | None | 2 |
| 5 | a | 2→1 | 2 |
| 4 | c | None | 3 |
| 3 | e | None | 4 |
| 2 | c | None | 5 |
| 1 | a | None | 6 |
| 0 | a | None | 7 |

### 6.4 Final State and Output

The longest palindromic prefix is "aacecaa". Reverse the remaining suffix "a" and prepend it to get "aaacecaaa".

## 7. Correctness Reasoning

If s is nonempty, mirroring all but its first character provides a palindrome with at most n−1 additions. For any optimal construction with k<n additions, the new prefix is forced to reverse the last k characters of s, and the remaining first n−k characters of s must themselves be palindromic. Conversely, this construction works for every palindromic prefix. A prefix of length d equals the length-d suffix of reverse(s) exactly when it equals its own reversal. The KMP invariant keeps the longest prefix that is a suffix of the scanned text, using failure links to examine all shorter borders on a mismatch. At the end the matched length is therefore the largest possible d and the construction uses the fewest additions.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Empty | "" | "" | Return without indexing. |
| Already palindrome | "abba" | "abba" | Full match and no new characters. |
| Repeated border | "aacecaaa" | "aaacecaaa" | Exercises a KMP fallback. |
| Single-letter prefix | "abcd" | "dcbabcd" | Maximum additions for length four. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Look for one-sided palindrome construction and longest matching prefixes or suffixes.

### 9.2 Problem-Solving Mental Model

Work inward from the palindrome's outer ends. Identify which original portion must already mirror itself, then recast it as border matching.

### 9.3 Key Insight to Remember

At the end of scanning reverse(s), the KMP match length is the longest palindromic prefix of s.

### 9.4 Common Mistakes and Pitfalls

Use the final match length instead of the maximum at any intermediate point. Reverse only the suffix following the palindromic prefix.

### 9.5 Interviewer Expectations

Justify the prefix characterization and explain why a mismatch can fall back using a previously computed border.

### 9.6 Pattern Transfer

KMP prefix matching also helps find the longest overlap when one string must be extended by a prefix or suffix of another.

### 9.7 Memory Hook

Match the reverse, then mirror only the unmatched suffix.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**Θ(n).** Build the n-entry prefix function, scan n characters in reverse with amortized constant work per character, and construct at most 2n characters.

### 10.2 Space Complexity

**O(n) auxiliary.** The prefix table and temporary builder take linear space. The scan uses the original string in reverse order. **O(n) worst case output.** The returned palindrome has length between n and 2n−1 for nonempty input.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
| --- | --- | --- |
| Time Complexity | Θ(n) | Build the n-entry prefix function, scan n characters in reverse with amortized constant work per character, and construct at most 2n characters. |
| Auxiliary Space | O(n) | The prefix table and temporary builder take linear space. The scan uses the original string in reverse order. |
| Output Space | O(n) worst case | The returned palindrome has length between n and 2n−1 for nonempty input. |

## 11. Quick Revision Notes

- Pattern: KMP longest prefix/suffix overlap.
- A valid added portion mirrors the suffix after the longest palindromic prefix.
- Use the final KMP state, not an intermediate maximum.
- Θ(n) time, O(n) auxiliary space.
- Match the reverse, then mirror only the unmatched suffix.

## 12. References

- [LeetCode 214 — Shortest Palindrome](https://leetcode.com/problems/shortest-palindrome/description/)
