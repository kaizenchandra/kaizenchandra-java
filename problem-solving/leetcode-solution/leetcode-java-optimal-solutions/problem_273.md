# LeetCode 273 — Integer to English Words

## 1. Problem Statement

Convert a nonnegative 32-bit integer to its English words. Use title-cased words separated by single spaces, as in the examples, and omit empty scale groups, hyphens, and the connector “and”. Return `"Zero"` for zero.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 273 |
| Difficulty | Hard |
| Primary Pattern | Mathematics and Number Theory |
| Supporting Patterns | Base-1000 decomposition, string building |
| Data Structures | Word tables, StringBuilder |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/integer-to-english-words/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `123` | `"One Hundred Twenty Three"` | Say the hundreds, tens, and ones. |
| `12345` | `"Twelve Thousand Three Hundred Forty Five"` | Use a separate thousand group. |

### Constraints

- `0 ≤ num ≤ 2³¹−1`. At most four three-digit groups are needed, through billions.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

English large-number names group digits by thousands. Each nonzero group uses the same 1–999 conversion with a scale word appended when needed.

### 2.2 Pattern Recognition

Scale words Billion, Million, and Thousand correspond to powers of 1000. Teens require their own lookup instead of splitting into normal tens and ones.

### 2.3 Optimal Strategy

Process scales high to low. Divide to extract each group and skip zeros. Say the hundreds if present, then use the below-twenty table or a tens word plus optional units. Append scale words only for nonzero groups.

### 2.4 Why This Approach?

Local group conversion reuses one rule at every scale. A token appender centralizes single-space formatting.

## 3. Interview Explanation

I would split the number the same way we read commas in English: billions, millions, thousands, and units. For each scale from largest to smallest I divide out the next three-digit group. If the group is zero, I skip it entirely. Otherwise I spell that group once and append its scale name if it has one. Within a group I handle the hundreds, then check the remainder. Values below twenty come from a dictionary because the teen names are special; larger remainders use a tens word and optional ones word. I build the result with a single append helper that inserts a space only before a nonfirst word. Zero needs its own answer. This does work proportional to the number of groups and output characters.

## 4. Step-by-Step Algorithm

1. Return Zero immediately for num zero.
2. For divisors one billion, one million, one thousand, and one, extract the current group by division and retain the remainder.
3. For a nonzero group, append its hundreds if any and reduce to a remainder under 100.
4. Append a tens word when the remainder is at least 20, then append a remaining below-twenty word when positive.
5. Append the nonempty scale name and return the built string after the final group.

## 5. Optimal Java Solution

```java
class Solution {
    private static final String[] SMALL = {
        "", "One", "Two", "Three", "Four", "Five", "Six", "Seven", "Eight", "Nine", "Ten",
        "Eleven", "Twelve", "Thirteen", "Fourteen", "Fifteen", "Sixteen", "Seventeen", "Eighteen", "Nineteen"
    };
    private static final String[] TENS = {
        "", "", "Twenty", "Thirty", "Forty", "Fifty", "Sixty", "Seventy", "Eighty", "Ninety"
    };
    private static final String[] SCALES = {"Billion", "Million", "Thousand", ""};

    public String numberToWords(int num) {
        if (num == 0) {
            return "Zero";
        }
        StringBuilder result = new StringBuilder();
        int divisor = 1_000_000_000;
        for (String scale : SCALES) {
            int group = num / divisor;
            num %= divisor;
            divisor /= 1000;
            if (group == 0) {
                continue;
            }
            if (group >= 100) {
                append(result, SMALL[group / 100]);
                append(result, "Hundred");
                group %= 100;
            }
            if (group >= 20) {
                append(result, TENS[group / 10]);
                group %= 10;
            }
            if (group > 0) {
                append(result, SMALL[group]);
            }
            if (!scale.isEmpty()) {
                append(result, scale);
            }
        }
        return result.toString();
    }

    private void append(StringBuilder result, String word) {
        if (result.length() != 0) {
            result.append(' ');
        }
        result.append(word);
    }
}
```

### Code Explanation

Scale division avoids multiplying large powers. The shared append helper does not write a leading separator. The word indices for below-twenty and tens are bounded by their tables.

## 6. Detailed Dry Run

### 6.1 Input

`num=1,234,005,019`.

### 6.2 Initial State

The builder is empty. The first divisor is 1,000,000,000.

### 6.3 Execution Trace

| Scale | Group | Words appended | Remainder |
| --- | --- | --- | --- |
| Billion | 1 | One Billion | 234005019 |
| Million | 234 | Two Hundred Thirty Four Million | 5019 |
| Thousand | 5 | Five Thousand | 19 |
| Units | 19 | Nineteen | 0 |

### 6.4 Final State and Output

Return `"One Billion Two Hundred Thirty Four Million Five Thousand Nineteen"`.

## 7. Correctness Reasoning

Successive division and remainder recover the base-1000 groups exactly, from most significant to least. A group is decomposed into one hundreds component and an exact representation of the remainder using the correct vocabulary. Concatenating nonzero group words with their scales expresses the original integer uniquely under the formatting rules. The separator helper ensures words are joined with exactly one space.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Zero | `0` | `"Zero"` | Explicit special case. |
| Teen | `19` | `"Nineteen"` | Lookup rather than tens split. |
| Skipped middle group | `1000001` | `"One Million One"` | Zero thousands are omitted. |
| Exact tens | `80` | `"Eighty"` | No trailing zero word. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Decimal wording repeats every three digits with a scale suffix.

### 9.2 Problem-Solving Mental Model

Separate the conversion of a 1–999 group from the loop assigning scales.

### 9.3 Key Insight to Remember

Group zero affects place value but contributes no spoken token.

### 9.4 Common Mistakes and Pitfalls

Use the correct Forty and Ninety spellings. Skip zero groups and avoid duplicated spaces.

### 9.5 Interviewer Expectations

Handle zero, teens, exact hundreds, and absent intermediate groups.

### 9.6 Pattern Transfer

Integer to Roman (12) also separates numerical place values into bounded vocabulary choices.

### 9.7 Memory Hook

Read three digits at a time from billions down to units.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(d+B).** For d decimal digits and B output characters, process O(d) digits through groups and write each output character a constant number of times. This domain bounds d and B, so both are constant in the actual contract.

### 10.2 Space Complexity

**O(B+1) auxiliary.** Fixed lookup arrays and scalar state, plus a builder of size proportional to the string it creates. **O(B) output.** The returned string contains B characters.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(d+B) | For d decimal digits and B output characters, process O(d) digits through groups and write each output character a constant number of times. This domain bounds d and B, so both are constant in the actual contract. |
| Auxiliary Space | O(B+1) | Fixed lookup arrays and scalar state, plus a builder of size proportional to the string it creates. |
| Output Space | O(B) | The returned string contains B characters. |

## 11. Quick Revision Notes

- Pattern: base-1000 groups.
- Skip zero groups; handle teens explicitly.
- Append one space between emitted words.
- Bounds: O(d+B) time and O(B+1) working space.
- Hook: one sub-thousand phrase per scale.
- Time O(d+B). Auxiliary space O(B+1).
- Read three digits at a time from billions down to units.

## 12. References

- [LeetCode 273 — Integer to English Words](https://leetcode.com/problems/integer-to-english-words/description/)
