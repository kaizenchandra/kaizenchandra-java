# LeetCode 863 — All Nodes Distance K in Binary Tree

## 1. Problem Statement

Given the root of a binary tree, a target node belonging to it, and a nonnegative k, return the values of all nodes exactly k edges from the target. Paths may move up or down the tree. Any answer order is allowed, and the tree is preserved.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 863 |
| Difficulty | Medium |
| Primary Pattern | Breadth-First Search |
| Supporting Patterns | Tree traversal, parent indexing |
| Data Structures | Direct-address parent and seen arrays, deque |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/all-nodes-distance-k-in-binary-tree/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `root=[3,5,1,6,2,0,8,null,null,7,4], target=5, k=2` | `[7,4,1]` | Each listed node is two edges away from 5. |
| `root=[1], target=1, k=3` | `[]` | The tree has no edge. |

### Constraints

- There are 1 through 500 nodes. Distinct node values lie in `[0,500]`, permitting direct addressing.
- The target exists in the tree and `0 ≤ k ≤ 1000`.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

Distance is measured in edges, and the unique path in a tree can go through a parent. Add quick parent lookup so the BFS can traverse the same tree in both directions.

### 2.2 Pattern Recognition

“Exactly k edges” gives an unweighted BFS layer. The standard node API exposes children only, so a preparatory traversal supplies each missing parent reference.

### 2.3 Optimal Strategy

Return the target directly for k zero. Traverse from the root to index parents by the child's unique value. Then reuse the deque for a layer-by-layer BFS from the target, marking a node before enqueueing it. Read values from the frontier after k expansions.

### 2.4 Why This Approach?

The parent table adds only one reverse reference per node. A separate adjacency-list graph would duplicate references for edges already stored by the tree.

## 3. Interview Explanation

Distance is the number of edges, so I want a BFS from the target. Moving toward the root is legal, but the binary tree gives me links to children only. I first walk from the root and remember every child's parent. A node value is unique and bounded, so I can index the parents and visited flags by value. Then I put the target into a queue. I process one full layer at a time, trying the left child, right child, and parent of every node. I mark each neighbor before enqueueing it to stop the search from going back across an edge. After k layers the queue contains exactly the nodes at distance k, whose values I return. Both passes take linear time in the number of nodes for the fixed value domain. The queue uses linear space and the tables use 501 entries each.

## 4. Step-by-Step Algorithm

1. Create the answer list. For k zero, append the target and return it.
2. Traverse the tree from the root, storing each encountered child's parent and enqueueing that child.
3. Start a new traversal with the target as the only queued and visited node.
4. Expand exactly k layers or stop when the queue empties. For each node try its two children and its parent.
5. Remove the frontier nodes, append their values to the answer, and return.

## 5. Optimal Java Solution

```java
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;

class Solution {
    public List<Integer> distanceK(TreeNode root, TreeNode target, int k) {
        List<Integer> result = new ArrayList<>();
        if (k == 0) {
            result.add(target.val);
            return result;
        }

        TreeNode[] parent = new TreeNode[501];
        ArrayDeque<TreeNode> queue = new ArrayDeque<>();
        queue.addLast(root);
        while (!queue.isEmpty()) {
            TreeNode node = queue.removeFirst();
            if (node.left != null) {
                parent[node.left.val] = node;
                queue.addLast(node.left);
            }
            if (node.right != null) {
                parent[node.right.val] = node;
                queue.addLast(node.right);
            }
        }

        boolean[] visited = new boolean[501];
        offer(target, visited, queue);
        for (int distance = 0; distance < k && !queue.isEmpty(); distance++) {
            int layerSize = queue.size();
            for (int i = 0; i < layerSize; i++) {
                TreeNode node = queue.removeFirst();
                offer(node.left, visited, queue);
                offer(node.right, visited, queue);
                offer(parent[node.val], visited, queue);
            }
        }
        while (!queue.isEmpty()) {
            result.add(queue.removeFirst().val);
        }
        return result;
    }

    private void offer(TreeNode node, boolean[] visited, ArrayDeque<TreeNode> queue) {
        if (node != null && !visited[node.val]) {
            visited[node.val] = true;
            queue.addLast(node);
        }
    }
}
```

### Code Explanation

The deque has finished the parent pass before it receives the target. `offer` filters null and previously visited nodes, and the saved layer size excludes newly discovered nodes from the current expansion.

