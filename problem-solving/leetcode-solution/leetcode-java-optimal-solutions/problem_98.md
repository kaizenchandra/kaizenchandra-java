# LeetCode 98 — Validate Binary Search Tree

## 1. Problem Statement

Determine whether a binary tree is a strict binary search tree. Every descendant in a node's left subtree must have a smaller value, and every descendant in its right subtree must have a larger value. The rule applies recursively and equality is invalid. The tree remains unchanged.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 98 |
| Difficulty | Medium |
| Primary Pattern | Binary Search Tree |
| Supporting Patterns | Iterative inorder traversal |
| Data Structures | Explicit stack of node references |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/validate-binary-search-tree/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `[2,1,3]` | true | Inorder values are 1,2,3. |
| `[5,1,7,null,null,4,8]` | false | The value 4 is in the right subtree of 5. |

### Constraints

- The tree has 1 through 10,000 nodes. Node values may be any signed 32-bit integer.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

Inorder visits all left descendants, then the node, then all right descendants. A strict BST is exactly a tree whose inorder sequence increases strictly.

### 2.2 Pattern Recognition

The ancestor-wide ordering rules rule out checking just immediate children. Inorder exposes every descendant constraint through one ordered sequence.

### 2.3 Optimal Strategy

Traverse iteratively using a stack. Compare each visited value with the previous inorder value, initialized below the entire int domain.

### 2.4 Why This Approach?

No list of values is needed. A stack avoids call-stack overflow on skewed trees and a long sentinel accepts the minimum int.

## 3. Interview Explanation

I’ll traverse the tree in left, node, right order. If the tree is a valid binary search tree, that traversal must produce a strictly increasing sequence: the complete left subtree comes before the root and the complete right subtree comes afterward. The reverse implication holds too, because if the sequence is increasing then all of those subtree values are on the correct side of this root and of each recursively visited root. I don’t need to save the sequence. I keep only the previous value and fail on a value that is smaller or equal. I’ll use an explicit stack for deep trees and a long sentinel so the minimum int works as the first value.

## 4. Step-by-Step Algorithm

1. Start with an empty stack and a previous value below all int values.
2. Push the current node and continue left until no node remains.
3. Pop the next inorder node and reject if its value is at most the previous value.
4. Save its value, then move into its right subtree. Return true if traversal finishes.

## 5. Optimal Java Solution

```java
import java.util.ArrayDeque;
import java.util.Deque;

class Solution {
    public boolean isValidBST(TreeNode root) {
        Deque<TreeNode> stack = new ArrayDeque<>();
        TreeNode node = root;
        long previous = Long.MIN_VALUE;
        while (node != null || !stack.isEmpty()) {
            while (node != null) {
                stack.push(node);
                node = node.left;
            }
            node = stack.pop();
            if (node.val <= previous) {
                return false;
            }
            previous = node.val;
            node = node.right;
        }
        return true;
    }
}
```

### Code Explanation

A widened previous value starts at Long.MIN_VALUE. This avoids using an ordinary legal tree value as a special sentinel.

## 6. Detailed Dry Run

### 6.1 Input

`root=[5,1,7,null,null,4,8]`.

### 6.2 Initial State

Current at 5, stack empty, previous Long.MIN_VALUE.

```mermaid
flowchart TD
    A["5"] -->|left| B["1"]
    A -->|right| C["7"]
    C -->|left| D["4, violates ancestor 5"]
    C -->|right| E["8"]
```

### 6.3 Execution Trace

| Descent or pop | Stack from bottom to top | Comparison |
| --- | --- | --- |
| Push 5, then 1 | [5,1] | — |
| Pop 1 | [5] | 1 is greater than sentinel. |
| Pop 5 | [] | 5 is greater than 1. |
| Push 7, then 4 | [7,4] | — |
| Pop 4 | [7] | 4 is below 5, reject. |

### 6.4 Final State and Output

Return false. The inorder violation exposes a node in the wrong ancestor range.

## 7. Correctness Reasoning

Inductively, matching strict subtree bounds implies the inorder sequence within each subtree rises strictly, and the root lies strictly between its left and right segments. Conversely, if the total inorder sequence is strictly increasing, then within every subtree all left descendants appear before its root and all right descendants appear after it, forcing the correct strict inequalities. The algorithm checks every adjacent pair in exactly this order, which is equivalent to testing strict increase.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Value equals minimum int | A single minimum int node | true | The sentinel is outside the domain. |
| Duplicate child | `[2,2,3]` | false | Strict comparison rejects equality. |
| Global violation | `[5,1,7,null,null,4,8]` | false | Immediate children alone would pass. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

The BST constraint includes entire subtrees and forbids equal keys.

### 9.2 Problem-Solving Mental Model

Look for a traversal order that would linearize all required inequalities.

### 9.3 Key Insight to Remember

Strict inorder order certifies subtree bounds for every node at once.

### 9.4 Common Mistakes and Pitfalls

A sentinel equal to Integer.MIN_VALUE would reject that legal first value. Comparing a node only with its parent misses deeper violations.

### 9.5 Interviewer Expectations

Prove the ordering equivalence in both directions and account for stack height.

### 9.6 Pattern Transfer

LeetCode 173 — Binary Search Tree Iterator relies on inorder traversal exposing keys in sorted order.

### 9.7 Memory Hook

Inorder must rise at every visit.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(n) worst case.** Push, pop, and compare each of n nodes at most once.

### 10.2 Space Complexity

**O(h) auxiliary.** The stack holds a path of at most tree height h. **O(1) output.** Return one boolean.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(n) worst case | Push, pop, and compare each of n nodes at most once. |
| Auxiliary Space | O(h) | The stack holds a path of at most tree height h. |
| Output Space | O(1) | Return one boolean. |

## 11. Quick Revision Notes

- Pattern — iterative inorder verification.
- Invariant — every checked adjacent inorder pair was strictly increasing.
- Boundary — minimum and maximum int values are legal.
- Pitfall — equality must fail.
- Time O(n) worst case. Auxiliary space O(h).
- Inorder must rise at every visit.

## 12. References

- [LeetCode 98 — Validate Binary Search Tree](https://leetcode.com/problems/validate-binary-search-tree/description/)
