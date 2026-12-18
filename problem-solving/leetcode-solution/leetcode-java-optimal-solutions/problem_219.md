# LeetCode 219 — Contains Duplicate II

## 1. Problem Statement

Return whether two distinct positions in `nums` contain the same value and are at most k indices apart. The input array is unchanged.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 219 |
| Difficulty | Easy |
| Primary Pattern | Sliding Window |
| Supporting Patterns | Hashing |
| Data Structures | HashSet |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/contains-duplicate-ii/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `nums=[1,2,3,1], k=3` | `true` | The equal ones are exactly three indices apart. |
| `nums=[1,2,3,1,2,3], k=2` | `false` | Every repeated value has a gap of three. |

### Constraints

- `1 ≤ nums.length ≤ 100,000`, `−10⁹ ≤ nums[i] ≤ 10⁹`, and `0 ≤ k ≤ 100,000`.
- The broad value domain favors a hash set over direct addressing.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

At index i, only the previous k positions can pair with it. Store those active values and discard an index as soon as it becomes too old.

### 2.2 Pattern Recognition

The distance bound refers to indices, creating a moving fixed window. Equal-value existence calls for fast membership.

### 2.3 Optimal Strategy

For each new index, remove the element that has moved outside the window and attempt to insert the new value. A failed insertion proves a duplicate within range.

### 2.4 Why This Approach?

The state size depends on k, even when the array contains many distinct values. The algorithm returns on the first within-window duplicate, so the stored window can be represented by unique values up to that point.

## 3. Interview Explanation

I would process the array left to right and only store values whose indices can still match the current one. At position i, those are the previous k positions. I remove the value at i minus k minus one when that index exists, then I try adding the current value to a set. If it is already present, it came from a distinct index within the allowed distance, so I return true. If the add succeeds, the window is ready for the next step. When the set method removes a value, I know there is only one copy in the active window, since a second copy would already have produced an answer. When k is zero, two distinct positions cannot qualify. The scan costs expected linear time and the set size is bounded by the window.

## 4. Step-by-Step Algorithm

1. Return false immediately for k zero.
2. For every index i, remove `nums[i-k-1]` when i is greater than k.
3. Add `nums[i]` to the set. Return true if it was already present.
4. Return false after the full traversal if no insertion reported a duplicate.

## 5. Optimal Java Solution

```java
import java.util.HashSet;
import java.util.Set;

class Solution {
    public boolean containsNearbyDuplicate(int[] nums, int k) {
        if (k == 0) {
            return false;
        }
        Set<Integer> recent = new HashSet<>();
        for (int i = 0; i < nums.length; i++) {
            if (i > k) {
                recent.remove(nums[i - k - 1]);
            }
            if (!recent.add(nums[i])) {
                return true;
            }
        }
        return false;
    }
}
```

### Code Explanation

`add` combines membership testing and insertion. Evicting first makes distance k inclusive while rejecting an old copy at distance k+1.

## 6. Detailed Dry Run

### 6.1 Input

`nums=[1,2,3,1,2,2], k=2`.

### 6.2 Initial State

The hash set is empty.

### 6.3 Execution Trace

| Index | Evicted value | Incoming | Set after attempted insertion |
| --- | --- | --- | --- |
| 0 | None | 1 | {1} |
| 1 | None | 2 | {1,2} |
| 2 | None | 3 | {1,2,3} |
| 3 | 1 | 1 | {1,2,3} |
| 4 | 2 | 2 | {1,2,3} |
| 5 | 3 | 2 | {1,2}, duplicate detected |

### 6.4 Final State and Output

Return true because positions 4 and 5 contain 2.

## 7. Correctness Reasoning

Before insertion at i, eviction leaves exactly the values at indices from max(0,i−k) through i−1. They are distinct if execution has reached this point. A failed insertion is exactly a match with one of those indices. A successful insertion maintains the active set for the next iteration. Every possible pair is checked when its later index is processed.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Window zero | `[1,1], 0` | `false` | Distinct positions cannot qualify. |
| Exactly k apart | `[1,2,1], 2` | `true` | Inclusive bound. |
| Just outside | `[1,2,1], 1` | `false` | Eviction must happen first. |
| Negative repeated value | `[-3,-3], 1` | `true` | Full integer values are keys. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Nearby equality inside an index radius suggests a membership window.

### 9.2 Problem-Solving Mental Model

At i list exactly which earlier indices are eligible, then evict the first index that falls outside that range.

### 9.3 Key Insight to Remember

A matching value matters only while its index remains within the previous k positions.

### 9.4 Common Mistakes and Pitfalls

Evict before checking membership. Distinguish k from window size k+1 after insertion.

### 9.5 Interviewer Expectations

Prove the window invariant and justify a set without a separate count of duplicates.

### 9.6 Pattern Transfer

Contains Duplicate (217) removes the distance restriction, turning the same equality check into a whole-prefix test.

### 9.7 Memory Hook

Evict the stale index, then check the new value.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(n) expected.** For n values, each is inserted once and leaves the window at most once. This uses expected constant-time hashing with amortized resizing. A conservative bound without assumptions on the set operations is O(n min(n,k)) when k > 0.

### 10.2 Space Complexity

**O(min(n,k+1)) auxiliary.** The set contains only relevant recent values plus the current value. **O(1) output.** Return a boolean.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(n) expected | For n values, each is inserted once and leaves the window at most once. This uses expected constant-time hashing with amortized resizing. A conservative bound without assumptions on the set operations is O(n min(n,k)) when k > 0. |
| Auxiliary Space | O(min(n,k+1)) | The set contains only relevant recent values plus the current value. |
| Output Space | O(1) | Return a boolean. |

## 11. Quick Revision Notes

- Pattern: sliding hash set.
- Before checking i, active indices are max(0,i−k) through i−1.
- k=0 fails immediately.
- Bounds: expected O(n) time and O(min(n,k+1)) space.
- Hook: evict first, then test.
- Time O(n) expected. Auxiliary space O(min(n,k+1)).
- Evict the stale index, then check the new value.

## 12. References

- [LeetCode 219 — Contains Duplicate II](https://leetcode.com/problems/contains-duplicate-ii/description/)
