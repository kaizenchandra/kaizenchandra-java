# Problem 4: Tree : Top View

## 1. Problem overview

| Attribute | Details |
|---|---|
| Problem number | 4 |
| Platform | HackerRank |
| Problem title | Tree : Top View |
| Difficulty | Easy |
| Category | Trees |
| Primary pattern | Breadth-first search by column |
| Secondary patterns | Horizontal coordinates |
| Data structures | Queue, hash map, output buffer |
| Programming language | Java |
| Java compatibility | Java 17 target. Execution checked on Java 8, 17 and 21. |
| Optimal time complexity | O(n) expected |
| Auxiliary space complexity | O(n) |
| Problem URL | [Official HackerRank challenge](https://www.hackerrank.com/challenges/tree-top-view/problem) |
| Verification status | Verified |

## 2. Problem statement

Print the nodes visible when looking down on a binary tree, from the leftmost column to the rightmost. Assign column 0 to the root, then subtract one for a left child and add one for a right child. A shallower node obscures deeper nodes in the same column.

## 3. Constraints

- 1 to 500 nodes.
- The supplied Java node has an int value and two child references.

A traversal is enough. The stated limit is modest, but an iterative traversal also avoids growth of the call stack on skewed trees.

## 4. Input and output format

### Input format

The method receives the root. For local stdin, the Java starter reads a node count followed by values inserted into a BST, with equal values inserted on the left.

### Output format

Print one line of visible values, space-separated in increasing column order.

### Function signature


```java
public static void topView(Node root)
```

The official sample is pictured as a tree. The stdin below reconstructs that tree using the Java starter’s insertion order.

### Sample input


```text
6
1 2 5 3 6 4
```

### Sample output


```text
1 2 5 6
```

### Sample explanation

Values 3 and 4 share the columns of 2 and 5 respectively, and are deeper. The four visible values are 1, 2, 5 and 6.

## 5. Interview explanation

I assign each node a horizontal coordinate. A top view keeps the smallest depth at every coordinate. I use breadth-first search so the first node dequeued for a column is already the shallowest. I enqueue left before right to give a deterministic level-order tie rule. A map captures the first value and I track the smallest and largest observed columns. Columns cannot have gaps because the path from the root changes the coordinate by one at each edge. Therefore I can print consecutive map entries in the right order in a final linear pass. The traversal takes expected linear time and linear auxiliary space. BFS also makes ties predictable when two nodes share a depth and column. I can explain the result by drawing the levels and marking the first entry in each column.

## 6. Algorithmic intuition and pattern recognition

BFS makes the depth priority implicit. Moving in unit horizontal steps makes direct column-by-column output possible. The same coordinate system supports vertical and bottom views if the per-column selection rule changes.

## 7. Approach 1 — Brute-force solution

### Intuition

Inspect all nodes separately for each column.

### Algorithm

1. Traverse once to find column extrema.
2. For each column traverse the entire tree and inspect matching nodes with their depth.
3. Print the minimum-depth match in each column.

### Pseudocode


```text
find the minimum and maximum columns
for each column in that range:
    traverse and collect its shallowest node
    print the value
```

### Complexity

- Time O(nc).
- Auxiliary space O(n).

### Limitations

A skewed tree can expose n columns, each triggering an n-node walk.

## 8. Approach 2 — Improved solution

BFS with a TreeMap stores the first node per column and iterates keys in order. It needs O(n log(c + 1)) time and O(n) space, with deterministic lookup costs.

## 9. Approach 3 — Optimal solution

### 9.1 Core insight

First discovery in level order is a minimum-depth witness, and reached columns form an interval.

### 9.2 Algorithm

1. Queue the root at column zero.
2. Dequeue a node, record its value if the column is new, and update the range.
3. Enqueue its left and right children with columns shifted by one.
4. Print each captured value from the minimum column through the maximum.

### 9.3 Data structure selection

ArrayDeque holds node-and-column pairs. HashMap stores the chosen values and StringBuilder assembles exact output spacing.

### 9.4 Pseudocode


```text
queue root at column 0
while queue has entries:
    remove oldest entry
    remember first value for its column and update extrema
    enqueue left at column - 1 and right at column + 1 when present
print remembered values in increasing column order
```

### 9.5 Algorithm visualization

The state transitions are shown in the dry-run table in section 12.

## 10. Optimal Java code solution

`topView` and its helpers belong inside the supplied `Solution` class. Put any imports above the class. Use the supplied `Node` class with fields `data`, `left` and `right`.


```java
import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.Map;

public static void topView(Node root) {
    if (root == null) {
        return;
    }
    ArrayDeque<ViewEntry> queue = new ArrayDeque<>();
    Map<Integer, Integer> visible = new HashMap<>();
    queue.addLast(new ViewEntry(root, 0));
    int minColumn = 0;
    int maxColumn = 0;
    while (!queue.isEmpty()) {
        ViewEntry entry = queue.removeFirst();
        Node node = entry.node;
        int column = entry.column;
        visible.putIfAbsent(column, node.data);
        minColumn = Math.min(minColumn, column);
        maxColumn = Math.max(maxColumn, column);
        if (node.left != null) {
            queue.addLast(new ViewEntry(node.left, column - 1));
        }
        if (node.right != null) {
            queue.addLast(new ViewEntry(node.right, column + 1));
        }
    }

    StringBuilder output = new StringBuilder();
    for (int column = minColumn; column <= maxColumn; column++) {
        if (column > minColumn) {
            output.append(' ');
        }
        output.append(visible.get(column));
    }
    System.out.println(output);
}

private static final class ViewEntry {
    final Node node;
    final int column;

    ViewEntry(Node node, int column) {
        this.node = node;
        this.column = column;
    }
}
```

## 11. Code walkthrough

An entry carries the node and its position independent of its value. Each child inherits its parent’s column plus the appropriate offset. putIfAbsent preserves the shallower entry. The output loop uses the captured bounds and adds spaces only between values.

## 12. Detailed dry run

### Input


```text
6
1 2 5 3 6 4
```

### Initial state

The initial queue holds (1,0). The visible map is empty.

### Step-by-step execution

| Dequeued (value, column) | Record | Queue after children |
|---|---|---|
| (1,0) | 0 → 1 | (2,1) |
| (2,1) | 1 → 2 | (5,2) |
| (5,2) | 2 → 5 | (3,1), (6,3) |
| (3,1) | Keep 2 | (6,3), (4,2) |
| (6,3) | 3 → 6 | (4,2) |
| (4,2) | Keep 5 | Empty |

### Final output


```text
1 2 5 6
```

## 13. Proof of correctness

Queue order is nondecreasing in depth because each step appends only nodes one level below the removed node. Therefore the first value stored per column has minimum depth. A path reaching either extreme crosses all integer columns between it and the root, establishing completeness of the output range. Ascending column iteration prints exactly the chosen visible nodes in left-to-right order.

## 14. Time and space complexity analysis

Let n be node count, c the number of columns and w the maximum width of a level.

### Time complexity

BFS visits n nodes with expected constant-time hash operations. Output visits c ≤ n entries. The stated expected cost uses ordinary hash-table behavior, and an ordered map gives deterministic logarithmic operations.

### Space complexity

The queue holds O(w) entries across two consecutive levels, the map holds O(c), and the line buffer is O(c) for bounded-width int strings. Input nodes are already built by the driver.

### Approach comparison

| Approach | Time complexity | Auxiliary space | Advantages | Limitations |
|---|---|---|---|---|
| Baseline | O(nc) | O(n) | Simple selection rule | Repeated full traversals |
| Ordered map | O(n log(c + 1)) | O(n) | Sorted keys | Logarithmic updates |
| Recommended | O(n) expected | O(n) | Avoids sorting columns | Hash lookup cost is expected |

## 15. Edge cases and boundary conditions

- A root-only tree prints one value.
- A chain with all edges in one direction exposes every node.
- An interior node in a previously visited column stays hidden.
- Duplicate values still occupy their own columns.

## 16. Test cases and expected results

A slash in the input or output column separates lines. Every listed case was executed locally through the HackerRank Java 8 starter driver. Additional examples were independently derived before execution.

| Test case | Input | Expected output | Purpose | Verification |
|---|---|---|---|---|
| TC01 | `6 / 1 2 5 3 6 4` | `1 2 5 6` | Official sample 1 | TESTED |
| TC02 | `1 / 9` | `9` | Singleton | TESTED |
| TC03 | `7 / 4 2 6 1 3 5 7` | `1 2 4 6 7` | Both directions | TESTED |
| TC04 | `4 / 4 3 2 1` | `1 2 3 4` | Left chain | TESTED |
| TC05 | `3 / 7 7 7` | `7 7 7` | Duplicate keys | TESTED |

## 17. Common mistakes and interview pitfalls

- Unconditional map replacement can expose a deeper node.
- Sorting node values loses their horizontal positions.
- Queue entries need a column even when two nodes have the same value.

## 18. Interview follow-up questions and answers

- How do you compute the bottom view? Let later BFS entries replace earlier entries in each column under the chosen tie rule.
- Is there a deterministic linear alternative? Precompute the column range, then index an array with column minus minimum.
- Can DFS work? Track depth explicitly at each column and replace only with a shallower candidate.

## 19. Key takeaways and revision notes

For top view, use horizontal coordinates and take the first value at each column in BFS. Time O(n) expected, auxiliary space O(n).

## 20. References and validation status

- Specification **VERIFIED**. The public statement displays the sample as a tree and does not specify equal-depth tie-breaking. The Java starter provides the BST input convention and Node type. This solution uses the first node in left-before-right level order for a depth tie. [HackerRank challenge](https://www.hackerrank.com/challenges/tree-top-view/problem).
- Java **COMPILED**. JDK 17 built the assembled starter with both `--release 8` and `--release 17`. The Java 8 build ran on JDK 8. The Java 17 build ran on JDK 17 and JDK 21.
- Official samples **TESTED**. 1 official sample input/output sets passed.
- Additional cases **TESTED**. 4 table cases and the dry run passed. 1 stress cases passed.
- Differential testing **DIFFERENTIAL_TESTED**. 100 generated stdin cases matched an independent reference using seed 1729. Reference method — Recursive BST reconstruction and depth-ordered column selection.
- HackerRank submission **UNVERIFIED**. No submission was made.
- Java reference. [Java 17 HashMap API and complexity assumptions](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/util/HashMap.html).
