# LeetCode 104 — Maximum Depth of Binary Tree

## 1. Problem Statement

Return the maximum depth of a binary tree, measured as the number of nodes on its longest path from the root to a leaf. An empty tree has depth zero. The implementation uses temporary threads and restores every original link before returning.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 104 |
| Difficulty | Easy |
| Primary Pattern | Tree Traversal |
| Supporting Patterns | Morris preorder; temporary threads |
| Data Structures | Tree and scalar references |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/maximum-depth-of-binary-tree/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `[3,9,20,null,null,15,7]` | 3 | Paths through node 20 reach a third level. |
| `[1,null,2]` | 2 | A right-only child contributes one level. |

### Constraints

- The tree can be empty or have up to 10,000 nodes. Values range from −100 to 100 and do not affect depth.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

A temporary link from the rightmost node of a left subtree back to its parent lets traversal return without storing a stack. The length of that predecessor path tells how much depth to undo.

### 2.2 Pattern Recognition

A large skewed tree makes recursive depth risky. Morris traversal can retain the asymptotic time of DFS while reducing auxiliary space to constant.

### 2.3 Optimal Strategy

Visit nodes in Morris preorder. Count depth upon each real first visit. When detecting an existing thread back from the left subtree, remove it and subtract the predecessor path length to recover the parent depth.

### 2.4 Why This Approach?

Only originally null right links are used as return edges, and each is restored. The algorithm visits the tree in linear aggregate work without frame allocations.

## 3. Interview Explanation

I’ll use Morris traversal so the height computation doesn’t require a recursion stack. On an ordinary first visit I increase the depth and update the maximum. If a node has a left child, I find the rightmost node in that left subtree. Its null right link can temporarily point back to the current node, giving me a way to return. On the second encounter I recognize that thread, remove it, and subtract the number of edges from the current node down to its predecessor. That adjusts the recorded depth back to the current node before I move right. The predecessor paths are explored only a bounded number of times in total, and all temporary links are restored.

## 4. Step-by-Step Algorithm

1. Start at the root with depth and maximum zero.
2. For a node lacking a left child, count its visit and follow its right link.
3. Otherwise find its left subtree's rightmost predecessor, counting edges to it. If no thread exists, count the current visit, create a return thread, and move left.
4. If the thread exists, remove it, reduce depth by the counted path length, and move right.
5. Finish when the current reference is null and return the maximum.

## 5. Optimal Java Solution

```java
class Solution {
    public int maxDepth(TreeNode root) {
        TreeNode node = root;
        int depth = 0;
        int best = 0;
        while (node != null) {
            if (node.left == null) {
                best = Math.max(best, ++depth);
                node = node.right;
                continue;
            }

            TreeNode predecessor = node.left;
            int distance = 1;
            while (predecessor.right != null && predecessor.right != node) {
                predecessor = predecessor.right;
                distance++;
            }
            if (predecessor.right == null) {
                best = Math.max(best, ++depth);
                predecessor.right = node;
                node = node.left;
            } else {
                predecessor.right = null;
                depth -= distance;
                node = node.right;
            }
        }
        return best;
    }
}
```

### Code Explanation

The depth counter measures the most recent real visit until a thread is removed. A return encounter is not another visit, so it only restores the depth and original link.

## 6. Detailed Dry Run

### 6.1 Input

`root=[1,2,3,4,5]`.

### 6.2 Initial State

Depth 0, maximum 0. Tree links are unmodified.

```mermaid
flowchart TD
    A["1, depth 1"] --> B["2, depth 2"]
    A --> C["3, depth 2"]
    B --> D["4, depth 3"]
    B --> E["5, depth 3"]
    D -. return thread .-> B
    E -. return thread .-> A
```

### 6.3 Execution Trace

| Encounter | Depth afterward | Pointer action |
| --- | --- | --- |
| First visit 1 | 1 | Thread 5→1, descend to 2. |
| First visit 2 | 2 | Thread 4→2, descend to 4. |
| Visit 4 | 3 | Follow its thread to 2. |
| Return to 2 | 2 | Remove thread 4→2, subtract one, enter 5. |
| Visit 5 | 3 | Follow its thread to 1. |
| Return to 1 | 1 | Remove thread 5→1, subtract two, enter 3. |
| Visit 3 | 2 | Follow null and finish. |

### 6.4 Final State and Output

Return 3. Both threads have been removed and every initial link is restored.

## 7. Correctness Reasoning

On first entering via a real child link, depth holds the parent's depth, so incrementing records the correct node depth. A thread is followed only after finishing its left subtree, from the rightmost predecessor. At the return encounter the counter holds that predecessor's depth. The scanned left-then-right path gives exactly the number of edges back to the parent, so subtracting it restores the parent's depth before moving right. Thread creation and removal make every subtree complete before continuing and restore every temporary pointer. Every node's first encounter is measured, and the maximum node depth equals the maximum root-to-leaf depth.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Empty | `[]` | 0 | Never enter the loop. |
| Left chain | `[1,2,null,3]` | 3 | Nested threads restore depth. |
| Right chain | `[1,null,2,null,3]` | 3 | Ordinary visits require no threads. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

The requested result is a scalar and links may be restored after temporary traversal changes.

### 9.2 Problem-Solving Mental Model

Pair each return thread with the exact depth correction needed upon following it.

### 9.3 Key Insight to Remember

Returning by a thread reverses the depth of the left-to-right predecessor path in one correction.

### 9.4 Common Mistakes and Pitfalls

Counting a thread return as a node visit overstates depth. Forgetting to remove a thread leaves a cycle.

### 9.5 Interviewer Expectations

Explain the two encounter cases, argue linear predecessor work, and show that no links are left changed.

### 9.6 Pattern Transfer

Morris inorder uses the same temporary predecessor link but processes a node at a different encounter.

### 9.7 Memory Hook

Count first visits and undo the predecessor distance on return.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**Θ(n) worst case.** Each real node is visited and each temporary thread is processed twice. Traversals of the predecessor paths have O(n) aggregate length.

### 10.2 Space Complexity

**O(1) auxiliary.** Track current depth and temporary pointer references, using temporary null-link rewiring instead of a stack. **O(1) output.** Return one depth.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | Θ(n) worst case | Each real node is visited and each temporary thread is processed twice. Traversals of the predecessor paths have O(n) aggregate length. |
| Auxiliary Space | O(1) | Track current depth and temporary pointer references, using temporary null-link rewiring instead of a stack. |
| Output Space | O(1) | Return one depth. |

## 11. Quick Revision Notes

- Pattern — Morris traversal with depth tracking.
- Invariant — a real first visit records the node's correct depth.
- Boundary — empty tree returns zero.
- Pitfall — remove every thread before moving right.
- Time Θ(n) worst case. Auxiliary space O(1).
- Count first visits and undo the predecessor distance on return.

## 12. References

- [LeetCode 104 — Maximum Depth of Binary Tree](https://leetcode.com/problems/maximum-depth-of-binary-tree/description/)
