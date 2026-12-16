# LeetCode 225 — Implement Stack using Queues

## 1. Problem Statement

Implement `MyStack` with `push(int x)`, `int pop()`, `int top()`, and `boolean empty()`, using standard queue operations only: append at back, inspect or remove front, and size/emptiness queries. The stack must remove and inspect the most recently inserted remaining value first.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 225 |
| Difficulty | Easy |
| Primary Pattern | Data Structure Design |
| Supporting Patterns | Queue rotation, LIFO invariant |
| Data Structures | ArrayDeque used as a FIFO queue |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/implement-stack-using-queues/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `push(1), push(2), top(), pop(), empty()` | `2,2,false` for non-void calls | The most recent value is at the logical top. |
| `empty(), push(7), pop(), empty()` | `true,7,true` for non-void calls | A pop can drain the stack. |

### Constraints

- `1 ≤ x ≤ 9`; at most 100 operations are called. Every pop and top call is valid.
- The follow-up asks whether a single queue is sufficient.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

Make the queue front represent the stack top by rotating older elements behind every new push.

### 2.2 Pattern Recognition

The challenge is adapting incompatible removal orders. Moving each previous front to the back preserves the old order while letting the newly appended value become first.

### 2.3 Optimal Strategy

Before pushing, snapshot the queue size. Append the new value and perform that many front-to-back rotations. Pop and top operate directly on the front.

### 2.4 Why This Approach?

One queue suffices and frequent reads and pops are constant time. The entire order conversion is localized to push.

## 3. Interview Explanation

I would use one queue and keep it in stack order, meaning the queue front is the newest remaining value. A push appends the new item at the back, so I need to move it to the front using only legal queue operations. I save how many old items there are, append the new value, and move each old item from the front to the back exactly once. The new value is then at the front, and the old items are still in their original newest-to-oldest order behind it. That makes pop and top ordinary front operations and empty a queue check. Push costs linear time in the current size, while the other operations take constant time. The single queue uses linear space.

## 4. Step-by-Step Algorithm

1. Initialize an empty FIFO queue.
2. On push, remember the existing queue size and append the new value.
3. Remove and append the front entry once per older element.
4. On pop remove front, on top inspect front, and on empty check queue emptiness.

## 5. Optimal Java Solution

```java
import java.util.ArrayDeque;

class MyStack {
    private final ArrayDeque<Integer> queue = new ArrayDeque<>();

    public void push(int x) {
        int oldSize = queue.size();
        queue.addLast(x);
        for (int i = 0; i < oldSize; i++) {
            queue.addLast(queue.removeFirst());
        }
    }

    public int pop() {
        return queue.removeFirst();
    }

    public int top() {
        return queue.getFirst();
    }

    public boolean empty() {
        return queue.isEmpty();
    }
}
```

### Code Explanation

The ArrayDeque is used only via permitted queue operations. Capturing the old size before append avoids rotating the new item past the front.

## 6. Detailed Dry Run

### 6.1 Input

`push(1), push(2), push(3), top(), pop(), top()`.

### 6.2 Initial State

Queue empty, shown front first.

```mermaid
flowchart LR
    A["Front first: 2,1"] -->|"Append 3"| B["2,1,3"]
    B -->|"Rotate the two old items"| C["3,2,1"]
```

### 6.3 Execution Trace

| Operation | Before rotations | Queue after | Return |
| --- | --- | --- | --- |
| push(1) | [1] | [1] | — |
| push(2) | [1,2] | [2,1] | — |
| push(3) | [2,1,3] | [3,2,1] | — |
| top | — | [3,2,1] | 3 |
| pop | — | [2,1] | 3 |
| top | — | [2,1] | 2 |

### 6.4 Final State and Output

The return sequence is 3,3,2.

## 7. Correctness Reasoning

The invariant holds for an empty queue. Before a push, existing values are ordered newest-to-oldest. After appending a new value to the back, rotating exactly the old size places the new value at the front followed by the same old order. Removing or inspecting that front has the required stack semantics and leaves the invariant intact.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Empty constructor | `empty()` | `true` | No items. |
| Repeated scores | `push(2),push(2),pop(),pop()` | `2,2` | Preserve both occurrences. |
| Interleaved | `push(1),push(2),pop(),push(3),top()` | `2,3` | Rotation uses current size. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

A queue can rotate only with pop-front and append-back, which is sufficient to reposition a new item.

### 9.2 Problem-Solving Mental Model

Choose an invariant that makes every removal correct, and then restore it after a push.

### 9.3 Key Insight to Remember

Rotating exactly the number of old entries preserves their relative order.

### 9.4 Common Mistakes and Pitfalls

Never call removeLast or getLast. Do not rotate based on the new size.

### 9.5 Interviewer Expectations

Demonstrate the invariant across pushes and pops and state the asymmetric operation costs.

### 9.6 Pattern Transfer

Implement Queue using Stacks (232) transforms the same two access disciplines in the opposite direction.

### 9.7 Memory Hook

Push to the back, rotate all old entries behind it.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**Constructor O(1), push O(n+1) amortized, pop/top/empty O(1).** With n existing items, push performs n queue rotations after append. Backing array growth is amortized. Other operations inspect or remove the front.

### 10.2 Space Complexity

**O(n) auxiliary.** One queue holds all current entries. **O(1) per query output.** Return one value or boolean.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | Constructor O(1), push O(n+1) amortized, pop/top/empty O(1) | With n existing items, push performs n queue rotations after append. Backing array growth is amortized. Other operations inspect or remove the front. |
| Auxiliary Space | O(n) | One queue holds all current entries. |
| Output Space | O(1) per query | Return one value or boolean. |

## 11. Quick Revision Notes

- Pattern is one FIFO with costly push and constant-time front operations.
- Queue front always equals stack top.
- Time Constructor O(1), push O(n+1) amortized, pop/top/empty O(1). Auxiliary space O(n).
- Push to the back, rotate all old entries behind it.

## 12. References

- [LeetCode 225 — Implement Stack using Queues](https://leetcode.com/problems/implement-stack-using-queues/description/)
