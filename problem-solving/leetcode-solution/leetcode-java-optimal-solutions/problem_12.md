# LeetCode 12 — Integer to Roman

## 1. Problem Statement

Convert the given positive integer to its standard Roman numeral. The seven symbols I, V, X, L, C, D and M represent 1, 5, 10, 50, 100, 500 and 1000. Emit decimal places from highest to lowest. Use only IV, IX, XL, XC, CD and CM as subtractive pairs. Within a place, the unit symbol repeats at most three times and its five-unit symbol occurs at most once.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 12 |
| Difficulty | Medium |
| Primary Pattern | Mathematics and Number Theory |
| Supporting Patterns | Place-value decomposition; direct lookup |
| Data Structures | Four constant digit-encoding tables |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/integer-to-roman/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `3749` | MMMDCCXLIX | Concatenate MMM, DCC, XL and IX. |
| `1994` | MCMXCIV | The last three places use their subtractive forms. |

### Constraints

- The input is between 1 and 3999 inclusive. The thousands digit has four possible values including zero, and each lower place has ten.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

A Roman numeral is the concatenation of independent place encodings. Each decimal digit therefore selects one entry from a small fixed table.

### 2.2 Pattern Recognition

The rules act separately on decimal places and the valid range has only four places. Direct lookup encodes the canonical subtractive forms without repeated numeric subtraction.

### 2.3 Optimal Strategy

Prepare a table for each place. Extract the thousands, hundreds, tens and ones digits with division and remainder, then concatenate their entries.

### 2.4 Why This Approach?

This performs exactly four lookups and makes every special form explicit. Empty entries naturally omit zero digits.

## 3. Interview Explanation

I’ll break the number into thousands, hundreds, tens, and ones. Roman numerals in this problem encode each decimal place independently, including the special forms for four and nine. So I can prepare one small table per place. The thousands table needs only zero through three, and the other tables need all ten digit values. For each place I use division and remainder to find the digit, then look up its Roman fragment. A zero digit contributes an empty fragment. I join the fragments from highest place to lowest, which also prevents nonstandard combinations across places, such as trying to encode forty-nine using one crossed subtraction. There are four lookups plus the work to construct the output.

## 4. Step-by-Step Algorithm

1. Extract the thousands digit by dividing by 1000.
2. Extract hundreds and tens by dividing by their place values and taking the remainder modulo 10.
3. Read the ones digit with remainder modulo 10.
4. Return the corresponding table entries concatenated in descending place order.

## 5. Optimal Java Solution

```java
class Solution {
    private static final String[] THOUSANDS = {"", "M", "MM", "MMM"};
    private static final String[] HUNDREDS = {
        "", "C", "CC", "CCC", "CD", "D", "DC", "DCC", "DCCC", "CM"
    };
    private static final String[] TENS = {
        "", "X", "XX", "XXX", "XL", "L", "LX", "LXX", "LXXX", "XC"
    };
    private static final String[] ONES = {
        "", "I", "II", "III", "IV", "V", "VI", "VII", "VIII", "IX"
    };

    public String intToRoman(int num) {
        return THOUSANDS[num / 1000] + HUNDREDS[num / 100 % 10]
                + TENS[num / 10 % 10] + ONES[num % 10];
    }
}
```

### Code Explanation

The arrays are immutable during use and indexed only by place digits. Explicit entries for four and nine avoid forming four repetitions of any unit symbol.

## 6. Detailed Dry Run

### 6.1 Input

`num=3749`.

### 6.2 Initial State

Four decimal places are available; the output is assembled in descending place order.

### 6.3 Execution Trace

| Place | Extracted digit | Table fragment | Combined prefix |
| --- | --- | --- | --- |
| Thousands | 3 | MMM | MMM |
| Hundreds | 7 | DCC | MMMDCC |
| Tens | 4 | XL | MMMDCCXL |
| Ones | 9 | IX | MMMDCCXLIX |

### 6.4 Final State and Output

Return `"MMMDCCXLIX"`.

## 7. Correctness Reasoning

Each table lists precisely the canonical encodings for the digits in its own place. Zero contributes nothing; digits one through three repeat the unit symbol; four and nine use the allowed subtractive forms; five through eight use the five symbol followed by the unit repetitions. Thousands need only zero to three. Division and remainder recover the original decimal coefficients. Concatenating their correct encodings in descending place order yields exactly the required numeral.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Smallest input | `1` | I | Empty higher places. |
| Zero tens | `909` | CMIX | Skip the empty middle place. |
| Largest input | `3999` | MMMCMXCIX | All tables reach their applicable maxima. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

The rules are specified per place, and the largest allowed value bounds the number of places.

### 9.2 Problem-Solving Mental Model

Encode one decimal digit in its context rather than inventing subtraction pairs across place boundaries.

### 9.3 Key Insight to Remember

Each place contributes one independent canonical fragment.

### 9.4 Common Mistakes and Pitfalls

Ordinary concatenation of four identical unit symbols is noncanonical. Mixing places can generate disallowed pairs such as IL.

### 9.5 Interviewer Expectations

Justify the fixed tables from the verified range and explain why no place interacts with another.

### 9.6 Pattern Transfer

LeetCode 13 — Roman to Integer interprets these canonical place fragments in the other direction.

### 9.7 Memory Hook

Extract four digits and join their four Roman fragments.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(L) for output length L, O(1) under the verified domain.** Select four place encodings and assemble L characters.

### 10.2 Space Complexity

**O(1) auxiliary.** The lookup tables have fixed size and only a fixed number of strings are combined. **O(L) output.** Return the Roman string.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(L) for output length L, O(1) under the verified domain | Select four place encodings and assemble L characters. |
| Auxiliary Space | O(1) | The lookup tables have fixed size and only a fixed number of strings are combined. |
| Output Space | O(L) | Return the Roman string. |

## 11. Quick Revision Notes

- Pattern — direct lookup by decimal place.
- Invariant — each fragment correctly represents its place contribution.
- Boundary — zero digits produce empty fragments.
- Pitfall — use only sanctioned subtractive pairs.
- Time O(L) for output length L, O(1) under the verified domain. Auxiliary space O(1).
- Extract four digits and join their four Roman fragments.

## 12. References

- [LeetCode 12 — Integer to Roman](https://leetcode.com/problems/integer-to-roman/description/)
- [Official LeetCode China statement](https://leetcode.cn/problems/integer-to-roman/)
