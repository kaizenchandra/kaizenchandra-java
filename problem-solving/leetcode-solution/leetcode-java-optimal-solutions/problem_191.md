# LeetCode 191 — Number of 1 Bits

## 1. Problem Statement

Return the number of one bits in the binary representation of a positive integer n. This count is also called its Hamming weight.

### Problem Information

| Attribute | Details |
| --- | --- |
| LeetCode Number | 191 |
| Difficulty | Easy |
| Primary Pattern | Bit Manipulation |
| Supporting Patterns | Parallel bit-field sums |
| Data Structures | One 32-bit integer |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/number-of-1-bits/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| n = 11 | 3 | Binary 1011 has three ones. |
| n = 128 | 1 | A power of two has one set bit. |

### Constraints

- 1 ≤ n ≤ 2³¹−1.
- A Java int has exactly 32 bits, including the leading zero for permitted positive inputs.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

Adjacent bit fields can hold counts for progressively larger groups. Compute counts for pairs, combine them into nibbles and bytes, then add the byte counts into the lowest field.

### 2.2 Pattern Recognition

The task is a reduction over a fixed-width machine word. Bitwise masks can isolate fields so the arithmetic performs several independent additions in parallel.

### 2.3 Optimal Strategy

Replace each pair with its bit count using subtraction of the shifted high bit. Combine neighboring pairs with the nibble mask, then sum neighboring nibbles and keep one byte count per byte. Fold the byte counts with shifts by eight and sixteen, and return the lowest six bits.

### 2.4 Why This Approach?

The number of operations is independent of the input's set-bit density and there is no data-dependent loop. Six low bits can hold any count for a 32-bit word.

## 3. Interview Explanation

I would count groups of bits in parallel inside one integer. First I replace each pair of bits with its count. If the bits are high and low, the pair's numeric value is twice high plus low, so subtracting high leaves the desired count. Then I use masks and shifts to combine pairs into groups of four and those into groups of eight. The masks keep the additions inside their numeric fields. Once each byte holds the number of original ones in its group, I add shifted byte groups by eight and then by sixteen. The low byte now holds the whole count, and six bits are enough to represent it. The word width is fixed, so this uses constant time and space.

## 4. Step-by-Step Algorithm

1. Subtract the shifted-and-masked high bit from every two-bit field.
2. Isolate and add neighboring fields into four-bit counts.
3. Add the shifted nibble counts and mask off the low nibble in each byte.
4. Add a shift by eight bits and then a shift by sixteen bits to fold all byte counts into the lowest byte.
5. Mask to the lowest six bits and return them.

## 5. Optimal Java Solution

```java
class Solution {
    public int hammingWeight(int n) {
        n -= (n >>> 1) & 0x55555555;
        n = (n & 0x33333333) + ((n >>> 2) & 0x33333333);
        n = (n + (n >>> 4)) & 0x0F0F0F0F;
        n += n >>> 8;
        n += n >>> 16;
        return n & 0x3F;
    }
}
```

### Code Explanation

Logical right shifts use zero fill. The 0x55555555, 0x33333333, and 0x0F0F0F0F masks isolate groups after each stage. Later additions cannot carry into a neighboring byte because no involved total exceeds 32.

## 6. Detailed Dry Run

### 6.1 Input

n = 0x0000F0B5.

### 6.2 Initial State

The two nonzero bytes are F0 and B5, with four and five ones respectively.

### 6.3 Execution Trace

| Stage | Word afterwards | Meaning |
| --- | --- | --- |
| Two-bit counts | 0x0000A065 | Each pair now holds its original count |
| Four-bit counts | 0x00004032 | Each nibble holds its original count |
| Byte counts | 0x00000405 | Nonzero bytes hold 4 and 5 |
| Shift and add by 8 | 0x00000409 | Low byte now contains 9 |
| Shift and add by 16 | 0x00000409 | Upper two byte counts were zero |
| Final low-six mask | 0x00000009 | Return 9 |

### 6.4 Final State and Output

Return 9.

## 7. Correctness Reasoning

Inside a two-bit field 2h+l, subtracting h gives h+l without borrowing from another field. Next the masks isolate each pair of small counts so their sum represents the original four bits and fits in one nibble. Shifting by four and adding gives eight-bit group counts in the selected nibbles, since at most eight fits within each nibble and neighboring additions cannot carry. The remaining folds sum across four byte counts without interference, because each intermediate byte sum is at most 32. The low six bits therefore encode precisely the population count.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Minimum | 1 | 1 | Only the lowest bit is set. |
| One high bit | 128 | 1 | Position does not affect the weight. |
| Multiple groups | 61621 (0xF0B5) | 9 | Combines the counts across bytes. |
| Maximum | 2147483647 | 31 | All non-sign bits set. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Look for population count on a fixed-width integer and the possibility of aggregating bit groups in parallel.

### 9.2 Problem-Solving Mental Model

Ask how many bits a group count needs so neighboring arithmetic can stay within its allocated field.

### 9.3 Key Insight to Remember

The numeric value of a bit pair minus its high bit equals its number of ones.

### 9.4 Common Mistakes and Pitfalls

Use logical shifts, apply the field masks at the right stages, and reserve six result bits for a complete 32-bit count.

### 9.5 Interviewer Expectations

Explain the field-width invariant. For repeated calls in production Java, Integer.bitCount exposes the platform's standard population-count operation.

### 9.6 Pattern Transfer

Parallel bit-field reductions are useful in bitset cardinality and Hamming-distance computations.

### 9.7 Memory Hook

Count pairs, then nibbles, then bytes.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**Θ(1).** The fixed 32-bit routine performs a constant sequence of masks, additions, and logical shifts.

### 10.2 Space Complexity

**O(1) auxiliary.** It operates entirely on one word. **O(1) output.** Return a count between 1 and 31 for valid input.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
| --- | --- | --- |
| Time Complexity | Θ(1) | The fixed 32-bit routine performs a constant sequence of masks, additions, and logical shifts. |
| Auxiliary Space | O(1) | It operates entirely on one word. |
| Output Space | O(1) | Return a count between 1 and 31 for valid input. |

## 11. Quick Revision Notes

- Pattern: fixed-width parallel population count.
- Adjacent group counts are combined with masks and shifts.
- The entire sum ends in the low six bits.
- Θ(1) time, O(1) auxiliary space.
- Count pairs, then nibbles, then bytes.

## 12. References

- [LeetCode 191 — Number of 1 Bits](https://leetcode.com/problems/number-of-1-bits/description/)
