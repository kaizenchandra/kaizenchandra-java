# LeetCode 1373 — Maximum Sum BST in Binary Tree

## 1. Problem Statement

Find the largest sum of any subtree of the given binary tree that is a valid BST. The subtree includes every descendant of its chosen root. All keys in a left subtree must be strictly smaller and all keys in a right subtree strictly larger. The empty BST contributes zero, so a negative sum never has to be selected. The tree stays unchanged.

### Problem Information

| Attribute | Details |
| --- | --- |
| LeetCode Number | 1373 |
| Difficulty | Hard |
| Primary Pattern | Tree Dynamic Programming |
| Supporting Patterns | Postorder, subtree validity |
| Data Structures | Explicit DFS frames and bounded summaries |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/maximum-sum-bst-in-binary-tree/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| [4,3,null,1,2] | 2 | The descendants of 3 violate its strict ordering, and 2 is the largest valid leaf. |
| [-4,-2,-5] | 0 | An empty BST beats all negative valid sums. |

### Constraints

- 1 ≤ node count ≤ 40,000. Node values lie in [−40,000,40,000], and duplicates are allowed in the input tree.
- The sum of any subtree has magnitude at most 1,600,000,000. An iterative traversal supports a path as deep as the node count.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

To certify a BST at one node, each child must be a BST and its extreme key must fall on the correct side of the parent. Child sums then determine the total immediately.

### 2.2 Pattern Recognition

The constraint concerns full subtrees and compares the parent with every descendant. Postorder can represent each child by validity, minimum, maximum, and sum.

### 2.3 Optimal Strategy

Process the input in iterative postorder using frames with two child summaries. Empty children are valid with neutral bounds and zero sum. If either child is invalid or its extremum violates the parent, propagate invalidity. Otherwise compute the subtree summary and update the global maximum.

### 2.4 Why This Approach?

Each child summary retains exactly what its parent needs, and invalid subtrees still let valid descendants compete when those descendants are finalized.

## 3. Interview Explanation

I would evaluate the tree from the leaves upward. For a subtree I need to know whether it is a BST and, if it is, its smallest key, largest key, and sum. At a parent, both child subtrees must already be valid. Then the largest left key must be less than the parent and the smallest right key must be greater. If either test fails, the full subtree is invalid, but valid descendants have already been considered. If both pass, I can combine the extremes and sum and update the best value. I start the best at zero because choosing the empty BST is allowed. I use explicit traversal frames so a long chain does not overflow Java's call stack.

## 4. Step-by-Step Algorithm

1. Push a frame for the root with two empty child summaries.
2. For each active frame, descend to its unvisited left and right children before finalizing it.
3. On finalization, test both child summaries and the two strict bounds.
4. For a valid subtree, compute its minimum, maximum, and sum and update the global maximum. Otherwise return an invalid summary sentinel.
5. Pass the completed summary to the waiting parent on the appropriate side. Return the maximum after popping the root.

## 5. Optimal Java Solution

```java
import java.util.ArrayDeque;

class Solution {
    private record Summary(int minimum, int maximum, int sum) {}

    private static final Summary EMPTY = new Summary(Integer.MAX_VALUE, Integer.MIN_VALUE, 0);

    private static final class Frame {
        private final TreeNode node;
        private int phase;
        private Summary left = EMPTY;
        private Summary right = EMPTY;

        private Frame(TreeNode node) {
            this.node = node;
        }
    }

    public int maxSumBST(TreeNode root) {
        ArrayDeque<Frame> stack = new ArrayDeque<>();
        stack.push(new Frame(root));
        int best = 0;
        while (!stack.isEmpty()) {
            Frame frame = stack.peek();
            TreeNode node = frame.node;
            if (frame.phase == 0) {
                frame.phase = 1;
                if (node.left != null) {
                    stack.push(new Frame(node.left));
                }
            } else if (frame.phase == 1) {
                frame.phase = 2;
                if (node.right != null) {
                    stack.push(new Frame(node.right));
                }
            } else {
                Summary result = null;
                if (frame.left != null && frame.right != null
                        && frame.left.maximum() < node.val && node.val < frame.right.minimum()) {
                    int sum = frame.left.sum() + node.val + frame.right.sum();
                    result = new Summary(Math.min(frame.left.minimum(), node.val),
                            Math.max(frame.right.maximum(), node.val), sum);
                    best = Math.max(best, sum);
                }
                stack.pop();
                if (!stack.isEmpty()) {
                    Frame parent = stack.peek();
                    if (parent.phase == 1) {
                        parent.left = result;
                    } else {
                        parent.right = result;
                    }
                }
            }
        }
        return best;
    }
}
```

