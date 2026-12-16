# LeetCode 19 — Remove Nth Node From End of List

## 1. Problem Statement

Remove the n-th node from the end of a nonempty singly linked list and return the resulting head. The last node is first from the end. Use next-link rewiring to remove the target, which may be the head.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 19 |
| Difficulty | Medium |
| Primary Pattern | Fast and Slow Pointers |
| Supporting Patterns | Linked List Manipulation; dummy head |
| Data Structures | Singly linked list |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/remove-nth-node-from-end-of-list/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `[1,2,3,4,5], n=2` | `[1,2,3,5]` | The second node from the end is 4. |
| `[1], n=1` | `[]` | The sole node is removed. |

### Constraints

- The list size s satisfies `1 <= s <= 30`, `1 <= n <= s`, and values lie in `[0,100]`.
- The follow-up asks for a one-pass solution.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

A lead pointer n links ahead of a lagging pointer lets the lagging pointer find the target's predecessor exactly when the lead reaches the final node.

### 2.2 Pattern Recognition

A rank from the tail in a one-way list suggests a fixed gap, because the total length is unknown during the initial traversal.

### 2.3 Optimal Strategy

Start both pointers at a dummy before the head. Advance the lead pointer n times, then move both while the lead has a successor. Splice out the successor of the lagging pointer.

### 2.4 Why This Approach?

The lead and lag roles find the predecessor without a length-counting pass. A dummy handles deleting the original head with the same splice.

## 3. Interview Explanation

I need the predecessor of the node that is n places from the end. Since the list only points forward, I'll create a fixed gap with two pointers. I start both at a dummy node and move the lead pointer n links forward. Then I move both pointers together until the lead is on the final node. At that moment the lagging pointer is n links before the end, so its next node is the one I need to remove. If the target is the head, the lagging pointer will still be the dummy and the exact same splice works. The lead makes one traversal and I keep a constant number of references.

## 4. Step-by-Step Algorithm

1. Link a dummy node to head and point lead and previous at the dummy.
2. Advance lead exactly n links.
3. While lead has a next node, advance both lead and previous.
4. Set previous.next to its current successor's next. Return the dummy's next.

## 5. Optimal Java Solution

```java
class Solution {
    public ListNode removeNthFromEnd(ListNode head, int n) {
        ListNode dummy = new ListNode(0);
        dummy.next = head;
        ListNode lead = dummy;
        ListNode previous = dummy;

        for (int i = 0; i < n; i++) {
            lead = lead.next;
        }
        while (lead.next != null) {
            lead = lead.next;
            previous = previous.next;
        }

        previous.next = previous.next.next;
        return dummy.next;
    }
}
```

### Code Explanation

`lead.next != null` stops with lead at the last real node, rather than after it. The fixed distance then places `previous` immediately before the target.

## 6. Detailed Dry Run

### 6.1 Input

`head = [1,2,3,4,5], n = 2`.

### 6.2 Initial State

Both pointers are at the dummy. After two lead-only steps, lead is at 2 and previous is at the dummy.

```mermaid
flowchart LR
    D["Dummy"] --> A["1"] --> B["2"] --> C["3, predecessor"]
    C -. "old next" .-> E["4, removed"]
    E --> F["5, lead"]
    C -->|new next| F
```

### 6.3 Execution Trace

| Event | Lead | Previous | Meaning |
| --- | --- | --- | --- |
| Gap established | 2 | dummy | Two links apart. |
| Move both | 3 | 1 | Gap preserved. |
| Move both | 4 | 2 | Gap preserved. |
| Move both | 5 | 3 | Lead is last. |
| Splice | 5 | 3 | Rewire 3→5, skipping 4. |

### 6.4 Final State and Output

Return the chain `[1,2,3,5]` with its original surviving nodes.

## 7. Correctness Reasoning

The two pointers stay n links apart after initialization. If positions are numbered 0 for the dummy and 1 through s for real nodes, lead ends at s and previous at s−n. Its successor is position s−n+1, the n-th node from the end. Rewiring that predecessor retains all other nodes in order. The dummy provides an ordinary predecessor when s−n is zero.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Remove head | `[1,2,3], n=3` | `[2,3]` | The lagging pointer stays at dummy. |
| Remove tail | `[1,2,3], n=1` | `[1,2]` | The replacement next is null. |
| Singleton | `[1], n=1` | `[]` | New head is null. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Tail-relative position and only forward links favor a distance invariant.

### 9.2 Problem-Solving Mental Model

Decide whether the lagging pointer must stop on the target or one node before it, then select the lead stopping condition.

### 9.3 Key Insight to Remember

A lead pointer on the last node places the lagging pointer at the predecessor when the gap is n.

### 9.4 Common Mistakes and Pitfalls

Advancing lead beyond null while preserving this gap puts the lagging pointer one node too far. Ignoring head deletion misses the absence of a real predecessor.

### 9.5 Interviewer Expectations

Show the index arithmetic and trace the n equals list length case.

### 9.6 Pattern Transfer

A fast and slow pointer gap can find other tail-relative positions before truncating or splitting a linked list.

### 9.7 Memory Hook

Set an n-link gap and stop the leader at the tail.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**Θ(s) worst case.** Across the initial gap and paired traversal, the lead cursor crosses the s-node list once.

### 10.2 Space Complexity

**O(1) auxiliary.** Use a dummy and two node references. **O(1) additional output.** Return one reference to the modified input chain.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | Θ(s) worst case | Across the initial gap and paired traversal, the lead cursor crosses the s-node list once. |
| Auxiliary Space | O(1) | Use a dummy and two node references. |
| Output Space | O(1) additional | Return one reference to the modified input chain. |

## 11. Quick Revision Notes

- Pattern and state — fixed-gap pointers and dummy predecessor.
- Invariant — lead is n links ahead.
- Boundary — deleting the head uses the dummy.
- Pitfall — stop when lead.next is null.
- Time Θ(s) worst case. Auxiliary space O(1).
- Set an n-link gap and stop the leader at the tail.

## 12. References

- [LeetCode 19 — Remove Nth Node From End of List](https://leetcode.com/problems/remove-nth-node-from-end-of-list/description/)
