# LeetCode 112 — Path Sum

## 1. Problem Statement

Given a binary tree and target sum, return whether some path from the root all the way to a leaf has that sum. A leaf has neither child. The path must start at root and cannot stop at an internal node. Preserve the tree.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 112 |
| Difficulty | Easy |
| Primary Pattern | Depth-First Search |
| Supporting Patterns | Root-to-leaf path state |
| Data Structures | Deque of node and remaining sum |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/path-sum/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `root=[5,4,8,11,null,13,4,7,2,null,null,null,1], target=22` | `true` | 5→4→11→2 totals 22. |
| `root=[], target=0` | `false` | There is no leaf path. |

### Constraints

- There are 0 through 5000 nodes. Node values and targetSum are between −1000 and 1000.
- Path totals and remaining budgets fit int.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

A frame needs only the target remaining after the already processed ancestors. A leaf succeeds if subtracting its value leaves zero.

### 2.2 Pattern Recognition

The problem asks for existence over root-to-leaf paths. DFS can stop on the first qualifying leaf and an explicit stack handles deep skew.

### 2.3 Optimal Strategy

Push root with the initial target. For each popped frame subtract its node value, test a leaf and otherwise enqueue child frames with the new remainder.

### 2.4 Why This Approach?

The scalar remainder summarizes all relevant numeric information. Negative values are handled naturally because no sign-based pruning is used.

## 3. Interview Explanation

I would do a depth-first traversal and carry how much of the target is still needed. The root starts with the full target. When I visit a node, I subtract its value. If the node is a leaf, the path succeeds exactly when the result is zero. If the node has children, I pass the new remaining value to each child, even when it is negative or zero, because later values can change it. An internal node matching the target does not finish a root-to-leaf path. I use an explicit stack because the tree could be a chain thousands of nodes deep. Each node is visited at most once, so time is linear and stack space is proportional to height.

## 4. Step-by-Step Algorithm

1. Return false for a null root and otherwise push a root frame containing targetSum.
2. Pop the next frame and subtract its node value from the frame's remainder.
3. If both children are null and the remainder is zero, return true.
4. Push non-null right then left children with the updated remainder.
5. Return false when no frames remain.

## 5. Optimal Java Solution

```java
import java.util.ArrayDeque;

class Solution {
    private record Frame(TreeNode node, int remaining) {}

    public boolean hasPathSum(TreeNode root, int targetSum) {
        if (root == null) {
            return false;
        }
        ArrayDeque<Frame> stack = new ArrayDeque<>();
        stack.push(new Frame(root, targetSum));
        while (!stack.isEmpty()) {
            Frame frame = stack.pop();
            TreeNode node = frame.node;
            int next = frame.remaining - node.val;
            if (node.left == null && node.right == null && next == 0) {
                return true;
            }
            if (node.right != null) {
                stack.push(new Frame(node.right, next));
            }
            if (node.left != null) {
                stack.push(new Frame(node.left, next));
            }
        }
        return false;
    }
}
```

### Code Explanation

The record carries the remainder before including its node. Right is pushed first so an available left branch is visited first.

## 6. Detailed Dry Run

### 6.1 Input

`root=[5,4,8,11,null], target=20`.

### 6.2 Initial State

A frame for node 5 with remainder 20 is pending.

```mermaid
flowchart TD
    A["5: remaining 15"] --> B["4: remaining 11"]
    A --> C["8: alternate leaf"]
    B --> D["11: remaining 0 at leaf"]
```

### 6.3 Execution Trace

| Visited value | Incoming remainder | Remaining after subtract | Action |
| --- | --- | --- | --- |
| 5 | 20 | 15 | Push right 8 and left 4 |
| 4 | 15 | 11 | Push left child 11 |
| 11 | 11 | 0 | Leaf matches, return |

### 6.4 Final State and Output

Return true via 5→4→11.

## 7. Correctness Reasoning

The initial frame's remainder is the target minus the empty ancestor sum. For every child frame, subtracting the parent value gives target minus exactly its ancestors. Therefore a leaf test compares the actual root-to-leaf path sum with the target. DFS schedules every existing child unless a witness is found, so failure after exhaustion excludes all paths.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| No tree | `[],0` | `false` | Empty is not a valid path. |
| Internal match only | `[1,2],1` | `false` | Must finish at a leaf. |
| Negative correction | `[5,-4],1` | `true` | A negative remainder can become zero. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

An exact root-to-leaf total can travel with each DFS state.

### 9.2 Problem-Solving Mental Model

Track the needed amount rather than storing and resumming the path.

### 9.3 Key Insight to Remember

Check zero remainder only when both child pointers are null.

### 9.4 Common Mistakes and Pitfalls

Do not prune by remainder sign, and do not accept null as a leaf path.

### 9.5 Interviewer Expectations

Prove the frame's remainder invariant and handle skew without recursion.

### 9.6 Pattern Transfer

Path Sum II (113) finds the same type of paths but returns all witnesses.

### 9.7 Memory Hook

Subtract while descending, accept zero at a leaf.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(n) worst case.** Inspect at most every one of n nodes once and stop early upon a valid leaf.

### 10.2 Space Complexity

**O(h) auxiliary.** The stack holds at most one deferred branch per level of height h. **O(1) output.** Return a boolean.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(n) worst case | Inspect at most every one of n nodes once and stop early upon a valid leaf. |
| Auxiliary Space | O(h) | The stack holds at most one deferred branch per level of height h. |
| Output Space | O(1) | Return a boolean. |

## 11. Quick Revision Notes

- Pattern is iterative DFS with remaining sum.
- Negative node values make sign pruning unsound.
- Time O(n) worst case. Auxiliary space O(h).
- Subtract while descending, accept zero at a leaf.

## 12. References

- [LeetCode 112 — Path Sum](https://leetcode.com/problems/path-sum/description/)
