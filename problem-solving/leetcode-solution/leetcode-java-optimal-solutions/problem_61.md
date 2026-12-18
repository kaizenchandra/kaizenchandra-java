# LeetCode 61 — Rotate List

## 1. Problem Statement

Rotate a singly linked list to the right by k positions and return its new head. Each right rotation moves the final node to the front. Reuse and relink the given nodes.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 61 |
| Difficulty | Medium |
| Primary Pattern | Linked List Manipulation |
| Supporting Patterns | Modular indexing; cut and splice |
| Data Structures | Singly linked list and scalar references |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/rotate-list/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `head=[1,2,3,4,5], k=2` | [4,5,1,2,3] | The final two nodes move in front. |
| `head=[0,1,2], k=4` | [2,0,1] | Four rotations reduce to one. |

### Constraints

- The list has 0 through 500 nodes, each valued between −100 and 100.
- The rotation count is between 0 and 2×10⁹.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

Rotating by the length gives the original list. After taking k modulo the length, the rotation exchanges a prefix and suffix without reversing either.

### 2.2 Pattern Recognition

A large cyclic shift on a singly linked sequence reduces to a single cut. Finding the length makes the new head position directly computable.

### 2.3 Optimal Strategy

Find the current tail and length. If reduced rotation is positive, locate the node that should end the new list. Cut after it, then attach the old tail to the old head.

### 2.4 Why This Approach?

A constant number of link changes replaces up to billions of individual rotations. Cutting before linking keeps intermediate chains acyclic.

## 3. Interview Explanation

I’ll first handle an empty list, a single node, or zero rotations. For a longer list I walk once to compute the length and find its tail. Full rotations don’t change anything, so I take k modulo the length. If a rotation remains, the last k nodes should become the front segment. I’ll find the node immediately before that segment, save its successor as the new head, and cut its next link. Then I connect the old tail to the old head, which appends the original prefix behind the suffix. Both segments retain their existing internal order. I visit at most a linear number of nodes and use only a few pointers.

## 4. Step-by-Step Algorithm

1. Return the original head when no change is possible.
2. Walk to the tail and count nodes. Reduce k modulo this count and return if it becomes zero.
3. Advance to index length−k−1 from the original head, and save its successor as newHead.
4. Cut at that node, connect the old tail to the old head, and return newHead.

## 5. Optimal Java Solution

```java
class Solution {
    public ListNode rotateRight(ListNode head, int k) {
        if (head == null || head.next == null || k == 0) {
            return head;
        }
        ListNode tail = head;
        int length = 1;
        while (tail.next != null) {
            tail = tail.next;
            length++;
        }

        int shift = k % length;
        if (shift == 0) {
            return head;
        }
        ListNode newTail = head;
        for (int i = 1; i < length - shift; i++) {
            newTail = newTail.next;
        }
        ListNode newHead = newTail.next;
        newTail.next = null;
        tail.next = head;
        return newHead;
    }
}
```

### Code Explanation

The cut node is the last node of the retained prefix. Positive reduced k guarantees both segments are nonempty and their endpoints differ.

## 6. Detailed Dry Run

### 6.1 Input

`head=[1,2,3,4,5], k=7`.

### 6.2 Initial State

Length 5, old tail 5, effective shift 2.

```mermaid
flowchart LR
    D["4, new head"] --> E["5, old tail"]
    E -->|new link| A["1, old head"]
    A --> B["2"] --> C["3, new tail"]
```

### 6.3 Execution Trace

| Phase | State | Link or conclusion |
| --- | --- | --- |
| Find cut | Walk two links from 1 to node 3. | New head is 4. |
| Cut | 3.next becomes null. | [1,2,3] and [4,5] are separate. |
| Splice | 5.next becomes 1. | New chain [4,5,1,2,3]. |

### 6.4 Final State and Output

Return original node 4 as the head.

## 7. Correctness Reasoning

A shift by the list length is the identity, so the reduced shift is equivalent to the requested shift. A right shift by a positive r sends the final r nodes to the front in their existing order, followed by the first length−r nodes in their order. The computed cut splits exactly those sequences. Breaking the cut and adding the old-tail link concatenates them in the required order and creates a correctly terminated new tail.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Empty | `[],10` | [] | Avoid dividing by zero. |
| Full rotations | `[1,2],4` | [1,2] | Reduced rotation is zero. |
| Move one | `[1,2,3],1` | [3,1,2] | The original tail is the new head. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

The shift wraps around, the size is unknown, and the largest k rules out simulating rotations.

### 9.2 Problem-Solving Mental Model

Reduce the shift first, then describe the result as a suffix followed by a prefix.

### 9.3 Key Insight to Remember

Only the cut link and the old-tail link need to change.

### 9.4 Common Mistakes and Pitfalls

Using k directly can exceed the list length. Cutting at the new head instead of its predecessor loses the segment boundary.

### 9.5 Interviewer Expectations

Trace the index arithmetic and verify the final chain has no cycle.

### 9.6 Pattern Transfer

LeetCode 189 — Rotate Array performs the same exchange of contiguous blocks, with array reversals instead of relinking.

### 9.7 Memory Hook

Take k modulo length, cut before the suffix, then attach the old prefix.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(n) worst case.** Find the tail and length, then locate the cut using at most n further links.

### 10.2 Space Complexity

**O(1) auxiliary.** Retain a constant number of nodes and counters. **O(1) additional output.** Return a reference to a node in the relinked list.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(n) worst case | Find the tail and length, then locate the cut using at most n further links. |
| Auxiliary Space | O(1) | Retain a constant number of nodes and counters. |
| Output Space | O(1) additional | Return a reference to a node in the relinked list. |

## 11. Quick Revision Notes

- Pattern — modular rotation by cut and splice.
- Invariant — the two segments preserve their original node order.
- Boundary — empty and whole-cycle rotations return directly.
- Pitfall — save the new head before cutting.
- Time O(n) worst case. Auxiliary space O(1).
- Take k modulo length, cut before the suffix, then attach the old prefix.

## 12. References

- [LeetCode 61 — Rotate List](https://leetcode.com/problems/rotate-list/description/)
