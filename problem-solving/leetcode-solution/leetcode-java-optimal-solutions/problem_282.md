# LeetCode 282 — Expression Add Operators

## 1. Problem Statement

Insert binary +, −, and × operators into some gaps of `num` so the resulting expression evaluates to `target`. Leaving gaps unfilled makes multi-digit operands. Use each digit exactly once in its original order. Operands may be zero but cannot have a leading zero when they contain multiple digits. Return every matching expression in any order, using normal multiplication precedence.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 282 |
| Difficulty | Hard |
| Primary Pattern | Backtracking |
| Supporting Patterns | Incremental arithmetic, operator precedence |
| Data Structures | Character buffer, recursion stack, result list |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/expression-add-operators/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `num="123", target=6` | `["1+2+3","1*2*3"]` | Both operator choices evaluate to six. |
| `num="105", target=5` | `["1*0+5","10-5"]` | The number 05 is not an allowed operand. |

### Constraints

- `1 ≤ num.length ≤ 10`; every character is a decimal digit.
- The target is a signed 32-bit integer. Operands and intermediate arithmetic can exceed int.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

Explore valid operand boundaries and operator choices. To apply multiplication with precedence, remove the last signed term from the running total and replace it by that term times the new operand.

### 2.2 Pattern Recognition

“All expressions” requires enumeration and implies output-sensitive work. Normal precedence means a running total alone cannot support multiplication, but the most recent signed additive term is sufficient.

### 2.3 Optimal Strategy

Carry the next uncovered digit, buffer length, current total, and last signed term. Extend the next operand by one digit at a time, stopping after a lone leading zero. Dispatch the first operand without an operator and branch on +, −, and × for every subsequent one.

### 2.4 Why This Approach?

Incremental parsing and one shared output buffer make each exploration step constant work apart from creating a matched result. Arithmetic never needs to reparse a generated expression.

## 3. Interview Explanation

I would backtrack over the operands and operators. At each digit position I extend the next operand until I reach the end, except that a zero can only stand by itself if it starts the operand. For the first operand I copy its value directly. After that I can add or subtract a new operand easily, remembering that signed term. For multiplication I must undo the previous term's contribution to the running total, then replace it with the previous term times the new number. This also handles cases such as two minus three times four because the last term carries its sign. I use long arithmetic and a reusable character buffer, then copy a result only when a full expression matches. The search is exponential in the gap count, and building the returned strings adds time proportional to their total length.

## 4. Step-by-Step Algorithm

1. Allocate a buffer of length 2n−1 and start with no digits, no operator text, and zero evaluation state.
2. If all digits are consumed, copy the active buffer into the result only when the total equals the target.
3. Otherwise extend the next operand digit by digit in the buffer. Break on a multi-digit operand beginning with zero.
4. For the first operand, recurse with its value as the total and last term.
5. For the other operands, write each of the three operators in the pending slot and recurse with the updated total and signed term. For multiplication, replace the previous term with its product.
6. Return the collected expression strings after backtracking finishes.

## 5. Optimal Java Solution

```java
import java.util.ArrayList;
import java.util.List;

class Solution {
    public List<String> addOperators(String num, int target) {
        List<String> result = new ArrayList<>();
        char[] expression = new char[2 * num.length() - 1];
        search(num, target, 0, expression, 0, 0, 0, result);
        return result;
    }

    private void search(String num, int target, int start, char[] expression, int length,
                        long total, long lastTerm, List<String> result) {
        if (start == num.length()) {
            if (total == target) {
                result.add(new String(expression, 0, length));
            }
            return;
        }
        int operandStart = start == 0 ? length : length + 1;
        long operand = 0;
        for (int end = start; end < num.length(); end++) {
            if (end > start && num.charAt(start) == '0') {
                break;
            }
            char digit = num.charAt(end);
            operand = operand * 10 + digit - '0';
            int nextLength = operandStart + end - start + 1;
            expression[nextLength - 1] = digit;
            if (start == 0) {
                search(num, target, end + 1, expression, nextLength, operand, operand, result);
            } else {
                expression[length] = '+';
                search(num, target, end + 1, expression, nextLength, total + operand, operand, result);
                expression[length] = '-';
                search(num, target, end + 1, expression, nextLength, total - operand, -operand, result);
                expression[length] = '*';
                long product = lastTerm * operand;
                search(num, target, end + 1, expression, nextLength, total - lastTerm + product, product, result);
            }
        }
    }
}
```

### Code Explanation

