# LeetCode 662 — Maximum Width of Binary Tree

## 1. Problem Statement

Return the maximum width of any level of a binary tree. Width counts every complete-tree position between the leftmost and rightmost existing nodes of that level, including missing positions between them. Missing positions outside the two endpoints do not count. Preserve the tree.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 662 |
| Difficulty | Medium |
| Primary Pattern | Breadth-First Search |
| Supporting Patterns | Indexed complete-tree positions |
| Data Structures | Deque of positioned nodes |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/maximum-width-of-binary-tree/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `[1,3,2,5,3,null,9]` | `4` | One gap lies between level-three endpoints. |
| `[1,2,null,3]` | `1` | Every level contains a single real node. |

### Constraints

- There are 1 through 3000 nodes, each with value from −100 through 100. Width is guaranteed to fit a signed 32-bit integer.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

A complete-tree index identifies a node's position even if earlier slots are missing. The difference between the last and first indices of a level gives its width minus one.

### 2.2 Pattern Recognition

Counting gaps without creating placeholder nodes suggests positional numbering. BFS processes all possible width candidates one level at a time.

### 2.3 Optimal Strategy

Queue each node with an index. Within a level subtract the first index from each position before assigning children indices `2x` and `2x+1`. Use a long to hold transient child positions and update the maximum at the level's last node.

### 2.4 Why This Approach?

Uniform shifts preserve within-level differences but prevent positions from growing exponentially on skewed paths. Queue storage depends on actual nodes and never on gap count.

## 3. Interview Explanation

I would traverse levels with a queue and attach a complete-tree position to each real node. If a node has position x, its left and right slots can be assigned two x and two x plus one. Missing slots are represented by gaps in the positions rather than queued nodes. At each level I subtract the first position from every node's index. The shift does not affect the width, and it keeps child positions bounded instead of growing through many sparse levels. The last normalized position plus one gives that level's width. I use long because child positions can temporarily exceed int before the next normalization. Every real node enters the queue once, so runtime is linear and queue space is proportional to the maximum actual level size.

## 4. Step-by-Step Algorithm

1. Queue the root at position zero and initialize the maximum.
2. At each level, snapshot its node count and base position.
3. For each node of that level, subtract the base from its position and enqueue existing children from that normalized position.
4. Update the maximum with the last normalized position plus one. Return the maximum as int.

## 5. Optimal Java Solution

```java
import java.util.ArrayDeque;

class Solution {
    private record Positioned(TreeNode node, long index) {}

    public int widthOfBinaryTree(TreeNode root) {
        ArrayDeque<Positioned> queue = new ArrayDeque<>();
        queue.addLast(new Positioned(root, 0));
        long widest = 0;
        while (!queue.isEmpty()) {
            int size = queue.size();
            long first = queue.getFirst().index();
            long position = 0;
            for (int i = 0; i < size; i++) {
                Positioned current = queue.removeFirst();
                position = current.index() - first;
                TreeNode node = current.node();
                if (node.left != null) {
                    queue.addLast(new Positioned(node.left, 2 * position));
                }
                if (node.right != null) {
                    queue.addLast(new Positioned(node.right, 2 * position + 1));
                }
            }
            widest = Math.max(widest, position + 1);
        }
        return (int) widest;
    }
}
```

### Code Explanation

The queue maintains left-to-right order. If the normalized span of a level is at most Integer.MAX_VALUE−1, both derived child positions are below 2³² and fit easily in long.

## 6. Detailed Dry Run

### 6.1 Input

`root=[1,3,2,5,3,null,9]`.

### 6.2 Initial State

The queue contains (1,0).

```mermaid
flowchart TD
    A["1: position 0"] --> B["3: position 0"]
    A --> C["2: position 1"]
    B --> D["5: position 0"]
    B --> E["3: position 1"]
    C -.-> F["Gap: position 2"]
    C --> G["9: position 3"]
```

### 6.3 Execution Trace

| Level | Nodes and stored positions | Normalized positions | Width |
| --- | --- | --- | --- |
| 1 | 1:0 | [0] | 1 |
| 2 | 3:0, 2:1 | [0,1] | 2 |
| 3 | 5:0, 3:1, 9:3 | [0,1,3] | 4 |

### 6.4 Final State and Output

Return 4. The missing slot at position 2 contributes to the last width.

## 7. Correctness Reasoning

Unshifted child positions encode the paths from the root. Subtracting the same base from every node of one layer shifts every child position by the same doubled base at the next layer. Thus all computed indices differ from complete-tree positions only by a common per-level shift. BFS visits positions in order, so the last-minus-first plus one counts all positions between the endpoints.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Singleton | `[0]` | `1` | Smallest width. |
| One-sided chain | `[1,null,2,null,3]` | `1` | Normalization prevents growth. |
| Interior gap | Dry-run tree | `4` | Missing slots contribute. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Level width including missing slots requires positional differences, not only a count of nodes.

### 9.2 Problem-Solving Mental Model

Represent gaps numerically and reset the origin on each layer.

### 9.3 Key Insight to Remember

Subtracting a level-wide offset keeps every horizontal distance exact.

### 9.4 Common Mistakes and Pitfalls

Use long for child positions and save the level count before enqueueing children.

### 9.5 Interviewer Expectations

Distinguish geometric width from actual queue size and explain arithmetic safety.

### 9.6 Pattern Transfer

Binary Tree Level Order Traversal (102) uses the same level boundary with no positional metadata.

### 9.7 Memory Hook

Number the gaps, then reset the level's origin.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(n).** Enqueue and dequeue each of n non-null nodes once.

### 10.2 Space Complexity

**O(w) auxiliary.** At most O(w) real nodes from neighboring levels occupy the queue, where w is the maximum real-node level size. **O(1) output.** Return one maximum width.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(n) | Enqueue and dequeue each of n non-null nodes once. |
| Auxiliary Space | O(w) | At most O(w) real nodes from neighboring levels occupy the queue, where w is the maximum real-node level size. |
| Output Space | O(1) | Return one maximum width. |

## 11. Quick Revision Notes

- Pattern is indexed BFS.
- A width is last normalized position plus one.
- All missing positions stay implicit.
- Time O(n). Auxiliary space O(w).
- Number the gaps, then reset the level's origin.

## 12. References

- [LeetCode 662 — Maximum Width of Binary Tree](https://leetcode.com/problems/maximum-width-of-binary-tree/description/)
