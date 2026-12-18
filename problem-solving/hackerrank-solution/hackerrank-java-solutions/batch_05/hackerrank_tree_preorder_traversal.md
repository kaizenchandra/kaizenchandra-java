# Problem 116: Tree: Preorder Traversal

## 1. Problem overview

| Attribute | Details |
|---|---|
| Problem number | 116 |
| Platform | HackerRank |
| Problem title | Tree: Preorder Traversal |
| Difficulty | Easy |
| Category | Trees |
| Primary pattern | Iterative preorder traversal |
| Secondary patterns | Depth-first search, LIFO ordering |
| Data structures | ArrayDeque of pending nodes |
| Programming language | Java |
| Java compatibility | Java 17 target, tested on Java 8, 17 and 21 |
| Optimal time complexity | O(n) |
| Auxiliary space complexity | O(h) |
| Problem URL | [Official challenge](https://www.hackerrank.com/challenges/tree-preorder-traversal/problem) |
| Verification status | Verified |

## 2. Problem statement

Given the root of a binary tree, print its node values in preorder, visiting each node first, then its left subtree, then its right subtree.

## 3. Constraints

There are 1–500 nodes. Traversal follows the provided child links. The explicit stack can grow with tree height and uses no traversal recursion.

## 4. Input and output format

### Input format

The function receives a Node root. The official Java stdin driver reads the node count and then inserts the listed values into a BST, sending equal values left. The published input is a tree picture.

### Output format

Print one line of space-separated node values. The method returns void.

### Function signature

```java
public static void preOrder(Node root)
```

### Sample input

Official pictured tree via starter.

```text
6
1 2 5 3 6 4
```

### Sample output

```text
1 2 5 3 4 6
```

### Sample explanation

Print 1, 2 and 5 along the right chain first. Node 5's left subtree visits 3 and then 4 before its right child 6.

## 5. Interview explanation

Preorder says to process a node before either child, so I need only one stack of pending subtree roots. I pop a node and emit it immediately. To preserve left before right with a LIFO stack, I push the right child first and the left child second. That makes the next pop start the left subtree, whose descendants are pushed above the pending right subtree. Unlike recursive traversal, my method does not depend on the JVM call stack if the tree is skewed. Every node is pushed once and popped once, and at any moment the stack represents pending work along at most one root-to-leaf descent. A one-sided chain can leave just one node waiting at a time. At a branch, the held right child stays pending until the entire left side finishes.

## 6. Algorithmic intuition and pattern recognition

Traversal order is scheduling. Preorder allows a node to finish immediately; the stack ordering alone controls which child subtree runs next.

## 7. Approach 1 — Brute-force solution

### Intuition

Recursively emit the root before traversing left and right.

### Algorithm

1. Return for null.
2. Emit the root value.
3. Recurse into the left and right child in that order.

### Pseudocode

```text
preorder(node):
    if node is null: return
    emit node.data
    preorder(node.left)
    preorder(node.right)
```

### Complexity

Time O(n). Auxiliary space O(h).

### Limitations

This already visits the minimum number of nodes, but recursion uses one JVM call frame per level.

## 8. Approach 2 — Improved solution

Use a simulated recursive frame with a visitation phase and a node reference.

Time O(n). Auxiliary space O(h). Frames are useful when multiple events must happen at each node. Preorder needs only the pending node and can schedule both children immediately.

## 9. Approach 3 — Optimal solution

### 9.1 Core insight

Push the right child before the left child so LIFO processing visits the entire left subtree first.

### 9.2 Algorithm

1. If root is null return. Otherwise push it.
2. Pop and emit the next pending node.
3. Push its nonnull right child, then its nonnull left child.
4. Repeat until the stack empties.

### 9.3 Data structure selection

The deque stores roots of unvisited subtrees. A StringBuilder collects the single formatted output line.

### 9.4 Pseudocode

```text
stack.push(root)
while stack not empty:
    node = stack.pop()
    emit node.data
    if node.right exists: push node.right
    if node.left exists: push node.left
```

### 9.5 Algorithm visualization

Section 12 traces the order in which pending roots enter and leave the stack.

## 10. Optimal Java code solution

Paste the method into the supplied `Solution` class. The starter supplies `Node`, its `int data`, `left` and `right` fields, and the `java.util.*` import.

```java
public static void preOrder(Node root) {
    if (root == null) {
        return;
    }
    Deque<Node> stack = new ArrayDeque<>();
    stack.push(root);
    StringBuilder order = new StringBuilder();
    while (!stack.isEmpty()) {
        Node current = stack.pop();
        if (order.length() > 0) {
            order.append(' ');
        }
        order.append(current.data);
        if (current.right != null) {
            stack.push(current.right);
        }
        if (current.left != null) {
            stack.push(current.left);
        }
    }
    System.out.println(order);
}
```

## 11. Code walkthrough

- The null check keeps ArrayDeque from receiving a null reference.
- Formatting only inserts separators after the first emitted element.
- Pending right subtrees stay below newly added left-side descendants.

## 12. Detailed dry run

### Input

```text
6
4 2 6 1 3 5
```

### Initial state

Root 4 has children 2 and 6. Node 2 has children 1 and 3. Node 6 has left child 5. The stack initially contains 4.

### Step-by-step execution

| Step | Current element/state | Operation | Updated state | Result |
|---:|---|---|---|---|
| 1 | 4 | Pop and schedule 6 before 2 | Stack [6,2], top at right | 4 |
| 2 | 2 | Pop and schedule 3 before 1 | Stack [6,3,1] | 4 2 |
| 3 | 1 | Pop leaf | Stack [6,3] | 4 2 1 |
| 4 | 3 | Pop leaf | Stack [6] | 4 2 1 3 |
| 5 | 6 | Pop and schedule 5 | Stack [5] | 4 2 1 3 6 |
| 6 | 5 | Pop leaf | Empty stack | 4 2 1 3 6 5 |

### Final output

```text
4 2 1 3 6 5
```

## 13. Proof of correctness

Maintain that the top of the stack is the next subtree root to visit and pending roots below it represent later subtrees. The invariant holds initially with only the tree root. Visiting a pending root and pushing right then left puts its left subtree before its right, with older pending work below both. Applying the invariant repeatedly establishes preorder. Every nonnull child is pushed once by its unique parent, so traversal terminates after all nodes.

## 14. Time and space complexity analysis

### Time complexity

For n nodes, each push, pop and int formatting operation is constant. Total time is O(n).

### Space complexity

For height h, pending roots are at most one right subtree per active descent level plus the next node, O(h). The formatted O(n) output buffer is separate.

### Approach comparison

| Approach | Time | Auxiliary space | Trade-off |
|---|---|---|---|
| Baseline | O(n) | O(h) | Natural expression of preorder |
| Explicit recursive frames | O(n) | O(h) | Extensible but tracks needless phases here |
| Recommended | O(n) | O(h) | Linear traversal without recursive calls |

## 15. Edge cases and boundary conditions

- A one-node tree has a single output value with no separator.
- A one-sided chain has at most one stack entry at a time.
- Nodes with equal values still appear once per reachable node.

## 16. Test cases and expected results

The fixtures below ran locally on all three Java runtimes. Input and output cells preserve line order.

| Test case | Input | Expected output | Purpose | Verification |
|---|---|---|---|---|
| TC01 | 6<br>1 2 5 3 6 4 | 1 2 5 3 4 6 | Official pictured tree via starter | TESTED |
| TC02 | 1<br>3 | 3 | Single node | TESTED |
| TC03 | 4<br>9 7 4 1 | 9 7 4 1 | Only left children | TESTED |
| TC04 | 5<br>3 2 4 2 1 | 3 2 2 1 4 | Duplicates and a right branch | TESTED |
| TC05 | 6<br>4 2 6 1 3 5 | 4 2 1 3 6 5 | Detailed dry run | TESTED |

## 17. Common mistakes and interview pitfalls

- Pushing left first makes right pop first and reverses sibling order.
- Pushing null into ArrayDeque throws an exception.
- Treating the local BST's shape as a traversal precondition makes the function unnecessarily limited.

## 18. Interview follow-up questions and answers

- **Can the same stack emit inorder?** Inorder requires pushing a left chain before emitting its parent, then moving right.
- **What space is needed for a balanced tree?** Height is O(log n), so pending traversal state is O(log n).
- **How would a general n-ary preorder work?** Push the children in reverse of their desired visit order.

## 19. Key takeaways and revision notes

Preorder emits on entry. In LIFO traversal, push each child in the reverse of its visit order.

- Time O(n).
- Auxiliary space O(h).

## 20. References and validation status

- Official specification and Java starter. [HackerRank — Tree: Preorder Traversal](https://www.hackerrank.com/challenges/tree-preorder-traversal/problem)
- **VERIFIED**. The public statement and Java submission contract agree for the implemented behavior.
- **COMPILED**. JDK 17 compiled the code in Java 8 and Java 17 release modes.
- **TESTED**. 1 official sample fixture(s), 3 additional fixture(s), the dry run and 0 stress or numeric-width fixture(s) passed on each of Java 8, 17 and 21.
- **DIFFERENTIAL_TESTED**. 100 generated comparisons passed on each JVM with seed 1729. The reference used recursive root-left-right traversal of the starter's BST fixture.
- HackerRank acceptance **UNVERIFIED**. No platform submission was made.
