# LeetCode 55 — Jump Game

## 1. Problem Statement

Start at index zero of a nonempty array. The value at an index gives the largest number of positions you may jump forward from it. Return whether the last index can be reached. The input is preserved.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 55 |
| Difficulty | Medium |
| Primary Pattern | Greedy Algorithms |
| Supporting Patterns | Reachability frontier |
| Data Structures | Integer array and scalar state |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/jump-game/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `[2,3,1,1,4]` | `true` | Jump to index 1, then to the last index. |
| `[3,2,1,0,4]` | `false` | No reachable index can jump beyond 3. |

### Constraints

- `1 <= nums.length <= 10,000`, and `0 <= nums[i] <= 100,000`.
- An index plus one jump value fits in an int.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

A reachable position with maximum jump j makes every following position up to j steps away reachable. The union of reachable positions thus has no gap before its farthest endpoint.

### 2.2 Pattern Recognition

The task asks only whether the destination is reachable, and any shorter legal jump may be chosen. A contiguous reachable prefix can be summarized by one number instead of exploring choices.

### 2.3 Optimal Strategy

Scan the array forward with a farthest reachable bound. If the next index is beyond it, stop with failure. For a reachable index, extend the bound and return success when it covers the end.

### 2.4 Why This Approach?

A large jump only extends the reachable prefix; it does not commit to a landing position. Evaluating each reachable start once suffices.

## 3. Interview Explanation

I need to decide whether the end is reachable, so I'll track the farthest index I can certify instead of choosing a concrete sequence of jumps. From a reachable index, I can land at any distance up to its limit. That means any new reach extends a contiguous prefix. I'll scan indices in order. If I get to an index past the farthest reachable point, I can't use its jump, and no earlier index can bridge the gap. Otherwise I update the farthest point with the current index plus its jump length. I can return true as soon as that point reaches or passes the end. This is a single forward scan with constant auxiliary space.

## 4. Step-by-Step Algorithm

1. Initialize the farthest reachable index to zero and save the last index.
2. At each index, return false if it is farther than the known reachable bound.
3. Update the bound with the larger of its current value and the current index plus its jump.
4. Return true when the bound reaches the last index. Continue otherwise.

## 5. Optimal Java Solution

```java
class Solution {
    public boolean canJump(int[] nums) {
        int farthest = 0;
        int last = nums.length - 1;
        for (int i = 0; i < nums.length; i++) {
            if (i > farthest) {
                return false;
            }
            farthest = Math.max(farthest, i + nums[i]);
            if (farthest >= last) {
                return true;
            }
        }
        return false;
    }
}
```

### Code Explanation

The bounds check occurs before reading the current jump as a reachable option. The early success handles a single-element input immediately.

## 6. Detailed Dry Run

### 6.1 Input

`nums = [3,2,1,0,4]`.

### 6.2 Initial State

Farthest 0, last index 4.

### 6.3 Execution Trace

| Index | Jump | Candidate reach | Farthest after | Decision |
| --- | --- | --- | --- | --- |
| 0 | 3 | 3 | 3 | Continue. |
| 1 | 2 | 3 | 3 | Continue. |
| 2 | 1 | 3 | 3 | Continue. |
| 3 | 0 | 3 | 3 | Continue. |
| 4 | Not considered | — | 3 | Return false. |

### 6.4 Final State and Output

Return false because every position through index 3 has been tried and none reaches index 4.

## 7. Correctness Reasoning

Before an iteration the bound is the farthest position reachable using jumps from processed indices, together with the original position zero. All positions up to that bound are reachable because allowed forward lengths form consecutive intervals whose start is reachable. Processing a reachable index extends the bound exactly by its outgoing reach if farther. If the next index exceeds the bound, no unprocessed index can be reached from the processed prefix, so the end cannot be reached. If the bound reaches the last position, the prefix property certifies success.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Already at end | `[0]` | `true` | No jump is required. |
| Blocked at start | `[0,1]` | `false` | The unreachable index's jump is ignored. |
| Jump over zero | `[2,0,0]` | `true` | A zero can be bypassed. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Every jump length from one up to the maximum is an option, giving a contiguous reachable region.

### 9.2 Problem-Solving Mental Model

Track the set of possible landings by its farthest endpoint instead of simulating one route.

### 9.3 Key Insight to Remember

A gap beyond the reachable prefix cannot be repaired by jumps from unreachable indices.

### 9.4 Common Mistakes and Pitfalls

Updating reach from an unreachable index creates false success. Jumping greedily to the farthest immediate landing can miss a better intermediate launch point.

### 9.5 Interviewer Expectations

Explain the contiguous-prefix invariant and why reaching beyond the end implies the exact final position is reachable.

### 9.6 Pattern Transfer

Jump Game II uses contiguous reach layers to count the fewest jumps. This version needs only one bound to answer existence.

### 9.7 Memory Hook

Expand the reachable prefix until you hit a gap or the end.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(n) worst case.** Visit at most n indices in one forward pass and stop as soon as the answer is certified.

### 10.2 Space Complexity

**O(1) auxiliary.** Store the farthest reachable index and loop state. **O(1) output.** Return a boolean.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(n) worst case | Visit at most n indices in one forward pass and stop as soon as the answer is certified. |
| Auxiliary Space | O(1) | Store the farthest reachable index and loop state. |
| Output Space | O(1) | Return a boolean. |

## 11. Quick Revision Notes

- Pattern and state — farthest reachable index.
- Invariant — every scanned reachable index may extend a gap-free prefix.
- Boundary — a length-one array already succeeds.
- Pitfall — reject an unreachable index before evaluating its jump.
- Time O(n) worst case. Auxiliary space O(1).
- Expand the reachable prefix until you hit a gap or the end.

## 12. References

- [LeetCode 55 — Jump Game](https://leetcode.com/problems/jump-game/description/)
