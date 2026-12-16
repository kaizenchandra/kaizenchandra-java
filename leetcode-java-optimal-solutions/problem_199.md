# LeetCode 199 — Binary Tree Right Side View

## 1. Problem Statement

Given a binary tree, return the sequence of values visible when viewed from its right side, ordered from root depth toward the leaves. The visible value at each depth belongs to its furthest-right node. An empty tree produces an empty result. The solution does not mutate the tree.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 199 |
| Difficulty | Medium |
| Primary Pattern | Depth-First Search |
| Supporting Patterns | Right-first preorder |
| Data Structures | Recursion stack and result list |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/binary-tree-right-side-view/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `[1,2,3,null,5,null,4]` | `[1,3,4]` | The right branch covers depths one and two. |
| `[1,2,3,null,5]` | `[1,3,5]` | The left subtree supplies the deepest visible value. |

### Constraints

- The tree has 0 through 100 nodes.
- Values lie in `[-100,100]`. This node limit keeps recursion depth small.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

At a fixed depth, any node reached through a right child occurs to the right of every node at that depth in the corresponding left subtree. A right-first DFS sees the visible node first at each level.

### 2.2 Pattern Recognition

The output needs one node per depth and uses position, independent of its value. Choosing a traversal order lets the first visit at each depth serve as the selection rule.

### 2.3 Optimal Strategy

Visit the current node before descendants, then visit right before left. Append only the first time a given depth is encountered.

### 2.4 Why This Approach?

Right-first DFS visits every node exactly once and its scratch space depends on height instead of maximum width.

## 3. Interview Explanation

For the view from the right, I need the first node I'd encounter looking across each level from right to left. I'll get that ordering with a depth-first traversal that visits the right child before the left child. I carry the depth in each call. When the current depth equals the number of entries I've recorded, it means I'm seeing that level for the first time, so I append the node's value. Then I continue through both subtrees, because the left subtree might extend below the right. With an empty root the recursive helper immediately returns an empty result. Each node is visited once, and the recursion stack uses space proportional to tree height.

## 4. Step-by-Step Algorithm

1. Create an empty result list and traverse from the root at depth zero.
2. Return immediately on a null node.
3. If depth equals the list size, append the current value.
4. Traverse the right child then the left child, increasing depth by one in both calls.
5. Return the result when traversal finishes.

## 5. Optimal Java Solution

```java
import java.util.ArrayList;
import java.util.List;

class Solution {
    public List<Integer> rightSideView(TreeNode root) {
        List<Integer> view = new ArrayList<>();
        visit(root, 0, view);
        return view;
    }

    private void visit(TreeNode node, int depth, List<Integer> view) {
        if (node == null) {
            return;
        }
        if (depth == view.size()) {
            view.add(node.val);
        }
        visit(node.right, depth + 1, view);
        visit(node.left, depth + 1, view);
    }
}
```

### Code Explanation

Depths cannot reach a new level before its ancestors have introduced all shallower levels. Therefore the list size exactly identifies the next unseen depth.

## 6. Detailed Dry Run

### 6.1 Input

`root = [1,2,3,null,5]`.

### 6.2 Initial State

Start at node 1 with depth zero and an empty result list.

```mermaid
flowchart TD
    A["1, first at depth 0"] -->|left| B["2, second at depth 1"]
    A -->|right, visited first| C["3, first at depth 1"]
    B -->|right| D["5, first at depth 2"]
```

### 6.3 Execution Trace

| Non-null visit | Depth | Action | Result |
| --- | --- | --- | --- |
| 1 | 0 | First node at depth 0 | `[1]` |
| 3 | 1 | First node at depth 1 | `[1,3]` |
| 2 | 1 | Depth already recorded | `[1,3]` |
| 5 | 2 | First node at depth 2 | `[1,3,5]` |

### 6.4 Final State and Output

Return `[1,3,5]`. Depth 2 is visible through the deeper left subtree.

## 7. Correctness Reasoning

For any two nodes of the same depth, the first differing edge in their root paths places one in a right subtree and the other in a left subtree. Right-first DFS visits the right subtree first, making its member the earlier visit. Thus each depth's first node is its furthest-right node. The size test appends it once, and its ancestors ensure shallower depths are already present. The resulting order is top to bottom.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Empty tree | `[]` | `[]` | Null root is handled. |
| Only left branches | `[1,2,null,3]` | `[1,2,3]` | View still contains left-only depths. |
| Mixed width | `[1,2,3,null,5,null,4]` | `[1,3,4]` | Prefer 4 to 5 at depth two. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Rightmost position at each depth is a traversal ordering choice, and node values do not participate.

### 9.2 Problem-Solving Mental Model

Engineer the traversal so the desired node arrives first, then record only its first visit per depth.

### 9.3 Key Insight to Remember

Right-first preorder finds the rightmost node independently at each depth.

### 9.4 Common Mistakes and Pitfalls

Traversing only right pointers loses visible nodes in a deeper left branch. Tracking values rather than depths fails on duplicate values.

### 9.5 Interviewer Expectations

Explain the per-depth order and include both recursion and output space.

### 9.6 Pattern Transfer

A left-side view results from the same first-at-depth principle with left-child priority.

### 9.7 Memory Hook

Visit right first and write each depth once.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(n) worst case.** Visit each of n nodes once with constant work and amortized constant-time result appends.

### 10.2 Space Complexity

**O(h) auxiliary.** The recursion follows a root-to-node path of height h, counting nodes. **O(h) output.** One value is returned at each nonempty depth.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(n) worst case | Visit each of n nodes once with constant work and amortized constant-time result appends. |
| Auxiliary Space | O(h) | The recursion follows a root-to-node path of height h, counting nodes. |
| Output Space | O(h) | One value is returned at each nonempty depth. |

## 11. Quick Revision Notes

- Pattern and state — right-first preorder with a depth counter.
- Invariant — every recorded depth contains its furthest-right visited candidate, which is its first visit.
- Boundary — left subtrees can reveal deeper levels.
- Pitfall — traverse both children.
- Time O(n) worst case. Auxiliary space O(h).
- Visit right first and write each depth once.

## 12. References

- [LeetCode 199 — Binary Tree Right Side View](https://leetcode.com/problems/binary-tree-right-side-view/description/)
