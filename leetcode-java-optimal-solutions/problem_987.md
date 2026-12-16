# LeetCode 987 — Vertical Order Traversal of a Binary Tree

## 1. Problem Statement

Assign the root coordinates (row 0, column 0). A left child increases row by one and decreases column by one; a right child increases both by one. Return lists for nonempty columns from left to right. Within each column, list nodes by increasing row, then by increasing value when both coordinates agree. Preserve the tree.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 987 |
| Difficulty | Hard |
| Primary Pattern | Sorting |
| Supporting Patterns | Breadth-First Search; radix sort |
| Data Structures | Coordinate queue and primitive packed-key arrays |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/vertical-order-traversal-of-a-binary-tree/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `[3,9,20,null,null,15,7]` | `[[9],[3,15],[20],[7]]` | Column zero contains row zero's 3 and row two's 15. |
| `[1,2,3,4,6,5,7]` | `[[4],[2],[1,5,6],[3],[7]]` | Values 5 and 6 share coordinates and are sorted by value. |

### Constraints

- There are 1 through 1000 nodes with values in `[0,1000]`.
- Rows lie in `[0,999]) and columns in `[-999,999]). The three coordinate fields fit in one nonnegative int.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

The required order is a lexicographic sort by column, row, and value. Bounded fields can be packed so an integer sort has exactly that meaning.

### 2.2 Pattern Recognition

Different branches can reach the same position, so path encounter order alone cannot settle ties. The fixed numeric bounds make deterministic integer radix sorting feasible.

### 2.3 Optimal Strategy

Collect a key per node using breadth-first coordinates. Put the biased column in the high bits, row in the next ten, and value in the lowest ten. Radix-sort the keys with three stable 11-bit passes and then group adjacent keys by column.

### 2.4 Why This Approach?

Packed keys avoid comparator overhead and sorting object triples. Three fixed passes give predictable linear behavior with a modest counting table.

## 3. Interview Explanation

I’ll first compute a row and column for every node. The output has three ordering rules: column first, row second, and value for exact coordinate ties. Because all three fields have small verified ranges, I can combine them into one nonnegative integer. I shift the biased column into the highest bits and put row and value below it. That means sorting the integers produces the required tuple order. I’ll use three stable counting passes over successive 11-bit portions. Once the keys are sorted, I start a new result group on each column change and read the value from the low bits. This avoids relying on traversal order to break ties and gives a bounded number of passes.

## 4. Step-by-Step Algorithm

1. Enqueue the root with row and column zero, then dequeue states while adding their live children with adjusted coordinates.
2. Pack each state into a numeric key with biased column, row and value fields.
3. On each radix pass, count that digit for all keys, turn counts into offsets, and distribute stably into scratch. Exchange source and scratch afterward.
4. Scan sorted keys. Start a fresh list on a column change and append each decoded value to its current group.

## 5. Optimal Java Solution

```java
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Deque;
import java.util.List;

class Solution {
    private record Visit(TreeNode node, int row, int col) {
    }

    public List<List<Integer>> verticalTraversal(TreeNode root) {
        int[] keys = new int[1000];
        int size = 0;
        Deque<Visit> queue = new ArrayDeque<>();
        queue.addLast(new Visit(root, 0, 0));
        while (!queue.isEmpty()) {
            Visit visit = queue.removeFirst();
            TreeNode node = visit.node();
            int row = visit.row();
            int col = visit.col();
            keys[size++] = ((col + 1000) << 20) | (row << 10) | node.val;
            if (node.left != null) {
                queue.addLast(new Visit(node.left, row + 1, col - 1));
            }
            if (node.right != null) {
                queue.addLast(new Visit(node.right, row + 1, col + 1));
            }
        }

        int[] sorted = radixSort(keys, size);
        List<List<Integer>> output = new ArrayList<>();
        List<Integer> column = null;
        int previousCol = -1;
        for (int i = 0; i < size; i++) {
            int key = sorted[i];
            int col = key >>> 20;
            if (col != previousCol) {
                column = new ArrayList<>();
                output.add(column);
                previousCol = col;
            }
            column.add(key & 1023);
        }
        return output;
    }

    private int[] radixSort(int[] source, int size) {
        int[] scratch = new int[size];
        int[] offsets = new int[2048];
        for (int shift = 0; shift < 31; shift += 11) {
            Arrays.fill(offsets, 0);
            for (int i = 0; i < size; i++) {
                offsets[(source[i] >>> shift) & 2047]++;
            }

            int nextOffset = 0;
            for (int digit = 0; digit < offsets.length; digit++) {
                int count = offsets[digit];
                offsets[digit] = nextOffset;
                nextOffset += count;
            }
            for (int i = 0; i < size; i++) {
                int key = source[i];
                int digit = (key >>> shift) & 2047;
                scratch[offsets[digit]++] = key;
            }

            int[] swap = source;
            source = scratch;
            scratch = swap;
        }
        return source;
    }
}
```

