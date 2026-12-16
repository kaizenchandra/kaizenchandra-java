# LeetCode 1834 — Single-Threaded CPU

## 1. Problem Statement

One CPU executes nonpreemptive tasks. Task i becomes available at its enqueue time, takes its given processing time, and has ID i. When the CPU is idle and tasks are available, it chooses the available task of shortest processing time, using smaller ID to break a tie. With none available it waits until the next arrival. Return the IDs in execution order. The input stays unchanged.

### Problem Information

| Attribute | Details |
| --- | --- |
| LeetCode Number | 1834 |
| Difficulty | Medium |
| Primary Pattern | Heap and Priority Queue |
| Supporting Patterns | Event simulation, sorting |
| Data Structures | Packed arrival keys and minimum heap |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/single-threaded-cpu/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| [[1,2],[2,4],[3,2],[4,1]] | [0,2,3,1] | Task 2 wins at time 3, and task 3 wins at time 5. |
| [[7,2],[7,2],[1,1]] | [2,0,1] | The CPU waits after task 2, then breaks the equal durations by ID. |

### Constraints

- 1 ≤ tasks.length ≤ 100,000. Each row contains enqueue and processing times in [1,1,000,000,000].
- Accumulated simulated time can exceed int and is tracked in long.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

Only task arrivals and completions change the next choice. Keep an ordered future list and a separate heap of ready tasks.

### 2.2 Pattern Recognition

Chronological eligibility and a distinct priority among currently eligible jobs are separate concerns. Sorting controls when a job becomes eligible, while a heap enforces the pick rule.

### 2.3 Optimal Strategy

Pack arrival time and ID into a sortable long key. At each completion, jump forward if no ready task exists and the next arrival is later. Add all tasks that have arrived by the current time, then remove the task with least duration and ID. Advance the clock by its duration.

### 2.4 Why This Approach?

An event simulation avoids examining every unit of time. Each task moves from future to ready to processed exactly once.

## 3. Interview Explanation

I would sort task IDs by enqueue time so I can expose arrivals with one pointer. The available tasks go into a min-heap ordered by processing time with the original index as the tie break. Whenever the CPU is ready to choose, I first add every task that has arrived by that time, including tasks arriving exactly at completion. If there is no ready task and the next arrival is still ahead, I jump the clock to that arrival. Then I choose the heap minimum and advance the clock by its full processing time because a task cannot be interrupted. Each task enters and leaves the heap once, so the overall time is n log n. I store the clock in long to handle long chains of tasks.

## 4. Step-by-Step Algorithm

1. Pack each arrival time with its original task ID and sort the packed keys.
2. Initialize time to zero, with no arrivals consumed and an empty ready heap.
3. For each output slot, advance time to the next arrival if the current ready set is empty and no task is due yet.
4. Queue every arrived task using processing time and ID priority.
5. Pop the required task, append its ID, and advance time by its duration.

## 5. Optimal Java Solution

```java
import java.util.Arrays;
import java.util.Comparator;
import java.util.PriorityQueue;

class Solution {
    public int[] getOrder(int[][] tasks) {
        int n = tasks.length;
        long[] arrivals = new long[n];
        for (int id = 0; id < n; id++) {
            arrivals[id] = ((long) tasks[id][0] << 32) | id;
        }
        Arrays.sort(arrivals);
        PriorityQueue<Integer> ready = new PriorityQueue<>(
                Comparator.<Integer>comparingInt(id -> tasks[id][1]).thenComparingInt(id -> id));

        int[] order = new int[n];
        int future = 0;
        long time = 0;
        for (int completed = 0; completed < n; completed++) {
            if (ready.isEmpty() && future < n) {
                time = Math.max(time, arrivals[future] >>> 32);
            }
            while (future < n && (arrivals[future] >>> 32) <= time) {
                ready.add((int) arrivals[future++]);
            }
            int id = ready.remove();
            order[completed] = id;
            time += tasks[id][1];
        }
        return order;
    }
}
```

### Code Explanation

High bits encode the positive enqueue time and low bits preserve the task index. The heap comparator reads durations from the original rows and then orders by ID.

## 6. Detailed Dry Run

### 6.1 Input

tasks = [[1,2],[2,4],[3,2],[4,1]].

### 6.2 Initial State

The sorted arrival IDs are [0,1,2,3]. Time and the future pointer start at zero.

```mermaid
flowchart LR
    A["Arrivals ordered by time"] --> B["Admit all tasks due now"]
    B --> C["Select duration, then ID"]
    C --> D["Advance by processing time"]
    D --> B
```

### 6.3 Execution Trace

| Decision time | New ready IDs | Chosen ID | Finish time |
| --- | --- | --- | --- |
| 1 | 0 | 0 | 3 |
| 3 | 1,2 | 2 | 5 |
| 5 | 3 | 3 | 6 |
| 6 | None | 1 | 10 |

### 6.4 Final State and Output

Return [0,2,3,1].

## 7. Correctness Reasoning

Induct on completed tasks. The sorted pointer has consumed exactly the tasks the simulation has admitted so far. When the ready heap is empty, the next possible execution starts no earlier than the next enqueue time, so a jump cannot skip a decision. Adding all arrivals through the current time then produces exactly the set required by the scheduler. The heap minimum follows both contractual priorities, and advancing by the full processing time matches nonpreemptive execution. This preserves the induction and yields the exact execution order.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Single task | [[1000000000,1000000000]] | [0] | Idle jump and large times. |
| Equal durations | [[7,2],[7,2],[1,1]] | [2,0,1] | Tie uses original index. |
| Arrival at completion | [[1,2],[2,4],[3,2],[4,1]] | [0,2,3,1] | Include the exact decision time. |
| Long accumulated time | [[1,1000000000],[1,1000000000],[1,1000000000]] | [0,1,2] | Time exceeds signed int. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Look for arrival times, a single nonpreemptive processor, and a priority distinct from arrival order.

### 9.2 Problem-Solving Mental Model

Separate the future frontier from the ready set, then advance directly between scheduling events.

### 9.3 Key Insight to Remember

Only tasks with enqueue time at most the current decision time belong in the priority heap.

### 9.4 Common Mistakes and Pitfalls

Jump time only when no task is ready, include exact-time arrivals, and keep the original IDs for ties.

### 9.5 Interviewer Expectations

Describe both orderings, explain when the clock moves, and account for overflow.

### 9.6 Pattern Transfer

The same event-and-ready-heap design works for other task schedulers with nonpreemptive priority rules.

### 9.7 Memory Hook

Admit all arrivals, then pick shortest duration and smallest ID.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(n log(n+1)).** Sort n arrivals and insert and remove each task once from a heap of at most n tasks.

### 10.2 Space Complexity

**O(n) auxiliary.** Store the arrival ordering and up to n available indices. **O(n) output.** Return the execution order of all n task IDs.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
| --- | --- | --- |
| Time Complexity | O(n log(n+1)) | Sort n arrivals and insert and remove each task once from a heap of at most n tasks. |
| Auxiliary Space | O(n) | Store the arrival ordering and up to n available indices. |
| Output Space | O(n) | Return the execution order of all n task IDs. |

## 11. Quick Revision Notes

- Pattern: event simulation with future sorting and ready heap.
- Idle time jumps to the next arrival.
- Use long for time and preserve index ties.
- O(n log(n+1)) time, O(n) auxiliary space.
- Admit all arrivals, then pick shortest duration and smallest ID.

## 12. References

- [LeetCode 1834 — Single-Threaded CPU](https://leetcode.com/problems/single-threaded-cpu/description/)
