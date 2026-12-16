# LeetCode 25 — Reverse Nodes in k-Group

## 1. Problem Statement

Reverse each consecutive full group of k nodes in a singly linked list. Leave any final group shorter than k in its original order. Return the new head by changing next links and preserving every node value.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 25 |
| Difficulty | Hard |
| Primary Pattern | Linked List Manipulation |
| Supporting Patterns | Window boundaries; iterative reversal |
| Data Structures | Singly linked list and dummy head |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/reverse-nodes-in-k-group/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `[1,2,3,4,5], k=2` | `[2,1,4,3,5]` | Two full pairs reverse and the last singleton stays. |
| `[1,2,3,4,5], k=3` | `[3,2,1,4,5]` | The final two nodes remain in place. |

### Constraints

- `1 <= k <= n <= 5000`, where n is the node count.
- `0 <= Node.val <= 1000`. The follow-up requests constant auxiliary storage.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

A group must be proven complete before its first link is changed. Once its exclusive successor is known, that node can be the starting predecessor of the local reversal.

### 2.2 Pattern Recognition

The specification separates local reversals from an untouched incomplete tail. Find each fixed-size boundary first, then apply standard linked-list reversal within it.

### 2.3 Optimal Strategy

Use a dummy to point before the active group. Probe k links from that predecessor. If a full group exists, reverse links until its exclusive successor, reconnect the new group head, and advance the predecessor to the old group head, now its tail.

### 2.4 Why This Approach?

Probing first avoids undoing partial reversals. Starting the reversal with the successor already connects the new tail to the untouched suffix.

## 3. Interview Explanation

I'll keep a pointer immediately before the group I'm about to process. Before changing anything, I walk k links to check whether the group is complete. If I run out of nodes, the remaining tail already has the required order, so I can return. Otherwise I remember the node immediately after the group. I reverse exactly those k links, starting my previous pointer at that successor so the old head already connects to the rest when it becomes the tail. Then I link the previous group to the new head and use the new tail as my predecessor for the next group. A dummy simplifies the first splice. Each node is inspected only a constant number of times, so the time is linear and the extra space is constant.

## 4. Step-by-Step Algorithm

1. Return the input directly for k = 1. Otherwise connect a dummy to the head and set it as the predecessor.
2. Walk k nodes from the predecessor. Return the dummy's next if the group is incomplete.
3. Save the old group head and the successor after the k-th node. Reverse only the group using the successor as the initial previous link.
4. Point the predecessor at the new group head and use the old group head as the predecessor for the next group.

## 5. Optimal Java Solution

```java
class Solution {
    public ListNode reverseKGroup(ListNode head, int k) {
        if (k == 1) {
            return head;
        }
        ListNode dummy = new ListNode(0);
        dummy.next = head;
        ListNode before = dummy;

        while (true) {
            ListNode last = before;
            for (int count = 0; count < k && last != null; count++) {
                last = last.next;
            }
            if (last == null) {
                return dummy.next;
            }

            ListNode first = before.next;
            ListNode after = last.next;
            ListNode previous = after;
            ListNode current = first;
            while (current != after) {
                ListNode next = current.next;
                current.next = previous;
                previous = current;
                current = next;
            }

            before.next = last;
            before = first;
        }
    }
}
```

### Code Explanation

`after` is a stable exclusive boundary, even while internal pointers change. The k-th node becomes the new head, and `first` is saved before reversal because it becomes the next splice point.

## 6. Detailed Dry Run

### 6.1 Input

`head = [1,2,3,4,5,6,7,8]`, `k = 3`.

### 6.2 Initial State

Dummy points to 1. The predecessor is the dummy and the finalized prefix is empty.

```mermaid
flowchart LR
    D["Dummy"] --> C["3, new head"] --> B["2"] --> A["1, new tail"] --> E["4, exclusive successor"]
```

### 6.3 Execution Trace

| Group probe | Exclusive successor | Updates in order | Chain after splice |
| --- | --- | --- | --- |
| 1,2,3 | 4 | 1→4, 2→1, 3→2, dummy→3 | `[3,2,1,4,5,6,7,8]` |
| 4,5,6 | 7 | 4→7, 5→4, 6→5, 1→6 | `[3,2,1,6,5,4,7,8]` |
| 7,8, then null | — | Return without touching the two-node remainder. | `[3,2,1,6,5,4,7,8]` |

### 6.4 Final State and Output

The first two groups reverse and nodes 7 and 8 retain their original order.

## 7. Correctness Reasoning

Before a probe, the prefix through the predecessor contains precisely the finalized reversed full groups, followed by the unprocessed original suffix. An incomplete probe changes no links. In a full group, the reversal loop makes the processed part point backward and ultimately to the saved successor, while its current reference retains the unread part. At the boundary the former k-th node is the group head. Reconnecting the predecessor and moving it to the new tail restores the outer invariant. Termination therefore produces the correct order for every full group and the untouched remainder.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Unit group | `[1,2], k=1` | `[1,2]` | No mutation required. |
| Whole list | `[1,2,3], k=3` | `[3,2,1]` | The exclusive successor may be null. |
| One extra node | `[1,2,3,4,5], k=2` | `[2,1,4,3,5]` | Short tail is preserved. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Only full groups reverse and every change must preserve the list's original nodes.

### 9.2 Problem-Solving Mental Model

Identify the two links crossing the group boundary and plan their values before mutating internal links.

### 9.3 Key Insight to Remember

Probe first, then reverse up to an exclusive successor that also anchors the new tail.

### 9.4 Common Mistakes and Pitfalls

Reversing during the probe may damage the shorter tail. Using the old predecessor after the splice can process the same group again.

### 9.5 Interviewer Expectations

Explain group completion first, both boundary reconnections, and pointer identity preservation.

### 9.6 Pattern Transfer

LeetCode 206 — Reverse Linked List uses the same inner pointer operation when the exclusive successor is null.

### 9.7 Memory Hook

Check k, reverse to the boundary, advance the splice point.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**Θ(n) worst case.** Full groups are scanned once to locate their boundary and once to reverse. The final partial group is scanned at most once. k = 1 returns immediately.

### 10.2 Space Complexity

**O(1) auxiliary.** A dummy and a fixed number of node references suffice. **O(1) additional output.** The output reuses all original nodes.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | Θ(n) worst case | Full groups are scanned once to locate their boundary and once to reverse. The final partial group is scanned at most once. k = 1 returns immediately. |
| Auxiliary Space | O(1) | A dummy and a fixed number of node references suffice. |
| Output Space | O(1) additional | The output reuses all original nodes. |

## 11. Quick Revision Notes

- Pattern and state — group predecessor and fixed exclusive successor.
- Invariant — every group before the predecessor is finalized.
- Boundary — fewer than k remaining nodes means stop.
- Pitfall — the old head is the new tail.
- Time Θ(n) worst case. Auxiliary space O(1).
- Check k, reverse to the boundary, advance the splice point.

## 12. References

- [LeetCode 25 — Reverse Nodes in k-Group](https://leetcode.com/problems/reverse-nodes-in-k-group/description/)
