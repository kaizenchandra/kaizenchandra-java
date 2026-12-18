# LeetCode 1209 — Remove All Adjacent Duplicates in String II

## 1. Problem Statement

Given a string s and an integer k, repeatedly delete any block of k consecutive equal characters. Characters on either side of a deletion become adjacent and can create further deletions. Return the string left when no deletion is possible. The problem guarantees one final result regardless of the order of valid deletions.

### Problem Information

| Attribute | Details |
| --- | --- |
| LeetCode Number | 1209 |
| Difficulty | Medium |
| Primary Pattern | Stack |
| Supporting Patterns | Run-length tracking |
| Data Structures | Primitive character and integer arrays |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/remove-all-adjacent-duplicates-in-string-ii/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| s = "abbbaaa", k = 3 | "a" | Delete bbb, then delete three of the four adjacent a characters. |
| s = "abcd", k = 2 | "abcd" | Every run already has length one. |

### Constraints

- 1 ≤ s.length ≤ 100,000 and 2 ≤ k ≤ 10,000.
- s contains only lowercase English letters. The length bound favors a single pass with suffix state.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

Once the processed prefix is reduced, the newest character can only introduce a removable run at the end. The previous run length stored at each stack position lets a deletion restore the old suffix state immediately.

### 2.2 Pattern Recognition

Removing adjacent entries can expose earlier characters and bring them into a new interaction. A stack keeps the unconsumed output and gives access to the last surviving character after each deletion.

### 2.3 Optimal Strategy

Push each input character into an array-backed stack. Record its terminal run length as one or one more than the former top's streak. If the run reaches k, drop its k entries by decreasing the stack size. Read the final substring directly from the surviving buffer.

### 2.4 Why This Approach?

An array position acts as both a character slot and its saved checkpoint. Popping a run requires a single size adjustment and no repeated rescan of the output prefix.

## 3. Interview Explanation

I would scan the string left to right and keep a stack representing the fully reduced prefix. When I add a character, any new removable run must end at that character, because the earlier prefix was already reduced. I store the run length alongside each stack slot, so I can compute the new length just by looking at the top. At exactly k, I reduce the stack size by k. The character now on top is from a prefix we had already reduced, and its saved run length is ready for the next input character. This handles chain reactions when later characters attach across a removed block. Each input character triggers a constant amount of work. The stack takes linear space, and I copy its remaining contents into the result.

## 4. Step-by-Step Algorithm

1. Allocate character and streak arrays of size s.length and set the logical stack size to zero.
2. For every input character, extend the top streak if the top matches, or use a streak of one.
3. Store the character and its streak at the current size, then increment the size.
4. When the new streak equals k, reduce the size by k.
5. Build a string using exactly the occupied prefix of the character array.

## 5. Optimal Java Solution

```java
class Solution {
    public String removeDuplicates(String s, int k) {
        char[] characters = new char[s.length()];
        int[] streaks = new int[s.length()];
        int size = 0;
        for (int index = 0; index < s.length(); index++) {
            char current = s.charAt(index);
            int streak = size > 0 && characters[size - 1] == current ? streaks[size - 1] + 1 : 1;
            characters[size] = current;
            streaks[size++] = streak;
            if (streak == k) {
                size -= k;
            }
        }
        return new String(characters, 0, size);
    }
}
```

### Code Explanation

The size, rather than cleared buffer slots, determines which entries are live. The streak saved at each position describes the consecutive equal characters ending there, so entries surviving a pop retain their meaning.

## 6. Detailed Dry Run

### 6.1 Input

s = "abbbaaa", k = 3.

### 6.2 Initial State

Both arrays have length seven and the logical stack size is zero.

### 6.3 Execution Trace

| Index | Character | New streak | Action | Live stack |
| --- | --- | --- | --- | --- |
| 0 | a | 1 | Push | a |
| 1 | b | 1 | Push | ab |
| 2 | b | 2 | Push | abb |
| 3 | b | 3 | Push, then drop bbb | a |
| 4 | a | 2 | Push | aa |
| 5 | a | 3 | Push, then drop aaa | Empty |
| 6 | a | 1 | Push | a |

### 6.4 Final State and Output

The occupied prefix contains one a. Its run is shorter than k, so the result is "a".

## 7. Correctness Reasoning

Before each push the stack represents a legal, fully reduced form of the processed prefix, with correct streaks at all occupied positions. The empty stack satisfies this. Adding one character can only create a removable suffix because every earlier run was shorter than k. If the new streak reaches k, deleting that suffix is a legal operation, leaving a prefix of the former stack, which is already reduced. If the streak is shorter, the extended stack is reduced. Streaks in surviving slots remain valid. Thus the final stack is reachable by legal operations and contains no removable run. The uniqueness guarantee identifies it as the required result.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Minimum string | s = "a", k = 2 | "a" | No deletion possible. |
| Exact run | s = "aaa", k = 3 | "" | The stack becomes empty. |
| Long run | s = "aaaaa", k = 3 | "aa" | Surplus characters remain. |
| Chain reaction | s = "deeedbbcccbdaa", k = 3 | "aa" | Successive deletions expose earlier runs. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Look for cascading deletion, adjacent equal symbols, and a rule that can be checked at the end of a reduced prefix.

### 9.2 Problem-Solving Mental Model

Ask where a new rule violation can appear if the prefix is already valid. Store just enough information at the current endpoint to check and undo it in constant time.

### 9.3 Key Insight to Remember

A deletion exposes a shorter prefix whose trailing run length is already stored.

### 9.4 Common Mistakes and Pitfalls

Remove exactly k characters at a time. Exclude popped positions when comparing the next character, and distinguish an empty stack from a stale array slot.

### 9.5 Interviewer Expectations

Explain why scanning can handle merging runs, and why indexing the logical stack avoids repeated string copies.

### 9.6 Pattern Transfer

The same reduced-prefix stack works for canceling adjacent pairs, while the per-position count extends the rule to larger runs.

### 9.7 Memory Hook

Push the streak and drop it at k.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**Θ(n).** Process each character once, drop a complete run by changing the stack length, then construct the retained text.

### 10.2 Space Complexity

**O(n) auxiliary.** Two input-sized primitive arrays track characters and run lengths. **O(r) output.** The returned string contains r surviving characters.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
| --- | --- | --- |
| Time Complexity | Θ(n) | Process each character once, drop a complete run by changing the stack length, then construct the retained text. |
| Auxiliary Space | O(n) | Two input-sized primitive arrays track characters and run lengths. |
| Output Space | O(r) | The returned string contains r surviving characters. |

## 11. Quick Revision Notes

- Pattern: stack of the reduced prefix with an ending streak in each slot.
- The latest character is the only possible new source of a k-run.
- Build the answer from occupied slots only.
- Θ(n) time, O(n) auxiliary space.
- Push the streak and drop it at k.

## 12. References

- [LeetCode 1209 — Remove All Adjacent Duplicates in String II](https://leetcode.com/problems/remove-all-adjacent-duplicates-in-string-ii/description/)
