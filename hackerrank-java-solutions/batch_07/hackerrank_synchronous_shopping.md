# Problem 165: Synchronous Shopping

## 1. Problem overview

| Attribute | Details |
|---|---|
| Problem number | 165 |
| Platform | HackerRank |
| Problem title | Synchronous Shopping |
| Difficulty | Medium |
| Category | Graphs |
| Primary pattern | Dijkstra over center and inventory mask |
| Secondary patterns | Bitmask state expansion, superset DP |
| Data structures | Adjacency lists, priority queue, distance matrix |
| Programming language | Java |
| Java compatibility | Java 17 target, tested on Java 8, 17 and 21 |
| Optimal time complexity | O((V+E)S log((V+E)S)+kS) |
| Auxiliary space complexity | O((V+E)S) |
| Problem URL | [Official challenge](https://www.hackerrank.com/challenges/synchronous-shopping/problem) |
| Verification status | Verified |

## 2. Problem statement

Two cats depart from center 1 and each must reach center n. They may use different routes and collectively collect every fish type sold across the network. The time to finish is the larger of their two travel times.

## 3. Constraints

There are 2–1,000 centers, 1–2,000 roads, 1–10 fish types and positive travel costs at most 10⁴. The graph is connected and every type appears. Thus S=2ᵏ≤1,024 inventory masks.

## 4. Input and output format

### Input format

Read n m k. Then each center has a count followed by its fish-type labels. Read m undirected road triples u v time.

### Output format

Return the minimum feasible completion time as int.

### Function signature

```java
public static int shop(int n, int k, List<String> centers, List<List<Integer>> roads)
```

### Sample input

Official sample.

```text
5 5 5
1 1
1 2
1 3
1 4
1 5
1 2 10
1 3 10
2 4 10
3 5 10
4 5 10
```

### Sample output

```text
30
```

### Sample explanation

One route goes 1→2→4→5 and the other 1→3→5. Together they collect all five types, and the slower route takes 30.

## 5. Interview explanation

A shortest path to a center is not enough because two routes reaching it can carry different fish. I expand each center into states indexed by its collected fish mask. Traversing a road ORs in all fish at the new center. Distances within this expanded graph can be found by Dijkstra because travel costs are positive. At the destination I have the earliest arrival for every exact mask. For each candidate first-cat mask, the other cat must contain all missing bits, so I compute the fastest destination time over every mask's supersets. I can fill that table by relaxing along one bit at a time. Then I choose the pair whose slower arrival is earliest. The cats can travel independently, so those two individually shortest routes can run concurrently.

## 6. Algorithmic intuition and pattern recognition

Inventory is part of what makes a state equivalent for future choices. Once shortest distances to all destination inventories are known, the remaining operation is matching two masks by coverage.

## 7. Approach 1 — Brute-force solution

### Intuition

Enumerate routes for both cats on the expanded state graph and evaluate every valid pair.

### Algorithm

1. Search simple state paths for each cat, allowing repeated physical centers with new inventories.
2. Keep the shortest arrival for each encountered exact mask.
3. Check all pairs of arrival masks whose OR covers every fish.

### Pseudocode

```text
enumerate state routes from (1,startMask) to target
for reachable final masks a,b:
    if a OR b == ALL: minimize max(time[a],time[b])
```

### Complexity

Time Exponential route enumeration. Auxiliary space O(VS).

### Limitations

Path enumeration can revisit equivalent center-inventory states many times.

## 8. Approach 2 — Improved solution

Run Dijkstra on center-mask states, then try every pair of destination masks.

Time O((V+E)S log((V+E)S)+S²). Auxiliary space O((V+E)S). A million mask pairs are feasible for ten types. Superset DP reduces this finishing step and states directly what one cat's complement needs.

## 9. Approach 3 — Optimal solution

### 9.1 Core insight

For each exact mask A, the best second cat is the fastest arrival among supersets of ALL xor A.

### 9.2 Algorithm

1. Encode each center's fish types as a bit mask.
2. Run Dijkstra from center 1 with its starting fish.
3. Compute minimum destination distances over all supersets of each mask.
4. For every finite first-cat arrival, minimize the maximum of its time and the compatible superset time.

### 9.3 Data structure selection

Distance is indexed by center and inventory mask. The queue stores tentative states and skips obsolete entries. A copy of the final row holds superset minima.

### 9.4 Pseudocode

```text
Dijkstra start=(1, fish[1]), edge (v,M)->(u,M OR fish[u])
bestSuperset = final exact-mask distances
for each bit:
    for masks missing bit: relax from mask with bit set
answer = min over masks max(final[mask],bestSuperset[ALL xor mask])
```

### 9.5 Algorithm visualization

```mermaid
flowchart LR
    A[Center and collected fish] --> B[Travel a road and add destination fish]
    B --> C[Shortest arrivals for exact masks]
    C --> D[Fastest arrival over each mask's supersets]
    D --> E[Combine complementary coverage]
    E --> F[Minimize the slower arrival]
```

## 10. Optimal Java code solution

Replace the supplied `Result` class with the class below. Put its imports with the starter imports and retain the supplied driver.

```java
import java.util.*;

class Result {
    private static final long INF = Long.MAX_VALUE;

    public static int shop(int n, int k, List<String> centers, List<List<Integer>> roads) {
        int[] fish = new int[n];
        int center = 0;
        for (String description : centers) {
            StringTokenizer tokens = new StringTokenizer(description);
            int count = Integer.parseInt(tokens.nextToken());
            for (int i = 0; i < count; i++) {
                fish[center] |= 1 << (Integer.parseInt(tokens.nextToken()) - 1);
            }
            center++;
        }
        List<List<int[]>> graph = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            graph.add(new ArrayList<>());
        }
        for (List<Integer> road : roads) {
            int u = road.get(0) - 1;
            int v = road.get(1) - 1;
            int time = road.get(2);
            graph.get(u).add(new int[] {v, time});
            graph.get(v).add(new int[] {u, time});
        }

        int masks = 1 << k;
        long[][] distance = new long[n][masks];
        for (long[] row : distance) {
            Arrays.fill(row, INF);
        }
        distance[0][fish[0]] = 0;
        PriorityQueue<State> queue = new PriorityQueue<>(Comparator.comparingLong(state -> state.time));
        queue.add(new State(0, fish[0], 0));
        while (!queue.isEmpty()) {
            State current = queue.remove();
            if (current.time != distance[current.center][current.mask]) {
                continue;
            }
            for (int[] road : graph.get(current.center)) {
                int next = road[0];
                int mask = current.mask | fish[next];
                long time = current.time + road[1];
                if (time < distance[next][mask]) {
                    distance[next][mask] = time;
                    queue.add(new State(next, mask, time));
                }
            }
        }

        long[] finalTime = distance[n - 1];
        long[] bestSuperset = finalTime.clone();
        for (int bit = 1; bit < masks; bit <<= 1) {
            for (int mask = 0; mask < masks; mask++) {
                if ((mask & bit) == 0) {
                    bestSuperset[mask] = Math.min(bestSuperset[mask], bestSuperset[mask | bit]);
                }
            }
        }
        int all = masks - 1;
        long answer = INF;
        for (int mask = 0; mask < masks; mask++) {
            answer = Math.min(answer, Math.max(finalTime[mask], bestSuperset[all ^ mask]));
        }
        return Math.toIntExact(answer);
    }

    private static class State {
        final int center;
        final int mask;
        final long time;

        State(int center, int mask, long time) {
            this.center = center;
            this.mask = mask;
            this.time = time;
        }
    }
}
```

## 11. Code walkthrough

- The initial state includes all fish sold at the start.
- The mask can gain bits but never loses them. Revisiting a center with a different mask is permitted.
- Infinity values cannot create a falsely feasible pair because the slower arrival would be infinite.

## 12. Detailed dry run

### Input

```text
4 4 3
1 1
1 2
1 3
0
1 2 2
2 4 3
1 3 2
3 4 4
```

### Initial state

Both cats start with type 1, represented by mask 001.

### Step-by-step execution

| Step | Current element/state | Operation | Updated state | Result |
|---:|---|---|---|---|
| 1 | Branch through center 2 | Collect type 2 | Destination mask 011 at cost 5 | Needs 100 |
| 2 | Branch through center 3 | Collect type 3 | Destination mask 101 at cost 6 | Covers 100 |
| 3 | Both paths | Take maximum of 5 and 6 | Joint inventory 111 | 6 |
| 4 | Earlier arrivals | A lone mask 011 at time 5 lacks type 3 | No feasible pair finishing by 5 | 6 is minimum |

### Final output

```text
6
```

## 13. Proof of correctness

A state path represents exactly a physical walk and the collected inventory after each arrival. Positive costs let Dijkstra compute the least cost for every such state. After processing a set of bits in the superset DP, each entry holds a minimum over supersets obtainable by adding those bits. The update either adds the new bit or leaves it absent, proving the invariant. At completion it reports all compatible second-cat arrivals. For each first-cat mask, any second cat must contain its missing bits. The algorithm selects the earliest such second cat, and uses independently shortest paths for both. Minimizing their maximum over all masks therefore gives the global optimum.

## 14. Time and space complexity analysis

### Time complexity

V centers, E roads, S=2ᵏ. The state graph has VS vertices and O(ES) transitions. A lazy heap yields O((V+E)S log((V+E)S)) time, with O(kS) additional superset work.

### Space complexity

Distances use O(VS), adjacency O(V+E), and the lazy queue can temporarily store O(ES) candidates. Combined O((V+E)S). Long accumulates times safely. An optimal route is no slower than one cat visiting a seller of each type via at most k+1 simple segments of maximum length (V−1)·10⁴, so the final result fits int.

### Approach comparison

| Approach | Time | Auxiliary space | Trade-off |
|---|---|---|---|
| Baseline | Exponential route enumeration | O(VS) | Literal objective over joint coverage |
| State Dijkstra plus pair enumeration | O((V+E)S log((V+E)S)+S²) | O((V+E)S) | Simpler final phase at small k |
| Recommended | O((V+E)S log((V+E)S)+kS) | O((V+E)S) | Avoids a joint graph of both cats |

## 15. Edge cases and boundary conditions

- Both cats may use the same route if it covers all fish.
- The destination itself may supply missing fish.
- The earliest arrival regardless of mask can be incompatible with every equally early partner.

## 16. Test cases and expected results

The fixtures below ran locally on all three Java runtimes. Input and output cells preserve line order.

| Test case | Input | Expected output | Purpose | Verification |
|---|---|---|---|---|
| TC01 | 5 5 5<br>1 1<br>1 2<br>1 3<br>1 4<br>1 5<br>1 2 10<br>1 3 10<br>2 4 10<br>3 5 10<br>4 5 10 | 30 | Official sample | TESTED |
| TC02 | 2 1 1<br>0<br>1 1<br>1 2 7 | 7 | All fish at the destination | TESTED |
| TC03 | 2 1 2<br>1 1<br>1 2<br>1 2 1 | 1 | Fish on both ends of a chain | TESTED |
| TC04 | 3 3 2<br>1 1<br>1 2<br>0<br>1 3 1<br>1 2 2<br>2 3 2 | 4 | Shortest path omits a type | TESTED |
| TC05 | 4 4 3<br>1 1<br>1 2<br>1 3<br>0<br>1 2 2<br>2 4 3<br>1 3 2<br>3 4 4 | 6 | Detailed dry run | TESTED |
| TC06 | Maximum centers, fish types and travel cost (generated) | 9990000 | Maximum centers, fish types and travel cost | TESTED |

## 17. Common mistakes and interview pitfalls

- Keeping one distance per center loses necessary inventory information.
- Requiring disjoint inventories rejects valid overlapping routes.
- Adding leg times of both cats minimizes their sum rather than their concurrent completion time.

## 18. Interview follow-up questions and answers

- **Could you reconstruct each route?** Track predecessor states in Dijkstra and retain which exact mask supplied each superset minimum.
- **Why is OR used rather than XOR?** Collecting a type again does not remove it from a cat's inventory.
- **What changes if one cat can wait?** Waiting never improves the maximum travel completion time in this model.

## 19. Key takeaways and revision notes

Expand location by inventory, then pair destination masks using a superset minimum for complementary coverage.

- Time O((V+E)S log((V+E)S)+kS).
- Auxiliary space O((V+E)S).

## 20. References and validation status

- Official specification and Java starter. [HackerRank — Synchronous Shopping](https://www.hackerrank.com/challenges/synchronous-shopping/problem)
- **VERIFIED**. The public statement and Java submission contract agree for the implemented behavior.
- **COMPILED**. JDK 17 compiled the code in Java 8 and Java 17 release modes.
- **TESTED**. 1 official sample or worked-example fixture(s), 3 additional fixture(s), the dry run and 1 stress or numeric-width fixture(s) passed on each of Java 8, 17 and 21.
- **DIFFERENTIAL_TESTED**. 100 generated comparisons passed on each JVM with seed 1729. The reference used repeated relaxation on tiny expanded state graphs and explicit pair checking.
- HackerRank acceptance **UNVERIFIED**. No platform submission was made.
