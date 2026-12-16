# LeetCode 1071 — Greatest Common Divisor of Strings

## 1. Problem Statement

A string t divides s if repeating t a positive number of times produces s exactly. Given two nonempty strings, return the longest string that divides both, or the empty string when none exists.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 1071 |
| Difficulty | Easy |
| Primary Pattern | Mathematics and Number Theory |
| Supporting Patterns | String periodicity, Euclidean algorithm |
| Data Structures | Scalar indices |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/greatest-common-divisor-of-strings/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `"ABCABC", "ABC"` | `"ABC"` | Each is a whole number of copies. |
| `"LEET", "CODE"` | `""` | They have no common repeated block. |

### Constraints

- Both lengths lie from 1 through 1000. Only uppercase English letters appear.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

Two strings can share a generating block exactly when concatenating them in either order gives the same sequence. Then the gcd of their lengths is the largest feasible common block length.

### 2.2 Pattern Recognition

The word “divides” refers to repetition. Concatenation commutation checks common periodicity, and Euclid identifies the maximal compatible length.

### 2.3 Optimal Strategy

Compare characters of the virtual strings `str1+str2` and `str2+str1` without allocating either. If equal, compute the gcd of the lengths and return that prefix of str1.

### 2.4 Why This Approach?

The comparison checks compatibility in O(m+n) time and constant working space. The proof by prefix cancellation guarantees that this gcd prefix divides both strings.

## 3. Interview Explanation

I would first test whether the strings commute when concatenated. If they are both powers of the same block, either order obviously gives the same total repetition. The converse comes from cancellation: if the longer string begins with the shorter one, remove that common prefix and repeat the commutation argument on the remaining suffix and the shorter string. That follows the same length reduction as Euclid's algorithm. So if the concatenations agree, the largest common repeating block is the prefix whose length is the gcd of the two lengths. I compare the two concatenation orders by index rather than building them, then compute the gcd and return that prefix. The scan is linear and the extra space, aside from the result, is constant.

## 4. Step-by-Step Algorithm

1. Walk each virtual concatenation index from zero through total length minus one.
2. Read the character at that position in both orders using the corresponding string boundary.
3. Return an empty string on mismatch.
4. Otherwise run Euclid on the two lengths and return the prefix of that length.

## 5. Optimal Java Solution

```java
class Solution {
    public String gcdOfStrings(String str1, String str2) {
        int m = str1.length();
        int n = str2.length();
        for (int i = 0; i < m + n; i++) {
            char forward = i < m ? str1.charAt(i) : str2.charAt(i - m);
            char reverse = i < n ? str2.charAt(i) : str1.charAt(i - n);
            if (forward != reverse) {
                return "";
            }
        }

        int a = m;
        int b = n;
        while (b != 0) {
            int remainder = a % b;
            a = b;
            b = remainder;
        }
        return str1.substring(0, a);
    }
}
```

### Code Explanation

The virtual sequences break at different boundaries, m for str1+str2 and n for the reverse order. They share the same total length, so both accesses remain in range.

## 6. Detailed Dry Run

### 6.1 Input

`str1="ABABAB", str2="ABAB"`.

### 6.2 Initial State

The virtual sequences each have length 10.

### 6.3 Execution Trace

| Stage | State | Outcome |
| --- | --- | --- |
| Compare virtual concatenations | Both spell ABABABABAB | All ten positions agree |
| Euclid | (6,4) | (4,2) |
| Euclid | (4,2) | (2,0) |
| Prefix | First 2 characters of str1 | AB |

### 6.4 Final State and Output

Return `"AB"`.

## 7. Correctness Reasoning

A common divisor implies both concatenation orders repeat the same block. Conversely, suppose AB=BA and A is at least as long as B. Then B is a prefix of A, so write A=BX. Left-cancel B to obtain XB=BX. Repeating cancellation reduces the combined lengths until one remainder is empty, at which point the other string divides both under reversing the reductions. Its length is gcd(m,n) by Euclid. A longer candidate cannot divide both lengths. As any divisor must be a prefix of A, returning the gcd prefix is correct.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Equal strings | `"ABC","ABC"` | `"ABC"` | Entire strings divide both. |
| Mismatch | `"LEET","CODE"` | `""` | Reject even though length gcd exists. |
| Smaller period | `"ABABAB","ABAB"` | `"AB"` | Length gcd two. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

A shared repeating pattern implies a concatenation-order invariant.

### 9.2 Problem-Solving Mental Model

Verify compatibility first, then use gcd to identify the greatest shared length.

### 9.3 Key Insight to Remember

Word cancellation mirrors Euclidean reduction on lengths.

### 9.4 Common Mistakes and Pitfalls

Do not infer compatibility from the gcd alone or allocate temporary giant strings unnecessarily.

### 9.5 Interviewer Expectations

Prove the commutation criterion both directions.

### 9.6 Pattern Transfer

Repeated Substring Pattern (459) also reasons about periodic string structure.

### 9.7 Memory Hook

Compare virtual concatenations, then take the gcd prefix.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(m+n).** Simulate at most m+n character comparisons between the two concatenation orders, then compute gcd in logarithmic arithmetic steps and copy the answer.

### 10.2 Space Complexity

**O(1) auxiliary.** No concatenations are allocated. Only indices and length values are kept. **O(g) output.** Return a prefix of length g=gcd(m,n) when a common divisor exists.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(m+n) | Simulate at most m+n character comparisons between the two concatenation orders, then compute gcd in logarithmic arithmetic steps and copy the answer. |
| Auxiliary Space | O(1) | No concatenations are allocated. Only indices and length values are kept. |
| Output Space | O(g) | Return a prefix of length g=gcd(m,n) when a common divisor exists. |

## 11. Quick Revision Notes

- Pattern is commutation plus Euclid.
- A common length only helps after characters agree in both concatenation orders.
- Time O(m+n). Auxiliary space O(1).
- Compare virtual concatenations, then take the gcd prefix.

## 12. References

- [LeetCode 1071 — Greatest Common Divisor of Strings](https://leetcode.com/problems/greatest-common-divisor-of-strings/description/)
