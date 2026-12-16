# LeetCode 1047 — Remove All Adjacent Duplicates In String

## 1. Problem Statement

Repeatedly remove two adjacent equal letters from s while such a pair exists. Return the final string. The problem guarantees that legal removal sequences all end with the same reduced string.

### Problem Information

| Attribute | Details |
| --- | --- |
| LeetCode Number | 1047 |
| Difficulty | Easy |
| Primary Pattern | Stack |
| Supporting Patterns | Reduced-prefix invariant |
| Data Structures | Primitive character stack |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/remove-all-adjacent-duplicates-in-string/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| "abbaca" | "ca" | Remove bb, then the newly adjacent aa. |
| "azxxzy" | "ay" | Removing xx brings two z characters together. |

### Constraints

- 1 ≤ s.length ≤ 100,000 and all characters are lowercase English letters.
- Cascading deletions favor a single stack pass.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

When the processed prefix is already reduced, the next character can only create a removable pair at its end. A stack exposes that end directly.

### 2.2 Pattern Recognition

Deleting adjacent equal values can bring distant values into contact. The current reduced prefix has the last surviving character immediately available for the next decision.

### 2.3 Optimal Strategy

For each character, compare it with the top visible character. Pop on equality, otherwise push. Return a string built from the occupied stack prefix.

### 2.4 Why This Approach?

Previously reduced portions never need repeated scans, and a primitive stack avoids boxing individual characters.

## 3. Interview Explanation

I would scan left to right and keep a stack representing the reduced form of everything I have read. Before adding a new character, the stack has no adjacent equal pair. That means any new removable pair must involve the character I am adding and the current top. If they match, I pop the top and discard the new character. Otherwise I push it. Popping exposes an earlier piece of the reduced prefix, which is already valid and can interact with later input. This handles chain reactions without restarting the scan. I use a character array with a size counter as the stack. The algorithm takes linear time and uses at most one stack slot per input character.

## 4. Step-by-Step Algorithm

1. Create an input-length character buffer and set the occupied size to zero.
2. Read the input from left to right.
3. When the top equals the next letter, decrease the size to cancel the pair.
4. Otherwise write the next letter at the current size and increment the size.
5. Return a string from the occupied buffer prefix only.

## 5. Optimal Java Solution

```java
class Solution {
    public String removeDuplicates(String s) {
        char[] stack = new char[s.length()];
        int size = 0;
        for (int i = 0; i < s.length(); i++) {
            char letter = s.charAt(i);
            if (size > 0 && stack[size - 1] == letter) {
                size--;
            } else {
                stack[size++] = letter;
            }
        }
        return new String(stack, 0, size);
    }
}
```

### Code Explanation

Popped array slots can retain stale characters because size defines the only live region. Checking size before indexing the top handles the empty stack.

## 6. Detailed Dry Run

### 6.1 Input

s = "abbaca".

### 6.2 Initial State

The stack is empty.

### 6.3 Execution Trace

| Index and letter | Stack before | Action | Stack after |
| --- | --- | --- | --- |
| 0 a | "" | Push | "a" |
| 1 b | "a" | Push | "ab" |
| 2 b | "ab" | Cancel bb | "a" |
| 3 a | "a" | Cancel aa | "" |
| 4 c | "" | Push | "c" |
| 5 a | "c" | Push | "ca" |

### 6.4 Final State and Output

Return "ca". It contains no adjacent equal letters.

## 7. Correctness Reasoning

The stack initially represents a reduced empty prefix. Given a reduced processed prefix, adding one letter can introduce a duplicate pair only at the boundary with its last character. If the pair forms, removing it leaves a prefix of the former reduced stack, which is itself reduced. If it does not form, the extended stack is reduced. Both decisions perform only permitted operations and maintain a reduced form. At termination the stack is one valid final reduction, and the uniqueness guarantee makes it the required result.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| One letter | "a" | "a" | Cannot remove a singleton. |
| Entire cancellation | "abba" | "" | Removing bb exposes aa. |
| Odd run | "aaa" | "a" | Only two at a time cancel. |
| Already reduced | "abc" | "abc" | Every element is retained. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Look for repeated adjacent cancellation and the ability to expose an earlier surviving symbol.

### 9.2 Problem-Solving Mental Model

Maintain a reduced prefix, then ask where the next input can introduce a violation.

### 9.3 Key Insight to Remember

Only the stack top can form a new pair with the incoming letter.

### 9.4 Common Mistakes and Pitfalls

Do not advance the logical size after a pop, and exclude stale slots from the final string.

### 9.5 Interviewer Expectations

Explain both the reduced-prefix invariant and how a later character causes a chain reaction.

### 9.6 Pattern Transfer

A reduced-prefix stack also handles adjacent opposite-sign pairs or larger cancellation runs with extra state.

### 9.7 Memory Hook

Match the stack top to cancel, otherwise push.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**Θ(n).** Inspect each input character once and copy the surviving prefix once.

### 10.2 Space Complexity

**O(n) auxiliary.** One char buffer stores the reduced prefix. **O(r) output.** The returned string has r surviving characters.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
| --- | --- | --- |
| Time Complexity | Θ(n) | Inspect each input character once and copy the surviving prefix once. |
| Auxiliary Space | O(n) | One char buffer stores the reduced prefix. |
| Output Space | O(r) | The returned string has r surviving characters. |

## 11. Quick Revision Notes

- Pattern: stack cancellation.
- The stack is always reduced after each character.
- Return only the occupied buffer prefix.
- Θ(n) time, O(n) auxiliary space.
- Match the stack top to cancel, otherwise push.

## 12. References

- [LeetCode 1047 — Remove All Adjacent Duplicates In String](https://leetcode.com/problems/remove-all-adjacent-duplicates-in-string/description/)
