# LeetCode 102 — Binary Tree Level Order Traversal

## 1. Problem Statement

Return a list of the binary tree's levels from the root downward. Each level lists node values in left-to-right order. Return an empty list for an empty tree. The solution preserves all original links.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 102 |
| Difficulty | Medium |
| Primary Pattern | Breadth-First Search |
| Supporting Patterns | Queue; depth batching |
| Data Structures | ArrayDeque and nested output lists |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/binary-tree-level-order-traversal/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `[3,9,20,null,null,15,7]` | `[[3],[9,20],[15,7]]` | Nodes are grouped by depth. |
| `[]` | `[]` | There are no levels. |

### Constraints

- The tree contains 0 through 2000 nodes, with values between −1000 and 1000.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

A FIFO traversal processes nodes in discovery order, which is by depth when every child is enqueued after its parent. Saving the current queue length separates one level from the next.

### 2.2 Pattern Recognition

“Level order” asks for breadth-first traversal, and grouping by depth requires a queue level boundary rather than a single flattened visit sequence.

### 2.3 Optimal Strategy

Enqueue the root if present. At each level, snapshot queue size and take exactly that many nodes from the front. Append each value. Enqueue left child before right child for the next level.

### 2.4 Why This Approach?

The queue holds only nearby levels. Processing one snapshot at a time avoids storing an explicit depth alongside every node.

## 3. Interview Explanation

I'll use a queue to visit the tree breadth first. At the start of each iteration, the queue contains exactly the nodes of the next level in left-to-right order. I'll save its size so I know how many nodes belong to that level, then dequeue that many, storing their values in a new result list. As I visit each node I enqueue its non-null left child and then its right child. Those children are at the next depth, so I leave them for the following iteration. This produces one result row for every level. Each node is enqueued and removed once, and the queue uses space proportional to the tree's maximum width.

## 4. Step-by-Step Algorithm

1. Create the result and return it immediately for a null root.
2. Enqueue the root. While the queue has nodes, save its size and create a level list.
3. Remove exactly the saved number of nodes. For each, append its value and enqueue non-null children left before right.
4. Append the completed level to the outer result and repeat until the queue is empty.

## 5. Optimal Java Solution

```java
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

class Solution {
    public List<List<Integer>> levelOrder(TreeNode root) {
        List<List<Integer>> result = new ArrayList<>();
        if (root == null) {
            return result;
        }

        Deque<TreeNode> queue = new ArrayDeque<>();
        queue.addLast(root);
        while (!queue.isEmpty()) {
            int levelSize = queue.size();
            List<Integer> level = new ArrayList<>(levelSize);
            for (int i = 0; i < levelSize; i++) {
                TreeNode node = queue.removeFirst();
                level.add(node.val);
                if (node.left != null) {
                    queue.addLast(node.left);
                }
                if (node.right != null) {
                    queue.addLast(node.right);
                }
            }
            result.add(level);
        }
        return result;
    }
}
```

### Code Explanation

The saved size stays fixed throughout a level even though the queue grows as children are discovered. Nulls are skipped so a zero-sized level is never emitted.

## 6. Detailed Dry Run

### 6.1 Input

`root = [3,9,20,null,null,15,7]`.

### 6.2 Initial State

Queue `[3]`, result empty.

```mermaid
flowchart TD
    A["3, depth 0"] --> B["9, depth 1"]
    A --> C["20, depth 1"]
    C --> D["15, depth 2"]
    C --> E["7, depth 2"]
```

### 6.3 Execution Trace

| Depth | Saved queue | Level output | Queue afterward |
| --- | --- | --- | --- |
| 0 | `[3]` | `[3]` | `[9,20]` |
| 1 | `[9,20]` | `[9,20]` | `[15,7]` |
| 2 | `[15,7]` | `[15,7]` | `[]` |

### 6.4 Final State and Output

Return `[[3],[9,20],[15,7]]`.

## 7. Correctness Reasoning

The initial queue holds all depth-zero nodes, in order. Assume at a level's start, it holds all nodes of that depth in left-to-right order. Removing exactly that count visits every current node while appending only their next-level children to the back. Since parents are visited left to right and left child is added before right child, the resulting queue contains exactly the next level in its required order. Induction proves every returned row.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Null root | `[]` | `[]` | No queue insertion. |
| Skewed | `[3,null,4,null,5]` | `[[3],[4],[5]]` | Width one. |
| Repeated values | `[1,1,1]` | `[[1],[1,1]]` | Nodes are grouped by depth regardless of values. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Group output by distance from the root and preserve left-to-right order within a level.

### 9.2 Problem-Solving Mental Model

Snapshot the number of present-level vertices before any next-level child is added.

### 9.3 Key Insight to Remember

Queue size at the start of each batch is the current level width.

### 9.4 Common Mistakes and Pitfalls

Testing the loop against a changing queue size mixes depths. Enqueuing right children first changes the traversal order.

### 9.5 Interviewer Expectations

Explain depth separation, empty input, and width-based auxiliary space.

### 9.6 Pattern Transfer

LeetCode 297 — Serialize and Deserialize Binary Tree uses similar breadth-first ordering plus null markers to preserve shape.

### 9.7 Memory Hook

Snapshot the level, process its nodes, queue their children.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**Θ(n) worst case.** Each of n nodes is queued, removed and emitted once.

### 10.2 Space Complexity

**O(W) auxiliary.** With maximum level width W, the queue can hold the suffix of one level and prefix of the next, at most 2W nodes. **Θ(n) output.** Return one entry per node, grouped into level lists.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | Θ(n) worst case | Each of n nodes is queued, removed and emitted once. |
| Auxiliary Space | O(W) | With maximum level width W, the queue can hold the suffix of one level and prefix of the next, at most 2W nodes. |
| Output Space | Θ(n) | Return one entry per node, grouped into level lists. |

## 11. Quick Revision Notes

- Pattern and state — FIFO traversal with a fixed level count.
- Invariant — a new iteration begins with exactly one depth in the queue.
- Boundary — skip null children.
- Pitfall — keep the current loop length fixed.
- Time Θ(n) worst case. Auxiliary space O(W).
- Snapshot the level, process its nodes, queue their children.

## 12. References

- [LeetCode 102 — Binary Tree Level Order Traversal](https://leetcode.com/problems/binary-tree-level-order-traversal/description/)
