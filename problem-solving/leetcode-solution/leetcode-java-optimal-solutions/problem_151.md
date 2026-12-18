# LeetCode 151 — Reverse Words in a String

## 1. Problem Statement

Reverse the order of words while preserving each word's character order. A word is a maximal non-space run. The output places one space between words and omits leading and trailing spaces. The Java input string is immutable.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 151 |
| Difficulty | Medium |
| Primary Pattern | Two Pointers |
| Supporting Patterns | Reverse scanning; tokenization |
| Data Structures | String and StringBuilder |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/reverse-words-in-a-string/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `"the sky is blue"` | `"blue is sky the"` | Word order reverses. |
| `"  hello   world  "` | `"world hello"` | Redundant spaces are removed. |

### Constraints

- `1 <= s.length() <= 10,000`.
- Only uppercase and lowercase English letters, digits, and spaces appear, and there is at least one word.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

Reading word boundaries from right to left exposes words in output order. Copy each discovered span forward within the word to preserve its spelling.

### 2.2 Pattern Recognition

The input mixes token order and internal character order. Reversing the scan direction lets an immutable string be consumed in the desired word order without building a token list.

### 2.3 Optimal Strategy

Skip spaces from the right, mark the exclusive end of the next word, scan back to its start, then append it as one range. Insert a single separator only when output already exists.

### 2.4 Why This Approach?

Boundary scanning avoids regex, temporary token allocation, and a second pass to reverse a token collection.

## 3. Interview Explanation

I want the words in reverse order but I want the letters inside each word to stay the same. I'll start at the end and skip spaces until I hit the end of a word. I mark that endpoint, continue backward over non-space characters, and now have the word's start and end. I append that range in the original direction, adding exactly one space first if the builder already has output. Then I repeat from the delimiter I reached. This handles leading, trailing, and repeated internal spaces with the same skip loop. Every input character participates in a linear scan and the builder uses space proportional to the output.

## 4. Step-by-Step Algorithm

1. Start the scan index at the last character and create an empty builder.
2. Skip spaces to the left. Stop if the scan reaches -1.
3. Set the word's exclusive end to the current index plus one, then scan backward through the word.
4. Append one space if the builder is nonempty, then append the range from the next index through the exclusive end.
5. Return the builder as a string after consuming all words.

## 5. Optimal Java Solution

```java
class Solution {
    public String reverseWords(String s) {
        StringBuilder result = new StringBuilder();
        int index = s.length() - 1;
        while (index >= 0) {
            while (index >= 0 && s.charAt(index) == ' ') {
                index--;
            }
            if (index < 0) {
                break;
            }

            int end = index + 1;
            while (index >= 0 && s.charAt(index) != ' ') {
                index--;
            }

            if (result.length() != 0) {
                result.append(' ');
            }
            result.append(s, index + 1, end);
        }
        return result.toString();
    }
}
```

### Code Explanation

Both scan loops check the index before reading characters. The final backward index points just before a word, so the append begins at `index + 1`.

## 6. Detailed Dry Run

### 6.1 Input

`s = "  Java  21 guide "`.

### 6.2 Initial State

Scan index 16, empty output.

### 6.3 Execution Trace

| Skipped space indices | Word range | Appended word | Result |
| --- | --- | --- | --- |
| 16 | `[11,16)` | guide | `"guide"` |
| 10 | `[8,10)` | 21 | `"guide 21"` |
| 7, 6 | `[2,6)` | Java | `"guide 21 Java"` |
| 1, 0 | No remaining word | — | `"guide 21 Java"` |

### 6.4 Final State and Output

Return `"guide 21 Java"`, with each original word intact and single separators.

## 7. Correctness Reasoning

After each append, the builder contains exactly the discovered suffix words in reverse order, with one separator per adjacent pair. Skipping spaces crosses no word. The backward word scan finds the whole next maximal non-space range and copies it forward within itself, preserving its characters. Appending it after the previously found words extends the reverse ordering, and the guarded separator keeps formatting canonical. The scan ends only after all words are consumed.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| One word with spaces | `"  hello  "` | `"hello"` | No separator is emitted. |
| Multiple separators | `"a good   example"` | `"example good a"` | Collapses adjacent spaces. |
| Digits and case | `"Java 21"` | `"21 Java"` | Characters inside words are untouched. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Token order changes, token contents stay the same, and input separators have irregular lengths.

### 9.2 Problem-Solving Mental Model

Choose the scan direction that produces tokens in their final order and use spans to preserve internal order.

### 9.3 Key Insight to Remember

Scanning backward discovers the next output word without reversing its spelling.

### 9.4 Common Mistakes and Pitfalls

Appending a space after each word leaves a trailing separator. Appending characters as they are visited reverses each word.

### 9.5 Interviewer Expectations

Handle all space boundaries uniformly and account for the builder's storage independently of the returned string.

### 9.6 Pattern Transfer

LeetCode 71 — Simplify Path also parses ranges without building intermediate token strings.

### 9.7 Memory Hook

Find words backward, append each one forward.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(n) worst case.** Each of n input characters is examined during the backward scan, and each retained character is copied a bounded number of times.

### 10.2 Space Complexity

**O(p) auxiliary.** The builder temporarily stores p characters of the normalized result and grows geometrically. **O(p) output.** Return the p-character string.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(n) worst case | Each of n input characters is examined during the backward scan, and each retained character is copied a bounded number of times. |
| Auxiliary Space | O(p) | The builder temporarily stores p characters of the normalized result and grows geometrically. |
| Output Space | O(p) | Return the p-character string. |

## 11. Quick Revision Notes

- Pattern and state — a backward cursor and exclusive word end.
- Invariant — the builder contains normalized words from the consumed suffix.
- Boundary — leading spaces may take the cursor to -1 with no new word.
- Pitfall — append the separator only before a word after the first.
- Time O(n) worst case. Auxiliary space O(p).
- Find words backward, append each one forward.

## 12. References

- [LeetCode 151 — Reverse Words in a String](https://leetcode.com/problems/reverse-words-in-a-string/description/)
