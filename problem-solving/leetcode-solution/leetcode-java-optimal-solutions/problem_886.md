# LeetCode 886 — Possible Bipartition

## 1. Problem Statement

Assign people labeled 1 through n to two groups of arbitrary sizes. Each dislike pair forbids placing its two members together, regardless of which person expressed the dislike. Return whether all people can be assigned while satisfying every pair. The input remains unchanged.

### Problem Information

| Attribute | Details |
| --- | --- |
| LeetCode Number | 886 |
| Difficulty | Medium |
| Primary Pattern | Breadth-First Search |
| Supporting Patterns | Bipartite graph coloring, connected components |
| Data Structures | Primitive adjacency, colors, and queue |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/possible-bipartition/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| n=4, dislikes=[[1,2],[1,3],[2,4]] | true | Groups {1,4} and {2,3} separate every listed pair. |
| n=3, dislikes=[[1,2],[1,3],[2,3]] | false | Three pairwise conflicts need three groups. |

### Constraints

- 1 ≤ n ≤ 2000 and 0 ≤ dislikes.length ≤ 10,000.
- Each unique pair contains two labels with 1 ≤ a < b ≤ n. The conflict graph can be disconnected.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

A dislike pair is an undirected inequality constraint. Once one person is assigned a group, each neighbor must take the opposite group. Propagating assignments exposes any contradiction.

### 2.2 Pattern Recognition

Exactly two groups and an opposite-group constraint on edges form a bipartite coloring test. Disconnected components can choose their initial colors independently.

### 2.3 Optimal Strategy

Build undirected adjacency and use colors +1 and −1, reserving zero for unassigned people. Start BFS at each uncolored person. Give uncolored neighbors the opposite sign, and return false if an existing neighbor has the same color.

### 2.4 Why This Approach?

Coloring on discovery avoids duplicate queue entries. Traversing every component handles isolated people and contradictions outside the first component.

## 3. Interview Explanation

I would model people as vertices and every dislike as an undirected edge. The direction of the dislike does not matter for whether two people can share a group. I use two colors to represent the groups. Starting in one component, I give its first vertex either color and use breadth-first search to propagate the opposite color along every edge. Whenever I reach an already colored neighbor, I check that its color is different. A conflict makes the component impossible because the colors forced along the search paths can only be flipped together. I restart the search at each uncolored vertex so disconnected components are included. If every edge passes, the colors themselves form the requested split. Time is linear in people and conflicts.

## 4. Step-by-Step Algorithm

1. Count degrees and fill both directions of each conflict in exact-size adjacency arrays.
2. For each uncolored person, mark them with color +1 and start a fresh queue.
3. When processing a node, assign each uncolored neighbor the opposite color and enqueue it.
4. For a previously assigned neighbor, return false if it has the same color.
5. Return true after visiting every component.

## 5. Optimal Java Solution

```java
class Solution {
    public boolean possibleBipartition(int n, int[][] dislikes) {
        int[] cursor = new int[n + 1];
        for (int[] pair : dislikes) {
            cursor[pair[0]]++;
            cursor[pair[1]]++;
        }
        int[][] adjacent = new int[n + 1][];
        for (int person = 1; person <= n; person++) {
            adjacent[person] = new int[cursor[person]];
            cursor[person] = 0;
        }
        for (int[] pair : dislikes) {
            int a = pair[0];
            int b = pair[1];
            adjacent[a][cursor[a]++] = b;
            adjacent[b][cursor[b]++] = a;
        }

        int[] color = new int[n + 1];
        int[] queue = new int[n];
        for (int start = 1; start <= n; start++) {
            if (color[start] != 0) {
                continue;
            }
            int head = 0;
            int tail = 0;
            color[start] = 1;
            queue[tail++] = start;
            while (head < tail) {
                int person = queue[head++];
                for (int other : adjacent[person]) {
                    if (color[other] == 0) {
                        color[other] = -color[person];
                        queue[tail++] = other;
                    } else if (color[other] == color[person]) {
                        return false;
                    }
                }
            }
        }
        return true;
    }
}
```

### Code Explanation

The color array serves as both the visited state and group assignment. The queue can be reused for each component because each person's first assignment is permanent.

## 6. Detailed Dry Run

### 6.1 Input

n=4, dislikes=[[1,2],[1,3],[2,4]].

### 6.2 Initial State

All colors are zero. Person 1 starts the first BFS with color +1.

```mermaid
flowchart LR
    A["1: +"] --- B["2: −"]
    A --- C["3: −"]
    B --- D["4: +"]
```

### 6.3 Execution Trace

| Person removed | Color | Neighbor actions | Queue after |
| --- | --- | --- | --- |
| 1 | +1 | Color 2 and 3 as −1 | [2,3] |
| 2 | −1 | Check 1 and color 4 as +1 | [3,4] |
| 3 | −1 | Check 1 | [4] |
| 4 | +1 | Check 2 | [] |

### 6.4 Final State and Output

Return true. The two groups are {1,4} and {2,3}.

## 7. Correctness Reasoning

Within a component, its root color forces every discovery-tree color by alternating across edges. Every valid coloring must match those forced colors or flip them all, so a same-color edge contradicts either possibility. If no contradiction occurs, each scanned edge has opposite colors at its endpoints, which is exactly the required constraint. Starting a separate traversal at each uncolored vertex ensures even a disconnected conflict component is checked.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Singleton | n=1, dislikes=[] | true | An isolated person can join either group. |
| Even cycle | n=4, dislikes=[[1,2],[2,3],[3,4],[1,4]] | true | Opposite colors alternate consistently. |
| Odd cycle | n=3, dislikes=[[1,2],[1,3],[2,3]] | false | One edge must join equal colors. |
| Conflict in later component | n=5, dislikes=[[2,3],[3,4],[2,4]] | false | A search from person 1 alone misses the triangle. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Look for two choices per vertex and edges requiring opposing assignments.

### 9.2 Problem-Solving Mental Model

Pick a color in one component and let edge constraints force the rest.

### 9.3 Key Insight to Remember

The initial color may flip the whole component but cannot repair a same-color edge.

### 9.4 Common Mistakes and Pitfalls

Treat pair restrictions as undirected, color at discovery, and check every component.

### 9.5 Interviewer Expectations

Explain the forced colors and why a detected contradiction is independent of the starting choice.

### 9.6 Pattern Transfer

The same two-color traversal can separate incompatible tasks or other objects connected by pairwise exclusion edges.

### 9.7 Memory Hook

Opposite across every conflict edge.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**Θ(n+m).** Build the two directions of m conflicts, initialize n vertices, and inspect each reachable adjacency entry at most once.

### 10.2 Space Complexity

**O(n+m) auxiliary.** Store adjacency and O(n) traversal state. **O(1) output.** Return whether the split exists.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
| --- | --- | --- |
| Time Complexity | Θ(n+m) | Build the two directions of m conflicts, initialize n vertices, and inspect each reachable adjacency entry at most once. |
| Auxiliary Space | O(n+m) | Store adjacency and O(n) traversal state. |
| Output Space | O(1) | Return whether the split exists. |

## 11. Quick Revision Notes

- Pattern: BFS two-coloring.
- Use zero as uncolored and signs as groups.
- Restart at each uncolored component.
- Θ(n+m) time, O(n+m) auxiliary space.
- Opposite across every conflict edge.

## 12. References

- [LeetCode 886 — Possible Bipartition](https://leetcode.com/problems/possible-bipartition/description/)
