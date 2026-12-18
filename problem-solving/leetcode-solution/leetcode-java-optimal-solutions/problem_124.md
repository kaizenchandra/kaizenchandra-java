# LeetCode 124 — Binary Tree Maximum Path Sum

## 1. Problem Statement

Find the largest sum of node values along any nonempty simple path in a binary tree. Consecutive nodes must be connected by parent-child edges, and the path does not have to contain the root. The tree is unchanged.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 124 |
| Difficulty | Hard |
| Primary Pattern | Depth-First Search |
| Supporting Patterns | Postorder tree DP; iterative frames |
| Data Structures | Explicit stack of node frames |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/binary-tree-maximum-path-sum/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `[1,2,3]` | 6 | Path 2→1→3 uses both branches. |
| `[-10,9,20,null,null,15,7]` | 42 | Path 15→20→7 lies below the root. |

### Constraints

- There are 1 through 30,000 nodes, each with value in `[-1000,1000]`.
- Every path sum fits int. A skewed tree can be too deep for recursive Java traversal.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

At the highest node of a path, the route may combine two downward branches. When returning a branch to a parent, only one child branch can be included without creating a fork.

### 2.2 Pattern Recognition

A best route anywhere in the tree and a single-branch return slope imply two related DP quantities in postorder.

### 2.3 Optimal Strategy

Process each node after both children with an explicit traversal stack. Clip a child's returned branch at zero when choosing to include it. Test the node plus both nonnegative gains, but return its value plus only the larger nonnegative gain.

### 2.4 Why This Approach?

Each subtree supplies one reusable summary to its parent. The iterative traversal does not rely on recursion depth, and the global candidate includes actual nodes even when all values are negative.

## 3. Interview Explanation

I’ll consider each node as the highest point of a possible path. From that point I can use one downward branch in the left subtree and another in the right. If a branch contributes a negative sum I can omit it to improve the path. I’ll compute the best downward branch in each subtree with postorder traversal. At every node I check its value plus both helpful branches against the global answer. But to its parent I can return only its value plus one branch, because a path extending upward can’t fork. I’ll use explicit frames so a long skewed tree is safe. Initializing the global best below every possible value handles all-negative trees.

## 4. Step-by-Step Algorithm

1. Push the root with a traversal frame and initialize best to the minimum int.
2. For each frame, visit its left child and then its right child, using successive stages to resume.
3. On completion, clip child gains to zero, update best with both gains plus the node's value, and compute the single-branch gain.
4. Pop the frame and assign its returned gain to the waiting parent side. Return best when the stack finishes.

## 5. Optimal Java Solution

```java
import java.util.ArrayDeque;
import java.util.Deque;

class Solution {
    private static final class Frame {
        final TreeNode node;
        int stage;
        int leftGain;
        int rightGain;

        Frame(TreeNode node) {
            this.node = node;
        }
    }

    public int maxPathSum(TreeNode root) {
        int best = Integer.MIN_VALUE;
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
                stack.pop();
                int left = Math.max(0, frame.leftGain);
                int right = Math.max(0, frame.rightGain);
                best = Math.max(best, frame.node.val + left + right);
                int gain = frame.node.val + Math.max(left, right);
                Frame parent = stack.peek();
                if (parent != null) {
                    if (parent.stage == 1) {
                        parent.leftGain = gain;
                    } else {
                        parent.rightGain = gain;
                    }
                }
            }
        }
        return best;
    }
}
```

### Code Explanation

Parent stage one means the completed child was left, and stage two means it was right. Returning one gain preserves a simple path extension, while the global update can join both children at the current node.

## 6. Detailed Dry Run

### 6.1 Input

`root=[-10,9,20,null,null,15,7]`.

### 6.2 Initial State

Best is minimum int and the root frame is waiting to visit its children.

```mermaid
flowchart TD
    A["-10"] --> B["9"]
    A --> C["20, combines 15 and 7"]
    C --> D["15"]
    C --> E["7"]
```

### 6.3 Execution Trace

| Node finished | Nonnegative left,right gains | Local candidate | Returned gain | Best |
| --- | --- | --- | --- | --- |
| 9 | 0,0 | 9 | 9 | 9 |
| 15 | 0,0 | 15 | 15 | 15 |
| 7 | 0,0 | 7 | 7 | 15 |
| 20 | 15,7 | 42 | 35 | 42 |
| −10 | 9,35 | 34 | 25 | 42 |

### 6.4 Final State and Output

Return 42, from the path 15→20→7.

## 7. Correctness Reasoning

For each finished node, the single-branch gain is its value plus the largest nonnegative child gain, which is the best simple path beginning at that node and staying downward. Postorder makes child gains exact by induction. Every possible nonempty path has one highest node, and its left and right parts, if present, are downward branches. For that highest node, using the best nonnegative branch on each side maximizes the candidate without excluding the node itself. The global maximum therefore considers an optimum no matter where it occurs.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| All negative | `[-5,-2,-8]` | −2 | Empty paths are illegal. |
| Singleton | `[-3]` | −3 | Return an actual node. |
| Below root | `[-10,9,20,null,null,15,7]` | 42 | Both branches join at 20. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

A path can join sibling branches locally but has at most one usable branch when extended to a parent.

### 9.2 Problem-Solving Mental Model

Write separate formulas for the best path through a node and the best downward contribution it returns.

### 9.3 Key Insight to Remember

Compare both arms locally; send only the better arm upward.

### 9.4 Common Mistakes and Pitfalls

Initializing best to zero incorrectly permits the empty path. Returning both arms would reuse the branching node on an upward extension.

### 9.5 Interviewer Expectations

Show the highest-node argument and account for recursion-equivalent depth in the explicit stack.

### 9.6 Pattern Transfer

LeetCode 543 — Diameter of Binary Tree joins two downward heights at each node, with edge count as the objective.

### 9.7 Memory Hook

Use two helpful arms for the answer and one for the parent.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**Θ(n) worst case.** Each of n nodes goes through a constant number of traversal stages.

### 10.2 Space Complexity

**O(h) auxiliary.** The frame stack contains at most one root-to-node path of height h. **O(1) output.** Return one sum.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | Θ(n) worst case | Each of n nodes goes through a constant number of traversal stages. |
| Auxiliary Space | O(h) | The frame stack contains at most one root-to-node path of height h. |
| Output Space | O(1) | Return one sum. |

## 11. Quick Revision Notes

- Pattern and state — postorder gains and global maximum.
- Invariant — every completed child has one exact downward gain.
- Boundary — all-negative inputs return their largest node.
- Pitfall — clips apply to child contributions, not the entire candidate.
- Time Θ(n) worst case. Auxiliary space O(h).
- Use two helpful arms for the answer and one for the parent.

## 12. References

- [LeetCode 124 — Binary Tree Maximum Path Sum](https://leetcode.com/problems/binary-tree-maximum-path-sum/description/)
