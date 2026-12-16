# LeetCode 337 — House Robber III

## 1. Problem Statement

Each node in a binary tree holds a nonnegative amount. Select houses totaling as much as possible without selecting both ends of any parent-child edge. Return the maximum total and leave the tree unchanged.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 337 |
| Difficulty | Medium |
| Primary Pattern | Dynamic Programming |
| Supporting Patterns | Tree postorder, independent set |
| Data Structures | Stack of node frames |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/house-robber-iii/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `[3,2,3,null,3,null,1]` | `7` | Choose the root and the two leaf grandchildren. |
| `[3,4,5,1,3,null,1]` | `9` | Choose the two children of the root. |

### Constraints

- The tree has 1 through 10,000 nodes. `0 ≤ Node.val ≤ 10,000`. A chain is allowed.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

Each subtree contributes differently depending on whether its root is selected. Knowing both possibilities is sufficient for the parent.

### 2.2 Pattern Recognition

The restriction applies to tree edges, so removing the root decision separates the child subproblems. Postorder processes them before their parent.

### 2.3 Optimal Strategy

A frame holds its current selected and skipped totals. A completed child contributes its skipped total to the parent's selected case and its best case to the parent's skipped total. Use an explicit stack to handle skew.

### 2.4 Why This Approach?

The algorithm solves each subtree once, and no skipped descendants need to be recomputed. A heap-backed stack avoids recursion depth depending on Java thread configuration.

## 3. Interview Explanation

I would compute two values per subtree: the best total when I rob its root, and the best total when I skip its root. If I rob a node, each child must be skipped, so I add the two child skip totals to the node's value. If I skip it, each child independently chooses the better of its two totals. I process the nodes in postorder so the child results are available before the parent. Because the input can be a long chain, I implement the traversal with frames in a deque. Each completed frame updates its parent before it is discarded. At the root I take the maximum of the two choices. Each node is handled once and the live stack uses O(h) space.

## 4. Step-by-Step Algorithm

1. Push a root frame whose take total is its value and whose skip total is zero.
2. At each top frame, schedule its left child first, then its right child if present.
3. After both child positions are processed, pop the frame.
4. If it was the root, return the larger result. Otherwise add its skip to the parent's take and its larger result to the parent's skip.

## 5. Optimal Java Solution

```java
import java.util.ArrayDeque;

class Solution {
    private static class Frame {
        final TreeNode node;
        int stage;
        int take;
        int skip;

        Frame(TreeNode node) {
            this.node = node;
            this.take = node.val;
        }
    }

    public int rob(TreeNode root) {
        ArrayDeque<Frame> pending = new ArrayDeque<>();
        pending.push(new Frame(root));
        while (true) {
            Frame current = pending.peek();
            if (current.stage < 2) {
                TreeNode child = current.stage++ == 0 ? current.node.left : current.node.right;
                if (child != null) {
                    pending.push(new Frame(child));
                }
                continue;
            }

            pending.pop();
            int best = Math.max(current.take, current.skip);
            if (pending.isEmpty()) {
                return best;
            }
            Frame parent = pending.peek();
            parent.take += current.skip;
            parent.skip += best;
        }
    }
}
```

### Code Explanation

The frame's stage is the next child position to schedule. A child slot advances before a nested frame is pushed, so resuming a parent never processes it twice.

## 6. Detailed Dry Run

### 6.1 Input

`root=[3,2,3,null,3,null,1]`.

### 6.2 Initial State

Push the root with take=3, skip=0.

```mermaid
flowchart BT
    A["Leaf 3: take 3, skip 0"] --> B["Node 2: take 2, skip 3"]
    C["Leaf 1: take 1, skip 0"] --> D["Node 3: take 3, skip 1"]
    B --> E["Root: take 7, skip 6"]
    D --> E
```

### 6.3 Execution Trace

| Completed node | Take | Skip | Effect on parent |
| --- | --- | --- | --- |
| Left leaf 3 | 3 | 0 | Node 2 accumulates take=2, skip=3 |
| Node 2 | 2 | 3 | Root accumulates take=6, skip=3 |
| Right leaf 1 | 1 | 0 | Right node 3 accumulates take=3, skip=1 |
| Right node 3 | 3 | 1 | Root accumulates take=7, skip=6 |
| Root 3 | 7 | 6 | Return 7 |

### 6.4 Final State and Output

Return 7, choosing the root and both leaves.

## 7. Correctness Reasoning

For a leaf, take is the node value and skip is zero. For an internal node, choosing it forbids each child but leaves their skipped subtree choices independent. Skipping it imposes no condition on its children, each of which can attain its own maximum. These disjoint child sums produce the exact pair by induction. Considering both root choices covers every feasible selection.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Singleton | `[5]` | `5` | Leaf choice. |
| Zeros | `[0,0,0]` | `0` | Both states may tie. |
| Three-node chain | `[2,1,null,2]` | `4` | Choose nonadjacent endpoints. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

A parent-child exclusion naturally yields one selected and one excluded DP state.

### 9.2 Problem-Solving Mental Model

Ask which information from a child changes when the parent is selected.

### 9.3 Key Insight to Remember

Take a node and both children must skip. Skip a node and each child is free to choose.

### 9.4 Common Mistakes and Pitfalls

Do not add a child's best result to a parent's take state. Handle skew with an explicit stack.

### 9.5 Interviewer Expectations

State the recurrences and explain why choices in distinct child subtrees are independent.

### 9.6 Pattern Transfer

House Robber (198) makes the same selected/skipped choice over a path instead of a tree.

### 9.7 Memory Hook

Return two profits per subtree, one per root choice.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(n).** Each of n nodes creates one frame, processes its two child slots, and contributes a pair once.

### 10.2 Space Complexity

**O(h) auxiliary.** The live explicit stack follows one root-to-leaf path of height h. **O(1) output.** Return one maximum amount.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(n) | Each of n nodes creates one frame, processes its two child slots, and contributes a pair once. |
| Auxiliary Space | O(h) | The live explicit stack follows one root-to-leaf path of height h. |
| Output Space | O(1) | Return one maximum amount. |

## 11. Quick Revision Notes

- Pattern is postorder tree DP.
- A frame carries the take and skip totals plus its child stage.
- Time O(n). Auxiliary space O(h).
- Return two profits per subtree, one per root choice.

## 12. References

- [LeetCode 337 — House Robber III](https://leetcode.com/problems/house-robber-iii/description/)
