# LeetCode 485 — Max Consecutive Ones

## 1. Problem Statement

Return the length of the longest uninterrupted run of ones in a nonempty binary array. If it contains only zeros, return zero. Leave the array unchanged.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 485 |
| Difficulty | Easy |
| Primary Pattern | Arrays and Strings |
| Supporting Patterns | Run counting |
| Data Structures | Binary array and two counters |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/max-consecutive-ones/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `[1,1,0,1,1,1]` | 3 | The run after the zero is longer. |
| `[0,0]` | 0 | No one appears. |

### Constraints

- There are 1 through 100,000 entries. Every entry is zero or one.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

At each position, a one extends the immediately preceding run, while a zero ends it.

### 2.2 Pattern Recognition

The input asks for an uninterrupted run, with a single event that invalidates any continuation. A suffix length summarizes everything needed from the prefix.

### 2.3 Optimal Strategy

Update a running length during one pass. Increment for ones and reset for zeros, checking the maximum after each update.

### 2.4 Why This Approach?

The method checks every potential run endpoint without storing indices or revisiting an already counted run.

## 3. Interview Explanation

I’ll track the length of the run of ones ending at the current position. If I see a one, I increase the current count because that one extends the previous run. If I see a zero, I reset the count to zero because no run can continue across it. I also keep the largest count I’ve observed. Updating the best after each position matters for runs that reach the end of the input, since there might never be a zero to close them. Every possible run ends somewhere in the scan, so the largest suffix length is the answer. This takes one pass and just two counters.

## 4. Step-by-Step Algorithm

1. Initialize the current and best lengths to zero.
2. For each entry, increment current on one and reset it on zero.
3. Update best after the current length changes.
4. Return best after examining the full array.

## 5. Optimal Java Solution

```java
class Solution {
    public int findMaxConsecutiveOnes(int[] nums) {
        int run = 0;
        int best = 0;
        for (int value : nums) {
            run = value == 1 ? run + 1 : 0;
            best = Math.max(best, run);
        }
        return best;
    }
}
```

### Code Explanation

The stored current length measures the suffix at the most recently processed position, rather than the total count of ones.

## 6. Detailed Dry Run

### 6.1 Input

`nums=[1,1,0,1,1,1]`.

### 6.2 Initial State

Current 0 and best 0.

### 6.3 Execution Trace

| Index and value | Current length | Best |
| --- | --- | --- |
| 0,1 | 1 | 1 |
| 1,1 | 2 | 2 |
| 2,0 | 0 | 2 |
| 3,1 | 1 | 2 |
| 4,1 | 2 | 2 |
| 5,1 | 3 | 3 |

### 6.4 Final State and Output

Return 3.

## 7. Correctness Reasoning

Initially the empty prefix has no suffix of ones. On a one, the longest all-one suffix extends the prior suffix by one, and on zero it is empty. Thus the counter equals the exact all-one suffix length after each position. Any uninterrupted run is a suffix of the prefix ending there or shorter than that suffix, so the greatest observed suffix is globally optimal.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Single zero | `[0]` | 0 | No valid run. |
| No reset | `[1,1,1]` | 3 | The whole array qualifies. |
| Best comes first | `[1,1,0,1]` | 2 | Preserve the prior maximum. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Consecutive equal bits and no allowed edits imply a reset-on-break scan.

### 9.2 Problem-Solving Mental Model

Measure the longest valid sequence ending here before asking about the whole array.

### 9.3 Key Insight to Remember

A zero resets the suffix length but cannot erase the earlier maximum.

### 9.4 Common Mistakes and Pitfalls

Updating only on zero misses a trailing run. Counting all ones together ignores contiguity.

### 9.5 Interviewer Expectations

Explain the ending-run invariant and demonstrate behavior when the input ends on a one.

### 9.6 Pattern Transfer

LeetCode 1004 — Max Consecutive Ones III permits some zeros, replacing a hard reset with a bounded sliding window.

### 9.7 Memory Hook

Count each one and restart at each zero.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**Θ(n) worst case.** Examine all n entries once.

### 10.2 Space Complexity

**O(1) auxiliary.** Track current run length and the maximum. **O(1) output.** Return one length.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | Θ(n) worst case | Examine all n entries once. |
| Auxiliary Space | O(1) | Track current run length and the maximum. |
| Output Space | O(1) | Return one length. |

## 11. Quick Revision Notes

- Pattern — run-length counting.
- Invariant — current is the all-one suffix length.
- Boundary — all zeros give zero.
- Pitfall — update the maximum even at the final position.
- Time Θ(n) worst case. Auxiliary space O(1).
- Count each one and restart at each zero.

## 12. References

- [LeetCode 485 — Max Consecutive Ones](https://leetcode.com/problems/max-consecutive-ones/description/)
