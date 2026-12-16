# LeetCode 399 — Evaluate Division

## 1. Problem Statement

Given consistent equations of the form X/Y=value, answer each requested ratio A/B. Return −1.0 when either variable is undefined or their equation components are disconnected. A known variable divided by itself is one. Preserve equation and query order and inputs.

### Problem Information

| Attribute | Details |
|---|---|
| LeetCode Number | 399 |
| Difficulty | Medium |
| Primary Pattern | Union-Find / Disjoint Set Union |
| Supporting Patterns | Weighted components, logarithmic ratios |
| Data Structures | Name map and disjoint-set arrays |
| Programming Language | Java 21 |
| Problem Reference | [Official LeetCode problem](https://leetcode.com/problems/evaluate-division/description/) |

### Examples

| Input | Output | Explanation |
| --- | --- | --- |
| `equations=[[a,b],[b,c]], values=[2,3], queries=[[a,c],[c,a],[x,x]]` | `[6,1/6,-1]` | Known chains determine ratios. |
| `equations=[[a,b],[x,y]], values=[2,4], queries=[[a,x],[a,a]]` | `[-1,1]` | Separate components have no relation. |

### Constraints

- There are 1 through 20 equations and 1 through 20 queries, each a pair. Identifier lengths are 1 through 5, using lowercase letters and digits.
- Each equation has one value greater than zero and at most 20. Inputs are consistent and evaluations do not divide by zero.

## 2. Optimal Solution Approach

### 2.1 Core Intuition

In one connected component, representing each variable relative to a common root makes any internal ratio the quotient of its two root-relative values.

### 2.2 Pattern Recognition

Queries require both connectivity and an offset along edges. Weighted disjoint sets retain potentials during merges. Positive ratios can be stored additively as logarithms.

### 2.3 Optimal Strategy

Assign IDs to equation variables. Each parent edge stores log(node/parent). On merging, compute the log ratio between the roots using the new equation and existing offsets. Compress paths by summing offsets. Answer a connected query by exponentiating the offset difference.

### 2.4 Why This Approach?

Repeated queries avoid graph walks. Logarithms avoid multiplying a sequence of very large or small intermediate ratios, with normal double rounding in the final result.

## 3. Interview Explanation

I would model the equations as connected components with relative weights. I assign an ID to each defined variable and use union-find. Every node stores the log of its ratio to its parent, so following a path adds those offsets. Path compression adds the skipped parent offset before pointing directly to the root. When an equation links two components, I know the ratio between its endpoint variables and each of their root offsets. Subtracting and adding those offsets tells me what weight to store on the new root edge. To answer a query, I check that both names are known and have the same root. If they do, the root cancels and I exponentiate the difference between their offsets. This keeps queries near constant amortized time.

## 4. Step-by-Step Algorithm

1. Allocate room for at most two distinct labels per equation and assign IDs only to equation names.
2. For each equation find both roots while accumulating offsets. Attach the smaller root to the larger and set the required log ratio.
3. For each query use −1.0 if either name is absent or the roots differ.
4. Otherwise return exp(offset[A]−offset[B]) after compression, preserving query order.

## 5. Optimal Java Solution

```java
import java.util.HashMap;
import java.util.List;
import java.util.Map;

class Solution {
    private static class Ratios {
        final int[] parent;
        final int[] size;
        final double[] offset;

        Ratios(int count) {
            parent = new int[count];
            size = new int[count];
            offset = new double[count];
            for (int i = 0; i < count; i++) {
                parent[i] = i;
                size[i] = 1;
            }
        }

        int find(int node) {
            int oldParent = parent[node];
            if (oldParent != node) {
                parent[node] = find(oldParent);
                offset[node] += offset[oldParent];
            }
            return parent[node];
        }

        void join(int a, int b, double value) {
            int rootA = find(a);
            int rootB = find(b);
            if (rootA != rootB) {
                double link = Math.log(value) - offset[a] + offset[b];
                if (size[rootA] < size[rootB]) {
                    parent[rootA] = rootB;
                    offset[rootA] = link;
                    size[rootB] += size[rootA];
                } else {
                    parent[rootB] = rootA;
                    offset[rootB] = -link;
                    size[rootA] += size[rootB];
                }
            }
        }
    }

    public double[] calcEquation(List<List<String>> equations, double[] values,
                                 List<List<String>> queries) {
        Map<String, Integer> index = new HashMap<>();
        Ratios ratios = new Ratios(2 * equations.size());
        int i = 0;
        for (List<String> equation : equations) {
            int a = index.computeIfAbsent(equation.get(0), key -> index.size());
            int b = index.computeIfAbsent(equation.get(1), key -> index.size());
            ratios.join(a, b, values[i++]);
        }
        double[] answer = new double[queries.size()];
        i = 0;
        for (List<String> query : queries) {
            Integer a = index.get(query.get(0));
            Integer b = index.get(query.get(1));
            answer[i++] = a != null && b != null && ratios.find(a) == ratios.find(b)
                    ? Math.exp(ratios.offset[a] - ratios.offset[b]) : -1.0;
        }
        return answer;
    }
}
```

### Code Explanation

A root has offset zero. With `a/b=value`, log(rootA/rootB) equals log(value) minus offset[a] plus offset[b]. Reversing the attachment also reverses this sign.

## 6. Detailed Dry Run

### 6.1 Input

`a/b=2, b/c=3`, then queries `a/c, c/a, x/x`.

### 6.2 Initial State

Each new ID is its own root with log offset zero.

```mermaid
flowchart BT
    B["b: log ratio to a is negative log 2"] --> A["a: component root"]
    C["c: log ratio to a is negative log 6"] --> A
```

### 6.3 Execution Trace

| Action | Relative quantities after finding roots | Result |
| --- | --- | --- |
| Union a/b | b attaches to a with log offset −log 2 | Root a |
| Union b/c | c attaches to a with log offset −log 6 | Root a |
| Query a/c | exp(0−(−log 6)) | 6 |
| Query c/a | exp(−log 6−0) | 1/6 |
| Query x/x | x undefined | −1 |

### 6.4 Final State and Output

Return approximately `[6,0.1666666667,-1]`.

## 7. Correctness Reasoning

A compressed path stores the sum of log ratios along the old path, equal to the log of the node-to-root ratio. The root-edge formula is exactly the rearrangement of the supplied equation, so merging preserves all previous ratios and establishes the new connection. Consistency makes the resulting relative ratios valid within each component. Equal roots allow cancellation, while disconnected or undefined variables supply no determining equations.

## 8. Edge Cases and Test Scenarios

| Test Case | Input | Expected Output | Purpose |
| --- | --- | --- | --- |
| Known identity | `a/b=2, query a/a` | 1 | Root or nonroot offset cancels. |
| Unknown identity | `a/b=2, query z/z` | −1 | No ID for z. |
| Merge components | `a/b=2, c/d=3, b/c=4; query a/d` | 24 | Weighted roots connect. |

## 9. Cracking the Coding Problem — Interview Tips

### 9.1 Recognition Signals

Relations compose along paths and repeated queries ask for component-relative differences.

### 9.2 Problem-Solving Mental Model

Store the relationship to a representative and update the representative's offset whenever components merge.

### 9.3 Key Insight to Remember

Divide by canceling the common representative, which is subtraction in log space.

### 9.4 Common Mistakes and Pitfalls

Do not define unknown query names and invert the offset when the attachment direction changes.

### 9.5 Interviewer Expectations

Derive the weighted merge equation and explain path compression's effect on offsets.

### 9.6 Pattern Transfer

Redundant Connection (684) uses component merging without relative weights.

### 9.7 Memory Hook

Store the ratio to the root, then cancel the root.

## 10. Time and Space Complexity

### 10.1 Time Complexity

**Expected O((e+q)ℓ+(e+q)α(v)).** For e equations, q queries, v defined variables, and maximum identifier length ℓ, lookups use expected hash-table cost. Union by size and compression give amortized inverse-Ackermann DSU work.

### 10.2 Space Complexity

**O(v) auxiliary.** Store one ID, parent, size, and logarithmic offset per defined variable. Compression recursion is O(log(v+1)). **O(q) output.** Return one double per query.

### 10.3 Complexity Summary

| Complexity Metric | Big-O | Explanation |
|---|---|---|
| Time Complexity | Expected O((e+q)ℓ+(e+q)α(v)) | For e equations, q queries, v defined variables, and maximum identifier length ℓ, lookups use expected hash-table cost. Union by size and compression give amortized inverse-Ackermann DSU work. |
| Auxiliary Space | O(v) | Store one ID, parent, size, and logarithmic offset per defined variable. Compression recursion is O(log(v+1)). |
| Output Space | O(q) | Return one double per query. |

## 11. Quick Revision Notes

- Pattern is weighted DSU with additive log potentials. Check name existence before testing connectivity.
- Time Expected O((e+q)ℓ+(e+q)α(v)). Auxiliary space O(v).
- Store the ratio to the root, then cancel the root.

## 12. References

- [LeetCode 399 — Evaluate Division](https://leetcode.com/problems/evaluate-division/description/)
