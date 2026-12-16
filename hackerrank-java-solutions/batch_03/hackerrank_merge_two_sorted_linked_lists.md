# Problem 75: Merge two sorted linked lists

## 1. Problem overview

| Attribute | Details |
|---|---|
| Problem number | 75 |
| Platform | HackerRank |
| Problem title | Merge two sorted linked lists |
| Difficulty | Easy |
| Category | Linked lists |
| Primary pattern | Two-pointer stable merge |
| Secondary patterns | Sorted-frontier invariant |
| Data structures | Existing links and one sentinel node |
| Programming language | Java |
| Java compatibility | Java 17 target. Executed locally on Java 8, 17, and 21. |
| Optimal time complexity | O(n + m) |
| Auxiliary space complexity | O(1) |
| Problem URL | [Official HackerRank challenge](https://www.hackerrank.com/challenges/merge-two-sorted-linked-lists/problem) |
| Verification status | Verified |

## 2. Problem statement

Merge two nondecreasing singly linked lists into one nondecreasing list, retaining duplicate occurrences. Return its head.

## 3. Constraints

- 1 ≤ t ≤ 10.
- Each advertised list length is 1 through 1,000.
- Node data values are in 1..1,000.

The least remaining node is always one of the two heads. Reusing existing nodes avoids allocations proportional to input size.

## 4. Input and output format

### Input format

Read t. Each test case has n, n one-per-line values, then m and m one-per-line values.

### Output format

Return the head. The starter prints all merged values on one line per case.

### Function signature

```java
static SinglyLinkedListNode mergeLists(SinglyLinkedListNode head1, SinglyLinkedListNode head2)
```

### Sample input

The first official sample is shown below.

```text
1
3
1
2
3
2
3
4
```

### Sample output

```text
1 2 3 3 4
```

### Sample explanation

Merging [1,2,3] with [3,4] gives [1,2,3,3,4]. Both copies of 3 are retained.

## 5. Interview explanation

I keep one pointer into each list, because both lists are already sorted. The smallest unmerged value must be at one of those two fronts. I append that node to the output, advance its original pointer, and move the output tail. A dummy node avoids special handling for the first append. When one list runs out I can attach the entire other suffix, since it is sorted and everything already emitted is no larger. I choose the first list on ties, which preserves a deterministic stable order without discarding duplicates. This reuses the old nodes and uses constant extra references. This also works if one list is empty, since the first append can simply be the entire other list.

## 6. Algorithmic intuition and pattern recognition

When two streams are sorted, the next global value is the minimum of their fronts. The same invariant drives the merge step of merge sort.

## 7. Approach 1 — Brute-force solution

### Intuition

Collect all values, sort them, and allocate a new chain.

### Algorithm

1. Traverse both lists.
2. Sort the combined sequence.
3. Allocate one output node per value.

### Pseudocode

```text
values = concatenate both value sequences
sort values and construct new nodes
```

### Complexity

- Time O((n+m) log(n+m)).
- Auxiliary space O(n+m).

### Limitations

Ignores the presorted inputs and duplicates all nodes.

## 8. Approach 2 — Improved solution

A recursive merge implements the same decision rule and takes O(n+m) time, but can use O(n+m) Java call frames. Iteration keeps stack usage constant.

## 9. Approach 3 — Optimal solution

### 9.1 Core insight

The output tail advances by taking the smaller unmerged head.

### 9.2 Algorithm

1. Create a dummy tail.
2. While both heads remain, append the smaller, preferring head1 on ties.
3. Advance the source pointer and the output tail.
4. Attach the other suffix and return dummy.next.

### 9.3 Data structure selection

The provided SinglyLinkedListNode objects are rewired. A single temporary sentinel simplifies head construction.

### 9.4 Pseudocode

```text
while both nonnull:
    append smaller head and advance its source
attach either remaining suffix
return first real node
```

### 9.5 Algorithm visualization

The problem-specific trace in section 12 shows the state transitions.

## 10. Optimal Java code solution

Paste the method and helpers into the supplied Solution class. Put imports above the class. The two supplied chains are assumed independent and are merged by rewiring their next links.

```java
static SinglyLinkedListNode mergeLists(SinglyLinkedListNode head1, SinglyLinkedListNode head2) {
    SinglyLinkedListNode dummy = new SinglyLinkedListNode(0);
    SinglyLinkedListNode tail = dummy;
    while (head1 != null && head2 != null) {
        if (head1.data <= head2.data) {
            tail.next = head1;
            head1 = head1.next;
        } else {
            tail.next = head2;
            head2 = head2.next;
        }
        tail = tail.next;
    }
    tail.next = head1 != null ? head1 : head2;
    return dummy.next;
}
```

## 11. Code walkthrough

The selected head’s next pointer is used to advance its source before the tail link can be rewritten in a later step. The sentinel is excluded from the output.

## 12. Detailed dry run

### Input

```text
1
3
1
4
6
3
1
2
7
```

### Initial state

Tail points at a temporary dummy. Both source pointers start at their first real nodes.

### Step-by-step execution

| Current heads | Chosen value | Prefix |
|---|---|---|
| 1 and 1 | first 1 | [1] |
| 4 and 1 | second 1 | [1,1] |
| 4 and 2 | second 2 | [1,1,2] |
| 4 and 7 | 4 | [1,1,2,4] |
| 6 and 7 | 6 | [1,1,2,4,6] |
| null and 7 | whole second suffix | [1,1,2,4,6,7] |

### Final output

```text
1 1 2 4 6 7
```

## 13. Proof of correctness

Each remaining source suffix is sorted, so its front is its minimum. The smaller front is therefore the smallest node remaining anywhere. Appending it produces the next correct node without disturbing the order of unmerged values in either list. Once one source is empty, the other suffix is already sorted and belongs after the emitted prefix. This proves correct order and retention of every node.

## 14. Time and space complexity analysis

n and m are the two original lengths.

### Time complexity

Every iteration consumes a node and there are at most n+m iterations. Attaching the final suffix is one assignment.

### Space complexity

The method keeps a few references and one sentinel, with no copies of the real nodes.

### Approach comparison

| Approach | Time | Auxiliary space | Advantages | Limitations |
|---|---|---|---|---|
| Baseline | O((n+m) log(n+m)) | O(n+m) | Direct correctness reference | Ignores the presorted inputs and duplicates all nodes. |
| Recursive merge | O(n+m) | O(n+m) | Direct recursive structure | Potentially deep Java stack |
| Recommended | O(n + m) | O(1) | The output tail advances by taking the smaller unmerged head. | Uses the verified input contract |

## 15. Edge cases and boundary conditions

- Two equal singletons both appear.
- One whole list may precede the other.
- The same method supports a null input head if called directly.

## 16. Test cases and expected results

Slashes in test inputs and outputs separate lines. Additional expected results were independently derived and then compared through the Java driver.

| Test | Input | Expected output | Purpose | Verification |
|---|---|---|---|---|
| TC01 | `1 / 3 / 1 / 2 / 3 / 2 / 3 / 4` | `1 2 3 3 4` | Official sample 1 | TESTED |
| TC02 | `1 / 1 / 2 / 1 / 2` | `2 2` | Both singletons | TESTED |
| TC03 | `1 / 2 / 1 / 2 / 2 / 3 / 4` | `1 2 3 4` | First list entirely lower | TESTED |
| TC04 | `1 / 3 / 1 / 4 / 6 / 3 / 1 / 2 / 7` | `1 1 2 4 6 7` | Interleaved | TESTED |
| TC05 | `1 / 1 / 7 / 4 / 1 / 2 / 3 / 6` | `1 2 3 6 7` | Uneven length | TESTED |

## 17. Common mistakes and interview pitfalls

- Do not drop ties.
- Advance the chosen source before another iteration.
- Return dummy.next, not dummy.

## 18. Interview follow-up questions and answers

- What if original links must be preserved? Allocate new result nodes or merge through immutable iterators.
- How would you merge k lists? Use a heap of list fronts or pairwise divide-and-conquer merging.
- Why not use the recursive version at scale? The worst-case call stack grows with merged length.

## 19. Key takeaways and revision notes

Take the smaller front and attach the remaining sorted suffix. Time O(n + m), extra space O(1).

## 20. References and validation status

- Specification **VERIFIED**. The canonical challenge page supplies the problem statement, difficulty, constraints, examples, and Java starter. [Official HackerRank challenge](https://www.hackerrank.com/challenges/merge-two-sorted-linked-lists/problem).
- Compilation **COMPILED**. JDK 17 compiled Java 8 and Java 17 builds, which ran locally on Java 8, 17, and 21.
- Samples and additional cases **TESTED**. 1 official sample sets, 4 additional cases, the dry run, and 0 separate stress cases passed.
- Differential testing **DIFFERENTIAL_TESTED**. 100 generated comparisons passed with seed 1729. Reference method — Sort the concatenated sequences and compare values.
- HackerRank submission **UNVERIFIED**. No submission was made.
