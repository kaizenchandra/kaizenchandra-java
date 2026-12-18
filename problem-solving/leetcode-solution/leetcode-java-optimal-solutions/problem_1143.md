# LeetCode 1143 — Longest Common Subsequence

## 1. Problem Statement

Return the maximum length of a sequence that can be obtained from both input strings by deleting characters while keeping the order of those retained. Return zero if no character can be shared. The answer is a length, not the sequence itself.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 1143 |
| Difficulty | Medium |
| Primary Pattern | Dynamic Programming |
| Supporting Patterns | Bit-parallel LCS row updates |
| Data Structures | Alphabet masks and row bit vector |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/longest-common-subsequence/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `"abcde","ace"` | `3` | The common subsequence is ace. |
| `"abc","def"` | `0` | No shared letters. |

### Constraints

- Both strings have lengths from 1 through 1000. All characters are lowercase English letters.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

A prefix-LCS row can increase by at most one at each position. Encode only where it increases and update many positions at once using word-level bit arithmetic.

### 2.2 Pattern Recognition

LCS requires a sequence-preserving DP, but the bounded alphabet and length-only output permit a bit-parallel representation of the rolling row.

### 2.3 Optimal Strategy

Represent the shorter string's positions as bits, with a match mask for each letter. For each longer-string character, let X be old row bits union matching positions and Y be the old row shifted left plus a low one. Set the new row to X AND NOT(X−Y), performing shift and subtraction across long blocks.

### 2.4 Why This Approach?

The subtraction locates the earliest reachable endpoint for each subsequence length simultaneously. Using 64 positions per operation reduces the DP scan for the length-only variant.

## 3. Interview Explanation

I would start with the usual prefix LCS state, but store only the positions where the length increases along a row. Those positions are the earliest endpoints for each achievable subsequence length. For a new letter, an endpoint can either keep its old position or end at a matching letter after the previous length's earliest endpoint. I precompute the match bits for each letter. The union of those bits and the old endpoints gives the candidates. Shifting the old endpoints left and setting the first bit gives the starts of the endpoint search intervals. Binary subtraction clears the first candidate in each interval, and masking recovers exactly those cleared bits as the new row. I propagate shift and borrow across Java long words and count the final set bits for the answer.

## 4. Step-by-Step Algorithm

1. Select the shorter string for bit positions and allocate a mask per letter.
2. Set a bit for each shorter-string position in its letter's mask. Initialize the row vector to zero.
3. For each longer-string letter, process blocks low to high, computing X, shifted row Y, and the difference with unsigned borrow.
4. Replace the row block by X AND NOT difference while passing on the old shifted-out bit and new borrow.
5. Sum the set bits of the final vector.

## 5. Optimal Java Solution

```java
class Solution {
    public int longestCommonSubsequence(String text1, String text2) {
        String shorter = text1.length() <= text2.length() ? text1 : text2;
        String longer = text1.length() <= text2.length() ? text2 : text1;
        int blocks = (shorter.length() + Long.SIZE - 1) / Long.SIZE;
        long[][] matches = new long[26][blocks];
        for (int i = 0; i < shorter.length(); i++) {
            matches[shorter.charAt(i) - 'a'][i / Long.SIZE] |= 1L << (i % Long.SIZE);
        }

        long[] row = new long[blocks];
        for (int i = 0; i < longer.length(); i++) {
            long[] letter = matches[longer.charAt(i) - 'a'];
            long shift = 1;
            long borrow = 0;
            for (int block = 0; block < blocks; block++) {
                long old = row[block];
                long x = old | letter[block];
                long y = (old << 1) | shift;
                long difference = x - y - borrow;
                int comparison = Long.compareUnsigned(x, y);
                borrow = comparison < 0 || (comparison == 0 && borrow != 0) ? 1 : 0;
                shift = old >>> 63;
                row[block] = x & ~difference;
            }
        }

        int length = 0;
        for (long block : row) {
            length += Long.bitCount(block);
        }
        return length;
    }
}
```

### Code Explanation

Each block reads its old value before overwriting it. Unsigned comparison detects subtraction borrow, including the case x equals y with an incoming borrow. Unused upper bits cannot survive because X has no matches or old row bits there.

