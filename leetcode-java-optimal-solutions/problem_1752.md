# LeetCode 1752 — Check if Array Is Sorted and Rotated

## 1. Problem Statement

Return whether the input is a rotation of some nondecreasing array. A rotation by zero positions is allowed, and duplicate values may occur. Preserve the input.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 1752 |
| Difficulty | Easy |
| Primary Pattern | Arrays and Strings |
| Supporting Patterns | Circular invariant |
| Data Structures | Descent counter |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/check-if-array-is-sorted-and-rotated/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `[3,4,5,1,2]` | `true` | Cut between 5 and 1 to restore increasing order. |
| `[2,1,3,4]` | `false` | There are two circular strict descents. |

### Constraints

- `1 ≤ nums.length ≤ 100`. Each value is between 1 and 100.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

A circular view removes the significance of the starting index. A rotated nondecreasing sequence has at most one descending circular edge, where the maximum connects to the minimum.

### 2.2 Pattern Recognition

Rotation questions are often simpler when including the last-to-first edge and measuring invariant breaks.

### 2.3 Optimal Strategy

Count strict descents between every neighboring pair around the circle. Return false upon finding two, otherwise true.

### 2.4 Why This Approach?

Each possible rotation can hide only one edge by cutting the circle. Every other edge must be nondecreasing, so the descent count exactly captures feasibility.

## 3. Interview Explanation

I would treat the array as circular, including the comparison from the last value back to the first. If the array comes from a nondecreasing order, the only possible strict decrease is where its largest values wrap back to its smallest ones. That gives at most one circular descent. Conversely, if I find exactly one descent, I can start just after it and every remaining consecutive pair is nondecreasing. If there are no descents, any cut works. I therefore scan each circular adjacent pair, count only strict decreases, and return false as soon as there are two. Equal values never count as drops. This uses O(n) time and constant extra space.

## 4. Step-by-Step Algorithm

1. Initialize the descent counter to zero.
2. For every index i, compare nums[i] with nums[(i+1) mod n].
3. On a strict decrease increment the counter and return false if it reaches two.
4. Return true when the scan finishes.

## 5. Optimal Java Solution

```java
class Solution {
    public boolean check(int[] nums) {
        int drops = 0;
        for (int i = 0; i < nums.length; i++) {
            if (nums[i] > nums[(i + 1) % nums.length] && ++drops == 2) {
                return false;
            }
        }
        return true;
    }
}
```

### Code Explanation

Modulo includes the final circular edge, and the strict greater-than comparison treats duplicates as already ordered.

## 6. Detailed Dry Run

### 6.1 Input

`nums=[2,1,3,4]`.

### 6.2 Initial State

Circular descents counted so far is zero.

### 6.3 Execution Trace

| Pair | Is descending? | Count |
| --- | --- | --- |
| 2→1 | Yes | 1 |
| 1→3 | No | 1 |
| 3→4 | No | 1 |
| 4→2 | Yes | 2, return false |

### 6.4 Final State and Output

Return false. No cut can hide both decreases.

## 7. Correctness Reasoning

A rotation preserves all circular neighboring pairs. A nondecreasing linear order has no drops among its internal pairs and can have a drop only on its last-to-first edge. Conversely, removing the one descending edge if present leaves an order of all values whose adjacent pairs never decrease. The count is thus necessary and sufficient.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Already sorted | `[1,2,3]` | `true` | Only the circular wrap descends. |
| All equal | `[2,2,2]` | `true` | Zero descents. |
| Duplicate at rotation | `[2,2,1,2]` | `true` | One strict descent. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Rotation preserves the cycle of comparisons even while shifting the starting point.

### 9.2 Problem-Solving Mental Model

View the linear array as a cut through a cycle and count how many bad edges the cut must remove.

### 9.3 Key Insight to Remember

One cut can eliminate at most one strict drop.

### 9.4 Common Mistakes and Pitfalls

Include the last-to-first comparison and do not count equal values as a drop.

### 9.5 Interviewer Expectations

Prove both directions, especially why the position after a unique drop is valid.

### 9.6 Pattern Transfer

Search in Rotated Sorted Array II (81) relies on the related single-break structure.

### 9.7 Memory Hook

Count strict drops around the whole circle.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(n).** Compare each of n circular adjacent pairs and optionally return early.

### 10.2 Space Complexity

**O(1) auxiliary.** Keep only a counter and index. **O(1) output.** Return a boolean.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(n) | Compare each of n circular adjacent pairs and optionally return early. |
| Auxiliary Space | O(1) | Keep only a counter and index. |
| Output Space | O(1) | Return a boolean. |

## 11. Quick Revision Notes

- Pattern is a circular order invariant.
- At most one adjacent drop is allowed, including wraparound.
- Time O(n). Auxiliary space O(1).
- Count strict drops around the whole circle.

## 12. References

- [LeetCode 1752 — Check if Array Is Sorted and Rotated](https://leetcode.com/problems/check-if-array-is-sorted-and-rotated/description/)
