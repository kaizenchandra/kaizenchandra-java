# LeetCode 455 — Assign Cookies

## 1. Problem Statement

Each child has a minimum acceptable cookie size. A child can receive at most one cookie, and each cookie can be assigned at most once. Return the maximum number of children whose assigned cookie meets or exceeds their requirement. This implementation may sort both input arrays in place.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 455 |
| Difficulty | Easy |
| Primary Pattern | Greedy Algorithms |
| Supporting Patterns | Radix sort, two pointers |
| Data Structures | Primitive sorting buffer, byte histogram |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/assign-cookies/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `g=[1,2,3], s=[1,1]` | `1` | Only the child requiring one can be satisfied. |
| `g=[1,2], s=[1,2,3]` | `2` | Match both children. |

### Constraints

- `1 ≤ g.length ≤ 30,000`, `0 ≤ s.length ≤ 30,000`; all requirements and cookie sizes are positive signed 32-bit integers.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

Give the smallest acceptable remaining cookie to the least demanding unsatisfied child. This preserves larger cookies for harder matches.

### 2.2 Pattern Recognition

The feasibility predicate is a scalar threshold, so sorting gives a monotone matching scan. Fixed-width nonnegative integer keys permit radix sorting under these bounds.

### 2.3 Optimal Strategy

Sort both arrays using four stable least-significant byte passes and a shared scratch buffer. Scan cookies smallest first. Skip cookies too small for the current least demanding child and otherwise match that child.

### 2.4 Why This Approach?

This greedy assignment maintains maximum achievable cardinality. Radix sorting reaches linear time in the fixed-width domain at the cost of a reusable linear scratch array.

## 3. Interview Explanation

I would process children from least to most demanding and cookies from smallest to largest. If the current cookie is too small for the least demanding remaining child, it cannot serve anyone remaining. Otherwise I assign it to that child. This is safe because an optimal plan using a larger cookie for this child can trade assignments with the smaller cookie without making anyone harder to satisfy. The ordering step can use a radix sort because sizes and requirements are fixed-width positive integers. I count and stably scatter on each byte, from least to most significant, reusing one buffer across both arrays. The matching scan then needs one child index. Sorting and matching take linear time for 32-bit inputs and the scratch buffer uses linear space.

## 4. Step-by-Step Algorithm

1. Return zero if no cookie is available. Allocate a shared scratch buffer and a 256-entry count table.
2. For each array, iterate over bytes from least to most significant. Count digits and turn the counts into starting offsets.
3. Stably scatter elements by those offsets and swap source and destination arrays. Four passes place the sorted result in the original array.
4. Visit cookies in increasing order and advance the next child only for a sufficient cookie. Return the number of children matched.

## 5. Optimal Java Solution

```java
import java.util.Arrays;

class Solution {
    public int findContentChildren(int[] g, int[] s) {
        if (s.length == 0) {
            return 0;
        }
        int[] buffer = new int[Math.max(g.length, s.length)];
        int[] count = new int[256];
        radixSort(g, buffer, count);
        radixSort(s, buffer, count);

        int child = 0;
        for (int cookie : s) {
            if (cookie >= g[child] && ++child == g.length) {
                break;
            }
        }
        return child;
    }

    private void radixSort(int[] values, int[] buffer, int[] count) {
        int[] source = values;
        int[] target = buffer;
        for (int shift = 0; shift < Integer.SIZE; shift += 8) {
            Arrays.fill(count, 0);
            for (int i = 0; i < values.length; i++) {
                count[(source[i] >>> shift) & 255]++;
            }

            int offset = 0;
            for (int digit = 0; digit < count.length; digit++) {
                int frequency = count[digit];
                count[digit] = offset;
                offset += frequency;
            }
            for (int i = 0; i < values.length; i++) {
                int value = source[i];
                int digit = (value >>> shift) & 255;
                target[count[digit]++] = value;
            }

            int[] swap = source;
            source = target;
            target = swap;
        }
    }
}
```

### Code Explanation

Unsigned right shifts and masking extract numeric bytes. Later passes preserve order among equal high bytes, and the final pass returns data to the original array because the number of passes is even.

## 6. Detailed Dry Run

### 6.1 Input

`g=[257,1,256], s=[256,1,258]`.

### 6.2 Initial State

Allocate scratch for three ints. Both arrays start unsorted.

### 6.3 Execution Trace

| Phase | Child order | Cookie order | Matching state |
| --- | --- | --- | --- |
| After low-byte pass | [256,257,1] | [256,1,258] | No matches yet |
| After next byte | [1,256,257] | [1,256,258] | No matches yet |
| After both higher bytes | [1,256,257] | [1,256,258] | Sorted |
| Scan 1,256,258 | Needs 1,256,257 in that order | Each sufficient | Match counts 1,2,3 |

### 6.4 Final State and Output

Return 3.

## 7. Correctness Reasoning

A stable byte pass orders by the processed byte without disrupting the accumulated order for lower bytes. Four passes therefore sort all positive int values. During matching, an insufficient smallest cookie cannot satisfy any remaining child. If the smallest cookie fits the least demanding child, take an optimal remaining assignment. If both are matched elsewhere, swap their partners: the child gets this cookie, and its former larger cookie can satisfy whoever originally received this cookie. If either is unmatched, reassign the matched partner or add the pair when both were unmatched. There is an optimum containing the greedy pair, so induction proves maximality.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| No cookies | `[1,2], []` | `0` | Early return. |
| Duplicates | `[1,2,3], [1,1]` | `1` | Each cookie used once. |
| Signed maximum | `[2147483647], [2147483647]` | `1` | Full width supported. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

For one-sided threshold matching, small usable resources should be spent on the easiest remaining requests.

### 9.2 Problem-Solving Mental Model

Use sorted order to turn an insufficient resource into a permanent rejection, then prove the matching choice by exchange.

### 9.3 Key Insight to Remember

The smallest sufficient cookie leaves all larger options available for the remaining children.

### 9.4 Common Mistakes and Pitfalls

Advance the child only after a successful match. Keep each radix pass stable and include all four bytes.

### 9.5 Interviewer Expectations

Prove the greedy exchange and state that linear sorting depends on fixed-width integer keys.

### 9.6 Pattern Transfer

Non-overlapping Intervals (435) likewise uses an exchange to choose the option that constrains the remaining schedule least.

### 9.7 Memory Hook

Feed the easiest child with the smallest cookie that fits.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(g+s).** With g children and s cookies, four byte passes per nonempty array plus a sorted scan are linear for Java's fixed 32-bit values. Histogram size 256 is constant. Reading both inputs is necessary in the worst case.

### 10.2 Space Complexity

**O(max(g,s)) auxiliary.** A scratch buffer sized to the larger input is reused, plus a 256-counter array. **O(1) output.** Return one count.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(g+s) | With g children and s cookies, four byte passes per nonempty array plus a sorted scan are linear for Java's fixed 32-bit values. Histogram size 256 is constant. Reading both inputs is necessary in the worst case. |
| Auxiliary Space | O(max(g,s)) | A scratch buffer sized to the larger input is reused, plus a 256-counter array. |
| Output Space | O(1) | Return one count. |

## 11. Quick Revision Notes

- Pattern is sorted greedy matching.
- Radix passes use a fixed-width key and a shared scratch array.
- Time O(g+s). Auxiliary space O(max(g,s)).
- Feed the easiest child with the smallest cookie that fits.

## 12. References

- [LeetCode 455 — Assign Cookies](https://leetcode.com/problems/assign-cookies/description/)
