# Problem 158: AND Product

## 1. Problem overview

| Attribute | Details |
|---|---|
| Problem number | 158 |
| Platform | HackerRank |
| Problem title | AND Product |
| Difficulty | Medium |
| Category | Bit manipulation |
| Primary pattern | Shared binary prefix |
| Secondary patterns | Range AND, unsigned-width representation |
| Data structures | Two long endpoints and shift count |
| Programming language | Java |
| Java compatibility | Java 17 target, tested on Java 8, 17 and 21 |
| Optimal time complexity | O(log(b+1)+1) |
| Auxiliary space complexity | O(1) |
| Problem URL | [Official challenge](https://www.hackerrank.com/challenges/and-product/problem) |
| Verification status | Verified |

## 2. Problem statement

For each pair a,b, compute the bitwise AND of all integers from a through b, inclusive.

## 3. Constraints

There are 1–200 queries, with 0≤a≤b<2³². Use long because valid inputs and outputs can exceed signed int.

## 4. Input and output format

### Input format

Read the query count and then one pair a b on each line.

### Output format

Return the range AND as long. The driver writes one answer per line.

### Function signature

```java
public static long andProduct(long a, long b)
```

### Sample input

Official sample.

```text
3
12 15
2 3
8 13
```

### Sample output

```text
12
2
8
```

### Sample explanation

For 12–15, binary endpoints 1100 and 1111 share the prefix 11. Their two varying low bits clear, leaving 1100=12.

## 5. Interview explanation

I look at which bits survive an AND over every value in the interval. The bits in the common high-order prefix stay fixed because every number between the endpoints has that same prefix. At the first differing bit, the interval crosses a binary boundary where that bit and all lower bits are zero in one of the included integers. Any one zero is enough to clear an AND bit. So the result is the common prefix followed by zeros. I shift both endpoints to the right until they meet, count the shifts, and restore that many zero bits on the right. There are at most thirty-two steps for the input range, and long keeps the unsigned 32-bit values nonnegative in Java.

## 6. Algorithmic intuition and pattern recognition

A range crosses a power-of-two block boundary at the highest differing endpoint bit. The low suffix spans a value with all zeros there.

## 7. Approach 1 — Brute-force solution

### Intuition

AND every integer in the inclusive interval.

### Algorithm

1. Initialize the accumulator to a.
2. Visit every subsequent integer through b.
3. AND it into the accumulator.

### Pseudocode

```text
answer = a
for x = a+1..b: answer &= x
```

### Complexity

Time O(b−a+1). Auxiliary space O(1).

### Limitations

The interval can contain over four billion integers.

## 8. Approach 2 — Improved solution

Find the highest set bit of a xor b and mask that bit and all lower bits from a.

Time O(1) with fixed-width highestOneBit. Auxiliary space O(1). This is an equivalent shortcut on a fixed Java word. Shifting makes preservation of the common prefix explicit and avoids constructing a low mask.

## 9. Approach 3 — Optimal solution

### 9.1 Core insight

The range AND is exactly the endpoints' shared binary prefix padded to the original width with zeros.

### 9.2 Algorithm

1. Shift a and b right together while they differ.
2. Record how many shifts were taken.
3. Shift the common prefix back left, inserting zeros.

### 9.3 Data structure selection

The method uses nonnegative longs so that all unsigned-32-bit input values are representable.

### 9.4 Pseudocode

```text
shifts = 0
while a != b:
    a >>= 1; b >>= 1; shifts++
return a << shifts
```

### 9.5 Algorithm visualization

Section 12 traces the aligned endpoint prefixes before and after each shift.

## 10. Optimal Java code solution

Replace the supplied `Result` class with the class below. Put its imports with the starter imports and retain the supplied driver.

```java
class Result {
    public static long andProduct(long a, long b) {
        int shifts = 0;
        while (a != b) {
            a >>>= 1;
            b >>>= 1;
            shifts++;
        }
        return a << shifts;
    }
}
```

## 11. Code walkthrough

- Right shifts remove differing or unstable low bits.
- A singleton interval uses zero shifts and returns its value.
- The return uses a long shift even when 32 low bits must be cleared.

## 12. Detailed dry run

### Input

```text
1
26 30
```

### Initial state

The binary endpoints are 11010 and 11110.

### Step-by-step execution

| Step | Current element/state | Operation | Updated state | Result |
|---:|---|---|---|---|
| 1 | Shift 1 | Discard bit zero | 1101 and 1111 | Differ |
| 2 | Shift 2 | Discard another bit | 110 and 111 | Differ |
| 3 | Shift 3 | Discard highest differing bit | 11 and 11 | Same prefix |
| 4 | Restore width | Append three zeros | 11000 | 24 |

### Final output

```text
24
```

## 13. Proof of correctness

For unequal endpoints let p be the highest differing bit. The higher prefix is shared throughout the interval because the endpoints lie in the same block of width 2^(p+1). At bit p the lower endpoint is in that block’s first half and the upper endpoint is in the second. The first value of the second half has all lower bits zero, and the lower endpoint has bit p zero. Thus all bits at or below p are cleared by the AND, while all higher common bits survive. Shifting until equality removes exactly that suffix and the left shift restores zeros in its place.

## 14. Time and space complexity analysis

### Time complexity

The number of iterations is one plus the highest differing bit position, at most 32 by the constraints. It is O(log(b+1)+1) as a function of magnitude and constant at fixed width.

### Space complexity

All state is scalar O(1).

### Approach comparison

| Approach | Time | Auxiliary space | Trade-off |
|---|---|---|---|
| Baseline | O(b−a+1) | O(1) | Direct operation for small ranges |
| Highest differing bit mask | O(1) with fixed-width highestOneBit | O(1) | Direct fixed-width operation |
| Recommended | O(log(b+1)+1) | O(1) | Clear only the bits that can vary |

## 15. Edge cases and boundary conditions

- A range containing zero has value zero.
- A single input value returns itself.
- Results with the high unsigned 32-bit set must remain positive long values.

## 16. Test cases and expected results

The fixtures below ran locally on all three Java runtimes. Input and output cells preserve line order.

| Test case | Input | Expected output | Purpose | Verification |
|---|---|---|---|---|
| TC01 | 3<br>12 15<br>2 3<br>8 13 | 12<br>2<br>8 | Official sample | TESTED |
| TC02 | 2<br>17 23<br>11 15 | 16<br>8 | Official sample | TESTED |
| TC03 | 1<br>0 4294967295 | 0 | Zero and high endpoint | TESTED |
| TC04 | 1<br>4294967295 4294967295 | 4294967295 | Singleton maximum unsigned value | TESTED |
| TC05 | 1<br>7 8 | 0 | Across power of two | TESTED |
| TC06 | 1<br>26 30 | 24 | Detailed dry run | TESTED |
| TC07 | Full unsigned upper-half interval (generated) | 2147483648 | Full unsigned upper-half interval | TESTED |

## 17. Common mistakes and interview pitfalls

- ANDing only the endpoints can retain bits cleared by interior values, such as 10 AND 15, where 12 clears more low bits.
- Using int can represent large legal numbers as negative.
- Returning the shifted prefix without restoring its position loses high bits.

## 18. Interview follow-up questions and answers

- **Could you use Brian Kernighan’s set-bit clearing?** Yes, clear the lowest set bit of b while b>a; the final value preserves exactly the common high prefix.
- **Why does the same method not work for OR?** OR fills the varying suffix with ones rather than zeros; its mask construction changes.
- **Does a shared prefix suffice if the integers are not consecutive?** It remains an upper-prefix condition, but missing interior values can let low bits survive.

## 19. Key takeaways and revision notes

Every bit below the first differing endpoint bit can be cleared by some member of a contiguous range.

- Time O(log(b+1)+1).
- Auxiliary space O(1).

## 20. References and validation status

- Official specification and Java starter. [HackerRank — AND Product](https://www.hackerrank.com/challenges/and-product/problem)
- **VERIFIED**. The public statement and Java submission contract agree for the implemented behavior.
- **COMPILED**. JDK 17 compiled the code in Java 8 and Java 17 release modes.
- **TESTED**. 2 official sample or worked-example fixture(s), 3 additional fixture(s), the dry run and 1 stress or numeric-width fixture(s) passed on each of Java 8, 17 and 21.
- **DIFFERENTIAL_TESTED**. 100 generated comparisons passed on each JVM with seed 1729. The reference used explicit AND of every integer in a small interval.
- HackerRank acceptance **UNVERIFIED**. No platform submission was made.
