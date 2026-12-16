# LeetCode 373 — Find K Pairs with Smallest Sums

## 1. Problem Statement

From two nondecreasing arrays, return the k pairs with smallest sums, taking one entry from each array. Equal values at different indices still represent separate pair choices. Keep each pair in original operand order and leave both arrays unchanged. Ties may be resolved by any choice among equally small indexed pairs.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 373 |
| Difficulty | Medium |
| Primary Pattern | Heap and Priority Queue |
| Supporting Patterns | K-way merge, sorted pair matrix |
| Data Structures | Min-heap of pair indices |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/find-k-pairs-with-smallest-sums/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `[1,7,11],[2,4,6],k=3` | `[[1,2],[1,4],[1,6]]` | The shortest row contributes all three. |
| `[1,1,2],[1,2,3],k=2` | `[[1,1],[1,1]]` | Distinct indices allow repeated value pairs. |

### Constraints

- Both lengths are from 1 through 100,000. Values lie between −10⁹ and 10⁹ and arrays are nondecreasing.
- `1 ≤ k ≤ 10,000` and k is at most the number of index pairs.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

Fixing one index produces a sorted stream of pair sums as the other index advances. Merge their heads to emit the smallest sums.

### 2.2 Pattern Recognition

A sorted Cartesian product plus a small requested output favors lazy k-way merging rather than materializing all pairs.

### 2.3 Optimal Strategy

Use the shorter array for rows and seed the first min(k,row count) heads. Pop the cheapest head, output its values in original order, and advance only that row.

### 2.4 Why This Approach?

The first k row starts already supply k pairs no larger than any omitted row's head. A heap therefore needs only the earlier rows.

## 3. Interview Explanation

I would think of the pair sums as a matrix. For each fixed index on one side, moving through the other sorted array gives a nondecreasing row. I keep the first unreturned pair of each active row in a min-heap. Removing the cheapest head gives the next smallest sum, and then I insert that row's next pair if it exists. I can limit the seed count to k, because if there are more rows, the first k row heads already give k sums no larger than any omitted row's first pair. I use the shorter array for rows to reduce heap space, remembering which side was swapped so output pairs keep their original order. This spends logarithmic heap work per result and never builds the Cartesian product.

## 4. Step-by-Step Algorithm

1. Choose the shorter input as the row array and remember whether the inputs were exchanged.
2. Seed the heap with column zero of the first min(k,row count) rows.
3. Remove the smallest indexed sum, append the pair in original array order, and enqueue the next column in that row if available.
4. Repeat until k pairs have been returned.

## 5. Optimal Java Solution

```java
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.PriorityQueue;

class Solution {
    private record Pair(int row, int col, long sum) {}

    public List<List<Integer>> kSmallestPairs(int[] nums1, int[] nums2, int k) {
        boolean swapped = nums1.length > nums2.length;
        int[] rows = swapped ? nums2 : nums1;
        int[] cols = swapped ? nums1 : nums2;
        PriorityQueue<Pair> heads = new PriorityQueue<>(Comparator.comparingLong(Pair::sum));
        for (int r = 0; r < Math.min(k, rows.length); r++) {
            heads.add(new Pair(r, 0, (long) rows[r] + cols[0]));
        }

        List<List<Integer>> answer = new ArrayList<>(k);
        while (answer.size() < k) {
            Pair next = heads.remove();
            int a = rows[next.row];
            int b = cols[next.col];
            answer.add(swapped ? List.of(b, a) : List.of(a, b));
            int col = next.col + 1;
            if (col < cols.length && answer.size() < k) {
                heads.add(new Pair(next.row, col, (long) a + cols[col]));
            }
        }
        return answer;
    }
}
```

### Code Explanation

A record keeps row, column, and sum. Long sum and comparator-based comparison avoid risky subtraction. No visited set is needed because each index pair has only one generating predecessor in its row.

## 6. Detailed Dry Run

### 6.1 Input

`nums1=[1,7,11], nums2=[2,4,6], k=3`.

### 6.2 Initial State

Row heads are (1,2) sum 3, (7,2) sum 9, and (11,2) sum 13.

```mermaid
flowchart LR
    A["Row 1: 3,5,7"] --> D["Heap of current heads"]
    B["Row 7: 9,11,13"] --> D
    C["Row 11: 13,15,17"] --> D
    D --> E["Emit 3, advance only the first row"]
```

### 6.3 Execution Trace

| Output | Removed sum | New head in that row |
| --- | --- | --- |
| [1,2] | 3 | [1,4], sum 5 |
| [1,4] | 5 | [1,6], sum 7 |
| [1,6] | 7 | None |

### 6.4 Final State and Output

Return `[[1,2],[1,4],[1,6]]`.

## 7. Correctness Reasoning

Within an active row, its pending head is no greater than any unreturned member. The minimum of all heads is therefore a global minimum among those rows, and inserting the successor restores the invariant. If rows were omitted, all pairs in each omitted row are at least its head, and at least k seeded heads are no greater. Thus a valid smallest k selection is available entirely in the seeded rows.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| One shorter side | `[1,3],[2],2` | `[[1,2],[3,2]]` | Pair order after exchanging roles. |
| Duplicate indices | `[1,1],[1],2` | `[[1,1],[1,1]]` | Preserve multiplicity. |
| Signed extremes | `[-1000000000],[1000000000],1` | `[[-1000000000,1000000000]]` | Exact ordering. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

A Cartesian product sorted along each row can be emitted by a heap of row heads.

### 9.2 Problem-Solving Mental Model

Pick an orientation that minimizes the number of streams and ask which streams can affect the first k answers.

### 9.3 Key Insight to Remember

Only the row just popped needs to advance.

### 9.4 Common Mistakes and Pitfalls

Preserve operand order, keep duplicates, and bound the seeded rows.

### 9.5 Interviewer Expectations

Prove both lazy merge correctness and the safety of omitting later rows.

### 9.6 Pattern Transfer

Merge k Sorted Lists (23) uses the same head-per-stream invariant.

### 9.7 Memory Hook

Merge sorted pair rows lazily.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(k log(h+1)).** Keep h=min(k,m,n) active pair rows for input lengths m and n. Each emitted pair removes one head and may add one successor.

### 10.2 Space Complexity

**O(h) auxiliary.** One live heap entry per seeded row. **O(k) output.** Return k pairs of values.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(k log(h+1)) | Keep h=min(k,m,n) active pair rows for input lengths m and n. Each emitted pair removes one head and may add one successor. |
| Auxiliary Space | O(h) | One live heap entry per seeded row. |
| Output Space | O(k) | Return k pairs of values. |

## 11. Quick Revision Notes

- Pattern is a bounded heap of pair-row heads. Keep the original operand order when presenting results.
- Time O(k log(h+1)). Auxiliary space O(h).
- Merge sorted pair rows lazily.

## 12. References

- [LeetCode 373 — Find K Pairs with Smallest Sums](https://leetcode.com/problems/find-k-pairs-with-smallest-sums/description/)
