# LeetCode 108 — Convert Sorted Array to Binary Search Tree

## 1. Problem Statement

Build and return a height-balanced binary search tree containing every value of a strictly increasing array. At every node the left and right subtree heights must differ by at most one. Multiple output shapes may be valid. Preserve the input array.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 108 |
| Difficulty | Easy |
| Primary Pattern | Divide and Conquer |
| Supporting Patterns | Binary search tree, median recursion |
| Data Structures | Output nodes and call stack |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/convert-sorted-array-to-binary-search-tree/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `[-10,-3,0,5,9]` | `[0,-10,5,null,-3,null,9]` | This is one valid balanced shape. |
| `[1,3]` | `[1,null,3]` | Lower middle is chosen as root. |

### Constraints

- `1 ≤ nums.length ≤ 10,000`; values are strictly increasing integers from −10,000 through 10,000.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

Choosing a middle element gives smaller values to the left and larger ones to the right, while leaving subtree sizes differing by at most one.

### 2.2 Pattern Recognition

Sorted order supplies both the BST partition rule and a median split. Balanced construction suggests subdividing index ranges recursively.

### 2.3 Optimal Strategy

Build an inclusive range. Return null for an empty range, otherwise create its lower-middle node and recursively fill the ranges on either side.

### 2.4 Why This Approach?

Index arithmetic avoids copying slices and each input element becomes exactly one node. The interval lengths halve, giving logarithmic recursion depth.

## 3. Interview Explanation

I would choose the middle value as the root because the array is sorted. Every value to its left belongs in the left subtree, and every value to its right belongs in the right subtree. The middle split leaves the two sides with sizes differing by at most one. I repeat the same rule recursively for each side, passing index boundaries rather than copying array ranges. An empty range returns null. This constructs every input value once, and the repeated central split makes subtree heights differ by at most one at each node. When the length is even, either middle can work, and this code chooses the lower one consistently. The time is O(n), the output has n nodes, and the recursion stack takes O(log n).

## 4. Step-by-Step Algorithm

1. Call the builder with indices 0 and nums.length−1.
2. Return null when low exceeds high.
3. Choose the lower midpoint and create its tree node.
4. Build its left and right subtrees from the ranges excluding the midpoint, then return the node.

## 5. Optimal Java Solution

```java
class Solution {
    public TreeNode sortedArrayToBST(int[] nums) {
        return build(nums, 0, nums.length - 1);
    }

    private TreeNode build(int[] nums, int low, int high) {
        if (low > high) {
            return null;
        }
        int middle = low + (high - low) / 2;
        TreeNode root = new TreeNode(nums[middle]);
        root.left = build(nums, low, middle - 1);
        root.right = build(nums, middle + 1, high);
        return root;
    }
}
```

### Code Explanation

The helper uses inclusive indices. Each recursive range omits the midpoint and shrinks strictly, so the singleton creates one node with two null children.

## 6. Detailed Dry Run

### 6.1 Input

`nums=[-10,-3,0,5,9]`.

### 6.2 Initial State

Build starts on range [0,4].

```mermaid
flowchart TD
    A["[0,4] → 0"] --> B["[0,1] → -10"]
    A --> C["[3,4] → 5"]
    B --> D["Right: -3"]
    C --> E["Right: 9"]
```

### 6.3 Execution Trace

| Range | Midpoint | Root value | Child ranges |
| --- | --- | --- | --- |
| [0,4] | 2 | 0 | [0,1] and [3,4] |
| [0,1] | 0 | −10 | Empty and [1,1] |
| [1,1] | 1 | −3 | Both empty |
| [3,4] | 3 | 5 | Empty and [4,4] |
| [4,4] | 4 | 9 | Both empty |

### 6.4 Final State and Output

Return the shape `[0,-10,5,null,-3,null,9]`. Its inorder traversal is the input and both root subtrees have height two.

## 7. Correctness Reasoning

Every midpoint creates a root larger than each element in its left range and smaller than each in its right range. Induction proves both children are BSTs and covers every array element once. Under this split, the larger child of a length-k range has size floor(k/2). Thus the constructed height is floor(log₂ k)+1 for k≥1 and zero for empty ranges. The two child sizes differ by at most one and their resulting heights also differ by at most one, proving balance at every node.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Singleton | `[0]` | `[0]` | Two empty child ranges. |
| Two values | `[1,3]` | `[1,null,3]` | Lower midpoint tie. |
| Three values | `[-2,0,4]` | `[0,-2,4]` | Both children present. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

A sorted array plus a height-balance requirement suggests repeated median roots.

### 9.2 Problem-Solving Mental Model

Use the midpoint for both value partitioning and height control.

### 9.3 Key Insight to Remember

A middle split simultaneously establishes BST order and near-equal subproblem sizes.

### 9.4 Common Mistakes and Pitfalls

Exclude the midpoint from both recursive ranges and handle empty intervals before indexing.

### 9.5 Interviewer Expectations

Prove both BST order and balance, and distinguish output storage from call stack.

### 9.6 Pattern Transfer

Convert Sorted List to Binary Search Tree (109) solves a related construction without random access.

### 9.7 Memory Hook

Make the middle the root, then recurse on its two sides.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(n).** Create one node per input element with constant local work.

### 10.2 Space Complexity

**O(log n) auxiliary.** Balanced index ranges halve at each recursion level. **O(n) output.** Return a tree containing n new nodes.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(n) | Create one node per input element with constant local work. |
| Auxiliary Space | O(log n) | Balanced index ranges halve at each recursion level. |
| Output Space | O(n) | Return a tree containing n new nodes. |

## 11. Quick Revision Notes

- Pattern is median divide and conquer.
- Pass inclusive indices and stop on empty ranges.
- Time O(n). Auxiliary space O(log n).
- Make the middle the root, then recurse on its two sides.

## 12. References

- [LeetCode 108 — Convert Sorted Array to Binary Search Tree](https://leetcode.com/problems/convert-sorted-array-to-binary-search-tree/description/)
