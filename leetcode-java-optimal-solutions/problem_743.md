# LeetCode 743 — Network Delay Time

## 1. Problem Statement

A signal starts at node k of a directed graph. An edge `[u,v,w]` takes w time units to travel from u to v. Return when all nodes have first received the signal, or −1 if some node is unreachable. The input edges remain unchanged.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 743 |
| Difficulty | Medium |
| Primary Pattern | Dijkstra's Algorithm |
| Supporting Patterns | Bounded nonnegative weights, bucket queue |
| Data Structures | Primitive adjacency, distances, and indexed priority buckets |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/network-delay-time/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `times=[[2,1,1],[2,3,1],[3,4,1]], n=4, k=2` | `2` | The last first-arrival is node 4. |
| `times=[[1,2,1]], n=2, k=2` | `-1` | There is no reverse edge. |

### Constraints

- `1 ≤ k ≤ n ≤ 100`; 1 through 6000 directed edges, each a triple with distinct endpoint IDs in [1,n].
- Weights range from 0 through 100, and ordered endpoint pairs are unique.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

First arrival times are shortest-path distances. The requested time is the largest finite distance if every node is reached.

### 2.2 Pattern Recognition

Nonnegative delays allow Dijkstra settlement, and the small integer bound on weights permits directly indexed distance buckets.

### 2.3 Optimal Strategy

Use primitive adjacency lists. Process proposals in increasing integer-distance buckets up to 100(n−1). A useful shortest path can be made simple, so all reachable shortest distances fit in that range. Ignore stale proposals and enqueue strict improvements.

### 2.4 Why This Approach?

Distance buckets avoid comparison-heap logarithms when the verified weight domain is fixed. Zero-weight improvements go back into the current bucket and are drained before advancing.

## 3. Interview Explanation

I would find the shortest arrival time to every node and then take the last of those times. The edge weights are nonnegative, so this is Dijkstra. A useful shortest path can remove cycles without increasing its cost, so it uses at most n minus one edges. With weights at most one hundred, the shortest distance of any reachable node is bounded by one hundred times n minus one. I use a bucket for each possible distance. I scan buckets upward, skip outdated proposals, and relax each edge from a settled node. Zero-weight edges can add more proposals to the same bucket, so I finish that bucket before advancing. When all n nodes have settled, the bucket index is the answer. If that never happens, a node is unreachable.

## 4. Step-by-Step Algorithm

1. Build directed adjacency arrays and initialize every node distance to infinity except the source at zero.
2. Insert a source proposal in bucket zero, and scan distance buckets in ascending order.
3. Pop each proposal and skip it if the node's best distance has changed.
4. Count the node as settled, returning the current distance if all nodes have settled.
5. Relax every outgoing edge and insert strict improvements whose candidate distance does not exceed the simple-path bound.
6. Return −1 if the buckets finish without all nodes.

## 5. Optimal Java Solution

```java
import java.util.Arrays;

class Solution {
    public int networkDelayTime(int[][] times, int n, int k) {
        int[] head = new int[n + 1];
        Arrays.fill(head, -1);
        int[] nextEdge = new int[times.length];
        for (int e = 0; e < times.length; e++) {
            int origin = times[e][0];
            nextEdge[e] = head[origin];
            head[origin] = e;
        }

        int limit = (n - 1) * 100;
        int[] bucket = new int[limit + 1];
        Arrays.fill(bucket, -1);
        int[] nextProposal = new int[times.length + 1];
        int[] proposedNode = new int[times.length + 1];
        int[] best = new int[n + 1];
        Arrays.fill(best, Integer.MAX_VALUE);
        best[k] = 0;
        bucket[0] = 0;
        proposedNode[0] = k;
        nextProposal[0] = -1;
        int write = 1;

        int settled = 0;
        for (int distance = 0; distance <= limit; distance++) {
            while (bucket[distance] != -1) {
                int proposal = bucket[distance];
                bucket[distance] = nextProposal[proposal];
                int node = proposedNode[proposal];
                if (best[node] != distance) {
                    continue;
                }
                if (++settled == n) {
                    return distance;
                }

                for (int edge = head[node]; edge != -1; edge = nextEdge[edge]) {
                    int to = times[edge][1];
                    int candidate = distance + times[edge][2];
                    if (candidate <= limit && candidate < best[to]) {
                        best[to] = candidate;
                        proposedNode[write] = to;
                        nextProposal[write] = bucket[candidate];
                        bucket[candidate] = write++;
                    }
                }
            }
        }
        return -1;
    }
}
```

