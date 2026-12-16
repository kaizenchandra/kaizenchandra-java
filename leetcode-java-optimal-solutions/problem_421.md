# LeetCode 421 — Maximum XOR of Two Numbers in an Array

## 1. Problem Statement

Return the largest bitwise XOR obtainable as nums[i] XOR nums[j] with 0 ≤ i ≤ j < nums.length. Reusing the same index is permitted and yields zero. The array stays unchanged.

### Problem Information

| Attribute | Details |
| --- | --- |
| LeetCode Number | 421 |
| Difficulty | Medium |
| Primary Pattern | Trie |
| Supporting Patterns | Bit Manipulation, greedy maximum prefix |
| Data Structures | Primitive binary-trie child arrays |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/maximum-xor-of-two-numbers-in-an-array/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| [3,10,5,25,2,8] | 28 | 5 XOR 25 is 28. |
| [7] | 0 | The sole available pair is the element with itself. |

### Constraints

- 1 ≤ nums.length ≤ 200,000 and 0 ≤ nums[i] ≤ 2³¹−1.
- The data use at most 31 non-sign bits, so the result is nonnegative and fits int.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

The most significant differing bit governs numeric order. When looking for the highest XOR with a fixed number, prefer a number with the opposite bit at the current position whenever that choice is still possible.

### 2.2 Pattern Recognition

XOR scores are compared by binary significance and many possible partners share prefixes. A binary trie provides an existence check for each candidate prefix in constant time per bit.

### 2.3 Optimal Strategy

Insert the first number into a binary trie, then for every subsequent value query the best partner among earlier values before inserting it. At each bit, follow the opposite branch if present and set that result bit. Otherwise follow the matching branch. Keep the largest score, initially zero for self pairs.

### 2.4 Why This Approach?

The trie retains exactly those partners consistent with each choice already made. Choosing the opposite branch when available produces a dominating high bit, so no backtracking is needed.

## 3. Interview Explanation

I would maximize the XOR by deciding its bits from most significant to least significant. A one at a higher position is worth more than every lower bit combined. For each element, I query a binary trie containing the previous elements. At each node I look for a child with the opposite bit. If it exists I follow that child and set the corresponding XOR bit. Otherwise I follow the equal bit. The remaining subtree contains exactly the partners that share the prefix I have already chosen. I record the resulting best XOR and then insert the current element. Every pair of different indices is accounted for when its later index is queried, and self pairs only add the candidate zero. This costs thirty-one steps per insertion or query.

## 4. Step-by-Step Algorithm

1. Compute an allocation bound by summing the maximum possible nodes at each bit depth, with space for a null reference and a root.
2. Insert the first value by following or creating its bit path from bit 30 through 0.
3. For every later value, query the trie by choosing an opposite child whenever it exists, setting the corresponding XOR bit.
4. Compare that candidate with the global best, then add the current value's bit path.
5. Return the global best, initialized to zero.

## 5. Optimal Java Solution

```java
class Solution {
    private static final int BITS = 31;
    private static final int ROOT = 1;

    private static final class BitTrie {
        private final int[] zero;
        private final int[] one;
        private int last = ROOT;

        private BitTrie(int size) {
            int capacity = ROOT + 1;
            for (int depth = 1; depth <= BITS; depth++) {
                int highestPrefixCount = (int) Math.min(1L << depth, size);
                capacity += highestPrefixCount;
            }
            zero = new int[capacity];
            one = new int[capacity];
        }

        private void insert(int value) {
            int node = ROOT;
            for (int bit = BITS - 1; bit >= 0; bit--) {
                int[] child = ((value >>> bit) & 1) == 0 ? zero : one;
                if (child[node] == 0) {
                    child[node] = ++last;
                }
                node = child[node];
            }
        }

        private int maximumXor(int value) {
            int node = ROOT;
            int xor = 0;
            for (int bit = BITS - 1; bit >= 0; bit--) {
                boolean set = ((value >>> bit) & 1) != 0;
                int opposite = set ? zero[node] : one[node];
                if (opposite != 0) {
                    xor |= 1 << bit;
                    node = opposite;
                } else {
                    node = set ? one[node] : zero[node];
                }
            }
            return xor;
        }
    }

    public int findMaximumXOR(int[] nums) {
        BitTrie trie = new BitTrie(nums.length);
        trie.insert(nums[0]);
        int best = 0;
        for (int i = 1; i < nums.length; i++) {
            best = Math.max(best, trie.maximumXor(nums[i]));
            trie.insert(nums[i]);
        }
        return best;
    }
}
```

