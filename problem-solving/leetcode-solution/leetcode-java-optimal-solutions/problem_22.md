# LeetCode 22 — Generate Parentheses

## 1. Problem Statement

Return all distinct balanced strings formed using exactly `n` opening and `n` closing parentheses. Every prefix must contain at least as many opens as closes. The result can list the strings in any order.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 22 |
| Difficulty | Medium |
| Primary Pattern | Backtracking |
| Supporting Patterns | Prefix feasibility; Catalan enumeration |
| Data Structures | Character buffer and result list |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/generate-parentheses/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `n = 3` | `["((()))","(()())","(())()","()(())","()()()"]` | These are the five valid streams of three pairs. |
| `n = 1` | `["()"]` | Only one sequence has a nonnegative balance throughout. |

### Constraints

- `1 <= n <= 8`. The depth is at most 16, and the requested result necessarily grows with the Catalan count.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

A sequence can be ruled out at the moment one of its prefixes has too many closing brackets. Generating only completable prefixes avoids all invalid leaves.

### 2.2 Pattern Recognition

“All combinations” calls for enumeration. The balance rule gives an incremental feasibility check and the bound permits simple recursion.

### 2.3 Optimal Strategy

Maintain counts of used opening and closing parentheses. Place an opening bracket while there are opens left. Place a closing bracket only when there is an unmatched open. Write both branches to the same depth-indexed buffer and snapshot it at each leaf.

### 2.4 Why This Approach?

Every generated prefix can be completed and all outputs must be materialized, so the total work is proportional to the output character count.

## 3. Interview Explanation

I want to generate only prefixes that can still lead to a valid answer. I'll build the string from left to right, tracking how many opens and closes I've used. If I have fewer than n opens, I can always place another one. I can close only when I've placed more opens than closes, because a close needs a currently unmatched opener. When the prefix reaches length two n, both counts must be n, so I store the full string. A single buffer is enough since the next branch overwrites the character at its position and copies the string only at a leaf. The work is proportional to all output characters, and the buffer and stack are linear in n.

## 4. Step-by-Step Algorithm

1. Create an empty result list and a buffer of length `2*n`; start with zero opens and zero closes.
2. In a recursive call, compute the next position as the sum of the counts. At full length, snapshot the buffer and return.
3. If fewer than n openings were used, write an opening at the current position and recurse with one additional open.
4. If close count is below open count, overwrite that position with a closing bracket and recurse with one additional close.
5. After the root call finishes, return the collected strings.

## 5. Optimal Java Solution

```java
import java.util.ArrayList;
import java.util.List;

class Solution {
    public List<String> generateParenthesis(int n) {
        List<String> result = new ArrayList<>();
        generate(n, 0, 0, new char[2 * n], result);
        return result;
    }

    private void generate(int n, int open, int close, char[] buffer, List<String> result) {
        int position = open + close;
        if (position == buffer.length) {
            result.add(new String(buffer));
            return;
        }

        if (open < n) {
            buffer[position] = '(';
            generate(n, open + 1, close, buffer, result);
        }
        if (close < open) {
            buffer[position] = ')';
            generate(n, open, close + 1, buffer, result);
        }
    }
}
```

### Code Explanation

Each invocation preserves only the buffer prefix before its own position. Recursive writes beyond it are irrelevant to sibling branches, which overwrite their next position and each later position before any snapshot.

## 6. Detailed Dry Run

### 6.1 Input

`n = 3`.

### 6.2 Initial State

Empty prefix, opens 0, closes 0, empty result list.

```mermaid
flowchart TD
    A["Empty"] --> B["("]
    B --> C["(("]
    B --> D["()"]
    C --> E["((("]
    C --> F["(()"]
    D --> G["()("]
```

### 6.3 Execution Trace

| Visited prefixes in call order | Opens and closes at last prefix | Action |
| --- | --- | --- |
| `"" → ( → (( → ((( → ((() → ((()) → ((()))` | 3, 3 | Emit `((()))`. |
| `(() → (()( → (()() → (()())` | 3, 3 | Return to `((`, try close, then emit `(()())`. |
| `(()) → (())( → (())()` | 3, 3 | Return to `(()`, try close, then emit `(())()`. |
| `() → ()( → ()(( → ()(() → ()(())` | 3, 3 | Return to `(`, try close, then emit `()(())`. |
| `()() → ()()( → ()()()` | 3, 3 | Return to `()(`, try close, then emit `()()()`. |

### 6.4 Final State and Output

The outputs in traversal order are `["((()))","(()())","(())()","()(())","()()()"]`.

## 7. Correctness Reasoning

Every visited prefix satisfies `0 <= close <= open <= n`, which holds at the root and is preserved by both guards. A full-length prefix under those bounds must use n opens and n closes, and its prefixes are all balanced in the required sense. Conversely, any valid full string has a legal next bracket at every prefix, so its unique branch path is visited. Different paths differ at a choice position and cannot generate duplicates.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Minimum | `1` | `["()"]` | A close cannot occur first. |
| Two forms | `2` | `["(())","()()"]` | Both nesting and concatenation. |
| Upper bound | `8` | 1430 strings | The eighth Catalan number verifies the count. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

The output enumerates sequences with a prefix constraint and strong pruning before completion.

### 9.2 Problem-Solving Mental Model

Ask whether every prefix you generate has a legal completion. Here you can open all remaining pairs and then close every unmatched opening.

### 9.3 Key Insight to Remember

Open while quota remains, and close while there is a pending open.

### 9.4 Common Mistakes and Pitfalls

Testing close count only against n generates invalid prefixes. Storing the mutable array directly would let later branches change earlier answers.

### 9.5 Interviewer Expectations

Prove completeness, no duplicates, and the output-dependent time bound.

### 9.6 Pattern Transfer

LeetCode 20 — Valid Parentheses validates related prefix obligations on a completed input. In backtracking, those obligations determine which next symbols you are allowed to generate.

### 9.7 Memory Hook

Spend open quota, then spend only the unmatched opens.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**Θ(n · Cₙ) worst case and output-sensitive.** Cₙ = binomial(2n,n)/(n+1) is the number of valid strings. Every visited prefix lies on a path to an answer of length 2n, and producing each answer already requires Θ(n) work.

### 10.2 Space Complexity

**O(n) auxiliary.** The write buffer and recursion stack both have depth or length bounded by 2n. **Θ(n · Cₙ) output.** There are Cₙ output strings of length 2n.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | Θ(n · Cₙ) worst case and output-sensitive | Cₙ = binomial(2n,n)/(n+1) is the number of valid strings. Every visited prefix lies on a path to an answer of length 2n, and producing each answer already requires Θ(n) work. |
| Auxiliary Space | O(n) | The write buffer and recursion stack both have depth or length bounded by 2n. |
| Output Space | Θ(n · Cₙ) | There are Cₙ output strings of length 2n. |

## 11. Quick Revision Notes

- Pattern and state — backtracking by open and close counts.
- Invariant — every generated prefix has a nonnegative balance.
- Boundary — only complete strings are copied into output.
- Pitfall — close only when `close < open`.
- Time Θ(n · Cₙ) worst case and output-sensitive. Auxiliary space O(n).
- Spend open quota, then spend only the unmatched opens.

## 12. References

- [LeetCode 22 — Generate Parentheses](https://leetcode.com/problems/generate-parentheses/description/)
