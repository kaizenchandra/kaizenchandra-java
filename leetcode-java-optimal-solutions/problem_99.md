# LeetCode 99 — Recover Binary Search Tree

## 1. Problem Statement

Exactly two values in a binary search tree have been swapped. Restore the original BST by swapping the misplaced values back, preserving the node structure. Return no value. Temporary traversal links are restored before the method returns.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 99 |
| Difficulty | Medium |
| Primary Pattern | Binary Search Tree |
| Supporting Patterns | Morris inorder, inversion detection |
| Data Structures | Node references |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/recover-binary-search-tree/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `[1,3,null,null,2]` | `[3,1,null,null,2]` | Swap values 1 and 3 in the original node positions. |
| `[3,1,4,null,null,2]` | `[2,1,4,null,null,3]` | Swap values 3 and 2. |

### Constraints

- There are 2 through 1000 nodes. Values may be any signed 32-bit integer. The input is guaranteed to be a BST with exactly two values exchanged.
- The follow-up asks for constant auxiliary space.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

A BST's inorder sequence is sorted. Swapping two entries creates one adjacent descent when the swapped positions are adjacent and two otherwise.

### 2.2 Pattern Recognition

Recovering misplaced ordered values calls for inspecting neighboring inorder visits. Morris traversal supports the space follow-up.

### 2.3 Optimal Strategy

Visit inorder using threads. On any descent prev.val > current.val, keep prev as the first misplaced node if unset and set the second misplaced node to current. Finish traversal to remove every thread before swapping the recorded values.

### 2.4 Why This Approach?

The first descent's left endpoint and the last descent's right endpoint identify both misplaced values in all cases. No inorder copy or recursion is required.

## 3. Interview Explanation

I would look at the inorder value sequence, which was sorted before the swap. A swapped larger value appears too early and causes the first drop. The smaller swapped value appears too late and is the right side of the last drop. If the swapped positions are adjacent, those are two sides of the same drop. I track the previous visited node and record these endpoints during the traversal. To meet the constant-space follow-up, I use Morris traversal, temporarily linking a left subtree's inorder predecessor back to its parent. I remove that link when I return and do not stop the traversal early. After the entire traversal, I swap the recorded values. This restores BST order in linear time with constant auxiliary space and no permanent link edits.

## 4. Step-by-Step Algorithm

1. Initialize current at the root and the previous and misplaced references to null.
2. When current has an unthreaded left subtree, create its return thread and move left without visiting.
3. Otherwise remove an existing return thread when present, and compare the current value with the previous visited value.
4. Set first on the first descent and update second on every descent. Advance through inorder until all nodes have been visited.
5. Swap the two recorded values.

## 5. Optimal Java Solution

```java
class Solution {
    public void recoverTree(TreeNode root) {
        TreeNode previous = null;
        TreeNode first = null;
        TreeNode second = null;
        TreeNode current = root;
        while (current != null) {
            if (current.left != null) {
                TreeNode predecessor = current.left;
                while (predecessor.right != null && predecessor.right != current) {
                    predecessor = predecessor.right;
                }
                if (predecessor.right == null) {
                    predecessor.right = current;
                    current = current.left;
                    continue;
                }
                predecessor.right = null;
            }

            if (previous != null && previous.val > current.val) {
                if (first == null) {
                    first = previous;
                }
                second = current;
            }
            previous = current;
            current = current.right;
        }

        int value = first.val;
        first.val = second.val;
        second.val = value;
    }
}
```

### Code Explanation

The same descent check runs for both visits without a left subtree and visits that just removed a thread. Comparisons use greater-than, avoiding subtraction overflow at the signed extremes.

## 6. Detailed Dry Run

### 6.1 Input

`root=[3,1,4,null,null,2]`. The inorder sequence is 1,3,2,4.

### 6.2 Initial State

Start at root 3 with no previous or recorded misplaced values.

```mermaid
flowchart LR
    A["Inorder: 1,3,2,4"] --> B["Descent from 3 to 2"]
    B --> C["Finish traversal and restore all threads"]
    C --> D["Swap 3 and 2"]
```

### 6.3 Execution Trace

| Inorder visit | Previous value | Descent? | Recorded first,second |
| --- | --- | --- | --- |
| 1 | None | No | Empty |
| 3 | 1 | No | Empty |
| 2 | 3 | Yes | 3,2 |
| 4 | 2 | No | 3,2 |

### 6.4 Final State and Output

Swap values 3 and 2. The tree is `[2,1,4,null,null,3]` with inorder 1,2,3,4.

## 7. Correctness Reasoning

Let the swapped positions in the original increasing order be i<j. If adjacent, the larger value at i and the smaller value at j form the unique descent. If separated, the larger value at i exceeds its next unchanged neighbor and the smaller value at j follows a larger unchanged neighbor. All adjacent comparisons away from these swapped positions remain in order, and the comparisons entering i or leaving j stay increasing. Thus first-left and last-right identify the swapped nodes exactly. Morris returns inorder and removes each temporary thread when its left subtree completes. The final swap restores the original values without changing structure.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Adjacent swapped values | `[3,1,4,null,null,2]` | `[2,1,4,null,null,3]` | One descent. |
| Separated values | Inorder [4,2,3,1] | Inorder [1,2,3,4] | First and last descent endpoints. |
| Two nodes at int extremes | Root Integer.MIN_VALUE, left Integer.MAX_VALUE | Root MAX, left MIN | Direct comparison. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

A BST with two misplaced keys is almost sorted in inorder, allowing adjacent descent detection.

### 9.2 Problem-Solving Mental Model

Identify the positions where the displaced high and displaced low values first violate order.

### 9.3 Key Insight to Remember

Keep the first descent's left node and the last descent's right node.

### 9.4 Common Mistakes and Pitfalls

Do not break after detecting a second descent because temporary threads must still be restored.

### 9.5 Interviewer Expectations

Prove both adjacency cases and explain the restoration discipline.

### 9.6 Pattern Transfer

Binary Tree Inorder Traversal (94) teaches the same threaded traversal independently of key recovery.

### 9.7 Memory Hook

Record first drop's left and last drop's right, then swap.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(n).** Traverse each of n nodes and inspect predecessor spines a bounded number of times, then swap two values.

### 10.2 Space Complexity

**O(1) auxiliary.** Use a fixed number of references and temporary predecessor threads. **O(1) output.** Restore the BST in place.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(n) | Traverse each of n nodes and inspect predecessor spines a bounded number of times, then swap two values. |
| Auxiliary Space | O(1) | Use a fixed number of references and temporary predecessor threads. |
| Output Space | O(1) | Restore the BST in place. |

## 11. Quick Revision Notes

- Pattern is Morris inorder plus adjacent descent endpoints.
- Complete the traversal before modifying node values.
- Time O(n). Auxiliary space O(1).
- Record first drop's left and last drop's right, then swap.

## 12. References

- [LeetCode 99 — Recover Binary Search Tree](https://leetcode.com/problems/recover-binary-search-tree/description/)
