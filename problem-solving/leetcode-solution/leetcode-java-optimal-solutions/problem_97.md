# LeetCode 97 — Interleaving String

## 1. Problem Statement

Decide whether `s3` can be made by merging all characters from `s1` and `s2` while preserving each source's relative order. Runs taken from the same source may be grouped into substrings, so nonempty groups alternate between the sources. Either source may go first or be empty. The input strings are unchanged.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 97 |
| Difficulty | Medium |
| Primary Pattern | Dynamic Programming |
| Supporting Patterns | Prefix DP, rolling array |
| Data Structures | Boolean array |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/interleaving-string/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `s1="aabcc", s2="dbbca", s3="aadbbcbcac"` | `true` | For example, take groups `aa, dbbc, bc, a, c` alternating from the two sources. |
| `s1="aabcc", s2="dbbca", s3="aadbbbaccc"` | `false` | No source assignment preserves both orders. |

### Constraints

- `0 ≤ s1.length,s2.length ≤ 100` and `0 ≤ s3.length ≤ 200`.
- All characters are lowercase English letters. The space follow-up asks for a one-dimensional amount of extra storage.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

If prefixes of lengths i and j formed the first i+j target characters, the last character was either the ith letter from one source or the jth letter from the other. Future possibilities depend only on the two lengths.

### 2.2 Pattern Recognition

Two preserved orders imply a grid of consumed prefixes. The next character may match both sources, so a greedy choice can discard a valid prefix split.

### 2.3 Optimal Strategy

Let D(i,j) mean that prefixes of lengths i and j form the target prefix of length i+j. Its predecessors are D(i−1,j) and D(i,j−1), each usable if the corresponding source letter matches the target's final letter. Index the shorter source along the row and update from left to right.

### 2.4 Why This Approach?

The grid collapses all histories that reach the same pair of consumed lengths. A rolling row retains both needed predecessors with less memory than a full table.

## 3. Interview Explanation

The challenge is that both sources can have the same next character. I want to remember whether each pair of consumed prefix lengths is possible, so those ambiguous choices do not force me down one path. I first check that the total source length matches the target. Then for consumed lengths i and j I look at target position i plus j minus one. I can reach this state from the row above if the longer source supplies the last letter, or from the cell on the left if the shorter source supplies it. I initialize the empty longer-source row with ordinary prefix matching. Updating left to right lets one row represent both predecessors, because the cell above has yet to be overwritten. The bottom-right state tells me whether the entire target can be formed. This uses O((m+1)(n+1)) time and O(min(m,n)+1) space.

## 4. Step-by-Step Algorithm

1. Check that the two source lengths sum to the target length. Use the shorter source as the columns.
2. Set row zero, column zero to true. Fill the rest of the first row by matching the shorter source to the target prefix.
3. For each longer-source letter, update column zero using that source alone.
4. For each remaining column in increasing order, test the current column's old value and the previous column's new value with the appropriate source letter.
5. Return the final column value of the last row.

## 5. Optimal Java Solution

```java
class Solution {
    public boolean isInterleave(String s1, String s2, String s3) {
        if (s1.length() + s2.length() != s3.length()) {
            return false;
        }
        String rows = s1.length() >= s2.length() ? s1 : s2;
        String columns = s1.length() >= s2.length() ? s2 : s1;
        boolean[] possible = new boolean[columns.length() + 1];
        possible[0] = true;
        for (int j = 1; j <= columns.length(); j++) {
            possible[j] = possible[j - 1] && columns.charAt(j - 1) == s3.charAt(j - 1);
        }
        for (int i = 1; i <= rows.length(); i++) {
            char fromRow = rows.charAt(i - 1);
            possible[0] = possible[0] && fromRow == s3.charAt(i - 1);
            for (int j = 1; j <= columns.length(); j++) {
                char target = s3.charAt(i + j - 1);
                possible[j] = (possible[j] && fromRow == target)
                        || (possible[j - 1] && columns.charAt(j - 1) == target);
            }
        }
        return possible[columns.length()];
    }
}
```

