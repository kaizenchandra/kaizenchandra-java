# LeetCode 165 — Compare Version Numbers

## 1. Problem Statement

Compare two valid version strings made of dot-separated decimal revisions. Compare corresponding revisions as integers, ignoring leading zeros. Missing trailing revisions count as zero. Return −1, zero, or one according to which version is earlier, equal, or later.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 165 |
| Difficulty | Medium |
| Primary Pattern | Two Pointers |
| Supporting Patterns | Streaming numeric token comparison |
| Data Structures | Two indices and revision accumulators |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/compare-version-numbers/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `"1.01", "1.001"` | `0` | Both second revisions have value one. |
| `"1.2", "1.10"` | `-1` | Compare 2 and 10 numerically. |

### Constraints

- Both string lengths are from 1 through 500, containing digits and dots only.
- Strings are valid and every numeric revision fits a signed 32-bit integer.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

Version order is lexicographic across numeric revisions, not characters. The first differing revision determines the result.

### 2.2 Pattern Recognition

Leading zeros and trailing empty-equivalent fields suggest numeric token processing. Cursor parsing avoids split arrays and substrings.

### 2.3 Optimal Strategy

Parse one revision from each version, or use zero if a version is exhausted. Compare, return on a difference, and otherwise advance past any separating dots.

### 2.4 Why This Approach?

Streaming consumes each character once, uses constant state, and naturally handles implicit trailing zeros.

## 3. Interview Explanation

I would compare the version numbers one revision at a time. I keep an index for each string, read digits up to the next dot, and accumulate the corresponding integer. Leading zeros do not affect that value. When one string has no remaining revision, I use zero for that side and keep reading the other. If the two numbers differ, I can return immediately because later revisions cannot outweigh an earlier difference. Otherwise I skip the dots for the next iteration. The statement guarantees each revision fits a signed int, and the intermediate parsed prefixes are no larger than the final value. This reads each character at most once and does not allocate arrays of tokens.

## 4. Step-by-Step Algorithm

1. Set both cursors to the beginning.
2. While at least one string has remaining content, accumulate its next numeric revision until a dot or the end. Use zero for the exhausted side.
3. If the revision values differ, return their comparison sign.
4. Otherwise skip a delimiter on each side when present.
5. Return zero when both inputs are exhausted.

## 5. Optimal Java Solution

```java
class Solution {
    public int compareVersion(String version1, String version2) {
        int left = 0;
        int right = 0;
        while (left < version1.length() || right < version2.length()) {
            int a = 0;
            int b = 0;
            while (left < version1.length() && version1.charAt(left) != '.') {
                a = a * 10 + (version1.charAt(left++) - '0');
            }
            while (right < version2.length() && version2.charAt(right) != '.') {
                b = b * 10 + (version2.charAt(right++) - '0');
            }
            if (a != b) {
                return Integer.compare(a, b);
            }
            if (left < version1.length()) {
                left++;
            }
            if (right < version2.length()) {
                right++;
            }
        }
        return 0;
    }
}
```

### Code Explanation

The loop permits one input to reach its end earlier. Revision variables are reset each round, which makes an absent revision zero. Integer.compare returns exactly the required sign.

## 6. Detailed Dry Run

### 6.1 Input

`version1="1.002.0", version2="1.2.0.3"`.

### 6.2 Initial State

Both indices are zero and no revision has been processed.

### 6.3 Execution Trace

| Revision | Left token | Right token | Values | Outcome |
| --- | --- | --- | --- | --- |
| 1 | 1 | 1 | 1,1 | Continue |
| 2 | 002 | 2 | 2,2 | Continue |
| 3 | 0 | 0 | 0,0 | Continue |
| 4 | Absent | 3 | 0,3 | Return −1 |

### 6.4 Final State and Output

Return −1.

## 7. Correctness Reasoning

Each parser reads all and only the digits of the next revision, producing its integer value. Its zero initial value supplies the absent-revision rule. Before each round all previous revision values are equal. Therefore the first unequal pair determines the required ordering, and no unequal pair by exhaustion means equality.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Trailing zeros | `"1.0.0","1"` | `0` | Implicit trailing zero. |
| Trailing nonzero | `"1","1.0.1"` | `-1` | Continue after one side ends. |
| Largest revision | `"2147483647","2147483646"` | `1` | Parse and compare safely. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Numeric token boundaries matter more than lexical character order.

### 9.2 Problem-Solving Mental Model

Compare equivalent normalized token values in order and stop at the first difference.

### 9.3 Key Insight to Remember

An exhausted input contributes zero rather than ending the comparison immediately.

### 9.4 Common Mistakes and Pitfalls

Ignore leading zeros by numeric accumulation and keep processing when only one input is exhausted.

### 9.5 Interviewer Expectations

Explain delimiter handling and why integer accumulation is safe.

### 9.6 Pattern Transfer

Decode String (394) also parses embedded decimal tokens with advancing indices.

### 9.7 Memory Hook

Read one numeric revision on each side and compare.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(m+n).** Each character in versions of lengths m and n is parsed at most once, with possible early return.

### 10.2 Space Complexity

**O(1) auxiliary.** Use constant state instead of allocating token arrays. **O(1) output.** Return −1, zero, or one.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(m+n) | Each character in versions of lengths m and n is parsed at most once, with possible early return. |
| Auxiliary Space | O(1) | Use constant state instead of allocating token arrays. |
| Output Space | O(1) | Return −1, zero, or one. |

## 11. Quick Revision Notes

- Pattern is token-wise two-cursor comparison.
- Treat omitted remaining revisions as zero.
- Time O(m+n). Auxiliary space O(1).
- Read one numeric revision on each side and compare.

## 12. References

- [LeetCode 165 — Compare Version Numbers](https://leetcode.com/problems/compare-version-numbers/description/)
