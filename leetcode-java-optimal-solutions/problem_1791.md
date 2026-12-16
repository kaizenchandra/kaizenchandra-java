# LeetCode 1791 — Find Center of Star Graph

## 1. Problem Statement

A valid undirected star graph has one center connected to every other vertex, and no other edges. Given all its edges as endpoint pairs, return the center label. The edge array remains unchanged.

### Problem Information

| Attribute | Details |
| --- | --- |
| LeetCode Number | 1791 |
| Difficulty | Easy |
| Primary Pattern | Graph Theory |
| Supporting Patterns | Endpoint intersection |
| Data Structures | Two input edges |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/find-center-of-star-graph/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| [[1,2],[2,3],[4,2]] | 2 | Vertex 2 appears in every edge. |
| [[1,2],[5,1],[1,3],[1,4]] | 1 | Although the endpoint position changes, the shared vertex is 1. |

### Constraints

- 3 ≤ n ≤ 100,000 and edges.length = n−1.
- Each edge has two distinct labels in [1,n]. The input is guaranteed to represent a star.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

Every edge contains the center. Two distinct edges must have different leaves, so their unique common endpoint identifies the center.

### 2.2 Pattern Recognition

The graph shape is guaranteed, making a degree table unnecessary. Look for a local property that must determine the center without examining all edges.

### 2.3 Optimal Strategy

Take the first endpoint of the first edge. If it appears in either slot of the second edge it is the center. Otherwise the second endpoint of the first edge is the center.

### 2.4 Why This Approach?

By the star guarantee any two edges suffice. The algorithm reads the minimum type of structural evidence needed, a shared endpoint.

## 3. Interview Explanation

I would use the guarantee that the graph is a star. Every edge has the center at one end and a distinct leaf at the other. Because there are at least three vertices, the input has at least two edges. If I inspect those first two edges, their one shared endpoint must be the center. I take the first endpoint of the first edge and check whether it appears anywhere in the second edge. If it does, I return it. If it does not, then the other endpoint of the first edge must be the shared center. There is no need to count degrees or build adjacency lists, so the method takes constant time and constant space.

## 4. Step-by-Step Algorithm

1. Read the first endpoint of the first edge as a candidate.
2. Compare it with both endpoints of the second edge.
3. Return the candidate when either comparison succeeds.
4. Otherwise return the second endpoint of the first edge.

## 5. Optimal Java Solution

```java
class Solution {
    public int findCenter(int[][] edges) {
        int candidate = edges[0][0];
        return candidate == edges[1][0] || candidate == edges[1][1]
                ? candidate : edges[0][1];
    }
}
```

### Code Explanation

The method only indexes edges 0 and 1, which always exist. It checks both orientations of the second edge because the graph is undirected.

## 6. Detailed Dry Run

### 6.1 Input

edges = [[1,2],[2,3],[4,2]].

### 6.2 Initial State

The candidate from the first edge is 1.

### 6.3 Execution Trace

| Comparison | Candidate | Other endpoint | Outcome |
| --- | --- | --- | --- |
| Second edge first slot | 1 | 2 | Different |
| Second edge second slot | 1 | 3 | Different |
| Fallback endpoint | 2 | — | Return 2 |

### 6.4 Final State and Output

Return 2, the unique endpoint shared by the first two edges.

## 7. Correctness Reasoning

Every edge has one center and one leaf. Two distinct star edges have distinct leaf endpoints, so they share only the center. If the first endpoint of the first edge appears in the second edge, it is their unique intersection. Otherwise the other endpoint of the first edge is the intersection. Both outputs are correct.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Center in first slot | [[1,2],[3,1]] | 1 | Second slot of second edge matches. |
| Center in second slot | [[2,1],[1,3]] | 1 | Fallback on the first endpoint test. |
| Unordered labels | [[5,2],[1,5],[5,3],[4,5]] | 5 | Labels need no sorting. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Look for a guaranteed star and a vertex shared by every edge.

### 9.2 Problem-Solving Mental Model

Ask how much of the guaranteed structure you need to read to identify the special vertex.

### 9.3 Key Insight to Remember

Two distinct star edges share only the center.

### 9.4 Common Mistakes and Pitfalls

Check both slots of the second edge and rely on the guarantee of at least two distinct edges.

### 9.5 Interviewer Expectations

Explain the structural guarantee before replacing an all-edges degree count with a two-edge comparison.

### 9.6 Pattern Transfer

When a graph family guarantees a repeated endpoint with distinct other endpoints, a small witness can identify the shared node.

### 9.7 Memory Hook

Intersect the first two edges.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**Θ(1).** Compare endpoints from two edges.

### 10.2 Space Complexity

**O(1) auxiliary.** Store one candidate label. **O(1) output.** Return the center label.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
| --- | --- | --- |
| Time Complexity | Θ(1) | Compare endpoints from two edges. |
| Auxiliary Space | O(1) | Store one candidate label. |
| Output Space | O(1) | Return the center label. |

## 11. Quick Revision Notes

- Pattern: use the star invariant directly.
- Leaf endpoints differ and center repeats.
- No adjacency representation is needed.
- Θ(1) time, O(1) auxiliary space.
- Intersect the first two edges.

## 12. References

- [LeetCode 1791 — Find Center of Star Graph](https://leetcode.com/problems/find-center-of-star-graph/description/)
