# LeetCode 38 — Count and Say

## 1. Problem Statement

The first count-and-say term is the string `"1"`. Each later term describes the preceding one by replacing each maximal run of the same digit with its decimal length followed by that digit. Return term n.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 38 |
| Difficulty | Medium |
| Primary Pattern | Arrays and Strings |
| Supporting Patterns | Run-length encoding, iterative construction |
| Data Structures | String and StringBuilder |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/count-and-say/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `n=4` | `"1211"` | Term 3 is 21, described as one 2 and one 1. |
| `n=1` | `"1"` | The specified initial term. |

### Constraints

- `1 ≤ n ≤ 30`. The follow-up requests an iterative implementation.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

To describe one term, only contiguous equal runs matter. Generate each successive term from the previous term in one run scan.

### 2.2 Pattern Recognition

“Count and say” describes run-length encoding, with equal digits separated by a different digit handled as separate runs.

### 2.3 Optimal Strategy

Keep the current term. For each round, advance an end cursor to the first unequal digit, append run length and digit, then start the next maximal run. Repeat until term n.

### 2.4 Why This Approach?

A builder makes repeated appends linear in output volume. Iteration retains only consecutive terms rather than the full sequence or a recursive chain of frames.

## 3. Interview Explanation

I would generate the sequence one term at a time, starting with the literal string one. For each round I scan the previous string by runs. At the start of a run I remember its digit, then advance until the next digit differs or I reach the end. The difference in indices is the run length. I append that count as decimal text, then the digit itself. That produces the description of precisely one maximal run, and I repeat until the term is exhausted. The order of the runs stays the same. Once I've made n minus one transformations, I return the current term. The time depends on all intermediate string lengths, and the temporary memory depends on the largest consecutive terms rather than their cumulative size.

## 4. Step-by-Step Algorithm

1. Initialize the current string to "1".
2. For each term index from two through n, create an empty builder.
3. Scan consecutive equal digits, appending each run's length followed by its digit.
4. Use the built string as the new current term and return it after the final round.

## 5. Optimal Java Solution

```java
class Solution {
    public String countAndSay(int n) {
        String current = "1";
        for (int term = 2; term <= n; term++) {
            StringBuilder next = new StringBuilder();
            for (int start = 0; start < current.length(); ) {
                char digit = current.charAt(start);
                int end = start + 1;
                while (end < current.length() && current.charAt(end) == digit) {
                    end++;
                }
                next.append(end - start).append(digit);
                start = end;
            }
            current = next.toString();
        }
        return current;
    }
}
```

### Code Explanation

`end` is exclusive, so `end-start` is the exact run length. Appending the integer before the character avoids character-code arithmetic.

## 6. Detailed Dry Run

### 6.1 Input

`n=5`.

### 6.2 Initial State

Term 1 is `"1"`.

### 6.3 Execution Trace

| Round | Previous string | Maximal groups | New term |
| --- | --- | --- | --- |
| 2 | 1 | 1×1 | 11 |
| 3 | 11 | 2×1 | 21 |
| 4 | 21 | 1×2, 1×1 | 1211 |
| 5 | 1211 | 1×1, 1×2, 2×1 | 111221 |

### 6.4 Final State and Output

Return `"111221"`.

## 7. Correctness Reasoning

Each run scan finds the first different digit or end, so it describes a maximal run exactly once. Concatenating the descriptions preserves run order and is precisely the next-term rule. The initial term is correct, so induction establishes the output.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Initial term | `1` | `"1"` | No builder needed. |
| One transformation | `2` | `"11"` | Count one occurrence. |
| Run ends with repeat | `5` | `"111221"` | Final group is encoded. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Grouping equal consecutive characters calls for two boundaries, independent of global counts.

### 9.2 Problem-Solving Mental Model

Write one token for each maximal run and then advance by the entire run.

### 9.3 Key Insight to Remember

The next term describes run order as well as run lengths.

### 9.4 Common Mistakes and Pitfalls

Do not use global digit counts. Append length before the digit and include the final run.

### 9.5 Interviewer Expectations

Express time using intermediate lengths and state why only consecutive terms are held.

### 9.6 Pattern Transfer

String Compression (443) also scans maximal runs, with a different output format.

### 9.7 Memory Hook

Say the length and symbol of each consecutive run.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(Σ Lᵢ).** Lᵢ is the length of term i and the sum runs from 1 through n. Each prior term is scanned once and each next term is written once.

### 10.2 Space Complexity

**O(max Lᵢ) auxiliary.** At most the old string and builder for the next one need to coexist, aside from the returned string. **O(Lₙ) output.** Return the nth term.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(Σ Lᵢ) | Lᵢ is the length of term i and the sum runs from 1 through n. Each prior term is scanned once and each next term is written once. |
| Auxiliary Space | O(max Lᵢ) | At most the old string and builder for the next one need to coexist, aside from the returned string. |
| Output Space | O(Lₙ) | Return the nth term. |

## 11. Quick Revision Notes

- Pattern is iterative run-length encoding.
- Start at term 1 and perform n−1 transformations.
- Time O(Σ Lᵢ). Auxiliary space O(max Lᵢ).
- Say the length and symbol of each consecutive run.

## 12. References

- [LeetCode 38 — Count and Say](https://leetcode.com/problems/count-and-say/description/)
