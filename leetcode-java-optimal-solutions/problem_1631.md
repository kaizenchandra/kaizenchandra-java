# LeetCode 1631 — Path With Minimum Effort

## 1. Problem Statement

Move from the upper-left to the lower-right of a height grid through side-adjacent cells. A path's effort is the largest absolute difference between successive heights on it. Return the smallest possible effort. Preserve the grid.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 1631 |
| Difficulty | Medium |
| Primary Pattern | Dijkstra's Algorithm |
| Supporting Patterns | Minimax path, grid graph |
| Data Structures | Distance grid and min-heap |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/path-with-minimum-effort/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `[[1,2,2],[3,8,2],[5,3,5]]` | `2` | A route along the left and bottom avoids large jumps. |
| `[[8]]` | `0` | No edges are needed. |

### Constraints

- There are 1 through 100 rows and columns. All heights range from 1 through 1,000,000.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

The effort of an extended path is max(previous effort, new edge difference). This operation never reduces effort, so a low-effort prefix can safely replace a higher one.

### 2.2 Pattern Recognition

The objective is a bottleneck shortest path rather than a sum. The max-extension rule is monotone and nondecreasing, allowing Dijkstra-style settlement.

### 2.3 Optimal Strategy

Keep the best effort per cell, initially zero at the source and infinity elsewhere. Pop a lowest-effort proposal, discard stale ones, and relax neighbors with the maximum of the current effort and edge difference.

### 2.4 Why This Approach?

The first settled target is optimal. The heap focuses search on feasible low-effort frontiers rather than enumerating complete paths.

## 3. Interview Explanation

I would apply Dijkstra with a different path cost. Instead of adding edge weights, I take the maximum of the effort already used and the next height difference. That extension never lowers a path's effort, and extending a better prefix cannot make it worse than extending a more expensive prefix by the same edge. I store the best proposal per cell and process proposals in increasing effort with a priority queue. When I reach a neighbor, I compute that maximum and update its entry only if the result is an improvement. A heap proposal that no longer matches the best effort is stale. When the target is removed with its current effort, no lower-effort path can still reach it. The grid has linearly many edges, so runtime is O(mn log(mn)) and space is linear in the grid.

## 4. Step-by-Step Algorithm

1. Initialize all efforts to infinity, then seed the starting cell at zero.
2. Remove the proposal with least effort and skip if it is stale. Return if it is the destination.
3. For each in-bounds neighbor compute max(current effort, absolute height difference).
4. On a strict improvement, update best and enqueue the new proposal.

## 5. Optimal Java Solution

```java
import java.util.Arrays;
import java.util.Comparator;
import java.util.PriorityQueue;

class Solution {
    private record State(int row, int col, int effort) {}
    private static final int[] DIRECTION = {-1, 0, 1, 0, -1};

    public int minimumEffortPath(int[][] heights) {
        int rows = heights.length;
        int cols = heights[0].length;
        int[][] best = new int[rows][cols];
        for (int[] row : best) {
            Arrays.fill(row, Integer.MAX_VALUE);
        }
        best[0][0] = 0;

        PriorityQueue<State> pending = new PriorityQueue<>(Comparator.comparingInt(State::effort));
        pending.add(new State(0, 0, 0));
        while (!pending.isEmpty()) {
            State state = pending.remove();
            if (state.effort != best[state.row][state.col]) {
                continue;
            }
            if (state.row == rows - 1 && state.col == cols - 1) {
                return state.effort;
            }
            for (int d = 0; d < 4; d++) {
                int row = state.row + DIRECTION[d];
                int col = state.col + DIRECTION[d + 1];
                if (row >= 0 && row < rows && col >= 0 && col < cols) {
                    int edge = Math.abs(heights[row][col] - heights[state.row][state.col]);
                    int effort = Math.max(state.effort, edge);
                    if (effort < best[row][col]) {
                        best[row][col] = effort;
                        pending.add(new State(row, col, effort));
                    }
                }
            }
        }
        throw new IllegalStateException("The grid is connected");
    }
}
```

### Code Explanation

A record stores position and effort without modifying heights, and the comparator orders by effort. Height differences cannot overflow int under the provided constraints.

## 6. Detailed Dry Run

### 6.1 Input

`heights=[[1,2,2],[3,8,2],[5,3,5]]`.

### 6.2 Initial State

Only (0,0) is reachable with effort zero.

```mermaid
flowchart LR
    A["Start effort 0"] --> B["Settle proposals in increasing effort"]
    B --> C["Relax using max of prefix effort and edge difference"]
    C --> D["First settled target is optimal"]
```

### 6.3 Execution Trace

| Settled effort | Settlements within that effort | Significant outgoing proposals |
| --- | --- | --- |
| 0 | (0,0) | (0,1):1, (1,0):2 |
| 1 | (0,1),(0,2),(1,2) | (1,1):6 and destination:3 |
| 2 | (1,0),(2,0),(2,1),(2,2) | Destination improves from 3 to 2 |

### 6.4 Final State and Output

Return 2. The route 1→3→5→3→5 has every step difference at most 2.

## 7. Correctness Reasoning

Assume the smallest nonstale proposal for a cell has cost c and a cheaper path exists. The first unsettled node on that cheaper path follows a settled prefix whose optimal effort is no greater than the path's prefix effort. Relaxing that edge would create a proposal below c because taking a max is monotone. This contradicts heap order. Thus each settled cell has its exact minimum effort, including the target. Relaxations mirror allowable moves and cannot invent an unattainable cost.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Singleton | `[[8]]` | `0` | Empty path edge set. |
| Equal plateau | `[[4,4],[4,4]]` | `0` | Every difference zero. |
| One row | `[[1,10,3]]` | `9` | Only one route. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

“Minimize the maximum step” requires a minimax relaxation rule.

### 9.2 Problem-Solving Mental Model

Ask if extending the current effort can ever make it smaller. A negative answer justifies label settlement.

### 9.3 Key Insight to Remember

Use max for path extension but min for comparing alternate routes.

### 9.4 Common Mistakes and Pitfalls

Do not sum height changes, and only return when popping the nonstale target.

### 9.5 Interviewer Expectations

Derive the relaxation and explain why standard Dijkstra's settlement argument still applies.

### 9.6 Pattern Transfer

Swim in Rising Water (778) also minimizes the maximum level on a path.

### 9.7 Memory Hook

The next effort is the worse of the current effort and the next jump.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(mn log(mn+1)).** The m×n grid has O(mn) edges. Each settled cell relaxes at most four neighbors and every successful relaxation creates one heap entry.

### 10.2 Space Complexity

**O(mn) auxiliary.** The effort grid and heap of pending proposals use linear grid storage. **O(1) output.** Return one minimum effort.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(mn log(mn+1)) | The m×n grid has O(mn) edges. Each settled cell relaxes at most four neighbors and every successful relaxation creates one heap entry. |
| Auxiliary Space | O(mn) | The effort grid and heap of pending proposals use linear grid storage. |
| Output Space | O(1) | Return one minimum effort. |

## 11. Quick Revision Notes

- Pattern is minimax Dijkstra.
- Maintain best efforts and discard stale proposals.
- Time O(mn log(mn+1)). Auxiliary space O(mn).
- The next effort is the worse of the current effort and the next jump.

## 12. References

- [LeetCode 1631 — Path With Minimum Effort](https://leetcode.com/problems/path-with-minimum-effort/description/)
