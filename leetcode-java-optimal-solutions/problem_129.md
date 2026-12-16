# LeetCode 129 — Sum Root to Leaf Numbers

## 1. Problem Statement

Given a binary tree of decimal digits, interpret each path from root to leaf as a base-ten integer in root-to-leaf order. Return the sum of all those numbers. A leaf has no children. The tree remains unchanged.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 129 |
| Difficulty | Medium |
| Primary Pattern | Depth-First Search |
| Supporting Patterns | Tree traversal, decimal accumulation |
| Data Structures | Recursion stack |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/sum-root-to-leaf-numbers/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `[1,2,3]` | `25` | 12 + 13. |
| `[4,9,0,5,1]` | `1026` | 495 + 491 + 40. |

### Constraints

- The tree contains 1 through 1000 nodes, each valued 0 through 9, with depth at most 10.
- The result fits a signed 32-bit integer. All contributing numbers are nonnegative.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

The numeric value of a path prefix can be reused by both children. To append a digit, multiply the prefix by ten and add the digit.

### 2.2 Pattern Recognition

The output aggregates root-to-leaf paths. A running prefix and a depth-first traversal avoid storing separate strings or reconstructing parent paths.

### 2.3 Optimal Strategy

Pass the parent's numeric prefix to each node. Append the node digit. Return the new value at a leaf, zero for a null branch, and the sum of both child results otherwise.

### 2.4 Why This Approach?

Each path prefix is computed once at its node and reused by both children. The small depth makes a recursive implementation appropriate.

## 3. Interview Explanation

I would traverse the tree depth first while carrying the number represented by the digits above the current node. Appending the current digit is a multiply by ten followed by an addition. If the node has no children, the path is complete and that number is one contribution. If the node is internal, I pass the same new prefix to both children and add their answers. A missing child contributes zero, since it gives no path. All path numbers are nonnegative, so the guarantee on the full sum also bounds any subtotal, and every valid prefix is at most a completed descendant number. I visit each node once, using O(n) time and O(h) stack space. The stated maximum depth keeps recursion shallow.

## 4. Step-by-Step Algorithm

1. Begin a recursive call at the root with prefix zero.
2. Return zero from a null branch.
3. Append the current digit to the prefix. If this is a leaf, return the resulting number.
4. Otherwise return the sum of the left and right recursive results with the appended prefix.

## 5. Optimal Java Solution

```java
class Solution {
    public int sumNumbers(TreeNode root) {
        return sum(root, 0);
    }

    private int sum(TreeNode node, int prefix) {
        if (node == null) {
            return 0;
        }
        int value = prefix * 10 + node.val;
        if (node.left == null && node.right == null) {
            return value;
        }
        return sum(node.left, value) + sum(node.right, value);
    }
}
```

### Code Explanation

The prefix is passed by value and naturally restored when a call returns. A leaf's value counts once even when its own digit is zero.

## 6. Detailed Dry Run

### 6.1 Input

`root=[4,9,0,5,1]`.

### 6.2 Initial State

The root receives prefix 0.

```mermaid
flowchart TD
    A["4 → prefix 4"] --> B["9 → prefix 49"]
    A --> C["0 → path 40"]
    B --> D["5 → path 495"]
    B --> E["1 → path 491"]
```

### 6.3 Execution Trace

| Call or return | Node | Prefix in | Value or subtotal |
| --- | --- | --- | --- |
| Enter | 4 | 0 | 4 |
| Enter | 9 | 4 | 49 |
| Return leaf | 5 | 49 | 495 |
| Return leaf | 1 | 49 | 491 |
| Return subtotal | 9 | 4 | 986 |
| Return leaf | 0 | 4 | 40 |
| Return total | 4 | 0 | 1026 |

### 6.4 Final State and Output

Return 1026, the sum of the three leaf path numbers.

## 7. Correctness Reasoning

For a call carrying the correct parent prefix, multiplying by ten and adding the digit gives the exact prefix for the current node. If it is a leaf this is the only number in that subtree. Otherwise its leaf paths are exactly those in the child subtrees, which have disjoint leaf endpoints. The inductive child results add to the required total and a null branch has no contribution.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Single zero | `[0]` | `0` | Zero is a valid number. |
| One child | `[2,null,3]` | `23` | An internal node with one child is not a leaf. |
| Leading zero | `[0,7,8]` | `15` | Paths 07 and 08 represent 7 and 8. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

A root-to-leaf decimal encoding suggests carrying one value through DFS.

### 9.2 Problem-Solving Mental Model

Define exactly what a call receives and when a prefix becomes a complete contribution.

### 9.3 Key Insight to Remember

A path's numeric prefix is sufficient information for both recursive children.

### 9.4 Common Mistakes and Pitfalls

Check both children before declaring a leaf. Do not sum every internal prefix or append digits in reverse.

### 9.5 Interviewer Expectations

Account for explicit arithmetic and the stack bound. Explain why int stays safe under the nonnegative sum guarantee.

### 9.6 Pattern Transfer

Path Sum (112) also propagates aggregate path state and applies its condition only at leaves.

### 9.7 Memory Hook

Multiply by ten, add the digit, count only at leaves.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(n).** For n tree nodes, process each once and make only a constant number of calls per node.

### 10.2 Space Complexity

**O(h) auxiliary.** Recursive context follows one root-to-leaf path of height h, with depth bounded by the problem. **O(1) output.** The return value is the total integer sum.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(n) | For n tree nodes, process each once and make only a constant number of calls per node. |
| Auxiliary Space | O(h) | Recursive context follows one root-to-leaf path of height h, with depth bounded by the problem. |
| Output Space | O(1) | The return value is the total integer sum. |

## 11. Quick Revision Notes

- Pattern: DFS with scalar path state.
- State: decimal prefix at the current node.
- Only leaves contribute one whole number.
- Bounds: O(n) time and O(h) space.
- Hook: append each digit and sum at leaves.
- Time O(n). Auxiliary space O(h).
- Multiply by ten, add the digit, count only at leaves.

## 12. References

- [LeetCode 129 — Sum Root to Leaf Numbers](https://leetcode.com/problems/sum-root-to-leaf-numbers/description/)
