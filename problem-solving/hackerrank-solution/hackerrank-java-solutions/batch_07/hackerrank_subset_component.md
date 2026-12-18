# Problem 164: Subset Component

## 1. Problem overview

| Attribute | Details |
|---|---|
| Problem number | 164 |
| Platform | HackerRank |
| Problem title | Subset Component |
| Difficulty | Hard |
| Category | Graphs |
| Primary pattern | Subset DFS with rollback DSU |
| Secondary patterns | Bit masks, connectivity of clique stars |
| Data structures | Union history, parents and sizes |
| Programming language | Java |
| Java compatibility | Java 17 target, tested on Java 8, 17 and 21 |
| Optimal time complexity | O(2ⁿ·B log B) |
| Auxiliary space complexity | O(n+B) |
| Problem URL | [Official challenge](https://www.hackerrank.com/challenges/subset-component/problem) |
| Verification status | Verified |

## 2. Problem statement

Every selected 64-bit input value joins all vertices corresponding to its set bits. Sum the number of connected components over every subset of input positions, including the empty subset. All 64 bit positions are vertices even if they are never set.

## 3. Constraints

There are 1–20 input values from 0 through 2⁶³−1. Repeated values still occupy different positions. The answer is at most 64·2²⁰=67,108,864 and fits int.

## 4. Input and output format

### Input format

Read n and one line of n nonnegative long values.

### Output format

Return the sum of the component counts across all subsets.

### Function signature

```java
public static int findConnectedComponents(List<Long> d)
```

### Sample input

Official sample.

```text
3
2 5 9
```

### Sample output

```text
504
```

### Sample explanation

For 2, 5 and 9, value 2 contributes no edges, and 5 and 9 connect one pair each. Ignoring the optional 2, the component counts are 64,63,63,62. Doubling gives 504.

## 5. Interview explanation

The input is small enough to enumerate subsets, but rebuilding a graph for each subset would repeat a lot of work. I traverse include and exclude branches and keep a disjoint set structure for the current branch. A selected mask connects all its set-bit vertices, so a star from one set bit gives the same connectivity as adding the full clique. After the include branch, I roll back to the exact checkpoint before those unions. I use union by size without path compression, so restoring a union needs only the attached root and its size. Each leaf contributes the current number of components. A mask with fewer than two set bits cannot change connectivity; I solve that branch once and double its contribution.

## 6. Algorithmic intuition and pattern recognition

Connectivity only needs one spanning star per selected clique. Rollback reuses the unions that are common to neighboring DFS branches.

## 7. Approach 1 — Brute-force solution

### Intuition

For every subset construct the bit graph and count components from scratch.

### Algorithm

1. Enumerate all subsets of input positions.
2. For each selected mask add edges between every pair of set bits.
3. Traverse all 64 vertices and add the component count.

### Pseudocode

```text
for each subset:
    graph = empty graph on B vertices
    for selected mask: add clique on its set bits
    answer += connectedComponents(graph)
```

### Complexity

Time O(2ⁿ·nB²). Auxiliary space O(B²+n).

### Limitations

Materializing repeated cliques and rebuilding the graph duplicates work at nearly every leaf.

## 8. Approach 2 — Improved solution

Use DSU for each subset and add one star per selected mask.

Time O(2ⁿ·nB·α(B)). Auxiliary space O(n+B). This avoids explicit graph construction, but still replays selected masks from scratch for each subset.

## 9. Approach 3 — Optimal solution

### 9.1 Core insight

A successful union reduces the component count by exactly one, and its effect can be undone in reverse order.

### 9.2 Algorithm

1. Convert input values to primitive masks and initialize a 64-vertex DSU.
2. For each position, recursively visit exclusion and inclusion from the current state.
3. On inclusion connect its set bits to an anchor after recording a checkpoint.
4. Add leaf component counts and restore the DSU after returning from each inclusion.

### 9.3 Data structure selection

Union by size keeps trees shallow without modifying extra pointers. A history entry stores the attached root, and the number of live successful unions gives the component subtraction.

### 9.4 Pseudocode

```text
dfs(i):
    if i == n: return B-historySize
    if mask[i] has fewer than two bits: return 2*dfs(i+1)
    skip = dfs(i+1)
    checkpoint = historySize
    union all bit vertices of mask[i] with its first bit
    take = dfs(i+1)
    rollback(checkpoint)
    return skip+take
```

### 9.5 Algorithm visualization

Section 12 traces the leaf counts for two overlapping selected masks.

## 10. Optimal Java code solution

Replace the supplied `Result` class with the class below. Put its imports with the starter imports and retain the supplied driver.

```java
import java.util.*;

class Result {
    public static int findConnectedComponents(List<Long> d) {
        long[] masks = new long[d.size()];
        int index = 0;
        for (long value : d) {
            masks[index++] = value;
        }
        return count(masks, 0, new Forest());
    }

    private static int count(long[] masks, int index, Forest forest) {
        if (index == masks.length) {
            return forest.components();
        }
        if (Long.bitCount(masks[index]) < 2) {
            return 2 * count(masks, index + 1, forest);
        }

        int exclude = count(masks, index + 1, forest);
        int checkpoint = forest.checkpoint();
        long mask = masks[index];
        int anchor = Long.numberOfTrailingZeros(mask);
        for (long rest = mask & (mask - 1); rest != 0; rest &= rest - 1) {
            forest.union(anchor, Long.numberOfTrailingZeros(rest));
        }
        int include = count(masks, index + 1, forest);
        forest.restore(checkpoint);
        return exclude + include;
    }

    private static class Forest {
        private final int[] parent = new int[Long.SIZE];
        private final int[] size = new int[Long.SIZE];
        private final int[] detached = new int[Long.SIZE - 1];
        private int changes;

        Forest() {
            for (int i = 0; i < parent.length; i++) {
                parent[i] = i;
                size[i] = 1;
            }
        }

        int checkpoint() {
            return changes;
        }

        int components() {
            return Long.SIZE - changes;
        }

        private int root(int node) {
            while (node != parent[node]) {
                node = parent[node];
            }
            return node;
        }

        void union(int a, int b) {
            int u = root(a);
            int v = root(b);
            if (u == v) {
                return;
            }
            if (size[u] < size[v]) {
                int swap = u;
                u = v;
                v = swap;
            }
            detached[changes++] = v;
            parent[v] = u;
            size[u] += size[v];
        }

        void restore(int checkpoint) {
            while (changes > checkpoint) {
                int v = detached[--changes];
                size[parent[v]] -= size[v];
                parent[v] = v;
            }
        }
    }
}
```

## 11. Code walkthrough

- Iterating rest &= rest−1 visits exactly the remaining set bits.
- History stores only successful unions, so its length cannot exceed B−1 on a branch.
- Rollback detaches in LIFO order, after later changes have been restored.

## 12. Detailed dry run

### Input

```text
2
3 6
```

### Initial state

The graph has 64 isolated vertices. Value 3 joins bits 0 and 1; value 6 joins bits 1 and 2.

### Step-by-step execution

| Step | Current element/state | Operation | Updated state | Result |
|---:|---|---|---|---|
| 1 | Exclude 3, exclude 6 | No union | 64 components | 64 |
| 2 | Exclude 3, include 6 | Join bits 1 and 2 | 63 components | 127 |
| 3 | Include 3, exclude 6 | After rollback, join bits 0 and 1 | 63 components | 190 |
| 4 | Include both | Join the first pair to bit 2 | 62 components | 252 |

### Final output

```text
252
```

## 13. Proof of correctness

Inside a selected mask, the complete graph on its set bits and a star have identical connectivity. Adding either to any current graph therefore produces the same component partition. The DFS state at each call contains exactly the unions from selected earlier masks: exclusion leaves it unchanged and inclusion adds precisely that mask. Rollback restores parent pointers and sizes in reverse order, maintaining the invariant between sibling branches. Every subset appears once unless a no-edge mask combines two identical branches by doubling, preserving their multiplicities. The leaf counts therefore sum to the requested answer.

## 14. Time and space complexity analysis

### Time complexity

n is the mask count and B is the bit width, fixed at 64. The DFS has O(2ⁿ) nodes and each inclusion can attempt O(B) unions, each with O(log B) finds via union by size.

### Space complexity

The input mask copy and recursion depth use O(n). The DSU and at most B−1 live changes take O(B), total O(n+B).

### Approach comparison

| Approach | Time | Auxiliary space | Trade-off |
|---|---|---|---|
| Baseline | O(2ⁿ·nB²) | O(B²+n) | Exact small-case graph oracle |
| Rebuild DSU per subset | O(2ⁿ·nB·α(B)) | O(n+B) | Straightforward connectivity implementation |
| Recommended | O(2ⁿ·B log B) | O(n+B) | Reuses connectivity across subset branches |

## 15. Edge cases and boundary conditions

- The empty subset always contributes 64.
- A zero mask or singleton-bit mask does not join any vertices but doubles equivalent branches.
- Even the highest unset sign bit remains a graph vertex.

## 16. Test cases and expected results

The fixtures below ran locally on all three Java runtimes. Input and output cells preserve line order.

| Test case | Input | Expected output | Purpose | Verification |
|---|---|---|---|---|
| TC01 | 3<br>2 5 9 | 504<br> | Official sample | TESTED |
| TC02 | 1<br>0 | 128 | Zero mask | TESTED |
| TC03 | 1<br>9223372036854775807 | 66 | One dense mask | TESTED |
| TC04 | 2<br>3 3 | 253 | Duplicate connecting masks | TESTED |
| TC05 | 2<br>3 6 | 252 | Detailed dry run | TESTED |
| TC06 | All 20 masks dense and identical (generated) | 2097214 | All 20 masks dense and identical | TESTED |

## 17. Common mistakes and interview pitfalls

- Counting vertices only if they appear in a mask omits isolated vertices.
- Applying ordinary path compression without logging its writes breaks rollback.
- Treating equal input values as one subset decision loses distinct index subsets.

## 18. Interview follow-up questions and answers

- **Could identical masks be compressed?** Yes, group their multiplicities and weight the include branch by the number of nonempty selections of equal copies.
- **Why not join all pairs?** A star connects the same group with a linear number of edges.
- **How do you maintain exact component counts?** Each successful union eliminates one component, and each rollback restores one.

## 19. Key takeaways and revision notes

Use a spanning star for each mask and rollback to restore precisely the changes made in an inclusion branch.

- Time O(2ⁿ·B log B).
- Auxiliary space O(n+B).

## 20. References and validation status

- Official specification and Java starter. [HackerRank — Subset Component](https://www.hackerrank.com/challenges/subset-component/problem)
- **VERIFIED**. The public statement and Java submission contract agree for the implemented behavior.
- **COMPILED**. JDK 17 compiled the code in Java 8 and Java 17 release modes.
- **TESTED**. 1 official sample or worked-example fixture(s), 3 additional fixture(s), the dry run and 1 stress or numeric-width fixture(s) passed on each of Java 8, 17 and 21.
- **DIFFERENTIAL_TESTED**. 100 generated comparisons passed on each JVM with seed 1729. The reference used building each selected subset's clique edges independently and traversing components.
- HackerRank acceptance **UNVERIFIED**. No platform submission was made.
