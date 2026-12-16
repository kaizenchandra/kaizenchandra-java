# LeetCode 958 — Check Completeness of a Binary Tree

## 1. Problem Statement

Determine whether the binary tree is complete: all levels above its deepest are full, and nodes at the deepest level occupy a leftmost consecutive prefix of positions. The tree is unchanged.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 958 |
| Difficulty | Medium |
| Primary Pattern | Depth-First Search |
| Supporting Patterns | Implicit heap indexing, tree traversal |
| Data Structures | Recursion stack |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/check-completeness-of-a-binary-tree/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `[1,2,3,4,5,6]` | `true` | The last level's three nodes occupy its first three positions. |
| `[1,2,3,4,5,null,7]` | `false` | A gap occurs to the left of 7. |

### Constraints

- The tree has 1 through 100 nodes, and node values lie in `[1,1000]`. Values do not affect completeness.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

Number positions as in an array heap. A complete tree of n nodes occupies exactly positions zero through n−1, with no gaps.

### 2.2 Pattern Recognition

“All levels full except the last, filled left to right” is precisely a prefix of breadth-first positions. Implicit indexing lets a DFS verify that prefix without maintaining a whole level in memory.

### 2.3 Optimal Strategy

Count the nodes first. Then visit actual nodes with their array indices. Immediately reject a nonnull node at index n or more; assign left and right children indices 2i+1 and 2i+2.

### 2.4 Why This Approach?

No missing slots are stored. Checking bounds before computing child indices makes arithmetic safe even in a degenerate tree.

## 3. Interview Explanation

I would number the tree's possible positions the same way an array stores a binary heap. The root is zero, and each node at index i has children at two i plus one and two i plus two. Under that numbering a complete tree uses consecutive positions, because levels fill left to right. I first count the actual nodes, then make a second depth-first pass, giving every occupied position its index. If an occupied position is at or past the count, there is a hole somewhere before it, so I can reject immediately. If all n nodes have distinct indices below n, they must occupy that entire prefix. The method takes linear time and O(h) recursion space, and the index bound check keeps the arithmetic small.

## 4. Step-by-Step Algorithm

1. Recursively count nodes by adding one plus the sizes of both subtrees. A null subtree contributes zero.
2. Start checking the root at index zero with that total.
3. For a missing node return true. For a present node with index outside the prefix return false.
4. Recursively check its left and right children at indices 2i+1 and 2i+2, stopping after a failure.
5. Return the result of the root check.

## 5. Optimal Java Solution

```java
class Solution {
    public boolean isCompleteTree(TreeNode root) {
        return withinPrefix(root, 0, count(root));
    }

    private int count(TreeNode node) {
        if (node == null) {
            return 0;
        }
        return 1 + count(node.left) + count(node.right);
    }

    private boolean withinPrefix(TreeNode node, int index, int size) {
        if (node == null) {
            return true;
        }
        return index < size
                && withinPrefix(node.left, 2 * index + 1, size)
                && withinPrefix(node.right, 2 * index + 2, size);
    }
}
```

### Code Explanation

The first traversal serves only to derive the valid index ceiling. The second checks that ceiling before calculating child positions and uses Java's short-circuit evaluation to stop early.

## 6. Detailed Dry Run

### 6.1 Input

`root=[1,2,3,4,5,null,7]`.

### 6.2 Initial State

The node-count pass finds six nodes. The allowed index range is 0 through 5.

```mermaid
flowchart TD
    A["1 at index 0"] --> B["2 at index 1"]
    A --> C["3 at index 2"]
    B --> D["4 at index 3"]
    B --> E["5 at index 4"]
    C --> F["Missing index 5"]
    C --> G["7 at index 6: reject for n=6"]
```

### 6.3 Execution Trace

| Visited checked node | Index | Relevance | Decision |
| --- | --- | --- | --- |
| 1 | 0 | Nonnull | Continue |
| 2 | 1 | Nonnull | Continue |
| 4 | 3 | Nonnull | Both missing children pass |
| 5 | 4 | Nonnull | Both missing children pass |
| 3 | 2 | Nonnull | Check children |
| null left of 3 | 5 | Absent | Check passes locally |
| 7 | 6 | Occupied beyond prefix | Reject |

### 6.4 Final State and Output

Return false. Index 5 is empty but index 6 is occupied.

## 7. Correctness Reasoning

The indexing maps each path to a unique slot that agrees with level order. Completeness is equivalent to filling the first n slots. Thus any occupied index at least n proves incompleteness. Conversely, if all n distinct occupied indices are below n, all n available indices are used, so levels and the final leftmost prefix have the required shape.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Singleton | `[1]` | `true` | Index zero is the entire prefix. |
| Left child only | `[1,2]` | `true` | Final level is a left prefix. |
| Right child only | `[1,null,2]` | `false` | Index 2 lies outside the first two slots. |
| Complete partial last level | `[1,2,3,4,5,6]` | `true` | Positions 0 through 5 are filled. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Shape is defined by order of occupied positions, independent of values.

### 9.2 Problem-Solving Mental Model

Assign each possible position a stable integer. The node count tells where the valid consecutive prefix ends.

### 9.3 Key Insight to Remember

Completeness is equivalent to never finding an occupied heap index at or above the node count.

### 9.4 Common Mistakes and Pitfalls

Count nodes first, use the zero-based child formulas, and check presence before rejecting an index. Missing slots beyond the prefix are normal.

### 9.5 Interviewer Expectations

Explain the equivalence with a contiguous index prefix and include stack space and arithmetic bounds.

### 9.6 Pattern Transfer

Count Complete Tree Nodes (222) starts with the completeness guarantee and uses the resulting positional structure to recover the size.

### 9.7 Memory Hook

Count nodes, then check that each occupied position is less than the count.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(n).** A tree with n nodes is counted in one traversal and checked in at most one additional traversal.

### 10.2 Space Complexity

**O(h) auxiliary.** Each traversal uses a stack up to the height h. The two traversals run sequentially. **O(1) output.** Return a boolean.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(n) | A tree with n nodes is counted in one traversal and checked in at most one additional traversal. |
| Auxiliary Space | O(h) | Each traversal uses a stack up to the height h. The two traversals run sequentially. |
| Output Space | O(1) | Return a boolean. |

## 11. Quick Revision Notes

- Pattern: DFS and implicit heap indexing.
- Invariant: all n occupied positions must be in [0,n).
- Check index before deriving deeper child positions.
- Bounds: O(n) time and O(h) stack space.
- Hook: a complete tree fills a position prefix.
- Time O(n). Auxiliary space O(h).
- Count nodes, then check that each occupied position is less than the count.

## 12. References

- [LeetCode 958 — Check Completeness of a Binary Tree](https://leetcode.com/problems/check-completeness-of-a-binary-tree/description/)
