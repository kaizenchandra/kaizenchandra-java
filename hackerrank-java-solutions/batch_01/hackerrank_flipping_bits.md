# Problem 7: Flipping bits

## 1. Problem overview

| Attribute | Details |
|---|---|
| Problem number | 7 |
| Platform | HackerRank |
| Problem title | Flipping bits |
| Difficulty | Easy |
| Category | Bit manipulation |
| Primary pattern | XOR with a fixed-width mask |
| Secondary patterns | Unsigned representation |
| Data structures | Scalar long |
| Programming language | Java |
| Java compatibility | Java 17 target. Execution checked on Java 8, 17 and 21. |
| Optimal time complexity | O(1) |
| Auxiliary space complexity | O(1) |
| Problem URL | [Official HackerRank challenge](https://www.hackerrank.com/challenges/flipping-bits/problem) |
| Verification status | Verified |

## 2. Problem statement

Complement all 32 bits of each unsigned number and return the result as its nonnegative decimal value.

## 3. Constraints

- 1 ≤ q ≤ 100.
- 0 ≤ n < 2³².

Inputs and outputs can exceed the signed int range, so the Java contract uses long. The bit width is fixed by the problem.

## 4. Input and output format

### Input format

Read q, followed by one decimal number per line.

### Output format

Return a long for each input. The driver prints one decimal result per query.

### Function signature


```java
public static long flippingBits(long n)
```

The first official example is shown below.

### Sample input


```text
3
2147483647
1
0
```

### Sample output


```text
2147483648
4294967294
4294967295
```

### Sample explanation

The largest signed int becomes 2³¹. Input 1 leaves every output bit set except the last, and input 0 becomes 2³² − 1.

## 5. Interview explanation

I treat the value as a 32-bit pattern even though Java carries it in a signed long. A plain long complement flips 64 bits and can produce a negative result. The useful observation is that XOR with one flips a bit, while XOR with zero preserves it. I use a long mask with exactly the lower 32 bits set and XOR it with the input. The high bits remain zero because the contract bounds the input. This gives a single fixed-width operation per query and does not require building a binary string or converting the value to a signed int. For a quick boundary check, zero flips to 4,294,967,295 and that value flips back to zero. Both are representable as nonnegative Java long values.

## 6. Algorithmic intuition and pattern recognition

When a problem asks to flip a specified range of bits, build a mask for exactly those positions. A wider carrier type preserves an unsigned interpretation.

## 7. Approach 1 — Brute-force solution

### Intuition

Inspect and flip each position independently.

### Algorithm

1. Set result to zero.
2. For each bit from 0 through 31, add its power of two if the input bit is clear.

### Pseudocode


```text
result = 0
for k in 0..31:
    if bit k is clear in n: set bit k in result
return result
```

### Complexity

- Time O(1).
- Auxiliary space O(1).

### Limitations

It performs 32 checks per fixed-width value.

## 8. Approach 2 — Improved solution

Subtracting n from 2³² − 1 also gives the complement in constant time. The XOR mask states the bit operation directly.

## 9. Approach 3 — Optimal solution

### 9.1 Core insight

An all-ones 32-bit XOR mask flips each participating bit independently.

### 9.2 Algorithm

1. Use `0xFFFF_FFFFL` to represent 32 one bits in a long.
2. Return XOR of n and the mask.

### 9.3 Data structure selection

A long represents the full unsigned 32-bit result without sign conversion.

### 9.4 Pseudocode


```text
return n XOR (2^32 - 1)
```

### 9.5 Algorithm visualization

The state transitions are shown in the dry-run table in section 12.

## 10. Optimal Java code solution

Replace the starter `Result` class with this class. Keep the supplied `Solution` driver. 


```java
class Result {
    public static long flippingBits(long n) {
        return n ^ 0xFFFF_FFFFL;
    }
}
```

## 11. Code walkthrough

The hexadecimal constant has eight F digits and a long suffix. The result’s upper 32 bits remain clear for every valid input.

## 12. Detailed dry run

### Input


```text
1
9
```

### Initial state

The mask holds four bytes of ones in its low half.

### Step-by-step execution

| Operand | 32-bit groups | Decimal meaning |
|---|---|---|
| Input | 00000000 00000000 00000000 00001001 | 9 |
| Mask | 11111111 11111111 11111111 11111111 | 4294967295 |
| XOR | 11111111 11111111 11111111 11110110 | 4294967286 |

### Final output


```text
4294967286
```

## 13. Proof of correctness

At every bit position 0 through 31 the mask contains one, so XOR complements the input bit. At higher positions both operands have zeros, preserving the nonnegative magnitude. Therefore all required positions and only those positions are flipped.

## 14. Time and space complexity analysis

Let q be the number of inputs.

### Time complexity

Each query costs one constant-time XOR. Processing q inputs costs Θ(q) including parsing and output.

### Space complexity

One constant plus the argument and result occupy a fixed number of machine words.

### Approach comparison

| Approach | Time complexity | Auxiliary space | Advantages | Limitations |
|---|---|---|---|---|
| Baseline | O(1) | O(1) | Shows semantics per bit | It performs 32 checks per fixed-width value. |
| Recommended | O(1) | O(1) | Single XOR | Depends on the fixed 32-bit domain |

## 15. Edge cases and boundary conditions

- Zero produces 4,294,967,295.
- 4,294,967,295 produces zero.
- 2³¹ must remain representable as a nonnegative value.

## 16. Test cases and expected results

A slash in the input or output column separates lines. Every listed case was executed locally through the HackerRank Java 8 starter driver. Additional examples were independently derived before execution.

| Test case | Input | Expected output | Purpose | Verification |
|---|---|---|---|---|
| TC01 | `3 / 2147483647 / 1 / 0` | `2147483648 / 4294967294 / 4294967295` | Official sample 1 | TESTED |
| TC02 | `2 / 4 / 123456` | `4294967291 / 4294843839` | Official sample 2 | TESTED |
| TC03 | `3 / 0 / 802743475 / 35601423` | `4294967295 / 3492223820 / 4259365872` | Official sample 3 | TESTED |
| TC04 | `1 / 4294967295` | `0` | All bits set | TESTED |
| TC05 | `1 / 2147483648` | `2147483647` | High bit only | TESTED |

## 17. Common mistakes and interview pitfalls

- A bare `~n` on long flips the high half as well.
- Use L on the hexadecimal mask to prevent int sign extension.
- A signed int return type cannot represent the required decimal range.

## 18. Interview follow-up questions and answers

- How can subtraction work? The all-ones value equals the sum of every power of two in the width, so subtracting n leaves the absent powers.
- How can you flip a range? XOR with a mask containing ones where the range applies.
- What if the carrier is int? Widen the complemented int with `Integer.toUnsignedLong` before representing its magnitude.

## 19. Key takeaways and revision notes

Flip exactly 32 bits and retain their unsigned value in a long. Time O(1), auxiliary space O(1).

## 20. References and validation status

- Specification **VERIFIED**. The narrative describes an unsigned int. The Java starter uses long for both argument and return, which preserves the specified unsigned range. [HackerRank challenge](https://www.hackerrank.com/challenges/flipping-bits/problem).
- Java **COMPILED**. JDK 17 built the assembled starter with both `--release 8` and `--release 17`. The Java 8 build ran on JDK 8. The Java 17 build ran on JDK 17 and JDK 21.
- Official samples **TESTED**. 3 official sample input/output sets passed.
- Additional cases **TESTED**. 2 table cases and the dry run passed.
- Differential testing **DIFFERENTIAL_TESTED**. 100 generated stdin cases matched an independent reference using seed 1729. Reference method — Explicit 32-character binary complementation.
- HackerRank submission **UNVERIFIED**. No submission was made.
