# LeetCode 383 — Ransom Note

## 1. Problem Statement

Return whether every letter in `ransomNote` can be supplied by `magazine`. Magazine letters may be chosen in any order, and each position can supply a single letter. The two immutable strings remain unchanged.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 383 |
| Difficulty | Easy |
| Primary Pattern | Frequency Counting |
| Supporting Patterns | Direct addressing |
| Data Structures | Integer array |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/ransom-note/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `ransomNote="aa", magazine="aab"` | `true` | Use both occurrences of a. |
| `ransomNote="aa", magazine="ab"` | `false` | The second a is unavailable. |

### Constraints

- `1 ≤ ransomNote.length, magazine.length ≤ 100,000`.
- Both strings contain only lowercase English letters. A letter index lies in 0 through 25.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

Letters of the same value are interchangeable. Only the number available for each letter matters.

### 2.2 Pattern Recognition

“Each letter may be used once” describes a multiset constraint. The lowercase restriction makes a compact counter table preferable to a map.

### 2.3 Optimal Strategy

Reject if the note is longer. Count every magazine letter. For each note letter, use one unit of its counter and fail if the counter becomes negative.

### 2.4 Why This Approach?

The counter array supports direct lookup and stores only the 26 possible categories. Sorting or searching for individual magazine positions adds work when order is irrelevant.

## 3. Interview Explanation

I would treat each magazine letter as one unit of supply. The problem asks whether the demand for every distinct letter fits that supply, and the order of the magazine positions is irrelevant. Since all letters are lowercase English, I can use an array of 26 counters. I count the magazine first, then subtract one from the relevant counter for each letter of the note. At every point each counter is the number remaining after processing the note prefix. If a counter goes negative, that letter is required more times than it appears and I can stop. If the whole note fits, every decrement corresponds to a separate occurrence. I can also reject immediately when the note is longer than the magazine. The worst case takes linear time in both string lengths and uses constant auxiliary space.

## 4. Step-by-Step Algorithm

1. Compare the lengths and return false when the note is longer.
2. Initialize the 26 counters and count every magazine character using its offset from 'a'.
3. Decrement the matching counter for each note character. Return false on a negative result.
4. Return true when the note has been fully consumed.

## 5. Optimal Java Solution

```java
class Solution {
    public boolean canConstruct(String ransomNote, String magazine) {
        if (ransomNote.length() > magazine.length()) {
            return false;
        }
        int[] remaining = new int[26];
        for (int i = 0; i < magazine.length(); i++) {
            remaining[magazine.charAt(i) - 'a']++;
        }
        for (int i = 0; i < ransomNote.length(); i++) {
            if (--remaining[ransomNote.charAt(i) - 'a'] < 0) {
                return false;
            }
        }
        return true;
    }
}
```

### Code Explanation

Character subtraction computes the array index. Pre-decrement performs the consumption before the availability check, so using the last copy exactly leaves zero and succeeds.

## 6. Detailed Dry Run

### 6.1 Input

`ransomNote="aba", magazine="bbaa"`.

### 6.2 Initial State

The length check succeeds. All counters start at zero.

### 6.3 Execution Trace

| Phase | Letter | a remaining | b remaining |
| --- | --- | --- | --- |
| Count | b | 0 | 1 |
| Count | b | 0 | 2 |
| Count | a | 1 | 2 |
| Count | a | 2 | 2 |
| Consume | a | 1 | 2 |
| Consume | b | 1 | 1 |
| Consume | a | 0 | 1 |

### 6.4 Final State and Output

Return true. Two a positions and one b position suffice, leaving one b unused.

## 7. Correctness Reasoning

After counting, each counter equals its full supply. After processing any note prefix, decrementing the corresponding cell maintains its supply minus prefix demand. A negative counter establishes a permanent deficit for that letter. If no counter becomes negative, the full note demand fits every supply independently, so a selection of distinct positions exists.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Single copy | `"a", "a"` | `true` | Consuming the final unit is allowed. |
| Insufficient length | `"aa", "a"` | `false` | Length check ends early. |
| Equal lengths, different counts | `"aa", "ab"` | `false` | Length alone cannot certify feasibility. |
| Opposite order | `"ab", "ba"` | `true` | Supply has no ordering requirement. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Unordered reuse restrictions and a fixed alphabet suggest frequency accounting.

### 9.2 Problem-Solving Mental Model

Ask how to tell which letter runs out and whether positions within a letter category matter.

### 9.3 Key Insight to Remember

Each occurrence is a unit of supply, and one counter can account for all copies of a letter.

### 9.4 Common Mistakes and Pitfalls

Use counters rather than presence flags. A zero balance after consuming a character is valid.

### 9.5 Interviewer Expectations

Distinguish multiset containment from substring matching and justify the fixed space using the actual alphabet.

### 9.6 Pattern Transfer

Valid Anagram (242) also uses letter counts, with equality of the multisets as its condition.

### 9.7 Memory Hook

Count the supply, then spend one unit per note letter.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(r + m).** With r note letters and m magazine letters, the full run counts the magazine once and consumes the note once. A longer note fails immediately.

### 10.2 Space Complexity

**O(1) auxiliary.** An alphabet of 26 lowercase English letters takes 26 integer counters. **O(1) output.** The result is a boolean.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(r + m) | With r note letters and m magazine letters, the full run counts the magazine once and consumes the note once. A longer note fails immediately. |
| Auxiliary Space | O(1) | An alphabet of 26 lowercase English letters takes 26 integer counters. |
| Output Space | O(1) | The result is a boolean. |

## 11. Quick Revision Notes

- Pattern: frequency counting with 26 slots.
- Invariant: counter equals supply minus processed demand.
- Zero remaining is valid.
- Bounds: O(r + m) time and O(1) space.
- Hook: count supply, then spend it.
- Time O(r + m). Auxiliary space O(1).
- Count the supply, then spend one unit per note letter.

## 12. References

- [LeetCode 383 — Ransom Note](https://leetcode.com/problems/ransom-note/description/)