### Code Explanation

The low 10 bits hold values up to 1000 and the next 10 hold rows up to 999. Biasing columns by 1000 ensures nonnegative packed keys. Counting offsets give every digit one contiguous block and forward distribution preserves earlier ordering by lower bits.

## 6. Detailed Dry Run

### 6.1 Input

`root=[1,2,3,4,6,5,7]`.

### 6.2 Initial State

The queue contains the root at (0,0). Keys will be described as decoded (column,row,value) tuples.

### 6.3 Execution Trace

| Stage | Tuple order |
| --- | --- |
| BFS collection | (0,0,1), (−1,1,2), (1,1,3), (−2,2,4), (0,2,6), (0,2,5), (2,2,7) |
| After low-bit pass | (0,0,1), (−2,2,4), (0,2,5), (0,2,6), (2,2,7), (−1,1,2), (1,1,3) |
| After middle-bit pass | (0,0,1), (0,2,5), (0,2,6), (1,1,3), (−2,2,4), (2,2,7), (−1,1,2) |
| Final radix order | (−2,2,4), (−1,1,2), (0,0,1), (0,2,5), (0,2,6), (1,1,3), (2,2,7) |
| Group by high field | [4], [2], [1,5,6], [3], [7] |

### 6.4 Final State and Output

Return `[[4],[2],[1,5,6],[3],[7]]`.

## 7. Correctness Reasoning

Each edge update implements the required coordinate convention, so the traversal records every node's correct position and value. Fields do not overlap and are ordered by significance, hence numeric key order is the required lexicographic order. A stable radix pass sorts the newly considered field without disturbing the order established among equal higher digits by previous passes. After three passes all key bits have been processed. Grouping sorted adjacent keys by column then gives exactly the requested lists, preserving row and value order within each group.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Single node | `[0]` | `[[0]]` | Bias and value extraction. |
| Coordinate tie | `[1,2,3,4,6,5,7]` | `[[4],[2],[1,5,6],[3],[7]]` | Value overrides encounter order. |
| Equal values | `[1,2,3,null,4,4]` | `[[2],[1,4,4],[3]]` | Equal keys represent separate nodes. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

The output specifies an explicit priority for three fields, including value at shared coordinates.

### 9.2 Problem-Solving Mental Model

Decouple traversal from ordering. Check numeric field widths before packing.

### 9.3 Key Insight to Remember

Highest key field is the highest-priority tuple field.

### 9.4 Common Mistakes and Pitfalls

BFS encounter order does not sort same-position values. Incorrect bit widths can let a value alter the row field.

### 9.5 Interviewer Expectations

Explain the coordinate rules, tie comparator, and why the integer encoding retains all information.

### 9.6 Pattern Transfer

LeetCode 102 — Binary Tree Level Order Traversal groups by BFS depth alone. This traversal must additionally order by column and resolve coordinate ties.

### 9.7 Memory Hook

Collect coordinates, sort their packed keys, then group columns.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(V+B) worst case.** BFS produces V packed keys. Three radix passes examine each key and B=2048 bucket counters once per pass, followed by one grouping scan.

### 10.2 Space Complexity

**O(V+B+C) auxiliary.** The key and work arrays can hold V terms, B counts are reused, and the queue uses O(V) worst case. The initial key array reserves C=1000 positions from the problem bound. **Θ(V) output.** Every tree value occurs once in a returned column list.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(V+B) worst case | BFS produces V packed keys. Three radix passes examine each key and B=2048 bucket counters once per pass, followed by one grouping scan. |
| Auxiliary Space | O(V+B+C) | The key and work arrays can hold V terms, B counts are reused, and the queue uses O(V) worst case. The initial key array reserves C=1000 positions from the problem bound. |
| Output Space | Θ(V) | Every tree value occurs once in a returned column list. |

## 11. Quick Revision Notes

- Pattern and state — packed tuple keys with stable radix sorting.
- Invariant — every key encodes the original node's column, row, and value.
- Boundary — independent paths can share both coordinates.
- Pitfall — traversal order is not the value tie-breaker.
- Time O(V+B) worst case. Auxiliary space O(V+B+C).
- Collect coordinates, sort their packed keys, then group columns.

## 12. References

- [LeetCode 987 — Vertical Order Traversal of a Binary Tree](https://leetcode.com/problems/vertical-order-traversal-of-a-binary-tree/description/)
- [Oracle Java 21 Arrays documentation](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/Arrays.html)
