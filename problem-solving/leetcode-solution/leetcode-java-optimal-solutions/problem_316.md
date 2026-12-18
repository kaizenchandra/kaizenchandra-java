# LeetCode 316 — Remove Duplicate Letters

## 1. Problem Statement

Delete letters from a lowercase string so that each distinct input letter appears exactly once in the remainder. Preserve the order of retained positions and return the lexicographically smallest possible resulting string.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 316 |
| Difficulty | Medium |
| Primary Pattern | Monotonic Stack |
| Supporting Patterns | Greedy lexicographic subsequence |
| Data Structures | Character stack, last indices, membership flags |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/remove-duplicate-letters/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `"bcabc"` | `"abc"` | Reuse later copies of b and c to start with a. |
| `"cbacdcbc"` | `"acdb"` | The d cannot be delayed when b arrives. |

### Constraints

- `1 ≤ s.length ≤ 10,000`. The string consists only of lowercase English letters.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

A smaller incoming letter improves the result if larger tentative trailing letters can be deferred to later occurrences without losing any required letter.

### 2.2 Pattern Recognition

A lexicographic subsequence with replaceable duplicates suggests a greedy stack. Last-occurrence information distinguishes replaceable characters from forced ones.

### 2.3 Optimal Strategy

Precompute each letter's last index and track which letters are already in the stack. Skip a duplicate of a retained letter. For a new letter, pop larger stack tops whose last occurrence is later, and then append the new letter.

### 2.4 Why This Approach?

Each safe pop improves the current prefix at the earliest affected location and preserves completion. The stack holds at most one of each letter.

## 3. Interview Explanation

I would build the answer left to right using a stack of tentatively chosen letters. First I record the last occurrence of each letter so I know whether I can choose it again later. When I encounter a letter already in the stack, I keep its earlier occurrence and skip the duplicate. Otherwise I compare it with the stack top. If the top is larger and occurs again later, I can remove it now, because placing the smaller letter earlier improves the answer and does not lose that top letter. I repeat while both conditions hold, then push the new letter. A letter with no later copy blocks popping because it has to stay. This uses linear time and constant workspace for the fixed alphabet.

## 4. Step-by-Step Algorithm

1. Record last positions and initialize an empty character stack and membership flags.
2. Skip a letter when its membership flag is set.
3. Otherwise pop while the top is larger and occurs later than the current index, clearing each popped membership flag.
4. Push the current letter and mark it present. Return the used stack prefix as a string.

## 5. Optimal Java Solution

```java
class Solution {
    public String removeDuplicateLetters(String s) {
        int[] last = new int[26];
        for (int i = 0; i < s.length(); i++) {
            last[s.charAt(i) - 'a'] = i;
        }

        char[] stack = new char[26];
        boolean[] present = new boolean[26];
        int size = 0;
        for (int i = 0; i < s.length(); i++) {
            char letter = s.charAt(i);
            int index = letter - 'a';
            if (present[index]) {
                continue;
            }
            while (size > 0 && stack[size - 1] > letter && last[stack[size - 1] - 'a'] > i) {
                present[stack[--size] - 'a'] = false;
            }
            stack[size++] = letter;
            present[index] = true;
        }
        return new String(stack, 0, size);
    }
}
```

### Code Explanation

The arrays are fixed to 26 entries. Last occurrence uses strict later-than because the current indexed letter and a popped top are different.

## 6. Detailed Dry Run

### 6.1 Input

`s="cbacdcbc"`.

### 6.2 Initial State

Last positions are a→2, b→6, c→7, d→4. Stack empty.

### 6.3 Execution Trace

| Index and letter | Action | Stack |
| --- | --- | --- |
| 0 c | Push | c |
| 1 b | Pop c, push b | b |
| 2 a | Pop b, push a | a |
| 3 c | Push | ac |
| 4 d | Push | acd |
| 5 c | Already present | acd |
| 6 b | d has no later copy, push b | acdb |
| 7 c | Already present | acdb |

### 6.4 Final State and Output

Return `"acdb"`.

## 7. Correctness Reasoning

For a not-yet-chosen letter set in a suffix, no feasible first choice can be beyond the earliest last occurrence of a required letter. The best first choice is the smallest letter seen by that boundary, using its earliest copy. The stack implements that rule as a delayed commitment: before the boundary any larger tentative suffix letters have later copies and are popped when that minimum arrives. A smaller retained letter cannot be displaced by a larger choice, and a letter already at its last copy prevents any later character moving ahead of it. Once a first letter is fixed by the boundary, the same reasoning applies to the remaining letters in the remaining suffix, skipping any already chosen letter. This gives the lexicographically least feasible sequence by induction. Clearing membership on pops and requiring a later copy enforce one copy of every original letter.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| All equal | `"aaa"` | `"a"` | Skip duplicates. |
| All distinct | `"cba"` | `"cba"` | No replacement copies. |
| Forced blocker | `"cbacdcbc"` | `"acdb"` | Cannot pop d at b. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Lexicographic minimization with preserved order benefits from a greedy stack when displaced symbols can be recovered.

### 9.2 Problem-Solving Mental Model

Trade a larger provisional final letter for a smaller one only when a valid completion remains possible.

### 9.3 Key Insight to Remember

Later occurrence is the feasibility certificate for removing a retained letter.

### 9.4 Common Mistakes and Pitfalls

Do not pop a letter whose last copy passed or forget to clear membership after a pop.

### 9.5 Interviewer Expectations

Explain the lexicographic exchange and prove all required letters still appear.

### 9.6 Pattern Transfer

Remove K Digits (402) also pops a larger provisional suffix, but uses a deletion budget rather than mandatory future occurrences.

### 9.7 Memory Hook

Pop larger letters only when they can return later.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(n).** Make two scans of the n characters. Each accepted occurrence is pushed once and can be popped at most once.

### 10.2 Space Complexity

**O(1) auxiliary.** Three data structures are bounded by the lowercase alphabet size 26. **O(d) output.** Return the d distinct letters in order.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(n) | Make two scans of the n characters. Each accepted occurrence is pushed once and can be popped at most once. |
| Auxiliary Space | O(1) | Three data structures are bounded by the lowercase alphabet size 26. |
| Output Space | O(d) | Return the d distinct letters in order. |

## 11. Quick Revision Notes

- Pattern is greedy stack with last-occurrence guards.
- Membership gives exactly one retained copy per letter.
- Time O(n). Auxiliary space O(1).
- Pop larger letters only when they can return later.

## 12. References

- [LeetCode 316 — Remove Duplicate Letters](https://leetcode.com/problems/remove-duplicate-letters/description/)
