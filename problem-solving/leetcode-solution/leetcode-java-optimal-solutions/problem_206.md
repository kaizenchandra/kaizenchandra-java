# LeetCode 206 — Reverse Linked List

## 1. Problem Statement

Reverse a singly linked list and return its new head. The list may be empty. This implementation reuses all existing nodes and reverses their next links in place.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 206 |
| Difficulty | Easy |
| Primary Pattern | Linked List Manipulation |
| Supporting Patterns | Iterative pointer reversal |
| Data Structures | Singly linked list |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/reverse-linked-list/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `[1,2,3,4,5]` | `[5,4,3,2,1]` | The last node becomes the head. |
| `[]` | `[]` | Return null. |

### Constraints

- The list contains 0 through 5000 nodes.
- `-5000 <= Node.val <= 5000`. Node values have no effect on pointer reversal.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

Each node can be transferred from the unprocessed suffix to the front of a growing reversed prefix. Its old successor must be stored before the link is modified.

### 2.2 Pattern Recognition

The structure is singly linked and the desired change is orientation, so pointer updates alone can construct the result.

### 2.3 Optimal Strategy

Keep one reference to the reversed prefix and one to the next unprocessed node. Save that node's successor, attach it in front of the reversed prefix, and advance to the saved successor.

### 2.4 Why This Approach?

Every link is updated exactly once. The explicit loop keeps memory constant and avoids recursion depth on long chains.

## 3. Interview Explanation

I'll split the original list into a processed part and an unread part. The processed part starts empty and will always contain the nodes I've visited in reverse order. On each iteration, I save the current node's original next reference first, since that's how I reach the rest of the input. Then I point the current node back to the head of the reversed part and make it the new head of that part. Finally I move current to the saved next node. When current is null, every node has been prepended and the reversed head is my result. The first processed node now points to null, making it the new tail. This takes linear time and constant extra space.

## 4. Step-by-Step Algorithm

1. Set the reversed prefix head to null and current to the original head.
2. While current exists, save its next reference.
3. Set current's next to the reversed prefix head and move the reversed head to current.
4. Advance current to the saved successor.
5. Return the reversed prefix head once current becomes null.

## 5. Optimal Java Solution

```java
class Solution {
    public ListNode reverseList(ListNode head) {
        ListNode reversed = null;
        ListNode current = head;
        while (current != null) {
            ListNode next = current.next;
            current.next = reversed;
            reversed = current;
            current = next;
        }
        return reversed;
    }
}
```

### Code Explanation

`next` is the only reference to the unread continuation after changing `current.next`. The first iteration points the original head to null and every later step prepends without changing that tail.

## 6. Detailed Dry Run

### 6.1 Input

`head = [1,2,3,4]`.

### 6.2 Initial State

Reversed prefix empty, current node 1.

```mermaid
flowchart LR
    P["Reversed head at 2"] --> A["2"] --> B["1"] --> X["null"]
    C["Current at 3"] --> D["3"] --> E["4, saved successor"]
    D -. "rewire next" .-> A
```

### 6.3 Execution Trace

| Current | Saved next | Link change | Reversed prefix | Next current |
| --- | --- | --- | --- | --- |
| 1 | 2 | 1 → null | `[1]` | 2 |
| 2 | 3 | 2 → 1 | `[2,1]` | 3 |
| 3 | 4 | 3 → 2 | `[3,2,1]` | 4 |
| 4 | null | 4 → 3 | `[4,3,2,1]` | null |

### 6.4 Final State and Output

Return node 4, whose chain is `[4,3,2,1]`.

## 7. Correctness Reasoning

Before a step the reversed chain contains exactly the consumed original prefix in reverse order, and current starts the unread suffix. Initially these are the empty chain and the full input. Saving the successor preserves access to the unread remainder. Connecting current to the reversed head prepends exactly one new node to the reversed prefix, which preserves the invariant. At termination no unread nodes remain and the invariant gives the full reversal.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Empty | `[]` | `[]` | No links visited. |
| Singleton | `[7]` | `[7]` | The original node remains the head and tail. |
| Repeated values | `[2,2,1]` | `[1,2,2]` | Nodes are moved by reference regardless of value. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Existing links can be modified and forward traversal is only possible through the next pointer.

### 9.2 Problem-Solving Mental Model

Name the two partial lists and save every reference that would otherwise be lost before changing a link.

### 9.3 Key Insight to Remember

Each visited node becomes the head of the reversed prefix.

### 9.4 Common Mistakes and Pitfalls

Following `current.next` after the rewrite walks backward into the result. Returning current after termination always returns null.

### 9.5 Interviewer Expectations

Demonstrate the pointer order, tail termination, and empty-list behavior.

### 9.6 Pattern Transfer

Reversing a bounded sublist uses the same local transfer, with extra pointers to reconnect the surrounding nodes.

### 9.7 Memory Hook

Save next, point backward, advance.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(n) worst case.** Visit each of the n nodes once.

### 10.2 Space Complexity

**O(1) auxiliary.** Three live node references suffice. **O(1) additional output.** Return one reference to the relinked original nodes.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(n) worst case | Visit each of the n nodes once. |
| Auxiliary Space | O(1) | Three live node references suffice. |
| Output Space | O(1) additional | Return one reference to the relinked original nodes. |

## 11. Quick Revision Notes

- Pattern and state — iterative in-place pointer reversal.
- Invariant — the reversed prefix and unread suffix partition the original chain.
- Boundary — an empty input returns null.
- Pitfall — save the successor before reassigning next.
- Time O(n) worst case. Auxiliary space O(1).
- Save next, point backward, advance.

## 12. References

- [LeetCode 206 — Reverse Linked List](https://leetcode.com/problems/reverse-linked-list/description/)
