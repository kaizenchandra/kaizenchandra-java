# LeetCode 403 — Frog Jump

## 1. Problem Statement

A frog starts at the stone at coordinate zero and must land on stones while moving forward. Its first jump must be one unit. After a jump of length k, its next positive jump must have length k−1, k, or k+1. Decide whether the frog can reach the final stone. The coordinates remain unchanged.

### Problem Information

| Attribute | Details |
| --- | --- |
| LeetCode Number | 403 |
| Difficulty | Hard |
| Primary Pattern | Dynamic Programming |
| Supporting Patterns | Reachability by previous jump length |
| Data Structures | Triangular boolean state table |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/frog-jump/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| [0,1,3,5,6,8,12,17] | true | Jump lengths 1,2,2,3,4,5 give a valid crossing. |
| [0,1,2,3,4,8,9,11] | false | No reachable previous length permits the jump across the gap after 4. |

### Constraints

- 2 ≤ stones.length ≤ 2000, stones[0]=0, and coordinates are strictly increasing in [0,2³¹−1].
- At index i the arrival jump cannot exceed i, because it grows by at most one per jump.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

A stone can be reachable with several last jump lengths. Those histories cannot be merged by position alone because their future allowed lengths differ.

### 2.2 Pattern Recognition

A directed path moves to increasing indices with a small amount of history affecting its next step. Use a DAG DP keyed by destination and previous jump length.

### 2.3 Optimal Strategy

For each arrival index i, scan earlier stones j backward. The only possible jump from j to i is their coordinate difference. If this exceeds j+1, stop scanning earlier predecessors. Otherwise test whether j was reachable with a compatible previous jump and mark the arrival state. Start with length zero at stone 0.

### 2.4 Why This Approach?

Differences determine the new jump directly. The per-index length bound cuts states and eliminates the need for coordinate arithmetic that might overflow when adding a jump to a position.

## 3. Interview Explanation

I would store reachability by both stone index and the length of the jump that got there. For any predecessor j and destination i, the distance between their coordinates tells me the required next jump. The transition is possible if j was reached with a jump one smaller, equal, or one larger than that distance. I process destination indices in increasing order because jumps always go forward. I seed the zero stone with a previous length of zero, which permits only a positive jump of one. I also know the next jump from index j cannot exceed j plus one. When I scan predecessors backward, their gaps grow and this bound shrinks, so I can stop at the first violation. This uses quadratic worst-case time and space.

## 4. Step-by-Step Algorithm

1. Allocate one reachability row per stone, with room for jump lengths up through its index.
2. Set the starting state's length zero to reachable.
3. For each later stone, inspect predecessor indices backward and calculate the gap.
4. Break when the gap exceeds predecessor index plus one.
5. Check the three compatible arrival lengths within bounds and mark the destination gap when possible.
6. Return true when the final stone receives a valid state or false after all pairs.

## 5. Optimal Java Solution

```java
class Solution {
    public boolean canCross(int[] stones) {
        int n = stones.length;
        boolean[][] reachable = new boolean[n][];
        for (int i = 0; i < n; i++) {
            reachable[i] = new boolean[i + 2];
        }
        reachable[0][0] = true;
        for (int i = 1; i < n; i++) {
            for (int j = i - 1; j >= 0; j--) {
                int jump = stones[i] - stones[j];
                if (jump > j + 1) {
                    break;
                }
                boolean[] previous = reachable[j];
                if (previous[jump - 1] || previous[jump]
                        || (jump + 1 < previous.length && previous[jump + 1])) {
                    if (i == n - 1) {
                        return true;
                    }
                    reachable[i][jump] = true;
                }
            }
        }
        return false;
    }
}
```

### Code Explanation

Each row has one extra slot beyond its maximum reachable length so that unachievable boundary accesses can be tested consistently. The gap uses subtraction of nonnegative increasing int coordinates, so it fits int.

## 6. Detailed Dry Run

### 6.1 Input

stones = [0,1,3,5,6,8,12,17].

### 6.2 Initial State

Only (stone 0, last jump 0) is reachable.

### 6.3 Execution Trace

| Destination coordinate | Reachable arrival lengths | One contributing predecessor for each |
| --- | --- | --- |
| 1 | {1} | 0 with previous 0 |
| 3 | {2} | 1 with previous 1 |
| 5 | {2} | 3 with previous 2 |
| 6 | {1,3} | 5 with previous 2, and 3 with previous 2 |
| 8 | {2,3} | 6 with previous 1, and 5 with previous 2 |
| 12 | {4} | 8 with previous 3 |
| 17 | Candidate 5 succeeds | 12 with previous 4 |

### 6.4 Final State and Output

Return true after finding jump 5 into coordinate 17.

## 7. Correctness Reasoning

Each forward move increases the index at least one, so a path to j contains at most j jumps. Starting at length one and increasing by at most one each time bounds its last length by j. Thus gaps larger than j+1 cannot be used, and earlier j only tighten the bound and increase the gap. Every possible transition between stones has its gap uniquely determined and is legal precisely when one of the three checked predecessor states exists. With the zero-length initial state, the only positive legal first jump is one. Induction in index order therefore proves the table exact. Any reachable state at the last stone certifies a crossing.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Minimum crossing | [0,1] | true | First jump is legal. |
| Missing first landing | [0,2] | false | First jump cannot be two. |
| Huge gap | [0,1,2147483647] | false | Coordinate difference remains safe. |
| Several histories | [0,1,3,5,6,8,12,17] | true | The same stone may support multiple last jumps. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Look for forward progress and a next step constrained by the immediately previous step.

### 9.2 Problem-Solving Mental Model

Include precisely the previous-step information required by future reachability, then order states by forward position.

### 9.3 Key Insight to Remember

A predecessor and destination determine the new last jump exactly.

### 9.4 Common Mistakes and Pitfalls

Skip zero-length moves, enforce the first jump, and check jump+1 against the predecessor row length.

### 9.5 Interviewer Expectations

Define the state and prove the backwards predecessor cutoff.

### 9.6 Pattern Transfer

The same position-plus-last-move state works on other acyclic paths with acceleration or step-size restrictions.

### 9.7 Memory Hook

Remember how far you jumped to each stone.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(n²) worst case.** Initialize O(n²) states and test at most n(n−1)/2 predecessor pairs. Each pair checks at most three previous jump lengths.

### 10.2 Space Complexity

**O(n²) auxiliary.** Row i has i+2 possible jump indices, including the initial sentinel state. **O(1) output.** Return whether the last stone is reachable.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
| --- | --- | --- |
| Time Complexity | O(n²) worst case | Initialize O(n²) states and test at most n(n−1)/2 predecessor pairs. Each pair checks at most three previous jump lengths. |
| Auxiliary Space | O(n²) | Row i has i+2 possible jump indices, including the initial sentinel state. |
| Output Space | O(1) | Return whether the last stone is reachable. |

## 11. Quick Revision Notes

- Pattern: forward-index DP with previous jump length.
- A gap above j+1 rules out this and earlier predecessors.
- Use a length-zero start to force the first jump to one.
- O(n²) worst case time, O(n²) auxiliary space.
- Remember how far you jumped to each stone.

## 12. References

- [LeetCode 403 — Frog Jump](https://leetcode.com/problems/frog-jump/description/)
