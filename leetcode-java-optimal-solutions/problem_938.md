# LeetCode 938 — Range Sum of BST

## 1. Problem Statement

Given a binary search tree and integers low and high, return the sum of all node values within the inclusive interval `[low, high]`. Preserve the tree.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 938 |
| Difficulty | Easy |
| Primary Pattern | Binary Search Tree |
| Supporting Patterns | Pruned depth-first traversal |
| Data Structures | ArrayDeque stack |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/range-sum-of-bst/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `root=[10,5,15,3,7,null,18], low=7, high=15` | `32` | 7, 10, and 15 contribute. |
| `root=[5], low=6, high=7` | `0` | The only value is outside the range. |

### Constraints

- There are 1 through 20,000 nodes. Values are unique and lie in `[1,100,000]`.
- `1 ≤ low ≤ high ≤ 100,000`. Even the coarse bound of 20,000 × 100,000 fits an int.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

Every left descendant is smaller than its subtree root, and every right descendant is larger. Boundary tests allow whole subtrees to be skipped.

### 2.2 Pattern Recognition

The range requirement and BST ordering combine into directional pruning. A skewed tree at this input size motivates an explicit stack.

### 2.3 Optimal Strategy

Perform depth-first traversal. Add the current value if it belongs to the range. Push left only if the value exceeds low, and right only if it is smaller than high.

### 2.4 Why This Approach?

Pruning avoids inspecting subtrees that provably cannot contribute. The worst case is linear and unavoidable when all input values may affect the answer.

## 3. Interview Explanation

I would use the binary search tree property to decide which branches need inspection. At each node I add its value if it lies between low and high, inclusively. If the value is at or below low, the left subtree is strictly smaller and cannot contribute. If the value is at or above high, I can similarly skip the right subtree. In all other cases the corresponding child might contain an eligible value, so I push it for a depth-first visit. I use an explicit stack to handle a tall tree. The running sum contains exactly the eligible values I have visited, and every pruned subtree is outside the interval. The runtime is proportional to visited nodes and can be linear. The stack uses O(h) space.

## 4. Step-by-Step Algorithm

1. Push the root and initialize the total to zero.
2. Pop the next node and add its value if it is within the inclusive bounds.
3. Push a present right child when the value is less than high. Push a present left child when the value is greater than low.
4. Return the total after all pending nodes are processed.

## 5. Optimal Java Solution

```java
import java.util.ArrayDeque;

class Solution {
    public int rangeSumBST(TreeNode root, int low, int high) {
        ArrayDeque<TreeNode> pending = new ArrayDeque<>();
        pending.push(root);
        int sum = 0;
        while (!pending.isEmpty()) {
            TreeNode node = pending.pop();
            if (node.val >= low && node.val <= high) {
                sum += node.val;
            }
            if (node.val < high && node.right != null) {
                pending.push(node.right);
            }
            if (node.val > low && node.left != null) {
                pending.push(node.left);
            }
        }
        return sum;
    }
}
```

### Code Explanation

Strict inequalities apply only to pushing children, because the BST keys are distinct. Inclusive comparisons apply to adding the current value.

## 6. Detailed Dry Run

### 6.1 Input

`root=[10,5,15,3,7,null,18], low=7, high=15`.

### 6.2 Initial State

Stack top is 10 and total is zero.

```mermaid
flowchart TD
    A["10: add, follow both"] --> B["5: below low, follow right"]
    A --> C["15: add, skip right"]
    B --> D["7: add"]
    C -.-> E["18: skipped"]
    B -.-> F["3: skipped"]
```

### 6.3 Execution Trace

| Popped value | Add | Children pushed | Stack top first | Sum |
| --- | --- | --- | --- | --- |
| 10 | 10 | Right 15, left 5 | [5,15] | 10 |
| 5 | 0 | Right 7 | [7,15] | 10 |
| 7 | 7 | None | [15] | 17 |
| 15 | 15 | None, right pruned | [] | 32 |

### 6.4 Final State and Output

Return 32. Values 3 and 18 are in pruned branches.

## 7. Correctness Reasoning

At any node equal to or below low, every left value is below low. At any node equal to or above high, every right value is above high. Thus all pruned branches are irrelevant, while any remaining node is reached through its unique parent. Every reached value is added exactly when it satisfies both bounds, proving the sum.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Single included | `[5], 5, 5` | `5` | Both bounds are inclusive. |
| No match | `[5], 6, 7` | `0` | No additions. |
| Entire tree | `[2,1,3], 1, 3` | `6` | Both branches contribute. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

A BST with a range filter supports discarding subtrees based on one comparison.

### 9.2 Problem-Solving Mental Model

For each branch ask whether every value falls below the lower bound or above the upper bound.

### 9.3 Key Insight to Remember

Endpoint equality admits the current node but lets you skip one strictly ordered side.

### 9.4 Common Mistakes and Pitfalls

Do not use strict comparisons for the sum itself. Skip null children before pushing to the deque.

### 9.5 Interviewer Expectations

Derive both pruning rules from BST ordering and report the worst-case bound for a degenerate tree or broad range.

### 9.6 Pattern Transfer

Validate Binary Search Tree (98) also reasons about bounds propagated through subtrees.

### 9.7 Memory Hook

Count inclusive values and visit only potentially useful branches.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(v).** v is the number of visited nodes. The worst case is O(n) for n nodes when the range includes the entire tree.

### 10.2 Space Complexity

**O(h) auxiliary.** A depth-first stack holds at most one pending sibling per level of a tree of height h. **O(1) output.** The result is one integer sum.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(v) | v is the number of visited nodes. The worst case is O(n) for n nodes when the range includes the entire tree. |
| Auxiliary Space | O(h) | A depth-first stack holds at most one pending sibling per level of a tree of height h. |
| Output Space | O(1) | The result is one integer sum. |

## 11. Quick Revision Notes

- Pattern: pruned BST DFS.
- Invariant: skipped branches contain no eligible value.
- Inclusive sum, strict child checks.
- Bounds: O(v) time and O(h) space.
- Hook: let the range guide each child visit.
- Time O(v). Auxiliary space O(h).
- Count inclusive values and visit only potentially useful branches.

## 12. References

- [LeetCode 938 — Range Sum of BST](https://leetcode.com/problems/range-sum-of-bst/description/)
