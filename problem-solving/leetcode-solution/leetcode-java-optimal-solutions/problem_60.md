# LeetCode 60 — Permutation Sequence

## 1. Problem Statement

List the permutations of the digits 1 through n in ascending lexicographic order and return the k-th permutation as a string. Ranks start at one. Each digit must occur exactly once.

### Problem Information

| Attribute | Details |
| --- | --- |
| LeetCode Number | 60 |
| Difficulty | Hard |
| Primary Pattern | Combinatorics |
| Supporting Patterns | Factorial number system, bitmask selection |
| Data Structures | Bitmask and string builder |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/permutation-sequence/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| n = 4, k = 9 | "2314" | Six permutations begin with 1. The ninth begins with 23. |
| n = 3, k = 6 | "321" | The final permutation uses descending digits. |

### Constraints

- 1 ≤ n ≤ 9 and 1 ≤ k ≤ n!. Every digit can be emitted as a single character.
- The largest possible k is 362,880. An int holds both ranks and the bitmask of available digits.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

If m digits remain, each possible next digit starts a block of (m−1)! permutations. The rank divided by that block size identifies the next digit's index among unused digits. The remainder is its rank within the block.

### 2.2 Pattern Recognition

A problem asking for the k-th lexicographic object invites counting completions for each prefix. Equal block sizes arise here because every available first digit leaves the same number of distinct suffix permutations.

### 2.3 Optimal Strategy

Convert k to zero-based rank and start with (n−1)! as the block size. Represent digits 1 through n by set bits at indices 0 through n−1. Divide to find the zero-based rank of the next digit and locate that set bit by halving a 16-position range and counting the set bits in its lower half. Clear it, take the remainder, reduce the factorial, and repeat.

### 2.4 Why This Approach?

The algorithm jumps directly to the winning prefix at each position. The official nine-digit bound makes four machine-word rank checks sufficient per selection, with predictable work and no boxed digit list.

## 3. Interview Explanation

I would turn the requested rank into a zero-based rank. At any step with m digits left, choosing the next digit leaves exactly (m minus one) factorial suffixes. In sorted order each candidate digit therefore owns a block of that size. The quotient identifies which remaining digit to choose and the remainder becomes the rank inside that block. With at most nine digits I can store availability in an integer mask. To select the required set bit I count the bits in the lower half of the current range, then either keep that half or skip it and adjust the rank. Four checks select a bit. I remove it and repeat until all digits are used. This takes linear time within the stated digit bound.

## 4. Step-by-Step Algorithm

1. Build (n−1)! as the initial block size, fill the lowest n bits of the mask, and set rank to k−1.
2. For each remaining position, compute the digit's rank among available digits by dividing by the block size.
3. Locate the ranked set bit by splitting the sixteen available bit positions into halves until one position remains.
4. Append its digit, clear its bit, and keep the remainder as the new suffix rank.
5. If a digit remains, divide the current block size by remaining−1 to obtain the next block size.
6. Return the built permutation.

## 5. Optimal Java Solution

```java
class Solution {
    public String getPermutation(int n, int k) {
        int blockSize = 1;
        for (int factor = 2; factor < n; factor++) {
            blockSize *= factor;
        }
        int rank = k - 1;
        int available = (1 << n) - 1;
        StringBuilder result = new StringBuilder(n);

        for (int remaining = n; remaining > 0; remaining--) {
            int bit = selectSetBit(available, rank / blockSize);
            result.append((char) ('1' + bit));
            available &= ~(1 << bit);
            rank %= blockSize;
            if (remaining > 1) {
                blockSize /= remaining - 1;
            }
        }
        return result.toString();
    }

    private int selectSetBit(int available, int rank) {
        int offset = 0;
        // The first sixteen bit positions include every permitted digit.
        for (int half = 8; half > 0; half >>= 1) {
            int lower = (available >>> offset) & ((1 << half) - 1);
            int count = Integer.bitCount(lower);
            if (rank >= count) {
                rank -= count;
                offset += half;
            }
        }
        return offset;
    }
}
```

### Code Explanation

