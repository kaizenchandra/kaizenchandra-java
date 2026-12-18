# LeetCode 58 — Length of Last Word

## 1. Problem Statement

Return the length of the final word in a string containing English letters and spaces. A word is a maximal consecutive sequence of non-space characters. Ignore any trailing spaces.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 58 |
| Difficulty | Easy |
| Primary Pattern | Arrays and Strings |
| Supporting Patterns | Backward scan |
| Data Structures | Two scalar indices |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/length-of-last-word/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `"Hello World"` | `5` | World is the final word. |
| `"   fly me   to   the moon  "` | `4` | Skip trailing spaces before moon. |

### Constraints

- `1 ≤ s.length ≤ 10,000`. The string contains only English letters and spaces and has at least one word.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

The last word is the first letter run encountered when scanning backward after dropping trailing spaces.

### 2.2 Pattern Recognition

Only the last token matters, which favors scanning from the end and avoiding full tokenization.

### 2.3 Optimal Strategy

Move a cursor backward over trailing spaces. Save the index of the last letter, then move backward over letters to the preceding separator or the beginning.

### 2.4 Why This Approach?

The scan stops after the last word and does not allocate split strings or arrays.

## 3. Interview Explanation

I would work backward because the earlier words cannot affect the answer. I start at the last character and skip spaces until I reach a letter. The statement guarantees at least one word, so that position is the last letter of the last word. I save its index, then continue left while the current character is not a space. When that loop ends, the cursor is either on the separator immediately before the word or at minus one if it starts at the beginning of the string. The difference between the saved end and the cursor gives the word length. Every inspected character is examined a constant number of times, so the worst case is O(n) and the extra space is constant.

## 4. Step-by-Step Algorithm

1. Start at the last index and skip all trailing spaces.
2. Record the final letter index.
3. Step left while the current position is valid and not a space.
4. Return the saved end minus the new cursor.

## 5. Optimal Java Solution

```java
class Solution {
    public int lengthOfLastWord(String s) {
        int index = s.length() - 1;
        while (s.charAt(index) == ' ') {
            index--;
        }
        int end = index;
        while (index >= 0 && s.charAt(index) != ' ') {
            index--;
        }
        return end - index;
    }
}
```

### Code Explanation

The second loop tests bounds before reading a character. The first loop relies on the guaranteed word.

## 6. Detailed Dry Run

### 6.1 Input

`s="go  Java  "`.

### 6.2 Initial State

Cursor is at index 9.

### 6.3 Execution Trace

| Phase | Indices inspected | Stop index | State |
| --- | --- | --- | --- |
| Skip spaces | 9,8 | 7 | End set to 7 |
| Read word backward | 7,6,5,4 | 3 | Length 7−3 |

### 6.4 Final State and Output

Return 4 for Java.

## 7. Correctness Reasoning

Skipping trailing spaces reaches the final non-space character. The next scan visits all consecutive non-space characters immediately before and including that character, so it identifies precisely the maximal final word. Its indices run from cursor+1 through end, giving length end−cursor.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Single letter | `"a"` | `1` | Both loops use minimum input. |
| Single word | `"coding"` | `6` | The cursor reaches −1. |
| Trailing spaces | `"a   "` | `1` | Spaces do not count. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

The required word is at a known end, and earlier tokens are irrelevant.

### 9.2 Problem-Solving Mental Model

Find the final character boundary, then the preceding separator.

### 9.3 Key Insight to Remember

After skipping trailing spaces, count the first backward run of letters.

### 9.4 Common Mistakes and Pitfalls

Use a literal space condition and check bounds on the second scan.

### 9.5 Interviewer Expectations

Handle leading and trailing spaces without needing token arrays.

### 9.6 Pattern Transfer

Reverse Words in a String (151) also uses word boundaries and can scan the input backward.

### 9.7 Memory Hook

Skip trailing spaces, then count backward to the next space.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(n) worst case.** With n input characters, inspect the trailing spaces and last word, at most n characters.

### 10.2 Space Complexity

**O(1) auxiliary.** Keep an index and a saved word end. **O(1) output.** Return one length.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(n) worst case | With n input characters, inspect the trailing spaces and last word, at most n characters. |
| Auxiliary Space | O(1) | Keep an index and a saved word end. |
| Output Space | O(1) | Return one length. |

## 11. Quick Revision Notes

- Pattern: backward boundary scan.
- Save the final letter and stop at separator or −1.
- Bounds: O(n) worst-case time and O(1) space.
- Hook: last word is the first backward run.
- Time O(n) worst case. Auxiliary space O(1).
- Skip trailing spaces, then count backward to the next space.

## 12. References

- [LeetCode 58 — Length of Last Word](https://leetcode.com/problems/length-of-last-word/description/)
