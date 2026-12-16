# LeetCode 238 — Product of Array Except Self

## 1. Problem Statement

Return an array in which position i is the product of every element of `nums` except the element at i. Keep the result aligned with original positions. The method must run in linear time and may not divide. The input is unchanged.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 238 |
| Difficulty | Medium |
| Primary Pattern | Prefix Sum |
| Supporting Patterns | Prefix and suffix products |
| Data Structures | Integer input and output arrays |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/product-of-array-except-self/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `[1,2,3,4]` | `[24,12,8,6]` | The first position multiplies 2, 3, and 4. |
| `[-1,1,0,-3,3]` | `[0,0,9,0,0]` | Only the position of the single zero has a potentially nonzero answer. |

### Constraints

- `2 <= nums.length <= 100,000` and `-30 <= nums[i] <= 30`.
- Every prefix product, suffix product, and final answer fits a signed 32-bit integer.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

All the factors except index i split into the elements strictly before i and those strictly after i. These disjoint products can be built in opposite passes.

### 2.2 Pattern Recognition

An output for every omitted position suggests reusing aggregates across neighboring indices. The no-division requirement makes two directional aggregates naturally handle zero.

### 2.3 Optimal Strategy

Write each exclusive prefix product directly into the output. Scan backward with a rolling exclusive suffix product, multiplying it into each stored prefix.

### 2.4 Why This Approach?

The necessary n output slots also hold the intermediate left products. Neither zeros nor negative numbers need special branches.

## 3. Interview Explanation

For each answer position, I can separate the factors into everything before it and everything after it. I'll scan left to right and store each exclusive prefix product directly in the result array. The key is to write the current product before multiplying by the value at that index, because that value must be excluded from its own answer. Then I scan backward and keep a suffix product, again excluding the current index until after I write the result. Multiplying those two parts includes every value other than the current one. Zero values just participate in the products normally. That gives two linear passes and constant auxiliary storage beyond the output.

## 4. Step-by-Step Algorithm

1. Allocate the result and set the rolling prefix to 1.
2. For each position from left to right, store the current prefix and then multiply the prefix by the current input.
3. Set the rolling suffix to 1. From right to left, multiply each stored prefix by the current suffix, then multiply the suffix by the current input.
4. Return the completed array.

## 5. Optimal Java Solution

```java
class Solution {
    public int[] productExceptSelf(int[] nums) {
        int[] result = new int[nums.length];
        int prefix = 1;
        for (int i = 0; i < nums.length; i++) {
            result[i] = prefix;
            prefix *= nums[i];
        }

        int suffix = 1;
        for (int i = nums.length - 1; i >= 0; i--) {
            result[i] *= suffix;
            suffix *= nums[i];
        }
        return result;
    }
}
```

### Code Explanation

The multiplicative identity 1 handles a missing left or right range. The official bounds cover the running products as well as each prefix-by-suffix result.

## 6. Detailed Dry Run

### 6.1 Input

`nums = [2,-3,0,4]`.

### 6.2 Initial State

Output `[0,0,0,0]`, prefix 1.

### 6.3 Execution Trace

| Pass and index | Product before | Array slot written | Product after |
| --- | --- | --- | --- |
| Left 0 | 1 | 1 | 2 |
| Left 1 | 2 | 2 | -6 |
| Left 2 | -6 | -6 | 0 |
| Left 3 | 0 | 0 | 0 |
| Right 3 | 1 | 0 | 4 |
| Right 2 | 4 | -24 | 0 |
| Right 1 | 0 | 0 | 0 |
| Right 0 | 0 | 0 | 0 |

### 6.4 Final State and Output

Return `[0,0,-24,0]`. The input's zero only disappears from the product at index 2.

## 7. Correctness Reasoning

At the start of left-pass iteration i, prefix equals the product over indices below i. Writing it before updating gives the required exclusive prefix. By the symmetric invariant, the reverse pass sees exactly the product over indices above i. The two factors are disjoint and together contain every input position except i. Both invariants start at the multiplicative identity and hold after each multiplication.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Minimum length | `[2,-3]` | `[-3,2]` | The opposite entry is the entire answer. |
| Two zeros | `[0,4,0]` | `[0,0,0]` | Every output still includes zero. |
| Negative signs | `[-1,-2,-3]` | `[6,3,2]` | Products preserve parity of negatives. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

The requested output excludes one position and division is forbidden.

### 9.2 Problem-Solving Mental Model

Split the aggregate at the excluded index and ask which side can be reused across adjacent positions.

### 9.3 Key Insight to Remember

Each result slot starts as its left product and is completed by its right product.

### 9.4 Common Mistakes and Pitfalls

Multiplying by the current input before writing contaminates the output. Initializing either product to zero incorrectly zeroes the entire result.

### 9.5 Interviewer Expectations

Use exact exclusive invariants and account for output space separately.

### 9.6 Pattern Transfer

Prefix and suffix scans apply when an associative aggregate must combine two ranges around an excluded index.

### 9.7 Memory Hook

Write the left product, then multiply the right product.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**Θ(n) worst case.** Two linear passes over n entries. Writing the n answers itself takes linear time.

### 10.2 Space Complexity

**O(1) auxiliary.** The rolling prefix and suffix require constant space beyond the output. **Θ(n) output.** The result is an array of n integers.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | Θ(n) worst case | Two linear passes over n entries. Writing the n answers itself takes linear time. |
| Auxiliary Space | O(1) | The rolling prefix and suffix require constant space beyond the output. |
| Output Space | Θ(n) | The result is an array of n integers. |

## 11. Quick Revision Notes

- Pattern and state — exclusive directional products.
- Invariant — the rolling product always excludes the current position.
- Boundary — an empty side contributes 1.
- Pitfall — update the rolling product after using it.
- Time Θ(n) worst case. Auxiliary space O(1).
- Write the left product, then multiply the right product.

## 12. References

- [LeetCode 238 — Product of Array Except Self](https://leetcode.com/problems/product-of-array-except-self/description/)
