# LeetCode 94 — Binary Tree Inorder Traversal

## 1. Problem Statement

Return the values of a binary tree in inorder: left subtree, node, right subtree. An empty tree yields an empty list. The implementation temporarily uses links as navigation and restores the tree exactly before returning.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 94 |
| Difficulty | Easy |
| Primary Pattern | Tree Traversal |
| Supporting Patterns | Morris traversal, threaded continuations |
| Data Structures | Tree pointers and result list |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/binary-tree-inorder-traversal/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `[1,null,2,3]` | `[1,3,2]` | The right child's left subtree precedes its parent. |
| `[]` | `[]` | No nodes. |

### Constraints

- There are 0 through 100 nodes, with values from −100 through 100. The follow-up asks for iteration.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

After finishing a left subtree, inorder needs to return to its parent. The rightmost node of that left subtree has a null right link that can act as a temporary return address.

### 2.2 Pattern Recognition

Inorder's continuation is exactly the parent of the currently explored left subtree. Morris traversal stores this continuation in an otherwise unused predecessor pointer.

### 2.3 Optimal Strategy

Visit immediately if there is no left child. Otherwise find the inorder predecessor. On the first encounter, create a thread to the current node and descend left. On the second, clear the thread, visit the current node, and descend right.

### 2.4 Why This Approach?

Borrowing and restoring null links removes the need for an explicit or recursive stack. Every node is visited exactly once in inorder.

## 3. Interview Explanation

I would use Morris inorder traversal when extra space matters. If my current node has no left child, I can emit its value and follow its right pointer. Otherwise I find the rightmost node of its left subtree. Its right link is either empty, meaning this is the first encounter, or it points back to the current node as a thread I created earlier. On the first encounter I set that thread and descend left. When the thread brings me back, I remove it, emit the current value, and continue right. That ensures the left subtree is visited before the node. All borrowed links are restored, and while some edges are walked more than once, the total is linear. The traversal uses constant auxiliary space.

## 4. Step-by-Step Algorithm

1. Start at the root and repeat while the current node exists.
2. If it has no left subtree, append its value and move right.
3. Otherwise find the rightmost node under current.left, stopping at null or the existing thread to current.
4. Create a thread and go left on first encounter. On return clear the thread, append the current value, and go right.
5. Return the accumulated values.

## 5. Optimal Java Solution

```java
import java.util.ArrayList;
import java.util.List;

class Solution {
    public List<Integer> inorderTraversal(TreeNode root) {
        List<Integer> result = new ArrayList<>();
        TreeNode current = root;
        while (current != null) {
            if (current.left == null) {
                result.add(current.val);
                current = current.right;
                continue;
            }

            TreeNode predecessor = current.left;
            while (predecessor.right != null && predecessor.right != current) {
                predecessor = predecessor.right;
            }
            if (predecessor.right == null) {
                predecessor.right = current;
                current = current.left;
            } else {
                predecessor.right = null;
                result.add(current.val);
                current = current.right;
            }
        }
        return result;
    }
}
```

### Code Explanation

The predecessor loop checks for current as well as null. That distinction identifies the second encounter and prevents following the temporary thread indefinitely.

## 6. Detailed Dry Run

### 6.1 Input

`root=[4,2,5,1,3]`.

### 6.2 Initial State

Current is 4, original predecessor pointers are unmodified, output empty.

```mermaid
flowchart TD
    A["4"] --> B["2"]
    B --> C["1"]
    B --> D["3"]
    A --> E["5"]
    C -.->|"Temporary return"| B
    D -.->|"Temporary return"| A
```

### 6.3 Execution Trace

| Current | Action | Output |
| --- | --- | --- |
| 4 | Thread 3.right→4, go left | [] |
| 2 | Thread 1.right→2, go left | [] |
| 1 | Emit, follow thread to 2 | [1] |
| 2 | Clear 1.right, emit, go right | [1,2] |
| 3 | Emit, follow thread to 4 | [1,2,3] |
| 4 | Clear 3.right, emit, go right | [1,2,3,4] |
| 5 | Emit, finish | [1,2,3,4,5] |

### 6.4 Final State and Output

Return `[1,2,3,4,5]`. The two predecessor links are null again.

## 7. Correctness Reasoning

For a node with a left subtree, the rightmost member is the last inorder node in that subtree, so its thread returns exactly when that subtree has been traversed. At return the thread is removed and the parent is emitted before its right subtree. A node without a left child can be emitted immediately. These transitions implement the recursive inorder order and restore every changed link. Each right-spine edge of a left subtree can be part of such a predecessor search for only one owner node, and that search runs twice, establishing linear time.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Empty | `[]` | `[]` | Loop skipped. |
| Left chain | `[2,1]` | `[1,2]` | Continuation created and removed. |
| Right chain | `[1,null,2]` | `[1,2]` | No thread needed. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Constant auxiliary traversal space suggests representing pending returns in unused child pointers.

### 9.2 Problem-Solving Mental Model

Ask which node is visited last in a left subtree and can point you back to its parent.

### 9.3 Key Insight to Remember

First encounter schedules a return; second encounter restores the link and visits the parent.

### 9.4 Common Mistakes and Pitfalls

Check for the existing thread and restore it even after finding the desired value in algorithms adapted from this one.

### 9.5 Interviewer Expectations

Account for repeated edge scans and tree restoration.

### 9.6 Pattern Transfer

Recover Binary Search Tree (99) uses inorder threading to detect swapped keys without a stack.

### 9.7 Memory Hook

Thread left, return, unthread, visit.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(n).** For n nodes, each continuation link is created and removed once, and each original edge is traversed a bounded number of times.

### 10.2 Space Complexity

**O(1) auxiliary.** The traversal uses scalar references and temporarily borrows null tree pointers. Output list storage is counted separately. **O(n) output.** Return n node values.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(n) | For n nodes, each continuation link is created and removed once, and each original edge is traversed a bounded number of times. |
| Auxiliary Space | O(1) | The traversal uses scalar references and temporarily borrows null tree pointers. Output list storage is counted separately. |
| Output Space | O(n) | Return n node values. |

## 11. Quick Revision Notes

- Pattern is Morris inorder traversal.
- Borrow only null predecessor.right pointers and restore every one.
- Time O(n). Auxiliary space O(1).
- Thread left, return, unthread, visit.

## 12. References

- [LeetCode 94 — Binary Tree Inorder Traversal](https://leetcode.com/problems/binary-tree-inorder-traversal/description/)
