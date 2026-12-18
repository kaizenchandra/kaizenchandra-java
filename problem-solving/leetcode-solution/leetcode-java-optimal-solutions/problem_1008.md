# LeetCode 1008 — Construct Binary Search Tree from Preorder Traversal

## 1. Problem Statement

Given the preorder sequence of a valid binary search tree with unique keys, reconstruct the tree and return its root. Preorder visits the node, the left subtree, then the right subtree. All values in a node's left subtree are smaller and all values in its right subtree are larger. The array remains unchanged.

### Problem Information

| Attribute | Details |
| --- | --- |
| LeetCode Number | 1008 |
| Difficulty | Medium |
| Primary Pattern | Monotonic Stack |
| Supporting Patterns | Binary search tree, preorder traversal |
| Data Structures | ArrayDeque of TreeNode references |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/construct-binary-search-tree-from-preorder-traversal/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| [8,5,1,7,10,12] | [8,5,10,1,7,null,12] | Level-order output shows the subtrees reconstructed from the preorder. |
| [1,3] | [1,null,3] | The second key must be a right child. |

### Constraints

- 1 ≤ preorder.length ≤ 100 and 1 ≤ preorder[i] ≤ 1000.
- All keys are unique and the sequence is guaranteed to be a valid BST preorder.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

A smaller next key must continue the left descent from the last node. A larger key finishes the active left regions whose root keys it exceeds. The last such root is where the new right subtree starts.

### 2.2 Pattern Recognition

Preorder processes each subtree contiguously, and BST values locate subtree boundaries. A decreasing stack can retain the ancestors with pending right subtrees.

### 2.3 Optimal Strategy

Create and push the root. For each subsequent key, pop ancestors while the key is larger than their values. If any node was popped, connect the new node as the right child of the last popped one. Otherwise attach it to the left of the stack top. Push the new node.

### 2.4 Why This Approach?

The stack discovers subtree boundaries while reading the preorder once. Every popped node is retired permanently, so there is no repeated range scan.

## 3. Interview Explanation

I would use the fact that preorder visits a node before both subtrees. I keep a stack of the most recent node and the ancestors whose right subtrees have not started. If the next key is smaller than the top, it must be the left child of that most recent node. If it is larger, I pop nodes as long as their keys are smaller than the new key. The last popped node is the ancestor whose right subtree is starting, so I attach the new node as its right child. An ancestor that remains on the stack is still an upper bound. Then I push the new node. The valid preorder guarantee rules out violations of already passed bounds, and each node enters and leaves the stack at most once.

## 4. Step-by-Step Algorithm

1. Create the root from preorder[0] and push it.
2. For each later key, create its node and clear the saved right parent.
3. Pop while the top key is smaller than the new key and retain the last popped node.
4. Attach to that node's right when it exists, or to the current top's left otherwise.
5. Push the new node and return the original root after consuming the array.

## 5. Optimal Java Solution

```java
import java.util.ArrayDeque;

class Solution {
    public TreeNode bstFromPreorder(int[] preorder) {
        TreeNode root = new TreeNode(preorder[0]);
        ArrayDeque<TreeNode> pending = new ArrayDeque<>();
        pending.push(root);

        for (int i = 1; i < preorder.length; i++) {
            TreeNode node = new TreeNode(preorder[i]);
            TreeNode rightParent = null;
            while (!pending.isEmpty() && pending.peek().val < node.val) {
                rightParent = pending.pop();
            }
            if (rightParent == null) {
                pending.peek().left = node;
            } else {
                rightParent.right = node;
            }
            pending.push(node);
        }
        return root;
    }
}
```

### Code Explanation

The deque holds nodes whose right child has not yet been assigned. The rightParent variable records the highest ancestor whose left section has finished for the next key.

## 6. Detailed Dry Run

### 6.1 Input

preorder = [8,5,1,7,10,12].

### 6.2 Initial State

Create 8 as the root and push it. The table shows the stack top first.

```mermaid
flowchart TD
    A["8"] -->|left| B["5"]
    A -->|right| C["10"]
    B -->|left| D["1"]
    B -->|right| E["7"]
    C -->|right| F["12"]
```

### 6.3 Execution Trace

| Key | Popped | Attachment | Stack afterwards |
| --- | --- | --- | --- |
| 5 | None | 8.left = 5 | [5,8] |
| 1 | None | 5.left = 1 | [1,5,8] |
| 7 | 1,5 | 5.right = 7 | [7,8] |
| 10 | 7,8 | 8.right = 10 | [10] |
| 12 | 10 | 10.right = 12 | [12] |

### 6.4 Final State and Output

Return root 8 with level-order serialization [8,5,10,1,7,null,12].

## 7. Correctness Reasoning

After each insertion, the stack contains the just-inserted node and its ancestors still waiting for the first node of a right subtree, with keys increasing from top to bottom. A smaller key extends the just-inserted node's left subtree because preorder would have visited any left child immediately. If the next key exceeds a stack node's value, it is outside that node's pending left region. Pop all such nodes. The highest popped node has the right region that contains this value, since the next remaining ancestor, if any, has a strictly larger key. Previously crossed lower bounds cannot be violated by the guaranteed valid preorder. This attaches each node exactly where the corresponding preorder traversal first enters its subtree and restores the stack condition.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Singleton | [8] | [8] | Root only. |
| Ascending | [1,2,3] | [1,null,2,null,3] | Every step pops. |
| Descending | [3,2,1] | [3,2,null,1] | Every step attaches to the left. |
| Multi-pop | [8,5,1,7] | [8,5,null,1,7] | Last popped node becomes the parent. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Look for root-left-right order and subtree limits tied to ancestor keys.

### 9.2 Problem-Solving Mental Model

Ask whether a key remains within the current left region or crosses one or more ancestor values.

### 9.3 Key Insight to Remember

The last popped ancestor owns the right subtree that begins at this key.

### 9.4 Common Mistakes and Pitfalls

Use the last popped node as parent and preserve the original root for return. Avoid assigning a left child before resolving larger ancestors.

### 9.5 Interviewer Expectations

Explain the pending-right stack invariant and why each input entry is processed only once.

### 9.6 Pattern Transfer

A monotone ancestor stack can parse other traversal orders when transitions across key bounds determine subtree ownership.

### 9.7 Memory Hook

Smaller goes left, larger climbs to the last popped ancestor.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**Θ(n).** Create n nodes and push and pop each at most once.

### 10.2 Space Complexity

**O(h) auxiliary.** The stack is a subset of an active root-to-node path, with h the tree height. **O(n) output.** The returned tree has n newly allocated nodes.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
| --- | --- | --- |
| Time Complexity | Θ(n) | Create n nodes and push and pop each at most once. |
| Auxiliary Space | O(h) | The stack is a subset of an active root-to-node path, with h the tree height. |
| Output Space | O(n) | The returned tree has n newly allocated nodes. |

## 11. Quick Revision Notes

- Pattern: decreasing ancestor stack in preorder.
- Pop all strictly smaller pending roots before assigning a right child.
- The stack can grow to tree height on descending keys.
- Θ(n) time, O(h) auxiliary space.
- Smaller goes left, larger climbs to the last popped ancestor.

## 12. References

- [LeetCode 1008 — Construct Binary Search Tree from Preorder Traversal](https://leetcode.com/problems/construct-binary-search-tree-from-preorder-traversal/description/)
