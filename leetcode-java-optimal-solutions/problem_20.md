# LeetCode 20 — Valid Parentheses

## 1. Problem Statement

Given a string of round, square, and curly brackets, decide whether it is balanced. An opening bracket must be followed by its corresponding closing type, and nested pairs must close in reverse opening order. Every closing bracket needs a matching opener. The solution reads the string in its supplied order.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 20 |
| Difficulty | Easy |
| Primary Pattern | Stack |
| Supporting Patterns | Bracket matching |
| Data Structures | Primitive character stack |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/valid-parentheses/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `"([]){}"` | `true` | The square pair closes before the outside round pair. |
| `"([)]"` | `false` | The round closing bracket appears while the square pair is still open. |

### Constraints

- `1 <= s.length() <= 10,000`.
- Every character is one of `(`, `)`, `[`, `]`, `{`, or `}`. The fixed input alphabet permits simple direct dispatch.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

The most recently opened and still unmatched pair is the first one that can close. Recording the closing symbol at each opening lets every closing character check one expected value.

### 2.2 Pattern Recognition

Nesting means the last unfinished operation must finish first. A counter can track depth, but different bracket types require preserving the order of pending obligations.

### 2.3 Optimal Strategy

Keep a stack of expected closing characters. Read left to right, pushing on opens and consuming the top on a matching close. Reject a missing or mismatched expectation. At the end, require an empty stack.

### 2.4 Why This Approach?

Pair validation never searches beyond the stack top. A primitive array is bounded by the input size and avoids boxing or node allocation.

## 3. Interview Explanation

I want to track the outstanding bracket types in nesting order. When I see an opening bracket, I push the closer it expects. For a closing bracket, the top of the stack must match. If there's no top, the closer has no opener. If the type differs, accepting that closer would cross a pair that should close first. I pop after a match and continue. Once I've read the whole string, I check the stack is empty so that any trailing opening brackets are detected. That gives a single scan with constant work for each character. The stack can grow linearly when the input opens many pairs before closing them.

## 4. Step-by-Step Algorithm

1. Allocate a character array of the input length and set `size` to zero.
2. Visit each character. Push `)`, `]`, or `}` for the corresponding opener.
3. For a closer, return false when the stack is empty or the popped expectation differs.
4. After the scan, return whether the stack size is zero.

## 5. Optimal Java Solution

```java
class Solution {
    public boolean isValid(String s) {
        char[] expected = new char[s.length()];
        int size = 0;

        for (int i = 0; i < s.length(); i++) {
            char token = s.charAt(i);
            switch (token) {
                case '(' -> expected[size++] = ')';
                case '[' -> expected[size++] = ']';
                case '{' -> expected[size++] = '}';
                default -> {
                    if (size == 0 || expected[--size] != token) {
                        return false;
                    }
                }
            }
        }
        return size == 0;
    }
}
```

### Code Explanation

`size` is both the count of pending closers and the next free stack position. The empty check short-circuits the decrement, so the pop never indexes below zero.

## 6. Detailed Dry Run

### 6.1 Input

`s = "([]){}"`.

### 6.2 Initial State

`size = 0` and the stack is empty.

### 6.3 Execution Trace

| Index | Token | Stack before, bottom to top | Stack after |
| --- | --- | --- | --- |
| 0 | `(` | `[]` | `[')']` |
| 1 | `[` | `[')']` | `[')', ']']` |
| 2 | `]` | `[')', ']']` | `[')']` |
| 3 | `)` | `[')']` | `[]` |
| 4 | `{` | `[]` | `['}']` |
| 5 | `}` | `['}']` | `[]` |

### 6.4 Final State and Output

The scan reaches the end with zero pending closers, so the result is true.

## 7. Correctness Reasoning

For every prefix processed without rejection, the stack records exactly its unmatched opens as expected closes, in opening order. The empty prefix satisfies this. An open adds the appropriate obligation. A close can legally discharge only the top obligation, so a failed comparison rules out validity and a successful pop preserves the invariant. The final emptiness test ensures every open was matched.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Early close | `"]"` | `false` | No corresponding opener. |
| Trailing opens | `"(("` | `false` | Stack must be empty after the scan. |
| Crossed types | `"([)]"` | `false` | Counts of each type alone are insufficient. |
| Adjacent pairs | `"()[]{}"` | `true` | A new independent pair may follow a finished pair. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

A closer must match the latest unfinished opener, even when multiple bracket types occur.

### 9.2 Problem-Solving Mental Model

Translate each open into an obligation for the future. Ask which outstanding obligation is eligible to finish now.

### 9.3 Key Insight to Remember

The next required closer is always at the top of the stack.

### 9.4 Common Mistakes and Pitfalls

Counting each bracket type separately accepts crossing pairs. Checking only encountered closers misses an unfinished suffix of opens.

### 9.5 Interviewer Expectations

Explain both failure modes during scanning and the final stack check.

### 9.6 Pattern Transfer

LeetCode 22 — Generate Parentheses uses the same prefix-feasibility rule for a single bracket type. With only one type, a count can represent the stack depth.

### 9.7 Memory Hook

Push what you expect to close.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(n) worst case.** The n input characters are read at most once each, with constant work per character.

### 10.2 Space Complexity

**O(n) auxiliary.** The primitive array reserves n slots for pending closers. **O(1) output.** The result is one boolean.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(n) worst case | The n input characters are read at most once each, with constant work per character. |
| Auxiliary Space | O(n) | The primitive array reserves n slots for pending closers. |
| Output Space | O(1) | The result is one boolean. |

## 11. Quick Revision Notes

- Pattern and state — last-in, first-out expected closers.
- Invariant — the top is the only legal next closer.
- Boundary — a closer on an empty stack fails immediately.
- Pitfall — remaining opens make the final prefix invalid.
- Time O(n) worst case. Auxiliary space O(n).
- Push what you expect to close.

## 12. References

- [LeetCode 20 — Valid Parentheses](https://leetcode.com/problems/valid-parentheses/description/)
