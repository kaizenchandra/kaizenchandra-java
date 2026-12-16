# LeetCode 115 — Distinct Subsequences

## 1. Problem Statement

Count the distinct increasing sequences of source indices whose characters spell target string `t`. Two selections count separately when their indices differ, even if they yield identical text. Both source `s` and target `t` remain unchanged.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 115 |
| Difficulty | Hard |
| Primary Pattern | Dynamic Programming |
| Supporting Patterns | Prefix counting, rolling array |
| Data Structures | Long array |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/distinct-subsequences/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `s="rabbbit", t="rabbit"` | `3` | Choose any two of the three b positions. |
| `s="babgbag", t="bag"` | `5` | There are five ordered triples of source positions. |

### Constraints

- `1 ≤ s.length,t.length ≤ 1000`; both strings contain English letters.
- The answer fits a signed 32-bit integer. Intermediate counts for shorter target prefixes can exceed it.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

For a target prefix and a source prefix, every matching selection either skips the newest source position or uses it as the final selected character.

### 2.2 Pattern Recognition

Counting selections in order suggests DP on prefix lengths. Repeated equal letters produce distinct index choices, so the use/skip branches must add rather than deduplicate.

### 2.3 Optimal Strategy

Define D(i,j) as ways to form the first j target letters using the first i source positions. Begin at D(0,0)=1 with all positive lengths impossible. Always retain D(i−1,j), and if the letters match add D(i−1,j−1). Update j from high to low so the addition uses the old row.

### 2.4 Why This Approach?

One row suffices because the recurrence uses only the previous source prefix. Saturation one above the integer limit avoids overflow without sacrificing exactness of the guaranteed final result.

## 3. Interview Explanation

I would count index choices with prefix dynamic programming. When I read a new source character, a match for the target prefix can either skip this position or use it as the last chosen character. The skip case keeps its old count. The use case is possible only when the source character matches the last letter of the target prefix, then it adds the old count for the target prefix one shorter. I use a one-dimensional row and go backward so the same source position cannot contribute twice. The empty target prefix has one selection. I also cap the counts just above the maximum int because intermediate counts can be much larger and all updates are nonnegative additions. The promised final count stays exact. Time is O(mn) and extra space is O(n).

## 4. Step-by-Step Algorithm

1. Check whether the target is longer than the source and return zero if so.
2. Allocate the count row and initialize its empty-prefix cell to one.
3. Read each source character. Traverse target prefix lengths backward, bounded by the number of source positions read.
4. On an equal last character, add the shorter prefix count and cap the result.
5. Return the target-length cell as an int.

## 5. Optimal Java Solution

```java
class Solution {
    public int numDistinct(String s, String t) {
        if (t.length() > s.length()) {
            return 0;
        }
        long[] ways = new long[t.length() + 1];
        ways[0] = 1;
        long cap = (long) Integer.MAX_VALUE + 1;
        for (int i = 0; i < s.length(); i++) {
            char sourceChar = s.charAt(i);
            for (int j = Math.min(i + 1, t.length()); j >= 1; j--) {
                if (sourceChar == t.charAt(j - 1)) {
                    ways[j] = Math.min(cap, ways[j] + ways[j - 1]);
                }
            }
        }
        return (int) ways[t.length()];
    }
}
```

### Code Explanation

The previous-row count for j is already in `ways[j]`. Descending j retains the previous-row count for j−1 until it is used. At most `2³²` is added before saturation, so long arithmetic suffices.

## 6. Detailed Dry Run

### 6.1 Input

`s="ababc", t="abc"`.

### 6.2 Initial State

The target-prefix row for lengths 0,1,2,3 starts at `[1,0,0,0]`.

```mermaid
flowchart TD
    A["D(i-1,j)"] -->|"Skip source position"| C["D(i,j)"]
    B["D(i-1,j-1)"] -->|"Use source position if letters match"| C
```

### 6.3 Execution Trace

| Source index | Letter | Changed entry | Row after source character |
| --- | --- | --- | --- |
| 0 | a | ways[1] = 0 + 1 | [1,1,0,0] |
| 1 | b | ways[2] = 0 + 1 | [1,1,1,0] |
| 2 | a | ways[1] = 1 + 1 | [1,2,1,0] |
| 3 | b | ways[2] = 1 + 2 | [1,2,3,0] |
| 4 | c | ways[3] = 0 + 3 | [1,2,3,3] |

### 6.4 Final State and Output

Return 3 for index triples (0,1,4), (0,3,4), and (2,3,4).

## 7. Correctness Reasoning

For any i and j, selections omitting source index i−1 correspond exactly to the previous row at j. When its character matches target index j−1, selections using that source index correspond bijectively to previous-row selections of size j−1. These disjoint cases are exhaustive. Descending updates preserve both inputs. For nonnegative values, capping each addend and then the sum equals capping the true sum. This inductively proves the stored count is the true count capped, hence exact at the final entry.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Long target | `"a", "aa"` | `0` | Length check. |
| Mixed letter case | `"aA", "A"` | `1` | Characters are compared exactly. |
| Repeated matches | `"aaaa", "aa"` | `6` | Position choices are distinct. |
| Absent target letter | `"aaa", "ab"` | `0` | Feasible prefixes may still produce no full match. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Index embeddings are counted independently and each source position may be selected at most once.

### 9.2 Problem-Solving Mental Model

Partition the possible embeddings by whether the latest position was included. Use a direction that preserves the old count.

### 9.3 Key Insight to Remember

Backward updates allow one source position to extend each old prefix once.

### 9.4 Common Mistakes and Pitfalls

Keep the empty-prefix count at one. Scanning target positions forward incorrectly reuses the current source position.

### 9.5 Interviewer Expectations

State the two disjoint classes of embeddings and distinguish intermediate arithmetic bounds from the answer guarantee.

### 9.6 Pattern Transfer

Is Subsequence (392) reduces the objective to existence, allowing an earliest-match greedy scan.

### 9.7 Memory Hook

At each source position, skip or use it, and update target lengths backward.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(mn).** With source length m and target length n, at most mn prefix states are examined. A longer target returns in O(1).

### 10.2 Space Complexity

**O(n) auxiliary.** The rolling row contains counts for n+1 target prefixes. **O(1) output.** Return one count.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(mn) | With source length m and target length n, at most mn prefix states are examined. A longer target returns in O(1). |
| Auxiliary Space | O(n) | The rolling row contains counts for n+1 target prefixes. |
| Output Space | O(1) | Return one count. |

## 11. Quick Revision Notes

- Pattern: prefix counting DP.
- State: number of embeddings of each target prefix.
- Update backward and keep the empty prefix at one.
- Bounds: O(mn) time and O(n) space.
- Hook: backward updates preserve the previous row.
- Time O(mn). Auxiliary space O(n).
- At each source position, skip or use it, and update target lengths backward.

## 12. References

- [LeetCode 115 — Distinct Subsequences](https://leetcode.com/problems/distinct-subsequences/description/)
