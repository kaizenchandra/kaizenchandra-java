# LeetCode 933 — Number of Recent Calls

## 1. Problem Statement

Implement RecentCounter. The constructor starts with no requests. ping(t) adds a request at timestamp t and returns the number of calls whose timestamps lie in the inclusive interval [t−3000,t]. Times in successive calls are strictly increasing.

### Problem Information

| Attribute | Details |
| --- | --- |
| LeetCode Number | 933 |
| Difficulty | Easy |
| Primary Pattern | Sliding Window |
| Supporting Patterns | FIFO queue, data structure design |
| Data Structures | Fixed primitive circular buffer |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/number-of-recent-calls/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| ping sequence [1,100,3001,3002] | [1,2,3,3] | The first request is included at 3001 and expires at 3002. |
| ping sequence [1,10000] | [1,1] | A large jump discards the previous request. |

### Constraints

- 1 ≤ t ≤ 1,000,000,000. Calls use strictly increasing integer t and there are at most 10,000 calls.
- An inclusive interval of width 3000 contains at most 3001 distinct integer timestamps.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

Once a request is too old for today's window, it will never qualify in a later one. Expired requests appear at the front of a chronological queue.

### 2.2 Pattern Recognition

The API maintains an inclusive moving range over a monotone stream. This supports FIFO expiration and a bounded circular buffer.

### 2.3 Optimal Strategy

Before inserting t, drop queued timestamps strictly below t−3000 by moving the head. Write t at the logical tail modulo buffer capacity and return the new size.

### 2.4 Why This Approach?

Removing before insertion keeps the ring within its exact 3001-slot bound. The ring stores only live timestamps and avoids boxing.

## 3. Interview Explanation

I would keep the timestamps inside the current window in a queue because new calls arrive in strictly increasing order. On a ping, I remove timestamps from the front while they are smaller than the current time minus three thousand. Equality stays in the window. Then I append the new time and return the queue size. I can implement the queue as a ring of integers. The interval has at most three thousand and one distinct integer times, so its capacity is fixed. Evicting before appending leaves room for the new timestamp. One call can remove many entries, but each timestamp is inserted and removed at most once across the sequence, so the time per ping is constant amortized.

## 4. Step-by-Step Algorithm

1. Allocate the circular buffer and initialize head and size to zero.
2. Compute the inclusive lower boundary t−3000.
3. Remove front entries while they are strictly below the boundary, wrapping head when needed.
4. Store t at the current logical tail, increment size, and return it.

## 5. Optimal Java Solution

```java
class RecentCounter {
    private static final int WINDOW = 3000;
    private final int[] queue = new int[WINDOW + 1];
    private int head;
    private int size;

    public RecentCounter() {
    }

    public int ping(int t) {
        int oldest = t - WINDOW;
        while (size > 0 && queue[head] < oldest) {
            head = (head + 1) % queue.length;
            size--;
        }
        queue[(head + size) % queue.length] = t;
        return ++size;
    }
}
```

### Code Explanation

The insertion slot is (head+size) modulo capacity. The size disambiguates an empty ring from a full one. Expiration before insertion also avoids overwriting any retained timestamp.

## 6. Detailed Dry Run

### 6.1 Input

ping calls at 1, 100, 3001, and 3002.

### 6.2 Initial State

The buffer is empty with head=0 and size=0.

```mermaid
flowchart LR
    A["Before ping at 3002: 1, 100, 3001"] --> B["Remove 1 because it is below 2"]
    B --> C["Append 3002: 100, 3001, 3002"]
```

### 6.3 Execution Trace

| t | Lower boundary | Removed | Logical buffer after insert | Return |
| --- | --- | --- | --- | --- |
| 1 | −2999 | None | [1] | 1 |
| 100 | −2900 | None | [1,100] | 2 |
| 3001 | 1 | None | [1,100,3001] | 3 |
| 3002 | 2 | 1 | [100,3001,3002] | 3 |

### 6.4 Final State and Output

Return sequence [1,2,3,3].

## 7. Correctness Reasoning

At each call, queued timestamps are chronological and all previously removed timestamps are too old for the current and any later call. The expiration loop therefore discards exactly the earlier timestamps below the new inclusive lower bound, then appends the only new request. All retained times are at most t because input is increasing. The ring preserves FIFO order via its head and size. Before insertion the retained older timestamps lie in [t−3000,t−1], at most 3000 distinct integers, so insertion always fits. The size equals the count required.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| First ping | [1] | [1] | Constructor has no prior requests. |
| Exact boundary | [1,3001] | [1,2] | Equality survives. |
| One beyond | [1,3002] | [1,1] | The earliest exits. |
| Dense stream | Times 1 through 4000 | count at t is min(t,3001) | Full ring wraps safely. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Look for monotone times, inclusive sliding window, and an online count.

### 9.2 Problem-Solving Mental Model

Keep only live events in order and derive the maximum live capacity from time discretization.

### 9.3 Key Insight to Remember

A timestamp exactly 3000 milliseconds old still belongs in the window.

### 9.4 Common Mistakes and Pitfalls

Evict using < instead of ≤, and remove old entries before writing into a full ring.

### 9.5 Interviewer Expectations

State the queue invariant and distinguish amortized operation time from one eviction-heavy call.

### 9.6 Pattern Transfer

A bounded circular queue can also track other strictly ordered events in an integer time window.

### 9.7 Memory Hook

Evict strictly old timestamps, then append the new ping.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(W) construction, O(1) amortized per ping.** W=3001 timestamp slots. An individual ping can evict O(W) old requests, but each timestamp is inserted and removed at most once.

### 10.2 Space Complexity

**O(W) auxiliary.** At most W distinct integer timestamps fit in an inclusive 3000-millisecond range. **O(1) per ping output.** Return the count of timestamps remaining in the window.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
| --- | --- | --- |
| Time Complexity | O(W) construction, O(1) amortized per ping | W=3001 timestamp slots. An individual ping can evict O(W) old requests, but each timestamp is inserted and removed at most once. |
| Auxiliary Space | O(W) | At most W distinct integer timestamps fit in an inclusive 3000-millisecond range. |
| Output Space | O(1) per ping | Return the count of timestamps remaining in the window. |

## 11. Quick Revision Notes

- Pattern: FIFO expiry over a monotone stream.
- The inclusive interval can hold exactly 3001 unique milliseconds.
- Use head and size to manage ring positions.
- O(W) construction, O(1) amortized per ping time, O(W) auxiliary space.
- Evict strictly old timestamps, then append the new ping.

## 12. References

- [LeetCode 933 — Number of Recent Calls](https://leetcode.com/problems/number-of-recent-calls/description/)
