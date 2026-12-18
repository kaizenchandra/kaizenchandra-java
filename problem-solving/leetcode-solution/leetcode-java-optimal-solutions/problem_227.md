# LeetCode 227 — Basic Calculator II

## 1. Problem Statement

Evaluate a valid integer expression with nonnegative decimal operands, operators +, −, *, and /, and optional spaces. Multiplication and division take precedence over addition and subtraction. Equal-precedence operations associate left to right, and division truncates toward zero. Do not use an expression-evaluation library. The input is unchanged.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 227 |
| Difficulty | Medium |
| Primary Pattern | Arrays and Strings |
| Supporting Patterns | Expression parsing; precedence tracking |
| Data Structures | String and scalar state |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/basic-calculator-ii/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `"3+2*2"` | `7` | Multiply the final operands before adding. |
| `" 3/2 "` | `1` | Integer division discards the fractional part. |

### Constraints

- `1 <= s.length() <= 300,000`, and the expression is valid.
- Input numbers are in `[0, 2^31-1]`. The problem guarantees signed 32-bit intermediate results and final answer.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

At an additive boundary, the previous multiplicative term is complete. Until then, only the current signed term needs to remain deferred because a later multiplication or division may change it.

### 2.2 Pattern Recognition

The grammar has two precedence levels and no parentheses. An accumulator plus one deferred term can therefore represent the two levels without a stack.

### 2.3 Optimal Strategy

Parse a number from left to right, applying the operator that precedes it. Addition and subtraction commit the old term and start a new signed term. Multiplication and division update only the current term.

### 2.4 Why This Approach?

Direct scanning respects precedence and left associativity with constant state, allocated independently of the expression's length.

## 3. Interview Explanation

I can think of this expression as a sum of signed terms. Each term may contain a chain of multiplications and divisions, which must finish before I add it to the result. I'll scan tokens from left to right and keep the preceding operator. For plus or minus, I commit the previous term and start a new positive or negative term from the number I just parsed. For multiply or divide, I update the pending term directly. Java division truncates toward zero, so carrying a subtraction sign in the pending term produces the same integer magnitude with the correct sign. At the end I add the final term. The parser makes one pass with constant extra space.

## 4. Step-by-Step Algorithm

1. Set the completed sum and pending term to zero and the preceding operator to plus.
2. Skip spaces before a number, and parse consecutive digits by repeatedly multiplying its value by ten and adding the next digit.
3. On plus or minus, add the previous term to the sum and set the term to the parsed number with the required sign.
4. On multiplication or division, update the pending term in place.
5. Skip following spaces. If an operator remains, save it for the next number, otherwise finish.
6. Return the completed sum plus the last term.

## 5. Optimal Java Solution

```java
class Solution {
    public int calculate(String s) {
        long total = 0;
        long term = 0;
        char operator = '+';
        int index = 0;

        while (index < s.length()) {
            while (index < s.length() && s.charAt(index) == ' ') {
                index++;
            }

            long value = 0;
            while (index < s.length()) {
                char c = s.charAt(index);
                if (c < '0' || c > '9') {
                    break;
                }
                value = value * 10 + c - '0';
                index++;
            }

            switch (operator) {
                case '+' -> {
                    total += term;
                    term = value;
                }
                case '-' -> {
                    total += term;
                    term = -value;
                }
                case '*' -> term *= value;
                case '/' -> term /= value;
                default -> throw new IllegalArgumentException("Unknown operator");
            }

            while (index < s.length() && s.charAt(index) == ' ') {
                index++;
            }
            if (index < s.length()) {
                operator = s.charAt(index++);
            }
        }
        return (int) (total + term);
    }
}
```

### Code Explanation

The scanner knows a valid operand begins after optional spaces. Long accumulators give extra room for intermediate signed updates, and the official result guarantee makes the final int conversion safe.

## 6. Detailed Dry Run

### 6.1 Input

`s = "14 - 8 / 3 * 2 + 5"`.

### 6.2 Initial State

Sum 0, term 0, operator plus.

### 6.3 Execution Trace

| Preceding operator | Number | Completed sum after | Deferred term after |
| --- | --- | --- | --- |
| + | 14 | 0 | 14 |
| - | 8 | 14 | -8 |
| / | 3 | 14 | -2 |
| * | 2 | 14 | -4 |
| + | 5 | 10 | 5 |

### 6.4 Final State and Output

Return `10 + 5 = 15`. The term `8 / 3 * 2` is evaluated left to right and contributes −4.

## 7. Correctness Reasoning

After each operand, the sum contains exactly the complete additive terms and the pending term is the signed left-to-right evaluation of the unfinished multiplicative chain. An additive operator commits that chain and starts the next. A higher-precedence operator extends only that chain. With a nonnegative operand and nonzero divisor, negating the result of truncating division is equivalent to dividing the negated dividend with truncation toward zero. The negative sign can thus remain attached to the term. At input exhaustion, committing it completes the expression.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Single number | `" 42 "` | `42` | No actual operator. |
| Negative deferred division | `"7-5/2"` | `5` | Division truncates toward zero. |
| Left associativity | `"20/3*3"` | `18` | Evaluate division before the same-precedence product. |
| Largest operand | `"2147483647"` | `2147483647` | Safe decimal accumulation. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

A flat grammar with two precedence levels makes one pending term sufficient.

### 9.2 Problem-Solving Mental Model

Ask which part of the running evaluation can still change when you see the next operator.

### 9.3 Key Insight to Remember

Only the latest term is exposed to later multiplication or division.

### 9.4 Common Mistakes and Pitfalls

Adding the latest term immediately computes the wrong precedence. Forgetting to add it when the input ends omits the expression's last part.

### 9.5 Interviewer Expectations

Explain left associativity, Java's truncating division, and constant parser state.

### 9.6 Pattern Transfer

A parser with parentheses needs separate evaluation contexts, while a flat expression needs only the active precedence levels.

### 9.7 Memory Hook

Commit on plus or minus, update the pending term on multiply or divide.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(n) worst case.** Each of n characters is consumed once as a digit, space, or operator.

### 10.2 Space Complexity

**O(1) auxiliary.** One index, operator, parsed number, deferred term and completed sum are retained. **O(1) output.** A single int is returned.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(n) worst case | Each of n characters is consumed once as a digit, space, or operator. |
| Auxiliary Space | O(1) | One index, operator, parsed number, deferred term and completed sum are retained. |
| Output Space | O(1) | A single int is returned. |

## 11. Quick Revision Notes

- Pattern and state — completed sum plus one signed pending term.
- Invariant — each operand is folded into the correct precedence level.
- Boundary — the final term must be committed at end of input.
- Pitfall — preserve left-to-right order within a multiplicative chain.
- Time O(n) worst case. Auxiliary space O(1).
- Commit on plus or minus, update the pending term on multiply or divide.

## 12. References

- [LeetCode 227 — Basic Calculator II](https://leetcode.com/problems/basic-calculator-ii/description/)
