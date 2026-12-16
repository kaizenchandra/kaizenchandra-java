# LeetCode 653 — Two Sum IV - Input is a BST

## 1. Problem Statement

Return true when two distinct nodes of a supplied binary search tree have values whose sum is target k. Return false otherwise. The tree is left unchanged.

### Problem Information

| Attribute | Details |
| --- | --- |
| LeetCode Number | 653 |
| Difficulty | Easy |
| Primary Pattern | Two Pointers |
| Supporting Patterns | BST traversals, lazy iterators |
| Data Structures | Two ArrayDeque stacks |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/two-sum-iv-input-is-a-bst/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| root = [5,3,6,2,4,null,7], k = 9 | true | The values 2 and 7 sum to 9. |
| root = [5,3,6,2,4,null,7], k = 28 | false | Even the largest two values fall short. |

### Constraints

- 1 ≤ node count ≤ 10,000, −10,000 ≤ Node.val ≤ 10,000, and −100,000 ≤ k ≤ 100,000.
- The input is a valid BST. A sum of two valid node values fits in int. The tree can be skewed.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

Inorder traversal gives sorted values and reverse inorder supplies them backward. These two sequences can act as opposing pointers without materializing a sorted array.

### 2.2 Pattern Recognition

The target is a pair sum and the input is ordered by BST structure. Use standard sorted two-sum logic with traversals that generate the next extreme lazily.

### 2.3 Optimal Strategy

Maintain one cursor that walks ascending and another descending. Compare the sum at their current nodes. Advance the low cursor for a sum below k and the high cursor for a sum above k. Stop when both refer to the same node.

### 2.4 Why This Approach?

Two extreme values determine which endpoint cannot form a solution with any remaining partner. The traversal stacks store only the next path needed for movement.

## 3. Interview Explanation

I would treat the BST as an implicit sorted sequence. An inorder iterator gives me the smallest remaining node, and a reverse inorder iterator gives me the largest remaining node. I compare their sum with the target. If it is too small, the low node cannot work with any current partner because even the high node gives too small a sum. So I advance the low iterator. If the sum is too large, I discard the high node by the symmetric argument. I compare node references to stop when the two iterators meet, since I cannot use the same node twice. Each iterator uses a stack of height at most the tree height. This retains the linear worst-case time of sorted two-sum without materializing every value.

## 4. Step-by-Step Algorithm

1. Initialize the low stack with the root's left spine and the high stack with the root's right spine.
2. While the stack tops are different nodes, compute their sum and return true on equality.
3. If the sum is below target, pop the low node and push the left spine of its right child.
4. If the sum is above target, pop the high node and push the right spine of its left child.
5. Return false when both stack tops identify the same node.

## 5. Optimal Java Solution

```java
import java.util.ArrayDeque;

class Solution {
    public boolean findTarget(TreeNode root, int k) {
        ArrayDeque<TreeNode> low = new ArrayDeque<>();
        ArrayDeque<TreeNode> high = new ArrayDeque<>();
        pushSpine(root, low, true);
        pushSpine(root, high, false);
        while (low.peek() != high.peek()) {
            int sum = low.peek().val + high.peek().val;
            if (sum == k) {
                return true;
            }
            if (sum < k) {
                pushSpine(low.pop().right, low, true);
            } else {
                pushSpine(high.pop().left, high, false);
            }
        }
        return false;
    }

    private void pushSpine(TreeNode node, ArrayDeque<TreeNode> stack, boolean ascending) {
        while (node != null) {
            stack.push(node);
            node = ascending ? node.left : node.right;
        }
    }
}
```

### Code Explanation

The shared spine helper follows the direction of the requested iterator. The popped node's opposite-side child provides the next unvisited subtree. Node identity, rather than its numeric value, enforces use of two distinct nodes.

## 6. Detailed Dry Run

### 6.1 Input

root = [5,3,6,2,4,null,7], k = 10.

### 6.2 Initial State

Low stack top-first is [2,3,5] and high stack is [7,6,5].

```mermaid
flowchart LR
    L["Low cursor: 2 → 3"] --> I["Inorder values: 2, 3, 4, 5, 6, 7"]
    H["High cursor stays at 7"] --> I
    I --> S["3 + 7 = 10"]
```

### 6.3 Execution Trace

| Low | High | Sum | Decision |
| --- | --- | --- | --- |
| 2 | 7 | 9 | Pop low and move to 3 |
| 3 | 7 | 10 | Return true |

### 6.4 Final State and Output

Return true for the pair of nodes valued 3 and 7.

## 7. Correctness Reasoning

The low stack produces the inorder sequence and the high stack produces the reverse inorder sequence. Together they delimit a contiguous range of candidates in sorted order. If their sum is too small, any pairing with the current low node inside the range is too small, so removing it preserves all possible solutions. The high-node case is symmetric. Each iteration moves one end inward by one position, so the ends meet before they cross. At that point fewer than two possible nodes remain. This establishes correctness and prevents using the same node twice.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Single node | [5], k = 10 | false | Cannot pair node with itself. |
| Two nodes | [5,3], k = 8 | true | Both extremes form the pair. |
| Skewed | [1,null,2,null,3], k = 4 | true | Iterators handle a chain without recursion. |
| Too high | [5,3,6,2,4,null,7], k = 28 | false | Shrink from the low end until meeting. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Look for pair sums and a structure that provides ordered traversal without sorting.

### 9.2 Problem-Solving Mental Model

Simulate two pointers over inorder positions while retaining only the deferred ancestors needed to advance.

### 9.3 Key Insight to Remember

The BST supplies a sorted array's ordering through two lazy traversals.

### 9.4 Common Mistakes and Pitfalls

Advance just the appropriate iterator and use node identity to stop. Do not modify tree links.

### 9.5 Interviewer Expectations

Explain the elimination rule and include stack height in the space bound.

### 9.6 Pattern Transfer

Opposing streaming iterators work for other ordered tree comparisons that can discard one extreme at a time.

### 9.7 Memory Hook

Walk the BST from both ends until the nodes meet.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(n) worst case.** Each monotone cursor pushes and pops any of the n nodes at most once.

### 10.2 Space Complexity

**O(h) auxiliary.** Both search stacks are bounded by the height h, including on a skewed tree. **O(1) output.** Return whether two distinct nodes sum to k.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
| --- | --- | --- |
| Time Complexity | O(n) worst case | Each monotone cursor pushes and pops any of the n nodes at most once. |
| Auxiliary Space | O(h) | Both search stacks are bounded by the height h, including on a skewed tree. |
| Output Space | O(1) | Return whether two distinct nodes sum to k. |

## 11. Quick Revision Notes

- Pattern: sorted two-sum via opposite inorder iterators.
- Discard low when too small and high when too large.
- Stop on identical node references.
- O(n) worst case time, O(h) auxiliary space.
- Walk the BST from both ends until the nodes meet.

## 12. References

- [LeetCode 653 — Two Sum IV - Input is a BST](https://leetcode.com/problems/two-sum-iv-input-is-a-bst/description/)
