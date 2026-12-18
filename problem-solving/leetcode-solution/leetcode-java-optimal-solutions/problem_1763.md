# LeetCode 1763 — Longest Nice Substring

## 1. Problem Statement

A substring is nice when every letter present appears in both uppercase and lowercase somewhere in the substring. Return the longest nice substring, using the earliest starting index when lengths tie. Return an empty string if no nonempty nice substring exists.

### Problem Information

| Attribute | Details |
| --- | --- |
| LeetCode Number | 1763 |
| Difficulty | Easy |
| Primary Pattern | Sliding Window |
| Supporting Patterns | Fixed alphabet, distinct-letter enumeration |
| Data Structures | Primitive case counts |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/longest-nice-substring/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| "YazaAay" | "aAa" | This is the longest segment in which every present letter appears in both cases. |
| "BbCcD" | "BbCc" | Including the final D would require a lowercase d. |

### Constraints

- 1 ≤ s.length ≤ 100, and s consists of uppercase and lowercase English letters.
- At most 26 distinct letter identities can appear. A nice substring with d distinct letters must have length at least 2d.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

Adding characters can either break or repair niceness, but the number of distinct letters by identity only grows under expansion. Fix the number of distinct identities to obtain a window limit, then test how many have both cases.

### 2.2 Pattern Recognition

The longest contiguous segment suggests a sliding window, but the raw validity condition is nonmonotone. A fixed alphabet enables enumeration of a monotone surrogate, the number of distinct base letters.

### 2.3 Optimal Strategy

For every feasible distinct count d, maintain the longest window ending at each right endpoint with at most d identities. Keep counters for uppercase and lowercase separately and track how many letter identities are present and how many have both cases. A window qualifies when both totals equal d.

### 2.4 Why This Approach?

There are only 26 possible target sizes. For each target, a longest bounded window contains every shorter candidate ending at the same point, and cannot introduce a new identity if the shorter candidate already contains d.

## 3. Interview Explanation

I would use a sliding window, but I would not shrink just because the current text is not nice, since another character might provide a missing case. Instead I fix the number of distinct letters, ignoring case. For each possible count I maintain the longest window with at most that many letters. I track separate counts for uppercase and lowercase, together with a count of how many letter identities have both cases. A window is valid for that pass when the distinct count and the fully paired count both equal the target. This covers a shorter valid window too, because enlarging it up to the distinct limit cannot add a new letter identity. I compare lengths and then start positions. With twenty-six possible targets, the work is linear in the string length for the fixed alphabet.

## 4. Step-by-Step Algorithm

1. Initialize the best start and length to zero.
2. For each target count up to 26 and half the string length, reset the case counts and window state.
3. Add each next character, increasing present or paired identities when its count goes from zero to one.
4. While the present count exceeds target, remove left characters and update those totals when a case disappears.
5. When both totals equal target, update the best using length and earliest start. Return that substring.

## 5. Optimal Java Solution

```java
class Solution {
    public String longestNiceSubstring(String s) {
        int bestStart = 0;
        int bestLength = 0;
        int maxDistinct = Math.min(26, s.length() / 2);
        for (int target = 1; target <= maxDistinct; target++) {
            int[] counts = new int[52];
            int present = 0;
            int paired = 0;
            int left = 0;
            for (int right = 0; right < s.length(); right++) {
                int code = code(s.charAt(right));
                if (counts[code]++ == 0) {
                    if (counts[opposite(code)] > 0) {
                        paired++;
                    } else {
                        present++;
                    }
                }
                while (present > target) {
                    int removed = code(s.charAt(left++));
                    if (--counts[removed] == 0) {
                        if (counts[opposite(removed)] > 0) {
                            paired--;
                        } else {
                            present--;
                        }
                    }
                }
                int length = right - left + 1;
                if (present == target && paired == target
                        && (length > bestLength || (length == bestLength && left < bestStart))) {
                    bestLength = length;
                    bestStart = left;
                }
            }
        }
        return s.substring(bestStart, bestStart + bestLength);
    }

    private int code(char letter) {
        return letter >= 'a' ? 26 + letter - 'a' : letter - 'A';
    }

    private int opposite(int code) {
        return code < 26 ? code + 26 : code - 26;
    }
}
```

