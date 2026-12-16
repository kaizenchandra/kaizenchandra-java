# LeetCode 76 — Minimum Window Substring

## 1. Problem Statement

Given strings s and t, find the shortest contiguous substring of s that contains at least as many occurrences of each letter as t does. Uppercase and lowercase letters are distinct. Return the empty string when no window qualifies. The expected shortest result is unique, and neither input is modified.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 76 |
| Difficulty | Hard |
| Primary Pattern | Sliding Window |
| Supporting Patterns | Frequency deficits; two pointers |
| Data Structures | Primitive character balance array |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/minimum-window-substring/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `s = "ADOBECODEBANC", t = "ABC"` | `"BANC"` | It covers all three requirements in four positions. |
| `s = "a", t = "aa"` | `""` | The target requires two copies. |

### Constraints

- `1 <= m == s.length() <= 100,000`, `1 <= n == t.length() <= 100,000`.
- Both strings use uppercase and lowercase English letters. The follow-up requests `O(m+n)` time.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

A window's required deficit changes by one when one character enters or leaves. Once all deficits are filled, move the left edge until removing another required copy breaks coverage.

### 2.2 Pattern Recognition

The output is a minimum-length contiguous region under a coverage condition. Adding elements can only help coverage; removing them can only make it harder. That permits monotone window movement.

### 2.3 Optimal Strategy

Use one signed count per character, initialized to the required multiplicity. Maintain the total missing occurrences. Expand the right edge, and while missing is zero, record the window and move left.

### 2.4 Why This Approach?

Deficits replace repeated full character counts. The balance uses direct array indexing and the code allocates just one output substring at the end.

## 3. Interview Explanation

I'll keep a window and a table whose entries represent how many more copies of each character I still need. An entry can go below zero when I have extra copies. I also track the total missing copies, so I can tell whether the window covers the target without scanning the table. When I add a character that was still needed, I reduce missing. Once missing reaches zero, I record the window and repeatedly remove its leftmost character. I stop shrinking when a removal makes a count positive again. At that point I need another rightward expansion. Both pointers only move forward, so after counting the target I make linear total progress through the source.

## 4. Step-by-Step Algorithm

1. Fill `needed` from t and set missing to t's length, left to zero, and the best length to an impossible value.
2. For each right index, decrement that character's balance. If it was positive before the decrement, decrement missing.
3. While missing is zero, compute the window length and update the best start and length on improvement.
4. Remove the leftmost character and advance left. Increment its balance and increment missing only if its new balance is positive.
5. Return the saved substring, or empty when no valid window was recorded.

## 5. Optimal Java Solution

```java
class Solution {
    public String minWindow(String s, String t) {
        int[] needed = new int[128];
        for (int i = 0; i < t.length(); i++) {
            needed[t.charAt(i)]++;
        }

        int missing = t.length();
        int left = 0;
        int bestStart = 0;
        int bestLength = s.length() + 1;
        for (int right = 0; right < s.length(); right++) {
            char added = s.charAt(right);
            if (needed[added]-- > 0) {
                missing--;
            }

            while (missing == 0) {
                int length = right - left + 1;
                if (length < bestLength) {
                    bestLength = length;
                    bestStart = left;
                }
                char removed = s.charAt(left++);
                if (++needed[removed] > 0) {
                    missing++;
                }
            }
        }
        return bestLength > s.length() ? "" : s.substring(bestStart, bestStart + bestLength);
    }
}
```

### Code Explanation

`needed[c]` is the desired count minus the current window count. The expansion checks its old value and the removal checks its new value. With nonempty t, a zero-length window is never valid.

## 6. Detailed Dry Run

### 6.1 Input

`s = "ADOBECODEBANC"`, `t = "ABC"`.

### 6.2 Initial State

Left 0, each of A/B/C initially needs one, missing 3, best unset.

### 6.3 Execution Trace

| Right index or group | Added | Missing before shrinking | Left movement and best update |
| --- | --- | --- | --- |
| 0 | A | 2 | Left remains 0. |
| 1,2 | D,O | 2 after each | No shrink. |
| 3 | B | 1 | No shrink. |
| 4 | E | 1 | No shrink. |
| 5 | C | 0 | Record ADOBEC, length 6. Remove A at 0, left 1, missing 1. |
| 6,7,8,9 | O,D,E,B | 1 after each | No shrink. |
| 10 | A | 0 | Remove D,O,B,E at 1–4 without losing coverage. Removing C at 5 makes missing 1; left becomes 6. No shorter window was found. |
| 11 | N | 1 | No shrink. |
| 12 | C | 0 | Remove O,D,E from 6–8. Record EBANC (length 5), then BANC (length 4). Remove B at 9, left 10, missing 1. |

### 6.4 Final State and Output

Return `"BANC"` from indices 9 through 12, the shortest saved window.

## 7. Correctness Reasoning

The array always stores target counts minus current counts. By checking the old balance on expansion and the new balance on removal, missing tracks exactly the sum of positive deficits, so it is zero exactly for valid windows. When a window is valid, shrinking explores successively shorter windows at that right endpoint until the next removal would invalidate coverage. A discarded left endpoint already belonged to a valid window that was considered with an earlier or equal right endpoint. Using it with a later right endpoint cannot beat that earlier candidate. Thus both pointer movements preserve the ability to find the minimum.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Multiplicity | `"BAAACAB","AAB"` | `"BAA"` | Two As must be included. |
| Case mismatch | `"a","A"` | `""` | Case is significant. |
| Whole string needed | `"AB","BA"` | `"AB"` | Target order is irrelevant. |
| One position | `"a","a"` | `"a"` | Shortest possible coverage. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

The target is a multiset and the objective minimizes a contiguous covering interval.

### 9.2 Problem-Solving Mental Model

Track total shortage in occurrences, then see how crossing zero changes validity.

### 9.3 Key Insight to Remember

Only removing a required copy can turn a valid window invalid.

### 9.4 Common Mistakes and Pitfalls

Counting distinct target letters fails on duplicates. Shrinking without recording the valid window first can lose the optimum.

### 9.5 Interviewer Expectations

Explain the two balance comparisons and why left endpoints can be permanently discarded.

### 9.6 Pattern Transfer

LeetCode 3 — Longest Substring Without Repeating Characters also maintains a window invariant, but treats repeated characters as violations rather than deficits.

### 9.7 Memory Hook

Expand to cover, then shrink until coverage breaks.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**Θ(m + n) worst case.** Count the n characters of t. Both ends of the window move across at most m source characters, with constant work per pointer move. The final copy is bounded by m.

### 10.2 Space Complexity

**O(1) auxiliary.** The ASCII-letter range uses a fixed 128-slot array plus scalar state. **O(p) worst case output.** The selected output has p characters. A missing window returns the empty string.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | Θ(m + n) worst case | Count the n characters of t. Both ends of the window move across at most m source characters, with constant work per pointer move. The final copy is bounded by m. |
| Auxiliary Space | O(1) | The ASCII-letter range uses a fixed 128-slot array plus scalar state. |
| Output Space | O(p) worst case | The selected output has p characters. A missing window returns the empty string. |

## 11. Quick Revision Notes

- Pattern and state — character deficits and total missing multiplicity.
- Invariant — missing equals zero exactly when the current range covers t.
- Boundary — case and repeated letters are significant.
- Pitfall — record before removing from a valid window.
- Time Θ(m + n) worst case. Auxiliary space O(1).
- Expand to cover, then shrink until coverage breaks.

## 12. References

- [LeetCode 76 — Minimum Window Substring](https://leetcode.com/problems/minimum-window-substring/description/)
