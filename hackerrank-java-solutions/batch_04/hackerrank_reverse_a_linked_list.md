# Problem 100: Reverse a linked list

## 1. Problem overview

| Attribute | Details |
|---|---|
| Problem number | 100 |
| Platform | HackerRank |
| Problem title | Reverse a linked list |
| Difficulty | Easy |
| Category | Linked lists |
| Primary pattern | Iterative in-place reversal |
| Secondary patterns | Reversed prefix invariant |
| Data structures | Three node references |
| Programming language | Java |
| Java compatibility | Java 17 target. Executed locally on Java 8, 17, and 21. |
| Optimal time complexity | O(n) |
| Auxiliary space complexity | O(1) |
| Problem URL | [Official HackerRank challenge](https://www.hackerrank.com/challenges/reverse-a-linked-list/problem) |
| Verification status | Verified |

## 2. Problem statement

Reverse the next links of the supplied singly linked list in place and return its new head. An empty list has a null head.

## 3. Constraints

- 1 ≤ t ≤ 10.
- Published stdin fixtures have 1 ≤ n ≤ 1,000.
- Node values are 1 through 1,000.
- The problem description permits a null head at the function boundary.

The algorithm should reuse all existing nodes. Save the original successor before pointing a node backward.

## 4. Input and output format

### Input format

Read t, then each list’s node count followed by a value on each subsequent line.

### Output format

Return the new head. The starter prints the reversed values on one line per case.

### Function signature

```java
public static SinglyLinkedListNode reverse(SinglyLinkedListNode llist)
```

### Sample input

The first official sample is shown below.

```text
1
5
1
2
3
4
5
```

### Sample output

```text
5 4 3 2 1
```

### Sample explanation

The chain 1→2→3→4→5 becomes 5→4→3→2→1.

## 5. Interview explanation

I walk through the list once with a current pointer and a previous pointer. Before changing current.next, I save its original successor, because that is how I reach the untouched suffix. I redirect current.next to previous and then advance both pointers. At each step previous heads the reversed prefix, while current heads the remaining original suffix. Initially that reversed prefix is empty, so the original head’s new next link becomes null. Once the suffix is exhausted, previous is the head of the entire reversed list. This changes links without creating new nodes, takes linear time, and avoids stack depth issues. With one node, the saved successor is null on the first step and the loop retains that node as both head and tail.

## 6. Algorithmic intuition and pattern recognition

Pointer reversal relies on separating processed and untouched portions. Saving the outgoing reference preserves access to the latter.

## 7. Approach 1 — Brute-force solution

### Intuition

Collect nodes in an array and relink them in reverse order.

### Algorithm

1. Traverse the chain once to gather references.
2. Walk the array backwards and assign next links.
3. Terminate the old head appropriately.

### Pseudocode

```text
nodes=all original references
for each index descending: connect to preceding node
```

### Complexity

- Time O(n).
- Auxiliary space O(n).

### Limitations

Uses linear temporary storage to recover backward access.

## 8. Approach 2 — Improved solution

A recursive reversal does the same pointer rewiring in linear time, but adds one Java call frame per node. The iterative variant keeps constant auxiliary space.

## 9. Approach 3 — Optimal solution

### 9.1 Core insight

Before reversing a link, preserve the only reference to the untouched remainder.

### 9.2 Algorithm

1. Set previous to null and current to the old head.
2. Save current.next.
3. Reverse current.next to previous.
4. Advance previous and current to the processed node and saved successor.
5. Return previous when current is null.

### 9.3 Data structure selection

Use the provided SinglyLinkedListNode and three local references.

### 9.4 Pseudocode

```text
previous=null; current=head
while current exists:
    following=current.next
    current.next=previous
    previous=current
    current=following
return previous
```

### 9.5 Algorithm visualization

The problem-specific trace in section 12 shows the state transitions.

## 10. Optimal Java code solution

Replace the supplied Result class and keep the driver. Put any imports above the class. 

```java
class Result {
    public static SinglyLinkedListNode reverse(SinglyLinkedListNode llist) {
        SinglyLinkedListNode previous = null;
        SinglyLinkedListNode current = llist;
        while (current != null) {
            SinglyLinkedListNode following = current.next;
            current.next = previous;
            previous = current;
            current = following;
        }
        return previous;
    }
}
```

## 11. Code walkthrough

Initializing previous to null also terminates the resulting tail. The method returns null for a null input without a special case.

## 12. Detailed dry run

### Input

```text
1
4
9
2
9
4
```

### Initial state

Use node labels 9a and 9b for distinct identities with the same payload. Previous is null.

### Step-by-step execution

| Current | Saved following | Reversed prefix after update | Remaining suffix |
|---|---|---|---|
| 9a | 2 | 9a | 2→9b→4 |
| 2 | 9b | 2→9a | 9b→4 |
| 9b | 4 | 9b→2→9a | 4 |
| 4 | null | 4→9b→2→9a | empty |

### Final output

```text
4 9 2 9
```

## 13. Proof of correctness

At each loop start, previous points to the already visited prefix in reverse order and current points to the unvisited suffix in original order. Initially the prefix is empty. Saving current.next retains the suffix after its first node. Rewiring that first node to previous extends the reversed prefix by exactly one and moving to the saved successor restores the invariant. When the suffix is empty, the entire original chain is represented by previous in reverse order.

## 14. Time and space complexity analysis

n is the number of nodes.

### Time complexity

Each node participates in one iteration, giving Θ(n).

### Space complexity

The algorithm uses a constant number of references, allocates no new nodes, and changes the input links in place.

### Approach comparison

| Approach | Time | Auxiliary space | Advantages | Limitations |
|---|---|---|---|---|
| Baseline | O(n) | O(n) | Direct correctness reference | Uses linear temporary storage to recover backward access. |
| Recursive reversal | O(n) | O(n) | Expresses the suffix recurrence directly | Uses a call frame for each node |
| Recommended | O(n) | O(1) | Before reversing a link, preserve the only reference to the untouched remainder. | Uses the verified input contract |

## 15. Edge cases and boundary conditions

- An empty head returns null as described.
- A singleton retains its identity.
- Repeated values do not affect node order.
- The old head becomes the new tail.

## 16. Test cases and expected results

Slashes in test inputs and outputs separate lines. Additional expected results were independently derived and then compared through the Java driver.

| Test | Input | Expected output | Purpose | Verification |
|---|---|---|---|---|
| TC01 | `1 / 5 / 1 / 2 / 3 / 4 / 5` | `5 4 3 2 1` | Official sample 1 | TESTED |
| TC02 | `1 / 1 / 7` | `7` | Singleton | TESTED |
| TC03 | `1 / 2 / 1 / 2` | `2 1` | Two nodes | TESTED |
| TC04 | `1 / 4 / 9 / 2 / 9 / 4` | `4 9 2 9` | Duplicate payloads | TESTED |
| TC05 | `1 / 0` | Empty | Empty function input, allowed by prose | TESTED |

## 17. Common mistakes and interview pitfalls

- Save the successor before assigning current.next.
- Return the previous pointer at termination.
- Do not create replacement nodes when asked to reverse links.

## 18. Interview follow-up questions and answers

- How would you reverse positions l through r only? Preserve the predecessor and successor of the segment and reconnect after local reversal.
- What does reversing twice do? Restores the original node order and links.
- Why is a cyclic input outside the rule? A cycle lacks a terminating suffix and needs a separate contract.

## 19. Key takeaways and revision notes

Save next, reverse the link, then advance to the saved node. Time O(n), extra space O(1).

## 20. References and validation status

- Specification **VERIFIED**. The Java driver constructs the supplied node type. Local checks verified exact original node identities in reverse order and a null terminal link, in addition to output values. [Official HackerRank challenge](https://www.hackerrank.com/challenges/reverse-a-linked-list/problem).
- Compilation **COMPILED**. JDK 17 compiled Java 8 and Java 17 builds, which ran locally on Java 8, 17, and 21.
- Samples and additional cases **TESTED**. 1 official sample set, 4 additional cases, the dry run, and 1 separate stress case passed.
- Differential testing **DIFFERENTIAL_TESTED**. 100 generated comparisons passed with seed 1729. Reference method — Reverse the input values and check the original reversed node identities in the Java driver.
- HackerRank submission **UNVERIFIED**. No submission was made.
