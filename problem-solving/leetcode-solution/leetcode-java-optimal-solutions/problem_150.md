# LeetCode 150 — Evaluate Reverse Polish Notation

## 1. Problem Statement

Evaluate an arithmetic expression supplied as postfix tokens. Each binary operator follows its two operands, which may themselves be subexpressions. Support +, −, ×, and integer division truncated toward zero. Return the integer value and preserve the tokens.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 150 |
| Difficulty | Medium |
| Primary Pattern | Stack |
| Supporting Patterns | Arithmetic expression evaluation |
| Data Structures | Primitive integer stack |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/evaluate-reverse-polish-notation/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `["2","1","+","3","*"]` | `9` | Add 2 and 1, then multiply by 3. |
| `["7","-3","/"]` | `-2` | Division truncates toward zero. |

### Constraints

- `1 ≤ tokens.length ≤ 10,000`. A token is one of the four operators or an integer in `[−200,200]`.
- The expression is valid, divisors are nonzero, and the result and every intermediate value fit a signed 32-bit integer.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

At an operator, its arguments are the two most recent uncombined subexpressions. Reduce those to one value and continue.

### 2.2 Pattern Recognition

Postfix notation puts operands before the operation. Nested expressions require recovering the most recent completed values first, which gives stack order.

### 2.3 Optimal Strategy

Push integers. For an operator pop the right operand first and combine it with the left operand still at the top. Replace the left slot with the result.

### 2.4 Why This Approach?

Reducing as tokens arrive avoids materializing an expression tree. Primitive stack entries avoid boxing.

## 3. Interview Explanation

I would evaluate the expression in one pass with a stack. In postfix order, an integer contributes a completed value and an operator can immediately use the two most recent completed values. That also handles nested subexpressions because the result goes back onto the stack just like an integer. The first value I pop is the right operand, which matters for subtraction and division. I use the previous stack slot for the left operand and overwrite it with the result. A negative integer token has more than one character, so a one-character operator check does not confuse it with subtraction. Java integer division already truncates toward zero. The input guarantees that the stack operations are valid and integer results fit. After the final token exactly one result remains. Time and worst-case auxiliary space are both linear in the token count.

## 4. Step-by-Step Algorithm

1. Allocate a primitive stack and set the logical size to zero.
2. Read each token. If it is a one-character operator, pop the right operand, read the left operand from the previous slot, and store their result there.
3. Otherwise parse the token as an integer and push it.
4. Return the sole entry after the last token.

## 5. Optimal Java Solution

```java
class Solution {
    public int evalRPN(String[] tokens) {
        int[] stack = new int[tokens.length];
        int size = 0;
        for (String token : tokens) {
            char first = token.charAt(0);
            if (token.length() == 1 && (first == '+' || first == '-' || first == '*' || first == '/')) {
                int right = stack[--size];
                int left = stack[size - 1];
                stack[size - 1] = switch (first) {
                    case '+' -> left + right;
                    case '-' -> left - right;
                    case '*' -> left * right;
                    default -> left / right;
                };
            } else {
                stack[size++] = Integer.parseInt(token);
            }
        }
        return stack[0];
    }
}
```

### Code Explanation

`size` points to the next free slot. An operator removes one logical entry overall, and the switch preserves left-to-right operand order.

## 6. Detailed Dry Run

### 6.1 Input

`["4","13","5","/","+"]`.

### 6.2 Initial State

The stack is empty.

### 6.3 Execution Trace

| Token | Stack before | Effect | Stack after |
| --- | --- | --- | --- |
| 4 | [] | Push 4 | [4] |
| 13 | [4] | Push 13 | [4,13] |
| 5 | [4,13] | Push 5 | [4,13,5] |
| / | [4,13,5] | 13 / 5 = 2 | [4,2] |
| + | [4,2] | 4 + 2 = 6 | [6] |

### 6.4 Final State and Output

Return 6, the single completed expression.

## 7. Correctness Reasoning

After each token the stack lists complete postfix subexpressions that still await combination, in occurrence order. An integer appends a new such expression. By postfix grammar, a binary operator combines the last two, earlier as left and later as right, preserving the invariant. A valid complete expression leaves a stack containing exactly its evaluation.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Single operand | `["-20"]` | `-20` | Negative literal. |
| Subtraction order | `["2","5","-"]` | `-3` | Right operand is popped first. |
| Negative division | `["7","-3","/"]` | `-2` | Truncate toward zero. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Operators come after their operands, and subexpressions nest.

### 9.2 Problem-Solving Mental Model

Ask which completed values the current operator consumes and which was written first.

### 9.3 Key Insight to Remember

A computed subexpression becomes another stack operand.

### 9.4 Common Mistakes and Pitfalls

Do not reverse the popped operands or interpret "-3" as an operator. Skip floating-point arithmetic.

### 9.5 Interviewer Expectations

Explain the stack invariant and show how Java's division matches the contract.

### 9.6 Pattern Transfer

Basic Calculator (224) also keeps partial arithmetic state, with parentheses determining when reductions occur.

### 9.7 Memory Hook

Pop right, read left, store their result.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(n).** Scan n tokens once. Each operand token has bounded length, and every push, pop, and operation is constant time.

### 10.2 Space Complexity

**O(n) auxiliary.** The array reserves n entries for intermediate results. **O(1) output.** Return one integer.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(n) | Scan n tokens once. Each operand token has bounded length, and every push, pop, and operation is constant time. |
| Auxiliary Space | O(n) | The array reserves n entries for intermediate results. |
| Output Space | O(1) | Return one integer. |

## 11. Quick Revision Notes

- Pattern: postfix stack.
- Operators consume two latest values in reverse pop order.
- Single-character operator check preserves negative literals.
- Bounds: O(n) time and space.
- Hook: pop right first.
- Time O(n). Auxiliary space O(n).
- Pop right, read left, store their result.

## 12. References

- [LeetCode 150 — Evaluate Reverse Polish Notation](https://leetcode.com/problems/evaluate-reverse-polish-notation/description/)
