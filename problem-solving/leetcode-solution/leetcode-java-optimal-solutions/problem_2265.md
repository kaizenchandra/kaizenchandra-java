# LeetCode 2265 — Count Nodes Equal to Average of Subtree

## 1. Problem Statement

Count the nodes whose own value equals the floor of the mean of all values in their subtree, including the node itself and its descendants. Return the count without changing the tree.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 2265 |
| Difficulty | Medium |
| Primary Pattern | Depth-First Search |
| Supporting Patterns | Postorder, subtree aggregation |
| Data Structures | Recursion stack, packed pair, result counter |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/count-nodes-equal-to-average-of-subtree/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `[4,8,5,0,1,null,6]` | `5` | The nodes 0, 1, 6, 5, and 4 match. |
| `[1]` | `1` | A node with no descendants has its own value as its mean. |

### Constraints

- There are 1 through 1000 nodes. Values lie in `[0,1000]`, so sums fit in int and integer truncation gives floor.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

A subtree mean needs the sum and the number of values, both obtainable from the same two child aggregates.

### 2.2 Pattern Recognition

When a node's decision depends on all descendants and child subtrees can summarize themselves in constant state, process nodes after their children.

### 2.3 Optimal Strategy

Use postorder and return a packed pair containing subtree sum and count. Unpack both child results, add the node, then check the floored mean and increment a shared local counter when it matches.

### 2.4 Why This Approach?

Each subtree is summarized once. Packing two bounded components in one primitive avoids an object for each pair and preserves one pass.

## 3. Interview Explanation

I would process the tree in postorder. For each node I need two pieces of information from its children: the sum of their values and the number of nodes. Once I have those, I add the current value and one for the current node. I divide the new sum by the new count and compare the result with the node's value. Since values are nonnegative, Java integer division is the required floor. A null subtree contributes zero sum and zero count, which makes a leaf automatically match. I return the aggregate to the parent and keep a shared counter for matches. Each node contributes once. This uses linear time and a stack proportional to the tree height, with no separate table of subtree states.

## 4. Step-by-Step Algorithm

1. Create a local mutable match counter and call the postorder traversal on the root.
2. For null return a zero sum and a zero count.
3. Get the two child aggregates and unpack their sums and counts.
4. Add the current node, compare its value with sum divided by count, and increment the match counter when equal.
5. Pack and return the current subtree aggregate. Return the final match counter to the caller.

## 5. Optimal Java Solution

```java
class Solution {
    public int averageOfSubtree(TreeNode root) {
        int[] matches = new int[1];
        aggregate(root, matches);
        return matches[0];
    }

    private long aggregate(TreeNode node, int[] matches) {
        if (node == null) {
            return 0;
        }
        long left = aggregate(node.left, matches);
        long right = aggregate(node.right, matches);
        int sum = (int) (left >>> 32) + (int) (right >>> 32) + node.val;
        int count = (int) left + (int) right + 1;
        if (sum / count == node.val) {
            matches[0]++;
        }
        return ((long) sum << 32) | count;
    }
}
```

### Code Explanation

The high 32 bits carry sum and the low 32 bits carry count. Both components fit in signed int under the given limits. The match counter belongs to one invocation of the public method.

## 6. Detailed Dry Run

### 6.1 Input

`root=[4,8,5,0,1,null,6]`.

### 6.2 Initial State

The match counter is zero and absent subtrees return sum zero and count zero.

```mermaid
flowchart BT
    A["0: sum 0, count 1"] --> B["8: sum 9, count 3"]
    C["1: sum 1, count 1"] --> B
    D["6: sum 6, count 1"] --> E["5: sum 11, count 2"]
    B --> F["4: sum 24, count 6"]
    E --> F
```

### 6.3 Execution Trace

| Postorder node | Sum | Count | Floor mean | Matches so far |
| --- | --- | --- | --- | --- |
| 0 | 0 | 1 | 0 | 1 |
| 1 | 1 | 1 | 1 | 2 |
| 8 | 9 | 3 | 3 | 2 |
| 6 | 6 | 1 | 6 | 3 |
| 5 | 11 | 2 | 5 | 4 |
| 4 | 24 | 6 | 4 | 5 |

### 6.4 Final State and Output

Return 5.

## 7. Correctness Reasoning

The aggregate for a null subtree is correct. For an existing node, its descendants partition into left and right subtrees, so adding both correct aggregates and the node gives the exact sum and count. Its comparison therefore increments the answer precisely when required. Postorder reaches each node once, proving the total by structural induction.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| One zero | `[0]` | `1` | Zero average. |
| Floor matters | `[1,2]` | `2` | The root mean is floor(3/2)=1. |
| Root excluded | `[10,0]` | `1` | Only the leaf matches. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

An average requires sum and count, both associative over disjoint child subtrees.

### 9.2 Problem-Solving Mental Model

Decide which sufficient statistics a parent can use from its children without inspecting their nodes again.

### 9.3 Key Insight to Remember

Return two aggregates and test the node only once its full subtree has been summarized.

### 9.4 Common Mistakes and Pitfalls

Include the node itself, use floor semantics, and do not divide by the child count before merging.

### 9.5 Interviewer Expectations

Derive traversal order and discuss the bounds on sum, count, and stack height.

### 9.6 Pattern Transfer

Balanced Binary Tree (110) also evaluates a node after obtaining constant-size information from its child subtrees.

### 9.7 Memory Hook

Postorder returns sum and size, then compare the mean.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(n).** Each of n nodes contributes one addition, size computation, and average check after its descendants.

### 10.2 Space Complexity

**O(h) auxiliary.** Recursion uses a stack of depth h. Each frame and the shared counter use constant storage. **O(1) output.** Return the count of qualifying nodes.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(n) | Each of n nodes contributes one addition, size computation, and average check after its descendants. |
| Auxiliary Space | O(h) | Recursion uses a stack of depth h. Each frame and the shared counter use constant storage. |
| Output Space | O(1) | Return the count of qualifying nodes. |

## 11. Quick Revision Notes

- Pattern: postorder aggregation.
- Null gives zero sum and size; leaves always match.
- Use integer division because values are nonnegative.
- Bounds: O(n) time and O(h) space.
- Hook: aggregate both children, then check the parent.
- Time O(n). Auxiliary space O(h).
- Postorder returns sum and size, then compare the mean.

## 12. References

- [LeetCode 2265 — Count Nodes Equal to Average of Subtree](https://leetcode.com/problems/count-nodes-equal-to-average-of-subtree/description/)
