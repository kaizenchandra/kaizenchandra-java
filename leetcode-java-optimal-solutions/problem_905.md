# LeetCode 905 — Sort Array By Parity

## 1. Problem Statement

Rearrange nums so all even values appear before all odd values. Any order inside either group is allowed. Preserve all occurrences and return the rearranged array. The implementation partitions the input in place.

### Problem Information

| Attribute | Details |
| --- | --- |
| LeetCode Number | 905 |
| Difficulty | Easy |
| Primary Pattern | Two Pointers |
| Supporting Patterns | In-place partition, parity checks |
| Data Structures | Input array |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/sort-array-by-parity/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| [3,1,2,4] | [2,4,3,1] | Even values precede the odds. |
| [0] | [0] | Zero is even. |

### Constraints

- 1 ≤ nums.length ≤ 5000 and 0 ≤ nums[i] ≤ 5000.
- No stability or numerical sorting is required within a parity group.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

Maintain a prefix of evens and a following region of encountered odds. A new even value can swap with the first position outside the even prefix.

### 2.2 Pattern Recognition

This is a partition by a binary predicate, not a comparison sort. The boundary and scan positions suffice to maintain both groups.

### 2.3 Optimal Strategy

Keep write as the first slot after the current even prefix. Scan every index. If its value is even, swap it into write and increment write. Skip self-swaps.

### 2.4 Why This Approach?

Each swap preserves the elements and expands the correct even prefix. No additional result array or order comparison is needed.

## 3. Interview Explanation

I would partition the array in place using a scan index and a boundary. The boundary is the first slot that does not yet belong to the even prefix. Before each scan step, everything before that boundary is even, and everything between the boundary and the current scan position is odd. If the next value is odd, I simply continue. If it is even, I swap it with the value at the boundary and move the boundary forward. When those two positions are the same, I just advance the boundary. This preserves every value and grows the even region without requiring stable ordering in the odd region. The algorithm visits each index once and uses constant auxiliary space.

## 4. Step-by-Step Algorithm

1. Set the even-prefix boundary to zero.
2. Scan values from left to right.
3. For an even value, exchange it with the boundary element if the indices differ.
4. Advance the boundary for that even value, then continue scanning.
5. Return the same array reference.

## 5. Optimal Java Solution

```java
class Solution {
    public int[] sortArrayByParity(int[] nums) {
        int write = 0;
        for (int read = 0; read < nums.length; read++) {
            if ((nums[read] & 1) == 0) {
                if (write != read) {
                    int value = nums[write];
                    nums[write] = nums[read];
                    nums[read] = value;
                }
                write++;
            }
        }
        return nums;
    }
}
```

### Code Explanation

The expression value & 1 inspects the least significant bit. The swap uses a local temporary and never touches an index beyond the scan position.

## 6. Detailed Dry Run

### 6.1 Input

nums = [3,1,2,4].

### 6.2 Initial State

write = 0 and the even prefix is empty.

### 6.3 Execution Trace

| Scan index and value | Action | write after | Array |
| --- | --- | --- | --- |
| 0 and 3 | Leave odd value | 0 | [3,1,2,4] |
| 1 and 1 | Leave odd value | 0 | [3,1,2,4] |
| 2 and 2 | Swap indices 0 and 2 | 1 | [2,1,3,4] |
| 3 and 4 | Swap indices 1 and 3 | 2 | [2,4,3,1] |

### 6.4 Final State and Output

Return [2,4,3,1]. The split is before index 2.

## 7. Correctness Reasoning

Before processing i, positions before write contain all previously seen evens, and positions from write through i−1 contain odds. An odd value extends the second region. An even value either occupies write already or swaps with the first odd, leaving that displaced odd in the processed suffix. Incrementing write extends the first region and preserves the invariant. At the end the processed region is the whole array. Because only swaps were used, all original occurrences remain.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Singleton zero | [0] | [0] | Zero follows the even branch. |
| All odd | [1,3,5] | [1,3,5] | Boundary stays zero. |
| All even | [4,2,0] | [4,2,0] | Only self-swaps would be needed. |
| Interleaved | [3,1,2,4] | [2,4,3,1] | Odds need not retain order. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Look for exactly two groups and no ordering constraints inside the groups.

### 9.2 Problem-Solving Mental Model

Give the processed prefix a region invariant and choose a swap that extends one region.

### 9.3 Key Insight to Remember

The first position after the even prefix is where the next even belongs.

### 9.4 Common Mistakes and Pitfalls

Increment the boundary only after an even, and do not allocate a second array to simulate partitioning.

### 9.5 Interviewer Expectations

State the processed-region invariant and mention input mutation.

### 9.6 Pattern Transfer

The same two-pointer split works for any binary in-place partition when one side's order is unrestricted.

### 9.7 Memory Hook

Swap each even into the next even slot.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**Θ(n).** Inspect each element once and perform at most one swap when encountering an even value.

### 10.2 Space Complexity

**O(1) auxiliary.** Store the next even slot, scan index, and one swap temporary. **O(1) additional storage output.** Return the rearranged input array.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
| --- | --- | --- |
| Time Complexity | Θ(n) | Inspect each element once and perform at most one swap when encountering an even value. |
| Auxiliary Space | O(1) | Store the next even slot, scan index, and one swap temporary. |
| Output Space | O(1) additional storage | Return the rearranged input array. |

## 11. Quick Revision Notes

- Pattern: scan with an in-place partition boundary.
- The processed prefix is evens followed by odds.
- Return the rearranged input.
- Θ(n) time, O(1) auxiliary space.
- Swap each even into the next even slot.

## 12. References

- [LeetCode 905 — Sort Array By Parity](https://leetcode.com/problems/sort-array-by-parity/description/)
