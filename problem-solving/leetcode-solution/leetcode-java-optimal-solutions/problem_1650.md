# LeetCode 1650 — Lowest Common Ancestor of a Binary Tree III

## 1. Problem Statement

Two distinct nodes p and q belong to the same binary tree. Each supplied Node includes a parent link, which is null at the root. Return their lowest common ancestor, treating every node as an ancestor of itself. Compare node identity and leave all links unchanged.

### Problem Information

| Attribute | Details |
| --- | --- |
| LeetCode Number | 1650 |
| Difficulty | Medium |
| Primary Pattern | Two Pointers |
| Supporting Patterns | Parent chains, list intersection |
| Data Structures | Two Node references |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/lowest-common-ancestor-of-a-binary-tree-iii/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| Tree [3,5,1,6,2,0,8,null,null,7,4], p=7, q=6 | 5 | The parent chains first meet at node 5. |
| Tree [3,5,1,6,2], p=5, q=2 | 5 | One input is already an ancestor of the other. |

### Constraints

The official contract is premium-restricted. The bounds below are reported by the public technical reference and could not be checked directly on LeetCode. [LeetCode Wiki #1650](https://leetcode.doocs.org/en/lc/1650/)

- The public reference reports 2 to 100,000 nodes and distinct values in [−1,000,000,000,1,000,000,000].
- p and q are distinct nodes of the same tree. The implementation uses parent pointers from LeetCode's Node type.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

Parent chains behave like singly linked lists sharing a suffix. The first shared node along that suffix is the lowest common ancestor. Switching each pointer to the other's start at the end cancels the unequal prefix lengths.

### 2.2 Pattern Recognition

The tree has upward navigation and the input gives two nodes directly. This makes the problem a linked-chain intersection rather than a full tree search.

### 2.3 Optimal Strategy

Start one pointer at each node. Advance a nonnull pointer to its parent. Whenever it reaches null, restart it from the other starting node. Stop when the pointers refer to the same node.

### 2.4 Why This Approach?

After the switches, each pointer has traversed the two private prefixes in opposite orders, aligning them at the first shared node. No visited set or recursive frames are needed.

## 3. Interview Explanation

I would follow the parent links instead of searching down from the root. From each input node, those links form a chain to the root. The chains share a suffix, and the first node in that suffix is the lowest common ancestor. I start one pointer on each chain and advance them together. When a pointer reaches null above the root, I restart it at the other input node. The switches compensate for the difference in starting depth, because both pointers traverse the two private prefixes in opposite orders before returning to the shared suffix. I compare node references, not values. The pointers either meet before switching or meet at the first common node afterward. The time is linear in the two parent-chain lengths.

## 4. Step-by-Step Algorithm

1. Initialize first to p and second to q.
2. Until the references agree, advance first to its parent or reset it to q when it is null.
3. Advance second to its parent or reset it to p when it is null.
4. Return the matching node reference.

## 5. Optimal Java Solution

```java
class Solution {
    public Node lowestCommonAncestor(Node p, Node q) {
        Node first = p;
        Node second = q;
        while (first != second) {
            first = first == null ? q : first.parent;
            second = second == null ? p : second.parent;
        }
        return first;
    }
}
```

### Code Explanation

Each null pointer represents the end of an upward chain, not a tree node. Reusing the original p and q references for switching avoids modifying the inputs.

## 6. Detailed Dry Run

### 6.1 Input

p=7 with chain 7→2→5→3, and q=6 with chain 6→5→3.

### 6.2 Initial State

The two pointers are at 7 and 6.

```mermaid
flowchart LR
    A["7"] --> B["2"] --> C["5: lowest common ancestor"] --> D["3: root"]
    E["6"] --> C
```

### 6.3 Execution Trace

| Iteration | First | Second | Observation |
| --- | --- | --- | --- |
| 0 | 7 | 6 | Distinct starts |
| 1 | 2 | 5 | Advance both |
| 2 | 5 | 3 | Advance both |
| 3 | 3 | null | Second chain exhausted |
| 4 | null | 7 | Second starts at p |
| 5 | 6 | 2 | First starts at q |
| 6 | 5 | 5 | Same node |

### 6.4 Final State and Output

Return the existing node 5, the first member of the shared ancestor suffix.

## 7. Correctness Reasoning

Let the private prefixes before the common suffix have lengths a and b, and let the common suffix contain c nodes. If a=b, simultaneous traversal reaches its first node together. If a differs from b, the distance walked by each pointer before reaching the first common node after a switch is a+b+c+1 transitions: its original chain, one transition from null to the other start, and the other private prefix. Thus the pointers reach that common node together. A meeting cannot occur at a private node before this point since the chains' private prefixes are disjoint and each pointer reaches the other's private prefix only after finishing its original chain. The meeting node is therefore the lowest common ancestor.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Parent and child | p=5, q=2 in [3,5,1,6,2] | node 5 | Self-ancestry is allowed. |
| Sibling nodes | p=6, q=2 under node 5 | node 5 | Equal private prefix lengths. |
| Unequal depths | p=7, q=6 in the dry-run tree | node 5 | Switches align the two pointers. |
| Opposite root branches | p=5, q=1 under node 3 | node 3 | Root can be the lowest shared node. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Look for parent links and a shared suffix of ancestor chains.

### 9.2 Problem-Solving Mental Model

Turn the problem into intersection of upward chains and equalize distances by walking both private prefixes.

### 9.3 Key Insight to Remember

The lowest common ancestor is the first common node of both upward paths.

### 9.4 Common Mistakes and Pitfalls

Compare reference identity, reset to the other initial node, and keep the null transition before resetting.

### 9.5 Interviewer Expectations

Explain how switching compensates for unequal depth and prove the first shared node is the one returned.

### 9.6 Pattern Transfer

This is the same chain-switching method used for first intersection of two singly linked lists.

### 9.7 Memory Hook

Switch parent chains at null to align the paths.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(dₚ+d_q+1).** Each pointer traverses at most the two parent chains whose start depths are dₚ and d_q.

### 10.2 Space Complexity

**O(1) auxiliary.** Keep only the current pointer on each chain. **O(1) output.** Return a reference to the existing lowest common ancestor.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
| --- | --- | --- |
| Time Complexity | O(dₚ+d_q+1) | Each pointer traverses at most the two parent chains whose start depths are dₚ and d_q. |
| Auxiliary Space | O(1) | Keep only the current pointer on each chain. |
| Output Space | O(1) | Return a reference to the existing lowest common ancestor. |

## 11. Quick Revision Notes

- Pattern: linked-chain intersection via parent pointers.
- Compare actual references.
- The shared suffix begins at the answer.
- O(dₚ+d_q+1) time, O(1) auxiliary space.
- Switch parent chains at null to align the paths.

## 12. References

- [LeetCode 1650 — Lowest Common Ancestor of a Binary Tree III (premium)](https://leetcode.com/problems/lowest-common-ancestor-of-a-binary-tree-iii/description/)
- [LeetCode Wiki #1650 — public contract and Java signature](https://leetcode.doocs.org/en/lc/1650/)
- [AlgoMonster #1650 — parent-pointer contract](https://algo.monster/liteproblems/1650)
