# LeetCode 268 — Missing Number

## 1. Problem Statement

An array of n distinct values has been drawn from the integers 0 through n inclusive, with exactly one value missing. Return the missing number without modifying the input.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 268 |
| Difficulty | Easy |
| Primary Pattern | Bit Manipulation |
| Supporting Patterns | XOR cancellation; complete index range |
| Data Structures | Array and one scalar |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/missing-number/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `[3,0,1]` | 2 | All other integers in 0 through 3 occur. |
| `[0,1]` | 2 | The missing value may be n. |

### Constraints

- `n == nums.length`, `1 <= n <= 10,000`, and every entry lies in `[0,n]`.
- All entries are unique. The follow-up asks for linear time and constant extra space.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

XOR the full expected range with the actual values. All present integers occur once in each side and cancel, while the missing one occurs only in the expected range.

### 2.2 Pattern Recognition

The input is a distinct subset of a known consecutive domain, and only one element is absent. Pairwise cancellation isolates the unmatched value.

### 2.3 Optimal Strategy

Initialize the accumulator with n. In one pass XOR every index 0 through n−1 and its array value into that accumulator.

### 2.4 Why This Approach?

This processes the whole expected domain without constructing it and avoids summation overflow concerns.

## 3. Interview Explanation

I’ll compare the set we expect with the set we actually have using XOR. The expected range is zero through n, while the array has n of those values. Every present number will appear twice across the two sets and cancel. The missing one appears only in the expected range and stays in the result. I can combine both ranges in one loop by XORing the current index and its array entry together. Since the loop indices only reach n minus one, I start the accumulator with n to cover the final expected value. The input order doesn’t matter because XOR is associative and commutative. This takes one pass and constant extra space.

## 4. Step-by-Step Algorithm

1. Set the result accumulator to the input length n.
2. For each index i from zero through n−1, XOR i and nums[i] into the accumulator.
3. Return the remaining accumulator.

## 5. Optimal Java Solution

```java
class Solution {
    public int missingNumber(int[] nums) {
        int result = nums.length;
        for (int i = 0; i < nums.length; i++) {
            result ^= i ^ nums[i];
        }
        return result;
    }
}
```

### Code Explanation

The initial n covers the only expected value that is absent from the loop indices. Zero is handled normally by XOR identity.

## 6. Detailed Dry Run

### 6.1 Input

`nums=[3,0,1]`.

### 6.2 Initial State

Accumulator starts at 3.

### 6.3 Execution Trace

| Index | Array value | Operation | Accumulator after |
| --- | --- | --- | --- |
| 0 | 3 | 3 xor 0 xor 3 | 0 |
| 1 | 0 | 0 xor 1 xor 0 | 1 |
| 2 | 1 | 1 xor 2 xor 1 | 2 |

### 6.4 Final State and Output

Return 2, the only uncanceled expected value.

## 7. Correctness Reasoning

Each iteration adds one expected index and one actual value to the aggregate. After n steps, the initialized n and the indices yield the entire expected domain. Commutativity lets pairs of equal present values cancel to zero. The missing value is the sole unpaired element, so the final XOR equals it.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Missing zero | `[1]` | 0 | The identity element can be the correct answer. |
| Missing n | `[0,1]` | 2 | Initialization is necessary. |
| Interior gap | `[3,0,1]` | 2 | Handles arbitrary order. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

There is exactly one missing value from a precisely known range, with no duplicates.

### 9.2 Problem-Solving Mental Model

Combine expected and actual elements using an operation that erases equal pairs.

### 9.3 Key Insight to Remember

The array index stream provides all expected values except n.

### 9.4 Common Mistakes and Pitfalls

Starting from zero omits n. Applying the method to duplicates or multiple missing values would no longer isolate one element.

### 9.5 Interviewer Expectations

Explain pair cancellation and boundary values, including a zero answer.

### 9.6 Pattern Transfer

LeetCode 136 — Single Number uses the same XOR cancellation for pairs within one input.

### 9.7 Memory Hook

XOR the expected range against the observed values.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**Θ(n) worst case.** Combine n array entries and expected indices in one pass.

### 10.2 Space Complexity

**O(1) auxiliary.** One XOR accumulator and a loop index. **O(1) output.** Return one missing number.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | Θ(n) worst case | Combine n array entries and expected indices in one pass. |
| Auxiliary Space | O(1) | One XOR accumulator and a loop index. |
| Output Space | O(1) | Return one missing number. |

## 11. Quick Revision Notes

- Pattern and state — one XOR accumulator initialized with n.
- Invariant — accumulator combines all expected and observed entries seen so far.
- Boundary — the answer can be 0 or n.
- Pitfall — include the final value n before looping.
- Time Θ(n) worst case. Auxiliary space O(1).
- XOR the expected range against the observed values.

## 12. References

- [LeetCode 268 — Missing Number](https://leetcode.com/problems/missing-number/description/)
