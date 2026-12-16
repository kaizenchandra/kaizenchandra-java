# LeetCode 203 — Remove Linked List Elements

## 1. Problem Statement

Remove every linked-list node whose value equals val. Return the first retained node or null when no nodes remain. Preserve the order of retained nodes. The solution rewires the existing list links.

### Problem Information

| Attribute | Details |
| --- | --- |
| LeetCode Number | 203 |
| Difficulty | Easy |
| Primary Pattern | Linked List Manipulation |
| Supporting Patterns | Dummy head, stable removal |
| Data Structures | List node references |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/remove-linked-list-elements/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| head=[1,2,6,3,4,5,6], val=6 | [1,2,3,4,5] | Remove a middle match and a matching tail. |
| head=[], val=1 | [] | An empty list stays empty. |

### Constraints

- The list contains 0 to 10,000 nodes. All node values are in [1,50] and val is in [0,50].
- The head, consecutive runs, and the tail may all need deletion.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

Removing a node requires access to the preceding retained link. A dummy node provides such a predecessor even at the head.

### 2.2 Pattern Recognition

Deleting nodes in a singly linked list, including leading nodes, suggests a sentinel and a scan that examines the successor of the latest retained predecessor.

### 2.3 Optimal Strategy

Link a dummy node to the original head. While the predecessor has a successor, bypass the successor on a matching value or advance the predecessor when retaining it. Return the dummy's final successor.

### 2.4 Why This Approach?

The same pointer operation removes a head, internal, or tail node. Keeping the predecessor in place after deletion lets the next iteration handle consecutive matches.

## 3. Interview Explanation

I would put a dummy node before the head so that even the first real node has a predecessor. I keep a pointer to the last retained node, initially the dummy, and inspect its successor. If that successor has the target value, I bypass it by linking the predecessor to the successor's next node. I keep the predecessor in place after a deletion because the new successor might also match. If the successor should stay, I advance the predecessor to it. This preserves the order of all retained nodes and handles removing every node without a separate head case. At the end I return the dummy's successor. The scan visits each original node once with constant extra storage.

## 4. Step-by-Step Algorithm

1. Create a dummy node and point it at the input head.
2. Start the predecessor at the dummy.
3. While a successor exists, bypass it if its value equals val.
4. Otherwise move the predecessor to that retained successor.
5. Return dummy.next after all nodes are considered.

## 5. Optimal Java Solution

```java
class Solution {
    public ListNode removeElements(ListNode head, int val) {
        ListNode dummy = new ListNode(0);
        dummy.next = head;
        ListNode previous = dummy;
        while (previous.next != null) {
            if (previous.next.val == val) {
                previous.next = previous.next.next;
            } else {
                previous = previous.next;
            }
        }
        return dummy.next;
    }
}
```

### Code Explanation

The comparison never reads the dummy's value. Assigning predecessor.next to the successor's next preserves access to the unprocessed suffix before advancing any pointer.

## 6. Detailed Dry Run

### 6.1 Input

head=[6,6,1,6,2,6], val=6.

### 6.2 Initial State

The dummy points to the first 6. No actual node has been retained.

```mermaid
flowchart LR
    A["Predecessor"] --> B["Matching node"] --> C["Next node"]
    A -. "splice directly to successor" .-> C
```

### 6.3 Execution Trace

| Predecessor | Next value | Operation | Current chain after dummy |
| --- | --- | --- | --- |
| Dummy | 6 | Bypass | [6,1,6,2,6] |
| Dummy | 6 | Bypass | [1,6,2,6] |
| Dummy | 1 | Advance to 1 | [1,6,2,6] |
| 1 | 6 | Bypass | [1,2,6] |
| 1 | 2 | Advance to 2 | [1,2,6] |
| 2 | 6 | Bypass | [1,2] |

### 6.4 Final State and Output

Return the original node valued 1, now followed by 2.

## 7. Correctness Reasoning

Before each iteration, nodes up through the predecessor are exactly the retained prefix, and its successor is the first unprocessed node. Bypassing a match keeps the prefix and removes exactly that node. Advancing over a nonmatch extends the retained prefix in original order. Both decisions move the unprocessed boundary by one original node. When no successor remains, the dummy points to precisely all retained nodes and no removed nodes.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Empty | [], val=1 | [] | The initial successor is null. |
| All matching | [7,7,7], val=7 | [] | The dummy never advances. |
| No matches | [1,2], val=0 | [1,2] | Original order and nodes preserved. |
| Multiple boundary removals | [6,6,1,6,2,6], val=6 | [1,2] | Head, consecutive and tail matches. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Look for singly linked removal that can affect the head or consecutive successors.

### 9.2 Problem-Solving Mental Model

Maintain the last retained predecessor and inspect exactly one link ahead.

### 9.3 Key Insight to Remember

A sentinel head lets the same splice remove every possible matching position.

### 9.4 Common Mistakes and Pitfalls

Do not advance the predecessor after deletion and return the dummy successor rather than the original head.

### 9.5 Interviewer Expectations

Explain pointer safety, mutation, and how the algorithm handles an entirely deleted list.

### 9.6 Pattern Transfer

The same dummy-head scan performs stable filtering for other singly linked lists.

### 9.7 Memory Hook

Look one node ahead and splice matches out.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**Θ(n).** Inspect each of the n original nodes once.

### 10.2 Space Complexity

**O(1) auxiliary.** Use a dummy node and a constant number of references. **O(1) additional nodes output.** Return the existing retained list, logically of length r.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
| --- | --- | --- |
| Time Complexity | Θ(n) | Inspect each of the n original nodes once. |
| Auxiliary Space | O(1) | Use a dummy node and a constant number of references. |
| Output Space | O(1) additional nodes | Return the existing retained list, logically of length r. |

## 11. Quick Revision Notes

- Pattern: sentinel-assisted linked-list filtering.
- Keep the predecessor when deleting.
- Return its initial dummy's final next link.
- Θ(n) time, O(1) auxiliary space.
- Look one node ahead and splice matches out.

## 12. References

- [LeetCode 203 — Remove Linked List Elements](https://leetcode.com/problems/remove-linked-list-elements/description/)
