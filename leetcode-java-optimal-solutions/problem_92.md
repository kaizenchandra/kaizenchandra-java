# LeetCode 92 — Reverse Linked List II

## 1. Problem Statement

Reverse the nodes between one-based positions left and right, inclusive, in a singly linked list. Keep the rest of the list in its original order and return the new head. The implementation changes links instead of copying values.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 92 |
| Difficulty | Medium |
| Primary Pattern | Linked List Manipulation |
| Supporting Patterns | Head insertion; boundary pointers |
| Data Structures | Singly linked list and dummy node |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/reverse-linked-list-ii/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `[1,2,3,4,5], left=2, right=4` | [1,4,3,2,5] | Only positions 2 through 4 reverse. |
| `[5], left=1, right=1` | [5] | A one-node interval needs no changes. |

### Constraints

- There are 1 through 500 nodes, each with a value from −500 through 500.
- Positions satisfy 1 ≤ left ≤ right ≤ the node count.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

Keep the first interval node as a fixed tail and repeatedly move its next node to the front of the growing reversed interval.

### 2.2 Pattern Recognition

Only a contiguous range of links changes, and both boundary positions are given. A dummy makes the predecessor uniform even when reversal begins at the head.

### 2.3 Optimal Strategy

Walk to the predecessor of left. Then move the next unprocessed node after the fixed tail to the front, repeating right−left times.

### 2.4 Why This Approach?

Each node is transferred exactly once, the suffix stays attached through the tail, and no second traversal locates the endpoint.

## 3. Interview Explanation

I’ll put a dummy before the head so a reversal starting at the first node works like any other interval. I walk to the predecessor of the left boundary and save the first node in the interval. That node will become its tail, so I leave a reference to it in place. For each remaining node inside the interval, I detach the node immediately after the tail and insert it immediately after the predecessor. This grows the reversed portion from the front while leaving the not-yet-processed suffix attached through the tail. After right minus left moves, the selected interval is reversed and both boundaries are already connected. The work is linear and only a few references are needed.

## 4. Step-by-Step Algorithm

1. Return the original head if the specified interval has one node.
2. Create a dummy and move before to the predecessor of the one-based left position.
3. Save the first node of the interval as its permanent tail.
4. Repeat right−left times, removing the node after tail and inserting it after before.
5. Return the node after the dummy.

## 5. Optimal Java Solution

```java
class Solution {
    public ListNode reverseBetween(ListNode head, int left, int right) {
        if (left == right) {
            return head;
        }
        ListNode dummy = new ListNode(0);
        dummy.next = head;
        ListNode before = dummy;
        for (int position = 1; position < left; position++) {
            before = before.next;
        }

        ListNode tail = before.next;
        for (int move = left; move < right; move++) {
            ListNode next = tail.next;
            tail.next = next.next;
            next.next = before.next;
            before.next = next;
        }
        return dummy.next;
    }
}
```

### Code Explanation

Moving a node requires first preserving its link to the suffix through tail. The predecessor never changes, so its next link always points to the latest interval head.

## 6. Detailed Dry Run

### 6.1 Input

`head=[1,2,3,4,5], left=2, right=4`.

### 6.2 Initial State

Before is node 1 and tail is node 2.

```mermaid
flowchart LR
    A["1, predecessor"] --> D["4"] --> C["3"] --> B["2, fixed tail"] --> E["5, suffix"]
```

### 6.3 Execution Trace

| Step | Moving node | Three new links | List after |
| --- | --- | --- | --- |
| 1 | 3 | 2→4, 3→2, 1→3 | [1,3,2,4,5] |
| 2 | 4 | 2→5, 4→3, 1→4 | [1,4,3,2,5] |

### 6.4 Final State and Output

Return the original node 1, now followed by the reversed interval.

## 7. Correctness Reasoning

After t moves, the section after before consists of the first t+1 original interval nodes in reverse order, followed by the untouched remainder through tail.next. This holds at t=0. Removing the next interval node and inserting it in front makes it the new first element of the reversed prefix, and preserves the suffix link. After right−left moves, exactly the interval has been reversed. The dummy handles the case where its new first node is the new list head.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Start at head | `[1,2,3],1,2` | [2,1,3] | Dummy's link changes. |
| Entire list | `[1,2,3],1,3` | [3,2,1] | Final tail points to null. |
| Single position | `[1,2,3],2,2` | [1,2,3] | No transfers. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

In-place reversal applies only to a known interior span with two boundaries to preserve.

### 9.2 Problem-Solving Mental Model

Fix the predecessor and the eventual tail, then move one unprocessed node at a time between them.

### 9.3 Key Insight to Remember

The original first interval node becomes the tail and never has to move again.

### 9.4 Common Mistakes and Pitfalls

Following before.next to locate the tail fails after the first insertion. Changing next links in the wrong order can lose the unprocessed remainder.

### 9.5 Interviewer Expectations

Trace head-starting reversal and explain why the suffix stays attached.

### 9.6 Pattern Transfer

LeetCode 25 — Reverse Nodes in k-Group repeats bounded pointer reversals across multiple groups.

### 9.7 Memory Hook

Keep the tail fixed and pull its next node to the front.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(n) worst case.** Find the predecessor of left, then move one node per link inside the requested interval.

### 10.2 Space Complexity

**O(1) auxiliary.** Store a dummy and a constant number of node references. **O(1) additional output.** Return a reference to the modified original list.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(n) worst case | Find the predecessor of left, then move one node per link inside the requested interval. |
| Auxiliary Space | O(1) | Store a dummy and a constant number of node references. |
| Output Space | O(1) additional | Return a reference to the modified original list. |

## 11. Quick Revision Notes

- Pattern — in-place interval head insertion.
- Invariant — the grown interval prefix is reversed and the suffix stays attached.
- Boundary — an interval may start at the original head.
- Pitfall — do exactly right−left transfers.
- Time O(n) worst case. Auxiliary space O(1).
- Keep the tail fixed and pull its next node to the front.

## 12. References

- [LeetCode 92 — Reverse Linked List II](https://leetcode.com/problems/reverse-linked-list-ii/description/)
