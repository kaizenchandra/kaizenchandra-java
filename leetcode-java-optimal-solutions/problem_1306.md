# LeetCode 1306 — Jump Game III

## 1. Problem Statement

Start at the given index of a nonnegative array. From index i you may move to i−arr[i] or i+arr[i] if that index is in bounds. Return true if any reachable index holds zero, including the starting index. The array stays unchanged.

### Problem Information

| Attribute | Details |
| --- | --- |
| LeetCode Number | 1306 |
| Difficulty | Medium |
| Primary Pattern | Breadth-First Search |
| Supporting Patterns | Implicit directed graph, reachability |
| Data Structures | Primitive queue and visited array |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/jump-game-iii/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| arr=[4,2,3,0,3,1,2], start=5 | true | The path 5→4→1→3 reaches a zero. |
| arr=[3,0,2,1,2], start=2 | false | Valid jumps do not reach index 1. |

### Constraints

- 1 ≤ arr.length ≤ 50,000, 0 ≤ arr[i] < arr.length, and 0 ≤ start < arr.length.
- Jumps may move backward and can form cycles.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

Each index is a vertex with up to two outgoing edges. The jump options from an index never change, so revisiting it cannot reveal a new move.

### 2.2 Pattern Recognition

The question asks whether any goal is reachable, and jumps are determined by the current value. Traverse the implicit graph with a visited mark per index.

### 2.3 Optimal Strategy

Seed a queue with start. Pop reachable indices and test for zero. Generate the minus and plus destinations, queueing unseen in-bounds indices. Return false if the queue empties.

### 2.4 Why This Approach?

Computing neighbors as needed avoids an adjacency structure. Marking upon enqueue prevents cycles from reintroducing positions.

## 3. Interview Explanation

I would view the array as an implicit directed graph. An index has at most two outgoing neighbors, found by subtracting or adding its value. I only need to know whether I can reach any zero, so I start a queue at the given index and mark it visited. When I remove a position, I check its value. If it is zero, the answer is true. Otherwise I generate both possible jump destinations, discard out-of-bounds indices, and enqueue any valid index I have not seen. The visited marks are important because backward jumps can form cycles, and a second visit cannot offer different moves. Every index is processed at most once, so the time and extra space are linear.

## 4. Step-by-Step Algorithm

1. Allocate a visited array and a queue with capacity n.
2. Mark and enqueue start.
3. Remove one discovered index at a time and return true if its value is zero.
4. Compute its backward and forward destinations and mark and enqueue each valid unseen index.
5. Return false after exhausting reachable indices.

## 5. Optimal Java Solution

```java
class Solution {
    public boolean canReach(int[] arr, int start) {
        int[] queue = new int[arr.length];
        boolean[] seen = new boolean[arr.length];
        int head = 0;
        int tail = 0;
        seen[start] = true;
        queue[tail++] = start;
        while (head < tail) {
            int index = queue[head++];
            int length = arr[index];
            if (length == 0) {
                return true;
            }
            int left = index - length;
            if (left >= 0 && !seen[left]) {
                seen[left] = true;
                queue[tail++] = left;
            }
            int right = index + length;
            if (right < arr.length && !seen[right]) {
                seen[right] = true;
                queue[tail++] = right;
            }
        }
        return false;
    }
}
```

### Code Explanation

The queue uses monotone integer read and write indices. Marking before enqueuing guarantees that the n-slot buffer cannot overflow.

## 6. Detailed Dry Run

### 6.1 Input

arr=[4,2,3,0,3,1,2], start=5.

### 6.2 Initial State

Only index 5 is marked, and the queue is [5].

```mermaid
flowchart LR
    A["5: start"] --> B["4"]
    A --> C["6"]
    C --> B
    B --> D["1"]
    D --> E["3: zero"]
```

### 6.3 Execution Trace

| Index popped | Value | Valid newly discovered indices | Queue after |
| --- | --- | --- | --- |
| 5 | 1 | 4 and 6 | [4,6] |
| 4 | 3 | 1 | [6,1] |
| 6 | 2 | None, 4 is already marked | [1] |
| 1 | 2 | 3 | [3] |
| 3 | 0 | Return true | — |

### 6.4 Final State and Output

Return true. The zero at index 3 is reached from index 1.

## 7. Correctness Reasoning

The starting index is reachable. Each queued neighbor is an in-bounds legal jump from a known reachable index, so no unreachable goal can be accepted. Conversely, for any reachable index choose a shortest path from start. Its predecessor is discovered by induction and the corresponding edge is considered when that predecessor is processed. The destination is then already marked or gets marked. Thus queue exhaustion rules out any reachable zero, and visitation marks never suppress a new jump option.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Start at zero | [0], start=0 | true | No move is required. |
| No reachable zero | [3,0,2,1,2], start=2 | false | A cycle does not reach the zero. |
| All positive | [1,1], start=0 | false | Two vertices revisit each other. |
| Backward path | [4,2,3,0,3,1,2], start=5 | true | Both directions are considered. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Look for index-based moves that can form cycles and a goal described by a value rather than a position.

### 9.2 Problem-Solving Mental Model

Define a graph vertex for each index and generate legal neighbors only when that vertex is processed.

### 9.3 Key Insight to Remember

A position has identical jump options every time you reach it.

### 9.4 Common Mistakes and Pitfalls

Respect both bounds, mark on discovery, and test the starting value before expanding jumps.

### 9.5 Interviewer Expectations

Explain directed reachability and why the traversal terminates in the presence of cycles.

### 9.6 Pattern Transfer

Implicit graph traversal works whenever each state can generate its few possible next states without explicit edge storage.

### 9.7 Memory Hook

Visit each index once and try both legal jumps.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(n) worst case.** Each of n indices is queued at most once and exposes two possible jumps.

### 10.2 Space Complexity

**O(n) auxiliary.** Store the discovered flags and at most n queue entries. **O(1) output.** Return whether a zero-valued index is reachable.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
| --- | --- | --- |
| Time Complexity | O(n) worst case | Each of n indices is queued at most once and exposes two possible jumps. |
| Auxiliary Space | O(n) | Store the discovered flags and at most n queue entries. |
| Output Space | O(1) | Return whether a zero-valued index is reachable. |

## 11. Quick Revision Notes

- Pattern: BFS over implicit jump edges.
- Bounds filter each neighbor.
- A visited position has no new future moves.
- O(n) worst case time, O(n) auxiliary space.
- Visit each index once and try both legal jumps.

## 12. References

- [LeetCode 1306 — Jump Game III](https://leetcode.com/problems/jump-game-iii/description/)
