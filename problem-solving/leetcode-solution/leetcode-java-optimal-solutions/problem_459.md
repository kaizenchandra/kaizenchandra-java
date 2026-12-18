# LeetCode 459 — Repeated Substring Pattern

## 1. Problem Statement

Determine whether the nonempty string s can be formed from two or more consecutive copies of one shorter nonempty substring. Return a boolean.

### Problem Information

| Attribute | Details |
| --- | --- |
| LeetCode Number | 459 |
| Difficulty | Easy |
| Primary Pattern | KMP Algorithm |
| Supporting Patterns | Cyclic rotations, prefix function |
| Data Structures | Primitive prefix-match table |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/repeated-substring-pattern/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| "abab" | true | Two copies of ab form the input. |
| "aba" | false | There is no exact repeated block covering it. |

### Constraints

- 1 ≤ s.length ≤ 10,000. Only lowercase English letters occur.
- Matching the input against its shifted rotations allows a linear deterministic test.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

If s repeats a shorter block, rotating the string by that block length gives the same string. Conversely, invariance under a nontrivial rotation makes s repeat at a period equal to the gcd of the string length and rotation amount.

### 2.2 Pattern Recognition

Exact repetition means an aligned rotation matches the entire original string. All proper rotations appear as length-n slices of a virtual doubled string.

### 2.3 Optimal Strategy

Build the prefix function for s and use KMP to search for s in the conceptual doubled string with its first and last characters removed. Generate its characters using s.charAt(index%n), avoiding copying the doubled text.

### 2.4 Why This Approach?

The range excludes the trivial starts at zero and n but includes every nontrivial rotation. KMP finds a full exact match without testing all rotations separately.

## 3. Interview Explanation

I would use rotations to test repetition. If a string repeats a block of length p, rotating it by p characters leaves it unchanged. Conversely, if a nonzero rotation by p leaves it unchanged, every position agrees with the position p steps farther around the string. These steps connect each residue class modulo the greatest common divisor of p and the length, so the string repeats a proper block. To find any such rotation, I search for the original string in two copies joined together, excluding the first and last characters. That excludes the two trivial copies. I use KMP for linear matching, and I generate each doubled-text character by indexing modulo the original length, so I only allocate the prefix table.

## 4. Step-by-Step Algorithm

1. Compute the longest proper prefix that is also a suffix for each prefix of s.
2. Initialize the matched prefix length to zero.
3. Iterate virtual doubled-string indices from 1 through 2n−2, translating them modulo n.
4. Try to extend the match, falling back via the prefix table on mismatches.
5. Return true on a full length-n match or false if the virtual scan is exhausted.

## 5. Optimal Java Solution

```java
class Solution {
    public boolean repeatedSubstringPattern(String s) {
        int length = s.length();
        int[] prefix = new int[length];
        for (int i = 1; i < length; i++) {
            prefix[i] = extend(s, prefix, prefix[i - 1], s.charAt(i));
        }

        int matched = 0;
        for (int i = 1; i < 2 * length - 1; i++) {
            matched = extend(s, prefix, matched, s.charAt(i % length));
            if (matched == length) {
                return true;
            }
        }
        return false;
    }

    private int extend(String s, int[] prefix, int matched, char next) {
        while (matched > 0 && s.charAt(matched) != next) {
            matched = prefix[matched - 1];
        }
        return s.charAt(matched) == next ? matched + 1 : matched;
    }
}
```

### Code Explanation

The shared extend method follows border links and tests the next character once the match is compatible. On a full match the search returns immediately, avoiding an out-of-range pattern index.

## 6. Detailed Dry Run

### 6.1 Input

s = "abab".

### 6.2 Initial State

The prefix table is [0,0,1,2]. The search starts at position 1 in the virtual string abab abab, ignoring the illustrative separator.

### 6.3 Execution Trace

| Virtual index | Character | Match length after | Decision |
| --- | --- | --- | --- |
| 1 | b | 0 | Continue |
| 2 | a | 1 | Continue |
| 3 | b | 2 | Continue |
| 4 | a | 3 | Continue |
| 5 | b | 4 | Full match, start at index 2 |

### 6.4 Final State and Output

Return true. The nontrivial rotation by two characters leaves the string unchanged.

## 7. Correctness Reasoning

If the input repeats a block of length p<n, the rotation starting at p equals s. Conversely, when a proper rotation by p equals s, every index matches its translate by p modulo n. Those translations visit exactly the indices with the same residue modulo g=gcd(n,p), so s is copies of its length-g prefix and g<n. Proper rotations are exactly the length-n slices starting from 1 through n−1, all contained in the scanned range. KMP's matched state represents the longest prefix of s that is a suffix of the virtual text seen so far, so the search finds a full match exactly when one of these rotations equals s.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Singleton | "a" | false | No proper rotation. |
| All same | "aaaa" | true | A one-letter block repeats. |
| Border only | "aba" | false | A partial border does not fill the string. |
| Longer block | "abcabcabcabc" | true | Rotation by three works. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Look for repetition of a block without leftovers and consider whether cyclic shift invariance exposes it.

### 9.2 Problem-Solving Mental Model

Translate repeated structure to a full match under a nontrivial rotation, then search all rotations together.

### 9.3 Key Insight to Remember

A proper rotation match is equivalent to repetition, via gcd of the shift and length.

### 9.4 Common Mistakes and Pitfalls

Exclude starts zero and n and require a full match, not merely a nonempty border.

### 9.5 Interviewer Expectations

Give both directions of the rotation argument and state how virtual indexing avoids materializing doubled text.

### 9.6 Pattern Transfer

Searching in a doubled sequence is also useful for checking whether two strings are cyclic rotations of each other.

### 9.7 Memory Hook

A repeat matches one of its own proper rotations.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**Θ(n).** Build the n-character prefix table and process a virtual text of length 2n−2, with amortized constant KMP work per position.

### 10.2 Space Complexity

**O(n) auxiliary.** Store one prefix function, without allocating the doubled string. **O(1) output.** Return whether a repetition exists.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
| --- | --- | --- |
| Time Complexity | Θ(n) | Build the n-character prefix table and process a virtual text of length 2n−2, with amortized constant KMP work per position. |
| Auxiliary Space | O(n) | Store one prefix function, without allocating the doubled string. |
| Output Space | O(1) | Return whether a repetition exists. |

## 11. Quick Revision Notes

- Pattern: KMP over the nontrivial rotation range.
- Prefix links preserve partial matches after a mismatch.
- The virtual text excludes both original copy endpoints.
- Θ(n) time, O(n) auxiliary space.
- A repeat matches one of its own proper rotations.

## 12. References

- [LeetCode 459 — Repeated Substring Pattern](https://leetcode.com/problems/repeated-substring-pattern/description/)
