# LeetCode 45 — Jump Game II

## 1. Problem Statement

From index zero, a jump from position i may move forward by any distance up to `nums[i]` within the array. Return the fewest jumps needed to reach the last index. The input guarantees this is possible and remains unchanged.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 45 |
| Difficulty | Medium |
| Primary Pattern | Greedy Algorithms |
| Supporting Patterns | Breadth-First Search layers; farthest reach |
| Data Structures | Integer array and scalar boundaries |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/jump-game-ii/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `[2,3,1,1,4]` | `2` | Jump from 0 to 1, then to 4. |
| `[0]` | `0` | The starting index is already the last. |

### Constraints

- `1 <= nums.length <= 10,000`, and `0 <= nums[i] <= 1000`.
- The last index is reachable. `i + nums[i]` fits int.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

Positions reachable within j jumps occupy a prefix. Scanning the positions newly reached at distance j lets us compute the farthest point reachable with one additional jump.

### 2.2 Pattern Recognition

Minimum jumps is a shortest-path problem with unit steps in the implicit graph. Since allowed destinations from each node form a consecutive interval, a whole BFS layer can be represented by a right boundary.

### 2.3 Optimal Strategy

Track the end of the positions reachable in the current jump count and the farthest reach contributed by scanned positions. Commit a new jump when the scan finishes the current layer.

### 2.4 Why This Approach?

Layer boundaries replace an explicit queue and edges. The method examines each potential source once and commits jumps at the next optimal distance.

## 3. Interview Explanation

I can view each array index as a vertex, and each allowed jump as an edge. Breadth-first search would give the fewest jumps, but I don't need to build the graph. Because each index allows every shorter jump too, all positions reachable within a fixed number of jumps form a prefix. I'll scan that prefix and use the maximum of index plus jump length to find the end of the next layer. Once my scan reaches the current layer boundary, I've collected every possible extension from that layer, so I increment the jump count and move the boundary forward. The first time that boundary covers the last position, the count is minimal. This takes one linear scan and constant storage.

## 4. Step-by-Step Algorithm

1. Initialize jumps, the current layer end, and the farthest next reach to zero.
2. Scan only indices before the last. At each, update the possible reach with index plus its jump limit.
3. When the scan reaches the current layer end, increment jumps and replace the end with the accumulated farthest reach.
4. Break if the new layer covers the return position. Return the jump count.

## 5. Optimal Java Solution

```java
class Solution {
    public int jump(int[] nums) {
        int jumps = 0;
        int layerEnd = 0;
        int farthest = 0;
        int last = nums.length - 1;

        for (int i = 0; i < last; i++) {
            farthest = Math.max(farthest, i + nums[i]);
            if (i == layerEnd) {
                jumps++;
                layerEnd = farthest;
                if (layerEnd >= last) {
                    break;
                }
            }
        }
        return jumps;
    }
}
```

### Code Explanation

Stopping the scan before the last position avoids counting a jump from the destination. Extending `farthest` does not commit to a concrete landing point.

## 6. Detailed Dry Run

### 6.1 Input

`nums = [2,3,1,1,4]`.

### 6.2 Initial State

Jumps 0, layer end 0, farthest 0, final index 4.

### 6.3 Execution Trace

| Index | Reach contribution | Farthest | Layer decision |
| --- | --- | --- | --- |
| 0 | 2 | 2 | Finish layer 0. Jumps=1, layer end=2. |
| 1 | 4 | 4 | Still inside the current layer. |
| 2 | 3 | 4 | Finish layer 1. Jumps=2, layer end=4. |

### 6.4 Final State and Output

Return 2, the first layer that includes index 4.

## 7. Correctness Reasoning

Initially only position zero is reachable without jumps. If positions reachable within j jumps form a prefix through the current boundary, each possible source contributes an interval extending from inside that prefix. Their union with the prefix is exactly a new prefix through the maximum reach. Earlier layers were already scanned and their maximum is retained, so processing the new layer accounts for every possible j+1 extension. By induction each boundary is the exact reachable endpoint for its jump count. The first one covering the last index therefore gives minimum jumps.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Singleton | `[0]` | `0` | Loop never needs an outgoing jump. |
| All ones | `[1,1,1,1]` | `3` | Each layer adds one position. |
| Immediate reach | `[10,0,0,0]` | `1` | The first jump can land at the end. |
| Skip zero | `[2,0,1,0]` | `2` | Intermediate positions need not all provide progress. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Edges have unit jump cost and each reachable source exposes a consecutive range of destinations.

### 9.2 Problem-Solving Mental Model

Compute the farthest reachable point for each jump count and mark when all sources in a layer have been scanned.

### 9.3 Key Insight to Remember

Do not choose a single landing point. Finish the layer and use its best extension.

### 9.4 Common Mistakes and Pitfalls

Counting a jump at each farthest update overcounts. Including the destination in the scan may count an unnecessary final jump.

### 9.5 Interviewer Expectations

Link greedy boundaries to BFS and prove the first covering layer is optimal.

### 9.6 Pattern Transfer

LeetCode 55 — Jump Game uses a similar farthest bound but asks only whether it eventually reaches the target.

### 9.7 Memory Hook

Finish the current reach, then commit the next jump.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(n) worst case.** Scan at most the first n−1 positions and do constant work at each.

### 10.2 Space Complexity

**O(1) auxiliary.** Store the current layer end, next reach, and jump count. **O(1) output.** Return one jump count.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(n) worst case | Scan at most the first n−1 positions and do constant work at each. |
| Auxiliary Space | O(1) | Store the current layer end, next reach, and jump count. |
| Output Space | O(1) | Return one jump count. |

## 11. Quick Revision Notes

- Pattern and state — greedy compression of BFS layers.
- Invariant — the current boundary describes positions reachable within the current jump count.
- Boundary — the final position never acts as a launch.
- Pitfall — increment jumps only after completing a layer.
- Time O(n) worst case. Auxiliary space O(1).
- Finish the current reach, then commit the next jump.

## 12. References

- [LeetCode 45 — Jump Game II](https://leetcode.com/problems/jump-game-ii/description/)