### Code Explanation

At column j, `possible[j]` initially represents the previous row and `possible[j - 1]` represents the current row. Each branch checks one correct predecessor before overwriting the destination.

## 6. Detailed Dry Run

### 6.1 Input

`s1="ab", s2="ac", s3="aabc"`. The two source lengths tie, so s1 supplies rows and s2 supplies columns.

### 6.2 Initial State

The initial empty-prefix state is true. Filling row zero yields `[true,true,false]` because `"ac"` differs from the first two target letters.

```mermaid
flowchart TD
    A["D(i-1,j), old current column"] -->|"row-source letter matches"| C["D(i,j)"]
    B["D(i,j-1), new left column"] -->|"column-source letter matches"| C
```

### 6.3 Execution Trace

| Row i | Longer prefix | Column 0 | Column 1 | Column 2 |
| --- | --- | --- | --- | --- |
| 0 | Empty | true | true from shorter a | false because c differs from a |
| 1 | a | true | true from either a | false because c differs from b and the state above is false |
| 2 | ab | false | true from longer b | true from shorter c |

### 6.4 Final State and Output

The final state is true. One valid assignment takes `a` from s1, `a` from s2, `b` from s1, and `c` from s2.

## 7. Correctness Reasoning

The empty pair forms the empty target. For a nonempty pair, any valid interleaving ends with one source's final prefix letter. Removing it leaves the appropriate smaller feasible prefix pair and its letter matches the target. Conversely, either matching feasible predecessor can append that letter to realize the current state. Induction on i+j proves the recurrence. Left-to-right updates preserve exactly the two recurrence inputs, so the final state has the required meaning.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| All empty | `"", "", ""` | `true` | The empty base case is valid. |
| One source empty | `"", "ab", "ab"` | `true` | Prefix matching handles a single source. |
| Length mismatch | `"a", "b", "a"` | `false` | Every source character must be consumed. |
| Order impossible | `"ab", "c", "bac"` | `false` | Counts match but the source order fails. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Two independent ordered sequences and ambiguity about the next character indicate prefix-pair DP.

### 9.2 Problem-Solving Mental Model

Reason backward from the last target character. Decide which source could have supplied it and what state remains.

### 9.3 Key Insight to Remember

The target position is determined by the sum of source-prefix lengths, so it needs no extra DP dimension.

### 9.4 Common Mistakes and Pitfalls

Validate total length, initialize both zero-prefix boundaries, and update left to right. Trying only one source when both match can fail.

### 9.5 Interviewer Expectations

Derive both transitions and identify exactly which values the single row represents as you update it.

### 9.6 Pattern Transfer

Edit Distance (72) also uses two prefixes, with edit operations assigning costs to each transition.

### 9.7 Memory Hook

Two source prefixes determine one target prefix.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O((m + 1)(n + 1)).** For source lengths m and n, each prefix pair is considered once with two constant-time transitions. An incompatible combined length returns immediately.

### 10.2 Space Complexity

**O(min(m,n) + 1) auxiliary.** One row holds the shorter source's prefixes. **O(1) output.** The answer is a boolean.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O((m + 1)(n + 1)) | For source lengths m and n, each prefix pair is considered once with two constant-time transitions. An incompatible combined length returns immediately. |
| Auxiliary Space | O(min(m,n) + 1) | One row holds the shorter source's prefixes. |
| Output Space | O(1) | The answer is a boolean. |

## 11. Quick Revision Notes

- Pattern: rolling prefix-pair DP.
- State: can i+j target characters be formed from i and j source characters.
- Use old above and new left, so fill left to right.
- Bounds: O((m+1)(n+1)) time and O(min(m,n)+1) space.
- Hook: two source prefixes determine one target prefix.
- Time O((m + 1)(n + 1)). Auxiliary space O(min(m,n) + 1).
- Two source prefixes determine one target prefix.

## 12. References

- [LeetCode 97 — Interleaving String](https://leetcode.com/problems/interleaving-string/description/)
