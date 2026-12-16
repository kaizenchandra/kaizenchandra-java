# LeetCode 1653 — Minimum Deletions to Make String Balanced

## 1. Problem Statement

Delete characters from a string of a and b so that there is no b before any a in the result. Equivalently, keep a subsequence of zero or more a characters followed by zero or more b characters. Return the fewest deletions.

### Problem Information

| Attribute | Details |
| --- | --- |
| LeetCode Number | 1653 |
| Difficulty | Medium |
| Primary Pattern | Dynamic Programming |
| Supporting Patterns | Prefix counting, rolling state |
| Data Structures | Counters |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/minimum-deletions-to-make-string-balanced/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| "aababbab" | 2 | Removing the b at index 2 and the a at index 6 leaves aaabbb. |
| "aaa" | 0 | No misplaced b exists. |

### Constraints

- 1 ≤ s.length ≤ 100,000 and each character is 'a' or 'b'.
- A linear scan can decide the optimal deletion count by retaining the best state for the previous prefix.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

A new b can be appended to any already balanced result. When a new a is read, either delete it or keep it and remove every earlier b.

### 2.2 Pattern Recognition

The output condition constrains only the order of two categories. A prefix DP can simplify the decision to whether to retain the latest character.

### 2.3 Optimal Strategy

Maintain the minimum deletions for the scanned prefix and the total number of b characters within it. On b, increment its count and leave the optimum unchanged. On a, set the optimum to the smaller of deleting this a after previous optimal choices or deleting all encountered b characters.

### 2.4 Why This Approach?

This recurrence captures both possible decisions at each a. Earlier prefix states are never needed again, so the dynamic program needs no array.

## 3. Interview Explanation

I would characterize a balanced result as all its a characters followed by all its b characters. I scan the string and keep two values: the number of b characters seen and the minimum deletions to balance the current prefix. When the next character is b, I can keep it at the end of any balanced prefix, so the optimum stays the same. When the next character is a, there are two possibilities. I can delete this a and pay one more than the old optimum, or I can keep it and delete every preceding b. In the second case all preceding a characters can stay. Taking the cheaper option updates the prefix optimum. I use one pass over the string and a constant amount of additional state.

## 4. Step-by-Step Algorithm

1. Set seenB and best to zero for the empty prefix.
2. Scan characters from left to right.
3. For b, increment seenB.
4. For a, set best to min(best+1, seenB).
5. Return best after the final character.

## 5. Optimal Java Solution

```java
class Solution {
    public int minimumDeletions(String s) {
        int seenB = 0;
        int best = 0;
        for (int i = 0; i < s.length(); i++) {
            if (s.charAt(i) == 'b') {
                seenB++;
            } else {
                best = Math.min(best + 1, seenB);
            }
        }
        return best;
    }
}
```

### Code Explanation

best represents the optimal deletions for the entire prefix, while seenB counts all b characters in the original prefix regardless of any optimal choices.

## 6. Detailed Dry Run

### 6.1 Input

s = "aababbab".

### 6.2 Initial State

seenB = 0 and best = 0.

### 6.3 Execution Trace

| Index and letter | seenB after | Candidate costs when letter is a | best |
| --- | --- | --- | --- |
| 0 a | 0 | 1 or 0 | 0 |
| 1 a | 0 | 1 or 0 | 0 |
| 2 b | 1 | No new deletion needed | 0 |
| 3 a | 1 | 1 or 1 | 1 |
| 4 b | 2 | No new deletion needed | 1 |
| 5 b | 3 | No new deletion needed | 1 |
| 6 a | 3 | 2 or 3 | 2 |
| 7 b | 4 | No new deletion needed | 2 |

### 6.4 Final State and Output

Return 2. A witness is the balanced subsequence aaabbb after deleting two characters.

## 7. Correctness Reasoning

The empty prefix needs zero deletions. If the next letter is b, appending it to an optimal prior solution remains balanced. Any solution for the new prefix restricted to the old prefix is also balanced, so the optimum cannot decrease. If the next letter is a, a balanced result deletes it at cost oldBest+1 or keeps it. In the latter case every preceding b must be deleted, and keeping all preceding a characters achieves cost seenB. The recurrence takes the minimum of these exhaustive cases. Induction gives the correct final cost.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| All a | "aaaa" | 0 | No b to remove. |
| All b | "bbbb" | 0 | Appending b never needs a deletion. |
| Single inversion | "ba" | 1 | Either side of the inversion can be removed. |
| Many late a characters | "bbaaaaabb" | 2 | Removing all early b characters wins. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Look for two symbols and a subsequence that must consist of an a region followed by a b region.

### 9.2 Problem-Solving Mental Model

When adding the next character, consider whether deleting or retaining it changes the eligibility of any earlier group.

### 9.3 Key Insight to Remember

Retaining a new a means paying for all earlier b characters, regardless of earlier optimal choices.

### 9.4 Common Mistakes and Pitfalls

Track the count of all original b characters, not just the ones retained by an imagined solution. A b update does not reset the optimal deletion count.

### 9.5 Interviewer Expectations

Define both states precisely and explain the complete two-case argument for an a.

### 9.6 Pattern Transfer

Constant-state prefix DP works for other ordered-symbol editing problems when the last retained class determines earlier restrictions.

### 9.7 Memory Hook

On a, delete it or delete every earlier b.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**Θ(n).** Evaluate one prefix transition per character of the n-character string.

### 10.2 Space Complexity

**O(1) auxiliary.** Keep only the count of preceding b characters and the minimum deletion count. **O(1) output.** Return the minimum number of deletions.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
| --- | --- | --- |
| Time Complexity | Θ(n) | Evaluate one prefix transition per character of the n-character string. |
| Auxiliary Space | O(1) | Keep only the count of preceding b characters and the minimum deletion count. |
| Output Space | O(1) | Return the minimum number of deletions. |

## 11. Quick Revision Notes

- Pattern: two-counter prefix DP.
- best is prefix optimum and seenB is the original b count.
- A new b can always be kept.
- Θ(n) time, O(1) auxiliary space.
- On a, delete it or delete every earlier b.

## 12. References

- [LeetCode 1653 — Minimum Deletions to Make String Balanced](https://leetcode.com/problems/minimum-deletions-to-make-string-balanced/description/)
