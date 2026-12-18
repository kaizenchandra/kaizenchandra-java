# LeetCode 907 — Sum of Subarray Minimums

## 1. Problem Statement

Add the minimum value of every nonempty contiguous subarray of `arr`. Return the sum modulo `1,000,000,007`. The input remains unchanged.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 907 |
| Difficulty | Medium |
| Primary Pattern | Monotonic Stack |
| Supporting Patterns | Contribution counting |
| Data Structures | Primitive index stack |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/sum-of-subarray-minimums/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `[3,1,2,4]` | `17` | The ten subarrays contribute minima 3, 1, 2, 4, 1, 1, 2, 1, 1, and 1. |
| `[2,2]` | `6` | Both singletons and the whole array have minimum 2. |

### Constraints

- `1 ≤ arr.length ≤ 30,000` and `1 ≤ arr[i] ≤ 30,000`.
- Contributions are products of two span lengths and a value, so use long.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

Assign each subarray to its rightmost minimum. An index owns starts after its previous strictly smaller value and ends before its next smaller-or-equal value.

### 2.2 Pattern Recognition

A sum over all subarrays can be inverted into contributions per position. Nearest blocking indices and tie-sensitive spans indicate a monotonic stack.

### 2.3 Optimal Strategy

Keep an increasing stack of indices. Pop while the incoming value is at most the top value. Each pop finds the right blocker and exposes a strictly smaller left blocker, allowing independent multiplication of start and end counts. Flush at the virtual index n.

### 2.4 Why This Approach?

This computes each contribution in one pass, with duplicate values assigned consistently. The virtual end closes all remaining intervals without introducing an actual array value.

## 3. Interview Explanation

I would count how many subarrays choose each value as their minimum instead of listing subarrays. To handle equal minima, I assign each subarray to its rightmost minimum. For a chosen index, the previous strictly smaller value blocks the left side, and the next smaller or equal value blocks the right side. Any start and end within those limits can pair. I find both limits with one increasing stack. When an incoming value is smaller or equal, I pop the top index. The incoming index is the first right blocker and the new top gives the left blocker. Then I multiply the lengths of the two allowed spans and the value, using long arithmetic before taking the modulus. Every index enters and leaves once, so time and worst-case stack space are linear.

## 4. Step-by-Step Algorithm

1. Create an empty primitive stack and initialize the modular total.
2. For each real index followed by a virtual end index, pop while the current value is no greater than the top value or the virtual end has been reached.
3. For each popped index, read the new stack top or −1 as its left boundary. Compute and add its value times the two span lengths.
4. Push the index only when real. Return the reduced total after the virtual end flush.

## 5. Optimal Java Solution

```java
class Solution {
    public int sumSubarrayMins(int[] arr) {
        int[] stack = new int[arr.length];
        int size = 0;
        long sum = 0;
        long modulus = 1_000_000_007;
        for (int right = 0; right <= arr.length; right++) {
            while (size > 0 && (right == arr.length || arr[stack[size - 1]] >= arr[right])) {
                int index = stack[--size];
                int left = size == 0 ? -1 : stack[size - 1];
                sum = (sum + (long) arr[index] * (index - left) * (right - index)) % modulus;
            }
            if (right < arr.length) {
                stack[size++] = right;
            }
        }
        return (int) sum;
    }
}
```

### Code Explanation

The stack contains strictly increasing values. A greater-or-equal pop treats a later equal value as a right blocker. Long conversion happens before multiplying the two spans.

## 6. Detailed Dry Run

### 6.1 Input

`arr=[3,1,2,1]`.

### 6.2 Initial State

Stack is empty and the sum is zero.

### 6.3 Execution Trace

| Right index | Popped index | Previous smaller index | Contribution | Sum after action |
| --- | --- | --- | --- | --- |
| 0 | None | — | 0 | 0 |
| 1 | 0 | −1 | 3×1×1=3 | 3 |
| 2 | None | — | 0 | 3 |
| 3 | 2 | 1 | 2×1×1=2 | 5 |
| 3 | 1 | −1 | 1×2×2=4 | 9 |
| 4, virtual end | 3 | −1 | 1×4×1=4 | 13 |

### 6.4 Final State and Output

Return 13. The subarrays containing both 1 values are attributed to index 3.

## 7. Correctness Reasoning

The first smaller-or-equal value to the right is precisely what triggers a pop. The previous index on the stack is the nearest strictly smaller value on the left: indices that are removed beforehand are replaced as candidates by later indices with smaller or equal values. Thus each pop calculates the boundaries appropriate for the rightmost-minimum tie convention. Starts and ends inside the spans form exactly its assigned subarrays. Each subarray has one rightmost minimum, so summing contributions counts it once.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| One item | `[5]` | `5` | The virtual end flushes it. |
| Equal minima | `[2,2]` | `6` | Asymmetric comparisons count one owner. |
| Increasing | `[1,2,3]` | `10` | All indices survive until the flush. |
| Decreasing | `[3,2,1]` | `10` | Most pops happen at a real index. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Look for aggregate min/max values over all subarrays and nearest elements that block each contribution.

### 9.2 Problem-Solving Mental Model

Pick a tie convention first, then ask what ranges of start and end keep this index in charge.

### 9.3 Key Insight to Remember

Previous strictly smaller and next smaller-or-equal make the minimum owner unique.

### 9.4 Common Mistakes and Pitfalls

Using the same inequality strictness on both sides miscounts duplicates. Flush the last indices and widen before multiplication.

### 9.5 Interviewer Expectations

Explain the span product and why amortized stack work is linear.

### 9.6 Pattern Transfer

Largest Rectangle in Histogram (84) also finds boundaries by monotonic stack, but uses their width for a maximum rather than multiplying start and end counts.

### 9.7 Memory Hook

Pop to find two blockers, then multiply the two endpoint counts.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(n).** With n values, each index enters once and leaves once. Each pop computes one contribution. Reading all values is necessary in the worst case.

### 10.2 Space Complexity

**O(n) auxiliary.** The stack can contain n indices. **O(1) output.** Return one modular sum.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(n) | With n values, each index enters once and leaves once. Each pop computes one contribution. Reading all values is necessary in the worst case. |
| Auxiliary Space | O(n) | The stack can contain n indices. |
| Output Space | O(1) | Return one modular sum. |

## 11. Quick Revision Notes

- Pattern: monotonic index stack.
- Tie rule: rightmost minimum owns the interval.
- Flush at n and multiply in long.
- Bounds: O(n) time and O(n) space.
- Hook: blockers give contribution spans.
- Time O(n). Auxiliary space O(n).
- Pop to find two blockers, then multiply the two endpoint counts.

## 12. References

- [LeetCode 907 — Sum of Subarray Minimums](https://leetcode.com/problems/sum-of-subarray-minimums/description/)
