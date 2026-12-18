# LeetCode 189 — Rotate Array

## 1. Problem Statement

Modify `nums` so that every element moves k positions to the right, wrapping around the end. The method returns no value. This implementation performs the rotation in place with constant extra storage.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 189 |
| Difficulty | Medium |
| Primary Pattern | Two Pointers |
| Supporting Patterns | Modular arithmetic; array reversal |
| Data Structures | Integer array |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/rotate-array/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `[1,2,3,4,5,6,7], k=3` | `[5,6,7,1,2,3,4]` | The three-element suffix moves to the front. |
| `[-1,-100,3,99], k=2` | `[3,99,-1,-100]` | Negative values are carried as ordinary elements. |

### Constraints

- `1 <= nums.length <= 100,000`, `0 <= k <= 100,000`.
- Values fit signed 32-bit integers. The follow-up asks for in-place rotation using constant additional space.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

Splitting at n−k leaves a prefix A and a suffix B. Rotating right changes AB into BA while preserving order within each part. Reversing the whole array flips both part order and internal order, and reversing each part again restores the interior ordering.

### 2.2 Pattern Recognition

A cyclic shift is a swap of two consecutive blocks. The in-place follow-up suggests expressing the swap as a handful of reversals.

### 2.3 Optimal Strategy

Reduce k modulo n. If movement remains, reverse the whole array, then reverse the first k slots and the rest independently.

### 2.4 Why This Approach?

The algorithm performs a constant number of passes with no allocations, unaffected by how many full wraps k represents.

## 3. Interview Explanation

A right rotation by k moves the last k values to the front and leaves both blocks internally ordered. I'll reduce k modulo the length first so whole-array rotations disappear. Now I need to exchange the original prefix with its suffix. If I reverse the entire array, the suffix comes to the front, but each block is internally reversed. I can fix that by reversing the first k entries and then the remaining entries. For example, a rotation by three places the last three values in front and restores their order with the first partial reversal. I can implement each reversal with two pointers and a temporary value, so the total work is linear and the extra space is constant.

## 4. Step-by-Step Algorithm

1. Reduce k using the remainder modulo the array length. Return immediately for zero.
2. Reverse the complete array.
3. Reverse indices 0 through k−1.
4. Reverse indices k through n−1. Each reversal swaps its endpoints until they meet or cross.

## 5. Optimal Java Solution

```java
class Solution {
    public void rotate(int[] nums, int k) {
        k %= nums.length;
        if (k == 0) {
            return;
        }

        reverse(nums, 0, nums.length - 1);
        reverse(nums, 0, k - 1);
        reverse(nums, k, nums.length - 1);
    }

    private void reverse(int[] nums, int left, int right) {
        while (left < right) {
            int value = nums[left];
            nums[left++] = nums[right];
            nums[right--] = value;
        }
    }
}
```

### Code Explanation

The first reversed block has exactly k entries, so the split uses inclusive indices `k-1` and `k`. Swapping copies integer values without doing arithmetic on them.

## 6. Detailed Dry Run

### 6.1 Input

`nums = [1,2,3,4,5,6,7]`, `k=10`.

### 6.2 Initial State

Length 7 and normalized k 3. The blocks are `[1,2,3,4]` and `[5,6,7]`.

### 6.3 Execution Trace

| Operation | Inclusive range | Swap pairs | Array after |
| --- | --- | --- | --- |
| Reverse all | `[0,6]` | (0,6), (1,5), (2,4) | `[7,6,5,4,3,2,1]` |
| Restore first block | `[0,2]` | (0,2) | `[5,6,7,4,3,2,1]` |
| Restore second block | `[3,6]` | (3,6), (4,5) | `[5,6,7,1,2,3,4]` |

### 6.4 Final State and Output

The last three elements now begin the array in their original order, followed by the old first four.

## 7. Correctness Reasoning

Modulo reduction preserves each destination because adding the whole length is a full wrap. For a normalized nonzero k, write the initial array as AB with B of length k. Full reversal gives reverse(B) followed by reverse(A). The second and third reversals restore B and A individually without moving them across the split. The final array is BA, the required rotation.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Singleton | `[4], k=100000` | `[4]` | Reduces to zero. |
| Exact wrap | `[1,2,3], k=3` | `[1,2,3]` | No changes. |
| Shift one | `[1,2,3], k=1` | `[3,1,2]` | The first block is a singleton. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

The shift is cyclic, and only two contiguous blocks exchange their locations.

### 9.2 Problem-Solving Mental Model

Express the final order as block concatenation and reason about how reversing each block changes it.

### 9.3 Key Insight to Remember

Full reversal puts each block in its destination range. Local reversal restores its order.

### 9.4 Common Mistakes and Pitfalls

Neglecting modulo makes the split invalid for large k. Using k as the first reversal's inclusive end crosses the boundary.

### 9.5 Interviewer Expectations

Prove both block order and internal order, and cover the zero-shift case.

### 9.6 Pattern Transfer

Reversal is useful for in-place block movement whenever mutual block order changes but each block's elements must keep their order.

### 9.7 Memory Hook

Reverse everything, then restore both blocks.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(n) worst case.** The full reversal and two disjoint partial reversals each cover at most n elements in total, and a rotation by a multiple of n returns immediately.

### 10.2 Space Complexity

**O(1) auxiliary.** Only bounds, indices, and a temporary swap value are used. **O(1) additional output.** The caller's array is the output.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(n) worst case | The full reversal and two disjoint partial reversals each cover at most n elements in total, and a rotation by a multiple of n returns immediately. |
| Auxiliary Space | O(1) | Only bounds, indices, and a temporary swap value are used. |
| Output Space | O(1) additional | The caller's array is the output. |

## 11. Quick Revision Notes

- Pattern and state — three two-pointer reversals.
- Invariant — after the first reversal each block is in its final region.
- Boundary — full rotations normalize to zero.
- Pitfall — the first restored block has length k.
- Time O(n) worst case. Auxiliary space O(1).
- Reverse everything, then restore both blocks.

## 12. References

- [LeetCode 189 — Rotate Array](https://leetcode.com/problems/rotate-array/description/)
