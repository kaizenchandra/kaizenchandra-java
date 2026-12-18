# LeetCode 143 — Reorder List

## 1. Problem Statement

Reorder the nodes of a singly linked list `L0→L1→…→Ln` into `L0→Ln→L1→Ln−1→…`. Change the next links in place and keep every node's value unchanged. There is no return value.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 143 |
| Difficulty | Medium |
| Primary Pattern | Linked List Manipulation |
| Supporting Patterns | Fast/slow pointers, reversal, alternating merge |
| Data Structures | Singly linked nodes and scalar references |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/reorder-list/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `[1,2,3,4]` | `[1,4,2,3]` | Alternate original head-side and tail-side positions. |
| `[1,2,3,4,5]` | `[1,5,2,4,3]` | The original middle node finishes the chain. |

### Constraints

- The list has 1 through 50,000 nodes. Node values lie in `[1,1000]` and may repeat.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

The target order interleaves the first half as-is with the second half backward. Reversing that half makes it possible to read both streams forward.

### 2.2 Pattern Recognition

Alternating between ends of a singly linked list suggests finding a split and reversing the portion that needs backward access.

### 2.3 Optimal Strategy

Find the end of the front half with slow and fast pointers. Detach and reverse the remaining chain. Weave the two halves, saving both successors before replacing links.

### 2.4 Why This Approach?

Splitting ensures the front half has at least as many nodes as the reversed half. Each node is rewired a bounded number of times.

## 3. Interview Explanation

I would split the target ordering into two sequences. The first sequence is the original front half moving forward, and the second is the original back half moving backward. I find the split with fast and slow pointers, and I leave the middle node in the front half for an odd-length list. I detach the back half before reversing its next links. Now I can merge by inserting one reversed node after each front node. Before each insertion I save both next references, so the remaining chains are still accessible after rewiring. The front half is never shorter than the back half, so I stop when the back half is consumed. All node values stay the same. The three steps take linear time and use constant extra space.

## 4. Step-by-Step Algorithm

1. Move slow one step and fast two until fast cannot take two more steps.
2. Detach the list after slow and reverse that suffix with a temporary next pointer.
3. Start a cursor at the front head. For each reversed node, save both successors, insert it between the current front node and that node's successor, then advance both cursors.
4. Stop when the reversed suffix is exhausted.

## 5. Optimal Java Solution

```java
class Solution {
    public void reorderList(ListNode head) {
        ListNode slow = head;
        ListNode fast = head;
        while (fast.next != null && fast.next.next != null) {
            slow = slow.next;
            fast = fast.next.next;
        }
        ListNode suffix = slow.next;
        slow.next = null;

        ListNode reversed = null;
        while (suffix != null) {
            ListNode next = suffix.next;
            suffix.next = reversed;
            reversed = suffix;
            suffix = next;
        }

        ListNode front = head;
        while (reversed != null) {
            ListNode nextFront = front.next;
            ListNode nextBack = reversed.next;
            front.next = reversed;
            reversed.next = nextFront;
            front = nextFront;
            reversed = nextBack;
        }
    }
}
```

### Code Explanation

The midpoint rule gives the front half the extra node on odd lengths. Clearing slow.next prevents stale links to the suffix when the two chains are woven.

## 6. Detailed Dry Run

### 6.1 Input

`[1,2,3,4,5]`.

### 6.2 Initial State

Slow and fast start on 1. After two advances, slow is 3 and fast is 5.

```mermaid
flowchart LR
    A["Front 1→2→3, suffix 4→5"] --> B["Reverse suffix to 5→4"]
    B --> C["Weave: 1→5→2→4→3"]
```

### 6.3 Execution Trace

| Phase | Active node or pair | Change | State |
| --- | --- | --- | --- |
| Split | 3 | Clear 3.next | [1,2,3] and [4,5] |
| Reverse | 4 then 5 | Point each to its predecessor | [5,4] |
| Weave | 1 and 5 | 1→5→2 | [1,5,2,3], remaining [4] |
| Weave | 2 and 4 | 2→4→3 | [1,5,2,4,3] |

### 6.4 Final State and Output

The original head now traverses `[1,5,2,4,3]`.

## 7. Correctness Reasoning

The split partitions nodes into an original prefix and suffix without overlap. Reversal changes only suffix order. At each weave step, the next front node and next reversed node occupy consecutive required positions; preserving both tails maintains this invariant. When the reversed half is empty, at most the original middle node remains attached at the end.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Singleton | `[1]` | `[1]` | Back half is empty. |
| Two nodes | `[1,2]` | `[1,2]` | One weave, no reorder visible. |
| Even length | `[1,2,3,4]` | `[1,4,2,3]` | Equal halves. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

A singly linked structure plus tail-to-head access favors explicit reversal of half the chain.

### 9.2 Problem-Solving Mental Model

Identify the ordered streams that alternate and build the one you cannot read directly.

### 9.3 Key Insight to Remember

After reversal, the desired tail-side order is just forward traversal.

### 9.4 Common Mistakes and Pitfalls

Cut before reversal and keep both successors before linking. Do not swap values.

### 9.5 Interviewer Expectations

Show odd and even split behavior and explain why the final chain has no cycle.

### 9.6 Pattern Transfer

Reverse Linked List (206) supplies the suffix transformation used here.

### 9.7 Memory Hook

Split, reverse the back, weave one from each side.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(n).** Finding the midpoint, reversing the second half, and weaving the lists each take at most linear work in n nodes.

### 10.2 Space Complexity

**O(1) auxiliary.** Use a constant number of references and no auxiliary nodes. **O(1) output.** The reordered chain is visible from the original head.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(n) | Finding the midpoint, reversing the second half, and weaving the lists each take at most linear work in n nodes. |
| Auxiliary Space | O(1) | Use a constant number of references and no auxiliary nodes. |
| Output Space | O(1) | The reordered chain is visible from the original head. |

## 11. Quick Revision Notes

- Pattern: midpoint, reversal, alternating merge.
- Front half receives any extra middle node.
- Save next references before linking.
- Bounds: O(n) time and O(1) space.
- Hook: split, reverse, weave.
- Time O(n). Auxiliary space O(1).
- Split, reverse the back, weave one from each side.

## 12. References

- [LeetCode 143 — Reorder List](https://leetcode.com/problems/reorder-list/description/)
