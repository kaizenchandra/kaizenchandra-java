# LeetCode 72 — Edit Distance

## 1. Problem Statement

Return the fewest single-character insertions, deletions, and replacements needed to transform word1 into word2. Each operation costs one. Keep character order except for those edits. Inputs are preserved.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 72 |
| Difficulty | Medium |
| Primary Pattern | Dynamic Programming |
| Supporting Patterns | Prefix states; rolling row |
| Data Structures | One primitive DP row |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/edit-distance/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `"horse","ros"` | 3 | Replace h with r, remove the second r, and remove e. |
| `"","abc"` | 3 | Insert all three characters. |

### Constraints

- Both input lengths are between 0 and 500. The strings are lowercase English.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

At the right edge of two prefixes, an edit either brings in the target character, discards the source character, or aligns them with a replacement or free match.

### 2.2 Pattern Recognition

Two input sequences, ordered edits, and minimum cost suggest a two-prefix DP. Only the previous row and current left neighbor are needed.

### 2.3 Optimal Strategy

Define D(i,j) for converting the first i characters of the longer word to the first j of the shorter. Empty-prefix costs are their lengths. Take the minimum of one plus the deletion predecessor, one plus the insertion predecessor, and the diagonal plus the cost of matching or replacing the last pair.

### 2.4 Why This Approach?

Edit distance is symmetric, so orienting the shorter word as the column dimension minimizes the rolling row size without changing the answer.

## 3. Interview Explanation

I’ll define the minimum cost for each pair of prefixes. Converting an empty prefix to a nonempty one takes one insertion per target character, and going the other way takes one deletion per source character. For two nonempty prefixes, I can delete the current source character, insert the current target character, or align them by matching or replacing. Those choices refer to the cell above, to the left, and on the diagonal. I’ll scan the table row by row, but I only need one array if I save the old diagonal before overwriting it. Since insertions and deletions are inverse and replacements are symmetric, I can use the shorter word for the array dimension. The running time is quadratic in the two lengths.

## 4. Step-by-Step Algorithm

1. Place the shorter string in the column role. Return the other length if it is empty.
2. Initialize dp[j] to j for an empty source prefix.
3. For each source character, set dp[0] to its prefix length while saving the prior value as the diagonal.
4. For each target character, save dp[j] from the previous row and evaluate insertion, deletion, and match or replacement.
5. Store the minimum and advance the saved diagonal. Return the final column after all rows.

## 5. Optimal Java Solution

```java
class Solution {
    public int minDistance(String word1, String word2) {
        if (word1.length() < word2.length()) {
            String swap = word1;
            word1 = word2;
            word2 = swap;
        }
        int n = word2.length();
        if (n == 0) {
            return word1.length();
        }

        int[] dp = new int[n + 1];
        for (int j = 0; j <= n; j++) {
            dp[j] = j;
        }

        for (int i = 1; i <= word1.length(); i++) {
            int diagonal = dp[0];
            dp[0] = i;
            char source = word1.charAt(i - 1);
            for (int j = 1; j <= n; j++) {
                int above = dp[j];
                int replacement = diagonal + (source == word2.charAt(j - 1) ? 0 : 1);
                dp[j] = Math.min(replacement, 1 + Math.min(above, dp[j - 1]));
                diagonal = above;
            }
        }
        return dp[n];
    }
}
```

### Code Explanation

The old same-column value is a deletion predecessor. The already updated left column is an insertion predecessor. The saved diagonal provides the match or replacement predecessor.

## 6. Detailed Dry Run

### 6.1 Input

`word1="horse", word2="ros"`.

### 6.2 Initial State

Target columns are empty, r, ro, ros. Empty source row is `[0,1,2,3]`.

### 6.3 Execution Trace

| Source prefix | Current DP row |
| --- | --- |
| h | [1,1,2,3] |
| ho | [2,2,1,2] |
| hor | [3,2,2,2] |
| hors | [4,3,3,2] |
| horse | [5,4,4,3] |

### 6.4 Final State and Output

Return 3, the last entry.

## 7. Correctness Reasoning

An edit sequence can be represented as an alignment where a source-only position is deletion, a target-only position insertion, and an aligned pair is either unchanged or replaced. An optimal alignment ends in exactly one of those three cases. Removing its final column leaves the corresponding smaller prefix state, and adding a final alignment column to an optimal smaller state attains each candidate cost. The empty boundaries have exact costs, so the recurrence yields optimal costs by induction. The rolling update preserves the three required predecessor values at the moment they are read.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Both empty | `"",""` | 0 | Empty prefixes need no work. |
| Identical | `"abc","abc"` | 0 | All diagonal matches are free. |
| One replacement | `"a","b"` | 1 | Substitution beats deleting and inserting. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Edits preserve the order of aligned characters, so each transition consumes one or both trailing positions.

### 9.2 Problem-Solving Mental Model

View every edit as an alignment column and classify which prefix positions it consumes.

### 9.3 Key Insight to Remember

The final alignment column has three possible shapes.

### 9.4 Common Mistakes and Pitfalls

Using the just-overwritten value for deletion confuses current and previous rows. Forgetting to reset column zero breaks the deletion baseline.

### 9.5 Interviewer Expectations

State the recurrence and how the previous diagonal survives row compression.

### 9.6 Pattern Transfer

LeetCode 10 — Regular Expression Matching also compresses a prefix DP using saved previous-row states.

### 9.7 Memory Hook

Compare delete, insert, and align.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(mn+m+n) worst case.** For lengths m,n, compute each pair of prefixes once, including initialization. The empty shorter string returns immediately.

### 10.2 Space Complexity

**O(min(m,n)) auxiliary.** The row spans the shorter word and one saved diagonal supplies the replaced previous state. **O(1) output.** Return the minimum edit count.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(mn+m+n) worst case | For lengths m,n, compute each pair of prefixes once, including initialization. The empty shorter string returns immediately. |
| Auxiliary Space | O(min(m,n)) | The row spans the shorter word and one saved diagonal supplies the replaced previous state. |
| Output Space | O(1) | Return the minimum edit count. |

## 11. Quick Revision Notes

- Pattern and state — rolling two-prefix edit costs.
- Invariant — left is current row, above and diagonal are saved old values.
- Boundary — an empty counterpart costs the other prefix length.
- Pitfall — save the old value before overwriting.
- Time O(mn+m+n) worst case. Auxiliary space O(min(m,n)).
- Compare delete, insert, and align.

## 12. References

- [LeetCode 72 — Edit Distance](https://leetcode.com/problems/edit-distance/description/)
