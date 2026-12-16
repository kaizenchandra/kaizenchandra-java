# LeetCode 824 — Goat Latin

## 1. Problem Statement

Transform each word of `sentence` independently. For a word starting with a vowel, keep its spelling. For a consonant-starting word, move the first letter to the end. In both cases append `ma` and then as many lowercase a characters as the word's one-based position. Treat upper- and lowercase vowels alike and keep the original case of every moved or copied letter. Join the transformed words with single spaces.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 824 |
| Difficulty | Easy |
| Primary Pattern | String Processing |
| Supporting Patterns | Two-pointer word scan |
| Data Structures | StringBuilder |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/goat-latin/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `"I speak Goat Latin"` | `"Imaa peaksmaaa oatGmaaaa atinLmaaaaa"` | Each word gets an increasingly long suffix. |
| `"b"` | `"bmaa"` | Moving the only letter leaves it in place before the suffix. |

### Constraints

- `1 ≤ sentence.length ≤ 150`. The input contains English letters and spaces.
- Exactly one space separates adjacent words, with no leading or trailing space.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

Word boundaries and first letters determine every transformation. A direct scan can append slices to one builder.

### 2.2 Pattern Recognition

The transformation depends on one word at a time and on its index. The potentially quadratic number of appended a characters is output work.

### 2.3 Optimal Strategy

Advance a start/end pair to identify a word. Use the first character to choose the slice append order, then add the fixed and index-dependent suffixes.

### 2.4 Why This Approach?

The builder avoids intermediate word strings and repeated string concatenation. Appending each required output character is necessary.

## 3. Interview Explanation

I would scan the sentence once to find word boundaries, taking advantage of the single-space guarantee. For each word I check whether its first letter is one of the English vowels in either case. I can append the whole word when it starts with a vowel. Otherwise I append the rest of the word followed by the original first character, preserving capitalization. Then I append ma and one lowercase a for each position up to the current word index, starting at one. I add a space only between output words. The scan itself is linear in the input, but the result includes one plus two and so on through the number of words in extra a characters. Total time and builder memory grow with the output length.

## 4. Step-by-Step Algorithm

1. Initialize a builder, an input start position, and a one-based word counter.
2. Find the next space or end of input. Add a separator if this is not the first output word.
3. Append the vowel-starting word as-is, or append the rest followed by its first letter.
4. Append ma and word-index many a characters. Move beyond the separator and increment the word counter.
5. Convert the builder to a string and return it.

## 5. Optimal Java Solution

```java
class Solution {
    public String toGoatLatin(String sentence) {
        StringBuilder result = new StringBuilder(sentence.length());
        int start = 0;
        int word = 1;
        while (start < sentence.length()) {
            int end = start + 1;
            while (end < sentence.length() && sentence.charAt(end) != ' ') {
                end++;
            }
            if (word > 1) {
                result.append(' ');
            }
            char first = sentence.charAt(start);
            if ("aeiouAEIOU".indexOf(first) >= 0) {
                result.append(sentence, start, end);
            } else {
                result.append(sentence, start + 1, end).append(first);
            }
            result.append("ma");
            for (int copy = 0; copy < word; copy++) {
                result.append('a');
            }
            start = end + 1;
            word++;
        }
        return result.toString();
    }
}
```

### Code Explanation

The slice append overload uses an exclusive end and can append an empty suffix for a one-letter consonant. An ASCII vowel string lookup handles both cases.

## 6. Detailed Dry Run

### 6.1 Input

`"I speak Goat"`.

### 6.2 Initial State

Start is 0, word position is 1, and the builder is empty.

### 6.3 Execution Trace

| Word position | Input range | Base spelling after move | Completed word |
| --- | --- | --- | --- |
| 1 | [0,1) | I | Imaa |
| 2 | [2,7) | peaks | peaksmaaa |
| 3 | [8,12) | oatG | oatGmaaaa |

### 6.4 Final State and Output

Return `"Imaa peaksmaaa oatGmaaaa"`, with the original word order and separators.

## 7. Correctness Reasoning

The scan's start always points at a word's first letter because the input has precisely one separator. The boundary search yields all and only that word's positions. The append order implements the chosen first-letter rule and the counter equals the word's position by induction. Thus each output word and each inserted separator satisfy the specification.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| One vowel | `"A"` | `"Amaa"` | Uppercase vowel detection. |
| One consonant | `"b"` | `"bmaa"` | Empty remainder slice. |
| Mixed words | `"a b C"` | `"amaa bmaaa Cmaaaa"` | Increasing suffix lengths and preserved case. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Position-dependent output growth and single-space delimiter guarantees favor a direct builder scan.

### 9.2 Problem-Solving Mental Model

First derive the word's half-open range, then decide where its first character appears.

### 9.3 Key Insight to Remember

The growing a suffix is intrinsic output cost, even though word parsing is linear.

### 9.4 Common Mistakes and Pitfalls

Start the word index at one, append ma to both cases, and avoid adding a trailing space.

### 9.5 Interviewer Expectations

Keep the vowel check independent of case preservation and account for output size.

### 9.6 Pattern Transfer

Reverse Words in a String (151) also derives output from input word boundaries, with a different order and spacing contract.

### 9.7 Memory Hook

Find a word, move its first letter if needed, then append the indexed suffix.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(n + w²).** For input length n with w words, scanning and writing original characters is O(n). The appended a suffixes total w(w+1)/2 characters.

### 10.2 Space Complexity

**O(n + w²) auxiliary.** The builder temporarily holds the transformed string before conversion to the final String. **O(n + w²) output.** The output length is n + 2w + w(w+1)/2.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(n + w²) | For input length n with w words, scanning and writing original characters is O(n). The appended a suffixes total w(w+1)/2 characters. |
| Auxiliary Space | O(n + w²) | The builder temporarily holds the transformed string before conversion to the final String. |
| Output Space | O(n + w²) | The output length is n + 2w + w(w+1)/2. |

## 11. Quick Revision Notes

- Pattern: scan word ranges and append.
- Preserve case and apply both suffix rules.
- No leading or trailing separators.
- Bounds: O(n+w²) time and builder space.
- Hook: scan, move, append.
- Time O(n + w²). Auxiliary space O(n + w²).
- Find a word, move its first letter if needed, then append the indexed suffix.

## 12. References

- [LeetCode 824 — Goat Latin](https://leetcode.com/problems/goat-latin/description/)
