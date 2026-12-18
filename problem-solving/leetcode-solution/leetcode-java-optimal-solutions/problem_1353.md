# LeetCode 1353 — Maximum Number of Events That Can Be Attended

## 1. Problem Statement

Each event permits attendance on any single integer day from its start through its end, inclusive. Attend at most one event per day and at most once per event. Return the maximum number of events you can attend, leaving the input unchanged.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 1353 |
| Difficulty | Medium |
| Primary Pattern | Greedy Algorithms |
| Supporting Patterns | Earliest deadline, Union-Find successor |
| Data Structures | End-day buckets and disjoint sets |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/maximum-number-of-events-that-can-be-attended/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `[[1,2],[2,3],[3,4]]` | `3` | Attend on days 1,2,3. |
| `[[1,1],[1,1],[1,2]]` | `2` | Only two calendar days are feasible overall. |

### Constraints

- There are 1 through 100,000 events. Each row has two days satisfying `1 ≤ start ≤ end ≤ 100,000`.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

Process the earliest deadlines first and assign each event the first still-free eligible day. If a future event was using that day, it can move to the current event's later day without exceeding its deadline.

### 2.2 Pattern Recognition

This is unit-time scheduling with release times and deadlines. A bounded discrete calendar supports successor queries among free days and direct ordering by deadline.

### 2.3 Optimal Strategy

Bucket events by end day. A disjoint-set component carries the earliest available day for every member from its earliest consumed day through its first free successor. After choosing day d, union its component with the one containing d+1.

### 2.4 Why This Approach?

Deadline buckets eliminate comparison sorting. Union by size and path compression make finding and consuming the earliest available day nearly constant amortized time.

## 3. Interview Explanation

I would process events by increasing end day. For each one I find the earliest free day at or after its start. If that day is before or at its deadline, I attend then. This choice is safe because in any optimal schedule that delays the current event, I can move it to the earlier day. If another event used that day, I can move that event to the current one's later slot, since it was already released and its deadline is no earlier. If the current event was omitted, I can replace the occupant of the chosen day without lowering the count. The day range is bounded, so I bucket events by end day and use union-find to jump across occupied dates. The stored component maximum is its next free day.

## 4. Step-by-Step Algorithm

1. Build linked buckets of events indexed by end day.
2. Initialize one successor set per day through the last deadline plus a sentinel day.
3. Process event buckets in increasing end day. Find the earliest free day at or after its start.
4. If the chosen day is within the deadline, count the event and union that day with its successor.
5. Return the number scheduled.

## 5. Optimal Java Solution

```java
import java.util.Arrays;

class Solution {
    public int maxEvents(int[][] events) {
        int lastDay = 0;
        for (int[] event : events) {
            lastDay = Math.max(lastDay, event[1]);
        }
        int[] head = new int[lastDay + 1];
        int[] next = new int[events.length];
        Arrays.fill(head, -1);
        for (int i = 0; i < events.length; i++) {
            int deadline = events[i][1];
            next[i] = head[deadline];
            head[deadline] = i;
        }

        Days days = new Days(lastDay + 2);
        int count = 0;
        for (int deadline = 1; deadline <= lastDay; deadline++) {
            for (int event = head[deadline]; event != -1; event = next[event]) {
                int day = days.earliest(events[event][0]);
                if (day <= deadline) {
                    count++;
                    days.consume(day);
                }
            }
        }
        return count;
    }

    private static class Days {
        private final int[] parent;
        private final int[] size;
        private final int[] available;

        Days(int count) {
            parent = new int[count];
            size = new int[count];
            available = new int[count];
            for (int day = 0; day < count; day++) {
                available[day] = parent[day] = day;
                size[day] = 1;
            }
        }

        int earliest(int day) {
            return available[find(day)];
        }

        void consume(int day) {
            int a = find(day);
            int b = find(day + 1);
            if (size[a] < size[b]) {
                int smaller = a;
                a = b;
                b = smaller;
            }
            parent[b] = a;
            size[a] += size[b];
            available[a] = Math.max(available[a], available[b]);
        }

        private int find(int day) {
            while (day != parent[day]) {
                parent[day] = parent[parent[day]];
                day = parent[day];
            }
            return day;
        }
    }
}
```

