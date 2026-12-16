# LeetCode 235 — Lowest Common Ancestor of a Binary Search Tree

## 1. Problem Statement

Given a BST and two distinct existing nodes p and q, return their lowest common ancestor, the deepest node whose subtree contains both. A node counts as its own ancestor for this definition. Preserve the tree.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 235 |
| Difficulty | Medium |
| Primary Pattern | Binary Search Tree |
| Supporting Patterns | Iterative ordered descent |
| Data Structures | Node pointer and target bounds |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/lowest-common-ancestor-of-a-binary-search-tree/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `root=[6,2,8,0,4,7,9,null,null,3,5], p=2, q=8` | `6` | The two nodes are on opposite sides of the root. |
| `root=[6,2,8,0,4,7,9,null,null,3,5], p=2, q=4` | `2` | One target is an ancestor of the other. |

### Constraints

- The BST has 2 through 100,000 nodes with distinct values in `[−10⁹,10⁹]`.
- p and q are different nodes and exist in the tree.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

If both target values lie strictly on the same side of the current node, their ancestor is also on that side. The first split or equality gives the deepest shared ancestor.

### 2.2 Pattern Recognition

A BST with two known targets permits directed descent based on their interval. Large possible height makes iteration preferable.

### 2.3 Optimal Strategy

Order the target values into low and high. While current lies below low, go right; when it lies above high, go left. Return the first current value inside the inclusive interval.

### 2.4 Why This Approach?

One descent is enough. The method avoids finding both full paths or searching irrelevant subtrees.

## 3. Interview Explanation

I would use the BST ordering instead of searching for both nodes independently. At each step I know the current subtree contains both targets. If the current value is larger than both target values, they all lie in its left subtree, so I go left. If it is smaller than both, I go right. When the current value lies between the targets, the paths diverge into different children unless the current node is itself one target. In either case it is their lowest common ancestor, because no single child subtree can contain both targets. I walk through at most one node per level, and an iterative pointer avoids recursion on a very skewed tree. The runtime is O(h) and auxiliary space is O(1).

## 4. Step-by-Step Algorithm

1. Compute the lower and upper of the two target values and start at the root.
2. Move right when current is smaller than the lower bound, and left when it exceeds the upper bound.
3. When current is inside the inclusive target interval, return that node.

## 5. Optimal Java Solution

```java
class Solution {
    public TreeNode lowestCommonAncestor(TreeNode root, TreeNode p, TreeNode q) {
        int low = Math.min(p.val, q.val);
        int high = Math.max(p.val, q.val);
        TreeNode current = root;
        while (true) {
            if (current.val < low) {
                current = current.right;
            } else if (current.val > high) {
                current = current.left;
            } else {
                return current;
            }
        }
    }
}
```

### Code Explanation

The inclusive range makes equality a stop case, which handles an ancestor target. Existence is guaranteed, so the traversal cannot proceed into null.

## 6. Detailed Dry Run

### 6.1 Input

`root=[6,2,8,0,4,7,9,null,null,3,5], p=3, q=5`.

### 6.2 Initial State

Target value interval is `[3,5]`; current starts at 6.

```mermaid
flowchart TD
    A["6: both targets smaller"] --> B["2: both targets larger"]
    B --> C["4: target paths split"]
    C --> D["3"]
    C --> E["5"]
```

### 6.3 Execution Trace

| Current | Relation to target interval | Step |
| --- | --- | --- |
| 6 | Above 5 | Move left to 2 |
| 2 | Below 3 | Move right to 4 |
| 4 | Inside [3,5] | Return node 4 |

### 6.4 Final State and Output

Return the original node holding 4.

## 7. Correctness Reasoning

Initially the root subtree contains both targets. If current lies outside their interval, ordering places both in the selected child subtree, preserving the invariant. Inside the interval, either current is a target or the targets lie in different child subtrees. Current is a common ancestor by the invariant and no deeper node can contain both. Therefore it is the LCA.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Targets on opposite sides | `[6,2,8], 2, 8` | `6` | Stop at the root. |
| Target as ancestor | `[6,2,8,0,4], 2, 4` | `2` | Equality counts. |
| Both in a branch | `[6,2,8,0,4], 0, 4` | `2` | Descend before splitting. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Search a BST for the first position where two target paths stop moving in the same direction.

### 9.2 Problem-Solving Mental Model

Maintain both targets in the current subtree and decide which child, if any, can keep that property.

### 9.3 Key Insight to Remember

The first split or matched target is the deepest shared node.

### 9.4 Common Mistakes and Pitfalls

Treat target equality as the answer, use a strict inequality for descent, and return the original node reference.

### 9.5 Interviewer Expectations

Explain why the first split is lowest and give height-dependent complexity rather than assuming balance.

### 9.6 Pattern Transfer

Lowest Common Ancestor of a Binary Tree (236) solves the same ancestor problem without BST ordering.

### 9.7 Memory Hook

Descend while both targets share a side; stop at the split.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(h).** With tree height h, visit at most one node per level. This is O(log n) for a balanced n-node tree and O(n) for a skewed one.

### 10.2 Space Complexity

**O(1) auxiliary.** Keep one traversal pointer and two target values. **O(1) output.** Return a reference to an existing node.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(h) | With tree height h, visit at most one node per level. This is O(log n) for a balanced n-node tree and O(n) for a skewed one. |
| Auxiliary Space | O(1) | Keep one traversal pointer and two target values. |
| Output Space | O(1) | Return a reference to an existing node. |

## 11. Quick Revision Notes

- Pattern: directed BST descent.
- All target values remain in the current subtree.
- An endpoint equality is an answer.
- Bounds: O(h) time and O(1) space.
- Hook: one side together, split means stop.
- Time O(h). Auxiliary space O(1).
- Descend while both targets share a side; stop at the split.

## 12. References

- [LeetCode 235 — Lowest Common Ancestor of a Binary Search Tree](https://leetcode.com/problems/lowest-common-ancestor-of-a-binary-search-tree/description/)
