# LeetCode 96 — Unique Binary Search Trees

## 1. Problem Statement

Count structurally distinct binary search trees formed from precisely the keys 1 through n, with every key used once. The result is the count of possible structures, not the tree objects.

### Problem Information

| Attribute | Details |
| --- | --- |
| LeetCode Number | 96 |
| Difficulty | Medium |
| Primary Pattern | Combinatorics |
| Supporting Patterns | Catalan recurrence, binary search trees |
| Data Structures | One long accumulator |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/unique-binary-search-trees/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| n = 3 | 5 | The possible root choices contribute 2, 1, and 2 tree structures. |
| n = 1 | 1 | There is one tree with a single node. |

### Constraints

- 1 ≤ n ≤ 19.
- C(19) = 1,767,263,190 fits int. The numerator in an intermediate recurrence step can exceed int and uses long.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

A BST's structure fixes its inorder labeling, so count shape choices. An ordered binary-tree shape corresponds to one balanced-parentheses sequence, giving the Catalan count.

### 2.2 Pattern Recognition

Choosing a root uniquely separates smaller and larger keys into independent subtrees. This is the Catalan split, which permits a multiplicative formula rather than evaluating every split separately.

### 2.3 Optimal Strategy

Use the Catalan count C(i)=binom(2i,i)/(i+1). Consecutive terms satisfy C(i+1)=C(i)·(4i+2)/(i+2). Start with the empty tree count one and evaluate n exact integer updates in order.

### 2.4 Why This Approach?

The ratio avoids factorial-size intermediates and a quadratic table while retaining the exact integer count. Multiplying first keeps the division exact.

## 3. Interview Explanation

I would count ordered binary-tree shapes first. For any such shape there is exactly one valid assignment of the keys, because its inorder traversal must list one through n. A shape maps to a balanced parentheses string by writing an opening parenthesis, encoding the left subtree, writing a closing parenthesis, and encoding the right subtree. That gives the Catalan numbers. Instead of computing factorials or summing over each possible root repeatedly, I use the ratio between consecutive Catalan numbers. I start at one for the empty tree and multiply by four i plus two before dividing by i plus two. The division is exact. I use a long accumulator because the multiplication can exceed int even though the final supported answer fits.

## 4. Step-by-Step Algorithm

1. Set count to one, corresponding to zero nodes.
2. For each size from zero through n−1, multiply the current count by 4·size+2.
3. Divide that product exactly by size+2 to get the next count.
4. Cast the final count to int and return it.

## 5. Optimal Java Solution

```java
class Solution {
    public int numTrees(int n) {
        long count = 1;
        for (int size = 0; size < n; size++) {
            count = count * (4 * size + 2) / (size + 2);
        }
        return (int) count;
    }
}
```

### Code Explanation

Using a long left operand widens the product before the division. The fixed input bound guarantees the returned Catalan number fits int.

## 6. Detailed Dry Run

### 6.1 Input

n = 4.

### 6.2 Initial State

count = 1 for the empty tree.

```mermaid
flowchart TD
    A["BST shape on 3 keys"] --> B["Root 1: 0 left, 2 right"]
    A --> C["Root 2: 1 left, 1 right"]
    A --> D["Root 3: 2 left, 0 right"]
    B --> E["1 × 2 = 2 shapes"]
    C --> F["1 × 1 = 1 shape"]
    D --> G["2 × 1 = 2 shapes"]
```

### 6.3 Execution Trace

| Current size | Multiply by | Divide by | New count |
| --- | --- | --- | --- |
| 0 | 2 | 2 | 1 |
| 1 | 6 | 3 | 2 |
| 2 | 10 | 4 | 5 |
| 3 | 14 | 5 | 14 |

### 6.4 Final State and Output

Return 14, the number of structurally distinct BSTs on four keys.

## 7. Correctness Reasoning

Inorder visits the keys in sorted order, fixing a unique valid labeling on any ordered binary-tree shape. The encoding "(" + left encoding + ")" + right encoding maps every shape to a balanced string, and its first matched close determines the left encoding and hence the inverse tree. Therefore the count equals the number of balanced strings of n pairs. Among binom(2n,n) strings with n opens and n closes, reflect opens and closes in the prefix ending at the first balance of −1 for each invalid string. The reflected string has n+1 opens and n−1 closes. The transformation reverses at the first balance of +1, proving there are binom(2n,n−1) invalid strings. Their difference simplifies to binom(2n,n)/(n+1). Taking the ratio of consecutive terms gives (4i+2)/(i+2), so induction establishes the calculation.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| One key | 1 | 1 | Minimum allowed size. |
| Two keys | 2 | 2 | Either endpoint can be the root. |
| Three keys | 3 | 5 | Includes a split with two nonempty sides. |
| Maximum | 19 | 1767263190 | Requires long intermediates. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Look for an ordered binary shape in which each root separates independent left and right regions.

### 9.2 Problem-Solving Mental Model

Prove the labels are forced by structure, then connect the possible shapes to a Catalan family.

### 9.3 Key Insight to Remember

One BST shape determines exactly one inorder assignment of the given keys.

### 9.4 Common Mistakes and Pitfalls

Use the empty count one, multiply before dividing, and keep the numerator in long.

### 9.5 Interviewer Expectations

Justify the Catalan correspondence rather than treating the closed form as an unexplained constant.

### 9.6 Pattern Transfer

Catalan counts appear in other ordered binary shapes, parenthesization structures, and noncrossing matching problems.

### 9.7 Memory Hook

Count shapes with the next Catalan ratio.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**Θ(n).** Compute one exact recurrence step for each of the n Catalan indices.

### 10.2 Space Complexity

**O(1) auxiliary.** Keep only the current count and index, using long for the multiplication. **O(1) output.** Return the required count as int.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
| --- | --- | --- |
| Time Complexity | Θ(n) | Compute one exact recurrence step for each of the n Catalan indices. |
| Auxiliary Space | O(1) | Keep only the current count and index, using long for the multiplication. |
| Output Space | O(1) | Return the required count as int. |

## 11. Quick Revision Notes

- Pattern: Catalan numbers from BST shape decomposition.
- The empty shape contributes one.
- Long multiplication preserves exactness before division.
- Θ(n) time, O(1) auxiliary space.
- Count shapes with the next Catalan ratio.

## 12. References

- [LeetCode 96 — Unique Binary Search Trees](https://leetcode.com/problems/unique-binary-search-trees/description/)
