# LeetCode 24 — Swap Nodes in Pairs

## 1. Problem Statement

Swap each consecutive pair of nodes in a singly linked list and return its new head. Perform swaps by changing links, without changing node values. An unpaired final node stays at the end.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 24 |
| Difficulty | Medium |
| Primary Pattern | Linked List Manipulation |
| Supporting Patterns | In-place adjacent rewiring |
| Data Structures | Dummy node and scalar references |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/swap-nodes-in-pairs/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `[1,2,3,4]` | `[2,1,4,3]` | Swap both pairs. |
| `[1,2,3]` | `[2,1,3]` | Leave the last node unpaired. |

### Constraints

- The list contains 0 through 100 nodes with values from 0 through 100.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

Each pair involves the link from the preceding node and the two outgoing links of the pair. Preserving the suffix before rewiring makes every swap local.

### 2.2 Pattern Recognition

A linked-list change that may replace the head benefits from a dummy predecessor used for every pair.

### 2.3 Optimal Strategy

Identify the two nodes after the current predecessor. Repoint the first to the suffix, the second to the first, and the predecessor to the second. Advance the predecessor to the old first node, now the pair tail.

### 2.4 Why This Approach?

Each pair is handled uniformly, including the first. Rewiring preserves node identity and needs no extra list.

## 3. Interview Explanation

I would use a dummy node before the head so the first pair can use the same pointer updates as every other pair. I keep a pointer to the node before the next pair. If there are two nodes after it, I save references to the first and second, with the second's next being the untouched suffix. I point the first to that suffix, point the second to the first, and update the preceding link to the second. The old first is now the tail of the swapped pair, so it becomes the predecessor for the next iteration. If only one node remains, I leave it alone. Every node value and identity is preserved. The algorithm takes linear time and constant auxiliary space.

## 4. Step-by-Step Algorithm

1. Create a dummy whose next points to the input head.
2. While two nodes follow the predecessor, assign those nodes to first and second.
3. Point first to second's old successor. Point second to first. Link the predecessor to second.
4. Advance the predecessor to first and finally return dummy.next.

## 5. Optimal Java Solution

```java
class Solution {
    public ListNode swapPairs(ListNode head) {
        ListNode dummy = new ListNode(0);
        dummy.next = head;
        ListNode before = dummy;
        while (before.next != null && before.next.next != null) {
            ListNode first = before.next;
            ListNode second = first.next;
            first.next = second.next;
            second.next = first;
            before.next = second;
            before = first;
        }
        return dummy.next;
    }
}
```

### Code Explanation

The guard checks that both members exist. `first.next = second.next` preserves the suffix before the second link changes.

## 6. Detailed Dry Run

### 6.1 Input

`head=[1,2,3,4,5]`.

### 6.2 Initial State

The dummy precedes node 1 and no pairs have been changed.

```mermaid
flowchart LR
    A["Before: predecessor → first → second → suffix"] --> B["Save suffix through first.next"]
    B --> C["After: predecessor → second → first → suffix"]
```

### 6.3 Execution Trace

| Predecessor | Pair | Saved suffix starts at | List after swap |
| --- | --- | --- | --- |
| Dummy | 1,2 | 3 | [2,1,3,4,5] |
| 1 | 3,4 | 5 | [2,1,4,3,5] |
| 3 | Only 5 | None | Stop |

### 6.4 Final State and Output

Return the original node with value 2 as the new head of `[2,1,4,3,5]`.

## 7. Correctness Reasoning

Before each iteration, the prefix through the predecessor consists of finalized adjacent swaps, and its successor begins the untouched suffix. The three link updates reverse exactly its first pair while preserving the remaining suffix. Advancing the predecessor extends the finalized prefix. When fewer than two nodes remain, leaving that suffix unchanged is correct.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Empty | `[]` | `[]` | Dummy next stays null. |
| Singleton | `[7]` | `[7]` | No pair. |
| Duplicate values | Two distinct nodes both holding 2 | Same values, swapped identities | Links must change even when printout is unchanged. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Head-changing local pointer updates can be normalized with a dummy.

### 9.2 Problem-Solving Mental Model

Name predecessor, pair members, and suffix before editing any links.

### 9.3 Key Insight to Remember

Advance the predecessor to the old first node because it is now the pair tail.

### 9.4 Common Mistakes and Pitfalls

Preserve the suffix before overwriting second.next and avoid value swaps.

### 9.5 Interviewer Expectations

Walk through the three rewires with an odd-length list and account for node identity.

### 9.6 Pattern Transfer

Reverse Nodes in k-Group (25) extends this segment-based rewiring to longer groups.

### 9.7 Memory Hook

Swap a local pair and advance to its new tail.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(n).** Each pair of the n nodes is identified and rewired once.

### 10.2 Space Complexity

**O(1) auxiliary.** One dummy node and a constant number of references. **O(1) output.** Return the head of the rewired original nodes.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(n) | Each pair of the n nodes is identified and rewired once. |
| Auxiliary Space | O(1) | One dummy node and a constant number of references. |
| Output Space | O(1) | Return the head of the rewired original nodes. |

## 11. Quick Revision Notes

- Pattern is dummy-head pair rewiring.
- The untouched suffix remains connected throughout the completed iteration.
- Time O(n). Auxiliary space O(1).
- Swap a local pair and advance to its new tail.

## 12. References

- [LeetCode 24 — Swap Nodes in Pairs](https://leetcode.com/problems/swap-nodes-in-pairs/description/)
