# LeetCode 301 — Remove Invalid Parentheses

## 1. Problem Statement

Delete the fewest parentheses necessary to make a string valid. Return every distinct result obtainable with that minimum, keeping all lowercase letters and the order of retained characters. Result order is arbitrary.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 301 |
| Difficulty | Hard |
| Primary Pattern | Backtracking |
| Supporting Patterns | Minimal-removal balance pruning, reverse pass |
| Data Structures | Recursion with immutable strings |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/remove-invalid-parentheses/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `"()())()"` | `["(())()","()()()"]` | Removing one right parenthesis suffices. |
| `")("` | `[""]` | Both parentheses must be removed. |

### Constraints

- `1 ≤ s.length ≤ 25`. Characters are lowercase English letters or parentheses. There are at most 20 parentheses.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

At the first negative balance, a right parenthesis in that prefix must be removed. Defer every choice beyond that point until the prefix becomes feasible.

### 2.2 Pattern Recognition

The request combines minimum deletions and all results. First-impossible-prefix pruning removes only forced types and a second reversed pass deals with unmatched opening parentheses.

### 2.3 Optimal Strategy

Scan forward to the first surplus close, recursively remove each distinct eligible close in that prefix, and resume near the recovered boundary. Once no extra close remains, reverse and swap open/close meanings to remove extra opens. Reverse valid completed strings back.

### 2.4 Why This Approach?

Forced prefix repairs avoid exploring unnecessary deletion depths, and canonical removal order with consecutive-duplicate skipping makes answers distinct.

## 3. Interview Explanation

I would locate the first position where closing parentheses outnumber openings. Any valid result has to remove a closing parenthesis from that prefix. I try the eligible closing positions there, skipping consecutive duplicates because deleting any one of a run gives the same string. I also constrain later deletions to follow the previous deletion position, so one set of removals is not tried in multiple orders. After the forward pass has no extra closes, there might still be extra openings. I reverse the string and swap the roles of the two parentheses, so the same repair rule removes those excess opens. When both directions pass, I reverse back and emit the string. Every deletion repairs a forced imbalance, so results use the minimum number of deletions.

## 4. Step-by-Step Algorithm

1. Scan from the saved boundary, updating balance for the current orientation.
2. At the first negative balance, try every eligible closing symbol in the prefix after the deletion boundary, skipping repeated adjacent choices.
3. Recurse after one deletion and stop processing the current state.
4. If the scan completes, reverse the string. Start the swapped-orientation pass if this was the forward pass, otherwise add the reversed result.

## 5. Optimal Java Solution

```java
import java.util.ArrayList;
import java.util.List;

class Solution {
    public List<String> removeInvalidParentheses(String s) {
        List<String> result = new ArrayList<>();
        repair(s, 0, 0, '(', ')', result);
        return result;
    }

    private void repair(String s, int scanStart, int removeStart,
                        char open, char close, List<String> result) {
        int balance = 0;
        for (int i = scanStart; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c == open) {
                balance++;
            } else if (c == close) {
                balance--;
            }
            if (balance < 0) {
                for (int j = removeStart; j <= i; j++) {
                    if (s.charAt(j) == close && (j == removeStart || s.charAt(j - 1) != close)) {
                        String shortened = s.substring(0, j) + s.substring(j + 1);
                        repair(shortened, i, j, open, close, result);
                    }
                }
                return;
            }
        }

        String reversed = new StringBuilder(s).reverse().toString();
        if (open == '(') {
            repair(reversed, 0, 0, ')', '(', result);
        } else {
            result.add(reversed);
        }
    }
}
```

### Code Explanation

After deleting inside a bad prefix ending at i, the repaired prefix is one character shorter and returns to balance zero, so index i in the new string is the next untested character. The deletion cursor reports positions in the current string.

## 6. Detailed Dry Run

### 6.1 Input

`s="()())()"`.

### 6.2 Initial State

Forward balance starts at zero, both cursors are zero.

```mermaid
flowchart TD
    A["First invalid prefix of ()())()"] --> B["Remove close at index 1: (())()"]
    A --> C["Remove equal-close run representative: ()()()"]
    B --> D["Reverse pass finds no extra opens"]
    C --> D
```

### 6.3 Execution Trace

| Phase | Detection | Chosen removal | Next state |
| --- | --- | --- | --- |
| Forward | First negative at index 4 | Close at index 1 | (())() |
| Forward | First negative at index 4 | First close of consecutive run at index 3 | ()()() |
| Forward | Same close run | Skip index 4 | No duplicate |
| Reverse orientation | Both repaired strings have no excess opens | None | Emit both after reversing back |

### 6.4 Final State and Output

Return `["(())()","()()()"]`.

## 7. Correctness Reasoning

Every negative prefix requires deleting a close no later than that prefix; deleting an opening cannot repair the deficit. Removing one eligible close makes the first bad prefix balance zero and does not make an earlier prefix worse. Thus each forward deletion is necessary and removes exactly one unmatched close, with the backward pass applying the symmetric rule to unmatched opens. For any minimum repair, the first required close deletion can be selected from the forced prefix, and its other deletions can follow in nondecreasing position order. Skipping adjacent equivalent symbols selects the earliest representative for their identical resulting string. This covers every distinct minimum repair while avoiding repeat paths. Both orientation scans together enforce all prefix constraints and zero final imbalance.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Already valid | `"(a)"` | `["(a)"]` | No deletions. |
| Both unmatched | `")("` | `[""]` | Forward and reverse repairs. |
| Letters only | `"abc"` | `["abc"]` | Letters never removed. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

The first impossible prefix exposes which kind of removal is unavoidable.

### 9.2 Problem-Solving Mental Model

Do the same one-sided repair twice by reversing and swapping parentheses roles.

### 9.3 Key Insight to Remember

Repair only the first imbalance and canonicalize equal deletion choices.

### 9.4 Common Mistakes and Pitfalls

Do not return after the forward pass or delete letters. Resume and deletion indices serve different roles.

### 9.5 Interviewer Expectations

Explain minimality, exhaustive first-prefix choices, and duplicate suppression.

### 9.6 Pattern Transfer

Minimum Remove to Make Valid Parentheses (1249) returns one optimal repair instead of all of them.

### 9.7 Memory Hook

Delete a forced close, then reverse to handle forced opens.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(n·2^p+nR) worst case.** With n input characters, p parentheses and R answers, the search explores subsets of deletions in canonical order. Each state scans or copies O(n) characters, and materializing the R answers costs O(nR).

### 10.2 Space Complexity

**O(n(p+1)) auxiliary.** At most p deletion frames plus a constant number of orientation-switch frames hold strings of length at most n. **O(nR) output.** Store every distinct shortest corrected string.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(n·2^p+nR) worst case | With n input characters, p parentheses and R answers, the search explores subsets of deletions in canonical order. Each state scans or copies O(n) characters, and materializing the R answers costs O(nR). |
| Auxiliary Space | O(n(p+1)) | At most p deletion frames plus a constant number of orientation-switch frames hold strings of length at most n. |
| Output Space | O(nR) | Store every distinct shortest corrected string. |

## 11. Quick Revision Notes

- Pattern is first-invalid-prefix branching in two orientations.
- Canonical deletion ordering avoids duplicate results.
- Time O(n·2^p+nR) worst case. Auxiliary space O(n(p+1)).
- Delete a forced close, then reverse to handle forced opens.

## 12. References

- [LeetCode 301 — Remove Invalid Parentheses](https://leetcode.com/problems/remove-invalid-parentheses/description/)
