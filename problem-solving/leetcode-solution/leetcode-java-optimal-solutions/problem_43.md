# LeetCode 43 — Multiply Strings

## 1. Problem Statement

Multiply two nonnegative decimal strings and return the exact product as a decimal string. Do not use a big-integer library or directly convert either whole operand to a numeric type. Return canonical digits with no leading zero other than the answer zero.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 43 |
| Difficulty | Medium |
| Primary Pattern | Mathematics and Number Theory |
| Supporting Patterns | Decimal positional arithmetic |
| Data Structures | Integer coefficient array, StringBuilder |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/multiply-strings/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `"2", "3"` | `"6"` | Single-digit multiplication. |
| `"123", "456"` | `"56088"` | Exact multi-digit product. |

### Constraints

- Each operand contains 1 through 200 digits, with no leading zeros unless the operand is "0".
- An unnormalized coefficient gets at most 200 contributions of at most 81 each.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

Each pair of digits contributes to the position whose exponent is the sum of their exponents. Combine those coefficients first, then carry to normalize.

### 2.2 Pattern Recognition

The inputs exceed primitive numeric widths, but the base-ten representation permits ordinary digit arithmetic with bounded intermediate slots.

### 2.3 Optimal Strategy

Use a big-endian coefficient array of length m+n. A digit pair at input indices i and j adds its product into output slot i+j+1. Scan slots from right to left to pass carries, then emit from the first nonzero slot.

### 2.4 Why This Approach?

A shared coefficient buffer avoids constructing or adding separate partial strings. The straightforward O(mn) arithmetic performs at most 40,000 products under the verified bounds.

## 3. Interview Explanation

I would implement positional multiplication using digits. I allocate space for at most the combined length of the two operands. Multiplying a digit from one input by a digit from the other contributes at the place where their exponents add. In a big-endian array that maps to index i plus j plus one. I accumulate every contribution there before carrying. Then I walk the output positions from the end, move each value divided by ten into its left neighbor, and retain its remainder. Once all positions are normalized, I skip any leading zero and build the output string. This avoids parsing the integers, and the maximum digit coefficients are small enough for int. Time is quadratic in the two digit counts in the product term, with linear extra storage.

## 4. Step-by-Step Algorithm

1. Return zero if either canonical input equals zero.
2. Allocate m+n coefficients. For each digit pair multiply the decoded digits and add to index i+j+1.
3. Normalize from the final slot toward index one by adding each quotient to the previous slot and applying remainder ten.
4. Skip leading zeros and append each remaining digit. Return the string.

## 5. Optimal Java Solution

```java
class Solution {
    public String multiply(String num1, String num2) {
        if (num1.equals("0") || num2.equals("0")) {
            return "0";
        }
        int[] digits = new int[num1.length() + num2.length()];
        for (int i = 0; i < num1.length(); i++) {
            int first = num1.charAt(i) - '0';
            for (int j = 0; j < num2.length(); j++) {
                digits[i+j+1] += first * (num2.charAt(j) - '0');
            }
        }
        for (int i = digits.length - 1; i > 0; i--) {
            digits[i - 1] += digits[i] / 10;
            digits[i] %= 10;
        }
        int first = 0;
        while (first < digits.length - 1 && digits[first] == 0) {
            first++;
        }
        StringBuilder result = new StringBuilder(digits.length - first);
        for (int i = first; i < digits.length; i++) {
            result.append((char) ('0' + digits[i]));
        }
        return result.toString();
    }
}
```

### Code Explanation

A digit is decoded by subtracting '0'. Coefficients start at zero, and digit products and carries safely fit int. The maximum product has no more than m+n digits, so the highest slot is already below ten after normalization.

## 6. Detailed Dry Run

### 6.1 Input

`num1="23", num2="45"`.

### 6.2 Initial State

The coefficient array starts `[0,0,0,0]`.

### 6.3 Execution Trace

| Operation | Position | Value added or carry | Array after |
| --- | --- | --- | --- |
| 2×4 | 1 | 8 | [0,8,0,0] |
| 2×5 | 2 | 10 | [0,8,10,0] |
| 3×4 | 2 | 12 | [0,8,22,0] |
| 3×5 | 3 | 15 | [0,8,22,15] |
| Normalize 3 | 2 | Carry 1 | [0,8,23,5] |
| Normalize 2 | 1 | Carry 2 | [0,10,3,5] |
| Normalize 1 | 0 | Carry 1 | [1,0,3,5] |

### 6.4 Final State and Output

Return `"1035"`.

## 7. Correctness Reasoning

Each product term uses exponent `(m-1-i)+(n-1-j)`, which is the exponent represented by coefficient i+j+1. Summing all terms reproduces the distributive expansion exactly. Replacing a coefficient by its remainder and adding its quotient to the next higher place preserves numeric value. The resulting digit array represents the product, and skipping leading zeros preserves its canonical form.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Zero | `"0","987"` | `"0"` | Early return. |
| Carry through slots | `"99","99"` | `"9801"` | Multiple carries. |
| Shorter output | `"2","3"` | `"6"` | Extra first slot omitted. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

String operands too wide for primitive parsing require positional digit arithmetic.

### 9.2 Problem-Solving Mental Model

Map each digit pair to its product exponent first, then separate carrying from accumulation.

### 9.3 Key Insight to Remember

Place value determines the sum index and carries preserve total numeric value.

### 9.4 Common Mistakes and Pitfalls

Use i+j+1 for a big-endian array of length m+n and normalize right to left.

### 9.5 Interviewer Expectations

Derive the slot formula, bound coefficient arithmetic, and handle zero and leading output padding.

### 9.6 Pattern Transfer

Add Strings (415) uses a related base-ten carry invariant with one digit from each operand per output place.

### 9.7 Memory Hook

Accumulate by place value, then carry from right to left.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(mn + m + n).** For lengths m and n, multiply all digit pairs, normalize m+n slots, then emit the result. This elementary method targets the specified 200-digit bound; faster multiplication methods exist for much larger operands.

### 10.2 Space Complexity

**O(m+n) auxiliary.** Store the coefficient array and the builder before producing the String. **O(m+n) output.** The answer occupies at most m+n digits.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(mn + m + n) | For lengths m and n, multiply all digit pairs, normalize m+n slots, then emit the result. This elementary method targets the specified 200-digit bound; faster multiplication methods exist for much larger operands. |
| Auxiliary Space | O(m+n) | Store the coefficient array and the builder before producing the String. |
| Output Space | O(m+n) | The answer occupies at most m+n digits. |

## 11. Quick Revision Notes

- Pattern: elementary decimal multiplication.
- Pair i,j contributes to slot i+j+1.
- Carry right to left and strip padding.
- Bounds: O(mn+m+n) time and O(m+n) space.
- Hook: multiply, align, carry.
- Time O(mn + m + n). Auxiliary space O(m+n).
- Accumulate by place value, then carry from right to left.

## 12. References

- [LeetCode 43 — Multiply Strings](https://leetcode.com/problems/multiply-strings/description/)
