# LeetCode 230 — Kth Smallest Element in a BST

## 1. Problem Statement

Given a BST and valid one-based rank k, return the kth smallest node value. Preserve the tree. Traversal respects the BST's inorder ordering.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 230 |
| Difficulty | Medium |
| Primary Pattern | Binary Search Tree |
| Supporting Patterns | Iterative inorder traversal |
| Data Structures | ArrayDeque of ancestors |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/kth-smallest-element-in-a-bst/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `root=[3,1,4,null,2], k=2` | `2` | Inorder begins 1,2. |
| `root=[5,3,6,2,4,null,null,1], k=3` | `3` | Select the third inorder value. |

### Constraints

- `1 ≤ k ≤ n ≤ 10,000`, where n is the number of nodes. Keys lie in `[0,10,000]`.
- The follow-up considers repeated rank queries on a changing BST.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

Inorder visits keys in ascending order, so there is no need to traverse the entire tree. Stop on the kth visit.

### 2.2 Pattern Recognition

Selecting a low rank from an ordered tree suggests a lazy traversal, and a potentially skewed tree motivates an explicit stack.

### 2.3 Optimal Strategy

Push the current left spine, then pop the next smallest node. Decrement the remaining rank. If it is zero, return the key; otherwise walk the right subtree's left spine next.

### 2.4 Why This Approach?

This retains only nodes needed to resume the traversal and avoids sorting or materializing all inorder values.

## 3. Interview Explanation

I would use inorder because a BST visits values in sorted order when I traverse left, then root, then right. I keep a stack of the ancestors I still need to visit and descend as far left as possible. The first node I pop is the smallest unvisited node. I decrement the remaining rank at that exact point, and when it reaches zero I return the node's value. Otherwise I continue into that node's right subtree, again first following left links. I use an explicit stack to support a skewed tree without recursive stack overflow. This processes only the needed inorder prefix, with O(h+k) time and O(h) auxiliary space.

## 4. Step-by-Step Algorithm

1. Start current at the root with an empty pending stack.
2. Push current and follow left children until current is null.
3. Pop a node and decrement k. If it is zero, return the popped key.
4. Otherwise move current to its right child and repeat.

## 5. Optimal Java Solution

```java
import java.util.ArrayDeque;

class Solution {
    public int kthSmallest(TreeNode root, int k) {
        ArrayDeque<TreeNode> pending = new ArrayDeque<>();
        TreeNode current = root;
        while (true) {
            while (current != null) {
                pending.push(current);
                current = current.left;
            }
            current = pending.pop();
            if (--k == 0) {
                return current.val;
            }
            current = current.right;
        }
    }
}
```

### Code Explanation

A pop is the actual inorder visit; descending left only prepares future visits. The valid k guarantee ensures there is always a node to pop before the return.

## 6. Detailed Dry Run

### 6.1 Input

`root=[3,1,4,null,2], k=2`.

### 6.2 Initial State

Current points to 3 and pending is empty.

```mermaid
flowchart LR
    A["Push 3, then 1"] --> B["Pop 1: rank 1"]
    B --> C["Follow right child 2 and push"]
    C --> D["Pop 2: rank 2"]
```

### 6.3 Execution Trace

| Spine pushed | Popped | Remaining rank | Next |
| --- | --- | --- | --- |
| 3,1 | 1 | 1 | Follow 1.right to 2 |
| 2 | 2 | 0 | Return 2 |

### 6.4 Final State and Output

Return 2. The value 3 remains pending when the traversal stops.

## 7. Correctness Reasoning

The pending stack defers each node until after its left subtree. A popped node has no unvisited left descendant, and its right subtree is explored before moving past its pending ancestors. Thus pops occur in inorder and yield nondecreasing keys. After exactly k pops the current value is the required kth value.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Singleton | `[0], 1` | `0` | First pop returns. |
| Minimum | `[3,1,4,null,2], 1` | `1` | Stop at the initial leftmost node. |
| Maximum | `[3,1,4,null,2], 4` | `4` | Visit the complete order. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Rank in a BST can be recovered directly from its inorder stream.

### 9.2 Problem-Solving Mental Model

Decide when the next smallest node is truly visited, and count only then.

### 9.3 Key Insight to Remember

The kth stack pop is the kth sorted value.

### 9.4 Common Mistakes and Pitfalls

Decrement on pop, not push. Traverse right after visiting the node.

### 9.5 Interviewer Expectations

Explain stack operations and how subtree sizes could support repeated order-statistic queries if the BST is augmented.

### 9.6 Pattern Transfer

Binary Search Tree Iterator (173) uses the same incremental inorder visitation.

### 9.7 Memory Hook

Walk left, pop the next smallest, and stop at k.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(h+k).** At most k nodes are popped and the pending stack has O(h) nodes for tree height h. Each visited node is pushed once. Worst case O(n) for n nodes.

### 10.2 Space Complexity

**O(h) auxiliary.** The stack holds a path of pending nodes. **O(1) output.** Return one key.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(h+k) | At most k nodes are popped and the pending stack has O(h) nodes for tree height h. Each visited node is pushed once. Worst case O(n) for n nodes. |
| Auxiliary Space | O(h) | The stack holds a path of pending nodes. |
| Output Space | O(1) | Return one key. |

## 11. Quick Revision Notes

- Pattern: lazy iterative inorder.
- Stack pops define the rank.
- Valid k guarantees termination.
- Bounds: O(h+k) time and O(h) space.
- Hook: count the pops.
- Time O(h+k). Auxiliary space O(h).
- Walk left, pop the next smallest, and stop at k.

## 12. References

- [LeetCode 230 — Kth Smallest Element in a BST](https://leetcode.com/problems/kth-smallest-element-in-a-bst/description/)
