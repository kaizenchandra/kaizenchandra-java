# LeetCode 105 — Construct Binary Tree from Preorder and Inorder Traversal

## 1. Problem Statement

Construct the binary tree whose preorder and inorder traversals are the given arrays. Preorder lists root, left, right; inorder lists left, root, right. Return its root. Values are distinct, the pair is valid, and neither input array is modified.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 105 |
| Difficulty | Medium |
| Primary Pattern | Tree Traversal |
| Supporting Patterns | Iterative construction, stack |
| Data Structures | Stack of nodes, two traversal positions |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/construct-binary-tree-from-preorder-and-inorder-traversal/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `preorder=[3,9,20,15,7], inorder=[9,3,15,20,7]` | `[3,9,20,null,null,15,7]` | The traversals uniquely fix the left and right groups. |
| `preorder=[-1], inorder=[-1]` | `[-1]` | Only the root is present. |

### Constraints

- `1 ≤ preorder.length == inorder.length ≤ 3000`; values are in `[−3000,3000]`.
- Each traversal has unique values and both describe the same binary tree.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

Preorder tells which node to create next. Inorder tells when a pending node's left subtree is complete and control can move to a right subtree.

### 2.2 Pattern Recognition

A paired traversal order allows stack simulation of an inorder recursion rather than repeated segment scans or a lookup map.

### 2.3 Optimal Strategy

Push the root and scan the remaining preorder values. If the stack top differs from the next inorder value, attach the next preorder node as a left child. Otherwise pop all consecutive matches against inorder, advancing the inorder cursor, then attach the next preorder node as the right child of the last match.

### 2.4 Why This Approach?

Each traversal is consumed monotonically. The stack only retains nodes whose inorder position has not yet been consumed, and the iterative algorithm handles long skewed paths.

## 3. Interview Explanation

I would read preorder to decide when to create each node, because it gives the root first and then the children. I keep a stack of pending ancestors and an index into inorder. If the current stack top is not the next inorder value, I have not reached that node's inorder visit, so preorder's next node must go to its left. If the top matches, its left part is complete. I pop it and advance inorder, and I keep popping while the next ancestor also matches. The next preorder node then belongs as the right child of the last popped node. I push that new node and repeat. The arrays are valid with unique values, so each comparison identifies one node exactly. Each node is pushed and popped once, giving linear time and a stack proportional to tree height.

## 4. Step-by-Step Algorithm

1. Create the root from preorder index zero. Push it and set the inorder cursor to zero.
2. For each later preorder value, create its node and inspect the pending stack top.
3. If that top differs from the current inorder value, attach the new node to its left.
4. Otherwise pop and consume every matching inorder value at the top. Attach the new node to the right of the last one popped.
5. Push the new node and return the root after all preorder values have been used.

## 5. Optimal Java Solution

```java
import java.util.ArrayDeque;

class Solution {
    public TreeNode buildTree(int[] preorder, int[] inorder) {
        TreeNode root = new TreeNode(preorder[0]);
        ArrayDeque<TreeNode> pending = new ArrayDeque<>();
        pending.push(root);
        int nextInorder = 0;

        for (int i = 1; i < preorder.length; i++) {
            TreeNode child = new TreeNode(preorder[i]);
            TreeNode parent = pending.peek();
            if (parent.val != inorder[nextInorder]) {
                parent.left = child;
            } else {
                while (!pending.isEmpty() && pending.peek().val == inorder[nextInorder]) {
                    parent = pending.pop();
                    nextInorder++;
                }
                parent.right = child;
            }
            pending.push(child);
        }
        return root;
    }
}
```

### Code Explanation

The deque keeps nodes awaiting their own inorder visit. An inorder match closes that obligation, and a sequence of matches unwinds exhausted left paths. The final pending nodes have no unconstructed descendants because preorder has been exhausted.

## 6. Detailed Dry Run

### 6.1 Input

