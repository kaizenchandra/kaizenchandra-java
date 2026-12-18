# Problem 41: Trees: Is This a Binary Search Tree?

## 1. Problem overview

| Attribute | Details |
|---|---|
| Problem number | 41 |
| Platform | HackerRank |
| Problem title | Trees: Is This a Binary Search Tree? |
| Difficulty | Medium |
| Category | Trees |
| Primary pattern | Strictly increasing inorder traversal |
| Secondary patterns | Global BST ordering |
| Data structures | ArrayDeque of supplied Node references |
| Programming language | Java |
| Java compatibility | Java 17 target. Execution checked on Java 8, 17 and 21. |
| Optimal time complexity | O(n) |
| Auxiliary space complexity | O(h + 1) |
| Problem URL | [Official HackerRank challenge](https://www.hackerrank.com/challenges/ctci-is-binary-search-tree/problem) |
| Verification status | Verified |

## 2. Problem statement

Determine whether a binary tree is a strict binary search tree. Every node must exceed all left-subtree keys and be less than all right-subtree keys. Duplicate keys invalidate the tree.

## 3. Constraints

- 0 ≤ Node.data ≤ 10,000.
- The public statement does not give a node-count bound.
- The Java stub supplies the root and Node fields.

A check of immediate children can miss ancestor violations. Iterative traversal avoids relying on an unspecified recursion-depth limit.

## 4. Input and output format

### Input format

HackerRank calls checkBST with Node root. The local examples list n, then n rows of key, zero-based left child index and right child index. Use −1 for no child and node 0 as root.

### Output format

Return boolean true or false. The local driver translates those to Yes and No for comparison with the official sample.

### Function signature


```java
boolean checkBST(Node root)
```

The public page supplies a diagram. The local input below encodes a tree using its pictured node values and links. The text input represents the pictured structure.

### Sample input


```text
7
4 1 2
2 3 4
6 5 6
1 -1 -1
3 -1 -1
5 -1 -1
7 -1 -1
```

### Sample output


```text
Yes
```

### Sample explanation

The pictured tree visits 1,2,3,4,5,6,7 in inorder, so it qualifies.

## 5. Interview explanation

I first rule out checking only a node’s immediate children. A descendant can be greater than its own parent and still violate an older ancestor’s bound. Inorder traversal reflects the whole ordering constraint: in a strict BST it yields a strictly increasing sequence. I simulate that traversal with a stack and compare each visited key with the previous one. If consecutive keys fail to increase, either a key is duplicated or some pair is out of order. If all comparisons succeed, every left-subtree key comes before its root and every right-subtree key comes after. That proves the global property. The traversal uses O(n) time and O(h) auxiliary storage, without recursive depth risk. For example, a key can be valid as the right child of its parent yet invalid because it is larger than an ancestor whose left subtree contains it.

## 6. Algorithmic intuition and pattern recognition

A strict inorder order encodes constraints across all ancestors. It converts subtree comparisons into one running adjacent-key check.

## 7. Approach 1 — Brute-force solution

### Intuition

Verify each node against all of its descendants.

### Algorithm

1. For every node, traverse its left subtree and confirm that every key is smaller.
2. Traverse its right subtree and confirm that every key is larger.
3. Reject upon any violation.

### Pseudocode


```text
for node in tree:
    if any left-subtree key >= node.data: return false
    if any right-subtree key <= node.data: return false
return true
```

### Complexity

- Time O(n²).
- Auxiliary space O(h + 1).

### Limitations

Descendants can be revisited at every ancestor.

## 8. Approach 2 — Improved solution

Pass exclusive lower and upper ancestor bounds down the tree and reject a key outside its interval. This gives the same linear time and O(h + 1) recursion space.

## 9. Approach 3 — Optimal solution

### 9.1 Core insight

Strictly increasing inorder sequence is equivalent to the strict BST property.

### 9.2 Algorithm

1. Walk left and stack deferred nodes until there is no left child.
2. Pop, compare with the previous key, and reject any nonincrease.
3. Record this key and continue into the right child.
4. Return true after visiting all nodes.

### 9.3 Data structure selection

ArrayDeque stores only unfinished nodes on the current traversal path. A separate presence flag makes the first key independent of any numeric sentinel.

### 9.4 Pseudocode


```text
while node exists or stack nonempty:
    while node exists: push node; node = node.left
    node = pop
    if a previous key exists and node.data <= previous: return false
    previous = node.data
    node = node.right
return true
```

### 9.5 Algorithm visualization

The state transitions are shown in the dry-run table in section 12.

## 10. Optimal Java code solution

Paste the method and its helpers into the supplied stub. Put any imports above its class. 


```java
import java.util.ArrayDeque;

boolean checkBST(Node root) {
    ArrayDeque<Node> stack = new ArrayDeque<>();
    Node current = root;
    int previous = 0;
    boolean hasPrevious = false;
    while (current != null || !stack.isEmpty()) {
        while (current != null) {
            stack.push(current);
            current = current.left;
        }
        current = stack.pop();
        if (hasPrevious && current.data <= previous) {
            return false;
        }
        previous = current.data;
        hasPrevious = true;
        current = current.right;
    }
    return true;
}
```

## 11. Code walkthrough

The first popped node establishes the previous value. A pop visits the current key only after its full left subtree, and the following step moves into its right subtree.

## 12. Detailed dry run

### Input


```text
4
5 1 2
2 -1 3
7 -1 -1
6 -1 -1
```

### Initial state

Root is 5. Node 6 is the right child of 2 in the left subtree of 5. The stack top is on the right.

### Step-by-step execution

| Visited key | Stack just after pop | Previous key | Outcome |
|---|---|---|---|
| 2 | [5] | none | advance right to 6 |
| 6 | [5] | 2 | advance |
| 5 | empty | 6 | reject due to 5 ≤ 6 |

### Final output


```text
No
```

## 13. Proof of correctness

In any binary tree, inorder places all keys in a node’s left subtree before that node and all keys in its right subtree after it. If the tree is a strict BST, induction on subtrees shows this sequence strictly increases. Conversely, if the complete sequence strictly increases, each subtree’s earlier keys are all smaller and its later keys all larger. That gives the global inequalities at every node and forbids duplicates. The iterative stack yields exactly the inorder sequence, and pairwise consecutive nonincrease is exactly the rejection condition.

## 14. Time and space complexity analysis

Let n be the number of nodes and h be height measured in edges.

### Time complexity

Each node is pushed and popped at most once, for O(n) time. Invalid input may return earlier.

### Space complexity

The explicit stack holds at most h + 1 references. Supplied nodes are neither copied nor mutated.

### Approach comparison

| Approach | Time complexity | Auxiliary space | Advantages | Limitations |
|---|---|---|---|---|
| Baseline | O(n²) | O(h + 1) | Directly follows the definition | Descendants can be revisited at every ancestor. |
| Recursive bound propagation | O(n) | O(h + 1) | Explicitly captures earlier ancestor bounds | Recursive depth on skewed trees |
| Recommended | O(n) | O(h + 1) | Enforces global ordering iteratively | A skewed tree can need linear stack space |

## 15. Edge cases and boundary conditions

- A single key including zero is valid.
- An ancestor violation can occur several levels down.
- Equal keys must fail even when separated in the tree.
- The implementation treats a null root as a valid empty tree.

## 16. Test cases and expected results

A slash in the input or output column separates lines. Every listed case was executed locally through a temporary Java harness for the official method and node fields. Additional examples were independently derived before execution.

| Test case | Input | Expected output | Purpose | Verification |
|---|---|---|---|---|
| TC01 | `7 / 4 1 2 / 2 3 4 / 6 5 6 / 1 -1 -1 / 3 -1 -1 / 5 -1 -1 / 7 -1 -1` | `Yes` | Official sample 1 | TESTED |
| TC02 | `1 / 0 -1 -1` | `Yes` | Singleton with key zero | TESTED |
| TC03 | `2 / 4 1 -1 / 4 -1 -1` | `No` | Duplicate child | TESTED |
| TC04 | `4 / 5 1 2 / 2 -1 3 / 7 -1 -1 / 6 -1 -1` | `No` | Global ancestor violation | TESTED |
| TC05 | `3 / 0 -1 1 / 2 -1 2 / 10000 -1 -1` | `Yes` | Strict right chain | TESTED |

## 17. Common mistakes and interview pitfalls

- Checking only immediate children misses global violations.
- Use <= for strict ordering.
- The displayed Yes/No is a driver convention; the method returns boolean.

## 18. Interview follow-up questions and answers

- Can it report the first bad pair? Save the previous node reference in addition to the key.
- Is O(1) auxiliary space possible? Morris traversal can do it when temporary pointer changes are permitted and always restored.
- Can it accept duplicates consistently? Define a side-specific duplicate policy and use explicit ancestor bounds.

## 19. Key takeaways and revision notes

A strict BST is precisely a tree whose inorder keys strictly increase. Time O(n), auxiliary space O(h + 1).

## 20. References and validation status

- Specification **VERIFIED**. The public Java stub supplies the instance method and Node fields. The platform builds the tree internally, so local tests use a temporary driver with explicit child indices. [HackerRank challenge](https://www.hackerrank.com/challenges/ctci-is-binary-search-tree/problem).
- Java **COMPILED**. JDK 17 built the Java solution and its execution driver with both `--release 8` and `--release 17`. The Java 8 build ran on JDK 8. The Java 17 build ran on JDK 17 and JDK 21.
- Official samples **TESTED**. 1 official sample input/output sets passed.
- Additional cases **TESTED**. 4 table cases and the dry run passed. 1 stress cases passed.
- Differential testing **DIFFERENTIAL_TESTED**. 100 generated stdin cases matched an independent reference using seed 1729. Reference method — Check the full left and right descendant sets at every node.
- HackerRank submission **UNVERIFIED**. No submission was made.
