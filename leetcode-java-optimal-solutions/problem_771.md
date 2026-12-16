# LeetCode 771 — Jewels and Stones

## 1. Problem Statement

The characters in jewels are distinct jewel types, and the characters in stones are individual stones. Count how many stones have a type listed in jewels. Type matching is case sensitive and repeated stones are counted separately.

### Problem Information

| Attribute | Details |
| --- | --- |
| LeetCode Number | 771 |
| Difficulty | Easy |
| Primary Pattern | Bit Manipulation |
| Supporting Patterns | Direct membership, fixed alphabet |
| Data Structures | 64-bit membership mask |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/jewels-and-stones/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| jewels = "aA", stones = "aAAbbbb" | 3 | a and both occurrences of A are jewels. |
| jewels = "z", stones = "ZZ" | 0 | Lowercase z differs from uppercase Z. |

### Constraints

- 1 ≤ jewels.length, stones.length ≤ 50. Both strings consist only of English letters and jewel characters are unique.
- The character offsets from 'A' are in [0,57] and fit in a 64-bit mask.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

The same membership predicate is applied to each stone. Mark jewel types once, then test each stone independently.

### 2.2 Pattern Recognition

The alphabet is fixed, case-sensitive, and small enough to encode in a single word, making a bit mask a compact membership set.

### 2.3 Optimal Strategy

For every jewel set the bit at its character offset from A. For every stone check its corresponding bit and increment the answer when set.

### 2.4 Why This Approach?

One shift and one bitwise membership test replace an inner search over jewel types and require no array or hash table.

## 3. Interview Explanation

I would store the permitted jewel types in a membership set and scan the stones once. Because the inputs only contain uppercase and lowercase English letters, a single long can represent that set. I use each character's offset from uppercase A as its bit number. Uppercase and lowercase have different offsets, so the representation preserves case automatically. For each jewel I set the appropriate bit, and for each stone I test whether its bit is already set. I increment the result for every successful test, including repeated stones. I use a long literal for the shift because lowercase offsets can exceed thirty-one. The two scans take linear time in the input strings and the mask uses constant space.

## 4. Step-by-Step Algorithm

1. Initialize a long mask to zero.
2. For every jewel character, compute its offset from A and set its bit.
3. For each stone character, test that same bit position in the mask.
4. Increment the match count when the bit is set. Return the count.

## 5. Optimal Java Solution

```java
class Solution {
    public int numJewelsInStones(String jewels, String stones) {
        long types = 0;
        for (int i = 0; i < jewels.length(); i++) {
            types |= 1L << (jewels.charAt(i) - 'A');
        }
        int count = 0;
        for (int i = 0; i < stones.length(); i++) {
            if ((types & (1L << (stones.charAt(i) - 'A'))) != 0) {
                count++;
            }
        }
        return count;
    }
}
```

### Code Explanation

The largest lowercase offset is 57. Using 1L rather than 1 ensures the left shift uses the Java long shift width.

## 6. Detailed Dry Run

### 6.1 Input

jewels = "aA", stones = "aAAb".

### 6.2 Initial State

After building the mask, bits 32 and 0 are set. The stone count starts at zero.

### 6.3 Execution Trace

| Stone | Bit offset | Set? | Count after |
| --- | --- | --- | --- |
| a | 32 | Yes | 1 |
| A | 0 | Yes | 2 |
| A | 0 | Yes | 3 |
| b | 33 | No | 3 |

### 6.4 Final State and Output

Return 3.

## 7. Correctness Reasoning

The jewel loop sets exactly the bits associated with the supplied types. Character offsets are distinct within the allowed alphabet, so a stone's test returns true exactly when its type occurs in jewels. Summing the successful tests across stone positions counts every qualifying stone once.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Case mismatch | "z", "ZZ" | 0 | Uppercase and lowercase differ. |
| All matching | "A", "AAAA" | 4 | Repeated stones count individually. |
| Highest offset | "z", "zZz" | 2 | Bit 57 uses long arithmetic. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Look for repeated membership queries over a fixed alphabet.

### 9.2 Problem-Solving Mental Model

Assign one independent membership bit to every permitted type and test it without changing case.

### 9.3 Key Insight to Remember

Case-sensitive ASCII letter offsets fit within one long even with gaps.

### 9.4 Common Mistakes and Pitfalls

Use a long shift and count occurrences rather than distinct matches.

### 9.5 Interviewer Expectations

Explain the injective bit mapping and show that case remains distinct.

### 9.6 Pattern Transfer

The same compact set representation works for other fixed alphabets with at most 64 types.

### 9.7 Memory Hook

Mark the jewel bits and count stones whose bits are set.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**Θ(j+s).** Read j jewel characters to build the mask and s stone characters to count matches.

### 10.2 Space Complexity

**O(1) auxiliary.** One long covers the case-sensitive alphabet. **O(1) output.** Return the number of stone entries that match.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
| --- | --- | --- |
| Time Complexity | Θ(j+s) | Read j jewel characters to build the mask and s stone characters to count matches. |
| Auxiliary Space | O(1) | One long covers the case-sensitive alphabet. |
| Output Space | O(1) | Return the number of stone entries that match. |

## 11. Quick Revision Notes

- Pattern: fixed-width membership bitset.
- Preserve case through distinct offsets.
- Cast the shift base to long.
- Θ(j+s) time, O(1) auxiliary space.
- Mark the jewel bits and count stones whose bits are set.

## 12. References

- [LeetCode 771 — Jewels and Stones](https://leetcode.com/problems/jewels-and-stones/description/)
