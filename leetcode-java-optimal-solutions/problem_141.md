# LeetCode 141 — Linked List Cycle

## 1. Problem Statement

Return whether repeatedly following next links from the head of a singly linked list revisits a node. The judge uses pos to describe a cycle in serialized inputs, but the method receives only head. Match node identity, not values, and preserve the list.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 141 |
| Difficulty | Easy |
| Primary Pattern | Fast and Slow Pointers |
| Supporting Patterns | Floyd cycle detection |
| Data Structures | Singly linked list and two references |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/linked-list-cycle/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `[3,2,0,-4], pos=1` | true | The last link points back to the second node. |
| `[1], pos=-1` | false | The only next link is null. |

### Constraints

- There are 0 through 10,000 nodes and values lie between `-10^5` and `10^5`.
- pos is −1 or a valid node index and is not a method argument.
- The follow-up requests constant auxiliary memory.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

On a cycle, a pointer moving two links per turn gains one link per turn on a pointer moving one. Their relative position must eventually become zero modulo the cycle length.

### 2.2 Pattern Recognition

The task asks about revisit in a deterministic singly linked walk. Floyd's two-speed method avoids recording visited nodes.

### 2.3 Optimal Strategy

Advance both references from head at different speeds. Compare them only after movement. Return true on a meeting or false if the fast pointer cannot continue.

### 2.4 Why This Approach?

A meeting needs only identity comparison, and an empty or terminating chain is detected through null guards.

## 3. Interview Explanation

I’ll follow the next links with two pointers. The slow pointer takes one step each time and the fast one takes two. First I’ll check that fast can safely make both steps. If the list ends, fast eventually reaches null or a node with no next link, so there is no cycle. If there is a cycle, both pointers eventually enter it. Then fast gains one position on slow per round when measured around the cycle, so they must land on the same node. I compare their references after each move, because they start at the same node by initialization. This takes linear time and uses constant space without changing any links.

## 4. Step-by-Step Algorithm

1. Initialize slow and fast to head.
2. While fast and fast.next are non-null, advance slow by one link and fast by two.
3. Return true if their references match after advancing.
4. Return false if fast can no longer make the required steps.

## 5. Optimal Java Solution

```java
class Solution {
    public boolean hasCycle(ListNode head) {
        ListNode slow = head;
        ListNode fast = head;
        while (fast != null && fast.next != null) {
            slow = slow.next;
            fast = fast.next.next;
            if (slow == fast) {
                return true;
            }
        }
        return false;
    }
}
```

### Code Explanation

The short-circuit guard protects the two-link advance. Equality compares object references, so repeated values cannot cause a false cycle.

## 6. Detailed Dry Run

### 6.1 Input

`[3,2,0,-4], pos=1`, using indices 0 through 3.

### 6.2 Initial State

Both pointers at index 0. The next link from index 3 goes to index 1.

```mermaid
flowchart LR
    A["Index 0"] --> B["Index 1"]
    B --> C["Index 2"]
    C --> D["Index 3"]
    D --> B
```

### 6.3 Execution Trace

| Round | Slow index | Fast index | Meeting? |
| --- | --- | --- | --- |
| 1 | 1 | 2 | No |
| 2 | 2 | 1 | No |
| 3 | 3 | 3 | Yes |

### 6.4 Final State and Output

Return true on the shared node at index 3.

## 7. Correctness Reasoning

Without a cycle, every successive node lies at a different path position until null. After any positive number of iterations, the two non-null pointers have traveled different distances, so they cannot meet; fast eventually cannot continue. With a cycle, each pointer eventually enters it. The relative offset modulo its length advances by one per round, so zero occurs within one full cycle after both are inside. The observed reference equality therefore certifies a cycle.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Empty | `[],pos=-1` | false | The first guard fails. |
| Self-cycle | `[1],pos=0` | true | One round meets. |
| Duplicate values without cycle | `[2,2],pos=-1` | false | Identity comparison matters. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

A deterministic linked successor can revisit an object, and output is just existence.

### 9.2 Problem-Solving Mental Model

Compare the two path lengths on a chain and their difference modulo a loop.

### 9.3 Key Insight to Remember

Once both are in the loop, each round gains one relative step.

### 9.4 Common Mistakes and Pitfalls

Checking equality at the starting position always reports a meeting. Dereferencing fast.next without checking fast fails on empty inputs.

### 9.5 Interviewer Expectations

Prove both terminating and cyclic behavior and account for constant memory.

### 9.6 Pattern Transfer

LeetCode 202 — Happy Number runs the same two-speed cycle detection on a computed successor rather than an explicit next link.

### 9.7 Memory Hook

Move one and two; meet in a loop or stop at null.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(n) worst case.** With n distinct nodes reachable from head, traversal either reaches null or crosses a finite prefix and detects a meeting within one cycle length.

### 10.2 Space Complexity

**O(1) auxiliary.** Store two node references. **O(1) output.** Return a boolean.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(n) worst case | With n distinct nodes reachable from head, traversal either reaches null or crosses a finite prefix and detects a meeting within one cycle length. |
| Auxiliary Space | O(1) | Store two node references. |
| Output Space | O(1) | Return a boolean. |

## 11. Quick Revision Notes

- Pattern and state — Floyd slow and fast references.
- Invariant — slow travels one edge per round and fast two.
- Boundary — an empty list is acyclic.
- Pitfall — compare node references after movement.
- Time O(n) worst case. Auxiliary space O(1).
- Move one and two; meet in a loop or stop at null.

## 12. References

- [LeetCode 141 — Linked List Cycle](https://leetcode.com/problems/linked-list-cycle/description/)
