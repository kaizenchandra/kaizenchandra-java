# LeetCode 876 — Middle of the Linked List

## 1. Problem Statement

Return the middle node of a nonempty singly linked list. For an even-length list, return the later of the two middle nodes. Return the actual node rather than a new copy. The input links stay unchanged.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 876 |
| Difficulty | Easy |
| Primary Pattern | Fast and Slow Pointers |
| Supporting Patterns | Linked list traversal |
| Data Structures | Two node references |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/middle-of-the-linked-list/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `[1,2,3,4,5]` | Node 3 | It is the third of five nodes. |
| `[1,2,3,4,5,6]` | Node 4 | Choose the second middle. |

### Constraints

- The list contains 1 through 100 nodes and values lie between 1 and 100.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

When one pointer travels twice as fast as the other, reaching the end places the slower pointer halfway through the nodes.

### 2.2 Pattern Recognition

A midpoint in a forward-only chain can be found without measuring the length first by using two relative traversal speeds.

### 2.3 Optimal Strategy

Start slow and fast at the head. For every safe two-link advance of fast, advance slow by one. Return slow when fast reaches null or the last node.

### 2.4 Why This Approach?

One forward traversal suffices, and the stopping condition yields the second middle for an even-length list automatically.

## 3. Interview Explanation

I’ll use a slow and a fast pointer starting at the head. On each iteration, I advance slow by one link and fast by two, as long as fast can safely make that move. So after t iterations, slow has moved t positions and fast has moved twice that many, except it may be null after its last step. For a list of odd length, fast stops at the last node and slow is at the exact center. For a list of even length, fast advances just past the final node and slow is at the later middle. I return that node directly without changing any links. The traversal takes linear time and constant extra space.

## 4. Step-by-Step Algorithm

1. Initialize slow and fast to head.
2. While fast is non-null and has a successor, advance slow by one and fast by two.
3. Return slow.

## 5. Optimal Java Solution

```java
class Solution {
    public ListNode middleNode(ListNode head) {
        ListNode slow = head;
        ListNode fast = head;
        while (fast != null && fast.next != null) {
            slow = slow.next;
            fast = fast.next.next;
        }
        return slow;
    }
}
```

### Code Explanation

The short-circuit guard prevents evaluating fast.next at null. Allowing the second step to land on null is what gives the second middle for an even length.

## 6. Detailed Dry Run

### 6.1 Input

`head=[1,2,3,4,5,6]`.

### 6.2 Initial State

Both pointers reference node 1.

### 6.3 Execution Trace

| Round | Slow | Fast |
| --- | --- | --- |
| 1 | 2 | 3 |
| 2 | 3 | 5 |
| 3 | 4 | null |

### 6.4 Final State and Output

Return node 4, which begins the suffix `[4,5,6]`.

## 7. Correctness Reasoning

After t iterations, slow is at zero-based index t and fast at index 2t or null when 2t=n. For odd n=2k+1, fast stops at the last index 2k after k iterations, so slow is at k. For even n=2k, fast reaches null after k iterations, so slow is at k, the later middle. Both results match the contract and links are never updated.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Singleton | `[1]` | Node 1 | No movement needed. |
| Two nodes | `[1,2]` | Node 2 | Even tie chooses later node. |
| Repeated values | `[2,2,2]` | Second node | Identity depends on position. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

A single traversal must find a position expressed as a fraction of list length.

### 9.2 Problem-Solving Mental Model

Write the two pointer positions in terms of completed iterations and check odd and even termination.

### 9.3 Key Insight to Remember

Fast travels two links per one slow link, placing slow at floor(n/2).

### 9.4 Common Mistakes and Pitfalls

Stopping early because fast has no second successor returns the earlier middle for even inputs. Returning a copied node instead of slow loses the original reference.

### 9.5 Interviewer Expectations

Trace the two parity cases and explain why the null guard is safe.

### 9.6 Pattern Transfer

LeetCode 234 — Palindrome Linked List also uses two speeds, but chooses a different stopping condition to find the first-half tail.

### 9.7 Memory Hook

When fast runs out, slow is halfway through.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**Θ(n) worst case.** The fast pointer crosses n nodes in two-step advances, with one slow advancement per iteration.

### 10.2 Space Complexity

**O(1) auxiliary.** Store two references without modifying links. **O(1) output.** Return an existing node reference.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | Θ(n) worst case | The fast pointer crosses n nodes in two-step advances, with one slow advancement per iteration. |
| Auxiliary Space | O(1) | Store two references without modifying links. |
| Output Space | O(1) | Return an existing node reference. |

## 11. Quick Revision Notes

- Pattern and state — fast moves twice per slow move.
- Invariant — slow travels half of fast's traversed link count.
- Boundary — choose the later middle of an even list.
- Pitfall — permit fast to land on null after its two-link update.
- Time Θ(n) worst case. Auxiliary space O(1).
- When fast runs out, slow is halfway through.

## 12. References

- [LeetCode 876 — Middle of the Linked List](https://leetcode.com/problems/middle-of-the-linked-list/description/)
