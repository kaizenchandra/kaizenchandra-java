# LeetCode 1249 — Minimum Remove to Make Valid Parentheses

## 1. Problem Statement

Remove the fewest opening or closing parentheses needed to make the parentheses in a string balanced. Keep all letters and preserve the relative order of remaining characters. Return any minimum-deletion result. A string containing no parentheses is valid, including the empty result.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 1249 |
| Difficulty | Medium |
| Primary Pattern | Greedy Algorithms |
| Supporting Patterns | Balance counting; two-pass compaction |
| Data Structures | Primitive character buffer |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/minimum-remove-to-make-valid-parentheses/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `"lee(t(c)o)de)"` | `"lee(t(c)o)de"` | Removing the unmatched final close is enough. |
| `"))(("` | `""` | No matched pair can be formed. |

### Constraints

- `1 <= s.length() <= 100,000`.
- Every character is a lowercase English letter, an opening parenthesis, or a closing parenthesis.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

A closing parenthesis seen with zero unmatched opens cannot be kept. After removing such closers, the remaining excess opens can be removed from the right without depriving a kept closing parenthesis of its match.

### 2.2 Pattern Recognition

There is one bracket type and the optimization is a count of deletions, so a balance counter can replace a full stack of matched indices.

### 2.3 Optimal Strategy

Filter unmatched closing parentheses into a scratch buffer while counting the unmatched opens. Sweep the retained buffer backward, discarding that many rightmost opens, and compact the survivors at its end.

### 2.4 Why This Approach?

The two passes maximize matched pairs, preserve letters, and perform linear work without allocating boxed indices.

## 3. Interview Explanation

I'll keep a count of unmatched opening parentheses while scanning left to right. When I see a close at balance zero, it has no possible matching open, so I discard it. Otherwise I keep the close and consume one open. I also keep every letter. At the end, the balance tells me how many extra opens remain in the filtered sequence. I'll scan the buffer backward and drop that many opens from the right. Keeping the earlier openings is safe, because they'll be available to any close that had a match before. The discarded closers and leftover opens give exactly the unavoidable deletions. Both passes are linear and the only large temporary state is a character buffer.

## 4. Step-by-Step Algorithm

1. Start with balance zero and a write position at the start of a character buffer.
2. Append each letter. Append every opening parenthesis and increment balance. For a closing parenthesis, skip it at zero balance or decrement balance and append it otherwise.
3. Remember the retained length. Scan it backward and skip an opening parenthesis while balance remains positive, decrementing balance for each skip.
4. Write every remaining character at the current right-side output slot and move that slot left.
5. Construct the result from the compacted suffix of the retained buffer.

## 5. Optimal Java Solution

```java
class Solution {
    public String minRemoveToMakeValid(String s) {
        char[] buffer = new char[s.length()];
        int balance = 0;
        int length = 0;
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c == '(') {
                balance++;
            } else if (c == ')') {
                if (balance == 0) {
                    continue;
                }
                balance--;
            }
            buffer[length++] = c;
        }

        int write = length - 1;
        for (int read = length - 1; read >= 0; read--) {
            if (buffer[read] == '(' && balance > 0) {
                balance--;
            } else {
                buffer[write--] = buffer[read];
            }
        }
        return new String(buffer, write + 1, length - write - 1);
    }
}
```

### Code Explanation

The backward write cursor never precedes the backward read index, preserving unread input. A single counter changes role between passes, from matching closers to removing surplus opens.

## 6. Detailed Dry Run

### 6.1 Input

`s = "a)b(c(d)"`.

### 6.2 Initial State

Empty buffer, balance zero, length zero.

### 6.3 Execution Trace

| Pass | Read | Operation | State |
| --- | --- | --- | --- |
| Forward | a, ) | Keep a, skip unmatched close. | `a`, balance 0 |
| Forward | b, (, c, (, d, ) | Keep all and match the final close. | `ab(c(d)`, balance 1 |
| Backward | ), d | Copy into indices 6 and 5. | Remove quota 1 |
| Backward | ( | Skip the rightmost open at index 4. | Remove quota 0 |
| Backward | c, (, b, a | Copy into indices 4, 3, 2, 1. | Result starts at 1. |

### 6.4 Final State and Output

The retained suffix is `"ab(cd)"`. One close and one open were removed.

## 7. Correctness Reasoning

Whenever a close arrives, matching it with an available open does not reduce the maximum possible number of pairs. In any optimal pairing that leaves it unmatched, use an otherwise unused available open or move that open's later match to this close instead. This proves the forward greedy pass keeps the maximum possible number of closes. It leaves all opens in the buffer, with excess count `opens - keptCloses`. Retaining only the earliest `keptCloses` opens guarantees the kth kept close still has at least k opens before it, as it did after the forward pass. Removing the rightmost surplus opens therefore yields a balanced result with the maximum possible number of kept parentheses.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Already valid | `"a(b)c"` | `"a(b)c"` | No deletion. |
| No pairs | `"))(("` | `""` | Removes both excess kinds. |
| Only letters | `"ab"` | `"ab"` | Letters always pass. |
| Surplus open | `"((a)"` | `"(a)"` | The second pass removes an open. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Single-type parentheses, minimal deletion, and arbitrary valid output suggest count feasibility before tracking positions.

### 9.2 Problem-Solving Mental Model

Maximize the number of matched pairs, then keep the earliest enough opens to support all chosen closers.

### 9.3 Key Insight to Remember

Remove impossible closes from the left and surplus opens from the right.

### 9.4 Common Mistakes and Pitfalls

Deleting surplus opens from the front can strand earlier closers. Letters cannot be removed or reordered.

### 9.5 Interviewer Expectations

Prove the minimum count, and justify why backward removals preserve prefix balance.

### 9.6 Pattern Transfer

LeetCode 20 — Valid Parentheses rejects invalid prefixes. This problem repairs them and then removes the leftover opening surplus.

### 9.7 Memory Hook

Keep every feasible close, then trim extra opens from the right.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(n) worst case.** The first pass reads n characters and the second scans at most n retained characters.

### 10.2 Space Complexity

**O(n) auxiliary.** One character buffer holds the intermediate string. **O(n) worst case output.** The returned string can contain every original character.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(n) worst case | The first pass reads n characters and the second scans at most n retained characters. |
| Auxiliary Space | O(n) | One character buffer holds the intermediate string. |
| Output Space | O(n) worst case | The returned string can contain every original character. |

## 11. Quick Revision Notes

- Pattern and state — two directional passes with a balance counter.
- Invariant — after the first pass every retained close has a preceding match.
- Boundary — the minimal result can be empty.
- Pitfall — remove the rightmost surplus opens to preserve the closing prefix constraints.
- Time O(n) worst case. Auxiliary space O(n).
- Keep every feasible close, then trim extra opens from the right.

## 12. References

- [LeetCode 1249 — Minimum Remove to Make Valid Parentheses](https://leetcode.com/problems/minimum-remove-to-make-valid-parentheses/description/)
