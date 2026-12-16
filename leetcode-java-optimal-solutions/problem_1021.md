# LeetCode 1021 — Remove Outermost Parentheses

## 1. Problem Statement

Split a valid parentheses string into primitive balanced components, where a primitive is nonempty and cannot be split into two nonempty balanced strings. Remove the first and last parentheses of each component and concatenate the remaining text in order.

### Problem Information

| Attribute | Details |
| --- | --- |
| LeetCode Number | 1021 |
| Difficulty | Easy |
| Primary Pattern | Arrays and Strings |
| Supporting Patterns | Nesting-depth invariant |
| Data Structures | StringBuilder |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/remove-outermost-parentheses/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| "(()())(())" | "()()()" | The interiors of the two components are "()()" and "()". |
| "()()" | "" | Both primitives contain only the two removed characters. |

### Constraints

- 1 ≤ s.length ≤ 100,000, every character is '(' or ')', and the string is valid.
- Validity guarantees no negative nesting depth and a final depth of zero.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

Each primitive begins when nesting leaves zero and ends when it returns to zero. A depth counter detects both outer characters without storing a stack or splitting substrings.

### 2.2 Pattern Recognition

The task asks about balanced groups and nesting boundaries, but no information about individual opening positions is needed. Track only depth.

### 2.3 Optimal Strategy

For an opening parenthesis, keep it when the current depth is positive, then increment depth. For a closing parenthesis, decrement first and keep it only when the resulting depth is positive.

### 2.4 Why This Approach?

The depth transition tells whether a parenthesis is an outer boundary at the moment it is read. The algorithm writes each retained character once in input order.

## 3. Interview Explanation

I would track nesting depth while scanning the string. The start of each primitive is the opening parenthesis that takes the depth from zero to one. Its matching final parenthesis takes the depth from one back to zero. Those are the only characters I remove. When I see an opening parenthesis, I check the depth before incrementing it and keep the character if it was already positive. For a closing parenthesis I decrement first, then keep it if the depth is still positive. This handles nested pairs and adjacent primitives with the same rule. Because the input is valid, the depth never goes negative. The scan takes linear time and the only substantial allocation is the builder for the output.

## 4. Step-by-Step Algorithm

1. Initialize depth to zero and create a result builder.
2. For an opening parenthesis, append it only if depth is already positive, then increment depth.
3. For a closing parenthesis, decrement depth and append it only if depth remains positive.
4. Return the builder as a string.

## 5. Optimal Java Solution

```java
class Solution {
    public String removeOuterParentheses(String s) {
        StringBuilder result = new StringBuilder(s.length());
        int depth = 0;
        for (int i = 0; i < s.length(); i++) {
            char bracket = s.charAt(i);
            if (bracket == '(') {
                if (depth > 0) {
                    result.append(bracket);
                }
                depth++;
            } else {
                depth--;
                if (depth > 0) {
                    result.append(bracket);
                }
            }
        }
        return result.toString();
    }
}
```

### Code Explanation

The two checks use different sides of the depth update so the first and last character of each primitive are handled symmetrically. The valid-input guarantee permits treating the non-opening branch as closing.

## 6. Detailed Dry Run

### 6.1 Input

s = "(())()".

### 6.2 Initial State

Depth = 0 and the builder is empty.

### 6.3 Execution Trace

| Index and character | Depth before | Depth after | Action | Output so far |
| --- | --- | --- | --- | --- |
| 0 ( | 0 | 1 | Drop | "" |
| 1 ( | 1 | 2 | Keep | "(" |
| 2 ) | 2 | 1 | Keep | "()" |
| 3 ) | 1 | 0 | Drop | "()" |
| 4 ( | 0 | 1 | Drop | "()" |
| 5 ) | 1 | 0 | Drop | "()" |

### 6.4 Final State and Output

Return "()". The primitive components are "(())" and "()".

## 7. Correctness Reasoning

Depth is the number of currently unmatched openings. For valid input, consecutive zero-depth positions delimit exactly the primitive components: each such segment is balanced and has no earlier internal split at depth zero. The first opening in each segment is the unique opening whose old depth is zero. The final closing is the unique one whose new depth is zero. Therefore the checks remove exactly the two outer characters per segment, preserving all remaining order.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| One primitive pair | "()" | "" | Both characters are dropped. |
| Several primitives | "()()" | "" | Every return to zero closes one component. |
| Deep nesting | "((()))" | "(())" | Only the outer layer is removed. |
| Mixed | "(())()" | "()" | Nonempty and empty interiors concatenate. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Look for primitive balanced components and whether an opening or closing is at the outer layer.

### 9.2 Problem-Solving Mental Model

Translate primitive boundaries into returns of a balance counter to zero.

### 9.3 Key Insight to Remember

Opening checks the old depth, closing checks the new depth.

### 9.4 Common Mistakes and Pitfalls

Do not remove only the first and last input character. Make the closing decision after decreasing depth.

### 9.5 Interviewer Expectations

Describe the primitive decomposition through balance and distinguish the temporary builder from the returned string.

### 9.6 Pattern Transfer

A depth counter also identifies top-level separators and regions in strings over one bracket type.

### 9.7 Memory Hook

Drop the characters that cross between depths zero and one.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**Θ(n).** Scan n input characters and construct at most n output characters.

### 10.2 Space Complexity

**O(n) including the builder auxiliary.** The depth counter itself uses O(1). This implementation reserves an input-sized temporary character buffer. **O(r) output.** The resulting string holds r retained parentheses.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
| --- | --- | --- |
| Time Complexity | Θ(n) | Scan n input characters and construct at most n output characters. |
| Auxiliary Space | O(n) including the builder | The depth counter itself uses O(1). This implementation reserves an input-sized temporary character buffer. |
| Output Space | O(r) | The resulting string holds r retained parentheses. |

## 11. Quick Revision Notes

- Pattern: balance counter for primitive parentheses.
- The valid input guarantees every component returns to zero.
- Retain all characters except the two boundaries of each component.
- Θ(n) time, O(n) including the builder auxiliary space.
- Drop the characters that cross between depths zero and one.

## 12. References

- [LeetCode 1021 — Remove Outermost Parentheses](https://leetcode.com/problems/remove-outermost-parentheses/description/)
