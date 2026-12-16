# LeetCode 83 — Remove Duplicates from Sorted List

## 1. Problem Statement

Given a singly linked list sorted in ascending order, retain one node of each distinct value and return the sorted list. This implementation keeps the first node of each equal-valued run and bypasses later duplicates in place. The list may be empty.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 83 |
| Difficulty | Easy |
| Primary Pattern | Linked List Manipulation |
| Supporting Patterns | Run compression |
| Data Structures | Current node pointer |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/remove-duplicates-from-sorted-list/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `[1,1,2]` | `[1,2]` | Preserve one copy of 1. |
| `[1,1,2,3,3]` | `[1,2,3]` | Keep one copy of each run. |

### Constraints

- There are 0 through 300 nodes with values in `[−100,100]`. Input values are sorted ascending.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

The input order makes duplicate values adjacent. Keep the first node in a run and reconnect it past any equal successors.

### 2.2 Pattern Recognition

A sorted linked list turns duplicate detection into comparison between neighboring nodes. Rewiring one link is enough to remove a successor.

### 2.3 Optimal Strategy

At each current node, compare it to its next node. If their values match, bypass the next but keep the pointer in place to check the remaining run. Otherwise advance to the successor.

### 2.4 Why This Approach?

Scanning and rewiring retains order without extra storage or copying values.

## 3. Interview Explanation

I would take advantage of the list being sorted. All copies of a value appear in one consecutive run, so I only need to compare a node with its successor. I keep the current node as the representative of its value. If the next value matches, I change current's next link to skip that duplicate. I keep current fixed so I can remove more than one duplicate from a longer run. If the next value differs, the current run is complete and I advance. I can stop when current is null or has no successor, which also handles empty and one-node lists. The first node of each run is preserved and the list order is unchanged. Each loop advances or removes an item, so the work is linear with constant auxiliary memory.

## 4. Step-by-Step Algorithm

1. Set the current pointer to head.
2. While current and its successor exist, compare their values.
3. If equal, set current.next to its successor's successor. Otherwise move current to its successor.
4. Return head when no more pairs remain.

## 5. Optimal Java Solution

```java
class Solution {
    public ListNode deleteDuplicates(ListNode head) {
        ListNode current = head;
        while (current != null && current.next != null) {
            if (current.val == current.next.val) {
                current.next = current.next.next;
            } else {
                current = current.next;
            }
        }
        return head;
    }
}
```

### Code Explanation

The equality branch changes exactly one link and never advances current. That permits arbitrary runs of duplicate nodes. The two-part loop condition safely handles a null head.

## 6. Detailed Dry Run

### 6.1 Input

`[1,1,1,2,3,3]`.

### 6.2 Initial State

Current is the first node with value 1.

```mermaid
flowchart LR
    A["First 1"] --> B["Duplicate 1"]
    B --> C["Next distinct value 2"]
    A -. "Rewire next directly to 2" .-> C
```

### 6.3 Execution Trace

| Current value | Successor | Operation | Reachable list |
| --- | --- | --- | --- |
| 1 | 1 | Bypass | [1,1,2,3,3] |
| 1 | 1 | Bypass | [1,2,3,3] |
| 1 | 2 | Advance to 2 | [1,2,3,3] |
| 2 | 3 | Advance to 3 | [1,2,3,3] |
| 3 | 3 | Bypass | [1,2,3] |

### 6.4 Final State and Output

Return the same head. The remaining chain is `[1,2,3]`.

## 7. Correctness Reasoning

The prefix before current has exactly one representative for each earlier value. A matching successor is a duplicate of current and can be removed without losing a distinct value. A different successor begins a strictly greater run by sortedness, so the current value cannot reappear later and advancing extends the validated prefix. At termination all remaining values are represented once.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Empty | `[]` | `[]` | Null is safe. |
| All identical | `[4,4,4]` | `[4]` | Stay at the representative until the end. |
| Already unique | `[-1,0,2]` | `[-1,0,2]` | Only pointer advances. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Duplicates are contiguous because input is sorted, permitting local link edits.

### 9.2 Problem-Solving Mental Model

Maintain one representative per run and decide whether the next node belongs to it.

### 9.3 Key Insight to Remember

After bypassing a duplicate, the current run may still contain another duplicate.

### 9.4 Common Mistakes and Pitfalls

Do not advance on equality. Preserve one node per run, including an initial run of repeated values.

### 9.5 Interviewer Expectations

Account for empty input and explain why the list remains sorted.

### 9.6 Pattern Transfer

Remove Duplicates from Sorted List II (82) removes entire repeated runs, requiring an extra predecessor link when skipping a run's first node.

### 9.7 Memory Hook

If next matches, skip it and keep current.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(n).** Each iteration advances through the list or removes one duplicate, so there are at most n−1 iterations for n nodes.

### 10.2 Space Complexity

**O(1) auxiliary.** Keep a single traversal pointer and update existing references. **O(1) output.** Return a reference to the original head or null.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(n) | Each iteration advances through the list or removes one duplicate, so there are at most n−1 iterations for n nodes. |
| Auxiliary Space | O(1) | Keep a single traversal pointer and update existing references. |
| Output Space | O(1) | Return a reference to the original head or null. |

## 11. Quick Revision Notes

- Pattern: sorted run compression.
- Keep one representative and bypass equal successors.
- Advance only at a new value.
- Bounds: O(n) time and O(1) space.
- Hook: skip next, stay on the run.
- Time O(n). Auxiliary space O(1).
- If next matches, skip it and keep current.

## 12. References

- [LeetCode 83 — Remove Duplicates from Sorted List](https://leetcode.com/problems/remove-duplicates-from-sorted-list/description/)
