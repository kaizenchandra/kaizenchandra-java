# LeetCode 125 — Valid Palindrome

## 1. Problem Statement

Decide whether a string becomes a palindrome after ignoring every non-alphanumeric character and treating uppercase and lowercase letters as equivalent. Digits are compared literally. An empty normalized sequence is palindromic. The original input stays unchanged.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 125 |
| Difficulty | Easy |
| Primary Pattern | Two Pointers |
| Supporting Patterns | ASCII normalization |
| Data Structures | String and scalar indices |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/valid-palindrome/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `"A man, a plan, a canal: Panama"` | `true` | The filtered sequence reads the same in both directions. |
| `"race a car"` | `false` | The filtered sequence is `"raceacar"`, which has a mismatched mirrored pair. |
| `" "` | `true` | Filtering leaves no characters. |

### Constraints

- `1 <= s.length() <= 200,000`. The raw string is never empty.
- All input characters are printable ASCII. Within that domain Java's character helpers give the required letter, digit, and case behavior.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

A palindrome only requires comparing corresponding characters from both ends. Skipping punctuation and normalizing the case at the moment of comparison gives the same result as comparing the filtered string.

### 2.2 Pattern Recognition

The statement describes a transform followed by a symmetric test. Because the transform treats characters independently and preserves order, it can be applied lazily at the endpoints.

### 2.3 Optimal Strategy

Move two pointers inward. A non-alphanumeric endpoint moves alone. If both endpoints should be kept, compare their lowercase forms and move both on a match. A mismatch immediately fails.

### 2.4 Why This Approach?

The algorithm avoids constructing a normalized copy. For long matching strings, examining mirrored characters is necessary to verify the answer.

## 3. Interview Explanation

The problem is asking whether the sequence of letters and digits is symmetric after folding case. I can compare that sequence without building it. I'll start a pointer at each end of the original string. If the left character is punctuation or whitespace, I advance left. If the right character is excluded, I move right. When both characters are relevant, I compare their lowercase forms. A mismatch means the filtered string cannot be a palindrome. If they match, I consume the pair and continue. Once the pointers meet or cross there is at most one relevant center character left, so I return true. Each pointer travels only inward, which gives linear time and constant additional space.

## 4. Step-by-Step Algorithm

1. Start `left` and `right` at the first and last characters.
2. While left is below right, read both endpoint characters.
3. Skip left if it is non-alphanumeric. Otherwise skip right if it is non-alphanumeric.
4. For a pair of retained characters, return false if their lowercase forms differ. On equality move both pointers inward.
5. Return true once fewer than two positions remain.

## 5. Optimal Java Solution

```java
class Solution {
    public boolean isPalindrome(String s) {
        int left = 0;
        int right = s.length() - 1;

        while (left < right) {
            char first = s.charAt(left);
            char last = s.charAt(right);
            if (!Character.isLetterOrDigit(first)) {
                left++;
            } else if (!Character.isLetterOrDigit(last)) {
                right--;
            } else {
                if (Character.toLowerCase(first) != Character.toLowerCase(last)) {
                    return false;
                }
                left++;
                right--;
            }
        }
        return true;
    }
}
```

### Code Explanation

The skip branches consume one irrelevant character without disturbing the next relevant pair. The `left < right` condition bounds every character access and handles all-punctuation inputs.

## 6. Detailed Dry Run

### 6.1 Input

`s = "A, b!B a?"`.

### 6.2 Initial State

`left = 0`, `right = 8`.

### 6.3 Execution Trace

| Left, right | Characters | Action | New bounds |
| --- | --- | --- | --- |
| 0, 8 | A and ? | Skip right. | 0, 7 |
| 0, 7 | A and a | Match lowercase forms. | 1, 6 |
| 1, 6 | comma and space | Skip left. | 2, 6 |
| 2, 6 | space and space | Skip left. | 3, 6 |
| 3, 6 | b and space | Skip right. | 3, 5 |
| 3, 5 | b and B | Match lowercase forms. | 4, 4 |

### 6.4 Final State and Output

The remaining center is an exclamation mark and needs no comparison. The normalized string is `"abba"`, so the result is true.

## 7. Correctness Reasoning

Every removed retained character is part of a matched outer pair of the normalized sequence. Initially no pair has been examined. Skipping an excluded character does not change that sequence, and matching both retained endpoints removes one verified outer pair. If retained endpoints differ, they are corresponding positions in the normalized sequence, proving failure. On pointer convergence at most one raw position remains, so all required outer pairs have matched.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Only punctuation | `" . "` | `true` | Empty normalized sequence. |
| Digit mismatch | `"0P"` | `false` | Digits are retained. |
| Case and spacing | `"Aa "` | `true` | Normalize case and skip spaces. |
| Single retained character | `"A"` | `true` | No pair to check. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Case folding and filtering preserve the order of retained characters, and the comparison uses mirrored endpoints.

### 9.2 Problem-Solving Mental Model

Ask which transformed values must exist together. Each comparison needs just two characters, so normalize on demand.

### 9.3 Key Insight to Remember

An excluded character can be removed independently without changing any mirrored pair of retained characters.

### 9.4 Common Mistakes and Pitfalls

Ignoring digits changes the problem semantics. A skip loop that reads after its bounds cross can throw on punctuation-only input.

### 9.5 Interviewer Expectations

Handle ignored characters at both ends and explain why the meeting condition certifies success.

### 9.6 Pattern Transfer

LeetCode 9 — Palindrome Number compares mirrored digits through arithmetic. This string version can access both ends directly.

### 9.7 Memory Hook

Skip noise at the edges and compare the next meaningful pair.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(n) worst case.** Each of the n positions is advanced past at most once in the comparison or skip branch.

### 10.2 Space Complexity

**O(1) auxiliary.** Normalization is performed one compared pair at a time without a temporary string. **O(1) output.** Return one boolean.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(n) worst case | Each of the n positions is advanced past at most once in the comparison or skip branch. |
| Auxiliary Space | O(1) | Normalization is performed one compared pair at a time without a temporary string. |
| Output Space | O(1) | Return one boolean. |

## 11. Quick Revision Notes

- Pattern and state — inward pointers with lazy normalization.
- Invariant — every removed relevant pair matches.
- Boundary — no retained characters is a valid palindrome.
- Pitfall — treat digits as relevant and guard every read.
- Time O(n) worst case. Auxiliary space O(1).
- Skip noise at the edges and compare the next meaningful pair.

## 12. References

- [LeetCode 125 — Valid Palindrome](https://leetcode.com/problems/valid-palindrome/description/)
