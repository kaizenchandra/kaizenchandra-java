# LeetCode 451 — Sort Characters By Frequency

## 1. Problem Statement

Return the characters of `s` grouped by character and ordered by descending group size. Uppercase and lowercase letters count separately. If multiple characters have the same frequency, any ordering of their complete groups is valid.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 451 |
| Difficulty | Medium |
| Primary Pattern | Frequency Counting |
| Supporting Patterns | Sorting distinct keys |
| Data Structures | Primitive count and ordering arrays, StringBuilder |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/sort-characters-by-frequency/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `"tree"` | `"eetr"` | Two e characters precede the one-letter groups. |
| `"Aabb"` | `"bbaA"` | The two b characters come before the separate a and A groups. |

### Constraints

- `1 ≤ s.length ≤ 500,000`. Input characters are ASCII digits or upper- and lowercase English letters. Only 62 distinct characters are possible.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

Sort character groups after counting. The original string length affects frequency counts, while the small alphabet limits the sorting problem.

### 2.2 Pattern Recognition

The sort key is each character's global frequency, and repeated characters must stay together. Group once using direct-address counts, then order just the distinct groups.

### 2.3 Optimal Strategy

Count occurrences by ASCII code. Pack each nonzero group as `128 × frequency + code`, sort these integer keys, and read them backward. Build the result by appending the decoded character for the decoded count.

### 2.4 Why This Approach?

Packing keeps sorting primitive while preserving frequency as the major key. Sorting 62 groups and visiting n characters twice achieves the linear time required to produce the output.

## 3. Interview Explanation

I would separate counting letters from ordering the groups. Each character belongs to one of 62 allowed symbols, so I count by ASCII value in an integer array. After the count I create one numeric key per present character, with the frequency in the higher bits and the seven-bit ASCII code in the lower bits. Sorting and then reading these keys backward puts frequencies in descending order, with a harmless deterministic tie order. For each key I append the decoded character as many times as its count. That guarantees contiguous blocks and preserves every occurrence. The frequency fits safely in the key under the input limit. Counting and appending take linear time, and the alphabet-size sort is bounded. The counters take constant space, and I account separately for the linear builder and returned string.

## 4. Step-by-Step Algorithm

1. Count each input character in a 128-entry array.
2. Scan all codes and pack the frequency and ASCII code of every positive count into a bounded array.
3. Sort the used portion of the key array.
4. Visit the used keys in reverse order, decoding the symbol and its frequency. Append the symbol the specified number of times.
5. Convert the builder to a String and return it.

## 5. Optimal Java Solution

```java
import java.util.Arrays;

class Solution {
    public String frequencySort(String s) {
        int[] frequency = new int[128];
        for (int i = 0; i < s.length(); i++) {
            frequency[s.charAt(i)]++;
        }

        int[] keys = new int[62];
        int distinct = 0;
        for (int code = 0; code < frequency.length; code++) {
            if (frequency[code] != 0) {
                keys[distinct++] = (frequency[code] << 7) | code;
            }
        }
        Arrays.sort(keys, 0, distinct);

        StringBuilder result = new StringBuilder(s.length());
        for (int i = distinct - 1; i >= 0; i--) {
            int key = keys[i];
            char symbol = (char) (key & 127);
            int count = key >>> 7;
            for (int copy = 0; copy < count; copy++) {
                result.append(symbol);
            }
        }
        return result.toString();
    }
}
```

### Code Explanation

Seven low bits cover any valid code. Frequency dominates every lower-bit tie, and the maximum packed value fits in an int. Only the keys actually filled are sorted.

## 6. Detailed Dry Run

### 6.1 Input

`s="AabbA0"`.

### 6.2 Initial State

The count pass obtains `0→1, A→2, a→1, b→2`. The sorted used keys are `[176,225,321,354]`.

### 6.3 Execution Trace

| Key | Decoded character | Frequency | Builder |
| --- | --- | --- | --- |
| 354 | b | 2 | bb |
| 321 | A | 2 | bbAA |
| 225 | a | 1 | bbAAa |
| 176 | 0 | 1 | bbAAa0 |

### 6.4 Final State and Output

Return `"bbAAa0"` with group sizes 2, 2, 1, and 1.

## 7. Correctness Reasoning

Counting registers each occurrence exactly once. Since the low bits cannot reach 128, increasing the frequency always increases the key regardless of the code. Reverse key order therefore gives descending frequency. Decoding and emitting each key's entire count ensures conservation of characters and contiguous groups.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Singleton | `"0"` | `"0"` | Minimum length. |
| Distinct case | `"Aabb"` | `"bbaA"` | Case remains significant. |
| Tied groups | `"cccaaa"` | `"cccaaa"` | Equal counts allow either complete group first. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Group-level ordering and a bounded alphabet favor sorting a compact set of frequency keys.

### 9.2 Problem-Solving Mental Model

Ask how many independent items actually need ordering. Every repeated letter belongs to the same group.

### 9.3 Key Insight to Remember

The sort has at most one key per symbol, even for half a million characters.

### 9.4 Common Mistakes and Pitfalls

Do not interleave equal-frequency groups, conflate case, or reverse the character counts along with order.

### 9.5 Interviewer Expectations

Explain the fixed alphabet, grouping rule, and encoding bounds. Include builder allocation in the space analysis.

### 9.6 Pattern Transfer

Top K Frequent Elements (347) also counts first and orders distinct keys, with a subset as output.

### 9.7 Memory Hook

Count all positions, sort only the character groups.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(n).** Count and emit n characters. Sorting a maximum of 62 encoded keys takes constant time under the alphabet restriction. Reading and writing the full answer requires linear work.

### 10.2 Space Complexity

**O(n) auxiliary.** StringBuilder holds the n output characters before copying them to the final immutable String. Counting and sorting state is O(1). **O(n) output.** The final string contains n characters.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(n) | Count and emit n characters. Sorting a maximum of 62 encoded keys takes constant time under the alphabet restriction. Reading and writing the full answer requires linear work. |
| Auxiliary Space | O(n) | StringBuilder holds the n output characters before copying them to the final immutable String. Counting and sorting state is O(1). |
| Output Space | O(n) | The final string contains n characters. |

## 11. Quick Revision Notes

- Pattern: direct-address frequency counting.
- Frequency is the major sort key.
- Emit complete groups; ties are free.
- Bounds: O(n) time, O(n) builder, O(1) sort state.
- Hook: sort groups, not positions.
- Time O(n). Auxiliary space O(n).
- Count all positions, sort only the character groups.

## 12. References

- [LeetCode 451 — Sort Characters By Frequency](https://leetcode.com/problems/sort-characters-by-frequency/description/)
- [Oracle Java 21 Arrays documentation](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/Arrays.html)
