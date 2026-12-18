# LeetCode 1443 — Minimum Time to Collect All Apples in a Tree

## 1. Problem Statement

An undirected tree is rooted at vertex zero. Some vertices contain apples, indicated by hasApple. Starting at zero, travel along edges to collect every apple and return to zero. Each edge traversal costs one second. Return the minimum total time. Inputs are left unchanged.

### Problem Information

| Attribute | Details |
| --- | --- |
| LeetCode Number | 1443 |
| Difficulty | Medium |
| Primary Pattern | Tree Dynamic Programming |
| Supporting Patterns | Reverse traversal order, required edge union |
| Data Structures | Primitive adjacency and parent arrays |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/minimum-time-to-collect-all-apples-in-a-tree/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| n=7, edges=[[0,1],[0,2],[1,4],[1,5],[2,3],[2,6]], hasApple=[false,false,true,false,false,true,false] | 6 | Use edges 0–1, 1–5, and 0–2 twice. |
| n=1, edges=[], hasApple=[true] | 0 | The apple is at the starting vertex. |

### Constraints

- 1 ≤ n ≤ 100,000 and the n−1 edges form an undirected tree.
- Each edge has two endpoints with 0 ≤ a < b ≤ n−1. hasApple has n entries.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

Each apple lies on a unique root-to-node path. Every edge of the union of those paths must be traversed into and back out of its child subtree. Everything outside that union can be skipped.

### 2.2 Pattern Recognition

A required round trip on a tree asks which branches contain any required destination. A bottom-up boolean suffices to identify exactly those edges.

### 2.3 Optimal Strategy

Build adjacency and traverse from zero to record each parent and a parent-before-child order. Copy the apple flags. Scan nodes in reverse order, and for each nonroot node whose subtree needs visiting, add two and mark its parent as needed.

### 2.4 Why This Approach?

Each necessary edge is counted once irrespective of how many apples it serves. The explicit traversal permits a long chain without Java recursion.

## 3. Interview Explanation

I would focus on which edges have to be used. In a tree there is only one path from the root to an apple, so the union of those paths is mandatory. Since I need to return to the root, every required edge must be crossed once going into its child subtree and once coming back out. I build the adjacency lists, record each node's parent, and save an order in which parents appear before children. Then I scan that order backward. If a node has an apple or a child already marked its subtree as needed, I count two for the edge to its parent and mark that parent as needed. I skip the root's nonexistent parent edge. The whole process is linear.

## 4. Step-by-Step Algorithm

1. Build exact-size adjacency lists and initialize the copied apple flags.
2. Traverse from vertex zero, recording each child's parent and a parent-before-child index order.
3. Scan that order backward, excluding the root.
4. Whenever a node is needed, add two to the answer and mark its parent as needed.
5. Return the total count.

## 5. Optimal Java Solution

```java
import java.util.List;

class Solution {
    public int minTime(int n, int[][] edges, List<Boolean> hasApple) {
        int[] offsets = new int[n];
        for (int[] edge : edges) {
            offsets[edge[0]]++;
            offsets[edge[1]]++;
        }
        int[][] adjacent = new int[n][];
        for (int node = 0; node < n; node++) {
            adjacent[node] = new int[offsets[node]];
            offsets[node] = 0;
        }
        for (int[] edge : edges) {
            int a = edge[0], b = edge[1];
            adjacent[a][offsets[a]++] = b;
            adjacent[b][offsets[b]++] = a;
        }

        boolean[] needed = new boolean[n];
        int index = 0;
        for (boolean apple : hasApple) {
            needed[index++] = apple;
        }
        int[] parent = new int[n];
        int[] order = new int[n];
        parent[0] = -1;
        int length = 1;
        for (int i = 0; i < length; i++) {
            int node = order[i];
            for (int child : adjacent[node]) {
                if (child != parent[node]) {
                    parent[child] = node;
                    order[length++] = child;
                }
            }
        }

        int time = 0;
        for (int i = n - 1; i > 0; i--) {
            int node = order[i];
            if (needed[node]) {
                needed[parent[node]] = true;
                time += 2;
            }
        }
        return time;
    }
}
```

