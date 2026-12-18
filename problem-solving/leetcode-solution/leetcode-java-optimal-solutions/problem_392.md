# LeetCode 392 — Is Subsequence

## 1. Problem Statement

Decide whether `s` can be obtained from `t` by removing zero or more characters without reordering retained positions. Both strings are immutable and an empty s is always a subsequence.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 392 |
| Difficulty | Easy |
| Primary Pattern | Two Pointers |
| Supporting Patterns | Greedy earliest matching |
| Data Structures | Two indices |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/is-subsequence/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `s="abc", t="ahbgdc"` | `true` | Match positions 0, 2, and 5. |
| `s="axc", t="ahbgdc"` | `false` | No occurrence supplies x. |

### Constraints

- `0 ≤ s.length ≤ 100` and `0 ≤ t.length ≤ 10,000`. Characters are lowercase English letters.
- The follow-up considers many queries with fixed t. The requested solution below addresses one query.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

Matching a sought letter at its earliest available position leaves the largest possible remaining suffix for later letters.

### 2.2 Pattern Recognition

Relative order with allowed skips means advance monotonically through t. A pointer into s records how much of its prefix has matched.

### 2.3 Optimal Strategy

Reject a longer s. Scan t while advancing the s pointer only on equality. Once the pointer reaches the length of s, all required characters were found in order.

### 2.4 Why This Approach?

Earliest matching never removes a viable continuation. No backtracking or characterization of skipped characters is needed.

## 3. Interview Explanation

I would scan t from left to right and keep the index of the next character I need from s. Each time the characters match I consume that character from s, and otherwise I skip the character in t. Taking the first possible match is safe because an earlier match leaves every position that a later match would leave, plus any intervening positions. As a result, after each accepted character I have matched the corresponding prefix as early as any other choice could. I can finish immediately once I match all of s, and an empty s succeeds without scanning. If the scan ends with unmatched characters, even the earliest possible choices could not produce a complete match. This takes linear time in t and constant auxiliary space.

## 4. Step-by-Step Algorithm

1. Return false when the pattern length exceeds the text length.
2. Set matched to zero. Read text characters from left to right while there is a remaining pattern character.
3. Increment matched when the current text character equals the pattern character at matched.
4. Return whether matched equals the pattern length.

## 5. Optimal Java Solution

```java
class Solution {
    public boolean isSubsequence(String s, String t) {
        if (s.length() > t.length()) {
            return false;
        }
        int matched = 0;
        for (int i = 0; i < t.length() && matched < s.length(); i++) {
            if (t.charAt(i) == s.charAt(matched)) {
                matched++;
            }
        }
        return matched == s.length();
    }
}
```

### Code Explanation

The scan condition checks that the pattern still has an unmatched character before accessing it. The two indices always advance forward.

## 6. Detailed Dry Run

### 6.1 Input

`s="aba", t="acbba"`.

### 6.2 Initial State

No pattern characters are matched.

### 6.3 Execution Trace

| Text index | Character | Next needed | Matched length after |
| --- | --- | --- | --- |
| 0 | a | a | 1 |
| 1 | c | b | 1 |
| 2 | b | b | 2 |
| 3 | b | a | 2 |
| 4 | a | a | 3 |

### 6.4 Final State and Output

Return true. Indices 0, 2, and 4 form aba.

## 7. Correctness Reasoning

The first greedy match is at the earliest occurrence. If the jth greedy match is no later than the jth match of any valid embedding, the search for the next character starts no later than it could under that embedding. Thus the next greedy match is no later as well. By induction a valid embedding cannot be missed, and every match the algorithm returns uses strictly increasing indices.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Both empty | `"", ""` | `true` | No matches are required. |
| Empty text | `"a", ""` | `false` | Length check. |
| Wrong order | `"ba", "ab"` | `false` | Occurrence values alone are insufficient. |
| Repeated letter | `"aa", "aba"` | `true` | Two distinct positions are used. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

“Delete without reordering” gives ordered matching with an allowed skip.

### 9.2 Problem-Solving Mental Model

Ask whether choosing an earlier feasible match can exclude any previously available continuation.

### 9.3 Key Insight to Remember

Use the earliest available index for each required character.

### 9.4 Common Mistakes and Pitfalls

Never advance the s pointer on mismatch or access s at its length.

### 9.5 Interviewer Expectations

Give the greedy argument. For the many-query follow-up, explain how a fixed t permits indexing character positions for successor searches.

### 9.6 Pattern Transfer

Distinct Subsequences (115) changes existence to counting every embedding, so it must keep every feasible choice.

### 9.7 Memory Hook

Advance the pattern only when the text matches the next needed letter.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(n + 1).** With n characters in t, the scan visits each at most once and can terminate once s is matched or its length is impossible.

### 10.2 Space Complexity

**O(1) auxiliary.** Keep only loop and match indices. **O(1) output.** Return a boolean.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(n + 1) | With n characters in t, the scan visits each at most once and can terminate once s is matched or its length is impossible. |
| Auxiliary Space | O(1) | Keep only loop and match indices. |
| Output Space | O(1) | Return a boolean. |

## 11. Quick Revision Notes

- Pattern: greedy two pointers.
- Earliest matches leave the most text available.
- Empty pattern succeeds.
- Bounds: O(n+1) time and O(1) space.
- Hook: consume matches and skip the rest.
- Time O(n + 1). Auxiliary space O(1).
- Advance the pattern only when the text matches the next needed letter.

## 12. References

- [LeetCode 392 — Is Subsequence](https://leetcode.com/problems/is-subsequence/description/)
