# LeetCode 310 — Minimum Height Trees

## 1. Problem Statement

Given an undirected tree with n labeled vertices, choose every root that minimizes the tree's height, measured in edges from the root to its farthest leaf. Return all such labels in any order. The edges remain unchanged.

### Problem Information

| Attribute | Details |
| --- | --- |
| LeetCode Number | 310 |
| Difficulty | Medium |
| Primary Pattern | Topological Sorting |
| Supporting Patterns | Tree centers, layer peeling |
| Data Structures | Undirected adjacency and leaf queue |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/minimum-height-trees/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| n = 4, edges = [[1,0],[1,2],[1,3]] | [1] | The center of the star has height one. |
| n = 6, edges = [[3,0],[3,1],[3,2],[3,4],[5,4]] | [3,4] | The last two vertices after peeling outer leaves are both centers. |

### Constraints

- 1 ≤ n ≤ 20,000 and edges.length = n−1. Endpoints are distinct labels in [0,n−1].
- The graph is a tree, without repeated edges.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

A leaf is farther from the opposite end of the tree than its neighbor, so it cannot be a best root when more than two vertices remain. Removing all leaves decreases the heights of all surviving roots by one, preserving the best roots among them.

### 2.2 Pattern Recognition

The objective is minimum maximum distance in a tree. Equal removal of outer layers from all directions exposes the center without evaluating every root.

### 2.3 Optimal Strategy

Initialize degrees and queue all leaves. While more than two vertices remain, remove exactly the currently queued layer, reducing each live neighbor's degree. Newly created leaves form the next layer. Return the one or two final queued labels.

### 2.4 Why This Approach?

All edges are traversed a constant number of times. Layering keeps nodes of the same distance from the outer structure equivalent during a round.

## 3. Interview Explanation

I would peel leaves to find the center of the tree. For more than two nodes, a leaf cannot be an optimal root because its neighbor is one step closer to every other vertex. If I remove all current leaves at once, every surviving root's farthest distance decreases by one. That preserves which surviving roots minimize height. I build adjacency lists and degrees, then start a queue with every degree-one vertex. I process a whole queue layer before considering leaves created by that layer. Once only one or two vertices remain, all of them are centers. Each node enters the queue at most once, and every edge contributes constant work. The single-node tree is a direct special case.

## 4. Step-by-Step Algorithm

1. Return [0] for a one-node tree.
2. Build adjacency lists and initialize each vertex's degree.
3. Enqueue every degree-one vertex.
4. While more than two nodes remain, snapshot and remove the whole leaf layer. Decrement degrees of live neighbors and queue a neighbor when it reaches degree one.
5. Return the labels left in the queue in any order.

## 5. Optimal Java Solution

```java
import java.util.ArrayList;
import java.util.List;

class Solution {
    public List<Integer> findMinHeightTrees(int n, int[][] edges) {
        if (n == 1) {
            return List.of(0);
        }
        int[] degree = new int[n];
        for (int[] edge : edges) {
            degree[edge[0]]++;
            degree[edge[1]]++;
        }
        int[][] adjacent = new int[n][];
        int[] offset = new int[n];
        int[] queue = new int[n];
        int head = 0;
        int tail = 0;
        for (int node = 0; node < n; node++) {
            adjacent[node] = new int[degree[node]];
            if (degree[node] == 1) {
                queue[tail++] = node;
            }
        }
        for (int[] edge : edges) {
            int a = edge[0], b = edge[1];
            adjacent[a][offset[a]++] = b;
            adjacent[b][offset[b]++] = a;
        }

        int remaining = n;
        while (remaining > 2) {
            int layerEnd = tail;
            remaining -= layerEnd - head;
            while (head < layerEnd) {
                int leaf = queue[head++];
                degree[leaf] = 0;
                for (int neighbor : adjacent[leaf]) {
                    if (degree[neighbor] > 0 && --degree[neighbor] == 1) {
                        queue[tail++] = neighbor;
                    }
                }
            }
        }
        List<Integer> result = new ArrayList<>(remaining);
        while (head < tail) {
            result.add(queue[head++]);
        }
        return result;
    }
}
```

