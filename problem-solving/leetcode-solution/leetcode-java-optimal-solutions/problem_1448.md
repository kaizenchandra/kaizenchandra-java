# LeetCode 1448 — Count Good Nodes in Binary Tree

## 1. Problem Statement

Count nodes whose value is at least every value on the path from the root to that node. The root qualifies and ties with a path maximum are allowed. The input tree remains unchanged.

### Problem Information

| Attribute | Details |
| --- | --- |
| LeetCode Number | 1448 |
| Difficulty | Medium |
| Primary Pattern | Depth-First Search |
| Supporting Patterns | Path-state propagation, iterative traversal |
| Data Structures | Stack of node and ancestor maximum |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/count-good-nodes-in-binary-tree/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| [3,1,4,3,null,1,5] | 4 | The root, the 3 under 1, node 4, and node 5 qualify. |
| [-3,-4,-3] | 2 | The root and the equal right child qualify. |

### Constraints

- 1 ≤ node count ≤ 100,000 and every value lies in [−10,000,10,000].
- A degenerate tree can be deep, so the method uses an explicit stack.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

The largest value among a node's ancestors is enough to decide whether the node is good. Each child only needs that maximum after including its parent.

### 2.2 Pattern Recognition

The condition is defined by a single root-to-node path and uses a maximum, so propagate a compact path statistic during DFS.

### 2.3 Optimal Strategy

Push the root with its own value as the initial threshold. Pop each node and test whether its value reaches the saved ancestor maximum. Compute the updated maximum and carry it with each nonempty child.

### 2.4 Why This Approach?

A separate stored maximum for every queued branch prevents values on unrelated paths from affecting a decision. Explicit DFS avoids relying on the call stack for a deep chain.

## 3. Interview Explanation

I would traverse the tree and carry the maximum value seen on the path to each node. A node is good exactly when its value is at least that maximum, so the rest of the ancestor list is unnecessary. I store a node and its path maximum in a stack frame. When it comes off the stack, I compare its value with the frame's maximum, count it if it qualifies, and update the maximum before pushing each child. Both children inherit the same updated value at that point, but later changes on one branch cannot affect the other. I initialize the root's threshold to its own value so it always qualifies, even when it is negative. This visits each node once using stack space bounded by the height.

## 4. Step-by-Step Algorithm

1. Push the root with its value as the initial threshold.
2. While the stack is nonempty, pop a node and its saved ancestor maximum.
3. Count the node if its value is at least that maximum.
4. Take the maximum of the saved threshold and current value, then push the right and left children when present.
5. Return the count after traversal.

## 5. Optimal Java Solution

```java
import java.util.ArrayDeque;

class Solution {
    private record Frame(TreeNode node, int ancestorMax) {}

    public int goodNodes(TreeNode root) {
        ArrayDeque<Frame> stack = new ArrayDeque<>();
        stack.push(new Frame(root, root.val));
        int count = 0;
        while (!stack.isEmpty()) {
            Frame frame = stack.pop();
            TreeNode node = frame.node();
            if (node.val >= frame.ancestorMax()) {
                count++;
            }
            int max = Math.max(frame.ancestorMax(), node.val);
            if (node.right != null) {
                stack.push(new Frame(node.right, max));
            }
            if (node.left != null) {
                stack.push(new Frame(node.left, max));
            }
        }
        return count;
    }
}
```

### Code Explanation

The immutable frame pairs one branch with its own threshold. Pushing right before left makes the dry run a left-first DFS, although order does not affect the count.

## 6. Detailed Dry Run

### 6.1 Input

root = [3,1,4,3,null,1,5].

### 6.2 Initial State

The root frame uses threshold 3 and count starts at zero.

```mermaid
flowchart TD
    A["3: good"] --> B["1: threshold 3"]
    B --> C["3: good"]
    A --> D["4: good"]
    D --> E["1: threshold 4"]
    D --> F["5: good"]
```

### 6.3 Execution Trace

| Node path | Value | Incoming maximum | Good? | Count |
| --- | --- | --- | --- | --- |
| 3 | 3 | 3 | Yes | 1 |
| 3→1 | 1 | 3 | No | 1 |
| 3→1→3 | 3 | 3 | Yes | 2 |
| 3→4 | 4 | 3 | Yes | 3 |
| 3→4→1 | 1 | 4 | No | 3 |
| 3→4→5 | 5 | 4 | Yes | 4 |

### 6.4 Final State and Output

Return 4. The duplicate value 3 on the left qualifies because there is no greater ancestor.

## 7. Correctness Reasoning

For every nonroot stack frame, the saved maximum equals the maximum value on its strict ancestor path. This follows from each parent passing max(oldThreshold,parentValue). The root's threshold equals itself and gives its required result. The comparison at a nonroot node is exactly the stated criterion, and every node is visited once. The returned count is thus exact.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| One negative node | [-10] | 1 | Root is always good. |
| Equal chain | [3,3,null,3] | 3 | Equality qualifies. |
| Separate branches | [3,10,4] | 3 | Value 10 does not suppress node 4 on another branch. |
| Decreasing chain | [3,2,null,1] | 1 | Only the root qualifies. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Look for a decision based on an aggregate along each root-to-node path.

### 9.2 Problem-Solving Mental Model

Carry the smallest sufficient summary per branch rather than keeping a global maximum.

### 9.3 Key Insight to Remember

Ancestor maximum is a branch-local state, and ties pass.

### 9.4 Common Mistakes and Pitfalls

Do not share a mutable global threshold across sibling paths, and do not seed with zero on possibly negative inputs.

### 9.5 Interviewer Expectations

State the path invariant and explain stack use on deep trees.

### 9.6 Pattern Transfer

DFS can carry other path-local summaries such as minimum, parity, or a running sum when the node predicate depends on ancestry.

### 9.7 Memory Hook

Bring each branch's own maximum into the next node.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**Θ(n).** Inspect each of n nodes once and push each nonempty child once.

### 10.2 Space Complexity

**O(h) auxiliary.** Iterative DFS retains at most height h of pending sibling subtrees. **O(1) output.** Return a count.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
| --- | --- | --- |
| Time Complexity | Θ(n) | Inspect each of n nodes once and push each nonempty child once. |
| Auxiliary Space | O(h) | Iterative DFS retains at most height h of pending sibling subtrees. |
| Output Space | O(1) | Return a count. |

## 11. Quick Revision Notes

- Pattern: iterative DFS with path maximum.
- Current value qualifies on greater than or equal to the ancestor maximum.
- Each child receives max(current, ancestor maximum).
- Θ(n) time, O(h) auxiliary space.
- Bring each branch's own maximum into the next node.

## 12. References

- [LeetCode 1448 — Count Good Nodes in Binary Tree](https://leetcode.com/problems/count-good-nodes-in-binary-tree/description/)
