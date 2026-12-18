# Problem 157: Xor-sequence

## 1. Problem overview

| Attribute | Details |
|---|---|
| Problem number | 157 |
| Platform | HackerRank |
| Problem title | Xor-sequence |
| Difficulty | Medium |
| Category | Bit manipulation |
| Primary pattern | XOR-of-prefixes via period eight |
| Secondary patterns | Prefix cancellation, periodic bit patterns |
| Data structures | Scalar long values and a residue switch |
| Programming language | Java |
| Java compatibility | Java 17 target, tested on Java 8, 17 and 21 |
| Optimal time complexity | O(1) per query |
| Auxiliary space complexity | O(1) |
| Problem URL | [Official challenge](https://www.hackerrank.com/challenges/xor-se/problem) |
| Verification status | Verified |

## 2. Problem statement

Define A[0]=0 and A[i]=A[i−1] xor i. For each inclusive range [l,r], return the XOR of A[l] through A[r].

## 3. Constraints

There are 1–100,000 queries, with 1≤l≤r≤10¹⁵. Computing the sequence explicitly is infeasible. All index arithmetic and XOR values fit long.

## 4. Input and output format

### Input format

Read q followed by q pairs l r.

### Output format

Return one long XOR value per query.

### Function signature

```java
static long xorSequence(long l, long r)
```

### Sample input

Official sample.

```text
3
2 4
2 8
5 9
```

### Sample output

```text
7
9
15
```

### Sample explanation

A[2], A[3] and A[4] are 3, 0 and 4, giving 7. Applying the same inclusive XOR to the next two sample intervals yields 9 and 15.

## 5. Interview explanation

I use the fact that XOR cancels equal terms, so the answer for l through r is a prefix XOR through r xor a prefix XOR through l minus one. The entries A themselves are cumulative XORs of integers. Their pattern for indices 4j through 4j plus 3 is 4j, 1, 4j plus 3, and 0. Those four values XOR to 2, so two whole four-element blocks cancel when I build the second prefix. I only need the final index modulo eight to decide the closed form for that prefix, including a few cases where the value contains the original index. This gives constant work per query even near 10 to the fifteenth.

## 6. Algorithmic intuition and pattern recognition

There are two XOR accumulations. The first is the ordinary cumulative XOR pattern, and grouping its results makes the second cheap.

## 7. Approach 1 — Brute-force solution

### Intuition

Generate A[i] through r and XOR the entries belonging to the requested range.

### Algorithm

1. Start A[0] at zero.
2. Generate each next entry by XOR with its index.
3. Accumulate generated entries with index at least l.

### Pseudocode

```text
for i = 1..r:
    A = A xor i
    if i >= l: result = result xor A
```

### Complexity

Time O(r). Auxiliary space O(1).

### Limitations

One query can have trillions of entries before or in its interval.

## 8. Approach 2 — Improved solution

Compute each A[i] from the ordinary modulo-four cumulative XOR pattern, then iterate only l through r.

Time O(r−l+1). Auxiliary space O(1). This skips the prefix work but can still traverse an enormous interval.

## 9. Approach 3 — Optimal solution

### 9.1 Core insight

Two aligned four-entry blocks of A cancel in the outer prefix, leaving just eight residue cases.

### 9.2 Algorithm

1. Define a function for the XOR of A[0] through A[index].
2. Use the low three index bits to select the residue case.
3. XOR the prefixes ending at r and l−1.

### 9.3 Data structure selection

No table of sequence values is stored. A switch evaluates the established residue pattern directly.

### 9.4 Pseudocode

```text
F(index):
    residue 0 or 1 -> index
    residue 2 or 3 -> 2
    residue 4 or 5 -> index+2
    residue 6 or 7 -> 0
return F(r) xor F(l-1)
```

### 9.5 Algorithm visualization

Section 12 traces the two prefix computations for an interval crossing an eight-index boundary.

## 10. Optimal Java code solution

Paste the method into the supplied `Solution` class, retaining the input and output driver.

```java
static long xorSequence(long l, long r) {
    return prefixXor(l - 1) ^ prefixXor(r);
}

private static long prefixXor(long index) {
    switch ((int) (index & 7)) {
        case 0:
        case 1:
            return index;
        case 2:
        case 3:
            return 2;
        case 4:
        case 5:
            return index + 2;
        default:
            return 0;
    }
}
```

## 11. Code walkthrough

- index & 7 chooses the residue without narrowing the large input index first.
- The switch preserves index-dependent values in the relevant cases.
- The result includes both boundary indices through prefix cancellation.

## 12. Detailed dry run

### Input

```text
1
6 10
```

### Initial state

The required endpoints are r=10 and l−1=5.

### Step-by-step execution

| Step | Current element/state | Operation | Updated state | Result |
|---:|---|---|---|---|
| 1 | F(10) | Residue 2 | Prefix value 2 | 2 |
| 2 | F(5) | Residue 5 | Prefix value 7 | 7 |
| 3 | Range result | 2 xor 7 | Repeated earlier terms cancel | 5 |

### Final output

```text
5
```

## 13. Proof of correctness

Every block of four successive integers starting at a multiple of four XORs to zero. Consequently A entries in block j are [4j,1,4j+3,0]. Their XOR is 2 since the two larger values differ only in their last two bits. A pair of aligned blocks XORs to zero, leaving only the partial eight-entry group. Accumulating within it gives the eight residue cases in the code. In F(r) xor F(l−1), every term before l appears twice and cancels, leaving precisely the required interval.

## 14. Time and space complexity analysis

### Time complexity

Each query uses two constant-time lookups and a single XOR. Time is O(1) per query or O(q) for q queries.

### Space complexity

Only scalar longs are used, O(1) auxiliary space.

### Approach comparison

| Approach | Time | Auxiliary space | Trade-off |
|---|---|---|---|
| Baseline | O(r) | O(1) | Literal recurrence for small indices |
| Direct per-index cumulative XOR | O(r−l+1) | O(1) | Avoids generating values before l |
| Recommended | O(1) per query | O(1) | Independent of the interval length |

## 15. Edge cases and boundary conditions

- l=1 uses F(0)=0.
- When l=r the result is exactly A[l].
- An interval spanning many complete groups does not require enumerating them.

## 16. Test cases and expected results

The fixtures below ran locally on all three Java runtimes. Input and output cells preserve line order.

| Test case | Input | Expected output | Purpose | Verification |
|---|---|---|---|---|
| TC01 | 3<br>2 4<br>2 8<br>5 9 | 7<br>9<br>15 | Official sample | TESTED |
| TC02 | 3<br>3 5<br>4 6<br>15 20 | 5<br>2<br>22 | Official sample | TESTED |
| TC03 | 1<br>1 1 | 1 | First element | TESTED |
| TC04 | 1<br>7 7 | 0 | Single index with zero A | TESTED |
| TC05 | 1<br>1 8 | 8 | Full eight-boundary range | TESTED |
| TC06 | 1<br>6 10 | 5 | Detailed dry run | TESTED |
| TC07 | Largest endpoint and adjacent boundary prefix (generated) | 1000000000000000 | Largest endpoint and adjacent boundary prefix | TESTED |

## 17. Common mistakes and interview pitfalls

- Using ordinary range XOR of the values l through r misses the A recurrence.
- Subtracting prefix XORs instead of XORing them gives the wrong cancellation.
- Using int truncates valid index bits.

## 18. Interview follow-up questions and answers

- **Why do the values not simply repeat every eight positions?** Complete groups cancel, but some partial prefixes still depend on the high bits of the index.
- **Can this be generalized to other cumulative operations?** An invertible operation may support range extraction, but the modulo-eight rule is specific to integer XOR.
- **How can you derive A[i] directly?** Cancel complete four-integer blocks and evaluate the last partial block.

## 19. Key takeaways and revision notes

Apply prefix cancellation to the second XOR level, then prove the eight-case formula from pairs of four-value blocks.

- Time O(1) per query.
- Auxiliary space O(1).

## 20. References and validation status

- Official specification and Java starter. [HackerRank — Xor-sequence](https://www.hackerrank.com/challenges/xor-se/problem)
- **VERIFIED**. The public statement and Java submission contract agree for the implemented behavior.
- **COMPILED**. JDK 17 compiled the code in Java 8 and Java 17 release modes.
- **TESTED**. 2 official sample or worked-example fixture(s), 3 additional fixture(s), the dry run and 1 stress or numeric-width fixture(s) passed on each of Java 8, 17 and 21.
- **DIFFERENTIAL_TESTED**. 100 generated comparisons passed on each JVM with seed 1729. The reference used literal recurrence simulation and inclusive XOR over the requested entries.
- HackerRank acceptance **UNVERIFIED**. No platform submission was made.
