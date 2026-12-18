# LeetCode 226 — Invert Binary Tree

## 1. Problem Statement

Mirror a binary tree by swapping the left and right subtree at every node. Return its original root after the in-place transformation. An empty input returns null.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 226 |
| Difficulty | Easy |
| Primary Pattern | Depth-First Search |
| Supporting Patterns | Recursive tree transformation |
| Data Structures | Original nodes and call stack |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/invert-binary-tree/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `[4,2,7,1,3,6,9]` | `[4,7,2,9,6,3,1]` | Each sibling pair swaps relative sides. |
| `[1,2]` | `[1,null,2]` | A single left child moves to the right. |

### Constraints

- There are 0 through 100 nodes with values from −100 through 100.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

The mirror of a root has the mirrored original right subtree on the left and the mirrored original left subtree on the right.

### 2.2 Pattern Recognition

The same local transformation repeats on independent subtrees, making structural recursion a direct match.

### 2.3 Optimal Strategy

Use a null base case. Save the original left child, recursively invert the original right into the left pointer, then invert the saved subtree into the right pointer.

### 2.4 Why This Approach?

Each original subtree is processed exactly once and no new tree nodes are needed. The verified depth bound keeps recursion modest.

## 3. Interview Explanation

I would define the mirror recursively. A null tree stays null. For a real node, its new left subtree should be the mirror of its original right subtree, and the new right should be the mirror of its original left. I save the original left child before I overwrite that link, then use the recursive returns to reconnect both sides. The node's value and identity never change. Each node belongs to exactly one original subtree, so every node is processed once. A leaf works automatically because both recursive calls return null. The total time is O(n) and the call stack uses O(h) space. The input can have at most a hundred nodes, so recursion is safe for the intended bounds.

## 4. Step-by-Step Algorithm

1. Return null on an empty subtree.
2. Save the original left reference.
3. Invert the original right subtree and assign it as the left child.
4. Invert the saved original left subtree and assign it as the right child.
5. Return the same root.

## 5. Optimal Java Solution

```java
class Solution {
    public TreeNode invertTree(TreeNode root) {
        if (root == null) {
            return null;
        }
        TreeNode originalLeft = root.left;
        root.left = invertTree(root.right);
        root.right = invertTree(originalLeft);
        return root;
    }
}
```

### Code Explanation

The saved reference prevents the first write from losing the other original subtree. Recursive calls are on disjoint original nodes.

## 6. Detailed Dry Run

### 6.1 Input

`root=[4,2,7,1,3,6,9]`.

### 6.2 Initial State

Root 4 saves its original left subtree under node 2.

```mermaid
flowchart LR
    A["4: left 2, right 7"] --> B["Mirror original right and place left"]
    A --> C["Mirror original left and place right"]
    B --> D["4: left 7, right 2"]
    C --> D
```

### 6.3 Execution Trace

| Node finalized | Original children | New children |
| --- | --- | --- |
| 9,6 | None | None |
| 7 | 6,9 | 9,6 |
| 3,1 | None | None |
| 2 | 1,3 | 3,1 |
| 4 | 2,7 | 7,2 |

### 6.4 Final State and Output

Return the original root, now representing `[4,7,2,9,6,3,1]`.

## 7. Correctness Reasoning

A null subtree is already its own mirror. By induction the recursive calls return exact mirrors of the original right and left subtrees. Assigning them to opposite child links yields the mirror at the parent and preserves every original node. This establishes the full transformation.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Empty | `[]` | `[]` | Base case. |
| One node | `[5]` | `[5]` | No children. |
| Left-only root | `[1,2]` | `[1,null,2]` | Missing side can be swapped. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Mirroring preserves values but reverses every left/right branch relationship.

### 9.2 Problem-Solving Mental Model

State what each recursive call returns and assign it to the opposite child slot.

### 9.3 Key Insight to Remember

Save one original pointer before reconnecting the other subtree.

### 9.4 Common Mistakes and Pitfalls

Do not invert an already overwritten child and account for recursion depth.

### 9.5 Interviewer Expectations

Prove structural induction and describe how node identities are preserved.

### 9.6 Pattern Transfer

Symmetric Tree (101) checks mirrored structure without mutating either subtree.

### 9.7 Memory Hook

Mirror both subtrees and put them on opposite sides.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(n).** Swap child links exactly once for each of n nodes.

### 10.2 Space Complexity

**O(h) auxiliary.** The call stack follows a path of tree height h, at most 100 by the problem bound. **O(1) output.** Return the original root reference after mutation.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(n) | Swap child links exactly once for each of n nodes. |
| Auxiliary Space | O(h) | The call stack follows a path of tree height h, at most 100 by the problem bound. |
| Output Space | O(1) | Return the original root reference after mutation. |

## 11. Quick Revision Notes

- Pattern is recursive mirror transformation.
- Return the same node after reconnecting its mirrored children.
- Time O(n). Auxiliary space O(h).
- Mirror both subtrees and put them on opposite sides.

## 12. References

- [LeetCode 226 — Invert Binary Tree](https://leetcode.com/problems/invert-binary-tree/description/)
