# LeetCode 784 — Letter Case Permutation

## 1. Problem Statement

Independently choose uppercase or lowercase for each letter in s while preserving digits and their positions. Return all resulting strings, in any order. The input string is unchanged.

### Problem Information

| Attribute | Details |
| --- | --- |
| LeetCode Number | 784 |
| Difficulty | Medium |
| Primary Pattern | Backtracking |
| Supporting Patterns | Independent binary choices, reusable buffer |
| Data Structures | Mutable character array |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/letter-case-permutation/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| "a1b2" | ["a1b2","a1B2","A1b2","A1B2"] | Each of the two letters contributes one binary choice. |
| "12" | ["12"] | Digits do not branch. |

### Constraints

- 1 ≤ s.length ≤ 12. Each character is an English letter or digit.
- The number of outputs can be exponential in letter count, so complexity must include construction of every returned string.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

A full result is a selection of case bits, one for each letter position. Generating one branch per legal choice visits every selection exactly once.

### 2.2 Pattern Recognition

The request is to enumerate all independent per-position variants. A reusable character buffer and backtracking avoid copying incomplete strings.

### 2.3 Optimal Strategy

Advance across any digits. For a letter, write lowercase and explore its suffix, then write uppercase and explore again. Restore the original character on return. When no letter remains, copy the buffer into the result.

### 2.4 Why This Approach?

Skipping digits reduces traversal without affecting branching. Each output copies exactly n characters and there are no partial string allocations.

## 3. Interview Explanation

I would treat each letter position as an independent binary choice and keep a character array for the current candidate. Digits do not change, so I advance past them. At a letter I set the buffer position to lowercase and explore the suffix, then set it to uppercase and explore again. I restore the incoming character after both branches, which keeps the buffer consistent for callers. When there are no more letter positions, I copy the whole buffer into a result string. Each assignment produces a unique string because lower and upper case differ at the chosen position. If there are L letters, there are two to the L results, each of length n, so the time is proportional to the output characters.

## 4. Step-by-Step Algorithm

1. Copy the input characters into a mutable buffer.
2. At each call, skip all consecutive digit positions.
3. When the end is reached, save a new String from the buffer.
4. Otherwise recurse after writing lowercase, then recurse after writing uppercase.
5. Restore the original character at the position and return the completed list.

## 5. Optimal Java Solution

```java
import java.util.ArrayList;
import java.util.List;

class Solution {
    public List<String> letterCasePermutation(String s) {
        List<String> result = new ArrayList<>();
        generate(s.toCharArray(), 0, result);
        return result;
    }

    private void generate(char[] value, int index, List<String> result) {
        while (index < value.length && Character.isDigit(value[index])) {
            index++;
        }
        if (index == value.length) {
            result.add(new String(value));
            return;
        }
        char original = value[index];
        value[index] = Character.toLowerCase(original);
        generate(value, index + 1, result);
        value[index] = Character.toUpperCase(original);
        generate(value, index + 1, result);
        value[index] = original;
    }
}
```

### Code Explanation

The result entries are independent immutable string copies. Saving the original letter before changing it makes both branches independent of its incoming case.

## 6. Detailed Dry Run

### 6.1 Input

s = "a1B".

### 6.2 Initial State

Buffer is [a,1,B]. The first decision is at position zero.

```mermaid
flowchart TD
    A["a1B"] --> B["First letter a"]
    A --> C["First letter A"]
    B --> D["a1b"]
    B --> E["a1B"]
    C --> F["A1b"]
    C --> G["A1B"]
```

### 6.3 Execution Trace

| Case at index 0 | Case at index 2 | Digit action | Stored result |
| --- | --- | --- | --- |
| a | b | Skip index 1 | "a1b" |
| a | B | Already skipped in this subtree | "a1B" |
| A | b | Skip index 1 | "A1b" |
| A | B | Already skipped in this subtree | "A1B" |

### 6.4 Final State and Output

Return ["a1b","a1B","A1b","A1B"]. The original character array state is restored after all calls.

## 7. Correctness Reasoning

At a recursive call, all letters before the current scan position have their chosen cases and the remaining characters have not been constrained yet. Digits have exactly one allowed representation. Each branch at a letter fixes one of its two legal cases and delegates the remaining suffix. Induction enumerates every suffix assignment once. The two branches differ at the current position, so they cannot duplicate a result. At the end the saved string has a legal representation at every position.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Digit only | "12" | ["12"] | One output without branching. |
| One uppercase letter | "Z" | ["z","Z"] | Both cases, independent of input form. |
| Mixed case | "a1B" | ["a1b","a1B","A1b","A1B"] | Digits stay fixed. |
| Maximum branches | "abcdefghijkl" | 4096 distinct results | Covers the largest letter count. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Look for independent choices per position and a request to return every possible assignment.

### 9.2 Problem-Solving Mental Model

Use a partial assignment over mutable storage and decide exactly when a completed assignment needs copying.

### 9.3 Key Insight to Remember

Only letters change, and flipping one choice yields a distinct output.

### 9.4 Common Mistakes and Pitfalls

Leave digits unchanged, branch both ways for existing uppercase letters, and copy the buffer when recording a result.

### 9.5 Interviewer Expectations

Explain branch completeness and express time using both n and the count of letters.

### 9.6 Pattern Transfer

The same reuse-and-copy strategy suits other fixed-position string transformations with independent choices.

### 9.7 Memory Hook

Branch on letters and skip digits.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**Θ(n·2^L).** For string length n and L letter positions, construct 2^L strings of length n. Traversal cost is bounded by the output work.

### 10.2 Space Complexity

**O(n) auxiliary.** Reuse one buffer and at most n nested calls. **Θ(n·2^L) output.** Store every case permutation.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
| --- | --- | --- |
| Time Complexity | Θ(n·2^L) | For string length n and L letter positions, construct 2^L strings of length n. Traversal cost is bounded by the output work. |
| Auxiliary Space | O(n) | Reuse one buffer and at most n nested calls. |
| Output Space | Θ(n·2^L) | Store every case permutation. |

## 11. Quick Revision Notes

- Pattern: two-way character backtracking.
- Save immutable snapshots only after all choices.
- Digits contribute no branch.
- Θ(n·2^L) time, O(n) auxiliary space.
- Branch on letters and skip digits.

## 12. References

- [LeetCode 784 — Letter Case Permutation](https://leetcode.com/problems/letter-case-permutation/description/)
