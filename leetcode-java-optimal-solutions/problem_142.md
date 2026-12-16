# LeetCode 142 — Linked List Cycle II

## 1. Problem Statement

Return the first node of a cycle in a singly linked list, or null if there is no cycle. Node identity defines the cycle. The judge's pos identifies the tail's link destination for testing and is not supplied to the method. Preserve the list links.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 142 |
| Difficulty | Medium |
| Primary Pattern | Fast and Slow Pointers |
| Supporting Patterns | Floyd's cycle finding, modular distances |
| Data Structures | Node references |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/linked-list-cycle-ii/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `head=[3,2,0,-4], pos=1` | Node at index 1 | The tail links to the node with value 2. |
| `head=[1], pos=-1` | `null` | The tail points to null. |

### Constraints

- There are 0 through 10,000 nodes with values in `[−100,000,100,000]`. pos is −1 or a valid node index.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

A fast pointer gains one step per slow step after both are in a cycle. Their meeting reveals a modular distance relation that aligns the head with the cycle entry.

### 2.2 Pattern Recognition

An unknown repeated node in a singly linked chain and constant-space requirement point to Floyd's two-phase traversal.

### 2.3 Optimal Strategy

Move slow by one and fast by two until they meet or fast cannot proceed. On meeting, advance another pointer from head and the meeting pointer by one step until they meet at the entry.

### 2.4 Why This Approach?

The second pass finds the common cycle entry without first measuring either the cycle length or the unique prefix.

## 3. Interview Explanation

I would start two pointers at the head and move them at different speeds. If the fast pointer reaches the end, the list has no cycle. If there is a cycle, the fast pointer eventually catches the slow pointer because it gains exactly one position on each step once both are inside. At the meeting, the fast pointer has traveled twice as far, so their difference, which is the slow pointer's traveled distance, is a multiple of the cycle length. That means the distance from the head to the entry exactly compensates for the offset from entry to the meeting point, modulo the cycle length. I then start one pointer at the head and advance it and the meeting pointer one step at a time. Their meeting is the entry. Time is linear and space constant.

## 4. Step-by-Step Algorithm

1. Initialize slow and fast to head. While fast has two-step access, advance slow once and fast twice.
2. If they meet after a move, start a new pointer at head.
3. Move that pointer and slow one node at a time until they point to the same node. Return it.
4. If fast stops before a meeting, return null.

## 5. Optimal Java Solution

```java
class Solution {
    public ListNode detectCycle(ListNode head) {
        ListNode slow = head;
        ListNode fast = head;
        while (fast != null && fast.next != null) {
            slow = slow.next;
            fast = fast.next.next;
            if (slow == fast) {
                ListNode entry = head;
                while (entry != slow) {
                    entry = entry.next;
                    slow = slow.next;
                }
                return entry;
            }
        }
        return null;
    }
}
```

### Code Explanation

The fast-pointer guard short-circuits on null. Detection tests only after movement, so the initial equality at head is not mistaken for a cycle.

## 6. Detailed Dry Run

### 6.1 Input

`[3,2,0,-4]` with the last node pointing to index 1.

### 6.2 Initial State

Both fast and slow start at index 0.

```mermaid
flowchart LR
    A["Index 0"] --> B["Index 1, entry"]
    B --> C["Index 2"]
    C --> D["Index 3, first collision"]
    D --> B
```

### 6.3 Execution Trace

| Phase | Step | Slow or meeting-side index | Fast or head-side index |
| --- | --- | --- | --- |
| Detection | 1 | 1 | 2 |
| Detection | 2 | 2 | 1 |
| Detection | 3 | 3 | 3 |
| Locate | Initial | 3 | 0 |
| Locate | 1 | 1 | 1 |

### 6.4 Final State and Output

Return the original node at index 1, value 2.

## 7. Correctness Reasoning

Once both pointers are inside a cycle of length c, their relative offset changes by one modulo c per detection step, so they meet. If slow traveled t steps at their meeting, fast traveled 2t and their difference t is a multiple of c. Let the prefix length be a and the forward cycle offset of the meeting be b. Then t≡a+b modulo c, so advancing a steps from the meeting reaches the entry. The other pointer reaches the entry after a steps from head and could not meet earlier because it was outside the cycle. If there is no cycle, fast reaches a null guard.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Empty | `[]` | `null` | No movement. |
| Self-cycle | `[1], pos=0` | The head | Both phases meet there. |
| Acyclic | `[1,2,3], pos=-1` | `null` | Fast reaches the end. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Constant-space entry location in a linked structure with possible repeated traversal.

### 9.2 Problem-Solving Mental Model

Separate detection from locating the entry, and use distance modulo cycle length.

### 9.3 Key Insight to Remember

At the collision, the slower pointer's total distance is divisible by the cycle length.

### 9.4 Common Mistakes and Pitfalls

Do not treat the initial equality as a meeting. Compare references and preserve links.

### 9.5 Interviewer Expectations

Explain the modular relation and why the second phase first meets exactly at the entry.

### 9.6 Pattern Transfer

Linked List Cycle (141) uses just the detection phase.

### 9.7 Memory Hook

Meet fast and slow, then restart one at the head and walk in step.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(n).** For n distinct reachable nodes, detection enters and meets within O(n) steps. The second phase advances at most the unique prefix length.

### 10.2 Space Complexity

**O(1) auxiliary.** Keep a constant number of pointers. **O(1) output.** Return the existing entry node or null.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(n) | For n distinct reachable nodes, detection enters and meets within O(n) steps. The second phase advances at most the unique prefix length. |
| Auxiliary Space | O(1) | Keep a constant number of pointers. |
| Output Space | O(1) | Return the existing entry node or null. |

## 11. Quick Revision Notes

- Pattern: Floyd's two-phase cycle search.
- The first collision proves a cycle and a distance congruence.
- Second-phase intersection is the entry.
- Bounds: O(n) time and O(1) space.
- Hook: catch, reset, walk together.
- Time O(n). Auxiliary space O(1).
- Meet fast and slow, then restart one at the head and walk in step.

## 12. References

- [LeetCode 142 — Linked List Cycle II](https://leetcode.com/problems/linked-list-cycle-ii/description/)
