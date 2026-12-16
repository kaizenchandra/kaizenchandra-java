# LeetCode 173 — Binary Search Tree Iterator

## 1. Problem Statement

Implement `BSTIterator(TreeNode root)`, `hasNext()`, and `next()`. The iterator starts before every element in the BST's inorder ordering. `hasNext` reports whether another element exists without moving, and `next` returns the next element and advances. Calls to next are valid. Preserve the tree.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 173 |
| Difficulty | Medium |
| Primary Pattern | Data Structure Design |
| Supporting Patterns | Lazy inorder traversal |
| Data Structures | ArrayDeque stack |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/binary-search-tree-iterator/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `root=[7,3,15,null,null,9,20]; next, next, hasNext, next` | `[3,7,true,9]` | Each next follows inorder. |
| `root=[0]; hasNext, next, hasNext` | `[true,0,false]` | One value can be consumed. |

### Constraints

- There are 1 through 100,000 nodes and values lie in `[0,1,000,000]`. The combined operation count is at most 100,000.
- The follow-up asks for O(h) memory and constant average operation time. The solution provides amortized constant next across traversal.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

In inorder, the leftmost pending node is always next. Keep the ancestors whose left portions are being processed, and only reach into right subtrees when their parent is consumed.

### 2.2 Pattern Recognition

An iterator asks for incremental results rather than one full listing. BST inorder semantics and the height memory bound point to a resumable iterative traversal.

### 2.3 Optimal Strategy

Push the initial left spine. For next, pop the top node, push the left spine of its right child, and return its value. The stack being nonempty answers hasNext.

### 2.4 Why This Approach?

This saves materializing an n-value traversal. A costly next that descends several links accounts for pushes that will never repeat.

## 3. Interview Explanation

I would implement the iterator as a paused inorder traversal. Initially I push the root and follow left children until I reach the end. The top of the stack is then the first node to visit. A call to next pops that node and prepares its right subtree by pushing that subtree's left spine. If it has no right child, the next pending ancestor is already on the stack. The important invariant is that the top is always the earliest unreturned node in inorder. So hasNext is just a nonempty check, and asking it twice does not move the iterator. Individual next calls can descend several levels, but each node is pushed and popped once overall. This gives amortized constant next time, constant hasNext time, and O(h) memory.

## 4. Step-by-Step Algorithm

1. Initialize the deque. Push the root and its successive left children.
2. For hasNext, test whether the deque contains a node.
3. For next, pop the next inorder node, push the left spine rooted at its right child, and return its value.

## 5. Optimal Java Solution

```java
import java.util.ArrayDeque;

class BSTIterator {
    private final ArrayDeque<TreeNode> pending = new ArrayDeque<>();

    public BSTIterator(TreeNode root) {
        pushLeft(root);
    }

    public int next() {
        TreeNode node = pending.pop();
        pushLeft(node.right);
        return node.val;
    }

    public boolean hasNext() {
        return !pending.isEmpty();
    }

    private void pushLeft(TreeNode node) {
        while (node != null) {
            pending.push(node);
            node = node.left;
        }
    }
}
```

### Code Explanation

`pushLeft` is the same preparation in both the constructor and next. The deque stores only actual nodes; it needs no numeric sentinel for the initial cursor.

## 6. Detailed Dry Run

### 6.1 Input

`root=[7,3,15,null,null,9,20]`.

### 6.2 Initial State

Push 7 and then 3, so the stack top-first is `[3,7]`.

```mermaid
flowchart LR
    A["Initial stack: 3, 7"] -->|"next returns 3"| B["Stack: 7"]
    B -->|"next returns 7"| C["Stack: 9, 15"]
    C -->|"next returns 9"| D["Stack: 15"]
```

### 6.3 Execution Trace

| Call | Popped | Spine pushed in order | Stack top first | Result |
| --- | --- | --- | --- | --- |
| next | 3 | None | [7] | 3 |
| next | 7 | 15,9 | [9,15] | 7 |
| hasNext | None | None | [9,15] | true |
| next | 9 | None | [15] | 9 |
| next | 15 | 20 | [20] | 15 |
| next | 20 | None | [] | 20 |
| hasNext | None | None | [] | false |

### 6.4 Final State and Output

The value sequence is `[3,7,9,15,20]` and the exhausted iterator has no next value.

## 7. Correctness Reasoning

Initialization places the leftmost node on top, first in inorder. After popping it, any remaining values from its subtree belong to its right subtree and come before all pending ancestors. Pushing the right subtree's left spine exposes its first node, or leaves the earliest ancestor on top when there is no right subtree. This preserves the invariant until no nodes remain.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Singleton | `[0], next, hasNext` | `[0,false]` | Exhaustion. |
| Repeated inquiry | `[2,1,3], hasNext, hasNext, next` | `[true,true,1]` | Query is idempotent. |
| Right chain | `[1,null,2,null,3], next × 3` | `[1,2,3]` | The next stack entry comes from the right. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Lazy sequential access and a memory bound smaller than an eager traversal.

### 9.2 Problem-Solving Mental Model

Ask what state a conventional inorder traversal would need if paused immediately before visiting a node.

### 9.3 Key Insight to Remember

Each node is put on the stack exactly as it becomes pending; the top always comes next in inorder.

### 9.4 Common Mistakes and Pitfalls

Push the entire left spine including the right child itself. Do not return the stack top without first consuming it.

### 9.5 Interviewer Expectations

Explain operation bounds individually and justify amortization by counting pushes and pops.

### 9.6 Pattern Transfer

Binary Tree Inorder Traversal (94) uses the same stack order but produces the full traversal in one call.

### 9.7 Memory Hook

Pop one node, then follow left from its right child.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**Constructor O(h), hasNext O(1), next amortized O(1).** For tree height h, initialization pushes the left spine. A single next can take O(h) by pushing a right subtree's left spine. Each node is pushed and popped once across complete traversal, for O(n) total constructor and next work and O(1) per hasNext.

### 10.2 Space Complexity

**O(h) auxiliary.** At most one pending node per level is on the stack. **O(1) output.** Each operation returns a single value or boolean.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | Constructor O(h), hasNext O(1), next amortized O(1) | For tree height h, initialization pushes the left spine. A single next can take O(h) by pushing a right subtree's left spine. Each node is pushed and popped once across complete traversal, for O(n) total constructor and next work and O(1) per hasNext. |
| Auxiliary Space | O(h) | At most one pending node per level is on the stack. |
| Output Space | O(1) | Each operation returns a single value or boolean. |

## 11. Quick Revision Notes

- Pattern: lazy inorder iterator.
- State: stack top is the next actual node.
- hasNext is O(1); next is amortized O(1).
- Auxiliary space O(h).
- Hook: pop, step right, push left.
- Time Constructor O(h), hasNext O(1), next amortized O(1). Auxiliary space O(h).
- Pop one node, then follow left from its right child.

## 12. References

- [LeetCode 173 — Binary Search Tree Iterator](https://leetcode.com/problems/binary-search-tree-iterator/description/)
