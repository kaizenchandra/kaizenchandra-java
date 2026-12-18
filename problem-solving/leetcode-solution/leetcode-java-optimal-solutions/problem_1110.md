# LeetCode 1110 — Delete Nodes And Return Forest

## 1. Problem Statement

Delete every node whose value is listed in to_delete and return the roots of the remaining connected trees, in any order. Unremoved parent-child relations remain intact. The implementation rewires existing child pointers and reuses the surviving nodes.

### Problem Information

| Attribute | Details |
| --- | --- |
| LeetCode Number | 1110 |
| Difficulty | Medium |
| Primary Pattern | Depth-First Search |
| Supporting Patterns | Tree pruning, bounded membership lookup |
| Data Structures | Boolean deletion table, recursion stack |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/delete-nodes-and-return-forest/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| root = [1,2,3,4,5,6,7], to_delete = [3,5] | [[1,2,null,4],[6],[7]] | Deleting 3 promotes 6 and 7, and deleting 5 clears one child pointer. |
| root = [1], to_delete = [1] | [] | No nodes survive. |

### Constraints

- The tree has at most 1000 nodes. Node values are distinct and in [1,1000].
- to_delete has at most 1000 entries, with distinct values in [1,1000]. The bounded domain permits direct deletion marks.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

A surviving node becomes a forest root exactly when its parent is absent or deleted. The traversal can discover this from the parent and independently return the new root of the retained subtree for reattachment.

### 2.2 Pattern Recognition

Deletion can both detach a child from a retained node and promote children of a deleted node. DFS can carry the root-candidate condition down and return the new child pointer back up.

### 2.3 Optimal Strategy

Mark the deletion values. Visit each node with a flag saying its parent is absent or deleted. Add it to the forest if the flag is set and the node survives. Recurse into both children using the current deletion state as their flag, save the resulting pointers, and return null when the current node is deleted.

### 2.4 Why This Approach?

One traversal determines every component root and clears every deleted child edge. A deleted node's owner does not need a later search for its surviving children.

## 3. Interview Explanation

I would mark the deletion values in a boolean array because the keys are bounded. While traversing the tree, I pass whether the current node has no surviving parent. The original root starts with that flag set. If a marked candidate survives, I add its reference to the forest. Then I visit its children. Their root-candidate flag depends on whether the current node is deleted. Each recursive call returns either the surviving node or null, which lets me replace the corresponding child pointer and cut every deleted edge. Even a deleted node visits its children because they may become roots. The traversal visits each node once, and its stack space is proportional to the height.

## 4. Step-by-Step Algorithm

1. Mark all to_delete values in a boolean array and create the forest list.
2. Call traversal on the original root as a root candidate.
3. If the current node is null, return null. Otherwise read its deletion mark.
4. Add a surviving root candidate to the result.
5. Traverse both children with the current deletion mark as their root-candidate flag and save their returned pointers.
6. Return either null for a deleted node or the retained node. Return the accumulated root references.

## 5. Optimal Java Solution

```java
import java.util.ArrayList;
import java.util.List;

class Solution {
    public List<TreeNode> delNodes(TreeNode root, int[] to_delete) {
        boolean[] removed = new boolean[1001];
        for (int value : to_delete) {
            removed[value] = true;
        }
        List<TreeNode> forest = new ArrayList<>();
        prune(root, true, removed, forest);
        return forest;
    }

    private TreeNode prune(TreeNode node, boolean candidate, boolean[] removed,
                           List<TreeNode> forest) {
        if (node == null) {
            return null;
        }
        boolean deleted = removed[node.val];
        if (candidate && !deleted) {
            forest.add(node);
        }
        node.left = prune(node.left, deleted, removed, forest);
        node.right = prune(node.right, deleted, removed, forest);
        return deleted ? null : node;
    }
}
```

### Code Explanation

The forest can store a root before its child pointers are pruned because the reference points to the same object. Replacing child pointers on every visit keeps promoted nodes separate from retained parents.

