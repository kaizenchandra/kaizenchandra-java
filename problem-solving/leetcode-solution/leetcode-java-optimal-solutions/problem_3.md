# LeetCode 3 — Longest Substring Without Repeating Characters

## 1. Problem Statement

Given a string `s`, return the length of its longest contiguous substring whose characters are pairwise distinct. Equal-length choices give the same result. An empty input yields zero. The solution reads the Java string using its character indices.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 3 |
| Difficulty | Medium |
| Primary Pattern | Sliding Window |
| Supporting Patterns | Last-occurrence indexing |
| Data Structures | Primitive index array |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/longest-substring-without-repeating-characters/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `"pwwkew"` | `3` | The contiguous substring `"wke"` has length three. |
| `""` | `0` | The string contains no nonempty substring. |

### Constraints

- `0 <= s.length() <= 100,000`.
- Inputs contain English letters, digits, symbols, and spaces. A table indexed by Java `char` covers every code unit without requiring a narrower character class.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

Appending one character to a duplicate-free window can invalidate it only through an older copy of that character. Advancing directly past its last occurrence repairs the window in one step.

### 2.2 Pattern Recognition

“Substring” fixes contiguity. “Without repeating” is a local window property that is regained by dropping a prefix. Storing positions gives a jump instead of repeatedly testing individual left endpoints.

### 2.3 Optimal Strategy

Track the earliest valid start for each right endpoint. Store every character's previous index plus one, so defaults of zero mean “unseen” and a seen entry is already the position after the conflicting character.

### 2.4 Why This Approach?

The left boundary is monotone and never rescans a discarded character. Direct indexing gives predictable constant-time state updates across the fixed character domain.

## 3. Interview Explanation

I expand a window one character at a time and maintain a start such that the characters inside it are all distinct. When I encounter a repeat, the most recent previous occurrence is the one that matters. If it is inside the window, I jump the start just beyond it. If it is already outside, I keep the start where it is. In either case the window ending here is the longest valid one for this right endpoint. I update its length and record the current character's position for the next iteration. Zero-initialized slots store the position after the previous copy, so unseen characters need no separate check. It takes one pass and a fixed-size character-index table.

## 4. Step-by-Step Algorithm

1. Allocate a zero-filled last-position table and initialize the start and best length to zero.
2. Walk the right endpoint across the string and read the current character.
3. Take the larger of the current start and the saved position after the previous occurrence.
4. Save `right + 1` for this character and update the best with `right - start + 1`.
5. Return the largest length observed.

## 5. Optimal Java Solution

```java
class Solution {
    public int lengthOfLongestSubstring(String s) {
        int[] nextStartByChar = new int[Character.MAX_VALUE + 1];
        int start = 0;
        int longest = 0;

        for (int right = 0; right < s.length(); right++) {
            char current = s.charAt(right);
            start = Math.max(start, nextStartByChar[current]);
            nextStartByChar[current] = right + 1;
            longest = Math.max(longest, right - start + 1);
        }
        return longest;
    }
}
```

### Code Explanation

`nextStartByChar` contains offsets, rather than raw indices, so zero is a safe default. `Math.max` prevents a stale occurrence from moving `start` backward.

## 6. Detailed Dry Run

### 6.1 Input

`s = "abbae"`.

### 6.2 Initial State

`start = 0`, best length 0, every saved position zero.

### 6.3 Execution Trace

| Right | Character | Saved offset | New start | Window | Best |
| --- | --- | --- | --- | --- | --- |
| 0 | a | 0 | 0 | a | 1 |
| 1 | b | 0 | 0 | ab | 2 |
| 2 | b | 2 | 2 | b | 2 |
| 3 | a | 1 | 2 | ba | 2 |
| 4 | e | 0 | 2 | bae | 3 |

### 6.4 Final State and Output

The final maximum is 3. `"bae"` is the longest duplicate-free window in the trace.

## 7. Correctness Reasoning

Inductively the previous start is the earliest valid start for the previous endpoint, so any smaller start remains invalid after appending a character. A previous copy of the appended character at or after the old start forces the new start beyond that index. Taking the maximum of both lower bounds gives a valid window because all other characters were distinct already. This is the longest valid window ending at the current index, so maximizing over the scan gives the global answer.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Empty | `""` | `0` | No window is processed. |
| All repeated | `"bbbb"` | `1` | Every new copy jumps the start. |
| Stale index | `"abba"` | `2` | The old a must leave the start unchanged. |
| Spaces and symbols | `" ! "` | `2` | Spaces are actual characters. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

An extremal contiguous range paired with a repairable uniqueness condition suggests a sliding window.

### 9.2 Problem-Solving Mental Model

When validity fails, identify the latest conflict and the smallest left-boundary change that removes it.

### 9.3 Key Insight to Remember

The previous start and the current character's last occurrence impose two independent lower bounds.

### 9.4 Common Mistakes and Pitfalls

Setting the start unconditionally from the last occurrence makes `"abba"` produce an impossible length three. Updating the last index before querying also breaks the window.

### 9.5 Interviewer Expectations

Show why the window is maximal for each right endpoint and distinguish a substring from a subsequence.

### 9.6 Pattern Transfer

LeetCode 76 — Minimum Window Substring uses another incrementally maintained character window, but counts frequencies and shrinks when coverage is complete.

### 9.7 Memory Hook

Jump past the repeat, keeping the start moving forward.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(n + A) worst case.** Scan n UTF-16 code units once and initialize A = 65,536 table slots. A is fixed for Java char, yielding O(n) in string length.

### 10.2 Space Complexity

**O(A) auxiliary.** One index per possible char, a fixed-size allocation independent of the input length. **O(1) output.** The result is a length.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(n + A) worst case | Scan n UTF-16 code units once and initialize A = 65,536 table slots. A is fixed for Java char, yielding O(n) in string length. |
| Auxiliary Space | O(A) | One index per possible char, a fixed-size allocation independent of the input length. |
| Output Space | O(1) | The result is a length. |

## 11. Quick Revision Notes

- Pattern and state — sliding window with last positions plus one.
- Invariant — the current window is the longest unique suffix of the processed prefix.
- Boundary — a repeat may lie outside the window.
- Pitfall — a stale position must never decrease the left boundary.
- Time O(n + A) worst case. Auxiliary space O(A).
- Jump past the repeat, keeping the start moving forward.

## 12. References

- [LeetCode 3 — Longest Substring Without Repeating Characters](https://leetcode.com/problems/longest-substring-without-repeating-characters/description/)
