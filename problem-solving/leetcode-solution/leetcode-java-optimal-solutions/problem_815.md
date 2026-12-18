# LeetCode 815 — Bus Routes

## 1. Problem Statement

Each bus follows its given list of stops in a cycle forever. Starting at source, reach target with the fewest boarded buses, transferring at shared stops. Return −1 if impossible and zero when source equals target. The routes remain unchanged.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 815 |
| Difficulty | Hard |
| Primary Pattern | Breadth-First Search |
| Supporting Patterns | Bipartite connectivity, route layering |
| Data Structures | Stop-to-routes map, route queue, visited flags |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/bus-routes/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `routes=[[1,2,7],[3,6,7]], source=1, target=6` | `2` | Transfer at stop 7. |
| `routes=[[1,2],[4,5]], source=1, target=5` | `-1` | No shared transfer stop. |

### Constraints

- There are 1 through 500 routes. Each route has 1 through 100,000 unique stops, and the total number of route-stop occurrences is at most 100,000.
- Source, target, and all stop labels are from zero through 999,999.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

Once on a particular bus you can reach every stop on its route without another boarding. BFS can therefore use routes as vertices and shared stops as transfer connectors.

### 2.2 Pattern Recognition

The cost is the number of boarded routes, not stop-to-stop distance. Indexing the reverse stop-to-route relation avoids comparing every pair of routes.

### 2.3 Optimal Strategy

Build a stop-to-route map. Queue all routes serving source in the first layer. Each processed route either contains target or discovers all unvisited routes sharing any of its stops. Remove each stop bucket after expanding it once.

### 2.4 Why This Approach?

A shared stop could connect many routes. Scanning its bucket only on first visit prevents repeated work without losing any transfers.

## 3. Interview Explanation

I would search over bus routes because boarding is what costs one. After boarding a route I can ride to any stop it serves. I build a map from each stop to the list of routes that serve it. I start the queue with all routes that include the source and assign them a cost of one bus. For each route in a layer, I look through its stops. If I find the target, the layer gives the minimum bus count. Otherwise each stop can reveal unvisited routes that would cost one additional boarding. I remove a stop's reverse list after using it once, because it already exposes every possible transfer from that stop at the earliest layer. Each route and stop occurrence is processed a bounded number of times, giving expected linear work in the input.

## 4. Step-by-Step Algorithm

1. Return zero if source equals target. Build an index from stop labels to serving routes.
2. Remove and enqueue the source bucket, marking those routes. Fail if no route serves source.
3. For each bus-count layer, inspect each queued route's stops. Return the layer count when a stop is the target.
4. Remove a reached stop's map bucket and queue unseen member routes for the next layer.
5. Return −1 when traversal is exhausted.

## 5. Optimal Java Solution

```java
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

class Solution {
    public int numBusesToDestination(int[][] routes, int source, int target) {
        if (source == target) {
            return 0;
        }
        Map<Integer, List<Integer>> serving = new HashMap<>();
        for (int route = 0; route < routes.length; route++) {
            for (int stop : routes[route]) {
                serving.computeIfAbsent(stop, unused -> new ArrayList<>()).add(route);
            }
        }
        List<Integer> starts = serving.remove(source);
        if (starts == null) {
            return -1;
        }

        boolean[] seen = new boolean[routes.length];
        int[] queue = new int[routes.length];
        int read = 0;
        int write = 0;
        for (int route : starts) {
            seen[route] = true;
            queue[write++] = route;
        }

        int buses = 0;
        while (read < write) {
            int layerEnd = write;
            buses++;
            while (read < layerEnd) {
                int route = queue[read++];
                for (int stop : routes[route]) {
                    if (stop == target) {
                        return buses;
                    }
                    List<Integer> transfers = serving.remove(stop);
                    if (transfers != null) {
                        for (int transfer : transfers) {
                            if (!seen[transfer]) {
                                seen[transfer] = true;
                                queue[write++] = transfer;
                            }
                        }
                    }
                }
            }
        }
        return -1;
    }
}
```

### Code Explanation

The primitive queue stores route IDs, so its capacity is the route count. Removing a map bucket means every listed route has already been scheduled or visited, never that the physical stop is unavailable.

## 6. Detailed Dry Run

### 6.1 Input

`routes=[[1,2,7],[3,6,7]], source=1, target=6`.

### 6.2 Initial State

The reverse bucket for source 1 queues route 0 at bus count one.

```mermaid
flowchart LR
    A["Source stop 1"] -->|"Board 1"| B["Route 0: 1,2,7"]
    B --> C["Transfer at 7"]
    C -->|"Board 2"| D["Route 1: 3,6,7"]
    D --> E["Target stop 6"]
```

### 6.3 Execution Trace

| Buses used | Route | Stops checked | Outcome |
| --- | --- | --- | --- |
| 1 | 0 | 1,2,7 | Stop 7 connects to route 1, enqueue it |
| 2 | 1 | 3,6 | Stop 6 is target |

### 6.4 Final State and Output

Return 2.

## 7. Correctness Reasoning

Visiting a route at bus count b means there is a valid sequence of b boardings reaching it. A shared stop allows every route in its bucket to be reached with one additional boarding. Removed buckets have already exposed every such option at the earliest reached layer, so later visits cannot uncover a shorter route through them. BFS reaches routes with minimal boarding counts, and any journey to target must end on a route serving it. Hence the first target discovery is optimal.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Same stop absent from routes | `[[1]], source=8, target=8` | `0` | Already there. |
| Source missing | `[[1,2]], source=8, target=2` | `-1` | No first bus. |
| Direct route | `[[1,2,7]], source=7, target=1` | `1` | Cyclic route serves both. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Transfers are counted while movement inside one route is free.

### 9.2 Problem-Solving Mental Model

Build the opposite index: given a stop, find all routes you could board there.

### 9.3 Key Insight to Remember

A stop's transfer bucket needs to be expanded once, at its earliest reachable layer.

### 9.4 Common Mistakes and Pitfalls

Start bus count at one after boarding, handle same endpoints first, and avoid rescanning a shared stop list.

### 9.5 Interviewer Expectations

Explain why stops can be consumed from the reverse index without changing shortest-path completeness.

### 9.6 Pattern Transfer

Word Ladder (127) also uses shared intermediate buckets to enumerate implicit neighbors.

### 9.7 Memory Hook

BFS the buses and expand each transfer stop once.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(S) expected.** S is the total route-stop occurrences. Build the index and scan each bus route and each reached stop bucket at most once. Hash lookup costs are expected amortized as assumed by HashMap.

### 10.2 Space Complexity

**O(S+R) auxiliary.** The reverse map stores S occurrences across its stop buckets and the queue and visit flags use O(R) for R routes. **O(1) output.** Return the minimum buses or −1.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(S) expected | S is the total route-stop occurrences. Build the index and scan each bus route and each reached stop bucket at most once. Hash lookup costs are expected amortized as assumed by HashMap. |
| Auxiliary Space | O(S+R) | The reverse map stores S occurrences across its stop buckets and the queue and visit flags use O(R) for R routes. |
| Output Space | O(1) | Return the minimum buses or −1. |

## 11. Quick Revision Notes

- Pattern is route BFS over stop buckets.
- One layer is one additional boarded bus.
- Time O(S) expected. Auxiliary space O(S+R).
- BFS the buses and expand each transfer stop once.

## 12. References

- [LeetCode 815 — Bus Routes](https://leetcode.com/problems/bus-routes/description/)
