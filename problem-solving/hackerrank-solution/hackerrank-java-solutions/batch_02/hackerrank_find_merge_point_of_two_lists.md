# Problem 42: Find Merge Point of Two Lists

## 1. Problem overview

| Attribute | Details |
|---|---|
| Problem number | 42 |
| Platform | HackerRank |
| Problem title | Find Merge Point of Two Lists |
| Difficulty | Easy |
| Category | Linked lists |
| Primary pattern | Two-pointer head switching |
| Secondary patterns | Equal path lengths |
| Data structures | Two node references |
| Programming language | Java |
| Java compatibility | Java 17 target. Execution checked on Java 8, 17 and 21. |
| Optimal time complexity | O(n + m) |
| Auxiliary space complexity | O(1) |
| Problem URL | [Official HackerRank challenge](https://www.hackerrank.com/challenges/find-the-merge-point-of-two-joined-linked-lists/problem) |
| Verification status | Verified |

## 2. Problem statement

Two singly linked lists eventually share the same node and all later nodes. Return the data stored at the first shared node. Nodes with equal values need not be shared objects.

## 3. Constraints

- Both heads are non-null and distinct.
- The two lists are guaranteed to merge.
- No numeric size limit is supplied.

Node identity determines intersection. The merge is a shared suffix, so a pointer reset can offset different prefix lengths without a hash set.

## 4. Input and output format

### Input format

The function receives two heads. The Java test driver reads t, then the zero-based merge index in list 1, the first list length and values, and the second prefix length and values. It links the second tail to the indexed node of list 1.

### Output format

Return the merge node’s int data.

### Function signature


```java
static int findMergeNode(SinglyLinkedListNode head1, SinglyLinkedListNode head2)
```

The first official example is shown below. The text input represents the pictured structure.

### Sample input


```text
2
1
3
1
2
3
1
1
2
3
1
2
3
1
1
```

### Sample output


```text
2
3
```

### Sample explanation

In the two sample drawings the first common node contains 2 and 3 respectively. The formatted stdin recreates the links shown in the diagrams.

## 5. Interview explanation

I compare references because the lists can have equal values before they share an actual node. A set of nodes would work, but the common suffix means I only need to remove the difference in prefix lengths. I start one pointer at each head. Whenever a pointer falls off its list, it switches to the other head. At that point each pointer is traversing the same combined amount of list, just in a different order. The second traversal aligns their distances to the merge node even when the original prefixes differ. They meet at the first shared reference, and I return its data. That takes O(n+m) time and constant auxiliary space. Each pointer advances along existing links only. I do not change the lists or allocate new nodes, and repeated values never affect the stopping condition.

## 6. Algorithmic intuition and pattern recognition

Swapping the traversal order cancels the exclusive-prefix difference without requiring an explicit length count.

## 7. Approach 1 — Brute-force solution

### Intuition

Compare every node identity from the first list with every node identity from the second.

### Algorithm

1. Visit each node in first-list order.
2. Scan the second list for the exact same object.
3. Return the first match.

### Pseudocode


```text
for node in first:
    for other in second:
        if node is other: return node.data
```

### Complexity

- Time O(nm).
- Auxiliary space O(1).

### Limitations

Repeated full traversals.

## 8. Approach 2 — Improved solution

Measure both list lengths, advance the longer one by their difference, then move both pointers together. Time and auxiliary space match head switching, with an explicit length pass instead.

## 9. Approach 3 — Optimal solution

### 9.1 Core insight

Traversing the two lists in opposite orders aligns the positions after the longer prefix has been canceled.

### 9.2 Algorithm

1. Initialize pointers to the respective heads.
2. Advance both by one link at a time and switch a null pointer to the opposite head.
3. Stop at equal references and return the shared node’s data.

### 9.3 Data structure selection

The two pointers use the same SinglyLinkedListNode objects that the starter provides. No list mutations or extra nodes are required.

### 9.4 Pseudocode


```text
first = head1; second = head2
while first and second are different objects:
    first = head2 if first is null else first.next
    second = head1 if second is null else second.next
return first.data
```

### 9.5 Algorithm visualization

The state transitions are shown in the dry-run table in section 12.

## 10. Optimal Java code solution

`findMergeNode` and its helpers belong inside the supplied `Solution` class. Put any imports above the class. Use the starter’s SinglyLinkedListNode with data and next fields.


```java
static int findMergeNode(SinglyLinkedListNode head1, SinglyLinkedListNode head2) {
    SinglyLinkedListNode first = head1;
    SinglyLinkedListNode second = head2;
    while (first != second) {
        first = first == null ? head2 : first.next;
        second = second == null ? head1 : second.next;
    }
    return first.data;
}
```

## 11. Code walkthrough

Each pointer explicitly takes the null step before switching. Under the verified guarantee they meet at a real node, so the return can read its data.

## 12. Detailed dry run

### Input


```text
1
2
4
4
9
7
8
1
9
```

### Initial state

List 1 is 4→9a→7→8. List 2 is 9b→7→8. The two 9 nodes have equal data but different identities.

### Step-by-step execution

| Moves | First pointer | Second pointer | Action |
|---|---|---|---|
| 0 | 4 | 9b | advance both |
| 1 | 9a | 7 | advance both |
| 2 | 7 | 8 | advance both |
| 3 | 8 | null | next step switches the second pointer |
| 4 | null | 4 | next step switches the first pointer |
| 5 | 9b | 9a | equal data is not identity |
| 6 | 7 | 7 | return shared node data |

### Final output


```text
7
```

## 13. Proof of correctness

Let a and b be the two exclusive prefix lengths and c the shared suffix length. If a=b, both reach the first shared node on the first pass after a moves. Otherwise each first pass has a different length. The first pointer reaches the merge on its second route after a + c + 1 + b moves, including its null reset; the second takes b + c + 1 + a. Before their aligned arrivals, pointers in different exclusive prefixes cannot share a node. If both traverse the same exclusive prefix at different times, their entry times differ by a nonzero full-list traversal, so their positions are offset. In the common suffix, unequal arrival times also keep their positions offset. Therefore their first equal reference is the merge node.

## 14. Time and space complexity analysis

Let n and m be the lengths of the supplied lists including the shared suffix.

### Time complexity

Each pointer traverses at most both lists plus a reset. The total is O(n + m).

### Space complexity

Two references use constant auxiliary space and leave all links intact.

### Approach comparison

| Approach | Time complexity | Auxiliary space | Advantages | Limitations |
|---|---|---|---|---|
| Baseline | O(nm) | O(1) | Direct identity check | Repeated full traversals. |
| Length alignment | O(n + m) | O(1) | Explicitly aligns remaining lengths | Needs two length measurements |
| Recommended | O(n + m) | O(1) | No length prepass or node set | Requires a real merge for the specified return contract |

## 15. Edge cases and boundary conditions

- Equal-valued nodes before the intersection are distinct.
- One list may join at the head of the other.
- The shared suffix may contain only the last node.
- The guarantee avoids returning a null intersection.

## 16. Test cases and expected results

A slash in the input or output column separates lines. Every listed case was executed locally through the official HackerRank Java 8 starter driver. Additional examples were independently derived before execution.

| Test case | Input | Expected output | Purpose | Verification |
|---|---|---|---|---|
| TC01 | `2 / 1 / 3 / 1 / 2 / 3 / 1 / 1 / 2 / 3 / 1 / 2 / 3 / 1 / 1` | `2 / 3` | Official sample 1 | TESTED |
| TC02 | `1 / 0 / 2 / 5 / 6 / 1 / 8` | `5` | Merge at the first list head | TESTED |
| TC03 | `1 / 2 / 4 / 4 / 9 / 7 / 8 / 1 / 9` | `7` | Equal data before a real merge | TESTED |
| TC04 | `1 / 2 / 3 / 1 / 2 / 3 / 2 / 5 / 6` | `3` | Only the final node is shared | TESTED |
| TC05 | `1 / 1 / 2 / 1 / 10 / 4 / 9 / 8 / 7 / 6` | `10` | Longer second prefix | TESTED |

## 17. Common mistakes and interview pitfalls

- Compare references using ==, not their data values.
- When resetting, switch to the other list.
- Keep advancing both pointers even if one initially visits the common suffix earlier.

## 18. Interview follow-up questions and answers

- How would disjoint lists be handled? Both pointers end at null together; return an optional or sentinel under an extended contract.
- How does explicit length alignment work? Advance the longer list by the difference and then walk both together.
- What if cycles were allowed? First determine if and where each list enters a cycle; the shared-suffix argument alone would fail.

## 19. Key takeaways and revision notes

Switch heads once to cancel the difference in exclusive-prefix lengths. Time O(n + m), auxiliary space O(1).

## 20. References and validation status

- Specification **VERIFIED**. The public examples are diagrams. The sample stdin reconstructs both diagrams through the official driver's merge-index convention. [HackerRank challenge](https://www.hackerrank.com/challenges/find-the-merge-point-of-two-joined-linked-lists/problem).
- Java **COMPILED**. JDK 17 built the Java solution and its execution driver with both `--release 8` and `--release 17`. The Java 8 build ran on JDK 8. The Java 17 build ran on JDK 17 and JDK 21.
- Official samples **TESTED**. 1 official sample input/output sets passed.
- Additional cases **TESTED**. 4 table cases and the dry run passed.
- Differential testing **DIFFERENTIAL_TESTED**. 100 generated stdin cases matched an independent reference using seed 1729. Reference method — Construct shared-node identities and detect the first intersection with membership.
- HackerRank submission **UNVERIFIED**. No submission was made.
