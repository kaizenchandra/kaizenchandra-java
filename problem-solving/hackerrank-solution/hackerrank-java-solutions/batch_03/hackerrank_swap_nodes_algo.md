# Problem 64: Swap Nodes [Algo]

## 1. Problem overview

| Attribute | Details |
|---|---|
| Problem number | 64 |
| Platform | HackerRank |
| Problem title | Swap Nodes [Algo] |
| Difficulty | Medium |
| Category | Trees |
| Primary pattern | Depth-parity flips and inorder traversal |
| Secondary patterns | Iterative stack and depth preprocessing |
| Data structures | Child indices, depth flags and stack |
| Programming language | Java |
| Java compatibility | Java 17 target. Executed locally on Java 8, 17, and 21. |
| Optimal time complexity | O(nt) |
| Auxiliary space complexity | O(n) excluding output |
| Problem URL | [Official HackerRank challenge](https://www.hackerrank.com/challenges/swap-nodes-algo/problem) |
| Verification status | Verified |

## 2. Problem statement

For each query k, swap the left and right children of every node at a depth divisible by k, then output the current inorder traversal. The queries are cumulative.

## 3. Constraints

- 1 ≤ n ≤ 1,024 and 1 ≤ t ≤ 100.
- 1 ≤ k ≤ n.
- Root is node 1 at depth 1.
- A child is −1 or a valid node ID greater than its parent ID.

Swaps preserve parent-child edges and therefore depths. Iteration avoids depending on the Java call stack for a chain.

## 4. Input and output format

### Input format

Read n, then n left/right child pairs by node ID, then t and t values of k.

### Output format

Return one list of n node labels per query.

### Function signature

```java
public static List<List<Integer>> swapNodes(List<List<Integer>> indexes, List<Integer> queries)
```

### Sample input

The first official sample is shown below.

```text
3
2 3
-1 -1
-1 -1
2
1
1
```

### Sample output

```text
3 1 2
2 1 3
```

### Sample explanation

With k=1 the root’s children swap, reversing their inorder positions. Repeating k=1 swaps them back.

## 5. Interview explanation

I notice that exchanging left and right children never changes a node’s parent or depth. Instead of rewriting every child entry on each query, I keep a Boolean flip flag for each depth. When the query asks for multiples of k, I toggle those flags. During an inorder traversal I choose first and second child from the original child arrays using that node’s depth flag. This composes the queries naturally because two flips cancel. I compute depths once, then use an explicit stack to traverse left, root, right without recursion. Each result contains every node, which already requires linear work per query. When the same query is repeated, all the same flags toggle back and reconstruct the preceding orientation.

## 6. Algorithmic intuition and pattern recognition

When whole levels receive the same reversible operation, store one parity per level. The depth is an invariant across all child-direction changes.

## 7. Approach 1 — Brute-force solution

### Intuition

Physically swap matching nodes before each output traversal.

### Algorithm

1. Recompute or consult depths.
2. Swap the children of each qualifying node.
3. Print the inorder traversal.

### Pseudocode

```text
for k:
    for node: if depth[node] % k == 0: swap children
    output inorder
```

### Complexity

- Time O(nt).
- Auxiliary space O(n) excluding output.

### Limitations

Rewrites many child entries even when a depth flag would suffice.

## 8. Approach 2 — Improved solution

Group nodes by depth and perform physical swaps only at requested levels. This preserves the Θ(nt) output-bound running time while avoiding a full multi-level update scan.

## 9. Approach 3 — Optimal solution

### 9.1 Core insight

A node’s current orientation is original orientation XOR the parity for its depth.

### 9.2 Algorithm

1. Read child arrays and propagate depths by increasing ID.
2. For each k, toggle flags for k,2k,… up to the maximum depth.
3. Produce iterative inorder traversal using the current direction implied by each flag.

### 9.3 Data structure selection

Primitive arrays hold original child links, depths and the traversal stack. Returned lists hold snapshots in query order.

### 9.4 Pseudocode

```text
depth[1] = 1; assign children a depth one greater than parent
for k:
    toggle requested depth flags
    descend the effective left children with a stack
    emit each popped node and advance to its effective right child
```

### 9.5 Algorithm visualization

```mermaid
flowchart TD
    A["Read next query k"] --> B["Toggle orientation at k, 2k, 3k"]
    B --> C["Traverse using orientation at each node depth"]
    C --> D["Emit left subtree, node, right subtree"]
    D --> E["Store query row"]
```

## 10. Optimal Java code solution

Replace the supplied Result class and keep the driver. Put any imports above the class. 

```java
import java.util.ArrayList;
import java.util.List;

class Result {
    public static List<List<Integer>> swapNodes(List<List<Integer>> indexes, List<Integer> queries) {
        int n = indexes.size();
        int[] left = new int[n + 1];
        int[] right = new int[n + 1];
        int[] depth = new int[n + 1];
        depth[1] = 1;
        int height = 1;
        int node = 0;
        for (List<Integer> row : indexes) {
            node++;
            left[node] = row.get(0);
            right[node] = row.get(1);
            int childDepth = depth[node] + 1;
            if (left[node] != -1) {
                depth[left[node]] = childDepth;
            }
            if (right[node] != -1) {
                depth[right[node]] = childDepth;
            }
            height = Math.max(height, depth[node]);
        }

        boolean[] flipped = new boolean[height + 1];
        int[] stack = new int[n];
        List<List<Integer>> answers = new ArrayList<>(queries.size());
        for (int k : queries) {
            for (int level = k; level <= height; level += k) {
                flipped[level] = !flipped[level];
            }
            List<Integer> order = new ArrayList<>(n);
            int size = 0;
            int current = 1;
            while (current != -1 || size > 0) {
                while (current != -1) {
                    stack[size++] = current;
                    current = flipped[depth[current]] ? right[current] : left[current];
                }
                current = stack[--size];
                order.add(current);
                current = flipped[depth[current]] ? left[current] : right[current];
            }
            answers.add(order);
        }
        return answers;
    }
}
```

## 11. Code walkthrough

The depth calculation is valid in node ID order because non-null children are numbered after their parents. The same stack array is reused.

## 12. Detailed dry run

### Input

```text
5
2 3
-1 4
-1 5
-1 -1
-1 -1
2
2
1
```

### Initial state

The labeled depth groups are [1], [2,3], [4,5]. All flags are initially false.

### Step-by-step execution

| Query | Flipped depths after toggles | Inorder labels |
|---|---|---|
| 2 | 2 | 4 2 1 5 3 |
| 1 | 1 and 3 | 3 5 1 2 4 |

### Final output

```text
4 2 1 5 3
3 5 1 2 4
```

## 13. Proof of correctness

Children retain their parent after a swap, so the computed depth of every node remains valid. At each level a swap is its own inverse. The Boolean parity therefore describes exactly which child array gives the current left and right pointers. Iterative inorder emits each node after exploring the effective left subtree and before exploring the effective right subtree. Repeating this with updated flags after each query yields the required snapshots.

## 14. Time and space complexity analysis

n is the node count, t is the query count and h is maximum depth.

### Time complexity

Initialization is O(n). Each query toggles at most h flags and traverses n nodes, taking Θ(n), which is needed to emit the row.

### Space complexity

Arrays use O(n+h)=O(n) auxiliary space. The returned t rows occupy Θ(nt) output storage.

### Approach comparison

| Approach | Time | Auxiliary space | Advantages | Limitations |
|---|---|---|---|---|
| Baseline | O(nt) | O(n) excluding output | Direct correctness reference | Rewrites many child entries even when a depth flag would suffice. |
| Depth buckets with physical swaps | O(nt) | O(n) | Updates only selected nodes | Mutates the local child representation |
| Recommended | O(nt) | O(n) excluding output | A node’s current orientation is original orientation XOR the parity for its depth. | Uses the verified input contract |

## 15. Edge cases and boundary conditions

- A singleton always emits 1.
- A k bigger than height changes nothing.
- Two identical consecutive operations restore the earlier state.

## 16. Test cases and expected results

Slashes in test inputs and outputs separate lines. Additional expected results were independently derived and then compared through the Java driver.

| Test | Input | Expected output | Purpose | Verification |
|---|---|---|---|---|
| TC01 | `3 / 2 3 / -1 -1 / -1 -1 / 2 / 1 / 1` | `3 1 2 / 2 1 3` | Official sample 1 | TESTED |
| TC02 | `5 / 2 3 / -1 4 / -1 5 / -1 -1 / -1 -1 / 1 / 2` | `4 2 1 5 3` | Official sample 2 | TESTED |
| TC03 | `11 / 2 3 / 4 -1 / 5 -1 / 6 -1 / 7 8 / -1 9 / -1 -1 / 10 11 / -1 -1 / -1 -1 / -1 -1 / 2 / 2 / 4` | `2 9 6 4 1 3 7 5 11 8 10 / 2 6 9 4 1 3 7 5 10 8 11` | Official sample 3 | TESTED |
| TC04 | `1 / -1 -1 / 1 / 1` | `1` | Singleton query | TESTED |
| TC05 | `5 / 2 3 / -1 4 / -1 5 / -1 -1 / -1 -1 / 2 / 2 / 1` | `4 2 1 5 3 / 3 5 1 2 4` | Cumulative different depths | TESTED |

## 17. Common mistakes and interview pitfalls

- Use one-based depth.
- Queries apply cumulatively.
- Emit a node between its two subtrees.

## 18. Interview follow-up questions and answers

- Could you physically mutate the tree? Yes, swapping stored pointers gives the same output.
- What if initial child IDs were arbitrary? Compute depths by BFS.
- Can the output be streamed? Emit one row immediately when the contract permits direct output.

## 19. Key takeaways and revision notes

A depth flip changes orientation but never changes depth. Time O(nt), extra space O(n) excluding output.

## 20. References and validation status

- Specification **VERIFIED**. The canonical challenge page supplies the problem statement, difficulty, constraints, examples, and Java starter. [Official HackerRank challenge](https://www.hackerrank.com/challenges/swap-nodes-algo/problem).
- Compilation **COMPILED**. JDK 17 compiled Java 8 and Java 17 builds, which ran locally on Java 8, 17, and 21.
- Samples and additional cases **TESTED**. 3 official sample sets, 2 additional cases, the dry run, and 0 separate stress cases passed.
- Differential testing **DIFFERENTIAL_TESTED**. 100 generated comparisons passed with seed 1729. Reference method — Physically swap links using recursive traversal at requested depths.
- HackerRank submission **UNVERIFIED**. No submission was made.
