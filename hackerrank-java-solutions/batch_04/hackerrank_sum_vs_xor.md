# Problem 96: Sum vs XOR

## 1. Problem overview

| Attribute | Details |
|---|---|
| Problem number | 96 |
| Platform | HackerRank |
| Problem title | Sum vs XOR |
| Difficulty | Easy |
| Category | Bit manipulation |
| Primary pattern | Carry-free addition |
| Secondary patterns | Zero bits below the highest one |
| Data structures | Scalar long and bit counts |
| Programming language | Java |
| Java compatibility | Java 17 target. Executed locally on Java 8, 17, and 21. |
| Optimal time complexity | O(1) on 64-bit words |
| Auxiliary space complexity | O(1) |
| Problem URL | [Official HackerRank challenge](https://www.hackerrank.com/challenges/sum-vs-xor/problem) |
| Verification status | Verified |

## 2. Problem statement

Count integers x between 0 and n inclusive such that ordinary addition n+x equals bitwise n XOR x.

## 3. Constraints

- 0 ≤ n ≤ 10¹⁵.
- The score subtask caps n at 100.
- The starter argument and return type are long.

Enumerating x is infeasible. A free binary choice exists only where n has a zero bit within its significant width.

## 4. Input and output format

### Input format

Read one nonnegative integer n.

### Output format

Return the number of qualifying x values as long.

### Function signature

```java
public static long sumXor(long n)
```

### Sample input

The first official sample is shown below.

```text
5
```

### Sample output

```text
2
```

### Sample explanation

For n=5, the binary form is 101. Only its middle bit is free, so x=0 and x=2 work.

## 5. Interview explanation

I look at the carry condition behind addition. A binary position where both operands have a one produces a carry, and that is exactly where carry-free XOR differs from the normal sum. The identity sum equals XOR plus twice AND gives the same condition algebraically. So x must have zeros wherever n has ones. It cannot use any bit above n’s highest one without exceeding n. For positive n, forcing the highest bit to zero automatically keeps every allowed x below n. The other zero positions can each choose either bit independently. I count those positions and return two raised to that count, with zero handled naturally as a width-zero case. Ten is binary 1010, so the two free positions give four valid masks including zero.

## 6. Algorithmic intuition and pattern recognition

Treat shared set bits as the forbidden overlap. Count the available positions in the significant width, not in the storage word’s unused high bits.

## 7. Approach 1 — Brute-force solution

### Intuition

Enumerate every possible x and test the equality.

### Algorithm

1. Visit x from zero through n.
2. Evaluate ordinary addition and XOR.
3. Count equal outcomes.

### Pseudocode

```text
for x in 0..n: if n+x == n XOR x: count++
```

### Complexity

- Time O(n+1).
- Auxiliary space O(1).

### Limitations

A trillion or more iterations exceed the intended scale.

## 8. Approach 2 — Improved solution

Scan the bits of n with shifts, stopping when the significant part is exhausted. This gives O(log(n+1)) bit steps and the same scalar-space bound.

## 9. Approach 3 — Optimal solution

### 9.1 Core insight

Within n’s significant width, each zero bit permits two independent choices for x.

### 9.2 Algorithm

1. Find the significant bit width.
2. Subtract the count of one bits to obtain the free positions.
3. Shift one long left by the free-bit count.

### 9.3 Data structure selection

Java Long exposes bit-count and leading-zero operations on fixed-size words.

### 9.4 Pseudocode

```text
width = 64 - leadingZeros(n)
free = width - popcount(n)
return 1L shifted left by free
```

### 9.5 Algorithm visualization

The problem-specific trace in section 12 shows the state transitions.

## 10. Optimal Java code solution

Replace the supplied Result class and keep the driver. Put any imports above the class. 

```java
class Result {
    public static long sumXor(long n) {
        int width = Long.SIZE - Long.numberOfLeadingZeros(n);
        int free = width - Long.bitCount(n);
        return 1L << free;
    }
}
```

## 11. Code walkthrough

For n=0, Long.numberOfLeadingZeros returns 64, so width and free are zero. At the verified upper bound, the shift fits safely in long.

## 12. Detailed dry run

### Input

```text
10
```

### Initial state

10 in binary is 1010. Significant width is four.

### Step-by-step execution

| Bit position | n bit | Allowed x values |
|---|---|---|
| 3 | 1 | 0 only |
| 2 | 0 | 0 or 1 |
| 1 | 1 | 0 only |
| 0 | 0 | 0 or 1 |
| Total | two free bits | 0000,0001,0100,0101 (0,1,4,5) |

### Final output

```text
4
```

## 13. Proof of correctness

The identity n+x=(n XOR x)+2(n AND x) holds for nonnegative integers, so equality requires and suffices for zero shared one bits. For positive n any bit of x above the highest one in n violates x≤n. The highest bit itself is forced to zero, which means any assignment to the remaining allowed zero bits gives x<n. Thus each free bit doubles the count. For n=0 only x=0 qualifies, agreeing with the width-zero formula.

## 14. Time and space complexity analysis

B is the significant width of n and is at most 50 here.

### Time complexity

The fixed-size Java bit operations and shift give constant word-level work. A portable bit loop would take O(B).

### Space complexity

Only fixed-size scalar values are used.

### Approach comparison

| Approach | Time | Auxiliary space | Advantages | Limitations |
|---|---|---|---|---|
| Baseline | O(n+1) | O(1) | Direct correctness reference | A trillion or more iterations exceed the intended scale. |
| Significant-bit loop | O(B) | O(1) | Uses simple portable bit operations | Visits each significant position |
| Recommended | O(1) on 64-bit words | O(1) | Within n’s significant width, each zero bit permits two independent choices for x. | Uses the verified input contract |

## 15. Edge cases and boundary conditions

- n=0 permits exactly one value.
- All significant bits set gives answer 1.
- A large power of two has many free lower bits.

## 16. Test cases and expected results

Slashes in test inputs and outputs separate lines. Additional expected results were independently derived and then compared through the Java driver.

| Test | Input | Expected output | Purpose | Verification |
|---|---|---|---|---|
| TC01 | `5` | `2` | Official sample 1 | TESTED |
| TC02 | `10` | `4` | Official sample 2 | TESTED |
| TC03 | `0` | `1` | Zero | TESTED |
| TC04 | `7` | `1` | All bits set | TESTED |
| TC05 | `562949953421312` | `562949953421312` | Largest nearby power of two | TESTED |
| TC06 | `1000000000000000` | `1073741824` | Bounded maximum input | TESTED |

## 17. Common mistakes and interview pitfalls

- Do not count leading zero bits outside the width.
- Use 1L before shifting.
- Remember x=0 is always feasible.

## 18. Interview follow-up questions and answers

- What if there is a separate upper bound M on x? Use a digit DP respecting its prefix.
- What does x represent when n is a power of two? Any lower-bit mask.
- Why are there no carry cascades to examine? Without overlapping ones no carry can start.

## 19. Key takeaways and revision notes

Count zeros only within the significant width, then take the corresponding power of two. Time O(1) on 64-bit words, extra space O(1).

## 20. References and validation status

- Specification **VERIFIED**. The canonical challenge page supplies the problem statement, difficulty, constraints, examples, and Java starter. [Official HackerRank challenge](https://www.hackerrank.com/challenges/sum-vs-xor/problem).
- Compilation **COMPILED**. JDK 17 compiled Java 8 and Java 17 builds, which ran locally on Java 8, 17, and 21.
- Samples and additional cases **TESTED**. 2 official sample sets, 4 additional cases, the dry run, and 0 separate stress cases passed.
- Differential testing **DIFFERENTIAL_TESTED**. 100 generated comparisons passed with seed 1729. Reference method — Test equality for every allowed x in small domains.
- HackerRank submission **UNVERIFIED**. No submission was made.
- Java API reference. [Long bit operations](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/lang/Long.html).
