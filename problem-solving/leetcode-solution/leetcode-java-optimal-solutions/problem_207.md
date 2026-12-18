# LeetCode 207 — Course Schedule

## 1. Problem Statement

Courses are labeled from 0 through `numCourses - 1`. A pair `[a,b]` means course b must be finished before course a. Return whether all the courses can be completed. The solution does not mutate the prerequisites.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 207 |
| Difficulty | Medium |
| Primary Pattern | Topological Sorting |
| Supporting Patterns | Breadth-First Search; cycle detection |
| Data Structures | Primitive adjacency lists, indegrees and queue |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/course-schedule/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `numCourses = 2, prerequisites = [[1,0]]` | `true` | Course 0 can be taken first. |
| `numCourses = 2, prerequisites = [[1,0],[0,1]]` | `false` | Each requires the other. |

### Constraints

- `1 <= numCourses <= 2000`, `0 <= prerequisites.length <= 5000`.
- Every pair has two valid course labels and pairs are unique.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

A course is ready when its count of unfinished prerequisites becomes zero. Taking it removes its outgoing dependency edges and can make its dependents ready.

### 2.2 Pattern Recognition

Directed prerequisite relationships with a global feasibility question are equivalent to asking whether a topological ordering exists.

### 2.3 Optimal Strategy

Use Kahn's algorithm. Build edges from each prerequisite to its dependents and seed a queue with zero-indegree vertices. Consume courses, decrement successor indegrees, and count whether all courses become available.

### 2.4 Why This Approach?

Each dependency is applied once. The course labels and known edge count allow compact primitive storage with no per-edge allocations.

## 3. Interview Explanation

I'll represent each prerequisite as an edge from the course that must come first to the course that depends on it. The indegree of a course then counts how many requirements are still outstanding. I put all courses with zero indegree into a queue. When I take one, I walk its outgoing edges to decrement the prerequisite counts of those dependents. Any course reaching zero can enter the queue immediately. If this visits every course, the order in which I visited them is a valid schedule. If I get stuck with courses left, each still depends on another remaining course, so a cycle is blocking completion. The graph build and processing take linear time and space in the courses and pairs.

## 4. Step-by-Step Algorithm

1. Initialize a head index per course with -1 and one destination and next-link entry per prerequisite.
2. Add an edge `b → a` for every pair and increment the indegree of a.
3. Queue every course whose indegree is zero.
4. While the queue has unread courses, take the next one and decrement each dependent's indegree, enqueuing it exactly when it reaches zero.
5. Return whether the number removed from the queue equals the course count.

## 5. Optimal Java Solution

```java
import java.util.Arrays;

class Solution {
    public boolean canFinish(int numCourses, int[][] prerequisites) {
        int[] head = new int[numCourses];
        Arrays.fill(head, -1);
        int[] next = new int[prerequisites.length];
        int[] destination = new int[prerequisites.length];
        int[] indegree = new int[numCourses];

        for (int edge = 0; edge < prerequisites.length; edge++) {
            int course = prerequisites[edge][0];
            int prerequisite = prerequisites[edge][1];
            destination[edge] = course;
            next[edge] = head[prerequisite];
            head[prerequisite] = edge;
            indegree[course]++;
        }

        int[] ready = new int[numCourses];
        int read = 0;
        int write = 0;
        for (int course = 0; course < numCourses; course++) {
            if (indegree[course] == 0) {
                ready[write++] = course;
            }
        }

        while (read < write) {
            int course = ready[read++];
            for (int edge = head[course]; edge != -1; edge = next[edge]) {
                int dependent = destination[edge];
                if (--indegree[dependent] == 0) {
                    ready[write++] = dependent;
                }
            }
        }
        return read == numCourses;
    }
}
```

### Code Explanation

The input edge's index becomes its storage index. Prepending edges walks a course's dependents in reverse insertion order, which is valid because several scheduling orders can work. `read` also counts processed courses.

## 6. Detailed Dry Run

### 6.1 Input

`numCourses = 5, prerequisites = [[2,0],[2,1],[3,2],[4,2]]`.

### 6.2 Initial State

Indegrees `[0,0,2,1,1]`, queue `[0,1]`.

```mermaid
flowchart LR
    A["0"] --> C["2"]
    B["1"] --> C
    C --> E["4"]
    C --> D["3"]
```

### 6.3 Execution Trace

| Course removed | Dependent updates | Unread queue after |
| --- | --- | --- |
| 0 | 2 decreases to 1 | `[1]` |
| 1 | 2 decreases to 0 | `[2]` |
| 2 | 4 and 3 decrease to 0 in that order | `[4,3]` |
| 4 | None | `[3]` |
| 3 | None | `[]` |

### 6.4 Final State and Output

Five courses were processed. `0,1,2,4,3` obeys all prerequisites.

## 7. Correctness Reasoning

For each unprocessed course the live indegree equals its incoming edges from unprocessed prerequisites. Removing a zero-indegree course is legal and applying its outgoing edges preserves the invariant. If no zero-indegree course remains and some vertices remain, follow an incoming edge backward repeatedly in that finite subgraph. Some vertex repeats, exhibiting a directed cycle. Conversely, processing every vertex gives a schedule because no vertex is taken before a live predecessor.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Independent courses | `3, []` | `true` | All are ready initially. |
| Self-dependency | `1, [[0,0]]` | `false` | A cycle of length one blocks its course. |
| Mixed components | `4, [[1,0],[2,3],[3,2]]` | `false` | Processing one component is insufficient. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

A dependency is directed and eligibility depends on all incoming constraints being satisfied.

### 9.2 Problem-Solving Mental Model

Count outstanding requirements, then ask which updates can turn another course available.

### 9.3 Key Insight to Remember

The queue empties early exactly when the remaining prerequisite graph contains a cycle.

### 9.4 Common Mistakes and Pitfalls

Using undirected edges invents dependencies. Returning success after any course is processed misses blocked components.

### 9.5 Interviewer Expectations

Explain edge orientation, count updates, disconnected components, and the early-termination cycle argument.

### 9.6 Pattern Transfer

LeetCode 210 — Course Schedule II uses the same feasibility process to return the actual completion order.

### 9.7 Memory Hook

Take ready courses and cancel their outgoing requirements.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(V + E) worst case.** Initialize V courses, build E edges and process each course and edge at most once.

### 10.2 Space Complexity

**O(V + E) auxiliary.** Head, indegree and queue arrays have V entries. Edge destinations and links have E entries. **O(1) output.** Only feasibility is returned.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(V + E) worst case | Initialize V courses, build E edges and process each course and edge at most once. |
| Auxiliary Space | O(V + E) | Head, indegree and queue arrays have V entries. Edge destinations and links have E entries. |
| Output Space | O(1) | Only feasibility is returned. |

## 11. Quick Revision Notes

- Pattern and state — Kahn's algorithm with remaining indegrees.
- Invariant — the queue contains only courses with no remaining prerequisite.
- Boundary — disconnected cycles also prevent completion.
- Pitfall — success requires processing every course.
- Time O(V + E) worst case. Auxiliary space O(V + E).
- Take ready courses and cancel their outgoing requirements.

## 12. References

- [LeetCode 207 — Course Schedule](https://leetcode.com/problems/course-schedule/description/)
