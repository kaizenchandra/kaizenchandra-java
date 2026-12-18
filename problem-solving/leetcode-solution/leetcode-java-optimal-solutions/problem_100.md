# LeetCode 100 — Same Tree

## 1. Problem Statement

Return whether two binary trees have identical structure and equal values at every corresponding position. Left positions compare to left positions, and right positions compare to right positions. Neither tree changes.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 100 |
| Difficulty | Easy |
| Primary Pattern | Depth-First Search |
| Supporting Patterns | Paired structural recursion |
| Data Structures | Two binary trees and call stack |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/same-tree/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `p=[1,2,3], q=[1,2,3]` | true | Both structure and values match. |
| `p=[1,2], q=[1,null,2]` | false | The child occurs on different sides. |

### Constraints

- Each tree has up to 100 nodes and can be empty. Values are in [−10,000, 10,000].

## 2. Optimal Solution Approach

### 2.1 Core Intuition

Two trees match when their roots agree and both matching pairs of child subtrees match.

### 2.2 Pattern Recognition

Structural equality recursively decomposes into the same question on corresponding positions. A null mismatch is already decisive.

### 2.3 Optimal Strategy

Compare the roots, handling possible absence first. If both exist and have equal values, recurse on corresponding left children and then corresponding right children.

### 2.4 Why This Approach?

Short circuiting avoids exploring siblings after an established mismatch. The size bound keeps recursive depth small.

## 3. Interview Explanation

I’ll compare the trees at corresponding positions, beginning with their roots. If both positions are missing, that pair matches. If only one is missing, the shapes differ and I can return false. If both nodes exist, I compare their values and then recursively compare left with left and right with right. I can stop as soon as any comparison fails, since equality requires every position to agree. If both sides match along with their roots, the whole pair of subtrees matches. This visits each compared node at most once. My extra space comes from the recursion depth, which is bounded by the height of the trees.

## 4. Step-by-Step Algorithm

1. If either node is null, return whether both references are null.
2. Compare the current values and return false on a difference.
3. Recursively compare the left pair and, if it matches, the right pair.
4. Return the conjunction of those results.

## 5. Optimal Java Solution

```java
class Solution {
    public boolean isSameTree(TreeNode p, TreeNode q) {
        if (p == null || q == null) {
            return p == q;
        }
        return p.val == q.val
                && isSameTree(p.left, q.left)
                && isSameTree(p.right, q.right);
    }
}
```

### Code Explanation

The boolean operators short-circuit, so a left-side mismatch prevents evaluating the right side. The null check happens before reading node fields.

## 6. Detailed Dry Run

### 6.1 Input

`p=[1,2,3], q=[1,2,4]`.

### 6.2 Initial State

Both root values are 1.

```mermaid
flowchart TD
    A["Pair roots: 1 and 1"] --> B["Pair left: 2 and 2"]
    A --> C["Pair right: 3 and 4, mismatch"]
```

### 6.3 Execution Trace

| Comparison | Result | Next action |
| --- | --- | --- |
| Roots 1 and 1 | values match | Compare left children. |
| Left 2 and 2 | values match | Both child comparisons are null/null. |
| Right 3 and 4 | mismatch | Return false. |

### 6.4 Final State and Output

The roots and left branches match, but the trees differ at their right child.

## 7. Correctness Reasoning

A pair of null subtrees is equal, while exactly one null subtree differs in shape. For nonempty subtrees, structural equality is equivalent to equal root values and equality for each corresponding child pair. The recursive expression implements this equivalence, and each call reduces subtree size. Structural induction therefore proves the boolean answer.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Both empty | `[],[]` | true | The two empty shapes agree. |
| One empty | `[],[1]` | false | Shape mismatch. |
| Same values across different sides | `[1,2],[1,null,2]` | false | Orientation is preserved. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Compare both topology and values at the same path from each root.

### 9.2 Problem-Solving Mental Model

Reduce the question to the roots and independently compare the two matching child positions.

### 9.3 Key Insight to Remember

Different missing-child positions matter even when traversed values are equal.

### 9.4 Common Mistakes and Pitfalls

Comparing traversed values alone can lose shape information. Pairing a left child with a right child solves a mirror test instead.

### 9.5 Interviewer Expectations

Cover both null cases and state the recursive definition of equality.

### 9.6 Pattern Transfer

LeetCode 101 — Symmetric Tree applies paired comparison with child directions reversed.

### 9.7 Memory Hook

Nulls agree together, then values and matching sides must agree.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(n) worst case.** With n the total number of input nodes, the traversal checks each matched position once and can stop at the first mismatch.

### 10.2 Space Complexity

**O(h) auxiliary.** Recursive comparisons use the depth of a common path, bounded by the larger input height h. **O(1) output.** Return one boolean.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(n) worst case | With n the total number of input nodes, the traversal checks each matched position once and can stop at the first mismatch. |
| Auxiliary Space | O(h) | Recursive comparisons use the depth of a common path, bounded by the larger input height h. |
| Output Space | O(1) | Return one boolean. |

## 11. Quick Revision Notes

- Pattern — paired recursive traversal.
- Invariant — calls compare the same position in both trees.
- Boundary — two absent subtrees match.
- Pitfall — keep child orientation.
- Time O(n) worst case. Auxiliary space O(h).
- Nulls agree together, then values and matching sides must agree.

## 12. References

- [LeetCode 100 — Same Tree](https://leetcode.com/problems/same-tree/description/)
