# LeetCode 101 — Symmetric Tree

## 1. Problem Statement

Given the root of a binary tree, return whether reflection across its center preserves both the node values and the tree shape. The root remains on the axis, each left edge is reflected into a right edge, and the tree is unchanged.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 101 |
| Difficulty | Easy |
| Primary Pattern | Depth-First Search |
| Supporting Patterns | Mirror traversal |
| Data Structures | Deque of node pairs |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/symmetric-tree/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `[1,2,2,3,4,4,3]` | `true` | The two subtrees have equal values in reversed positions. |
| `[1,2,2,null,3,null,3]` | `false` | The two 3 nodes are on the same side of their respective parents. |

### Constraints

- The tree has 1 through 1000 nodes.
- Node values lie in `[−100,100]`.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

Reflection maps the left child of one node to the right child of the other, and vice versa. Keep these counterpart nodes paired in the traversal.

### 2.2 Pattern Recognition

A mirror is a structural relation between two trees. Checking values in one traversal order alone can miss null asymmetry.

### 2.3 Optimal Strategy

Use a depth-first stack of pairs beginning with the root's two children. Skip two missing nodes, reject exactly one missing node or different values, then push the two crossed child pairs for each valid nonempty pair.

### 2.4 Why This Approach?

A single pair models one mirror obligation. An explicit stack bounds live state by height, permits immediate failure, and supports null children inside a nonnull record.

## 3. Interview Explanation

I would compare the root's left and right subtrees as mirror images. For any pair of counterpart positions, two missing nodes pass, one missing node fails, and two present nodes have to agree in value. Once a pair passes, the outside children should match and the inside children should match. I use a stack of those two child pairs so the directions stay crossed at every level. The stack entries can contain null references inside a pair, which lets me check the exact shape as well as the values. Whenever I find a mismatch, I can return false. If I finish the stack, all mirror positions matched, so I return true. Each node participates in a constant amount of work. The time is O(n) and the stack uses O(h) auxiliary space.

## 4. Step-by-Step Algorithm

1. Create a deque and push a pair of the root's left and right children.
2. Pop a pair. Skip when both nodes are null, and reject when exactly one is null or the values differ.
3. Push the inside pair, then the outside pair, so the outside is checked first.
4. Return true once the stack is empty.

## 5. Optimal Java Solution

```java
import java.util.ArrayDeque;

class Solution {
    private record Pair(TreeNode left, TreeNode right) {}

    public boolean isSymmetric(TreeNode root) {
        ArrayDeque<Pair> pending = new ArrayDeque<>();
        pending.push(new Pair(root.left, root.right));
        while (!pending.isEmpty()) {
            Pair pair = pending.pop();
            TreeNode left = pair.left();
            TreeNode right = pair.right();
            if (left == null && right == null) {
                continue;
            }
            if (left == null || right == null || left.val != right.val) {
                return false;
            }
            pending.push(new Pair(left.right, right.left));
            pending.push(new Pair(left.left, right.right));
        }
        return true;
    }
}
```

### Code Explanation

`Pair` bundles counterparts for each state. `ArrayDeque` holds only nonnull records. The matching rule crosses children explicitly, so two corresponding null slots pass even though one missing node fails.

## 6. Detailed Dry Run

### 6.1 Input

`[1,2,2,3,4,4,3]`. Distinguish identical values by L for the left subtree and R for the right subtree.

### 6.2 Initial State

The stack contains `(2L,2R)`.

```mermaid
flowchart TD
    A["Pair (2L, 2R)"] --> B["Outside pair (3L, 3R)"]
    A --> C["Inside pair (4L, 4R)"]
    B --> D["Each child pair is (null, null)"]
    C --> D
```

### 6.3 Execution Trace

| Pair popped | Decision | Stack top first |
| --- | --- | --- |
| (2L,2R) | Equal; push inside then outside | [(3L,3R),(4L,4R)] |
| (3L,3R) | Equal; push both child pairs | [(null,null),(null,null),(4L,4R)] |
| (null,null), twice | Both pass | [(4L,4R)] |
| (4L,4R) | Equal; push both child pairs | [(null,null),(null,null)] |
| (null,null), twice | Both pass | [] |

### 6.4 Final State and Output

Return true. Both crossed branches agree down to their missing children.

## 7. Correctness Reasoning

A pair is mirrored precisely when both nodes are absent or both are present with equal values and mirrored crossed children. The stack begins with the mirror obligation for the root's subtrees. Replacing a valid present pair with its child obligations preserves the conditions needed for symmetry. A failed local condition rules out reflection, while exhausting the finite stack proves every required position matches.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Single root | `[1]` | `true` | Both child positions are absent. |
| One child | `[1,2]` | `false` | Mirror counterpart is missing. |
| Wrong side | `[1,2,2,null,3,null,3]` | `false` | Value multisets cannot certify shape. |
| Unequal values | `[1,2,3]` | `false` | Structural alignment alone is insufficient. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

“Mirror” means crossed child correspondence at every level.

### 9.2 Problem-Solving Mental Model

Name the two positions whose relationship you must prove. Think through missing children as part of the structure.

### 9.3 Key Insight to Remember

Compare outside with outside and inside with inside, pairing opposite directions.

### 9.4 Common Mistakes and Pitfalls

Do not compare two left children. Distinguish two absent nodes from a missing counterpart and avoid direct null pushes into a deque.

### 9.5 Interviewer Expectations

Describe the mirror invariant and test both shape and value failures.

### 9.6 Pattern Transfer

Same Tree (100) follows the same paired traversal structure with matching directions on both sides.

### 9.7 Memory Hook

Pair opposite child directions at every step.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(n).** On an n-node tree, the algorithm inspects at most one pairing for each mirror position, plus null children of inspected nodes.

### 10.2 Space Complexity

**O(h) auxiliary.** For tree height h, a depth-first stack holds at most one deferred sibling pair per descent level. **O(1) output.** The result is a boolean.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(n) | On an n-node tree, the algorithm inspects at most one pairing for each mirror position, plus null children of inspected nodes. |
| Auxiliary Space | O(h) | For tree height h, a depth-first stack holds at most one deferred sibling pair per descent level. |
| Output Space | O(1) | The result is a boolean. |

## 11. Quick Revision Notes

- Pattern: mirrored paired DFS.
- State: each pending pair must satisfy a reflection obligation.
- Two nulls pass; one null fails.
- Bounds: O(n) time and O(h) space.
- Hook: cross the directions at each pair.
- Time O(n). Auxiliary space O(h).
- Pair opposite child directions at every step.

## 12. References

- [LeetCode 101 — Symmetric Tree](https://leetcode.com/problems/symmetric-tree/description/)