### Code Explanation

Setting removed degrees to zero prevents processing dead neighbors. A center may reach degree zero during the final layer after being queued, which is valid because the loop stops when only centers remain.

## 6. Detailed Dry Run

### 6.1 Input

n = 6, edges = [[3,0],[3,1],[3,2],[3,4],[5,4]].

### 6.2 Initial State

Degrees are [1,1,1,4,2,1] and the initial queue is [0,1,2,5].

```mermaid
flowchart LR
    A["Leaves: 0, 1, 2, 5"] --> B["Remove outer layer"]
    B --> C["Remaining 3"] --- D["Remaining 4"]
```

### 6.3 Execution Trace

| Layer member removed | Degree change | Queue additions | Remaining after full layer |
| --- | --- | --- | --- |
| 0 | Degree 3 becomes 3 | None | — |
| 1 | Degree 3 becomes 2 | None | — |
| 2 | Degree 3 becomes 1 | 3 | — |
| 5 | Degree 4 becomes 1 | 4 | 2 |

### 6.4 Final State and Output

Return [3,4]. No further layers are removed.

## 7. Correctness Reasoning

In a tree of more than two vertices, any leaf's neighbor has strictly smaller eccentricity, since all other paths from the leaf pass through the neighbor and at least one vertex is at distance two or more. Thus removing current leaves preserves all optimum roots. For any surviving root, the surviving tree remains connected, and a path to an original farthest leaf loses its last edge. Conversely a farthest vertex in the remaining tree can be extended to an original removed leaf because it was not previously a leaf. If only the root survives, it also has an original leaf neighbor. The eccentricity therefore drops by exactly one for each surviving root, preserving their ordering. Repeating leaves one vertex or two adjacent vertices, all of which have equal minimum height.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Single vertex | n=1, edges=[] | [0] | No leaves of degree one. |
| Single edge | n=2, edges=[[0,1]] | [0,1] | Two equivalent roots. |
| Star | n=4, edges=[[1,0],[1,2],[1,3]] | [1] | Peeling removes all leaves at once. |
| Two centers | n=6, edges=[[3,0],[3,1],[3,2],[3,4],[5,4]] | [3,4] | Stop before removing the final pair. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Look for a minimax distance problem on a tree with no weights.

### 9.2 Problem-Solving Mental Model

Use symmetric layer removal and show that it preserves ranking among retained roots.

### 9.3 Key Insight to Remember

All nonleaf roots lose exactly one unit of height when the current outer layer is removed.

### 9.4 Common Mistakes and Pitfalls

Use complete layers, special-case one vertex, and stop at two to keep both centers if present.

### 9.5 Interviewer Expectations

Explain why leaves cannot be optimal and why peeling preserves optimality.

### 9.6 Pattern Transfer

Tree peeling also identifies layer depth and central vertices for other unweighted tree tasks.

### 9.7 Memory Hook

Trim every outer leaf layer until the center remains.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**Θ(n).** Build n−1 edges and remove leaves in layers. Each vertex and adjacency entry is processed at most once.

### 10.2 Space Complexity

**O(n) auxiliary.** Adjacency, degree counts, and queue are all linear in the size of a tree. **O(1) output.** Return one or two remaining center labels.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
| --- | --- | --- |
| Time Complexity | Θ(n) | Build n−1 edges and remove leaves in layers. Each vertex and adjacency entry is processed at most once. |
| Auxiliary Space | O(n) | Adjacency, degree counts, and queue are all linear in the size of a tree. |
| Output Space | O(1) | Return one or two remaining center labels. |

## 11. Quick Revision Notes

- Pattern: simultaneous leaf removal.
- Stop with one or two remaining vertices.
- Height changes uniformly among all survivors.
- Θ(n) time, O(n) auxiliary space.
- Trim every outer leaf layer until the center remains.

## 12. References

- [LeetCode 310 — Minimum Height Trees](https://leetcode.com/problems/minimum-height-trees/description/)
