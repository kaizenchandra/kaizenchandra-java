# LeetCode 174 — Dungeon Game

## 1. Problem Statement

A knight starts in the top-left room of a dungeon and must reach the bottom-right room by moving only right or down. Every room changes health by its given signed value on entry. Health must remain strictly positive after each change, including at the first and last rooms. Return the minimum initial positive health. The grid stays unchanged.

### Problem Information

| Attribute | Details |
| --- | --- |
| LeetCode Number | 174 |
| Difficulty | Hard |
| Primary Pattern | Dynamic Programming |
| Supporting Patterns | Backward health requirements, rolling array |
| Data Structures | Primitive health array |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/dungeon-game/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| [[-2,-3,3],[-5,-10,1],[10,30,-5]] | 7 | Taking right, right, down, down survives with initial health seven. |
| [[10]] | 1 | A positive room still requires positive starting health. |

### Constraints

- 1 ≤ m,n ≤ 200, and −1000 ≤ dungeon[i][j] ≤ 1000.
- A path has m+n−1 rooms, so the maximum possible needed health is bounded by 1000·(m+n−1)+1.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

The useful state is the minimum health needed before entering a room, not the largest health accumulated so far on a path. A successor requirement translates backward by subtracting the current room effect, then enforcing at least one health.

### 2.2 Pattern Recognition

A path constraint must hold at every prefix, and the desired value is initial capital rather than the sum along a path. Backward DP can express the exact requirement as a single threshold per cell.

### 2.3 Optimal Strategy

Evaluate from the goal to the start. Read the smaller requirement of the valid down and right successors. At the current room store max(1, successorRequirement−roomValue). Supply a virtual successor needing one at the goal and infinity at other nonexistent edges. Roll the row in place, transposing the access logically if needed to use fewer columns.

### 2.4 Why This Approach?

The state is sufficient because any greater health remains feasible on the same path. Each room chooses the easier of its valid successors and the next row can be overwritten in reverse column order.

## 3. Interview Explanation

I would work backward from the princess. For each room I store the minimum health needed before entering it to safely finish from there. If I know the required health at the room to the right and at the room below, I choose the smaller requirement because the knight only needs one valid continuation. Then I subtract the current room's health change to determine what health is needed before entering. I clamp that value to one because zero initial health is never allowed. At the destination I use a virtual continuation with requirement one. I evaluate in reverse row and column order, keeping only one row. Logical transposition makes that row as short as possible. The algorithm takes one constant-time calculation per room.

## 4. Step-by-Step Algorithm

1. Set logical columns to the shorter dimension and allocate a requirement array with one additional sentinel.
2. Fill the array with infinity, except the entry representing the goal's virtual below successor, which is one.
3. Scan logical rooms from bottom-right to top-left.
4. Read the minimum of the old requirement below and the newly written requirement to the right. Subtract the room effect and clamp to one.
5. Return the state for the top-left room.

## 5. Optimal Java Solution

```java
import java.util.Arrays;

class Solution {
    public int calculateMinimumHP(int[][] dungeon) {
        boolean transposed = dungeon.length < dungeon[0].length;
        int rows = transposed ? dungeon[0].length : dungeon.length;
        int columns = transposed ? dungeon.length : dungeon[0].length;
        int[] needed = new int[columns + 1];
        Arrays.fill(needed, Integer.MAX_VALUE);
        needed[columns - 1] = 1;

        for (int row = rows - 1; row >= 0; row--) {
            for (int col = columns - 1; col >= 0; col--) {
                int effect = transposed ? dungeon[col][row] : dungeon[row][col];
                int next = Math.min(needed[col], needed[col + 1]);
                needed[col] = Math.max(1, next - effect);
            }
        }
        return needed[0];
    }
}
```

### Code Explanation

At each cell needed[col] describes the lower row until overwritten, while needed[col+1] describes the current row. At least one of the two values is finite at every real cell, including the goal due to the seed.

## 6. Detailed Dry Run

### 6.1 Input

dungeon = [[-2,-3,3],[-5,-10,1],[10,30,-5]].

### 6.2 Initial State

needed = [∞,∞,1,∞]. The first cell is the goal (2,2).

```mermaid
flowchart TD
    D["Requirement below"] --> M["Choose smaller requirement"]
    R["Requirement to the right"] --> M
    M --> C["Subtract current effect and clamp to at least 1"]
```

### 6.3 Execution Trace

| Logical row processed | Room effects left to right | Computed requirements left to right |
| --- | --- | --- |
| 2 | 10,30,−5 | 1,1,6 |
| 1 | −5,−10,1 | 6,11,5 |
| 0 | −2,−3,3 | 7,5,2 |

### 6.4 Final State and Output

Return 7. Along right, right, down, down the health after rooms is 5,2,5,6,1.

## 7. Correctness Reasoning

For any room and valid successor with entering requirement H, the room's entering health x must satisfy x≥1 and x+value≥H. The minimum such x is max(1,H−value). Since this is monotone in H, choose the feasible successor with smaller H. At the goal, H=1 enforces survival after its room effect. Reverse traversal computes all dependent thresholds before use, and every feasible path begins with an eligible successor. Induction therefore shows every state equals the minimum safe health for its room. The top-left state is the requested initial value.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Zero room | [[0]] | 1 | Health is strictly positive. |
| Negative room | [[−5]] | 6 | Survive the destination effect. |
| Single row | [[−2,5,−10]] | 8 | Logical transposition and forced path. |
| Mixed grid | [[−2,−3,3],[−5,−10,1],[10,30,−5]] | 7 | Optimal survival differs from simply maximizing gains. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Look for a minimum start value with health or balance constraints throughout a path.

### 9.2 Problem-Solving Mental Model

Translate each successor's known requirement back through the current room effect.

### 9.3 Key Insight to Remember

Choose the smaller successor requirement before subtracting the current room effect.

### 9.4 Common Mistakes and Pitfalls

Clamp at one, include the goal's effect, and never use an unreachable edge as a free successor.

### 9.5 Interviewer Expectations

Define health before entering a room and show why backward thresholds capture survival at every step.

### 9.6 Pattern Transfer

Backward threshold DP applies to other acyclic path problems with signed changes and a lower bound that must hold at every state.

### 9.7 Memory Hook

Work backward from one health past the goal.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**Θ(mn).** Visit all m·n rooms and compute the required entering health in constant time per room.

### 10.2 Space Complexity

**O(min(m,n)) auxiliary.** Use the shorter dimension as logical columns and store a single row of requirements. **O(1) output.** Return a single minimum health value.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
| --- | --- | --- |
| Time Complexity | Θ(mn) | Visit all m·n rooms and compute the required entering health in constant time per room. |
| Auxiliary Space | O(min(m,n)) | Use the shorter dimension as logical columns and store a single row of requirements. |
| Output Space | O(1) | Return a single minimum health value. |

## 11. Quick Revision Notes

- Pattern: backward threshold DP with rolling storage.
- Current room maps a successor requirement to max(1, requirement−effect).
- The goal uses a single virtual successor of requirement one.
- Θ(mn) time, O(min(m,n)) auxiliary space.
- Work backward from one health past the goal.

## 12. References

- [LeetCode 174 — Dungeon Game](https://leetcode.com/problems/dungeon-game/description/)
