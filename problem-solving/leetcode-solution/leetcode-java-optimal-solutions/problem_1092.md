# LeetCode 1092 — Shortest Common Supersequence

## 1. Problem Statement

Return any shortest string containing both input strings as subsequences. Characters of each input must appear in their original relative order, but matching input characters may share an output position.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 1092 |
| Difficulty | Hard |
| Primary Pattern | Dynamic Programming |
| Supporting Patterns | Hirschberg split, longest common subsequence |
| Data Structures | Two rolling length arrays and builder |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/shortest-common-supersequence/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `str1="abac", str2="cab"` | `"cabac"` | Both inputs occur as subsequences of a length-five string. |
| `str1="abc", str2="abc"` | `"abc"` | One copy already contains both. |

### Constraints

- Both lengths lie from 1 through 1000. The input strings use lowercase English letters.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

Each common subsequence character can be emitted once for both strings. Maximizing these shared positions via an LCS minimizes the supersequence length.

### 2.2 Pattern Recognition

Two-order-preserving merge with a minimum-length objective suggests LCS alignment. Reconstructing with a midpoint split reduces memory compared with keeping all DP cells.

### 2.3 Optimal Strategy

Split the longer string's current range in half. Compute forward LCS lengths for the left half against all second-string prefixes, and backward lengths for the right half against all suffixes. Split the second string where their sum is maximized, then append the two optimal supersequences in order.

### 2.4 Why This Approach?

The midpoint picks a crossing of an optimal alignment. Reusing two length rows after recording each split keeps reconstruction workspace linear in the shorter string.

## 3. Interview Explanation

I would link this to a longest common subsequence. Every character that both inputs share at one output position saves one character, so the shortest result shares as many positions as possible. To reconstruct without a full DP table, I split the longer input range at its midpoint. I calculate LCS lengths for the left half against every prefix of the other range, and for the right half against every suffix. Adding corresponding lengths tells me where an optimal alignment can split. I recurse on those two pairs of ranges and append their results left first. With one empty range I append the other directly. With one character I share it if it occurs in the other range. The DP work is quadratic in the two lengths, but the rolling rows only use the shorter length.

## 4. Step-by-Step Algorithm

1. Choose a longer first string and allocate two rows for the shorter string's length.
2. For a recursive pair of ranges, append the other when one is empty. For a singleton first range, append its character separately only if the second range lacks it.
3. For a larger first range, compute prefix LCS lengths for its left half and suffix LCS lengths for its right half.
4. Choose the earliest column maximizing their sum and save that split locally.
5. Recursively append the left and right aligned segments, reusing the two rows.

## 5. Optimal Java Solution

```java
import java.util.Arrays;

class Solution {
    public String shortestCommonSupersequence(String str1, String str2) {
        String a = str1.length() >= str2.length() ? str1 : str2;
        String b = str1.length() >= str2.length() ? str2 : str1;
        int[] prefix = new int[b.length() + 1];
        int[] suffix = new int[b.length() + 1];
        StringBuilder result = new StringBuilder(a.length() + b.length());
        append(a, 0, a.length(), b, 0, b.length(), prefix, suffix, result);
        return result.toString();
    }

    private void append(String a, int lo, int hi, String b, int start, int end,
                        int[] prefix, int[] suffix, StringBuilder result) {
        if (start == end) {
            result.append(a, lo, hi);
            return;
        }
        if (lo == hi) {
            result.append(b, start, end);
            return;
        }
        if (hi - lo == 1) {
            char value = a.charAt(lo);
            int index = start;
            while (index < end && b.charAt(index) != value) {
                index++;
            }
            if (index == end) {
                result.append(value);
            }
            result.append(b, start, end);
            return;
        }

        int middle = lo + (hi - lo) / 2;
        int crossing = split(a, lo, middle, hi, b, start, end, prefix, suffix);
        append(a, lo, middle, b, start, crossing, prefix, suffix, result);
        append(a, middle, hi, b, crossing, end, prefix, suffix, result);
    }

    private int split(String a, int lo, int middle, int hi, String b, int start, int end,
                      int[] prefix, int[] suffix) {
        int width = end - start;
        Arrays.fill(prefix, 0, width + 1, 0);
        Arrays.fill(suffix, 0, width + 1, 0);
        for (int i = lo; i < middle; i++) {
            int diagonal = 0;
            for (int j = 1; j <= width; j++) {
                int old = prefix[j];
                prefix[j] = a.charAt(i) == b.charAt(start + j - 1)
                        ? diagonal + 1 : Math.max(old, prefix[j - 1]);
                diagonal = old;
            }
        }
        for (int i = hi - 1; i >= middle; i--) {
            int diagonal = 0;
            for (int j = width - 1; j >= 0; j--) {
                int old = suffix[j];
                suffix[j] = a.charAt(i) == b.charAt(start + j)
                        ? diagonal + 1 : Math.max(old, suffix[j + 1]);
                diagonal = old;
            }
        }

        int best = -1;
        int crossing = start;
        for (int j = 0; j <= width; j++) {
            int score = prefix[j] + suffix[j];
            if (score > best) {
                best = score;
                crossing = start + j;
            }
        }
        return crossing;
    }
}
```

