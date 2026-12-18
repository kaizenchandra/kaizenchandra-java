# LeetCode 572 — Subtree of Another Tree

## 1. Problem Statement

Return true if any node of root has a complete descendant subtree identical to subRoot in values and shape. The whole tree is one eligible subtree. Both trees remain unchanged.

### Problem Information

| Attribute | Details |
| --- | --- |
| LeetCode Number | 572 |
| Difficulty | Easy |
| Primary Pattern | KMP Algorithm |
| Supporting Patterns | Preorder with null markers, streaming matching |
| Data Structures | Pattern token array, failure table, explicit node stack |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/subtree-of-another-tree/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| root = [3,4,5,1,2], subRoot = [4,1,2] | true | The left subtree of 3 matches exactly. |
| root = [3,4,5,1,2,null,null,null,null,0], subRoot = [4,1,2] | false | The extra descendant under the candidate subtree changes its shape. |

### Constraints

- The root tree has 1 to 2000 nodes and the pattern tree has 1 to 1000 nodes.
- All values in both trees lie in [−10,000,10,000], so 10,001 is available as a separate null token.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

Preorder serialization with null tokens determines both values and child orientations. A matching subtree appears as one contiguous run of tokens.

### 2.2 Pattern Recognition

Repeated recursive equality checks can recompare large candidate subtrees. A deterministic linear string-matching algorithm can search one structural token pattern instead.

### 2.3 Optimal Strategy

Serialize subRoot into integer tokens and build its KMP prefix table. Then stream root's tokens in preorder, including null children. Advance the KMP state for each token and return true on a full match.

### 2.4 Why This Approach?

Null markers preserve shape and the integer encoding avoids ambiguous text delimiters. Streaming the larger tree avoids a second serialized array.

## 3. Interview Explanation

I would encode both values and shape using preorder traversal with a marker for every null child. That encoding is unambiguous because each real node is followed by its entire left encoding and then its entire right encoding. A full subtree gives a contiguous interval in this traversal. I serialize the smaller tree as a token pattern, build the KMP failure table, and then stream the larger tree's tokens through the matcher. I can use a marker outside the allowed value range, so a null child can never match a real node. A full token match certifies both the values and the missing links. The work is linear in the sizes of the two trees and I only materialize the pattern.

## 4. Step-by-Step Algorithm

1. Create a preorder token iterator for each tree that emits a reserved token at each null link.
2. Collect the pattern tokens and compute their longest proper border lengths.
3. Consume root tokens one at a time and use the border table to fall back after a mismatch.
4. Update the match length on equality and return true when it reaches the pattern length.
5. Return false when the streamed tokens are exhausted.

## 5. Optimal Java Solution

```java
import java.util.ArrayList;
import java.util.Arrays;

class Solution {
    private static final int NULL = 10_001;

    private static final class Preorder {
        private final ArrayList<TreeNode> pending = new ArrayList<>();

        private Preorder(TreeNode root) {
            pending.add(root);
        }

        private boolean hasNext() {
            return !pending.isEmpty();
        }

        private int next() {
            TreeNode node = pending.remove(pending.size() - 1);
            if (node == null) {
                return NULL;
            }
            pending.add(node.right);
            pending.add(node.left);
            return node.val;
        }
    }

    public boolean isSubtree(TreeNode root, TreeNode subRoot) {
        Preorder patternWalk = new Preorder(subRoot);
        int[] pattern = new int[32];
        int length = 0;
        while (patternWalk.hasNext()) {
            if (length == pattern.length) {
                pattern = Arrays.copyOf(pattern, length * 2);
            }
            pattern[length++] = patternWalk.next();
        }

        int[] prefix = new int[length];
        for (int i = 1; i < length; i++) {
            prefix[i] = extend(pattern, prefix, prefix[i - 1], pattern[i]);
        }
        Preorder text = new Preorder(root);
        int matched = 0;
        while (text.hasNext()) {
            matched = extend(pattern, prefix, matched, text.next());
            if (matched == length) {
                return true;
            }
        }
        return false;
    }

    private int extend(int[] pattern, int[] prefix, int matched, int token) {
        while (matched > 0 && pattern[matched] != token) {
            matched = prefix[matched - 1];
        }
        return pattern[matched] == token ? matched + 1 : matched;
    }
}
```

