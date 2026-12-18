# LeetCode 117 — Populating Next Right Pointers in Each Node II

## 1. Problem Statement

Set each binary-tree node's next pointer to its immediate neighbor on the right at the same depth. Set the last next pointer of every level to null. The tree need not be perfect. The initial next pointers are null. Return the original root, including null for an empty tree.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 117 |
| Difficulty | Medium |
| Primary Pattern | Tree Traversal |
| Supporting Patterns | Level construction, next-pointer reuse |
| Data Structures | Scalar node references |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/populating-next-right-pointers-in-each-node-ii/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `root=[1,2,3,4,5,null,7]` | `1,#,2,3,#,4,5,7,#` | Node 5 connects across parents to 7. |
| `root=[]` | `[]` | No levels. |

### Constraints

- There are 0 through 6000 nodes, with values from −100 through 100.
- The follow-up calls for constant extra space.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

Once one level's next chain exists, it provides the left-to-right scan needed to build the next level's chain.

### 2.2 Pattern Recognition

The desired links themselves serve as traversal state. Appending only existing children makes the approach independent of tree shape.

### 2.3 Optimal Strategy

Walk the current level through next. Append each present left then right child to a chain with a head and tail pointer. Null-terminate that chain and continue from its head.

### 2.4 Why This Approach?

A normal queue is unnecessary because completed links represent the current BFS layer. No extra nodes or recursion are used.

## 3. Interview Explanation

I would start at the root, which is already a one-item level. The invariant is that I can walk the current level by following next pointers. As I scan those nodes, I build the next level by appending each existing left child and then each existing right child. I keep the first child I find as the next level's head and the most recently appended child as its tail. This connects children across gaps and across different parents without assuming the tree is full. At the end of the level I make sure the new tail points to null, then move to the next head. Each node is appended and scanned at most once, and only a fixed number of references is needed.

## 4. Step-by-Step Algorithm

1. Start the current level at the root.
2. For each level reset the next head and tail.
3. Follow current next pointers, appending non-null left and right children in that order.
4. Terminate the new tail with null and advance to the next head until no level remains.
5. Return root.

## 5. Optimal Java Solution

```java
class Solution {
    public Node connect(Node root) {
        Node level = root;
        while (level != null) {
            Node nextLevel = null;
            Node tail = null;
            for (Node node = level; node != null; node = node.next) {
                for (int side = 0; side < 2; side++) {
                    Node child = side == 0 ? node.left : node.right;
                    if (child != null) {
                        if (tail == null) {
                            nextLevel = child;
                        } else {
                            tail.next = child;
                        }
                        tail = child;
                    }
                }
            }
            if (tail != null) {
                tail.next = null;
            }
            level = nextLevel;
        }
        return root;
    }
}
```

### Code Explanation

Before a first child is appended, both next-level pointers are null. Later appends write through the tail of the new level, so the current-level chain remains available.

## 6. Detailed Dry Run

### 6.1 Input

`root=[1,2,3,4,5,null,7]`.

### 6.2 Initial State

Current level is the single node 1.

```mermaid
flowchart TD
    A["1"] --> B["2"]
    A --> C["3"]
    B --> D["4"]
    B --> E["5"]
    C --> F["7"]
    B -. next .-> C
    D -. next .-> E
    E -. next .-> F
```

### 6.3 Execution Trace

| Current chain | Appended children in order | Built chain |
| --- | --- | --- |
| 1 | 2,3 | 2→3→null |
| 2→3 | 4,5,7 | 4→5→7→null |
| 4→5→7 | None | Stop |

### 6.4 Final State and Output

Return root 1 with complete next chains. In particular 5.next is 7 and 7.next is null.

## 7. Correctness Reasoning

The root forms a valid level chain. If the current chain is left-to-right, appending each node's left then right child yields precisely the following level's left-to-right order. Setting each appended predecessor and terminating the tail therefore makes the new chain correct. Induction applies through the deepest level and all writes are to next fields.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Empty | `[]` | null | Loop never starts. |
| Single node | `[1]` | `1→null` | No next level. |
| Across different parents | Dry-run tree | `4→5→7→null` | Skip missing child. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Level-order output plus mutable neighbor pointers permits storing the frontier directly in the tree.

### 9.2 Problem-Solving Mental Model

Build tomorrow's traversal chain while following today's chain.

### 9.3 Key Insight to Remember

The next-level tail must persist across the entire current level, not just one parent.

### 9.4 Common Mistakes and Pitfalls

Append only non-null children, visit left before right, and reset the head and tail on each level.

### 9.5 Interviewer Expectations

Demonstrate a cross-parent link with missing children and prove constant auxiliary space.

### 9.6 Pattern Transfer

Populating Next Right Pointers in Each Node (116) has a perfect-tree guarantee that is absent here.

### 9.7 Memory Hook

Follow the current next chain and stitch the children together.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(n).** Follow each node's next link once per level and append each nonroot child once.

### 10.2 Space Complexity

**O(1) auxiliary.** A few pointers are sufficient even for irregular levels. **O(1) additional output.** Return the original root with updated next fields.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(n) | Follow each node's next link once per level and append each nonroot child once. |
| Auxiliary Space | O(1) | A few pointers are sufficient even for irregular levels. |
| Output Space | O(1) additional | Return the original root with updated next fields. |

## 11. Quick Revision Notes

- Pattern is level traversal using output links. The new level is built left to right with a rolling tail.
- Time O(n). Auxiliary space O(1).
- Follow the current next chain and stitch the children together.

## 12. References

- [LeetCode 117 — Populating Next Right Pointers in Each Node II](https://leetcode.com/problems/populating-next-right-pointers-in-each-node-ii/description/)
