# LeetCode 297 — Serialize and Deserialize Binary Tree

## 1. Problem Statement

Implement `Codec.serialize(TreeNode root)` to encode a binary tree into a string and `Codec.deserialize(String data)` to rebuild the same values and child structure from that encoding. The representation is up to the implementation. The input tree is preserved. The solution uses comma-terminated breadth-first tokens and `#` for absent nodes.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 297 |
| Difficulty | Hard |
| Primary Pattern | Breadth-First Search |
| Supporting Patterns | Tree serialization; explicit null markers |
| Data Structures | ArrayDeque, StringBuilder, and token cursor |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/serialize-and-deserialize-binary-tree/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| A tree with root 1, left child 2, and right child 3 | `"1,2,3,#,#,#,#,"` | The stream records both null child slots for each leaf. |
| An empty tree | `"#,"` | Decoding returns null. |

### Constraints

- The tree contains 0 through 10,000 nodes with values in `[-1000,1000]`.
- The format only needs to decode strings created by the provided serializer.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

For each real parent in breadth-first order, write exactly two ordered child tokens. A null token keeps an absent left child distinguishable from an absent right child.

### 2.2 Pattern Recognition

A faithful round trip needs both values and shape. An explicit queue and a marker per absent slot remove ambiguity without deep recursion.

### 2.3 Optimal Strategy

Write the root, then process live parents in queue order, encoding their left and right child slots. During decoding, read the root and mirror the same queue process, reading two tokens for each live parent.

### 2.4 Why This Approach?

Both passes work in linear time and handle skewed trees without recursive stack depth or allocating separate strings for every token.

## 3. Interview Explanation

I need to capture the tree's shape as well as its values. I'll use breadth-first order and emit a marker whenever a child is missing. First I'll encode the root. Then a queue gives me each real parent, and I write its left and right child tokens in that order. Only the real children enter the queue. The decoder reads the root, then uses exactly the same queue order to decide which two tokens belong to each parent. A numeric token creates a node, and the marker gives null. That makes the child structure unambiguous, even if values repeat. The parser reads directly from the encoded string, and an explicit queue keeps the method safe for long skewed trees.

## 4. Step-by-Step Algorithm

1. In serialize, append the root token. Return if the root is null, otherwise enqueue the root.
2. For every dequeued parent, append tokens for left then right and enqueue real children in that same order.
3. In deserialize, read the root token with a cursor. Return null for a marker, or enqueue the new root.
4. For every dequeued decoded parent, read and assign its two children, then enqueue the non-null ones.
5. Return the decoded root after the queue empties.

## 5. Optimal Java Solution

```java
import java.util.ArrayDeque;
import java.util.Deque;

class Codec {
    public String serialize(TreeNode root) {
        StringBuilder data = new StringBuilder();
        write(root, data);
        if (root == null) {
            return data.toString();
        }

        Deque<TreeNode> queue = new ArrayDeque<>();
        queue.addLast(root);
        while (!queue.isEmpty()) {
            TreeNode parent = queue.removeFirst();
            write(parent.left, data);
            write(parent.right, data);
            if (parent.left != null) {
                queue.addLast(parent.left);
            }
            if (parent.right != null) {
                queue.addLast(parent.right);
            }
        }
        return data.toString();
    }

    public TreeNode deserialize(String data) {
        Cursor cursor = new Cursor(data);
        TreeNode root = cursor.read();
        if (root == null) {
            return null;
        }

        Deque<TreeNode> queue = new ArrayDeque<>();
        queue.addLast(root);
        while (!queue.isEmpty()) {
            TreeNode parent = queue.removeFirst();
            parent.left = cursor.read();
            parent.right = cursor.read();
            if (parent.left != null) {
                queue.addLast(parent.left);
            }
            if (parent.right != null) {
                queue.addLast(parent.right);
            }
        }
        return root;
    }

    private void write(TreeNode node, StringBuilder data) {
        if (node == null) {
            data.append('#');
        } else {
            data.append(node.val);
        }
        data.append(',');
    }

    private static class Cursor {
        private final String data;
        private int index;

        Cursor(String data) {
            this.data = data;
        }

        TreeNode read() {
            if (data.charAt(index) == '#') {
                index += 2;
                return null;
            }

            boolean negative = data.charAt(index) == '-';
            if (negative) {
                index++;
            }
            int value = 0;
            while (data.charAt(index) != ',') {
                value = 10 * value + data.charAt(index++) - '0';
            }
            index++;
            return new TreeNode(negative ? -value : value);
        }
    }
}
```

