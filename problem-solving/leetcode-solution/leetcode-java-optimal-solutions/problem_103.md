# LeetCode 103 — Binary Tree Zigzag Level Order Traversal

## 1. Problem Statement

Return the values of a binary tree grouped by depth. The root level is written left-to-right, the next right-to-left, and the directions continue alternating. The tree remains unchanged. Return an empty list for an empty tree.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 103 |
| Difficulty | Medium |
| Primary Pattern | Breadth-First Search |
| Supporting Patterns | Level order and alternating output indices |
| Data Structures | ArrayDeque and fixed-size level lists |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/binary-tree-zigzag-level-order-traversal/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `[3,9,20,null,null,15,7]` | `[[3],[20,9],[15,7]]` | Alternate order by depth. |
| `[]` | `[]` | No levels. |

### Constraints

- The tree has 0 through 2000 nodes and every value is from −100 through 100.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

Ordinary BFS already visits each level in geometric left-to-right order. Zigzag affects where items are written within the result, not which order children should enter the queue.

### 2.2 Pattern Recognition

Grouping by depth requires BFS boundaries. Reversal on odd levels can be applied directly by assigning mirrored output positions.

### 2.3 Optimal Strategy

For each queue snapshot, allocate a level list of exactly its width. Process nodes normally. Write at index i on even levels and width−1−i on odd levels.

### 2.4 Why This Approach?

The algorithm avoids reversing completed levels or shifting array elements with front insertions. Queue ordering stays simple across missing children.

## 3. Interview Explanation

I would use ordinary breadth-first traversal to collect one level at a time. At the beginning of a level the queue size tells me exactly how many nodes belong to it. I keep the queue in natural left-to-right order by always adding the left child before the right child. The zigzag direction only changes the index where I write each value. On a left-to-right level I write at the loop index, and on a right-to-left level I write at width minus one minus that index. Once the level is filled I toggle the direction. This avoids changing how the next level is discovered. Every node is queued and written once, giving O(n) time and queue space proportional to the maximum width.

## 4. Step-by-Step Algorithm

1. Return an empty result if the root is null. Otherwise enqueue root and start left-to-right.
2. For each level, save its width and allocate that many output positions.
3. Remove exactly that many nodes, writing left-to-right or right-to-left and enqueueing each present left then right child.
4. Append the finished list and flip the direction.

## 5. Optimal Java Solution

```java
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

class Solution {
    public List<List<Integer>> zigzagLevelOrder(TreeNode root) {
        List<List<Integer>> result = new ArrayList<>();
        if (root == null) {
            return result;
        }
        ArrayDeque<TreeNode> queue = new ArrayDeque<>();
        queue.addLast(root);
        boolean forward = true;
        while (!queue.isEmpty()) {
            int width = queue.size();
            Integer[] level = new Integer[width];
            for (int i = 0; i < width; i++) {
                TreeNode node = queue.removeFirst();
                level[forward ? i : width - 1 - i] = node.val;
                if (node.left != null) {
                    queue.addLast(node.left);
                }
                if (node.right != null) {
                    queue.addLast(node.right);
                }
            }
            result.add(Arrays.asList(level));
            forward = !forward;
        }
        return result;
    }
}
```

### Code Explanation

Wrapping the newly allocated `Integer[]` with Arrays.asList yields a fixed-size list with constant-time indexed replacement. Each array slot is filled before appending.

## 6. Detailed Dry Run

### 6.1 Input

`root=[3,9,20,null,null,15,7]`.

### 6.2 Initial State

Queue [3], first direction left-to-right.

```mermaid
flowchart TD
    A["Depth 0: write 3"] --> B["Depth 1: queue 9 then 20"]
    B --> C["Write depth 1: 20,9"]
    C --> D["Write depth 2: 15,7"]
```

### 6.3 Execution Trace

| Depth | Raw dequeue order | Output positions in order | Level |
| --- | --- | --- | --- |
| 0 | [3] | [0] | [3] |
| 1 | [9,20] | [1,0] | [20,9] |
| 2 | [15,7] | [0,1] | [15,7] |

### 6.4 Final State and Output

Return `[[3],[20,9],[15,7]]`.

## 7. Correctness Reasoning

Before each level, BFS has queued exactly that level's nodes in left-to-right order. Appending each left child before right maintains that order for the next level after processing the fixed count. Writing order i or width−1−i gives exactly the requested direction and toggling it establishes the pattern by induction.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Empty | `[]` | `[]` | No queue seed. |
| Singleton | `[0]` | `[[0]]` | First level. |
| Unbalanced example | Dry-run tree | `[[3],[20,9],[15,7]]` | Missing children require no queue placeholders. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Alternating presentation does not require alternating BFS expansion order.

### 9.2 Problem-Solving Mental Model

Separate the traversal order needed for child discovery from the result write order.

### 9.3 Key Insight to Remember

Mirror only the output index, never the queue.

### 9.4 Common Mistakes and Pitfalls

Snapshot the current level size before enqueueing children and toggle once per level.

### 9.5 Interviewer Expectations

Account for width-based queue storage and show how reverse placement stays linear.

### 9.6 Pattern Transfer

Binary Tree Level Order Traversal (102) uses identical BFS ordering with no mirrored write.

### 9.7 Memory Hook

Queue left-to-right, write each level in its requested direction.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(n).** Queue each of n nodes once and make one indexed output write per node.

### 10.2 Space Complexity

**O(w) auxiliary.** The deque holds O(w) nodes for maximum actual level width w. **O(n) output.** Return one value per node and one list per nonempty level.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(n) | Queue each of n nodes once and make one indexed output write per node. |
| Auxiliary Space | O(w) | The deque holds O(w) nodes for maximum actual level width w. |
| Output Space | O(n) | Return one value per node and one list per nonempty level. |

## 11. Quick Revision Notes

- Pattern is level-order BFS with parity-indexed output.
- Actual nodes only enter the queue.
- Time O(n). Auxiliary space O(w).
- Queue left-to-right, write each level in its requested direction.

## 12. References

- [LeetCode 103 — Binary Tree Zigzag Level Order Traversal](https://leetcode.com/problems/binary-tree-zigzag-level-order-traversal/description/)
