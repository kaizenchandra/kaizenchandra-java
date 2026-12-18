# LeetCode 636 — Exclusive Time of Functions

## 1. Problem Statement

A single-threaded program logs starts and ends of n functions using `id:start:timestamp` or `id:end:timestamp`. A start occurs at the beginning of its time unit and an end at the end of its time unit. Return the total exclusive execution time per ID, counting each active unit only for the frame currently executing. Calls may be recursive.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 636 |
| Difficulty | Medium |
| Primary Pattern | Stack |
| Supporting Patterns | Event simulation, interval accounting |
| Data Structures | Primitive call stack and output array |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/exclusive-time-of-functions/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `n=2, logs=["0:start:0","1:start:2","1:end:5","0:end:6"]` | `[3,4]` | Parent 0 runs two units before and one after the child. |
| `n=1, logs=["0:start:3","0:end:3"]` | `[1]` | Starting and ending in one time unit consumes one. |

### Constraints

- `1 ≤ n ≤ 100`, and 2 through 500 events contain IDs in `[0,n)` and timestamps in `[0,10⁹]`.
- The log is a valid chronological call trace, with a matching end for each start. No two start events share a timestamp and no two end events share a timestamp.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

Between consecutive event boundaries, the thread executes only the top stack frame. Convert each inclusive end into the exclusive boundary immediately after it.

### 2.2 Pattern Recognition

Nested lifetimes on one thread are LIFO. The asymmetric start and end semantics require bookkeeping with time-unit boundaries rather than raw differences alone.

### 2.3 Optimal Strategy

Track the earliest unaccounted time and the call stack. On a start credit the old top up to but excluding the start time, then push. On an end credit the current top through the end timestamp, pop, and advance the boundary by one.

### 2.4 Why This Approach?

Charging each gap directly to its owner avoids subtracting durations later and handles recursive calls that share an ID.

## 3. Interview Explanation

I would simulate the call stack because this is a single thread and only the top frame runs. I keep a time boundary representing the next unit I have not credited. On a start event, the old top, if any, owns the time from that boundary up to the start timestamp, excluding the timestamp itself. Then I push the new frame and set the boundary to its start. On an end event, the current frame owns the end timestamp as well, so I add one to the difference before popping it. The next frame resumes at the following unit. The same ID can appear multiple times on the stack and all those contributions go into one total. Each log is parsed once, with stack storage bounded by the number of calls.

## 4. Step-by-Step Algorithm

1. Allocate one output counter per ID and a stack for pending calls.
2. Parse each log's ID, event type, and timestamp.
3. On start, credit any previous top with timestamp minus boundary, then push the ID and set the boundary to timestamp.
4. On end, pop the top and credit timestamp minus boundary plus one. Set the boundary to timestamp+1.
5. Return the per-ID totals.

## 5. Optimal Java Solution

```java
import java.util.List;

class Solution {
    public int[] exclusiveTime(int n, List<String> logs) {
        int[] totals = new int[n];
        int[] stack = new int[logs.size() / 2];
        int depth = 0;
        int boundary = 0;
        for (String log : logs) {
            int first = log.indexOf(':');
            int second = log.indexOf(':', first + 1);
            int id = Integer.parseInt(log, 0, first, 10);
            int time = Integer.parseInt(log, second + 1, log.length(), 10);
            if (log.charAt(first + 1) == 's') {
                if (depth > 0) {
                    totals[stack[depth - 1]] += time - boundary;
                }
                stack[depth++] = id;
                boundary = time;
            } else {
                totals[stack[--depth]] += time - boundary + 1;
                boundary = time + 1;
            }
        }
        return totals;
    }
}
```

### Code Explanation

The parser uses delimiter positions and parses integer ranges without allocating token strings. Idle time is dropped when a new start finds the stack empty.

## 6. Detailed Dry Run

### 6.1 Input

`n=2, logs=["0:start:0","1:start:2","1:end:5","0:end:6"]`.

### 6.2 Initial State

Stack empty, boundary 0, totals [0,0].

```mermaid
flowchart LR
    A["0 starts at 0"] -->|"Credit 0: two units"| B["1 starts at 2"]
    B -->|"Credit 1: four units"| C["1 ends at 5"]
    C -->|"Credit 0: one unit"| D["0 ends at 6"]
```

### 6.3 Execution Trace

| Event | Credited slice | Stack after | Boundary | Totals |
| --- | --- | --- | --- | --- |
| 0:start:0 | None | [0] | 0 | [0,0] |
| 1:start:2 | 0 gets [0,2) | [0,1] | 2 | [2,0] |
| 1:end:5 | 1 gets [2,6) | [0] | 6 | [2,4] |
| 0:end:6 | 0 gets [6,7) | [] | 7 | [3,4] |

### 6.4 Final State and Output

Return `[3,4]`.

## 7. Correctness Reasoning

The boundary always denotes the first not-yet-accounted unit. A start removes no active frames and credits the previously running frame exactly until the new frame begins. An end credits exactly until the frame stops, converting the inclusive end to an exclusive boundary, then resumes the caller. Consequently credited slices are disjoint and every active time unit is assigned to the correct top frame. Aggregating by ID yields the exclusive totals.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| One unit | `1, ["0:start:3","0:end:3"]` | `[1]` | End is inclusive. |
| Recursive | `1, ["0:start:0","0:start:2","0:end:2","0:end:3"]` | `[4]` | Multiple frames with same ID. |
| Idle gap | `2, ["0:start:0","0:end:0","1:start:3","1:end:3"]` | `[1,1]` | No credit during idle period. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Nested start/end events and one running owner imply a call stack.

### 9.2 Problem-Solving Mental Model

Assign elapsed half-open time slices to the old stack top before changing it.

### 9.3 Key Insight to Remember

End at time t means execution owns the unit at t, so the next boundary is t+1.

### 9.4 Common Mistakes and Pitfalls

Avoid treating an end as exclusive, and avoid crediting an idle gap.

### 9.5 Interviewer Expectations

Explain recursion, slice ownership, and the difference between start and end boundaries.

### 9.6 Pattern Transfer

Evaluate Reverse Polish Notation (150) also uses a primitive stack to follow nested evaluation order.

### 9.7 Memory Hook

Credit the running frame before the event changes the stack.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(T+n).** T is the total number of log characters. Parse every event once and initialize n totals.

### 10.2 Space Complexity

**O(L) auxiliary.** The primitive stack reserves L/2 slots for L events, while its active depth is at most the maximum nesting depth. **O(n) output.** Return one total per function ID.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(T+n) | T is the total number of log characters. Parse every event once and initialize n totals. |
| Auxiliary Space | O(L) | The primitive stack reserves L/2 slots for L events, while its active depth is at most the maximum nesting depth. |
| Output Space | O(n) | Return one total per function ID. |

## 11. Quick Revision Notes

- Pattern is event simulation with a call stack.
- Starts use t and ends advance to t+1.
- Time O(T+n). Auxiliary space O(L).
- Credit the running frame before the event changes the stack.

## 12. References

- [LeetCode 636 — Exclusive Time of Functions](https://leetcode.com/problems/exclusive-time-of-functions/description/)
