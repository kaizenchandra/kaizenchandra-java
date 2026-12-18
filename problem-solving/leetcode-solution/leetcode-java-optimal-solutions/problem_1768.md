# LeetCode 1768 — Merge Strings Alternately

## 1. Problem Statement

Form a new string by taking one character from `word1`, then one from `word2`, repeatedly, preserving the order of characters in each input. When either string ends, append the untouched suffix of the other. Start with `word1`. Both inputs stay unchanged.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 1768 |
| Difficulty | Easy |
| Primary Pattern | Two Pointers |
| Supporting Patterns | String construction |
| Data Structures | Strings and StringBuilder |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/merge-strings-alternately/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `"abc", "pqr"` | `"apbqcr"` | Every position is paired. |
| `"abcd", "pq"` | `"apbqcd"` | The remaining cd follows the alternating prefix. |

### Constraints

- The lengths of both words are between 1 and 100 inclusive.
- Both inputs consist of lowercase English letters.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

While both words have characters at the same index, that index contributes exactly two output characters. The next index starts the remainder on both sides, one of which is empty.

### 2.2 Pattern Recognition

Deterministic alternation and preserved internal order suggest walking in lockstep and appending a suffix after the shared range.

### 2.3 Optimal Strategy

Find the shorter length, append one pair per index up to that boundary, then append both suffix ranges. At most one suffix has any characters.

### 2.4 Why This Approach?

The total length is known, allowing preallocation. Appending a source range avoids allocating temporary substring objects and performs the required linear output work.

## 3. Interview Explanation

I'll split the result into the alternating prefix and the leftover suffix. Up to the shorter length, each index gives me two characters. I append the first word's character and then the second word's character for that index. When the shared prefix ends, one word is exhausted, so I append the remaining range from each word. The empty range contributes nothing and the longer word supplies its original suffix. I can pre-size the builder with the sum of the lengths because every character appears exactly once. This takes linear time in the combined length and uses that much space for the builder and result.

## 4. Step-by-Step Algorithm

1. Compute the smaller input length and allocate a builder of the combined capacity.
2. For every index below the shared length, append `word1[i]` followed by `word2[i]`.
3. Append each word's character range from the shared length through its own exclusive end.
4. Return the built string.

## 5. Optimal Java Solution

```java
class Solution {
    public String mergeAlternately(String word1, String word2) {
        int common = Math.min(word1.length(), word2.length());
        StringBuilder merged = new StringBuilder(word1.length() + word2.length());
        for (int i = 0; i < common; i++) {
            merged.append(word1.charAt(i)).append(word2.charAt(i));
        }
        merged.append(word1, common, word1.length());
        merged.append(word2, common, word2.length());
        return merged.toString();
    }
}
```

### Code Explanation

The common range protects both `charAt` calls. The final append ranges are valid even when their endpoints coincide.

## 6. Detailed Dry Run

### 6.1 Input

`word1 = "abcd"`, `word2 = "pq"`.

### 6.2 Initial State

Shared length 2. Builder capacity 6 and length 0.

### 6.3 Execution Trace

| Phase | Input characters | Output after |
| --- | --- | --- |
| Index 0 | a then p | `"ap"` |
| Index 1 | b then q | `"apbq"` |
| First suffix | cd | `"apbqcd"` |
| Second suffix | Empty | `"apbqcd"` |

### 6.4 Final State and Output

Return `"apbqcd"`. Both character orders are preserved.

## 7. Correctness Reasoning

After processing i pairs, the builder contains exactly the required alternating prefix up to both words' indices i−1. Appending the two characters at i extends it in the requested order. At the shared length, no more complete pairs are possible. Appending the only possible nonempty suffix adds all unconsumed characters, in their original order.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Both singleton | `"a","b"` | `"ab"` | Correct first word priority. |
| Second longer | `"ab","pqrs"` | `"apbqrs"` | Append the second suffix. |
| First longer | `"abcd","pq"` | `"apbqcd"` | Append the first suffix. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

The inputs contribute in lockstep until one is exhausted; leftover characters require no more alternation.

### 9.2 Problem-Solving Mental Model

Separate the range where both inputs can contribute from the tail where only one can.

### 9.3 Key Insight to Remember

One shared index handles every paired character.

### 9.4 Common Mistakes and Pitfalls

Starting with the second word changes the required sequence. Independent remaining loops starting at zero would append duplicate prefixes.

### 9.5 Interviewer Expectations

Handle both length imbalances and distinguish builder and output storage.

### 9.6 Pattern Transfer

LeetCode 88 — Merge Sorted Array also consumes two ordered sequences and finishes a remainder. Its next-source choice depends on values. Here it depends on alternating turns.

### 9.7 Memory Hook

Append paired characters, then the longer tail.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(m + n) worst case.** Copy each character from strings of lengths m and n once into the builder, then create the final string.

### 10.2 Space Complexity

**O(m + n) auxiliary.** The builder holds a separate output buffer of the combined length. **O(m + n) output.** The returned string contains all input characters.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(m + n) worst case | Copy each character from strings of lengths m and n once into the builder, then create the final string. |
| Auxiliary Space | O(m + n) | The builder holds a separate output buffer of the combined length. |
| Output Space | O(m + n) | The returned string contains all input characters. |

## 11. Quick Revision Notes

- Pattern and state — one shared cursor and a pre-sized builder.
- Invariant — every processed index contributes first-word then second-word characters.
- Boundary — equal lengths mean both suffix ranges are empty.
- Pitfall — start each suffix at the common length.
- Time O(m + n) worst case. Auxiliary space O(m + n).
- Append paired characters, then the longer tail.

## 12. References

- [LeetCode 1768 — Merge Strings Alternately](https://leetcode.com/problems/merge-strings-alternately/description/)
