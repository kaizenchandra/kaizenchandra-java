# LeetCode 6 — Zigzag Conversion

## 1. Problem Statement

Write the characters of s down a vertical column of `numRows` rows, then diagonally up to the top, and repeat this zigzag. Return the result read left to right across each row, from top to bottom. Characters within each row keep their encounter order.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 6 |
| Difficulty | Medium |
| Primary Pattern | Arrays and Strings |
| Supporting Patterns | Periodic indexing; string construction |
| Data Structures | String and StringBuilder |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/zigzag-conversion/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `"PAYPALISHIRING",3` | `"PAHNAPLSIIGYIR"` | Concatenate the three zigzag rows. |
| `"A",1` | `"A"` | One row is unchanged. |

### Constraints

- Lengths and row counts are between 1 and 1000. The string uses uppercase and lowercase English letters, commas, and periods.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

A down-and-up cycle has length `2*(rows-1)`. Within each cycle a row gets its downstroke character, and interior rows also get a diagonal character.

### 2.2 Pattern Recognition

A periodic layout and row-major output suggest computing source positions directly, rather than simulating the sparse visual grid.

### 2.3 Optimal Strategy

Return s for one row or at least as many rows as characters. Otherwise process each row in order and step through cycles. Append the position at row offset r and, on interior rows, the position at the reflected offset period−r.

### 2.4 Why This Approach?

Each source character is visited exactly once and directly emitted in output order, with no grid or per-row buffer array.

## 3. Interview Explanation

I’ll use the fact that one full down-and-up zigzag repeats every twice the number of steps between the top and bottom rows. Within that cycle, row r gets its downward character at offset r. An interior row also gets an upward character at the reflected offset, cycle length minus r. I’ll iterate in output order, one row at a time, and use those two offsets for every cycle. The first and last rows get only one character per cycle because their down and up positions coincide or belong to the next cycle. I’ll append only in-range positions for a partial last cycle. The result is one linear pass over the emitted characters.

## 4. Step-by-Step Algorithm

1. Return the input if there is only one row or rows already cover all characters.
2. Set period to twice rows minus two and prepare an output-capacity builder.
3. For each row, step through cycles from its downward index, appending that position.
4. For an interior row, append the reflected diagonal index when it is within the string.
5. Return the builder as a string.

## 5. Optimal Java Solution

```java
class Solution {
    public String convert(String s, int numRows) {
        if (numRows == 1 || numRows >= s.length()) {
            return s;
        }

        int period = 2 * (numRows - 1);
        StringBuilder result = new StringBuilder(s.length());
        for (int row = 0; row < numRows; row++) {
            for (int index = row; index < s.length(); index += period) {
                result.append(s.charAt(index));
                int diagonal = index + period - 2 * row;
                if (row > 0 && row < numRows - 1 && diagonal < s.length()) {
                    result.append(s.charAt(diagonal));
                }
            }
        }
        return result.toString();
    }
}
```

### Code Explanation

When the current downward index is `i`, its cycle begins at `i-row`, so the upward index is `i + period - 2*row`. The edge-row guard prevents duplicate or cross-cycle positions.

## 6. Detailed Dry Run

### 6.1 Input

`s="PAYPALISHIRING", numRows=3`.

### 6.2 Initial State

Period 4 and empty output.

### 6.3 Execution Trace

| Row | Valid input positions in order | Emitted |
| --- | --- | --- |
| 0 | 0,4,8,12 | PAHN |
| 1 | 1,3,5,7,9,11,13 | APLSIIG |
| 2 | 2,6,10 | YIR |

### 6.4 Final State and Output

Return `"PAHNAPLSIIGYIR"`.

## 7. Correctness Reasoning

Within a cycle, downward motion assigns offsets 0 through rows−1 to their corresponding rows. Upward motion assigns each interior row r the offset period−r. These are distinct and cover every offset in the cycle exactly once. The loops emit positions for a fixed row in ascending order and then advance to the next row. Restricting positions to the input length also handles a partial final cycle.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| One row | `"ABCD",1` | ABCD | The period formula would otherwise be zero. |
| More rows than letters | `"ABC",8` | ABC | Only the first downward pass is used. |
| Two rows | `"ABCD",2` | ACBD | Neither row has a diagonal offset. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

A repeating down/up geometry creates periodic source positions.

### 9.2 Problem-Solving Mental Model

Map each relative cycle position to its row, then invert that mapping for emission.

### 9.3 Key Insight to Remember

Interior rows have two offsets per cycle, while edge rows have one.

### 9.4 Common Mistakes and Pitfalls

Appending the diagonal position at the edges duplicates characters. Failing to check the last cycle's partial range can exceed the source length.

### 9.5 Interviewer Expectations

Derive the period and reflected index and explain that row order is emitted directly.

### 9.6 Pattern Transfer

A periodic interleaving can often be inverted by computing source offsets rather than storing a full grid.

### 9.7 Memory Hook

Read one row at a time using its positions in the repeating cycle.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**Θ(n) worst case.** Visit each of the n input characters once for a nontrivial zigzag. Identity cases return immediately.

### 10.2 Space Complexity

**O(n) auxiliary.** The staged StringBuilder holds the output characters. **Θ(n) worst case output.** Return an n-character string, reusing the input for identity cases.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | Θ(n) worst case | Visit each of the n input characters once for a nontrivial zigzag. Identity cases return immediately. |
| Auxiliary Space | O(n) | The staged StringBuilder holds the output characters. |
| Output Space | Θ(n) worst case | Return an n-character string, reusing the input for identity cases. |

## 11. Quick Revision Notes

- Pattern and state — periodic index traversal.
- Invariant — emitted positions belong to the current output row.
- Boundary — handle identity row counts first.
- Pitfall — diagonal offsets apply only to interior rows.
- Time Θ(n) worst case. Auxiliary space O(n).
- Read one row at a time using its positions in the repeating cycle.

## 12. References

- [LeetCode 6 — Zigzag Conversion](https://leetcode.com/problems/zigzag-conversion/description/)
