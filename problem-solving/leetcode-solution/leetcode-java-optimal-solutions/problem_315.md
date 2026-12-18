# LeetCode 315 — Count of Smaller Numbers After Self

## 1. Problem Statement

For each array position, return the number of entries strictly smaller than that position's value and located at a higher index. Report the counts in the same order as nums and leave the input unchanged.

### Problem Information

| Attribute | Details |
| --- | --- |
| LeetCode Number | 315 |
| Difficulty | Hard |
| Primary Pattern | Fenwick Tree |
| Supporting Patterns | Suffix sweep, bounded frequency ranks |
| Data Structures | Primitive Fenwick tree and result array |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/count-of-smaller-numbers-after-self/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| [5,2,6,1] | [2,1,1,0] | To the right of 5, both 2 and 1 are smaller. |
| [-1,-1] | [0,0] | Equal entries never qualify. |

### Constraints

- 1 ≤ nums.length ≤ 100,000 and −10,000 ≤ nums[i] ≤ 10,000.
- The fixed domain of 20,001 values allows direct ranks without coordinate compression.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

Scanning right to left makes all observed values members of the current suffix. Querying how many observed ranks fall below the current value is a dynamic prefix sum.

### 2.2 Pattern Recognition

The problem combines a moving suffix with a strict less-than count. A Fenwick tree supports exactly the point frequency updates and prefix queries needed.

### 2.3 Optimal Strategy

Shift each value into a one-based rank. At each index from right to left, query the Fenwick prefix up to rank−1 and save that result. Then increment the current rank's frequency and continue.

### 2.4 Why This Approach?

A bounded rank keeps the tree compact and avoids sorting. Querying one rank below the current excludes duplicate values while preserving counts for every occurrence.

## 3. Interview Explanation

I would read the array from right to left. At any point the values I have already inserted are exactly the values to the right of the current position. I need the number of inserted values smaller than the current one, which is a prefix sum of frequencies. The input values have a small bounded range, so I shift them upward to one-based indices and use a Fenwick tree. For each value I query the prefix ending one rank below it to exclude equals. Then I insert the current rank for the next position. The Fenwick operations work by jumping across blocks determined by the lowest set bit. This takes logarithmic time per update and query and uses space proportional to the value range.

## 4. Step-by-Step Algorithm

1. Allocate a Fenwick tree for the shifted rank range and an output array.
2. Process the elements from the last index to the first.
3. Query the frequency prefix through rank−1 by repeatedly clearing the lowest set bit of its boundary index.
4. Increment the current rank and each of its Fenwick ancestors.
5. Return a list view of the filled output array in original order.

## 5. Optimal Java Solution

```java
import java.util.Arrays;
import java.util.List;

class Solution {
    public List<Integer> countSmaller(int[] nums) {
        int[] tree = new int[20_002];
        Integer[] counts = new Integer[nums.length];

        for (int i = nums.length - 1; i >= 0; i--) {
            int rank = nums[i] + 10_001;
            int count = 0;
            for (int index = rank - 1; index > 0; index -= index & -index) {
                count += tree[index];
            }
            counts[i] = count;
            for (int index = rank; index < tree.length; index += index & -index) {
                tree[index]++;
            }
        }
        return Arrays.asList(counts);
    }
}
```

### Code Explanation

Rank 1 represents −10000, while rank 20001 represents 10000. The query updates index by subtracting index & −index. The insertion adds the same low bit to move to a containing prefix block.

## 6. Detailed Dry Run

### 6.1 Input

nums = [5,2,6,1].

### 6.2 Initial State

All suffix counts are zero. Active value ranks are shown as the original values for readability.

```mermaid
flowchart LR
    A["Known suffix frequencies"] --> B["Fenwick prefix through rank − 1"]
    B --> C["Save count at original index"]
    C --> D["Insert current rank"]
```

### 6.3 Execution Trace

| Index and value | Suffix frequencies before query | Query range | Count | Insert |
| --- | --- | --- | --- | --- |
| 3 and 1 | Empty | Values <1 | 0 | 1 |
| 2 and 6 | {1:1} | Values <6 | 1 | 6 |
| 1 and 2 | {1:1,6:1} | Values <2 | 1 | 2 |
| 0 and 5 | {1:1,2:1,6:1} | Values <5 | 2 | 5 |

### 6.4 Final State and Output

Return [2,1,1,0].

## 7. Correctness Reasoning

The Fenwick table represents frequencies at inserted ranks. Its update adds one to each stored block containing the inserted rank. The query sums disjoint blocks that exactly partition the requested prefix. By induction on the reverse scan, only values strictly to the right have been inserted before a query. Counting ranks up to rank−1 then gives exactly the required strictly smaller entries. Adding the current rank preserves the suffix invariant for the next index.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Singleton | [-1] | [0] | No suffix. |
| Equal values | [-1,-1] | [0,0] | Equal ranks excluded. |
| Descending | [3,2,1] | [2,1,0] | Every suffix entry is smaller. |
| Domain boundaries | [10000,-10000,10000] | [1,0,0] | Both shifted rank extremes. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Look for position-dependent counts of smaller values and a domain that can be ranked.

### 9.2 Problem-Solving Mental Model

Choose scan direction so the eligible positional range is exactly the current data structure contents.

### 9.3 Key Insight to Remember

Right-to-left converts "after self" into an incremental frequency prefix query.

### 9.4 Common Mistakes and Pitfalls

Use one-based ranks and query rank−1. Save answers at original positions even though processing is reversed.

### 9.5 Interviewer Expectations

Explain Fenwick low-bit movement and the suffix invariant, including ties and negative values.

### 9.6 Pattern Transfer

Similar scans count larger or equal values by changing queried rank boundaries or subtracting the prefix from the suffix size.

### 9.7 Memory Hook

Query the smaller suffix ranks, then insert the current rank.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(U+n log U).** Initialize the U-value domain and process n entries. Each prefix query and update follows at most logarithmically many Fenwick indices.

### 10.2 Space Complexity

**O(U) auxiliary.** The Fenwick tree stores U shifted value ranks, excluding output storage. **O(n) output.** A fixed-size list view returns n boxed answer entries backed by their array.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
| --- | --- | --- |
| Time Complexity | O(U+n log U) | Initialize the U-value domain and process n entries. Each prefix query and update follows at most logarithmically many Fenwick indices. |
| Auxiliary Space | O(U) | The Fenwick tree stores U shifted value ranks, excluding output storage. |
| Output Space | O(n) | A fixed-size list view returns n boxed answer entries backed by their array. |

## 11. Quick Revision Notes

- Pattern: reverse sweep with a Fenwick frequency tree.
- Direct rank offset handles the bounded signed domain.
- Strictly smaller means query one below the rank.
- O(U+n log U) time, O(U) auxiliary space.
- Query the smaller suffix ranks, then insert the current rank.

## 12. References

- [LeetCode 315 — Count of Smaller Numbers After Self](https://leetcode.com/problems/count-of-smaller-numbers-after-self/description/)
