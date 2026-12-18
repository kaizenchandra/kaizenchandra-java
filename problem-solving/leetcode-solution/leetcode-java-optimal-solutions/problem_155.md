# LeetCode 155 — Min Stack

## 1. Problem Statement

Implement `MinStack` with operations `push(val)`, `pop()`, `top()`, and `getMin()`. The constructor starts empty. Each operation takes constant time, and `getMin()` returns the smallest value still in the stack. Pop removes exactly the most recently pushed live value.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 155 |
| Difficulty | Medium |
| Primary Pattern | Data Structure Design |
| Supporting Patterns | Stack; prefix minimum |
| Data Structures | Singly linked stack with cached minima |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/min-stack/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `push(-2), push(0), push(-3), getMin(), pop(), top(), getMin()` | `null,null,null,-3,null,0,-2` | Removing −3 restores the previous minimum. |
| `push(2), push(2), pop(), getMin()` | `null,null,null,2` | Both copies are independent. |

### Constraints

- Values fill the signed int range. Pop, top, and minimum are only requested on nonempty stacks.
- There are at most 30,000 calls across the operations.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

Each stored stack level can remember the minimum of the stack when that level was pushed. Popping restores the preceding level's minimum without recomputing it.

### 2.2 Pattern Recognition

The aggregate must support append and rollback at one end, and the minimum can be incrementally combined with a single new value.

### 2.3 Optimal Strategy

Store each value and the minimum at or below it in one immutable linked entry. The top reference is the only mutable stack state.

### 2.4 Why This Approach?

A constant amount of pointer and field work suffices per operation. The linked representation needs no resizing, and prefix minima naturally handle duplicates and signed extremes.

## 3. Interview Explanation

The challenge is not finding a smaller value on push; it's knowing what the minimum was before that value arrived when I pop it. I'll store that history alongside the stack entries. Each entry carries its own value, the minimum of the entire stack through that entry, and a link to the previous top. On push I compare the new value with the old top's minimum and store the smaller one. On pop I move the top pointer back, which restores the previous minimum automatically. The top and minimum operations then read the corresponding fields from the current entry. Each operation touches a constant number of fields, and the storage grows by one entry per live value.

## 4. Step-by-Step Algorithm

1. Start with a null top reference.
2. On push, compute the new minimum from the value and the previous top, then make a new entry linked to that top.
3. On pop, replace the top with its predecessor.
4. Return the value or recorded minimum at top for the corresponding query.

## 5. Optimal Java Solution

```java
class MinStack {
    private static class Entry {
        final int value;
        final int minimum;
        final Entry previous;

        Entry(int value, int minimum, Entry previous) {
            this.value = value;
            this.minimum = minimum;
            this.previous = previous;
        }
    }

    private Entry top;

    public MinStack() {
    }

    public void push(int val) {
        int minimum = top == null ? val : Math.min(val, top.minimum);
        top = new Entry(val, minimum, top);
    }

    public void pop() {
        top = top.previous;
    }

    public int top() {
        return top.value;
    }

    public int getMin() {
        return top.minimum;
    }
}
```

### Code Explanation

The first entry uses its own value as its minimum. Each entry's fields are final, so a stack level's summary cannot be altered by later pushes.

## 6. Detailed Dry Run

### 6.1 Input

`push(3), push(1), push(1), push(-2), pop(), getMin(), pop(), getMin()`.

### 6.2 Initial State

Top is null.

```mermaid
flowchart LR
    X["Top: value -2, minimum -2"] --> A["Value 1, minimum 1"]
    A --> B["Value 1, minimum 1"]
    B --> C["Value 3, minimum 3"]
```

### 6.3 Execution Trace

| Operation | Stack entries top-to-bottom as (value, minimum) | Query output |
| --- | --- | --- |
| push(3) | `[(3,3)]` | — |
| push(1) | `[(1,1),(3,3)]` | — |
| push(1) | `[(1,1),(1,1),(3,3)]` | — |
| push(-2) | `[(-2,-2),(1,1),(1,1),(3,3)]` | — |
| pop(), getMin() | `[(1,1),(1,1),(3,3)]` | 1 |
| pop(), getMin() | `[(1,1),(3,3)]` | 1 |

### 6.4 Final State and Output

Both queries return 1 because a copy remains at the top in each state.

## 7. Correctness Reasoning

At every live entry, its stored minimum is the minimum of that entry and all its predecessors. For the first push this is the value itself. For later pushes, comparing with the prior top's minimum establishes the invariant for the new entry and changes no earlier entry. Pop exposes a predecessor for which the invariant already holds. Thus the top field returns the actual last item and the cached minimum returns the current stack minimum.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Signed extremes | `push(2147483647), push(-2147483648), getMin()` | `-2147483648` | Comparison avoids overflow. |
| Equal minima | Push 4 twice, pop once, query | `4` | Duplicate levels remain independent. |
| Pop to empty and restart | Push 1, pop, push 8, query | `8` | No stale minimum after emptying. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

The stack requires a historical aggregate that must roll back alongside its LIFO entries.

### 9.2 Problem-Solving Mental Model

Give each stack level enough information that discarding later levels needs no recalculation.

### 9.3 Key Insight to Remember

The previous top already remembers the answer after a pop.

### 9.4 Common Mistakes and Pitfalls

A single global minimum cannot recover a higher value after popping the only minimum. Arithmetic encoding using int can overflow for extreme values.

### 9.5 Interviewer Expectations

Explain cached state and show how equal minima and empty-to-nonempty transitions work.

### 9.6 Pattern Transfer

A stack can cache other prefix aggregates when each new value can be combined with the prior aggregate in constant work.

### 9.7 Memory Hook

Store a minimum at every level, then pop both together.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(1) worst case per operation.** Push creates one node, pop changes one reference, and reads use fields of the top node. The constructor also uses constant work.

### 10.2 Space Complexity

**O(n) auxiliary.** One linked entry per live stack value. **O(1) per read output.** top and getMin return scalar values.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(1) worst case per operation | Push creates one node, pop changes one reference, and reads use fields of the top node. The constructor also uses constant work. |
| Auxiliary Space | O(n) | One linked entry per live stack value. |
| Output Space | O(1) per read | top and getMin return scalar values. |

## 11. Quick Revision Notes

- Pattern and state — linked stack with prefix minimum per entry.
- Invariant — every entry knows the minimum from itself through the bottom.
- Boundary — the first push sets its own minimum.
- Pitfall — preserve each occurrence of a duplicate minimum.
- Time O(1) worst case per operation. Auxiliary space O(n).
- Store a minimum at every level, then pop both together.

## 12. References

- [LeetCode 155 — Min Stack](https://leetcode.com/problems/min-stack/description/)