### Code Explanation

The backward row scans both ranges in reverse and carries the old diagonal before overwriting. `split` returns an absolute second-string index. Only that scalar survives into recursion, so shared arrays can be initialized again at each call.

## 6. Detailed Dry Run

### 6.1 Input

`a="abac", b="cab"`.

### 6.2 Initial State

The first split is after "ab" in a. The other string has four possible split offsets.

```mermaid
flowchart TD
    A["Align abac with cab"] --> B["Split a at ab / ac"]
    B --> C["Choose b split cab / empty"]
    C --> D["Left optimum cab"]
    C --> E["Right optimum ac"]
    D --> F["cabac"]
    E --> F
```

### 6.3 Execution Trace

| Ranges | Prefix/suffix scores | Selected split | Contribution |
| --- | --- | --- | --- |
| abac vs cab | Prefix [0,0,1,2], suffix [1,1,0,0] | b offset 3 | Recurse on ab vs cab and ac vs empty |
| ab vs cab | Prefix [0,0,1,1], suffix [1,1,1,0] | b offset 2 | Recurse on a vs ca and b vs b |
| a vs ca, b vs b | Both singleton characters present | Base cases | Append ca then b |
| ac vs empty | None | Empty-range base | Append ac |

### 6.4 Final State and Output

Return `"cabac"`. The LCS length is 2, so the answer has length 4+3−2=5.

## 7. Correctness Reasoning

Every simultaneous embedding of both inputs shares output positions only in a common subsequence. Thus at least m+n−LCS characters are required. Conversely, align any LCS and interleave unmatched runs between its shared positions to reach that length. A common subsequence crossing the midpoint of the first range splits the second range at some offset; for that offset the sum of the two LCS values is the best alignment that crosses there. Maximizing the sum selects a globally optimal crossing. The base cases attain their exact shortest lengths, and recursively concatenating the two optimal sides attains the global lower bound.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Identical | `"abc","abc"` | `"abc"` | All characters shared. |
| Disjoint alphabet | `"ab","cd"` | One shortest result `"abcd"` | No sharing is possible. |
| Singleton contained | `"a","ba"` | `"ba"` | The shorter character can be shared. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Shortest order-preserving merge equals total length minus the maximum number of aligned equal positions.

### 9.2 Problem-Solving Mental Model

Choose an alignment crossing using prefix and suffix LCS lengths, then reconstruct independent halves.

### 9.3 Key Insight to Remember

The split must maximize the sum of both alignment halves, not just the left score.

### 9.4 Common Mistakes and Pitfalls

Check indices in the backward DP, preserve both sequence orders, and save the split before reusing scratch rows.

### 9.5 Interviewer Expectations

Prove the supersequence length bound and explain how reconstruction works without a parent table.

### 9.6 Pattern Transfer

Longest Common Subsequence (1143) computes the overlap quantity used by this reconstruction.

### 9.7 Memory Hook

Find the best shared alignment split, then append shortest halves.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(mn+m+n).** For lengths m and n, computing the split rows at one node costs its subrectangle area. First-string ranges halve and the second-string ranges partition, so areas sum geometrically. Empty-range emission and output construction are linear in the input lengths.

### 10.2 Space Complexity

**O(m+n) including builder, O(min(m,n)+log(max(m,n))) algorithmic workspace auxiliary.** The shared DP buffers use the shorter length plus one, recursion halves the longer string, and the builder can hold up to m+n characters before the returned String is created. **O(m+n) output.** Return one supersequence of length m+n minus the LCS length.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(mn+m+n) | For lengths m and n, computing the split rows at one node costs its subrectangle area. First-string ranges halve and the second-string ranges partition, so areas sum geometrically. Empty-range emission and output construction are linear in the input lengths. |
| Auxiliary Space | O(m+n) including builder, O(min(m,n)+log(max(m,n))) algorithmic workspace | The shared DP buffers use the shorter length plus one, recursion halves the longer string, and the builder can hold up to m+n characters before the returned String is created. |
| Output Space | O(m+n) | Return one supersequence of length m+n minus the LCS length. |

## 11. Quick Revision Notes

- Pattern is Hirschberg-style LCS splitting.
- Shared characters save one output slot each.
- Time O(mn+m+n). Auxiliary space O(m+n) including builder, O(min(m,n)+log(max(m,n))) algorithmic workspace.
- Find the best shared alignment split, then append shortest halves.

## 12. References

- [LeetCode 1092 — Shortest Common Supersequence](https://leetcode.com/problems/shortest-common-supersequence/description/)
