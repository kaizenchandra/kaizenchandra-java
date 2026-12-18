# LeetCode 8 — String to Integer (atoi)

## 1. Problem Statement

Parse s into a signed 32-bit integer. Skip leading ASCII spaces, read at most one optional plus or minus sign, then consume consecutive ASCII digits until a nondigit or the end. No digits means zero. Clamp out-of-range values to the appropriate signed int limit. Ignore the remaining suffix.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 8 |
| Difficulty | Medium |
| Primary Pattern | Arrays and Strings |
| Supporting Patterns | Stateful parsing; overflow guards |
| Data Structures | String cursor and signed accumulator |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/string-to-integer-atoi/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `"   -042"` | −42 | Leading spaces and zeros are allowed before the numeric value. |
| `"1337c0d3"` | 1337 | Stop at the first letter after reading digits. |
| `"words and 987"` | 0 | The numeric prefix is absent. |

### Constraints

- `0 <= s.length() <= 200`. Inputs contain English letters, digits, space, plus, minus, or dot.
- The result must lie in `[-2^31,2^31−1]`.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

Signed int has one more negative value than positive, so accumulating on the negative side allows both limits to be represented without widening or negating INT_MIN.

### 2.2 Pattern Recognition

The problem describes a strict token prefix and clamping during decimal accumulation. Separate the space, sign, and digit phases, and check overflow before multiplying.

### 2.3 Optimal Strategy

Parse the prefix left to right. Store the accumulated value as nonpositive. For a negative sign its lower limit is INT_MIN; otherwise it is −INT_MAX. Before appending a digit, compare with the limit's quotient by ten and its permitted final digit.

### 2.4 Why This Approach?

Negative accumulation handles the asymmetric bounds with only int arithmetic. The pre-check avoids overflow even on very long digit strings.

## 3. Interview Explanation

I’ll parse exactly the prefix the specification permits: leading spaces, one optional sign, and then digits until the first other character. I’ll build the number as a negative value internally because the negative int range has one extra representable value. For a negative input my lower bound is the minimum int, and for a positive input it’s minus the maximum int. Before multiplying by ten and subtracting a digit, I compare the current accumulator to the bound divided by ten. If those are equal, I check whether the next digit exceeds the bound’s last permitted digit. If the update would go out of range I clamp immediately. Otherwise I return the accumulated value with the requested sign, or zero if no digits were read.

## 4. Step-by-Step Algorithm

1. Skip leading spaces. Read one optional sign if present.
2. Choose the negative internal bound according to that sign and compute its cutoff quotient and last allowed digit.
3. For each consecutive ASCII digit, check the pre-multiply cutoff and digit boundary. Clamp if it would exceed the bound.
4. Otherwise multiply the accumulator by ten and subtract the digit. At the end, return it directly if negative or negate it otherwise.

## 5. Optimal Java Solution

```java
class Solution {
    public int myAtoi(String s) {
        int index = 0;
        while (index < s.length() && s.charAt(index) == ' ') {
            index++;
        }

        boolean negative = false;
        if (index < s.length()) {
            char sign = s.charAt(index);
            if (sign == '+' || sign == '-') {
                negative = sign == '-';
                index++;
            }
        }

        int limit = negative ? Integer.MIN_VALUE : -Integer.MAX_VALUE;
        int cutoff = limit / 10;
        int lastAllowed = -(limit % 10);
        int value = 0;
        while (index < s.length()) {
            char c = s.charAt(index++);
            if (c < '0' || c > '9') {
                break;
            }

            int digit = c - '0';
            if (value < cutoff || (value == cutoff && digit > lastAllowed)) {
                return negative ? Integer.MIN_VALUE : Integer.MAX_VALUE;
            }
            value = value * 10 - digit;
        }
        return negative ? value : -value;
    }
}
```

### Code Explanation

Java integer division truncates toward zero and the remainder of a negative limit is nonpositive. Negating only the remainder gives the allowed digit. The final negation is safe for positive results because their internal bound is −INT_MAX.

## 6. Detailed Dry Run

### 6.1 Input

`s="  -2147483649z"`.

### 6.2 Initial State

After skipping two spaces and reading the sign, limit is −2147483648, cutoff is −214748364, and the last allowed digit is 8.

### 6.3 Execution Trace

| Digits consumed or tested | Accumulator | Decision |
| --- | --- | --- |
| 2 | −2 | Continue. |
| 14 | −214 | Continue. |
| 748 | −214748 | Continue. |
| 364 | −214748364 | Equal to the cutoff. |
| 9 | unchanged | 9 exceeds allowed digit 8; clamp. |

### 6.4 Final State and Output

Return −2147483648 without examining the suffix z.

## 7. Correctness Reasoning

After each accepted digit, the accumulator is the negated mathematical value of the consumed digit prefix and is within the selected bound. Multiplying by ten and subtracting the next digit would violate that bound exactly when the current value is below the cutoff or at it with a digit exceeding the permitted remainder. This check precedes the arithmetic, so safe updates preserve the invariant and unsafe prefixes justify immediate clamping because further digits cannot reduce magnitude. The parser consumes precisely the permitted prefix, and converting the final sign yields the required value.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Empty string | `""` | 0 | No digits. |
| Second sign | `"+-12"` | 0 | Only one sign is permitted. |
| Positive overflow | `"2147483648"` | 2147483647 | Positive and negative limits differ. |
| Exact minimum | `"-2147483648"` | −2147483648 | Last digit 8 remains valid. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Input interpretation ends at the first nondigit, and decimal multiplication may overflow before the final result is known.

### 9.2 Problem-Solving Mental Model

Check the signed limit before appending each digit, with special handling only at the cutoff quotient.

### 9.3 Key Insight to Remember

The negative side can represent both signed magnitudes.

### 9.4 Common Mistakes and Pitfalls

Using a positive int accumulator cannot represent the magnitude of INT_MIN. Searching for digits after a nondigit would violate prefix parsing.

### 9.5 Interviewer Expectations

Explain the two internal bounds and show exact-limit behavior for both signs.

### 9.6 Pattern Transfer

LeetCode 7 — Reverse Integer also checks the multiply-and-append boundary before updating a 32-bit value.

### 9.7 Memory Hook

Read the prefix and check the limit before multiplying.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(n) worst case.** Scan at most n characters, stopping at the first non-digit after parsing starts or once clamping is certain.

### 10.2 Space Complexity

**O(1) auxiliary.** Only a cursor, sign, limits, and integer accumulator are stored. **O(1) output.** Return a signed int.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(n) worst case | Scan at most n characters, stopping at the first non-digit after parsing starts or once clamping is certain. |
| Auxiliary Space | O(1) | Only a cursor, sign, limits, and integer accumulator are stored. |
| Output Space | O(1) | Return a signed int. |

## 11. Quick Revision Notes

- Pattern and state — cursor, sign, and negative accumulator.
- Invariant — every consumed digit prefix is represented exactly until clamping.
- Boundary — no digits means zero.
- Pitfall — signed bounds have different final permissible digits.
- Time O(n) worst case. Auxiliary space O(1).
- Read the prefix and check the limit before multiplying.

## 12. References

- [LeetCode 8 — String to Integer (atoi)](https://leetcode.com/problems/string-to-integer-atoi/description/)
