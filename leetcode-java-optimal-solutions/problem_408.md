# LeetCode 408 — Valid Word Abbreviation

## 1. Problem Statement

Decide whether abbr can be formed from word by replacing disjoint, nonempty, nonadjacent stretches with their lengths. Keep literal letters in their original order. A numeric token denotes one consecutive skip and must start with a nonzero digit. A match must account for the entire word and abbreviation. Both strings remain unchanged.

### Problem Information

| Attribute | Details |
| --- | --- |
| LeetCode Number | 408 |
| Difficulty | Easy |
| Primary Pattern | Two Pointers |
| Supporting Patterns | Decimal token parsing, streaming validation |
| Data Structures | Input strings and scalar indices |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/valid-word-abbreviation/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| word="planet", abbr="p4t" | true | The skip covers "lane". |
| word="letter", abbr="l02ter" | false | The decimal token starts with zero. |

### Constraints

The official contract is premium-restricted. The bounds below are reported by the public technical reference and could not be checked directly on LeetCode. [LeetCode Wiki #408](https://leetcode.doocs.org/en/lc/408/)

- The public contract reference reports word lengths from 1 through 20 and abbreviation lengths from 1 through 10.
- The word uses lowercase English letters. The abbreviation uses lowercase English letters and decimal digits, with numeric tokens fitting a signed 32-bit integer.
- NeetCode's practice version lists higher length limits. The implementation also handles those lengths, but LeetCode's current official bounds remain unavailable.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

A literal determines one exact next letter. A maximal run of digits determines one exact skip. Neither token offers a choice, so two advancing cursors describe the only possible alignment.

### 2.2 Pattern Recognition

The task validates a compact representation rather than generating it. Consecutive digits form variable-length tokens, while literal characters align one-to-one with the unconsumed word suffix.

### 2.3 Optimal Strategy

Read the abbreviation from left to right. For literals, require equality at the current word cursor and advance by one. For digits, reject a leading zero, parse the full decimal run, and reject it as soon as its count exceeds the available letters. Advance the word cursor by the accepted count. At the end, require exact word consumption.

### 2.4 Why This Approach?

No expanded representation or substring allocation is necessary. A bounded skip check also prevents malformed large tokens from driving a cursor past the word.

## 3. Interview Explanation

I would use one index for the word and one for the abbreviation. When I read a letter in the abbreviation, it must match the next available word character, so I check equality and advance both indexes. A digit starts a different token. I reject zero as its first digit, then read the complete decimal number, because consecutive digits describe one skipped stretch. I can reject the skip as soon as its numeric value is greater than the number of letters left. Otherwise I advance only the word index by that count. At the end both strings must be fully accounted for. The algorithm follows the only possible token alignment, takes linear time in the abbreviation length, and uses constant extra space.

## 4. Step-by-Step Algorithm

1. Initialize the word and abbreviation cursors to zero.
2. When the next abbreviation character is a letter, require a word character at the cursor and compare them.
3. For a decimal token, reject a leading zero and accumulate successive digits in long, checking the skip against the remaining word length after each digit.
4. Advance the word cursor by the accepted token length.
5. After consuming the abbreviation, return whether the word cursor is exactly at the end.

## 5. Optimal Java Solution

```java
class Solution {
    public boolean validWordAbbreviation(String word, String abbr) {
        int wordIndex = 0;
        int tokenIndex = 0;
        while (tokenIndex < abbr.length()) {
            char token = abbr.charAt(tokenIndex);
            if (token < '0' || token > '9') {
                if (wordIndex == word.length() || word.charAt(wordIndex) != token) {
                    return false;
                }
                wordIndex++;
                tokenIndex++;
                continue;
            }
            if (token == '0') {
                return false;
            }
            long skip = 0;
            int remaining = word.length() - wordIndex;
            while (tokenIndex < abbr.length()) {
                char digit = abbr.charAt(tokenIndex);
                if (digit < '0' || digit > '9') {
                    break;
                }
                skip = 10 * skip + digit - '0';
                if (skip > remaining) {
                    return false;
                }
                tokenIndex++;
            }
            wordIndex += (int) skip;
        }
        return wordIndex == word.length();
    }
}
```

### Code Explanation

The decimal parser bounds skip before casting to int. A check for end-of-word guards every literal lookup. Reading the entire digit run ensures that 12 is one skip, rather than 1 followed by 2.

## 6. Detailed Dry Run

### 6.1 Input

word="submarine", abbr="s2m3ne".

### 6.2 Initial State

Both cursors are zero and there are nine word characters available.

### 6.3 Execution Trace

| Token | Word cursor before | Action | Word cursor after |
| --- | --- | --- | --- |
| s | 0 | Match s | 1 |
| 2 | 1 | Skip u,b | 3 |
| m | 3 | Match m | 4 |
| 3 | 4 | Skip a,r,i | 7 |
| n | 7 | Match n | 8 |
| e | 8 | Match e | 9 |

### 6.4 Final State and Output

Return true. The final word cursor is nine, and no abbreviation characters remain.

## 7. Correctness Reasoning

After each complete token, the consumed word prefix is exactly the prefix described by the consumed abbreviation. This holds for two empty prefixes. A literal either matches the unique next character and extends the alignment, or proves no match. A digit run is one number and its nonzero initial digit guarantees a positive skip without leading zeros. If the skip fits, extending the word prefix by that many characters preserves the alignment. If any partial count already exceeds the number of remaining letters, later digits cannot make it smaller. At termination the prefixes describe the full inputs exactly when both have been consumed.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Entire word skipped | "planet", "6" | true | A decimal token may cover the complete word. |
| Leading zero | "planet", "p04t" | false | A positive value with initial zero is invalid. |
| Zero skip | "a", "0a" | false | Removed spans must be nonempty. |
| Large skip | "a", "2147483647" | false | Reject before using an out-of-bounds index. |
| Word not consumed | "abcdef", "a3" | false | The final word position must equal its length. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Look for mixed literal and encoded-length tokens and exact alignment against a second string.

### 9.2 Problem-Solving Mental Model

Treat the abbreviation as a token stream and track how many original characters each token must account for.

### 9.3 Key Insight to Remember

Digits are a single maximal token, and each token's effect is forced.

### 9.4 Common Mistakes and Pitfalls

Reject leading zero even when the numeric value is positive. Require full word consumption and check bounds before matching literals.

### 9.5 Interviewer Expectations

Explain the unique alignment, multi-digit parsing, and guarding against out-of-bounds skips.

### 9.6 Pattern Transfer

The same scanning pattern applies to run-length validation and other encodings where literals and numeric tokens advance a source cursor.

### 9.7 Memory Hook

Match a literal or consume one checked skip.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(a) worst case.** Visit at most a abbreviation characters. Literal word positions are accessed directly and skipped runs cost one position update.

### 10.2 Space Complexity

**O(1) auxiliary.** Keep two indices and a bounded decimal accumulator. **O(1) output.** Return whether the abbreviation matches.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
| --- | --- | --- |
| Time Complexity | O(a) worst case | Visit at most a abbreviation characters. Literal word positions are accessed directly and skipped runs cost one position update. |
| Auxiliary Space | O(1) | Keep two indices and a bounded decimal accumulator. |
| Output Space | O(1) | Return whether the abbreviation matches. |

## 11. Quick Revision Notes

- Pattern: two cursors over a word and mixed tokens.
- A skip is the full maximal digit run and starts above zero.
- Success requires exact consumption.
- O(a) worst case time, O(1) auxiliary space.
- Match a literal or consume one checked skip.

## 12. References

- [LeetCode 408 — Valid Word Abbreviation (premium)](https://leetcode.com/problems/valid-word-abbreviation/description/)
- [LeetCode Wiki #408 — public contract and Java signature](https://leetcode.doocs.org/en/lc/408/)
- [NeetCode #408 — independent contract and practice version](https://neetcode.io/solutions/valid-word-abbreviation)
