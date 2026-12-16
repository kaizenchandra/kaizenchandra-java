# LeetCode 480 — Sliding Window Median

## 1. Problem Statement

For every contiguous window of size k of `nums`, compute its median, returning medians in left-to-right order. For odd k take the middle sorted value. For even k average the two middle values. Results within `10⁻⁵` of the exact values are accepted. The array stays unchanged.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 480 |
| Difficulty | Hard |
| Primary Pattern | Sliding Window |
| Supporting Patterns | Ordered sets, two-part partition |
| Data Structures | Two TreeSets keyed by value and index |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/sliding-window-median/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `nums=[1,3,-1,-3,5,3,6,7], k=3` | `[1,-1,-1,3,5,6]` | Read the middle of each sorted triple. |
| `nums=[1,2,3,4], k=2` | `[1.5,2.5,3.5]` | Average the two entries per window. |

### Constraints

- `1 ≤ k ≤ nums.length ≤ 100,000`; values cover signed 32-bit integers.
- Average after widening to long to avoid overflow at the endpoints.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

A median separates a lower half from an upper half. Store both halves in ordered sets, using original indices as tie breakers so duplicates can be inserted and removed independently.

### 2.2 Pattern Recognition

The window requires insertion, exact removal, and access to the boundary between two sorted halves. A priority queue lacks fast arbitrary deletion through its ordinary remove API, while ordered trees support both identity deletion and boundary operations.

### 2.3 Optimal Strategy

Order indices by value, then index. Insert each new index into the appropriate half using the greatest lower value. Remove the expired index immediately, balance sizes by transferring boundary indices, and compute the median when the first full window is available.

### 2.4 Why This Approach?

Using exact deletion keeps space O(k) even for adversarial sequences. Balanced trees give deterministic logarithmic updates and clean duplicate handling.

## 3. Interview Explanation

I would maintain two ordered sets for the current window. One contains the lower half and the other the upper half. I store indices and order them by their values, breaking ties by index so equal values are still distinct and I can delete exactly the index that leaves. I insert based on the greatest item in the lower set and delete the expired index from whichever set owns it. Then I move boundary entries until the lower side has the same size as the upper side or one extra. A move across the boundary preserves the overall sorted partition. For odd windows the lower maximum is the median, and for even windows I average it with the upper minimum, widening before adding. The operations cost logarithmic time per step and store O(k) indices.

## 4. Step-by-Step Algorithm

1. Create two sets sharing an index comparator that compares values and then indices.
2. Insert the current index into lower if lower is empty or it sorts no later than its maximum. Otherwise insert into upper.
3. When index i is at least k, remove index i−k from its actual set.
4. Move the largest lower index to upper while lower is too large, and move the smallest upper index to lower while upper is larger.
5. For a full window, take lower's maximum for odd k or average the adjacent boundary values for even k.

## 5. Optimal Java Solution

```java
import java.util.Comparator;
import java.util.TreeSet;

class Solution {
    public double[] medianSlidingWindow(int[] nums, int k) {
        Comparator<Integer> order = (a, b) -> {
            int comparison = Integer.compare(nums[a], nums[b]);
            return comparison != 0 ? comparison : Integer.compare(a, b);
        };
        TreeSet<Integer> lower = new TreeSet<>(order);
        TreeSet<Integer> upper = new TreeSet<>(order);
        double[] medians = new double[nums.length - k + 1];

        for (int i = 0; i < nums.length; i++) {
            if (lower.isEmpty() || order.compare(i, lower.last()) <= 0) {
                lower.add(i);
            } else {
                upper.add(i);
            }
            if (i >= k && !lower.remove(i - k)) {
                upper.remove(i - k);
            }
            while (lower.size() > upper.size() + 1) {
                upper.add(lower.pollLast());
            }
            while (upper.size() > lower.size()) {
                lower.add(upper.pollFirst());
            }
            if (i >= k - 1) {
                int left = nums[lower.last()];
                medians[i - k + 1] = (k & 1) != 0 ? left : ((long) left + nums[upper.first()]) / 2.0;
            }
        }
        return medians;
    }
}
```

### Code Explanation