### Code Explanation

Children of a node are stored in parallel arrays. Index zero means absent and index one is the root. highestPrefixCount bounds capacity because every distinct position at depth d is one of 2^d bit prefixes and each comes from an inserted value.

## 6. Detailed Dry Run

### 6.1 Input

nums = [3,10,5,25,2,8].

### 6.2 Initial State

The trie contains only 3 and best = 0. The table shows five-bit suffixes for brevity. Bits 30 through 5 are zero for these values.

```mermaid
flowchart TD
    A["Query 25 = 11001"] --> B["XOR bit 4: take zero branch"]
    B --> C["Bit 3: take zero branch"]
    C --> D["Bit 2: take one branch"]
    D --> E["Bits 1 and 0: partner 00101"]
    E --> F["XOR 11100 = 28"]
```

### 6.3 Execution Trace

| Current value | Earlier values | Query's chosen partner | XOR | Best |
| --- | --- | --- | --- | --- |
| 10 (01010) | {3} | 3 | 9 | 9 |
| 5 (00101) | {3,10} | 10 | 15 | 15 |
| 25 (11001) | {3,10,5} | 5 | 28 | 28 |
| 2 (00010) | {3,10,5,25} | 25 | 27 | 28 |
| 8 (01000) | {3,10,5,25,2} | 25 | 17 | 28 |

### 6.4 Final State and Output

Return 28. For the query value 25, choosing opposite bits whenever available leads to the stored value 5.

## 7. Correctness Reasoning

A trie subtree consists precisely of earlier values with its path prefix. At any query step, the prior decisions have fixed the higher XOR bits. If an opposite bit exists in the subtree, every partner there yields a one at the current bit and outranks every partner in the equal branch regardless of later bits. If absent, the equal branch is the only feasible choice. Induction shows the query gives the maximum XOR with any earlier value. Each distinct-index pair is examined in the query of its later endpoint, and self pairs yield the initialized value zero. The running maximum equals the global answer.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Singleton | [7] | 0 | Self pair is allowed. |
| All zeros | [0,0,0] | 0 | Reuses the same path. |
| Maximum result | [0,2147483647] | 2147483647 | All 31 bits can be set. |
| Ordinary case | [3,10,5,25,2,8] | 28 | Greedy branch selection. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Look for maximum XOR and a fixed-width numeric ordering in which high bits dominate all lower bits.

### 9.2 Problem-Solving Mental Model

Ask whether the next XOR bit can be one without undoing earlier bits. A prefix trie answers that feasibility question.

### 9.3 Key Insight to Remember

The opposite branch wins if it exists, because lower bits cannot compensate for losing the current bit.

### 9.4 Common Mistakes and Pitfalls

Start at bit 30 for nonnegative int values, retain zero as a valid answer, and query before inserting the current entry when considering distinct-index pairs.

### 9.5 Interviewer Expectations

Prove lexicographic bit optimality and account for prefix depth and trie space.

### 9.6 Pattern Transfer

A binary trie supports other maximum-XOR queries over an evolving allowed set. The allowed partners can be inserted according to an external eligibility threshold.

### 9.7 Memory Hook

Take the opposite bit while a candidate remains.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**Θ(nW).** Insert n nonnegative integers and query n−1 of them, using W=31 bit positions per integer. Capacity calculation adds O(W).

### 10.2 Space Complexity

**O(Σ min(2^d,n)) auxiliary.** At depth d from 1 to W there can be at most 2^d or n distinct prefixes. Two primitive arrays reserve this bound, plus their sentinels. **O(1) output.** Return the largest XOR as an int.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
| --- | --- | --- |
| Time Complexity | Θ(nW) | Insert n nonnegative integers and query n−1 of them, using W=31 bit positions per integer. Capacity calculation adds O(W). |
| Auxiliary Space | O(Σ min(2^d,n)) | At depth d from 1 to W there can be at most 2^d or n distinct prefixes. Two primitive arrays reserve this bound, plus their sentinels. |
| Output Space | O(1) | Return the largest XOR as an int. |

## 11. Quick Revision Notes

- Pattern: binary trie and most-significant-bit greediness.
- Query earlier paths and then insert each value.
- Self pairs ensure an answer of at least zero.
- Θ(nW) time, O(Σ min(2^d,n)) auxiliary space.
- Take the opposite bit while a candidate remains.

## 12. References

- [LeetCode 421 — Maximum XOR of Two Numbers in an Array](https://leetcode.com/problems/maximum-xor-of-two-numbers-in-an-array/description/)