## 6. Detailed Dry Run

### 6.1 Input

root = [1,2,3,4,5,6,7], to_delete = [3,5].

### 6.2 Initial State

The deletion marks are 3 and 5. The forest is empty. The root candidate for node 1 is true.

```mermaid
flowchart TD
    A["1: root"] --> B["2"]
    B --> D["4"]
    B -. "removed edge" .-> E["5: deleted"]
    A -. "removed edge" .-> C["3: deleted"]
    C -. "promotes" .-> F["6: new root"]
    C -. "promotes" .-> G["7: new root"]
```

### 6.3 Execution Trace

| Preorder visit | Deleted? | Root candidate? | Forest action | Pointer returned after children |
| --- | --- | --- | --- | --- |
| 1 | No | Yes | Add 1 | Node 1 |
| 2 | No | No | None | Node 2 |
| 4 | No | No | None | Node 4 |
| 5 | Yes | No | None | null |
| 3 | Yes | No | None | null |
| 6 | No | Yes | Add 6 | Node 6 |
| 7 | No | Yes | Add 7 | Node 7 |

### 6.4 Final State and Output

Return roots 1, 6, and 7. Node 1's right child and node 2's right child are cleared.

## 7. Correctness Reasoning

Every retained node with a retained parent stays connected through the original edge. Every retained node with an absent or deleted parent has no incoming retained edge and is a component root. The recursion supplies precisely that condition: true at the input root and exactly the parent's deletion state for all children. Every surviving qualifying node is appended once. By induction on subtree size, each returned pointer is either the retained root with its surviving child edges, or null for a deleted root. Thus all deleted edges are cleared and the forest roots describe exactly the remaining components.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Delete only node | [1], [1] | [] | Empty forest. |
| No deletion | [1,2], [] | [[1,2]] | Original root remains. |
| Delete root | [1,2,3], [1] | [[2],[3]] | Both children promoted. |
| Adjacent deletions | [1,2,null,3], [1,2] | [[3]] | Deleted root candidates are suppressed. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Look for removals that split a tree into components with new roots.

### 9.2 Problem-Solving Mental Model

Track whether the parent edge survives, and let child pruning return the pointer that should remain.

### 9.3 Key Insight to Remember

A forest root is precisely a surviving node without a surviving parent.

### 9.4 Common Mistakes and Pitfalls

Traverse children even when their parent is deleted. Clear deleted child pointers and avoid adding a deleted candidate root.

### 9.5 Interviewer Expectations

Explain the downward flag, the upward return value, and the mutation behavior.

### 9.6 Pattern Transfer

The same two-direction DFS can prune other tree predicates while reporting the newly separated subtrees.

### 9.7 Memory Hook

A deleted parent promotes its surviving children.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**Θ(n+d+U).** Mark d deletion values and visit n nodes once, with a U=1001 entry boolean table.

### 10.2 Space Complexity

**O(h+U) auxiliary.** The traversal uses up to h frames, and the deletion markers use a bounded table. **O(r) output.** Return references to r component roots, reusing the surviving nodes.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
| --- | --- | --- |
| Time Complexity | Θ(n+d+U) | Mark d deletion values and visit n nodes once, with a U=1001 entry boolean table. |
| Auxiliary Space | O(h+U) | The traversal uses up to h frames, and the deletion markers use a bounded table. |
| Output Space | O(r) | Return references to r component roots, reusing the surviving nodes. |

## 11. Quick Revision Notes

- Pattern: DFS with a root-candidate flag.
- Return null across a deleted child edge.
- Reuse surviving tree objects in the forest.
- Θ(n+d+U) time, O(h+U) auxiliary space.
- A deleted parent promotes its surviving children.

## 12. References

- [LeetCode 1110 — Delete Nodes And Return Forest](https://leetcode.com/problems/delete-nodes-and-return-forest/description/)