The recursive call writes only at or after its supplied buffer length, preserving earlier digits during deeper exploration. The operand range grows by one digit each iteration, so its value and buffer need one update. Each product has at most ten input digits contributing and magnitude below 10¹⁰, and the sum of at most ten such terms fits comfortably in long.

## 6. Detailed Dry Run

### 6.1 Input

`num="105", target=5`.

### 6.2 Initial State

No digits are consumed. The expression is empty and total and last term are both zero.

```mermaid
flowchart TD
    A["Choose first operand for 105"] --> B["1: choose 0, skip 05"]
    A --> C["10: choose 5"]
    A --> D["105: mismatches"]
    B --> E["1*0 then +5: record"]
    C --> F["10-5: record"]
```

### 6.3 Execution Trace

| Prefix after first choices | Signed term and total | Full candidates in traversal order | Values and action |
| --- | --- | --- | --- |
| 1+0 | 0, 1 | 1+0+5, 1+0-5, 1+0*5 | 6, −4, 1 |
| 1-0 | 0, 1 | 1-0+5, 1-0-5, 1-0*5 | 6, −4, 1 |
| 1*0 | 0, 0 | 1*0+5, 1*0-5, 1*0*5 | 5, −5, 0; save the first |
| 1 then 05 | Invalid operand | None | Skip by leading-zero check |
| 10 | 10, 10 | 10+5, 10-5, 10*5 | 15, 5, 50; save the second |
| 105 | 105, 105 | 105 | 105 |

### 6.4 Final State and Output

Return `["1*0+5","10-5"]`. The trace visits every legal expression for this input.

## 7. Correctness Reasoning

Every legal expression has a unique sequence of operand endpoints and operators. The search includes exactly those choices, excluding only forbidden leading-zero operands. The maintained total is the prefix's expression value and last term is its final signed product term. Addition and subtraction introduce a new signed term; multiplication extends only the last product, so replacement preserves operator precedence. Induction on operand count establishes exact evaluation, making the leaf test both sound and complete.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| One number | `"7", 7` | `["7"]` | An operator is optional. |
| Zeros | `"00", 0` | `["0+0","0-0","0*0"]` | Exclude the operand 00. |
| Precedence after subtraction | `"234", -10` | `["2-3*4"]` | Replace a negative final term. |
| Wide unbroken operand | `"9999999999", -2147483648` | `[]` | Parsing ten digits must not overflow. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Returning all expressions implies enumerating choices; multiplication precedence suggests carrying signed product state.

### 9.2 Problem-Solving Mental Model

Separate the already settled sum from the only part a trailing multiplication may change.

### 9.3 Key Insight to Remember

Multiplication edits the last signed term, so update as total minus last plus the extended term.

### 9.4 Common Mistakes and Pitfalls

Prune 05 while allowing 0; forbid a leading operator; keep subtraction's last term negative; use long before multiplying.

### 9.5 Interviewer Expectations

Explain branch completeness, precedence, buffer restoration by length, and output construction cost.

### 9.6 Pattern Transfer

Evaluate Reverse Polish Notation (150) also reduces operators over subexpressions, but precedence is encoded by postfix order.

### 9.7 Memory Hook

Tweak the last signed term when multiplying.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(4^(n−1) + nR).** For n digits, each of n−1 gaps has up to four choices. There are at most a geometric sum of prefix states across prefix lengths. Each explored child performs constant arithmetic and buffer work; producing R strings costs O(nR).

### 10.2 Space Complexity

**O(n) auxiliary.** Fixed character buffer and at most n recursion frames, excluding returned strings. **O(nR) output.** Each returned expression contains n digits and at most n−1 operators.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(4^(n−1) + nR) | For n digits, each of n−1 gaps has up to four choices. There are at most a geometric sum of prefix states across prefix lengths. Each explored child performs constant arithmetic and buffer work; producing R strings costs O(nR). |
| Auxiliary Space | O(n) | Fixed character buffer and at most n recursion frames, excluding returned strings. |
| Output Space | O(nR) | Each returned expression contains n digits and at most n−1 operators. |

## 11. Quick Revision Notes

- Pattern: operator and operand backtracking.
- State: position, expression length, total, last signed product term.
- For ×, replace the last term rather than multiply the entire sum.
- Bounds: O(4^(n−1)+nR) time and O(n) auxiliary space.
- Hook: multiply the last term only.
- Time O(4^(n−1) + nR). Auxiliary space O(n).
- Tweak the last signed term when multiplying.

## 12. References

- [LeetCode 282 — Expression Add Operators](https://leetcode.com/problems/expression-add-operators/description/)
