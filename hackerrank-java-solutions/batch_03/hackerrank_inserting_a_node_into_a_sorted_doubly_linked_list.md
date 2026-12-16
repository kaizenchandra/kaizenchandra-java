# Problem 70: Inserting a Node Into a Sorted Doubly Linked List

## 1. Problem overview

| Attribute | Details |
|---|---|
| Problem number | 70 |
| Platform | HackerRank |
| Problem title | Inserting a Node Into a Sorted Doubly Linked List |
| Difficulty | Easy |
| Category | Linked lists |
| Primary pattern | Ordered doubly linked splice |
| Secondary patterns | Bidirectional link invariants |
| Data structures | Supplied nodes and four link updates |
| Programming language | Java |
| Java compatibility | Java 17 target. Executed locally on Java 8, 17, and 21. |
| Optimal time complexity | O(n) |
| Auxiliary space complexity | O(1) |
| Problem URL | [Official HackerRank challenge](https://www.hackerrank.com/challenges/insert-a-node-into-a-sorted-doubly-linked-list/problem) |
| Verification status | Verified |

## 2. Problem statement

Insert one value into an ascending doubly linked list. Return the head and preserve both next and prev links.

## 3. Constraints

- 1 ≤ t ≤ 10.
- 1 ≤ n ≤ 1,000 in written bounds.
- Existing data is in 1..1,000.
- The statement describes empty lists as sorted, and the implementation also handles a null head.

The list is already sorted, so finding the first valid gap takes one traversal. Rewiring only needs nearby nodes.

## 4. Input and output format

### Input format

Read t. For each test read n, n node values, and the new data, each on its own line.

### Output format

Return the resulting head. The driver prints the forward traversal.

### Function signature

```java
public static DoublyLinkedListNode sortedInsert(DoublyLinkedListNode llist, int data)
```

### Sample input

The first official sample is shown below.

```text
1
4
1
3
4
10
5
```

### Sample output

```text
1 3 4 5 10
```

### Sample explanation

New value 5 follows 4 and precedes 10.

## 5. Interview explanation

I scan the sorted list until I reach the first node whose key is at least the new key. That splits the chain into the predecessor before the gap and the successor after it. I link the new node to both of them, then update each neighbor’s link back to the new node if that neighbor exists. If the predecessor is null, the new node becomes the head. If the successor is null, the same splice appends it. The stopping rule inserts before equal values and still preserves sorted order. All existing objects remain in the original order and only the links touching the gap are changed. Walking the result backward is a useful check because incorrect prev links can be hidden when the driver prints only next links.

## 6. Algorithmic intuition and pattern recognition

An ordered splice is about finding a gap, then establishing both directions of each new adjacency. Treat null as a normal boundary.

## 7. Approach 1 — Brute-force solution

### Intuition

Extract, insert and rebuild a list.

### Algorithm

1. Read every existing value into a temporary sequence.
2. Insert the new value at the ordered position.
3. Allocate new nodes and connect both directions.

### Pseudocode

```text
copy values; insert in sorted order; rebuild links
```

### Complexity

- Time O(n).
- Auxiliary space O(n).

### Limitations

Rebuilds the entire list and discards node identities.

## 8. Approach 2 — Improved solution

With a reference to the insertion gap, no search is needed. Given only the head, a forward scan is the practical approach.

## 9. Approach 3 — Optimal solution

### 9.1 Core insight

The valid gap has a smaller predecessor and a successor at least as large, when either exists.

### 9.2 Algorithm

1. Track previous and current while current.data is below the insertion value.
2. Set both new links.
3. If the successor exists, assign its prev.
4. If the predecessor exists, assign its next, otherwise return the new head.

### 9.3 Data structure selection

Only the predecessor, successor and the required inserted node are needed.

### 9.4 Pseudocode

```text
while current exists and current.data < data: advance both
new.prev = previous; new.next = current
if current: current.prev = new
if previous: previous.next = new; return head
return new
```

### 9.5 Algorithm visualization

The problem-specific trace in section 12 shows the state transitions.

## 10. Optimal Java code solution

Replace the supplied Result class and keep the driver. Put any imports above the class. Existing next and prev links at the insertion gap are modified in place.

```java
class Result {
    public static DoublyLinkedListNode sortedInsert(DoublyLinkedListNode llist, int data) {
        DoublyLinkedListNode previous = null;
        DoublyLinkedListNode current = llist;
        while (current != null && current.data < data) {
            previous = current;
            current = current.next;
        }

        DoublyLinkedListNode inserted = new DoublyLinkedListNode(data);
        inserted.prev = previous;
        inserted.next = current;
        if (current != null) {
            current.prev = inserted;
        }
        if (previous == null) {
            return inserted;
        }
        previous.next = inserted;
        return llist;
    }
}
```

## 11. Code walkthrough

At the head there is no previous node. At the tail current is null. Neither boundary needs an extra dummy node.

## 12. Detailed dry run

### Input

```text
1
4
1
3
4
10
5
```

### Initial state

previous=null; current points to 1.

### Step-by-step execution

| Stage | Previous | Current | Action |
|---|---|---|---|
| After scan of 1,3,4 | 4 | 10 | stop because 10 ≥ 5 |
| Link new node | 4 | 10 | prev=4 and next=10 |
| Reconnect neighbors | 4 | 10 | 4.next and 10.prev point to 5 |

### Final output

```text
1 3 4 5 10
```

## 13. Proof of correctness

Before every scan iteration all earlier nodes have keys below the new value. At termination the current key is at least the new value or no successor exists. The splice leaves every original adjacency outside the gap unchanged and creates matching next/prev pointers on either side of the new node. The key inequalities across these adjacencies preserve sorted order. The predecessor test produces the correct head for all boundaries.

## 14. Time and space complexity analysis

n is the original list length.

### Time complexity

At most n nodes are scanned. Head insertion is constant time.

### Space complexity

The required output node plus a fixed number of references is sufficient.

### Approach comparison

| Approach | Time | Auxiliary space | Advantages | Limitations |
|---|---|---|---|---|
| Baseline | O(n) | O(n) | Direct correctness reference | Rebuilds the entire list and discards node identities. |
| Recommended | O(n) | O(1) | The valid gap has a smaller predecessor and a successor at least as large, when either exists. | Uses the verified input contract |

## 15. Edge cases and boundary conditions

- Insertion before the old head changes the return value.
- Appending sets new.next to null.
- Equal values remain in nondecreasing order.
- An empty list is handled by the two null neighbors.

## 16. Test cases and expected results

Slashes in test inputs and outputs separate lines. Additional expected results were independently derived and then compared through the Java driver.

| Test | Input | Expected output | Purpose | Verification |
|---|---|---|---|---|
| TC01 | `1 / 4 / 1 / 3 / 4 / 10 / 5` | `1 3 4 5 10` | Official sample 1 | TESTED |
| TC02 | `1 / 2 / 3 / 4 / 1` | `1 3 4` | New head | TESTED |
| TC03 | `1 / 2 / 3 / 4 / 6` | `3 4 6` | New tail | TESTED |
| TC04 | `1 / 3 / 2 / 2 / 4 / 2` | `2 2 2 4` | Repeated value | TESTED |
| TC05 | `1 / 1 / 3 / 2` | `2 3` | Single original node | TESTED |

## 17. Common mistakes and interview pitfalls

- Set the successor’s prev as well as the predecessor’s next.
- Maintain prev=null at the head.
- Do not skip the head return when previous is absent.

## 18. Interview follow-up questions and answers

- How would you insert after existing equal keys? Continue past them with ≤.
- What if a tail pointer is available? A backward scan may help when the new key is large.
- How can you verify consistency? Check that each non-null next points back through prev.

## 19. Key takeaways and revision notes

Identify the sorted gap and repair both directions. Time O(n), extra space O(1).

## 20. References and validation status

- Specification **VERIFIED**. The supplied DoublyLinkedListNode includes both link fields. Local validation checked forward values and every backward link. [Official HackerRank challenge](https://www.hackerrank.com/challenges/insert-a-node-into-a-sorted-doubly-linked-list/problem).
- Compilation **COMPILED**. JDK 17 compiled Java 8 and Java 17 builds, which ran locally on Java 8, 17, and 21.
- Samples and additional cases **TESTED**. 1 official sample sets, 4 additional cases, the dry run, and 0 separate stress cases passed.
- Differential testing **DIFFERENTIAL_TESTED**. 100 generated comparisons passed with seed 1729. Reference method — Insert into a copied sequence and sort, with backward-link checks in the Java driver.
- HackerRank submission **UNVERIFIED**. No submission was made.
