# Problem 115: Tree: Postorder Traversal

## 1. Problem overview

| Attribute | Details |
|---|---|
| Problem number | 115 |
| Platform | HackerRank |
| Problem title | Tree: Postorder Traversal |
| Difficulty | Easy |
| Category | Trees |
| Primary pattern | Iterative postorder traversal |
| Secondary patterns | Depth-first search, return-state tracking |
| Data structures | ArrayDeque of nodes, previous-node reference |
| Programming language | Java |
| Java compatibility | Java 17 target, tested on Java 8, 17 and 21 |
| Optimal time complexity | O(n) |
| Auxiliary space complexity | O(h) |
| Problem URL | [Official challenge](https://www.hackerrank.com/challenges/tree-postorder-traversal/problem) |
| Verification status | Verified |

## 2. Problem statement

Given the root of a binary tree, print its node values in postorder. At every node, visit the left subtree, then the right subtree, then the node itself.

## 3. Constraints

The official tree has 1–500 nodes. Only stored child links determine traversal order. The iterative solution bounds its own stack by the tree height.

## 4. Input and output format

### Input format

The method receives a Node root. For local stdin, the provided Java driver reads the node count, then that many values in BST insertion order. Its insertion logic sends values less than or equal to the current value to the left.

### Output format

Print one space-separated line. The method returns void.

### Function signature

```java
public static void postOrder(Node root)
```

### Sample input

Official pictured tree via starter.

```text
6
1 2 5 3 6 4
```

### Sample output

```text
4 3 6 5 2 1
```

### Sample explanation

The pictured tree has root 1, then a right chain through 2 to 5. At 5 the left branch yields 4,3 and the right branch yields 6. Therefore 5,2,1 follow them.

## 5. Interview explanation

Postorder needs both children finished before their parent, so a node on the stack is a suspended recursive call. I push while I can descend left. When I stop, I inspect the top node. If it has a right child and that child is not the last subtree root I completed, I descend right. Otherwise the node can be emitted and popped. I compare node references, because two nodes can have the same value even though they represent different paths. That emulates the recursive order using only an explicit ancestor stack. The running time is linear, and the traversal state occupies space proportional to height. For a leaf, there is no pending right child, so it is immediately printable. For a skewed tree the deque grows as far as the deepest unfinished ancestor.

## 6. Algorithmic intuition and pattern recognition

The hard part of iterative postorder is knowing which child the traversal has just returned from. Finishing a subtree always emits its own root last, so that root’s identity is sufficient.

## 7. Approach 1 — Brute-force solution

### Intuition

Use recursive depth-first traversal.

### Algorithm

1. Return immediately for a null node.
2. Recurse into the left subtree, then into the right subtree.
3. Emit the current value after both calls.

### Pseudocode

```text
postorder(node):
    if node is null: return
    postorder(node.left)
    postorder(node.right)
    emit node.data
```

### Complexity

Time O(n). Auxiliary space O(h).

### Limitations

Already optimal in time. Recursive call depth depends on the tree shape and Java stack capacity.

## 8. Approach 2 — Improved solution

Iterate through root-right-left order and reverse the resulting node sequence.

Time O(n). Auxiliary space O(n). This makes expansion simple but retains the full traversal order separately before output.

## 9. Approach 3 — Optimal solution

### 9.1 Core insight

Compare the pending node's right child to the exact node most recently finalized to distinguish an unvisited right branch from a completed one.

### 9.2 Algorithm

1. Push current nodes while following left links.
2. Peek the nearest pending ancestor when no current node remains.
3. If its right subtree is pending, start that subtree. Otherwise pop and emit the ancestor.
4. Continue while a current node or pending ancestor remains.

### 9.3 Data structure selection

The deque holds unfinished ancestor nodes. lastFinished represents the root of the most recently completed subtree. The builder holds the formatted output.

### 9.4 Pseudocode

```text
while current != null or stack not empty:
    if current exists: push current; current = current.left
    else:
        node = peek()
        if node.right exists and node.right is not lastFinished: current = node.right
        else: lastFinished = pop(); emit its value
```

### 9.5 Algorithm visualization

Section 12 traces the right-child return and finalization of each pending ancestor.

## 10. Optimal Java code solution

Paste the method into the supplied `Solution` class. The starter supplies `Node`, its `int data`, `left` and `right` fields, and the `java.util.*` import.

```java
public static void postOrder(Node root) {
    Deque<Node> stack = new ArrayDeque<>();
    Node current = root;
    Node lastFinished = null;
    StringBuilder order = new StringBuilder();
    while (current != null || !stack.isEmpty()) {
        if (current != null) {
            stack.push(current);
            current = current.left;
        } else {
            Node parent = stack.peek();
            if (parent.right != null && parent.right != lastFinished) {
                current = parent.right;
            } else {
                lastFinished = stack.pop();
                if (order.length() > 0) {
                    order.append(' ');
                }
                order.append(lastFinished.data);
            }
        }
    }
    if (root != null) {
        System.out.println(order);
    }
}
```

## 11. Code walkthrough

- Going left pushes pending parents and never emits them.
- The right-branch test uses reference identity, matching exactly the child reached from that parent.
- The builder inserts spaces only between values.

## 12. Detailed dry run

### Input

```text
5
4 2 5 1 3
```

### Initial state

The BST is rooted at 4, with children 2 and 5. Node 2 has children 1 and 3. Current starts at 4.

### Step-by-step execution

| Step | Current element/state | Operation | Updated state | Result |
|---:|---|---|---|---|
| 1 | 4→2→1 | Push left chain, finalize leaf 1 | Pending [4,2], lastFinished=1 | 1 |
| 2 | Peek 2 | Visit right child 3 | Finalize 3, lastFinished=3 | 1 3 |
| 3 | Peek 2 again | Right root is finished, pop 2 | Pending [4], lastFinished=2 | 1 3 2 |
| 4 | Peek 4 | Visit right child 5 | Finalize 5, lastFinished=5 | 1 3 2 5 |
| 5 | Peek 4 again | Right root is finished, pop 4 | Empty stack | 1 3 2 5 4 |

### Final output

```text
1 3 2 5 4
```

## 13. Proof of correctness

A node is initially pushed and its left subtree explored first. When it returns to the top, that subtree has completed. If there is an unvisited right child it is explored before the node can be removed. By induction on subtree completion, finishing a right subtree sets lastFinished to its root, so the next peek correctly recognizes it and emits the parent. Leaves finish immediately, and every reachable node eventually finishes exactly once. Thus the output has left-right-root order throughout.

## 14. Time and space complexity analysis

### Time complexity

For n nodes, each is pushed and popped once and can cause one right descent. Formatting int values is constant per node, yielding O(n).

### Space complexity

The traversal deque contains at most h ancestors, where h is the tree height. The StringBuilder is O(n) output buffering, separate from O(h) traversal state. Starter BST construction has its own recursion stack.

### Approach comparison

| Approach | Time | Auxiliary space | Trade-off |
|---|---|---|---|
| Baseline | O(n) | O(h) | Shortest implementation, uses the call stack |
| Reverse traversal | O(n) | O(n) | Simple stack logic, full intermediate sequence |
| Recommended | O(n) | O(h) | One explicit ancestor stack |

## 15. Edge cases and boundary conditions

- One node is emitted immediately.
- A chain has height n and exercises the iterative ancestry stack.
- Repeated values still represent distinct nodes and must be compared by identity.

## 16. Test cases and expected results

The fixtures below ran locally on all three Java runtimes. Input and output cells preserve line order.

| Test case | Input | Expected output | Purpose | Verification |
|---|---|---|---|---|
| TC01 | 6<br>1 2 5 3 6 4 | 4 3 6 5 2 1 | Official pictured tree via starter | TESTED |
| TC02 | 1<br>8 | 8 | Single node | TESTED |
| TC03 | 4<br>1 2 3 4 | 4 3 2 1 | All right children | TESTED |
| TC04 | 4<br>2 2 1 3 | 1 2 3 2 | Duplicates in the Java starter | TESTED |
| TC05 | 5<br>4 2 5 1 3 | 1 3 2 5 4 | Detailed dry run | TESTED |

## 17. Common mistakes and interview pitfalls

- Printing when a node is first pushed produces preorder-like output.
- Following the right child again after finishing it can loop forever.
- Relying on BST ordering is unnecessary for traversal and fails on general binary trees.

## 18. Interview follow-up questions and answers

- **What changes for preorder?** Emit immediately when visiting the node and schedule the left branch before the right.
- **Can traversal working space be O(1)?** A Morris postorder variant can thread links temporarily if tree mutation is allowed and restored.
- **Can output buffering be reduced?** Stream formatted values with a first-item flag and a buffered writer.

## 19. Key takeaways and revision notes

In iterative postorder, a parent becomes printable only after both child subtrees have returned.

- Time O(n).
- Auxiliary space O(h).

## 20. References and validation status

- Official specification and Java starter. [HackerRank — Tree: Postorder Traversal](https://www.hackerrank.com/challenges/tree-postorder-traversal/problem)
- **VERIFIED**. The public statement and Java submission contract agree for the implemented behavior.
- **COMPILED**. JDK 17 compiled the code in Java 8 and Java 17 release modes.
- **TESTED**. 1 official sample fixture(s), 3 additional fixture(s), the dry run and 0 stress or numeric-width fixture(s) passed on each of Java 8, 17 and 21.
- **DIFFERENTIAL_TESTED**. 100 generated comparisons passed on each JVM with seed 1729. The reference used recursive left-right-root traversal of the same BST fixture.
- HackerRank acceptance **UNVERIFIED**. No platform submission was made.
