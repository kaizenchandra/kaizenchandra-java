# Problem 118: Bead Ornaments

## 1. Problem overview

| Attribute | Details |
|---|---|
| Problem number | 118 |
| Platform | HackerRank |
| Problem title | Bead Ornaments |
| Difficulty | Advanced |
| Category | Mathematics |
| Primary pattern | Weighted Cayley counting with Prüfer sequences |
| Secondary patterns | Modular exponentiation, tree contraction |
| Data structures | Scalar modular products |
| Programming language | Java |
| Java compatibility | Java 17 target, tested on Java 8, 17 and 21 |
| Optimal time complexity | O(k log(B+1) + log(k+1)) |
| Auxiliary space complexity | O(1) |
| Problem URL | [Official challenge](https://www.hackerrank.com/challenges/beadornaments/problem) |
| Verification status | Verified |

## 2. Problem statement

Beads are distinct even within one color. Process colors in consecutive blocks. A color’s first bead attaches to any existing bead if the ornament already exists, and each later bead of that color attaches to an earlier bead of the same color. Count distinct sets of bead-to-bead links modulo 1,000,000,007.

## 3. Constraints

There are 1–20 cases, 1–10 colors per case, and 1–30 beads of each color. Products grow quickly even at these sizes, so reduce long products modulo 1,000,000,007.

## 4. Input and output format

### Input format

Read T, then the number of colors and their bead counts for each case.

### Output format

Return the number of distinct ornaments modulo 1,000,000,007 as int.

### Function signature

```java
public static int beadOrnaments(List<Integer> b)
```

### Sample input

Official sample.

```text
5
2
2 1
2
2 2
1
4
2
3 1
5
1 1 1 1 1
```

### Sample output

```text
2
4
16
9
125
```

### Sample explanation

[2,1] gives two choices for the cross-color endpoint. [2,2] gives four endpoint choices. Four beads of one color give 4²=16 trees. [3,1] gives 3 internal shapes times 3 endpoints, and five singleton colors give 5³=125.

## 5. Interview explanation

The construction produces a tree where each color induces a connected subtree. Conversely any such tree can be built by rooting the contracted color tree, processing parent colors first, and adding the beads of each color in rooted order. I can count the internal trees using Cayley’s formula, then count the cross-color links separately. A color of degree d in the contracted tree has b to the d endpoint choices. In a Prüfer sequence that color’s degree equals one plus its occurrence count. Summing these weights across all sequences gives the product of the b values times the total bead count to the number of colors minus two. I combine that with the internal counts and handle a single color directly. The implementation evaluates that simplified formula with modular exponentiation. With a single bead, the answer is one because the empty set of threads is a valid ornament.

## 6. Algorithmic intuition and pattern recognition

A bead-level tree decomposes uniquely into each color’s internal tree, a tree linking colors, and endpoint choices. Prüfer encoding turns the weighted sum over shapes into a product of independent choices.

## 7. Approach 1 — Brute-force solution

### Intuition

Enumerate all trees on individual beads, then keep only trees where every color induces a connected subtree.

### Algorithm

1. List all bead-level Prüfer sequences.
2. Decode each into a labeled tree.
3. Count the trees whose same-color induced subgraphs are connected.

### Pseudocode

```text
for code in bead labels repeated Btotal-2 times:
    tree = decode(code)
    if every color class is connected in tree: answer++
```

### Complexity

Time O(Btotal^Btotal log(Btotal+1)). Auxiliary space O(Btotal).

### Limitations

Enumerating labeled trees is feasible only for very few beads.

## 8. Approach 2 — Improved solution

Enumerate just the color-level tree codes. Weight each tree by its endpoint choices and multiply by the product of internal tree counts.

Time O(k^(k−1) + k log(B+1)) for k≥2. Auxiliary space O(k). This removes bead-level enumeration but still visits k^(k−2) color trees.

## 9. Approach 3 — Optimal solution

### 9.1 Core insight

For k≥2 the internal-tree and cross-edge factors simplify to total^(k−2) times the product of bᵢ^(bᵢ−1). A singleton color contributes one internally.

### 9.2 Algorithm

1. For one color use its Cayley count with the singleton case explicit.
2. For several colors accumulate the bead total and product of bᵢ^(bᵢ−1).
3. Multiply by total^(k−2) using modular exponentiation.

### 9.3 Data structure selection

Scalar counters suffice because the formula uses only the sum of bead counts and a product of independently computed factors.

### 9.4 Pseudocode

```text
if k == 1: return 1 if b[0]==1 else powmod(b[0], b[0]-2)
ways = product(powmod(size, size-1) for size in b)
return ways * powmod(sum(b), k-2) modulo M
```

### 9.5 Algorithm visualization

Section 12 traces how each color contributes its internal and endpoint factors.

## 10. Optimal Java code solution

Replace the supplied `Result` class with the class below. Put its imports with the starter imports and retain the supplied driver.

```java
import java.util.*;

class Result {
    private static final long MOD = 1_000_000_007L;

    public static int beadOrnaments(List<Integer> b) {
        if (b.size() == 1) {
            int beads = b.get(0);
            return beads == 1 ? 1 : (int) power(beads, beads - 2);
        }

        int totalBeads = 0;
        long ways = 1;
        for (int beads : b) {
            totalBeads += beads;
            ways = ways * power(beads, beads - 1) % MOD;
        }
        return (int) (ways * power(totalBeads, b.size() - 2) % MOD);
    }

    private static long power(long base, int exponent) {
        long result = 1;
        while (exponent > 0) {
            if ((exponent & 1) == 1) {
                result = result * base % MOD;
            }
            base = base * base % MOD;
            exponent >>= 1;
        }
        return result;
    }
}
```

## 11. Code walkthrough

- The one-color branch avoids raising a base to a negative exponent.
- Each multi-color factor already includes the endpoint choice contributed by the degree's one fixed term.
- power repeatedly squares modular factors while consuming bits of the nonnegative exponent.

## 12. Detailed dry run

### Input

```text
1
3
2 3 1
```

### Initial state

There are three colors with 2, 3 and 1 beads. Total beads and accumulated product start at 0 and 1.

### Step-by-step execution

| Step | Current element/state | Operation | Updated state | Result |
|---:|---|---|---|---|
| 1 | Color size 2 | Multiply by 2¹ | Total 2, product 2 | 2 |
| 2 | Color size 3 | Multiply by 3² | Total 5, product 18 | 18 |
| 3 | Color size 1 | Multiply by 1⁰ | Total 6, product 18 | 18 |
| 4 | Three-color factor | Multiply by 6¹ | Product 108 mod M | 108 |

### Final output

```text
108
```

## 13. Proof of correctness

Every new bead adds one edge to the existing tree. The same-color attachments make each color induce a tree, and contracting color subtrees gives a tree on colors. Conversely root that color tree and process parents before children. For each color start with the endpoint of its edge to the parent, then add its other beads outward in their internal tree. This realizes each eligible edge set.

By the Prüfer bijection there are bᵢ^(bᵢ−2) labeled internal trees for bᵢ≥2 and one for a singleton. A contracted tree of degrees dᵢ has ∏bᵢ^dᵢ endpoint assignments. Every color occurs dᵢ−1 times in its Prüfer sequence, so summing endpoint weights gives (∏bᵢ)(∑bᵢ)^(k−2). The choices are independent and uniquely recoverable from the final tree. Combining factors yields the formula.

## 14. Time and space complexity analysis

### Time complexity

k is the number of colors, B is the maximum number of beads of one color and Btotal is the total. Binary exponentiation takes O(log(B+1)) per color and O(log(k+1)) for the last factor.

### Space complexity

The input list is supplied. Scalar arithmetic and modular exponentiation use O(1) auxiliary space.

### Approach comparison

| Approach | Time | Auxiliary space | Trade-off |
|---|---|---|---|
| Baseline | O(Btotal^Btotal log(Btotal+1)) | O(Btotal) | Enumerates distinct edge sets directly |
| Weighted color-tree enumeration | O(k^(k−1) + k log(B+1)) for k≥2 | O(k) | Aggregates bead labels, still exponential in colors |
| Recommended | O(k log(B+1) + log(k+1)) | O(1) | Counts weighted labeled trees without generating them |

## 15. Edge cases and boundary conditions

- A single bead gives one ornament.
- Two colors have exactly one cross-color edge in every valid ornament.
- All singleton colors reduce to the ordinary Cayley count on the color labels.

## 16. Test cases and expected results

The fixtures below ran locally on all three Java runtimes. Input and output cells preserve line order.

| Test case | Input | Expected output | Purpose | Verification |
|---|---|---|---|---|
| TC01 | 5<br>2<br>2 1<br>2<br>2 2<br>1<br>4<br>2<br>3 1<br>5<br>1 1 1 1 1 | 2<br>4<br>16<br>9<br>125 | Official sample | TESTED |
| TC02 | 1<br>1<br>1 | 1 | Single bead | TESTED |
| TC03 | 1<br>2<br>1 1 | 1 | Two singleton colors | TESTED |
| TC04 | 1<br>2<br>3 2 | 18 | Two colors with repeated beads | TESTED |
| TC05 | 1<br>3<br>2 3 1 | 108 | Detailed dry run | TESTED |
| TC06 | Largest one-color count modulo the modulus (generated) | 428755556 | Largest one-color count modulo the modulus | TESTED |

## 17. Common mistakes and interview pitfalls

- Counting construction orders overcounts the same final edge set.
- Counting only the color tree omits both bead endpoint choices and internal trees.
- Computing b^(b−2) for one bead without handling the exponent is invalid.

## 18. Interview follow-up questions and answers

- **What if beads of the same color were indistinguishable?** The labeling count would no longer apply. Isomorphism classes would need separate treatment.
- **What if an inter-color endpoint could be reused?** It can already be reused. Each incident thread chooses its endpoint independently.
- **Why does the one-color branch differ?** There is no contracted edge or color Prüfer sequence, so only the internal tree count remains.

## 19. Key takeaways and revision notes

Contract the monochromatic trees and sum cross-edge endpoint weights by counting Prüfer-sequence occurrences.

- Time O(k log(B+1) + log(k+1)).
- Auxiliary space O(1).

## 20. References and validation status

- Official specification and Java starter. [HackerRank — Bead Ornaments](https://www.hackerrank.com/challenges/beadornaments/problem)
- **VERIFIED**. The public statement and Java submission contract agree for the implemented behavior.
- **COMPILED**. JDK 17 compiled the code in Java 8 and Java 17 release modes.
- **TESTED**. 1 official sample fixture(s), 3 additional fixture(s), the dry run and 1 stress or numeric-width fixture(s) passed on each of Java 8, 17 and 21.
- **DIFFERENTIAL_TESTED**. 100 generated comparisons passed on each JVM with seed 1729. The reference used explicit labeled Prüfer decoding on the individual beads and counting within-color edges.
- HackerRank acceptance **UNVERIFIED**. No platform submission was made.
