# LeetCode 234 — Palindrome Linked List

## 1. Problem Statement

Return whether the values in a singly linked list read the same forward and backward. The implementation temporarily reverses the second half but restores the original next links before returning.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 234 |
| Difficulty | Easy |
| Primary Pattern | Fast and Slow Pointers |
| Supporting Patterns | Linked list reversal; restoration |
| Data Structures | Singly linked list |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/palindrome-linked-list/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `[1,2,2,1]` | true | Mirrored values are equal. |
| `[1,2]` | false | The outer pair differs. |

### Constraints

- The list contains 1 through 100,000 nodes. Values lie in `[0,9]`.
- The follow-up asks for linear time and constant auxiliary space.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

A singly linked list cannot be traversed backward. Reversing the second half allows the mirrored positions to be compared in one synchronized forward pass.

### 2.2 Pattern Recognition

A symmetric comparison on forward-only nodes and a constant-space requirement suggest finding a midpoint with two speeds and in-place half reversal.

### 2.3 Optimal Strategy

Stop slow at the last node of the first half, or at the center of an odd list. Reverse its suffix, compare it against the prefix, then reverse that suffix back even if a mismatch was found.

### 2.4 Why This Approach?

The suffix supplies exactly one node per mirrored pair, so the odd middle is ignored automatically. Restoration preserves caller-visible input without extra storage.

## 3. Interview Explanation

I need to compare the values at both ends, but the list only moves forward. I’ll first find the midpoint with slow and fast pointers. The stopping rule leaves slow at the end of the first half for an even length, or at the center for an odd length. Then I’ll reverse everything after slow and walk that reversed chain alongside the original head. The reversed side has exactly the number of pairs I need to check, so an odd middle needs no special comparison. I’ll save whether the values matched and reverse the suffix again before returning, even if I find a mismatch. The work is linear, and only a few pointers are needed.

## 4. Step-by-Step Algorithm

1. Advance slow by one and fast by two while fast has two more nodes.
2. Reverse the chain after slow, saving its new head.
3. Compare a pointer from the original head with one from the reversed suffix. Stop when the suffix ends or a pair differs.
4. Reverse the suffix again and reconnect it at slow. Return the comparison result.

## 5. Optimal Java Solution

```java
class Solution {
    public boolean isPalindrome(ListNode head) {
        ListNode slow = head;
        ListNode fast = head;
        while (fast.next != null && fast.next.next != null) {
            slow = slow.next;
            fast = fast.next.next;
        }

        ListNode reversed = reverse(slow.next);
        ListNode left = head;
        ListNode right = reversed;
        boolean matches = true;
        while (right != null) {
            if (left.val != right.val) {
                matches = false;
                break;
            }
            left = left.next;
            right = right.next;
        }
        slow.next = reverse(reversed);
        return matches;
    }

    private ListNode reverse(ListNode current) {
        ListNode previous = null;
        while (current != null) {
            ListNode next = current.next;
            current.next = previous;
            previous = current;
            current = next;
        }
        return previous;
    }
}
```

### Code Explanation

The helper reversal saves each next pointer before redirecting it. The mismatch branch breaks the comparison loop rather than returning early, which guarantees restoration.

## 6. Detailed Dry Run

### 6.1 Input

`head=[1,2,3,2,1]`.

### 6.2 Initial State

Both midpoint pointers are at the first node. The loop stops with slow at the value 3.

```mermaid
flowchart LR
    A["Original left first: 1"] --> B["Original left second: 2"]
    C["Reversed suffix first: 1"] --> D["Reversed suffix second: 2"]
    A -. compare .-> C
    B -. compare .-> D
```

### 6.3 Execution Trace

| Phase | State or pair | Decision |
| --- | --- | --- |
| Reverse second half | [2,1] becomes [1,2] | Save reversed head. |
| Pair 1 | 1 vs 1 | Match. |
| Pair 2 | 2 vs 2 | Match. |
| Restore | [1,2] becomes [2,1] | Reconnect after 3. |

### 6.4 Final State and Output

Return true and preserve the chain `[1,2,3,2,1]`.

## 7. Correctness Reasoning

After t midpoint moves, slow advances t nodes and fast advances twice as many. The stopping test leaves floor(n/2) nodes after slow for both even and odd lengths. Reversing those nodes changes their traversal order to last-to-middle, so the comparison checks exactly all mirrored pairs. The middle of an odd list compares with itself and is irrelevant. A mismatch therefore certifies false, and all matching pairs certify true. Repeating the reversal restores each original successor and assigning it back to slow restores the full chain.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Singleton | `[1]` | true | No suffix or pairs. |
| Even match | `[1,2,2,1]` | true | Both pairs match. |
| Early mismatch | `[1,2,3,4]` | false | Input links still restored. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Only forward links exist, but the required check is mirrored by index.

### 9.2 Problem-Solving Mental Model

Arrange one half in the opposite direction, compare only the shorter side, and restore any links changed.

### 9.3 Key Insight to Remember

The reversed suffix has exactly one entry for each mirror pair.

### 9.4 Common Mistakes and Pitfalls

Returning directly on mismatch leaves part of the caller's list reversed. Moving the midpoint too far skips the central pair for an even list.

### 9.5 Interviewer Expectations

Trace both parity cases and explain restoration with the same extra-space bound.

### 9.6 Pattern Transfer

LeetCode 206 — Reverse Linked List is the local pointer operation used twice.

### 9.7 Memory Hook

Find the half, reverse, compare, and restore.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**Θ(n) worst case.** Locate the midpoint, reverse the suffix, compare the pairs and restore the suffix, each with linear total work in n nodes.

### 10.2 Space Complexity

**O(1) auxiliary.** Only node pointers and a boolean are stored. **O(1) output.** Return a boolean.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | Θ(n) worst case | Locate the midpoint, reverse the suffix, compare the pairs and restore the suffix, each with linear total work in n nodes. |
| Auxiliary Space | O(1) | Only node pointers and a boolean are stored. |
| Output Space | O(1) | Return a boolean. |

## 11. Quick Revision Notes

- Pattern and state — midpoint, reversed suffix and forward comparison.
- Invariant — every visited pair corresponds to mirrored original positions.
- Boundary — odd center is skipped automatically.
- Pitfall — restore links before both true and false returns.
- Time Θ(n) worst case. Auxiliary space O(1).
- Find the half, reverse, compare, and restore.

## 12. References

- [LeetCode 234 — Palindrome Linked List](https://leetcode.com/problems/palindrome-linked-list/description/)
