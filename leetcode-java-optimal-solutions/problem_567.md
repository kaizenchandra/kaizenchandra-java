# LeetCode 567 — Permutation in String

## 1. Problem Statement

Return true if s2 contains a contiguous substring formed by rearranging all characters of s1, including duplicates. Return false otherwise. Both strings remain unchanged.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 567 |
| Difficulty | Medium |
| Primary Pattern | Sliding Window |
| Supporting Patterns | Frequency counting; fixed-size matching |
| Data Structures | Primitive frequency difference array |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/permutation-in-string/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `s1="ab", s2="eidbaooo"` | true | The substring ba has exactly the required characters. |
| `s1="ab", s2="eidboaoo"` | false | The required characters never form a matching length-two window. |

### Constraints

- Both strings have lengths from 1 through 10,000 and use lowercase English letters.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

A permutation match requires equal letter counts and exactly the pattern length. Maintain how many required occurrences the current window still lacks.

### 2.2 Pattern Recognition

A substring permutation combines a fixed length with multiset comparison. Slides change only two characters, so counts can be maintained incrementally.

### 2.3 Optimal Strategy

Store pattern count minus window count for every letter. Decrement upon adding a character and increment upon removal. Maintain total positive deficit and test it only when the window has full length.

### 2.4 Why This Approach?

The missing count gives a constant-time equality check without comparing the entire alphabet for each window.

## 3. Interview Explanation

A permutation of s1 must contain exactly the same character counts, so I’ll check windows whose length equals s1’s length. My table holds the required count minus the current window count. I also track how many required occurrences are still missing. When a character enters, it reduces that total only if its old table entry was positive. When a character leaves, it increases the total only if the new entry becomes positive. Once the window has the right length, zero missing occurrences means it matches exactly, since there’s no room for extra letters. I can update the window in constant time per position using a fixed 26-slot array.

## 4. Step-by-Step Algorithm

1. Return false if the pattern is longer than the text. Count its letters and set missing to its length.
2. For each right position, subtract the added letter's count and decrease missing when the old count was positive.
3. If the window grew beyond pattern length, add back the outgoing letter and increase missing if its new count is positive.
4. Return true on a full window with no deficits. Otherwise return false when the scan finishes.

## 5. Optimal Java Solution

```java
class Solution {
    public boolean checkInclusion(String s1, String s2) {
        int width = s1.length();
        if (width > s2.length()) {
            return false;
        }
        int[] need = new int[26];
        for (int i = 0; i < width; i++) {
            need[s1.charAt(i) - 'a']++;
        }

        int missing = width;
        for (int right = 0; right < s2.length(); right++) {
            int incoming = s2.charAt(right) - 'a';
            if (need[incoming]-- > 0) {
                missing--;
            }
            if (right >= width) {
                int outgoing = s2.charAt(right - width) - 'a';
                if (++need[outgoing] > 0) {
                    missing++;
                }
            }
            if (right >= width - 1 && missing == 0) {
                return true;
            }
        }
        return false;
    }
}
```

### Code Explanation

Negative entries represent surplus rather than a deficit. The post-decrement test for additions and pre-increment test for removals check on the appropriate sides of each update.

## 6. Detailed Dry Run

### 6.1 Input

`s1="aab", s2="acbaab"`.

### 6.2 Initial State

Need a=2 and b=1, all other counts zero, missing 3.

### 6.3 Execution Trace

| Right and incoming | Removed | Current window | Missing |
| --- | --- | --- | --- |
| 0,a | — | a | 2 |
| 1,c | — | ac | 2 |
| 2,b | — | acb | 1 |
| 3,a | a | cba | 1 |
| 4,a | c | baa | 0 |

### 6.4 Final State and Output

Return true at the first matching window baa.

## 7. Correctness Reasoning

The table starts as the exact pattern frequencies. Each arrival or departure adjusts the relevant deficit by one, so missing always equals the sum of positive deficits. On a full window, its total frequency equals the pattern length. If no letter is missing, there can therefore be no surplus either, and the window is a permutation. A permutation conversely gives zero deficit. Every full window appears once in order unless a correct match has already been found.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Pattern longer | `"abc","ab"` | false | No full window. |
| Duplicate match | `"aab","baaa"` | true | Multiplicity matters. |
| Surplus without coverage | `"ab","aaaa"` | false | Extra a never supplies b. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Exact length and identical multiplicities matter, while character order within the window does not.

### 9.2 Problem-Solving Mental Model

Track how much multiset coverage is missing, and derive how one arriving or departing character changes it.

### 9.3 Key Insight to Remember

For equal-sized multisets, no deficit implies exact equality.

### 9.4 Common Mistakes and Pitfalls

Checking set membership ignores duplicate requirements. Updating missing for surplus letters can incorrectly accept a window.

### 9.5 Interviewer Expectations

Explain both deficit transitions and why window size is part of the test.

### 9.6 Pattern Transfer

LeetCode 76 — Minimum Window Substring uses the same deficit bookkeeping but permits variable window lengths.

### 9.7 Memory Hook

Maintain exactly one pattern-length window and test whether anything is missing.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(m+n) worst case.** Count m pattern characters and inspect n text characters, each entering and leaving at most once.

### 10.2 Space Complexity

**O(1) auxiliary.** The lowercase alphabet needs 26 signed counts. **O(1) output.** Return whether a matching window exists.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(m+n) worst case | Count m pattern characters and inspect n text characters, each entering and leaving at most once. |
| Auxiliary Space | O(1) | The lowercase alphabet needs 26 signed counts. |
| Output Space | O(1) | Return whether a matching window exists. |

## 11. Quick Revision Notes

- Pattern — fixed-size frequency window.
- Invariant — missing is the sum of positive deficits.
- Boundary — pattern longer than text is impossible.
- Pitfall — overrepresented letters must not reduce missing.
- Time O(m+n) worst case. Auxiliary space O(1).
- Maintain exactly one pattern-length window and test whether anything is missing.

## 12. References

- [LeetCode 567 — Permutation in String](https://leetcode.com/problems/permutation-in-string/description/)
