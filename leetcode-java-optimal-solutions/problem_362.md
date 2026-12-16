# LeetCode 362 — Design Hit Counter

## 1. Problem Statement

Implement HitCounter with hit(timestamp) to record one event and getHits(timestamp) to count all recorded events in the last 300 seconds, including the query second. An event at timestamp t−300 is already outside the window at time t. Calls arrive in nondecreasing timestamp order, and several hits can occur in the same second.

### Problem Information

| Attribute | Details |
| --- | --- |
| LeetCode Number | 362 |
| Difficulty | Medium |
| Primary Pattern | Data Structure Design |
| Supporting Patterns | Sliding window, aggregated FIFO |
| Data Structures | Two primitive circular arrays |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/design-hit-counter/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| hit(1), hit(1), hit(300), getHits(300), getHits(301) | 3, 1 | Both events at time 1 expire at time 301. |
| getHits(1), hit(1), getHits(1) | 0, 1 | Only actions that have already occurred contribute. |

### Constraints

The official contract is premium-restricted. The bounds below are reported by the public technical reference and could not be checked directly on LeetCode. [LeetCode Wiki #362](https://leetcode.doocs.org/en/lc/362/)

- The public reference reports timestamps from 1 through 2,000,000,000 and at most 300 operation calls.
- Equal timestamps are permitted. The scaling follow-up asks about many hits in one second.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

Expired hits never return. Hits sharing a second expire together, so the active window needs one record per timestamp rather than one per hit.

### 2.2 Pattern Recognition

Chronological calls over a trailing fixed interval suggest FIFO expiration. Integer timestamps and duplicate events allow a compact circular queue of aggregated counts.

### 2.3 Optimal Strategy

Store active timestamp groups in order. Before either operation, evict groups aged at least 300 seconds and subtract their counts from the running total. A hit increments the last group's count if its timestamp matches, otherwise appends a new group. A query returns the remaining total.

### 2.4 Why This Approach?

Grouping repeated timestamps keeps retained state bounded by the window length, including when many hits share one second. Each group is discarded only once.

## 3. Interview Explanation

I would maintain a queue of timestamp groups, with each group holding a second and the number of hits recorded in that second. Before any operation I remove groups when their timestamp is three hundred or more seconds behind the current time. Calls are chronological, so removed groups can never become relevant again. When a hit arrives at the same second as the last group, I update that group's count. Otherwise I append a new group. I maintain the sum of the active counts, so after expiration a query can return it directly. At most three hundred different seconds can be active, which allows a fixed-size primitive circular buffer. Each group enters and leaves once, so operations take amortized constant time.

## 4. Step-by-Step Algorithm

1. Allocate ring buffers for timestamps and counts plus a head, group count, and running total.
2. At the start of each call, expire front groups whose age is at least 300.
3. For a hit, add to the tail group if the current second matches its timestamp, or append a new group.
4. Increment the running hit total for every hit.
5. For getHits, return the running total after expiration.

## 5. Optimal Java Solution

```java
class HitCounter {
    private static final int WINDOW = 300;
    private final int[] time = new int[WINDOW];
    private final int[] count = new int[WINDOW];
    private int head;
    private int groups;
    private int total;

    public HitCounter() {
    }

    public void hit(int timestamp) {
        expire(timestamp);
        int last = (head + groups + WINDOW - 1) % WINDOW;
        if (groups > 0 && time[last] == timestamp) {
            count[last]++;
        } else {
            int slot = (head + groups) % WINDOW;
            time[slot] = timestamp;
            count[slot] = 1;
            groups++;
        }
        total++;
    }

    public int getHits(int timestamp) {
        expire(timestamp);
        return total;
    }

    private void expire(int timestamp) {
        while (groups > 0 && timestamp - time[head] >= WINDOW) {
            total -= count[head];
            head = (head + 1) % WINDOW;
            groups--;
        }
    }
}
```

### Code Explanation

A timestamp distance of 299 remains active and 300 expires. The ring tail is derived from head and group count. Reusing an old slot sets its count to one for the new timestamp.

## 6. Detailed Dry Run

### 6.1 Input

hit(1), hit(1), hit(300), getHits(300), getHits(301).

### 6.2 Initial State

The group queue is empty and total=0.

```mermaid
flowchart LR
    A["Chronological call"] --> B["Expire whole groups aged 300 or more"]
    B --> C["Hit: increment or append current second"]
    B --> D["Query: return active total"]
```

### 6.3 Execution Trace

| Call | Active groups after operation | Total | Return |
| --- | --- | --- | --- |
| hit(1) | [(1,1)] | 1 | void |
| hit(1) | [(1,2)] | 2 | void |
| hit(300) | [(1,2),(300,1)] | 3 | void |
| getHits(300) | [(1,2),(300,1)] | 3 | 3 |
| getHits(301) | [(300,1)] | 1 | 1 |

### 6.4 Final State and Output

The queries return 3 and 1.

## 7. Correctness Reasoning

The ring stores exactly the active chronological groups after every operation. Age grows monotonically across calls, so all expired groups form a prefix and can be removed permanently. The expiration condition leaves exactly the timestamps from t−299 through t. In a hit operation, the new event has that current timestamp and either belongs to the active tail group or is the newest distinct one. Both cases preserve group order and update the sum by one. A query changes nothing except expiration and therefore returns the desired total. Before appending a new second, at most 299 distinct older timestamps remain, so the ring cannot overflow.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Empty counter | getHits(1) | 0 | Nothing has been recorded. |
| Equal calls | hit(10),hit(10),getHits(10) | 2 | Both occurrences count. |
| Exact expiry | hit(1),getHits(300),getHits(301) | 1,0 | Inclusive interval starts at t−299. |
| Dense window | Hits at 1 through 299, getHits(299), then hit(300) | 299 at the query | The ring stays within its bound. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Look for chronological events, time-window expiration, and many duplicates at one timestamp.

### 9.2 Problem-Solving Mental Model

Separate time resolution from event volume. Group events with identical expiration time.

### 9.3 Key Insight to Remember

One second needs one queue slot regardless of its hit count.

### 9.4 Common Mistakes and Pitfalls

Expire age 300, retain age 299, and count only events already recorded at the query time.

### 9.5 Interviewer Expectations

Explain expiration order and amortized cost, including what changes when many hits share a second.

### 9.6 Pattern Transfer

The queue also supports sliding counts and windowed sums on other chronological streams with bounded timestamp granularity.

### 9.7 Memory Hook

Group by second, evict at 300, and maintain the total.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(1) amortized per hit or getHits.** Each timestamp group enters once and is expired once. One call may remove O(W) groups for a W=300 second window. Construction uses O(W) time.

### 10.2 Space Complexity

**O(W) auxiliary.** Store one timestamp and count per possible timestamp inside the last W seconds. **O(1) output.** getHits returns one count and hit returns void.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
| --- | --- | --- |
| Time Complexity | O(1) amortized per hit or getHits | Each timestamp group enters once and is expired once. One call may remove O(W) groups for a W=300 second window. Construction uses O(W) time. |
| Auxiliary Space | O(W) | Store one timestamp and count per possible timestamp inside the last W seconds. |
| Output Space | O(1) | getHits returns one count and hit returns void. |

## 11. Quick Revision Notes

- Pattern: fixed-window aggregated FIFO.
- Equal timestamps share a group.
- An age of 300 is outside the window.
- O(1) amortized per hit or getHits time, O(W) auxiliary space.
- Group by second, evict at 300, and maintain the total.

## 12. References

- [LeetCode 362 — Design Hit Counter (premium)](https://leetcode.com/problems/design-hit-counter/description/)
- [LeetCode Wiki #362 — public contract and Java signature](https://leetcode.doocs.org/en/lc/362/)
- [AlgoMonster #362 — inclusive time window and operation contract](https://algo.monster/liteproblems/362)
