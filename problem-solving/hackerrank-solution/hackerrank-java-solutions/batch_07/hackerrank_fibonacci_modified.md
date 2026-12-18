# Problem 169: Fibonacci Modified

## 1. Problem overview

| Attribute | Details |
|---|---|
| Problem number | 169 |
| Platform | HackerRank |
| Problem title | Fibonacci Modified |
| Difficulty | Medium |
| Category | Dynamic programming |
| Primary pattern | Rolling arbitrary-precision recurrence |
| Secondary patterns | BigInteger squaring and addition |
| Data structures | Two BigInteger state values |
| Programming language | Java |
| Java compatibility | Java 17 target, tested on Java 8, 17 and 21 |
| Optimal time complexity | O(n·(M(B)+B)) before formatting |
| Auxiliary space complexity | O(B) term storage, plus multiplication workspace |
| Problem URL | [Official challenge](https://www.hackerrank.com/challenges/fibonacci-modified/problem) |
| Verification status | Partial |

## 2. Problem statement

Given t₁, t₂ and n, compute the exact recurrence tᵢ₊₂=tᵢ+(tᵢ₊₁)². Print the decimal representation of tₙ.

## 3. Constraints

The two seeds lie in 0–2 and n is 3–20. The official statement explicitly warns that tₙ can exceed signed 64-bit capacity. The public Java stub nevertheless returns int.

## 4. Input and output format

### Input format

Read t1 t2 n on one line.

### Output format

Print the exact decimal value. The checked int signature applies only to representable cases; use the BigInteger output adaptation across the full stated domain.

### Function signature

```java
public static int fibonacciModified(int t1, int t2, int n)
```

### Sample input

Official sample.

```text
0 1 5
```

### Sample output

```text
5
```

### Sample explanation

Starting at 0 and 1 gives terms 0, 1, 1, 2, 5, so t5=5.

## 5. Interview explanation

The next term depends only on the previous two, so I keep a pair rather than the entire sequence. On each iteration I square the current term exactly, add the previous term, and move the pair forward. This is not the ordinary Fibonacci recurrence, so the usual matrix doubling identities do not apply. The numeric type matters more than the term count: even twenty iterations can yield a number with many thousands of digits. Java's BigInteger handles the exact multiplies and additions. The published Java stub's int result cannot express all valid outputs, so I preserve it as a checked adapter and have the driver print the BigInteger result for the full contract. When discussing cost I include big-integer arithmetic and decimal output, rather than calling the whole operation constant time per term.

## 6. Algorithmic intuition and pattern recognition

The recurrence has constant state cardinality, but its values grow rapidly in bit width. The implementation must optimize stored terms while still using exact arithmetic.

## 7. Approach 1 — Brute-force solution

### Intuition

Compute each term recursively from its two preceding terms without caching.

### Algorithm

1. Use t1 and t2 as base cases.
2. Recursively compute both prior terms.
3. Square the nearer term and add the other.

### Pseudocode

```text
term(i) = seeds for i<=2
otherwise term(i-2)+square(term(i-1))
```

### Complexity

Time O(φⁿ·(M(B)+B)) upper bound. Auxiliary space O(nB) term storage.

### Limitations

Identical earlier terms are recomputed many times.

## 8. Approach 2 — Improved solution

Fill an array of exact BigInteger terms once in ascending index order.

Time O(n·(M(B)+B)). Auxiliary space O(nB) term storage upper bound. A full table is useful when many earlier terms must be read later. One requested term needs only two live recurrence values.

## 9. Approach 3 — Optimal solution

### 9.1 Core insight

Rolling adjacent exact terms suffice to evaluate the recurrence once per index.

### 9.2 Algorithm

1. Convert the two seeds to BigInteger.
2. For indices 3 through n, compute previous plus current squared.
3. Shift current into previous and the newly computed value into current.
4. Return the exact current term.

### 9.3 Data structure selection

BigInteger is immutable. The rolling pair stores references to exact nonnegative terms without manual digit arithmetic.

### 9.4 Pseudocode

```text
previous=t1; current=t2
repeat for i=3..n:
    next=previous+current*current
    previous=current; current=next
return current
```

### 9.5 Algorithm visualization

Section 12 traces the rolling pair of terms as squaring starts to dominate growth.

## 10. Optimal Java code solution

Replace the supplied `Result` class with the class below. Put its imports with the starter imports and retain the supplied driver.

The exact starter signature uses a checked `intValueExact()` adapter. In the supplied driver replace `int result = Result.fibonacciModified(t1, t2, n);` with `BigInteger result = Result.fibonacciModifiedExact(t1, t2, n);`. The starter already imports `java.math.*` and its string conversion prints the exact decimal value. Both drivers were validated.

```java
import java.math.BigInteger;

class Result {
    public static int fibonacciModified(int t1, int t2, int n) {
        return fibonacciModifiedExact(t1, t2, n).intValueExact();
    }

    public static BigInteger fibonacciModifiedExact(int t1, int t2, int n) {
        BigInteger previous = BigInteger.valueOf(t1);
        BigInteger current = BigInteger.valueOf(t2);
        for (int index = 3; index <= n; index++) {
            BigInteger next = previous.add(current.multiply(current));
            previous = current;
            current = next;
        }
        return current;
    }
}
```

## 11. Code walkthrough

- BigInteger.valueOf converts each tiny seed exactly.
- multiply(current) squares the previous term to the requested precision.
- The adapter fails visibly for an unrepresentable result rather than truncating it.

## 12. Detailed dry run

### Input

```text
0 1 7
```

### Initial state

previous is t1=0 and current is t2=1.

### Step-by-step execution

| Step | Current element/state | Operation | Updated state | Result |
|---:|---|---|---|---|
| 1 | Index 3 | 0+1² | Pair (1,1) | 1 |
| 2 | Index 4 | 1+1² | Pair (1,2) | 2 |
| 3 | Index 5 | 1+2² | Pair (2,5) | 5 |
| 4 | Index 6 | 2+5² | Pair (5,27) | 27 |
| 5 | Index 7 | 5+27² | Pair (27,734) | 734 |

### Final output

```text
734
```

## 13. Proof of correctness

Before iteration i, previous equals tᵢ₋₂ and current equals tᵢ₋₁. That holds at i=3 because the seeds are loaded directly. The recurrence computes tᵢ exactly by BigInteger multiplication and addition; shifting the pair establishes the invariant for i+1. After finishing iteration n, current is tₙ, so the driver writes its exact decimal representation.

## 14. Time and space complexity analysis

### Time complexity

Let B be the maximum bit length of a computed term and M(B) an upper bound for multiplying two B-bit integers. There are n−2 squares and additions, bounded by O(n·(M(B)+B)). Decimal formatting has its own conversion cost and must emit every output digit.

### Space complexity

A constant number of live terms uses O(B) storage for their values, plus BigInteger's arithmetic workspace and the decimal output.

### Approach comparison

| Approach | Time | Auxiliary space | Trade-off |
|---|---|---|---|
| Baseline | O(φⁿ·(M(B)+B)) upper bound | O(nB) term storage | Direct recurrence, repeated calculation |
| Tabulation of all terms | O(n·(M(B)+B)) | O(nB) term storage upper bound | Retains the previous sequence |
| Recommended | O(n·(M(B)+B)) before formatting | O(B) term storage, plus multiplication workspace | Exact large terms without storing the full sequence |

## 15. Edge cases and boundary conditions

- Seeds 0,0 stay zero indefinitely.
- The minimum requested index 3 computes one transition.
- Results beyond long and int still print exact digits through the full-width driver.

## 16. Test cases and expected results

The fixtures below ran locally on all three Java runtimes. Input and output cells preserve line order.

| Test case | Input | Expected output | Purpose | Verification |
|---|---|---|---|---|
| TC01 | 0 1 5 | 5 | Official sample | TESTED |
| TC02 | 0 0 20 | 0 | All zero at maximum index | TESTED |
| TC03 | 2 2 3 | 6 | Smallest requested index | TESTED |
| TC04 | 2 2 8 | 19542288262796096649997774 | Beyond signed long via BigInteger driver with the long-output driver | TESTED |
| TC05 | 0 1 7 | 734 | Detailed dry run | TESTED |
| TC06 | Maximum index and initial values, BigInteger output driver (generated) | 684384965554407776251712… (103592 characters) | Maximum index and initial values, BigInteger output driver | TESTED |

## 17. Common mistakes and interview pitfalls

- Using the ordinary sum recurrence instead of a square changes the sequence.
- Using double or Math.pow loses integer precision.
- Casting an exact BigInteger to int with intValue can silently truncate.

## 18. Interview follow-up questions and answers

- **Can this compute ordinary Fibonacci in the same loop?** Yes by replacing the square with the current term, although ordinary Fibonacci also admits faster linear-recurrence methods.
- **Why is the space not constant in bits?** The count of terms held is constant, but each BigInteger can grow drastically.
- **Could you return only a modular residue if the objective changed?** Yes, multiplication and addition preserve congruence, so reduce every intermediate term.

## 19. Key takeaways and revision notes

Roll two terms, but size the numeric type for the full exact value rather than the number of iterations.

- Time O(n·(M(B)+B)) before formatting.
- Auxiliary space O(B) term storage, plus multiplication workspace.

## 20. References and validation status

- Official specification and Java starter. [HackerRank — Fibonacci Modified](https://www.hackerrank.com/challenges/fibonacci-modified/problem)
- [Oracle Java 17 BigInteger](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/math/BigInteger.html)
- **PARTIAL**. Classic Java, Java 8 and Java 15 publish an int return even though the statement explicitly permits values above 64 bits. The BigInteger output driver handles the full range locally.
- **COMPILED**. JDK 17 compiled the code in Java 8 and Java 17 release modes.
- **TESTED**. 1 official sample or worked-example fixture(s), 3 additional fixture(s), the dry run and 1 stress or numeric-width fixture(s) passed on each of Java 8, 17 and 21.
- **DIFFERENTIAL_TESTED**. 100 generated comparisons passed on each JVM with seed 1729. The reference used Python arbitrary-precision full-sequence tabulation.
- HackerRank acceptance **UNVERIFIED**. No platform submission was made.
