# LeetCode 503 — Next Greater Element II

## 1. Problem Statement

For each index of a circular array, return the first strictly greater value reached by moving right from that index and wrapping at the end. Return −1 at positions with no greater value on one full traversal. The input is unchanged.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 503 |
| Difficulty | Medium |
| Primary Pattern | Monotonic Stack |
| Supporting Patterns | Circular traversal; unresolved indices |
| Data Structures | Primitive index stack and result array |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/next-greater-element-ii/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `[1,2,1]` | `[2,-1,2]` | The last 1 finds its answer after wrapping. |
| `[3,3]` | `[-1,-1]` | Equality does not qualify. |

### Constraints

- `1 <= nums.length <= 10,000`, with values in `[-10^9,10^9]`.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

A second pass exposes rightward values that were before a position in the physical array. The stack can retain unresolved positions into that second pass.

### 2.2 Pattern Recognition

The task combines first-greater lookup with circular order. A virtual doubled scan and a monotonic stack avoid separately traversing from each position.

### 2.3 Optimal Strategy

Walk at most 2n−1 virtual positions. Pop and resolve every smaller pending value at the top with the current wrapped value. Only push during the initial physical pass.

### 2.4 Why This Approach?

Every original position needs one stack entry, and the wrap pass only resolves unfinished entries. No duplicated input array is allocated.

## 3. Interview Explanation

I’ll scan from left to right with a stack of unresolved positions. When I see a larger value, I pop every smaller value at the top and set its answer to the current value. That’s its first greater value because none of the earlier positions we scanned was able to resolve it. The circular part means I keep scanning from the beginning after reaching the end. I don’t push anything in that second pass; I only use those values to settle pending positions from the first pass. Each index goes onto the stack once and is removed at most once. So two virtual scans still take linear time and an index stack uses linear auxiliary space.

## 4. Step-by-Step Algorithm

1. Initialize all outputs to −1 and create an empty index stack.
2. Visit virtual positions 0 through 2n−2, mapping each to index modulo n.
3. While the current value is greater than the top's value, remove that index and store the current value as its result.
4. Push the mapped index only during the first n virtual positions.
5. Return all results, leaving unresolved slots at −1.

## 5. Optimal Java Solution

```java
import java.util.Arrays;

class Solution {
    public int[] nextGreaterElements(int[] nums) {
        int n = nums.length;
        int[] answers = new int[n];
        Arrays.fill(answers, -1);
        int[] stack = new int[n];
        int size = 0;

        for (int step = 0; step < 2 * n - 1; step++) {
            int index = step % n;
            while (size > 0 && nums[stack[size - 1]] < nums[index]) {
                answers[stack[--size]] = nums[index];
            }
            if (step < n) {
                stack[size++] = index;
            }
        }
        return answers;
    }
}
```

### Code Explanation

The bound 2n−2 supplies the final real index a full n−1 successors. A scanned value cannot resolve its own index because the comparison is strict.

## 6. Detailed Dry Run

### 6.1 Input

`nums=[1,2,1]`.

### 6.2 Initial State

Result `[-1,-1,-1]`, stack empty.

### 6.3 Execution Trace

| Virtual step | Value | Resolved | Stack after |
| --- | --- | --- | --- |
| 0 | 1 | none | [0] |
| 1 | 2 | index 0 gets 2 | [1] |
| 2 | 1 | none | [1,2] |
| 3 | 1 | none | [1,2] |
| 4 | 2 | index 2 gets 2 | [1] |

### 6.4 Final State and Output

Return `[2,-1,2]`. Neither occurrence of 2 can resolve itself.

## 7. Correctness Reasoning

Unresolved indices have nonincreasing values bottom to top. A new greater value pops exactly a suffix of eligible candidates; any candidate it pops has seen no earlier greater successor, or it would already have been removed. The second pass provides the wrapped successors in order. Each index is introduced during its own first visit, and all n−1 distinct following positions appear after it within the scan limit. Any readings beyond that individual first cycle merely repeat previously examined successor values. Thus a pop is the correct first answer and a retained index has none.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Singleton | `[5]` | [−1] | No other position exists. |
| Decreasing | `[3,2,1]` | [−1,3,3] | Both smaller positions need wraparound. |
| Equal | `[3,3]` | [−1,−1] | Strict greater condition. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

The required answer is the first larger value in a circular successor order.

### 9.2 Problem-Solving Mental Model

Resolve ordinary rightward candidates first, then feed wrapped values into the unresolved stack.

### 9.3 Key Insight to Remember

The second pass should supply answers without creating new queries.

### 9.4 Common Mistakes and Pitfalls

Pushing again during wrap duplicates pending indices. Using greater-or-equal incorrectly resolves ties and can match a value to itself.

### 9.5 Interviewer Expectations

Explain the virtual scan length and prove why a late wrap cannot invent an answer.

### 9.6 Pattern Transfer

LeetCode 496 — Next Greater Element I uses the same first-pass stack but no circular traversal.

### 9.7 Memory Hook

Scan around twice, push only the first time.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**Θ(n) worst case.** Touch at most 2n−1 virtual positions. Push each real index once and pop it at most once.

### 10.2 Space Complexity

**O(n) auxiliary.** A decreasing sequence of unresolved values can occupy the full stack. **Θ(n) output.** Return one next greater value per position.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | Θ(n) worst case | Touch at most 2n−1 virtual positions. Push each real index once and pop it at most once. |
| Auxiliary Space | O(n) | A decreasing sequence of unresolved values can occupy the full stack. |
| Output Space | Θ(n) | Return one next greater value per position. |

## 11. Quick Revision Notes

- Pattern and state — circular scan of a decreasing unresolved stack.
- Invariant — each pending position has not yet seen a greater successor.
- Boundary — a singleton keeps −1.
- Pitfall — never push during wraparound.
- Time Θ(n) worst case. Auxiliary space O(n).
- Scan around twice, push only the first time.

## 12. References

- [LeetCode 503 — Next Greater Element II](https://leetcode.com/problems/next-greater-element-ii/)
- [Oracle Java 21 Arrays documentation](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/Arrays.html)
