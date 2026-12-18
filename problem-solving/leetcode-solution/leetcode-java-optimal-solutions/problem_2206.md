# LeetCode 2206 — Divide Array Into Equal Pairs

## 1. Problem Statement

Partition the 2n positions of nums into n disjoint pairs, where the two values in each pair are equal. Return whether such a partition exists. The input is unchanged.

### Problem Information

| Attribute | Details |
| --- | --- |
| LeetCode Number | 2206 |
| Difficulty | Easy |
| Primary Pattern | Bit Manipulation |
| Supporting Patterns | Frequency parity, direct addressing |
| Data Structures | Eight-word parity bitset |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/divide-array-into-equal-pairs/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| [3,2,3,2,2,2] | true | Two 3s and four 2s can all be paired. |
| [1,2,3,4] | false | Each of four labels occurs only once. |

### Constraints

- 1 ≤ n ≤ 500 and nums.length=2n.
- Every value lies in [1,500], making the parity of each label addressable by one bit.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

Pairing succeeds exactly when every value has even frequency. A bit toggle records even versus odd without needing the full count.

### 2.2 Pattern Recognition

Every operation consumes two identical values, making parity the only relevant invariant for each label. The bounded label range permits a compact bitset.

### 2.3 Optimal Strategy

Toggle the bit corresponding to each encountered value. At the end, return false if any bitset word is nonzero, since it contains an odd-frequency label.

### 2.4 Why This Approach?

The method stores one bit per possible value and does one constant-time update per array entry.

## 3. Interview Explanation

I would reason separately about each value. Every pair uses exactly two occurrences of the same value, so an odd count makes pairing impossible. If every count is even, I can pair occurrences independently within each value and use all positions. I only need to remember parity, so I represent each permitted label with one bit. Seeing a label toggles its bit, starting from zero. After the scan, all words in the bitset must be zero for the array to be partitionable. The value bound of five hundred fits in eight machine words, and I select the word and bit using shifts and a mask. This takes linear time in the number of positions with fixed extra storage.

## 4. Step-by-Step Algorithm

1. Allocate eight zeroed long words.
2. For each value, identify its word by dividing by 64 and its bit by taking the lowest six bits.
3. Toggle that bit using XOR with a one-bit long mask.
4. Scan the bitset words and return false on a nonzero word. Return true otherwise.

## 5. Optimal Java Solution

```java
class Solution {
    public boolean divideArray(int[] nums) {
        long[] parity = new long[8];
        for (int value : nums) {
            parity[value >>> 6] ^= 1L << (value & 63);
        }
        for (long word : parity) {
            if (word != 0) {
                return false;
            }
        }
        return true;
    }
}
```

### Code Explanation

Unsigned shift by six selects the word, and value & 63 selects its bit. The shift starts from 1L so bit positions through 63 are represented correctly.

## 6. Detailed Dry Run

### 6.1 Input

nums=[3,2,3,2,2,2].

### 6.2 Initial State

All bits start clear.

### 6.3 Execution Trace

| Value seen | Affected label | Labels with odd counts after toggle |
| --- | --- | --- |
| 3 | 3 | {3} |
| 2 | 2 | {2,3} |
| 3 | 3 | {2} |
| 2 | 2 | Empty |
| 2 | 2 | {2} |
| 2 | 2 | Empty |

### 6.4 Final State and Output

Return true because every stored parity is even.

## 7. Correctness Reasoning

Each label starts with zero occurrences and a clear bit. Toggling on every occurrence makes its bit equal to the count modulo two, independent of other labels. If a valid partition exists each label is used in equal-value pairs, so every parity is zero. Conversely when all label counts are even, grouping each label's occurrences into arbitrary pairs consumes all positions. Therefore the all-zero state exactly characterizes feasibility.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Equal pair | [500,500] | true | Highest permitted label. |
| Unequal pair | [1,2] | false | Even overall length does not guarantee even group counts. |
| Repeated pairs | [3,2,3,2,2,2] | true | Four occurrences of one value. |
| Word boundaries | [63,64,63,64] | true | Neighboring values map to different words. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Look for pairing by equal value and a small bounded label domain.

### 9.2 Problem-Solving Mental Model

Check the conservation rule separately for each value. Store only its count modulo the number consumed together.

### 9.3 Key Insight to Remember

One odd-valued frequency is enough to make a complete pairing impossible.

### 9.4 Common Mistakes and Pitfalls

Do not XOR numeric labels directly, because different labels can cancel each other's codes. Toggle independent label bits.

### 9.5 Interviewer Expectations

Prove necessity and sufficiency and explain bit addressing across word boundaries.

### 9.6 Pattern Transfer

Parity bitsets also track labels with odd counts for cancellation or palindromic rearrangement checks.

### 9.7 Memory Hook

Toggle each label's bit and require every bit to clear.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**Θ(n+U/64).** Toggle one bit per input value and scan the U=501-address label mask in 64-bit words.

### 10.2 Space Complexity

**O(U/64) auxiliary.** Eight long words cover bits 0 through 500, a fixed bound. **O(1) output.** Return whether all occurrences can be paired.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
| --- | --- | --- |
| Time Complexity | Θ(n+U/64) | Toggle one bit per input value and scan the U=501-address label mask in 64-bit words. |
| Auxiliary Space | O(U/64) | Eight long words cover bits 0 through 500, a fixed bound. |
| Output Space | O(1) | Return whether all occurrences can be paired. |

## 11. Quick Revision Notes

- Pattern: per-label frequency parity.
- Equal pairs consume counts two at a time.
- Bit rows compact the fixed value domain.
- Θ(n+U/64) time, O(U/64) auxiliary space.
- Toggle each label's bit and require every bit to clear.

## 12. References

- [LeetCode 2206 — Divide Array Into Equal Pairs](https://leetcode.com/problems/divide-array-into-equal-pairs/description/)
