# Problem 194: Xor and Sum

## 1. Problem overview

| Attribute | Details |
|---|---|
| Problem number | 194 |
| Platform | HackerRank |
| Problem title | Xor and Sum |
| Difficulty | Medium |
| Category | Bit manipulation |
| Primary pattern | Per-bit XOR counts over a sliding shift range |
| Secondary patterns | Sliding window, modular powers of two |
| Data structures | Binary strings and scalar bit counters |
| Programming language | Java |
| Java compatibility | Java 17 target, tested on Java 8, 17 and 21 |
| Optimal time complexity | O(P) |
| Auxiliary space complexity | O(1) |
| Problem URL | [Official challenge](https://www.hackerrank.com/challenges/xor-and-sum/problem) |
| Verification status | Verified |

## 2. Problem statement

Given two positive binary integers a and b, sum a XOR (b shifted left by i) for every i from 0 through 314159, inclusive. Return the result modulo 1,000,000,007.

## 3. Constraints

Operands have at most 100,000 digits and no leading zeros. Shifts use ideal arbitrary-length integers. S=314159 and there are S+1 terms.

## 4. Input and output format

### Input format

Read binary string a on the first line and b on the second.

### Output format

Return the modular sum as int.

### Function signature

```java
public static int xorAndSum(String a, String b)
```

### Sample input

Official sample.

```text
10
1010
```

### Sample output

```text
489429555
```

### Sample explanation

For a=10 and b=1010 in binary, summing all 314,160 shifted XOR values yields residue 489429555.

## 5. Interview explanation

I count the contribution of each output bit instead of materializing hundreds of thousands of enormous shifted values. At position p, a shifted b contributes original bit p minus the shift, when that position exists. Across all shifts that scans a contiguous window of b's positions, so I can maintain the number of ones by adding the newest position and removing the one that just aged out. If a has zero at p, exactly that many XOR terms have a one at p. If a has one, the count is the total number of shifts minus that count, because missing b positions act as zeros too. I multiply this count by the current modular power of two and accumulate as I move from least significant to most significant.

## 6. Algorithmic intuition and pattern recognition

Summation and positional weighting commute. Count set bits across shifts at each fixed position, and use consecutive windows to update those counts.

## 7. Approach 1 — Brute-force solution

### Intuition

Compute each large shifted XOR directly and add all the terms.

### Algorithm

1. Represent a and b as arbitrary-precision binary integers.
2. Shift b for each allowed i and XOR with a.
3. Add each value into the modular total.

### Pseudocode

```text
for shift from 0 through S:
    total = (total + (a XOR (b << shift))) mod M
```

### Complexity

Time O((S+1)·P) bit work, plus modular conversion. Auxiliary space O(P).

### Limitations

P is the largest possible bit length. Building a wide term for every shift is excessive.

## 8. Approach 2 — Improved solution

Build a prefix sum of one bits in b and answer the count for each position from an interval.

Time O(P). Auxiliary space O(Lb). Prefix sums support arbitrary interval queries. Output positions advance consecutively, so a rolling count eliminates the prefix array.

## 9. Approach 3 — Optimal solution

### 9.1 Core insight

At output bit p, the candidate input bits of b occupy the inclusive window [p−S,p] in least-significant-first coordinates.

### 9.2 Algorithm

1. Scan bit positions up to the greater of |a| and |b|+S.
2. Add the entering b bit and subtract the bit leaving the shift window.
3. Use the b-one count or its complement among S+1 terms according to a's bit.
4. Accumulate the count times the current modular power of two, then double the power.

### 9.3 Data structure selection

String positions can be read from the right in constant time. A rolling count and one modular power avoid large-integer storage.

### 9.4 Pseudocode

```text
for p from 0 to P-1:
    ones += b[p] - b[p-(S+1)] with zero padding
    count = ones if a[p]==0 else S+1-ones
    total = (total+count*power) mod M
    power = 2*power mod M
```

### 9.5 Algorithm visualization

Section 12 traces how the ascending output bit accesses a moving window of original b bits.

## 10. Optimal Java code solution

Replace the supplied `Result` class with the class below. Put its imports with the starter imports and retain the supplied driver.

```java
class Result {
    private static final int LAST_SHIFT = 314_159;
    private static final int TERMS = LAST_SHIFT + 1;
    private static final long MOD = 1_000_000_007L;

    public static int xorAndSum(String a, String b) {
        int lastExclusive = Math.max(a.length(), b.length() + LAST_SHIFT);
        int ones = 0;
        long place = 1;
        long result = 0;
        for (int bit = 0; bit < lastExclusive; bit++) {
            ones += digit(b, bit);
            ones -= digit(b, bit - TERMS);
            int xorOnes = digit(a, bit) == 0 ? ones : TERMS - ones;
            result = (result + place * xorOnes) % MOD;
            place = (place * 2) % MOD;
        }
        return (int) result;
    }

    private static int digit(String bits, int position) {
        return position >= 0 && position < bits.length()
                ? bits.charAt(bits.length() - 1 - position) - '0' : 0;
    }
}
```

## 11. Code walkthrough

- The digit helper maps least-significant position zero to the rightmost character.
- Reading outside b or a returns zero without branching in the caller.
- Place values and products use long, and every contribution is reduced modulo M.

## 12. Detailed dry run

### Input

```text
101
11
```

### Initial state

a has ones at positions 0 and 2. b has ones at 0 and 1. There are 314160 shifts.

### Step-by-step execution

| Step | Current element/state | Operation | Updated state | Result |
|---:|---|---|---|---|
| 1 | p=0 | One b bit enters; a has a one | XOR-one count 314159 | Weight 1 |
| 2 | p=1 | Another b bit enters; a has a zero | XOR-one count 2 | Weight 2 |
| 3 | p=2 | Both b bits still in window; a has a one | XOR-one count 314158 | Weight 4 |
| 4 | p=3 through 314159 | Both b ones stay covered and a is zero | XOR-one count 2 per bit | Sum their weighted contributions |
| 5 | p=314160 | b bit 0 leaves, bit 1 still contributes | XOR-one count 1 | Final residue 48211153 |

### Final output

```text
48211153
```

## 13. Proof of correctness

For each p and shift i, b's shifted bit at p is b[p−i] with zero padding. As i ranges from 0 through S these are exactly positions [p−S,p], each occurring once. The rolling update adds the right endpoint and removes the old left endpoint, so ones counts those set positions. XOR with a[p]=0 preserves these bits, while XOR with a[p]=1 complements all S+1 bit values. Counting these one outputs times 2ᵖ and summing over p equals the original integer sum by linearity. Reduction modulo M preserves the sum.

## 14. Time and space complexity analysis

### Time complexity

Let Lb be the length of b and P=max(|a|,Lb+S). The loop visits every possible output bit once at O(1) per bit, so O(P).

### Space complexity

Beyond the input strings, only scalar counters and modular accumulators are used, O(1).

### Approach comparison

| Approach | Time | Auxiliary space | Trade-off |
|---|---|---|---|
| Baseline | O((S+1)·P) bit work, plus modular conversion | O(P) | Direct specification of each term |
| Prefix sums over b's bits | O(P) | O(Lb) | Simple random-access interval counts |
| Recommended | O(P) | O(1) | Counts all shifts simultaneously without big-integer allocation |

## 15. Edge cases and boundary conditions

- Shift zero is included.
- The last candidate bit comes from b's top one shifted by S.
- Out-of-range bits are zero and still contribute to complement counts when a has a one.

## 16. Test cases and expected results

The fixtures below ran locally on all three Java runtimes. Input and output cells preserve line order.

| Test case | Input | Expected output | Purpose | Verification |
|---|---|---|---|---|
| TC01 | 10<br>1010 | 489429555 | Official sample | TESTED |
| TC02 | 1<br>1 | 349194284 | Both operands one | TESTED |
| TC03 | 1<br>10 | 698074412 | Only second operand shifted above zero bit | TESTED |
| TC04 | 111<br>1 | 351079232 | Overlaps across several low positions | TESTED |
| TC05 | 101<br>11 | 48211153 | Detailed dry run | TESTED |
| TC06 | Maximum-length operands with closed-form overlap (generated) | 329415227 | Maximum-length operands with closed-form overlap | TESTED |

## 17. Common mistakes and interview pitfalls

- Using S instead of S+1 omits a term and shifts the window boundary.
- Scanning strings from their written left end treats the most significant bit as position zero.
- Using Java's primitive shift operator for hundreds of thousands of bits does not implement the model.

## 18. Interview follow-up questions and answers

- **What if each shift appears with a different weight?** Each bit count becomes a weighted sum of overlapping indices; convolution or another weighted-window method may help.
- **Could you sum AND instead?** Use ones only when the corresponding bit of a is one and zero otherwise.
- **Can processing stop after the largest bit of a?** No, shifted b can still contribute at much larger positions.

## 19. Key takeaways and revision notes

Exchange the shift-sum and bit-sum loops, then keep a sliding count of b's contributing one bits.

- Time O(P).
- Auxiliary space O(1).

## 20. References and validation status

- Official specification and Java starter. [HackerRank — Xor and Sum](https://www.hackerrank.com/challenges/xor-and-sum/problem)
- **VERIFIED**. The public statement and Java submission contract agree for the implemented behavior.
- **COMPILED**. JDK 17 compiled the code in Java 8 and Java 17 release modes.
- **TESTED**. 1 official sample or worked-example fixture(s), 3 additional fixture(s), the dry run and 1 stress or numeric-width fixture(s) passed on each of Java 8, 17 and 21.
- **DIFFERENTIAL_TESTED**. 100 generated comparisons passed on each JVM with seed 1729. The reference used the identity a XOR b = a+b−2(a AND b) with geometric shift sums and an independent overlap calculation.
- HackerRank acceptance **UNVERIFIED**. No platform submission was made.
