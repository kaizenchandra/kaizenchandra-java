# LeetCode 78 — Subsets

## 1. Problem Statement

Return the power set of an array of unique integers, including the empty subset and the full set. Each subset appears once. Subsets and their outer ordering can be arbitrary. The algorithm preserves both the input and the encounter order of chosen elements within each generated subset.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 78 |
| Difficulty | Medium |
| Primary Pattern | Arrays and Strings |
| Supporting Patterns | Power-set enumeration; iterative doubling |
| Data Structures | Nested output lists |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/subsets/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `[1,2]` | `[[],[1],[2],[1,2]]` | Each element may be included or omitted. |
| `[0]` | `[[],[0]]` | Empty and singleton are both required. |

### Constraints

- `1 <= nums.length <= 10`, values are between −10 and 10, and all values are distinct.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

After adding a new value, every prior subset has two versions: one unchanged and one with the new value included.

### 2.2 Pattern Recognition

“All subsets” means every independent include/exclude choice. A prefix-based power set can grow by doubling without exploring invalid states.

### 2.3 Optimal Strategy

Start with the empty subset. For each new number, remember the current result size, copy those existing subsets, and append the number to each copy. Keep the unchanged subsets too.

### 2.4 Why This Approach?

The sequence builds each output exactly once. The implementation uses no recursion stack and no separate mutable path beyond lists that become part of the output.

## 3. Interview Explanation

I’ll start with the power set of no elements, which is just the empty set. Now suppose I already have all subsets of a prefix. When I introduce the next value, every existing subset remains valid without it, and I can make one more subset by copying that subset and appending the new value. So the result doubles each round. I snapshot the old list size before the inner loop so that newly appended subsets aren’t reused in the same round. This covers every subset based on whether it contains the last value, and uniqueness follows from the distinct inputs. The time is proportional to the number of values in the output, which is n times two to the n in order of growth.

## 4. Step-by-Step Algorithm

1. Allocate the result list and seed it with an empty subset.
2. For each input value, save the result list's current size.
3. For each existing subset in that old prefix, allocate a list one element longer, copy the previous elements, and append the current value.
4. Append each expanded subset to the outer result. Return after all values are processed.

## 5. Optimal Java Solution

```java
import java.util.ArrayList;
import java.util.List;

class Solution {
    public List<List<Integer>> subsets(int[] nums) {
        List<List<Integer>> result = new ArrayList<>(1 << nums.length);
        result.add(List.of());

        for (int value : nums) {
            int oldSize = result.size();
            for (int i = 0; i < oldSize; i++) {
                List<Integer> previous = result.get(i);
                List<Integer> expanded = new ArrayList<>(previous.size() + 1);
                for (Integer element : previous) {
                    expanded.add(element);
                }
                expanded.add(value);
                result.add(expanded);
            }
        }
        return result;
    }
}
```

### Code Explanation

The old size prevents a newly appended list from being used to create a subset with the same value twice. Copies preserve already-completed subsets.

## 6. Detailed Dry Run

### 6.1 Input

`nums = [1,2,3]`.

### 6.2 Initial State

Result `[[]]`.

### 6.3 Execution Trace

| Incoming value | Old size | New subsets appended | Total size |
| --- | --- | --- | --- |
| 1 | 1 | `[1]` | 2 |
| 2 | 2 | `[2], [1,2]` | 4 |
| 3 | 4 | `[3], [1,3], [2,3], [1,2,3]` | 8 |

### 6.4 Final State and Output

The result contains all eight subsets, in prefix-doubling order.

## 7. Correctness Reasoning

The initial result is exactly the empty input's power set. At each stage, every subset either omits the new distinct value, giving an unchanged prior subset, or includes it, giving exactly one expansion of a prior subset. These classes are disjoint, and the expansion is injective because removing the new value recovers its source. The result is therefore complete and duplicate-free after the final step.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Singleton | `[0]` | `[[],[0]]` | Includes the empty set. |
| Negative values | `[-1,2]` | Four subsets | The choices depend only on index presence. |
| Maximum n | 10 distinct values | 1024 subsets | Confirms exact output growth. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Each distinct input value has an independent boolean choice and the result must enumerate every combination.

### 9.2 Problem-Solving Mental Model

Partition outputs by an element's inclusion before deciding how to generate them.

### 9.3 Key Insight to Remember

Adding a distinct item doubles the power set.

### 9.4 Common Mistakes and Pitfalls

Mutating an existing subset destroys the exclude case. Using the growing list size as the loop bound never finishes the current doubling correctly.

### 9.5 Interviewer Expectations

Derive the 2ⁿ subset count and the total number of stored element references.

### 9.6 Pattern Transfer

LeetCode 17 — Letter Combinations of a Phone Number uses the same iterative-product idea conceptually, with more than two options at some positions.

### 9.7 Memory Hook

Keep each subset and add a copy with the new value.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**Θ(n · 2ⁿ) output-sensitive.** The algorithm materializes 2ⁿ subsets containing n · 2ⁿ⁻¹ total values for n ≥ 1.

### 10.2 Space Complexity

**O(1) auxiliary.** Use scalar indices and one reference per iteration. Each new list is part of the output, with exact requested inner capacity. **Θ(n · 2ⁿ) output.** Store the subset lists, their element references, and the outer list.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | Θ(n · 2ⁿ) output-sensitive | The algorithm materializes 2ⁿ subsets containing n · 2ⁿ⁻¹ total values for n ≥ 1. |
| Auxiliary Space | O(1) | Use scalar indices and one reference per iteration. Each new list is part of the output, with exact requested inner capacity. |
| Output Space | Θ(n · 2ⁿ) | Store the subset lists, their element references, and the outer list. |

## 11. Quick Revision Notes

- Pattern and state — iterative include/exclude product.
- Invariant — the result is the exact power set of the processed prefix.
- Boundary — the empty subset is required.
- Pitfall — freeze the old result size for each expansion.
- Time Θ(n · 2ⁿ) output-sensitive. Auxiliary space O(1).
- Keep each subset and add a copy with the new value.

## 12. References

- [LeetCode 78 — Subsets](https://leetcode.com/problems/subsets/description/)
