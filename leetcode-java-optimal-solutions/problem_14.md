# LeetCode 14 — Longest Common Prefix

## 1. Problem Statement

Return the longest string that begins every string in the input array `strs`. Return the empty string if the inputs have no common initial character or one of them is empty. The input order is preserved and the strings are unchanged.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 14 |
| Difficulty | Easy |
| Primary Pattern | Arrays and Strings |
| Supporting Patterns | Vertical scanning |
| Data Structures | String array |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/longest-common-prefix/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `["flower","flow","flight"]` | `"fl"` | All strings agree in the first two columns. |
| `["abc",""]` | `""` | A prefix shared with an empty word must be empty. |

### Constraints

- `1 <= strs.length <= 200`.
- `0 <= strs[i].length <= 200`.
- Every nonempty string contains only lowercase English letters. An empty word can terminate the scan at column zero.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

Every common prefix must be an initial segment of the first word. A mismatch or missing position anywhere in a column stops every longer prefix from being shared.

### 2.2 Pattern Recognition

“Common” and “prefix” together require agreement at the same offsets starting from zero. A position-wise scan exposes the first failure and can avoid reading most input characters when the actual prefix is short.

### 2.3 Optimal Strategy

Use the first string as the reference and check one column across all other strings at a time. Stop before the first column that is absent or differs. If all reference columns pass, give back the reference.

### 2.4 Why This Approach?

The scan validates only enough columns to certify the answer and why it cannot extend. On inputs of equally long identical strings, a discrepancy at any unchecked character could shorten the answer.

## 3. Interview Explanation

I can use the first word as a reference because a prefix of every word has to be a prefix of that one. I go through its characters from the beginning. For each index, I ask whether every other word is long enough and has the same character there. If one word fails either test, the indices before that one have already been confirmed and that's the longest prefix I can return. If I finish the reference, then the full reference is a shared prefix. This also covers an empty word and the case where there's only one word. With m words and a common prefix of length p, I check up to p successful columns and one failing column. Auxiliary space is constant, with space for the result if a substring is created.

## 4. Step-by-Step Algorithm

1. Take the first string as the reference and immediately return it for a one-string array.
2. For each reference column, save its character and check that index in every other word.
3. If any word ends at that column or has a different character, return the reference substring ending just before it.
4. Return the reference if every column passes.

## 5. Optimal Java Solution

```java
class Solution {
    public String longestCommonPrefix(String[] strs) {
        String reference = strs[0];
        if (strs.length == 1) {
            return reference;
        }

        for (int column = 0; column < reference.length(); column++) {
            char expected = reference.charAt(column);
            for (int row = 1; row < strs.length; row++) {
                String word = strs[row];
                if (column >= word.length() || word.charAt(column) != expected) {
                    return reference.substring(0, column);
                }
            }
        }
        return reference;
    }
}
```

### Code Explanation

Short-circuit evaluation of the length test protects `charAt`. The substring end is exclusive, so `substring(0, column)` contains precisely the confirmed characters.

## 6. Detailed Dry Run

### 6.1 Input

`strs = ["flower","flow","flight"]`.

### 6.2 Initial State

Reference `"flower"`, column 0, confirmed prefix `""`.

### 6.3 Execution Trace

| Column | Reference | flow | flight | Result |
| --- | --- | --- | --- | --- |
| 0 | f | f | f | Confirm `"f"`. |
| 1 | l | l | l | Confirm `"fl"`. |
| 2 | o | o | i | Return `"fl"`. |

### 6.4 Final State and Output

The first two characters agree across all words and the third characters differ, so `"fl"` is maximal.

## 7. Correctness Reasoning

Before a column is visited, all earlier columns match the reference in every word. The property holds vacuously at zero and is extended whenever the inner loop completes. A missing or mismatching character rules out every longer prefix. If the outer loop finishes, the reference is itself a common prefix and no prefix can exceed its length.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| One word | `["solo"]` | `"solo"` | Entire word is the prefix. |
| Empty later word | `["abc",""]` | `""` | Checks the bounds before access. |
| Word ends first | `["abc","ab"]` | `"ab"` | A shorter word stops the scan. |
| Differ at start | `["dog","cat"]` | `""` | Fails before accepting a character. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

A common prefix must contain matching characters in every column up to its endpoint.

### 9.2 Problem-Solving Mental Model

Think about the certificate for maximality. One mismatching or missing character in the next column is enough.

### 9.3 Key Insight to Remember

The earliest failed column is the answer's exclusive end.

### 9.4 Common Mistakes and Pitfalls

Comparing beyond a shorter word throws. Using `column + 1` as the substring end includes the failed position.

### 9.5 Interviewer Expectations

Handle empty strings, prefix-contained words, and the one-string case without sorting or modifying the input.

### 9.6 Pattern Transfer

In a trie for many prefix queries, sharing an edge means all words beneath that edge agree on the next character. A root-to-node path represents a prefix with no skipped positions.

### 9.7 Memory Hook

Scan down each column until the first disagreement.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(m · (p + 1)) worst case.** m is the number of strings and p is the answer length. Each successful column scans the other strings, and there is at most one unsuccessful column. A single string is returned directly.

### 10.2 Space Complexity

**O(1) auxiliary.** Only indices, one expected character and a reference to the first string are retained. **O(p) worst case output.** A partial result may copy p characters. Returning the original string or the empty literal needs no new character storage.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(m · (p + 1)) worst case | m is the number of strings and p is the answer length. Each successful column scans the other strings, and there is at most one unsuccessful column. A single string is returned directly. |
| Auxiliary Space | O(1) | Only indices, one expected character and a reference to the first string are retained. |
| Output Space | O(p) worst case | A partial result may copy p characters. Returning the original string or the empty literal needs no new character storage. |

## 11. Quick Revision Notes

- Pattern and state — vertical scan using the first string as reference.
- Invariant — every earlier column is shared by all words.
- Boundary — a shorter word can end the scan without a mismatch.
- Pitfall — guard the index before reading a character.
- Time O(m · (p + 1)) worst case. Auxiliary space O(1).
- Scan down each column until the first disagreement.

## 12. References

- [LeetCode 14 — Longest Common Prefix](https://leetcode.com/problems/longest-common-prefix/description/)
