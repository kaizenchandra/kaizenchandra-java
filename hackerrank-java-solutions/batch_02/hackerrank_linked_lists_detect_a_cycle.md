# Problem 43: Linked Lists: Detect a Cycle

## 1. Problem overview

| Attribute | Details |
|---|---|
| Problem number | 43 |
| Platform | HackerRank |
| Problem title | Linked Lists: Detect a Cycle |
| Difficulty | Easy |
| Category | Linked lists |
| Primary pattern | Floyd slow and fast pointers |
| Secondary patterns | Cycle arithmetic |
| Data structures | Two node references |
| Programming language | Java |
| Java compatibility | Java 17 target. Execution checked on Java 8, 17 and 21. |
| Optimal time complexity | O(n) |
| Auxiliary space complexity | O(1) |
| Problem URL | [Official HackerRank challenge](https://www.hackerrank.com/challenges/ctci-linked-list-cycle/problem) |
| Verification status | Verified |

## 2. Problem statement

Return whether following next pointers from the supplied head ever revisits the same node. A null head means the list is empty.

## 3. Constraints

- The list contains 0 to 100 distinct node objects before termination or repetition.
- The displayed contract supplies int data and a next reference.

Values do not identify nodes. Floyd’s algorithm detects repeated node identities without modifying links or storing every visited node.

## 4. Input and output format

### Input format

The platform passes head directly. The local example format is a test count followed by n, the zero-based index receiving the tail link (−1 for none), and n node values.

### Output format

Return boolean. The sample harness prints 0 for false and 1 for true.

### Function signature


```java
boolean hasCycle(Node head)
```

The official sample is two diagrams. The text below encodes them for the temporary local driver. The text input represents the pictured structure.

### Sample input


```text
2
1 -1 1
3 1 1 2 3
```

### Sample output


```text
0
1
```

### Sample explanation

The first pictured list ends immediately. In the second, node 3 links back to node 2, so the walk repeats.

## 5. Interview explanation

I could record every visited node in a set, which is linear time but also linear space. Since a singly linked list has only one outgoing link per node, I can instead use two pointers moving at different speeds. The slow pointer advances one link and the fast pointer two. With no cycle, the fast pointer reaches null or a final node. With a cycle, both pointers eventually remain inside it. Their relative offset then changes by one position each iteration modulo the cycle length, so they must meet. I compare identities after moving so the common starting head does not falsely report a cycle. The algorithm uses O(n) time and constant space. The empty-list case falls out of the fast-pointer guard. A single node that points to itself meets the equality check on the first iteration.

## 6. Algorithmic intuition and pattern recognition

Repeated traversal in a deterministic successor chain becomes motion around a cycle. Different pointer speeds make relative position reveal it.

## 7. Approach 1 — Brute-force solution

### Intuition

Remember visited node references.

### Algorithm

1. Traverse from the head.
2. Return true if a previously visited object is encountered.
3. Return false at null.

### Pseudocode


```text
seen = identity set
while node exists:
    if node in seen: return true
    add node; node = node.next
return false
```

### Complexity

- Time O(n) expected.
- Auxiliary space O(n).

### Limitations

Requires a set of node identities.

## 8. Approach 2 — Improved solution

The visited-set baseline already has linear expected time. The meaningful improvement comes from eliminating retained node references with two speeds.

## 9. Approach 3 — Optimal solution

### 9.1 Core insight

Once both pointers enter the loop, their relative offset advances one modulo the cycle length each iteration.

### 9.2 Algorithm

1. Put both pointers at head.
2. While the fast pointer and its next node exist, move slow by one and fast by two.
3. Return true if they now denote the same object.
4. If fast cannot advance twice, return false.

### 9.3 Data structure selection

Only the supplied node links and two mutable references are needed.

### 9.4 Pseudocode


```text
slow = head; fast = head
while fast and fast.next exist:
    slow = slow.next
    fast = fast.next.next
    if slow is fast: return true
return false
```

### 9.5 Algorithm visualization

The state transitions are shown in the dry-run table in section 12.

## 10. Optimal Java code solution

Paste the method and its helpers into the supplied stub. Put any imports above its class. 


```java
boolean hasCycle(Node head) {
    Node slow = head;
    Node fast = head;
    while (fast != null && fast.next != null) {
        slow = slow.next;
        fast = fast.next.next;
        if (slow == fast) {
            return true;
        }
    }
    return false;
}
```

## 11. Code walkthrough

The guard protects the two-link advance. Comparing after movement distinguishes a real repeat from initialization.

## 12. Detailed dry run

### Input


```text
1
5 2 7 7 3 5 8
```

### Initial state

Node indices 0→1→2→3→4→2. Both pointers start at node 0.

### Step-by-step execution

| Iteration | Slow index | Fast index | Outcome |
|---|---|---|---|
| 0 | 0 | 0 | initialization only |
| 1 | 1 | 2 | continue |
| 2 | 2 | 4 | continue |
| 3 | 3 | 3 | match, return true |

### Final output


```text
1
```

## 13. Proof of correctness

Without a cycle, the fast pointer eventually reaches the last node or null. Before then, after any positive number of iterations the two pointers are at distinct positions because one has advanced twice the number of links. With a cycle, both eventually enter it and remain there. Their offset modulo its length changes by one per iteration, reaching zero within at most one cycle length. The equality test therefore detects any cycle and cannot report one on an acyclic list.

## 14. Time and space complexity analysis

Let n be the number of distinct reachable nodes. Let μ be the prefix length and λ the cycle length when a cycle exists.

### Time complexity

The acyclic case needs O(n) advances. In the cyclic case both pointers enter the cycle in O(μ) steps and meet within O(λ), for O(n) overall.

### Space complexity

Only two node references and constant loop state are allocated.

### Approach comparison

| Approach | Time complexity | Auxiliary space | Advantages | Limitations |
|---|---|---|---|---|
| Baseline | O(n) expected | O(n) | Can also identify the first repeated node | Requires a set of node identities. |
| Recommended | O(n) | O(1) | Constant-space identity detection | Does not directly identify the cycle entry |

## 15. Edge cases and boundary conditions

- Null head returns false.
- A self-loop is detected on the first advance.
- Repeated data in an acyclic list does not create a cycle.
- The cycle can begin at the head or after a prefix.

## 16. Test cases and expected results

A slash in the input or output column separates lines. Every listed case was executed locally through a temporary Java harness for the official method and node fields. Additional examples were independently derived before execution.

| Test case | Input | Expected output | Purpose | Verification |
|---|---|---|---|---|
| TC01 | `2 / 1 -1 1 / 3 1 1 2 3` | `0 / 1` | Official sample 1 | TESTED |
| TC02 | `1 / 0 -1` | `0` | Empty list | TESTED |
| TC03 | `1 / 1 0 5` | `1` | Self-loop | TESTED |
| TC04 | `1 / 3 -1 4 4 4` | `0` | Repeated data without a cycle | TESTED |
| TC05 | `1 / 4 0 1 2 3 4` | `1` | Cycle starting at head | TESTED |

## 17. Common mistakes and interview pitfalls

- Guard fast.next before advancing two links.
- Do not compare keys instead of object identity.
- Do not compare the initial pointers before advancing.

## 18. Interview follow-up questions and answers

- How do you find the entry after meeting? Put one pointer back at head and advance both by one until they meet.
- How do you measure cycle length? Walk one pointer around from a meeting node and count until it returns.
- Could you use Brent’s algorithm? Yes. It also uses O(1) space and compares with a periodically reset reference.

## 19. Key takeaways and revision notes

One pointer moves twice as fast, so it either reaches the end or catches the slower pointer. Time O(n), auxiliary space O(1).

## 20. References and validation status

- Specification **VERIFIED**. The classic Java tab exposes boolean hasCycle(Node head) and documents Node.data and Node.next. Its Java driver is hidden, so the examples use a temporary contract-matching driver. [HackerRank challenge](https://www.hackerrank.com/challenges/ctci-linked-list-cycle/problem).
- Java **COMPILED**. JDK 17 built the Java solution and its execution driver with both `--release 8` and `--release 17`. The Java 8 build ran on JDK 8. The Java 17 build ran on JDK 17 and JDK 21.
- Official samples **TESTED**. 1 official sample input/output sets passed.
- Additional cases **TESTED**. 4 table cases and the dry run passed. 1 stress cases passed.
- Differential testing **DIFFERENTIAL_TESTED**. 100 generated stdin cases matched an independent reference using seed 1729. Reference method — Walk until a node identity repeats or a null is reached.
- HackerRank submission **UNVERIFIED**. No submission was made.
