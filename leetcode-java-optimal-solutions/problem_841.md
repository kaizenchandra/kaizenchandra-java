# LeetCode 841 — Keys and Rooms

## 1. Problem Statement

Room 0 starts unlocked and all other rooms are locked. Each visited room supplies keys, each opening the room with that label. You may keep every key you collect. Return whether you can visit every room, without modifying the key lists.

### Problem Information

| Attribute | Details |
| --- | --- |
| LeetCode Number | 841 |
| Difficulty | Medium |
| Primary Pattern | Breadth-First Search |
| Supporting Patterns | Directed reachability |
| Data Structures | Primitive queue and visited markers |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/keys-and-rooms/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| [[1],[2],[3],[]] | true | Keys open the rooms along a chain from 0. |
| [[1,3],[3,0,1],[2],[0]] | false | The only key to room 2 is accessible inside room 2 itself. |

### Constraints

- 2 ≤ rooms.size ≤ 1000, each room holds at most 1000 distinct keys, and there are 1 to 3000 keys in total.
- Every key is an integer label in [0,rooms.size−1].

## 2. Optimal Solution Approach

### 2.1 Core Intuition

A key in room u acts as a directed edge to its room v. The available rooms are exactly the vertices reachable from room zero.

### 2.2 Pattern Recognition

Opening a room can unlock additional rooms transitively, so the question is reachability, with no cost or order penalty.

### 2.3 Optimal Strategy

Start a queue with room zero, marked visited. For each dequeued room, enqueue the destination of every key not seen before. Count the discoveries using the queue's tail index, and compare that count to the room count.

### 2.4 Why This Approach?

Marking a room when it is discovered prevents redundant entries even when keys form cycles or several rooms contain a key with the same label.

## 3. Interview Explanation

I would model the rooms as vertices and every key as a directed edge from the room holding it to the room it opens. Since room zero is the only starting point, the task is to determine which vertices can be reached from zero. I use breadth-first search and mark room zero before putting it into a queue. When I visit a room, I look at every key it contains. If I have not seen the key's destination room, I mark it and enqueue it. Marking at enqueue time ensures a room is only counted once even if I find its key several times. After the search, I compare the number discovered with the total number of rooms. The work is linear in rooms and keys.

## 4. Step-by-Step Algorithm

1. Allocate an empty queue and visited table.
2. Mark room 0 and put it in the queue.
3. While unread entries remain, read a room and consider all its keys.
4. Mark and append each unvisited destination.
5. Return whether the queue's total appended entries equal the number of rooms.

## 5. Optimal Java Solution

```java
import java.util.List;

class Solution {
    public boolean canVisitAllRooms(List<List<Integer>> rooms) {
        boolean[] visited = new boolean[rooms.size()];
        int[] queue = new int[rooms.size()];
        int head = 0;
        int tail = 0;
        visited[0] = true;
        queue[tail++] = 0;
        while (head < tail) {
            int room = queue[head++];
            for (int key : rooms.get(room)) {
                if (!visited[key]) {
                    visited[key] = true;
                    queue[tail++] = key;
                }
            }
        }
        return tail == rooms.size();
    }
}
```

### Code Explanation

head selects the next room to scan and tail also measures how many distinct rooms have been discovered. The loop over each room's keys follows the provided list rather than creating a copy.

## 6. Detailed Dry Run

### 6.1 Input

rooms = [[1,3],[3,0,1],[2],[0]].

### 6.2 Initial State

Queue = [0] and only room 0 is marked.

```mermaid
flowchart LR
    A["0: initially open"] --> B["1"]
    A --> D["3"]
    B --> D
    D --> A
    C["2: unreachable"] --> C
```

### 6.3 Execution Trace

| Room visited | Keys found | Newly discovered | Marked rooms |
| --- | --- | --- | --- |
| 0 | 1,3 | 1,3 | {0,1,3} |
| 1 | 3,0,1 | None | {0,1,3} |
| 3 | 0 | None | {0,1,3} |

### 6.4 Final State and Output

Return false because room 2 was never discovered.

## 7. Correctness Reasoning

Room zero is accessible initially. If a discovered room is accessed, each of its keys opens its destination, proving every newly marked room is accessible. Conversely, for any reachable room consider a shortest directed path from zero. The predecessor on that path is discovered by induction on the path length, and scanning its keys discovers the room itself. Thus the final visited table marks exactly reachable rooms, and checking the number marked decides whether all rooms can be visited.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Minimum reachable | [[1],[]] | true | One key unlocks the other room. |
| Unreachable self-key | [[],[1]] | false | A room cannot bootstrap itself. |
| Cycle | [[1],[0,2],[1]] | true | Visited checks prevent repeated work. |
| Disconnected room | [[1,3],[3,0,1],[2],[0]] | false | One room remains unreachable. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Look for a starting node and actions that enable access to further nodes.

### 9.2 Problem-Solving Mental Model

Turn access rules into directed edges and compute reachability from the only unlocked room.

### 9.3 Key Insight to Remember

Owning all collected keys is equivalent to being able to follow any path from room zero.

### 9.4 Common Mistakes and Pitfalls

Respect edge direction, mark on discovery, and count room zero initially.

### 9.5 Interviewer Expectations

Explain the graph model, cycles, and the time bound in room and key counts.

### 9.6 Pattern Transfer

The same traversal handles reachable documents, permissions, or dependencies when available links enable further discovery.

### 9.7 Memory Hook

A key is an edge from the room that holds it.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**Θ(V+E) worst case.** Visit up to V rooms, process each of their E keys once, and initialize the visited and queue arrays.

### 10.2 Space Complexity

**O(V) auxiliary.** The queue and visited table each hold one slot per room. **O(1) output.** Return whether all rooms can be visited.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
| --- | --- | --- |
| Time Complexity | Θ(V+E) worst case | Visit up to V rooms, process each of their E keys once, and initialize the visited and queue arrays. |
| Auxiliary Space | O(V) | The queue and visited table each hold one slot per room. |
| Output Space | O(1) | Return whether all rooms can be visited. |

## 11. Quick Revision Notes

- Pattern: BFS from room zero.
- Mark each room once when discovered.
- All rooms must be in the reachable set.
- Θ(V+E) worst case time, O(V) auxiliary space.
- A key is an edge from the room that holds it.

## 12. References

- [LeetCode 841 — Keys and Rooms](https://leetcode.com/problems/keys-and-rooms/description/)
