# LeetCode 921 — Minimum Add to Make Parentheses Valid

## 1. Problem Statement

Return the minimum number of single parentheses that must be inserted anywhere to turn s into a balanced parentheses string. A balanced string has no prefix with more closes than opens and has an equal total number of each. Existing characters remain in order, and the solution returns only the number of insertions.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 921 |
| Difficulty | Medium |
| Primary Pattern | Greedy Algorithms |
| Supporting Patterns | Prefix balance; matching |
| Data Structures | Scalar counters |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/minimum-add-to-make-parentheses-valid/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `"())"` | 1 | Add one open before the unmatched close. |
| `"((("` | 3 | Add three closes after the existing opens. |

### Constraints

- `1 <= s.length() <= 1000`, and all characters are opening or closing parentheses.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

A close at zero balance needs a new opener somewhere before it; no later character can fix that prefix by itself. Opens remaining after every possible match need closing insertions.

### 2.2 Pattern Recognition

There is only one pair type and the output is a count. A balance can summarize pending opens without retaining their positions in a stack.

### 2.3 Optimal Strategy

Scan greedily, matching each close against a pending open when possible. Count a missing opener whenever it is not possible. At the end, charge one close for each outstanding open.

### 2.4 Why This Approach?

Greedy matching consumes existing opportunities without needing to know pairs' precise positions. The two residual types each require one insertion per unmatched character.

## 3. Interview Explanation

I’ll scan from left to right and keep the number of opening parentheses that haven’t been matched yet. An opening increases that balance. For a closing parenthesis, if an opener is available, I match it and reduce the balance. If the balance is zero, I must insert an opener for that close because the prefix already has too many closes. I can count the insertion immediately and leave the balance at zero since the new opener would be consumed at once. When the scan ends, every remaining opener needs a close, so I add the balance to the number of missing openers. The scan takes linear time, and the two counters are enough to find the minimum.

## 4. Step-by-Step Algorithm

1. Set pending opens and missing opener insertions to zero.
2. For an open, increase pending. For a close with pending positive, decrease pending.
3. For a close encountered with pending zero, count a missing opener without changing pending.
4. Return missing opener insertions plus pending opens.

## 5. Optimal Java Solution

```java
class Solution {
    public int minAddToMakeValid(String s) {
        int pending = 0;
        int missingOpens = 0;
        for (int i = 0; i < s.length(); i++) {
            if (s.charAt(i) == '(') {
                pending++;
            } else if (pending == 0) {
                missingOpens++;
            } else {
                pending--;
            }
        }
        return missingOpens + pending;
    }
}
```

### Code Explanation

`missingOpens` accumulates decisions forced by prefixes. `pending` tracks unmatched original opens after those forced corrections.

## 6. Detailed Dry Run

### 6.1 Input

`s="))(()("`.

### 6.2 Initial State

Both counters are zero.

### 6.3 Execution Trace

| Index and token | Decision | Pending | Missing opens |
| --- | --- | --- | --- |
| 0, ) | Insert an opener conceptually. | 0 | 1 |
| 1, ) | Insert another opener. | 0 | 2 |
| 2, ( | Hold the opener. | 1 | 2 |
| 3, ( | Hold the opener. | 2 | 2 |
| 4, ) | Match a pending opener. | 1 | 2 |
| 5, ( | Hold the opener. | 2 | 2 |

### 6.4 Final State and Output

Return 4: insert two opens before the early closes and two closes at the end.

## 7. Correctness Reasoning

For an unmatched close, the original prefix contains more closes than all original opens plus earlier required insertions. Any valid completion therefore needs an additional opener by that point. The greedy method meets every such prefix lower bound exactly. With the minimum required opens inserted, the leftover total excess opens equal pending, forcing that many closing insertions to reach balance zero. Inserting the counted opens immediately where needed and appending those closes constructs a valid string with exactly the returned count.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Already valid | `"()()"` | 0 | No outstanding parentheses. |
| Only closes | `"))"` | 2 | Both need prior openers. |
| Both types unmatched | `")("` | 2 | One opener and one closer must be added. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Only one delimiter type appears and minimum insertions depend on prefix deficits.

### 9.2 Problem-Solving Mental Model

Separate insertions forced by a prefix from those forced by the closing balance at the end.

### 9.3 Key Insight to Remember

A missing opener is forced immediately; a remaining opener needs one eventual close.

### 9.4 Common Mistakes and Pitfalls

Taking the absolute value of final raw balance alone misses prefixes with excess closes. Allowing pending to go negative does not record how many early fixes were forced.

### 9.5 Interviewer Expectations

Show both an insertion lower bound and a construction attaining it.

### 9.6 Pattern Transfer

LeetCode 1249 — Minimum Remove to Make Valid Parentheses instead removes impossible closes and surplus opens while retaining other characters.

### 9.7 Memory Hook

Pay for missing opens now and pending closes at the end.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**Θ(n) worst case.** Inspect all n parentheses once.

### 10.2 Space Complexity

**O(1) auxiliary.** Store a balance and a count of required opening insertions. **O(1) output.** Return one count.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | Θ(n) worst case | Inspect all n parentheses once. |
| Auxiliary Space | O(1) | Store a balance and a count of required opening insertions. |
| Output Space | O(1) | Return one count. |

## 11. Quick Revision Notes

- Pattern and state — prefix balance and forced opener count.
- Invariant — processed prefixes have no deficit after counted insertions.
- Boundary — a valid input returns zero.
- Pitfall — final raw balance alone misses early deficits.
- Time Θ(n) worst case. Auxiliary space O(1).
- Pay for missing opens now and pending closes at the end.

## 12. References

- [LeetCode 921 — Minimum Add to Make Parentheses Valid](https://leetcode.com/problems/minimum-add-to-make-parentheses-valid/description/)
