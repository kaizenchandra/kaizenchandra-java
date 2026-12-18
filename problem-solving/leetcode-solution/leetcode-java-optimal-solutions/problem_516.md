# LeetCode 516 — Longest Palindromic Subsequence

## 1. Problem Statement

Return the length of the longest subsequence of `s` that reads the same in both directions. A subsequence may skip arbitrary positions while preserving the original order. Return the length alone and leave the string unchanged.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 516 |
| Difficulty | Medium |
| Primary Pattern | Dynamic Programming |
| Supporting Patterns | Interval DP, rolling array |
| Data Structures | Integer array |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/longest-palindromic-subsequence/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `s="bbbab"` | `4` | Use the four b occurrences. |
| `s="cbbd"` | `2` | The inner bb is palindromic. |

### Constraints

- `1 ≤ s.length ≤ 1000`.
- The string consists of lowercase English letters. Quadratic interval DP is feasible at the maximum length.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

Only the two endpoints can become the outermost characters of a palindrome that uses both. If they differ, one must be omitted. If they match, they can enclose an optimal interior subsequence.

### 2.2 Pattern Recognition

A sequence can skip letters, so expand-around-center for contiguous substrings cannot capture all valid choices. Endpoint decisions repeatedly leave smaller intervals, suggesting an interval recurrence.

### 2.3 Optimal Strategy

Let L(l,r) be the best length from positions l through r. Empty intervals have length zero and singletons have length one. Equal endpoints give `2 + L(l+1,r-1)`. Unequal ones give `max(L(l+1,r), L(l,r-1))`. Process l downward and r upward, saving the previous-row diagonal before each overwrite.

### 2.4 Why This Approach?

Only three smaller intervals can affect the next result. The rolling row computes the same recurrence as a matrix with one row and a scalar.

## 3. Interview Explanation

I would define a state for the longest palindromic subsequence in a closed interval. If the ends differ, a palindrome in that interval cannot use both, so I take the better result after removing either side. If the ends agree, I can use them to wrap the best palindrome in the middle. There is an optimum using both: an optimum that uses one end can move its matching letter to the other end without shortening, and a palindrome that skips both can be extended. I fill intervals with the left position decreasing and the right position increasing. One array gives me the old value above and the new value to the left, and I save the old diagonal in a scalar. The full interval ends in the last slot. The solution takes quadratic time and linear auxiliary space.

## 4. Step-by-Step Algorithm

1. Allocate a length array of size n.
2. For left from n−1 to zero, set that singleton length to one and the empty inner interval length to zero.
3. For each larger right position, save the prior row's value at right. Match endpoints and add two to the saved diagonal, or choose the larger of the two one-end exclusions.
4. Store the saved prior-row value as the diagonal for the following right position.
5. Return the rightmost stored length after the row for left zero.

## 5. Optimal Java Solution

```java
class Solution {
    public int longestPalindromeSubseq(String s) {
        int[] best = new int[s.length()];
        for (int left = s.length() - 1; left >= 0; left--) {
            best[left] = 1;
            int diagonal = 0;
            for (int right = left + 1; right < s.length(); right++) {
                int previousRow = best[right];
                if (s.charAt(left) == s.charAt(right)) {
                    best[right] = diagonal + 2;
                } else {
                    best[right] = Math.max(previousRow, best[right - 1]);
                }
                diagonal = previousRow;
            }
        }
        return best[s.length() - 1];
    }
}
```

### Code Explanation

`best[right]` starts each update as L(left+1,right). The already-written previous slot is L(left,right−1), and `diagonal` carries L(left+1,right−1).

## 6. Detailed Dry Run

### 6.1 Input

`s="cbbd"`, positions 0 through 3.

### 6.2 Initial State

`best=[0,0,0,0]`. Each row starts by writing one at its diagonal and resetting the saved inner length to zero.

