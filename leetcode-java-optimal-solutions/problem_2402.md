# LeetCode 2402 — Meeting Rooms III

## 1. Problem Statement

There are n rooms numbered 0 through n−1. Each meeting has a unique original start and a half-open interval [start,end). Process meetings in ascending original start order. When a meeting can begin at its original start, give it the lowest-numbered free room. If all rooms are occupied, delay the meeting until a room becomes available, preserving duration. Earlier original starts have priority among waiting meetings. Return the room that hosts the most meetings, resolving ties in favor of the lowest room number. The solution reorders the input rows.

### Problem Information

| Attribute | Details |
| --- | --- |
| LeetCode Number | 2402 |
| Difficulty | Hard |
| Primary Pattern | Heap and Priority Queue |
| Supporting Patterns | Sorting, discrete-event scheduling |
| Data Structures | Two priority queues, usage array |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/meeting-rooms-iii/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| n = 2, meetings = [[0,10],[1,5],[2,7],[3,4]] | 0 | Both rooms are used twice, with room 0 winning the tie. |
| n = 1, meetings = [[0,2],[2,3]] | 0 | The first room is available at its exact end time. |

### Constraints

- 1 ≤ n ≤ 100 and 1 ≤ meetings.length ≤ 100,000. Each meeting has two endpoints.
- 0 ≤ start < end ≤ 500,000. Original start times are unique.
- Repeated delays can move end times beyond int. Represent scheduled end times as long.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

Two different room priorities are needed. Free rooms are compared by number, and busy rooms are compared first by scheduled release time, then by number. A busy entry can already include a meeting reserved for a later start.

### 2.2 Pattern Recognition

The input describes chronological events, a reusable pool of resources, priority among waiting requests, and two independent tie rules, so ordered availability and release times are useful.

### 2.3 Optimal Strategy

Sort meetings by original start. Before each meeting, transfer every busy room whose end is at most that start to the free-room heap. Use the lowest free room if available. Otherwise take the busy room with the earliest end and schedule the meeting immediately after that end. Record the room's updated end and increment its usage.

### 2.4 Why This Approach?

Processing original starts once implicitly serves waiting meetings in priority order. Each heap contains only room entries, and a room can be released or reassigned through heap operations without simulating individual times.

## 3. Interview Explanation

I would sort meetings by original start because that is also the priority when several are waiting. I keep a min-heap of free room numbers and another heap of occupied rooms ordered by end time, with room number breaking ties. Before processing each meeting, I move every room ending by its start into the free heap. If that heap has a room, its minimum number is the required choice. Otherwise I take the earliest ending occupied room and reserve it for the current meeting, adding the original duration to its release time. That reservation is safe because any later meeting has lower priority. I count assignments and scan the counts in room order. Each meeting adds a constant number of heap entries over its lifetime, and scheduled times use long.

## 4. Step-by-Step Algorithm

1. Sort meetings by original start, initialize the free heap with all room IDs, and create the busy heap ordered by end time then room number.
2. For each meeting, release all rooms whose scheduled end is at most its original start.
3. If a free room exists, poll its minimum ID and keep the original end.
4. Otherwise poll the first busy room and compute its new end by adding the original duration to its scheduled release time.
5. Add the updated reservation to the busy heap and increment the selected room's count.
6. Scan counts in increasing room order, replacing the current winner only when a strictly higher count appears.

## 5. Optimal Java Solution

```java
import java.util.Arrays;
import java.util.Comparator;
import java.util.PriorityQueue;

class Solution {
    private record RoomUse(long end, int room) {}

    public int mostBooked(int n, int[][] meetings) {
        Arrays.sort(meetings, Comparator.comparingInt(meeting -> meeting[0]));
        PriorityQueue<Integer> free = new PriorityQueue<>();
        PriorityQueue<RoomUse> busy = new PriorityQueue<>(
                Comparator.comparingLong(RoomUse::end).thenComparingInt(RoomUse::room));
        int[] counts = new int[n];
        for (int room = 0; room < n; room++) {
            free.add(room);
        }

        for (int[] meeting : meetings) {
            int start = meeting[0];
            while (!busy.isEmpty() && busy.peek().end() <= start) {
                free.add(busy.remove().room());
            }

            int room;
            long end = meeting[1];
            if (!free.isEmpty()) {
                room = free.remove();
            } else {
                RoomUse first = busy.remove();
                room = first.room();
                end = first.end() + (meeting[1] - start);
            }
            busy.add(new RoomUse(end, room));
            counts[room]++;
        }

        int best = 0;
        for (int room = 1; room < n; room++) {
            if (counts[room] > counts[best]) {
                best = room;
            }
        }
        return best;
    }
}
```

### Code Explanation

