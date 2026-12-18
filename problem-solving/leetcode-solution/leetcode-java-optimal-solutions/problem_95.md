# LeetCode 95 — Unique Binary Search Trees II

## 1. Problem Statement

Return all structurally distinct binary search trees using exactly the distinct keys 1 through n. Each result is a root reference and order is unrestricted. This implementation gives each returned tree its own mutable node objects.

### Problem Information

| Attribute | Details |
| --- | --- |
| LeetCode Number | 95 |
| Difficulty | Medium |
| Primary Pattern | Combinatorics |
| Supporting Patterns | Catalan decomposition, shape memoization |
| Data Structures | Immutable shape records and result trees |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/unique-binary-search-trees-ii/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| n = 3 | [[1,null,2,null,3],[1,null,3,2],[2,1,3],[3,1,null,null,2],[3,2,null,1]] | The three possible root values contribute 2, 1, and 2 structures. |
| n = 1 | [[1]] | There is one tree with a single key. |

### Constraints

- 1 ≤ n ≤ 8.
- The number of results is Catalan Cₙ. For n=8 the result contains 1430 distinct trees.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

A BST shape fixes its labels through inorder order. Generate shapes based only on subtree sizes, then assign labels when turning shapes into actual trees.

### 2.2 Pattern Recognition

Choosing a root splits a sorted set into left and right intervals, and the possible shapes of an interval depend only on its length. Cache shapes by node count instead of repeating equivalent interval work.

### 2.3 Optimal Strategy

Use a single null shape for size zero. For each size, enumerate the possible left counts and combine every shape of that size with every shape of the complementary right count. Finally materialize each shape separately, using its left size to calculate the root's key.

### 2.4 Why This Approach?

Immutable shapes are safe to share during construction. Materializing each result independently satisfies the output contract without aliasing nodes across trees.

## 3. Interview Explanation

I would first separate a tree's shape from its key labels. For any ordered binary tree shape, assigning the keys in inorder order gives exactly one valid BST. I therefore build lists of shapes by size. For each size I choose how many nodes go on the left and take the Cartesian product of the known left and right shape lists. The empty shape is one valid choice, so a missing child works naturally. After generating all size-n shapes, I build a fresh TreeNode tree for each one. Its root key is the smallest key in the subtree plus the left subtree size. I recurse into the two corresponding intervals. This shares only immutable templates during planning and allocates exactly the nodes needed for independent returned results.

## 4. Step-by-Step Algorithm

1. Initialize the size-zero shape list with one null entry.
2. For each size from one through n, choose every possible left size and derive the right size.
3. Create one shape for each pair of cached child shapes.
4. For each complete shape, materialize it with smallest key one. Compute its root key using the left size and recur for both children.
5. Return the independent tree roots.

## 5. Optimal Java Solution

```java
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

class Solution {
    private record Shape(Shape left, Shape right, int size) {}

    public List<TreeNode> generateTrees(int n) {
        List<List<Shape>> bySize = new ArrayList<>(n + 1);
        bySize.add(Collections.singletonList(null));
        for (int size = 1; size <= n; size++) {
            List<Shape> current = new ArrayList<>();
            for (int leftSize = 0; leftSize < size; leftSize++) {
                int rightSize = size - 1 - leftSize;
                for (Shape left : bySize.get(leftSize)) {
                    for (Shape right : bySize.get(rightSize)) {
                        current.add(new Shape(left, right, size));
                    }
                }
            }
            bySize.add(current);
        }

        List<TreeNode> trees = new ArrayList<>(bySize.get(n).size());
        for (Shape shape : bySize.get(n)) {
            trees.add(materialize(shape, 1));
        }
        return trees;
    }

    private TreeNode materialize(Shape shape, int smallest) {
        if (shape == null) {
            return null;
        }
        int leftSize = shape.left() == null ? 0 : shape.left().size();
        int key = smallest + leftSize;
        TreeNode node = new TreeNode(key);
        node.left = materialize(shape.left(), smallest);
        node.right = materialize(shape.right(), key + 1);
        return node;
    }
}
```

