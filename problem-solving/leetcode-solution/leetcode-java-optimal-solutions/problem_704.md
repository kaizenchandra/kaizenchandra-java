# LeetCode 704 — Binary Search

## 1. Problem Statement

Given an ascending integer array with unique elements and a target, return its zero-based position if it occurs. Return −1 otherwise. The required time complexity is logarithmic and the input is unchanged.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 704 |
| Difficulty | Easy |
| Primary Pattern | Binary Search |
| Supporting Patterns | Ordered array lookup |
| Data Structures | Scalar index bounds |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/binary-search/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `nums=[-1,0,3,5,9,12], target=9` | `4` | The value 9 is at index 4. |
| `nums=[-1,0,3,5,9,12], target=2` | `-1` | The value does not appear. |

### Constraints

- `1 ≤ nums.length ≤ 10,000`. Values and target are strictly between −10,000 and 10,000.
- All values are unique and sorted in ascending order.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

Comparing with a midpoint rules out all positions on one side and the midpoint itself when the value differs.

### 2.2 Pattern Recognition

A sorted array, random indexing, and a lookup target indicate binary search.

### 2.3 Optimal Strategy

Use an inclusive search interval. Return on equality, otherwise move the lower or upper bound past the midpoint according to the comparison.

### 2.4 Why This Approach?

A halved interval reaches a singleton or empties quickly. Iteration avoids any recursion stack.

## 3. Interview Explanation

I would use binary search and maintain an inclusive interval containing the target index if it exists. Initially that interval is the entire array. I compare the target with the midpoint value. If the midpoint is smaller, sorted order guarantees that no position at or to the left of it can match, so I move the lower bound to midpoint plus one. If the midpoint is larger, I move the upper bound to midpoint minus one. If they are equal, I can return that index immediately. The loop runs while the interval contains at least one candidate. If it becomes empty, the target is absent. The midpoint uses the difference between bounds and each comparison cuts away about half of the remaining positions. That gives logarithmic time and constant auxiliary space.

## 4. Step-by-Step Algorithm

1. Initialize low at zero and high at the last valid index.
2. While low is at most high, find the midpoint without adding the endpoints.
3. Return the midpoint for equality. Otherwise replace low with mid+1 for a smaller midpoint value, or high with mid−1 for a larger one.
4. Return −1 when the interval becomes empty.

## 5. Optimal Java Solution

```java
class Solution {
    public int search(int[] nums, int target) {
        int low = 0;
        int high = nums.length - 1;
        while (low <= high) {
            int mid = low + (high - low) / 2;
            if (nums[mid] == target) {
                return mid;
            }
            if (nums[mid] < target) {
                low = mid + 1;
            } else {
                high = mid - 1;
            }
        }
        return -1;
    }
}
```

### Code Explanation

`low <= high` checks singleton intervals. Both unsuccessful branches discard mid because it was just compared and cannot match.

## 6. Detailed Dry Run

### 6.1 Input

`nums=[-1,0,3,5,9,12], target=5`.

### 6.2 Initial State

Search range is `[0,5]`.

### 6.3 Execution Trace

| Low | High | Mid | Value | Action |
| --- | --- | --- | --- | --- |
| 0 | 5 | 2 | 3 | Keep [3,5] |
| 3 | 5 | 4 | 9 | Keep [3,3] |
| 3 | 3 | 3 | 5 | Return 3 |

### 6.4 Final State and Output

Return index 3.

## 7. Correctness Reasoning

Initially the possible target index lies in the whole range. A midpoint less than target excludes every position through mid; a midpoint greater than target excludes every position from mid onward. Therefore a present target remains inside after each unsuccessful comparison. Every bound move shrinks the range, so either equality proves the answer or the final empty interval proves absence.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Single match | `[2], 2` | `0` | Must inspect singleton. |
| Single miss | `[2], 1` | `-1` | Correct exhaustion. |
| Upper endpoint | `[-2,0,2], 2` | `2` | Keep last remaining candidate. |
| Between keys | `[1,3], 2` | `-1` | The bounds can cross. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Random access plus global sorted order lets a comparison eliminate many candidates.

### 9.2 Problem-Solving Mental Model

Choose inclusive bounds and account for exactly which indices become impossible after each comparison.

### 9.3 Key Insight to Remember

Every unsuccessful midpoint is excluded from the next interval.

### 9.4 Common Mistakes and Pitfalls

Use low <= high for inclusive search and avoid mid as an unchanged endpoint after a miss.

### 9.5 Interviewer Expectations

Demonstrate a singleton and a missing key, and justify time from the halving argument.

### 9.6 Pattern Transfer

Search Insert Position (35) adapts binary search to return a boundary when equality is absent.

### 9.7 Memory Hook

Keep only the side that can still contain the target.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(log(n+1)).** The candidate interval for n values shrinks to at most about half after each failed comparison. Ordered comparison search requires logarithmic comparisons in the worst case.

### 10.2 Space Complexity

**O(1) auxiliary.** Only index bounds and a midpoint are kept. **O(1) output.** Return an index or −1.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(log(n+1)) | The candidate interval for n values shrinks to at most about half after each failed comparison. Ordered comparison search requires logarithmic comparisons in the worst case. |
| Auxiliary Space | O(1) | Only index bounds and a midpoint are kept. |
| Output Space | O(1) | Return an index or −1. |

## 11. Quick Revision Notes

- Pattern: iterative exact binary search.
- Inclusive candidate range; compare singleton ranges.
- Move both bounds past tested midpoints.
- Bounds: O(log(n+1)) time and O(1) space.
- Hook: a miss cuts out half.
- Time O(log(n+1)). Auxiliary space O(1).
- Keep only the side that can still contain the target.

## 12. References

- [LeetCode 704 — Binary Search](https://leetcode.com/problems/binary-search/description/)
