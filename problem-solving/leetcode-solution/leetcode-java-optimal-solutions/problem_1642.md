# LeetCode 1642 — Furthest Building You Can Reach

## 1. Problem Statement

Starting at building 0, move to consecutive buildings. A non-increase is free. For an increase of d, spend d bricks or one ladder. Return the furthest zero-based building index reachable with the available bricks and ladders. Preserve the heights.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 1642 |
| Difficulty | Medium |
| Primary Pattern | Heap and Priority Queue |
| Supporting Patterns | Greedy exchange, online selection |
| Data Structures | Min-heap of ladder-covered climbs |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/furthest-building-you-can-reach/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `heights=[4,2,7,6,9,14,12], bricks=5, ladders=1` | `4` | The first two climbs are payable; the third exceeds the best remaining allocation. |
| `heights=[5,4,4], bricks=0, ladders=0` | `2` | All moves are free. |

### Constraints

- `1 ≤ heights.length ≤ 100,000`; heights lie from 1 through 1,000,000.
- `0 ≤ bricks ≤ 10⁹` and `0 ≤ ladders ≤ heights.length`.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

For any visited prefix, using ladders for its largest climbs minimizes the bricks paid. Maintain that assignment online.

### 2.2 Pattern Recognition

A fixed number of items receive a flat-cost resource, while the others pay a value-proportional cost. Selecting the largest climbs maximizes savings, and a min-heap exposes the smallest current saving.

### 2.3 Optimal Strategy

Tentatively cover each positive climb with a ladder and push it. When the heap exceeds the ladder count, pay bricks for its smallest climb instead. Stop when that optimized brick spending exceeds the budget.

### 2.4 Why This Approach?

The heap keeps only the current best ladder placements. Failure is conclusive because even the minimum brick payment for that prefix is too costly.

## 3. Interview Explanation

I would reserve ladders for the largest climbs in whatever prefix I have reached. A ladder saves one brick per unit of climb, so if a ladder covers a smaller climb and bricks cover a larger one, swapping those assignments saves bricks. I maintain this choice with a min-heap of ladder-covered climbs. When a new positive climb appears, I tentatively put it in the heap. If there are more heap entries than ladders, I pay bricks for the smallest climb and remove it. That leaves the top ladder-count climbs covered. When the remaining bricks go negative, I know no allocation can reach the next building and return the current index. Free steps are skipped. Each increase performs logarithmic heap work and the heap uses space proportional to ladders.

## 4. Step-by-Step Algorithm

1. Create an empty min-heap and walk adjacent building pairs.
2. Skip nonpositive height differences.
3. Add each positive difference to the heap.
4. If the heap exceeds the ladder budget, subtract its smallest climb from available bricks.
5. Return the origin index when bricks become negative, or the last building index after the scan.

## 5. Optimal Java Solution

```java
import java.util.PriorityQueue;

class Solution {
    public int furthestBuilding(int[] heights, int bricks, int ladders) {
        PriorityQueue<Integer> ladderClimbs = new PriorityQueue<>();
        for (int i = 0; i + 1 < heights.length; i++) {
            int climb = heights[i + 1] - heights[i];
            if (climb <= 0) {
                continue;
            }
            ladderClimbs.add(climb);
            if (ladderClimbs.size() > ladders) {
                bricks -= ladderClimbs.remove();
                if (bricks < 0) {
                    return i;
                }
            }
        }
        return heights.length - 1;
    }
}
```

### Code Explanation

Even when no ladders are available, each pushed climb is immediately charged to bricks. The subtraction is safe in int because the method stops at the first negative balance.

## 6. Detailed Dry Run

### 6.1 Input

`heights=[4,2,7,6,9,14,12], bricks=5, ladders=1`.

### 6.2 Initial State

Start at index 0, heap empty, five bricks.

### 6.3 Execution Trace

| Move | Difference | Brick payment | Ladder heap | Bricks left |
| --- | --- | --- | --- | --- |
| 0→1 | −2 | 0 | [] | 5 |
| 1→2 | 5 | 0 | [5] | 5 |
| 2→3 | −1 | 0 | [5] | 5 |
| 3→4 | 3 | 3 | [5] | 2 |
| 4→5 | 5 | 5 | [5] | −3 |

### 6.4 Final State and Output

Return 4. The prefix through building 5 requires eight bricks even with the ladder applied optimally.

## 7. Correctness Reasoning

A ladder on a smaller climb than one paid in bricks can be exchanged to reduce brick use, so an optimal prefix allocation covers its largest L climbs. Inserting a new climb and dropping the smallest among L+1 candidates maintains that largest-climb set, and the brick deductions account for all other climbs. A negative balance proves the first failed prefix is infeasible. A nonnegative balance witnesses a feasible prefix allocation.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Single building | `[9],0,0` | `0` | No steps. |
| No ladders | `[1,4,8],3,0` | `1` | Every uphill move paid with bricks. |
| Descending | `[5,4,4],0,0` | `2` | No resource required. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Use limited flat-cost passes on the moves with the greatest varying cost.

### 9.2 Problem-Solving Mental Model

Compare an allocation using a pass on a small move with swapping it to a larger one.

### 9.3 Key Insight to Remember

The top L climbs minimize the total paid in bricks for every prefix.

### 9.4 Common Mistakes and Pitfalls

Heap size may briefly be L+1, and failure returns the origin, not the unaffordable destination.

### 9.5 Interviewer Expectations

Explain the greedy exchange and why online reassignment is valid.

### 9.6 Pattern Transfer

Kth Largest Element in a Stream (703) maintains the largest k items using the same bounded heap principle.

### 9.7 Memory Hook

Ladder the largest climbs, brick the heap minimum when over budget.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(n log(L+2)).** With n heights and L ladders, each positive climb enters and may leave a heap of size at most min(n,L+1). Nonpositive steps cost constant time.

### 10.2 Space Complexity

**O(min(n,L+1)) auxiliary.** The heap stores only current ladder candidates and one transient climb. **O(1) output.** Return a building index.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(n log(L+2)) | With n heights and L ladders, each positive climb enters and may leave a heap of size at most min(n,L+1). Nonpositive steps cost constant time. |
| Auxiliary Space | O(min(n,L+1)) | The heap stores only current ladder candidates and one transient climb. |
| Output Space | O(1) | Return a building index. |

## 11. Quick Revision Notes

- Pattern is greedy allocation with a min-heap.
- Nonpositive differences cost nothing.
- Time O(n log(L+2)). Auxiliary space O(min(n,L+1)).
- Ladder the largest climbs, brick the heap minimum when over budget.

## 12. References

- [LeetCode 1642 — Furthest Building You Can Reach](https://leetcode.com/problems/furthest-building-you-can-reach/description/)
