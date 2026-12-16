# LeetCode 796 — Rotate String

## 1. Problem Statement

Return whether repeated left shifts can turn s into goal. One shift moves the first character of s to its end. Zero shifts are allowed, and neither input is changed.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 796 |
| Difficulty | Easy |
| Primary Pattern | KMP Algorithm |
| Supporting Patterns | Circular matching; prefix function |
| Data Structures | Pattern failure array and scalar cursors |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/rotate-string/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `s="abcde", goal="cdeab"` | true | Move a and then b to the end. |
| `s="abcde", goal="abced"` | false | Relative circular order differs. |

### Constraints

- Each input length is between 1 and 100. Both strings use lowercase English letters.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

A length-n left rotation is the n-character substring starting at a position in two consecutive copies of s. Only 2n−1 source positions are needed for the n different starts.

### 2.2 Pattern Recognition

Rotation is circular substring search. KMP finds a match in linear worst-case time even when repeated patterns cause many partial matches.

### 2.3 Optimal Strategy

Reject unequal lengths. Build goal's prefix-function array, then run KMP over the virtual doubled text by reading s at the current position modulo n.

### 2.4 Why This Approach?

The failure array carries reusable matched prefixes across window starts, while modular characters avoid allocating a concatenated string.

## 3. Interview Explanation

A rotation preserves string length, so I’ll reject differing lengths first. For equal lengths, each rotation starts somewhere in s and continues wrapping around. That means I can search for goal in two copies of s, stopping after enough characters to cover the last distinct start. I’ll avoid constructing those copies by reading each virtual position modulo the original length. For the actual search I’ll build a KMP table for goal. When a comparison fails, the table tells me which shorter matching prefix can still be reused, so the text cursor never goes backward. A full match proves a valid rotation. Building the table and scanning the virtual text each take linear time.

## 4. Step-by-Step Algorithm

1. Reject unequal lengths and build goal's longest proper prefix-suffix lengths.
2. For each virtual text position before 2n−1, read the source character modulo n.
3. On mismatch, follow the pattern's failure links until continuing is possible or no prefix remains.
4. Increase the matched length after a matching character and return true when the entire pattern matches.
5. Return false if the virtual scan finishes.

## 5. Optimal Java Solution

```java
class Solution {
    public boolean rotateString(String s, String goal) {
        int n = s.length();
        if (n != goal.length()) {
            return false;
        }

        int[] prefix = new int[n];
        for (int i = 1, matched = 0; i < n; i++) {
            char current = goal.charAt(i);
            while (matched > 0 && current != goal.charAt(matched)) {
                matched = prefix[matched - 1];
            }
            if (current == goal.charAt(matched)) {
                matched++;
            }
            prefix[i] = matched;
        }

        int matched = 0;
        for (int i = 0; i < 2 * n - 1; i++) {
            char current = s.charAt(i % n);
            while (matched > 0 && current != goal.charAt(matched)) {
                matched = prefix[matched - 1];
            }
            if (current == goal.charAt(matched) && ++matched == n) {
                return true;
            }
        }
        return false;
    }
}
```

### Code Explanation

Failure entries index pattern prefixes, not source positions. Returning immediately at a full match keeps subsequent goal indexing within bounds.

## 6. Detailed Dry Run

### 6.1 Input

`s="aabaab", goal="abaaba"`.

### 6.2 Initial State

Goal's prefix table is [0,0,1,1,2,3]; matched length is zero.

### 6.3 Execution Trace

| Virtual position | Character | Matched after | Event |
| --- | --- | --- | --- |
| 0 | a | 1 | Match initial a. |
| 1 | a | 1 | Mismatch on b, fall back and match a. |
| 2 | b | 2 | Continue. |
| 3 | a | 3 | Continue. |
| 4 | a | 4 | Continue. |
| 5 | b | 5 | Continue. |
| 6 | a | 6 | Wrap to original position zero and finish. |

### 6.4 Final State and Output

Return true. The match starts at offset 1.

## 7. Correctness Reasoning

Every rotation corresponds to a substring of length n with start in [0,n−1] in the virtual doubled text, and each such substring is a rotation. The scan covers exactly these possible starts. KMP maintains the longest goal prefix matching the text suffix seen so far. When extending that prefix fails, shorter candidates must be its borders, which the failure links enumerate from longest to shortest. Matching therefore continues from exactly the best feasible prefix and finds a full occurrence if one exists.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Different lengths | `"a","aa"` | false | A shift cannot change length. |
| No shifts needed | `"abc","abc"` | true | Offset zero. |
| Repeated letters | `"aabaab","abaaba"` | true | Overlapping prefix survives mismatch. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

A cyclic shift preserves the entire circular sequence and merely changes where reading starts.

### 9.2 Problem-Solving Mental Model

Express the rotation as one substring query and avoid explicitly constructing all candidate rotations.

### 9.3 Key Insight to Remember

Any rotation is a window starting in the first copy of the original string.

### 9.4 Common Mistakes and Pitfalls

Scanning only the original string misses wraps. Resetting matched to zero on every mismatch loses overlapping prefixes.

### 9.5 Interviewer Expectations

Prove the rotation-to-window equivalence and explain why the doubled scan can omit its last position.

### 9.6 Pattern Transfer

LeetCode 28 — Find the Index of the First Occurrence in a String uses KMP on ordinary linear text.

### 9.7 Memory Hook

Search the virtual double for one full-length goal match.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(n) worst case.** Build a length-n pattern table and scan at most 2n−1 virtual characters. Each failure step decreases the matched prefix length.

### 10.2 Space Complexity

**O(n) auxiliary.** Keep one failure entry for each pattern character without creating the doubled text. **O(1) output.** Return a boolean.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(n) worst case | Build a length-n pattern table and scan at most 2n−1 virtual characters. Each failure step decreases the matched prefix length. |
| Auxiliary Space | O(n) | Keep one failure entry for each pattern character without creating the doubled text. |
| Output Space | O(1) | Return a boolean. |

## 11. Quick Revision Notes

- Pattern — KMP on a cyclic virtual text.
- Invariant — matched is the longest pattern prefix ending at the current text position.
- Boundary — equal originals qualify without shifts.
- Pitfall — build failure links from goal.
- Time O(n) worst case. Auxiliary space O(n).
- Search the virtual double for one full-length goal match.

## 12. References

- [LeetCode 796 — Rotate String](https://leetcode.com/problems/rotate-string/description/)