### Code Explanation

Every token ends with a comma, including the final marker or number, so numeric parsing can detect the delimiter without creating substrings. `ArrayDeque` contains only actual nodes; null is represented in the string rather than the queue.

## 6. Detailed Dry Run

### 6.1 Input

`root = [1,2,3,null,4]`.

### 6.2 Initial State

Writer begins `"1,"` and the queue contains 1. Decoder reads the root and also starts with queue `[1]`.

```mermaid
flowchart TD
    A["1"] -->|left| B["2"]
    A -->|right| C["3"]
    B -->|left| D["Null token"]
    B -->|right| E["4"]
```

### 6.3 Execution Trace

| Parent | Serialized child tokens | Unprocessed real nodes | Deserializer assignment |
| --- | --- | --- | --- |
| 1 | `2,3,` | `[2,3]` | Left 2, right 3. |
| 2 | `#,4,` | `[3,4]` | Left null, right 4. |
| 3 | `#,#,` | `[4]` | Both children null. |
| 4 | `#,#,` | `[]` | Both children null. |

### 6.4 Final State and Output

Encoding is `"1,2,3,#,4,#,#,#,#,"`. The decoded tree has the same values and the same missing left child at node 2.

## 7. Correctness Reasoning

The root token unambiguously determines whether any tree exists and, if so, its root value. After processing any prefix of parents, the writer has emitted their exact child slots, and its queue contains their real descendants in the order they were discovered. The reader processes an identical queue of corresponding nodes and reads exactly those same two slots per parent. Its child assignments and future queue therefore stay synchronized with the writer by induction. Once both queues empty, all nodes and null slots have been reconstructed.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Empty | `[]` | Round trip returns null | Root marker. |
| Single negative | `[-1000]` | Same negative value and null children | Signed parsing. |
| Right-only child | `[1,null,2]` | Same right-only shape | Null markers preserve orientation. |
| Deep chain | A right-skewed tree containing 10,000 nodes | Identical chain | No recursion-depth risk. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

The serialized data must identify missing children and order, independent of repeated values.

### 9.2 Problem-Solving Mental Model

Choose a traversal and make the decoder consume exactly the same node positions as the encoder.

### 9.3 Key Insight to Remember

Every dequeued real parent consumes exactly two ordered child tokens.

### 9.4 Common Mistakes and Pitfalls

Omitting null slots loses structure. Enqueuing null into ArrayDeque throws. Splitting the whole stream into token strings adds linear allocations.

### 9.5 Interviewer Expectations

Describe round-trip invariants, null and signed value support, and scratch versus encoded output space.

### 9.6 Pattern Transfer

LeetCode 102 — Binary Tree Level Order Traversal uses the same queue order but does not need to preserve missing child slots in its output.

### 9.7 Memory Hook

Write two child slots per parent, then read the same slots in the same queue order.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(n + B) per operation.** For n nodes and B encoded characters, each live node is queued once and every token character is written or parsed once. With the bounded values, B = Θ(n + 1).

### 10.2 Space Complexity

**Serialize O(W + B); deserialize O(W) auxiliary.** The live-node queue uses O(W) for maximum tree width W. Serialization also needs a B-character builder; parsing consumes the original string without splitting. **Serialize Θ(B); deserialize Θ(n) output.** Return the encoded string or n reconstructed nodes.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(n + B) per operation | For n nodes and B encoded characters, each live node is queued once and every token character is written or parsed once. With the bounded values, B = Θ(n + 1). |
| Auxiliary Space | Serialize O(W + B); deserialize O(W) | The live-node queue uses O(W) for maximum tree width W. Serialization also needs a B-character builder; parsing consumes the original string without splitting. |
| Output Space | Serialize Θ(B); deserialize Θ(n) | Return the encoded string or n reconstructed nodes. |

## 11. Quick Revision Notes

- Pattern and state — breadth-first serialization with explicit nulls.
- Invariant — the next pair of tokens belongs to the next queued parent.
- Boundary — an empty tree emits a single null token.
- Pitfall — preserve the distinction between absent left and right slots.
- Time O(n + B) per operation. Auxiliary space Serialize O(W + B); deserialize O(W).
- Write two child slots per parent, then read the same slots in the same queue order.

## 12. References

- [LeetCode 297 — Serialize and Deserialize Binary Tree](https://leetcode.com/problems/serialize-and-deserialize-binary-tree/description/)