```mermaid
flowchart TD
    A["L(l+1,r-1)"] -->|"equal ends: add 2"| D["L(l,r)"]
    B["L(l+1,r)"] -->|"different ends: choose max"| D
    C["L(l,r-1)"] -->|"different ends: choose max"| D
```

### 6.3 Execution Trace

| Left | Right | Ends | Rule | best |
| --- | --- | --- | --- | --- |
| 3 | 3 | d | Singleton | [0,0,0,1] |
| 2 | 2 | b | Singleton | [0,0,1,1] |
| 2 | 3 | b, d | max(1,1) | [0,0,1,1] |
| 1 | 1 | b | Singleton | [0,1,1,1] |
| 1 | 2 | b, b | 2 + 0 | [0,1,2,1] |
| 1 | 3 | b, d | max(1,2) | [0,1,2,2] |
| 0 | 0 | c | Singleton | [1,1,2,2] |
| 0 | 1 | c, b | max(1,1) | [1,1,2,2] |
| 0 | 2 | c, b | max(2,1) | [1,1,2,2] |
| 0 | 3 | c, d | max(2,2) | [1,1,2,2] |

### 6.4 Final State and Output

Return 2. The best subsequence uses the two middle b characters.

## 7. Correctness Reasoning

When endpoints differ, at least one is absent in any feasible palindrome, so the best of the shorter intervals is exact. When they agree, any palindrome using neither can be lengthened by both. An optimum using just one has a matching partner inside if its length is at least two, and it can move that partner to the unused endpoint. A length-one candidate is exceeded by using both ends. Thus some optimum includes both endpoints and its middle has length at most the interior optimum, which is attainable by wrapping. The base cases and increasing dependency order establish all values by induction.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Singleton | `"a"` | `1` | Uses the singleton base. |
| Adjacent matches | `"aa"` | `2` | The interior is empty. |
| Distinct letters | `"abcd"` | `1` | Only singleton palindromes exist. |
| Skip a letter | `"bbbab"` | `4` | Selected positions need not be adjacent. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

“Subsequence” plus symmetry suggests decisions about the two extremes of a shrinking interval.

### 9.2 Problem-Solving Mental Model

Ask whether both endpoints can be included simultaneously. Identify what remains once you commit to their roles.

### 9.3 Key Insight to Remember

Equal endpoints can wrap the best interior subsequence. Different endpoints force at least one exclusion.

### 9.4 Common Mistakes and Pitfalls

Save the prior-row value before writing to its slot. Reset the diagonal for each row so adjacent equal characters wrap an empty interval.

### 9.5 Interviewer Expectations

Justify the equal-endpoint formula and derive the rolling storage order from the exact dependency cells.

### 9.6 Pattern Transfer

Minimum Insertion Steps to Make a String Palindrome (1312) likewise uses endpoint choices over shrinking intervals, with insertion cost as the objective.

### 9.7 Memory Hook

Match the two ends or discard whichever yields the better interval.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(n²).** For n characters, each of the n(n+1)/2 nonempty intervals is represented and each update is constant time.

### 10.2 Space Complexity

**O(n) auxiliary.** One row of n lengths and a saved diagonal replace the full grid. **O(1) output.** The output is the optimal length.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(n²) | For n characters, each of the n(n+1)/2 nonempty intervals is represented and each update is constant time. |
| Auxiliary Space | O(n) | One row of n lengths and a saved diagonal replace the full grid. |
| Output Space | O(1) | The output is the optimal length. |

## 11. Quick Revision Notes

- Pattern: interval DP with one row.
- State: best palindrome length within the closed interval.
- Save the old diagonal before advancing.
- Bounds: O(n²) time and O(n) space.
- Hook: match both ends or exclude one.
- Time O(n²). Auxiliary space O(n).
- Match the two ends or discard whichever yields the better interval.

## 12. References

- [LeetCode 516 — Longest Palindromic Subsequence](https://leetcode.com/problems/longest-palindromic-subsequence/description/)
