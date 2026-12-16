# LeetCode 787 — Cheapest Flights Within K Stops

## 1. Problem Statement

Flights are directed edges with positive prices between numbered cities. Find the minimum total price from src to dst with at most k intermediate stops, or return −1 if no such route exists. A direct flight uses zero stops, so at most k+1 flights may be taken. Preserve the supplied flights.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 787 |
| Difficulty | Medium |
| Primary Pattern | Bellman-Ford Algorithm |
| Supporting Patterns | Edge-budget dynamic programming |
| Data Structures | Two distance arrays |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/cheapest-flights-within-k-stops/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `n=3, flights=[[0,1,100],[1,2,100],[0,2,500]], src=0, dst=2, k=1` | `200` | Two flights through city 1. |
| The same flights with k=0 | `500` | Only a direct flight qualifies. |

### Constraints

- `2 ≤ n ≤ 100`; there are at most n(n−1)/2 flights, each a triple with valid distinct endpoints and price from 1 through 10,000.
- No multiple flights join the same ordered endpoints. `0 ≤ src,dst,k < n`; src differs from dst.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

A city's cheapest arrival depends on the flight budget. Every route within b flights either already fits b−1 or appends one edge to a route within b−1.

### 2.2 Pattern Recognition

A weighted route constrained by edge count needs an extra dimension beyond ordinary per-city distance. Layered edge relaxation implements that dimension with only two arrays.

### 2.3 Optimal Strategy

Initialize source cost zero and other costs to infinity. For each flight budget, copy the previous layer, then relax every flight using previous-layer origins only. Stop when unchanged or after k+1 passes.

### 2.4 Why This Approach?

Reading a frozen layer prevents edge ordering from allowing several flights in one pass. A fixed point can be returned because all subsequent relaxations would also leave it unchanged.

## 3. Interview Explanation

I would translate at most k stops into at most k plus one flights. The cheapest arrival at a city can differ depending on how many flights are left, so I build the solution one flight budget at a time. Initially only the source is reachable. For a new budget, I copy the current distances, since every earlier route is still allowed. Then I scan the flights and try extending the previous layer's best route to each origin by one flight. I never read updates from the new layer until the next pass. That is what enforces the flight bound regardless of input edge order. After k plus one passes, I return the destination cost or minus one. The time is O((k+1)(n+E)) and space O(n).

## 4. Step-by-Step Algorithm

1. Fill the previous distance buffer with infinity, except source cost zero.
2. For each budget from one through k+1, copy the previous buffer into the next.
3. Relax all flights whose origin is reachable in previous, updating next and tracking changes.
4. Swap buffers. Stop early if no distance changed.
5. Return −1 for an infinite destination cost, otherwise the destination cost.

## 5. Optimal Java Solution

```java
import java.util.Arrays;

class Solution {
    public int findCheapestPrice(int n, int[][] flights, int src, int dst, int k) {
        int[] previous = new int[n];
        int[] next = new int[n];
        Arrays.fill(previous, Integer.MAX_VALUE);
        previous[src] = 0;

        for (int budget = 1; budget <= k + 1; budget++) {
            System.arraycopy(previous, 0, next, 0, n);
            boolean changed = false;
            for (int[] flight : flights) {
                int origin = flight[0];
                int destination = flight[1];
                if (previous[origin] != Integer.MAX_VALUE) {
                    int cost = previous[origin] + flight[2];
                    if (cost < next[destination]) {
                        next[destination] = cost;
                        changed = true;
                    }
                }
            }
            int[] buffer = previous;
            previous = next;
            next = buffer;
            if (!changed) {
                break;
            }
        }
        return previous[dst] == Integer.MAX_VALUE ? -1 : previous[dst];
    }
}
```

### Code Explanation

A reachable path uses at most 100 edges of cost at most 10,000, so every actual candidate fits int. The infinity guard prevents adding a price to the sentinel.

## 6. Detailed Dry Run

### 6.1 Input

`n=4, flights=[[0,1,3],[1,2,3],[2,3,3],[0,2,10],[0,3,30]], src=0, dst=3, k=1`.

### 6.2 Initial State

Budget-zero costs are `[0,∞,∞,∞]`.

```mermaid
flowchart LR
    A["Budget 0: source only"] -->|"Copy and relax one edge"| B["Budget 1: cost to 2 is 10"]
    B -->|"Read only budget 1"| C["Budget 2: cost to 3 is 13"]
```

### 6.3 Execution Trace

| Allowed flights | Costs before | Improvements | Costs after |
| --- | --- | --- | --- |
| 1 | [0,∞,∞,∞] | 0→1, 0→2, 0→3 | [0,3,10,30] |
| 2 | [0,3,10,30] | 1→2 gives 6, 2→3 gives 13 | [0,3,6,13] |

### 6.4 Final State and Output

Return 13 via 0→2→3. The cheaper path of cost 9 uses three flights and is outside the budget.

## 7. Correctness Reasoning

By induction, the previous buffer represents all shortest routes with at most the previous budget. A route feasible with one more flight either appears already or ends with an edge from a feasible previous origin. Copying and relaxing cover exactly those possibilities. This proves the final destination value under the allowed budget.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Direct only | First example with k=0 | `500` | Stops and edges differ by one. |
| No flights | `n=2, flights=[], src=0, dst=1, k=0` | `-1` | Sentinel remains. |
| Cheaper over budget | Dry-run input | `13` | In-place relaxation would mix route lengths. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

A strict travel-leg budget requires tracking edge count even with positive prices.

### 9.2 Problem-Solving Mental Model

Reserve one transition per edge and define whether a DP layer means exactly or at most that many.

### 9.3 Key Insight to Remember

One frozen relaxation pass buys exactly one additional allowed flight.

### 9.4 Common Mistakes and Pitfalls

Use k+1 passes, preserve shorter routes by copying, and guard infinity before arithmetic.

### 9.5 Interviewer Expectations

Explain why a single distance without budget information is insufficient and prove layer correctness.

### 9.6 Pattern Transfer

Network Delay Time (743) also minimizes weighted path cost, without a flight-count cap.

### 9.7 Memory Hook

Copy the previous budget and spend one edge per pass.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O((k+1)(n+E)).** With n cities and E flights, each of at most k+1 passes copies n distances and relaxes E flights. Convergence can finish earlier.

### 10.2 Space Complexity

**O(n) auxiliary.** Use two n-entry buffers, excluding the input flight list. **O(1) output.** Return one price or −1.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O((k+1)(n+E)) | With n cities and E flights, each of at most k+1 passes copies n distances and relaxes E flights. Convergence can finish earlier. |
| Auxiliary Space | O(n) | Use two n-entry buffers, excluding the input flight list. |
| Output Space | O(1) | Return one price or −1. |

## 11. Quick Revision Notes

- Pattern is bounded Bellman-Ford using at-most budgets.
- Never relax from a value created in the current layer.
- Time O((k+1)(n+E)). Auxiliary space O(n).
- Copy the previous budget and spend one edge per pass.

## 12. References

- [LeetCode 787 — Cheapest Flights Within K Stops](https://leetcode.com/problems/cheapest-flights-within-k-stops/description/)
