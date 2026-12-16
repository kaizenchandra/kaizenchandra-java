# LeetCode 314 — Binary Tree Vertical Order Traversal

## 1. Problem Statement

Group the values of a binary tree by their horizontal columns. The root is in column zero, with left and right edges moving one column lower and higher respectively. Return nonempty columns from smallest to largest. Within a column list shallower nodes first, breaking same-level ties by their left-to-right order in the tree. Return an empty list for an empty tree. The tree is unchanged.

### Problem Information

| Attribute | Details |
| --- | --- |
| LeetCode Number | 314 |
| Difficulty | Medium |
| Primary Pattern | Breadth-First Search |
| Supporting Patterns | Column indexing, level order |
| Data Structures | Queue and direct-indexed column lists |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/binary-tree-vertical-order-traversal/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| root=[3,9,8,4,10,1,7] | [[4],[9],[3,10,1],[8],[7]] | The two inner grandchildren tie in row and column and retain tree order. |
| root=[] | [] | No columns exist. |

### Constraints

The official contract is premium-restricted. The bounds below are reported by the public technical reference and could not be checked directly on LeetCode. [LeetCode Wiki #314](https://leetcode.doocs.org/en/lc/314/)

- The public references report 0 to 100 nodes and node values between −100 and 100.
- Repeated values are allowed. Equal row and column use positional order.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

Left-first BFS already produces the required order within each column. The remaining job is to append by column and emit columns from left to right.

### 2.2 Pattern Recognition

The tie rule includes depth and position, both supplied by level-order traversal with left children enqueued first. The columns extend one step at a time, so indexed side lists can replace sorting or hashing.

### 2.3 Optimal Strategy

Use a queue of node and column pairs. Store zero and positive columns by their column index and negative columns by distance to the left from zero. Create a bucket when a side is first extended. After BFS, append negative buckets in reverse index order and nonnegative buckets forward.

### 2.4 Why This Approach?

Traversal order settles all ties before appending, and column continuity allows deterministic linear grouping without ordering the keys afterward.

## 3. Interview Explanation

I would assign horizontal coordinates as I traverse. The root gets zero, a left child gets one less than its parent, and a right child gets one more. I use breadth-first search and enqueue left before right, so nodes arrive in the correct depth order and ties within a row stay left to right. Each time I remove a node I append its value to its column. I store nonnegative columns in one indexed list and negative columns in another, indexed by distance from zero. A new column on either side can only extend the existing range by one because every edge changes the column by one. So I can create buckets as needed and return them in order with no sorting.

## 4. Step-by-Step Algorithm

1. Return an empty result for a null root.
2. Initialize the queue with the root at column zero and create empty left and nonnegative bucket lists.
3. Dequeue a node, map its column to the appropriate side and index, and append its value.
4. Enqueue the left child at column−1 and the right child at column+1 when present.
5. Copy the negative buckets from farthest to nearest and then copy the nonnegative buckets in increasing order.

## 5. Optimal Java Solution

```java
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;

class Solution {
    private record Cell(TreeNode node, int col) {}

    public List<List<Integer>> verticalOrder(TreeNode root) {
        if (root == null) {
            return new ArrayList<>();
        }
        List<List<Integer>> negative = new ArrayList<>();
        List<List<Integer>> other = new ArrayList<>();
        ArrayDeque<Cell> queue = new ArrayDeque<>();
        queue.addLast(new Cell(root, 0));
        while (!queue.isEmpty()) {
            Cell cell = queue.removeFirst();
            int col = cell.col();
            List<List<Integer>> side = col < 0 ? negative : other;
            int index = col < 0 ? -col - 1 : col;
            if (index == side.size()) {
                side.add(new ArrayList<>());
            }
            TreeNode node = cell.node();
            side.get(index).add(node.val);
            if (node.left != null) {
                queue.addLast(new Cell(node.left, col - 1));
            }
            if (node.right != null) {
                queue.addLast(new Cell(node.right, col + 1));
            }
        }

        List<List<Integer>> result = new ArrayList<>(negative.size() + other.size());
        for (int i = negative.size() - 1; i >= 0; i--) {
            result.add(negative.get(i));
        }
        result.addAll(other);
        return result;
    }
}
```

### Code Explanation

Negative column −1 uses index zero in the left list. A bucket in either side can be appended on first use because the parent column has already been processed and each edge changes the coordinate by exactly one.

## 6. Detailed Dry Run

### 6.1 Input

root=[3,9,8,4,10,1,7].

### 6.2 Initial State

Queue contains (3,0). Both side lists are empty.

```mermaid
flowchart TD
    A["3: column 0"] --> B["9: column −1"]
    A --> C["8: column 1"]
    B --> D["4: column −2"]
    B --> E["10: column 0"]
    C --> F["1: column 0"]
    C --> G["7: column 2"]
```

### 6.3 Execution Trace

| Node removed | Column | Bucket after append | Newly queued nodes |
| --- | --- | --- | --- |
| 3 | 0 | [3] | (9,−1),(8,1) |
| 9 | −1 | [9] | (4,−2),(10,0) |
| 8 | 1 | [8] | (1,0),(7,2) |
| 4 | −2 | [4] | None |
| 10 | 0 | [3,10] | None |
| 1 | 0 | [3,10,1] | None |
| 7 | 2 | [7] | None |

### 6.4 Final State and Output

Return [[4],[9],[3,10,1],[8],[7]]. At column zero, 10 precedes 1 because its node is farther left on the same level.

## 7. Correctness Reasoning

BFS processes all nodes of a given depth before any deeper node. Within a depth it processes in left-to-right order by induction: each parent's children are appended left before right and groups of children follow the current parents' order. Column values equal the sum of edge displacements from the root. A visited node's column has an adjacent earlier-visited parent column unless the node is the root, so the used column range has no holes. Appending each node to its bucket therefore preserves exactly the required order, and the final side-list scan emits those buckets by increasing column.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Empty tree | [] | [] | No null node enters the queue. |
| Root only | [8] | [[8]] | Zero column only. |
| Left chain | [3,2,null,1] | [[1],[2],[3]] | Negative side emitted in reverse indexing. |
| Row tie | [3,9,8,4,10,1,7] | [[4],[9],[3,10,1],[8],[7]] | Position rather than numeric value decides. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Look for columns, top-to-bottom ordering and positional ties at one level.

### 9.2 Problem-Solving Mental Model

Choose traversal order to satisfy the bucket's internal order before thinking about how to rank the buckets.

### 9.3 Key Insight to Remember

Left-first BFS sorts each column by the exact positional rule automatically.

### 9.4 Common Mistakes and Pitfalls

Do not sort same-cell values numerically. Handle empty trees and emit negative columns from farthest left toward zero.

### 9.5 Interviewer Expectations

Prove the BFS tie order and the continuity needed for direct-indexed columns.

### 9.6 Pattern Transfer

The same coordinate-and-traversal separation supports top views and other column projections of binary trees.

### 9.7 Memory Hook

BFS settles ties, and contiguous columns settle the output order.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**Θ(n).** Every node is removed from the queue once. Column-list appends are amortized constant time and at most n columns are copied into the result.

### 10.2 Space Complexity

**O(w+c) auxiliary.** The queue stores O(w) pending nodes for maximum level width w. Temporary column-list references use O(c) slots for c columns. **O(n+c) output.** The returned lists contain n values across c nonempty columns.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
| --- | --- | --- |
| Time Complexity | Θ(n) | Every node is removed from the queue once. Column-list appends are amortized constant time and at most n columns are copied into the result. |
| Auxiliary Space | O(w+c) | The queue stores O(w) pending nodes for maximum level width w. Temporary column-list references use O(c) slots for c columns. |
| Output Space | O(n+c) | The returned lists contain n values across c nonempty columns. |

## 11. Quick Revision Notes

- Pattern: left-first BFS with column coordinates.
- Side lists provide direct addressing for both signs.
- Emit negative columns in reverse side order, then nonnegative columns forward.
- Θ(n) time, O(w+c) auxiliary space.
- BFS settles ties, and contiguous columns settle the output order.

## 12. References

- [LeetCode 314 — Binary Tree Vertical Order Traversal (premium)](https://leetcode.com/problems/binary-tree-vertical-order-traversal/description/)
- [LeetCode Wiki #314 — public contract and Java signature](https://leetcode.doocs.org/en/lc/314/)
- [NeetCode #314 — positional tie rule and input bounds](https://neetcode.io/solutions/binary-tree-vertical-order-traversal)
