# LeetCode 113 — Path Sum II

## 1. Problem Statement

Return all root-to-leaf paths in the input binary tree whose node values sum to targetSum. Return each path as a list of values from root through a leaf. Internal nodes do not qualify as path endpoints. The tree remains unchanged.

### Problem Information

| Attribute | Details |
| --- | --- |
| LeetCode Number | 113 |
| Difficulty | Medium |
| Primary Pattern | Backtracking |
| Supporting Patterns | Iterative depth-first traversal, path sums |
| Data Structures | Node stack, mutable path, copied result paths |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/path-sum-ii/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| root = [1,2,3,0,null,-1], targetSum = 3 | [[1,2,0],[1,3,-1]] | Both leaves complete a valid path. |
| root = [1,2,3], targetSum = 5 | [] | Neither complete path sums to five. |

### Constraints

- 0 ≤ number of nodes ≤ 5000, −1000 ≤ Node.val ≤ 1000, and −1000 ≤ targetSum ≤ 1000.
- Negative entries are allowed. The running depth-first sum stays within int.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

During DFS the active node stack represents one root-to-current path. Add a node's value on entry and remove it on exit, and save a copy only at a qualifying leaf.

### 2.2 Pattern Recognition

The request enumerates root-to-leaf paths with a path-local constraint. Backtracking restores the path when moving between branches, and an explicit stack accounts for potentially deep trees.

### 2.3 Optimal Strategy

Traverse left first with an explicit stack, a current path, a running sum, and the most recently completed subtree root. When unable to descend left, visit an uncompleted right child if present. Otherwise pop and undo the current node.

### 2.4 Why This Approach?

Shared path state avoids repeatedly copying partial paths. Only output paths need copies, and iteration avoids call-stack dependence.

## 3. Interview Explanation

I would traverse the tree depth first and maintain the current path of values and its running sum. When I enter a node, I append its value and update the sum. If it is a leaf and the sum equals the target, I copy the current path into the result. I use an explicit stack so a skewed tree does not require deep recursion. After following the left side, I look at the node on top. I visit its right child if that subtree has not already finished. Otherwise I pop the node and remove its value from the path and sum. This restores the state for the next branch. The traversal visits each node once, and copying the qualifying paths accounts for the remaining work.

## 4. Step-by-Step Algorithm

1. Create an empty result, path, and stack, and set the running sum to zero.
2. While a current node or stack entry exists, enter the current node if present, adding its value to the path and sum.
3. Copy the path if the node is a matching leaf, then move to its left child.
4. When there is no current node, inspect the stack top. Move to its right child if present and different from the last completed subtree.
5. Otherwise pop that top, undo its path and sum contributions, and record it as completed.
6. Return all copied paths.

## 5. Optimal Java Solution

```java
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;

class Solution {
    public List<List<Integer>> pathSum(TreeNode root, int targetSum) {
        List<List<Integer>> result = new ArrayList<>();
        List<Integer> path = new ArrayList<>();
        ArrayDeque<TreeNode> stack = new ArrayDeque<>();
        TreeNode node = root;
        TreeNode completed = null;
        int sum = 0;

        while (node != null || !stack.isEmpty()) {
            if (node != null) {
                stack.push(node);
                path.add(node.val);
                sum += node.val;
                if (node.left == null && node.right == null && sum == targetSum) {
                    result.add(new ArrayList<>(path));
                }
                node = node.left;
            } else {
                TreeNode top = stack.peek();
                if (top.right != null && top.right != completed) {
                    node = top.right;
                } else {
                    completed = stack.pop();
                    sum -= completed.val;
                    path.remove(path.size() - 1);
                }
            }
        }
        return result;
    }
}
```

### Code Explanation

A finished subtree is identified by reference, not by value. When its root is popped, that reference tells the parent it can exit rather than descending into the same right branch again.

## 6. Detailed Dry Run

### 6.1 Input

root = [1,2,3,0,null,-1], targetSum = 3.

### 6.2 Initial State

The stack and path are empty, current points to root 1, and sum is zero.

```mermaid
flowchart TD
    A["1"] --> B["2: internal sum 3"]
    B --> C["0: leaf sum 3"]
    A --> D["3: internal sum 4"]
    D --> E["−1: leaf sum 3"]
```

### 6.3 Execution Trace

| Action | Active path | Sum | Result update |
| --- | --- | --- | --- |
| Enter 1, then 2 | [1,2] | 3 | None because 2 is internal |
| Enter leaf 0 | [1,2,0] | 3 | Copy [1,2,0] |
| Exit 0, then 2 | [1] | 1 | Keep prior copy |
| Enter 3 | [1,3] | 4 | None because 3 is internal |
| Enter leaf −1 | [1,3,−1] | 3 | Copy [1,3,−1] |
| Exit −1, 3, and 1 | [] | 0 | Traversal finished |

### 6.4 Final State and Output

Return [[1,2,0],[1,3,-1]] in left-first DFS order.

## 7. Correctness Reasoning

The explicit stack contains the current root-to-node path; path and sum agree with it because every push and pop updates all three together. Each left subtree is entered when its parent is first pushed. The right subtree is entered only after the left finishes and is never entered again, because immediately after its root is popped it becomes the saved completed reference. Thus every node and every leaf is entered exactly once. A path is emitted exactly upon finding a matching sum at a leaf, and its copy is independent of subsequent restoration. This gives all and only the required value paths.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Empty tree | [], target 0 | [] | No leaf path exists. |
| One matching node | [5], target 5 | [[5]] | Root is also a leaf. |
| Internal sum only | [1,2], target 1 | [] | A matching prefix does not qualify. |
| Negative continuation | [1,2,3,0,null,-1], target 3 | [[1,2,0],[1,3,-1]] | Cannot prune by exceeding target. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Look for all full root-to-leaf paths and a condition that can be maintained on the active branch.

### 9.2 Problem-Solving Mental Model

Separate traversal state from persistent output. Restore the branch state after each subtree and copy only when a complete path qualifies.

### 9.3 Key Insight to Remember

The active stack is exactly the current candidate path.

### 9.4 Common Mistakes and Pitfalls

Check both children before treating a node as a leaf, preserve path copies, and avoid sign-based pruning.

### 9.5 Interviewer Expectations

Explain how iterative DFS recognizes a completed right subtree and why output copying belongs in the time bound.

### 9.6 Pattern Transfer

The same traversal structure enumerates tree paths matching other branch-local aggregates or patterns.

### 9.7 Memory Hook

Add on entry, copy at a matching leaf, undo on exit.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**Θ(n+B).** Visit n nodes with constant traversal work each, then copy B node values across all matching paths.

### 10.2 Space Complexity

**O(h) auxiliary.** Both the current path and traversal stack use at most tree height h. The list copies counted in B are part of output. **O(B) output.** Store all qualifying paths and their entries.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
| --- | --- | --- |
| Time Complexity | Θ(n+B) | Visit n nodes with constant traversal work each, then copy B node values across all matching paths. |
| Auxiliary Space | O(h) | Both the current path and traversal stack use at most tree height h. The list copies counted in B are part of output. |
| Output Space | O(B) | Store all qualifying paths and their entries. |

## 11. Quick Revision Notes

- Pattern: iterative DFS with mutable path restoration.
- Track the last completed subtree by reference.
- The answer owns independent copies of matching root-to-leaf paths.
- Θ(n+B) time, O(h) auxiliary space.
- Add on entry, copy at a matching leaf, undo on exit.

## 12. References

- [LeetCode 113 — Path Sum II](https://leetcode.com/problems/path-sum-ii/description/)