## 6. Detailed Dry Run

### 6.1 Input

`text1="abcde", text2="ace"`. Bits from least to most significant correspond to a,c,e.

### 6.2 Initial State

Masks for a,c,e are 001,010,100. The row is 000.

```mermaid
flowchart LR
    A["Old DP row increase bits"] --> B["X: old endpoints or letter matches"]
    A --> C["Y: shifted endpoints plus first bit"]
    B --> D["X AND NOT(X - Y)"]
    C --> D
    D --> E["New DP row increases"]
```

### 6.3 Execution Trace

| New letter | X | Y (low three bits) | New row | Length |
| --- | --- | --- | --- | --- |
| a | 001 | 001 | 001 | 1 |
| b | 001 | 011 | 001 | 1 |
| c | 011 | 011 | 011 | 2 |
| d | 011 | 111 | 011 | 2 |
| e | 111 | 111 | 111 | 3 |

### 6.4 Final State and Output

Return 3.

## 7. Correctness Reasoning

Let pₜ be the old earliest endpoint for a subsequence of length t, and p₀=−1. The next earliest endpoint of length t is the first candidate at or after pₜ₋₁+1. Its candidates are an old endpoint pₜ or a matching current letter, because using the new letter requires an old length-(t−1) subsequence. These searches occupy disjoint intervals ending at the next old endpoint, with one possible final interval beyond the old longest endpoint. X marks all candidates and Y marks all interval starts. Subtracting a one at each interval start clears its first candidate via binary borrow, with any preceding zero bits only changing to ones. Nonfinal intervals have an old endpoint and thus contain a candidate. The last interval may have none, in which case it clears none. Intersecting X with the complemented difference selects exactly the cleared positions. Block arithmetic implements this same fixed-width subtraction. The final popcount is the full row's LCS length.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| No match | `"abc","def"` | `0` | No row increases. |
| Identical | `"aaa","aaa"` | `3` | Every position rises. |
| Across word boundary | Two equal strings of 65 copies of a | `65` | Shift crosses long blocks. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Length-only LCS can store row increments as bits when the alphabet is fixed.

### 9.2 Problem-Solving Mental Model

Translate a DP row into earliest end positions and check what a new letter can improve.

### 9.3 Key Insight to Remember

Binary borrow locates the first candidate at or beyond each search start.

### 9.4 Common Mistakes and Pitfalls

Carry the row shift from the original block and use unsigned borrow logic across blocks.

### 9.5 Interviewer Expectations

Derive the endpoint representation before presenting the bit formula, and explain the difference from reconstructing an actual LCS.

### 9.6 Pattern Transfer

Shortest Common Supersequence (1092) also aligns with LCS but needs to reconstruct rather than only count.

### 9.7 Memory Hook

Encode row increases and use subtraction to find their next positions.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O((L+1)⌈S/64⌉+S).** For longer length L and shorter length S, encode the shorter string once and update each machine-word block for every longer-string character. The 26-letter mask dimension is fixed.

### 10.2 Space Complexity

**O(⌈S/64⌉) machine words auxiliary.** A 26-by-block mask table and one bit vector encode the shorter string and rolling row. **O(1) output.** Return one subsequence length.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O((L+1)⌈S/64⌉+S) | For longer length L and shorter length S, encode the shorter string once and update each machine-word block for every longer-string character. The 26-letter mask dimension is fixed. |
| Auxiliary Space | O(⌈S/64⌉) machine words | A 26-by-block mask table and one bit vector encode the shorter string and rolling row. |
| Output Space | O(1) | Return one subsequence length. |

## 11. Quick Revision Notes

- Pattern is bit-parallel LCS.
- X marks endpoints, Y marks search starts, and cleared X bits form the next row.
- Time O((L+1)⌈S/64⌉+S). Auxiliary space O(⌈S/64⌉) machine words.
- Encode row increases and use subtraction to find their next positions.

## 12. References

- [LeetCode 1143 — Longest Common Subsequence](https://leetcode.com/problems/longest-common-subsequence/description/)
