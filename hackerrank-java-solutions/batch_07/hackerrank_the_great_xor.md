# Problem 175: The Great XOR

## 1. Problem overview

| Attribute | Details |
|---|---|
| Problem number | 175 |
| Platform | HackerRank |
| Problem title | The Great XOR |
| Difficulty | Medium |
| Category | Bit manipulation |
| Primary pattern | Count by the highest flipped bit |
| Secondary patterns | Masked binary complement |
| Data structures | Scalar long values |
| Programming language | Java |
| Java compatibility | Java 17 target, tested on Java 8, 17 and 21 |
| Optimal time complexity | O(1) |
| Auxiliary space complexity | O(1) |
| Problem URL | [Official challenge](https://www.hackerrank.com/challenges/the-great-xor/problem) |
| Verification status | Verified |

## 2. Problem statement

For each positive x, count integers a satisfying 0<a<x and (a XOR x)>x.

## 3. Constraints

There are 1–100,000 queries and x is at most 10¹⁰. Some valid counts exceed signed int, so the function returns long.

## 4. Input and output format

### Input format

Read q and then one long x on each line.

### Output format

Return the count as long, one line per query.

### Function signature

```java
public static long theGreatXor(long x)
```

### Sample input

Official sample.

```text
2
2
10
```

### Sample output

```text
1
5
```

### Sample explanation

For x=2, only a=1 gives a larger XOR. For x=10, the zero-bit positions below the highest set bit contribute four and one choices, for a total of five.

## 5. Interview explanation

An XOR with a changes exactly the positions where a has one bits. Comparing the result with x is decided by the highest bit that changes. If x already has a one at that position, the change decreases x. If x has a zero there, setting it makes the XOR larger. A successful highest flipped bit must be below x's own highest set bit, and picking such a bit also ensures a is smaller than x. For a zero at position p, there are two to the p ways to choose the lower bits of a. Different highest-bit choices are disjoint. Adding those powers of two produces the low-bit complement of x, so I can compute all contributions with one mask.

## 6. Algorithmic intuition and pattern recognition

An integer comparison is determined by the highest differing bit. Count candidates by that bit rather than by enumerating their values.

## 7. Approach 1 — Brute-force solution

### Intuition

Test every a from 1 to x−1.

### Algorithm

1. Generate all smaller positive integers.
2. Compute a xor x for each.
3. Count the values that exceed x.

### Pseudocode

```text
for a in 1..x-1:
    if (a XOR x)>x: count++
```

### Complexity

Time O(x). Auxiliary space O(1).

### Limitations

x may be ten billion for each query.

## 8. Approach 2 — Improved solution

Inspect all bit positions below the highest set bit and add 2ᵖ for each zero bit.

Time O(log x+1). Auxiliary space O(1). This is already fast. The sum is itself a bit mask, so the code uses a masked complement instead of a bit loop.

## 9. Approach 3 — Optimal solution

### 9.1 Core insight

Below the highest set bit, the binary complement of x places a contribution of 2ᵖ at every eligible bit p.

### 9.2 Algorithm

1. Find the highest set bit of x.
2. Subtract one to obtain a mask of just the lower bits.
3. Complement x, intersect it with the lower mask, and return the result.

### 9.3 Data structure selection

Long holds the input, the bit mask and the count without signed-int overflow.

### 9.4 Pseudocode

```text
top = highestOneBit(x)
return complement(x) AND (top-1)
```

### 9.5 Algorithm visualization

Section 12 traces how eligible zero positions contribute nonoverlapping classes of candidates.

## 10. Optimal Java code solution

Replace the supplied `Result` class with the class below. Put its imports with the starter imports and retain the supplied driver.

```java
class Result {
    public static long theGreatXor(long x) {
        long top = Long.highestOneBit(x);
        long lowerMask = top - 1;
        return ~x & lowerMask;
    }
}
```

## 11. Code walkthrough

- The complement alone would set unrelated higher bits.
- top−1 keeps exactly the bit positions below x's top one.
- The resulting numeric mask equals the sum of the relevant powers of two.

## 12. Detailed dry run

### Input

```text
1
18
```

### Initial state

18 in binary is 10010, with top mask 10000.

### Step-by-step execution

| Step | Current element/state | Operation | Updated state | Result |
|---:|---|---|---|---|
| 1 | Build lower mask | 16−1 gives 01111 | Consider positions 3 through 0 | — |
| 2 | Zero bits of x | Lower complement is 01101 | Contributions 8,4,1 | 13 |
| 3 | Mask high bits | Exclude all positions at or above top | Result 01101 | 13 |

### Final output

```text
13
```

## 13. Proof of correctness

For positive a, the highest one in a marks the highest differing bit between x and a xor x. The XOR is larger exactly when x has a zero there. Such a bit cannot be x's top one, and a<x prevents choosing a higher bit. Conversely any zero bit p below x's top, with a's top one at p, guarantees a<x and a larger XOR. There are 2ᵖ free lower-bit choices for each p, and these classes are disjoint. Their sum is the complement of x restricted to the lower bits, as computed.

## 14. Time and space complexity analysis

### Time complexity

On a fixed 64-bit Java word, highestOneBit, complement and mask use constant work. Total O(1) per query.

### Space complexity

The method uses O(1) scalar storage.

### Approach comparison

| Approach | Time | Auxiliary space | Trade-off |
|---|---|---|---|
| Baseline | O(x) | O(1) | Direct small-value checker |
| Sum zero-bit contributions | O(log x+1) | O(1) | Direct expression of the counting proof |
| Recommended | O(1) | O(1) | Counts all valid a without iteration over a |

## 15. Edge cases and boundary conditions

- x=1 has no lower positions and yields zero.
- A number of all ones through its highest bit yields zero.
- For a power of two, every smaller positive value qualifies.

## 16. Test cases and expected results

The fixtures below ran locally on all three Java runtimes. Input and output cells preserve line order.

| Test case | Input | Expected output | Purpose | Verification |
|---|---|---|---|---|
| TC01 | 2<br>2<br>10 | 1<br>5 | Official sample | TESTED |
| TC02 | 2<br>5<br>100 | 2<br>27 | Official sample | TESTED |
| TC03 | 1<br>1 | 0 | Smallest x | TESTED |
| TC04 | 1<br>7 | 0 | All ones | TESTED |
| TC05 | 1<br>32 | 31 | Power of two | TESTED |
| TC06 | 1<br>18 | 13 | Detailed dry run | TESTED |
| TC07 | Count above signed int (generated) | 7179869183 | Count above signed int | TESTED |

## 17. Common mistakes and interview pitfalls

- Counting only zero positions misses the 2ᵖ lower-bit choices for each.
- Returning the unmasked complement includes bits outside the admissible range.
- Using ints truncates values and outputs beyond 2³¹−1.

## 18. Interview follow-up questions and answers

- **What if you needed a xor x to be smaller?** Count highest flipped positions at which x has one, with a<x requiring extra care when that position is x's highest bit.
- **What if x were an arbitrary-length integer?** Use its bit length and a BigInteger mask, or sum the eligible powers explicitly.
- **Could zero ever qualify?** No. Zero changes no bits so its XOR equals x.

## 19. Key takeaways and revision notes

Partition a by its highest set bit. Every zero position below x's top offers one disjoint power-of-two contribution.

- Time O(1).
- Auxiliary space O(1).

## 20. References and validation status

- Official specification and Java starter. [HackerRank — The Great XOR](https://www.hackerrank.com/challenges/the-great-xor/problem)
- **VERIFIED**. The public statement and Java submission contract agree for the implemented behavior.
- **COMPILED**. JDK 17 compiled the code in Java 8 and Java 17 release modes.
- **TESTED**. 2 official sample or worked-example fixture(s), 3 additional fixture(s), the dry run and 1 stress or numeric-width fixture(s) passed on each of Java 8, 17 and 21.
- **DIFFERENTIAL_TESTED**. 100 generated comparisons passed on each JVM with seed 1729. The reference used testing every positive a less than x for small inputs.
- HackerRank acceptance **UNVERIFIED**. No platform submission was made.
