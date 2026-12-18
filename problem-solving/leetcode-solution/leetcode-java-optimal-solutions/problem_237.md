# LeetCode 237 — Delete Node in a Linked List

## 1. Problem Statement

Delete the value of a specified non-tail node in a singly linked list. The method receives only that node, while the judge observes the chain from the original head. The final chain must be one node shorter, omit the specified value, and preserve the relative order of every other value. Node values are unique. The change is made in place.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 237 |
| Difficulty | Medium |
| Primary Pattern | Linked List Manipulation |
| Supporting Patterns | In-place successor copy |
| Data Structures | Singly linked nodes |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/delete-node-in-a-linked-list/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `head=[4,5,1,9], node=5` | `[4,1,9]` | Remove the value 5 from the observable chain. |
| `head=[4,5,1,9], node=1` | `[4,5,9]` | The successor is the tail and supplies the replacement value. |

### Constraints

- There are 2 to 1000 nodes with unique values in `[−1000,1000]`.
- The supplied node belongs to the list and has a nonnull successor.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

The visible deletion is about values and length. Copy the successor's value into the reachable node, then bypass the successor.

### 2.2 Pattern Recognition

Only the target reference is available, so normal predecessor rewiring is impossible. The explicit non-tail guarantee provides exactly one accessible node that can be bypassed.

### 2.3 Optimal Strategy

Save the successor, copy its value into the target, and redirect the target's next link to the successor's next node.

### 2.4 Why This Approach?

Both operations are local. The unchanged incoming link now leads to the successor's value in its original relative order.

## 3. Interview Explanation

The usual deletion would redirect the predecessor to the successor, but here I have only the target node. I would use the fact that the judge cares about the resulting values and the chain length. The node is guaranteed to have a successor, so I can copy the successor's value into the target and then make the target's next link skip that successor. The prefix still reaches the same object, but it now sees the successor's value at that position. The rest of the suffix stays in the same order and the chain has one fewer reachable node. This also works when the target is the head or when the successor is the tail. The two field writes take constant time and I only need one temporary reference.

## 4. Step-by-Step Algorithm

1. Read and save the given node's successor.
2. Copy the successor's value into the given node.
3. Set the given node's next reference to the successor's next reference.

## 5. Optimal Java Solution

```java
class Solution {
    public void deleteNode(ListNode node) {
        ListNode successor = node.next;
        node.val = successor.val;
        node.next = successor.next;
    }
}
```

### Code Explanation

Saving the successor keeps both its value and following link available. Writing a null following link is correct when the successor was the tail.

## 6. Detailed Dry Run

### 6.1 Input

`head=[4,5,1,9], node=5`. Let A be the object initially holding 5 and B its successor initially holding 1.

### 6.2 Initial State

The chain is `4 → A(5) → B(1) → 9`.

```mermaid
flowchart LR
    A["Before: 4 → A(5) → B(1) → 9"] --> B["Copy B's value into A"]
    B --> C["After: 4 → A(1) → 9"]
```

### 6.3 Execution Trace

| Operation | A value | A.next | Reachable sequence |
| --- | --- | --- | --- |
| Save B | 5 | B | [4,5,1,9] |
| Copy B.val | 1 | B | [4,1,1,9] |
| Set A.next to B.next | 1 | Node holding 9 | [4,1,9] |

### 6.4 Final State and Output

The original head now traverses `[4,1,9]`.

## 7. Correctness Reasoning

Before editing, the chain is prefix, target value, successor value, suffix. The copy changes the middle values to two instances of the successor's value. Bypassing the second object leaves prefix, exactly one successor value, suffix. The operation deletes one reachable position and, by original uniqueness, removes the target value everywhere.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Minimum length, delete head | `[4,5], node=4` | `[5]` | The head object is retained with a changed value. |
| Penultimate target | `[4,5,1], node=5` | `[4,1]` | Successor's next is null. |
| Negative values | `[-5,0,8], node=0` | `[-5,8]` | Value sign has no effect. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Only the node is given, the tail is excluded, and deletion is defined on the visible sequence.

### 9.2 Problem-Solving Mental Model

Ask which reachable link you can edit and how to preserve the value that would otherwise disappear.

### 9.3 Key Insight to Remember

Make the given node carry the successor's value, then bypass the successor object.

### 9.4 Common Mistakes and Pitfalls

Assigning the local reference does not alter the chain. Preserve the successor value before removing its link.

### 9.5 Interviewer Expectations

Explain the distinction between object identity and the required value sequence, and why the non-tail guarantee matters.

### 9.6 Pattern Transfer

Remove Nth Node From End of List (19) supplies the head, allowing direct predecessor rewiring.

### 9.7 Memory Hook

Copy next, then skip next.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(1).** Read and rewrite a constant number of fields.

### 10.2 Space Complexity

**O(1) auxiliary.** Hold one successor reference. **O(1) output.** The modified chain is visible through the original head.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(1) | Read and rewrite a constant number of fields. |
| Auxiliary Space | O(1) | Hold one successor reference. |
| Output Space | O(1) | The modified chain is visible through the original head. |

## 11. Quick Revision Notes

- Pattern: local linked-list rewrite.
- Requires a successor.
- Original target value vanishes, subsequent values stay ordered.
- Bounds: O(1) time and space.
- Hook: copy next, skip next.
- Time O(1). Auxiliary space O(1).
- Copy next, then skip next.

## 12. References

- [LeetCode 237 — Delete Node in a Linked List](https://leetcode.com/problems/delete-node-in-a-linked-list/description/)
