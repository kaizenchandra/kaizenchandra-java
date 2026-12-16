# LeetCode 605 — Can Place Flowers

## 1. Problem Statement

Given a row of flowerbed plots represented by zeros and ones, decide whether n more flowers can be placed without two flowers in adjacent plots. Existing ones remain planted. This implementation leaves the input array unchanged.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 605 |
| Difficulty | Easy |
| Primary Pattern | Greedy Algorithms |
| Supporting Patterns | Left-to-right scan |
| Data Structures | Previous occupancy flag |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/can-place-flowers/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `flowerbed=[1,0,0,0,1], n=1` | `true` | The center plot is valid. |
| `flowerbed=[1,0,0,0,1], n=2` | `false` | Only one plot is available. |

### Constraints

- `1 ≤ flowerbed.length ≤ 20,000`; elements are 0 or 1 and no initial flowers are adjacent. `0 ≤ n ≤ flowerbed.length`.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

Plant at the earliest eligible plot. If an optimal plan delays to the next plot, moving that flower left cannot block any later placement.

### 2.2 Pattern Recognition

Only neighbors constrain each choice. A one-step exchange shows that the earliest feasible local choice can be used in an optimal plan.

### 2.3 Optimal Strategy

Scan left to right with a flag for whether the preceding position has an original or newly planned flower. For an empty current position, plant in thought when both sides are clear, decrement the goal, and update the flag.

### 2.4 Why This Approach?

The right plot has not been processed yet and can be tested directly. The left flag accounts for virtual placements without writing to the array.

## 3. Interview Explanation

I would scan the flowerbed from left to right and plant whenever the current empty plot has no flower on either side. I track whether the previous plot is occupied, including a flower I just planned. The next plot has not been visited yet, so its original value is enough. Picking the earliest legal position is safe because if an optimal plan places its next flower one slot later, I can move that flower left into the current plot without blocking any later neighbor. If it does not use either plot, I can include the current one. I decrement the number of remaining placements and return true as soon as it reaches zero. This takes linear time, constant extra space, and does not need to alter the given bed.

## 4. Step-by-Step Algorithm

1. Return true immediately when n is zero. Initialize the previous occupancy as false.
2. For each plot, check whether it is empty, the previous one is empty, and the next plot is empty or absent.
3. On a placement mark the current plot as effectively occupied and decrease the remaining count. Return true if it reaches zero.
4. Otherwise use the original occupancy for the next iteration. Return false when the scan ends.

## 5. Optimal Java Solution

```java
class Solution {
    public boolean canPlaceFlowers(int[] flowerbed, int n) {
        if (n == 0) {
            return true;
        }
        boolean previousOccupied = false;
        for (int i = 0; i < flowerbed.length; i++) {
            boolean occupied = flowerbed[i] == 1;
            boolean rightEmpty = i == flowerbed.length - 1 || flowerbed[i + 1] == 0;
            if (!occupied && !previousOccupied && rightEmpty) {
                occupied = true;
                if (--n == 0) {
                    return true;
                }
            }
            previousOccupied = occupied;
        }
        return false;
    }
}
```

### Code Explanation

No virtual right-side placement can exist yet. A boolean set after every iteration supplies the effective occupancy of the next iteration's left neighbor.

## 6. Detailed Dry Run

### 6.1 Input

`flowerbed=[0,0,0,1,0,0,0], n=2`.

### 6.2 Initial State

Previous is empty and two flowers remain.

### 6.3 Execution Trace

| Index | Plot | Previous occupied? | Look right | Action | Remaining |
| --- | --- | --- | --- | --- | --- |
| 0 | 0 | No | Empty | Place | 1 |
| 1 | 0 | Yes | Empty | Skip | 1 |
| 2 | 0 | No | Occupied | Skip | 1 |
| 3 | 1 | No | Empty | Keep original | 1 |
| 4 | 0 | Yes | Empty | Skip | 1 |
| 5 | 0 | No | Empty | Place | 0 |

### 6.4 Final State and Output

Return true. Positions 0 and 5 can be added without violating adjacency.

## 7. Correctness Reasoning

After fixing earlier greedy choices, let i be the first eligible plot. A maximum completion either plants at i, plants at i+1, or omits both. In the second case move the flower at i+1 to i. The left neighbor is clear, and moving left preserves all more distant placements. In the third case adding at i is possible, so an optimum can include it. Therefore each greedy placement is compatible with a maximum completion. The scan cannot miss an eligible plot under the established prefix choices, proving feasibility if and only if the count is reached.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| No requested flowers | `[1],0` | `true` | Already satisfied. |
| Empty singleton | `[0],1` | `true` | Both neighbors absent. |
| Occupied singleton | `[1],1` | `false` | No clear position. |
| Adjacent trial spots | `[0,0,0],2` | `true` | Plant at indices 0 and 2. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Local adjacency restriction and a first-choice exchange suggest one-pass greedy.

### 9.2 Problem-Solving Mental Model

Fix decisions for the prefix, then compare using the earliest legal plot with delaying one slot.

### 9.3 Key Insight to Remember

Planting left-first reserves at least as much space for all later choices.

### 9.4 Common Mistakes and Pitfalls

Track virtual placements in the left flag and accept n zero before scanning.

### 9.5 Interviewer Expectations

Give the exchange argument and handle boundary plots without out-of-bounds access.

### 9.6 Pattern Transfer

House Robber (198) also disallows selecting adjacent positions, but variable rewards prevent this earliest-placement rule.

### 9.7 Memory Hook

Plant at the first clear spot and remember it as occupied.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(m).** Scan at most m plots, with a constant-time eligibility test per plot and early success once enough flowers are placed.

### 10.2 Space Complexity

**O(1) auxiliary.** A boolean tracks the previous plot's effective occupancy. **O(1) output.** Return one boolean.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(m) | Scan at most m plots, with a constant-time eligibility test per plot and early success once enough flowers are placed. |
| Auxiliary Space | O(1) | A boolean tracks the previous plot's effective occupancy. |
| Output Space | O(1) | Return one boolean. |

## 11. Quick Revision Notes

- Pattern: earliest-feasible greedy.
- Previous flag reflects both input and planned flowers.
- A missing neighbor is empty.
- Bounds: O(m) time and O(1) space.
- Hook: plant early and preserve later space.
- Time O(m). Auxiliary space O(1).
- Plant at the first clear spot and remember it as occupied.

## 12. References

- [LeetCode 605 — Can Place Flowers](https://leetcode.com/problems/can-place-flowers/description/)
