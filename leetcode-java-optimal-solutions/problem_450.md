# LeetCode 450 — Delete Node in a BST

## 1. Problem Statement

Remove the node with the specified key from a valid BST, if it exists, and return the root of a valid BST containing the remaining keys. An absent key leaves the tree intact. The implementation rewires existing links.

### Problem Information

| Attribute | Details |
| --- | --- |
| LeetCode Number | 450 |
| Difficulty | Medium |
| Primary Pattern | Binary Search Tree |
| Supporting Patterns | Iterative search, subtree grafting |
| Data Structures | TreeNode references |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/delete-node-in-a-bst/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| root = [5,3,6,2,4,null,7], key = 3 | [5,4,6,2,null,null,7] | The deleted node's right child replaces it and adopts its left subtree. |
| root = [5], key = 5 | [] | Removing the only node returns null. |

### Constraints

- 0 ≤ node count ≤ 10,000. Node values are distinct, and values and key lie in [−100,000,100,000].
- The input is a valid BST. The follow-up asks for O(tree height) time.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

A node with zero or one child can be replaced directly. With two children, all keys in the left subtree are smaller than all keys in the right, so the left subtree can become the left child of the smallest node of the right subtree.

### 2.2 Pattern Recognition

The BST ordering lets the search exclude one subtree at each step. On deletion the new subtree must fit the same ancestor bounds while preserving the ordering of its retained keys.

### 2.3 Optimal Strategy

Find the target and its parent iteratively. If the target has a right child, promote that right subtree and attach the target's old left subtree at the promoted subtree's leftmost node. Otherwise promote the left child. Update the parent's pointer or return the replacement as the new root.

### 2.4 Why This Approach?

Grafting removes the actual target node and keeps all other nodes in valid order. It needs no recursive search or value copying.

## 3. Interview Explanation

I would first search for the key using the BST comparisons and remember its parent. If the key is absent I return the original root. To replace the target, I can promote its left subtree when there is no right subtree. If a right subtree exists, I promote that one. When the target also has a left subtree, I find the leftmost node of the promoted subtree and attach the old left subtree there. Every value in the old left subtree is less than every value in the right subtree, and that leftmost node has an empty left link. Finally I reconnect the parent, or return the replacement directly if I deleted the root. The work is bounded by the tree height.

## 4. Step-by-Step Algorithm

1. Search from the root, saving the parent before every comparison-based descent.
2. If no node matches, return the original root.
3. Choose its left child as replacement when no right child exists. Otherwise choose the right child and, when needed, attach the left subtree at that replacement's leftmost node.
4. Return the replacement if the target was the root. Otherwise update the matching child pointer of the saved parent and return the original root.

## 5. Optimal Java Solution

```java
class Solution {
    public TreeNode deleteNode(TreeNode root, int key) {
        TreeNode parent = null;
        TreeNode target = root;
        while (target != null && target.val != key) {
            parent = target;
            target = key < target.val ? target.left : target.right;
        }
        if (target == null) {
            return root;
        }

        TreeNode replacement = target.left;
        if (target.right != null) {
            replacement = target.right;
            if (target.left != null) {
                TreeNode leftmost = replacement;
                while (leftmost.left != null) {
                    leftmost = leftmost.left;
                }
                leftmost.left = target.left;
            }
        }
        if (parent == null) {
            return replacement;
        }
        if (parent.left == target) {
            parent.left = replacement;
        } else {
            parent.right = replacement;
        }
        return root;
    }
}
```

### Code Explanation

Parent comparison uses node identity to identify the child link. The leftmost node of the promoted subtree is guaranteed to have no left child, so its assignment cannot overwrite a retained subtree.

## 6. Detailed Dry Run

### 6.1 Input

root = [5,3,6,2,4,null,7], key = 3.

### 6.2 Initial State

current is root 5 and parent is null.

```mermaid
flowchart TD
    A["Before: 3"] --> B["2"]
    A --> C["4"]
    X["After: 4"] --> Y["2"]
```

### 6.3 Execution Trace

| Stage | Relevant node | Action |
| --- | --- | --- |
| Search | 5 | Go left and store parent 5 |
| Match | 3 | Save left subtree 2 and right subtree 4 |
| Graft | 4 | Attach node 2 as its left child |
| Reconnect | 5 | Replace left child 3 with 4 |

### 6.4 Final State and Output

Return root 5. Its final level order is [5,4,6,2,null,null,7].

## 7. Correctness Reasoning

BST search finds the matching node when present. A missing child replacement trivially preserves ordering. For two subtrees, let m be the smallest key in the right subtree. Every key in the old left subtree is less than every key in the right subtree, including all ancestors of m in that subtree. Grafting at m.left therefore satisfies the required bounds for the new link and all its ancestors. The old left and right subtrees together contain exactly the previous keys except the target and lie within the original target subtree's ancestor interval. Reconnecting them at the original parent edge preserves the full BST.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Empty tree | [], key 0 | [] | Search exits immediately. |
| Delete only node | [5], key 5 | [] | Root replacement may be null. |
| Absent key | [5,3,6], key 4 | [5,3,6] | No pointer changes. |
| Root with one child | [5,null,8], key 5 | [8] | The promoted subtree becomes the result. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Look for BST-guided lookup and a pointer replacement that must preserve ordered subtree bounds.

### 9.2 Problem-Solving Mental Model

Find an empty attachment point compatible with all keys of the detached subtree.

### 9.3 Key Insight to Remember

Every old left key fits below the minimum old right key.

### 9.4 Common Mistakes and Pitfalls

Return the replacement when deleting the root. Attach only at the promoted subtree's leftmost node.

### 9.5 Interviewer Expectations

Explain both the local attachment and why ancestors above the changed subtree still satisfy their bounds.

### 9.6 Pattern Transfer

Ordered subtree grafting also appears in BST split and join when one tree's keys precede every key in another.

### 9.7 Memory Hook

Promote right and graft left at its minimum.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(h) worst case.** Finding the target and walking to the leftmost node of its right subtree follow one root-to-descendant path of height at most h.

### 10.2 Space Complexity

**O(1) auxiliary.** Retain a constant number of references without recursion or new nodes. **O(1) output.** Return the possibly replaced root reference.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
| --- | --- | --- |
| Time Complexity | O(h) worst case | Finding the target and walking to the leftmost node of its right subtree follow one root-to-descendant path of height at most h. |
| Auxiliary Space | O(1) | Retain a constant number of references without recursion or new nodes. |
| Output Space | O(1) | Return the possibly replaced root reference. |

## 11. Quick Revision Notes

- Pattern: iterative BST search and link replacement.
- Zero or one child requires no graft.
- Target root deletion returns the promoted subtree.
- O(h) worst case time, O(1) auxiliary space.
- Promote right and graft left at its minimum.

## 12. References

- [LeetCode 450 — Delete Node in a BST](https://leetcode.com/problems/delete-node-in-a-bst/description/)
