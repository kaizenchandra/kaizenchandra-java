# LeetCode 865 — Smallest Subtree with all the Deepest Nodes

## 1. Problem Statement

Find the smallest rooted subtree containing every node at the maximum depth of the whole binary tree. Return that subtree's root. If only one node has the greatest depth, return that node. Reuse the input nodes without changing their links.

### Problem Information

| Attribute | Details |
| --- | --- |
| LeetCode Number | 865 |
| Difficulty | Medium |
| Primary Pattern | Tree Dynamic Programming |
| Supporting Patterns | Postorder, lowest common ancestor |
| Data Structures | Recursive stack and subtree summaries |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/smallest-subtree-with-all-the-deepest-nodes/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| [3,5,1,6,2,0,8,null,null,7,4] | [2,7,4] | Nodes 7 and 4 are deepest and their lowest common ancestor is 2. |
| [0,1,3,null,2] | [2] | The only deepest node is its own smallest covering subtree. |

### Constraints

- 1 ≤ node count ≤ 500, and node values are distinct integers in [0,500].
- Depth can be computed from structure alone. Node values do not affect the result.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

The desired root is the lowest common ancestor of the deepest leaves. A subtree can report both its height and the root that covers its own deepest leaves.

### 2.2 Pattern Recognition

The task combines deepest descendants from different branches and selects their smallest common container. Postorder lets the parent compare both branch depths before making that choice.

### 2.3 Optimal Strategy

Use height zero and candidate null for an empty subtree. If one child is taller, propagate its candidate and increase the height by one. If the heights tie, select the current node and return the common height plus one.

### 2.4 Why This Approach?

A shorter branch cannot contain a deepest descendant of the current subtree. Equal nonzero heights mean both branches contribute, so the current node is the lowest root that covers them.

## 3. Interview Explanation

I would interpret the answer as the lowest common ancestor of the deepest leaves. I can find it in one postorder traversal by returning two pieces of information from each subtree: its height and the node covering all leaves at that height. At an empty child I return height zero. At a real node I compare the two child heights. If one is larger, every deepest descendant is in that child, so I reuse its candidate. If both heights are equal, the deepest nodes either lie on both sides or the current node is itself a leaf. In either case I select the current node. I add one to the larger child height before returning. This visits each node once and uses stack space proportional to the height.

## 4. Step-by-Step Algorithm

1. Return height zero and no candidate at a null link.
2. Recursively obtain summaries for both children.
3. Choose the taller child's candidate when heights differ, or the current node when they tie.
4. Return the chosen node with one plus the larger child height.
5. Return the root summary's candidate.

## 5. Optimal Java Solution

```java
class Solution {
    private record Summary(int height, TreeNode candidate) {}

    private static final Summary EMPTY = new Summary(0, null);

    public TreeNode subtreeWithAllDeepest(TreeNode root) {
        return summarize(root).candidate();
    }

    private Summary summarize(TreeNode node) {
        if (node == null) {
            return EMPTY;
        }
        Summary left = summarize(node.left);
        Summary right = summarize(node.right);
        if (left.height() > right.height()) {
            return new Summary(left.height() + 1, left.candidate());
        }
        if (right.height() > left.height()) {
            return new Summary(right.height() + 1, right.candidate());
        }
        return new Summary(left.height() + 1, node);
    }
}
```

### Code Explanation

The record combines exactly the two facts the parent needs. A shared empty summary avoids creating a new tuple for every null link.

## 6. Detailed Dry Run

### 6.1 Input

root = [1,2,3,4,5].

### 6.2 Initial State

The root has children 2 and 3. Node 2 has leaves 4 and 5. Null links report (0,null).

```mermaid
flowchart TD
    A["1: inherits candidate 2"] --> B["2: equal heights, choose 2"]
    A --> C["3: height 1"]
    B --> D["4: deepest"]
    B --> E["5: deepest"]
```

### 6.3 Execution Trace

| Node completed | Left height | Right height | Returned (height,candidate) |
| --- | --- | --- | --- |
| 4 | 0 | 0 | (1,4) |
| 5 | 0 | 0 | (1,5) |
| 2 | 1 | 1 | (2,2) |
| 3 | 0 | 0 | (1,3) |
| 1 | 2 | 1 | (3,2) |

### 6.4 Final State and Output

Return node 2. Its subtree contains both deepest leaves and removing its root would separate them.

## 7. Correctness Reasoning

Induct on subtree size. An empty subtree has height zero. At a leaf, the equal-height case returns itself at height one. At an internal node, a taller child contains all maximum-depth descendants, so its inductively correct candidate remains optimal. With equal heights, both nonempty children have deepest descendants and no proper descendant of the current node can cover both branches. The current node is therefore the smallest covering root. The returned height is also correct by adding one to the maximum child height. Applying this reasoning at the root proves the answer.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Singleton | [1] | [1] | The root is the only deepest node. |
| One deep branch | [0,1,3,null,2] | [2] | Propagate the leaf through taller branches. |
| Deepest on both sides | [1,2,3] | [1,2,3] | The root is required. |
| Common ancestor below root | [1,2,3,4,5] | [2,4,5] | A taller side supplies a previously found ancestor. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Look for a lowest common ancestor whose target nodes are defined by depth.

### 9.2 Problem-Solving Mental Model

Summarize both how deep the branch goes and where its deepest descendants meet.

### 9.3 Key Insight to Remember

Taller sides supply the answer unchanged, and equal heights combine at the parent.

### 9.4 Common Mistakes and Pitfalls

Compare child heights before choosing the candidate. Handle the equal-zero leaf case as a real candidate.

### 9.5 Interviewer Expectations

Explain why the current node is minimal only when both sides are needed, and account for recursion height.

### 9.6 Pattern Transfer

The same two-field postorder summary solves lowest-common-ancestor questions conditioned on a maximum subtree statistic.

### 9.7 Memory Hook

Follow the taller side or join equal heights.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**Θ(n).** Process all n nodes once, combining two constant-size summaries per node.

### 10.2 Space Complexity

**O(h) auxiliary.** At most h recursion frames and their pending summaries are live for height h. **O(1) output.** Return a reference to an existing subtree root.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
| --- | --- | --- |
| Time Complexity | Θ(n) | Process all n nodes once, combining two constant-size summaries per node. |
| Auxiliary Space | O(h) | At most h recursion frames and their pending summaries are live for height h. |
| Output Space | O(1) | Return a reference to an existing subtree root. |

## 11. Quick Revision Notes

- Postorder returns height and the covering candidate.
- A tie chooses the current node.
- Only the deeper child's candidate matters when heights differ.
- Θ(n) time, O(h) auxiliary space.
- Follow the taller side or join equal heights.

## 12. References

- [LeetCode 865 — Smallest Subtree with all the Deepest Nodes](https://leetcode.com/problems/smallest-subtree-with-all-the-deepest-nodes/description/)
