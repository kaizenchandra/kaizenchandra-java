# LeetCode 46 — Permutations

## 1. Problem Statement

Return every arrangement of the given distinct integers, each using all input values once. The outer order is arbitrary. The implementation swaps the input during traversal and restores its original order before returning.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 46 |
| Difficulty | Medium |
| Primary Pattern | Backtracking |
| Supporting Patterns | In-place swapping; enumeration |
| Data Structures | Input array, recursion stack, result lists |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/permutations/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `[1,2,3]` | Six distinct permutations | Each element appears once in each position across the appropriate branches. |
| `[0,1]` | `[[0,1],[1,0]]` | Two choices for the first slot. |

### Constraints

- `1 <= nums.length <= 6`, all values are distinct, and each is in `[-10,10]`.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

At depth i, the prefix holds the chosen order while the suffix contains exactly the unused values. Swapping one suffix value into slot i selects the next element without a visited set.

### 2.2 Pattern Recognition

All arrangements of distinct items require enumerating each ordering. The choice space can be represented by an ordered prefix and an unordered remaining suffix.

### 2.3 Optimal Strategy

For each depth, swap each remaining candidate into its next slot, recurse, and undo the swap afterward. Copy the array into a result list only when all slots are fixed.

### 2.4 Why This Approach?

The algorithm produces exactly one path per output and uses no auxiliary set or separate path array.

## 3. Interview Explanation

I’ll build the permutation from left to right. At each level I’ll treat the earlier slots as fixed and the rest of the array as the unused candidates. I’ll take each remaining candidate in turn, swap it into the next slot, and recurse to fill later slots. After the call returns, I’ll swap it back so the next candidate starts from the same state. When all positions are fixed, I’ll snapshot the current array into a result list. Because values are distinct, different choices at any position generate different prefixes, while every ordering is reachable. The dominant cost is writing n values for each of the n factorial answers. The recursion only needs linear scratch space.

## 4. Step-by-Step Algorithm

1. Start a recursive call at position zero with an empty result list.
2. At position n, create a list copy of the full array and append it.
3. Otherwise visit each candidate index at or after the position, swap it into the position, then recurse one slot deeper.
4. Undo the swap on return before trying another candidate.
5. Return the complete outer list.

## 5. Optimal Java Solution

```java
import java.util.ArrayList;
import java.util.List;

class Solution {
    public List<List<Integer>> permute(int[] nums) {
        List<List<Integer>> result = new ArrayList<>();
        generate(nums, 0, result);
        return result;
    }

    private void generate(int[] nums, int position, List<List<Integer>> result) {
        if (position == nums.length) {
            List<Integer> permutation = new ArrayList<>(nums.length);
            for (int value : nums) {
                permutation.add(value);
            }
            result.add(permutation);
            return;
        }

        for (int candidate = position; candidate < nums.length; candidate++) {
            swap(nums, position, candidate);
            generate(nums, position + 1, result);
            swap(nums, position, candidate);
        }
    }

    private void swap(int[] nums, int a, int b) {
        int saved = nums[a];
        nums[a] = nums[b];
        nums[b] = saved;
    }
}
```

### Code Explanation

A position describes the fixed prefix length. Swapping back preserves the same suffix available to sibling calls, while appending copies protects saved outputs from later swaps.

## 6. Detailed Dry Run

### 6.1 Input

`nums=[1,2,3]`.

### 6.2 Initial State

Position 0 and no fixed prefix.

```mermaid
flowchart TD
    R["Empty prefix"] --> A["Prefix 1"]
    R --> B["Prefix 2"]
    R --> C["Prefix 3"]
    A --> D["[1,2,3]"]
    A --> E["[1,3,2]"]
```

### 6.3 Execution Trace

| First slot choice | Remaining branch permutations | Restoration |
| --- | --- | --- |
| 1 | [1,2,3], [1,3,2] | Root swaps leave [1,2,3]. |
| 2 | [2,1,3], [2,3,1] | Undo slot 0 with 1. |
| 3 | [3,2,1], [3,1,2] | Undo slot 0 with 2. |

### 6.4 Final State and Output

Return the six emitted permutations, and the input is again `[1,2,3]`.

## 7. Correctness Reasoning

At position i, the prefix contains i distinct chosen values and the suffix contains all others. Any suffix swap chooses exactly one available value and extends the prefix while preserving the remaining set. Undoing restores the parent's options. Every complete ordering has a unique sequence of choices because values are distinct, and that choice is present at each recursive level. The algorithm therefore emits all permutations once.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Singleton | `[5]` | `[[5]]` | One complete path. |
| Two values | `[0,1]` | Two outputs | First swap changes order. |
| Maximum length | Six distinct values | 720 outputs | Complete enumeration at the bound. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

The requested output covers all full-length arrangements and values cannot be reused.

### 9.2 Problem-Solving Mental Model

Use the prefix to store decisions and the suffix to store available choices.

### 9.3 Key Insight to Remember

Swapping moves a value into the chosen prefix without duplicating it.

### 9.4 Common Mistakes and Pitfalls

Forgetting the undo changes sibling choices. Storing the mutable path itself corrupts previously emitted results.

### 9.5 Interviewer Expectations

Explain uniqueness, input restoration, and why materializing the result costs n times n factorial.

### 9.6 Pattern Transfer

LeetCode 78 — Subsets enumerates include/exclude choices; permutations instead choose the next unused value at every position.

### 9.7 Memory Hook

Choose by swap, recurse, then swap back.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**Θ(n·n!) worst case and output-sensitive.** There are n! leaves; writing each leaf copies n values. The number of partial choices is bounded by a constant times n!.

### 10.2 Space Complexity

**O(n) auxiliary.** Recursion holds at most n+1 frames, using the input array as the mutable path. **Θ(n·n!) output.** Store n! lists with n entries each.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | Θ(n·n!) worst case and output-sensitive | There are n! leaves; writing each leaf copies n values. The number of partial choices is bounded by a constant times n!. |
| Auxiliary Space | O(n) | Recursion holds at most n+1 frames, using the input array as the mutable path. |
| Output Space | Θ(n·n!) | Store n! lists with n entries each. |

## 11. Quick Revision Notes

- Pattern and state — fixed prefix and candidate suffix.
- Invariant — each suffix contains exactly the unused values.
- Boundary — emit only after fixing all slots.
- Pitfall — undo every candidate swap.
- Time Θ(n·n!) worst case and output-sensitive. Auxiliary space O(n).
- Choose by swap, recurse, then swap back.

## 12. References

- [LeetCode 46 — Permutations](https://leetcode.com/problems/permutations/description/)
