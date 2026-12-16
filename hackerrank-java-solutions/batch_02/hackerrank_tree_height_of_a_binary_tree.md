# Problem 39: Tree: Height of a Binary Tree

## 1. Problem overview

| Attribute | Details |
|---|---|
| Problem number | 39 |
| Platform | HackerRank |
| Problem title | Tree: Height of a Binary Tree |
| Difficulty | Easy |
| Category | Trees |
| Primary pattern | Postorder height recurrence |
| Secondary patterns | Recursive aggregation |
| Data structures | Supplied node links and call stack |
| Programming language | Java |
| Java compatibility | Java 17 target. Execution checked on Java 8, 17 and 21. |
| Optimal time complexity | O(n) |
| Auxiliary space complexity | O(h + 1) |
| Problem URL | [Official HackerRank challenge](https://www.hackerrank.com/challenges/tree-height-of-a-binary-tree/problem) |
| Verification status | Verified |

## 2. Problem statement

Given a binary tree root, return the number of edges along a longest root-to-leaf path. A single node has height zero.

## 3. Constraints

- 1 ≤ n ≤ 20.
- 1 ≤ node.data ≤ 20.
- The starter constructs a search tree from the supplied insertion order.

Only structure matters. A recursion depth of at most 20 under the verified bound is safe for this method.

## 4. Input and output format

### Input format

The Java driver reads n and n insertion values, builds the tree, then calls height with the root.

### Output format

Return height in edges as int.

### Function signature


```java
public static int height(Node root)
```

The first official example is shown below. The text input represents the pictured structure.

### Sample input


```text
7
3 2 5 1 4 6 7
```

### Sample output


```text
3
```

### Sample explanation

The pictured tree has a longest path 3 → 5 → 6 → 7, with three edges.

## 5. Interview explanation

I define height in edges because the contract gives a single leaf height zero. For each node, every deepest path goes through either its left or its right child, so I compute both heights and add one to their maximum. I use minus one for an absent child, which makes a leaf evaluate to zero without a special leaf test. That visits each node once. The cost is O(n) time and stack depth proportional to the tree height. Here the tree has at most 20 nodes, so the recursive version is straightforward and safe. With large unbounded trees I would keep explicit stack entries or use a level-order traversal. For example, a chain of three nodes has height two. That is also why the null-child base case has height minus one.

## 6. Algorithmic intuition and pattern recognition

Subtree height is a postorder reduction. Choose the empty-child base value to make the leaf case fall out of the recurrence.

## 7. Approach 1 — Brute-force solution

### Intuition

Recompute each leaf's depth from the root.

### Algorithm

1. Collect all root-to-leaf paths or identify each leaf.
2. Search from the root again for each identified leaf and measure its path.
3. Return the largest distance.

### Pseudocode


```text
for each leaf:
    find its path from root
    best = max(best, edge count)
```

### Complexity

- Time O(n²).
- Auxiliary space O(n).

### Limitations

Repeats root-path searches.

## 8. Approach 2 — Improved solution

A single depth-first traversal carrying depth also visits each node once. Subtree height is more composable because each helper answers the same question about its own subtree.

## 9. Approach 3 — Optimal solution

### 9.1 Core insight

The optimal path from a nonleaf uses the taller child plus one edge. The empty-child height of −1 gives a leaf zero.

### 9.2 Algorithm

1. Return −1 for a null subtree.
2. Recursively get both child heights.
3. Return one plus the larger height.

### 9.3 Data structure selection

The method uses the provided Node fields and the bounded call stack. It needs no traversal collection.

### 9.4 Pseudocode


```text
height(null) = -1
height(node) = 1 + max(height(node.left), height(node.right))
```

### 9.5 Algorithm visualization

The state transitions are shown in the dry-run table in section 12.

## 10. Optimal Java code solution

`height` and its helpers belong inside the supplied `Solution` class. Put any imports above the class. The starter provides Node with left and right child fields.


```java
public static int height(Node root) {
    if (root == null) {
        return -1;
    }
    return 1 + Math.max(height(root.left), height(root.right));
}
```

## 11. Code walkthrough

The two recursive calls are evaluated before their parent’s result. Node values are irrelevant and never inspected.

## 12. Detailed dry run

### Input


```text
7
3 2 5 1 4 6 7
```

### Initial state

The starter inserts the values in the supplied order. Null child calls return −1.

### Step-by-step execution

| Subtree root in postorder | Left height | Right height | Height |
|---|---|---|---|
| 1 | −1 | −1 | 0 |
| 2 | 0 | −1 | 1 |
| 4 | −1 | −1 | 0 |
| 7 | −1 | −1 | 0 |
| 6 | −1 | 0 | 1 |
| 5 | 0 | 1 | 2 |
| 3 | 1 | 2 | 3 |

### Final output


```text
3
```

## 13. Proof of correctness

A leaf has two empty children and returns 1 + max(−1, −1) = 0. Suppose both child subtrees return their correct heights. Any root-to-leaf path in the current subtree chooses exactly one existing child and then follows a path inside it. Choosing its best available continuation gives one plus the larger child height. Induction on subtree size proves the result for the root.

## 14. Time and space complexity analysis

Let n be the number of nodes and h the tree height in edges.

### Time complexity

Each node and null child pointer is reached once, for Θ(n) time. This excludes the starter’s tree construction.

### Space complexity

At most h + 2 helper frames are active, including a call on a null child. The input tree is not copied.

### Approach comparison

| Approach | Time complexity | Auxiliary space | Advantages | Limitations |
|---|---|---|---|---|
| Baseline | O(n²) | O(n) | Direct interpretation of edge depth | Repeats root-path searches. |
| Recommended | O(n) | O(h + 1) | Direct postorder implementation | Generalized deep trees need an iterative traversal |

## 15. Edge cases and boundary conditions

- A single node has height zero.
- A skewed n-node tree has height n−1.
- The two child heights can differ.
- The verified maximum recursion depth is small.

## 16. Test cases and expected results

A slash in the input or output column separates lines. Every listed case was executed locally through the official HackerRank Java 8 starter driver. Additional examples were independently derived before execution.

| Test case | Input | Expected output | Purpose | Verification |
|---|---|---|---|---|
| TC01 | `7 / 3 2 5 1 4 6 7` | `3` | Official sample 1 | TESTED |
| TC02 | `1 / 10` | `0` | Single node | TESTED |
| TC03 | `5 / 1 2 3 4 5` | `4` | Skewed right | TESTED |
| TC04 | `7 / 4 2 6 1 3 5 7` | `2` | Balanced tree | TESTED |
| TC05 | `3 / 6 2 1` | `2` | Only left branch | TESTED |

## 17. Common mistakes and interview pitfalls

- Do not count nodes instead of edges.
- Return the larger subtree height, not their sum.
- The tree’s insertion order matters, even though code uses only node links.

## 18. Interview follow-up questions and answers

- How would BFS compute height? Count completed levels and subtract one.
- What if the same routine should report the deepest leaf? Return both height and a witness from the taller child.
- What would you change for an unbounded tree? Use a depth-first stack or level-order BFS to avoid Java call-stack overflow.

## 19. Key takeaways and revision notes

Height in edges uses −1 for an empty child and zero for a leaf. Time O(n), auxiliary space O(h + 1).

## 20. References and validation status

- Specification **VERIFIED**. The sample input is a diagram. The displayed stdin is a verified reconstruction through the Java BST builder. [HackerRank challenge](https://www.hackerrank.com/challenges/tree-height-of-a-binary-tree/problem).
- Java **COMPILED**. JDK 17 built the Java solution and its execution driver with both `--release 8` and `--release 17`. The Java 8 build ran on JDK 8. The Java 17 build ran on JDK 17 and JDK 21.
- Official samples **TESTED**. 1 official sample input/output sets passed.
- Additional cases **TESTED**. 4 table cases and the dry run passed. 1 stress cases passed.
- Differential testing **DIFFERENTIAL_TESTED**. 100 generated stdin cases matched an independent reference using seed 1729. Reference method — Construct a BST and measure root-to-leaf distances by level.
- HackerRank submission **UNVERIFIED**. No submission was made.
