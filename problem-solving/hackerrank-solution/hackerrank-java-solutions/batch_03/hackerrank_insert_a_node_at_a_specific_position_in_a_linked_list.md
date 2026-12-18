# Problem 69: Insert a node at a specific position in a linked list

## 1. Problem overview

| Attribute | Details |
|---|---|
| Problem number | 69 |
| Platform | HackerRank |
| Problem title | Insert a node at a specific position in a linked list |
| Difficulty | Easy |
| Category | Linked lists |
| Primary pattern | Predecessor splice |
| Secondary patterns | Zero-based indexing |
| Data structures | Supplied node and one new node |
| Programming language | Java |
| Java compatibility | Java 17 target. Executed locally on Java 8, 17, and 21. |
| Optimal time complexity | O(position + 1) |
| Auxiliary space complexity | O(1) |
| Problem URL | [Official HackerRank challenge](https://www.hackerrank.com/challenges/insert-a-node-at-a-specific-position-in-a-linked-list/problem) |
| Verification status | Verified |

## 2. Problem statement

Insert a new singly linked node with the given data at a zero-based position. Return the resulting head. Inserting at n appends it.

## 3. Constraints

- 1 ≤ n ≤ 1,000.
- Existing node values are between 1 and 1,000.
- 0 ≤ position ≤ n.

Accessing a position needs a forward traversal. One splice preserves existing node identities. Use the supplied SinglyLinkedListNode.

## 4. Input and output format

### Input format

Read n, one value per line, then the new data, then the insertion position.

### Output format

Return the new list head. The driver prints its values in order.

### Function signature

```java
public static SinglyLinkedListNode insertNodeAtPosition(SinglyLinkedListNode llist, int data, int position)
```

### Sample input

The first official sample is shown below.

```text
3
16
13
7
1
2
```

### Sample output

```text
16 13 1 7
```

### Sample explanation

At position 2, 1 goes between 13 and 7.

## 5. Interview explanation

I treat the index as the number of existing nodes that must remain ahead of the new node. At index zero I link the new node directly to the old head and return it. For any other index I walk to the predecessor, which is at position minus one. I point the new node at the predecessor’s old successor before rewiring the predecessor, so I never lose the rest of the list. Appending uses the same logic because the old successor is null. The traversal only reaches the predecessor, and no other links change. This takes time proportional to the target position and constant space apart from the required node. At the head the special case is only about the returned reference. The new node still points to the intact old chain.

## 6. Algorithmic intuition and pattern recognition

Singly linked lists have no backward links. Identify the predecessor first, then preserve its outgoing link before assigning the new one.

## 7. Approach 1 — Brute-force solution

### Intuition

Copy values into an indexed list, insert by index, and rebuild.

### Algorithm

1. Traverse and copy all nodes.
2. Insert the new value into the temporary sequence.
3. Rebuild the chain.

### Pseudocode

```text
values = copy old sequence
insert data at position
return rebuilt list
```

### Complexity

- Time O(n).
- Auxiliary space O(n).

### Limitations

Copies all values and loses the original node identities.

## 8. Approach 2 — Improved solution

A dummy predecessor can unify head and interior cases but allocates an unnecessary extra node here. Handling position zero directly has the same asymptotic cost.

## 9. Approach 3 — Optimal solution

### 9.1 Core insight

Splice immediately after the node at position−1, or before the head for position zero.

### 9.2 Algorithm

1. Allocate the new node.
2. For position zero link it to the head and return it.
3. Otherwise walk to the predecessor.
4. Link new to the successor, then link predecessor to new.

### 9.3 Data structure selection

Use the supplied node constructor and a temporary predecessor reference.

### 9.4 Pseudocode

```text
if position==0: return new node pointing to head
walk to index position−1
new.next = predecessor.next
predecessor.next = new
return head
```

### 9.5 Algorithm visualization

The problem-specific trace in section 12 shows the state transitions.

## 10. Optimal Java code solution

Replace the supplied Result class and keep the driver. Put any imports above the class. The input chain’s next links are changed in place. The existing nodes are reused.

```java
class Result {
    public static SinglyLinkedListNode insertNodeAtPosition(SinglyLinkedListNode llist, int data, int position) {
        SinglyLinkedListNode inserted = new SinglyLinkedListNode(data);
        if (position == 0) {
            inserted.next = llist;
            return inserted;
        }
        SinglyLinkedListNode previous = llist;
        for (int index = 1; index < position; index++) {
            previous = previous.next;
        }
        inserted.next = previous.next;
        previous.next = inserted;
        return llist;
    }
}
```

## 11. Code walkthrough

The successor assignment occurs first. Appending sets new.next to null automatically.

## 12. Detailed dry run

### Input

```text
3
16
13
7
1
2
```

### Initial state

The old head is 16 and a new node containing 1 has been allocated.

### Step-by-step execution

| Stage | Predecessor | New link |
|---|---|---|
| Start | 16 at index 0 | none |
| Advance once | 13 at index 1 | none |
| Save the suffix | 13 | 1→7 |
| Splice | 13 | 13→1 |

### Final output

```text
16 13 1 7
```

## 13. Proof of correctness

At position zero, linking the new node to the old head gives the correct order immediately. At positive position p, the loop advances the predecessor exactly p−1 links from index zero, so its successor was the former position-p node or null. The two assignments insert exactly one node between the predecessor and that successor while preserving both existing prefix and suffix orders. Returning the old head is correct for non-head insertions.

## 14. Time and space complexity analysis

p is the zero-based insertion position.

### Time complexity

Allocation and rewiring cost constant time. Walking to the predecessor costs max(0,p−1) steps.

### Space complexity

Only one required output node and a few references are allocated.

### Approach comparison

| Approach | Time | Auxiliary space | Advantages | Limitations |
|---|---|---|---|---|
| Baseline | O(n) | O(n) | Direct correctness reference | Copies all values and loses the original node identities. |
| Sentinel predecessor | O(position + 1) | O(1) | Unifies the head case | Allocates a temporary extra node |
| Recommended | O(position + 1) | O(1) | Splice immediately after the node at position−1, or before the head for position zero. | Uses the verified input contract |

## 15. Edge cases and boundary conditions

- Position zero changes the head.
- Position n appends.
- A repeated data value creates a new identity.

## 16. Test cases and expected results

Slashes in test inputs and outputs separate lines. Additional expected results were independently derived and then compared through the Java driver.

| Test | Input | Expected output | Purpose | Verification |
|---|---|---|---|---|
| TC01 | `3 / 16 / 13 / 7 / 1 / 2` | `16 13 1 7` | Official sample 1 | TESTED |
| TC02 | `1 / 4 / 2 / 0` | `2 4` | Prepend | TESTED |
| TC03 | `1 / 4 / 6 / 1` | `4 6` | Append | TESTED |
| TC04 | `3 / 2 / 5 / 6 / 5 / 2` | `2 5 5 6` | Insert duplicate | TESTED |
| TC05 | `2 / 1 / 3 / 2 / 1` | `1 2 3` | First interior position | TESTED |

## 17. Common mistakes and interview pitfalls

- Do not move to position p and then insert after it.
- Preserve the old next before rewiring.
- Return the new head for position zero.

## 18. Interview follow-up questions and answers

- How could head insertion share the same path? Start from a dummy predecessor.
- What if the predecessor is already supplied? Splicing is constant time.
- Can you undo an insertion? Keep the predecessor or old head and bypass the inserted node.

## 19. Key takeaways and revision notes

Find the predecessor and connect the new node before changing the old outgoing link. Time O(position + 1), extra space O(1).

## 20. References and validation status

- Specification **VERIFIED**. The canonical challenge page supplies the problem statement, difficulty, constraints, examples, and Java starter. [Official HackerRank challenge](https://www.hackerrank.com/challenges/insert-a-node-at-a-specific-position-in-a-linked-list/problem).
- Compilation **COMPILED**. JDK 17 compiled Java 8 and Java 17 builds, which ran locally on Java 8, 17, and 21.
- Samples and additional cases **TESTED**. 1 official sample sets, 4 additional cases, the dry run, and 0 separate stress cases passed.
- Differential testing **DIFFERENTIAL_TESTED**. 100 generated comparisons passed with seed 1729. Reference method — Use indexed list insertion and compare values.
- HackerRank submission **UNVERIFIED**. No submission was made.
