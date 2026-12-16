# LeetCode 1480 — Running Sum of 1d Array

## 1. Problem Statement

Return the running sum array, where position i stores the sum of input entries from index zero through i inclusive. The selected implementation overwrites the input with those sums.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 1480 |
| Difficulty | Easy |
| Primary Pattern | Prefix Sum |
| Supporting Patterns | In-place accumulation |
| Data Structures | Input array |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/running-sum-of-1d-array/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `[1,2,3,4]` | `[1,3,6,10]` | Each entry adds the next value. |
| `[1,-1,2]` | `[1,0,2]` | Prefix sums may decrease. |

### Constraints

- `1 ≤ nums.length ≤ 1000`; entries lie between −10⁶ and 10⁶.
- Every prefix sum has magnitude at most 10⁹ and fits int.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

A prefix sum is the preceding prefix sum plus the newly included value.

### 2.2 Pattern Recognition

The output asks for every cumulative sum in order, and each state depends directly on the previous position.

### 2.3 Optimal Strategy

Keep index zero unchanged, then overwrite each later entry with itself plus the already computed previous prefix.

### 2.4 Why This Approach?

No original earlier value needs to be reread once included in the previous prefix. The result can reuse the input array without an extra accumulator or buffer.

## 3. Interview Explanation

I would scan the array from left to right. At index zero, the prefix sum is already the input value, so I leave that element alone. For each subsequent index I add the preceding element to the current value. Because the preceding element has already been converted, it represents the sum of every original element before this index. Adding the original current value gives the prefix through this index. Changing the earlier cells is safe because all their information is retained in that preceding prefix sum. Negative values need no special handling, and the largest possible absolute prefix under the constraints fits an int. This is O(n) time and uses constant additional space by returning the same array.

## 4. Step-by-Step Algorithm

1. Leave the first element as the sum of its one-element prefix.
2. For each following index, add the previous processed value to the current original value.
3. Return the same array with all entries updated.

## 5. Optimal Java Solution

```java
class Solution {
    public int[] runningSum(int[] nums) {
        for (int i = 1; i < nums.length; i++) {
            nums[i] += nums[i - 1];
        }
        return nums;
    }
}
```

### Code Explanation

Left-to-right order is essential because `nums[i-1]` must already be cumulative and `nums[i]` must still hold its original value.

## 6. Detailed Dry Run

### 6.1 Input

`nums=[3,-2,5,-1]`.

### 6.2 Initial State

Index zero stays at 3.

### 6.3 Execution Trace

| Index | Original current | Previous sum | Written sum |
| --- | --- | --- | --- |
| 1 | −2 | 3 | 1 |
| 2 | 5 | 1 | 6 |
| 3 | −1 | 6 | 5 |

### 6.4 Final State and Output

Return `[3,1,6,5]`.

## 7. Correctness Reasoning

The initial cell equals its prefix sum. If the previous cell contains the sum of the original first i values, adding the original value at i creates exactly the sum of the original first i+1 values. The forward scan maintains this invariant and produces every desired entry.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Singleton | `[9]` | `[9]` | No updates. |
| Zeros | `[0,0]` | `[0,0]` | Zero prefix retained. |
| Mixed signs | `[3,-2,5,-1]` | `[3,1,6,5]` | Negative increments work. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Each prefix adds exactly one new element to the preceding prefix.

### 9.2 Problem-Solving Mental Model

Use the already-computed previous prefix as state.

### 9.3 Key Insight to Remember

Overwriting is safe because earlier values are fully represented in the prior sum.

### 9.4 Common Mistakes and Pitfalls

Start at index one and disclose mutation.

### 9.5 Interviewer Expectations

Show the simple induction and check the int range.

### 9.6 Pattern Transfer

Range Sum Query - Immutable (303) uses prefix values as a reusable query representation.

### 9.7 Memory Hook

Previous running total plus this original value.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(n).** Perform one addition per index after the first of n input values.

### 10.2 Space Complexity

**O(1) auxiliary.** Use the array's previous slot as the running accumulator. **O(1) additional output.** Return the mutated input array.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(n) | Perform one addition per index after the first of n input values. |
| Auxiliary Space | O(1) | Use the array's previous slot as the running accumulator. |
| Output Space | O(1) additional | Return the mutated input array. |

## 11. Quick Revision Notes

- Pattern is an in-place prefix scan.
- The first element already is the first prefix.
- Time O(n). Auxiliary space O(1).
- Previous running total plus this original value.

## 12. References

- [LeetCode 1480 — Running Sum of 1d Array](https://leetcode.com/problems/running-sum-of-1d-array/description/)