`preorder=[3,9,20,15,7], inorder=[9,3,15,20,7]`.

### 6.2 Initial State

Create root 3, stack top-first `[3]`, inorder cursor 0.

```mermaid
flowchart TD
    A["3"] -->|"left: create 9"| B["9"]
    A -->|"right: after popping 9 and 3"| C["20"]
    C -->|"left: create 15"| D["15"]
    C -->|"right: after popping 15 and 20"| E["7"]
```

### 6.3 Execution Trace

| New node | Inorder value before | Pops | Attachment | Stack top first |
| --- | --- | --- | --- | --- |
| 9 | 9 | None | 3.left = 9 | [9,3] |
| 20 | 9 | 9,3 | 3.right = 20 | [20] |
| 15 | 15 | None | 20.left = 15 | [15,20] |
| 7 | 15 | 15,20 | 20.right = 7 | [7] |

### 6.4 Final State and Output

Return `[3,9,20,null,null,15,7]`, which has both given traversals.

## 7. Correctness Reasoning

Preorder always exposes the next uncreated node. For the most recently created node, if inorder has not reached it, a still-uncreated node must precede it in its left subtree, so the next preorder node is its left root. If inorder has reached it, its left subtree is complete; consecutive matches correspond to completed inorder visits with no uncreated right child before the next matched ancestor. Once those matches end, the next preorder value must start the right subtree of the last visited matching node. These are the only valid preorder attachments under the distinct-value traversals, so repeating constructs the unique tree.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Singleton | `[-1],[-1]` | `[-1]` | No attachments. |
| Left chain | `[1,2,3],[3,2,1]` | `[1,2,null,3]` | No matching stack top until the final node. |
| Right chain | `[1,2,3],[1,2,3]` | `[1,null,2,null,3]` | Each node closes before the next. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Preorder creates roots; inorder signals passage between left and right subtrees.

### 9.2 Problem-Solving Mental Model

Decide whether the current path is still descending left or is unwinding completed inorder visits.

### 9.3 Key Insight to Remember

The next preorder value attaches left until inorder catches up, then it attaches right to the last popped node.

### 9.4 Common Mistakes and Pitfalls

Pop all matching ancestors, not just the first. Always push the newly created child.

### 9.5 Interviewer Expectations

Explain the correspondence with a suspended inorder traversal and the stack bound for skewed input.

### 9.6 Pattern Transfer

Construct Binary Tree from Inorder and Postorder Traversal (106) combines another root order with inorder boundary information.

### 9.7 Memory Hook

Preorder creates a node, inorder decides when to turn right.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(n).** Process each of n preorder values once and pop each node at most once as the inorder cursor advances. Reading and constructing n nodes requires Ω(n) time.

### 10.2 Space Complexity

**O(h) auxiliary.** The deque holds pending ancestors along a path of height h and avoids recursion. It reaches O(n) for a fully left-skewed tree. **O(n) output.** The reconstructed tree has n allocated nodes.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(n) | Process each of n preorder values once and pop each node at most once as the inorder cursor advances. Reading and constructing n nodes requires Ω(n) time. |
| Auxiliary Space | O(h) | The deque holds pending ancestors along a path of height h and avoids recursion. It reaches O(n) for a fully left-skewed tree. |
| Output Space | O(n) | The reconstructed tree has n allocated nodes. |

## 11. Quick Revision Notes

- Pattern: stack reconstruction from two traversals.
- Before the top's inorder visit, attach left.
- After consuming matches, attach right to the last pop.
- Bounds: O(n) time and O(h) auxiliary space.
- Hook: create by preorder, close by inorder.
- Time O(n). Auxiliary space O(h).
- Preorder creates a node, inorder decides when to turn right.

## 12. References

- [LeetCode 105 — Construct Binary Tree from Preorder and Inorder Traversal](https://leetcode.com/problems/construct-binary-tree-from-preorder-and-inorder-traversal/description/)