The RoomUse record stores the room and its final booked end. A room has exactly one representation in either heap between meetings. The original end and start determine duration even when the booking moves. The strict winner update retains the lower room in a count tie.

## 6. Detailed Dry Run

### 6.1 Input

n = 2, meetings = [[0,10],[1,5],[2,7],[3,4]].

### 6.2 Initial State

Free rooms are {0,1}. The busy heap is empty, and counts are [0,0].

```mermaid
flowchart TD
    Free["Free queue: smallest ID"] --> Assign["Assign to next meeting"]
    Assign --> Busy["Busy queue: earliest end, then ID"]
    Busy --> Release["Release every room ending by the start"]
    Release --> Free
    Busy --> Delay["If no free room, poll earliest busy entry"]
    Delay --> Assign
```

### 6.3 Execution Trace

| Original meeting | Free after releases | Assignment | Busy heap ordered as (end,room) | Counts |
| --- | --- | --- | --- | --- |
| [0,10) | {0,1} | Room 0 from 0 to 10 | [(10,0)] | [1,0] |
| [1,5) | {1} | Room 1 from 1 to 5 | [(5,1),(10,0)] | [1,1] |
| [2,7) | {} | Room 1 from 5 to 10 | [(10,0),(10,1)] | [1,2] |
| [3,4) | {} | Room 0 from 10 to 11 | [(10,1),(11,0)] | [2,2] |

### 6.4 Final State and Output

At two uses each, room 0 wins the count comparison. In the final assignment both rooms could release at time 10, and room 0 also wins that scheduling tie.

## 7. Correctness Reasoning

Induct on the order of original starts. Assume the reservations and end times for the earlier meetings match the required priority policy. At the next original start, every scheduled room ending by then is free because intervals exclude the end. If there is a free room, the free heap chooses its smallest ID. If all are occupied, this meeting has priority over all later meetings and cannot start before the earliest planned release. The busy heap chooses exactly that release and the smallest room ID among simultaneous releases. Updating the end by the original duration preserves the reservation schedule for the next step. Induction establishes every assignment. The final scan then returns the smallest ID at maximum frequency.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Single room | n = 1, meetings = [[0,10],[1,9],[9,10]] | 0 | All reservations use the same room. |
| End reuse | n = 2, meetings = [[0,2],[2,4],[4,6]] | 0 | Release at equality and reuse the lowest ID. |
| Simultaneous delayed release | n = 2, meetings = [[0,10],[1,5],[2,7],[3,4]] | 0 | Both scheduling and usage ties. |
| Long delay | n = 2, meetings [i,500000) for i from 0 through 49999 | 0 | Future release times exceed int. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Look for scheduling in original request order, earliest release when fully occupied, and a different priority for already free resources.

### 9.2 Problem-Solving Mental Model

Ask which statistic each state must expose. Free resources need the smallest ID. Busy resources need the earliest next available time and then the smallest ID. Reserve for each meeting in its priority order.

### 9.3 Key Insight to Remember

A busy room's end represents all reservations already made for it, so a separate waiting-meeting queue is unnecessary.

### 9.4 Common Mistakes and Pitfalls

Release every room with end ≤ start before polling free rooms. Use room ID as the busy heap's secondary key and store delayed ends in long.

### 9.5 Interviewer Expectations

Separate the two heap orderings, explain why delayed reservations can be applied immediately, and preserve the two lowest-ID tie rules.

### 9.6 Pattern Transfer

Similar two-heap simulations apply to server assignment and other reusable resources, with an available-resource ranking and time-ordered releases.

### 9.7 Memory Hook

Free by room number, busy by end time then number.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(m log(m+1)+(m+n) log(n+1)).** Sort m meetings, enqueue n room IDs, and perform O(m) heap moves over at most n rooms in either heap.

### 10.2 Space Complexity

**O(m+n) auxiliary.** Comparator sorting on object references can use O(m) temporary space. Heaps and counters use O(n) live space. **O(1) output.** Return a single room number.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
| --- | --- | --- |
| Time Complexity | O(m log(m+1)+(m+n) log(n+1)) | Sort m meetings, enqueue n room IDs, and perform O(m) heap moves over at most n rooms in either heap. |
| Auxiliary Space | O(m+n) | Comparator sorting on object references can use O(m) temporary space. Heaps and counters use O(n) live space. |
| Output Space | O(1) | Return a single room number. |

## 11. Quick Revision Notes

- Pattern: two priority queues with chronological reservation.
- Move all rooms ending by the current start into the free heap.
- Preserve duration on delay and retain the smaller room on ties.
- O(m log(m+1)+(m+n) log(n+1)) time, O(m+n) auxiliary space.
- Free by room number, busy by end time then number.

## 12. References

- [LeetCode 2402 — Meeting Rooms III](https://leetcode.com/problems/meeting-rooms-iii/description/)