The selection helper maintains a rank relative to the current bit range. It checks groups of 8, 4, 2, and 1 bits. The bit index moves only when the lower half contains too few available digits. Bit zero maps to digit one.

## 6. Detailed Dry Run

### 6.1 Input

n = 4, k = 9.

### 6.2 Initial State

The unused digits are {1,2,3,4}, zero-based rank is 8, and the block size is 6.

### 6.3 Execution Trace

| Unused digits | Rank | Block size | Quotient and selected digit | Remaining rank | Output prefix |
| --- | --- | --- | --- | --- | --- |
| {1,2,3,4} | 8 | 6 | 1 selects 2 | 2 | "2" |
| {1,3,4} | 2 | 2 | 1 selects 3 | 0 | "23" |
| {1,4} | 0 | 1 | 0 selects 1 | 0 | "231" |
| {4} | 0 | 1 | 0 selects 4 | 0 | "2314" |

### 6.4 Final State and Output

The mask is empty and the prefix is "2314". Its prefix blocks skipped six permutations for the first digit and two more for the second, placing it at one-based rank nine.

## 7. Correctness Reasoning

At the start of each position, the rank describes the target among permutations of the currently unused digits that extend the chosen prefix. This is initially k−1. Each candidate digit begins a lexicographically contiguous block of the current factorial size, and the blocks follow the order of the digits. Integer quotient chooses the correct block. Within the selection helper, each lower-half bit count tells how many ranked choices precede the upper half, so retaining the corresponding half preserves the requested bit's relative rank. Appending the selected digit and taking the remainder preserves the prefix invariant. When the mask is empty the remaining block contains only the completed permutation.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| One digit | n = 1, k = 1 | "1" | Handles the zero factorial. |
| First rank | n = 4, k = 1 | "1234" | All selected ranks are zero. |
| Last rank | n = 9, k = 362880 | "987654321" | Largest supported rank and digit. |
| Block edge | n = 4, k = 7 | "2134" | Selects the start of the second block. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Look for a rank in lexicographic order, distinct items, and equally sized blocks of completions per allowed first choice.

### 9.2 Problem-Solving Mental Model

Count how many answers share a proposed prefix. Determine whether k can be used to jump over full blocks of answers and recurse on only one block.

### 9.3 Key Insight to Remember

Dividing the zero-based rank by the suffix factorial identifies the next digit among unused digits.

### 9.4 Common Mistakes and Pitfalls

Convert k before the first division. Select by rank among surviving digits, keep the remainder, and avoid dividing by zero after the final digit.

### 9.5 Interviewer Expectations

Explain the block argument, justify rank selection after removals, and tie fixed-width operations to the official n bound.

### 9.6 Pattern Transfer

The block-counting method also works for ranked strings, combinations, and permutations of multisets. The block counts may then depend on which symbol is chosen.

### 9.7 Memory Hook

Quotient picks the digit and remainder picks its suffix.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(n) within the official 9-digit bound.** Build the first block size and perform n selections. Each selection partitions the 16-bit mask range in exactly four rank checks.

### 10.2 Space Complexity

**O(1) fixed-width bookkeeping auxiliary.** One int holds all eligible values and the algorithm keeps a constant number of counters. Builder storage is output-sized. **O(n) output.** The result contains exactly n digits.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
| --- | --- | --- |
| Time Complexity | O(n) within the official 9-digit bound | Build the first block size and perform n selections. Each selection partitions the 16-bit mask range in exactly four rank checks. |
| Auxiliary Space | O(1) fixed-width bookkeeping | One int holds all eligible values and the algorithm keeps a constant number of counters. Builder storage is output-sized. |
| Output Space | O(n) | The result contains exactly n digits. |

## 11. Quick Revision Notes

- Pattern: factorial unranking.
- Each unused first digit owns one block of equal size.
- A bitmask tracks the available digits and rank starts at zero.
- O(n) within the official 9-digit bound time, O(1) fixed-width bookkeeping auxiliary space.
- Quotient picks the digit and remainder picks its suffix.

## 12. References

- [LeetCode 60 — Permutation Sequence](https://leetcode.com/problems/permutation-sequence/description/)