## 6. Detailed Dry Run

### 6.1 Input

`root=[3,5,1,6,2,0,8,null,null,7,4], target=5, k=2`.

### 6.2 Initial State

Parent associations are `5→3, 1→3, 6→5, 2→5, 0→1, 8→1, 7→2, 4→2`. The BFS starts from 5.

```mermaid
flowchart LR
    A["Distance 0: 5"] --> B["Distance 1: 6, 2, 3"]
    B --> C["Distance 2: 7, 4, 1"]
```

### 6.3 Execution Trace

| Phase | Removed node | Fresh neighbors | Queue |
| --- | --- | --- | --- |
| Parent pass | 3 | 5, 1 | [5,1] |
| Parent pass | 5 | 6, 2 | [1,6,2] |
| Parent pass | 1 | 0, 8 | [6,2,0,8] |
| Parent pass | 6 | None | [2,0,8] |
| Parent pass | 2 | 7, 4 | [0,8,7,4] |
| Parent pass | 0, 8, 7, 4 in turn | None | [] |
| Distance 0 | 5 | 6, 2, 3 | [6,2,3] |
| Distance 1 | 6 | None | [2,3] |
| Distance 1 | 2 | 7, 4 | [3,7,4] |
| Distance 1 | 3 | 1 | [7,4,1] |

### 6.4 Final State and Output

The frontier at distance 2 is `[7,4,1]`. The algorithm drains it into the result.

## 7. Correctness Reasoning

The parent pass records exactly the edge toward the root for each nonroot node. BFS starts at distance zero. Given a complete distance d frontier, any fresh neighbor has distance d+1: it has a path of that length and a shorter path would have discovered it earlier. Every node at distance d+1 has a predecessor at distance d, so it is discovered during this expansion. The final frontier therefore equals the requested set.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Distance zero | `[3,1,2], target=2, k=0` | `[2]` | Target itself is the zero-distance layer. |
| Through the parent | `[3,1,2], target=1, k=2` | `[2]` | Requires crossing to the sibling. |
| Distance beyond tree | `[1], target=1, k=1` | `[]` | No layer exists. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

The start is an internal node, directions are unrestricted, and edge distances are unweighted.

### 9.2 Problem-Solving Mental Model

List every permissible move before defining visited state. A parent edge makes revisiting across the same edge possible.

### 9.3 Key Insight to Remember

Adding parent lookup turns the existing tree into a view of an undirected graph.

### 9.4 Common Mistakes and Pitfalls

Do not let new neighbors join the current layer. Use the target's reference for k zero and avoid enqueuing null.

### 9.5 Interviewer Expectations

Show that the method finds ancestor-side paths and that marking on discovery prevents duplicate results.

### 9.6 Pattern Transfer

Binary Tree Level Order Traversal (102) uses the same frontier-size invariant when the search starts at the root and moves only downward.

### 9.7 Memory Hook

Add the missing parent move, then stop at BFS layer k.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(n + U).** With n nodes and U possible distinct values, array setup costs O(U). Both passes visit each reached tree node at most once, and each expansion checks three neighbors.

### 10.2 Space Complexity

**O(n + U) auxiliary.** The deque can hold O(n) nodes. Parent and visited tables have U entries, with U fixed at 501 here. **O(r) output.** The result lists the r nodes at the requested distance.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(n + U) | With n nodes and U possible distinct values, array setup costs O(U). Both passes visit each reached tree node at most once, and each expansion checks three neighbors. |
| Auxiliary Space | O(n + U) | The deque can hold O(n) nodes. Parent and visited tables have U entries, with U fixed at 501 here. |
| Output Space | O(r) | The result lists the r nodes at the requested distance. |

## 11. Quick Revision Notes

- Pattern: BFS with a tree-parent index.
- State: the queue between expansions holds one exact distance.
- Distinct bounded values allow 501-entry tables.
- Bounds: O(n + U) time and auxiliary space.
- Hook: add parents and read layer k.
- Time O(n + U). Auxiliary space O(n + U).
- Add the missing parent move, then stop at BFS layer k.

## 12. References

- [LeetCode 863 — All Nodes Distance K in Binary Tree](https://leetcode.com/problems/all-nodes-distance-k-in-binary-tree/description/)
