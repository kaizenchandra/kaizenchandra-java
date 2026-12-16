# LeetCode 86 — Partition List

## 1. Problem Statement

Partition a singly linked list around x. Nodes with values less than x must precede all nodes with values at least x. Preserve original relative order within both groups. Return the new head, reusing original nodes.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 86 |
| Difficulty | Medium |
| Primary Pattern | Linked List Manipulation |
| Supporting Patterns | Stable partition |
| Data Structures | Two dummy heads and tail pointers |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/partition-list/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `head=[1,4,3,2,5,2], x=3` | `[1,2,2,4,3,5]` | Both groups retain encounter order. |
| `head=[2,1], x=2` | `[1,2]` | Equality belongs to the second group. |

### Constraints

- The list has 0 through 200 nodes, with values from −100 through 100. `−200 ≤ x ≤ 200`.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

Stable partitioning can be performed by appending each node to a chain chosen by one comparison.

### 2.2 Pattern Recognition

A stable two-group list operation does not need sorting. Keep two independently growing tails and concatenate them at the end.

### 2.3 Optimal Strategy

Detach each node from the remaining list before appending it to the low or high chain. Then join the low tail to the high head.

### 2.4 Why This Approach?

Detaching prevents stale edges from linking the partitions incorrectly. Appending maintains each group's order and only mutates next pointers.

## 3. Interview Explanation

I would build two chains from the existing nodes. One contains values smaller than x and the other contains values at least x. Each chain has a dummy head and a tail, so appending a node is constant time whether the group is empty or not. I walk the original list once. Before changing a node's next link, I save its successor. Then I detach it and append it to the appropriate tail. Because I append in encounter order, both groups are stable. When the scan ends, I connect the low tail to the first high node. Returning the low dummy's next also works when the low group is empty. This takes O(n) time and constant extra space.

## 4. Step-by-Step Algorithm

1. Initialize dummy heads and tails for low and high partitions.
2. For each current node, save its successor and set current.next to null.
3. Append the current node to the partition selected by its value relative to x.
4. Continue with the saved successor, then join the two chains and return the first node.

## 5. Optimal Java Solution

```java
class Solution {
    public ListNode partition(ListNode head, int x) {
        ListNode lowDummy = new ListNode(0);
        ListNode highDummy = new ListNode(0);
        ListNode low = lowDummy;
        ListNode high = highDummy;
        for (ListNode node = head; node != null; ) {
            ListNode next = node.next;
            node.next = null;
            if (node.val < x) {
                low.next = node;
                low = node;
            } else {
                high.next = node;
                high = node;
            }
            node = next;
        }

        low.next = highDummy.next;
        return lowDummy.next;
    }
}
```

### Code Explanation

Detaching each node makes both tails end in null during the scan. The low dummy acts as the low tail when that partition is empty.

## 6. Detailed Dry Run

### 6.1 Input

`head=[1,4,3,2,5,2], x=3`.

### 6.2 Initial State

Both partition chains are empty.

```mermaid
flowchart LR
    A["Original list"] --> B["Append every value < x to low tail"]
    A --> C["Append every value ≥ x to high tail"]
    B --> D["Connect low tail to high head"]
    C --> D
```

### 6.3 Execution Trace

| Node value | Destination | Low chain | High chain |
| --- | --- | --- | --- |
| 1 | Low | [1] | [] |
| 4 | High | [1] | [4] |
| 3 | High | [1] | [4,3] |
| 2 | Low | [1,2] | [4,3] |
| 5 | High | [1,2] | [4,3,5] |
| 2 | Low | [1,2,2] | [4,3,5] |

### 6.4 Final State and Output

Return `[1,2,2,4,3,5]` after joining the chains.

## 7. Correctness Reasoning

After each iteration, the two chains partition all processed nodes by the required predicate and list those nodes in original encounter order. The next node is detached and appended to exactly one chain, preserving this invariant and leaving the remaining suffix reachable. Joining the two stable chains puts every low node before every high node, with each original node present once.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Empty | `[], x=0` | `[]` | No nodes. |
| All high | `[2,3], x=2` | `[2,3]` | Join through the low dummy. |
| All low | `[-1,0], x=1` | `[-1,0]` | High suffix absent. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Stable binary classification can build two ordered streams in one pass.

### 9.2 Problem-Solving Mental Model

Split the output by comparison and keep each chain's tail explicit.

### 9.3 Key Insight to Remember

Detach before appending so the saved successor is the only link to the unprocessed suffix.

### 9.4 Common Mistakes and Pitfalls

Use strict less-than for the first group and preserve relative order by appending, never prepending.

### 9.5 Interviewer Expectations

Explain empty partitions, termination of the high chain, and constant extra storage.

### 9.6 Pattern Transfer

Odd Even Linked List (328) also joins two stable groups of original nodes.

### 9.7 Memory Hook

Detach, append to one of two tails, then join.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(n).** Visit and relink each input node once, then concatenate both partitions.

### 10.2 Space Complexity

**O(1) auxiliary.** Allocate two dummy nodes and keep a few references. **O(1) output.** Return the head of the original nodes in partitioned order.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(n) | Visit and relink each input node once, then concatenate both partitions. |
| Auxiliary Space | O(1) | Allocate two dummy nodes and keep a few references. |
| Output Space | O(1) | Return the head of the original nodes in partitioned order. |

## 11. Quick Revision Notes

- Pattern is stable linked-list partition.
- Equality belongs to the high chain.
- Time O(n). Auxiliary space O(1).
- Detach, append to one of two tails, then join.

## 12. References

- [LeetCode 86 — Partition List](https://leetcode.com/problems/partition-list/description/)