### Code Explanation

Every strict relaxation originates from a settled node, so across the run there can be at most one new proposal per edge plus the source. Flat proposal arrays and bucket heads implement the priority queue without boxing.

## 6. Detailed Dry Run

### 6.1 Input

`times=[[2,1,1],[2,3,1],[3,4,1]], n=4, k=2`.

### 6.2 Initial State

Distances except source are infinite. Bucket zero holds node 2.

```mermaid
flowchart LR
    A["Time 0: city 2"] --> B["Time 1: cities 1 and 3"]
    B --> C["Time 2: city 4, all reached"]
```

### 6.3 Execution Trace

| Time bucket | Settled node | Relaxation | Settled count |
| --- | --- | --- | --- |
| 0 | 2 | Propose 3:1 and 1:1 | 1 |
| 1 | 1 | None | 2 |
| 1 | 3 | Propose 4:2 | 3 |
| 2 | 4 | All nodes settled | 4 |

### 6.4 Final State and Output

Return 2.

## 7. Correctness Reasoning

A nonstale proposal popped at the smallest available distance is final: a cheaper path would have crossed from a settled to an unsettled node and generated a smaller available proposal from that crossing. Nonnegative weights justify advancing through buckets, with zero-weight edges processed in the current one. Every reachable node has a shortest simple path of length at most the bucket limit, so clipping larger proposals cannot remove its optimal path. The last settled distance is the largest shortest distance, and exhaustion before all nodes proves some are unreachable.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Directed disconnection | `[[1,2,1]], n=2, k=2` | `-1` | Edge not bidirectional. |
| Zero chain | `[[1,2,0],[2,3,0]], n=3, k=1` | `0` | Drain active bucket fully. |
| Improved proposal | `[[1,2,99],[1,3,1],[3,2,1]], n=3, k=1` | `2` | Later route beats original proposal. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Weighted signal spread refers to shortest arrivals. Small nonnegative integer weights support distance buckets.

### 9.2 Problem-Solving Mental Model

Find a safe upper bound on any optimal distance and process proposals in monotone order.

### 9.3 Key Insight to Remember

The requested delay is the maximum of minimum arrival times.

### 9.4 Common Mistakes and Pitfalls

Keep directed edges, handle zero weights, and skip only stale queue entries.

### 9.5 Interviewer Expectations

Explain the simple-path bound and why processing each distance bucket maintains Dijkstra order.

### 9.6 Pattern Transfer

Path With Minimum Effort (1631) applies Dijkstra settlement with a bottleneck rather than additive score.

### 9.7 Memory Hook

Settle earliest arrivals until the last node receives the signal.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(E+nW+n).** For E edges, n nodes and W=100 maximum edge weight, each edge relaxes once after its origin settles. The monotone bucket scan covers (n−1)W+1 possible distances, and every queued proposal is handled at most once.

### 10.2 Space Complexity

**O(E+nW+n) auxiliary.** Adjacency and proposal links require O(E), and distance buckets span O(nW). **O(1) output.** Return the last arrival time or −1.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(E+nW+n) | For E edges, n nodes and W=100 maximum edge weight, each edge relaxes once after its origin settles. The monotone bucket scan covers (n−1)W+1 possible distances, and every queued proposal is handled at most once. |
| Auxiliary Space | O(E+nW+n) | Adjacency and proposal links require O(E), and distance buckets span O(nW). |
| Output Space | O(1) | Return the last arrival time or −1. |

## 11. Quick Revision Notes

- Pattern is bounded-distance Dijkstra.
- All optimal distances fit under (n−1) times maximum edge weight.
- Time O(E+nW+n). Auxiliary space O(E+nW+n).
- Settle earliest arrivals until the last node receives the signal.

## 12. References

- [LeetCode 743 — Network Delay Time](https://leetcode.com/problems/network-delay-time/description/)
