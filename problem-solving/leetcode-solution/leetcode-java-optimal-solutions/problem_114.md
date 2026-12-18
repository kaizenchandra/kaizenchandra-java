# LeetCode 114 — Flatten Binary Tree to Linked List

## 1. Problem Statement

Flatten the binary tree in place to a chain containing its original nodes in preorder: root, left subtree, right subtree. Use each node's right pointer as next and clear every left pointer. An empty tree remains empty.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 114 |
| Difficulty | Medium |
| Primary Pattern | Tree Traversal |
| Supporting Patterns | In-place preorder rewiring |
| Data Structures | Tree pointers |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/flatten-binary-tree-to-linked-list/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `[1,2,5,3,4,null,6]` | `1→2→3→4→5→6` | Follow the original preorder. |
| `[0]` | `0` | Single node already forms a chain. |

### Constraints

- There are 0 through 2000 nodes. Node values range from −100 through 100.
- The follow-up asks for in-place flattening with constant auxiliary storage.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

When a node has a left subtree, preorder needs to visit it before the right subtree. The original right subtree can be attached to the rightmost spine of that left subtree without losing earlier visits.

### 2.2 Pattern Recognition

An in-place preorder chain needs pointers for the deferred right subtree. Splicing that subtree onto the existing links avoids a traversal stack.

### 2.3 Optimal Strategy

At each node find the rightmost node in its current left subtree, attach the original right subtree there, move the left subtree to current.right, and clear current.left. Then advance on the right.

### 2.4 Why This Approach?

Each splice preserves preorder while finalizing one node's outgoing links. Unmaterialized preorder work stays connected in the tree rather than in an auxiliary stack.

## 3. Interview Explanation

I would flatten the tree by walking the right pointers as I build the final chain. When the current node has a left child, its preorder successor must be that left child. Before making the left child the new right link, I need a place to save the old right subtree. I follow the right spine of the left subtree to an empty right link and attach the old right subtree there. Preorder reaches that attachment after all the original left subtree nodes. Then I move the left subtree to current.right and clear current.left. Advancing to current.right visits the next node in preorder. The right-spine scans use original right edges at most once, so the work is linear and the auxiliary space is constant.

## 4. Step-by-Step Algorithm

1. Start current at the root and continue while it exists.
2. When current has a left child, follow right pointers from that left child to the rightmost node.
3. Attach current's old right subtree to that node, move current.left into current.right, and clear current.left.
4. Advance current to current.right.

## 5. Optimal Java Solution

```java
class Solution {
    public void flatten(TreeNode root) {
        for (TreeNode current = root; current != null; current = current.right) {
            if (current.left != null) {
                TreeNode predecessor = current.left;
                while (predecessor.right != null) {
                    predecessor = predecessor.right;
                }
                // Preserve the deferred subtree before overwriting current.right.
                predecessor.right = current.right;
                current.right = current.left;
                current.left = null;
            }
        }
    }
}
```

### Code Explanation

Saving the deferred right subtree through the predecessor link must happen before replacing the current right pointer. A node with no left subtree already points to its preorder successor.

## 6. Detailed Dry Run

### 6.1 Input

`root=[1,2,5,3,4,null,6]`.

### 6.2 Initial State

Current is 1. Its original left subtree is rooted at 2 and its original right subtree at 5.

```mermaid
flowchart LR
    A["1 with left 2 and right 5"] --> B["Attach 5 to 4.right"]
    B --> C["Set 1.right to 2; clear 1.left"]
    C --> D["Repeat at 2 to get 1→2→3→4→5→6"]
```

### 6.3 Execution Trace

| Current | Rightmost of left subtree | Rewire | Next |
| --- | --- | --- | --- |
| 1 | 4 | 4.right=5, 1.right=2, clear 1.left | 2 |
| 2 | 3 | 3.right=4, 2.right=3, clear 2.left | 3 |
| 3,4,5,6 | None | No further rewires | Walk to null |

### 6.4 Final State and Output

The right chain is `1→2→3→4→5→6` and every left pointer is null.

## 7. Correctness Reasoning

In preorder, the final subtree reached along the original left subtree's right spine is visited after its ancestors and their left subtrees. Adding a right subtree at the end of this spine visits it only after all original left nodes, even if the terminal spine node has left descendants. Moving the left subtree into the current right slot then preserves preorder of the unprocessed tree and leaves the current node correctly linked. A subsequent predecessor search starts in an untouched left subtree, so it does not traverse the earlier appended edge. An original right edge can appear on only one path that starts with an ancestor's left edge followed solely by right edges. These facts bound the scan work and prove every node is finalized in order.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Empty | `[]` | `[]` | Loop skipped. |
| Left chain | `[1,2,null,3]` | `1→2→3` | Move each left pointer. |
| Existing right chain | `[1,null,2,null,3]` | `1→2→3` | Only advance. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Preorder requires delaying the right subtree whenever a left child exists.

### 9.2 Problem-Solving Mental Model

Locate an unused pointer that retains the deferred right subtree in preorder order.

### 9.3 Key Insight to Remember

The right spine of the left subtree provides its deferred-right attachment point.

### 9.4 Common Mistakes and Pitfalls

Attach the original right subtree before overwriting its link, and clear every left pointer.

### 9.5 Interviewer Expectations

Explain why the splice preserves order and why the right-spine scans are amortized linear.

### 9.6 Pattern Transfer

Binary Tree Preorder Traversal (144) visits the same order without rewriting the tree.

### 9.7 Memory Hook

Attach old right after left, then move left into right.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(n).** Each of n nodes is visited along the evolving right chain, and original right edges traversed in predecessor searches are charged at most once.

### 10.2 Space Complexity

**O(1) auxiliary.** Only a traversal pointer and the current predecessor are needed. **O(1) output.** The result is written into the original node links.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(n) | Each of n nodes is visited along the evolving right chain, and original right edges traversed in predecessor searches are charged at most once. |
| Auxiliary Space | O(1) | Only a traversal pointer and the current predecessor are needed. |
| Output Space | O(1) | The result is written into the original node links. |

## 11. Quick Revision Notes

- Pattern is in-place preorder splicing.
- Keep the deferred right subtree reachable throughout.
- Time O(n). Auxiliary space O(1).
- Attach old right after left, then move left into right.

## 12. References

- [LeetCode 114 — Flatten Binary Tree to Linked List](https://leetcode.com/problems/flatten-binary-tree-to-linked-list/description/)