### Code Explanation

The traversal uses a nullable ArrayList stack so missing links can be represented directly. Push the right link before the left link to preserve preorder. The growable pattern array is read only through its populated prefix.

## 6. Detailed Dry Run

### 6.1 Input

root = [3,4,5,1,2], subRoot = [4,1,2].

### 6.2 Initial State

The pattern tokens are [4,1,#,#,2,#,#], with # representing 10001. All its prefix-table values are zero.

```mermaid
flowchart TD
    A["3"] --> B["4: pattern starts"]
    A --> C["5"]
    B --> D["1"]
    B --> E["2"]
    D --> F["null"]
    D --> G["null"]
    E --> H["null"]
    E --> I["null"]
```

### 6.3 Execution Trace

| Streamed token | Matched length | Interpretation |
| --- | --- | --- |
| 3 | 0 | Wrong candidate root |
| 4 | 1 | Candidate starts |
| 1 | 2 | Left child matches |
| # then # | 3,4 | Both left-child links match |
| 2 | 5 | Right child matches |
| # then # | 6,7 | Right links match, return true |

### 6.4 Final State and Output

Return true before consuming the unrelated subtree rooted at 5.

## 7. Correctness Reasoning

A real node token followed by the complete encodings of its children uniquely determines a binary tree. Therefore every equal subtree produces the pattern as a contiguous preorder run. Conversely a full match starts on a real node since subRoot is nonempty. Decoding from this start consumes that node's complete subtree, with the matched null markers forcing exactly the same structure and end boundary as the pattern. KMP's prefix-state invariant finds all possible token matches while discarding only mismatch prefixes whose shorter border states have been retained. The reported boolean is therefore exact.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Whole tree matches | [1], [1] | true | Root is an eligible subtree. |
| Left versus right | [1,2], [1,null,2] | false | Null tokens distinguish orientation. |
| Extra descendant | [1,2,3,4], [2] | false | A value match alone is insufficient. |
| Duplicate values | [1,1,1,null,2], [1,null,2] | true | Traversal can find the proper occurrence. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Look for structural equality with many repeated candidate values.

### 9.2 Problem-Solving Mental Model

Choose a serialization whose complete subtree encodings have unique boundaries, and then use an exact pattern matcher.

### 9.3 Key Insight to Remember

Missing child markers let a contiguous token match prove tree shape as well as values.

### 9.4 Common Mistakes and Pitfalls

Include both null child positions and do not confuse a pattern prefix match with a full match.

### 9.5 Interviewer Expectations

Justify the subtree serialization property and the streaming space bound.

### 9.6 Pattern Transfer

Tree serialization plus exact matching applies to other ordered subtree equality tests with a unique structural token representation.

### 9.7 Memory Hook

Mark the nulls and match the preorder stream.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**Θ(n+m).** Tokenize O(m) pattern entries, build their KMP table, and scan O(n) root tokens. Both include null markers.

### 10.2 Space Complexity

**O(m+h) auxiliary.** Pattern and its failure table require O(m). The streamed root traversal stack uses O(h), where h is the input root's height. **O(1) output.** Return whether a matching subtree exists.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
| --- | --- | --- |
| Time Complexity | Θ(n+m) | Tokenize O(m) pattern entries, build their KMP table, and scan O(n) root tokens. Both include null markers. |
| Auxiliary Space | O(m+h) | Pattern and its failure table require O(m). The streamed root traversal stack uses O(h), where h is the input root's height. |
| Output Space | O(1) | Return whether a matching subtree exists. |

## 11. Quick Revision Notes

- Pattern: KMP over preorder value and null tokens.
- Only the pattern is materialized.
- Full token equality certifies the entire subtree.
- Θ(n+m) time, O(m+h) auxiliary space.
- Mark the nulls and match the preorder stream.

## 12. References

- [LeetCode 572 — Subtree of Another Tree](https://leetcode.com/problems/subtree-of-another-tree/description/)