### Code Explanation

Each component is an interval of consumed dates followed by one free date, its largest representative value. Union-by-size changes the root identity, so the free date is carried separately and updated with maximum.

## 6. Detailed Dry Run

### 6.1 Input

`events=[[1,1],[1,2],[2,2],[2,4]]`.

### 6.2 Initial State

All days through sentinel 5 are free. End-2 bucket is reversed within ties because events are prepended.

```mermaid
flowchart LR
    A["Deadline 1: reserve day 1"] --> B["Deadline 2: reserve day 2"]
    B --> C["Successor of any consumed day now 3"]
    C --> D["Deadline 4: reserve day 3"]
```

### 6.3 Execution Trace

| End day | Event | Earliest available | Action |
| --- | --- | --- | --- |
| 1 | [1,1] | 1 | Attend day 1; successor for day 1 is 2 |
| 2 | [2,2] | 2 | Attend day 2; successor for days 1 and 2 is 3 |
| 2 | [1,2] | 3 | Skip, past deadline |
| 4 | [2,4] | 3 | Attend day 3 |

### 6.4 Final State and Output

Return 3.

## 7. Correctness Reasoning

Fix the previous greedy choices in an optimal schedule. For the next earliest-deadline event, no available day within its range means the schedule cannot include it without changing the fixed prefix. Otherwise let d be its earliest available day. If the event is scheduled later, moving it to d is possible, swapping another occupant of d to the later day if needed. That occupant is not an earlier fixed event, was released no later than d, and has deadline at least the current event's, so the swap is legal. If the event was omitted, adding at d or replacing d's occupant preserves optimality. Thus the fixed decisions can continue to match an optimal count. Merging the consumed date's component with its right neighbor maintains the earliest-free successor invariant.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Same day only | `[[1,1],[1,1],[1,1]]` | `1` | Only one attendance per day. |
| Sparse dates | `[[1,1],[100000,100000]]` | `2` | Gap needs no assignments. |
| Overlapping feasible | `[[1,2],[2,2]]` | `2` | Deadline ties can be processed in either bucket order. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

One day per event and hard deadlines favor scheduling the soonest closing event first.

### 9.2 Problem-Solving Mental Model

Separate ordering events by deadline from finding the next free calendar slot.

### 9.3 Key Insight to Remember

Moving an earlier-deadline event left can preserve all later-deadline assignments by an exchange.

### 9.4 Common Mistakes and Pitfalls

Deadlines are inclusive. Track the next free day independently of the union-find root ID.

### 9.5 Interviewer Expectations

Explain both the exchange argument and the contiguous free-day successor invariant.

### 9.6 Pattern Transfer

Non-overlapping Intervals (435) also uses earliest finish, but an accepted interval occupies its entire span there.

### 9.7 Memory Hook

Process first deadline, take first free day.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O((n+U)α(U)) amortized.** With n events and U the maximum end day, build buckets and initialize day sets, then process one successor lookup and at most one union per event. Union by size and path compression yield inverse-Ackermann amortized cost.

### 10.2 Space Complexity

**O(n+U) auxiliary.** One event link per input row and day arrays for buckets and disjoint sets. **O(1) output.** Return the maximum event count.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O((n+U)α(U)) amortized | With n events and U the maximum end day, build buckets and initialize day sets, then process one successor lookup and at most one union per event. Union by size and path compression yield inverse-Ackermann amortized cost. |
| Auxiliary Space | O(n+U) | One event link per input row and day arrays for buckets and disjoint sets. |
| Output Space | O(1) | Return the maximum event count. |

## 11. Quick Revision Notes

- Pattern is deadline greedy plus successor deletion.
- A component's largest day is its free representative.
- Time O((n+U)α(U)) amortized. Auxiliary space O(n+U).
- Process first deadline, take first free day.

## 12. References

- [LeetCode 1353 — Maximum Number of Events That Can Be Attended](https://leetcode.com/problems/maximum-number-of-events-that-can-be-attended/description/)
