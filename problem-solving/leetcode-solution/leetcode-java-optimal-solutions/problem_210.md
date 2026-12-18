# LeetCode 210 — Course Schedule II

## 1. Problem Statement

Return an order for taking courses numbered 0 through `numCourses - 1`. Each pair `[a,b]` requires b to occur before a. A valid result includes every course exactly once. Any valid order is acceptable. If no complete order exists, return an empty array. The input is preserved.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 210 |
| Difficulty | Medium |
| Primary Pattern | Topological Sorting |
| Supporting Patterns | Breadth-First Search; indegree tracking |
| Data Structures | Primitive adjacency arrays and output-backed queue |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/course-schedule-ii/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `4, [[1,0],[2,0],[3,1],[3,2]]` | `[0,2,1,3]` | Both prerequisites of 3 occur before it. |
| `2, [[1,0],[0,1]]` | `[]` | Neither course can precede the other and satisfy both edges. |

### Constraints

- `1 <= numCourses <= 2000`.
- There are 0 through `numCourses * (numCourses - 1)` distinct pairs, each with two valid and different course labels.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

A course with zero remaining prerequisites can be selected immediately. Finishing it removes a requirement for each dependent, which may make new courses eligible.

### 2.2 Pattern Recognition

The required output is an order constrained by directed precedence edges. Eligibility means all incoming requirements have been removed, which is the zero-indegree rule in Kahn's algorithm.

### 2.3 Optimal Strategy

Build edges from prerequisites to dependents. Append initially eligible courses to the output array, scan it as a queue, and append each newly eligible course. Return the array only when it is full.

### 2.4 Why This Approach?

A single decrement per edge is enough to determine readiness. The returned order is the queue's append order, so the two can share storage.

## 3. Interview Explanation

I'll turn each pair into an edge from the prerequisite to the dependent. A course can go next when its remaining indegree reaches zero. I put all initially ready courses in a queue, then take them off in order and decrement the counters of the courses they unlock. A counter reaching zero means that all of that course's prerequisites have already been taken. I can use the result array as the queue because the order I enqueue courses is also the order I take them. If I queue all courses, that order is valid. If the queue runs out early, the unprocessed courses still depend on each other, so a complete ordering is impossible. This uses linear time and storage in the graph size.

## 4. Step-by-Step Algorithm

1. Build a forward adjacency list and count incoming edges per course.
2. Append the zero-indegree courses in course-label order into the result buffer.
3. Read the next queued course and walk its outgoing edges. When a dependent's count reaches zero, append it.
4. Continue while the buffer has unread entries. Return it if all courses were appended; otherwise return an empty array.

## 5. Optimal Java Solution

```java
import java.util.Arrays;

class Solution {
    public int[] findOrder(int numCourses, int[][] prerequisites) {
        int[] head = new int[numCourses];
        Arrays.fill(head, -1);
        int[] destination = new int[prerequisites.length];
        int[] next = new int[prerequisites.length];
        int[] indegree = new int[numCourses];

        for (int edge = 0; edge < prerequisites.length; edge++) {
            int course = prerequisites[edge][0];
            int prerequisite = prerequisites[edge][1];
            destination[edge] = course;
            next[edge] = head[prerequisite];
            head[prerequisite] = edge;
            indegree[course]++;
        }

        int[] order = new int[numCourses];
        int read = 0;
        int write = 0;
        for (int course = 0; course < numCourses; course++) {
            if (indegree[course] == 0) {
                order[write++] = course;
            }
        }

        while (read < write) {
            int course = order[read++];
            for (int edge = head[course]; edge != -1; edge = next[edge]) {
                int dependent = destination[edge];
                if (--indegree[dependent] == 0) {
                    order[write++] = dependent;
                }
            }
        }
        return write == numCourses ? order : new int[0];
    }
}
```

### Code Explanation

`head` stores the first edge index and `next` links the remaining edges for the same prerequisite. `read` moves through the scheduled prefix, and `write` marks the next queue slot. Prepending edges makes the per-course adjacency order the reverse of their insertion order.

## 6. Detailed Dry Run

