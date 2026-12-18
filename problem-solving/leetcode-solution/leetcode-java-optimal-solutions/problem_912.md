# LeetCode 912 — Sort an Array

## 1. Problem Statement

Sort the given integer array in ascending order and return it. Implement the sorting logic without built-in sort functions, meet the O(n log n) time requirement, and minimize extra storage. Duplicate and negative values are allowed. This implementation modifies the input.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 912 |
| Difficulty | Medium |
| Primary Pattern | Heap Sort |
| Supporting Patterns | In-place sorting, bottom-up heap construction |
| Data Structures | Input array as binary heap |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/sort-an-array/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `[5,2,3,1]` | `[1,2,3,5]` | Arrange all values in increasing order. |
| `[5,1,1,2,0,0]` | `[0,0,1,1,2,5]` | Retain every duplicate occurrence. |

### Constraints

- `1 ≤ nums.length ≤ 50,000` and `−50,000 ≤ nums[i] ≤ 50,000`.
- A deterministic O(n log n) worst-case bound with constant auxiliary storage meets the requirements.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

The maximum can be retrieved quickly from a heap. Use the array prefix for a max-heap and place each extracted maximum directly in its final position at the right.

### 2.2 Pattern Recognition

A strict time bound plus smallest extra space suggests an in-place heap. Leaving a sorted suffix lets extraction and storage share the original array.

### 2.3 Optimal Strategy

Build a max-heap by sifting down internal positions from last parent to root. Then exchange the root with the last active value, shrink the heap, and sift the new root down until the prefix is a heap again.

### 2.4 Why This Approach?

Heap sort makes its worst-case guarantee independent of input order. The array supplies all heap storage, and iterative repairs avoid stack space.

## 3. Interview Explanation

I would keep the unsorted prefix as a max-heap and build a sorted suffix from right to left. First I build the heap bottom up, starting at the last position that has a child. At each parent the children already head valid heaps, so I can repair that subtree by moving the parent value down through its larger child. The root then gives me the largest remaining value. I swap it into the last unsorted slot, shrink the active prefix, and repair the new root. After each extraction the suffix is sorted and every remaining value is no larger than it. When one active value remains the whole array is sorted. Heap construction costs linear time, and each extraction costs at most logarithmic time. The algorithm uses O(n log n) time and constant extra space because the repairs are iterative.

## 4. Step-by-Step Algorithm

1. For each internal index from the last parent to zero, restore its subtree with sift-down.
2. From the right end through index one, swap the heap root and current end.
3. Treat that end as excluded and restore the max-heap in the remaining prefix.
4. Return the same array.

## 5. Optimal Java Solution

```java
class Solution {
    public int[] sortArray(int[] nums) {
        for (int parent = nums.length / 2 - 1; parent >= 0; parent--) {
            siftDown(nums, parent, nums.length);
        }
        for (int end = nums.length - 1; end > 0; end--) {
            int maximum = nums[0];
            nums[0] = nums[end];
            nums[end] = maximum;
            siftDown(nums, 0, end);
        }
        return nums;
    }

    private void siftDown(int[] nums, int root, int size) {
        int value = nums[root];
        while (root < size / 2) {
            int child = 2 * root + 1;
            if (child + 1 < size && nums[child + 1] > nums[child]) {
                child++;
            }
            if (nums[child] <= value) {
                break;
            }
            nums[root] = nums[child];
            root = child;
        }
        nums[root] = value;
    }
}
```

### Code Explanation

Sift-down holds the displaced parent value in a local variable while moving larger children up. With zero-based positions, the left child is `2 × root + 1`, and `root < size / 2` means there is at least one child.

## 6. Detailed Dry Run

### 6.1 Input

`nums=[2,5,1,4,3]`.

### 6.2 Initial State

The last parent is index 1. The full active size is five.

```mermaid
flowchart TD
    A["Build heap from the last parent to the root"] --> B{"At least two active values?"}
    B -->|Yes| C["Put root at the right edge and shrink"]
    C --> D["Sift new root down in the prefix"]
    D --> B
    B -->|No| E["Return original array"]
```

### 6.3 Execution Trace

| Phase | Index or active size after swap | Array after repair | Sorted suffix |
| --- | --- | --- | --- |
| Build | Parent 1 | [2,5,1,4,3] | [] |
| Build | Parent 0 | [5,4,1,2,3] | [] |
| Extract 5 | 4 | [4,3,1,2,5] | [5] |
| Extract 4 | 3 | [3,2,1,4,5] | [4,5] |
| Extract 3 | 2 | [2,1,3,4,5] | [3,4,5] |
| Extract 2 | 1 | [1,2,3,4,5] | [2,3,4,5] |

### 6.4 Final State and Output

Return `[1,2,3,4,5]`.

## 7. Correctness Reasoning

Sift-down repairs a node whose child subtrees are heaps. Promoting the larger child preserves heap order above the displaced value, which is inserted when no child is larger. Bottom-up repairs meet this precondition for all internal nodes. Each extraction places the maximum active value immediately before the sorted suffix, and the repair operates only in the remaining prefix. Induction over extractions establishes sorted order and preserves the input multiset.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Single item | `[7]` | `[7]` | No build or extraction work. |
| Duplicates | `[5,1,1,2,0,0]` | `[0,0,1,1,2,5]` | Every occurrence is kept. |
| Descending and negative | `[4,0,-3,-5]` | `[-5,-3,0,4]` | Worst-case bound is independent of order. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

A deterministic upper bound and constant storage point to exploiting a heap within the array.

### 9.2 Problem-Solving Mental Model

Choose an extreme that can be placed irrevocably. Ask where the heap ends after removing it.

### 9.3 Key Insight to Remember

The active prefix is a heap. The suffix already contains the greatest values in order.

### 9.4 Common Mistakes and Pitfalls

Choose the larger existing child and pass the new exclusive heap size after a swap. The sorted suffix must stay outside the sift.

### 9.5 Interviewer Expectations

Derive heap insertion positions and justify the linear heap-build bound by summing node heights, rather than multiplying every node by worst-case height.

### 9.6 Pattern Transfer

Kth Largest Element in an Array (215) likewise exploits order statistics and can stop once the needed rank is known.

### 9.7 Memory Hook

Swap the maximum to the end and repair only the shrinking prefix.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(n log n).** For n values, bottom-up heap building takes O(n). Each of n−1 extractions uses a sift-down of at most O(log n).

### 10.2 Space Complexity

**O(1) auxiliary.** Sift-down is iterative and uses a constant set of index and value variables. **O(1) output.** The same array is returned with its elements sorted.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(n log n) | For n values, bottom-up heap building takes O(n). Each of n−1 extractions uses a sift-down of at most O(log n). |
| Auxiliary Space | O(1) | Sift-down is iterative and uses a constant set of index and value variables. |
| Output Space | O(1) | The same array is returned with its elements sorted. |

## 11. Quick Revision Notes

- Pattern: in-place max-heap sort.
- Invariant: heap prefix and a sorted, finalized suffix.
- Build bottom up, then shrink from the end.
- Bounds: O(n log n) time and O(1) auxiliary space.
- Hook: move max right, shrink, repair.
- Time O(n log n). Auxiliary space O(1).
- Swap the maximum to the end and repair only the shrinking prefix.

## 12. References

- [LeetCode 912 — Sort an Array](https://leetcode.com/problems/sort-an-array/description/)