### Code Explanation

The tree guarantee lets the traversal skip only the parent without a separate visited array. Reverse order ensures all descendant flags have already been propagated when a node is finalized.

## 6. Detailed Dry Run

### 6.1 Input

n=7, edges=[[0,1],[0,2],[1,4],[1,5],[2,3],[2,6]], hasApple=[false,false,true,false,false,true,false].

### 6.2 Initial State

Parent-before-child order is [0,1,2,4,5,3,6]. Needed is initially true at vertices 2 and 5.

```mermaid
flowchart TD
    A["0"] --- B["1: needed"]
    A --- C["2: apple"]
    B --- D["4: skip"]
    B --- E["5: apple"]
    C --- F["3: skip"]
    C --- G["6: skip"]
```

### 6.3 Execution Trace

| Node processed | Needed? | Parent update | Total |
| --- | --- | --- | --- |
| 6 | No | None | 0 |
| 3 | No | None | 0 |
| 5 | Yes | Mark 1 | 2 |
| 4 | No | None | 2 |
| 2 | Yes | Mark 0 | 4 |
| 1 | Yes | Mark 0 | 6 |

### 6.4 Final State and Output

Return 6. The needed edges can be traversed using the route 0→1→5→1→0→2→0.

## 7. Correctness Reasoning

Inductively in the reverse traversal, needed[v] is true exactly when v or a descendant has an apple. An edge to a child separates that child's subtree from the root. If that subtree contains an apple, a valid round trip must cross the edge at least twice. Otherwise the edge is not needed. The algorithm charges precisely two for each edge of the required-root-path union. A DFS of that union traverses each required edge down and up once, matching the lower bound. The result is minimal.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Root apple | n=1, [], [true] | 0 | No edge needed. |
| No apples | n=3, [[0,1],[1,2]], [false,false,false] | 0 | Every branch skipped. |
| Last node only | n=3, [[0,1],[1,2]], [false,false,true] | 4 | Two mandatory edges twice. |
| Shared path | n=4, [[0,1],[1,2],[1,3]], [false,false,true,true] | 6 | Shared root edge charged once each way. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Look for an undirected tree, a fixed starting root, and a required return.

### 9.2 Problem-Solving Mental Model

Mark which edges separate at least one destination from the start, then establish the minimum crossings per necessary edge.

### 9.3 Key Insight to Remember

The answer is twice the number of edges in the union of root-to-apple paths.

### 9.4 Common Mistakes and Pitfalls

Do not count an edge separately for each apple, and do not add a parent edge for the root.

### 9.5 Interviewer Expectations

Explain the tree cut lower bound and the route that achieves it.

### 9.6 Pattern Transfer

Required-branch propagation also handles tree walks collecting marked vertices when each required edge has a fixed weight.

### 9.7 Memory Hook

A branch with any apple costs its parent edge twice.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**Θ(n).** Build the n−1 tree edges, traverse them from the root, and process each node once in reverse order.

### 10.2 Space Complexity

**O(n) auxiliary.** Store adjacency, parent, visit order, and one boolean per node. **O(1) output.** Return the minimum number of traversed edges, each costing one second.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
| --- | --- | --- |
| Time Complexity | Θ(n) | Build the n−1 tree edges, traverse them from the root, and process each node once in reverse order. |
| Auxiliary Space | O(n) | Store adjacency, parent, visit order, and one boolean per node. |
| Output Space | O(1) | Return the minimum number of traversed edges, each costing one second. |

## 11. Quick Revision Notes

- Pattern: bottom-up subtree need propagation.
- Process children before parents.
- Count each necessary edge exactly twice.
- Θ(n) time, O(n) auxiliary space.
- A branch with any apple costs its parent edge twice.

## 12. References

- [LeetCode 1443 — Minimum Time to Collect All Apples in a Tree](https://leetcode.com/problems/minimum-time-to-collect-all-apples-in-a-tree/description/)