### 6.1 Input

`numCourses = 4, prerequisites = [[1,0],[2,0],[3,1],[3,2]]`.

### 6.2 Initial State

Indegrees `[0,1,1,2]`. Buffer contains `[0]`; `read = 0`, `write = 1`.

```mermaid
flowchart LR
    A["0"] --> B["2"]
    A --> C["1"]
    B --> D["3"]
    C --> D
```

### 6.3 Execution Trace

| Course popped | Indegree changes | Queue suffix | Scheduled prefix |
| --- | --- | --- | --- |
| 0 | 2 reaches 0, then 1 reaches 0 | `[2,1]` | `[0,2,1]` |
| 2 | 3 falls to 1 | `[1]` | `[0,2,1]` |
| 1 | 3 reaches 0 | `[3]` | `[0,2,1,3]` |
| 3 | None | `[]` | `[0,2,1,3]` |

### 6.4 Final State and Output

Return `[0,2,1,3]`. Every dependency points from an earlier position to a later one.

## 7. Correctness Reasoning

Each remaining indegree counts incoming edges from unprocessed courses. Initially this is true for the full graph. Removing a queued course deletes exactly its outgoing edges, maintaining the counts. A newly queued course therefore has all prerequisites earlier in the queue. Each course is queued once, because its indegree reaches zero only once. If the queue stops before all courses are processed, every remaining vertex has an incoming edge from a remaining vertex. Following those incoming edges eventually repeats a vertex, yielding a directed cycle. A full result is valid, and an incomplete result correctly signals impossibility.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Single course | `1, []` | `[0]` | One initially ready vertex. |
| Multiple valid orders | `3, [[2,0],[2,1]]` | `[0,1,2]` or `[1,0,2]` | Two independent prerequisites. |
| Cycle with an isolated course | `3, [[0,1],[1,0]]` | `[]` | A valid partial order is insufficient. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Pairs express prerequisites, and the result must include each vertex exactly once in a permissible order.

### 9.2 Problem-Solving Mental Model

Track unfinished prerequisites. Ask which single event makes a dependent eligible.

### 9.3 Key Insight to Remember

A course enters the result exactly when its last prerequisite finishes.

### 9.4 Common Mistakes and Pitfalls

Orienting edges from dependent to prerequisite reverses the contract. Returning a nonempty prefix ignores cycles in other components.

### 9.5 Interviewer Expectations

Justify edge direction, one-time enqueuing, and why an incomplete order certifies a cycle.

### 9.6 Pattern Transfer

LeetCode 207 — Course Schedule uses the same topological pass and returns feasibility instead of the order.

### 9.7 Memory Hook

Queue ready courses and subtract their outgoing requirements.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(V + E) worst case.** V courses and E prerequisite edges are initialized once. Each queued course is removed once and each outgoing edge is processed once.

### 10.2 Space Complexity

**O(V + E) auxiliary.** Indegree and edge-head arrays are O(V). Destination and next-edge arrays are O(E). On failure, the discarded V-slot buffer also counts as auxiliary space. **O(V) on success output.** The result array serves as the queue. Failure returns an empty array.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(V + E) worst case | V courses and E prerequisite edges are initialized once. Each queued course is removed once and each outgoing edge is processed once. |
| Auxiliary Space | O(V + E) | Indegree and edge-head arrays are O(V). Destination and next-edge arrays are O(E). On failure, the discarded V-slot buffer also counts as auxiliary space. |
| Output Space | O(V) on success | The result array serves as the queue. Failure returns an empty array. |

## 11. Quick Revision Notes

- Pattern and state — Kahn traversal with remaining indegrees.
- Invariant — every queued course has no unfinished prerequisite at enqueue time.
- Boundary — disconnected courses and cycles are both possible.
- Pitfall — return only a full order.
- Time O(V + E) worst case. Auxiliary space O(V + E).
- Queue ready courses and subtract their outgoing requirements.

## 12. References

- [LeetCode 210 — Course Schedule II](https://leetcode.com/problems/course-schedule-ii/description/)
- [Oracle Java 21 Arrays documentation](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/Arrays.html)
