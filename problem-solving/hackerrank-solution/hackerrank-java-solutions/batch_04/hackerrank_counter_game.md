# Problem 97: Counter game

## 1. Problem overview

| Attribute | Details |
|---|---|
| Problem number | 97 |
| Platform | HackerRank |
| Problem title | Counter game |
| Difficulty | Medium |
| Category | Bit manipulation |
| Primary pattern | Move parity via population count |
| Secondary patterns | Unsigned 64-bit representation |
| Data structures | One long word |
| Programming language | Java |
| Java compatibility | Java 17 target. Executed locally on Java 8, 17, and 21. |
| Optimal time complexity | O(1) |
| Auxiliary space complexity | O(1) |
| Problem URL | [Official HackerRank challenge](https://www.hackerrank.com/challenges/counter-game/problem) |
| Verification status | Verified |

## 2. Problem statement

Louise moves first. At a power of two divide the counter by two; otherwise subtract the largest lower power of two. The player who reaches one wins. If the counter starts at one, Richard wins.

## 3. Constraints

- 1 ≤ t ≤ 10.
- 1 ≤ n ≤ 2⁶⁴−1 under the published bound.
- Java’s signature uses a long bit pattern.

The starter’s signed decimal parser cannot read the upper half of the range. Reading with Long.parseUnsignedLong preserves all 64 bits without changing the method signature.

## 4. Input and output format

### Input format

Read t, then a decimal unsigned counter on each of the next t lines.

### Output format

Return Louise when the number of legal moves is odd and Richard when it is even.

### Function signature

```java
public static String counterGame(long n)
```

### Sample input

The first official sample is shown below.

```text
1
6
```

### Sample output

```text
Richard
```

### Sample explanation

For 6, subtract 4 to get 2, then halve to reach one. Richard takes the second move.

## 5. Interview explanation

I track turns instead of simulating the counter value. As long as the counter has several one bits, each subtraction removes its highest one bit. That takes popcount of n minus one moves, leaving the lowest original one bit. If it is at position t, the remaining power of two takes t halving moves to reach one. These combine into the popcount of n minus one as a value: subtracting one clears the lowest set bit and fills the t lower positions. I only need the parity of that bit count. The Java routine can handle the full unsigned bit pattern, provided the driver parses the decimal input as unsigned. Starting at one gives a zero population count after decrementing, which agrees with the stated Richard outcome.

## 6. Algorithmic intuition and pattern recognition

Forced high-bit removal followed by low-bit shifts collapses to a single population count after subtracting one.

## 7. Approach 1 — Brute-force solution

### Intuition

Simulate every forced legal move.

### Algorithm

1. Determine whether the current value has one set bit.
2. If so halve it, otherwise remove the highest bit.
3. Toggle the winner after each move.

### Pseudocode

```text
while n != 1:
    if a power of two: n >>= 1
    else remove highest one bit
    toggle turn
```

### Complexity

- Time O(B).
- Auxiliary space O(1).

### Limitations

Runs per move and needs care when simulating unsigned arithmetic.

## 8. Approach 2 — Improved solution

Compute Long.bitCount(n)−1 plus Long.numberOfTrailingZeros(n). This equals the move count; counting bits of n−1 combines the operations.

## 9. Approach 3 — Optimal solution

### 9.1 Core insight

The total number of moves equals bitCount(n−1).

### 9.2 Algorithm

1. Parse the original decimal as an unsigned 64-bit word in the driver.
2. Subtract one in long arithmetic, preserving the bit result modulo 2⁶⁴.
3. Use population-count parity to choose the player.

### 9.3 Data structure selection

The sign bit participates in bitCount like every other bit.

### 9.4 Pseudocode

```text
moves = popcount(unsigned n minus 1)
return Louise if moves odd else Richard
```

### 9.5 Algorithm visualization

The problem-specific trace in section 12 shows the state transitions.

## 10. Optimal Java code solution

Replace the supplied Result class and keep the driver. Put any imports above the class. In the supplied main, replace `Long.parseLong(bufferedReader.readLine().trim())` for n with `Long.parseUnsignedLong(bufferedReader.readLine().trim())`. The method signature stays exactly as supplied. Retain the original signed parser only when inputs are known to fit its range.

```java
class Result {
    public static String counterGame(long n) {
        int moves = Long.bitCount(n - 1L);
        return (moves & 1) != 0 ? "Louise" : "Richard";
    }
}
```

## 11. Code walkthrough

When n has the bit pattern of Long.MIN_VALUE, subtracting one wraps to Long.MAX_VALUE, which is the correct bit pattern for 2⁶³−1.

## 12. Detailed dry run

### Input

```text
1
132
```

### Initial state

132 is binary 10000100. Decrementing it gives 10000011, which has three set bits.

### Step-by-step execution

| Turn | Rule | New counter |
|---|---|---|
| Louise | subtract highest bit 128 | 4 |
| Richard | halve the power of two | 2 |
| Louise | halve the power of two | 1 |

### Final output

```text
Louise
```

## 13. Proof of correctness

Let n have h one bits and t trailing zero bits. Each subtraction before the power-of-two phase removes its highest one without changing any other bits, so exactly h−1 such moves occur. The surviving one is at position t and requires t halvings. Meanwhile n−1 clears that lowest one and fills the t trailing zero positions with ones. Its bit count is therefore h−1+t, the exact move count. Louise starts, so odd parity gives her the final move; zero moves correctly yields Richard.

## 14. Time and space complexity analysis

B is the significant width of the input and at most 64.

### Time complexity

The Java method uses one fixed-width subtraction and a population count. In the 64-bit word model this is constant time.

### Space complexity

Only the counter word and one scalar count are used.

### Approach comparison

| Approach | Time | Auxiliary space | Advantages | Limitations |
|---|---|---|---|---|
| Baseline | O(B) | O(1) | Direct correctness reference | Runs per move and needs care when simulating unsigned arithmetic. |
| Highest-bit simulation | O(B) | O(1) | Can report each move | Requires unsigned shifts |
| Recommended | O(1) | O(1) | The total number of moves equals bitCount(n−1). | Uses the verified input contract |

## 15. Edge cases and boundary conditions

- Starting at one yields Richard.
- Pure powers of two require only halvings.
- Bit 63 can be set for a valid input.
- The unsigned maximum uses all 64 bits.

## 16. Test cases and expected results

Slashes in test inputs and outputs separate lines. Additional expected results were independently derived and then compared through the Java driver.

| Test | Input | Expected output | Purpose | Verification |
|---|---|---|---|---|
| TC01 | `1 / 6` | `Richard` | Official sample 1 | TESTED |
| TC02 | `1 / 1` | `Richard` | Already finished | TESTED |
| TC03 | `1 / 8` | `Louise` | Small power of two | TESTED |
| TC04 | `1 / 9223372036854775808` | `Louise` | First unsigned-only power of two | TESTED |
| TC05 | `1 / 18446744073709551615` | `Louise` | Largest unsigned counter | TESTED |
| TC06 | `1 / 9223372036854775809` | `Louise` | 63-bit sign boundary plus one | TESTED |

## 17. Common mistakes and interview pitfalls

- Do not use signed decimal parsing for values above Long.MAX_VALUE.
- Count bits in n−1, not n.
- Louise plays on odd-numbered turns.

## 18. Interview follow-up questions and answers

- How could you implement the simulator for unsigned longs? Test for a single bit, use logical shift for halving, and use highestOneBit for subtraction.
- Could a BigInteger driver read the full range? Yes, but the method already understands its 64-bit pattern.
- Why does n=1 need no special conditional? Its decrement has zero set bits.

## 19. Key takeaways and revision notes

Remove high bits, halve the last one, and recover both move counts from n−1. Time O(1), extra space O(1).

## 20. References and validation status

- Specification **VERIFIED**. The canonical page specifies unsigned values through 2⁶⁴−1. Its Java starter’s signed parseLong fails on the upper half. Local tests used the documented unsigned parser correction while preserving counterGame(long). [Official HackerRank challenge](https://www.hackerrank.com/challenges/counter-game/problem).
- Compilation **COMPILED**. JDK 17 compiled Java 8 and Java 17 builds, which ran locally on Java 8, 17, and 21.
- Samples and additional cases **TESTED**. 1 official sample set, 5 additional cases, the dry run, and 0 separate stress cases passed.
- Differential testing **DIFFERENTIAL_TESTED**. 100 generated comparisons passed with seed 1729. Reference method — Simulate every turn using arbitrary-precision positive integers.
- HackerRank submission **UNVERIFIED**. No submission was made.
- Java API reference. [Long.parseUnsignedLong and bitCount](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/lang/Long.html).
