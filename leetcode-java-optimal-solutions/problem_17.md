# LeetCode 17 — Letter Combinations of a Phone Number

## 1. Problem Statement

For a string of telephone digits 2 through 9, generate all strings formed by selecting one associated letter per digit in the original digit order. Use the usual mapping 2 ABC, 3 DEF, 4 GHI, 5 JKL, 6 MNO, 7 PQRS, 8 TUV, 9 WXYZ, with lowercase output. Result order is unrestricted.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 17 |
| Difficulty | Medium |
| Primary Pattern | Backtracking |
| Supporting Patterns | Cartesian product |
| Data Structures | Lookup table, character buffer and output list |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/letter-combinations-of-a-phone-number/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `"23"` | `["ad","ae","af","bd","be","bf","cd","ce","cf"]` | Three choices from each key give nine strings. |
| `"7"` | `["p","q","r","s"]` | Key 7 contributes four letters. |

### Constraints

- `1 <= digits.length() <= 4` in the current statement.
- Each digit is between `'2'` and `'9'`.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

The choices at different positions are independent. The output is the ordered Cartesian product of the corresponding letter sets.

### 2.2 Pattern Recognition

“All combinations” requires enumeration. Each output position is determined by one input position, so a recursion depth equals a digit index.

### 2.3 Optimal Strategy

Use a lookup table for the available letters. At each position, try each letter in turn in a shared character buffer. Copy that buffer after all positions are assigned.

### 2.4 Why This Approach?

Every recursive branch can lead to a valid output. Enumerating it costs work proportional to the strings that must be produced.

## 3. Interview Explanation

Each digit gives me a small set of characters to put at its position. So I'll use a backtracking function whose depth is the next digit index. I look up the letters for that digit, write one into a character buffer, and recursively fill the rest. After a branch returns I overwrite the same position with the next letter. When all positions have been filled, I copy the buffer into a string and add it to the result. Every output picks exactly one letter from each key, and each such set of choices has exactly one branch path. If P is the number of combinations, it takes time proportional to P times the number of digits, with linear scratch space.

## 4. Step-by-Step Algorithm

1. Create an empty result list and a buffer with one slot per digit.
2. At depth i, return a snapshot of the buffer to the result if i equals the digit count.
3. Otherwise look up the current digit's letter sequence. Place each possible letter at position i and descend to i+1.
4. Return the completed list after traversal.

## 5. Optimal Java Solution

```java
import java.util.ArrayList;
import java.util.List;

class Solution {
    private static final String[] LETTERS = {
        "abc", "def", "ghi", "jkl", "mno", "pqrs", "tuv", "wxyz"
    };

    public List<String> letterCombinations(String digits) {
        List<String> result = new ArrayList<>();
        build(digits, 0, new char[digits.length()], result);
        return result;
    }

    private void build(String digits, int index, char[] buffer, List<String> result) {
        if (index == digits.length()) {
            result.add(new String(buffer));
            return;
        }
        String letters = LETTERS[digits.charAt(index) - '2'];
        for (int i = 0; i < letters.length(); i++) {
            buffer[index] = letters.charAt(i);
            build(digits, index + 1, buffer, result);
        }
    }
}
```

### Code Explanation

Subtraction by `'2'` maps the allowed digits to indices 0 through 7. The deeper slots are overwritten before a snapshot, so there is no separate clearing pass.

## 6. Detailed Dry Run

### 6.1 Input

`digits = "27"`.

### 6.2 Initial State

The two buffer slots are unset. Digit 2 maps to abc and digit 7 to pqrs.

```mermaid
flowchart TD
    R["Empty prefix, key 2"] --> A["a"]
    R --> B["b"]
    R --> C["c"]
    A --> P["ap"]
    A --> Q["aq"]
    A --> S["ar"]
    A --> T["as"]
```

### 6.3 Execution Trace

| First letter chosen | Second choices explored in order | Results appended |
| --- | --- | --- |
| a | p, q, r, s | `ap, aq, ar, as` |
| b | p, q, r, s | `bp, bq, br, bs` |
| c | p, q, r, s | `cp, cq, cr, cs` |

### 6.4 Final State and Output

The result contains the 12 combinations in the trace, each starting with a letter for 2 and ending with a letter for 7.

## 7. Correctness Reasoning

Each call at depth i has assigned valid letters for exactly the first i positions. Iterating over all letters of the next key preserves that invariant and covers every possible extension. At depth n the resulting string satisfies every mapping. No two paths can yield the same string because distinct branches differ at their selected position.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| One three-letter key | `"2"` | `["a","b","c"]` | Exercises one level. |
| Two four-letter keys | `"79"` | 16 distinct strings | Tests both atypical key sizes. |
| Repeated key | `"22"` | 9 strings including `"aa"` | Repeating an input key imposes no uniqueness constraint on letters. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Each position independently chooses from a small fixed set, and the result must contain all cross-position combinations.

### 9.2 Problem-Solving Mental Model

Represent the next position as recursion depth. Distinguish the mutable path buffer from each immutable output snapshot.

### 9.3 Key Insight to Remember

One digit is one branching level.

### 9.4 Common Mistakes and Pitfalls

Omitting the fourth letters for keys 7 and 9 loses outputs. Treating repeated digits as duplicate branches incorrectly prunes valid strings.

### 9.5 Interviewer Expectations

Express time in terms of actual output count and explain why there is no invalid branch to prune.

### 9.6 Pattern Transfer

LeetCode 22 — Generate Parentheses also enumerates by position, but its choices depend on counts established by the current prefix.

### 9.7 Memory Hook

Read a key, choose a letter, advance one slot.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**Θ(n · P) output-sensitive.** For n digits and P = product of their key sizes, enumeration produces P length-n strings. There are at most nP generated prefixes.

### 10.2 Space Complexity

**O(n) auxiliary.** The shared character buffer and recursion use linear space. The keypad mapping is fixed. **Θ(n · P) output.** Output includes every string and its characters.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | Θ(n · P) output-sensitive | For n digits and P = product of their key sizes, enumeration produces P length-n strings. There are at most nP generated prefixes. |
| Auxiliary Space | O(n) | The shared character buffer and recursion use linear space. The keypad mapping is fixed. |
| Output Space | Θ(n · P) | Output includes every string and its characters. |

## 11. Quick Revision Notes

- Pattern and state — Cartesian-product backtracking with a shared buffer.
- Invariant — every assigned prefix follows its corresponding digit mapping.
- Boundary — keys 7 and 9 have four letters.
- Pitfall — copy the buffer only after filling every position.
- Time Θ(n · P) output-sensitive. Auxiliary space O(n).
- Read a key, choose a letter, advance one slot.

## 12. References

- [LeetCode 17 — Letter Combinations of a Phone Number](https://leetcode.com/problems/letter-combinations-of-a-phone-number/description/)
