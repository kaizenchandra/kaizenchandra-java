# LeetCode 110 — Balanced Binary Tree

## 1. Problem Statement

A binary tree is height-balanced if, at every node, its left and right subtree heights differ by at most one. Return whether this holds. An empty tree is balanced and the input links stay unchanged.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 110 |
| Difficulty | Easy |
| Primary Pattern | Depth-First Search |
| Supporting Patterns | Iterative postorder; height summary |
| Data Structures | Explicit stack of traversal frames |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/balanced-binary-tree/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `[3,9,20,null,null,15,7]` | true | Both child heights differ by at most one at every node. |
| `[1,2,null,3]` | false | The root's two child heights are 2 and 0. |

### Constraints

- There are 0 through 5000 nodes with values between −10,000 and 10,000. Only tree shape determines balance.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

A node can determine its own balance once both child heights are available. The parent needs only the finished height when the child subtrees have already passed their checks.

### 2.2 Pattern Recognition

The rule acts at every node and depends on both children. Postorder supplies those outputs without remeasuring subtrees.

### 2.3 Optimal Strategy

Traverse with explicit frames, visiting left and right children before combining heights. Reject immediately when the difference exceeds one, otherwise return the resulting height to the parent frame.

### 2.4 Why This Approach?

Each subtree height is computed once. Explicit frames avoid relying on the Java call stack for a long chain.

## 3. Interview Explanation

I’ll compute each subtree’s height from the bottom up. The check at a node needs the heights of both children, so I’ll use postorder traversal. A missing child has height zero. Once both heights are known, I check whether their difference exceeds one. If it does, the entire tree is unbalanced and I return immediately. Otherwise the height I pass to the parent is one plus the greater child height. An explicit stack can represent those pending calls, with a stage recording which child we’re waiting for. That keeps deep trees safe. Since I compute each height once and every frame does constant work, the running time is linear and the stack is bounded by height.

## 4. Step-by-Step Algorithm

1. Return true for an empty root. Push a frame for a nonempty root.
2. At stage zero schedule the left child, and at stage one schedule the right child, skipping absent children.
3. At the completion stage compare the collected heights and reject any difference above one.
4. Pop the frame and, if a parent remains, store the computed height in its waiting child slot. Return true if no frame fails.

## 5. Optimal Java Solution

```java
import java.util.ArrayDeque;
import java.util.Deque;

class Solution {
    private static final class Frame {
        final TreeNode node;
        int stage;
        int left;
        int right;

        Frame(TreeNode node) {
            this.node = node;
        }
    }

    public boolean isBalanced(TreeNode root) {
        if (root == null) {
            return true;
        }
        Deque<Frame> stack = new ArrayDeque<>();
        stack.push(new Frame(root));
        while (!stack.isEmpty()) {
            Frame frame = stack.peek();
            if (frame.stage == 0) {
                frame.stage = 1;
                if (frame.node.left != null) {
                    stack.push(new Frame(frame.node.left));
                }
            } else if (frame.stage == 1) {
                frame.stage = 2;
                if (frame.node.right != null) {
                    stack.push(new Frame(frame.node.right));
                }
            } else {
                if (Math.abs(frame.left - frame.right) > 1) {
                    return false;
                }
                stack.pop();
                int height = 1 + Math.max(frame.left, frame.right);
                Frame parent = stack.peek();
                if (parent != null) {
                    if (parent.stage == 1) {
                        parent.left = height;
                    } else {
                        parent.right = height;
                    }
                }
            }
        }
        return true;
    }
}
```

### Code Explanation

The parent's stage after pushing a child determines whether its returned height is left or right. Default heights of zero represent missing children.

## 6. Detailed Dry Run

### 6.1 Input

`root=[1,2,null,3]`.

### 6.2 Initial State

Push node 1, with both frame heights zero and stage zero.

```mermaid
flowchart TD
    A["1: left height 2, right height 0"] --> B["2: height 2"]
    B --> C["3: height 1"]
```

### 6.3 Execution Trace

| Completed node | Child heights | Local decision |
| --- | --- | --- |
| 3 | 0,0 | Balanced, report height 1 to node 2. |
| 2 | 1,0 | Balanced, report height 2 to node 1. |
| 1 | 2,0 | Difference 2, return false. |

### 6.4 Final State and Output

Return false at the root.

## 7. Correctness Reasoning

Every completed frame has exact child heights: missing children have height zero, and existing ones complete earlier in postorder. A node with difference greater than one is a genuine violation. Otherwise its reported height is exactly one plus the taller child. Thus the invariant holds upward through the tree. If traversal completes without rejection, every node was checked with accurate heights, proving the whole tree balanced.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Empty | `[]` | true | No checks required. |
| Two-node chain | `[1,null,2]` | true | Height difference one is allowed. |
| Violation below a root | A tree with a deeply skewed child | false | Every node is checked. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

The condition concerns subtree heights at all nodes, requiring child results before parent decisions.

### 9.2 Problem-Solving Mental Model

Return a local height summary and stop globally on the first invalid merge of child states.

### 9.3 Key Insight to Remember

Check balance when both heights are ready, and never compute a height twice.

### 9.4 Common Mistakes and Pitfalls

Repeatedly measuring subtrees can become quadratic. Checking only root balance overlooks deeper violations.

### 9.5 Interviewer Expectations

Show correct empty heights, postorder state, and the worst-case height of the explicit stack.

### 9.6 Pattern Transfer

LeetCode 543 — Diameter of Binary Tree also combines two exact child heights during postorder.

### 9.7 Memory Hook

Compute both child heights, check their gap, send one height upward.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(n) worst case.** Each node completes at most one postorder frame, with constant work per frame stage.

### 10.2 Space Complexity

**O(h) auxiliary.** The explicit stack holds a root-to-node path of height h. **O(1) output.** Return one boolean.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(n) worst case | Each node completes at most one postorder frame, with constant work per frame stage. |
| Auxiliary Space | O(h) | The explicit stack holds a root-to-node path of height h. |
| Output Space | O(1) | Return one boolean. |

## 11. Quick Revision Notes

- Pattern — bottom-up postorder height check.
- Invariant — each completed frame has exact child heights.
- Boundary — difference one is balanced.
- Pitfall — every node must pass its own check.
- Time O(n) worst case. Auxiliary space O(h).
- Compute both child heights, check their gap, send one height upward.

## 12. References

- [LeetCode 110 — Balanced Binary Tree](https://leetcode.com/problems/balanced-binary-tree/description/)
