# LeetCode 844 — Backspace String Compare

## 1. Problem Statement

Simulate typing the two input strings into separate empty editors. A lowercase letter adds itself to the end of the editor text, and '#' erases the most recent remaining letter if one exists. A backspace on empty text has no effect. Return whether the final texts are equal.

### Problem Information

| Attribute | Details |
| --- | --- |
| LeetCode Number | 844 |
| Difficulty | Easy |
| Primary Pattern | Two Pointers |
| Supporting Patterns | Backward simulation, pending deletion counts |
| Data Structures | Input strings and index counters |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/backspace-string-compare/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| s = "ab#c", t = "ad#c" | true | Both finish as "ac". |
| s = "a#c", t = "b" | false | The resulting texts differ. |

### Constraints

- 1 ≤ s.length,t.length ≤ 200. Characters are lowercase English letters or '#'.
- The follow-up asks for linear time and constant workspace.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

When scanning backward, a backspace is encountered before the earlier letter it erases. Accumulating pending backspaces lets us skip removed letters and compare only survivors.

### 2.2 Pattern Recognition

Each deletion acts on the nearest available letter to its left. Reverse traversal turns that interaction into a simple count instead of storing the complete edited text.

### 2.3 Optimal Strategy

For each string, move left from its current index until finding a letter with no pending backspaces or running out. Compare the two surviving characters, then continue one position earlier in each string. If either runs out, return whether both did so.

### 2.4 Why This Approach?

The reverse scan simulates the required cancellations without building or copying edited strings. Both pointers only move left.

## 3. Interview Explanation

I would compare surviving characters from right to left. Scanning in that direction, every backspace adds one pending deletion, because it applies to a letter earlier in the string. When I encounter a letter and the pending count is positive, I consume one deletion and skip the letter. If the count is zero, that letter survives. I do the same independently for the second string and compare the two surviving letters. If they match, I continue to the next earlier pair. When one side runs out of survivors, the strings are equal only if the other side also runs out. Pending backspaces left after the start are harmless because the editor was empty. Each pointer visits its string once with constant memory.

## 4. Step-by-Step Algorithm

1. Start both indices at their respective last characters.
2. Move each index left, increasing pending on '#', skipping a letter that satisfies a pending deletion, or stopping at a surviving letter.
3. If one scan exhausts, return whether both did.
4. If the surviving characters differ, return false.
5. Otherwise decrement both indices and repeat.

## 5. Optimal Java Solution

```java
class Solution {
    public boolean backspaceCompare(String s, String t) {
        int first = s.length() - 1;
        int second = t.length() - 1;
        while (first >= 0 || second >= 0) {
            first = survivor(s, first);
            second = survivor(t, second);
            if (first < 0 || second < 0) {
                return first == second;
            }
            if (s.charAt(first) != t.charAt(second)) {
                return false;
            }
            first--;
            second--;
        }
        return true;
    }

    private int survivor(String text, int index) {
        int pending = 0;
        while (index >= 0) {
            if (text.charAt(index) == '#') {
                pending++;
            } else if (pending > 0) {
                pending--;
            } else {
                return index;
            }
            index--;
        }
        return -1;
    }
}
```

### Code Explanation

The helper resets pending to zero after each previously matched survivor because no outstanding backspace was present at that survivor. It returns −1 when there is no earlier visible character.

## 6. Detailed Dry Run

### 6.1 Input

s = "a##b#cd", t = "#x#cd".

### 6.2 Initial State

The two indices start at 6 and 4.

### 6.3 Execution Trace

| Start indices | Surviving letter in s | Surviving letter in t | Decision |
| --- | --- | --- | --- |
| 6 and 4 | d at 6 | d at 4 | Match |
| 5 and 3 | c at 5 | c at 3 | Match |
| 4 and 2 | Erase b and a, excess backspace remains | Erase x, leading backspace remains | Both exhaust |

### 6.4 Final State and Output

Return true because both edited strings are "cd".

## 7. Correctness Reasoning

For the suffix being scanned backward, pending counts the deletion requests that have not yet found a preceding letter. A backspace creates such a request, and a preceding letter satisfies one if any remain. A letter found with no pending requests cannot be deleted by an operation to its left, so it is the rightmost remaining survivor of the unprocessed prefix. At a survivor all pending deletions have already been resolved. Repeating yields the survivors exactly in reverse order. Pair equality and joint exhaustion are equivalent to equality of the final texts.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Both empty after editing | "ab##" and "c#d#" | true | No survivors. |
| Excess backspaces | "a###" and "#" | true | Empty editor clamps deletions. |
| One survivor | "a#" and "b" | false | One scan exhausts first. |
| Different survivor | "a#c" and "b" | false | Compare final letters. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Look for undo operations directed at earlier characters and a constant-space requirement.

### 9.2 Problem-Solving Mental Model

Scan in the direction that encounters a deletion before its target and maintain the number of outstanding erasures.

### 9.3 Key Insight to Remember

A letter with zero pending deletions is the next observable character.

### 9.4 Common Mistakes and Pitfalls

Use separate pending counts for the two strings and check joint exhaustion before indexing.

### 9.5 Interviewer Expectations

Explain why scanning backward preserves cancellation behavior, including empty-text backspaces.

### 9.6 Pattern Transfer

Reverse skip counters can simulate other backward-directed deletions when removed elements are indistinguishable to the deletion operation.

### 9.7 Memory Hook

Backspace adds debt and a letter pays one.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(n+m) worst case.** Each character of the n- and m-character strings is visited at most once by its backward scan.

### 10.2 Space Complexity

**O(1) auxiliary.** Keep two indices and one pending count at a time. **O(1) output.** Return equality as a boolean.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
| --- | --- | --- |
| Time Complexity | O(n+m) worst case | Each character of the n- and m-character strings is visited at most once by its backward scan. |
| Auxiliary Space | O(1) | Keep two indices and one pending count at a time. |
| Output Space | O(1) | Return equality as a boolean. |

## 11. Quick Revision Notes

- Pattern: backward two-pointer scan.
- Compare only letters with no unmatched deletion requests.
- Survivors must match and exhaust together.
- O(n+m) worst case time, O(1) auxiliary space.
- Backspace adds debt and a letter pays one.

## 12. References

- [LeetCode 844 — Backspace String Compare](https://leetcode.com/problems/backspace-string-compare/description/)