### Code Explanation

A null summary represents an invalid nonempty subtree, while EMPTY is a valid null link. Frame phase both controls traversal and identifies which child just reported to the parent.

## 6. Detailed Dry Run

### 6.1 Input

root = [5,2,7,1,6,4,8].

### 6.2 Initial State

The maximum is zero and only the frame for node 5 is present. Empty child bounds use +∞ for minimum and −∞ for maximum.

```mermaid
flowchart TD
    A["5: invalid"] --> B["2: valid, max 6"]
    A --> C["7: valid, sum 19"]
    B --> D["1"]
    B --> E["6"]
    C --> F["4"]
    C --> G["8"]
```

### 6.3 Execution Trace

| Node finalized | Child evidence | Returned (min,max,sum) | Maximum |
| --- | --- | --- | --- |
| 1 | Two empty children | (1,1,1) | 1 |
| 6 | Two empty children | (6,6,6) | 6 |
| 2 | 1<2<6 | (1,6,9) | 9 |
| 4 | Two empty children | (4,4,4) | 9 |
| 8 | Two empty children | (8,8,8) | 9 |
| 7 | 4<7<8 | (4,8,19) | 19 |
| 5 | Left maximum 6 violates bound | Invalid | 19 |

### 6.4 Final State and Output

Return 19 for the BST rooted at 7. A valid child can be optimal even when the full tree fails.

## 7. Correctness Reasoning

Assume child summaries correctly classify their complete subtrees. A parent is a BST precisely when both children are valid and their extreme keys satisfy the strict separating bounds. In the valid case, the reported sum includes all three disjoint parts and its reported minimum and maximum are the extremes of those parts. The empty summary provides the inductive base. Postorder finalizes every node after its children, so the classification and sums are correct for each possible root. The maximum, initialized to the empty BST's sum, includes all valid choices.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| All negative | [-4,-2,-5] | 0 | Empty choice dominates. |
| Duplicate root and child | [2,2] | 2 | Equality prevents the whole tree from qualifying. |
| Valid tree | [2,1,3] | 6 | The entire tree is chosen. |
| Deep bound violation | [5,2,7,1,6,4,8] | 19 | Immediate child keys alone would miss the violation. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Look for strict ordering throughout whole subtrees and an objective to maximize over every possible root.

### 9.2 Problem-Solving Mental Model

Summarize each full subtree so a parent can verify every descendant through two extreme values.

### 9.3 Key Insight to Remember

Child validity must travel with its extrema because legitimate-looking root values can hide a violation deeper down.

### 9.4 Common Mistakes and Pitfalls

Distinguish invalid and empty summaries, use strict keys, and start the maximum at zero.

### 9.5 Interviewer Expectations

Derive the four-field summary and justify an iterative traversal under the depth bound.

### 9.6 Pattern Transfer

Similar postorder summaries can find the largest height, size, or score among subtrees satisfying a structural invariant.

### 9.7 Memory Hook

Certify each whole subtree with validity, bounds, and sum.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**Θ(n).** Enter and finalize each of the n nodes once, combining constant-size child summaries.

### 10.2 Space Complexity

**O(h) auxiliary.** At most h DFS frames and their child summaries are live, where h is the tree height. **O(1) output.** Return the largest BST subtree sum as int.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
| --- | --- | --- |
| Time Complexity | Θ(n) | Enter and finalize each of the n nodes once, combining constant-size child summaries. |
| Auxiliary Space | O(h) | At most h DFS frames and their child summaries are live, where h is the tree height. |
| Output Space | O(1) | Return the largest BST subtree sum as int. |

## 11. Quick Revision Notes

- Pattern: iterative postorder BST verification.
- Each valid child reports minimum, maximum, and sum.
- The empty BST sets the lower bound for the answer.
- Θ(n) time, O(h) auxiliary space.
- Certify each whole subtree with validity, bounds, and sum.

## 12. References

- [LeetCode 1373 — Maximum Sum BST in Binary Tree](https://leetcode.com/problems/maximum-sum-bst-in-binary-tree/description/)
