# LeetCode 160 — Intersection of Two Linked Lists

## 1. Problem Statement

Given heads of two acyclic singly linked lists, return the first node object reached by both lists, or null if they share none. Intersection is reference identity, not equal values. The lists must remain unchanged.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 160 |
| Difficulty | Easy |
| Primary Pattern | Linked List Manipulation |
| Supporting Patterns | Two pointers, distance alignment |
| Data Structures | Two node references |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/intersection-of-two-linked-lists/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `A:4→1→C(8)→4→5; B:5→6→1→C(8)→4→5` | Node C | The two chains share the exact node C and suffix. |
| `A:1→2; B:1→2` with separate nodes | `null` | Equal lists by value can be disjoint. |

### Constraints

- The two lengths m,n are 1 through 30,000; node values are in `[1,100,000]`.
- Judge metadata includes prefix skips `0 ≤ skipA ≤ m`, `0 ≤ skipB ≤ n` and intersection value zero for disjoint lists or the shared node's value otherwise. The function receives only the heads.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

After switching to the opposite list at null, both pointers have equal total path length to a common suffix. They either reach its first node together or finish together at null.

### 2.2 Pattern Recognition

The obstacle is unequal-length prefixes leading to one shared tail. Swapping starting heads compensates for the difference without counting either length.

### 2.3 Optimal Strategy

Start one pointer per head and advance synchronously. At null redirect to the other head. Stop as soon as references agree.

### 2.4 Why This Approach?

Each pointer follows a combined route of both list lengths. Comparing references preserves node identity and needs no input edits.

## 3. Interview Explanation

I would compare node references and walk the lists with two pointers. The difficulty is that an intersection may be reached after a different number of nodes from each head. Whenever one pointer runs off its list, I send it to the start of the other list. Over the two passes each pointer traverses the same total number of nodes. If there is a common suffix, the path to its first node after switching includes both unique prefix lengths and one traversal of the common suffix, so the distances align. If the lists are disjoint the pointers end together at null. I stop as soon as the references agree, whether a real node or null. This takes O(m+n) time and constant extra space without changing either chain.

## 4. Step-by-Step Algorithm

1. Initialize one pointer per list head.
2. While the references differ, move each nonnull pointer forward and replace a null pointer with the other list's head.
3. Return the shared reference, possibly null.

## 5. Optimal Java Solution

```java
class Solution {
    public ListNode getIntersectionNode(ListNode headA, ListNode headB) {
        ListNode a = headA;
        ListNode b = headB;
        while (a != b) {
            a = a == null ? headB : a.next;
            b = b == null ? headA : b.next;
        }
        return a;
    }
}
```

### Code Explanation

Checks compare references directly with `!=`. Switching when the pointer itself is null gives both routes the same extra transition count.

## 6. Detailed Dry Run

### 6.1 Input

`A=a1→a2→C1→C2`, `B=b1→b2→b3→C1→C2`.

### 6.2 Initial State

Pointers are a1 and b1.

```mermaid
flowchart LR
    A["a1→a2"] --> C["C1→C2"]
    B["b1→b2→b3"] --> C
```

### 6.3 Execution Trace

| Advance count | Pointer A | Pointer B |
| --- | --- | --- |
| 0 | a1 | b1 |
| 1 | a2 | b2 |
| 2 | C1 | b3 |
| 3 | C2 | C1 |
| 4 | null | C2 |
| 5 | b1 | null |
| 6 | b2 | a1 |
| 7 | b3 | a2 |
| 8 | C1 | C1 |

### 6.4 Final State and Output

Return the exact node C1.

## 7. Correctness Reasoning

Let unique prefix lengths be a and b and common suffix length c. If the initial pointers do not meet first, each switched route reaches the common start after a+b+c+1 transitions (including a null-to-head switch). At equal times before that, no unique prefix node belongs to both lists, and within the common suffix a meeting cannot bypass an earlier aligned arrival. Thus the first shared reference is the suffix start. With no common nodes, both routes reach their second null after m+n+1 transitions.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Shared head | Both heads reference the same node | That node | Immediate match. |
| Separate equal values | `[1,2],[1,2]` built separately | `null` | Value equality is insufficient. |
| One-node common tail | `A:1→C, B:2→3→C` | Node C | Lengths differ. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Shared suffix plus different prefix lengths means equalizing traversed path lengths.

### 9.2 Problem-Solving Mental Model

Compute how far each pointer has gone when it reaches the shared head after visiting the other list.

### 9.3 Key Insight to Remember

Switching lists makes both pointers traverse the two unequal prefixes in opposite order.

### 9.4 Common Mistakes and Pitfalls

Compare identity, preserve input links, and allow the shared return value to be null.

### 9.5 Interviewer Expectations

Prove both intersection and disjoint termination and show why duplicate values are irrelevant.

### 9.6 Pattern Transfer

Linked List Cycle II (142) also uses path-length reasoning with two references to find a distinguished node.

### 9.7 Memory Hook

Walk yours, then mine; meet where the suffix begins.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(m+n).** For list lengths m and n, each pointer processes at most both lists and the associated null transitions.

### 10.2 Space Complexity

**O(1) auxiliary.** Two traversal references; no structural changes or visited set. **O(1) output.** Return an existing node or null.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(m+n) | For list lengths m and n, each pointer processes at most both lists and the associated null transitions. |
| Auxiliary Space | O(1) | Two traversal references; no structural changes or visited set. |
| Output Space | O(1) | Return an existing node or null. |

## 11. Quick Revision Notes

- Pattern: two pointers switching lists.
- Compare references only.
- At most two list passes per pointer.
- Bounds: O(m+n) time and O(1) space.
- Hook: swap heads at null.
- Time O(m+n). Auxiliary space O(1).
- Walk yours, then mine; meet where the suffix begins.

## 12. References

- [LeetCode 160 — Intersection of Two Linked Lists](https://leetcode.com/problems/intersection-of-two-linked-lists/description/)
