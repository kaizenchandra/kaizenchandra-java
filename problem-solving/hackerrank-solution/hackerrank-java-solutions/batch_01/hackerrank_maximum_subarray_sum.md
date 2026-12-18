# Problem 18: Maximum Subarray Sum

## 1. Problem overview

| Attribute | Details |
|---|---|
| Problem number | 18 |
| Platform | HackerRank |
| Problem title | Maximum Subarray Sum |
| Difficulty | Hard |
| Category | Prefix sums |
| Primary pattern | Ordered prefix residues |
| Secondary patterns | Successor lookup |
| Data structures | TreeSet of long residues |
| Programming language | Java |
| Java compatibility | Java 17 target. Execution checked on Java 8, 17 and 21. |
| Optimal time complexity | O(n log n) |
| Auxiliary space complexity | O(n) |
| Problem URL | [Official HackerRank challenge](https://www.hackerrank.com/challenges/maximum-subarray-sum/problem) |
| Verification status | Verified |

## 2. Problem statement

For each case find the largest value of sum(subarray) modulo m over all nonempty contiguous subarrays.

## 3. Constraints

- 2 ≤ n ≤ 100,000 per case.
- 1 ≤ m ≤ 10¹⁴.
- 1 ≤ a[i] ≤ 10¹⁸.
- The sum of n over all cases is 2 through 500,000.

Even long cannot hold every raw prefix sum. Maintain residues at each step and add only a[i] modulo m. An ordered data structure avoids scanning all earlier prefixes for each end.

## 4. Input and output format

### Input format

Read q. For each case read n and m, then n values.

### Output format

Return the maximum residue as long.

### Function signature


```java
public static long maximumSum(List<Long> a, long m)
```

The first official example is shown below.

### Sample input


```text
1
5 7
3 3 9 9 5
```

### Sample output


```text
6
```

### Sample explanation

The first two values sum to 6 and have residue 6 modulo 7, which attains the maximum possible residue.

## 5. Interview explanation

For a subarray ending here, I subtract an earlier prefix from the current prefix and take the result modulo m. Keeping only residues prevents overflow. When the earlier residue is no larger than the current one, subtraction cannot improve on subtracting zero. When it is larger, subtraction wraps around, and the best result comes from the smallest earlier residue strictly above the current one. A balanced search tree gives that successor in logarithmic time. I query before inserting the current prefix so that only earlier positions participate. The largest candidate across all endings is the answer. This takes O(n log n) time and O(n) extra space. A quick check is modulus ten with input six followed by seven. The current prefix residue is three, and the earlier six gives a wrapped difference of seven.

## 6. Algorithmic intuition and pattern recognition

A modular objective can benefit from wrapping. An ordered successor query finds the smallest positive gap across the wrap boundary.

## 7. Approach 1 — Brute-force solution

### Intuition

Scan all nonempty contiguous intervals.

### Algorithm

1. Choose a left endpoint.
2. Extend one element at a time and update a reduced running sum.
3. Compare each residue with the best.

### Pseudocode


```text
for each left index:
    residue = 0
    for each right >= left:
        residue = (residue + a[right] % m) % m
        best = max(best, residue)
return best
```

### Complexity

- Time O(n²).
- Auxiliary space O(1).

### Limitations

Too many intervals at n = 100,000.

## 8. Approach 2 — Improved solution

A sorted array of earlier residues supports a binary-search successor, but inserting can shift O(n) entries. A balanced tree makes both operations logarithmic.

## 9. Approach 3 — Optimal solution

### 9.1 Core insight

For current residue p, use 0 as the best non-wrapping predecessor or the least earlier value strictly above p for a wrapping candidate.

### 9.2 Algorithm

1. Initialize the ordered set with residue zero.
2. Update the prefix using the next value reduced modulo m.
3. Compare p and the wrapped value from the strict successor when present.
4. Insert the new prefix. Return immediately upon reaching m − 1.

### 9.3 Data structure selection

TreeSet stores exactly the distinct earlier residues and supports `higher`. Equal residues are interchangeable for the maximum.

### 9.4 Pseudocode


```text
seen = {0}; p = 0; best = 0
for value in a:
    p = (p + value % m) % m
    best = max(best, p)
    if seen has successor s > p: best = max(best, m - (s - p))
    if best == m - 1: return best
    insert p
return best
```

### 9.5 Algorithm visualization

The state transitions are shown in the dry-run table in section 12.

## 10. Optimal Java code solution

Replace the starter `Result` class with this class. Keep the supplied `Solution` driver. 


```java
import java.util.List;
import java.util.TreeSet;

class Result {
    public static long maximumSum(List<Long> a, long m) {
        TreeSet<Long> seen = new TreeSet<>();
        seen.add(0L);
        long prefix = 0;
        long best = 0;
        for (long value : a) {
            prefix = (prefix + value % m) % m;
            best = Math.max(best, prefix);
            Long successor = seen.higher(prefix);
            if (successor != null) {
                best = Math.max(best, m - (successor - prefix));
            }
            if (best == m - 1) {
                return best;
            }
            seen.add(prefix);
        }
        return best;
    }
}
```

## 11. Code walkthrough

Taking modulus on the incoming value limits the sum to less than 2m. A larger prior residue yields a positive wrapped result without using Java’s negative-remainder behavior.

## 12. Detailed dry run

### Input


```text
1
4 10
6 7 4 1
```

### Initial state

prefix=0, best=0, and seen={0}.

### Step-by-step execution

| Value | New p | Earlier strict successor | Wrapped candidate | Best |
|---|---|---|---|---|
| 6 | 6 | none | — | 6 |
| 7 | 3 | 6 | 7 | 7 |
| 4 | 7 | none | — | 7 |
| 1 | 8 | none | — | 8 |

### Final output


```text
8
```

## 13. Proof of correctness

Before each element, the tree contains exactly the prefix residues ending before it, including the empty prefix. Any subarray ending at this element has residue (p − s) modulo m for one such prefix. For s ≤ p, zero gives the largest value p. For s > p, m − (s − p) decreases as s increases, so the strict successor gives the best wrapped value. The maximum of those cases is therefore exact for the endpoint. Accumulating across endpoints, or stopping at the global bound m − 1, returns the optimum.

## 14. Time and space complexity analysis

Let n be length of a case.

### Time complexity

Each step uses O(log n) ordered operations and constant arithmetic. Worst-case total is O(n log n), with early exit possible.

### Space complexity

At most n + 1 distinct residues are stored. The input list and constant-size output are separate.

### Approach comparison

| Approach | Time complexity | Auxiliary space | Advantages | Limitations |
|---|---|---|---|---|
| Baseline | O(n²) | O(1) | Simple reference computation | Too many intervals at n = 100,000. |
| Recommended | O(n log n) | O(n) | Computes maximum wrapping candidate in logarithmic time | Boxed balanced tree nodes |

## 15. Edge cases and boundary conditions

- For m = 1 every residue is zero.
- Repeated prefix residues can share a tree key.
- Very large raw values are reduced before addition.
- An optimum may come from wrapping.

## 16. Test cases and expected results

A slash in the input or output column separates lines. Every listed case was executed locally through the HackerRank Java 8 starter driver. Additional examples were independently derived before execution.

| Test case | Input | Expected output | Purpose | Verification |
|---|---|---|---|---|
| TC01 | `1 / 5 7 / 3 3 9 9 5` | `6` | Official sample 1 | TESTED |
| TC02 | `1 / 2 1 / 1 1` | `0` | Minimum length with modulus one | TESTED |
| TC03 | `1 / 2 10 / 6 7` | `7` | Wrap improves over both prefixes | TESTED |
| TC04 | `1 / 3 10 / 10 10 10` | `0` | Repeated prefix residue | TESTED |
| TC05 | `1 / 2 100000000000000 / 1000000000000000000 999999999999999999` | `99999999999999` | Large values and modulus | TESTED |

## 17. Common mistakes and interview pitfalls

- Use higher for a strictly larger residue.
- Adding raw values repeatedly can overflow before reduction.
- Use a TreeSet, since an unordered set cannot find the successor.

## 18. Interview follow-up questions and answers

- Can a small fixed modulus improve the solution? A Fenwick tree or a bitmap-style rank structure can exploit the bounded residue domain.
- How can you return endpoints? Associate a witness index with each residue and track the winning prefix pair.
- Can one query be streamed? Yes, retain residues and the best seen so far.

## 19. Key takeaways and revision notes

Maximizing a wrapped difference means minimizing the positive successor gap. Time O(n log n), auxiliary space O(n).

## 20. References and validation status

- Specification **VERIFIED**. The canonical challenge page supplies the statement, constraints, samples, and Java 8 starter. [HackerRank challenge](https://www.hackerrank.com/challenges/maximum-subarray-sum/problem).
- Java **COMPILED**. JDK 17 built the assembled starter with both `--release 8` and `--release 17`. The Java 8 build ran on JDK 8. The Java 17 build ran on JDK 17 and JDK 21.
- Official samples **TESTED**. 1 official sample input/output sets passed.
- Additional cases **TESTED**. 4 table cases and the dry run passed. 1 stress cases passed.
- Differential testing **DIFFERENTIAL_TESTED**. 100 generated stdin cases matched an independent reference using seed 1729. Reference method — Enumerating all intervals with arbitrary-precision raw sums.
- HackerRank submission **UNVERIFIED**. No submission was made.
- Java reference. [Java 17 TreeSet.higher contract](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/util/TreeSet.html#higher(E)).