The sets contain indices, so `remove` names a particular occurrence. Each loop step adds a new item before deleting the old one, keeping the insertion partition valid. `(long) left + right` preserves the signed sum.

## 6. Detailed Dry Run

### 6.1 Input

`nums=[1,3,-1,-3,5], k=2`. Lists below show values ordered by the sets.

### 6.2 Initial State

Both sets are empty.

```mermaid
flowchart LR
    A["Insert new index and erase expired index"] --> B["Lower: smaller items"]
    A --> C["Upper: larger items"]
    B <-->|"Transfer boundary until balanced"| C
    B --> D["Read lower maximum and, for even k, upper minimum"]
    C --> D
```

### 6.3 Execution Trace

| Index | Inserted value | Expired value | Lower after rebalance | Upper after rebalance | Median |
| --- | --- | --- | --- | --- | --- |
| 0 | 1 | None | [1] | [] | Not full |
| 1 | 3 | None | [1] | [3] | 2.0 |
| 2 | −1 | 1 | [−1] | [3] | 1.0 |
| 3 | −3 | 3 | [−3] | [−1] | −2.0 |
| 4 | 5 | −1 | [−3] | [5] | 1.0 |

### 6.4 Final State and Output

Return `[2.0,1.0,-2.0,1.0]`.

## 7. Correctness Reasoning

The sets contain exactly the active indices after inserting the new and removing the expired one. Before rebalancing, all lower entries precede all upper entries because insertion chooses by the lower boundary and removal cannot break order. Moving a greatest lower or least upper entry preserves the partition. Rebalancing yields lower size ceil(k/2) at a full window, so the boundary indices supply exactly the required order statistics.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Singleton windows | `[2,-1], 1` | `[2.0,-1.0]` | No upper value is needed. |
| Duplicates cross boundary | `[2,2,2], 2` | `[2.0,2.0]` | Expiration deletes one identity. |
| Sum near min bound | `[-2147483648,-2147483648], 2` | `[-2147483648.0]` | Widen first. |
| Both signed extremes | `[-2147483648,2147483647], 2` | `[-0.5]` | Preserve fractional median. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Sliding medians combine dynamic order statistics with exact deletion and duplicates.

### 9.2 Problem-Solving Mental Model

Represent the order split with two invariants: every lower item precedes upper items, and the lower side owns any odd item.

### 9.3 Key Insight to Remember

Order by value and index so the same key serves comparisons and exact membership.

### 9.4 Common Mistakes and Pitfalls

A value-only set drops equal entries. Subtracting comparator operands or adding median endpoints in int can overflow.

### 9.5 Interviewer Expectations

Explain both invariants, the balance transfer rules, and why the space stays proportional to k.

### 9.6 Pattern Transfer

Find Median from Data Stream (295) keeps the same lower/upper boundary without a sliding deletion requirement.

### 9.7 Memory Hook

Keep two ordered halves and delete by original index.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(n log(k+1)).** With n values and window size k, each step does ordered insertion, at most two removal attempts, and a constant number of transfers. TreeSet comparison, endpoints, and updates take at most logarithmic time in k+1.

### 10.2 Space Complexity

**O(k) auxiliary.** The two trees store at most k+1 indices transiently, plus constant scalar state. **O(n − k + 1) output.** One double for each full window.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(n log(k+1)) | With n values and window size k, each step does ordered insertion, at most two removal attempts, and a constant number of transfers. TreeSet comparison, endpoints, and updates take at most logarithmic time in k+1. |
| Auxiliary Space | O(k) | The two trees store at most k+1 indices transiently, plus constant scalar state. |
| Output Space | O(n − k + 1) | One double for each full window. |

## 11. Quick Revision Notes

- Pattern: two balanced ordered sets in a sliding window.
- Lower is equal size or one larger.
- Order ties by index and widen before averaging.
- Bounds: O(n log(k+1)) time and O(k) auxiliary space.
- Hook: delete by identity, read the boundary.
- Time O(n log(k+1)). Auxiliary space O(k).
- Keep two ordered halves and delete by original index.

## 12. References

- [LeetCode 480 — Sliding Window Median](https://leetcode.com/problems/sliding-window-median/description/)
