# LeetCode 236 — Lowest Common Ancestor of a Binary Tree

## 1. Problem Statement

Return the deepest node in a binary tree that is an ancestor of both target nodes p and q. A target counts as its own ancestor. Both nodes are present. The implementation returns the original node reference and does not change the tree.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 236 |
| Difficulty | Medium |
| Primary Pattern | Depth-First Search |
| Supporting Patterns | Active root-to-node path |
| Data Structures | ArrayDeque of traversal frames |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/lowest-common-ancestor-of-a-binary-tree/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `root = [3,5,1,6,2,0,8,null,null,7,4], p = 5, q = 1` | `3` | The targets are in opposite branches at the root. |
| `root = [3,5,1,6,2,0,8,null,null,7,4], p = 5, q = 4` | `5` | The first target is on the path to the second. |

### Constraints

- There are 2 through 100,000 nodes with unique values in `[-10^9,10^9]`.
- `p != q` and both references occur in the tree. A path can be too deep for recursive Java DFS.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

The deepest common ancestor is the last shared node of the two paths from the root. An explicit DFS stack is the path to its current node. After the first target appears, keep the lowest frame on that path that has not been popped.

### 2.2 Pattern Recognition

The tree has no parent links and no ordering by value. Path ancestry is structural, so a depth-first traversal can expose the shared prefix without storing parent pointers for the entire tree.

### 2.3 Optimal Strategy

Visit each node on frame entry. Save the first target's frame as a candidate. Each time the candidate's frame leaves the stack, lift it to its parent. When the other target appears, return the surviving candidate.

### 2.4 Why This Approach?

The candidate uses only active DFS frames, so a balanced tree needs logarithmic auxiliary storage, while a chain avoids recursion overflow.

## 3. Interview Explanation

I can think of the common ancestor as the end of the shared prefix of two paths from the root. I'll do iterative depth-first search, with a stack frame for each node on the current root-to-node path. When I find either target, I'll remember its frame. As I finish subtrees, if the frame I remembered is popped, I move my candidate to its parent. That candidate is now the deepest node on the first target's path that is still on the current path. When I enter the second target, this gives me the deepest node shared by both paths. It also handles a target that is an ancestor of the other. Each node is processed a constant number of times and the stack is bounded by tree height.

## 4. Step-by-Step Algorithm

1. Push the root frame with its traversal stage set to entry and set the candidate to null.
2. At entry, compare the current node by identity with both targets. Save the frame on the first hit and return the candidate node on the second.
3. Mark the frame ready for its right-child stage, then push its left child if present.
4. On the right-child stage, mark the frame ready to exit and push its right child if present.
5. On exit, pop the frame and move the candidate to the parent when the exiting frame is the candidate.

## 5. Optimal Java Solution

```java
import java.util.ArrayDeque;
import java.util.Deque;

class Solution {
    private static class Frame {
        final TreeNode node;
        int stage;

        Frame(TreeNode node) {
            this.node = node;
        }
    }

    public TreeNode lowestCommonAncestor(TreeNode root, TreeNode p, TreeNode q) {
        Deque<Frame> path = new ArrayDeque<>();
        path.push(new Frame(root));
        Frame candidate = null;

        while (!path.isEmpty()) {
            Frame frame = path.peek();
            if (frame.stage == 0) {
                if (frame.node == p || frame.node == q) {
                    if (candidate != null) {
                        return candidate.node;
                    }
                    candidate = frame;
                }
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
                if (frame == candidate) {
                    candidate = path.peek();
                }
            }
        }
        throw new IllegalArgumentException("Both targets must occur in the tree");
    }
}
```

### Code Explanation

Stage 0 is entry, stage 1 begins the right subtree, and stage 2 exits. Each frame on the stack belongs to the current root path. Updating the candidate on exit preserves the common prefix as DFS changes branches.

## 6. Detailed Dry Run

### 6.1 Input

`root = [3,5,1,6,2]`, `p = 6`, `q = 1`.

### 6.2 Initial State

DFS stack is `[3]` in root-to-top order and candidate is null.

```mermaid
flowchart TD
    R["3, common ancestor"] --> L["5"]
    R --> Q["1, second target"]
    L --> P["6, first target"]
    L --> B["2"]
```

### 6.3 Execution Trace

| Event | Active path after | Candidate after |
| --- | --- | --- |
| Enter 3 and descend left | `[3,5]` | None |
| Enter 5 and descend left | `[3,5,6]` | None |
| Enter 6, first hit | `[3,5,6]` | 6 |
| Finish 6 and pop | `[3,5]` | 5 |
| Enter and finish 2 | `[3,5]` | 5 |
| Finish 5 and pop | `[3]` | 3 |
| Enter 1, second hit | `[3,1]` | Return 3 |

### 6.4 Final State and Output

Return the original node valued 3, the deepest vertex on both target paths.

## 7. Correctness Reasoning

After the first hit, the candidate is the deepest frame of its root path that is still on the active stack. This holds when the first target is the top. Pushing a new node cannot revive a popped frame on the original path, because DFS visits each node once. Popping the candidate exposes its parent, the next deepest surviving frame on that original path. At entry of the second target, the stack holds exactly its root path, so the invariant identifies the lowest common ancestor.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Ancestor target | `[1,2], p=1, q=2` | `1` | Count a node as its own ancestor. |
| Sibling targets | `[1,2,3], p=2, q=3` | `1` | Candidate lifts at subtree exit. |
| Same branch | `[1,2,3,4,5], p=4, q=5` | `2` | The LCA can be below the root. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

The targets are guaranteed present and ancestry depends on coincident root paths.

### 9.2 Problem-Solving Mental Model

Find one target, then preserve the deepest possible common ancestor as traversal unwinds.

### 9.3 Key Insight to Remember

The candidate moves upward only when DFS leaves its subtree.

### 9.4 Common Mistakes and Pitfalls

Pushing siblings together makes a simple DFS stack cease to represent a root path. Compare references and handle the ancestor-target case.

### 9.5 Interviewer Expectations

Prove the candidate invariant and account for worst-case tree height.

### 9.6 Pattern Transfer

When parent links are given, intersecting ancestor paths can be done directly. Here frames reconstruct those paths without parent fields.

### 9.7 Memory Hook

Remember the first hit and lift it as DFS unwinds.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(n) worst case.** Each of n nodes can be entered once and its frame advanced through at most three states.

### 10.2 Space Complexity

**O(h) auxiliary.** The stack holds at most one root-to-node path of h nodes. **O(1) output.** Return a reference to an existing node.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(n) worst case | Each of n nodes can be entered once and its frame advanced through at most three states. |
| Auxiliary Space | O(h) | The stack holds at most one root-to-node path of h nodes. |
| Output Space | O(1) | Return a reference to an existing node. |

## 11. Quick Revision Notes

- Pattern and state — explicit DFS path with a surviving first-target frame.
- Invariant — candidate is the deepest shared frame with the first path.
- Boundary — one target can be the answer.
- Pitfall — update on frame exit, never on pushes to sibling paths.
- Time O(n) worst case. Auxiliary space O(h).
- Remember the first hit and lift it as DFS unwinds.

## 12. References

- [LeetCode 236 — Lowest Common Ancestor of a Binary Tree](https://leetcode.com/problems/lowest-common-ancestor-of-a-binary-tree/description/)
