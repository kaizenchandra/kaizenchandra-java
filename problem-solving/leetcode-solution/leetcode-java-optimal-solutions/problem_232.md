# LeetCode 232 — Implement Queue using Stacks

## 1. Problem Statement

Implement MyQueue as a first-in, first-out queue using exactly two stacks. Supply push(x) to add to the rear, pop() to remove and return the front, peek() to return the front without removal, and empty() to test for no elements. Use only stack-top insertion, inspection, removal, size, or emptiness operations on the stacks.

### Problem Information

| Attribute | Details |
| --- | --- |
| LeetCode Number | 232 |
| Difficulty | Easy |
| Primary Pattern | Data Structure Design |
| Supporting Patterns | Stack reversal, amortized analysis |
| Data Structures | Two ArrayDeque stacks |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/implement-queue-using-stacks/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| push(1), push(2), peek(), pop(), empty() | 1, 1, false for the three results | After removing 1, 2 is still queued. |
| push(9), pop(), empty() | 9, true | Removing the last item empties both stacks. |

### Constraints

- 1 ≤ x ≤ 9, at most 100 total operation calls, and every pop and peek is valid.
- The follow-up asks for constant amortized operation time.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

Popping a batch from one stack and pushing it onto another reverses its order. If the batch was pushed in queue arrival order, its oldest element becomes the top of the second stack.

### 2.2 Pattern Recognition

The interface requires FIFO but the underlying tools are LIFO. Use a reversal to expose the oldest element and defer that work until the front is needed.

### 2.3 Optimal Strategy

Push onto the incoming stack. On pop or peek, if the outgoing stack is empty, transfer the entire incoming stack to it. Use the outgoing top as the queue front. The queue is empty when both stacks are empty.

### 2.4 Why This Approach?

A batch transfer exposes its oldest item first, and transferring only when needed avoids repeated reversal. Values that arrive later stay separate until all earlier values are removed.

## 3. Interview Explanation

I would keep one stack for arrivals and one stack for serving the front. Push always adds to the arrivals stack. When peek or pop needs a front and the serving stack is empty, I move every item from arrivals to serving. This reverses the batch, so its oldest item ends up on top. I can use that top for front operations until serving runs out. New pushes in the meantime stay in arrivals, behind all the items already waiting to be served. I test both stacks for emptiness. An individual front operation can transfer the whole batch, but each item can make that trip only once. Across any sequence, the total number of stack operations is linear, giving constant amortized time per queue operation.

## 4. Step-by-Step Algorithm

1. Initialize empty incoming and outgoing stacks.
2. In push(x), push x onto incoming.
3. Before pop or peek, if outgoing is empty, pop incoming until empty, pushing each item onto outgoing.
4. Pop or inspect the outgoing top as required.
5. In empty(), return whether both stacks are empty.

## 5. Optimal Java Solution

```java
import java.util.ArrayDeque;

class MyQueue {
    private final ArrayDeque<Integer> incoming;
    private final ArrayDeque<Integer> outgoing;

    public MyQueue() {
        incoming = new ArrayDeque<>();
        outgoing = new ArrayDeque<>();
    }

    public void push(int x) {
        incoming.push(x);
    }

    public int pop() {
        prepareFront();
        return outgoing.pop();
    }

    public int peek() {
        prepareFront();
        return outgoing.peek();
    }

    public boolean empty() {
        return incoming.isEmpty() && outgoing.isEmpty();
    }

    private void prepareFront() {
        if (outgoing.isEmpty()) {
            while (!incoming.isEmpty()) {
                outgoing.push(incoming.pop());
            }
        }
    }
}
```

### Code Explanation

Both deques are used exclusively through stack operations. The shared move helper transfers only when the outgoing stack is empty, which preserves the queue order across batches.

## 6. Detailed Dry Run

### 6.1 Input

push(1), push(2), peek(), push(3), pop(), pop(), pop(), empty().

