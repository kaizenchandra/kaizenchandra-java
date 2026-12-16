# LeetCode 543 — Diameter of Binary Tree

## 1. Problem Statement

Return the number of edges in the longest simple path between any two nodes of a binary tree. The path may pass through any ancestor or stay within one subtree. The tree is preserved.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 543 |
| Difficulty | Easy |
| Primary Pattern | Depth-First Search |
| Supporting Patterns | Postorder traversal; tree dynamic programming |
| Data Structures | Explicit stack of traversal frames |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/diameter-of-binary-tree/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `[1,2,3,4,5]` | `3` | The path 4 → 2 → 1 → 3 has three edges. |
| `[1]` | `0` | No edge exists. |

### Constraints

- There are 1 through 10,000 nodes, with values in `[-100,100]`.
- Only links matter, and a highly skewed tree motivates an explicit stack.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

At the highest node of any longest path, the path consists of the deepest feasible downward arm on each side. Child heights determine both arms.

### 2.2 Pattern Recognition

The objective is a path anywhere, while the return state for a subtree only needs to be a downward length. Two child summaries combine after both children finish, so use postorder.

### 2.3 Optimal Strategy

Compute subtree height in nodes using explicit postorder frames. At a node, the best passing path has edge count equal to the left and right heights added together. Update a global maximum and send one plus the larger child height to the parent.

### 2.4 Why This Approach?

Each height is computed once. The iterative traversal supports deep inputs without depending on the JVM call stack.

## 3. Interview Explanation

I’ll describe any path by its highest node. From that point it can follow one path into the left subtree and another into the right, and it might have an empty arm on one side. The best arms are determined by the two child heights. I can get those heights with a postorder traversal, then use their sum as an edge count at the current node and update the overall diameter. The parent only needs the taller of the two arms plus one node, since a downward path can take only one branch. I’ll use explicit frames to avoid deep recursion on a skewed input. Each node takes constant work and the stack contains at most one root-to-node path.

## 4. Step-by-Step Algorithm

1. Push a frame for the root with child heights zero and stage zero.
2. In stage zero, advance the frame stage and push its left child if present. In stage one, advance again and push the right child if present.
3. When both stages finish, pop the frame, update the diameter with its two heights, and compute its own height as one plus their maximum.
4. If a parent remains, store the completed height on its left or right according to the parent's stage.
5. Continue until the stack is empty, then return the largest edge count.

## 5. Optimal Java Solution

```java
import java.util.ArrayDeque;
import java.util.Deque;

class Solution {
    private static class Frame {
        final TreeNode node;
        int stage;
        int leftHeight;
        int rightHeight;

        Frame(TreeNode node) {
            this.node = node;
        }
    }

    public int diameterOfBinaryTree(TreeNode root) {
        Deque<Frame> path = new ArrayDeque<>();
        path.push(new Frame(root));
        int diameter = 0;

        while (!path.isEmpty()) {
            Frame frame = path.peek();
            if (frame.stage == 0) {
                frame.stage = 1;
                if (frame.node.left != null) {
                    path.push(new Frame(frame.node.left));
                }
            } else if (frame.stage == 1) {
                frame.stage = 2;
                if (frame.node.right != null) {
                    path.push(new Frame(frame.node.right));
                }
            } else {
                path.pop();
                diameter = Math.max(diameter, frame.leftHeight + frame.rightHeight);
                int height = 1 + Math.max(frame.leftHeight, frame.rightHeight);
                Frame parent = path.peek();
                if (parent != null) {
                    if (parent.stage == 1) {
                        parent.leftHeight = height;
                    } else {
                        parent.rightHeight = height;
                    }
                }
            }
        }
        return diameter;
    }
}
```

### Code Explanation

Parent stage 1 means it is waiting on the left subtree, and stage 2 means it is waiting on the right. Missing children leave height zero. Adding child heights in nodes includes the two edges from the current node where those children exist.

## 6. Detailed Dry Run

### 6.1 Input

`root = [1,2,3,4,5]`.

### 6.2 Initial State

Root frame stage zero. All frame heights and best diameter start at zero.

```mermaid
flowchart TD
    A["1"] --> B["2, height 2"]
    A --> C["3, height 1"]
    B --> D["4, height 1"]
    B --> E["5, height 1"]
```

### 6.3 Execution Trace

| Frame completed | Left height | Right height | Returned node height | Best edge count |
| --- | --- | --- | --- | --- |
| 4 | 0 | 0 | 1 | 0 |
| 5 | 0 | 0 | 1 | 0 |
| 2 | 1 | 1 | 2 | 2 |
| 3 | 0 | 0 | 1 | 2 |
| 1 | 2 | 1 | 3 | 3 |

### 6.4 Final State and Output

Return 3, reached at node 1 by joining one arm of length 2 and one arm of length 1.

## 7. Correctness Reasoning

A leaf returns height one and contributes diameter zero. When a frame completes, postorder has produced correct child heights by induction. Its returned height is the longest downward path in nodes. The sum of child heights is the largest valid edge count among paths whose highest node is that frame's node. Every simple path in a rooted tree has one highest node, so the maximum of these sums covers all possible endpoints.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Singleton | `[1]` | `0` | Edges, rather than nodes, are counted. |
| One-sided chain | `[1,2,null,3]` | `2` | An arm can be absent. |
| Diameter below root | A root with one child whose two downward arms have length 2 | `4` | The maximizing path need not visit root. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

The path can turn from one child branch to another, but the upward summary must describe a single downward branch.

### 9.2 Problem-Solving Mental Model

Separate the candidate answer at a node from the value it can pass to its parent.

### 9.3 Key Insight to Remember

A node offers both arms to the diameter and only the taller arm to its parent.

### 9.4 Common Mistakes and Pitfalls

Returning only the root's through-path misses internal diameters. Adding an extra one to the two child heights miscounts edges.

### 9.5 Interviewer Expectations

Define the height convention and show where postorder guarantees each child summary is available.

### 9.6 Pattern Transfer

LeetCode 236 — Lowest Common Ancestor of a Binary Tree also benefits from an explicit DFS frame stack when tree height can be large.

### 9.7 Memory Hook

Return one arm upward. Measure both arms locally.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**Θ(n) worst case.** Each of n nodes enters and leaves the stack once with constant work at each stage.

### 10.2 Space Complexity

**O(h) auxiliary.** Frames occupy one path of height h (measured in nodes). A skewed tree can use O(n). **O(1) output.** One edge count is returned.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | Θ(n) worst case | Each of n nodes enters and leaves the stack once with constant work at each stage. |
| Auxiliary Space | O(h) | Frames occupy one path of height h (measured in nodes). A skewed tree can use O(n). |
| Output Space | O(1) | One edge count is returned. |

## 11. Quick Revision Notes

- Pattern and state — explicit postorder with child heights.
- Invariant — a completed frame has exact heights for both children.
- Boundary — missing children have height zero.
- Pitfall — the diameter is measured in edges.
- Time Θ(n) worst case. Auxiliary space O(h).
- Return one arm upward. Measure both arms locally.

## 12. References

- [LeetCode 543 — Diameter of Binary Tree](https://leetcode.com/problems/diameter-of-binary-tree/description/)
