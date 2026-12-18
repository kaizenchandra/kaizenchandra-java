# Problem 17: Triple sum

## 1. Problem overview

| Attribute | Details |
|---|---|
| Problem number | 17 |
| Platform | HackerRank |
| Problem title | Triple sum |
| Difficulty | Medium |
| Category | Sorting and scanning |
| Primary pattern | Sorted deduplication and monotone pointers |
| Secondary patterns | Product counting |
| Data structures | Three primitive array copies |
| Programming language | Java |
| Java compatibility | Java 17 target. Execution checked on Java 8, 17 and 21. |
| Optimal time complexity | O(a log a + b log b + c log c) |
| Auxiliary space complexity | O(a + b + c) |
| Problem URL | [Official HackerRank challenge](https://www.hackerrank.com/challenges/triple-sum/problem) |
| Verification status | Verified |

## 2. Problem statement

Count distinct value triples (p,q,r) with p in the first array, q in the second and r in the third, and p ≤ q and r ≤ q. Repeated equal values do not create new triples.

## 3. Constraints

- 1 ≤ a,b,c ≤ 100,000.
- Elements are between 1 and 100,000,000.

Up to 10¹⁵ combinations can arise before imposing inequalities. Deduplication is required and the result must use long.

## 4. Input and output format

### Input format

Read the three sizes, then one line for each array in order.

### Output format

Return the count as long, using the Java 8 starter’s three int[] parameters.

### Function signature


```java
static long triplets(int[] a, int[] b, int[] c)
```

The first official example is shown below.

### Sample input


```text
3 2 3
1 3 5
2 3
1 2 3
```

### Sample output


```text
8
```

### Sample explanation

For q = 2, one distinct p and two distinct r values qualify. For q = 3, the counts are two and three. The result is 2 + 6.

## 5. Interview explanation

For a fixed middle value q, I can choose p and r independently. So I need the number of distinct entries in A that are at most q times the corresponding count in C. Checking every actual triple is unnecessary. I sort and deduplicate all three arrays, then scan the middle values in order. Each threshold is at least as large as the previous one, so two pointers can advance across the left and right arrays without moving back. Their positions give the counts for the current middle value. I add the product in long. Sorting dominates the runtime and the scan touches each distinct value once. For example, if there are three eligible left values and two right values, that threshold contributes six triples. Repeated copies of the threshold contribute no additional triples.

## 6. Algorithmic intuition and pattern recognition

An independent inequality on each side of a fixed pivot suggests multiplication. Sorting thresholds makes two rank queries monotone.

## 7. Approach 1 — Brute-force solution

### Intuition

Enumerate distinct value triples.

### Algorithm

1. Deduplicate each input into its set of values.
2. For every choice of p, q, r test the inequalities.
3. Count each successful triple.

### Pseudocode


```text
for p in unique(A), q in unique(B), r in unique(C):
    if p <= q and r <= q: answer++
```

### Complexity

- Time O(abc) expected.
- Auxiliary space O(a + b + c).

### Limitations

Cartesian product can be enormous.

## 8. Approach 2 — Improved solution

Sort and deduplicate each array. For each distinct q independently binary-search the upper-bound index in A and C, then multiply. This alternative makes threshold order irrelevant for the queries.

## 9. Approach 3 — Optimal solution

### 9.1 Core insight

Processing q in increasing order lets both counts advance monotonically.

### 9.2 Algorithm

1. Clone and sort the arrays.
2. Compact consecutive duplicate values and record the distinct prefix lengths.
3. For each distinct middle q, advance both pointers past entries ≤ q.
4. Multiply counts using long and accumulate.

### 9.3 Data structure selection

Primitive arrays preserve locality. Each copy is compacted in place, with the number of distinct entries marking the usable prefix.

### 9.4 Pseudocode


```text
sort and compact A, B, C
i = j = 0; total = 0
for q in distinct B:
    advance i while A[i] <= q
    advance j while C[j] <= q
    total += i * j using long
return total
```

### 9.5 Algorithm visualization

The state transitions are shown in the dry-run table in section 12.

## 10. Optimal Java code solution

`triplets` and its helpers belong inside the supplied `Solution` class. Put any imports above the class. 


```java
import java.util.Arrays;

static long triplets(int[] a, int[] b, int[] c) {
    int[] left = a.clone();
    int[] middle = b.clone();
    int[] right = c.clone();
    int leftCount = sortAndCompact(left);
    int middleCount = sortAndCompact(middle);
    int rightCount = sortAndCompact(right);

    int leftEligible = 0;
    int rightEligible = 0;
    long total = 0;
    for (int i = 0; i < middleCount; i++) {
        int pivot = middle[i];
        while (leftEligible < leftCount && left[leftEligible] <= pivot) {
            leftEligible++;
        }
        while (rightEligible < rightCount && right[rightEligible] <= pivot) {
            rightEligible++;
        }
        total += (long) leftEligible * rightEligible;
    }
    return total;
}

private static int sortAndCompact(int[] values) {
    Arrays.sort(values);
    int distinct = 0;
    for (int value : values) {
        if (distinct == 0 || values[distinct - 1] != value) {
            values[distinct++] = value;
        }
    }
    return distinct;
}
```

## 11. Code walkthrough

The helper writes each new sorted value into the next free slot. When the pointer loops stop, the pointer itself is the number of qualifying values. Cast one operand before multiplication.

## 12. Detailed dry run

### Input


```text
5 4 4
5 1 1 3 7
5 2 5 9
8 2 2 3
```

### Initial state

The compacted prefixes are A=[1,3,5,7], B=[2,5,9], C=[2,3,8]. Both pointers start at zero.

### Step-by-step execution

| Middle q | Eligible A | Eligible C | Product | Total |
|---|---|---|---|---|
| 2 | 1 | 1 | 1 | 1 |
| 5 | 3 | 2 | 6 | 7 |
| 9 | 4 | 3 | 12 | 19 |

### Final output


```text
19
```

## 13. Proof of correctness

Compaction preserves one representative of every input value in sorted order. After the pointer loops, each pointer is exactly the length of the corresponding prefix of values at most q. Because q never decreases, start positions inherited from earlier iterations are already eligible. Every combination of a value in each eligible prefix forms one valid triple for q, so the product is exact. Summing once per distinct q counts each triple exactly once.

## 14. Time and space complexity analysis

Let a, b and c be the three input lengths.

### Time complexity

Clone, compaction, and the pointer sweep take O(a + b + c). Primitive sorting dominates at the stated comparison-sort scale.

### Space complexity

The primitive copies use O(a + b + c) space including room for sorting implementation state. No arrays of triples are created.

### Approach comparison

| Approach | Time complexity | Auxiliary space | Advantages | Limitations |
|---|---|---|---|---|
| Baseline | O(abc) expected | O(a + b + c) | Direct counting | Cartesian product can be enormous. |
| Upper bounds | O(a log a + b log b + c log c + b log(a + 1) + b log(c + 1)) | O(a + b + c) | Independent threshold queries | Searches repeatedly |
| Recommended | O(a log a + b log b + c log c) | O(a + b + c) | Linear scan after sorting | Copies all three arrays |

## 15. Edge cases and boundary conditions

- The ranges can have no overlap and yield zero.
- Equality on both sides qualifies.
- All duplicates in each input collapse to one value.
- One product may exceed int even before summation.

## 16. Test cases and expected results

A slash in the input or output column separates lines. Every listed case was executed locally through the HackerRank Java 8 starter driver. Additional examples were independently derived before execution.

| Test case | Input | Expected output | Purpose | Verification |
|---|---|---|---|---|
| TC01 | `3 2 3 / 1 3 5 / 2 3 / 1 2 3` | `8` | Official sample 1 | TESTED |
| TC02 | `3 3 3 / 1 4 5 / 2 3 3 / 1 2 3` | `5` | Official sample 2 | TESTED |
| TC03 | `4 3 4 / 1 3 5 7 / 5 7 9 / 7 9 11 13` | `12` | Official sample 3 | TESTED |
| TC04 | `1 1 1 / 1 / 1 / 1` | `1` | Singleton equality | TESTED |
| TC05 | `1 1 1 / 2 / 1 / 1` | `0` | No eligible p | TESTED |
| TC06 | `4 3 3 / 2 2 2 2 / 2 2 2 / 1 1 1` | `1` | Many duplicates | TESTED |

## 17. Common mistakes and interview pitfalls

- Counting repeated middle values duplicates whole groups of triples.
- Use ≤ so ties are admitted.
- Cast before multiplication to avoid int overflow.

## 18. Interview follow-up questions and answers

- What if inputs are already sorted? Skip sorting and compact or skip duplicates while advancing.
- Can memory be reduced? Compact the supplied arrays in place if mutation is allowed.
- Why not a binary search per middle element? It works but repeats rank lookups for an ordered sweep.

## 19. Key takeaways and revision notes

The middle value fixes two independent prefix counts. Multiply and advance monotonically. Time O(a log a + b log b + c log c), auxiliary space O(a + b + c).

## 20. References and validation status

- Specification **VERIFIED**. The Java 8 starter uses primitive arrays. The Java 15 starter uses lists for the same challenge. This guide targets the first contract. [HackerRank challenge](https://www.hackerrank.com/challenges/triple-sum/problem).
- Java **COMPILED**. JDK 17 built the assembled starter with both `--release 8` and `--release 17`. The Java 8 build ran on JDK 8. The Java 17 build ran on JDK 17 and JDK 21.
- Official samples **TESTED**. 3 official sample input/output sets passed.
- Additional cases **TESTED**. 3 table cases and the dry run passed. 1 stress cases passed.
- Differential testing **DIFFERENTIAL_TESTED**. 100 generated stdin cases matched an independent reference using seed 1729. Reference method — Enumerating distinct value triples using input sets.
- HackerRank submission **UNVERIFIED**. No submission was made.
- Java reference. [Java 17 primitive array sorting](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/util/Arrays.html#sort(int%5B%5D)).
