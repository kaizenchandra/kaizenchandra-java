# LeetCode 224 — Basic Calculator

## 1. Problem Statement

Evaluate a valid expression containing decimal integers, addition, subtraction, parentheses, and spaces. Unary minus is allowed, including before a parenthesized expression. Unary plus is not allowed. Return the result without calling a string-expression evaluator.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 224 |
| Difficulty | Hard |
| Primary Pattern | Stack |
| Supporting Patterns | Sign propagation; expression parsing |
| Data Structures | Sign-context deque and scalar accumulator |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/basic-calculator/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `"(1+(4+5+2)-3)+(6+8)"` | 23 | Apply each parenthesis context. |
| `"-(1-(2+3))"` | 4 | Both negative contexts affect the inner sum. |

### Constraints

- `1 <= s.length() <= 300,000`, with only digits, plus, minus, parentheses, and spaces.
- The expression is valid, has no consecutive operators, and each number and running calculation fits signed int.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

Addition and subtraction allow distributing an enclosing minus over an entire group. A cumulative sign per nesting level can turn the expression into one running sum of signed numbers.

### 2.2 Pattern Recognition

Parentheses create nested contexts, and the absence of multiplication allows signs to distribute. A stack is enough to track which sign contexts are active.

### 2.3 Optimal Strategy

The root context is +1. A plus uses the current context for the next operand and a minus negates it. When opening a group, push the operand's effective sign as the group's inherited context; pop on exit. Add each parsed literal with its effective sign.

### 2.4 Why This Approach?

One pass handles arbitrary nesting without recursive depth or materializing transformed expressions. The sign context carries all enclosing negations.

## 3. Interview Explanation

Since this expression has only plus and minus, I can distribute each enclosing minus across the numbers inside its parentheses. I’ll use a stack of effective group signs, with plus one at the root. When I see an operator, I set the next operand’s sign based on the current group sign, negating it for a minus. An opening parenthesis makes that operand sign the context for its whole group, so I push it. A closing parenthesis restores the previous context. Whenever I read a number, I add it to the total with its effective sign. This also handles unary minus because it just changes the sign of the following operand. I’ll parse each token once and store only the nested signs.

## 4. Step-by-Step Algorithm

1. Initialize the stack with +1, the next operand sign with +1, and the running total with zero.
2. Read characters from left to right, skipping spaces and collecting consecutive digits into one literal.
3. Add each literal multiplied by the current operand sign.
4. For plus or minus, derive the next sign from the top group context. For an open, push the current operand sign. For a close, pop the group.
5. Return the accumulated value.

## 5. Optimal Java Solution

```java
import java.util.ArrayDeque;
import java.util.Deque;

class Solution {
    public int calculate(String s) {
        Deque<Integer> contexts = new ArrayDeque<>();
        contexts.push(1);
        int sign = 1;
        long result = 0;
        int i = 0;
        while (i < s.length()) {
            char token = s.charAt(i++);
            if (token >= '0' && token <= '9') {
                long value = token - '0';
                while (i < s.length()) {
                    char next = s.charAt(i);
                    if (next < '0' || next > '9') {
                        break;
                    }
                    value = value * 10 + next - '0';
                    i++;
                }
                result += sign * value;
            } else if (token == '+') {
                sign = contexts.peek();
            } else if (token == '-') {
                sign = -contexts.peek();
            } else if (token == '(') {
                contexts.push(sign);
            } else if (token == ')') {
                contexts.pop();
            }
        }
        return (int) result;
    }
}
```

### Code Explanation

After opening a group, the operand sign already equals its inherited sign, so a number immediately inside is handled correctly. After closing, the next binary operator derives its sign from the now-current outer context. Long arithmetic safely holds the flattened running sum.

## 6. Detailed Dry Run

### 6.1 Input

`s="-(1-(2+3))"`.

### 6.2 Initial State

Group stack [+1], operand sign +1, total 0.

```mermaid
flowchart TD
    A["Root context +1"] --> B["Outer minus group: -1"]
    B --> C["Literal 1 contributes -1"]
    B --> D["Inner minus group: +1"]
    D --> E["Literals 2 and 3 contribute +5"]
```

### 6.3 Execution Trace

| Token | Group stack | Operand sign | Total after |
| --- | --- | --- | --- |
| − | [+1] | −1 | 0 |
| ( | [+1,−1] | −1 | 0 |
| 1 | [+1,−1] | −1 | −1 |
| − | [+1,−1] | +1 | −1 |
| ( | [+1,−1,+1] | +1 | −1 |
| 2+3 | [+1,−1,+1] | +1 | 4 |
| )) | [+1] | +1 | 4 |

### 6.4 Final State and Output

Return 4, equal to −1+2+3.

## 7. Correctness Reasoning

Within a group, each summand has sign equal to the product of all enclosing signs and its own local operator sign. The root starts with product +1. A plus preserves the enclosing product and a minus negates it. Entering parentheses makes that effective operand sign the product for all enclosed terms, which is precisely the value pushed on the stack. Popping restores the previous product. Hence every numeric literal is added with the sign it would have after algebraic distribution, and the final total equals the expression.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Leading unary minus | `"-2+1"` | −1 | Root context handles unary sign. |
| Unary in group | `"1-(-2)"` | 3 | Two negatives cancel. |
| Spaces and digits | `" 123 - 20 "` | 103 | Read complete literals. |
| Root grouping | `"(1+2)-(3-4)"` | 4 | Context restored between groups. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Parentheses contain additive expressions only, so a leading minus can be distributed safely.

### 9.2 Problem-Solving Mental Model

Determine each literal's sign relative to the entire expression before adding it.

### 9.3 Key Insight to Remember

A parenthesis frame needs only the cumulative sign.

### 9.4 Common Mistakes and Pitfalls

Flipping the current sign without using the enclosing context fails on nested subtraction. Reading digits separately as independent terms changes multi-digit values.

### 9.5 Interviewer Expectations

Trace unary minus and nested subtraction, and account for the depth-dependent stack.

### 9.6 Pattern Transfer

LeetCode 227 — Basic Calculator II has multiplication and division, so it tracks pending terms rather than distributing every operator as a sign.

### 9.7 Memory Hook

Push the group's effective sign and add each literal once.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**Θ(n) worst case.** Each of n characters is consumed once. Delimiters cause at most one stack push or pop apiece.

### 10.2 Space Complexity

**O(h) auxiliary.** The sign stack contains h+1 entries where h is maximum nesting depth. **O(1) output.** Return one signed value.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | Θ(n) worst case | Each of n characters is consumed once. Delimiters cause at most one stack push or pop apiece. |
| Auxiliary Space | O(h) | The sign stack contains h+1 entries where h is maximum nesting depth. |
| Output Space | O(1) | Return one signed value. |

## 11. Quick Revision Notes

- Pattern and state — inherited signs on a nesting stack.
- Invariant — the top context describes the sign of the current group.
- Boundary — unary minus may precede a literal or parenthesis.
- Pitfall — derive a new operator sign from the context, not from the previous operand.
- Time Θ(n) worst case. Auxiliary space O(h).
- Push the group's effective sign and add each literal once.

## 12. References

- [LeetCode 224 — Basic Calculator](https://leetcode.com/problems/basic-calculator/description/)
