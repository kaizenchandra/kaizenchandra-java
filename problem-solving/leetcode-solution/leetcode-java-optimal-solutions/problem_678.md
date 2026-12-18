# LeetCode 678 — Valid Parenthesis String

## 1. Problem Statement

Given a string of parentheses and asterisks, decide whether each asterisk can be replaced independently by an opening parenthesis, a closing parenthesis, or nothing so the result is balanced. Every close must match an earlier open, and all opens must be matched at the end.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 678 |
| Difficulty | Medium |
| Primary Pattern | Greedy Algorithms |
| Supporting Patterns | Interval of reachable balances |
| Data Structures | Two scalar bounds |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/valid-parenthesis-string/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `"(*)"` | `true` | Treat the asterisk as empty. |
| `"(*))"` | `true` | Treat the asterisk as an opening parenthesis. |

### Constraints

- The string has 1 through 100 characters, each `'('`, `')'`, or `'*'`.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

For each prefix the reachable nonnegative balances form an interval. The smallest and largest reachable unmatched-open counts summarize all choices.

### 2.2 Pattern Recognition

A wildcard offers three consecutive changes −1, 0, and +1. This causes reachable balances to stay contiguous, enabling interval tracking instead of a set.

### 2.3 Optimal Strategy

Increment both bounds for an open and decrement both for a close. A star decreases the lower bound and increases the upper bound. Reject a negative upper bound and clamp the lower bound to zero.

### 2.4 Why This Approach?

The algorithm preserves all feasible balances in two numbers, even if different assignments produce different balances within the same prefix.

## 3. Interview Explanation

I would track how many unmatched opens a valid prefix could have. For each prefix I keep the minimum and maximum feasible values. An opening parenthesis shifts both up by one. A closing parenthesis shifts both down by one, and a star widens the interval because it can close one, do nothing, or open one. If the maximum goes below zero, every interpretation has closed too many parentheses and I can reject. A negative minimum simply means some assignments are invalid, so I discard those by clamping it to zero. The reachable balances never develop gaps under these operations. If the final minimum is zero, an assignment closes all remaining opens. The scan is linear and keeps only the two bounds.

## 4. Step-by-Step Algorithm

1. Initialize minimum and maximum balances to zero.
2. For '(' increment both. For ')' decrement both. For '*' decrement minimum and increment maximum.
3. Return false if maximum becomes negative, otherwise clamp minimum to zero.
4. Return true exactly when the final minimum is zero.

## 5. Optimal Java Solution

```java
class Solution {
    public boolean checkValidString(String s) {
        int minimum = 0;
        int maximum = 0;
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c == '(') {
                minimum++;
                maximum++;
            } else if (c == ')') {
                minimum--;
                maximum--;
            } else {
                minimum--;
                maximum++;
            }
            if (maximum < 0) {
                return false;
            }
            minimum = Math.max(0, minimum);
        }
        return minimum == 0;
    }
}
```

### Code Explanation

The upper bound must be checked before clamping. A smallest balance of zero alone does not rescue a prefix whose entire interval has dropped below zero.

## 6. Detailed Dry Run

### 6.1 Input

`s="(*))"`.

### 6.2 Initial State

Reachable balances are [0,0].

### 6.3 Execution Trace

| Symbol | Minimum before clamp | Maximum | Feasible range |
| --- | --- | --- | --- |
| ( | 1 | 1 | [1,1] |
| * | 0 | 2 | [0,2] |
| ) | −1 | 1 | [0,1] |
| ) | −1 | 0 | [0,0] |

### 6.4 Final State and Output

Return true. Assigning the star to an opening parenthesis balances the string.

## 7. Correctness Reasoning

Initially the only feasible balance is zero. An open shifts the whole interval up; a close shifts down and discards balances below zero. A star takes the union of the interval shifted down, left unchanged, and shifted up. Those sets overlap or touch as integer intervals, so after discarding negatives the set remains contiguous. Consequently the two bounds represent exactly the feasible prefix balances at each step. A negative maximum means none exist, and a final interval containing zero is equivalent to a valid full interpretation.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Star alone | `"*"` | `true` | Use empty. |
| Extra close | `"(*)))"` | `false` | Largest balance eventually negative. |
| Extra open | `"((*)"` | `true` | Choose the star as close, leaving final close to match. |
| Forced open remains | `"(((*"` | `false` | Minimum remains positive. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Wildcard changes span consecutive balance increments, making the possible balances an interval.

### 9.2 Problem-Solving Mental Model

Track extremal valid prefixes and reject only when all interpretations fail.

### 9.3 Key Insight to Remember

Clamp the minimum to exclude invalid prefixes, but a negative maximum rejects the string.

### 9.4 Common Mistakes and Pitfalls

Allow stars to be empty and require zero to be reachable at the end.

### 9.5 Interviewer Expectations

Prove interval continuity instead of arguing only from two independent bounds.

### 9.6 Pattern Transfer

Valid Parentheses (20) tracks a single deterministic nesting state instead of an interval of choices.

### 9.7 Memory Hook

Keep the full feasible balance interval in two numbers.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(n).** For n input symbols, update the two bounds once per character and stop early if the upper bound goes negative.

### 10.2 Space Complexity

**O(1) auxiliary.** Two feasible balance bounds. **O(1) output.** Return a boolean.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(n) | For n input symbols, update the two bounds once per character and stop early if the upper bound goes negative. |
| Auxiliary Space | O(1) | Two feasible balance bounds. |
| Output Space | O(1) | Return a boolean. |

## 11. Quick Revision Notes

- Pattern is greedy range tracking.
- A negative upper bound is impossible, and final lower bound zero is required.
- Time O(n). Auxiliary space O(1).
- Keep the full feasible balance interval in two numbers.

## 12. References

- [LeetCode 678 — Valid Parenthesis String](https://leetcode.com/problems/valid-parenthesis-string/description/)