### Code Explanation

The codes 0 through 25 represent uppercase letters, and 26 through 51 their lowercase counterparts. The opposite helper toggles between the two halves. Only transitions across zero can change the identity counters.

## 6. Detailed Dry Run

### 6.1 Input

s = "YazaAay".

### 6.2 Initial State

bestLength = 0. With n=7, the target values are 1, 2, and 3.

### 6.3 Execution Trace

| Target | Right endpoints | Windows after contraction, in endpoint order | Best update |
| --- | --- | --- | --- |
| 1 | 0,1,2,3,4,5,6 | Y, a, z, a, aA, aAa, y | aA at 4, then aAa at 5 |
| 2 | 0,1,2,3,4,5,6 | Y, Ya, az, aza, azaA, azaAa, aAay | None has two paired identities |
| 3 | 0 through 6 | Whole scanned prefixes | At most two identities have both cases |

### 6.4 Final State and Output

Return "aAa", the substring at indices 3 through 5.

## 7. Correctness Reasoning

The counters exactly describe the current window because identity and paired status changes only when a case count crosses zero. For fixed d, left advances only while the window has more than d identities. Any start discarded earlier stays invalid under later expansions, so the scan finds the earliest start with at most d identities for each right endpoint. If any nice window with exactly d identities ends there, the maintained window contains it and cannot add a new identity. It retains both cases for each original identity and is therefore nice as well. Testing each d finds a longest nice window over all endpoints. Explicit start comparison enforces the tie rule.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Single letter | "c" | "" | A lone case cannot qualify. |
| Whole string | "Bb" | "Bb" | One paired identity. |
| Tie | "aAbBc" with an unpaired separator in "aAxbB" | "aA" for "aAxbB" | Equal-length valid regions choose the earlier start. |
| Mixed | "YazaAay" | "aAa" | Adding an unmatched name does not force immediate shrink unless the distinct bound fails. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Look for a bounded alphabet and a balancing condition that can improve after expansion.

### 9.2 Problem-Solving Mental Model

Fix the number of distinct identities to create a valid shrink rule. Separately count identities that satisfy the full case requirement.

### 9.3 Key Insight to Remember

The widest window with a fixed identity limit dominates shorter nice windows with the same number of identities at that right endpoint.

### 9.4 Common Mistakes and Pitfalls

Do not shrink solely because an identity lacks its other case. Update paired count only when a case appears or disappears.

### 9.5 Interviewer Expectations

Prove the maximal-window coverage argument and handle earliest-start ties across different target passes.

### 9.6 Pattern Transfer

Enumerating a bounded distinct-group count can make a useful window sweep possible when the full validity condition is not itself monotone.

### 9.7 Memory Hook

Fix the distinct count and require both cases for every identity.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(A·n).** For n characters and A=26 letter identities, run at most A windows, with each pointer moving at most n steps per window.

### 10.2 Space Complexity

**O(A) auxiliary.** The primitive counters hold two case-specific counts per letter. **O(r) output.** Return the selected substring of length r.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
| --- | --- | --- |
| Time Complexity | O(A·n) | For n characters and A=26 letter identities, run at most A windows, with each pointer moving at most n steps per window. |
| Auxiliary Space | O(A) | The primitive counters hold two case-specific counts per letter. |
| Output Space | O(r) | Return the selected substring of length r. |

## 11. Quick Revision Notes

- Pattern: one two-pointer pass per possible distinct-letter count.
- Track present identities and paired identities separately.
- On ties, preserve the earlier start.
- O(A·n) time, O(A) auxiliary space.
- Fix the distinct count and require both cases for every identity.

## 12. References

- [LeetCode 1763 — Longest Nice Substring](https://leetcode.com/problems/longest-nice-substring/description/)