### Code Explanation

The Shape record stores child shapes and node count. The materialization helper calculates the first key of the right subtree as root key plus one and never mutates a template.

## 6. Detailed Dry Run

### 6.1 Input

n = 3.

### 6.2 Initial State

Shape bucket 0 contains just null. The first labels will start at one.

```mermaid
flowchart TD
    A["Size 3"] --> B["Left 0 and right 2: 2 shapes"]
    A --> C["Left 1 and right 1: 1 shape"]
    A --> D["Left 2 and right 0: 2 shapes"]
```

### 6.3 Execution Trace

| Size | Left size candidates | Shapes per choice | Total in bucket |
| --- | --- | --- | --- |
| 1 | 0 | 1 | 1 |
| 2 | 0,1 | 1,1 | 2 |
| 3 | 0,1,2 | 2,1,2 | 5 |
| Materialize size 3 | Root keys 1,2,3 | Counts 2,1,2 | 5 independent trees |

### 6.4 Final State and Output

Return all five three-key trees. Each root has labels 1 through 3 in its inorder traversal.

## 7. Correctness Reasoning

For each nonempty shape, its left size determines the right size and its two child shapes uniquely determine the entire tree. By induction each required child shape appears exactly once in its bucket, so their Cartesian products enumerate every shape of the next size exactly once. When materializing, a shape with l nodes on the left places the first l consecutive keys there, then the next key at the root and all larger keys on the right. Induction on subtree size proves BST ordering, labels, and structure match. Fresh nodes ensure different outputs do not share state.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| One key | 1 | [[1]] | The size-zero shape provides both children. |
| Two keys | 2 | [[1,null,2],[2,1]] | Each possible single-child side. |
| Three keys | 3 | Five distinct trees | Both empty-child and two-child combinations. |
| Maximum | 8 | 1430 distinct trees | Catalan growth dominates output. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Look for enumeration of all BST shapes with a fixed inorder label sequence.

### 9.2 Problem-Solving Mental Model

Factor out keys until the structure is known, and reuse child shape buckets by size.

### 9.3 Key Insight to Remember

The left subtree size fixes the root key in a consecutive inorder interval.

### 9.4 Common Mistakes and Pitfalls

Treat an empty subtree as one option, keep both child orientations distinct, and avoid sharing result nodes if independent outputs are desired.

### 9.5 Interviewer Expectations

Explain the Cartesian product, Catalan output size, and distinction between immutable templates and returned trees.

### 9.6 Pattern Transfer

Size-indexed shape enumeration also applies to fully parenthesized expressions and other recursively split structures.

### 9.7 Memory Hook

Combine shapes by size and label them in inorder.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**Θ(n·Cₙ).** Generating all shape lists uses O(Cₙ) work across sizes, and materializing Cₙ independent trees copies n nodes per tree.

### 10.2 Space Complexity

**O(Cₙ) auxiliary.** Store all shape lists, including shared immutable subshapes, plus O(n) materialization stack. **Θ(n·Cₙ) output.** Return independent TreeNode graphs for the Cₙ possible structures.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
| --- | --- | --- |
| Time Complexity | Θ(n·Cₙ) | Generating all shape lists uses O(Cₙ) work across sizes, and materializing Cₙ independent trees copies n nodes per tree. |
| Auxiliary Space | O(Cₙ) | Store all shape lists, including shared immutable subshapes, plus O(n) materialization stack. |
| Output Space | Θ(n·Cₙ) | Return independent TreeNode graphs for the Cₙ possible structures. |

## 11. Quick Revision Notes

- Pattern: Catalan enumeration with cached shapes.
- Null is one valid empty shape.
- Build each returned tree from fresh nodes.
- Θ(n·Cₙ) time, O(Cₙ) auxiliary space.
- Combine shapes by size and label them in inorder.

## 12. References

- [LeetCode 95 — Unique Binary Search Trees II](https://leetcode.com/problems/unique-binary-search-trees-ii/description/)
