# LeetCode 136 — Single Number

## 1. Problem Statement

Every integer in a nonempty array occurs exactly twice except one integer, which occurs once. Return that single value in linear time and constant auxiliary space. The array stays unchanged.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 136 |
| Difficulty | Easy |
| Primary Pattern | Bit Manipulation |
| Supporting Patterns | XOR cancellation |
| Data Structures | Integer accumulator |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/single-number/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `[2,2,1]` | 1 | The copies of 2 cancel. |
| `[4,1,2,1,2]` | 4 | Duplicate values need not be adjacent. |

### Constraints

- `1 <= nums.length <= 30,000`, and each value lies in `[-30,000,30,000]`.
- Exactly one value occurs once; all other values occur twice.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

XOR is associative and commutative, and every identical pair XORs to zero. Applying it across the whole array cancels every pair without needing to locate them.

### 2.2 Pattern Recognition

An exact parity-of-occurrence guarantee and constant space suggest maintaining bit parity rather than counting values.

### 2.3 Optimal Strategy

Start from zero and XOR every element into the accumulator. The XOR of each paired value disappears, leaving the singleton.

### 2.4 Why This Approach?

XOR does not overflow, preserves signed bit patterns, and requires no mutable ordering or extra storage.

## 3. Interview Explanation

I’ll use the cancellation properties of XOR. XOR is associative and commutative, so I can combine the array in input order even though equal values might not sit next to each other. Two equal integers XOR to zero, and XOR with zero leaves a value unchanged. That means all the values that appear twice cancel in the running result. The one value without a partner is what remains. Another way to see it is that each bit of the result tracks the parity of that bit across the elements. The argument works the same way for negative values because XOR acts on the fixed-width bit representation. This is one pass and one integer of extra state.

## 4. Step-by-Step Algorithm

1. Initialize the accumulator to zero.
2. XOR every array value into it.
3. Return the accumulator after the entire scan.

## 5. Optimal Java Solution

```java
class Solution {
    public int singleNumber(int[] nums) {
        int result = 0;
        for (int value : nums) {
            result ^= value;
        }
        return result;
    }
}
```

### Code Explanation

The accumulator is the bitwise parity of the processed prefix. It may be negative or zero during the scan without affecting correctness.

## 6. Detailed Dry Run

### 6.1 Input

`nums=[4,1,2,1,2]`.

### 6.2 Initial State

XOR accumulator 0.

### 6.3 Execution Trace

| Value | Accumulator before | Accumulator after |
| --- | --- | --- |
| 4 | 0 | 4 |
| 1 | 4 | 5 |
| 2 | 5 | 7 |
| 1 | 7 | 6 |
| 2 | 6 | 4 |

### 6.4 Final State and Output

Return 4, the only value with odd occurrence count.

## 7. Correctness Reasoning

After reading any prefix, induction on the update gives the XOR of that prefix as the accumulator. For the full array, commutativity and associativity allow conceptually grouping paired values. Every pair contributes zero. Zero is the identity, so after removing all pair contributions, the total is the unique singleton's bit pattern.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Singleton | `[-1]` | −1 | Signed value preserved. |
| Zero singleton | `[2,0,2]` | 0 | A zero answer is valid. |
| Separated pairs | `[4,1,2,1,2]` | 4 | Pair adjacency is irrelevant. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Pairs should cancel independently of position, and only one unmatched value can remain.

### 9.2 Problem-Solving Mental Model

Find an associative operation whose duplicate application produces its identity.

### 9.3 Key Insight to Remember

XOR converts repeated pairs into zeros.

### 9.4 Common Mistakes and Pitfalls

Addition does not cancel equal pairs. Applying this unchanged when several values appear once gives their XOR, not those individual values.

### 9.5 Interviewer Expectations

State the occurrence guarantee and why cancellation works with arbitrary input order.

### 9.6 Pattern Transfer

LeetCode 268 — Missing Number uses XOR to cancel values common to the expected and actual index ranges.

### 9.7 Memory Hook

XOR everything and let pairs cancel.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**Θ(n) worst case.** XOR each of n elements exactly once.

### 10.2 Space Complexity

**O(1) auxiliary.** One running XOR accumulator. **O(1) output.** Return one integer.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | Θ(n) worst case | XOR each of n elements exactly once. |
| Auxiliary Space | O(1) | One running XOR accumulator. |
| Output Space | O(1) | Return one integer. |

## 11. Quick Revision Notes

- Pattern and state — XOR parity accumulator.
- Invariant — accumulator equals XOR of the scanned prefix.
- Boundary — zero and negative singletons are valid.
- Pitfall — the single-unpaired guarantee is essential.
- Time Θ(n) worst case. Auxiliary space O(1).
- XOR everything and let pairs cancel.

## 12. References

- [LeetCode 136 — Single Number](https://leetcode.com/problems/single-number/description/)
