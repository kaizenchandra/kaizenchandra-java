# LeetCode 68 — Text Justification

## 1. Problem Statement

Format the supplied nonempty words, in their original order, into strings of length maxWidth. Put as many words as possible on each line with at least one space between neighbors. On a nonfinal line with several words, divide all needed spaces evenly among gaps, assigning extra spaces to the leftmost gaps. A final line uses exactly one space between words and pads the right. A one-word line also pads the right.

### Problem Information

| Attribute | Details |
| --- | --- |
| LeetCode Number | 68 |
| Difficulty | Hard |
| Primary Pattern | Greedy Algorithms |
| Supporting Patterns | String construction, simulation |
| Data Structures | StringBuilder and result list |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/text-justification/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| words = ["aa","b","c","dddd","e","f"], maxWidth = 7 | ["aa··b·c","dddd··e","f······"] | Here and below, · represents one actual ASCII space. |
| words = ["fit"], maxWidth = 3 | ["fit"] | No padding is needed. |

### Constraints

- 1 ≤ words.length ≤ 300 and 1 ≤ maxWidth ≤ 100.
- 1 ≤ words[i].length ≤ 20 and each word fits maxWidth. Words contain English letters and symbols with no spaces.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

Line boundaries are forced by testing the length of the next word plus one mandatory space per existing gap. Once a line is chosen, division and remainder give the ordinary and extra gap widths.

### 2.2 Pattern Recognition

The problem explicitly requires greedy packing, then specifies two formatting modes. Separate word selection from construction so the space count can be calculated from the chosen range.

### 2.3 Optimal Strategy

For the next line, grow its exclusive end while the sum of word lengths plus minimum gap spaces stays within the width. For a normal line, divide its space budget by the number of gaps and assign one extra to the first remainder gaps. Otherwise use single gaps, then pad the line to width.

### 2.4 Why This Approach?

Line selection has no backtracking because the greedy boundary is part of the contract. Each character is written at most a constant number of times through the builder and returned strings.

## 3. Interview Explanation

I would build one line at a time. First I advance an end pointer while the next word fits alongside the current words and the minimum one space between each pair. Once I know the line's words, I subtract their combined length from the target width to get the total spaces. For a normal line with multiple words, I divide by the number of gaps. The quotient is the default gap and the remainder tells me how many gaps from the left get one extra space. The last line and any single-word line instead use single internal spaces and right padding. I append into a builder and start the next line at the previous end. The running time is proportional to the words plus the output characters.

## 4. Step-by-Step Algorithm

1. Set the start to the next unformatted word and accumulate word lengths while the next word can fit with minimum separators.
2. Compute the number of gaps and identify a final or single-word line.
3. For a fully justified line, calculate the quotient and remainder of its space budget divided by its gaps. Otherwise use a default gap of one.
4. Append the words and their computed spaces, then pad the right until the builder reaches maxWidth.
5. Save the string and continue from the exclusive end.

## 5. Optimal Java Solution

```java
import java.util.ArrayList;
import java.util.List;

class Solution {
    public List<String> fullJustify(String[] words, int maxWidth) {
        List<String> lines = new ArrayList<>();
        int start = 0;
        while (start < words.length) {
            int end = start;
            int letters = 0;
            while (end < words.length && letters + words[end].length() + end - start <= maxWidth) {
                letters += words[end++].length();
            }
            int gaps = end - start - 1;
            boolean leftAligned = end == words.length || gaps == 0;
            int base = leftAligned ? 1 : (maxWidth - letters) / gaps;
            int extra = leftAligned ? 0 : (maxWidth - letters) % gaps;
            StringBuilder line = new StringBuilder(maxWidth);
            for (int i = start; i < end; i++) {
                if (i > start) {
                    int width = base + (i - start <= extra ? 1 : 0);
                    for (int space = 0; space < width; space++) {
                        line.append(' ');
                    }
                }
                line.append(words[i]);
            }
            while (line.length() < maxWidth) {
                line.append(' ');
            }
            lines.add(line.toString());
            start = end;
        }
        return lines;
    }
}
```

### Code Explanation

When considering words[end], end−start is the number of gaps the line would have after adding it. The branch for left justification avoids division by zero on a singleton and gives the correct padding for the final line.

## 6. Detailed Dry Run

### 6.1 Input

words = ["aa","b","c","dddd","e","f"], maxWidth = 7.

### 6.2 Initial State

The first line starts at index 0. The result is empty.

### 6.3 Execution Trace

| Word range | Letter count | First word that would exceed width | Gaps | Final line as shown with dots |
| --- | --- | --- | --- | --- |
| [0,3) | 4 | dddd | 2,1 | aa··b·c |
| [3,5) | 5 | f | 2 | dddd··e |
| [5,6) | 1 | None | None, six trailing spaces | f······ |

### 6.4 Final State and Output

Return three width-seven strings. The leftmost gap gets the additional space on the first line, and the last line is left justified.

## 7. Correctness Reasoning

For a fixed start, a range of words fits if and only if its letter count plus one space per gap is at most maxWidth. This cost increases when another word is added, so the loop chooses exactly the maximum feasible range. On a nonfinal multiword line, the computed quotient and remainder allocate every space, with gaps differing by at most one and larger gaps on the left. Final and singleton lines meet the special padding rules. Each iteration advances to the next unread word, so all words appear exactly once in order.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Exact fit | ["fit"], width 3 | ["fit"] | No additional characters. |
| Singleton nonfinal | ["word","a"], width 4 | ["word","a···"] | No internal gap on the first line. |
| Final multiple words | ["a","b"], width 5 | ["a·b··"] | Single internal gap and trailing pad. |
| Uneven spacing | ["aa","b","c","dddd","e","f"], width 7 | ["aa··b·c","dddd··e","f······"] | Leftmost remainder and final padding. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Look for fixed line width, mandatory greedy packing, and a rule for distributing remainders.

### 9.2 Problem-Solving Mental Model

Determine how many words fit before thinking about full justification. Then the word count fixes the number of gaps.

### 9.3 Key Insight to Remember

The space budget is width minus word characters. Divide it by the number of gaps only on a regular multiword line.

### 9.4 Common Mistakes and Pitfalls

Include mandatory gaps in the fit test, keep the final line left justified, and assign remainder spaces starting at the left.

### 9.5 Interviewer Expectations

Translate all formatting rules faithfully and count output construction in the complexity.

### 9.6 Pattern Transfer

This boundary-then-format pattern applies to chunking output with separators, fixed capacities, or line-specific padding rules.

### 9.7 Memory Hook

Pack with one space, then distribute the extra.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**Θ(N+L·W).** Consider N input words and write all W characters of each of the L output lines.

### 10.2 Space Complexity

**O(W) auxiliary.** A builder of width W is the only temporary character buffer beyond the returned lines. **O(L·W) output.** Each of L returned strings holds exactly W characters, plus one reference per line.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
| --- | --- | --- |
| Time Complexity | Θ(N+L·W) | Consider N input words and write all W characters of each of the L output lines. |
| Auxiliary Space | O(W) | A builder of width W is the only temporary character buffer beyond the returned lines. |
| Output Space | O(L·W) | Each of L returned strings holds exactly W characters, plus one reference per line. |

## 11. Quick Revision Notes

- Pattern: greedy line packing followed by space allocation.
- A multiword full line uses quotient and left-biased remainder.
- Final and singleton lines pad the right.
- Θ(N+L·W) time, O(W) auxiliary space.
- Pack with one space, then distribute the extra.

## 12. References

- [LeetCode 68 — Text Justification](https://leetcode.com/problems/text-justification/description/)