### 6.2 Initial State

Both stacks are empty. In the table, stacks are shown top first.

```mermaid
flowchart LR
    A["Incoming top-first: 2, 1"] -->|pop 2 then 1| B["Outgoing top-first: 1, 2"]
    B -->|queue pop| C["Return 1 first"]
```

### 6.3 Execution Trace

| Operation | Incoming after | Outgoing after | Return |
| --- | --- | --- | --- |
| push(1) | [1] | [] | void |
| push(2) | [2,1] | [] | void |
| peek() | [] | [1,2] | 1 |
| push(3) | [3] | [1,2] | void |
| pop() | [3] | [2] | 1 |
| pop() | [3] | [] | 2 |
| pop() | [] | [] | 3 |
| empty() | [] | [] | true |

### 6.4 Final State and Output

The operations see or remove items in insertion order 1, 2, 3, and the queue ends empty.

## 7. Correctness Reasoning

The queue order is outgoing top-to-bottom followed by incoming bottom-to-top. This holds initially and is preserved by pushing to incoming. When outgoing is empty, moving every item reverses incoming, giving the same queue order in outgoing alone. When outgoing is nonempty its top is already the oldest item, so pop removes exactly the front and peek reads it without change. The sequence is empty exactly when both stacks are empty.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Initial empty | empty() | true | Constructor starts empty. |
| One item | push(9), peek(), pop(), empty() | 9, 9, true for the three results | Peek does not consume. |
| Interleaved batches | push(1), push(2), pop(), push(3), pop(), pop() | 1, 2, 3 for the pops | New values wait behind all outgoing values. |
| Repeated peek | push(5), peek(), peek() | 5, 5 for the peeks | The second read does not transfer again. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Look for implementation of FIFO using only LIFO operations and a cost requirement across an operation sequence.

### 9.2 Problem-Solving Mental Model

Think of the two stacks as two consecutive batches of one logical queue. Decide when reversal can preserve their relative age.

### 9.3 Key Insight to Remember

Only transfer when outgoing is empty, then serve its top.

### 9.4 Common Mistakes and Pitfalls

Do not transfer new arrivals into a nonempty outgoing stack. Check both stacks for empty.

### 9.5 Interviewer Expectations

State the sequence invariant and distinguish amortized cost from the cost of one transfer.

### 9.6 Pattern Transfer

Lazy batch reversal also supports persistent or functional queue implementations with the same FIFO invariant.

### 9.7 Memory Hook

Reverse arrivals only when the serving stack runs dry.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(1) amortized per operation.** push adds to one stack, empty checks both, and pop or peek transfers q items only when the output stack is empty. That individual transfer costs O(q), with at most one transfer per element across a sequence.

### 10.2 Space Complexity

**O(q) live values auxiliary.** The stacks together contain the queued elements. ArrayDeque backing capacity is bounded by the peak queue size over the operation sequence. **O(1) per call output.** Return an int, a boolean, or void as specified.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
| --- | --- | --- |
| Time Complexity | O(1) amortized per operation | push adds to one stack, empty checks both, and pop or peek transfers q items only when the output stack is empty. That individual transfer costs O(q), with at most one transfer per element across a sequence. |
| Auxiliary Space | O(q) live values | The stacks together contain the queued elements. ArrayDeque backing capacity is bounded by the peak queue size over the operation sequence. |
| Output Space | O(1) per call | Return an int, a boolean, or void as specified. |

## 11. Quick Revision Notes

- Pattern: deferred reversal across two stacks.
- Outgoing stores older items ready for FIFO removal.
- Each item transfers at most once.
- O(1) amortized per operation time, O(q) live values auxiliary space.
- Reverse arrivals only when the serving stack runs dry.

## 12. References

- [LeetCode 232 — Implement Queue using Stacks](https://leetcode.com/problems/implement-queue-using-stacks/description/)
