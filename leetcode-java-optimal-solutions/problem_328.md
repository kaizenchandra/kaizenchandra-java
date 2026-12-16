# LeetCode 328 — Odd Even Linked List

## 1. Problem Statement

Group nodes at odd one-based positions first, followed by nodes at even positions. Preserve relative order within each group. Use O(n) time and O(1) auxiliary space. Reuse the input nodes and return the resulting head.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 328 |
| Difficulty | Medium |
| Primary Pattern | Linked List Manipulation |
| Supporting Patterns | Stable partition by index |
| Data Structures | Two tails and even head |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/odd-even-linked-list/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `[1,2,3,4,5]` | `[1,3,5,2,4]` | Positions 1,3,5 precede positions 2,4. |
| `[2,1,3,5,6,4,7]` | `[2,3,6,7,1,5,4]` | Parity depends on positions rather than values. |

### Constraints

- There are 0 through 10,000 nodes with values in `[−10⁶,10⁶]`.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

Odd and even nodes occur alternately. Build both stable chains in place by making each group's tail skip the next node of the other group.

### 2.2 Pattern Recognition

A stable positional split on a singly linked list can maintain one tail per group and preserve the second group's head.

### 2.3 Optimal Strategy

Start odd at head and even at its successor. In each iteration connect odd to the next odd node, then even to the next even node. Append the saved even head to the final odd tail.

### 2.4 Why This Approach?

Both partitions maintain original order while consuming each position only once. No replacement nodes or size pass is required.

## 3. Interview Explanation

I would maintain two chains, one for original odd positions and one for original even positions. I start the odd tail at the head and the even tail at the second node, remembering the second node as the eventual start of the even chain. If the even tail has a successor, that successor is the next odd node, so I connect the odd tail to it. I then connect the even tail to the node after this new odd node, which is either the next even node or null. That advances both chains in their original order. Once there is no additional odd node to attach, I connect the final odd tail to the saved even head. The algorithm uses one scan and constant auxiliary space.

## 4. Step-by-Step Algorithm

1. Return null for empty input. Set the odd cursor to head, the even cursor to head.next, and save the even head.
2. While even and its next node exist, link odd.next to even.next and move odd forward.
3. Link even.next to the new odd.next and advance even.
4. After the loop attach the saved even head after the last odd and return head.

## 5. Optimal Java Solution

```java
class Solution {
    public ListNode oddEvenList(ListNode head) {
        if (head == null) {
            return null;
        }
        ListNode odd = head;
        ListNode evenHead = head.next;
        ListNode even = evenHead;
        while (even != null && even.next != null) {
            odd.next = even.next;
            odd = odd.next;
            even.next = odd.next;
            even = even.next;
        }
        odd.next = evenHead;
        return head;
    }
}
```

### Code Explanation

The guard ensures the next odd node exists. The even link can become null. Saving its head before mutation makes the final concatenation possible.

## 6. Detailed Dry Run

### 6.1 Input

`[1,2,3,4,5]`.

### 6.2 Initial State

Odd tail is 1, even tail and saved even head are 2.

```mermaid
flowchart LR
    A["Original 1→2→3→4→5"] --> B["Odd chain 1→3→5"]
    A --> C["Even chain 2→4"]
    B --> D["Attach after node 5"]
    C --> D
```

### 6.3 Execution Trace

| Iteration | Odd rewrite | Even rewrite | New tails |
| --- | --- | --- | --- |
| 1 | 1.next=3 | 2.next=4 | 3,4 |
| 2 | 3.next=5 | 4.next=null | 5,null |
| Join | 5.next=2 | None | Odd group followed by even group |

### 6.4 Final State and Output

Return `[1,3,5,2,4]`.

## 7. Correctness Reasoning

Before each iteration, each tail is the last included node of its parity, and the next node after the even tail in the original order is the next odd node. Updating the odd and even links extends the respective chains in the original positions without skipping candidates. The loop stops when no next odd remains, so both stable groups are complete. Their concatenation has the requested order.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Empty | `[]` | `[]` | Null guard. |
| One node | `[1]` | `[1]` | Even head is null. |
| Even length | `[1,2,3,4]` | `[1,3,2,4]` | Last node is even. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Positional parity forms two interleaved, stable streams.

### 9.2 Problem-Solving Mental Model

Keep the next unprocessed nodes available by updating the odd side before following the new odd node's successor.

### 9.3 Key Insight to Remember

Each tail hops across the next node of the opposite parity.

### 9.4 Common Mistakes and Pitfalls

Do not use value parity. Preserve the even head and guard access to even.next.

### 9.5 Interviewer Expectations

Explain the mutation order and why the final even chain is terminated for either input length parity.

### 9.6 Pattern Transfer

Partition List (86) similarly builds and joins two stable linked groups using a different classification rule.

### 9.7 Memory Hook

Build the odd chain, build the even chain, then concatenate.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(n).** Each loop advances both tails across at most n nodes, and the final append is constant work.

### 10.2 Space Complexity

**O(1) auxiliary.** Reuse the nodes with three working references. **O(1) output.** Return a reference to the original head or null.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(n) | Each loop advances both tails across at most n nodes, and the final append is constant work. |
| Auxiliary Space | O(1) | Reuse the nodes with three working references. |
| Output Space | O(1) | Return a reference to the original head or null. |

## 11. Quick Revision Notes

- Pattern: stable linked-list partition.
- Use one-based position parity.
- Remember the even head through rewiring.
- Bounds: O(n) time and O(1) space.
- Hook: hop by parity, then join.
- Time O(n). Auxiliary space O(1).
- Build the odd chain, build the even chain, then concatenate.

## 12. References

- [LeetCode 328 — Odd Even Linked List](https://leetcode.com/problems/odd-even-linked-list/description/)
