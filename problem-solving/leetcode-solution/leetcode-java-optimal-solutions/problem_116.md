# LeetCode 116 — Populating Next Right Pointers in Each Node

## 1. Problem Statement

Given a perfect binary tree whose nodes include a `next` field initialized to null, set each node's next reference to its neighbor immediately to the right on the same level. The rightmost node on each level has a null next reference. Return the original root, including null for an empty tree.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 116 |
| Difficulty | Medium |
| Primary Pattern | Tree Traversal |
| Supporting Patterns | In-place level linking |
| Data Structures | Node pointers |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/populating-next-right-pointers-in-each-node/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `root=[1,2,3,4,5,6,7]` | `[1,#,2,3,#,4,5,6,7,#]` | The judge's display separates next chains with #. |
| `root=[]` | `[]` | No nodes need links. |

### Constraints

- There are 0 through `2¹²−1` nodes. Each node value lies in `[−1000,1000]`.
- Every internal node has two children, all leaves are on the same level, and all initial next links are null.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

The next links we build on one level form the traversal path for the next pass. A child either connects to its sibling or across to the left child of its parent's next neighbor.

### 2.2 Pattern Recognition

Perfect structure guarantees the cross-parent neighbor exists whenever a next parent exists. Existing next pointers can replace a BFS queue.

### 2.3 Optimal Strategy

Use a pointer to the leftmost parent of each level. Walk that level through next references, connecting both children of each parent. Then descend to the leftmost child and repeat until the level has no children.

### 2.4 Why This Approach?

Each new link is determined using local parent and neighbor references. Reusing output links as navigation meets the constant-space follow-up.

## 3. Interview Explanation

I would process levels from top to bottom, using next pointers that are already correct on the current level. Start with the root, which is alone. For any parent, its left child links to its right child. For the right child, the next node is the left child of the parent's next neighbor, provided that neighbor exists. Otherwise the right child is the last node of the level and its next is null. Because the tree is perfect, every parent on a non-leaf level has both children. Once I finish one level, I move down through the leftmost child and walk the newly linked chain. I stop when that leftmost node has no children. This links each node once in linear time and avoids a queue or recursive stack.

## 4. Step-by-Step Algorithm

1. Start with the root as the leftmost node.
2. While the leftmost node exists and has a child, walk all parents in that level through next pointers.
3. Set each left child's next to its sibling.
4. Set each right child's next to the next parent's left child when present, otherwise null.
5. Descend to the leftmost child and return root after all internal levels are processed.

## 5. Optimal Java Solution

```java
class Solution {
    public Node connect(Node root) {
        Node level = root;
        while (level != null && level.left != null) {
            for (Node parent = level; parent != null; parent = parent.next) {
                parent.left.next = parent.right;
                parent.right.next = parent.next == null ? null : parent.next.left;
            }
            level = level.left;
        }
        return root;
    }
}
```

### Code Explanation

The outer loop starts only on an internal level because leaf depth is uniform. The inner loop can walk existing next links safely because the previous outer iteration completed them.

## 6. Detailed Dry Run

### 6.1 Input

`root=[1,2,3,4,5,6,7]`.

### 6.2 Initial State

The root is the leftmost parent, and all next links are null.

```mermaid
flowchart LR
    A["4: left child of 2"] -->|"Sibling"| B["5: right child of 2"]
    B -->|"Across from parent 2 to 3"| C["6: left child of 3"]
    C -->|"Sibling"| D["7: right child of 3"]
    D --> E["null"]
```

### 6.3 Execution Trace

| Parent | Same-parent link | Cross-parent or right-edge link | Newly completed level |
| --- | --- | --- | --- |
| 1 | 2→3 | 3→null | 2→3→null |
| 2 | 4→5 | 5→6 | In progress |
| 3 | 6→7 | 7→null | 4→5→6→7→null |

### 6.4 Final State and Output

Return root 1. The next chains for its levels are 1, 2→3, and 4→5→6→7.

## 7. Correctness Reasoning

The root level is linked correctly at the start. Given that the current parent level is linked correctly, its walk visits parents in order. The left child's next is exactly its sibling. The right child is followed by the next parent's left child, or by no node when there is no next parent. This constructs the correct entire next level. Induction reaches all levels.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Empty tree | `[]` | `[]` | Immediate return. |
| Single root | `[1]` | `[1,#]` | Root next remains null. |
| Two levels | `[1,2,3]` | `[1,#,2,3,#]` | One sibling and right-edge assignment. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Level-order linkage, perfect child structure, and constant extra space.

### 9.2 Problem-Solving Mental Model

Use the established parent-level chain to find the only two possible types of child neighbors.

### 9.3 Key Insight to Remember

A right child's next neighbor is the next parent's left child.

### 9.4 Common Mistakes and Pitfalls

Always handle a null next parent. Do not rely on the perfect-tree rule for arbitrary binary trees.

### 9.5 Interviewer Expectations

Show that each completed chain enables the next traversal and address the absent-root case.

### 9.6 Pattern Transfer

Populating Next Right Pointers in Each Node II (117) generalizes to missing children and must build next-level links without assuming siblings exist.

### 9.7 Memory Hook

Link siblings, then bridge to the next parent's left child.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(n).** Each internal node of the n-node perfect tree is processed once and each child link is set once.

### 10.2 Space Complexity

**O(1) auxiliary.** Reuse next fields to traverse completed levels and keep only scalar references. **O(1) output.** Return the supplied root after mutation.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(n) | Each internal node of the n-node perfect tree is processed once and each child link is set once. |
| Auxiliary Space | O(1) | Reuse next fields to traverse completed levels and keep only scalar references. |
| Output Space | O(1) | Return the supplied root after mutation. |

## 11. Quick Revision Notes

- Pattern: in-place level traversal using next pointers.
- Parent next chains are already complete.
- Walk across, then descend the left edge.
- Bounds: O(n) time and O(1) space.
- Hook: sibling within, left child across.
- Time O(n). Auxiliary space O(1).
- Link siblings, then bridge to the next parent's left child.

## 12. References

- [LeetCode 116 — Populating Next Right Pointers in Each Node](https://leetcode.com/problems/populating-next-right-pointers-in-each-node/description/)
