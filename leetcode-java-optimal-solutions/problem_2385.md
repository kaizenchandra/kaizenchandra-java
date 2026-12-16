# LeetCode 2385 — Amount of Time for Binary Tree to Be Infected

## 1. Problem Statement

At minute zero, the node named by start in a binary tree is infected. Each minute spreads infection across one tree edge from an infected node to every still-uninfected neighbor. Return the number of minutes until all nodes are infected. The tree is unchanged.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 2385 |
| Difficulty | Medium |
| Primary Pattern | Depth-First Search |
| Supporting Patterns | Postorder DP, tree distance |
| Data Structures | Explicit stack of subtree frames |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/amount-of-time-for-binary-tree-to-be-infected/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `root=[1,2,3,4,null,5,6], start=4` | `4` | The farthest leaves 5 and 6 are four edges away. |
| `root=[1], start=1` | `0` | Every node is infected initially. |

### Constraints

- There are 1 through 100,000 nodes, values are unique and between 1 and 100,000, and start exists.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

The completion time equals the farthest distance from the start. In a rooted tree, such a path either stays below start or ascends to an ancestor and descends into its other subtree.

### 2.2 Pattern Recognition

A maximum distance from one node can be computed without parent pointers by combining child heights with the start distance on its unique ancestor path.

### 2.3 Optimal Strategy

In postorder, summarize a subtree by its height in nodes when it lacks start, or by a negative encoding of the root's distance to start when it contains start. At each ancestor combine the infection distance to that ancestor with the opposite subtree height.

### 2.4 Why This Approach?

Only one child can contain start. A constant-size aggregate per active frame avoids a full parent index and explicit stack supports a long chain.

## 3. Interview Explanation

I would turn the infection process into a distance problem. In a tree there is one path from the start to each node, so the answer is the greatest such distance. I process the original tree in postorder. A subtree without the start returns its height. A subtree containing the start returns an encoded distance from its root to the start. At the start node, its descendants only require the larger child height in minutes. At an ancestor of the start, I can combine the distance up to that ancestor with the height down the opposite child branch. Every possible target either lies below the start or has one such ancestor as the turn in its path. The algorithm visits every node once and uses an explicit stack with O(h) live frames.

## 4. Step-by-Step Algorithm

1. Start an explicit postorder traversal. Each frame receives a summary from the left and right child, with zero for null.
2. For a non-start subtree containing no start, return one plus the greater child summary.
3. At the start node, update the best with the greatest child height and return −1.
4. At an ancestor of start, the negative child gives the distance to start from this ancestor when negated. Add that distance to the other child's height for a candidate and return the negative child value minus one.
5. Propagate child summaries to their parent and return the global best after processing the root.

## 5. Optimal Java Solution

```java
import java.util.ArrayDeque;

class Solution {
    private static class Frame {
        final TreeNode node;
        int stage;
        int left;
        int right;

        Frame(TreeNode node) {
            this.node = node;
        }
    }

    public int amountOfTime(TreeNode root, int start) {
        ArrayDeque<Frame> stack = new ArrayDeque<>();
        stack.push(new Frame(root));
        int best = 0;
        while (!stack.isEmpty()) {
            Frame frame = stack.peek();
            if (frame.stage < 2) {
                TreeNode child = frame.stage++ == 0 ? frame.node.left : frame.node.right;
                if (child != null) {
                    stack.push(new Frame(child));
                }
                continue;
            }
            int summary;
            if (frame.node.val == start) {
                best = Math.max(best, Math.max(frame.left, frame.right));
                summary = -1;
            } else if (frame.left < 0 || frame.right < 0) {
                int infected = Math.min(frame.left, frame.right);
                int otherHeight = Math.max(frame.left, frame.right);
                best = Math.max(best, otherHeight - infected);
                summary = infected - 1;
            } else {
                summary = 1 + Math.max(frame.left, frame.right);
            }

            stack.pop();
            if (!stack.isEmpty()) {
                Frame parent = stack.peek();
                if (parent.stage == 1) {
                    parent.left = summary;
                } else {
                    parent.right = summary;
                }
            }
        }
        return best;
    }
}
```

### Code Explanation

A summary less than zero encodes `−(distance+1)`, so it cannot collide with the null height zero. The parent frame's traversal stage identifies the child slot receiving a returned summary.

## 6. Detailed Dry Run

### 6.1 Input

`root=[1,2,3,4,null,5,6], start=4`.

### 6.2 Initial State

Push a frame for node 1 and initialize best to zero.

```mermaid
flowchart BT
    A["4 is start"] -->|"1 up"| B["2"]
    B -->|"1 up"| C["1: distance 2"]
    C -->|"Height of opposite subtree 2"| D["3 then 5 or 6"]
```

### 6.3 Execution Trace

| Node completed | Child summaries | Returned summary | Best minutes |
| --- | --- | --- | --- |
| 4 | 0,0 | −1 | 0 |
| 2 | −1,0 | −2 | 1 |
| 5 then 6 | 0,0 each | 1 each | 1 |
| 3 | 1,1 | 2 | 1 |
| 1 | −2,2 | −3 | 4 |

### 6.4 Final State and Output

Return 4. The farthest routes are 4→2→1→3→5 and 4→2→1→3→6.

## 7. Correctness Reasoning

A subtree not containing start returns its exact node height because null has height zero and a non-null node adds one to the greater child height. The start returns negative distance zero and accounts for all nodes below it. A higher node on the start path has exactly one negative child, and decreasing that encoded value by one correctly moves the distance origin up one edge. The other child contributes the deepest distance down from that ancestor. Each target path turns from upward to downward at its lowest common ancestor with start, or stays inside start's own subtree. These cases are all considered, giving the exact greatest distance.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Start only node | `[1],1` | `0` | Already fully infected. |
| Start root | `[1,2,3],1` | `1` | Only descendants consideration. |
| Start leaf in chain | `[1,2,null,3],3` | `2` | Negative distance propagated upward. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Infection spreads at unit speed along unique tree paths, so compute eccentricity of the start node.

### 9.2 Problem-Solving Mental Model

Break a path through its highest ancestor and store the distance on the start side and height on the far side.

### 9.3 Key Insight to Remember

A signed summary distinguishes ordinary heights from the one branch containing start.

### 9.4 Common Mistakes and Pitfalls

Keep node-count height distinct from edge distance and allow the ancestor itself as a target when its other child is null.

### 9.5 Interviewer Expectations

Show that each possible path turn is counted and support a 100,000-node chain without recursion.

### 9.6 Pattern Transfer

Diameter of Binary Tree (543) combines subtree heights at a path turn for a different distance objective.

### 9.7 Memory Hook

Climb toward ancestors of start, then descend through the other child.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**O(n).** Every one of the n nodes receives a frame and yields one constant-time aggregate.

### 10.2 Space Complexity

**O(h) auxiliary.** The live stack follows one root-to-leaf path, where h is tree height. **O(1) output.** Return the greatest infection distance.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | O(n) | Every one of the n nodes receives a frame and yields one constant-time aggregate. |
| Auxiliary Space | O(h) | The live stack follows one root-to-leaf path, where h is tree height. |
| Output Space | O(1) | Return the greatest infection distance. |

## 11. Quick Revision Notes

- Pattern is iterative postorder distance DP.
- Positive states are heights. Negative states encode distance to start.
- Time O(n). Auxiliary space O(h).
- Climb toward ancestors of start, then descend through the other child.

## 12. References

- [LeetCode 2385 — Amount of Time for Binary Tree to Be Infected](https://leetcode.com/problems/amount-of-time-for-binary-tree-to-be-infected/description/)
