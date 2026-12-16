# LeetCode 1466 — Reorder Routes to Make All Paths Lead to the City Zero

## 1. Problem Statement

An undirected tree on n cities has one travel direction assigned to each road. Reverse the fewest roads so every city can follow a directed path to city 0. Each input pair [a,b] is initially directed a→b. The selected implementation preserves the input.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 1466 |
| Difficulty | Medium |
| Primary Pattern | Breadth-First Search |
| Supporting Patterns | Rooted tree, edge orientation |
| Data Structures | Primitive adjacency arrays and visited queue |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/reorder-routes-to-make-all-paths-lead-to-the-city-zero/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `n=6, connections=[[0,1],[1,3],[2,3],[4,0],[4,5]]` | `3` | Reverse 0→1, 1→3, and 4→5. |
| `n=3, connections=[[1,0],[2,0]]` | `0` | Both roads already point toward city 0. |

### Constraints

- `2 ≤ n ≤ 50,000` and exactly n−1 connections. Each pair contains distinct valid city IDs.
- The underlying undirected road network is a tree.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

Each city has exactly one path to city 0. Rooting the tree at zero makes the required direction of each edge uniquely child-to-parent.

### 2.2 Pattern Recognition

Reorientation in a tree differs from general graph optimization because there are no alternative routes. A traversal from the destination identifies the parent side of every edge.

### 2.3 Optimal Strategy

Build undirected adjacency with two entries per road. Mark the original forward direction by its even adjacency index. Walk the tree from zero, counting every first-discovery traversal that follows a forward entry away from the root.

### 2.4 Why This Approach?

Every counted edge must be reversed, and reversing just those edges orients all paths toward zero. Primitive buffers keep traversal predictable on long chains.

## 3. Interview Explanation

I would ignore the road directions to root the tree at city zero. Every other city has a unique path to the root, so for each road the required direction is from the child back to its parent. I build adjacency in both directions but remember which entry follows the original road. When I traverse outward from the root and first discover a child, an original forward entry means the road currently points from parent to child, so I count a reversal. If the traversal uses the reverse entry, that road already points toward the root. Each edge is examined a constant number of times. The set of wrong-way roads is both necessary and sufficient, and the traversal costs linear time and space.

## 4. Step-by-Step Algorithm

1. Insert each input road twice into undirected adjacency: original direction at an even index and its reverse at the following odd index.
2. Enqueue city zero and mark it seen.
3. Process each queued city. For every unseen adjacent city, count a reversal if the entry index is even, mark the city, and enqueue it.
4. Return the count after traversal.

## 5. Optimal Java Solution

```java
import java.util.Arrays;

class Solution {
    public int minReorder(int n, int[][] connections) {
        int[] head = new int[n];
        Arrays.fill(head, -1);
        int[] to = new int[2 * connections.length];
        int[] next = new int[to.length];
        int edgeCount = 0;
        for (int[] connection : connections) {
            int a = connection[0];
            int b = connection[1];
            to[edgeCount] = b;
            next[edgeCount] = head[a];
            head[a] = edgeCount++;
            to[edgeCount] = a;
            next[edgeCount] = head[b];
            head[b] = edgeCount++;
        }

        boolean[] seen = new boolean[n];
        int[] queue = new int[n];
        seen[0] = true;
        int read = 0;
        int write = 1;
        int reversals = 0;
        while (read < write) {
            int city = queue[read++];
            for (int edge = head[city]; edge != -1; edge = next[edge]) {
                int child = to[edge];
                if (!seen[child]) {
                    if ((edge & 1) == 0) {
                        reversals++;
                    }
                    seen[child] = true;
                    queue[write++] = child;
                }
            }
        }
        return reversals;
    }
}
```

### Code Explanation

The parity marker is preserved by paired adjacency insertion, independent of the order of per-city lists. The visited flag identifies each child's unique discovery edge.

## 6. Detailed Dry Run

### 6.1 Input

`n=6, connections=[[0,1],[1,3],[2,3],[4,0],[4,5]]`.

### 6.2 Initial State

City 0 is queued. As edges are prepended, traversal first sees its neighbor 4 and then neighbor 1.

```mermaid
flowchart TD
    A["0"] -->|"Original outward: reverse"| B["1"]
    A -->|"Original 4→0: keep"| C["4"]
    B -->|"Original outward: reverse"| D["3"]
    D -->|"Original 2→3: keep"| E["2"]
    C -->|"Original outward: reverse"| F["5"]
```

### 6.3 Execution Trace

| Parent | Child | Original direction | Reversal count |
| --- | --- | --- | --- |
| 0 | 4 | 4→0 | 0 |
| 0 | 1 | 0→1 | 1 |
| 4 | 5 | 4→5 | 2 |
| 1 | 3 | 1→3 | 3 |
| 3 | 2 | 2→3 | 3 |

### 6.4 Final State and Output

Return 3.

## 7. Correctness Reasoning

Rooting the undirected tree at zero marks one parent per nonroot city. Its path to zero must cross the parent edge from child to parent, since removing that edge disconnects the child's subtree. Thus any road oriented parent-to-child must be reversed. Reversing exactly the roads counted by traversal makes all parent edges point toward zero, and following them gives a valid route from every city. No smaller set suffices.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| One road wrong | `n=2, [[0,1]]` | `1` | Must flip outward edge. |
| All correct | `n=3, [[1,0],[2,0]]` | `0` | Neither edge counted. |
| Outward chain | `n=4, [[0,1],[1,2],[2,3]]` | `3` | All edges required. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

The tree guarantee forces every road's final orientation.

### 9.2 Problem-Solving Mental Model

Root at the destination and classify each edge by parent and child.

### 9.3 Key Insight to Remember

Traversing along the original arrow away from zero reveals a road that must flip.

### 9.4 Common Mistakes and Pitfalls

Build adjacency in both directions and count an edge only when discovering its child.

### 9.5 Interviewer Expectations

Prove both necessity and sufficiency from unique paths.

### 9.6 Pattern Transfer

Minimum Height Trees (310) also reasons about rooting the same kind of undirected tree.

### 9.7 Memory Hook

Walk away from zero and count arrows pointing the same way.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(n).** The undirected tree has n−1 connections. Build and inspect two directed adjacency entries per edge.

### 10.2 Space Complexity

**O(n) auxiliary.** Adjacency storage, the traversal queue, and visited flags are linear. **O(1) output.** Return one reversal count.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(n) | The undirected tree has n−1 connections. Build and inspect two directed adjacency entries per edge. |
| Auxiliary Space | O(n) | Adjacency storage, the traversal queue, and visited flags are linear. |
| Output Space | O(1) | Return one reversal count. |

## 11. Quick Revision Notes

- Pattern is rooted-tree BFS with original-direction flags.
- Every final road must point child to parent.
- Time O(n). Auxiliary space O(n).
- Walk away from zero and count arrows pointing the same way.

## 12. References

- [LeetCode 1466 — Reorder Routes to Make All Paths Lead to the City Zero](https://leetcode.com/problems/reorder-routes-to-make-all-paths-lead-to-the-city-zero/description/)
