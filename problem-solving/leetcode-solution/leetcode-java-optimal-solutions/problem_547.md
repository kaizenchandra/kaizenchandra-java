# LeetCode 547 — Number of Provinces

## 1. Problem Statement

The symmetric matrix `isConnected` indicates whether two cities are directly connected. A province consists of all cities linked directly or through intermediate connections. Return the number of provinces and preserve the matrix.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 547 |
| Difficulty | Medium |
| Primary Pattern | Breadth-First Search |
| Supporting Patterns | Connected components, adjacency matrix |
| Data Structures | Visited flags, primitive queue |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/number-of-provinces/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `[[1,1,0],[1,1,0],[0,0,1]]` | `2` | Cities 0 and 1 form one province and 2 stands alone. |
| `[[1,0,0],[0,1,0],[0,0,1]]` | `3` | All cities are isolated. |

### Constraints

- `1 ≤ n ≤ 200`. The matrix is n × n, symmetric, binary, and every diagonal entry is one.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

Starting from any city, graph traversal reaches exactly its component. Start a new traversal only at an unvisited city.

### 2.2 Pattern Recognition

Indirect connectivity is connected-component membership. The given adjacency matrix lets a traversal inspect neighbors by scanning rows.

### 2.3 Optimal Strategy

For each unvisited city, increment the province count, mark it, and BFS all unvisited neighboring cities. Reuse the queue for each new component.

### 2.4 Why This Approach?

Every city contributes one row scan, with no need to construct an adjacency list from an already dense representation.

## 3. Interview Explanation

I would treat each city as a vertex and a one in the matrix as a connection. Because the matrix is symmetric, these form ordinary undirected connected components. I scan city indices, and for each one I have not visited, I start a BFS and count a new province. During the search I scan the current city's row to discover any connected cities, marking each when I add it to the queue. From that source I reach every city linked by a chain of connections, so all of them are marked before I look for another province. The diagonal one is harmless because its city is already marked. Each city is dequeued once and inspecting its row takes O(n), so overall time is O(n²) and auxiliary space is O(n).

## 4. Step-by-Step Algorithm

1. Allocate visited flags and an integer queue. Set provinces to zero.
2. For each unvisited city, increment provinces and reset the queue. Mark and enqueue that city.
3. While the queue has entries, scan the current city's matrix row and enqueue connected unvisited cities after marking them.
4. Return provinces after the scan.

## 5. Optimal Java Solution

```java
class Solution {
    public int findCircleNum(int[][] isConnected) {
        int n = isConnected.length;
        boolean[] visited = new boolean[n];
        int[] queue = new int[n];
        int provinces = 0;
        for (int seed = 0; seed < n; seed++) {
            if (visited[seed]) {
                continue;
            }
            provinces++;
            int read = 0;
            int write = 0;
            visited[seed] = true;
            queue[write++] = seed;
            while (read < write) {
                int city = queue[read++];
                for (int other = 0; other < n; other++) {
                    if (isConnected[city][other] == 1 && !visited[other]) {
                        visited[other] = true;
                        queue[write++] = other;
                    }
                }
            }
        }
        return provinces;
    }
}
```

### Code Explanation

The queue can contain at most n entries per component and is reused. Marking on insertion prevents self-loops and multiple incident edges from adding duplicates.

## 6. Detailed Dry Run

### 6.1 Input

`[[1,1,0,0],[1,1,1,0],[0,1,1,0],[0,0,0,1]]`.

### 6.2 Initial State

No visited cities and province count zero.

```mermaid
flowchart LR
    A["Seed city 0"] --> B["Discover 1"]
    B --> C["Discover 2"]
    D["Seed city 3: second province"]
```

### 6.3 Execution Trace

| Province seed | City removed | Newly marked | Queue after | Count |
| --- | --- | --- | --- | --- |
| 0 | 0 | 1 | [1] | 1 |
| 0 | 1 | 2 | [2] | 1 |
| 0 | 2 | None | [] | 1 |
| 3 | 3 | None | [] | 2 |

### 6.4 Final State and Output

Return 2 for components `{0,1,2}` and `{3}`.

## 7. Correctness Reasoning

Each discovery follows an edge from the seed or an already reachable node, so it remains within that province. Every path from the seed is explored edge by edge, so all members are discovered. The outer scan skips marked cities and therefore starts exactly once per component. This gives the number of provinces.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Single city | `[[1]]` | `1` | Diagonal does not cause duplicate visits. |
| Isolated pair | `[[1,0],[0,1]]` | `2` | Two sources. |
| Fully connected | `[[1,1],[1,1]]` | `1` | Second city is discovered by first. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

“Directly or indirectly connected” defines undirected graph components.

### 9.2 Problem-Solving Mental Model

Make each traversal certify a whole component, then increment only on a new seed.

### 9.3 Key Insight to Remember

The number of BFS starts equals the number of provinces.

### 9.4 Common Mistakes and Pitfalls

Use visited state across components, mark before enqueue, and include isolated vertices.

### 9.5 Interviewer Expectations

State time in terms of the matrix representation rather than sparse adjacency-list traversal.

### 9.6 Pattern Transfer

Number of Islands (200) uses component counting over implicit grid adjacency instead.

### 9.7 Memory Hook

Start one flood from each unseen city.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(n²).** For n cities scan one length-n adjacency row per city. With no edges between distinct cities, an unseen off-diagonal pair could change the component count, giving a quadratic worst-case inspection lower bound.

### 10.2 Space Complexity

**O(n) auxiliary.** A reusable n-slot queue and n visited flags. **O(1) output.** Return one province count.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(n²) | For n cities scan one length-n adjacency row per city. With no edges between distinct cities, an unseen off-diagonal pair could change the component count, giving a quadratic worst-case inspection lower bound. |
| Auxiliary Space | O(n) | A reusable n-slot queue and n visited flags. |
| Output Space | O(1) | Return one province count. |

## 11. Quick Revision Notes

- Pattern: BFS components.
- Scan a complete adjacency row for each visited city.
- Mark before inserting into the queue.
- Bounds: O(n²) time and O(n) space.
- Hook: count BFS seeds.
- Time O(n²). Auxiliary space O(n).
- Start one flood from each unseen city.

## 12. References

- [LeetCode 547 — Number of Provinces](https://leetcode.com/problems/number-of-provinces/description/)
