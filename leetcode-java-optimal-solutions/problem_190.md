# LeetCode 190 — Reverse Bits

## 1. Problem Statement

Reverse the order of all 32 bits in the given integer. Bit i moves to bit 31−i. Treat the value as a fixed-width pattern, including every leading zero. Return the reversed pattern as an int.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 190 |
| Difficulty | Easy |
| Primary Pattern | Bit Manipulation |
| Supporting Patterns | Divide and Conquer; bit masks |
| Data Structures | One 32-bit word |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/reverse-bits/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `43261596 (0x02941E9C)` | `964176192 (0x39782940)` | All 32 positions are reflected. |
| `2` | `1073741824` | Original bit 1 moves to bit 30. |

### Constraints

- The current statement specifies an even input in `[0,2^31-2]`. Java int has 32 bits; the same transforms are defined for all int bit patterns.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

Reverse each two-bit block by swapping its two one-bit halves. Then reverse blocks of four by swapping the already reversed two-bit halves, and continue doubling the block size.

### 2.2 Pattern Recognition

A fixed-width bit permutation can be applied in parallel across independent blocks using masks and shifts.

### 2.3 Optimal Strategy

Swap neighboring groups of widths 1, 2, 4, and 8 with alternating masks. Finally exchange the two 16-bit halves.

### 2.4 Why This Approach?

Each stage exchanges every group of a given width in parallel, giving a fixed number of operations for each call without lookup tables.

## 3. Interview Explanation

I’ll build a full bit reversal from smaller reversed blocks. First I swap neighboring bits everywhere in the word, giving reversed two-bit blocks. Then I swap the two-bit groups inside every four-bit block. Since each smaller group is already reversed, exchanging their order reverses the full block. I repeat the same idea for nibbles, bytes, and finally the two halves of the int. The masks isolate the groups moving left and right, and I’ll use unsigned right shifts so a set sign bit doesn’t introduce ones. The operation uses five fixed stages on Java’s 32-bit integers and needs only the working value.

## 4. Step-by-Step Algorithm

1. Exchange adjacent individual bits using the alternating 0x55 mask.
2. Exchange adjacent two-bit groups with 0x33, then nibbles with 0x0F in each byte.
3. Exchange adjacent bytes using the alternating byte mask.
4. Swap the two 16-bit halves and return the resulting pattern.

## 5. Optimal Java Solution

```java
class Solution {
    public int reverseBits(int n) {
        n = ((n >>> 1) & 0x55555555) | ((n & 0x55555555) << 1);
        n = ((n >>> 2) & 0x33333333) | ((n & 0x33333333) << 2);
        n = ((n >>> 4) & 0x0F0F0F0F) | ((n & 0x0F0F0F0F) << 4);
        n = ((n >>> 8) & 0x00FF00FF) | ((n & 0x00FF00FF) << 8);
        return (n >>> 16) | (n << 16);
    }
}
```

### Code Explanation

For a half-width w, masking the lower half before shifting left moves those bits up; unsigned shifting first and then masking moves upper-half bits down. The two contributions are disjoint and can be ORed together.

## 6. Detailed Dry Run

### 6.1 Input

`n=43261596`, hexadecimal `02941E9C`.

### 6.2 Initial State

Original one-bit blocks are already individually reversed.

### 6.3 Execution Trace

| Half-width swapped | New block width | Word after in hex |
| --- | --- | --- |
| 1 | 2 | 01682D6C |
| 2 | 4 | 04928793 |
| 4 | 8 | 40297839 |
| 8 | 16 | 29403978 |
| 16 | 32 | 39782940 |

### 6.4 Final State and Output

Return 964176192, or `0x39782940`.

## 7. Correctness Reasoning

Before the first stage, every one-bit block equals its reverse. If every block of width w is reversed internally, exchanging adjacent blocks of that width reverses their concatenation of width 2w. The mask and shifts implement that exchange with no crossing outside each pair. After the final exchange the entire 32-bit block is reversed.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| All zero | 0 | 0 | Every swap moves only zeros. |
| Single low set bit | 2 | 1073741824 | Position 1 maps to 30. |
| Largest allowed value | 2147483646 | 2147483646 | The zero endpoints and inner ones are symmetric. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Every position is reflected across a fixed-width word, and neighboring chunks can be swapped in parallel.

### 9.2 Problem-Solving Mental Model

Build a reversal inside each small block and then double the block by swapping its halves.

### 9.3 Key Insight to Remember

Reverse both halves, then swap them to reverse their union.

### 9.4 Common Mistakes and Pitfalls

Dropping leading zeros changes the intended width. Signed right shift can fill high positions when an intermediate int has its sign bit set.

### 9.5 Interviewer Expectations

Explain mask directions and why the stage order reverses larger and larger blocks.

### 9.6 Pattern Transfer

Packed field permutations use the same mask-shift-combine technique with masks describing their desired fields.

### 9.7 Memory Hook

Swap neighbors, double the group, repeat to 32 bits.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(1) worst case for Java int.** Five fixed swap stages reverse all 32 bits. A generalized power-of-two-width word uses logarithmically many word-level stages.

### 10.2 Space Complexity

**O(1) auxiliary.** Retain only the working integer. **O(1) output.** Return one 32-bit bit pattern.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(1) worst case for Java int | Five fixed swap stages reverse all 32 bits. A generalized power-of-two-width word uses logarithmically many word-level stages. |
| Auxiliary Space | O(1) | Retain only the working integer. |
| Output Space | O(1) | Return one 32-bit bit pattern. |

## 11. Quick Revision Notes

- Pattern and state — parallel mask swaps across adjacent groups.
- Invariant — each completed block width is internally reversed.
- Boundary — 32 positions are always processed.
- Pitfall — use unsigned right shifts for moving bits down.
- Time O(1) worst case for Java int. Auxiliary space O(1).
- Swap neighbors, double the group, repeat to 32 bits.

## 12. References

- [LeetCode 190 — Reverse Bits](https://leetcode.com/problems/reverse-bits/description/)
