# Problem 40: Binary Search Tree : Lowest Common Ancestor

## 1. Problem overview

| Attribute | Details |
|---|---|
| Problem number | 40 |
| Platform | HackerRank |
| Problem title | Binary Search Tree : Lowest Common Ancestor |
| Difficulty | Easy |
| Category | Trees |
| Primary pattern | BST split-point search |
| Secondary patterns | Ordered descent |
| Data structures | Supplied node links and scalar keys |
| Programming language | Java |
| Java compatibility | Java 17 target. Execution checked on Java 8, 17 and 21. |
| Optimal time complexity | O(h + 1) |
| Auxiliary space complexity | O(1) |
| Problem URL | [Official HackerRank challenge](https://www.hackerrank.com/challenges/binary-search-tree-lowest-common-ancestor/problem) |
| Verification status | Verified |

## 2. Problem statement

Return the lowest node in a binary search tree that is an ancestor of both queried values. A queried node can be its own ancestor.

## 3. Constraints

- 1 ≤ n,node.data ≤ 25.
- 1 ≤ v1,v2 ≤ 25, and v1 and v2 are different.
- The tree contains both queried values.

The BST order lets the search discard a whole subtree at a time. The required return value is the provided node reference.

## 4. Input and output format

### Input format

Read n, then the n insertion values, then v1 and v2. The starter builds the BST.

### Output format

Return a Node; the driver prints that node’s data.

### Function signature


```java
public static Node lca(Node root, int v1, int v2)
```

The first official example is shown below.

### Sample input


```text
6
4 2 3 1 7 6
1 7
```

### Sample output


```text
4
```

### Sample explanation

Values 1 and 7 lie on opposite sides of root 4, so 4 is the lowest common ancestor.

## 5. Interview explanation

I use the search-tree property to avoid collecting root-to-node paths. At the current node, if both target values are smaller, their common ancestor must be in the left subtree. If both are larger, it must be on the right. Otherwise the paths split at this node, or one query equals this node. In either case no proper descendant can be an ancestor of both queried nodes, so I return the current reference. Since the inputs are guaranteed present, the search will find a split or equality. This follows one root-to-descendant path in O(h) time and uses constant auxiliary space. For values on the same side, descending preserves both targets inside the current subtree. This is the invariant that justifies stopping at the first split.

## 6. Algorithmic intuition and pattern recognition

Bounds on a BST’s left and right subtrees let you identify the first node where the target search paths diverge.

## 7. Approach 1 — Brute-force solution

### Intuition

Find both root-to-target paths and compute their longest common prefix.

### Algorithm

1. Search for each target and store its path from the root.
2. Compare the stored references in order.
3. Return the last shared reference.

### Pseudocode


```text
left = root-to-v1 path
right = root-to-v2 path
return last node in common prefix
```

### Complexity

- Time O(h + 1).
- Auxiliary space O(h + 1).

### Limitations

Requires storing both paths.

## 8. Approach 2 — Improved solution

A general binary-tree LCA visits the full tree and works without a BST ordering. The BST-specific split search can avoid traversing unrelated subtrees.

## 9. Approach 3 — Optimal solution

### 9.1 Core insight

If both queries are on the same side, their LCA must stay on that side; otherwise the current node is the split.

### 9.2 Algorithm

1. Order the two query values as low and high.
2. Start from the root and move left when high is below the node.
3. Move right when low is above the node.
4. Otherwise return the current node.

### 9.3 Data structure selection

The search accesses the supplied references directly. It keeps only low, high and the current pointer.

### 9.4 Pseudocode


```text
node = root
while node exists:
    if hi < node.data: node = node.left
    else if lo > node.data: node = node.right
    else: return node
```

### 9.5 Algorithm visualization

The state transitions are shown in the dry-run table in section 12.

## 10. Optimal Java code solution

`lca` and its helpers belong inside the supplied `Solution` class. Put any imports above the class. Use the supplied Node type with data, left and right fields.


```java
public static Node lca(Node root, int v1, int v2) {
    int low = Math.min(v1, v2);
    int high = Math.max(v1, v2);
    Node current = root;
    while (current != null) {
        if (high < current.data) {
            current = current.left;
        } else if (low > current.data) {
            current = current.right;
        } else {
            return current;
        }
    }
    return null;
}
```

## 11. Code walkthrough

The comparisons are strict so that equality returns the requested node if it is an ancestor of the other. The return is the actual tree node.

## 12. Detailed dry run

### Input


```text
7
10 5 15 3 7 6 8
6 8
```

### Initial state

The query bounds are low=6 and high=8. Start at root 10.

### Step-by-step execution

| Current key | Relation to targets | Move |
|---|---|---|
| 10 | both below | left to 5 |
| 5 | both above | right to 7 |
| 7 | 6 below, 8 above | return node 7 |

### Final output


```text
7
```

## 13. Proof of correctness

Initially both query nodes occur below or at the root. If both key values are smaller or both larger than the current key, the BST order places both in the same child subtree, preserving the invariant and leaving the LCA there. Otherwise either one is the current node or the targets lie in opposite child subtrees. A proper descendant cannot contain both in those cases, so the current node is the lowest common ancestor. Every step descends or returns, and existing targets guarantee a return before null.

## 14. Time and space complexity analysis

Let h be height in edges of the supplied BST.

### Time complexity

At most h + 1 nodes are examined. That is logarithmic height for a balanced tree and linear height for a chain.

### Space complexity

A fixed number of primitive values and a single tree pointer provide O(1) auxiliary space.

### Approach comparison

| Approach | Time complexity | Auxiliary space | Advantages | Limitations |
|---|---|---|---|---|
| Baseline | O(h + 1) | O(h + 1) | Explicit shared path | Requires storing both paths. |
| Recommended | O(h + 1) | O(1) | Visits only the shared traversal prefix | Relies on BST ordering and the presence of both targets |

## 15. Edge cases and boundary conditions

- The LCA can be the root.
- A queried value can be the LCA when it is an ancestor.
- Reversing v1 and v2 has no effect.
- A skewed tree still works without growing the stack.

## 16. Test cases and expected results

A slash in the input or output column separates lines. Every listed case was executed locally through the official HackerRank Java 8 starter driver. Additional examples were independently derived before execution.

| Test case | Input | Expected output | Purpose | Verification |
|---|---|---|---|---|
| TC01 | `6 / 4 2 3 1 7 6 / 1 7` | `4` | Official sample 1 | TESTED |
| TC02 | `2 / 2 1 / 1 2` | `2` | Smallest tree for distinct queries | TESTED |
| TC03 | `5 / 8 4 12 2 6 / 6 2` | `4` | Reversed query order | TESTED |
| TC04 | `5 / 6 2 8 7 9 / 7 9` | `8` | Same right subtree | TESTED |
| TC05 | `4 / 1 2 3 4 / 2 4` | `2` | Ancestor in a chain | TESTED |

## 17. Common mistakes and interview pitfalls

- Use strict comparisons so equality terminates.
- Return the node, not its integer key.
- A general binary tree does not justify discarding a side based on the key.

## 18. Interview follow-up questions and answers

- How would you support arbitrary binary trees? Use a postorder LCA search and verify presence when needed.
- How would many static LCA queries change the design? Parent jumps or an Euler tour with range minima can support repeated queries.
- What about duplicate keys? Queries by value need an explicit policy or node identities if they must distinguish occurrences.

## 19. Key takeaways and revision notes

The first BST node within the two queried key bounds is their LCA. Time O(h + 1), auxiliary space O(1).

## 20. References and validation status

- Specification **VERIFIED**. The page gives sample stdin and shows the sample output in its diagram and explanation. The Java driver prints the returned node's data. [HackerRank challenge](https://www.hackerrank.com/challenges/binary-search-tree-lowest-common-ancestor/problem).
- Java **COMPILED**. JDK 17 built the Java solution and its execution driver with both `--release 8` and `--release 17`. The Java 8 build ran on JDK 8. The Java 17 build ran on JDK 17 and JDK 21.
- Official samples **TESTED**. 1 official sample input/output sets passed.
- Additional cases **TESTED**. 4 table cases and the dry run passed.
- Differential testing **DIFFERENTIAL_TESTED**. 100 generated stdin cases matched an independent reference using seed 1729. Reference method — Compare two independently computed root-to-target paths.
- HackerRank submission **UNVERIFIED**. No submission was made.
