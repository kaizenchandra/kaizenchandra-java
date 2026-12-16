# LeetCode 1192 — Critical Connections in a Network

## 1. Problem Statement

The servers in a connected undirected graph are numbered 0 through n−1. Return every connection whose individual removal disconnects the graph. Pair and result order may vary. Preserve the input connections.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 1192 |
| Difficulty | Hard |
| Primary Pattern | Tarjan's Algorithm |
| Supporting Patterns | Iterative DFS, bridge low-link |
| Data Structures | Primitive forward-star adjacency and DFS stack |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/critical-connections-in-a-network/?envId=xyknlrg2&envType=problem-list-v2) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `n=4, connections=[[0,1],[1,2],[2,0],[1,3]]` | `[[1,3]]` | The triangle has alternate routes; server 3 does not. |
| `n=2, connections=[[0,1]]` | `[[0,1]]` | Removing the only edge separates the graph. |

### Constraints

- `2 ≤ n ≤ 100,000`, `n−1 ≤ connections.size() ≤ 100,000`. Each edge has two distinct valid server IDs.
- The graph is connected and contains no repeated connection.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

A DFS tree edge is redundant if its child or a descendant can reach the parent or an earlier ancestor through an alternate edge. A low-link value tracks the earliest reachable discovery time.

### 2.2 Pattern Recognition

Finding every edge that disconnects a graph after removal is a bridge-finding problem. Limits of 100,000 servers motivate an iterative traversal to avoid a deep Java call stack.

### 2.3 Optimal Strategy

Build primitive undirected adjacency entries in pairs with reverse index `edge ^ 1`. Track discovery times and low links, and simulate DFS with a stack and per-node adjacency cursor. On child exit, test the bridge inequality and propagate its low link into its parent.

### 2.4 Why This Approach?

One DFS handles all edge-removal queries together. Reusing each node's cursor avoids rescanning edges during simulated returns.

## 3. Interview Explanation

I would use a depth-first search to find bridges. I assign each node a discovery time and maintain the earliest discovery time reachable from its DFS subtree by tree descent followed by a back edge. When I finish a child, I compare that low-link value with its parent's discovery time. If the child's value is strictly greater, its subtree has no alternate route to the parent or above, so that tree edge is a bridge. Otherwise there is a bypass. I store both directions of an undirected edge together and skip only the exact reverse of the parent edge. The graph can be a long chain, so I use an explicit stack and remember the next adjacency entry for every active node. Both time and storage are linear in vertices plus edges.

## 4. Step-by-Step Algorithm

1. Build two linked adjacency entries per edge and initialize all discovery times to zero.
2. Discover server zero and push it, keeping a cursor for its next adjacency entry.
3. At the stack top, consume the next edge. Skip the reverse of its incoming tree edge. Discover an unseen neighbor or decrease the current low value using an already seen neighbor's discovery time.
4. When the cursor is exhausted, pop and compare its low value with the parent discovery time. Add a bridge on strict inequality and pass the low value upward.
5. Return the bridge list.

## 5. Optimal Java Solution

```java
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

class Solution {
    public List<List<Integer>> criticalConnections(int n, List<List<Integer>> connections) {
        int[] head = new int[n];
        Arrays.fill(head, -1);
        int[] to = new int[connections.size() * 2];
        int[] next = new int[to.length];
        int edgeCount = 0;
        for (List<Integer> connection : connections) {
            int a = connection.get(0);
            int b = connection.get(1);
            to[edgeCount] = b;
            next[edgeCount] = head[a];
            head[a] = edgeCount++;
            to[edgeCount] = a;
            next[edgeCount] = head[b];
            head[b] = edgeCount++;
        }

        int[] time = new int[n];
        int[] low = new int[n];
        int[] incoming = new int[n];
        int[] stack = new int[n];
        List<List<Integer>> bridges = new ArrayList<>();
        int clock = 1;
        int size = 1;
        stack[0] = 0;
        incoming[0] = -1;
        time[0] = low[0] = clock;
        while (size > 0) {
            int node = stack[size - 1];
            int edge = head[node];
            if (edge == -1) {
                size--;
                if (incoming[node] != -1) {
                    int parent = to[incoming[node] ^ 1];
                    if (low[node] > time[parent]) {
                        bridges.add(List.of(parent, node));
                    }
                    low[parent] = Math.min(low[parent], low[node]);
                }
                continue;
            }

            head[node] = next[edge];
            if (edge == (incoming[node] ^ 1)) {
                continue;
            }
            int neighbor = to[edge];
            if (time[neighbor] == 0) {
                incoming[neighbor] = edge;
                time[neighbor] = low[neighbor] = ++clock;
                stack[size++] = neighbor;
            } else {
                low[node] = Math.min(low[node], time[neighbor]);
            }
        }
        return bridges;
    }
}
```

