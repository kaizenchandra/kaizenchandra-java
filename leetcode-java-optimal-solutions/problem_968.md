# LeetCode 968 — Binary Tree Cameras

## 1. Problem Statement

Place cameras on nodes of the given binary tree. A camera watches its node, its immediate children, and its parent when present. Return the fewest cameras needed to cover every node. The tree is unchanged.

### Problem Information

| Attribute | Details |
| --- | --- |
| LeetCode Number | 968 |
| Difficulty | Hard |
| Primary Pattern | Greedy Algorithms |
| Supporting Patterns | Postorder traversal, coverage states |
| Data Structures | Recursion stack and constant-size counter |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/binary-tree-cameras/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| [0,0,null,0,0] | 1 | A camera on the root's only child watches the entire tree. |
| [0] | 1 | The only node must watch itself. |

### Constraints

- The tree has between 1 and 1000 nodes. Every node value is zero.
- Only tree structure affects placement. A postorder traversal processes each possible camera location once.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

A leaf can generally be watched by its parent, which covers more of the remaining tree. More broadly, once a subtree is handled below its root, an uncovered root requires attention from its parent. Placing the camera there covers that child and may help higher up.

### 2.2 Pattern Recognition

Coverage is local to a node and its immediate neighbors. In a tree, postorder visits the places where lower decisions can become forced without interference from other branches.

### 2.3 Optimal Strategy

Each subtree reports whether its root is uncovered, covered, or holds a camera. A null subtree reports covered. Place a camera if either child is uncovered, otherwise report covered when either child has a camera. If neither condition holds, leave the current node uncovered for its parent. Add a camera when the actual root is still uncovered.

### 2.4 Why This Approach?

An uncovered child gives a concrete reason to place a camera. Moving any prospective camera that covers it upward to the parent preserves required coverage already established deeper in that child's subtree.

## 3. Interview Explanation

I would process the tree in postorder, so each child can report what it needs from its parent. There are three states: uncovered, covered without a camera, and has a camera. When either child is uncovered, I place a camera at the current node. That watches the child, this node, the other child, and the parent. If a child already has a camera, this node is watched and I do not need to add one here. Otherwise I can leave the node uncovered for its own parent to handle. The greedy placement is safe because the uncovered child's descendants have already been covered, so a camera chosen only to help that child can be moved to its parent. At the end I handle the root separately. The traversal is linear.

## 4. Step-by-Step Algorithm

1. Initialize the camera counter to zero and invoke a postorder traversal.
2. Return covered for any null child.
3. After evaluating both children, place a camera and return HAS_CAMERA if either is uncovered.
4. Otherwise return COVERED when a child has a camera, or UNCOVERED when neither has one.
5. Add one camera if the root reports UNCOVERED. Return the counter.

## 5. Optimal Java Solution

```java
class Solution {
    private static final int UNCOVERED = 0;
    private static final int COVERED = 1;
    private static final int HAS_CAMERA = 2;

    public int minCameraCover(TreeNode root) {
        int[] count = new int[1];
        return visit(root, count) == UNCOVERED ? count[0] + 1 : count[0];
    }

    private int visit(TreeNode node, int[] count) {
        if (node == null) {
            return COVERED;
        }
        int left = visit(node.left, count);
        int right = visit(node.right, count);
        if (left == UNCOVERED || right == UNCOVERED) {
            count[0]++;
            return HAS_CAMERA;
        }
        return left == HAS_CAMERA || right == HAS_CAMERA ? COVERED : UNCOVERED;
    }
}
```

### Code Explanation

The counter belongs to the current call and is shared with recursive frames through a one-element array. Null children contribute no coverage and require no action. UNCOVERED means only the subtree root remains unwatched.

## 6. Detailed Dry Run

### 6.1 Input

The root A has child B. B has leaf children C and D.

### 6.2 Initial State

No cameras are placed. Null links return COVERED.

```mermaid
flowchart TD
    A["A: watched by B"] --> B["B: camera"]
    B --> C["C: watched by B"]
    B --> D["D: watched by B"]
```

### 6.3 Execution Trace

| Node completed | Child states | Action | Returned state | Cameras |
| --- | --- | --- | --- | --- |
| C | COVERED, COVERED | Defer to B | UNCOVERED | 0 |
| D | COVERED, COVERED | Defer to B | UNCOVERED | 0 |
| B | UNCOVERED, UNCOVERED | Place camera | HAS_CAMERA | 1 |
| A | HAS_CAMERA, COVERED | Camera at B watches A | COVERED | 1 |

### 6.4 Final State and Output

Return 1. B's camera covers A, B, C, and D.

## 7. Correctness Reasoning

Each reported subtree has every proper descendant watched by the committed cameras. The recurrence preserves this: placing a camera watches any uncovered child, and the other cases have no uncovered children. Maintain that an optimal global solution contains all committed cameras. If processing parent p finds uncovered child c, some extra camera must cover c. It is at p, c, or one of c's children. If it is below p, move it to p. Any coverage lost within c's proper descendants was already guaranteed by committed cameras, while p can cover c and itself. This gives an optimal solution that includes the new camera. Other steps add none. If the root is uncovered at the end, some additional camera is necessary and adding one at the root suffices. Otherwise the committed cameras already cover the tree. The resulting count is optimal.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Singleton | [0] | 1 | Final root repair. |
| Full small tree | [0,0,0] | 1 | The root camera covers both leaves. |
| Four-node chain | [0,0,null,0,null,0] | 2 | A trailing root requires coverage. |
| Fork under root | [0,0,null,0,0] | 1 | A child camera watches in both directions. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Look for tree-local coverage and a parent that can serve more nodes than a leaf.

### 9.2 Problem-Solving Mental Model

Process the most constrained lower nodes first. Track only what a solved child subtree needs from the parent.

### 9.3 Key Insight to Remember

If a child root is uncovered, putting the camera one level higher covers it without sacrificing deeper coverage.

### 9.4 Common Mistakes and Pitfalls

An absent child is covered but has no camera. Check for an uncovered child before checking whether a sibling has a camera.

### 9.5 Interviewer Expectations

Explain each state and give the exchange argument that commits a camera safely.

### 9.6 Pattern Transfer

Postorder coverage states are useful for other tree placement tasks, although the exact exchange rule depends on the device's coverage radius and cost.

### 9.7 Memory Hook

An uncovered child asks its parent for a camera.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**Θ(n).** Visit each of the n tree nodes once and combine up to two child states.

### 10.2 Space Complexity

**O(h) auxiliary.** Recursion holds up to h frames for a tree of height h. A chain gives O(n). **O(1) output.** Return the minimum camera count.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
| --- | --- | --- |
| Time Complexity | Θ(n) | Visit each of the n tree nodes once and combine up to two child states. |
| Auxiliary Space | O(h) | Recursion holds up to h frames for a tree of height h. A chain gives O(n). |
| Output Space | O(1) | Return the minimum camera count. |

## 11. Quick Revision Notes

- Pattern: postorder greedy with three coverage states.
- All proper descendants are covered on return.
- Repair an uncovered root after traversing the tree.
- Θ(n) time, O(h) auxiliary space.
- An uncovered child asks its parent for a camera.

## 12. References

- [LeetCode 968 — Binary Tree Cameras](https://leetcode.com/problems/binary-tree-cameras/description/)
