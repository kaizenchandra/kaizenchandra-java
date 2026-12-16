# LeetCode 909 — Snakes and Ladders

## 1. Problem Statement

Starting on square 1 of an n × n board, advance by any die roll from 1 through 6 without overshooting n². When the landing square starts a snake or ladder, immediately go to its destination. Follow at most one such transition per roll, even if the destination itself starts another. Return the minimum rolls to reach n² or −1 when impossible. Numbering begins at the bottom left and reverses direction on each higher row.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 909 |
| Difficulty | Medium |
| Primary Pattern | Breadth-First Search |
| Supporting Patterns | Unweighted transitions, boustrophedon indexing |
| Data Structures | Primitive queue and visited flags |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/snakes-and-ladders/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `[[-1,-1],[-1,-1]]` | `1` | Roll 3 to reach square 4. |
| `[[-1,4],[-1,3]]` | `1` | A roll of 3 lands directly on 4; a roll of 1 stops on 3 after one ladder. |

### Constraints

- The board is square with `2 ≤ n ≤ 20`. Each entry is −1 or a destination from 1 through n².
- Squares 1 and n² are not starts of snakes or ladders. The input board is unchanged.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

A complete roll, including its optional single jump, is one edge in a graph of squares. Shortest rolls are therefore found with BFS.

### 2.2 Pattern Recognition

Uniform dice moves plus deterministic landing effects create unweighted transitions. The main implementation risk is converting square numbers to board coordinates.

### 2.3 Optimal Strategy

For each layer expand every reachable square by allowed landing labels. Map a label to its bottom-relative row and reverse its column on odd rows. Resolve exactly one jump and mark the final destination on enqueue.

### 2.4 Why This Approach?

BFS visits squares in nondecreasing roll count. Marking final squares instead of raw landing positions handles snakes and cycles.

## 3. Interview Explanation

I would model a turn as one edge. From the current square I try each possible die result that stays within the board. I convert its square number to a row and column by first counting rows from the bottom. The column runs forward on the bottom row and reverses on every odd row from the bottom. I inspect that landing cell once to resolve a snake or ladder, then queue the resulting square for the next layer. If the jump ends on another ladder, I leave it there because the rule allows only one per roll. The first time I reach the final square is the minimum number of turns. Each square has at most six transitions, giving O(n²) time and space.

## 4. Step-by-Step Algorithm

1. Enqueue square one and mark it visited. Set the roll count to zero.
2. Advance one BFS layer and test each roll that does not exceed n².
3. Convert the landing label to an alternating board position and apply at most one jump.
4. Return the current layer count if the resolved position is n², otherwise enqueue it if unseen.
5. Return −1 after exhausting the queue.

## 5. Optimal Java Solution

```java
class Solution {
    public int snakesAndLadders(int[][] board) {
        int n = board.length;
        int goal = n * n;
        int[] queue = new int[goal];
        boolean[] seen = new boolean[goal + 1];
        int read = 0;
        int write = 1;
        queue[0] = 1;
        seen[1] = true;
        int rolls = 0;
        while (read < write) {
            int layerEnd = write;
            rolls++;
            while (read < layerEnd) {
                int current = queue[read++];
                for (int landing = current + 1; landing <= Math.min(goal, current + 6); landing++) {
                    int rowFromBottom = (landing - 1) / n;
                    int col = (landing - 1) % n;
                    if ((rowFromBottom & 1) != 0) {
                        col = n - 1 - col;
                    }
                    int jump = board[n - 1 - rowFromBottom][col];
                    int destination = jump == -1 ? landing : jump;
                    if (destination == goal) {
                        return rolls;
                    }
                    if (!seen[destination]) {
                        seen[destination] = true;
                        queue[write++] = destination;
                    }
                }
            }
        }
        return -1;
    }
}
```

### Code Explanation

`landing - 1` is a zero-based offset. Dividing by n gives the row counted from bottom, and modulo gives its distance from the row start before the parity flip.

## 6. Detailed Dry Run

### 6.1 Input

A 4 × 4 all-empty board except 2→8 and 8→16, so row 3 starts with [-1,8] and row 2 starts with 16.

### 6.2 Initial State

Queue [1], rolls zero. Square 1 already marked.

```mermaid
flowchart LR
    A["Square 1"] -->|"Roll lands on 2; jump once"| B["Square 8"]
    A -->|"Roll lands on 3"| C["Square 3"]
    C -->|"Next roll lands on 8; ladder"| D["Square 16"]
```

### 6.3 Execution Trace

| Roll layer | Source | Resulting discovery |
| --- | --- | --- |
| 1 | 1 | Roll landing 2 resolves to 8 (no second jump); landings 3 through 7 remain those squares |
| 2 | 8 | Landings 9 through 14 enqueue directly |
| 2 | 3 | First uncompleted endpoint contact is landing on 8 and resolving to 16 |

### 6.4 Final State and Output

Return 2. One shortest route ends turns on squares 3 then 16.

## 7. Correctness Reasoning

Each edge uses exactly one valid die outcome and one prescribed jump, so every path through the graph corresponds to a valid play and vice versa. BFS processes layers by number of edges and marking a destination at discovery prevents reprocessing longer paths to it. The first visit to n² therefore uses the fewest possible rolls. Exhaustion proves it is unreachable.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Empty two-by-two | `[[-1,-1],[-1,-1]]` | `1` | Roll directly. |
| Cannot leave first square | On a 3 × 3 board all of squares 2–7 jump to 1 | `-1` | Every first move returns to a visited state. |
| No ladder chain | Dry-run board | `2` | Square 2 does not jump twice. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Every turn has the same cost even when its destination jumps far across the board.

### 9.2 Problem-Solving Mental Model

Define the graph edge using the final destination after one landing rule.

### 9.3 Key Insight to Remember

Only the cell where the die lands triggers a snake or ladder in that turn.

### 9.4 Common Mistakes and Pitfalls

Reverse the column for odd bottom-relative rows and do not mark only the pre-jump square.

### 9.5 Interviewer Expectations

Explain label mapping, visited timing, and why BFS counts die rolls rather than jumps.

### 9.6 Pattern Transfer

Open the Lock (752) also reduces an unusual move rule to unit-cost state edges.

### 9.7 Memory Hook

Map the roll, apply one jump, then queue the final square.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(n²).** At most n² squares are enqueued and each generates at most six die-roll transitions.

### 10.2 Space Complexity

**O(n²) auxiliary.** One visited flag and queue slot per square. **O(1) output.** Return the fewest rolls or −1.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(n²) | At most n² squares are enqueued and each generates at most six die-roll transitions. |
| Auxiliary Space | O(n²) | One visited flag and queue slot per square. |
| Output Space | O(1) | Return the fewest rolls or −1. |

## 11. Quick Revision Notes

- Pattern is BFS over square labels.
- Treat a snake or ladder as part of the same roll.
- Time O(n²). Auxiliary space O(n²).
- Map the roll, apply one jump, then queue the final square.

## 12. References

- [LeetCode 909 — Snakes and Ladders](https://leetcode.com/problems/snakes-and-ladders/description/)
