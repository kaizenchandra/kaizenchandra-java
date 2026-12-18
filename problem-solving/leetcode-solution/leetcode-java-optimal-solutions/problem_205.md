# LeetCode 205 — Isomorphic Strings

## 1. Problem Statement

Decide whether replacing characters of `s` can produce `t` without changing positions. Each source character must always map to the same target character, and distinct source characters must map to distinct target characters. A character may map to itself.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 205 |
| Difficulty | Easy |
| Primary Pattern | Hashing and Frequency Counting |
| Supporting Patterns | Pattern matching, direct addressing |
| Data Structures | Two last-occurrence arrays |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/isomorphic-strings/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `s="egg", t="add"` | `true` | e maps to a and g maps to d. |
| `s="ab", t="aa"` | `false` | Two source letters would map to the same target. |

### Constraints

- `1 ≤ s.length ≤ 50,000` and `t.length == s.length`. Both strings contain valid ASCII characters.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

A bijective substitution preserves the pattern of which positions share a character. At paired positions, the two characters must have last appeared at the same index, or both must be new.

### 2.2 Pattern Recognition

A one-to-one per-character constraint is two-directional. Aligned first or most recent occurrence positions detect both mapping conflicts with direct addressing.

### 2.3 Optimal Strategy

Store encoded previous positions in two ASCII arrays. Compare them at each pair before assigning the same current position in both arrays.

### 2.4 Why This Approach?

A pair of integer arrays avoids hashing and boxing while handling all allowed ASCII characters.

## 3. Interview Explanation

I would compare the repetition patterns of the two strings. At each index, each character either has never appeared or was last seen at a specific earlier index. For a bijection, a source character and the target character aligned with it must have the same previous position. If one is new and the other is not, that already breaks one side of the mapping. If their previous positions differ, they belong to different repetition groups. I keep two direct-address arrays because all characters are ASCII. I store positions plus one so zero means unseen. At each pair I compare before updating both entries to the current encoded position. If every pair passes, the position patterns match. Time is O(n) and the two ASCII arrays use constant space.

## 4. Step-by-Step Algorithm

1. Allocate last-occurrence tables for both strings.
2. Scan the characters at matching positions.
3. If the stored values differ, return false. Otherwise update both to the current index plus one.
4. Return true at the end.

## 5. Optimal Java Solution

```java
class Solution {
    public boolean isIsomorphic(String s, String t) {
        int[] seenSource = new int[128];
        int[] seenTarget = new int[128];
        for (int i = 0; i < s.length(); i++) {
            char source = s.charAt(i);
            char target = t.charAt(i);
            if (seenSource[source] != seenTarget[target]) {
                return false;
            }
            seenSource[source] = i + 1;
            seenTarget[target] = i + 1;
        }
        return true;
    }
}
```

### Code Explanation

Writing i+1 separates an appearance at index zero from the default unknown marker. Arrays are independent because they represent separate alphabets for the source and target.

## 6. Detailed Dry Run

### 6.1 Input

`s="paper", t="title"`.

### 6.2 Initial State

Both tables are zero-filled.

### 6.3 Execution Trace

| Index | Pair | Previous encoded positions | Update |
| --- | --- | --- | --- |
| 0 | p, t | 0,0 | Both become 1 |
| 1 | a, i | 0,0 | Both become 2 |
| 2 | p, t | 1,1 | Both become 3 |
| 3 | e, l | 0,0 | Both become 4 |
| 4 | r, e | 0,0 | Both become 5 |

### 6.4 Final State and Output

Return true. The repeated p and t have identical position histories.

## 7. Correctness Reasoning

A bijection preserves all occurrence histories, so it necessarily passes the previous-position test. Conversely, assume the processed prefixes admit a bijection. If both characters are new, add their mapping safely. If they have the same previous position, they were paired there and therefore use the existing mapping. If they differ, one side changes an existing mapping or collides with it. Thus passing all tests constructs a consistent bijection by induction.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Many-to-one | `"ab","aa"` | `false` | Reverse mapping conflict. |
| One-to-many | `"aa","ab"` | `false` | Forward mapping conflict. |
| ASCII punctuation | `"!a!","?b?"` | `true` | Table covers punctuation. |
| Self-mapping | `"x","x"` | `true` | Mapping a symbol to itself is allowed. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

One-to-one replacement depends on equality classes of positions, not on the actual characters.

### 9.2 Problem-Solving Mental Model

Ask whether each aligned pair has the same history of repetitions in its own string.

### 9.3 Key Insight to Remember

Identical latest occurrence positions certify the two characters belong to the same evolving position group.

### 9.4 Common Mistakes and Pitfalls

Using one mapping direction misses collisions. Using raw zero-based positions conflates unseen with first position.

### 9.5 Interviewer Expectations

Explain why matching repetition histories enforces both uniqueness directions.

### 9.6 Pattern Transfer

Word Pattern (290) checks the same pairwise consistency between characters and whole words.

### 9.7 Memory Hook

Compare where both characters were last seen.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(n).** Scan the n paired character positions once, with constant-time array reads and writes.

### 10.2 Space Complexity

**O(1) auxiliary.** Two arrays of 128 entries cover the ASCII domain. **O(1) output.** Return a boolean.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(n) | Scan the n paired character positions once, with constant-time array reads and writes. |
| Auxiliary Space | O(1) | Two arrays of 128 entries cover the ASCII domain. |
| Output Space | O(1) | Return a boolean. |

## 11. Quick Revision Notes

- Pattern: compare aligned occurrence histories.
- Encode index as index+1 so zero means unseen.
- Both mapping directions follow from the paired history check.
- Bounds: O(n) time and O(1) space.
- Hook: previous positions must agree.
- Time O(n). Auxiliary space O(1).
- Compare where both characters were last seen.

## 12. References

- [LeetCode 205 — Isomorphic Strings](https://leetcode.com/problems/isomorphic-strings/description/)