### Code Explanation

`head` is mutated into a next-edge cursor after graph construction. `incoming` records the directed parent-to-child edge, so reversing it reveals both the parent vertex and the exact edge to ignore.

## 6. Detailed Dry Run

### 6.1 Input

`n=4, connections=[[0,1],[1,2],[2,0],[1,3]]`.

### 6.2 Initial State

Discover 0 at time 1. Because adjacency entries are prepended, node 0 explores neighbor 2 first.

```mermaid
flowchart TD
    A["0: time 1"] --> B["2: time 2, low 1"]
    B --> C["1: time 3, low 1"]
    C -.->|"Back edge"| A
    C -->|"Bridge"| D["3: time 4, low 4"]
```

### 6.3 Execution Trace

| Action | Discovery or low-link change | Bridge result |
| --- | --- | --- |
| Discover 2, then 1, then 3 | Discovery times [1,3,2,4] | None yet |
| Finish 3 | low[3]=4 > time[1]=3 | Add [1,3] |
| Process back edge 1→0 | low[1] drops to 1 | None |
| Finish 1 | low[1]=1 ≤ time[2]=2, propagate 1 | 2→1 has a bypass |
| Finish 2 | low[2]=1 = time[0] | 0→2 has a bypass |
| Finish 0 | Remaining edge to 1 already seen | Done |

### 6.4 Final State and Output

Return `[[1,3]]`.

## 7. Correctness Reasoning

During DFS of an undirected graph, every non-tree edge connects a node with an ancestor or descendant. Skipping only the incoming reverse avoids mistaking the tree edge for an alternate route. When v finishes, its low link is the minimum discovery time of v, qualifying non-tree neighbors, and descendant low links. If low[v]≤time[parent], a back edge supplies a path out of v's subtree without the incoming tree edge. Otherwise no tree-descending search from that subtree reaches the parent or an earlier node by an alternate edge, so the incoming edge is its only connection to the rest. This proves the bridge test. Non-tree edges are already on cycles and cannot be bridges.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Single edge | `n=2, [[0,1]]` | `[[0,1]]` | Entire graph split. |
| Triangle | `n=3, [[0,1],[1,2],[2,0]]` | `[]` | No bridge in a cycle. |
| Chain | `n=4, [[0,1],[1,2],[2,3]]` | All three edges | Stress postorder propagation. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Removing a critical edge reveals the absence of an alternate cycle path.

### 9.2 Problem-Solving Mental Model

Compress ancestor reachability into one earliest discovery index per DFS subtree.

### 9.3 Key Insight to Remember

A tree edge is a bridge exactly when its child cannot reach the parent or anything discovered earlier without using that edge.

### 9.4 Common Mistakes and Pitfalls

Use strict greater-than, skip the reverse parent edge, and finalize a low link only after exploring children.

### 9.5 Interviewer Expectations

Derive the low-link invariant and distinguish seen-neighbor discovery time from completed-child low time.

### 9.6 Pattern Transfer

Redundant Connection (684) also connects alternate routes with cycles, but asks for a different edge in a near-tree input.

### 9.7 Memory Hook

Child low above parent time means bridge.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(n+E).** For n nodes and E undirected edges, construct and inspect two directed adjacency entries per edge. Every node exits the DFS stack once.

### 10.2 Space Complexity

**O(n+E) auxiliary.** Graph buffers require O(E+n) storage. Discovery, low-link, cursors, incoming edges, and stack use O(n). **O(B) output.** Return one constant-size pair for each of B bridges.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(n+E) | For n nodes and E undirected edges, construct and inspect two directed adjacency entries per edge. Every node exits the DFS stack once. |
| Auxiliary Space | O(n+E) | Graph buffers require O(E+n) storage. Discovery, low-link, cursors, incoming edges, and stack use O(n). |
| Output Space | O(B) | Return one constant-size pair for each of B bridges. |

## 11. Quick Revision Notes

- Pattern is iterative DFS bridge detection.
- An explicit cursor preserves the pending state of each active frame.
- Time O(n+E). Auxiliary space O(n+E).
- Child low above parent time means bridge.

## 12. References

- [LeetCode 1192 — Critical Connections in a Network](https://leetcode.com/problems/critical-connections-in-a-network/?envId=xyknlrg2&envType=problem-list-v2)
- [Official LeetCode China statement](https://leetcode.cn/problems/critical-connections-in-a-network/)
