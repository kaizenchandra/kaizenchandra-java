# LeetCode 257 — Binary Tree Paths

## 1. Problem Statement

Return every root-to-leaf path in a binary tree, formatted with decimal node values separated by "->". A leaf has no children. The paths can appear in any order and the tree remains unchanged.

### Problem Information

| Attribute | Details |
| --- | --- |
| LeetCode Number | 257 |
| Difficulty | Easy |
| Primary Pattern | Backtracking |
| Supporting Patterns | Depth-first traversal, output-sensitive construction |
| Data Structures | Recursive stack and StringBuilder |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/binary-tree-paths/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| [1,2,3,null,5] | ["1->2->5","1->3"] | Paths end only at leaves 5 and 3. |
| [-1] | ["-1"] | A one-node path has no separator. |

### Constraints

- 1 ≤ node count ≤ 100 and −100 ≤ Node.val ≤ 100.
- A height of at most 100 permits a simple recursive traversal.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

The prefix text to a node is shared by all of its descendant paths. Reuse a mutable buffer and restore it after exploring the node.

### 2.2 Pattern Recognition

The requirement is to enumerate complete tree paths and report a formatted result per leaf. DFS with backtracking exposes the current prefix and can copy only completed paths.

### 2.3 Optimal Strategy

On entry, save the builder length, append a separator if needed, and append the node's value. Save the text at a leaf or recurse into its existing children. Restore the old length before returning.

### 2.4 Why This Approach?

Every shared prefix is appended only during its traversal, avoiding separate string construction at each intermediate node.

## 3. Interview Explanation

I would walk the tree depth first while keeping the current path in a StringBuilder. On entry to a node I remember the previous length, add the separator if the path is nonempty, and append the node's value. If the node has no children, the builder now contains one complete root-to-leaf path, so I add a string copy to the result. Otherwise I visit its existing children. Once I finish the node's subtree, I restore the previous builder length so the next sibling sees only its own parent path. I never need to copy an incomplete prefix. The traversal visits each node once, and the only additional time beyond that is proportional to the characters in the returned strings.

## 4. Step-by-Step Algorithm

1. Start with an empty result list and builder, and visit the root.
2. Save the current builder length, append the separator when needed, then append the node value.
3. At a leaf, save a copy of the builder. Otherwise recurse into the left and right children that exist.
4. Restore the saved builder length before returning from the current node.
5. Return the list of saved path strings.

## 5. Optimal Java Solution

```java
import java.util.ArrayList;
import java.util.List;

class Solution {
    public List<String> binaryTreePaths(TreeNode root) {
        List<String> result = new ArrayList<>();
        visit(root, new StringBuilder(), result);
        return result;
    }

    private void visit(TreeNode node, StringBuilder path, List<String> result) {
        int before = path.length();
        if (before > 0) {
            path.append("->");
        }
        path.append(node.val);
        if (node.left == null && node.right == null) {
            result.add(path.toString());
        } else {
            if (node.left != null) {
                visit(node.left, path, result);
            }
            if (node.right != null) {
                visit(node.right, path, result);
            }
        }
        path.setLength(before);
    }
}
```

### Code Explanation

The saved length is frame-local and removes both separator and value at once. StringBuilder.toString snapshots the completed path before any restoration.

## 6. Detailed Dry Run

### 6.1 Input

root = [1,2,3,null,5].

### 6.2 Initial State

The path buffer and result are empty.

```mermaid
flowchart TD
    A["1"] --> B["1->2"]
    B --> C["Emit 1->2->5"]
    A --> D["Emit 1->3"]
```

### 6.3 Execution Trace

| Node or event | Path text | Result action |
| --- | --- | --- |
| Enter 1 | "1" | None |
| Enter 2 | "1->2" | None |
| Enter 5 | "1->2->5" | Save first path |
| Return from 5 and 2 | "1" | Restore root prefix |
| Enter 3 | "1->3" | Save second path |
| Return from 3 and 1 | "" | Done |

### 6.4 Final State and Output

Return ["1->2->5","1->3"].

## 7. Correctness Reasoning

On entry to a node the buffer contains exactly the path to its parent. Appending the separator and value makes it the exact current path. Recursing into each child explores every leaf under the node, with restoration returning the same parent prefix before processing any sibling. Every leaf has one root path, so the traversal saves precisely one correct string per leaf and no partial paths.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Singleton | [1] | ["1"] | No punctuation. |
| Negative chain | [-1,null,-2] | ["-1->-2"] | Signs remain part of values. |
| Two leaves | [1,2,3] | ["1->2","1->3"] | Restore state between siblings. |
| Missing left link | [1,2,3,null,5] | ["1->2->5","1->3"] | Internal node 2 is not treated as a leaf. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Look for output per leaf and shared prefixes between output paths.

### 9.2 Problem-Solving Mental Model

Retain only the active branch and decide where to snapshot and restore it.

### 9.3 Key Insight to Remember

The saved builder length is enough to undo everything appended by a subtree.

### 9.4 Common Mistakes and Pitfalls

Use both child links to detect a leaf, avoid trailing separators, and restore the previous length.

### 9.5 Interviewer Expectations

Explain copy ownership, recursion depth, and output-sensitive time.

### 9.6 Pattern Transfer

The same builder backtracking is useful for enumerating formatted paths or encoded decisions with shared prefixes.

### 9.7 Memory Hook

Append on entry, copy at leaves, and restore on return.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**Θ(n+B).** Visit n nodes once with bounded formatting per node and copy B total characters across the output paths.

### 10.2 Space Complexity

**O(h) auxiliary.** Store up to h recursion frames and one current path of O(h) characters under the bounded node-value lengths. **O(B) output.** Store the resulting path strings and their references.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
| --- | --- | --- |
| Time Complexity | Θ(n+B) | Visit n nodes once with bounded formatting per node and copy B total characters across the output paths. |
| Auxiliary Space | O(h) | Store up to h recursion frames and one current path of O(h) characters under the bounded node-value lengths. |
| Output Space | O(B) | Store the resulting path strings and their references. |

## 11. Quick Revision Notes

- Pattern: DFS with a reusable path builder.
- Only leaves emit output.
- Undo by restoring the previous character length.
- Θ(n+B) time, O(h) auxiliary space.
- Append on entry, copy at leaves, and restore on return.

## 12. References

- [LeetCode 257 — Binary Tree Paths](https://leetcode.com/problems/binary-tree-paths/description/)
