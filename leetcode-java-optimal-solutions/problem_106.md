# LeetCode 106 — Construct Binary Tree from Inorder and Postorder Traversal

## 1. Problem Statement

Reconstruct and return the binary tree specified by a valid inorder traversal and postorder traversal of the same nodes. Inorder visits left, root, right. Postorder visits left, right, root. Both arrays remain unchanged.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 106 |
| Difficulty | Medium |
| Primary Pattern | Tree Traversal |
| Supporting Patterns | Iterative reconstruction, reversed traversal |
| Data Structures | ArrayDeque stack |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/construct-binary-tree-from-inorder-and-postorder-traversal/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `inorder=[9,3,15,20,7], postorder=[9,15,7,20,3]` | `[3,9,20,null,null,15,7]` | The final postorder element is the root. |
| `inorder=[-1], postorder=[-1]` | `[-1]` | Singleton. |

### Constraints

- Both traversals have the same length, from 1 through 3000. Values lie from −3000 through 3000.
- Values are unique in each traversal, and both arrays describe the same tree.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

Reading postorder backward creates nodes in root-right-left order. Reading inorder backward says when to finish a right side and begin a left one.

### 2.2 Pattern Recognition

The reverse traversal pair mirrors the iterative preorder/inorder reconstruction problem. A stack can model delayed root visits without indexing every value.

### 2.3 Optimal Strategy

Create the root from the last postorder element and scan remaining elements backward. If a pending top differs from the next reverse-inorder value, attach the new node as its right child. Otherwise pop all matching pending nodes and attach the new one to the last popped node's left.

### 2.4 Why This Approach?

Both cursors move monotonically and each node is pushed and popped at most once. Iteration supports skewed trees without recursive call-stack growth.

## 3. Interview Explanation

I would read both traversals backward. Reversed postorder gives me root, right, then left, so it tells me which node to create next. Reversed inorder gives right, root, then left, so it tells me when the right subtree of a pending node has been completed. I keep a stack of nodes whose own reverse-inorder visit has not yet occurred. If the top is not the next inorder value, the next created node goes into its right subtree as its right child. If the top matches, I pop it and consume that inorder value, and I keep popping consecutive matches. The next postorder node attaches left of the last popped node. This handles each node once and uses a stack proportional to the tree height.

## 4. Step-by-Step Algorithm

1. Create and push the root from the last postorder item, with an inorder cursor at the last index.
2. Read each remaining postorder value backward and create its node.
3. If the top does not match the current reverse-inorder value, attach the node on its right.
4. Otherwise pop consecutive matches while moving the inorder cursor left. Attach the new node as the last popped node's left child.
5. Push the created node and return the original root when the postorder input is exhausted.

## 5. Optimal Java Solution

```java
import java.util.ArrayDeque;

class Solution {
    public TreeNode buildTree(int[] inorder, int[] postorder) {
        int n = postorder.length;
        TreeNode root = new TreeNode(postorder[n - 1]);
        ArrayDeque<TreeNode> pending = new ArrayDeque<>();
        pending.push(root);
        int nextInorder = n - 1;
        for (int i = n - 2; i >= 0; i--) {
            TreeNode child = new TreeNode(postorder[i]);
            TreeNode parent = pending.peek();
            if (parent.val != inorder[nextInorder]) {
                parent.right = child;
            } else {
                while (!pending.isEmpty() && pending.peek().val == inorder[nextInorder]) {
                    parent = pending.pop();
                    nextInorder--;
                }
                parent.left = child;
            }
            pending.push(child);
        }
        return root;
    }
}
```

### Code Explanation

During each iteration fewer than n nodes have been created, so the inorder cursor cannot consume every n positions before deciding an attachment. The stack stores only nodes still awaiting their reverse-inorder visit.

## 6. Detailed Dry Run

### 6.1 Input

`inorder=[9,3,15,20,7], postorder=[9,15,7,20,3]`.

### 6.2 Initial State

Create node 3. Pending stack [3]; reverse-inorder next value 7.

```mermaid
flowchart TD
    A["3 created first"] -->|"Left after popping 15 and 3"| B["9"]
    A -->|"Right before root's inorder visit"| C["20"]
    C -->|"Left after popping 7 and 20"| D["15"]
    C -->|"Right"| E["7"]
```

### 6.3 Execution Trace

| Create | Next inorder before | Pops | Attach |
| --- | --- | --- | --- |
| 20 | 7 | None | 3.right=20 |
| 7 | 7 | None, top is 20 | 20.right=7 |
| 15 | 7 | 7 then 20 | 20.left=15 |
| 9 | 15 | 15 then 3 | 3.left=9 |

### 6.4 Final State and Output

Return the tree `[3,9,20,null,null,15,7]`.

## 7. Correctness Reasoning

Reversed postorder exposes the next uncreated root in the right-before-left DFS order. If a newly pending top is not the next reverse-inorder node, its right subtree must contain the next creation before its own inorder visit. A match means that right subtree is complete; consecutive matches unwind ancestors whose next reverse-inorder contribution is themselves, so the next new root is the left child of the last match. Distinct values make these decisions unambiguous. Induction on created nodes gives the unique tree consistent with both orders.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| One node | `[-1],[-1]` | `[-1]` | Constructor only. |
| Right chain | `[1,2,3],[3,2,1]` | `[1,null,2,null,3]` | Consecutive right attachments. |
| Left chain | `[3,2,1],[3,2,1]` | `[1,2,null,3]` | Consume one parent before each left attachment. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Reverse postorder exposes roots right-first, and reverse inorder signals right-side completion.

### 9.2 Problem-Solving Mental Model

Track pending root visits and attach the next node on the side implied by the traversal cursor.

### 9.3 Key Insight to Remember

Reverse both orders and swap left/right roles from preorder reconstruction.

### 9.4 Common Mistakes and Pitfalls

Scan both arrays backward and pop all consecutive inorder matches before attaching left.

### 9.5 Interviewer Expectations

Explain why the stack is needed and why each attachment is uniquely determined.

### 9.6 Pattern Transfer

Construct Binary Tree from Preorder and Inorder Traversal (105) uses the mirrored building order.

### 9.7 Memory Hook

Read backward, attach right until inorder closes the branch.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(n).** Each node is created and pushed once, and each stack pop advances the inorder cursor once.

### 10.2 Space Complexity

**O(h) auxiliary.** The pending stack follows a root-to-node branch of height h, possibly O(n) for a skewed tree. **O(n) output.** Construct n new TreeNode objects.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(n) | Each node is created and pushed once, and each stack pop advances the inorder cursor once. |
| Auxiliary Space | O(h) | The pending stack follows a root-to-node branch of height h, possibly O(n) for a skewed tree. |
| Output Space | O(n) | Construct n new TreeNode objects. |

## 11. Quick Revision Notes

- Pattern is stack-based reconstruction.
- Consecutive reverse-inorder matches identify the parent of a new left child.
- Time O(n). Auxiliary space O(h).
- Read backward, attach right until inorder closes the branch.

## 12. References

- [LeetCode 106 — Construct Binary Tree from Inorder and Postorder Traversal](https://leetcode.com/problems/construct-binary-tree-from-inorder-and-postorder-traversal/description/)
