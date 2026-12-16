# LeetCode 239 — Sliding Window Maximum

## 1. Problem Statement

Return the maximum value for every consecutive length-k window of the input array, ordered by each window's starting position. The input remains unchanged.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 239 |
| Difficulty | Hard |
| Primary Pattern | Monotonic Queue |
| Supporting Patterns | Sliding Window |
| Data Structures | Circular primitive deque of indices |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/sliding-window-maximum/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `[1,3,-1,-3,5,3,6,7], k=3` | `[3,3,5,5,6,7]` | The result records the maximum of each complete window. |
| `[4,-2], k=1` | `[4,-2]` | Each cell is its own window. |

### Constraints

- `1 <= nums.length <= 100,000`, `-10,000 <= nums[i] <= 10,000`, and `1 <= k <= nums.length`.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

A newer value that is at least as large as an older value dominates it for all windows where both could matter, and the newer one remains in the window longer.

### 2.2 Pattern Recognition

Sliding extrema require deleting expired entries and quickly retrieving the largest current one. A deque can hold only the candidates that have not been dominated by a later value.

### 2.3 Optimal Strategy

Store unexpired indices in increasing index order and decreasing value order. Expire the front, drop dominated indices from the back, and append the incoming index. The front gives each complete window's maximum.

### 2.4 Why This Approach?

Every index enters once and can leave only once. A circular int buffer stores the active candidates without boxing and uses only k slots.

## 3. Interview Explanation

I'll maintain candidates for the maximum in a deque. The indices increase from front to back, and the values decrease. When a new right endpoint arrives, I first remove an expired front index if needed. Then I remove smaller or equal values from the back. The new value is at least as large and will expire later, so the removed ones will never become useful again. I add the new index, and the front now gives the maximum of the current window once it's full. Removing dominated values can use several deque operations in one step, but each index is inserted and removed at most once over the entire scan. That gives linear time and a deque with at most k entries.

## 4. Step-by-Step Algorithm

1. Allocate the result and a k-slot ring with head and size zero.
2. For each right index, expire the front if it is at most `right-k`.
3. While the deque is nonempty and its back value is at most the incoming value, decrease the deque size.
4. Append right at `(head+size) % k` and increment the size.
5. For each complete window, record the value at the deque front in its result slot.

## 5. Optimal Java Solution

```java
class Solution {
    public int[] maxSlidingWindow(int[] nums, int k) {
        int[] result = new int[nums.length - k + 1];
        int[] deque = new int[k];
        int head = 0;
        int size = 0;

        for (int right = 0; right < nums.length; right++) {
            if (size > 0 && deque[head] <= right - k) {
                head = (head + 1) % k;
                size--;
            }
            while (size > 0 && nums[deque[(head + size - 1) % k]] <= nums[right]) {
                size--;
            }
            deque[(head + size) % k] = right;
            size++;

            if (right >= k - 1) {
                result[right - k + 1] = nums[deque[head]];
            }
        }
        return result;
    }
}
```

### Code Explanation

A single front can expire per iteration because the window start advances by one. The deque's last live index sits at `(head+size-1) % k`. Removing from the back only changes size.

## 6. Detailed Dry Run

### 6.1 Input

`nums = [1,3,-1,-3,5,3,6,7], k = 3`.

### 6.2 Initial State

Deque empty, result has six slots.

### 6.3 Execution Trace

| Right, value | Expire | Pop dominated indices | Deque after | Recorded maximum |
| --- | --- | --- | --- | --- |
| 0, 1 | — | — | `[0]` | — |
| 1, 3 | — | 0 | `[1]` | — |
| 2, -1 | — | — | `[1,2]` | 3 |
| 3, -3 | — | — | `[1,2,3]` | 3 |
| 4, 5 | 1 | 3,2 | `[4]` | 5 |
| 5, 3 | — | — | `[4,5]` | 5 |
| 6, 6 | — | 5,4 | `[6]` | 6 |
| 7, 7 | — | 6 | `[7]` | 7 |

### 6.4 Final State and Output

Return `[3,3,5,5,6,7]`.

## 7. Correctness Reasoning

The deque contains live, undominated candidates in increasing index and decreasing value order. An expired index cannot help any future window. If a later live value is at least an earlier candidate, each future window containing the earlier candidate and the new value may use the newer one, and the newer one cannot expire sooner. Thus dropping the earlier one cannot lose a maximum. After inserting the incoming index, every index not in the deque is expired or dominated by a remaining candidate, so the largest live value is the front.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| One-element windows | `[4,-2],1` | `[4,-2]` | The preceding index expires immediately. |
| One full window | `[-3,-2,-5],3` | `[-2]` | Emit only after filling. |
| Equal maxima | `[5,5,4],2` | `[5,5]` | Equal older index can be removed. |
| Decreasing | `[4,3,2,1],3` | `[4,3]` | Queue reaches window capacity. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Consecutive windows reuse almost all elements, and only the maximum is queried.

### 9.2 Problem-Solving Mental Model

Ask which old indices can be removed permanently because a newer value dominates them.

### 9.3 Key Insight to Remember

Newer and no smaller means permanently better for future windows.

### 9.4 Common Mistakes and Pitfalls

Storing values alone obscures expiration at duplicate maxima. Appending before expiring can overflow a k-slot ring.

### 9.5 Interviewer Expectations

Prove dominance, expiration correctness, and aggregate rather than per-iteration constant cost.

### 9.6 Pattern Transfer

The same deque construction finds sliding minima when comparisons are reversed.

### 9.7 Memory Hook

Expire the front, prune the back, read the new front.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**Θ(n) worst case.** Each of n indices is pushed once and removed at most once, so all deque work is linear in aggregate. Individual iterations can pop up to k entries.

### 10.2 Space Complexity

**O(k) auxiliary.** At most k surviving indices fit in the circular deque. **Θ(n − k + 1) output.** One maximum per complete window.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | Θ(n) worst case | Each of n indices is pushed once and removed at most once, so all deque work is linear in aggregate. Individual iterations can pop up to k entries. |
| Auxiliary Space | O(k) | At most k surviving indices fit in the circular deque. |
| Output Space | Θ(n − k + 1) | One maximum per complete window. |

## 11. Quick Revision Notes

- Pattern and state — monotone deque of live indices.
- Invariant — increasing positions, decreasing values.
- Boundary — output starts at right = k−1.
- Pitfall — expire before appending into the fixed-capacity ring.
- Time Θ(n) worst case. Auxiliary space O(k).
- Expire the front, prune the back, read the new front.

## 12. References

- [LeetCode 239 — Sliding Window Maximum](https://leetcode.com/problems/sliding-window-maximum/description/)
