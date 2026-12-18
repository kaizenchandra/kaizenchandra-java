# Problem 44: Reverse a doubly linked list

## 1. Problem overview

| Attribute | Details |
|---|---|
| Problem number | 44 |
| Platform | HackerRank |
| Problem title | Reverse a doubly linked list |
| Difficulty | Easy |
| Category | Linked lists |
| Primary pattern | In-place link reversal |
| Secondary patterns | Pointer invariants |
| Data structures | Three node references |
| Programming language | Java |
| Java compatibility | Java 17 target. Execution checked on Java 8, 17 and 21. |
| Optimal time complexity | O(n) |
| Auxiliary space complexity | O(1) |
| Problem URL | [Official HackerRank challenge](https://www.hackerrank.com/challenges/reverse-a-doubly-linked-list/problem) |
| Verification status | Verified |

## 2. Problem statement

Reverse a doubly linked list so that both forward and backward links describe the reversed order. Return its new head.

## 3. Constraints

- 1 ≤ t ≤ 10.
- 0 ≤ n ≤ 1,000 per list.
- 0 ≤ Node.data ≤ 1,000.

The node objects can be reused. Fixing only next pointers leaves the backward traversal inconsistent.

## 4. Input and output format

### Input format

Read t. Each case gives n followed by n values on their own lines. The starter constructs the list.

### Output format

Return the new head (null for an empty list). The driver prints values reachable by next.

### Function signature


```java
public static DoublyLinkedListNode reverse(DoublyLinkedListNode llist)
```

The first official example is shown below.

### Sample input


```text
1
4
1
2
3
4
```

### Sample output


```text
4 3 2 1
```

### Sample explanation

The nodes initially read 1,2,3,4 following next, and the reversed list reads 4,3,2,1.

## 5. Interview explanation

I reverse the two directions at every node rather than rebuilding the list. I walk through the original next references. Before changing a node, I save its original next link to keep the traversal path. Then I set its new next to its original prev and set its new prev to the saved next. The last original node becomes the new head because its original next, now prev, is null. Similarly, the first original node becomes a tail whose next is null. Each node is processed once, and I keep just a few references. This gives O(n) time and O(1) extra storage while preserving every node identity. The invariant is that each processed node already has both directions reversed, while the saved next reference still points into the untouched suffix.

## 6. Algorithmic intuition and pattern recognition

When reversing both directions in place, preserve the original next link before overwriting the pointers you need to traverse.

## 7. Approach 1 — Brute-force solution

### Intuition

Create a separate list from values visited backwards.

### Algorithm

1. Collect input node values in order.
2. Iterate them backward and allocate a new doubly linked list.
3. Return the new head.

### Pseudocode


```text
copy values along original next links
for value in reverse copy order: append new node to output
```

### Complexity

- Time O(n).
- Auxiliary space O(n).

### Limitations

Copies nodes and does not preserve identities.

## 8. Approach 2 — Improved solution

Walking backward from the original tail can build an independent copy without a values array, but still needs one new node per element. Swapping links avoids that output allocation.

## 9. Approach 3 — Optimal solution

### 9.1 Core insight

Each original next edge becomes a reversed prev edge and each original prev edge becomes a reversed next edge.

### 9.2 Algorithm

1. Start from the old head with newHead=null.
2. Save current.next before swapping current.next and current.prev.
3. Record the current node as the latest head candidate and continue through the saved reference.
4. Return the last node processed.

### 9.3 Data structure selection

The supplied DoublyLinkedListNode objects are reversed in place. The implementation holds current, saved next and new head.

### 9.4 Pseudocode


```text
current = old head; newHead = null
while current exists:
    originalNext = current.next
    current.next = current.prev
    current.prev = originalNext
    newHead = current
    current = originalNext
return newHead
```

### 9.5 Algorithm visualization

The state transitions are shown in the dry-run table in section 12.

## 10. Optimal Java code solution

Replace the starter `Result` class with this class. Keep the supplied `Solution` driver. Use the supplied DoublyLinkedListNode type with next and prev fields. This method mutates both links in place.


```java
class Result {
    public static DoublyLinkedListNode reverse(DoublyLinkedListNode llist) {
        DoublyLinkedListNode current = llist;
        DoublyLinkedListNode newHead = null;
        while (current != null) {
            DoublyLinkedListNode originalNext = current.next;
            current.next = current.prev;
            current.prev = originalNext;
            newHead = current;
            current = originalNext;
        }
        return newHead;
    }
}
```

## 11. Code walkthrough

The old traversal direction remains available in originalNext. Assigning prev from it is enough to link each processed node back toward its old successor.

## 12. Detailed dry run

### Input


```text
1
4
1
2
3
4
```

### Initial state

Original order is 1↔2↔3↔4 and newHead is null.

### Step-by-step execution

| Processed node | Saved old next | New next | New prev | Head candidate |
|---|---|---|---|---|
| 1 | 2 | null | 2 | 1 |
| 2 | 3 | 1 | 3 | 2 |
| 3 | 4 | 2 | 4 | 3 |
| 4 | null | 3 | null | 4 |

### Final output


```text
4 3 2 1
```

## 13. Proof of correctness

After processing any prefix of the original traversal order, each node in that prefix has its original links exactly swapped. The saved original next always reaches the next unprocessed node, so every original node is processed once. When all swaps are done, an original pair x.next=y and y.prev=x becomes y.next=x and x.prev=y. The original tail now has prev=null and starts the reversed list. The original head now has next=null and ends it. The empty case returns the initialized null reference.

## 14. Time and space complexity analysis

Let n be the number of nodes in the given list.

### Time complexity

The loop takes one iteration per node, so Θ(n) time.

### Space complexity

Only a few references are held. Existing node objects constitute the output. No new list is allocated.

### Approach comparison

| Approach | Time complexity | Auxiliary space | Advantages | Limitations |
|---|---|---|---|---|
| Baseline | O(n) | O(n) | Produces an independent list | Copies nodes and does not preserve identities. |
| Recommended | O(n) | O(1) | Preserves every node identity | Changes the input links in place |

## 15. Edge cases and boundary conditions

- An empty input returns null.
- One node remains unchanged.
- Repeated values preserve separate nodes.
- The new head must have null prev.

## 16. Test cases and expected results

A slash in the input or output column separates lines. Every listed case was executed locally through the official Java 8 driver with added backward-link and length checks. Additional examples were independently derived before execution.

| Test case | Input | Expected output | Purpose | Verification |
|---|---|---|---|---|
| TC01 | `1 / 4 / 1 / 2 / 3 / 4` | `4 3 2 1` | Official sample 1 | TESTED |
| TC02 | `1 / 0` | No output | Empty list | TESTED |
| TC03 | `1 / 1 / 7` | `7` | Singleton | TESTED |
| TC04 | `1 / 2 / 3 / 6` | `6 3` | Two elements | TESTED |
| TC05 | `1 / 3 / 2 / 1 / 2` | `2 1 2` | Duplicate values | TESTED |

## 17. Common mistakes and interview pitfalls

- Save the old next before swapping.
- Reverse prev as well as next.
- Return the original tail, not the supplied head.

## 18. Interview follow-up questions and answers

- Can you keep the original list? Allocate a separate reversed list by walking backward from the tail.
- Do you need the original tail as an argument? No. The traversal remembers the last node processed.
- How would you reverse only a sublist? Swap internal links and reconnect both boundary pairs.

## 19. Key takeaways and revision notes

Save original next, swap both links, and continue along the saved pointer. Time O(n), auxiliary space O(1).

## 20. References and validation status

- Specification **VERIFIED**. The canonical challenge page supplies the statement, constraints, samples, and Java 8 starter. [HackerRank challenge](https://www.hackerrank.com/challenges/reverse-a-doubly-linked-list/problem).
- Java **COMPILED**. JDK 17 built the Java solution and its execution driver with both `--release 8` and `--release 17`. The Java 8 build ran on JDK 8. The Java 17 build ran on JDK 17 and JDK 21.
- Official samples **TESTED**. 1 official sample input/output sets passed.
- Additional cases **TESTED**. 4 table cases and the dry run passed. 1 stress cases passed.
- Differential testing **DIFFERENTIAL_TESTED**. 100 generated stdin cases matched an independent reference using seed 1729. Reference method — Reverse the original value sequence and check forward and backward links with the local driver.
- HackerRank submission **UNVERIFIED**. No submission was made.
